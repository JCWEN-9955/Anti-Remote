package com.monuk7735.nope.remote.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer

/** Read in the draw phase only, so a press never recomposes the key. */
fun Modifier.pressScale(isPressed: Boolean, pressed: Float = 0.955f): Modifier = composed {
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressed else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "pressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** [compositeOver] for opaque backgrounds. */
internal fun Color.compositeOverSafe(background: Color): Color =
    if (background.alpha == 0f) this else compositeOver(background)
