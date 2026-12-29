package com.monuk7735.nope.remote.ui.settings

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SettingsInputHdmi
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monuk7735.nope.remote.BuildConfig
import com.monuk7735.nope.remote.HomeActivity
import com.monuk7735.nope.remote.IntegratedRemoteActivity
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient.ConnectionState
import com.monuk7735.nope.remote.androidtv.ssl.AndroidTvSslManager
import com.monuk7735.nope.remote.integrated.AppLanguage
import com.monuk7735.nope.remote.integrated.IntegratedRemoteSettings
import com.monuk7735.nope.remote.integrated.L
import com.monuk7735.nope.remote.integrated.RefreshRateOption
import com.monuk7735.nope.remote.integrated.RemoteI18n
import com.monuk7735.nope.remote.integrated.SettingsStore
import com.monuk7735.nope.remote.integrated.TvReturnAction
import com.monuk7735.nope.remote.integrated.UpdateChannel
import com.monuk7735.nope.remote.service.DownloadState
import com.monuk7735.nope.remote.service.RepoDownloadManager
import com.monuk7735.nope.remote.service.RepoDownloadManager.RepositoryInfo
import com.monuk7735.nope.remote.service.RepoDownloadService
import com.monuk7735.nope.remote.service.RepoState
import com.monuk7735.nope.remote.service.UpdateChecker
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.AppLogo
import com.monuk7735.nope.remote.ui.components.AppSheet
import com.monuk7735.nope.remote.ui.components.ChoiceRow
import com.monuk7735.nope.remote.ui.components.ConfirmDialog
import com.monuk7735.nope.remote.ui.components.NavigationRow
import com.monuk7735.nope.remote.ui.components.ScreenScaffold
import com.monuk7735.nope.remote.ui.components.SegmentedChoice
import com.monuk7735.nope.remote.ui.components.SettingsCard
import com.monuk7735.nope.remote.ui.components.SwitchRow
import com.monuk7735.nope.remote.ui.components.hairline
import com.monuk7735.nope.remote.ui.components.withoutBottom
import com.monuk7735.nope.remote.ui.remote.InputSwitchingCard
import com.monuk7735.nope.remote.ui.remote.StatusLine
import com.monuk7735.nope.remote.ui.remote.linkStatus
import com.monuk7735.nope.remote.ui.theme.parseHex
import com.monuk7735.nope.remote.viewmodels.DeviceRole
import com.monuk7735.nope.remote.viewmodels.LinkMonitor
import com.monuk7735.nope.remote.viewmodels.deviceName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun Context.openPage(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (_: ActivityNotFoundException) {
        // Without a browser there is nothing useful to do.
    }
}

private val AppLanguage.label: L
    get() = when (this) {
        AppLanguage.SYSTEM -> Str.followSystem
        AppLanguage.ZH_TW -> L.same("繁體中文")
        AppLanguage.ZH_CN -> L.same("简体中文")
        AppLanguage.EN -> L.same("English")
    }

private val RefreshRateOption.label: L
    get() = if (this == RefreshRateOption.DEFAULT) {
        Str.automatic
    } else {
        L.same("${targetHz.toInt()} Hz")
    }

private enum class SettingsSheet { THEME, LANGUAGE, REFRESH_RATE, TV_RETURN, PRIVACY, CREDITS }

private const val DATABASES_INDEX = 5

@Composable
fun SettingsScreen(scrollToDatabases: Boolean, onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember { SettingsStore.get(context) }
    val settings by store.settings.collectAsStateWithLifecycle()
    var sheet by rememberSaveable { mutableStateOf<SettingsSheet?>(null) }
    val gridState = rememberLazyStaggeredGridState()
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { RepoDownloadManager.refreshInstalled(context) }
    }
    LaunchedEffect(scrollToDatabases) {
        if (scrollToDatabases) gridState.scrollToItem(DATABASES_INDEX)
    }

    ScreenScaffold(Str.settings(), onBack) { padding ->
        // One column on a phone, two in landscape and on tablets.
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(330.dp),
            state = gridState,
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 4.dp,
                bottom = 24.dp + padding.calculateBottomPadding(),
            ),
            verticalItemSpacing = 22.dp,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(padding.withoutBottom()).fillMaxSize(),
        ) {
            item { DevicesCard(settings) }
            item { AppearanceCard(settings) { sheet = it } }
            item { KeysCard(store) }
            item {
                SwitchingCard(settings, store::update) { sheet = SettingsSheet.TV_RETURN }
            }
            item {
                SettingsCard(title = Str.library()) {
                    NavigationRow(
                        Str.library(),
                        { context.startActivity(Intent(context, HomeActivity::class.java)) },
                        detail = Str.libraryDetail(),
                        icon = Icons.Rounded.SettingsRemote,
                    )
                }
            }
            item { DatabasesCard() }
            item { SecurityCard { sheet = SettingsSheet.PRIVACY } }
            item { AboutCard(settings, store::update) { sheet = SettingsSheet.CREDITS } }
        }
    }

    when (sheet) {
        SettingsSheet.THEME -> ThemeSheet(settings, store::update) { sheet = null }
        SettingsSheet.LANGUAGE -> OptionSheet(
            Str.language(),
            AppLanguage.entries,
            settings.appLanguage,
            { it.label },
            { store.update { current -> current.copy(appLanguage = it) } },
        ) { sheet = null }
        SettingsSheet.REFRESH_RATE -> OptionSheet(
            Str.refreshRate(),
            RefreshRateOption.entries,
            settings.refreshRate,
            { it.label },
            { store.update { current -> current.copy(refreshRate = it) } },
        ) { sheet = null }
        SettingsSheet.TV_RETURN -> OptionSheet(
            Str.whenBackToTv(),
            TvReturnAction.entries,
            settings.tvReturnAction,
            { RemoteI18n.keyLabel(it.key) },
            { store.update { current -> current.copy(tvReturnAction = it) } },
        ) { sheet = null }
        SettingsSheet.PRIVACY -> TextSheet(Str.privacy(), Str.privacyText()) { sheet = null }
        SettingsSheet.CREDITS -> TextSheet(Str.credits(), Str.creditsText()) { sheet = null }
        null -> Unit
    }
}

@Composable
private fun <T> OptionSheet(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> L,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) = AppSheet(title, onDismiss) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        for (option in options) {
            ChoiceRow(label(option)(), option == selected, {
                onSelect(option)
                onDismiss()
            })
        }
    }
}

@Composable
private fun TextSheet(title: String, text: String, onDismiss: () -> Unit) =
    AppSheet(title, onDismiss) { Text(text, style = MaterialTheme.typography.bodyMedium) }

/** Both devices with their live state. A tap opens their setup on the remote. */
@Composable
private fun DevicesCard(settings: IntegratedRemoteSettings) {
    val context = LocalContext.current
    val states by LinkMonitor.states.collectAsStateWithLifecycle()
    SettingsCard(title = Str.devices()) {
        for (device in DeviceRole.entries) {
            val isBox = device == DeviceRole.BOX
            NavigationRow(
                if (isBox) Str.box() else Str.tv(),
                {
                    context.startActivity(IntegratedRemoteActivity.deviceIntent(context, device))
                },
                detail = settings.deviceName(device)(),
                icon = if (isBox) Icons.Rounded.SettingsInputHdmi else Icons.Rounded.Tv,
                trailing = {
                    StatusLine(
                        linkStatus(
                            settings,
                            device,
                            states[device] ?: ConnectionState.Disconnected,
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun AppearanceCard(settings: IntegratedRemoteSettings, onOpen: (SettingsSheet) -> Unit) {
    val colors = if (settings.useDarkTheme) settings.darkColors else settings.lightColors
    SettingsCard(title = Str.appearance()) {
        NavigationRow(
            Str.themeAndColors(),
            { onOpen(SettingsSheet.THEME) },
            detail = when {
                settings.followSystemTheme -> Str.followSystem()
                settings.useDarkTheme -> Str.dark()
                else -> Str.light()
            },
            icon = Icons.Rounded.Palette,
            trailing = {
                if (!settings.useDynamicColors) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        for (hex in listOf(colors.cardHex, colors.textHex, colors.accentHex)) {
                            Spacer(
                                Modifier
                                    .size(18.dp)
                                    .background(parseHex(hex, Color.Gray), CircleShape)
                                    .border(hairline(), CircleShape),
                            )
                        }
                    }
                }
            },
        )
        NavigationRow(
            Str.language(),
            { onOpen(SettingsSheet.LANGUAGE) },
            detail = settings.appLanguage.label(),
            icon = Icons.Rounded.Language,
        )
        NavigationRow(
            Str.refreshRate(),
            { onOpen(SettingsSheet.REFRESH_RATE) },
            detail = settings.refreshRate.label(),
            icon = Icons.Rounded.Speed,
        )
    }
}

@Composable
private fun KeysCard(store: SettingsStore) {
    val settings by store.settings.collectAsStateWithLifecycle()
    val keys by store.keyPreferences.collectAsStateWithLifecycle()
    SettingsCard(title = Str.keys()) {
        SwitchRow(Str.vibrate(), keys.vibrate, { value ->
            store.updateKeys { it.copy(vibrate = value) }
        })
        SwitchRow(
            Str.volumeKeysControlTv(),
            settings.volumeKeysControlTvIr,
            { value -> store.update { it.copy(volumeKeysControlTvIr = value) } },
            detail = Str.volumeKeysControlTvDetail(),
        )
        SwitchRow(
            Str.volumeKeysInLibrary(),
            keys.androidTvVolumeKeys,
            { value -> store.updateKeys { it.copy(androidTvVolumeKeys = value) } },
        )
        SwitchRow(
            Str.touchpadForTvs(),
            keys.androidTvDpadMode == 1,
            { value -> store.updateKeys { it.copy(androidTvDpadMode = if (value) 1 else 0) } },
        )
        SwitchRow(
            Str.specialLayouts(),
            keys.preferCustomUi,
            { value -> store.updateKeys { it.copy(preferCustomUi = value) } },
            detail = Str.specialLayoutsDetail(),
        )
        SwitchRow(Str.textOnlyKeys(), keys.textButtonsOnly, { value ->
            store.updateKeys { it.copy(textButtonsOnly = value) }
        })
    }
}

@Composable
private fun SwitchingCard(
    settings: IntegratedRemoteSettings,
    onUpdate: ((IntegratedRemoteSettings) -> IntegratedRemoteSettings) -> Unit,
    onOpenReturn: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InputSwitchingCard(settings, onUpdate, onTest = null)
        SettingsCard {
            NavigationRow(
                Str.whenBackToTv(),
                onOpenReturn,
                detail = RemoteI18n.keyLabel(settings.tvReturnAction.key)(),
            )
        }
    }
}

@Composable
private fun DatabasesCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val states by RepoDownloadManager.states.collectAsStateWithLifecycle()
    val log by RepoDownloadManager.log.collectAsStateWithLifecycle()
    var showsLog by rememberSaveable { mutableStateOf(false) }
    var pendingDownload by remember { mutableStateOf<RepositoryInfo?>(null) }
    var deleting by remember { mutableStateOf<RepositoryInfo?>(null) }

    // The download also works without the permission; only its notification stays hidden.
    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {
        pendingDownload?.let { RepoDownloadService.download(context, it) }
        pendingDownload = null
    }

    fun download(info: RepositoryInfo) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingDownload = info
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            RepoDownloadService.download(context, info)
        }
    }

    SettingsCard(title = Str.irDatabases()) {
        Text(
            Str.irDatabasesText(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
        )
        for (info in RepositoryInfo.entries) {
            DatabaseRow(
                info,
                states[info] ?: RepoState(),
                onOpenPage = { context.openPage(info.displayUrl) },
                onDownload = { download(info) },
                onCancel = { RepoDownloadService.cancel(context, info) },
                onDelete = { deleting = info },
            )
        }
        SwitchRow(Str.showLog(), showsLog, { showsLog = it })
        if (showsLog) {
            Text(
                log.takeLast(40).joinToString("\n").ifEmpty { "–" },
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
            )
        }
    }
    deleting?.let { info ->
        ConfirmDialog(
            title = Str.deleteTitle(info.title),
            text = Str.deleteDatabaseText(),
            confirm = Str.delete(),
            onConfirm = {
                deleting = null
                scope.launch(Dispatchers.IO) { RepoDownloadManager.delete(context, info) }
            },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun DatabaseRow(
    info: RepositoryInfo,
    state: RepoState,
    onOpenPage: () -> Unit,
    onDownload: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
) {
    Column {
        NavigationRow(
            info.title,
            onOpenPage,
            detail = when (state.state) {
                DownloadState.IDLE -> info.displayUrl.removePrefix("https://")
                DownloadState.DOWNLOADING ->
                    state.progress?.let { Str.downloadingPercent((it * 100).toInt()) }
                        ?: Str.downloading()
                DownloadState.EXTRACTING -> Str.extracting()
                DownloadState.INSTALLED -> Str.installed()
                DownloadState.ERROR -> Str.downloadFailed(state.error.orEmpty())
            },
            trailing = {
                // As wide as two buttons in every state, so that the text wraps the same way.
                Row(Modifier.width(96.dp), horizontalArrangement = Arrangement.End) {
                    when (state.state) {
                        DownloadState.DOWNLOADING, DownloadState.EXTRACTING ->
                            IconButton(onCancel) { Icon(Icons.Rounded.Close, Str.cancel()) }
                        DownloadState.INSTALLED -> {
                            IconButton(onDownload) { Icon(Icons.Rounded.Refresh, Str.update()) }
                            IconButton(onDelete) { Icon(Icons.Rounded.Delete, Str.delete()) }
                        }
                        else -> IconButton(onDownload) {
                            Icon(Icons.Rounded.Download, Str.download())
                        }
                    }
                }
            },
        )
        Box(Modifier.fillMaxWidth().height(4.dp).padding(horizontal = 18.dp)) {
            val progress = state.progress
            when {
                !state.state.isRunning -> Unit
                progress == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
                else -> LinearProgressIndicator({ progress }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SecurityCard(onOpenPrivacy: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isForgetting by rememberSaveable { mutableStateOf(false) }
    var isDone by rememberSaveable { mutableStateOf(false) }
    SettingsCard(title = Str.security()) {
        NavigationRow(Str.privacy(), onOpenPrivacy, detail = Str.privacyDetail())
        NavigationRow(
            Str.forgetPairings(),
            { isForgetting = true },
            detail = if (isDone) Str.pairingsForgotten() else Str.forgetPairingsDetail(),
            detailVariants = listOf(Str.pairingsForgotten(), Str.forgetPairingsDetail()),
            titleColor = MaterialTheme.colorScheme.error,
        )
    }
    if (isForgetting) {
        ConfirmDialog(
            title = Str.forgetPairings(),
            text = Str.forgetPairingsText(),
            confirm = Str.forget(),
            onConfirm = {
                isForgetting = false
                scope.launch {
                    withContext(Dispatchers.IO) { AndroidTvSslManager.clearAllPairingData(context) }
                    isDone = true
                }
            },
            onDismiss = { isForgetting = false },
        )
    }
}

@Composable
private fun AboutCard(
    settings: IntegratedRemoteSettings,
    onUpdate: ((IntegratedRemoteSettings) -> IntegratedRemoteSettings) -> Unit,
    onOpenCredits: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var result by remember { mutableStateOf<UpdateChecker.Result?>(null) }
    var isChecking by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsCard(title = Str.about()) {
            val current = result
            NavigationRow(
                Str.checkForUpdates(),
                {
                    if (current is UpdateChecker.Result.Available) {
                        context.openPage(UpdateChecker.RELEASES_PAGE)
                    } else if (!isChecking) {
                        isChecking = true
                        scope.launch {
                            result = UpdateChecker.check(
                                BuildConfig.VERSION_NAME,
                                settings.updateChannel,
                            )
                            isChecking = false
                        }
                    }
                },
                detail = when (current) {
                    null -> Str.checkForUpdatesDetail()
                    UpdateChecker.Result.UpToDate -> Str.upToDate()
                    UpdateChecker.Result.Failed -> Str.updateCheckFailed()
                    is UpdateChecker.Result.Available -> Str.updateAvailable(current.version)
                },
                detailVariants = listOf(
                    Str.checkForUpdatesDetail(),
                    Str.upToDate(),
                    Str.updateCheckFailed(),
                    Str.updateAvailable("0.00.0"),
                ),
                trailing = {
                    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                        if (isChecking) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
            )
            Box(Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                SegmentedChoice(
                    options = listOf(
                        UpdateChannel.STABLE to Str.stable(),
                        UpdateChannel.BETA to Str.beta(),
                    ),
                    selected = settings.updateChannel,
                    onSelect = { channel ->
                        result = null
                        onUpdate { it.copy(updateChannel = channel) }
                    },
                )
            }
            NavigationRow(Str.credits(), onOpenCredits, detail = "GPL-3.0")
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        ) {
            AppLogo(64.dp)
            Spacer(Modifier.height(10.dp))
            Text("Anti-Remote", style = MaterialTheme.typography.titleMedium)
            Text(
                Str.version(BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
