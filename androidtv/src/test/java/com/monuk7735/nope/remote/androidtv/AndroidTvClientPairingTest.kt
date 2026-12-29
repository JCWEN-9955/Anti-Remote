package com.monuk7735.nope.remote.androidtv

import com.google.protobuf.CodedInputStream
import com.google.protobuf.CodedOutputStream
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient
import com.monuk7735.nope.remote.androidtv.protocol.VarintFraming
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.math.BigInteger
import java.net.InetAddress
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.SecureRandom
import java.security.cert.Certificate
import java.security.cert.X509Certificate
import java.security.interfaces.RSAPublicKey
import java.util.Date
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLServerSocket
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import kotlin.concurrent.thread
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.asn1.x509.BasicConstraints
import org.bouncycastle.asn1.x509.Extension
import org.bouncycastle.asn1.x509.GeneralName
import org.bouncycastle.asn1.x509.GeneralNames
import org.bouncycastle.asn1.x509.KeyUsage
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidTvClientPairingTest {

    private fun createSelfSignedSslContext(commonName: String): SSLContext {
        val keyGen = KeyPairGenerator.getInstance("RSA")
        keyGen.initialize(2048)
        val keyPair = keyGen.generateKeyPair()

        val now = System.currentTimeMillis()
        val subject = X500Name("CN=$commonName")
        val builder = JcaX509v3CertificateBuilder(
            subject,
            BigInteger.valueOf(now),
            Date(now - 60_000L),
            Date(now + 3_600_000L),
            subject,
            keyPair.public,
        )
        val signer = JcaContentSignerBuilder("SHA256withRSA").build(keyPair.private)
        val cert = JcaX509CertificateConverter().getCertificate(builder.build(signer))

        val password = "testpass".toCharArray()
        val ks = KeyStore.getInstance("PKCS12")
        ks.load(null, password)
        ks.setKeyEntry("key", keyPair.private, password, arrayOf<Certificate>(cert))

        val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
        kmf.init(ks, password)

        val trustAll = arrayOf<TrustManager>(
            object : X509TrustManager {
                override fun checkClientTrusted(
                    chain: Array<out X509Certificate>?,
                    authType: String?,
                ) = Unit

                override fun checkServerTrusted(
                    chain: Array<out X509Certificate>?,
                    authType: String?,
                ) = Unit

                override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
            },
        )

        return SSLContext.getInstance("TLS").apply {
            init(kmf.keyManagers, trustAll, SecureRandom())
        }
    }

    @Test
    fun testRemoteAppLinkLaunchRequestSerialization() {
        val links = listOf("nuvio://", "https://www.youtube.com", "spotify://")
        for (link in links) {
            val msg = Remotemessage.RemoteMessage.newBuilder()
                .setRemoteAppLinkLaunchRequest(
                    Remotemessage.RemoteAppLinkLaunchRequest.newBuilder().setAppLink(link),
                )
                .build()
            val parsed = Remotemessage.RemoteMessage.parseFrom(msg.toByteArray())
            assertTrue(parsed.hasRemoteAppLinkLaunchRequest())
            assertEquals(link, parsed.remoteAppLinkLaunchRequest.appLink)
        }
    }

    @Test
    fun testImmediateCloseAfterTlsHandshakeEmitsNeedsPairing() = runBlocking {
        val serverCtx = createSelfSignedSslContext("MockTvServer")
        val clientCtx = createSelfSignedSslContext("MockClient")
        val serverSocket = serverCtx.serverSocketFactory.createServerSocket(
            0,
            1,
            InetAddress.getLoopbackAddress(),
        ) as SSLServerSocket
        serverSocket.needClientAuth = false

        val serverDone = CountDownLatch(1)
        thread(isDaemon = true) {
            try {
                val accepted = serverSocket.accept() as SSLSocket
                accepted.startHandshake()
                // Simulate HCA-6010 closing unknown device immediately after TLS handshake
                accepted.close()
            } finally {
                serverSocket.close()
                serverDone.countDown()
            }
        }

        val client = AndroidTvClient(sslContextProvider = { clientCtx })
        try {
            client.connect("127.0.0.1", serverSocket.localPort)
            val state = withTimeout(5_000L) {
                client.connectionState.first {
                    it is AndroidTvClient.ConnectionState.NeedsPairing ||
                        it is AndroidTvClient.ConnectionState.Error
                }
            }
            assertTrue(
                "Expected NeedsPairing but got $state",
                state is AndroidTvClient.ConnectionState.NeedsPairing,
            )
            assertTrue(serverDone.await(3, TimeUnit.SECONDS))
        } finally {
            client.disconnect()
        }
    }

    @Test
    fun testSendAppLinkAndWakeupWhenConnectedAndDisconnected() = runBlocking {
        val serverCtx = createSelfSignedSslContext("MockTvServer2")
        val clientCtx = createSelfSignedSslContext("MockClient2")

        val disconnectedClient = AndroidTvClient(sslContextProvider = { clientCtx })
        assertFalse(disconnectedClient.sendAppLink("nuvio://"))
        assertFalse(disconnectedClient.sendWakeup())
        assertFalse(disconnectedClient.sendTextAndEnter("test"))

        val serverSocket = serverCtx.serverSocketFactory.createServerSocket(
            0,
            1,
            InetAddress.getLoopbackAddress(),
        ) as SSLServerSocket
        val receivedAppLink = AtomicReference<String?>(null)
        val appLinkLatch = CountDownLatch(1)

        thread(isDaemon = true) {
            try {
                val accepted = serverSocket.accept() as SSLSocket
                accepted.startHandshake()
                val cfg = Remotemessage.RemoteMessage.newBuilder()
                    .setRemoteConfigure(
                        Remotemessage.RemoteConfigure.newBuilder()
                            .setCode1(AndroidTvClient.SUPPORTED_FEATURES),
                    )
                    .build()
                VarintFraming.sendFramedMessage(cfg.toByteArray(), accepted.outputStream)
                // Read client's RemoteConfigure reply
                VarintFraming.readFramedMessage(accepted.inputStream)
                // Read AppLink request
                val appLinkBytes = VarintFraming.readFramedMessage(accepted.inputStream)
                val parsed = Remotemessage.RemoteMessage.parseFrom(appLinkBytes)
                if (parsed.hasRemoteAppLinkLaunchRequest()) {
                    receivedAppLink.set(parsed.remoteAppLinkLaunchRequest.appLink)
                    appLinkLatch.countDown()
                }
                accepted.close()
            } finally {
                serverSocket.close()
            }
        }

        val client = AndroidTvClient(sslContextProvider = { clientCtx })
        try {
            client.connect("127.0.0.1", serverSocket.localPort)
            withTimeout(5_000L) {
                client.connectionState.first { it is AndroidTvClient.ConnectionState.Connected }
            }
            assertTrue(client.sendAppLink("nuvio://"))
            assertTrue(appLinkLatch.await(3, TimeUnit.SECONDS))
            assertNotNull(receivedAppLink.get())
            assertEquals("nuvio://", receivedAppLink.get())
        } finally {
            client.disconnect()
        }
    }

    private data class DecodedImeBatch(
        val imeCounter: Int,
        val fieldCounter: Int,
        val insert: Int,
        val start: Int,
        val end: Int,
        val value: String,
    )

    private fun decodeImeBatchEditPayload(bytes: ByteArray): DecodedImeBatch {
        var imeCounter = 0
        var fieldCounter = 0
        var insert = 0
        var start = -1
        var end = -1
        var value = ""

        val rootCis = CodedInputStream.newInstance(bytes)
        var foundBatchEdit = false
        while (!rootCis.isAtEnd) {
            val tag = rootCis.readTag()
            val fieldNumber = tag ushr 3
            if (fieldNumber == 21) {
                foundBatchEdit = true
                val batchBytes = rootCis.readByteArray()
                val batchCis = CodedInputStream.newInstance(batchBytes)
                while (!batchCis.isAtEnd) {
                    val bTag = batchCis.readTag()
                    when (bTag ushr 3) {
                        1 -> imeCounter = batchCis.readInt32()
                        2 -> fieldCounter = batchCis.readInt32()
                        3 -> {
                            val editBytes = batchCis.readByteArray()
                            val editCis = CodedInputStream.newInstance(editBytes)
                            while (!editCis.isAtEnd) {
                                val eTag = editCis.readTag()
                                when (eTag ushr 3) {
                                    1 -> insert = editCis.readInt32()
                                    2 -> {
                                        val objBytes = editCis.readByteArray()
                                        val objCis = CodedInputStream.newInstance(objBytes)
                                        while (!objCis.isAtEnd) {
                                            val oTag = objCis.readTag()
                                            when (oTag ushr 3) {
                                                1 -> start = objCis.readInt32()
                                                2 -> end = objCis.readInt32()
                                                3 -> value = objCis.readString()
                                                else -> objCis.skipField(oTag)
                                            }
                                        }
                                    }
                                    else -> editCis.skipField(eTag)
                                }
                            }
                        }
                        else -> batchCis.skipField(bTag)
                    }
                }
            } else {
                rootCis.skipField(tag)
            }
        }
        assertTrue("Expected top-level field 21 (remote_ime_batch_edit)", foundBatchEdit)
        return DecodedImeBatch(imeCounter, fieldCounter, insert, start, end, value)
    }

    @Test
    fun testBuildImeBatchEditPayloadMatchesGoogleV2WireFormat() {
        val text = "火影忍者"
        val payload = AndroidTvClient.buildImeBatchEditPayload(
            imeCounter = 3,
            fieldCounter = 7,
            text = text,
        )
        val decoded = decodeImeBatchEditPayload(payload)
        assertEquals(3, decoded.imeCounter)
        assertEquals(7, decoded.fieldCounter)
        assertEquals(1, decoded.insert)
        assertEquals(text.length, decoded.start)
        assertEquals(text.length, decoded.end)
        assertEquals(text, decoded.value)
    }

    @Test
    fun testSendTextUsesCountersFromRemoteImeKeyInjectOverTls() = runBlocking {
        val serverCtx = createSelfSignedSslContext("MockTvImeServer")
        val clientCtx = createSelfSignedSslContext("MockImeClient")
        val serverSocket = serverCtx.serverSocketFactory.createServerSocket(
            0,
            1,
            InetAddress.getLoopbackAddress(),
        ) as SSLServerSocket

        val decodedRef = AtomicReference<DecodedImeBatch?>(null)
        val latch = CountDownLatch(1)

        thread(isDaemon = true) {
            try {
                val accepted = serverSocket.accept() as SSLSocket
                accepted.startHandshake()

                val cfg = Remotemessage.RemoteMessage.newBuilder()
                    .setRemoteConfigure(
                        Remotemessage.RemoteConfigure.newBuilder()
                            .setCode1(AndroidTvClient.SUPPORTED_FEATURES),
                    )
                    .build()
                VarintFraming.sendFramedMessage(cfg.toByteArray(), accepted.outputStream)
                VarintFraming.readFramedMessage(accepted.inputStream) // read configure reply

                // Build RemoteImeKeyInject(app_info.counter=5, text_field_status.counter_field=9)
                val appInfoOut = ByteArrayOutputStream()
                val appInfoCos = CodedOutputStream.newInstance(appInfoOut)
                appInfoCos.writeInt32(1, 5)
                appInfoCos.writeString(12, "com.nuvio.app")
                appInfoCos.flush()

                val statusOut = ByteArrayOutputStream()
                val statusCos = CodedOutputStream.newInstance(statusOut)
                statusCos.writeInt32(1, 9)
                statusCos.flush()

                val injectOut = ByteArrayOutputStream()
                val injectCos = CodedOutputStream.newInstance(injectOut)
                injectCos.writeByteArray(1, appInfoOut.toByteArray())
                injectCos.writeByteArray(2, statusOut.toByteArray())
                injectCos.flush()

                val msgOut = ByteArrayOutputStream()
                val msgCos = CodedOutputStream.newInstance(msgOut)
                msgCos.writeByteArray(20, injectOut.toByteArray())
                msgCos.flush()
                VarintFraming.sendFramedMessage(msgOut.toByteArray(), accepted.outputStream)

                val receivedBytes = VarintFraming.readFramedMessage(accepted.inputStream)
                decodedRef.set(decodeImeBatchEditPayload(receivedBytes))
                latch.countDown()
                accepted.close()
            } finally {
                serverSocket.close()
            }
        }

        val client = AndroidTvClient(sslContextProvider = { clientCtx })
        try {
            client.connect("127.0.0.1", serverSocket.localPort)
            withTimeout(5_000L) {
                client.connectionState.first { it is AndroidTvClient.ConnectionState.Connected }
            }
            withTimeout(5_000L) {
                client.currentApp.first { it == "com.nuvio.app" }
            }
            val expectedText = "周杰倫"
            client.sendText(expectedText)
            assertTrue(latch.await(3, TimeUnit.SECONDS))
            val decoded = decodedRef.get()
            assertNotNull(decoded)
            assertEquals(5, decoded!!.imeCounter)
            assertEquals(9, decoded.fieldCounter)
            assertEquals(1, decoded.insert)
            assertEquals(expectedText.length, decoded.start)
            assertEquals(expectedText.length, decoded.end)
            assertEquals(expectedText, decoded.value)
        } finally {
            client.disconnect()
        }
    }

    @Test
    fun testBouncyCastleX509v3ExtensionsAndPkcs12Roundtrip() {
        val keyGen = KeyPairGenerator.getInstance("RSA")
        keyGen.initialize(2048)
        val keyPair = keyGen.generateKeyPair()

        val now = System.currentTimeMillis()
        val subject = X500Name("CN=Nope Remote")
        val certBuilder = JcaX509v3CertificateBuilder(
            subject,
            BigInteger.valueOf(kotlin.math.abs(now)),
            Date(now - 24 * 60 * 60 * 1000L),
            Date(now + 25L * 365 * 24 * 60 * 60 * 1000L),
            subject,
            keyPair.public,
        )
        certBuilder.addExtension(
            Extension.basicConstraints,
            false,
            BasicConstraints(false),
        )
        certBuilder.addExtension(
            Extension.keyUsage,
            true,
            KeyUsage(
                KeyUsage.digitalSignature or
                    KeyUsage.keyEncipherment or
                    KeyUsage.keyCertSign,
            ),
        )
        certBuilder.addExtension(
            Extension.subjectAlternativeName,
            false,
            GeneralNames(GeneralName(GeneralName.dNSName, "atvremote")),
        )

        val signer = JcaContentSignerBuilder("SHA256withRSA").build(keyPair.private)
        val cert = JcaX509CertificateConverter().getCertificate(certBuilder.build(signer))

        val password = "roundtrip-test-password".toCharArray()
        val ksOut = KeyStore.getInstance("PKCS12")
        ksOut.load(null, password)
        ksOut.setKeyEntry(
            "atv_client_identity",
            keyPair.private,
            password,
            arrayOf<Certificate>(cert),
        )

        val bos = ByteArrayOutputStream()
        ksOut.store(bos, password)

        val ksIn = KeyStore.getInstance("PKCS12")
        ksIn.load(ByteArrayInputStream(bos.toByteArray()), password)
        val reloadedCert = ksIn.getCertificate("atv_client_identity") as X509Certificate
        val originalPub = keyPair.public as RSAPublicKey
        val reloadedPub = reloadedCert.publicKey as RSAPublicKey

        assertEquals(originalPub.modulus, reloadedPub.modulus)
        assertEquals(originalPub.publicExponent, reloadedPub.publicExponent)
        assertEquals(-1, reloadedCert.basicConstraints)
        assertTrue(reloadedCert.keyUsage[0]) // digitalSignature
        assertTrue(reloadedCert.keyUsage[2]) // keyEncipherment
        assertTrue(reloadedCert.keyUsage[5]) // keyCertSign
        assertTrue(
            reloadedCert.subjectAlternativeNames?.any {
                it.size >= 2 && it[0] == GeneralName.dNSName && it[1] == "atvremote"
            } == true,
        )
    }
}
