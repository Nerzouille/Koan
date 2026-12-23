package dev.nerzouille.koan.ui.landscape

import dev.nerzouille.koan.data.TabEntity
import dev.nerzouille.koan.data.TabOrigin
import dev.nerzouille.koan.ui.overview.CardModel

/** What a held tab's card offers, in its order. */
enum class TabAction { Pin, Unpin, AddEssential, Close }

/**
 * What can be done with a card ([tabs]: its tabs, several for a split view), nothing that can't:
 * - Everything stays on the phone. Pinning one of Zen's tabs keeps a phone copy and hides Zen's
 *   ([dev.nerzouille.koan.data.PinEdits]), an Essential made from one is a phone copy, closing one hides it.
 * - A Zen pin is Zen's to unpin.
 * - Close on a pin or an Essential puts its page away: only when it is open.
 * - A split view and a private tab only close. [essential]: the page is among the Essentials already.
 */
internal fun tabActions(tabs: List<TabEntity>, private: Boolean, essential: Boolean): List<TabAction> {
    val tab = tabs.singleOrNull()?.takeIf { !private } ?: return listOf(TabAction.Close)
    return buildList {
        if (!tab.pinned && !tab.essential) add(TabAction.Pin)
        if (tab.pinned && tab.origin == TabOrigin.LOCAL) add(TabAction.Unpin)
        if (!tab.essential && !essential && tab.url.isNotEmpty()) add(TabAction.AddEssential)
        if (tab.inStack) add(TabAction.Close)
    }
}

/** What the sidebar's tabs do besides opening. A null order callback: those rows keep their places. */
class SidebarTabActions(
    val of: (CardModel) -> List<TabAction>,
    val run: (CardModel, TabAction) -> Unit,
    /** The space's tabs as the sidebar lists them, in their new order. */
    val onReorderTabs: ((List<String>) -> Unit)?,
    val onReorderPins: ((List<String>) -> Unit)?,
) {
    companion object {
        val None = SidebarTabActions({ emptyList() }, { _, _ -> }, null, null)
    }
}
