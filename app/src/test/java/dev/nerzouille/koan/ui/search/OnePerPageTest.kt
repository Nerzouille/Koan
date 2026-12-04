package dev.nerzouille.koan.ui.search

import dev.nerzouille.koan.search.Hit
import dev.nerzouille.koan.search.Source
import org.junit.Assert.assertEquals
import org.junit.Test

class OnePerPageTest {
    private fun tab(id: String, url: String, space: Int, used: Long) =
        Hit(url, "Example", Source.Tab, lastUsed = used, payload = TabTarget(space, id, "Space $space", null))

    private fun ids(hits: List<Hit>) = hits.map { (it.payload as TabTarget).tabId }

    @Test
    fun samePageInOneSpaceShowsOnceTheMostRecent() {
        val hits = listOf(
            tab("a", "https://example.com/", 0, 10),
            tab("b", "https://example.org/", 0, 5),
            tab("c", "https://example.com/", 0, 20),
        )
        assertEquals(listOf("b", "c"), ids(onePerPage(hits)))
    }

    @Test
    fun samePageInTwoSpacesStays() {
        val hits = listOf(
            tab("a", "https://example.com/", 0, 10),
            tab("b", "https://example.com/", 1, 5),
        )
        assertEquals(listOf("a", "b"), ids(onePerPage(hits)))
    }
}
