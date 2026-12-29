package com.monuk7735.nope.remote.infrared

import com.monuk7735.nope.remote.infrared.patterns.Denon
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.infrared.patterns.IRPatternDecoder
import com.monuk7735.nope.remote.infrared.patterns.IRPatternType
import com.monuk7735.nope.remote.infrared.patterns.JVC
import com.monuk7735.nope.remote.infrared.patterns.Mitsubishi
import com.monuk7735.nope.remote.infrared.patterns.NEC48k
import com.monuk7735.nope.remote.infrared.patterns.NECExtended
import com.monuk7735.nope.remote.infrared.patterns.NECSamsung
import com.monuk7735.nope.remote.infrared.patterns.NECStandard
import com.monuk7735.nope.remote.infrared.patterns.NecFrame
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

/** Protocols offered when a key is entered by hand. */
enum class ProtocolOption(
    val displayName: String,
    val defaultFrequency: Int,
    internal val encoder: Protocol,
) {
    NEC("NEC", NecFrame.FREQUENCY, NECStandard()),
    NEC_EXTENDED("NEC Extended", NecFrame.FREQUENCY, NECExtended()),
    NEC_48K("NEC 48 kHz", 48000, NEC48k()),
    NEC_SAMSUNG("Samsung (NECx2)", NecFrame.FREQUENCY, NECSamsung()),
    SAMSUNG_20("Samsung 20-bit", Samsung20.FREQUENCY, Samsung20()),
    SAMSUNG_36("Samsung 36-bit", Samsung36.FREQUENCY, Samsung36()),
    SONY_12("Sony SIRC 12-bit", SonySIRC.FREQUENCY, SonySIRC(12)),
    SONY_15("Sony SIRC 15-bit", SonySIRC.FREQUENCY, SonySIRC(15)),
    SONY_20("Sony SIRC 20-bit", SonySIRC.FREQUENCY, SonySIRC(20)),
    RC_5("Philips RC-5", RC5.FREQUENCY, RC5()),
    RC6_MODE0("Philips RC-6 (mode 0)", RC6Mode0.FREQUENCY, RC6Mode0()),
    PANASONIC("Panasonic / Kaseikyo", Panasonic.FREQUENCY, Panasonic()),
    JVC_8("JVC", 38000, JVC()),
    DENON("Denon", 38000, Denon()),
    SHARP("Sharp", 38000, Sharp()),
    MITSUBISHI("Mitsubishi", Mitsubishi.FREQUENCY, Mitsubishi()),
    RCA_38("RCA / TCL", RCA.FREQUENCY, RCA()),
    NOKIA_32("Nokia 32-bit", 36000, Nokia32()),
}

fun generateProtocolPattern(
    protocol: ProtocolOption,
    device: Int,
    subdevice: Int,
    function: Int,
): IRPattern = IRPattern(
    IRPatternType.Intervals,
    protocol.defaultFrequency,
    protocol.encoder.generate(device, subdevice, function).toIntArray(),
)

private val CARRIER_RANGE = 10_000..500_000
private const val MAX_SIGNAL_US = 2_000_000L

/**
 * Reads durations in microseconds, separated by commas or spaces, or a Pronto hex code. Throws
 * [IllegalArgumentException] for anything the emitter could not send.
 */
fun generateFrequencyPattern(frequencyStr: String, dataStr: String): IRPattern {
    val data = dataStr.trim()
    require(data.isNotEmpty()) { "Interval data cannot be empty" }
    if (data.startsWith("0000 ") || (data.startsWith("0000") && data.length > 20)) {
        return IRPatternDecoder(data).irPattern
    }
    val frequency = frequencyStr.trim().toIntOrNull()
    require(frequency != null && frequency in CARRIER_RANGE) { "Unsupported carrier frequency" }

    // Flipper and LIRC mark spaces with a minus sign.
    val timings = data.split(',', ' ', '\n', '\t', ';').filter { it.isNotBlank() }
        .map { requireNotNull(it.trim().toIntOrNull()) { "Not a number: $it" } }
        .map { kotlin.math.abs(it) }
    require(timings.size >= 2 && timings.none { it == 0 }) { "Too few pulse durations" }
    // Android rejects longer signals.
    require(timings.sumOf { it.toLong() } <= MAX_SIGNAL_US) { "The signal is too long" }
    return IRPattern(IRPatternType.Intervals, frequency, timings.toIntArray())
}
