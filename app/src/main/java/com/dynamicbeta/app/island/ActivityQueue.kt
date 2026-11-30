package com.dynamicbeta.app.island

class ActivityQueue(private val maxSize: Int = 16) {

    private val items = ArrayList<IslandActivity>()

    @Synchronized
    fun replaceAll(overflow: List<IslandActivity>) {
        items.clear()
        items.addAll(overflow.take(maxSize))
    }

    @Synchronized
    fun enqueue(activity: IslandActivity) {
        if (items.none { it === activity }) {
            items.add(activity)
            while (items.size > maxSize) {
                items.removeAt(items.lastIndex)
            }
        }
    }

    @Synchronized
    fun peek(): IslandActivity? = items.firstOrNull()

    @Synchronized
    fun peekAll(): List<IslandActivity> = items.toList()

    @Synchronized
    fun poll(): IslandActivity? = if (items.isEmpty()) null else items.removeAt(0)

    @Synchronized
    fun size(): Int = items.size

    @Synchronized
    fun clear() {
        items.clear()
    }
}