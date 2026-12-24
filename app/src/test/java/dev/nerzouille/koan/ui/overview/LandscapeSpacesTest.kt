package dev.nerzouille.koan.ui.overview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.data.SpaceEntity
import dev.nerzouille.koan.data.SpaceWithTabs
import dev.nerzouille.koan.data.TabEntity
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.ui.landscape.SidebarState
import dev.nerzouille.koan.ui.landscape.overviewPlace
import dev.nerzouille.koan.ui.theme.KoanTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Landscape: the overview changes space by itself, whatever the sidebar shows. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w891dp-h411dp-land-xhdpi")
class LandscapeSpacesTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var pager: SpacePager
    private val closed = mutableListOf<String>()
    private val opened = mutableListOf<String>()
    private lateinit var models: List<SpaceModel>

    private fun show() {
        compose.setContent {
            KoanTheme(true) {
                val scope = rememberCoroutineScope()
                models = Fakes.spaces()
                pager = remember { SpacePager(0, scope) }.apply {
                    count = models.size
                    pageWidthPx = LocalWindowInfo.current.containerSize.width.toFloat()
                }
                val sidebar = remember { SidebarState(scope) }
                val spaces = models.mapIndexed { i, m ->
                    val tabs = m.stack.map {
                        TabEntity(it.id, spaceUuid = m.uuid, url = "https://example.com/", title = "Example", order = 0)
                    }
                    SpaceWithTabs(SpaceEntity(m.uuid, m.name, m.icon, emptyList(), order = i), tabs, emptyList(), emptyList())
                }
                Box(Modifier.fillMaxSize()) {
                    OverviewScreen(
                        spaces = spaces, models = models, pager = pager, dock = 0.dp,
                        onOpenTab = { _, tab -> opened += tab.koanTabId },
                        onNewTab = {}, onCloseTab = { id, _ -> closed += id }, onReorder = {}, onDismiss = {},
                        sync = SyncUi(), open = true, settled = true, currentTabs = emptyMap(),
                        onBadge = {}, onConnect = {}, focusRequest = remember { mutableStateOf(null) },
                        beside = sidebar.overviewPlace(),
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    /** Left by [by], from [x] at half height. */
    private fun swipeLeft(x: Float, by: Float) {
        compose.onRoot().performTouchInput { swipe(Offset(x * density, height / 2f), Offset((x - by) * density, height / 2f), 300) }
        compose.waitForIdle()
    }

    @Test
    fun `a swipe beside the cards turns to the next space, and closes nothing`() {
        show()
        swipeLeft(x = 850f, by = 400f)
        assertEquals(1, pager.settled)
        assertTrue("$closed", closed.isEmpty())
    }

    @Test
    fun `a swipe on the card is still the card's`() {
        show()
        swipeLeft(x = 480f, by = 300f)
        assertEquals(0, pager.settled)
        assertEquals(1, closed.size)
    }

    @Test
    fun `the title opens into the row of spaces, a tap there goes to one and closes it`() {
        show()
        openRow()
        tapHeader(x = 268f)
        compose.waitForIdle()
        assertEquals(2, pager.settled)
        assertClosed()
    }

    @Test
    fun `the current space's own pill closes the row`() {
        show()
        openRow()
        tapHeader(x = 150f)
        compose.waitForIdle()
        assertEquals(0, pager.settled)
        assertClosed()
    }

    @Test
    fun `a tap on a card only closes the row, a swipe still turns the page`() {
        show()
        openRow()
        swipeLeft(x = 850f, by = 400f)
        assertEquals(1, pager.settled)
        pill(1).assertIsDisplayed()
        tapCard()
        assertTrue("$opened", opened.isEmpty())
        assertClosed()
        tapCard()
        assertEquals(1, opened.size)
    }

    /** The pills move in layers, which a test doesn't draw: where they are in the golden (landscape-overview-spaces). */
    private fun tapHeader(x: Float) {
        compose.onRoot().performTouchInput { click(Offset(x * density, 26f * density)) }
        compose.waitForIdle()
    }

    private fun tapCard() {
        compose.onRoot().performTouchInput { click(Offset(480f * density, height / 2f)) }
        compose.waitForIdle()
    }

    private fun openRow() {
        compose.onNodeWithText(models[0].name).performTouchInput { click() }
        compose.waitForIdle()
        pill(1).assertIsDisplayed()
    }

    /** A space's pill in the row (the title is not a button of its own). */
    private fun pill(i: Int) = compose.onNode(hasText(models[i].name) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected))

    private fun assertClosed() =
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected)).assertCountEquals(0)
}
