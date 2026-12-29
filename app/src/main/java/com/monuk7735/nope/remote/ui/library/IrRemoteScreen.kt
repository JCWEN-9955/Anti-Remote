package com.monuk7735.nope.remote.ui.library

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.models.CustomRemoteLayout
import com.monuk7735.nope.remote.models.database.RemoteButtonDBModel
import com.monuk7735.nope.remote.models.database.RemoteDataDBModel
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.AppSheet
import com.monuk7735.nope.remote.ui.components.ConfirmDialog
import com.monuk7735.nope.remote.ui.components.EmptyState
import com.monuk7735.nope.remote.ui.components.KeySurface
import com.monuk7735.nope.remote.ui.components.NavigationRow
import com.monuk7735.nope.remote.ui.components.PrimaryButton
import com.monuk7735.nope.remote.ui.components.QuietButton
import com.monuk7735.nope.remote.ui.components.ScreenScaffold
import com.monuk7735.nope.remote.ui.components.SettingsCard
import com.monuk7735.nope.remote.ui.components.SwitchRow
import com.monuk7735.nope.remote.ui.remote.SheetTextField
import com.monuk7735.nope.remote.viewmodels.IrRemoteViewModel
import kotlin.math.roundToInt

@Composable
fun IrRemoteScreen(viewModel: IrRemoteViewModel, onClose: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val current = state) {
        IrRemoteViewModel.State.Loading ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        IrRemoteViewModel.State.Missing -> LaunchedEffect(Unit) { onClose() }
        is IrRemoteViewModel.State.Ready -> LoadedRemote(viewModel, current.remote, onClose)
    }
}

@Composable
private fun LoadedRemote(
    viewModel: IrRemoteViewModel,
    remote: RemoteDataDBModel,
    onClose: () -> Unit,
) {
    val preferences by viewModel.keyPreferences.collectAsStateWithLifecycle()
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var showsSettings by rememberSaveable { mutableStateOf(false) }

    if (isEditing) {
        LayoutEditor(
            remote,
            textOnly = preferences.textButtonsOnly,
            onTest = viewModel::transmit,
            onSave = {
                viewModel.save(it)
                isEditing = false
            },
            onDiscard = { isEditing = false },
        )
        return
    }

    val specialLayout = remember(remote) { remote.getCustomLayoutType() }
    val hasSpecialLayout = specialLayout != CustomRemoteLayout.NONE
    var usesSpecialLayout by rememberSaveable(remote.preferCustomUi, preferences.preferCustomUi) {
        mutableStateOf(remote.preferCustomUi && preferences.preferCustomUi)
    }

    ScreenScaffold(
        title = remote.name,
        onBack = onClose,
        usesRail = true,
        actions = {
            if (hasSpecialLayout) {
                IconButton(onClick = { usesSpecialLayout = !usesSpecialLayout }) {
                    Icon(
                        when {
                            usesSpecialLayout -> Icons.Rounded.GridOn
                            specialLayout == CustomRemoteLayout.CAMERA -> Icons.Rounded.CameraAlt
                            else -> Icons.Rounded.Lightbulb
                        },
                        Str.switchLayout(),
                    )
                }
            }
            IconButton(onClick = { isEditing = true }) {
                Icon(Icons.Rounded.Edit, Str.editLayout())
            }
            IconButton(onClick = { showsSettings = true }) {
                Icon(Icons.Rounded.Settings, Str.settings())
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 8.dp).padding(bottom = 8.dp)) {
            if (!viewModel.hasIrEmitter) {
                Text(
                    Str.noIrEmitter(),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(12.dp),
                )
            }
            when {
                remote.allButtons.isEmpty() ->
                    EmptyState(Icons.Rounded.Add, Str.noKeys(), Str.noKeysText()) {
                        PrimaryButton(Str.addKey(), { isEditing = true }, icon = Icons.Rounded.Add)
                    }
                hasSpecialLayout && usesSpecialLayout -> SpecialRemote(remote, specialLayout) {
                    viewModel.transmit(it.irPattern)
                }
                else -> StandardRemote(remote, preferences.textButtonsOnly) { button, isRepeat ->
                    viewModel.transmit(button.irPattern, isRepeat)
                }
            }
        }
    }

    if (showsSettings) {
        RemoteSettingsSheet(
            remote,
            hasSpecialLayout = hasSpecialLayout && preferences.preferCustomUi,
            onSave = viewModel::save,
            onArrange = {
                val layout = StandardLayout.arrange(remote.allButtons)
                viewModel.save(remote.withLayout(layout))
                showsSettings = false
            },
            onDelete = {
                showsSettings = false
                viewModel.delete(remote)
            },
            onDismiss = { showsSettings = false },
        )
    }
}

/** Converts positions of old remotes once the size of the screen is known. */
@Composable
private fun rememberLayout(remote: RemoteDataDBModel, width: Float, height: Float): GridLayout {
    val buttonSize = with(LocalDensity.current) { 72.dp.toPx() }
    // Those positions were made in portrait, whatever way the phone is held now.
    val portraitWidth = minOf(width, height)
    val portraitHeight = maxOf(width, height)
    return remember(remote, portraitWidth, portraitHeight) {
        remote.gridLayout(
            portraitWidth / remote.gridHCount,
            portraitHeight / remote.gridVCount,
            buttonSize,
        )
    }
}

@Composable
private fun StandardRemote(
    remote: RemoteDataDBModel,
    textOnly: Boolean,
    onPress: (RemoteButtonDBModel, Boolean) -> Unit,
) {
    val buttons = remember(remote) { remote.allButtons.associateBy { it.id } }
    val keys = remember(remote) { remote.allButtons.map { it.toGridKey() } }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        KeyGrid(
            keys,
            rememberLayout(
                remote,
                constraints.maxWidth.toFloat(),
                constraints.maxHeight.toFloat(),
            ),
            onPress = { id, isRepeat -> buttons[id]?.let { onPress(it, isRepeat) } },
            textOnly = textOnly,
        )
    }
}

@Composable
private fun SpecialRemote(
    remote: RemoteDataDBModel,
    layout: CustomRemoteLayout,
    onPress: (RemoteButtonDBModel) -> Unit,
) {
    if (layout == CustomRemoteLayout.CAMERA) {
        val shutter = remote.getByName("SHUTTER") ?: return
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            KeySurface(
                Str.shutter(),
                onPress = { isRepeat -> if (!isRepeat) onPress(shutter) },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(min(240.dp, min(maxWidth, maxHeight) - 24.dp)),
            ) { Icon(Icons.Rounded.CameraAlt, null, modifier = Modifier.size(96.dp)) }
        }
        return
    }

    /** Shows only the keys this lamp really has. */
    @Composable
    fun Keys(vararg names: String, content: @Composable (String) -> Unit) {
        val available = names.mapNotNull { name -> remote.getByName(name)?.let { name to it } }
        if (available.isEmpty()) return
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().height(76.dp),
        ) {
            for ((name, button) in available) {
                KeySurface(
                    button.name,
                    onPress = { isRepeat -> if (!isRepeat) onPress(button) },
                    modifier = Modifier.weight(1f),
                ) { content(name) }
            }
        }
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
    ) {
        Keys("ON", "POWER", "OFF") {
            if (it == "POWER") {
                Icon(Icons.Rounded.PowerSettingsNew, null)
            } else {
                Text(it, style = MaterialTheme.typography.titleMedium)
            }
        }
        Keys("BRIGHTNESS-", "FLOW", "BRIGHTNESS+") {
            Icon(
                when (it) {
                    "BRIGHTNESS-" -> Icons.Rounded.BrightnessLow
                    "FLOW" -> Icons.Rounded.Waves
                    else -> Icons.Rounded.BrightnessHigh
                },
                null,
            )
        }
        Keys("COLOR0", "COLOR1", "COLOR2", "COLOR3", "COLOR4") {
            Text(it.removePrefix("COLOR"), style = MaterialTheme.typography.titleMedium)
        }
        Keys("BACK", "HOME", "MENU") { name ->
            remote.getByName(name)?.toGridKey()?.let { GridKeyLabel(it, textOnly = false) }
        }
    }
}

@Composable
private fun RemoteSettingsSheet(
    remote: RemoteDataDBModel,
    hasSpecialLayout: Boolean,
    onSave: (RemoteDataDBModel) -> Unit,
    onArrange: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(remote.name) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }

    AppSheet(remote.name, onDismiss) {
        Text(
            listOfNotNull(remote.brand, remote.type, remote.model).joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SheetTextField(name, { name = it }, Str.name(), isError = name.isBlank())
        PrimaryButton(
            Str.save(),
            {
                onSave(remote.copy(name = name.trim()))
                onDismiss()
            },
            enabled = name.isNotBlank() && name.trim() != remote.name,
            modifier = Modifier.fillMaxWidth(),
        )
        SettingsCard {
            if (hasSpecialLayout) {
                SwitchRow(
                    Str.specialLayout(),
                    remote.preferCustomUi,
                    { onSave(remote.copy(preferCustomUi = it)) },
                )
            }
            NavigationRow(
                Str.arrangeAutomatically(),
                onArrange,
                detail = Str.arrangeAutomaticallyDetail(),
                trailing = {},
            )
        }
        QuietButton(
            Str.delete(),
            { isDeleting = true },
            icon = Icons.Rounded.Delete,
            isDestructive = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    if (isDeleting) {
        ConfirmDialog(
            title = Str.deleteTitle(remote.name),
            text = Str.deleteText(),
            confirm = Str.delete(),
            onConfirm = onDelete,
            onDismiss = { isDeleting = false },
        )
    }
}

@Composable
private fun LayoutEditor(
    remote: RemoteDataDBModel,
    textOnly: Boolean,
    onTest: (IRPattern) -> Unit,
    onSave: (RemoteDataDBModel) -> Unit,
    onDiscard: () -> Unit,
) {
    var buttons by remember(remote.id) { mutableStateOf(remote.allButtons) }
    var layout by remember(remote.id) { mutableStateOf<GridLayout?>(null) }
    var initialLayout by remember(remote.id) { mutableStateOf<GridLayout?>(null) }
    var isAddingKey by remember { mutableStateOf(remote.isCustom && remote.allButtons.isEmpty()) }
    var isResizing by remember { mutableStateOf(false) }
    var isLeaving by remember { mutableStateOf(false) }
    val hasChanges = layout != initialLayout || buttons != remote.allButtons

    fun leave() {
        if (hasChanges) isLeaving = true else onDiscard()
    }
    BackHandler { leave() }

    ScreenScaffold(
        title = Str.editLayout(),
        onBack = ::leave,
        usesRail = true,
        actions = {
            if (remote.isCustom) {
                IconButton(onClick = { isAddingKey = true }) {
                    Icon(Icons.Rounded.Add, Str.addKey())
                }
            }
            IconButton(onClick = { isResizing = true }) {
                Icon(Icons.Rounded.GridOn, Str.gridSize())
            }
            IconButton(
                onClick = { layout?.let { onSave(remote.withLayout(it, buttons)) } },
            ) { Icon(Icons.Rounded.Check, Str.save()) }
        },
    ) { padding ->
        BoxWithConstraints(Modifier.padding(padding).fillMaxSize()) {
            val stored = rememberLayout(
                remote,
                constraints.maxWidth.toFloat(),
                constraints.maxHeight.toFloat(),
            )
            LaunchedEffect(Unit) {
                if (layout == null) {
                    layout = stored
                    initialLayout = stored
                }
            }
            val current = layout ?: return@BoxWithConstraints
            KeyGridEditor(
                keys = remember(buttons) { buttons.map { it.toGridKey() } },
                layout = current,
                onChange = { layout = it },
                onDelete = if (remote.isCustom) {
                    { id -> buttons = buttons.filterNot { it.id == id } }
                } else {
                    null
                },
                textOnly = textOnly,
            )
        }
    }

    if (isAddingKey) {
        CustomKeySheet(
            onTest = onTest,
            onAdd = { name, pattern ->
                val button = RemoteButtonDBModel(
                    offsetX = 0f,
                    offsetY = 0f,
                    name = name,
                    irPattern = pattern,
                )
                buttons = buttons + button
                layout = layout?.add(button.id)
                isAddingKey = false
            },
            onDismiss = { isAddingKey = false },
        )
    }
    val current = layout
    if (isResizing && current != null) {
        GridSizeSheet(current, { layout = it }) { isResizing = false }
    }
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
fun GridSizeSheet(layout: GridLayout, onChange: (GridLayout) -> Unit, onDismiss: () -> Unit) {
    AppSheet(Str.gridSize(), onDismiss) {
        GridSizeSlider(Str.columns(layout.cols), layout.cols, GridLayout.COLS) {
            onChange(layout.resize(it, layout.rows))
        }
        GridSizeSlider(Str.rows(layout.rows), layout.rows, GridLayout.ROWS) {
            onChange(layout.resize(layout.cols, it))
        }
        Text(
            Str.gridSizeText(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GridSizeSlider(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.titleSmall)
        Slider(
            value = value.toFloat(),
            onValueChange = { if (it.roundToInt() != value) onChange(it.roundToInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = range.last - range.first - 1,
        )
    }
}
