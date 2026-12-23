package dev.nerzouille.koan.ui.landscape

import android.app.Application
import android.provider.Settings
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.core.graphics.ColorUtils
import androidx.test.core.app.ApplicationProvider
import dev.nerzouille.koan.data.SidebarTint
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.theme.KoanPalette
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SpaceColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs

/** The space's colour on the landscape sidebar: readable for any colour, and calm whatever the switches. */
@RunWith(RobolectricTestRunner::class)
class SidebarTintTest {
    @get:Rule
    val compose = createComposeRule()

    private val blue = space("blue", Color(0xFF5487F1))
    private val green = space("green", Color(0xFF4FB38A))
    private val pink = space("pink", Color(0xFFF25D9B))
    private val neutral = KoanPalette.Dark.Dock

    private var current by mutableStateOf<SpaceModel?>(null)
    private var tint by mutableStateOf(SidebarTint.OnSwitch)
    private var read: () -> Color = { Color.Unspecified }
    private var compositions = 0

    private fun space(id: String, color: Color) =
        SpaceModel(id, id, "", listOf(color), SpaceColors.of(listOf(color), KoanPalette.Dark), emptyList(), emptyList(), emptyList())

    private fun full(s: SpaceModel) = tintedPanel(s.colors.accent, neutral, dark = true)

    private fun show() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            KoanTheme(true) {
                read = rememberPanelColor(current, tint)
                SideEffect { compositions++ }
            }
        }
        compose.mainClock.advanceTimeBy(100)
    }

    /** The clock is stopped: the change is announced by hand, or no frame would see it. */
    private fun change(block: () -> Unit) = compose.runOnUiThread {
        block()
        Snapshot.sendApplyNotifications()
    }

    private fun go(s: SpaceModel?) = change { current = s }

    /** The colour on every frame for [ms]. */
    private fun watch(ms: Int): List<Color> = List(ms / 16) { compose.mainClock.advanceTimeByFrame(); read() }

    private fun distance(a: Color, b: Color) = maxOf(abs(a.red - b.red), abs(a.green - b.green), abs(a.blue - b.blue))

    private fun assertColor(expected: Color, actual: Color) = assertEquals(0f, distance(expected, actual), 0.01f)

    @Test
    fun `a switch tints the panel, neutral again after a second`() {
        current = blue
        show()
        go(green)
        watch(300)
        assertColor(full(green), read())
        watch(600)
        assertColor(full(green), read())
        watch(800)
        assertColor(neutral, read())
    }

    @Test
    fun `nothing moves at the start, even when the space comes late`() {
        show()
        go(blue)
        assertTrue(watch(1500).all { it == neutral })
        change { tint = SidebarTint.Always }
        assertTrue("a mode picked in Settings just shows", watch(300).drop(1).all { distance(it, full(blue)) < 0.01f })
    }

    @Test
    fun `fast switches go from colour to colour, without a jump or a way back to neutral`() {
        current = blue
        for (mode in listOf(SidebarTint.OnSwitch, SidebarTint.Always)) {
            change { tint = mode }
            if (mode == SidebarTint.OnSwitch) show() else watch(100)
            go(green)
            val seen = mutableListOf(read())
            seen += watch(250)
            repeat(4) { i ->
                go(if (i % 2 == 0) pink else green)
                seen += watch(96)
            }
            val step = seen.zipWithNext { a, b -> distance(a, b) }.max()
            assertTrue("$mode jumps by $step", step < 0.05f)
            val tinted = seen.drop(16).minOf { distance(it, neutral) }
            assertTrue("$mode falls back to neutral between two switches: $tinted", tinted > 0.06f)
            watch(300)
            assertColor(full(green), read())
        }
    }

    @Test
    fun `the fade never recomposes`() {
        current = blue
        show()
        go(green)
        watch(48)
        val before = compositions
        watch(1600)
        assertEquals(before, compositions)
    }

    @Test
    fun `without animations it changes at once, and back at once`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Settings.Global.putFloat(app.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        current = blue
        show()
        go(green)
        val colors = watch(1700).distinct()
        assertTrue("in between: $colors", colors.all { distance(it, neutral) < 0.01f || distance(it, full(green)) < 0.01f })
        assertTrue(colors.any { distance(it, full(green)) < 0.01f })
        assertColor(neutral, read())
    }

    /** Every hue, muted to pure, near-black to near-white: what a Zen theme can hold. */
    @Test
    fun `text and glyphs stay readable on any space colour`() {
        val hues = 0 until 360 step 6
        val lowest = sortedMapOf<String, Double>()
        val tones = listOf(0.2f, 0.6f, 1f).flatMap { s -> listOf(0.05f, 0.5f, 0.95f).map { l -> s to l } }
        val colors = hues.flatMap { h -> tones.map { (s, l) -> hsl(h.toFloat(), s, l) } }
        for (palette in listOf(KoanPalette.Light, KoanPalette.Dark)) {
            val ink = SidebarInk.of(palette, tinted = true)
            for (tinted in listOf(false, true)) for (c in colors + Color.Gray + Color.Black + Color.White) {
                val space = SpaceColors.of(listOf(c), palette)
                val panel = if (tinted) tintedPanel(space.accent, palette.Dock, palette.isDark) else palette.Dock
                val field = ink.field.compositeOver(panel)
                val pill = space.pill.compositeOver(panel)
                val pairs = mapOf(
                    "title" to (palette.TextPrimary to panel), "current title" to (palette.TextPrimary to field),
                    "space name" to (palette.TextPrimary to pill), "secondary" to (ink.secondary to panel),
                    "glyph" to (ink.glyph to panel), "hint" to (ink.hint to field),
                )
                pairs.forEach { (what, p) ->
                    val ratio = ColorUtils.calculateContrast(p.first.compositeOver(p.second).toArgb(), p.second.toArgb())
                    assertTrue("$what on $c, tinted $tinted, dark ${palette.isDark}: $ratio", ratio >= 4.5)
                    lowest.merge("tinted $tinted, dark ${palette.isDark}", ratio, ::minOf)
                }
            }
        }
        println("lowest contrast: $lowest")
    }

    private fun hsl(h: Float, s: Float, l: Float) = Color(ColorUtils.HSLToColor(floatArrayOf(h, s, l)))
}
