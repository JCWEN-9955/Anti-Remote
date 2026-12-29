package com.monuk7735.nope.remote.composables

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.outlined.Input
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SettingsInputHdmi
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.monuk7735.nope.remote.AddRemoteActivity
import com.monuk7735.nope.remote.androidtv.pairing.AndroidTvPairingManager
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient
import com.monuk7735.nope.remote.androidtv.ssl.AndroidTvSslManager
import com.monuk7735.nope.remote.infrared.PanasonicIrCode
import com.monuk7735.nope.remote.infrared.PanasonicIrCodes
import com.monuk7735.nope.remote.integrated.AppAccountRecord
import com.monuk7735.nope.remote.integrated.AppShortcut
import com.monuk7735.nope.remote.integrated.AppShortcutPresets
import com.monuk7735.nope.remote.integrated.HdmiSwitchMode
import com.monuk7735.nope.remote.integrated.IntegratedRemotePrefs
import com.monuk7735.nope.remote.integrated.IntegratedRemoteSettings
import com.monuk7735.nope.remote.integrated.NuvioRemoteActions
import com.monuk7735.nope.remote.integrated.NuvioSearchMacro
import com.monuk7735.nope.remote.integrated.NuvioSearchStatus
import com.monuk7735.nope.remote.integrated.RemoteI18n
import com.monuk7735.nope.remote.integrated.ResolvedLang
import com.monuk7735.nope.remote.integrated.TransportMode
import com.monuk7735.nope.remote.integrated.TvShortcut
import com.monuk7735.nope.remote.integrated.UpdateChannel
import com.monuk7735.nope.remote.integrated.resolveAppLanguage
import com.monuk7735.nope.remote.utils.VibrationHelper
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class ControlMode {
    BOX,
    TV,
}

private enum class AppAccountSource {
    BOX,
    TV_WIFI,
    TV_IR,
}

private data class ActiveAccountTarget(
    val shortcut: AppShortcut,
    val source: AppAccountSource,
    val tvIrCodeId: String? = null,
)

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalComposeUiApi::class,
)
@Composable
fun IntegratedRemoteScreen(
    onBack: () -> Unit = {},
    initialSettings: IntegratedRemoteSettings? = null,
    onSettingsChanged: (IntegratedRemoteSettings) -> Unit = {},
    onRegisterVolumeHandler: (((KeyEvent) -> Boolean)?) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val vibrator = remember(context) { VibrationHelper.getVibrator(context) }

    var settings by remember {
        mutableStateOf(initialSettings ?: IntegratedRemotePrefs.load(context))
    }
    val hasIrEmitter = remember(context) { PanasonicIrCodes.hasIrEmitter(context) }

    var client by remember { mutableStateOf<AndroidTvClient?>(null) }
    var tvClient by remember { mutableStateOf<AndroidTvClient?>(null) }
    var pairingManager by remember { mutableStateOf<AndroidTvPairingManager?>(null) }

    LaunchedEffect(Unit) {
        val (c, tc, p) = withContext(Dispatchers.IO) {
            val ssl = AndroidTvSslManager.getInstance(context)
            Triple(AndroidTvClient(ssl), AndroidTvClient(ssl), AndroidTvPairingManager(ssl))
        }
        client = c
        tvClient = tc
        pairingManager = p
    }

    val currentClient = client
    val currentTvClient = tvClient
    val currentPairingManager = pairingManager

    if (currentClient == null || currentTvClient == null || currentPairingManager == null) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AntiRemoteLogoIcon(modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Anti-Remote", fontWeight = FontWeight.Bold)
                        }
                    },
                )
            },
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "載入遙控器中...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        return
    }

    val connectionState by currentClient.connectionState.collectAsState()
    val tvConnectionState by currentTvClient.connectionState.collectAsState()
    val boxImeLabel by currentClient.activeImeLabel.collectAsState()
    val tvImeLabel by currentTvClient.activeImeLabel.collectAsState()
    val boxCurrentApp by currentClient.currentApp.collectAsState()
    val tvCurrentApp by currentTvClient.currentApp.collectAsState()

    val resolvedLang = remember(settings.appLanguage) { resolveAppLanguage(settings.appLanguage) }
    val strings = remember(resolvedLang) { RemoteI18n.strings(resolvedLang) }

    val effectiveBoxWifi = settings.boxBrand.supportsWifi &&
        settings.boxTransport == TransportMode.WIFI
    val isTvSmartUi = settings.tvBrand.isAndroidTv &&
        settings.tvBrand.supportsWifi &&
        settings.tvTransport == TransportMode.WIFI

    var speechResultTargetIsDialog by remember { mutableStateOf(false) }
    var controlMode by remember { mutableStateOf(ControlMode.BOX) }
    var shortcutEditMode by remember { mutableStateOf(false) }
    var tvMuted by remember { mutableStateOf(false) }
    var badgePulseText by remember { mutableStateOf<String?>(null) }
    var badgePulseJob by remember { mutableStateOf<Job?>(null) }
    var nuvioSearchJob by remember { mutableStateOf<Job?>(null) }
    var pendingVoiceText by remember { mutableStateOf<String?>(null) }
    var lastIrStatus by remember { mutableStateOf("尚未發射測試碼") }

    DisposableEffect(Unit) {
        onDispose { nuvioSearchJob?.cancel() }
    }

    val activeSmartUi = controlMode == ControlMode.BOX || isTvSmartUi
    val activeSmartClient = if (controlMode == ControlMode.TV && isTvSmartUi) {
        currentTvClient
    } else {
        currentClient
    }
    val activeImeLabel = if (controlMode == ControlMode.TV && isTvSmartUi) {
        tvImeLabel
    } else {
        boxImeLabel
    }
    val currentApp = if (controlMode == ControlMode.TV && isTvSmartUi) {
        tvCurrentApp
    } else {
        boxCurrentApp
    }

    // Modal & overlay states
    var pairingStatus by remember { mutableStateOf(PairingStatus.IDLE) }
    var pairingTargetIsTv by remember { mutableStateOf(false) }
    var showPairingDialog by remember { mutableStateOf(false) }
    var isPairingLoading by remember { mutableStateOf(false) }
    var pairingPin by remember { mutableStateOf("") }
    var pairingError by remember { mutableStateOf<String?>(null) }
    var activePairingSession by remember {
        mutableStateOf<AndroidTvPairingManager.ActivePairingSession?>(null)
    }

    var showMoreSheet by remember { mutableStateOf(false) }
    var showTextDialog by remember { mutableStateOf(false) }
    var textToSend by remember { mutableStateOf("") }
    var showSettingsScreen by remember { mutableStateOf(false) }
    var showAboutScreen by remember { mutableStateOf(false) }
    var showAdvancedSettingsDialog by remember { mutableStateOf(false) }
    var showAddBoxShortcutDialog by remember { mutableStateOf(false) }
    var showAddTvSmartShortcutDialog by remember { mutableStateOf(false) }
    var showAddTvShortcutDialog by remember { mutableStateOf(false) }
    var showTvInputDialog by remember { mutableStateOf(false) }
    var showPowerDialog by remember { mutableStateOf(false) }
    var showLiveTvConfigDialog by remember { mutableStateOf(false) }
    var activeAccountTarget by remember { mutableStateOf<ActiveAccountTarget?>(null) }
    var showConnectionErrorDialog by remember { mutableStateOf(false) }
    var autoPairSuppressedForHost by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = showAboutScreen || showSettingsScreen || shortcutEditMode) {
        when {
            showAboutScreen -> showAboutScreen = false
            showSettingsScreen -> showSettingsScreen = false
            shortcutEditMode -> shortcutEditMode = false
        }
    }

    fun haptic(durationMs: Long = 35L) {
        VibrationHelper.vibrate(context, vibrator, durationMs)
    }

    fun triggerBadgePulse(linkingLabel: String) {
        badgePulseJob?.cancel()
        badgePulseJob = scope.launch {
            badgePulseText = linkingLabel
            delay(560L)
            badgePulseText = strings.switchedOk
            delay(480L)
            badgePulseText = null
        }
    }

    fun updateSettings(newSettings: IntegratedRemoteSettings) {
        val boxHostChanged = newSettings.boxHost != settings.boxHost
        val boxWifiNow = newSettings.boxBrand.supportsWifi &&
            newSettings.boxTransport == TransportMode.WIFI
        val boxWifiWas = settings.boxBrand.supportsWifi &&
            settings.boxTransport == TransportMode.WIFI
        val tvHostChanged = newSettings.tvHost != settings.tvHost
        val tvWifiNow = newSettings.tvBrand.supportsWifi &&
            newSettings.tvTransport == TransportMode.WIFI &&
            newSettings.tvHost.isNotBlank()
        val tvWifiWas = settings.tvBrand.supportsWifi &&
            settings.tvTransport == TransportMode.WIFI &&
            settings.tvHost.isNotBlank()

        settings = newSettings
        IntegratedRemotePrefs.save(context, newSettings)
        onSettingsChanged(newSettings)

        if (!boxWifiNow || newSettings.boxHost.isBlank()) {
            currentClient.disconnect()
        } else if (boxHostChanged || !boxWifiWas) {
            pairingStatus = PairingStatus.IDLE
            autoPairSuppressedForHost = null
            currentClient.connect(newSettings.boxHost)
        }

        if (!tvWifiNow) {
            currentTvClient.disconnect()
        } else if (tvHostChanged || !tvWifiWas) {
            currentTvClient.connect(newSettings.tvHost)
        }
    }

    fun sendIr(code: PanasonicIrCode, updateLabel: Boolean = true): Boolean {
        val ok = PanasonicIrCodes.transmitSafe(context, code)
        if (updateLabel) {
            val spec = "${settings.tvBrand.irPrefix} " +
                "${code.device},${code.subdevice},${code.function}"
            lastIrStatus = if (ok) {
                "已送出：${code.label}（$spec）"
            } else {
                "發射失敗：${code.label}（裝置無紅外線或系統異常）"
            }
        }
        return ok
    }

    fun sendBoxKey(keyCode: Remotemessage.RemoteKeyCode) {
        haptic(35L)
        if (!effectiveBoxWifi) {
            Toast.makeText(
                context,
                "${settings.boxBrand.shortName} 目前為紅外線模式，請改用 Wi-Fi 或至「紅外線備援」匯入碼庫",
                Toast.LENGTH_SHORT,
            ).show()
            return
        }
        if (!currentClient.isConnected()) {
            Toast.makeText(context, "盒子尚未連線，請檢查 IP 或先配對", Toast.LENGTH_SHORT).show()
            return
        }
        currentClient.sendKey(keyCode)
    }

    fun sendTvSmartKey(keyCode: Remotemessage.RemoteKeyCode, irFallback: PanasonicIrCode? = null) {
        haptic(35L)
        if (settings.tvHost.isNotBlank() && currentTvClient.isConnected()) {
            currentTvClient.sendKey(keyCode)
            return
        }
        if (irFallback != null && hasIrEmitter) {
            sendIr(irFallback)
            return
        }
        Toast.makeText(
            context,
            if (settings.tvHost.isBlank()) {
                strings.tvWifiNoHostStrip
            } else {
                "智慧電視尚未連線，請檢查 IP 或切回 IR"
            },
            Toast.LENGTH_SHORT,
        ).show()
    }

    fun toggleTvMute() {
        haptic(35L)
        tvMuted = !tvMuted
        if (isTvSmartUi && currentTvClient.isConnected()) {
            currentTvClient.sendKey(Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_MUTE)
        } else {
            sendIr(PanasonicIrCodes.MUTE)
        }
        Toast.makeText(
            context,
            if (tvMuted) strings.mutedToast else strings.unmutedToast,
            Toast.LENGTH_SHORT,
        ).show()
    }

    fun adjustTvVolume(up: Boolean) {
        haptic(30L)
        tvMuted = false
        if (isTvSmartUi && currentTvClient.isConnected() && !settings.volumeKeysControlTvIr) {
            currentTvClient.sendKey(
                if (up) {
                    Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_UP
                } else {
                    Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_DOWN
                },
            )
        } else {
            sendIr(
                if (up) PanasonicIrCodes.VOL_UP else PanasonicIrCodes.VOL_DOWN,
                updateLabel = false,
            )
        }
    }

    fun sendBoxPower() {
        sendBoxKey(Remotemessage.RemoteKeyCode.KEYCODE_POWER)
    }

    fun sendTvPower() {
        haptic(40L)
        if (isTvSmartUi && currentTvClient.isConnected()) {
            currentTvClient.sendKey(Remotemessage.RemoteKeyCode.KEYCODE_POWER)
        } else {
            sendIr(PanasonicIrCodes.POWER_TOGGLE)
        }
    }

    fun toggleActiveTransport() {
        haptic(35L)
        if (controlMode == ControlMode.BOX) {
            if (!settings.boxBrand.supportsWifi || !settings.boxBrand.supportsIr) return
            val next = if (settings.boxTransport == TransportMode.WIFI) {
                TransportMode.IR
            } else {
                TransportMode.WIFI
            }
            updateSettings(settings.copy(boxTransport = next))
            triggerBadgePulse(
                if (next == TransportMode.WIFI) strings.boxConnecting else strings.boxIrWaking,
            )
            Toast.makeText(
                context,
                if (next == TransportMode.WIFI) strings.boxWifiBadge else strings.boxIrBadge,
                Toast.LENGTH_SHORT,
            ).show()
        } else {
            if (!settings.tvBrand.supportsWifi) return
            val next = if (settings.tvTransport == TransportMode.WIFI) {
                TransportMode.IR
            } else {
                TransportMode.WIFI
            }
            shortcutEditMode = false
            updateSettings(settings.copy(tvTransport = next))
            triggerBadgePulse(
                if (next == TransportMode.WIFI) {
                    strings.tvWifiConnecting
                } else {
                    strings.tvIrSwitching
                },
            )
            Toast.makeText(
                context,
                if (next == TransportMode.WIFI) strings.tvWifiBadge else strings.tvIrBadge,
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    fun executeHdmi1Macro(wakeBox: Boolean = false) {
        scope.launch {
            if (settings.hdmiSwitchMode == HdmiSwitchMode.DISCRETE_HDMI1) {
                sendIr(PanasonicIrCodes.HDMI1)
            } else {
                val okAv = sendIr(PanasonicIrCodes.INPUT_AV)
                if (okAv) {
                    delay(settings.macroStepDelayMs)
                    repeat(settings.macroAvDownSteps) {
                        sendIr(PanasonicIrCodes.DOWN, updateLabel = false)
                        delay(settings.macroStepDelayMs)
                    }
                    sendIr(PanasonicIrCodes.OK, updateLabel = false)
                    lastIrStatus =
                        "已執行循環巨集：AV → 下×${settings.macroAvDownSteps} → OK" +
                        "（延遲 ${settings.macroStepDelayMs}ms）"
                }
            }
            if (wakeBox && effectiveBoxWifi && currentClient.isConnected()) {
                currentClient.sendWakeup()
            }
        }
    }

    fun switchMode(target: ControlMode, sendIrSwitch: Boolean) {
        haptic(40L)
        shortcutEditMode = false
        controlMode = target
        val pulseText = when {
            target == ControlMode.BOX && effectiveBoxWifi -> strings.boxConnecting
            target == ControlMode.BOX -> strings.boxIrWaking
            isTvSmartUi -> strings.tvWifiConnecting
            else -> strings.tvIrSwitching
        }
        triggerBadgePulse(pulseText)
        if (!sendIrSwitch) {
            val label = if (target == ControlMode.BOX) strings.boxTab else strings.tvTab
            Toast.makeText(context, "已切換為${label}操作模式（未發射紅外線）", Toast.LENGTH_SHORT).show()
            return
        }
        if (target == ControlMode.BOX) {
            executeHdmi1Macro(wakeBox = true)
        } else {
            sendIr(settings.tvReturnAction.toIrCode())
        }
    }

    fun executeShortcutMacro(shortcut: AppShortcut) {
        controlMode = ControlMode.BOX
        val displayLabel = RemoteI18n.localizedBoxPillLabel(
            shortcut.iconKey,
            shortcut.label,
            resolvedLang,
        )
        scope.launch {
            if (shortcut.appLink == "ir://INPUT_TV_DIGITAL") {
                sendIr(PanasonicIrCodes.INPUT_TV_DIGITAL)
                Toast.makeText(
                    context,
                    "已切換至電視數位／第四台訊號（長按可更改）",
                    Toast.LENGTH_SHORT,
                ).show()
                return@launch
            }
            executeHdmi1Macro(wakeBox = true)
            delay(settings.macroLaunchDelayMs)
            if (shortcut.appLink.startsWith("keycode://")) {
                if (!effectiveBoxWifi) {
                    Toast.makeText(
                        context,
                        "已切至 HDMI1（紅外線模式無法透過 Wi-Fi 傳送按鍵）",
                        Toast.LENGTH_SHORT,
                    ).show()
                    return@launch
                }
                if (currentClient.isConnected()) {
                    val key = when (shortcut.appLink) {
                        "keycode://KEYCODE_TV" -> Remotemessage.RemoteKeyCode.KEYCODE_TV
                        "keycode://KEYCODE_GUIDE" -> Remotemessage.RemoteKeyCode.KEYCODE_GUIDE
                        "keycode://KEYCODE_LAST_CHANNEL" ->
                            Remotemessage.RemoteKeyCode.KEYCODE_LAST_CHANNEL
                        "keycode://KEYCODE_TV_INPUT" ->
                            Remotemessage.RemoteKeyCode.KEYCODE_TV_INPUT
                        "keycode://KEYCODE_CHANNEL_UP" ->
                            Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_UP
                        "keycode://KEYCODE_HOME" -> Remotemessage.RemoteKeyCode.KEYCODE_HOME
                        else -> Remotemessage.RemoteKeyCode.KEYCODE_TV
                    }
                    currentClient.sendKey(key)
                    Toast.makeText(
                        context,
                        "已送出 $displayLabel（長按可測試／更改指令）",
                        Toast.LENGTH_SHORT,
                    ).show()
                } else {
                    Toast.makeText(
                        context,
                        "已切至 HDMI1，但盒子尚未連線（請檢查 IP 或配對）",
                        Toast.LENGTH_LONG,
                    ).show()
                }
                return@launch
            }
            if (!effectiveBoxWifi) {
                Toast.makeText(
                    context,
                    "已切至 HDMI1（紅外線模式不支援 AppLink）",
                    Toast.LENGTH_SHORT,
                ).show()
                return@launch
            }
            val sent = currentClient.sendAppLink(shortcut.appLink)
            if (sent) {
                Toast.makeText(
                    context,
                    "已切 HDMI1 並開啟 $displayLabel",
                    Toast.LENGTH_SHORT,
                ).show()
            } else {
                Toast.makeText(
                    context,
                    "已切至 HDMI1，但盒子尚未連線（請檢查 IP 或配對）",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    fun executeTvSmartShortcut(shortcut: AppShortcut) {
        haptic(35L)
        if (shortcut.appLink == "keycode://KEYCODE_TV") {
            sendTvSmartKey(
                Remotemessage.RemoteKeyCode.KEYCODE_TV,
                PanasonicIrCodes.INPUT_TV_DIGITAL,
            )
            return
        }
        if (settings.tvHost.isBlank()) {
            Toast.makeText(context, strings.tvWifiNoHostStrip, Toast.LENGTH_LONG).show()
            return
        }
        val sent = currentTvClient.sendAppLink(shortcut.appLink)
        if (sent) {
            Toast.makeText(
                context,
                "已於智慧電視開啟 ${shortcut.label}",
                Toast.LENGTH_SHORT,
            ).show()
        } else {
            Toast.makeText(
                context,
                "智慧電視尚未連線（請檢查 IP 或配對）",
                Toast.LENGTH_LONG,
            ).show()
        }
    }

    fun startPairing(forTv: Boolean = false) {
        val targetHost = if (forTv) settings.tvHost else settings.boxHost
        if (targetHost.isBlank()) {
            Toast.makeText(context, "請先設定裝置 IP", Toast.LENGTH_SHORT).show()
            return
        }
        pairingTargetIsTv = forTv
        if (forTv) {
            currentTvClient.disconnect()
        } else {
            currentClient.disconnect()
        }
        pairingStatus = PairingStatus.PAIRING
        isPairingLoading = true
        pairingError = null
        showPairingDialog = true
        pairingPin = ""
        scope.launch {
            try {
                val session = currentPairingManager.startPairing(targetHost)
                activePairingSession = session
                isPairingLoading = false
            } catch (e: Exception) {
                isPairingLoading = false
                pairingStatus = PairingStatus.FAILED
                val (_, desc) = AndroidTvClient.formatConnectionError(e, targetHost)
                showPairingDialog = false
                Toast.makeText(context, "無法開啟配對：$desc", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun submitPin(pin: String) {
        val session = activePairingSession ?: return
        isPairingLoading = true
        pairingError = null
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                try {
                    session.submitPin(pin)
                    null
                } catch (e: Exception) {
                    e.message ?: "配對碼錯誤"
                }
            }
            isPairingLoading = false
            if (result == null) {
                session.close()
                activePairingSession = null
                showPairingDialog = false
                pairingStatus = PairingStatus.IDLE
                autoPairSuppressedForHost = null
                Toast.makeText(context, "配對成功，正在連線...", Toast.LENGTH_SHORT).show()
                if (pairingTargetIsTv) {
                    if (settings.tvHost.isNotBlank()) {
                        currentTvClient.connect(settings.tvHost)
                    }
                } else {
                    if (settings.boxHost.isNotBlank()) {
                        currentClient.connect(settings.boxHost)
                    }
                }
            } else {
                pairingError = result
            }
        }
    }

    fun launchNuvioSearch(query: String) {
        if (!activeSmartClient.isConnected()) {
            Toast.makeText(context, "裝置尚未 Wi-Fi 連線", Toast.LENGTH_SHORT).show()
            return
        }
        val trimmed = query.trim()
        nuvioSearchJob?.cancel()

        val clientSnapshot = activeSmartClient
        val actions = object : NuvioRemoteActions {
            override fun isConnected(): Boolean = clientSnapshot.isConnected()
            override fun currentApp(): String? = clientSnapshot.currentApp.value
            override fun activeImeLabel(): String? = clientSnapshot.activeImeLabel.value
            override fun sendKey(
                keyCode: Remotemessage.RemoteKeyCode,
                direction: Remotemessage.RemoteDirection,
            ) {
                clientSnapshot.sendKey(keyCode, direction)
            }

            override fun sendAppLink(appLink: String): Boolean = clientSnapshot.sendAppLink(appLink)

            override fun sendTextAndEnter(
                text: String,
                delayMs: Long,
                useEnterKey: Boolean,
            ): Boolean = clientSnapshot.sendTextAndEnter(
                text = text,
                delayMs = delayMs,
                useEnterKey = useEnterKey,
            )
        }

        val isFastPath =
            NuvioSearchMacro.isNuvioApp(actions.currentApp()) &&
                !actions.activeImeLabel().isNullOrEmpty()
        if (!isFastPath) {
            showTextDialog = false
            if (trimmed.isNotEmpty()) {
                textToSend = ""
            }
            Toast.makeText(
                context,
                if (trimmed.isEmpty()) {
                    "正在回首頁並開啟 Nuvio 搜尋..."
                } else {
                    "正在回首頁並於 Nuvio 搜尋：$trimmed"
                },
                Toast.LENGTH_SHORT,
            ).show()
        }

        nuvioSearchJob = scope.launch {
            val result = NuvioSearchMacro.execute(
                actions = actions,
                query = trimmed,
                onAttempt = { attempt, maxAttempts ->
                    if (attempt > 1) {
                        Toast.makeText(
                            context,
                            "未偵測到 Nuvio 搜尋框，正在重試（$attempt/$maxAttempts）...",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                },
            )
            when (result.status) {
                NuvioSearchStatus.NOT_CONNECTED -> {
                    Toast.makeText(context, "裝置尚未 Wi-Fi 連線", Toast.LENGTH_SHORT).show()
                }
                NuvioSearchStatus.SUBMITTED_FAST_PATH,
                NuvioSearchStatus.SUBMITTED_AFTER_NAV,
                -> {
                    textToSend = ""
                    showTextDialog = false
                    Toast.makeText(context, "已於 Nuvio 搜尋：$trimmed", Toast.LENGTH_SHORT).show()
                }
                NuvioSearchStatus.FOCUSED_ALREADY -> {
                    Toast.makeText(
                        context,
                        "已在 Nuvio 搜尋輸入框，直接打字或語音即可搜尋",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
                NuvioSearchStatus.FOCUSED_AFTER_NAV -> {
                    Toast.makeText(
                        context,
                        "已開啟 Nuvio 搜尋輸入框，直接打字或語音即可搜尋",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
                NuvioSearchStatus.FOCUS_TIMEOUT -> {
                    if (trimmed.isNotEmpty()) {
                        textToSend = trimmed
                    }
                    Toast.makeText(
                        context,
                        "未偵測到 Nuvio 搜尋框焦點，已取消送出以免誤觸；請點開搜尋框後再試",
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
    }

    fun routeSpokenText(spoken: String) {
        val isYouTube = currentApp?.contains("youtube", ignoreCase = true) == true
        val isSpotify = currentApp?.contains("spotify", ignoreCase = true) == true
        val isNuvio = currentApp?.contains("nuvio", ignoreCase = true) == true
        when {
            isYouTube -> {
                val uri = AndroidTvClient.buildYouTubeSearchUri(spoken)
                activeSmartClient.sendAppLink(uri)
                Toast.makeText(context, "已於 YouTube 搜尋：$spoken", Toast.LENGTH_SHORT).show()
            }
            isSpotify -> {
                val uri = AndroidTvClient.buildSpotifySearchUri(spoken)
                activeSmartClient.sendAppLink(uri)
                Toast.makeText(context, "已於 Spotify 搜尋：$spoken", Toast.LENGTH_SHORT).show()
            }
            isNuvio -> {
                launchNuvioSearch(spoken)
            }
            !activeImeLabel.isNullOrEmpty() -> {
                activeSmartClient.sendTextAndEnter(
                    text = spoken,
                    delayMs = 260L,
                    useEnterKey = true,
                )
                Toast.makeText(context, "已送出語音文字：$spoken", Toast.LENGTH_SHORT).show()
            }
            else -> {
                textToSend = spoken
                showTextDialog = true
                Toast.makeText(
                    context,
                    "辨識完成「$spoken」，請點「搜 Nuvio / YouTube / Spotify」或送出",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val fillDialog = speechResultTargetIsDialog
        speechResultTargetIsDialog = false
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            if (spoken.isNotEmpty()) {
                if (fillDialog) {
                    textToSend = spoken
                    return@rememberLauncherForActivityResult
                }
                if (activeSmartClient.isConnected()) {
                    routeSpokenText(spoken)
                } else if (
                    controlMode == ControlMode.BOX &&
                    effectiveBoxWifi &&
                    settings.boxHost.isNotBlank()
                ) {
                    pendingVoiceText = spoken
                    currentClient.connect(settings.boxHost)
                    Toast.makeText(
                        context,
                        "辨識完成「$spoken」，正在自動重連並送出...",
                        Toast.LENGTH_LONG,
                    ).show()
                } else {
                    textToSend = spoken
                    showTextDialog = true
                    Toast.makeText(
                        context,
                        "裝置尚未連線，已保留文字「$spoken」",
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
    }

    fun launchLocalSpeechInput(fillDialog: Boolean = false) {
        speechResultTargetIsDialog = fillDialog
        val speechLocale = when (resolvedLang) {
            ResolvedLang.ZH_TW -> "zh-TW"
            ResolvedLang.ZH_CN -> "zh-CN"
            ResolvedLang.EN -> "en-US"
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechLocale)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, speechLocale)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "請說出要輸入的片名或關鍵字")
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            speechResultTargetIsDialog = false
            Toast.makeText(
                context,
                "找不到系統語音辨識服務，請改用「打字搜尋」或鍵盤麥克風",
                Toast.LENGTH_LONG,
            ).show()
            showTextDialog = true
        }
    }

    fun launchSmartVoiceInput() {
        val isTvWifi = controlMode == ControlMode.TV && isTvSmartUi
        if (isTvWifi && (settings.tvHost.isBlank() || !currentTvClient.isConnected())) {
            Toast.makeText(
                context,
                "智慧電視尚未 Wi-Fi 連線，請檢查 IP 或配對",
                Toast.LENGTH_SHORT,
            ).show()
            return
        }
        if (controlMode == ControlMode.BOX && !effectiveBoxWifi) {
            Toast.makeText(
                context,
                "${settings.boxBrand.shortName} 目前為紅外線模式，不支援語音輸入",
                Toast.LENGTH_SHORT,
            ).show()
            return
        }
        launchLocalSpeechInput(fillDialog = false)
    }

    DisposableEffect(currentClient, currentTvClient) {
        if (effectiveBoxWifi && settings.boxHost.isNotBlank()) {
            currentClient.connect(settings.boxHost)
        }
        if (isTvSmartUi && settings.tvHost.isNotBlank()) {
            currentTvClient.connect(settings.tvHost)
        }
        onDispose {
            currentClient.close()
            currentTvClient.close()
            activePairingSession?.close()
        }
    }

    DisposableEffect(settings.volumeKeysControlTvIr, hasIrEmitter, connectionState) {
        onRegisterVolumeHandler { event ->
            val useTvIr = settings.volumeKeysControlTvIr && hasIrEmitter
            val useBox = !settings.volumeKeysControlTvIr &&
                connectionState is AndroidTvClient.ConnectionState.Connected
            if (!useTvIr && !useBox) return@onRegisterVolumeHandler false
            if (event.action == KeyEvent.ACTION_DOWN) {
                if (useTvIr) {
                    when (event.keyCode) {
                        KeyEvent.KEYCODE_VOLUME_UP -> {
                            tvMuted = false
                            sendIr(PanasonicIrCodes.VOL_UP, updateLabel = false)
                        }
                        KeyEvent.KEYCODE_VOLUME_DOWN -> {
                            tvMuted = false
                            sendIr(PanasonicIrCodes.VOL_DOWN, updateLabel = false)
                        }
                    }
                } else {
                    when (event.keyCode) {
                        KeyEvent.KEYCODE_VOLUME_UP ->
                            sendBoxKey(Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_UP)
                        KeyEvent.KEYCODE_VOLUME_DOWN ->
                            sendBoxKey(Remotemessage.RemoteKeyCode.KEYCODE_VOLUME_DOWN)
                    }
                }
            }
            true
        }
        onDispose { onRegisterVolumeHandler(null) }
    }

    LaunchedEffect(connectionState, pendingVoiceText) {
        when (connectionState) {
            is AndroidTvClient.ConnectionState.Connected -> {
                pairingStatus = PairingStatus.IDLE
                showPairingDialog = false
                autoPairSuppressedForHost = null
                val pending = pendingVoiceText
                if (!pending.isNullOrEmpty()) {
                    delay(200L)
                    pendingVoiceText = null
                    routeSpokenText(pending)
                }
            }
            is AndroidTvClient.ConnectionState.NeedsPairing -> {
                if (effectiveBoxWifi &&
                    pairingStatus != PairingStatus.PAIRING &&
                    pairingStatus != PairingStatus.CANCELLED &&
                    pairingStatus != PairingStatus.FAILED &&
                    autoPairSuppressedForHost != settings.boxHost
                ) {
                    startPairing(forTv = false)
                }
            }
            else -> {}
        }
    }

    val accentColor by animateColorAsState(
        targetValue = if (controlMode == ControlMode.BOX) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.secondary
        },
        label = "accentColor",
    )
    val onAccentColor by animateColorAsState(
        targetValue = if (controlMode == ControlMode.BOX) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSecondary
        },
        label = "onAccentColor",
    )
    val accentContainer by animateColorAsState(
        targetValue = if (controlMode == ControlMode.BOX) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        label = "accentContainer",
    )
    val onAccentContainer by animateColorAsState(
        targetValue = if (controlMode == ControlMode.BOX) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        },
        label = "onAccentContainer",
    )

    val boxStatusPair = if (!effectiveBoxWifi) {
        Pair(Color(0xFF4ADE80), strings.irCtrl)
    } else {
        when (connectionState) {
            is AndroidTvClient.ConnectionState.Connected -> Pair(
                Color(0xFF4ADE80),
                strings.connected,
            )
            is AndroidTvClient.ConnectionState.Connecting ->
                Pair(MaterialTheme.colorScheme.primary, strings.connecting)
            is AndroidTvClient.ConnectionState.NeedsPairing -> Pair(
                Color(0xFFFB8C00),
                strings.pairTap,
            )
            is AndroidTvClient.ConnectionState.Error ->
                Pair(MaterialTheme.colorScheme.error, strings.connFailed)
            is AndroidTvClient.ConnectionState.Disconnected ->
                Pair(MaterialTheme.colorScheme.outline, strings.offline)
        }
    }

    val tvStatusPair = if (!isTvSmartUi) {
        Pair(Color(0xFF4ADE80), strings.irCtrl)
    } else if (settings.tvHost.isBlank()) {
        Pair(Color(0xFFFB8C00), strings.configureIp)
    } else {
        when (tvConnectionState) {
            is AndroidTvClient.ConnectionState.Connected -> Pair(
                Color(0xFF4ADE80),
                strings.connected,
            )
            is AndroidTvClient.ConnectionState.Connecting ->
                Pair(MaterialTheme.colorScheme.secondary, strings.connecting)
            is AndroidTvClient.ConnectionState.NeedsPairing -> Pair(
                Color(0xFFFB8C00),
                strings.pairTap,
            )
            is AndroidTvClient.ConnectionState.Error ->
                Pair(MaterialTheme.colorScheme.error, strings.connFailed)
            is AndroidTvClient.ConnectionState.Disconnected ->
                Pair(MaterialTheme.colorScheme.outline, strings.offline)
        }
    }

    val showBoxOfflineStrip = controlMode == ControlMode.BOX &&
        effectiveBoxWifi &&
        connectionState !is AndroidTvClient.ConnectionState.Connected &&
        connectionState !is AndroidTvClient.ConnectionState.Connecting
    val showTvWifiStrip = controlMode == ControlMode.TV &&
        isTvSmartUi &&
        (
            settings.tvHost.isBlank() ||
                (
                    tvConnectionState !is AndroidTvClient.ConnectionState.Connected &&
                        tvConnectionState !is AndroidTvClient.ConnectionState.Connecting
                    )
            )
    val canToggleActiveTransport = if (controlMode == ControlMode.BOX) {
        settings.boxBrand.supportsWifi && settings.boxBrand.supportsIr
    } else {
        settings.tvBrand.supportsWifi
    }
    val steadyBadgeLabel = when {
        controlMode == ControlMode.TV && isTvSmartUi -> strings.tvWifiBadge
        controlMode == ControlMode.TV -> strings.tvIrBadge
        effectiveBoxWifi -> strings.boxWifiBadge
        else -> strings.boxIrBadge
    }

    val pulseTransition = rememberInfiniteTransition(label = "badgePulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (badgePulseText != null) 0.55f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 420),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "badgePulseAlpha",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AntiRemoteLogoIcon(modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = strings.appTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                                val activeSubName = if (controlMode == ControlMode.TV) {
                                    settings.tvBrand.displayName.substringBefore("（")
                                } else {
                                    settings.boxBrand.shortName
                                }
                                val activeSubWifi = if (controlMode == ControlMode.TV) {
                                    isTvSmartUi
                                } else {
                                    effectiveBoxWifi
                                }
                                val activeSubState = if (controlMode == ControlMode.TV) {
                                    tvConnectionState
                                } else {
                                    connectionState
                                }
                                MinimalConnectionSubtitle(
                                    deviceName = activeSubName,
                                    isWifiActive = activeSubWifi,
                                    hasHostConfigured = if (controlMode == ControlMode.TV) {
                                        settings.tvHost.isNotBlank()
                                    } else {
                                        true
                                    },
                                    state = activeSubState,
                                    strings = strings,
                                    onClick = {
                                        if (!activeSubWifi) return@MinimalConnectionSubtitle
                                        if (controlMode == ControlMode.TV) {
                                            if (settings.tvHost.isBlank()) {
                                                showAdvancedSettingsDialog = true
                                            } else {
                                                when (tvConnectionState) {
                                                    is AndroidTvClient.ConnectionState
                                                        .NeedsPairing,
                                                    -> startPairing(forTv = true)
                                                    is AndroidTvClient.ConnectionState.Disconnected,
                                                    is AndroidTvClient.ConnectionState.Error,
                                                    -> currentTvClient.connect(settings.tvHost)
                                                    else -> {}
                                                }
                                            }
                                        } else {
                                            if (settings.boxHost.isBlank()) {
                                                Toast.makeText(
                                                    context,
                                                    "請先設定電視盒子 IP",
                                                    Toast.LENGTH_SHORT,
                                                ).show()
                                                showAdvancedSettingsDialog = true
                                            } else {
                                                when (connectionState) {
                                                    is AndroidTvClient.ConnectionState
                                                        .NeedsPairing,
                                                    -> startPairing(forTv = false)
                                                    is AndroidTvClient.ConnectionState.Error ->
                                                        showConnectionErrorDialog = true
                                                    is AndroidTvClient.ConnectionState
                                                        .Disconnected,
                                                    -> currentClient.connect(settings.boxHost)
                                                    else -> {}
                                                }
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    },
                    actions = {
                        // Unified 4-square menu button
                        IconButton(onClick = { showMoreSheet = true }) {
                            Icon(Icons.Outlined.Apps, contentDescription = "四宮格選單")
                        }
                        IconButton(onClick = { showSettingsScreen = true }) {
                            Icon(Icons.Outlined.Settings, contentDescription = strings.settings)
                        }
                    },
                )
            },
        ) { paddingValues ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                val viewportHeight = maxHeight
                val extraStripsDp =
                    (if (showBoxOfflineStrip || showTvWifiStrip) 46.dp else 0.dp) +
                        (if (!hasIrEmitter) 40.dp else 0.dp)
                val usePinnedLayout = viewportHeight >= (616.dp + extraStripsDp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .then(
                            if (usePinnedLayout) {
                                Modifier.height(viewportHeight)
                            } else {
                                Modifier.heightIn(min = viewportHeight)
                            },
                        )
                        .padding(horizontal = 20.dp)
                        .padding(top = 6.dp, bottom = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // TOP BLOCK: Mode pill + context shortcuts + optional offline strip + Mute/Badge/Power
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ModeSwitchPill(
                            controlMode = controlMode,
                            boxLabel = strings.boxTab,
                            tvLabel = strings.tvTab,
                            accentColor = accentColor,
                            onAccentColor = onAccentColor,
                            onTapMode = { switchMode(it, sendIrSwitch = true) },
                            onLongPressMode = { switchMode(it, sendIrSwitch = false) },
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        AnimatedContent(
                            targetState = Pair(controlMode, isTvSmartUi),
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "contextShortcuts",
                        ) { (mode, tvSmart) ->
                            when {
                                mode == ControlMode.BOX -> {
                                    BoxShortcutsRow(
                                        shortcuts = settings.shortcuts,
                                        isEditMode = shortcutEditMode,
                                        lang = resolvedLang,
                                        addContentDesc = strings.addBoxShortcut,
                                        onShortcutClick = { executeShortcutMacro(it) },
                                        onShortcutLongClick = { shortcut ->
                                            if (shortcut.id == "livetv" ||
                                                shortcut.iconKey == "livetv"
                                            ) {
                                                haptic(30L)
                                                showLiveTvConfigDialog = true
                                                return@BoxShortcutsRow
                                            }
                                            if (shortcut.appLink.startsWith("keycode://") ||
                                                shortcut.appLink.startsWith("ir://")
                                            ) {
                                                return@BoxShortcutsRow
                                            }
                                            haptic(30L)
                                            activeAccountTarget = ActiveAccountTarget(
                                                shortcut = shortcut,
                                                source = AppAccountSource.BOX,
                                            )
                                        },
                                        onReorder = { fromIdx, toIdx ->
                                            val list = settings.shortcuts.toMutableList()
                                            if (fromIdx in list.indices && toIdx in list.indices) {
                                                val item = list.removeAt(fromIdx)
                                                list.add(toIdx, item)
                                                haptic(18L)
                                                updateSettings(settings.copy(shortcuts = list))
                                            }
                                        },
                                        onRemoveAt = { idx ->
                                            val list = settings.shortcuts.toMutableList()
                                            if (idx in list.indices) {
                                                val removed = list.removeAt(idx)
                                                updateSettings(settings.copy(shortcuts = list))
                                                Toast.makeText(
                                                    context,
                                                    "已移除 ${removed.label}",
                                                    Toast.LENGTH_SHORT,
                                                ).show()
                                            }
                                        },
                                        onAddClick = { showAddBoxShortcutDialog = true },
                                        onToggleEdit = { shortcutEditMode = !shortcutEditMode },
                                    )
                                }
                                tvSmart -> {
                                    BoxShortcutsRow(
                                        shortcuts = settings.tvSmartShortcuts,
                                        isEditMode = shortcutEditMode,
                                        lang = resolvedLang,
                                        addContentDesc = strings.addTvAppShortcut,
                                        onShortcutClick = { executeTvSmartShortcut(it) },
                                        onShortcutLongClick = { shortcut ->
                                            if (shortcut.appLink.startsWith("keycode://")) {
                                                return@BoxShortcutsRow
                                            }
                                            haptic(30L)
                                            activeAccountTarget = ActiveAccountTarget(
                                                shortcut = shortcut,
                                                source = AppAccountSource.TV_WIFI,
                                            )
                                        },
                                        onReorder = { fromIdx, toIdx ->
                                            val list = settings.tvSmartShortcuts.toMutableList()
                                            if (fromIdx in list.indices && toIdx in list.indices) {
                                                val item = list.removeAt(fromIdx)
                                                list.add(toIdx, item)
                                                haptic(18L)
                                                updateSettings(
                                                    settings.copy(tvSmartShortcuts = list),
                                                )
                                            }
                                        },
                                        onRemoveAt = { idx ->
                                            val list = settings.tvSmartShortcuts.toMutableList()
                                            if (idx in list.indices) {
                                                val removed = list.removeAt(idx)
                                                updateSettings(
                                                    settings.copy(tvSmartShortcuts = list),
                                                )
                                                Toast.makeText(
                                                    context,
                                                    "已移除 ${removed.label}",
                                                    Toast.LENGTH_SHORT,
                                                ).show()
                                            }
                                        },
                                        onAddClick = { showAddTvSmartShortcutDialog = true },
                                        onToggleEdit = { shortcutEditMode = !shortcutEditMode },
                                    )
                                }
                                else -> {
                                    TvShortcutsRow(
                                        shortcuts = settings.tvShortcuts,
                                        isEditMode = shortcutEditMode,
                                        lang = resolvedLang,
                                        containerColor = accentContainer,
                                        contentColor = onAccentContainer,
                                        addContentDesc = strings.addTvShortcut,
                                        onShortcutClick = { shortcut ->
                                            val code = AppShortcutPresets.findIrCodeById(
                                                shortcut.codeId,
                                            )
                                            if (code != null) sendIr(code)
                                        },
                                        onShortcutLongClick = { shortcut ->
                                            val presetId = when (shortcut.codeId) {
                                                "tv_youtube" -> "youtube"
                                                "tv_netflix" -> "netflix"
                                                else -> null
                                            }
                                            if (presetId != null) {
                                                val preset = AppShortcutPresets.findPresetById(
                                                    presetId,
                                                )
                                                if (preset != null) {
                                                    haptic(30L)
                                                    activeAccountTarget = ActiveAccountTarget(
                                                        shortcut = preset.toShortcut(),
                                                        source = AppAccountSource.TV_IR,
                                                        tvIrCodeId = shortcut.codeId,
                                                    )
                                                }
                                            }
                                        },
                                        onReorder = { fromIdx, toIdx ->
                                            val list = settings.tvShortcuts.toMutableList()
                                            if (fromIdx in list.indices && toIdx in list.indices) {
                                                val item = list.removeAt(fromIdx)
                                                list.add(toIdx, item)
                                                haptic(18L)
                                                updateSettings(settings.copy(tvShortcuts = list))
                                            }
                                        },
                                        onRemoveAt = { idx ->
                                            val list = settings.tvShortcuts.toMutableList()
                                            if (idx in list.indices) {
                                                val removed = list.removeAt(idx)
                                                updateSettings(settings.copy(tvShortcuts = list))
                                                Toast.makeText(
                                                    context,
                                                    "已移除 ${removed.label}",
                                                    Toast.LENGTH_SHORT,
                                                ).show()
                                            }
                                        },
                                        onAddClick = { showAddTvShortcutDialog = true },
                                        onToggleEdit = { shortcutEditMode = !shortcutEditMode },
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = showBoxOfflineStrip) {
                            InlineBoxStatusStrip(
                                state = connectionState,
                                strings = strings,
                                onPair = {
                                    if (settings.boxHost.isBlank()) {
                                        Toast.makeText(
                                            context,
                                            "請先設定電視盒子 IP",
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                        showAdvancedSettingsDialog = true
                                    } else {
                                        startPairing(forTv = false)
                                    }
                                },
                                onReconnect = {
                                    if (settings.boxHost.isBlank()) {
                                        Toast.makeText(
                                            context,
                                            "請先設定電視盒子 IP",
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                        showAdvancedSettingsDialog = true
                                    } else {
                                        pairingStatus = PairingStatus.IDLE
                                        autoPairSuppressedForHost = null
                                        currentClient.connect(settings.boxHost)
                                    }
                                },
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }

                        AnimatedVisibility(visible = showTvWifiStrip) {
                            InlineTvWifiStatusStrip(
                                hasHost = settings.tvHost.isNotBlank(),
                                state = tvConnectionState,
                                strings = strings,
                                onConfigureIp = { showAdvancedSettingsDialog = true },
                                onPair = { startPairing(forTv = true) },
                                onReconnect = { currentTvClient.connect(settings.tvHost) },
                                onSwitchIr = {
                                    updateSettings(settings.copy(tvTransport = TransportMode.IR))
                                },
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }

                        if (!hasIrEmitter) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                            ) {
                                Text(
                                    text = "未偵測到紅外線發射器，電視控制僅於小米 14T Pro 實機有效。",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 6.dp,
                                    ),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Fixed-distance control strip: LEFT = Dual-State Mute, CENTER = Mode/Transport Badge, RIGHT = Mode-Aware Power
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                onClick = { toggleTvMute() },
                                shape = CircleShape,
                                color = if (tvMuted) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (tvMuted) {
                                        MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                ),
                                contentColor = if (tvMuted) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (tvMuted) {
                                            Icons.AutoMirrored.Outlined.VolumeUp
                                        } else {
                                            Icons.AutoMirrored.Outlined.VolumeOff
                                        },
                                        contentDescription = if (tvMuted) {
                                            strings.unmutedToast
                                        } else {
                                            strings.mutedToast
                                        },
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = accentContainer,
                                contentColor = onAccentContainer,
                                modifier = Modifier
                                    .graphicsLayer { alpha = pulseAlpha }
                                    .clip(CircleShape)
                                    .then(
                                        if (canToggleActiveTransport) {
                                            Modifier.clickable { toggleActiveTransport() }
                                        } else {
                                            Modifier
                                        },
                                    ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 6.dp,
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    val showWifiIcon =
                                        (controlMode == ControlMode.BOX && effectiveBoxWifi) ||
                                            (controlMode == ControlMode.TV && isTvSmartUi)
                                    Icon(
                                        imageVector = if (showWifiIcon) {
                                            Icons.Outlined.Wifi
                                        } else {
                                            Icons.Outlined.LiveTv
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = badgePulseText ?: steadyBadgeLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                    )
                                    if (canToggleActiveTransport && badgePulseText == null) {
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "⇄",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.size(48.dp)) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .combinedClickable(
                                            onClick = {
                                                if (controlMode == ControlMode.BOX) {
                                                    sendBoxPower()
                                                } else {
                                                    sendTvPower()
                                                }
                                            },
                                            onLongClick = {
                                                haptic(45L)
                                                showPowerDialog = true
                                            },
                                        ),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.PowerSettingsNew,
                                            contentDescription = strings.powerMenuTitle,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 2.dp, y = 2.dp)
                                        .height(17.dp)
                                        .background(MaterialTheme.colorScheme.surface, CircleShape)
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outlineVariant,
                                            CircleShape,
                                        )
                                        .padding(horizontal = 4.dp),
                                ) {
                                    Text(
                                        text = if (controlMode == ControlMode.BOX) {
                                            strings.boxPowerShort
                                        } else {
                                            strings.tvPowerShort
                                        },
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 9.sp,
                                    )
                                }
                            }
                        }
                    }

                    // MIDDLE FLEX SPACE: Circular D-Pad dynamically centered vertically
                    val dpadContainerModifier = if (usePinnedLayout) {
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    }
                    Box(
                        modifier = dpadContainerModifier,
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp)
                                .height(236.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularDpad(
                                accentColor = accentColor,
                                onAccentColor = onAccentColor,
                                onUp = {
                                    when {
                                        controlMode == ControlMode.BOX ->
                                            sendBoxKey(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_UP)
                                        isTvSmartUi -> sendTvSmartKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_DPAD_UP,
                                            PanasonicIrCodes.UP,
                                        )
                                        else -> sendIr(PanasonicIrCodes.UP)
                                    }
                                },
                                onDown = {
                                    when {
                                        controlMode == ControlMode.BOX ->
                                            sendBoxKey(
                                                Remotemessage.RemoteKeyCode.KEYCODE_DPAD_DOWN,
                                            )
                                        isTvSmartUi -> sendTvSmartKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_DPAD_DOWN,
                                            PanasonicIrCodes.DOWN,
                                        )
                                        else -> sendIr(PanasonicIrCodes.DOWN)
                                    }
                                },
                                onLeft = {
                                    when {
                                        controlMode == ControlMode.BOX ->
                                            sendBoxKey(
                                                Remotemessage.RemoteKeyCode.KEYCODE_DPAD_LEFT,
                                            )
                                        isTvSmartUi -> sendTvSmartKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_DPAD_LEFT,
                                            PanasonicIrCodes.LEFT,
                                        )
                                        else -> sendIr(PanasonicIrCodes.LEFT)
                                    }
                                },
                                onRight = {
                                    when {
                                        controlMode == ControlMode.BOX ->
                                            sendBoxKey(
                                                Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT,
                                            )
                                        isTvSmartUi -> sendTvSmartKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_DPAD_RIGHT,
                                            PanasonicIrCodes.RIGHT,
                                        )
                                        else -> sendIr(PanasonicIrCodes.RIGHT)
                                    }
                                },
                                onOk = {
                                    when {
                                        controlMode == ControlMode.BOX ->
                                            sendBoxKey(
                                                Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER,
                                            )
                                        isTvSmartUi -> sendTvSmartKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER,
                                            PanasonicIrCodes.OK,
                                        )
                                        else -> sendIr(PanasonicIrCodes.OK)
                                    }
                                },
                            )

                            Surface(
                                onClick = {
                                    when {
                                        controlMode == ControlMode.BOX ->
                                            sendBoxKey(Remotemessage.RemoteKeyCode.KEYCODE_BACK)
                                        isTvSmartUi -> sendTvSmartKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_BACK,
                                            PanasonicIrCodes.RETURN,
                                        )
                                        else -> sendIr(PanasonicIrCodes.RETURN)
                                    }
                                },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant,
                                ),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                        contentDescription = strings.back,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }

                    // BOTTOM DOCK (Pinned to page bottom for BOTH TV & BOX):
                    // 3-col vertical rockers: LEFT = CH +/-, CENTER = Home / Menu,
                    // RIGHT = TV Volume +/-
                    // Bottom row: 語音輸入 + 打字搜尋 (BOX & TV Smart) OR 輸入源 + 離開 Exit (IR TV)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(114.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            VerticalRockerPill(
                                label = "CH",
                                onUp = {
                                    when {
                                        controlMode == ControlMode.BOX ->
                                            sendBoxKey(
                                                Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_UP,
                                            )
                                        isTvSmartUi -> sendTvSmartKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_UP,
                                            PanasonicIrCodes.CH_UP,
                                        )
                                        else -> sendIr(PanasonicIrCodes.CH_UP)
                                    }
                                },
                                onDown = {
                                    when {
                                        controlMode == ControlMode.BOX ->
                                            sendBoxKey(
                                                Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_DOWN,
                                            )
                                        isTvSmartUi -> sendTvSmartKey(
                                            Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_DOWN,
                                            PanasonicIrCodes.CH_DOWN,
                                        )
                                        else -> sendIr(PanasonicIrCodes.CH_DOWN)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1.15f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    onClick = {
                                        when {
                                            controlMode == ControlMode.BOX ->
                                                sendBoxKey(Remotemessage.RemoteKeyCode.KEYCODE_HOME)
                                            isTvSmartUi -> sendTvSmartKey(
                                                Remotemessage.RemoteKeyCode.KEYCODE_HOME,
                                                PanasonicIrCodes.HOME,
                                            )
                                            else -> sendIr(PanasonicIrCodes.HOME)
                                        }
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        Icon(
                                            Icons.Outlined.Home,
                                            contentDescription = strings.home,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = strings.home,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                        )
                                    }
                                }

                                Surface(
                                    onClick = {
                                        when {
                                            controlMode == ControlMode.BOX ->
                                                sendBoxKey(Remotemessage.RemoteKeyCode.KEYCODE_MENU)
                                            isTvSmartUi -> sendTvSmartKey(
                                                Remotemessage.RemoteKeyCode.KEYCODE_MENU,
                                                PanasonicIrCodes.MENU,
                                            )
                                            else -> sendIr(PanasonicIrCodes.MENU)
                                        }
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        Icon(
                                            Icons.Outlined.Menu,
                                            contentDescription = strings.menu,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = strings.menu,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }

                            VerticalRockerPill(
                                label = strings.tvVol,
                                onUp = { adjustTvVolume(up = true) },
                                onDown = { adjustTvVolume(up = false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }

                        if (activeSmartUi) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Button(
                                    onClick = { launchSmartVoiceInput() },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiary,
                                        contentColor = MaterialTheme.colorScheme.onTertiary,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    modifier = Modifier
                                        .weight(1.35f)
                                        .height(54.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Mic,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.voice,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }

                                FilledTonalButton(
                                    onClick = { showTextDialog = true },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = accentContainer,
                                        contentColor = onAccentContainer,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Keyboard,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.search, maxLines = 1)
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilledTonalButton(
                                    onClick = { showTvInputDialog = true },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = accentContainer,
                                        contentColor = onAccentContainer,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Input,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.input, maxLines = 1)
                                }

                                FilledTonalButton(
                                    onClick = { sendIr(PanasonicIrCodes.EXIT) },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = accentContainer,
                                        contentColor = onAccentContainer,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp),
                                ) { Text(strings.exit, maxLines = 1) }
                            }
                        }
                    }
                }
            }
        }

        // Full-Screen Settings Overlay
        if (showSettingsScreen) {
            IntegratedSettingsScreen(
                settings = settings,
                boxStatusText = boxStatusPair.second,
                boxStatusColor = boxStatusPair.first,
                tvStatusText = tvStatusPair.second,
                tvStatusColor = tvStatusPair.first,
                onUpdateSettings = { updateSettings(it) },
                onOpenAdvancedConnection = { showAdvancedSettingsDialog = true },
                onOpenAbout = { showAboutScreen = true },
                onBack = { showSettingsScreen = false },
            )
        }

        // Full-Screen About Overlay
        if (showAboutScreen) {
            AboutScreen(
                updateChannel = settings.updateChannel,
                onToggleUpdateChannel = {
                    val next = if (settings.updateChannel == UpdateChannel.STABLE) {
                        UpdateChannel.BETA
                    } else {
                        UpdateChannel.STABLE
                    }
                    updateSettings(settings.copy(updateChannel = next))
                    Toast.makeText(context, "已切換更新頻道：${next.label}", Toast.LENGTH_SHORT).show()
                },
                onBack = { showAboutScreen = false },
            )
        }
    }

    if (showMoreSheet) {
        MoreControlsBottomSheet(
            settings = settings,
            hasIrEmitter = hasIrEmitter,
            lastIrStatus = lastIrStatus,
            initialSection = 0,
            onDismiss = { showMoreSheet = false },
            onSendIr = { sendIr(it) },
            onSendBoxKey = { sendBoxKey(it) },
            onWakeBox = {
                if (!currentClient.sendWakeup()) {
                    Toast.makeText(context, "盒子尚未連線", Toast.LENGTH_SHORT).show()
                }
            },
            onOpenSearchDialog = { showTextDialog = true },
            onUpdateSettings = { updateSettings(it) },
            onTestFallbackMacro = {
                scope.launch {
                    val okAv = sendIr(PanasonicIrCodes.INPUT_AV)
                    if (okAv) {
                        delay(settings.macroStepDelayMs)
                        repeat(settings.macroAvDownSteps) {
                            sendIr(PanasonicIrCodes.DOWN, updateLabel = false)
                            delay(settings.macroStepDelayMs)
                        }
                        sendIr(PanasonicIrCodes.OK, updateLabel = false)
                        lastIrStatus =
                            "已測試循環巨集：AV → 下×${settings.macroAvDownSteps} → OK"
                    }
                }
            },
            onOpenAddIrRemote = {
                context.startActivity(Intent(context, AddRemoteActivity::class.java))
            },
        )
    }

    if (showTvInputDialog) {
        TvInputSourceDialog(
            selectedCodeId = settings.selectedTvInputCodeId,
            tvBrand = settings.tvBrand,
            boxBrand = settings.boxBrand,
            lang = resolvedLang,
            onSelect = { code ->
                updateSettings(settings.copy(selectedTvInputCodeId = code.id))
                showTvInputDialog = false
                sendIr(code)
            },
            onDismiss = { showTvInputDialog = false },
        )
    }

    if (showPowerDialog) {
        PowerControlDialog(
            boxName = settings.boxBrand.shortName,
            tvName = settings.tvBrand.displayName,
            lang = resolvedLang,
            onBoxPower = {
                showPowerDialog = false
                sendBoxPower()
            },
            onTvPower = {
                showPowerDialog = false
                sendTvPower()
            },
            onBothPower = {
                showPowerDialog = false
                sendTvPower()
                scope.launch {
                    delay(180L)
                    sendBoxPower()
                }
            },
            onDismiss = { showPowerDialog = false },
        )
    }

    if (showLiveTvConfigDialog) {
        val liveTvShortcut = settings.shortcuts.firstOrNull {
            it.id == "livetv" || it.iconKey == "livetv"
        }
        LiveTvShortcutConfigDialog(
            currentAppLink = liveTvShortcut?.appLink ?: "keycode://KEYCODE_TV",
            currentBoxApp = boxCurrentApp,
            onTestAction = { appLink ->
                haptic(30L)
                when {
                    appLink == "ir://INPUT_TV_DIGITAL" -> {
                        sendIr(PanasonicIrCodes.INPUT_TV_DIGITAL)
                        Toast.makeText(
                            context,
                            "已試按：電視數位台 (TV IR)",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                    appLink.startsWith("keycode://") -> {
                        val key = when (appLink) {
                            "keycode://KEYCODE_TV" -> Remotemessage.RemoteKeyCode.KEYCODE_TV
                            "keycode://KEYCODE_GUIDE" -> Remotemessage.RemoteKeyCode.KEYCODE_GUIDE
                            "keycode://KEYCODE_LAST_CHANNEL" ->
                                Remotemessage.RemoteKeyCode.KEYCODE_LAST_CHANNEL
                            "keycode://KEYCODE_TV_INPUT" ->
                                Remotemessage.RemoteKeyCode.KEYCODE_TV_INPUT
                            "keycode://KEYCODE_CHANNEL_UP" ->
                                Remotemessage.RemoteKeyCode.KEYCODE_CHANNEL_UP
                            "keycode://KEYCODE_HOME" -> Remotemessage.RemoteKeyCode.KEYCODE_HOME
                            else -> Remotemessage.RemoteKeyCode.KEYCODE_TV
                        }
                        sendBoxKey(key)
                        Toast.makeText(
                            context,
                            "已試按：${appLink.removePrefix("keycode://")}",
                            Toast.LENGTH_SHORT,
                        ).show()
                    }
                    else -> {
                        if (currentClient.sendAppLink(appLink)) {
                            Toast.makeText(context, "已試開：$appLink", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "盒子尚未連線", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            onSaveAction = { appLink, label ->
                val updated = settings.shortcuts.map { sc ->
                    if (sc.id == "livetv" || sc.iconKey == "livetv") {
                        sc.copy(appLink = appLink)
                    } else {
                        sc
                    }
                }
                updateSettings(settings.copy(shortcuts = updated))
                Toast.makeText(
                    context,
                    "已將「第四台」快捷鍵設為：$label",
                    Toast.LENGTH_SHORT,
                ).show()
                showLiveTvConfigDialog = false
            },
            onDismiss = { showLiveTvConfigDialog = false },
        )
    }

    activeAccountTarget?.let { target ->
        val shortcut = target.shortcut
        val record = settings.appAccounts[shortcut.id] ?: AppAccountRecord()
        AppAccountDialog(
            shortcut = shortcut,
            record = record,
            lang = resolvedLang,
            onSaveAccount = { account ->
                val updated = settings.appAccounts.toMutableMap()
                updated[shortcut.id] = AppAccountRecord(signedIn = true, account = account)
                updateSettings(settings.copy(appAccounts = updated))
                Toast.makeText(context, "已標記 ${shortcut.label} 為已登入", Toast.LENGTH_SHORT).show()
            },
            onSignOut = {
                val updated = settings.appAccounts.toMutableMap()
                updated[shortcut.id] = AppAccountRecord(signedIn = false, account = "")
                updateSettings(settings.copy(appAccounts = updated))
                Toast.makeText(context, "已登出 ${shortcut.label} 紀錄", Toast.LENGTH_SHORT).show()
            },
            onSendAccountIme = { account ->
                if (target.source == AppAccountSource.TV_IR) {
                    Toast.makeText(context, strings.irTvNoImeToast, Toast.LENGTH_LONG).show()
                    return@AppAccountDialog
                }
                val imeClient = if (target.source == AppAccountSource.TV_WIFI) {
                    currentTvClient
                } else {
                    currentClient
                }
                if (account.isEmpty()) {
                    Toast.makeText(context, "請先輸入要傳送的帳號", Toast.LENGTH_SHORT).show()
                } else if (imeClient.isConnected()) {
                    val updated = settings.appAccounts.toMutableMap()
                    updated[shortcut.id] = AppAccountRecord(signedIn = true, account = account)
                    updateSettings(settings.copy(appAccounts = updated))
                    imeClient.sendText(account)
                    Toast.makeText(context, "已傳送帳號「$account」至電視", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "裝置尚未 Wi-Fi 連線", Toast.LENGTH_SHORT).show()
                }
            },
            onLaunchApp = {
                activeAccountTarget = null
                when (target.source) {
                    AppAccountSource.BOX -> executeShortcutMacro(shortcut)
                    AppAccountSource.TV_WIFI -> executeTvSmartShortcut(shortcut)
                    AppAccountSource.TV_IR -> {
                        val code = target.tvIrCodeId?.let { AppShortcutPresets.findIrCodeById(it) }
                        if (code != null) sendIr(code)
                    }
                }
            },
            onDismiss = { activeAccountTarget = null },
        )
    }

    if (showAddBoxShortcutDialog) {
        AddBoxShortcutDialog(
            currentShortcuts = settings.shortcuts,
            title = strings.addBoxShortcut,
            lang = resolvedLang,
            onAddPreset = { preset ->
                val updated = settings.shortcuts + preset.toShortcut()
                updateSettings(settings.copy(shortcuts = updated))
                Toast.makeText(context, "已加入 ${preset.label}", Toast.LENGTH_SHORT).show()
            },
            onAddCustom = { label, appLink ->
                val updated = settings.shortcuts + AppShortcut(
                    id = UUID.randomUUID().toString(),
                    label = label,
                    appLink = appLink,
                    isBuiltIn = false,
                    iconKey = "letter",
                )
                updateSettings(settings.copy(shortcuts = updated))
                Toast.makeText(context, "已加入「$label」", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showAddBoxShortcutDialog = false },
        )
    }

    if (showAddTvSmartShortcutDialog) {
        AddBoxShortcutDialog(
            currentShortcuts = settings.tvSmartShortcuts,
            title = strings.addTvAppShortcut,
            lang = resolvedLang,
            onAddPreset = { preset ->
                val updated = settings.tvSmartShortcuts + preset.toShortcut()
                updateSettings(settings.copy(tvSmartShortcuts = updated))
                Toast.makeText(context, "已加入 ${preset.label}", Toast.LENGTH_SHORT).show()
            },
            onAddCustom = { label, appLink ->
                val updated = settings.tvSmartShortcuts + AppShortcut(
                    id = UUID.randomUUID().toString(),
                    label = label,
                    appLink = appLink,
                    isBuiltIn = false,
                    iconKey = "letter",
                )
                updateSettings(settings.copy(tvSmartShortcuts = updated))
                Toast.makeText(context, "已加入「$label」", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showAddTvSmartShortcutDialog = false },
        )
    }

    if (showAddTvShortcutDialog) {
        AddTvShortcutDialog(
            tvBrand = settings.tvBrand,
            lang = resolvedLang,
            onAdd = { code, customLabel ->
                val label = customLabel.ifEmpty { code.label }
                val updated = settings.tvShortcuts + TvShortcut(
                    id = "tv_${UUID.randomUUID()}",
                    codeId = code.id,
                    label = label,
                )
                updateSettings(settings.copy(tvShortcuts = updated))
                Toast.makeText(context, "已新增電視快捷「$label」", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showAddTvShortcutDialog = false },
        )
    }

    if (showPairingDialog) {
        PairingPinDialog(
            boxHost = if (pairingTargetIsTv) settings.tvHost else settings.boxHost,
            isLoading = isPairingLoading,
            activeSession = activePairingSession,
            pairingPin = pairingPin,
            pairingError = pairingError,
            onPinChange = { pairingPin = it },
            onSubmit = { submitPin(pairingPin) },
            onDismiss = {
                activePairingSession?.close()
                activePairingSession = null
                showPairingDialog = false
                pairingStatus = PairingStatus.CANCELLED
                if (!pairingTargetIsTv) {
                    autoPairSuppressedForHost = settings.boxHost
                }
            },
        )
    }

    if (showTextDialog) {
        VoiceTextSearchDialog(
            text = textToSend,
            activeImeLabel = activeImeLabel,
            currentAppPackage = currentApp,
            onTextChange = { textToSend = it },
            onLaunchVoice = { launchLocalSpeechInput(fillDialog = true) },
            onSearchNuvio = { launchNuvioSearch(textToSend) },
            onSearchYouTube = {
                val query = textToSend.trim()
                if (query.isEmpty()) {
                    Toast.makeText(
                        context,
                        "YouTube TV 需先輸入關鍵字或按右側麥克風語音填入",
                        Toast.LENGTH_SHORT,
                    ).show()
                    return@VoiceTextSearchDialog
                }
                val uri = AndroidTvClient.buildYouTubeSearchUri(textToSend)
                if (activeSmartClient.sendAppLink(uri)) {
                    Toast.makeText(context, "已於 YouTube 搜尋：$query", Toast.LENGTH_SHORT).show()
                    textToSend = ""
                    showTextDialog = false
                } else {
                    Toast.makeText(context, "裝置尚未 Wi-Fi 連線", Toast.LENGTH_SHORT).show()
                }
            },
            onSearchSpotify = {
                val query = textToSend.trim()
                val uri = AndroidTvClient.buildSpotifySearchUri(textToSend)
                if (activeSmartClient.sendAppLink(uri)) {
                    val msg = if (query.isEmpty()) {
                        "已開啟 Spotify 搜尋頁"
                    } else {
                        "已於 Spotify 搜尋：$query"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    textToSend = ""
                    showTextDialog = false
                } else {
                    Toast.makeText(context, "裝置尚未 Wi-Fi 連線", Toast.LENGTH_SHORT).show()
                }
            },
            onSendBackspace = {
                haptic(25L)
                if (activeSmartClient.isConnected()) {
                    activeSmartClient.sendKey(Remotemessage.RemoteKeyCode.KEYCODE_DEL)
                } else {
                    Toast.makeText(context, "裝置尚未 Wi-Fi 連線", Toast.LENGTH_SHORT).show()
                }
            },
            onSendIme = {
                val query = textToSend.trim()
                val isNuvio = currentApp?.contains("nuvio", ignoreCase = true) == true
                val isYouTube = currentApp?.contains("youtube", ignoreCase = true) == true
                val isSpotify = currentApp?.contains("spotify", ignoreCase = true) == true
                when {
                    isNuvio -> {
                        launchNuvioSearch(textToSend)
                    }
                    isYouTube -> {
                        if (query.isEmpty()) {
                            Toast.makeText(
                                context,
                                "請先輸入關鍵字或按右側麥克風語音填入",
                                Toast.LENGTH_SHORT,
                            ).show()
                        } else if (
                            activeSmartClient.sendAppLink(
                                AndroidTvClient.buildYouTubeSearchUri(query),
                            )
                        ) {
                            Toast.makeText(
                                context,
                                "已於 YouTube 搜尋：$query",
                                Toast.LENGTH_SHORT,
                            ).show()
                            textToSend = ""
                            showTextDialog = false
                        } else {
                            Toast.makeText(context, "裝置尚未 Wi-Fi 連線", Toast.LENGTH_SHORT).show()
                        }
                    }
                    isSpotify -> {
                        if (
                            activeSmartClient.sendAppLink(
                                AndroidTvClient.buildSpotifySearchUri(query),
                            )
                        ) {
                            val msg = if (query.isEmpty()) {
                                "已開啟 Spotify 搜尋頁"
                            } else {
                                "已於 Spotify 搜尋：$query"
                            }
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            textToSend = ""
                            showTextDialog = false
                        } else {
                            Toast.makeText(context, "裝置尚未 Wi-Fi 連線", Toast.LENGTH_SHORT).show()
                        }
                    }
                    textToSend.isNotEmpty() -> {
                        if (activeSmartClient.isConnected()) {
                            activeSmartClient.sendText(textToSend)
                            Toast.makeText(
                                context,
                                "已送出文字：$textToSend",
                                Toast.LENGTH_SHORT,
                            ).show()
                            textToSend = ""
                            showTextDialog = false
                        } else {
                            Toast.makeText(context, "裝置尚未 Wi-Fi 連線", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            onDismiss = { showTextDialog = false },
        )
    }

    if (showConnectionErrorDialog) {
        val err = connectionState as? AndroidTvClient.ConnectionState.Error
        AlertDialog(
            onDismissRequest = { showConnectionErrorDialog = false },
            icon = {
                Icon(
                    Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = { Text(err?.title ?: "盒子連線失敗") },
            text = {
                Text(
                    err?.message
                        ?: "無法連線至 ${settings.boxHost}，請確認網路與 IP，或點選重新配對。",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConnectionErrorDialog = false
                        startPairing()
                    },
                ) { Text("配對盒子") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showConnectionErrorDialog = false
                        if (settings.boxHost.isBlank()) {
                            Toast.makeText(context, "請先設定電視盒子 IP", Toast.LENGTH_SHORT).show()
                            showAdvancedSettingsDialog = true
                        } else {
                            currentClient.connect(settings.boxHost)
                        }
                    },
                ) { Text("重連") }
            },
        )
    }

    if (showAdvancedSettingsDialog) {
        IntegratedSettingsDialog(
            currentSettings = settings,
            onDismiss = { showAdvancedSettingsDialog = false },
            onSave = { newSettings ->
                updateSettings(newSettings)
                showAdvancedSettingsDialog = false
            },
            onForceRepair = {
                showAdvancedSettingsDialog = false
                startPairing()
            },
        )
    }
}

@Composable
private fun MinimalConnectionSubtitle(
    deviceName: String,
    isWifiActive: Boolean,
    hasHostConfigured: Boolean,
    state: AndroidTvClient.ConnectionState,
    strings: com.monuk7735.nope.remote.integrated.RemoteStrings,
    onClick: () -> Unit,
) {
    val (dotColor, statusText) = if (!isWifiActive) {
        Pair(Color(0xFF4ADE80), strings.irCtrl)
    } else if (!hasHostConfigured) {
        Pair(Color(0xFFFB8C00), strings.configureIp)
    } else {
        when (state) {
            is AndroidTvClient.ConnectionState.Connected -> Pair(
                Color(0xFF4ADE80),
                strings.connected,
            )
            is AndroidTvClient.ConnectionState.Connecting ->
                Pair(MaterialTheme.colorScheme.primary, strings.connecting)
            is AndroidTvClient.ConnectionState.NeedsPairing -> Pair(
                Color(0xFFFB8C00),
                strings.pairTap,
            )
            is AndroidTvClient.ConnectionState.Error ->
                Pair(MaterialTheme.colorScheme.error, strings.connFailed)
            is AndroidTvClient.ConnectionState.Disconnected ->
                Pair(MaterialTheme.colorScheme.outline, strings.offline)
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
    ) {
        if (isWifiActive &&
            hasHostConfigured &&
            state is AndroidTvClient.ConnectionState.Connecting
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(9.dp),
                strokeWidth = 1.5.dp,
                color = dotColor,
            )
        } else {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$deviceName · $statusText",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ModeSwitchPill(
    controlMode: ControlMode,
    boxLabel: String,
    tvLabel: String,
    accentColor: Color,
    onAccentColor: Color,
    onTapMode: (ControlMode) -> Unit,
    onLongPressMode: (ControlMode) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
        ) {
            val halfWidth = (maxWidth - 4.dp) / 2f
            val sliderOffset by animateDpAsState(
                targetValue = if (controlMode == ControlMode.BOX) 0.dp else halfWidth + 4.dp,
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "modeSliderOffset",
            )
            Box(
                modifier = Modifier
                    .offset(x = sliderOffset)
                    .width(halfWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(accentColor),
            )
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ModeSegmentItem(
                    selected = controlMode == ControlMode.BOX,
                    icon = Icons.Outlined.SettingsInputHdmi,
                    label = boxLabel,
                    onAccentColor = onAccentColor,
                    onClick = { onTapMode(ControlMode.BOX) },
                    onLongClick = { onLongPressMode(ControlMode.BOX) },
                    modifier = Modifier.weight(1f),
                )
                ModeSegmentItem(
                    selected = controlMode == ControlMode.TV,
                    icon = Icons.Outlined.Tv,
                    label = tvLabel,
                    onAccentColor = onAccentColor,
                    onClick = { onTapMode(ControlMode.TV) },
                    onLongClick = { onLongPressMode(ControlMode.TV) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ModeSegmentItem(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    onAccentColor: Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) onAccentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "segmentFg",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(22.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun InlineBoxStatusStrip(
    state: AndroidTvClient.ConnectionState,
    strings: com.monuk7735.nope.remote.integrated.RemoteStrings,
    onPair: () -> Unit,
    onReconnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = when (state) {
        is AndroidTvClient.ConnectionState.NeedsPairing -> strings.boxNotPaired
        is AndroidTvClient.ConnectionState.Error -> state.title
        else -> strings.boxOffline
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = if (state is AndroidTvClient.ConnectionState.NeedsPairing) {
                    onPair
                } else {
                    onReconnect
                },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
                Text(
                    text = if (state is AndroidTvClient.ConnectionState.NeedsPairing) {
                        strings.pair
                    } else {
                        strings.reconnect
                    },
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun InlineTvWifiStatusStrip(
    hasHost: Boolean,
    state: AndroidTvClient.ConnectionState,
    strings: com.monuk7735.nope.remote.integrated.RemoteStrings,
    onConfigureIp: () -> Unit,
    onPair: () -> Unit,
    onReconnect: () -> Unit,
    onSwitchIr: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = when {
        !hasHost -> strings.tvWifiNoHostStrip
        state is AndroidTvClient.ConnectionState.NeedsPairing -> "智慧電視尚未配對"
        state is AndroidTvClient.ConnectionState.Error -> state.title
        else -> "智慧電視未連線"
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = when {
                    !hasHost -> onConfigureIp
                    state is AndroidTvClient.ConnectionState.NeedsPairing -> onPair
                    else -> onReconnect
                },
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
            ) {
                Text(
                    text = when {
                        !hasHost -> strings.configureIp
                        state is AndroidTvClient.ConnectionState.NeedsPairing -> strings.pair
                        else -> strings.reconnect
                    },
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            TextButton(
                onClick = onSwitchIr,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
            ) {
                Text(
                    text = strings.useIr,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
private fun ShortcutTailButtons(
    isEditMode: Boolean,
    addContentDesc: String,
    onAddClick: () -> Unit,
    onToggleEdit: () -> Unit,
) {
    Surface(
        onClick = onAddClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(36.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = addContentDesc,
                modifier = Modifier.size(18.dp),
            )
        }
    }
    Surface(
        onClick = onToggleEdit,
        shape = CircleShape,
        color = if (isEditMode) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        border = if (isEditMode) {
            null
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        },
        contentColor = if (isEditMode) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        modifier = Modifier.size(36.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isEditMode) Icons.Outlined.Check else Icons.Outlined.Edit,
                contentDescription = if (isEditMode) "完成編輯" else "編輯快捷鍵",
                modifier = Modifier.size(17.dp),
            )
        }
    }
}

@Composable
private fun rememberEditJiggleAngle(isEditMode: Boolean): Float {
    if (!isEditMode) return 0f
    val transition = rememberInfiniteTransition(label = "jiggle")
    val angle by transition.animateFloat(
        initialValue = -1.1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 135, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "jiggleAngle",
    )
    return angle
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BoxShortcutsRow(
    shortcuts: List<AppShortcut>,
    isEditMode: Boolean,
    lang: ResolvedLang,
    addContentDesc: String,
    onShortcutClick: (AppShortcut) -> Unit,
    onShortcutLongClick: (AppShortcut) -> Unit,
    onReorder: (Int, Int) -> Unit,
    onRemoveAt: (Int) -> Unit,
    onAddClick: () -> Unit,
    onToggleEdit: () -> Unit,
) {
    val latestList by rememberUpdatedState(shortcuts)
    val latestOnReorder by rememberUpdatedState(onReorder)
    val jiggleAngle = rememberEditJiggleAngle(isEditMode)
    val swapThresholdPx = with(LocalDensity.current) { 46.dp.toPx() }
    var draggingId by remember { mutableStateOf<String?>(null) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .horizontalScroll(rememberScrollState(), enabled = draggingId == null)
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        shortcuts.forEachIndexed { index, shortcut ->
            key(shortcut.id) {
                val isDragging = draggingId == shortcut.id
                var dragAccum by remember { mutableFloatStateOf(0f) }

                Box(
                    modifier = Modifier
                        .zIndex(if (isDragging) 10f else 1f)
                        .graphicsLayer {
                            rotationZ = if (isEditMode && !isDragging) jiggleAngle else 0f
                            scaleX = if (isDragging) 1.06f else 1f
                            scaleY = if (isDragging) 1.06f else 1f
                        }
                        .then(
                            if (isEditMode) {
                                Modifier.pointerInput(shortcut.id) {
                                    detectHorizontalDragGestures(
                                        onDragStart = {
                                            draggingId = shortcut.id
                                            dragAccum = 0f
                                        },
                                        onDragEnd = {
                                            draggingId = null
                                            dragAccum = 0f
                                        },
                                        onDragCancel = {
                                            draggingId = null
                                            dragAccum = 0f
                                        },
                                        onHorizontalDrag = { change, dragAmount ->
                                            change.consume()
                                            dragAccum += dragAmount
                                            val curIdx = latestList.indexOfFirst {
                                                it.id == shortcut.id
                                            }
                                            if (curIdx >= 0) {
                                                if (dragAccum > swapThresholdPx &&
                                                    curIdx < latestList.lastIndex
                                                ) {
                                                    latestOnReorder(curIdx, curIdx + 1)
                                                    dragAccum -= swapThresholdPx
                                                } else if (dragAccum < -swapThresholdPx &&
                                                    curIdx > 0
                                                ) {
                                                    latestOnReorder(curIdx, curIdx - 1)
                                                    dragAccum += swapThresholdPx
                                                }
                                            }
                                        },
                                    )
                                }
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(
                            width = if (isDragging) 2.dp else 1.dp,
                            color = if (isDragging) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color.White.copy(alpha = 0.16f)
                            },
                        ),
                        modifier = Modifier
                            .width(88.dp)
                            .height(36.dp)
                            .clip(CircleShape)
                            .then(
                                if (!isEditMode) {
                                    Modifier.combinedClickable(
                                        onClick = { onShortcutClick(shortcut) },
                                        onLongClick = { onShortcutLongClick(shortcut) },
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        FullBleedBrandPill(
                            iconKey = shortcut.iconKey,
                            label = shortcut.label,
                            lang = lang,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    if (isEditMode) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-5).dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDC2626))
                                .clickable { onRemoveAt(index) },
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "移除 ${shortcut.label}",
                                tint = Color.White,
                                modifier = Modifier.size(11.dp),
                            )
                        }
                    }
                }
            }
        }
        ShortcutTailButtons(
            isEditMode = isEditMode,
            addContentDesc = addContentDesc,
            onAddClick = onAddClick,
            onToggleEdit = onToggleEdit,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TvShortcutsRow(
    shortcuts: List<TvShortcut>,
    isEditMode: Boolean,
    lang: ResolvedLang,
    containerColor: Color,
    contentColor: Color,
    addContentDesc: String,
    onShortcutClick: (TvShortcut) -> Unit,
    onShortcutLongClick: (TvShortcut) -> Unit,
    onReorder: (Int, Int) -> Unit,
    onRemoveAt: (Int) -> Unit,
    onAddClick: () -> Unit,
    onToggleEdit: () -> Unit,
) {
    val latestList by rememberUpdatedState(shortcuts)
    val latestOnReorder by rememberUpdatedState(onReorder)
    val jiggleAngle = rememberEditJiggleAngle(isEditMode)
    val swapThresholdPx = with(LocalDensity.current) { 46.dp.toPx() }
    var draggingId by remember { mutableStateOf<String?>(null) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .horizontalScroll(rememberScrollState(), enabled = draggingId == null)
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        shortcuts.forEachIndexed { index, shortcut ->
            key(shortcut.id) {
                val brandKey = tvShortcutBrandIconKey(shortcut)
                val displayLabel = RemoteI18n.localizedTvShortcutLabel(shortcut, lang)
                val isDragging = draggingId == shortcut.id
                var dragAccum by remember { mutableFloatStateOf(0f) }

                Box(
                    modifier = Modifier
                        .zIndex(if (isDragging) 10f else 1f)
                        .graphicsLayer {
                            rotationZ = if (isEditMode && !isDragging) jiggleAngle else 0f
                            scaleX = if (isDragging) 1.06f else 1f
                            scaleY = if (isDragging) 1.06f else 1f
                        }
                        .then(
                            if (isEditMode) {
                                Modifier.pointerInput(shortcut.id) {
                                    detectHorizontalDragGestures(
                                        onDragStart = {
                                            draggingId = shortcut.id
                                            dragAccum = 0f
                                        },
                                        onDragEnd = {
                                            draggingId = null
                                            dragAccum = 0f
                                        },
                                        onDragCancel = {
                                            draggingId = null
                                            dragAccum = 0f
                                        },
                                        onHorizontalDrag = { change, dragAmount ->
                                            change.consume()
                                            dragAccum += dragAmount
                                            val curIdx = latestList.indexOfFirst {
                                                it.id == shortcut.id
                                            }
                                            if (curIdx >= 0) {
                                                if (dragAccum > swapThresholdPx &&
                                                    curIdx < latestList.lastIndex
                                                ) {
                                                    latestOnReorder(curIdx, curIdx + 1)
                                                    dragAccum -= swapThresholdPx
                                                } else if (dragAccum < -swapThresholdPx &&
                                                    curIdx > 0
                                                ) {
                                                    latestOnReorder(curIdx, curIdx - 1)
                                                    dragAccum += swapThresholdPx
                                                }
                                            }
                                        },
                                    )
                                }
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    if (brandKey != null) {
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(
                                width = if (isDragging) 2.dp else 1.dp,
                                color = if (isDragging) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    Color.White.copy(alpha = 0.16f)
                                },
                            ),
                            modifier = Modifier
                                .width(88.dp)
                                .height(36.dp)
                                .clip(CircleShape)
                                .then(
                                    if (!isEditMode) {
                                        Modifier.combinedClickable(
                                            onClick = { onShortcutClick(shortcut) },
                                            onLongClick = { onShortcutLongClick(shortcut) },
                                        )
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            FullBleedBrandPill(
                                iconKey = brandKey,
                                label = displayLabel,
                                lang = lang,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = containerColor,
                            contentColor = contentColor,
                            border = if (isDragging) {
                                BorderStroke(2.dp, MaterialTheme.colorScheme.secondary)
                            } else {
                                null
                            },
                            modifier = Modifier
                                .height(36.dp)
                                .clip(CircleShape)
                                .then(
                                    if (!isEditMode) {
                                        Modifier.clickable { onShortcutClick(shortcut) }
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            ) {
                                Text(
                                    text = displayLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    if (isEditMode) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-5).dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDC2626))
                                .clickable { onRemoveAt(index) },
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "移除 $displayLabel",
                                tint = Color.White,
                                modifier = Modifier.size(11.dp),
                            )
                        }
                    }
                }
            }
        }
        ShortcutTailButtons(
            isEditMode = isEditMode,
            addContentDesc = addContentDesc,
            onAddClick = onAddClick,
            onToggleEdit = onToggleEdit,
        )
    }
}

@Composable
private fun CircularDpad(
    accentColor: Color,
    onAccentColor: Color,
    onUp: () -> Unit,
    onDown: () -> Unit,
    onLeft: () -> Unit,
    onRight: () -> Unit,
    onOk: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.size(236.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
        ) {
            DpadDirectionZone(
                icon = Icons.Outlined.KeyboardArrowUp,
                contentDescription = "上",
                onClick = onUp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(width = 96.dp, height = 68.dp),
            )
            DpadDirectionZone(
                icon = Icons.Outlined.KeyboardArrowDown,
                contentDescription = "下",
                onClick = onDown,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(width = 96.dp, height = 68.dp),
            )
            DpadDirectionZone(
                icon = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = "左",
                onClick = onLeft,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(width = 68.dp, height = 96.dp),
            )
            DpadDirectionZone(
                icon = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "右",
                onClick = onRight,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(width = 68.dp, height = 96.dp),
            )
            Surface(
                onClick = onOk,
                shape = CircleShape,
                color = accentColor,
                contentColor = onAccentColor,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(84.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "OK",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun DpadDirectionZone(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(34.dp),
        )
    }
}

@Composable
private fun VerticalRockerPill(
    label: String,
    onUp: () -> Unit,
    onDown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(onClick = onUp),
            ) {
                Text(
                    text = "＋",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(onClick = onDown),
            ) {
                Text(
                    text = "－",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
