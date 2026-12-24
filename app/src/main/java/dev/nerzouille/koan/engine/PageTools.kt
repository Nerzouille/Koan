package dev.nerzouille.koan.engine

import android.content.Context
import android.os.Handler
import android.os.Looper
import mozilla.components.browser.state.action.ContentAction
import mozilla.components.browser.state.selector.findTab
import mozilla.components.browser.state.store.BrowserStore
import mozilla.components.concept.engine.Engine
import mozilla.components.feature.readerview.ReaderViewFeature
import mozilla.components.feature.readerview.view.ReaderViewControlsView

/**
 * What the ⋯ menu does to the page itself: reader view, find in page, and the long-press menu's
 * hit result. Koan draws its own UI for all of them; the engine does the work.
 */
class PageTools(context: Context, engine: Engine, private val store: BrowserStore) {

    /** Reader view's own controls (font, colours) are not shown: Koan follows its theme instead. */
    private val readerControls = object : ReaderViewControlsView {
        override var listener: ReaderViewControlsView.Listener? = null
        override fun setFont(font: ReaderViewFeature.FontType) = Unit
        override fun setFontSize(size: Int) = Unit
        override fun setColorScheme(scheme: ReaderViewFeature.ColorScheme) = Unit
        override fun showControls() = Unit
        override fun hideControls() = Unit
        override fun tryInflate(): Boolean = false
    }

    private val reader = ReaderViewFeature(context, engine, store, readerControls)

    /** Installs reader view's built-in extension and starts checking pages. Once, at launch. */
    fun start() = reader.start()

    fun toggleReader(tabId: String) {
        val tab = store.state.findTab(tabId) ?: return
        if (tab.readerState.active) reader.hideReaderView(tab) else reader.showReaderView(tab)
    }

    /** Reader pages in Koan's theme. */
    fun setReaderDark(dark: Boolean) {
        readerControls.listener?.onColorSchemeChanged(if (dark) ReaderViewFeature.ColorScheme.DARK else ReaderViewFeature.ColorScheme.LIGHT)
    }

    // ---- find in page ------------------------------------------------------------------------

    /** Gecko's latest answer to find in page (the find bar's counter: [findCount]). */
    val findHit = kotlinx.coroutines.flow.MutableStateFlow<FindHit?>(null)

    private val queries = FindQueries()
    private val main = Handler(Looper.getMainLooper())

    /** Highlights every match of [text] in the tab (empty = clear). The answer lands in [findHit]. */
    fun find(tabId: String, text: String) {
        val session = store.state.findTab(tabId)?.engineState?.engineSession ?: return
        findHit.value = null
        val ticket = queries.typed(tabId, text)
        if (ticket != null) {
            finds.clear()
            session.clearFindMatches()
            store.dispatch(ContentAction.ClearFindResultsAction(tabId))
            // A highlight still on its way from the last letters typed: clear once more.
            main.postDelayed({
                if (queries.stillEmpty(ticket)) store.state.findTab(tabId)?.engineState?.engineSession?.clearFindMatches()
            }, RECLEAR_MS)
        } else {
            finds.ask(FindQueue.Query(tabId, text))
        }
    }

    private val finds = FindQueue(search = ::search, later = { ms, then -> main.postDelayed(then, ms) })

    private fun search(query: FindQueue.Query, answered: () -> Unit) {
        val session = store.state.findTab(query.tabId)?.engineState?.engineSession ?: return answered()
        val show = answer(query.tabId, query.text)
        val asked = GeckoFinder.find(session, query.text, false) { searched, found, current, total ->
            show.onResult(searched, found, current, total)
            answered()
        }
        if (!asked) {
            session.findAll(query.text)
            answered()
        }
    }

    /** The next or previous match of [text], the current search. */
    fun findNext(tabId: String, text: String, forward: Boolean) {
        val session = store.state.findTab(tabId)?.engineState?.engineSession ?: return
        if (!GeckoFinder.find(session, null, !forward, answer(tabId, text))) session.findNext(forward)
    }

    // Gecko answers with the search it ran: an answer for an older query is kept but not shown.
    private fun answer(tabId: String, text: String) = GeckoFinder.Result { searched, found, current, total ->
        findHit.value = FindHit(tabId, searched ?: text, found, current, total)
    }

    fun stopFind(tabId: String) = find(tabId, "")

    private companion object {
        const val RECLEAR_MS = 350L
    }

    // ---- long press --------------------------------------------------------------------------

    /** The long-press result was shown: the engine reports the next one afresh. */
    fun consumeHitResult(tabId: String) {
        store.dispatch(ContentAction.ConsumeHitResultAction(tabId))
    }
}
