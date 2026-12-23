package dev.nerzouille.koan.ui.landscape

import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.search.Hit
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.Shortcut
import dev.nerzouille.koan.search.Source
import dev.nerzouille.koan.search.rank
import dev.nerzouille.koan.ui.search.SearchActions
import dev.nerzouille.koan.ui.search.SearchField
import dev.nerzouille.koan.ui.search.SearchState
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.SearchCardTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Landscape search: its order, and its room over the keyboard. */
@RunWith(RobolectricTestRunner::class)
class LandscapeSearchTest {
    @Test
    fun `search lists what Enter does, then open tabs, then suggestions`() {
        val now = 1_800_000_000_000L
        val tabs = listOf("one", "two").map { Hit("https://example.org/$it", "Example tab $it", Source.Tab, lastUsed = now, payload = it) }
        val state = SearchState().apply {
            results = rank("exam", tabs, emptyList(), emptyList(), now = now)
            suggestions = listOf("exam dates", "exam tips")
        }
        val field = SearchField().apply { set("exam") }
        val items = searchItems(
            field, SearchItemsInput(state, SearchEngine.DuckDuckGo, Shortcut.builtIns, null, null),
            SearchActions(open = {}, search = {}, pick = {}, cancel = {}),
        ).map { it.key.substringBefore(":") }
        assertEquals("top", items.first())
        val lastTab = items.lastIndexOf("Tab")
        assertTrue("$items", lastTab > 0 && "suggestion" in items)
        assertTrue("$items", lastTab < items.indexOf("suggestion"))
    }

    @Test
    fun `the cards shrink over a taller keyboard, both lines still in`() {
        assertEquals("the split keyboard", LandscapeTokens.SearchCardHeight, searchCardHeight(144.dp))
        assertEquals(LandscapeTokens.SearchCardHeight, searchCardHeight(393.dp))
        for (over in 114..160) {
            val used = BarTokens.FieldHeight + LandscapeTokens.SearchGap * 3 + searchCardHeight(over.dp)
            assertTrue("$over", used <= over.dp)
        }
        assertEquals(LandscapeTokens.SearchCardMinHeight, searchCardHeight(90.dp))
        val lines = SearchCardTokens.ItemTitleLine.value + SearchCardTokens.ItemSubLine.value
        assertTrue("$lines", lines <= LandscapeTokens.SearchCardMinHeight.value)
    }
}
