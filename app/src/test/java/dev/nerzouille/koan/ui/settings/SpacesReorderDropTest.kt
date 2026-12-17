package dev.nerzouille.koan.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import dev.nerzouille.koan.ui.theme.KoanTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Settings › Spaces drops: a row dropped back looks exactly as before (no highlight left), and a
 * new order stays on screen while Room writes it (no flash back to an old or half-written order).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class SpacesReorderDropTest {
    @get:Rule
    val compose = createComposeRule()

    private val items = listOf(
        SpaceItem("{a}", "Alpha", "", emptyList(), zen = false, tabs = 0),
        SpaceItem("{b}", "Beta", "", emptyList(), zen = false, tabs = 0),
    )

    private fun ImageBitmap.differingPixels(other: ImageBitmap): Int {
        val a = toPixelMap()
        val b = other.toPixelMap()
        var n = 0
        for (y in 0 until height) for (x in 0 until width) if (a[x, y] != b[x, y]) n++
        return n
    }

    @Test
    fun aRowDroppedInPlaceLeavesNoHighlight() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            KoanTheme(dark = false) { SpacesPage(SpacesUi(items, onNew = {}, onOpen = {}, onReorder = {}), on = true, onBack = {}) }
        }
        compose.mainClock.advanceTimeBy(SETTLE_MS)
        val before = compose.onRoot().captureToImage()
        compose.onNodeWithText("Alpha").performTouchInput {
            down(center)
            advanceEventTime(HOLD_MS)
            // One row down and back, a step a frame, then let go where it started.
            repeat(STEPS) {
                moveBy(androidx.compose.ui.geometry.Offset(0f, height / 4f))
                advanceEventTime(FRAME_MS)
            }
            repeat(STEPS) {
                moveBy(androidx.compose.ui.geometry.Offset(0f, -height / 4f))
                advanceEventTime(FRAME_MS)
            }
            up()
        }
        compose.mainClock.advanceTimeBy(SETTLE_MS)
        assertEquals(0, before.differingPixels(compose.onRoot().captureToImage()))
    }

    /**
     * Every frame of a drop, and after it: no grey on the row where it was plain before (a pressed
     * highlight, or the lift's shadow showing through the row as it lands).
     */
    @Test
    fun noHighlightOnTheRowWhileItLandsOrAfter() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            KoanTheme(dark = false) { SpacesPage(SpacesUi(items, onNew = {}, onOpen = {}, onReorder = {}), on = true, onBack = {}) }
        }
        compose.mainClock.advanceTimeBy(SETTLE_MS)
        val row = compose.onNodeWithText("Alpha").fetchSemanticsNode().boundsInRoot
        val before = compose.onRoot().captureToImage().toPixelMap()
        compose.onNodeWithText("Alpha").performTouchInput {
            down(center)
            advanceEventTime(HOLD_MS)
            repeat(STEPS) {
                moveBy(androidx.compose.ui.geometry.Offset(0f, height / 4f))
                advanceEventTime(FRAME_MS)
            }
            repeat(STEPS) {
                moveBy(androidx.compose.ui.geometry.Offset(0f, -height / 4f))
                advanceEventTime(FRAME_MS)
            }
            up()
        }
        val greyFrames = (0 until LANDING_FRAMES).map {
            compose.mainClock.advanceTimeByFrame()
            greyPixels(before, compose.onRoot().captureToImage().toPixelMap(), row)
        }
        assertEquals("grey pixels on the row, frame by frame: $greyFrames", 0, greyFrames.max())
    }

    /** Pixels of the row band, away from any text, darker than before by a highlight's worth. */
    private fun greyPixels(before: PixelMap, now: PixelMap, row: androidx.compose.ui.geometry.Rect): Int {
        fun lum(c: androidx.compose.ui.graphics.Color) = 0.299f * c.red + 0.587f * c.green + 0.114f * c.blue
        // Inside the row itself (a lift shadow falls around it, never on it); text excluded below.
        val x0 = (before.width * 0.1f).toInt()
        val x1 = (before.width * 0.9f).toInt()
        // Its top and bottom fifth left out: the landing row is still a little larger and lower.
        val top = (row.top + row.height / 5).toInt().coerceAtLeast(0)
        val bottom = (row.bottom - row.height / 5).toInt().coerceAtMost(before.height - 1)
        fun nearText(x: Int, y: Int): Boolean {
            for (dy in -TEXT_MARGIN..TEXT_MARGIN) for (dx in -TEXT_MARGIN..TEXT_MARGIN) {
                val px = (x + dx).coerceIn(0, before.width - 1)
                val py = (y + dy).coerceIn(0, before.height - 1)
                if (lum(before[px, py]) < TEXT_LUM) return true
            }
            return false
        }
        var n = 0
        for (y in top..bottom step 2) for (x in x0..x1 step 2) {
            if (lum(before[x, y]) - lum(now[x, y]) > GREY_STEP && !nearText(x, y)) n++
        }
        return n
    }

    /** Top of each row, by name, in the order they're drawn top to bottom. */
    private fun shownOrder(names: List<String>) =
        names.sortedBy { compose.onNodeWithText(it).fetchSemanticsNode().positionInRoot.y }

    @Test
    fun aNewOrderStaysWhileRoomWritesIt() {
        val three = items + SpaceItem("{c}", "Gamma", "", emptyList(), zen = false, tabs = 0)
        var shown by mutableStateOf(three)
        val frames = mutableListOf<List<String>>()
        compose.mainClock.autoAdvance = false
        compose.setContent {
            KoanTheme(dark = false) {
                // Room as the per-row writes made it emit: Alpha moved under Beta only, then the whole new order.
                SpacesPage(SpacesUi(shown, onNew = {}, onOpen = {}, onReorder = { }), on = true, onBack = {})
            }
        }
        compose.mainClock.advanceTimeBy(SETTLE_MS)
        val names = three.map { it.name }
        compose.onNodeWithText("Alpha").performTouchInput {
            down(center)
            advanceEventTime(HOLD_MS)
            // Two rows down: Alpha goes last.
            repeat(STEPS) {
                moveBy(androidx.compose.ui.geometry.Offset(0f, height / 4f))
                advanceEventTime(FRAME_MS)
            }
            up()
        }
        // Every frame of the drop, then Room's half-written order, then its final one.
        repeat(DROP_FRAMES) {
            compose.mainClock.advanceTimeByFrame()
            frames += shownOrder(names)
        }
        shown = listOf(three[1], three[0], three[2])
        repeat(DROP_FRAMES) {
            compose.mainClock.advanceTimeByFrame()
            frames += shownOrder(names)
        }
        shown = listOf(three[1], three[2], three[0])
        compose.mainClock.advanceTimeBy(SETTLE_MS)
        frames += shownOrder(names)
        val expected = listOf("Beta", "Gamma", "Alpha")
        frames.forEachIndexed { i, f -> assertEquals("frame $i", expected, f) }
    }

    @Test
    fun aSecondDragMovesTheRowUnderTheFinger() {
        val three = items + SpaceItem("{c}", "Gamma", "", emptyList(), zen = false, tabs = 0)
        var shown by mutableStateOf(three)
        val saved = mutableListOf<List<String>>()
        compose.setContent {
            KoanTheme(dark = false) {
                // Room catching up at once with each new order.
                SpacesPage(
                    SpacesUi(shown, onNew = {}, onOpen = {}, onReorder = { ids ->
                        saved += ids
                        shown = ids.map { id -> three.first { it.uuid == id } }
                    }),
                    on = true,
                    onBack = {},
                )
            }
        }
        compose.waitForIdle()
        // Gamma held and let go in place first: its gesture starts now, with today's order.
        dragRows("Gamma", 0f)
        // Alpha to the end: Beta, Gamma, Alpha. Then Gamma (now in the middle) to the top.
        dragRows("Alpha", 2f)
        dragRows("Gamma", -1f)
        assertEquals(listOf(listOf("{b}", "{c}", "{a}"), listOf("{c}", "{b}", "{a}")), saved)
    }

    /** Holds row [name] and drags it [rows] rows (down > 0), then lets go. */
    private fun dragRows(name: String, rows: Float) {
        compose.onNodeWithText(name).performTouchInput {
            down(center)
            advanceEventTime(HOLD_MS)
            repeat(STEPS) {
                moveBy(androidx.compose.ui.geometry.Offset(0f, rows * height / STEPS * ROW_TO_TEXT))
                advanceEventTime(FRAME_MS)
            }
            up()
        }
        compose.mainClock.advanceTimeBy(SETTLE_MS)
        compose.waitForIdle()
    }

    private companion object {
        const val LANDING_FRAMES = 40
        const val GREY_STEP = 0.06f
        const val TEXT_LUM = 0.6f
        const val TEXT_MARGIN = 14
        /** The text node is about a third of the row's height (the row: 52 dp, its text ~20). */
        const val ROW_TO_TEXT = 2.6f
        const val DROP_FRAMES = 6
        const val HOLD_MS = 1_000L
        const val FRAME_MS = 16L
        const val STEPS = 8
        const val SETTLE_MS = 3_000L
    }
}
