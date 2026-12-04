package dev.nerzouille.koan.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import dev.nerzouille.koan.search.Hit
import dev.nerzouille.koan.search.TopHit
import dev.nerzouille.koan.search.displayHost
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.icons.ZenIcon
import dev.nerzouille.koan.ui.kit.KoanDivider
import dev.nerzouille.koan.ui.overview.Favicon
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SearchCardTokens as T
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The card on the field: what Enter does (the completed page, the address, a search), or the link
 * just copied with an "Open" pill.
 */
@Composable
internal fun TopHitRow(top: TopHit, actions: SearchActions, hideIcon: Boolean = false) {
    val palette = KoanTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .height(T.TopRow)
            .then(
                if (top.kind == TopHit.Kind.Prompt) {
                    Modifier
                } else {
                    Modifier.clickable {
                        if (top.kind == TopHit.Kind.Page && top.hit != null) actions.open(top.hit) else actions.search(top.url)
                    }
                },
            )
            .padding(horizontal = T.Padding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            // hideIcon: the "@" picker's tile is on its way here ([SearchPicker]).
            Modifier
                .size(T.TopIcon)
                .graphicsLayer { alpha = if (hideIcon) 0f else 1f }
                .clip(RoundedCornerShape(TOP_ICON_RADIUS))
                .background(palette.GroupedRow),
            contentAlignment = Alignment.Center,
        ) {
            when (top.kind) {
                TopHit.Kind.Copied -> Icon(KoanIcons.Link, null, tint = palette.TextSecondary, modifier = Modifier.size(TOP_GLYPH))
                else -> Favicon(top.icon, TOP_GLYPH)
            }
        }
        Spacer(Modifier.width(T.IconGap))
        Column(Modifier.weight(1f)) {
            Text(
                top.title, color = palette.TextPrimary, fontSize = T.TopTitle, lineHeight = T.TopTitleLine,
                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            if (top.subtitle.isNotEmpty()) {
                Text(
                    top.subtitle, color = palette.TextSecondary, fontSize = T.TopSub, lineHeight = T.TopSubLine,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(T.IconGap))
        if (top.kind == TopHit.Kind.Copied) {
            Box(
                Modifier
                    .height(T.OpenPill)
                    .clip(CircleShape)
                    .background(palette.Primary)
                    .padding(horizontal = PILL_PAD),
                contentAlignment = Alignment.Center,
            ) { Text("Open", color = palette.OnPrimary, fontSize = OPEN_TEXT, fontWeight = FontWeight.SemiBold) }
        } else if (top.kind != TopHit.Kind.Prompt) {
            val shape = RoundedCornerShape(HINT_RADIUS)
            Box(
                Modifier
                    .height(T.EnterHint)
                    .border(T.Edge, KoanTheme.colors.SearchCards.edge, shape)
                    .padding(horizontal = HINT_PAD),
                contentAlignment = Alignment.Center,
            ) { Text("Enter", color = palette.TextSecondary, fontSize = T.EnterText, fontWeight = FontWeight.Medium) }
        }
    }
}

/** A page (open tab, history, bookmark): favicon, title, host; an open tab in another space shows it. */
@Composable
internal fun ItemRow(hit: Hit, currentSpace: Int, actions: SearchActions) {
    val palette = KoanTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .height(T.ItemRow)
            .clickable { actions.open(hit) }
            .padding(horizontal = T.Padding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(T.FaviconSlot), contentAlignment = Alignment.Center) { Favicon(hit.url, T.Favicon) }
        Spacer(Modifier.width(T.IconGap))
        Column(Modifier.weight(1f)) {
            Text(
                hit.title.ifBlank { displayHost(hit.url) }, color = palette.TextPrimary, fontSize = T.ItemTitle,
                lineHeight = T.ItemTitleLine, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Text(
                displayHost(hit.url), color = palette.TextSecondary, fontSize = T.ItemSub,
                lineHeight = T.ItemSubLine, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        (hit.payload as? TabTarget)?.takeIf { it.spaceIndex != currentSpace }?.let { target ->
            Spacer(Modifier.width(CHIP_GAP))
            Row(
                Modifier
                    .height(T.SpaceChip)
                    .clip(CircleShape)
                    .background(palette.GroupedRow)
                    .padding(horizontal = CHIP_PAD),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!target.spaceIcon.isNullOrBlank()) {
                    ZenIcon(target.spaceIcon, CHIP_ICON, tint = palette.TextPrimary)
                    Spacer(Modifier.width(CHIP_ICON_GAP))
                }
                Text(target.spaceName, color = palette.TextPrimary, fontSize = T.EnterText, maxLines = 1)
            }
        }
    }
}

/**
 * An engine's suggestion: the part not typed yet in SemiBold; a tap searches it, the arrow puts it
 * in the field to go on typing.
 */
@Composable
internal fun SuggestionRow(text: String, typed: String, onSearch: () -> Unit, onFill: () -> Unit) {
    val palette = KoanTheme.colors
    val styled = remember(text, typed) {
        val t = typed.trim()
        val prefix = if (t.isNotEmpty() && text.startsWith(t, ignoreCase = true)) t.length else 0
        buildAnnotatedString {
            append(text.substring(0, prefix))
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(text.substring(prefix)) }
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .height(T.SuggestionRow)
            .clickable(onClick = onSearch)
            .padding(start = T.Padding, end = FILL_END),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(T.FaviconSlot), contentAlignment = Alignment.Center) {
            Icon(KoanIcons.Search, null, tint = palette.TextSecondary, modifier = Modifier.size(T.SuggestionGlyph))
        }
        Spacer(Modifier.width(T.IconGap))
        Text(
            styled, color = palette.TextPrimary, fontSize = T.SuggestionText, lineHeight = T.SuggestionLine,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
        )
        Box(
            Modifier.size(T.FillButton).clip(CircleShape).clickable(onClick = onFill),
            contentAlignment = Alignment.Center,
        ) { Icon(KoanIcons.FillIn, "Fill in", tint = palette.TextSecondary, modifier = Modifier.size(T.FillGlyph)) }
    }
}

/** A card's header: a small glyph (or the engine's favicon) and its label. */
@Composable
internal fun SectionHeader(label: String, glyph: ImageVector?, favicon: String? = null) {
    val colors = KoanTheme.colors.SearchCards
    Row(
        Modifier.fillMaxWidth().height(T.Header).padding(horizontal = T.Padding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            glyph != null -> Icon(glyph, null, tint = colors.label, modifier = Modifier.size(T.HeaderGlyph))
            !favicon.isNullOrEmpty() -> Favicon(favicon, T.HeaderGlyph)
        }
        Spacer(Modifier.width(T.HeaderGap))
        Text(
            label, color = colors.label, fontSize = T.HeaderText, lineHeight = T.HeaderLine,
            fontWeight = FontWeight.SemiBold, letterSpacing = T.HeaderTracking, maxLines = 1,
        )
    }
}

@Composable
internal fun RowDivider() = KoanDivider(inset = T.DividerInset, thickness = T.Edge)

internal val TOP_ICON_RADIUS = 10.dp
internal val TOP_GLYPH = 22.dp
private val PILL_PAD = 14.dp
private val OPEN_TEXT = 14.sp
private val HINT_RADIUS = 8.dp
private val HINT_PAD = 8.dp
private val CHIP_GAP = 8.dp
private val CHIP_PAD = 10.dp
private val CHIP_ICON = 14.dp
private val CHIP_ICON_GAP = 4.dp
private val FILL_END = 4.dp
