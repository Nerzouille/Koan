package dev.nerzouille.koan.ui.overview

import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.theme.KoanTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** A card without a screenshot shows the site's icon and its domain, whole on every screen. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PlaceholderCardTest {
    @get:Rule
    val compose = createComposeRule()

    private fun domainHeight(density: Float, fontScale: Float): Float {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density, fontScale)) {
                KoanTheme(true) {
                    TabCard(
                        CardModel("a", "Example title", "https://example.com/", active = true),
                        depth = { 0f }, blurFor = { null }, dimColor = Color.Black, modifier = Modifier.requiredSize(300.dp, 400.dp),
                    )
                }
            }
        }
        // The header has the domain too, higher up.
        val domains = compose.onAllNodesWithText("example.com", useUnmergedTree = true).fetchSemanticsNodes()
        return domains.maxBy { it.positionInRoot.y }.size.height / density
    }

    @Test
    fun `the domain is whole at 480 dpi`() {
        val height = domainHeight(3f, 1f)
        assertTrue("$height", height >= 16f)
    }

    @Test
    fun `the domain is whole at 200 percent`() {
        val height = domainHeight(2.75f, 2f)
        assertTrue("$height", height >= 32f)
    }
}
