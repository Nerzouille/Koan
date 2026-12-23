package dev.nerzouille.koan.ui.landscape

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.rememberPresence
import dev.nerzouille.koan.ui.overview.CardModel
import dev.nerzouille.koan.ui.overview.TabCard
import dev.nerzouille.koan.ui.sheet.SheetTile
import dev.nerzouille.koan.ui.theme.CardTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.Motion
import dev.nerzouille.koan.ui.theme.SheetTokens
import dev.nerzouille.koan.ui.theme.StackTokens

/** Where the held tab's card starts: 70dp above its row, kept 20dp inside the screen (clear of the gesture bar). */
internal fun heldTop(rowTop: Float, cardHeight: Float, screenHeight: Float, above: Float, margin: Float): Float =
    (rowTop - above).coerceIn(margin, (screenHeight - cardHeight - margin).coerceAtLeast(margin))

/**
 * A tab held and let go ([SidebarState.held]): one card on the page side with its page (screenshot or
 * placeholder, as in the overview) and what can be done with it. It grows from the sidebar's edge;
 * the page dims, the sidebar doesn't. A tap anywhere beside it, the sidebar included, or Back closes it
 * and does nothing else.
 */
@Composable
fun HeldTabCard(state: SidebarState, tabActions: SidebarTabActions) {
    val open = state.held != null
    var last by remember { mutableStateOf<CardModel?>(null) }
    state.held?.let { last = it }
    val shown = rememberPresence(open, Motion.Overview)
    BackHandler(enabled = open) { state.held = null }
    val card = last?.takeIf { shown.composed } ?: return
    val actions = remember(card) { tabActions.of(card) }
    val palette = KoanTheme.colors
    val right = state.onRight
    Box(Modifier.fillMaxSize(), contentAlignment = if (right) AbsoluteAlignment.TopRight else AbsoluteAlignment.TopLeft) {
        Box(
            Modifier
                .fillMaxSize()
                .absolutePadding(left = if (right) 0.dp else state.pageInset, right = if (right) state.pageInset else 0.dp)
                .graphicsLayer { alpha = shown.progress }
                .background(palette.DrawerScrim),
        )
        if (open) Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { state.held = null } })
        val tiles = SheetTokens.TileHeight + LandscapeTokens.HeldPadding * 2
        val height = if (actions.isEmpty()) LandscapeTokens.HeldPage else LandscapeTokens.HeldPage + tiles
        val top = rememberHeldTop(state, height)
        val shape = RoundedCornerShape(LandscapeTokens.HeldRadius)
        Column(
            Modifier
                .absoluteOffset { IntOffset((state.width() + LandscapeTokens.HeldGap).roundToPx() * if (right) -1 else 1, top) }
                .width(LandscapeTokens.HeldWidth)
                .graphicsLayer {
                    alpha = shown.progress
                    val s = LandscapeTokens.HELD_FROM + (1f - LandscapeTokens.HELD_FROM) * shown.progress
                    scaleX = s
                    scaleY = s
                    transformOrigin = TransformOrigin(if (right) 1f else 0f, HALF)
                }
                .shadow(StackTokens.LiftShadow, shape, ambientColor = palette.CardShadowColor, spotColor = palette.CardShadowColor)
                .clip(shape)
                .background(palette.Card)
                .border(CardTokens.Hairline, palette.CardHairline, shape)
                // Between its tiles the card is itself, not the page beside it.
                .pointerInput(Unit) { detectTapGestures { } },
        ) {
            TabCard(
                card.copy(active = false), depth = { 0f }, blurFor = { null }, dimColor = palette.Base,
                modifier = Modifier.fillMaxWidth().height(LandscapeTokens.HeldPage), framed = false,
            )
            if (actions.isNotEmpty()) {
                Row(Modifier.padding(LandscapeTokens.HeldPadding), horizontalArrangement = Arrangement.spacedBy(SheetTokens.TileGap)) {
                    actions.forEach { action ->
                        SheetTile(action.icon, action.label, interactive = open) {
                            state.held = null
                            tabActions.run(card, action)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberHeldTop(state: SidebarState, height: Dp): Int {
    val screen = LocalWindowInfo.current.containerSize.height.toFloat()
    val row = state.heldRowTop
    return with(LocalDensity.current) {
        heldTop(row, height.toPx(), screen, LandscapeTokens.HeldAbove.toPx(), LandscapeTokens.HeldMargin.toPx()).toInt()
    }
}

private val TabAction.icon: ImageVector
    get() = when (this) {
        TabAction.Pin, TabAction.Unpin -> KoanIcons.Pin
        TabAction.AddEssential -> KoanIcons.Essentials
        TabAction.Close -> KoanIcons.Close
    }

private val TabAction.label: String
    get() = when (this) {
        TabAction.Pin -> "Pin"
        TabAction.Unpin -> "Unpin"
        TabAction.AddEssential -> "Add to Essentials"
        TabAction.Close -> "Close"
    }

private const val HALF = 0.5f
