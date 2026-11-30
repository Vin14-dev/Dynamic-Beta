package com.dynamicbeta.app

import com.dynamicbeta.app.core.animation.UniversalAnimationController
import com.dynamicbeta.app.domain.entity.ChargingSource
import com.dynamicbeta.app.domain.entity.Elasticity
import com.dynamicbeta.app.domain.entity.ExpandStyle
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.island.ActivityDisplayPosition
import com.dynamicbeta.app.island.ActivityLifecycleState
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandActivityManager
import com.dynamicbeta.app.island.IslandActivityType
import com.dynamicbeta.app.island.IslandEngine
import com.dynamicbeta.app.island.SystemEventKind
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PersistentThreePillAndAnimationTest {

    @Test
    fun singleActivityRemainsPersistentlyVisibleWithoutMusic() = runTest {
        val settings = MutableStateFlow(IslandSettings(multiActivityPillsEnabled = true, maxVisibleActivities = 3))
        val engine = IslandEngine(backgroundScope, settings)
        val hotspot = IslandActivity.Hotspot(isEnabled = true, title = "Hotspot Aktif", subtitle = "Berbagi koneksi aktif")

        engine.updateActivity(IslandActivityType.HOTSPOT, hotspot)
        assertEquals(hotspot, engine.state.value.primaryActivity)
        assertNull(engine.state.value.rightPillActivity)
        assertNull(engine.state.value.leftPillActivity)

        advanceTimeBy(120_000L)
        runCurrent()

        assertEquals(hotspot, engine.state.value.primaryActivity)
        assertNull(engine.state.value.rightPillActivity)
        assertNull(engine.state.value.leftPillActivity)
    }

    @Test
    fun twoActivitiesWithoutMusicSupportHotspotBluetoothAndFlashlightBluetooth() = runTest {
        val settings = MutableStateFlow(IslandSettings(multiActivityPillsEnabled = true, maxVisibleActivities = 3))
        val engine = IslandEngine(backgroundScope, settings)
        val hotspot = IslandActivity.Hotspot(isEnabled = true)
        val bluetooth = IslandActivity.Bluetooth(isEnabled = true, isConnected = false, deviceName = null, isAudioDevice = false, batteryPercent = null)
        val flashlight = IslandActivity.Flashlight(isOn = true, strengthLevel = 2, maxStrengthLevel = 4)

        engine.updateActivity(IslandActivityType.HOTSPOT, hotspot)
        engine.updateActivity(IslandActivityType.BLUETOOTH, bluetooth)

        assertEquals(hotspot, engine.state.value.primaryActivity)
        assertEquals(bluetooth, engine.state.value.rightPillActivity)
        assertNull(engine.state.value.leftPillActivity)

        advanceTimeBy(60_000L)
        runCurrent()
        assertEquals(hotspot, engine.state.value.primaryActivity)
        assertEquals(bluetooth, engine.state.value.rightPillActivity)

        engine.clearActivity(IslandActivityType.HOTSPOT)
        engine.updateActivity(IslandActivityType.FLASHLIGHT, flashlight)

        assertEquals(flashlight, engine.state.value.primaryActivity)
        assertEquals(bluetooth, engine.state.value.rightPillActivity)
        assertNull(engine.state.value.leftPillActivity)
    }

    @Test
    fun threeActivitiesHotspotBluetoothFlashlightStayPersistentAndSelectiveStopWorks() = runTest {
        val settings = MutableStateFlow(IslandSettings(multiActivityPillsEnabled = true, maxVisibleActivities = 3))
        val engine = IslandEngine(backgroundScope, settings)

        val hotspot = IslandActivity.Hotspot(isEnabled = true)
        val bluetooth = IslandActivity.Bluetooth(isEnabled = true, isConnected = true, deviceName = "Headset", isAudioDevice = true, batteryPercent = 85)
        val flashlight = IslandActivity.Flashlight(isOn = true, strengthLevel = 1, maxStrengthLevel = 1)

        engine.updateActivity(IslandActivityType.HOTSPOT, hotspot)
        engine.updateActivity(IslandActivityType.BLUETOOTH, bluetooth)
        engine.updateActivity(IslandActivityType.FLASHLIGHT, flashlight)

        assertEquals(hotspot, engine.state.value.primaryActivity)
        assertEquals(flashlight, engine.state.value.rightPillActivity)
        assertEquals(bluetooth, engine.state.value.leftPillActivity)
        assertEquals(3, engine.state.value.activeCardCount)

        advanceTimeBy(90_000L)
        runCurrent()

        assertEquals(hotspot, engine.state.value.primaryActivity)
        assertEquals(flashlight, engine.state.value.rightPillActivity)
        assertEquals(bluetooth, engine.state.value.leftPillActivity)

        engine.clearActivity(IslandActivityType.BLUETOOTH)
        assertEquals(hotspot, engine.state.value.primaryActivity)
        assertEquals(flashlight, engine.state.value.rightPillActivity)
        assertNull(engine.state.value.leftPillActivity)
        assertEquals(2, engine.state.value.activeCardCount)

        engine.updateActivity(IslandActivityType.BLUETOOTH, bluetooth)
        assertEquals(3, engine.state.value.activeCardCount)

        engine.clearActivity(IslandActivityType.HOTSPOT)
        assertEquals(flashlight, engine.state.value.primaryActivity)
        assertEquals(bluetooth, engine.state.value.rightPillActivity)
        assertNull(engine.state.value.leftPillActivity)

        engine.updateActivity(IslandActivityType.HOTSPOT, hotspot)
        engine.clearActivity(IslandActivityType.FLASHLIGHT)
        assertEquals(hotspot, engine.state.value.primaryActivity)
        assertEquals(bluetooth, engine.state.value.rightPillActivity)
        assertNull(engine.state.value.leftPillActivity)
    }

    @Test
    fun musicHotspotBluetoothAndTimerStopwatchChargingCombinationsWorkSimultaneously() = runTest {
        val settings = MutableStateFlow(IslandSettings(multiActivityPillsEnabled = true, maxVisibleActivities = 3, preferMusicPriority = true))
        val engine = IslandEngine(backgroundScope, settings)

        val music = IslandActivity.Music(null, 0xFF24C866.toInt(), "Track", "Artist", null, null, true, 12_000L, 200_000L, "com.spotify.music", "sp1")
        val hotspot = IslandActivity.Hotspot(isEnabled = true)
        val bluetooth = IslandActivity.Bluetooth(isEnabled = true, isConnected = true, deviceName = "Buds", isAudioDevice = true, batteryPercent = 95)

        engine.updateActivity(IslandActivityType.MUSIC, music)
        engine.updateActivity(IslandActivityType.HOTSPOT, hotspot)
        engine.updateActivity(IslandActivityType.BLUETOOTH, bluetooth)

        assertEquals(music, engine.state.value.primaryActivity)
        assertEquals(hotspot, engine.state.value.rightPillActivity)
        assertEquals(bluetooth, engine.state.value.leftPillActivity)

        engine.clearActivity(IslandActivityType.MUSIC)
        engine.clearActivity(IslandActivityType.HOTSPOT)
        engine.clearActivity(IslandActivityType.BLUETOOTH)

        val timer = IslandActivity.Timer("timer_1", "android.clock", "Jam", "Timer", false, 180_000L, 300_000L, "03:00", false)
        val stopwatch = IslandActivity.Timer("sw_1", "android.clock", "Jam", "Stopwatch", true, 42_000L, null, "00:42", false)
        val charging = IslandActivity.Battery(76, true, ChargingSource.AC, false, false, 2200, 18.0f)

        engine.updateActivity(IslandActivityType.TIMER, timer)
        engine.updateActivity(IslandActivityType.STOPWATCH, stopwatch)
        engine.updateActivity(IslandActivityType.BATTERY, charging)

        assertEquals(timer, engine.state.value.primaryActivity)
        assertEquals(stopwatch, engine.state.value.rightPillActivity)
        assertEquals(charging, engine.state.value.leftPillActivity)
        assertEquals(3, engine.state.value.activeCardCount)
    }

    @Test
    fun fourPlusActivitiesQueueCleanlyAndPromoteIntoFreedSlots() = runTest {
        val settings = MutableStateFlow(IslandSettings(multiActivityPillsEnabled = true, maxVisibleActivities = 3))
        val engine = IslandEngine(backgroundScope, settings)

        val hotspot = IslandActivity.Hotspot(isEnabled = true)
        val flashlight = IslandActivity.Flashlight(isOn = true, strengthLevel = 1, maxStrengthLevel = 1)
        val bluetooth = IslandActivity.Bluetooth(isEnabled = true, isConnected = true, deviceName = "TWS", isAudioDevice = true, batteryPercent = 80)
        val charging = IslandActivity.Battery(65, true, ChargingSource.USB, false, false, 1500, 7.5f)
        val vpn = IslandActivity.SystemEvent(SystemEventKind.VPN_ON, "VPN Terhubung", "Tunnel aktif", persistent = true)

        engine.updateActivity(IslandActivityType.HOTSPOT, hotspot)
        engine.updateActivity(IslandActivityType.FLASHLIGHT, flashlight)
        engine.updateActivity(IslandActivityType.BLUETOOTH, bluetooth)
        engine.updateActivity(IslandActivityType.BATTERY, charging)
        engine.updateActivity(IslandActivityType.VPN, vpn)

        assertEquals(hotspot, engine.state.value.primaryActivity)
        assertEquals(flashlight, engine.state.value.rightPillActivity)
        assertEquals(charging, engine.state.value.leftPillActivity)
        assertEquals(2, engine.state.value.queuedActivityCount)
        assertEquals(listOf(bluetooth, vpn), engine.queuedActivities())

        val positions = engine.state.value.managedActivities.associate { it.type to it.displayPosition }
        assertEquals(ActivityDisplayPosition.MAIN_CENTER, positions[IslandActivityType.HOTSPOT])
        assertEquals(ActivityDisplayPosition.RIGHT_PILL, positions[IslandActivityType.FLASHLIGHT])
        assertEquals(ActivityDisplayPosition.LEFT_PILL, positions[IslandActivityType.BATTERY])
        assertEquals(ActivityDisplayPosition.QUEUED, positions[IslandActivityType.BLUETOOTH])
        assertEquals(ActivityDisplayPosition.QUEUED, positions[IslandActivityType.VPN])

        engine.clearActivity(IslandActivityType.FLASHLIGHT)
        assertEquals(hotspot, engine.state.value.primaryActivity)
        assertEquals(charging, engine.state.value.rightPillActivity)
        assertEquals(bluetooth, engine.state.value.leftPillActivity)
        assertEquals(1, engine.state.value.queuedActivityCount)

        engine.clearActivity(IslandActivityType.BATTERY)
        assertEquals(hotspot, engine.state.value.primaryActivity)
        assertEquals(bluetooth, engine.state.value.rightPillActivity)
        assertEquals(vpn, engine.state.value.leftPillActivity)
        assertEquals(0, engine.state.value.queuedActivityCount)
    }

    @Test
    fun activityManagerPreventsDuplicatesAndPreservesStartStateAcrossRealtimeUpdates() {
        var now = 1_000L
        val manager = IslandActivityManager(clockProvider = { now })

        val btInitial = IslandActivity.Bluetooth(isEnabled = true, isConnected = false, deviceName = null, isAudioDevice = false, batteryPercent = null)
        val created = manager.upsert(IslandActivityType.BLUETOOTH, btInitial)
        assertEquals("activity_bluetooth", created.activityId)
        assertEquals(ActivityLifecycleState.STARTING, created.startState)
        assertNull(created.stopState)
        assertEquals(1_000L, created.startedAtMs)
        assertEquals(1, created.updateCount)

        now = 4_500L
        val btConnected = IslandActivity.Bluetooth(isEnabled = true, isConnected = true, deviceName = "WH-1000XM5", isAudioDevice = true, batteryPercent = 92)
        val updated = manager.upsert(IslandActivityType.BLUETOOTH, btConnected)
        assertEquals("activity_bluetooth", updated.activityId)
        assertEquals(ActivityLifecycleState.ACTIVE, updated.startState)
        assertEquals(1_000L, updated.startedAtMs)
        assertEquals(4_500L, updated.lastUpdatedAtMs)
        assertEquals(2, updated.updateCount)
        assertEquals("WH-1000XM5", updated.optionalInfo)
        assertEquals(1, manager.activeActivitiesMap().size)

        now = 9_000L
        val stopped = manager.stop(IslandActivityType.BLUETOOTH)
        assertNotNull(stopped)
        assertFalse(stopped!!.isActive)
        assertEquals(ActivityLifecycleState.STOPPED, stopped.stopState)
        assertEquals(9_000L, stopped.stoppedAtMs)
        assertTrue(manager.activeActivitiesMap().isEmpty())
    }

    @Test
    fun universalAnimationControllerRespectsGlobalTimingGuidelinesAndReducedMotion() {
        val standard = UniversalAnimationController.resolveConfigFromValues(
            reducedMotion = false,
            speed = 1.0f,
            intensity = 1.0f,
            expandStyle = ExpandStyle.SPRING,
            elasticity = Elasticity.MEDIUM
        )

        assertFalse(standard.reducedMotion)
        assertTrue(standard.showDurationMs in 350..450)
        assertTrue(standard.expandDurationMs in 300..400)
        assertTrue(standard.collapseDurationMs in 250..350)
        assertTrue(standard.hideDurationMs in 250..350)
        assertTrue(standard.contentTransitionMs in 180..250)
        assertTrue(standard.multiPillRepositionMs in 300..400)

        val reduced = UniversalAnimationController.resolveConfigFromValues(
            reducedMotion = true,
            speed = 1.0f,
            intensity = 1.0f,
            expandStyle = ExpandStyle.SPRING,
            elasticity = Elasticity.MEDIUM
        )
        assertTrue(reduced.reducedMotion)
        assertEquals(1, reduced.showDurationMs)
        assertEquals(1, reduced.expandDurationMs)
        assertEquals(1, reduced.collapseDurationMs)
        assertEquals(1, reduced.hideDurationMs)
        assertEquals(1, reduced.contentTransitionMs)
        assertEquals(1, reduced.multiPillRepositionMs)
    }
}
