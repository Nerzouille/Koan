package dev.nerzouille.koan.ui.signin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import dev.nerzouille.koan.sync.PairingFlow
import dev.nerzouille.koan.ui.kit.SecondaryButton
import dev.nerzouille.koan.ui.scan.QrScanner
import dev.nerzouille.koan.ui.scan.ScanLook
import dev.nerzouille.koan.ui.scan.ScanText
import dev.nerzouille.koan.ui.scan.ScanTokens
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.SignInTokens

/** The step number's dot over the camera: white, see-through. */
private const val STEP_DOT_ALPHA = 0.22f

/**
 * Sign-in from a computer with the camera on: the scanner full screen ([ScanLook]), the three steps
 * under the frame, "Paste the link instead" and the switch to email and password at the bottom.
 * [notices]: shown under the ✕.
 */
@Composable
internal fun ComputerScan(
    enabled: Boolean,
    notices: List<String>,
    onCode: (String) -> Unit,
    onCameraError: () -> Unit,
    onPaste: () -> Unit,
    onPassword: () -> Unit,
    onClose: () -> Unit,
) {
    ScanLook(
        preview = { fill ->
            QrScanner(
                accept = PairingFlow::isPairingLink,
                onCode = { if (enabled && PairingFlow.isPairingLink(it)) onCode(it) },
                onError = onCameraError,
                modifier = fill,
            )
        },
        onClose = onClose,
        closeEnabled = enabled,
        top = {
            for (notice in notices) {
                Text(
                    notice,
                    color = KoanTheme.colors.TextPrimary,
                    fontSize = SignInTokens.NoticeSize,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SignInTokens.NoticeMargin)
                        .clip(RoundedCornerShape(SignInTokens.NoticeRadius))
                        .background(KoanTheme.colors.Notice)
                        .padding(SignInTokens.NoticePadding),
                )
            }
        },
        hint = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(SignInTokens.StepGap)) {
                ScanStep(1, "In Zen, open Settings › Sync.")
                ScanStep(2, "Click \"Connect another device\".")
                ScanStep(3, "Scan the code.")
            }
        },
        bottom = {
            SecondaryButton(
                "Paste the link instead",
                onClick = { if (enabled) onPaste() },
                modifier = Modifier.padding(horizontal = SignInTokens.PagePadding).fillMaxWidth(),
                surface = KoanTheme.colors.Card,
            )
            Text(
                "Use email and password instead",
                style = TextStyle(
                    color = Color.White,
                    fontSize = SignInTokens.LinkSize,
                    fontWeight = FontWeight.Medium,
                    shadow = Shadow(Color.Black.copy(alpha = ScanTokens.SHADOW_ALPHA), Offset(0f, 1f), ScanTokens.SHADOW_BLUR),
                ),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(enabled = enabled, onClick = onPassword)
                    .padding(horizontal = SignInTokens.LinkPaddingH, vertical = SignInTokens.LinkPaddingV),
            )
            Spacer(Modifier.height(SignInTokens.LinkBottom))
        },
    )
}

/** A step over the camera: a white number in a translucent dot, white text with a soft shadow. */
@Composable
private fun ScanStep(number: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(SignInTokens.StepDot).clip(CircleShape).background(Color.White.copy(alpha = STEP_DOT_ALPHA)),
            contentAlignment = Alignment.Center,
        ) {
            Text("$number", color = Color.White, fontSize = SignInTokens.StepNumberSize, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.width(SignInTokens.StepTextGap))
        ScanText(text, size = SignInTokens.BodySize)
    }
}
