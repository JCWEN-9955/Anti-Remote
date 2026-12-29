package com.monuk7735.nope.remote.ui.library

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monuk7735.nope.remote.AddEditMacroActivity
import com.monuk7735.nope.remote.AddRemoteActivity
import com.monuk7735.nope.remote.AndroidTvRemoteActivity
import com.monuk7735.nope.remote.RemoteControlActivity
import com.monuk7735.nope.remote.models.database.MacroDataDBModel
import com.monuk7735.nope.remote.models.database.RemoteDataDBModel
import com.monuk7735.nope.remote.models.database.SavedTvDeviceDBModel
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.AppSheet
import com.monuk7735.nope.remote.ui.components.ConfirmDialog
import com.monuk7735.nope.remote.ui.components.EmptyState
import com.monuk7735.nope.remote.ui.components.NavigationRow
import com.monuk7735.nope.remote.ui.components.PrimaryButton
import com.monuk7735.nope.remote.ui.components.ScreenScaffold
import com.monuk7735.nope.remote.ui.components.SectionTitle
import com.monuk7735.nope.remote.ui.components.SegmentedChoice
import com.monuk7735.nope.remote.ui.components.SettingsCard
import com.monuk7735.nope.remote.ui.components.SwitchRow
import com.monuk7735.nope.remote.ui.components.isShortScreen
import com.monuk7735.nope.remote.ui.remote.NearbyDevices
import com.monuk7735.nope.remote.ui.remote.SheetTextField
import com.monuk7735.nope.remote.ui.remote.isPlausibleHost
import com.monuk7735.nope.remote.utils.HomeSection
import com.monuk7735.nope.remote.utils.HomeSectionItem
import com.monuk7735.nope.remote.utils.HomeSectionsManager
import com.monuk7735.nope.remote.viewmodels.AndroidTvViewModel
import com.monuk7735.nope.remote.viewmodels.IrRemoteViewModel
import com.monuk7735.nope.remote.viewmodels.LibraryViewModel
import com.monuk7735.nope.remote.viewmodels.MacroViewModel

fun Context.openIrRemote(id: Int) = startActivity(
    Intent(this, RemoteControlActivity::class.java)
        .putExtra(IrRemoteViewModel.EXTRA_REMOTE_ID, id),
)

private fun Context.openMacro(id: Int) = startActivity(
    Intent(this, AddEditMacroActivity::class.java).putExtra(MacroViewModel.EXTRA_MACRO_ID, id),
)

private fun Context.openTv(name: String, host: String) = startActivity(
    Intent(this, AndroidTvRemoteActivity::class.java)
        .putExtra(AndroidTvViewModel.EXTRA_HOST, host)
        .putExtra(AndroidTvViewModel.EXTRA_NAME, name),
)

/** What the user is about to delete. */
private class Deletion(val name: String, val run: () -> Unit)

@Composable
fun LibraryScreen(viewModel: LibraryViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var showsMacros by rememberSaveable { mutableStateOf(false) }
    var isAdding by rememberSaveable { mutableStateOf(false) }
    var isAddingTv by rememberSaveable { mutableStateOf(false) }
    var isArranging by rememberSaveable { mutableStateOf(false) }
    var deletion by remember { mutableStateOf<Deletion?>(null) }

    val remotes by viewModel.remotes.collectAsStateWithLifecycle()
    val tvs by viewModel.tvs.collectAsStateWithLifecycle()
    val macros by viewModel.macros.collectAsStateWithLifecycle()
    val isEmpty =
        if (showsMacros) macros.isNullOrEmpty() else remotes.isNullOrEmpty() && tvs.isEmpty()

    ScreenScaffold(
        title = Str.library(),
        onBack = onBack,
        actions = {
            if (!showsMacros) {
                IconButton(onClick = { isArranging = true }) {
                    Icon(Icons.Rounded.Tune, Str.arrangeSections())
                }
            }
        },
        floatingActionButton = {
            // An empty list already offers the same action in its center.
            if (isEmpty) return@ScreenScaffold
            ExtendedFloatingActionButton(
                text = { Text(if (showsMacros) Str.newMacro() else Str.add()) },
                // The button hides its text from screen readers and relies on the icon.
                icon = {
                    Icon(Icons.Rounded.Add, if (showsMacros) Str.newMacro() else Str.add())
                },
                onClick = { if (showsMacros) context.openMacro(0) else isAdding = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            SegmentedChoice(
                options = listOf(false to Str.remotes(), true to Str.macros()),
                selected = showsMacros,
                onSelect = { showsMacros = it },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            )
            if (showsMacros) {
                Macros(viewModel, onAdd = { context.openMacro(0) })
            } else {
                Remotes(
                    viewModel,
                    onAdd = { isAdding = true },
                    onDelete = { deletion = it },
                )
            }
        }
    }

    if (isAdding) {
        AddSheet(
            hasIrEmitter = viewModel.hasIrEmitter,
            onAddRemote = {
                isAdding = false
                context.startActivity(Intent(context, AddRemoteActivity::class.java))
            },
            onAddTv = {
                isAdding = false
                isAddingTv = true
            },
            onDismiss = { isAdding = false },
        )
    }
    if (isAddingTv) {
        AddTvSheet(
            onSelect = { name, host ->
                isAddingTv = false
                viewModel.saveTv(name, host)
                context.openTv(name, host)
            },
            onDismiss = { isAddingTv = false },
        )
    }
    if (isArranging) {
        val sections by viewModel.sections.collectAsStateWithLifecycle()
        SectionsSheet(sections, viewModel::updateSections, onDismiss = { isArranging = false })
    }
    deletion?.let { pending ->
        ConfirmDialog(
            title = Str.deleteTitle(pending.name),
            text = Str.deleteText(),
            confirm = Str.delete(),
            onConfirm = {
                deletion = null
                pending.run()
            },
            onDismiss = { deletion = null },
        )
    }
}

@Composable
private fun Remotes(viewModel: LibraryViewModel, onAdd: () -> Unit, onDelete: (Deletion) -> Unit) {
    val context = LocalContext.current
    val remotes by viewModel.remotes.collectAsStateWithLifecycle()
    val tvs by viewModel.tvs.collectAsStateWithLifecycle()
    val sections by viewModel.sections.collectAsStateWithLifecycle()
    val shown = sections.filter { it.isEnabled }.map { it.section }
    val saved = remotes
    if (saved == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    val isEmpty = (HomeSection.IR !in shown || saved.isEmpty()) &&
        (HomeSection.WIFI !in shown || tvs.isEmpty())
    if (isEmpty) {
        EmptyState(Icons.Rounded.SettingsRemote, Str.noRemotes(), Str.noRemotesText()) {
            PrimaryButton(Str.add(), onAdd, icon = Icons.Rounded.Add)
        }
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 100.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        for (section in shown) {
            when (section) {
                HomeSection.WIFI -> tvSection(tvs, context, viewModel, onDelete)
                HomeSection.IR -> irSection(saved, context, viewModel, onDelete)
            }
        }
    }
}

private fun LazyGridScope.header(key: String, title: @Composable () -> String) =
    item(key = key, span = { GridItemSpan(maxLineSpan) }) {
        SectionTitle(title(), Modifier.padding(top = 8.dp))
    }

private fun LazyGridScope.tvSection(
    tvs: List<SavedTvDeviceDBModel>,
    context: Context,
    viewModel: LibraryViewModel,
    onDelete: (Deletion) -> Unit,
) {
    if (tvs.isEmpty()) return
    header("tvs") { Str.wifiTvs() }
    items(tvs, key = { "tv${it.id}" }) { tv ->
        RemoteCard(
            tv.name,
            tv.host,
            Icons.Rounded.Tv,
            onClick = { context.openTv(tv.name, tv.host) },
            onLongClick = { onDelete(Deletion(tv.name) { viewModel.deleteTv(tv) }) },
        )
    }
}

private fun LazyGridScope.irSection(
    remotes: List<RemoteDataDBModel>,
    context: Context,
    viewModel: LibraryViewModel,
    onDelete: (Deletion) -> Unit,
) {
    if (remotes.isEmpty()) return
    header("ir") { Str.irRemotes() }
    items(remotes, key = { "ir${it.id}" }) { remote ->
        RemoteCard(
            remote.name,
            "${remote.brand} · ${remote.type}",
            remote.getIcon(),
            onClick = { context.openIrRemote(remote.id) },
            onLongClick = { onDelete(Deletion(remote.name) { viewModel.deleteRemote(remote) }) },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RemoteCard(
    name: String,
    detail: String,
    icon: ImageVector,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isShortScreen()) 104.dp else 128.dp)
            .clip(MaterialTheme.shapes.large)
            .combinedClickable(
                role = Role.Button,
                onLongClickLabel = Str.delete(),
                onLongClick = onLongClick,
                onClick = onClick,
            ),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, modifier = Modifier.size(28.dp))
            Column {
                Text(
                    name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun Macros(viewModel: LibraryViewModel, onAdd: () -> Unit) {
    val context = LocalContext.current
    val macros by viewModel.macros.collectAsStateWithLifecycle()
    val runningId by viewModel.runningMacroId.collectAsStateWithLifecycle()
    val saved = macros ?: return
    if (saved.isEmpty()) {
        EmptyState(Icons.Rounded.AutoAwesomeMotion, Str.noMacros(), Str.noMacrosText()) {
            PrimaryButton(Str.newMacro(), onAdd, icon = Icons.Rounded.Add)
        }
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(300.dp),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 100.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        if (!viewModel.hasIrEmitter) {
            item(key = "no-emitter", span = { GridItemSpan(maxLineSpan) }) {
                Text(Str.noIrEmitter(), color = MaterialTheme.colorScheme.error)
            }
        }
        items(saved, key = { it.id }) { macro ->
            MacroCard(
                macro,
                canRun = viewModel.hasIrEmitter,
                isRunning = macro.id == runningId,
                onRun = { viewModel.toggleMacro(macro) },
                onEdit = { context.openMacro(macro.id) },
            )
        }
    }
}

@Composable
private fun MacroCard(
    macro: MacroDataDBModel,
    canRun: Boolean,
    isRunning: Boolean,
    onRun: () -> Unit,
    onEdit: () -> Unit,
) {
    Surface(
        onClick = onRun,
        enabled = canRun,
        shape = MaterialTheme.shapes.large,
        color = if (isRunning) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
        ) {
            Icon(
                if (isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                if (isRunning) Str.stop() else Str.run(),
                tint = LocalContentColor.current.copy(alpha = if (canRun) 1f else 0.38f),
            )
            Column(Modifier.weight(1f)) {
                Text(macro.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    Str.stepCount(macro.macroUnits.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, Str.edit()) }
        }
    }
}

@Composable
private fun AddSheet(
    hasIrEmitter: Boolean,
    onAddRemote: () -> Unit,
    onAddTv: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppSheet(Str.add(), onDismiss) {
        SettingsCard {
            NavigationRow(
                Str.irRemote(),
                onAddRemote,
                detail = if (hasIrEmitter) Str.irRemoteDetail() else Str.noIrEmitter(),
                icon = Icons.Rounded.SettingsRemote,
            )
            NavigationRow(
                Str.wifiTv(),
                onAddTv,
                detail = Str.wifiTvDetail(),
                icon = Icons.Rounded.Tv,
            )
        }
    }
}

@Composable
private fun AddTvSheet(onSelect: (name: String, host: String) -> Unit, onDismiss: () -> Unit) {
    var host by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    AppSheet(Str.wifiTv(), onDismiss) {
        NearbyDevices("") { onSelect(it.name, it.host) }
        SectionTitle(Str.enterAddress())
        SheetTextField(
            host,
            { host = it },
            Str.address(),
            placeholder = "192.168.1.100",
            isError = host.isNotEmpty() && !isPlausibleHost(host),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
        SheetTextField(name, { name = it.take(40) }, Str.tvNameOptional())
        PrimaryButton(
            Str.connect(),
            { onSelect(name.trim().ifEmpty { "Android TV" }, host.trim()) },
            enabled = isPlausibleHost(host),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SectionsSheet(
    sections: List<HomeSectionItem>,
    onChange: (List<HomeSectionItem>) -> Unit,
    onDismiss: () -> Unit,
) {
    AppSheet(Str.arrangeSections(), onDismiss) {
        SettingsCard {
            sections.forEachIndexed { index, item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        SwitchRow(
                            if (item.section ==
                                HomeSection.WIFI
                            ) {
                                Str.wifiTvs()
                            } else {
                                Str.irRemotes()
                            },
                            checked = item.isEnabled,
                            onChange = { isEnabled ->
                                val isAllowed = HomeSectionsManager.canToggleSection(
                                    sections,
                                    item.section,
                                    isEnabled,
                                )
                                if (isAllowed) {
                                    onChange(
                                        sections.map {
                                            if (it == item) it.copy(isEnabled = isEnabled) else it
                                        },
                                    )
                                }
                            },
                        )
                    }
                    IconButton(onClick = { onChange(sections.reversed()) }) {
                        Icon(
                            if (index == 0) {
                                Icons.Rounded.ArrowDownward
                            } else {
                                Icons.Rounded.ArrowUpward
                            },
                            if (index == 0) Str.moveDown() else Str.moveUp(),
                        )
                    }
                }
            }
        }
    }
}
