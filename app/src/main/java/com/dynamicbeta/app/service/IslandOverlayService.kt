package com.dynamicbeta.app.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.os.Build
import android.os.IBinder
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.dynamicbeta.app.DynamicBetaApplication
import com.dynamicbeta.app.MainActivity
import com.dynamicbeta.app.core.overlay.OverlayController
import com.dynamicbeta.app.core.system.SystemNotificationHelper
import com.dynamicbeta.app.core.utils.PendingIntentHelper
import com.dynamicbeta.app.domain.entity.HorizontalSwipeMode
import com.dynamicbeta.app.domain.entity.IslandOrientation
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.domain.entity.LandscapeBehavior
import com.dynamicbeta.app.domain.entity.TapIdleAction
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandCallbacks
import com.dynamicbeta.app.island.LandscapeLayout
import com.dynamicbeta.app.island.PortraitLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Calendar

class IslandOverlayService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var overlayController: OverlayController
    private var isStarted = false

    override fun onCreate() {
        super.onCreate()
        overlayController = OverlayController(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val app = application as DynamicBetaApplication
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        if (!app.permissionManager.hasOverlayPermission()) {
            stopSelf()
            return START_NOT_STICKY
        }

        startAsForeground()

        val initialOrientation = resolveOrientation(resources.configuration)
        app.islandEngine.setOrientation(initialOrientation)

        if (!isStarted) {
            isStarted = true
            _isRunning.value = true
            app.startSystemMonitors()
            attachOverlay(app, initialOrientation)
            observeOverlayUpdates(app)
        } else {
            app.musicController.start()
            app.clockAlarmAdapter.start()
            app.bluetoothController.refreshSnapshot()
            app.networkController.refreshVerifiedStates()
            app.systemEventsController.syncDndState()
        }

        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val app = application as? DynamicBetaApplication ?: return
        val next = resolveOrientation(newConfig)
        app.islandEngine.setOrientation(next)
        val state = app.islandEngine.state.value
        val settings = app.settingsState.value
        overlayController.updateLayout(
            settings = settings,
            orientation = next,
            focusable = false,
            verticalDeltaDp = resolveBubbleVerticalDelta(state.primaryActivity, settings)
        )
    }

    override fun onDestroy() {
        val app = application as? DynamicBetaApplication
        app?.stopSystemMonitors()
        overlayController.detach()
        serviceScope.cancel()
        isStarted = false
        _isRunning.value = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startAsForeground() {
        val notification = SystemNotificationHelper.buildServiceNotification(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                SystemNotificationHelper.SERVICE_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(SystemNotificationHelper.SERVICE_NOTIFICATION_ID, notification)
        }
    }

    private fun attachOverlay(app: DynamicBetaApplication, initialOrientation: IslandOrientation) {
        val cutoutWidthDp = overlayController.detectCenterCutoutWidthDp()
        val callbacks = IslandCallbacks(
            onToggleExpand = {
                app.controlsHelper.performHapticClick(app.settingsState.value.hapticsEnabled)
                val st = app.islandEngine.state.value
                if (st.primaryActivity is IslandActivity.Idle &&
                    app.settingsState.value.tapIdleAction == TapIdleAction.OPEN_SETTINGS
                ) {
                    val launch = Intent(this, MainActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    runCatching { startActivity(launch) }
                } else {
                    app.islandEngine.toggleDisplayMode()
                }
            },
            onCollapse = {
                app.controlsHelper.performHapticClick(app.settingsState.value.hapticsEnabled)
                app.islandEngine.collapse()
            },
            onTapSecondaryBubble = {
                app.controlsHelper.performHapticClick(app.settingsState.value.hapticsEnabled)
                app.islandEngine.openRightPill()
            },
            onTapLeftPill = {
                app.controlsHelper.performHapticClick(app.settingsState.value.hapticsEnabled)
                app.islandEngine.openLeftPill()
            },
            onHorizontalSwipe = { delta ->
                val settings = app.settingsState.value
                val primary = app.islandEngine.state.value.primaryActivity
                if (primary is IslandActivity.Music &&
                    settings.horizontalSwipeMode == HorizontalSwipeMode.CHANGE_TRACK
                ) {
                    if (delta < 0) app.musicController.skipNext() else app.musicController.skipPrevious()
                } else {
                    app.islandEngine.cycleCard(if (delta < 0) 1 else -1)
                }
            },
            onMusicPlayPause = {
                app.controlsHelper.performHapticClick(app.settingsState.value.hapticsEnabled)
                app.musicController.togglePlayPause()
            },
            onMusicNext = {
                app.controlsHelper.performHapticClick(app.settingsState.value.hapticsEnabled)
                app.musicController.skipNext()
            },
            onMusicPrevious = {
                app.controlsHelper.performHapticClick(app.settingsState.value.hapticsEnabled)
                app.musicController.skipPrevious()
            },
            onMusicSeekFraction = { app.musicController.seekFraction(it) },
            onTimerPauseResume = {
                app.controlsHelper.performHapticClick(app.settingsState.value.hapticsEnabled)
                app.clockTimerAdapter.toggleTimerPauseResume()
            },
            onTimerDismiss = {
                app.controlsHelper.performHapticClick(app.settingsState.value.hapticsEnabled)
                app.clockTimerAdapter.clearTimer()
                app.islandEngine.collapse()
            },
            onStopwatchPauseResume = {
                app.controlsHelper.performHapticClick(app.settingsState.value.hapticsEnabled)
                app.clockTimerAdapter.toggleStopwatchPauseResume()
            },
            onStopwatchDismiss = {
                app.controlsHelper.performHapticClick(app.settingsState.value.hapticsEnabled)
                app.clockTimerAdapter.clearStopwatch()
                app.islandEngine.collapse()
            },
            onOpenClockApp = {
                app.clockTimerAdapter.openNativeClock()
                app.islandEngine.collapse()
            },
            onFlashlightToggle = { app.flashlightController.toggleFlashlight() },
            onFlashlightStrength = { app.flashlightController.setStrengthLevel(it) },
            onBriefVolumeChange = { app.controlsHelper.setMediaVolumeFraction(it) },
            onBriefBrightnessChange = { app.controlsHelper.setScreenBrightnessFraction(it) },
            onBriefToggleRinger = { app.controlsHelper.cycleRingerMode() },
            onBriefToggleDnd = { app.controlsHelper.toggleDnd() },
            onLaunchShortcutApp = { pkg ->
                app.controlsHelper.launchApp(pkg)
                app.islandEngine.collapse()
            },
            onTriggerPendingIntent = { pi ->
                PendingIntentHelper.sendSafely(this, pi)
                app.islandEngine.collapse()
            }
        )

        overlayController.attach(app.settingsState.value, initialOrientation) {
            val state by app.islandEngine.state.collectAsState()
            val settings by app.settingsState.collectAsState()
            val steps by app.systemEventsController.stepsToday.collectAsState()
            val battery by app.batteryController.batteryActivity.collectAsState()
            val nextAlarm by app.clockAlarmAdapter.nextSystemAlarmText.collectAsState()
            val flash by app.flashlightController.flashlightActivity.collectAsState()

            val useLandscape = state.orientation == IslandOrientation.LANDSCAPE &&
                settings.landscapeBehavior == LandscapeBehavior.SIDE

            if (useLandscape) {
                LandscapeLayout(
                    state = state,
                    settings = settings,
                    cutoutWidthDp = cutoutWidthDp,
                    stepsToday = steps,
                    batteryPercent = battery.percentage,
                    nextAlarmText = nextAlarm,
                    isFlashlightOn = flash.isOn,
                    controlsHelper = app.controlsHelper,
                    callbacks = callbacks
                )
            } else {
                PortraitLayout(
                    state = state,
                    settings = settings,
                    cutoutWidthDp = cutoutWidthDp,
                    stepsToday = steps,
                    batteryPercent = battery.percentage,
                    nextAlarmText = nextAlarm,
                    isFlashlightOn = flash.isOn,
                    controlsHelper = app.controlsHelper,
                    callbacks = callbacks
                )
            }
        }
    }

    private fun observeOverlayUpdates(app: DynamicBetaApplication) {
        serviceScope.launch {
            combine(
                app.settingsState,
                app.islandEngine.state
            ) { settings, state ->
                settings to state
            }.collect { (settings, state) ->
                if (!settings.isIslandEnabled || !app.permissionManager.hasOverlayPermission()) {
                    stopSelf()
                    return@collect
                }
                overlayController.updateLayout(
                    settings = settings,
                    orientation = state.orientation,
                    focusable = false,
                    verticalDeltaDp = resolveBubbleVerticalDelta(state.primaryActivity, settings)
                )
                val withinSchedule = isWithinSchedule(settings)
                val hiddenByLandscape = state.orientation == IslandOrientation.LANDSCAPE &&
                    settings.landscapeBehavior == LandscapeBehavior.HIDE
                val idleVisible = settings.alwaysOnIdleMode && !state.isHiddenByAutoHide
                val hasActivity = state.primaryActivity !is IslandActivity.Idle || state.isBriefIdleExpanded

                val visible = withinSchedule &&
                    !hiddenByLandscape &&
                    (settings.calibrationMode || idleVisible || hasActivity)
                overlayController.setVisible(visible)
            }
        }
    }

    private fun resolveBubbleVerticalDelta(activity: IslandActivity, settings: IslandSettings): Float {
        return when (activity) {
            is IslandActivity.Idle, is IslandActivity.Lockscreen -> 0f
            is IslandActivity.Music -> settings.musicBubble.verticalOffsetDeltaDp
            is IslandActivity.Timer -> settings.timerBubble.verticalOffsetDeltaDp
            is IslandActivity.Alarm -> settings.alarmBubble.verticalOffsetDeltaDp
            else -> settings.compactBubble.verticalOffsetDeltaDp
        }
    }

    private fun isWithinSchedule(settings: IslandSettings): Boolean {
        if (!settings.scheduleEnabled) return true
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val start = settings.scheduleStartHour.coerceIn(0, 23)
        val end = settings.scheduleEndHour.coerceIn(0, 23)
        return if (start <= end) hour in start..end else (hour >= start || hour <= end)
    }

    private fun resolveOrientation(config: Configuration): IslandOrientation {
        return if (config.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            IslandOrientation.LANDSCAPE
        } else {
            IslandOrientation.PORTRAIT
        }
    }

    companion object {
        private const val ACTION_START = "com.dynamicbeta.app.ACTION_START_ISLAND"
        private const val ACTION_STOP = "com.dynamicbeta.app.ACTION_STOP_ISLAND"

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun start(context: Context) {
            val intent = Intent(context, IslandOverlayService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, IslandOverlayService::class.java).apply {
                action = ACTION_STOP
            }
            context.stopService(intent)
        }
    }
}