package dev.nerzouille.koan.ui.landscape

import android.view.View
import androidx.compose.animation.splineBasedDecay
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsCompat.Type.navigationBars
import dev.nerzouille.koan.data.SidebarSide
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.search.SearchEngine
import dev.nerzouille.koan.search.Shortcut
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.kit.rememberPresence
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.search.SearchActions
import dev.nerzouille.koan.ui.search.SearchField
import dev.nerzouille.koan.ui.search.SearchState
import dev.nerzouille.koan.ui.settings.SettingsPageFrame
import dev.nerzouille.koan.ui.sheet.Detent
import dev.nerzouille.koan.ui.sheet.KoanCard
import dev.nerzouille.koan.ui.sheet.LocalOverlayArea
import dev.nerzouille.koan.ui.sheet.SheetNav
import dev.nerzouille.koan.ui.sheet.SheetState
import dev.nerzouille.koan.ui.sheet.SidePanel
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SheetTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A phone held sideways with the 3 navigation buttons has them on a side, which changes with the
 * way it is turned: nothing to read or touch goes under them, wherever the sidebar is.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land-xhdpi")
class SideBarsTest(private val barRight: Boolean, private val sidebarRight: Boolean) {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var root: View
    private lateinit var sidebar: SidebarState
    private lateinit var sheet: SheetState
    private val left = if (barRight) 0.dp else BAR
    private val right = if (barRight) SCREEN - BAR else SCREEN

    private fun show(expanded: Boolean = false, content: @Composable () -> Unit) {
        compose.setContent {
            KoanTheme(true) {
                root = LocalView.current
                val scope = rememberCoroutineScope()
                val density = LocalDensity.current
                sheet = remember { SheetState(scope, splineBasedDecay(density)) }
                sidebar = remember { SidebarState(scope, startExpanded = expanded) }
                sidebar.place(
                    if (sidebarRight) SidebarSide.Right else SidebarSide.Left, 0.dp, 0.dp,
                    barLeft = if (barRight) 0.dp else BAR, barRight = if (barRight) BAR else 0.dp,
                )
                Box(Modifier.fillMaxSize()) { content() }
            }
        }
        compose.runOnUiThread {
            val px = (BAR.value * root.resources.displayMetrics.density).toInt()
            val insets = if (barRight) Insets.of(0, 0, px, 0) else Insets.of(px, 0, 0, 0)
            ViewCompat.dispatchApplyWindowInsets(root, WindowInsetsCompat.Builder().setInsets(navigationBars(), insets).build())
        }
        compose.runOnIdle { sheet.animateTo(Detent.Compact) }
        compose.waitForIdle()
    }

    private fun assertClear(what: String, node: SemanticsNodeInteraction) {
        val b = node.getUnclippedBoundsInRoot()
        assertTrue("$what under the bar: $b", b.left >= left && b.right <= right)
    }

    @Composable
    private fun Block() = Box(Modifier.fillMaxWidth().height(100.dp).testTag("content"))

    private fun content() = compose.onNodeWithTag("content").getUnclippedBoundsInRoot()

    @Test
    fun `the page ends at the bar, and still touches the sidebar`() {
        show { PagePlace(sidebar, closing = {}) { Box(Modifier.fillMaxSize().testTag("content")) } }
        assertClear("the page", compose.onNodeWithTag("content"))
        val inner = if (sidebarRight) SCREEN - sidebar.width() else sidebar.width()
        assertEquals(inner.value, (if (sidebarRight) content().right else content().left).value, 1f)
    }

    @Test
    fun `without a sidebar the page keeps clear too`() {
        show { PagePlace(null, closing = {}) { Box(Modifier.fillMaxSize().testTag("content")) } }
        assertClear("the page", compose.onNodeWithTag("content"))
        assertEquals((SCREEN - BAR).value, (content().right - content().left).value, 1f)
    }

    @Test
    fun `the sidebar's buttons are beside the bar`() {
        show(expanded = true) {
            val scope = rememberCoroutineScope()
            val spaces = Fakes.spaces()
            LandscapeSidebar(
                sidebar, spaces.first(), spaces, remember { SpacePager(0, scope) }, remember { SpaceScrub(scope) },
                activeId = null, host = "example.com",
                onOpen = {}, onNewTab = {}, onSearch = {}, onMore = {}, onSettings = {}, onTabs = {}, onCloseCurrent = {},
            )
        }
        for (label in listOf("More", "Collapse sidebar")) assertClear(label, compose.onNodeWithContentDescription(label))
    }

    @Test
    fun `the search field and its cross are beside the bar`() {
        show {
            LandscapeSearch(
                shown = rememberPresence(true, BarTokens.SearchMorph), editing = true, open = true, address = "", sidebar = sidebar,
                field = remember { SearchField() },
                input = SearchItemsInput(
                    remember { SearchState() }, SearchEngine.DuckDuckGo, Shortcut.builtIns, copied = null, continueTab = null,
                ),
                actions = SearchActions(open = {}, search = {}, pick = {}, cancel = {}), onSubmit = {}, onCancel = {},
            )
        }
        assertClear("the field", compose.onNode(hasSetTextAction()))
        val buttons = compose.onAllNodes(hasClickAction())
        val count = buttons.fetchSemanticsNodes().size
        assertTrue("the cross is one", count > 0)
        repeat(count) { assertClear("button $it", buttons[it]) }
    }

    @Test
    fun `the menu's panel gives the bar no room twice`() {
        show {
            val scope = rememberCoroutineScope()
            SidePanel(sheet, remember { SheetNav(scope, Unit) }, sidebar.overlayArea(covered = false)) { _, _ -> Block() }
        }
        assertClear("the panel", compose.onNodeWithTag("content"))
        assertEquals("its whole width", SheetTokens.PanelWidth.value, (content().right - content().left).value, 1f)
    }

    @Test
    fun `cards are in the middle of what is left`() {
        show { CompositionLocalProvider(LocalOverlayArea provides sidebar.overlayArea(covered = false)) { KoanCard(sheet) { Block() } } }
        val taken = sidebar.width()
        val from = if (sidebarRight) left else taken
        val to = if (sidebarRight) SCREEN - taken else right
        assertEquals(((from + to) / 2).value, ((content().left + content().right) / 2).value, 1f)
    }

    @Test
    fun `a full page and the card over it share their middle`() {
        show {
            SettingsPageFrame("Settings", interactive = true, onBack = {}) { Box(Modifier.fillMaxWidth().height(100.dp).testTag("page")) }
            CompositionLocalProvider(LocalOverlayArea provides sidebar.overlayArea(covered = true)) { KoanCard(sheet) { Block() } }
        }
        val page = compose.onNodeWithTag("page").getUnclippedBoundsInRoot()
        val middle = if (barRight) (SCREEN - BAR) / 2 else (SCREEN + BAR) / 2
        assertEquals(middle.value, ((page.left + page.right) / 2).value, 1f)
        assertEquals(middle.value, ((content().left + content().right) / 2).value, 1f)
        // The bar's back button is over the page's own column, not the screen's.
        val back = compose.onNodeWithContentDescription("Back").getUnclippedBoundsInRoot()
        assertTrue("$back, $page", back.left >= page.left - 40.dp && back.right <= page.left + 60.dp)
    }

    companion object {
        private val SCREEN = 891.dp
        private val BAR = 48.dp

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "bar right {0}, sidebar right {1}")
        fun sides() = listOf(arrayOf(false, false), arrayOf(false, true), arrayOf(true, false), arrayOf(true, true))
    }
}
