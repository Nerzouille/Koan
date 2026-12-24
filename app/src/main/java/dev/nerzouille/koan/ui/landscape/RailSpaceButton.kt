package dev.nerzouille.koan.ui.landscape

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import dev.nerzouille.koan.ui.icons.ZenIcon
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.TextScaleAtMost
import dev.nerzouille.koan.ui.kit.awaitSlop
import dev.nerzouille.koan.ui.kit.dragUntilUp
import dev.nerzouille.koan.ui.overview.SpaceModel
import dev.nerzouille.koan.ui.overview.SpacePager
import dev.nerzouille.koan.ui.theme.BarTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.LandscapeTokens
import dev.nerzouille.koan.ui.theme.PagerTokens
import kotlin.math.abs

/** The way the last swipe on the button went: the icons follow the finger along it. */
@Stable
private class SwipeAxis {
    var vertical by mutableStateOf(true)
}

/**
 * The rail's one bottom button: the current space's icon over its tab count. A tap opens the
 * overview ([onTabs]); a swipe along or across it turns to the next space, the icons under the finger.
 */
@Composable
internal fun RailSpaceButton(space: SpaceModel?, spaces: List<SpaceModel>, pager: SpacePager, onTabs: () -> Unit) {
    val ink = LocalSidebarInk.current
    val axis = remember { SwipeAxis() }
    val count = space?.stack?.size ?: 0
    val said = "${space?.name.orEmpty()}, $count ${if (count == 1) "tab" else "tabs"}"
    Box(Modifier.fillMaxWidth().height(LandscapeTokens.SpaceRowHeight), contentAlignment = Alignment.CenterStart) {
        Column(
            Modifier
                .size(LandscapeTokens.IconSlot, LandscapeTokens.RailButtonHeight)
                .clip(RoundedCornerShape(LandscapeTokens.RowRadius))
                .background(ink.field)
                .turnSpaces(pager, axis)
                .clickable(onClickLabel = "Show all tabs", onClick = onTabs)
                .semantics(mergeDescendants = true) {
                    contentDescription = said
                    customActions = listOf(1 to "Next space", -1 to "Previous space")
                        .filter { (by, _) -> pager.settled + by in spaces.indices }
                        .map { (by, label) -> CustomAccessibilityAction(label) { pager.animateTo(pager.settled + by); true } }
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(Modifier.size(BarTokens.SwitcherIcon), contentAlignment = Alignment.Center) {
                spaces.forEachIndexed { i, s -> TurningIcon(i, s, pager, axis) }
            }
            TextScaleAtMost(1f) {
                Text(
                    if (count > MOST) "∞" else "$count",
                    color = ink.glyph, fontSize = LandscapeTokens.RailCountSize, lineHeight = LandscapeTokens.RailCountLine,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun TurningIcon(i: Int, space: SpaceModel, pager: SpacePager, axis: SwipeAxis) {
    val layer = Modifier.graphicsLayer {
        val away = i - pager.pos
        alpha = (1f - abs(away)).coerceIn(0f, 1f)
        val by = away.coerceIn(-1f, 1f) * LandscapeTokens.RailButtonHeight.toPx()
        if (axis.vertical) translationY = by else translationX = by
    }
    if (space.icon.isNotBlank()) {
        ZenIcon(space.icon, BarTokens.SwitcherIcon, tint = KoanTheme.colors.TextPrimary, modifier = layer)
    } else {
        Text(
            space.name.take(1).uppercase(),
            color = KoanTheme.colors.TextPrimary, fontSize = BarTokens.SwitcherNameSize, fontWeight = FontWeight.SemiBold, modifier = layer,
        )
    }
}

/** Up or towards the left is the next space, one at a time, as the overview's pages. */
@Composable
private fun Modifier.turnSpaces(pager: SpacePager, axis: SwipeAxis): Modifier {
    val view = LocalView.current
    return pointerInput(pager) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val tracker = VelocityTracker()
            val start = awaitSlop(down.id, tracker) ?: return@awaitEachGesture
            start.change.consume()
            axis.vertical = !start.horizontal
            val scale = pager.pageWidthPx / LandscapeTokens.RailSwipe.toPx()
            pager.grab()
            var speed = 0f
            try {
                val v = dragUntilUp(down.id, tracker) { pager.dragBy((if (axis.vertical) it.y else it.x) * scale) }
                speed = (if (axis.vertical) v.y else v.x) * scale
            } finally {
                if (pager.release(speed, PagerTokens.FlingVelocity.toPx() * scale)) KoanHaptics.tick(view)
            }
        }
    }
}

private const val MOST = 99
