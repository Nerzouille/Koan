package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.PagerTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What moves in the sidebar: the tools between its two widths, a closed tab, the colour under a swipe. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
class SidebarTransitionsTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var state: SidebarState
    private var ids by mutableStateOf(emptyList<String>())

    private fun show(tabs: Int, expanded: Boolean = true) {
        ids = List(tabs) { "tab-$it" }
        compose.setContent {
            KoanTheme(true) {
                val scope = rememberCoroutineScope()
                state = remember { SidebarState(scope, startExpanded = expanded) }
                val space = Fakes.spaces().first().let { s ->
                    val card = s.stack.first().copy(active = false)
                    s.copy(essentials = emptyList(), pinned = emptyList(), stack = ids.map { card.copy(id = it, title = it) })
                }
                Box(Modifier.fillMaxSize()) {
                    LandscapeSidebar(
                        state, space, listOf(space), remember { SpacePager(0, scope) }, remember { SpaceScrub(scope) },
                        activeId = null, host = "example.com",
                        onOpen = {}, onNewTab = {}, onSearch = {}, onMore = {}, onSettings = {}, onTabs = {}, onCloseCurrent = {},
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
    }

    private fun top(title: String) = compose.onNodeWithText(title).getUnclippedBoundsInRoot().top.value

    private fun close(id: String) {
        compose.runOnUiThread { ids = ids - id }
        compose.mainClock.advanceTimeByFrame()
    }

    private fun assertOneWay(path: List<Float>) {
        val steps = path.zipWithNext { a, b -> b - a }
        assertTrue("overshoots: $path", steps.all { it <= 0.01f } || steps.all { it >= -0.01f })
        assertTrue("jumps: $path", steps.all { kotlin.math.abs(it) < ROW / 3 })
    }

    @Test
    fun `a closed tab's rows all come up together, without a jump or an overshoot`() {
        show(tabs = 5)
        val before = listOf("tab-2", "tab-1").map(::top)
        val frames = mutableListOf(before)
        close("tab-3")
        repeat(FRAMES) {
            frames += listOf(top("tab-2"), top("tab-1"))
            compose.mainClock.advanceTimeByFrame()
        }
        assertOneWay(frames.map { it[0] })
        assertTrue("not together: $frames", frames.all { kotlin.math.abs(it[1] - it[0] - ROW) < 0.7f })
        assertEquals(before[0] - ROW, top("tab-2"), 0.7f)
        assertEquals("the closed row is gone", 0, compose.onAllNodesWithText("tab-3", useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    @Test
    fun `two tabs closed one after the other`() {
        show(tabs = 6)
        val before = top("tab-1")
        val path = mutableListOf(before)
        close("tab-4")
        repeat(4) { path += top("tab-1"); compose.mainClock.advanceTimeByFrame() }
        close("tab-3")
        repeat(FRAMES) { path += top("tab-1"); compose.mainClock.advanceTimeByFrame() }
        assertOneWay(path)
        assertEquals(before - 2 * ROW, path.last(), 0.7f)
    }

    /** Nothing left below: the rows above come down, instead of a gap that closes with a jump. */
    @Test
    fun `at the end of a scrolled list nothing jumps`() {
        show(tabs = 12)
        toTheEnd()
        val end = top("tab-0")
        val path = mutableListOf(top("tab-3"))
        close("tab-1")
        repeat(FRAMES) {
            path += top("tab-3")
            compose.mainClock.advanceTimeByFrame()
            assertEquals("the last row left its place", end, top("tab-0"), 1f)
        }
        assertOneWay(path)
        assertEquals(path.first() + ROW, path.last(), 1f)
    }

    @Test
    fun `closing the last row of a scrolled list, those above come down`() {
        show(tabs = 12)
        toTheEnd()
        val path = mutableListOf(top("tab-3"))
        close("tab-0")
        repeat(FRAMES) { path += top("tab-3"); compose.mainClock.advanceTimeByFrame() }
        assertOneWay(path)
        assertEquals(path.first() + ROW, path.last(), 1f)
    }

    @Test
    fun `closing the newest tab, the others come up under New tab, which stays`() {
        show(tabs = 5)
        val new = newTab()
        val before = top("tab-3")
        val path = mutableListOf(before)
        close("tab-4")
        repeat(FRAMES) {
            path += top("tab-3")
            compose.mainClock.advanceTimeByFrame()
            assertEquals(new, newTab(), 0.01f)
        }
        assertOneWay(path)
        assertEquals(before - ROW, path.last(), 0.7f)
    }

    private fun newTab() = compose.onNodeWithContentDescription("New tab").getUnclippedBoundsInRoot().top.value

    private fun toTheEnd() {
        compose.mainClock.autoAdvance = true
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(LAST)
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
    }

    @Test
    fun `the room a list has`() {
        fun of(under: Float, over: Float) = ListRoom.of(48f, under, over).let { it.up to it.down }
        assertEquals("plenty below", 48f to 0f, of(100f, 0f))
        assertEquals("at the end", 0f to 48f, of(0f, 300f))
        assertEquals("a bit of both", 20f to 28f, of(20f, 300f))
        assertEquals("shorter than its place", 48f to 0f, of(-80f, 0f))
    }

    @Test
    fun `the pill and the menu button never meet on the way`() {
        for (i in 0..100) {
            val open = i / 100f
            val clear = (BarTokens.IconTouch - LandscapeTokens.Glyph) / 2
            val beside = ToolsPlace.moreX(open) + clear >= ToolsPlace.pillEnd(open)
            val below = ToolsPlace.moreY(open) + BarTokens.IconTouch / 2 >= (BarTokens.IconTouch + ToolsPlace.pillHeight(open)) / 2
            assertTrue("at $open", beside || below)
        }
        assertEquals(ToolsPlace.pillEnd(1f) + BarTokens.RowGap, ToolsPlace.tabsX(1f))
    }

    @Test
    fun `there is one search button and one menu button all along`() {
        show(tabs = 2, expanded = false)
        val more = mutableListOf(compose.onNodeWithContentDescription("More").getUnclippedBoundsInRoot())
        compose.runOnUiThread { state.toggle() }
        repeat(FRAMES) {
            compose.mainClock.advanceTimeByFrame()
            more += compose.onNodeWithContentDescription("More").getUnclippedBoundsInRoot()
        }
        assertOneWay(more.map { it.top.value })
        assertTrue("$more", more.zipWithNext { a, b -> b.left - a.left }.all { it.value >= -0.01f })
    }

    @Test
    fun `the colour is the pager's place between two spaces`() {
        val pager = SpacePager(1, CoroutineScope(Dispatchers.Unconfined)).apply { count = 3; pageWidthPx = 100f }
        val colors = listOf(Color.Red, Color.Black, Color.White)
        assertEquals(Color.Black, turningColor(pager, colors))
        pager.grab()
        pager.dragBy(-50f)
        assertEquals(androidx.compose.ui.graphics.lerp(Color.Black, Color.White, 0.5f), turningColor(pager, colors))
        pager.dragBy(125f)
        assertEquals(androidx.compose.ui.graphics.lerp(Color.Red, Color.Black, 0.25f).red, turningColor(pager, colors).red, 0.01f)
    }

    /** Every event used to hold back a place already held back: the end never gave (2026-12-23). */
    @Test
    fun `past the first space the drag stretches as far in ten events as in one`() {
        fun pager() = SpacePager(0, CoroutineScope(Dispatchers.Unconfined)).apply { count = 3; pageWidthPx = 100f; grab() }
        val once = pager().apply { dragBy(50f) }
        val steps = pager().apply { repeat(10) { dragBy(5f) } }
        assertEquals(-0.5f * PagerTokens.RUBBER_BAND, once.pos, 0.001f)
        assertEquals(once.pos, steps.pos, 0.001f)
        steps.dragBy(-50f)
        assertEquals("back under the finger", 0f, steps.pos, 0.001f)
    }

    private companion object {
        const val ROW = 48f
        const val FRAMES = 60
        const val LAST = 13
    }
}
