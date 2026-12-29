package com.monuk7735.nope.remote.viewmodels

import android.content.Context
import android.util.Log
import com.monuk7735.nope.remote.androidtv.pairing.AndroidTvPairingManager
import com.monuk7735.nope.remote.androidtv.pairing.WrongPinException
import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient
import com.monuk7735.nope.remote.androidtv.ssl.AndroidTvSslManager
import com.monuk7735.nope.remote.integrated.L
import com.monuk7735.nope.remote.ui.Str
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PairingState(
    val host: String,
    val deviceName: String,
    val phase: Phase,
    val error: L? = null,
) {
    enum class Phase { CONNECTING, ENTER_PIN, VERIFYING, FAILED }
}

/** Runs one pairing at a time. The dialog is shown for as long as [state] is not null. */
class PairingController(private val context: Context, private val scope: CoroutineScope) {

    private val _state = MutableStateFlow<PairingState?>(null)
    val state: StateFlow<PairingState?> = _state.asStateFlow()

    private var session: AndroidTvPairingManager.ActivePairingSession? = null
    private var job: Job? = null
    private var onPaired: () -> Unit = {}

    fun start(host: String, deviceName: String, onPaired: () -> Unit) {
        cancel()
        this.onPaired = onPaired
        _state.value = PairingState(host, deviceName, PairingState.Phase.CONNECTING)
        job = scope.launch {
            try {
                val opened = withContext(Dispatchers.IO) {
                    AndroidTvPairingManager(AndroidTvSslManager.getInstance(context))
                        .startPairing(host)
                }
                session = opened
                update(PairingState.Phase.ENTER_PIN)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                update(
                    PairingState.Phase.FAILED,
                    Str.connectionError(AndroidTvClient.classifyError(e)),
                )
            }
        }
    }

    fun retry() {
        val current = _state.value ?: return
        start(current.host, current.deviceName, onPaired)
    }

    fun submit(pin: String) {
        val current = session ?: return
        if (_state.value?.phase != PairingState.Phase.ENTER_PIN) return
        update(PairingState.Phase.VERIFYING)
        job = scope.launch {
            try {
                withContext(Dispatchers.IO) { current.submitPin(pin) }
                close()
                onPaired()
            } catch (e: CancellationException) {
                throw e
            } catch (_: WrongPinException) {
                update(PairingState.Phase.ENTER_PIN, Str.pinWrong)
            } catch (e: Exception) {
                // The TV ends the session after a rejected or expired code.
                Log.w("PairingController", "Pairing ended: ${e.message}")
                closeSession()
                update(PairingState.Phase.FAILED, Str.pinExpired)
            }
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
        close()
    }

    private fun close() {
        closeSession()
        _state.value = null
    }

    /** Closing a TLS socket may write to the network. */
    private fun closeSession() {
        val current = session ?: return
        session = null
        Thread({ current.close() }, "pairing-close").start()
    }

    private fun update(phase: PairingState.Phase, error: L? = null) {
        _state.value = _state.value?.copy(phase = phase, error = error)
    }
}
