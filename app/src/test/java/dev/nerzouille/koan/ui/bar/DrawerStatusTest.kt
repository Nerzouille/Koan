package dev.nerzouille.koan.ui.bar

import org.junit.Assert.assertEquals
import org.junit.Test

/** What the drawer says about the sync. */
class DrawerStatusTest {
    @Test
    fun `before the first sync it says so, in English`() {
        assertEquals("Not synced yet · Sync now" to false, DrawerStatus.Synced(0L).label())
        assertEquals("Offline · not synced yet" to true, DrawerStatus.Synced(0L, offline = true).label())
    }

    @Test
    fun `after one it says when`() {
        assertEquals("Synced just now · Sync now" to false, DrawerStatus.Synced(System.currentTimeMillis()).label())
    }
}
