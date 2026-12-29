package com.monuk7735.nope.remote.viewmodels

import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient.ConnectionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Lets other screens show the connections that belong to the main remote. */
object LinkMonitor {
    private val _states = MutableStateFlow<Map<DeviceRole, ConnectionState>>(emptyMap())
    val states: StateFlow<Map<DeviceRole, ConnectionState>> = _states.asStateFlow()

    private val _isWatched = MutableStateFlow(false)

    /** While true the main remote stays connected, although it is not in front. */
    val isWatched: StateFlow<Boolean> = _isWatched.asStateFlow()

    fun report(device: DeviceRole, state: ConnectionState) = _states.update {
        it + (device to state)
    }

    fun setWatched(isWatched: Boolean) {
        _isWatched.value = isWatched
    }
}
