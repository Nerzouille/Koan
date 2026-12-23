package dev.nerzouille.koan.ui.kit

import org.junit.Assert.assertEquals
import org.junit.Test

class ListReorderTest {
    @Test
    fun theTargetFollowsTheDragByWholeRowsAndStaysInTheList() {
        assertEquals(1, ListReorder.target(1, 20f, 54f, 4)) // less than half a row: stays
        assertEquals(2, ListReorder.target(1, 30f, 54f, 4)) // past half a row: next
        assertEquals(3, ListReorder.target(1, 500f, 54f, 4)) // past the end: last
        assertEquals(0, ListReorder.target(2, -500f, 54f, 4))
        assertEquals(0, ListReorder.target(0, 10f, 0f, 4)) // not measured yet: stays
    }

    @Test
    fun onlyTheRowsPassedSlideTheOtherWay() {
        // Row 1 dragged down over row 3: rows 2 and 3 slide up, 0 stays, 1 is the lifted one.
        assertEquals(listOf(0, 0, -1, -1, 0), (0..4).map { ListReorder.shift(it, 1, 3) })
        // Row 3 dragged up over row 1: rows 1 and 2 slide down.
        assertEquals(listOf(0, 1, 1, 0, 0), (0..4).map { ListReorder.shift(it, 3, 1) })
        assertEquals(listOf(0, 0, 0), (0..2).map { ListReorder.shift(it, 1, 1) })
    }

    @Test
    fun movedPutsTheItemAtItsNewPlace() {
        assertEquals(listOf("b", "c", "a", "d"), ListReorder.moved(listOf("a", "b", "c", "d"), 0, 2))
        assertEquals(listOf("d", "a", "b", "c"), ListReorder.moved(listOf("a", "b", "c", "d"), 3, 0))
        assertEquals(listOf("a", "b"), ListReorder.moved(listOf("a", "b"), 1, 5))
    }

    @Test
    fun aDroppedOrderHoldsUntilRoomHasIt() {
        val dropped = listOf("b", "c", "a")
        // Room half-way through its writes: still the dropped order.
        assertEquals(dropped to dropped, ListReorder.shown(listOf("b", "a", "c"), dropped) { it })
        // Room caught up: its own list, nothing pending.
        assertEquals(dropped to null, ListReorder.shown(dropped, dropped) { it })
        // A space added or deleted meanwhile: Room's list wins.
        assertEquals(listOf("a", "b") to null, ListReorder.shown(listOf("a", "b"), dropped) { it })
        assertEquals(listOf("a") to null, ListReorder.shown(listOf("a"), null) { it })
    }
}
