package dev.nerzouille.koan.ui.browser

import dev.nerzouille.koan.ui.theme.PullTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** After a release: at least MIN_SPIN_MS, back up on the first sign the reload shows, at most HAND_OFF_MS. */
class PullTimingTest {
    private val page = PullSeen("https://example.com/", painted = true, loading = false, error = false)

    @Test fun `the band always stays at least the minimum, even for an instant reload`() {
        assertEquals(PullTokens.MIN_SPIN_MS, PullTiming.backAt(0L))
        assertEquals(PullTokens.MIN_SPIN_MS, PullTiming.backAt(120L))
        assertEquals(500L, PullTokens.MIN_SPIN_MS)
    }

    @Test fun `a sign after the minimum sends it back up at once`() {
        assertEquals(800L, PullTiming.backAt(800L))
    }

    @Test fun `nothing by the hand-off, it goes back up anyway`() {
        assertEquals(PullTokens.HAND_OFF_MS, PullTiming.backAt(null))
        assertEquals(PullTokens.HAND_OFF_MS, PullTiming.backAt(4000L))
        assertEquals(1500L, PullTokens.HAND_OFF_MS)
    }

    @Test fun `the old page's paint doesn't count, the new document's does`() {
        val t = PullTiming(page)
        assertNull(t.see(page))
        assertNull(t.see(page.copy(loading = true)))
        assertNull(t.see(page.copy(loading = true, painted = false)))
        assertEquals(PullBack.Painted, t.see(page.copy(loading = true, painted = true)))
    }

    @Test fun `an error page that wasn't there before`() {
        assertEquals(PullBack.Error, PullTiming(page).see(page.copy(loading = true, error = true)))
        val onError = page.copy(error = true)
        assertNull(PullTiming(onError).see(onError.copy(loading = true)))
    }

    @Test fun `the tab navigates`() {
        assertEquals(PullBack.Navigated, PullTiming(page).see(page.copy(url = "https://example.org/")))
    }

    @Test fun `a load that began and ended, even with no paint seen`() {
        val t = PullTiming(page)
        assertNull(t.see(page.copy(loading = true)))
        assertEquals(PullBack.Loaded, t.see(page))
    }

    @Test fun `a load that never began is no sign`() {
        val t = PullTiming(page)
        repeat(5) { assertNull(t.see(page)) }
    }
}
