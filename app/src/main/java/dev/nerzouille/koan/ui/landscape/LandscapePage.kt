package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import dev.nerzouille.koan.ui.theme.KoanTheme

/**
 * The page's place: between the sidebar and the camera hole when it is on the page's side. Resized
 * once per expand/collapse, translated while the panel moves.
 */
fun Modifier.besideSidebar(state: SidebarState): Modifier {
    // Read here, not in the layer: the inset and what the layer makes up for change together.
    val inset = state.pageInset
    return fillMaxSize()
        .padding(start = inset, end = state.pageCutout)
        .graphicsLayer { translationX = (state.width() - inset).toPx() }
}

/** The strip the page leaves to the camera hole; over the page, which slides under it as the panel moves. */
@Composable
fun CutoutStrip(state: SidebarState, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxHeight().width(state.pageCutout).background(KoanTheme.colors.Base))
}
