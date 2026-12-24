package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.click
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.KoanTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The landscape sidebar under a finger: hold, drag, swipe. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
class SidebarTouchTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var state: SidebarState
    private lateinit var pager: SpacePager
    private val opened = mutableListOf<String>()
    private val orders = mutableListOf<List<String>>()
    private val tools = mutableListOf<String>()
    private val ran = mutableListOf<Pair<String, TabAction>>()

    /** Two spaces; the first one's tabs in the order last dropped, as Room gives it back. */
    private fun show(expanded: Boolean = true, tabs: Int = 4) = compose.setContent {
        KoanTheme(true) {
            val scope = rememberCoroutineScope()
            state = remember { SidebarState(scope, startExpanded = expanded) }
            var order by remember { mutableStateOf(List(tabs) { "tab-$it" }) }
            val base = Fakes.spaces().take(2)
            fun SpaceModel.with(ids: List<String>) = copy(
                essentials = emptyList(), pinned = emptyList(),
                stack = ids.map { stack.first().copy(id = it, title = it, active = false, pinned = false) },
            )
            val spaces = listOf(base[0].with(order), base[1].with(listOf("other")))
            pager = remember { SpacePager(0, scope).apply { count = 2; pageWidthPx = 2000f } }
            val actions = SidebarTabActions(
                of = { listOf(TabAction.Pin, TabAction.AddEssential, TabAction.Close) },
                run = { card, action -> ran += card.id to action },
                onReorderTabs = { orders += it; order = it }, onReorderPins = null,
            )
            Box(Modifier.fillMaxSize()) {
                LandscapeSidebar(
                    state, spaces[pager.target], spaces, pager, remember { SpaceScrub(scope) }, activeId = null, host = "example.com",
                    onOpen = { opened += it }, onNewTab = {}, onCloseCurrent = {},
                    onSearch = { tools += "search" }, onMore = { tools += "menu" },
                    onSettings = { tools += "settings" }, onTabs = { tools += "overview" },
                    tabActions = actions,
                )
                HeldTabCard(state, actions)
            }
        }
    }

    private fun hold(name: String, by: Offset = Offset.Zero, steps: Int = 10) {
        compose.onNodeWithText(name).performTouchInput {
            down(center)
            advanceEventTime(1_000)
            repeat(steps) {
                moveBy(by / steps.toFloat())
                advanceEventTime(16)
            }
            up()
        }
        compose.waitForIdle()
    }

    private fun px(dp: Float) = dp * compose.density.density

    @Test
    fun `hold and drag moves the tab, without opening it or its card`() {
        show()
        assertEquals(listOf("tab-3", "tab-2", "tab-1", "tab-0"), shownTabs())
        hold("tab-3", Offset(0f, px(100f)))
        assertEquals(listOf("tab-2", "tab-1", "tab-3", "tab-0"), shownTabs())
        // Stored the other way round: oldest first, as the overview's stack.
        assertEquals(listOf(listOf("tab-0", "tab-3", "tab-1", "tab-2")), orders)
        assertTrue(opened.isEmpty())
        assertNull(state.held)
        hold("tab-0", Offset(0f, px(-170f)))
        assertEquals(listOf("tab-0", "tab-2", "tab-1", "tab-3"), shownTabs())
        assertEquals(listOf("tab-3", "tab-1", "tab-2", "tab-0"), orders.last())
    }

    @Test
    fun `collapsed, a drag moves the tab under the finger too`() {
        show(expanded = false)
        val newest = compose.onNodeWithContentDescription("New tab").getUnclippedBoundsInRoot()
        compose.onNode(hasScrollToIndexAction()).performTouchInput {
            // The first row under New tab.
            down(Offset(px(newest.left.value + 12f), px(newest.bottom.value + 40f) - px(listTop())))
            advanceEventTime(1_000)
            repeat(10) { moveBy(Offset(0f, px(10f))); advanceEventTime(16) }
            up()
        }
        compose.waitForIdle()
        assertEquals(listOf(listOf("tab-0", "tab-3", "tab-1", "tab-2")), orders)
    }

    private fun listTop() = compose.onNode(hasScrollToIndexAction()).getUnclippedBoundsInRoot().top.value

    private fun shownTabs() = List(4) { "tab-$it" }.sortedBy { compose.onNodeWithText(it).getUnclippedBoundsInRoot().top }

    @Test
    fun `hold and let go shows the card, and its actions run`() {
        show()
        hold("tab-1")
        assertEquals("tab-1", state.held?.id)
        assertTrue(opened.isEmpty() && orders.isEmpty())
        compose.onNodeWithText("Add to Essentials").assertIsDisplayed()
        compose.onNodeWithText("Pin").performClick()
        compose.waitForIdle()
        assertEquals(listOf("tab-1" to TabAction.Pin), ran)
        assertNull(state.held)
    }

    @Test
    fun `a tap beside the card closes it and does nothing else`() {
        show()
        hold("tab-1")
        compose.onNodeWithText("tab-3").performTouchInput { click() }
        compose.waitForIdle()
        assertNull(state.held)
        assertTrue("$opened", opened.isEmpty())
        hold("tab-1")
        compose.onNodeWithContentDescription("Collapse sidebar").performTouchInput { click() }
        compose.waitForIdle()
        assertNull(state.held)
        assertTrue("the sidebar moved", state.expanded)
    }

    @Test
    fun `a tap still opens`() {
        show()
        compose.onNodeWithText("tab-2").performClick()
        assertEquals(listOf("tab-2"), opened)
    }

    @Test
    fun `a long list scrolls while the tab is held at its edge`() {
        show(tabs = 20)
        // Held, it scrolls on every frame: never idle until it is let go.
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("tab-19").performTouchInput {
            down(center)
            advanceEventTime(1_000)
            repeat(10) { moveBy(Offset(0f, px(32f))); advanceEventTime(16) }
        }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNode(hasScrollToIndexAction()).performTouchInput { up() }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        val place = orders.single().reversed().indexOf("tab-19")
        assertTrue("went to $place", place > 7)
    }

    @Test
    fun `a sideways swipe on the list turns to the next space, a short one doesn't`() {
        show()
        compose.onNodeWithText("tab-1").performTouchInput { swipe(center, center - Offset(px(40f), 0f), 600) }
        compose.waitForIdle()
        assertEquals(0, pager.settled)
        compose.onNodeWithText("tab-1").performTouchInput { swipe(center, center - Offset(px(160f), 0f), 300) }
        compose.waitForIdle()
        assertEquals(1, pager.settled)
        compose.onNodeWithText("other").assertIsDisplayed()
        assertTrue(compose.onAllNodesWithText("tab-1").fetchSemanticsNodes().isEmpty())
        assertTrue(opened.isEmpty())
    }

    @Test
    fun `⋯ is the dock's, a tap for the menu and a long press for Settings`() {
        show()
        for (open in listOf(true, false)) {
            if (!open) compose.runOnIdle { state.toggle() }
            compose.waitForIdle()
            tools.clear()
            compose.onNodeWithContentDescription("More").performTouchInput { click() }
            compose.waitForIdle()
            compose.onNodeWithContentDescription("More").performTouchInput { longClick() }
            compose.waitForIdle()
            assertEquals("expanded $open", listOf("menu", "settings"), tools)
        }
    }

    @Test
    fun `a long press on the address pill or the search circle opens the overview, and no search`() {
        show()
        compose.onNodeWithText("example.com").performTouchInput { longClick() }
        compose.waitForIdle()
        assertEquals(listOf("overview"), tools)
        compose.runOnIdle { state.toggle() }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Search").performTouchInput { longClick() }
        compose.waitForIdle()
        assertEquals(listOf("overview", "overview"), tools)
        compose.onNodeWithContentDescription("Search").performTouchInput { click() }
        compose.waitForIdle()
        assertEquals("search", tools.last())
    }

    @Test
    fun `the collapse button stays where it is`() {
        show(expanded = false)
        val closed = compose.onNodeWithContentDescription("Expand sidebar").getUnclippedBoundsInRoot()
        compose.runOnIdle { state.toggle() }
        compose.waitForIdle()
        val open = compose.onNodeWithContentDescription("Collapse sidebar").getUnclippedBoundsInRoot()
        // Collapsed it is mirrored: its origin is its right edge.
        assertEquals((closed.left - 48.dp).value, open.left.value, 0.5f)
        assertEquals(closed.top.value, open.top.value, 0.5f)
        assertTrue(open.right - open.left >= 48.dp)
    }
}
