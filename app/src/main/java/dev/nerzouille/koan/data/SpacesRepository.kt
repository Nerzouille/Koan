package dev.nerzouille.koan.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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
 * Spaces and tabs as the UI reads them (Room is the source of truth), with the stack's own
 * changes; spaces, pins and Essentials are changed through [edits], [pins] and [essentials].
 * [separateEssentials]: "Separate Essentials per container" (Zen's value when it sends one).
 */
class SpacesRepository(
    private val dao: KoanDao,
    private val scope: CoroutineScope,
    separateEssentials: Flow<Boolean> = flowOf(false),
) {
    private val separate: StateFlow<Boolean> = separateEssentials.stateIn(scope, SharingStarted.Eagerly, false)

    /** Spaces made on the phone: create, edit, delete, reorder. */
    val edits = SpaceEdits(dao)

    /** Pins and moves between spaces. */
    val pins = PinEdits(dao)

    /** Essentials, in their sets. */
    val essentials = EssentialEdits(dao, scope, separate)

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

    fun setFolderCollapsed(folderId: String, collapsed: Boolean) = scope.launch { dao.setFolderCollapsed(folderId, collapsed) }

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
