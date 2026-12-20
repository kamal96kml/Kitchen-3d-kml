package com.kamal.kitchen3d.kml.data

/**
 * Undo / redo history shared by the 2D and 3D views (one state, one history).
 * Limit is 50 snapshots per the specification.
 */
class History<T>(private val limit: Int = 50) {
    private val past = ArrayDeque<T>()
    private val future = ArrayDeque<T>()

    val canUndo: Boolean get() = past.isNotEmpty()
    val canRedo: Boolean get() = future.isNotEmpty()
    val pastSize: Int get() = past.size

    /** Call BEFORE applying a change; `current` is the state being replaced. */
    fun push(current: T) {
        past.addLast(current)
        while (past.size > limit) past.removeFirst()
        future.clear()
    }

    fun undo(current: T): T? {
        if (past.isEmpty()) return null
        future.addLast(current)
        return past.removeLast()
    }

    fun redo(current: T): T? {
        if (future.isEmpty()) return null
        past.addLast(current)
        return future.removeLast()
    }

    fun clear() {
        past.clear(); future.clear()
    }
}
