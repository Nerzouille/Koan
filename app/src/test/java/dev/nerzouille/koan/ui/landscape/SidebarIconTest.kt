package dev.nerzouille.koan.ui.landscape

import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SidebarIconTest {
    @Test
    fun `36 collapsed, 44 the current tab, 32 expanded for both`() {
        assertEquals(36f, iconSize(open = 0f, selected = 0f).value, 0.01f)
        assertEquals(44f, iconSize(open = 0f, selected = 1f).value, 0.01f)
        assertEquals(32f, iconSize(open = 1f, selected = 0f).value, 0.01f)
        assertEquals(32f, iconSize(open = 1f, selected = 1f).value, 0.01f)
    }

    @Test
    fun `an icon under 64px is drawn smaller, down to 20 of 32dp`() {
        assertEquals(32.dp, sharpSize(32.dp, 64, density = 2.75f))
        assertEquals(48f / 2f, sharpSize(32.dp, 48, density = 2f).value, 0.01f)
        assertEquals(20f, sharpSize(32.dp, 16, density = 2.75f).value, 0.01f)
        assertEquals("never past the square", 22.dp, sharpSize(22.dp, 48, density = 1f))
    }

    @Test
    fun `at larger sizes a source is scaled up by 1,4 at most, never under 32dp`() {
        assertEquals("180px touch icon", 48.dp, sharpSize(48.dp, 180, density = 2.75f))
        assertEquals(48.dp, sharpSize(48.dp, 128, density = 2.75f))
        assertEquals(72 * 1.4f / 2.75f, sharpSize(48.dp, 72, density = 2.75f).value, 0.01f)
        assertEquals(32.dp, sharpSize(48.dp, 64, density = 3.5f))
    }

    @Test
    fun `the current icon fits its 48dp slot, and the slot the collapsed panel`() {
        assertTrue(LandscapeTokens.IconCurrent <= LandscapeTokens.IconSlot)
        assertTrue(LandscapeTokens.EdgeInset + LandscapeTokens.IconSlot <= LandscapeTokens.CollapsedWidth)
    }
}
