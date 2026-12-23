package dev.nerzouille.koan.screenshots

import kotlin.math.roundToInt
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.dropbox.differ.SimpleImageComparator
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import dev.nerzouille.koan.favicon.IconStore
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
    /** A tap or so before the capture, once in each look. */
    prepare: (() -> Unit)? = null,
    /** Extra images at these font scales (Light only, `-fs130` for 1.3): text that grows must still fit. */
    fontScales: List<Float> = emptyList(),
    content: @Composable () -> Unit,
) {
    var current by mutableStateOf(looks.first())
    var scale by mutableStateOf(1f)
    // The look the content was last composed in: each capture checks it is the one asked for.
    var composed: Look? = null
    mainClock.autoAdvance = false
    // No icon fetched from the network: whether a site's icon arrived before the capture made
    // images flaky (and tests reached real sites). Every page counts as private for IconStore, so
    // icons come only from the phone's cache, which tests don't have: letter tiles, always.
    IconStore.isPrivatePage = { true }
    setContent {
        key(current, scale) {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                KoanTheme(dark = current.dark) {
                    KoanPrivateTheme(private = current.private) {
                        val size = Modifier.width(width.dp).then(if (height != null) Modifier.height(height.dp) else Modifier)
                        val shown = current
                        SideEffect { composed = shown }
                        Box(size.background(KoanTheme.colors.Base)) { content() }
                    }
                }
            }
        }
    }
    looks.forEach { look ->
        // Applied and composed before the clock runs: a plain write waited for the next look's
        // write, so every Dark image came out light (until 2026-12-11).
        runOnIdle {
            current = look
            Snapshot.sendApplyNotifications()
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()
        mainClock.advanceTimeBy(SETTLE_MS)
        if (prepare != null) {
            prepare()
            runOnIdle { Snapshot.sendApplyNotifications() }
            mainClock.advanceTimeBy(SETTLE_MS)
        }
        check(composed == look) { "golden $name: asked for $look, the content was composed in $composed" }
        onRoot().captureRoboImage("src/test/screenshots/$name-${look.name.lowercase()}.png", roborazziOptions = OPTIONS)
    }
    fontScales.forEach { f ->
        runOnIdle {
            current = Look.Light
            scale = f
            Snapshot.sendApplyNotifications()
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()
        mainClock.advanceTimeBy(SETTLE_MS)
        onRoot().captureRoboImage("src/test/screenshots/$name-fs${(f * 100).roundToInt()}.png", roborazziOptions = OPTIONS)
    }
}

const val PHONE_WIDTH = 411
const val PHONE_HEIGHT = 891

/** The screen every golden test runs on: a 411 × 891dp phone at 2× (smaller PNGs than the real 3×). */
const val GOLDEN_SCREEN = "w411dp-h891dp-xhdpi"

/** Long enough for every opening spring and fade; shorter than a toast's time on screen. */
private const val SETTLE_MS = 1_500L

/** The font scales ten key screens are also drawn at (Light only). */
internal val FONT_SCALES = listOf(1.3f, 2f)

/** Small rendering differences between machines (local Linux vs CI) are not a change. */
private val OPTIONS = RoborazziOptions(
    compareOptions = RoborazziOptions.CompareOptions(imageComparator = SimpleImageComparator(maxDistance = 0.007f)),
)
