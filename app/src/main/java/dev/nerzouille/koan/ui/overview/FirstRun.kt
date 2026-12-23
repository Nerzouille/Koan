package dev.nerzouille.koan.ui.overview

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import dev.nerzouille.koan.R
import dev.nerzouille.koan.ui.theme.CardTokens
import dev.nerzouille.koan.ui.theme.FirstRunTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.KoanType
import dev.nerzouille.koan.ui.theme.brandOutline
import dev.nerzouille.koan.ui.kit.PrimaryButton

/** Cards the stack shows while the very first sync runs, so the overview is never blank. */
val SkeletonCards: List<CardModel> = List(FirstRunTokens.SKELETON_CARDS) { i ->
    CardModel(id = "skeleton:$i", title = "", url = "", active = false, skeleton = true)
}

/** The phone-only space already has tabs: the way to the sign-in sits above them as a slim row. */
@Composable
fun ConnectRow(onConnect: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .padding(horizontal = FirstRunTokens.SideMargin)
            .fillMaxWidth()
            .clip(CircleShape)
            .background(KoanTheme.colors.Card)
            .brandOutline(CircleShape)
            .clickable(onClick = onConnect)
            .padding(vertical = FirstRunTokens.CompactPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(CONNECT_TITLE, color = KoanTheme.colors.TextPrimary, fontSize = FirstRunTokens.ButtonSize, fontWeight = FontWeight.Medium)
    }
}

/** First run: one calm card in the overview that leads to the Mozilla sign-in. */
@Composable
fun ConnectCard(onConnect: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.connectSurface(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(FirstRunTokens.Gap),
    ) {
        AppIcon()
        ConnectTitle(TextAlign.Center)
        ConnectText(TextAlign.Center)
        Spacer(Modifier.height(FirstRunTokens.Gap))
        PrimaryButton("Sign in", onClick = onConnect)
    }
}

/** [ConnectCard] on a short page (landscape): what it is on the left, what it does and the button on the right. */
@Composable
fun ConnectCardWide(onConnect: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.connectSurface(),
        horizontalArrangement = Arrangement.spacedBy(FirstRunTokens.Padding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(FirstRunTokens.WIDE_TITLE_SHARE), verticalArrangement = Arrangement.spacedBy(FirstRunTokens.Gap)) {
            AppIcon()
            ConnectTitle(TextAlign.Start)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(FirstRunTokens.Gap * 2)) {
            ConnectText(TextAlign.Start)
            PrimaryButton("Sign in", onClick = onConnect)
        }
    }
}

@Composable
private fun Modifier.connectSurface(): Modifier {
    val shape = RoundedCornerShape(CardTokens.Radius)
    return padding(horizontal = FirstRunTokens.SideMargin)
        .fillMaxWidth()
        .clip(shape)
        .background(KoanTheme.colors.Card)
        .brandOutline(shape)
        .padding(FirstRunTokens.Padding)
}

@Composable
private fun AppIcon() = Image(
    painterResource(R.drawable.koan_icon),
    null,
    Modifier.size(FirstRunTokens.AppIcon).clip(RoundedCornerShape(FirstRunTokens.AppIconRadius)),
)

@Composable
private fun ConnectTitle(align: TextAlign) =
    Text(CONNECT_TITLE, color = KoanTheme.colors.TextPrimary, style = KoanType.title(FirstRunTokens.TitleSize), textAlign = align)

@Composable
private fun ConnectText(align: TextAlign) = Text(
    "Sign in with the Mozilla account Zen syncs to. Your spaces, essentials, pinned and open tabs show up here, read-only.",
    color = KoanTheme.colors.TextSecondary,
    fontSize = FirstRunTokens.BodySize,
    textAlign = align,
)

private const val CONNECT_TITLE = "Connect your Zen Spaces"
