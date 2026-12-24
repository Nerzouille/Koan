package dev.nerzouille.koan.ui.landscape

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.data.SidebarSide
import dev.nerzouille.koan.data.SidebarTint
import dev.nerzouille.koan.screenshots.Fakes
import dev.nerzouille.koan.ui.bar.SpaceScrub
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The current tab's highlight ends inside the panel at every width: it used to be cut by its edge. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w891dp-h411dp-land-xhdpi")
class SidebarHighlightTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var state: SidebarState

    private fun show(side: SidebarSide) = compose.setContent {
        KoanTheme(false) {
            val scope = rememberCoroutineScope()
            state = remember { SidebarState(scope, startExpanded = true).apply { place(side, 0.dp, 0.dp) } }
            val space = Fakes.spaces().first().let { s ->
                val card = s.stack.first().copy(active = false)
                val tabs = listOf("a", "b").map { card.copy(id = it, title = it) }
                s.copy(essentials = emptyList(), pinned = emptyList(), stack = tabs)
            }
            Box(Modifier.fillMaxSize()) {
                LandscapeSidebar(
                    state, space, listOf(space), remember { SpacePager(0, scope) }, remember { SpaceScrub(scope) },
                    activeId = "a", host = "example.com",
                    onOpen = {}, onNewTab = {}, onSearch = {}, onMore = {}, onSettings = {}, onTabs = {}, onCloseCurrent = {},
                    tint = SidebarTint.OnSwitch,
                )
            }
        }
    }

    private fun check(side: SidebarSide) {
        show(side)
        compose.waitForIdle()
        assertEquals(LandscapeTokens.ExpandedWidth - LandscapeTokens.EdgeInset - BarTokens.RowPadding, state.rowWidth())
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { state.toggle() }
        var seen = 0
        repeat(40) {
            compose.mainClock.advanceTimeByFrame()
            // Far enough from the ends: a highlight that still shows, a panel already narrower.
            if (state.open in 0.3f..0.8f) {
                seen++
                endsInside(side)
            }
        }
        assertTrue("never seen on the way", seen > 0)
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals("the icon's slot", LandscapeTokens.IconSlot.value, state.rowWidth().value, 0.01f)
    }

    /** Just inside the row's end the highlight shows, in its corner and in the margin after it only the panel. */
    private fun endsInside(side: SidebarSide) {
        val shot = compose.onRoot().captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, false)
        val px = compose.density.density
        val title = compose.onNodeWithText("a").getUnclippedBoundsInRoot()
        val middle = (title.top + title.bottom).value / 2
        val onRight = shot.width / px - state.width().value + BarTokens.RowPadding.value
        val start = if (side == SidebarSide.Left) LandscapeTokens.EdgeInset.value else onRight
        val end = start + state.rowWidth().value
        fun at(x: Float, y: Float) = shot.getPixel((x * px).toInt(), (y * px).toInt())
        val panel = at(end + 3f, middle)
        // Above the title, where no text is.
        assertNotEquals("no highlight at ${state.open}", panel, at(end - 4f, middle - 11f))
        assertEquals("square corner at ${state.open}", panel, at(end - 1f, middle - 23f))
    }

    @Test
    fun `on the left`() = check(SidebarSide.Left)

    @Test
    fun `on the right`() = check(SidebarSide.Right)
}
