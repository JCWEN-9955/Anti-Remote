package com.monuk7735.nope.remote.androidtv.pairing

import com.google.protobuf.ByteString
import com.monuk7735.nope.remote.androidtv.proto.pairing.Pairingmessage
import com.monuk7735.nope.remote.androidtv.proto.pairing.Pairingmessage.PairingMessage
import com.monuk7735.nope.remote.androidtv.protocol.VarintFraming
import com.monuk7735.nope.remote.androidtv.ssl.AndroidTvSslManager
import java.net.InetSocketAddress
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.security.interfaces.RSAPublicKey
import javax.net.ssl.SSLSocket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** The code does not belong to this phone and TV: a typo, or someone sits in between. */
class WrongPinException : IllegalArgumentException("Invalid PIN: hash checksum does not match")

/** Runs the Android TV Remote v2 pairing handshake (TCP 6467). */
class AndroidTvPairingManager(private val sslManager: AndroidTvSslManager) {

    /** Open while the TV shows its PIN. Close it to dismiss the PIN on the TV. */
    class ActivePairingSession internal constructor(
        private val host: String,
        private val socket: SSLSocket,
        private val sslManager: AndroidTvSslManager,
    ) : AutoCloseable {

        /**
         * Blocking. Throws [WrongPinException] for a mistyped code; the session stays open then,
         * because the check happens locally and nothing was sent to the TV.
         */
        fun submitPin(pin: String): Boolean {
            val code = pin.trim().uppercase()
            require(PIN_FORMAT.matches(code)) { "PIN must be exactly 6 hexadecimal characters" }

            val certificate = socket.session.peerCertificates.firstOrNull() as? X509Certificate
                ?: error("No valid server certificate found")
            val serverKey = certificate.publicKey as? RSAPublicKey
                ?: error("Server public key is not RSA")

            val secret = pairingSecret(sslManager.getClientPublicKey(), serverKey, code)
            val expectedPrefix = code.substring(0, 2).toInt(16)
            if (secret[0].toInt() and 0xFF != expectedPrefix) throw WrongPinException()

            socket.exchange("Pairing was rejected by TV") {
                setPairingSecret(
                    Pairingmessage.PairingSecret.newBuilder().setSecret(
                        ByteString.copyFrom(secret),
                    ),
                )
            }
            sslManager.pinStore.onPaired(host, certificate)
            return true
        }

        override fun close() {
            runCatching { socket.close() }
        }
    }

    suspend fun startPairing(host: String, port: Int = DEFAULT_PORT): ActivePairingSession =
        withContext(Dispatchers.IO) {
            val socket = sslManager.createSslContext().socketFactory.createSocket() as SSLSocket
            try {
                socket.connect(InetSocketAddress(host, port), CONNECT_TIMEOUT_MS)
                socket.soTimeout = HANDSHAKE_TIMEOUT_MS
                socket.startHandshake()

                socket.exchange("Pairing request failed") {
                    setPairingRequest(
                        Pairingmessage.PairingRequest.newBuilder()
                            .setServiceName("atvremote")
                            .setClientName(CLIENT_NAME),
                    )
                }
                socket.exchange("Pairing options failed") {
                    setPairingOption(
                        Pairingmessage.PairingOption.newBuilder()
                            .setPreferredRole(Pairingmessage.RoleType.ROLE_TYPE_INPUT)
                            .addInputEncodings(PIN_ENCODING),
                    )
                }
                socket.exchange("Pairing configuration failed") {
                    setPairingConfiguration(
                        Pairingmessage.PairingConfiguration.newBuilder()
                            .setClientRole(Pairingmessage.RoleType.ROLE_TYPE_INPUT)
                            .setEncoding(PIN_ENCODING),
                    )
                }
                // The user may have left while this was blocking. Do not leak the socket then.
                ensureActive()
                ActivePairingSession(host, socket, sslManager)
            } catch (e: Throwable) {
                runCatching { socket.close() }
                throw e
            }
        }

    companion object {
        const val DEFAULT_PORT = 6467
        private const val CLIENT_NAME = "Nope Remote"
        private const val CONNECT_TIMEOUT_MS = 8_000
        private const val HANDSHAKE_TIMEOUT_MS = 30_000
        private val PIN_FORMAT = Regex("^[0-9A-F]{6}$")

        private val PIN_ENCODING: Pairingmessage.PairingEncoding =
            Pairingmessage.PairingEncoding.newBuilder()
                .setType(Pairingmessage.PairingEncoding.EncodingType.ENCODING_TYPE_HEXADECIMAL)
                .setSymbolLength(6)
                .build()

        /**
         * SHA-256 over both public keys and the last four PIN digits. The first two digits are a
         * checksum of the result, which ties the PIN on screen to the keys of this connection.
         */
        internal fun pairingSecret(
            clientKey: RSAPublicKey,
            serverKey: RSAPublicKey,
            pin: String,
        ): ByteArray = MessageDigest.getInstance("SHA-256").run {
            for (key in listOf(clientKey, serverKey)) {
                update(AndroidTvSslManager.stripLeadingZeros(key.modulus.toByteArray()))
                update(AndroidTvSslManager.stripLeadingZeros(key.publicExponent.toByteArray()))
            }
            update(pin.substring(2).chunked(2).map { it.toInt(16).toByte() }.toByteArray())
            digest()
        }

        private inline fun SSLSocket.exchange(
            failure: String,
            fill: PairingMessage.Builder.() -> Unit,
        ) {
            val request = PairingMessage.newBuilder()
                .setProtocolVersion(2)
                .setStatus(PairingMessage.Status.STATUS_OK)
                .apply(fill)
                .build()
            VarintFraming.sendFramedMessage(request.toByteArray(), outputStream)
            val reply = PairingMessage.parseFrom(VarintFraming.readFramedMessage(inputStream))
            check(reply.status == PairingMessage.Status.STATUS_OK) { "$failure: ${reply.status}" }
        }
    }
}
