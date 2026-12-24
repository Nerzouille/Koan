package dev.nerzouille.koan.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class FindQueueTest {
    /** The searches sent to Gecko, and how to have it answer the last one. */
    private val sent = mutableListOf<String>()
    private var answer: () -> Unit = {}
    private val timers = mutableListOf<() -> Unit>()
    private val queue = FindQueue(
        search = { query, answered ->
            sent += query.text
            answer = answered
        },
        later = { _, then -> timers += then },
    )

    private fun type(vararg texts: String) = texts.forEach { queue.ask(FindQueue.Query("t", it)) }

    @Test fun `letters typed while Gecko counts wait, and only the last text is searched`() {
        type("k", "ki", "kit", "kite")
        assertEquals(listOf("k"), sent)
        answer()
        assertEquals(listOf("k", "kite"), sent)
        answer()
        assertEquals(listOf("k", "kite"), sent)
    }

    @Test fun `typed slowly, each text is searched at once`() {
        type("k")
        answer()
        type("ki")
        assertEquals(listOf("k", "ki"), sent)
    }

    @Test fun `a search Gecko never answers holds the next one back for a moment only`() {
        type("k", "ki")
        timers.first()()
        assertEquals(listOf("k", "ki"), sent)
    }

    @Test fun `an old timer or answer doesn't let two searches run together`() {
        type("k", "ki")
        val late = answer
        answer()
        type("kit")
        late()
        timers.first()()
        assertEquals(listOf("k", "ki"), sent)
    }

    @Test fun `an emptied field drops what waited`() {
        type("k", "ki")
        val late = answer
        queue.clear()
        late()
        assertEquals(listOf("k"), sent)
        type("a")
        assertEquals(listOf("k", "a"), sent)
    }
}
