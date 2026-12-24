package dev.nerzouille.koan.screenshots

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.overview.StackFrame
import dev.nerzouille.koan.ui.overview.TabCard
import dev.nerzouille.koan.ui.theme.CardTokens
import dev.nerzouille.koan.ui.theme.StackTokens
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Golden images of beta.3's tab cards at their real size in the stack (StackFrame on the golden
 * phone), in front (depth 0). No blur: Robolectric can't draw RenderEffect blur like a phone, so
 * blur stays in the phone pass (docs/REGRESSION_CHECKS.md).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = GOLDEN_SCREEN)
class CardGoldenTest {
    @get:Rule
    val compose = createComposeRule()

    /** A never-opened tab (placeholder thumbnail), the current one. */
    @Test
    fun currentTab() = compose.golden("card-current", Look.entries, fontScales = FONT_SCALES) { Card(Fakes.card(2, active = true)) }

    /** A pinned tab on another host (another placeholder colour). */
    @Test
    fun pinnedTab() = compose.golden("card-pinned", LightDark) { Card(Fakes.card(3, pinned = true).copy(url = "https://example.org/")) }

    /** The breathing placeholder shown while the first sync runs. */
    @Test
    fun skeleton() = compose.golden("card-skeleton", LightDark) {
        Card(CardModel(id = "skeleton", title = "", url = "", active = false, skeleton = true))
    }

    @Composable
    private fun Card(card: CardModel) {
        val density = LocalDensity.current
        val frame = with(density) { StackFrame(PHONE_WIDTH.dp.toPx(), STACK_VIEWPORT.dp.toPx(), density.density) }
        val (w, h) = with(density) { frame.cardWidth.toDp() to frame.cardHeight.toDp() }
        Box(Modifier.padding(horizontal = StackTokens.CardSideMargin, vertical = 16.dp)) {
            TabCard(
                card,
                depth = { 0f },
                blurFor = { null },
                dimColor = Color.Black,
                modifier = Modifier.size(w, h).clip(RoundedCornerShape(CardTokens.Radius)),
            )
        }
    }

    private companion object {
        /** The overview's stack area on the golden phone: the screen less the status bar and dock. */
        const val STACK_VIEWPORT = 760
    }
}
