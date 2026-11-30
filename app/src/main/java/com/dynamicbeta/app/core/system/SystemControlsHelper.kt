package com.dynamicbeta.app.core.system

import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.media.AudioManager
import android.os.Build
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import kotlin.math.roundToInt

class SystemControlsHelper(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager

    fun isPowerSaveMode(): Boolean = powerManager.isPowerSaveMode

    fun getMediaVolumeFraction(): Float {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }

    fun setMediaVolumeFraction(fraction: Float) {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * max).roundToInt()
        runCatching { audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0) }
    }

    fun getScreenBrightnessFraction(): Float {
        val value = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 128)
        }.getOrDefault(128)
        return (value / 255f).coerceIn(0f, 1f)
    }

    fun setScreenBrightnessFraction(fraction: Float): Boolean {
        if (!Settings.System.canWrite(context)) return false
        val value = (fraction.coerceIn(0.05f, 1f) * 255f).roundToInt()
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
            true
        }.getOrDefault(false)
    }

    fun getRingerMode(): Int = audioManager.ringerMode

    fun cycleRingerMode(): Boolean {
        val next = when (audioManager.ringerMode) {
            AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
            AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_SILENT
            else -> AudioManager.RINGER_MODE_NORMAL
        }
        if (next == AudioManager.RINGER_MODE_SILENT && !notificationManager.isNotificationPolicyAccessGranted) {
            return false
        }
        return runCatching {
            audioManager.ringerMode = next
            true
        }.getOrDefault(false)
    }

    fun isDndEnabled(): Boolean {
        return notificationManager.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
    }

    fun toggleDnd(): Boolean {
        if (!notificationManager.isNotificationPolicyAccessGranted) return false
        val next = if (isDndEnabled()) {
            NotificationManager.INTERRUPTION_FILTER_ALL
        } else {
            NotificationManager.INTERRUPTION_FILTER_PRIORITY
        }
        return runCatching {
            notificationManager.setInterruptionFilter(next)
            true
        }.getOrDefault(false)
    }

    fun launchApp(packageName: String) {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ?: return
        runCatching { context.startActivity(intent) }
    }

    fun setLauncherIconVisible(visible: Boolean): Boolean {
        return runCatching {
            val alias = ComponentName(context, "${context.packageName}.Launcher")
            val state = if (visible) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            context.packageManager.setComponentEnabledSetting(
                alias,
                state,
                PackageManager.DONT_KILL_APP
            )
            true
        }.getOrDefault(false)
    }

    @Suppress("DEPRECATION")
    fun performHapticClick(enabled: Boolean) {
        if (!enabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            vibrator.vibrate(VibrationEffect.createOneShot(14L, 70))
        }
    }

    fun extractDominantColor(bitmap: Bitmap?): Int {
        if (bitmap == null || bitmap.isRecycled) return 0xFF0A84FF.toInt()
        return runCatching {
            val small = Bitmap.createScaledBitmap(bitmap, 16, 16, true)
            var rSum = 0L
            var gSum = 0L
            var bSum = 0L
            var count = 0L
            val hsv = FloatArray(3)
            for (y in 0 until small.height) {
                for (x in 0 until small.width) {
                    val px = small.getPixel(x, y)
                    val a = Color.alpha(px)
                    if (a < 128) continue
                    val r = Color.red(px)
                    val g = Color.green(px)
                    val b = Color.blue(px)
                    Color.RGBToHSV(r, g, b, hsv)
                    if (hsv[2] < 0.18f) continue
                    val weight = if (hsv[1] > 0.3f) 3L else 1L
                    rSum += r * weight
                    gSum += g * weight
                    bSum += b * weight
                    count += weight
                }
            }
            if (small != bitmap) small.recycle()
            if (count == 0L) return 0xFF0A84FF.toInt()
            val r = (rSum / count).toInt().coerceIn(40, 255)
            val g = (gSum / count).toInt().coerceIn(40, 255)
            val b = (bSum / count).toInt().coerceIn(40, 255)
            Color.rgb(r, g, b)
        }.getOrDefault(0xFF0A84FF.toInt())
    }
}
