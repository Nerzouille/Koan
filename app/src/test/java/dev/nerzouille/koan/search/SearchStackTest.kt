package dev.nerzouille.koan.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchStackTest {
    private val now = 100L * 86_400_000L
    private fun daysAgo(d: Int) = now - d * 86_400_000L
    private val engine = SearchEngine.DuckDuckGo

    private val history = listOf(
        Hit("https://example.com/docs", "Example docs", Source.History, visits = 12, lastUsed = daysAgo(1)),
        Hit("https://example.com/blog", "Example blog", Source.History, visits = 6, lastUsed = daysAgo(1)),
        Hit("https://example.com/shop", "Example shop", Source.History, visits = 3, lastUsed = daysAgo(1)),
        Hit("https://example.com/help", "Example help", Source.History, visits = 2, lastUsed = daysAgo(1)),
    )
    private val bookmarks = listOf(
        Hit("https://example.net/a", "Example net A", Source.Bookmark, lastUsed = daysAgo(1)),
        Hit("https://example.net/b", "Example net B", Source.Bookmark, lastUsed = daysAgo(2)),
        Hit("https://example.net/c", "Example net C", Source.Bookmark, lastUsed = daysAgo(3)),
    )
    private val tabs = listOf(
        Hit("https://example.org/1", "Example tab one", Source.Tab, lastUsed = daysAgo(1), payload = "t1"),
        Hit("https://example.org/2", "Example tab two", Source.Tab, lastUsed = daysAgo(2), payload = "t2"),
        Hit("https://example.org/3", "Example tab three", Source.Tab, lastUsed = daysAgo(3), payload = "t3"),
    )
    private val suggestions = listOf("example one", "example two", "example three", "example four")

    private fun stack(
        typed: String,
        edited: Boolean = true,
        copied: String? = null,
        recent: List<Hit> = tabs,
        withSuggestions: List<String> = suggestions,
        /** The field shows the top hit's completion (as it does while typing forward). */
        completed: Boolean = true,
        continueTab: Hit? = null,
        essentials: Boolean = false,
    ): List<StackCard> {
        val parsed = parseQuery(typed)
        val kind = queryKind(typed, edited, parsed)
        val local = kind != QueryKind.Empty && kind != QueryKind.Shortcut
        val results = if (local) rank(parsed.rest, tabs, history, bookmarks, parsed.scope, now) else Results()
        val shown = if (completed) completion(typed.trim(), results.top) ?: typed else typed
        return buildStack(
            StackInput(
                kind, typed, parsed, results, withSuggestions, recent, copied, "example.com", engine, shown,
                continueTab = continueTab, essentials = essentials,
            ),
        )
    }

    private fun List<StackCard>.kinds() = map {
        when (it) {
            is StackSection -> it.kind.name
            is TopHit -> it.kind.name
            EssentialsCard -> "Essentials"
        }
    }

    @Test fun `classifies what is typed`() {
        fun k(t: String, edited: Boolean = true) = queryKind(t, edited, parseQuery(t))
        assertEquals(QueryKind.Empty, k("https://example.com", edited = false))
        assertEquals(QueryKind.Empty, k("  "))
        assertEquals(QueryKind.Word, k("example"))
        assertEquals(QueryKind.Word, k("two words.here"))
        assertEquals(QueryKind.Address, k("example.com"))
        assertEquals(QueryKind.Address, k("localhost:8080"))
        assertEquals(QueryKind.Address, k("example/path"))
        assertEquals(QueryKind.Shortcut, k("@yt cats"))
        assertEquals(QueryKind.Scope, k("@history docs"))
        assertEquals(QueryKind.Picking, k("@wi"))
    }

    @Test fun `empty field - copied link then two recent tabs, nothing else`() {
        val s = stack("", edited = false, copied = "https://example.com/copied")
        assertEquals(listOf("Copied", "Recent"), s.kinds())
        assertEquals(2, (s[1] as StackSection).hits.size)
        assertEquals("https://example.com/copied", (s[0] as TopHit).url)
        // No copied link: recent tabs alone; no tabs either: nothing.
        assertEquals(listOf("Recent"), stack("", edited = false).kinds())
        assertTrue(stack("", edited = false, recent = emptyList()).isEmpty())
    }

    @Test fun `start page, empty field - copied link, recent tabs, Continue, then the essentials furthest up`() {
        val back = Hit("https://example.com/article", "Example article", Source.Tab, payload = "t9")
        val s = stack("", edited = false, copied = "https://example.com/copied", continueTab = back, essentials = true)
        assertEquals(listOf("Copied", "Recent", "Continue", "Essentials"), s.kinds())
        assertEquals(listOf(back), (s[2] as StackSection).hits)
        // No essentials in the space, no tab under the start page: what a page's empty field shows.
        assertEquals(listOf("Copied", "Recent"), stack("", edited = false, copied = "https://example.com/copied").kinds())
        // Something typed: the start page's cards go, the results come.
        assertTrue(stack("example", continueTab = back, essentials = true).none { it == EssentialsCard })
    }

    @Test fun `start page - the copied link is not offered again when it is the Continue tab`() {
        val back = Hit("https://example.com/article", "Example article", Source.Tab, payload = "t9")
        // The same address (a trailing slash or capitals aside): Continue alone.
        val same = stack("", edited = false, copied = "https://Example.com/article/", continueTab = back)
        assertEquals(listOf("Recent", "Continue"), same.kinds())
        // Another address: both.
        val other = stack("", edited = false, copied = "https://example.com/other", continueTab = back)
        assertEquals(listOf("Copied", "Recent", "Continue"), other.kinds())
    }

    @Test fun `Continue is not also a recent tab`() {
        val back = tabs[0]
        val recent = (stack("", edited = false, continueTab = back)[0] as StackSection).hits
        assertEquals(listOf(tabs[1], tabs[2]), recent)
    }

    @Test fun `a word - completed page on the field, then suggestions, tabs, history, bookmarks`() {
        val s = stack("exa")
        assertEquals(listOf("Page", "Suggestions", "Tabs", "History", "Bookmarks"), s.kinds())
        val top = s[0] as TopHit
        // The completed page is not offered again in its group.
        assertFalse((s[3] as StackSection).hits.any { pageKey(it.url) == pageKey(top.url) })
        assertEquals(3, (s[1] as StackSection).suggestions.size)
        assertEquals(2, (s[2] as StackSection).hits.size)
        assertEquals(2, (s[3] as StackSection).hits.size)
        assertEquals(2, (s[4] as StackSection).hits.size)
    }

    @Test fun `the card on the field follows the completion shown, not the last results`() {
        // Same results, but the completion was taken away (Backspace): Enter searches, so does the card.
        val gone = stack("exa", completed = false)
        assertEquals(TopHit.Kind.Search, (gone[0] as TopHit).kind)
        assertEquals(engine.searchUrl("exa"), (gone[0] as TopHit).url)
        assertEquals(engine.home, (gone[0] as TopHit).icon)
        // The completed page is then back in its group.
        val history = gone.first { it is StackSection && it.kind == StackSection.Kind.History } as StackSection
        assertTrue(history.hits.any { it.url == "https://example.com/docs" })
        // Shown again: the page is back on the field.
        assertEquals(TopHit.Kind.Page, (stack("exa")[0] as TopHit).kind)
        // An address without its completion: the address itself.
        assertEquals(TopHit.Kind.Url, (stack("example.com/he", completed = false)[0] as TopHit).kind)
    }

    @Test fun `a word with no completion searches the engine`() {
        val s = stack("example tab")
        assertEquals(TopHit.Kind.Search, (s[0] as TopHit).kind)
        assertEquals(engine.searchUrl("example tab"), (s[0] as TopHit).url)
        assertEquals(listOf("Search", "Suggestions", "Tabs"), s.kinds())
    }

    @Test fun `a word with nothing anywhere is the search alone`() {
        assertEquals(listOf("Search"), stack("zzzz", withSuggestions = emptyList()).kinds())
    }

    @Test fun `an address - no engine card`() {
        val s = stack("example.com/he")
        assertFalse(s.any { it is StackSection && it.kind == StackSection.Kind.Suggestions })
        assertEquals(TopHit.Kind.Page, (s[0] as TopHit).kind)
        assertEquals("https://example.com/help", (s[0] as TopHit).url)
        val unknown = stack("nothing.example")
        assertEquals(listOf("Url"), unknown.kinds())
        assertEquals("https://nothing.example", (unknown[0] as TopHit).url)
    }

    @Test fun `a shortcut - its search then three of its suggestions only`() {
        val s = stack("@yt cats")
        assertEquals(listOf("Search", "Suggestions"), s.kinds())
        assertEquals(Shortcut.YouTube.searchUrl("cats"), (s[0] as TopHit).url)
        assertEquals(3, (s[1] as StackSection).suggestions.size)
        // Nothing typed after it yet: a prompt on the field, never an empty stack.
        val prompt = stack("@yt ")
        assertEquals(listOf("Prompt"), prompt.kinds())
        assertEquals("Search YouTube", (prompt[0] as TopHit).title)
        assertEquals("Type to search YouTube", (prompt[0] as TopHit).subtitle)
    }

    @Test fun `a scope - one group of that source`() {
        val s = stack("@history example")
        assertEquals(listOf("Scope"), s.kinds())
        assertTrue((s[0] as StackSection).hits.all { it.source == Source.History })
        assertEquals(4, (s[0] as StackSection).hits.size)
    }

    @Test fun `the picker shows no cards`() {
        assertTrue(stack("@").isEmpty())
    }
}
