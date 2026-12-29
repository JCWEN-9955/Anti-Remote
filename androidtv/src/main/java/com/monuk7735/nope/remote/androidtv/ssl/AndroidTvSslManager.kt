package com.monuk7735.nope.remote.androidtv.ssl

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.cert.Certificate
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.security.interfaces.RSAPublicKey
import java.util.Date
import java.util.concurrent.TimeUnit
import javax.net.ssl.KeyManager
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.asn1.x509.BasicConstraints
import org.bouncycastle.asn1.x509.Extension
import org.bouncycastle.asn1.x509.GeneralName
import org.bouncycastle.asn1.x509.GeneralNames
import org.bouncycastle.asn1.x509.KeyUsage
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder

/**
 * Owns this phone's pairing identity: an RSA key with a self-signed certificate that TVs remember
 * after the PIN was entered. The identity lives in a PKCS#12 file whose random password is sealed
 * by [SecretProtector].
 *
 * Creating the first instance may generate an RSA key, so call it off the main thread.
 */
class AndroidTvSslManager internal constructor(
    private val storageDir: File,
    private val protector: SecretProtector = SecretProtector.Plain,
    val pinStore: ServerPinStore = ServerPinStore(InMemoryPinStorage()),
) {

    constructor(context: Context) : this(
        storageDir = context.filesDir,
        protector = KeystoreSecretProtector(),
        pinStore = ServerPinStore.getInstance(context),
    )

    private class Identity(val privateKey: PrivateKey, val certificate: X509Certificate)

    private val keystoreFile = File(storageDir, KEYSTORE_NAME)
    private val passwordFile = File(storageDir, KEYSTORE_PASSWORD_NAME)

    private var identity: Identity? = null

    init {
        requireIdentity()
    }

    fun getClientCertificate(): X509Certificate = requireIdentity().certificate

    fun getClientPublicKey(): RSAPublicKey = getClientCertificate().publicKey as RSAPublicKey

    /** Forgets every paired TV. A new identity is created the next time one is needed. */
    @Synchronized
    fun clearPairing(): Boolean {
        identity = null
        pinStore.clear()
        return deleteKeystoreFiles(storageDir)
    }

    fun getKeyManagers(): Array<KeyManager> {
        val current = requireIdentity()
        // Never leaves memory, so the password only has to satisfy the KeyStore API.
        val password = CharArray(1)
        val keyStore = KeyStore.getInstance(KEYSTORE_TYPE).apply {
            load(null, password)
            setKeyEntry(
                KEY_ALIAS,
                current.privateKey,
                password,
                arrayOf<Certificate>(current.certificate),
            )
        }
        return KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
            .apply { init(keyStore, password) }
            .keyManagers
    }

    /**
     * Accepts any certificate during the handshake because TVs use self-signed ones. The peer is
     * checked right after the handshake against [pinStore], before any data is sent.
     */
    fun getTrustManagers(): Array<TrustManager> = arrayOf(SelfSignedTrustManager)

    /**
     * Returns a new context for each connection. A shared one could resume an earlier TLS session,
     * and a TV that forgot this phone would then not see the client certificate.
     */
    fun createSslContext(): SSLContext = SSLContext.getInstance("TLS").apply {
        init(getKeyManagers(), getTrustManagers(), SecureRandom())
    }

    @Synchronized
    private fun requireIdentity(): Identity =
        identity ?: (loadIdentity() ?: createIdentity()).also { identity = it }

    private fun loadIdentity(): Identity? {
        if (!keystoreFile.exists() || !passwordFile.exists()) return null
        return runCatching {
            val stored = passwordFile.readText(Charsets.UTF_8).trim()
            if (stored.isEmpty()) return null
            val needsSealing = !stored.startsWith(protector.prefix)
            val password = if (needsSealing) stored else protector.open(stored) ?: return null

            val chars = password.toCharArray()
            val keyStore = KeyStore.getInstance(KEYSTORE_TYPE)
            keystoreFile.inputStream().use { keyStore.load(it, chars) }
            val key = keyStore.getKey(KEY_ALIAS, chars) as? PrivateKey ?: return null
            val certificate = keyStore.getCertificate(KEY_ALIAS) as? X509Certificate ?: return null

            // Versions up to 1.1.0 stored the password unsealed. Keep the pairing, seal it now.
            if (needsSealing) writePrivately(passwordFile, sealOrPlain(password))
            Identity(key, certificate)
        }.getOrNull()
    }

    private fun createIdentity(): Identity {
        // Leftovers without a usable password can never be opened again.
        deleteKeystoreFiles(storageDir)

        val keyPair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.genKeyPair()
        val now = System.currentTimeMillis()
        val subject = X500Name("CN=Nope Remote")
        val certificateBuilder = JcaX509v3CertificateBuilder(
            subject,
            BigInteger(SERIAL_BITS, SecureRandom()).add(BigInteger.ONE),
            Date(now - TimeUnit.DAYS.toMillis(1)),
            Date(now + TimeUnit.DAYS.toMillis(VALIDITY_DAYS)),
            subject,
            keyPair.public,
        )
            .addExtension(Extension.basicConstraints, false, BasicConstraints(false))
            .addExtension(
                Extension.keyUsage,
                true,
                KeyUsage(
                    KeyUsage.digitalSignature or
                        KeyUsage.keyEncipherment or
                        KeyUsage.keyCertSign,
                ),
            )
            .addExtension(
                Extension.subjectAlternativeName,
                false,
                GeneralNames(GeneralName(GeneralName.dNSName, "atvremote")),
            )
        val signer = JcaContentSignerBuilder("SHA256withRSA").build(keyPair.private)
        val certificate =
            JcaX509CertificateConverter().getCertificate(certificateBuilder.build(signer))

        val password = randomPassword()
        val chars = password.toCharArray()
        val keyStore = KeyStore.getInstance(KEYSTORE_TYPE).apply {
            load(null, chars)
            setKeyEntry(KEY_ALIAS, keyPair.private, chars, arrayOf<Certificate>(certificate))
        }
        storageDir.mkdirs()
        writePrivately(passwordFile, sealOrPlain(password))
        writeAtomically(keystoreFile) { keyStore.store(it, chars) }
        return Identity(keyPair.private, certificate)
    }

    /** Some devices ship a broken Keystore. File permissions still protect the plain value. */
    private fun sealOrPlain(password: String): String =
        runCatching { protector.seal(password) }.getOrDefault(password)

    private fun randomPassword(): String = ByteArray(PASSWORD_BYTE_LENGTH)
        .also { SecureRandom().nextBytes(it) }
        .joinToString("") { "%02x".format(it) }

    private fun writePrivately(target: File, text: String) =
        writeAtomically(target) { it.write(text.toByteArray(Charsets.UTF_8)) }

    /** Writes through a temporary file, so a crash never leaves a half-written identity behind. */
    private fun writeAtomically(target: File, write: (FileOutputStream) -> Unit) {
        val temp = File(target.parentFile, "${target.name}.tmp")
        try {
            FileOutputStream(temp).use { out ->
                restrictToOwner(temp)
                write(out)
                out.fd.sync()
            }
            if (!temp.renameTo(target)) {
                target.delete()
                check(temp.renameTo(target)) { "Could not store ${target.name}" }
            }
        } finally {
            temp.delete()
        }
    }

    private fun restrictToOwner(file: File) {
        file.setReadable(false, false)
        file.setWritable(false, false)
        file.setExecutable(false, false)
        file.setReadable(true, true)
        file.setWritable(true, true)
    }

    private object SelfSignedTrustManager : X509TrustManager {
        override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) =
            throw CertificateException("This app never acts as a server")

        override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {
            if (chain.isNullOrEmpty()) {
                throw CertificateException("The TV sent no certificate")
            }
        }

        override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
    }

    companion object {
        private const val KEYSTORE_NAME = "androidtv_keystore.p12"
        private const val KEYSTORE_PASSWORD_NAME = "androidtv_keystore.pass"
        private const val KEYSTORE_TYPE = "PKCS12"
        private const val KEY_ALIAS = "atv_client_identity"
        private const val PASSWORD_BYTE_LENGTH = 32
        private const val SERIAL_BITS = 63
        private const val VALIDITY_DAYS = 25L * 365

        @Volatile
        private var instance: AndroidTvSslManager? = null

        fun getInstance(context: Context): AndroidTvSslManager = instance ?: synchronized(this) {
            instance ?: AndroidTvSslManager(context.applicationContext).also { instance = it }
        }

        private val _identityVersion = MutableStateFlow(0)

        /** Changes when the pairings are deleted. Open connections must then be dropped. */
        val identityVersion: StateFlow<Int> = _identityVersion.asStateFlow()

        /** Resets the shared instance itself, so clients that already hold it stay usable. */
        fun clearAllPairingData(context: Context): Boolean {
            val isCleared = getInstance(context).clearPairing()
            _identityVersion.update { it + 1 }
            return isCleared
        }

        internal fun deleteKeystoreFiles(storageDir: File): Boolean =
            listOf(KEYSTORE_NAME, KEYSTORE_PASSWORD_NAME)
                .flatMap { listOf(File(storageDir, it), File(storageDir, "$it.tmp")) }
                .filter { it.exists() }
                .map { it.delete() }
                .all { it }

        fun stripLeadingZeros(bytes: ByteArray): ByteArray {
            val start = bytes.indexOfFirst { it != 0.toByte() }
            return if (start < 0) byteArrayOf(0) else bytes.copyOfRange(start, bytes.size)
        }
    }
}
