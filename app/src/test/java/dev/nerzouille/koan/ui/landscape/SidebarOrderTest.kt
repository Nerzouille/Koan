package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.overview.DrawerRow
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.KoanTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The sidebar's order is Zen's: pins as they are, New tab, then the tabs, newest first. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
class SidebarOrderTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var state: SidebarState

    /** The stack as stored: oldest first. */
    private var stored by mutableStateOf(listOf("tab-0", "tab-1"))

    private fun show(expanded: Boolean) = compose.setContent {
        KoanTheme(true) {
            val scope = rememberCoroutineScope()
            state = remember { SidebarState(scope, startExpanded = expanded) }
            val base = Fakes.spaces().first()
            val card = base.stack.first().copy(active = false, pinned = false)
            val space = base.copy(
                essentials = emptyList(),
                pinned = listOf("pin-0", "pin-1").map { DrawerRow.Tab(card.copy(id = it, title = it, pinned = true), depth = 0) },
                stack = stored.map { card.copy(id = it, title = it) },
            )
            Box(Modifier.fillMaxSize()) {
                LandscapeSidebar(
                    state, space, listOf(space), remember { SpacePager(0, scope) }, remember { SpaceScrub(scope) },
                    activeId = "tab-0", host = "example.com",
                    onOpen = {}, onNewTab = {}, onSearch = {}, onMore = {}, onSettings = {}, onTabs = {}, onCloseCurrent = {},
                )
            }
        }
    }

    private fun order(): List<String> {
        val tops = (stored + listOf("pin-0", "pin-1")).associateWith { compose.onNodeWithText(it).getUnclippedBoundsInRoot().top }
        val new = "New tab" to compose.onNodeWithContentDescription("New tab").getUnclippedBoundsInRoot().top
        return (tops + new).entries.sortedBy { it.value }.map { it.key }
    }

    @Test
    fun `pins, New tab, then the newest tab first, expanded and collapsed`() {
        show(expanded = true)
        assertEquals(listOf("pin-0", "pin-1", "New tab", "tab-1", "tab-0"), order())
        compose.runOnIdle { state.toggle() }
        compose.waitForIdle()
        assertEquals(listOf("pin-0", "pin-1", "New tab", "tab-1", "tab-0"), order())
    }

    @Test
    fun `a tab just opened comes in right under New tab`() {
        show(expanded = true)
        compose.runOnIdle { stored = stored + "tab-2" }
        compose.waitForIdle()
        assertEquals(listOf("pin-0", "pin-1", "New tab", "tab-2", "tab-1", "tab-0"), order())
    }
}
