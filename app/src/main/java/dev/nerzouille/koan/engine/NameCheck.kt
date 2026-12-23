package dev.nerzouille.koan.engine

import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mozilla.components.browser.state.selector.findTabOrCustomTab
import mozilla.components.browser.state.store.BrowserStore

/**
 * [ErrorPages]' side of [InternetCheck]: a site's name wasn't found on a network that looks fine,
 * so is it the site or the network? Main thread only.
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
     * Tab [id] shows "site not found" for [url], its content still hidden ([ErrorRules.CHECK_WAIT_MS]):
     * if another name can't be found either, "can't reach the internet" takes its place, through the
     * stand-in (Koan can't change a page the engine shows, only load one).
     */
    fun checkNotFound(id: String, url: String) {
        val page = tabs.shown[id]
        val began = SystemClock.elapsedRealtime()
        tabs.waiting.value = tabs.waiting.value + id
        scope.launch {
            val kind = ErrorRules.afterCheck(internet.answers(ErrorPageUrl.hostOf(url)))
            errorLog("name not found, checked in ${SystemClock.elapsedRealtime() - began}ms → $kind")
            if (kind == ErrorKind.NotFound) {
                delay(began + ErrorRules.CHECK_WAIT_MS - SystemClock.elapsedRealtime())
            } else {
                // The error page reaches the tab first, even when the lookup fails at once.
                delay(began + PAGE_SETTLE_MS - SystemClock.elapsedRealtime())
                if (tabs.shown[id] === page && tabs.isShowing(id)) replaceBy(kind, id, url)
            }
            tabs.waiting.value = tabs.waiting.value - id
        }
    }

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
    }
}
