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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.TextScaleAtMost
import dev.nerzouille.koan.ui.overview.Favicon
import dev.nerzouille.koan.ui.privacy.PrivateSearchNotice
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.SearchCardTokens

/**
 * The results as cards in one row, what Enter does first; as many fit as [LandscapeTokens.SEARCH_CARDS]
 * says, more scroll sideways. [private]: what Private search keeps comes last, as in portrait.
 */
@Composable
internal fun SearchCardRow(
    items: List<SearchItem>,
    enabled: Boolean,
    private: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = LandscapeTokens.SearchCardHeight,
) {
    val gap = LandscapeTokens.SearchGap
    val list = rememberLazyListState()
    // New results show from the best one: a lazy row would stay on the card it had first.
    val keys = items.map { it.key }
    DisposableEffect(keys) {
        list.requestScrollToItem(0)
        onDispose { }
    }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val n = LandscapeTokens.SEARCH_CARDS
        val card = ((maxWidth - gap * (n + 1)) / n).coerceAtLeast(LandscapeTokens.SearchCardMinWidth)
        LazyRow(state = list, horizontalArrangement = Arrangement.spacedBy(gap), contentPadding = PaddingValues(horizontal = gap)) {
            items(items, key = { it.key }) { ResultCard(it, enabled, height, Modifier.animateItem().width(card)) }
            if (private) {
                item(key = "private") {
                    PrivateSearchNotice(Modifier.animateItem().size(card * 2 + gap, height))
                }
            }
        }
    }
}

/** The card can't grow (the keyboard is right under it): its text only grows while both lines fit. */
@Composable
private fun ResultCard(item: SearchItem, enabled: Boolean, height: Dp, modifier: Modifier) {
    val colors = KoanTheme.colors.SearchCards
    val shape = RoundedCornerShape(SearchCardTokens.Radius)
    Row(
        modifier
            .height(height)
            .clip(shape)
            .background(colors.card)
            .border(SearchCardTokens.Edge, colors.edge, shape)
            .clickable(enabled, onClick = item.open)
            .padding(horizontal = SearchCardTokens.IconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ItemIcon(item)
        Column(Modifier.weight(1f)) {
            TextScaleAtMost(height.value / (SearchCardTokens.ItemTitleLine.value + SearchCardTokens.ItemSubLine.value)) {
                ItemTitle(item)
                if (item.detail.isNotEmpty()) ItemDetail(item)
            }
        }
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
private fun ItemTitle(item: SearchItem) = Text(
    item.title, color = KoanTheme.colors.TextPrimary, fontSize = SearchCardTokens.ItemTitle,
    lineHeight = SearchCardTokens.ItemTitleLine, fontWeight = if (item.key == "top") FontWeight.SemiBold else null,
    maxLines = 1, overflow = TextOverflow.Ellipsis,
)

@Composable
private fun ItemDetail(item: SearchItem) = Text(
    item.detail, color = KoanTheme.colors.TextSecondary, fontSize = SearchCardTokens.ItemSub,
    lineHeight = SearchCardTokens.ItemSubLine, maxLines = 1, overflow = TextOverflow.Ellipsis,
)
