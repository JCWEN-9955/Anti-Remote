package com.monuk7735.nope.remote

import com.monuk7735.nope.remote.infrared.PanasonicIrCodes
import com.monuk7735.nope.remote.infrared.patterns.Panasonic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PanasonicProtocolTest {

    private fun decodeBytesLsbFirst(intervals: List<Int>): IntArray {
        assertEquals("Panasonic Kaseikyo-48 must have 100 intervals", 100, intervals.size)
        val bytes = IntArray(6)
        for (byteIndex in 0 until 6) {
            var value = 0
            for (bitIndex in 0 until 8) {
                val intervalOffset = 2 + (byteIndex * 8 + bitIndex) * 2
                val mark = intervals[intervalOffset]
                val space = intervals[intervalOffset + 1]
                assertEquals("Bit mark should be 432us", 432, mark)
                if (space == 1296) {
                    value = value or (1 shl bitIndex)
                } else {
                    assertEquals("Bit zero space should be 432us", 432, space)
                }
            }
            bytes[byteIndex] = value
        }
        return bytes
    }

    @Test
    fun testHdmi1DiscreteFrameIs48BitsWithCorrectChecksum() {
        val intervals = Panasonic().generate(device = 128, subdevice = 4, function = 176)
        assertEquals(37000, Panasonic.FREQUENCY)
        assertEquals(100, intervals.size)
        assertEquals(3456, intervals[0])
        assertEquals(1728, intervals[1])
        assertEquals(432, intervals[98])
        assertEquals(74736, intervals[99])

        val bytes = decodeBytesLsbFirst(intervals)
        assertEquals(0x02, bytes[0])
        assertEquals(0x20, bytes[1])
        assertEquals(128, bytes[2])
        assertEquals(4, bytes[3])
        assertEquals(176, bytes[4])
        assertEquals(0x80 xor 0x04 xor 0xB0, bytes[5])
        assertEquals(0x34, bytes[5])
    }

    @Test
    fun testPowerToggleFrameIs48BitsWithCorrectChecksum() {
        val intervals = Panasonic().generate(device = 128, subdevice = 0, function = 61)
        assertEquals(100, intervals.size)
        val bytes = decodeBytesLsbFirst(intervals)
        assertEquals(0x02, bytes[0])
        assertEquals(0x20, bytes[1])
        assertEquals(128, bytes[2])
        assertEquals(0, bytes[3])
        assertEquals(61, bytes[4])
        assertEquals(128 xor 0 xor 61, bytes[5])
    }

    @Test
    fun testModernPanasonicMyHomeScreenCodes() {
        val cases = listOf(
            Triple(PanasonicIrCodes.HOME, 9, 149),
            Triple(PanasonicIrCodes.TV_YOUTUBE, 9, 236),
            Triple(PanasonicIrCodes.INPUT_TV_DIGITAL, 2, 48),
        )
        for ((code, expectedSub, expectedFunc) in cases) {
            val intervals = code.toPattern().intervals.toList()
            assertEquals("Interval length mismatch for ${code.id}", 100, intervals.size)
            val bytes = decodeBytesLsbFirst(intervals)
            assertEquals(0x02, bytes[0])
            assertEquals(0x20, bytes[1])
            assertEquals(128, bytes[2])
            assertEquals(expectedSub, bytes[3])
            assertEquals(expectedFunc, bytes[4])
            assertEquals(128 xor expectedSub xor expectedFunc, bytes[5])
        }
    }

    @Test
    fun testAllPanasonicIrCodesGenerateValidPatterns() {
        assertTrue(PanasonicIrCodes.ALL_COMMON_CODES.isNotEmpty())
        for (code in PanasonicIrCodes.ALL_COMMON_CODES) {
            val pattern = code.toPattern()
            assertEquals("Frequency mismatch for ${code.id}", 37000, pattern.frequency)
            assertEquals("Interval length mismatch for ${code.id}", 100, pattern.intervals.size)
            assertTrue(
                "Intervals must be positive for ${code.id}",
                pattern.intervals.all {
                    it > 0
                },
            )
        }
    }
}
