package dev.nerzouille.koan.ui.settings

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.nerzouille.koan.ui.icons.KoanIcons
import dev.nerzouille.koan.ui.kit.CollapsingBar
import dev.nerzouille.koan.ui.kit.KoanDivider
import dev.nerzouille.koan.ui.kit.KoanHaptics
import dev.nerzouille.koan.ui.kit.KoanToggle
import dev.nerzouille.koan.ui.kit.RowTexts
import dev.nerzouille.koan.ui.kit.SELECTION_FADE_MS
import dev.nerzouille.koan.ui.kit.brandWash
import dev.nerzouille.koan.ui.kit.contentColumn
import dev.nerzouille.koan.ui.kit.rememberAnimationsOff
import dev.nerzouille.koan.ui.theme.KoanTheme
import dev.nerzouille.koan.ui.theme.KoanType
import dev.nerzouille.koan.ui.theme.SettingsTokens
import dev.nerzouille.koan.ui.topSafePadding
import kotlin.math.roundToInt

/*
 * Settings' building blocks (design 7n / 7o): rows straight on the base with hairlines, small
 * grey section titles, a segmented control, and the soft brand wash at the top of the screen.
 */

/** The soft pink → violet → blue glow behind the top of a settings page. */
fun Modifier.settingsWash(dark: Boolean): Modifier =
    brandWash(SettingsTokens.WashHeight, if (dark) SettingsTokens.WASH_ALPHA_DARK else SettingsTokens.WASH_ALPHA_LIGHT)

/**
 * One settings page (docs/UI_SPEC.md "Page header"): the page bar on top, a large [title] under it
 * that collapses into the bar as [content] scrolls (iOS style), then the content.
 * [interactive]: only the page on top takes taps.
 */
@Composable
fun SettingsPageFrame(
    title: String,
    interactive: Boolean,
    onBack: () -> Unit,
    /** Selection mode's header is up: the large title fades out under it. */
    titleHidden: Boolean = false,
    /** The brand wash behind the bar (off on password pages, koan-identity §1.3). */
    wash: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scroll = rememberScrollState()
    val hide by animateFloatAsState(if (titleHidden) 1f else 0f, tween(SELECTION_FADE_MS), label = "title")
    var largeTitle by remember { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                // A form's fields stay above the keyboard.
                .imePadding()
                .verticalScroll(scroll)
                .topSafePadding()
                .navigationBarsPadding()
                .contentColumn()
                .padding(horizontal = SettingsTokens.Padding),
        ) {
            Spacer(Modifier.height(SettingsTokens.TopBar))
            Text(
                title,
                color = KoanTheme.colors.TextPrimary,
                style = KoanType.largeTitle(SettingsTokens.TitleSize),
                maxLines = SettingsTokens.TITLE_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .onSizeChanged { largeTitle = it.height }
                    // Gone before the compact title appears: the two never show at once.
                    .graphicsLayer {
                        // Fully opaque through the first bit of scroll (a nudge doesn't grey it).
                        val h = largeTitle.coerceAtLeast(1)
                        val from = h * SettingsTokens.TITLE_FADE_FROM
                        val to = h * SettingsTokens.BAR_TITLE_FROM
                        alpha = (1f - ((scroll.value - from) / (to - from)).coerceIn(0f, 1f)) * (1f - hide)
                    }
                    .padding(bottom = SettingsTokens.TitleBottom),
            )
            content()
            Spacer(Modifier.height(SettingsTokens.SectionTop))
        }
        CollapsingBar(title, scroll, { largeTitle }, interactive, onBack, wash = wash)
    }
}

@Composable
fun SettingsSection(title: String) {
    Text(
        title,
        color = KoanTheme.colors.TextSecondary,
        fontSize = SettingsTokens.SectionTitleSize,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = SettingsTokens.SectionTop, bottom = SettingsTokens.Divider * 4),
    )
}

/** A quiet note under a section's rows: how the list works, what a choice means. */
@Composable
fun SettingsFootnote(text: String) {
    Text(
        text,
        color = KoanTheme.colors.TextSecondary,
        fontSize = SettingsTokens.RowSubtitleSize,
        modifier = Modifier.padding(top = SettingsTokens.FieldLabelGap),
    )
}

@Composable
fun SettingsDivider() = KoanDivider(thickness = SettingsTokens.Divider)

/**
 * Glyph, title (and [subtitle]), then a quiet [value] and a chevron when it opens something.
 */
@Composable
fun SettingsRow(
    icon: ImageVector?,
    title: String,
    interactive: Boolean,
    subtitle: String? = null,
    value: String? = null,
    chevron: Boolean = false,
    titleColor: Color = Color.Unspecified,
    onClick: (() -> Unit)? = null,
    /** In place of [icon]: any glyph-sized content (a site's favicon). */
    leading: (@Composable () -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val palette = KoanTheme.colors
    Row(
        Modifier
            .rowArea(if (interactive) onClick else null)
            .heightIn(min = if (subtitle != null) SettingsTokens.RowTallHeight else SettingsTokens.RowHeight)
            .padding(vertical = SettingsTokens.TextRoom),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(SettingsTokens.RowGlyphGap))
        } else if (icon != null) {
            Icon(icon, null, tint = palette.TextPrimary, modifier = Modifier.size(SettingsTokens.RowGlyph))
            Spacer(Modifier.width(SettingsTokens.RowGlyphGap))
        }
        RowTexts(title, subtitle, enabled = true, titleColor, SettingsTokens.RowTitleSize, SettingsTokens.RowSubtitleSize)
        if (value != null) {
            Text(value, color = palette.TextSecondary, fontSize = SettingsTokens.RowValueSize, maxLines = 1)
        }
        trailing()
        if (chevron) {
            Spacer(Modifier.width(SettingsTokens.Divider * 6))
            Icon(KoanIcons.ChevronRight, null, tint = palette.TextSecondary, modifier = Modifier.size(SettingsTokens.RowGlyph))
        }
    }
}

/**
 * Every settings row's touch area: the full width of the row plus [SettingsTokens.RowInset] on
 * each side, rounded, so the pressed highlight always covers the whole row the same way. The
 * content stays aligned with the page's text and dividers.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
/** [wash]: a background colour read in draw only (the selection wash), or none. */
internal fun Modifier.rowArea(onClick: (() -> Unit)?, onLongClick: (() -> Unit)? = null, wash: (() -> Color)? = null): Modifier =
    layout { measurable, constraints ->
        val inset = SettingsTokens.RowInset.roundToPx()
        val width = constraints.maxWidth + 2 * inset
        val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
        layout(constraints.maxWidth, placeable.height) { placeable.place(-inset, 0) }
    }
        .clip(RoundedCornerShape(SettingsTokens.RowRadius))
        .then(if (wash != null) Modifier.drawBehind { drawRect(wash()) } else Modifier)
        .then(
            when {
                // The caller's long press sends KoanHaptics.hold: no second, built-in haptic.
                onClick != null && onLongClick != null ->
                    Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick, hapticFeedbackEnabled = false)
                onClick != null -> Modifier.clickable(onClick = onClick)
                else -> Modifier
            },
        )
        .padding(horizontal = SettingsTokens.RowInset)

/**
 * A few mutually exclusive options side by side; the chosen one sits on a lighter pill, in bold.
 * The pill slides to a new choice on a damping-1 spring (no overshoot) and ticks once for every
 * option it passes (koan-identity §1.5, §1.6). It moves in its layer only: no relayout per frame.
 */
@Composable
fun <T> Segmented(options: List<Pair<T, String>>, selected: T, interactive: Boolean, onSelect: (T) -> Unit) {
    val palette = KoanTheme.colors
    val view = LocalView.current
    val index = options.indexOfFirst { it.first == selected }.coerceAtLeast(0)
    val noMotion = rememberAnimationsOff()
    val slot = remember { Animatable(index.toFloat()) }
    LaunchedEffect(index) {
        if (noMotion) slot.snapTo(index.toFloat()) else slot.animateTo(index.toFloat(), SettingsTokens.SegmentSlide)
    }
    // One tick per option the pill passes, never on the first composition.
    LaunchedEffect(Unit) {
        var last = slot.value.roundToInt()
        snapshotFlow { slot.value.roundToInt() }.collect { now ->
            if (now != last) KoanHaptics.tick(view)
            last = now
        }
    }
    val pill = RoundedCornerShape(SettingsTokens.SegmentRadius - SettingsTokens.SegmentInset)
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .heightIn(min = SettingsTokens.SegmentHeight)
            .clip(RoundedCornerShape(SettingsTokens.SegmentRadius))
            .background(palette.Glass)
            .padding(SettingsTokens.SegmentInset),
    ) {
        val gap = SettingsTokens.SegmentInset
        val width = (maxWidth - gap * (options.size - 1)) / options.size
        val step = with(LocalDensity.current) { (width + gap).toPx() }
        // As tall as the tallest label (large text), the pill too.
        val least = SettingsTokens.SegmentHeight - SettingsTokens.SegmentInset * 2
        Box(Modifier.fillMaxWidth().heightIn(min = least).height(IntrinsicSize.Min)) {
            Box(
                Modifier
                    .width(width)
                    .fillMaxHeight()
                    .graphicsLayer { translationX = slot.value * step }
                    .shadow(SettingsTokens.SegmentShadow, pill)
                    .background(palette.SegmentPill, pill),
            )
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                options.forEach { (value, label) ->
                    val on = value == selected
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(pill)
                            .then(if (interactive) Modifier.clickable { onSelect(value) } else Modifier),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label,
                            color = if (on) palette.TextPrimary else palette.TextSecondary,
                            fontSize = SettingsTokens.SegmentTextSize,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                        )
                    }
                }
            }
        }
    }
}

/** A settings row with a switch: the whole row toggles; greyed and inert when not [on]. */
@Composable
fun SettingsToggleRow(
    icon: ImageVector?,
    title: String,
    on: Boolean,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    subtitle: String? = null,
) {
    SettingsRow(icon, title, on, subtitle = subtitle, onClick = { onChange(!checked) }) {
        KoanToggle(checked = checked, onCheckedChange = if (on) onChange else null)
    }
}
