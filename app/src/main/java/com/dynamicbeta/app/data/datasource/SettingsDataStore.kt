package com.dynamicbeta.app.data.datasource

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dynamicbeta.app.data.repository.SettingsRepository
import com.dynamicbeta.app.domain.entity.BorderMode
import com.dynamicbeta.app.domain.entity.BriefClockStyle
import com.dynamicbeta.app.domain.entity.BubbleShapeConfig
import com.dynamicbeta.app.domain.entity.BubbleSide
import com.dynamicbeta.app.domain.entity.Elasticity
import com.dynamicbeta.app.domain.entity.EqualizerRate
import com.dynamicbeta.app.domain.entity.ExpandStyle
import com.dynamicbeta.app.domain.entity.HorizontalSwipeMode
import com.dynamicbeta.app.domain.entity.IslandFontStyle
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.domain.entity.IslandTextTarget
import com.dynamicbeta.app.domain.entity.IslandTextVisibility
import com.dynamicbeta.app.domain.entity.LandscapeBehavior
import com.dynamicbeta.app.domain.entity.LandscapeSide
import com.dynamicbeta.app.domain.entity.LockScreenBehavior
import com.dynamicbeta.app.domain.entity.TapIdleAction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dynamicBetaV3Prefs: DataStore<Preferences> by preferencesDataStore(
    name = "dynamic_beta_v3_settings"
)

class SettingsDataStore(private val context: Context) : SettingsRepository {

    private val settingsKey = stringPreferencesKey("settings_json")

    override val settings: Flow<IslandSettings> = context.dynamicBetaV3Prefs.data.map { prefs ->
        decode(prefs[settingsKey])
    }

    override suspend fun update(transform: (IslandSettings) -> IslandSettings) {
        context.dynamicBetaV3Prefs.edit { prefs ->
            val current = decode(prefs[settingsKey])
            val next = transform(current)
            prefs[settingsKey] = encode(next)
        }
    }

    override suspend fun resetAppearanceDefaults() {
        val d = IslandSettings()
        update { cur ->
            cur.copy(
                musicBubble = d.musicBubble,
                timerBubble = d.timerBubble,
                alarmBubble = d.alarmBubble,
                compactBubble = d.compactBubble,
                expandedBubble = d.expandedBubble,
                secondaryPillBubble = d.secondaryPillBubble,
                textVisibilityMap = emptyMap(),
                leftPillSizeDp = d.leftPillSizeDp,
                rightPillSizeDp = d.rightPillSizeDp,
                pillSpacingDp = d.pillSpacingDp,
                pillCornerRadiusDp = d.pillCornerRadiusDp,
                pillAnimationEnabled = d.pillAnimationEnabled,
                extraActiveWidthDp = d.extraActiveWidthDp,
                extraActiveHeightDp = d.extraActiveHeightDp,
                landscapeBehavior = d.landscapeBehavior,
                landscapeSide = d.landscapeSide,
                landscapeVerticalOffsetDp = d.landscapeVerticalOffsetDp,
                landscapeHorizontalOffsetDp = d.landscapeHorizontalOffsetDp,
                cardRadiusDp = d.cardRadiusDp,
                capsuleColorArgb = d.capsuleColorArgb,
                capsuleOpacity = d.capsuleOpacity,
                separateCardColor = d.separateCardColor,
                cardColorArgb = d.cardColorArgb,
                textColorArgb = d.textColorArgb,
                accentColorArgb = d.accentColorArgb,
                glassMaterialEnabled = d.glassMaterialEnabled,
                blurOnChangeEnabled = d.blurOnChangeEnabled,
                shadowEnabled = d.shadowEnabled,
                borderMode = d.borderMode,
                borderWidthDp = d.borderWidthDp,
                borderTopDp = d.borderTopDp,
                borderRightDp = d.borderRightDp,
                borderBottomDp = d.borderBottomDp,
                borderLeftDp = d.borderLeftDp,
                borderOpacity = d.borderOpacity,
                borderColorArgb = d.borderColorArgb,
                textScale = d.textScale,
                iconScale = d.iconScale,
                fontStyle = d.fontStyle,
                fontWeightDelta = d.fontWeightDelta,
                animationEnabled = d.animationEnabled,
                animationSpeed = d.animationSpeed,
                animationIntensity = d.animationIntensity,
                elasticity = d.elasticity,
                expandStyle = d.expandStyle,
                expandDurationSeconds = d.expandDurationSeconds
            )
        }
    }

    override suspend fun resetAllSettings() {
        context.dynamicBetaV3Prefs.edit { it.clear() }
    }

    private fun encodeBubble(b: BubbleShapeConfig): JSONObject {
        return JSONObject().apply {
            put("widthDp", b.widthDp.toDouble())
            put("heightDp", b.heightDp.toDouble())
            put("cornerRadiusDp", b.cornerRadiusDp.toDouble())
            put("paddingDp", b.paddingDp.toDouble())
            put("iconSizeDp", b.iconSizeDp.toDouble())
            put("textSizeSp", b.textSizeSp.toDouble())
            put("contentSpacingDp", b.contentSpacingDp.toDouble())
            put("expandedWidthDp", b.expandedWidthDp.toDouble())
            put("expandedHeightDp", b.expandedHeightDp.toDouble())
            put("verticalOffsetDeltaDp", b.verticalOffsetDeltaDp.toDouble())
        }
    }

    private fun decodeBubble(obj: JSONObject?, fallback: BubbleShapeConfig): BubbleShapeConfig {
        if (obj == null) return fallback
        return BubbleShapeConfig(
            widthDp = obj.optDouble("widthDp", fallback.widthDp.toDouble()).toFloat(),
            heightDp = obj.optDouble("heightDp", fallback.heightDp.toDouble()).toFloat(),
            cornerRadiusDp = obj.optDouble("cornerRadiusDp", fallback.cornerRadiusDp.toDouble()).toFloat(),
            paddingDp = obj.optDouble("paddingDp", fallback.paddingDp.toDouble()).toFloat(),
            iconSizeDp = obj.optDouble("iconSizeDp", fallback.iconSizeDp.toDouble()).toFloat(),
            textSizeSp = obj.optDouble("textSizeSp", fallback.textSizeSp.toDouble()).toFloat(),
            contentSpacingDp = obj.optDouble("contentSpacingDp", fallback.contentSpacingDp.toDouble()).toFloat(),
            expandedWidthDp = obj.optDouble("expandedWidthDp", fallback.expandedWidthDp.toDouble()).toFloat(),
            expandedHeightDp = obj.optDouble("expandedHeightDp", fallback.expandedHeightDp.toDouble()).toFloat(),
            verticalOffsetDeltaDp = obj.optDouble("verticalOffsetDeltaDp", fallback.verticalOffsetDeltaDp.toDouble()).toFloat()
        )
    }

    private fun encodeTextVisibility(v: IslandTextVisibility): JSONObject {
        return JSONObject().apply {
            put("mode", v.mode.name)
            put("showSongTitle", v.showSongTitle)
            put("showArtistName", v.showArtistName)
            put("showMusicDuration", v.showMusicDuration)
            put("showProgressText", v.showProgressText)
            put("showMetadata", v.showMetadata)
            put("showActivityTitle", v.showActivityTitle)
            put("showRemainingTime", v.showRemainingTime)
            put("showStatusText", v.showStatusText)
            put("showPrimaryText", v.showPrimaryText)
            put("showSecondaryText", v.showSecondaryText)
        }
    }

    private fun decodeTextVisibility(obj: JSONObject?): IslandTextVisibility {
        val d = IslandTextVisibility()
        if (obj == null) return d
        return IslandTextVisibility(
            mode = enumOrDefault(obj.optString("mode"), d.mode),
            showSongTitle = obj.optBoolean("showSongTitle", d.showSongTitle),
            showArtistName = obj.optBoolean("showArtistName", d.showArtistName),
            showMusicDuration = obj.optBoolean("showMusicDuration", d.showMusicDuration),
            showProgressText = obj.optBoolean("showProgressText", d.showProgressText),
            showMetadata = obj.optBoolean("showMetadata", d.showMetadata),
            showActivityTitle = obj.optBoolean("showActivityTitle", d.showActivityTitle),
            showRemainingTime = obj.optBoolean("showRemainingTime", d.showRemainingTime),
            showStatusText = obj.optBoolean("showStatusText", d.showStatusText),
            showPrimaryText = obj.optBoolean("showPrimaryText", d.showPrimaryText),
            showSecondaryText = obj.optBoolean("showSecondaryText", d.showSecondaryText)
        )
    }

    private fun encode(s: IslandSettings): String {
        val o = JSONObject()
        o.put("isIslandEnabled", s.isIslandEnabled)
        o.put("alwaysOnIdleMode", s.alwaysOnIdleMode)
        o.put("autoHideIdleSeconds", s.autoHideIdleSeconds)
        o.put("lockscreenDisplayEnabled", s.lockscreenDisplayEnabled)
        o.put("lockScreenBehavior", s.lockScreenBehavior.name)
        o.put("hideOnAod", s.hideOnAod)
        o.put("scheduleEnabled", s.scheduleEnabled)
        o.put("scheduleStartHour", s.scheduleStartHour)
        o.put("scheduleEndHour", s.scheduleEndHour)
        o.put("preferMusicPriority", s.preferMusicPriority)
        o.put("bubbleSide", s.bubbleSide.name)
        o.put("multiActivityPillsEnabled", s.multiActivityPillsEnabled)
        o.put("maxVisibleActivities", s.maxVisibleActivities)
        o.put("leftPillSizeDp", s.leftPillSizeDp.toDouble())
        o.put("rightPillSizeDp", s.rightPillSizeDp.toDouble())
        o.put("pillSpacingDp", s.pillSpacingDp.toDouble())
        o.put("pillCornerRadiusDp", s.pillCornerRadiusDp.toDouble())
        o.put("pillAnimationEnabled", s.pillAnimationEnabled)
        o.put("transientBannerSeconds", s.transientBannerSeconds)
        o.put("tapIdleAction", s.tapIdleAction.name)
        o.put("briefClockStyle", s.briefClockStyle.name)
        o.put("briefShowSteps", s.briefShowSteps)
        o.put("briefShortcutPackages", JSONArray(s.briefShortcutPackages))
        o.put("musicEnabled", s.musicEnabled)
        o.put("musicShowLiveEqualizer", s.musicShowLiveEqualizer)
        o.put("equalizerRate", s.equalizerRate.name)
        o.put("musicArtworkGlow", s.musicArtworkGlow)
        o.put("musicVinylArtwork", s.musicVinylArtwork)
        o.put("musicShowLyrics", s.musicShowLyrics)
        o.put("musicOutlineFromArtwork", s.musicOutlineFromArtwork)
        o.put("horizontalSwipeMode", s.horizontalSwipeMode.name)
        o.put("clockTimerAlarmEnabled", s.clockTimerAlarmEnabled)
        o.put("alarmSleepCountdownEnabled", s.alarmSleepCountdownEnabled)
        o.put("batteryEnabled", s.batteryEnabled)
        o.put("batteryChargingBannerOnly", s.batteryChargingBannerOnly)
        o.put("lowBatteryAlertEnabled", s.lowBatteryAlertEnabled)
        o.put("bluetoothEnabled", s.bluetoothEnabled)
        o.put("wifiEnabled", s.wifiEnabled)
        o.put("hotspotEnabled", s.hotspotEnabled)
        o.put("vpnEnabled", s.vpnEnabled)
        o.put("airplaneModeEnabled", s.airplaneModeEnabled)
        o.put("ringerModeEnabled", s.ringerModeEnabled)
        o.put("dndEnabled", s.dndEnabled)
        o.put("adaptiveBrightnessEnabled", s.adaptiveBrightnessEnabled)
        o.put("usbDebugEventsEnabled", s.usbDebugEventsEnabled)
        o.put("flashlightEnabled", s.flashlightEnabled)
        o.put("nfcEnabled", s.nfcEnabled)
        o.put("landscapeBehavior", s.landscapeBehavior.name)
        o.put("landscapeSide", s.landscapeSide.name)
        o.put("landscapeVerticalOffsetDp", s.landscapeVerticalOffsetDp.toDouble())
        o.put("landscapeHorizontalOffsetDp", s.landscapeHorizontalOffsetDp.toDouble())
        o.put("gamingModeEnabled", s.gamingModeEnabled)
        o.put("islandWidthDp", s.islandWidthDp.toDouble())
        o.put("islandHeightDp", s.islandHeightDp.toDouble())
        o.put("extraActiveWidthDp", s.extraActiveWidthDp.toDouble())
        o.put("extraActiveHeightDp", s.extraActiveHeightDp.toDouble())
        o.put("portraitVerticalOffsetDp", s.portraitVerticalOffsetDp.toDouble())
        o.put("portraitHorizontalOffsetDp", s.portraitHorizontalOffsetDp.toDouble())
        o.put("notchFlushTop", s.notchFlushTop)
        o.put("cornerRadiusDp", s.cornerRadiusDp.toDouble())
        o.put("cardRadiusDp", s.cardRadiusDp.toDouble())
        o.put("musicBubble", encodeBubble(s.musicBubble))
        o.put("timerBubble", encodeBubble(s.timerBubble))
        o.put("alarmBubble", encodeBubble(s.alarmBubble))
        o.put("compactBubble", encodeBubble(s.compactBubble))
        o.put("expandedBubble", encodeBubble(s.expandedBubble))
        o.put("secondaryPillBubble", encodeBubble(s.secondaryPillBubble))
        val tvObj = JSONObject()
        s.textVisibilityMap.forEach { (target, vis) -> tvObj.put(target.name, encodeTextVisibility(vis)) }
        o.put("textVisibilityMap", tvObj)
        o.put("capsuleColorArgb", s.capsuleColorArgb)
        o.put("capsuleOpacity", s.capsuleOpacity.toDouble())
        o.put("separateCardColor", s.separateCardColor)
        o.put("cardColorArgb", s.cardColorArgb)
        o.put("textColorArgb", s.textColorArgb)
        o.put("accentColorArgb", s.accentColorArgb)
        o.put("glassMaterialEnabled", s.glassMaterialEnabled)
        o.put("blurOnChangeEnabled", s.blurOnChangeEnabled)
        o.put("shadowEnabled", s.shadowEnabled)
        o.put("borderMode", s.borderMode.name)
        o.put("borderWidthDp", s.borderWidthDp.toDouble())
        o.put("borderTopDp", s.borderTopDp.toDouble())
        o.put("borderRightDp", s.borderRightDp.toDouble())
        o.put("borderBottomDp", s.borderBottomDp.toDouble())
        o.put("borderLeftDp", s.borderLeftDp.toDouble())
        o.put("borderOpacity", s.borderOpacity.toDouble())
        o.put("borderColorArgb", s.borderColorArgb)
        o.put("textScale", s.textScale.toDouble())
        o.put("iconScale", s.iconScale.toDouble())
        o.put("fontStyle", s.fontStyle.name)
        o.put("fontWeightDelta", s.fontWeightDelta)
        o.put("animationEnabled", s.animationEnabled)
        o.put("animationSpeed", s.animationSpeed.toDouble())
        o.put("animationIntensity", s.animationIntensity.toDouble())
        o.put("elasticity", s.elasticity.name)
        o.put("expandStyle", s.expandStyle.name)
        o.put("expandDurationSeconds", s.expandDurationSeconds)
        o.put("shakeAndBellEffects", s.shakeAndBellEffects)
        o.put("hapticsEnabled", s.hapticsEnabled)
        o.put("reduceEffects", s.reduceEffects)
        o.put("calibrationMode", s.calibrationMode)
        o.put("darkTheme", s.darkTheme)
        o.put("autoStartOnBoot", s.autoStartOnBoot)
        o.put("launcherIconHidden", s.launcherIconHidden)
        o.put("tileRecoveryVerified", s.tileRecoveryVerified)
        return o.toString()
    }

    private fun decode(raw: String?): IslandSettings {
        val d = IslandSettings()
        if (raw.isNullOrBlank()) return d
        return runCatching {
            val o = JSONObject(raw)
            val shortcuts = buildList {
                val arr = o.optJSONArray("briefShortcutPackages")
                if (arr != null) {
                    for (i in 0 until arr.length()) add(arr.getString(i))
                }
            }
            val textVisMap = buildMap {
                val tv = o.optJSONObject("textVisibilityMap")
                if (tv != null) {
                    val keys = tv.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        runCatching { IslandTextTarget.valueOf(k) }
                            .getOrNull()?.let { target ->
                                put(target, decodeTextVisibility(tv.optJSONObject(k)))
                            }
                    }
                }
            }
            IslandSettings(
                isIslandEnabled = o.optBoolean("isIslandEnabled", d.isIslandEnabled),
                alwaysOnIdleMode = o.optBoolean("alwaysOnIdleMode", d.alwaysOnIdleMode),
                autoHideIdleSeconds = o.optInt("autoHideIdleSeconds", d.autoHideIdleSeconds),
                lockscreenDisplayEnabled = o.optBoolean("lockscreenDisplayEnabled", d.lockscreenDisplayEnabled),
                lockScreenBehavior = enumOrDefault(o.optString("lockScreenBehavior"), d.lockScreenBehavior),
                hideOnAod = o.optBoolean("hideOnAod", d.hideOnAod),
                scheduleEnabled = o.optBoolean("scheduleEnabled", d.scheduleEnabled),
                scheduleStartHour = o.optInt("scheduleStartHour", d.scheduleStartHour),
                scheduleEndHour = o.optInt("scheduleEndHour", d.scheduleEndHour),
                preferMusicPriority = o.optBoolean("preferMusicPriority", d.preferMusicPriority),
                bubbleSide = enumOrDefault(o.optString("bubbleSide"), d.bubbleSide),
                multiActivityPillsEnabled = o.optBoolean("multiActivityPillsEnabled", d.multiActivityPillsEnabled),
                maxVisibleActivities = o.optInt("maxVisibleActivities", d.maxVisibleActivities).coerceIn(1, 3),
                leftPillSizeDp = o.optDouble("leftPillSizeDp", d.leftPillSizeDp.toDouble()).toFloat(),
                rightPillSizeDp = o.optDouble("rightPillSizeDp", d.rightPillSizeDp.toDouble()).toFloat(),
                pillSpacingDp = o.optDouble("pillSpacingDp", d.pillSpacingDp.toDouble()).toFloat(),
                pillCornerRadiusDp = o.optDouble("pillCornerRadiusDp", d.pillCornerRadiusDp.toDouble()).toFloat(),
                pillAnimationEnabled = o.optBoolean("pillAnimationEnabled", d.pillAnimationEnabled),
                transientBannerSeconds = o.optInt("transientBannerSeconds", d.transientBannerSeconds).coerceIn(3, 20),
                tapIdleAction = enumOrDefault(o.optString("tapIdleAction"), d.tapIdleAction),
                briefClockStyle = enumOrDefault(o.optString("briefClockStyle"), d.briefClockStyle),
                briefShowSteps = o.optBoolean("briefShowSteps", d.briefShowSteps),
                briefShortcutPackages = shortcuts,
                musicEnabled = o.optBoolean("musicEnabled", d.musicEnabled),
                musicShowLiveEqualizer = o.optBoolean("musicShowLiveEqualizer", d.musicShowLiveEqualizer),
                equalizerRate = enumOrDefault(o.optString("equalizerRate"), d.equalizerRate),
                musicArtworkGlow = o.optBoolean("musicArtworkGlow", d.musicArtworkGlow),
                musicVinylArtwork = o.optBoolean("musicVinylArtwork", d.musicVinylArtwork),
                musicShowLyrics = o.optBoolean("musicShowLyrics", d.musicShowLyrics),
                musicOutlineFromArtwork = o.optBoolean("musicOutlineFromArtwork", d.musicOutlineFromArtwork),
                horizontalSwipeMode = enumOrDefault(o.optString("horizontalSwipeMode"), d.horizontalSwipeMode),
                clockTimerAlarmEnabled = o.optBoolean("clockTimerAlarmEnabled", d.clockTimerAlarmEnabled),
                alarmSleepCountdownEnabled = o.optBoolean("alarmSleepCountdownEnabled", d.alarmSleepCountdownEnabled),
                batteryEnabled = o.optBoolean("batteryEnabled", d.batteryEnabled),
                batteryChargingBannerOnly = o.optBoolean("batteryChargingBannerOnly", d.batteryChargingBannerOnly),
                lowBatteryAlertEnabled = o.optBoolean("lowBatteryAlertEnabled", d.lowBatteryAlertEnabled),
                bluetoothEnabled = o.optBoolean("bluetoothEnabled", d.bluetoothEnabled),
                wifiEnabled = o.optBoolean("wifiEnabled", d.wifiEnabled),
                hotspotEnabled = o.optBoolean("hotspotEnabled", d.hotspotEnabled),
                vpnEnabled = o.optBoolean("vpnEnabled", d.vpnEnabled),
                airplaneModeEnabled = o.optBoolean("airplaneModeEnabled", d.airplaneModeEnabled),
                ringerModeEnabled = o.optBoolean("ringerModeEnabled", d.ringerModeEnabled),
                dndEnabled = o.optBoolean("dndEnabled", d.dndEnabled),
                adaptiveBrightnessEnabled = o.optBoolean("adaptiveBrightnessEnabled", d.adaptiveBrightnessEnabled),
                usbDebugEventsEnabled = o.optBoolean("usbDebugEventsEnabled", d.usbDebugEventsEnabled),
                flashlightEnabled = o.optBoolean("flashlightEnabled", d.flashlightEnabled),
                nfcEnabled = o.optBoolean("nfcEnabled", d.nfcEnabled),
                landscapeBehavior = enumOrDefault(o.optString("landscapeBehavior"), d.landscapeBehavior),
                landscapeSide = enumOrDefault(o.optString("landscapeSide"), d.landscapeSide),
                landscapeVerticalOffsetDp = o.optDouble("landscapeVerticalOffsetDp", d.landscapeVerticalOffsetDp.toDouble()).toFloat(),
                landscapeHorizontalOffsetDp = o.optDouble("landscapeHorizontalOffsetDp", d.landscapeHorizontalOffsetDp.toDouble()).toFloat(),
                gamingModeEnabled = o.optBoolean("gamingModeEnabled", d.gamingModeEnabled),
                islandWidthDp = o.optDouble("islandWidthDp", d.islandWidthDp.toDouble()).toFloat(),
                islandHeightDp = o.optDouble("islandHeightDp", d.islandHeightDp.toDouble()).toFloat(),
                extraActiveWidthDp = o.optDouble("extraActiveWidthDp", d.extraActiveWidthDp.toDouble()).toFloat(),
                extraActiveHeightDp = o.optDouble("extraActiveHeightDp", d.extraActiveHeightDp.toDouble()).toFloat(),
                portraitVerticalOffsetDp = o.optDouble("portraitVerticalOffsetDp", d.portraitVerticalOffsetDp.toDouble()).toFloat(),
                portraitHorizontalOffsetDp = o.optDouble("portraitHorizontalOffsetDp", d.portraitHorizontalOffsetDp.toDouble()).toFloat(),
                notchFlushTop = o.optBoolean("notchFlushTop", d.notchFlushTop),
                cornerRadiusDp = o.optDouble("cornerRadiusDp", d.cornerRadiusDp.toDouble()).toFloat(),
                cardRadiusDp = o.optDouble("cardRadiusDp", d.cardRadiusDp.toDouble()).toFloat(),
                musicBubble = decodeBubble(o.optJSONObject("musicBubble"), d.musicBubble),
                timerBubble = decodeBubble(o.optJSONObject("timerBubble"), d.timerBubble),
                alarmBubble = decodeBubble(o.optJSONObject("alarmBubble"), d.alarmBubble),
                compactBubble = decodeBubble(o.optJSONObject("compactBubble"), d.compactBubble),
                expandedBubble = decodeBubble(o.optJSONObject("expandedBubble"), d.expandedBubble),
                secondaryPillBubble = decodeBubble(o.optJSONObject("secondaryPillBubble"), d.secondaryPillBubble),
                textVisibilityMap = textVisMap,
                capsuleColorArgb = o.optLong("capsuleColorArgb", d.capsuleColorArgb),
                capsuleOpacity = o.optDouble("capsuleOpacity", d.capsuleOpacity.toDouble()).toFloat(),
                separateCardColor = o.optBoolean("separateCardColor", d.separateCardColor),
                cardColorArgb = o.optLong("cardColorArgb", d.cardColorArgb),
                textColorArgb = o.optLong("textColorArgb", d.textColorArgb),
                accentColorArgb = o.optLong("accentColorArgb", d.accentColorArgb),
                glassMaterialEnabled = o.optBoolean("glassMaterialEnabled", d.glassMaterialEnabled),
                blurOnChangeEnabled = o.optBoolean("blurOnChangeEnabled", d.blurOnChangeEnabled),
                shadowEnabled = o.optBoolean("shadowEnabled", d.shadowEnabled),
                borderMode = enumOrDefault(o.optString("borderMode"), d.borderMode),
                borderWidthDp = o.optDouble("borderWidthDp", d.borderWidthDp.toDouble()).toFloat(),
                borderTopDp = o.optDouble("borderTopDp", d.borderTopDp.toDouble()).toFloat(),
                borderRightDp = o.optDouble("borderRightDp", d.borderRightDp.toDouble()).toFloat(),
                borderBottomDp = o.optDouble("borderBottomDp", d.borderBottomDp.toDouble()).toFloat(),
                borderLeftDp = o.optDouble("borderLeftDp", d.borderLeftDp.toDouble()).toFloat(),
                borderOpacity = o.optDouble("borderOpacity", d.borderOpacity.toDouble()).toFloat(),
                borderColorArgb = o.optLong("borderColorArgb", d.borderColorArgb),
                textScale = o.optDouble("textScale", d.textScale.toDouble()).toFloat(),
                iconScale = o.optDouble("iconScale", d.iconScale.toDouble()).toFloat(),
                fontStyle = enumOrDefault(o.optString("fontStyle"), d.fontStyle),
                fontWeightDelta = o.optInt("fontWeightDelta", d.fontWeightDelta),
                animationEnabled = o.optBoolean("animationEnabled", d.animationEnabled),
                animationSpeed = o.optDouble("animationSpeed", d.animationSpeed.toDouble()).toFloat(),
                animationIntensity = o.optDouble("animationIntensity", d.animationIntensity.toDouble()).toFloat(),
                elasticity = enumOrDefault(o.optString("elasticity"), d.elasticity),
                expandStyle = enumOrDefault(o.optString("expandStyle"), d.expandStyle),
                expandDurationSeconds = o.optInt("expandDurationSeconds", d.expandDurationSeconds),
                shakeAndBellEffects = o.optBoolean("shakeAndBellEffects", d.shakeAndBellEffects),
                hapticsEnabled = o.optBoolean("hapticsEnabled", d.hapticsEnabled),
                reduceEffects = o.optBoolean("reduceEffects", d.reduceEffects),
                calibrationMode = o.optBoolean("calibrationMode", d.calibrationMode),
                darkTheme = o.optBoolean("darkTheme", d.darkTheme),
                autoStartOnBoot = o.optBoolean("autoStartOnBoot", d.autoStartOnBoot),
                launcherIconHidden = o.optBoolean("launcherIconHidden", d.launcherIconHidden),
                tileRecoveryVerified = o.optBoolean("tileRecoveryVerified", d.tileRecoveryVerified)
            )
        }.getOrDefault(d)
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, fallback: T): T {
        if (name.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(name) }.getOrDefault(fallback)
    }
}