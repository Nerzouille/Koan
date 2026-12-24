package dev.nerzouille.koan.ui.scan

import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.sideSafe
import dev.nerzouille.koan.ui.topSafePadding

/**
 * The QR scanner's look, shared by the widget's scan and the sign-in from a computer: the camera
 * edge to edge ([preview], behind the system bars), the aim brackets centred over it, [hint] under
 * them, the ✕ top-left. A soft dark gradient only at the top and the bottom keeps the white text
 * legible on any image; the status bar icons are light while it shows. [top]: under the ✕ (a
 * notice), [bottom]: at the bottom, over the lower gradient.
 */
@Composable
fun ScanLook(
    preview: @Composable (Modifier) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    closeEnabled: Boolean = true,
    top: @Composable ColumnScope.() -> Unit = {},
    hint: @Composable ColumnScope.() -> Unit = {},
    bottom: @Composable ColumnScope.() -> Unit = {},
) {
    LightStatusIcons()
    BoxWithConstraints(modifier.fillMaxSize().background(Color.Black).clipToBounds()) {
        preview(Modifier.fillMaxSize())
        val statusTop = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(statusTop + ScanTokens.TopFade)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = ScanTokens.FADE_ALPHA), Color.Transparent))),
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(ScanTokens.BottomFade)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = ScanTokens.FADE_ALPHA)))),
        )
        val frame = maxWidth * ScanTokens.FRAME_WIDTH
        Box(Modifier.align(Alignment.Center).size(frame).aimBrackets(Color.White))
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = (maxHeight + frame) / 2 + ScanTokens.HintGap)
                .width(frame),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = hint,
        )
        Column(Modifier.fillMaxWidth().topSafePadding().windowInsetsPadding(WindowInsets.sideSafe)) {
            Box(
                Modifier.fillMaxWidth().height(ScanTokens.TopBar).padding(horizontal = ScanTokens.BarPadding),
                contentAlignment = Alignment.CenterStart,
            ) {
                KoanIconButton(
                    KoanIcons.Close, { if (closeEnabled) onClose() }, touch = ScanTokens.CloseTouch, glyph = ScanTokens.CloseGlyph,
                    tint = Color.White, contentDescription = "Close",
                )
            }
            top()
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = bottom,
        )
    }
}

/** White text over the camera, with a soft shadow so it reads on a bright image too. */
@Composable
fun ScanText(text: String, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.TextUnit = ScanTokens.Text, alpha: Float = 1f) {
    Text(
        text,
        modifier = modifier,
        textAlign = TextAlign.Center,
        style = TextStyle(
            color = Color.White.copy(alpha = alpha),
            fontSize = size,
            shadow = Shadow(Color.Black.copy(alpha = ScanTokens.SHADOW_ALPHA), Offset(0f, 1f), ScanTokens.SHADOW_BLUR),
        ),
    )
}

/** Light status and navigation bar icons while the scanner shows; the theme's again after. */
@Composable
private fun LightStatusIcons() {
    val view = LocalView.current
    DisposableEffect(view) {
        var ctx = view.context
        while (ctx is ContextWrapper && ctx !is Activity) ctx = ctx.baseContext
        val window = (ctx as? Activity)?.window
        val bars = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val status = bars?.isAppearanceLightStatusBars
        val nav = bars?.isAppearanceLightNavigationBars
        bars?.isAppearanceLightStatusBars = false
        bars?.isAppearanceLightNavigationBars = false
        onDispose {
            status?.let { bars.isAppearanceLightStatusBars = it }
            nav?.let { bars.isAppearanceLightNavigationBars = it }
        }
    }
}

object ScanTokens {
    const val FRAME_WIDTH = 0.72f
    val TopBar = 56.dp
    val BarPadding = 4.dp
    val CloseTouch = 48.dp
    val CloseGlyph = 24.dp
    val TopFade = 120.dp
    val BottomFade = 260.dp
    const val FADE_ALPHA = 0.55f
    val HintGap = 24.dp
    val Text = 15.sp
    const val SHADOW_ALPHA = 0.45f
    const val SHADOW_BLUR = 8f
}
