package dev.nerzouille.koan.ui.kit

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.theme.FileTileTokens
import dev.nerzouille.koan.ui.theme.KoanTheme

/**
 * A file at a glance (DESIGN_SYSTEM "File type tile"): a flat rounded tile in its type's colour
 * with the extension in bold, or [thumbnail] (an image or a video's frame) rounded the same way.
 * An unknown type stays neutral: the document glyph and its extension, as before.
 */
@Composable
fun FileTypeTile(
    fileName: String,
    contentType: String?,
    size: Dp,
    radius: Dp,
    thumbnail: ImageBitmap? = null,
    neutral: Color = KoanTheme.colors.GroupedRow,
) {
    val shape = RoundedCornerShape(radius)
    if (thumbnail != null) {
        Image(thumbnail, null, contentScale = ContentScale.Crop, modifier = Modifier.size(size).clip(shape).background(neutral))
        return
    }
    val kind = fileKind(fileName, contentType)
    val label = fileTileLabel(fileName, kind)
    val colors = FileTileTokens.colors(kind)
    if (colors == null) {
        Column(
            Modifier.size(size).clip(shape).background(neutral),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        ) { FileGlyph(fileName, size * FileTileTokens.GLYPH_FRACTION, labelSize(size, 4)) }
        return
    }
    Box(Modifier.size(size).clip(shape).background(colors.first), contentAlignment = Alignment.Center) {
        if (label.isEmpty()) {
            Icon(KoanIcons.File, null, tint = colors.second, modifier = Modifier.size(size * FileTileTokens.GLYPH_FRACTION))
        } else {
            Text(
                label,
                color = colors.second,
                fontSize = labelSize(size, label.length),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

/** The label's size: 0.28 × the tile for up to 3 letters, 0.23 × for 4 (40dp → 11sp / 9sp). */
private fun labelSize(size: Dp, letters: Int): TextUnit {
    val scale = if (letters < TILE_LABEL_MAX) FileTileTokens.LABEL_3 else FileTileTokens.LABEL_4
    return androidx.compose.ui.unit.TextUnit(size.value * scale, androidx.compose.ui.unit.TextUnitType.Sp)
}
