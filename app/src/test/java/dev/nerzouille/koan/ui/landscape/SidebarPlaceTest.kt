package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.KoanTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Changing space: the sidebar's list comes in with that space's current tab in its middle. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
class SidebarPlaceTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var pager: SpacePager
    private var shown by mutableIntStateOf(0)
    private var active by mutableStateOf("a-0")

    /** Two spaces of 20 tabs, "a-0"… and "b-0"…; the second one comes back to [current]. */
    private fun show(current: String?, expanded: Boolean = true) {
        compose.setContent {
            KoanTheme(true) {
                val scope = rememberCoroutineScope()
                val state = remember { SidebarState(scope, startExpanded = expanded) }
                val spaces = Fakes.spaces().take(2).mapIndexed { i, s ->
                    val card = s.stack.first().copy(active = false)
                    val stack = List(TABS) { "ab"[i] + "-$it" }.map { card.copy(id = it, title = it) }
                    s.copy(essentials = emptyList(), pinned = emptyList(), stack = stack)
                }
                pager = remember { SpacePager(0, scope) }.apply { count = 2; pageWidthPx = 1000f }
                Box(Modifier.fillMaxSize()) {
                    LandscapeSidebar(
                        state, spaces[shown], spaces, pager, remember { SpaceScrub(scope) },
                        activeId = active, host = "example.com",
                        onOpen = {}, onNewTab = {}, onSearch = {}, onMore = {}, onSettings = {}, onTabs = {}, onCloseCurrent = {},
                        currentOf = { if (it.uuid == spaces[1].uuid) current else null },
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
    }

    private fun top(title: String) = compose.onNodeWithText(title).getUnclippedBoundsInRoot().top.value
    private fun isThere(title: String) = compose.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty()

    /** To the other space, frame by frame: every place [title] has had. */
    private fun turnTo(index: Int, title: String, tab: String = title): List<Float> {
        compose.runOnUiThread { pager.animateTo(index) }
        compose.mainClock.advanceTimeByFrame()
        compose.runOnUiThread {
            shown = index
            active = tab
        }
        val path = mutableListOf<Float>()
        repeat(FRAMES) {
            compose.mainClock.advanceTimeByFrame()
            if (isThere(title)) path += top(title)
        }
        return path
    }

    @Test
    fun `its current tab is in the middle from the first frame, and stays there`() {
        show(current = "b-12")
        val path = turnTo(1, "b-12")
        assertTrue(path.size > FRAMES / 2)
        assertEquals(1, path.distinct().size)
        // As far from the rows cut at both ends of the list.
        val list = compose.onAllNodes(hasScrollToIndexAction())[0].getUnclippedBoundsInRoot()
        val row = compose.onNodeWithText("b-12").getUnclippedBoundsInRoot()
        assertEquals((list.top + list.bottom).value / 2, (row.top + row.bottom).value / 2, 1f)
    }

    @Test
    fun `near an end the list stays at that end`() {
        show(current = "b-18")
        val first = turnTo(1, "b-19", tab = "b-18")
        assertEquals("not scrolled", 1, first.distinct().size)
        assertTrue(top("b-18") > top("b-19"))
    }

    @Test
    fun `coming back to a space that was scrolled away finds its tab again`() {
        show(current = "b-12")
        turnTo(1, "b-12")
        compose.mainClock.autoAdvance = true
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(0)
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        assertTrue("scrolled away", !isThere("b-12"))
        turnTo(0, "a-0")
        assertEquals(1, turnTo(1, "b-12").distinct().size)
    }

    /** What the user scrolled to is only left with the space. */
    @Test
    fun `a swipe starting doesn't move the list it takes away`() {
        show(current = "b-12")
        holdsStill("a-14", dx = -40f)
    }

    @Test
    fun `nor towards the space before`() {
        show(current = "b-12")
        turnTo(1, "b-12")
        holdsStill("b-14", dx = 40f)
    }

    private fun holdsStill(title: String, dx: Float) {
        compose.mainClock.autoAdvance = true
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(ROW)
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        val before = top(title)
        compose.runOnUiThread { pager.grab() }
        repeat(3) {
            compose.runOnUiThread { pager.dragBy(dx) }
            compose.mainClock.advanceTimeByFrame()
            assertEquals(before, top(title), 0f)
        }
        compose.runOnUiThread { pager.release(0f, 1000f) }
        repeat(FRAMES) { compose.mainClock.advanceTimeByFrame() }
        assertEquals("sprung back", before, top(title), 0f)
    }

    private companion object {
        const val ROW = 4
        const val TABS = 20
        const val FRAMES = 40
    }

    @Test
    fun `only a phone held sideways gets the sidebar`() {
        assertTrue("a tall phone", sidebarFits(891, 411))
        assertTrue("a small 16-9 phone, less its bars", sidebarFits(592, 336))
        assertFalse("upright", sidebarFits(411, 891))
        assertFalse("the small half of a split screen, upright", sidebarFits(411, 320))
        assertFalse("a tablet", sidebarFits(1280, 800))
    }
}
