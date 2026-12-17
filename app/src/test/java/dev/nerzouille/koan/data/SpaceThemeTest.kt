package dev.nerzouille.koan.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class) // org.json is Android's
class SpaceThemeTest {
    @Test
    fun zensPresetListIsWhole() {
        assertEquals(63, ZenPresets.all.size)
        assertTrue(ZenPresets.all.all { p -> p.rgbs.size == if (p.algorithm == ZenPreset.Algorithm.ANALOGOUS) 3 else 1 })
    }

    @Test
    fun anAnalogousPresetIsSavedAsZenSavesIt() {
        // Zen's bright pink analogous preset: data-position 282,127, lightness 95.
        val preset = ZenPresets.all.first { it.algorithm == ZenPreset.Algorithm.ANALOGOUS && it.rgbs[0] == 0xF29BBB }
        val o = JSONObject(SpaceTheme.of(preset).toJson())
        assertEquals("gradient", o.getString("type"))
        assertEquals(0.5, o.getDouble("opacity"), 0.0)
        assertEquals(0.0, o.getDouble("texture"), 0.0)
        assertEquals("grain", o.getString("textureType"))
        val dots = o.getJSONArray("gradientColors")
        assertEquals(3, dots.length())
        val first = dots.getJSONObject(0)
        assertEquals(listOf(0xF2, 0x9B, 0xBB), (0 until 3).map { first.getJSONArray("c").getInt(it) })
        assertTrue(first.getBoolean("isPrimary"))
        assertFalse(first.getBoolean("isCustom"))
        assertEquals("analogous", first.getString("algorithm"))
        assertEquals(95, first.getInt("lightness"))
        assertEquals("explicit-lightness", first.getString("type"))
        assertEquals(282, first.getJSONObject("position").getInt("x"))
        assertEquals(127, first.getJSONObject("position").getInt("y"))
        // The other two: same distance from the middle (171, 171), 50° either side.
        val second = dots.getJSONObject(1).getJSONObject("position")
        val d0 = Math.hypot(282.0 - 171, 127.0 - 171)
        val d1 = Math.hypot(second.getInt("x") - 171.0, second.getInt("y") - 171.0)
        assertEquals(d0, d1, 1.0)
        assertFalse(dots.getJSONObject(1).getBoolean("isPrimary"))
    }

    @Test
    fun aGreyPresetKeepsZensBlackWhiteTypeAndItsColoursGoToRoom() {
        val grey = ZenPresets.all.last()
        val theme = SpaceTheme.of(grey)
        assertEquals("explicit-black-white", theme.type)
        assertEquals("floating", theme.algorithm)
        assertEquals(listOf((0xFF000000L or grey.rgbs[0].toLong())), theme.colors)
    }
}
