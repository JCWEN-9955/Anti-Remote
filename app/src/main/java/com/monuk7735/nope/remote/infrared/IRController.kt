package com.monuk7735.nope.remote.infrared

import android.content.Context
import android.hardware.ConsumerIrManager
import android.os.Vibrator
import android.util.Log
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.utils.VibrationHelper
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

/**
 * Sends IR signals. [ConsumerIrManager.transmit] blocks for as long as the signal lasts, often more
 * than 100 ms, so all signals of the app go through one background thread. That keeps the UI
 * smooth and guarantees that two signals never overlap.
 */
class IRController(
    private val consumerIrManager: ConsumerIrManager,
    private val context: Context? = null,
) {

    fun transmit(
        irPattern: IRPattern,
        vibrator: Vibrator? = null,
        hapticMs: Long = DEFAULT_HAPTIC_MS,
    ) {
        if (hapticMs > 0) {
            when {
                context != null -> VibrationHelper.vibrate(context, vibrator, hapticMs)
                vibrator != null -> VibrationHelper.vibrate(vibrator, hapticMs)
            }
        }
        enqueue(irPattern)
    }

    /** Sends without haptic feedback, for macros and held keys. */
    fun transmitAll(patterns: List<IRPattern>) = patterns.forEach(::enqueue)

    /** True while signals are waiting. Held keys skip a beat then, so they stop on release. */
    val isBusy: Boolean get() = executor.queue.isNotEmpty()

    private fun enqueue(pattern: IRPattern) {
        val intervals = pattern.intervals
        if (intervals.isEmpty() || pattern.frequency <= 0) return
        executor.execute {
            // Some drivers reject zero-length intervals, which appear in converted codes.
            val safe = IntArray(intervals.size) { intervals[it].coerceAtLeast(1) }
            try {
                consumerIrManager.transmit(pattern.frequency, safe)
            } catch (e: RuntimeException) {
                Log.w(TAG, "The IR emitter rejected a signal", e)
            }
        }
    }

    companion object {
        private const val TAG = "IRController"
        private const val DEFAULT_HAPTIC_MS = 100L
        private const val MAX_PENDING = 32

        private val executor = ThreadPoolExecutor(
            1,
            1,
            10L,
            TimeUnit.SECONDS,
            ArrayBlockingQueue(MAX_PENDING),
            { task -> Thread(task, "ir-transmit").apply { priority = Thread.MAX_PRIORITY } },
            ThreadPoolExecutor.DiscardPolicy(),
        ).apply { allowCoreThreadTimeOut(true) }

        /** Null when the phone has no IR emitter. */
        fun create(context: Context): IRController? {
            val manager =
                context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
            val hasEmitter = runCatching { manager?.hasIrEmitter() == true }.getOrDefault(false)
            return if (manager != null && hasEmitter) {
                IRController(manager, context.applicationContext)
            } else {
                null
            }
        }
    }
}
