package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.KoanTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

/** The tab list never jumps while the sidebar opens or closes (it did at the end, 2026-12-23). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
class SidebarMotionTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var state: SidebarState

    private fun show() = compose.setContent {
        KoanTheme(true) {
            val scope = rememberCoroutineScope()
            state = remember { SidebarState(scope) }
            // No Essentials: they come and go with the expanded list on purpose.
            val spaces = Fakes.spaces().map { it.copy(essentials = emptyList(), pinned = emptyList(), stack = it.stack.take(1)) }
            val pager = remember { SpacePager(0, scope) }
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.besideSidebar(state).testTag("page"))
                LandscapeSidebar(
                    state, spaces.first(), spaces, pager, remember { SpaceScrub(scope) }, activeId = null, host = "example.com",
                    onOpen = {}, onNewTab = {}, onSearch = {}, onMore = {}, onCloseCurrent = {},
                )
            }
        }
    }

    private fun top() = compose.onNodeWithContentDescription("New tab").getUnclippedBoundsInRoot().top.value

    /** The list's place on every frame of one toggle, until it has settled. */
    private fun tops(): List<Float> {
        val seen = mutableListOf(top())
        compose.runOnUiThread { state.toggle() }
        var frames = 0
        do {
            compose.mainClock.advanceTimeByFrame()
            seen += top()
        } while (state.moving && ++frames < 300)
        repeat(3) { compose.mainClock.advanceTimeByFrame(); seen += top() }
        assertTrue("never settled", !state.moving)
        return seen
    }

    @Test
    fun `the list slides, it never jumps`() {
        show()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        val extra = dev.nerzouille.koan.ui.theme.LandscapeTokens.StackedToolsExtra.value
        val open = tops()
        val close = tops()
        assertEquals("opening moves the list up by the stacked button", extra, open.first() - open.last(), 0.7f)
        assertEquals("closing puts it back", open.first(), close.last(), 0.7f)
        listOf(open, close).forEach { path ->
            val end = path.takeLast(8).zipWithNext { a, b -> abs(a - b) }.max()
            val most = path.zipWithNext { a, b -> abs(a - b) }.max()
            assertTrue("jumps ${end}dp at the end: $path", end < 1f)
            assertTrue("jumps ${most}dp in one frame: $path", most < extra / 2)
        }
    }

    @Test
    fun `the page stops before the hole on its side, live, and the sidebar stays`() {
        show()
        compose.waitForIdle()
        fun page() = compose.onNodeWithTag("page").getUnclippedBoundsInRoot()
        val plain = page()
        compose.runOnUiThread { state.pageCutout = 36.dp }
        compose.waitForIdle()
        assertEquals((plain.right - 36.dp).value, page().right.value, 0.7f)
        assertEquals(plain.left.value, page().left.value, 0.7f)
        // Turned to the other side: the page gets the strip back, the sidebar's content moves.
        compose.runOnUiThread {
            state.pageCutout = 0.dp
            state.cutout = 36.dp
        }
        compose.waitForIdle()
        assertEquals(plain.right.value, page().right.value, 0.7f)
        assertEquals((plain.left + 24.dp).value, page().left.value, 0.7f)
    }

    @Test
    fun `a second toggle on the way keeps the motion going`() {
        show()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { state.toggle() }
        repeat(5) { compose.mainClock.advanceTimeByFrame() }
        compose.runOnUiThread { state.toggle() }
        repeat(2) { compose.mainClock.advanceTimeByFrame() }
        assertTrue(state.moving)
        compose.mainClock.advanceTimeBy(3_000)
        assertTrue(!state.moving && !state.expanded)
        assertEquals(0f, state.open, 0.001f)
    }

    @Test
    fun `the camera hole widens the panel, not past the edge margin it already has`() {
        show()
        compose.waitForIdle()
        val plain = state.width()
        compose.runOnUiThread { state.cutout = 36.dp }
        assertEquals((plain + 24.dp).value, state.width().value, 0.01f)
        assertEquals(state.width().value, state.pageInset.value, 0.01f)
        compose.runOnUiThread { state.cutout = 8.dp }
        assertEquals(plain.value, state.width().value, 0.01f)
    }
}
