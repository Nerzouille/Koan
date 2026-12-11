package dev.nerzouille.koan.engine

import android.util.JsonWriter
import mozilla.components.browser.state.selector.findTab
import mozilla.components.browser.state.state.BrowserState
import mozilla.components.browser.state.state.createTab
import mozilla.components.browser.state.store.BrowserStore
import mozilla.components.concept.engine.EngineSessionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

/** v9 renamed Zen essentials: an open card's saved session must follow its new id. Fake data only. */
class TabRenamesTest {
    /** Stands for GeckoView's saved state (back history, scroll). */
    private object History : EngineSessionState {
        override fun writeTo(writer: JsonWriter) = Unit
    }

    @Test
    fun aRenamedTabKeepsItsSessionAndSelection() {
        val old = createTab(
            url = "https://example.com/page", id = "zen:space-1:e1", title = "Example", engineSessionState = History, lastAccess = 42,
        )
        val other = createTab(url = "https://example.org/", id = "tab-other")
        val store = BrowserStore(BrowserState(tabs = listOf(old, other), selectedTabId = old.id))

        TabRenames.apply(store, mapOf("zen:space-1:e1" to "zen:ess:default:e1", "zen:gone:e9" to "zen:ess:default:e9"), private = false)

        assertNull(store.state.findTab("zen:space-1:e1"))
        val renamed = store.state.findTab("zen:ess:default:e1")!!
        assertSame(History, renamed.engineState.engineSessionState)
        assertEquals("https://example.com/page" to "Example", renamed.content.url to renamed.content.title)
        assertEquals(42L, renamed.lastAccess)
        assertEquals("zen:ess:default:e1", store.state.selectedTabId)
        assertEquals(setOf("zen:ess:default:e1", "tab-other"), store.state.tabs.map { it.id }.toSet())
    }
}
