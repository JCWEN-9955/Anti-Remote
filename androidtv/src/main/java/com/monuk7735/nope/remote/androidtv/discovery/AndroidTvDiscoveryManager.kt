package com.monuk7735.nope.remote.androidtv.discovery

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.util.Log
import java.net.Inet4Address
import java.net.InetAddress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DiscoveredTvDevice(val name: String, val host: String, val port: Int)

/**
 * Finds Android TV devices with mDNS.
 *
 * Framework callbacks arrive on their own threads. They are all forwarded to the main thread, so
 * the state below needs no locks. Callbacks of an earlier scan are recognised by [generation].
 */
class AndroidTvDiscoveryManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
    private val nsdManager = appContext.getSystemService(Context.NSD_SERVICE) as? NsdManager
    private val wifiManager = appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val connectivityManager =
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val _discoveredDevices = MutableStateFlow<List<DiscoveredTvDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<DiscoveredTvDevice>> = _discoveredDevices.asStateFlow()

    private val _isDiscovering = MutableStateFlow(false)
    val isDiscovering: StateFlow<Boolean> = _isDiscovering.asStateFlow()

    private var multicastLock: WifiManager.MulticastLock? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var currentNetwork: Network? = null
    private var networkChangeJob: Job? = null

    private var generation = 0
    private val listeners = mutableListOf<NsdManager.DiscoveryListener>()
    private val resolveQueue = ArrayDeque<NsdServiceInfo>()
    private var isResolving = false

    fun startDiscovery() {
        registerNetworkCallback()
        if (!_isDiscovering.value) startScan(delayMs = 0L)
    }

    /** Starts over with an empty list. */
    fun rescan() {
        registerNetworkCallback()
        stopScan()
        _discoveredDevices.value = emptyList()
        // NsdManager needs a moment to release the previous listeners.
        startScan(delayMs = RESTART_DELAY_MS)
    }

    /** Stops scanning and releases everything. Devices found so far stay available. */
    fun stopDiscovery() {
        stopScan()
        scope.coroutineContext.cancelChildren()
        networkCallback?.let { runCatching { connectivityManager?.unregisterNetworkCallback(it) } }
        networkCallback = null
        currentNetwork = null
    }

    private fun startScan(delayMs: Long) {
        val scan = ++generation
        _isDiscovering.value = true
        scope.launch {
            delay(delayMs)
            if (scan != generation) return@launch
            acquireMulticastLock()
            discover(SERVICE_TYPE_V2, scan)
            delay(SECOND_TYPE_DELAY_MS)
            if (scan != generation) return@launch
            discover(SERVICE_TYPE_V1, scan)
            delay(SCAN_TIMEOUT_MS)
            if (scan == generation) stopScan()
        }
    }

    private fun stopScan() {
        generation++
        _isDiscovering.value = false
        listeners.forEach { listener ->
            // Throws when the listener never got to start.
            runCatching { nsdManager?.stopServiceDiscovery(listener) }
        }
        listeners.clear()
        resolveQueue.clear()
        isResolving = false
        runCatching { multicastLock?.takeIf { it.isHeld }?.release() }
        multicastLock = null
    }

    private fun acquireMulticastLock() {
        multicastLock = runCatching {
            wifiManager?.createMulticastLock("AntiRemote_mDNS")?.apply {
                setReferenceCounted(false)
                acquire()
            }
        }.getOrNull()
    }

    private fun discover(serviceType: String, scan: Int) {
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) = Unit
            override fun onDiscoveryStopped(serviceType: String) = Unit
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) = Unit

            override fun onServiceFound(serviceInfo: NsdServiceInfo) = onMain(scan) {
                resolveQueue.add(serviceInfo)
                resolveNext(scan)
            }

            override fun onServiceLost(serviceInfo: NsdServiceInfo) = onMain(scan) {
                val name = cleanServiceName(serviceInfo.serviceName.orEmpty())
                _discoveredDevices.update { devices -> devices.filterNot { it.name == name } }
            }

            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) =
                onMain(scan) {
                    Log.w(TAG, "Discovery of $serviceType failed: $errorCode")
                    listeners.remove(this)
                    if (listeners.isEmpty()) stopScan()
                }
        }
        listeners.add(listener)
        runCatching {
            nsdManager?.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, listener)
        }.onFailure { listeners.remove(listener) }
    }

    private fun onMain(scan: Int, block: () -> Unit) {
        scope.launch { if (scan == generation) block() }
    }

    /** Older Android versions resolve only one service at a time. */
    @Suppress("DEPRECATION")
    private fun resolveNext(scan: Int) {
        if (isResolving) return
        val service = resolveQueue.removeFirstOrNull() ?: return
        isResolving = true

        fun finish() {
            isResolving = false
            resolveNext(scan)
        }

        val listener = object : NsdManager.ResolveListener {
            override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) =
                onMain(scan) { finish() }

            override fun onServiceResolved(serviceInfo: NsdServiceInfo) = onMain(scan) {
                addDevice(serviceInfo)
                finish()
            }
        }
        runCatching { nsdManager?.resolveService(service, listener) }.onFailure { finish() }
    }

    private fun addDevice(info: NsdServiceInfo) {
        val host = preferredAddress(info)?.hostAddress ?: return
        val name = cleanServiceName(info.serviceName.orEmpty()).ifEmpty { host }
        _discoveredDevices.update { devices ->
            if (devices.any { it.host == host }) {
                devices
            } else {
                devices + DiscoveredTvDevice(name, host, info.port)
            }
        }
    }

    /** Link-local IPv6 addresses carry an interface name that means nothing after a restart. */
    @Suppress("DEPRECATION")
    private fun preferredAddress(info: NsdServiceInfo): InetAddress? {
        val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            info.hostAddresses
        } else {
            listOfNotNull(info.host)
        }
        return addresses.firstOrNull { it is Inet4Address }
            ?: addresses.firstOrNull { !it.isLinkLocalAddress }
    }

    private fun registerNetworkCallback() {
        if (networkCallback != null) return
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = onNetworkChanged(network)
            override fun onLost(network: Network) = onNetworkChanged(null)
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                connectivityManager?.registerDefaultNetworkCallback(callback)
            } else {
                val request = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                connectivityManager?.registerNetworkCallback(request, callback)
            }
            networkCallback = callback
        }.onFailure { Log.w(TAG, "Cannot watch the network", it) }
    }

    private fun onNetworkChanged(network: Network?) {
        scope.launch {
            val previous = currentNetwork
            currentNetwork = network
            // The first callback only reports the network we are already on.
            if (network == null || previous == null || previous == network) return@launch
            networkChangeJob?.cancel()
            networkChangeJob = scope.launch {
                delay(NETWORK_SETTLE_MS)
                rescan()
            }
        }
    }

    companion object {
        private const val TAG = "TvDiscovery"
        const val SERVICE_TYPE_V2 = "_androidtvremote2._tcp"
        const val SERVICE_TYPE_V1 = "_androidtvremote._tcp"
        private const val SCAN_TIMEOUT_MS = 15_000L
        private const val RESTART_DELAY_MS = 300L
        private const val SECOND_TYPE_DELAY_MS = 200L
        private const val NETWORK_SETTLE_MS = 600L

        internal fun cleanServiceName(rawName: String): String =
            rawName.replace("\\032", " ").replace("\\", "").trim()
    }
}
