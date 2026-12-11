package dev.nerzouille.koan.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

/** One entry of the drawer's pinned list: a pinned tab, or a folder with its rows. */
sealed interface PinnedEntry {
    data class Tab(val tab: TabEntity) : PinnedEntry

    /**
     * [depth] 0 = top level. Nested folders are flattened one level and indented (docs/SYNC.md).
     * [hidden] = an enclosing folder is collapsed.
     */
    data class Folder(val folder: FolderEntity, val depth: Int, val tabs: List<TabEntity>, val hidden: Boolean = false) : PinnedEntry
}

/** One card of the stack: a tab, or a Zen split view shown as a single card. */
data class StackItem(val id: String, val tabs: List<TabEntity>) {
    val first: TabEntity get() = tabs.first()
    val isSplit: Boolean get() = tabs.size > 1
}

/** A space with its tabs split the way the overview shows them. */
data class SpaceWithTabs(
    val space: SpaceEntity,
    val essentials: List<TabEntity>,
    /** Pinned tabs and folders in Zen sidebar order. */
    val pinned: List<PinnedEntry>,
    /**
     * Normal tabs, plus pinned/essential tabs opened on the phone, oldest first (the most recent sits
     * at the bottom of the stack).
     */
    val stack: List<StackItem>,
) {
    /** Every pinned tab, folders included, in drawer order. */
    val pinnedTabs: List<TabEntity>
        get() = pinned.flatMap { e ->
            when (e) {
                is PinnedEntry.Tab -> listOf(e.tab)
                is PinnedEntry.Folder -> e.tabs
            }
        }
}

/**
 * A space removed on the phone, as it was: [restore][SpacesRepository.restoreSpace] puts the same
 * rows back (same ids), so its pins, Essentials set and container come back too.
 */
data class DeletedSpace(val space: SpaceEntity, val tabs: List<TabEntity>, val folders: List<FolderEntity>)

/**
 * Spaces and tabs as the UI reads and changes them (Room is the source of truth). Zen's own rows
 * are never changed in place where Zen would undo it: a Zen tab that is pinned, unpinned or moved
 * becomes a phone copy and the Zen one is hidden (docs/plans/LOCAL_SPACES_PLAN.md).
 * [separateEssentials]: "Separate Essentials per container" (Zen's value when it sends one).
 */
class SpacesRepository(
    private val dao: KoanDao,
    private val scope: CoroutineScope,
    separateEssentials: Flow<Boolean> = flowOf(false),
) {
    private val separate: StateFlow<Boolean> = separateEssentials.stateIn(scope, SharingStarted.Eagerly, false)

    val spaces: StateFlow<List<SpaceWithTabs>> =
        combine(dao.observeSpaces(), dao.observeTabs(), dao.observeFolders(), separate) { spaces, tabs, folders, separate ->
            val tabsBySpace = tabs.groupBy { it.spaceUuid }
            val foldersBySpace = folders.groupBy { it.spaceUuid }
            spaces.map { space ->
                val own = tabsBySpace[space.uuid].orEmpty().filterNot { it.closed }
                SpaceWithTabs(
                    space = space,
                    essentials = SpaceLayout.essentials(space, tabs, spaces, separate),
                    pinned = SpaceLayout.pinnedEntries(own.filter { it.pinned && !it.essential }, foldersBySpace[space.uuid].orEmpty()),
                    stack = SpaceLayout.stackItems(own.filter { it.inStack }.sortedBy { it.stackOrder }),
                )
            }
        }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    /** No space at all (first run, or everything deleted): one phone space to open tabs in. */
    fun ensureLocalSpace() = scope.launch {
        if (dao.spaces().isEmpty()) dao.upsertSpaces(listOf(LocalSpace.entity()))
    }

    /** Closing a split card closes every member. Zen tabs are hidden, not deleted (TabEntity.closed). */
    fun closeTabs(ids: List<String>) = scope.launch { dao.closeTabs(ids) }

    /**
     * [ordered] = the space's stack cards in their new order; split members stay together. A pinned
     * tab's card moves by its cardOrder: its order is its place in the drawer.
     */
    fun reorderStack(ordered: List<StackItem>) = scope.launch {
        val positions = ordered.flatMapIndexed { i, item -> item.tabs.mapIndexed { m, tab -> tab to i * STRIDE + m } }
        dao.setStackOrders(
            positions.filter { (tab, _) -> !tab.pinned && !tab.essential }.map { (tab, p) -> tab.koanTabId to p },
            positions.filter { (tab, _) -> tab.pinned || tab.essential }.map { (tab, p) -> tab.koanTabId to p },
        )
    }

    // ---- spaces ----

    /** A new space made on the phone, last in the list. Returns its uuid. */
    suspend fun createSpace(name: String, icon: String, gradientColors: List<Long>, containerGuid: String? = null): String {
        val uuid = SpaceEntity.newUuid()
        dao.upsertSpaces(listOf(SpaceEntity(uuid, name, icon, gradientColors, containerGuid, order = dao.maxSpaceOrder() + 1)))
        return uuid
    }

    /** Name, icon, colours, default container: spaces made on the phone only (Zen's are read-only). */
    suspend fun updateSpace(space: SpaceEntity): Boolean {
        val current = dao.space(space.uuid)?.takeIf { !it.zenOrigin } ?: return false
        dao.upsertSpaces(listOf(space.copy(order = current.order, zenOrigin = false, zenOrder = -1)))
        return true
    }

    /**
     * Removes a space made on the phone with its tabs and folders; null if it's Zen's or the last
     * space. Essentials don't belong to a space: those opened here lose their card and stay.
     */
    suspend fun deleteSpace(uuid: String): DeletedSpace? {
        val all = dao.spaces()
        val space = all.firstOrNull { it.uuid == uuid && !it.zenOrigin }?.takeIf { all.size > 1 } ?: return null
        val other = all.filter { it.uuid != uuid }.minWith(compareBy({ it.order }, { it.uuid }))
        val rows = dao.tabsIn(uuid)
        val (essentials, tabs) = rows.partition { it.essential }
        val folders = dao.foldersIn(uuid)
        dao.deleteSpaceRows(space, tabs, folders, keep = essentials.map { it.copy(spaceUuid = other.uuid, cardOrder = null) })
        return DeletedSpace(space, rows, folders)
    }

    /** Undo of [deleteSpace]: the same space, tabs and folders, same ids and places. */
    suspend fun restoreSpace(deleted: DeletedSpace) = dao.restoreSpaceRows(deleted.space, deleted.tabs, deleted.folders)

    /** [uuids] = every space in its new order (the phone's order, Zen spaces included). */
    suspend fun reorderSpaces(uuids: List<String>) = uuids.forEachIndexed { i, uuid -> dao.setSpaceOrder(uuid, i) }

    // ---- pins, essentials, moves ----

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

    /** [entries] = the space's top-level drawer rows (loose pins and root folders) in their new order. */
    suspend fun reorderPins(entries: List<PinnedEntry>) = entries.forEachIndexed { i, e ->
        when (e) {
            is PinnedEntry.Tab -> dao.setTabOrder(e.tab.koanTabId, i * STRIDE)
            is PinnedEntry.Folder -> dao.setFolderOrder(e.folder.folderId, i * STRIDE)
        }
    }

    /** [ordered] = one set's essentials in their new order (every space showing that set follows). */
    suspend fun reorderEssentials(ordered: List<TabEntity>) = ordered.forEachIndexed { i, t -> dao.setTabOrder(t.koanTabId, i * STRIDE) }

    /**
     * [tab] moves to [spaceUuid]: a normal tab lands at the front of its stack, a pin at the end of
     * its drawer list (its card at the front). A Zen tab moves as a phone copy. Essentials don't
     * belong to a space and don't move. Returns the moved row's id.
     */
    suspend fun moveTab(tab: TabEntity, spaceUuid: String): String {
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
     * The page in [tab] joins the Essentials set of [space] (the current one). A phone tab moves
     * there itself (keeping its card while it is open); a Zen tab gets a phone-only copy, so a
     * sync never undoes it.
     */
    fun addToEssentials(tab: TabEntity, url: String, title: String, space: SpaceEntity? = null) = scope.launch {
        val home = space ?: dao.space(tab.spaceUuid) ?: return@launch
        val bucket = SpaceLayout.bucketFor(home, separate.value)
        val order = dao.maxEssentialOrder(bucket) + STRIDE
        if (tab.origin == TabOrigin.LOCAL) {
            val card = if (tab.inStack) tab.stackOrder else null
            dao.setEssential(tab.koanTabId, true, bucket, order, cardOrder = card, zenTabId = TabEntity.newZenTabId())
        } else {
            val copy = TabEntity(
                UUID.randomUUID().toString(), zenTabId = TabEntity.newZenTabId(), spaceUuid = home.uuid, url = url,
                title = title.ifBlank { url },
                iconUrl = tab.iconUrl, staticIcon = tab.staticIcon, essential = true, essentialBucket = bucket, order = order,
            )
            dao.upsertTabs(listOf(copy))
        }
    }

    /** A phone-only essential goes back to being a normal tab (or goes, if it has no card). */
    fun removeFromEssentials(tab: TabEntity) = scope.launch {
        if (tab.origin != TabOrigin.LOCAL || !tab.essential) return@launch
        val card = tab.cardOrder
        if (card != null) {
            dao.setEssential(tab.koanTabId, essential = false, bucket = null, order = card, cardOrder = null, zenTabId = null)
        } else {
            dao.deleteLocal(listOf(tab.koanTabId))
        }
    }

    fun setFolderCollapsed(folderId: String, collapsed: Boolean) = scope.launch { dao.setFolderCollapsed(folderId, collapsed) }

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

/** How a space's rows become the stack's cards and the drawer's pinned list. */
internal object SpaceLayout {
    /**
     * The essentials [space] shows (the Zen rules, `ZenSpaces.ZenSnapshot.essentialsFor`):
     * - [separate] off: every set merged, the default set first, then the others by key; a url
     *   already shown by an earlier set is left out (the same page saved in two sets).
     * - on: the set of the space's container; a space without one gets the default set plus the
     *   sets no space uses, so their essentials stay reachable.
     */
    fun essentials(space: SpaceEntity, all: List<TabEntity>, spaces: List<SpaceEntity>, separate: Boolean): List<TabEntity> {
        val byBucket = all.filter { it.essential && !it.closed }.groupBy { it.essentialBucket ?: TabEntity.DEFAULT_BUCKET }
        val guid = space.containerGuid?.takeIf { it.isNotEmpty() }
        val keys = when {
            !separate -> byBucket.keys.sortedWith(compareBy({ it != TabEntity.DEFAULT_BUCKET }, { it }))
            guid != null -> listOf(guid)
            else -> {
                val used = spaces.mapNotNullTo(HashSet()) { s -> s.containerGuid?.takeIf { it.isNotEmpty() } }
                listOf(TabEntity.DEFAULT_BUCKET) + byBucket.keys.filter { it != TabEntity.DEFAULT_BUCKET && it !in used }.sorted()
            }
        }
        val shown = HashSet<String>()
        return keys.flatMap { key ->
            val bucket = byBucket[key].orEmpty().sortedWith(compareBy({ it.order }, { it.koanTabId }))
            val fresh = bucket.filter { it.url !in shown }
            bucket.forEach { shown += it.url }
            fresh
        }
    }

    /** The set an essential added from [space] joins. */
    fun bucketFor(space: SpaceEntity, separate: Boolean): String =
        space.containerGuid?.takeIf { separate && it.isNotEmpty() } ?: TabEntity.DEFAULT_BUCKET

    /** Consecutive members of one split become one card; everything else is one card per tab. */
    fun stackItems(tabs: List<TabEntity>): List<StackItem> {
        val items = mutableListOf<StackItem>()
        val splitIndex = HashMap<String, Int>()
        for (tab in tabs) {
            val split = tab.splitId
            if (split == null) {
                items += StackItem(tab.koanTabId, listOf(tab))
                continue
            }
            val at = splitIndex[split]
            if (at == null) {
                splitIndex[split] = items.size
                items += StackItem("split:$split", listOf(tab))
            } else {
                items[at] = items[at].copy(tabs = items[at].tabs + tab)
            }
        }
        return items
    }

    fun pinnedEntries(tabs: List<TabEntity>, folders: List<FolderEntity>): List<PinnedEntry> {
        val byFolder = tabs.filter { it.folderId != null }.groupBy { it.folderId }
        val folderIds = folders.mapTo(HashSet()) { it.folderId }
        val children = folders.filter { it.parentFolderId != null && it.parentFolderId in folderIds }.groupBy { it.parentFolderId }

        fun entries(folder: FolderEntity, depth: Int, hidden: Boolean): List<PinnedEntry> {
            val own = PinnedEntry.Folder(folder, depth.coerceAtMost(1), byFolder[folder.folderId].orEmpty(), hidden)
            val inner = hidden || folder.collapsed
            return listOf(own) + children[folder.folderId].orEmpty().sortedBy { it.order }.flatMap { entries(it, depth + 1, inner) }
        }

        // Top level: loose pinned tabs (and tabs whose folder vanished) and root folders, by order.
        val loose = tabs.filter { it.folderId == null || it.folderId !in folderIds }
            .map { it.order to listOf<PinnedEntry>(PinnedEntry.Tab(it)) }
        val roots = folders.filter { it.parentFolderId == null || it.parentFolderId !in folderIds }
            .map { it.order to entries(it, 0, hidden = false) }
        return (loose + roots).sortedBy { it.first }.flatMap { it.second }
    }
}
