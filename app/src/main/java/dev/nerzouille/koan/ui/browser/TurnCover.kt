package dev.nerzouille.koan.ui.browser

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import dev.nerzouille.koan.thumbs.ThumbnailStore
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.PageTokens
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

/**
 * The phone was turned: the engine shows the page at its old size, and grey beside it, until it has
 * laid it out again (up to half a second on a heavy page). Meanwhile the page's own background
 * covers it, from the very first frame; the new layout then fades in. [laidOutAt]: when the page
 * last said its height changed (uptime ms), [gecko]: whose next drawing then has it. [on] false (a fullscreen video): never.
 */
@Composable
internal fun TurnCover(gecko: GeckoView?, thumb: String?, on: Boolean, laidOutAt: () -> Long?) {
    val orientation = LocalConfiguration.current.orientation
    val first = remember { orientation }
    var turned by remember { mutableStateOf(false) }
    val alpha = remember(orientation) { Animatable(if (on && (turned || orientation != first)) 1f else 0f) }
    LaunchedEffect(orientation) {
        turned = turned || orientation != first
        if (alpha.value == 0f) return@LaunchedEffect
        val start = SystemClock.uptimeMillis()
        withTimeoutOrNull(PageTokens.TURN_COVER_MAX_MS) {
            while ((laidOutAt() ?: 0L) < start) delay(PageTokens.TURN_CHECK_MS)
            // Said before it is drawn.
            withTimeoutOrNull(PageTokens.TURN_DRAW_MAX_MS) { gecko?.session?.awaitDraw() }
            repeat(PageTokens.TURN_PAINT_FRAMES) { withFrameNanos { } }
        }
        alpha.animateTo(0f, tween(PageTokens.COVER_FADE_MS))
    }
    if (alpha.value == 0f) return
    val base = KoanTheme.colors.Base
    val shot = remember(orientation) { thumb?.let(ThumbnailStore::cached) }
    Canvas(Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha.value }) {
        drawRect(base)
        // One point of its screenshot, at the edge where pages have their margin, over the whole page.
        if (shot != null) {
            drawImage(
                shot, IntOffset(1, shot.height / 2), IntSize(1, 1), IntOffset.Zero,
                IntSize(size.width.toInt() + 1, size.height.toInt() + 1),
            )
        }
    }
}

/** Until the engine next puts new contents of the page on the screen. The callback is the main thread's to take back. */
private suspend fun GeckoSession.awaitDraw() {
    val drawn = CompletableDeferred<Unit>()
    val callback = Runnable { drawn.complete(Unit) }
    compositorController.addDrawCallback(callback)
    try {
        drawn.await()
    } finally {
        compositorController.removeDrawCallback(callback)
    }
}
