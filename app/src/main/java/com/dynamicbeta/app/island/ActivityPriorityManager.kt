package com.dynamicbeta.app.island

import com.dynamicbeta.app.domain.entity.IslandOrientation
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.domain.entity.LandscapeBehavior

class ActivityPriorityManager(
    private val bubbleManager: SecondaryBubbleManager = SecondaryBubbleManager()
) {
    data class Resolution(
        val primary: IslandActivity,
        val rightPill: IslandActivity?,
        val leftPill: IslandActivity?,
        val overflowActivities: List<IslandActivity>,
        val activeCards: List<IslandActivity>
    ) {
        val secondary: IslandActivity? get() = rightPill
        val overflowCount: Int get() = overflowActivities.size
    }

    fun resolve(
        activities: Map<IslandActivityType, IslandActivity>,
        settings: IslandSettings,
        viewingPillSlot: PillSlot,
        swipedIndexOffset: Int
    ): Resolution {
        val lockActivity = activities[IslandActivityType.LOCKSCREEN] as? IslandActivity.Lockscreen
        val ordered = ArrayList<IslandActivity>()
        val seenIds = HashSet<String>()

        fun addUnique(candidate: IslandActivity?) {
            if (candidate == null || candidate is IslandActivity.Idle || candidate is IslandActivity.Lockscreen) return
            if (seenIds.add(candidate.activityId)) {
                ordered.add(candidate)
            }
        }

        if (settings.clockTimerAlarmEnabled) {
            (activities[IslandActivityType.ALARM] as? IslandActivity.Alarm)
                ?.takeIf { it.isRinging }
                ?.let { addUnique(it) }
        }

        val urgent = ordered.firstOrNull { it is IslandActivity.Alarm && it.isRinging }

        if (settings.lockscreenDisplayEnabled &&
            lockActivity != null &&
            lockActivity.isUnlocking &&
            urgent == null
        ) {
            return Resolution(
                primary = lockActivity,
                rightPill = null,
                leftPill = null,
                overflowActivities = emptyList(),
                activeCards = ordered
            )
        }

        val music = if (settings.musicEnabled) {
            activities[IslandActivityType.MUSIC] as? IslandActivity.Music
        } else {
            null
        }

        if (settings.preferMusicPriority && music != null && music.isPlaying) {
            addUnique(music)
        }

        if (settings.clockTimerAlarmEnabled) {
            addUnique(activities[IslandActivityType.TIMER] as? IslandActivity.Timer)
            addUnique(activities[IslandActivityType.STOPWATCH] as? IslandActivity.Timer)
        }

        addUnique(music)

        if (settings.hotspotEnabled) {
            addUnique(activities[IslandActivityType.HOTSPOT])
        }
        if (settings.flashlightEnabled) {
            addUnique(activities[IslandActivityType.FLASHLIGHT] as? IslandActivity.Flashlight)
        }
        if (settings.batteryEnabled) {
            addUnique(activities[IslandActivityType.BATTERY] as? IslandActivity.Battery)
        }
        if (settings.bluetoothEnabled) {
            addUnique(activities[IslandActivityType.BLUETOOTH] as? IslandActivity.Bluetooth)
        }
        if (settings.wifiEnabled) {
            addUnique(activities[IslandActivityType.WIFI])
        }
        if (settings.vpnEnabled) {
            addUnique(activities[IslandActivityType.VPN])
        }
        if (settings.dndEnabled) {
            addUnique(activities[IslandActivityType.DND])
        }
        if (settings.adaptiveBrightnessEnabled) {
            addUnique(activities[IslandActivityType.BRIGHTNESS])
        }

        addUnique(activities[IslandActivityType.SYSTEM_EVENT] as? IslandActivity.SystemEvent)

        if (settings.clockTimerAlarmEnabled && settings.alarmSleepCountdownEnabled) {
            (activities[IslandActivityType.ALARM] as? IslandActivity.Alarm)
                ?.takeIf { !it.isRinging }
                ?.let { addUnique(it) }
        }

        if (ordered.isEmpty()) {
            if (settings.lockscreenDisplayEnabled && lockActivity != null && (lockActivity.isLocked || lockActivity.isUnlocking)) {
                return Resolution(lockActivity, null, null, emptyList(), emptyList())
            }
            return Resolution(IslandActivity.Idle, null, null, emptyList(), emptyList())
        }

        if (urgent != null) {
            val rest = ordered.filter { it.activityId != urgent.activityId }
            return Resolution(
                primary = urgent,
                rightPill = null,
                leftPill = null,
                overflowActivities = rest,
                activeCards = ordered
            )
        }

        val safeIdx = ((swipedIndexOffset % ordered.size) + ordered.size) % ordered.size
        val basePrimary = ordered[safeIdx]
        val baseSides = bubbleManager.selectSidePills(ordered, basePrimary, settings)

        val chosenPrimary = when (viewingPillSlot) {
            PillSlot.RIGHT -> baseSides.rightPill ?: basePrimary
            PillSlot.LEFT -> baseSides.leftPill ?: basePrimary
            PillSlot.NONE -> basePrimary
        }

        val finalSides = if (chosenPrimary.activityId == basePrimary.activityId) {
            baseSides
        } else {
            bubbleManager.selectSidePills(ordered, chosenPrimary, settings)
        }

        return Resolution(
            primary = chosenPrimary,
            rightPill = finalSides.rightPill,
            leftPill = finalSides.leftPill,
            overflowActivities = finalSides.overflowActivities,
            activeCards = ordered
        )
    }

    fun shouldAutoExpand(
        activity: IslandActivity,
        orientation: IslandOrientation,
        settings: IslandSettings
    ): Boolean {
        if (settings.gamingModeEnabled) return false
        if (orientation == IslandOrientation.LANDSCAPE && settings.landscapeBehavior != LandscapeBehavior.CAMERA) {
            return false
        }
        return activity is IslandActivity.Alarm && activity.isRinging
    }
}