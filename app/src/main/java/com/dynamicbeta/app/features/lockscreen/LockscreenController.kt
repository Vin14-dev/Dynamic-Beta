package com.dynamicbeta.app.features.lockscreen

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.island.IslandEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LockscreenController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val settingsFlow: StateFlow<IslandSettings>,
    private val islandEngine: IslandEngine
) {
    private val keyguardManager =
        context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager

    private var isRegistered = false
    private var unlockAnimationJob: Job? = null

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    unlockAnimationJob?.cancel()
                    if (settingsFlow.value.lockscreenDisplayEnabled) {
                        islandEngine.setLockState(locked = true, unlocking = false)
                    }
                }
                Intent.ACTION_SCREEN_ON -> {
                    val locked = keyguardManager.isKeyguardLocked
                    if (locked && settingsFlow.value.lockscreenDisplayEnabled) {
                        islandEngine.setLockState(locked = true, unlocking = false)
                    } else if (!locked) {
                        islandEngine.setLockState(locked = false, unlocking = false)
                    }
                }
                Intent.ACTION_USER_PRESENT -> {
                    if (settingsFlow.value.lockscreenDisplayEnabled) {
                        playUnlockTransition()
                    } else {
                        islandEngine.setLockState(locked = false, unlocking = false)
                    }
                }
            }
        }
    }

    fun start() {
        if (isRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        runCatching {
            ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
            isRegistered = true
        }
        val locked = keyguardManager.isKeyguardLocked
        if (locked && settingsFlow.value.lockscreenDisplayEnabled) {
            islandEngine.setLockState(locked = true, unlocking = false)
        } else {
            islandEngine.setLockState(locked = false, unlocking = false)
        }
    }

    fun stop() {
        unlockAnimationJob?.cancel()
        unlockAnimationJob = null
        if (!isRegistered) return
        runCatching { context.unregisterReceiver(receiver) }
        isRegistered = false
        islandEngine.setLockState(locked = false, unlocking = false)
    }

    private fun playUnlockTransition() {
        unlockAnimationJob?.cancel()
        islandEngine.setLockState(locked = false, unlocking = true)
        unlockAnimationJob = scope.launch {
            delay(1450L)
            islandEngine.setLockState(locked = false, unlocking = false)
        }
    }
}
