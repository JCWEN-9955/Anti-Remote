package com.monuk7735.nope.remote.integrated

import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage

/** What a shortcut's link asks for. */
sealed class LinkTarget {
    data class Key(val code: Remotemessage.RemoteKeyCode) : LinkTarget()
    data class App(val uri: String) : LinkTarget()

    /** Switches the TV itself to its tuner by infrared. */
    object TvTuner : LinkTarget()
}

object AppLinks {
    const val TV_TUNER = "ir://INPUT_TV_DIGITAL"
    private const val KEY_SCHEME = "keycode://"
    private const val PACKAGE_LAUNCH = "market://launch?id="

    /** These address local content or run code, which no app shortcut needs. */
    private val BLOCKED_SCHEMES =
        setOf("javascript", "file", "content", "data", "intent", "android-app")
    private val URI_FORMAT = Regex("^([A-Za-z][A-Za-z0-9+.-]*):\\S*$")
    private val PACKAGE_FORMAT = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")

    fun forKey(code: Remotemessage.RemoteKeyCode): String = KEY_SCHEME + code.name

    fun forPackage(packageName: String): String = PACKAGE_LAUNCH + packageName

    /** Returns null for links that are malformed or not allowed. */
    fun parse(link: String): LinkTarget? {
        val trimmed = link.trim()
        if (trimmed == TV_TUNER) return LinkTarget.TvTuner
        if (trimmed.startsWith(KEY_SCHEME)) {
            val name = trimmed.removePrefix(KEY_SCHEME)
            return Remotemessage.RemoteKeyCode.entries
                .firstOrNull { it.name == name && it != Remotemessage.RemoteKeyCode.UNRECOGNIZED }
                ?.let { LinkTarget.Key(it) }
        }
        val scheme = URI_FORMAT.matchEntire(trimmed)?.groupValues?.get(1)?.lowercase()
        return if (scheme == null || scheme in BLOCKED_SCHEMES) null else LinkTarget.App(trimmed)
    }

    /** Accepts what people paste: a link, a bare web address or a package name. */
    fun normalizeInput(input: String): String? {
        val trimmed = input.trim()
        val candidate = when {
            trimmed.isEmpty() -> return null
            trimmed.contains(":") -> trimmed
            trimmed.contains("/") || trimmed.startsWith("www.") -> "https://$trimmed"
            PACKAGE_FORMAT.matches(trimmed) -> forPackage(trimmed)
            else -> return null
        }
        return candidate.takeIf { parse(it) != null }
    }

    fun isLoginUrlSafe(url: String): Boolean = url.startsWith("https://", ignoreCase = true)
}
