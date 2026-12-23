package dev.nerzouille.koan.engine

import android.content.SharedPreferences
import android.os.SystemClock
import androidx.core.content.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import mozilla.components.browser.state.selector.findTabOrCustomTab
import mozilla.components.browser.state.state.SessionState
import mozilla.components.browser.state.store.BrowserStore
import mozilla.components.concept.engine.EngineSession
import mozilla.components.concept.engine.request.ErrorType
import mozilla.components.concept.engine.request.RequestInterceptor
import java.security.SecureRandom

/**
 * Koan's own error pages (`assets/errorpages/error.html`), per tab: which tab shows one, the grace
 * wait during a network switch, the reload guard (a loaded page is never replaced by an error) and
 * the auto-reload when the network comes back. Rules in [ErrorRules]; per-tab state in [ErrorTabs];
 * what runs in the background in [ErrorWatch]. Main thread only.
 */
class ErrorPages(
    private val store: BrowserStore,
    private val net: NetworkWatch,
    /** Main-thread scope. */
    scope: CoroutineScope,
    reload: (String) -> Unit,
    /** Loads an address in tab id; replace = in place of the current history entry. */
    private val load: (id: String, url: String, replace: Boolean) -> Unit,
    stop: (String) -> Unit,
    goBack: (String) -> Unit,
    /** Where normal tabs' stand-ins survive a restart (private tabs' never do); null = nowhere. */
    private val prefs: SharedPreferences?,
    internet: InternetCheck = InternetCheck(SystemNameLookup()),
) {
    /** Koan's own stand-in loads, token-checked ([StandIns]). */
    private val standIns = StandIns(newToken = {
        ByteArray(TOKEN_BYTES).also { SecureRandom().nextBytes(it) }.joinToString("") { "%02x".format(it) }
    })
    private val tabs = ErrorTabs(store)
    private val watch = ErrorWatch(store, net, scope, tabs, standIns, reload, load, stop, goBack)
    private val names = NameCheck(store, internet, scope, tabs, standIns, load)

    /** Tabs whose error page waits (grace): Koan's load line keeps going for them. */
    val waiting: StateFlow<Set<String>> = tabs.waiting

    /** Short notes for the toast ("You're offline. The page stays as it is."). */
    val messages: SharedFlow<String> = tabs.messages

    /** The page's Close tab button, for this tab (KoanRoot closes it like Back on its first page). */
    val closeRequests = MutableSharedFlow<String>(extraBufferCapacity = 2)

    private var started = false

    /** Once per process, on the main thread. */
    fun start() {
        if (started) return
        started = true
        standIns.restore(loadStandIns(prefs))
        standIns.onChange = { saveStandIns(prefs, it) }
        ErrorPageUrl.standIns = standIns
        net.start()
        watch.start()
    }

    /** A top-level load of a web address in [session]'s tab (ExternalLinks.onLoadRequest). */
    fun noteLoad(session: EngineSession, uri: String) {
        val id = tabs.tabOf(session)?.id ?: return
        tabs.pending[id] = uri to SystemClock.elapsedRealtime()
    }

    /** The engine's error for [session]'s load of [uri] (RequestInterceptor.onErrorRequest). */
    fun onError(session: EngineSession, type: ErrorType, uri: String?): RequestInterceptor.ErrorResponse? {
        val url = uri ?: return null
        val tab = tabs.tabOf(session)
        // A stand-in address: Koan's own in this tab (its token) → the offline page for the failed
        // address, only if it failed as planned; a site's copy → the usual page, as itself.
        val standInTab = tab?.takeIf { url.startsWith(ErrorPageUrl.STAND_IN_BASE) }
        val outcome = standInTab?.let { standIns.onError(it.id, url, refused = type == ErrorType.ERROR_CONNECTION_REFUSED) }
        return when (outcome) {
            is StandIns.Outcome.Offline -> standInTab?.let { offlineStandIn(it, url, outcome) }
            StandIns.Outcome.Abandon -> {
                errorLog("stand-in failed with $type, not refused: abandoned, the page stays")
                standInTab?.let { tabs.shown.remove(it.id) }
                tabs.messages.tryEmit(ErrorRules.OFFLINE_KEEP)
                null
            }
            StandIns.Outcome.NotOurs, null -> errorPage(tab, type, url)
        }
    }

    private fun offlineStandIn(tab: SessionState, page: String, of: StandIns.Outcome.Offline): RequestInterceptor.ErrorResponse {
        if (tabs.shown[tab.id]?.page != page) {
            tabs.shown[tab.id] = ErrorTabs.Shown(of.kind, of.failed, SystemClock.elapsedRealtime(), page)
        }
        errorLog("${of.kind} page through the stand-in")
        return RequestInterceptor.ErrorResponse(ErrorPageUrl.build(of.kind, of.failed, tab.content.private, 0, standalone = true))
    }

    private fun errorPage(tab: SessionState?, type: ErrorType, url: String): RequestInterceptor.ErrorResponse? {
        val id = tab?.id
        val now = SystemClock.elapsedRealtime()
        val mark = id?.let { tabs.reloadingLoaded.remove(it) }
        val reloadOfLoaded = mark != null && mark.first == url && now - mark.second < RELOAD_MARK_MS
        val (online, _, validated) = net.state.value
        val autoReloads = id?.let { tabs.autoReloads[it] } ?: 0
        val preview = errorPreview(url)
        val kind = preview ?: ErrorRules.kindOf(type)
        val decision = ErrorRules.decide(kind, online, validated, net.sinceChangeMs(), autoReloads, reloadOfLoaded)
        errorLog("error $type online=$online validated=$validated since=${net.sinceChangeMs()} → $decision")
        return when (decision) {
            is ErrorDecision.Keep -> {
                if (decision.check) names.checkReload(url) else tabs.messages.tryEmit(decision.message)
                null
            }
            is ErrorDecision.Show -> {
                if (id != null) show(id, url, decision, now)
                val private = tab?.content?.private == true || (preview != null && "koan_error_private=1" in url)
                RequestInterceptor.ErrorResponse(ErrorPageUrl.build(decision.kind, url, private, decision.waitMs))
            }
        }
    }

    /** Tab [id] gets the error page of [decision]; what its content waits for starts. */
    private fun show(id: String, url: String, decision: ErrorDecision.Show, now: Long) {
        tabs.shown[id] = ErrorTabs.Shown(decision.kind, url, now)
        if (decision.check) {
            names.checkNotFound(id, url)
        } else if (decision.waitMs > 0) {
            watch.wait(id, url, decision)
        }
    }

    /** Whether tab [id] shows Koan's error page now. */
    fun isShowing(id: String): Boolean = tabs.isShowing(id)

    /**
     * Pull or ⋯ Reload on an error page Koan loaded itself: its address is Koan's page, so load the
     * failed address over it instead. False = not such a page (reload as usual).
     */
    fun retryOwnPage(id: String): Boolean {
        val s = tabs.shown[id]?.takeIf { it.page != null && isShowing(id) } ?: return false
        load(id, s.url, true)
        return true
    }

    /** Whether tab [id] shows Koan's error page for [url] (not history). Main thread. */
    fun isShowingUrl(id: String, url: String): Boolean = tabs.shown[id]?.url == url && isShowing(id)

    /**
     * Koan is about to reload tab [id] (pull, ⋯ Reload). False = don't: it shows a loaded page and
     * the phone is offline, so the page stays (a toast says so).
     */
    fun beforeReload(id: String): Boolean {
        val showing = isShowing(id)
        val online = net.state.value.online
        when {
            showing -> tabs.autoReloads.remove(id)
            !online -> tabs.messages.tryEmit(ErrorRules.OFFLINE_KEEP)
            else -> store.state.findTabOrCustomTab(id)?.content?.url?.let { tabs.reloadingLoaded[id] = it to SystemClock.elapsedRealtime() }
        }
        return showing || online
    }

    /** The error page's Close tab button ([ErrorPageUrl.CLOSE]): only from Koan's own error page. */
    fun closeFrom(session: EngineSession, hasUserGesture: Boolean) {
        val tab = tabs.tabOf(session) ?: return
        errorLog("close asked: showing=${isShowing(tab.id)} gesture=$hasUserGesture")
        if (hasUserGesture && isShowing(tab.id)) closeRequests.tryEmit(tab.id)
    }

    private companion object {
        /** A reload mark older than this is stale. */
        const val RELOAD_MARK_MS = 60_000L

        /** The stand-in's token: 128 random bits. */
        const val TOKEN_BYTES = 16
    }
}

private fun loadStandIns(prefs: SharedPreferences?): Map<String, StandIns.Entry> = runCatching {
    prefs?.all.orEmpty().mapNotNull { (id, v) ->
        val parts = (v as? String)?.split('\n')?.takeIf { it.size in 3..4 } ?: return@mapNotNull null
        // Saved before [ErrorKind.NoInternet] existed (no fourth part): the offline page.
        val kind = ErrorKind.entries.firstOrNull { it.key == parts.last() } ?: ErrorKind.Offline
        id to StandIns.Entry(parts[1], parts[2], StandIns.State.valueOf(parts[0]), private = false, kind)
    }.toMap()
}.getOrDefault(emptyMap())

private fun saveStandIns(prefs: SharedPreferences?, entries: Map<String, StandIns.Entry>) {
    val p = prefs ?: return
    p.edit {
        clear()
        entries.forEach { (id, e) -> putString(id, "${e.state}\n${e.url}\n${e.failed}\n${e.kind.key}") }
    }
}
