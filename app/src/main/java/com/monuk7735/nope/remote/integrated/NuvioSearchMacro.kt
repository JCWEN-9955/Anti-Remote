package com.monuk7735.nope.remote.integrated

import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage
import kotlinx.coroutines.delay

interface NuvioRemoteActions {
    fun isConnected(): Boolean
    fun currentApp(): String?
    fun activeImeLabel(): String?
    fun sendKey(
        keyCode: Remotemessage.RemoteKeyCode,
        direction: Remotemessage.RemoteDirection = Remotemessage.RemoteDirection.SHORT,
    )
    fun sendAppLink(appLink: String): Boolean
    fun sendTextAndEnter(text: String, delayMs: Long = 280L, useEnterKey: Boolean = true): Boolean
}

data class NuvioSearchConfig(
    val maxAttempts: Int = 2,
    val homeSettleMs: Long = 600L,
    val launchMinWaitMs: Long = 1000L,
    val launchMaxWaitMs: Long = 2200L,
    val launchPostAppSettleMs: Long = 400L,
    val longBackHoldMs: Long = 750L,
    val postLongBackMs: Long = 350L,
    val sidebarLeftSweepCount: Int = 6,
    val sidebarUpResetCount: Int = 5,
    val dpadStepMs: Long = 70L,
    val postSidebarSettleMs: Long = 220L,
    val postDownMs: Long = 200L,
    val postSearchOpenMs: Long = 650L,
    val postRightMs: Long = 220L,
    val imeFocusTimeoutMs: Long = 1800L,
    val imePollIntervalMs: Long = 100L,
    val retryExtraSettleMs: Long = 250L,
    val preSubmitSettleMs: Long = 180L,
    val submitEnterDelayMs: Long = 280L,
)

enum class NuvioSearchStatus {
    NOT_CONNECTED,
    SUBMITTED_FAST_PATH,
    FOCUSED_ALREADY,
    SUBMITTED_AFTER_NAV,
    FOCUSED_AFTER_NAV,
    FOCUS_TIMEOUT,
}

data class NuvioSearchResult(val status: NuvioSearchStatus, val attempts: Int)

object NuvioSearchMacro {
    const val NUVIO_APP_LINK = "nuvio://"

    fun isNuvioApp(pkg: String?): Boolean = pkg?.contains("nuvio", ignoreCase = true) == true

    fun isNuvioImeFocused(actions: NuvioRemoteActions): Boolean {
        val imeActive = !actions.activeImeLabel().isNullOrEmpty()
        val pkg = actions.currentApp()
        return imeActive && (pkg.isNullOrBlank() || isNuvioApp(pkg))
    }

    suspend fun execute(
        actions: NuvioRemoteActions,
        query: String,
        config: NuvioSearchConfig = NuvioSearchConfig(),
        onAttempt: (attempt: Int, maxAttempts: Int) -> Unit = { _, _ -> },
        delayFn: suspend (Long) -> Unit = { delay(it) },
    ): NuvioSearchResult {
        if (!actions.isConnected()) {
            return NuvioSearchResult(NuvioSearchStatus.NOT_CONNECTED, attempts = 0)
        }

        val trimmed = query.trim()

        // Fast path: already inside Nuvio with an active IME input field
        if (isNuvioApp(actions.currentApp()) && !actions.activeImeLabel().isNullOrEmpty()) {
            return if (trimmed.isNotEmpty()) {
                actions.sendTextAndEnter(
                    text = trimmed,
                    delayMs = 260L,
                    useEnterKey = true,
                )
                NuvioSearchResult(NuvioSearchStatus.SUBMITTED_FAST_PATH, attempts = 0)
            } else {
                NuvioSearchResult(NuvioSearchStatus.FOCUSED_ALREADY, attempts = 0)
            }
        }

        val maxAttempts = config.maxAttempts.coerceAtLeast(1)
        val pollStep = config.imePollIntervalMs.coerceAtLeast(1L)

        for (attempt in 1..maxAttempts) {
            onAttempt(attempt, maxAttempts)
            val extraDelay = if (attempt > 1) config.retryExtraSettleMs else 0L

            // Solution 1: reset origin via HOME, then launch Nuvio from a deterministic state
            actions.sendKey(Remotemessage.RemoteKeyCode.KEYCODE_HOME)
            delayFn(config.homeSettleMs + extraDelay)
            actions.sendAppLink(NUVIO_APP_LINK)
            delayFn(config.launchMinWaitMs + extraDelay)

            var launchWaited = 0L
            while (launchWaited < config.launchMaxWaitMs && !isNuvioApp(actions.currentApp())) {
                delayFn(pollStep)
                launchWaited += pollStep
            }
            delayFn(config.launchPostAppSettleMs)

            // Open sidebar from root route, sweep left, and reset cursor to top (index 0 = Home)
            actions.sendKey(
                Remotemessage.RemoteKeyCode.KEYCODE_BACK,
                Remotemessage.RemoteDirection.START_LONG,
            )
            delayFn(config.longBackHoldMs)
            actions.sendKey(
                Remotemessage.RemoteKeyCode.KEYCODE_BACK,
                Remotemessage.RemoteDirection.END_LONG,
            )
            delayFn(config.postLongBackMs)

            repeat(config.sidebarLeftSweepCount) {
                actions.sendKey(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_LEFT)
                delayFn(config.dpadStepMs)
            }
            repeat(config.sidebarUpResetCount) {
                actions.sendKey(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_UP)
                delayFn(config.dpadStepMs)
            }
            delayFn(config.postSidebarSettleMs)

            // Sidebar order: Home (0) -> Search (1)
            actions.sendKey(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_DOWN)
            delayFn(config.postDownMs)
            actions.sendKey(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER)
            delayFn(config.postSearchOpenMs + extraDelay)

            // Move from Voice button to TextField unless IME focus is already active
            if (!isNuvioImeFocused(actions)) {
                actions.sendKey(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT)
                delayFn(config.postRightMs)
                actions.sendKey(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER)
            }

            // Solution 2: wait for confirmed IME focus before submitting; otherwise retry from HOME
            var imeWaited = 0L
            var focused = isNuvioImeFocused(actions)
            while (!focused && imeWaited < config.imeFocusTimeoutMs) {
                delayFn(pollStep)
                imeWaited += pollStep
                focused = isNuvioImeFocused(actions)
            }

            if (focused) {
                delayFn(config.preSubmitSettleMs)
                return if (trimmed.isNotEmpty()) {
                    actions.sendTextAndEnter(
                        text = trimmed,
                        delayMs = config.submitEnterDelayMs,
                        useEnterKey = true,
                    )
                    NuvioSearchResult(NuvioSearchStatus.SUBMITTED_AFTER_NAV, attempts = attempt)
                } else {
                    NuvioSearchResult(NuvioSearchStatus.FOCUSED_AFTER_NAV, attempts = attempt)
                }
            }
        }

        // Never blindly inject text or ENTER when IME focus was not confirmed
        return NuvioSearchResult(NuvioSearchStatus.FOCUS_TIMEOUT, attempts = maxAttempts)
    }
}
