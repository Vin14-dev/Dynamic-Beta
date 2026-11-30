package com.dynamicbeta.app.features.wifi

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
import android.os.Build
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandActivityType
import com.dynamicbeta.app.island.IslandEngine
import com.dynamicbeta.app.island.SystemEventKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NetworkIslandController(
    private val context: Context,
    private val settingsFlow: StateFlow<IslandSettings>,
    private val islandEngine: IslandEngine
) {
    private val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val wifiManager =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    private var isStarted = false
    private var wifiInitialized = false

    private val _isWifiConnected = MutableStateFlow(false)
    val isWifiConnected: StateFlow<Boolean> = _isWifiConnected.asStateFlow()

    private val _isVpnConnected = MutableStateFlow(false)
    val isVpnConnected: StateFlow<Boolean> = _isVpnConnected.asStateFlow()

    private val _isHotspotEnabled = MutableStateFlow(false)
    val isHotspotEnabled: StateFlow<Boolean> = _isHotspotEnabled.asStateFlow()

    private val wifiCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            val wasConnected = _isWifiConnected.value
            _isWifiConnected.value = true
            if (wifiInitialized && !wasConnected && settingsFlow.value.wifiEnabled) {
                val durationMs = settingsFlow.value.transientBannerSeconds * 1000L
                islandEngine.updateActivity(
                    type = IslandActivityType.WIFI,
                    activity = IslandActivity.SystemEvent(
                        kind = SystemEventKind.WIFI_ON,
                        title = "Wi-Fi Tersambung",
                        subtitle = "Koneksi jaringan aktif"
                    ),
                    autoDismissAfterMs = durationMs
                )
            }
            wifiInitialized = true
        }

        override fun onLost(network: Network) {
            val stillHasWifi = runCatching {
                cm.getNetworkCapabilities(cm.activeNetwork)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            }.getOrDefault(false)
            if (stillHasWifi) return
            val wasConnected = _isWifiConnected.value
            _isWifiConnected.value = false
            if (wifiInitialized && wasConnected && settingsFlow.value.wifiEnabled) {
                val durationMs = settingsFlow.value.transientBannerSeconds * 1000L
                islandEngine.updateActivity(
                    type = IslandActivityType.WIFI,
                    activity = IslandActivity.SystemEvent(
                        kind = SystemEventKind.WIFI_OFF,
                        title = "Wi-Fi Terputus",
                        subtitle = "Tidak tersambung ke Wi-Fi"
                    ),
                    autoDismissAfterMs = durationMs
                )
            } else {
                islandEngine.clearActivity(IslandActivityType.WIFI)
            }
            wifiInitialized = true
        }
    }

    private val vpnCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _isVpnConnected.value = true
            syncVpnState(true)
        }

        override fun onLost(network: Network) {
            val stillHasVpn = runCatching {
                cm.getNetworkCapabilities(cm.activeNetwork)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
            }.getOrDefault(false)
            if (stillHasVpn) return
            _isVpnConnected.value = false
            syncVpnState(false)
        }
    }

    private val networkStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            when (action) {
                ACTION_WIFI_AP_STATE_CHANGED -> handleHotspotIntent(intent)
                WifiManager.WIFI_STATE_CHANGED_ACTION -> {
                    val wifiState = intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_UNKNOWN)
                    if (wifiState == WifiManager.WIFI_STATE_DISABLED || wifiState == WifiManager.WIFI_STATE_DISABLING) {
                        _isWifiConnected.value = false
                        islandEngine.clearActivity(IslandActivityType.WIFI)
                    }
                }
            }
        }
    }

    fun start() {
        if (isStarted) {
            refreshVerifiedStates()
            return
        }
        isStarted = true

        val activeCaps = runCatching { cm.getNetworkCapabilities(cm.activeNetwork) }.getOrNull()
        _isWifiConnected.value = activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val vpnNow = activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
        _isVpnConnected.value = vpnNow
        syncVpnState(vpnNow)
        wifiInitialized = true

        val wifiReq = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()
        val vpnReq = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_VPN)
            .removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
            .build()

        runCatching { cm.registerNetworkCallback(wifiReq, wifiCallback) }
        runCatching { cm.registerNetworkCallback(vpnReq, vpnCallback) }

        val filter = IntentFilter().apply {
            addAction(ACTION_WIFI_AP_STATE_CHANGED)
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
        }
        val stickyIntent = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(networkStateReceiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                context.registerReceiver(networkStateReceiver, filter)
            }
        }.getOrNull()

        if (stickyIntent?.action == ACTION_WIFI_AP_STATE_CHANGED) {
            handleHotspotIntent(stickyIntent)
        } else {
            verifyHotspotViaWifiManager()
        }
    }

    fun refreshVerifiedStates() {
        val sticky = runCatching {
            context.registerReceiver(null, IntentFilter(ACTION_WIFI_AP_STATE_CHANGED))
        }.getOrNull()
        if (sticky != null) {
            handleHotspotIntent(sticky)
        } else {
            verifyHotspotViaWifiManager()
        }
        val activeCaps = runCatching { cm.getNetworkCapabilities(cm.activeNetwork) }.getOrNull()
        val vpnNow = activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
        _isVpnConnected.value = vpnNow
        syncVpnState(vpnNow)
    }

    fun stop() {
        if (!isStarted) return
        isStarted = false
        runCatching { cm.unregisterNetworkCallback(wifiCallback) }
        runCatching { cm.unregisterNetworkCallback(vpnCallback) }
        runCatching { context.unregisterReceiver(networkStateReceiver) }
        islandEngine.clearActivity(IslandActivityType.HOTSPOT)
        islandEngine.clearActivity(IslandActivityType.WIFI)
        islandEngine.clearActivity(IslandActivityType.VPN)
    }

    private fun handleHotspotIntent(intent: Intent) {
        if (!intent.hasExtra("wifi_state")) {
            verifyHotspotViaWifiManager()
            return
        }
        val state = intent.getIntExtra("wifi_state", WIFI_AP_STATE_DISABLED)
        val normalizedState = if (state >= 10) state else state + 10
        when (normalizedState) {
            WIFI_AP_STATE_ENABLED -> applyHotspotState(true)
            WIFI_AP_STATE_DISABLED, WIFI_AP_STATE_DISABLING, WIFI_AP_STATE_FAILED -> applyHotspotState(false)
        }
    }

    private fun verifyHotspotViaWifiManager() {
        val wm = wifiManager ?: return
        val verifiedEnabled = runCatching {
            val method = wm.javaClass.getDeclaredMethod("isWifiApEnabled")
            method.isAccessible = true
            method.invoke(wm) as? Boolean
        }.getOrNull() ?: runCatching {
            val method = wm.javaClass.getDeclaredMethod("getWifiApState")
            method.isAccessible = true
            val raw = method.invoke(wm) as? Int ?: return@runCatching null
            val norm = if (raw >= 10) raw else raw + 10
            norm == WIFI_AP_STATE_ENABLED
        }.getOrNull()

        if (verifiedEnabled != null) {
            applyHotspotState(verifiedEnabled)
        }
    }

    private fun applyHotspotState(enabled: Boolean) {
        _isHotspotEnabled.value = enabled
        if (enabled && settingsFlow.value.hotspotEnabled) {
            islandEngine.updateActivity(
                type = IslandActivityType.HOTSPOT,
                activity = IslandActivity.Hotspot(
                    isEnabled = true,
                    title = "Hotspot Aktif",
                    subtitle = "Berbagi koneksi internet"
                ),
                autoDismissAfterMs = null
            )
        } else {
            islandEngine.clearActivity(IslandActivityType.HOTSPOT)
        }
    }

    private fun syncVpnState(connected: Boolean) {
        if (connected && settingsFlow.value.vpnEnabled) {
            islandEngine.updateActivity(
                type = IslandActivityType.VPN,
                activity = IslandActivity.SystemEvent(
                    kind = SystemEventKind.VPN_ON,
                    title = "VPN Terhubung",
                    subtitle = "Koneksi terenkripsi aktif",
                    persistent = true
                ),
                autoDismissAfterMs = null
            )
        } else {
            islandEngine.clearActivity(IslandActivityType.VPN)
        }
    }

    companion object {
        private const val ACTION_WIFI_AP_STATE_CHANGED = "android.net.wifi.WIFI_AP_STATE_CHANGED"
        private const val WIFI_AP_STATE_DISABLING = 10
        private const val WIFI_AP_STATE_DISABLED = 11
        private const val WIFI_AP_STATE_ENABLED = 13
        private const val WIFI_AP_STATE_FAILED = 14
    }
}