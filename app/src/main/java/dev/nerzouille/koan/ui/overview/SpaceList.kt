package dev.nerzouille.koan.ui.overview

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.icons.ZenIcon
import dev.nerzouille.koan.ui.kit.rememberPresence
import dev.nerzouille.koan.ui.menu.DockPopupRow
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.OverviewTokens
import dev.nerzouille.koan.ui.theme.TabMenuTokens

/**
 * The list of spaces under the header's title, in landscape: the dock's popup (DockPopup), opening
 * down from the title instead. The current space has a check. A tap elsewhere or Back closes it.
 */
@Composable
internal fun SpaceList(
    open: Boolean,
    spaces: List<SpaceModel>,
    current: Int,
    onDismiss: () -> Unit,
    onPick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shown = rememberPresence(open, enter = tween(TabMenuTokens.IN_MS), exit = tween(TabMenuTokens.OUT_MS))
    if (!shown.composed) return
    if (open) BackHandler(onBack = onDismiss)
    val palette = KoanTheme.colors
    val shape = RoundedCornerShape(TabMenuTokens.Radius)
    Box(if (open) Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { onDismiss() } } else Modifier.fillMaxSize()) {
        Column(
            modifier
                .padding(start = OverviewTokens.HeaderPadding + OverviewTokens.HeaderIcon, top = OverviewTokens.HeaderHeight)
                .graphicsLayer {
                    alpha = shown.progress
                    val s = TabMenuTokens.SCALE_FROM + (1f - TabMenuTokens.SCALE_FROM) * shown.progress
                    scaleX = s
                    scaleY = s
                    transformOrigin = TransformOrigin(0f, 0f)
                }
                .shadow(TabMenuTokens.Shadow, shape)
                .clip(shape)
                .background(palette.Dock)
                .widthIn(max = TabMenuTokens.MaxWidth)
                .width(IntrinsicSize.Max)
                .heightIn(max = TabMenuTokens.RowHeight * TabMenuTokens.MAX_ROWS + TabMenuTokens.RowHeight / 2)
                .verticalScroll(rememberScrollState()),
        ) {
            spaces.forEachIndexed { i, space ->
                DockPopupRow(open, onClick = { onPick(i) }) {
                    ZenIcon(space.icon, TabMenuTokens.Icon, tint = palette.TextPrimary)
                    Spacer(Modifier.width(TabMenuTokens.IconGap))
                    Text(
                        space.name, Modifier.weight(1f), color = palette.TextPrimary, fontSize = TabMenuTokens.TextSize,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(TabMenuTokens.IconGap))
                    if (i == current) {
                        Icon(KoanIcons.Check, "Current space", tint = palette.TextPrimary, modifier = Modifier.size(TabMenuTokens.Icon))
                    } else {
                        Spacer(Modifier.size(TabMenuTokens.Icon))
                    }
                }
            }
        }
    }
}
