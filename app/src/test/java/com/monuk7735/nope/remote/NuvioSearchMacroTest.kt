package com.monuk7735.nope.remote

import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage
import com.monuk7735.nope.remote.integrated.NuvioRemoteActions
import com.monuk7735.nope.remote.integrated.NuvioSearchConfig
import com.monuk7735.nope.remote.integrated.NuvioSearchMacro
import com.monuk7735.nope.remote.integrated.NuvioSearchStatus
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NuvioSearchMacroTest {

    private class FakeNuvioActions(
        var connected: Boolean = true,
        var app: String? = null,
        var imeLabel: String? = null,
        private val onKey: (
            FakeNuvioActions,
            Remotemessage.RemoteKeyCode,
            Remotemessage.RemoteDirection,
        ) -> Unit = { _, _, _ -> },
        private val onAppLink: (FakeNuvioActions, String) -> Unit = { _, _ -> },
    ) : NuvioRemoteActions {

        val keys = mutableListOf<Pair<Remotemessage.RemoteKeyCode, Remotemessage.RemoteDirection>>()
        val appLinks = mutableListOf<String>()
        val submittedTexts = mutableListOf<String>()

        override fun isConnected(): Boolean = connected
        override fun currentApp(): String? = app
        override fun activeImeLabel(): String? = imeLabel

        override fun sendKey(
            keyCode: Remotemessage.RemoteKeyCode,
            direction: Remotemessage.RemoteDirection,
        ) {
            keys.add(keyCode to direction)
            onKey(this, keyCode, direction)
        }

        override fun sendAppLink(appLink: String): Boolean {
            appLinks.add(appLink)
            onAppLink(this, appLink)
            return true
        }

        override fun sendTextAndEnter(text: String, delayMs: Long, useEnterKey: Boolean): Boolean {
            submittedTexts.add(text)
            return true
        }
    }

    private val fastConfig = NuvioSearchConfig(
        maxAttempts = 2,
        launchMaxWaitMs = 200L,
        imeFocusTimeoutMs = 300L,
        imePollIntervalMs = 50L,
    )

    @Test
    fun testNotConnectedReturnsImmediatelyWithNoActions() = runBlocking {
        val fake = FakeNuvioActions(connected = false)
        val result = NuvioSearchMacro.execute(fake, "dune", fastConfig, delayFn = {})

        assertEquals(NuvioSearchStatus.NOT_CONNECTED, result.status)
        assertEquals(0, result.attempts)
        assertTrue(fake.keys.isEmpty())
        assertTrue(fake.appLinks.isEmpty())
        assertTrue(fake.submittedTexts.isEmpty())
    }

    @Test
    fun testFastPathWhenNuvioForegroundAndImeFocusedSkipsHomeAndNavigation() = runBlocking {
        val fake = FakeNuvioActions(app = "com.nuvio.tv", imeLabel = "Search")
        val result = NuvioSearchMacro.execute(fake, "  inception  ", fastConfig, delayFn = {})

        assertEquals(NuvioSearchStatus.SUBMITTED_FAST_PATH, result.status)
        assertEquals(0, result.attempts)
        assertTrue(fake.keys.isEmpty())
        assertTrue(fake.appLinks.isEmpty())
        assertEquals(listOf("inception"), fake.submittedTexts)
    }

    @Test
    fun testSolution1ResetsViaHomeAndSidebarTopEvenWhenAlreadyInNuvioWithoutFocus() = runBlocking {
        var rightPressed = false
        val fake = FakeNuvioActions(
            app = "com.nuvio.tv",
            imeLabel = null,
            onKey = { self, key, _ ->
                if (key == Remotemessage.RemoteKeyCode.KEYCODE_HOME) {
                    self.app = "com.google.android.apps.tv.launcherx"
                    self.imeLabel = null
                } else if (key == Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT) {
                    rightPressed = true
                } else if (
                    key == Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER &&
                    rightPressed
                ) {
                    self.imeLabel = "Search"
                }
            },
            onAppLink = { self, link ->
                if (link == NuvioSearchMacro.NUVIO_APP_LINK) {
                    self.app = "com.nuvio.tv"
                }
            },
        )

        val result = NuvioSearchMacro.execute(fake, "interstellar", fastConfig, delayFn = {})

        assertEquals(NuvioSearchStatus.SUBMITTED_AFTER_NAV, result.status)
        assertEquals(1, result.attempts)
        assertEquals(Remotemessage.RemoteKeyCode.KEYCODE_HOME, fake.keys.first().first)
        assertEquals(listOf("nuvio://"), fake.appLinks)

        val keyCodes = fake.keys.map { it.first }
        val lastUpIdx = keyCodes.lastIndexOf(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_UP)
        val downIdx = keyCodes.indexOf(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_DOWN)
        assertTrue("Expected DPAD_UP sidebar reset before DPAD_DOWN", lastUpIdx in 0 until downIdx)
        assertEquals(listOf("interstellar"), fake.submittedTexts)
    }

    @Test
    fun testSolution2RetriesFromHomeWhenFirstAttemptMissesImeFocus() = runBlocking {
        var homeCount = 0
        var rightCount = 0
        val attemptsSeen = mutableListOf<Int>()
        val fake = FakeNuvioActions(
            app = "com.google.android.apps.tv.launcherx",
            onKey = { self, key, _ ->
                when (key) {
                    Remotemessage.RemoteKeyCode.KEYCODE_HOME -> {
                        homeCount++
                        self.app = "com.google.android.apps.tv.launcherx"
                        self.imeLabel = null
                    }
                    Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT -> rightCount++
                    Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER -> {
                        if (homeCount == 2 && rightCount == 2) {
                            self.imeLabel = "Search"
                        }
                    }
                    else -> Unit
                }
            },
            onAppLink = { self, link ->
                if (link == NuvioSearchMacro.NUVIO_APP_LINK) {
                    self.app = "com.nuvio.tv"
                }
            },
        )

        val result = NuvioSearchMacro.execute(
            actions = fake,
            query = "oppenheimer",
            config = fastConfig,
            onAttempt = { attempt, _ -> attemptsSeen.add(attempt) },
            delayFn = {},
        )

        assertEquals(NuvioSearchStatus.SUBMITTED_AFTER_NAV, result.status)
        assertEquals(2, result.attempts)
        assertEquals(listOf(1, 2), attemptsSeen)
        assertEquals(2, homeCount)
        assertEquals(listOf("oppenheimer"), fake.submittedTexts)
    }

    @Test
    fun testSolution2AbortsWithoutBlindSubmitWhenImeNeverFocuses() = runBlocking {
        val fake = FakeNuvioActions(
            app = "com.nuvio.tv",
            imeLabel = null,
            onKey = { self, key, _ ->
                if (key == Remotemessage.RemoteKeyCode.KEYCODE_HOME) {
                    self.app = "com.google.android.apps.tv.launcherx"
                }
            },
            onAppLink = { self, link ->
                if (link == NuvioSearchMacro.NUVIO_APP_LINK) {
                    self.app = "com.nuvio.tv"
                }
            },
        )

        val result = NuvioSearchMacro.execute(fake, "avatar", fastConfig, delayFn = {})

        assertEquals(NuvioSearchStatus.FOCUS_TIMEOUT, result.status)
        assertEquals(2, result.attempts)
        assertTrue(
            "Must never blindly submit text without IME focus",
            fake.submittedTexts.isEmpty(),
        )
    }

    @Test
    fun testEmptyQueryFocusesSearchBoxWithoutSubmittingText() = runBlocking {
        var rightPressed = false
        val fake = FakeNuvioActions(
            app = "com.google.android.apps.tv.launcherx",
            onKey = { self, key, _ ->
                if (key == Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT) {
                    rightPressed = true
                } else if (
                    key == Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER &&
                    rightPressed
                ) {
                    self.imeLabel = "Search"
                }
            },
            onAppLink = { self, link ->
                if (link == NuvioSearchMacro.NUVIO_APP_LINK) {
                    self.app = "com.nuvio.tv"
                }
            },
        )

        val result = NuvioSearchMacro.execute(fake, "   ", fastConfig, delayFn = {})

        assertEquals(NuvioSearchStatus.FOCUSED_AFTER_NAV, result.status)
        assertEquals(1, result.attempts)
        assertTrue(fake.submittedTexts.isEmpty())
    }
}
