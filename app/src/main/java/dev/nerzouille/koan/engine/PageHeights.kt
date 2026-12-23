package dev.nerzouille.koan.engine

import java.util.WeakHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import mozilla.components.browser.state.selector.findTab
import mozilla.components.browser.state.store.BrowserStore
import mozilla.components.concept.engine.Engine
import mozilla.components.concept.engine.EngineSession
import mozilla.components.concept.engine.webextension.MessageHandler
import mozilla.components.concept.engine.webextension.Port
import org.json.JSONObject

/**
 * How tall each tab's page is, in screen pixels, for the dock (PageFit: a short page keeps it): a small
 * built-in extension (assets/extensions/pageheight) sends it on load and whenever it changes. A
 * page that hasn't said (still loading, or not a web page) is unknown: null.
 * Bump the extension's manifest version whenever content.js changes, or Gecko keeps the old one.
 * Main thread only (GeckoView's callbacks and the page view).
 */
class PageHeights(private val engine: Engine, private val store: BrowserStore, private val scope: CoroutineScope) {
    private val extension = PageExtension(engine, store, scope, ID, URL, PORT)
    private val heights = WeakHashMap<EngineSession, Float>()
    private val changedAt = WeakHashMap<EngineSession, Long>()

    private val handler = object : MessageHandler {
        override fun onPortMessage(message: Any, port: Port) {
            val session = port.engineSession
            val height = ((message as? JSONObject)?.optDouble("height", -1.0) ?: -1.0).toFloat()
            if (session != null && height >= 0f && heights.put(session, height) != height) {
                changedAt[session] = android.os.SystemClock.uptimeMillis()
            }
        }

        override fun onPortDisconnected(port: Port) {
            // The page left (pagehide): the next one says its own height.
            port.engineSession?.let {
                heights.remove(it)
                changedAt.remove(it)
            }
        }
    }

    /** Installs the extension, then listens on every tab's page. Once, at launch. */
    fun start() = extension.start(handler)

    /** The page height of [tabId] in screen px, or null while unknown. */
    fun heightPx(tabId: String?): Float? = session(tabId)?.let { heights[it] }

    /** When [tabId]'s page height last changed (SystemClock.uptimeMillis), or null while unknown. */
    fun changedAt(tabId: String?): Long? = session(tabId)?.let { changedAt[it] }

    private fun session(tabId: String?): EngineSession? = tabId?.let { store.state.findTab(it)?.engineState?.engineSession }

    private companion object {
        const val ID = "pageheight@koan.nerzouille.dev"
        const val URL = "resource://android/assets/extensions/pageheight/"
        const val PORT = "koanPageHeight"
    }
}
