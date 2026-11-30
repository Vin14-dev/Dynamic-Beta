package com.dynamicbeta.app.features.alarm

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandActivityType
import com.dynamicbeta.app.island.IslandEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

class ClockAlarmAdapter(
    private val context: Context,
    private val islandEngine: IslandEngine
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private var isRegistered = false

    private val _alarmActivity = MutableStateFlow<IslandActivity.Alarm?>(null)
    val alarmActivity: StateFlow<IslandActivity.Alarm?> = _alarmActivity.asStateFlow()

    private val _nextSystemAlarmText = MutableStateFlow<String?>(null)
    val nextSystemAlarmText: StateFlow<String?> = _nextSystemAlarmText.asStateFlow()

    private val alarmChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action == AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED) {
                refreshNextSystemAlarm()
            }
        }
    }

    fun start() {
        refreshNextSystemAlarm()
        if (isRegistered) return
        val filter = IntentFilter(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(alarmChangeReceiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                context.registerReceiver(alarmChangeReceiver, filter)
            }
            isRegistered = true
        }
    }

    fun stop() {
        if (!isRegistered) return
        runCatching { context.unregisterReceiver(alarmChangeReceiver) }
        isRegistered = false
    }

    fun refreshNextSystemAlarm() {
        val next = runCatching { alarmManager.nextAlarmClock }.getOrNull()
        if (next == null) {
            _nextSystemAlarmText.value = null
            _alarmActivity.value = null
            islandEngine.clearActivity(IslandActivityType.ALARM)
            return
        }
        val triggerMs = next.triggerTime
        val diffMs = max(0L, triggerMs - System.currentTimeMillis())
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(triggerMs))
        val hours = diffMs / 3_600_000L
        val mins = (diffMs % 3_600_000L) / 60_000L
        val countdown = when {
            hours > 0L -> "${hours}j ${mins}m"
            mins > 0L -> "${mins}m"
            else -> "<1m"
        }
        _nextSystemAlarmText.value = "$timeFmt ($countdown)"

        if (diffMs in 1L..(12L * 3_600_000L)) {
            val sleepAlarm = IslandActivity.Alarm(
                key = SYSTEM_NEXT_ALARM_KEY,
                sourcePackage = "android",
                appName = "Alarm Jam",
                label = "Alarm — $countdown",
                timeText = timeFmt,
                countdownText = countdown,
                isRinging = false,
                dismissIntent = null,
                snoozeIntent = null,
                contentIntent = next.showIntent
            )
            _alarmActivity.value = sleepAlarm
            islandEngine.updateActivity(IslandActivityType.ALARM, sleepAlarm)
        } else {
            _alarmActivity.value = null
            islandEngine.clearActivity(IslandActivityType.ALARM)
        }
    }

    fun clear() {
        _alarmActivity.value = null
        islandEngine.clearActivity(IslandActivityType.ALARM)
    }

    companion object {
        private const val SYSTEM_NEXT_ALARM_KEY = "system_next_alarm_clock"
    }
}