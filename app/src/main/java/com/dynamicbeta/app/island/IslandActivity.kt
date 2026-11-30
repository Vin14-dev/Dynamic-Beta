package com.dynamicbeta.app.island

import android.app.PendingIntent
import android.graphics.Bitmap
import com.dynamicbeta.app.domain.entity.ChargingSource

enum class IslandActivityType {
    ALARM,
    MUSIC,
    TIMER,
    STOPWATCH,
    HOTSPOT,
    BLUETOOTH,
    FLASHLIGHT,
    BATTERY,
    WIFI,
    VPN,
    DND,
    BRIGHTNESS,
    SYSTEM_EVENT,
    LOCKSCREEN
}

enum class SystemEventKind {
    WIFI_ON,
    WIFI_OFF,
    HOTSPOT_ON,
    HOTSPOT_OFF,
    VPN_ON,
    VPN_OFF,
    AIRPLANE_ON,
    AIRPLANE_OFF,
    RINGER_NORMAL,
    RINGER_VIBRATE,
    RINGER_SILENT,
    DND_ON,
    DND_OFF,
    ADAPTIVE_BRIGHTNESS_ON,
    ADAPTIVE_BRIGHTNESS_OFF,
    USB_CONNECTED,
    USB_DISCONNECTED,
    DEBUG_USB_ON,
    DEBUG_WIRELESS_ON,
    NFC_ON,
    NFC_OFF
}

sealed interface IslandActivity {
    val activityId: String
    val activityType: IslandActivityType?
    val optionalInfo: String?

    data object Idle : IslandActivity {
        override val activityId: String = "activity_idle"
        override val activityType: IslandActivityType? = null
        override val optionalInfo: String? = null
    }

    data class Alarm(
        val key: String,
        val sourcePackage: String,
        val appName: String,
        val label: String,
        val timeText: String?,
        val countdownText: String?,
        val isRinging: Boolean,
        val dismissIntent: PendingIntent?,
        val snoozeIntent: PendingIntent?,
        val contentIntent: PendingIntent?
    ) : IslandActivity {
        override val activityId: String = "activity_alarm"
        override val activityType: IslandActivityType = IslandActivityType.ALARM
        override val optionalInfo: String? = timeText ?: countdownText ?: label
    }

    data class Timer(
        val key: String,
        val sourcePackage: String,
        val appName: String,
        val label: String,
        val isStopwatch: Boolean,
        val remainingMs: Long?,
        val totalEstimatedMs: Long?,
        val displayText: String?,
        val isFinished: Boolean,
        val isPaused: Boolean = false,
        val pauseResumeIntent: PendingIntent? = null,
        val dismissIntent: PendingIntent? = null,
        val contentIntent: PendingIntent? = null
    ) : IslandActivity {
        override val activityId: String = if (isStopwatch) "activity_stopwatch" else "activity_timer"
        override val activityType: IslandActivityType =
            if (isStopwatch) IslandActivityType.STOPWATCH else IslandActivityType.TIMER
        override val optionalInfo: String? = displayText ?: label
    }

    data class Music(
        val albumArt: Bitmap?,
        val dominantColorArgb: Int,
        val title: String,
        val artist: String,
        val album: String?,
        val lyricsText: String?,
        val isPlaying: Boolean,
        val currentPositionMs: Long,
        val durationMs: Long,
        val packageName: String,
        val mediaKey: String
    ) : IslandActivity {
        override val activityId: String = "activity_music"
        override val activityType: IslandActivityType = IslandActivityType.MUSIC
        override val optionalInfo: String = "$title • $artist"
    }

    data class Hotspot(
        val isEnabled: Boolean,
        val title: String = "Hotspot Aktif",
        val subtitle: String = "Berbagi koneksi internet"
    ) : IslandActivity {
        override val activityId: String = "activity_hotspot"
        override val activityType: IslandActivityType = IslandActivityType.HOTSPOT
        override val optionalInfo: String = subtitle
    }

    data class Flashlight(
        val isOn: Boolean,
        val strengthLevel: Int,
        val maxStrengthLevel: Int
    ) : IslandActivity {
        override val activityId: String = "activity_flashlight"
        override val activityType: IslandActivityType = IslandActivityType.FLASHLIGHT
        override val optionalInfo: String =
            if (maxStrengthLevel > 1) "${(strengthLevel * 100) / maxStrengthLevel}%" else "Aktif"
    }

    data class Battery(
        val percentage: Int,
        val isCharging: Boolean,
        val chargingSource: ChargingSource,
        val isFull: Boolean,
        val isLow: Boolean,
        val currentMa: Int?,
        val wattageW: Float?
    ) : IslandActivity {
        override val activityId: String = "activity_battery"
        override val activityType: IslandActivityType = IslandActivityType.BATTERY
        override val optionalInfo: String = "$percentage%"
    }

    data class Bluetooth(
        val isEnabled: Boolean,
        val isConnected: Boolean,
        val deviceName: String?,
        val isAudioDevice: Boolean,
        val batteryPercent: Int?
    ) : IslandActivity {
        override val activityId: String = "activity_bluetooth"
        override val activityType: IslandActivityType = IslandActivityType.BLUETOOTH
        override val optionalInfo: String? = deviceName ?: if (isEnabled) "Aktif" else null
    }

    data class SystemEvent(
        val kind: SystemEventKind,
        val title: String,
        val subtitle: String?,
        val persistent: Boolean = false,
        val shouldShake: Boolean = false
    ) : IslandActivity {
        override val activityId: String = when (kind) {
            SystemEventKind.WIFI_ON, SystemEventKind.WIFI_OFF -> "activity_wifi"
            SystemEventKind.HOTSPOT_ON, SystemEventKind.HOTSPOT_OFF -> "activity_hotspot"
            SystemEventKind.VPN_ON, SystemEventKind.VPN_OFF -> "activity_vpn"
            SystemEventKind.DND_ON, SystemEventKind.DND_OFF -> "activity_dnd"
            SystemEventKind.ADAPTIVE_BRIGHTNESS_ON, SystemEventKind.ADAPTIVE_BRIGHTNESS_OFF -> "activity_brightness"
            else -> "activity_sys_${kind.name.lowercase()}"
        }
        override val activityType: IslandActivityType = when (kind) {
            SystemEventKind.WIFI_ON, SystemEventKind.WIFI_OFF -> IslandActivityType.WIFI
            SystemEventKind.HOTSPOT_ON, SystemEventKind.HOTSPOT_OFF -> IslandActivityType.HOTSPOT
            SystemEventKind.VPN_ON, SystemEventKind.VPN_OFF -> IslandActivityType.VPN
            SystemEventKind.DND_ON, SystemEventKind.DND_OFF -> IslandActivityType.DND
            SystemEventKind.ADAPTIVE_BRIGHTNESS_ON, SystemEventKind.ADAPTIVE_BRIGHTNESS_OFF -> IslandActivityType.BRIGHTNESS
            else -> IslandActivityType.SYSTEM_EVENT
        }
        override val optionalInfo: String? = subtitle ?: title
    }

    data class Lockscreen(
        val isLocked: Boolean,
        val isUnlocking: Boolean
    ) : IslandActivity {
        override val activityId: String = "activity_lockscreen"
        override val activityType: IslandActivityType = IslandActivityType.LOCKSCREEN
        override val optionalInfo: String = if (isUnlocking) "Membuka" else "Terkunci"
    }
}