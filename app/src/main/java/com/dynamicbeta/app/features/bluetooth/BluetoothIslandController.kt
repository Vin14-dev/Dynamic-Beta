package com.dynamicbeta.app.features.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHeadset
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import com.dynamicbeta.app.core.permissions.PermissionManager
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandActivityType
import com.dynamicbeta.app.island.IslandEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BluetoothIslandController(
    private val context: Context,
    private val permissionManager: PermissionManager,
    private val settingsFlow: StateFlow<IslandSettings>,
    private val islandEngine: IslandEngine
) {
    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val adapter: BluetoothAdapter?
        get() = bluetoothManager?.adapter

    private var isRegistered = false
    private var a2dpProxy: BluetoothProfile? = null
    private var headsetProxy: BluetoothProfile? = null

    private val _bluetoothActivity = MutableStateFlow(
        IslandActivity.Bluetooth(
            isEnabled = adapter?.isEnabled == true,
            isConnected = false,
            deviceName = null,
            isAudioDevice = false,
            batteryPercent = null
        )
    )
    val bluetoothActivity: StateFlow<IslandActivity.Bluetooth> = _bluetoothActivity.asStateFlow()

    private val _bondedDevices = MutableStateFlow<List<String>>(emptyList())
    val bondedDevices: StateFlow<List<String>> = _bondedDevices.asStateFlow()

    private val profileListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            when (profile) {
                BluetoothProfile.A2DP -> a2dpProxy = proxy
                BluetoothProfile.HEADSET -> headsetProxy = proxy
            }
            syncFromAdapterAndProfiles()
        }

        override fun onServiceDisconnected(profile: Int) {
            when (profile) {
                BluetoothProfile.A2DP -> a2dpProxy = null
                BluetoothProfile.HEADSET -> headsetProxy = null
            }
        }
    }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent == null) return
            when (intent.action) {
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    when (state) {
                        BluetoothAdapter.STATE_ON -> {
                            refreshBondedDevices()
                            syncFromAdapterAndProfiles(forceEnabled = true)
                        }
                        BluetoothAdapter.STATE_OFF, BluetoothAdapter.STATE_TURNING_OFF -> {
                            val updated = IslandActivity.Bluetooth(
                                isEnabled = false,
                                isConnected = false,
                                deviceName = null,
                                isAudioDevice = false,
                                batteryPercent = null
                            )
                            _bluetoothActivity.value = updated
                            islandEngine.clearActivity(IslandActivityType.BLUETOOTH)
                        }
                    }
                }
                BluetoothDevice.ACTION_ACL_CONNECTED -> {
                    val device = extractDevice(intent)
                    val updated = IslandActivity.Bluetooth(
                        isEnabled = true,
                        isConnected = true,
                        deviceName = safeDeviceName(device),
                        isAudioDevice = isAudioDevice(device),
                        batteryPercent = readDeviceBattery(device)
                    )
                    _bluetoothActivity.value = updated
                    refreshBondedDevices()
                    syncEngineWithCurrentState(updated)
                }
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                    val stillOn = adapter?.isEnabled == true
                    if (!stillOn) {
                        val offState = IslandActivity.Bluetooth(false, false, null, false, null)
                        _bluetoothActivity.value = offState
                        islandEngine.clearActivity(IslandActivityType.BLUETOOTH)
                    } else {
                        syncFromAdapterAndProfiles(forceEnabled = true)
                    }
                }
                BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED,
                BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED -> {
                    val conn = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_DISCONNECTED)
                    if (conn == BluetoothProfile.STATE_CONNECTED) {
                        val device = extractDevice(intent)
                        val updated = IslandActivity.Bluetooth(
                            isEnabled = true,
                            isConnected = true,
                            deviceName = safeDeviceName(device),
                            isAudioDevice = true,
                            batteryPercent = readDeviceBattery(device)
                        )
                        _bluetoothActivity.value = updated
                        syncEngineWithCurrentState(updated)
                    } else if (conn == BluetoothProfile.STATE_DISCONNECTED) {
                        val stillOn = adapter?.isEnabled == true
                        if (!stillOn) {
                            islandEngine.clearActivity(IslandActivityType.BLUETOOTH)
                        } else {
                            syncFromAdapterAndProfiles(forceEnabled = true)
                        }
                    }
                }
            }
        }
    }

    fun start() {
        if (!isRegistered) {
            val filter = IntentFilter().apply {
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
                addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
                addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
                addAction(BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED)
            }
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
                } else {
                    context.registerReceiver(receiver, filter)
                }
                isRegistered = true
            }
            runCatching {
                adapter?.getProfileProxy(context, profileListener, BluetoothProfile.A2DP)
                adapter?.getProfileProxy(context, profileListener, BluetoothProfile.HEADSET)
            }
        }
        refreshSnapshot()
    }

    fun stop() {
        if (isRegistered) {
            runCatching { context.unregisterReceiver(receiver) }
            isRegistered = false
        }
        a2dpProxy?.let { runCatching { adapter?.closeProfileProxy(BluetoothProfile.A2DP, it) } }
        headsetProxy?.let { runCatching { adapter?.closeProfileProxy(BluetoothProfile.HEADSET, it) } }
        a2dpProxy = null
        headsetProxy = null
        islandEngine.clearActivity(IslandActivityType.BLUETOOTH)
    }

    fun refreshSnapshot() {
        refreshBondedDevices()
        syncFromAdapterAndProfiles()
    }

    @SuppressLint("MissingPermission")
    private fun syncFromAdapterAndProfiles(forceEnabled: Boolean = false) {
        val btAdapter = adapter
        val enabled = forceEnabled || btAdapter?.isEnabled == true
        if (!enabled) {
            val off = IslandActivity.Bluetooth(
                isEnabled = false,
                isConnected = false,
                deviceName = null,
                isAudioDevice = false,
                batteryPercent = null
            )
            _bluetoothActivity.value = off
            islandEngine.clearActivity(IslandActivityType.BLUETOOTH)
            return
        }

        var connectedDevice: BluetoothDevice? = null
        var audioConnected = false

        if (permissionManager.hasBluetoothConnectPermission()) {
            val a2dpDevices = runCatching { a2dpProxy?.connectedDevices.orEmpty() }.getOrDefault(emptyList())
            val hsDevices = runCatching { headsetProxy?.connectedDevices.orEmpty() }.getOrDefault(emptyList())
            connectedDevice = a2dpDevices.firstOrNull() ?: hsDevices.firstOrNull()
            if (connectedDevice != null) {
                audioConnected = true
            } else {
                val a2dpState = runCatching { btAdapter?.getProfileConnectionState(BluetoothProfile.A2DP) }.getOrDefault(BluetoothProfile.STATE_DISCONNECTED)
                val hsState = runCatching { btAdapter?.getProfileConnectionState(BluetoothProfile.HEADSET) }.getOrDefault(BluetoothProfile.STATE_DISCONNECTED)
                audioConnected = a2dpState == BluetoothProfile.STATE_CONNECTED || hsState == BluetoothProfile.STATE_CONNECTED
            }
        }

        val updated = if (connectedDevice != null) {
            IslandActivity.Bluetooth(
                isEnabled = true,
                isConnected = true,
                deviceName = safeDeviceName(connectedDevice),
                isAudioDevice = audioConnected || isAudioDevice(connectedDevice),
                batteryPercent = readDeviceBattery(connectedDevice)
            )
        } else if (audioConnected) {
            IslandActivity.Bluetooth(
                isEnabled = true,
                isConnected = true,
                deviceName = "Bluetooth Audio",
                isAudioDevice = true,
                batteryPercent = null
            )
        } else {
            IslandActivity.Bluetooth(
                isEnabled = true,
                isConnected = false,
                deviceName = "Bluetooth Aktif",
                isAudioDevice = false,
                batteryPercent = null
            )
        }

        _bluetoothActivity.value = updated
        syncEngineWithCurrentState(updated)
    }

    private fun syncEngineWithCurrentState(activity: IslandActivity.Bluetooth) {
        if (!activity.isEnabled || !settingsFlow.value.bluetoothEnabled) {
            islandEngine.clearActivity(IslandActivityType.BLUETOOTH)
            return
        }
        islandEngine.updateActivity(
            type = IslandActivityType.BLUETOOTH,
            activity = activity,
            autoDismissAfterMs = null
        )
    }

    @SuppressLint("MissingPermission")
    private fun refreshBondedDevices() {
        if (!permissionManager.hasBluetoothConnectPermission()) {
            _bondedDevices.value = emptyList()
            return
        }
        val names = runCatching {
            adapter?.bondedDevices
                ?.mapNotNull { it.name?.takeIf { n -> n.isNotBlank() } }
                ?.sorted()
                .orEmpty()
        }.getOrDefault(emptyList())
        _bondedDevices.value = names
    }

    @Suppress("DEPRECATION")
    private fun extractDevice(intent: Intent): BluetoothDevice? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }
    }

    @SuppressLint("MissingPermission")
    private fun safeDeviceName(device: BluetoothDevice?): String? {
        if (device == null) return null
        if (!permissionManager.hasBluetoothConnectPermission()) return "Bluetooth Audio"
        return runCatching { device.name?.takeIf { it.isNotBlank() } }.getOrNull() ?: "Perangkat Bluetooth"
    }

    @SuppressLint("MissingPermission")
    private fun isAudioDevice(device: BluetoothDevice?): Boolean {
        if (device == null || !permissionManager.hasBluetoothConnectPermission()) return false
        return runCatching {
            device.bluetoothClass?.majorDeviceClass == BluetoothClass.Device.Major.AUDIO_VIDEO
        }.getOrDefault(false)
    }

    private fun readDeviceBattery(device: BluetoothDevice?): Int? {
        if (device == null || !permissionManager.hasBluetoothConnectPermission()) return null
        return runCatching {
            val method = device.javaClass.getMethod("getBatteryLevel")
            val level = method.invoke(device) as? Int ?: -1
            if (level in 0..100) level else null
        }.getOrNull()
    }
}