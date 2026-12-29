package com.monuk7735.nope.remote.ui.library

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage.RemoteKeyCode
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient.ConnectionState
import com.monuk7735.nope.remote.integrated.LocalAppLang
import com.monuk7735.nope.remote.models.database.SavedTvDeviceDBModel
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.AppSheet
import com.monuk7735.nope.remote.ui.components.ConfirmDialog
import com.monuk7735.nope.remote.ui.components.EmptyState
import com.monuk7735.nope.remote.ui.components.KeySurface
import com.monuk7735.nope.remote.ui.components.PrimaryButton
import com.monuk7735.nope.remote.ui.components.QuietButton
import com.monuk7735.nope.remote.ui.components.ScreenScaffold
import com.monuk7735.nope.remote.ui.components.isShortScreen
import com.monuk7735.nope.remote.ui.remote.PairingDialog
import com.monuk7735.nope.remote.ui.remote.Rocker
import com.monuk7735.nope.remote.ui.remote.SheetTextField
import com.monuk7735.nope.remote.viewmodels.AndroidTvViewModel
import kotlin.math.abs

@Composable
fun AndroidTvScreen(viewModel: AndroidTvViewModel, onClose: () -> Unit) {
    val device by viewModel.device.collectAsStateWithLifecycle()
    val state by viewModel.connectionState.collectAsStateWithLifecycle()
    val pairing by viewModel.pairingState.collectAsStateWithLifecycle()
    val preferences by viewModel.keyPreferences.collectAsStateWithLifecycle()
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var isTyping by rememberSaveable { mutableStateOf(false) }
    var usesTouchpad by rememberSaveable(preferences.androidTvDpadMode) {
        mutableStateOf(preferences.androidTvDpadMode == 1)
    }

    /** Stays true during short interruptions, so the keys do not disappear while reconnecting. */
    var wasConnected by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state) {
        if (state is ConnectionState.Connected) wasConnected = true
        if (state is ConnectionState.NeedsPairing || state is ConnectionState.Error) {
            wasConnected = false
        }
    }

    if (isEditing) {
        TvLayoutEditor(
            device,
            onSave = {
                viewModel.saveLayout(it)
                isEditing = false
            },
            onDiscard = { isEditing = false },
        )
        return
    }

    ScreenScaffold(
        title = device.name,
        onBack = onClose,
        usesRail = true,
        actions = {
            if (state is ConnectionState.Connecting) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    modifier = Modifier.padding(12.dp).height(20.dp),
                )
            }
            IconButton({ isTyping = true }, enabled = state is ConnectionState.Connected) {
                Icon(Icons.Rounded.Keyboard, Str.typeText())
            }
            IconButton({ isEditing = true }, enabled = !usesTouchpad) {
                Icon(Icons.Rounded.Edit, Str.editLayout())
            }
            IconButton({ usesTouchpad = !usesTouchpad }) {
                Icon(
                    if (usesTouchpad) Icons.Rounded.GridOn else Icons.Rounded.TouchApp,
                    if (usesTouchpad) Str.showKeys() else Str.showTouchpad(),
                )
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding).navigationBarsPadding().padding(8.dp)) {
            val current = state
            when {
                !wasConnected -> ConnectionProblem(
                    current,
                    onRetry = viewModel::connect,
                    onPair = viewModel::startPairing,
                )
                usesTouchpad -> TouchpadRemote(viewModel::press)
                else -> TvKeyGrid(device, preferences.textButtonsOnly, viewModel::press) {
                    isTyping = true
                }
            }
        }
    }

    pairing?.let {
        PairingDialog(
            it,
            viewModel::submitPin,
            viewModel::retryPairing,
            viewModel::cancelPairing,
        )
    }
    if (isTyping) TypingSheet(viewModel::type) { isTyping = false }
}

@Composable
private fun ConnectionProblem(state: ConnectionState, onRetry: () -> Unit, onPair: () -> Unit) {
    when (state) {
        ConnectionState.Connecting, ConnectionState.Connected ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        ConnectionState.NeedsPairing ->
            EmptyState(Icons.Rounded.Key, Str.notPaired(), Str.pairText()) {
                PrimaryButton(Str.pair(), onPair)
            }
        is ConnectionState.Error -> EmptyState(
            Icons.Rounded.Tv,
            Str.offline(),
            Str.connectionError(state.reason)(),
        ) {
            if (!Str.isIdentityError(state.reason)) PrimaryButton(Str.tryAgain(), onRetry)
            QuietButton(Str.pairAgain(), onPair)
        }
        ConnectionState.Disconnected ->
            EmptyState(Icons.Rounded.Tv, Str.offline(), Str.offlineText()) {
                PrimaryButton(Str.connect(), onRetry)
            }
    }
}

@Composable
private fun TvKeyGrid(
    device: SavedTvDeviceDBModel,
    textOnly: Boolean,
    onPress: (RemoteKeyCode, Boolean) -> Unit,
    onType: () -> Unit,
) {
    val lang = LocalAppLang.current
    val buttons = remember(device) { device.allButtons.associateBy { it.id } }
    KeyGrid(
        keys = remember(device, lang) { device.allButtons.map { it.toGridKey(lang) } },
        layout = remember(device) { device.gridLayout() },
        onPress = { id, isRepeat ->
            val button = buttons[id]
            when {
                button == null -> Unit
                button.isKeyboardAction() -> if (!isRepeat) onType()
                else -> button.getRemoteKeyCode()?.let { onPress(it, isRepeat) }
            }
        },
        textOnly = textOnly,
    )
}

@Composable
private fun TvLayoutEditor(
    device: SavedTvDeviceDBModel,
    onSave: (SavedTvDeviceDBModel) -> Unit,
    onDiscard: () -> Unit,
) {
    val lang = LocalAppLang.current
    // The database may emit again while editing. Work on the version this session began with.
    val source = remember { device }
    val initial = remember { source.gridLayout() }
    var layout by remember { mutableStateOf(initial) }
    var isResizing by remember { mutableStateOf(false) }
    var isLeaving by remember { mutableStateOf(false) }
    fun leave() {
        if (layout != initial) isLeaving = true else onDiscard()
    }
    BackHandler { leave() }

    ScreenScaffold(
        title = Str.editLayout(),
        onBack = ::leave,
        usesRail = true,
        actions = {
            IconButton({ isResizing = true }) { Icon(Icons.Rounded.GridOn, Str.gridSize()) }
            IconButton({ onSave(source.withLayout(layout)) }) {
                Icon(Icons.Rounded.Check, Str.save())
            }
        },
    ) { padding ->
        KeyGridEditor(
            keys = remember(lang) { source.allButtons.map { it.toGridKey(lang) } },
            layout = layout,
            onChange = { layout = it },
            modifier = Modifier.padding(padding).navigationBarsPadding(),
        )
    }
    if (isResizing) GridSizeSheet(layout, { layout = it }) { isResizing = false }
    if (isLeaving) {
        ConfirmDialog(
            title = Str.discardTitle(),
            text = Str.discardText(),
            confirm = Str.discard(),
            onConfirm = onDiscard,
            onDismiss = { isLeaving = false },
        )
    }
}

@Composable
private fun TypingSheet(onSend: (String) -> Boolean, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    var hasFailed by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    AppSheet(Str.typeText(), onDismiss) {
        SheetTextField(
            text,
            { text = it },
            Str.textForTv(),
            isError = hasFailed,
            supportingText = if (hasFailed) Str.offline() else " ",
            modifier = Modifier.focusRequester(focus),
        )
        PrimaryButton(
            Str.typeOnTv(),
            { if (onSend(text)) onDismiss() else hasFailed = true },
            enabled = text.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun TouchpadRemote(onPress: (RemoteKeyCode, Boolean) -> Unit) {
    @Composable
    fun RowKey(icon: ImageVector, label: String, code: RemoteKeyCode, modifier: Modifier) =
        KeySurface(
            label,
            onPress = { isRepeat -> if (!isRepeat) onPress(code, false) },
            modifier = modifier.fillMaxHeight(),
        ) { Icon(icon, null) }

    val navigation: @Composable (Modifier) -> Unit = { size ->
        Row(size, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RowKey(
                Icons.AutoMirrored.Rounded.ArrowBack,
                Str.back(),
                RemoteKeyCode.KEYCODE_BACK,
                Modifier.weight(1f),
            )
            RowKey(Icons.Rounded.Home, Str.home(), RemoteKeyCode.KEYCODE_HOME, Modifier.weight(1f))
            RowKey(Icons.Rounded.Menu, Str.menu(), RemoteKeyCode.KEYCODE_MENU, Modifier.weight(1f))
        }
    }
    val volumeAndPower: @Composable (Modifier) -> Unit = { size ->
        Row(size, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Rocker(
                Str.volumeUp(),
                Str.volumeDown(),
                onUp = { onPress(RemoteKeyCode.KEYCODE_VOLUME_UP, it) },
                onDown = { onPress(RemoteKeyCode.KEYCODE_VOLUME_DOWN, it) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            ) { Text(Str.volume(), style = MaterialTheme.typography.labelMedium) }
            RowKey(
                Icons.Rounded.PowerSettingsNew,
                Str.power(),
                RemoteKeyCode.KEYCODE_POWER,
                Modifier.weight(1f),
            )
        }
    }
    val spacing = Arrangement.spacedBy(12.dp)
    if (isShortScreen()) {
        Row(Modifier.fillMaxSize().padding(8.dp), horizontalArrangement = spacing) {
            Touchpad(onPress, Modifier.weight(1.5f).fillMaxHeight())
            Column(Modifier.weight(1f), verticalArrangement = spacing) {
                volumeAndPower(Modifier.weight(1.6f))
                navigation(Modifier.weight(1f))
            }
        }
    } else {
        Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = spacing) {
            Touchpad(onPress, Modifier.weight(1f))
            navigation(Modifier.height(64.dp))
            volumeAndPower(Modifier.height(124.dp))
        }
    }
}

/** Swipe to move, keep going to move further, tap for OK. */
@Composable
private fun Touchpad(onPress: (RemoteKeyCode, Boolean) -> Unit, modifier: Modifier = Modifier) {
    val currentOnPress by rememberUpdatedState(onPress)
    var touch by remember { mutableStateOf<Offset?>(null) }
    val accent = MaterialTheme.colorScheme.primary
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .pointerInput(Unit) {
                val firstStep = 32.dp.toPx()
                val nextStep = 48.dp.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown()
                    var origin = down.position
                    var moves = 0
                    touch = down.position
                    try {
                        while (true) {
                            val change = awaitPointerEvent().changes
                                .firstOrNull { it.id == down.id } ?: break
                            change.consume()
                            if (!change.pressed) {
                                val distance = (change.position - down.position).getDistance()
                                if (moves == 0 && distance < viewConfiguration.touchSlop * 2) {
                                    currentOnPress(RemoteKeyCode.KEYCODE_DPAD_CENTER, false)
                                }
                                break
                            }
                            touch = change.position
                            val delta = change.position - origin
                            val threshold = if (moves == 0) firstStep else nextStep
                            if (maxOf(abs(delta.x), abs(delta.y)) >= threshold) {
                                currentOnPress(directionOf(delta), moves > 0)
                                origin = change.position
                                moves++
                            }
                        }
                    } finally {
                        touch = null
                    }
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            touch?.let {
                drawCircle(accent.copy(alpha = 0.14f), 38.dp.toPx(), it)
                drawCircle(accent.copy(alpha = 0.6f), 9.dp.toPx(), it)
            }
        }
        Text(
            Str.touchpadHint(),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun directionOf(delta: Offset): RemoteKeyCode = when {
    abs(delta.x) > abs(delta.y) ->
        if (delta.x > 0) RemoteKeyCode.KEYCODE_DPAD_RIGHT else RemoteKeyCode.KEYCODE_DPAD_LEFT
    delta.y > 0 -> RemoteKeyCode.KEYCODE_DPAD_DOWN
    else -> RemoteKeyCode.KEYCODE_DPAD_UP
}
