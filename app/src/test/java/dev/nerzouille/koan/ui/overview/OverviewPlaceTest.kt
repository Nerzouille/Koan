package dev.nerzouille.koan.ui.overview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.data.SidebarSide
import dev.nerzouille.koan.ui.landscape.SidebarState
import dev.nerzouille.koan.ui.landscape.overviewPlace
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The overview's cards slide as the sidebar opens: laid out once, never a jump (2026-12-23). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w891dp-h411dp-land-xxhdpi")
class OverviewPlaceTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var state: SidebarState
    private var measured = 0

    private fun show(side: SidebarSide) {
        compose.setContent {
            val scope = rememberCoroutineScope()
            state = remember { SidebarState(scope).apply { place(side, 0.dp, 0.dp) } }
            val place = state.overviewPlace()
            Box(place.place) {
                val count = Modifier.layout { measurable, constraints ->
                    measured++
                    val p = measurable.measure(constraints)
                    layout(p.width, p.height) { p.place(0, 0) }
                }
                Box(Modifier.fillMaxSize().slideToMiddle(place).then(count), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(200.dp).testTag("card"))
                }
            }
        }
        compose.waitForIdle()
    }

    private fun middle() = compose.onNodeWithTag("card").getUnclippedBoundsInRoot().let { (it.left + it.right).value / 2 }

    private fun check(side: SidebarSide, sign: Int) {
        show(side)
        val screen = compose.onRoot().getUnclippedBoundsInRoot().right.value
        val shut = (screen + sign * LandscapeTokens.CollapsedWidth.value) / 2
        assertEquals(shut, middle(), 0.7f)
        val before = measured
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { state.toggle() }
        val path = mutableListOf(middle())
        repeat(60) {
            compose.mainClock.advanceTimeByFrame()
            path += middle()
        }
        assertEquals((screen + sign * LandscapeTokens.ExpandedWidth.value) / 2, path.last(), 0.7f)
        assertTrue("one way: $path", path.zipWithNext { a, b -> (b - a) * sign }.all { it >= -0.05f && it < 30f })
        assertEquals("laid out again", before, measured)
    }

    @Test
    fun `beside a sidebar on the left`() = check(SidebarSide.Left, 1)

    @Test
    fun `beside a sidebar on the right`() = check(SidebarSide.Right, -1)
}
