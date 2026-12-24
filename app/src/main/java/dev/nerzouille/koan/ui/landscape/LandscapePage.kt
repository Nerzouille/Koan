package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.overview.OverviewPlace
import dev.nerzouille.koan.ui.sheet.OverlayArea
import dev.nerzouille.koan.ui.sideBars
import dev.nerzouille.koan.ui.sideSafe
import dev.nerzouille.koan.ui.theme.LandscapeTokens

/** A phone held sideways gets the sidebar; an upright one, a tablet and a small window keep the dock. */
internal fun sidebarFits(widthDp: Int, heightDp: Int): Boolean =
    widthDp > heightDp && heightDp < LandscapeTokens.MAX_HEIGHT_DP && widthDp >= LandscapeTokens.MIN_WIDTH_DP

/**
 * The page and, over it, the one Back is closing ([closing]): both beside the sidebar ([beside]), or
 * both on the whole window. Never under a navigation bar on a side.
 */
@Composable
internal fun PagePlace(beside: SidebarState?, closing: @Composable () -> Unit, page: @Composable () -> Unit) {
    val place = if (beside != null) Modifier.besideSidebar(beside) else Modifier.fillMaxSize()
    val bar = if (beside != null) WindowInsets.sideBars.only(beside.pageEdge) else WindowInsets.sideBars
    Box(place.windowInsetsPadding(bar)) {
        page()
        closing()
    }
}

/**
 * The page's place: from the sidebar to the screen's other edge, under the camera hole when it is on
 * that side. Resized once per expand/collapse. While the panel moves, a page on its right is
 * translated with it; a page on its left keeps its place, and the panel covers or uncovers its end.
 */
fun Modifier.besideSidebar(state: SidebarState): Modifier {
    // Read here, not in the layer: the inset and what the layer makes up for change together.
    val inset = state.pageInset
    if (state.onRight) return fillMaxSize().absolutePadding(right = inset)
    return fillMaxSize()
        .absolutePadding(left = inset)
        .graphicsLayer { translationX = (state.pageStart() - inset).toPx() }
}

/**
 * The overview's place: always as wide as beside the collapsed sidebar, so nothing in it is laid
 * out again. As the sidebar opens over it, its cards slide to the middle of what is left.
 */
fun SidebarState.overviewPlace(): OverviewPlace {
    val inset = LandscapeTokens.CollapsedWidth + cutoutExtra
    val right = onRight
    val place = Modifier.fillMaxSize().absolutePadding(left = if (right) 0.dp else inset, right = if (right) inset else 0.dp)
    return OverviewPlace(place, right, pageEdge) { pageStart() - inset }
}

/** The screen's edge the page runs to, where the camera hole or the navigation bar can be: the side without the sidebar. */
val SidebarState.pageEdge: WindowInsetsSides get() = if (onRight) WindowInsetsSides.Left else WindowInsetsSides.Right

/**
 * Where sheets and cards go in landscape: over the page, clear of the camera hole and of the
 * navigation bar, as the toasts are. [covered]: a full page (Settings, History, Downloads) is over
 * the sidebar too, and they go in the middle of its column.
 */
@Composable
internal fun SidebarState.overlayArea(covered: Boolean): OverlayArea {
    // A full page's column is between the bars only (it is narrower than the camera holes leave).
    val sides = (if (covered) WindowInsets.sideBars else WindowInsets.sideSafe).asPaddingValues()
    val left = sides.calculateLeftPadding(LayoutDirection.Ltr)
    val end = sides.calculateRightPadding(LayoutDirection.Ltr)
    val right = onRight
    val beside = if (!covered) pageInset else if (right) end else left
    val edge = if (right) left else end
    return remember(beside, edge, right) {
        OverlayArea(if (right) edge else beside, if (right) beside else edge, sidebar = ::width, onRight = right)
    }
}
