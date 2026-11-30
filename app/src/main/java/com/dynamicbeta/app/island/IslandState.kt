package com.dynamicbeta.app.island

import com.dynamicbeta.app.domain.entity.IslandOrientation

enum class IslandDisplayMode {
    COMPACT,
    EXPANDED
}

enum class PillSlot {
    NONE,
    RIGHT,
    LEFT
}

data class IslandState(
    val primaryActivity: IslandActivity = IslandActivity.Idle,
    val secondaryActivity: IslandActivity? = null,
    val rightPillActivity: IslandActivity? = null,
    val leftPillActivity: IslandActivity? = null,
    val queuedActivityCount: Int = 0,
    val managedActivities: List<ManagedActivityEntry> = emptyList(),
    val viewingPillSlot: PillSlot = PillSlot.NONE,
    val isViewingSecondary: Boolean = false,
    val isBriefIdleExpanded: Boolean = false,
    val isHiddenByAutoHide: Boolean = false,
    val displayMode: IslandDisplayMode = IslandDisplayMode.COMPACT,
    val orientation: IslandOrientation = IslandOrientation.PORTRAIT,
    val isDeviceLocked: Boolean = false,
    val isGamingActive: Boolean = false,
    val activeCardCount: Int = 0
)