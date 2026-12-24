package dev.nerzouille.koan.engine

import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import mozilla.components.browser.state.selector.findTabOrCustomTab
import mozilla.components.browser.state.store.BrowserStore
import mozilla.components.lib.state.ext.flow

/**
 * [ErrorPages]' side of [InternetCheck]: a site's name wasn't found while there is a network, so is
 * it the site or the network? Main thread only.
 */
internal class NameCheck(
    private val store: BrowserStore,
    private val internet: InternetCheck,
    private val scope: CoroutineScope,
    private val tabs: ErrorTabs,
    private val standIns: StandIns,
    private val load: (id: String, url: String, replace: Boolean) -> Unit,
) {
    /**
     * Tab [id] shows "site not found" for [url]. If another name can't be found either, "can't
     * reach the internet" takes its place, through the stand-in (Koan can't change a page the
     * engine shows, only load one). Nothing waits for the answer.
     */
    fun checkNotFound(id: String, url: String) {
        val page = tabs.shown[id]
        scope.launch {
            val began = SystemClock.elapsedRealtime()
            val kind = ErrorRules.afterCheck(internet.answers(ErrorPageUrl.hostOf(url)))
            errorLog("name not found, checked in ${SystemClock.elapsedRealtime() - began}ms → $kind")
            if (kind == ErrorKind.NotFound) return@launch
            // The error page reaches the tab first, even when the lookup fails at once; and a Try
            // again already on its way is never cut: if it fails too, it gets its own check.
            delay(PAGE_SETTLE_MS)
            store.flow().first { !isLoading(id) }
            delay(LOAD_END_MS)
            if (tabs.shown[id] === page && tabs.isShowing(id) && !isLoading(id)) replaceBy(kind, id, url)
        }
    }

    private fun isLoading(id: String): Boolean = store.state.findTabOrCustomTab(id)?.content?.loading == true

    private fun replaceBy(kind: ErrorKind, id: String, url: String) {
        val private = store.state.findTabOrCustomTab(id)?.content?.private ?: return
        val page = standIns.start(id, url, private, kind)
        tabs.shown[id] = ErrorTabs.Shown(kind, url, SystemClock.elapsedRealtime(), page)
        load(id, page, true)
    }

    /** The same check for a loaded page's failed reload of [url]: the page stays, the toast says which. */
    fun checkReload(url: String) {
        scope.launch {
            tabs.messages.emit(ErrorRules.keepMessage(ErrorRules.afterCheck(internet.answers(ErrorPageUrl.hostOf(url)))))
        }
    }

    private companion object {
        /** The error page reaches its tab before the page that replaces it. */
        const val PAGE_SETTLE_MS = 300L

        /** [ErrorWatch] clears the error state of a load that went well first. */
        const val LOAD_END_MS = 50L
    }
}
