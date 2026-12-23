package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.coerceAtLeast
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.overview.Favicon
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.SearchCardTokens

/** The results as cards in one row, what Enter does first; three fit, more scroll sideways. */
@Composable
internal fun SearchCardRow(items: List<SearchItem>, modifier: Modifier = Modifier) {
    val colors = KoanTheme.colors.SearchCards
    val gap = LandscapeTokens.SearchRowGap
    val shape = RoundedCornerShape(SearchCardTokens.Radius)
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val n = LandscapeTokens.SEARCH_CARDS
        val card = ((maxWidth - gap * (n + 1)) / n).coerceAtLeast(LandscapeTokens.SearchCardMinWidth)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(gap), contentPadding = PaddingValues(horizontal = gap)) {
            items(items, key = { it.key }) { item ->
                Row(
                    Modifier
                        .animateItem()
                        .size(card, LandscapeTokens.SearchCardHeight)
                        .clip(shape)
                        .background(colors.card)
                        .border(SearchCardTokens.Edge, colors.edge, shape)
                        .clickable(onClick = item.open)
                        .padding(horizontal = SearchCardTokens.IconGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ItemIcon(item)
                    Column(Modifier.weight(1f)) {
                        ItemTitle(item)
                        if (item.detail.isNotEmpty()) ItemDetail(item)
                    }
                }
            }
        }
    }
}

/**
 * The results as a list, 48dp each: three fit above Gboard, more scroll. [up]: from the bottom (the
 * field is at the bottom too), what Enter does nearest the field.
 */
@Composable
internal fun SearchList(items: List<SearchItem>, up: Boolean, shape: Shape, modifier: Modifier = Modifier) {
    LazyColumn(modifier.clip(shape).background(KoanTheme.colors.SearchCards.card), reverseLayout = up) {
        items(items, key = { it.key }) { item ->
            Row(
                Modifier
                    .animateItem()
                    .fillMaxWidth()
                    .height(LandscapeTokens.SearchRowHeight)
                    .clickable(onClick = item.open)
                    .padding(start = SearchCardTokens.Padding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ItemIcon(item)
                ListText(item)
            }
        }
    }
}

@Composable
private fun RowScope.ListText(item: SearchItem) {
    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
        ItemTitle(item, Modifier.weight(1f, fill = false))
        if (item.detail.isNotEmpty()) {
            Spacer(Modifier.width(SearchCardTokens.HeaderGap))
            ItemDetail(item)
        }
    }
    val fill = item.fill
    if (fill == null) {
        Spacer(Modifier.width(SearchCardTokens.Padding))
    } else {
        KoanIconButton(
            KoanIcons.FillIn, fill, LandscapeTokens.SearchRowHeight, SearchCardTokens.FillGlyph,
            KoanTheme.colors.TextSecondary, contentDescription = "Fill in",
        )
    }
}

@Composable
private fun ItemIcon(item: SearchItem) {
    Box(Modifier.size(SearchCardTokens.FaviconSlot), contentAlignment = Alignment.Center) {
        if (item.site != null) {
            Favicon(item.site, SearchCardTokens.Favicon)
        } else {
            Icon(KoanIcons.Search, null, tint = KoanTheme.colors.TextSecondary, modifier = Modifier.size(SearchCardTokens.SuggestionGlyph))
        }
    }
    Spacer(Modifier.width(SearchCardTokens.IconGap))
}

@Composable
private fun ItemTitle(item: SearchItem, modifier: Modifier = Modifier) = Text(
    item.title, modifier, color = KoanTheme.colors.TextPrimary, fontSize = SearchCardTokens.ItemTitle,
    lineHeight = SearchCardTokens.ItemTitleLine, fontWeight = if (item.key == "top") FontWeight.SemiBold else null,
    maxLines = 1, overflow = TextOverflow.Ellipsis,
)

@Composable
private fun ItemDetail(item: SearchItem) = Text(
    item.detail, color = KoanTheme.colors.TextSecondary, fontSize = SearchCardTokens.ItemSub,
    lineHeight = SearchCardTokens.ItemSubLine, maxLines = 1, overflow = TextOverflow.Ellipsis,
)
