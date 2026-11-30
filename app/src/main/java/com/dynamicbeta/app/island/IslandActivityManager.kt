package com.dynamicbeta.app.island

enum class ActivityDisplayPosition {
    MAIN_CENTER,
    RIGHT_PILL,
    LEFT_PILL,
    QUEUED,
    HIDDEN
}

enum class ActivityLifecycleState {
    STARTING,
    ACTIVE,
    STOPPED
}

data class ManagedActivityEntry(
    val activityId: String,
    val type: IslandActivityType,
    val activity: IslandActivity,
    val isActive: Boolean,
    val displayPosition: ActivityDisplayPosition,
    val optionalInfo: String?,
    val startState: ActivityLifecycleState,
    val stopState: ActivityLifecycleState?,
    val startedAtMs: Long,
    val lastUpdatedAtMs: Long,
    val stoppedAtMs: Long? = null,
    val updateCount: Int = 1
)

class IslandActivityManager(
    private val clockProvider: () -> Long = { System.currentTimeMillis() }
) {
    private val activeMap = LinkedHashMap<IslandActivityType, ManagedActivityEntry>()
    private val recentStopped = ArrayDeque<ManagedActivityEntry>(8)

    @Synchronized
    fun upsert(type: IslandActivityType, activity: IslandActivity): ManagedActivityEntry {
        val now = clockProvider()
        val canonicalId = activity.activityId

        val duplicateType = activeMap.entries.firstOrNull { (k, v) ->
            k != type && v.activityId == canonicalId
        }?.key
        if (duplicateType != null) {
            activeMap.remove(duplicateType)
        }

        val existing = activeMap[type]
        val nextEntry = if (existing != null && existing.activityId == canonicalId) {
            existing.copy(
                activity = activity,
                isActive = true,
                optionalInfo = activity.optionalInfo,
                startState = ActivityLifecycleState.ACTIVE,
                stopState = null,
                lastUpdatedAtMs = now,
                stoppedAtMs = null,
                updateCount = existing.updateCount + 1
            )
        } else {
            ManagedActivityEntry(
                activityId = canonicalId,
                type = type,
                activity = activity,
                isActive = true,
                displayPosition = ActivityDisplayPosition.QUEUED,
                optionalInfo = activity.optionalInfo,
                startState = ActivityLifecycleState.STARTING,
                stopState = null,
                startedAtMs = now,
                lastUpdatedAtMs = now,
                stoppedAtMs = null,
                updateCount = 1
            )
        }

        activeMap[type] = nextEntry
        return nextEntry
    }

    @Synchronized
    fun stop(type: IslandActivityType): ManagedActivityEntry? {
        val removed = activeMap.remove(type) ?: return null
        val now = clockProvider()
        val stopped = removed.copy(
            isActive = false,
            displayPosition = ActivityDisplayPosition.HIDDEN,
            stopState = ActivityLifecycleState.STOPPED,
            lastUpdatedAtMs = now,
            stoppedAtMs = now
        )
        while (recentStopped.size >= 8) {
            recentStopped.removeFirst()
        }
        recentStopped.addLast(stopped)
        return stopped
    }

    @Synchronized
    fun activeActivitiesMap(): Map<IslandActivityType, IslandActivity> {
        val out = LinkedHashMap<IslandActivityType, IslandActivity>(activeMap.size)
        for ((type, entry) in activeMap) {
            if (entry.isActive) {
                out[type] = entry.activity
            }
        }
        return out
    }

    @Synchronized
    fun applyDisplayPositions(
        primary: IslandActivity,
        rightPill: IslandActivity?,
        leftPill: IslandActivity?,
        overflow: List<IslandActivity>
    ): List<ManagedActivityEntry> {
        val overflowIds = overflow.map { it.activityId }.toHashSet()
        val updatedList = ArrayList<ManagedActivityEntry>(activeMap.size)

        for ((type, entry) in activeMap) {
            val pos = when {
                entry.activityId == primary.activityId -> ActivityDisplayPosition.MAIN_CENTER
                rightPill != null && entry.activityId == rightPill.activityId -> ActivityDisplayPosition.RIGHT_PILL
                leftPill != null && entry.activityId == leftPill.activityId -> ActivityDisplayPosition.LEFT_PILL
                entry.activityId in overflowIds -> ActivityDisplayPosition.QUEUED
                else -> ActivityDisplayPosition.HIDDEN
            }
            val settledStart = if (entry.updateCount > 1) ActivityLifecycleState.ACTIVE else entry.startState
            val next = entry.copy(
                displayPosition = pos,
                startState = settledStart
            )
            activeMap[type] = next
            updatedList.add(next)
        }
        return updatedList
    }

    @Synchronized
    fun getEntry(type: IslandActivityType): ManagedActivityEntry? = activeMap[type]

    @Synchronized
    fun recentStoppedEntries(): List<ManagedActivityEntry> = recentStopped.toList()

    @Synchronized
    fun clearAll() {
        activeMap.clear()
        recentStopped.clear()
    }
}