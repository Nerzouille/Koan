# Design drift report: v0.4.0 design system → dev (2026-12-18)

**Baseline:** the design system as documented for v0.4.0: code at `32b19f2` (dev, 2026-11-09), first
`docs/DESIGN_SYSTEM.md` at `c5d08c7`, and the Claude Design artifact "Koan design system" synced from it.
**Compared with:** `dev` at `20c0b61` (452 commits later).
**Checked against:** the Koan identity rules (koan-identity §1–5), its open decisions (§6), and the
owner's taste notes for the calls that are a matter of taste.

This report changes no code. Paths are under `app/src/main/java/dev/nerzouille/koan/ui/` unless
another path is given. Line numbers are on `dev`. "Lab" means dev/staging-only code (the Settings ›
Debug switcher, files named `*Lab*`).

## Contents

1. [Summary](#1-summary)
2. [Token changes](#2-token-changes)
3. [Component changes](#3-component-changes)
4. [Motion and haptics changes](#4-motion-and-haptics-changes)
5. [Open decisions (§6): what is fixed](#5-open-decisions-6-what-is-fixed)
6. [Code that breaks a §1–5 rule](#6-code-that-breaks-a-15-rule)
7. [Docs and showcase out of date](#7-docs-and-showcase-out-of-date)
8. [Taste calls for the owner](#8-taste-calls-for-the-owner)
9. [Vibe check](#9-vibe-check)

---

## 1. Summary

- **Tokens:** 13 new token objects, two new palettes (private mode's Dusk and Night), the contrast
  fixes from the design audit, and **dark Base is now `#121214`** (was `#1C1C1E`). The identity file
  still says `#1C1C1E`.
- **Motion:** every transition spring went to damping 1.0 (`f0bfbf6`, 2026-12-09), toy springs
  included. Since then a few springs with overshoot have come back: stack landing 0.8, the translate
  icon 0.6, the pull K 0.5, and the player.
- **Components:** a real kit now exists: `KoanButton`/`CardChoices`, `KoanField`, `PageBar`/`CollapsingBar`,
  `LibraryRow`, `SwipeRow`, `Selection`, `CardHeader`, `KoanIconButton`, `KoanDivider`, `DragHandle`.
  Also new: the search sheet cards, the update strip, translate, private mode, the video player, the
  QR scanner look.
- **§6 open decisions:** 3 fixed (contrast, one page header, error pages), 4 partly done (font: Typography
  exists but no bundled face; gradient rule; fields/rows; motion consistency), 2 still open (scales,
  dark toast).
- **Rule breaks:** the brand gradient is the main drift (find bar ring, update dot, toast outline,
  translate sweep, the wash on Passwords). Next come top-anchored page actions, a K that gets squashed
  in What's new, two exclamation marks in the tour, and a load-line shimmer that ignores Remove
  animations.

---

## 2. Token changes

Source: `ui/theme/Tokens.kt` (1218 → 2001 lines), `Theme.kt`, new `Type.kt`. `Brand.kt` is unchanged.

### 2.1 Palette (`KoanPalette`)

| Token | Light: v0.4.0 → now | Dark: v0.4.0 → now | Commit |
|---|---|---|---|
| **Base** | `#F5F5F7` = | **`#1C1C1E` → `#121214`** | `046922e` (11-11) |
| Dock | `#FFFFFF` = | `#252527` → `#232326` | `046922e` |
| DockShadow | = | Black 35% → `#73000000` (45%) | `046922e` |
| TextSecondary | `#6E6E73` → `#66666B` (≥ 4.5:1 on Glass) | = | `64111cb` (11-10) |
| Destructive | `#E5342B` → `#C42A20` | `#FF5A50` → `#FF8077` | `64111cb` |
| ToggleOff | `#E5E5EA` → `#848489` | `#3A3A3C` → `#8E8E93` | `64111cb` |
| FieldHint | `#8E8E93` → `#66666B` | = | `64111cb` |
| Attention | `#C0841A` → `#8A5C00` | = (`#E8B45A`) | `64111cb` |
| CardElevation | 8 → 12 dp | 20 dp = | stack work |
| CardShadowColor | `#1E1E3C` 50% → `#241C1C30` | Black → `#99000000` | stack work |

**Removed:** `DimToBase`, `ContactShadow`, `ContactShadowLength` (the contact shadow is gone, see §3).

**Added:**
- `FindCurrent` / `FindCurrentText` / `FindMatch` / `FindMatchText`: find-in-page colours set in
  Gecko. Current match `#1554CB`, no longer Brand Blue.
- `CardHairline` (1 dp line over the depth dim), `CardRim` (dark only: top inner light line),
  `DimColor` (what back cards fade to, replacing `DimToBase`).
- `SyncDot`: the overview's "sync failed" dot. Amber, `#C0841A` light / `#E8B45A` dark.
- `PrivateAccent` / `PrivatePill` / `PrivateInk`: only set in the private palettes.
- `SearchCards: SearchCardColors`: card, edge, blur/flat scrim, label, ring and shadows for the new
  search sheet.
- **Two new palettes:** `Dusk` (private, light: lavender base `#DEDAF0`, white cards, ink `#17142E`,
  accent `#4B3FD6`) and `Night` (private, dark: base `#110F24`, cards `#1E1C38`, accent `#9C8CFF`).
  Applied by `KoanPrivateTheme`. `KoanNormalTheme` restores the normal palette in Settings, History and
  Downloads.

### 2.2 Typography

- New `Type.kt`: `KoanTypography` (body 16 sp with an em line height of 1.33, centred, no trimming),
  set on `MaterialTheme`.
- `KoanType.headline / title / largeTitle`: line height and tracking per size class (−0.006 / −0.012 /
  −0.016 em).
- Still the system font (no `res/font`, no `FontFamily`).

### 2.3 Token objects

**New objects:**
- `SharedTokens`: `Hairline` 1 dp, `GroupRadius` 18 dp. Sheet, Search, Download, Settings, Card and
  Tour now point at them.
- `FieldTokens`: 50 dp field, padding 18, glyph 20.
- `LoginTokens`: radio ring 2 dp.
- `SelectionTokens`: 64 dp bar, radius 20.
- `SwipeTokens`: nudge 36 dp, commit 0.4, `Back` 1/520.
- `TranslateTokens`.
- `FileTileTokens`: 9 file-type colours, PDF red, APK green and so on. **Content colour, not chrome.**
- `UpdateStripTokens`.
- `PasswordTokens`: add button 56 dp, greyscale favicons.
- `SearchCardTokens`: 47 values. Card radius 20, gap 8, rows 56/48, blur 32 dp.
- `PrivateTokens`: 78 values. Toggle, pill, notice, empty state, sky gradient, stars and sparkles.
- `PlayerTokens`: in `player/PlayerTokens.kt`.

**Changed objects:**
- **CardTokens:**
  - Header padding 14 → 12, favicon 22 → 24, title 15 → 14.5 sp.
  - New `TitleLine` 18 sp, `HostSize` 11.5 sp, `HostLine` 14 sp (two-line header).
  - Removed `CONTACT_SHADOW_MAX_FRACTION`.
- **SettingsTokens:**
  - New `BarTitleSize` 22 sp, `BackGlyph` 24, the collapse thresholds, `BarHairlineFade`.
  - Removed `FieldHeight` 48 and `FieldRadius` 14 (now `FieldTokens`).
  - `WASH_ALPHA_DARK` 0.14 → 0.16.
- **BarTokens:**
  - New translate icon (18 dp, 28 dp active disc).
  - New `SearchMorph`, `SearchMorphStep` 24 dp, `StripHeight` 44 dp.
  - Removed `HandleTop`.
- **SearchFieldTokens:** chip `@yt` (28 dp).
- **SearchTokens:** copied-link rules.
- **ButtonTokens:** `ChoiceGap` 10.
- **TabMenuTokens:** row height 44 → 48.
- **DownloadTokens:**
  - Removed `ActionHeight`, `SearchHeight`.
  - New private glyph, `DONE_MS` 1400, `MissingAlpha`.
- **DrawerTokens:** `PAGE_HEIGHT`, `FULL_MAX_FRACTION` 0.75. Removed the "More" text tokens.
- **StackTokens:** `RUBBER_BAND` 0.45 → 0.55, plus `LAND_*` and `RUBBER_LIMIT_*`.
- **PullTokens:** about 40 new values for the "Arc" pull-to-refresh: the K, the spin, an arc of 5 colours.
- **PageTokens:** page close and the status/page-fit timings.
- **TourTokens:** hero sizes.
- **OverviewTokens:** `SyncDotGap`, `HeaderPaddingEnd`.
- **Motion:** see §4.

---

## 3. Component changes

Main commits: `64111cb` (design audit), `046922e` (private mode, card separation, two-line headers),
`76cd8ff` / `b3d131c` / `49450e2` (new search sheet, tray, picker morph).

### 3.1 New

**Kit (`ui/kit/`):**
- `KoanButton` + `ButtonKind {Primary, Secondary, Destructive, Quiet}`: every button, 50 dp pill
  (`Buttons.kt:34`).
- `CardChoices`: Cancel and the action side by side; the rule is "no text-only Cancel" (`:112`).
- `CardCancel` (`:132`).
- `KoanField` / `KoanFieldFrame`: the one form field, 50 dp Glass pill with ✕ (`KoanField.kt:50,87`).
- `PageBar` (fixed 56 dp) and `CollapsingBar` (large title collapsing into the bar):
  `PageHeader.kt:36,78`.
- `LibraryRowFrame` / `FaviconTile` / row title and subtitle: from History, now shared
  (`LibraryRow.kt`).
- `SwipeRow`: right to left = red delete, left to right = grey hide (`SwipeRow.kt:51`).
- Selection mode: `SelectionHeader`, `SelectionDayHeader`, `SelectionBar`, `SelectionCheck`
  (`Selection.kt`).
- `CardHeader` + `CardIconTile` (`CardHeader.kt`), `KoanIconButton`, `KoanDivider`, `DragHandle`,
  `FileTypeTile`, `FileGlyph`.
- `SiteIcon`: greyscale favicon that crossfades to colour, used by Passwords.
- `brandWash`, `EmptyLine`, `TextLink`, `RowTexts`.

**Sheets and settings:** `MenuIconTile` (30 dp), `SheetToggleRow`, `SettingsToggleRow`.

**Dock and search:**
- Update strip: a 44 dp line grows on top of the dock (`update/UpdateStrip.kt`). It also adds a dot
  on the gear.
- Search tray (`bar/TrayPaths.kt`, `search/FieldLayout.kt`).
- Address pill parts: `TranslateIcon`, `RowEnd`, `ShortcutChip`, `MaskedText`.
- New search sheet "refined cards": `CardStack` / `StackCardBox`, `TopHitRow`, `ItemRow`,
  `SuggestionRow`, `SectionHeader`, `SearchPicker` (PickerMorph), `SearchBackdrop`, `CopiedLinkRow`.

**Menus:**
- `TranslatePage` (language picker, `Working` sweep, `TranslateOffer`).
- `DuplicateDownloadPrompt`, `AppLinkPrompt`.
- BrowserMenu `OpenInAppRow` and `ProtectionsRow`.

**Overview:** `CardEdge` (hairline + dark rim), `SpaceTitle`, `cardTitle()` (drops a repeated
" - Site" suffix), `PrivateEmpty`.

**Private mode (`ui/privacy/`):** `PrivateToggle`, `NotSavedChip`, `PrivateTitle`, `PrivateDockPill`,
`PrivateSearchNotice`, `PrivateEmptyState`, `PrivateLockCover`, `PrivateAtmosphere` (sky gradient,
glows, stars).

**Other:**
- `ScanLook` + `aimBrackets` (`QrScanner` moved from `signin/` to `scan/`).
- Downloads `PrivatePill` / `PrivateMark`, `DoneRowDetail`.
- **KoanIcons:**
  - Added: FillIn, Edit, Translate, Private, Image, Install, plus 17 player icons.
  - Removed: `Book`.
  - New `ZiaIcons` (Tabler icons for Zia-mod spaces); `ZenIcon` falls back to the closest name.
- **Video player** (`ui/player/`, about 20 files): always dark, with its own `PlayerTokens`. Spec in
  `docs/VIDEO_PLAYER.md`.

### 3.2 Changed

- **Card buttons:** a full-width Primary over a text-only "Not now"/"Cancel" became `CardChoices` side
  by side. This applies to Confirm, the login cards, Clear data, the download prompt and two-button
  page prompts. `DestructiveButton` Medium → SemiBold.
- **Permission / download prompts:** inline header → `CardHeader` + `CardIconTile`.
- **Login radio:** the unselected `GroupedRow` fill (invisible) became a 2 dp `ToggleOff` ring.
- **Titles:** cards, sheets, FirstRun and the empty space use `KoanType.headline/title` instead of a
  raw font weight.
- **ListPage:**
  - Header → `PageBar`.
  - Search → `KoanField`.
  - "Clear" → `DestructiveButton`.
  - Selection header and bar slots added.
- **SettingsPageFrame:** the title that scrolled away became a required `largeTitle` that collapses
  into `CollapsingBar`.
- **SettingsRow:** `leading` slot, long press and a selection wash.
- **SheetRow / SheetHeader / SheetDivider:** same look, rebuilt on the kit.
- **TabMenu:**
  - "New tab" → "New page".
  - The bare glyph became a `MenuIconTile`.
  - Rows 44 → 48 dp.
- **BrowserMenu:**
  - Rows regrouped as page / lists / bottom.
  - The Reader row is hidden when unavailable.
  - Desktop is now a toggle row.
  - The uBlock card became a row.
- **SiteSettings:** a custom pill → `DestructiveButton`; permission rows → toggle rows.
- **LinkMenu:** a video group, "Play video", "Copy link text", and a waiting subtitle on "Save image".
- **Page prompt field:** a `BarField` box with 14 dp corners → `KoanFieldFrame`.
- **Address pill:**
  - The download ring fills and shows a ✓.
  - The pill morphs into the search field.
  - **The find bar has the full gradient ring** (see §6).
  - The tab counter and ⋯ step aside.
- **KoanBar:**
  - Dock height cap.
  - Private colour crossfade.
  - Tray mode.
  - The load line gets its own layer.
- **TabCard:**
  - The header has two lines: title SemiBold, host `TextSecondary` 11.5 sp.
  - ✕ has its own touch box.
  - The dim is a layer over `DimColor`.
  - `CardBorder` → `CardHairline`.
- **Favicon:** the 22-host "known" table is gone, leaving one letter at 0.55×.
- **SpaceHeader:**
  - `SpaceTitle` and the private toggle.
  - Sync: the spinner is removed; only the amber `SyncDot` remains.
- **Downloads:**
  - The row no longer expands into Open/Share/Delete: now a tap, a swipe and selection.
  - `FileTypeTile` with thumbnails.
  - Moved files are greyed.
- **History:** rows on `LibraryRowFrame` + `SwipeRow` + selection.
- **Toast:**
  - Same card (`ToastCard`).
  - New: `undoToast`.
  - New: "moment" toasts with a brand outline.

### 3.3 Removed

- `overview/ContactShadow.kt`: replaced by `LabShadows` (`StackLabShadows.kt`). The KDoc at
  `TabCard.kt:94` still names `ContactShadow`.
- Private copies folded into the kit: PermissionPrompt's `CardButton`, PagePrompts'
  `SecondaryButton`, `SheetHandle`, History's `SwipeToRemove` / `RowFrame` / `FaviconTile`, Downloads'
  `Action`, `UBlockCard`.

### 3.4 Lab only (not shipped in release)

- `StackLab` / `StackStylePage` / `StackLandingSlider`, `SearchLab` + `SearchSheetOld.kt` + `LabChip`,
  `PullLab`, `StatusLab`.
- **Watch:**
  - `LabTokens` and `LabShadows` (in `StackLab*.kt`, with raw `Color(0x…)`) are the **shipping** card
    surface and shadows.
    Done 2026-12-19 (night): `LabTokens` moved to `Tokens.kt` as `StackShadowTokens`.
  - `StackLab.available` is also true on staging builds.

---

## 4. Motion and haptics changes

### 4.1 Springs and timings

Commit `f0bfbf6` (2026-12-09), "no overshoot, every transition spring critically damped":

| Spec | v0.4.0 | now |
|---|---|---|
| `ToggleTokens.Spring` | 0.72 / 520 | **1** / 520 |
| `Motion.CardSlot` | 0.8 / 420 | 1 / 420 |
| `Motion.SwipeReturn` | 0.75 / 500 | 1 / 500 |
| `Motion.Lift` | 0.7 / 600 | 1 / 600 |
| `Motion.Drop` | 0.8 / 500 | 1 / 500 |
| `Motion.PagerSettle` | 0.86 / 300 | 1 / 300 |
| `Motion.Drawer` | 0.9 / 420 | 1 / 420 |
| `Motion.TabSwipe` | 0.9 / 400 | 1 / 400 |
| `Motion.ScrubHighlight` | 0.85 / 900 | 1 / 900 |
| `Motion.FolderChevron` | 0.85 / 600 | 1 / 600 |
| `Motion.SearchScrim` | 1 / 700 | alias of `Motion.Toast` (same value) |

**New:**
- Fades: `Motion.FadeQuick / Fade / FadeSlow` = tweens of 120 / 160 / 220 ms.
- Press: `Motion.Press` 1 / 700 with `PRESS_SCALE` 0.92.
- **Stack:**
  - Landing `STACK_LAND_STIFFNESS` 400 with `StackTokens.LAND_DAMPING` **0.8** (`175ac81`, the same
    day as the 1.0 pass), handed over at 0.25 slot.
  - Rubber limits 0.3 / 0.4.
  - Exponential snap glide, τ 90 ms.
- **Bar:** `TranslateIn` **0.6** / 500 (out: 140 ms); `SearchMorph` 1 / 420.
- **Pull "Arc":**
  - `SlideBack` 1 / 260.
  - K lock: pop to 1.16 in 90 ms, then `KLockBack` **0.5** / 700.
  - K spin: wheel-like decay; `MIN_SPIN_MS` 600 → 500, `START_TIMEOUT_MS` removed.
- **Rows and sheets:**
  - `SwipeTokens.Back` 1 / 520, commit `OUT_MS` 160.
  - Sheet card morph 220 ms.
  - Download done 1400 ms.
  - Page close 380 ms.
- **Player:** `PlayPop` 0.6, `GlyphTurn` 0.5, `GlowPulse` 0.6; level and fill springs at 1.
- Unchanged: `SheetPush`, `Toast`, `Sheet`, `Overview`, `DockSettle`, tour `K_RISE_DAMPING` 0.6 /
  `POP_DAMPING` 0.5.

### 4.2 New motion systems

- `kit/MotionKit.kt`:
  - One `animationsOff` helper for Remove animations.
  - An idle `frameClock`.
  - `pressScale`.
  - `slideUpPage` as a layer translation.
- `kit/Presence.kt`: 0…1 progress read only in lambdas.
- `kit/NeighbourDrag.kt`: one page-drag rule (rubber band, commit fraction or fling), shared by
  `TabSwipe` and `SpacePager`.
- Stack: follows the finger 1:1 with a banded move, glide → landing spring hand-off.
- `bar/KeyboardSlide.kt`: the dock rides the system IME inset animation, in layer and draw only.
- Pull to refresh "Arc" (`PullRefresh/Machine/Timing/Spin/Backdrop`): stops entirely with Remove
  animations.
- `search/PickerMorph.kt`: one 0→2 timeline, 360 ms + 220 ms; height read in clip and draw only.
  Its timings are private constants, not tokens.
- Search cards: `animateItem` (fades 160/120, placement 500).
- `privacy/PrivateFlip.kt`: hand-integrated spring 1 / 300 (magic numbers at `:183-184`); a 150 ms
  step with Remove animations.
- Toast: a replaced toast sinks 1.5× and shrinks 6% while the new one rises.
- One `DragHandle` for `KoanSheet` and the drawer; `SheetState` gained `PageHeight` (PerPage / Tallest).
- Tour: `WhatsNewScenes.kt` and `SignInScene.kt` (4.4 s loop) are new.

### 4.3 Haptics

Every call now goes through `kit/KoanHaptics.kt` (`5f0bb7c`):
- `tick` = CLOCK_TICK, `hold` = LONG_PRESS, `confirm` = CONFIRM.
- `notch` = SEGMENT_TICK on Android 14+, else CLOCK_TICK.

New since v0.4.0:
- tick: the Private toggle, the link card, the player.
- hold: library and password rows, the translate list, the player.
- confirm: swipe-to-delete.

---

## 5. Open decisions (§6): what is fixed

| §6 item | Status | Evidence |
|---|---|---|
| **Font** (bundle a face, real Typography) | **Half.** Typography exists (`Type.kt`: per-class line heights and tracking). There is still no bundled font. | `theme/Type.kt`; no `res/font` |
| **Contrast fixes** | **Fixed** in light, measured on `dev` (table below). | `64111cb` |
| **One full-screen header**, kill 23.8 sp | **Fixed.** One `PageBar` / `CollapsingBar` for Settings, History, Downloads and every settings page. No 23.8 left in the code. | `kit/PageHeader.kt`, `SettingsKit.kt:72`, `ListPage.kt` |
| **Gradient rule** | **Partly.** Removed: the About "Built to pair with Zen" outline; the account card outline during a sync error (`SettingsScreen.kt:333`); find in page's lone Brand Blue (now `FindCurrent #1554CB`). Kept: the ambient wash, so the "mist" was effectively allowed. **New passive uses have appeared since**, see §6.1. | `AboutPage.kt`, `SettingsScreen.kt:326-333` |
| **Scales** (radii 8/12/16/20/28, spacing 4/8/…/24; merge greys) | **Open.** `SharedTokens` only unifies the hairline and the group radius (18 dp, which is not in the proposed scale). `GroupedRow #F2F2F5` and `BarField #F1F1F4` are still two greys. New objects add more one-off values (`SearchCardTokens` radius 20, `PrivateTokens` 18/20, `HeroTileRadius` 36). | `Tokens.kt:389-394` |
| **Fields: two variants. Rows: unify** | **Mostly done.** Fields: the dock search pill plus `KoanField`. Two prompts still draw their own `BasicTextField` inside a `KoanFieldFrame`: `DuplicateDownloadPrompt.kt:112` (inline rename) and `PagePrompts.kt:305`. Rows: `LibraryRow`, `RowTexts`, `MenuIconTile` and `KoanDivider` are shared, but popup / sheet / settings rows are still three composables. | §3 |
| **Motion consistency** | **Partly.** One chevron behaviour: **open** (drawer = spring −90°→0, History = 200 ms tween 0→90°). Segmented pill animated: **open** (`SettingsKit.kt:207-235` swaps instantly). Downloads rows: **half** (`SwipeRow`, but no `animateItem`: rows pop in and out). Handle on every sheet: **half** (one `DragHandle` on `KoanSheet` and the drawer; draggable `KoanCard`s and the tour sheet show none). | see the agents' notes in §4 |
| **Dark toast** (Card colour + white text) | **Open.** `ToastCard` still uses `Primary` (white pill in dark) with `OnPrimary` text. | `kit/KoanToast.kt:260` |
| **Error pages** | **Fixed.** Koan's own error pages: no loaded page is ever replaced, auto-reload when the network returns. | `fabea21` (11-27), `assets/errorpages/error.html`, `engine/ErrorPages.kt` |

Contrast after the fixes (WCAG, computed on the token values). The "Before" column is the
v0.4.0 value where there was one.

| Pair | Before | Now |
|---|---|---|
| ToggleOff on GroupedRow (light) | 1.12 | 3.33 (≥ 3:1, non-text) |
| FieldHint on BarField (light) | 2.89 | 5.07 |
| Attention on Base (light) | 2.94 | 5.34 |
| Destructive on GroupedRow (light) | 3.87 | 5.08 |
| Destructive on Glass (light) | — | 4.77 |
| Destructive on Card (dark) | — | 5.71 |
| ToggleOff on Card (dark) | — | 4.27 |

**Recomputed 2026-12-19 on the final values** (after the night's wash and toast changes: no wash
on the Passwords pages, a neutral download toast, the neutral find ring, a `TextPrimary` update
dot). Opaque surfaces only; the wash is below.

| Pair | Ratio | Needs | Result |
|---|---|---|---|
| ToggleOff on GroupedRow (light) | 3.33 | ≥ 3.0 | pass |
| ToggleOff on Card (light) | 3.72 | ≥ 3.0 | pass |
| Attention on Base (light) | 5.34 | ≥ 4.5 | pass |
| Attention on GroupedRow (light) | 5.20 | ≥ 4.5 | pass |
| Destructive on GroupedRow (light) | 5.08 | ≥ 4.5 | pass |
| Destructive on Glass (light) | 4.77 | ≥ 4.5 | pass |
| Destructive on Card (light) | 5.68 | ≥ 4.5 | pass |
| TextSecondary on Base (light; Passwords pages, no wash) | 5.24 | ≥ 4.5 | pass |
| TextSecondary on Glass (light) | 4.80 | ≥ 4.5 | pass |
| TextSecondary on GroupedRow (light) | 5.11 | ≥ 4.5 | pass |
| FieldHint on BarField (light; find field) | 5.07 | ≥ 4.5 | pass |
| TextSecondary on the wash, pink + violet spots at full strength (light) | 3.63 | ≥ 4.5 | FAIL |
| TextPrimary on the wash, same (light) | 10.81 | ≥ 4.5 | pass |
| Toast text: OnPrimary on Primary (light; download toast now neutral) | 17.01 | ≥ 4.5 | pass |
| Toast detail: OnPrimary @65% on Primary (light) | 7.81 | ≥ 4.5 | pass |
| Update dot: TextPrimary on Dock (light; non-text) | 17.01 | ≥ 3.0 | pass |
| ToggleOff on GroupedRow (dark) | 3.44 | ≥ 3.0 | pass |
| ToggleOff on Card (dark) | 4.27 | ≥ 3.0 | pass |
| Attention on Base (dark) | 9.90 | ≥ 4.5 | pass |
| Attention on GroupedRow (dark) | 5.93 | ≥ 4.5 | pass |
| Destructive on GroupedRow (dark) | 4.60 | ≥ 4.5 | pass |
| Destructive on Glass (dark) | 6.27 | ≥ 4.5 | pass |
| Destructive on Card (dark) | 5.71 | ≥ 4.5 | pass |
| TextSecondary on Base (dark; Passwords pages, no wash) | 7.60 | ≥ 4.5 | pass |
| TextSecondary on Glass (dark) | 6.21 | ≥ 4.5 | pass |
| TextSecondary on GroupedRow (dark) | 4.55 | ≥ 4.5 | pass |
| FieldHint on BarField (dark; find field) | 5.55 | ≥ 4.5 | pass |
| TextSecondary on the wash, pink + violet spots at full strength (dark) | 5.66 | ≥ 4.5 | pass |
| TextPrimary on the wash, same (dark) | 11.99 | ≥ 4.5 | pass |
| Toast text: OnPrimary on Primary (dark; download toast now neutral) | 17.01 | ≥ 4.5 | pass |
| Toast detail: OnPrimary @65% on Primary (dark) | 5.29 | ≥ 4.5 | pass |
| Update dot: TextPrimary on Dock (dark; non-text) | 15.67 | ≥ 3.0 | pass |

The wash itself, computed on its real geometry (three radial spots, `SettingsTokens.WASH_ALPHA_*`,
320 dp tall, a 393 dp wide phone, text from 90 dp down with 16 dp side padding):

| Pair | Worst ratio | Needs | Result |
|---|---|---|---|
| TextSecondary on the wash (dark, 16%) | 6.24 | ≥ 4.5 | pass |
| TextPrimary on the wash (light and dark) | ≥ 10.8 | ≥ 4.5 | pass |
| **TextSecondary on the wash (light, 20%)** | **4.12** (4.35 from 150 dp, 4.52 from 180 dp) | ≥ 4.5 | **fails near the top** |
| TextSecondary on the wash (light, **12%**, owner 2026-12-19) | **4.53** worst case | ≥ 4.5 | passes |

Not every pair passes: grey `TextSecondary` text drawn straight on the light wash, in the top
~180 dp of Settings, History and Downloads, is 4.1–4.4:1. This was already the case before the
night (the wash didn't change); it is an owner decision, two ways out: `WASH_ALPHA_LIGHT` 0.20 →
0.12 (worst 4.53), or `TextSecondary` `#66666B` → `#5C5C61` (worst 4.80 at 0.20).

---

## 6. Code that breaks a §1–5 rule

Confidence is **high** unless marked. Ordered by severity within each rule.

### 6.1 §1.3: brand gradient

Order is kept everywhere (`BrandTokens.Colors`). The problems are where it is used.

| Where | Use | Why it breaks |
|---|---|---|
| `bar/AddressRow.kt:1082-1083` | Find-in-page field ringed with the full gradient ("Find is an active moment") | Only the "@" search ring is allowed. This replaced the lone Brand Blue that §6 wanted removed. |
| `bar/AddressRow.kt:1195` | Update dot on the gear, filled with the gradient | A badge or notification marker is not on the list. |
| `settings/PasswordsPage.kt:197` (via `settingsWash`) | Brand wash on the Passwords page | Login and password UI must never carry the gradient. |
| `kit/KoanToast.kt:261` + `KoanRoot.kt:1015` | "Moment" toast (download done) with a 1.5 dp brand outline | A toast is not an identity card. Arguably "download progress" ending. *Medium* |
| `menu/TranslatePage.kt:280` | "Translating…" sweep in `BrandHorizontal` | "Koan working", but not on the list (load line, download, sync). *Medium*: add it to the list or make it neutral. |
| `browser/PullRefresh.kt:265`, `PullTokens.ArcLight/ArcDark` | Pull spinner plus a 5-stop arc in brand-like hex values not taken from `BrandTokens` | OK only if pull counts as "page load". The arc colours are new magic values near the brand. *Medium* |
| `overview/FirstRun.kt:50` | Compact "Connect your Zen Spaces" row with a brand outline: a tappable call to action | Reads as a primary button with the gradient. The full card at `:65` is a fine identity card. *Medium* |
| `kit/ListPage.kt:71`, `kit/PageHeader.kt:98`, `settings/SettingsScreen.kt:156,170` | Brand wash on History, Downloads, the page bars and every Settings page | "Ambient mist" is allowed on identity pages. These are utility pages. Documented in `SettingsKit.kt:57-64` as design 7n/7o. *Medium*: an owner decision. |
| `signin/SignInPages.kt:116`, `tour/SignInScene.kt:186,200,218,261` | Brand Violet alone (sparkles, scan trail, glow) | The gradient is always the three colours. This is on the sign-in/tour look, so it is a soft break. *Medium* |

### 6.2 §1.2: bottom-anchored

- `kit/PageHeader.kt:91-111`, `kit/ListPage.kt:76-79`: ‹ back and trailing actions at the **top** of
  every Settings / History / Downloads page. The selection header (✕, Select all) is at the top too,
  e.g. `PasswordsPage.kt:191-198`. This is the shared pattern from the audit, so it is a rule-vs-pattern
  decision rather than a bug. The selection *bar* is at the bottom, which is good.
- `signin/SignInScreen.kt:216-230` (top header row) and `scan/ScanLook.kt:85-94` (Close top left).
  *Medium.*
- `player/VideoPlayer.kt:633-640, 757`: top-right player controls. Normal for a full-screen player;
  list it as an accepted exception.

### 6.3 §1.5: physical motion

- **Stack landing overshoots on purpose:** `StackState.kt:233` with `LAND_DAMPING = 0.8`
  (`Tokens.kt:603`). §1.5 says damping 1.0 where something lands.
- **Overshoot outside the toy list:**
  - `TranslateIn` 0.6 (`Tokens.kt:936`, `AddressRow.kt:492`).
  - `KLockBack` 0.5 (`Tokens.kt:1607`).
  - Player `PlayPop` 0.6, `GlyphTurn` 0.5, `GlowPulse` 0.6 (`PlayerTokens.kt:114-122`).
  - Inline `spring(0.8f, 600f)` (`VideoPlayer.kt:1134`).

  They are documented as deliberate "pops" (`Tokens.kt:1804`). *Medium*: either list them in §1.5 or
  set them to 1.
- **Relayout per frame:** `overlays/LinkCardOverlay.kt:136` uses `SizeTransform { spring(1f, 420f) }`
  for the card-to-card morph, with an inline spring and no token. *Medium.*
- **The toys lost their overshoot:** toggle knob, Lift and SwipeReturn are now at 1. That doesn't
  break the rule (it is stricter), but see §8.

### 6.4 §1.6: tactile

- `kit/SwipeRow.kt:153`: CONFIRM only on delete. The **hide** swipe (Downloads) commits with no
  haptic. *Medium.*
- `settings/SettingsKit.kt:207-235`: `Segmented` commits a step with no CLOCK_TICK. *Medium.*
- Likely **double long-press haptic**: `combinedClickable` fires its own LONG_PRESS and these also call
  `KoanHaptics.hold`: `LibraryRow.kt:66-71`, `TranslatePage.kt:250`, `PasswordsPage.kt:258`. *Medium*:
  check on the phone.
- The tour sheet's own drag has no detent tick.

### 6.5 Checklist 7: Remove animations

- `bar/KoanBar.kt:345-348`: the load-line shimmer is a `while (true) { snapTo(0); animateTo(1) }` loop
  with no `animationsOff` check. With the animator scale at 0 it jumps every frame instead of freezing.
- With no explicit check (they rely on `rememberInfiniteTransition` jumping to its end; verify on a
  device): `SpacePage.kt:201-206` (skeleton breath), `TranslatePage.kt:267-269` (sweep). *Medium.*

### 6.6 §2: colour

- `privacy/PrivateParts.kt:220-232, 256-266`: hand-made primary pills ("New private tab", "Unlock") at
  48 dp, not `KoanButton` at 50 dp.
- `search/SearchCardRows.kt:95-102`: hand-made "Open" pill with constants local to the file. *Medium.*
- Red used for quiet, non-destructive errors: `TranslatePage.kt:168`, `EnginesPage.kt:142`,
  `VideoPlayer.kt:1252`. The identity uses amber `Attention` for quiet problems. *Medium.*
- `settings/ImportPage.kt:181`: text-only `QuietButton("Cancel")` next to "Import", against the kit's
  own "no text-only Cancel" rule.
- `SwipeRow.kt:118`: red fill behind the delete swipe. **Documented exception** in `Tokens.kt`
  (`Destructive` KDoc). Listed for completeness; the identity file should mention it.
- Private mode (Dusk / Night) tints Base, Dock and cards violet. That breaks "neutral UI" literally,
  but it is a documented mode (`docs/design/OVERVIEW_PRIVATE.md`). The identity file should name it as
  the one tinted mode.

### 6.7 §4: type and voice

- `tour/TourContent.kt:186` and `:192`: two thank-you lines end with "!" (the contributor credits on
  the 1.0 highlights).
- `bar/SpaceDrawer.kt:302` "Syncing with Zen…": borderline, because sync goes through the Mozilla
  account, not Zen. *Medium.*
- No string calls Koan "Zen". `strings.xml` is clean.
- `sheet/SheetKit.kt:125`: the "Soon" label is drawn in `TextDisabled` (22% / 19% alpha), so
  meaningful text is far below 4.5:1. **Removed 2026-12-19:** no screen ever showed it (dead code), so
  the `enabled` / "Soon" path is gone from `SheetRow` and `SettingsRow`.

### 6.8 §5: logo and icons

- `tour/WhatsNewScenes.kt:275-276`: the widget pill holding the K lands with
  `scale(1 + 0.5·squash, 1 − squash)`, which **stretches the K unevenly**.
- `tour/Welcome.kt:350-365`, `WhatsNewScenes.kt:154`: a white shine is painted over the K's pixels
  (`SrcAtop`). It is brief, but it recolours the K. *Medium.*
- No tint or `ColorFilter` on `koan_k` / `koan_icon` anywhere.
- `icons/KoanIcons.kt:486-492`: the replay / forward-10 rings use a 2.6 stroke, not 2. *Medium.*
- `menu/SiteSettings.kt:69`: the lock icon is tinted `Attention` on insecure sites. It is semantic and
  probably intended; the identity file could allow "status tint" explicitly. *Medium.*
- No Material Icons, no gradient-tinted icons. `ZenIcon` / `ZiaIcons` are the accepted exception.

### 6.9 Checklist 5: values from `Tokens.kt`

- **`Color(0x…)` outside the token files:**
  - `privacy/PrivateAtmosphere.kt:59-67`: 6 glows.
  - `tour/WhatsNewScenes.kt:162,163,243`.
  - `tour/HeroThanks.kt:29`.
  - `overview/StackLab.kt:101-110`: `LabTokens`, used by the shipping `TabCard.kt:225-227,296`.
- **Raw `.dp` / `.sp`:** 185 lines in 23 files. The worst are in the player (`VideoPlayer.kt` 49,
  `PlayerParts.kt` 34, `PlayerInsets.kt` 14). After the player come `privacy/PrivateParts.kt` 12,
  `search/SearchCardRows.kt` 11, `search/SearchCards.kt` 8 and `scan/ScanLook.kt` 8 (a local
  `ScanTokens`).
- **Magic springs and timings outside `Tokens.kt`:**
  - `PickerMorph.kt:366-367`.
  - `PrivateFlip.kt:183-184`.
  - `LinkCardOverlay.kt:132-136`.
  - `VideoPlayer.kt:1134`.

---

## 7. Docs and showcase out of date

**`docs/DESIGN_SYSTEM.md` on `dev`**: mostly current for tokens (contrast values, Dusk/Night, Find,
search cards and the new kit are in). Stale places:
- **§1.8 Motion table** (around line 273): still lists the old dampings (Toggle 0.72, PagerSettle 0.86,
  CardSlot 0.8, Lift 0.7 and the rest, SearchMorph 0.9), `START_TIMEOUT_MS` and `MIN_SPIN_MS` 600. It
  is missing Fade×3, Press, `TranslateIn`, `KLockBack`, `SwipeTokens`, the stack landing and the player
  springs. The text around lines 713, 996, 997 and 1101 repeats the old dampings.
- Tab counter menu (l. 646): "New tab". The code says "New page" with a `MenuIconTile`.
- Login cards (l. 1998, 2006), Confirm (l. 2063), ClearDataCard (l. 2624): still "full-width Primary/
  Destructive + Quiet Cancel". The code uses `CardChoices`.
- Link context menu (l. 1809-1831): the video group, "Copy link text" and the waiting subtitle are
  missing.
- Old search sheet anatomy (l. 1617-1650): points at `SearchSheet.kt`; the code is now in
  `SearchSheetOld.kt`.
- Transition (l. 1151): hairline `CardBorder`, now `CardHairline`.
- "uBlock card" (l. 1777, 2970): now a row.
- References to `ui/KoanOverlays.kt`: overlays moved to `ui/overlays/*`.
- Not documented: `CopiedLinkRow`, `ScanLook` / `AimBrackets`, `PrivateDockPill`, `PrivateLockCover`,
  `ProtectionsRow`, `ButtonKind`.

**Code comment:** `overview/TabCard.kt:94` still links `[ContactShadow]`.

**`design-export/tokens/tokens.json`** (local, gitignored, last written 2026-11-11): it has the contrast
fixes and dark Base `#121214`, but **not** the motion pass (Toggle still 0.72) or anything after
11-11.

**Claude Design artifact "Koan design system"** (synced 2026-11-09): behind on everything in §2–4.
To resync after the decisions in §8: dark Base, contrast, Dusk/Night, damping 1, the new kit, the
search cards, private mode.

**koan-identity file itself:**
- §2 dark Base / Dock: `#121214` / `#232326`.
- §1.5 "playful overshoot on toys" no longer matches the code.
- §1.3 list: decide on find, the update dot, translate, toast moments, pull, the washes.
- Name private mode's tint as an exception, and the red swipe.

---

## 8. Taste calls for the owner

Each of these has two possible directions. Pick one, then update koan-identity §1/§6 and the code.

1. **Springs: all critically damped, or a little life back on the toys?**
   - The 12-09 pass made everything land dead-flat. It is coherent and calm, but the toggle knob and
     the lifted card lost the small bounce the identity allowed. The owner's taste asks for motion
     that is "springy, alive, rewarding small moments".
   - **A:** keep everything at 1 and remove "playful overshoot" from §1.5.
   - **B:** give the three toys back about 0.75. Then also decide whether the stack landing at 0.8,
     the K pop and the translate pop join the toy list.
   - Leaning: **B for the toggle knob and the K pop only.** That gives one surprise per screen, and
     landings stay at 1.
2. **The brand wash on utility pages.**
   - **A:** keep the mist on Settings, History and Downloads and write it into §1.3 as "ambient mist on
     full-screen pages", but never on Passwords.
   - **B:** keep it only on identity pages (About, sign-in, account).
   - Leaning: **A minus Passwords.** It makes the pages feel like the same world, and the rule against
     the gradient on password UI is a hard one.
3. **"Active moment" uses of the gradient** (find ring, update dot, download-done toast, translate
   sweep).
   - **A:** widen §1.3 to "Koan working or holding your focus" and list them.
   - **B:** make them neutral and keep the gradient rare.
   - Leaning: **B for the find ring and the update dot, A for the translate sweep** (it is Koan
     working). The toast outline is a toss-up.
4. **Dark Base `#121214`.**
   - It went darker with private mode (card separation). Neutral, more contrast with cards `#2C2C2E`.
   - Leaning: keep it and update the identity file (the code wins on values).
5. **Page header at the top.**
   - The one-header pattern fixed the "two apps" problem, but its actions are out of thumb reach.
   - **A:** accept "back at the top" as the platform convention and state it in §1.2.
   - **B:** move page actions to a bottom bar like the selection bar.
   - Leaning: **A**, with every *action* (not navigation) at the bottom.
6. **Bundled font.** Typography is ready, so dropping in one face is now cheap. Candidates are still
   Google Sans Flex and Inter. Check the licence before choosing.

---

## 9. Vibe check

These are suggestions only: nothing here is a rule, and **koan-identity wins** on colours, the gradient,
motion physics and every §1–5 rule. The question is the owner's taste checklist: does each screen feel
**alive, with its own behaviour**, coherent with the rest of Koan, calm with exactly **one** surprise,
and never generic or template-like?

Read from the code on `dev` (2026-12-18), not tested on the phone. Items marked *(check)* depend on
how it feels in the hand.

### 9.1 What already feels like Koan (the vocabulary to reuse)

The weak spots below are mostly the places that don't use these yet:

- **The stack** follows the finger 1:1, glides, lands, and gives a CONFIRM tap when a card flies off.
  This is the heart of the app.
- **Pull to refresh "Arc":** the K locks with a pop and a tick, spins like a wheel and comes upright.
  Physical, playful, Koan-only.
- **Private mode:** the flip, the dusk/night sky with stars, the domino-mask toggle. It has a full
  world and story of its own.
- **Passwords:** greyscale favicons that warm into colour. A quiet, honest detail.
- **The update strip:** the dock itself grows a line. The news comes out of the anchor instead of a
  generic banner.
- **The welcome vortex** and the 3D K in the tour.
- Small warm detail: the dock's light shadow is a warm brown (`DockShadow #3C281E`), not grey.

The pattern in all of these: **things come out of the dock, follow the finger, and the K is the
character.** When a screen feels flat, the fix is usually one of those three, not a new effect.

### 9.2 Static: states with no behaviour

| # | Where | What feels static | Suggestion |
|---|---|---|---|
| 1 | **Empty states**: History (`HistoryScreen.kt:192`), Downloads (`DownloadsScreen.kt:227`), Translation (`TranslationPage.kt:60,76`) via `kit/EmptyLine.kt` | One grey line of text. Private mode got a real empty state (icon tile, facts, button); the normal pages got a sentence. | Reuse the overview's own skeleton language (`FirstRun` / `GhostSpace` card frames): 2–3 faint `Skeleton` row frames under the line, drawn once, still. Neutral, Koan-shaped, no new effect. A breath at most, frozen with Remove animations. |
| 2 | **Segmented selector** (`SettingsKit.kt:207-235`) | The pill jumps to the new option with no tick. Everything else in Koan slides. | Same as §5 / §6.4: the pill slides on a damping-1 spring, follows the finger on a drag across, one CLOCK_TICK per option. A small toy, so it could get the toy overshoot if §8.1 goes that way. |
| 3 | **Downloads list** | Rows pop in and out on add, delete and filter (no `animateItem`, unlike History). A finished download shows a ✓ in the address pill, a toast, then a row that is simply there. | Make it one story: the ring fills in the pill → the "moment" toast → when Downloads is open, the new row rises into place from the bottom (`animateItem` placement, the same spring as the toast). The file comes out of the dock, like everything else. |
| 4 | **Press feedback** | `Motion.Press` / `pressScale` (0.92, damping 1) exists, but only the **video player** uses it. Rows, buttons, tiles and the K tiles have Compose's default state or nothing *(check)*. | Use `pressScale` on `KoanButton`, `KoanIconButton`, start-page essentials tiles and card choices. Rows keep their wash. This is the cheapest "feels good to touch" win, and it makes the player and the app share one physics. |
| 5 | **Sync success** | Since the header spinner was removed (`SpacePage.kt` `SyncBadgeView`), a sync that works is invisible: only failure shows (the amber dot). For an app built around Zen Spaces, the core act has no moment. | No banner. When a sync brings tabs in, let the new cards **slide into the stack** on `CardSlot` (the reflow spring) instead of appearing. That is the content's own movement. In the drawer, "Synced just now" can tick over from "Syncing…" in place. |
| 6 | **QR sign-in scan** (`scan/ScanLook.kt`, `signin/SignInScan.kt`) | When a code is accepted, nothing marks it. No haptic or visual lock; the flow just moves on. | Echo the pull K: the aim brackets **close in on the code** with a spring and one CLOCK_TICK (a committed step), then the next page. This is the one surprise on that screen, and it is the same gesture vocabulary as the K lock. |
| 7 | **Sheets and cards with no handle** (`KoanCard`, the tour sheet) | They can be dragged, but nothing says so, and the tour's drag has no detent tick. They feel stuck until you try. | `DragHandle` on every draggable surface (§6), and the tour drag through the shared `sheetDrags` so it ticks like the others. |

### 9.3 Generic: template-looking places

| # | Where | What feels generic | Suggestion |
|---|---|---|---|
| 8 | **Error pages** (`assets/errorpages/error.html`) | A centred thin outline icon (1.4 stroke at 55%, not Koan's 2-unit set), a sentence, a soft button, a 200 ms CSS fade. The file calls itself "airy, example.com-like": it reads like any browser's error page. | Draw the icon from KoanIcons' geometry (2-unit stroke, round caps), not a one-off. When the network returns and the auto-reload fires, the dock's load line (gradient = Koan working) is already the moment: let the page *hand over* to it instead of just being replaced. For "offline", a small still K could be the character (never recoloured, on Base). Only one of these per page. |
| 9 | **Settings root** (`SettingsScreen.kt:204-287`) | A standard grouped list: General / Display / Privacy / Koan. Coherent, but it could be any app's settings. The account card on top is the only Koan part. | Keep the structure (it's correct and calm). Give it life through behaviour, not decoration: the press physics from #4, toggles that land with their tick, and a "fact · action" status line on the account card ("Synced 2 min ago · Sync now", already the drawer's pattern) so the top of Settings is alive with the app's real state. |
| 10 | **About** (`AboutPage.kt`) | "Koan", "Version x", then "Built to pair with Zen". This is *the* identity page and it is the stillest screen in the app. | The owner loves 3D and depth: the 3D K could **tilt slightly with the phone** (a few degrees, from the rotation sensor, only while the page is shown, frozen with Remove animations), with the glow behind it (allowed). One surprise, earned, on the one page that is about Koan itself. |
| 11 | **Fades as the default entrance** | `Motion.Fade` / `FadeQuick` (160/120 ms tweens) are now the common way things appear: popups, search cards (`animateItem` fades), the crossfade of the space name in the pill. A fade is the generic "AI app" transition. | Keep fades for exits and small labels. For things that **arrive**, prefer coming out of the dock: search cards rising from the field with a short stagger (~20–30 ms each, bottom first; there's no stagger today), popups growing from the button that opened them. Same tokens, but now with a direction. |

### 9.4 Disconnected: places that speak a different motion language

| # | Where | What doesn't belong | Suggestion |
|---|---|---|---|
| 12 | **The video player** (`ui/player/`) | Its own tokens and its own bouncy pops (`PlayPop` 0.6, `GlyphTurn` 0.5, `GlowPulse` 0.6), while the rest of the app was flattened to damping 1. Inside the player it feels alive. Next to the app, it feels like another product. | Decide once (§8.1): either these become the official "toy" list and the toggle/K get the same small pop, or the player calms down to match. Either way, **one** overshoot value for all toys, not 0.5 / 0.6 / 0.72 / 0.8. |
| 13 | **Two chevrons** | The drawer chevron springs −90° → 0. The History chevron tweens 0 → 90° in 200 ms. | One chevron, one spring, one direction (§5). Small, but it's the "everything clicks" feeling. |
| 14 | **Toast in dark** (`KoanToast.kt:260`) | A white pill in a dark UI is the brightest thing on screen, for a quiet message. It pulls the eye harder than the content does. | §6's open decision: Card colour with white text. The "moment" outline (if it stays, §8.3) then reads as the one surprise, instead of fighting a white slab. |
| 15 | **Two search sheets** (`SearchSheetOld.kt` + `LabChip`) | Lab-only, but the Old/New chip is visible on dev/staging. "One identity per project, kept forever": once New is chosen, Old and the chip are leftover noise. | Remove Old when the owner is sure (no hurry; it's lab-only). |
| 16 | **Pull arc colours** (`PullTokens.ArcLight/ArcDark`) | Five hand-picked stops *near* the brand colours, not from `BrandTokens`. Close, but not quite the same gradient. Side by side with the load line, it is a slightly different pink and blue. | Derive the arc from `BrandTokens.Colors` (interpolated) so the "Koan working" gradient is literally one gradient everywhere. |

### 9.5 Voice: a trace of the owner

The UI copy is calm and correct, sometimes to the point of being anonymous. Product writing, per the
owner's taste, is "precise, slightly robotic, then a few small human touches". **One** such line beats
five. Candidates that fit koan-identity's voice (no exclamation marks, sentence case):

- Private History empty: "Nothing kept. That's the point."
- Downloads empty, filtered to Private: "Nothing here, as promised."
- Error page, offline: keep the plain sentence; the human touch, if any, goes in the hint line.

Keep the rest plain. These are offered as options, not a voice change.

### 9.6 If only three things

1. **Press physics everywhere** (#4): small change, the whole app feels more tactile at once.
2. **Things arrive from the dock** (#3, #11, #5): one direction for every arrival, and the app reads
   as one living object.
3. **The About K tilts** (#10): the one earned surprise on the identity page.

Then settle §8.1 (one toy overshoot or none). Most of the "disconnected" list depends on that
answer.
