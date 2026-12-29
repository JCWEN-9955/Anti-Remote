package com.monuk7735.nope.remote.ui.settings

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.monuk7735.nope.remote.integrated.AppShortcutPresets
import com.monuk7735.nope.remote.integrated.IntegratedRemotePrefs
import com.monuk7735.nope.remote.integrated.IntegratedRemoteSettings
import com.monuk7735.nope.remote.integrated.L
import com.monuk7735.nope.remote.integrated.ThemeColorSet
import com.monuk7735.nope.remote.integrated.ThemePresetOption
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.AppSheet
import com.monuk7735.nope.remote.ui.components.QuietButton
import com.monuk7735.nope.remote.ui.components.SectionTitle
import com.monuk7735.nope.remote.ui.components.SegmentedChoice
import com.monuk7735.nope.remote.ui.components.SettingsCard
import com.monuk7735.nope.remote.ui.components.SwitchRow
import com.monuk7735.nope.remote.ui.remote.SheetTextField
import com.monuk7735.nope.remote.ui.theme.parseHex

private enum class Mode { SYSTEM, LIGHT, DARK }

/** The four colors a user can choose. All others are derived from them. */
private enum class Slot(
    val label: L,
    val read: (ThemeColorSet) -> String,
    val write: (ThemeColorSet, String) -> ThemeColorSet,
) {
    BACKGROUND(Str.colorBackground, { it.bgHex }, { set, hex -> set.copy(bgHex = hex) }),
    CARD(Str.colorKeys, { it.cardHex }, { set, hex -> set.copy(cardHex = hex) }),
    TEXT(Str.colorText, { it.textHex }, { set, hex -> set.copy(textHex = hex) }),
    ACCENT(Str.colorAccent, { it.accentHex }, { set, hex -> set.copy(accentHex = hex) }),
}

/** Changes apply at once, so the whole screen is the preview. */
@Composable
fun ThemeSheet(
    settings: IntegratedRemoteSettings,
    onUpdate: ((IntegratedRemoteSettings) -> IntegratedRemoteSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    val isDark = settings.useDarkTheme
    val colors = if (isDark) settings.darkColors else settings.lightColors
    var slot by rememberSaveable { mutableStateOf(Slot.ACCENT) }

    fun setColors(next: ThemeColorSet) = onUpdate {
        if (it.useDarkTheme) it.copy(darkColors = next) else it.copy(lightColors = next)
    }

    AppSheet(Str.themeAndColors(), onDismiss, fillsHeight = true) {
        SegmentedChoice(
            options = listOf(
                Mode.SYSTEM to Str.followSystem(),
                Mode.LIGHT to Str.light(),
                Mode.DARK to Str.dark(),
            ),
            selected = when {
                settings.followSystemTheme -> Mode.SYSTEM
                isDark -> Mode.DARK
                else -> Mode.LIGHT
            },
            onSelect = { mode ->
                onUpdate {
                    it.copy(
                        followSystemTheme = mode == Mode.SYSTEM,
                        useDarkTheme = if (mode == Mode.SYSTEM) {
                            it.useDarkTheme
                        } else {
                            mode == Mode.DARK
                        },
                    )
                }
            },
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            SettingsCard {
                SwitchRow(
                    Str.wallpaperColors(),
                    settings.useDynamicColors,
                    { value -> onUpdate { it.copy(useDynamicColors = value) } },
                )
            }
        }
        if (settings.useDynamicColors) return@AppSheet
        if (settings.followSystemTheme) {
            SegmentedChoice(
                options = listOf(false to Str.editLight(), true to Str.editDark()),
                selected = isDark,
                onSelect = { value -> onUpdate { it.copy(useDarkTheme = value) } },
            )
        }

        Presets(
            if (isDark) {
                AppShortcutPresets.DARK_THEME_PRESETS
            } else {
                AppShortcutPresets.LIGHT_THEME_PRESETS
            },
            colors,
            ::setColors,
        )
        SectionTitle(Str.ownColors())
        SegmentedChoice(
            options = Slot.entries.map { it to it.label() },
            selected = slot,
            onSelect = { slot = it },
        )
        ColorPicker(slot.read(colors)) { setColors(slot.write(colors, it)) }
        QuietButton(
            Str.resetColors(),
            {
                setColors(if (isDark) ThemeColorSet.DEFAULT_DARK else ThemeColorSet.DEFAULT_LIGHT)
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun Presets(
    presets: List<ThemePresetOption>,
    selected: ThemeColorSet,
    onSelect: (ThemeColorSet) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState()),
    ) {
        for (preset in presets) {
            val isSelected = preset.colors == selected
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .width(76.dp)
                    .clip(MaterialTheme.shapes.small)
                    .clickable(role = Role.RadioButton) { onSelect(preset.colors) },
            ) {
                PresetPreview(preset.colors, isSelected)
                Text(
                    preset.name(),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** A tiny remote in the colors of the preset. */
@Composable
private fun PresetPreview(colors: ThemeColorSet, isSelected: Boolean) {
    val outline = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    Canvas(
        Modifier
            .size(width = 68.dp, height = 84.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(parseHex(colors.bgHex, Color.Black))
            .border(if (isSelected) 2.5.dp else 1.dp, outline, MaterialTheme.shapes.medium),
    ) {
        val card = parseHex(colors.cardHex, Color.DarkGray)
        val disc = Offset(center.x, size.height * 0.42f)
        drawCircle(card, 20.dp.toPx(), disc)
        drawCircle(parseHex(colors.accentHex, Color.White), 8.dp.toPx(), disc)
        for (x in listOf(0.28f, 0.72f)) {
            drawCircle(card, 6.dp.toPx(), Offset(size.width * x, size.height * 0.82f))
        }
        drawCircle(
            parseHex(colors.textHex, Color.White),
            2.dp.toPx(),
            Offset(center.x, size.height * 0.82f),
        )
    }
}

@Composable
private fun ColorPicker(hex: String, onChange: (String) -> Unit) {
    var hsv by remember { mutableStateOf(hsvOf(hex)) }
    // Follow changes from outside, but keep the hue while a color passes through gray.
    if (hexOf(hsv) != hex) hsv = hsvOf(hex)
    var input by remember(hex) { mutableStateOf(hex) }
    val hueLabel = Str.hue()
    val shadeLabel = Str.shade()

    fun set(next: Triple<Float, Float, Float>) {
        hsv = next
        onChange(hexOf(next))
    }

    val (hue, saturation, value) = hsv
    val pure = Color.hsv(hue, 1f, 1f)
    DragArea(
        shadeLabel,
        Modifier.fillMaxWidth().height(150.dp).clip(MaterialTheme.shapes.medium),
        onDrag = { x, y -> set(Triple(hsv.first, x, 1f - y)) },
    ) {
        drawRect(Brush.horizontalGradient(listOf(Color.White, pure)))
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
        drawHandle(Offset(saturation * size.width, (1f - value) * size.height))
    }
    DragArea(
        hueLabel,
        Modifier.fillMaxWidth().height(34.dp).clip(CircleShape),
        onDrag = { x, _ -> set(Triple(x * 359.9f, hsv.second, hsv.third)) },
    ) {
        drawRect(Brush.horizontalGradient(HUES))
        drawHandle(Offset(hue / 360f * size.width, center.y))
    }
    SheetTextField(
        input,
        { text ->
            input = text.take(7)
            val normalized = IntegratedRemotePrefs.normalizeHexOrNull(text)
            if (normalized != null && text.removePrefix("#").length == 6) onChange(normalized)
        },
        Str.hexCode(),
        isError = IntegratedRemotePrefs.normalizeHexOrNull(input) == null,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            keyboardType = KeyboardType.Ascii,
        ),
    )
}

private val HUES = (0..6).map { Color.hsv(it * 60f % 360f, 1f, 1f) }

private fun hsvOf(hex: String): Triple<Float, Float, Float> {
    val result = FloatArray(3)
    val color = parseHex(hex, Color.Black)
    android.graphics.Color.RGBToHSV(
        (color.red * 255 + 0.5f).toInt(),
        (color.green * 255 + 0.5f).toInt(),
        (color.blue * 255 + 0.5f).toInt(),
        result,
    )
    return Triple(result[0], result[1], result[2])
}

private fun hexOf(hsv: Triple<Float, Float, Float>): String {
    val argb = android.graphics.Color.HSVToColor(floatArrayOf(hsv.first, hsv.second, hsv.third))
    return "#" + (argb and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')
}

private fun DrawScope.drawHandle(position: Offset) {
    val radius = 10.dp.toPx()
    val inside = Offset(
        position.x.coerceIn(radius, size.width - radius),
        position.y.coerceIn(radius, size.height - radius),
    )
    drawCircle(Color.Black.copy(alpha = 0.35f), radius + 1.dp.toPx(), inside)
    drawCircle(Color.White, radius, inside, style = Stroke(3.dp.toPx()))
}

/** Reports the position of a finger as fractions of the size, from touch-down on. */
@Composable
private fun DragArea(
    label: String,
    modifier: Modifier,
    onDrag: (x: Float, y: Float) -> Unit,
    onDraw: DrawScope.() -> Unit,
) {
    val currentOnDrag by rememberUpdatedState(onDrag)
    Box(modifier.semantics { contentDescription = label }) {
        Canvas(
            Modifier.matchParentSize().pointerInput(Unit) {
                fun report(position: Offset) = currentOnDrag(
                    (position.x / size.width).coerceIn(0f, 1f),
                    (position.y / size.height).coerceIn(0f, 1f),
                )
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    report(down.position)
                    drag(down.id) {
                        it.consume()
                        report(it.position)
                    }
                }
            },
            onDraw = onDraw,
        )
    }
}
