package com.monuk7735.nope.remote

import com.monuk7735.nope.remote.infrared.FlipperIrParser
import com.monuk7735.nope.remote.infrared.IrCodeBook
import com.monuk7735.nope.remote.infrared.IrCodeSet
import com.monuk7735.nope.remote.infrared.IrCsvParser
import com.monuk7735.nope.remote.infrared.RemoteKey
import com.monuk7735.nope.remote.infrared.patterns.Denon
import com.monuk7735.nope.remote.infrared.patterns.IRPatternDecoder
import com.monuk7735.nope.remote.infrared.patterns.NECExtended
import com.monuk7735.nope.remote.infrared.patterns.Protocol
import com.monuk7735.nope.remote.infrared.patterns.RC5
import com.monuk7735.nope.remote.infrared.patterns.RC6Mode0
import com.monuk7735.nope.remote.infrared.patterns.RCA
import com.monuk7735.nope.remote.integrated.TvBrandPreset
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Compares generated signals with codes that are documented for real devices. */
class IrProtocolsTest {

    /** Reads bits from the length of the spaces, in the order in which they are sent. */
    private fun bits(timings: List<Int>, skip: Int, count: Int, threshold: Int): String =
        (0 until count).joinToString("") {
            if (timings[skip + it * 2 + 1] > threshold) "1" else "0"
        }

    private fun necHex(codes: IrCodeSet, key: RemoteKey): String {
        val timings = codes.commandsFor(key).first().toPattern().intervals.toList()
        return bits(timings, skip = 2, count = 32, threshold = 1000).toLong(2)
            .toString(16).uppercase().padStart(8, '0')
    }

    @Test
    fun samsungCodesMatchDocumentedValues() {
        val expected = mapOf(
            RemoteKey.POWER to "E0E040BF",
            RemoteKey.VOLUME_UP to "E0E0E01F",
            RemoteKey.MUTE to "E0E0F00F",
            RemoteKey.HDMI1 to "E0E09768",
            RemoteKey.HOME to "E0E09E61",
        )
        for ((key, hex) in expected) {
            assertEquals(key.name, hex, necHex(IrCodeBook.SAMSUNG_TV, key))
        }
    }

    @Test
    fun lgCodesMatchDocumentedValues() {
        val expected = mapOf(
            RemoteKey.POWER to "20DF10EF",
            RemoteKey.VOLUME_UP to "20DF40BF",
            RemoteKey.OK to "20DF22DD",
            RemoteKey.HDMI1 to "20DF738C",
        )
        for ((key, hex) in expected) {
            assertEquals(key.name, hex, necHex(IrCodeBook.LG_TV, key))
        }
    }

    @Test
    fun sonyPowerMatchesDocumentedValueAndIsSentThreeTimes() {
        val timings =
            IrCodeBook.SONY_TV.commandsFor(RemoteKey.POWER).single().toPattern().intervals
        assertEquals(3 * 26, timings.size)
        // SIRC encodes bits in the length of the marks.
        val code = (0 until 12).joinToString("") { if (timings[2 + it * 2] > 900) "1" else "0" }
        assertEquals("A90", code.toInt(2).toString(16).uppercase())
        assertEquals("Frames repeat every 45 ms", 45_000, timings.take(26).sum())
    }

    @Test
    fun everyBrandUsesItsOwnPowerCode() {
        val signals = TvBrandPreset.entries.mapNotNull { brand ->
            brand.irCodes?.patternsFor(RemoteKey.POWER)?.first()?.intervals?.toList()
        }
        assertEquals("No two brands may share a signal", signals.size, signals.toSet().size)
        assertTrue(signals.size >= 6)
    }

    @Test
    fun everyBuiltInCodeCanBeTransmitted() {
        for (brand in TvBrandPreset.entries) {
            for (key in RemoteKey.entries) {
                for (pattern in brand.irCodes?.patternsFor(key).orEmpty()) {
                    assertTrue("$brand $key", pattern.intervals.all { it > 0 })
                    assertTrue("$brand $key", pattern.intervals.sum() < 2_000_000)
                    assertTrue("$brand $key", pattern.frequency in 30_000..60_000)
                }
            }
        }
    }

    /** These encoders used to send a frame without any data. */
    @Test
    fun rc6AndDenonFramesContainTheirData() {
        for (protocol in listOf<Protocol>(RC6Mode0(), Denon(), RC5(), RCA())) {
            val name = protocol.javaClass.simpleName
            val reference = protocol.generate(4, -1, 12)
            assertNotEquals("$name ignores the function", reference, protocol.generate(4, -1, 13))
            assertNotEquals("$name ignores the device", reference, protocol.generate(5, -1, 12))
        }
    }

    @Test
    fun rc6SendsBitsAsManchesterCode() {
        val timings = RC6Mode0().generate(0, -1, 12)
        assertEquals(listOf(2666, 889), timings.take(2))
        // Expand to half bits: 1 start, 3 mode, a double-width toggle, 16 data bits.
        val halves = timings.drop(2).dropLast(1).flatMapIndexed { index, duration ->
            List(Math.round(duration / 444f)) { index % 2 == 0 }
        }
        val data = (0 until 16).map { halves.getOrElse(12 + it * 2) { false } }
        assertEquals("0000000000001100", data.joinToString("") { if (it) "1" else "0" })
    }

    @Test
    fun denonSendsLeastSignificantBitFirstAndRepeatsInverted() {
        val timings = Denon().generate(2, -1, 0b0000_1101)
        val first = bits(timings, skip = 0, count = 15, threshold = 1300)
        val second = bits(timings, skip = 32, count = 15, threshold = 1300)
        assertEquals("01000" + "10110000" + "00", first)
        assertEquals("01000" + "01001111" + "11", second)
    }

    @Test
    fun rc5SupportsCommandsAbove63() {
        assertNotEquals(RC5().generate(0, -1, 12), RC5().generate(0, -1, 12 + 64))
    }

    @Test
    fun csvHonoursTheSubdeviceOfNec() {
        val csv = "functionname,protocol,device,subdevice,function\nA,NEC1,4,251,8\nB,NEC1,4,9,8"
        val codes = IrCsvParser.parseCsvAndGenerateHex(csv)
        val expected = IrCsvParser.encodeToProntoHex(38000, NECExtended().generate(4, 9, 8))
        assertEquals(expected, codes["B"])
        assertNotEquals(codes["A"], codes["B"])
    }

    @Test
    fun csvSkipsUnsupportedRowsAndMissingColumns() {
        val csv = "functionname,protocol,device,function\nPOWER,NEC1,4,8\nODD,Martian,1,2"
        assertEquals(setOf("POWER"), IrCsvParser.parseCsvAndGenerateHex(csv).keys)
    }

    @Test(expected = IrCsvParser.UnsupportedProtocolException::class)
    fun csvReportsWhenNothingIsSupported() {
        IrCsvParser.parseCsvAndGenerateHex(
            "functionname,protocol,device,subdevice,function\nODD,Martian,1,-1,2",
        )
    }

    @Test
    fun prontoRoundTripKeepsTheSignal() {
        val timings = NECExtended().generate(4, 9, 8)
        val decoded = IRPatternDecoder(IrCsvParser.encodeToProntoHex(38000, timings)).irPattern
        timings.zip(decoded.intervals.toList()).forEach { (expected, actual) ->
            assertEquals(expected.toDouble(), actual.toDouble(), 40.0)
        }
        assertNull(IRPatternDecoder.decodeOrNull("0000 zz"))
        assertNull(IRPatternDecoder.decodeOrNull(""))
    }

    @Test
    fun flipperFilesMatchTheBuiltInCodes() {
        val file = """
            Filetype: IR signals file
            Version: 1
            #
            name: Power
            type: parsed
            protocol: NEC
            address: 04 00 00 00
            command: 08 00 00 00
            #
            name: Source
            type: parsed
            protocol: NECext
            address: 00 7F 00 00
            command: 53 AC 00 00
            #
            name: Tcl_ok
            type: parsed
            protocol: RCA
            address: 0F 00 00 00
            command: 2F 00 00 00
            #
            name: Raw
            type: raw
            frequency: 38000
            duty_cycle: 0.330000
            data: 9000 4500 560 560
            #
            name: Unknown
            type: parsed
            protocol: Nonsense
            address: 01 00 00 00
            command: 01 00 00 00
        """.trimIndent()
        val buttons = FlipperIrParser.parse(file)
        assertEquals(listOf("POWER", "SOURCE", "TCL_OK", "RAW"), buttons.keys.toList())

        fun assertSame(name: String, codes: IrCodeSet, key: RemoteKey) = assertArrayEquals(
            name,
            codes.commandsFor(key).first().toPattern().intervals,
            buttons.getValue(name).intervals,
        )
        assertSame("POWER", IrCodeBook.LG_TV, RemoteKey.POWER)
        assertSame("SOURCE", IrCodeBook.SHARP_TV, RemoteKey.INPUT)
        assertSame("TCL_OK", IrCodeBook.TCL_HISENSE_TV, RemoteKey.OK)
        assertArrayEquals(intArrayOf(9000, 4500, 560, 560), buttons.getValue("RAW").intervals)
    }

    @Test
    fun flipperKaseikyoMatchesThePanasonicEncoder() {
        // Panasonic 128,0,61 (power) as Flipper stores it.
        val file = """
            name: Power
            type: parsed
            protocol: Kaseikyo
            address: 80 02 20 00
            command: D0 03 00 00
        """.trimIndent()
        assertArrayEquals(
            IrCodeBook.PANASONIC_TV.commandsFor(RemoteKey.POWER).first().toPattern().intervals,
            FlipperIrParser.parse(file).getValue("POWER").intervals,
        )
    }
}
