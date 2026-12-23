package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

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
