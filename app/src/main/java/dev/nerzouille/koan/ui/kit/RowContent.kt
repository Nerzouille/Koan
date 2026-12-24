package dev.nerzouille.koan.ui.kit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SharedTokens

/**
 * A list row's text, taking the free width: its title (Medium; greyed when not [enabled],
 * else [titleColor] if set) over an optional [subtitle], one line each. Shared by sheet and settings rows.
 */
@Composable
fun RowScope.RowTexts(
    title: String,
    subtitle: String?,
    enabled: Boolean,
    titleColor: Color,
    titleSize: TextUnit,
    subtitleSize: TextUnit,
) {
    val palette = KoanTheme.colors
    // Large text goes on to more lines (the rows grow with it) where the usual size has one.
    val large = LocalDensity.current.fontScale > 1f
    val lines = if (large) LARGE_TEXT_LINES else 1
    Column(Modifier.weight(1f).padding(end = if (large) SharedTokens.TextRoom else 0.dp)) {
        Text(
            title,
            color = when {
                !enabled -> palette.TextDisabled
                titleColor != Color.Unspecified -> titleColor
                else -> palette.TextPrimary
            },
            fontSize = titleSize,
            fontWeight = FontWeight.Medium,
            maxLines = lines,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle != null) {
            Text(subtitle, color = palette.TextSecondary, fontSize = subtitleSize, maxLines = lines, overflow = TextOverflow.Ellipsis)
        }
    }
}

private const val LARGE_TEXT_LINES = 3
