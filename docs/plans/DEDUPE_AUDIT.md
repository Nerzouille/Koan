# Duplicate audit (2026-12-19 night)

Read-only audit of every file in `app/src/main` on `night/refactor` (`e22db69`): **480 files, all
read and ticked** (three parts, checked against `find app/src/main -type f`). For each role, every
implementation with `file:line`, marked **duplicate** (same pixels and behaviour, safe to merge),
**deliberate** (why), or **drifted** (looks or behaves differently: needs a visual decision). The
one-per-role result is `docs/COMPONENT_MAP.md`. Merges done tonight: `docs/nightly-2026-12-19.md`.

Line numbers are those of `e22db69`; the night's later commits move some of them.

## Part A: UI kit, sheets, settings, menus, overlays, theme, icons, tour, update, start, sign-in, scan
Worktree: Koan-n1218, branch night/refactor. Read-only. Paths relative to `app/src/main/java/dev/nerzouille/koan/`.

### Checklist

- [x] ui/kit/BakeBlur.kt — blur (one-shot RenderEffect bake into two GraphicsLayers, Clamp tile)
- [x] ui/kit/BlockTouches.kt — gesture helper (eat every down)
- [x] ui/kit/BrandWash.kt — background (3 radial brand spots, alpha lambda)
- [x] ui/kit/Buttons.kt — buttons (KoanButton + Primary/Quiet/Secondary/Destructive wrappers, CardChoices, CardCancel)
- [x] ui/kit/CardHeader.kt — card header (leading + headline title + 14sp text), CardIconTile (40dp r9 tile)
- [x] ui/kit/DeviceAuth.kt — helper (BiometricPrompt suspend wrapper)
- [x] ui/kit/DragHandle.kt — sheet handle pill
- [x] ui/kit/EmptyLine.kt — text style (secondary hint line, 14sp)
- [x] ui/kit/FileGlyph.kt — tile content (doc glyph + extension)
- [x] ui/kit/FileKind.kt — helper (file kind from ext/MIME, tile label)
- [x] ui/kit/FileTypeTile.kt — tile (coloured file tile / thumbnail / neutral glyph)
- [x] ui/kit/IconButton.kt — icon button (KoanIconButton: round clip, touch/glyph params)
- [x] ui/kit/KoanChip.kt — chip (34dp GroupedRow pill, ring when selected)
- [x] ui/kit/KoanClipboard.kt — helper (copyText with sensitive flag)
- [x] ui/kit/KoanDivider.kt — divider (1dp CardBorder hairline, inset)
- [x] ui/kit/KoanField.kt — field (KoanFieldFrame 50dp Glass pill + KoanField)
- [x] ui/kit/KoanHaptics.kt — haptics vocabulary (tick/hold/confirm/notch)
- [x] ui/kit/KoanToast.kt — toast (state, host, enter/leave springs, swipe gesture, card r16 Primary fill, brandOutline "moment")
- [x] ui/kit/KoanToggle.kt — toggle (drawn track/knob, gradient reveal, radial knob shadow, ToggleTokens.Spring)
- [x] ui/kit/LibraryRow.kt — rows (LibraryRowFrame, FaviconTile 40dp r10, LibraryRowTitle/Subtitle)
- [x] ui/kit/ListPage.kt — page scaffold (PageBar/selection crossfade, wash bg, bottom search+Clear), DayCard, dayRowShape, byDay/dayLabel
- [x] ui/kit/ListReorder.kt — helper (pure reorder maths)
- [x] ui/kit/MotionKit.kt — motion helpers (animationsOff, rememberAnimationsOff, frameClock, pressScale, pressing, slideUpPage)
- [x] ui/kit/NeighbourDrag.kt — gesture maths (pager neighbour rubber band, land)
- [x] ui/kit/PageHeader.kt — bars (PageBar 56dp, CollapsingBar with wash surface + hairline)
- [x] ui/kit/Presence.kt — motion helper (Presence / rememberPresence)
- [x] ui/kit/RowContent.kt — text style (RowTexts: Medium title + subtitle)
- [x] ui/kit/Saturation.kt — draw helper (saturation colour matrix layer)
- [x] ui/kit/SecureWindow.kt — helper (FLAG_SECURE ref-count)
- [x] ui/kit/Selection.kt — selection model, SelectionHeader bar, SelectionDayHeader, SelectionBar, SelectionCheck, selectionWash
- [x] ui/kit/SiteIcon.kt — icon (grey→colour crossfade site glyph, tile radius 0.24)
- [x] ui/kit/Slop.kt — gesture helpers (awaitSlop, dragUntilUp)
- [x] ui/kit/SwipeDown.kt — gesture (swipeDownToDismiss threshold)
- [x] ui/kit/SwipeRow.kt — row gesture (swipe delete/hide, damped nudge, SwipeTokens.Back spring, 160ms out)
- [x] ui/kit/TextLink.kt — text button (secondary text, circle ripple)
- [x] ui/sheet/KoanSheet.kt — sheets (SheetNav push/pop, KoanSheet top r32 Dock + scrim, KoanCard r28 floating card, sheetDrags gesture, keyboardLift)
- [x] ui/sheet/SheetKit.kt — sheet rows/groups (SheetGroup, SheetDivider, SheetRow, MenuIconTile, RowValue, RowChevron, SoonLabel, SheetTile, SheetHeader, SheetSectionTitle, SheetToggleRow)
- [x] ui/sheet/SheetState.kt — sheet detent engine (drag/release/fling, Motion.Drawer)
- [x] ui/settings/AboutPage.kt — page (app icon r26, "Built to pair" card, UpdateChip 30dp shadow chip, footer)
- [x] ui/settings/EnginesPage.kt — page (engine rows + check, edit form, Field label/note)
- [x] ui/settings/GlideGrid.kt — grid layout (draw-only glide between two row counts)
- [x] ui/settings/GlideLayout.kt — grid maths (+ private lerp)
- [x] ui/settings/ImportPage.kt — page (Note text, ResultCard, PreviewCard with QuietButton+PrimaryButton)
- [x] ui/settings/PasswordsPage.kt — page (search field, SiteRow, swipe, FAB 56 shadow 6, selection header/bar, RowAction, copy, authenticate)
- [x] ui/settings/PrivacySettings.kt — rows (local Toggle → SettingsToggleRow)
- [x] ui/settings/SettingsKit.kt — settings kit (settingsWash, SettingsPageFrame, SettingsSection, SettingsFootnote, SettingsDivider, SettingsRow, rowArea, Segmented, SettingsToggleRow)
- [x] ui/settings/SettingsScreen.kt — screen (page push stack with parallax, root page, AccountCard brandOutline, FolderPage, AccountPage, UpdateRow)
- [x] ui/settings/SheetSpaceSwitcher.kt — switcher strip on GroupedRow group, glide gesture + tick
- [x] ui/settings/SpaceColourTab.kt — swatch grid (Tile, round), NoneSlash
- [x] ui/settings/SpaceEmoji.kt — data helper (emoji lists)
- [x] ui/settings/SpaceIcons.kt — data helper (icon ids)
- [x] ui/settings/SpaceIconTab.kt — icon grid, KoanChip layer chips, EmojiTile, Choice
- [x] ui/settings/SpaceSheet.kt — space sheet content, KeyboardHeight, NameField, Tile (46dp r12, 2dp ring)
- [x] ui/settings/SpacesPage.kt — page, long-press reorder (lift scale 0.02, shadow 12, Motion.Lift/Drop, haptics)
- [x] ui/settings/StackLandingSlider.kt — slider row (Material Slider)
- [x] ui/settings/StackStylePage.kt — two dev pages (Stack style, Pull style) identical structure
- [x] ui/settings/TranslationPage.kt — page (sections, RowAction Remove, inline MB format)
- [x] ui/menu/AppLinkPrompt.kt — card (CardHeader, own toggle row on GroupedRow, CardChoices), AppIcon (fallback tile)
- [x] ui/menu/BackMenu.kt — dock popup list (DockPopupRow + favicon)
- [x] ui/menu/BrowserMenu.kt — menu root (SheetRows), ProtectionsRow, NavRow (44dp BarField pill), NavIcon, OpenInAppRow (own row)
- [x] ui/menu/DockPopup.kt — popup surface (r16 Dock shadow 12, scale-from 0.85, tween in/out, tap-outside), DockPopupRow
- [x] ui/menu/DownloadPrompt.kt — card (CardHeader + CardIconTile + CardChoices)
- [x] ui/menu/DuplicateDownloadPrompt.kt — card (own header, 50dp r9 thumb/FileGlyph, inline rename field with drawn underline, SheetRows)
- [x] ui/menu/FilePrompt.kt — non-visual (file picker intents)
- [x] ui/menu/LinkMenu.kt — card (own link header, SheetRows, LinkImage fade)
- [x] ui/menu/LoginPrompts.kt — LoginChips (own chips), LoginSheet (own header, own rows), SaveLoginCard, Initial avatar, Radio
- [x] ui/menu/PagePrompts.kt — prompt cards (PromptTitle/Message/Field, NoMoreDialogs, CheckMark, Buttons, ChoiceList rows, TimeSelection, MonthGrid, YearStep, ColorPicker)
- [x] ui/menu/PermissionPrompt.kt — card (CardHeader, 2 secondaries + primary)
- [x] ui/menu/SignOutConfirm.kt — Confirm card (headline + text + CardChoices)
- [x] ui/menu/SiteSettings.kt — sheet page (own back header + favicon, SheetRows, DestructiveButton)
- [x] ui/menu/TabMenu.kt — dock popup items (MenuIconTile + 15sp Medium)
- [x] ui/menu/TranslatePage.kt — sheet page (SheetRows, Working sweep bar, LanguagePicker own header, TranslateOffer, QuietLink, sizeLabel)
- [x] ui/menu/UBlockPage.kt — UBlockRow (SheetRow), UBlockPage panel (GroupedRow group)
- [x] ui/overlays/LibraryOverlays.kt — wiring (rememberPresence + slideUpPage for Downloads/History)
- [x] ui/overlays/LinkCardOverlay.kt — wiring, AnimatedContent card morph (inline spring)
- [x] ui/overlays/LoginOverlays.kt — wiring
- [x] ui/overlays/MenuOverlays.kt — wiring (menu sheet pages, DockMenus)
- [x] ui/overlays/PermissionOverlays.kt — wiring
- [x] ui/overlays/SettingsOverlays.kt — wiring, settings slide (hand-rolled Animatable presence)
- [x] ui/overlays/SpacesSettings.kt — wiring
- [x] ui/overlays/TourOverlays.kt — wiring
- [x] ui/theme/Brand.kt — brand gradient (BrandHorizontal, brandOutline, BrandSpinner)
- [x] ui/theme/Theme.kt — theme (KoanTheme, private/normal palettes, SpaceColors)
- [x] ui/theme/Tokens.kt — all tokens (palette Light/Dark/Dusk/Night, per-feature token objects, Motion)
- [x] ui/theme/Type.kt — typography (Body, KoanTypography, TypeTokens, KoanType headline/title/largeTitle)
- [x] ui/icons/KoanIcons.kt — icons (stroked/solid/ring builders + 5 inline builders)
- [x] ui/icons/ZenIcon.kt — space icon (vector/emoji/zia)
- [x] ui/icons/ZiaIcons.kt — icon data helper
- [x] ui/tour/HeroThanks.kt — hero picture (gradient ring, shine)
- [x] ui/tour/SignInScene.kt — drawn scene (brand mist spots, hand-rolled clock)
- [x] ui/tour/TourContent.kt — data (cards, versions)
- [x] ui/tour/TourOverlay.kt — own bottom sheet (scrim, r32 Dock, swipeDownToClose, hand-rolled presence), TourPage, TourPill, PhoneFrame, PageDots, TourButton, titleGlow
- [x] ui/tour/TourVideo.kt — video clip view
- [x] ui/tour/Welcome.kt — welcome motion (toy springs), backdrop, vortex, sparkles, lightSweep
- [x] ui/tour/WhatsNewScenes.kt — hero scenes, heroClock, shine, widget pill literals
- [x] ui/update/UpdateStrip.kt — strip (mark r6, text button no ripple, close 40/16, own swipe-down)
- [x] ui/start/StartPage.kt — start page (presence fade, swipeDownToDismiss, ContinueCard Glass r16 + 40dp r10 Base tile)
- [x] ui/signin/MozillaSignIn.kt — non-visual (WebView bridge)
- [x] ui/signin/PairingWeb.kt — non-visual (pairing WebView)
- [x] ui/signin/SignInPages.kt — Choice page, FloatingK (hand-rolled clock), brandGlow, ChoiceCard, FromComputer, Step, WebPage, SwitchLink
- [x] ui/signin/SignInScan.kt — ComputerScan (notice bubbles, white link w/ shadow), ScanStep
- [x] ui/signin/SignInScreen.kt — screen (64dp header w/ close, progress line, 2 notice bubbles, "Connecting" pill, OutdatedWebView)
- [x] ui/scan/AimBrackets.kt — draw helper (corner brackets)
- [x] ui/scan/QrScanner.kt — camera (non-visual mostly)
- [x] ui/scan/ScanLook.kt — scanner chrome (black bg, top/bottom fades, top bar 56 close 48/24, ScanText), ScanTokens (outside Tokens.kt)
- [x] ui/KoanRoot.kt — root (status strip fade, drawer scrim + blur, tap-outside drawer, toast host, sign-in slide hand-rolled, lock cover)
- [x] ui/KoanOverlays.kt — overlays state + wiring, inline MB format
- [x] ui/OverviewMotion.kt — overview drag/settle (Motion.Overview, PagerTokens.COMMIT_FRACTION)
- [x] ui/SystemBars.kt — insets helper (topSafe, topSafePadding)
- [x] ui/DisplayRefresh.kt — RefreshBooster (display mode)

### Inventory

### surfaces (cards / grouped blocks)
- SheetGroup — sheet/SheetKit.kt:44 — fillMaxWidth, clip r18 (SharedTokens.GroupRadius), GroupedRow
- AppLinkPrompt toggle group — menu/AppLinkPrompt.kt:51-57 — clip r18 GroupedRow, same as SheetGroup + row inline
- UBlockPage panel — menu/UBlockPage.kt:69-70 — clip r18 GroupedRow
- LinkImage frame — menu/LinkMenu.kt:181-182 — clip r18 GroupedRow (image)
- SheetSpaceSwitcher strip — settings/SheetSpaceSwitcher.kt:79-80 — clip r18 GroupedRow
- DayCard — kit/ListPage.kt:108 — clip r18 (DownloadTokens.GroupRadius=Shared), Card fill, padding RowInset
- dayRowShape — kit/ListPage.kt:123 — per-row top/bottom r18 rounding for lazy lists
- AccountCard — settings/SettingsScreen.kt:323-335 — clip r22 (SettingsTokens.CardRadius), Card, brandOutline unless failing, padding 16
- About "Built to pair" card — settings/AboutPage.kt:75-82 — clip r22, Card, padding 16
- ImportPage ResultCard — settings/ImportPage.kt:135-148 — clip r22, Card, padding 16
- ImportPage PreviewCard — settings/ImportPage.kt:152-162 — clip r22, Card, padding 16
- ChoiceCard (sign-in) — signin/SignInPages.kt:168-177 — clip r22 (SignInTokens.ChoiceRadius), Card, 1dp CardBorder border
- FromComputer scan frame — signin/SignInPages.kt:237-238 — clip r28 (ScanRadius), Card
- ContinueCard — start/StartPage.kt:160-165 — clip r16, Glass, padding 12
- Copied-link box — start/StartPage.kt:140 — clip r16, Glass
- PhoneFrame — tour/TourOverlay.kt:350-362 — r30 Card + CardBorder border + shadow 20 (black .18), inner GroupedRow
- SelectionBar — kit/Selection.kt:169-177 — 64dp, r20, Card
- Toast card — kit/KoanToast.kt:255-261 — r16, Primary fill (+ brandOutline when moment)
- Notice bubble ×3 — see "notices" below
**Verdict:** settings cards (AccountCard, About, ResultCard, PreviewCard) = duplicate (same chain clip r22 → Card → padding 16). SAFE-MERGE: add `Modifier.settingsCard()` (fillMaxWidth().clip(RoundedCornerShape(SettingsTokens.CardRadius)).background(Card)) + padding at the call site; About/ResultCard/PreviewCard identical pixels; AccountCard keeps its brandOutline/clickable between background and padding.
**Verdict:** r18 GroupedRow block (SheetGroup vs AppLinkPrompt, UBlockPage, SheetSpaceSwitcher, LinkImage) = duplicate. SAFE-MERGE: UBlockPage panel and SheetSpaceSwitcher strip → `SheetGroup(modifier)` (same clip/fill; SheetGroup adds fillMaxWidth, check call sites already fill). LinkImage keeps own (image clip, deliberate).
**Verdict:** ChoiceCard r22 + border vs settings cards = deliberate (sign-in page, on Base, border for contrast). Continue/Copied (r16 Glass) vs settings card (r22 Card) = drifted (radius/fill). NEEDS-VISUAL-DECISION.

### notices (sign-in)
- replacing notice — signin/SignInScreen.kt:266-277 — Text 14sp TextPrimary, fillMaxWidth, padding 12, clip r16 Notice, padding 14
- tap-to-dismiss notice — signin/SignInScreen.kt:337-346 — Box (not fillMaxWidth) same chain + clickable, Text inside
- scan notices — signin/SignInScan.kt:66-77 — identical to SignInScreen:266-277
- "Connecting…" pill — signin/SignInScreen.kt:350-360 — same chain but CircleShape, centred row
**Verdict:** duplicate. SAFE-MERGE: SignInScreen:266-277 and SignInScan:66-77 → one `SignInNotice(text, modifier)` in signin (identical pixels). The clickable Box one (no fillMaxWidth) and the circle pill = drifted shape/width → keep or NEEDS-VISUAL-DECISION.

### backgrounds (page base, washes, glows)
- brandWash — kit/BrandWash.kt:15-30 — 3 radial spots Pink(0.1w,0.15h) Violet(0.55w,0.05h) Blue(0.95w,0.3h), radius 0.75h, alpha param
- settingsWash — settings/SettingsKit.kt:63 — brandWash(320dp, .20 light / .16 dark)
- Base+settingsWash chain — kit/ListPage.kt:70-71; kit/PageHeader.kt:97-98 (CollapsingBar surface); settings/SettingsScreen.kt:157-158 (screen) and :172 (each pushed page i>0); settings/PasswordsPage.kt:197-198 (selection header)
- titleGlow (tour) — tour/TourOverlay.kt:424-427 — brandWash(240dp, .16/.12 × card factor)
- brandGlow (sign-in K) — signin/SignInPages.kt:151-165 — 3 radial spots around centre, radius 0.95·min, breathing alpha .30/.38
- SignInScene mist — tour/SignInScene.kt:108-112 — 3 radial spots Pink/Violet/Blue alpha .13/.16 at fixed fractions
- welcomeBackdrop — tour/Welcome.kt:256-263 — full linear brand gradient + dark dim .14
- RefinedHero tile — tour/WhatsNewScenes.kt:131-135 — linear brand gradient + dark dim (WELCOME_DIM_DARK) + white radial highlight
- StartPage base — start/StartPage.kt:98 — Base (no wash)
- SignInScreen base — signin/SignInScreen.kt:220 — Base (no wash)
- ScanLook — scan/ScanLook.kt:58-73 — Black + top/bottom black vertical fades (FADE_ALPHA)
- KoanRoot status strip — KoanRoot.kt:896-902 — Base strip under status bar, alpha Motion.SearchScrim
**Verdict:** Base+settingsWash chain = duplicate ×5. SAFE-MERGE: `Modifier.settingsBackground()` (background(Base).settingsWash(isDark)) in SettingsKit, used by ListPage, CollapsingBar, SettingsScreen (×2), PasswordsPage selection header — identical pixels. NOTE for phase-1 item 2: the Passwords wash comes from SettingsScreen.kt:172 (pushed page bg), the shared CollapsingBar surface (PageHeader.kt:97-98, used by every SettingsPageFrame) and PasswordsPage.kt:197-198; removing it on Passwords only needs a per-page flag through SettingsPageFrame/CollapsingBar, not a kit change.
**Verdict:** 3-spot brand glows (brandWash, brandGlow, SignInScene mist) = drifted (different geometry/alpha/breathing). welcomeBackdrop vs RefinedHero gradient+dim = drifted (same recipe, inline twice). NEEDS-VISUAL-DECISION; at most share a `brandSpots(spots, radius, alpha)` draw helper later.

### blur
- bakeBlur — kit/BakeBlur.kt:16 — RenderEffect blur once into GraphicsLayer, TileMode.Clamp
- drawerBlurs levels + drawerBackdrop — KoanRoot.kt:325-329, :945 — DrawerTokens.Blur 14dp split in DeviceProfile tiers (backdrop impl outside my share)
- SearchCardTokens.BlurRadius 32dp — theme/Tokens.kt (search, outside share); CardTokens.BLUR_SLICE_PX; StackTokens.BlurDp
**Verdict:** single kit implementation in my share; deliberate (different radii per surface).

### scrims
- KoanSheet scrim — sheet/KoanSheet.kt:165 — drawRect(SheetScrim, alpha = state.progress)
- KoanCard scrim — sheet/KoanSheet.kt:250 — identical line
- TourOverlay scrim — tour/TourOverlay.kt:124 — SheetScrim × shown × (1 - drag/height)
- Drawer scrim — KoanRoot.kt:937-941 — DrawerScrim (blur) / DrawerScrimNoBlur, alpha drawer.progress, drawn after content
- ScanLook fades — scan/ScanLook.kt:66,73 — black vertical gradients
- Palette: SheetScrim L #1C1C28@.30 / D black@.50; DrawerScrim L @.16 / D @.45; DrawerScrimNoBlur L @.32 / D @.62; DrawerShadowNoBlur = DrawerScrim values (L .16, D .45) — theme/Tokens.kt:162-165, 214-217
**Verdict:** KoanSheet/KoanCard scrim = duplicate (same file). SAFE-MERGE: private `Modifier.sheetScrim(state)` (identical). TourOverlay = drifted (follows drag; would need SheetState to merge). Palette DrawerShadowNoBlur == DrawerScrim numerically in Light and Dark = deliberate (different roles) — leave.

### shadows / elevation
- Segmented pill — settings/SettingsKit.kt:239 — shadow 2dp (SegmentShadow)
- UpdateChip — settings/AboutPage.kt:130 — shadow 1dp (ChipShadow)
- Passwords FAB — settings/PasswordsPage.kt:181 — shadow 6dp circle
- DockPopup — menu/DockPopup.kt:112 — shadow 12dp r16
- SpacesPage reorder lift — settings/SpacesPage.kt:208 — shadowElevation 12dp × shadowPart, scale 1.02
- PhoneFrame — tour/TourOverlay.kt:355 — shadow 20dp, ambient/spot black .18 (literal)
- Toggle knob — kit/KoanToggle.kt:74-85 — drawn radial gradient 3dp, black .22
- PullTokens.CardShadows / SearchCard shadows / StackTokens.LiftShadow 16 — theme/Tokens.kt (outside share callers)
**Verdict:** drifted: no elevation scale (1, 2, 6, 12, 12, 16, 20 dp ad hoc); Spaces lift (0.02 / 12dp) vs stack lift (StackTokens 0.03 / 16dp) though SpacesTokens comment says "the stack's lift". NEEDS-VISUAL-DECISION. PhoneFrame's black .18 literal → could become a token (pixel-identical, SAFE-MERGE trivial).

### shapes / corner radii (tokens)
- 28dp: CardTokens.Radius, SheetTokens.CardRadius, PullTokens.CardRadius, DrawerTokens.TopRadius, SignInTokens.ScanRadius, TourTokens.IconTileRadius — theme/Tokens.kt
- 32dp: SheetTokens.TopRadius (KoanSheet, TourOverlay) — vs DrawerTokens.TopRadius 28 (drawer is a sheet)
- 22dp: SettingsTokens.CardRadius, SignInTokens.ChoiceRadius
- 20dp: SelectionTokens.BarRadius, SearchCardTokens.Radius, PrivateTokens.EmptyIconRadius
- 18dp: SharedTokens.GroupRadius (+aliases Sheet/Download/Search), DrawerTokens.PinnedRadius, PrivateTokens.NoticeRadius
- 16dp: ToastTokens.Radius, TabMenuTokens.Radius, SheetTokens.TileRadius, StartPageTokens.ContinueRadius, SignInTokens.NoticeRadius, FirstRunTokens.AppIconRadius
- 14dp: SettingsTokens.RowRadius, DrawerTokens.EssentialRadius
- 12dp: SpacesTokens.IconTileRadius, PromptTokens.FieldRadius, SettingsTokens.SegmentRadius
- 10dp: DownloadTokens.FileTileRadius, StartPageTokens.ContinueTileRadius, OverviewTokens.SpaceIconRadius, SignInTokens.BracketRadius
- 9dp: SheetTokens.RowIconRadius (MenuIconTile 30dp, CardIconTile 40dp, AppIcon, DuplicateDownload 50dp thumb)
- 6dp: UpdateStripTokens.MarkRadius (22dp mark, also 20dp UpdateRow icon), PromptTokens.CheckRadius
- Circle: buttons, fields, chips, toggles, check marks, avatars
- Inline RoundedCornerShape: ~45 call sites rebuild the same shapes per composition (e.g. SettingsScreen:325, AboutPage:75/126, ImportPage:144/159, SheetKit:48/102/137, CardHeader:60)
**Verdict:** deliberate as role tokens, but drifted where the same element type differs: 40dp icon tiles r9 (CardIconTile) vs r10 (FaviconTile, Continue tile); sheet top r32 vs drawer r28; app-icon mark r6 at 22dp and 20dp. NEEDS-VISUAL-DECISION. SAFE-MERGE (no pixels): hoist repeated `RoundedCornerShape(token)` into shared `val` shapes (e.g. `Shapes.Group`, `Shapes.SettingsCard`) — pure allocation/code dedupe.

### colours
- Palette — theme/Tokens.kt:127-385 (Light/Dark/Dusk/Night)
  - Light Primary == TextPrimary == #1C1C1E; Light FieldHint == TextSecondary == #66666B; Light Dock == Card == SegmentPill == #FFF; Light DimColor == Base #F5F5F7; Light FocusRing == SearchCards.ring #B4B4BA; Light CardBorder == SearchCards.edge #E4E4EA
  - Light GroupedRow #F2F2F5 vs BarField #F1F1F4 (1 step apart); Dark Glass == BarField == CardBorder == white@.08, GroupedRow white@.07
  - Night Glass == BarField #14FFFFFF
- PrivateTokens track colours — theme/Tokens.kt:1931-1938 — TrackOffLight #86868B vs palette ToggleOff Light #848489 (near-dup); TrackOnLight #4B3FD6 == Dusk.PrivateAccent/FocusRing; MaskOnLight #2E2399 == Dusk.PrivateInk; MaskOffLight #6E6E73 == Light.Icon; TrackOffDark == MaskOffDark #636366
- PullTokens.ArcLight — theme/Tokens.kt (Pull) — own pink→blue stops (#F25D9B…#5487F1) vs BrandTokens Pink #FF5FA2 / Blue #4F8DFF
- SignInSceneTokens — LidLight #E4E4EA == Light.CardBorder; CodeLight #1C1C1E == TextPrimary
- PromptTokens.Swatches — 12 iOS system colours (deliberate, <input type=color> presets)
- FileTileTokens — per-type colours (deliberate)
- WidgetHero pill — tour/WhatsNewScenes.kt:243-244 — dark #2C2C31 (≈ Card #2C2C2E), light white, borders white@.08 / black@.06 literal
- ThanksHero ring — tour/HeroThanks.kt:29 — literal greys
- OfflineHero — tour/WhatsNewScenes.kt:162-163 — Amber/WarmPink literals
- Selection/check fills: Primary (SelectionCheck, Radio, CheckMark, MonthGrid chosen)
- Dot colours: AccountCard attention dot Attention (6dp), SyncDot, UpdateStrip dot (7dp, outside)
**Verdict:** palette coincidences = deliberate (separate roles can diverge). Drifted: PrivateTokens.TrackOffLight vs ToggleOff (2 units), Light BarField vs GroupedRow (1 unit), PullTokens.ArcLight vs BrandTokens, WidgetHero #2C2C31 vs Card. NEEDS-VISUAL-DECISION (tiny pixel changes). SAFE-MERGE (pixel-identical): PrivateTokens.TrackOnLight → reference `KoanPalette.Dusk.PrivateAccent`, MaskOnLight → Dusk.PrivateInk (same literal values).

### bars (page bars, headers, bottom bars)
- PageBar — kit/PageHeader.kt:36-69 — 56dp, padding 20, back KoanIconButton 56/24 CenterStart, title KoanType.title(22) in weight Box with alpha lambda, trailing
- CollapsingBar — kit/PageHeader.kt:78-113 — PageBar over Base+wash surface fading with scroll + hairline
- SelectionHeader — kit/Selection.kt:104-138 — 56dp, padding 20, close KoanIconButton 56/24 CenterStart, "N selected" KoanType.title(22) weight 1f, "Select all" text button
- SheetHeader — sheet/SheetKit.kt:151-161 — 52dp, back 52/22, title headline(17)
- SiteSettings header — menu/SiteSettings.kt:62-77 — height 52+10, back 52/22, favicon 40, headline(17) + lock line
- LanguagePicker header — menu/TranslatePage.kt:220-227 — back 32/18 (TranslateTokens.Close), gap 5, headline(18)
- SignIn header — signin/SignInScreen.kt:223-241 — 64dp, close 44/20, title KoanType.title(17) + 13sp subtitle
- ScanLook top bar — scan/ScanLook.kt:85-95 — 56dp, close 48/24 white
- TourOverlay Skip row — tour/TourOverlay.kt:154-156 — 44dp, TourButton "Skip"
- ListPage bottom bar — kit/ListPage.kt:83-99 — KoanField + DestructiveButton Clear on Card, crossfade with selection bar
- SelectionBar — kit/Selection.kt:169 — see surfaces
- UpdateStrip — update/UpdateStrip.kt:42-90 — dock strip (mark, text, Update, close)
**Verdict:** PageBar vs SelectionHeader = duplicate scaffold (same height, padding, 56/24 button, title style, weight). SAFE-MERGE: give PageBar `icon`/`iconDescription` params and render SelectionHeader as PageBar(icon = Close, title = "N selected", trailing = Select all) — identical pixels (PageBar's title Box has alpha 1).
**Verdict:** SheetHeader vs SiteSettings header vs LanguagePicker header = drifted (52/22 vs 52/22 + extra 10dp height vs 32/18 + 18sp). SiteSettings could use SheetHeader + a leading slot only if height drift accepted. NEEDS-VISUAL-DECISION. SignIn (64, close 44/20) and Scan (56, 48/24) top bars = drifted from PageBar (56, 56/24). NEEDS-VISUAL-DECISION.

### sheets / cards / popups
- KoanSheet — sheet/KoanSheet.kt:132-218 — Dock, top r32, handle, scrim, push parallax 0.3, Motion.SheetPush, keyboard lift
- KoanCard — sheet/KoanSheet.kt:226-280 — floating Dock card r28, margin 10, padding 20, slides with SheetState
- SheetState engine — sheet/SheetState.kt:38-246 — detents, Motion.Drawer, fling decay
- TourOverlay sheet — tour/TourOverlay.kt:88-195 — own 92% sheet: scrim, Dock r32 top, own drag-to-close (awaitVerticalTouchSlop + verticalDrag), Motion.Sheet, own presence
- DockPopup — menu/DockPopup.kt:48-119 — r16 Dock shadow 12, scale 0.85→1 with tween 160/120, transform origin at the button
- Settings full screen — settings/SettingsScreen.kt:151-197 + overlays/SettingsOverlays.kt:123-128,288 — slide-up page, own page stack
- ListPage pages (History/Downloads) — overlays/LibraryOverlays.kt:56,99 — rememberPresence + slideUpPage
- Sign-in full screen — KoanRoot.kt:1301-1303, 1375-1377 — own Animatable + derivedStateOf + inline translationY
**Verdict:** page-stack parallax = duplicate code: KoanSheet.kt:207-210 and SettingsScreen.kt:166-171 (translationX = width × (f ≥ 0 ? f : f × PUSH_PARALLAX), alpha 0 past 1). SAFE-MERGE: `GraphicsLayerScope.pushedPage(i, pos)` or `Modifier.pushedPage { i - nav.pos }` in sheet/ — identical.
**Verdict:** sign-in slide = duplicate of kit slideUpPage + Presence. SAFE-MERGE: KoanRoot.kt:1301-1303 → `rememberPresence(signingIn, Motion.Sheet)` and :1375-1377 → `Modifier.slideUpPage { signIn.progress }` — identical motion.
**Verdict:** SettingsOverlays slide (Animatable + LaunchedEffect + derivedStateOf + reset after close) = duplicate of rememberPresence. SAFE-MERGE (careful): `rememberPresence(settingsOpen, Motion.Sheet)` + `LaunchedEffect(presence.composed) { if (!composed) settingsNav.reset() }` — same timing (reset when progress hits 0).
**Verdict:** TourOverlay own sheet = drifted from KoanSheet (own drag, own scrim, fixed 92% height, pager inside). Its presence part (TourOverlay.kt:89-91) is a pure duplicate of rememberPresence(open, Motion.Sheet): SAFE-MERGE for that part only; the sheet itself NEEDS-VISUAL-DECISION.

### rows
- SheetRow — sheet/SheetKit.kt:63-90 — 50/58dp, padding 12, MenuIconTile 30 + 12, RowTexts 16/12, Soon or trailing
- SheetToggleRow — sheet/SheetKit.kt:177 — SheetRow + KoanToggle
- SettingsRow — settings/SettingsKit.kt:150-190 — rowArea (±12 inset, r14 ripple), 54/62dp, glyph 20 + 14, RowTexts 16/12, value 14sp, chevron 20 after 6dp
- SettingsToggleRow — settings/SettingsKit.kt:263 — SettingsRow + KoanToggle
- LibraryRowFrame — kit/LibraryRow.kt:46-86 — Card bg + selectionWash, padding 12, SettingsDivider, combinedClickable + hold haptic, vertical 12, check
- SiteRow (Passwords) — settings/PasswordsPage.kt:251-282 — rowArea w/ long click + wash, 54/62dp, SiteIcon 20 + 14, inline title Medium 16 + subtitle 12 (== RowTexts), value 14, chevron 20 / SelectionCheck
- DockPopupRow — menu/DockPopup.kt:122-131 — 48dp, padding 16
- TabMenu MenuItem — menu/TabMenu.kt:38-45 — DockPopupRow + MenuIconTile(GroupedRow) + 15sp Medium
- BackMenu row — menu/BackMenu.kt:42-52 — DockPopupRow + favicon 18 + 15sp normal
- OpenInAppRow — menu/BrowserMenu.kt:259-276 — own Row = SheetRow layout (50dp, padding 12, 30dp leading, 12 gap, 16sp Medium ellipsis, RowChevron) with AppIcon instead of MenuIconTile, inside SheetGroup
- AppLinkPrompt "Always" row — menu/AppLinkPrompt.kt:50-63 — own Row 50dp padding 12, 16sp NORMAL weight + KoanToggle
- LoginSheet account row — menu/LoginPrompts.kt:113-125 — 58dp, padding 12, Initial 26 + 12, 16sp normal, Radio
- ChoiceList option — menu/PagePrompts.kt:419-446 — min 50dp, r12 clip, chosen GroupedRow fill, 16sp normal/SemiBold, check 18
- NoMoreDialogs row — menu/PagePrompts.kt:323-337 — r12 clip, padding 8, CheckMark + 14sp
- LanguagePicker rows — menu/TranslatePage.kt:250-262 — SheetRow with combinedClickable modifier on top (+hold haptic)
- SpacesPage reorder row — settings/SpacesPage.kt:200-245 — SettingsRow inside lift layer
- ContinueCard row — start/StartPage.kt:159-188 — padding 12, 40dp tile + 12, 15sp Medium / 13sp
- AccountCard row — settings/SettingsScreen.kt:337-369 — avatar 44, 16sp SemiBold / 12sp, chevron 20
**Verdict:** SheetRow vs SettingsRow = deliberate (sheet vs page metrics, documented in tokens).
**Verdict:** SiteRow text block = duplicate of RowTexts. SAFE-MERGE: SiteRow's Column (PasswordsPage.kt:267-272) → `RowTexts(site, subtitle, true, Color.Unspecified, RowTitleSize, RowSubtitleSize)` — identical.
**Verdict:** OpenInAppRow = duplicate of SheetRow with a custom leading. SAFE-MERGE: add `leading: (@Composable () -> Unit)?` to SheetRow (as SettingsRow has) and use SheetRow(…, leading = { AppIcon(app.icon, RowIconBox) }) { RowChevron() } — identical (same height/padding/gap/text style).
**Verdict:** AppLinkPrompt "Always" row vs SheetGroup{SheetToggleRow} = drifted (title weight Normal vs Medium). NEEDS-VISUAL-DECISION.
**Verdict:** long-press + hold haptic wrapper duplicated: LibraryRow.kt:68-73, PasswordsPage.kt:259, TranslatePage.kt:252, SpacesPage.kt:221. SAFE-MERGE (behaviour-identical): `fun withHold(view, f)` / `Modifier.koanLongClick` helper in kit.
**Verdict:** LoginSheet/ChoiceList/NoMoreDialogs rows = deliberate (selection lists with radio/check), but their 16sp Normal vs SheetRow Medium = drifted. NEEDS-VISUAL-DECISION.

### row parts (chevrons, values, check marks, icon tiles)
- RowChevron — sheet/SheetKit.kt:118 — ChevronRight 18dp TextSecondary
- SettingsRow chevron — settings/SettingsKit.kt:184-187 — Spacer 6 + ChevronRight 20dp TextSecondary
- SiteRow chevron — settings/PasswordsPage.kt:274-279 — Spacer 6 + ChevronRight 20dp
- AccountCard chevron — settings/SettingsScreen.kt:368 — ChevronRight 20dp (no spacer)
- RowValue — sheet/SheetKit.kt:112 — 14sp TextSecondary 1 line
- SettingsRow value — settings/SettingsKit.kt:179-182 — 14sp TextSecondary (or "Soon" disabled)
- SiteRow value — settings/PasswordsPage.kt:273 — identical to SettingsRow value
- SoonLabel — sheet/SheetKit.kt:124-126 and SettingsRow "Soon" — settings/SettingsKit.kt:179 — dead path (phase-1 item 4)
- Check marks: SelectionCheck kit/Selection.kt:208 (22dp circle, 1.5dp TextSecondary ring, animated Primary fill, ✓14); Radio menu/LoginPrompts.kt:171 (22dp circle, 2dp ToggleOff ring, Primary fill, ✓14, no anim); CheckMark menu/PagePrompts.kt:340 (22dp r6 square, 2dp ring TextSecondary/Primary, ✓16); trailing ✓ icons EnginesPage.kt:46, SettingsScreen.kt:390/394, TranslatePage.kt:255, PagePrompts.kt:444 (glyph sizes 20/18)
- Icon tiles: MenuIconTile sheet/SheetKit.kt:98 (30dp r9, fill param, glyph 18); CardIconTile kit/CardHeader.kt:56 (40dp r9 GroupedRow, glyph 20); AppIcon fallback menu/AppLinkPrompt.kt:72-83 (size param r9 GroupedRow, glyph 18); FaviconTile kit/LibraryRow.kt:90 (40dp r10 GroupedRow, favicon 24); Continue tile start/StartPage.kt:168-174 (40dp r10 Base, favicon 24); DuplicateDownload thumb menu/DuplicateDownloadPrompt.kt:91-104 (50dp r9 GroupedRow, FileGlyph); FileTypeTile kit/FileTypeTile.kt:31; TourPage icon tile tour/TourOverlay.kt:244 (96 r28 GroupedRow); Spaces Tile settings/SpaceSheet.kt:234 (46 r12 + ring)
**Verdict:** settings chevron ×3 = duplicate. SAFE-MERGE: `SettingsChevron()` (Spacer 6 + 20dp icon) used by SettingsRow and SiteRow; AccountCard has no spacer (keep or accept). Settings vs sheet chevron 20 vs 18 = deliberate (metrics).
**Verdict:** value text: SiteRow value = SAFE-MERGE into a `SettingsValue(text)` shared with SettingsRow (identical).
**Verdict:** three check-mark styles = drifted (ring width/colour/shape, animation). NEEDS-VISUAL-DECISION.
**Verdict:** AppIcon fallback (size 30) = duplicate of MenuIconTile(Open, true, GroupedRow). SAFE-MERGE only if MenuIconTile gets a size param (pixels identical at 30 and 40 since glyph 18 r9 both). 40dp tiles r9 vs r10 = drifted (NEEDS-VISUAL-DECISION). DuplicateDownload neutral FileGlyph thumb vs Downloads' coloured FileTypeTile = drifted (NEEDS-VISUAL-DECISION).

### pills / chips
- KoanChip — kit/KoanChip.kt:29 — 34dp circle GroupedRow, glyph 14 TextSecondary, 14sp Medium, ring 2dp TextPrimary when selected
- LoginChips chips — menu/LoginPrompts.kt:69-93 — 34dp circle Card fill, Initial 26 + 8, 14sp normal; key chip 34dp round Card
- UpdateChip — settings/AboutPage.kt:117-147 — 30dp circle Card + shadow 1, glyph 13, 13sp SemiBold
- TourPill — tour/TourOverlay.kt:327-343 — 50dp circle GroupedRow, padding 28, icon 20, 16sp Medium (button-sized)
- ChoiceCard "recommended" badge — signin/SignInPages.kt:196-210 — Primary circle, 11sp
- Segmented — settings/SettingsKit.kt:218-259 — 40dp r12 Glass track, inset 3, chosen pill SegmentPill + shadow 2, 14sp Bold/Medium, no slide animation
- DragHandle — kit/DragHandle.kt:17 — 36×4 circle DrawerHandle, 8dp from top
- NavRow address pill — menu/BrowserMenu.kt:216-245 — 44dp circle BarField, lock 14, 16sp Medium
- SignIn "Connecting" pill — signin/SignInScreen.kt:350-360 — circle Notice
- Chip token sets: SearchTokens (34/14sp/ring 2), SettingsTokens (30/13sp/shadow 1), DownloadTokens (32/13sp), SearchFieldTokens (28/14sp/border 1), PrivateTokens (24/12sp) — theme/Tokens.kt
**Verdict:** chips = drifted (5 sizes, 3 fills: GroupedRow / Card / Card+shadow, weights Medium/normal/SemiBold). NEEDS-VISUAL-DECISION. LoginChips sits above the keyboard on the page (Card fill for contrast) = deliberate fill, weight drifted.
**Verdict:** TourPill vs SecondaryButton(leading) = drifted (Medium vs SemiBold). NEEDS-VISUAL-DECISION.

### tiles
- SheetTile — sheet/SheetKit.kt:130 — weight 1, 66dp r16 GroupedRow, glyph 22, 13sp label
- Spaces Tile — settings/SpaceSheet.kt:234-255 — 46dp, r12 (or circle for swatches), ring 2 + gap 3 when chosen, fill brush
- EmojiTile / Choice / Swatch — settings/SpaceIconTab.kt:125,142; settings/SpaceColourTab.kt:133 — all via Tile
- MonthGrid tile — menu/PagePrompts.kt:576-597 — r12 clip, Primary when chosen else GroupedRow, 16sp
- ColorPicker swatch — menu/PagePrompts.kt:626-634 — circle, ring 3dp TextPrimary chosen / 1dp GroupedRow
**Verdict:** chosen-state: Spaces Tile ring 2dp TextPrimary (and KoanChip ring 2dp) vs ColorPicker ring 3dp (PromptTokens.SwatchRing) vs MonthGrid filled Primary = drifted. NEEDS-VISUAL-DECISION. Spaces tiles all share Tile = good.

### icon buttons
- KoanIconButton — kit/IconButton.kt:22 — the one implementation; size pairs used: PageBar/SelectionHeader 56/24, SheetHeader & SiteSettings 52/22, NavIcon 48/24, ScanLook close 48/24, SignIn close 44/20, DuplicateDownload pencil 44/20, UpdateStrip close 40/16, LanguagePicker back 32/18, TranslateOffer close 32/14.4 (RowGlyph×0.8), field clear 32/16
- Passwords FAB — settings/PasswordsPage.kt:174-188 — 56dp circle Primary + shadow 6, plus 20 OnPrimary (own Box, not KoanIconButton)
- LoginChips key chip — menu/LoginPrompts.kt:69-76 — own round clickable Box
- YearStep — menu/PagePrompts.kt:603-610 — own 44dp circle clickable Box with text glyph
**Verdict:** one component, but back/close sizes drifted (back: 56/24, 52/22, 32/18; close: 48/24, 44/20, 40/16, 32/14.4, 32/16). NEEDS-VISUAL-DECISION. TranslateOffer `SheetTokens.RowGlyph * 0.8f` = ad-hoc size (14.4dp), token missing.

### buttons (incl. text buttons)
- KoanButton family — kit/Buttons.kt:34-103 — 50dp circle, padding 28, 16sp SemiBold (Quiet Medium), Primary/Secondary/Destructive/Quiet
- CardChoices / CardCancel — kit/Buttons.kt:112-134 — side-by-side choices, gap 10
- PermissionPrompt — menu/PermissionPrompt.kt:58-62 — Row of 2 SecondaryButtons (paddingH 0, gap 10) + PrimaryButton full width, column gap 10
- PagePrompts Buttons (3 choices) — menu/PagePrompts.kt:368-375 — same Row of SecondaryButtons + Spacer(10) + PrimaryButton
- ImportPage PreviewCard — settings/ImportPage.kt:180-183 — QuietButton "Cancel" + PrimaryButton side by side, gap 6 (breaks the "no text-only Cancel" CardChoices rule)
- TourButton — tour/TourOverlay.kt:401-421 — own 50dp pill, fill lerps Primary→white with welcome progress, BasicText color lambda
- TourPill — see chips
- Toast action — kit/KoanToast.kt:278-287 — full-height text button OnPrimary 15sp SemiBold
- UpdateStrip "Update" — update/UpdateStrip.kt:75-84 — text button, no ripple, 14sp SemiBold
- "Select all" — kit/Selection.kt:126-135 — TextPrimary 14sp SemiBold, circle ripple, pad 10/8
- SelectionDayHeader "Select all/Deselect" — kit/Selection.kt:152-162 — 13sp SemiBold
- TextLink — kit/TextLink.kt:16 — TextSecondary, normal weight, circle ripple; used by RowAction (PasswordsPage.kt:402) and QuietLink (TranslatePage.kt:337)
- SwitchLink — signin/SignInPages.kt:298-310 — TextSecondary 14sp Medium, circle ripple, pad 16/12
- Scan "Use email and password" — signin/SignInScan.kt:94-105 — white 14sp Medium + shadow (ScanText style rebuilt inline)
**Verdict:** PermissionPrompt vs PagePrompts.Buttons 3-choice layout = duplicate. SAFE-MERGE: kit `CardStackedChoices(others, primary, interactive)` (row of SecondaryButtons paddingH 0 gap 10, then 10dp, then full-width PrimaryButton) used by both; callers keep their own top spacer — identical pixels.
**Verdict:** ImportPage QuietButton Cancel vs CardChoices = drifted (text-only cancel, gap 6 vs 10). NEEDS-VISUAL-DECISION.
**Verdict:** TourButton = deliberate (welcome colour lerp). Text buttons = drifted (5 styles: TextSecondary normal / Medium, TextPrimary SemiBold 14 / 13, with or without ripple). NEEDS-VISUAL-DECISION. Scan link vs ScanText = duplicate style rebuilt inline; SAFE-MERGE only if ScanText gains a fontWeight param (identical pixels).

### fields
- KoanFieldFrame / KoanField — kit/KoanField.kt:50-118 — 50dp circle Glass, padding 18, glyph 20 + 12, 16sp, clear 32/16
- settings Field (label + field + note) — settings/EnginesPage.kt:119-147 — 13sp SemiBold label, KoanField, 12sp note
- PromptField — menu/PagePrompts.kt:295-320 — KoanFieldFrame + TextFieldValue (documented use)
- NameField — settings/SpaceSheet.kt:199-230 — KoanField
- DuplicateDownload rename — menu/DuplicateDownloadPrompt.kt:110-131 — BasicTextField headline(18) with drawn 1dp TextSecondary underline
- NavRow address pill — menu/BrowserMenu.kt:216 — tap target that looks like a field (44dp BarField)
**Verdict:** consistent (one frame); rename field = deliberate (inline edit of a title). Field label 13sp SemiBold == SettingsSection text style (minus padding) → see text styles.

### text styles
- KoanType.headline/title/largeTitle — theme/Type.kt:56-68 — used for card titles (18), sheet headers (17), page bars (22), large titles (34), sign-in title (17 via title), app name (30)
- Card title headline(18): PromptTitle PagePrompts.kt:280, Confirm SignOutConfirm.kt:36, LoginSheet LoginPrompts.kt:106, SaveLoginCard :143, TranslatePage :136/:226, CardHeader :43, DuplicateDownload :109, MonthGrid year :567
- Card subtitle: CardHeader text 14sp (CardTextSize) vs LoginSheet/SaveLoginCard subtitle 12sp (RowSubtitleSize) — LoginPrompts.kt:107,145
- LinkMenu header title — menu/LinkMenu.kt:107-114 — raw 16sp SemiBold (not headline)
- Settings "card title" raw 16sp SemiBold: AccountCard SettingsScreen.kt:355-358, About AboutPage.kt:87, ResultCard ImportPage.kt:138-141, PreviewCard :166-169, Passwords empty PasswordsPage.kt:132
- Section titles: SettingsSection SettingsKit.kt:121 (13 SemiBold TextSecondary, top 22 bottom 4); Field label EnginesPage.kt:131 (13 SemiBold); SheetSectionTitle SheetKit.kt:165 (12 Medium); ChoiceList group PagePrompts.kt:409-415 (12 SemiBold); LanguagePicker heading TranslatePage.kt:244 (12 SemiBold); StartPage "Continue" StartPage.kt:157 (13 Medium); TourOverlay "What's new" (15 Medium)
- Secondary body: EmptyLine kit/EmptyLine.kt:12 (14 TextSecondary); ImportPage.Note ImportPage.kt:130 (14 TextSecondary — identical); SettingsFootnote (12, top 6); Field note (12); TranslationPage text (14)
- Row title: RowTexts kit/RowContent.kt:19 (Medium); LibraryRowTitle/Subtitle kit/LibraryRow.kt:101-115 (same values as RowTexts at settings sizes); SiteRow inline; TabMenu 15 Medium; BackMenu 15 normal; Continue 15 Medium / 13
- Toast 15sp normal / SemiBold with detail; ScanText 15 white + shadow
- Typography body: Type.kt:22 Body 16sp 1.33em
**Verdict:** ImportPage.Note == EmptyLine. SAFE-MERGE: Note(text) → EmptyLine(text) — identical.
**Verdict:** settings card title raw (16 SemiBold ×5) = duplicate. SAFE-MERGE: `SettingsCardTitle(text)` (TextPrimary RowTitleSize SemiBold) — identical.
**Verdict:** Field label == SettingsSection style without padding = duplicate style. SAFE-MERGE: share a `sectionTitleStyle` TextStyle (identical).
**Verdict:** section titles in sheets (12 Medium vs 12 SemiBold ×2) = drifted. NEEDS-VISUAL-DECISION. Card subtitle 14 vs 12 = drifted (LoginSheet/SaveLoginCard could be CardHeader). NEEDS-VISUAL-DECISION. LinkMenu title 16 SemiBold vs headline 18 = drifted/deliberate (link header is denser). NEEDS-VISUAL-DECISION.
**Verdict:** LibraryRowTitle/Subtitle vs RowTexts = duplicate values; merge depends on Downloads/History call sites (outside share) — flag for audit B.

### dividers / hairlines
- KoanDivider — kit/KoanDivider.kt:16 — default thickness `1.dp` literal (not SharedTokens.Hairline), CardBorder
- SettingsDivider — settings/SettingsKit.kt:143 — KoanDivider(thickness = Hairline)
- SheetDivider — sheet/SheetKit.kt:56 — KoanDivider(inset 12×2+30)
- CollapsingBar hairline — kit/PageHeader.kt:116-125 — drawLine CardBorder × fade
- ChoiceList separator — menu/PagePrompts.kt:417 — Box 1dp GroupedRow (not CardBorder)
- DuplicateDownload underline — menu/DuplicateDownloadPrompt.kt:123-128 — drawLine TextSecondary
- 1dp literals elsewhere: SearchCardTokens.Edge, SearchFieldTokens.ChipBorder, PullTokens.CardHighlightWidth, SignInTokens.CardBorder (=Hairline alias)
**Verdict:** KoanDivider default `1.dp` → SharedTokens.Hairline = SAFE-MERGE (identical). ChoiceList separator colour GroupedRow vs CardBorder = drifted (NEEDS-VISUAL-DECISION). 1dp literal tokens → alias SharedTokens.Hairline = SAFE-MERGE (identical).

### spacing
- Hairline used as spacing unit: SettingsTokens.Divider × 4/6/8/10/12 — SettingsKit.kt:127,185; SettingsScreen.kt:217,240,250,371,375,377,378; PasswordsPage.kt:274,403; AboutPage.kt:63,91; TranslationPage.kt:60,76; SheetTokens.Divider×4 SiteSettings.kt:70; ×2 as ring width PagePrompts.kt:347; Selection.kt:161 bottom Divider×4
- Token arithmetic as ad-hoc sizes: SheetTokens.TileLabelGap×2 (lock gap, BrowserMenu.kt:229); SearchTokens.ChipGap/2 and Favicon−ChipGap/2 (LoginPrompts.kt:76,174); RowSubtitleSize×0.7 (DuplicateDownload:101); RowIconBox+Gap (40dp) and RowIconBox+Gap×2 (50dp) for tiles/favicons (CardHeader:59, AppLinkPrompt:46, LoginPrompts:103/139, SiteSettings:64, DuplicateDownload:92); RowGlyph+Divider×2 (CardIconTile glyph 20); TourTokens.TitleGap×1.5 (TourPill gap)
- Literal: StackStylePage.kt:28,44 `8.dp`
- Sheet content padding: SheetTokens.Padding 14 / Gap 10 repeated per page (SpaceSheet.kt:118-122, SiteSettings.kt:55-59 identical Column chain)
- Page padding: SettingsTokens.Padding 20 (PageBar, SelectionHeader, SettingsPageFrame, ListPage bottom, Passwords SelectionBar)
**Verdict:** drifted: hairline-as-spacing means a hairline change would move layouts. SAFE-MERGE (pixel-identical): introduce small spacing tokens (e.g. Space4/6/8/10/12) and replace `Divider * n`; replace derived 40dp/50dp tile sizes with named tokens; StackStylePage `8.dp` → token. SpaceSheet vs SiteSettings sheet-page Column chain = duplicate → SAFE-MERGE `Modifier.sheetPagePadding()`.

### motion — springs / tweens (tokens)
- Identical specs under different names (theme/Tokens.kt): (d1, k520) ToggleTokens.Spring :502, SwipeTokens.Back :1362, Motion.SheetPush :1875; (d1, k700) Motion.Press :1840, Motion.Toast :1878, Motion.SearchScrim = Toast :1882; (d1, k600) Motion.Lift :1858, FolderChevron :1872, Overview :1887; (d1, k500) SwipeReturn :1857, Drop :1859; (d1, k420) Motion.Drawer :1862, CardSlot (CARD_SLOT_STIFFNESS) :1855, BarTokens.SearchMorph :974; (d1, k400) TabSwipe; (d1, k380) Sheet; (d1, k300) PagerSettle; (d1, k260) PullTokens.SlideBack; (d1, k140) SearchFieldTokens.Flow; (d1, k800) DockSettle; (d1, k900) ScrubHighlight
- Toy springs (<1): BarTokens.TranslateIn (0.6, 500) :965; PullTokens.KLockBack (0.5, 700) :1628; TourTokens POP (0.5, 380), K_RISE (0.6, 120) — used Welcome.kt:121,130; StackTokens.LAND_DAMPING 0.8
- Inline spring: overlays/LinkCardOverlay.kt:137 — spring(1f, CARD_SLOT_STIFFNESS) for SizeTransform (IntSize, so Motion.CardSlot<Float> can't be reused)
- Tweens/durations: 120 (Motion.FADE_QUICK_MS, TabMenuTokens.OUT_MS); 140 (ThumbTokens.FADE_MS, PageTokens.COVER_FADE_MS, Motion.SPACE_MODE_FADE_MS, BarTokens.TRANSLATE_OUT_MS); 160 (Motion.FADE_MS, PagerTokens.PAGE_APPEAR_MS, PrivateTokens.EMPTY_FADE_MS, TabMenuTokens.IN_MS, SwipeTokens.OUT_MS); 180 (SELECTION_FADE_MS in kit/ListPage.kt:104, StartPageTokens.FADE_OUT_MS, SheetTokens.IMAGE_FADE_MS, Motion.FLY_OFF_MS); 220 (Motion.FADE_SLOW_MS, SignInTokens.FADE_MS, SheetTokens.CARD_MORPH_MS, PasswordTokens.COLOUR_MS)
- Animated selection colours with default spring: SelectionCheck fill + selectionWash (kit/Selection.kt:210,227 animateColorAsState default)
- Segmented — no animation (pill jumps)
**Verdict:** identical springs = deliberate (role names, tuned separately; phase-1 item 1 retargets ToggleTokens.Spring, KLockBack, TranslateIn to the toy token). Do not merge. LinkCardOverlay inline spring = deliberate (type), could be a `SpringSpec<IntSize>` token next to CardSlot (SAFE-MERGE, identical).
**Verdict:** equal tween durations = deliberate role knobs; SAFE-MERGE (identical, code only): move SELECTION_FADE_MS (kit) and the toast LEAVE_SINK/LEAVE_SHRINK and ScanTokens (scan/ScanLook.kt:140) into Tokens.kt for discoverability. Selection animateColorAsState default spec = drifted from Motion tokens (NEEDS-VISUAL-DECISION, tiny).

### motion — presence / show-hide
- rememberPresence — kit/Presence.kt:36,60 — the kit way
- Users: KoanToastHost (KoanToast.kt:122), DockPopup (DockPopup.kt:59), LibraryOverlays (:56,:99), StartPage (StartPage.kt:81), KoanRoot tray (KoanRoot.kt:1044)
- Hand-rolled: TourOverlay.kt:89-91 (Animatable + LaunchedEffect animateTo Motion.Sheet + derivedStateOf visible); SettingsOverlays.kt:123-128 (same + reset); KoanRoot.kt:1301-1303 (same, Motion.Sheet); KoanRoot.kt:238 overviewVisible (OverviewMotion, gesture-driven: deliberate)
- slideUpPage — kit/MotionKit.kt:92 — used by Settings/Downloads/History; KoanRoot.kt:1375-1377 inline copy
**Verdict:** duplicate. SAFE-MERGE: TourOverlay and KoanRoot sign-in → rememberPresence(open, Motion.Sheet) (+ slideUpPage for sign-in); SettingsOverlays → rememberPresence + reset effect. Identical motion.

### motion — idle clocks
- frameClock — kit/MotionKit.kt:37
- heroClock — tour/WhatsNewScenes.kt:87-93 — animationsOff + float state (stillAt) + looped frameClock
- SignInScene clock — tour/SignInScene.kt:52-59 — exact copy of heroClock(T.LOOP_MS, T.STILL_MS)
- FloatingK clock — signin/SignInPages.kt:108-114 — same but unbounded (no loop), still = STILL_CLOCK
- WelcomeMotion.run — tour/Welcome.kt:136-138 — unbounded clock
- `remember { animationsOff(context) }` instead of kit rememberAnimationsOff(): TourOverlay.kt:98, SignInScene.kt:53, SignInPages.kt:109, WhatsNewScenes.kt:89 (also player files outside share)
**Verdict:** duplicate. SAFE-MERGE: SignInScene clock → heroClock(T.LOOP_MS, T.STILL_MS) (identical); the 4 `remember { animationsOff(context) }` → rememberAnimationsOff() (identical). FloatingK: deliberate (unbounded) but could be heroClock with a huge loop — leave.

### motion — light sweeps / shines
- shine — tour/WhatsNewScenes.kt:106-121 — band 0.4w, alpha 0.75 (param), diagonal full height, SrcAtop
- lightSweep — tour/Welcome.kt:350-365 — band 0.35w, alpha 0.7, shallower diagonal, SrcAtop
- Translate Working sweep — menu/TranslatePage.kt:269-284 — BrandHorizontal segment 0.35w sweeping a Glass track, tween 1100 linear restart
- BrandSpinner — theme/Brand.kt:38-62 — rotating sweep arc
**Verdict:** shine vs lightSweep = drifted (band, angle, alpha). NEEDS-VISUAL-DECISION (or SAFE if shine gains band/angle params and lightSweep calls it with its own values — code-only, identical; acceptable SAFE-MERGE).

### gestures
- sheetDrags — sheet/KoanSheet.kt:294-320 — awaitSlop + dragUntilUp, outside tap closes, fling 600dp/s, tick on detent change
- TourOverlay swipeDownToClose — tour/TourOverlay.kt:197-225 — awaitVerticalTouchSlopOrCancellation + verticalDrag, commit 0.25 or fling 600dp/s, spring back Motion.Sheet
- swipeDownToDismiss — kit/SwipeDown.kt:9 — detectVerticalDragGestures, fires once past threshold (StartPage 64dp, overview 48dp)
- UpdateStrip swipe — update/UpdateStrip.kt:47-58 — detectVerticalDragGestures, dismiss on end past height/3, no follow
- Toast swipe — kit/KoanToast.kt:204-241 — detectDragGestures, follows finger, x past 0.3w / y past 0.6h / fling 800dp/s
- SwipeRow — kit/SwipeRow.kt:51 — draggable horizontal, commit 0.4w or 655dp/s, damped nudge 36dp
- Spaces reorder — settings/SpacesPage.kt:215-232 — detectDragGesturesAfterLongPress, hold + tick
- SheetSpaceSwitcher glide — settings/SheetSpaceSwitcher.kt:105 — pointerInput scrub
- Tap-outside dismiss: DockPopup.kt:66-75 and KoanRoot.kt:959-967 (awaitFirstDown().consume(); dismiss) — same as kit blockTouches + callback
- Touch eater: blockTouches kit/BlockTouches.kt:9; TourOverlay.kt:126 (awaitFirstDown(requireUnconsumed=false) without consume); StartPage.kt:106 (first touch → keyboard away)
- pressScale — kit/MotionKit.kt:57 (Motion.Press 0.92) — no user in my share besides definition
- Long-press haptics — see rows
**Verdict:** tap-outside = duplicate. SAFE-MERGE: kit `Modifier.tapToDismiss(onTap)` (= blockTouches + call) for DockPopup and KoanRoot drawer — identical behaviour.
**Verdict:** vertical swipe-to-dismiss ×4 (sheetDrags, TourOverlay, swipeDownToDismiss, UpdateStrip) + Toast = drifted (follow vs threshold, commit fractions 0.25 / 1/3 / 0.3, fling 600 / 800). NEEDS-VISUAL-DECISION (behaviour). Commit/fling tokens: SheetTokens.COMMIT_FRACTION 0.25 == PagerTokens.COMMIT_FRACTION 0.25 (deliberate, comment says "as the pager"); FlingVelocity 600 (Sheet) == BarTokens.OverviewFling 600, PagerTokens 500, Toast/Stack 800, SwipeRow 655 = drifted.

### haptics
- KoanHaptics — kit/KoanHaptics.kt — tick/hold/confirm/notch; used consistently (toggle tick, sheet detent tick, row hold, swipe confirm, reorder hold+tick, switcher tick)
**Verdict:** single implementation; no raw performHapticFeedback in my share.

### helpers
- copyText / KoanClipboard — kit/KoanClipboard.kt:21; PasswordsPage.copy wrapper :413 (copyText + onCopied) — fine
- byte size formatting — menu/TranslatePage.kt:340 sizeLabel ("%.0f MB" / KB); settings/TranslationPage.kt:64 inline "%.0f MB"; KoanOverlays.kt:265 inline "%.0f MB" (downloads/DownloadsScreen.kt:424 "%.1f MB" outside share)
- masking — menu/LoginPrompts.kt:46 masked() (username, ••••) vs data/AccountStore.kt:83 maskedEmail (stars) — deliberate (different purpose/shape)
- lerp — settings/GlideLayout.kt:111 private lerp(a,b,t) == androidx.compose.ui.util.lerp (used in TourOverlay)
- plural — settings/ImportPage.kt:187 (only one)
- deviceAuth / authenticate — kit/DeviceAuth.kt:15; settings/PasswordsPage.kt:422 (thin launcher) — fine
- topSafePadding — SystemBars.kt:25 — single
- Star path data — icons/KoanIcons.kt:80-97 — Star and StarFilled repeat the same 10-point path; StarFilled builds its own ImageVector (stroke 2) instead of solid() (stroke 1.5)
- ImageVector builders — icons/KoanIcons.kt: stroked (2.0 round), solid (1.5), ring (2.6 + head 1.2); ReplayFilled :358 repeats ring's two-path recipe inline
**Verdict:** MB formatting = duplicate. SAFE-MERGE: make TranslatePage.sizeLabel internal (e.g. kit `megabytes(bytes)`) and use it in TranslationPage.kt:64 and KoanOverlays.kt:265 — identical for ≥1 MB values (those sites only show MB; check they never pass <1 MB, else "KB" text appears — behaviour change, so keep the "%.0f MB" branch only).
**Verdict:** GlideLayout lerp → androidx.compose.ui.util.lerp = SAFE-MERGE (identical).
**Verdict:** Star path = SAFE-MERGE: one private `starPath: PathBuilder.() -> Unit` used by both (StarFilled keeps its stroke 2). ReplayFilled = drifted from ring() (different arc) → deliberate.

### pages (scaffolds)
- SettingsPageFrame — settings/SettingsKit.kt:72 — scroll column, large title collapsing into CollapsingBar
- ListPage — kit/ListPage.kt:44 — fixed PageBar, list, bottom search bar
- StackStylePage / PullStylePage — settings/StackStylePage.kt:21,37 — identical bodies (load lab, SettingsSection "Look", Box(RowInset){Column{Spacer 8.dp; Segmented}})
**Verdict:** StackStylePage vs PullStylePage = duplicate. SAFE-MERGE: one private `LabStylePage(title, load, entries, selected, select)` (dev-only pages, identical pixels).

### tokens placement (meta)
- Tokens outside Tokens.kt: ScanTokens (scan/ScanLook.kt:140), SELECTION_FADE_MS (kit/ListPage.kt:104), LEAVE_SINK/LEAVE_SHRINK (kit/KoanToast.kt:248-249), STEP_DOT_ALPHA (signin/SignInScan.kt), SECTORS/SLASH_IN (SpaceColourTab), WAIT_PROGRESS/ZEN_TOP_WAIT_MS (KoanRoot.kt:1405-1411)
- Stale KDoc: theme/Tokens.kt:387 "A Zen space colour → its small accent" sits above SharedTokens (belongs to SpaceColorTokens)
**Verdict:** SAFE-MERGE (code-only): move ScanTokens and the kit consts into Tokens.kt; fix the misplaced KDoc.

### SAFE-MERGE list (pixel- and behaviour-identical)
1. Base+settingsWash chain ×5 → `Modifier.settingsBackground()` (ListPage.kt:70, PageHeader.kt:97, SettingsScreen.kt:157/172, PasswordsPage.kt:197).
2. Page push parallax → shared `pushedPage` layer helper (KoanSheet.kt:207-210, SettingsScreen.kt:166-171).
3. Hand-rolled presences → rememberPresence (TourOverlay.kt:89-91, KoanRoot.kt:1301-1303 + slideUpPage at :1375, SettingsOverlays.kt:123-128 with reset effect).
4. SignInScene clock → heroClock (SignInScene.kt:52-59); 4× `remember { animationsOff(context) }` → rememberAnimationsOff().
5. Sign-in notice bubble ×2 → SignInNotice (SignInScreen.kt:266-277, SignInScan.kt:66-77).
6. PageBar / SelectionHeader → one bar with icon param (PageHeader.kt:36, Selection.kt:104).
7. SiteRow text column → RowTexts; SiteRow value + chevron → shared SettingsValue/SettingsChevron with SettingsRow (PasswordsPage.kt:267-279, SettingsKit.kt:179-187).
8. OpenInAppRow → SheetRow with a new `leading` slot (BrowserMenu.kt:259).
9. Settings cards (About, ResultCard, PreviewCard; AccountCard partly) → `Modifier.settingsCard()` + `SettingsCardTitle`.
10. PermissionPrompt + PagePrompts.Buttons 3-choice → kit `CardStackedChoices`.
11. Tap-outside dismiss (DockPopup.kt:66, KoanRoot.kt:959) → kit `tapToDismiss`.
12. Long-press + hold haptic wrapper ×4 → kit helper.
13. ImportPage.Note → EmptyLine; Field label → SettingsSection text style.
14. KoanSheet/KoanCard scrim line → private sheetScrim; SpaceSheet/SiteSettings sheet-page padding chain → helper.
15. Small code-only: KoanDivider default → SharedTokens.Hairline; 1dp literal tokens → Hairline alias; `Divider * n` spacing → spacing tokens; StackStylePage/PullStylePage → one generic lab page; GlideLayout lerp → compose lerp; Star path shared; MB formatting shared (MB branch only); PrivateTokens.TrackOnLight/MaskOnLight → Dusk palette refs; ScanTokens and kit consts → Tokens.kt; LinkCardOverlay inline IntSize spring → token; UBlockPage panel / SheetSpaceSwitcher strip → SheetGroup.

## Part B: overview, bar, browser, search, history, downloads, player, privacy, other screens
Read-only, branch night/refactor. Line numbers are approximate (±2) and point at the start of each construct.

### Checklist

- [x] ui/bar/AddressRow.kt — bars, fields, icon buttons, chips, motion (SearchMorph, TranslateIn, default spring), progress arc, brand gradient (find ring, update dot), text styles
- [x] ui/bar/BarGestures.kt — gestures (kit awaitSlop/dragUntilUp), haptics
- [x] ui/bar/CleanTap.kt — gestures (cleanTap, holdPress, slop loops)
- [x] ui/bar/DrawerBackdrop.kt — blur (baked-level crossfade)
- [x] ui/bar/KeyboardSlide.kt — helpers (IME insets)
- [x] ui/bar/KoanBar.kt — bars, surfaces (dock), shadows (gradient), colours (dock pick), motion (DockSettle, load line easing), helpers (OFFSCREEN_PX)
- [x] ui/bar/SearchRing.kt — brand gradient ring
- [x] ui/bar/SpaceDrawer.kt — tiles, rows, chevron motion, dots, page placement, helpers (ago)
- [x] ui/bar/SpaceScrub.kt — motion (ScrubHighlight, Overview)
- [x] ui/bar/TrayPaths.kt — shapes (paths), shadows (setShadowLayer)
- [x] ui/bar/WorkspaceSwitcher.kt — pills, gestures, text styles
- [x] ui/browser/BrowserScreen.kt — backgrounds, gestures, page transforms
- [x] ui/browser/ClosingPage.kt — shapes, shadows (raw elevation), image preview
- [x] ui/browser/DockState.kt — motion (DockSettle)
- [x] ui/browser/Fullscreen.kt — helpers (system bars), non-visual
- [x] ui/browser/LayoutWatch.kt — non-visual
- [x] ui/browser/NestedScrollRelay.kt — non-visual
- [x] ui/browser/PageCover.kt — image preview, placeholder, fade motion
- [x] ui/browser/PageFit.kt — non-visual
- [x] ui/browser/PullBackdrop.kt — backgrounds (arc gradient), shadows (BlurMaskFilter), blur (cssBlur), motion (KLockBack, frame loop)
- [x] ui/browser/PullGeometry.kt — helpers (geometry)
- [x] ui/browser/PullLab.kt — helpers (lab prefs)
- [x] ui/browser/PullMachine.kt — non-visual
- [x] ui/browser/PullRefresh.kt — gestures, rubber band, progress arc, shadows (Modifier.shadow), motion (SlideBack)
- [x] ui/browser/PullSpin.kt — non-visual (physics)
- [x] ui/browser/PullTiming.kt — non-visual
- [x] ui/browser/StatusLab.kt — helpers (lab prefs)
- [x] ui/browser/StoreState.kt — helpers (observeSlice)
- [x] ui/browser/SystemAutofillView.kt — non-visual
- [x] ui/browser/TabSwipe.kt — motion (TabSwipe), gestures (NeighbourDrag)
- [x] ui/browser/TranslateCue.kt — helpers (siteCore)
- [x] ui/browser/TranslateOfferHost.kt — sheets (KoanCard), helpers (site from host)
- [x] ui/downloads/DoneRowDetail.kt — non-visual
- [x] ui/downloads/DownloadFilter.kt — non-visual
- [x] ui/downloads/DownloadRingState.kt — non-visual
- [x] ui/downloads/DownloadsScreen.kt — rows, text styles, chips, icon buttons, progress bar, list motion (none)
- [x] ui/history/ClearDataCard.kt — sheets (kit)
- [x] ui/history/HistoryActions.kt — helpers (siteOf)
- [x] ui/history/HistoryGroups.kt — non-visual
- [x] ui/history/HistoryScreen.kt — rows (kit), chevron motion, list motion, helpers (time)
- [x] ui/overview/CardHero.kt — shapes, shadows (shadowElevation), hairline
- [x] ui/overview/CardTitle.kt — non-visual
- [x] ui/overview/DepthCurve.kt — non-visual
- [x] ui/overview/DepthStack.kt — gestures (hand-rolled slop/drag), blur (BlurEffect steps), shadows, shapes (CardShape), motion (SwipeReturn, Lift, Drop)
- [x] ui/overview/Favicon.kt — tiles (favicon), colours (letter palette), motion (local fade)
- [x] ui/overview/FirstRun.kt — surfaces (brandOutline card/pill), buttons (kit)
- [x] ui/overview/GhostSpace.kt — surfaces (canvas card copy)
- [x] ui/overview/OverviewScreen.kt — backgrounds, colours (base pick), page placement, motion, hit area
- [x] ui/overview/SpacePage.kt — text styles, icon buttons (kit), badges, gestures, motion
- [x] ui/overview/SpacePager.kt — motion (PagerSettle), gestures (NeighbourDrag)
- [x] ui/overview/SpaceTitle.kt — tiles
- [x] ui/overview/StackBand.kt — rubber band
- [x] ui/overview/StackLab.kt — helpers (lab prefs), shadows, colours (literals)
- [x] ui/overview/StackLabShadows.kt — shadows (dropShadow, gradient), shapes (CardShape)
- [x] ui/overview/StackState.kt — motion (land spring inline, fling/snap frame loops, CardSlot, fly-off)
- [x] ui/overview/TabCard.kt — surfaces (card), blur crossfade, scrims (dim), shapes, text styles, icon buttons (close), placeholder, dots
- [x] ui/player/FullscreenOrientation.kt — non-visual
- [x] ui/player/Immersive.kt — helpers (system bars)
- [x] ui/player/NativeTracks.kt — non-visual
- [x] ui/player/NativeVideo.kt — non-visual
- [x] ui/player/PlayerInsets.kt — helpers (insets)
- [x] ui/player/PlayerModel.kt — helpers (host from URL)
- [x] ui/player/PlayerNotice.kt — helpers (file name decode)
- [x] ui/player/PlayerParts.kt — surfaces (playerPanel), icon buttons (PlayerDisc), gestures (pressable), spinner, menu rows, chips, dividers, progress track, text styles
- [x] ui/player/PlayerTaps.kt — non-visual
- [x] ui/player/PlayerTokens.kt — colours, shapes, motion tokens outside Tokens.kt
- [x] ui/player/PlayerTracks.kt — non-visual
- [x] ui/player/StandalonePlayer.kt — scrims, sheets (DeleteCard), buttons (CardButton), motion (open/close), system bars
- [x] ui/player/Subtitles.kt — non-visual
- [x] ui/player/VideoFiles.kt — helpers (file label decode)
- [x] ui/player/VideoPlayer.kt — scrims, blur (mist), shadows (halo), pills, gestures, motion (inline spring :1132, pops)
- [x] ui/player/WebPlayer.kt — helpers (siteOf)
- [x] ui/privacy/PrivateAtmosphere.kt — backgrounds (gradients, glows), colours (literals), helpers (clipRectSafe, prefs)
- [x] ui/privacy/PrivateFlip.kt — motion (hand-rolled spring, frame loop, knob tween)
- [x] ui/privacy/PrivateParts.kt — toggles, chips, pills, buttons, tiles, notices, text styles
- [x] ui/privacy/PrivateUnlock.kt — non-visual
- [x] ui/root/IntentEffects.kt — non-visual
- [x] ui/root/PlayerActions.kt — helpers (host from URL)
- [x] ui/root/PrivateSwitch.kt — non-visual
- [x] ui/root/RootState.kt — non-visual
- [x] ui/search/CopiedLinkRow.kt — rows, icon discs, text styles
- [x] ui/search/CopiedLink.kt — non-visual
- [x] ui/search/CopiedLinkState.kt — non-visual
- [x] ui/search/FieldLayout.kt — helpers (geometry)
- [x] ui/search/PickerMorph.kt — motion (local tweens), tiles (SharedTile), helpers (span, OFFSCREEN_PX)
- [x] ui/search/SearchBackdrop.kt — blur (bakeBlur, cssToRadius), scrims
- [x] ui/search/SearchCardRows.kt — rows, tiles, buttons ("Open"), chips, text styles, local tokens
- [x] ui/search/SearchCards.kt — surfaces (StackCardBox), shadows (dropShadow), list motion (local tweens/spring), touch eaters
- [x] ui/search/SearchField.kt — non-visual
- [x] ui/search/SearchSheet.kt — scrims (presence), touch eater, tiles (EngineTile), chips (kit)
- [x] ui/search/SearchState.kt — non-visual

### Inventory

### surfaces

- Dock — ui/bar/KoanBar.kt:180-200 — drawWithCache, dockPath round rect, fill lerps normal/private palette .Dock
- Tab card — ui/overview/TabCard.kt:109,212 — Card bg + CardRim/border(Hairline, CardHairline, CardShape)
- Ghost card (canvas copy of the tab card) — ui/overview/GhostSpace.kt:60-94 — drawRoundRect radius*s, Card fill, CardStrip header, CardHairline stroke
- Hero card in flight — ui/overview/CardHero.kt:241-261 — graphicsLayer HeroClip + Card bg + hairline drawRoundRect
- Search result card — ui/search/SearchCards.kt:260 — dropShadow + clip RoundedCornerShape(SearchCardTokens.Radius 20) + card bg + border(Edge)
- First-run connect card — ui/overview/FirstRun.kt:44 (compact pill), :63 (full card) — Card bg + brandOutline
- Private search notice — ui/privacy/PrivateParts.kt:162 — RoundedCornerShape(NoticeRadius 18), Card + PrivatePill
- Player panel — ui/player/PlayerParts.kt:80 playerPanel — clip + bg PanelNoBlur + 1dp Stroke border; re-drawn by hand in PlayerMenu :272-288 (drawRoundRect + 1dp stroke, for the morph)
- **Verdict:** deliberate (each surface has its own geometry: dock path, stack card, search card, player always-dark). GhostSpace and CardHero re-draw the TabCard look by hand for performance (canvas / flight). drifted: GhostSpace vs TabCard (the canvas copy must be kept in sync by hand). NEEDS-VISUAL-DECISION: none needed now; flag GhostSpace as a sync risk only.

### backgrounds

- Page host background — ui/browser/BrowserScreen.kt:336 — Base, or Black in fullscreen; status strip drawRect Base :343
- Overview background — ui/overview/OverviewScreen.kt:200,264,315 — normalBase/privateBase pick, private edge gradient, page fade drawRect
- Pull backdrop — ui/browser/PullBackdrop.kt:127 — arc gradient ArcLight/ArcDark
- Private atmosphere — ui/privacy/PrivateAtmosphere.kt:57-68 — vertical gradient + radial glows, Color literals 0xFF7864FF/0xFF9A6CFF/0xFF4B3BE0/0xFF8050E8, raw dp 20/280/220/260/200/320/170
- Player background — ui/player/StandalonePlayer.kt:173 — PlayerTokens.Background (black), alpha backdrop
- **Verdict:** deliberate (different screens). drifted: PrivateAtmosphere colours and sizes are literals outside Tokens.kt. NEEDS-VISUAL-DECISION: none (moving the literals into tokens without changing values is a token chore, not a merge).

### colours (palette picks, literals outside Tokens.kt)

- Dock colour pick normal (Light/Dark) vs private (Night/Dusk) — ui/bar/KoanBar.kt:180
- Base colour pick, same branch logic — ui/overview/OverviewScreen.kt:200
- Letter-tile palette, 8 Color literals — ui/overview/Favicon.kt:44
- LabTokens Color literals (Ink 0xFF1C1C30, alphas) — ui/overview/StackLab.kt:95-134
- PlayerTokens Color literals (always-dark player) — ui/player/PlayerTokens.kt:28-38,80
- PrivateToggle knob shadow Color.Black 0.12/0.13 — ui/privacy/PrivateParts.kt:87-88
- Seek glow white 0.22/0.10 — ui/player/VideoPlayer.kt:579-581; halo white 0.16 — VideoPlayer.kt:1226
- **Verdict:** KoanBar:180 and OverviewScreen:200 are duplicate (same "which palette for normal/private + light/dark" choice). SAFE-MERGE: one `paletteFor(private, dark)` helper used by both (each still reads its own field, .Dock or .Base). Literals: deliberate for the player (own dark palette, already gathered in PlayerTokens); drifted for Favicon/StackLab/PrivateAtmosphere/PrivateParts (not in Tokens.kt). Moving them into Tokens.kt is pixel-identical but not a duplicate merge.

### blur

- Baked blur levels crossfade — ui/bar/DrawerBackdrop.kt:46-51 — kit bakeBlur, alpha crossfade between levels
- Same crossfade idiom — ui/overview/TabCard.kt:169-177 (placeholder) and :437 (screenshot)
- Search backdrop — ui/search/SearchBackdrop.kt:63 — kit bakeBlur; cssToRadius :89 (SIGMA_BIAS 0.5, SIGMA_SCALE 0.57735, min 1, input sigma)
- Pull backdrop — ui/browser/PullBackdrop.kt:142 cssBlur — same constants, min 0.5, input blur/2
- Stack RenderEffect steps — ui/overview/DepthStack.kt:197 — BlurEffect per 0.5dp step, TileMode.Clamp, no SDK guard (caller guards)
- Player mist steps — ui/player/VideoPlayer.kt:906 mistBlurs — BlurEffect per 0.5dp step, TileMode.Decal, SDK guard
- **Verdict:** 
  - cssBlur / cssToRadius: duplicate (same CSS-sigma-to-radius formula). SAFE-MERGE: one helper `cssSigmaToRadius(sigma, min)` in kit (callers pass 0.5 and 1; PullBackdrop keeps its /2). Identical output.
  - Baked-level crossfade (DrawerBackdrop, TabCard x2): duplicate idiom (pick two neighbour levels, alpha by fraction). SAFE-MERGE candidate if the three loops index levels the same way; check each before merging (TabCard loops differ in source bitmap).
  - Stepped BlurEffect arrays (DepthStack vs VideoPlayer): drifted (Clamp vs Decal, guard placement). NEEDS-VISUAL-DECISION if merged with one TileMode (edge pixels change).

### scrims

- Search scrim — ui/search/SearchBackdrop.kt:84 — drawRect blurScrim/flatScrim; presence ui/search/SearchSheet.kt:100 rememberPresence(Motion.SearchScrim)
- Tab card dim overlays — ui/overview/TabCard.kt:183 (body), :299 (header) — layer alpha + bg(dimColor)
- Player top/bottom scrims — ui/player/VideoPlayer.kt:552-566 — verticalGradient black SCRIM_TOP/BOTTOM_ALPHA
- Player delete-card scrim — ui/player/StandalonePlayer.kt:281 — Background.copy(alpha 0.5f) literal, tap outside dismisses
- Caption scrim — ui/player/VideoPlayer.kt:1269 — CaptionScrim + RoundedCornerShape(6.dp) literal
- **Verdict:** deliberate (each tied to its surface). TabCard :183 and :299 are the same overlay code twice: SAFE-MERGE into one private `Modifier.dim(alpha, colour)` in TabCard.kt. Others: leave. StandalonePlayer 0.5f and CaptionText 6.dp literals: token chores.

### shadows

- Dock shadow as a vertical gradient — ui/bar/KoanBar.kt:200 (DockShadow, DockShadowHeight); no-blur drawer shadow :207
- Search tray shadow — ui/bar/TrayPaths.kt:176 — Paint.setShadowLayer(TopShadowBlur, TopShadowY)
- Search card shadow — ui/search/SearchCards.kt:260 — Modifier.dropShadow(Shadow(blur, y))
- Pull card shadows — ui/browser/PullBackdrop.kt:149 — Paint + BlurMaskFilter
- Pull indicator — ui/browser/PullRefresh.kt:258 — Modifier.shadow(Elevation 4, CircleShape)
- Closing page — ui/browser/ClosingPage.kt:48 — shadowElevation 24f*shrink (raw px literal)
- Hero card — ui/overview/CardHero.kt:250 — shadowElevation CardElevation + CardShadowColor
- Stack card — ui/overview/DepthStack.kt:619 — shadowElevation lift*LiftShadow + CardShadowColor + StackLab.adjust
- Lab shadows — ui/overview/StackLabShadows.kt:54 (dropShadow Cast), :71 (ContactRise gradient), :108 (Thickness)
- Seek label halo — ui/player/VideoPlayer.kt:1221 — BlurMaskFilter white 0.16, raw 20/28dp, Paint allocated per draw
- Player menu — ui/player/PlayerParts.kt:273 — shadowElevation MenuShadow/2*m
- PrivateToggle knob — ui/privacy/PrivateParts.kt:83-89 — two drawCircle black 0.12/0.13 offsets 1.5/0.5dp
- **Verdict:** drifted (seven techniques: gradient, setShadowLayer, dropShadow, BlurMaskFilter, Modifier.shadow, shadowElevation, hand-drawn circles). ClosingPage 24f is a raw px value where CardHero/DepthStack use CardElevation: the closing page and the hero card should cast the same shadow. NEEDS-VISUAL-DECISION: one card-shadow recipe for ClosingPage/CardHero/DepthStack; one "soft glow" helper for PullBackdrop/VideoPlayer halo (both BlurMaskFilter, could share a cached Paint builder without pixel change: SAFE-MERGE only for the Paint construction, not for values).

### shapes

- CardShape = RoundedCornerShape(CardTokens.Radius) — ui/overview/TabCard.kt:224, ui/overview/DepthStack.kt:498, ui/overview/StackLabShadows.kt:37
- Card radius scaled — ui/browser/ClosingPage.kt (Radius*shrink), ui/overview/CardHero.kt:241 (lerp 0→Radius), ui/overview/GhostSpace.kt (radius*s)
- RoundedCornerShape(h/2) instead of CircleShape — ui/privacy/PrivateParts.kt:116 (NotSavedChip), :148 (PrivateDockPill), :220/:256 (private buttons)
- Favicon squircle-ish radius size*0.28f — ui/overview/Favicon.kt:83; same 0.28 in TabCard skeleton :495
- Menu morph shape — ui/player/PlayerParts.kt:491-504 (menuMorphRect/Radius/Shape)
- Player radii PlayerTokens (Pill 22, Replay 28, Bubble 18, Badge 16, Chip 16, Level 30, SeekLabel 36, BottomPill 28, Menu 18) — ui/player/PlayerTokens.kt; literal 6.dp at VideoPlayer.kt:1269 and PlayerParts.kt:425
- **Verdict:** 
  - CardShape x3: duplicate. SAFE-MERGE: one `CardShape` (kit or overview-internal) used by TabCard, DepthStack, StackLabShadows. Identical pixels.
  - RoundedCornerShape(h/2) vs CircleShape: duplicate (a pill with rounded half-height corners is a stadium either way). SAFE-MERGE: use CircleShape (as the kit buttons do). Pixel-identical for a pill whose height equals the shape height.
  - Favicon 0.28 in Favicon.kt and TabCard skeleton: duplicate. SAFE-MERGE: one `faviconShape(size)` / FAVICON_RADIUS_FRACTION constant. (Kit SiteIcon uses 0.24: drifted, NEEDS-VISUAL-DECISION.)

### bars

- Address row + dock + load line — ui/bar/KoanBar.kt, ui/bar/AddressRow.kt — one implementation
- Find bar — ui/bar/AddressRow.kt:1058 — field pill CircleShape BarField + brandOutline (item 3 of tonight's plan removes the outline)
- Load line — ui/bar/KoanBar.kt:343-363 — brand horizontal gradient + white shimmer
- **Verdict:** single implementation each; no duplicates.

### sheets / cards

- Translate offer — ui/browser/TranslateOfferHost.kt:134 — kit KoanCard + SheetState
- Clear data — ui/history/ClearDataCard.kt:31 — kit SheetGroup/SheetToggleRow + CardChoices
- Player delete card — ui/player/StandalonePlayer.kt:277 — own scrim + playerPanel(MenuRadius) + blockTouches + two CardButton
- **Verdict:** deliberate (the player stays dark over video; kit cards follow the app theme). Leave.

### rows

- Library rows (kit) — ui/history/HistoryScreen.kt — LibraryRowFrame + FaviconTile + LibraryRowTitle/Subtitle
- Downloads running row — ui/downloads/DownloadsScreen.kt:297 title Text(RowTitleSize Medium, 1 line, ellipsis) == kit LibraryRowTitle style; :298/:314 subtitle Text(RowSubtitleSize TextSecondary) ≈ LibraryRowSubtitle
- Drawer pinned row — ui/bar/SpaceDrawer.kt:204 — 48dp, Text PinnedTitleSize
- Drawer folder row — ui/bar/SpaceDrawer.kt:235
- Copied link row — ui/search/CopiedLinkRow.kt:29 — 54dp, icon disc 26dp GroupedRow, title 15 Medium + sub 12
- Search rows — ui/search/SearchCardRows.kt:67 (TopHit 68dp), :119 (ItemRow 56dp), :192 (SuggestionRow)
- Search engine tile row — ui/search/SearchSheet.kt:133 — 58dp RoundedCornerShape(GroupRadius 18) GroupedRow
- Player menu rows — ui/player/PlayerParts.kt:335 (PlayerMenuRow), :376 (ChoiceList rows) — MenuRow height, 16dp padding, icon 18 + 12 gap, 15sp Medium
- **Verdict:** 
  - DownloadsScreen title/subtitle vs kit LibraryRowTitle/Subtitle: duplicate. SAFE-MERGE: use LibraryRowTitle/LibraryRowSubtitle (needs a `modifier` parameter on the kit composables, default Modifier). Same style, same pixels; confirm maxLines/overflow match on the subtitle first.
  - PlayerMenuRow and ChoiceList rows: duplicate layout (same Row height/padding/icon/gap/text). SAFE-MERGE: one private `MenuLine(icon, label, …)` in PlayerParts.kt.
  - Search/drawer/copied-link rows: deliberate (each surface sets its own height and type scale per the design doc). Leave.

### pills

- Workspace switcher pill — ui/bar/WorkspaceSwitcher.kt:122 — drawRoundRect h/2, space colours
- Address field pill — ui/bar/AddressRow.kt:438 — CircleShape BarField
- Private dock pill — ui/privacy/PrivateParts.kt:148 — RoundedCornerShape(PillHeight/2) PrivatePill
- Player pills — ui/player/VideoPlayer.kt:957 (TitlePill), :991 (SpeedPill), :1005 (UnlockPill), :1022 (Replay), :1050 (BottomPill), :838 (2x badge) — all playerPanel(RoundedCornerShape(token))
- **Verdict:** deliberate (different surfaces). PrivateDockPill shape: SAFE-MERGE to CircleShape (see shapes). SpeedPill and UnlockPill: same modifier chain (pressScale + playerPanel(PillRadius) + padding), deliberate, tiny; leave.

### chips

- Kit KoanChip — used in ui/search/SearchSheet.kt:218 — ChipHeight 34, GroupedRow, ring when selected
- Shortcut chip — ui/bar/AddressRow.kt:929 — h28 CircleShape Card bg + CardBorder border
- Search space chip — ui/search/SearchCardRows.kt:143 — h26 CircleShape GroupedRow, pad 10, 12sp
- Download filter chip — ui/downloads/DownloadsScreen.kt:334 — h32 CircleShape Primary/Card bg, 13sp, icon RowGlyph*0.8
- Not-saved chip — ui/privacy/PrivateParts.kt:116 — RoundedCornerShape(h/2) PrivatePill, 12 SemiBold
- Player speed chips — ui/player/PlayerParts.kt:309 — RoundedCornerShape(ChipRadius 16), white/Chip, 13sp
- **Verdict:** drifted (heights 34/32/28/26, fills GroupedRow/Card/Primary/PrivatePill, selection by ring vs Primary fill). NEEDS-VISUAL-DECISION: whether DownloadChip becomes KoanChip (selection look changes from Primary fill to ring), and whether the shortcut/space chips share one small-chip size. Player chips: deliberate (dark player).

### tiles

- Kit FaviconTile 40/10 — used by History; kit FileTypeTile — used by ui/downloads/DownloadsScreen.kt:410
- Favicon + letter tile — ui/overview/Favicon.kt:83,116 — radius size*0.28, letter 0.55 Bold
- Space icon tile — ui/overview/SpaceTitle.kt:25 — 32dp radius 10 Glass
- Essentials tile — ui/bar/SpaceDrawer.kt:141 — radius 14 Glass
- Search top-hit icon tile — ui/search/SearchCardRows.kt:67 — 36dp local TOP_ICON_RADIUS 10 GroupedRow; morph twin ui/search/PickerMorph.kt:340 SharedTile (lerp GroupRadius→TOP_ICON_RADIUS)
- Search engine tile — ui/search/SearchSheet.kt:133 — 58dp radius 18 GroupedRow
- Private icon tile — ui/privacy/PrivateParts.kt:284 — 64dp radius 20 PrivatePill
- Page placeholder — ui/browser/PageCover.kt:115 CoverPlaceholder vs ui/overview/TabCard.kt:317 PlaceholderThumbnail — Card bg, favicon + domain text
- **Verdict:** 
  - Icon tiles: drifted (size/radius pairs 32/10, 36/10, 40/10, 64/20; fills Glass/GroupedRow/PrivatePill). NEEDS-VISUAL-DECISION for a shared `IconTile(size, radius, fill)`; TOP_ICON_RADIUS (local) equals the kit FaviconTile radius 10: SAFE-MERGE the constant only.
  - CoverPlaceholder vs PlaceholderThumbnail: duplicate role (empty page = favicon + domain on Card). drifted in sizes (check favicon size and text size). NEEDS-VISUAL-DECISION unless the values turn out equal.

### icon buttons

- Kit KoanIconButton — used in ui/overview/SpacePage.kt:293 (HeaderIcon), ui/search/SearchCardRows.kt:192
- Bar icon — ui/bar/AddressRow.kt:1139 BarIcon — 48dp CircleShape, cleanTap + holdPress (long press), icon 24
- Tabs button — ui/bar/AddressRow.kt:1106 — 48dp CircleShape cleanTap + holdPress, badge
- Round filled button — ui/downloads/DownloadsScreen.kt:395 RoundButton — 36dp CircleShape GroupedRow fill
- Card close button — ui/overview/TabCard.kt:287 — 30dp CircleShape CloseButton
- Sync badge — ui/overview/SpacePage.kt:303 — 36dp CircleShape clickable + dot
- Player disc — ui/player/PlayerParts.kt:104 PlayerDisc — pressScale + playerPanel(CircleShape)
- Private toggle hit area — ui/overview/OverviewScreen.kt:377 — clickable, no indication, tick
- **Verdict:** drifted. BarIcon/TabsButton need hold (kit has none): deliberate. RoundButton (filled) and SyncBadge: NEEDS-VISUAL-DECISION (add a `filled` option to KoanIconButton?). TabCard close: deliberate (inside a card, small). PlayerDisc: deliberate (player surface).

### buttons

- Kit PrimaryButton (50dp, CircleShape, Primary, ButtonTokens.TextSize SemiBold) — used in ui/overview/FirstRun.kt, ui/overview/SpacePage.kt:190
- "New private tab" — ui/privacy/PrivateParts.kt:220 — h48 RoundedCornerShape(h/2) Primary, ButtonTokens.TextSize SemiBold
- "Unlock" — ui/privacy/PrivateParts.kt:256 — identical code to :220
- "Back to normal tabs" — ui/privacy/PrivateParts.kt:268 — quiet pill ≈ kit QuietButton
- Search "Open" — ui/search/SearchCardRows.kt:96 — h32 CircleShape Primary, pad 14, 14sp SemiBold
- Player CardButton — ui/player/StandalonePlayer.kt:304 — h44 playerPanel(PillRadius) Chip fill, pressable (no press scale)
- **Verdict:** 
  - PrivateParts :220 and :256: duplicate. SAFE-MERGE: one private `PrivatePillButton(label, onClick)` in PrivateParts.kt (identical pixels).
  - Private buttons vs kit PrimaryButton: drifted (48 vs 50dp; kit has pressScale). NEEDS-VISUAL-DECISION: adopt PrimaryButton/QuietButton (2dp taller, press scale added).
  - Search "Open": drifted small primary. NEEDS-VISUAL-DECISION (a compact size on KoanButton?).
  - Player CardButton: deliberate (dark player); missing press scale is drifted vs PlayerDisc/pills (NEEDS-VISUAL-DECISION: add pressScale).

### toggles

- Kit KoanToggle — brand-gradient track, knob radial shadow, ToggleTokens.Spring
- PrivateToggle — ui/privacy/PrivateParts.kt:55-107 — hand-drawn track lerp, white knob + 2 literal shadow circles, clickable no indication + tick, knob tween(KNOB_MS 200) in ui/privacy/PrivateFlip.kt:87
- **Verdict:** drifted (different track colour logic, knob shadow and motion). Partly deliberate (the private flip drives the knob from its own progress). NEEDS-VISUAL-DECISION.

### fields

- Address input — ui/bar/AddressRow.kt:775,860 — morph drawRoundRect BarField + FocusRing, BasicTextField TextStyle(TextPrimary, FieldTextSize)
- Find field — ui/bar/AddressRow.kt:1058,1080 — CircleShape BarField (+ brandOutline today), BasicTextField with the same TextStyle as :860
- **Verdict:** duplicate text style. SAFE-MERGE: one private `fieldTextStyle` val in AddressRow.kt used by :860 and :1080 (check cursor brush and colour are equal). Frames: deliberate (morph vs plain).

### text styles

- Field text — ui/bar/AddressRow.kt:691 FieldText (FieldTextSize Medium), :860, :1080 (see fields)
- Find count — ui/bar/AddressRow.kt:1094 — TabsCountSize*1.15f (derived literal)
- Switcher name — ui/bar/WorkspaceSwitcher.kt:70 — SwitcherNameSize SemiBold
- Card header — ui/overview/TabCard.kt:246 — 14.5/18 SemiBold title, 11.5/14 host (literals)
- Space titles — ui/overview/SpaceTitle.kt:32, ui/privacy/PrivateParts.kt:127 — KoanType.title (kit)
- Search rows — ui/search/SearchCardRows.kt:83 (17 SemiBold / 13), :209 SectionHeader 12 SemiBold tracking, local sp tokens :219-229
- History "Show all" — ui/history/HistoryScreen.kt:184 — RowTitleSize Medium
- Player — ui/player/PlayerParts.kt:73 playerText (tnum) everywhere; 15/13/12/16/17sp literals across PlayerParts.kt:291-401, VideoPlayer.kt, StandalonePlayer.kt
- **Verdict:** drifted (many local sizes outside Tokens.kt: TabCard header, SearchCardRows, player). Deliberate per surface; NEEDS-VISUAL-DECISION only if a shared type scale is wanted. No pure duplicates beyond the field style above.

### spacing (raw dp outside tokens)

- ui/privacy/PrivateParts.kt:199-230 (18/6/20/10/24/20/8), ui/privacy/PrivateAtmosphere.kt:57-68, ui/overview/OverviewScreen.kt:428 skyAvoid (20/214/660), ui/player/PlayerParts.kt:291-401, ui/player/VideoPlayer.kt (838, 963, 997, 1012, 1029, 1083-1108, 1210, 1245, 1270), ui/player/StandalonePlayer.kt:287-295, ui/search/SearchCards.kt:328 (local SHADOW_ROOM/FADE/PRIVATE_NOTICE_ESTIMATE), ui/search/PickerMorph.kt (SLIDE 16dp)
- **Verdict:** drifted (literals). Not duplicates; token chores. Leave for the token pass.

### motion

- Default spring (no token) — ui/bar/AddressRow.kt:499 activeT animateFloatAsState
- Inline spring — ui/player/VideoPlayer.kt:1132 ProgressBar thickness animateDpAsState spring(0.8f, 600f) (tonight's item 1 tokenises it)
- Inline land spring — ui/overview/StackState.kt:233 spring(StackLab.landDamping 0.8, 400)
- Overshoot springs — ui/player/PlayerTokens.kt:117 PlayPop(0.6,600), :124 GlyphTurn(0.5,600), :125 GlowPulse(0.6,500); used at ui/player/PlayerParts.kt:157, ui/player/VideoPlayer.kt:314-315
- Spring values equal to Motion tokens but declared again — ui/player/PlayerTokens.kt:120 OpenSpring(1,420) == Motion.Drawer; :123 LevelFill(1,900) == Motion.ScrubHighlight
- Same easing declared twice — ui/bar/KoanBar.kt:330 ProgressEasing CubicBezier(0.2,0.8,0.3,1) == ui/player/PlayerTokens.kt:107 ControlsIn easing
- Spinner period — ui/player/PlayerTokens.kt SPINNER_TURN_MS 900 == BrandTokens.SPINNER_TURN_MS
- Local fade durations equal to tokens — ui/search/SearchCards.kt:161,331 tween(160)/tween(120) == Motion.FADE_MS / FADE_QUICK_MS; ui/overview/Favicon.kt:79,113 local FADE_MS 140 == ThumbTokens.FADE_MS
- Local spring — ui/search/SearchCards.kt:199 placement spring(1f, 500 local) (== Motion.SwipeReturn/Drop values)
- Local tweens — ui/search/PickerMorph.kt:180 PICK_MS 360 LinearOutSlowIn, :190 HEIGHT_MS 220 FastOutSlowIn; ui/privacy/PrivateFlip.kt:87 KNOB_MS 200
- Hand-rolled frame loops — ui/browser/PullBackdrop.kt:200 uprightNow (withFrameNanos; kit frameClock exists); ui/privacy/PrivateFlip.kt:124 drive() + springStep :183-203 (stiffness 300, ratio 1 == PagerSettle values); ui/overview/StackState.kt:159 fling, :211 snap
- Chevrons — ui/bar/SpaceDrawer.kt:235 spring Motion.FolderChevron, -90→0, ChevronDown; ui/history/HistoryScreen.kt:288 tween(CHEVRON_MS 200), 0→90, ChevronRight
- Pager settles — ui/browser/TabSwipe.kt:111 Motion.TabSwipe; ui/overview/SpacePager.kt:88 Motion.PagerSettle (same NeighbourDrag structure)
- Page placement transform — ui/bar/SpaceDrawer.kt:122-125 and ui/overview/OverviewScreen.kt:307 — translationX f*(w+PageGap), alpha 0 beyond 1
- Morph alpha (p-0.35)/0.65 — ui/bar/KoanBar.kt:266 and ui/player/PlayerParts.kt:290
- Pop scale 0.6+0.4v written twice — ui/bar/AddressRow.kt:503 and :517
- List item motion — History animateItem() defaults (ui/history/HistoryScreen.kt:167-233); Downloads none (ui/downloads/DownloadsScreen.kt, Column + verticalScroll)
- **Verdict:** 
  - SAFE-MERGE: SearchCards tween(160)/tween(120) → Motion.Fade/FadeQuick specs (same values). Favicon FADE_MS 140 → ThumbTokens.FADE_MS. PlayerTokens.OpenSpring → Motion.Drawer and LevelFill → Motion.ScrubHighlight (alias, same values). ProgressEasing and ControlsIn easing → one shared easing constant. PlayerTokens.SPINNER_TURN_MS → BrandTokens.SPINNER_TURN_MS. SearchCards placement spring → a Motion token alias of (1,500). AddressRow:503/:517 → one local `pop(v)` function. KoanBar:266 / PlayerParts:290 → one `morphAlpha(p)` helper (optional, tiny). Page placement transform (SpaceDrawer / OverviewScreen) → one `pagePlacement(f, w, gap)` helper. PullBackdrop uprightNow → kit frameClock (check it ticks on the same frames; behaviour identical).
  - deliberate: PrivateFlip springStep (needs manual velocity carry across reversals); StackState fling/snap loops (custom curves). TabSwipe vs SpacePager settle tokens differ on purpose (tab vs page).
  - NEEDS-VISUAL-DECISION: chevrons (spring vs tween, direction and icon); default spring at AddressRow:499; PickerMorph/PrivateFlip local tweens; player overshoots and the stack land damping (tonight's item 1 decides them); Downloads rows without animateItem (tonight's item 9).

### gestures

- Kit awaitSlop/dragUntilUp — used by ui/bar/BarGestures.kt
- Clean tap / hold — ui/bar/CleanTap.kt:43 awaitCleanUp, :79 awaitLiftOrSlop — slop accumulation loops near-identical to kit awaitSlop (different passes and return values)
- Stack gesture — ui/overview/DepthStack.kt:330 — hand-rolled slop (GestureSlop 6dp) + long-press timeout; :668 trackUntilUp ≈ kit dragUntilUp (no velocity return)
- Player gestures — ui/player/VideoPlayer.kt:388-548 (slop SwipeSlop + long-press job + VelocityTracker), :1149 scrub (touchSlop)
- Pull to refresh — ui/browser/PullRefresh.kt:151 — own awaitPointerEvent loops
- Taps — ui/bar/WorkspaceSwitcher.kt:93 detectTapGestures + tick; ui/overview/SpacePage.kt:269 detectTapGestures longPress + hold; ui/player/PlayerParts.kt:85 pressable (same down/up body as kit pressScale without the scale)
- Touch eaters — ui/search/SearchSheet.kt:125 swallowTouches (Initial-pass consume loop); ui/search/SearchCards.kt:150,176,279 detectTapGestures{}; ui/player/StandalonePlayer.kt:169 awaitFirstDown; ui/privacy/PrivateParts.kt:248 clickable no indication; kit blockTouches exists (used at StandalonePlayer.kt:289)
- Rubber bands — ui/overview/StackBand.kt (asymptotic, RUBBER_BAND 0.55); kit NeighbourDrag (linear 0.3); ui/browser/PullRefresh.kt:133 rubberBand (exp knee)
- **Verdict:** 
  - Touch eaters: duplicate role. SAFE-MERGE: SearchCards detectTapGestures{} x3 and StandalonePlayer:169 → kit blockTouches, only after checking each pass (SearchSheet.swallowTouches uses the Initial pass on purpose: keep it or give blockTouches a pass parameter).
  - DepthStack.trackUntilUp → kit dragUntilUp: SAFE-MERGE if dragUntilUp's extra velocity return is simply ignored and its pass matches (check before merging).
  - DepthStack slop loop vs awaitSlop, CleanTap loops vs awaitSlop: drifted (6dp vs touchSlop, passes). Behaviour would change: NEEDS-VISUAL-DECISION (feel).
  - pressable vs pressScale: deliberate (menu rows have no scale); could share the down/up core, low value.
  - Rubber bands: deliberate per gesture but three formulas; NEEDS-VISUAL-DECISION to unify.
  - Player gestures: deliberate (player-specific zones).

### progress indicators / spinners

- Download ring — ui/bar/AddressRow.kt:603-615 — drawArc Glass track + TextSecondary arc, round cap, tween(DONE_MS linear) :580, drawCheck :627
- Pull indicator arc — ui/browser/PullRefresh.kt:271 — drawArc from -90, round cap, TextPrimary/TextSecondary
- Brand spinner (theme) — used in ui/bar/SpaceDrawer.kt, ui/browser/PullRefresh.kt
- Player spinner — ui/player/PlayerParts.kt:190 — same infinite-rotate arc code as BrandSpinner, white, sweep 270, SPINNER_TURN_MS 900
- Download progress bar — ui/downloads/DownloadsScreen.kt:307 — drawRoundRect Glass track + BrandHorizontal fill
- Player progress track — ui/player/PlayerParts.kt:479 — drawRoundRect Track/Buffered/Played
- **Verdict:** 
  - PlayerSpinner vs BrandSpinner: duplicate code, different paint. SAFE-MERGE: give BrandSpinner (or a kit `ArcSpinner`) a brush/colour, stroke and sweep parameter and use it for PlayerSpinner with white + 270 (identical pixels if stroke and sweep are passed through).
  - DownloadRing vs PullIndicator arc: same idiom (track + round-cap arc from -90). SAFE-MERGE for a shared `drawProgressArc(fraction, track, arc, stroke)` DrawScope helper, values unchanged.
  - Progress bars: deliberate (brand fill vs buffered player track).

### helpers

- OFFSCREEN_PX = 100_000 — ui/bar/KoanBar.kt:68 and ui/search/PickerMorph.kt:389 — duplicate. SAFE-MERGE into one constant.
- Lab prefs ("stack_lab" SharedPreferences, load/guard pattern) — ui/browser/StatusLab.kt:22, ui/browser/PullLab.kt:34, ui/overview/StackLab.kt:50 — duplicate. SAFE-MERGE into one `labPrefs(context)` accessor (debug-only code, no pixels).
- Host / site from URL — ui/history/HistoryActions.kt:21 siteOf (URI host → baseDomain); ui/player/WebPlayer.kt:179 siteOf (Uri host, removePrefix www); ui/player/PlayerModel.kt:204 (same as WebPlayer); ui/root/PlayerActions.kt:11 (also strips m.); ui/browser/TranslateOfferHost.kt:83 (java.net.URI host, removePrefix www); ui/browser/TranslateCue.kt:92 siteCore (drops TLD); ui/downloads/DownloadsScreen.kt:422 host helper — drifted. SAFE-MERGE only WebPlayer:179 + PlayerModel:204 + TranslateOfferHost:83 into one `hostOf(url)` (all three do host minus "www."; Uri vs URI parsing can differ on odd URLs: test with a few). The others are deliberate (base domain, m. stripping, TLD drop).
- File-name decode — ui/player/PlayerNotice.kt:29 videoFileName vs ui/player/VideoFiles.kt:28 fileLabel — drifted ('+' handling). NEEDS-VISUAL-DECISION (text shown changes).
- Relative time / clock — ui/bar/SpaceDrawer.kt:311 ago(), ui/history/HistoryScreen.kt:307 time() HH:mm, ui/player/PlayerParts.kt:202 clock() — different formats, deliberate.
- System-bar boilerplate — ui/browser/Fullscreen.kt, ui/player/Immersive.kt, ui/player/StandalonePlayer.kt:120-131 — same WindowInsetsControllerCompat show/hide calls. SAFE-MERGE: StandalonePlayer's inline block → Immersive.kt helpers (same calls); Fullscreen.kt vs Immersive.kt: check flags before merging.
- clipRectSafe — ui/privacy/PrivateAtmosphere.kt:118 ≈ DrawScope.clipRect — check why "safe" (likely guards empty rects); keep if so.
- drawTopWidth math inlined twice — ui/overview/TabCard.kt:432 and :441 vs the function at :450 — duplicate. SAFE-MERGE: call drawTopWidth.
- drawBehindCompat — ui/player/VideoPlayer.kt:1234 — a one-line wrapper of drawBehind. SAFE-MERGE: inline it.
- Image preview params (FillWidth, TopCenter, FilterQuality) — ui/browser/PageCover.kt:99 PagePreview vs ui/browser/ClosingPage.kt:52 (Medium) vs ui/search/SearchBackdrop.kt (Low) — ClosingPage and PagePreview identical: SAFE-MERGE ClosingPage's Image into PagePreview; SearchBackdrop deliberate (Low quality under blur).
- span() vs phase() — ui/search/PickerMorph.kt:149 (linear segment) vs ui/bar/AddressRow.kt:621 (smoothstep) — different curves, deliberate.

## Part C: non-UI code (engine, data, sync, …) and resources
### Checklist
- [x] AndroidManifest.xml — manifest: permissions, <queries> schemes (in step with ExternalLinks.VISIBLE_SCHEMES, checked: 45/45), activities/intent filters, widget receiver, services, FileProvider
- [x] assets/errorpages/error.html — error page: colours copied from Tokens (Base/TextPrimary light, dark, Private), soft fill, 44px icons on KoanIcons grid, pill button 22px radius
- [x] assets/extensions/opensearch/content.js — page bridge script (connectNative port, id-reply) for PageEngines
- [x] assets/extensions/opensearch/manifest.json — built-in extension manifest
- [x] assets/extensions/pageheight/content.js — page height reporter (port, pagehide disconnect)
- [x] assets/extensions/pageheight/manifest.json — built-in extension manifest
- [x] assets/extensions/pageimage/content.js — full-image finder (port, id-reply) for PageImages
- [x] assets/extensions/pageimage/manifest.json — built-in extension manifest
- [x] assets/extensions/video/content.js — web video bridge (port, commands, overlay style)
- [x] assets/extensions/video/manifest.json — built-in extension manifest
- [x] assets/zia/phosphor-to-tabler.json — data: Zia icon name map (read by ui/icons/ZiaIcons)
- [x] assets/zia/tabler.json — data: Tabler icon bundle (1.7 MB, read by ZiaIcons)
- [x] generated/baselineProfiles/baseline-prof.txt — generated baseline profile (byte-identical to startup-prof.txt; plugin output)
- [x] generated/baselineProfiles/startup-prof.txt — generated startup profile (identical to baseline-prof.txt)
- [x] java/dev/nerzouille/koan/data/AccountStore.kt — account persistence (DataStore blob, SecretBox seal, Base64 std), JSON to/from
- [x] java/dev/nerzouille/koan/data/Bookmarks.kt — bookmark toggle (UUID id)
- [x] java/dev/nerzouille/koan/data/ClosedTabs.kt — Room entity
- [x] java/dev/nerzouille/koan/data/Entities.kt — Room entities; id helpers newUuid (braced), newZenTabId
- [x] java/dev/nerzouille/koan/data/EssentialEdits.kt — essentials edits (UUID ids)
- [x] java/dev/nerzouille/koan/data/EssentialsMigration.kt — DB migration helper (cursor text/number readers)
- [x] java/dev/nerzouille/koan/data/HiddenLogins.kt — persisted string set (SharedPreferences) + StateFlow
- [x] java/dev/nerzouille/koan/data/HistoryDeletions.kt — persisted string set (SharedPreferences) + JSON file (non-atomic write)
- [x] java/dev/nerzouille/koan/data/Importer.kt — file import; capped stream read (readAtMost); content-resolver display name
- [x] java/dev/nerzouille/koan/data/ImportParsers.kt — CSV parser; HTML entity unescape (numeric+named)
- [x] java/dev/nerzouille/koan/data/KoanDatabase.kt — Room DAO/database/migrations
- [x] java/dev/nerzouille/koan/data/LastPlace.kt — DataStore prefs (last space/tab)
- [x] java/dev/nerzouille/koan/data/LibrarySync.kt — sync pull of logins/bookmarks/history; optString-ifEmpty JSON; startsWith("http") web check
- [x] java/dev/nerzouille/koan/data/Logins.kt — login store; originOf (URI, https default, null if not a site); baseDomain alias
- [x] java/dev/nerzouille/koan/data/PhoneLogins.kt — Room adapter
- [x] java/dev/nerzouille/koan/data/PinEdits.kt — pin edits (UUID ids)
- [x] java/dev/nerzouille/koan/data/RecentEmoji.kt — JSON array encode/decode (strings)
- [x] java/dev/nerzouille/koan/data/SafeStores.kt — DataStore factory with corruption handler; logging
- [x] java/dev/nerzouille/koan/data/SecretBox.kt — crypto: AES-GCM box, Keystore key
- [x] java/dev/nerzouille/koan/data/Settings.kt — DataStore settings; flag() helper; parseDays
- [x] java/dev/nerzouille/koan/data/SpaceEdits.kt — space CRUD
- [x] java/dev/nerzouille/koan/data/SpacesRepository.kt — repository, stack layout
- [x] java/dev/nerzouille/koan/data/SpacesSync.kt — sync loop (periodic delay), logging
- [x] java/dev/nerzouille/koan/data/SpaceTheme.kt — Zen theme JSON, RGB channel packing
- [x] java/dev/nerzouille/koan/data/SyncWrite.kt — two-way sync runner; SharedPreferences status; isTransient; timestamp formats; log()
- [x] java/dev/nerzouille/koan/data/ZenDiff.kt — pure diff
- [x] java/dev/nerzouille/koan/data/ZenPresets.kt — data: Zen colour presets
- [x] java/dev/nerzouille/koan/DeviceProfile.kt — memory tiers; size constants (MB/GIB)
- [x] java/dev/nerzouille/koan/engine/auth/WebAuthnController.kt — passkey activity result bridge (UUID ids)
- [x] java/dev/nerzouille/koan/engine/Components.kt — DI root; download file name; SharedPreferences for error stand-ins
- [x] java/dev/nerzouille/koan/engine/downloads/CheckedDownloadFiles.kt — file-exists check (runCatching fileExists) before open
- [x] java/dev/nerzouille/koan/engine/downloads/DownloadRemoval.kt — pure delete-then-row rule
- [x] java/dev/nerzouille/koan/engine/downloads/Downloads.kt — download actions; file-exists check; share intents (single/multiple); log
- [x] java/dev/nerzouille/koan/engine/downloads/DuplicateDownloads.kt — duplicate detection; file-exists check; counter names
- [x] java/dev/nerzouille/koan/engine/downloads/DuplicateMiddleware.kt — store middleware
- [x] java/dev/nerzouille/koan/engine/downloads/FileThumbs.kt — LRU + disk thumb cache; SHA-1 hex key; trim by count; sampled decode
- [x] java/dev/nerzouille/koan/engine/downloads/KoanDownloadService.kt — service subclass
- [x] java/dev/nerzouille/koan/engine/downloads/MissingFiles.kt — pure missing-file rules
- [x] java/dev/nerzouille/koan/engine/downloads/PendingDeletes.kt — pure undo holder
- [x] java/dev/nerzouille/koan/engine/ErrorPages.kt — error interception; SecureRandom hex token; SharedPreferences stand-ins
- [x] java/dev/nerzouille/koan/engine/ErrorRules.kt — error rules; ErrorPageUrl.hostOf; URL encode; inline http(s) check
- [x] java/dev/nerzouille/koan/engine/ErrorTabs.kt — error state per tab; errorLog (StackLab-gated)
- [x] java/dev/nerzouille/koan/engine/ErrorWatch.kt — auto-reload/hung-load watchers (delays)
- [x] java/dev/nerzouille/koan/engine/ExternalLinks.kt — app links: intent building (x2 inline), scheme sets, SharedPreferences, log()
- [x] java/dev/nerzouille/koan/engine/FindCount.kt — pure find counter
- [x] java/dev/nerzouille/koan/engine/GeckoFinder.java — Gecko finder shim
- [x] java/dev/nerzouille/koan/engine/GeckoPrefs.kt — Gecko prefs set + log; colour hex (#RRGGBB) from KoanPalette
- [x] java/dev/nerzouille/koan/engine/HistoryRecorder.kt — history storage; uses isWebUrl
- [x] java/dev/nerzouille/koan/engine/KoanCustomTabsService.kt — custom tabs stub
- [x] java/dev/nerzouille/koan/engine/KoanHttp.kt — HTTP open (Gecko UA) + capped read
- [x] java/dev/nerzouille/koan/engine/KoanMediaService.kt — service subclass
- [x] java/dev/nerzouille/koan/engine/KoanScopes.kt — guarded coroutine scopes + error log
- [x] java/dev/nerzouille/koan/engine/LoginAutofill.kt — autofill delegate
- [x] java/dev/nerzouille/koan/engine/NetworkWatch.kt — connectivity callbacks -> StateFlow
- [x] java/dev/nerzouille/koan/engine/PageBridge.kt — extension request/reply bridge (base class)
- [x] java/dev/nerzouille/koan/engine/PageEngines.kt — PageBridge subclass (OpenSearch)
- [x] java/dev/nerzouille/koan/engine/PageExtension.kt — built-in extension install + per-tab handler
- [x] java/dev/nerzouille/koan/engine/PageHeights.kt — PageExtension user; tab->session lookup
- [x] java/dev/nerzouille/koan/engine/PageImages.kt — PageBridge subclass; log
- [x] java/dev/nerzouille/koan/engine/PageTools.kt — reader/find wrappers
- [x] java/dev/nerzouille/koan/engine/PageVideo.kt — video extension port; poster fetch via KoanHttp; JSON parse
- [x] java/dev/nerzouille/koan/engine/PictureInPicture.kt — PiP actions (pip_* drawables), ratio clamp
- [x] java/dev/nerzouille/koan/engine/ReturnToApp.kt — intent: launch referrer app; inline http(s) check
- [x] java/dev/nerzouille/koan/engine/SitePermissions.kt — DataStore decisions; originOf (android Uri); GeckoResult await helpers
- [x] java/dev/nerzouille/koan/engine/StartTrace.kt — debug log (StackLab-gated)
- [x] java/dev/nerzouille/koan/engine/TabManager.kt — tabs lifecycle; captureThumbnail suspend; capLog (DEBUG-gated); short()
- [x] java/dev/nerzouille/koan/engine/TabRenames.kt — pure rename apply
- [x] java/dev/nerzouille/koan/engine/TranslationResetMiddleware.kt — store middleware
- [x] java/dev/nerzouille/koan/engine/UBlock.kt — uBlock install/counts; date stamp; log
- [x] java/dev/nerzouille/koan/favicon/FaviconDecoder.kt — ICO/raster decode
- [x] java/dev/nerzouille/koan/favicon/FaviconDiscovery.kt — URL normalising (port drop x2), siteKey, iconHost alias, isLoopback, entity decode (subset)
- [x] java/dev/nerzouille/koan/favicon/FaviconLoader.kt — HTTP fetch (fake Chrome UA, inline capped read), MD5 disk key, disk cache TTL/trim, isPrivateHost, data: URL decode
- [x] java/dev/nerzouille/koan/favicon/FaviconResolver.kt — cache key; isLocalURL (scheme != http/s)
- [x] java/dev/nerzouille/koan/favicon/HtmlText.kt — charset sniff
- [x] java/dev/nerzouille/koan/favicon/IconStore.kt — inline icon disk store (tmp+rename), normalise crop, isDark luminance (manual getPixels)
- [x] java/dev/nerzouille/koan/favicon/OpaqueBounds.kt — argbPixels, opaqueBounds
- [x] java/dev/nerzouille/koan/favicon/SiteGlyph.kt — glyph analysis; luminance grey()
- [x] java/dev/nerzouille/koan/favicon/SvgRasterizer.kt — SVG render; isBlank (all transparent, sampled)
- [x] java/dev/nerzouille/koan/KoanApp.kt — Application, trim memory
- [x] java/dev/nerzouille/koan/MainActivity.kt — intent routing (VIEW/SEND/WEB_SEARCH/PROCESS_TEXT/widget), FLAG_SECURE (own dev-build gate)
- [x] java/dev/nerzouille/koan/privacy/AmpLinks.kt — AMP unwrap (inline host parse), link param stripping
- [x] java/dev/nerzouille/koan/privacy/PrivacyEngine.kt — Gecko prefs set + log (same pattern as GeckoPrefs)
- [x] java/dev/nerzouille/koan/privacy/PrivateBookmarks.kt — versioned JSON encode/decode, SealedFile
- [x] java/dev/nerzouille/koan/privacy/PrivateMode.kt — private lock state, screen-off receiver
- [x] java/dev/nerzouille/koan/privacy/PrivateTabs.kt — private tab persistence (debounce)
- [x] java/dev/nerzouille/koan/privacy/PrivateVault.kt — versioned JSON encode/decode, SealedFile
- [x] java/dev/nerzouille/koan/privacy/SealedFile.kt — atomic sealed file (tmp+rename)
- [x] java/dev/nerzouille/koan/search/CustomEngines.kt — engine JSON, validation; UUID id
- [x] java/dev/nerzouille/koan/search/HistoryFilter.kt — redirect/auth URL rules (bareUrl host)
- [x] java/dev/nerzouille/koan/search/OpenSearch.kt — OpenSearch XML parse; URL encode
- [x] java/dev/nerzouille/koan/search/SearchEngine.kt — engines; fill (URL encode); origin (string cut)
- [x] java/dev/nerzouille/koan/search/SearchModel.kt — search ranking; bareUrl, pageKey, host
- [x] java/dev/nerzouille/koan/search/SearchStack.kt — stack sections; isAddressLike heuristic
- [x] java/dev/nerzouille/koan/SearchSelection.kt — PROCESS_TEXT relay activity
- [x] java/dev/nerzouille/koan/search/Suggestions.kt — suggestions fetch (KoanHttp); looksLikeUrl heuristic
- [x] java/dev/nerzouille/koan/search/TokenInput.kt — pure token field
- [x] java/dev/nerzouille/koan/search/UrlInput.kt — resolveInput (HOST_LIKE), resolveShared, loadsOnPhone (PHONE_SCHEMES), displayHost
- [x] java/dev/nerzouille/koan/search/Urls.kt — isWebUrl, siteHost, baseDomain (canonical URL helpers)
- [x] java/dev/nerzouille/koan/sync/FxAClient.kt — FxA HTTP (via SyncTransport), base64url, RSA; ported
- [x] java/dev/nerzouille/koan/sync/FxACrypto.kt — hex/unhex, sha256, hkdf; errors; ported
- [x] java/dev/nerzouille/koan/sync/HawkAuth.kt — Hawk header, Base64 std, nonce; ported
- [x] java/dev/nerzouille/koan/sync/Pairing.kt — pairing link build/parse (URL encode)
- [x] java/dev/nerzouille/koan/sync/ScopedKeys.kt — JWE/ECDH; b64 url decode; ported
- [x] java/dev/nerzouille/koan/sync/SpacesSyncService.kt — Zen snapshot assembly; hasScheme; log
- [x] java/dev/nerzouille/koan/sync/SpacesWriteGate.kt — write gate (rule 4)
- [x] java/dev/nerzouille/koan/sync/SyncBackPlan.kt — upload planning; newSyncId (inline base64url); origin (URI); inline http(s) check
- [x] java/dev/nerzouille/koan/sync/SyncClient.kt — Sync HTTP (Hawk), BSO id percent-encoding, cancellation check; ported
- [x] java/dev/nerzouille/koan/sync/SyncCrypto.kt — AES-CBC/HMAC, b64decode (std+mime); ported
- [x] java/dev/nerzouille/koan/sync/SyncTransport.kt — HttpURLConnection transport (sync)
- [x] java/dev/nerzouille/koan/sync/SyncWritePlan.kt — pure write plans
- [x] java/dev/nerzouille/koan/sync/ZenRoomMapper.kt — Zen -> Room mapping; gradient ARGB; SHA-1 hex inline icon key
- [x] java/dev/nerzouille/koan/sync/ZenSpaces.kt — Zen record decode; colour parse/format; tolerant JSON helpers (optStringOrNull…)
- [x] java/dev/nerzouille/koan/thumbs/BakedBlur.kt — blur bake; LRU; disk write tmp+rename; fileFor key guard
- [x] java/dev/nerzouille/koan/thumbs/BlankCheck.kt — flat-colour detection (pure)
- [x] java/dev/nerzouille/koan/thumbs/ThumbnailStore.kt — thumb LRU + disk (tmp+rename), trim by bytes, SHA-1 hex (10 bytes), fileFor key guard, scaleDown
- [x] java/dev/nerzouille/koan/update/UpdateCheck.kt — update feed HTTP (own UA "Koan/x"), semver parse
- [x] java/dev/nerzouille/koan/update/UpdateReminder.kt — update rules, DAY_MS
- [x] java/dev/nerzouille/koan/widget/SearchWidget.kt — RemoteViews widget, PendingIntents
- [x] java/dev/nerzouille/koan/widget/WidgetActivity.kt — widget voice/QR activity, intent to MainActivity
- [x] java/dev/nerzouille/koan/widget/WidgetLayout.kt — pure widget breakpoints
- [x] java/dev/nerzouille/koan/widget/WidgetRoute.kt — widget routing; isWebLink (URI + host)
- [x] java/dev/nerzouille/koan/widget/WidgetScan.kt — Compose QR screen; FoundCard surface (Card, 28dp radius, 20dp padding) + local WidgetScanTokens
- [x] res/drawable/ic_launcher_monochrome.xml — K mark, monochrome launcher layer (108 viewport)
- [x] res/drawable/ic_widget_mic.xml — widget mic icon (same path as KoanIcons.Mic)
- [x] res/drawable/ic_widget_qr.xml — widget QR icon
- [x] res/drawable-night-xxxhdpi/widget_pill.9.png — binary: widget pill 9-patch, dark
- [x] res/drawable-nodpi/koan_icon.webp — binary: app icon raster (About, FirstRun, UpdateStrip)
- [x] res/drawable-nodpi/koan_k.webp — binary: K mark raster (tour, sign-in)
- [x] res/drawable-nodpi/whatsnew_engines_dark.webp — binary: What's new still
- [x] res/drawable-nodpi/whatsnew_engines_light.webp — binary: What's new still
- [x] res/drawable-nodpi/whatsnew_private_dark.webp — binary: What's new still
- [x] res/drawable-nodpi/whatsnew_private_light.webp — binary: What's new still
- [x] res/drawable-nodpi/whatsnew_zy6p.webp — binary: HeroThanks illustration
- [x] res/drawable/pip_ahead10.xml — PiP action icon (white)
- [x] res/drawable/pip_audio.xml — PiP action icon (white)
- [x] res/drawable/pip_back10.xml — PiP action icon (white)
- [x] res/drawable/pip_pause.xml — PiP action icon (white, filled bars)
- [x] res/drawable/pip_play.xml — PiP action icon (white, filled triangle)
- [x] res/drawable/widget_bg.xml — widget pill ripple (28dp mask) over 9-patch
- [x] res/drawable/widget_icon_bg.xml — widget icon ripple (20dp radius)
- [x] res/drawable/widget_k.xml — K mark in brand gradient (Pink/Violet/Blue copied from Brand tokens)
- [x] res/drawable-xxxhdpi/widget_pill.9.png — binary: widget pill 9-patch, light
- [x] res/drawable/zen_airplane.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_american_football.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_baseball.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_basket.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_bed.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_bell.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_bookmark.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_book.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_briefcase.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_brush.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_bug.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_build.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_cafe.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_call.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_card.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_chat.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_checkbox.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_circle.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_cloud.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_code.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_coins.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_construct.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_cutlery.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_egg.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_extension_puzzle.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_eye.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_fast_food.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_fish.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_flag.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_flame.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_flask.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_folder.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_game_controller.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_globe_1.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_globe.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_grid_2x2.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_grid_3x3.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_heart.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_ice_cream.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_image.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_inbox.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_key.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_layers.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_leaf.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_lightning.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_location.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_lock_closed.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_logo_github.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_logo_rss.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_logo_usd.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_mail.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_map.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_megaphone.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_moon.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_music.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_navigate.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_nuclear.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_page.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_palette.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_paw.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_people.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_pizza.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_planet.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_present.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_rocket.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_school.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_shapes.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_shirt.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_skull.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_squares.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_square.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_star_1.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_star.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_stats_chart.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_sun.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_tada.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_terminal.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_ticket.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_time.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_trash.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_triangle.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_video.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_volume_high.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_wallet.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_warning.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_water.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/drawable/zen_weight.xml — Zen space icon vector (512 viewport, fill @color/zen_icon_fill), loaded by name; no duplicate path
- [x] res/layout/widget_search.xml — widget layout: 72dp bar, paddings, 16sp text, 48dp icons
- [x] res/mipmap-anydpi/ic_launcher_round.xml — adaptive icon (identical to ic_launcher.xml)
- [x] res/mipmap-anydpi/ic_launcher.xml — adaptive icon
- [x] res/mipmap-hdpi/ic_launcher_background.webp — binary: launcher artwork
- [x] res/mipmap-mdpi/ic_launcher_background.webp — binary: launcher artwork
- [x] res/mipmap-xhdpi/ic_launcher_background.webp — binary: launcher artwork
- [x] res/mipmap-xxhdpi/ic_launcher_background.webp — binary: launcher artwork
- [x] res/mipmap-xxxhdpi/ic_launcher_background.webp — binary: launcher artwork
- [x] res/raw/keep.xml — shrinker keep rule for zen_* drawables
- [x] res/raw/tour_holds_dark.mp4 — binary: tour clip (MP4)
- [x] res/raw/tour_holds_light.mp4 — binary: tour clip (MP4)
- [x] res/raw/tour_scrub_dark.mp4 — binary: tour clip (MP4)
- [x] res/raw/tour_scrub_light.mp4 — binary: tour clip (MP4)
- [x] res/raw/tour_search_dark.mp4 — binary: tour clip (MP4)
- [x] res/raw/tour_search_light.mp4 — binary: tour clip (MP4)
- [x] res/raw/tour_spaces_dark.mp4 — binary: tour clip (MP4)
- [x] res/raw/tour_spaces_light.mp4 — binary: tour clip (MP4)
- [x] res/raw/tour_stack_dark.mp4 — binary: tour clip (MP4)
- [x] res/raw/tour_stack_light.mp4 — binary: tour clip (MP4)
- [x] res/raw/tour_tabs_dark.mp4 — binary: tour clip (MP4)
- [x] res/raw/tour_tabs_light.mp4 — binary: tour clip (MP4)
- [x] res/raw/whatsnew_openapp_dark.mp4 — binary: What's new clip (MP4)
- [x] res/raw/whatsnew_openapp_light.mp4 — binary: What's new clip (MP4)
- [x] res/raw/whatsnew_player.mp4 — binary: What's new clip (MP4)
- [x] res/raw/whatsnew_reopen_dark.mp4 — binary: What's new clip (MP4)
- [x] res/raw/whatsnew_reopen_light.mp4 — binary: What's new clip (MP4)
- [x] res/raw/whatsnew_search_dark.mp4 — binary: What's new clip (MP4)
- [x] res/raw/whatsnew_search_light.mp4 — binary: What's new clip (MP4)
- [x] res/raw/whatsnew_translate_dark.mp4 — binary: What's new clip (MP4)
- [x] res/raw/whatsnew_translate_light.mp4 — binary: What's new clip (MP4)
- [x] res/values/colors.xml — colours: koan_base (window bg), zen_icon_fill, widget colours (light)
- [x] res/values-night/colors.xml — colours: koan_base, widget colours (dark)
- [x] res/values/strings.xml — strings (app, widget)
- [x] res/values/themes.xml — window themes (Koan, Widget)
- [x] res/xml/file_paths.xml — FileProvider paths
- [x] res/xml/search_widget_info.xml — widget provider info

### Inventory

Paths are relative to `app/src/main/java/dev/nerzouille/koan/` unless they start with `res/` or `assets/`.

### URL: is it a web (http/https) address
- `isWebUrl` (canonical) — search/Urls.kt:9 — case-insensitive `https://`/`http://` prefix
- inline copy — engine/ExternalLinks.kt:149 — case-sensitive prefix, same meaning
- inline copy — engine/ErrorRules.kt:114 — case-sensitive prefix
- inline copy — sync/SyncBackPlan.kt:190 — case-sensitive prefix
- looser inline — data/LibrarySync.kt:59, :80 — `startsWith("http")` (also matches `httpx:`)
- `WidgetRoute.isWebLink` — widget/WidgetRoute.kt:73 — URI parse, scheme http(s) AND non-empty host, no whitespace
- `relays` inline — engine/ReturnToApp.kt:31 — android Uri scheme == http(s)
- `FaviconResolver.isLocalURL` — favicon/FaviconResolver.kt:22 — inverse: URI scheme not http(s) (false if unparsable)
- `FaviconDiscovery.documentURL` scheme gate — favicon/FaviconDiscovery.kt:29 — http(s) + host
- `AmpLinks.original` scheme gate — privacy/AmpLinks.kt:13
**Verdict:** drifted (case sensitivity; host required or not; `http` prefix looseness).
- SAFE-MERGE: ExternalLinks.kt:149, ErrorRules.kt:114, SyncBackPlan.kt:190 → `search.isWebUrl` (only difference: upper-case scheme now accepted; ErrorRulesTest/SyncBackPlanTest pin the rest; add one upper-case case).
- NEEDS-DECISION: LibrarySync `startsWith("http")` → isWebUrl (would drop odd `http…:` records from sync pulls).
- deliberate: WidgetRoute.isWebLink (needs a host for a scanned code), FaviconDiscovery/AmpLinks (parse anyway).

### URL: host / origin extraction
- `displayHost` — search/UrlInput.kt:52 — string cut, drops userinfo/port, keeps IPv6 brackets, strips `www.`, "" for blank/about:blank, `data:` for data
- `ErrorPageUrl.hostOf` — engine/ErrorRules.kt:168 — java URI host, else string cut; strips `www.`; falls back to whole url
- `bareUrl` / `Hit.host` — search/SearchModel.kt:113, :116 — drop scheme + `www.`, host = up to first `/`, lower
- `HistoryFilter.isAuth` inline — search/HistoryFilter.kt:13 — bareUrl host
- `AmpLinks.original` inline — privacy/AmpLinks.kt:15-16 — string cut host, lower
- ExternalLinks site — engine/ExternalLinks.kt:86 — `Uri.parse(page).host.removePrefix("www.")`
- `SearchEngine.origin` — search/SearchEngine.kt:44 — string cut `scheme://authority` (keeps case, userinfo, port)
- `LoginUpload.origin` — sync/SyncBackPlan.kt:158 — java URI, lower scheme+host, keeps non-default port, fallback = url.trimEnd('/')
- `LoginStore.originOf` — data/Logins.kt:149 — java URI, adds `https://` when no scheme, http(s) only, host needs a dot (or localhost), null otherwise
- `SitePermissions.originOf` — engine/SitePermissions.kt:182 — android Uri, no lowercasing, port > 0, "null://null" for junk
- `FaviconDiscovery.siteKey` / `documentURL` — favicon/FaviconDiscovery.kt:56, :29 — lower, drop default ports (the port-normalising `when` is written twice in this file)
- `Importer.key` — data/Importer.kt:92 — origin.trimEnd('/').lowercase() + username
**Verdict:** drifted (www stripping, case, default ports, userinfo, null vs fallback all differ by caller).
- NEEDS-DECISION: SitePermissions.originOf → LoginUpload.origin (lowercases; stored DataStore keys `origin|kind` would change for mixed-case hosts).
- NEEDS-VISUAL-DECISION: ErrorPageUrl.hostOf vs displayHost (error page shows "" vs url for odd addresses).
- SAFE-MERGE (intra-file): FaviconDiscovery default-port `when` (lines 36-41 and 61-64) → one private `authority(scheme, host, port)`; IconHostTest + favicon tests pin.
- deliberate: SearchEngine.origin (template strings with `%s`, not URIs), LoginStore.originOf (user-typed input).

### URL: site / registrable domain
- `siteHost` (canonical) — search/Urls.kt:15 — drop www/m/mobile labels
- `FaviconDiscovery.iconHost` — favicon/FaviconDiscovery.kt:54 — pure alias of siteHost (kept for IconHostTest; ui/overview/Favicon.kt:50 calls it)
- `baseDomain` (canonical) — search/Urls.kt:32 — last 2/3 labels, shared hosting suffixes
- `LoginStore.baseDomain` — data/Logins.kt:167 — pure alias of baseDomain (LoginStoreTest, UrlsTest:43)
**Verdict:** duplicate (aliases).
- SAFE-MERGE: delete `FaviconDiscovery.iconHost` → call `siteHost` (move IconHostTest asserts to UrlsTest); delete `LoginStore.baseDomain` → `search.baseDomain` (move LoginStoreTest asserts).

### URL: scheme sets / "does the engine take this"
- `ExternalLinks.ENGINE_SCHEMES` — engine/ExternalLinks.kt:245 — http, https, about, data, blob, file, javascript, moz-extension, resource, chrome, view-source, ""
- `ExternalLinks.SYSTEM_SCHEMES` / `VISIBLE_SCHEMES` — engine/ExternalLinks.kt:236-246 (VISIBLE in step with manifest `<queries>`, checked 45/45)
- `UrlInput.KNOWN_SCHEMES` — search/UrlInput.kt:4 — http, https, about, file, view-source, data, mailto, tel, moz-extension, resource
- `UrlInput.PHONE_SCHEMES` — search/UrlInput.kt:48 — http, https, about, data, view-source, blob
- `UrlInput.APP_LINK` regex — search/UrlInput.kt:26
**Verdict:** deliberate (each answers a different question: engine vs typed vs Zen tab loadable). Keep; maybe one comment cross-linking them.

### URL: "looks like an address" heuristics
- `isAddressLike` — search/SearchStack.kt:33 — no whitespace and contains `.`, `/` or `:`
- `Suggestions.looksLikeUrl` — search/Suggestions.kt:38 — no space and (`/` or `://`)
- `HOST_LIKE` regex — search/UrlInput.kt:8 — domain.tld / localhost / IPv4 with optional port/path
- `FaviconDiscovery.isLoopback` — favicon/FaviconDiscovery.kt:92 — localhost/127.0.0.1/::1/0.0.0.0
- `FaviconLoader.isPrivateHost` — favicon/FaviconLoader.kt:165 — loopback + RFC1918 + CGNAT + link-local + IPv6 + single label/.local
**Verdict:** drifted (address-likeness: three rules for three UI moments) / deliberate (loopback vs private host: different scope).
- NEEDS-DECISION: isAddressLike vs looksLikeUrl (`example.com` suppresses the stack's search row but still fetches suggestions). Pinned by SearchStackTest/SuggestionsTest.

### Hex / digest keys
- `FxACrypto.hex` — sync/FxACrypto.kt:37 — `%02x` join (ported)
- `ThumbnailStore.hash` — thumbs/ThumbnailStore.kt:258 — SHA-1, first 10 bytes, `%02x`
- `FileThumbs.sha1` — engine/downloads/FileThumbs.kt:90 — SHA-1 full, `%02x`
- `ZenRoomMapper.inlineIconKey` — sync/ZenRoomMapper.kt:160 — SHA-1 full, `%02x`, prefixed (stored key)
- `FaviconLoader.diskKey` — favicon/FaviconLoader.kt:405 — MD5 full `%02x` + ".bin"
- `ErrorPages` token — engine/ErrorPages.kt:39 — SecureRandom bytes, `%02x`
- `GeckoPrefs.hex` — engine/GeckoPrefs.kt:66 — colour `#%06X` (different role: colour)
- `ZenColorValue.hexString` — sync/ZenSpaces.kt:29 — colour `#%02x%02x%02x` (different role: colour)
**Verdict:** duplicate (byte→hex join written 6 times); digests differ on purpose (stored file names must not change).
- SAFE-MERGE: one `ByteArray.toHex()` (e.g. `FxACrypto.hex` or a tiny util) used by ThumbnailStore.hash, FileThumbs.sha1, ZenRoomMapper.inlineIconKey, FaviconLoader.diskKey, ErrorPages token. Output byte-identical; pin with a test on a fixed input per caller (ZenRoomMapperTest already pins the icon key). Do NOT change digest algorithms or the 10-byte cut (on-disk names).

### Base64
- `base64url` — sync/FxAClient.kt:407 — URL alphabet, no padding (encode)
- `newSyncId` inline — sync/SyncBackPlan.kt:39 — same encoder written inline
- `ScopedKeys.b64` — sync/ScopedKeys.kt:118 — URL decoder, trims `=`
- `SyncCrypto.b64decode` — sync/SyncCrypto.kt:82 — std decoder, MIME fallback, null on error
- HawkAuth — sync/HawkAuth.kt:70-82 — std encoder inline
- AccountStore — data/AccountStore.kt:50, 66, 143, 209 — std encode/decode inline
- `FaviconLoader.dataBytes` — favicon/FaviconLoader.kt:417 — android.util.Base64 DEFAULT
**Verdict:** deliberate (alphabets differ by wire format) except one duplicate.
- SAFE-MERGE: SyncBackPlan.newSyncId → `base64url(bytes)` (same package; SyncBackPlanTest pins id length/alphabet).

### Percent / URL encoding
- `URLEncoder.encode(…,"UTF-8")` inline — engine/ErrorRules.kt:175 (`enc`), search/SearchEngine.kt:41 (`fill`), search/OpenSearch.kt:45-46, sync/Pairing.kt:44 — form encoding (`+` for space)
- `SyncClient.encodedBSOId` — sync/SyncClient.kt:348 — RFC 3986 unreserved, `%XX` upper
- `SyncClient.encodeUnreserved` — sync/SyncClient.kt:365 — URLEncoder + `%20`/`~` fix-ups
- `FaviconLoader.percentDecodeToBytes` — favicon/FaviconLoader.kt:427 — decode without `+`→space
**Verdict:** deliberate (form vs RFC 3986 vs Hawk-signed ids; ported code). encodedBSOId and encodeUnreserved overlap inside SyncClient: ported verbatim, leave.

### HTML entity decoding
- `ImportParsers.unescape` — data/ImportParsers.kt:109 — numeric (dec/hex) + amp/lt/gt/quot/apos/nbsp
- `FaviconDiscovery.decodeEntities` — favicon/FaviconDiscovery.kt:235 — amp, quot, #39, apos, lt, gt only (ported)
**Verdict:** drifted (favicon misses numeric entities like `&#x2F;`).
- NEEDS-DECISION: FaviconDiscovery.decodeEntities → ImportParsers.unescape (move to a shared helper); decodes more hrefs correctly but changes which icon URL is tried. ImportParsersTest pins unescape; add a favicon href case.

### Charset / text decoding
- `HtmlText.htmlString` — favicon/HtmlText.kt:9 — header or meta charset, UTF-8 default
- `Importer.text` — data/Importer.kt:94 — UTF-8 only
- UpdateCheck body — update/UpdateCheck.kt:36 — `readText()` platform default (UTF-8)
**Verdict:** deliberate (different sources).

### HTTP connection setup
- `KoanHttp.open` — engine/KoanHttp.kt:24 — Gecko UA, both timeouts (used by Suggestions, PageVideo)
- `FaviconLoader.fetchDocument` — favicon/FaviconLoader.kt:266 — own HttpURLConnection, manual redirects, fake desktop-Chrome-on-Android-14 UA (line 47)
- `FaviconLoader.downloadBytes` — favicon/FaviconLoader.kt:371 — own connection, same fake UA
- `UpdateCheck.check` — update/UpdateCheck.kt:30 — own connection, UA `Koan/<version>`
- `UrlConnectionTransport` — sync/SyncTransport.kt:44 — sync stack, UA `Z-Sync/1.0 (Android)` (FxAClient.kt:355)
**Verdict:** drifted (three different User-Agents outside sync; KoanHttp's KDoc says Koan's own requests send the engine UA).
- NEEDS-DECISION: FaviconLoader → KoanHttp.open (UA changes from fake Chrome to Gecko UA: some sites may serve other icons; privacy-wise better, docs/PRIVACY.md may mention it). UpdateCheck → KoanHttp.open (GitHub sees Gecko UA instead of `Koan/x`). Sync transport stays (ported, Mozilla servers).

### Capped stream read
- `KoanHttp.readCapped` — engine/KoanHttp.kt:32 — 16 KB buffer, null when total > max (KoanHttpTest)
- `Importer.readAtMost` — data/Importer.kt:101 — DEFAULT_BUFFER_SIZE, null when total > limit
- `FaviconLoader.downloadBytes` inline loop — favicon/FaviconLoader.kt:384-393 — 8 KB buffer, null when > MAX_FAVICON_BYTES
- `FaviconLoader.fetchDocument` inline loop — favicon/FaviconLoader.kt:292-299 — truncates to first DOCUMENT_BYTES (not null)
**Verdict:** duplicate (first three: same contract "whole body or null past the cap"); the fourth is deliberate (truncate).
- SAFE-MERGE: Importer.readAtMost and FaviconLoader.downloadBytes loop → `KoanHttp.readCapped` (or move readCapped to a neutral util file; it isn't HTTP-specific). KoanHttpTest pins the contract; add exact-limit case (readAtMost allows exactly `limit`, readCapped too: `> max`).

### Disk cache: safe file for a key, atomic write, trim
- `ThumbnailStore.fileFor` — thumbs/ThumbnailStore.kt:231 — rejects `/` and leading `.`, must exist
- `BakedBlur.fileFor` — thumbs/BakedBlur.kt:207 — identical body; same guard repeated in `BakedBlur.write` :196
- `IconStore.fileFor` — favicon/IconStore.kt:116 — alnum hash + version suffix (different)
- tmp+rename writes — thumbs/ThumbnailStore.kt:104-112 (deletes tmp on failure), thumbs/BakedBlur.kt:200-204 (deletes tmp on failure), favicon/IconStore.kt:106-110 (no tmp cleanup), favicon/FaviconLoader.kt:237-241 (index; falls back to direct write), privacy/SealedFile.kt:20-22
- non-atomic writes — favicon/FaviconLoader.kt:352 (`writeDiskFile`), data/HistoryDeletions.kt:39
- trims — `ThumbnailStore.trimDisk` :201 (bytes, down to 80%, oldest first), `FaviconLoader.trimDiskCache` :359 (bytes, oldest first, to cap), `FileThumbs.trim` engine/downloads/FileThumbs.kt:76 (count, keep newest 300)
**Verdict:** duplicate (ThumbnailStore/BakedBlur fileFor + key guard); drifted (atomic write cleanup, trim policies).
- SAFE-MERGE: BakedBlur.fileFor + its write() guard and ThumbnailStore.fileFor → one internal `safeChild(folder, key)` in thumbs/ (same package, pure; pin with a JVM test on `../x`, `.x`, `a/b`).
- NEEDS-DECISION: a shared `writeAtomically` for IconStore/FaviconLoader/HistoryDeletions (adds tmp cleanup / atomicity: behaviour on failure changes). Trim policies: deliberate (bytes vs count by cache kind).

### Bitmap: pixel read, blankness, luminance
- `Bitmap.argbPixels` — favicon/OpaqueBounds.kt:12 — whole-image IntArray
- `IconStore.isDark` manual getPixels — favicon/IconStore.kt:158 — same as argbPixels inline
- `BlankCheck.looksBlank` — thumbs/BlankCheck.kt:17 — flat colour (dominant colour, 0.05% tolerance)
- `ThumbnailStore.looksBlank` — thumbs/ThumbnailStore.kt:225 — adapter (hardware copy) over BlankCheck
- `SvgRasterizer.isBlank` — favicon/SvgRasterizer.kt:42 — every 4th pixel fully transparent
- `IconStore.isDark` — favicon/IconStore.kt:155 — Rec.709 mean of opaque px < 0.25
- `SiteGlyph.grey` — favicon/SiteGlyph.kt:44 — Rec.709 luminance with contrast
**Verdict:** deliberate (blank = flat colour vs transparent; dark vs glyph contrast) with one duplicate pixel read.
- SAFE-MERGE: IconStore.isDark's `IntArray(w*h).also { getPixels }` → `bitmap.argbPixels()` (same package, identical). Luminance coefficients could share a `luminance(argb)` helper (IconStore 0-1 double vs SiteGlyph float) — trivial, OpaqueBoundsTest-style pin needed.

### In-memory caches (LruCache sizing)
- ThumbnailStore — thumbs/ThumbnailStore.kt:37 — w*h*4, tier budget
- BakedBlur — thumbs/BakedBlur.kt:41 — sum w*h*4, tier budget
- IconStore — favicon/IconStore.kt:36 — w*h*4, 16 MB
- FaviconLoader — favicon/FaviconLoader.kt:68 — byteCount, 20 MB
- FileThumbs — engine/downloads/FileThumbs.kt:18 — 64 entries (count)
- SiteGlyph — favicon/SiteGlyph.kt:27 — 256 entries
**Verdict:** deliberate (ImageBitmap has no byteCount; budgets per cache). IconStore/FaviconLoader fixed 16/20 MB ignore DeviceProfile tiers: NEEDS-DECISION (low-RAM phones).

### ID generation
- `SpaceEntity.newUuid` — data/Entities.kt:34 — `{uuid}` braced (Zen format)
- `TabEntity.newZenTabId` — data/Entities.kt:103 — `<ms>-<uuid>`
- `ZenSpaces.newTabRecordId` — sync/ZenSpaces.kt:914 — lowercase uuid
- `CustomEngines.newId` — search/CustomEngines.kt:15 — `custom:<uuid>`
- `newSyncId` — sync/SyncBackPlan.kt:38 — 12-char base64url (Places id)
- plain `UUID.randomUUID().toString()` — data/Bookmarks.kt:21, data/EssentialEdits.kt:27, data/PinEdits.kt:68, data/Importer.kt:85, data/Logins.kt:129, engine/TabManager.kt:225, :250, engine/auth/WebAuthnController.kt:104
**Verdict:** deliberate (formats are wire/DB formats). Plain-UUID call sites are one-liners: leave.

### JSON helpers
- tolerant `optStringOrNull` / `optDoubleOrNull` / `optStringList` — sync/ZenSpaces.kt:640-660 — null for missing/JSON null/wrong type
- `optString(k).ifEmpty { null }` inline — privacy/PrivateVault.kt:63-69, search/CustomEngines.kt:36-43, data/LibrarySync.kt:44-45, sync/FxAClient.kt:231-233 — returns the literal "null" for a JSON null
- nullable boolean inline twice — sync/ZenSpaces.kt:573-574, :909 — `has && !isNull → optBoolean`
- JSONArray → list loops — data/RecentEmoji.kt:12, privacy/PrivateBookmarks.kt:77, privacy/PrivateVault.kt:57, sync/SyncClient.kt:273, sync/ZenSpaces.kt:657
- versioned `{"v":1,…}` encode/decode — privacy/PrivateVault.kt:38/54, privacy/PrivateBookmarks.kt:71/76
**Verdict:** drifted (JSON null handling differs; inputs are our own files except LibrarySync/FxAClient which read Mozilla servers).
- SAFE-MERGE (intra-file): ZenSpaces.kt:573-574 and :909 → a private `optBooleanOrNull` next to optStringOrNull (ZenSpaces contract fixtures pin).
- NEEDS-DECISION: LibrarySync `optString(…).ifEmpty{null}` on server JSON → optStringOrNull ("null" strings from a server record would stop being kept).

### Gecko preference setting
- `GeckoPrefs.applyFind` — engine/GeckoPrefs.kt:42 — build SetGeckoPreference list, `setGeckoPrefs(...).accept { log "Not set" }`
- `PrivacyEngine.setPrefs` — privacy/PrivacyEngine.kt:76 — same, with Bool/Int/String switch and same log lines
**Verdict:** duplicate.
- SAFE-MERGE: move PrivacyEngine.setPrefs' typed builder + accept/log into GeckoPrefs (`GeckoPrefs.set(values: Map<String, Any>, what: String)`) and have applyFind call it. Same calls, same logs (tag differs: "GeckoPrefs" vs "PrivacyEngine"; keep tag as parameter). Not JVM-callable (Gecko); pin the map building (GeckoPrefsTest exists for findPrefs).

### GeckoResult / callback → coroutine
- `GeckoResult<Void>.awaitDone`, `GeckoResult<T>.await` — engine/SitePermissions.kt:190, :195 — private
- `captureThumbnail` suspend wrapper — engine/TabManager.kt:692, :711 — written twice in the same file
**Verdict:** duplicate (intra-file in TabManager).
- SAFE-MERGE: TabManager.kt:692 and :711 → one private `suspend fun GeckoView.capture(): Bitmap?`. SitePermissions' helpers are private and used once: leave unless another file needs them.

### Debug-only logging / dev-build gate
- `StackLab.available` (ui/overview/StackLab.kt:36) = DEBUG || dev || staging — used by engine/StartTrace.kt:15, engine/ErrorTabs.kt:66, :73, MainActivity.kt:226
- `capLog` — engine/TabManager.kt:752 — `BuildConfig.DEBUG` only; marked TEMPORARY; `id.take(8)` while `short()` (:789) does the same
- `devBuild` — MainActivity.kt:399 — DEBUG || dev (no staging)
- plain release logs: KoanLinks (ExternalLinks.kt:230), KoanSyncWrite (SyncWrite.kt:239), KoanLibrary, KoanSync, KoanUBlock, KoanStores, KoanDownloads, KoanPageImage, GeckoPrefs, PrivacyEngine, KoanScopes
**Verdict:** drifted (three gates; engine depends on a ui class for its gate).
- SAFE-MERGE: TabManager.capLog `id.take(8)` → `short(id)` (same output).
- NEEDS-DECISION: capLog gate DEBUG → StackLab.available (logs in dev/staging too) or delete (marked temporary); MainActivity devBuild excludes staging on purpose? (FLAG_SECURE switch); moving `StackLab.available` to a non-ui `BuildFlags` object is a pure move (SAFE once decided).

### Persisted small state (prefs)
- DataStore via `safePreferencesDataStore` — data/Settings.kt:17, data/AccountStore.kt:105, data/LastPlace.kt:11, engine/SitePermissions.kt:19
- SharedPreferences — engine/ExternalLinks.kt:53 (app_links), engine/Components.kt:95 (error_stand_ins), data/HiddenLogins.kt:12, data/HistoryDeletions.kt:13, data/SyncWrite.kt:51
- string-set add/remove/save — data/HiddenLogins.kt:16-24 and data/HistoryDeletions.kt:19-25 — same shape (HiddenLogins also a StateFlow and skips no-op writes)
- `Settings.flag` — data/Settings.kt:308 — Flow + setter pair; many setters still hand-written (`setPictureInPicture`, `setSearchSuggestions`, …)
**Verdict:** drifted (two storage APIs; SharedPreferences where a synchronous read is needed at start — deliberate there).
- NEEDS-DECISION: HiddenLogins/HistoryDeletions → one `PrefsStringSet` (Robolectric pin needed; low value). Hand-written boolean setters in Settings → `flag()` (SettingsTest pins; pure refactor but touches many call sites: consider SAFE after reading SettingsTest).

### Intents: app links and sharing
- intent from link — engine/ExternalLinks.kt:88 and :136 — `if intent: parseIntent else ACTION_VIEW` + BROWSABLE + NEW_TASK, written twice; "No app can open this link"/"isn't installed" message written twice (:99, :143)
- `ReturnToApp.relays` — engine/ReturnToApp.kt:32 — VIEW+BROWSABLE+package query
- share — engine/downloads/Downloads.kt:62 (ACTION_SEND) and :125 (SEND_MULTIPLE) — chooser + GRANT_READ + NEW_TASK each
- incoming routing — MainActivity.kt:294-298, widget/WidgetActivity.kt:95, SearchSelection.kt:19
**Verdict:** duplicate (ExternalLinks intra-file), deliberate elsewhere.
- SAFE-MERGE: ExternalLinks.kt:88/:136 → private `linkIntent(uri, scheme)`; the two "no app" messages → private `noAppMessage(scheme)`. Not JVM-tested (Android Intent): pin with Robolectric or keep as pure extract with no logic change.

### Download file presence
- `Downloads.fileThere` — engine/downloads/Downloads.kt:44 — `runCatching { files.fileExists }.getOrDefault(false)`
- `CheckedDownloadFiles.openFile` inline — engine/downloads/CheckedDownloadFiles.kt:18 — same
- `DuplicateDownloads.exists` — engine/downloads/DuplicateDownloads.kt:45 — same
- `Downloads.delete` fileStillThere — engine/downloads/Downloads.kt:79 — without runCatching (a throw here propagates)
**Verdict:** duplicate (+1 drifted).
- SAFE-MERGE: one internal `DownloadFileUtils.hasFile(folder, name)` in engine/downloads, used by the first three (CheckedDownloadFilesTest, DuplicateDownloadsPrivateTest pin).
- NEEDS-DECISION: Downloads.delete's check → hasFile (a throwing check would then mean "gone" and drop the row).

### Content-resolver metadata
- `Importer.nameOf` — data/Importer.kt:112 — DISPLAY_NAME query
- `FileThumbs.statOf` — engine/downloads/FileThumbs.kt:84 — `_size`/`date_modified` query
**Verdict:** deliberate (different columns).

### Retry / transient errors / waits
- `SyncWrite.isTransient` — data/SyncWrite.kt:243 — message starts "HTTP 5"/"HTTP 429"
- `SyncClient.isCancellationError` — sync/SyncClient.kt:371
- FxA poll — sync/FxAClient.kt:266 — 40 × 3 s
- periodic pull — data/SpacesSync.kt:85
**Verdict:** deliberate (no shared backoff; each is single-use).

### Time / size constants and formats
- `UpdateRules.DAY_MS` — update/UpdateReminder.kt:31; `FaviconLoader.DISK_TTL_MS` 30 days inline — favicon/FaviconLoader.kt:42; SearchModel `86_400_000.0` — search/SearchModel.kt:147
- `MB`/`GIB` — DeviceProfile.kt:35, :70; `20 * 1024 * 1024` — data/Importer.kt:120, favicon/FaviconLoader.kt:68; `16 * 1024 * 1024` — favicon/IconStore.kt:36
- date stamps — data/SyncWrite.kt:199 (`yyyyMMdd-HHmmss`), :231 (`d MMM HH:mm`), engine/UBlock.kt:103 (`yyyyMMdd`)
**Verdict:** deliberate (one-off constants; no shared size/date formatter outside ui).

### Colours: window background (res) vs Tokens
- `koan_base` light — res/values/colors.xml:3 — `#FFFFFF`, comment says "the Light theme base"
- `koan_base` dark — res/values-night/colors.xml:3 — `#121214` (= Tokens Dark Base, ui/theme/Tokens.kt:194)
- Tokens Light Base — ui/theme/Tokens.kt:132 — `#F5F5F7`
**Verdict:** drifted (light window background is white, Base is #F5F5F7: a white flash before the first frame).
- NEEDS-VISUAL-DECISION: set `koan_base` light to `#F5F5F7` (or fix the comment).

### Colours: error page (assets) vs Tokens
- CSS vars — assets/errorpages/error.html:15-19 — Light `#F5F5F7`/`#1C1C1E`, Private `#DEDAF0`/`#17142E`, Dark `#121214`/`#FFFFFF`, Night `#110F24`/`#FFFFFF` — all match Tokens.kt:132/134, :256/:258, :194/:196, :322/:324
- soft fill — error.html:15-19 — `rgba(28,28,30,.07)`, `rgba(23,20,46,.08)`, `rgba(255,255,255,.10)` — no named token (closest: dark CloseButton 10%, Tokens.kt:203; light has no 7% TextPrimary token)
- icon grid — error.html:61-70 — hand-copied KoanIcons-style paths (offline, search, hourglass, unplug, unlocked, lockSlash, blocked, page)
**Verdict:** deliberate (static asset Gecko loads; it can't read Compose tokens), values in step today.
- SAFE (pin, not merge): a JVM test that reads error.html and asserts its four Base/Text pairs equal KoanPalette values (catches the next palette change).
- NEEDS-VISUAL-DECISION: map the soft fill to a real token (e.g. CloseButton) and the icon paths to KoanIcons' (if KoanIcons has offline/hourglass equivalents).

### Colours: find-in-page (Gecko)
- `GeckoPrefs.findPrefs` — engine/GeckoPrefs.kt:24 — reads KoanPalette FindCurrent/FindMatch(+Text) directly
**Verdict:** single implementation (good).

### Colours / surfaces: home-screen widget
- `widget_text` — res/values/colors.xml:7 `#6E6E73` (= Tokens Light Icon, Tokens.kt:138), night `#9EFFFFFF` (= a Tokens dark label, Tokens.kt:246)
- `widget_icon` — light `#6E6E73` (= Light Icon), night `#AEAEB2` (Tokens Dark Icon is `#98989D`, no `#AEAEB2` in Tokens)
- `widget_pressed` / `widget_icon_pressed` — `#141C1C1E`, `#1A1C1C1E` / `#1AFFFFFF`, `#24FFFFFF` — state layers, no token
- pill — res/drawable/widget_bg.xml (28dp mask radius), widget_pill.9.png ×2 (surface, edge, shadow baked by tools/widget-background.py), res/layout/widget_search.xml (72dp, 56dp visible pill, paddings 18/7, 16sp medium text, 48dp icon boxes), res/drawable/widget_icon_bg.xml (20dp ripple)
- `widget_k` gradient — res/drawable/widget_k.xml:18-20 — `#FF5FA2`/`#B46BFF`/`#4F8DFF` (= Brand Pink/Violet/Blue, Tokens.kt:478-480)
**Verdict:** deliberate (RemoteViews can't use Compose tokens; DESIGN_SYSTEM "Search widget" is the source) with one drift.
- NEEDS-VISUAL-DECISION: dark `widget_icon` `#AEAEB2` vs Tokens dark Icon `#98989D`.

### Icons duplicated as vector XML
- `ic_widget_mic` — res/drawable/ic_widget_mic.xml:9 — path identical to `KoanIcons.Mic` (ui/icons/KoanIcons.kt:219)
- `ic_widget_qr` — res/drawable/ic_widget_qr.xml — QR scan glyph (no KoanIcons counterpart found by name)
- `pip_play`, `pip_pause`, `pip_back10`, `pip_ahead10`, `pip_audio` — res/drawable/pip_*.xml — filled/white versions of the player's glyphs (KoanIcons.Play/Pause are stroked outlines, KoanIcons.kt:236, :369)
- K mark — res/drawable/ic_launcher_monochrome.xml (108 viewport, black), res/drawable/widget_k.xml (24 viewport, gradient), res/drawable-nodpi/koan_k.webp (raster), res/drawable-nodpi/koan_icon.webp + mipmap ic_launcher_background.webp ×5 (raster app icon)
- `ic_launcher.xml` / `ic_launcher_round.xml` — res/mipmap-anydpi — byte-identical content
- Zen icons — res/drawable/zen_*.xml (87 files) — Zen's own set, no two identical (md5 checked); pairs `zen_globe`/`zen_globe_1`, `zen_star`/`zen_star_1`, `zen_square`/`zen_squares` are different drawings
**Verdict:** deliberate (RemoteViews / RemoteAction / launcher need resources; PiP uses filled glyphs for legibility at 24dp; launcher round = standard pair; Zen icon names mirror Zen).

### Baseline profiles
- res none; generated/baselineProfiles/baseline-prof.txt and startup-prof.txt — byte-identical (28 469 lines)
**Verdict:** deliberate (both written by the baseline-profile plugin; don't hand-edit).

### Built-in extensions (JS + Kotlin bridges)
- Kotlin: `PageExtension` (engine/PageExtension.kt:21) install + per-tab handler, `PageBridge` (engine/PageBridge.kt:21) request/reply; users PageEngines, PageImages (bridge), PageHeights, PageVideo (extension)
- tab→session lookup `store.state.findTab(id)?.engineState?.engineSession` — engine/PageBridge.kt:58, engine/PageHeights.kt:53, engine/PageVideo.kt:130 (tabOf, by port)
- JS: connectNative + pagehide disconnect — assets/extensions/opensearch/content.js:25-39, pageimage/content.js:67-81 (request/reply, same shape), pageheight/content.js:32-44, video/content.js:32-41
**Verdict:** deliberate (already factored in Kotlin; JS content scripts can't share a file without a bundler). The two id-reply scripts (opensearch, pageimage) share ~12 lines of port boilerplate: leave.

### Widget scan card surface
- `FoundCard` — widget/WidgetScan.kt:142 — Card colour, 28dp radius, 12dp margin, 20dp padding, 16dp gap, 17sp/15sp text, local `WidgetScanTokens` (:168)
- (ui-side sheet/card kit lives in ui/**, audited by others)
**Verdict:** likely drifted from the ui card/sheet kit (local tokens instead of shared ones).
- NEEDS-VISUAL-DECISION: replace FoundCard's surface with the ui kit's card/sheet component (compare with the ui audit's "sheets"/"cards" role).
