package dev.nerzouille.koan.data

import java.util.UUID

/**
 * Pins and moves between spaces. Zen's own rows are never changed in place where Zen would undo
 * it: a Zen tab that is pinned, unpinned or moved becomes a phone copy and the Zen one is hidden
 * (docs/plans/LOCAL_SPACES_PLAN.md). Each returns the id of the row that now holds the tab.
 */
class PinEdits(private val dao: KoanDao) {
    /**
     * [tab] becomes a pin at the end of its space's drawer list, keeping its card. A Zen tab gets a
     * pinned phone copy and is hidden. Returns the pinned row's id.
     */
    suspend fun pin(tab: TabEntity): String {
        val order = dao.maxPinnedOrder(tab.spaceUuid) + STRIDE
        val card = if (tab.inStack) tab.stackOrder else null
        val pinned = phoneRow(tab).copy(
            pinned = true, essential = false, essentialBucket = null, folderId = null, splitId = null, order = order, cardOrder = card,
        )
        replace(tab, pinned)
        return pinned.koanTabId
    }

    /** A pin goes back to being a normal tab, at its card's place or the front of the stack. */
    suspend fun unpin(tab: TabEntity): String {
        if (!tab.pinned || tab.essential) return tab.koanTabId
        val order = tab.cardOrder ?: (dao.maxStackOrder(tab.spaceUuid) + 1)
        val normal = phoneRow(tab).copy(pinned = false, folderId = null, splitId = null, order = order, cardOrder = null)
        replace(tab, normal)
        return normal.koanTabId
    }

    suspend fun row(id: String): TabEntity? = dao.tab(id)

    /** Undo of [pin] or [unpin]: [before] as it was, the phone copy [now] made from one of Zen's gone. */
    suspend fun undo(before: TabEntity, now: String) {
        dao.upsertTabs(listOf(before))
        if (now != before.koanTabId) dao.deleteLocal(listOf(now))
    }

    /** [entries] = the space's top-level drawer rows (loose pins and root folders) in their new order. */
    suspend fun reorder(entries: List<PinnedEntry>) = entries.forEachIndexed { i, e ->
        when (e) {
            is PinnedEntry.Tab -> dao.setTabOrder(e.tab.koanTabId, i * STRIDE)
            is PinnedEntry.Folder -> dao.setFolderOrder(e.folder.folderId, i * STRIDE)
        }
    }

    /**
     * [tab] moves to [spaceUuid]: a normal tab lands at the front of its stack, a pin at the end of
     * its drawer list (its card at the front). A Zen tab moves as a phone copy. Essentials don't
     * belong to a space and don't move. Returns the moved row's id.
     */
    suspend fun move(tab: TabEntity, spaceUuid: String): String {
        if (tab.essential || tab.spaceUuid == spaceUuid) return tab.koanTabId
        val front = dao.maxStackOrder(spaceUuid) + 1
        val base = phoneRow(tab).copy(spaceUuid = spaceUuid, folderId = null, splitId = null)
        val moved = if (tab.pinned) {
            base.copy(order = dao.maxPinnedOrder(spaceUuid) + STRIDE, cardOrder = if (tab.inStack) front else null)
        } else {
            base.copy(order = front, cardOrder = null)
        }
        replace(tab, moved)
        return moved.koanTabId
    }

    /**
     * The row a change writes: a phone tab itself (given a Zen-format id if it has none), or for a
     * Zen tab a phone copy with a new id; [replace] then hides the Zen one.
     */
    private fun phoneRow(tab: TabEntity): TabEntity = if (tab.origin == TabOrigin.LOCAL) {
        tab.copy(zenTabId = tab.zenTabId ?: TabEntity.newZenTabId())
    } else {
        tab.copy(
            koanTabId = UUID.randomUUID().toString(), zenTabId = TabEntity.newZenTabId(), origin = TabOrigin.LOCAL,
            zenOrder = -1, zenUrl = null, dirty = false, closed = false, thumbnailKey = null,
        )
    }

    private suspend fun replace(old: TabEntity, new: TabEntity) {
        dao.upsertTabs(listOf(new))
        if (new.koanTabId != old.koanTabId) dao.markZenClosed(listOf(old.koanTabId))
    }

    private companion object {
        const val STRIDE = dev.nerzouille.koan.sync.ZenRoomMapper.ORDER_STRIDE
    }
}
