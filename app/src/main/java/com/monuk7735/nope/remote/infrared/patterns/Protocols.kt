package com.monuk7735.nope.remote.infrared.patterns

import com.monuk7735.nope.remote.infrared.IrCommandBuilder
import com.monuk7735.nope.remote.infrared.IrCommandBuilder.PulseCode

/**
 * Turns device, subdevice and function numbers into mark and space durations in microseconds.
 * The numbers follow the conventions of the public IRP definitions used by irdb. A negative number
 * means "not specified".
 */
interface Protocol {
    fun generate(device: Int, subdevice: Int, function: Int): List<Int>
}

private fun Int.orZero() = coerceAtLeast(0)

/** The NEC family: a leader, four bytes sent least significant bit first, and a stop mark. */
internal object NecFrame {
    const val FREQUENCY = 38028
    const val NEC_LEADER = 9000
    const val NECX_LEADER = 4500
    private const val LEADER_SPACE = 4500
    private const val BIT_MARK = 560
    private val CODE = PulseCode(BIT_MARK, 1690, BIT_MARK, 560)

    fun build(leader: Int, vararg bytes: Int): List<Int> =
        IrCommandBuilder().pair(leader, LEADER_SPACE)
            .apply { bytes.forEach { bitsLsb(CODE, 8, it) } }
            .mark(BIT_MARK)
            .build()

    /** NEC42 as used by Aiwa: 13 address bits and 8 command bits, each followed by its inverse. */
    fun build42(address: Int, command: Int): List<Int> =
        IrCommandBuilder().pair(NEC_LEADER, LEADER_SPACE)
            .bitsLsb(CODE, 13, address)
            .bitsLsb(CODE, 13, address.inv())
            .bitsLsb(CODE, 8, command)
            .bitsLsb(CODE, 8, command.inv())
            .mark(BIT_MARK)
            .build()
}

/** NEC with an 8-bit address. The subdevice is not part of this variant. */
class NECStandard : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> =
        NecFrame.build(NecFrame.NEC_LEADER, device, device.inv(), function, function.inv())
}

/** NEC with a 16-bit address. */
class NECExtended : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> =
        NecFrame.build(NecFrame.NEC_LEADER, device, subdevice, function, function.inv())
}

/** NECx2, also known as Samsung32. The address byte is sent twice. */
class NECSamsung : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> =
        NecFrame.build(NecFrame.NECX_LEADER, device, device, function, function.inv())
}

/** NECx2 with separate device and subdevice bytes. */
class NECSamsungExtended : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> =
        NecFrame.build(NecFrame.NECX_LEADER, device, subdevice, function, function.inv())
}

class NEC48k : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> =
        NECStandard().generate(device, subdevice, function)
}

class Aiwa : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> = NecFrame.build42(
        address = (device.orZero() and 0xFF) or ((subdevice.orZero() and 0x1F) shl 8),
        command = function,
    )
}

class Nokia32 : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> {
        val payload = ((device.orZero() and 0xFF) shl 24) or
            ((subdevice.orZero() and 0xFF) shl 16) or
            (function.orZero() and 0xFF)
        val builder = IrCommandBuilder().pair(417, 278)
        // Two bits per symbol, encoded in the length of the space.
        for (shift in 30 downTo 0 step 2) builder.pair(167, SPACES[(payload ushr shift) and 0b11])
        return builder.mark(167).build()
    }

    private companion object {
        val SPACES = intArrayOf(278, 444, 611, 778)
    }
}

class Samsung20 : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> =
        IrCommandBuilder().pair(4512, 4512)
            .bitsLsb(CODE, 6, device.orZero())
            .bitsLsb(CODE, 6, subdevice.orZero())
            .bitsLsb(CODE, 8, function.orZero())
            .mark(564)
            .build()

    companion object {
        const val FREQUENCY = 38400
        private val CODE = PulseCode(564, 1692, 564, 564)
    }
}

class Samsung36 : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> =
        IrCommandBuilder().pair(4500, 4500)
            .bitsLsb(CODE, 8, device.orZero())
            .bitsLsb(CODE, 8, subdevice.orZero())
            .pair(500, 4500)
            .bitsLsb(CODE, 4, 0)
            .bitsLsb(CODE, 8, function.orZero())
            .bitsLsb(CODE, 8, function.orZero().inv())
            .mark(500)
            .build()

    companion object {
        const val FREQUENCY = 38000
        private val CODE = PulseCode(500, 1500, 500, 500)
    }
}

/** Sony SIRC with 12, 15 or 20 bits. Sony devices expect every frame three times. */
class SonySIRC(private val bits: Int = 12) : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> {
        val (deviceBits, subdeviceBits) = when (bits) {
            15 -> 8 to 0
            20 -> 5 to 8
            else -> 5 to 0
        }
        val frame = IrCommandBuilder().pair(2400, 600)
            .bitsLsb(CODE, 7, function.orZero())
            .bitsLsb(CODE, deviceBits, device.orZero())
            .bitsLsb(CODE, subdeviceBits, subdevice.orZero())
            .build()
        // The frame ends with a space, so the pause is added to it.
        val pause = (FRAME_PERIOD - frame.sum()).coerceAtLeast(MIN_PAUSE)
        val padded = frame.dropLast(1) + (frame.last() + pause)
        return List(REPEAT_COUNT) { padded }.flatten()
    }

    companion object {
        const val FREQUENCY = 40000
        private const val REPEAT_COUNT = 3
        private const val FRAME_PERIOD = 45000
        private const val MIN_PAUSE = 10000
        private val CODE = PulseCode(1200, 600, 600, 600)
    }
}

class RC5 : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> {
        val command = function.orZero()
        val builder = IrCommandBuilder().mark(HALF_BIT) // Second half of start bit 1

        fun bit(value: Int) {
            if (value and 1 == 1) {
                builder.space(HALF_BIT).mark(HALF_BIT)
            } else {
                builder.mark(HALF_BIT).space(HALF_BIT)
            }
        }
        // RC-5X: the second start bit carries the inverted seventh command bit.
        bit(if (command and 0x40 == 0) 1 else 0)
        bit(0) // Toggle
        for (index in 4 downTo 0) bit(device.orZero() shr index)
        for (index in 5 downTo 0) bit(command shr index)
        return builder.space(20000).build()
    }

    companion object {
        const val FREQUENCY = 36000
        private const val HALF_BIT = 889
    }
}

/** RC-6 mode 0. Bits are sent most significant first, a one being mark then space. */
class RC6Mode0 : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> {
        val builder = IrCommandBuilder().pair(2666, 889)

        fun bit(value: Int, half: Int = HALF_BIT) {
            if (value and 1 == 1) builder.mark(half).space(half) else builder.space(half).mark(half)
        }
        bit(1) // Start
        repeat(3) { bit(0) } // Mode 0
        bit(0, half = HALF_BIT * 2) // Toggle, twice as long
        for (index in 7 downTo 0) bit(device.orZero() shr index)
        for (index in 7 downTo 0) bit(function.orZero() shr index)
        return builder.space(15000).build()
    }

    companion object {
        const val FREQUENCY = 36000
        private const val HALF_BIT = 444
    }
}

/** Kaseikyo with Panasonic's vendor code (2, 32). */
class Panasonic : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> {
        val dev = device.orZero() and 0xFF
        val sub = subdevice.orZero() and 0xFF
        val func = function.orZero() and 0xFF
        return kaseikyo(0x02, 0x20, dev, sub, func, dev xor sub xor func)
    }

    companion object {
        const val FREQUENCY = 37000
        private val CODE = PulseCode(432, 1296, 432, 432)

        internal fun kaseikyo(vararg bytes: Int): List<Int> = IrCommandBuilder().pair(3456, 1728)
            .apply { bytes.forEach { bitsLsb(CODE, 8, it) } }
            .pair(432, 74736)
            .build()
    }
}

class JVC : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> =
        IrCommandBuilder().pair(8400, 4200)
            .bitsLsb(CODE, 8, device)
            .bitsLsb(CODE, 8, function)
            .pair(527, 15000)
            .build()

    private companion object {
        val CODE = PulseCode(527, 1581, 527, 527)
    }
}

/**
 * Denon and Sharp share one frame: 5 device bits, 8 function bits and a 2-bit tag. It is followed
 * by a second frame with inverted function and tag.
 */
private fun denonFrames(device: Int, function: Int, tag: Int): List<Int> {
    val code = PulseCode(264, 1848, 264, 792)
    return IrCommandBuilder()
        .bitsLsb(code, 5, device.orZero())
        .bitsLsb(code, 8, function.orZero())
        .bitsLsb(code, 2, tag)
        .pair(264, 43560)
        .bitsLsb(code, 5, device.orZero())
        .bitsLsb(code, 8, function.orZero().inv())
        .bitsLsb(code, 2, tag.inv())
        .pair(264, 43560)
        .build()
}

class Denon : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> =
        denonFrames(device, function, tag = 0)
}

class Sharp : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> =
        denonFrames(device, function, tag = 1)
}

class Mitsubishi : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> =
        IrCommandBuilder()
            .bitsLsb(CODE, 8, device.orZero())
            .bitsLsb(CODE, 8, function.orZero())
            .pair(300, 24000)
            .build()

    companion object {
        const val FREQUENCY = 32600
        private val CODE = PulseCode(300, 2100, 300, 900)
    }
}

/** RCA-38, used by TCL. Bits are sent most significant first, followed by their inverse. */
class RCA : Protocol {
    override fun generate(device: Int, subdevice: Int, function: Int): List<Int> =
        IrCommandBuilder().pair(3680, 3680)
            .bitsMsb(CODE, 4, device.orZero())
            .bitsMsb(CODE, 8, function.orZero())
            .bitsMsb(CODE, 4, device.orZero().inv())
            .bitsMsb(CODE, 8, function.orZero().inv())
            .pair(460, 7360)
            .build()

    companion object {
        const val FREQUENCY = 38700
        private val CODE = PulseCode(460, 1840, 460, 920)
    }
}
