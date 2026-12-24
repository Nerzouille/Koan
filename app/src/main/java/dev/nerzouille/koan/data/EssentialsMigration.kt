package dev.nerzouille.koan.data

import androidx.sqlite.db.SupportSQLiteDatabase
import dev.nerzouille.koan.sync.ZenRoomMapper

/**
 * v8 → v9: essentials stop being per space and become one shared set, the `default` bucket
 * (docs/plans/LOCAL_SPACES_PLAN.md step 1; no space has a container yet, step 0).
 *
 * - Zen essentials were one row per space showing them (`zen:<space>:<tab>`): one row per Zen tab
 *   is kept, with the id a pull now gives it ([ZenRoomMapper.essentialId]); an open card wins, then
 *   the first space. The next pull corrects the set if Zen uses containers. Each rename is
 *   recorded (`tab_renames`) so an open card keeps its session (TabManager.start, [TabRenames]).
 * - Phone essentials: the same url is kept once, the first in space order. A duplicate open on
 *   the phone keeps its card as a normal tab; the others go.
 */
internal object EssentialsMigration {
    /** One essential row as v8 has it (only what the merge needs). */
    data class Row(
        val id: String,
        val zenTabId: String?,
        val spaceUuid: String,
        val url: String,
        val zen: Boolean,
        val order: Int,
        val cardOrder: Int?,
    )

    /** What becomes of each row. */
    sealed interface Change {
        /** Stays an essential of the default set, under [newId], at [order] (phone rows only renumbered). */
        data class Keep(val id: String, val newId: String, val order: Int?) : Change

        /** A duplicate open on the phone: a normal tab at its card's place. */
        data class ToCard(val id: String) : Change

        data class Delete(val id: String) : Change
    }

    fun plan(rows: List<Row>, spaceOrder: Map<String, Int>): List<Change> {
        val place = compareBy<Row>({ spaceOrder[it.spaceUuid] ?: Int.MAX_VALUE }, { it.order }, { it.id })
        val changes = mutableListOf<Change>()

        rows.filter { it.zen && it.zenTabId != null }.groupBy { it.zenTabId!! }.forEach { (tabId, copies) ->
            val sorted = copies.sortedWith(compareBy<Row> { it.cardOrder == null }.then(place))
            changes += Change.Keep(sorted.first().id, ZenRoomMapper.essentialId(TabEntity.DEFAULT_BUCKET, tabId), order = null)
            sorted.drop(1).forEach { changes += Change.Delete(it.id) }
        }
        // A Zen essential without a Zen id can't be matched by a pull: the pull brings it back.
        rows.filter { it.zen && it.zenTabId == null }.forEach { changes += Change.Delete(it.id) }

        val seen = HashSet<String>()
        var next = 0
        rows.filter { !it.zen }.sortedWith(place).forEach { row ->
            changes += when {
                seen.add(row.url) -> Change.Keep(row.id, row.id, order = next++ * ZenRoomMapper.ORDER_STRIDE)
                row.cardOrder != null -> Change.ToCard(row.id)
                else -> Change.Delete(row.id)
            }
        }
        return changes
    }

    fun run(db: SupportSQLiteDatabase) {
        val (rows, spaceOrder) = read(db)
        plan(rows, spaceOrder).forEach { apply(db, it) }
    }

    private fun read(db: SupportSQLiteDatabase): Pair<List<Row>, Map<String, Int>> {
        val spaceOrder = HashMap<String, Int>()
        db.query("SELECT uuid FROM spaces ORDER BY `order`, uuid").use { c ->
            while (c.moveToNext()) spaceOrder[c.getString(0)] = spaceOrder.size
        }
        val rows = ArrayList<Row>()
        db.query("SELECT koanTabId, zenTabId, spaceUuid, url, origin, `order`, cardOrder FROM tabs WHERE essential").use { c ->
            fun text(name: String) = c.getColumnIndexOrThrow(name).let { if (c.isNull(it)) null else c.getString(it) }
            fun number(name: String) = c.getColumnIndexOrThrow(name).let { if (c.isNull(it)) null else c.getInt(it) }
            while (c.moveToNext()) {
                rows += Row(
                    id = text("koanTabId").orEmpty(),
                    zenTabId = text("zenTabId"),
                    spaceUuid = text("spaceUuid").orEmpty(),
                    url = text("url").orEmpty(),
                    zen = text("origin") == TabOrigin.ZEN.name,
                    order = number("order") ?: 0,
                    cardOrder = number("cardOrder"),
                )
            }
        }
        return rows to spaceOrder
    }

    private fun apply(db: SupportSQLiteDatabase, change: Change) {
        when (change) {
            is Change.Keep -> {
                db.execSQL("UPDATE tabs SET essentialBucket = ? WHERE koanTabId = ?", arrayOf<Any>(TabEntity.DEFAULT_BUCKET, change.id))
                change.order?.let { db.execSQL("UPDATE tabs SET `order` = ? WHERE koanTabId = ?", arrayOf<Any>(it, change.id)) }
                if (change.newId != change.id) {
                    db.execSQL("UPDATE tabs SET koanTabId = ? WHERE koanTabId = ?", arrayOf<Any>(change.newId, change.id))
                    // The engine keeps its session under the old id: TabManager moves it on next start.
                    db.execSQL("INSERT OR REPLACE INTO tab_renames (oldId, newId) VALUES (?, ?)", arrayOf<Any>(change.id, change.newId))
                }
            }
            is Change.ToCard -> db.execSQL(
                "UPDATE tabs SET essential = 0, pinned = 0, `order` = cardOrder, cardOrder = NULL WHERE koanTabId = ?",
                arrayOf(change.id),
            )
            is Change.Delete -> db.execSQL("DELETE FROM tabs WHERE koanTabId = ?", arrayOf(change.id))
        }
    }
}
