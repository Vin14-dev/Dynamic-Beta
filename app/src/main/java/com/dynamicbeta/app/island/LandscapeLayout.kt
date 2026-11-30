package com.dynamicbeta.app.island

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dynamicbeta.app.core.system.SystemControlsHelper
import com.dynamicbeta.app.domain.entity.IslandSettings

@Composable
fun LandscapeLayout(
    state: IslandState,
    settings: IslandSettings,
    cutoutWidthDp: Float = 36f,
    stepsToday: Int = 0,
    batteryPercent: Int = 100,
    nextAlarmText: String? = null,
    isFlashlightOn: Boolean = false,
    controlsHelper: SystemControlsHelper? = null,
    callbacks: IslandCallbacks,
    modifier: Modifier = Modifier
) {
    DynamicIslandRenderer(
        state = state,
        settings = settings,
        cutoutWidthDp = cutoutWidthDp,
        stepsToday = stepsToday,
        batteryPercent = batteryPercent,
        nextAlarmText = nextAlarmText,
        isFlashlightOn = isFlashlightOn,
        controlsHelper = controlsHelper,
        callbacks = callbacks,
        isLandscapeCompact = true,
        modifier = modifier
    )
}
