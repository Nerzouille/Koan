package dev.nerzouille.koan.ui.search

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap

/** What [SearchBackdrop] blurs: the page ([grab]; [toTop]: it runs under the status bar), or the start page's own content ([shot]). */
class BehindSearch(
    val grab: (suspend () -> Bitmap?)?,
    val toTop: Boolean,
    val shot: (suspend (shrink: Int) -> ImageBitmap?)?,
)
