package dev.nerzouille.koan.ui.sheet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.settings.Segmented
import dev.nerzouille.koan.ui.settings.SettingsRow
import dev.nerzouille.koan.ui.theme.KoanTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** At a 200 % font size, rows, tiles and segmented controls grow with their text: none of it is cut. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xhdpi")
class LargeTextTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(scale: Float) = compose.setContent {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, scale)) {
            KoanTheme(false) {
                Column(Modifier.width(383.dp)) {
                    SheetTiles { TILES.forEach { SheetTile(KoanIcons.Star, it, true, onClick = {}) } }
                    SheetGroup { SheetRow(KoanIcons.Key, "Passwords", true, Modifier, subtitle = "example.com", onClick = {}) }
                    SettingsRow(KoanIcons.Play, "Start page", interactive = true, subtitle = LONG, onClick = {})
                    Segmented(SEGMENTS.map { it to it }, SEGMENTS.first(), true) {}
                }
            }
        }
    }

    private fun node(text: String, unmerged: Boolean = true) = compose.onNodeWithText(text, useUnmergedTree = unmerged)

    private fun SemanticsNodeInteraction.layout(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        return results.single()
    }

    @Test
    fun `nothing is cut at 200 percent`() {
        show(2f)
        for (text in TILES + SEGMENTS + listOf("Passwords", "example.com", "Start page", LONG)) {
            val layout = node(text).layout()
            assertFalse("$text is cut", layout.didOverflowHeight || layout.isLineEllipsized(layout.lineCount - 1))
            // No word broken over two lines either.
            for (line in 0 until layout.lineCount - 1) {
                assertTrue("$text is broken", text[layout.getLineEnd(line) - 1].isWhitespace())
            }
            val words = node(text).getUnclippedBoundsInRoot()
            val box = node(text, unmerged = false).getUnclippedBoundsInRoot()
            assertTrue("$text: $words in $box", words.top >= box.top && words.bottom <= box.bottom)
        }
    }

    @Test
    fun `at the usual size the four tiles stay on one row`() {
        show(1f)
        assertEquals(1, TILES.map { node(it, unmerged = false).getUnclippedBoundsInRoot().top }.distinct().size)
        assertEquals(66f, node("Share", unmerged = false).getUnclippedBoundsInRoot().let { it.bottom - it.top }.value, 0.5f)
    }

    @Test
    fun `tiles go on more rows only when a word doesn't fit`() {
        assertEquals(4, tilesPerRow(count = 4, width = 400, gap = 0, word = 100))
        assertEquals("two and two, not three and one", 2, tilesPerRow(count = 4, width = 400, gap = 0, word = 101))
        assertEquals("two and one", 2, tilesPerRow(count = 3, width = 300, gap = 0, word = 101))
        assertEquals(1, tilesPerRow(count = 4, width = 400, gap = 10, word = 200))
        assertEquals(1, tilesPerRow(count = 0, width = 400, gap = 10, word = 0))
    }

    private companion object {
        const val LONG = "When hidden, swipe down from the top edge to see it"
        val TILES = listOf("New tab", "Bookmarked", "Share", "Find")
        val SEGMENTS = listOf("Left", "Right", "Opposite camera")
    }
}
