package com.dynamicbeta.app.features.systemevents

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.usb.UsbManager
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import com.dynamicbeta.app.core.permissions.PermissionManager
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandActivityType
import com.dynamicbeta.app.island.IslandEngine
import com.dynamicbeta.app.island.SystemEventKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

class SystemEventsController(
    private val context: Context,
    private val permissionManager: PermissionManager,
    private val settingsFlow: StateFlow<IslandSettings>,
    private val islandEngine: IslandEngine
) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val handler = Handler(Looper.getMainLooper())

    private var isStarted = false
    private var lastRingerMode: Int = audioManager.ringerMode
    private var initialStepBaseline: Float? = null

    private val _hasStepSensor = MutableStateFlow(
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null
    )
    val hasStepSensor: StateFlow<Boolean> = _hasStepSensor.asStateFlow()

    private val _stepsToday = MutableStateFlow(0)
    val stepsToday: StateFlow<Int> = _stepsToday.asStateFlow()

    private val stepListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            val total = event?.values?.firstOrNull() ?: return
            val base = initialStepBaseline ?: total.also { initialStepBaseline = it }
            _stepsToday.value = (total - base).toInt().coerceAtLeast(0)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private val brightnessObserver = object : ContentObserver(handler) {
        override fun onChange(selfChange: Boolean) {
            if (!settingsFlow.value.adaptiveBrightnessEnabled) return
            val mode = runCatching {
                Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, 0)
            }.getOrDefault(0)
            val rawBrightness = runCatching {
                Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
            }.getOrDefault(128)
            val pct = ((rawBrightness / 255f) * 100f).roundToInt().coerceIn(1, 100)
            val adaptive = mode == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
            val durationMs = settingsFlow.value.transientBannerSeconds * 1000L
            islandEngine.updateActivity(
                type = IslandActivityType.BRIGHTNESS,
                activity = IslandActivity.SystemEvent(
                    kind = if (adaptive) SystemEventKind.ADAPTIVE_BRIGHTNESS_ON else SystemEventKind.ADAPTIVE_BRIGHTNESS_OFF,
                    title = "Kecerahan $pct%",
                    subtitle = if (adaptive) "Mode Adaptif" else "Mode Manual"
                ),
                autoDismissAfterMs = durationMs
            )
        }
    }

    private val debugObserver = object : ContentObserver(handler) {
        override fun onChange(selfChange: Boolean) {
            if (!settingsFlow.value.usbDebugEventsEnabled) return
            val adbOn = runCatching {
                Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
            }.getOrDefault(false)
            if (adbOn) {
                publishTransient(
                    kind = SystemEventKind.DEBUG_USB_ON,
                    title = "Debug USB Aktif",
                    subtitle = "Opsi pengembang aktif"
                )
            }
        }
    }

    private val systemReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent == null) return
            val settings = settingsFlow.value
            when (intent.action) {
                Intent.ACTION_AIRPLANE_MODE_CHANGED -> {
                    if (!settings.airplaneModeEnabled) return
                    val on = intent.getBooleanExtra("state", false)
                    publishTransient(
                        kind = if (on) SystemEventKind.AIRPLANE_ON else SystemEventKind.AIRPLANE_OFF,
                        title = if (on) "Mode Pesawat Aktif" else "Mode Pesawat Mati",
                        subtitle = null
                    )
                }
                AudioManager.RINGER_MODE_CHANGED_ACTION -> {
                    if (!settings.ringerModeEnabled) return
                    val mode = audioManager.ringerMode
                    if (mode == lastRingerMode) return
                    lastRingerMode = mode
                    val (kind, title) = when (mode) {
                        AudioManager.RINGER_MODE_SILENT -> SystemEventKind.RINGER_SILENT to "Mode Senyap"
                        AudioManager.RINGER_MODE_VIBRATE -> SystemEventKind.RINGER_VIBRATE to "Mode Getar"
                        else -> SystemEventKind.RINGER_NORMAL to "Mode Dering"
                    }
                    publishTransient(kind = kind, title = title, subtitle = "Mode suara diubah", shouldShake = true)
                }
                NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED -> {
                    syncDndState()
                }
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    if (!settings.usbDebugEventsEnabled) return
                    publishTransient(
                        kind = SystemEventKind.USB_CONNECTED,
                        title = "Perangkat USB Tersambung",
                        subtitle = null
                    )
                }
                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    if (!settings.usbDebugEventsEnabled) return
                    publishTransient(
                        kind = SystemEventKind.USB_DISCONNECTED,
                        title = "Perangkat USB Terputus",
                        subtitle = null
                    )
                }
            }
        }
    }

    fun start() {
        if (isStarted) {
            syncDndState()
            return
        }
        isStarted = true
        lastRingerMode = audioManager.ringerMode
        syncDndState()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED)
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED)
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(systemReceiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                context.registerReceiver(systemReceiver, filter)
            }
        }

        runCatching {
            context.contentResolver.registerContentObserver(
                Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS_MODE),
                false,
                brightnessObserver
            )
            context.contentResolver.registerContentObserver(
                Settings.System.getUriFor(Settings.System.SCREEN_BRIGHTNESS),
                false,
                brightnessObserver
            )
            context.contentResolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ADB_ENABLED),
                false,
                debugObserver
            )
        }

        startStepSensorIfAllowed()
    }

    fun syncDndState() {
        val active = notificationManager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
        if (active && settingsFlow.value.dndEnabled) {
            islandEngine.updateActivity(
                type = IslandActivityType.DND,
                activity = IslandActivity.SystemEvent(
                    kind = SystemEventKind.DND_ON,
                    title = "Jangan Ganggu Aktif",
                    subtitle = "Notifikasi disenyapkan",
                    persistent = true
                ),
                autoDismissAfterMs = null
            )
        } else {
            islandEngine.clearActivity(IslandActivityType.DND)
        }
    }

    fun startStepSensorIfAllowed() {
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) ?: return
        if (!permissionManager.hasActivityRecognitionPermission()) return
        runCatching {
            sensorManager.registerListener(stepListener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    fun stop() {
        if (!isStarted) return
        isStarted = false
        runCatching { context.unregisterReceiver(systemReceiver) }
        runCatching { context.contentResolver.unregisterContentObserver(brightnessObserver) }
        runCatching { context.contentResolver.unregisterContentObserver(debugObserver) }
        runCatching { sensorManager.unregisterListener(stepListener) }
        islandEngine.clearActivity(IslandActivityType.DND)
        islandEngine.clearActivity(IslandActivityType.BRIGHTNESS)
        islandEngine.clearActivity(IslandActivityType.SYSTEM_EVENT)
    }

    private fun publishTransient(
        kind: SystemEventKind,
        title: String,
        subtitle: String?,
        shouldShake: Boolean = false
    ) {
        val durationMs = settingsFlow.value.transientBannerSeconds * 1000L
        islandEngine.updateActivity(
            type = IslandActivityType.SYSTEM_EVENT,
            activity = IslandActivity.SystemEvent(
                kind = kind,
                title = title,
                subtitle = subtitle,
                shouldShake = shouldShake
            ),
            autoDismissAfterMs = durationMs
        )
    }
}