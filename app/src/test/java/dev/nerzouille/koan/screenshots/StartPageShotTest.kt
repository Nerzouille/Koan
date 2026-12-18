package dev.nerzouille.koan.screenshots

import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import dev.nerzouille.koan.ui.bar.barZone
import dev.nerzouille.koan.ui.start.StartPage
import dev.nerzouille.koan.ui.start.StartPageShot
import dev.nerzouille.koan.ui.theme.KoanTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The start page's own copy for the blurred search backdrop (StartPageShot): a small image of it
 * as last drawn. The golden tests never draw between frames (only when they capture), so the
 * container goldens show the flat-scrim fallback on the start page; this test draws once, then
 * takes the copy.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = GOLDEN_SCREEN)
class StartPageShotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `a quarter-size copy of the start page as drawn`() {
        val shot = StartPageShot()
        compose.setContent {
            KoanTheme(dark = true) {
                StartPage(
                    open = true,
                    space = Fakes.spaces()[0],
                    bottom = barZone(overview = false),
                    onOpenTab = {},
                    onDismiss = {},
                    shot = shot,
                )
            }
        }
        val drawn = compose.onRoot().captureToImage()
        val clock = CountingClock()
        val small = runBlocking(clock) { shot.take(4) }
        assertNotNull("no copy after a draw", small)
        // On a device a copy taken in the frame of the first recording is empty: one frame passes.
        assertTrue("copied without waiting a frame", clock.frames >= 1)
        assertEquals(drawn.width / 4, small!!.width)
        assertEquals(drawn.height / 4, small.height)
        // The dark Base, not an empty (transparent) image.
        val corner = small.toPixelMap()[0, 0]
        assertTrue("the copy is empty: $corner", corner.alpha > 0.99f && corner.red < 0.2f)
    }

    @Test
    fun `nothing before the start page is shown`() {
        assertNull(runBlocking(CountingClock()) { StartPageShot().take(4) })
    }

    /** Frames on demand, counted. */
    private class CountingClock : MonotonicFrameClock {
        var frames = 0

        override suspend fun <R> withFrameNanos(onFrame: (frameTimeNanos: Long) -> R): R {
            frames++
            return onFrame(frames * FRAME_NANOS)
        }
    }

    private companion object {
        const val FRAME_NANOS = 16_666_667L
    }
}
