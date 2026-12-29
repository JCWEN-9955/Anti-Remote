package com.monuk7735.nope.remote.ui.remote

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monuk7735.nope.remote.HomeActivity
import com.monuk7735.nope.remote.androidtv.discovery.AndroidTvDiscoveryManager
import com.monuk7735.nope.remote.androidtv.discovery.DiscoveredTvDevice
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient.ConnectionState
import com.monuk7735.nope.remote.database.RemoteDatabase
import com.monuk7735.nope.remote.infrared.RemoteKey
import com.monuk7735.nope.remote.integrated.AppShortcutPresets
import com.monuk7735.nope.remote.integrated.BoxBrandPreset
import com.monuk7735.nope.remote.integrated.IntegratedRemoteSettings
import com.monuk7735.nope.remote.integrated.L
import com.monuk7735.nope.remote.integrated.TransportMode
import com.monuk7735.nope.remote.integrated.TvBrandPreset
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.AppSheet
import com.monuk7735.nope.remote.ui.components.ChoiceRow
import com.monuk7735.nope.remote.ui.components.NavigationRow
import com.monuk7735.nope.remote.ui.components.PrimaryButton
import com.monuk7735.nope.remote.ui.components.QuietButton
import com.monuk7735.nope.remote.ui.components.SectionTitle
import com.monuk7735.nope.remote.ui.components.SegmentedChoice
import com.monuk7735.nope.remote.ui.components.SettingsCard
import com.monuk7735.nope.remote.ui.components.StableSize
import com.monuk7735.nope.remote.ui.components.StableText
import com.monuk7735.nope.remote.viewmodels.DeviceRole
import com.monuk7735.nope.remote.viewmodels.RemoteViewModel
import com.monuk7735.nope.remote.viewmodels.builtInCodes
import com.monuk7735.nope.remote.viewmodels.deviceName
import com.monuk7735.nope.remote.viewmodels.host
import com.monuk7735.nope.remote.viewmodels.irRemoteId
import com.monuk7735.nope.remote.viewmodels.supportsIr
import com.monuk7735.nope.remote.viewmodels.supportsWifi
import com.monuk7735.nope.remote.viewmodels.usesWifi

private val HOST_FORMAT = Regex("^[A-Za-z0-9]([A-Za-z0-9.:-]*[A-Za-z0-9])?$")

/** Accepts IP addresses and host names. Whether something answers there shows when connecting. */
internal fun isPlausibleHost(input: String): Boolean {
    val host = input.trim()
    if (host.length > 253 || !HOST_FORMAT.matches(host)) return false
    val looksLikeIpv4 = host.all { it.isDigit() || it == '.' }
    if (!looksLikeIpv4) return true
    val parts = host.split('.')
    return parts.size == 4 && parts.all { part -> part.toIntOrNull()?.let { it <= 255 } == true }
}

fun IntegratedRemoteSettings.withHost(role: DeviceRole, host: String) = when (role) {
    DeviceRole.BOX -> copy(boxHost = host, boxTransport = TransportMode.WIFI)
    DeviceRole.TV -> copy(tvHost = host, tvTransport = TransportMode.WIFI)
}

/** Everything about one device: how it is reached, where it is, and what it is. */
@Composable
fun DeviceSheet(viewModel: RemoteViewModel, role: DeviceRole, onDismiss: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val state by viewModel.connectionState(role).collectAsStateWithLifecycle()

    // Setup is done as soon as the device answers, so get out of the way.
    val wasConnected = remember { state is ConnectionState.Connected }
    LaunchedEffect(state) {
        if (!wasConnected && state is ConnectionState.Connected) onDismiss()
    }

    val title = if (role == DeviceRole.BOX) Str.boxSetup() else Str.tvSetup()
    AppSheet(title, onDismiss, fillsHeight = true) {
        BrandPicker(settings, role) { viewModel.update(it) }

        if (settings.supportsWifi(role) && settings.supportsIr(role)) {
            SegmentedChoice(
                options = listOf(
                    TransportMode.WIFI to Str.controlByWifi(),
                    TransportMode.IR to Str.controlByIr(),
                ),
                selected = if (settings.usesWifi(role)) TransportMode.WIFI else TransportMode.IR,
                onSelect = { viewModel.setTransport(role, it) },
            )
        }

        if (settings.usesWifi(role)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                StatusLine(linkStatus(settings, role, state))
                Text(
                    settings.host(role),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val error = (state as? ConnectionState.Error)?.reason
            StableText(
                error?.let { Str.connectionError(it)() } ?: Str.setupText(),
                variants = Str.connectionErrors.map { it() } + Str.setupText(),
                style = MaterialTheme.typography.bodyMedium,
                color = if (error == null) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
            NearbyDevices(settings.host(role)) { device ->
                viewModel.update { current ->
                    val next = current.withHost(role, device.host)
                    if (role == DeviceRole.BOX) next.copy(boxName = device.name) else next
                }
            }
            ManualAddress(settings.host(role)) { host ->
                viewModel.update { it.withHost(role, host) }
                viewModel.reconnect(role)
            }
            QuietButton(
                Str.pairAgain(),
                onClick = {
                    onDismiss()
                    viewModel.startPairing(role)
                },
                icon = Icons.Rounded.Key,
                enabled = settings.host(role).isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            InfraredSource(settings, role) { id ->
                viewModel.update {
                    if (role == DeviceRole.BOX) {
                        it.copy(boxIrRemoteId = id)
                    } else {
                        it.copy(tvIrRemoteId = id)
                    }
                }
            }
        }

        if (role == DeviceRole.BOX) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(Str.boxPluggedInto())
                SegmentedChoice(
                    options = AppShortcutPresets.HDMI_INPUTS.mapIndexed { index, key ->
                        key.id to "HDMI ${index + 1}"
                    },
                    selected = settings.boxInputCodeId,
                    onSelect = { id -> viewModel.update { it.copy(boxInputCodeId = id) } },
                )
            }
        }
    }
}

@Composable
private fun BrandPicker(
    settings: IntegratedRemoteSettings,
    role: DeviceRole,
    onUpdate: ((IntegratedRemoteSettings) -> IntegratedRemoteSettings) -> Unit,
) {
    var isOpen by remember { mutableStateOf(false) }
    SettingsCard {
        NavigationRow(Str.brand(), { isOpen = true }, detail = settings.deviceName(role)())
    }
    if (!isOpen) return
    AppSheet(Str.brand(), { isOpen = false }, scrollable = false) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (role == DeviceRole.BOX) {
                items(BoxBrandPreset.entries) { brand ->
                    BrandRow(brand.label, brand.detail, brand == settings.boxBrand) {
                        isOpen = false
                        onUpdate {
                            it.copy(boxBrand = brand, boxTransport = bestFor(brand.supportsWifi))
                        }
                    }
                }
            } else {
                items(TvBrandPreset.entries) { brand ->
                    BrandRow(brand.label, brand.detail, brand == settings.tvBrand) {
                        isOpen = false
                        onUpdate {
                            it.copy(tvBrand = brand, tvTransport = bestFor(brand.supportsWifi))
                        }
                    }
                }
            }
        }
    }
}

private fun bestFor(supportsWifi: Boolean) =
    if (supportsWifi) TransportMode.WIFI else TransportMode.IR

@Composable
private fun BrandRow(label: L, detail: L, isSelected: Boolean, onClick: () -> Unit) =
    ChoiceRow(label(), isSelected, onClick, detail = detail())

/** Searches the network for as long as it is shown. */
@Composable
fun NearbyDevices(selectedHost: String, onSelect: (DiscoveredTvDevice) -> Unit) {
    val context = LocalContext.current
    val discovery = remember { AndroidTvDiscoveryManager(context) }
    DisposableEffect(discovery) {
        discovery.startDiscovery()
        onDispose { discovery.stopDiscovery() }
    }
    val devices by discovery.discoveredDevices.collectAsStateWithLifecycle()
    val isSearching by discovery.isDiscovering.collectAsStateWithLifecycle()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            SectionTitle(Str.nearbyDevices())
            IconButton(onClick = discovery::rescan, enabled = !isSearching) {
                if (isSearching) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.Refresh, Str.searchAgain())
                }
            }
        }
        SettingsCard {
            // Devices appear one by one. The panel has a fixed size, so the fields below stay put.
            StableSize(
                reserve = { Column { repeat(2) { NavigationRow("–", {}, detail = "–") } } },
                canGrow = false,
            ) {
                if (devices.isEmpty()) {
                    Text(
                        if (isSearching) Str.searchingDevices() else Str.noDevicesFound(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    )
                }
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    for (device in devices) {
                        val isSelected = device.host == selectedHost
                        NavigationRow(
                            title = device.name,
                            detail = device.host,
                            onClick = { onSelect(device) },
                            trailing = {
                                if (isSelected) Icon(Icons.Rounded.Check, Str.selected())
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualAddress(host: String, onConnect: (String) -> Unit) {
    var input by remember(host) { mutableStateOf(host) }
    val focus = LocalFocusManager.current
    val isValid = isPlausibleHost(input)

    fun submit() {
        if (!isValid) return
        focus.clearFocus()
        onConnect(input.trim())
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(Str.enterAddress())
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { text ->
                    input = text.filter { it.isLetterOrDigit() || it in ".-:" }.take(253)
                },
                placeholder = { Text("192.168.1.100") },
                singleLine = true,
                isError = input.isNotEmpty() && !isValid,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(
                    // A number pad. Text keyboards open in Zhuyin or Pinyin mode for many users.
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Go,
                    autoCorrectEnabled = false,
                ),
                keyboardActions = KeyboardActions(onGo = { submit() }),
                modifier = Modifier.weight(1f),
            )
            PrimaryButton(Str.connect(), ::submit, enabled = isValid)
        }
    }
}

/** Built-in codes of the brand, or any remote from the library. */
@Composable
private fun InfraredSource(
    settings: IntegratedRemoteSettings,
    role: DeviceRole,
    onSelect: (Int) -> Unit,
) {
    val context = LocalContext.current
    val saved by remember { RemoteDatabase.getDatabase(context).remoteDao().getAllRemotes() }
        .collectAsStateWithLifecycle(null)
    // Until the library is loaded there is nothing to choose from, and nothing to warn about.
    val remotes = saved ?: return
    val selectedId = settings.irRemoteId(role)
    val hasBuiltIn = settings.builtInCodes(role) != null

    SettingsCard(title = Str.irCodesFrom()) {
        Column(Modifier.padding(horizontal = 6.dp)) {
            if (hasBuiltIn) {
                ChoiceRow(
                    Str.builtInCodes(settings.deviceName(role)()),
                    isSelected = remotes.none { it.id == selectedId },
                    onClick = { onSelect(0) },
                )
            }
            for (remote in remotes) {
                ChoiceRow(
                    remote.name,
                    isSelected = remote.id == selectedId,
                    onClick = { onSelect(remote.id) },
                    detail = "${remote.brand} · ${remote.type}",
                )
            }
            if (!hasBuiltIn && remotes.isEmpty()) {
                Text(
                    Str.noBuiltInCodes(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
        NavigationRow(
            Str.openLibrary(),
            onClick = { context.startActivity(Intent(context, HomeActivity::class.java)) },
        )
    }
}

/** Shared by the sheets that need to know which keys make sense for a device. */
internal val NUMBER_PAD: List<List<RemoteKey>> = listOf(
    listOf(RemoteKey.DIGIT_1, RemoteKey.DIGIT_2, RemoteKey.DIGIT_3),
    listOf(RemoteKey.DIGIT_4, RemoteKey.DIGIT_5, RemoteKey.DIGIT_6),
    listOf(RemoteKey.DIGIT_7, RemoteKey.DIGIT_8, RemoteKey.DIGIT_9),
    listOf(RemoteKey.INPUT, RemoteKey.DIGIT_0, RemoteKey.EXIT),
)
