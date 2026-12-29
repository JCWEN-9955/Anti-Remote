package com.monuk7735.nope.remote.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.core.os.ConfigurationCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monuk7735.nope.remote.integrated.IntegratedRemotePrefs
import com.monuk7735.nope.remote.integrated.IntegratedRemoteSettings
import com.monuk7735.nope.remote.integrated.LocalAppLang
import com.monuk7735.nope.remote.integrated.SettingsStore
import com.monuk7735.nope.remote.integrated.ThemeColorSet
import com.monuk7735.nope.remote.integrated.resolveAppLanguage
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

/** Colors with a fixed meaning that Material's scheme has no slot for. */
@Immutable
data class SignalColors(
    val connected: Color,
    val attention: Color,
    /** Marks the TV wherever the box is marked with the primary color. */
    val tv: Color,
    val onTv: Color,
)

val LocalSignalColors = staticCompositionLocalOf {
    SignalColors(Color.Green, Color.Yellow, Color.Red, Color.White)
}

private val Ember = Color(0xFFFF9B71)
private val EmberDeep = Color(0xFFB8420F)
private val Lagoon = Color(0xFF6BD6C6)
private val LagoonDeep = Color(0xFF0B6E64)

fun parseHex(hex: String, fallback: Color): Color =
    IntegratedRemotePrefs.normalizeHexOrNull(hex)?.let { Color(it.toColorInt()) } ?: fallback

/** Black or white, whichever is easier to read on [background]. */
fun readableOn(background: Color): Color =
    if (background.luminance() > 0.36f) Color(0xFF111113) else Color.White

private fun hueOf(color: Color): FloatArray = FloatArray(3).also {
    android.graphics.Color.RGBToHSV(
        (color.red * 255).toInt(),
        (color.green * 255).toInt(),
        (color.blue * 255).toInt(),
        it,
    )
}

/** Ember, unless the user picked an accent that looks like it. */
private fun tvAccentFor(accent: Color, isDark: Boolean): Color {
    val ember = if (isDark) Ember else EmberDeep
    val (accentHue, saturation) = hueOf(accent)
    val difference = abs(accentHue - hueOf(ember)[0])
    val isSimilar = saturation > 0.25f && min(difference, 360f - difference) < 35f
    return if (isSimilar) (if (isDark) Lagoon else LagoonDeep) else ember
}

/** Derives a full scheme from the four colors a user can choose. */
fun colorSchemeFrom(colors: ThemeColorSet, isDark: Boolean): ColorScheme {
    val defaults = if (isDark) ThemeColorSet.DEFAULT_DARK else ThemeColorSet.DEFAULT_LIGHT
    val background = parseHex(colors.bgHex, parseHex(defaults.bgHex, Color.Black))
    val card = parseHex(colors.cardHex, parseHex(defaults.cardHex, Color.DarkGray))
    val text = parseHex(colors.textHex, parseHex(defaults.textHex, Color.White))
    val accent = parseHex(colors.accentHex, parseHex(defaults.accentHex, Color.White))
    val tv = tvAccentFor(accent, isDark)

    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent,
        onPrimary = readableOn(accent),
        primaryContainer = accent.copy(alpha = 0.18f).compositeOver(card),
        onPrimaryContainer = text,
        secondary = lerp(accent, text, 0.35f),
        onSecondary = readableOn(lerp(accent, text, 0.35f)),
        secondaryContainer = lerp(card, text, 0.12f),
        onSecondaryContainer = text,
        tertiary = tv,
        onTertiary = readableOn(tv),
        tertiaryContainer = tv.copy(alpha = 0.18f).compositeOver(card),
        onTertiaryContainer = text,
        error = if (isDark) Color(0xFFFF7A70) else Color(0xFFBA1A1A),
        onError = if (isDark) Color(0xFF35030A) else Color.White,
        errorContainer = (if (isDark) Color(0xFFFF5247) else Color(0xFFD92D20))
            .copy(alpha = if (isDark) 0.22f else 0.14f).compositeOver(card),
        onErrorContainer = if (isDark) Color(0xFFFFB4AB) else Color(0xFF8C1D18),
        background = background,
        onBackground = text,
        surface = background,
        onSurface = text,
        // Must differ from the containers: Material picks the text color by comparing backgrounds.
        surfaceVariant = lerp(card, text, 0.03f),
        onSurfaceVariant = lerp(background, text, 0.66f),
        surfaceContainerLowest = background,
        surfaceContainerLow = lerp(background, card, 0.7f),
        surfaceContainer = card,
        surfaceContainerHigh = lerp(card, text, 0.05f),
        surfaceContainerHighest = lerp(card, text, 0.10f),
        surfaceTint = Color.Transparent,
        outline = lerp(background, text, 0.42f),
        outlineVariant = lerp(background, text, 0.15f),
        inverseSurface = text,
        inverseOnSurface = background,
        inversePrimary = accent,
        scrim = Color.Black,
    )
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

private val AppTypography = Typography().run {
    fun TextStyle.with(weight: FontWeight = FontWeight.Normal) =
        copy(fontWeight = weight, letterSpacing = 0.sp)
    copy(
        headlineMedium = headlineMedium.with(FontWeight.Bold),
        headlineSmall = headlineSmall.with(FontWeight.Bold),
        titleLarge = titleLarge.with(FontWeight.Bold).copy(fontSize = 21.sp),
        titleMedium = titleMedium.with(FontWeight.SemiBold),
        titleSmall = titleSmall.with(FontWeight.SemiBold),
        bodyLarge = bodyLarge.with(),
        bodyMedium = bodyMedium.with(),
        bodySmall = bodySmall.with(),
        labelLarge = labelLarge.with(FontWeight.SemiBold),
        labelMedium = labelMedium.with(FontWeight.Medium),
        labelSmall = labelSmall.with(FontWeight.Medium),
    )
}

/** Theme and language of every screen, taken from the user's settings. */
@Composable
fun AntiRemoteTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val settings by SettingsStore.get(context).settings.collectAsStateWithLifecycle()
    AntiRemoteTheme(settings, content)
}

@Composable
fun AntiRemoteTheme(settings: IntegratedRemoteSettings, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val isDark =
        if (settings.followSystemTheme) isSystemInDarkTheme() else settings.useDarkTheme
    val isDynamic =
        settings.useDynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val palette = if (isDark) settings.darkColors else settings.lightColors
    val scheme = remember(isDark, isDynamic, palette) {
        when {
            !isDynamic || Build.VERSION.SDK_INT < Build.VERSION_CODES.S ->
                colorSchemeFrom(palette, isDark)
            isDark -> dynamicDarkColorScheme(context)
            else -> dynamicLightColorScheme(context)
        }
    }
    val hasLightBackground = scheme.surface.luminance() > 0.5f
    val signalColors = remember(scheme) {
        SignalColors(
            connected = if (hasLightBackground) Color(0xFF15803D) else Color(0xFF5EE08B),
            attention = if (hasLightBackground) Color(0xFFB45309) else Color(0xFFFFC46B),
            tv = scheme.tertiary,
            onTv = scheme.onTertiary,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            // Shows for a moment during transitions and while the keyboard moves.
            window.decorView.setBackgroundColor(scheme.background.toArgb())
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = hasLightBackground
                isAppearanceLightNavigationBars = hasLightBackground
            }
        }
    }

    // Reading the configuration makes "follow system" react to a new system language.
    val locale =
        ConfigurationCompat.getLocales(LocalConfiguration.current)[0] ?: Locale.getDefault()
    val lang = remember(settings.appLanguage, locale) {
        resolveAppLanguage(settings.appLanguage, locale)
    }
    CompositionLocalProvider(LocalSignalColors provides signalColors, LocalAppLang provides lang) {
        MaterialTheme(
            colorScheme = scheme,
            shapes = AppShapes,
            typography = AppTypography,
            content = content,
        )
    }
}
