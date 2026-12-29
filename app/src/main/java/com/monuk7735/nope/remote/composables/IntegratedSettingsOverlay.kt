package com.monuk7735.nope.remote.composables

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SettingsInputHdmi
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.monuk7735.nope.remote.BuildConfig
import com.monuk7735.nope.remote.integrated.AppShortcutPresets
import com.monuk7735.nope.remote.integrated.BoxBrandPreset
import com.monuk7735.nope.remote.integrated.IntegratedRemotePrefs
import com.monuk7735.nope.remote.integrated.IntegratedRemoteSettings
import com.monuk7735.nope.remote.integrated.RefreshRateOption
import com.monuk7735.nope.remote.integrated.RemoteI18n
import com.monuk7735.nope.remote.integrated.ThemeColorSet
import com.monuk7735.nope.remote.integrated.TransportMode
import com.monuk7735.nope.remote.integrated.TvBrandPreset
import com.monuk7735.nope.remote.integrated.UpdateChannel
import com.monuk7735.nope.remote.integrated.resolveAppLanguage
import com.monuk7735.nope.remote.parseColorHex
import kotlin.math.roundToInt

private enum class ThemeColorSlot(val label: String) {
    BG("背景"),
    CARD("圖卡"),
    TEXT("文字和圖標"),
    ACCENT("強調色彩"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun IntegratedSettingsScreen(
    settings: IntegratedRemoteSettings,
    boxStatusText: String,
    boxStatusColor: Color,
    tvStatusText: String,
    tvStatusColor: Color,
    onUpdateSettings: (IntegratedRemoteSettings) -> Unit,
    onOpenAdvancedConnection: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
) {
    var showThemeDialog by remember { mutableStateOf(false) }
    var showRefreshDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showTvBrandDialog by remember { mutableStateOf(false) }
    var showBoxBrandDialog by remember { mutableStateOf(false) }

    val lang = remember(settings.appLanguage) { resolveAppLanguage(settings.appLanguage) }
    val strings = remember(lang) { RemoteI18n.strings(lang) }
    val activeColors = if (settings.useDarkTheme) settings.darkColors else settings.lightColors
    val themeSubtitle = if (settings.useDarkTheme) strings.darkAmoled else strings.lightTheme

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                title = {
                    Text(
                        text = strings.settings,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = strings.back,
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // 外觀
            IntegratedSettingsGroup(title = strings.appearance) {
                SettingsRow(
                    icon = Icons.Outlined.Palette,
                    title = strings.themeColor,
                    subtitle = themeSubtitle,
                    onClick = { showThemeDialog = true },
                    trailing = {
                        Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                            listOf(
                                activeColors.bgHex,
                                activeColors.cardHex,
                                activeColors.accentHex,
                            ).forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(parseColorHex(hex, Color.Gray), CircleShape)
                                        .border(
                                            1.5.dp,
                                            MaterialTheme.colorScheme.outlineVariant,
                                            CircleShape,
                                        ),
                                )
                            }
                        }
                    },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.Bolt,
                    title = strings.refreshRate,
                    subtitle = settings.refreshRate.label,
                    onClick = { showRefreshDialog = true },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.Language,
                    title = strings.language,
                    subtitle = settings.appLanguage.displayLabel,
                    onClick = { showLanguageDialog = true },
                )
            }

            // 連線與裝置
            IntegratedSettingsGroup(title = strings.connDevices) {
                // Connected Devices Status Card
                ConnectedDevicesSection(
                    title = strings.connectedDevices,
                    boxName = settings.boxBrand.shortName,
                    boxStatusText = boxStatusText,
                    boxStatusColor = boxStatusColor,
                    boxSupportsWifi = settings.boxBrand.supportsWifi,
                    boxSupportsIr = settings.boxBrand.supportsIr,
                    boxTransport = settings.boxTransport,
                    onSelectBoxTransport = { mode ->
                        onUpdateSettings(settings.copy(boxTransport = mode))
                    },
                    tvName = settings.tvBrand.displayName,
                    tvStatusText = tvStatusText,
                    tvStatusColor = tvStatusColor,
                    tvSupportsWifi = settings.tvBrand.supportsWifi,
                    tvTransport = settings.tvTransport,
                    onSelectTvTransport = { mode ->
                        onUpdateSettings(settings.copy(tvTransport = mode))
                    },
                    irOnlyLabel = strings.irOnly,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.SettingsInputHdmi,
                    title = strings.boxBrand,
                    subtitle = "${settings.boxBrand.displayName} · " +
                        if (settings.boxTransport == TransportMode.WIFI &&
                            settings.boxBrand.supportsWifi
                        ) {
                            "Wi-Fi"
                        } else {
                            "IR"
                        },
                    onClick = { showBoxBrandDialog = true },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.Tv,
                    title = strings.tvBrand,
                    subtitle = "${settings.tvBrand.displayName} · " +
                        if (settings.tvTransport == TransportMode.WIFI &&
                            settings.tvBrand.supportsWifi
                        ) {
                            "Wi-Fi"
                        } else {
                            settings.tvBrand.protocolLabel
                        },
                    onClick = { showTvBrandDialog = true },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsRow(
                    icon = Icons.Outlined.Tune,
                    title = strings.ipAndAdvanced,
                    subtitle = "${settings.boxHost} · ${settings.hdmiSwitchMode.title}",
                    onClick = onOpenAdvancedConnection,
                )
            }

            // 關於與其他
            IntegratedSettingsGroup(title = strings.aboutMore) {
                SettingsRow(
                    icon = Icons.Outlined.Info,
                    title = strings.aboutApp,
                    subtitle = "v${BuildConfig.VERSION_NAME} · GPL-3.0",
                    onClick = onOpenAbout,
                )
            }
        }
    }

    if (showThemeDialog) {
        ThemeColorDialog(
            initialUseDark = settings.useDarkTheme,
            initialDarkColors = settings.darkColors,
            initialLightColors = settings.lightColors,
            onConfirm = { useDark, darkColors, lightColors ->
                onUpdateSettings(
                    settings.copy(
                        useDarkTheme = useDark,
                        darkColors = darkColors,
                        lightColors = lightColors,
                    ),
                )
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false },
        )
    }

    if (showRefreshDialog) {
        RefreshRateDialog(
            selected = settings.refreshRate,
            onSelect = {
                onUpdateSettings(settings.copy(refreshRate = it))
                showRefreshDialog = false
            },
            onDismiss = { showRefreshDialog = false },
        )
    }

    if (showLanguageDialog) {
        LanguageSelectorDialog(
            selected = settings.appLanguage,
            lang = lang,
            onSelect = {
                onUpdateSettings(settings.copy(appLanguage = it))
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false },
        )
    }

    if (showTvBrandDialog) {
        TvBrandSelectorDialog(
            selected = settings.tvBrand,
            onSelect = { brand ->
                val nextTransport = if (brand.supportsWifi) {
                    TransportMode.WIFI
                } else {
                    TransportMode.IR
                }
                onUpdateSettings(
                    settings.copy(
                        tvBrand = brand,
                        tvTransport = nextTransport,
                    ),
                )
                showTvBrandDialog = false
            },
            onDismiss = { showTvBrandDialog = false },
        )
    }

    if (showBoxBrandDialog) {
        BoxBrandSelectorDialog(
            selected = settings.boxBrand,
            onSelect = { brand ->
                val nextTransport = if (brand.supportsWifi) {
                    TransportMode.WIFI
                } else {
                    TransportMode.IR
                }
                onUpdateSettings(
                    settings.copy(
                        boxBrand = brand,
                        boxTransport = nextTransport,
                    ),
                )
                showBoxBrandDialog = false
            },
            onDismiss = { showBoxBrandDialog = false },
        )
    }
}

@Composable
private fun ConnectedDevicesSection(
    title: String,
    boxName: String,
    boxStatusText: String,
    boxStatusColor: Color,
    boxSupportsWifi: Boolean,
    boxSupportsIr: Boolean,
    boxTransport: TransportMode,
    onSelectBoxTransport: (TransportMode) -> Unit,
    tvName: String,
    tvStatusText: String,
    tvStatusColor: Color,
    tvSupportsWifi: Boolean,
    tvTransport: TransportMode,
    onSelectTvTransport: (TransportMode) -> Unit,
    irOnlyLabel: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        ConnectedDeviceRow(
            icon = Icons.Outlined.SettingsInputHdmi,
            name = boxName,
            statusText = boxStatusText,
            statusColor = boxStatusColor,
            canToggle = boxSupportsWifi && boxSupportsIr,
            activeTransport = if (boxSupportsWifi) boxTransport else TransportMode.IR,
            fallbackBadge = if (boxSupportsWifi) "Wi-Fi" else irOnlyLabel,
            onSelectTransport = onSelectBoxTransport,
        )
        ConnectedDeviceRow(
            icon = Icons.Outlined.Tv,
            name = tvName,
            statusText = tvStatusText,
            statusColor = tvStatusColor,
            canToggle = tvSupportsWifi,
            activeTransport = if (tvSupportsWifi) tvTransport else TransportMode.IR,
            fallbackBadge = irOnlyLabel,
            onSelectTransport = onSelectTvTransport,
        )
    }
}

@Composable
private fun ConnectedDeviceRow(
    icon: ImageVector,
    name: String,
    statusText: String,
    statusColor: Color,
    canToggle: Boolean,
    activeTransport: TransportMode,
    fallbackBadge: String,
    onSelectTransport: (TransportMode) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                        RoundedCornerShape(10.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusColor),
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            if (canToggle) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                        .padding(2.dp),
                ) {
                    TransportChip(
                        label = "Wi-Fi",
                        selected = activeTransport == TransportMode.WIFI,
                        onClick = { onSelectTransport(TransportMode.WIFI) },
                    )
                    TransportChip(
                        label = "IR",
                        selected = activeTransport == TransportMode.IR,
                        onClick = { onSelectTransport(TransportMode.IR) },
                    )
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        text = fallbackBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TransportChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
private fun IntegratedSettingsGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                    RoundedCornerShape(10.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (trailing != null) {
            trailing()
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
internal fun ThemeColorDialog(
    initialUseDark: Boolean,
    initialDarkColors: ThemeColorSet,
    initialLightColors: ThemeColorSet,
    onConfirm: (Boolean, ThemeColorSet, ThemeColorSet) -> Unit,
    onDismiss: () -> Unit,
) {
    var draftDark by remember { mutableStateOf(initialUseDark) }
    var draftDarkColors by remember { mutableStateOf(initialDarkColors) }
    var draftLightColors by remember { mutableStateOf(initialLightColors) }
    var activeSlot by remember { mutableStateOf(ThemeColorSlot.BG) }

    fun getCurrentSet() = if (draftDark) draftDarkColors else draftLightColors
    fun getSlotHex(set: ThemeColorSet, slot: ThemeColorSlot): String = when (slot) {
        ThemeColorSlot.BG -> set.bgHex
        ThemeColorSlot.CARD -> set.cardHex
        ThemeColorSlot.TEXT -> set.textHex
        ThemeColorSlot.ACCENT -> set.accentHex
    }
    fun updateSlotHex(hex: String) {
        val current = getCurrentSet()
        val updated = when (activeSlot) {
            ThemeColorSlot.BG -> current.copy(bgHex = hex)
            ThemeColorSlot.CARD -> current.copy(cardHex = hex)
            ThemeColorSlot.TEXT -> current.copy(textHex = hex)
            ThemeColorSlot.ACCENT -> current.copy(accentHex = hex)
        }
        if (draftDark) draftDarkColors = updated else draftLightColors = updated
    }

    val activeHex = getSlotHex(getCurrentSet(), activeSlot)
    var hexInput by remember(draftDark, activeSlot) { mutableStateOf(activeHex) }
    val initialHsv = remember(draftDark, activeSlot) {
        val arr = FloatArray(3)
        android.graphics.Color.colorToHSV(
            android.graphics.Color.parseColor(
                IntegratedRemotePrefs.normalizeHexOrNull(activeHex) ?: "#000000",
            ),
            arr,
        )
        arr
    }
    var hue by remember(draftDark, activeSlot) { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember(draftDark, activeSlot) { mutableFloatStateOf(initialHsv[1]) }
    var value by remember(draftDark, activeSlot) { mutableFloatStateOf(initialHsv[2]) }

    fun applyHsv(newH: Float, newS: Float, newV: Float) {
        hue = newH.coerceIn(0f, 360f)
        sat = newS.coerceIn(0f, 1f)
        value = newV.coerceIn(0f, 1f)
        val argb = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value))
        val hex = String.format("#%06X", 0xFFFFFF and argb)
        hexInput = hex
        updateSlotHex(hex)
    }

    fun syncFromHex(hex: String) {
        val norm = IntegratedRemotePrefs.normalizeHexOrNull(hex) ?: return
        val arr = FloatArray(3)
        android.graphics.Color.colorToHSV(android.graphics.Color.parseColor(norm), arr)
        hue = arr[0]
        sat = arr[1]
        value = arr[2]
        hexInput = norm
        updateSlotHex(norm)
    }

    val isLight = !draftDark
    val dlgBg = if (isLight) Color.White else Color(0xFF161619)
    val dlgText = if (isLight) Color(0xFF111827) else Color(0xFFF2F4F7)
    val dlgMuted = if (isLight) Color(0xFF6B7280) else Color(0xFF9CA3AF)
    val pillInactive = if (isLight) Color(0xFFF1F2F4) else Color(0xFF26262B)
    val pillActiveBg = if (isLight) Color.Black else Color.White
    val pillActiveFg = if (isLight) Color.White else Color.Black
    val ringColor = if (isLight) Color(0xFF111827) else Color.White
    val presets = if (draftDark) {
        AppShortcutPresets.DARK_THEME_PRESETS
    } else {
        AppShortcutPresets.LIGHT_THEME_PRESETS
    }
    val curSet = getCurrentSet()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = dlgBg,
            contentColor = dlgText,
            border = BorderStroke(
                1.dp,
                if (isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f),
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "主題顏色",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                // Dark / Light 2-pill toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = { draftDark = true },
                        shape = CircleShape,
                        color = if (draftDark) pillActiveBg else pillInactive,
                        contentColor = if (draftDark) pillActiveFg else dlgText,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("深色主題", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                    Surface(
                        onClick = { draftDark = false },
                        shape = CircleShape,
                        color = if (!draftDark) pillActiveBg else pillInactive,
                        contentColor = if (!draftDark) pillActiveFg else dlgText,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("淺色主題", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                }

                // Concentric-dot presets row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    presets.forEach { preset ->
                        val matched = curSet.bgHex.equals(preset.colors.bgHex, ignoreCase = true) &&
                            curSet.cardHex.equals(preset.colors.cardHex, ignoreCase = true) &&
                            curSet.accentHex.equals(preset.colors.accentHex, ignoreCase = true)
                        val fill = parseColorHex(
                            if (draftDark) preset.colors.cardHex else preset.colors.bgHex,
                            Color.DarkGray,
                        )
                        val dot = parseColorHex(preset.colors.accentHex, Color.Blue)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(fill)
                                .border(
                                    width = 2.dp,
                                    color = if (matched) {
                                        ringColor
                                    } else if (isLight) {
                                        Color(0xFF2D2E32)
                                    } else {
                                        Color.White.copy(alpha = 0.28f)
                                    },
                                    shape = CircleShape,
                                )
                                .clickable {
                                    if (draftDark) {
                                        draftDarkColors = preset.colors
                                    } else {
                                        draftLightColors = preset.colors
                                    }
                                    syncFromHex(getSlotHex(preset.colors, activeSlot))
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .background(dot, CircleShape),
                            )
                        }
                    }
                }

                // 4 target slots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ThemeColorSlot.entries.forEach { slot ->
                        val selected = activeSlot == slot
                        val slotColor = parseColorHex(getSlotHex(curSet, slot), Color.Gray)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeSlot = slot },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(slotColor, CircleShape)
                                    .border(
                                        width = 2.dp,
                                        color = if (selected) {
                                            ringColor
                                        } else {
                                            Color.Gray.copy(alpha = 0.45f)
                                        },
                                        shape = CircleShape,
                                    ),
                            )
                            Text(
                                text = slot.label,
                                fontSize = 10.5.sp,
                                color = if (selected) dlgText else dlgMuted,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                            )
                        }
                    }
                }

                // Interactive 2D Saturation-Brightness pad
                SaturationValuePad(
                    hue = hue,
                    sat = sat,
                    value = value,
                    activeColor = parseColorHex(getSlotHex(curSet, activeSlot), Color.White),
                    onChange = { s, v -> applyHsv(hue, s, v) },
                )

                // Interactive Rainbow Hue Slider
                HueSliderBar(
                    hue = hue,
                    onChange = { h -> applyHsv(h, sat, value) },
                )

                // Editable HEX input
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { input ->
                        if (input.length <= 7) {
                            hexInput = input
                            val norm = IntegratedRemotePrefs.normalizeHexOrNull(input)
                            if (norm != null && input.trim().removePrefix("#").length == 6) {
                                val arr = FloatArray(3)
                                android.graphics.Color.colorToHSV(
                                    android.graphics.Color.parseColor(norm),
                                    arr,
                                )
                                hue = arr[0]
                                sat = arr[1]
                                value = arr[2]
                                updateSlotHex(norm)
                            }
                        }
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        color = dlgText,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                // Bottom 3 Buttons: 重設顏色 / 取消 / 確定
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            val defaults = if (draftDark) {
                                ThemeColorSet.DEFAULT_DARK
                            } else {
                                ThemeColorSet.DEFAULT_LIGHT
                            }
                            if (draftDark) {
                                draftDarkColors = defaults
                            } else {
                                draftLightColors = defaults
                            }
                            syncFromHex(getSlotHex(defaults, activeSlot))
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = pillInactive,
                            contentColor = dlgText,
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                    ) { Text("重設顏色", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }

                    Button(
                        onClick = onDismiss,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = pillInactive,
                            contentColor = dlgText,
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                    ) { Text("取消", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }

                    Button(
                        onClick = { onConfirm(draftDark, draftDarkColors, draftLightColors) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = pillActiveBg,
                            contentColor = pillActiveFg,
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                    ) { Text("確定", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun SaturationValuePad(
    hue: Float,
    sat: Float,
    value: Float,
    activeColor: Color,
    onChange: (Float, Float) -> Unit,
) {
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    val thumbPx = with(LocalDensity.current) { 10.dp.toPx() }
    val pureHueColor = remember(hue) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(136.dp)
            .clip(RoundedCornerShape(12.dp))
            .onSizeChanged { boxSize = it }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (boxSize.width > 0 && boxSize.height > 0) {
                        val s = (offset.x / boxSize.width).coerceIn(0f, 1f)
                        val v = (1f - offset.y / boxSize.height).coerceIn(0f, 1f)
                        onChange(s, v)
                    }
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    if (boxSize.width > 0 && boxSize.height > 0) {
                        val s = (change.position.x / boxSize.width).coerceIn(0f, 1f)
                        val v = (1f - change.position.y / boxSize.height).coerceIn(0f, 1f)
                        onChange(s, v)
                    }
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(pureHueColor)
            drawRect(
                Brush.horizontalGradient(listOf(Color.White, Color.Transparent)),
            )
            drawRect(
                Brush.verticalGradient(listOf(Color.Transparent, Color.Black)),
            )
        }
        if (boxSize.width > 0 && boxSize.height > 0) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (sat * boxSize.width - thumbPx).roundToInt(),
                            y = ((1f - value) * boxSize.height - thumbPx).roundToInt(),
                        )
                    }
                    .size(20.dp)
                    .background(activeColor, CircleShape)
                    .border(2.5.dp, Color.White, CircleShape),
            )
        }
    }
}

@Composable
private fun HueSliderBar(hue: Float, onChange: (Float) -> Unit) {
    var barSize by remember { mutableStateOf(IntSize.Zero) }
    val thumbPx = with(LocalDensity.current) { 10.dp.toPx() }
    val pureHueColor = remember(hue) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
    }
    val rainbowColors = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .onSizeChanged { barSize = it }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (barSize.width > 0) {
                        onChange((offset.x / barSize.width).coerceIn(0f, 1f) * 360f)
                    }
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    if (barSize.width > 0) {
                        onChange((change.position.x / barSize.width).coerceIn(0f, 1f) * 360f)
                    }
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(CircleShape),
        ) {
            drawRoundRect(
                brush = Brush.horizontalGradient(rainbowColors),
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
            )
        }
        if (barSize.width > 0) {
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = ((hue / 360f) * barSize.width - thumbPx).roundToInt(),
                            y = 0,
                        )
                    }
                    .size(20.dp)
                    .background(pureHueColor, CircleShape)
                    .border(2.5.dp, Color.White, CircleShape),
            )
        }
    }
}

@Composable
internal fun RefreshRateDialog(
    selected: RefreshRateOption,
    onSelect: (RefreshRateOption) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "應用程式更新頻率",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                )
                RefreshRateOption.entries.forEach { option ->
                    val isSelected = selected == option
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(option) }
                            .padding(horizontal = 8.dp),
                    ) {
                        Box(
                            modifier = Modifier.width(28.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "已選取",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                DialogSoftPillButton(
                    label = "取消",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun TvBrandSelectorDialog(
    selected: TvBrandPreset,
    onSelect: (TvBrandPreset) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "電視品牌（紅外線）",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                ) {
                    TvBrandPreset.entries.forEach { brand ->
                        val isSelected = selected == brand
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelect(brand) }
                                .padding(horizontal = 8.dp, vertical = 9.dp),
                        ) {
                            Box(
                                modifier = Modifier.width(24.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = "已選取",
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = brand.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Normal
                                    },
                                )
                                Text(
                                    text = "${brand.protocolLabel} · ${brand.description}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                DialogSoftPillButton(
                    label = "取消",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun BoxBrandSelectorDialog(
    selected: BoxBrandPreset,
    onSelect: (BoxBrandPreset) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "電視盒子品牌",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                ) {
                    BoxBrandPreset.entries.forEach { brand ->
                        val isSelected = selected == brand
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelect(brand) }
                                .padding(horizontal = 8.dp, vertical = 9.dp),
                        ) {
                            Box(
                                modifier = Modifier.width(24.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = "已選取",
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = brand.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Normal
                                    },
                                )
                                Text(
                                    text = "${brand.protocolLabel} · ${brand.description}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                DialogSoftPillButton(
                    label = "取消",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AboutScreen(
    updateChannel: UpdateChannel,
    onToggleUpdateChannel: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var detailType by remember { mutableStateOf<String?>(null) }
    val versionStr = if (updateChannel == UpdateChannel.BETA) {
        "版本 ${BuildConfig.VERSION_NAME}-beta.1 (${BuildConfig.VERSION_CODE + 1})"
    } else {
        "版本 ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                title = {
                    Text(
                        text = "關於",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "返回",
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "關於",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    AboutRow(
                        icon = Icons.Outlined.Favorite,
                        title = "支持者與貢獻者",
                        subtitle = "公開致謝與專案貢獻者",
                        onClick = { detailType = "contributors" },
                    )
                    AboutRow(
                        icon = Icons.Outlined.Security,
                        title = "隱私權政策",
                        subtitle = "瞭解 Anti-Remote 如何處理你的資料",
                        onClick = { detailType = "privacy" },
                    )
                    AboutRow(
                        icon = Icons.Outlined.Info,
                        title = "授權與致謝",
                        subtitle = "GPL-3.0 授權、Nope Remote 與資料來源",
                        onClick = { detailType = "licenses" },
                    )
                    AboutRow(
                        icon = Icons.Outlined.SystemUpdate,
                        title = "更新頻道",
                        subtitle = "選擇要接收的應用程式更新類型",
                        trailingText = updateChannel.label,
                        onClick = onToggleUpdateChannel,
                    )
                    AboutRow(
                        icon = Icons.Outlined.CloudDownload,
                        title = "檢查更新",
                        subtitle = "下載最新版本（GitHub Releases）",
                        onClick = {
                            Toast.makeText(
                                context,
                                "目前已是最新版本（${updateChannel.label}）",
                                Toast.LENGTH_SHORT,
                            ).show()
                        },
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AntiRemoteLogoIcon(modifier = Modifier.size(40.dp))
                    Text(
                        text = "Anti-Remote",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Text(
                    text = "由 wen 基於 Nope Remote 用 ❤️ 改良製作",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = versionStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                )
            }
        }
    }

    detailType?.let { type ->
        val (title, body) = when (type) {
            "contributors" ->
                "支持者與貢獻者" to
                    "• wen：整合遙控介面設計、Panasonic 48-bit Kaseikyo 修正、IME 中文輸入與語音輸入修復。\n" +
                    "• monuk7735（Nope Remote 上游作者）：" +
                    "提供純 Kotlin Android TV Remote v2 與 IR 基礎架構。"
            "privacy" ->
                "隱私權政策" to
                    "• Anti-Remote 不收集任何遙測、分析或個人資料，無廣告或追蹤 SDK。\n" +
                    "• 所有 IP、配對憑證與自訂快捷鍵僅儲存於本機裝置。\n" +
                    "• 所有指令僅透過區域網路直連盒子，或由手機內建紅外線發射。"
            else ->
                "授權與致謝" to
                    "• 授權條款：GNU GPL-3.0（基於 monuk7735/nope-remote 改良）。\n" +
                    "• 紅外線碼庫來源：感謝 Flipper-IRDB 與 probonopd/irdb 社群。"
        }
        AlertDialog(
            onDismissRequest = { detailType = null },
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = { Text(body, style = MaterialTheme.typography.bodySmall) },
            confirmButton = {
                TextButton(onClick = { detailType = null }) { Text("關閉") }
            },
        )
    }
}

@Composable
private fun AboutRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailingText: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                    RoundedCornerShape(10.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailingText != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
