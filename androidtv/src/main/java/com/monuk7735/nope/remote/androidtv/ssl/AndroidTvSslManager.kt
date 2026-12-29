package com.monuk7735.nope.remote.androidtv.ssl

import android.content.Context
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.math.BigInteger
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.SecureRandom
import java.security.cert.Certificate
import java.security.cert.X509Certificate
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.util.Date
import javax.net.ssl.KeyManager
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.asn1.x509.BasicConstraints
import org.bouncycastle.asn1.x509.Extension
import org.bouncycastle.asn1.x509.GeneralName
import org.bouncycastle.asn1.x509.GeneralNames
import org.bouncycastle.asn1.x509.KeyUsage
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder

class AndroidTvSslManager internal constructor(private val storageDir: File) {

    constructor(context: Context) : this(context.filesDir)

    companion object {
        private const val KEYSTORE_NAME = "androidtv_keystore.p12"
        private const val KEYSTORE_PASSWORD_NAME = "androidtv_keystore.pass"
        private const val KEY_ALIAS = "atv_client_identity"
        private const val PASSWORD_BYTE_LENGTH = 32
        private val HEX_DIGITS = "0123456789abcdef".toCharArray()

        @Volatile
        private var instance: AndroidTvSslManager? = null

        fun getInstance(context: Context): AndroidTvSslManager = instance ?: synchronized(this) {
            instance ?: AndroidTvSslManager(context.applicationContext).also {
                instance = it
            }
        }

        internal fun deleteKeystoreFiles(storageDir: File): Boolean {
            val targets = listOf(
                File(storageDir, KEYSTORE_NAME),
                File(storageDir, KEYSTORE_PASSWORD_NAME),
                File(storageDir, "$KEYSTORE_PASSWORD_NAME.tmp"),
            )
            var allDeleted = true
            for (file in targets) {
                if (file.exists() && !file.delete()) {
                    allDeleted = false
                }
            }
            return allDeleted
        }

        fun clearAllPairingData(context: Context): Boolean {
            synchronized(this) {
                instance = null
            }
            try {
                val sslContext = SSLContext.getInstance("TLS")
                val sessionContext = sslContext.clientSessionContext
                val ids = sessionContext.ids
                while (ids.hasMoreElements()) {
                    sessionContext.getSession(ids.nextElement())?.invalidate()
                }
            } catch (_: Exception) {}
            return deleteKeystoreFiles(context.filesDir)
        }

        fun stripLeadingZeros(bytes: ByteArray): ByteArray {
            var index = 0
            while (index < bytes.size && bytes[index] == 0.toByte()) {
                index++
            }
            if (index == bytes.size) {
                return byteArrayOf(0)
            }
            return bytes.copyOfRange(index, bytes.size)
        }
    }

    private var cachedKeyPair: KeyPair? = null
    private var cachedCertificate: X509Certificate? = null

    init {
        loadOrGenerateCertificate()
    }

    fun getClientCertificate(): X509Certificate =
        cachedCertificate ?: loadOrGenerateCertificate().second

    fun getClientPublicKey(): RSAPublicKey = getClientCertificate().publicKey as RSAPublicKey

    @Synchronized
    fun clearPairing(): Boolean {
        cachedKeyPair = null
        cachedCertificate = null
        synchronized(AndroidTvSslManager::class.java) {
            if (instance === this) {
                instance = null
            }
        }
        try {
            val sslContext = SSLContext.getInstance("TLS")
            val sessionContext = sslContext.clientSessionContext
            val ids = sessionContext.ids
            while (ids.hasMoreElements()) {
                sessionContext.getSession(ids.nextElement())?.invalidate()
            }
        } catch (_: Exception) {}
        return deleteKeystoreFiles(storageDir)
    }

    private fun restrictFilePermissions(file: File) {
        file.setReadable(false, false)
        file.setWritable(false, false)
        file.setExecutable(false, false)
        file.setReadable(true, true)
        file.setWritable(true, true)
    }

    private fun loadExistingPassword(passwordFile: File): CharArray? {
        if (!passwordFile.exists()) {
            return null
        }
        return try {
            val text = passwordFile.readText(Charsets.UTF_8).trim()
            if (text.isEmpty()) null else text.toCharArray()
        } catch (_: Exception) {
            null
        }
    }

    private fun generateAndSavePassword(passwordFile: File): CharArray {
        val randomBytes = ByteArray(PASSWORD_BYTE_LENGTH)
        val hexChars = CharArray(PASSWORD_BYTE_LENGTH * 2)
        try {
            SecureRandom().nextBytes(randomBytes)
            for (i in randomBytes.indices) {
                val value = randomBytes[i].toInt() and 0xFF
                hexChars[i * 2] = HEX_DIGITS[value ushr 4]
                hexChars[i * 2 + 1] = HEX_DIGITS[value and 0x0F]
            }
            if (!storageDir.exists()) {
                storageDir.mkdirs()
            }
            val utf8Bytes = String(hexChars).toByteArray(Charsets.UTF_8)
            val tmpFile = File(storageDir, "$KEYSTORE_PASSWORD_NAME.tmp")
            try {
                FileOutputStream(tmpFile).use { fos ->
                    fos.write(utf8Bytes)
                    fos.fd.sync()
                }
                restrictFilePermissions(tmpFile)
                if (passwordFile.exists()) {
                    passwordFile.delete()
                }
                if (!tmpFile.renameTo(passwordFile)) {
                    FileOutputStream(passwordFile).use { fos ->
                        fos.write(utf8Bytes)
                        fos.fd.sync()
                    }
                    tmpFile.delete()
                }
                restrictFilePermissions(passwordFile)
            } finally {
                utf8Bytes.fill(0)
                if (tmpFile.exists()) {
                    tmpFile.delete()
                }
            }
            return hexChars.copyOf()
        } finally {
            randomBytes.fill(0)
            hexChars.fill('\u0000')
        }
    }

    @Synchronized
    private fun loadOrGenerateCertificate(): Pair<KeyPair, X509Certificate> {
        cachedKeyPair?.let { pair ->
            cachedCertificate?.let { cert ->
                return Pair(pair, cert)
            }
        }

        val keystoreFile = File(storageDir, KEYSTORE_NAME)
        val passwordFile = File(storageDir, KEYSTORE_PASSWORD_NAME)
        val keyStore = KeyStore.getInstance("PKCS12")

        if (keystoreFile.exists() && passwordFile.exists()) {
            val existingPassword = loadExistingPassword(passwordFile)
            if (existingPassword != null) {
                try {
                    FileInputStream(keystoreFile).use { fis ->
                        keyStore.load(fis, existingPassword)
                    }
                    val privateKey =
                        keyStore.getKey(KEY_ALIAS, existingPassword) as? RSAPrivateKey
                    val cert = keyStore.getCertificate(KEY_ALIAS) as? X509Certificate
                    if (privateKey != null && cert != null) {
                        val keyPair = KeyPair(cert.publicKey, privateKey)
                        cachedKeyPair = keyPair
                        cachedCertificate = cert
                        return Pair(keyPair, cert)
                    }
                } catch (_: Exception) {
                    // Fall through to clean regeneration
                } finally {
                    existingPassword.fill('\u0000')
                }
            }
        }

        // Remove any legacy .p12 without password file or corrupted artifacts before regenerating
        deleteKeystoreFiles(storageDir)

        // Generate new RSA-2048 keypair
        val keyGen = KeyPairGenerator.getInstance("RSA")
        keyGen.initialize(2048)
        val keyPair = keyGen.generateKeyPair()

        // Generate self-signed X.509 certificate
        val now = System.currentTimeMillis()
        val notBefore = Date(now - 24 * 60 * 60 * 1000L)
        val notAfter = Date(now + 25L * 365 * 24 * 60 * 60 * 1000L)
        val subject = X500Name("CN=Nope Remote")
        val serialNumber = BigInteger.valueOf(Math.abs(now))

        val certBuilder = JcaX509v3CertificateBuilder(
            subject,
            serialNumber,
            notBefore,
            notAfter,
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

        // Save to PKCS12 KeyStore protected by per-install random password
        val newPassword = generateAndSavePassword(passwordFile)
        try {
            keyStore.load(null, newPassword)
            keyStore.setKeyEntry(
                KEY_ALIAS,
                keyPair.private,
                newPassword,
                arrayOf<Certificate>(cert),
            )

            FileOutputStream(keystoreFile).use { fos ->
                keyStore.store(fos, newPassword)
                fos.fd.sync()
            }
            restrictFilePermissions(keystoreFile)
        } finally {
            newPassword.fill('\u0000')
        }

        cachedKeyPair = keyPair
        cachedCertificate = cert
        return Pair(keyPair, cert)
    }

    @Synchronized
    fun getKeyManagers(): Array<KeyManager> {
        val keystoreFile = File(storageDir, KEYSTORE_NAME)
        val passwordFile = File(storageDir, KEYSTORE_PASSWORD_NAME)
        if (!keystoreFile.exists() || !passwordFile.exists()) {
            loadOrGenerateCertificate()
        }
        val password =
            loadExistingPassword(passwordFile) ?: error("Missing Android TV keystore password")
        try {
            val keyStore = KeyStore.getInstance("PKCS12")
            FileInputStream(keystoreFile).use { fis ->
                keyStore.load(fis, password)
            }
            val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
            kmf.init(keyStore, password)
            return kmf.keyManagers
        } finally {
            password.fill('\u0000')
        }
    }

    fun getTrustManagers(): Array<TrustManager> = arrayOf(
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

    fun createSslContext(): SSLContext {
        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(getKeyManagers(), getTrustManagers(), SecureRandom())
        try {
            sslContext.clientSessionContext.sessionCacheSize = 0
            sslContext.clientSessionContext.sessionTimeout = 0
        } catch (_: Exception) {}
        return sslContext
    }
}
