package com.monuk7735.nope.remote

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.monuk7735.nope.remote.composables.IntegratedRemoteScreen
import com.monuk7735.nope.remote.integrated.IntegratedRemotePrefs
import com.monuk7735.nope.remote.integrated.RefreshRateOption
import com.monuk7735.nope.remote.integrated.ThemeColorSet
import com.monuk7735.nope.remote.ui.theme.AppTypography
import com.monuk7735.nope.remote.utils.SystemBarHelper
import kotlin.math.abs

class IntegratedRemoteActivity : ComponentActivity() {

    private var volumeKeyHandler: ((KeyEvent) -> Boolean)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            var settings by remember {
                mutableStateOf(IntegratedRemotePrefs.load(this@IntegratedRemoteActivity))
            }
            val activeColors = if (settings.useDarkTheme) {
                settings.darkColors
            } else {
                settings.lightColors
            }
            val colorScheme = remember(settings.useDarkTheme, activeColors) {
                buildIntegratedColorScheme(settings.useDarkTheme, activeColors)
            }
            val lightBars = colorScheme.surface.luminance() > 0.5f

            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val window = (view.context as Activity).window
                    SystemBarHelper.setTransparentSystemBars(window)
                    val insetsController = WindowCompat.getInsetsController(window, view)
                    insetsController.isAppearanceLightStatusBars = lightBars
                    insetsController.isAppearanceLightNavigationBars = lightBars
                }
            }

            LaunchedEffect(settings.refreshRate) {
                applyPreferredRefreshRate(settings.refreshRate)
            }

            MaterialTheme(
                colorScheme = colorScheme,
                typography = AppTypography,
            ) {
                IntegratedRemoteScreen(
                    initialSettings = settings,
                    onSettingsChanged = { settings = it },
                    onBack = { finish() },
                    onRegisterVolumeHandler = { volumeKeyHandler = it },
                )
            }
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
            event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
        ) {
            if (volumeKeyHandler?.invoke(event) == true) {
                return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun applyPreferredRefreshRate(option: RefreshRateOption) {
        val params = window.attributes
        if (option == RefreshRateOption.DEFAULT) {
            if (params.preferredDisplayModeId != 0) {
                params.preferredDisplayModeId = 0
                window.attributes = params
            }
            return
        }

        val currentDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display
        } else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay
        } ?: return

        val currentMode = currentDisplay.mode ?: return
        val supported = currentDisplay.supportedModes ?: return
        val sameRes = supported.filter {
            it.physicalWidth == currentMode.physicalWidth &&
                it.physicalHeight == currentMode.physicalHeight
        }
        val candidates = if (sameRes.isNotEmpty()) sameRes else supported.toList()
        val best = candidates
            .filter { abs(it.refreshRate - option.targetHz) <= 3f }
            .minByOrNull { abs(it.refreshRate - option.targetHz) }

        val targetModeId = best?.modeId ?: 0
        if (params.preferredDisplayModeId != targetModeId) {
            params.preferredDisplayModeId = targetModeId
            window.attributes = params
        }
    }
}

internal fun parseColorHex(hex: String, fallback: Color): Color {
    val normalized = IntegratedRemotePrefs.normalizeHexOrNull(hex) ?: return fallback
    return try {
        Color(android.graphics.Color.parseColor(normalized))
    } catch (_: Exception) {
        fallback
    }
}

internal fun contrastTextColor(bg: Color): Color =
    if (bg.luminance() > 0.52f) Color.Black else Color.White

internal fun buildIntegratedColorScheme(useDark: Boolean, colors: ThemeColorSet): ColorScheme {
    val fallbackBg = if (useDark) Color(0xFF000000) else Color(0xFFFFFFFF)
    val fallbackCard = if (useDark) Color(0xFF161619) else Color(0xFFF1F3F6)
    val fallbackText = if (useDark) Color(0xFFF2F4F7) else Color(0xFF111827)
    val fallbackAccent = if (useDark) Color(0xFF8AB4F8) else Color(0xFF1A66B8)

    val bg = parseColorHex(colors.bgHex, fallbackBg)
    val card = parseColorHex(colors.cardHex, fallbackCard)
    val text = parseColorHex(colors.textHex, fallbackText)
    val accent = parseColorHex(colors.accentHex, fallbackAccent)
    val onAccent = contrastTextColor(accent)
    val primaryContainer = accent.copy(alpha = if (useDark) 0.24f else 0.16f).compositeOver(bg)
    val outlineVar = text.copy(alpha = if (useDark) 0.14f else 0.12f).compositeOver(bg)

    val base = if (useDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = primaryContainer,
        onPrimaryContainer = text,
        secondary = if (useDark) Color(0xFF80CBC4) else Color(0xFF2E6B5E),
        onSecondary = if (useDark) Color(0xFF00332C) else Color.White,
        secondaryContainer = if (useDark) Color(0xFF0F3F38) else Color(0xFFC9EDE3),
        onSecondaryContainer = if (useDark) Color(0xFFC9EDE3) else Color(0xFF07201A),
        tertiary = if (useDark) Color(0xFFD4BBFF) else Color(0xFF6A4C93),
        onTertiary = if (useDark) Color(0xFF3B1D61) else Color.White,
        error = if (useDark) Color(0xFFFFB4AB) else Color(0xFFBA1A1A),
        errorContainer = if (useDark) Color(0xFF5C0005) else Color(0xFFFFDADA),
        onErrorContainer = if (useDark) Color(0xFFFFDAD6) else Color(0xFF410002),
        background = bg,
        onBackground = text,
        surface = bg,
        onSurface = text,
        surfaceVariant = card,
        onSurfaceVariant = text.copy(alpha = 0.68f),
        surfaceContainerLowest = bg,
        surfaceContainerLow = card,
        surfaceContainer = card,
        surfaceContainerHigh = card,
        surfaceContainerHighest = card,
        outline = text.copy(alpha = 0.35f),
        outlineVariant = outlineVar,
    )
}
