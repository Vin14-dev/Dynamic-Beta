package com.dynamicbeta.app.domain.entity

enum class BubbleCategory {
    MUSIC,
    TIMER,
    ALARM,
    COMPACT,
    EXPANDED,
    SECONDARY_PILL
}

enum class TextVisibilityMode {
    DEFAULT,
    HIDE_ALL,
    CUSTOM
}

enum class IslandTextTarget(val label: String) {
    ALWAYS_ON_IDLE("Always-On Idle"),
    MUSIC("Music Island"),
    TIMER("Timer Island"),
    STOPWATCH("Stopwatch Island"),
    ALARM("Alarm Island"),
    BATTERY("Battery Island"),
    BLUETOOTH("Bluetooth Island"),
    WIFI("Wi-Fi Island"),
    SECONDARY_BUBBLE("Secondary Bubble"),
    MULTI_ACTIVITY_PILLS("Multi-Activity Pills")
}

data class IslandTextVisibility(
    val mode: TextVisibilityMode = TextVisibilityMode.DEFAULT,
    val showSongTitle: Boolean = true,
    val showArtistName: Boolean = true,
    val showMusicDuration: Boolean = true,
    val showProgressText: Boolean = true,
    val showMetadata: Boolean = true,
    val showActivityTitle: Boolean = true,
    val showRemainingTime: Boolean = true,
    val showStatusText: Boolean = true,
    val showPrimaryText: Boolean = true,
    val showSecondaryText: Boolean = true
) {
    fun effectiveShow(customFlag: Boolean): Boolean = when (mode) {
        TextVisibilityMode.DEFAULT -> true
        TextVisibilityMode.HIDE_ALL -> false
        TextVisibilityMode.CUSTOM -> customFlag
    }
}

data class BubbleShapeConfig(
    val widthDp: Float,
    val heightDp: Float,
    val cornerRadiusDp: Float,
    val paddingDp: Float,
    val iconSizeDp: Float,
    val textSizeSp: Float,
    val contentSpacingDp: Float,
    val expandedWidthDp: Float,
    val expandedHeightDp: Float,
    val verticalOffsetDeltaDp: Float = 0f
) {
    companion object {
        fun defaultMusic() = BubbleShapeConfig(
            widthDp = 192f,
            heightDp = 38f,
            cornerRadiusDp = 24f,
            paddingDp = 12f,
            iconSizeDp = 24f,
            textSizeSp = 13.5f,
            contentSpacingDp = 10f,
            expandedWidthDp = 342f,
            expandedHeightDp = 166f
        )

        fun defaultTimer() = BubbleShapeConfig(
            widthDp = 196f,
            heightDp = 38f,
            cornerRadiusDp = 24f,
            paddingDp = 12f,
            iconSizeDp = 18f,
            textSizeSp = 13f,
            contentSpacingDp = 10f,
            expandedWidthDp = 330f,
            expandedHeightDp = 118f
        )

        fun defaultAlarm() = BubbleShapeConfig(
            widthDp = 204f,
            heightDp = 38f,
            cornerRadiusDp = 24f,
            paddingDp = 12f,
            iconSizeDp = 18f,
            textSizeSp = 13f,
            contentSpacingDp = 10f,
            expandedWidthDp = 336f,
            expandedHeightDp = 124f
        )

        fun defaultCompact() = BubbleShapeConfig(
            widthDp = 200f,
            heightDp = 38f,
            cornerRadiusDp = 24f,
            paddingDp = 12f,
            iconSizeDp = 18f,
            textSizeSp = 12.5f,
            contentSpacingDp = 8f,
            expandedWidthDp = 326f,
            expandedHeightDp = 112f
        )

        fun defaultExpanded() = BubbleShapeConfig(
            widthDp = 340f,
            heightDp = 138f,
            cornerRadiusDp = 30f,
            paddingDp = 16f,
            iconSizeDp = 24f,
            textSizeSp = 14f,
            contentSpacingDp = 10f,
            expandedWidthDp = 340f,
            expandedHeightDp = 138f
        )

        fun defaultSecondaryPill() = BubbleShapeConfig(
            widthDp = 38f,
            heightDp = 38f,
            cornerRadiusDp = 20f,
            paddingDp = 6f,
            iconSizeDp = 22f,
            textSizeSp = 11f,
            contentSpacingDp = 8f,
            expandedWidthDp = 340f,
            expandedHeightDp = 132f
        )
    }
}

enum class BubbleSide {
    LEFT,
    RIGHT
}

enum class LandscapeBehavior {
    SIDE,
    CAMERA,
    HIDE
}

enum class LandscapeSide {
    LEFT,
    RIGHT
}

enum class LockScreenBehavior {
    SHOW,
    HIDE_SENSITIVE,
    HIDE_ALL
}

enum class Elasticity {
    NONE,
    LIGHT,
    MEDIUM,
    STRONG
}

enum class ExpandStyle {
    SPRING,
    LIQUID_BLUR,
    SMOOTH,
    NONE
}

enum class EqualizerRate {
    FPS_30,
    FPS_60,
    SCREEN_RATE
}

enum class IslandFontStyle {
    SYSTEM,
    SANS_CLEAN,
    ROUNDED,
    MONO
}

enum class TapIdleAction {
    NOTHING,
    EXPAND_BRIEF,
    OPEN_SETTINGS
}

enum class HorizontalSwipeMode {
    CHANGE_TRACK,
    SWITCH_CARDS
}

enum class BriefClockStyle {
    DIGITAL,
    SPLIT_DIGITS,
    ANALOG
}

enum class BorderMode {
    NONE,
    UNIFORM,
    PER_EDGE
}

enum class ChargingSource {
    NONE,
    AC,
    USB,
    WIRELESS
}

enum class IslandOrientation {
    PORTRAIT,
    LANDSCAPE
}

data class IslandSettings(
    val isIslandEnabled: Boolean = false,
    val alwaysOnIdleMode: Boolean = true,
    val autoHideIdleSeconds: Int = 0,
    val lockscreenDisplayEnabled: Boolean = true,
    val lockScreenBehavior: LockScreenBehavior = LockScreenBehavior.HIDE_SENSITIVE,
    val hideOnAod: Boolean = true,
    val scheduleEnabled: Boolean = false,
    val scheduleStartHour: Int = 7,
    val scheduleEndHour: Int = 23,
    val preferMusicPriority: Boolean = false,
    val bubbleSide: BubbleSide = BubbleSide.RIGHT,
    val multiActivityPillsEnabled: Boolean = true,
    val maxVisibleActivities: Int = 3,
    val leftPillSizeDp: Float = 38f,
    val rightPillSizeDp: Float = 38f,
    val pillSpacingDp: Float = 8f,
    val pillCornerRadiusDp: Float = 20f,
    val pillAnimationEnabled: Boolean = true,
    val transientBannerSeconds: Int = 6,
    val tapIdleAction: TapIdleAction = TapIdleAction.EXPAND_BRIEF,
    val briefClockStyle: BriefClockStyle = BriefClockStyle.DIGITAL,
    val briefShowSteps: Boolean = true,
    val briefShortcutPackages: List<String> = emptyList(),
    val musicEnabled: Boolean = true,
    val musicShowLiveEqualizer: Boolean = true,
    val equalizerRate: EqualizerRate = EqualizerRate.FPS_60,
    val musicArtworkGlow: Boolean = true,
    val musicVinylArtwork: Boolean = false,
    val musicShowLyrics: Boolean = true,
    val musicOutlineFromArtwork: Boolean = true,
    val horizontalSwipeMode: HorizontalSwipeMode = HorizontalSwipeMode.CHANGE_TRACK,
    val clockTimerAlarmEnabled: Boolean = true,
    val alarmSleepCountdownEnabled: Boolean = true,
    val batteryEnabled: Boolean = true,
    val batteryChargingBannerOnly: Boolean = false,
    val lowBatteryAlertEnabled: Boolean = true,
    val bluetoothEnabled: Boolean = true,
    val wifiEnabled: Boolean = true,
    val hotspotEnabled: Boolean = true,
    val vpnEnabled: Boolean = true,
    val airplaneModeEnabled: Boolean = true,
    val ringerModeEnabled: Boolean = true,
    val dndEnabled: Boolean = true,
    val adaptiveBrightnessEnabled: Boolean = true,
    val usbDebugEventsEnabled: Boolean = true,
    val flashlightEnabled: Boolean = true,
    val nfcEnabled: Boolean = true,
    val landscapeBehavior: LandscapeBehavior = LandscapeBehavior.SIDE,
    val landscapeSide: LandscapeSide = LandscapeSide.LEFT,
    val landscapeVerticalOffsetDp: Float = 12f,
    val landscapeHorizontalOffsetDp: Float = 12f,
    val gamingModeEnabled: Boolean = false,
    val islandWidthDp: Float = 124f,
    val islandHeightDp: Float = 36f,
    val extraActiveWidthDp: Float = 0f,
    val extraActiveHeightDp: Float = 0f,
    val portraitVerticalOffsetDp: Float = 10f,
    val portraitHorizontalOffsetDp: Float = 0f,
    val notchFlushTop: Boolean = false,
    val cornerRadiusDp: Float = 24f,
    val cardRadiusDp: Float = 30f,
    val musicBubble: BubbleShapeConfig = BubbleShapeConfig.defaultMusic(),
    val timerBubble: BubbleShapeConfig = BubbleShapeConfig.defaultTimer(),
    val alarmBubble: BubbleShapeConfig = BubbleShapeConfig.defaultAlarm(),
    val compactBubble: BubbleShapeConfig = BubbleShapeConfig.defaultCompact(),
    val expandedBubble: BubbleShapeConfig = BubbleShapeConfig.defaultExpanded(),
    val secondaryPillBubble: BubbleShapeConfig = BubbleShapeConfig.defaultSecondaryPill(),
    val textVisibilityMap: Map<IslandTextTarget, IslandTextVisibility> = emptyMap(),
    val capsuleColorArgb: Long = 0xFF000000L,
    val capsuleOpacity: Float = 1.0f,
    val separateCardColor: Boolean = false,
    val cardColorArgb: Long = 0xFF000000L,
    val textColorArgb: Long = 0xFFFFFFFFL,
    val accentColorArgb: Long = 0xFF168BFFL,
    val glassMaterialEnabled: Boolean = false,
    val blurOnChangeEnabled: Boolean = false,
    val shadowEnabled: Boolean = true,
    val borderMode: BorderMode = BorderMode.UNIFORM,
    val borderWidthDp: Float = 0.6f,
    val borderTopDp: Float = 0.6f,
    val borderRightDp: Float = 0.6f,
    val borderBottomDp: Float = 0.6f,
    val borderLeftDp: Float = 0.6f,
    val borderOpacity: Float = 0.14f,
    val borderColorArgb: Long = 0xFFFFFFFFL,
    val textScale: Float = 1.0f,
    val iconScale: Float = 1.0f,
    val fontStyle: IslandFontStyle = IslandFontStyle.SANS_CLEAN,
    val fontWeightDelta: Int = 0,
    val animationEnabled: Boolean = true,
    val animationSpeed: Float = 1.0f,
    val animationIntensity: Float = 1.0f,
    val elasticity: Elasticity = Elasticity.MEDIUM,
    val expandStyle: ExpandStyle = ExpandStyle.SPRING,
    val expandDurationSeconds: Int = 8,
    val shakeAndBellEffects: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val reduceEffects: Boolean = false,
    val calibrationMode: Boolean = false,
    val darkTheme: Boolean = true,
    val autoStartOnBoot: Boolean = true,
    val launcherIconHidden: Boolean = false,
    val tileRecoveryVerified: Boolean = false
) {
    fun textVisibilityFor(target: IslandTextTarget): IslandTextVisibility {
        return textVisibilityMap[target] ?: IslandTextVisibility()
    }

    fun withTextVisibility(target: IslandTextTarget, config: IslandTextVisibility): IslandSettings {
        val next = textVisibilityMap.toMutableMap()
        next[target] = config
        return copy(textVisibilityMap = next)
    }

    fun bubbleConfigFor(category: BubbleCategory): BubbleShapeConfig = when (category) {
        BubbleCategory.MUSIC -> musicBubble
        BubbleCategory.TIMER -> timerBubble
        BubbleCategory.ALARM -> alarmBubble
        BubbleCategory.COMPACT -> compactBubble
        BubbleCategory.EXPANDED -> expandedBubble
        BubbleCategory.SECONDARY_PILL -> secondaryPillBubble
    }

    fun withBubbleConfig(category: BubbleCategory, config: BubbleShapeConfig): IslandSettings = when (category) {
        BubbleCategory.MUSIC -> copy(musicBubble = config)
        BubbleCategory.TIMER -> copy(timerBubble = config)
        BubbleCategory.ALARM -> copy(alarmBubble = config)
        BubbleCategory.COMPACT -> copy(compactBubble = config)
        BubbleCategory.EXPANDED -> copy(expandedBubble = config)
        BubbleCategory.SECONDARY_PILL -> copy(
            secondaryPillBubble = config,
            leftPillSizeDp = config.widthDp.coerceIn(30f, 54f),
            rightPillSizeDp = config.heightDp.coerceIn(30f, 54f),
            pillCornerRadiusDp = config.cornerRadiusDp.coerceIn(8f, 28f),
            pillSpacingDp = config.contentSpacingDp.coerceIn(4f, 18f)
        )
    }
}

data class PermissionSummary(
    val hasOverlay: Boolean = false,
    val hasBluetoothConnect: Boolean = false,
    val hasDndPolicy: Boolean = false,
    val hasWriteSettings: Boolean = false,
    val hasActivityRecognition: Boolean = false,
    val isIgnoringBatteryOptimizations: Boolean = false
) {
    val grantedCoreCount: Int
        get() = listOf(hasOverlay, hasBluetoothConnect).count { it }

    val totalCoreCount: Int = 2
}