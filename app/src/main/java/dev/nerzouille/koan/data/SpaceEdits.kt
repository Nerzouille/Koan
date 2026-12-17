package dev.nerzouille.koan.data

/**
 * A space removed on the phone, as it was: [SpaceEdits.restore] puts the same rows back (same
 * ids), so its pins, Essentials set and container come back too.
 */
data class DeletedSpace(val space: SpaceEntity, val tabs: List<TabEntity>, val folders: List<FolderEntity>)

/** Spaces made on the phone (docs/plans/LOCAL_SPACES_PLAN.md). Zen's spaces are read-only here. */
class SpaceEdits(private val dao: KoanDao) {
    /** A new space made on the phone, last in the list. Returns its uuid. */
    suspend fun create(
        name: String,
        icon: String,
        gradientColors: List<Long>,
        containerGuid: String? = null,
        theme: String? = null,
    ): String {
        val uuid = SpaceEntity.newUuid()
        dao.upsertSpaces(
            listOf(SpaceEntity(uuid, name, icon, gradientColors, theme, containerGuid, order = dao.maxSpaceOrder() + 1)),
        )
        return uuid
    }

    /** Name, icon, colours, default container: spaces made on the phone only (Zen's are read-only). */
    suspend fun update(space: SpaceEntity): Boolean {
        val current = dao.space(space.uuid)?.takeIf { !it.zenOrigin } ?: return false
        dao.upsertSpaces(listOf(space.copy(order = current.order, zenOrigin = false, zenOrder = -1)))
        return true
    }

    /**
     * Removes a space made on the phone with its tabs and folders; null if it's Zen's or the last
     * space. Essentials don't belong to a space: those opened here lose their card and stay.
     */
    suspend fun delete(uuid: String): DeletedSpace? {
        val all = dao.spaces()
        val space = all.firstOrNull { it.uuid == uuid && !it.zenOrigin }?.takeIf { all.size > 1 } ?: return null
        val other = all.filter { it.uuid != uuid }.minWith(compareBy({ it.order }, { it.uuid }))
        val rows = dao.tabsIn(uuid)
        val (essentials, tabs) = rows.partition { it.essential }
        val folders = dao.foldersIn(uuid)
        dao.deleteSpaceRows(space, tabs, folders, keep = essentials.map { it.copy(spaceUuid = other.uuid, cardOrder = null) })
        return DeletedSpace(space, rows, folders)
    }

    /** Undo of [delete]: the same space, tabs and folders, same ids and places. */
    suspend fun restore(deleted: DeletedSpace) = dao.restoreSpaceRows(deleted.space, deleted.tabs, deleted.folders)

    /** [uuids] = every space in its new order (the phone's order, Zen spaces included). */
    suspend fun reorder(uuids: List<String>) = dao.setSpaceOrders(uuids)
}
