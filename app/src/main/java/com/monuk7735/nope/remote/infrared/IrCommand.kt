package com.monuk7735.nope.remote.infrared

import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.infrared.patterns.IRPatternType
import com.monuk7735.nope.remote.infrared.patterns.NECExtended
import com.monuk7735.nope.remote.infrared.patterns.NECSamsung
import com.monuk7735.nope.remote.infrared.patterns.NECStandard
import com.monuk7735.nope.remote.infrared.patterns.NecFrame
import com.monuk7735.nope.remote.infrared.patterns.Panasonic
import com.monuk7735.nope.remote.infrared.patterns.Protocol
import com.monuk7735.nope.remote.infrared.patterns.RCA
import com.monuk7735.nope.remote.infrared.patterns.Sharp
import com.monuk7735.nope.remote.infrared.patterns.SonySIRC

/** Protocols used by the built-in code sets. */
enum class IrProtocol(val label: String, val frequency: Int, private val encoder: Protocol) {
    PANASONIC("Panasonic", Panasonic.FREQUENCY, Panasonic()),
    SAMSUNG("Samsung32", NecFrame.FREQUENCY, NECSamsung()),
    NEC("NEC", NecFrame.FREQUENCY, NECStandard()),
    NEC_EXT("NEC", NecFrame.FREQUENCY, NECExtended()),
    SONY12("SIRC12", SonySIRC.FREQUENCY, SonySIRC(12)),
    SONY15("SIRC15", SonySIRC.FREQUENCY, SonySIRC(15)),
    SHARP("Sharp", 38000, Sharp()),
    RCA38("RCA", RCA.FREQUENCY, RCA()),

    /** Apple remotes send their pairing ID where NEC expects the inverted command. */
    APPLE("Apple", NecFrame.FREQUENCY, AppleEncoder),
    ;

    fun encode(device: Int, subdevice: Int, function: Int): IRPattern = IRPattern(
        IRPatternType.Intervals,
        frequency,
        encoder.generate(device, subdevice, function).toIntArray(),
    )
}

private object AppleEncoder : Protocol {
    private const val APPLE_ID_LOW = 0xEE
    private const val APPLE_ID_HIGH = 0x87

    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> =
        NecFrame.build(NecFrame.NEC_LEADER, APPLE_ID_LOW, APPLE_ID_HIGH, function, device)
}

data class IrCommand(
    val protocol: IrProtocol,
    val device: Int,
    val function: Int,
    val subdevice: Int = -1,
) {
    fun toPattern(): IRPattern = protocol.encode(device, subdevice, function)

    /** Short description for people who compare codes, such as `Panasonic 128,4,176`. */
    fun spec(): String = buildString {
        append(protocol.label).append(' ').append(device)
        if (subdevice >= 0) append(',').append(subdevice)
        append(',').append(function)
    }
}
