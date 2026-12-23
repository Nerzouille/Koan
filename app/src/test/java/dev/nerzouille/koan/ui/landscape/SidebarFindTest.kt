package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.ui.bar.FindUi
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.theme.KoanTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Find in page in landscape: in the sidebar's tools, which open for it. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
class SidebarFindTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var state: SidebarState
    private var finding by mutableStateOf(false)
    private var keyboard by mutableStateOf(false)
    private val opened = mutableListOf<String>()
    private var query by mutableStateOf("")
    private val steps = mutableListOf<Boolean>()

    private fun show(expanded: Boolean) {
        compose.setContent {
            KoanTheme(true) {
                val scope = rememberCoroutineScope()
                state = remember { SidebarState(scope, startExpanded = expanded) }
                val spaces = Fakes.spaces()
                val find = if (!finding) null else FindUi(query, "1/6", { query = it }, { steps += it }) { finding = false }
                Box(Modifier.fillMaxSize()) {
                    LandscapeSidebar(
                        state, spaces.first(), spaces, remember { SpacePager(0, scope) }, remember { SpaceScrub(scope) },
                        activeId = null, host = "example.com",
                        onOpen = { opened += it }, onNewTab = {}, onSearch = {}, onMore = {},
                        onSettings = {}, onTabs = {}, onCloseCurrent = {},
                        find = find, keyboard = keyboard,
                    )
                    FindInSidebar(state, find)
                }
            }
        }
        compose.runOnIdle { finding = true }
        compose.waitForIdle()
    }

    @Test
    fun `the field, the count and 48dp arrows take the tools' place`() {
        show(expanded = true)
        compose.onNode(hasSetTextAction()).assertIsFocused().performTextInput("moon")
        assertEquals("moon", query)
        compose.onNodeWithText("1/6").assertIsDisplayed()
        for (label in listOf("Previous match", "Next match", "Close find")) {
            compose.onNodeWithContentDescription(label).assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp).performClick()
            compose.waitForIdle()
        }
        assertEquals(listOf(false, true), steps)
        assertFalse(finding)
        assertTrue("an expanded sidebar stays so", state.expanded)
        compose.onNodeWithContentDescription("More").assertIsDisplayed()
    }

    @Test
    fun `a collapsed sidebar opens for it and collapses after`() {
        show(expanded = false)
        assertTrue(state.expanded)
        assertEquals(0, compose.onAllNodesWithContentDescription("More").fetchSemanticsNodes().size)
        val next = compose.onNodeWithContentDescription("Next match").getUnclippedBoundsInRoot()
        assertTrue("$next", next.right <= state.width())
        compose.onNodeWithContentDescription("Close find").performClick()
        compose.waitForIdle()
        assertFalse(state.expanded)
        assertFalse(state.moving)
    }

    @Test
    fun `only the field is left while the keyboard is up, and the rest comes back after`() {
        show(expanded = true)
        val row = compose.onNodeWithText("Example page 12")
        val place = row.getUnclippedBoundsInRoot()
        compose.runOnIdle { keyboard = true }
        compose.waitForIdle()
        for (label in listOf("Collapse sidebar", "New tab")) {
            assertEquals(label, 0, compose.onAllNodesWithContentDescription(label).fetchSemanticsNodes().size)
        }
        row.assertDoesNotExist()
        compose.onNodeWithContentDescription("Next match").assertIsDisplayed()
        compose.onRoot().performTouchInput { click(Offset(place.left.toPx() + 40.dp.toPx(), place.top.toPx() + 20.dp.toPx())) }
        compose.waitForIdle()
        assertTrue("$opened", opened.isEmpty())
        compose.runOnIdle { keyboard = false }
        compose.waitForIdle()
        assertEquals("the list kept its place", place, row.getUnclippedBoundsInRoot())
        row.performClick()
        assertEquals(1, opened.size)
    }

    @Test
    fun `collapsing the sidebar closes find`() {
        show(expanded = false)
        compose.onNodeWithContentDescription("Collapse sidebar").performClick()
        compose.waitForIdle()
        assertFalse(finding)
        assertFalse("and it stays collapsed", state.expanded)
    }
}
