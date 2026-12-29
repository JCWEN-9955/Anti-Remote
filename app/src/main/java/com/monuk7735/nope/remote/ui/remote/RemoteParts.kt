package com.monuk7735.nope.remote.ui.remote

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SettingsInputHdmi
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient.ConnectionState
import com.monuk7735.nope.remote.integrated.IntegratedRemoteSettings
import com.monuk7735.nope.remote.integrated.L
import com.monuk7735.nope.remote.integrated.TransportMode
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.StableSize
import com.monuk7735.nope.remote.ui.components.compositeOverSafe
import com.monuk7735.nope.remote.ui.components.isShortScreen
import com.monuk7735.nope.remote.ui.components.pressScale
import com.monuk7735.nope.remote.ui.components.repeatingPress
import com.monuk7735.nope.remote.ui.theme.LocalSignalColors
import com.monuk7735.nope.remote.viewmodels.DeviceRole
import com.monuk7735.nope.remote.viewmodels.MessageAction
import com.monuk7735.nope.remote.viewmodels.UiMessage
import com.monuk7735.nope.remote.viewmodels.deviceName
import com.monuk7735.nope.remote.viewmodels.host
import com.monuk7735.nope.remote.viewmodels.supportsIr
import com.monuk7735.nope.remote.viewmodels.supportsWifi
import com.monuk7735.nope.remote.viewmodels.usesWifi
import kotlin.math.roundToInt

/** What the connection of a device looks like to the user. */
enum class LinkStatus(val label: L) {
    INFRARED(Str.statusInfrared),
    NO_ADDRESS(Str.statusNotSetUp),
    CONNECTED(Str.statusConnected),
    CONNECTING(Str.statusConnecting),
    NEEDS_PAIRING(Str.statusNeedsPairing),
    OFFLINE(Str.statusOffline),
}

fun linkStatus(
    settings: IntegratedRemoteSettings,
    device: DeviceRole,
    state: ConnectionState,
): LinkStatus = when {
    !settings.usesWifi(device) -> LinkStatus.INFRARED
    settings.host(device).isBlank() -> LinkStatus.NO_ADDRESS
    else -> when (state) {
        ConnectionState.Connected -> LinkStatus.CONNECTED
        ConnectionState.Connecting -> LinkStatus.CONNECTING
        ConnectionState.NeedsPairing -> LinkStatus.NEEDS_PAIRING
        ConnectionState.Disconnected, is ConnectionState.Error -> LinkStatus.OFFLINE
    }
}

@Composable
fun StatusLine(status: LinkStatus, modifier: Modifier = Modifier) {
    val signal = LocalSignalColors.current
    val color = when (status) {
        LinkStatus.CONNECTED, LinkStatus.INFRARED -> signal.connected
        LinkStatus.CONNECTING -> MaterialTheme.colorScheme.onSurfaceVariant
        LinkStatus.NO_ADDRESS, LinkStatus.NEEDS_PAIRING -> signal.attention
        LinkStatus.OFFLINE -> MaterialTheme.colorScheme.error
    }
    Row(
        modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        if (status == LinkStatus.CONNECTING) {
            CircularProgressIndicator(Modifier.size(10.dp), color = color, strokeWidth = 1.5.dp)
        } else {
            Box(Modifier.size(8.dp).background(color, CircleShape))
        }
        Text(
            status.label(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

/** Name and state of the active device. Opens its settings. */
@Composable
fun DeviceTitle(
    settings: IntegratedRemoteSettings,
    role: DeviceRole,
    state: ConnectionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Chinese lines are taller than Latin ones. Room for both keeps everything below in place
    // when the name or the language changes.
    StableSize(
        reserve = {
            Column {
                Text(BOTH_SCRIPTS, style = MaterialTheme.typography.titleLarge)
                Text(BOTH_SCRIPTS, style = MaterialTheme.typography.bodySmall)
            }
        },
        alignment = Alignment.CenterStart,
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .clickable(role = Role.Button, onClickLabel = Str.deviceSettings(), onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    // The Chinese brand names repeat themselves in brackets, too long for here.
                    settings.deviceName(role)().substringBefore('（').trim(),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Icon(
                    Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
            StatusLine(linkStatus(settings, role, state))
        }
    }
}

private const val BOTH_SCRIPTS = "Ag\u570B"

/** Solves a connection problem with one tap. Sits in the header, where it moves no key. */
@Composable
fun LinkActionButton(action: MessageAction, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    FilledTonalIconButton(
        onClick = onClick,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = colors.errorContainer,
            contentColor = colors.onErrorContainer,
        ),
    ) {
        Icon(
            if (action == MessageAction.PAIR) Icons.Rounded.Key else Icons.Rounded.Refresh,
            action.label(),
            modifier = Modifier.size(21.dp),
        )
    }
}

/** Wi-Fi or infrared. Only shown for devices that understand both. */
@Composable
fun TransportToggle(
    settings: IntegratedRemoteSettings,
    role: DeviceRole,
    onSelect: (TransportMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!settings.supportsWifi(role) || !settings.supportsIr(role)) return
    val isWifi = settings.usesWifi(role)
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier,
    ) {
        Row(Modifier.padding(3.dp)) {
            TransportOption(Icons.Rounded.Wifi, Str.controlByWifi(), isWifi) {
                onSelect(TransportMode.WIFI)
            }
            TransportOption(Icons.Rounded.SettingsRemote, Str.controlByIr(), !isWifi) {
                onSelect(TransportMode.IR)
            }
        }
    }
}

@Composable
private fun TransportOption(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val background by animateColorAsState(
        if (isSelected) colors.surfaceContainerHighest else Color.Transparent,
        label = "transport",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(width = 42.dp, height = 36.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { selected = isSelected },
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (isSelected) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(19.dp),
        )
    }
}

/** Tap switches and changes the TV input. A long press only switches. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DeviceSwitch(
    role: DeviceRole,
    accent: Color,
    onAccent: Color,
    onSwitch: (DeviceRole, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth().height(if (isShortScreen()) 48.dp else 54.dp),
    ) {
        BoxWithConstraints(Modifier.padding(4.dp)) {
            val position by animateFloatAsState(
                if (role == DeviceRole.BOX) 0f else 1f,
                spring(dampingRatio = 0.8f, stiffness = 420f),
                label = "deviceSwitch",
            )
            val half = constraints.maxWidth / 2f
            Box(
                Modifier
                    .offset { IntOffset((half * position).roundToInt(), 0) }
                    .width(maxWidth / 2)
                    .fillMaxHeight()
                    .background(accent, CircleShape),
            )
            Row(Modifier.fillMaxSize()) {
                for (device in DeviceRole.entries) {
                    val isSelected = device == role
                    val color by animateColorAsState(
                        if (isSelected) onAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "deviceLabel",
                    )
                    Row(
                        horizontalArrangement =
                        Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .combinedClickable(
                                role = Role.Tab,
                                onLongClickLabel = Str.switchOnly(),
                                onLongClick = { onSwitch(device, false) },
                                onClick = { onSwitch(device, true) },
                            )
                            .semantics { selected = isSelected },
                    ) {
                        Icon(
                            if (device == DeviceRole.BOX) {
                                Icons.Rounded.SettingsInputHdmi
                            } else {
                                Icons.Rounded.Tv
                            },
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            if (device == DeviceRole.BOX) Str.box() else Str.tv(),
                            color = color,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/** A round key at a corner of the D-pad. The small [tag] tells which device it is for. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CornerKey(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    tag: String? = null,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val background by animateColorAsState(
        if (isPressed) contentColor.copy(alpha = 0.18f).compositeOverSafe(color) else color,
        label = "corner",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(58.dp)
            .pressScale(isPressed, pressed = 0.9f)
            .clip(CircleShape)
            .background(background)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onLongClick = onLongClick,
                onLongClickLabel = onLongClickLabel,
                onClick = onClick,
            ),
    ) {
        Icon(icon, label, tint = contentColor, modifier = Modifier.size(25.dp))
        if (tag != null) {
            Text(
                tag,
                color = contentColor,
                fontSize = 9.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp),
            )
        }
    }
}

/** Plus and minus in one tall key. Both repeat while held. */
@Composable
fun Rocker(
    upLabel: String,
    downLabel: String,
    onUp: (Boolean) -> Unit,
    onDown: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    center: @Composable () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(Modifier.fillMaxSize()) {
                RockerHalf(
                    Icons.Rounded.Add,
                    upLabel,
                    Alignment.TopCenter,
                    onUp,
                    Modifier.weight(1f),
                )
                RockerHalf(
                    Icons.Rounded.Remove,
                    downLabel,
                    Alignment.BottomCenter,
                    onDown,
                    Modifier.weight(1f),
                )
            }
            center()
        }
    }
}

@Composable
private fun RockerHalf(
    icon: ImageVector,
    label: String,
    alignment: Alignment,
    onPress: (Boolean) -> Unit,
    modifier: Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val overlay by animateColorAsState(
        MaterialTheme.colorScheme.onSurface.copy(alpha = if (isPressed) 0.14f else 0f),
        label = "rocker",
    )
    Box(
        contentAlignment = alignment,
        modifier = modifier
            .fillMaxWidth()
            .background(overlay)
            .repeatingPress(label, interaction, onPress)
            .padding(vertical = if (isShortScreen()) 7.dp else 15.dp),
    ) { Icon(icon, null, modifier = Modifier.size(26.dp)) }
}

/** Explains a problem and offers the one step that solves it. */
@Composable
fun NoticeBar(
    text: String,
    actionLabel: String?,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    Surface(
        shape = CircleShape,
        color = color,
        modifier = modifier.fillMaxWidth().height(48.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(start = 18.dp, end = 6.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                // The bar keeps its height, so large text gets a single line.
                maxLines = if (LocalDensity.current.fontScale > 1.15f) 1 else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (actionLabel != null) {
                TextButton(onClick = onAction) { Text(actionLabel) }
            }
        }
    }
}

@Composable
fun MessageAction.label(): String = when (this) {
    MessageAction.SET_UP -> Str.setUp()
    MessageAction.PAIR -> Str.pair()
    MessageAction.RECONNECT -> Str.reconnect()
}

/** Shows [message] in place of [content] for a moment, so the keys below never move. */
@Composable
fun MessageSlot(
    message: UiMessage?,
    onAction: (UiMessage) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedContent(message, modifier.height(52.dp), label = "message") { current ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
            if (current == null) {
                content()
            } else {
                NoticeBar(
                    current.text,
                    current.action?.label(),
                    { onAction(current) },
                    Modifier.padding(horizontal = 20.dp),
                )
            }
        }
    }
}

/** Text of a key that has an icon next to it. */
@Composable
fun IconLabel(icon: ImageVector, text: String, contentDescription: String? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 8.dp).semantics {
            if (contentDescription != null) this.contentDescription = contentDescription
        },
    ) {
        Icon(icon, null, modifier = Modifier.size(21.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
