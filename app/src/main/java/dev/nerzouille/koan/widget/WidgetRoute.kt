package dev.nerzouille.koan.widget

import dev.nerzouille.koan.engine.Incoming
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.resolveInput
import java.net.URI

/**
 * Where the home-screen widget's taps lead (pure, JVM-tested). The widget's intents are explicit,
 * with Koan's own actions: no web page can fire them.
 */
object WidgetRoute {
    /** The bar: Koan's start page, search field focused (MainActivity). */
    const val ACTION_SEARCH = "dev.nerzouille.koan.widget.SEARCH"

    /** The mic: Android's speech recogniser, then a search (WidgetActivity). */
    const val ACTION_VOICE = "dev.nerzouille.koan.widget.VOICE"

    /** The QR icon: the camera scanner (WidgetActivity). */
    const val ACTION_SCAN = "dev.nerzouille.koan.widget.SCAN"

    /** Text that must be searched, never opened as an address (MainActivity, extra [EXTRA_QUERY]). */
    const val ACTION_QUERY = "dev.nerzouille.koan.widget.QUERY"
    const val EXTRA_QUERY = "query"

    /** On a link the widget's scanner sends to MainActivity: it opens as Koan's own tab. */
    const val EXTRA_FROM_WIDGET = "dev.nerzouille.koan.widget.FROM_WIDGET"

    enum class Action { Search, Voice, Scan }

    fun actionFor(action: String?): Action? = when (action) {
        ACTION_SEARCH -> Action.Search
        ACTION_VOICE -> Action.Voice
        ACTION_SCAN -> Action.Scan
        else -> null
    }

    /** What Android's recogniser heard: its best guess, opened like typed text; nothing heard, nothing opens. */
    fun voiceResult(results: List<String>?): Incoming? =
        results?.firstOrNull { it.isNotBlank() }?.let { webTarget(it) }

    sealed interface Scan {
        /** An http(s) link: opened in a new tab straight away. */
        data class OpenUrl(val url: String) : Scan

        /** Anything else: shown first, with Open / Copy. */
        data class Ask(val text: String) : Scan
    }

    fun scanResult(raw: String): Scan {
        val text = raw.trim()
        return if (isWebLink(text)) Scan.OpenUrl(text) else Scan.Ask(text)
    }

    /**
     * Text opened from the widget (spoken, or a scanned code's Open): the address-bar rule for a
     * web address (a bare domain opens the site), anything else is searched. Never another app's
     * link (mailto:, intent:, weixin://…) nor a script: those are searched as text.
     */
    fun webTarget(raw: String): Incoming? {
        val text = raw.trim()
        if (text.isEmpty()) return null
        val resolved = resolveInput(text, PROBE)
        val searched = resolved == PROBE.searchUrl(text)
        return if (!searched && isWebLink(resolved)) {
            Incoming(resolved, Incoming.Kind.Url)
        } else {
            Incoming(text, Incoming.Kind.Search)
        }
    }

    /** An http or https URL with a host. */
    fun isWebLink(text: String): Boolean {
        val uri = if (text.any { it.isWhitespace() }) null else runCatching { URI(text) }.getOrNull()
        val scheme = uri?.scheme?.lowercase()
        return (scheme == "http" || scheme == "https") && !uri?.host.isNullOrEmpty()
    }

    /** Only tells a search from an address; the real search uses the owner's engine. */
    private val PROBE = SearchEngine.DuckDuckGo
}
