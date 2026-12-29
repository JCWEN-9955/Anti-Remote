package com.monuk7735.nope.remote.models.database

import android.os.Parcelable
import android.os.Vibrator
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.monuk7735.nope.remote.infrared.IRController
import com.monuk7735.nope.remote.models.custom.macros.MacroTransmit
import kotlinx.coroutines.delay
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "macros")
data class MacroDataDBModel(
    @PrimaryKey(autoGenerate = true)
    val id: Int,
    val name: String,
    val macroUnits: List<MacroTransmit>,
) : Parcelable {
    /** Sends all steps in order. Returns when the last one had time to take effect. */
    suspend fun execute(irController: IRController?, vibrator: Vibrator? = null) {
        for (step in macroUnits) {
            irController?.transmit(step.irPattern, vibrator)
            delay(STEP_DELAY_MS)
        }
    }

    private companion object {
        const val STEP_DELAY_MS = 500L
    }
}
