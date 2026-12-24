package dev.nerzouille.koan.ui.overview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.nerzouille.koan.ui.privacy.PrivateEmptyWide
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.OverviewTokens

/**
 * Where a space with no cards says so: the middle of the page. [beside] the landscape sidebar the
 * page is short: whatever doesn't fit (a large text size) scrolls, nothing is squashed.
 */
@Composable
internal fun BoxScope.EmptyPlace(beside: Boolean, content: @Composable () -> Unit) {
    if (!beside) {
        Box(Modifier.align(Alignment.Center)) { content() }
        return
    }
    Box(
        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.verticalScroll(rememberScrollState()).padding(vertical = LandscapeTokens.EmptyMargin)) { content() }
    }
}

/** No private tabs, beside the landscape sidebar. */
@Composable
internal fun BoxScope.PrivateEmptyBeside(onNewTab: () -> Unit) = EmptyPlace(beside = true) { PrivateEmptyWide(onNewTab) }

/** Signed out, no tab yet: the way to the sign-in. */
@Composable
internal fun BoxScope.ConnectPlace(beside: Boolean, onConnect: () -> Unit) = EmptyPlace(beside) {
    if (beside) ConnectCardWide(onConnect, Modifier.stackWidth()) else ConnectCard(onConnect)
}

/** The card stack's width at most ([OverviewTokens.MaxWidth]): what isn't a stack lines up with one. */
internal fun Modifier.stackWidth(): Modifier = widthIn(max = OverviewTokens.MaxWidth)
