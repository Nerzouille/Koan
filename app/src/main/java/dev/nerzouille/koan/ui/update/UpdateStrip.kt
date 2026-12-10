package dev.nerzouille.koan.ui.update

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import dev.nerzouille.koan.R
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.UpdateStripTokens
import dev.nerzouille.koan.update.UpdateStatus

/**
 * The update reminder on the dock: one line above the search field, on the dock's own surface
 * (KoanBar's strip): the app mark, "Koan <version> is available", Update (opens the release page)
 * and ✕. A swipe down sends it away too. Every way out dismisses this version's strip
 * ([onDismiss]); Settings keeps its row until Koan is updated.
 */
@Composable
fun UpdateStrip(update: UpdateStatus.Available, onUpdate: (String) -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val palette = KoanTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .pointerInput(update.version) {
                // A swipe down, past a third of the strip's height: away, like a toast.
                var dragged = 0f
                detectVerticalDragGestures(
                    onDragStart = { dragged = 0f },
                    onDragEnd = { if (dragged > size.height / 3f) onDismiss() },
                ) { change, delta ->
                    change.consume()
                    dragged += delta
                }
            }
            .padding(start = UpdateStripTokens.PaddingStart),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painterResource(R.drawable.koan_icon),
            null,
            Modifier.size(UpdateStripTokens.Mark).clip(RoundedCornerShape(UpdateStripTokens.MarkRadius)),
        )
        Spacer(Modifier.width(UpdateStripTokens.MarkGap))
        Text(
            "Koan ${update.version} is available",
            color = palette.TextPrimary,
            fontSize = UpdateStripTokens.TextSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        // A text button, not a pill: the strip stays quiet.
        Box(
            Modifier
                .fillMaxHeight()
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onUpdate(update.url) }
                .padding(horizontal = UpdateStripTokens.ButtonPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text("Update", color = palette.TextPrimary, fontSize = UpdateStripTokens.TextSize, fontWeight = FontWeight.SemiBold)
        }
        Box(
            Modifier
                .size(UpdateStripTokens.CloseTouch)
                .clip(CircleShape)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Icon(KoanIcons.Close, "Dismiss", Modifier.size(UpdateStripTokens.Close), tint = palette.TextSecondary)
        }
        Spacer(Modifier.width(UpdateStripTokens.PaddingEnd))
    }
}
