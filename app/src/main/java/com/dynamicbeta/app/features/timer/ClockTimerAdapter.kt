package com.dynamicbeta.app.features.timer

import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandActivityType
import com.dynamicbeta.app.island.IslandEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.max

class ClockTimerAdapter(
    private val context: Context,
    private val scope: CoroutineScope,
    private val islandEngine: IslandEngine
) {
    private var timerKey: String? = null
    private var timerTargetEndMs: Long = 0L
    private var timerPausedRemainingMs: Long = 0L
    private var timerTotalMs: Long = 0L
    private var isTimerPaused: Boolean = false
    private var timerSyncJob: Job? = null

    private var stopwatchKey: String? = null
    private var stopwatchStartMs: Long = 0L
    private var stopwatchPausedElapsedMs: Long = 0L
    private var isStopwatchPaused: Boolean = false
    private var stopwatchSyncJob: Job? = null

    private val _timerActivity = MutableStateFlow<IslandActivity.Timer?>(null)
    val timerActivity: StateFlow<IslandActivity.Timer?> = _timerActivity.asStateFlow()

    private val _stopwatchActivity = MutableStateFlow<IslandActivity.Timer?>(null)
    val stopwatchActivity: StateFlow<IslandActivity.Timer?> = _stopwatchActivity.asStateFlow()

    fun startNativeClockTimer(durationSeconds: Int, label: String = "Timer", launchClockApp: Boolean = true) {
        val safeSec = durationSeconds.coerceIn(5, 86_400)
        if (launchClockApp) {
            val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                putExtra(AlarmClock.EXTRA_LENGTH, safeSec)
                putExtra(AlarmClock.EXTRA_MESSAGE, label)
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
        val totalMs = safeSec * 1000L
        val key = "clock_timer_${System.currentTimeMillis()}"
        timerKey = key
        timerTotalMs = totalMs
        timerTargetEndMs = System.currentTimeMillis() + totalMs
        timerPausedRemainingMs = totalMs
        isTimerPaused = false

        val activity = IslandActivity.Timer(
            key = key,
            sourcePackage = "android.clock",
            appName = "Jam",
            label = label,
            isStopwatch = false,
            remainingMs = totalMs,
            totalEstimatedMs = totalMs,
            displayText = null,
            isFinished = false,
            isPaused = false
        )
        _timerActivity.value = activity
        islandEngine.updateActivity(IslandActivityType.TIMER, activity, autoDismissAfterMs = null)
        startCountdownSync(key)
    }

    fun startStopwatch(label: String = "Stopwatch") {
        val key = "clock_stopwatch_${System.currentTimeMillis()}"
        stopwatchKey = key
        stopwatchStartMs = System.currentTimeMillis()
        stopwatchPausedElapsedMs = 0L
        isStopwatchPaused = false

        val activity = IslandActivity.Timer(
            key = key,
            sourcePackage = "android.clock",
            appName = "Jam",
            label = label,
            isStopwatch = true,
            remainingMs = 0L,
            totalEstimatedMs = null,
            displayText = null,
            isFinished = false,
            isPaused = false
        )
        _stopwatchActivity.value = activity
        islandEngine.updateActivity(IslandActivityType.STOPWATCH, activity, autoDismissAfterMs = null)
        startStopwatchSync(key)
    }

    fun togglePauseResume(isStopwatch: Boolean = false) {
        if (isStopwatch) {
            toggleStopwatchPauseResume()
        } else {
            toggleTimerPauseResume()
        }
    }

    fun toggleTimerPauseResume() {
        val current = _timerActivity.value ?: return
        val key = timerKey ?: return
        if (current.isFinished) {
            clearTimer()
            return
        }
        if (!isTimerPaused) {
            isTimerPaused = true
            timerSyncJob?.cancel()
            timerSyncJob = null
            timerPausedRemainingMs = max(0L, timerTargetEndMs - System.currentTimeMillis())
            val updated = current.copy(remainingMs = timerPausedRemainingMs, isPaused = true)
            _timerActivity.value = updated
            islandEngine.updateActivity(IslandActivityType.TIMER, updated, autoDismissAfterMs = null)
        } else {
            isTimerPaused = false
            timerTargetEndMs = System.currentTimeMillis() + timerPausedRemainingMs
            val updated = current.copy(isPaused = false)
            _timerActivity.value = updated
            islandEngine.updateActivity(IslandActivityType.TIMER, updated, autoDismissAfterMs = null)
            startCountdownSync(key)
        }
        islandEngine.keepExpandedAlive()
    }

    fun toggleStopwatchPauseResume() {
        val current = _stopwatchActivity.value ?: return
        val key = stopwatchKey ?: return
        if (!isStopwatchPaused) {
            isStopwatchPaused = true
            stopwatchSyncJob?.cancel()
            stopwatchSyncJob = null
            stopwatchPausedElapsedMs = max(0L, System.currentTimeMillis() - stopwatchStartMs)
            val updated = current.copy(remainingMs = stopwatchPausedElapsedMs, isPaused = true)
            _stopwatchActivity.value = updated
            islandEngine.updateActivity(IslandActivityType.STOPWATCH, updated, autoDismissAfterMs = null)
        } else {
            isStopwatchPaused = false
            stopwatchStartMs = System.currentTimeMillis() - stopwatchPausedElapsedMs
            val updated = current.copy(isPaused = false)
            _stopwatchActivity.value = updated
            islandEngine.updateActivity(IslandActivityType.STOPWATCH, updated, autoDismissAfterMs = null)
            startStopwatchSync(key)
        }
        islandEngine.keepExpandedAlive()
    }

    fun openNativeClock() {
        val timerIntent = Intent(AlarmClock.ACTION_SHOW_TIMERS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (!runCatching { context.startActivity(timerIntent); true }.getOrDefault(false)) {
            val alarmIntent = Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(alarmIntent) }
        }
    }

    fun clearTimer() {
        timerSyncJob?.cancel()
        timerSyncJob = null
        timerKey = null
        timerTotalMs = 0L
        isTimerPaused = false
        timerPausedRemainingMs = 0L
        _timerActivity.value = null
        islandEngine.clearActivity(IslandActivityType.TIMER)
    }

    fun clearStopwatch() {
        stopwatchSyncJob?.cancel()
        stopwatchSyncJob = null
        stopwatchKey = null
        isStopwatchPaused = false
        stopwatchPausedElapsedMs = 0L
        _stopwatchActivity.value = null
        islandEngine.clearActivity(IslandActivityType.STOPWATCH)
    }

    fun clear() {
        clearTimer()
        clearStopwatch()
    }

    private fun startCountdownSync(key: String) {
        timerSyncJob?.cancel()
        timerSyncJob = scope.launch {
            while (isActive && timerKey == key && !isTimerPaused) {
                val current = _timerActivity.value ?: break
                val rem = timerTargetEndMs - System.currentTimeMillis()
                if (rem <= 0L) {
                    val done = current.copy(remainingMs = 0L, isFinished = true, isPaused = false, label = "Waktu Habis")
                    _timerActivity.value = done
                    islandEngine.updateActivity(IslandActivityType.TIMER, done, autoDismissAfterMs = 6_000L)
                    delay(6_000L)
                    if (timerKey == key) {
                        clearTimer()
                    }
                    break
                }
                val updated = current.copy(remainingMs = rem, isFinished = false, isPaused = false)
                _timerActivity.value = updated
                islandEngine.updateActivity(IslandActivityType.TIMER, updated, autoDismissAfterMs = null)
                delay(500L)
            }
        }
    }

    private fun startStopwatchSync(key: String) {
        stopwatchSyncJob?.cancel()
        stopwatchSyncJob = scope.launch {
            while (isActive && stopwatchKey == key && !isStopwatchPaused) {
                val current = _stopwatchActivity.value ?: break
                val elapsed = max(0L, System.currentTimeMillis() - stopwatchStartMs)
                val updated = current.copy(remainingMs = elapsed, isPaused = false)
                _stopwatchActivity.value = updated
                islandEngine.updateActivity(IslandActivityType.STOPWATCH, updated, autoDismissAfterMs = null)
                delay(500L)
            }
        }
    }
}