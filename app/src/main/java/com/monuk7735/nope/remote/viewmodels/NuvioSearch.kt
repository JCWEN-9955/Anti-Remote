package com.monuk7735.nope.remote.viewmodels

import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage.RemoteDirection
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage.RemoteKeyCode
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** The few things a search needs from the TV. Tests replace it with a model of the app. */
interface TvControl {
    val currentApp: StateFlow<String?>

    /** Not null while a text field on the TV accepts input. */
    val activeField: StateFlow<String?>

    /** Changes each time the TV reports that a text field became active. */
    val fieldEvents: StateFlow<Int>

    fun back(): Boolean
    suspend fun holdBack()
    fun left(): Boolean
    fun right(): Boolean
    fun down(): Boolean
    fun select(): Boolean
    fun open(link: String): Boolean
}

/**
 * Opens the search field of Nuvio.
 *
 * YouTube and Spotify have links that search. Nuvio only has links to titles, add-ons and parties,
 * so its menu must be operated with keys. Where a key leads depends on the page that is open, and
 * the TV never tells which one that is. Two things it does tell: which app is in front, and whether
 * a text field is active. This class relies on nothing else:
 *
 * 1. Back is pressed until Nuvio closes. The TV reports that, so it cannot be mistaken.
 * 2. Nuvio is opened again and therefore shows its home page.
 * 3. The menu is opened. Search is the entry below Home, or below Discover if that is in the menu.
 * 4. Focus moves right, onto the text field. Focus alone activates it, so nothing is ever selected
 *    on a page that is not known to be the menu.
 *
 * If a step cannot be confirmed, the search stops there.
 */
class NuvioSearch(private val tv: TvControl) {

    private val isInFront: Boolean get() = isNuvio(tv.currentApp.value)

    private suspend fun awaitApp(timeoutMs: Long, isWanted: (String?) -> Boolean): Boolean =
        withTimeoutOrNull(timeoutMs) { tv.currentApp.first(isWanted) } != null

    private suspend fun awaitField(timeoutMs: Long, before: Int): Boolean =
        withTimeoutOrNull(timeoutMs) { tv.fieldEvents.first { it != before } } != null

    /** Returns true once the search field is active. */
    suspend fun openField(): Boolean {
        if (isInFront && tv.activeField.value != null) return true
        // Without reports about the app in front, no step could be confirmed.
        if (tv.currentApp.value == null) return false
        if (!isInFront && !launch()) return false
        if (!close() || !launch()) return false
        return openMenu() && findField()
    }

    private suspend fun launch(): Boolean {
        delay(LAUNCH_PAUSE_MS)
        return tv.open(LINK) && awaitApp(LAUNCH_TIMEOUT_MS, ::isNuvio)
    }

    /** One Back leaves a page, opens the menu, or asks to confirm. In the end the app closes. */
    private suspend fun close(): Boolean {
        repeat(MAX_BACK) {
            if (!tv.back()) return false
            if (awaitApp(BACK_PAUSE_MS) { !isNuvio(it) }) return true
        }
        return false
    }

    /** While Nuvio is still loading, or asks who is watching, Back closes it instead. */
    private suspend fun openMenu(): Boolean {
        for (loadingMs in LOADING_MS) {
            delay(loadingMs)
            tv.holdBack()
            if (!awaitApp(MENU_PAUSE_MS) { !isNuvio(it) }) {
                // Does nothing in the open menu, and opens it if the long press was missed.
                repeat(LEFT_PRESSES) {
                    tv.left()
                    delay(KEY_PAUSE_MS)
                }
                return isInFront
            }
            if (!launch()) return false
        }
        return false
    }

    private suspend fun findField(): Boolean {
        repeat(MENU_ENTRIES) { attempt ->
            if (attempt > 0) {
                // This was Discover. The menu opens at the current page, one entry further down.
                tv.holdBack()
                if (awaitApp(MENU_PAUSE_MS) { !isNuvio(it) }) return false
            }
            // Only reports from now on count. An older one may belong to another page.
            val before = tv.fieldEvents.value
            tv.down()
            delay(FOCUS_PAUSE_MS)
            tv.select()
            // Without voice search the text field has the focus from the start.
            if (awaitField(PAGE_TIMEOUT_MS, before)) return isInFront
            tv.right()
            if (awaitField(FIELD_TIMEOUT_MS, before)) return isInFront
            if (!isInFront) return false
        }
        return false
    }

    companion object {
        const val LINK = "nuvio://"
        private const val MAX_BACK = 14
        private const val LEFT_PRESSES = 6
        private const val MENU_ENTRIES = 2

        private const val KEY_PAUSE_MS = 65L
        private const val FOCUS_PAUSE_MS = 220L

        /** Shorter than the two seconds in which Nuvio waits for a second Back to confirm. */
        private const val BACK_PAUSE_MS = 450L
        private const val MENU_PAUSE_MS = 700L
        private const val PAGE_TIMEOUT_MS = 900L
        private const val FIELD_TIMEOUT_MS = 1_200L
        private const val LAUNCH_PAUSE_MS = 300L
        private const val LAUNCH_TIMEOUT_MS = 8_000L

        /** How long to wait for the home page, and how long if that was too early. */
        private val LOADING_MS = listOf(2_500L, 6_000L)

        fun isNuvio(packageName: String?): Boolean =
            SearchApp.fromPackage(packageName) == SearchApp.NUVIO
    }
}

/** Operates a real TV. */
class ClientTvControl(private val client: AndroidTvClient) : TvControl {
    override val currentApp: StateFlow<String?> get() = client.currentApp
    override val activeField: StateFlow<String?> get() = client.activeImeLabel
    override val fieldEvents: StateFlow<Int> get() = client.fieldEvents

    override fun back() = client.sendKey(RemoteKeyCode.KEYCODE_BACK)
    override fun left() = client.sendKey(RemoteKeyCode.KEYCODE_DPAD_LEFT)
    override fun right() = client.sendKey(RemoteKeyCode.KEYCODE_DPAD_RIGHT)
    override fun down() = client.sendKey(RemoteKeyCode.KEYCODE_DPAD_DOWN)
    override fun select() = client.sendKey(RemoteKeyCode.KEYCODE_DPAD_CENTER)
    override fun open(link: String) = client.sendAppLink(link)

    override suspend fun holdBack() {
        client.sendKey(RemoteKeyCode.KEYCODE_BACK, RemoteDirection.START_LONG)
        try {
            delay(HOLD_MS)
        } finally {
            // Never leave the key held down on the TV, even if the search is cancelled.
            client.sendKey(RemoteKeyCode.KEYCODE_BACK, RemoteDirection.END_LONG)
        }
    }

    private companion object {
        const val HOLD_MS = 750L
    }
}
