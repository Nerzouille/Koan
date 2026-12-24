package dev.nerzouille.koan.ui.overview

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.kit.rememberPresence
import dev.nerzouille.koan.ui.kit.swipeDownToDismiss
import dev.nerzouille.koan.ui.privacy.PrivateTitle
import dev.nerzouille.koan.ui.privacy.PrivateToggle
import dev.nerzouille.koan.ui.theme.KoanPrivateTheme
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.Motion
import dev.nerzouille.koan.ui.theme.OverviewTokens
import kotlin.math.abs

/**
 * The overview's header: back, the space's icon and name, Private's toggle. It stays where it is
 * while the pages turn under it; only the [titles] roll, up to the next one, with the swipe.
 * Swipe down on it = back to the current tab.
 */
@Composable
internal fun OverviewHeader(
    titles: List<HeaderTitle>,
    badge: SyncBadge,
    onBack: () -> Unit,
    onBadge: () -> Unit,
    private: PrivateOverview?,
    /** Long press on the space's title (null: none, Private's). */
    onEdit: (() -> Unit)?,
    modifier: Modifier = Modifier,
    /** Tap on it: the row of [spaces] opens in its place (null: none). */
    picker: HeaderSpaces? = null,
    spaces: List<SpaceModel> = emptyList(),
    /** Landscape: its two ends follow the sidebar. */
    beside: OverviewPlace? = null,
) {
    // Page ↔ overview: slides in from above and fades in with the cards (CardHero). Gone a third of
    // the way out, before it reaches the status bar.
    val hero = LocalCardHero.current
    Row(
        modifier
            .graphicsLayer {
                val e = hero.entrance()
                alpha = (1.5f * e - 0.5f).coerceIn(0f, 1f)
                translationY = -(1f - e) * size.height
            }
            .fillMaxWidth()
            .height(OverviewTokens.HeaderHeight)
            .swipeDownToDismiss(OverviewTokens.SwipeDownToDismiss, onBack)
            .padding(start = OverviewTokens.HeaderPadding, end = OverviewTokens.HeaderPaddingEnd),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val start = Modifier.slideWithStart(beside)
        KoanIconButton(
            KoanIcons.Back, onBack, OverviewTokens.HeaderIcon, OverviewTokens.HeaderGlyph,
            KoanTheme.colors.TextPrimary, start, contentDescription = "Back",
        )
        val row = rememberPresence(picker?.open == true, Motion.Overview)
        val unfold = remember(row) { { row.progress } }
        val openRow: (() -> Unit)? = picker?.let { { it.open = true } }
        Box(Modifier.weight(1f).clearOfEnd(beside).then(start).fillMaxHeight().clipToBounds().titleTaps(openRow, onEdit)) {
            Box(Modifier.graphicsLayer { alpha = 1f - unfold() }) {
                for (title in titles) key(title.key) { RollingTitle(title, badge, onBadge) }
            }
            if (picker != null && row.composed) HeaderSpaceRow(picker, spaces, unfold)
        }
        if (private != null) Box(Modifier.slideWithEnd(beside)) { PrivateToggle(private.flip, private.onToggle) }
    }
}

@Composable
private fun RollingTitle(title: HeaderTitle, badge: SyncBadge, onBadge: () -> Unit) {
    val offset by rememberUpdatedState(title.offset)
    Row(
        Modifier.fillMaxSize().graphicsLayer {
            val f = offset()
            translationY = f * size.height
            alpha = 1f - abs(f).coerceAtMost(1f)
        },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Each title in its own mode's palette.
        KoanPrivateTheme(title.space == null) {
            if (title.space == null) {
                PrivateTitle()
            } else {
                SpaceTitle(title.space.icon, title.space.name, Modifier.weight(1f, fill = false))
                SyncBadgeView(badge, onBadge)
            }
        }
    }
}

@Composable
private fun Modifier.titleTaps(onTap: (() -> Unit)?, onHold: (() -> Unit)?): Modifier {
    val view = LocalView.current
    // Read at the tap: the gesture never restarts when the overview recomposes (a new lambda each time).
    val tap by rememberUpdatedState(onTap)
    val hold by rememberUpdatedState(onHold)
    val taps = pointerInput(onHold != null) {
        if (hold == null) return@pointerInput
        detectTapGestures(
            onTap = { tap?.invoke() },
            onLongPress = {
                KoanHaptics.hold(view)
                hold?.invoke()
            },
        )
    }
    if (onTap == null) return taps
    return taps.semantics { onClick("Spaces") { onTap(); true } }
}
