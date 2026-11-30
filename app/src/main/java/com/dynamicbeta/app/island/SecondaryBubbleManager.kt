package com.dynamicbeta.app.island

import com.dynamicbeta.app.domain.entity.IslandSettings

class SecondaryBubbleManager {

    data class SidePillSelection(
        val rightPill: IslandActivity?,
        val leftPill: IslandActivity?,
        val overflowActivities: List<IslandActivity>
    ) {
        val overflowCount: Int get() = overflowActivities.size
    }

    fun selectSidePills(
        orderedActivities: List<IslandActivity>,
        primary: IslandActivity,
        settings: IslandSettings
    ): SidePillSelection {
        val maxSidePills = when {
            settings.maxVisibleActivities <= 1 -> 0
            !settings.multiActivityPillsEnabled -> 1
            else -> (settings.maxVisibleActivities - 1).coerceIn(0, 2)
        }

        val seenIds = HashSet<String>()
        seenIds.add(primary.activityId)

        val pool = ArrayList<IslandActivity>()
        for (candidate in orderedActivities) {
            if (candidate is IslandActivity.Idle || candidate is IslandActivity.Lockscreen) continue
            if (!seenIds.add(candidate.activityId)) continue
            pool.add(candidate)
        }

        val rightPill = if (maxSidePills >= 1) pool.getOrNull(0) else null
        val leftPill = if (maxSidePills >= 2) pool.getOrNull(1) else null
        val visibleSideCount = listOfNotNull(rightPill, leftPill).size
        val overflow = if (pool.size > visibleSideCount) pool.drop(visibleSideCount) else emptyList()

        return SidePillSelection(
            rightPill = rightPill,
            leftPill = leftPill,
            overflowActivities = overflow
        )
    }
}