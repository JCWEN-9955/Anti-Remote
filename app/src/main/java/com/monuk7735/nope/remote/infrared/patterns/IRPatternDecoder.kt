package com.monuk7735.nope.remote.infrared.patterns

/** Decodes learned Pronto hex codes (`0000 006D ...`). */
class IRPatternDecoder(hexData: String) {

    val irPattern: IRPattern

    init {
        val words = hexData.replace("0x", "", ignoreCase = true)
            .filterNot { it.isWhitespace() }
            .chunked(4)
            .map { requireNotNull(it.toIntOrNull(16)) { "Not a hexadecimal Pronto code" } }
        require(words.size > HEADER_WORDS && words[0] == 0) { "Unsupported Pronto code" }
        require(words[1] > 0) { "Pronto code without a carrier frequency" }

        irPattern = IRPattern(
            irPatternType = IRPatternType.Cycles,
            frequency = (1_000_000.0 / (words[1] * PRONTO_CLOCK)).toInt(),
            data = words.drop(HEADER_WORDS).toIntArray(),
        )
    }

    companion object {
        private const val HEADER_WORDS = 4

        /** Period of the Pronto clock in microseconds. */
        const val PRONTO_CLOCK = 0.241246

        fun decodeOrNull(hexData: String): IRPattern? =
            runCatching { IRPatternDecoder(hexData).irPattern }.getOrNull()
    }
}
