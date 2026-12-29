package com.monuk7735.nope.remote.ui.remote

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage.RemoteKeyCode
import com.monuk7735.nope.remote.integrated.AppLinks
import com.monuk7735.nope.remote.integrated.AppPreset
import com.monuk7735.nope.remote.integrated.AppShortcutPresets
import com.monuk7735.nope.remote.integrated.LocalAppLang
import com.monuk7735.nope.remote.integrated.RemoteI18n
import com.monuk7735.nope.remote.integrated.ShortcutCategory
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.AppSheet
import com.monuk7735.nope.remote.ui.components.ChoiceRow
import com.monuk7735.nope.remote.ui.components.PrimaryButton
import com.monuk7735.nope.remote.ui.components.QuietButton
import com.monuk7735.nope.remote.ui.components.SectionTitle
import com.monuk7735.nope.remote.ui.components.StableText
import com.monuk7735.nope.remote.ui.components.isShortScreen
import com.monuk7735.nope.remote.ui.theme.LocalSignalColors
import com.monuk7735.nope.remote.viewmodels.DeviceRole
import com.monuk7735.nope.remote.viewmodels.PairingState
import com.monuk7735.nope.remote.viewmodels.RemoteViewModel
import com.monuk7735.nope.remote.viewmodels.SearchApp
import com.monuk7735.nope.remote.viewmodels.ShortcutRow

/** Pass a blank [supportingText] to keep room for a message that may appear later. */
@Composable
fun SheetTextField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    isError: Boolean = false,
    supportingText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) = OutlinedTextField(
    value = value,
    onValueChange = onChange,
    label = { Text(label) },
    placeholder = placeholder?.let { { Text(it) } },
    singleLine = true,
    isError = isError,
    supportingText = supportingText?.let { { Text(it) } },
    keyboardOptions = keyboardOptions,
    shape = MaterialTheme.shapes.medium,
    modifier = modifier.fillMaxWidth(),
)

@Composable
fun AddAppSheet(viewModel: RemoteViewModel, row: ShortcutRow, onDismiss: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val current = if (row == ShortcutRow.BOX_APPS) settings.shortcuts else settings.tvSmartShortcuts
    var category by rememberSaveable { mutableStateOf(ShortcutCategory.ALL) }
    // Added apps stay in their place with a check mark. Otherwise the next app would slide
    // under the finger, and a second tap would add it by mistake.
    val presets = AppShortcutPresets.ALL_PRESETS.filter {
        category == ShortcutCategory.ALL || it.category == category
    }
    val columns = if (isShortScreen()) 5 else 3

    AppSheet(Str.addShortcut(), onDismiss, fillsHeight = true) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            for (entry in ShortcutCategory.entries) {
                FilterChip(category == entry, { category = entry }, { Text(entry.label()) })
            }
        }
        for (line in presets.chunked(columns)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for (preset in line) {
                    PresetTile(
                        preset,
                        isAdded = current.any { it.id == preset.id },
                        onChange = { isAdded ->
                            if (isAdded) {
                                viewModel.addAppShortcut(row, preset.toShortcut())
                            } else {
                                viewModel.removeShortcut(row, preset.id)
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(columns - line.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        CustomAppForm { name, link ->
            viewModel.addCustomShortcut(row, name, link).also { if (it) onDismiss() }
        }
    }
}

@Composable
private fun PresetTile(
    preset: AppPreset,
    isAdded: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier,
) = Box(
    modifier
        .height(52.dp)
        .clip(RoundedCornerShape(16.dp))
        .toggleable(isAdded, role = Role.Checkbox, onValueChange = onChange),
) {
    BrandTile(
        preset.iconKey,
        preset.label,
        Modifier.fillMaxSize().alpha(if (isAdded) 0.45f else 1f),
    )
    if (isAdded) {
        Icon(
            Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(18.dp),
        )
    }
}

@Composable
private fun CustomAppForm(onAdd: (String, String) -> Boolean) {
    var name by rememberSaveable { mutableStateOf("") }
    var link by rememberSaveable { mutableStateOf("") }
    var isInvalid by remember { mutableStateOf(false) }
    SectionTitle(Str.otherApp())
    SheetTextField(name, { name = it.take(40) }, Str.name())
    SheetTextField(
        link,
        {
            link = it
            isInvalid = false
        },
        Str.linkOrPackage(),
        placeholder = "litv://  ·  com.example.tv",
        isError = isInvalid,
        supportingText = if (isInvalid) Str.linkInvalid() else " ",
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
    )
    PrimaryButton(
        Str.add(),
        onClick = { isInvalid = !onAdd(name, link) },
        enabled = name.isNotBlank() && link.isNotBlank(),
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Finds the shortcut again after rotation and shows what a long press offers for it. */
@Composable
fun ShortcutDetails(
    viewModel: RemoteViewModel,
    role: DeviceRole,
    usesApps: Boolean,
    id: String,
    onDismiss: () -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val key = settings.tvShortcuts.takeIf { !usesApps }?.find { it.id == id }
    val shortcut = when {
        key != null -> when (key.codeId) {
            "tv_youtube" -> AppShortcutPresets.findPresetById("youtube")?.toShortcut()
            "tv_netflix" -> AppShortcutPresets.findPresetById("netflix")?.toShortcut()
            else -> null
        }
        role == DeviceRole.BOX -> settings.shortcuts.find { it.id == id }
        else -> settings.tvSmartShortcuts.find { it.id == id }
    }
    if (shortcut == null) {
        LaunchedEffect(id) { onDismiss() }
        return
    }

    val context = LocalContext.current
    val meta = remember(shortcut) { AppShortcutPresets.loginMetaFor(shortcut) }
    val record = settings.appAccounts[shortcut.id]
    var account by rememberSaveable(shortcut.id) { mutableStateOf(record?.account.orEmpty()) }
    var isBrowserMissing by remember { mutableStateOf(false) }
    val name =
        RemoteI18n.localizedBoxPillLabel(shortcut.iconKey, shortcut.label, LocalAppLang.current)

    AppSheet(name, onDismiss) {
        PrimaryButton(
            Str.openOnTv(),
            {
                onDismiss()
                when {
                    key != null -> viewModel.launchTvKeyShortcut(key)
                    role == DeviceRole.BOX -> viewModel.launchBoxShortcut(shortcut)
                    else -> viewModel.launchTvShortcut(shortcut)
                }
            },
            icon = Icons.Rounded.PlayArrow,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            SectionTitle(Str.signInOnTv())
            SignInState(record?.signedIn == true)
        }
        StableText(
            if (isBrowserMissing) Str.noBrowser() else meta.hint(),
            variants = listOf(Str.noBrowser(), meta.hint()),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isBrowserMissing) MaterialTheme.colorScheme.error else Color.Unspecified,
        )
        val url = meta.url
        if (url != null) {
            QuietButton(
                meta.displayUrl,
                {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                    } catch (_: ActivityNotFoundException) {
                        isBrowserMissing = true
                    }
                },
                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        SheetTextField(
            account,
            { account = it },
            Str.accountName(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        val isSignedIn = record?.signedIn == true
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuietButton(
                if (isSignedIn) Str.save() else Str.markSignedIn(),
                {
                    viewModel.saveAccount(shortcut.id, account)
                    onDismiss()
                },
                enabled = !isSignedIn || account.trim() != record.account,
                modifier = Modifier.weight(1f),
            )
            if (usesApps) {
                QuietButton(
                    Str.typeOnTv(),
                    {
                        viewModel.saveAccount(shortcut.id, account)
                        viewModel.sendAccount(role, account)
                        onDismiss()
                    },
                    icon = Icons.AutoMirrored.Rounded.Send,
                    enabled = account.isNotBlank(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
        QuietButton(
            Str.clearSignIn(),
            {
                viewModel.clearAccount(shortcut.id)
                onDismiss()
            },
            enabled = isSignedIn,
            isDestructive = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            Str.accountNote(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SignInState(isSignedIn: Boolean) {
    val signal = LocalSignalColors.current
    val color = if (isSignedIn) signal.connected else signal.attention
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Text(
            if (isSignedIn) Str.signedIn() else Str.notSignedIn(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun LiveTvSheet(viewModel: RemoteViewModel, onDismiss: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val app by viewModel.currentApp(DeviceRole.BOX).collectAsStateWithLifecycle()
    val current = settings.shortcuts.firstOrNull { it.isLiveTv }?.appLink
    val options = listOf(
        AppLinks.forKey(RemoteKeyCode.KEYCODE_TV) to Str.liveTvKey(),
        AppLinks.forKey(RemoteKeyCode.KEYCODE_GUIDE) to Str.liveTvGuide(),
        AppLinks.forKey(RemoteKeyCode.KEYCODE_LAST_CHANNEL) to Str.liveTvLast(),
        AppLinks.forKey(RemoteKeyCode.KEYCODE_TV_INPUT) to Str.liveTvInput(),
        AppLinks.forKey(RemoteKeyCode.KEYCODE_HOME) to Str.liveTvHome(),
        AppLinks.TV_TUNER to Str.liveTvTuner(),
    )
    AppSheet(Str.liveTvTitle(), onDismiss, fillsHeight = true) {
        Text(
            Str.liveTvText(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SectionTitle(Str.chooseKey())
        for ((link, label) in options) {
            LiveTvOption(label, link == current, { viewModel.testLink(link) }) {
                viewModel.setLiveTvLink(link)
            }
        }
        // Last, because it comes and goes with what happens on the TV.
        SectionTitle(Str.appInFront())
        val packageName = app
        if (packageName.isNullOrBlank()) {
            Text(
                Str.liveTvDetect(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            val link = AppLinks.forPackage(packageName)
            LiveTvOption(packageName, link == current, { viewModel.testLink(link) }) {
                viewModel.setLiveTvLink(link)
            }
        }
    }
}

@Composable
private fun LiveTvOption(
    label: String,
    isSelected: Boolean,
    onTest: () -> Unit,
    onSelect: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { ChoiceRow(label, isSelected, onSelect) }
        TextButton(onClick = onTest) { Text(Str.tryIt()) }
    }
}

@Composable
fun SearchSheet(viewModel: RemoteViewModel, onVoice: () -> Unit) {
    val text by viewModel.searchText.collectAsStateWithLifecycle()
    val role by viewModel.role.collectAsStateWithLifecycle()
    val app by viewModel.currentApp(role).collectAsStateWithLifecycle()
    val field by viewModel.focusedField(role).collectAsStateWithLifecycle()
    val searchApp = SearchApp.fromPackage(app)
    val focus = remember { FocusRequester() }

    AppSheet(Str.typeText(), viewModel::closeSearch) {
        StableText(
            when {
                searchApp != null -> Str.searchHintApp(searchApp.title)
                field != null -> Str.searchHintField()
                else -> Str.searchHint()
            },
            variants = SearchApp.entries.map { Str.searchHintApp(it.title) } +
                Str.searchHintField() + Str.searchHint(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = text,
            onValueChange = viewModel::setSearchText,
            placeholder = { Text(Str.searchPlaceholder()) },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { viewModel.submitSearch() }),
            trailingIcon = {
                Row {
                    if (text.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchText("") }) {
                            Icon(Icons.Rounded.Close, Str.clear())
                        }
                    }
                    IconButton(onClick = onVoice) { Icon(Icons.Rounded.Mic, Str.voice()) }
                }
            },
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
        )
        SectionTitle(Str.searchIn())
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (target in SearchApp.entries) {
                BrandTile(
                    target.brand,
                    target.title,
                    Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button) { viewModel.search(text, target) },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuietButton(
                Str.deleteOnTv(),
                viewModel::deleteOnTv,
                icon = Icons.AutoMirrored.Rounded.Backspace,
                modifier = Modifier.weight(1f),
            )
            PrimaryButton(
                if (searchApp == null) Str.typeOnTv() else Str.search(),
                viewModel::submitSearch,
                icon = Icons.AutoMirrored.Rounded.Send,
                enabled = text.isNotBlank() || searchApp == SearchApp.NUVIO,
                modifier = Modifier.weight(1f),
            )
        }
    }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
}

private val SearchApp.brand: String get() = name.lowercase()

private val SearchApp.title: String
    get() = when (this) {
        SearchApp.NUVIO -> "Nuvio"
        SearchApp.YOUTUBE -> "YouTube"
        SearchApp.SPOTIFY -> "Spotify"
    }

@Composable
fun PairingDialog(
    state: PairingState,
    onSubmit: (String) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    var pin by rememberSaveable(state.host) { mutableStateOf("") }
    val isEntering = state.phase == PairingState.Phase.ENTER_PIN
    val isWorking = state.phase == PairingState.Phase.CONNECTING ||
        state.phase == PairingState.Phase.VERIFYING
    val isWide = isShortScreen()

    // Every part is always there. The dialog must not jump while the user copies the code.
    val texts: @Composable () -> Unit = {
        Text(
            Str.pairWith(state.deviceName),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        StableText(
            state.error?.invoke()
                ?: if (state.phase == PairingState.Phase.CONNECTING) {
                    Str.askingForPin()
                } else {
                    Str.enterPin()
                },
            variants = Str.connectionErrors.map { it() } +
                listOf(Str.askingForPin(), Str.enterPin(), Str.pinWrong(), Str.pinExpired()),
            style = MaterialTheme.typography.bodyMedium,
            color = if (state.error == null) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.error
            },
            textAlign = TextAlign.Center,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    val entry: @Composable () -> Unit = {
        PinField(
            pin,
            isEnabled = isEntering,
            isError = state.error != null,
            onChange = {
                pin = it
                if (it.length == PIN_LENGTH && isEntering) onSubmit(it)
            },
        )
        LinearProgressIndicator(
            Modifier.width(PIN_FIELD_WIDTH).alpha(if (isWorking) 1f else 0f),
        )
    }
    val buttons: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuietButton(Str.cancel(), onDismiss, Modifier.weight(1f))
            PrimaryButton(
                Str.tryAgain(),
                {
                    pin = ""
                    onRetry()
                },
                Modifier.weight(1f),
                enabled = state.phase == PairingState.Phase.FAILED,
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = !isWide),
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            if (isWide) {
                // Landscape: the keyboard leaves little height, so use the width instead.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) { texts() }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.width(PIN_FIELD_WIDTH),
                    ) {
                        entry()
                        buttons()
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                ) {
                    texts()
                    entry()
                    buttons()
                }
            }
        }
    }
}

@Composable
private fun PinField(
    pin: String,
    isEnabled: Boolean,
    isError: Boolean,
    onChange: (String) -> Unit,
) {
    val focus = remember { FocusRequester() }
    OutlinedTextField(
        value = pin,
        onValueChange = { input ->
            onChange(
                input.uppercase().filter { it in '0'..'9' || it in 'A'..'F' }.take(PIN_LENGTH),
            )
        },
        enabled = isEnabled,
        isError = isError,
        singleLine = true,
        textStyle = MaterialTheme.typography.headlineMedium.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 8.sp,
            textAlign = TextAlign.Center,
        ),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done,
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.width(PIN_FIELD_WIDTH).focusRequester(focus),
    )
    LaunchedEffect(isEnabled) {
        if (isEnabled) runCatching { focus.requestFocus() }
    }
}

private val PIN_FIELD_WIDTH = 250.dp
private const val PIN_LENGTH = 6
