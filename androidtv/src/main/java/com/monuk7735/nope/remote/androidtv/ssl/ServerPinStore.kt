package com.monuk7735.nope.remote.androidtv.ssl

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest
import java.security.cert.X509Certificate

/** Minimal key-value storage so the pinning rules can be tested on the JVM. */
interface PinStorage {
    fun read(key: String): String?
    fun write(key: String, value: String?)
    fun clear()
}

/**
 * Remembers which TV answered at an address.
 *
 * Android TV devices use self-signed certificates, so there is no authority to check them against.
 * Pairing does authenticate the certificate, because the PIN is derived from both public keys.
 * This store keeps that result: once a device is known, a different key at the same address is
 * rejected until the user pairs again, which stops another machine on the network from posing as
 * the TV and collecting typed text.
 */
class ServerPinStore(private val storage: PinStorage) {

    enum class Verdict { TRUSTED, FIRST_USE, MISMATCH }

    @Synchronized
    fun check(host: String, certificate: X509Certificate): Verdict {
        val known = storage.read(pinKey(host)) ?: return Verdict.FIRST_USE
        return when {
            known == fingerprint(certificate) -> Verdict.TRUSTED
            // The pairing port may use another key than the remote port. Accept the first
            // connection that follows a successful pairing, then hold on to that key.
            storage.read(freshKey(host)) != null -> Verdict.FIRST_USE
            else -> Verdict.MISMATCH
        }
    }

    /** Call once the device accepted this client, never merely because it answered. */
    @Synchronized
    fun confirm(host: String, certificate: X509Certificate) {
        storage.write(pinKey(host), fingerprint(certificate))
        storage.write(freshKey(host), null)
    }

    @Synchronized
    fun onPaired(host: String, certificate: X509Certificate) {
        storage.write(pinKey(host), fingerprint(certificate))
        storage.write(freshKey(host), "1")
    }

    @Synchronized
    fun clear() = storage.clear()

    private fun pinKey(host: String) = "pin:${host.trim().lowercase()}"

    private fun freshKey(host: String) = "fresh:${host.trim().lowercase()}"

    companion object {
        @Volatile
        private var instance: ServerPinStore? = null

        fun getInstance(context: Context): ServerPinStore = instance ?: synchronized(this) {
            instance ?: ServerPinStore(PreferencesPinStorage(context.applicationContext))
                .also { instance = it }
        }

        /** SHA-256 over the public key, so a renewed certificate with the same key still matches. */
        fun fingerprint(certificate: X509Certificate): String = MessageDigest.getInstance("SHA-256")
            .digest(certificate.publicKey.encoded)
            .joinToString("") { "%02x".format(it) }
    }
}

internal class PreferencesPinStorage(context: Context) : PinStorage {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("androidtv_server_pins", Context.MODE_PRIVATE)

    override fun read(key: String): String? = prefs.getString(key, null)

    override fun write(key: String, value: String?) {
        prefs.edit().apply { if (value == null) remove(key) else putString(key, value) }.apply()
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }
}

internal class InMemoryPinStorage : PinStorage {
    private val values = HashMap<String, String>()

    override fun read(key: String): String? = values[key]

    override fun write(key: String, value: String?) {
        if (value == null) values.remove(key) else values[key] = value
    }

    override fun clear() = values.clear()
}
