package com.monuk7735.nope.remote.ui.library

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.monuk7735.nope.remote.SettingsActivity
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.integrated.L
import com.monuk7735.nope.remote.models.database.RemoteButtonDBModel
import com.monuk7735.nope.remote.repository.IrRemote
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.ui.components.EmptyState
import com.monuk7735.nope.remote.ui.components.NavigationRow
import com.monuk7735.nope.remote.ui.components.PrimaryButton
import com.monuk7735.nope.remote.ui.components.QuietButton
import com.monuk7735.nope.remote.ui.components.ScreenScaffold
import com.monuk7735.nope.remote.ui.components.SectionTitle
import com.monuk7735.nope.remote.ui.components.SettingsCard
import com.monuk7735.nope.remote.ui.components.StableText
import com.monuk7735.nope.remote.ui.components.isShortScreen
import com.monuk7735.nope.remote.ui.remote.SheetTextField
import com.monuk7735.nope.remote.viewmodels.AddRemoteViewModel
import com.monuk7735.nope.remote.viewmodels.AddRemoteViewModel.Content
import com.monuk7735.nope.remote.viewmodels.AddRemoteViewModel.Step

@Composable
fun AddRemoteScreen(viewModel: AddRemoteViewModel, onSaved: (Int) -> Unit, onClose: () -> Unit) {
    val step by viewModel.step.collectAsStateWithLifecycle()
    LifecycleStartEffect(viewModel) {
        viewModel.refreshDatabases()
        onStopOrDispose { }
    }
    fun back() {
        if (!viewModel.goBack()) onClose()
    }
    BackHandler(step != Step.Types) { back() }

    when (val current = step) {
        Step.Types -> TypesStep(viewModel, ::back)
        is Step.Brands -> NamesStep(viewModel, current.type, ::back) {
            viewModel.goTo(Step.Remotes(current.type, it))
        }
        is Step.Remotes -> RemotesStep(viewModel, current.brand, onSaved, ::back)
        Step.Custom -> CustomStep(viewModel, onSaved, ::back)
    }
}

@Composable
private fun TypesStep(viewModel: AddRemoteViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val databases by viewModel.databases.collectAsStateWithLifecycle()
    val selected by viewModel.selected.collectAsStateWithLifecycle()
    val installed = databases
    ScreenScaffold(Str.addIrRemote(), onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            when {
                installed == null -> Loading()
                installed.isEmpty() -> EmptyState(
                    Icons.Rounded.CloudDownload,
                    Str.noDatabase(),
                    Str.noDatabaseText(),
                ) {
                    PrimaryButton(
                        Str.downloadDatabase(),
                        { context.startActivity(SettingsActivity.databasesIntent(context)) },
                        icon = Icons.Rounded.CloudDownload,
                    )
                    QuietButton(
                        Str.createOwnRemote(),
                        { viewModel.goTo(Step.Custom) },
                        icon = Icons.Rounded.Tune,
                    )
                }
                else -> {
                    if (installed.size > 1) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp),
                        ) {
                            for (database in installed) {
                                FilterChip(
                                    database.info == selected,
                                    { viewModel.select(database.info) },
                                    { Text(database.info.title) },
                                )
                            }
                        }
                    }
                    NameList(viewModel, Str.searchTypes(), onSelect = {
                        viewModel.goTo(Step.Brands(it))
                    }) {
                        SettingsCard {
                            NavigationRow(
                                Str.createOwnRemote(),
                                { viewModel.goTo(Step.Custom) },
                                detail = Str.createOwnRemoteDetail(),
                                icon = Icons.Rounded.Tune,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NamesStep(
    viewModel: AddRemoteViewModel,
    title: String,
    onBack: () -> Unit,
    onSelect: (String) -> Unit,
) = ScreenScaffold(title, onBack) { padding ->
    Column(Modifier.padding(padding).fillMaxSize()) {
        NameList(viewModel, Str.searchBrands(), onSelect)
    }
}

/** Device types people look for most. Databases use slightly different names for them. */
private val COMMON_TYPES = listOf(
    "tv", "tvs", "television", "set top box", "set-top box", "cable box", "box", "stb",
    "air conditioner", "ac", "fan", "fans", "projector", "projectors", "dvd", "dvd player",
    "blu-ray", "receiver", "audio", "soundbar", "speakers", "amplifier", "led lighting", "camera",
)

/** Puts what the user most likely means first: common types, then exact and leading matches. */
internal fun rankNames(names: List<String>, query: String): List<String> {
    val text = query.trim().lowercase()
    if (text.isEmpty()) {
        return names.sortedBy { name ->
            COMMON_TYPES.indexOf(name.lowercase()).let { if (it < 0) Int.MAX_VALUE else it }
        }
    }
    return names.filter { it.contains(text, ignoreCase = true) }.sortedBy {
        val name = it.lowercase()
        when {
            name == text -> 0
            name.startsWith(text) -> 1
            else -> 2
        }
    }
}

@Composable
private fun NameList(
    viewModel: AddRemoteViewModel,
    searchHint: String,
    onSelect: (String) -> Unit,
    header: (@Composable () -> Unit)? = null,
) {
    val names by viewModel.names.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    when (val content = names) {
        Content.Loading -> Loading()
        is Content.Failed -> Failure(content.reason)
        is Content.Ready -> {
            val matches = remember(content, query) { rankNames(content.value, query) }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(searchHint) },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(280.dp),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (header != null && query.isBlank()) {
                    item(span = { GridItemSpan(maxLineSpan) }) { header() }
                }
                items(matches, key = { it }) { name ->
                    SettingsCard { NavigationRow(name, { onSelect(name) }) }
                }
                if (matches.isEmpty()) {
                    item {
                        Text(
                            Str.nothingFound(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Loading(progress: Float? = null) =
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (progress == null || progress <= 0f) {
            CircularProgressIndicator()
        } else {
            CircularProgressIndicator(progress = { progress })
        }
    }

@Composable
private fun Failure(reason: String?) =
    EmptyState(Icons.Rounded.ErrorOutline, Str.cannotRead(), reason.orEmpty())

/** Lets the user try one candidate after the other until the device responds. */
@Composable
private fun RemotesStep(
    viewModel: AddRemoteViewModel,
    brand: String,
    onSaved: (Int) -> Unit,
    onBack: () -> Unit,
) {
    val content by viewModel.remotes.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    var index by rememberSaveable(brand) { mutableIntStateOf(0) }
    val remotes = (content as? Content.Ready)?.value.orEmpty()
    val remote = remotes.getOrNull(index)
    var showsNames by rememberSaveable { mutableStateOf(false) }
    val isShort = isShortScreen()
    val controls: @Composable () -> Unit = {
        CandidateBar(
            index,
            remotes.size,
            onSelect = { index = it },
            onSave = { remote?.let { viewModel.save(it, onSaved) } },
        )
    }

    ScreenScaffold(
        title = brand,
        onBack = onBack,
        usesRail = true,
        actions = {
            IconButton({ showsNames = !showsNames }) {
                Icon(
                    if (showsNames) Icons.Rounded.GridView else Icons.Rounded.TextFields,
                    if (showsNames) Str.showIcons() else Str.showNames(),
                )
            }
        },
        bottomBar = { if (remote != null && !isShort) controls() },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            when (val current = content) {
                Content.Loading -> Loading(progress)
                is Content.Failed -> Failure(current.reason)
                is Content.Ready -> if (remote == null) {
                    EmptyState(Icons.Rounded.SearchOff, Str.nothingFound(), Str.noCodesText())
                } else if (isShort) {
                    Row {
                        Column(Modifier.width(250.dp).verticalScroll(rememberScrollState())) {
                            CandidateInfo(remote, viewModel.hasIrEmitter)
                            controls()
                        }
                        RemotePreview(remote, showsNames, viewModel::transmit)
                    }
                } else {
                    CandidateInfo(remote, viewModel.hasIrEmitter)
                    RemotePreview(remote, showsNames, viewModel::transmit)
                }
            }
        }
    }
}

@Composable
private fun CandidateInfo(remote: IrRemote, hasIrEmitter: Boolean) {
    Column(Modifier.padding(horizontal = 20.dp)) {
        // One line, so that the keys below stay where they are from one candidate to the next.
        Text(
            Str.modelWithKeys(remote.model, remote.buttons.size),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            if (hasIrEmitter) Str.tryKeys() else Str.noIrEmitter(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RemotePreview(
    remote: IrRemote,
    textOnly: Boolean,
    onPress: (IRPattern, Boolean) -> Unit,
) {
    val buttons = remember(remote) {
        remote.buttons.map { (name, pattern) ->
            RemoteButtonDBModel(
                id = name,
                offsetX = 0f,
                offsetY = 0f,
                name = name,
                irPattern = pattern,
            )
        }
    }
    KeyGrid(
        keys = remember(buttons) { buttons.map { it.toGridKey() } },
        layout = remember(buttons) { StandardLayout.arrange(buttons) },
        onPress = { id, isRepeat -> remote.buttons[id]?.let { onPress(it, isRepeat) } },
        textOnly = textOnly,
        modifier = Modifier.padding(8.dp),
    )
}

@Composable
private fun CandidateBar(index: Int, count: Int, onSelect: (Int) -> Unit, onSave: () -> Unit) {
    val stepper: @Composable () -> Unit = {
        IconButton({ onSelect(index - 1) }, enabled = index > 0) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, Str.previous())
        }
        // Keeps its width, so that the arrows do not move away while stepping through.
        StableText(
            "${index + 1} / $count",
            variants = listOf("$count / $count".replace(Regex("[0-9]"), "0")),
            style = MaterialTheme.typography.titleSmall,
            alignment = Alignment.Center,
        )
        IconButton({ onSelect(index + 1) }, enabled = index < count - 1) {
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, Str.next())
        }
    }
    if (isShortScreen()) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) { stepper() }
            PrimaryButton(Str.itWorks(), onSave, Modifier.fillMaxWidth())
        }
    } else {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            stepper()
            PrimaryButton(Str.itWorks(), onSave, Modifier.weight(1f).padding(start = 12.dp))
        }
    }
}

/** The value is stored and matched against icons, so it stays English. */
private val DEVICE_TYPES: List<Pair<String, L>> = listOf(
    "TV" to Str.tv,
    "Set-Top Box" to Str.box,
    "Air Conditioner" to Str.typeAirConditioner,
    "Audio" to Str.typeAudio,
    "Light" to Str.typeLight,
    "Fan" to Str.typeFan,
    "Projector" to Str.typeProjector,
    "Camera" to Str.typeCamera,
    "Custom" to Str.typeOther,
)

@Composable
private fun CustomStep(viewModel: AddRemoteViewModel, onSaved: (Int) -> Unit, onBack: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var brand by rememberSaveable { mutableStateOf("") }
    var model by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf(DEVICE_TYPES.first().first) }
    var typeName by rememberSaveable { mutableStateOf("") }
    val isOtherType = type == DEVICE_TYPES.last().first

    ScreenScaffold(Str.createOwnRemote(), onBack) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
        ) {
            Text(
                Str.createOwnRemoteText(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SheetTextField(name, { name = it.take(40) }, Str.name())
            SheetTextField(brand, { brand = it.take(40) }, Str.brandOptional())
            SheetTextField(model, { model = it.take(40) }, Str.modelOptional())
            SectionTitle(Str.deviceType())
            Column {
                for (row in DEVICE_TYPES.chunked(3)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for ((value, label) in row) {
                            FilterChip(
                                type == value,
                                { type = value },
                                {
                                    Text(
                                        label(),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            if (isOtherType) {
                SheetTextField(typeName, { typeName = it.take(40) }, Str.typeNameOptional())
            }
            PrimaryButton(
                Str.create(),
                {
                    val chosen = typeName.trim().takeIf { isOtherType && it.isNotEmpty() } ?: type
                    viewModel.createCustom(name, brand, model, chosen, onSaved)
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
