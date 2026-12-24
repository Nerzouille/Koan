package dev.nerzouille.koan.ui.player

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.nerzouille.koan.ui.theme.KoanPalette
import dev.nerzouille.koan.ui.theme.Motion

/** Koan's video player (docs/VIDEO_PLAYER.md): always dark, whatever Koan's theme. */
object PlayerTokens {
    /** The standalone player: "Koan can't play this video", and the delete card (title, line, two pills). */
    val FailedText = 15.sp
    val ConfirmWidth = 300.dp
    val ConfirmPadding = 20.dp
    val ConfirmGap = 8.dp
    val ConfirmTitle = 17.sp
    val ConfirmBody = 14.sp
    val ConfirmButtonsTop = 12.dp
    val ConfirmButton = 44.dp
    val ConfirmButtonText = 15.sp

    // Corner radii (half the height of their pill or disc).
    val PillRadius = 22.dp
    val ReplayRadius = 28.dp
    val BubbleRadius = 18.dp
    val BadgeRadius = 16.dp
    val ChipRadius = 16.dp
    val LevelRadius = 30.dp
    val SeekLabelRadius = 36.dp

    // §1 colour
    val Background = Color(0xFF000000)
    val PanelNoBlur = Color(0xE61C1C1E) // 90 %
    val PanelMenu = Color(0xF51C1C1E) // 96 %
    val Stroke = Color(0x14FFFFFF) // 8 %
    val Text = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xCCFFFFFF)
    val Track = Color(0x3DFFFFFF)
    val TrackBuffered = Color(0x66FFFFFF)
    val TrackPlayed = Color(0xFFFFFFFF)
    val Chip = Color(0x1AFFFFFF)
    val Destructive = Color(0xFFFF5A50)

    /** A quiet problem (a video that can't play): the app's dark Attention amber, never red. */
    val Attention = KoanPalette.Dark.Attention
    val ScrimTop = 120.dp
    val ScrimBottom = 200.dp
    const val SCRIM_TOP_ALPHA = 0.45f
    const val SCRIM_BOTTOM_ALPHA = 0.60f
    val MenuShadow = 24.dp

    // §2 layout
    /** Every pill's distance from the screen edges (owner's feedback: 20dp, the cutout only where it is). */
    val Inset = 20.dp
    /** Space kept beside a display cutout when a control has to move for it. */
    val CutoutGap = 8.dp
    val PillHeight = 44.dp
    val RoundPill = 44.dp
    val RoundGap = 8.dp
    val Glyph = 22.dp
    val TitleMaxLandscape = 0.45f
    val SideDisc = 56.dp
    val SideGlyph = 26.dp
    val PlayDisc = 72.dp
    val PlayGlyph = 32.dp
    /** The play triangle sits this far right of centre so it looks centred (its mass is on the left). */
    val PlayOptical = 1.75.dp
    val PlayOpticalSmall = 1.25.dp
    val CentreGapLandscape = 40.dp
    val CentreGapPortrait = 28.dp
    val ReplayHeight = 56.dp
    val BottomPillHeightLandscape = 56.dp
    val BottomPillHeightPortrait = 92.dp
    /** Where the bottom pill's last button (fullscreen) sits from the pill's end and bottom (its paddings). */
    val BottomPillInnerLandscape = 6.dp
    val BottomPillInnerPortrait = 12.dp
    val BottomPillInnerBottom = 6.dp
    val BottomPillRadius = 28.dp
    val TimeMinWidth = 36.dp
    val TrackThickness = 8.dp
    val TrackThicknessPressed = 12.dp
    val BubbleSize = DpSize(68.dp, 36.dp)
    val BubbleGap = 12.dp

    /** Captions: above the bottom edge when the controls are away, on a dark scrim. */
    val CaptionGap = 24.dp
    val CaptionScrim = Color(0xB3000000)
    val MenuWidth = 264.dp
    val MenuRadius = 18.dp
    val MenuRow = 44.dp
    val ChipHeight = 32.dp
    val SeekLabelHeight = 72.dp
    val SeekLabelText = 28.sp
    val BadgeHeight = 32.dp
    val LevelSize = DpSize(60.dp, 240.dp)
    val LevelTrack = DpSize(12.dp, 140.dp)
    val LevelEdgeLandscape = 32.dp
    val LevelEdgePortrait = 20.dp
    /** Inside the level pill: paddings, the number's line, the glyph, the gaps around the track. */
    val LevelPadTop = 16.dp
    val LevelPadBottom = 16.dp
    val LevelNumberLine = 20.dp
    val LevelGlyph = 26.dp
    val LevelInnerGap = 10.dp
    /** Space kept between the level indicator and the top / bottom pills. */
    val LevelGap = 12.dp
    /** A vertical move of this share of the screen height sweeps a level 0 → 100. */
    const val LEVEL_RANGE = 0.35f
    val LevelMin = 120.dp
    val Spinner = 32.dp
    val SpinnerStroke = 2.5.dp

    // §5 motion
    val ControlsIn: TweenSpec<Float> = tween(200, easing = CubicBezierEasing(0.2f, 0.8f, 0.3f, 1f))
    val ControlsOut: TweenSpec<Float> = tween(160, easing = FastOutLinearInEasing)

    /** The seek glow fading out after GLOW_HOLD_MS. */
    val GlowOut: TweenSpec<Float> = tween(400, easing = LinearOutSlowInEasing)
    val ControlsSpring: SpringSpec<Float> = Motion.Toast
    val MistBlurIn = 12.dp
    val MistBlurOut = 8.dp
    val MistShift = 8.dp
    const val AUTO_HIDE_MS = 3000L
    val PlayPop: SpringSpec<Float> = spring(dampingRatio = Motion.TOY_DAMPING, stiffness = 600f)
    val Press: SpringSpec<Float> = Motion.Press
    val SwipeBack: SpringSpec<Float> = Motion.Overview
    val OpenSpring: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 420f)
    val CloseSpring: SpringSpec<Float> = Motion.SheetPush
    val LevelScale: SpringSpec<Float> = Motion.Lift
    val LevelFill: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 900f)
    val GlyphTurn: SpringSpec<Float> = spring(dampingRatio = Motion.TOY_DAMPING, stiffness = 600f)
    val GlowPulse: SpringSpec<Float> = spring(dampingRatio = Motion.TOY_DAMPING, stiffness = 500f)

    /** The seek track thickening while scrubbed (a toy: Motion.TOY_DAMPING). */
    val TrackPress: SpringSpec<Dp> = spring(dampingRatio = Motion.TOY_DAMPING, stiffness = 600f)
    const val SPINNER_DELAY_MS = 400L
    const val SPINNER_TURN_MS = 900
    const val SEEK_THROTTLE_MS = 80L
    const val GLOW_HOLD_MS = 700L
    const val LEVEL_HOLD_MS = 600L
    const val UNLOCK_MS = 3000L

    // §4 gestures
    const val SIDE_ZONE = 0.35f
    const val TAP_PAIR_MS = 250L
    const val DOUBLE_TAP_WINDOW_MS = 700L
    const val LONG_PRESS_MS = 400L
    val SwipeSlop = 12.dp
    /** The least of a system gesture edge (top and bottom) the player's drags leave alone. */
    val EdgeBand = 32.dp

    /** A ⋯ menu row that can't be used (Download video on a protected or streamed video). */
    const val DISABLED_ALPHA = 0.5f

    /** Download video: how long the engine may take to start it before the player says it couldn't. */
    const val DOWNLOAD_START_MS = 8000L
    /** A notice in the player (a download started or failed): on screen this long. */
    const val NOTICE_MS = 3500L
    /** Auto-rotate off: Koan's rotate pill stays this long after the phone turns (like the system's). */
    const val ROTATE_OFFER_MS = 3000L
    /** A play / pause tap counts on its own intent this long, until the page has reported it. */
    const val PLAY_INTENT_MS = 1000L
    const val SWIPE_RATIO = 1.5f
    const val SWIPE_DOWN_SCALE_AT = 0.4f
    const val SWIPE_DOWN_COMMIT = 0.2f
    val FlingCommit = 800.dp // per second
    const val SKIP_S = 10.0

    val Speeds = listOf(0.5, 0.75, 1.0, 1.25, 1.5, 2.0)

    // ---- VideoPlayer.kt details (raw values moved here, 2026-12-19) ----

    // Title pill
    val TitlePadEnd = 16.dp
    val TitleStart = 16.dp
    val TitleStartAfterDisc = 2.dp
    val TitleEndGap = 8.dp
    val TitleMinWidth = 120.dp
    val TitleText = 15.sp
    val TitleLine = 18.sp
    val SubtitleText = 12.sp
    val SubtitleLine = 15.sp

    // "2×" badge while held
    val BadgeTop = 6.dp
    val BadgePadStart = 14.dp
    val BadgePadEnd = 12.dp
    val BadgeGap = 4.dp
    val BadgeText = 15.sp
    val BadgeGlyph = 18.dp

    // Speed, Unlock and Replay pills
    val SpeedPad = 14.dp
    val SpeedText = 14.sp
    val UnlockPadStart = 12.dp
    val UnlockPadEnd = 16.dp
    val UnlockGap = 8.dp
    val UnlockText = 15.sp
    val ReplayPadStart = 18.dp
    val ReplayPadEnd = 24.dp
    val ReplayGlyph = 24.dp
    val ReplayGap = 10.dp
    val ReplayText = 16.sp

    // Bottom pill: times and seek bar
    val TimeText = 14.sp
    val TimeTracking = 0.2.sp
    val TimeStart = 6.dp
    val ScrubTimeText = 15.sp
    val BarGapLandscape = 10.dp
    val BarTouchLandscape = 44.dp
    val BarTopPortrait = 14.dp
    val BarInsetPortrait = 6.dp
    val BarTouchPortrait = 24.dp
    val BarRowGap = 4.dp
    val PlayGlyphSmall = 24.dp
    val ReplayGlyphSmall = 22.dp

    // Seek label (double tap) and its halo
    val SeekPadStart = 20.dp
    val SeekPadEnd = 26.dp
    val SkipGlyph = 36.dp
    val SkipGap = 12.dp
    val HaloSpread = 20.dp
    val HaloBlur = 28.dp

    // Notice
    val NoticeRise = 12.dp
    val NoticeExtraWidth = 80.dp
    val NoticePadH = 18.dp
    val NoticePadV = 10.dp
    val NoticeText = 15.sp
    val NoticeSubText = 13.sp

    // Captions
    val CaptionText = 17.sp
    val CaptionMaxWidth = 640.dp
    val CaptionRadius = 6.dp
    val CaptionPadH = 10.dp
    val CaptionPadV = 4.dp

    // ---- PlayerParts.kt details (raw values moved here, 2026-12-19) ----

    /** The panels' and menu's hairline stroke and dividers. */
    val StrokeWidth = 1.dp

    // Menu rows
    val MenuPadV = 4.dp
    val MenuRowPad = 16.dp
    val MenuGlyph = 18.dp
    val MenuGap = 12.dp
    val MenuText = 15.sp
    val MenuSubText = 12.sp
    val MenuEndGap = 8.dp
    val MenuEndMax = 120.dp
    val MenuChevron = 16.dp

    // Speed chips in the menu
    val SpeedChipsPad = 12.dp
    val SpeedChipsBottom = 10.dp
    val SpeedChipsGap = 6.dp
    val SpeedChipText = 13.sp

    // Level (brightness / volume)
    val LevelTrackRadius = 6.dp
    val LevelNumberText = 16.sp
    val LevelNumberTextLine = 20.sp

    /** PlayerInsets.kt: a cutout this close to an edge counts as touching it. */
    val CutoutEdgeSlack = 1.dp
}
