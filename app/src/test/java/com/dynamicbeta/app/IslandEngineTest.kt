package com.dynamicbeta.app

import com.dynamicbeta.app.domain.entity.BubbleCategory
import com.dynamicbeta.app.domain.entity.ChargingSource
import com.dynamicbeta.app.domain.entity.IslandOrientation
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.domain.entity.IslandTextTarget
import com.dynamicbeta.app.domain.entity.IslandTextVisibility
import com.dynamicbeta.app.domain.entity.LandscapeBehavior
import com.dynamicbeta.app.domain.entity.TextVisibilityMode
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandActivityType
import com.dynamicbeta.app.island.IslandDisplayMode
import com.dynamicbeta.app.island.IslandEngine
import com.dynamicbeta.app.island.SystemEventKind
import com.dynamicbeta.app.island.icons.ActivityIconResolver
import com.dynamicbeta.app.island.icons.ResolvedActivityIcon
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class IslandEngineTest {

    @Test
    fun defaultStateIsAlwaysIdle() = runTest {
        val settings = MutableStateFlow(IslandSettings())
        val engine = IslandEngine(backgroundScope, settings)
        assertEquals(IslandActivity.Idle, engine.state.value.primaryActivity)
        assertNull(engine.state.value.rightPillActivity)
        assertNull(engine.state.value.leftPillActivity)
        assertEquals(0, engine.state.value.queuedActivityCount)
        assertEquals(IslandDisplayMode.COMPACT, engine.state.value.displayMode)
    }

    @Test
    fun threePillMultitaskingPlacesPrimaryCenterSecondRightThirdLeftAndQueuesOverflow() = runTest {
        val settings = MutableStateFlow(
            IslandSettings(
                multiActivityPillsEnabled = true,
                maxVisibleActivities = 3,
                preferMusicPriority = true
            )
        )
        val engine = IslandEngine(backgroundScope, settings)

        val music = IslandActivity.Music(null, 0xFF24C866.toInt(), "Midnight Drive", "Dynamic Audio", null, null, true, 10_000L, 180_000L, "android.media", "m3p")
        val timer = IslandActivity.Timer("t1", "android.clock", "Jam", "Timer", false, 120_000L, 300_000L, "02:00", false)
        val battery = IslandActivity.Battery(82, true, ChargingSource.AC, false, false, 2000, 18f)
        val bt = IslandActivity.Bluetooth(isEnabled = true, isConnected = true, deviceName = "TWS Pro", isAudioDevice = true, batteryPercent = 90)

        engine.updateActivity(IslandActivityType.MUSIC, music)
        assertEquals(music, engine.state.value.primaryActivity)
        assertNull(engine.state.value.rightPillActivity)
        assertNull(engine.state.value.leftPillActivity)

        engine.updateActivity(IslandActivityType.TIMER, timer)
        assertEquals(music, engine.state.value.primaryActivity)
        assertEquals(timer, engine.state.value.rightPillActivity)
        assertNull(engine.state.value.leftPillActivity)

        engine.updateActivity(IslandActivityType.BATTERY, battery)
        assertEquals(music, engine.state.value.primaryActivity)
        assertEquals(timer, engine.state.value.rightPillActivity)
        assertEquals(battery, engine.state.value.leftPillActivity)
        assertEquals(0, engine.state.value.queuedActivityCount)

        engine.updateActivity(IslandActivityType.BLUETOOTH, bt)
        assertEquals(music, engine.state.value.primaryActivity)
        assertEquals(timer, engine.state.value.rightPillActivity)
        assertEquals(battery, engine.state.value.leftPillActivity)
        assertEquals(1, engine.state.value.queuedActivityCount)
        assertEquals(listOf(bt), engine.queuedActivities())

        engine.openLeftPill()
        assertEquals(battery, engine.state.value.primaryActivity)
        assertEquals(IslandDisplayMode.EXPANDED, engine.state.value.displayMode)

        engine.collapse()
        assertEquals(music, engine.state.value.primaryActivity)
        assertEquals(IslandDisplayMode.COMPACT, engine.state.value.displayMode)

        engine.clearActivity(IslandActivityType.BATTERY)
        assertEquals(bt, engine.state.value.leftPillActivity)
        assertEquals(0, engine.state.value.queuedActivityCount)

        engine.clearActivity(IslandActivityType.BLUETOOTH)
        assertNull(engine.state.value.leftPillActivity)
        assertEquals(timer, engine.state.value.rightPillActivity)
    }

    @Test
    fun transientSystemBannerAutoDismissesCleanlyWithoutDisturbingPrimaryMusic() = runTest {
        val settings = MutableStateFlow(IslandSettings(multiActivityPillsEnabled = true, maxVisibleActivities = 3))
        val engine = IslandEngine(backgroundScope, settings)

        val music = IslandActivity.Music(null, 0xFF24C866.toInt(), "Drive", "Artist", null, null, true, 15_000L, 180_000L, "android.media", "m_tr")
        val wifi = IslandActivity.SystemEvent(SystemEventKind.WIFI_ON, "Wi-Fi Tersambung", "Aktif")

        engine.updateActivity(IslandActivityType.MUSIC, music)
        engine.updateActivity(IslandActivityType.SYSTEM_EVENT, wifi, autoDismissAfterMs = 5_000L)
        assertEquals(music, engine.state.value.primaryActivity)
        assertEquals(wifi, engine.state.value.rightPillActivity)

        advanceTimeBy(5_100L)
        runCurrent()
        assertEquals(music, engine.state.value.primaryActivity)
        assertNull(engine.state.value.rightPillActivity)
    }

    @Test
    fun bubbleShapeSettingsAreIndependentFromAlwaysOnIdleSettings() {
        val base = IslandSettings(
            islandWidthDp = 128f,
            islandHeightDp = 36f,
            cornerRadiusDp = 24f
        )

        val updated = base
            .withBubbleConfig(BubbleCategory.MUSIC, base.musicBubble.copy(widthDp = 240f, heightDp = 46f))
            .withBubbleConfig(BubbleCategory.TIMER, base.timerBubble.copy(widthDp = 216f, cornerRadiusDp = 20f))
            .withBubbleConfig(BubbleCategory.SECONDARY_PILL, base.secondaryPillBubble.copy(widthDp = 44f, heightDp = 42f, cornerRadiusDp = 14f))

        assertEquals(128f, updated.islandWidthDp, 0.001f)
        assertEquals(36f, updated.islandHeightDp, 0.001f)
        assertEquals(24f, updated.cornerRadiusDp, 0.001f)

        assertEquals(240f, updated.bubbleConfigFor(BubbleCategory.MUSIC).widthDp, 0.001f)
        assertEquals(46f, updated.bubbleConfigFor(BubbleCategory.MUSIC).heightDp, 0.001f)
        assertEquals(216f, updated.bubbleConfigFor(BubbleCategory.TIMER).widthDp, 0.001f)
        assertEquals(44f, updated.leftPillSizeDp, 0.001f)
        assertEquals(42f, updated.rightPillSizeDp, 0.001f)
        assertEquals(14f, updated.pillCornerRadiusDp, 0.001f)
        assertNotEquals(updated.musicBubble.widthDp, updated.timerBubble.widthDp)
        assertEquals(base.alarmBubble, updated.alarmBubble)
    }

    @Test
    fun priorityHierarchyAndPreferMusicWorkProperly() = runTest {
        val settings = MutableStateFlow(IslandSettings(preferMusicPriority = false))
        val engine = IslandEngine(backgroundScope, settings)

        val battery = IslandActivity.Battery(88, true, ChargingSource.USB, false, false, 1500, 7.5f)
        val music = IslandActivity.Music(null, 0xFF0A84FF.toInt(), "Song", "Singer", null, null, true, 10_000L, 180_000L, "android.media", "m2")
        val timer = IslandActivity.Timer("t1", "android.clock", "Jam", "Timer", false, 60_000L, 60_000L, "01:00", false)
        val alarm = IslandActivity.Alarm("a1", "android.clock", "Jam", "Alarm", "06:00", null, true, null, null, null)

        engine.updateActivity(IslandActivityType.BATTERY, battery)
        engine.updateActivity(IslandActivityType.MUSIC, music)
        assertEquals(music, engine.state.value.primaryActivity)
        assertEquals(battery, engine.state.value.rightPillActivity)

        engine.updateActivity(IslandActivityType.TIMER, timer)
        assertEquals(timer, engine.state.value.primaryActivity)
        assertEquals(music, engine.state.value.rightPillActivity)
        assertEquals(battery, engine.state.value.leftPillActivity)

        settings.value = settings.value.copy(preferMusicPriority = true)
        runCurrent()
        assertEquals(music, engine.state.value.primaryActivity)
        assertEquals(timer, engine.state.value.rightPillActivity)
        assertEquals(battery, engine.state.value.leftPillActivity)

        engine.updateActivity(IslandActivityType.ALARM, alarm)
        assertEquals(alarm, engine.state.value.primaryActivity)
        assertEquals(IslandDisplayMode.EXPANDED, engine.state.value.displayMode)

        engine.clearActivity(IslandActivityType.ALARM)
        engine.clearActivity(IslandActivityType.TIMER)
        engine.clearActivity(IslandActivityType.MUSIC)
        engine.clearActivity(IslandActivityType.BATTERY)
        assertEquals(IslandActivity.Idle, engine.state.value.primaryActivity)
    }

    @Test
    fun lockscreenUnlockAnimationPlaysEvenWithActiveMusic() = runTest {
        val settings = MutableStateFlow(IslandSettings())
        val engine = IslandEngine(backgroundScope, settings)

        engine.setLockState(locked = true, unlocking = false)
        assertEquals(IslandActivity.Lockscreen(true, false), engine.state.value.primaryActivity)

        val music = IslandActivity.Music(null, 0xFF24C866.toInt(), "Song", "Singer", null, null, true, 5_000L, 120_000L, "android.media", "m_lk")
        engine.updateActivity(IslandActivityType.MUSIC, music)

        engine.setLockState(locked = false, unlocking = true)
        assertEquals(IslandActivity.Lockscreen(false, true), engine.state.value.primaryActivity)

        engine.setLockState(locked = false, unlocking = false)
        assertEquals(music, engine.state.value.primaryActivity)
        assertNotNull(engine.state.value.primaryActivity)
    }

    @Test
    fun gamingModeBlocksAutoExpandAndLandscapeCollapses() = runTest {
        val settings = MutableStateFlow(IslandSettings(gamingModeEnabled = true, landscapeBehavior = LandscapeBehavior.SIDE))
        val engine = IslandEngine(backgroundScope, settings)

        val alarm = IslandActivity.Alarm("a2", "android.clock", "Jam", "Alarm", "07:00", null, true, null, null, null)
        engine.updateActivity(IslandActivityType.ALARM, alarm)
        assertEquals(IslandDisplayMode.COMPACT, engine.state.value.displayMode)

        engine.expand()
        assertEquals(IslandDisplayMode.EXPANDED, engine.state.value.displayMode)

        engine.setOrientation(IslandOrientation.LANDSCAPE)
        runCurrent()
        advanceUntilIdle()
        assertEquals(IslandOrientation.LANDSCAPE, engine.state.value.orientation)
        assertEquals(IslandDisplayMode.COMPACT, engine.state.value.displayMode)
    }

    @Test
    fun textVisibilityPerIslandIsIndependentAndSupportsDefaultHideAllCustom() {
        val base = IslandSettings()
        val updated = base
            .withTextVisibility(IslandTextTarget.MUSIC, IslandTextVisibility(mode = TextVisibilityMode.HIDE_ALL))
            .withTextVisibility(
                IslandTextTarget.TIMER,
                IslandTextVisibility(
                    mode = TextVisibilityMode.CUSTOM,
                    showActivityTitle = true,
                    showRemainingTime = false,
                    showStatusText = true
                )
            )

        val musicVis = updated.textVisibilityFor(IslandTextTarget.MUSIC)
        assertFalse(musicVis.effectiveShow(musicVis.showSongTitle))
        assertFalse(musicVis.effectiveShow(musicVis.showArtistName))
        assertFalse(musicVis.effectiveShow(musicVis.showMusicDuration))

        val timerVis = updated.textVisibilityFor(IslandTextTarget.TIMER)
        assertTrue(timerVis.effectiveShow(timerVis.showActivityTitle))
        assertFalse(timerVis.effectiveShow(timerVis.showRemainingTime))
        assertTrue(timerVis.effectiveShow(timerVis.showStatusText))

        val batVis = updated.textVisibilityFor(IslandTextTarget.BATTERY)
        assertEquals(TextVisibilityMode.DEFAULT, batVis.mode)
        assertTrue(batVis.effectiveShow(batVis.showPrimaryText))
        assertTrue(batVis.effectiveShow(batVis.showSecondaryText))
    }

    @Test
    fun activityIconResolverResolvesDistinctIconsForEverySystemFeatureType() {
        val activities = listOf(
            IslandActivity.Music(null, 0xFF24C866.toInt(), "Song", "Art", null, null, true, 0L, 100L, "android.media", "m1"),
            IslandActivity.Timer("t1", "android.clock", "Jam", "Timer", false, 5000L, 10000L, "00:05", false),
            IslandActivity.Timer("t2", "android.clock", "Jam", "Stopwatch", true, 5000L, null, "00:05", false),
            IslandActivity.Alarm("a1", "android.clock", "Jam", "Alarm", "06:00", null, true, null, null, null),
            IslandActivity.Battery(80, true, ChargingSource.AC, false, false, 2000, 18f),
            IslandActivity.Bluetooth(true, true, "TWS", true, 90),
            IslandActivity.Hotspot(true, "Hotspot Aktif", "Berbagi koneksi aktif"),
            IslandActivity.SystemEvent(SystemEventKind.WIFI_ON, "Wi-Fi", null),
            IslandActivity.SystemEvent(SystemEventKind.HOTSPOT_ON, "Hotspot", null),
            IslandActivity.SystemEvent(SystemEventKind.VPN_ON, "VPN", null),
            IslandActivity.SystemEvent(SystemEventKind.NFC_ON, "NFC", null),
            IslandActivity.Flashlight(true, 1, 1),
            IslandActivity.Lockscreen(true, false)
        )

        val resolved = activities.map { ActivityIconResolver.resolve(it) }
        assertEquals(activities.size, resolved.map { it.cacheKey }.toSet().size)
        assertTrue(resolved.all { it is ResolvedActivityIcon.VectorIcon && it.contentDescription.isNotBlank() })
    }
}