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
    fun `search lists what Enter does, one open tab, then suggestions`() {
        val items = search("exam", tabs = listOf("one", "two", "three")).map { it.key.substringBefore(":") }
        assertEquals("$items", listOf("top", "Tab", "suggestion", "suggestion"), items.take(4))
        assertEquals("$items", 1, items.count { it == "Tab" })
    }

    @Test
    fun `a page is listed once, whatever it was found in`() {
        val pages = search("exam", tabs = listOf("one"), history = listOf("one", "one/", "one#part", "other"))
            .mapNotNull { it.site?.substringBefore('#')?.trimEnd('/') }.filter { "example.org" in it }
        assertEquals("$pages", pages.distinct(), pages)
        assertTrue("$pages", "https://example.org/one" in pages)
    }

    @Test
    fun `all the tabs are there when tabs are asked for`() {
        val items = search("@tabs exam", tabs = listOf("one", "two", "three"))
        assertEquals("${items.map { it.key }}", 3, items.mapNotNull { it.site }.filter { "example.org" in it }.distinct().size)
    }

    private fun search(text: String, tabs: List<String>, history: List<String> = emptyList()): List<SearchItem> {
        val now = 1_800_000_000_000L
        fun hits(names: List<String>, source: Source) =
            names.map { Hit("https://example.org/$it", "Example $source $it", source, lastUsed = now, payload = it) }
        val state = SearchState().apply {
            results = rank("exam", hits(tabs, Source.Tab), hits(history, Source.History), emptyList(), now = now)
            suggestions = listOf("exam dates", "exam tips")
        }
        val field = SearchField().apply { set(text) }
        return searchItems(
            field, SearchItemsInput(state, SearchEngine.DuckDuckGo, Shortcut.builtIns, null, null),
            SearchActions(open = {}, search = {}, pick = {}, cancel = {}),
        )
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
