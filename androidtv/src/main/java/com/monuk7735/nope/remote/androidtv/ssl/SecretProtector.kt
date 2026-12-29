package com.monuk7735.nope.remote.androidtv.ssl

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Seals small secrets before they are written to app-private storage. */
internal interface SecretProtector {
    /** Marks sealed values so plain values written by older versions can be recognised. */
    val prefix: String

    fun seal(plain: String): String

    /** Returns null when the value cannot be opened, for example after a key was invalidated. */
    fun open(sealed: String): String?

    /** Stores values as they are. Used by JVM tests, where no Android Keystore exists. */
    object Plain : SecretProtector {
        override val prefix = ""
        override fun seal(plain: String) = plain
        override fun open(sealed: String) = sealed
    }
}

/**
 * AES-256-GCM with a non-exportable key held by the Android Keystore, so a copy of the app's files
 * is not enough to recover the pairing identity.
 */
internal class KeystoreSecretProtector(private val alias: String = DEFAULT_ALIAS) :
    SecretProtector {

    override val prefix = "ks1:"

    override fun seal(plain: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val payload = cipher.iv + cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        return prefix + Base64.encodeToString(payload, Base64.NO_WRAP)
    }

    /** The Keystore service can fail for a moment. A second try saves the user a new pairing. */
    override fun open(sealed: String): String? = tryOpen(sealed) ?: run {
        Thread.sleep(RETRY_AFTER_MS)
        tryOpen(sealed)
    }

    private fun tryOpen(sealed: String): String? = runCatching {
        val payload = Base64.decode(sealed.removePrefix(prefix), Base64.NO_WRAP)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val spec = GCMParameterSpec(TAG_BITS, payload, 0, IV_BYTES)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), spec)
        String(cipher.doFinal(payload, IV_BYTES, payload.size - IV_BYTES), Charsets.UTF_8)
    }.getOrNull()

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(PROVIDER).apply { load(null) }
        (keyStore.getKey(alias, null) as? SecretKey)?.let { return it }
        val spec = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER)
            .apply { init(spec) }
            .generateKey()
    }

    private companion object {
        const val PROVIDER = "AndroidKeyStore"
        const val DEFAULT_ALIAS = "atv_pairing_wrap_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val TAG_BITS = 128
        const val IV_BYTES = 12
        const val RETRY_AFTER_MS = 200L
    }
}
