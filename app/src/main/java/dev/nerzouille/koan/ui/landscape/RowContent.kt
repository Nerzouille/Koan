package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.lerp
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.DrawerTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens

/** A row's icon and title, then [end] (expanded only). [selected] 0..1: the current tab. */
@Composable
internal fun RowScope.RowContent(
    state: SidebarState,
    card: CardModel,
    current: Boolean,
    selected: () -> Float,
    end: @Composable () -> Unit,
) {
    Box(Modifier.size(LandscapeTokens.IconSlot), contentAlignment = Alignment.Center) {
        SidebarIcon(card, LandscapeTokens.IconCurrent, { iconSize(state.open, selected()) })
    }
    Text(
        card.title.ifBlank { card.url },
        color = KoanTheme.colors.TextPrimary,
        fontSize = LandscapeTokens.TitleSize, fontWeight = if (current) FontWeight.Medium else FontWeight.Normal,
        maxLines = 1, overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f).clearOfPanel(state),
    )
    Box(Modifier.graphicsLayer { alpha = state.open }) { end() }
}

/** A tab just closed, as it was, sliding away under the row above; it takes no touch. */
@Composable
internal fun ClosedRow(state: SidebarState, row: LeavingRow) {
    val field = LocalSidebarInk.current.field
    Row(
        Modifier
            .slideUnder(row)
            .fillMaxWidth()
            .height(DrawerTokens.PinnedRowHeight)
            .clip(RoundedCornerShape(LandscapeTokens.RowRadius))
            .drawBehind { if (row.current) drawRect(field, alpha = state.open) }
            .clearAndSetSemantics { },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowContent(state, row.card, row.current, { if (row.current) 1f else 0f }) {}
    }
}

/** A title starts at the end of the icon's slot, inside the collapsed panel's edge: collapsed, it waits past it. */
internal fun Modifier.clearOfPanel(state: SidebarState) =
    graphicsLayer { translationX = BarTokens.RowPadding.toPx() * (1f - state.open) }

/** A row's icon now: 36dp, 44 the current tab when collapsed; [selected] 0..1, [open] 0..1. */
internal fun iconSize(open: Float, selected: Float): Dp =
    lerp(LandscapeTokens.TabIcon, LandscapeTokens.IconCurrent, selected * (1f - open))
