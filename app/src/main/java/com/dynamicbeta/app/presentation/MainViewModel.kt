package com.dynamicbeta.app.presentation

import android.app.Application
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dynamicbeta.app.DynamicBetaApplication
import com.dynamicbeta.app.core.utils.PendingIntentHelper
import com.dynamicbeta.app.domain.entity.BubbleCategory
import com.dynamicbeta.app.domain.entity.BubbleShapeConfig
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.domain.entity.IslandTextTarget
import com.dynamicbeta.app.domain.entity.IslandTextVisibility
import com.dynamicbeta.app.domain.entity.PermissionSummary
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandActivityType
import com.dynamicbeta.app.island.IslandState
import com.dynamicbeta.app.island.SystemEventKind
import com.dynamicbeta.app.service.IslandOverlayService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class InstalledAppItem(
    val packageName: String,
    val label: String
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as DynamicBetaApplication
    private val repository = app.settingsRepository

    val settings: StateFlow<IslandSettings> = app.settingsState
    val islandState: StateFlow<IslandState> = app.islandEngine.state
    val isServiceRunning: StateFlow<Boolean> = IslandOverlayService.isRunning
    val permissions: StateFlow<PermissionSummary> = app.permissionManager.summary
    val musicActivity: StateFlow<IslandActivity.Music?> = app.musicController.musicActivity
    val clockTimerActivity: StateFlow<IslandActivity.Timer?> = app.clockTimerAdapter.timerActivity
    val stopwatchActivity: StateFlow<IslandActivity.Timer?> = app.clockTimerAdapter.stopwatchActivity
    val clockAlarmActivity: StateFlow<IslandActivity.Alarm?> = app.clockAlarmAdapter.alarmActivity
    val nextSystemAlarmText: StateFlow<String?> = app.clockAlarmAdapter.nextSystemAlarmText
    val batteryActivity: StateFlow<IslandActivity.Battery> = app.batteryController.batteryActivity
    val bluetoothActivity: StateFlow<IslandActivity.Bluetooth> = app.bluetoothController.bluetoothActivity
    val bondedDevices: StateFlow<List<String>> = app.bluetoothController.bondedDevices
    val isWifiConnected: StateFlow<Boolean> = app.networkController.isWifiConnected
    val isVpnConnected: StateFlow<Boolean> = app.networkController.isVpnConnected
    val isHotspotEnabled: StateFlow<Boolean> = app.networkController.isHotspotEnabled
    val flashlightActivity: StateFlow<IslandActivity.Flashlight> = app.flashlightController.flashlightActivity
    val hasStepSensor: StateFlow<Boolean> = app.systemEventsController.hasStepSensor
    val stepsToday: StateFlow<Int> = app.systemEventsController.stepsToday

    val controlsHelper = app.controlsHelper

    private val _installedApps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppItem>> = _installedApps.asStateFlow()

    init {
        app.batteryController.start()
        app.bluetoothController.start()
        app.networkController.start()
        app.flashlightController.start()
        app.systemEventsController.start()
        app.clockAlarmAdapter.start()
        app.musicController.start()
        refreshSystemState()
    }

    fun refreshSystemState() {
        app.permissionManager.refresh()
        app.bluetoothController.refreshSnapshot()
        app.networkController.refreshVerifiedStates()
        app.systemEventsController.syncDndState()
        app.clockAlarmAdapter.refreshNextSystemAlarm()
        app.systemEventsController.startStepSensorIfAllowed()
        app.musicController.start()
        val current = settings.value
        if (current.isIslandEnabled && app.permissionManager.hasOverlayPermission()) {
            IslandOverlayService.start(app)
        } else if (!app.permissionManager.hasOverlayPermission() && isServiceRunning.value) {
            IslandOverlayService.stop(app)
        }
    }

    fun updateSettings(transform: (IslandSettings) -> IslandSettings) {
        viewModelScope.launch { repository.update(transform) }
    }

    fun updateBubbleConfig(
        category: BubbleCategory,
        transform: (BubbleShapeConfig) -> BubbleShapeConfig
    ) {
        updateSettings { cur ->
            val updated = transform(cur.bubbleConfigFor(category))
            cur.withBubbleConfig(category, updated)
        }
    }

    fun updateTextVisibility(
        target: IslandTextTarget,
        transform: (IslandTextVisibility) -> IslandTextVisibility
    ) {
        updateSettings { cur ->
            val updated = transform(cur.textVisibilityFor(target))
            cur.withTextVisibility(target, updated)
        }
    }

    fun resetTextVisibility(target: IslandTextTarget) {
        updateSettings { cur -> cur.withTextVisibility(target, IslandTextVisibility()) }
    }

    fun resetBubbleConfig(category: BubbleCategory) {
        val defaultCfg = when (category) {
            BubbleCategory.MUSIC -> BubbleShapeConfig.defaultMusic()
            BubbleCategory.TIMER -> BubbleShapeConfig.defaultTimer()
            BubbleCategory.ALARM -> BubbleShapeConfig.defaultAlarm()
            BubbleCategory.COMPACT -> BubbleShapeConfig.defaultCompact()
            BubbleCategory.EXPANDED -> BubbleShapeConfig.defaultExpanded()
            BubbleCategory.SECONDARY_PILL -> BubbleShapeConfig.defaultSecondaryPill()
        }
        updateSettings { cur -> cur.withBubbleConfig(category, defaultCfg) }
    }

    fun setIslandEnabled(enabled: Boolean): Boolean {
        if (enabled && !app.permissionManager.hasOverlayPermission()) return false
        viewModelScope.launch {
            repository.update { it.copy(isIslandEnabled = enabled) }
            if (enabled) IslandOverlayService.start(app) else IslandOverlayService.stop(app)
        }
        return true
    }

    fun toggleBriefShortcut(packageName: String) {
        updateSettings { cur ->
            val list = cur.briefShortcutPackages.toMutableList()
            if (packageName in list) {
                list.remove(packageName)
            } else if (list.size < 6) {
                list.add(packageName)
            }
            cur.copy(briefShortcutPackages = list)
        }
    }

    fun setLauncherIconHidden(hidden: Boolean): Boolean {
        if (hidden && !settings.value.tileRecoveryVerified) return false
        val applied = app.controlsHelper.setLauncherIconVisible(!hidden)
        if (applied) {
            updateSettings { it.copy(launcherIconHidden = hidden) }
        }
        return applied
    }

    fun markTileRecoveryTested() {
        updateSettings { it.copy(tileRecoveryVerified = true) }
    }

    fun resetAppearanceDefaults() {
        viewModelScope.launch { repository.resetAppearanceDefaults() }
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            app.controlsHelper.setLauncherIconVisible(true)
            IslandOverlayService.stop(app)
            repository.resetAllSettings()
        }
    }

    fun loadInstalledApps() {
        if (_installedApps.value.isNotEmpty()) return
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                val pm = app.packageManager
                val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                @Suppress("DEPRECATION")
                val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
                resolved.mapNotNull { info ->
                    val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                    if (pkg == app.packageName) return@mapNotNull null
                    val label = info.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                    InstalledAppItem(pkg, label)
                }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
            }
            _installedApps.value = loaded
        }
    }

    fun toggleDisplayMode() = app.islandEngine.toggleDisplayMode()
    fun collapseIsland() = app.islandEngine.collapse()
    fun openRightPill() = app.islandEngine.openRightPill()
    fun openLeftPill() = app.islandEngine.openLeftPill()
    fun openPendingIntent(intent: PendingIntent?) {
        PendingIntentHelper.sendSafely(app, intent)
    }
    fun toggleMusicPlayPause() = app.musicController.togglePlayPause()
    fun skipMusicNext() = app.musicController.skipNext()
    fun skipMusicPrevious() = app.musicController.skipPrevious()
    fun seekMusicFraction(fraction: Float) = app.musicController.seekFraction(fraction)
    fun startNativeClockTimer(durationSeconds: Int, label: String = "Timer", launchClockApp: Boolean = true) {
        app.clockTimerAdapter.startNativeClockTimer(durationSeconds, label, launchClockApp)
    }
    fun startStopwatch() = app.clockTimerAdapter.startStopwatch()
    fun toggleTimerPauseResume() = app.clockTimerAdapter.toggleTimerPauseResume()
    fun dismissTimer() = app.clockTimerAdapter.clearTimer()
    fun toggleStopwatchPauseResume() = app.clockTimerAdapter.toggleStopwatchPauseResume()
    fun dismissStopwatch() = app.clockTimerAdapter.clearStopwatch()
    fun toggleFlashlight() = app.flashlightController.toggleFlashlight()
    fun setFlashlightStrength(level: Int) = app.flashlightController.setStrengthLevel(level)
    fun showBatteryInIsland() = app.batteryController.showCurrentBatteryInIsland()

    fun previewDemoThreePills() {
        app.islandEngine.updateActivity(
            IslandActivityType.HOTSPOT,
            IslandActivity.Hotspot(
                isEnabled = true,
                title = "Hotspot Aktif",
                subtitle = "Berbagi koneksi aktif"
            )
        )
        app.islandEngine.updateActivity(
            IslandActivityType.BLUETOOTH,
            IslandActivity.Bluetooth(
                isEnabled = true,
                isConnected = true,
                deviceName = bluetoothActivity.value.deviceName ?: "TWS Audio",
                isAudioDevice = true,
                batteryPercent = bluetoothActivity.value.batteryPercent ?: 88
            )
        )
        app.islandEngine.updateActivity(
            IslandActivityType.FLASHLIGHT,
            IslandActivity.Flashlight(
                isOn = true,
                strengthLevel = flashlightActivity.value.strengthLevel.coerceAtLeast(1),
                maxStrengthLevel = flashlightActivity.value.maxStrengthLevel.coerceAtLeast(1)
            )
        )
    }

    fun clearDemoThreePills() {
        if (!isHotspotEnabled.value) {
            app.islandEngine.clearActivity(IslandActivityType.HOTSPOT)
        }
        if (!bluetoothActivity.value.isEnabled) {
            app.islandEngine.clearActivity(IslandActivityType.BLUETOOTH)
        } else {
            app.bluetoothController.refreshSnapshot()
        }
        if (!flashlightActivity.value.isOn) {
            app.islandEngine.clearActivity(IslandActivityType.FLASHLIGHT)
        }
    }

    fun previewDemoUnlock() {
        app.islandEngine.setLockState(locked = true, unlocking = false)
        viewModelScope.launch {
            delay(900L)
            app.islandEngine.setLockState(locked = false, unlocking = true)
            delay(1450L)
            app.islandEngine.setLockState(locked = false, unlocking = false)
        }
    }

    fun previewDemoRingerShake() {
        app.islandEngine.updateActivity(
            IslandActivityType.SYSTEM_EVENT,
            IslandActivity.SystemEvent(SystemEventKind.RINGER_VIBRATE, "Mode Getar", "Pratinjau animasi getar", shouldShake = true),
            autoDismissAfterMs = 4_000L
        )
    }

    fun openOverlaySettings() = startSafe(app.permissionManager.buildOverlaySettingsIntent())
    fun openDndAccessSettings() = startSafe(app.permissionManager.buildDndAccessSettingsIntent())
    fun openWriteSettings() = startSafe(app.permissionManager.buildWriteSettingsIntent())
    fun openBatteryOptimizationSettings() = startSafe(app.permissionManager.buildBatteryOptimizationIntent())
    fun openAppDetailsSettings() = startSafe(app.permissionManager.buildAppDetailsIntent())
    fun openBluetoothSettings() = startSafe(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    fun openNativeClockApp() = app.clockTimerAdapter.openNativeClock()

    private fun startSafe(intent: Intent) {
        runCatching { app.startActivity(intent) }
    }
}