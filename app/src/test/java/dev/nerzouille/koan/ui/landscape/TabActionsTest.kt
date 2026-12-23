package dev.nerzouille.koan.ui.landscape

import dev.nerzouille.koan.data.TabEntity
import dev.nerzouille.koan.data.TabOrigin
import dev.nerzouille.koan.ui.root.inNewOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** What a held tab offers, and where rows go. */
class TabActionsTest {
    private val phone = TabEntity("t", spaceUuid = "s", url = "https://example.com/", title = "Example", order = 0)
    private val zen = phone.copy(zenTabId = "z", origin = TabOrigin.ZEN)

    private fun of(tab: TabEntity, private: Boolean = false, essential: Boolean = false) = tabActions(listOf(tab), private, essential)

    @Test
    fun `a phone tab and a Zen tab get the same three`() {
        val all = listOf(TabAction.Pin, TabAction.AddEssential, TabAction.Close)
        assertEquals(all, of(phone))
        assertEquals(all, of(zen))
    }

    @Test
    fun `only the phone's pins can be unpinned`() {
        assertTrue(TabAction.Unpin in of(phone.copy(pinned = true)))
        assertEquals(listOf(TabAction.AddEssential), of(zen.copy(pinned = true)))
    }

    @Test
    fun `a page already in Essentials isn't added again`() {
        assertEquals(listOf(TabAction.Pin, TabAction.Close), of(phone, essential = true))
    }

    @Test
    fun `split views and private tabs only close`() {
        assertEquals(listOf(TabAction.Close), tabActions(listOf(phone, zen), private = false, essential = false))
        assertEquals(listOf(TabAction.Close), of(phone, private = true))
    }

    @Test
    fun `a new order moves only the rows it names`() {
        assertEquals(listOf("c", "x", "a", "b"), inNewOrder(listOf("a", "x", "b", "c"), listOf("c", "a", "b")) { it })
        assertEquals("one gone meanwhile", listOf("b", "a"), inNewOrder(listOf("a", "b"), listOf("b", "gone", "a")) { it })
    }
}
