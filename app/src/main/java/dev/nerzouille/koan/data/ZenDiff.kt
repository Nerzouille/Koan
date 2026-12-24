package dev.nerzouille.koan.data

import dev.nerzouille.koan.sync.ZenRoomMapper
import dev.nerzouille.koan.sync.ZenRows

/** The Room writes one Zen pull needs. Empty = the desktop changed nothing we show. */
data class ZenDiff(
    val spacesToUpsert: List<SpaceEntity> = emptyList(),
    val spacesToDelete: List<SpaceEntity> = emptyList(),
    val tabsToUpsert: List<TabEntity> = emptyList(),
    val tabsToDelete: List<TabEntity> = emptyList(),
    val foldersToUpsert: List<FolderEntity> = emptyList(),
    val foldersToDelete: List<FolderEntity> = emptyList(),
    val splitsToUpsert: List<SplitEntity> = emptyList(),
    val splitsToDelete: List<SplitEntity> = emptyList(),
    /** Phone-only rows that only move in their stack: (koanTabId → order), written alone. */
    val tabOrders: Map<String, Int> = emptyMap(),
    /** The same for pinned tabs' cards: (koanTabId → cardOrder). */
    val cardOrders: Map<String, Int> = emptyMap(),
) {
    val isEmpty: Boolean
        get() = spacesToUpsert.isEmpty() && spacesToDelete.isEmpty() && tabsToUpsert.isEmpty() &&
            tabsToDelete.isEmpty() && foldersToUpsert.isEmpty() && foldersToDelete.isEmpty() &&
            splitsToUpsert.isEmpty() && splitsToDelete.isEmpty() && tabOrders.isEmpty() && cardOrders.isEmpty()

    companion object {
        /**
         * Compares a Zen pull with what Room holds. Only rows that really changed are written, so an
         * unchanged desktop costs no Room emission and the overview never redraws for nothing.
         *
         * Phone state survives a pull: spaces made on the phone stay, in the phone's space order
         * ([spaceOrders]); phone-only tabs keep their page and their place in the stack (see
         * [stackPositions]; they move to the front of the first Zen space if their Zen space
         * disappeared), Zen tabs keep the phone's arrangement until Zen itself reorders them, an
         * essential's card stays in the space it was opened in,
         * opening history / thumbnails stay attached, and a Zen tab closed on the phone stays closed.
         * Phone-side folder collapse is kept. A tab navigated on the phone ([TabEntity.dirty]) keeps
         * its page until Zen itself navigates it, and always while it is open on the phone ([live]).
         */
        fun between(
            pulled: ZenRows,
            spaces: List<SpaceEntity>,
            tabs: List<TabEntity>,
            folders: List<FolderEntity>,
            splits: List<SplitEntity>,
            live: Set<String> = emptySet(),
        ): ZenDiff {
            val pulledSpaceIds = pulled.spaces.mapTo(HashSet()) { it.uuid }
            // Only Zen's own spaces go with Zen; the ones made on the phone stay, except the
            // starting Phone space at first sign-in when nothing was put in it.
            val unusedPhone = spaces.filter { s -> isUnusedPhoneSpace(s, spaces, tabs, folders) }
            val spaceDeletes = spaces.filter { it.zenOrigin && it.uuid !in pulledSpaceIds } + unusedPhone
            val goneSpaceIds = spaceDeletes.mapTo(HashSet()) { it.uuid }
            val currentSpaces = spaces.associateBy { it.uuid }
            val spaceOrder = spaceOrders(spaces - unusedPhone.toSet(), pulled.spaces)
            val pulledSpaces = pulled.spaces.map { it.copy(order = spaceOrder[it.uuid] ?: it.order) }
            val spaceUpserts = pulledSpaces.filter { currentSpaces[it.uuid] != it } +
                spaces.filter { !it.zenOrigin }.mapNotNull { s -> spaceOrder[s.uuid]?.takeIf { it != s.order }?.let { s.copy(order = it) } }

            val currentTabs = tabs.associateBy { it.koanTabId }
            val mergedZen = pulled.tabs.map { new ->
                val old = currentTabs[new.koanTabId] ?: return@map new
                val zenNavigated = old.zenUrl != null && old.zenUrl != new.url
                val keepPhonePage = old.dirty && (!zenNavigated || old.koanTabId in live)
                val page = if (keepPhonePage) new.copy(url = old.url, title = old.title, iconUrl = old.iconUrl, staticIcon = old.staticIcon) else new
                // An essential opens in the current space: its card stays where it was opened.
                val keepSpace = new.essential && old.spaceUuid !in goneSpaceIds
                page.copy(
                    spaceUuid = if (keepSpace) old.spaceUuid else new.spaceUuid,
                    // Stack cards: placed by stackPositions. Drawer rows: Zen moved it → follow
                    // Zen; otherwise keep any phone-side reorder.
                    order = if (old.zenOrder == new.zenOrder || zenPlaced(old) && zenPlaced(new)) old.order else new.order,
                    lastAccessed = old.lastAccessed,
                    thumbnailKey = old.thumbnailKey,
                    dirty = keepPhonePage,
                    closed = old.closed,
                    cardOrder = if (keepSpace || !new.essential) old.cardOrder else null,
                )
            }
            val pulledTabIds = pulled.tabs.mapTo(HashSet()) { it.koanTabId }
            val tabDeletes = tabs.filter { it.origin == TabOrigin.ZEN && it.koanTabId !in pulledTabIds }
            // Phone-only tabs whose Zen space is gone go to the first Zen space.
            val home = pulledSpaces.minByOrNull { it.order }?.uuid
            val moved = if (home == null) emptyMap() else {
                tabs.filter { it.origin == TabOrigin.LOCAL && it.spaceUuid in goneSpaceIds }
                    .associate { it.koanTabId to it.copy(spaceUuid = home) }
            }
            val locals = tabs.filter { it.origin == TabOrigin.LOCAL }.map { moved[it.koanTabId] ?: it }

            val positions = HashMap<String, Int>()
            pulled.spaces.forEach { space ->
                val before = tabs.filter { it.spaceUuid == space.uuid && it.inStack }.sortedWith(compareBy({ it.stackOrder }, { it.koanTabId }))
                val after = (mergedZen + locals).filter { it.spaceUuid == space.uuid && it.inStack }
                stackPositions(before, after)?.let(positions::putAll)
            }
            fun placed(t: TabEntity): TabEntity {
                val p = positions[t.koanTabId] ?: return t
                return if (t.pinned || t.essential) t.copy(cardOrder = p) else t.copy(order = p)
            }
            val tabUpserts = mergedZen.map(::placed).filter { it != currentTabs[it.koanTabId] } + moved.values.map(::placed)
            val tabOrders = HashMap<String, Int>()
            val cardOrders = HashMap<String, Int>()
            locals.filter { it.koanTabId !in moved }.forEach { t ->
                val p = placed(t)
                when {
                    p.cardOrder != t.cardOrder -> cardOrders[t.koanTabId] = p.cardOrder ?: return@forEach
                    p.order != t.order -> tabOrders[t.koanTabId] = p.order
                }
            }

            val currentFolders = folders.associateBy { it.folderId }
            val folderUpserts = pulled.folders.mapNotNull { new ->
                val old = currentFolders[new.folderId]
                val merged = if (old == null) new else new.copy(collapsed = old.collapsed)
                merged.takeIf { it != old }
            }
            val pulledFolderIds = pulled.folders.mapTo(HashSet()) { it.folderId }
            val folderDeletes = folders.filter { it.folderId !in pulledFolderIds }

            val currentSplits = splits.associateBy { it.splitId }
            val splitUpserts = pulled.splits.filter { currentSplits[it.splitId] != it }
            val pulledSplitIds = pulled.splits.mapTo(HashSet()) { it.splitId }
            val splitDeletes = splits.filter { it.splitId !in pulledSplitIds }

            return ZenDiff(
                spacesToUpsert = spaceUpserts,
                // A space only goes once nothing is left in it; with no Zen space at all, keep it.
                spacesToDelete = if (home == null) emptyList() else spaceDeletes,
                tabsToUpsert = tabUpserts,
                tabsToDelete = tabDeletes,
                foldersToUpsert = folderUpserts,
                foldersToDelete = folderDeletes,
                splitsToUpsert = splitUpserts,
                splitsToDelete = splitDeletes,
                tabOrders = tabOrders,
                cardOrders = cardOrders,
            )
        }

        /**
         * Every space's place in the phone's list after a pull: [current] = Room's spaces, [pulled] =
         * Zen's, in Zen's order. Zen's spaces keep the phone's arrangement while Zen's own sequence
         * is unchanged ([SpaceEntity.zenOrder]) and follow Zen once it reorders them; a new Zen space
         * goes right after its predecessor in Zen. A space made on the phone stays right after the
         * Zen space it followed (after any new Zen space landing there too); at first sign-in they
         * come after Zen's. Returns uuid → order for the spaces kept.
         */
        internal fun spaceOrders(current: List<SpaceEntity>, pulled: List<SpaceEntity>): Map<String, Int> {
            val pulledIds = pulled.map { it.uuid }
            val pulledSet = pulledIds.toHashSet()
            val phone = current.sortedWith(compareBy({ it.order }, { it.uuid }))
            val stayed = phone.filter { it.zenOrigin && it.uuid in pulledSet }
            val stayedIds = stayed.mapTo(HashSet()) { it.uuid }
            val zenThen = stayed.sortedWith(compareBy({ it.zenOrder }, { it.uuid })).map { it.uuid }
            val zenNow = pulledIds.filter { it in stayedIds }
            val seq = (if (zenNow == zenThen) stayed.map { it.uuid } else zenNow).toMutableList()
            var prev: String? = null
            pulledIds.forEach { id ->
                if (id !in stayedIds) seq.add(prev?.let { seq.indexOf(it) + 1 } ?: 0, id)
                prev = id
            }

            val anchored = LinkedHashMap<String?, MutableList<String>>()
            var anchor: String? = null
            phone.forEach { s ->
                if (s.uuid in stayedIds) anchor = s.uuid else if (!s.zenOrigin) anchored.getOrPut(anchor) { mutableListOf() } += s.uuid
            }
            val out = mutableListOf<String>()
            var at: String? = null
            seq.forEach { id ->
                if (id in stayedIds) {
                    anchored.remove(at)?.let(out::addAll)
                    at = id
                }
                out += id
            }
            anchored.remove(at)?.let(out::addAll)
            anchored.values.forEach(out::addAll)
            return out.withIndex().associate { (i, id) -> id to i }
        }

        /**
         * The Phone space Koan starts with, still empty at the first sign-in (no Zen space yet): no
         * tab, pin, folder or essential opened in it. It goes, as before local spaces.
         */
        private fun isUnusedPhoneSpace(space: SpaceEntity, spaces: List<SpaceEntity>, tabs: List<TabEntity>, folders: List<FolderEntity>) =
            space.uuid == LocalSpace.UUID && spaces.none { it.zenOrigin } &&
                tabs.none { it.spaceUuid == space.uuid && !it.closed } && folders.none { it.spaceUuid == space.uuid }

        /** A normal Zen tab: Zen decides where it sits in the stack. Other cards are the phone's. */
        private fun zenPlaced(t: TabEntity) = t.origin == TabOrigin.ZEN && !t.pinned && !t.essential

        /**
         * One space's stack after a pull: [before] = its cards as Room has them, in stack order;
         * [after] = its cards once the pull is applied. Returns each card's new position (order, or
         * cardOrder for a pinned tab's card), or null when the current positions still hold.
         *
         * Zen's cards keep the phone's arrangement while Zen's own sequence is unchanged, and follow
         * Zen once it reorders them; a new Zen tab goes right after its predecessor in Zen. Every
         * other card (phone-only tabs, pinned tabs' cards) stays right after the Zen card it
         * followed, after any new Zen tab that lands there too, so the cards opened on the phone
         * never move under the user. Cards new to this space (from a vanished one) go to the front.
         */
        private fun stackPositions(before: List<TabEntity>, after: List<TabEntity>): Map<String, Int>? {
            val afterById = after.associateBy { it.koanTabId }
            val unit = after.associate { it.koanTabId to (it.splitId ?: it.koanTabId) }
            val zenOrder = compareBy<TabEntity>({ it.zenOrder }, { it.koanTabId })
            val stayedRows = before.filter { zenPlaced(it) && afterById[it.koanTabId]?.let(::zenPlaced) == true }
            val stayed = stayedRows.mapTo(HashSet()) { it.koanTabId }
            val byZen = after.filter(::zenPlaced).sortedWith(zenOrder)
            val zenNow = byZen.map { it.koanTabId }.filter { it in stayed }
            val zenThen = stayedRows.sortedWith(zenOrder).map { it.koanTabId }
            val seq = (if (zenNow == zenThen) stayedRows.map { it.koanTabId } else zenNow).toMutableList()
            var prev: String? = null
            byZen.forEach { t ->
                if (t.koanTabId !in stayed) seq.add(prev?.let { seq.indexOf(it) + 1 } ?: 0, t.koanTabId)
                prev = t.koanTabId
            }

            // Every other card, by the Zen card (its split, if any) it followed; null = none.
            val anchored = LinkedHashMap<String?, MutableList<String>>()
            var anchor: String? = null
            before.forEach { t ->
                val now = afterById[t.koanTabId] ?: return@forEach
                if (t.koanTabId in stayed) anchor = unit[t.koanTabId] else if (!zenPlaced(now)) anchored.getOrPut(anchor) { mutableListOf() } += t.koanTabId
            }
            val known = before.mapTo(HashSet()) { it.koanTabId }
            val arriving = after.filter { !zenPlaced(it) && it.koanTabId !in known }.sortedWith(compareBy({ it.stackOrder }, { it.koanTabId }))

            val units = mutableListOf<List<String>>()
            fun phoneCards(key: String?) = anchored.remove(key)?.forEach { units += listOf(it) }
            var current: String? = null
            var i = 0
            while (i < seq.size) {
                val key = unit.getValue(seq[i])
                var end = i + 1
                while (end < seq.size && unit.getValue(seq[end]) == key) end++
                val members = seq.subList(i, end).toList()
                if (members.any { it in stayed }) {
                    phoneCards(current)
                    current = key
                }
                units += members
                i = end
            }
            phoneCards(current)
            anchored.values.forEach { ids -> ids.forEach { units += listOf(it) } }
            arriving.forEach { units += listOf(it.koanTabId) }

            val order = units.flatten()
            // Nothing new and nothing moved: the current positions still hold.
            if (order == before.map { it.koanTabId }.filter { it in afterById }) return null
            val positions = HashMap<String, Int>()
            units.forEachIndexed { index, ids -> ids.forEachIndexed { m, id -> positions[id] = index * ZenRoomMapper.ORDER_STRIDE + m } }
            return positions
        }
    }
}
