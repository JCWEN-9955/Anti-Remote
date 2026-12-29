package com.monuk7735.nope.remote.infrared

import com.monuk7735.nope.remote.infrared.IrProtocol.APPLE
import com.monuk7735.nope.remote.infrared.IrProtocol.NEC
import com.monuk7735.nope.remote.infrared.IrProtocol.NEC_EXT
import com.monuk7735.nope.remote.infrared.IrProtocol.PANASONIC
import com.monuk7735.nope.remote.infrared.IrProtocol.RCA38
import com.monuk7735.nope.remote.infrared.IrProtocol.SAMSUNG
import com.monuk7735.nope.remote.infrared.IrProtocol.SHARP
import com.monuk7735.nope.remote.infrared.IrProtocol.SONY12
import com.monuk7735.nope.remote.infrared.IrProtocol.SONY15
import com.monuk7735.nope.remote.infrared.RemoteKey.APPS
import com.monuk7735.nope.remote.infrared.RemoteKey.BACK
import com.monuk7735.nope.remote.infrared.RemoteKey.BLUE
import com.monuk7735.nope.remote.infrared.RemoteKey.CHANNEL_DOWN
import com.monuk7735.nope.remote.infrared.RemoteKey.CHANNEL_UP
import com.monuk7735.nope.remote.infrared.RemoteKey.DIGITAL_TV
import com.monuk7735.nope.remote.infrared.RemoteKey.DIGIT_0
import com.monuk7735.nope.remote.infrared.RemoteKey.DIGIT_1
import com.monuk7735.nope.remote.infrared.RemoteKey.DIGIT_2
import com.monuk7735.nope.remote.infrared.RemoteKey.DIGIT_3
import com.monuk7735.nope.remote.infrared.RemoteKey.DIGIT_4
import com.monuk7735.nope.remote.infrared.RemoteKey.DIGIT_5
import com.monuk7735.nope.remote.infrared.RemoteKey.DIGIT_6
import com.monuk7735.nope.remote.infrared.RemoteKey.DIGIT_7
import com.monuk7735.nope.remote.infrared.RemoteKey.DIGIT_8
import com.monuk7735.nope.remote.infrared.RemoteKey.DIGIT_9
import com.monuk7735.nope.remote.infrared.RemoteKey.DOWN
import com.monuk7735.nope.remote.infrared.RemoteKey.EXIT
import com.monuk7735.nope.remote.infrared.RemoteKey.FAST_FORWARD
import com.monuk7735.nope.remote.infrared.RemoteKey.GREEN
import com.monuk7735.nope.remote.infrared.RemoteKey.GUIDE
import com.monuk7735.nope.remote.infrared.RemoteKey.HDMI1
import com.monuk7735.nope.remote.infrared.RemoteKey.HDMI2
import com.monuk7735.nope.remote.infrared.RemoteKey.HDMI3
import com.monuk7735.nope.remote.infrared.RemoteKey.HDMI4
import com.monuk7735.nope.remote.infrared.RemoteKey.HOME
import com.monuk7735.nope.remote.infrared.RemoteKey.INFO
import com.monuk7735.nope.remote.infrared.RemoteKey.INPUT
import com.monuk7735.nope.remote.infrared.RemoteKey.LEFT
import com.monuk7735.nope.remote.infrared.RemoteKey.MENU
import com.monuk7735.nope.remote.infrared.RemoteKey.MUTE
import com.monuk7735.nope.remote.infrared.RemoteKey.OK
import com.monuk7735.nope.remote.infrared.RemoteKey.PLAY_PAUSE
import com.monuk7735.nope.remote.infrared.RemoteKey.POWER
import com.monuk7735.nope.remote.infrared.RemoteKey.POWER_OFF
import com.monuk7735.nope.remote.infrared.RemoteKey.POWER_ON
import com.monuk7735.nope.remote.infrared.RemoteKey.RED
import com.monuk7735.nope.remote.infrared.RemoteKey.REWIND
import com.monuk7735.nope.remote.infrared.RemoteKey.RIGHT
import com.monuk7735.nope.remote.infrared.RemoteKey.SLEEP
import com.monuk7735.nope.remote.infrared.RemoteKey.TOOLS
import com.monuk7735.nope.remote.infrared.RemoteKey.TV_NETFLIX
import com.monuk7735.nope.remote.infrared.RemoteKey.TV_YOUTUBE
import com.monuk7735.nope.remote.infrared.RemoteKey.UP
import com.monuk7735.nope.remote.infrared.RemoteKey.VOLUME_DOWN
import com.monuk7735.nope.remote.infrared.RemoteKey.VOLUME_UP
import com.monuk7735.nope.remote.infrared.RemoteKey.YELLOW
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.models.database.RemoteDataDBModel

/** Where the IR signals of a device come from. */
fun interface IrCodeSource {
    /**
     * Signals to send for [key], in order. Empty when the device has no such key. A brand group
     * such as TCL / Hisense has one signal per maker; a TV ignores the ones it does not know.
     */
    fun patternsFor(key: RemoteKey): List<IRPattern>
}

/** A built-in set of codes, checked against irdb and Flipper-IRDB. */
class IrCodeSet(private val codes: Map<RemoteKey, List<IrCommand>>) : IrCodeSource {
    fun commandsFor(key: RemoteKey): List<IrCommand> = codes[key].orEmpty()

    override fun patternsFor(key: RemoteKey): List<IRPattern> =
        commandsFor(key).map { it.toPattern() }

    operator fun plus(other: IrCodeSet): IrCodeSet = IrCodeSet(
        (codes.keys + other.codes.keys).associateWith { commandsFor(it) + other.commandsFor(it) },
    )
}

/** Uses a remote from the library, matching its buttons by name. */
class SavedRemoteCodeSource(remote: RemoteDataDBModel) : IrCodeSource {
    private val patterns: Map<String, IRPattern> =
        (remote.onScreenRemoteButtonDBS + remote.offScreenRemoteButtonDBS)
            .associate { RemoteKey.normalize(it.name) to it.irPattern }

    override fun patternsFor(key: RemoteKey): List<IRPattern> =
        listOfNotNull(key.aliases.firstNotNullOfOrNull { patterns[it] })
}

object IrCodeBook {

    private fun codes(
        protocol: IrProtocol,
        device: Int,
        vararg functions: Pair<RemoteKey, Int>,
        subdevice: Int = -1,
    ) = IrCodeSet(
        functions.associate { (key, function) ->
            key to listOf(IrCommand(protocol, device, function, subdevice))
        },
    )

    private fun digits(one: Int, zero: Int): Array<Pair<RemoteKey, Int>> =
        RemoteKey.DIGITS.mapIndexed { index, key -> key to if (index == 9) zero else one + index }
            .toTypedArray()

    val PANASONIC_TV: IrCodeSet = IrCodeSet(
        buildMap {
            for (key in RemoteKey.entries) {
                val code = PanasonicIrCodes.findById(key.id) ?: continue
                put(key, listOf(IrCommand(PANASONIC, code.device, code.function, code.subdevice)))
            }
        },
    )

    val SAMSUNG_TV: IrCodeSet = codes(
        SAMSUNG, 7,
        POWER to 2, POWER_ON to 153, POWER_OFF to 152,
        VOLUME_UP to 7, VOLUME_DOWN to 11, MUTE to 15,
        CHANNEL_UP to 18, CHANNEL_DOWN to 16,
        UP to 96, DOWN to 97, LEFT to 101, RIGHT to 98, OK to 104,
        BACK to 88, HOME to 121, MENU to 26, EXIT to 45,
        INPUT to 1, HDMI1 to 233, HDMI2 to 190, HDMI3 to 194, HDMI4 to 197, DIGITAL_TV to 27,
        INFO to 31, GUIDE to 79, TOOLS to 75, SLEEP to 3, TV_NETFLIX to 243,
        RED to 108, GREEN to 20, YELLOW to 21, BLUE to 22,
        DIGIT_1 to 4, DIGIT_2 to 5, DIGIT_3 to 6, DIGIT_4 to 8, DIGIT_5 to 9,
        DIGIT_6 to 10, DIGIT_7 to 12, DIGIT_8 to 13, DIGIT_9 to 14, DIGIT_0 to 17,
    )

    val LG_TV: IrCodeSet = codes(
        NEC, 4,
        POWER to 8, POWER_ON to 196, POWER_OFF to 197,
        VOLUME_UP to 2, VOLUME_DOWN to 3, MUTE to 9, CHANNEL_UP to 0, CHANNEL_DOWN to 1,
        UP to 64, DOWN to 65, LEFT to 7, RIGHT to 6, OK to 68,
        BACK to 40, HOME to 124, MENU to 67, EXIT to 91,
        INPUT to 11, HDMI1 to 206, HDMI2 to 204, HDMI3 to 233, HDMI4 to 218, DIGITAL_TV to 15,
        INFO to 170, GUIDE to 169, TOOLS to 69, SLEEP to 14, TV_NETFLIX to 86,
        RED to 114, GREEN to 113, YELLOW to 99, BLUE to 97,
        *digits(one = 17, zero = 16),
    )

    val SONY_TV: IrCodeSet = codes(
        SONY12, 1,
        POWER to 21, POWER_ON to 46, POWER_OFF to 47,
        VOLUME_UP to 18, VOLUME_DOWN to 19, MUTE to 20, CHANNEL_UP to 16, CHANNEL_DOWN to 17,
        UP to 116, DOWN to 117, LEFT to 52, RIGHT to 51, OK to 101,
        HOME to 96, EXIT to 99, INPUT to 37, DIGITAL_TV to 36, INFO to 58, SLEEP to 54,
        *digits(one = 0, zero = 9),
    ) + codes(
        SONY15, 151,
        BACK to 35, MENU to 54, TOOLS to 54,
        RED to 37, GREEN to 38, YELLOW to 39, BLUE to 36,
        PLAY_PAUSE to 26, REWIND to 27, FAST_FORWARD to 28,
    ) + codes(
        SONY15,
        26,
        HDMI1 to 90,
        HDMI2 to 91,
        HDMI3 to 92,
        HDMI4 to 93,
        APPS to 122,
        TV_NETFLIX to 124,
    ) + codes(SONY15, 164, GUIDE to 91)

    /** AQUOS models with the current remote, followed by the codes of older models. */
    val SHARP_TV: IrCodeSet = codes(
        NEC_EXT, 0,
        POWER to 10, MUTE to 80, VOLUME_UP to 30, VOLUME_DOWN to 95,
        CHANNEL_UP to 31, CHANNEL_DOWN to 92, INPUT to 83, MENU to 87,
        UP to 94, DOWN to 86, LEFT to 91, RIGHT to 88, OK to 90, EXIT to 78, INFO to 11,
        subdevice = 127,
    ) + codes(
        SHARP, 1,
        POWER to 22, MUTE to 23, VOLUME_UP to 20, VOLUME_DOWN to 21,
        CHANNEL_UP to 17, CHANNEL_DOWN to 18, INPUT to 19, MENU to 32, INFO to 27,
        *digits(one = 1, zero = 10),
    )

    /** TCL uses RCA codes, Hisense (VIDAA and Google TV) uses NEC. */
    val TCL_HISENSE_TV: IrCodeSet = codes(
        RCA38, 15,
        POWER to 42, VOLUME_UP to 47, VOLUME_DOWN to 46, MUTE to 63,
        CHANNEL_UP to 45, CHANNEL_DOWN to 44,
        UP to 89, DOWN to 88, LEFT to 86, RIGHT to 87, OK to 244,
        BACK to 39, HOME to 8, MENU to 236, EXIT to 6,
        INPUT to 163, GUIDE to 26, INFO to 60, TOOLS to 207, TV_NETFLIX to 239,
        RED to 0, GREEN to 232, YELLOW to 228, BLUE to 216,
        *digits(one = 49, zero = 48),
    ) + codes(
        NEC, 4,
        POWER to 8, VOLUME_UP to 2, VOLUME_DOWN to 3, MUTE to 9,
        CHANNEL_UP to 0, CHANNEL_DOWN to 1,
        UP to 86, DOWN to 87, LEFT to 88, RIGHT to 89, OK to 90,
        BACK to 4, HOME to 142, MENU to 67, EXIT to 77,
        INPUT to 11, DIGITAL_TV to 64, APPS to 15, TV_NETFLIX to 76, TV_YOUTUBE to 73,
    )

    val APPLE_TV_BOX: IrCodeSet = codes(
        // The pairing ID of a remote that was never paired with a specific Apple TV.
        APPLE, 0x8E,
        OK to 4, UP to 11, DOWN to 13, LEFT to 8, RIGHT to 7, MENU to 2, BACK to 2,
        PLAY_PAUSE to 0x5E,
    )
}
