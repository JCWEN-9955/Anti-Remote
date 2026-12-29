package com.monuk7735.nope.remote.infrared

import com.monuk7735.nope.remote.infrared.patterns.Aiwa
import com.monuk7735.nope.remote.infrared.patterns.Denon
import com.monuk7735.nope.remote.infrared.patterns.IRPatternDecoder
import com.monuk7735.nope.remote.infrared.patterns.JVC
import com.monuk7735.nope.remote.infrared.patterns.Mitsubishi
import com.monuk7735.nope.remote.infrared.patterns.NEC48k
import com.monuk7735.nope.remote.infrared.patterns.NECExtended
import com.monuk7735.nope.remote.infrared.patterns.NECSamsung
import com.monuk7735.nope.remote.infrared.patterns.NECSamsungExtended
import com.monuk7735.nope.remote.infrared.patterns.NECStandard
import com.monuk7735.nope.remote.infrared.patterns.Nokia32
import com.monuk7735.nope.remote.infrared.patterns.Panasonic
import com.monuk7735.nope.remote.infrared.patterns.Protocol
import com.monuk7735.nope.remote.infrared.patterns.RC5
import com.monuk7735.nope.remote.infrared.patterns.RC6Mode0
import com.monuk7735.nope.remote.infrared.patterns.RCA
import com.monuk7735.nope.remote.infrared.patterns.Samsung20
import com.monuk7735.nope.remote.infrared.patterns.Samsung36
import com.monuk7735.nope.remote.infrared.patterns.Sharp
import com.monuk7735.nope.remote.infrared.patterns.SonySIRC
import kotlin.math.roundToInt

/** Reads irdb's CSV files and converts their codes to Pronto hex. */
object IrCsvParser {

    class UnsupportedProtocolException(message: String) : Exception(message)

    private class Encoder(val frequency: Int, val protocol: Protocol)

    /**
     * Rows with an unknown protocol are skipped. [UnsupportedProtocolException] is thrown only when
     * that leaves nothing, so one exotic button no longer hides a whole remote.
     */
    fun parseCsvAndGenerateHex(
        csvContent: String,
        functionQuery: String? = null,
    ): Map<String, String> {
        val lines = csvContent.lineSequence().iterator()
        if (!lines.hasNext()) return emptyMap()
        val header = splitRow(lines.next())

        fun column(vararg names: String) =
            header.indexOfFirst { name -> names.any { it.equals(name, ignoreCase = true) } }

        val nameColumn = column("functionname", "function")
        val protocolColumn = column("protocol")
        val deviceColumn = column("device")
        val subdeviceColumn = column("subdevice")
        val functionColumn = header.indexOfLast { it.equals("function", ignoreCase = true) }
        if (listOf(nameColumn, protocolColumn, deviceColumn, functionColumn).any { it < 0 }) {
            return emptyMap()
        }

        val results = LinkedHashMap<String, String>()
        var unsupported: String? = null
        for (line in lines) {
            val row = splitRow(line)
            if (row.size != header.size) continue
            val name = row[nameColumn]
            if (functionQuery != null && !name.equals(functionQuery, ignoreCase = true)) continue

            val device = row[deviceColumn].toIntOrNull() ?: 0
            val subdevice = row.getOrNull(subdeviceColumn)?.toIntOrNull() ?: -1
            val function = row[functionColumn].toIntOrNull() ?: continue
            val encoder = encoderFor(row[protocolColumn], subdevice)
            if (encoder == null) {
                unsupported = row[protocolColumn]
                continue
            }
            results[name] = encodeToProntoHex(
                encoder.frequency,
                encoder.protocol.generate(device, subdevice, function),
            )
        }
        if (results.isEmpty() && unsupported != null) {
            throw UnsupportedProtocolException("Protocol '$unsupported' is not supported")
        }
        return results
    }

    private fun splitRow(line: String): List<String> = line.split(',').map { it.trim() }

    /** In irdb a subdevice of -1 means that the protocol derives it from the device. */
    private fun encoderFor(protocol: String, subdevice: Int): Encoder? {
        val name = protocol.lowercase()
        val hasSubdevice = subdevice >= 0
        val nec = if (hasSubdevice) NECExtended() else NECStandard()
        return when {
            name.startsWith("48-nec") -> Encoder(48000, NEC48k())
            name.startsWith("necx") || name.startsWith("samsung32") ->
                Encoder(38000, if (hasSubdevice) NECSamsungExtended() else NECSamsung())
            name.startsWith("nec") -> Encoder(38000, nec)
            name == "samsung20" -> Encoder(Samsung20.FREQUENCY, Samsung20())
            name == "samsung36" -> Encoder(Samsung36.FREQUENCY, Samsung36())
            name.startsWith("samsung") -> Encoder(38000, NECSamsung())
            name == "sony15" -> Encoder(SonySIRC.FREQUENCY, SonySIRC(15))
            name == "sony20" -> Encoder(SonySIRC.FREQUENCY, SonySIRC(20))
            name.startsWith("sony") || name.startsWith("sirc") ->
                Encoder(SonySIRC.FREQUENCY, SonySIRC(12))
            name.startsWith("rc5") || name.startsWith("rc-5") -> Encoder(RC5.FREQUENCY, RC5())
            name.startsWith("rc6") || name.startsWith("mce") ->
                Encoder(RC6Mode0.FREQUENCY, RC6Mode0())
            name.startsWith("rca") -> Encoder(RCA.FREQUENCY, RCA())
            name == "nokia32" -> Encoder(36000, Nokia32())
            name.startsWith("panasonic") || name.startsWith("kaseikyo") ->
                Encoder(Panasonic.FREQUENCY, Panasonic())
            name.startsWith("jvc") -> Encoder(38000, JVC())
            name.startsWith("denon") -> Encoder(38000, Denon())
            name.startsWith("sharp") -> Encoder(38000, Sharp())
            name.startsWith("mitsubishi") -> Encoder(Mitsubishi.FREQUENCY, Mitsubishi())
            name.startsWith("pioneer") -> Encoder(40000, nec)
            name.startsWith("aiwa") -> Encoder(38000, Aiwa())
            else -> null
        }
    }

    /** [timings] are durations in microseconds, starting with a mark. */
    fun encodeToProntoHex(frequency: Int, timings: List<Int>): String {
        require(frequency > 0) { "Frequency must be positive" }
        val period = 1_000_000.0 / frequency
        val words = ArrayList<Int>(timings.size + 5)
        words += 0
        words += (period / IRPatternDecoder.PRONTO_CLOCK).roundToInt()
        words += (timings.size + 1) / 2
        words += 0
        timings.mapTo(words) { (it / period).roundToInt() }
        if (timings.size % 2 != 0) words += TRAILING_SPACE
        return words.joinToString(" ") {
            it.coerceIn(0, 0xFFFF).toString(16).uppercase().padStart(4, '0')
        }
    }

    private const val TRAILING_SPACE = 0x06C3
}
