package dev.nerzouille.koan.ui.update

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import dev.nerzouille.koan.R
import dev.nerzouille.koan.ui.kit.ButtonKind
import dev.nerzouille.koan.ui.kit.KoanButton
import dev.nerzouille.koan.ui.kit.rememberPresence
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.Motion
import dev.nerzouille.koan.ui.theme.ToastTokens
import dev.nerzouille.koan.ui.theme.UpdateCardTokens
import dev.nerzouille.koan.update.UpdateStatus
import kotlinx.coroutines.launch

/**
 * "Koan <version> is available": the update reminder's card (update/UpdateReminder.kt), just above
 * the dock where toasts show, rising in like them. Only while [allowed] (the start page or the
 * overview, never over a page, never in Private); it steps aside while something covers them and
 * comes back. Later, Download or a swipe down dismisses it for that version ([onDismiss]).
 */
@Composable
fun UpdateCardHost(
    update: UpdateStatus.Available?,
    current: String,
    allowed: Boolean,
    bottom: Dp,
    onDownload: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shown = remember { Animatable(0f) }
    val dragY = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    // The card keeps its text while it leaves, after [update] went null.
    var drawn by remember { mutableStateOf(update) }
    if (update != null) drawn = update
    val open = allowed && update != null
    val presence = rememberPresence(shown) { open }
    LaunchedEffect(open) {
        if (open) {
            dragY.snapTo(0f)
            shown.animateTo(1f, Motion.Toast)
        } else {
            shown.animateTo(0f, Motion.Toast)
        }
    }
    val card = drawn ?: return
    if (!presence.composed) return
    val palette = KoanTheme.colors
    val shape = RoundedCornerShape(ToastTokens.Radius)
    Box(
        modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .padding(start = ToastTokens.Margin, end = ToastTokens.Margin, bottom = bottom + ToastTokens.Gap),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            Modifier
                .graphicsLayer {
                    alpha = shown.value
                    translationY = (1f - shown.value) * ToastTokens.Rise.toPx() + dragY.value
                    shadowElevation = UpdateCardTokens.Elevation.toPx() * shown.value
                    this.shape = shape
                    clip = true
                    ambientShadowColor = palette.CardShadowColor
                    spotShadowColor = palette.CardShadowColor
                }
                .fillMaxWidth()
                .background(palette.Card, shape)
                .border(UpdateCardTokens.Hairline, palette.CardBorder, shape)
                .pointerInput(Unit) {
                    // A swipe down sends it away for good, like a toast's.
                    val tracker = VelocityTracker()
                    val fling = ToastTokens.SwipeFling.toPx()
                    detectVerticalDragGestures(
                        onDragStart = { tracker.resetTracking() },
                        onDragEnd = {
                            val v = tracker.calculateVelocity().y
                            scope.launch {
                                if (dragY.value > size.height * ToastTokens.SWIPE_FRACTION * 2 || v > fling) {
                                    onDismiss()
                                } else {
                                    dragY.animateTo(0f, Motion.Toast)
                                }
                            }
                        },
                        onDragCancel = { scope.launch { dragY.animateTo(0f, Motion.Toast) } },
                    ) { change, delta ->
                        change.consume()
                        tracker.addPosition(change.uptimeMillis, change.position)
                        scope.launch { dragY.snapTo((dragY.value + delta).coerceAtLeast(0f)) }
                    }
                }
                .padding(UpdateCardTokens.Padding),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painterResource(R.drawable.koan_icon),
                    null,
                    Modifier.size(UpdateCardTokens.Mark).clip(RoundedCornerShape(UpdateCardTokens.MarkRadius)),
                )
                Spacer(Modifier.width(UpdateCardTokens.MarkGap))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Koan ${card.version} is available",
                        color = palette.TextPrimary,
                        fontSize = ToastTokens.TextSize,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "You have $current.",
                        color = palette.TextSecondary,
                        fontSize = ToastTokens.DetailSize,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(UpdateCardTokens.ButtonsTop))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(UpdateCardTokens.ButtonGap)) {
                val none = UpdateCardTokens.NoPadding
                KoanButton("Later", onDismiss, Modifier.weight(1f), ButtonKind.Secondary, enabled = open, paddingH = none)
                KoanButton("Download", { onDownload(card.url) }, Modifier.weight(1f), enabled = open, paddingH = none)
            }
        }
    }
}
