package com.monuk7735.nope.remote.androidtv.protocol

import android.content.Context
import android.util.Log
import com.google.protobuf.ByteString
import com.google.protobuf.CodedOutputStream
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage
import com.monuk7735.nope.remote.androidtv.ssl.AndroidTvSslManager
import com.monuk7735.nope.remote.androidtv.ssl.ServerPinStore
import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.IOException
import java.net.ConnectException
import java.net.InetSocketAddress
import java.net.NoRouteToHostException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.net.UnknownHostException
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLException
import javax.net.ssl.SSLSocket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Android TV Remote v2 client (TCP 6466).
 *
 * Every connection attempt is a [Session] that owns its socket and its send queue. A session that
 * was replaced can therefore neither close the socket nor overwrite the state of its successor.
 * All sends go through that queue, so the TV sees keys in exactly the order they were pressed.
 */
class AndroidTvClient(
    private val pinStore: ServerPinStore? = null,
    private val sslContextProvider: () -> SSLContext,
) {

    /** Cheap: the pairing identity is loaded in the background with the first connection. */
    constructor(context: Context) : this(
        pinStore = ServerPinStore.getInstance(context),
        sslContextProvider = { AndroidTvSslManager.getInstance(context).createSslContext() },
    )

    enum class ErrorReason {
        INVALID_ADDRESS,
        NOT_FOUND,
        REFUSED,
        FAILED,
        LOST,

        /** Another device, or an impostor, answered at the address of a known TV. */
        IDENTITY_CHANGED,
    }

    sealed class ConnectionState {
        object Disconnected : ConnectionState()
        object Connecting : ConnectionState()
        object Connected : ConnectionState()
        object NeedsPairing : ConnectionState()
        data class Error(
            val message: String,
            val title: String = "Connection Failed",
            val reason: ErrorReason = ErrorReason.FAILED,
        ) : ConnectionState()
    }

    data class VolumeState(val level: Int = 0, val max: Int = 100, val isMuted: Boolean = false)

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _currentApp = MutableStateFlow<String?>(null)
    val currentApp: StateFlow<String?> = _currentApp.asStateFlow()

    private val _volumeState = MutableStateFlow(VolumeState())
    val volumeState: StateFlow<VolumeState> = _volumeState.asStateFlow()

    private val _activeImeLabel = MutableStateFlow<String?>(null)

    /** Label of the text field that has focus on the TV, or null when there is none. */
    val activeImeLabel: StateFlow<String?> = _activeImeLabel.asStateFlow()

    private val _fieldEvents = MutableStateFlow(0)

    /** Changes whenever the TV reports that a text field became active, also for the same field. */
    val fieldEvents: StateFlow<Int> = _fieldEvents.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val lock = Any()
    private var connectionJob: Job? = null

    @Volatile
    private var session: Session? = null

    /** Written by the reader, read by senders. Replaced as a whole so both counters match. */
    @Volatile
    private var ime = ImeCounters()

    private data class ImeCounters(
        val app: Int = 0,
        val field: Int = 0,
        val appFromInject: Boolean = false,
        val fieldFromInject: Boolean = false,
    )

    private class Session {
        val outgoing = Channel<ByteArray>(SEND_QUEUE_CAPACITY)

        @Volatile
        private var socket: SSLSocket? = null

        @Volatile
        private var closed = false

        /** Registers the socket before the blocking connect, so [close] can interrupt it. */
        fun attach(newSocket: SSLSocket) {
            socket = newSocket
            if (closed) {
                closeQuietly(newSocket)
                throw SocketException("Session closed")
            }
        }

        fun send(bytes: ByteArray): Boolean = !closed && outgoing.trySend(bytes).isSuccess

        fun close() {
            closed = true
            outgoing.close()
            socket?.let(::closeQuietly)
        }

        private fun closeQuietly(target: SSLSocket) {
            runCatching { target.close() }
        }
    }

    private sealed class Outcome {
        object NeedsPairing : Outcome()
        object IdentityChanged : Outcome()
        class NeverConnected(val cause: Throwable) : Outcome()
        class Lost(val connectedMs: Long) : Outcome()
    }

    fun isConnected(): Boolean =
        _connectionState.value is ConnectionState.Connected && session != null

    fun connect(host: String, port: Int = DEFAULT_PORT) {
        val target = host.trim()
        synchronized(lock) {
            stopCurrent()
            if (target.isEmpty()) {
                _connectionState.value = ConnectionState.Disconnected
                return
            }
            _connectionState.value = ConnectionState.Connecting
            connectionJob = scope.launch { runConnection(target, port) }
        }
    }

    fun disconnect() {
        synchronized(lock) {
            stopCurrent()
            _connectionState.value = ConnectionState.Disconnected
        }
    }

    /** Disconnects for good. The client cannot be used afterwards. */
    fun close() {
        disconnect()
        scope.cancel()
    }

    private fun stopCurrent() {
        connectionJob?.cancel()
        connectionJob = null
        session?.close()
        session = null
        resetRemoteState()
    }

    private fun resetRemoteState() {
        ime = ImeCounters()
        _activeImeLabel.value = null
        _currentApp.value = null
    }

    private suspend fun CoroutineScope.runConnection(host: String, port: Int) {
        var retries = 0
        var everConnected = false

        while (isActive) {
            val current = Session()
            synchronized(lock) {
                if (!isActive) return
                session = current
            }
            val outcome = try {
                runSession(current, host, port)
            } finally {
                current.close()
            }

            if (outcome is Outcome.Lost) {
                everConnected = true
                // Only a connection that held for a while earns a fresh set of retries. Otherwise
                // a TV that drops us right after the handshake would be retried forever.
                if (outcome.connectedMs >= STABLE_CONNECTION_MS) retries = 0
            }
            val canRetry = everConnected && retries < MAX_AUTO_RECONNECT_RETRIES
            val next = when (outcome) {
                // A TV that restarts also hangs up on us, so a known one gets another chance.
                Outcome.NeedsPairing ->
                    if (canRetry) ConnectionState.Connecting else ConnectionState.NeedsPairing
                Outcome.IdentityChanged -> identityChangedError(host)
                is Outcome.Lost -> if (canRetry) ConnectionState.Connecting else lostError(host)
                is Outcome.NeverConnected -> when {
                    canRetry -> ConnectionState.Connecting
                    everConnected -> lostError(host)
                    else -> errorFor(outcome.cause, host)
                }
            }

            synchronized(lock) {
                if (session !== current) return
                resetRemoteState()
                _connectionState.value = next
                if (next !is ConnectionState.Connecting) session = null
            }
            if (next !is ConnectionState.Connecting) return

            retries++
            delay(retries * RETRY_STEP_MS)
        }
    }

    private fun CoroutineScope.runSession(current: Session, host: String, port: Int): Outcome {
        var connectedAt = 0L
        try {
            val socket = sslContextProvider().socketFactory.createSocket() as SSLSocket
            current.attach(socket)
            socket.keepAlive = true
            socket.tcpNoDelay = true
            socket.connect(InetSocketAddress(host, port), CONNECT_TIMEOUT_MS)
            socket.soTimeout = HANDSHAKE_TIMEOUT_MS
            socket.startHandshake()

            val certificate = socket.session.peerCertificates.firstOrNull() as? X509Certificate
            if (certificate != null &&
                pinStore?.check(host, certificate) == ServerPinStore.Verdict.MISMATCH
            ) {
                return Outcome.IdentityChanged
            }

            launch {
                try {
                    val output = socket.outputStream
                    for (bytes in current.outgoing) VarintFraming.sendFramedMessage(bytes, output)
                } catch (_: IOException) {
                    // The reader notices the broken socket and decides what happens next.
                } finally {
                    current.close()
                }
            }

            val input = socket.inputStream
            var isFirstMessage = true
            while (isActive) {
                val message = Remotemessage.RemoteMessage.parseFrom(
                    VarintFraming.readFramedMessage(input),
                )
                if (isFirstMessage) {
                    isFirstMessage = false
                    socket.soTimeout = READ_TIMEOUT_MS
                }
                val accepted = handleMessage(message, current::send)
                if (accepted && connectedAt == 0L) {
                    connectedAt = System.nanoTime()
                    certificate?.let { pinStore?.confirm(host, it) }
                    synchronized(lock) {
                        if (session === current) _connectionState.value = ConnectionState.Connected
                    }
                }
            }
            return Outcome.Lost(elapsedMs(connectedAt))
        } catch (e: Exception) {
            Log.d(TAG, "Session ended: ${e.javaClass.simpleName}")
            return when {
                connectedAt != 0L -> Outcome.Lost(elapsedMs(connectedAt))
                looksUnpaired(e) -> Outcome.NeedsPairing
                else -> Outcome.NeverConnected(e)
            }
        }
    }

    private fun elapsedMs(since: Long): Long =
        if (since == 0L) 0L else (System.nanoTime() - since) / 1_000_000L

    /**
     * A TV that does not know this phone rejects the certificate or simply hangs up after the
     * handshake. Timeouts and refused connections are network problems and say nothing about it.
     */
    private fun looksUnpaired(e: Exception): Boolean = when {
        e is SocketTimeoutException || e is ConnectException -> false
        e is SSLException || e.cause is SSLException || e is EOFException -> true
        e is SocketException -> UNPAIRED_SOCKET_HINTS.any {
            e.message?.contains(it, ignoreCase = true) == true
        }
        else -> false
    }

    /** Returns true for messages a TV only sends to a paired client. */
    private fun handleMessage(
        msg: Remotemessage.RemoteMessage,
        reply: (ByteArray) -> Boolean,
    ): Boolean {
        when {
            msg.hasRemoteConfigure() -> {
                val offered = msg.remoteConfigure.code1
                val features =
                    if (offered != 0) SUPPORTED_FEATURES and offered else SUPPORTED_FEATURES
                reply(
                    message {
                        setRemoteConfigure(
                            Remotemessage.RemoteConfigure.newBuilder()
                                .setCode1(features)
                                .setDeviceInfo(DEVICE_INFO),
                        )
                    },
                )
                return true
            }
            msg.hasRemoteSetActive() -> {
                reply(
                    message {
                        setRemoteSetActive(
                            Remotemessage.RemoteSetActive.newBuilder()
                                .setActive(SUPPORTED_FEATURES),
                        )
                    },
                )
                return true
            }
            msg.hasRemoteStart() -> return true
            msg.hasRemotePingRequest() -> reply(
                message {
                    setRemotePingResponse(
                        Remotemessage.RemotePingResponse.newBuilder()
                            .setVal1(msg.remotePingRequest.val1),
                    )
                },
            )
            msg.hasRemoteError() -> Log.w(TAG, "The TV reported an error")
            msg.hasRemoteImeBatchEdit() -> onImeBatchEdit(msg.remoteImeBatchEdit)
            msg.hasRemoteImeKeyInject() -> onImeKeyInject(msg.remoteImeKeyInject)
            msg.hasRemoteImeShowRequest() -> onImeShowRequest(msg.remoteImeShowRequest)
            msg.hasRemoteSetVolumeLevel() -> _volumeState.value = VolumeState(
                level = msg.remoteSetVolumeLevel.volumeLevel,
                max = msg.remoteSetVolumeLevel.volumeMax,
                isMuted = msg.remoteSetVolumeLevel.volumeMuted,
            )
        }
        return false
    }

    /** Counters in a batch edit can be stale, so they never replace those from a key inject. */
    private fun onImeBatchEdit(edit: Remotemessage.RemoteImeBatchEdit) {
        val old = ime
        ime = old.copy(
            app = if (!old.appFromInject && edit.imeCounter != 0) edit.imeCounter else old.app,
            field = if (!old.fieldFromInject && edit.fieldCounter != 0) {
                edit.fieldCounter
            } else {
                old.field
            },
        )
    }

    /** Updates the counters first: whoever reacts to a flow below may send text right away. */
    private fun onImeKeyInject(inject: Remotemessage.RemoteImeKeyInject) {
        val status = if (inject.hasTextFieldStatus()) inject.textFieldStatus else null
        val previousField = ime.field
        var next = ime
        if (inject.hasAppInfo()) {
            val counter = inject.appInfo.counter
            next = next.copy(app = counter, appFromInject = counter != 0)
        }
        if (status != null) {
            val counter = status.counterField
            next = next.copy(field = counter, fieldFromInject = counter != 0)
        }
        ime = next

        val isNewField = status != null && status.counterField != previousField
        if (inject.hasAppInfo()) _currentApp.value = inject.appInfo.appPackage
        val label = when {
            status == null -> null
            status.label.isNotEmpty() -> status.label
            status.counterField != 0 -> UNNAMED_FIELD
            else -> null
        }
        val isActivated = label != null && (_activeImeLabel.value == null || isNewField)
        _activeImeLabel.value = label
        if (isActivated) _fieldEvents.update { it + 1 }
    }

    private fun onImeShowRequest(request: Remotemessage.RemoteImeShowRequest) {
        if (request.hasRemoteTextFieldStatus()) {
            val status = request.remoteTextFieldStatus
            ime = ime.copy(field = status.counterField, fieldFromInject = true)
            _activeImeLabel.value = status.label.ifEmpty { UNNAMED_FIELD }
            _fieldEvents.update { it + 1 }
        } else {
            _activeImeLabel.value = null
        }
    }

    private fun send(bytes: ByteArray): Boolean = isConnected() && session?.send(bytes) == true

    fun sendKey(
        keyCode: Remotemessage.RemoteKeyCode,
        direction: Remotemessage.RemoteDirection = Remotemessage.RemoteDirection.SHORT,
    ): Boolean = send(
        message {
            setRemoteKeyInject(
                Remotemessage.RemoteKeyInject.newBuilder()
                    .setKeyCode(keyCode)
                    .setDirection(direction),
            )
        },
    )

    fun sendAppLink(appLink: String): Boolean {
        val link = appLink.trim()
        if (link.isEmpty()) return false
        return send(
            message {
                setRemoteAppLinkLaunchRequest(
                    Remotemessage.RemoteAppLinkLaunchRequest.newBuilder().setAppLink(link),
                )
            },
        )
    }

    fun sendText(text: String): Boolean {
        if (text.isEmpty()) return false
        val counters = ime
        return send(buildImeBatchEditPayload(counters.app, counters.field, text))
    }

    /** Types [text] and submits it once the TV had time to apply it. */
    fun sendTextAndEnter(
        text: String,
        delayMs: Long = 250L,
        useEnterKey: Boolean = true,
    ): Boolean {
        if (!sendText(text)) return false
        scope.launch {
            delay(delayMs)
            sendKey(
                if (useEnterKey) {
                    Remotemessage.RemoteKeyCode.KEYCODE_ENTER
                } else {
                    Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER
                },
            )
        }
        return true
    }

    fun sendWakeup(): Boolean = sendKey(Remotemessage.RemoteKeyCode.KEYCODE_WAKEUP)

    internal fun processImeMessageForTest(msg: Remotemessage.RemoteMessage) {
        handleMessage(msg) { true }
    }

    internal fun currentImeCountersForTest(): Pair<Int, Int> = ime.app to ime.field

    companion object {
        private const val TAG = "AndroidTvClient"
        const val DEFAULT_PORT = 6466

        // Android TV Remote v2 feature flags
        const val FEATURE_PING = 1 // 2^0
        const val FEATURE_KEY = 2 // 2^1
        const val FEATURE_IME = 4 // 2^2
        const val FEATURE_VOICE = 8 // 2^3
        const val FEATURE_POWER = 32 // 2^5
        const val FEATURE_VOLUME = 64 // 2^6
        const val FEATURE_APP_LINK = 512 // 2^9

        const val SUPPORTED_FEATURES =
            FEATURE_PING or FEATURE_KEY or FEATURE_IME or FEATURE_VOICE or
                FEATURE_POWER or FEATURE_VOLUME or FEATURE_APP_LINK // 623

        private const val CONNECT_TIMEOUT_MS = 8_000
        private const val HANDSHAKE_TIMEOUT_MS = 10_000
        private const val READ_TIMEOUT_MS = 60_000
        private const val MAX_AUTO_RECONNECT_RETRIES = 3
        private const val RETRY_STEP_MS = 1_000L
        private const val STABLE_CONNECTION_MS = 10_000L

        /** Bounds how many key presses can pile up while the network stalls. */
        private const val SEND_QUEUE_CAPACITY = 64
        private const val UNNAMED_FIELD = "active"
        private val UNPAIRED_SOCKET_HINTS = listOf("reset", "closed", "aborted", "broken pipe")

        private val DEVICE_INFO: Remotemessage.RemoteDeviceInfo =
            Remotemessage.RemoteDeviceInfo.newBuilder()
                .setModel("Nope Remote")
                .setVendor("Nope")
                .setUnknown1(1)
                .setUnknown2("1")
                .setPackageName("atvremote")
                .setAppVersion("1.0.0")
                .build()

        private inline fun message(fill: Remotemessage.RemoteMessage.Builder.() -> Unit) =
            Remotemessage.RemoteMessage.newBuilder().apply(fill).build().toByteArray()

        private inline fun encode(fill: CodedOutputStream.() -> Unit): ByteArray {
            val buffer = ByteArrayOutputStream()
            CodedOutputStream.newInstance(buffer).apply(fill).flush()
            return buffer.toByteArray()
        }

        /**
         * The generated classes predate the current layout of this message, so it is encoded by
         * hand: `RemoteImeBatchEdit { ime_counter=1, field_counter=2, edit_info=3 }` with
         * `RemoteEditInfo { insert=1, text_field_status=2 { start=1, end=2, value=3 } }`.
         */
        fun buildImeBatchEditPayload(imeCounter: Int, fieldCounter: Int, text: String): ByteArray {
            val imeObject = encode {
                writeInt32(1, text.length)
                writeInt32(2, text.length)
                writeString(3, text)
            }
            val editInfo = encode {
                writeInt32(1, 1)
                writeByteArray(2, imeObject)
            }
            val batchEdit = encode {
                if (imeCounter != 0) writeInt32(1, imeCounter)
                if (fieldCounter != 0) writeInt32(2, fieldCounter)
                writeByteArray(3, editInfo)
            }
            return encode { writeByteArray(21, batchEdit) }
        }

        fun buildVoiceBeginAck(sessionId: Int): ByteArray = message {
            setRemoteVoiceBegin(Remotemessage.RemoteVoiceBegin.newBuilder().setSessionId(sessionId))
        }

        fun buildVoicePayload(sessionId: Int, samples: ByteArray, length: Int): ByteArray =
            message {
                setRemoteVoicePayload(
                    Remotemessage.RemoteVoicePayload.newBuilder()
                        .setSessionId(sessionId)
                        .setSamples(ByteString.copyFrom(samples, 0, length)),
                )
            }

        fun buildVoiceEnd(sessionId: Int): ByteArray = message {
            setRemoteVoiceEnd(Remotemessage.RemoteVoiceEnd.newBuilder().setSessionId(sessionId))
        }

        private fun encodeQuery(query: String): String =
            URLEncoder.encode(query, "UTF-8").replace("+", "%20")

        fun buildYouTubeSearchUri(query: String): String {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) return "https://www.youtube.com/tv#/search"
            return "https://www.youtube.com/results?search_query=${encodeQuery(trimmed)}"
        }

        fun buildSpotifySearchUri(query: String): String {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) return "spotify:search"
            return "spotify:search:${encodeQuery(trimmed)}"
        }

        fun classifyError(e: Throwable): ErrorReason {
            val text = e.message.orEmpty()
            fun mentions(vararg hints: String) = hints.any { text.contains(it, ignoreCase = true) }
            return when {
                e is IllegalArgumentException || mentions("out of range") ->
                    ErrorReason.INVALID_ADDRESS
                e is NoRouteToHostException ||
                    e is UnknownHostException ||
                    e is SocketTimeoutException ||
                    mentions("EHOSTUNREACH", "ENETUNREACH", "ETIMEDOUT", "timed out") ->
                    ErrorReason.NOT_FOUND
                e is ConnectException || mentions("ECONNREFUSED", "Connection refused") ->
                    ErrorReason.REFUSED
                else -> ErrorReason.FAILED
            }
        }

        private fun errorFor(e: Throwable, host: String): ConnectionState.Error {
            val (title, message) = formatConnectionError(e, host)
            return ConnectionState.Error(message, title, classifyError(e))
        }

        private fun lostError(host: String) = ConnectionState.Error(
            message = "Connection to $host was lost. Please reconnect.",
            title = "Connection Lost",
            reason = ErrorReason.LOST,
        )

        private fun identityChangedError(host: String) = ConnectionState.Error(
            message = "The device at $host is not the one you paired with.",
            title = "Device Changed",
            reason = ErrorReason.IDENTITY_CHANGED,
        )

        /** English title and description. The app localises [ErrorReason] instead. */
        fun formatConnectionError(e: Throwable, host: String): Pair<String, String> =
            when (classifyError(e)) {
                ErrorReason.INVALID_ADDRESS ->
                    "Invalid Address" to
                        "The IP address \"$host\" is invalid. Please check it and try again."
                ErrorReason.NOT_FOUND ->
                    "Device Not Found" to
                        "Could not find or reach the device at $host. Make sure the TV is turned " +
                        "on and connected to the same Wi-Fi network."
                ErrorReason.REFUSED ->
                    "Connection Refused" to
                        "The device at $host refused the connection. Make sure the TV is turned " +
                        "on and its remote service is active."
                else ->
                    "Connection Failed" to
                        "Could not connect to $host. Please check your network connection."
            }
    }
}
