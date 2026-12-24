package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.data.LandscapeLayout
import dev.nerzouille.koan.data.SidebarSide
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** lab/landscape: the rail, its button and its drawer, under a finger. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land-xhdpi")
class RailTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var state: SidebarState
    private lateinit var pager: SpacePager
    private lateinit var drawer: RailDrawerState
    private val done = mutableListOf<String>()

    /** Two spaces: tab-0 … tab-2 (tab-2 current, at the top), and one tab in the other. */
    private fun show(layout: LandscapeLayout = LandscapeLayout.RailDrawer, side: SidebarSide = SidebarSide.Left) {
        compose.setContent {
            KoanTheme(true) {
                val scope = rememberCoroutineScope()
                state = remember { SidebarState(scope, startExpanded = true).apply { place(side, 0.dp, 0.dp) } }
                LaunchedEffect(Unit) { state.restore(expanded = true, layout) }
                state.canArm = { true }
                drawer = remember { RailDrawerState(scope) }
                pager = remember { SpacePager(0, scope).apply { count = 2; pageWidthPx = 2000f } }
                val base = Fakes.spaces().take(2)
                fun SpaceModel.with(vararg ids: String) = copy(
                    essentials = emptyList(), pinned = emptyList(),
                    stack = ids.map { stack.first().copy(id = it, title = it, active = false, pinned = false) },
                )
                val spaces = listOf(base[0].with("tab-0", "tab-1", "tab-2"), base[1].with("other"))
                val scrub = remember { SpaceScrub(scope) }
                val actions = SidebarTabActions(
                    of = { listOf(TabAction.Close) }, run = { card, action -> done += "$action ${card.id}" },
                    onReorderTabs = null, onReorderPins = null,
                )
                Box(Modifier.fillMaxSize().testTag("screen")) {
                    LandscapeSidebar(
                        state, spaces[pager.target], spaces, pager, scrub, activeId = "tab-2", host = "example.com",
                        onOpen = { done += "open $it" }, onNewTab = {}, onSearch = {}, onMore = {}, onSettings = {},
                        onTabs = { done += "overview" }, onCloseCurrent = { done += "close current" }, tabActions = actions,
                        drawer = drawer.takeIf { layout == LandscapeLayout.RailDrawer },
                    )
                    Box(Modifier.besideSidebar(state).besideDrawer(drawer, state.onRight).testTag("toast"))
                    if (layout == LandscapeLayout.RailDrawer) {
                        RailDrawer(
                            drawer, state, spaces[pager.target], spaces, pager, scrub, activeId = "tab-2",
                            onOpen = { done += "open $it" }, onNewTab = { done += "new" },
                            onCloseCurrent = { done += "close current" }, tabActions = actions,
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun px(dp: Float) = dp * compose.density.density

    private fun swipe(x: Float, y: Float, dx: Float = 0f, dy: Float = 0f) {
        compose.onNodeWithTag("screen").performTouchInput {
            down(Offset(px(x), px(y)))
            repeat(STEPS) { moveBy(Offset(px(dx) / STEPS, px(dy) / STEPS), delayMillis = 32) }
            advanceEventTime(200)
            up()
        }
        compose.waitForIdle()
    }

    private fun tap(x: Float, y: Float) {
        compose.onNodeWithTag("screen").performTouchInput {
            down(Offset(px(x), px(y)))
            up()
        }
        compose.waitForIdle()
    }

    private val firstRow = LandscapeTokens.TopGap.value + 96f + LandscapeTokens.ListGap.value + 24f

    @Test
    fun `the rail has search, more, the tabs and one button`() {
        show(LandscapeLayout.RailOverview)
        assertEquals(LandscapeTokens.CollapsedWidth, state.width())
        compose.onAllNodesWithContentDescription("New tab").assertCountEquals(0)
        compose.onAllNodesWithContentDescription("Expand sidebar").assertCountEquals(0)
        compose.onNodeWithContentDescription("Work, 3 tabs").performClick()
        assertEquals(listOf("overview"), done)
        val button = compose.onNodeWithContentDescription("Work, 3 tabs").getUnclippedBoundsInRoot()
        assertTrue("$button", button.right - button.left >= 48.dp && button.bottom - button.top >= 48.dp)
    }

    @Test
    fun `the released sidebar keeps its arrow, its New tab and its width`() {
        show(LandscapeLayout.Expanded)
        assertEquals(LandscapeTokens.ExpandedWidth, state.width())
        compose.onNodeWithContentDescription("Collapse sidebar").assertExists()
        compose.onNodeWithContentDescription("New tab").assertExists()
        tap(36f, 200f)
        assertFalse(done.any { it.startsWith("close") })
    }

    @Test
    fun `a swipe on the button changes space, up or to the left for the next one`() {
        show(LandscapeLayout.RailOverview)
        val y = 411f - 30f
        swipe(36f, y, dy = -60f)
        assertEquals(1, pager.settled)
        swipe(36f, y - 20f, dy = 60f)
        assertEquals(0, pager.settled)
        swipe(55f, y, dx = -50f)
        assertEquals(1, pager.settled)
        assertTrue("$done", done.isEmpty())
    }

    @Test
    fun `the current tab closes with a second tap, within two seconds`() {
        show(LandscapeLayout.RailOverview)
        tap(36f, firstRow)
        assertEquals("tab-2", state.armed)
        assertTrue(done.isEmpty())
        tap(36f, firstRow)
        assertEquals(listOf("close current"), done)
        assertEquals(null, state.armed)
    }

    @Test
    fun `left alone, its icon comes back`() {
        show(LandscapeLayout.RailOverview)
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("screen").performTouchInput {
            down(Offset(px(36f), px(firstRow)))
            up()
        }
        compose.mainClock.advanceTimeBy(LandscapeTokens.ARMED_MS - 500)
        assertEquals("tab-2", state.armed)
        compose.mainClock.advanceTimeBy(1_000)
        assertEquals(null, state.armed)
        assertTrue(done.isEmpty())
    }

    @Test
    fun `another tab opens at once`() {
        show(LandscapeLayout.RailOverview)
        tap(36f, firstRow + 48f)
        assertEquals(listOf("open tab-1"), done)
    }

    @Test
    fun `a swipe toward the page brings the drawer, the page keeps its size`() {
        show()
        val page = state.pageInset
        swipe(40f, 200f, dx = 150f)
        assertTrue(drawer.open)
        assertEquals(1f, drawer.progress, 0.01f)
        assertEquals(page, state.pageInset)
        swipe(300f, 200f, dx = -150f)
        assertFalse(drawer.open)
    }

    @Test
    fun `a toast stands next to the open drawer, not over its spaces`() {
        show()
        val before = compose.onNodeWithTag("toast").getUnclippedBoundsInRoot()
        assertEquals(LandscapeTokens.CollapsedWidth, before.left)
        swipe(40f, 200f, dx = 150f)
        val beside = compose.onNodeWithTag("toast").getUnclippedBoundsInRoot()
        assertTrue("$beside", beside.left >= before.left + LandscapeTokens.ExpandedWidth)
    }

    @Test
    fun `a short pull goes back`() {
        show()
        swipe(40f, 200f, dx = 50f)
        assertFalse(drawer.open)
        assertEquals(0f, drawer.progress, 0.01f)
    }

    @Test
    fun `it closes on a choice, and on a tap on the page`() {
        show()
        swipe(40f, 200f, dx = 150f)
        // In the drawer: New tab, then tab-2, tab-1…
        compose.onAllNodesWithText("tab-1")[1].performClick()
        compose.waitForIdle()
        assertEquals(listOf("open tab-1"), done)
        assertFalse(drawer.open)
        swipe(40f, 200f, dx = 150f)
        tap(700f, 200f)
        assertFalse(drawer.open)
    }

    @Test
    fun `a row closes with its cross, or a swipe away from the rail, and the drawer stays`() {
        show()
        swipe(40f, 200f, dx = 150f)
        compose.onAllNodesWithContentDescription("Close tab").assertCountEquals(3)
        compose.onAllNodesWithContentDescription("Close tab")[2].performClick()
        val row = compose.onAllNodesWithText("tab-1")[1].getUnclippedBoundsInRoot()
        swipe(150f, (row.top.value + row.bottom.value) / 2, dx = 200f)
        assertEquals(listOf("Close tab-0", "Close tab-1"), done)
        assertTrue(drawer.open)
    }

    @Test
    fun `on the right it is all the other way round`() {
        show(side = SidebarSide.Right)
        swipe(891f - 40f, 200f, dx = -150f)
        assertTrue(drawer.open)
        val row = compose.onAllNodesWithText("tab-1")[1].getUnclippedBoundsInRoot()
        assertTrue("$row", row.left > 400.dp)
        swipe(700f, (row.top.value + row.bottom.value) / 2, dx = -200f)
        assertEquals(listOf("Close tab-1"), done)
    }

    private companion object {
        const val STEPS = 12
    }
}
