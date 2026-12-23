package dev.nerzouille.koan.engine

import mozilla.components.browser.state.action.TabListAction
import mozilla.components.browser.state.selector.findTab
import mozilla.components.browser.state.state.createTab
import mozilla.components.browser.state.store.BrowserStore

/**
 * Engine tabs whose Room id changed in a migration ([dev.nerzouille.koan.data.TabRenameEntity]):
 * each restored tab is re-added under its new id with its saved session (back history, scroll),
 * and the old one removed. Runs once at start, before the engine tabs are matched to Room rows.
 */
internal object TabRenames {
    fun apply(store: BrowserStore, renames: Map<String, String>, private: Boolean) {
        renames.forEach { (oldId, newId) ->
            val old = store.state.findTab(oldId) ?: return@forEach
            if (store.state.findTab(newId) == null) {
                val tab = createTab(
                    url = old.content.url, id = newId, title = old.content.title, private = private,
                    engineSessionState = old.engineState.engineSessionState, lastAccess = old.lastAccess,
                )
                store.dispatch(TabListAction.AddTabAction(tab, select = store.state.selectedTabId == oldId))
            }
            store.dispatch(TabListAction.RemoveTabAction(oldId, selectParentIfExists = false))
        }
    }
}
