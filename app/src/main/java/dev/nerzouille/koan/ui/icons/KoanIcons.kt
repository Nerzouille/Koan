package dev.nerzouille.koan.ui.icons

import dev.nerzouille.koan.ui.theme.IconTokens
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.path

/** Small stroked icon set (24dp grid) so we don't need material-icons-extended. */
object KoanIcons {
    val Back: ImageVector by lazy { stroked("back") { moveTo(15f, 5f); lineTo(8f, 12f); lineTo(15f, 19f) } }
    val Forward: ImageVector by lazy { stroked("forward") { moveTo(9f, 5f); lineTo(16f, 12f); lineTo(9f, 19f) } }
    val Close: ImageVector by lazy {
        stroked("close") { moveTo(6f, 6f); lineTo(18f, 18f); moveTo(18f, 6f); lineTo(6f, 18f) }
    }
    val Reload: ImageVector by lazy {
        stroked("reload") {
            // 300° arc + arrow head
            moveTo(19f, 12f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 16.5f, y1 = 6.6f)
            moveTo(19f, 4.5f); lineTo(19f, 9f); lineTo(14.5f, 9f)
        }
    }
    val History: ImageVector by lazy {
        stroked("history") {
            moveTo(20f, 12f)
            arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 4f, y1 = 12f)
            arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 20f, y1 = 12f)
            moveTo(12f, 7.5f); lineTo(12f, 12f); lineTo(15f, 14f)
        }
    }
    val Plus: ImageVector by lazy {
        stroked("plus") { moveTo(12f, 5f); lineTo(12f, 19f); moveTo(5f, 12f); lineTo(19f, 12f) }
    }
    val Search: ImageVector by lazy {
        stroked("search") {
            moveTo(17.5f, 10.5f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 3.5f, y1 = 10.5f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 17.5f, y1 = 10.5f)
            moveTo(15.5f, 15.5f); lineTo(20.5f, 20.5f)
        }
    }
    val Pin: ImageVector by lazy {
        stroked("pin") {
            moveTo(9f, 4f); lineTo(15f, 4f); moveTo(10f, 4f); lineTo(10f, 10f); lineTo(7f, 14f); lineTo(17f, 14f)
            lineTo(14f, 10f); lineTo(14f, 4f); moveTo(12f, 14f); lineTo(12f, 20f)
        }
    }
    val Folder: ImageVector by lazy {
        stroked("folder") {
            moveTo(4f, 7f); lineTo(4f, 18f); lineTo(20f, 18f); lineTo(20f, 9f); lineTo(12f, 9f)
            lineTo(10f, 6f); lineTo(4f, 6f); lineTo(4f, 7f)
        }
    }
    val ChevronDown: ImageVector by lazy { stroked("chevron-down") { moveTo(7f, 10f); lineTo(12f, 15f); lineTo(17f, 10f) } }
    val ChevronRight: ImageVector by lazy { stroked("chevron-right") { moveTo(10f, 7f); lineTo(15f, 12f); lineTo(10f, 17f) } }
    val Check: ImageVector by lazy { stroked("check") { moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 7f) } }
    val Link: ImageVector by lazy {
        stroked("link") {
            moveTo(10f, 14f); lineTo(14f, 10f)
            moveTo(11f, 7f); lineTo(13f, 5f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 19f, y1 = 11f)
            lineTo(17f, 13f)
            moveTo(13f, 17f); lineTo(11f, 19f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 5f, y1 = 13f)
            lineTo(7f, 11f)
        }
    }
    /** A search suggestion goes into the field: an arrow up and to the left. */
    val FillIn: ImageVector by lazy {
        stroked("fill-in") {
            moveTo(17f, 17f); lineTo(7f, 7f)
            moveTo(7f, 15f); lineTo(7f, 7f); lineTo(15f, 7f)
        }
    }
    val Star: ImageVector by lazy {
        stroked("star") {
            moveTo(12f, 4f); lineTo(14.4f, 9f); lineTo(19.8f, 9.6f); lineTo(15.8f, 13.3f); lineTo(16.9f, 18.7f)
            lineTo(12f, 16f); lineTo(7.1f, 18.7f); lineTo(8.2f, 13.3f); lineTo(4.2f, 9.6f); lineTo(9.6f, 9f); close()
        }
    }
    val StarFilled: ImageVector by lazy {
        ImageVector.Builder("star-filled", IconTokens.Size, IconTokens.Size, 24f, 24f).apply {
            path(
                fill = SolidColor(Color.White),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 4f); lineTo(14.4f, 9f); lineTo(19.8f, 9.6f); lineTo(15.8f, 13.3f); lineTo(16.9f, 18.7f)
                lineTo(12f, 16f); lineTo(7.1f, 18.7f); lineTo(8.2f, 13.3f); lineTo(4.2f, 9.6f); lineTo(9.6f, 9f); close()
            }
        }.build()
    }
    val ArrowUp: ImageVector by lazy { stroked("arrow-up") { moveTo(6f, 15f); lineTo(12f, 9f); lineTo(18f, 15f) } }
    val Share: ImageVector by lazy {
        stroked("share") {
            moveTo(12f, 4f); lineTo(12f, 15f); moveTo(8f, 8f); lineTo(12f, 4f); lineTo(16f, 8f)
            moveTo(8f, 11f); lineTo(6f, 11f); lineTo(6f, 20f); lineTo(18f, 20f); lineTo(18f, 11f); lineTo(16f, 11f)
        }
    }
    val Lock: ImageVector by lazy {
        stroked("lock") {
            moveTo(6f, 11f); lineTo(18f, 11f); lineTo(18f, 20f); lineTo(6f, 20f); close()
            moveTo(8.5f, 11f); lineTo(8.5f, 8f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 15.5f, y1 = 8f)
            lineTo(15.5f, 11f)
        }
    }
    val Desktop: ImageVector by lazy {
        stroked("desktop") {
            moveTo(4f, 5f); lineTo(20f, 5f); lineTo(20f, 16f); lineTo(4f, 16f); close()
            moveTo(9f, 20f); lineTo(15f, 20f); moveTo(12f, 16f); lineTo(12f, 20f)
        }
    }
    /** A phone on its side, the sidebar at its edge. */
    val Sidebar: ImageVector by lazy {
        stroked("sidebar") {
            moveTo(3f, 6f); lineTo(21f, 6f); lineTo(21f, 18f); lineTo(3f, 18f); close()
            moveTo(9f, 6f); lineTo(9f, 18f)
        }
    }

    val StatusBar: ImageVector by lazy {
        stroked("status_bar") {
            // A phone, its status bar row on top.
            moveTo(7f, 3f); lineTo(17f, 3f); lineTo(17f, 21f); lineTo(7f, 21f); close()
            moveTo(7f, 7f); lineTo(17f, 7f)
        }
    }
    /** Rename: a pencil. */
    val Edit: ImageVector by lazy {
        stroked("edit") {
            moveTo(4f, 20f); lineTo(8f, 19f); lineTo(19f, 8f); lineTo(16f, 5f); lineTo(5f, 16f); close()
            moveTo(14f, 7f); lineTo(17f, 10f)
        }
    }
    /** Translate page: a Latin "A" and strokes of another script. */
    val Translate: ImageVector by lazy {
        stroked("translate") {
            moveTo(3f, 20f); lineTo(7.5f, 8f); lineTo(12f, 20f)
            moveTo(4.8f, 16f); lineTo(10.2f, 16f)
            moveTo(13f, 5f); lineTo(21f, 5f); moveTo(17f, 3f); lineTo(17f, 5f)
            moveTo(19.5f, 5f); lineTo(14f, 12f); moveTo(15.5f, 8f); lineTo(21f, 12f)
        }
    }
    val Reader: ImageVector by lazy {
        stroked("reader") {
            moveTo(5f, 6f); lineTo(19f, 6f); moveTo(5f, 10f); lineTo(19f, 10f)
            moveTo(5f, 14f); lineTo(19f, 14f); moveTo(5f, 18f); lineTo(13f, 18f)
        }
    }
    val Essentials: ImageVector by lazy {
        stroked("essentials") {
            for ((x, y) in listOf(5f to 5f, 13f to 5f, 5f to 13f, 13f to 13f)) {
                moveTo(x, y); lineTo(x + 6f, y); lineTo(x + 6f, y + 6f); lineTo(x, y + 6f); close()
            }
        }
    }
    /** Spaces: a card in front of another, like the switcher's stack of spaces (Settings › Spaces). */
    val Spaces: ImageVector by lazy {
        stroked("spaces") {
            // Front card: 12×12, corners r2.
            moveTo(6f, 8f); lineTo(14f, 8f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 16f, y1 = 10f)
            lineTo(16f, 18f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 14f, y1 = 20f)
            lineTo(6f, 20f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 4f, y1 = 18f)
            lineTo(4f, 10f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 6f, y1 = 8f)
            close()
            // The card behind: only its top and right edges show.
            moveTo(8f, 8f); lineTo(8f, 6f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 10f, y1 = 4f)
            lineTo(18f, 4f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 20f, y1 = 6f)
            lineTo(20f, 14f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 18f, y1 = 16f)
            lineTo(16f, 16f)
        }
    }
    val Download: ImageVector by lazy {
        stroked("download") { moveTo(12f, 4f); lineTo(12f, 15f); moveTo(7f, 10f); lineTo(12f, 15f); lineTo(17f, 10f); moveTo(5f, 20f); lineTo(19f, 20f) }
    }
    val Settings: ImageVector by lazy {
        stroked("settings") {
            // A gear: eight teeth around a ring, and the hub.
            val teeth = 8
            val step = 2 * Math.PI / teeth
            fun at(r: Float, a: Double) = (12f + r * Math.cos(a).toFloat()) to (12f + r * Math.sin(a).toFloat())
            for (i in 0 until teeth) {
                val c = i * step
                val (x0, y0) = at(7.2f, c - step * 0.32)
                val (x1, y1) = at(9.6f, c - step * 0.18)
                val (x2, y2) = at(9.6f, c + step * 0.18)
                val (x3, y3) = at(7.2f, c + step * 0.32)
                val (x4, y4) = at(7.2f, c + step * 0.68)
                if (i == 0) moveTo(x0, y0)
                lineTo(x1, y1); lineTo(x2, y2); lineTo(x3, y3)
                arcTo(7.2f, 7.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = x4, y1 = y4)
            }
            close()
            circle(12f, 12f, 2.8f)
        }
    }
    val Location: ImageVector by lazy {
        stroked("location") {
            moveTo(12f, 21f)
            curveTo(8f, 16.5f, 5.5f, 13f, 5.5f, 9.5f)
            arcTo(6.5f, 6.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 18.5f, y1 = 9.5f)
            curveTo(18.5f, 13f, 16f, 16.5f, 12f, 21f)
            close()
            circle(12f, 9.5f, 2.3f)
        }
    }
    val Camera: ImageVector by lazy {
        stroked("camera") {
            moveTo(3.5f, 7.5f); lineTo(15.5f, 7.5f); lineTo(15.5f, 17f); lineTo(3.5f, 17f); close()
            moveTo(15.5f, 11f); lineTo(20.5f, 8f); lineTo(20.5f, 16.5f); lineTo(15.5f, 13.5f)
        }
    }
    val Mic: ImageVector by lazy {
        stroked("mic") {
            moveTo(9f, 6.5f)
            arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 15f, y1 = 6.5f)
            lineTo(15f, 11.5f)
            arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 9f, y1 = 11.5f)
            close()
            moveTo(6f, 11f); curveTo(6f, 18f, 18f, 18f, 18f, 11f); moveTo(12f, 16.5f); lineTo(12f, 20.5f)
        }
    }
    val Database: ImageVector by lazy {
        stroked("database") {
            moveTo(5f, 6f); curveTo(5f, 3.5f, 19f, 3.5f, 19f, 6f); curveTo(19f, 8.5f, 5f, 8.5f, 5f, 6f)
            lineTo(5f, 18f); curveTo(5f, 20.5f, 19f, 20.5f, 19f, 18f); lineTo(19f, 6f)
            moveTo(5f, 12f); curveTo(5f, 14.5f, 19f, 14.5f, 19f, 12f)
        }
    }
    val Pause: ImageVector by lazy { stroked("pause") { moveTo(9f, 6f); lineTo(9f, 18f); moveTo(15f, 6f); lineTo(15f, 18f) } }
    val Volume: ImageVector by lazy {
        stroked("volume") {
            moveTo(4f, 9.5f); lineTo(7.5f, 9.5f); lineTo(12f, 5.5f); lineTo(12f, 18.5f); lineTo(7.5f, 14.5f); lineTo(4f, 14.5f); close()
            moveTo(15.5f, 9f); arcTo(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 15.5f, y1 = 15f)
            moveTo(18f, 6.5f); arcTo(7.5f, 7.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 18f, y1 = 17.5f)
        }
    }
    val ExitFullscreen: ImageVector by lazy {
        stroked("exit-fullscreen") {
            moveTo(9f, 4f); lineTo(9f, 9f); lineTo(4f, 9f)
            moveTo(15f, 4f); lineTo(15f, 9f); lineTo(20f, 9f)
            moveTo(9f, 20f); lineTo(9f, 15f); lineTo(4f, 15f)
            moveTo(15f, 20f); lineTo(15f, 15f); lineTo(20f, 15f)
        }
    }
    /** "Use the site's own controls": a hand pointer. */
    val SiteControls: ImageVector by lazy {
        stroked("site-controls") {
            moveTo(9f, 11f); lineTo(9f, 5f); arcTo(1.5f, 1.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 12f, y1 = 5f); lineTo(12f, 10f)
            moveTo(12f, 9.5f); lineTo(15f, 10f); arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 17f, y1 = 12.5f); lineTo(17f, 16f)
            arcTo(5f, 5f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 12f, y1 = 21f); lineTo(11f, 21f)
            arcTo(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 7.5f, y1 = 18.5f); lineTo(5.5f, 14f)
            arcTo(1.4f, 1.4f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 8f, y1 = 12.8f); lineTo(9f, 14f)
        }
    }
    val Fullscreen: ImageVector by lazy {
        stroked("fullscreen") {
            moveTo(4f, 9f); lineTo(4f, 4f); lineTo(9f, 4f)
            moveTo(15f, 4f); lineTo(20f, 4f); lineTo(20f, 9f)
            moveTo(4f, 15f); lineTo(4f, 20f); lineTo(9f, 20f)
            moveTo(20f, 15f); lineTo(20f, 20f); lineTo(15f, 20f)
        }
    }
    val VolumeOff: ImageVector by lazy {
        stroked("volume-off") {
            moveTo(4f, 9.5f); lineTo(7.5f, 9.5f); lineTo(12f, 5.5f); lineTo(12f, 18.5f); lineTo(7.5f, 14.5f); lineTo(4f, 14.5f); close()
            moveTo(15.5f, 9.5f); lineTo(20.5f, 14.5f); moveTo(20.5f, 9.5f); lineTo(15.5f, 14.5f)
        }
    }
    /** Picture-in-picture: a screen with a small window in its corner. */
    val Pip: ImageVector by lazy {
        stroked("pip") {
            moveTo(20f, 11f); lineTo(20f, 6f); lineTo(4f, 6f); lineTo(4f, 18f); lineTo(10f, 18f)
            moveTo(13f, 14f); lineTo(20f, 14f); lineTo(20f, 19f); lineTo(13f, 19f); close()
        }
    }
    /** Captions and subtitles: a screen with two lines of text. */
    val Captions: ImageVector by lazy {
        stroked("captions") {
            moveTo(5f, 5f); lineTo(19f, 5f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 21f, y1 = 7f)
            lineTo(21f, 17f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 19f, y1 = 19f)
            lineTo(5f, 19f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 3f, y1 = 17f)
            lineTo(3f, 7f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 5f, y1 = 5f)
            close()
            moveTo(7f, 11f); lineTo(10f, 11f); moveTo(13f, 11f); lineTo(17f, 11f)
            moveTo(7f, 15f); lineTo(13f, 15f); moveTo(16f, 15f); lineTo(17f, 15f)
        }
    }
    /** Video quality: three sliders. */
    val Quality: ImageVector by lazy {
        stroked("quality") {
            moveTo(4f, 6f); lineTo(20f, 6f); moveTo(15f, 4f); lineTo(15f, 8f)
            moveTo(4f, 12f); lineTo(20f, 12f); moveTo(8f, 10f); lineTo(8f, 14f)
            moveTo(4f, 18f); lineTo(20f, 18f); moveTo(13f, 16f); lineTo(13f, 20f)
        }
    }
    /** Turn the screen: a phone between two arrows going round. */
    val Rotate: ImageVector by lazy {
        stroked("rotate") {
            moveTo(9f, 8f); lineTo(15f, 8f); lineTo(15f, 16f); lineTo(9f, 16f); close()
            moveTo(4f, 12f); arcTo(8f, 8f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 12f, y1 = 4f)
            moveTo(12f, 4f); lineTo(10f, 2f)
            moveTo(12f, 4f); lineTo(10f, 6f)
            moveTo(20f, 12f); arcTo(8f, 8f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 12f, y1 = 20f)
            moveTo(12f, 20f); lineTo(14f, 18f)
            moveTo(12f, 20f); lineTo(14f, 22f)
        }
    }
    /** [Pip] crossed out: picture-in-picture off. */
    val PipOff: ImageVector by lazy {
        stroked("pip_off") {
            moveTo(20f, 11f); lineTo(20f, 6f); lineTo(4f, 6f); lineTo(4f, 18f); lineTo(10f, 18f)
            moveTo(13f, 14f); lineTo(20f, 14f); lineTo(20f, 19f); lineTo(13f, 19f); close()
            moveTo(3f, 3f); lineTo(21f, 21f)
        }
    }
    val Unlock: ImageVector by lazy {
        stroked("unlock") {
            moveTo(6f, 11f); lineTo(18f, 11f); lineTo(18f, 20f); lineTo(6f, 20f); close()
            moveTo(9f, 11f); lineTo(9f, 7.5f)
            arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 14.8f, y1 = 6.4f)
        }
    }
    /** Speed: a double chevron (the 2× badge). */
    val Speed: ImageVector by lazy {
        stroked("speed") { moveTo(6f, 7f); lineTo(11f, 12f); lineTo(6f, 17f); moveTo(13f, 7f); lineTo(18f, 12f); lineTo(13f, 17f) }
    }
    // ---- the video player's primary controls: filled (docs/VIDEO_PLAYER.md feedback) ----
    /** Play, filled, with softly rounded corners; centred by its bounds (the player adds the optical shift). */
    val PlayFilled: ImageVector by lazy {
        solid("play-filled") { moveTo(6.75f, 5.5f); lineTo(17.25f, 12f); lineTo(6.75f, 18.5f); close() }
    }
    /** Pause, two filled bars. */
    val PauseFilled: ImageVector by lazy {
        solid("pause-filled") {
            moveTo(7f, 5.5f); lineTo(9.5f, 5.5f); lineTo(9.5f, 18.5f); lineTo(7f, 18.5f); close()
            moveTo(14.5f, 5.5f); lineTo(17f, 5.5f); lineTo(17f, 18.5f); lineTo(14.5f, 18.5f); close()
        }
    }
    /** The ring of replay-10 (the set's 2-unit stroke), with a solid arrow head (the "10" is drawn over it). */
    val SkipBackFilled: ImageVector by lazy {
        ring("replay-10-filled", start = 8.5f, positive = false) { moveTo(14.4f, 1.2f); lineTo(10.6f, 4f); lineTo(14.4f, 6.8f); close() }
    }
    val SkipAheadFilled: ImageVector by lazy {
        ring("forward-10-filled", start = 15.5f, positive = true) { moveTo(9.6f, 1.2f); lineTo(13.4f, 4f); lineTo(9.6f, 6.8f); close() }
    }
    /** Replay: the reload arc, bolder, with a solid arrow head. */
    val ReplayFilled: ImageVector by lazy {
        ImageVector.Builder("replay-filled", IconTokens.Size, IconTokens.Size, 24f, 24f).apply {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(19f, 12f)
                arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 16.2f, y1 = 6.4f)
            }
            path(fill = SolidColor(Color.White), stroke = SolidColor(Color.White), strokeLineWidth = 1.2f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19.6f, 3.6f); lineTo(19.6f, 9.4f); lineTo(13.8f, 9.4f); close()
            }
        }.build()
    }
    val Play: ImageVector by lazy { stroked("play") { moveTo(8f, 5f); lineTo(19f, 12f); lineTo(8f, 19f); close() } }
    val File: ImageVector by lazy {
        stroked("file") {
            moveTo(6f, 3f); lineTo(14f, 3f); lineTo(19f, 8f); lineTo(19f, 21f); lineTo(6f, 21f); close()
            moveTo(14f, 3f); lineTo(14f, 8f); lineTo(19f, 8f)
        }
    }
    val Trash: ImageVector by lazy {
        stroked("trash") {
            moveTo(4f, 7f); lineTo(20f, 7f); moveTo(9f, 7f); lineTo(9f, 4f); lineTo(15f, 4f); lineTo(15f, 7f)
            moveTo(6f, 7f); lineTo(7f, 20f); lineTo(17f, 20f); lineTo(18f, 7f)
        }
    }
    val Open: ImageVector by lazy {
        stroked("open") {
            moveTo(14f, 4f); lineTo(20f, 4f); lineTo(20f, 10f); moveTo(20f, 4f); lineTo(11f, 13f)
            moveTo(18f, 14f); lineTo(18f, 20f); lineTo(4f, 20f); lineTo(4f, 6f); lineTo(10f, 6f)
        }
    }
    val Retry: ImageVector get() = Reload
    /** A picture: a frame, a sun and a hill (Downloads › Open for an image). */
    val Image: ImageVector by lazy {
        stroked("image") {
            moveTo(4f, 5f); lineTo(20f, 5f); lineTo(20f, 19f); lineTo(4f, 19f); close()
            circle(9f, 10f, 1.5f)
            moveTo(4f, 17f); lineTo(10f, 12.5f); lineTo(14f, 15.5f); lineTo(16.5f, 13.5f); lineTo(20f, 16.5f)
        }
    }
    /** A phone with an arrow down into it (Downloads › Install for an APK). */
    val Install: ImageVector by lazy {
        stroked("install") {
            moveTo(9f, 3f); lineTo(7f, 3f); lineTo(7f, 21f); lineTo(17f, 21f); lineTo(17f, 3f); lineTo(15f, 3f)
            moveTo(12f, 3f); lineTo(12f, 13f); moveTo(9f, 10f); lineTo(12f, 13f); lineTo(15f, 10f)
            moveTo(11f, 18f); lineTo(13f, 18f)
        }
    }
    val Info: ImageVector by lazy {
        stroked("info") {
            circle(12f, 12f, 8.5f)
            moveTo(12f, 11f); lineTo(12f, 16f); moveTo(12f, 8f); lineTo(12f, 8.01f)
        }
    }
    val Key: ImageVector by lazy {
        stroked("key") {
            circle(8f, 15f, 3.5f)
            moveTo(10.5f, 12.5f); lineTo(19f, 4f); moveTo(16f, 7f); lineTo(18.5f, 9.5f); moveTo(14f, 9f); lineTo(16f, 11f)
        }
    }
    val Globe: ImageVector by lazy {
        stroked("globe") {
            circle(12f, 12f, 8.5f)
            moveTo(3.5f, 12f); lineTo(20.5f, 12f)
            moveTo(12f, 3.5f)
            curveTo(9.5f, 6f, 8.5f, 9f, 8.5f, 12f); curveTo(8.5f, 15f, 9.5f, 18f, 12f, 20.5f)
            moveTo(12f, 3.5f)
            curveTo(14.5f, 6f, 15.5f, 9f, 15.5f, 12f); curveTo(15.5f, 15f, 14.5f, 18f, 12f, 20.5f)
        }
    }
    val Contrast: ImageVector by lazy {
        ImageVector.Builder("contrast", IconTokens.Size, IconTokens.Size, 24f, 24f).apply {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f) { circle(12f, 12f, 8.5f) }
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 3.5f)
                arcTo(8.5f, 8.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 12f, y1 = 20.5f)
                close()
            }
        }.build()
    }
    /** Private mode (OVERVIEW_PRIVATE.md §7): a domino mask with two eye slits. */
    val Private: ImageVector by lazy {
        stroked("private") {
            moveTo(2.5f, 9.2f)
            curveTo(2.5f, 7.3f, 4.3f, 6f, 6.8f, 6f)
            curveTo(9f, 6f, 10.4f, 7.2f, 12f, 7.2f)
            curveTo(13.6f, 7.2f, 15f, 6f, 17.2f, 6f)
            curveTo(19.7f, 6f, 21.5f, 7.3f, 21.5f, 9.2f)
            curveTo(21.5f, 13.4f, 19.4f, 17f, 16.4f, 17f)
            curveTo(14.4f, 17f, 13.4f, 14.6f, 12f, 14.6f)
            curveTo(10.6f, 14.6f, 9.6f, 17f, 7.6f, 17f)
            curveTo(4.6f, 17f, 2.5f, 13.4f, 2.5f, 9.2f)
            close()
            moveTo(6.2f, 11f)
            curveTo(6.9f, 10f, 8.5f, 10f, 9.3f, 11f)
            curveTo(8.5f, 11.9f, 6.9f, 11.9f, 6.2f, 11f)
            close()
            moveTo(14.7f, 11f)
            curveTo(15.5f, 10f, 17.1f, 10f, 17.8f, 11f)
            curveTo(17.1f, 11.9f, 15.5f, 11.9f, 14.7f, 11f)
            close()
        }
    }
    val Shield: ImageVector by lazy {
        stroked("shield") {
            moveTo(12f, 3.5f); lineTo(19f, 6f); lineTo(19f, 11f)
            curveTo(19f, 15.5f, 16f, 18.8f, 12f, 20.5f)
            curveTo(8f, 18.8f, 5f, 15.5f, 5f, 11f)
            lineTo(5f, 6f); close()
        }
    }
    val More: ImageVector by lazy {
        ImageVector.Builder("more", IconTokens.Size, IconTokens.Size, 24f, 24f).apply {
            for (x in listOf(5f, 12f, 19f)) {
                path(fill = SolidColor(Color.White)) {
                    moveTo(x - 1.6f, 12f)
                    arcTo(1.6f, 1.6f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = x + 1.6f, y1 = 12f)
                    arcTo(1.6f, 1.6f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = x - 1.6f, y1 = 12f)
                    close()
                }
            }
        }.build()
    }

    /** GitHub's mark (Octicons `mark-github-16`, MIT, see THIRD_PARTY_NOTICES.md), filled. */
    val GitHub: ImageVector by lazy {
        ImageVector.Builder("github", IconTokens.Size, IconTokens.Size, 16f, 16f).addPath(
            addPathNodes(
                "M8 0c4.42 0 8 3.58 8 8a8.013 8.013 0 0 1-5.45 7.59c-.4.08-.55-.17-.55-.38 0-.27.01-1.13.01-2.2 " +
                    "0-.75-.25-1.23-.54-1.48 1.78-.2 3.65-.88 3.65-3.95 0-.88-.31-1.59-.82-2.15.08-.2.36-1.02-.08-2.12 " +
                    "0 0-.67-.22-2.2.82-.64-.18-1.32-.27-2-.27-.68 0-1.36.09-2 .27-1.53-1.03-2.2-.82-2.2-.82-.44 1.1-.16 " +
                    "1.92-.08 2.12-.51.56-.82 1.28-.82 2.15 0 3.06 1.86 3.75 3.64 3.95-.23.2-.44.55-.51 1.07-.46.21-1.61" +
                    ".55-2.33-.66-.15-.24-.6-.83-1.23-.82-.67.01-.27.38.01.53.34.19.73.9.82 1.13.16.45.68 1.31 2.69.94 " +
                    "0 .67.01 1.3.01 1.49 0 .21-.15.45-.55.38A7.995 7.995 0 0 1 0 8c0-4.42 3.58-8 8-8Z",
            ),
            fill = SolidColor(Color.White),
        ).build()
    }

    /** An icon of the set, on its 24 grid. */
    private fun icon(name: String, draw: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(name, IconTokens.Size, IconTokens.Size, 24f, 24f).apply(draw).build()

    /** A filled shape, its outline stroked round too so its corners are soft. */
    private fun solid(name: String, block: PathBuilder.() -> Unit): ImageVector =
        icon(name) {
            path(
                fill = SolidColor(Color.White),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.5f,
                strokeLineJoin = StrokeJoin.Round,
                pathBuilder = block,
            )
        }

    /** A ±10 ring (r 8 around the centre) from [start] to the top, and its solid [head]. */
    private fun ring(name: String, start: Float, positive: Boolean, head: PathBuilder.() -> Unit): ImageVector =
        icon(name) {
            path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(start, 4.9f)
                arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = positive, x1 = 12f, y1 = 4f)
            }
            path(fill = SolidColor(Color.White), stroke = SolidColor(Color.White), strokeLineWidth = 1.2f, strokeLineJoin = StrokeJoin.Round, pathBuilder = head)
        }

    private fun stroked(name: String, block: PathBuilder.() -> Unit): ImageVector =
        icon(name) {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathBuilder = block,
            )
        }
}

/** A full circle as two arcs (path builders have no circle). */
private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
    moveTo(cx - r, cy)
    arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = cx + r, y1 = cy)
    arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = cx - r, y1 = cy)
    close()
}
