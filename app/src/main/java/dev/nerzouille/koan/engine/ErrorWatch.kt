package dev.nerzouille.koan.engine

import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import mozilla.components.browser.state.selector.findTabOrCustomTab
import mozilla.components.browser.state.state.SessionState
import mozilla.components.browser.state.store.BrowserStore
import mozilla.components.lib.state.ext.flow

/**
 * The background side of [ErrorPages]: the grace wait, the auto-reloads, each tab's loads (which
 * clear its error state), hung loads while offline, and the network coming back. Main thread only.
 */
internal class ErrorWatch(
    private val store: BrowserStore,
    private val net: NetworkWatch,
    private val scope: CoroutineScope,
    private val tabs: ErrorTabs,
    private val standIns: StandIns,
    private val reload: (String) -> Unit,
    private val load: (id: String, url: String, replace: Boolean) -> Unit,
    private val stop: (String) -> Unit,
    private val goBack: (String) -> Unit,
) {
    private var loading = emptyMap<String, Boolean>()
    private var urls = emptyMap<String, String>()

    /** When each tab's load began, for loads that aren't the error page's own. */
    private val started = HashMap<String, Long>()

    fun start() {
        watchLoads()
        watchNetwork()
        watchHungLoads()
    }

    /** A tab's error page during the grace: the load line runs, then the page shows, or one retry. */
    fun wait(id: String, url: String, decision: ErrorDecision.Show) {
        tabs.waiting.value = tabs.waiting.value + id
        scope.launch {
            delay(decision.waitMs)
            tabs.waiting.value = tabs.waiting.value - id
            val still = tabs.shown[id]?.url == url && tabs.isShowing(id)
            val retry = decision.retryAfterWait && net.state.value.online
            if (still && retry && store.state.selectedTabId == id) autoReload(id, "after the grace")
        }
    }

    private fun autoReload(id: String, why: String) {
        tabs.autoReloads[id] = (tabs.autoReloads[id] ?: 0) + 1
        tabs.waiting.value = tabs.waiting.value - id
        errorLog("auto-reload ($why), #${tabs.autoReloads[id]}")
        val own = tabs.shown[id]?.takeIf { it.page != null }
        if (own != null) load(id, own.url, true) else reload(id)
    }

    /**
     * A tab's load that ends without an error since it began (not the error page's own load, which
     * starts right after the error) clears its error state and its auto-reload count. Not on a
     * load's start: the page's own Close tab button starts one.
     */
    private fun watchLoads() = scope.launch {
        store.flow()
            .map { s -> (s.tabs + s.customTabs).associate { it.id to TabLoad.of(it) } }
            .distinctUntilChanged()
            .collect { all ->
                val t = SystemClock.elapsedRealtime()
                all.forEach { (id, state) -> onTab(id, state, t) }
                (loading.keys - all.keys).forEach(::forget)
                loading = all.mapValues { it.value.loading }
                urls = all.mapValues { it.value.url }
            }
    }

    private data class TabLoad(val loading: Boolean, val painted: Boolean, val url: String) {
        companion object {
            fun of(tab: SessionState) = TabLoad(tab.content.loading, tab.content.firstContentfulPaint, tab.content.url)
        }
    }

    private fun onTab(id: String, state: TabLoad, t: Long) {
        val was = loading[id] ?: false
        if (state.url != urls[id] && standIns.onShown(id, state.url)) abandonStandIn(id)
        if (state.loading && !was) {
            tabs.loadStart[id] = t
            tabs.unpainted.remove(id)
            if (tabs.shown[id].let { it == null || t - it.at > OWN_LOAD_MS }) started[id] = t
        }
        if (state.loading && !state.painted) tabs.unpainted += id
        if (!state.loading && was) loadEnded(id, t)
    }

    private fun loadEnded(id: String, t: Long) {
        val start = started.remove(id)
        if (start != null && tabs.shown[id].let { it != null && it.at < start }) tabs.shown.remove(id)
        tabs.reloadingLoaded[id]?.let { (_, at) -> if (t - at > OWN_LOAD_MS) tabs.reloadingLoaded.remove(id) }
        if (tabs.shown[id] == null) tabs.autoReloads.remove(id)
        tabs.loadStart.remove(id)
        tabs.unpainted.remove(id)
    }

    private fun forget(id: String) {
        tabs.forget(id)
        started.remove(id)
        standIns.closed(id)
    }

    /**
     * While Android has no real network, a load that is still waiting after the grace is stopped
     * and the offline page shown by Koan itself ([ErrorRules.stopHungLoad]): a VPN that stays up
     * with nothing under it makes the engine wait ~35 s for its own error. A reload of a loaded
     * page just stops (the page stays).
     */
    private fun watchHungLoads() = scope.launch {
        net.state.map { it.online }.distinctUntilChanged().collectLatest { online ->
            if (online) return@collectLatest
            while (true) {
                delay(HUNG_CHECK_MS)
                val t = SystemClock.elapsedRealtime()
                store.state.let { it.tabs + it.customTabs }.forEach { tab -> stopIfHung(tab, t) }
            }
        }
    }

    private fun stopIfHung(tab: SessionState, t: Long) {
        val id = tab.id
        val c = tab.content
        val start = tabs.loadStart[id]?.takeIf { c.loading } ?: return
        // The address this load asked for (a link, a typed address); a reload asks for none.
        val url = tabs.pending[id]?.takeIf { (_, at) -> at >= start - PENDING_MS }?.first ?: ErrorPageUrl.shown(id, c.url)
        val painted = id in tabs.unpainted && c.firstContentfulPaint
        if (!ErrorRules.stopHungLoad(net.state.value.online, net.sinceChangeMs(), t - start, painted, url)) return
        tabs.loadStart.remove(id)
        if (tabs.reloadingLoaded.remove(id) != null) {
            errorLog("hung reload stopped while offline, the page stays")
            stop(id)
            tabs.messages.tryEmit(ErrorRules.OFFLINE_KEEP)
        } else {
            // Already on the offline page (its Try again went nowhere): in its place, not a second entry.
            val replace = standIns.isOurs(id, c.url)
            val page = standIns.start(id, url, c.private)
            // Recorded before the stop: the stopped load's end must not clear it.
            tabs.shown[id] = ErrorTabs.Shown(ErrorKind.Offline, url, t, page)
            errorLog("hung load stopped while offline after ${t - start}ms → offline page")
            stop(id)
            scope.launch {
                delay(STOP_SETTLE_MS)
                load(id, page, replace)
            }
        }
    }

    /** The network came back, or a tab came up: the selected tab's error page may reload. */
    private fun watchNetwork() = scope.launch {
        var wasOnline = net.state.value.online
        var lastChange = net.state.value.changedAt
        val selected = store.flow().map { it.selectedTabId }.distinctUntilChanged()
        combine(net.state, selected) { n, id -> n to id }.collect { (n, id) ->
            val trigger = when {
                n.online && (!wasOnline || n.changedAt != lastChange) -> AutoReloadTrigger.NetworkBack
                else -> AutoReloadTrigger.TabShown
            }
            wasOnline = n.online
            lastChange = n.changedAt
            val kind = id?.let { tabs.shown[it]?.takeIf { _ -> tabs.isShowing(it) }?.kind }
            if (id != null && ErrorRules.autoReload(trigger, kind, n.online, tabs.autoReloads[id] ?: 0)) {
                delay(ErrorRules.SETTLE_MS)
                if (store.state.selectedTabId == id && net.state.value.online && tabs.isShowing(id)) autoReload(id, trigger.name)
            }
        }
    }

    /**
     * Koan's stand-in got a real response (something listens on the phone's port 4): stop it, go
     * back to the page before, say offline; its content never shows under the failed address.
     */
    private fun abandonStandIn(id: String) {
        errorLog("stand-in got a response: abandoned")
        tabs.shown.remove(id)
        stop(id)
        if (store.state.findTabOrCustomTab(id)?.content?.canGoBack == true) goBack(id) else load(id, "about:blank", true)
        tabs.messages.tryEmit(ErrorRules.OFFLINE_KEEP)
    }

    private companion object {
        /** Load starts this soon after an error are the error page's own. */
        const val OWN_LOAD_MS = 1500L

        /** How often loads are checked while offline. */
        const val HUNG_CHECK_MS = 500L

        /** The stop reaches the engine before the stand-in's load. */
        const val STOP_SETTLE_MS = 300L

        /** A load request this long before its load began still belongs to it. */
        const val PENDING_MS = 1000L
    }
}
