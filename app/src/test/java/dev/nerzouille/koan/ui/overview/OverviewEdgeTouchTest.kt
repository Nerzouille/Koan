package dev.nerzouille.koan.ui.overview

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.data.SpaceEntity
import dev.nerzouille.koan.data.SpaceWithTabs
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.ui.theme.KoanTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The next space waits beside the current one, unseen: it must not take the touches at the edge (the card's ✕ is there). */
@RunWith(RobolectricTestRunner::class)
class OverviewEdgeTouchTest {
    @get:Rule
    val compose = createComposeRule()

    private fun closedByEdgeSwipe(): List<String> {
        val closed = ArrayList<String>()
        compose.setContent {
            KoanTheme(dark = true) {
                val scope = rememberCoroutineScope()
                val models = Fakes.spaces()
                val spaces = models.mapIndexed { i, m ->
                    SpaceWithTabs(SpaceEntity(m.uuid, m.name, m.icon, emptyList(), order = i), emptyList(), emptyList(), emptyList())
                }
                OverviewScreen(
                    spaces = spaces, models = models, dock = 0.dp,
                    pager = remember { SpacePager(0, scope).also { it.count = models.size } },
                    onOpenTab = { _, _ -> }, onNewTab = {}, onCloseTab = { id, _ -> closed += id }, onReorder = {}, onDismiss = {},
                    sync = SyncUi(), open = true, settled = true, currentTabs = emptyMap(),
                    onBadge = {}, onConnect = {}, focusRequest = remember { mutableStateOf(null) },
                )
            }
        }
        compose.waitForIdle()
        // Swiping the focused card away from its right edge: the same touch the ✕ needs.
        compose.onRoot().performTouchInput {
            val y = height * 0.7f
            down(Offset(width - EDGE * density, y))
            repeat(STEPS) { moveBy(Offset(-width * 0.8f / STEPS, 0f)) }
            up()
        }
        compose.waitForIdle()
        return closed
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-mdpi")
    fun landscape() = assertEquals(1, closedByEdgeSwipe().size)

    @Test
    @Config(qualifiers = "w392dp-h800dp-port-mdpi")
    fun portrait() = assertEquals(1, closedByEdgeSwipe().size)

    private companion object {
        const val EDGE = 24f
        const val STEPS = 10
    }
}
