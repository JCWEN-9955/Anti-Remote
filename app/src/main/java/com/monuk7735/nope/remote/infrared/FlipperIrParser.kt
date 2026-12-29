package com.monuk7735.nope.remote.infrared

import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.infrared.patterns.IRPatternType
import com.monuk7735.nope.remote.infrared.patterns.NecFrame
import com.monuk7735.nope.remote.infrared.patterns.Panasonic
import com.monuk7735.nope.remote.infrared.patterns.RC5
import com.monuk7735.nope.remote.infrared.patterns.RC6Mode0
import com.monuk7735.nope.remote.infrared.patterns.RCA
import com.monuk7735.nope.remote.infrared.patterns.SonySIRC

/** Parses the text format in which Flipper Zero stores IR signals. */
object FlipperIrParser {

    /** Buttons by upper-case name, in file order. Unknown protocols are left out. */
    fun parse(content: String): Map<String, IRPattern> {
        val result = LinkedHashMap<String, IRPattern>()
        val fields = HashMap<String, String>()

        fun finishSignal() {
            val name = fields["name"]?.uppercase()
            if (!name.isNullOrBlank()) {
                runCatching { decode(fields) }.getOrNull()?.let { result[name] = it }
            }
            fields.clear()
        }

        for (line in content.lineSequence()) {
            val text = line.trim()
            // Signals are separated by comment lines, but some files leave them out.
            if (text.startsWith("#") || text.startsWith("name:")) finishSignal()
            val separator = text.indexOf(':')
            if (separator > 0 && !text.startsWith("#")) {
                fields[text.substring(0, separator)] = text.substring(separator + 1).trim()
            }
        }
        finishSignal()
        return result
    }

    private fun decode(fields: Map<String, String>): IRPattern? = when (fields["type"]) {
        "raw" -> {
            val timings = numbers(fields["data"], radix = 10)
            val frequency = fields["frequency"]?.toIntOrNull()
            if (timings.isEmpty() || frequency == null) null else pattern(frequency, timings)
        }
        "parsed" -> decodeParsed(
            protocol = fields["protocol"].orEmpty().lowercase(),
            address = littleEndian(fields["address"]),
            command = littleEndian(fields["command"]),
        )
        else -> null
    }

    private fun decodeParsed(protocol: String, address: Int, command: Int): IRPattern? {
        fun byte(value: Int, index: Int) = (value ushr (8 * index)) and 0xFF
        fun nec(vararg bytes: Int, frequency: Int = NecFrame.FREQUENCY) =
            pattern(frequency, NecFrame.build(NecFrame.NEC_LEADER, *bytes))

        return when (protocol) {
            "nec" -> nec(address, address.inv(), command, command.inv())
            "necext" -> nec(byte(address, 0), byte(address, 1), byte(command, 0), byte(command, 1))
            "nec42" -> pattern(NecFrame.FREQUENCY, NecFrame.build42(address, command))
            "pioneer" -> nec(address, address.inv(), command, command.inv(), frequency = 40000)
            "samsung32" -> pattern(
                NecFrame.FREQUENCY,
                NecFrame.build(NecFrame.NECX_LEADER, address, address, command, command.inv()),
            )
            "sirc" -> pattern(SonySIRC.FREQUENCY, SonySIRC(12).generate(address, -1, command))
            "sirc15" -> pattern(SonySIRC.FREQUENCY, SonySIRC(15).generate(address, -1, command))
            "sirc20" -> pattern(
                SonySIRC.FREQUENCY,
                SonySIRC(20).generate(address and 0x1F, address ushr 5, command),
            )
            "rc5", "rc5x" -> pattern(RC5.FREQUENCY, RC5().generate(address, -1, command))
            "rc6" -> pattern(RC6Mode0.FREQUENCY, RC6Mode0().generate(address, -1, command))
            "rca" -> pattern(
                RCA.FREQUENCY,
                RCA().generate(reverseBits(address, 4), -1, reverseBits(command, 8)),
            )
            "kaseikyo" -> pattern(Panasonic.FREQUENCY, kaseikyo(address, command))
            else -> null
        }
    }

    /** Flipper packs ID, vendor and genre into the address and uses a 10-bit command. */
    private fun kaseikyo(address: Int, command: Int): List<Int> {
        val id = (address ushr 24) and 0x3
        val vendorLow = (address ushr 8) and 0xFF
        val vendorHigh = (address ushr 16) and 0xFF
        val genre1 = (address ushr 4) and 0xF
        val genre2 = address and 0xF
        val vendor = vendorLow xor vendorHigh
        val parity = (vendor and 0xF) xor (vendor ushr 4)
        val byte2 = parity or (genre1 shl 4)
        val byte3 = genre2 or ((command and 0xF) shl 4)
        val byte4 = (id shl 6) or ((command ushr 4) and 0x3F)
        return Panasonic.kaseikyo(
            vendorLow,
            vendorHigh,
            byte2,
            byte3,
            byte4,
            byte2 xor byte3 xor byte4,
        )
    }

    /** Flipper stores RCA least significant bit first, unlike irdb. */
    private fun reverseBits(value: Int, bits: Int): Int = Integer.reverse(value) ushr (32 - bits)

    private fun littleEndian(hexBytes: String?): Int = numbers(hexBytes, radix = 16).take(4)
        .foldIndexed(0) { index, value, byte -> value or ((byte and 0xFF) shl (8 * index)) }

    private fun numbers(text: String?, radix: Int): List<Int> =
        text.orEmpty().splitToSequence(' ', '\t').mapNotNull { it.toIntOrNull(radix) }.toList()

    private fun pattern(frequency: Int, timings: List<Int>) =
        IRPattern(IRPatternType.Intervals, frequency, timings.toIntArray())
}
