package dev.nerzouille.koan.ui.overlays

import android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
import android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
import android.content.pm.ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
import android.view.Surface
import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The tour is always upright, and the phone goes back to the side it was on. */
@OptIn(ExperimentalCoroutinesApi::class)
class TourTurnTest {
    private val asked = mutableListOf<Int?>()
    private val turn = TourTurn { asked += it }

    private fun TestScope.phone(sideways: Boolean) {
        turn.sideways = sideways
        Snapshot.sendApplyNotifications()
        runCurrent()
    }

    private fun TestScope.tour(rotation: Int, autoRotate: Boolean) {
        turn.autoRotate = autoRotate
        phone(sideways = rotation != Surface.ROTATION_0)
        launch { turn.upright(rotation) }
        runCurrent()
        assertEquals("the sheet waits for the turn", rotation == Surface.ROTATION_0, turn.ready)
        phone(sideways = false)
        assertTrue(turn.ready)
        turn.closing()
        launch { turn.back() }
        runCurrent()
        assertFalse(turn.ready)
    }

    @Test
    fun `auto-rotate on, the phone decides after`() = runTest {
        tour(Surface.ROTATION_90, autoRotate = true)
        assertEquals(listOf(SCREEN_ORIENTATION_PORTRAIT, null), asked)
    }

    @Test
    fun `auto-rotate off, the same side is held, a second tour included, until Koan leaves`() = runTest {
        tour(Surface.ROTATION_90, autoRotate = false)
        assertEquals(listOf(SCREEN_ORIENTATION_PORTRAIT, SCREEN_ORIENTATION_LANDSCAPE), asked)
        asked.clear()
        tour(Surface.ROTATION_270, autoRotate = false)
        assertEquals(listOf(SCREEN_ORIENTATION_PORTRAIT, SCREEN_ORIENTATION_REVERSE_LANDSCAPE), asked)
        turn.away = true
        phone(sideways = true)
        assertEquals(null, asked.last())
    }

    @Test
    fun `auto-rotate back on frees it`() = runTest {
        tour(Surface.ROTATION_90, autoRotate = false)
        turn.autoRotate = true
        phone(sideways = true)
        assertEquals(null, asked.last())
    }

    @Test
    fun `already upright, nothing turns`() = runTest {
        tour(Surface.ROTATION_0, autoRotate = false)
        assertEquals(listOf(SCREEN_ORIENTATION_PORTRAIT, null), asked)
    }

    /** Its natural side is landscape: held upright, its display is already turned by a quarter. */
    @Test
    fun `a tablet held upright stays upright after`() = runTest {
        turn.autoRotate = false
        phone(sideways = false)
        launch { turn.upright(Surface.ROTATION_90) }
        runCurrent()
        assertTrue(turn.ready)
        turn.closing()
        launch { turn.back() }
        runCurrent()
        assertEquals(listOf(SCREEN_ORIENTATION_PORTRAIT, null), asked)
    }

    @Test
    fun `a window that can't turn shows it anyway`() = runTest {
        phone(sideways = true)
        launch { turn.upright(Surface.ROTATION_90) }
        advanceTimeBy(1_100)
        assertTrue(turn.ready)
    }
}
