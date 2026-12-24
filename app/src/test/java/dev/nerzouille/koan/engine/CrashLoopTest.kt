package dev.nerzouille.koan.engine

import dev.nerzouille.koan.data.TabEntity
import dev.nerzouille.koan.engine.CrashLoop.Exit
import dev.nerzouille.koan.engine.CrashLoop.Record
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Which crashes count against the tab in front ([CrashLoop]). */
class CrashLoopTest {
    private val clean = Record(null, 0, seenAt = 100)

    @Test fun `two crashes in a row with the same tab count two`() {
        val one = CrashLoop.next(clean, listOf(Exit(110, true)), "a")
        assertEquals(Record("a", 1, 110), one)
        assertEquals(Record("a", 2, 120), CrashLoop.next(one, listOf(Exit(120, true), Exit(110, true)), "a"))
    }

    @Test fun `another tab starts over`() {
        val one = CrashLoop.next(clean, listOf(Exit(110, true)), "a")
        assertEquals(Record("b", 1, 120), CrashLoop.next(one, listOf(Exit(120, true), Exit(110, true)), "b"))
    }

    @Test fun `a crash is counted once`() {
        val one = CrashLoop.next(clean, listOf(Exit(110, true)), "a")
        assertEquals(one, CrashLoop.next(one, listOf(Exit(110, true)), "a"))
    }

    @Test fun `a force stop, an update or low memory doesn't count`() =
        assertEquals(Record(null, 0, 130), CrashLoop.next(clean, listOf(Exit(130, false), Exit(120, false)), "a"))

    @Test fun `crashes from before this check don't count`() {
        val first = CrashLoop.next(null, listOf(Exit(90, true), Exit(80, true)), "a")
        assertNull(first.tabId)
        assertEquals(90L, first.seenAt)
    }

    @Test fun `no tab in front, nothing to hold`() =
        assertEquals(Record(null, 0, 120), CrashLoop.next(clean, listOf(Exit(120, true), Exit(110, true)), null))

    @Test
    fun `Back from the overview opens the space's card, never the held tab`() {
        val tab = TabEntity("a", spaceUuid = "s", url = "https://example.com/a", title = "a", order = 0)
        assertEquals(tab, opensOnBack(tab, held = null))
        assertEquals(tab, opensOnBack(tab, held = "b"))
        assertNull(opensOnBack(tab, held = "a"))
        assertNull(opensOnBack(null, held = null))
    }
}
