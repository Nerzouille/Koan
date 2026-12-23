package dev.nerzouille.koan.ui.overview

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import dev.nerzouille.koan.ui.bar.WorkspaceSwitcher
import dev.nerzouille.koan.ui.theme.BarTokens
import kotlinx.coroutines.flow.drop

/** Landscape: the overview's title opens in place into the dock's space row. */
@Stable
internal class HeaderSpaces(val pager: SpacePager) {
    var open by mutableStateOf(false)
}

/** Null when there is nothing to choose ([on]). The overview closing, or the sidebar moving over it, closes the row. */
@Composable
internal fun rememberHeaderSpaces(pager: SpacePager, on: Boolean, overviewOpen: Boolean, beside: OverviewPlace?): HeaderSpaces? {
    val spaces = remember(pager, on) { HeaderSpaces(pager) }
    LaunchedEffect(spaces, overviewOpen) { if (!overviewOpen) spaces.open = false }
    LaunchedEffect(spaces, beside) {
        snapshotFlow { beside?.covered() }.drop(1).collect { spaces.open = false }
    }
    return spaces.takeIf { on }
}

/** Over the pages while the row is open: a tap there, or Back, closes it. A swipe still turns the page. */
@Composable
internal fun CloseHeaderSpaces(spaces: HeaderSpaces) {
    if (!spaces.open) return
    BackHandler { spaces.open = false }
    Box(Modifier.fillMaxSize().pointerInput(spaces) { detectTapGestures { spaces.open = false } })
}

/** The row itself, where the title is: the pills come out from under it as [unfold] goes 0 → 1. */
@Composable
internal fun HeaderSpaceRow(state: HeaderSpaces, spaces: List<SpaceModel>, unfold: () -> Float) {
    val close = { state.open = false }
    Box(
        Modifier.fillMaxSize().graphicsLayer { alpha = unfold() }.pointerInput(state) { detectTapGestures { close() } },
        contentAlignment = Alignment.CenterStart,
    ) {
        WorkspaceSwitcher(
            spaces, state.pager, enabled = state.open,
            modifier = Modifier.fillMaxWidth().height(BarTokens.SwitcherItem + BarTokens.SwitcherBottom * 2),
            unfold = unfold, onTap = close,
        )
    }
}
