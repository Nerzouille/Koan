package dev.nerzouille.koan.ui.sheet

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.landscape.SidebarState
import dev.nerzouille.koan.ui.menu.LinkActions
import dev.nerzouille.koan.ui.menu.LinkMenu
import dev.nerzouille.koan.ui.menu.LinkTarget
import dev.nerzouille.koan.ui.settings.SettingsPageFrame
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.SettingsTokens
import dev.nerzouille.koan.ui.theme.SheetTokens
import kotlinx.coroutines.CoroutineScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** In landscape, what comes over the page keeps to the page: cards, sheets, the ⋯ menu's panel, full pages. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land-xhdpi")
class LandscapeOverlaysTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var state: SheetState
    private lateinit var sidebar: SidebarState
    private val area = OverlayArea(left = LEFT, right = RIGHT, sidebar = { LEFT })

    private fun show(area: OverlayArea? = this.area, content: @Composable (CoroutineScope) -> Unit) {
        compose.setContent {
            KoanTheme(true) {
                val scope = rememberCoroutineScope()
                val density = LocalDensity.current
                state = remember { SheetState(scope, splineBasedDecay(density)) }
                sidebar = remember { SidebarState(scope) }
                CompositionLocalProvider(LocalOverlayArea provides area) {
                    Box(Modifier.fillMaxSize().testTag("screen")) { content(scope) }
                }
            }
        }
        compose.runOnIdle { state.animateTo(Detent.Compact) }
        compose.waitForIdle()
    }

    @Composable
    private fun Block(height: Dp = 200.dp) = Box(Modifier.fillMaxWidth().height(height).testTag("content"))

    private fun content(): DpRect = compose.onNodeWithTag("content").getUnclippedBoundsInRoot()

    private fun tapAt(x: Dp, y: Dp) {
        compose.onNodeWithTag("screen").performTouchInput { click(Offset(x.toPx(), y.toPx())) }
        compose.waitForIdle()
    }

    private val middle = LEFT + (SCREEN - LEFT - RIGHT) / 2

    private fun assertMiddle(of: DpRect, width: Dp, at: Dp = middle) {
        assertEquals(width.value, (of.right - of.left).value, 1f)
        assertEquals(at.value, ((of.left + of.right) / 2).value, 1f)
    }

    @Test
    fun `the link card is in the middle of the page, not of the screen`() {
        show { KoanCard(state, still = true) { Block() } }
        assertMiddle(content(), SheetTokens.SideMaxWidth - SheetTokens.CardPadding * 2)
        assertEquals(HEIGHT.value / 2, ((content().top + content().bottom) / 2).value, 1f)
    }

    @Test
    fun `a tap beside a card closes it, one on it doesn't`() {
        show { KoanCard(state, still = true) { Block() } }
        tapAt(middle, HEIGHT / 2)
        assertTrue(state.open)
        tapAt(middle - SheetTokens.SideMaxWidth / 2 - 8.dp, HEIGHT / 2)
        assertFalse(state.open)
    }

    @Test
    fun `the link card doesn't move under a finger`() {
        show { KoanCard(state, still = true) { Block() } }
        val rest = content()
        for (dy in listOf(-20.dp, 20.dp)) {
            compose.onNodeWithTag("screen").performTouchInput {
                down(Offset(middle.toPx(), (HEIGHT / 2).toPx()))
                repeat(6) { moveBy(Offset(0f, dy.toPx())) }
            }
            assertEquals(rest, content())
            compose.onNodeWithTag("screen").performTouchInput { up() }
            compose.waitForIdle()
            assertTrue(state.open)
            assertEquals(rest, content())
        }
    }

    @Test
    fun `an image link's card fits a short screen`() {
        val target = LinkTarget("https://example.com/", "https://localhost/a.png", "")
        show {
            KoanCard(state, still = true, maxWidth = SheetTokens.LinkImageMaxWidth) { on ->
                LinkMenu(target, on, LinkActions({}, {}, {}, {}, saveImage = {}), wide = true)
            }
        }
        // The owner's phones: 393dp, less the gesture bar and the card's margins.
        fun row(text: String) = compose.onNodeWithText(text).getUnclippedBoundsInRoot()
        val rows = row("Copy image link").bottom - row("Save image").top
        val card = rows + SheetTokens.LinkImageHeight + SheetTokens.Gap + SheetTokens.CardPadding * 2
        assertTrue("$card", card < 357.dp)
    }

    @Test
    fun `a card taller than the screen scrolls to its end`() {
        show { KoanCard(state) { Block(600.dp) } }
        val before = content().top
        compose.onNodeWithTag("screen").performTouchInput {
            down(Offset(middle.toPx(), 300.dp.toPx()))
            repeat(40) { moveBy(Offset(0f, -20.dp.toPx())) }
            up()
        }
        compose.waitForIdle()
        assertTrue(state.open)
        assertTrue("$before", before >= 0.dp)
        assertTrue("${content()}", content().bottom <= HEIGHT)
    }

    @Test
    fun `a bottom sheet is capped too, and closes from its sides`() {
        show { scope -> KoanSheet(state, remember { SheetNav(scope, Unit) }) { _, _ -> Block() } }
        assertMiddle(content(), SheetTokens.SideMaxWidth)
        tapAt(middle + SheetTokens.SideMaxWidth / 2 + 8.dp, HEIGHT - 20.dp)
        assertFalse(state.open)
    }

    @Test
    fun `the menu's panel stands beside the sidebar, a tap on either side closes it`() {
        show { scope -> SidePanel(state, remember { SheetNav(scope, Unit) }, area) { _, _ -> Block(900.dp) } }
        assertEquals(LEFT.value, content().left.value, 1f)
        assertEquals((LEFT + SheetTokens.PanelWidth).value, content().right.value, 1f)
        tapAt(LEFT + 50.dp, 200.dp)
        assertTrue(state.open)
        tapAt(LEFT / 2, 200.dp)
        assertFalse(state.open)
        compose.runOnIdle { state.animateTo(Detent.Compact) }
        compose.waitForIdle()
        tapAt(LEFT + SheetTokens.PanelWidth + 20.dp, 200.dp)
        assertFalse(state.open)
    }

    @Test
    fun `the panel goes back with a swipe to the sidebar`() {
        show { scope -> SidePanel(state, remember { SheetNav(scope, Unit) }, area) { _, _ -> Block() } }
        compose.onNodeWithTag("content").performTouchInput { swipeLeft() }
        compose.waitForIdle()
        assertFalse(state.open)
    }

    @Test
    fun `with the sidebar on the right the panel is on its left, and goes back to it`() {
        val mirrored = OverlayArea(left = RIGHT, right = LEFT, sidebar = { LEFT }, onRight = true)
        show(mirrored) { scope -> SidePanel(state, remember { SheetNav(scope, Unit) }, mirrored) { _, _ -> Block() } }
        assertEquals((SCREEN - LEFT).value, content().right.value, 1f)
        assertEquals(SheetTokens.PanelWidth.value, (content().right - content().left).value, 1f)
        tapAt(SCREEN - LEFT - 50.dp, 100.dp)
        assertTrue(state.open)
        compose.onNodeWithTag("content").performTouchInput { swipeRight() }
        compose.waitForIdle()
        assertFalse(state.open)
    }

    @Test
    fun `an expanded sidebar folds for the menu, the page keeps its place, and it opens again after`() {
        show { }
        compose.runOnIdle { state.snapClosed(); sidebar.menu = state }
        fun menu(to: Detent) {
            compose.runOnIdle { state.animateTo(to) }
            compose.waitForIdle()
        }
        menu(Detent.Compact)
        assertEquals("collapsed, nothing changes", LandscapeTokens.CollapsedWidth, sidebar.width())
        menu(Detent.Closed)
        compose.runOnIdle { sidebar.toggle() }
        compose.waitForIdle()
        val page = sidebar.pageInset to sidebar.pageStart()
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { state.animateTo(Detent.Compact) }
        repeat(6) {
            compose.mainClock.advanceTimeByFrame()
            assertEquals(page, sidebar.pageInset to sidebar.pageStart())
        }
        assertTrue(sidebar.moving)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertFalse("folds", sidebar.expanded || sidebar.moving)
        assertEquals(LandscapeTokens.CollapsedWidth, sidebar.width())
        assertEquals(page, sidebar.pageInset to sidebar.pageStart())
        menu(Detent.Closed)
        assertTrue("opens again", sidebar.expanded)
        assertEquals(LandscapeTokens.ExpandedWidth, sidebar.width())
    }

    @Test
    fun `a full page's content is a column in the middle of the screen`() {
        show { SettingsPageFrame("Settings", interactive = true, onBack = {}) { Block() } }
        assertMiddle(content(), SettingsTokens.ColumnMaxWidth, at = SCREEN / 2)
    }

    private companion object {
        val SCREEN = 891.dp
        val HEIGHT = 411.dp
        val LEFT = LandscapeTokens.CollapsedWidth
        val RIGHT = 36.dp
    }
}
