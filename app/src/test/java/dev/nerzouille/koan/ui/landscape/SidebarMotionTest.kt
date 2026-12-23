package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.data.SidebarSide
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The tab list never jumps while the sidebar opens or closes (it did at the end, 2026-12-23). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
class SidebarMotionTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var state: SidebarState

    private fun show(essentials: Int = 0, tabs: Int = 1) = compose.setContent {
        KoanTheme(true) {
            val scope = rememberCoroutineScope()
            state = remember { SidebarState(scope) }
            val spaces = Fakes.spaces().map { space ->
                val card = space.stack.first()
                space.copy(
                    essentials = List(essentials) { card.copy(id = "essential-$it") }, pinned = emptyList(),
                    stack = List(tabs) { card.copy(id = "tab-$it", title = "Tab $it", active = false) },
                )
            }
            val pager = remember { SpacePager(0, scope) }
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.besideSidebar(state).testTag("page"))
                LandscapeSidebar(
                    state, spaces.first(), spaces, pager, remember { SpaceScrub(scope) }, activeId = null, host = "example.com",
                    onOpen = {}, onNewTab = {}, onSearch = {}, onMore = {}, onSettings = {}, onTabs = {}, onCloseCurrent = {},
                )
            }
        }
    }

    private fun top(): Float {
        val row = if (follow == null) compose.onNodeWithContentDescription("New tab") else compose.onNodeWithText(follow!!)
        return row.getUnclippedBoundsInRoot().top.value
    }

    /** The row watched: a tab's title, or New tab. */
    private var follow: String? = null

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
        val extra = LandscapeTokens.StackedToolsExtra.value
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

    /** On the right, the page and the panel's content follow the panel's edge, and end where they are laid out. */
    @Test
    fun `on the right it opens to the left`() {
        follow = "Tab 0"
        show(tabs = 3)
        compose.runOnUiThread { state.place(SidebarSide.Right, 0.dp, 0.dp) }
        compose.waitForIdle()
        fun edge() = compose.onNodeWithTag("page").getUnclippedBoundsInRoot().right
        fun row() = compose.onNodeWithText("Tab 0").getUnclippedBoundsInRoot().left - edge()
        val screen = compose.onRoot().getUnclippedBoundsInRoot().right
        assertEquals((screen - LandscapeTokens.CollapsedWidth).value, edge().value, 0.7f)
        val before = row()
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { state.toggle() }
        repeat(6) { compose.mainClock.advanceTimeByFrame() }
        assertEquals("the page's start stays", 0f, compose.onNodeWithTag("page").getUnclippedBoundsInRoot().left.value, 0.1f)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals((screen - LandscapeTokens.ExpandedWidth).value, edge().value, 0.7f)
        assertEquals("titles come in with the panel's edge", before.value, row().value, 8f)
    }

    private fun assertSmooth(path: List<Float>, travel: Float) {
        assertEquals("$path", travel, path.last() - path.first(), 0.7f)
        val most = path.zipWithNext { a, b -> abs(a - b) }.max()
        assertTrue("jumps ${most}dp in one frame: $path", most < maxOf(abs(travel) / 2, 1f))
    }

    @Test
    fun `with Essentials the rows slide by the little that is left, both ways`() {
        follow = "Tab 0"
        show(essentials = 4)
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        val travel = (essentialsHeight(4) - LandscapeTokens.StackedToolsExtra).value
        assertTrue("$travel", travel in 0f..16f)
        assertSmooth(tops(), travel)
        // On screen, not opened above the list's edge.
        assertTrue(top() > (LandscapeTokens.TopGap + LandscapeTokens.PillHeight + LandscapeTokens.EssentialHeight).value)
        assertSmooth(tops(), -travel)
    }

    /** The row cut by the list's bottom edge used to pop in once the sidebar was closed. */
    @Test
    fun `the list reaches its bottom edge all the way`() {
        show(essentials = 4, tabs = 14)
        compose.waitForIdle()
        fun rows() = (0 until 14).count { compose.onAllNodesWithText("Tab $it").fetchSemanticsNodes().isNotEmpty() }
        val closed = rows()
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { state.toggle() }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
        assertEquals(closed, rows())
    }

    @Test
    fun `a scrolled list only slides by the stacked button`() {
        follow = "Tab 9"
        show(essentials = 4, tabs = 14)
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(8)
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        assertSmooth(tops(), -LandscapeTokens.StackedToolsExtra.value)
        assertSmooth(tops(), LandscapeTokens.StackedToolsExtra.value)
    }

    @Test
    fun `the page runs to the screen's edge, whichever side the hole is on`() {
        show()
        compose.waitForIdle()
        fun page() = compose.onNodeWithTag("page").getUnclippedBoundsInRoot()
        val screen = compose.onRoot().getUnclippedBoundsInRoot()
        val plain = page()
        assertEquals(screen.right.value, plain.right.value, 0.7f)
        // Turned: the hole on the sidebar's side moves its content, so the page starts further in.
        compose.runOnUiThread { state.cutout = 36.dp }
        compose.waitForIdle()
        assertEquals(screen.right.value, page().right.value, 0.7f)
        assertEquals((plain.left + 28.dp).value, page().left.value, 0.7f)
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
        assertEquals((plain + 28.dp).value, state.width().value, 0.01f)
        assertEquals(state.width().value, state.pageInset.value, 0.01f)
        compose.runOnUiThread { state.cutout = 8.dp }
        assertEquals(plain.value, state.width().value, 0.01f)
    }

    /** With the tab counter beside it, the address still has 180dp (the owner's condition for having one). */
    @Test
    fun `expanded, the address pill is at least 180dp wide`() {
        show()
        compose.runOnIdle { state.toggle() }
        compose.waitForIdle()
        val width = checkNotNull(state.pill()).size.width / compose.density.density
        assertTrue("$width dp", width >= 180f)
    }
}
