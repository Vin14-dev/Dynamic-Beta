package com.dynamicbeta.app.features.battery

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.dynamicbeta.app.domain.entity.ChargingSource
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandActivityType
import com.dynamicbeta.app.island.IslandEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

class BatteryIslandController(
    private val context: Context,
    private val settingsFlow: StateFlow<IslandSettings>,
    private val islandEngine: IslandEngine
) {
    private val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    private var isRegistered = false
    private var manualPreviewActive = false

    private val _batteryActivity = MutableStateFlow(
        IslandActivity.Battery(
            percentage = 100,
            isCharging = false,
            chargingSource = ChargingSource.NONE,
            isFull = false,
            isLow = false,
            currentMa = null,
            wattageW = null
        )
    )
    val batteryActivity: StateFlow<IslandActivity.Battery> = _batteryActivity.asStateFlow()

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent == null) return
            when (intent.action) {
                Intent.ACTION_BATTERY_CHANGED -> handleBatteryIntent(intent)
                Intent.ACTION_POWER_CONNECTED -> {
                    manualPreviewActive = false
                    val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                    if (sticky != null) handleBatteryIntent(sticky)
                }
                Intent.ACTION_POWER_DISCONNECTED -> {
                    manualPreviewActive = false
                    val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                    if (sticky != null) handleBatteryIntent(sticky) else islandEngine.clearActivity(IslandActivityType.BATTERY)
                }
            }
        }
    }

    fun start() {
        if (isRegistered) {
            val sticky = runCatching {
                context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            }.getOrNull()
            if (sticky != null) handleBatteryIntent(sticky)
            return
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        val sticky = runCatching { context.registerReceiver(receiver, filter) }.getOrNull()
        isRegistered = true
        if (sticky != null) {
            handleBatteryIntent(sticky)
        }
    }

    fun stop() {
        if (!isRegistered) return
        runCatching { context.unregisterReceiver(receiver) }
        isRegistered = false
        manualPreviewActive = false
        islandEngine.clearActivity(IslandActivityType.BATTERY)
    }

    fun showCurrentBatteryInIsland() {
        val current = _batteryActivity.value
        val persistent = current.isCharging || (current.isLow && settingsFlow.value.lowBatteryAlertEnabled)
        manualPreviewActive = !persistent
        islandEngine.updateActivity(
            type = IslandActivityType.BATTERY,
            activity = current,
            autoDismissAfterMs = if (persistent) null else settingsFlow.value.transientBannerSeconds * 1000L
        )
    }

    private fun handleBatteryIntent(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val percentage = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else _batteryActivity.value.percentage

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)

        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            (status == BatteryManager.BATTERY_STATUS_FULL && plugged != 0) ||
            plugged != 0
        val isFull = status == BatteryManager.BATTERY_STATUS_FULL || (isCharging && percentage >= 100)
        val isLow = !isCharging && percentage <= 15

        val source = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_USB -> ChargingSource.USB
            BatteryManager.BATTERY_PLUGGED_AC -> ChargingSource.AC
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> ChargingSource.WIRELESS
            else -> ChargingSource.NONE
        }

        val rawMicroAmps = runCatching {
            batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        }.getOrDefault(0)
        val currentMa = if (rawMicroAmps != 0 && rawMicroAmps != Int.MIN_VALUE) {
            val absVal = abs(rawMicroAmps)
            if (absVal > 10_000) absVal / 1000 else absVal
        } else {
            null
        }
        val wattage = if (currentMa != null && voltageMv > 1000) {
            ((currentMa * voltageMv) / 1_000_000f).takeIf { it in 0.2f..150f }
        } else {
            null
        }

        val state = IslandActivity.Battery(
            percentage = percentage,
            isCharging = isCharging,
            chargingSource = source,
            isFull = isFull,
            isLow = isLow,
            currentMa = currentMa,
            wattageW = wattage
        )
        _batteryActivity.value = state

        val settings = settingsFlow.value
        if (!settings.batteryEnabled) {
            islandEngine.clearActivity(IslandActivityType.BATTERY)
            return
        }

        val shouldShowPersistent = isCharging || (isLow && settings.lowBatteryAlertEnabled)
        if (shouldShowPersistent) {
            manualPreviewActive = false
            val autoDismiss = if (isCharging && settings.batteryChargingBannerOnly) {
                settings.transientBannerSeconds * 1000L
            } else {
                null
            }
            islandEngine.updateActivity(
                type = IslandActivityType.BATTERY,
                activity = state,
                autoDismissAfterMs = autoDismiss
            )
        } else if (!manualPreviewActive) {
            islandEngine.clearActivity(IslandActivityType.BATTERY)
        }
    }
}