package com.monuk7735.nope.remote.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val HOLD_DELAY_MS = 420L
private const val HOLD_INTERVAL_MS = 115L

/**
 * A key that acts on touch-down, like a real remote, and repeats while it is held.
 *
 * [onPress] receives true for the repeats, so they can skip haptics and messages.
 */
fun Modifier.repeatingPress(
    label: String,
    interactionSource: MutableInteractionSource,
    onPress: (isRepeat: Boolean) -> Unit,
): Modifier = composed {
    val currentOnPress by rememberUpdatedState(onPress)
    val scope = rememberCoroutineScope()
    semantics(mergeDescendants = true) {
        role = Role.Button
        contentDescription = label
        onClick {
            currentOnPress(false)
            true
        }
    }.pointerInput(interactionSource) {
        awaitEachGesture {
            val down = awaitFirstDown()
            down.consume()
            val press = PressInteraction.Press(down.position)
            interactionSource.tryEmit(press)
            currentOnPress(false)
            val repeats = scope.launch {
                delay(HOLD_DELAY_MS)
                while (true) {
                    currentOnPress(true)
                    delay(HOLD_INTERVAL_MS)
                }
            }
            try {
                val up = waitForUpOrCancellation()
                up?.consume()
            } finally {
                repeats.cancel()
                interactionSource.tryEmit(PressInteraction.Release(press))
            }
        }
    }
}
