package dev.nerzouille.koan.ui.overview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.nerzouille.koan.ui.privacy.PrivateEmptyWide
import dev.nerzouille.koan.ui.theme.LandscapeTokens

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
    Box(Modifier.fillMaxSize().navigationBarsPadding(), contentAlignment = Alignment.Center) {
        Box(Modifier.verticalScroll(rememberScrollState()).padding(vertical = LandscapeTokens.EmptyMargin)) { content() }
    }
}

/** No private tabs, beside the landscape sidebar. */
@Composable
internal fun BoxScope.PrivateEmptyBeside(onNewTab: () -> Unit) = EmptyPlace(beside = true) { PrivateEmptyWide(onNewTab) }

/** The Connect card's width [beside] the sidebar: a card, not a banner across the page. */
internal fun Modifier.shortWidth(beside: Boolean): Modifier = if (beside) widthIn(max = LandscapeTokens.ConnectWidth) else this
