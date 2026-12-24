package dev.nerzouille.koan.ui.kit

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import dev.nerzouille.koan.ui.sideBars
import dev.nerzouille.koan.ui.theme.SettingsTokens

/**
 * A full page's content: [SettingsTokens.ColumnMaxWidth] wide at most (with the page's own side
 * [padding] around it), in the middle. The page's surface, wash and scrolling stay as wide as the
 * screen; a phone in portrait is narrower than that, so nothing changes there.
 */
fun Modifier.contentColumn(padding: Dp = SettingsTokens.Padding): Modifier = layout { measurable, constraints ->
    val cap = (SettingsTokens.ColumnMaxWidth + padding * 2).roundToPx()
    val width = minOf(constraints.maxWidth, cap)
    val p = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, p.height) { p.place((constraints.maxWidth - width) / 2, 0) }
}

/** The same column for a list that scrolls across the whole screen (less a navigation bar on a side): its content's side padding. */
@Composable
fun contentColumnSide(): Dp {
    val density = LocalDensity.current
    val bars = WindowInsets.sideBars
    val taken = bars.getLeft(density, LayoutDirection.Ltr) + bars.getRight(density, LayoutDirection.Ltr)
    val width = with(density) { (LocalWindowInfo.current.containerSize.width - taken).toDp() }
    return maxOf(SettingsTokens.Padding, (width - SettingsTokens.ColumnMaxWidth) / 2)
}
