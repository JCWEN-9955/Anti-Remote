package com.monuk7735.nope.remote.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Gives [content] the size of the largest of [reserve], so that a change of content moves nothing
 * around it. The reserve is only measured: it is never drawn, touched or read aloud.
 *
 * With [canGrow] content that turns out larger still gets the room it needs.
 */
@Composable
fun StableSize(
    reserve: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.TopStart,
    canGrow: Boolean = true,
    content: @Composable () -> Unit,
) {
    Layout(contents = listOf(reserve, content), modifier = modifier) { (hidden, shown), limits ->
        val loose = limits.copy(minWidth = 0, minHeight = 0)
        val reserved = hidden.map { it.measure(loose) }
        val minWidth = maxOf(limits.minWidth, reserved.maxOfOrNull { it.width } ?: 0)
        val minHeight = maxOf(limits.minHeight, reserved.maxOfOrNull { it.height } ?: 0)
        val placeables = shown.map {
            it.measure(if (canGrow) loose else loose.copy(maxHeight = minHeight))
        }
        val width = maxOf(minWidth, placeables.maxOfOrNull { it.width } ?: 0)
        val height = maxOf(minHeight, placeables.maxOfOrNull { it.height } ?: 0)
        layout(width, height) {
            for (placeable in placeables) {
                val position: IntOffset = alignment.align(
                    IntSize(placeable.width, placeable.height),
                    IntSize(width, height),
                    layoutDirection,
                )
                placeable.place(position)
            }
        }
    }
}

/** A text that keeps the size of the longest of its [variants] in the current language. */
@Composable
fun StableText(
    text: String,
    variants: List<String>,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    alignment: Alignment = Alignment.TopStart,
) = StableSize(
    reserve = { for (variant in variants) Text(variant, style = style, textAlign = textAlign) },
    modifier = modifier,
    alignment = alignment,
) { Text(text, color = color, style = style, textAlign = textAlign) }

/** True where height is scarce, such as on a phone in landscape. */
@Composable
@ReadOnlyComposable
fun isShortScreen(): Boolean = LocalConfiguration.current.screenHeightDp < 480

/** For lists that scroll behind the navigation bar instead of ending above it. */
@Composable
fun PaddingValues.withoutBottom(): PaddingValues {
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(direction),
        top = calculateTopPadding(),
        end = calculateEndPadding(direction),
    )
}
