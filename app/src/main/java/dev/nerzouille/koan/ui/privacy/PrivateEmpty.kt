package dev.nerzouille.koan.ui.privacy

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.PrimaryButton
import dev.nerzouille.koan.ui.theme.ButtonTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.OverviewTokens
import dev.nerzouille.koan.ui.theme.PrivateTokens

/** What the empty state says private mode does (§4.7, docs/FEATURES.md "Private browsing"). */
val PRIVATE_FACTS = listOf(
    "History, cookies and site data are deleted when you close the last private tab",
    "Private tabs stay open, but sites sign you out when Koan restarts",
    "Downloads and bookmarks you save are kept",
    "Sites, your network and your employer can still see what you visit",
)

/** No private tabs (§4.7): the mask, a title, what Private does and doesn't, and "New private tab". */
@Composable
fun PrivateEmptyState(onNewTab: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(horizontal = PrivateTokens.EmptySide), horizontalAlignment = Alignment.CenterHorizontally) {
        Title()
        Spacer(Modifier.height(PrivateTokens.EmptyFactsTop))
        Facts()
        Spacer(Modifier.height(PrivateTokens.EmptyButtonTop))
        NewPrivateTab(onNewTab)
    }
}

/** The same for a short, wide page (landscape): the facts beside the title and its button. */
@Composable
fun PrivateEmptyWide(onNewTab: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.widthIn(max = OverviewTokens.MaxWidth).padding(horizontal = PrivateTokens.WideEmptySide),
        horizontalArrangement = Arrangement.spacedBy(PrivateTokens.WideEmptyGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Title(TextAlign.Center)
            Spacer(Modifier.height(PrivateTokens.EmptyFactsTop))
            NewPrivateTab(onNewTab)
        }
        Facts(Modifier.weight(1f))
    }
}

@Composable
private fun Title(align: TextAlign? = null) {
    val palette = KoanTheme.colors
    val body = "Browse without leaving a trace on this phone."
    PrivateIconTile()
    Spacer(Modifier.height(PrivateTokens.EmptyIconGap))
    Text(
        "No private tabs", color = palette.TextPrimary, fontSize = PrivateTokens.EmptyTitle,
        lineHeight = PrivateTokens.EmptyTitleLine, fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(PrivateTokens.EmptyTitleGap))
    Text(
        body, color = palette.TextSecondary, fontSize = PrivateTokens.EmptyBody,
        lineHeight = PrivateTokens.EmptyBodyLine, textAlign = align,
    )
}

@Composable
private fun Facts(modifier: Modifier = Modifier) {
    val palette = KoanTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PrivateTokens.EmptyFactGap)) {
        for (fact in PRIVATE_FACTS) {
            Row {
                Box(
                    Modifier
                        .padding(top = PrivateTokens.EmptyFactDotTop)
                        .size(PrivateTokens.EmptyFactDot)
                        .clip(CircleShape)
                        .background(palette.PrivateAccent),
                )
                Spacer(Modifier.width(PrivateTokens.EmptyFactTextGap))
                Text(fact, color = palette.TextSecondary, fontSize = PrivateTokens.EmptyBody, lineHeight = PrivateTokens.EmptyFactLine)
            }
        }
    }
}

@Composable
private fun NewPrivateTab(onClick: () -> Unit) {
    val palette = KoanTheme.colors
    PrimaryButton("New private tab", onClick) {
        Icon(KoanIcons.Plus, null, tint = palette.OnPrimary, modifier = Modifier.size(PrivateTokens.EmptyButtonIcon))
    }
}
