package com.monuk7735.nope.remote.ui.remote

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monuk7735.nope.remote.infrared.RemoteKey
import com.monuk7735.nope.remote.integrated.RemoteI18n
import kotlin.math.atan2
import kotlin.math.hypot
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

private const val OK_FRACTION = 0.4f
private const val HOLD_DELAY_MS = 380L
private const val HOLD_INTERVAL_MS = 110L

/** Clockwise from the top, with the angle of the arrow and its unit vector. */
private enum class Sector(val key: RemoteKey, val angle: Float, val x: Int, val y: Int) {
    UP(RemoteKey.UP, 0f, 0, -1),
    RIGHT(RemoteKey.RIGHT, 90f, 1, 0),
    DOWN(RemoteKey.DOWN, 180f, 0, 1),
    LEFT(RemoteKey.LEFT, 270f, -1, 0),
}

/** Maps a touch to a key. Every point of the disc belongs to one, so no press gets lost. */
internal fun dpadKeyAt(x: Float, y: Float, diameter: Float): RemoteKey? {
    val dx = x - diameter / 2
    val dy = y - diameter / 2
    val distance = hypot(dx, dy)
    return when {
        distance > diameter / 2 -> null
        distance <= diameter * OK_FRACTION / 2 -> RemoteKey.OK
        else -> {
            val degrees = Math.toDegrees(atan2(dx.toDouble(), -dy.toDouble())) + 360.0 + 45.0
            Sector.entries[((degrees % 360.0) / 90.0).toInt()].key
        }
    }
}

/**
 * The navigation disc. It leans towards the pressed side, repeats held arrows, and sends out a ring
 * whenever a command really left the phone.
 */
@Composable
fun Dpad(
    diameter: Dp,
    accent: Color,
    onAccent: Color,
    signals: Flow<Unit>,
    onKey: (RemoteKey, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnKey by rememberUpdatedState(onKey)
    val scope = rememberCoroutineScope()
    var pressed by remember { mutableStateOf<RemoteKey?>(null) }
    val sector = Sector.entries.firstOrNull { it.key == pressed }

    val lean = spring<Float>(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)
    val leanX by animateFloatAsState((sector?.y ?: 0) * -5f, lean, label = "leanX")
    val leanY by animateFloatAsState((sector?.x ?: 0) * 5f, lean, label = "leanY")
    val okScale by animateFloatAsState(
        if (pressed == RemoteKey.OK) 0.92f else 1f,
        lean,
        label = "ok",
    )

    val pulse = remember { Animatable(1f) }
    LaunchedEffect(signals) {
        signals.collectLatest {
            pulse.snapTo(0f)
            pulse.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
        }
    }

    val colors = MaterialTheme.colorScheme
    val face = colors.surfaceContainer
    val rim = lerp(face, colors.onSurface, 0.16f)
    val ink = colors.onSurface

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(diameter)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val key = dpadKeyAt(down.position.x, down.position.y, size.width.toFloat())
                        ?: return@awaitEachGesture
                    down.consume()
                    pressed = key
                    currentOnKey(key, false)
                    val repeats = scope.launch {
                        if (key == RemoteKey.OK) return@launch
                        delay(HOLD_DELAY_MS)
                        while (true) {
                            currentOnKey(key, true)
                            delay(HOLD_INTERVAL_MS)
                        }
                    }
                    try {
                        waitForUpOrCancellation()?.consume()
                    } finally {
                        repeats.cancel()
                        pressed = null
                    }
                }
            },
    ) {
        Canvas(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationX = leanX
                    rotationY = leanY
                    cameraDistance = 14f * density
                },
        ) {
            val radius = size.minDimension / 2
            drawCircle(Brush.verticalGradient(listOf(lerp(face, ink, 0.05f), face)), radius)
            drawCircle(
                Brush.verticalGradient(listOf(rim, rim.copy(alpha = 0.25f))),
                radius - 0.75.dp.toPx(),
                style = Stroke(1.5.dp.toPx()),
            )
            for (entry in Sector.entries) drawArrow(entry, entry == sector, ink, accent)

            val progress = pulse.value
            if (progress < 1f) {
                val start = radius * OK_FRACTION
                drawCircle(
                    color = accent.copy(alpha = (1f - progress) * 0.55f),
                    radius = start + (radius - start) * progress,
                    style = Stroke(2.5.dp.toPx() * (1f - progress * 0.6f)),
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(diameter * OK_FRACTION)
                .graphicsLayer {
                    scaleX = okScale
                    scaleY = okScale
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(Brush.verticalGradient(listOf(lerp(accent, Color.White, 0.18f), accent)))
            }
            Text(
                "OK",
                color = onAccent,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
            )
        }

        // Touches are handled by the disc as a whole. Screen readers need separate keys.
        val reach = diameter * (0.5f + OK_FRACTION / 2) / 2
        for (entry in Sector.entries) {
            KeySemantics(
                key = entry.key,
                onKey = onKey,
                modifier = Modifier
                    .offset(x = reach * entry.x, y = reach * entry.y)
                    .size(diameter * 0.28f),
            )
        }
        KeySemantics(RemoteKey.OK, onKey, Modifier.size(diameter * OK_FRACTION))
    }
}

@Composable
private fun KeySemantics(key: RemoteKey, onKey: (RemoteKey, Boolean) -> Unit, modifier: Modifier) {
    val label = RemoteI18n.keyLabel(key)()
    Box(
        modifier.semantics {
            contentDescription = label
            role = Role.Button
            onClick {
                onKey(key, false)
                true
            }
        },
    )
}

private fun DrawScope.drawArrow(sector: Sector, isPressed: Boolean, ink: Color, accent: Color) {
    rotate(sector.angle) {
        if (isPressed) {
            drawArc(
                brush = Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.05f), accent.copy(alpha = 0.34f)),
                ),
                startAngle = -135f,
                sweepAngle = 90f,
                useCenter = true,
                size = Size(size.width, size.height),
            )
        }
        val half = 9.dp.toPx()
        val centerY = size.height * (1f - (0.5f + OK_FRACTION / 2)) / 2 +
            if (isPressed) -2.dp.toPx() else 0f
        val chevron = Path().apply {
            moveTo(center.x - half, centerY + half / 2)
            lineTo(center.x, centerY - half / 2)
            lineTo(center.x + half, centerY + half / 2)
        }
        drawPath(
            chevron,
            color = if (isPressed) accent else ink.copy(alpha = 0.86f),
            style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
