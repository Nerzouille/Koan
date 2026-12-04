package dev.nerzouille.koan.ui.browser

import dev.nerzouille.koan.ui.theme.PullTokens

/** What the reloading tab looks like at one moment, as the pull's timing reads it. */
data class PullSeen(val url: String?, val painted: Boolean, val loading: Boolean, val error: Boolean)

/** Why the page goes back up after a release. */
enum class PullBack(val why: String) {
    Painted("the page painted new content"),
    Error("an error page shows"),
    Navigated("the tab navigated"),
    Loaded("the page finished loading"),
    HandOff("nothing yet, handed to the load line"),
}

/**
 * When the page goes back up after a release ([PullTokens.MIN_SPIN_MS], [PullTokens.HAND_OFF_MS]).
 * Fed every state of the tab from just before the reload ([see]), it answers the first sign that
 * the reload is under way on screen: new content painted (the paint flag reset by the new document,
 * then set again), an error page that wasn't there before, another address, or a load that began
 * and ended. The page then goes back up [backAt] ms after the release.
 */
class PullTiming(private val before: PullSeen) {
    private var reset = false
    private var began = false

    fun see(now: PullSeen): PullBack? {
        if (!now.painted) reset = true
        if (now.loading) began = true
        return when {
            now.error && !before.error -> PullBack.Error
            now.url != null && before.url != null && now.url != before.url -> PullBack.Navigated
            reset && now.painted -> PullBack.Painted
            began && !now.loading -> PullBack.Loaded
            else -> null
        }
    }

    companion object {
        /** ms after the release the page goes back up, the first sign having come [signAt] ms after it (null: none). */
        fun backAt(signAt: Long?): Long =
            (signAt ?: PullTokens.HAND_OFF_MS).coerceIn(PullTokens.MIN_SPIN_MS, PullTokens.HAND_OFF_MS)
    }
}
