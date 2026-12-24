package dev.nerzouille.koan.ui.settings

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp

/**
 * The space sheet's grids: every item of [layout], each placed by a draw-only translation between
 * its compact and full place at the sheet's [progress] (0 compact, 1 full), so pulling the sheet
 * moves no layout and recomposes nothing but the items coming into view. Scrolls sideways (its
 * own scroll, kept as an anchor: [GlideLayout.scrolled]). Only the items in view are composed.
 *
 * New rather than LazyHorizontalGrid: a lazy grid has one row count, and the items have to glide
 * between two.
 */
@Composable
internal fun GlideGrid(
    layout: GlideLayout,
    state: GlideGridState,
    progress: () -> Float,
    height: Dp,
    modifier: Modifier = Modifier,
    item: @Composable (Int) -> Unit,
) {
    val scroll = rememberScrollableState { delta ->
        val (anchor, used) = layout.scrolled(state.anchor, progress(), state.viewportPx, delta)
        state.anchor = anchor
        used
    }
    val shown by remember(layout, state) {
        derivedStateOf {
            val p = progress()
            layout.visible(p, layout.scrollPx(state.anchor, p, state.viewportPx), state.viewportPx)
        }
    }
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clipToBounds()
            .onSizeChanged { state.viewportPx = it.width.toFloat() }
            .scrollable(scroll, Orientation.Horizontal, reverseDirection = true),
    ) {
        for (i in shown) {
            key(i) {
                Box(
                    Modifier.graphicsLayer {
                        val p = progress()
                        translationX = layout.x(i, p) - layout.scrollPx(state.anchor, p, state.viewportPx)
                        translationY = layout.y(i, p)
                    },
                ) { item(i) }
            }
        }
    }
}
