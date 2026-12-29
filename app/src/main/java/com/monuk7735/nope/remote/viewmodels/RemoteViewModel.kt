package com.monuk7735.nope.remote.viewmodels

import android.app.Application
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage.RemoteKeyCode
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient.ConnectionState
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient.ErrorReason
import com.monuk7735.nope.remote.androidtv.ssl.AndroidTvSslManager
import com.monuk7735.nope.remote.database.RemoteDatabase
import com.monuk7735.nope.remote.infrared.IRController
import com.monuk7735.nope.remote.infrared.IrCodeSource
import com.monuk7735.nope.remote.infrared.RemoteKey
import com.monuk7735.nope.remote.infrared.SavedRemoteCodeSource
import com.monuk7735.nope.remote.infrared.patterns.IRPattern
import com.monuk7735.nope.remote.integrated.AppAccountRecord
import com.monuk7735.nope.remote.integrated.AppLinks
import com.monuk7735.nope.remote.integrated.AppShortcut
import com.monuk7735.nope.remote.integrated.HdmiSwitchMode
import com.monuk7735.nope.remote.integrated.IntegratedRemoteSettings
import com.monuk7735.nope.remote.integrated.L
import com.monuk7735.nope.remote.integrated.LinkTarget
import com.monuk7735.nope.remote.integrated.RemoteI18n
import com.monuk7735.nope.remote.integrated.ResolvedLang
import com.monuk7735.nope.remote.integrated.SettingsStore
import com.monuk7735.nope.remote.integrated.TransportMode
import com.monuk7735.nope.remote.integrated.TvShortcut
import com.monuk7735.nope.remote.integrated.resolveAppLanguage
import com.monuk7735.nope.remote.ui.Str
import com.monuk7735.nope.remote.utils.VibrationHelper
import java.util.UUID
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

enum class DeviceRole { BOX, TV }

/** The three shortcut rows. The TV has one for apps (Wi-Fi) and one for keys (infrared). */
enum class ShortcutRow { BOX_APPS, TV_APPS, TV_KEYS }

enum class MessageAction { SET_UP, PAIR, RECONNECT }

data class UiMessage(val text: String, val action: MessageAction? = null, val role: DeviceRole)

/** State and actions of the main remote. Survives rotation, so connections are not interrupted. */
@OptIn(ExperimentalCoroutinesApi::class)
class RemoteViewModel(application: Application, private val savedState: SavedStateHandle) :
    AndroidViewModel(application) {

    private val store = SettingsStore.get(application)
    val settings: StateFlow<IntegratedRemoteSettings> = store.settings

    private val infrared: IRController? = IRController.create(application)
    val hasIrEmitter: Boolean = infrared != null

    private val boxClient = AndroidTvClient(application)
    private val tvClient = AndroidTvClient(application)

    private val pairing = PairingController(application, viewModelScope)
    val pairingState: StateFlow<PairingState?> = pairing.state

    val role: StateFlow<DeviceRole> =
        savedState.getStateFlow(KEY_ROLE, DeviceRole.BOX.name).map { DeviceRole.valueOf(it) }
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                DeviceRole.valueOf(savedState[KEY_ROLE] ?: DeviceRole.BOX.name),
            )

    private val boxIr = irSource(DeviceRole.BOX)
    private val tvIr = irSource(DeviceRole.TV)

    /** Which device the volume keys reach at the moment, or null when there is none. */
    val volumeTarget: StateFlow<DeviceRole?> = combine(
        settings,
        boxClient.connectionState,
        tvClient.connectionState,
        tvIr,
    ) { _, _, _, _ -> resolveVolumeTarget(fromPhoneKeys = false) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 8)
    val messages: SharedFlow<UiMessage> = _messages.asSharedFlow()

    private val _signals = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** Emits whenever a command left the phone. Drives the pulse around the D-pad. */
    val signals: SharedFlow<Unit> = _signals.asSharedFlow()

    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()

    private val _isSearchOpen = MutableStateFlow(false)
    val isSearchOpen: StateFlow<Boolean> = _isSearchOpen.asStateFlow()

    private val isActive = MutableStateFlow(false)
    private var backgroundJob: Job? = null
    private var macroJob: Job? = null

    /** True while a macro presses keys on the TV whose effect depends on the page shown there. */
    private var isOperatingTv = false
    private var pendingSpokenText: String? = null

    /** Devices whose PIN dialog may open by itself. A dismissed dialog stays closed. */
    private val autoPairAllowed = mutableSetOf(DeviceRole.BOX, DeviceRole.TV)

    init {
        for (device in DeviceRole.entries) {
            viewModelScope.launch {
                combine(
                    settings,
                    isActive,
                    AndroidTvSslManager.identityVersion,
                ) { current, active, identity ->
                    val host = current.host(device).takeIf {
                        active && it.isNotBlank() && current.usesWifi(device)
                    }
                    host to identity
                }.distinctUntilChanged().collect { (host, _) ->
                    autoPairAllowed += device
                    if (host == null) client(device).disconnect() else client(device).connect(host)
                }
            }
            viewModelScope.launch {
                client(device).connectionState.collect { onConnectionChanged(device, it) }
            }
        }
    }

    private val _requestedDevice = MutableStateFlow<DeviceRole?>(null)

    /** A device whose setup another screen asked for. */
    val requestedDevice: StateFlow<DeviceRole?> = _requestedDevice.asStateFlow()

    fun requestDevice(device: DeviceRole?) {
        _requestedDevice.value = device
    }

    fun connectionState(device: DeviceRole): StateFlow<ConnectionState> =
        client(device).connectionState

    fun currentApp(device: DeviceRole): StateFlow<String?> = client(device).currentApp

    fun focusedField(device: DeviceRole): StateFlow<String?> = client(device).activeImeLabel

    private fun client(device: DeviceRole) = if (device == DeviceRole.BOX) boxClient else tvClient

    private fun irSource(device: DeviceRole): StateFlow<IrCodeSource?> {
        val dao = RemoteDatabase.getDatabase(getApplication()).remoteDao()
        return settings.map { it.irRemoteId(device) to it.builtInCodes(device) }
            .distinctUntilChanged()
            .flatMapLatest { (remoteId, builtIn): Pair<Int, IrCodeSource?> ->
                if (remoteId == 0) {
                    flowOf(builtIn)
                } else {
                    dao.getRemote(remoteId).map { it?.let(::SavedRemoteCodeSource) ?: builtIn }
                }
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, settings.value.builtInCodes(device))
    }

    private fun irSourceOf(device: DeviceRole): IrCodeSource? =
        (if (device == DeviceRole.BOX) boxIr else tvIr).value

    private val lang: ResolvedLang get() = resolveAppLanguage(settings.value.appLanguage)

    private fun message(
        text: L,
        vararg args: Any,
        action: MessageAction? = null,
        device: DeviceRole = role.value,
    ) {
        _messages.tryEmit(UiMessage(text.of(lang, *args), action, device))
    }

    private fun haptic() = VibrationHelper.click(getApplication())

    // region Lifecycle

    fun onStart() {
        backgroundJob?.cancel()
        if (!isActive.value) {
            isActive.value = true
            return
        }
        // Back after a short absence. Pick up connections that broke meanwhile.
        for (device in DeviceRole.entries) {
            val state = client(device).connectionState.value
            if (state is ConnectionState.Error && state.reason in RETRY_ON_RETURN) {
                reconnect(device)
            }
        }
    }

    /** Keeps the connection for a moment, so switching apps briefly does not interrupt it. */
    fun onStop() {
        backgroundJob?.cancel()
        backgroundJob = viewModelScope.launch {
            delay(BACKGROUND_GRACE_MS)
            LinkMonitor.isWatched.first { !it }
            isActive.value = false
        }
    }

    override fun onCleared() {
        pairing.cancel()
        boxClient.close()
        tvClient.close()
    }

    // endregion

    // region Connections

    private fun onConnectionChanged(device: DeviceRole, state: ConnectionState) {
        LinkMonitor.report(device, state)
        when (state) {
            ConnectionState.Connected -> {
                autoPairAllowed += device
                val pending = pendingSpokenText
                if (pending != null && device == role.value) {
                    pendingSpokenText = null
                    viewModelScope.launch {
                        delay(200L)
                        routeSpokenText(pending)
                    }
                }
            }
            ConnectionState.NeedsPairing -> {
                val mayOpen = device in autoPairAllowed &&
                    device == role.value &&
                    pairing.state.value == null
                if (mayOpen) {
                    startPairing(device)
                } else if (device == role.value && pairing.state.value == null) {
                    message(Str.notPaired, action = MessageAction.PAIR, device = device)
                }
            }
            is ConnectionState.Error -> if (device == role.value) {
                val action = if (Str.isIdentityError(state.reason)) {
                    MessageAction.PAIR
                } else {
                    MessageAction.RECONNECT
                }
                message(Str.connectionError(state.reason), action = action, device = device)
            }
            else -> Unit
        }
    }

    fun reconnect(device: DeviceRole) {
        val host = settings.value.host(device)
        if (host.isBlank() || !settings.value.usesWifi(device)) return
        autoPairAllowed += device
        client(device).connect(host)
    }

    fun startPairing(device: DeviceRole) {
        val current = settings.value
        val host = current.host(device)
        if (host.isBlank()) return
        // The TV accepts only one connection of this phone while it shows the PIN.
        client(device).disconnect()
        pairing.start(host, current.deviceName(device).of(lang)) {
            message(Str.paired, device = device)
            client(device).connect(host)
        }
    }

    fun submitPin(pin: String) = pairing.submit(pin)

    fun retryPairing() = pairing.retry()

    fun cancelPairing() {
        val host = pairing.state.value?.host
        pairing.cancel()
        if (host == null) return
        for (device in DeviceRole.entries.filter { settings.value.host(it) == host }) {
            autoPairAllowed -= device
            // An earlier pairing may still be valid. Otherwise this shows that one is needed.
            if (settings.value.usesWifi(device)) client(device).connect(host)
        }
    }

    fun setTransport(device: DeviceRole, mode: TransportMode) {
        haptic()
        store.update {
            if (device == DeviceRole.BOX) {
                it.copy(boxTransport = mode)
            } else {
                it.copy(tvTransport = mode)
            }
        }
    }

    fun update(transform: (IntegratedRemoteSettings) -> IntegratedRemoteSettings) =
        store.update(transform)

    // endregion

    // region Keys

    /** [isRepeat] is true for the events that follow while a key is held. */
    fun press(key: RemoteKey, isRepeat: Boolean = false) {
        when (key) {
            RemoteKey.VOLUME_UP, RemoteKey.VOLUME_DOWN -> {
                _isMuted.value = false
                val target = resolveVolumeTarget(fromPhoneKeys = false) ?: DeviceRole.TV
                pressOn(target, key, isRepeat)
            }
            RemoteKey.MUTE -> toggleMute()
            else -> pressOn(role.value, key, isRepeat)
        }
    }

    fun pressOn(device: DeviceRole, key: RemoteKey, isRepeat: Boolean = false): Boolean {
        if (!isRepeat) haptic()
        // Two hands on one remote do not work. The user takes over.
        if (isOperatingTv && key !in VOLUME_KEYS) macroJob?.cancel()
        if (!settings.value.usesWifi(device)) return sendInfrared(device, key, isRepeat)

        val code = ANDROID_TV_KEYS[key]
        if (code != null && client(device).sendKey(code)) {
            _signals.tryEmit(Unit)
            return true
        }
        // Most smart TVs also have an infrared receiver, which works without a network.
        val canFallBack = device == DeviceRole.TV &&
            infrared != null &&
            irSourceOf(device)?.patternsFor(key)?.isNotEmpty() == true
        if (canFallBack) return sendInfrared(device, key, isRepeat)
        if (!isRepeat) explainOffline(device)
        return false
    }

    private fun sendInfrared(device: DeviceRole, key: RemoteKey, isRepeat: Boolean): Boolean {
        val emitter = infrared
        val source = irSourceOf(device)
        if (emitter == null || source == null) {
            if (!isRepeat) {
                if (emitter == null) {
                    message(Str.noIrEmitter, device = device)
                } else {
                    message(Str.noIrCodes, action = MessageAction.SET_UP, device = device)
                }
            }
            return false
        }
        if (isRepeat && emitter.isBusy) return false
        val patterns = source.patternsFor(key)
        if (patterns.isEmpty()) {
            if (!isRepeat) {
                message(Str.keyNotSupported, RemoteI18n.keyLabel(key).of(lang), device = device)
            }
            return false
        }
        emitter.transmitAll(patterns)
        _signals.tryEmit(Unit)
        return true
    }

    /** Sends a raw signal from the code tester. */
    fun transmit(pattern: IRPattern) {
        haptic()
        val emitter = infrared
        if (emitter == null) {
            message(Str.noIrEmitter)
        } else {
            emitter.transmitAll(listOf(pattern))
            _signals.tryEmit(Unit)
        }
    }

    private fun explainOffline(device: DeviceRole) {
        val state = client(device).connectionState.value
        when {
            settings.value.host(device).isBlank() ->
                message(Str.notSetUp, action = MessageAction.SET_UP, device = device)
            state is ConnectionState.Connecting -> message(Str.stillConnecting, device = device)
            state is ConnectionState.NeedsPairing ->
                message(Str.notPaired, action = MessageAction.PAIR, device = device)
            state is ConnectionState.Connected ->
                message(Str.keyNotAvailable, device = device)
            else -> message(Str.offline, action = MessageAction.RECONNECT, device = device)
        }
    }

    private fun resolveVolumeTarget(fromPhoneKeys: Boolean): DeviceRole? {
        val current = settings.value
        val boxIsReady = current.usesWifi(DeviceRole.BOX) && boxClient.isConnected()
        if (fromPhoneKeys && !current.volumeKeysControlTvIr) {
            return DeviceRole.BOX.takeIf { boxIsReady }
        }
        val tvIsReady = (current.usesWifi(DeviceRole.TV) && tvClient.isConnected()) ||
            (infrared != null && tvIr.value != null)
        return when {
            tvIsReady -> DeviceRole.TV
            // Without a way to reach the TV, the box is the only one that can change the volume.
            boxIsReady -> DeviceRole.BOX
            else -> null
        }
    }

    private fun toggleMute() {
        val target = resolveVolumeTarget(fromPhoneKeys = false) ?: DeviceRole.TV
        if (pressOn(target, RemoteKey.MUTE)) _isMuted.value = !_isMuted.value
    }

    /** Returns false when the phone should change its own volume instead. */
    fun onVolumeKey(event: KeyEvent): Boolean {
        val target = resolveVolumeTarget(fromPhoneKeys = true) ?: return false
        if (event.action == KeyEvent.ACTION_DOWN) {
            _isMuted.value = false
            val key = if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
                RemoteKey.VOLUME_UP
            } else {
                RemoteKey.VOLUME_DOWN
            }
            pressOn(target, key, isRepeat = event.repeatCount > 0)
        }
        return true
    }

    fun wakeUpBox() {
        haptic()
        when {
            !settings.value.usesWifi(DeviceRole.BOX) ->
                message(Str.keyNotSupported, Str.wakeUpBox.of(lang), device = DeviceRole.BOX)
            boxClient.sendWakeup() -> _signals.tryEmit(Unit)
            else -> explainOffline(DeviceRole.BOX)
        }
    }

    fun powerBoth() {
        viewModelScope.launch {
            pressOn(DeviceRole.TV, RemoteKey.POWER)
            delay(180L)
            pressOn(DeviceRole.BOX, RemoteKey.POWER)
        }
    }

    // endregion

    // region Switching between box and TV

    /** With [switchInput] the TV also changes its input to the selected device. */
    fun switchTo(device: DeviceRole, switchInput: Boolean) {
        haptic()
        savedState[KEY_ROLE] = device.name
        if (!switchInput) {
            message(Str.switchedWithoutSignal, settings.value.deviceName(device).of(lang))
            return
        }
        runMacro {
            if (device == DeviceRole.BOX) {
                showBoxOnTv()
            } else if (infrared != null && tvIr.value != null) {
                sendInfrared(DeviceRole.TV, settings.value.tvReturnAction.key, isRepeat = false)
            }
        }
    }

    private fun runMacro(block: suspend () -> Unit) {
        macroJob?.cancel()
        macroJob = viewModelScope.launch { block() }
    }

    /** Changes the TV input to the box and wakes it up. Does nothing without infrared codes. */
    private suspend fun showBoxOnTv() {
        val current = settings.value
        val emitter = infrared
        val source = tvIr.value
        if (emitter != null && source != null) {
            if (current.hdmiSwitchMode == HdmiSwitchMode.DISCRETE_HDMI1) {
                val input = RemoteKey.fromId(current.boxInputCodeId) ?: RemoteKey.HDMI1
                emitter.transmitAll(source.patternsFor(input))
            } else {
                stepThroughInputs(emitter, source, current)
            }
            _signals.tryEmit(Unit)
        }
        if (current.usesWifi(DeviceRole.BOX)) boxClient.sendWakeup()
    }

    private suspend fun stepThroughInputs(
        emitter: IRController,
        source: IrCodeSource,
        current: IntegratedRemoteSettings,
    ) {
        emitter.transmitAll(source.patternsFor(RemoteKey.INPUT))
        delay(current.macroStepDelayMs)
        repeat(current.macroAvDownSteps) {
            emitter.transmitAll(source.patternsFor(RemoteKey.DOWN))
            delay(current.macroStepDelayMs)
        }
        emitter.transmitAll(source.patternsFor(RemoteKey.OK))
    }

    fun testInputMacro() {
        haptic()
        val emitter = infrared ?: return message(Str.noIrEmitter)
        val source = tvIr.value ?: return message(Str.noIrCodes)
        runMacro { stepThroughInputs(emitter, source, settings.value) }
    }

    // endregion

    // region Shortcuts

    fun launchBoxShortcut(shortcut: AppShortcut) {
        haptic()
        savedState[KEY_ROLE] = DeviceRole.BOX.name
        val target = AppLinks.parse(shortcut.appLink)
        if (target == null) {
            message(Str.linkInvalid)
            return
        }
        if (target == LinkTarget.TvTuner) {
            sendInfrared(DeviceRole.TV, RemoteKey.DIGITAL_TV, isRepeat = false)
            return
        }
        runMacro {
            showBoxOnTv()
            delay(settings.value.macroLaunchDelayMs)
            openLink(DeviceRole.BOX, target, shortcut.displayName())
        }
    }

    fun launchTvShortcut(shortcut: AppShortcut) {
        haptic()
        val target = AppLinks.parse(shortcut.appLink)
        when {
            target == null -> message(Str.linkInvalid)
            shortcut.isLiveTv || target == LinkTarget.TvTuner ->
                pressOn(DeviceRole.TV, RemoteKey.DIGITAL_TV)
            else -> openLink(DeviceRole.TV, target, shortcut.displayName())
        }
    }

    fun launchTvKeyShortcut(shortcut: TvShortcut) {
        RemoteKey.fromId(shortcut.codeId)?.let { pressOn(DeviceRole.TV, it) }
    }

    /** Tries a link for the live TV shortcut without storing it. */
    fun testLink(link: String) {
        haptic()
        when (val target = AppLinks.parse(link)) {
            null -> message(Str.linkInvalid)
            LinkTarget.TvTuner ->
                sendInfrared(DeviceRole.TV, RemoteKey.DIGITAL_TV, isRepeat = false)
            else -> openLink(DeviceRole.BOX, target, link)
        }
    }

    private fun openLink(device: DeviceRole, target: LinkTarget, name: String) {
        if (!settings.value.usesWifi(device)) {
            message(Str.appsNeedWifi, action = MessageAction.SET_UP, device = device)
            return
        }
        val sent = when (target) {
            is LinkTarget.App -> client(device).sendAppLink(target.uri)
            is LinkTarget.Key -> client(device).sendKey(target.code)
            LinkTarget.TvTuner -> false
        }
        if (sent) {
            _signals.tryEmit(Unit)
            message(Str.opening, name, device = device)
        } else {
            explainOffline(device)
        }
    }

    private fun AppShortcut.displayName() = RemoteI18n.localizedBoxPillLabel(iconKey, label, lang)

    fun setLiveTvLink(link: String) = store.update { current ->
        current.copy(
            shortcuts = current.shortcuts.map { if (it.isLiveTv) it.copy(appLink = link) else it },
        )
    }

    fun addAppShortcut(row: ShortcutRow, shortcut: AppShortcut) = store.update {
        when (row) {
            ShortcutRow.BOX_APPS -> it.copy(shortcuts = it.shortcuts + shortcut)
            ShortcutRow.TV_APPS -> it.copy(tvSmartShortcuts = it.tvSmartShortcuts + shortcut)
            ShortcutRow.TV_KEYS -> it
        }
    }

    /** Returns false when [input] is not a usable link. */
    fun addCustomShortcut(row: ShortcutRow, name: String, input: String): Boolean {
        val link = AppLinks.normalizeInput(input) ?: return false
        addAppShortcut(
            row,
            AppShortcut(UUID.randomUUID().toString(), name.trim(), link, iconKey = "letter"),
        )
        return true
    }

    fun addTvKeyShortcut(key: RemoteKey, customName: String) = store.update {
        val name = customName.trim().ifEmpty { RemoteI18n.keyLabel(key).of(lang) }
        it.copy(tvShortcuts = it.tvShortcuts + TvShortcut("tv_${UUID.randomUUID()}", key.id, name))
    }

    fun moveShortcut(row: ShortcutRow, from: Int, to: Int) = store.update {
        when (row) {
            ShortcutRow.BOX_APPS -> it.copy(shortcuts = it.shortcuts.moved(from, to))
            ShortcutRow.TV_APPS -> it.copy(tvSmartShortcuts = it.tvSmartShortcuts.moved(from, to))
            ShortcutRow.TV_KEYS -> it.copy(tvShortcuts = it.tvShortcuts.moved(from, to))
        }
    }

    fun removeShortcut(row: ShortcutRow, id: String) = store.update { current ->
        when (row) {
            ShortcutRow.BOX_APPS ->
                current.copy(shortcuts = current.shortcuts.filterNot { it.id == id })
            ShortcutRow.TV_APPS ->
                current.copy(tvSmartShortcuts = current.tvSmartShortcuts.filterNot { it.id == id })
            ShortcutRow.TV_KEYS ->
                current.copy(tvShortcuts = current.tvShortcuts.filterNot { it.id == id })
        }
    }

    // endregion

    // region Accounts

    fun saveAccount(shortcutId: String, account: String) = store.update {
        val record = AppAccountRecord(signedIn = true, account = account.trim())
        it.copy(appAccounts = it.appAccounts + (shortcutId to record))
    }

    fun clearAccount(shortcutId: String) =
        store.update { it.copy(appAccounts = it.appAccounts - shortcutId) }

    fun sendAccount(device: DeviceRole, account: String) {
        when {
            !settings.value.usesWifi(device) -> message(Str.typingNeedsWifi, device = device)
            client(device).sendText(account.trim()) -> message(Str.textSent, device = device)
            else -> explainOffline(device)
        }
    }

    // endregion

    // region Search and voice

    /** Text goes to the active device, so opening the search for another one switches to it. */
    fun openSearch(device: DeviceRole = role.value) {
        savedState[KEY_ROLE] = device.name
        _isSearchOpen.value = true
    }

    fun closeSearch() {
        _isSearchOpen.value = false
    }

    fun setSearchText(text: String) {
        _searchText.value = text
    }

    fun deleteOnTv() {
        haptic()
        if (!client(role.value).sendKey(RemoteKeyCode.KEYCODE_DEL)) explainOffline(role.value)
    }

    /** Checks that text can be sent before the speech dialog opens. */
    fun canUseVoice(): Boolean {
        val device = role.value
        val current = settings.value
        return when {
            !current.usesWifi(device) -> {
                message(Str.typingNeedsWifi, action = MessageAction.SET_UP, device = device)
                false
            }
            current.host(device).isBlank() -> {
                explainOffline(device)
                false
            }
            else -> true
        }
    }

    fun onVoiceUnavailable() {
        message(Str.voiceUnavailable)
        openSearch()
    }

    fun onSpoken(text: String) {
        val spoken = text.trim()
        if (spoken.isEmpty()) return
        val device = role.value
        when {
            // The dialog is open, so the user wants to see the text first.
            _isSearchOpen.value -> _searchText.value = spoken
            client(device).isConnected() -> routeSpokenText(spoken)
            settings.value.usesWifi(device) && settings.value.host(device).isNotBlank() -> {
                pendingSpokenText = spoken
                reconnect(device)
                message(Str.sendingAfterReconnect, spoken)
            }
            else -> {
                _searchText.value = spoken
                openSearch()
            }
        }
    }

    private fun routeSpokenText(spoken: String) {
        val current = client(role.value)
        val app = SearchApp.fromPackage(current.currentApp.value)
        when {
            app != null -> search(spoken, app)
            current.activeImeLabel.value != null -> {
                if (current.sendTextAndEnter(spoken, delayMs = 260L)) message(Str.textSent)
            }
            else -> {
                _searchText.value = spoken
                openSearch()
            }
        }
    }

    /** Sends the text of the dialog to the app in front, or to the focused text field. */
    fun submitSearch() {
        val text = _searchText.value.trim()
        val current = client(role.value)
        val app = SearchApp.fromPackage(current.currentApp.value)
        when {
            app != null -> search(text, app)
            text.isEmpty() -> message(Str.enterTextFirst)
            current.sendText(text) -> finishSearch(Str.textSent)
            else -> explainOffline(role.value)
        }
    }

    fun search(query: String, app: SearchApp) {
        haptic()
        val text = query.trim()
        val current = client(role.value)
        when (app) {
            SearchApp.NUVIO -> searchNuvio(text)
            SearchApp.YOUTUBE -> when {
                text.isEmpty() -> message(Str.enterTextFirst)
                current.sendAppLink(AndroidTvClient.buildYouTubeSearchUri(text)) ->
                    finishSearch(Str.searching, text)
                else -> explainOffline(role.value)
            }
            SearchApp.SPOTIFY ->
                if (current.sendAppLink(AndroidTvClient.buildSpotifySearchUri(text))) {
                    finishSearch(Str.searching, text.ifEmpty { "Spotify" })
                } else {
                    explainOffline(role.value)
                }
        }
    }

    private fun finishSearch(text: L, vararg args: Any) {
        _signals.tryEmit(Unit)
        _searchText.value = ""
        closeSearch()
        message(text, *args)
    }

    /** Nuvio has no search link. [NuvioSearch] explains how its search field is reached. */
    private fun searchNuvio(query: String) {
        val current = client(role.value)
        if (!current.isConnected()) {
            explainOffline(role.value)
            return
        }
        if (NuvioSearch.isNuvio(current.currentApp.value) && current.activeImeLabel.value != null) {
            if (query.isEmpty()) {
                message(Str.typeNow)
            } else if (current.sendTextAndEnter(query, delayMs = 260L)) {
                finishSearch(Str.searching, query)
            }
            return
        }

        finishSearch(Str.nuvioOpening)
        runMacro {
            val tv = ClientTvControl(current)
            isOperatingTv = true
            val isOpen = try {
                NuvioSearch(tv).openField()
            } finally {
                isOperatingTv = false
            }
            if (!isOpen) {
                if (!NuvioSearch.isNuvio(tv.currentApp.value)) tv.open(NuvioSearch.LINK)
                message(Str.nuvioByHand)
                if (query.isEmpty() || !awaitNuvioField(tv)) return@runMacro
            }
            if (query.isEmpty()) {
                message(Str.typeNow)
            } else {
                // The field needs a moment before it accepts text.
                delay(250L)
                if (current.sendTextAndEnter(query, delayMs = 280L)) {
                    message(Str.searching, query)
                }
            }
        }
    }

    /** Waits until the user has selected the search field with the remote. */
    private suspend fun awaitNuvioField(tv: TvControl): Boolean {
        val before = tv.fieldEvents.value
        withTimeoutOrNull(NUVIO_BY_HAND_MS) { tv.fieldEvents.first { it != before } }
            ?: return false
        val app = tv.currentApp.value
        return app == null || NuvioSearch.isNuvio(app)
    }

    // endregion

    companion object {
        private const val KEY_ROLE = "role"
        private const val BACKGROUND_GRACE_MS = 60_000L
        private const val NUVIO_BY_HAND_MS = 60_000L
        private val VOLUME_KEYS =
            setOf(RemoteKey.VOLUME_UP, RemoteKey.VOLUME_DOWN, RemoteKey.MUTE)
        private val RETRY_ON_RETURN =
            setOf(ErrorReason.LOST, ErrorReason.NOT_FOUND, ErrorReason.REFUSED, ErrorReason.FAILED)

        private fun <T> List<T>.moved(from: Int, to: Int): List<T> {
            if (from !in indices || to !in indices || from == to) return this
            return toMutableList().apply { add(to, removeAt(from)) }
        }
    }
}

fun IntegratedRemoteSettings.host(device: DeviceRole): String =
    if (device == DeviceRole.BOX) boxHost else tvHost

fun IntegratedRemoteSettings.usesWifi(device: DeviceRole): Boolean =
    if (device == DeviceRole.BOX) boxUsesWifi else tvUsesWifi

fun IntegratedRemoteSettings.deviceName(device: DeviceRole): L = when (device) {
    DeviceRole.BOX -> boxBrand.label
    DeviceRole.TV -> tvBrand.label
}

fun IntegratedRemoteSettings.irRemoteId(device: DeviceRole): Int =
    if (device == DeviceRole.BOX) boxIrRemoteId else tvIrRemoteId

fun IntegratedRemoteSettings.builtInCodes(device: DeviceRole): IrCodeSource? =
    if (device == DeviceRole.BOX) boxBrand.irCodes else tvBrand.irCodes

fun IntegratedRemoteSettings.supportsWifi(device: DeviceRole): Boolean =
    if (device == DeviceRole.BOX) boxBrand.supportsWifi else tvBrand.supportsWifi

fun IntegratedRemoteSettings.supportsIr(device: DeviceRole): Boolean =
    device == DeviceRole.TV || boxBrand.supportsIr
