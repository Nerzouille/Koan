package dev.nerzouille.koan.screenshots

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.dropbox.differ.SimpleImageComparator
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import dev.nerzouille.koan.ui.theme.KoanPrivateTheme
import dev.nerzouille.koan.ui.theme.KoanTheme

/**
 * Golden images of [content], one per [looks], on the palette's base colour, [width] wide (a
 * phone's 411dp by default) and [height] tall (the content's own height by default; [PHONE_HEIGHT]
 * for parts placed against the screen, like sheets). The clock is Compose's test clock: each look
 * starts fresh and is captured [SETTLE_MS] later, once opening animations have landed, so a capture
 * never lands mid-animation. Images live in app/src/test/screenshots (fake data only).
 */
fun ComposeContentTestRule.golden(
    name: String,
    looks: List<Look>,
    width: Int = PHONE_WIDTH,
    height: Int? = null,
    content: @Composable () -> Unit,
) {
    var current by mutableStateOf(looks.first())
    mainClock.autoAdvance = false
    setContent {
        key(current) {
            KoanTheme(dark = current.dark) {
                KoanPrivateTheme(private = current.private) {
                    val size = Modifier.width(width.dp).then(if (height != null) Modifier.height(height.dp) else Modifier)
                    Box(size.background(KoanTheme.colors.Base)) { content() }
                }
            }
        }
    }
    looks.forEach { look ->
        current = look
        mainClock.advanceTimeBy(SETTLE_MS)
        onRoot().captureRoboImage("src/test/screenshots/$name-${look.name.lowercase()}.png", roborazziOptions = OPTIONS)
    }
}

const val PHONE_WIDTH = 411
const val PHONE_HEIGHT = 891

/** The screen every golden test runs on: a 411 × 891dp phone at 2× (smaller PNGs than the real 3×). */
const val GOLDEN_SCREEN = "w411dp-h891dp-xhdpi"

/** Long enough for every opening spring and fade; shorter than a toast's time on screen. */
private const val SETTLE_MS = 1_500L

/** Small rendering differences between machines (local Linux vs CI) are not a change. */
private val OPTIONS = RoborazziOptions(
    compareOptions = RoborazziOptions.CompareOptions(imageComparator = SimpleImageComparator(maxDistance = 0.007f)),
)
