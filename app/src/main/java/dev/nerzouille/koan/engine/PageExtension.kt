package dev.nerzouille.koan.engine

import java.util.WeakHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import mozilla.components.browser.state.store.BrowserStore
import mozilla.components.concept.engine.Engine
import mozilla.components.concept.engine.EngineSession
import mozilla.components.concept.engine.webextension.MessageHandler
import mozilla.components.lib.state.ext.flow
import mozilla.components.support.webextensions.BuiltInWebExtensionController

/**
 * One of Koan's small built-in extensions (page heights, web video, page questions): installed once
 * at launch, then its content-message handler is registered on every tab's page as tabs appear.
 * Main thread only (GeckoView's callbacks).
 */
internal class PageExtension(
    private val engine: Engine,
    private val store: BrowserStore,
    private val scope: CoroutineScope,
    id: String,
    url: String,
    port: String,
) {
    private val controller = BuiltInWebExtensionController(id, url, port)
    private val registered = WeakHashMap<EngineSession, Unit>()

    /** Installs the extension, then listens with [handler]; [onTabs] gets the open tab ids after each change. */
    fun start(handler: MessageHandler, onTabs: (Set<String>) -> Unit = {}) {
        controller.install(engine, onSuccess = { scope.launch(Dispatchers.Main) { watch(handler, onTabs) } }, onError = {})
    }

    private suspend fun watch(handler: MessageHandler, onTabs: (Set<String>) -> Unit) {
        store.flow()
            .map { s -> s.tabs.mapNotNull { it.engineState.engineSession } to s.tabs.map { it.id }.toSet() }
            .distinctUntilChanged()
            .collect { (sessions, ids) ->
                sessions.forEach { session ->
                    if (registered.put(session, Unit) == null) controller.registerContentMessageHandler(session, handler)
                }
                onTabs(ids)
            }
    }
}
