package com.monuk7735.nope.remote.androidtv

import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage.RemoteKeyCode
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient.ConnectionState
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient.ErrorReason
import com.monuk7735.nope.remote.androidtv.protocol.VarintFraming
import com.monuk7735.nope.remote.androidtv.ssl.AndroidTvSslManager
import com.monuk7735.nope.remote.androidtv.ssl.InMemoryPinStorage
import com.monuk7735.nope.remote.androidtv.ssl.SecretProtector
import com.monuk7735.nope.remote.androidtv.ssl.ServerPinStore
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.net.InetAddress
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.SSLServerSocket
import javax.net.ssl.SSLSocket
import kotlin.concurrent.thread
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AndroidTvSecurityTest {

    @Rule
    @JvmField
    val folder = TemporaryFolder()

    private fun identity(name: String) = AndroidTvSslManager(folder.newFolder(name))

    /** A TV that greets every client and then hands the connection to [serve]. */
    private fun startTv(tv: AndroidTvSslManager, serve: (SSLSocket) -> Unit): SSLServerSocket {
        val server = tv.createSslContext().serverSocketFactory
            .createServerSocket(0, 5, InetAddress.getLoopbackAddress()) as SSLServerSocket
        thread(isDaemon = true) {
            while (!server.isClosed) {
                val socket = runCatching { server.accept() as SSLSocket }.getOrNull() ?: break
                thread(isDaemon = true) {
                    runCatching {
                        val greeting = Remotemessage.RemoteMessage.newBuilder()
                            .setRemoteConfigure(
                                Remotemessage.RemoteConfigure.newBuilder()
                                    .setCode1(AndroidTvClient.SUPPORTED_FEATURES),
                            )
                            .build()
                        VarintFraming.sendFramedMessage(greeting.toByteArray(), socket.outputStream)
                        VarintFraming.readFramedMessage(socket.inputStream)
                        serve(socket)
                    }
                }
            }
        }
        return server
    }

    private fun readForever(socket: SSLSocket, onMessage: (Remotemessage.RemoteMessage) -> Unit) {
        while (true) {
            val bytes = VarintFraming.readFramedMessage(socket.inputStream)
            onMessage(Remotemessage.RemoteMessage.parseFrom(bytes))
        }
    }

    private suspend fun AndroidTvClient.await(
        timeoutMs: Long = 5_000L,
        predicate: (ConnectionState) -> Boolean,
    ): ConnectionState = withTimeout(timeoutMs) { connectionState.first(predicate) }

    @Test
    fun oversizedFramesAreRefusedBeforeAllocating() {
        val header = ByteArrayOutputStream().also { VarintFraming.writeVarint(Int.MAX_VALUE, it) }
        assertThrows(IOException::class.java) {
            VarintFraming.readFramedMessage(ByteArrayInputStream(header.toByteArray()))
        }
    }

    @Test
    fun keysArriveInTheOrderTheyWerePressed() = runBlocking<Unit> {
        val received = CopyOnWriteArrayList<RemoteKeyCode>()
        val server = startTv(identity("tv")) { socket ->
            readForever(socket) { received += it.remoteKeyInject.keyCode }
        }
        val client = AndroidTvClient(sslContextProvider = identity("phone")::createSslContext)
        try {
            client.connect("127.0.0.1", server.localPort)
            client.await { it is ConnectionState.Connected }
            val digits = (0..9).map { RemoteKeyCode.valueOf("KEYCODE_$it") }
            val expected = List(60) { digits[it % 10] }
            for (key in expected) assertTrue(client.sendKey(key))
            withTimeout(5_000L) {
                while (received.size <
                    expected.size
                ) {
                    kotlinx.coroutines.delay(10)
                }
            }
            assertEquals(expected, received.toList())
        } finally {
            client.close()
            server.close()
        }
    }

    @Test
    fun aDifferentDeviceAtAKnownAddressIsRejected() = runBlocking<Unit> {
        val pins = ServerPinStore(InMemoryPinStorage())
        val phone = identity("phone")
        val messagesToImpostor = AtomicInteger()
        val tv = startTv(identity("tv")) { readForever(it) {} }
        val impostor = startTv(identity("impostor")) {
            readForever(it) {
                messagesToImpostor.incrementAndGet()
            }
        }
        val client = AndroidTvClient(pins, phone::createSslContext)
        try {
            client.connect("127.0.0.1", tv.localPort)
            client.await { it is ConnectionState.Connected }

            client.connect("127.0.0.1", impostor.localPort)
            val state = client.await { it is ConnectionState.Error }
            assertEquals(ErrorReason.IDENTITY_CHANGED, (state as ConnectionState.Error).reason)
            assertFalse(client.sendText("secret"))
            assertEquals(0, messagesToImpostor.get())

            client.connect("127.0.0.1", tv.localPort)
            client.await { it is ConnectionState.Connected }
        } finally {
            client.close()
            tv.close()
            impostor.close()
        }
    }

    @Test
    fun pairingAgainAcceptsTheNewDevice() {
        val pins = ServerPinStore(InMemoryPinStorage())
        val old = identity("old").getClientCertificate()
        val new = identity("new").getClientCertificate()
        assertEquals(ServerPinStore.Verdict.FIRST_USE, pins.check("TV.local", old))
        pins.confirm("tv.local", old)
        assertEquals(ServerPinStore.Verdict.TRUSTED, pins.check("TV.local ", old))
        assertEquals(ServerPinStore.Verdict.MISMATCH, pins.check("tv.local", new))
        pins.onPaired("tv.local", new)
        assertEquals(ServerPinStore.Verdict.TRUSTED, pins.check("tv.local", new))
        pins.confirm("tv.local", new)
        assertEquals(ServerPinStore.Verdict.MISMATCH, pins.check("tv.local", old))
    }

    @Test
    fun reconnectingDoesNotDisturbTheNewConnection() = runBlocking<Unit> {
        val server = startTv(identity("tv")) { readForever(it) {} }
        val client = AndroidTvClient(sslContextProvider = identity("phone")::createSslContext)
        try {
            repeat(8) { client.connect("127.0.0.1", server.localPort) }
            client.await { it is ConnectionState.Connected }
            // The sessions that were replaced finish in the background meanwhile.
            kotlinx.coroutines.delay(500)
            assertTrue(client.isConnected())
            assertTrue(client.sendKey(RemoteKeyCode.KEYCODE_HOME))
        } finally {
            client.close()
            server.close()
        }
    }

    @Test
    fun aTvThatKeepsHangingUpIsNotRetriedForever() = runBlocking<Unit> {
        val connections = AtomicInteger()
        val server = startTv(identity("tv")) {
            connections.incrementAndGet()
            it.close()
        }
        val client = AndroidTvClient(sslContextProvider = identity("phone")::createSslContext)
        try {
            client.connect("127.0.0.1", server.localPort)
            client.await(15_000L) { it is ConnectionState.Error }
            assertEquals("One attempt and three retries", 4, connections.get())
        } finally {
            client.close()
            server.close()
        }
    }

    private object Reversing : SecretProtector {
        override val prefix = "rev:"
        override fun seal(plain: String) = prefix + plain.reversed()
        override fun open(sealed: String) = sealed.removePrefix(prefix).reversed()
    }

    @Test
    fun plainPasswordsOfOlderVersionsAreSealedWithoutLosingThePairing() {
        val directory = folder.newFolder("upgrade")
        val before = AndroidTvSslManager(directory).getClientCertificate()
        val passwordFile = File(directory, "androidtv_keystore.pass")
        val plain = passwordFile.readText()

        val after = AndroidTvSslManager(directory, Reversing).getClientCertificate()
        assertEquals(before, after)
        assertEquals("rev:" + plain.reversed(), passwordFile.readText())
        assertEquals(before, AndroidTvSslManager(directory, Reversing).getClientCertificate())
    }

    @Test
    fun forgettingPairingsReplacesTheIdentityAndThePins() {
        val manager = identity("forget")
        val certificate = manager.getClientCertificate()
        manager.pinStore.confirm("tv", certificate)
        assertTrue(manager.clearPairing())
        assertNotEquals(certificate, manager.getClientCertificate())
        assertEquals(ServerPinStore.Verdict.FIRST_USE, manager.pinStore.check("tv", certificate))
        // Clients that already hold this manager must be able to connect again.
        assertTrue(manager.getKeyManagers().isNotEmpty())
    }
}
