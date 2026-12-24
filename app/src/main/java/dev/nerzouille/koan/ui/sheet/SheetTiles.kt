package dev.nerzouille.koan.ui.sheet

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import dev.nerzouille.koan.ui.theme.SheetTokens

/**
 * Quick actions side by side ([SheetTile]), as wide as each other: all on one row, or on more when
 * the text is so large that a label's longest word wouldn't fit its tile.
 */
@Composable
fun SheetTiles(modifier: Modifier = Modifier, tiles: @Composable () -> Unit) {
    Layout(tiles, modifier.fillMaxWidth()) { measurables, constraints ->
        val gap = SheetTokens.TileGap.roundToPx()
        val width = constraints.maxWidth
        val word = measurables.maxOfOrNull { it.minIntrinsicWidth(Constraints.Infinity) } ?: 0
        val rows = measurables.chunked(tilesPerRow(measurables.size, width, gap, word)).map { row ->
            val room = width - gap * (row.size - 1)
            val height = row.maxOf { it.minIntrinsicHeight(room / row.size) }
            // The last pixels too: each tile ends where its share does.
            row.mapIndexed { i, tile -> tile.measure(Constraints.fixed(room * (i + 1) / row.size - room * i / row.size, height)) }
        }
        layout(width, rows.sumOf { it.first().height } + gap * (rows.size - 1).coerceAtLeast(0)) {
            var y = 0
            rows.forEach { row ->
                var x = 0
                row.forEach { it.placeRelative(x, y); x += it.width + gap }
                y += row.first().height + gap
            }
        }
    }
}

/**
 * How many of [count] tiles go on a row [width] wide so that the longest word, [word] wide, fits
 * each: as few rows as it takes, evenly filled (four are two and two, never three and one).
 */
internal fun tilesPerRow(count: Int, width: Int, gap: Int, word: Int): Int {
    val most = (count downTo 2).firstOrNull { (width - gap * (it - 1)) / it >= word } ?: 1
    val rows = (count + most - 1) / most
    return if (rows <= 1) most else (count + rows - 1) / rows
}
