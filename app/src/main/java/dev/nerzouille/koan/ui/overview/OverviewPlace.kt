package dev.nerzouille.koan.ui.overview

import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import dev.nerzouille.koan.ui.theme.LandscapeTokens

/**
 * The overview in landscape: [place] is its size and never changes with the sidebar, which opens
 * over its side ([onRight]: the right one). [covered]: how much of it the sidebar covers now, read
 * in layers only. [edge]: the screen's edge on the other side, where the camera hole can be.
 */
@Stable
class OverviewPlace(val place: Modifier, val onRight: Boolean, val edge: WindowInsetsSides, val covered: () -> Dp) {
    companion object {
        /** All the sidebar can cover of it. */
        val Travel = LandscapeTokens.ExpandedWidth - LandscapeTokens.CollapsedWidth
    }
}

/** The cards: in the middle of what the sidebar leaves. */
internal fun Modifier.slideToMiddle(place: OverviewPlace?): Modifier =
    if (place == null) this else slide { (place.covered() / 2).let { if (place.onRight) -it else it } }

/** The header's start (back, the title): the sidebar's edge when it is on the left. The title keeps clear of its end. */
internal fun Modifier.slideWithStart(place: OverviewPlace?): Modifier =
    if (place == null || place.onRight) this else slide(place.covered)

internal fun Modifier.slideWithEnd(place: OverviewPlace?): Modifier =
    if (place == null || !place.onRight) this else slide { -place.covered() }

/** What the title gives up so that it never meets the header's end. */
internal fun Modifier.clearOfEnd(place: OverviewPlace?): Modifier =
    if (place == null) this else absolutePadding(right = OverviewPlace.Travel)

private fun Modifier.slide(x: () -> Dp): Modifier = graphicsLayer { translationX = x().toPx() }
