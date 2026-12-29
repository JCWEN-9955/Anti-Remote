package com.monuk7735.nope.remote

import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage.RemoteKeyCode
import com.monuk7735.nope.remote.database.Converters
import com.monuk7735.nope.remote.infrared.RemoteKey
import com.monuk7735.nope.remote.infrared.SavedRemoteCodeSource
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.infrared.patterns.IRPatternType
import com.monuk7735.nope.remote.integrated.AppLinks
import com.monuk7735.nope.remote.integrated.AppShortcutPresets
import com.monuk7735.nope.remote.integrated.LinkTarget
import com.monuk7735.nope.remote.models.database.RemoteButtonDBModel
import com.monuk7735.nope.remote.models.database.RemoteDataDBModel
import com.monuk7735.nope.remote.ui.library.Cell
import com.monuk7735.nope.remote.ui.library.GridLayout
import com.monuk7735.nope.remote.ui.library.StandardLayout
import com.monuk7735.nope.remote.ui.library.allButtons
import com.monuk7735.nope.remote.ui.library.gridLayout
import com.monuk7735.nope.remote.ui.library.parseCodeNumber
import com.monuk7735.nope.remote.ui.library.rankNames
import com.monuk7735.nope.remote.ui.library.withLayout
import com.monuk7735.nope.remote.ui.remote.dpadKeyAt
import com.monuk7735.nope.remote.ui.remote.isPlausibleHost
import java.util.Date
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutAndLinksTest {

    private fun button(name: String) = RemoteButtonDBModel(
        offsetX = 0f,
        offsetY = 0f,
        name = name,
        irPattern = IRPattern(IRPatternType.Intervals, 38000, intArrayOf(100, 200)),
    )

    private fun remote(buttons: List<RemoteButtonDBModel>) = RemoteDataDBModel(
        id = 1,
        name = "Remote",
        brand = "Brand",
        type = "TV",
        added = Date(0),
        onScreenRemoteButtonDBS = emptyList(),
        offScreenRemoteButtonDBS = buttons,
    )

    @Test
    fun savingALayoutKeepsEveryButtonIncludingDigits() {
        val names = listOf("POWER", "VOL+", "VOL-", "OK", "UP", "DOWN") + (0..9).map { "$it" }
        val original = remote(names.map(::button))
        val layout = StandardLayout.arrange(original.allButtons)
        val saved = original.withLayout(layout)
        assertEquals(names.toSet(), saved.allButtons.map { it.name }.toSet())
        assertEquals(10, saved.offScreenRemoteButtonDBS.count { it.getDigitValue() != null })
        assertEquals(layout, saved.gridLayout())
    }

    @Test
    fun movingAKeyOntoAnotherSwapsThem() {
        val layout = GridLayout.of(5, 5, listOf("a" to Cell(0, 0), "b" to Cell(1, 0)))
        val moved = layout.move("a", Cell(1, 0))
        assertEquals(Cell(1, 0), moved.cells["a"])
        assertEquals(Cell(0, 0), moved.cells["b"])
    }

    @Test
    fun reservedCornersAndOutsideCellsAreRefused() {
        val layout = GridLayout.of(5, 5, listOf("a" to Cell(2, 2)))
        for (target in listOf(Cell(0, 4), Cell(4, 4), Cell(5, 0), Cell(0, -1))) {
            assertEquals(layout, layout.move("a", target))
        }
    }

    @Test
    fun shrinkingTheGridReleasesKeysInsteadOfLosingThem() {
        val layout = GridLayout.of(5, 5, listOf("a" to Cell(4, 1), "b" to Cell(0, 0)))
        assertEquals(setOf("b"), layout.resize(3, 5).cells.keys)
    }

    @Test
    fun aFullGridAcceptsNoMoreKeys() {
        var layout = GridLayout.of(2, 2, emptyList())
        for (id in listOf("a", "b", "c")) layout = layout.add(id)
        assertEquals(setOf("a", "b"), layout.cells.keys)
        assertTrue(layout.isFull)
    }

    @Test
    fun overlappingStoredPositionsAreRepaired() {
        val layout = GridLayout.of(5, 5, listOf("a" to Cell(1, 1), "b" to Cell(1, 1)))
        assertEquals(setOf("a"), layout.cells.keys)
    }

    @Test
    fun readsPatternsWrittenByShrunkReleases() {
        val stored = """[{"id":"x","offsetX":0,"offsetY":0,"name":"POWER","irPattern":""" +
            """{"d":"Cycles","e":40000,"f":[96,24],"g":[2400,600],"h":[96,24]}}]"""
        val pattern = Converters().toListRemoteButtonDBModel(stored).single().irPattern
        assertEquals(IRPatternType.Cycles, pattern.irPatternType)
        assertEquals(40000, pattern.frequency)
        assertArrayEquals(intArrayOf(96, 24), pattern.data)
        assertArrayEquals(intArrayOf(2400, 600), pattern.intervals)
    }

    @Test
    fun readsPatternsWrittenByDebugBuildsAndWritesACompactForm() {
        val converters = Converters()
        val stored = """[{"id":"x","offsetX":0,"offsetY":0,"name":"A","irPattern":""" +
            """{"irPatternType":"Intervals","frequency":38000,"data":[9,4],""" +
            """"intervals":[9,4],"cycles":[0,0]}}]"""
        val buttons = converters.toListRemoteButtonDBModel(stored)
        assertArrayEquals(intArrayOf(9, 4), buttons.single().irPattern.intervals)
        val written = converters.fromListRemoteButtonDBModel(buttons)
        assertFalse(written.contains("cycles"))
        assertArrayEquals(
            intArrayOf(9, 4),
            converters.toListRemoteButtonDBModel(written).single().irPattern.data,
        )
    }

    @Test
    fun savedRemotesAreMatchedByCommonNames() {
        val source = SavedRemoteCodeSource(remote(listOf(button("Vol_up"), button("CH +"))))
        assertEquals(1, source.patternsFor(RemoteKey.VOLUME_UP).size)
        assertEquals(1, source.patternsFor(RemoteKey.CHANNEL_UP).size)
        assertTrue(source.patternsFor(RemoteKey.VOLUME_DOWN).isEmpty())
    }

    @Test
    fun linksAreParsedAndDangerousSchemesBlocked() {
        assertEquals(
            LinkTarget.Key(RemoteKeyCode.KEYCODE_TV),
            AppLinks.parse("keycode://KEYCODE_TV"),
        )
        assertEquals(LinkTarget.TvTuner, AppLinks.parse("ir://INPUT_TV_DIGITAL"))
        assertNull(AppLinks.parse("keycode://KEYCODE_NOPE"))
        for (link in listOf("javascript:alert(1)", "FILE:///etc", "intent://x", "no link", "")) {
            assertNull(link, AppLinks.parse(link))
        }
        for (preset in AppShortcutPresets.ALL_PRESETS) {
            assertNotNull(preset.id, AppLinks.parse(preset.appLink))
        }
    }

    @Test
    fun pastedInputBecomesALink() {
        assertEquals("https://www.example.com/a", AppLinks.normalizeInput(" www.example.com/a "))
        assertEquals("market://launch?id=com.example.tv", AppLinks.normalizeInput("com.example.tv"))
        assertEquals("litv://", AppLinks.normalizeInput("litv://"))
        assertNull(AppLinks.normalizeInput("hello"))
    }

    @Test
    fun hostsAreChecked() {
        for (host in listOf("192.168.1.10", "tv.local", "fd00::1", " 10.0.0.1 ")) {
            assertTrue(host, isPlausibleHost(host))
        }
        for (host in listOf("", "192.168.1", "192.168.1.300", "-tv", "a b", "1.2.3.4.5")) {
            assertFalse(host, isPlausibleHost(host))
        }
    }

    @Test
    fun everyPointOfTheDpadBelongsToTheNearestKey() {
        assertEquals(RemoteKey.OK, dpadKeyAt(100f, 100f, 200f))
        assertEquals(RemoteKey.UP, dpadKeyAt(100f, 10f, 200f))
        assertEquals(RemoteKey.RIGHT, dpadKeyAt(190f, 100f, 200f))
        assertEquals(RemoteKey.DOWN, dpadKeyAt(100f, 190f, 200f))
        assertEquals(RemoteKey.LEFT, dpadKeyAt(10f, 100f, 200f))
        assertEquals(RemoteKey.UP, dpadKeyAt(140f, 40f, 200f))
        assertNull(dpadKeyAt(2f, 2f, 200f))
    }

    @Test
    fun likelyNamesComeFirst() {
        val names = listOf("3331_DVB-T", "Amplifier", "HDTV", "TV", "TV Tuner")
        assertEquals("TV", rankNames(names, "").first())
        assertEquals(listOf("TV", "TV Tuner", "HDTV"), rankNames(names, " tv "))
    }

    @Test
    fun codeNumbersAcceptDecimalAndHex() {
        assertEquals(16, parseCodeNumber("16"))
        assertEquals(22, parseCodeNumber("0x16"))
        assertNull(parseCodeNumber("1G"))
        assertNull(parseCodeNumber(""))
    }
}
