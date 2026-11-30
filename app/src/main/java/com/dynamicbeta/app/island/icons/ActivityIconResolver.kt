package com.dynamicbeta.app.island.icons

import android.graphics.Bitmap
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.AirplanemodeInactive
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lens
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.SystemEventKind

sealed class ResolvedActivityIcon(val cacheKey: String, val contentDescription: String) {
    class BitmapIcon(
        val bitmap: Bitmap,
        cacheKey: String,
        contentDescription: String
    ) : ResolvedActivityIcon(cacheKey, contentDescription)

    class VectorIcon(
        val vector: ImageVector,
        val tint: Color,
        cacheKey: String,
        contentDescription: String
    ) : ResolvedActivityIcon(cacheKey, contentDescription)
}

object ActivityIconResolver {

    private val Blue = Color(0xFF168BFF)
    private val Green = Color(0xFF24C866)
    private val Amber = Color(0xFFFF9F0A)
    private val Red = Color(0xFFFF4545)
    private val Cyan = Color(0xFF32ADE6)
    private val Muted = Color(0xFFA1A1AA)

    fun resolve(activity: IslandActivity): ResolvedActivityIcon {
        return when (activity) {
            is IslandActivity.Music -> {
                val art = activity.albumArt
                if (art != null && !art.isRecycled) {
                    ResolvedActivityIcon.BitmapIcon(
                        bitmap = art,
                        cacheKey = "music_art_${activity.mediaKey}_${art.generationId}",
                        contentDescription = "Music ${activity.title}"
                    )
                } else {
                    ResolvedActivityIcon.VectorIcon(
                        vector = Icons.Rounded.MusicNote,
                        tint = Color(activity.dominantColorArgb),
                        cacheKey = "music_note_${activity.mediaKey}",
                        contentDescription = "Music"
                    )
                }
            }
            is IslandActivity.Timer -> {
                val label = if (activity.isStopwatch) "Stopwatch" else "Timer"
                ResolvedActivityIcon.VectorIcon(
                    vector = Icons.Rounded.Timer,
                    tint = if (activity.isFinished) Red else if (activity.isStopwatch) Cyan else Amber,
                    cacheKey = "timer_${activity.isStopwatch}_${activity.isFinished}",
                    contentDescription = label
                )
            }
            is IslandActivity.Alarm -> {
                ResolvedActivityIcon.VectorIcon(
                    vector = Icons.Rounded.Alarm,
                    tint = if (activity.isRinging) Red else Amber,
                    cacheKey = "alarm_${activity.isRinging}",
                    contentDescription = "Alarm"
                )
            }
            is IslandActivity.Battery -> {
                val vec = when {
                    activity.isCharging -> Icons.Rounded.BatteryChargingFull
                    activity.isFull -> Icons.Rounded.BatteryFull
                    activity.isLow -> Icons.Rounded.BatteryAlert
                    else -> Icons.Rounded.BatteryStd
                }
                val tint = when {
                    activity.isLow -> Red
                    activity.isCharging || activity.isFull -> Green
                    else -> Color.White
                }
                ResolvedActivityIcon.VectorIcon(vec, tint, "battery_${activity.isCharging}_${activity.isLow}_${activity.isFull}", "Battery")
            }
            is IslandActivity.Bluetooth -> {
                val vec = when {
                    !activity.isEnabled -> Icons.Rounded.BluetoothDisabled
                    activity.isConnected && activity.isAudioDevice -> Icons.Rounded.Headphones
                    activity.isConnected -> Icons.Rounded.BluetoothConnected
                    else -> Icons.Rounded.Bluetooth
                }
                val tint = when {
                    !activity.isEnabled -> Muted
                    activity.isConnected -> Blue
                    else -> Cyan
                }
                ResolvedActivityIcon.VectorIcon(
                    vector = vec,
                    tint = tint,
                    cacheKey = "bt_${activity.isEnabled}_${activity.isConnected}_${activity.isAudioDevice}",
                    contentDescription = "Bluetooth"
                )
            }
            is IslandActivity.Hotspot -> {
                ResolvedActivityIcon.VectorIcon(
                    vector = Icons.Rounded.WifiTethering,
                    tint = if (activity.isEnabled) Green else Muted,
                    cacheKey = "hotspot_${activity.isEnabled}",
                    contentDescription = "Hotspot"
                )
            }
            is IslandActivity.Flashlight -> {
                ResolvedActivityIcon.VectorIcon(
                    vector = if (activity.isOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    tint = if (activity.isOn) Amber else Muted,
                    cacheKey = "flash_${activity.isOn}",
                    contentDescription = "Flashlight"
                )
            }
            is IslandActivity.Lockscreen -> {
                ResolvedActivityIcon.VectorIcon(
                    vector = if (activity.isUnlocking) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    tint = if (activity.isUnlocking) Green else Color.White,
                    cacheKey = "lock_${activity.isUnlocking}",
                    contentDescription = "Lockscreen"
                )
            }
            is IslandActivity.SystemEvent -> resolveSystemEvent(activity.kind)
            is IslandActivity.Idle -> {
                ResolvedActivityIcon.VectorIcon(Icons.Rounded.Lens, Color.Transparent, "idle", "Idle")
            }
        }
    }

    fun resolveSystemEvent(kind: SystemEventKind): ResolvedActivityIcon.VectorIcon {
        return when (kind) {
            SystemEventKind.WIFI_ON -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.Wifi, Blue, "sys_wifi_on", "Wi-Fi")
            SystemEventKind.WIFI_OFF -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.WifiOff, Muted, "sys_wifi_off", "Wi-Fi")
            SystemEventKind.HOTSPOT_ON -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.WifiTethering, Green, "sys_hotspot_on", "Hotspot")
            SystemEventKind.HOTSPOT_OFF -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.WifiTethering, Muted, "sys_hotspot_off", "Hotspot")
            SystemEventKind.VPN_ON -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.Shield, Cyan, "sys_vpn_on", "VPN")
            SystemEventKind.VPN_OFF -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.Shield, Muted, "sys_vpn_off", "VPN")
            SystemEventKind.AIRPLANE_ON -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.AirplanemodeActive, Amber, "sys_air_on", "Airplane Mode")
            SystemEventKind.AIRPLANE_OFF -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.AirplanemodeInactive, Muted, "sys_air_off", "Airplane Mode")
            SystemEventKind.RINGER_NORMAL -> ResolvedActivityIcon.VectorIcon(Icons.AutoMirrored.Rounded.VolumeUp, Green, "sys_ring", "Ringer")
            SystemEventKind.RINGER_VIBRATE -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.Vibration, Amber, "sys_vibrate", "Vibrate")
            SystemEventKind.RINGER_SILENT -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.NotificationsOff, Red, "sys_silent", "Silent")
            SystemEventKind.DND_ON -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.DoNotDisturbOn, Blue, "sys_dnd_on", "Do Not Disturb")
            SystemEventKind.DND_OFF -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.DoNotDisturbOn, Muted, "sys_dnd_off", "Do Not Disturb")
            SystemEventKind.ADAPTIVE_BRIGHTNESS_ON -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.BrightnessAuto, Amber, "sys_bright_on", "Brightness")
            SystemEventKind.ADAPTIVE_BRIGHTNESS_OFF -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.BrightnessHigh, Muted, "sys_bright_off", "Brightness")
            SystemEventKind.NFC_ON -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.Nfc, Green, "sys_nfc_on", "NFC")
            SystemEventKind.NFC_OFF -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.Nfc, Muted, "sys_nfc_off", "NFC")
            SystemEventKind.USB_CONNECTED, SystemEventKind.USB_DISCONNECTED -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.Usb, Cyan, "sys_usb", "USB")
            SystemEventKind.DEBUG_USB_ON, SystemEventKind.DEBUG_WIRELESS_ON -> ResolvedActivityIcon.VectorIcon(Icons.Rounded.BugReport, Amber, "sys_adb", "USB Debugging")
        }
    }
}
