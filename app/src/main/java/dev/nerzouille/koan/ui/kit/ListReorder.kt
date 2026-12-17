package dev.nerzouille.koan.ui.kit

import kotlin.math.roundToInt

/**
 * Long-press-and-drag reordering of a list of same-height rows (Settings › Spaces). The lifted row
 * follows the finger; the rows it passes slide one row the other way; on release it lands on
 * [target]. Pure, so it is unit-tested (ListReorderTest).
 */
object ListReorder {
    /** Where the row lifted at [from] lands after a drag of [dragPx], rows [rowPx] tall, [count] rows. */
    fun target(from: Int, dragPx: Float, rowPx: Float, count: Int): Int {
        if (rowPx <= 0f || count == 0) return from
        return (from + (dragPx / rowPx).roundToInt()).coerceIn(0, count - 1)
    }

    /** How far row [i] slides, in rows, while the row from [from] hovers over [to] (0 for the lifted row). */
    fun shift(i: Int, from: Int, to: Int): Int = when {
        i == from -> 0
        to > from && i in (from + 1)..to -> -1
        to < from && i in to until from -> 1
        else -> 0
    }

    /**
     * What to show after a drop: Room's [stored] list in the dropped order ([pending], ids) until
     * Room has the same order (or other items: one was added or deleted), then Room's own. Null
     * [pending] once Room caught up. Room's half-written orders never show.
     */
    fun <T, K> shown(stored: List<T>, pending: List<K>?, id: (T) -> K): Pair<List<T>, List<K>?> {
        val ids = stored.map(id)
        val holds = pending != null && ids != pending && ids.toSet() == pending.toSet()
        if (!holds) return stored to null
        val byId = stored.associateBy(id)
        return pending.orEmpty().map { byId.getValue(it) } to pending
    }

    /** [items] with the item at [from] moved to [to]. */
    fun <T> moved(items: List<T>, from: Int, to: Int): List<T> {
        if (from == to || from !in items.indices || to !in items.indices) return items
        return items.toMutableList().apply { add(to, removeAt(from)) }
    }
}
