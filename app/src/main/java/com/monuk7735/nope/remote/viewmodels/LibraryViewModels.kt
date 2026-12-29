package com.monuk7735.nope.remote.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.monuk7735.nope.remote.database.RemoteDatabase
import com.monuk7735.nope.remote.infrared.IRController
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.integrated.KeyPreferences
import com.monuk7735.nope.remote.integrated.SettingsStore
import com.monuk7735.nope.remote.models.custom.macros.MacroTransmit
import com.monuk7735.nope.remote.models.database.MacroDataDBModel
import com.monuk7735.nope.remote.models.database.RemoteButtonDBModel
import com.monuk7735.nope.remote.models.database.RemoteDataDBModel
import com.monuk7735.nope.remote.models.database.SavedTvDeviceDBModel
import com.monuk7735.nope.remote.repository.IrDatabase
import com.monuk7735.nope.remote.repository.IrRemote
import com.monuk7735.nope.remote.repository.WifiRemoteRepository
import com.monuk7735.nope.remote.service.RepoDownloadManager.RepositoryInfo
import com.monuk7735.nope.remote.ui.library.StandardLayout
import com.monuk7735.nope.remote.ui.library.withLayout
import com.monuk7735.nope.remote.utils.HomeSectionItem
import com.monuk7735.nope.remote.utils.HomeSectionsManager
import com.monuk7735.nope.remote.utils.VibrationHelper
import java.util.Date
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Common ground of the screens that work with infrared remotes. */
abstract class IrViewModel(application: Application) : AndroidViewModel(application) {
    protected val database = RemoteDatabase.getDatabase(application)
    private val store = SettingsStore.get(application)
    protected val infrared: IRController? = IRController.create(application)

    val hasIrEmitter: Boolean = infrared != null
    val keyPreferences: StateFlow<KeyPreferences> = store.keyPreferences

    protected fun <T> Flow<T>.state(initial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)

    fun transmit(pattern: IRPattern, isRepeat: Boolean = false) {
        if (isRepeat && infrared?.isBusy == true) return
        if (!isRepeat) VibrationHelper.click(getApplication())
        infrared?.transmitAll(listOf(pattern))
    }
}

/** The library: saved infrared remotes, Wi-Fi TVs and macros. */
class LibraryViewModel(application: Application) : IrViewModel(application) {
    private val wifiRemotes = WifiRemoteRepository(database.wifiRemoteDao())

    /** Null while loading, so an empty library does not flash up first. */
    val remotes: StateFlow<List<RemoteDataDBModel>?> =
        database.remoteDao().getAllRemotes().map<_, List<RemoteDataDBModel>?> { it }.state(null)
    val macros: StateFlow<List<MacroDataDBModel>?> =
        database.macroDao().getAllMacros().map<_, List<MacroDataDBModel>?> { it }.state(null)
    val tvs: StateFlow<List<SavedTvDeviceDBModel>> =
        wifiRemotes.allWifiRemotes.state(emptyList())

    private val _sections = MutableStateFlow(HomeSectionsManager.getSections(application))
    val sections: StateFlow<List<HomeSectionItem>> = _sections.asStateFlow()

    private val _runningMacroId = MutableStateFlow<Int?>(null)
    val runningMacroId: StateFlow<Int?> = _runningMacroId.asStateFlow()
    private var macroJob: Job? = null

    fun updateSections(sections: List<HomeSectionItem>) {
        _sections.value = sections
        HomeSectionsManager.saveSections(getApplication(), sections)
    }

    fun saveTv(name: String, host: String) {
        viewModelScope.launch { wifiRemotes.saveWifiRemote(name, host) }
    }

    fun deleteTv(tv: SavedTvDeviceDBModel) {
        viewModelScope.launch { wifiRemotes.deleteWifiRemote(tv) }
    }

    fun deleteRemote(remote: RemoteDataDBModel) {
        viewModelScope.launch { database.remoteDao().deleteRemote(remote) }
    }

    /** Starts a macro, or stops the one that is running. */
    fun toggleMacro(macro: MacroDataDBModel) {
        val wasRunning = _runningMacroId.value == macro.id
        macroJob?.cancel()
        _runningMacroId.value = null
        if (wasRunning) return
        macroJob = viewModelScope.launch {
            _runningMacroId.value = macro.id
            try {
                macro.execute(infrared)
            } finally {
                if (_runningMacroId.value == macro.id) _runningMacroId.value = null
            }
        }
    }
}

/** One remote from the library. */
class IrRemoteViewModel(application: Application, savedState: SavedStateHandle) :
    IrViewModel(application) {
    private val remoteId: Int = savedState[EXTRA_REMOTE_ID] ?: 0

    sealed class State {
        object Loading : State()
        object Missing : State()
        data class Ready(val remote: RemoteDataDBModel) : State()
    }

    val state: StateFlow<State> = database.remoteDao().getRemote(remoteId)
        .map { if (it == null) State.Missing else State.Ready(it) }
        .state(State.Loading)

    fun save(remote: RemoteDataDBModel) {
        viewModelScope.launch { database.remoteDao().updateRemote(remote) }
    }

    fun delete(remote: RemoteDataDBModel) {
        viewModelScope.launch { database.remoteDao().deleteRemote(remote) }
    }

    companion object {
        const val EXTRA_REMOTE_ID = "remote_id"
    }
}

/** Finds a remote in the downloaded databases, or creates an empty one. */
class AddRemoteViewModel(application: Application) : IrViewModel(application) {

    sealed class Step {
        object Types : Step()
        data class Brands(val type: String) : Step()
        data class Remotes(val type: String, val brand: String) : Step()
        object Custom : Step()
    }

    sealed class Content<out T> {
        object Loading : Content<Nothing>()
        data class Ready<T>(val value: T) : Content<T>()
        data class Failed(val reason: String?) : Content<Nothing>()
    }

    private val _databases = MutableStateFlow<List<IrDatabase>?>(null)

    /** Installed databases, or null while the disk is being checked. */
    val databases: StateFlow<List<IrDatabase>?> = _databases.asStateFlow()

    private val _selected = MutableStateFlow<RepositoryInfo?>(null)
    val selected: StateFlow<RepositoryInfo?> = _selected.asStateFlow()

    private val _step = MutableStateFlow<Step>(Step.Types)
    val step: StateFlow<Step> = _step.asStateFlow()

    private val _names = MutableStateFlow<Content<List<String>>>(Content.Loading)

    /** Types or brands, depending on the current step. */
    val names: StateFlow<Content<List<String>>> = _names.asStateFlow()

    private val _remotes = MutableStateFlow<Content<List<IrRemote>>>(Content.Loading)
    val remotes: StateFlow<Content<List<IrRemote>>> = _remotes.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    private var loadJob: Job? = null

    /** Called whenever the screen appears, because databases may have been added meanwhile. */
    fun refreshDatabases() {
        viewModelScope.launch {
            val installed = withContext(Dispatchers.IO) {
                IrDatabase.all(getApplication()).filter { it.isInstalled() }
            }
            val isUnchanged = _databases.value?.map { it.info } == installed.map { it.info }
            if (isUnchanged) return@launch
            _databases.value = installed
            if (installed.none { it.info == _selected.value }) {
                _selected.value = installed.firstOrNull()?.info
                goTo(Step.Types)
            }
        }
    }

    fun select(info: RepositoryInfo) {
        if (_selected.value == info) return
        _selected.value = info
        goTo(Step.Types)
    }

    fun goTo(step: Step) {
        loadJob?.cancel()
        _step.value = step
        val source = _databases.value?.firstOrNull { it.info == _selected.value } ?: return
        when (step) {
            Step.Types -> load(_names) { source.types() }
            is Step.Brands -> load(_names) { source.brands(step.type) }
            is Step.Remotes -> {
                _progress.value = 0f
                load(_remotes) {
                    // Databases contain many fragments. The most complete remote is the best guess.
                    source.remotes(step.type, step.brand) { current, total ->
                        _progress.value = if (total > 0) current.toFloat() / total else 0f
                    }.sortedByDescending { it.buttons.size }
                }
            }
            Step.Custom -> Unit
        }
    }

    /** Returns false on the first step, where Back leaves the screen. */
    fun goBack(): Boolean {
        when (val current = _step.value) {
            Step.Types -> return false
            is Step.Brands, Step.Custom -> goTo(Step.Types)
            is Step.Remotes -> goTo(Step.Brands(current.type))
        }
        return true
    }

    private fun <T> load(target: MutableStateFlow<Content<T>>, block: suspend () -> T) {
        target.value = Content.Loading
        loadJob = viewModelScope.launch {
            target.value = try {
                Content.Ready(block())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Content.Failed(e.message)
            }
        }
    }

    /** Calls [onSaved] with the ID of the new remote. */
    fun save(remote: IrRemote, onSaved: (Int) -> Unit) {
        val buttons = remote.buttons.map { (name, pattern) ->
            RemoteButtonDBModel(offsetX = 0f, offsetY = 0f, name = name, irPattern = pattern)
        }
        val hasOwnName = remote.model.isNotBlank() && !remote.model.equals(remote.brand, true)
        val model = RemoteDataDBModel(
            id = 0,
            name = if (hasOwnName) "${remote.brand} ${remote.model}" else remote.brand,
            brand = remote.brand,
            type = remote.type,
            added = Date(),
            onScreenRemoteButtonDBS = emptyList(),
            offScreenRemoteButtonDBS = buttons,
            model = remote.model.ifBlank { null },
        ).withLayout(StandardLayout.arrange(buttons))
        saveRemote(model, onSaved)
    }

    fun createCustom(
        name: String,
        brand: String,
        model: String,
        type: String,
        onSaved: (Int) -> Unit,
    ) = saveRemote(
        RemoteDataDBModel(
            id = 0,
            name = name.trim(),
            brand = brand.trim().ifEmpty { "Custom" },
            type = type.trim(),
            added = Date(),
            onScreenRemoteButtonDBS = emptyList(),
            offScreenRemoteButtonDBS = emptyList(),
            preferCustomUi = false,
            model = model.trim().ifEmpty { null },
            isCustom = true,
        ),
        onSaved,
    )

    private fun saveRemote(remote: RemoteDataDBModel, onSaved: (Int) -> Unit) {
        viewModelScope.launch { onSaved(database.remoteDao().addRemote(remote).toInt()) }
    }
}

class MacroViewModel(application: Application, savedState: SavedStateHandle) :
    IrViewModel(application) {
    private val macroId: Int = savedState[EXTRA_MACRO_ID] ?: 0
    val isNew: Boolean = macroId == 0

    val remotes: StateFlow<List<RemoteDataDBModel>> =
        database.remoteDao().getAllRemotes().state(emptyList())

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    /** Steps with a key that stays the same while they are moved. */
    private val _steps = MutableStateFlow<List<Pair<Long, MacroTransmit>>>(emptyList())
    val steps: StateFlow<List<Pair<Long, MacroTransmit>>> = _steps.asStateFlow()

    private var nextKey = 0L
    private var testJob: Job? = null

    init {
        if (!isNew) {
            viewModelScope.launch {
                database.macroDao().getMacro(macroId)?.let { macro ->
                    _name.value = macro.name
                    _steps.value = macro.macroUnits.map { nextKey++ to it }
                }
            }
        }
    }

    fun setName(name: String) {
        _name.value = name
    }

    /** Replaces the step with [key], or adds a new one at the end. */
    fun putStep(key: Long?, remote: RemoteDataDBModel, button: RemoteButtonDBModel) {
        val step = MacroTransmit(button.name, remote.id, button.name, button.irPattern)
        _steps.value = if (key == null) {
            _steps.value + (nextKey++ to step)
        } else {
            _steps.value.map { if (it.first == key) key to step else it }
        }
    }

    fun removeStep(key: Long) {
        _steps.value = _steps.value.filterNot { it.first == key }
    }

    fun moveStep(from: Int, to: Int) {
        val steps = _steps.value
        if (from !in steps.indices || to !in steps.indices) return
        _steps.value = steps.toMutableList().apply { add(to, removeAt(from)) }
    }

    private fun current() =
        MacroDataDBModel(macroId, _name.value.trim(), _steps.value.map { it.second })

    fun test() {
        testJob?.cancel()
        testJob = viewModelScope.launch { current().execute(infrared) }
    }

    fun save(onDone: () -> Unit) {
        viewModelScope.launch {
            if (isNew) {
                database.macroDao().addMacro(current())
            } else {
                database.macroDao().updateMacro(current())
            }
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            database.macroDao().deleteMacro(current())
            onDone()
        }
    }

    companion object {
        const val EXTRA_MACRO_ID = "macro_id"
    }
}
