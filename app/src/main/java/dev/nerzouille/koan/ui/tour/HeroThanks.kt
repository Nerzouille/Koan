package dev.nerzouille.koan.ui.tour

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import dev.nerzouille.koan.R
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.TourTokens

// ---- Thanks: the contributor's picture in a soft grey ring, a shine crossing it now and then ----

@Composable
internal fun ThanksHero() {
    val clock = heroClock(4_200f, 0f)
    val dark = KoanTheme.colors.isDark
    val ring = if (dark) listOf(Color(0xFF5A5A60), Color(0xFF2E2E33)) else listOf(Color(0xFFE2E2E7), Color(0xFFB9B9C0))
    Box(
        Modifier
            .size(TourTokens.HeroAvatar + TourTokens.HeroRing * 2)
            .clip(CircleShape)
            .background(Brush.linearGradient(ring)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painterResource(R.drawable.whatsnew_zy6p),
            contentDescription = "zy6p's picture",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(TourTokens.HeroAvatar)
                .clip(CircleShape)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    val t = clock()
                    shine(((t - 600f) / 1_200f).coerceIn(0f, 1f), 0.55f)
                },
        )
    }
}
