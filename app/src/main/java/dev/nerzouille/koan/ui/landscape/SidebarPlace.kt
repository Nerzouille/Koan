package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.theme.DrawerTokens
import dev.nerzouille.koan.ui.theme.LandscapeTokens

/**
 * A space's list coming in (a swipe's first frame, a tap on another space, the phone turned) has its
 * current tab in the middle, or as near as its ends allow. Set as it is first measured, before
 * anything is drawn: nothing scrolls on the screen. After that the scroll is the user's. [ready]:
 * its tabs are there; [row]: the current one's place among the list's items, -1 = none, left alone.
 */
@Composable
internal fun Modifier.startAtCurrent(list: LazyListState, ready: Boolean, row: Int): Modifier {
    val start = remember(list) { ListStart() }
    // Turning the phone, the first layouts still have the other orientation's height.
    val screen = LocalConfiguration.current.screenHeightDp.dp
    return layout { measurable, constraints ->
        if (ready && !start.done && constraints.maxHeight <= screen.roundToPx()) {
            start.done = true
            if (row >= 0) list.requestScrollToItem(row, -aboveCentred(constraints.maxHeight))
        }
        val p = measurable.measure(constraints)
        layout(p.width, p.height) { p.place(0, 0) }
    }
}

/** What is above a row in the middle of [height], less the list's own padding (px). */
private fun Density.aboveCentred(height: Int): Int =
    ((height - DrawerTokens.PinnedRowHeight.roundToPx()) / 2 - LandscapeTokens.ListGap.roundToPx()).coerceAtLeast(0)

private class ListStart {
    var done = false
}
