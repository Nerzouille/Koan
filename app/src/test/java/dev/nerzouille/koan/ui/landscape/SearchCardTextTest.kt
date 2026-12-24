package dev.nerzouille.koan.ui.landscape

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.SearchCardTokens
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** Landscape search's cards sit right over the keyboard and can't grow: both lines stay whole at any text size. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SearchCardTextTest {
    @get:Rule
    val compose = createComposeRule()

    private fun check(height: Dp, fontScale: Float) {
        val item = SearchItem("top", "Example title", "example.com", site = null, open = {})
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, fontScale)) {
                KoanTheme(true) { SearchCardRow(listOf(item), enabled = true, private = false, height = height) }
            }
        }
        val title = compose.onNodeWithText("Example title", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val detail = compose.onNodeWithText("example.com", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("title from ${title.top}", title.top >= 0.dp)
        assertTrue("detail to ${detail.bottom} in $height", detail.bottom <= height)
        // Squeezed into what is left counts as cut too.
        val line = SearchCardTokens.ItemSubLine.value
        val scale = minOf(fontScale, height.value / (SearchCardTokens.ItemTitleLine.value + line))
        assertTrue("detail is ${detail.bottom - detail.top} tall", (detail.bottom - detail.top).value >= line * scale - 1f)
    }

    @Test
    fun `both lines fit at 200 percent`() = check(LandscapeTokens.SearchCardHeight, 2f)

    @Test
    fun `both lines fit in the lowest card at 200 percent`() = check(LandscapeTokens.SearchCardMinHeight, 2f)

    @Test
    fun `both lines fit at the usual size`() = check(LandscapeTokens.SearchCardHeight, 1f)
}
