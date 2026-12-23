package dev.nerzouille.koan.ui.kit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SearchTokens

/**
 * Koan's chip: a grey pill with an optional glyph (the search sheet's scopes, the space sheet's
 * icon and emoji categories). [selected]: the picker ring around it.
 */
@Composable
fun KoanChip(text: String, icon: ImageVector?, selected: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val palette = KoanTheme.colors
    Row(
        Modifier
            .height(SearchTokens.ChipHeight)
            .then(if (selected) Modifier.border(SearchTokens.ChipRing, palette.TextPrimary, CircleShape) else Modifier)
            .clip(CircleShape)
            .background(palette.GroupedRow)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = SearchTokens.RowPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = palette.TextSecondary, modifier = Modifier.size(SearchTokens.ChipIcon))
            Spacer(Modifier.width(SearchTokens.ChipGap / 2))
        }
        Text(text, color = palette.TextPrimary, fontSize = SearchTokens.ChipTextSize, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}
