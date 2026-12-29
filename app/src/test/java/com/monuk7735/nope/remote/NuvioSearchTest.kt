package com.monuk7735.nope.remote

import com.monuk7735.nope.remote.viewmodels.NuvioSearch
import com.monuk7735.nope.remote.viewmodels.TvControl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Runs the search against a model of Nuvio TV, written after its source: pages on a stack, a menu
 * that only the main pages have and that opens at the current entry, Back that leaves a page, opens
 * the menu, or closes the app, and a text field that becomes active as soon as it has the focus.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NuvioSearchTest {

    private class FakeNuvio(
        private val scope: CoroutineScope,
        private val clock: () -> Long,
        private val confirmsExit: Boolean = false,
        private val hasDiscoverInMenu: Boolean = false,
        private val hasVoiceSearch: Boolean = true,
        private val asksForProfile: Boolean = false,
        private val loadingMs: Long = 1_500L,
        private val reportsApp: Boolean = true,
    ) : TvControl {
        override val currentApp = MutableStateFlow<String?>(null)
        override val activeField = MutableStateFlow<String?>(null)
        override val fieldEvents = MutableStateFlow(0)

        /** Titles that were opened or played by a stray key. This must never happen. */
        val strayClicks = mutableListOf<String>()
        var launches = 0

        private val menu = listOfNotNull(
            "home",
            "discover".takeIf { hasDiscoverInMenu },
            "search",
            "library",
            "calendar",
            "settings",
        )
        private var pages = mutableListOf<String>()
        private var menuFocus: Int? = null
        private var lastExitRequest = -10_000L
        private var isLoading = false
        private var loading: Job? = null

        private fun report(app: String) {
            // The TV needs a moment to notice another app.
            scope.launch {
                delay(200)
                if (reportsApp) currentApp.value = app
            }
        }

        fun startOn(vararg stack: String) {
            pages = stack.toMutableList()
            if (reportsApp) currentApp.value = NUVIO
        }

        fun startOnLauncher(vararg stackInBackground: String) {
            pages = stackInBackground.toMutableList()
            isHidden = true
            if (reportsApp) currentApp.value = LAUNCHER
        }

        private var isHidden = false
        private val page: String? get() = pages.lastOrNull().takeIf { !isHidden && !isLoading }
        private val isMainPage: Boolean get() = page in menu

        private fun closeApp() {
            pages.clear()
            menuFocus = null
            loading?.cancel()
            isLoading = false
            isHidden = true
            activeField.value = null
            report(LAUNCHER)
        }

        private fun focusField() {
            activeField.value = "text"
            fieldEvents.value++
        }

        override fun open(link: String): Boolean {
            assertEquals("nuvio://", link)
            launches++
            isHidden = false
            if (pages.isEmpty()) {
                isLoading = true
                loading = scope.launch {
                    delay(loadingMs)
                    pages = mutableListOf(if (asksForProfile) "profiles" else "home")
                    isLoading = false
                }
            }
            report(NUVIO)
            return true
        }

        override fun back(): Boolean {
            when {
                isHidden -> Unit
                isLoading || page == "profiles" -> closeApp()
                isMainPage && menuFocus == null -> menuFocus = menu.indexOf(page)
                isMainPage -> {
                    if (!confirmsExit || clock() - lastExitRequest < 2_000L) {
                        closeApp()
                    } else {
                        lastExitRequest = clock()
                    }
                }
                else -> pages.removeAt(pages.lastIndex)
            }
            return true
        }

        override suspend fun holdBack() {
            delay(750)
            if (isMainPage && menuFocus == null) menuFocus = menu.indexOf(page) else back()
        }

        override fun left(): Boolean {
            if (isMainPage && menuFocus == null) menuFocus = menu.indexOf(page)
            return true
        }

        override fun right(): Boolean {
            if (page == "search" && menuFocus == null && activeField.value == null) focusField()
            return true
        }

        override fun down(): Boolean {
            menuFocus = menuFocus?.let { minOf(it + 1, menu.lastIndex) }
            return true
        }

        override fun select(): Boolean {
            val target = menuFocus
            if (target == null) {
                page?.let { strayClicks += it }
                return true
            }
            menuFocus = null
            pages = if (menu[target] == "home") {
                mutableListOf("home")
            } else {
                mutableListOf("home", menu[target])
            }
            if (menu[target] == "search" && !hasVoiceSearch) focusField()
            return true
        }
    }

    private fun TestScope.nuvio(
        confirmsExit: Boolean = false,
        hasDiscoverInMenu: Boolean = false,
        hasVoiceSearch: Boolean = true,
        asksForProfile: Boolean = false,
        loadingMs: Long = 1_500L,
        reportsApp: Boolean = true,
    ) = FakeNuvio(
        backgroundScope,
        { currentTime },
        confirmsExit,
        hasDiscoverInMenu,
        hasVoiceSearch,
        asksForProfile,
        loadingMs,
        reportsApp,
    )

    @Test
    fun reachesTheSearchFieldFromEveryPage() {
        val starts = listOf(
            listOf("home"),
            listOf("home", "library"),
            listOf("home", "settings"),
            listOf("home", "search"),
            listOf("home", "detail"),
            listOf("home", "library", "detail", "streams", "player"),
            listOf("home", "search", "detail", "cast", "detail", "streams", "player"),
        )
        for (start in starts) {
            for (confirmsExit in listOf(false, true)) {
                for (hasDiscover in listOf(false, true)) {
                    for (hasVoice in listOf(false, true)) {
                        runTest {
                            val tv = nuvio(confirmsExit, hasDiscover, hasVoice)
                            tv.startOn(*start.toTypedArray())
                            val case = "$start confirm=$confirmsExit $hasDiscover $hasVoice"
                            assertTrue(case, NuvioSearch(tv).openField())
                            assertEquals(case, emptyList<String>(), tv.strayClicks)
                            assertEquals(case, "text", tv.activeField.value)
                        }
                    }
                }
            }
        }
    }

    @Test
    fun worksWhenNuvioIsClosedOrWaitsInTheBackground() {
        for (background in listOf(emptyList(), listOf("home", "detail", "player"))) {
            runTest {
                val tv = nuvio()
                tv.startOnLauncher(*background.toTypedArray())
                assertTrue(NuvioSearch(tv).openField())
                assertEquals(emptyList<String>(), tv.strayClicks)
            }
        }
    }

    @Test
    fun waitsLongerWhenTheTvIsSlow() = runTest {
        val tv = nuvio(loadingMs = 5_000L)
        tv.startOn("home", "detail")
        assertTrue(NuvioSearch(tv).openField())
        assertEquals(emptyList<String>(), tv.strayClicks)
    }

    @Test
    fun usesAnActiveFieldRightAway() = runTest {
        val tv = nuvio()
        tv.startOn("home", "search")
        tv.activeField.value = "text"
        assertTrue(NuvioSearch(tv).openField())
        assertEquals(0, tv.launches)
        assertEquals(0L, currentTime)
    }

    @Test
    fun stopsAtTheProfileSelectionWithoutChoosingOne() = runTest {
        val tv = nuvio(asksForProfile = true)
        tv.startOn("home")
        assertFalse(NuvioSearch(tv).openField())
        assertEquals(emptyList<String>(), tv.strayClicks)
    }

    @Test
    fun doesNothingWhenTheTvDoesNotReportItsApp() = runTest {
        val tv = nuvio(reportsApp = false)
        tv.startOn("home", "detail")
        assertFalse(NuvioSearch(tv).openField())
        assertEquals(emptyList<String>(), tv.strayClicks)
        assertEquals(0, tv.launches)
    }

    private companion object {
        const val NUVIO = "com.nuvio.tv"
        const val LAUNCHER = "com.google.android.apps.tv.launcherx"
    }
}
