# Koan landscape sidebar: developer handoff

Dec 18, 2026 · @Nerzouille

## Scope

On phones in landscape, Koan swaps the dock for a full-height tab sidebar on the left (or the right, for left-handed use). Everything in it reuses existing Koan components and tokens; only the values marked **NEW** below are new. The design source is the Koan · Landscape canvas (private), which has nine boards in light and dark, and was approved on 18 Dec 2026.

Names in `code` are tokens and values from the Koan design system (`ui/theme/Tokens.kt`). Values are in dp; type is in sp.

## Spec

One row per element, from the screen edge inward and top to bottom. Measurements are for the left-hand layout; the right-hand layout mirrors them.

| Element | Reuses | Measurements (dp) | Colour (light / dark tokens) |
| --- | --- | --- | --- |
| Sidebar panel | Dock surface, page-view corners (0) | Full height, straight edges. **NEW** width: collapsed 66 (12 + 48 + 6), expanded 272 | `Dock` |
| Edge inset | Dock address row side padding (6) on the page side | **NEW** 12 on the screen-edge side, so no touch target sits in the back-gesture zone | — |
| Shadow onto the page | `DockShadow` gradient, `len-dock-shadow` | 28 wide, cast sideways (not upward). No hairline between sidebar and page | `DockShadow` |
| Page | GeckoView, as in portrait | Fills the rest edge to edge, no card, no corners | Page’s own |
| Top tools row | Dock address row spacing | 6 above and below, 2 between items. Collapsed: column. Expanded: row | — |
| Address pill (expanded) | Dock address pill | 50 tall, fully rounded, 18 text padding, host 17sp Medium, centred, 1 line | `BarField`, text `TextPrimary` |
| Search button (collapsed) | Dock address pill, folded | **NEW** 48 circle, search glyph 18 | `BarField`, glyph `FieldHint` |
| ⋯ More | Dock bar button | 48 target, 24 glyph | `Icon` |
| Hairlines (3) | SettingsRow divider | 1, full panel width: under the tools, above the space row, between pinned tabs and tabs (5 above and below) | `CardBorder` |
| Essentials (expanded only) | SpaceDrawer essentials grid | 4 columns, 52 tiles, 14 corners, favicon 26, 8 column gap, 10 row gap, 10 below | `Glass` |
| Favicon tile | StartPage Continue tile | 40 square, 10 corners, favicon 24, 4 from the row’s start | `Base`; dark favicons on `IconBacking` (dark theme) |
| Tab and pinned rows | SpaceDrawer pinned row height | 48 tall, fully rounded, tile + 12 + title 15sp, 1 line with ellipsis, 2 between rows, 6 list padding top and bottom | Title `TextPrimary` |
| Current tab | Dock address pill fill (the dock’s “this page”) | Whole row, fully rounded. Title Medium. ✕ 14 glyph in a 44 target, expanded only | `BarField`, ✕ `CloseIcon` |
| Pinned marker | SpaceDrawer pin | 16 glyph, trailing, expanded only | `TextSecondary` |
| New tab row | Tab row | Plus glyph 22 in the tile, label 15sp | `Icon`, label `TextSecondary` |
| Space row (expanded only) | SpaceSwitcher | Row 60. Inactive items 44, icon 20 at 0.7 alpha. Active pill 36 tall, 18 corners, name 14sp SemiBold | Pill `accent` @ 0.14 / 0.18, name in the accent’s ink |
| Space row fade | — | **NEW** mask: 10 at the start, 32 towards the collapse button | — |
| Collapse button | Dock bar button, Back glyph (mirrored when it points out) | 48 target, 24 glyph, pinned at the end of the space row on the page side; alone in a 60 row when collapsed | `Icon` |
| Command bar panel | Dock surface | **NEW** full width, from the top to the keyboard; field row 62 (6 above and below), hairline under it | `Dock`, hairline `CardBorder` |
| Command bar field | Dock editing pill | 50 tall, 12 from the screen sides, ring 1.5, glyph 18 + 10, 17sp Normal, ✕ 48 | `BarField`, ring `FocusRing`, glyph `FieldHint` |
| Search results | SearchSheet groups and hit rows | Groups 18 corners, 8 apart; label row 12 / 12 / 4; hit rows 54, favicon 26; dividers inset 50. **NEW** two columns, 8 gap, 10 side padding | Groups `Card` + 1dp `CardBorder` on `Base`; labels `TextSecondary` |
| Long-press preview card | TabCard (header, tint, border, shadow) | **NEW** 300 × 204, 20 corners (28 × 0.7). Header 44, favicon 22, title 15sp Medium | `Card` + 8% favicon tint, header `CardStrip`, `CardBorder`, shadow `CardShadowColor` |
| Dim behind the preview | Drawer scrim | Over the page only; the sidebar stays undimmed | `DrawerScrim` |

One exception to flag: the dock itself never has a hairline. The sidebar does, because it stacks three zones vertically and the hairlines keep the space icons from reading as controls.

## Behaviour

- **When it applies.** On phones in landscape (compact window height, under 480dp), the sidebar replaces the dock. Portrait keeps the dock. **NEW** setting: “Sidebar side”, Left (default) or Right, mirrors everything.
- **Tablets and foldables (recommendation, not designed yet).** Follow the window size class, not the device. At 600dp wide or more, use the sidebar in both orientations: collapsed by default at 600–840dp, expanded at 840dp and above. A foldable switches live between the phone rule (folded) and the tablet rule (unfolded), keeping the current tab and its scroll position.
- **Expand and collapse.** The chevron toggles between 66 and 272dp with `spring-Overview` (1.0 / 600), the dock’s bar morph; the prototype approximates it with 240ms and `cubic-bezier(0.2, 0, 0, 1)`. The panel’s width, the page’s leading edge and the shadow move together. Titles are clipped by the panel, not faded. The Essentials, pin markers, ✕ and space row crossfade in over 140ms, like the dock’s space mode. Resize GeckoView once at the end of the motion and translate it while the motion runs, so the page doesn’t reflow every frame. The last state is remembered; the default is collapsed.
- **What scrolls.** The top tools row, the space row and the collapse button stay fixed. Everything between the two outer hairlines scrolls vertically as one list: Essentials, pinned tabs, hairline, New tab, tabs (newest first). The list has no horizontal gesture of any kind, because the edge side belongs to Android’s back gesture.
- **Switching spaces.** Expanded only. Tap a space, or scrub along the space row: the highlight moves one space per 36dp of finger travel (within the dock’s fitted 24–90dp), with `spring-ScrubHighlight` (0.85 / 900) and a `CLOCK_TICK` per step, and releasing switches. The row keeps the highlighted space centred, clamped at both ends. Collapsed, there is no gesture: expand the sidebar to switch spaces.
- **Long-press preview.** On any tab or pinned row, at the system long-press timeout, with a `LONG_PRESS` haptic. The card appears on the page side, 16dp from the sidebar, its top 70dp above the row’s top, clamped 12dp from the screen edges. It shows the tab’s screenshot, or the TabCard placeholder (favicon 64, domain) when there is none. The page dims with `DrawerScrim`; the sidebar does not. Releasing the finger keeps it open. Tapping anywhere, the back gesture or scrolling the list dismisses it. The card has no actions in this version.
- **Opening the command bar.** Tap the address pill (expanded) or the search button (collapsed). The field moves from the pill’s bounds to 12dp from both screen sides, 6dp from the top, 50dp tall. Its top edge doesn’t move, so expanded it only widens and collapsed it grows out of the circle. Over the same motion, `spring-Overview` again: the panel fades in during the first 20% while widening from the sidebar to the full screen, results fade in after 45% and rise 14dp, and the keyboard opens. ✕, back or submitting reverses it.

## Edge cases

- **No tabs.** The list keeps the space’s Essentials and pinned tabs (when it has them) and the New tab row. The page area shows the start page. The expanded pill reads “Search or type URL” in `FieldHint`, as the dock does in the overview.
- **Very long title.** One line with an ellipsis at the end, in rows and in the preview card’s header; no marquee. The pill shows the host only, also ellipsised. Collapsed rows show no title at all, so long-press is how you read one there.
- **Private mode.** Open question: the design system documents no private-mode look. Whatever portrait applies to the dock’s `Dock` surface and pill should apply to the sidebar’s panel and pill in the same way.
- **A single space.** Hide the space row. The collapse button sits alone in its 60dp row, as in collapsed mode, and the hairline above it stays. No scrub.
- **Keyboard open in a page.** The sidebar stays full height and the keyboard covers its bottom part; only the page’s viewport shrinks. Nothing in the sidebar reflows.
- **Keyboard open in the command bar.** The panel ends at the keyboard’s top edge, so results get what’s left: about 162dp on a 403dp-tall phone with a 178dp keyboard. With a taller keyboard (a suggestion strip, a larger font), the results area keeps at least one label row and one 54dp hit row, and scrolls.
