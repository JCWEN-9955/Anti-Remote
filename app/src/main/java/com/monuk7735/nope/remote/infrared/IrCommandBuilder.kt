package com.monuk7735.nope.remote.infrared

/**
 * Builds an IR frame as alternating mark and space durations in microseconds. Neighbouring symbols
 * of the same kind are merged, which bi-phase protocols such as RC-5 rely on.
 */
class IrCommandBuilder {
    private val buffer = ArrayList<Int>(INITIAL_CAPACITY)
    private var lastWasMark = false

    /** Durations for a one and a zero bit, each as mark followed by space. */
    class PulseCode(
        private val oneMark: Int,
        private val oneSpace: Int,
        private val zeroMark: Int,
        private val zeroSpace: Int,
    ) {
        fun write(builder: IrCommandBuilder, bit: Boolean) {
            if (bit) builder.pair(oneMark, oneSpace) else builder.pair(zeroMark, zeroSpace)
        }
    }

    fun mark(duration: Int): IrCommandBuilder = append(true, duration)

    fun space(duration: Int): IrCommandBuilder = append(false, duration)

    fun pair(mark: Int, space: Int): IrCommandBuilder = mark(mark).space(space)

    /** Writes the lowest [length] bits of [data], least significant bit first. */
    fun bitsLsb(code: PulseCode, length: Int, data: Int): IrCommandBuilder = apply {
        for (index in 0 until length) code.write(this, (data shr index) and 1 == 1)
    }

    /** Writes the lowest [length] bits of [data], most significant bit first. */
    fun bitsMsb(code: PulseCode, length: Int, data: Int): IrCommandBuilder = apply {
        for (index in length - 1 downTo 0) code.write(this, (data shr index) and 1 == 1)
    }

    private fun append(isMark: Boolean, duration: Int): IrCommandBuilder = apply {
        when {
            // A frame always starts with a mark.
            buffer.isEmpty() && !isMark -> return@apply
            buffer.isNotEmpty() && lastWasMark == isMark -> buffer[buffer.lastIndex] += duration
            else -> buffer.add(duration)
        }
        lastWasMark = isMark
    }

    fun build(): List<Int> = buffer

    private companion object {
        const val INITIAL_CAPACITY = 128
    }
}
