package dev.nerzouille.koan.widget

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.CardChoices
import dev.nerzouille.koan.ui.kit.KoanIconButton
import dev.nerzouille.koan.ui.kit.SecondaryButton
import dev.nerzouille.koan.ui.scan.QrScanner
import dev.nerzouille.koan.ui.scan.aimBrackets
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SignInTokens

/**
 * The widget's QR scanner: the camera full screen, any QR code. A web link leaves at once
 * ([onLink]); anything else is shown first with Copy / Open, never opened by itself.
 */
@Composable
internal fun WidgetScanScreen(onLink: (String) -> Unit, onOpen: (String) -> Unit, onCopy: (String) -> Unit, onClose: () -> Unit) {
    val camera = rememberCameraAccess()
    var found by rememberSaveable { mutableStateOf<String?>(null) }
    var noCamera by remember { mutableStateOf(false) }
    BackHandler { if (found != null) found = null else onClose() }
    val live = camera.granted && !noCamera
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = SignInTokens.PagePadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.fillMaxWidth().height(WidgetScanTokens.TopBar), contentAlignment = Alignment.CenterStart) {
                KoanIconButton(
                    KoanIcons.Close, onClose, touch = WidgetScanTokens.CloseTouch, glyph = WidgetScanTokens.CloseGlyph,
                    tint = Color.White, contentDescription = "Close",
                )
            }
            Spacer(Modifier.weight(1f))
            Viewfinder(live) {
                when {
                    noCamera -> Text("No camera available", color = KoanTheme.colors.TextSecondary, fontSize = WidgetScanTokens.Text)
                    !camera.granted -> SecondaryButton("Allow the camera", onClick = camera.ask, surface = KoanTheme.colors.Base)
                    found == null -> QrScanner(
                        accept = { it.isNotBlank() },
                        onCode = { code ->
                            when (val r = WidgetRoute.scanResult(code)) {
                                is WidgetRoute.Scan.OpenUrl -> onLink(r.url)
                                is WidgetRoute.Scan.Ask -> found = r.text
                            }
                        },
                        onError = { noCamera = true },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Spacer(Modifier.height(SignInTokens.StepsGap))
            Text(
                if (camera.granted) "Point the camera at a QR code" else "Koan needs the camera to scan a QR code",
                color = Color.White.copy(alpha = WidgetScanTokens.HINT_ALPHA),
                fontSize = WidgetScanTokens.Text,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.weight(1f))
        }
        found?.let { text -> FoundCard(text, onOpen = { onOpen(text) }, onCopy = { onCopy(text) }, Modifier.align(Alignment.BottomCenter)) }
    }
}

/** The square viewfinder with its aim brackets ([live]: the camera shows in it). */
@Composable
private fun Viewfinder(live: Boolean, content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth(SignInTokens.VIEWFINDER_WIDTH)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(SignInTokens.ScanRadius))
            .background(if (live) Color.Black else KoanTheme.colors.Card),
        contentAlignment = Alignment.Center,
    ) {
        content()
        Box(Modifier.fillMaxSize().aimBrackets(if (live) Color.White else KoanTheme.colors.TextSecondary))
    }
}

private class CameraAccess(val granted: Boolean, val ask: () -> Unit)

/**
 * The camera permission: asked once when the scanner opens; after a refusal, "Allow the camera"
 * asks again, or opens Koan's app settings once Android won't ask any more.
 */
@Composable
private fun rememberCameraAccess(): CameraAccess {
    val context = LocalContext.current
    fun granted() = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    var camera by remember { mutableStateOf(granted()) }
    var blocked by remember { mutableStateOf(false) }
    var asked by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        camera = ok
        if (!ok) blocked = (context as? Activity)?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) == false
    }
    LifecycleResumeEffect(Unit) {
        if (!camera && granted()) camera = true
        if (!camera && !asked) {
            asked = true
            launcher.launch(Manifest.permission.CAMERA)
        }
        onPauseOrDispose { }
    }
    return CameraAccess(camera) {
        if (!blocked) {
            launcher.launch(Manifest.permission.CAMERA)
        } else {
            val settings = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            runCatching { context.startActivity(settings) }
        }
    }
}

/** A code that isn't a web link: its text, then Copy / Open. */
@Composable
private fun FoundCard(text: String, onOpen: () -> Unit, onCopy: () -> Unit, modifier: Modifier) {
    val palette = KoanTheme.colors
    Column(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(WidgetScanTokens.CardMargin)
            .clip(RoundedCornerShape(WidgetScanTokens.CardRadius))
            .background(palette.Card)
            .padding(WidgetScanTokens.CardPadding),
        verticalArrangement = Arrangement.spacedBy(WidgetScanTokens.CardGap),
    ) {
        Text("This code isn't a web link", color = palette.TextPrimary, fontSize = WidgetScanTokens.Title)
        SelectionContainer {
            Text(
                text,
                color = palette.TextSecondary,
                fontSize = WidgetScanTokens.Text,
                modifier = Modifier.heightIn(max = WidgetScanTokens.TextMax).verticalScroll(rememberScrollState()),
            )
        }
        CardChoices(action = "Open", interactive = true, onAction = onOpen, onCancel = onCopy, cancel = "Copy")
    }
}

/** The widget's scan screen (the viewfinder itself uses SignInTokens, like the sign-in's). */
private object WidgetScanTokens {
    val TopBar = 56.dp
    val CloseTouch = 48.dp
    val CloseGlyph = 24.dp
    val Text = 15.sp
    val Title = 17.sp
    const val HINT_ALPHA = 0.8f
    val CardMargin = 12.dp
    val CardRadius = 28.dp
    val CardPadding = 20.dp
    val CardGap = 16.dp
    val TextMax = 160.dp
}
