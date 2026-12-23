package dev.nerzouille.koan.ui.root

import dev.nerzouille.koan.data.PinnedEntry
import dev.nerzouille.koan.data.SpaceWithTabs
import dev.nerzouille.koan.data.SpacesRepository
import dev.nerzouille.koan.data.TabEntity
import dev.nerzouille.koan.engine.TabManager
import dev.nerzouille.koan.ui.kit.Toast
import dev.nerzouille.koan.ui.kit.ToastState
import dev.nerzouille.koan.ui.landscape.SidebarTabActions
import dev.nerzouille.koan.ui.landscape.TabAction
import dev.nerzouille.koan.ui.landscape.tabActions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * What a held tab in the landscape sidebar does (KoanRoot): pin, Essentials, close, new order. All of
 * it is the phone's own; nothing is ever written to Zen (which of it a Zen tab gets: [tabActions]).
 */
internal class SidebarTabs(
    private val repo: SpacesRepository,
    private val tabs: () -> TabManager,
    private val scope: CoroutineScope,
    private val toasts: ToastState,
    /** The space the sidebar shows. */
    private val space: () -> SpaceWithTabs?,
    private val activeId: () -> String?,
    private val private: () -> Boolean,
    private val open: (TabEntity) -> Unit,
    private val closeCurrent: () -> Unit,
    /** Tabs closed a moment ago, never opened again meanwhile. */
    private val gone: MutableSet<String>,
) {
    fun actions() = SidebarTabActions(
        of = { card -> tabActions(rows(card.id), private(), essential = space()?.essentials.orEmpty().any { it.url == card.url }) },
        run = { card, action -> run(card.id, action) },
        // Private tabs have no stored order.
        onReorderTabs = if (private()) null else ::reorderTabs,
        onReorderPins = if (private()) null else ::reorderPins,
    )

    /** The tabs of a card, or of a pinned row. */
    private fun rows(id: String): List<TabEntity> {
        val s = space() ?: return emptyList()
        return s.stack.firstOrNull { it.id == id }?.tabs ?: listOfNotNull(s.pinnedTabs.firstOrNull { it.koanTabId == id })
    }

    private fun run(id: String, action: TabAction) {
        val rows = rows(id)
        val tab = rows.firstOrNull() ?: return
        when (action) {
            TabAction.Pin -> change(tab, "Pinned") { repo.pins.pin(tab) }
            TabAction.Unpin -> change(tab, "Unpinned") { repo.pins.unpin(tab) }
            TabAction.AddEssential -> {
                repo.essentials.add(tab, tab.url, tab.title, space()?.space)
                toasts.show(Toast("Added to Essentials"))
            }
            TabAction.Close -> close(id, rows)
        }
    }

    /** A Zen tab's change is a phone copy of it: the page shown, or loaded behind, goes over to the copy. */
    private fun change(tab: TabEntity, said: String, edit: suspend () -> String) = scope.launch {
        val now = edit()
        if (now != tab.koanTabId) handOver(tab.koanTabId, now)
        toasts.show(
            Toast(said, "Undo") {
                scope.launch {
                    repo.pins.undo(tab, now)
                    if (now != tab.koanTabId && activeId() == now) open(tab)
                }
            },
        )
    }

    private suspend fun handOver(old: String, now: String) {
        if (activeId() == old) repo.pins.row(now)?.let(open)
        if (old in tabs().liveIds()) tabs().close(listOf(old), emptyList())
    }

    /** Undo puts it back where it was; it isn't opened, unlike a closed current tab. */
    private fun close(id: String, rows: List<TabEntity>) {
        if (rows.any { it.koanTabId == activeId() }) return closeCurrent()
        val tab = rows.singleOrNull()
        if (tab == null || tab.pinned || tab.essential) {
            tabs().close(rows.map { it.koanTabId }, rows)
            return
        }
        gone += id
        scope.launch {
            val closed = tabs().closeForUndo(id) ?: return@launch
            toasts.show(
                Toast("Tab closed", "Undo") {
                    scope.launch {
                        tabs().reopen(closed)
                        gone -= id
                    }
                },
            )
        }
    }

    private fun reorderTabs(ids: List<String>) {
        val stack = space()?.stack ?: return
        repo.reorderStack(inNewOrder(stack, ids) { it.id })
    }

    private fun reorderPins(ids: List<String>) {
        val pins = space()?.pinned ?: return
        scope.launch { repo.pins.reorder(inNewOrder(pins, ids) { (it as? PinnedEntry.Tab)?.tab?.koanTabId.orEmpty() }) }
    }
}

/** [all] with the items [ids] names in that order, in the places they had; the others don't move. */
internal fun <T> inNewOrder(all: List<T>, ids: List<String>, id: (T) -> String): List<T> {
    val byId = all.associateBy(id)
    val next = ids.mapNotNull { byId[it] }.iterator()
    val moving = ids.toSet()
    return all.map { if (id(it) in moving && next.hasNext()) next.next() else it }
}
