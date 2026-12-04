package dev.nerzouille.koan.engine

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import mozilla.components.browser.state.selector.findTabOrCustomTab
import mozilla.components.browser.state.state.SessionState
import mozilla.components.browser.state.store.BrowserStore
import mozilla.components.concept.engine.EngineSession

/**
 * Error pages' per-tab state, shared by [ErrorPages] (the engine's errors, reloads) and
 * [ErrorWatch] (what runs in the background). Main thread only.
 */
internal class ErrorTabs(private val store: BrowserStore) {
    /** [url]: the failed address. [page]: Koan's own page address when Koan loaded it itself (a stopped load). */
    class Shown(val kind: ErrorKind, val url: String, val at: Long, val page: String? = null)

    val shown = HashMap<String, Shown>()

    /** Tabs Koan is reloading while they show a loaded page: the url and when. */
    val reloadingLoaded = HashMap<String, Pair<String, Long>>()
    val autoReloads = HashMap<String, Int>()

    /** The address each tab's last top-level load asked for, and when (onLoadRequest). */
    val pending = HashMap<String, Pair<String, Long>>()

    /** When each tab's current load began. */
    val loadStart = HashMap<String, Long>()

    /** Tabs whose current load had nothing painted at some point (a new document came, or none yet). */
    val unpainted = HashSet<String>()

    /** Tabs whose error page waits (grace): Koan's load line keeps going for them. */
    val waiting = MutableStateFlow<Set<String>>(emptySet())

    /** Short notes for the toast ("You're offline. The page stays as it is."). */
    val messages = MutableSharedFlow<String>(extraBufferCapacity = 4)

    /** Whether tab [id] shows Koan's error page now. */
    fun isShowing(id: String): Boolean {
        val s = shown[id]
        val url = store.state.findTabOrCustomTab(id)?.content?.url
        return s != null && (url == s.url || (s.page != null && url == s.page))
    }

    fun tabOf(session: EngineSession): SessionState? =
        store.state.let { s -> (s.tabs + s.customTabs).firstOrNull { it.engineState.engineSession === session } }

    /** Tab [id] is gone. */
    fun forget(id: String) {
        shown.remove(id)
        reloadingLoaded.remove(id)
        autoReloads.remove(id)
        pending.remove(id)
        loadStart.remove(id)
        unpainted.remove(id)
        waiting.value = waiting.value - id
    }
}

/**
 * Dev, debug and staging builds: a failed test address with `koan_error_preview=<key>` shows that
 * kind's page (and `koan_error_private=1` the Private colours), for checking every page.
 */
internal fun errorPreview(url: String): ErrorKind? {
    if (!dev.nerzouille.koan.ui.overview.StackLab.available) return null
    val key = url.substringAfter("koan_error_preview=", "").takeWhile { it.isLetter() }
    return ErrorKind.entries.firstOrNull { it.key == key }
}

internal fun errorLog(s: String) {
    // No addresses: dev, debug and staging builds only (like KoanPull).
    if (dev.nerzouille.koan.ui.overview.StackLab.available) android.util.Log.i("KoanError", s)
}
