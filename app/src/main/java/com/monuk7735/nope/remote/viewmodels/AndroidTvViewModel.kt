package com.monuk7735.nope.remote.viewmodels

import android.app.Application
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage.RemoteKeyCode
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient.ConnectionState
import com.monuk7735.nope.remote.database.RemoteDatabase
import com.monuk7735.nope.remote.integrated.KeyPreferences
import com.monuk7735.nope.remote.integrated.SettingsStore
import com.monuk7735.nope.remote.models.database.SavedTvDeviceDBModel
import com.monuk7735.nope.remote.repository.WifiRemoteRepository
import com.monuk7735.nope.remote.utils.VibrationHelper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** A Wi-Fi TV from the library with its own key layout. */
class AndroidTvViewModel(application: Application, savedState: SavedStateHandle) :
    AndroidViewModel(application) {
    val host: String = savedState[EXTRA_HOST] ?: ""
    private val fallback = SavedTvDeviceDBModel(
        name = savedState[EXTRA_NAME] ?: "Android TV",
        host = host,
    ).withFixedButtons()

    private val devices =
        WifiRemoteRepository(RemoteDatabase.getDatabase(application).wifiRemoteDao())
    private val store = SettingsStore.get(application)
    private val client = AndroidTvClient(application)
    private val pairing = PairingController(application, viewModelScope)

    val device: StateFlow<SavedTvDeviceDBModel> = devices.getWifiRemoteByHostFlow(host)
        .map { it?.withFixedButtons() ?: fallback }
        .stateIn(viewModelScope, SharingStarted.Eagerly, fallback)
    val connectionState: StateFlow<ConnectionState> = client.connectionState
    val pairingState: StateFlow<PairingState?> = pairing.state
    val keyPreferences: StateFlow<KeyPreferences> = store.keyPreferences

    /** The PIN dialog opens by itself once. After that the user has to ask for it. */
    private var mayAutoPair = true

    init {
        viewModelScope.launch {
            client.connectionState.collect { state ->
                if (state is ConnectionState.NeedsPairing && mayAutoPair) startPairing()
            }
        }
    }

    fun onStart() {
        val state = client.connectionState.value
        if (state is ConnectionState.Disconnected || state is ConnectionState.Error) connect()
    }

    fun connect() = client.connect(host)

    fun startPairing() {
        mayAutoPair = false
        client.disconnect()
        pairing.start(host, device.value.name) { client.connect(host) }
    }

    fun submitPin(pin: String) = pairing.submit(pin)

    fun retryPairing() = pairing.retry()

    /** Falls back to an earlier pairing, which may still be valid. */
    fun cancelPairing() {
        pairing.cancel()
        client.connect(host)
    }

    fun press(code: RemoteKeyCode, isRepeat: Boolean = false) {
        if (!isRepeat) VibrationHelper.click(getApplication())
        client.sendKey(code)
    }

    fun type(text: String): Boolean = client.sendText(text)

    fun saveLayout(device: SavedTvDeviceDBModel) {
        viewModelScope.launch { devices.saveLayout(device) }
    }

    fun onVolumeKey(event: KeyEvent): Boolean {
        if (!keyPreferences.value.androidTvVolumeKeys || !client.isConnected()) return false
        if (event.action == KeyEvent.ACTION_DOWN) {
            val code = if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
                RemoteKeyCode.KEYCODE_VOLUME_UP
            } else {
                RemoteKeyCode.KEYCODE_VOLUME_DOWN
            }
            press(code, isRepeat = event.repeatCount > 0)
        }
        return true
    }

    override fun onCleared() {
        pairing.cancel()
        client.close()
    }

    companion object {
        const val EXTRA_HOST = "host"
        const val EXTRA_NAME = "name"
    }
}

/** The default buttons get new IDs on every call. This settles them for one edit session. */
private fun SavedTvDeviceDBModel.withFixedButtons() = copy(
    onScreenButtons = getEffectiveOnScreenButtons(),
    offScreenButtons = getEffectiveOffScreenButtons(),
)
