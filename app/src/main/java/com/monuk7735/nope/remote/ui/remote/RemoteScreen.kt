package com.monuk7735.nope.remote.ui.remote

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Input
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monuk7735.nope.remote.HomeActivity
import com.monuk7735.nope.remote.SettingsActivity
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient.ConnectionState
import com.monuk7735.nope.remote.infrared.RemoteKey
import com.monuk7735.nope.remote.integrated.LocalAppLang
import com.monuk7735.nope.remote.integrated.RemoteI18n
import com.monuk7735.nope.remote.integrated.ResolvedLang
import com.monuk7735.nope.remote.integrated.TransportMode
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.AppLogo
import com.monuk7735.nope.remote.ui.components.KeySurface
import com.monuk7735.nope.remote.ui.components.PlayPauseIcon
import com.monuk7735.nope.remote.ui.components.PrimaryButton
import com.monuk7735.nope.remote.ui.components.QuietButton
import com.monuk7735.nope.remote.ui.components.StripedPanel
import com.monuk7735.nope.remote.ui.components.isShortScreen
import com.monuk7735.nope.remote.viewmodels.DeviceRole
import com.monuk7735.nope.remote.viewmodels.MessageAction
import com.monuk7735.nope.remote.viewmodels.RemoteViewModel
import com.monuk7735.nope.remote.viewmodels.ShortcutRow
import com.monuk7735.nope.remote.viewmodels.UiMessage
import com.monuk7735.nope.remote.viewmodels.supportsIr
import com.monuk7735.nope.remote.viewmodels.usesWifi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/** Everything that opens on top of the remote. */
private enum class Overlay { DEVICE, KEYS, POWER, INPUTS, ADD_SHORTCUT, LIVE_TV }

private const val MESSAGE_MS = 2_400L
private const val MESSAGE_WITH_ACTION_MS = 5_000L

@Composable
fun RemoteScreen(viewModel: RemoteViewModel) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val role by viewModel.role.collectAsStateWithLifecycle()
    val boxState by viewModel.connectionState(DeviceRole.BOX).collectAsStateWithLifecycle()
    val tvState by viewModel.connectionState(DeviceRole.TV).collectAsStateWithLifecycle()
    val pairing by viewModel.pairingState.collectAsStateWithLifecycle()
    val isSearchOpen by viewModel.isSearchOpen.collectAsStateWithLifecycle()

    val state = if (role == DeviceRole.BOX) boxState else tvState
    val status = linkStatus(settings, role, state)
    val usesApps = role == DeviceRole.BOX || settings.usesWifi(role)

    var overlay by rememberSaveable { mutableStateOf<Overlay?>(null) }
    var overlayRole by rememberSaveable { mutableStateOf(DeviceRole.BOX) }
    var detailsId by rememberSaveable { mutableStateOf<String?>(null) }
    var isEditing by rememberSaveable(role, usesApps) { mutableStateOf(false) }

    fun openDevice(device: DeviceRole) {
        overlayRole = device
        overlay = Overlay.DEVICE
    }

    fun onAction(action: MessageAction, device: DeviceRole) {
        when (action) {
            MessageAction.SET_UP -> openDevice(device)
            MessageAction.PAIR -> viewModel.startPairing(device)
            MessageAction.RECONNECT -> viewModel.reconnect(device)
        }
    }

    val requestedDevice by viewModel.requestedDevice.collectAsStateWithLifecycle()
    LaunchedEffect(requestedDevice) {
        requestedDevice?.let(::openDevice)
        viewModel.requestDevice(null)
    }

    var message by remember { mutableStateOf<UiMessage?>(null) }
    LaunchedEffect(viewModel) {
        viewModel.messages.collectLatest {
            message = it
            delay(if (it.action == null) MESSAGE_MS else MESSAGE_WITH_ACTION_MS)
            message = null
        }
    }
    BackHandler(isEditing) { isEditing = false }

    val startVoice = rememberVoiceInput(viewModel)
    val accent by animateColorAsState(
        if (role == DeviceRole.BOX) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.tertiary
        },
        label = "accent",
    )
    val onAccent = if (role == DeviceRole.BOX) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onTertiary
    }

    val top: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 10.dp, top = 6.dp),
        ) {
            AppLogo(42.dp)
            DeviceTitle(
                settings,
                role,
                state,
                onClick = { openDevice(role) },
                modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
            )
            linkAction(status, state)?.let { action ->
                LinkActionButton(action) { onAction(action, role) }
            }
            TransportToggle(settings, role, { viewModel.setTransport(role, it) })
            IconButton(
                onClick = {
                    context.startActivity(Intent(context, SettingsActivity::class.java))
                },
            ) { Icon(Icons.Rounded.Settings, Str.settings()) }
        }
        DeviceSwitch(
            role,
            accent,
            onAccent,
            viewModel::switchTo,
            Modifier.padding(horizontal = 20.dp),
        )
        MessageSlot(message, onAction = { shown ->
            message = null
            shown.action?.let { onAction(it, shown.role) }
        }) {
            Shortcuts(
                viewModel = viewModel,
                role = role,
                usesApps = usesApps,
                isEditing = isEditing,
                onDetails = { id ->
                    if (settings.shortcuts.any { it.id == id && it.isLiveTv } &&
                        role == DeviceRole.BOX
                    ) {
                        overlay = Overlay.LIVE_TV
                    } else {
                        detailsId = id
                    }
                },
                onAdd = { overlay = Overlay.ADD_SHORTCUT },
                onToggleEditing = { isEditing = !isEditing },
            )
        }
    }

    val navigation: @Composable (Dp) -> Unit = { diameter ->
        if (status == LinkStatus.NO_ADDRESS) {
            SetupPanel(
                role = role,
                canUseInfrared = settings.supportsIr(role) && viewModel.hasIrEmitter,
                onSetUp = { openDevice(role) },
                onUseInfrared = { viewModel.setTransport(role, TransportMode.IR) },
            )
        } else {
            Navigation(
                viewModel = viewModel,
                diameter = diameter,
                accent = accent,
                onAccent = onAccent,
                onPowerMenu = { overlay = Overlay.POWER },
            )
        }
    }

    val bottom: @Composable (Dp) -> Unit = { rockerHeight ->
        Rockers(viewModel, usesApps, rockerHeight, Modifier.padding(horizontal = 20.dp))
        ActionBar(Modifier.padding(horizontal = 20.dp)) {
            if (usesApps) {
                ActionKey(
                    Icons.Rounded.Mic,
                    Str.voice(),
                    startVoice,
                    color = accent,
                    contentColor = onAccent,
                )
                ActionKey(Icons.Rounded.Keyboard, Str.typeText(), { viewModel.openSearch() })
            } else {
                ActionKey(
                    Icons.AutoMirrored.Rounded.Input,
                    Str.input(),
                    { overlay = Overlay.INPUTS },
                    color = accent,
                    contentColor = onAccent,
                )
                ActionKey(Icons.Rounded.Close, Str.exit(), { viewModel.press(RemoteKey.EXIT) })
            }
            ActionKey(Icons.Rounded.Apps, Str.moreKeys(), { overlay = Overlay.KEYS })
        }
    }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        // Without the keyboard: it only serves sheets and dialogs, and must not resize the remote.
        val insets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
        BoxWithConstraints(Modifier.windowInsetsPadding(insets)) {
            if (maxWidth > maxHeight) {
                WideLayout(maxHeight, top, navigation, bottom)
            } else {
                TallLayout(maxWidth, maxHeight, top, navigation, bottom)
            }
        }
    }

    when (overlay) {
        Overlay.DEVICE -> DeviceSheet(viewModel, overlayRole, onDismiss = { overlay = null })
        Overlay.KEYS -> KeysSheet(
            viewModel = viewModel,
            onOpenLibrary = {
                overlay = null
                context.startActivity(Intent(context, HomeActivity::class.java))
            },
            onDismiss = { overlay = null },
        )
        Overlay.POWER -> PowerSheet(viewModel, onDismiss = { overlay = null })
        Overlay.INPUTS -> InputSheet(viewModel, onDismiss = { overlay = null })
        Overlay.ADD_SHORTCUT -> if (usesApps) {
            AddAppSheet(
                viewModel,
                if (role == DeviceRole.BOX) ShortcutRow.BOX_APPS else ShortcutRow.TV_APPS,
                onDismiss = { overlay = null },
            )
        } else {
            AddKeySheet(viewModel, onDismiss = { overlay = null })
        }
        Overlay.LIVE_TV -> LiveTvSheet(viewModel, onDismiss = { overlay = null })
        null -> Unit
    }
    detailsId?.let { id ->
        ShortcutDetails(viewModel, role, usesApps, id, onDismiss = { detailsId = null })
    }
    if (isSearchOpen) SearchSheet(viewModel, startVoice)
    pairing?.let {
        PairingDialog(
            it,
            onSubmit = viewModel::submitPin,
            onRetry = viewModel::retryPairing,
            onDismiss = viewModel::cancelPairing,
        )
    }
}

private val ROCKER_HEIGHT = 132.dp
private val COMPACT_ROCKER_HEIGHT = 98.dp
private val MIN_ROCKER_HEIGHT = 78.dp

/** Header, device switch, shortcuts and action bar of [WideLayout] together. */
private val WIDE_OTHER_ROWS = 206.dp

/** Phones. The D-pad takes the space that is left; small screens use tighter spacing. */
@Composable
private fun TallLayout(
    width: Dp,
    height: Dp,
    top: @Composable () -> Unit,
    navigation: @Composable (Dp) -> Unit,
    bottom: @Composable (rockerHeight: Dp) -> Unit,
) {
    val isCompact = height < 660.dp
    val fits = height >= 580.dp
    val spacing = if (isCompact) 8.dp else 14.dp
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing),
        modifier = Modifier
            .fillMaxSize()
            .then(if (fits) Modifier else Modifier.verticalScroll(rememberScrollState()))
            .padding(bottom = spacing),
    ) {
        top()
        BoxWithConstraints(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fits) Modifier.weight(1f) else Modifier.height(270.dp)),
        ) { navigation(min(min(maxHeight, width * 0.74f), 330.dp)) }
        bottom(if (isCompact) COMPACT_ROCKER_HEIGHT else ROCKER_HEIGHT)
    }
}

/** Tablets and landscape: the D-pad on the right, everything else on the left. */
@Composable
private fun WideLayout(
    height: Dp,
    top: @Composable () -> Unit,
    navigation: @Composable (Dp) -> Unit,
    bottom: @Composable (rockerHeight: Dp) -> Unit,
) {
    val isCompact = height < 480.dp
    val spacing = if (isCompact) 8.dp else 14.dp
    // What the other rows leave. Everything should be in reach without scrolling.
    val rockerHeight = (height - WIDE_OTHER_ROWS - spacing * 5)
        .coerceIn(MIN_ROCKER_HEIGHT, ROCKER_HEIGHT)
    Row(Modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(bottom = spacing),
        ) {
            top()
            bottom(rockerHeight)
        }
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
            navigation(min(height * 0.86f, 380.dp))
        }
    }
}

/** The step that gets a device back, or null while there is nothing to do. */
private fun linkAction(status: LinkStatus, state: ConnectionState): MessageAction? = when {
    status == LinkStatus.NEEDS_PAIRING -> MessageAction.PAIR
    status != LinkStatus.OFFLINE -> null
    state is ConnectionState.Error && Str.isIdentityError(state.reason) -> MessageAction.PAIR
    else -> MessageAction.RECONNECT
}

@Composable
private fun Shortcuts(
    viewModel: RemoteViewModel,
    role: DeviceRole,
    usesApps: Boolean,
    isEditing: Boolean,
    onDetails: (String) -> Unit,
    onAdd: () -> Unit,
    onToggleEditing: () -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val row = when {
        role == DeviceRole.BOX -> ShortcutRow.BOX_APPS
        usesApps -> ShortcutRow.TV_APPS
        else -> ShortcutRow.TV_KEYS
    }
    val tiles = when (row) {
        ShortcutRow.BOX_APPS -> settings.shortcuts.map { it.toTile() }
        ShortcutRow.TV_APPS -> settings.tvSmartShortcuts.map { it.toTile() }
        ShortcutRow.TV_KEYS -> settings.tvShortcuts.map { it.toTile() }
    }
    ShortcutBar(
        tiles = tiles,
        isEditing = isEditing,
        onOpen = { id ->
            when (row) {
                ShortcutRow.BOX_APPS ->
                    settings.shortcuts.find { it.id == id }?.let(viewModel::launchBoxShortcut)
                ShortcutRow.TV_APPS ->
                    settings.tvSmartShortcuts.find { it.id == id }?.let(viewModel::launchTvShortcut)
                ShortcutRow.TV_KEYS ->
                    settings.tvShortcuts.find { it.id == id }?.let(viewModel::launchTvKeyShortcut)
            }
        },
        onDetails = onDetails,
        onMove = { from, to -> viewModel.moveShortcut(row, from, to) },
        onRemove = { viewModel.removeShortcut(row, it) },
        onAdd = onAdd,
        onToggleEditing = onToggleEditing,
    )
}

/** The disc with the four keys that belong to it, one in each corner. */
@Composable
private fun Navigation(
    viewModel: RemoteViewModel,
    diameter: Dp,
    accent: Color,
    onAccent: Color,
    onPowerMenu: () -> Unit,
) {
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()
    val role by viewModel.role.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .widthIn(max = 440.dp)
            .fillMaxWidth()
            .height(diameter)
            .padding(horizontal = 20.dp),
    ) {
        Dpad(diameter, accent, onAccent, viewModel.signals, viewModel::press)
        CornerKey(
            Icons.Rounded.PowerSettingsNew,
            Str.power(),
            onClick = { viewModel.press(RemoteKey.POWER) },
            onLongClick = onPowerMenu,
            onLongClickLabel = Str.powerMenu(),
            color = colors.errorContainer,
            contentColor = colors.onErrorContainer,
            tag = if (role == DeviceRole.BOX) Str.boxTag() else Str.tvTag(),
            modifier = Modifier.align(Alignment.TopEnd),
        )
        CornerKey(
            if (isMuted) {
                Icons.AutoMirrored.Rounded.VolumeUp
            } else {
                Icons.AutoMirrored.Rounded.VolumeOff
            },
            if (isMuted) Str.unmute() else Str.mute(),
            onClick = { viewModel.press(RemoteKey.MUTE) },
            color = if (isMuted) accent else colors.surfaceContainer,
            contentColor = if (isMuted) onAccent else colors.onSurface,
            modifier = Modifier.align(Alignment.TopStart),
        )
        CornerKey(
            Icons.AutoMirrored.Rounded.ArrowBack,
            Str.back(),
            onClick = { viewModel.press(RemoteKey.BACK) },
            modifier = Modifier.align(Alignment.BottomEnd),
        )
        CornerKey(
            Icons.Rounded.Home,
            Str.home(),
            onClick = { viewModel.press(RemoteKey.HOME) },
            modifier = Modifier.align(Alignment.BottomStart),
        )
    }
}

/** Takes the place of the D-pad until there is a device it could control. */
@Composable
private fun SetupPanel(
    role: DeviceRole,
    canUseInfrared: Boolean,
    onSetUp: () -> Unit,
    onUseInfrared: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 440.dp)
            .padding(horizontal = 20.dp)
            .fillMaxHeight(),
    ) {
        StripedPanel(Modifier.fillMaxSize()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()),
            ) {
                Text(
                    if (role == DeviceRole.BOX) Str.setupBoxTitle() else Str.setupTvTitle(),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Text(
                    Str.setupText(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                PrimaryButton(Str.findDevice(), onSetUp, icon = Icons.Rounded.Search)
                if (canUseInfrared) QuietButton(Str.useInfrared(), onUseInfrared)
            }
        }
    }
}

@Composable
private fun Rockers(
    viewModel: RemoteViewModel,
    hasMediaKeys: Boolean,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val volumeTarget by viewModel.volumeTarget.collectAsStateWithLifecycle()
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth().height(height),
    ) {
        Rocker(
            Str.channelUp(),
            Str.channelDown(),
            onUp = { viewModel.press(RemoteKey.CHANNEL_UP, it) },
            onDown = { viewModel.press(RemoteKey.CHANNEL_DOWN, it) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
        ) { Text(Str.channel(), style = MaterialTheme.typography.labelMedium, color = muted) }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1.25f).fillMaxHeight(),
        ) {
            KeySurface(
                Str.menu(),
                onPress = { isRepeat -> if (!isRepeat) viewModel.press(RemoteKey.MENU) },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { IconLabel(Icons.Rounded.Menu, Str.menu()) }
            val second = if (hasMediaKeys) RemoteKey.PLAY_PAUSE else RemoteKey.INFO
            KeySurface(
                if (hasMediaKeys) Str.playPause() else RemoteI18n.keyLabel(second)(),
                onPress = { isRepeat -> if (!isRepeat) viewModel.press(second) },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                if (hasMediaKeys) {
                    Icon(PlayPauseIcon, null, Modifier.size(28.dp))
                } else {
                    IconLabel(Icons.Rounded.Info, RemoteI18n.keyLabel(second)())
                }
            }
        }

        Rocker(
            Str.volumeUp(),
            Str.volumeDown(),
            onUp = { viewModel.press(RemoteKey.VOLUME_UP, it) },
            onDown = { viewModel.press(RemoteKey.VOLUME_DOWN, it) },
            modifier = Modifier.weight(1f).fillMaxHeight(),
        ) {
            val icon: @Composable () -> Unit = {
                Icon(
                    Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = muted,
                    modifier = Modifier.size(18.dp),
                )
            }
            val target: @Composable () -> Unit = {
                Text(
                    if (volumeTarget == DeviceRole.BOX) Str.box() else Str.tv(),
                    style = MaterialTheme.typography.labelMedium,
                    color = muted,
                    maxLines = 1,
                )
            }
            if (isShortScreen()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    icon()
                    target()
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    icon()
                    target()
                }
            }
        }
    }
}

@Composable
private fun ActionBar(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth().height(if (isShortScreen()) 50.dp else 58.dp),
        content = content,
    )
}

@Composable
private fun RowScope.ActionKey(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = color,
        contentColor = contentColor,
        modifier = Modifier.weight(1f).fillMaxHeight(),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { IconLabel(icon, label) }
    }
}

/** Opens the phone's own speech recognition, which needs no microphone permission here. */
@Composable
private fun rememberVoiceInput(viewModel: RemoteViewModel): () -> Unit {
    val lang = LocalAppLang.current
    val prompt = Str.voicePrompt()
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.let(viewModel::onSpoken)
        }
    }
    return remember(viewModel, lang, prompt, launcher) {
        {
            if (viewModel.canUseVoice()) {
                val locale = when (lang) {
                    ResolvedLang.ZH_TW -> "zh-TW"
                    ResolvedLang.ZH_CN -> "zh-CN"
                    ResolvedLang.EN -> "en-US"
                }
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                    )
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale)
                    .putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
                try {
                    launcher.launch(intent)
                } catch (_: ActivityNotFoundException) {
                    viewModel.onVoiceUnavailable()
                }
            }
        }
    }
}
