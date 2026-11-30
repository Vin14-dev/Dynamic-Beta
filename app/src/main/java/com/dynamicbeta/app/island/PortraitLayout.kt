package com.dynamicbeta.app.island

import android.app.PendingIntent
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.dynamicbeta.app.core.animation.AnimationConfig
import com.dynamicbeta.app.core.animation.UniversalAnimationController
import com.dynamicbeta.app.core.system.SystemControlsHelper
import com.dynamicbeta.app.core.utils.TimeFormatter
import com.dynamicbeta.app.domain.entity.BorderMode
import com.dynamicbeta.app.domain.entity.BriefClockStyle
import com.dynamicbeta.app.domain.entity.BubbleShapeConfig
import com.dynamicbeta.app.domain.entity.BubbleSide
import com.dynamicbeta.app.domain.entity.ChargingSource
import com.dynamicbeta.app.domain.entity.ExpandStyle
import com.dynamicbeta.app.domain.entity.IslandFontStyle
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.domain.entity.IslandTextTarget
import com.dynamicbeta.app.domain.entity.IslandTextVisibility
import com.dynamicbeta.app.island.icons.ActivityIconResolver
import com.dynamicbeta.app.island.icons.ResolvedActivityIcon
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

data class IslandCallbacks(
    val onToggleExpand: () -> Unit = {},
    val onCollapse: () -> Unit = {},
    val onTapSecondaryBubble: () -> Unit = {},
    val onTapLeftPill: () -> Unit = {},
    val onHorizontalSwipe: (Int) -> Unit = {},
    val onMusicPlayPause: () -> Unit = {},
    val onMusicNext: () -> Unit = {},
    val onMusicPrevious: () -> Unit = {},
    val onMusicSeekFraction: (Float) -> Unit = {},
    val onTimerPauseResume: () -> Unit = {},
    val onTimerDismiss: () -> Unit = {},
    val onStopwatchPauseResume: () -> Unit = {},
    val onStopwatchDismiss: () -> Unit = {},
    val onOpenClockApp: () -> Unit = {},
    val onFlashlightToggle: () -> Unit = {},
    val onFlashlightStrength: (Int) -> Unit = {},
    val onBriefVolumeChange: (Float) -> Unit = {},
    val onBriefBrightnessChange: (Float) -> Unit = {},
    val onBriefToggleRinger: () -> Unit = {},
    val onBriefToggleDnd: () -> Unit = {},
    val onLaunchShortcutApp: (String) -> Unit = {},
    val onTriggerPendingIntent: (PendingIntent?) -> Unit = {}
)

internal val IslandBlack = Color(0xFF000000)
internal val IslandSurface = Color(0xFF1C1C1E)
internal val IslandMuted = Color(0xFF9A9AA2)
internal val IslandGreen = Color(0xFF34C759)
internal val IslandRed = Color(0xFFFF3B30)
internal val IslandAmber = Color(0xFFFF9F0A)
internal val IslandBlue = Color(0xFF0A84FF)
internal val IslandCyan = Color(0xFF32ADE6)

@Composable
fun PortraitLayout(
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
        isLandscapeCompact = false,
        modifier = modifier
    )
}

@Composable
internal fun DynamicIslandRenderer(
    state: IslandState,
    settings: IslandSettings,
    cutoutWidthDp: Float,
    stepsToday: Int,
    batteryPercent: Int,
    nextAlarmText: String?,
    isFlashlightOn: Boolean,
    controlsHelper: SystemControlsHelper?,
    callbacks: IslandCallbacks,
    isLandscapeCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val animConfig = UniversalAnimationController.resolveConfig(context, settings)
    val reducedEffects = animConfig.reducedMotion

    val maxAllowedWidth = if (isLandscapeCompact) {
        minOf((configuration.screenWidthDp * 0.46f).dp, 286.dp)
    } else {
        (configuration.screenWidthDp - 16).coerceAtLeast(256).dp
    }

    val activity = state.primaryActivity
    val isExpanded = state.displayMode == IslandDisplayMode.EXPANDED &&
        ((activity !is IslandActivity.Idle && activity !is IslandActivity.Lockscreen) || state.isBriefIdleExpanded)

    val showRightPill = state.rightPillActivity != null && !isExpanded && !state.isBriefIdleExpanded
    val showLeftPill = state.leftPillActivity != null && !isExpanded && !state.isBriefIdleExpanded && !isLandscapeCompact
    val hasBothSidePills = showRightPill && showLeftPill
    val bubbleCfg = resolveBubbleConfig(activity, settings)

    val idleWidth = if (isLandscapeCompact) {
        (settings.islandWidthDp * 0.84f).coerceIn(88f, 154f).dp
    } else {
        settings.islandWidthDp.dp
    }
    val idleHeight = if (isLandscapeCompact) {
        (settings.islandHeightDp * 0.88f).coerceIn(28f, 40f).dp
    } else {
        settings.islandHeightDp.dp
    }

    val leftPillSize = settings.leftPillSizeDp.coerceIn(30f, 54f).dp
    val rightPillSize = settings.rightPillSizeDp.coerceIn(30f, 54f).dp
    val pillGap = settings.pillSpacingDp.coerceIn(4f, 18f).dp
    val pillCorner = settings.pillCornerRadiusDp.coerceIn(8f, 28f).dp

    val requiredWing = if (isLandscapeCompact) {
        0.dp
    } else {
        val leftReq = if (showLeftPill || (!hasBothSidePills && showRightPill && settings.bubbleSide == BubbleSide.LEFT)) {
            (if (showLeftPill) leftPillSize else rightPillSize) + pillGap
        } else 0.dp
        val rightReq = if (showRightPill && (hasBothSidePills || settings.bubbleSide == BubbleSide.RIGHT)) {
            rightPillSize + pillGap
        } else 0.dp
        maxOf(leftReq, rightReq)
    }

    val mainMaxBudget = if (!isLandscapeCompact && requiredWing > 0.dp) {
        (maxAllowedWidth - (requiredWing * 2)).coerceAtLeast(136.dp)
    } else {
        maxAllowedWidth
    }

    val safeLockWidth = maxOf(idleWidth + 60.dp, (cutoutWidthDp + 120f).dp)
    val extraW = if (activity is IslandActivity.Idle) 0.dp else settings.extraActiveWidthDp.dp
    val extraH = if (activity is IslandActivity.Idle) 0.dp else settings.extraActiveHeightDp.dp

    val targetWidth: Dp = when {
        state.isBriefIdleExpanded -> minOf(maxAllowedWidth, settings.expandedBubble.expandedWidthDp.dp)
        activity is IslandActivity.Idle -> idleWidth
        activity is IslandActivity.Lockscreen -> minOf(maxAllowedWidth, safeLockWidth)
        activity is IslandActivity.Music -> if (isExpanded) minOf(maxAllowedWidth, bubbleCfg.expandedWidthDp.dp) else minOf(mainMaxBudget, bubbleCfg.widthDp.dp + extraW)
        activity is IslandActivity.Timer -> if (isExpanded) minOf(maxAllowedWidth, bubbleCfg.expandedWidthDp.dp) else minOf(mainMaxBudget, bubbleCfg.widthDp.dp + extraW)
        activity is IslandActivity.Alarm -> if (isExpanded) minOf(maxAllowedWidth, bubbleCfg.expandedWidthDp.dp) else minOf(mainMaxBudget, bubbleCfg.widthDp.dp + extraW)
        else -> if (isExpanded) minOf(maxAllowedWidth, bubbleCfg.expandedWidthDp.dp) else minOf(mainMaxBudget, bubbleCfg.widthDp.dp + extraW)
    }

    val targetHeight: Dp = when {
        state.isBriefIdleExpanded -> maxOf(settings.expandedBubble.expandedHeightDp.dp, 178.dp)
        activity is IslandActivity.Idle -> idleHeight
        activity is IslandActivity.Lockscreen -> maxOf(idleHeight, 38.dp)
        activity is IslandActivity.Music -> if (isExpanded) {
            if (settings.musicShowLyrics && !activity.lyricsText.isNullOrBlank()) maxOf(bubbleCfg.expandedHeightDp.dp + 28.dp, 196.dp)
            else bubbleCfg.expandedHeightDp.dp
        } else {
            maxOf(bubbleCfg.heightDp.dp + extraH, 38.dp)
        }
        activity is IslandActivity.Timer -> if (isExpanded) bubbleCfg.expandedHeightDp.dp else maxOf(bubbleCfg.heightDp.dp + extraH, 38.dp)
        activity is IslandActivity.Alarm -> if (isExpanded) bubbleCfg.expandedHeightDp.dp else maxOf(bubbleCfg.heightDp.dp + extraH, 38.dp)
        else -> if (isExpanded) bubbleCfg.expandedHeightDp.dp else maxOf(bubbleCfg.heightDp.dp + extraH, 38.dp)
    }

    val targetRadius: Dp = when {
        activity is IslandActivity.Idle && !state.isBriefIdleExpanded -> settings.cornerRadiusDp.dp
        isExpanded -> maxOf(bubbleCfg.cornerRadiusDp.dp, settings.cardRadiusDp.dp)
        else -> bubbleCfg.cornerRadiusDp.dp
    }

    var lastTargetWidth by remember { mutableStateOf(targetWidth) }
    var lastTargetHeight by remember { mutableStateOf(targetHeight) }
    var isGrowingMorph by remember { mutableStateOf(false) }
    if (targetWidth != lastTargetWidth || targetHeight != lastTargetHeight) {
        isGrowingMorph = targetWidth > lastTargetWidth || targetHeight > lastTargetHeight
        lastTargetWidth = targetWidth
        lastTargetHeight = targetHeight
    }

    val capsuleSpec = UniversalAnimationController.capsuleMorphDpSpec(animConfig, isExpanding = isGrowingMorph)
    val repositionSpec = UniversalAnimationController.multiPillRepositionDpSpec(animConfig)

    val animWidth by animateDpAsState(
        targetValue = targetWidth,
        animationSpec = capsuleSpec,
        label = "capsuleW"
    )
    val animHeight by animateDpAsState(
        targetValue = targetHeight,
        animationSpec = capsuleSpec,
        label = "capsuleH"
    )
    val animRadius by animateDpAsState(
        targetValue = targetRadius,
        animationSpec = capsuleSpec,
        label = "capsuleR"
    )

    val symmetricWing by animateDpAsState(
        targetValue = requiredWing,
        animationSpec = repositionSpec,
        label = "symmetricWing"
    )

    val shakeOffsetX = if (settings.shakeAndBellEffects && !reducedEffects &&
        activity is IslandActivity.SystemEvent && activity.shouldShake
    ) {
        val t = rememberInfiniteTransition(label = "shake")
        t.animateFloat(-4f, 4f, infiniteRepeatable(tween(80), RepeatMode.Reverse), label = "shX").value.dp
    } else {
        0.dp
    }

    val shape = RoundedCornerShape(animRadius)
    val isPureIdle = activity is IslandActivity.Idle && !state.isBriefIdleExpanded

    val baseFillColor = when {
        settings.calibrationMode -> Color(0xCCFF3B30)
        isPureIdle -> Color(settings.capsuleColorArgb.toInt()).copy(alpha = settings.capsuleOpacity.coerceIn(0.45f, 1f))
        isExpanded && settings.separateCardColor -> Color(settings.cardColorArgb.toInt()).copy(alpha = settings.capsuleOpacity.coerceIn(0.6f, 1f))
        else -> Color(settings.capsuleColorArgb.toInt()).copy(alpha = settings.capsuleOpacity.coerceIn(0.6f, 1f))
    }

    val musicAccent = if (activity is IslandActivity.Music) Color(activity.dominantColorArgb) else Color(settings.accentColorArgb.toInt())
    val primaryTextColor = Color(settings.textColorArgb.toInt())
    val fontFamily = resolveFontFamily(settings.fontStyle)

    val borderColor = when {
        isPureIdle && !settings.calibrationMode -> Color.Transparent
        settings.borderMode == BorderMode.NONE -> Color.Transparent
        activity is IslandActivity.Music && settings.musicOutlineFromArtwork -> musicAccent.copy(alpha = 0.55f)
        else -> Color(settings.borderColorArgb.toInt()).copy(alpha = settings.borderOpacity.coerceIn(0f, 1f))
    }

    val glowModifier = if (!reducedEffects && activity is IslandActivity.Music && settings.musicArtworkGlow) {
        Modifier.drawBehind {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(musicAccent.copy(alpha = 0.28f), Color.Transparent),
                    radius = size.maxDimension * 0.7f
                )
            )
        }
    } else {
        Modifier
    }

    val shadowMod = if (settings.shadowEnabled && !reducedEffects && !isPureIdle) {
        Modifier.shadow(elevation = 10.dp, shape = shape, ambientColor = Color.Black, spotColor = Color.Black)
    } else {
        Modifier
    }

    val borderMod = when {
        borderColor == Color.Transparent -> Modifier
        settings.borderMode == BorderMode.PER_EDGE -> Modifier.drawBehind {
            val topPx = settings.borderTopDp.dp.toPx()
            val bottomPx = settings.borderBottomDp.dp.toPx()
            val leftPx = settings.borderLeftDp.dp.toPx()
            val rightPx = settings.borderRightDp.dp.toPx()
            if (topPx > 0f) drawLine(borderColor, Offset(0f, 0f), Offset(size.width, 0f), topPx)
            if (bottomPx > 0f) drawLine(borderColor, Offset(0f, size.height), Offset(size.width, size.height), bottomPx)
            if (leftPx > 0f) drawLine(borderColor, Offset(0f, 0f), Offset(0f, size.height), leftPx)
            if (rightPx > 0f) drawLine(borderColor, Offset(size.width, 0f), Offset(size.width, size.height), rightPx)
        }
        else -> Modifier.border(settings.borderWidthDp.coerceIn(0.4f, 3f).dp, borderColor, shape)
    }

    var accumulatedSwipe by remember { mutableFloatStateOf(0f) }

    val capsuleGestureMod = Modifier
        .pointerInput(activity, isExpanded, state.isBriefIdleExpanded) {
            detectTapGestures(
                onTap = {
                    if (activity !is IslandActivity.Lockscreen) {
                        callbacks.onToggleExpand()
                    }
                },
                onLongPress = {
                    if (isExpanded) callbacks.onCollapse()
                }
            )
        }
        .pointerInput(isExpanded) {
            detectVerticalDragGestures { _, dragAmount ->
                if (isExpanded && dragAmount < -18f) callbacks.onCollapse()
                else if (!isExpanded && dragAmount > 22f) callbacks.onToggleExpand()
            }
        }
        .pointerInput(activity, settings.horizontalSwipeMode) {
            detectHorizontalDragGestures(
                onDragStart = { accumulatedSwipe = 0f },
                onHorizontalDrag = { _, dragAmount -> accumulatedSwipe += dragAmount },
                onDragEnd = {
                    if (accumulatedSwipe < -42f) callbacks.onHorizontalSwipe(-1)
                    else if (accumulatedSwipe > 42f) callbacks.onHorizontalSwipe(1)
                    accumulatedSwipe = 0f
                }
            )
        }

    val animatedRightWing by animateDpAsState(
        targetValue = if (showRightPill) rightPillSize + pillGap else 0.dp,
        animationSpec = repositionSpec,
        label = "landscapeRightWing"
    )

    val totalParentWidth = if (isLandscapeCompact) {
        animWidth + animatedRightWing
    } else {
        animWidth + (symmetricWing * 2)
    }

    Box(
        modifier = modifier
            .width(totalParentWidth)
            .offset(x = shakeOffsetX),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .align(if (isLandscapeCompact) Alignment.CenterStart else Alignment.Center)
                .zIndex(2f)
                .then(glowModifier)
                .then(shadowMod)
                .width(animWidth)
                .height(animHeight)
                .clip(shape)
                .background(baseFillColor)
                .then(
                    if (settings.glassMaterialEnabled && !reducedEffects && !isPureIdle) {
                        Modifier.background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.14f),
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.06f)
                                )
                            )
                        )
                    } else {
                        Modifier
                    }
                )
                .then(borderMod)
                .then(capsuleGestureMod),
            contentAlignment = Alignment.Center
        ) {
            val blurMod = if (settings.blurOnChangeEnabled &&
                settings.expandStyle == ExpandStyle.LIQUID_BLUR &&
                !reducedEffects &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            ) {
                Modifier.blur(0.dp)
            } else {
                Modifier
            }

            val contentSlot = resolveMainContentSlot(activity, isExpanded, state.isBriefIdleExpanded)
            var lastLockscreen by remember { mutableStateOf<IslandActivity.Lockscreen?>(null) }
            var lastMusic by remember { mutableStateOf<IslandActivity.Music?>(null) }
            var lastTimer by remember { mutableStateOf<IslandActivity.Timer?>(null) }
            var lastStopwatch by remember { mutableStateOf<IslandActivity.Timer?>(null) }
            var lastAlarm by remember { mutableStateOf<IslandActivity.Alarm?>(null) }
            var lastHotspot by remember { mutableStateOf<IslandActivity.Hotspot?>(null) }
            var lastFlashlight by remember { mutableStateOf<IslandActivity.Flashlight?>(null) }
            var lastBattery by remember { mutableStateOf<IslandActivity.Battery?>(null) }
            var lastBluetooth by remember { mutableStateOf<IslandActivity.Bluetooth?>(null) }
            var lastSystemEvent by remember { mutableStateOf<IslandActivity.SystemEvent?>(null) }

            when (activity) {
                is IslandActivity.Lockscreen -> lastLockscreen = activity
                is IslandActivity.Music -> lastMusic = activity
                is IslandActivity.Timer -> {
                    if (activity.isStopwatch) lastStopwatch = activity else lastTimer = activity
                }
                is IslandActivity.Alarm -> lastAlarm = activity
                is IslandActivity.Hotspot -> lastHotspot = activity
                is IslandActivity.Flashlight -> lastFlashlight = activity
                is IslandActivity.Battery -> lastBattery = activity
                is IslandActivity.Bluetooth -> lastBluetooth = activity
                is IslandActivity.SystemEvent -> lastSystemEvent = activity
                is IslandActivity.Idle -> Unit
            }

            AnimatedContent(
                targetState = contentSlot,
                transitionSpec = {
                    UniversalAnimationController.mainActivityContentTransform(animConfig)
                },
                contentKey = { it },
                modifier = blurMod,
                label = "islandMainContent"
            ) { slot ->
                when (slot) {
                    MainContentSlot.BRIEF_IDLE -> {
                        BriefExpandedIdleContent(
                            settings = settings,
                            stepsToday = stepsToday,
                            batteryPercent = batteryPercent,
                            nextAlarmText = nextAlarmText,
                            isFlashlightOn = isFlashlightOn,
                            controlsHelper = controlsHelper,
                            textColor = primaryTextColor,
                            accentColor = Color(settings.accentColorArgb.toInt()),
                            fontFamily = fontFamily,
                            callbacks = callbacks
                        )
                    }
                    MainContentSlot.IDLE -> {
                        Box(modifier = Modifier.fillMaxSize().background(baseFillColor))
                    }
                    MainContentSlot.LOCKSCREEN -> {
                        val current = (activity as? IslandActivity.Lockscreen) ?: lastLockscreen
                        if (current != null) {
                            LockscreenCutoutSafeContent(
                                state = current,
                                cutoutWidthDp = cutoutWidthDp,
                                animConfig = animConfig,
                                textColor = primaryTextColor
                            )
                        }
                    }
                    MainContentSlot.MUSIC_EXPANDED, MainContentSlot.MUSIC_COMPACT -> {
                        val current = (activity as? IslandActivity.Music) ?: lastMusic
                        if (current != null) {
                            val liveAccent = Color(current.dominantColorArgb)
                            val musicVis = settings.textVisibilityFor(IslandTextTarget.MUSIC)
                            if (slot == MainContentSlot.MUSIC_EXPANDED) {
                                MusicExpandedContent(
                                    state = current,
                                    settings = settings,
                                    bubbleCfg = settings.musicBubble,
                                    textVis = musicVis,
                                    animConfig = animConfig,
                                    textColor = primaryTextColor,
                                    accentColor = liveAccent,
                                    fontFamily = fontFamily,
                                    onPrev = callbacks.onMusicPrevious,
                                    onPlayPause = callbacks.onMusicPlayPause,
                                    onNext = callbacks.onMusicNext,
                                    onSeekFraction = callbacks.onMusicSeekFraction
                                )
                            } else {
                                MusicCompactContent(
                                    state = current,
                                    settings = settings,
                                    bubbleCfg = settings.musicBubble,
                                    animConfig = animConfig,
                                    accentColor = liveAccent
                                )
                            }
                        }
                    }
                    MainContentSlot.TIMER_EXPANDED, MainContentSlot.TIMER_COMPACT -> {
                        val current = ((activity as? IslandActivity.Timer)?.takeIf { !it.isStopwatch }) ?: lastTimer
                        if (current != null) {
                            val timerVis = settings.textVisibilityFor(IslandTextTarget.TIMER)
                            if (slot == MainContentSlot.TIMER_EXPANDED) {
                                TimerExpandedContent(
                                    state = current,
                                    bubbleCfg = settings.timerBubble,
                                    textVis = timerVis,
                                    textColor = primaryTextColor,
                                    fontFamily = fontFamily,
                                    onPauseResume = {
                                        if (current.pauseResumeIntent != null) {
                                            callbacks.onTriggerPendingIntent(current.pauseResumeIntent)
                                        } else {
                                            callbacks.onTimerPauseResume()
                                        }
                                    },
                                    onDismiss = {
                                        if (current.dismissIntent != null) {
                                            callbacks.onTriggerPendingIntent(current.dismissIntent)
                                        } else {
                                            callbacks.onTimerDismiss()
                                        }
                                    },
                                    onOpen = {
                                        if (current.contentIntent != null) {
                                            callbacks.onTriggerPendingIntent(current.contentIntent)
                                        } else {
                                            callbacks.onOpenClockApp()
                                        }
                                    }
                                )
                            } else {
                                TimerCompactContent(current, settings.timerBubble, timerVis, settings.shakeAndBellEffects && !reducedEffects)
                            }
                        }
                    }
                    MainContentSlot.STOPWATCH_EXPANDED, MainContentSlot.STOPWATCH_COMPACT -> {
                        val current = ((activity as? IslandActivity.Timer)?.takeIf { it.isStopwatch }) ?: lastStopwatch
                        if (current != null) {
                            val stopwatchVis = settings.textVisibilityFor(IslandTextTarget.STOPWATCH)
                            if (slot == MainContentSlot.STOPWATCH_EXPANDED) {
                                TimerExpandedContent(
                                    state = current,
                                    bubbleCfg = settings.timerBubble,
                                    textVis = stopwatchVis,
                                    textColor = primaryTextColor,
                                    fontFamily = fontFamily,
                                    onPauseResume = {
                                        if (current.pauseResumeIntent != null) {
                                            callbacks.onTriggerPendingIntent(current.pauseResumeIntent)
                                        } else {
                                            callbacks.onStopwatchPauseResume()
                                        }
                                    },
                                    onDismiss = {
                                        if (current.dismissIntent != null) {
                                            callbacks.onTriggerPendingIntent(current.dismissIntent)
                                        } else {
                                            callbacks.onStopwatchDismiss()
                                        }
                                    },
                                    onOpen = {
                                        if (current.contentIntent != null) {
                                            callbacks.onTriggerPendingIntent(current.contentIntent)
                                        } else {
                                            callbacks.onOpenClockApp()
                                        }
                                    }
                                )
                            } else {
                                TimerCompactContent(current, settings.timerBubble, stopwatchVis, settings.shakeAndBellEffects && !reducedEffects)
                            }
                        }
                    }
                    MainContentSlot.ALARM_EXPANDED, MainContentSlot.ALARM_COMPACT -> {
                        val current = (activity as? IslandActivity.Alarm) ?: lastAlarm
                        if (current != null) {
                            val alarmVis = settings.textVisibilityFor(IslandTextTarget.ALARM)
                            if (slot == MainContentSlot.ALARM_EXPANDED) {
                                AlarmExpandedContent(
                                    state = current,
                                    bubbleCfg = settings.alarmBubble,
                                    textVis = alarmVis,
                                    textColor = primaryTextColor,
                                    fontFamily = fontFamily,
                                    onSnooze = { callbacks.onTriggerPendingIntent(current.snoozeIntent) },
                                    onDismiss = { callbacks.onTriggerPendingIntent(current.dismissIntent) },
                                    onOpen = {
                                        if (current.contentIntent != null) {
                                            callbacks.onTriggerPendingIntent(current.contentIntent)
                                        } else {
                                            callbacks.onOpenClockApp()
                                        }
                                    }
                                )
                            } else {
                                AlarmCompactContent(current, settings.alarmBubble, alarmVis, settings.shakeAndBellEffects && !reducedEffects)
                            }
                        }
                    }
                    MainContentSlot.HOTSPOT_EXPANDED, MainContentSlot.HOTSPOT_COMPACT -> {
                        val current = (activity as? IslandActivity.Hotspot) ?: lastHotspot
                        if (current != null) {
                            val hotspotVis = settings.textVisibilityFor(IslandTextTarget.WIFI)
                            if (slot == MainContentSlot.HOTSPOT_EXPANDED) {
                                HotspotExpandedContent(current, hotspotVis, primaryTextColor, fontFamily)
                            } else {
                                HotspotCompactContent(current, hotspotVis, primaryTextColor, fontFamily)
                            }
                        }
                    }
                    MainContentSlot.FLASHLIGHT_EXPANDED, MainContentSlot.FLASHLIGHT_COMPACT -> {
                        val current = (activity as? IslandActivity.Flashlight) ?: lastFlashlight
                        if (current != null) {
                            if (slot == MainContentSlot.FLASHLIGHT_EXPANDED) {
                                FlashlightExpandedContent(
                                    state = current,
                                    textColor = primaryTextColor,
                                    fontFamily = fontFamily,
                                    onToggle = callbacks.onFlashlightToggle,
                                    onStrengthChange = callbacks.onFlashlightStrength
                                )
                            } else {
                                FlashlightCompactContent(current)
                            }
                        }
                    }
                    MainContentSlot.BATTERY_EXPANDED, MainContentSlot.BATTERY_COMPACT -> {
                        val current = (activity as? IslandActivity.Battery) ?: lastBattery
                        if (current != null) {
                            val batVis = settings.textVisibilityFor(IslandTextTarget.BATTERY)
                            if (slot == MainContentSlot.BATTERY_EXPANDED) {
                                BatteryExpandedContent(current, batVis, primaryTextColor, fontFamily)
                            } else {
                                BatteryCompactContent(current, batVis, animConfig)
                            }
                        }
                    }
                    MainContentSlot.BLUETOOTH_EXPANDED, MainContentSlot.BLUETOOTH_COMPACT -> {
                        val current = (activity as? IslandActivity.Bluetooth) ?: lastBluetooth
                        if (current != null) {
                            val btVis = settings.textVisibilityFor(IslandTextTarget.BLUETOOTH)
                            if (slot == MainContentSlot.BLUETOOTH_EXPANDED) {
                                BluetoothExpandedContent(current, btVis, primaryTextColor, fontFamily)
                            } else {
                                BluetoothCompactContent(current, btVis, primaryTextColor, fontFamily)
                            }
                        }
                    }
                    MainContentSlot.SYSTEM_EXPANDED, MainContentSlot.SYSTEM_COMPACT -> {
                        val current = (activity as? IslandActivity.SystemEvent) ?: lastSystemEvent
                        if (current != null) {
                            val wifiVis = settings.textVisibilityFor(IslandTextTarget.WIFI)
                            SystemEventContent(current, slot == MainContentSlot.SYSTEM_EXPANDED, wifiVis, primaryTextColor, fontFamily)
                        }
                    }
                }
            }
        }

        val leftSlotActivity = when {
            showLeftPill -> state.leftPillActivity
            !isLandscapeCompact && showRightPill && settings.bubbleSide == BubbleSide.LEFT -> state.rightPillActivity
            else -> null
        }
        val rightSlotActivity = when {
            isLandscapeCompact && showRightPill -> state.rightPillActivity
            showRightPill && (hasBothSidePills || settings.bubbleSide == BubbleSide.RIGHT) -> state.rightPillActivity
            else -> null
        }

        var lastLeftSlotActivity by remember { mutableStateOf<IslandActivity?>(null) }
        if (leftSlotActivity != null) {
            lastLeftSlotActivity = leftSlotActivity
        }
        var lastRightSlotActivity by remember { mutableStateOf<IslandActivity?>(null) }
        if (rightSlotActivity != null) {
            lastRightSlotActivity = rightSlotActivity
        }

        val leftClickAction = if (showLeftPill) callbacks.onTapLeftPill else callbacks.onTapSecondaryBubble
        val multiPillVis = settings.textVisibilityFor(IslandTextTarget.MULTI_ACTIVITY_PILLS)
        val secondaryVis = settings.textVisibilityFor(IslandTextTarget.SECONDARY_BUBBLE)

        if (!isLandscapeCompact) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .zIndex(3f)
            ) {
                AnimatedVisibility(
                    visible = leftSlotActivity != null,
                    enter = UniversalAnimationController.leftPillEnter(animConfig, settings.pillAnimationEnabled),
                    exit = UniversalAnimationController.leftPillExit(animConfig, settings.pillAnimationEnabled)
                ) {
                    val leftAct = leftSlotActivity ?: lastLeftSlotActivity
                    if (leftAct != null) {
                        SecondaryActivityBubble(
                            activity = leftAct,
                            overflowBadgeCount = state.queuedActivityCount,
                            showBadgeText = multiPillVis.effectiveShow(multiPillVis.showPrimaryText),
                            animConfig = animConfig,
                            size = if (showLeftPill) leftPillSize else rightPillSize,
                            cornerRadius = pillCorner,
                            fillColor = baseFillColor,
                            borderColor = borderColor,
                            onClick = leftClickAction
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .zIndex(3f)
        ) {
            AnimatedVisibility(
                visible = rightSlotActivity != null,
                enter = UniversalAnimationController.rightPillEnter(animConfig, settings.pillAnimationEnabled),
                exit = UniversalAnimationController.rightPillExit(animConfig, settings.pillAnimationEnabled)
            ) {
                val rightAct = rightSlotActivity ?: lastRightSlotActivity
                if (rightAct != null) {
                    SecondaryActivityBubble(
                        activity = rightAct,
                        overflowBadgeCount = if (showLeftPill) 0 else state.queuedActivityCount,
                        showBadgeText = secondaryVis.effectiveShow(secondaryVis.showPrimaryText) && multiPillVis.effectiveShow(multiPillVis.showPrimaryText),
                        animConfig = animConfig,
                        size = rightPillSize,
                        cornerRadius = pillCorner,
                        fillColor = baseFillColor,
                        borderColor = borderColor,
                        onClick = callbacks.onTapSecondaryBubble
                    )
                }
            }
        }
    }
}

private enum class MainContentSlot {
    BRIEF_IDLE,
    IDLE,
    LOCKSCREEN,
    MUSIC_COMPACT,
    MUSIC_EXPANDED,
    TIMER_COMPACT,
    TIMER_EXPANDED,
    STOPWATCH_COMPACT,
    STOPWATCH_EXPANDED,
    ALARM_COMPACT,
    ALARM_EXPANDED,
    HOTSPOT_COMPACT,
    HOTSPOT_EXPANDED,
    FLASHLIGHT_COMPACT,
    FLASHLIGHT_EXPANDED,
    BATTERY_COMPACT,
    BATTERY_EXPANDED,
    BLUETOOTH_COMPACT,
    BLUETOOTH_EXPANDED,
    SYSTEM_COMPACT,
    SYSTEM_EXPANDED
}

private fun resolveMainContentSlot(
    activity: IslandActivity,
    isExpanded: Boolean,
    isBriefIdleExpanded: Boolean
): MainContentSlot {
    if (isBriefIdleExpanded) return MainContentSlot.BRIEF_IDLE
    return when (activity) {
        is IslandActivity.Idle -> MainContentSlot.IDLE
        is IslandActivity.Lockscreen -> MainContentSlot.LOCKSCREEN
        is IslandActivity.Music -> if (isExpanded) MainContentSlot.MUSIC_EXPANDED else MainContentSlot.MUSIC_COMPACT
        is IslandActivity.Timer -> {
            if (activity.isStopwatch) {
                if (isExpanded) MainContentSlot.STOPWATCH_EXPANDED else MainContentSlot.STOPWATCH_COMPACT
            } else {
                if (isExpanded) MainContentSlot.TIMER_EXPANDED else MainContentSlot.TIMER_COMPACT
            }
        }
        is IslandActivity.Alarm -> if (isExpanded) MainContentSlot.ALARM_EXPANDED else MainContentSlot.ALARM_COMPACT
        is IslandActivity.Hotspot -> if (isExpanded) MainContentSlot.HOTSPOT_EXPANDED else MainContentSlot.HOTSPOT_COMPACT
        is IslandActivity.Flashlight -> if (isExpanded) MainContentSlot.FLASHLIGHT_EXPANDED else MainContentSlot.FLASHLIGHT_COMPACT
        is IslandActivity.Battery -> if (isExpanded) MainContentSlot.BATTERY_EXPANDED else MainContentSlot.BATTERY_COMPACT
        is IslandActivity.Bluetooth -> if (isExpanded) MainContentSlot.BLUETOOTH_EXPANDED else MainContentSlot.BLUETOOTH_COMPACT
        is IslandActivity.SystemEvent -> if (isExpanded) MainContentSlot.SYSTEM_EXPANDED else MainContentSlot.SYSTEM_COMPACT
    }
}

private fun resolveBubbleConfig(activity: IslandActivity, settings: IslandSettings): BubbleShapeConfig {
    return when (activity) {
        is IslandActivity.Music -> settings.musicBubble
        is IslandActivity.Timer -> settings.timerBubble
        is IslandActivity.Alarm -> settings.alarmBubble
        else -> settings.compactBubble
    }
}

@Composable
private fun LockscreenCutoutSafeContent(
    state: IslandActivity.Lockscreen,
    cutoutWidthDp: Float,
    animConfig: AnimationConfig,
    textColor: Color
) {
    val floatSpec = UniversalAnimationController.controlledSpringFloatSpec(animConfig, isEntering = state.isUnlocking)
    val scale by animateFloatAsState(
        targetValue = if (state.isUnlocking) 1.18f else 1.0f,
        animationSpec = floatSpec,
        label = "lkS"
    )
    val rot by animateFloatAsState(
        targetValue = if (state.isUnlocking) -14f else 0f,
        animationSpec = floatSpec,
        label = "lkR"
    )
    val centerDeadZone = (cutoutWidthDp + 18f).coerceIn(50f, 98f).dp

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier.size(26.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = state.isUnlocking,
                transitionSpec = { UniversalAnimationController.iconTransitionTransform(animConfig) },
                label = "lockIconAnim"
            ) { unlocking ->
                Icon(
                    imageVector = if (unlocking) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (unlocking) IslandGreen else textColor,
                    modifier = Modifier
                        .size(18.dp)
                        .scale(scale)
                        .rotate(rot)
                )
            }
        }

        Spacer(modifier = Modifier.width(centerDeadZone))

        Box(
            modifier = Modifier.size(26.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = state.isUnlocking,
                enter = fadeIn(tween(animConfig.iconTransitionMs)) + scaleIn(initialScale = 0.65f, animationSpec = tween(animConfig.iconTransitionMs)),
                exit = fadeOut(tween(animConfig.hideDurationMs))
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = IslandGreen,
                    modifier = Modifier.size(16.dp).scale(scale)
                )
            }
        }
    }
}

@Composable
private fun SecondaryActivityBubble(
    activity: IslandActivity,
    overflowBadgeCount: Int,
    showBadgeText: Boolean,
    animConfig: AnimationConfig,
    size: Dp,
    cornerRadius: Dp,
    fillColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    val pillShape = RoundedCornerShape(cornerRadius)
    val iconDim = (size - 14.dp).coerceIn(16.dp, 28.dp)

    Box(
        modifier = Modifier
            .size(size)
            .clip(pillShape)
            .background(fillColor)
            .border(0.6.dp, if (borderColor == Color.Transparent) Color(0x26FFFFFF) else borderColor, pillShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = activity,
            contentKey = { it.activityId },
            transitionSpec = {
                UniversalAnimationController.pillPromotionTransform(animConfig)
            },
            label = "pillSlotPromotion"
        ) { slotActivity ->
            val resolvedIcon = ActivityIconResolver.resolve(slotActivity)
            AnimatedContent(
                targetState = resolvedIcon,
                contentKey = { it.cacheKey },
                transitionSpec = {
                    UniversalAnimationController.iconTransitionTransform(animConfig)
                },
                label = "pillIconCrossfade"
            ) { icon ->
                when (icon) {
                    is ResolvedActivityIcon.BitmapIcon -> {
                        if (!icon.bitmap.isRecycled) {
                            Image(
                                bitmap = icon.bitmap.asImageBitmap(),
                                contentDescription = icon.contentDescription,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size((size - 10.dp).coerceAtLeast(18.dp)).clip(CircleShape)
                            )
                        } else {
                            Icon(Icons.Rounded.MusicNote, icon.contentDescription, tint = Color.White, modifier = Modifier.size(iconDim))
                        }
                    }
                    is ResolvedActivityIcon.VectorIcon -> {
                        Icon(
                            imageVector = icon.vector,
                            contentDescription = icon.contentDescription,
                            tint = icon.tint,
                            modifier = Modifier.size(iconDim)
                        )
                    }
                }
            }
        }
        if (showBadgeText && overflowBadgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(IslandBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (overflowBadgeCount > 9) "9+" else "+$overflowBadgeCount",
                    color = Color.White,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun BriefExpandedIdleContent(
    settings: IslandSettings,
    stepsToday: Int,
    batteryPercent: Int,
    nextAlarmText: String?,
    isFlashlightOn: Boolean,
    controlsHelper: SystemControlsHelper?,
    textColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    callbacks: IslandCallbacks
) {
    var page by remember { mutableIntStateOf(0) }
    var volume by remember { mutableFloatStateOf(controlsHelper?.getMediaVolumeFraction() ?: 0.5f) }
    var brightness by remember { mutableFloatStateOf(controlsHelper?.getScreenBrightnessFraction() ?: 0.5f) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            val title = when (page) {
                0 -> "Ringkasan"
                1 -> "Langkah & Alarm"
                else -> "Kontrol Cepat"
            }
            Text(text = title, color = IslandMuted, fontSize = 11.sp, fontFamily = fontFamily)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier.size(24.dp).clip(CircleShape).background(IslandSurface).clickable { page = if (page == 0) 2 else page - 1 },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = Color.White, modifier = Modifier.size(13.dp))
                }
                Text(text = "${page + 1}/3", color = IslandMuted, fontSize = 10.sp)
                Box(
                    modifier = Modifier.size(24.dp).clip(CircleShape).background(IslandSurface).clickable { page = (page + 1) % 3 },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = Color.White, modifier = Modifier.size(13.dp))
                }
            }
        }

        when (page) {
            0 -> {
                val now = remember { Calendar.getInstance() }
                val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now.timeInMillis))
                val dateStr = SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date(now.timeInMillis))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    when (settings.briefClockStyle) {
                        BriefClockStyle.ANALOG -> AnalogClockFace(now, accentColor)
                        BriefClockStyle.SPLIT_DIGITS -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                timeStr.forEach { ch ->
                                    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(IslandSurface).padding(horizontal = 6.dp, vertical = 4.dp)) {
                                        Text(text = ch.toString(), color = textColor, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                                    }
                                }
                            }
                        }
                        BriefClockStyle.DIGITAL -> {
                            Text(text = timeStr, color = textColor, fontSize = 34.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = dateStr, color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(text = "Baterai $batteryPercent%", color = IslandGreen, fontSize = 12.sp)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickTogglePill(Icons.AutoMirrored.Rounded.VolumeUp, "Suara", accentColor) { callbacks.onBriefToggleRinger() }
                    QuickTogglePill(Icons.Rounded.DoNotDisturbOn, "DND", accentColor) { callbacks.onBriefToggleDnd() }
                    QuickTogglePill(
                        if (isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        "Senter",
                        if (isFlashlightOn) IslandAmber else accentColor
                    ) { callbacks.onFlashlightToggle() }
                }
            }
            1 -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Rounded.DirectionsWalk, null, tint = IslandGreen, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "$stepsToday langkah", color = textColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Langkah hari ini", color = IslandMuted, fontSize = 11.sp)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Icon(Icons.Rounded.Alarm, null, tint = IslandAmber, modifier = Modifier.size(18.dp))
                        Text(text = nextAlarmText ?: "Tanpa alarm", color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
                if (settings.briefShortcutPackages.isNotEmpty()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        settings.briefShortcutPackages.take(4).forEach { pkg ->
                            Box(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(IslandSurface).clickable { callbacks.onLaunchShortcutApp(pkg) }.padding(vertical = 7.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = pkg.substringAfterLast('.'), color = textColor, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                } else {
                    Text(text = "Tambahkan pintasan aplikasi di Pengaturan", color = IslandMuted, fontSize = 11.sp)
                }
            }
            else -> {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, tint = accentColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Slider(
                            value = volume,
                            onValueChange = {
                                volume = it
                                callbacks.onBriefVolumeChange(it)
                            },
                            modifier = Modifier.weight(1f).height(26.dp),
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = accentColor)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BrightnessHigh, null, tint = IslandAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Slider(
                            value = brightness,
                            onValueChange = {
                                brightness = it
                                callbacks.onBriefBrightnessChange(it)
                            },
                            modifier = Modifier.weight(1f).height(26.dp),
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = IslandAmber)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalogClockFace(cal: Calendar, accentColor: Color) {
    val hour = cal.get(Calendar.HOUR) % 12
    val minute = cal.get(Calendar.MINUTE)
    Canvas(modifier = Modifier.size(56.dp)) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = IslandSurface, radius = radius)
        drawCircle(color = Color.White.copy(alpha = 0.25f), radius = radius, style = Stroke(2f))
        val hAngle = Math.toRadians(((hour + minute / 60.0) * 30.0) - 90.0)
        val mAngle = Math.toRadians((minute * 6.0) - 90.0)
        drawLine(Color.White, center, Offset(center.x + (radius * 0.5f * cos(hAngle)).toFloat(), center.y + (radius * 0.5f * sin(hAngle)).toFloat()), 4f, StrokeCap.Round)
        drawLine(accentColor, center, Offset(center.x + (radius * 0.72f * cos(mAngle)).toFloat(), center.y + (radius * 0.72f * sin(mAngle)).toFloat()), 3f, StrokeCap.Round)
        drawCircle(accentColor, 3.5f, center)
    }
}

@Composable
private fun QuickTogglePill(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier.clip(RoundedCornerShape(50)).background(IslandSurface).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun MusicCompactContent(
    state: IslandActivity.Music,
    settings: IslandSettings,
    bubbleCfg: BubbleShapeConfig,
    animConfig: AnimationConfig,
    accentColor: Color
) {
    val iconSize = bubbleCfg.iconSizeDp.coerceIn(18f, 30f).dp
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = bubbleCfg.paddingDp.coerceIn(8f, 18f).dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        MusicArtworkView(
            state = state,
            size = iconSize,
            corner = if (settings.musicVinylArtwork) iconSize / 2 else 7.dp,
            vinylSpin = settings.musicVinylArtwork && state.isPlaying && !animConfig.reducedMotion,
            animConfig = animConfig
        )
        if (settings.musicShowLiveEqualizer) {
            LiveEqualizerBars(
                isPlaying = state.isPlaying && !animConfig.reducedMotion,
                color = accentColor,
                cycleMs = UniversalAnimationController.equalizerCycleMillis(settings.equalizerRate)
            )
        } else {
            Icon(
                imageVector = if (state.isPlaying) Icons.Rounded.MusicNote else Icons.Rounded.Pause,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun MusicExpandedContent(
    state: IslandActivity.Music,
    settings: IslandSettings,
    bubbleCfg: BubbleShapeConfig,
    textVis: IslandTextVisibility,
    animConfig: AnimationConfig,
    textColor: Color,
    accentColor: Color,
    fontFamily: FontFamily,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onSeekFraction: (Float) -> Unit
) {
    val progress = if (state.durationMs > 0L) (state.currentPositionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    val animProgress by animateFloatAsState(progress, UniversalAnimationController.progressFloatSpec(animConfig), label = "musicProg")
    val pad = bubbleCfg.paddingDp.coerceIn(12f, 22f).dp
    val showTitle = textVis.effectiveShow(textVis.showSongTitle)
    val showArtist = textVis.effectiveShow(textVis.showArtistName)
    val showDuration = textVis.effectiveShow(textVis.showMusicDuration)
    val showProgressTxt = textVis.effectiveShow(textVis.showProgressText)
    val showMeta = textVis.effectiveShow(textVis.showMetadata)

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = pad, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            MusicArtworkView(
                state = state,
                size = 52.dp,
                corner = if (settings.musicVinylArtwork) 26.dp else 14.dp,
                vinylSpin = settings.musicVinylArtwork && state.isPlaying && !animConfig.reducedMotion,
                animConfig = animConfig
            )
            if (showTitle || showArtist) {
                Spacer(modifier = Modifier.width(bubbleCfg.contentSpacingDp.coerceIn(6f, 18f).dp))
                Column(modifier = Modifier.weight(1f)) {
                    if (showTitle) {
                        Text(
                            text = state.title,
                            color = textColor,
                            fontSize = (bubbleCfg.textSizeSp * settings.textScale).coerceIn(11f, 19f).sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (showArtist) {
                        Text(
                            text = state.artist,
                            color = IslandMuted,
                            fontSize = ((bubbleCfg.textSizeSp - 1.5f) * settings.textScale).coerceIn(10f, 16f).sp,
                            fontFamily = fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
            if (settings.musicShowLiveEqualizer) {
                Spacer(modifier = Modifier.width(8.dp))
                LiveEqualizerBars(state.isPlaying && !animConfig.reducedMotion, accentColor, UniversalAnimationController.equalizerCycleMillis(settings.equalizerRate))
            }
        }

        if (showMeta && settings.musicShowLyrics && !state.lyricsText.isNullOrBlank()) {
            Text(text = state.lyricsText, color = textColor.copy(alpha = 0.85f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier.fillMaxWidth().height(14.dp).pointerInput(state.durationMs) {
                    detectTapGestures { offset ->
                        if (size.width > 0) onSeekFraction((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                    }
                },
                contentAlignment = Alignment.CenterStart
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)).background(Color(0xFF2C2C2E))) {
                    Box(modifier = Modifier.fillMaxWidth(animProgress).fillMaxHeight().clip(RoundedCornerShape(50)).background(accentColor))
                }
            }
            if (showProgressTxt || showDuration) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = if (showProgressTxt) TimeFormatter.formatMediaTime(state.currentPositionMs) else "", color = IslandMuted, fontSize = 10.sp)
                    Text(text = if (showDuration && state.durationMs > 0L) TimeFormatter.formatMediaTime(state.durationMs) else "", color = IslandMuted, fontSize = 10.sp)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            CircleActionIcon(Icons.Rounded.SkipPrevious, onClick = onPrev)
            FilledIconButton(
                onClick = onPlayPause,
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White, contentColor = IslandBlack)
            ) {
                AnimatedContent(
                    targetState = state.isPlaying,
                    transitionSpec = { UniversalAnimationController.iconTransitionTransform(animConfig) },
                    label = "playPauseIcon"
                ) { playing ->
                    Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, modifier = Modifier.size(24.dp))
                }
            }
            CircleActionIcon(Icons.Rounded.SkipNext, onClick = onNext)
        }
    }
}

@Composable
private fun MusicArtworkView(
    state: IslandActivity.Music,
    size: Dp,
    corner: Dp,
    vinylSpin: Boolean,
    animConfig: AnimationConfig
) {
    val angle = if (vinylSpin) {
        val transition = rememberInfiniteTransition(label = "vinyl")
        transition.animateFloat(0f, 360f, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "vA").value
    } else 0f

    val art = state.albumArt?.takeIf { !it.isRecycled }
    Box(
        modifier = Modifier.size(size).rotate(angle).clip(RoundedCornerShape(corner)).background(IslandSurface),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = art to state.mediaKey,
            contentKey = { (bmp, key) -> "${key}_${bmp?.generationId ?: 0}" },
            transitionSpec = {
                UniversalAnimationController.artworkCrossfadeTransform(animConfig)
            },
            label = "musicArtworkCrossfade"
        ) { (currentArt, _) ->
            if (currentArt != null && !currentArt.isRecycled) {
                val imageBitmap = remember(currentArt, currentArt.generationId) {
                    currentArt.asImageBitmap()
                }
                Image(
                    bitmap = imageBitmap,
                    contentDescription = state.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(size * 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveEqualizerBars(isPlaying: Boolean, color: Color, cycleMs: Int) {
    val h1: Float
    val h2: Float
    val h3: Float
    val h4: Float
    if (isPlaying) {
        val t = rememberInfiniteTransition(label = "eq")
        h1 = t.animateFloat(0.28f, 1.0f, infiniteRepeatable(tween(cycleMs), RepeatMode.Reverse), label = "e1").value
        h2 = t.animateFloat(0.95f, 0.30f, infiniteRepeatable(tween((cycleMs * 0.85f).toInt()), RepeatMode.Reverse), label = "e2").value
        h3 = t.animateFloat(0.40f, 0.90f, infiniteRepeatable(tween((cycleMs * 1.15f).toInt()), RepeatMode.Reverse), label = "e3").value
        h4 = t.animateFloat(0.80f, 0.25f, infiniteRepeatable(tween((cycleMs * 0.92f).toInt()), RepeatMode.Reverse), label = "e4").value
    } else {
        h1 = 0.35f; h2 = 0.55f; h3 = 0.42f; h4 = 0.30f
    }

    Row(modifier = Modifier.height(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
        listOf(h1, h2, h3, h4).forEach { frac ->
            Box(modifier = Modifier.width(2.6.dp).height((15f * frac).dp).clip(RoundedCornerShape(50)).background(color))
        }
    }
}

@Composable
private fun TimerCompactContent(state: IslandActivity.Timer, bubbleCfg: BubbleShapeConfig, textVis: IslandTextVisibility, bellSwing: Boolean) {
    val showTime = textVis.effectiveShow(textVis.showRemainingTime)
    val label = when {
        state.isFinished -> "Habis"
        state.remainingMs != null -> TimeFormatter.formatCountdown(state.remainingMs)
        !state.displayText.isNullOrBlank() -> state.displayText
        else -> state.label
    }
    val swingAngle = if (state.isFinished && bellSwing) {
        val t = rememberInfiniteTransition(label = "bell")
        t.animateFloat(-14f, 14f, infiniteRepeatable(tween(220), RepeatMode.Reverse), label = "ang").value
    } else 0f

    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = bubbleCfg.paddingDp.coerceIn(8f, 18f).dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (showTime) Arrangement.SpaceBetween else Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Timer,
            contentDescription = null,
            tint = if (state.isFinished) IslandRed else if (state.isStopwatch) IslandCyan else IslandAmber,
            modifier = Modifier.size(bubbleCfg.iconSizeDp.coerceIn(16f, 24f).dp).rotate(swingAngle)
        )
        if (showTime) {
            Text(
                text = label,
                color = if (state.isFinished) IslandRed else if (state.isStopwatch) IslandCyan else IslandAmber,
                fontSize = bubbleCfg.textSizeSp.coerceIn(11f, 16f).sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun TimerExpandedContent(
    state: IslandActivity.Timer,
    bubbleCfg: BubbleShapeConfig,
    textVis: IslandTextVisibility,
    textColor: Color,
    fontFamily: FontFamily,
    onPauseResume: () -> Unit,
    onDismiss: () -> Unit,
    onOpen: () -> Unit
) {
    val showTitle = textVis.effectiveShow(textVis.showActivityTitle)
    val showTime = textVis.effectiveShow(textVis.showRemainingTime)
    val displayTime = when {
        state.isFinished -> "00:00"
        state.remainingMs != null -> TimeFormatter.formatCountdown(state.remainingMs)
        !state.displayText.isNullOrBlank() -> state.displayText
        else -> "Aktif"
    }
    val ringProgress = if (!state.isStopwatch && state.remainingMs != null && (state.totalEstimatedMs ?: 0L) > 0L) {
        (state.remainingMs.toFloat() / state.totalEstimatedMs!!.toFloat()).coerceIn(0f, 1f)
    } else 1f
    val accent = if (state.isFinished) IslandRed else if (state.isStopwatch) IslandCyan else IslandAmber

    Row(
        modifier = Modifier.fillMaxSize().clickable(onClick = onOpen).padding(horizontal = bubbleCfg.paddingDp.coerceIn(12f, 22f).dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(Color(0xFF2C2C2E), 0f, 360f, false, style = Stroke(4.dp.toPx()))
                    drawArc(accent, -90f, 360f * ringProgress, false, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
                }
                Icon(Icons.Rounded.Timer, null, tint = accent, modifier = Modifier.size(18.dp))
            }
            if (showTitle || showTime) {
                Spacer(modifier = Modifier.width(bubbleCfg.contentSpacingDp.coerceIn(6f, 16f).dp))
                Column {
                    if (showTitle) {
                        Text(text = "${state.appName} • ${state.label}", color = IslandMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (showTime) {
                        Text(text = displayTime, color = textColor, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!state.isFinished) {
                CircleActionIcon(
                    icon = if (state.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    tint = IslandBlack,
                    bg = accent,
                    onClick = onPauseResume
                )
            }
            CircleActionIcon(Icons.Rounded.Close, tint = Color.White, bg = IslandRed, onClick = onDismiss)
        }
    }
}

@Composable
private fun AlarmCompactContent(state: IslandActivity.Alarm, bubbleCfg: BubbleShapeConfig, textVis: IslandTextVisibility, bellSwing: Boolean) {
    val showTime = textVis.effectiveShow(textVis.showRemainingTime)
    val angle = if (state.isRinging && bellSwing) {
        val t = rememberInfiniteTransition(label = "alarmSwing")
        t.animateFloat(-15f, 15f, infiniteRepeatable(tween(200), RepeatMode.Reverse), label = "aSw").value
    } else 0f

    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = bubbleCfg.paddingDp.coerceIn(8f, 18f).dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (showTime) Arrangement.SpaceBetween else Arrangement.Center
    ) {
        Icon(Icons.Rounded.Alarm, null, tint = IslandAmber, modifier = Modifier.size(bubbleCfg.iconSizeDp.coerceIn(16f, 24f).dp).rotate(angle))
        if (showTime) {
            Text(text = state.timeText ?: state.label, color = IslandAmber, fontSize = bubbleCfg.textSizeSp.coerceIn(11f, 16f).sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun AlarmExpandedContent(
    state: IslandActivity.Alarm,
    bubbleCfg: BubbleShapeConfig,
    textVis: IslandTextVisibility,
    textColor: Color,
    fontFamily: FontFamily,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit,
    onOpen: () -> Unit
) {
    val showTitle = textVis.effectiveShow(textVis.showActivityTitle)
    val showStatus = textVis.effectiveShow(textVis.showStatusText)
    Column(
        modifier = Modifier.fillMaxSize().clickable(onClick = onOpen).padding(horizontal = bubbleCfg.paddingDp.coerceIn(12f, 22f).dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Alarm, null, tint = IslandAmber, modifier = Modifier.size(22.dp))
            if (showTitle || showStatus) {
                Spacer(modifier = Modifier.width(bubbleCfg.contentSpacingDp.coerceIn(6f, 16f).dp))
                Column(modifier = Modifier.weight(1f)) {
                    if (showTitle) Text(text = state.label, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily, maxLines = 1)
                    if (showStatus) Text(text = "${state.appName}${state.timeText?.let { " • $it" }.orEmpty()}", color = IslandAmber, fontSize = 12.sp)
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.snoozeIntent != null) {
                Box(modifier = Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(50)).background(IslandSurface).clickable(onClick = onSnooze), contentAlignment = Alignment.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Snooze, null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Tunda", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
            if (state.dismissIntent != null) {
                Box(modifier = Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(50)).background(IslandRed).clickable(onClick = onDismiss), contentAlignment = Alignment.Center) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Close, null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Matikan", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            if (state.snoozeIntent == null && state.dismissIntent == null) {
                Box(modifier = Modifier.fillMaxWidth().height(34.dp).clip(RoundedCornerShape(50)).background(IslandSurface).clickable(onClick = onOpen), contentAlignment = Alignment.Center) {
                    Text("Buka Jam Bawaan", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun HotspotCompactContent(
    state: IslandActivity.Hotspot,
    textVis: IslandTextVisibility,
    textColor: Color,
    fontFamily: FontFamily
) {
    val showPrimary = textVis.effectiveShow(textVis.showPrimaryText)
    val accent = if (state.isEnabled) IslandGreen else IslandMuted
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (showPrimary) Arrangement.SpaceBetween else Arrangement.Center
    ) {
        Icon(Icons.Rounded.WifiTethering, null, tint = accent, modifier = Modifier.size(18.dp))
        if (showPrimary) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = state.title,
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HotspotExpandedContent(
    state: IslandActivity.Hotspot,
    textVis: IslandTextVisibility,
    textColor: Color,
    fontFamily: FontFamily
) {
    val showPrimary = textVis.effectiveShow(textVis.showPrimaryText)
    val showSecondary = textVis.effectiveShow(textVis.showSecondaryText)
    val accent = if (state.isEnabled) IslandGreen else IslandMuted
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape).background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.WifiTethering, null, tint = accent, modifier = Modifier.size(21.dp))
            }
            if (showPrimary || showSecondary) {
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    if (showPrimary) {
                        Text(text = state.title, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily, maxLines = 1)
                    }
                    if (showSecondary) {
                        Text(text = state.subtitle ?: if (state.isEnabled) "Berbagi koneksi aktif" else "Hotspot nonaktif", color = accent, fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
        }
        Box(
            modifier = Modifier.clip(RoundedCornerShape(50)).background(accent.copy(alpha = 0.18f)).padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = if (state.isEnabled) "Aktif" else "Mati",
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun FlashlightCompactContent(state: IslandActivity.Flashlight) {
    val pct = if (state.maxStrengthLevel > 1) "${((state.strengthLevel * 100) / state.maxStrengthLevel)}%" else "Aktif"
    Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Icon(Icons.Rounded.FlashlightOn, null, tint = IslandAmber, modifier = Modifier.size(18.dp))
        Text(text = pct, color = IslandAmber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FlashlightExpandedContent(state: IslandActivity.Flashlight, textColor: Color, fontFamily: FontFamily, onToggle: () -> Unit, onStrengthChange: (Int) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.FlashlightOn, null, tint = IslandAmber, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (state.maxStrengthLevel > 1) "Senter · ${((state.strengthLevel * 100) / state.maxStrengthLevel)}%" else "Senter Aktif",
                    color = textColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily
                )
            }
            CircleActionIcon(Icons.Rounded.FlashlightOff, tint = IslandBlack, bg = IslandAmber, onClick = onToggle)
        }
        if (state.maxStrengthLevel > 1) {
            Slider(
                value = state.strengthLevel.toFloat(),
                onValueChange = { onStrengthChange(it.toInt()) },
                valueRange = 1f..state.maxStrengthLevel.toFloat(),
                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = IslandAmber)
            )
        } else {
            Text(text = "Ketuk ikon senter untuk mematikan", color = IslandMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun BatteryCompactContent(state: IslandActivity.Battery, textVis: IslandTextVisibility, animConfig: AnimationConfig) {
    val showPrimary = textVis.effectiveShow(textVis.showPrimaryText)
    val accent = when {
        state.isCharging || state.isFull -> IslandGreen
        state.isLow -> IslandRed
        else -> Color.White
    }
    val scale by animateFloatAsState(
        targetValue = if (state.isCharging && !animConfig.reducedMotion) 1.08f else 1.0f,
        animationSpec = UniversalAnimationController.controlledSpringFloatSpec(animConfig, isEntering = state.isCharging),
        label = "bSc"
    )
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (showPrimary) Arrangement.SpaceBetween else Arrangement.Center
    ) {
        Icon(
            imageVector = when {
                state.isFull -> Icons.Rounded.BatteryFull
                state.isCharging -> Icons.Rounded.BatteryChargingFull
                state.isLow -> Icons.Rounded.BatteryAlert
                else -> Icons.Rounded.BatteryStd
            },
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp).scale(scale)
        )
        if (showPrimary) Text(text = "${state.percentage}%", color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun BatteryExpandedContent(state: IslandActivity.Battery, textVis: IslandTextVisibility, textColor: Color, fontFamily: FontFamily) {
    val showPrimary = textVis.effectiveShow(textVis.showPrimaryText)
    val showSecondary = textVis.effectiveShow(textVis.showSecondaryText)
    val accent = when {
        state.isCharging || state.isFull -> IslandGreen
        state.isLow -> IslandRed
        else -> Color.White
    }
    val title = when {
        state.isFull -> "Baterai Penuh"
        state.isLow -> "Baterai Lemah"
        state.isCharging -> when (state.chargingSource) {
            ChargingSource.USB -> "USB Charging"
            ChargingSource.AC -> "AC Charging"
            ChargingSource.WIRELESS -> "Wireless Charging"
            ChargingSource.NONE -> "Mengisi Daya"
        }
        else -> "Status Baterai"
    }
    val telemetry = buildList {
        state.wattageW?.let { add(String.format(Locale.US, "%.1f W", it)) }
        state.currentMa?.let { add("$it mA") }
    }.joinToString(" · ")

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (state.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd, null, tint = accent, modifier = Modifier.size(22.dp))
                if (showPrimary || showSecondary) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        if (showPrimary) Text(text = title, color = textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily)
                        if (showSecondary && telemetry.isNotBlank()) Text(text = telemetry, color = IslandMuted, fontSize = 11.sp)
                    }
                }
            }
            if (showPrimary) Text(text = "${state.percentage}%", color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Box(modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50)).background(Color(0xFF2C2C2E))) {
            Box(modifier = Modifier.fillMaxWidth((state.percentage / 100f).coerceIn(0f, 1f)).fillMaxHeight().clip(RoundedCornerShape(50)).background(accent))
        }
    }
}

@Composable
private fun BluetoothCompactContent(state: IslandActivity.Bluetooth, textVis: IslandTextVisibility, textColor: Color, fontFamily: FontFamily) {
    val showPrimary = textVis.effectiveShow(textVis.showPrimaryText)
    val showSecondary = textVis.effectiveShow(textVis.showSecondaryText)
    val icon = when {
        !state.isEnabled -> Icons.Rounded.BluetoothDisabled
        state.isConnected && state.isAudioDevice -> Icons.Rounded.Headphones
        state.isConnected -> Icons.Rounded.BluetoothConnected
        else -> Icons.Rounded.Bluetooth
    }
    val iconTint = when {
        !state.isEnabled -> IslandMuted
        state.isConnected -> IslandBlue
        else -> IslandCyan
    }
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (showPrimary || showSecondary) Arrangement.Start else Arrangement.Center
    ) {
        Icon(icon, null, tint = iconTint, modifier = Modifier.size(18.dp))
        if (showPrimary) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = state.deviceName ?: if (state.isEnabled) "Bluetooth" else "Nonaktif", color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Medium, fontFamily = fontFamily, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        }
        if (showSecondary) {
            state.batteryPercent?.let {
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "$it%", color = IslandGreen, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun BluetoothExpandedContent(state: IslandActivity.Bluetooth, textVis: IslandTextVisibility, textColor: Color, fontFamily: FontFamily) {
    val showPrimary = textVis.effectiveShow(textVis.showPrimaryText)
    val showSecondary = textVis.effectiveShow(textVis.showSecondaryText)
    val icon = when {
        !state.isEnabled -> Icons.Rounded.BluetoothDisabled
        state.isConnected && state.isAudioDevice -> Icons.Rounded.Headphones
        state.isConnected -> Icons.Rounded.BluetoothConnected
        else -> Icons.Rounded.Bluetooth
    }
    val accent = when {
        !state.isEnabled -> IslandMuted
        state.isConnected -> IslandBlue
        else -> IslandCyan
    }
    val sub = buildString {
        append(
            when {
                !state.isEnabled -> "Bluetooth Nonaktif"
                state.isConnected -> "Terhubung"
                state.deviceName != null -> "Terputus"
                else -> "Bluetooth Aktif"
            }
        )
        state.batteryPercent?.let { append(" · Baterai $it%") }
    }
    Row(modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(42.dp).clip(CircleShape).background(accent.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
        }
        if (showPrimary || showSecondary) {
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (showPrimary) Text(text = state.deviceName ?: "Bluetooth", color = textColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily, maxLines = 1)
                if (showSecondary) Text(text = sub, color = accent, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SystemEventContent(state: IslandActivity.SystemEvent, expanded: Boolean, textVis: IslandTextVisibility, textColor: Color, fontFamily: FontFamily) {
    val resolved = ActivityIconResolver.resolveSystemEvent(state.kind)
    val showPrimary = textVis.effectiveShow(textVis.showPrimaryText)
    val showSecondary = textVis.effectiveShow(textVis.showSecondaryText)

    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = if (expanded) 18.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (showPrimary || showSecondary) Arrangement.Start else Arrangement.Center
    ) {
        Icon(resolved.vector, resolved.contentDescription, tint = resolved.tint, modifier = Modifier.size(if (expanded) 22.dp else 18.dp))
        if (showPrimary || (expanded && showSecondary)) {
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (showPrimary) Text(text = state.title, color = textColor, fontSize = if (expanded) 14.sp else 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (expanded && showSecondary && !state.subtitle.isNullOrBlank()) Text(text = state.subtitle, color = IslandMuted, fontSize = 11.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun CircleActionIcon(icon: ImageVector, tint: Color = Color.White, bg: Color = IslandSurface, onClick: () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(34.dp),
        shape = CircleShape,
        colors = IconButtonDefaults.filledIconButtonColors(containerColor = bg, contentColor = tint)
    ) {
        Icon(icon, null, modifier = Modifier.size(17.dp))
    }
}

private fun resolveFontFamily(style: IslandFontStyle): FontFamily = when (style) {
    IslandFontStyle.SYSTEM -> FontFamily.Default
    IslandFontStyle.SANS_CLEAN -> FontFamily.SansSerif
    IslandFontStyle.ROUNDED -> FontFamily.SansSerif
    IslandFontStyle.MONO -> FontFamily.Monospace
}
