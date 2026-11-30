package com.dynamicbeta.app.features.flashlight

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandActivityType
import com.dynamicbeta.app.island.IslandEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FlashlightController(
    private val context: Context,
    private val settingsFlow: StateFlow<IslandSettings>,
    private val islandEngine: IslandEngine
) {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val handler = Handler(Looper.getMainLooper())
    private var backCameraId: String? = null
    private var maxStrength: Int = 1
    private var isRegistered = false

    private val _flashlightActivity = MutableStateFlow(
        IslandActivity.Flashlight(isOn = false, strengthLevel = 1, maxStrengthLevel = 1)
    )
    val flashlightActivity: StateFlow<IslandActivity.Flashlight> = _flashlightActivity.asStateFlow()

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (backCameraId != null && cameraId != backCameraId) return
            val level = if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && maxStrength > 1) {
                runCatching { cameraManager.getTorchStrengthLevel(cameraId) }.getOrDefault(1)
            } else {
                1
            }
            val updated = IslandActivity.Flashlight(
                isOn = enabled,
                strengthLevel = level.coerceIn(1, maxStrength),
                maxStrengthLevel = maxStrength
            )
            _flashlightActivity.value = updated
            if (enabled && settingsFlow.value.flashlightEnabled) {
                islandEngine.updateActivity(IslandActivityType.FLASHLIGHT, updated)
            } else {
                islandEngine.clearActivity(IslandActivityType.FLASHLIGHT)
            }
        }

        override fun onTorchStrengthLevelChanged(cameraId: String, newStrengthLevel: Int) {
            if (backCameraId != null && cameraId != backCameraId) return
            val updated = _flashlightActivity.value.copy(
                isOn = true,
                strengthLevel = newStrengthLevel.coerceIn(1, maxStrength),
                maxStrengthLevel = maxStrength
            )
            _flashlightActivity.value = updated
            if (settingsFlow.value.flashlightEnabled) {
                islandEngine.updateActivity(IslandActivityType.FLASHLIGHT, updated)
            }
        }
    }

    fun start() {
        resolveBackFlashCamera()
        if (isRegistered) return
        runCatching {
            cameraManager.registerTorchCallback(torchCallback, handler)
            isRegistered = true
        }
    }

    fun stop() {
        if (!isRegistered) return
        runCatching { cameraManager.unregisterTorchCallback(torchCallback) }
        isRegistered = false
        islandEngine.clearActivity(IslandActivityType.FLASHLIGHT)
    }

    fun toggleFlashlight() {
        val id = backCameraId ?: resolveBackFlashCamera() ?: return
        val next = !_flashlightActivity.value.isOn
        runCatching { cameraManager.setTorchMode(id, next) }
    }

    fun setStrengthLevel(level: Int) {
        val id = backCameraId ?: resolveBackFlashCamera() ?: return
        val clamped = level.coerceIn(1, maxStrength)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && maxStrength > 1) {
            runCatching { cameraManager.turnOnTorchWithStrengthLevel(id, clamped) }
        } else {
            runCatching { cameraManager.setTorchMode(id, true) }
        }
        islandEngine.keepExpandedAlive()
    }

    private fun resolveBackFlashCamera(): String? {
        if (backCameraId != null) return backCameraId
        return runCatching {
            val chosen = cameraManager.cameraIdList.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            backCameraId = chosen
            if (chosen != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val chars = cameraManager.getCameraCharacteristics(chosen)
                maxStrength = (chars.get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1).coerceAtLeast(1)
            }
            chosen
        }.getOrNull()
    }
}
