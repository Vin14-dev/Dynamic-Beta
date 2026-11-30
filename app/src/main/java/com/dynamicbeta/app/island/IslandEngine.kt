package com.dynamicbeta.app.island

import com.dynamicbeta.app.domain.entity.IslandOrientation
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.domain.entity.LandscapeBehavior
import com.dynamicbeta.app.domain.entity.TapIdleAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class IslandEngine(
    private val scope: CoroutineScope,
    private val settingsFlow: StateFlow<IslandSettings>,
    private val priorityManager: ActivityPriorityManager = ActivityPriorityManager(),
    val activityManager: IslandActivityManager = IslandActivityManager()
) {
    private val transientJobs = mutableMapOf<IslandActivityType, Job>()
    private val overflowQueue = ActivityQueue()
    private var autoCollapseJob: Job? = null
    private var idleAutoHideJob: Job? = null

    private var viewingPillSlot = PillSlot.NONE
    private var isBriefIdleExpanded = false
    private var isHiddenByAutoHide = false
    private var swipedCardOffset = 0
    private var displayMode = IslandDisplayMode.COMPACT
    private var orientation = IslandOrientation.PORTRAIT
    private var isDeviceLocked = false

    private val _state = MutableStateFlow(IslandState())
    val state: StateFlow<IslandState> = _state.asStateFlow()

    init {
        scope.launch {
            settingsFlow.collect {
                recomputeState()
            }
        }
    }

    fun updateActivity(
        type: IslandActivityType,
        activity: IslandActivity,
        autoDismissAfterMs: Long? = null
    ) {
        transientJobs.remove(type)?.cancel()
        activityManager.upsert(type, activity)
        isHiddenByAutoHide = false
        idleAutoHideJob?.cancel()

        val settings = settingsFlow.value
        if (priorityManager.shouldAutoExpand(activity, orientation, settings)) {
            displayMode = IslandDisplayMode.EXPANDED
            isBriefIdleExpanded = false
            viewingPillSlot = PillSlot.NONE
            autoCollapseJob?.cancel()
            autoCollapseJob = null
        }

        recomputeState()

        if (autoDismissAfterMs != null && autoDismissAfterMs > 0L) {
            transientJobs[type] = scope.launch {
                delay(autoDismissAfterMs)
                clearActivity(type)
            }
        }
    }

    fun clearActivity(type: IslandActivityType) {
        transientJobs.remove(type)?.cancel()
        val wasViewingCleared = when (viewingPillSlot) {
            PillSlot.RIGHT -> _state.value.rightPillActivity?.activityType == type || _state.value.primaryActivity.activityType == type
            PillSlot.LEFT -> _state.value.leftPillActivity?.activityType == type || _state.value.primaryActivity.activityType == type
            PillSlot.NONE -> false
        }
        val removed = activityManager.stop(type) ?: return
        if (wasViewingCleared) {
            viewingPillSlot = PillSlot.NONE
            displayMode = IslandDisplayMode.COMPACT
            autoCollapseJob?.cancel()
            autoCollapseJob = null
        } else if (_state.value.primaryActivity.activityId == removed.activityId && displayMode == IslandDisplayMode.EXPANDED) {
            displayMode = IslandDisplayMode.COMPACT
            autoCollapseJob?.cancel()
            autoCollapseJob = null
        }
        if (swipedCardOffset != 0) swipedCardOffset = 0
        recomputeState()
    }

    fun openSecondaryActivity() {
        openRightPill()
    }

    fun openRightPill() {
        if (_state.value.rightPillActivity == null) return
        openPill(PillSlot.RIGHT)
    }

    fun openLeftPill() {
        if (_state.value.leftPillActivity == null) return
        openPill(PillSlot.LEFT)
    }

    private fun openPill(slot: PillSlot) {
        viewingPillSlot = slot
        isBriefIdleExpanded = false
        displayMode = IslandDisplayMode.EXPANDED
        scheduleAutoCollapse()
        recomputeState()
    }

    fun cycleCard(delta: Int) {
        if (_state.value.activeCardCount <= 1) return
        swipedCardOffset += delta
        viewingPillSlot = PillSlot.NONE
        recomputeState()
    }

    fun setOrientation(newOrientation: IslandOrientation) {
        if (orientation == newOrientation) return
        orientation = newOrientation
        if (newOrientation == IslandOrientation.LANDSCAPE &&
            settingsFlow.value.landscapeBehavior != LandscapeBehavior.CAMERA
        ) {
            displayMode = IslandDisplayMode.COMPACT
            viewingPillSlot = PillSlot.NONE
            isBriefIdleExpanded = false
            autoCollapseJob?.cancel()
        }
        recomputeState()
    }

    fun setLockState(locked: Boolean, unlocking: Boolean) {
        isDeviceLocked = locked
        if (locked) {
            isBriefIdleExpanded = false
            viewingPillSlot = PillSlot.NONE
        }
        if (locked || unlocking) {
            activityManager.upsert(IslandActivityType.LOCKSCREEN, IslandActivity.Lockscreen(locked, unlocking))
        } else {
            activityManager.stop(IslandActivityType.LOCKSCREEN)
        }
        recomputeState()
    }

    fun restoreFromAutoHide() {
        if (!isHiddenByAutoHide) return
        isHiddenByAutoHide = false
        recomputeState()
    }

    fun toggleDisplayMode() {
        val current = _state.value.primaryActivity
        if (current is IslandActivity.Lockscreen) return
        if (current is IslandActivity.Idle) {
            if (settingsFlow.value.tapIdleAction == TapIdleAction.EXPAND_BRIEF) {
                isBriefIdleExpanded = !isBriefIdleExpanded
                displayMode = if (isBriefIdleExpanded) IslandDisplayMode.EXPANDED else IslandDisplayMode.COMPACT
                if (isBriefIdleExpanded) scheduleAutoCollapse() else autoCollapseJob?.cancel()
                recomputeState()
            }
            return
        }
        if (displayMode == IslandDisplayMode.EXPANDED) {
            collapse()
        } else {
            expand()
        }
    }

    fun expand() {
        val current = _state.value.primaryActivity
        if (current is IslandActivity.Idle || current is IslandActivity.Lockscreen) return
        isBriefIdleExpanded = false
        displayMode = IslandDisplayMode.EXPANDED
        scheduleAutoCollapse()
        recomputeState()
    }

    fun collapse() {
        autoCollapseJob?.cancel()
        autoCollapseJob = null
        viewingPillSlot = PillSlot.NONE
        isBriefIdleExpanded = false
        displayMode = IslandDisplayMode.COMPACT
        recomputeState()
    }

    fun keepExpandedAlive() {
        if (displayMode == IslandDisplayMode.EXPANDED) {
            scheduleAutoCollapse()
        }
    }

    fun queuedActivities(): List<IslandActivity> = overflowQueue.peekAll()

    private fun scheduleAutoCollapse() {
        autoCollapseJob?.cancel()
        val settings = settingsFlow.value
        val seconds = settings.expandDurationSeconds.coerceIn(4, 30)
        autoCollapseJob = scope.launch {
            delay(seconds * 1000L)
            val current = _state.value.primaryActivity
            if (!(current is IslandActivity.Alarm && current.isRinging)) {
                viewingPillSlot = PillSlot.NONE
                isBriefIdleExpanded = false
                displayMode = IslandDisplayMode.COMPACT
                recomputeState()
            }
        }
    }

    private fun scheduleIdleAutoHideIfNeeded(isIdle: Boolean, settings: IslandSettings) {
        idleAutoHideJob?.cancel()
        if (!isIdle || isBriefIdleExpanded || settings.autoHideIdleSeconds <= 0) {
            isHiddenByAutoHide = false
            return
        }
        idleAutoHideJob = scope.launch {
            delay(settings.autoHideIdleSeconds * 1000L)
            if (_state.value.primaryActivity is IslandActivity.Idle && !isBriefIdleExpanded) {
                isHiddenByAutoHide = true
                recomputeState()
            }
        }
    }

    private fun recomputeState() {
        val settings = settingsFlow.value
        val activeMap = activityManager.activeActivitiesMap()
        val resolved = priorityManager.resolve(
            activities = activeMap,
            settings = settings,
            viewingPillSlot = viewingPillSlot,
            swipedIndexOffset = swipedCardOffset
        )

        overflowQueue.replaceAll(resolved.overflowActivities)
        val managedSnapshot = activityManager.applyDisplayPositions(
            primary = resolved.primary,
            rightPill = resolved.rightPill,
            leftPill = resolved.leftPill,
            overflow = resolved.overflowActivities
        )

        val isIdle = resolved.primary is IslandActivity.Idle
        if (!isIdle) {
            isBriefIdleExpanded = false
            isHiddenByAutoHide = false
        }
        if (resolved.primary is IslandActivity.Lockscreen) {
            displayMode = IslandDisplayMode.COMPACT
            viewingPillSlot = PillSlot.NONE
            isBriefIdleExpanded = false
            autoCollapseJob?.cancel()
        } else if (isIdle && !isBriefIdleExpanded) {
            displayMode = IslandDisplayMode.COMPACT
            viewingPillSlot = PillSlot.NONE
            autoCollapseJob?.cancel()
        }

        _state.value = IslandState(
            primaryActivity = resolved.primary,
            secondaryActivity = resolved.rightPill,
            rightPillActivity = resolved.rightPill,
            leftPillActivity = resolved.leftPill,
            queuedActivityCount = overflowQueue.size(),
            managedActivities = managedSnapshot,
            viewingPillSlot = viewingPillSlot,
            isViewingSecondary = viewingPillSlot != PillSlot.NONE,
            isBriefIdleExpanded = isBriefIdleExpanded,
            isHiddenByAutoHide = isHiddenByAutoHide,
            displayMode = displayMode,
            orientation = orientation,
            isDeviceLocked = isDeviceLocked,
            isGamingActive = settings.gamingModeEnabled,
            activeCardCount = resolved.activeCards.size
        )

        if (!isHiddenByAutoHide) {
            scheduleIdleAutoHideIfNeeded(isIdle, settings)
        }
    }
}