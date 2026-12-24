package dev.nerzouille.koan.engine

/**
 * Typed finds, one at a time. Asked for another text while it still counts the last one, Gecko answers
 * the new search with the count it just gave up ("found, 0/0") and never sends the right one: letters
 * typed quickly, or a page's first find, whose count is slow. So a text typed meanwhile waits for the
 * answer, and only the latest one does. Main thread only.
 */
internal class FindQueue(
    /** Runs one search; `answered` once Gecko has answered it. */
    private val search: (Query, answered: () -> Unit) -> Unit,
    private val later: (delayMs: Long, () -> Unit) -> Unit,
) {
    class Query(val tabId: String, val text: String)

    private var running: Query? = null
    private var next: Query? = null

    fun ask(query: Query) {
        if (running == null) run(query) else next = query
    }

    /** The field was emptied: nothing waits, and Gecko drops the search that ran without an answer. */
    fun clear() {
        running = null
        next = null
    }

    private fun run(query: Query) {
        running = query
        // A page that went away meanwhile never answers.
        later(PATIENCE_MS) { done(query) }
        search(query) { done(query) }
    }

    private fun done(query: Query) {
        if (running !== query) return
        running = null
        next?.let {
            next = null
            run(it)
        }
    }

    companion object {
        const val PATIENCE_MS = 1_000L
    }
}
