package dev.nerzouille.koan.ui.overview

import androidx.compose.runtime.getValue
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.PrimaryButton
import dev.nerzouille.koan.ui.kit.rememberAnimationsOff
import dev.nerzouille.koan.ui.privacy.PrivateEmptyState
import dev.nerzouille.koan.ui.theme.FirstRunTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.KoanType
import dev.nerzouille.koan.ui.theme.OverviewTokens
import dev.nerzouille.koan.ui.theme.PagerTokens
import dev.nerzouille.koan.ui.theme.PrivateTokens
import dev.nerzouille.koan.ui.theme.SpaceColors
import dev.nerzouille.koan.ui.topSafe
import kotlin.math.abs

@Immutable
data class SpaceModel(
    val uuid: String,
    val name: String,
    val icon: String,
    val gradient: List<Color>,
    /** The space's accent, wash and loading-bar colours in the current theme. */
    val colors: SpaceColors,
    val essentials: List<CardModel>,
    /** The drawer's pinned list: tabs and folder headers, collapsed folders' tabs left out. */
    val pinned: List<DrawerRow>,
    val stack: List<CardModel>,
    /** Comes from Zen (false = the phone-only space used before sign-in). */
    val zen: Boolean = true,
)

/** One row of the drawer's pinned list. [depth] indents rows inside (nested) folders. */
@Immutable
sealed interface DrawerRow {
    val key: String

    data class Tab(val card: CardModel, val depth: Int, val folderId: String? = null) : DrawerRow {
        override val key get() = card.id
    }

    data class Folder(val id: String, val name: String, val icon: String?, val depth: Int, val collapsed: Boolean, val count: Int) : DrawerRow {
        override val key get() = "folder:$id"
    }
}

/**
 * One space in the overview: the depth stack, under the place of the header ([OverviewHeader]). Essentials and pinned tabs live
 * in the bar's drawer. [pageOffset] is this page's distance from the settled one while switching
 * spaces (-1..1).
 */
@Composable
fun SpacePage(
    space: SpaceModel,
    stack: StackState,
    active: Boolean,
    sync: SyncUi,
    pageOffset: () -> Float,
    onNewTab: () -> Unit,
    onOpenTab: (String) -> Unit,
    onCloseTab: (String, String?) -> Unit,
    onReorder: (List<String>) -> Unit,
    onConnect: () -> Unit,
    modifier: Modifier = Modifier,
    /** The overview's open motion has finished (see [DepthStack]'s `settled`). */
    settled: Boolean = true,
    /** This page is Private's (its empty state). */
    privatePage: Boolean = false,
    /** Landscape, beside the sidebar: a short page with no dock under it. */
    beside: Boolean = false,
) {
    Column(modifier.fillMaxSize()) {
        Spacer(Modifier.height(OverviewTokens.HeaderHeight))
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .growIn(pageOffset),
        ) {
            when {
                privatePage && space.stack.isEmpty() -> if (beside) PrivateEmptyBeside(onNewTab) else PrivateEmpty(onNewTab)
                space.stack.isEmpty() && sync.firstSync -> SkeletonStack()
                sync.connect && !space.zen && space.stack.isEmpty() -> ConnectPlace(beside, onConnect)
                space.stack.isEmpty() -> EmptyPlace(beside) {
                    EmptySpace(space, onNewTab, pinnedIn = if (beside) "sidebar" else "drawer below")
                }
                else -> DepthStack(
                    cards = space.stack,
                    state = stack,
                    enabled = active,
                    onOpen = onOpenTab,
                    onClose = onCloseTab,
                    onReorder = onReorder,
                    modifier = Modifier.fillMaxSize(),
                    onScreen = { abs(pageOffset()) < 1f },
                    pageFade = { 1f - abs(pageOffset()).coerceAtMost(1f) },
                    settled = settled,
                    sidesTurn = beside && !privatePage,
                )
            }
        }
    }
}

/** No private tabs: the empty state, its top 230dp from the screen's (§4.7), fading in once it shows. */
@Composable
private fun BoxScope.PrivateEmpty(onNewTab: () -> Unit) {
    val density = LocalDensity.current
    val top = with(density) { WindowInsets.topSafe.getTop(density).toDp() } + OverviewTokens.HeaderHeight
    val fade = remember { Animatable(0f) }
    LaunchedEffect(Unit) { fade.animateTo(1f, tween(PrivateTokens.EMPTY_FADE_MS)) }
    PrivateEmptyState(
        onNewTab,
        Modifier
            .align(Alignment.TopCenter)
            .padding(top = (PrivateTokens.EmptyTop - top).coerceAtLeast(0.dp))
            .graphicsLayer { alpha = fade.value },
    )
}

/** The incoming stack grows to full size as it comes in. */
internal fun Modifier.growIn(pageOffset: () -> Float): Modifier = graphicsLayer {
    val s = 1f - PagerTokens.INCOMING_SCALE * abs(pageOffset()).coerceAtMost(1f)
    scaleX = s
    scaleY = s
}

/**
 * A space with no cards: a calm line and one big button, so landing here by accident opens no
 * keyboard, but starting a tab is still one tap.
 */
@Composable
private fun EmptySpace(space: SpaceModel, onNewTab: () -> Unit, pinnedIn: String) {
    Column(Modifier.padding(horizontal = OverviewTokens.EmptyPadding), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            "No open tabs in ${space.name}",
            color = KoanTheme.colors.TextPrimary,
            style = KoanType.headline(OverviewTokens.EmptyTitleSize),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(OverviewTokens.EmptyGap))
        Text("Its pinned tabs are in the $pinnedIn.", color = KoanTheme.colors.TextSecondary, fontSize = OverviewTokens.EmptyBodySize)
        Spacer(Modifier.height(OverviewTokens.EmptyButtonGap))
        PrimaryButton("New tab", onClick = onNewTab) {
            Icon(KoanIcons.Plus, null, tint = KoanTheme.colors.OnPrimary, modifier = Modifier.size(OverviewTokens.NewTabGlyph))
        }
    }
}

/** Placeholder cards in the real stack geometry, breathing slowly while the first sync runs. */
@Composable
internal fun SkeletonStack(modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    val state = remember { StackState((SkeletonCards.size - 2).toFloat(), scope) }
    val breath = rememberInfiniteTransition(label = "skeleton")
    val breathing = breath.animateFloat(
        initialValue = 1f,
        targetValue = FirstRunTokens.SKELETON_ALPHA_MIN,
        animationSpec = infiniteRepeatable(tween(FirstRunTokens.SKELETON_BREATH_MS), RepeatMode.Reverse),
        label = "alpha",
    )
    // Remove animations: the skeleton holds still at full alpha instead of breathing.
    val noMotion = rememberAnimationsOff()
    val alpha = if (noMotion) remember { mutableFloatStateOf(1f) } else breathing
    DepthStack(
        cards = SkeletonCards,
        state = state,
        enabled = false,
        onOpen = {},
        onClose = { _, _ -> },
        onReorder = {},
        modifier = modifier.fillMaxSize().graphicsLayer { this.alpha = alpha.value },
    )
}

/**
 * Sync failed at a glance (OVERVIEW_PRIVATE.md §3.1): an amber dot 8dp after the space name when
 * the last sync failed or the account needs signing in again; nothing while syncing or synced.
 * Tap = retry (or sign in).
 */
@Composable
internal fun SyncBadgeView(badge: SyncBadge, onClick: () -> Unit) {
    if (badge != SyncBadge.Attention) return
    Spacer(Modifier.width(OverviewTokens.SyncDotGap - (FirstRunTokens.BadgeTouch - FirstRunTokens.BadgeDot) / 2))
    Box(
        Modifier
            .size(FirstRunTokens.BadgeTouch)
            .clip(CircleShape)
            .semantics { contentDescription = "Sync failed, retry"; role = Role.Button }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(FirstRunTokens.BadgeDot).clip(CircleShape).background(KoanTheme.colors.SyncDot))
    }
}
