package dev.nerzouille.koan.ui.landscape

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class SidebarIconTest {
    @Test
    fun `32 collapsed, 38 the current tab, 22 expanded for both`() {
        assertEquals(32f, iconSize(open = 0f, selected = 0f).value, 0.01f)
        assertEquals(38f, iconSize(open = 0f, selected = 1f).value, 0.01f)
        assertEquals(22f, iconSize(open = 1f, selected = 0f).value, 0.01f)
        assertEquals(22f, iconSize(open = 1f, selected = 1f).value, 0.01f)
    }

    @Test
    fun `an icon under 64px is drawn smaller, down to 20 of 32dp`() {
        assertEquals(32.dp, sharpSize(32.dp, 64, density = 2.75f))
        assertEquals(48f / 2f, sharpSize(32.dp, 48, density = 2f).value, 0.01f)
        assertEquals(20f, sharpSize(32.dp, 16, density = 2.75f).value, 0.01f)
        assertEquals("never past the square", 22.dp, sharpSize(22.dp, 48, density = 1f))
    }
}
