package dev.nerzouille.koan.ui.scan

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import dev.nerzouille.koan.ui.theme.SignInTokens

/** Corner brackets showing where to aim, inset in the viewfinder. */
fun Modifier.aimBrackets(color: Color): Modifier = drawWithContent {
    drawContent()
    val inset = SignInTokens.BracketInset.toPx()
    val len = SignInTokens.BracketLength.toPx()
    val radius = SignInTokens.BracketRadius.toPx()
    val stroke = Stroke(SignInTokens.BracketStroke.toPx(), cap = StrokeCap.Round)
    val l = inset
    val t = inset
    val r = size.width - inset
    val b = size.height - inset
    // Each corner: one leg, a quarter circle, the other leg.
    fun corner(x: Float, y: Float, dx: Float, dy: Float) {
        val path = Path().apply {
            moveTo(x, y + dy * len)
            lineTo(x, y + dy * radius)
            quadraticTo(x, y, x + dx * radius, y)
            lineTo(x + dx * len, y)
        }
        drawPath(path, color, style = stroke)
    }
    corner(l, t, 1f, 1f)
    corner(r, t, -1f, 1f)
    corner(l, b, 1f, -1f)
    corner(r, b, -1f, -1f)
}
