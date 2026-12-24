package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.overview.rememberIcon
import dev.nerzouille.koan.ui.theme.DrawerTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens

@Composable
internal fun Essentials(cards: List<CardModel>, onOpen: (String) -> Unit, modifier: Modifier) {
    Column(
        modifier.padding(bottom = LandscapeTokens.EssentialsBottom),
        verticalArrangement = Arrangement.spacedBy(LandscapeTokens.EssentialRowGap),
    ) {
        cards.chunked(LandscapeTokens.ESSENTIAL_COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(DrawerTokens.EssentialGap)) {
                row.forEach { card -> Essential(card, Modifier.weight(1f)) { onOpen(card.id) } }
                repeat(LandscapeTokens.ESSENTIAL_COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** [Essentials]' height for [count] of them. */
internal fun essentialsHeight(count: Int): Dp {
    if (count == 0) return 0.dp
    val rows = (count + LandscapeTokens.ESSENTIAL_COLUMNS - 1) / LandscapeTokens.ESSENTIAL_COLUMNS
    return LandscapeTokens.EssentialHeight * rows + LandscapeTokens.EssentialRowGap * (rows - 1) + LandscapeTokens.EssentialsBottom
}

/** An Essential's tile, the sidebar's only one. A dark icon in dark theme turns the tile itself light. */
@Composable
private fun Essential(card: CardModel, modifier: Modifier, onOpen: () -> Unit) {
    val palette = KoanTheme.colors
    val loaded = rememberIcon(card.url, card.icon.takeUnless { card.staticIcon })
    val light = !card.staticIcon && loaded.icon?.dark == true && palette.IconBacking.isSpecified
    Box(
        modifier
            .height(LandscapeTokens.EssentialHeight)
            .clip(RoundedCornerShape(LandscapeTokens.EssentialRadius))
            .background(LocalSidebarInk.current.tile)
            .then(if (light) Modifier.drawBehind { drawRect(palette.IconBacking, alpha = loaded.reveal.value) } else Modifier)
            .combinedClickable(onClick = onOpen),
        contentAlignment = Alignment.Center,
    ) { SidebarIcon(card, LandscapeTokens.EssentialIcon, { LandscapeTokens.EssentialIcon }, loaded, backing = false, exact = true) }
}
