# Component map

One component or token per role: **use this, don't rebuild it.** Built from the full duplicate audit
(`docs/plans/DEDUPE_AUDIT.md`, 480 files, 2026-12-19). Paths are under
`app/src/main/java/dev/nerzouille/koan/`. Values live in `ui/theme/Tokens.kt`; the rules
(gradient, springs, haptics) in `.claude/skills/koan-identity/SKILL.md`.

Status column: **one** = a single implementation today; **merge** = duplicates exist that can go
to the canonical one with no visual change (listed in the audit's SAFE-MERGE lists); **decide** =
drifted copies that look or behave differently, so merging them needs the owner's visual call
first.

## Surfaces and backgrounds

| Role | Use | Status |
|---|---|---|
| Grouped block in a sheet | `sheet/SheetKit.kt` `SheetGroup` (r18 `SharedTokens.GroupRadius`, `GroupedRow`) | merge (UBlockPage panel, SheetSpaceSwitcher strip) |
| Day card in a list page | `kit/ListPage.kt` `DayCard` / `dayRowShape` | one |
| Settings card (About, import result/preview, account) | to add: `Modifier.settingsCard()` (r22 `SettingsTokens.CardRadius`, `Card`, padding 16) + `SettingsCardTitle` | merge |
| Page background with the brand wash | to add: `Modifier.settingsBackground()` = `background(Base).settingsWash(isDark)`; never on the Passwords pages | merge (5 sites) |
| Brand wash / glow | `kit/BrandWash.kt` `brandWash` | decide (sign-in glow, sign-in scene mist, welcome backdrop vs What's new hero are drifted recipes) |
| One-shot blur | `kit/BakeBlur.kt` `bakeBlur` | one |
| Sheet scrim | `SheetScrim` palette colour, drawn by `KoanSheet` | merge (KoanSheet/KoanCard: one private helper); decide (tour scrim follows its drag) |
| Drawer scrim | `DrawerScrim` / `DrawerScrimNoBlur` | one |
| Shadows / elevation | no scale today: 1, 2, 6, 12, 12, 16, 20 dp ad hoc | decide (a shadow scale; Spaces lift vs stack lift) |
| Card stack shadows | `overview/StackLabShadows.kt` `LabShadows` | one |

## Shapes and colours

| Role | Use | Status |
|---|---|---|
| Pill | `CircleShape` | one |
| Big card / sheet top | `CardTokens.Radius` 28 / `SheetTokens.TopRadius` 32 | decide (drawer top is 28, sheets 32) |
| Group / row / tile radii | `SharedTokens.GroupRadius` 18, `SettingsTokens.RowRadius` 14, `SheetTokens.RowIconRadius` 9 | decide (40dp icon tiles at r9 vs r10) |
| Hairline | `SharedTokens.Hairline` (KoanDivider default) | merge (`1.dp` literals; `Divider * n` used as spacing) |
| Colours | `KoanTheme.colors` (`KoanPalette` Light / Dark / Dusk / Night) | decide (`PrivateTokens.TrackOffLight` 2 units off `ToggleOff`; light `BarField` 1 unit off `GroupedRow`; `PullTokens.ArcLight` stops vs `BrandTokens`) |
| Brand gradient | `ui/theme/Brand.kt` (`BrandHorizontal`, `brandOutline`, `BrandSpinner`) | one; allowed uses only (identity §1.3) |
| Raw `Color(0x…)` outside token files | none: add a token | backlog item 17 / Konsist rule (item 23) |

## Bars, sheets, pages

| Role | Use | Status |
|---|---|---|
| Page top bar | `kit/PageHeader.kt` `PageBar` / `CollapsingBar` | merge (`SelectionHeader` = PageBar with a close icon) |
| Sheet header | `sheet/SheetKit.kt` `SheetHeader` | decide (SiteSettings +10dp, LanguagePicker 32/18) |
| Bottom sheet | `sheet/KoanSheet.kt` `KoanSheet` (+ `SheetState` engine) | decide (tour has its own sheet, drag and scrim) |
| Floating card | `sheet/KoanSheet.kt` `KoanCard` | one |
| Dock popup | `menu/DockPopup.kt` | one |
| Pushed page parallax | to add: one `pushedPage` layer helper (KoanSheet and SettingsScreen have the same code) | merge |
| Full-screen page show/hide | `kit` `rememberPresence` + `slideUpPage` | merge (sign-in, Settings and tour presence are hand-rolled copies) |
| List page (History, Downloads) | `kit/ListPage.kt` `ListPage`, a `LazyColumn` with `animateItem` | one (Downloads moved to a lazy list on night/design-tokens) |
| Toast | `kit/KoanToast.kt`, always neutral | one |

## Rows and row parts

| Role | Use | Status |
|---|---|---|
| Sheet row | `SheetRow` / `SheetToggleRow` | merge (OpenInAppRow: give SheetRow a `leading` slot) |
| Settings row | `SettingsRow` / `SettingsToggleRow`, touch area `rowArea` | merge (Passwords `SiteRow` uses `RowTexts` since 2026-12-19; its value and chevron are still its own) |
| Popup row | `menu/DockPopup.kt` `DockPopupRow` | one |
| Library row (History, Downloads) | `kit/LibraryRow.kt` `LibraryRowFrame` + `LibraryRowTitle/Subtitle` | merge (same values as `RowTexts`) |
| Row title + subtitle | `kit/RowContent.kt` `RowTexts` | one canonical |
| Row value | `sheet` `RowValue` / settings value | merge (one `SettingsValue`) |
| Chevron | sheet `RowChevron` (18dp); settings chevron (20dp, after 6dp) | merge (settings chevron written 3×); sheet vs page size is deliberate |
| Check mark | `kit/Selection.kt` `SelectionCheck` | decide (Radio and CheckMark are drifted styles) |
| Icon tile | `MenuIconTile` (30dp), `CardIconTile` (40dp) | merge (AppIcon fallback); decide (r9 vs r10 at 40dp) |
| Swipe row | `kit/SwipeRow.kt` `SwipeRow` | one |

## Controls

| Role | Use | Status |
|---|---|---|
| Text button | `kit/Buttons.kt` `KoanButton` (Primary / Secondary / Destructive / Quiet), 50dp | merge (private pills done on night/design-tokens); decide (search "Open" label, tour pill weight) |
| Card choices | `CardChoices` (two side by side) / `CardCancel` (one way out) | merge (permission prompt and the 3-choice page prompt can share a `CardStackedChoices`) |
| Icon button | `kit` `KoanIconButton` | decide (close buttons come in 5 sizes) |
| Chip | `kit/KoanChip.kt` `KoanChip` | decide (5 token sizes, 3 fills) |
| Toggle | `kit/KoanToggle.kt` `KoanToggle` | one |
| Segmented selector | `settings/SettingsKit.kt` `Segmented` (sliding pill, tick per option) | one |
| Field | search pill (`AddressRow`) and form field (`kit` `KoanField`) | decide (two variants only) |
| Tile | start page Essentials tile, `SheetTile` | one each (different roles) |

## Type and spacing

| Role | Use | Status |
|---|---|---|
| Text styles | `KoanType` + per-role `*Tokens` sizes | merge (raw "16sp SemiBold" card title ×5; section title shared with field label) |
| Spacing | the role tokens in `Tokens.kt` | decide (a spacing scale 4 / 8 / 12 / 16 / 20 / 24) |

## Motion, gestures, haptics

| Role | Use | Status |
|---|---|---|
| Springs | `Motion.*` and the role tokens (`TOY_DAMPING` 0.75 for toys, 1 for every landing) | one per role; same values under different names are deliberate role names |
| Remove animations | `kit/MotionKit.kt` `rememberAnimationsOff()` | one (merged 2026-12-19: TourOverlay, WhatsNewScenes, StandalonePlayer, VideoPlayer, SignInPages) |
| Idle clock | `kit` `frameClock` / `heroClock` | one (SignInScene uses `heroClock` since 2026-12-19) |
| Light sweep / shine | `shine` / `lightSweep` | decide |
| Swipe down to dismiss | `SheetState` drags | decide (5 variants: commit fractions and fling speeds differ) |
| Tap outside to dismiss | to add: kit `tapToDismiss` | merge (DockPopup, drawer) |
| Long press + hold haptic | to add: one helper; `combinedClickable(hapticFeedbackEnabled = false)` + `KoanHaptics.hold` | merge (4 sites) |
| Haptics | `kit/KoanHaptics.kt` (`tick`, `hold`, `confirm`, `notch`) | one |

## Non-UI helpers (audit part C)

| Role | Use | Status |
|---|---|---|
| Web URL check | one `isWebUrl` | merge (inline checks) |
| Host / base domain | one helper | merge (`iconHost` / `baseDomain` aliases, FaviconDiscovery authority) |
| Hex / ids | `Hex.kt` `ByteArray.toHex()` (2026-12-19; FxACrypto, ported, keeps its own); one base64url `newSyncId` still to add | merge (ids) |
| Capped reads, safe paths | `thumbs/SafeChild.kt` `safeChild` (2026-12-19); `readCapped` | merge (readCapped: the copies differ at the exact limit, needs a decision) |
| Gecko prefs | one shared setter | merge |
| Thumbnails | one `captureThumbnail` wrapper | merge |
| Links to other apps | `linkIntent` / `noAppMessage` | merge |
| Resource colours (widget, splash) | in step with `Tokens.kt` | decide (light `koan_base` #FFFFFF vs Base #F5F5F7; dark `widget_icon` #AEAEB2 vs #98989D) |
