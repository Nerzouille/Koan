package dev.nerzouille.koan.ui.overview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.data.SpaceEntity
import dev.nerzouille.koan.data.SpaceWithTabs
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

/** Landscape: the overview changes space by itself, whatever the sidebar shows. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land-xhdpi")
class LandscapeSpacesTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var pager: SpacePager
    private val closed = mutableListOf<String>()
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
                    SpaceWithTabs(SpaceEntity(m.uuid, m.name, m.icon, emptyList(), order = i), emptyList(), emptyList(), emptyList())
                }
                Box(Modifier.fillMaxSize()) {
                    OverviewScreen(
                        spaces = spaces, models = models, pager = pager, dock = 0.dp,
                        onOpenTab = { _, _ -> }, onNewTab = {}, onCloseTab = { id, _ -> closed += id }, onReorder = {}, onDismiss = {},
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
    fun `the title opens the list of spaces, a tap goes there`() {
        show()
        compose.onNodeWithText(models[0].name).performTouchInput { click() }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Current space").assertIsDisplayed()
        compose.onNodeWithText(models[2].name).performClick()
        compose.waitForIdle()
        assertEquals(2, pager.settled)
        assertEquals("the list is gone", 0, compose.onAllNodesWithText(models[1].name).fetchSemanticsNodes().size)
    }
}
