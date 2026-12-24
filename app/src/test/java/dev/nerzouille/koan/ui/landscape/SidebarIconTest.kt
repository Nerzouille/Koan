package dev.nerzouille.koan.ui.landscape

import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.overview.sharpSize
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SidebarIconTest {
    @Test
    fun `36, and 44 the current tab when collapsed`() {
        assertEquals(36f, iconSize(open = 0f, selected = 0f).value, 0.01f)
        assertEquals(44f, iconSize(open = 0f, selected = 1f).value, 0.01f)
        assertEquals(36f, iconSize(open = 1f, selected = 0f).value, 0.01f)
        assertEquals(36f, iconSize(open = 1f, selected = 1f).value, 0.01f)
    }

    @Test
    fun `an icon is never drawn past its own size`() {
        for (density in listOf(2f, 2.75f, 3.5f, 4f)) for (px in listOf(16, 32, 64, 128, 192)) {
            for (target in listOf(22.dp, 36.dp, 48.dp, 64.dp)) {
                val drawn = sharpSize(target, px, density)
                assertTrue("$px px at $drawn, $density", drawn.value * density <= px + 0.01f && drawn <= target)
            }
        }
        assertEquals("large enough: in full", 36.dp, sharpSize(36.dp, 128, density = 3.5f))
        assertEquals("up to the floor, no further", 24.dp, sharpSize(36.dp, 32, density = 3.5f, floor = 24.dp))
        assertEquals("over the floor", 90 / 3.5f, sharpSize(36.dp, 90, density = 3.5f, floor = 24.dp).value, 0.01f)
        assertEquals("a smaller place wins", 22.dp, sharpSize(22.dp, 16, density = 3.5f, floor = 24.dp))
        assertEquals("smaller: at its own size", 64 / 3.2f, sharpSize(36.dp, 64, density = 3.2f).value, 0.01f)
    }

    @Test
    fun `the current icon fits its 48dp slot, and the slot the collapsed panel`() {
        assertTrue(LandscapeTokens.IconCurrent <= LandscapeTokens.IconSlot)
        assertTrue(LandscapeTokens.EdgeInset + LandscapeTokens.IconSlot <= LandscapeTokens.CollapsedWidth)
    }
}
