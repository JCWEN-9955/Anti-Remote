package com.monuk7735.nope.remote.androidtv.protocol

import android.util.Log
import com.google.protobuf.ByteString
import com.google.protobuf.CodedOutputStream
import com.monuk7735.nope.remote.androidtv.proto.remote.Remotemessage
import com.monuk7735.nope.remote.androidtv.ssl.AndroidTvSslManager
import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.OutputStream
import java.net.ConnectException
import java.net.InetSocketAddress
import java.net.NoRouteToHostException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.net.UnknownHostException
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLException
import javax.net.ssl.SSLSocket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AndroidTvClient(private val sslContextProvider: () -> SSLContext) {

    constructor(sslManager: AndroidTvSslManager) : this({ sslManager.createSslContext() })

    companion object {
        private const val TAG = "AndroidTvClient"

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

        private const val HANDSHAKE_TIMEOUT_MS = 10000
        private const val READ_TIMEOUT_MS = 60000
        private const val MAX_AUTO_RECONNECT_RETRIES = 3

        fun buildImeBatchEditPayload(imeCounter: Int, fieldCounter: Int, text: String): ByteArray {
            // Android TV Remote v2 wire format:
            // RemoteImeObject { start=1, end=2, value=3 }
            val imeObjectOut = ByteArrayOutputStream()
            val imeObjectCos = CodedOutputStream.newInstance(imeObjectOut)
            imeObjectCos.writeInt32(1, text.length)
            imeObjectCos.writeInt32(2, text.length)
            imeObjectCos.writeString(3, text)
            imeObjectCos.flush()
            val imeObjectBytes = imeObjectOut.toByteArray()

            // RemoteEditInfo { insert=1, text_field_status(RemoteImeObject)=2 }
            val editInfoOut = ByteArrayOutputStream()
            val editInfoCos = CodedOutputStream.newInstance(editInfoOut)
            editInfoCos.writeInt32(1, 1)
            editInfoCos.writeByteArray(2, imeObjectBytes)
            editInfoCos.flush()
            val editInfoBytes = editInfoOut.toByteArray()

            // RemoteImeBatchEdit { ime_counter=1, field_counter=2, edit_info=3 }
            val batchEditOut = ByteArrayOutputStream()
            val batchEditCos = CodedOutputStream.newInstance(batchEditOut)
            if (imeCounter != 0) {
                batchEditCos.writeInt32(1, imeCounter)
            }
            if (fieldCounter != 0) {
                batchEditCos.writeInt32(2, fieldCounter)
            }
            batchEditCos.writeByteArray(3, editInfoBytes)
            batchEditCos.flush()
            val batchEditBytes = batchEditOut.toByteArray()

            // RemoteMessage { remote_ime_batch_edit=21 }
            val msgOut = ByteArrayOutputStream()
            val msgCos = CodedOutputStream.newInstance(msgOut)
            msgCos.writeByteArray(21, batchEditBytes)
            msgCos.flush()
            return msgOut.toByteArray()
        }

        fun buildVoiceBeginAck(sessionId: Int): ByteArray = Remotemessage.RemoteMessage.newBuilder()
            .setRemoteVoiceBegin(
                Remotemessage.RemoteVoiceBegin.newBuilder()
                    .setSessionId(sessionId),
            )
            .build()
            .toByteArray()

        fun buildVoicePayload(sessionId: Int, samples: ByteArray, length: Int): ByteArray =
            Remotemessage.RemoteMessage.newBuilder()
                .setRemoteVoicePayload(
                    Remotemessage.RemoteVoicePayload.newBuilder()
                        .setSessionId(sessionId)
                        .setSamples(ByteString.copyFrom(samples, 0, length)),
                )
                .build()
                .toByteArray()

        fun buildVoiceEnd(sessionId: Int): ByteArray = Remotemessage.RemoteMessage.newBuilder()
            .setRemoteVoiceEnd(
                Remotemessage.RemoteVoiceEnd.newBuilder()
                    .setSessionId(sessionId),
            )
            .build()
            .toByteArray()

        fun buildYouTubeSearchUri(query: String): String {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) return "https://www.youtube.com/tv#/search"
            val encoded = URLEncoder.encode(trimmed, "UTF-8").replace("+", "%20")
            return "https://www.youtube.com/results?search_query=$encoded"
        }

        fun buildSpotifySearchUri(query: String): String {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) return "spotify:search"
            val encoded = URLEncoder.encode(trimmed, "UTF-8").replace("+", "%20")
            return "spotify:search:$encoded"
        }

        fun formatConnectionError(e: Throwable, host: String): Pair<String, String> {
            val msg = e.message ?: ""
            val isMalformed = e is IllegalArgumentException ||
                (
                    msg.contains("port", ignoreCase = true) &&
                        msg.contains("out of range", ignoreCase = true)
                    )

            val isNotFound = e is NoRouteToHostException ||
                e is UnknownHostException ||
                e is SocketTimeoutException ||
                msg.contains("EHOSTUNREACH", ignoreCase = true) ||
                msg.contains("No route to host", ignoreCase = true) ||
                msg.contains("ENETUNREACH", ignoreCase = true) ||
                msg.contains("timed out", ignoreCase = true) ||
                msg.contains("ETIMEDOUT", ignoreCase = true) ||
                msg.contains("UnknownHost", ignoreCase = true)

            val isRefused = e is ConnectException ||
                msg.contains("ECONNREFUSED", ignoreCase = true) ||
                msg.contains("Connection refused", ignoreCase = true)

            val title = when {
                isMalformed -> "Invalid Address"
                isNotFound -> "Device Not Found"
                isRefused -> "Connection Refused"
                else -> "Connection Failed"
            }

            val description = when {
                isMalformed ->
                    "The IP address \"$host\" is invalid. Please check the address and try again."
                isNotFound ->
                    "Could not find or reach the device at $host.\n\n" +
                        "Make sure the TV is turned on, connected to the same Wi-Fi network, " +
                        "and the IP address is correct."
                isRefused ->
                    "The device at $host refused the connection.\n\n" +
                        "Make sure the TV is turned on and Android TV remote service is active."
                else ->
                    "Could not connect to $host. Please check your network connection and try again."
            }

            return Pair(title, description)
        }
    }

    sealed class ConnectionState {
        object Disconnected : ConnectionState()
        object Connecting : ConnectionState()
        object Connected : ConnectionState()
        object NeedsPairing : ConnectionState()
        data class Error(val message: String, val title: String = "Connection Failed") :
            ConnectionState()
    }

    data class VolumeState(val level: Int = 0, val max: Int = 100, val isMuted: Boolean = false)

    data class VoiceSession(val sessionId: Int, val packageName: String)

    private val _connectionState =
        MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _currentApp = MutableStateFlow<String?>(null)
    val currentApp: StateFlow<String?> = _currentApp.asStateFlow()

    private val _volumeState = MutableStateFlow(VolumeState())
    val volumeState: StateFlow<VolumeState> = _volumeState.asStateFlow()

    private val _activeImeLabel = MutableStateFlow<String?>(null)
    val activeImeLabel: StateFlow<String?> = _activeImeLabel.asStateFlow()

    private val _voiceSession = MutableStateFlow<VoiceSession?>(null)
    val voiceSession: StateFlow<VoiceSession?> = _voiceSession.asStateFlow()

    private var socket: SSLSocket? = null
    private var outputStream: OutputStream? = null
    private val writeLock = Any()
    private var connectionJob: Job? = null
    private val clientScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    @Volatile
    private var imeCounter: Int = 0

    @Volatile
    private var fieldCounter: Int = 0

    @Volatile
    private var hasImeCounterFromInject: Boolean = false

    @Volatile
    private var hasFieldCounterFromInject: Boolean = false

    @Volatile
    private var isExplicitDisconnect: Boolean = false

    fun isConnected(): Boolean =
        _connectionState.value is ConnectionState.Connected && outputStream != null

    private fun sendFramedSafe(bytes: ByteArray, out: OutputStream) {
        synchronized(writeLock) {
            VarintFraming.sendFramedMessage(bytes, out)
        }
    }

    fun connect(host: String, port: Int = 6466) {
        val trimmedHost = host.trim()
        isExplicitDisconnect = false
        imeCounter = 0
        fieldCounter = 0
        hasImeCounterFromInject = false
        hasFieldCounterFromInject = false
        _activeImeLabel.value = null
        _voiceSession.value = null
        connectionJob?.cancel()
        disconnectInternal(keepState = false)

        if (trimmedHost.isEmpty()) {
            _connectionState.value = ConnectionState.Disconnected
            return
        }

        _connectionState.value = ConnectionState.Connecting

        connectionJob = clientScope.launch {
            var retryCount = 0
            var lastException: Throwable? = null

            while (isActive && !isExplicitDisconnect) {
                var wasConnected = false
                var receivedAnyMessage = false
                try {
                    lastException = null
                    val sslContext = sslContextProvider()
                    val sslSocket = sslContext.socketFactory.createSocket() as SSLSocket
                    sslSocket.keepAlive = true
                    sslSocket.tcpNoDelay = true
                    sslSocket.connect(InetSocketAddress(trimmedHost, port), 8000)
                    sslSocket.soTimeout = HANDSHAKE_TIMEOUT_MS
                    sslSocket.startHandshake()

                    socket = sslSocket
                    val input = sslSocket.inputStream
                    val output = sslSocket.outputStream
                    outputStream = output

                    Log.d(TAG, "Connected and handshake complete for $host:$port")
                    retryCount = 0

                    // Read loop
                    while (isActive && !isExplicitDisconnect) {
                        val messageBytes = try {
                            VarintFraming.readFramedMessage(input)
                        } catch (e: Exception) {
                            if (!wasConnected && !isExplicitDisconnect) {
                                throw e
                            }
                            if (isActive && !isExplicitDisconnect) {
                                Log.w(TAG, "Connection lost during read", e)
                            }
                            break
                        }

                        if (!receivedAnyMessage) {
                            receivedAnyMessage = true
                            sslSocket.soTimeout = READ_TIMEOUT_MS
                        }

                        val msg = Remotemessage.RemoteMessage.parseFrom(messageBytes)
                        Log.d(
                            TAG,
                            "Received msg: cfg=${msg.hasRemoteConfigure()} " +
                                "act=${msg.hasRemoteSetActive()} start=${msg.hasRemoteStart()} " +
                                "ping=${msg.hasRemotePingRequest()}/${msg.hasRemotePingResponse()}",
                        )
                        handleIncomingMessage(msg, output)
                        if (_connectionState.value is ConnectionState.Connected) {
                            wasConnected = true
                        }
                    }

                    if (!receivedAnyMessage && !wasConnected && !isExplicitDisconnect && isActive) {
                        throw EOFException("Connection closed before initial remote message")
                    }
                } catch (e: Exception) {
                    lastException = e
                    Log.e(TAG, "Connection failed for $host:$port", e)
                    val isPairingIssue = e is SSLException ||
                        e.cause is SSLException ||
                        e is EOFException ||
                        (
                            e is SocketException &&
                                (
                                    e.message?.contains("reset", ignoreCase = true) == true ||
                                        e.message?.contains("closed", ignoreCase = true) == true ||
                                        e.message?.contains("aborted", ignoreCase = true) == true ||
                                        e.message?.contains(
                                            "broken pipe",
                                            ignoreCase = true,
                                        ) == true
                                    )
                            )
                    if (isPairingIssue && !wasConnected) {
                        _connectionState.value = ConnectionState.NeedsPairing
                        break
                    }
                } finally {
                    disconnectInternal(keepState = true)
                }

                if (isExplicitDisconnect || !isActive) {
                    break
                }

                if (wasConnected && retryCount < MAX_AUTO_RECONNECT_RETRIES) {
                    retryCount++
                    val backoffMs = (retryCount * 1000L).coerceAtMost(3000L)
                    Log.d(
                        TAG,
                        "Connection lost. Reconnecting in ${backoffMs}ms " +
                            "(attempt $retryCount/$MAX_AUTO_RECONNECT_RETRIES)...",
                    )
                    _connectionState.value = ConnectionState.Connecting
                    delay(backoffMs)
                } else {
                    if (_connectionState.value !is ConnectionState.NeedsPairing) {
                        val (title, description) = if (lastException != null && !wasConnected) {
                            formatConnectionError(lastException, host)
                        } else {
                            Pair(
                                "Connection Lost",
                                "Connection to $host was lost. Please reconnect.",
                            )
                        }
                        _connectionState.value = ConnectionState.Error(
                            message = description,
                            title = title,
                        )
                    }
                    break
                }
            }
        }
    }

    private fun handleIncomingMessage(msg: Remotemessage.RemoteMessage, output: OutputStream) {
        if (msg.hasRemoteConfigure()) {
            val serverFeatures = msg.remoteConfigure.code1
            val activeFeatures = if (serverFeatures != 0) {
                SUPPORTED_FEATURES and serverFeatures
            } else {
                SUPPORTED_FEATURES
            }
            val reply = Remotemessage.RemoteMessage.newBuilder()
                .setRemoteConfigure(
                    Remotemessage.RemoteConfigure.newBuilder()
                        .setCode1(activeFeatures)
                        .setDeviceInfo(
                            Remotemessage.RemoteDeviceInfo.newBuilder()
                                .setModel("Nope Remote")
                                .setVendor("Nope")
                                .setUnknown1(1)
                                .setUnknown2("1")
                                .setPackageName("atvremote")
                                .setAppVersion("1.0.0"),
                        ),
                )
                .build()
            sendFramedSafe(reply.toByteArray(), output)
            _connectionState.value = ConnectionState.Connected
        } else if (msg.hasRemoteSetActive()) {
            val reply = Remotemessage.RemoteMessage.newBuilder()
                .setRemoteSetActive(
                    Remotemessage.RemoteSetActive.newBuilder().setActive(SUPPORTED_FEATURES),
                )
                .build()
            sendFramedSafe(reply.toByteArray(), output)
            _connectionState.value = ConnectionState.Connected
        } else if (msg.hasRemoteStart()) {
            _connectionState.value = ConnectionState.Connected
        } else if (msg.hasRemotePingRequest()) {
            val reply = Remotemessage.RemoteMessage.newBuilder()
                .setRemotePingResponse(
                    Remotemessage.RemotePingResponse.newBuilder()
                        .setVal1(msg.remotePingRequest.val1),
                )
                .build()
            sendFramedSafe(reply.toByteArray(), output)
        } else if (msg.hasRemotePingResponse()) {
            Log.d(TAG, "Received ping response: val1=${msg.remotePingResponse.val1}")
        } else if (msg.hasRemoteError()) {
            Log.w(TAG, "Received remote error from TV: value=${msg.remoteError.value}")
        } else if (msg.hasRemoteImeBatchEdit()) {
            if (!hasImeCounterFromInject && msg.remoteImeBatchEdit.imeCounter != 0) {
                imeCounter = msg.remoteImeBatchEdit.imeCounter
            }
            if (!hasFieldCounterFromInject && msg.remoteImeBatchEdit.fieldCounter != 0) {
                fieldCounter = msg.remoteImeBatchEdit.fieldCounter
            }
        } else if (msg.hasRemoteImeKeyInject()) {
            val inject = msg.remoteImeKeyInject
            if (inject.hasAppInfo()) {
                _currentApp.value = inject.appInfo.appPackage
                imeCounter = inject.appInfo.counter
                hasImeCounterFromInject = imeCounter != 0
            }
            if (inject.hasTextFieldStatus()) {
                val status = inject.textFieldStatus
                fieldCounter = status.counterField
                hasFieldCounterFromInject = fieldCounter != 0
                _activeImeLabel.value = if (fieldCounter != 0 || status.label.isNotEmpty()) {
                    status.label.ifEmpty { "active" }
                } else {
                    null
                }
            } else {
                _activeImeLabel.value = null
            }
        } else if (msg.hasRemoteImeShowRequest()) {
            val showReq = msg.remoteImeShowRequest
            if (showReq.hasRemoteTextFieldStatus()) {
                val status = showReq.remoteTextFieldStatus
                fieldCounter = status.counterField
                hasFieldCounterFromInject = true
                _activeImeLabel.value = status.label.ifEmpty { "active" }
            } else {
                _activeImeLabel.value = null
            }
        } else if (msg.hasRemoteVoiceBegin()) {
            val voiceBegin = msg.remoteVoiceBegin
            _voiceSession.value = VoiceSession(
                sessionId = voiceBegin.sessionId,
                packageName = voiceBegin.packageName,
            )
        } else if (msg.hasRemoteVoiceEnd()) {
            val endedId = msg.remoteVoiceEnd.sessionId
            if (_voiceSession.value?.sessionId == endedId) {
                _voiceSession.value = null
            }
        } else if (msg.hasRemoteSetVolumeLevel()) {
            val vol = msg.remoteSetVolumeLevel
            _volumeState.value = VolumeState(
                level = vol.volumeLevel,
                max = vol.volumeMax,
                isMuted = vol.volumeMuted,
            )
        }
    }

    fun sendKey(
        keyCode: Remotemessage.RemoteKeyCode,
        direction: Remotemessage.RemoteDirection = Remotemessage.RemoteDirection.SHORT,
    ) {
        val out = outputStream ?: return
        clientScope.launch {
            try {
                val keyMsg = Remotemessage.RemoteMessage.newBuilder()
                    .setRemoteKeyInject(
                        Remotemessage.RemoteKeyInject.newBuilder()
                            .setKeyCode(keyCode)
                            .setDirection(direction),
                    )
                    .build()
                sendFramedSafe(keyMsg.toByteArray(), out)
            } catch (_: Exception) {}
        }
    }

    fun sendAppLink(appLink: String): Boolean {
        val trimmed = appLink.trim()
        val out = outputStream ?: return false
        if (trimmed.isEmpty()) return false
        clientScope.launch {
            try {
                val appLinkMsg = Remotemessage.RemoteMessage.newBuilder()
                    .setRemoteAppLinkLaunchRequest(
                        Remotemessage.RemoteAppLinkLaunchRequest.newBuilder()
                            .setAppLink(trimmed),
                    )
                    .build()
                sendFramedSafe(appLinkMsg.toByteArray(), out)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to send app link: $trimmed", e)
            }
        }
        return true
    }

    fun sendText(text: String) {
        val out = outputStream ?: return
        if (text.isEmpty()) return
        clientScope.launch {
            try {
                sendTextInternal(text, out)
            } catch (_: Exception) {}
        }
    }

    fun sendTextAndEnter(
        text: String,
        delayMs: Long = 250L,
        useEnterKey: Boolean = true,
    ): Boolean {
        val out = outputStream ?: return false
        if (text.isEmpty()) return false
        clientScope.launch {
            try {
                sendTextInternal(text, out)
                delay(delayMs)
                val keyCode = if (useEnterKey) {
                    Remotemessage.RemoteKeyCode.KEYCODE_ENTER
                } else {
                    Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER
                }
                val keyMsg = Remotemessage.RemoteMessage.newBuilder()
                    .setRemoteKeyInject(
                        Remotemessage.RemoteKeyInject.newBuilder()
                            .setKeyCode(keyCode)
                            .setDirection(Remotemessage.RemoteDirection.SHORT),
                    )
                    .build()
                sendFramedSafe(keyMsg.toByteArray(), out)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to send text and enter", e)
            }
        }
        return true
    }

    private fun sendTextInternal(text: String, out: OutputStream) {
        val payload = buildImeBatchEditPayload(imeCounter, fieldCounter, text)
        sendFramedSafe(payload, out)
    }

    fun requestTvVoiceSearch(): Boolean {
        if (!isConnected()) return false
        sendKey(Remotemessage.RemoteKeyCode.KEYCODE_SEARCH)
        return true
    }

    /**
     * Call from a background thread (e.g. AndroidTvVoiceStreamer onReady) so
     * RemoteVoiceBegin ack is serialized before PCM payloads.
     */
    fun sendVoiceBeginAck(sessionId: Int): Boolean {
        val out = outputStream ?: return false
        return try {
            sendFramedSafe(buildVoiceBeginAck(sessionId), out)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to send voice begin ack", e)
            false
        }
    }

    /**
     * Call from a background thread (e.g. AndroidTvVoiceStreamer onChunk) to
     * preserve strict chunk order.
     */
    fun sendVoicePayload(sessionId: Int, samples: ByteArray, length: Int): Boolean {
        val out = outputStream ?: return false
        if (length <= 0) return true
        return try {
            sendFramedSafe(buildVoicePayload(sessionId, samples, length), out)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to send voice payload", e)
            false
        }
    }

    fun sendVoiceEnd(sessionId: Int): Boolean {
        val out = outputStream
        if (_voiceSession.value?.sessionId == sessionId) {
            _voiceSession.value = null
        }
        if (out == null) return false
        return try {
            sendFramedSafe(buildVoiceEnd(sessionId), out)
            true
        } catch (e: Exception) {
            Log.w(TAG, "Failed to send voice end", e)
            false
        }
    }

    fun sendVoiceEndAsync(sessionId: Int) {
        if (_voiceSession.value?.sessionId == sessionId) {
            _voiceSession.value = null
        }
        val out = outputStream ?: return
        clientScope.launch {
            try {
                sendFramedSafe(buildVoiceEnd(sessionId), out)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to send voice end", e)
            }
        }
    }

    fun sendWakeup(): Boolean {
        if (outputStream == null) return false
        sendKey(Remotemessage.RemoteKeyCode.KEYCODE_WAKEUP)
        return true
    }

    fun sendEnter() {
        sendKey(Remotemessage.RemoteKeyCode.KEYCODE_DPAD_CENTER)
    }

    internal fun processImeMessageForTest(msg: Remotemessage.RemoteMessage) {
        if (msg.hasRemoteImeBatchEdit() ||
            msg.hasRemoteImeKeyInject() ||
            msg.hasRemoteImeShowRequest()
        ) {
            handleIncomingMessage(msg, java.io.ByteArrayOutputStream())
        }
    }

    internal fun currentImeCountersForTest(): Pair<Int, Int> = Pair(imeCounter, fieldCounter)

    fun disconnect() {
        isExplicitDisconnect = true
        connectionJob?.cancel()
        connectionJob = null
        disconnectInternal(keepState = false)
    }

    fun close() {
        disconnect()
        clientScope.cancel()
    }

    private fun disconnectInternal(keepState: Boolean = false) {
        try {
            socket?.session?.invalidate()
            socket?.close()
        } catch (_: Exception) {}
        socket = null
        outputStream = null
        _voiceSession.value = null
        if (!keepState &&
            _connectionState.value !is ConnectionState.Error &&
            _connectionState.value !is ConnectionState.NeedsPairing
        ) {
            _connectionState.value = ConnectionState.Disconnected
        }
    }
}
