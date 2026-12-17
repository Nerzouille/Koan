package dev.nerzouille.koan.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpaceIconsTest {
    @Test
    fun anAddressIsZensAndDrawsFromKoansDrawable() {
        val icon = SpaceIcons.address("game_controller")
        assertEquals("chrome://browser/skin/zen-icons/selectable/game-controller.svg", icon)
        assertEquals("zen_game_controller", dev.nerzouille.koan.ui.icons.assetName(icon))
        assertFalse(SpaceIcons.isEmoji(icon))
    }

    @Test
    fun anEmptyNameKeepsTheOldOne() {
        assertEquals("Reading", SpaceIcons.nameToSave("   ", "Reading"))
        assertEquals("Books", SpaceIcons.nameToSave(" Books ", "Reading"))
    }

    @Test
    fun aNewSpaceTakesTheFirstFreeName() {
        assertEquals("New space", SpaceIcons.newName(listOf("Work")))
        assertEquals("New space 2", SpaceIcons.newName(listOf("New space")))
        assertEquals("New space 3", SpaceIcons.newName(listOf("New space", "New space 2")))
    }

    @Test
    fun everyIconInThePickerIsOneOfZensOwn() {
        // The picker stores Zen's names (sync), and ZenIcon draws them from zen_<name>.
        val dir = java.io.File("src/main/res/drawable")
        SpaceIcons.all.forEach { assertTrue(it, java.io.File(dir, "zen_$it.xml").isFile) }
        assertEquals(87, SpaceIcons.all.size)
        assertEquals(87, SpaceIcons.all.toSet().size)
    }

    /** 2 rows and 5, tiles 10 px, 12 px apart: the sheet's icon grid in miniature. */
    private fun icons(count: Int, lead: Int = 1) = GlideLayout(count, 2, 5, 10f, 12f, 12f, lead)

    @Test
    fun everyItemHasItsOwnPlaceInBothLayouts() {
        for (layout in listOf(icons(23), icons(23, lead = 2))) {
            for (full in listOf(false, true)) {
                val places = (0 until 23).map { layout.place(it, full) }
                assertEquals("no two items share a place", places.size, places.toSet().size)
                assertTrue("every row in the grid", places.all { it.second < if (full) 5 else 2 })
            }
        }
    }

    @Test
    fun itemsFillColumnByColumnAndTheEmojiTileTakesTwoRows() {
        val layout = icons(8, lead = 2)
        // "+ Emoji" fills compact's first column; in full the icons go on under it.
        assertEquals(0 to 0, layout.place(0, full = false))
        assertEquals(1 to 0, layout.place(1, full = false))
        assertEquals(1 to 1, layout.place(2, full = false))
        assertEquals(0 to 2, layout.place(1, full = true))
        assertEquals(1 to 0, layout.place(4, full = true))
    }

    @Test
    fun anItemGlidesFromItsCompactPlaceToItsFullOne() {
        val layout = icons(23)
        // Item 7: compact column 3 row 1, full column 1 row 2.
        assertEquals(36f, layout.x(7, 0f))
        assertEquals(12f, layout.y(7, 0f))
        assertEquals(12f, layout.x(7, 1f))
        assertEquals(24f, layout.y(7, 1f))
        assertEquals(24f, layout.x(7, 0.5f))
        assertEquals(18f, layout.y(7, 0.5f))
    }

    @Test
    fun everyItemCanBeScrolledToInBothHeights() {
        val layout = icons(40)
        for (progress in listOf(0f, 0.5f, 1f)) {
            var anchor = 0f
            repeat(100) { anchor = layout.scrolled(anchor, progress, 50f, 10f).first }
            // Scrolled to the end, the last item is in view.
            val scroll = layout.scrollPx(anchor, progress, 50f)
            val x = layout.x(39, progress) - scroll
            assertTrue("last item at $x", x >= 0f && x + 10f <= 50f + 1e-3f)
            assertTrue(39 in layout.visible(progress, scroll, 50f))
        }
    }

    @Test
    fun scrollingStopsAtBothEnds() {
        val layout = icons(40)
        assertEquals(0f, layout.scrolled(0f, 0f, 50f, -30f).second)
        val (end, _) = layout.scrolled(0f, 0f, 50f, 10_000f)
        assertEquals(0f, layout.scrolled(end, 0f, 50f, 5f).second)
    }

    @Test
    fun theChosenItemIsInViewAtOpeningInBothHeights() {
        val layout = icons(40)
        for (chosen in listOf(1, 9, 25, 39)) {
            val anchor = layout.openingAnchor(chosen, visibleColumns = 3)
            for (progress in listOf(0f, 1f)) {
                val x = layout.x(chosen, progress) - layout.scrollPx(anchor, progress, 50f)
                assertTrue("item $chosen at $x (progress $progress)", x >= 0f && x + 10f <= 50f)
            }
        }
        assertEquals(0f, layout.openingAnchor(-1, 3))
        // Item 25 (compact column 12): opens at a column's start in both layouts, none cut at the left.
        assertEquals(20f, layout.openingAnchor(25, visibleColumns = 3))
        // Whatever the chosen item, with 5 columns in view (the phone): a column start at both heights.
        val wide = icons(88, lead = 2)
        for (chosen in 1 until 88) {
            val anchor = wide.openingAnchor(chosen, visibleColumns = 5).toInt()
            assertEquals("item $chosen opens mid-column ($anchor)", 0, anchor % 10)
            val x = wide.x(chosen, 0f) - wide.scrollPx(anchor.toFloat(), 0f, 72f)
            assertTrue("item $chosen at $x", x >= 0f && x + 10f <= 72f)
        }
    }

    @Test
    fun everyPresetShowsOnceOneToneFamilyPerColumn() {
        val order = swatchOrder()
        val presets = dev.nerzouille.koan.data.ZenPresets.all
        assertEquals(NONE, order[0])
        assertEquals("every preset once", presets.indices.toList(), order.filter { it >= 0 }.sorted())
        assertEquals("whole columns of 6", 0, order.size % 6)
        // After the neutrals' columns: each column one hue, its 3 colours then their 3 gradients.
        val firstHue = order.indexOfFirst { it in 0 until 54 }
        assertEquals(12, firstHue)
        order.drop(firstHue).chunked(6).forEach { column ->
            val (singles, gradients) = column.chunked(3)
            singles.zip(gradients).forEach { (single, gradient) -> assertEquals(presets[single].rgbs[0], presets[gradient].rgbs[0]) }
            // Every row one tier at both heights (3 rows in compact, 6 in full): pastel, bright, dark.
            assertEquals(listOf(1, 0, 2, 1, 0, 2), column.map { it / 18 })
        }
    }
}
