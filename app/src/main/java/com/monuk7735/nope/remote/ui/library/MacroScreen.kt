package com.monuk7735.nope.remote.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monuk7735.nope.remote.models.database.RemoteButtonDBModel
import com.monuk7735.nope.remote.models.database.RemoteDataDBModel
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.AppSheet
import com.monuk7735.nope.remote.ui.components.ConfirmDialog
import com.monuk7735.nope.remote.ui.components.NavigationRow
import com.monuk7735.nope.remote.ui.components.PrimaryButton
import com.monuk7735.nope.remote.ui.components.QuietButton
import com.monuk7735.nope.remote.ui.components.ScreenScaffold
import com.monuk7735.nope.remote.ui.remote.SheetTextField
import com.monuk7735.nope.remote.viewmodels.MacroViewModel

@Composable
fun MacroScreen(viewModel: MacroViewModel, onClose: () -> Unit) {
    val name by viewModel.name.collectAsStateWithLifecycle()
    val steps by viewModel.steps.collectAsStateWithLifecycle()
    val remotes by viewModel.remotes.collectAsStateWithLifecycle()
    var isAdding by rememberSaveable { mutableStateOf(false) }
    var replacedKey by rememberSaveable { mutableStateOf<Long?>(null) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }

    ScreenScaffold(
        title = if (viewModel.isNew) Str.newMacro() else Str.editMacro(),
        onBack = onClose,
        actions = {
            IconButton(viewModel::test, enabled = steps.isNotEmpty()) {
                Icon(Icons.Rounded.PlayArrow, Str.run())
            }
            if (!viewModel.isNew) {
                IconButton({ isDeleting = true }) {
                    Icon(Icons.Rounded.Delete, Str.delete(), tint = MaterialTheme.colorScheme.error)
                }
            }
        },
        bottomBar = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
                        ),
                    )
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                QuietButton(
                    Str.addStep(),
                    { isAdding = true },
                    icon = Icons.Rounded.Add,
                    modifier = Modifier.weight(1f),
                )
                PrimaryButton(
                    Str.save(),
                    { viewModel.save(onClose) },
                    enabled = name.isNotBlank() && steps.isNotEmpty(),
                    modifier = Modifier.weight(1f),
                )
            }
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            item { SheetTextField(name, viewModel::setName, Str.name()) }
            if (steps.isEmpty()) {
                item {
                    Text(
                        Str.noStepsText(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
            }
            itemsIndexed(steps, key = { _, step -> step.first }) { index, (key, step) ->
                StepRow(
                    number = index + 1,
                    button = step.sourceButtonName,
                    remote = remotes.find { it.id == step.sourceRemoteId }?.name,
                    onUp = { viewModel.moveStep(index, index - 1) }.takeIf { index > 0 },
                    onDown = { viewModel.moveStep(index, index + 1) }
                        .takeIf { index < steps.lastIndex },
                    onReplace = { replacedKey = key },
                    onRemove = { viewModel.removeStep(key) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }

    if (isAdding || replacedKey != null) {
        fun close() {
            isAdding = false
            replacedKey = null
        }
        StepSheet(
            remotes,
            onSelect = { remote, button ->
                viewModel.putStep(replacedKey, remote, button)
                close()
            },
            onDismiss = ::close,
        )
    }
    if (isDeleting) {
        ConfirmDialog(
            title = Str.deleteTitle(name),
            text = Str.deleteText(),
            confirm = Str.delete(),
            onConfirm = { viewModel.delete(onClose) },
            onDismiss = { isDeleting = false },
        )
    }
}

@Composable
private fun StepRow(
    number: Int,
    button: String,
    remote: String?,
    onUp: (() -> Unit)?,
    onDown: (() -> Unit)?,
    onReplace: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickable(onClickLabel = Str.replaceStep(), onClick = onReplace)
                .padding(start = 16.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
        ) {
            Text(
                "$number",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 10.dp).widthIn(min = 22.dp),
            )
            Column(Modifier.weight(1f)) {
                Text(button, style = MaterialTheme.typography.bodyLarge)
                Text(
                    remote ?: Str.remoteDeleted(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton({ onUp?.invoke() }, enabled = onUp != null) {
                Icon(Icons.Rounded.ArrowUpward, Str.moveUp())
            }
            IconButton({ onDown?.invoke() }, enabled = onDown != null) {
                Icon(Icons.Rounded.ArrowDownward, Str.moveDown())
            }
            IconButton(onRemove) { Icon(Icons.Rounded.Close, Str.removeName(button)) }
        }
    }
}

/** First the remote, then one of its keys. */
@Composable
private fun StepSheet(
    remotes: List<RemoteDataDBModel>,
    onSelect: (RemoteDataDBModel, RemoteButtonDBModel) -> Unit,
    onDismiss: () -> Unit,
) {
    var remote by remember { mutableStateOf(remotes.singleOrNull()) }
    val current = remote
    AppSheet(
        current?.name ?: Str.chooseRemote(),
        onDismiss,
        scrollable = false,
        fillsHeight = true,
    ) {
        if (remotes.isEmpty()) {
            Text(Str.noRemotesText(), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyColumn(Modifier.fillMaxWidth()) {
            if (current == null) {
                items(remotes, key = { it.id }) {
                    NavigationRow(it.name, { remote = it }, icon = it.getIcon())
                }
            } else {
                items(current.allButtons, key = { it.id }) { button ->
                    NavigationRow(
                        button.name,
                        { onSelect(current, button) },
                        icon = button.getIcon(),
                        trailing = {},
                    )
                }
            }
        }
    }
}
