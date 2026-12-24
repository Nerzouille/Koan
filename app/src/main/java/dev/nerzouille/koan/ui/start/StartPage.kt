package dev.nerzouille.koan.ui.start

import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import dev.nerzouille.koan.ui.bar.EssentialsGrid
import dev.nerzouille.koan.ui.kit.rememberPresence
import dev.nerzouille.koan.ui.kit.swipeDownToDismiss
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpaceTitle
import dev.nerzouille.koan.ui.sideBars
import dev.nerzouille.koan.ui.sideSafe
import dev.nerzouille.koan.ui.theme.DrawerTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.StartPageTokens

/**
 * Where Koan comes back after a while unused, or from the tab counter's New page: the current
 * space's name and essentials above the dock, whose search field is focused. While the keyboard
 * is up, the search results cover it, blurred: the essentials, Continue (the last tab) and the
 * link just copied are result cards there (SearchSheet). Not a tab: nothing exists until something
 * opens one. A tap beside the results puts the keyboard away ([onKeyboardAway]), and the start
 * page is usable; then a swipe down (or Back, or the field's ✕) goes back to the last tab.
 * It shows at once and fades out. Its content never goes under the status bar.
 * [bottom]: the dock's height; the keyboard and navigation bar are added in layout.
 */
@Composable
fun StartPage(
    open: Boolean,
    space: SpaceModel?,
    bottom: Dp,
    onOpenTab: (String) -> Unit,
    onDismiss: () -> Unit,
    keyboardAway: Boolean = true,
    onKeyboardAway: () -> Unit = {},
    /** Where it is drawn through, for the search backdrop to blur ([StartPageShot]). */
    shot: StartPageShot? = null,
    /**
     * Landscape: the screen edge it runs to, where the camera hole or the navigation bar can be. The
     * colour goes under it, the content doesn't.
     */
    pageEdge: WindowInsetsSides? = null,
) {
    val alpha = rememberPresence(open, enter = snap(), exit = tween(StartPageTokens.FADE_OUT_MS), snapIn = true)
    // The last space shown stays while it fades out.
    var shown by remember { mutableStateOf(space) }
    if (open && space != null) shown = space
    val away by rememberUpdatedState(onKeyboardAway)
    if (!alpha.composed) return
    val current = shown ?: return
    val dismiss by rememberUpdatedState(onDismiss)
    val palette = KoanTheme.colors
    if (shot != null) {
        val content = rememberGraphicsLayer()
        val small = rememberGraphicsLayer()
        val density = LocalDensity.current
        DisposableEffect(shot, content, small, density) {
            shot.content = content
            shot.small = small
            shot.recorded = 0
            shot.density = density
            onDispose {
                shot.content = null
                shot.small = null
            }
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .then(if (shot != null) Modifier.drawInto(shot) else Modifier)
            .graphicsLayer { this.alpha = alpha.progress }
            .background(palette.Base)
            // Taller than the room between the status bar and the keyboard: the top is cut there.
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(if (pageEdge != null) WindowInsets.sideSafe.only(pageEdge) else WindowInsets.sideBars)
            .clipToBounds()
            .then(
                when {
                    !open -> Modifier
                    // The first touch only puts the keyboard away; then a swipe down leaves.
                    !keyboardAway -> Modifier.pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false); away() } }
                    else -> Modifier.swipeDownToDismiss(StartPageTokens.SwipeDownToDismiss) { dismiss() }
                },
            ),
    ) {
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                // Anchored on the field: the essentials stay right above it.
                .wrapContentHeight(Alignment.Bottom, unbounded = true)
                .padding(horizontal = StartPageTokens.SidePadding)
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom))
                .padding(bottom = bottom + StartPageTokens.BottomGap),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SpaceTitle(current.icon, current.name)
            }
            Spacer(Modifier.height(StartPageTokens.TitleGap))
            if (current.essentials.isEmpty()) {
                Text(
                    "No essentials in ${current.name}",
                    color = palette.TextSecondary,
                    fontSize = DrawerTokens.PinnedTitleSize,
                )
            } else {
                EssentialsGrid(current.essentials, interactive = open, onOpenTab = onOpenTab)
            }
        }
    }
}
