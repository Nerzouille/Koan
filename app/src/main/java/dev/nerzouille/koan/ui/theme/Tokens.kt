package dev.nerzouille.koan.ui.theme

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * Every visual value of Koan in one place: colours, sizes, the depth-stack geometry, motion.
 * Tweak here, not in the screens. Colours come in one set per theme ([KoanPalette]).
 * Source: docs/UI_SPEC.md (v3 perspective stack).
 */

/**
 * One theme's colours (docs/UI_SPEC.md "Visual tokens"). Two instances, [Light] (design 7, fully
 * neutral) and [Dark]. Screens read the current one through `KoanTheme.colors`. The space's own
 * colour only marks tiny space indicators ([SpaceColors]); "Koan is working" uses [Brand].
 */
/**
 * The search sheet's cards (Claude Design "refined cards"): [card] surface with a 1 dp [edge], the
 * page behind blurred under [blurScrim] (Android 12+) or [flatScrim] alone, section [label]s, the
 * field's neutral [ring], the shadows of the card on the field ([topShadow]) and the others.
 */
@Immutable
class SearchCardColors(
    val card: Color,
    val edge: Color,
    val blurScrim: Color,
    val flatScrim: Color,
    val label: Color,
    val ring: Color,
    val topShadow: Color,
    val shadow: Color,
)

@Immutable
class KoanPalette(
    val isDark: Boolean,
    /** Page background behind everything, and what the stack fades to above the dock. */
    val Base: Color,
    /** Small surfaces on Base: the header's space icon box, essentials tiles, pinned list. */
    val Glass: Color,
    val TextPrimary: Color,
    val TextSecondary: Color,
    val TextDisabled: Color,
    /** Bar icons and the tab-count badge. */
    val Icon: Color,
    val Card: Color,
    val CardStrip: Color,
    /** 1dp outline all around a card. */
    val CardBorder: Color,
    val CloseButton: Color,
    val CloseIcon: Color,
    /** Fallback accent for spaces without a usable Zen colour. */
    val DefaultAccent: Color,
    /** Primary buttons: black in light, white in dark. */
    val Primary: Color,
    val OnPrimary: Color,
    /** Destructive actions: red text only, never a red fill (one exception: the delete swipe's background on every library page). ≥ 4.5:1 on every surface. */
    val Destructive: Color,
    /** Grouped rows on a sheet or a screen (menu, settings). */
    val GroupedRow: Color,
    /** Off state of a control (toggle track, unselected radio ring): ≥ 3:1 against every row surface. */
    val ToggleOff: Color,
    /** The address input's ring while typing (neutral; "@" turns it into the brand gradient). */
    val FocusRing: Color,
    /** The dock: the bottom bar's own surface (also the drawer sheet). */
    val Dock: Color,
    /** Soft shadow the dock casts upward over the content. */
    val DockShadow: Color,
    val DrawerHandle: Color,
    val BarField: Color,
    /** The chosen option's pill in a segmented selector (on a [Glass] track). */
    val SegmentPill: Color,
    val FieldHint: Color,
    val Skeleton: Color,
    /** Behind favicons too dark to read on dark surfaces; Unspecified = never needed. */
    val IconBacking: Color,
    val Notice: Color,
    /** Quiet sync notices and "not secure": amber, never red. ≥ 4.5:1 as text. */
    val Attention: Color,
    /** Over the overview while the drawer is open, at full open. */
    val DrawerScrim: Color,
    /** The same without blur behind the drawer (Android 11, DeviceProfile.liveBlur): stronger. */
    val DrawerScrimNoBlur: Color,
    /** Without blur, the drawer sheet also casts a taller shadow over the cards, at full open. */
    val DrawerShadowNoBlur: Color,
    /** Over the page while a sheet or a floating card is open (the menu, prompts). */
    val SheetScrim: Color,
    // Find in page, drawn by Gecko in the page (engine/GeckoPrefs), set per Koan's theme: every
    // page gets these whatever its own colour scheme, and Gecko never picks its own text colour.
    /** The current match and its text. */
    val FindCurrent: Color,
    val FindCurrentText: Color,
    /** Every other match and its text. */
    val FindMatch: Color,
    val FindMatchText: Color,
    // Depth stack: beta.1's dim on the cards; the shadows are Cast's (ui/overview/StackLab.kt).
    /** Multiplies StackTokens.Dim, capped at DimMax (light haze is stronger than a dim). */
    val DimGain: Float,
    val DimMax: Float,
    val CardElevation: Dp,
    val CardShadowColor: Color,
    /** 1dp line all around a stack card, drawn over its depth dim so back cards keep their edge. */
    val CardHairline: Color,
    /** Dark only: 1dp light line along a stack card's top edge, inside (separates dark header strips). */
    val CardRim: Color,
    /** The overview header's "sync failed" dot (OVERVIEW_PRIVATE.md §3.1). */
    val SyncDot: Color,
    /** What back cards fade towards (light: Base, a haze; dark: black, or Night's deep violet). */
    val DimColor: Color,
    /** Private mode's palettes (Dusk, Night) only: its accent, pill and ink (OVERVIEW_PRIVATE.md §5.1). */
    val PrivateAccent: Color = Color.Unspecified,
    val PrivatePill: Color = Color.Unspecified,
    val PrivateInk: Color = Color.Unspecified,
    // Space colour → accent (hue kept, saturation and lightness pulled into a range that reads on Base).
    val AccentLightness: ClosedFloatingPointRange<Float>,
    /** Alpha of the active space pill's tint. */
    val PillAlpha: Float,
    /** The search sheet's card stack. */
    val SearchCards: SearchCardColors,
) {
    companion object {
        val Light = KoanPalette(
            isDark = false,
            Base = Color(0xFFF5F5F7),
            Glass = Color(0xFFEBEBEF),
            TextPrimary = Color(0xFF1C1C1E),
            // ≥ 4.5:1 on every light surface, Glass (#EBEBEF) included.
            TextSecondary = Color(0xFF66666B),
            TextDisabled = Color.Black.copy(alpha = 0.22f),
            Icon = Color(0xFF6E6E73),
            Card = Color(0xFFFFFFFF),
            CardStrip = Color.White.copy(alpha = 0.94f),
            CardBorder = Color(0xFFE4E4EA),
            CloseButton = Color.Black.copy(alpha = 0.06f),
            CloseIcon = Color(0xFF6E6E73),
            DefaultAccent = Color(0xFF5B6CFF),
            Primary = Color(0xFF1C1C1E),
            OnPrimary = Color.White,
            Destructive = Color(0xFFC42A20),
            GroupedRow = Color(0xFFF2F2F5),
            ToggleOff = Color(0xFF848489),
            FocusRing = Color(0xFFB4B4BA),
            Dock = Color(0xFFFFFFFF),
            DockShadow = Color(0xFF3C281E).copy(alpha = 0.07f),
            DrawerHandle = Color.Black.copy(alpha = 0.16f),
            BarField = Color(0xFFF1F1F4),
            SegmentPill = Color(0xFFFFFFFF),
            FieldHint = Color(0xFF66666B),
            Skeleton = Color.Black.copy(alpha = 0.06f),
            IconBacking = Color.Unspecified,
            Notice = Color(0xF2F2F2F5),
            Attention = Color(0xFF8A5C00),
            DrawerScrim = Color(0xFF1C1C28).copy(alpha = 0.16f),
            DrawerScrimNoBlur = Color(0xFF1C1C28).copy(alpha = 0.32f),
            DrawerShadowNoBlur = Color(0xFF1C1C28).copy(alpha = 0.16f),
            SheetScrim = Color(0xFF1C1C28).copy(alpha = 0.30f),
            FindCurrent = Color(0xFF1554CB),
            FindCurrentText = Color.White,
            FindMatch = Color(0xFFD0DDF5),
            FindMatchText = Color.Black,
            DimGain = 1.25f,
            DimMax = 0.85f,
            CardElevation = 12.dp,
            CardShadowColor = Color(0x241C1C30),
            CardHairline = Color(0x1A1C1C30),
            CardRim = Color.Transparent,
            SyncDot = Color(0xFFC0841A),
            DimColor = Color(0xFFF5F5F7),
            AccentLightness = 0.45f..0.62f,
            PillAlpha = 0.14f,
            SearchCards = SearchCardColors(
                card = Color(0xFFFFFFFF),
                edge = Color(0xFFE4E4EA),
                blurScrim = Color(0xFFF5F5F7).copy(alpha = 0.62f),
                flatScrim = Color(0xF0F5F5F7),
                label = Color(0xFF66666B),
                ring = Color(0xFFB4B4BA),
                topShadow = Color.Black.copy(alpha = 0.08f),
                shadow = Color.Transparent,
            ),
        )

        val Dark = KoanPalette(
            isDark = true,
            Base = Color(0xFF121214),
            Glass = Color.White.copy(alpha = 0.08f),
            TextPrimary = Color.White,
            TextSecondary = Color.White.copy(alpha = 0.62f),
            TextDisabled = Color.White.copy(alpha = 0.19f),
            Icon = Color(0xFF98989D),
            Card = Color(0xFF2C2C2E),
            CardStrip = Color(0xF22C2C2E),
            CardBorder = Color.White.copy(alpha = 0.08f),
            CloseButton = Color.White.copy(alpha = 0.10f),
            CloseIcon = Color.White.copy(alpha = 0.75f),
            DefaultAccent = Color(0xFF8EA2FF),
            Primary = Color.White,
            OnPrimary = Color(0xFF1C1C1E),
            Destructive = Color(0xFFFF8077),
            GroupedRow = Color.White.copy(alpha = 0.07f),
            ToggleOff = Color(0xFF8E8E93),
            FocusRing = Color.White.copy(alpha = 0.30f),
            Dock = Color(0xFF232326),
            DockShadow = Color(0x73000000),
            DrawerHandle = Color.White.copy(alpha = 0.20f),
            BarField = Color.White.copy(alpha = 0.08f),
            SegmentPill = Color(0xFF4A4A4D),
            FieldHint = Color.White.copy(alpha = 0.60f),
            Skeleton = Color.White.copy(alpha = 0.07f),
            IconBacking = Color(0xFFE9E9EE),
            Notice = Color(0xF22C2C2E),
            Attention = Color(0xFFE8B45A),
            DrawerScrim = Color.Black.copy(alpha = 0.45f),
            DrawerScrimNoBlur = Color.Black.copy(alpha = 0.62f),
            DrawerShadowNoBlur = Color.Black.copy(alpha = 0.45f),
            SheetScrim = Color.Black.copy(alpha = 0.50f),
            FindCurrent = Color(0xFF1554CB),
            FindCurrentText = Color.White,
            FindMatch = Color(0xFF1C396E),
            FindMatchText = Color.White,
            DimGain = 1f,
            DimMax = 1f,
            CardElevation = 20.dp,
            CardShadowColor = Color(0x99000000),
            CardHairline = Color(0x1FFFFFFF),
            CardRim = Color(0x1AFFFFFF),
            SyncDot = Color(0xFFE8B45A),
            DimColor = Color.Black,
            AccentLightness = 0.62f..0.74f,
            PillAlpha = 0.18f,
            SearchCards = SearchCardColors(
                card = Color(0xFF38383B),
                edge = Color(0x1AFFFFFF),
                blurScrim = Color(0xFF0B0B0D).copy(alpha = 0.68f),
                flatScrim = Color(0xE0121214),
                label = Color(0x9EFFFFFF),
                ring = Color(0x47FFFFFF),
                topShadow = Color.Black.copy(alpha = 0.40f),
                shadow = Color.Black.copy(alpha = 0.30f),
            ),
        )

        /** Private mode in the light theme (OVERVIEW_PRIVATE.md §5.1). Cards stay white on the lavender base. */
        val Dusk = KoanPalette(
            isDark = false,
            Base = Color(0xFFDEDAF0),
            Glass = Color(0xFFD2CDEA),
            TextPrimary = Color(0xFF17142E),
            TextSecondary = Color(0xFF524D70),
            TextDisabled = Light.TextDisabled,
            Icon = Color(0xFF524D70),
            Card = Color(0xFFFFFFFF),
            CardStrip = Color(0xF0FFFFFF),
            CardBorder = Color(0xFFCFCAE8),
            CloseButton = Color(0x0F17142E),
            CloseIcon = Color(0xFF524D70),
            DefaultAccent = Light.DefaultAccent,
            Primary = Color(0xFF17142E),
            OnPrimary = Color.White,
            Destructive = Light.Destructive,
            GroupedRow = Color(0xFFEEECF8),
            ToggleOff = Light.ToggleOff,
            FocusRing = Color(0xFF4B3FD6),
            Dock = Color(0xFFF6F4FD),
            DockShadow = Color(0x1A281E6E),
            DrawerHandle = Color(0x2E17142E),
            BarField = Color(0xFFE9E6F6),
            SegmentPill = Light.SegmentPill,
            FieldHint = Color(0xFF6E6990),
            Skeleton = Light.Skeleton,
            IconBacking = Light.IconBacking,
            Notice = Light.Notice,
            Attention = Light.Attention,
            DrawerScrim = Light.DrawerScrim,
            DrawerScrimNoBlur = Light.DrawerScrimNoBlur,
            DrawerShadowNoBlur = Light.DrawerShadowNoBlur,
            SheetScrim = Color(0x5717142E),
            FindCurrent = Light.FindCurrent,
            FindCurrentText = Light.FindCurrentText,
            FindMatch = Light.FindMatch,
            FindMatchText = Light.FindMatchText,
            DimGain = Light.DimGain,
            DimMax = Light.DimMax,
            CardElevation = Light.CardElevation,
            CardShadowColor = Light.CardShadowColor,
            CardHairline = Color(0x1A17142E),
            CardRim = Color.Transparent,
            SyncDot = Light.SyncDot,
            DimColor = Color(0xFFDEDAF0),
            AccentLightness = Light.AccentLightness,
            PillAlpha = Light.PillAlpha,
            // Derived from Light's on Dusk's lavender base (not in the design hand-over).
            SearchCards = SearchCardColors(
                card = Color(0xFFFFFFFF),
                edge = Color(0xFFCFCAE8),
                blurScrim = Color(0xFFDEDAF0).copy(alpha = 0.62f),
                flatScrim = Color(0xF0DEDAF0),
                label = Color(0xFF524D70),
                ring = Color(0xFF4B3FD6),
                topShadow = Color(0xFF17142E).copy(alpha = 0.10f),
                shadow = Color.Transparent,
            ),
            PrivateAccent = Color(0xFF4B3FD6),
            PrivatePill = Color(0x294B3FD6),
            PrivateInk = Color(0xFF2E2399),
        )

        /** Private mode in the dark theme (OVERVIEW_PRIVATE.md §5.1). */
        val Night = KoanPalette(
            isDark = true,
            Base = Color(0xFF110F24),
            Glass = Color(0x14FFFFFF),
            TextPrimary = Color.White,
            TextSecondary = Color(0xA3FFFFFF),
            TextDisabled = Dark.TextDisabled,
            Icon = Color(0xFFA5A1C4),
            Card = Color(0xFF1E1C38),
            CardStrip = Color(0xF21E1C38),
            CardBorder = Color(0x24B9B4FF),
            CloseButton = Color(0x1AFFFFFF),
            CloseIcon = Color(0xBFFFFFFF),
            DefaultAccent = Dark.DefaultAccent,
            Primary = Color.White,
            OnPrimary = Color(0xFF17142E),
            Destructive = Dark.Destructive,
            GroupedRow = Color(0x12FFFFFF),
            ToggleOff = Dark.ToggleOff,
            FocusRing = Color(0xFF9C8CFF),
            Dock = Color(0xFF18162F),
            DockShadow = Color(0x73000000),
            DrawerHandle = Color(0x33FFFFFF),
            BarField = Color(0x14FFFFFF),
            SegmentPill = Dark.SegmentPill,
            FieldHint = Color(0x94FFFFFF),
            Skeleton = Dark.Skeleton,
            IconBacking = Dark.IconBacking,
            Notice = Color(0xF21E1C38),
            Attention = Dark.Attention,
            DrawerScrim = Dark.DrawerScrim,
            DrawerScrimNoBlur = Dark.DrawerScrimNoBlur,
            DrawerShadowNoBlur = Dark.DrawerShadowNoBlur,
            SheetScrim = Color(0x99050412),
            FindCurrent = Dark.FindCurrent,
            FindCurrentText = Dark.FindCurrentText,
            FindMatch = Dark.FindMatch,
            FindMatchText = Dark.FindMatchText,
            DimGain = Dark.DimGain,
            DimMax = Dark.DimMax,
            CardElevation = Dark.CardElevation,
            CardShadowColor = Dark.CardShadowColor,
            CardHairline = Color(0x29B9B4FF),
            CardRim = Color(0x1AFFFFFF),
            SyncDot = Dark.SyncDot,
            DimColor = Color(0xFF050412),
            AccentLightness = Dark.AccentLightness,
            PillAlpha = Dark.PillAlpha,
            // Derived from Dark's on Night's ink base (not in the design hand-over).
            SearchCards = SearchCardColors(
                card = Color(0xFF2B2848),
                edge = Color(0x1AFFFFFF),
                blurScrim = Color(0xFF110F24).copy(alpha = 0.68f),
                flatScrim = Color(0xE0110F24),
                label = Color(0x9EFFFFFF),
                ring = Color(0xFF9C8CFF),
                topShadow = Color.Black.copy(alpha = 0.40f),
                shadow = Color.Black.copy(alpha = 0.30f),
            ),
            PrivateAccent = Color(0xFF9C8CFF),
            PrivatePill = Color(0x339C8CFF),
            PrivateInk = Color(0xFFCFC6FF),
        )
    }
}

/** A Zen space colour → its small accent (the switcher pill and the space's icon). */
/** Values several surfaces share on purpose: change them here, not per screen. */
/**
 * Landscape (docs/design/LANDSCAPE_SPEC.md): only the spec's NEW
 * values; everything else reuses BarTokens, DrawerTokens and CardTokens.
 */
object LandscapeTokens {
    val CollapsedWidth = 66.dp
    val ExpandedWidth = 300.dp
    /** Screen-edge side: no touch target in the back-gesture zone. */
    val EdgeInset = 12.dp
    /** Between the camera hole and anything drawn beside it. */
    val CutoutGap = 4.dp
    /** Above the tools. 6dp too between the pill and what is under it ([PillGap] + [ListGap]), and after the Essentials. */
    val TopGap = 6.dp
    /** Between the tools and the list (or the Essentials). */
    val ListGap = 4.dp
    val SearchGlyph = 20.dp
    /** ⋯ and the chevron, in both states. */
    val Glyph = 27.dp
    val PlusGlyph = 25.dp
    /** Under the address pill, expanded, over [ListGap]. */
    val PillGap = 2.dp
    /** Collapsed, ⋯ sits under search: the tools are this much taller than the expanded row. */
    val StackedToolsExtra = BarTokens.IconTouch - PillGap
    /** The address pill, expanded. */
    val PillHeight = 48.dp
    val PillTextSize = 17.sp
    /** The search button's circle, collapsed, in its 48dp target. */
    val SearchCircle = 40.dp
    /** On the way to expanded: the magnifier has left the pill, the address comes in. */
    const val GLYPH_GONE = 0.4f
    /** …and from here, the pill and ⋯ leave room for the tab counter between them. */
    const val TABS_FROM = 0.75f
    val TitleSize = 17.sp
    /** A row's icon slot: the whole collapsed button, so an icon's centre never moves. */
    val IconSlot = 48.dp
    /** A tab's icon, in both states. */
    val TabIcon = 36.dp
    /** The current tab, collapsed. */
    val IconCurrent = 44.dp
    /** ✕ and the pin at a row's end, in their 48dp targets. */
    val RowGlyph = 24.dp
    /** Of the icon's size: 9dp at 36. */
    const val ICON_CORNER = 0.25f

    // The space's colour on the panel : the accent's share over Dock, flat, in each theme.
    const val TINT_LIGHT = 0.16f
    const val TINT_DARK = 0.24f
    const val TINT_IN_MS = 180
    /** After the way in: with it, the panel starts back to neutral 1 s after the switch. */
    const val TINT_HOLD_MS = 820L
    const val TINT_OUT_MS = 420
    /** Shares of TextPrimary on a panel that can be tinted: secondary text and glyphs, fields, hairlines. */
    const val TINT_TEXT = 0.80f
    const val TINT_FIELD_DARK = 0.08f
    const val TINT_FIELD_LIGHT = 0.06f
    const val TINT_LINE = 0.10f

    /** The current tab's highlight, expanded. */
    val RowRadius = 12.dp
    val EssentialRadius = 10.dp
    val EssentialHeight = 48.dp
    val EssentialIcon = 36.dp
    /** The list's edge lines, shown only while something is scrolled under them. */
    const val EDGE_LINE_MS = 140
    /** The tabs and the space row leave for find's keyboard, and come back. */
    const val FIND_FADE_MS = 160
    val LineGap = 5.dp
    const val ESSENTIAL_COLUMNS = 4
    val EssentialRowGap = 8.dp
    val EssentialsBottom = 6.dp
    val SpaceRowHeight = 60.dp
    /** Between two spaces' lists while a swipe turns from one to the other. */
    val SpaceGap = 24.dp
    /** Lifts the dock's switcher (built for the dock's bottom edge) to the row's middle. */
    val SwitcherLift = 8.dp
    val FadeStart = 10.dp
    // A held tab's card: its page, then what can be done with it.
    val HeldWidth = 372.dp
    val HeldPage = 208.dp
    val HeldPadding = 10.dp
    val HeldRadius = 24.dp
    val HeldGap = 16.dp
    val HeldAbove = 70.dp
    val HeldMargin = 20.dp
    /** It grows from this size, out of the sidebar's edge. */
    const val HELD_FROM = 0.92f
    // Search, at the top of the screen: 144dp in all over Gboard on a 393dp tall one.
    val SearchCardHeight = 56.dp
    /** Over a keyboard that leaves less: both lines still fit. */
    val SearchCardMinHeight = 40.dp
    val SearchCardMinWidth = 176.dp
    const val SEARCH_CARDS = 3
    /** Around the field and between it and the cards. */
    val SearchGap = 8.dp

    // lab/landscape: the rail and its drawer.
    /** The rail's one bottom button: the space's icon over its tab count. */
    val RailButtonHeight = 52.dp
    val RailCountSize = 13.sp
    val RailCountLine = 16.sp
    /** A finger's way on that button from one space to the next. */
    val RailSwipe = 96.dp
    /** The current tab's icon stays a ✕ this long after a tap. */
    const val ARMED_MS = 2_000L
    /** Around the tab drawer, which floats over the page. */
    val DrawerMargin = 8.dp

    /** The overview's empty states on a short page: above and below them. */
    val EmptyMargin = 12.dp
    /** Compact window height: under this, landscape gets the sidebar. */
    const val MAX_HEIGHT_DP = 480

    /** Under this the window is a small one (split screen): the page needs the room a sidebar takes. */
    const val MIN_WIDTH_DP = 560
}

/** Koan's icon set (ui/icons/KoanIcons.kt): drawn on a 24-unit grid at this size. */
object IconTokens {
    /** A favicon in the sidebar or an Essential is never drawn smaller, even if a small source has to be scaled up to it. */
    val FaviconFloor = 24.dp
    val Size = 24.dp
}

object SharedTokens {
    /** Between large text and the edges of what grows with it. */
    val TextRoom = 6.dp
    /** Every 1dp line: dividers, card hairlines and borders. */
    val Hairline = 1.dp
    /** A grouped block's corners (sheet groups, search groups, library day cards). */
    val GroupRadius = 18.dp
}

object SpaceColorTokens {
    /** Below this saturation a Zen colour counts as grey: the space uses the default accent. */
    const val MIN_SATURATION = 0.12f

    /** Accents get at least this saturation, so a muted Zen theme still reads as a colour. */
    const val ACCENT_SATURATION = 0.55f
}

/** Settings › Spaces (ui/settings/SpacesPage.kt) and the space edit sheet (ui/settings/SpaceSheet.kt). */
object SpacesTokens {
    /** Top strip: the dock's space switcher (one 44dp row, its 2dp bottom inset) on a grouped surface. */
    val StripHeight = 48.dp
    val StripPadding = 8.dp

    /** Icon tab: two rows of tiles scrolling sideways, the emoji tile first (both rows tall). */
    const val ICON_ROWS = 2
    /** Pulled up to full: this many rows, both tabs. */
    const val EXPANDED_ROWS = 5
    /** In landscape, too short for two and for a taller sheet: one row, at its only height. */
    const val WIDE_ROWS = 1
    /** Between the chips over the grids. */
    val ChipGap = 6.dp
    val IconTile = 46.dp
    val IconTileRadius = 12.dp
    val IconGap = 8.dp

    /** The chosen tile or swatch: one ring (the sheet's one selection style). */
    val Ring = 2.dp
    val RingGap = 3.dp

    /** Colour tab: "None" and Zen's presets, a round swatch in each tile. */
    val Swatch = 34.dp

    /** Long-press reorder: the lifted row grows this much and casts this shadow (the stack's lift). */
    const val LIFT_SCALE = 0.02f
    val LiftShadow = 12.dp
    /** A long list scrolls by this much a frame while the lifted row is held against its edge. */
    val LiftScrollStep = 5.dp
}

/**
 * The brand gradient (pink → violet → blue): ONLY for "Koan is working / active / your focus"
 * (docs/UI_SPEC.md "Brand gradient"), and the faint glow behind the K on the sign-in choice page
 * (owner's choice, 2026-10-27). Never on Mozilla's pages, password fields or buttons, permission prompts,
 * destructive actions, body text, or behind web content. Helpers: ui/theme/Brand.kt.
 */
/**
 * The "Sign in from your computer" scene (ui/tour/SignInScene.kt): a laptop with a made-up code, a
 * phone slides in, a gradient line scans the code, it turns into a check and the K shows on the
 * phone; a hold, then it all goes back and loops. Times in ms of the loop.
 */
object SignInSceneTokens {
    const val LOOP_MS = 4_400f
    const val PHONE_IN_AT = 250f
    const val PHONE_IN_MS = 750f
    const val SCAN_AT = 1_050f
    const val SCAN_MS = 900f
    const val CHECK_AT = 1_950f
    const val CHECK_MS = 450f
    const val K_AT = 2_150f
    const val K_MS = 400f
    const val RESET_AT = 3_750f
    const val RESET_MS = 550f

    /** Animations off: this moment, everything in place. */
    const val STILL_MS = 3_000f

    /** Laptop and phone, neutral (light, dark). */
    val LidLight = Color(0xFFE4E4EA)
    val LidDark = Color(0xFF3A3A41)
    val DisplayLight = Color(0xFFFFFFFF)
    val DisplayDark = Color(0xFF1F1F24)
    val BaseLight = Color(0xFFD3D3DB)
    val BaseDark = Color(0xFF2D2D33)
    val CodeLight = Color(0xFF1C1C1E)
    val CodeDark = Color(0xFFEDEDF2)
    val PhoneBody = Color(0xFF1C1C1F)
    val PhoneScreenTop = Color(0xFF2B2B33)
    val PhoneScreenBottom = Color(0xFF141418)

    /** The brand mist in the background. */
    const val MIST_ALPHA_LIGHT = 0.13f
    const val MIST_ALPHA_DARK = 0.16f
}

object BrandTokens {
    val Pink = Color(0xFFFF5FA2)
    val Violet = Color(0xFFB46BFF)
    val Blue = Color(0xFF4F8DFF)
    val Colors = listOf(Pink, Violet, Blue)

    /** Syncing indicator: a gradient arc that turns. */
    val SpinnerStroke = 2.dp
    const val SPINNER_SWEEP = 270f
    const val SPINNER_TURN_MS = 900

    /** Gradient outline of cards that hold your focus (first run, account). */
    val Outline = 1.5.dp
}

/** Switches: ON = brand gradient track (softened) + white knob; it flows in behind the knob. */
object ToggleTokens {
    val Width = 50.dp
    val Height = 30.dp
    val KnobInset = 2.dp
    val KnobShadow = 3.dp
    const val KNOB_SHADOW_ALPHA = 0.22f

    /** The gradient track is laid over the OFF track at this alpha ("slightly softened"). */
    const val TRACK_ALPHA = 0.9f
    /** The knob: a small toy, so it keeps the one toy bounce (Motion.TOY_DAMPING). */
    val Spring: SpringSpec<Float> = spring(dampingRatio = Motion.TOY_DAMPING, stiffness = 520f)
}

/** Primary (black / white) and destructive (red text) buttons. */
object ButtonTokens {
    val Height = 50.dp
    /** Between a card's two choices side by side. */
    val ChoiceGap = 10.dp
    val PaddingH = 28.dp
    val TextSize = 16.sp
    val IconGap = 10.dp
}

/** The address input: neutral ring while typing, the brand gradient flows around it on "@". */
object SearchFieldTokens {
    /** The text scrolls so the cursor stays this far inside the field's edges. */
    val CursorEdge = 40.dp

    val Ring = 1.5.dp
    val AtRing = 2.dp

    /** A very faint halo kept tight to the stroke (never a glow bleeding around the field). */
    val Halo = 1.5.dp
    const val HALO_ALPHA = 0.14f

    /**
     * "@" mode is alive: the gradient turns slowly around the ring, its speed drifting with two
     * out-of-phase slow oscillations (degrees, seconds). Speed never drops below ~10°/s.
     */
    const val TURN_DEG_PER_S = 48f
    const val WOBBLE_1_DEG = 14f
    const val WOBBLE_1_S = 3.1f
    const val WOBBLE_2_DEG = 10f
    const val WOBBLE_2_S = 4.7f
    val Glyph = 18.dp
    val GlyphGap = 10.dp
    val Flow: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 140f)

    // A search shortcut as a chip at the start of the field ("YouTube").
    val ChipHeight = 28.dp
    val ChipBorder = 1.dp
    val ChipPadding = 8.dp
    val ChipIcon = 16.dp
    val ChipGap = 6.dp
    val ChipText = 14.sp
}

/** The upright one-point-perspective card stack (docs/UI_SPEC.md "Depth stack"). Tuned by hand on the phone. */
object StackTokens {
    /** Geometric ratio per slot of depth for the pile's spacing: lower = bunches tighter, faster. */
    const val R = 0.45f

    /** Same, for the pile's scale (the sketch shrinks widths a bit slower than it closes gaps). */
    const val SCALE_R = 0.52f

    /** Scale the pile converges to far back (the vanishing point). */
    const val S_MIN = 0.58f

    /**
     * A: how far above the focused card's top the pile converges, as a fraction of the focused
     * card's height (first gap = A·(1 − r)). Clamped to the room available.
     */
    const val PILE_DEPTH_FRACTION = 0.28f

    /*
     * Vertical layout, top → bottom: PileTopGap, the pile (A), the focused card, the card in front
     * peeking PeekVisible above the viewport bottom. The focused card gets all the height left.
     */
    val CardSideMargin = 14.dp

    /** How much of the card in front shows above the viewport bottom: its header + a hint of thumbnail. */
    val PeekVisible = 60.dp

    /** The card in front overlaps the focused card's bottom by this much (no gap between them). */
    val PeekOverlap = 40.dp

    /** The card in front is closer to the viewer: slightly bigger than the focused one. */
    const val PEEK_SCALE = 1.05f
    const val PEEK_DIM = 0.12f

    /** Breathing room between the header and the top of the pile. */
    val PileTopGap = 22.dp

    /** Keyframes at d = 0, 1, 2 …, joined linearly like the prototype. Thumbnail dim = 1 − brightness. */
    val Dim = floatArrayOf(0f, 0.16f, 0.28f, 0.38f, 0.48f, 0.58f, 0.66f)

    /**
     * Thumbnail blur radius in dp. Design's CSS blur σ [0, 0, .5, 1, 1.6, 2.2, 2.8] converted to
     * Android's radius (σ = 0.577·r + 0.5).
     */
    val BlurDp = floatArrayOf(0f, 0f, 0f, 0.9f, 1.9f, 2.9f, 4f)
    val Alpha = floatArrayOf(1f, 1f, 1f, 1f, 1f, 0.85f, 0.6f, 0.3f, 0f)

    /** Header strip is dimmed at most this much, so titles stay legible deep in the pile. */
    const val HEADER_DIM_MAX = 0.2f

    /** Finger travel that moves the stack by one slot (prototype: 230dp; shorter covers more cards). */
    val SlotDrag = 170.dp

    /** A wheel/trackpad scroll settles on a card once no scroll event came for this long. */
    const val WHEEL_SETTLE_MS = 120L

    /** A slow release that moved the stack more than this (in slots) commits to the next card. */
    const val SNAP_COMMIT = 0.15f

    /** Releases faster than this (slots/s) are flings: momentum scroll through several cards. */
    const val FLING_MIN_VELOCITY = 2f

    /**
     * Fling friction: a fling travels (velocity − FLING_DEADZONE) × FLING_GAIN cards (at least one),
     * velocity capped at FLING_MAX_VELOCITY, all in flick slots/s (SlotDrag). Gentle swipe ≈ 1
     * card, normal flick ≈ 2–4, strong fling 10+.
     */
    const val FLING_DEADZONE = 2.2f
    const val FLING_GAIN = 0.55f
    const val FLING_MAX_VELOCITY = 36f

    /** Fling deceleration: cubic ease-out over 3·D/v (flick slots), within these bounds. */
    const val FLING_EASE_POWER = 3f
    const val FLING_MIN_SECONDS = 0.3f
    const val FLING_MAX_SECONDS = 2.2f

    /**
     * The landing: a glide or a fling hands over to Motion.StackLand once it is this close to its
     * card (slots), keeping its speed, so it settles without overshoot.
     */
    const val LAND_HANDOFF_SLOTS = 0.25f

    /**
     * The landing spring's damping ratio: 1, a landing never overshoots (koan-identity §1.5).
     * Settings › Debug can try 0.7–1.0 on a dev build.
     */
    const val LAND_DAMPING = 1f

    /**
     * Rubber band past both ends, and for a lifted card past the first and last slot: the
     * overscroll shown is limit × (1 − 1 / (raw × RUBBER_BAND / limit + 1)): it starts at
     * RUBBER_BAND of the finger and never passes the limit (slots).
     */
    const val RUBBER_BAND = 0.55f
    const val RUBBER_LIMIT_SLOTS = 0.3f
    const val LIFT_RUBBER_LIMIT_SLOTS = 0.4f

    /**
     * The stack's viewport runs this far under the dock (its rounded top corners), so cards show
     * right up to the dock's edge and the dock covers them. The layout ends at the edge itself.
     */
    val UnderDock = 24.dp

    // Long-press reorder.
    const val LIFT_SCALE = 0.03f
    val LiftShadow = 16.dp

    // Swipe-to-close (always moves the focused card), from the prototype.
    /** Tilt while dragging, degrees per dp of travel; pivot at the card's bottom centre. */
    const val SWIPE_TILT_PER_DP = 0.03f

    /** Alpha falls by 1 per this much travel, never below SWIPE_MIN_ALPHA. */
    val SwipeFadeDistance = 420.dp
    const val SWIPE_MIN_ALPHA = 0.3f

    /** Released past this fraction of the card's width (at any speed), the card flies off. */
    const val SWIPE_CLOSE_FRACTION = 0.35f

    /** Or flung sideways faster than this (per second), wherever it is. */
    val SwipeCloseFling = 800.dp

    /** A touch moved this far picks its axis: sideways = close, else scroll (smaller than Android's slop). */
    val GestureSlop = 6.dp
    val FlyOffDistance = 480.dp
    const val FLY_OFF_TILT = 8f
}

object CardTokens {
    /**
     * A card deep enough to blur but with nothing blurred to show yet (Android 11 before its baked
     * copies upload, or a placeholder the memory tier doesn't bake): extra dim at the deepest blur.
     */
    const val NO_BLUR_DIM = 0.22f
    val SkeletonTitle = 140.dp
    val SkeletonBar = 10.dp
    val Radius = 28.dp
    val HeaderHeight = 44.dp
    /** The largest font scale its two lines fit at (a card's height is the stack's geometry: it never grows). */
    const val HEADER_TEXT_SCALE = 1.3f
    val HeaderPaddingStart = 12.dp
    val HeaderPaddingEnd = 6.dp
    val HeaderGap = 10.dp
    val Favicon = 24.dp
    /** Two-line header: title over the registrable host (OVERVIEW_PRIVATE.md §3.2). */
    val TitleSize = 14.5.sp
    val TitleLine = 18.sp
    val HostSize = 11.5.sp
    val HostLine = 14.sp
    val CloseTouch = 44.dp
    val CloseButton = 30.dp
    val CloseIcon = 14.dp
    val ActiveDot = 6.dp
    val PinGlyph = 14.dp
    val Hairline = SharedTokens.Hairline
    const val PLACEHOLDER_TINT = 0.08f
    val PlaceholderFavicon = 64.dp
    val PlaceholderTop = 44.dp // below the header
    val PlaceholderGap = 14.dp
    val PlaceholderDomainSize = 14.sp

    /**
     * Only this top slice of the thumbnail is blurred: more than any blurred pile card ever shows
     * (~330 px on the POCO). In px, not dp: the GPU rounds a layer up to 512 / 1024 px, and 512
     * keeps each blurred card's buffer at 2 MB instead of 4.
     */
    const val BLUR_SLICE_PX = 512
}

object OverviewTokens {
    /** The card stack and the empty states, centred on a page wider than this. */
    val MaxWidth = 480.dp

    val HeaderHeight = 52.dp
    val HeaderPadding = 6.dp
    val HeaderPaddingEnd = 10.dp
    /** From the space name to the sync-failed dot. */
    val SyncDotGap = 8.dp
    val HeaderIcon = 44.dp
    val HeaderGlyph = 22.dp
    val TitleGap = 10.dp
    val SpaceIconBox = 32.dp
    val SpaceIconRadius = 10.dp
    val SpaceIconGlyph = 20.dp
    val TitleSize = 20.sp
    val NewTabGlyph = 20.dp
    val SwipeDownToDismiss = 48.dp

    /** A space with no cards: message + "New tab" button. */
    val EmptyPadding = 32.dp
    val EmptyTitleSize = 18.sp
    val EmptyBodySize = 14.sp
    val EmptyGap = 6.dp
    val EmptyButtonGap = 24.dp
}

/** The bottom bar: a plain strip with the address row; + workspace switcher in the overview. */
/** First-run card, placeholders and the quiet sync status. */
/** The first-run tour and "What's new" (ui/tour): a tall sheet over Koan's dimmed UI. */
object TourTokens {
    /** The sparkles around the K on the Welcome card. */
    val SparkleSize = 9.dp

    /** The sheet's share of the screen height (corners and scrim as the other sheets). */
    const val SHEET_FRACTION = 0.92f

    /** What's new "Offline" scene: the Wi-Fi's warm glow, amber into pink. */
    val OfflineAmber = Color(0xFFFFB45C)
    val OfflinePink = Color(0xFFFF7FA8)

    /** The drawn search pill in the What's new scenes, dark (white in light). */
    val ScenePillDark = Color(0xFF2C2C31)

    /** The thanks avatar's ring, a top-to-bottom metal sweep. */
    val ThanksRingLight = listOf(Color(0xFFE2E2E7), Color(0xFFB9B9C0))
    val ThanksRingDark = listOf(Color(0xFF5A5A60), Color(0xFF2E2E33))
    val Padding = 24.dp
    val SkipHeight = 44.dp
    val SkipTop = 6.dp
    val TitleSize = 22.sp
    val LineSize = 15.sp
    val TitleGap = 6.dp
    val Gap = 16.dp

    /** A card without a clip: its icon on a rounded tile above the title, all centred. */
    val IconTile = 96.dp
    val IconTileRadius = 28.dp
    val IconGlyph = 44.dp

    /** A highlight's small animated picture (HeroPicture), in place of the icon tile: all one height. */
    val Hero = 168.dp
    val HeroTile = 144.dp
    val HeroTileRadius = 36.dp
    val HeroAvatar = 116.dp
    val HeroRing = 4.dp
    const val HERO_WIDGET_WIDTH = 0.82f

    /** The GitHub mark on the last highlight's "See the full changelog". */
    val ChangelogIcon = 20.dp

    /** The clip's phone frame: this share of the sheet's width, all the height left. */
    const val FRAME_WIDTH = 0.9f

    /**
     * Whole-screen clips (the screen below the status bar), width / height. Other clips are cropped
     * to fill the slot (1208 x 1763 px on the phone).
     */
    const val SCREEN_CLIP_ASPECT = 720f / 1478f

    /** Whole-screen clips of the phone held sideways (the video player full screen), width / height. */
    const val LANDSCAPE_CLIP_ASPECT = 1280f / 590f
    val FrameRadius = 30.dp
    val FrameBezel = 5.dp
    val FrameBorder = SharedTokens.Hairline
    val FrameShadow = 20.dp

    /** The soft brand glow behind the title. */
    val GlowHeight = 240.dp
    const val GLOW_ALPHA_LIGHT = 0.16f
    const val GLOW_ALPHA_DARK = 0.12f

    /** Page dots: the current one stretches into a pill. */
    val Dot = 7.dp
    val DotActiveWidth = 20.dp
    val DotGap = 7.dp

    // ---- the welcome card (Welcome.kt) ----

    /** The 3D K, and the room around it for its sparkles. */
    val K = 210.dp
    val WelcomeTitleSize = 30.sp
    val WelcomeLineSize = 17.sp
    val WelcomeTextGap = 28.dp

    /** In dark mode the gradient is a touch deeper. */
    const val WELCOME_DIM_DARK = 0.14f

    /** The vortex: soft rings around the K, each turning a little faster than the one inside it. */
    const val VORTEX_RINGS = 8
    const val VORTEX_RINGS_SIMPLE = 5
    val VortexInner = 120.dp
    val VortexStep = 46.dp
    val VortexStroke = 26.dp
    const val VORTEX_ALPHA = 0.20f
    const val VORTEX_TURN_MS = 24_000
    const val VORTEX_GLOW_ALPHA = 0.35f

    /** Entrance: the K springs up from below, turning into its tilt; a light sweep; then the text. */
    const val K_START_TURN = -38f
    const val K_START_SCALE = 0.72f
    const val K_RISE_DELAY_MS = 180
    const val K_RISE_DAMPING = Motion.TOY_DAMPING
    const val K_RISE_STIFFNESS = 120f
    const val SWEEP_AT_MS = 750
    const val SWEEP_MS = 650
    const val TEXT_AT_MS = 850
    const val TEXT_STAGGER_MS = 120
    const val TEXT_MS = 380
    val TextRise = 14.dp
    const val INTRO_MS = TEXT_AT_MS + TEXT_STAGGER_MS + TEXT_MS

    /** "What's new": the K is already there and pops (a small spring); the sweep follows sooner. */
    const val POP_START_SCALE = 0.86f
    const val POP_DAMPING = Motion.TOY_DAMPING
    const val POP_STIFFNESS = 380f
    const val POP_SWEEP_AT_MS = 180

    /** While shown: the K floats; sparkles twinkle around it. */
    val FloatAmplitude = 7.dp
    const val FLOAT_MS = 3_400
    const val FLOAT_TURN = 2.5f
    const val FLOAT_TURN_MS = 5_300
    const val SPARKLES_SIMPLE = 3

    /** Swiping on: the K flies off to the left ahead of the page, the vortex trails behind. */
    const val K_LEAVE_EXTRA = 0.6f
    const val K_LEAVE_TURN = -24f
    const val VORTEX_LEAVE_TRAIL = 0.5f
}

object FirstRunTokens {
    const val SKELETON_CARDS = 6
    val SideMargin = 14.dp
    val Padding = 24.dp
    val Gap = 10.dp
    val TitleSize = 20.sp
    val BodySize = 14.sp
    val ButtonSize = 15.sp

    /** The app icon at the top of the Connect card. */
    val AppIcon = 64.dp
    val AppIconRadius = 16.dp
    /** The wide card's title column, to the text's 1. */
    const val WIDE_TITLE_SHARE = 0.8f

    /** Placeholder cards breathe between these alphas, slowly. */
    const val SKELETON_ALPHA_MIN = 0.55f
    const val SKELETON_BREATH_MS = 1400

    /** Crossfade from placeholders to the first real data. */
    const val REVEAL_MS = 420

    val BadgeTouch = 36.dp
    val BadgeDot = 7.dp
    val BadgeSpinner = 12.dp
}

/** The Mozilla sign-in screen. */
object SignInTokens {
    val HeaderHeight = 64.dp
    val HeaderPadding = 8.dp
    val CloseTouch = 44.dp
    val CloseGlyph = 20.dp
    val TitleSize = 17.sp
    val SubtitleSize = 13.sp
    val ProgressHeight = 2.dp
    val NoticeMargin = 12.dp
    val NoticePadding = 14.dp
    val NoticeRadius = 16.dp
    val NoticeSize = 14.sp

    /** The page fades in once it has painted, so its first (white) frame is never shown. */
    const val FADE_MS = 220

    /** Oldest system WebView that can show Mozilla's sign-in (crypto.randomUUID). */
    const val MIN_WEBVIEW = 92
    val OutdatedPadding = 32.dp
    val OutdatedSize = 16.sp
    val OutdatedGap = 20.dp

    /** The row switching between email/password and sign-in from a computer. */
    val ModeSize = 16.sp
    val ModeGlyph = 18.dp

    /** Choice and scan pages. */
    val PagePadding = 20.dp
    val BottomGap = 20.dp
    val KSize = 96.dp
    val KGap = 24.dp
    val HeroSize = 26.sp
    val HeroLineGap = 8.dp
    val BodySize = 15.sp

    /** The K's halo: radius as a fraction of the K's size, and its strength. */
    const val GLOW_RADIUS = 0.95f
    const val GLOW_ALPHA_LIGHT = 0.30f
    const val GLOW_ALPHA_DARK = 0.38f

    /** The K's idle motion: the tour's, toned down (smaller, slower). */
    val KFloat = 4.dp
    const val K_FLOAT_MS = 4_200
    const val K_TURN = 1.8f
    const val K_TURN_MS = 6_400
    /** The glow breathes ± this fraction of its strength (half of it in size). */
    const val GLOW_BREATH = 0.12f
    const val GLOW_BREATH_MS = 5_600
    val SparkleUnit = 5.dp
    const val SPARKLES_SIMPLE = 2
    /** "Remove animations": the sparkles frozen mid-twinkle. */
    const val STILL_CLOCK = 1_300f

    /** The two cards: same height whatever their text. */
    val ChoiceHeight = 84.dp
    val ChoiceInset = 16.dp
    val ChoiceGap = 16.dp
    val ChoiceRadius = 22.dp
    val CardBorder = SharedTokens.Hairline
    val ChoiceIconBox = 44.dp
    val ChoiceGlyph = 24.dp
    val ChoiceLineGap = 2.dp
    val BadgeSize = 11.sp
    val BadgeLift = 9.dp
    val BadgePaddingH = 9.dp
    val BadgePaddingV = 3.dp

    /** The scan page: viewfinder (fraction of the width) with aim brackets, then the steps. */
    const val VIEWFINDER_WIDTH = 0.75f
    val ScanRadius = 28.dp
    val BracketInset = 18.dp
    val BracketLength = 30.dp
    val BracketRadius = 10.dp
    val BracketStroke = 3.dp
    val StepsGap = 28.dp
    val StepGap = 12.dp
    val StepDot = 26.dp
    val StepNumberSize = 13.sp
    val StepTextGap = 12.dp

    /** "… instead": a small text button at the bottom. */
    val LinkSize = 14.sp
    val LinkPaddingH = 16.dp
    val LinkPaddingV = 12.dp
    val LinkBottom = 4.dp
}

object BarTokens {
    /** The translate icon in the address pill (TranslateCue): its glyph, in (a soft pop) and out. */
    val TranslateIcon = 18.dp
    /** The translated page's icon sits in this filled disc. */
    val TranslateActiveDisc = 28.dp
    val TranslateIn: androidx.compose.animation.core.SpringSpec<Float> =
        androidx.compose.animation.core.spring(dampingRatio = Motion.TOY_DAMPING, stiffness = 500f)
    const val TRANSLATE_OUT_MS = 140

    /**
     * The search morph follows the keyboard's slide (AddressRow); without a keyboard within
     * [SEARCH_KEYBOARD_WAIT_MS] (a hardware keyboard), this spring opens and closes it instead.
     */
    const val SEARCH_KEYBOARD_WAIT_MS = 600L
    val SearchMorph: androidx.compose.animation.core.SpringSpec<Float> =
        androidx.compose.animation.core.spring(dampingRatio = 1f, stiffness = 420f)

    /** How far the buttons beside the pill step aside while it opens (and the ✕ comes in). */
    val SearchMorphStep = 24.dp

    val BottomMargin = 6.dp
    val AddressRowHeight = 68.dp
    val SwitcherRowHeight = 60.dp

    /** The update reminder's strip: the dock grows by this above the search field (ui/update/UpdateStrip.kt). */
    val StripHeight = 44.dp

    /** Drawer handle at the top of the switcher row. */
    val HandleWidth = 36.dp
    val HandleHeight = 4.dp
    val HandleTouch = 24.dp
    val FieldHeight = 50.dp
    val FieldTextSize = 17.sp
    val FieldPadding = 18.dp
    val RowPadding = 6.dp
    val RowGap = 2.dp
    val IconTouch = 48.dp
    val Icon = 24.dp
    val TabsBadge = 26.dp
    val TabsBadgeRadius = 8.dp
    val TabsBadgeBorder = 2.dp
    val TabsCountSize = 12.sp

    /** The dock: top corners in the overview (design 4a: 24) and its upward shadow. */
    val DockRadius = 24.dp
    val DockShadowHeight = 28.dp

    /** Page load progress: a gradient line on the dock's top edge, with a soft glow. */
    val ProgressHeight = 2.dp
    val ProgressGlow = 8.dp
    const val PROGRESS_GLOW_ALPHA = 0.35f

    /** Where the line starts as soon as a load begins, so it never looks stuck at 0. */
    const val PROGRESS_START = 0.06f
    const val PROGRESS_MS = 800
    const val PROGRESS_FINISH_MS = 250
    const val PROGRESS_FADE_MS = 350

    /** A lighter streak running along the line while it waits. */
    val ShimmerWidth = 72.dp
    const val SHIMMER_MS = 1300
    const val SHIMMER_ALPHA = 0.55f

    /** Rows slide this far while they crossfade during the page ↔ overview morph. */
    val MorphSlide = 12.dp

    /** Page ↔ overview follows the finger: this much vertical travel is the whole morph. */
    val OverviewDrag = 220.dp

    /** Release faster than this (vertical) goes page ↔ overview regardless of position. */
    val OverviewFling = 600.dp // per second

    /** Page view space scrub: finger travel from one space to the next (fitted to the screen, see SpaceScrub). */
    val ScrubStepMin = 24.dp
    val ScrubStepMax = 90.dp

    /** …and the first / last space is reached this far before the screen's edge. */
    val ScrubEdge = 48.dp

    /** Page view: tabs slide this far apart while a swipe on the dock switches tab. */
    val TabSwipeGap = 24.dp

    /**
     * Page view tab swipes: the tab the strip rests on goes live only after this long without a
     * new swipe, so a chain of swipes shows screenshots and loads nothing on the way.
     */
    const val TAB_SWIPE_REST_MS = 300L

    // Switcher row: Zen-style space icons, the active one in a tinted pill with its name (design 4a).
    /** Touch target of an inactive icon; icons sit side by side, no gap. */
    val SwitcherItem = 44.dp
    val SwitcherBottom = 2.dp
    val SwitcherIcon = 20.dp

    /** Icon inset from the item's left edge, the same collapsed and in the pill, so it never jumps. */
    val SwitcherIconInset = 12.dp
    val SwitcherNameGap = 7.dp
    val SwitcherPillEnd = 14.dp
    val SwitcherPillHeight = 36.dp
    val SwitcherNameSize = 14.sp
    val SwitcherNameMax = 140.dp

    /** Inactive icons (design: .55; a bit more visible on the phone). */
    const val SWITCHER_INACTIVE_ALPHA = 0.7f

    /** The name only shows once the pill is this far open, so it never runs into the next icon. */
    const val SWITCHER_NAME_FROM = 0.45f
}

/** Essentials + pinned drawer that grows out of the overview's bar. */
object DrawerTokens {
    /** GitHub #11 (owner, 2026-11-26: option A): every space at the tallest space's height. */
    val PAGE_HEIGHT = dev.nerzouille.koan.ui.sheet.PageHeight.Tallest

    /** …capped: the whole dock, drawer open, stays under this share of the screen (#11). */
    const val FULL_MAX_FRACTION = 0.75f
    val TopRadius = 28.dp
    val Padding = 14.dp
    val Gap = 10.dp
    val EssentialGap = 8.dp
    val EssentialHeight = 52.dp
    val EssentialRadius = 14.dp
    val EssentialFavicon = 26.dp
    val PinnedRowHeight = 48.dp
    val PinnedRadius = 18.dp
    val PinnedPadding = 12.dp
    val PinnedFavicon = 22.dp
    val PinnedTitleSize = 15.sp
    val PinnedGlyph = 16.dp

    val FolderIndent = 18.dp
    val FolderCountSize = 13.sp
    val StatusRowHeight = 40.dp
    val StatusTextSize = 13.sp

    /** Cards behind the open drawer: blur radius at full open (the scrim is KoanPalette.DrawerScrim). */
    val Blur = 14.dp

    /** Without blur (Android 11): the sheet's shadow over the cards at full open. */
    val NoBlurShadowHeight = 56.dp

    // How many blurred copies are baked: DeviceProfile's MemoryTier.drawerBlurLevels.
}

/**
 * Every sheet's detents and gestures (ui/sheet: the pins drawer, the menu, floating cards). One
 * engine, so they all move and settle the same way.
 */
object SheetTokens {
    /** A card leading to another (Save image → duplicate): how long it waits for the next one before closing. */
    const val CARD_NEXT_WAIT_MS = 450L
    /** The duplicate card's rename pencil: a 20dp glyph in a 44dp tap target. */
    val EditGlyph = 20.dp
    val EditTarget = 44.dp
    /** Card to card: the content's crossfade (the height springs). */
    const val CARD_MORPH_MS = 220

    /** Card to card: the card's size, on the card-slot spring. */
    val CardResize: SpringSpec<IntSize> = spring(dampingRatio = 1f, stiffness = Motion.CARD_SLOT_STIFFNESS)
    /** Compact detent: the whole sheet (with the bar, for the drawer) takes at most this share of the screen. */
    const val COMPACT_MAX_FRACTION = 0.55f

    /** Full detent: the sheet stops this far below the status bar. */
    val FullTopGap = 12.dp

    /** A full detent less than this above the compact one is not worth a step: one open detent. */
    val MinDetentStep = 48.dp

    /** Drag past this share of the gap to the next detent to commit to it (as the pager). */
    const val COMMIT_FRACTION = 0.25f

    /** Release faster than this (vertical) opens/closes regardless of position. */
    val FlingVelocity = 600.dp // per second

    /** Sheets over a page (the menu): top corners, handle, the page's dim at compact. */
    val TopRadius = 32.dp
    val HandleTop = 8.dp
    val HandleZone = 22.dp
    val Padding = 14.dp
    val Gap = 10.dp

    /** A pushed page slides in from the right over this spring; the page under it trails. */
    const val PUSH_PARALLAX = 0.3f

    /** Landscape: sheets and cards are this wide at most, the ⋯ menu's panel this wide. */
    val SideMaxWidth = 420.dp
    val PanelWidth = 360.dp
    /** …and the link card with an image, its picture beside its rows: never taller than the screen. */
    val LinkImageMaxWidth = 560.dp

    /** Floating card: side and bottom margins, corners. */
    val CardMargin = 10.dp
    val CardRadius = 28.dp
    val CardPadding = 20.dp

    /** Behind the link card, alone in the middle of a page of any colour: this much more of the scrim. */
    const val STILL_SCRIM = 1.5f

    // Rows, groups and tiles on a sheet (design 7k / 7l).
    val GroupRadius = SharedTokens.GroupRadius
    val RowHeight = 50.dp
    val RowTallHeight = 58.dp
    /** Over and under a row's or a tile's text once large text makes it taller than the heights here, which are minimums. */
    val TextRoom = SharedTokens.TextRoom
    val RowPadding = 12.dp
    val RowIconBox = 30.dp
    val RowIconRadius = 9.dp
    val RowGlyph = 18.dp
    val RowTitleSize = 16.sp
    val RowSubtitleSize = 12.sp
    val RowTrailingSize = 14.sp
    val Divider = SharedTokens.Hairline
    val TileHeight = 66.dp
    val TileRadius = 16.dp
    val TileGap = 8.dp
    val TileGlyph = 22.dp
    val TileLabelSize = 13.sp
    val TileLabelGap = 4.dp
    val NavRowHeight = 56.dp
    val NavFieldHeight = 44.dp
    val NavFieldTextSize = 16.sp
    val NavLockGlyph = 14.dp
    val HeaderHeight = 52.dp
    val HeaderTitleSize = 17.sp
    val CardTitleSize = 18.sp

    /** Long press on an image: its preview on top of the link menu. */
    val LinkImageHeight = 140.dp

    /** uBlock's own panel, pushed in the menu sheet. */
    val UBlockPanelHeight = 520.dp
    const val IMAGE_FADE_MS = 180
    val CardTextSize = 14.sp
}

/** What a page asks on the floating card (ui/menu/PagePrompts): <select>, pickers, dialogs. */
object PromptTokens {
    val TextGap = 6.dp
    val FieldRadius = 12.dp

    /** A long message scrolls past this; a long <select> list past ListMaxHeight. */
    val MessageMaxHeight = 220.dp
    val ListMaxHeight = 380.dp

    /** Options inside an <optgroup> sit this far in. */
    val GroupIndent = 28.dp

    /** A dialog this soon after the last one offers "Don't let this page show more dialogs". */
    const val MANY_DIALOGS_MS = 3000L

    // Tick boxes (multiple <select>, "Don't let this page show more dialogs").
    val Check = 22.dp
    val CheckRadius = 6.dp
    val CheckGlyph = 16.dp
    val CheckRowPadding = 8.dp

    /** A month tile of <input type=month>: width / height. */
    const val MONTH_ASPECT = 2f

    /** <input type=color>: the swatches offered before a typed hex value. */
    val Swatches = listOf(
        Color(0xFF000000), Color(0xFF8E8E93), Color(0xFFFFFFFF), Color(0xFFFF3B30), Color(0xFFFF9500), Color(0xFFFFCC00),
        Color(0xFF34C759), Color(0xFF00C7BE), Color(0xFF007AFF), Color(0xFF5856D6), Color(0xFFAF52DE), Color(0xFFFF2D55),
    )
    const val SWATCHES_PER_ROW = 6
    val SwatchRing = 3.dp
}

/** Settings and its pages (design 7n / 7o): full screen, rows straight on the base. */
object SettingsTokens {
    /** A full page's content in landscape: this wide at most, in the middle. */
    val ColumnMaxWidth = 560.dp
    /** Debug › Stack style: between a look's card and its caption. */
    val LabCardGap = 8.dp

    val Padding = 20.dp
    /** The page bar (back + compact title), one for every full page (docs/UI_SPEC.md "Page header"). */
    val TopBar = 56.dp
    val BackGlyph = 24.dp
    /** Compact title in the bar; ellipsized on one line. */
    val BarTitleSize = 22.sp
    /** Large title under the bar (settings pages); wraps to 2 lines, collapses into the bar on scroll. */
    val TitleSize = 34.sp
    const val TITLE_MAX_LINES = 2
    val TitleBottom = 12.dp
    /** The large title fades out over the first part of the collapse, the compact one in over the rest. */
    const val BAR_TITLE_FROM = 0.6f
    /** The large title starts fading only past this share of its height scrolled. */
    const val TITLE_FADE_FROM = 0.25f
    /** The bar's bottom hairline fades in over this much scroll once the title is gone. */
    val BarHairlineFade = 12.dp
    val SectionTop = 22.dp
    val SectionTitleSize = 13.sp
    val RowHeight = 54.dp
    val RowTallHeight = 62.dp
    /** As [SheetTokens.TextRoom]. */
    val TextRoom = SharedTokens.TextRoom

    /** A row's pressed highlight reaches this far past its text on both sides, rounded. */
    val RowInset = 12.dp
    val RowRadius = 14.dp
    val RowGlyph = 20.dp
    val RowGlyphGap = 14.dp
    val RowTitleSize = 16.sp
    val RowSubtitleSize = 12.sp
    val RowValueSize = 14.sp
    val Divider = SharedTokens.Hairline
    val CardRadius = 22.dp
    val CardPadding = 16.dp
    val Avatar = 44.dp
    val AvatarTextSize = 18.sp
    val SegmentHeight = 40.dp
    val SegmentRadius = 12.dp
    val SegmentInset = 3.dp
    val SegmentTextSize = 14.sp
    val SegmentShadow = 2.dp

    /** The segmented pill sliding to a new choice: lands without overshoot. */
    val SegmentSlide: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 700f)

    // Forms (Add a search engine).
    val FieldGap = 16.dp
    val FieldLabelGap = 6.dp

    /** The soft brand wash behind the top of the screen. */
    val WashHeight = 320.dp
    const val WASH_ALPHA_LIGHT = 0.12f
    const val WASH_ALPHA_DARK = 0.16f

    // About.
    val AppIcon = 104.dp
    val AppIconRadius = 26.dp
    val AppNameSize = 30.sp
    val VersionSize = 14.sp
    val FooterSize = 12.sp
    val ChipHeight = 30.dp
    val ChipPadding = 12.dp
    val ChipGap = 6.dp
    val ChipGlyph = 13.dp
    val ChipTextSize = 13.sp
    val ChipShadow = 1.dp
}

/** The bottom toast ("Opened in background · Switch", later "Closed · Undo"). */
object ToastTokens {
    val Margin = 12.dp
    val Gap = 10.dp
    val Height = 50.dp
    val Radius = 16.dp
    val PaddingH = 18.dp
    val TextSize = 15.sp
    val TallHeight = 60.dp
    val DetailSize = 12.sp
    const val DETAIL_ALPHA = 0.65f
    const val SHOW_MS = 3000L

    /** Swiped past this fraction of its width (or flung), a toast goes away. */
    const val SWIPE_FRACTION = 0.3f
    val SwipeFling = 800.dp // per second

    /** Slides up this far as it appears. */
    val Rise = 16.dp
}

/**
 * The update reminder's strip on the dock (ui/update/UpdateStrip.kt, BarTokens.StripHeight): its
 * edges line up with the address row's (back icon centre, the ⋯ / gear column).
 */
object UpdateStripTokens {
    val PaddingStart = 18.dp
    val PaddingEnd = 6.dp
    val Mark = 22.dp
    val MarkRadius = 6.dp
    val MarkGap = 10.dp
    val TextSize = 14.sp
    val ButtonPadding = 10.dp
    val CloseTouch = 40.dp
    val Close = 16.dp

    /** The gear's dot (AddressRow) and its gap from the glyph's top-right corner. */
    val Dot = 7.dp
    val DotOffset = 3.dp
}

/** Settings › Passwords: site icons on the list and a site's page. */
object PasswordTokens {
    /** The round + that adds one by hand, floating at the bottom right. */
    val AddButton = 56.dp
    val AddMargin = 20.dp
    val AddShadow = 6.dp
    /** The bare favicon in place of the key glyph (SettingsTokens.RowGlyph). */
    val Favicon = 20.dp
    /** Greyscale icons sit with the key glyphs: contrast scaled down around mid-grey. */
    const val GREY_CONTRAST = 0.8f
    /** Grey to colour once unlocked, and back when it locks. */
    const val COLOUR_MS = 220
    /** An opaque square icon keeps its square, with corners this share of its size. */
    const val TILE_RADIUS = 0.24f
}

/** The library pages' selection mode (ui/kit/Selection): header, check marks, the bottom action bar. */
object SelectionTokens {
    val BarHeight = 64.dp
    val BarRadius = 20.dp
    val BarInset = 4.dp
    val Glyph = 22.dp
    val LabelSize = 12.sp
    val LabelGap = 3.dp
    val Check = 22.dp
    val CheckGlyph = 14.dp
    val CheckRing = 1.5.dp
    val SelectAllPadH = 10.dp
    val SelectAllPadV = 8.dp
}

/** A library row's swipes (ui/kit/SwipeRow). */
object SwipeTokens {
    /** How far a side without an action gives before it springs back. */
    val Nudge = 36.dp
    /** Past this share of the row's width, the swipe acts on release. */
    const val COMMIT = 0.4f
    /**
     * dp/s: a fling this fast acts even when short (was 1 800 px/s, the same on the POCO's 2.75
     * density; now the same speed on every screen).
     */
    const val FLING_DP_PER_S = 655f
    const val OUT_MS = 160
    val Back: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 520f)
}

/** Translate page (⋯ menu) and the offer above the dock. */
object TranslateTokens {
    const val SWEEP_MS = 1100
    /** Where the sweep holds still when Remove animations is on: the segment sits in the middle. */
    const val STILL_SWEEP = 0.5f
    val Track = 4.dp
    val Close = 32.dp
    /** The offer leaves on its own after this long. */
    const val OFFER_MS = 20_000L
    /** "Always translate": Koan starts the translation itself if Gecko hasn't after this long. */
    const val AUTO_WAIT_MS = 1_500L
    /** A language list's Recent section. */
    const val RECENT = 3
}

/** The Downloads page (design 7i) and the in-progress ring in the address pill (7g). */
/**
 * Downloads' file type tiles (DESIGN_SYSTEM "File type tile"): flat, one colour per type, the
 * extension in bold. Same colours in both themes; every label is >= 4.5:1 on its fill.
 */
object FileTileTokens {
    val Pdf = Color(0xFFD93025)
    val Document = Color(0xFF1A6BD8)
    val Spreadsheet = Color(0xFF188038)
    val Slides = Color(0xFFC5500E)
    val Archive = Color(0xFFA15C00)
    val Audio = Color(0xFF7B3FE4)
    val Video = Color(0xFFC2185B)
    /** Android's own green, with its dark ink (white on it would be 1.8:1). */
    val Apk = Color(0xFF3DDC84)
    val ApkInk = Color(0xFF073042)
    val Text = Color(0xFF5F6368)
    val Label = Color.White

    /** Label size × the tile's side: up to 3 letters, and 4. */
    const val LABEL_3 = 0.28f
    const val LABEL_4 = 0.23f
    /** The document glyph of an unknown type × the tile's side. */
    const val GLYPH_FRACTION = 0.45f

    /** (fill, label) for [kind]; null = neutral (unknown, or a picture still loading). */
    fun colors(kind: dev.nerzouille.koan.ui.kit.FileKind): Pair<Color, Color>? = when (kind) {
        dev.nerzouille.koan.ui.kit.FileKind.Pdf -> Pdf to Label
        dev.nerzouille.koan.ui.kit.FileKind.Document -> Document to Label
        dev.nerzouille.koan.ui.kit.FileKind.Spreadsheet -> Spreadsheet to Label
        dev.nerzouille.koan.ui.kit.FileKind.Slides -> Slides to Label
        dev.nerzouille.koan.ui.kit.FileKind.Archive -> Archive to Label
        dev.nerzouille.koan.ui.kit.FileKind.Audio -> Audio to Label
        dev.nerzouille.koan.ui.kit.FileKind.Video -> Video to Label
        dev.nerzouille.koan.ui.kit.FileKind.Apk -> Apk to ApkInk
        dev.nerzouille.koan.ui.kit.FileKind.Text -> Text to Label
        dev.nerzouille.koan.ui.kit.FileKind.Image, dev.nerzouille.koan.ui.kit.FileKind.Unknown -> null
    }
}

object DownloadTokens {
    /** A finished download whose file was moved or deleted: its row, greyed. */
    const val MissingAlpha = 0.45f
    /** A private download's mask before its name. */
    val PrivateGlyph = 14.dp
    val PrivateGap = 6.dp
    val FileTile = 40.dp
    val FileTileRadius = 10.dp
    val FileGlyph = 18.dp
    val FileExtSize = 7.sp
    val RowGap = 12.dp
    val RowPaddingV = 12.dp
    val ProgressHeight = 4.dp
    val ProgressTop = 8.dp
    val RoundButton = 36.dp
    val ActionGap = 8.dp
    val GroupRadius = SharedTokens.GroupRadius
    val ChipHeight = 32.dp
    val ChipTextSize = 13.sp
    /** Between the Private pill and the folder chip (Private only). */
    val PillGap = 8.dp
    val BottomGap = 10.dp

    /** The ring in the address pill while something downloads. */
    val Ring = 18.dp
    val RingStroke = 2.dp
    /** A finished download: the ring fills, its check draws in, then it fades out (all of it). */
    const val DONE_MS = 1400
}

/** The search sheet above the address field (design 7a–7d). */
/** The dock's long-press popups (tab counter, back): small, just above the dock. */
object TabMenuTokens {
    val Radius = 16.dp
    val Shadow = 12.dp
    val Gap = 8.dp
    val RowHeight = 48.dp
    val RowPadding = 16.dp
    val Icon = 18.dp
    val IconGap = 12.dp
    val TextSize = 15.sp
    const val SCALE_FROM = 0.85f
    const val IN_MS = 160
    const val OUT_MS = 120

    /** The tab counter's menu is at least this wide (it grows to the left). */
    val MinWidth = 200.dp

    /** Back's history list: at most this wide, scrolls past [MAX_ROWS] (half a row peeks). */
    val MaxWidth = 300.dp
    const val MAX_ROWS = 6
}

/** The start page Koan comes back on after a while unused. */
object StartPageTokens {
    val SidePadding = 16.dp
    /** Between the essentials and the dock. */
    val BottomGap = 20.dp
    val TitleGap = 14.dp
    val SwipeDownToDismiss = 64.dp
    const val FADE_OUT_MS = 180
}

object SearchTokens {
    /** How far above its place the picker card starts as it comes in (PickerMorph). */
    val PickSlide = 16.dp

    /** The engine picker's morph, the whole way between two states (owner: 300–400 ms, no cut). */
    const val PICK_MS = 360

    /** The picker's height change. */
    const val PICK_HEIGHT_MS = 220

    /** "Open link you copied": a link copied this recently (owner, 2026-11-26), Android sure enough it's a link. */
    const val COPIED_LINK_MAX_AGE_MS = 3 * 60 * 1000L
    const val COPIED_LINK_MIN_CONFIDENCE = 0.5f
    const val COPIED_LINK_MAX_LENGTH = 2048
    val Margin = 10.dp
    val GroupRadius = SharedTokens.GroupRadius
    val LabelSize = 12.sp
    val RowHeight = 54.dp
    val RowPadding = 12.dp
    val Favicon = 26.dp
    val TitleSize = 15.sp
    val UrlSize = 12.sp
    val ChipHeight = 34.dp
    val ChipTextSize = 14.sp
    val ChipGap = 8.dp
    val ChipIcon = 14.dp
    /** A chosen chip (ui/kit/KoanChip.kt): the ring every Koan picker uses. */
    val ChipRing = 2.dp
    val TileHeight = 58.dp
    val PickerPadding = 16.dp
}

/** The search sheet's card stack (Claude Design "refined cards", 412 × 892 dp). */
object SearchCardTokens {
    /** The page behind, blurred (CSS sigma; owner's pick "B", 2026-12-04). */
    val BlurRadius = 32.dp

    val Radius = 20.dp
    val Gap = 8.dp
    val Side = 8.dp

    /**
     * New sheet: the field is this far above the keyboard, below the tray's top edge and from its
     * sides; also the "@" picker's inner gaps ([dev.nerzouille.koan.ui.search.FieldLayout]).
     */
    val FieldGap = 8.dp

    /** Between the stack and the field row. */
    val AboveField = 8.dp
    /** The stack never goes higher than the status bar plus this; beyond, it scrolls inside. */
    val StatusGap = 12.dp
    val Edge = 1.dp
    /** The page grab for the blurred backdrop: given up after this. */
    const val GRAB_TIMEOUT_MS = 300L
    // Shadows (y, blur): the card on the field, the others.
    val TopShadowY = 4.dp
    val TopShadowBlur = 14.dp
    val ShadowY = 2.dp
    val ShadowBlur = 8.dp

    // Top hit.
    val TopRow = 68.dp
    val TopIcon = 36.dp
    val TopTitle = 17.sp
    val TopTitleLine = 22.sp
    val TopSub = 13.sp
    val TopSubLine = 17.sp
    val EnterHint = 28.dp
    val EnterText = 12.sp
    val OpenPill = 32.dp
    val Padding = 16.dp
    val IconGap = 12.dp

    // Page rows.
    val ItemRow = 56.dp
    val Favicon = 24.dp
    val FaviconSlot = 28.dp
    val ItemTitle = 16.sp
    val ItemTitleLine = 21.sp
    val ItemSub = 13.sp
    val ItemSubLine = 17.sp
    val SpaceChip = 26.dp
    val DividerInset = 56.dp

    // Suggestions.
    val SuggestionRow = 48.dp
    val SuggestionGlyph = 18.dp
    val SuggestionText = 16.sp
    val SuggestionLine = 22.sp
    val FillButton = 44.dp
    val FillGlyph = 18.dp

    // Section headers.
    val Header = 32.dp
    val HeaderGlyph = 14.dp
    val HeaderGap = 6.dp
    val HeaderText = 12.sp
    val HeaderLine = 16.sp
    val HeaderTracking = 0.4.sp
    val CardEnd = 4.dp


    // Rows (SearchCardRows.kt): the top row's icon, the "Open" label, hints and chips.
    val TopIconRadius = 10.dp
    val TopGlyph = 22.dp
    val OpenPillPad = 14.dp
    val OpenText = 14.sp
    val HintRadius = 8.dp
    val HintPad = 8.dp
    val ChipGap = 8.dp
    val ChipPad = 10.dp
    val ChipIcon = 14.dp
    val ChipIconGap = 4.dp
    val FillEnd = 4.dp

    // The card stack (SearchCards.kt).
    val ShadowRoom = 20.dp
    val EdgeFade = 24.dp
    val PrivateNoticeEstimate = 72.dp
    const val CARD_FADE_IN_MS = 160
    const val CARD_FADE_OUT_MS = 120
}

object PullTokens {
    /**
     * Below the status bar's row, this far is still the status bar's: a pull starting there is left
     * to the system (a swipe down from the top edge opens the notifications).
     */
    val StatusStripMargin = 16.dp
    val Size = 40.dp
    val Arc = 20.dp
    val Stroke = 2.5.dp
    val Elevation = 4.dp

    /** Pulled this far (after resistance), a release reloads. */
    val Trigger = 72.dp
    val Max = 120.dp

    // The prototypes (PullLab): the page itself slides down with the finger.
    /**
     * How far the page can come down: this share of the window's height, the same as Arc's backdrop
     * below the status bar ([ARC_HEIGHT_FRACTION]), so the page never uncovers past it.
     */
    const val SLIDE_MAX_FRACTION = 0.35f
    /** 1 : 1 with the finger up to this share of the max, then a rubber band towards the max. */
    const val SLIDE_KNEE = 0.7f
    /** Pulled this far, a release reloads; the page then rests there while it reloads. */
    val SlideTrigger = 100.dp
    val SlideRest = SlideTrigger
    /** The page's way back up (no bounce). */
    val SlideBack: androidx.compose.animation.core.SpringSpec<Float> =
        androidx.compose.animation.core.spring(dampingRatio = 1f, stiffness = 260f)

    /**
     * The K: [KSize] square, white, centred across, fixed to the screen: its bottom [KGap] above the
     * trigger line, so the page covers it at first and uncovers all of it right at the trigger.
     */
    val KSize = 40.dp
    val KGap = 10.dp
    /** Pulled past the trigger, the K "locks": it pops to this scale and back. */
    const val K_LOCK_POP = 1.16f
    const val K_LOCK_UP_MS = 90
    val KLockBack: androidx.compose.animation.core.SpringSpec<Float> =
        androidx.compose.animation.core.spring(dampingRatio = Motion.TOY_DAMPING, stiffness = 700f)
    /**
     * The K's turn (PullSpin), one signal with the blobs' drift: let go, a flick of this speed that
     * slows down like a wheel (time constant K_DECAY_MS); while the page still loads, small pushes
     * every K_PUSH_MIN_MS…K_PUSH_MAX_MS (uneven, around the load line's shimmer, BarTokens.SHIMMER_MS),
     * each adding K_PUSH_MIN…K_PUSH_MAX °/s, never past K_PUSH_CAP.
     */
    const val K_FLICK_DEG_PER_S = 1800f
    const val K_DECAY_MS = 420f
    const val K_FIRST_PUSH_DELAY_MS = 500f
    const val K_PUSH_MIN_MS = 700f
    const val K_PUSH_MAX_MS = 1700f
    const val K_PUSH_MIN = 160f
    const val K_PUSH_MAX = 320f
    const val K_PUSH_CAP = 420f
    /**
     * Then upright: it coasts on to a full turn (PullSpin.upright), never longer than
     * K_UPRIGHT_MAX_MS; slower than K_UPRIGHT_SLOW °/s (or still, when a new pull takes it), it
     * goes to the nearest full turn in K_UPRIGHT_MS.
     */
    const val K_UPRIGHT_MAX_MS = 1600f
    const val K_UPRIGHT_SLOW = 120f
    const val K_UPRIGHT_MS = 260f

    /**
     * Arc's backdrop (Claude Design's "calm Arc fields", option C): opaque, fixed to the screen, from
     * its top (behind the status bar) to the status bar's height + [ARC_HEIGHT_FRACTION] of the
     * window. A linear gradient at [ARC_ANGLE_DEG]° (CSS angle: almost left → right, so pink, violet and blue all
     * show across the band at the refresh point), stops at
     * [ARC_STOPS], dithered. [ArcDarkBright]: the bright set for dark mode, if [ARC_DARK_BRIGHT].
     */
    const val ARC_HEIGHT_FRACTION = 0.35f
    const val ARC_ANGLE_DEG = 105f
    val ARC_STOPS = floatArrayOf(0f, 0.24f, 0.5f, 0.76f, 1f)
    // Claude Design's values, 10% less saturated (same hue and lightness, HSL).
    val ArcLight = listOf(Color(0xFFF25D9B), Color(0xFFD263C6), Color(0xFFB56DF4), Color(0xFF867CF4), Color(0xFF5487F1))
    val ArcDark = listOf(Color(0xFF8A3659), Color(0xFF783973), Color(0xFF6A3F90), Color(0xFF4E478D), Color(0xFF304E8A))
    val ArcDarkBright = ArcLight
    const val ARC_DARK_BRIGHT = false

    /**
     * The page as a card while pulled: top corners [CardRadius], and its shadows on that rounded
     * shape, light from above (y offset, blur as in CSS, colour), stronger than Claude Design's
     * neutral-background values so they read on the saturated backdrop. Dark adds a [CardHighlight] line
     * along its top edge, inside the corners. All of it grows over the first [CARD_IN] of the rest
     * height, nothing at rest.
     */
    val CardRadius = 28.dp
    const val CARD_IN = 0.5f
    class CardShadow(val y: androidx.compose.ui.unit.Dp, val blur: androidx.compose.ui.unit.Dp, val color: Color)
    // A contact line darkest right at the rounded edge, and a large, soft, light one around it.
    val CardShadowsLight = listOf(CardShadow((-1).dp, 4.dp, Color(0x40141428)), CardShadow((-10).dp, 44.dp, Color(0x4D141428)))
    val CardShadowsDark = listOf(CardShadow((-1).dp, 4.dp, Color(0x80000000)), CardShadow((-10).dp, 44.dp, Color(0x8C000000)))
    /** The depth cue: the page scales down to this from its top centre at the trigger (1 at rest). */
    const val CARD_SCALE = 0.98f
    /**
     * The backdrop behind the status bar fades in over the first [StatusFade] of the pull and out
     * over its last on the way back up (in step with the page, ~250ms of its slide), never a snap.
     */
    val StatusFade = 60.dp
    val CardHighlight = Color(0x14FFFFFF)
    val CardHighlightWidth = 1.dp

    /** The indicator moves this much of the finger's travel. */
    const val RESISTANCE = 0.5f

    /**
     * After the release (PullTiming): the band and the K stay at least [MIN_SPIN_MS] (the circle's
     * spinner too), then the page goes back up as soon as the page paints new content, shows an error
     * page, navigates or finishes loading; after [HAND_OFF_MS] it goes back up anyway and the address
     * bar's load line takes over.
     */
    const val MIN_SPIN_MS = 500L
    const val HAND_OFF_MS = 1500L

    /** How long a pull waits for the page's engine to say whether it keeps the touch. */
    const val PAGE_ANSWER_WAIT_MS = 120L
}

object HistoryTokens {
    val Favicon = 24.dp
    val SyncGlyph = 16.dp
    val Chevron = 18.dp

    /** The pages of an open group sit this far in, under the group's text. */
    val GroupIndent = 20.dp

    /** Rows loaded at most (newest first). */
    const val LIMIT = 3000

    /** Recently closed tabs shown before "Show all". */
    const val CLOSED_PREVIEW = 3
}

object PagerTokens {
    /** Drag past this fraction of the page width to commit to the next space. */
    const val COMMIT_FRACTION = 0.25f

    /** …or fling faster than this in the drag direction. */
    val FlingVelocity = 500.dp // per second
    val PageGap = 40.dp

    /** The incoming stack grows from 0.94. */
    const val INCOMING_SCALE = 0.06f

    /** A space's real page fading in over its ghost when it is composed on screen (after a landing). */
    const val PAGE_APPEAR_MS = 160
    const val RUBBER_BAND = 0.3f
}

/** Page screenshots (thumbs/ThumbnailStore). */
object ThumbTokens {
    // Width on disk and memory caches: DeviceProfile's MemoryTier (480 looked soft on a ~1000 px
    // wide focused card, so the top tier keeps 720).
    const val QUALITY = 80
    const val DISK_CAP_BYTES = 150L * 1024 * 1024

    /** Capture this long after a page finished loading (it settles: fonts, images, layout). */
    const val SETTLE_MS = 1500L

    /** Capture this long after a page's first paint (an early screenshot for the overview). */
    const val PAINT_SETTLE_MS = 800L

    /** Capture once the page has not scrolled for this long. */
    const val SCROLL_SETTLE_MS = 1000L

    /** Background captures of a tab are at least this far apart. */
    const val CAPTURE_MIN_INTERVAL_MS = 4000L

    /** Switching tabs waits at most this long for the outgoing page's screenshot. */
    const val LEAVE_CAPTURE_TIMEOUT_MS = 150L

    /** A card's real screenshot fades in over its placeholder. */
    const val FADE_MS = 140
}

/** Page view: the cover over the engine while a tab comes up, and the dock hiding on scroll. */
object PageTokens {
    /** Back closing a tab: the page shrinking and sliding away (ClosingPage), and the most its grab may wait. */
    const val CLOSE_MS = 380
    const val CLOSE_GRAB_MS = 150L

    /** The cover fades out once the live page has painted. */
    const val COVER_FADE_MS = 140

    /** Never cover a page longer than this, even if it never reports a paint. */
    const val COVER_MAX_MS = 2500L

    /** After a fullscreen video, how long the screen may take to turn back; it stays black meanwhile. */
    const val TURN_BACK_MAX_MS = 800L

    /** The dock always shows when the page is scrolled less than this from the top. */
    val DockNearTop = 48.dp

    /**
     * Status bar "Hide on scroll": display frames the page is held after the status bar toggles
     * (the engine's first frame at the page view's new size takes this long to show; measured on
     * the reference phone in 2026-10, the engine says nothing when it's drawn).
     */
    const val STATUS_SETTLE_FRAMES = 3

    /** Longest the page is held after the status bar toggles, whatever happens. */
    const val STATUS_SETTLE_MAX_MS = 250L

    /**
     * Hide on scroll: the page counts as still once it hasn't moved for this long; until then (a
     * fling going on after the finger lifted) the status bar doesn't change, except near the top.
     */
    const val STATUS_STILL_MS = 150L

    /**
     * Hide on scroll: a status bar change waits for the page to be still at most this long after it
     * became due (usually the finger lifting); chained flicks never let the page stop mid-page.
     */
    const val STATUS_MAX_WAIT_MS = 400L

    /**
     * A short page (ui/browser/PageFit.kt) is judged this often (ms), once its load has settled:
     * loaded and its height unchanged for PAGE_FIT_SETTLE_MS, and only with no finger down and the
     * page still for PAGE_FIT_STILL_MS.
     */
    const val PAGE_FIT_CHECK_MS = 200L
    const val PAGE_FIT_SETTLE_MS = 500L
    const val PAGE_FIT_STILL_MS = 300L

    /** Once short, a page turns long again only if it can scroll this much further than the threshold. */
    val ShortPageHysteresis = 40.dp

    /**
     * Scroll a dock at rest swallows before it starts to follow the page: down when shown, up when
     * hidden (GitHub #9). The
     * one number to tune on the phone (release build): 0 = the old behaviour, follows at once.
     */
    val DockDeadZone = 28.dp
}

/**
 * Motion pass (night 2026-12-09, toys 2026-12-19): every transition spring is critically damped
 * (dampingRatio 1), so nothing overshoots its target, the stack's landing included; stiffness
 * unchanged, so the durations stay as tuned. Only the small toys bounce, all with one damping,
 * [TOY_DAMPING] (koan-identity §1.5): the toggle knob, the K locking on pull to refresh, the
 * player's pops (play, seek glyph, glow, the track thickening) and the translate icon. The tour's
 * Welcome keeps its own pop and rise (TourTokens) until the owner decides.
 */
object Motion {
    /** The one bounce Koan allows, on small toys only (see above): a light overshoot, then still. */
    const val TOY_DAMPING = 0.75f

    /** Fades, three speeds (a popup in: [Fade], out: [FadeQuick]). */
    const val FADE_QUICK_MS = 120
    const val FADE_MS = 160
    const val FADE_SLOW_MS = 220
    val FadeQuick: TweenSpec<Float> = tween(FADE_QUICK_MS)
    val Fade: TweenSpec<Float> = tween(FADE_MS)
    val FadeSlow: TweenSpec<Float> = tween(FADE_SLOW_MS)

    /** A button pressed: it shrinks to [PRESS_SCALE] and springs back. */
    const val PRESS_SCALE = 0.92f
    val Press: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 700f)

    /**
     * Stack snap: exponential glide (prototype: 17% of the remaining distance per 60 Hz frame =
     * time constant ≈ 90 ms), frame-rate independent, until StackTokens.LAND_HANDOFF_SLOTS away.
     */
    const val STACK_SNAP_TAU_SECONDS = 0.09f

    /**
     * The stack landing on a card (the last LAND_HANDOFF_SLOTS of a glide or a fling): stiff, so
     * it is over in about 300 ms; damping StackTokens.LAND_DAMPING (1: it lands without overshoot).
     */
    const val STACK_LAND_STIFFNESS = 400f
    /** A card settling into its slot; also the link card resizing to its next content. */
    const val CARD_SLOT_STIFFNESS = 420f
    val CardSlot: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = CARD_SLOT_STIFFNESS)
    const val FLY_OFF_MS = 180
    val SwipeReturn: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 500f)
    val Lift: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 600f)
    val Drop: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 500f)
    const val PAGER_SETTLE_DAMPING = 1f
    const val PAGER_SETTLE_STIFFNESS = 300f
    val PagerSettle: SpringSpec<Float> = spring(dampingRatio = PAGER_SETTLE_DAMPING, stiffness = PAGER_SETTLE_STIFFNESS)

    val Drawer: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 420f)

    /** Page view: the swiped page sliding out, the neighbour tab sliding in (or back). */
    val TabSwipe: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 400f)

    /** Page view space scrub: the highlight springing to the space under the finger. */
    val ScrubHighlight: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 900f)

    /** Page view: the address pill crossfading to the space's name in space mode. */
    const val SPACE_MODE_FADE_MS = 140
    val FolderChevron: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 600f)

    /** A page pushed into a sheet sliding in, or popped. */
    val SheetPush: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 520f)

    /** The bottom toast rising in and sinking away. */
    val Toast: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 700f)

    /** Full-screen sheets (sign-in) sliding up and down. */
    val Sheet: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 380f)

    /** The page dimming behind the search sheet: the toast's spring. */
    val SearchScrim: SpringSpec<Float> = Toast

    /** Overview open/close; also drives the bar morph. */
    val Overview: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 600f)
    const val OVERVIEW_ZOOM = 0.04f

    /** Page ↔ overview with no card to fly to (a new tab…): the page shrinks to this scale. */
    const val HERO_FALLBACK_SCALE = 0.85f

    /** The dock settling shown/hidden after a page scroll lets go. */
    val DockSettle: SpringSpec<Float> = spring(dampingRatio = 1f, stiffness = 800f)

    /** Keep the high refresh rate this long after the last touch/key: longer than the longest fling (2.2 s). */
    const val REFRESH_BOOST_IDLE_MS = 3000L
}

/** The one text field of pages, forms and prompts (ui/kit/KoanField); the dock's address field is its own. */
object FieldTokens {
    /** Same as a button (ButtonTokens.Height), so a field and its button line up. */
    val Height = 50.dp
    val PaddingH = 18.dp
    val Glyph = 20.dp
    val GlyphGap = 12.dp
    val TextSize = 16.sp
    /** The ✕ that empties a search field. */
    val ClearTouch = 32.dp
    val ClearGlyph = 16.dp
}

/** Login prompts (ui/menu/LoginPrompts). */
object LoginTokens {
    /** The unselected account radio's ring. */
    val RadioRing = 2.dp
}

/** Private mode (OVERVIEW_PRIVATE.md §4–§7). Colours of the palettes are in [KoanPalette.Dusk] / [KoanPalette.Night]. */
object PrivateTokens {
    // §4.2 toggle
    val ToggleTouchWidth = 56.dp
    val ToggleTouchHeight = 48.dp
    val TrackWidth = 56.dp
    val TrackHeight = 32.dp
    val Knob = 26.dp
    val KnobOff = 3.dp
    val KnobOn = 27.dp
    val KnobShadow = 3.dp
    /** The knob's drawn shadow (0 / 1 / 3dp, black 25 %): two rings this much wider, this much lower. */
    val KnobShadowOuter = 1.5.dp
    val KnobShadowInner = 0.5.dp
    val KnobShadowY = 1.dp
    val KnobGlyph = 17.dp
    val TrackOffLight = Color(0xFF86868B)
    val TrackOffDark = Color(0xFF636366)
    val TrackOnLight = Color(0xFF4B3FD6)
    val TrackOnDark = Color(0xFF7B6CF0)
    val MaskOffLight = Color(0xFF6E6E73)
    val MaskOffDark = Color(0xFF636366)
    val MaskOnLight = Color(0xFF2E2399)
    val MaskOnDark = Color(0xFF3A2FB8)

    // §4.3 header chip
    val ChipHeight = 24.dp
    val ChipPadding = 10.dp
    val ChipText = 12.sp

    // §4.4 dock pill, §4.5 address
    val PillHeight = 36.dp
    val PillPaddingStart = 12.dp
    val PillPaddingEnd = 16.dp
    val PillGlyph = 20.dp
    val PillGap = 7.dp
    val PillText = 14.sp
    val AddressGlyph = 18.dp
    val AddressGap = 8.dp

    // §4.6 search notice
    val NoticeRadius = 18.dp
    val NoticePaddingV = 10.dp
    val NoticePaddingH = 14.dp
    val NoticeGlyph = 20.dp
    val NoticeGap = 10.dp
    val NoticeText = 13.sp
    val NoticeLine = 18.sp

    // §4.7 empty state
    val EmptyTop = 230.dp
    val EmptySide = 32.dp
    val EmptyIconBox = 64.dp
    val EmptyIconRadius = 20.dp
    val EmptyIcon = 36.dp
    val EmptyTitle = 18.sp
    val EmptyTitleLine = 24.sp
    val EmptyBody = 14.sp
    val EmptyBodyLine = 20.sp
    val EmptyFactLine = 21.sp
    val EmptyFactDot = 6.dp
    val EmptyFactDotTop = 8.dp
    val EmptyFactGap = 8.dp
    /** Landscape: the title and the facts side by side. */
    val WideEmptySide = 24.dp
    val WideEmptyGap = 24.dp
    /** The plus glyph in the empty state's "New private tab" button (a kit PrimaryButton, 50dp). */
    val EmptyButtonIcon = 20.dp
    val EmptyIconGap = 18.dp
    val EmptyTitleGap = 6.dp
    val EmptyFactsTop = 20.dp
    val EmptyFactTextGap = 10.dp
    val EmptyButtonTop = 24.dp
    /** The lock cover: between Unlock and Back to normal tabs. */
    val LockButtonGap = 12.dp

    // §5.2 atmosphere
    val GradientDusk = Color(0xFFAFA4E4)
    val GradientNight = Color(0xFF1F1A48)
    val GradientDuskLength = 480.dp
    val GradientNightLength = 420.dp
    /** The atmosphere's glows: violet (A, top left and centre) and purple (B, top right), night and dusk. */
    val GlowNightA = Color(0xFF7864FF)
    val GlowNightB = Color(0xFF9A6CFF)
    val GlowDuskA = Color(0xFF4B3BE0)
    val GlowDuskB = Color(0xFF8050E8)
    val GlowBand = 380.dp

    // §5.3 stars
    const val STARS = 56
    const val SPARKLES = 7
    val StarRadii = listOf(0.6f, 0.7f, 0.8f, 1.0f, 1.2f, 1.4f)
    val SparkleSizes = listOf(8f, 10f, 12f, 14f)
    val StarArea = 360.dp
    val StarFade = 380.dp
    val StarDuskA = Color(0xFF20166F)
    val StarDuskB = Color(0xFF4A22B0)
    val StarNightA = Color(0xFFFFFFFF)
    val StarNightB = Color(0xFFD6CEFF)
    const val STAR_ALPHA_DUSK = 0.72f
    const val STAR_ALPHA_NIGHT = 0.58f
    const val SPARKLE_ALPHA_DUSK = 0.82f
    const val SPARKLE_ALPHA_NIGHT = 0.66f
    val StarMargin = 6.dp
    val DockMargin = 10.dp

    // §6 transition: the space pager's slide (owner, 2026-11-11), not the mist of the spec.
    /** Animations off: a crossfade this long, no slide, no twinkle. */
    const val REDUCED_MS = 150

    /** The dock's texts dip out and back in around this point of the slide (0…1). */
    const val LABELS_AT = 0.35f

    /** Stars appear right to left: the rightmost after FROM, the leftmost SPREAD later, each over IN. */
    const val STARS_FROM_MS = 140
    const val STARS_SPREAD_MS = 700
    const val STAR_IN_MS = 480

    /** The incoming background's soft leading edge. */
    val EdgeSoftness = 72.dp

    /** A cold card (no private tab yet) fades in this long once the last one closed. */
    const val EMPTY_FADE_MS = 160
}

/**
 * The stack's shadows: Cast (shipped) and beta.1's Before, picked in Settings › Debug › Stack style
 * ([dev.nerzouille.koan.ui.overview.StackLab]).
 */
object StackShadowTokens {
    // beta.1's key shadow (Before).
    const val KEY_SHADOW_STEP = 0.1f
    const val KEY_SHADOW_MIN = 0.6f

    // beta.1's contact shadow (Before).
    val ContactLight = Color(0x2E1C1C30)
    val ContactDark = Color(0xA6000000)
    val ContactLengthLight = 16.dp
    val ContactLengthDark = 18.dp
    const val CONTACT_MAX_FRACTION = 0.35f

    /** Cast's shadows are their design values × this (owner, 2026-11-26). */
    const val CAST_STRENGTH = 0.45f

    /** The shadows' ink in light: a blue-black. */
    val Ink = Color(0xFF1C1C30)

    // Cast: a soft shadow all around each card (0/10/30/+2), on the card behind and the background…
    val CastAroundLight = Ink.copy(alpha = 0.30f * CAST_STRENGTH)
    val CastAroundDark = Color.Black.copy(alpha = 0.80f * CAST_STRENGTH)
    val CastBlur = 30.dp
    val CastY = 10.dp
    val CastSpread = 2.dp

    // …and a contact shadow rising from its top edge onto the card behind.
    val CastContactLight = Ink.copy(alpha = 0.30f * CAST_STRENGTH)
    val CastContactDark = Color.Black.copy(alpha = 0.85f * CAST_STRENGTH)
    val CastContactLength = 30.dp
    const val CAST_CONTACT_MAX_FRACTION = 0.7f

    // Cast's thickness (tuned at strength 1.00): a band this tall, just above each card's top edge.
    val Thickness = 1.5.dp
    val ThicknessLight = Ink.copy(alpha = 0.18f)
    val ThicknessDark = Color.Black.copy(alpha = 0.70f)

    // Cast's surface light on the headers (tuned at strength 0.67): lighter at the top, darker at the bottom.
    val SurfaceTopLight = Color.White.copy(alpha = 0.08f)
    val SurfaceBottomLight = Ink.copy(alpha = 0.04f)
    val SurfaceTopDark = Color.White.copy(alpha = 0.04f)
    val SurfaceBottomDark = Color.Black.copy(alpha = 0.107f)
}
