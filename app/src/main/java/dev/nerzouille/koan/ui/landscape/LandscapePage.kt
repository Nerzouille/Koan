package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.sheet.OverlayArea

/**
 * The page's place: from the sidebar to the screen's edge, under the camera hole when it is on that
 * side. Resized once per expand/collapse, translated while the panel moves.
 */
fun Modifier.besideSidebar(state: SidebarState): Modifier {
    // Read here, not in the layer: the inset and what the layer makes up for change together.
    val inset = state.pageInset
    return fillMaxSize()
        .padding(start = inset)
        .graphicsLayer { translationX = (state.width() - inset).toPx() }
}

/**
 * Where sheets and cards go in landscape: over the page, clear of the camera hole as the toasts
 * are. [covered]: a full page (Settings, History, Downloads) is over the sidebar too, and they go
 * in the middle of that.
 */
@Composable
internal fun SidebarState.overlayArea(covered: Boolean): OverlayArea {
    val hole = WindowInsets.displayCutout.asPaddingValues().calculateRightPadding(LayoutDirection.Ltr)
    val left = if (covered) 0.dp else pageInset
    val right = if (covered) 0.dp else hole
    return remember(left, right) { OverlayArea(left, right, sidebar = ::width) }
}
