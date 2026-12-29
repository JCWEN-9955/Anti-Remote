package com.monuk7735.nope.remote.infrared.patterns

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * A stored IR signal. Saved as JSON by the database, so [irPatternType], [frequency] and [data]
 * must keep their names. Older versions also stored derived arrays, which are ignored now.
 */
@Parcelize
class IRPattern(val irPatternType: IRPatternType, val frequency: Int, val data: IntArray) :
    Parcelable {

    /** Durations in microseconds, starting with a mark. */
    val intervals: IntArray
        get() = when (irPatternType) {
            IRPatternType.Intervals -> data
            IRPatternType.Cycles -> {
                val period = 1_000_000.0 / frequency
                IntArray(data.size) { (data[it] * period).toInt() }
            }
        }
}
