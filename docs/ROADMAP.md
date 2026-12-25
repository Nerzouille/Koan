# Roadmap

M0–M3 and M5 were done strictly in order, each ending with its acceptance criteria met on the
real phone, unit tests green, a summary to the owner and a git tag `m<N>`. Since v0.3.0, M4, M6
and M7 move forward in parallel, one item or batch at a time on its own branch from `dev`
(CLAUDE.md rule 1); there is no `m<N>` tag for them until they are finished.

**Order (changed 2026-10-15):** M0 → M1 → M2 → M3 → **v0.1.0 pre-release** → **M5** → **M4** → M6 →
M7. Browser essentials come before the motion polish, so Koan can become the daily browser sooner.
Milestone numbers are kept as they are.

## Status (2026-12-24)

Latest release **v1.0.0-beta.3** (pre-release, 2026-12-11; beta.2 on 2026-12-04, beta.1 on 2026-11-13).
Branches and how to build/test/release: `docs/HANDOFF.md`.

| Item | Status | Where | Next concrete step |
|---|---|---|---|
| M0 Skeleton browser | Done | tag `m0` | — |
| M1 Overview UI | Done | tag `m1` | — |
| M2 Sign in + read Spaces | Done | tag `m2` | — |
| M3 Real tabs | Done | tag `m3` | — |
| v0.1.0 pre-release | Done | tag `v0.1.0` | — |
| M5 Browser essentials | Done | tag `m5`, v0.2.0 / v0.2.1 | — |
| Android 11+ (minSdk 30) | Done | v0.3.0 | — |
| Releases up to 1.0.0-beta.3 | Done | tags on `main` | — |
| **1.0.0-beta.4** | **Merged into `dev` and pushed (2026-12-24), not released** | `dev` | The release checklist (`CLAUDE.md`): merge into `main`, tag, publish. |
| Stack motion | Done in beta.3 | tag `v1.0.0-beta.3` | The stack follows the finger 1:1 and lands with a light spring; the tilt was tried and dropped by the owner. E6 and E7 merged; E8 left ("Batch 4 leftovers"). |
| **M6 Write-back: Zen Spaces** | **Next, research only** | — | Step 0 of `docs/plans/SPACES_WRITE_PLAN.md`: read Zen's own sync source, no code. Passwords and history are done and running on the owner's account since 2026-11-10 (`docs/SYNC_WRITE.md`). Spaces writes stay behind `writeBackEnabled` (off, not in the UI; `sync/SpacesWriteGate.kt`). |
| M4 Motion polish | **Partly done** | `dev` | Done: card flies page ↔ stack, long-press lift, swipe-to-close, Undo toast, Back shrinks the page into its card, the Cast stack (beta.2). Stack motion shipped in beta.3. Not started: stack compression / elastic trailing, new-tab grow, close collapse, JankStats, search backdrop retry. |
| M7 Delights | **Partly done** | `dev` | Done: `@engine` shortcuts and the new search (beta.2), custom engines, Undo close, Recently closed, background audio, the video player with captions / quality / tracks, picture-in-picture, error pages, the home-screen search widget (#5). Not started: everything else below. |
| Private mode | Done | since beta.1 | Open points in `docs/HANDOFF.md` "Private mode". |
| **Landscape (beta.4)** | **Works, design to be redone** | `dev` | The sidebar, on for everyone. Next: the redesign ("Before 1.0" below); the rail and tab drawer experiments (`lab/landscape`) are not merged. Also left: tablets, pins in a space with folders. Spec of today's version: `docs/design/LANDSCAPE_SPEC.md`. |
| **Local spaces (beta.4)** | **In progress** | `dev` | Steps 1 (data model v9/v10) and 2 (Settings › Spaces, edit sheet, overview long press, the strip's "+") done and in `dev`. Next: step 3 (pins, Essentials, move). Plan: `docs/plans/LOCAL_SPACES_PLAN.md`; "For 1.0.0-beta.4" below. |
| Google Play | Prepared, not merged | `feat/play-store` | Regression pass on the POCO, then merge into `dev` when the owner says. Plan: `docs/plans/PLAY_STORE_PLAN.md`; "Google Play" below. |
| Batch 4 leftovers | E6, E7 done in beta.3; E8, F6, G3 not scheduled | — | "Batch 4 leftovers" below. |

## Before 1.0

Goal for 1.0: everything polished. Open items (Nerzouille, 2026-12-24):

- **Tab reorder:**
  - Bug: in the landscape overview, a card only moves by one position.
  - The reorder animations are wrong.
  - Moving a tab in the sidebar animates oddly in the overview.
- **History, selection mode:**
  - A tab group can't be expanded once selection has started, so it is all or nothing. Workaround:
    expand the group before the long press.
  - "Recently closed" entries can't be selected together with history, and only one at a time. This
    is intentional in the code today (`ui/history/HistoryScreen.kt`), to revisit.
- **Landscape redesign:**
  - The sidebar / rail itself.
  - Access to Essentials and pins without taking the whole height.
  - Equal icon sizes.
  - The held-tab card: too big and too rounded, and not linked to the held row.
  - An overview that is coherent with the sidebar.
- **Design system:** regenerate the tokens and type from the code, with real screen captures, before
  the redesign in Claude Design.

## M0 — Skeleton browser (≈ 2–4 days)
- Gradle project, package `dev.nerzouille.koan` (rename if owner prefers), Compose, single activity.
- GeckoView via android-components rendering one tab; bottom toolbar with address pill, back, menu.
- Type URL or search (DuckDuckGo default) → loads. Back/forward, reload, progress bar.
- Decide android-components vs raw GeckoView; log the decision in `ARCHITECTURE.md`.
**Done when:** can browse normally on the phone in a release build.

## M1 — Overview UI with fake data (≈ 1 week) ← the fun part, UI first
- Room schema from `ARCHITECTURE.md`; seed 3 fake spaces with gradients and 8–15 tabs each.
- Space overview: header, essentials grid, overlapping card stack, workspace bar, gradient bg.
- Workspace bar paging with parallax + gradient blend + haptics.
- Swipe-to-close, tap ✕, long-press reorder (reorder within space is enough here).
- Placeholder thumbnails (favicon-colored gradients).
**Done when:** the overview feels great on the phone at full refresh rate with 50 cards; no jank in
System Trace during scroll and space switching.

## M2 — Sign in + read Zen Spaces (≈ 1 week)
- Clone Z-Sync into `reference/`, port the sync layer (see `SYNC.md`), port contract tests.
- Mozilla sign-in screen (re-skinned), TOTP prompt, encrypted credential storage, sign-out.
- Pull `spaces` + `prefs` into Room; overview now shows real spaces, essentials, pinned/normal tabs,
  folders, splits. Pull-to-refresh, background refresh rules.
**Done when:** all contract fixtures pass, and the phone shows the same Spaces as Zen on the PC.

## M3 — Real tabs in spaces (≈ 1–2 weeks)
- Open a card → real engine tab (simple crossfade transition for now).
- New tab in current space; navigation updates title/url/favicon in Room.
- Tab lifecycle: max 4 live sessions, suspension/restore, trim-memory handling.
- Thumbnail capture + disk LRU + async decode.
- Swipe on address pill switches spaces in page view.
- State survives process death (restore last space/tab).
**Done when:** daily browsing across spaces works for a few days without lost tabs or crashes.

## v0.1.0 — First pre-release (after M3)
- Release hygiene: dev menu items and fake stress-fill data exist in debug builds only. A fresh
  install without a Mozilla account is a plain browser with one local space and an optional
  "Connect your Zen Spaces".
- versionName 0.1.0, `CHANGELOG.md` with what works and the known limitations.
- Signed arm64-v8a release APK, attached to a GitHub **pre-release** tagged `v0.1.0`.
**Done when:** first run checked on a clean install, the APK updates the owner's install without
losing data, and the owner has approved and published the release.

## M5 — Browser essentials (≈ 1–2 weeks) — done 2026-10-19 (tag `m5`, v0.2.0 beta)
- Read-only passwords from Firefox Sync → login autofill. History + bookmarks → search suggestions.
- uBlock Origin install via add-ons; add-on manager in settings.
- Downloads, site permissions, context menu (open in new tab / in Glance later / copy link),
  find in page, share, default-browser intent filters.
- About: one GitHub releases check when About opens ("Up to date" / "Update available"), never
  polled in the background.
- Logins saved on the phone ("Save in Koan, this phone only") stay local and encrypted until M6.
**Done when:** owner can uninstall Opera.

### For 1.0.0-beta.4: local spaces (in progress)

Koan without a Zen account: spaces made on the phone, pins and Essentials, containers. Plan and
owner decisions: `docs/plans/LOCAL_SPACES_PLAN.md` (approved 2026-12-09). Steps 1 and 2 are
in `dev` with beta.4; the others are still to do.

| Step | What | Status |
|---|---|---|
| 1 | Data model v9 (local spaces survive sync, Essentials buckets, `containers` table) + v10 (`spaces.theme`) | Done |
| 2 | Settings › Spaces, the space edit sheet (name, icon, colour), overview header long press, the "+" at the end of the sheet's strip | Done (no "New space" in the dock's switcher, owner 2026-12-18) |
| 3 | Pins, Essentials, Move to space; **Settings › Spaces › Separate Essentials per container** (off by default, as in Zen) | Next |
| 4 | Export / Import (JSON, merge by id) | Not started |
| 5 | Onboarding without Zen | Not started |
| 6 | Containers the Zen way: Settings › Containers, a space's default container, the dot. **Existing tabs stay in their jar** when a space's default container changes; only new tabs take the new one | Not started |
| 7 | Forget site / Clear cookies across containers | Not started |

Owner tests per step are listed in the plan. Update path for beta.4: beta.3 → beta.4 on Koan Test
(migration v8 → v10, every tab, pin and Essential kept).

### Google Play

Koan on Google Play next to the GitHub releases, same signing certificate through Play App Signing.
Plan: `docs/plans/PLAY_STORE_PLAN.md` (signing trap §1, size §2, listing and policy §3).
`feat/play-store` holds the app changes (update check hidden when installed from Play, the "Fetch
missing site icons" switch, the upload-key AAB build, PRIVACY's Google Play section): not merged,
regression pass pending. Open: the data safety answer on encryption in transit while site icons can
be fetched over plain HTTP.

### Shipped in 1.0.0-beta.3 (2026-12-11)

Status bar Hide on scroll, Import from another browser, Forget site, the update reminder, download
tiles, the 1:1 tab stack, calmer motion (no overshoot), Passwords asking first, the new ⋯ menu
order, the calmer dock, Firefox engine 161, Open with in more apps. Details: `CHANGELOG.md`.

### Shipped in 1.0.0-beta.2 (2026-12-04)

The new search (cards, `@` on the keyboard's tray), the Cast stack, Arc pull to refresh, Koan's own
error pages with auto-reload, the home-screen search widget (#5), passkeys and system autofill
(#16, #17), the player's captions / quality / audio and subtitles / Rotate, the translate icon,
the download ring and missing-file fixes, Find, Copy link text, the start page's New page and Open
link you copied. Details: `CHANGELOG.md`.

Still open from the beta.2 list (Known limitations of beta.2):

- **Passkeys: get Koan on password managers' trusted-browser lists.** Google Password Manager
  rejects Koan ("not in the list of trusted browsers"); the Mi password manager fails after its
  Create sheet. Koan's code can't fix this: find out how Bitwarden and Google add a browser.
- **A message when a passkey request fails:** today only the page sees the error. Show a short
  Koan message, e.g. "Your password manager doesn't support Koan for passkeys yet".
- **Save image on Google Images** before the full picture has loaded may still save the preview
  (`engine/PageImages.kt`, the `pageimage` extension).
- **Pull to refresh on Google results (watch only):** the page restores a few px of scroll after
  a reload, so the next pull first scrolls. Fix only if it shows up on other sites too.

### For 1.0.0-beta.3: stack motion (done: 1:1 follow and a light landing spring; tilt and parallax dropped; E8 left)

- **Parallax + drag tilt, tuned so it doesn't bounce** (owner, 2026-11-26): while dragging the
  stack, back cards move a little slower than the front and the dragged card tilts 2–4° with the
  drag speed, flat again at rest (tried on Cast in a dev build, 2026-11-26, then taken out).
- **With the gesture merges E6–E8** (batch 4 leftovers): one `NeighbourDrag` for the space pager
  and the tab swipe (E6), one drag loop (`awaitSlop` / `dragUntilUp`, E7) and one
  `Modifier.swipeToDismiss` with unified thresholds (E8), each with its JVM test. The owner checks
  the feel on a release build after each caller, the stack last (dropped if it feels different
  at all).
- Measure with `tools/perf` against beta.2 on the POCO (stack scroll and open) before keeping it.
  Hot paths read motion in layers only (CLAUDE.md rule 9).

### After the betas (GitHub issues, triaged 2026-11-20)

- **Links into a chosen space** (#12): a setting to open links from other apps in a given space
  (by kind of link), and a default space. Today they open in the current space.
- **Copy link from the address** (#8): a copy button in the address sheet (when you tap the URL).
  Not a long press on the pill: that's space mode. The ⋯ menu's copy button already exists.
- **Full URL in the toolbar** (#7): a setting to show the whole address in the pill instead of the
  site only.
- ~~**Search widget** (#5): a home-screen widget that opens Koan straight into search.~~ Done in
  beta.2 (`widget/`), with voice search and a QR scanner.
- **Firefox add-ons** (#4): install other add-ons from addons.mozilla.org, with an add-on manager
  and each add-on's settings. Today uBlock Origin is the only one. A big job.

### After beta.2 (owner, 2026-11-26)

- **Private mode's entrance as a gradient sweep:** switching Private on, its colours sweep in
  from the right; switching it off, they leave towards the other side. Don't touch the current
  transition before then: it was just stabilised (the interruptible flip, beta.1).
- **Payments, return to the same tab:** a bank or pay app (Revolut, …) sending you back to the
  checkout opens its return address in the tab that sent you to the app, not a new tab
  (`docs/plans/PAYMENTS_RESEARCH.md`, the small fix; owner, 2026-11-26).

### After beta.3 (research)

- **Hide on scroll on the compositor's clock:** drive the status bar's hide the way the dock's is
  driven, through GeckoView's dynamic toolbar / compositor (vertical clipping, the engine's own
  offset) instead of resizing the page view and gliding it in Koan's window. The page and the
  status bar would then move on one clock, with no speed bump at all, and the "wait for the page
  to be still, at most 0.4 s" rule (`DockState.statusSoon`, 1.0.0-beta.3) could go. Research
  first: whether GeckoView lets a second inset (the status bar's) collapse with the scroll, and
  how the page's top edge behaves (owner, 2026-12-11).
- **Status bar logic out of `DockState`:** its own small class (`DockState` is in the detekt
  baseline for its function count until then).

### After beta.4: design and vibe (drift report, owner 2026-12-19)

From `docs/design-drift-2026-12.md` (rule breaks §6, taste calls §8, vibe check §9) and the owner's
decisions of 2026-12-19 (recorded in koan-identity). Rules are koan-identity's sections (§1.2 =
bottom-anchored, §7.1 = checklist item 1). Each group in order of impact.

**Overview & drawer** (the most visible; one design exploration for all of it)
- **Dock in the overview:** the bottom row (History, field, tab counter, gear) reads as loose icons
  on a sheet, not one designed object. Rule §1.2, §7.1. Exploration: yes.
- **Blur behind the drawer (normal mode):** a neutral dark scrim over a blur of colourful thumbnails
  averages into a muddy grey-brown. Private looks good because base, scrim, sheet and blurred content
  share one hue family, so the blur reads as atmosphere. Options: (a) no rule change: desaturate and
  darken the blurred backdrop toward Base before the scrim; (b) a rule change: the current space
  colour tints the overview atmosphere at very low alpha (like Zen's space themes, and like Dusk /
  Night for private); §2 would then read "space colours mark the space icon, the active switcher
  pill, and the overview atmosphere at ≤ N% (never cards, never behind web content)". Rule §1.1, §2.
  Exploration: yes, (a) and (b) side by side.
- **Empty drawer:** a left-aligned "No essentials or pinned tabs in Phone", then a plain centred
  "Connect your Zen Spaces" that doesn't look tappable. Zen comes first, against Koan working
  without Zen. Invite pins and Essentials made on the phone first, Zen second as a quiet button.
  Copy draft: "Nothing pinned in Phone yet" / "Long-press a tab to pin it or add it to Essentials."
  / quiet action "Sync with Zen Spaces". Rule §4 (voice), kit buttons, local spaces
  (`docs/plans/LOCAL_SPACES_PLAN.md`). Exploration: yes (with the dock).
- **Drawer bar and handle area:** the handle, the space pill and the dock row float with no
  structure between them. Rule §1.2, §3. Exploration: yes (same pass).
- **Sync button:** doesn't read as a button. Rule §4 (status line "Synced 2 min ago · Sync now"),
  kit `KoanButton`. Exploration: no, after the drawer design.

**Life & touch** (no rule change)
- **Press physics everywhere:** `pressScale` (`Motion.Press`) exists, but only the video player uses
  it; buttons, icon buttons, tiles and card choices have no press feel. Rule §1.5, §1.6.
  Exploration: no. Drift report §9.2 #4.
- **Sync success:** a sync that works is invisible since the header spinner went (only failure
  shows). New cards slide into the stack on `CardSlot`, no banner. Rule §1.4, §1.5. Exploration:
  small (timing). Drift report §9.2 #5.
- **Everything arrives from the dock:** fades became the default entrance. Search cards rise from
  the field with a short stagger, popups grow from their button, new download rows rise into place
  (Downloads has no `animateItem` today). Rule §1.2, §1.5. Exploration: yes (one choreography).
  Drift report §9.2 #3, §9.3 #11.
- **About: the K tilts with the phone:** a few degrees of 3D rotation from the rotation sensor, only
  while About is visible, frozen with Remove animations, rotation only, never a stretch. Rule §1.4,
  §5. Exploration: small. Drift report §9.3 #10.
- **Voice line for the private History empty state:** "Nothing kept. That's the point." Rule §4.
  Exploration: no. Drift report §9.5.

**Foundations**
- **Font: Google Sans Flex** (not Inter), licence check first, then the Typography pass (`Type.kt`
  already has per-class line heights and tracking). Rule §4, §6. Exploration: small. Drift report
  §5, §8.6.
- **Page actions at the bottom** (back and title stay at the top): `PageHeader`, `ListPage`, the
  Passwords selection header, the sign-in header, the scanner's Close. Rule §1.2. Exploration: small
  (one bottom action bar). Drift report §6.2, §8.5.

### Later (owner, 2026-12-19)

- **Tour sheet on `SheetState`:** the tour has its own sheet, drag (`swipeDownToClose`) and scrim.
  Moving it onto `KoanSheet` / `SheetState` would give it the shared drags, scrim and handle
  behaviour; it means rebuilding the tour sheet around its pager and open animation. Since the
  2026-12-19 night it already has the handle and the sheet's tick on drag-close.

### Testers (owner, 2026-12-11)

- **"Koan Beta" test app:** a build under its own id, installable next to Koan (its own name, icon
  badge and data), for testers on the risky releases: two-way sync, the local spaces migration,
  1.0. Testers keep their real Koan untouched while they try it. To decide: the id
  (`dev.nerzouille.koan.beta`), signing (the release key, so updates install over it), how it's
  published (a separate asset on the pre-release, or its own tag), and whether it ever talks to a
  real Mozilla account (two-way sync on a tester's real data is the risk it exists to contain).

### Batch 4 leftovers

From the batch 4 refactoring (merged 2026-11-12):

- **E8, `Modifier.swipeToDismiss`** with unified thresholds (E6 `NeighbourDrag` and E7 `awaitSlop` / `dragUntilUp` shipped in beta.3).
- **F6, favicons:** one decode path and one memory cache instead of `FaviconLoader`'s and
  `IconStore`'s; measure `dumpsys meminfo` before / after.
- **G3, tokens (only if wanted):** a spacing scale, kit-level tokens, then `Tokens.kt` split by
  feature (a pure move, last).

### Open items after v0.2.0 (not scheduled yet)
- **Search backdrop retry:** the old dim plus a subtle blur behind the suggestion cards only (also
  listed under M4).
- **Desktop site:** revisit the toggle.
- **Add to home screen:** a page as a launcher shortcut.
- ~~**Picture-in-picture** for video when leaving Koan.~~ Done with the video player.
- ~~**Private browsing**~~ Done (merged 2026-11-11, `docs/design/OVERVIEW_PRIVATE.md`).
- **Pull to refresh in chats:** a site whose list scrolls inside the page (not the page itself) may
  reload on a pull at the top of the list. Gecko doesn't say whether an inner list can scroll up.
- **Long screenshots:** GeckoView 160 implements Android's scroll capture ("Capture more" works
  on stock Android), but HyperOS's own scroll screenshot doesn't use it and stays greyed out in
  Koan. Option: Koan's own stitched full-page screenshot, or Save as PDF.
- **Page painted only down to where the keyboard was** (white below, stays while scrolling):
  seen twice on 2026-10-23 during adb tests, then never again (four sequences tried, old and new
  builds). Likely cause: GeckoView kept a keyboard height per tab, and a tab left with the
  keyboard up never heard it close; its keyboard listener is gone since b8cf703. Watch for it:
  note what was done just before.
- **Dock ignoring taps:** happened once on a Google AI mode tab (pill and tab count did
  nothing) after the phone sat ~10 min untouched (the screen may simply have been off); not
  reproduced since. Watch for it.

### Android 11+ (minSdk 30) — merged 2026-10-23, shipped in v0.3.0
- Runs on Android 11–13 too: no live blur below 12 (stronger dim instead), "copied" toasts below
  13, smaller memory budgets on phones under 6 GB (`DeviceProfile`). Audit: `docs/audits/MIN_SDK.md`.
- Tested as `preview-android11` (0.2.2-preview.1, versionCode 7): no frame or start-time
  difference on the owner's phone (`tools/perf`). v0.3.0 is versionCode 8.

## M4 — Motion polish (≈ 1–2 weeks, iterate with owner) — partly done (see Status)
- Hero open/close morph per `UI_SPEC.md` (springs, thumbnail → live swap, pre-scroll on close).
- Stack compression/elastic trailing while scrolling.
- New-tab grow animation, card lift/drop, close collapse.
- Baseline profile; JankStats logging in debug.
- Retry search backdrop: old dim + subtle blur behind the suggestion cards only.
**Done when:** owner signs off on the feel. Expect several rounds of tweaks.

## M6 — Write-back to Zen (≈ 1 week, careful) — in progress: passwords and history shipped; Spaces next (research first)
Done (details: `docs/SYNC_WRITE.md` "As built"):
- Passwords and history, each behind its own switch in Settings › Mozilla account (off by
  default). Phone-only logins go up only when "Passwords saved on this phone" is turned on.
- Conditional writes (X-If-Unmodified-Since), meta/global checks, one encrypted backup per
  collection before the first write, a first batch of 3 read back. Running on the owner's real
  account since 2026-11-10 (no throwaway account was used in the end).
- `writeBackEnabled` setting (off, not in the UI) and `sync/SpacesWriteGate.kt`: no request can
  write `spaces` while it is off.

Left:
- Bookmarks, then Zen Spaces (operations in the order listed in `SYNC.md`), Spaces against a
  throwaway Space first.
- No undo journal (the original plan had one): decide whether the backups are enough.
**Done when:** a tab added/closed/moved on the phone appears correctly in Zen desktop, and a 412
conflict is handled without data loss.

## M7 — Delights (open-ended)
- Pull-down for new tab, `@engine` search shortcuts, space menu (rename/icon/theme) if write-back
  for `space` records is added, "send to Zen" from share sheet, home-screen widget for a space.

### M7 ideas (to refine when we get there)

**Link gestures** (all start with a long-press on a link, so they never conflict with scrolling; a small link chip follows the finger, labelled with the action, haptic tick at the threshold; everything works one-handed from the bottom of the screen)
- **Glance**: long-press a link + drag UP → the page opens in a floating sheet over the current tab.
  - Controls live at the bottom of the sheet (thumb zone): a handle + two buttons, "Open as tab" and "✕". Android back also closes it.
  - Flick on the bottom handle: one direction promotes to a real tab, the other dismisses. Direction is a token, decide by testing (option A: up = open / down = dismiss, like the rest of Koan; option B: up = throw away / down = open, like the iOS app switcher).
- **Open in background**: long-press a link + drag DOWN → opens in a new background tab in the current space.
- **Open in another space**: while dragging a link down, the dock shows the space icons; dropping the link on one opens it in that space (in background).

**Tabs**
- **Undo close**: after closing a card (swipe or ✕), a small "Undo" toast for a few seconds.
  (Done: Back on a tab's first page since v0.2.0, and a card closed in the overview.)
- ~~**Recently closed**~~: done. A list of the last 25 closed tabs since v0.3.0, and **Reopen
  closed tab** in the tab counter's long-press menu since v0.4.0.
- **Previous tab**: double-tap the tab button → switch back to the previous tab (Alt-Tab style).
- **Glance a card** (maybe): long-press a card in the overview to preview it larger without switching. Same sheet as Glance. To evaluate.
- **Auto-archive**: phone-only tabs untouched for N days (setting) move to an "Archived" list instead of piling up. Never touches tabs that come from Zen.

**Pull to refresh**
- **AGSL shader glow** (Android 13+): bloom, noise and a refraction ripple on pull to refresh, at
  CGI quality or not at all. The night/12 prototype (`night/12-pull-glow`, not merged) is the
  starting point; it ships only if it looks premium on the phone at 120 Hz and stays within the
  frame budget, otherwise the current pull stays.

**Display**
- **Status bar hidden only while scrolling**: prototype on branch `statusbar`, works but a fixed
  bottom bar can still be off by one frame because Gecko's redraw timing varies; revisit if
  GeckoView adds a draw callback or top toolbar support. Earlier attempts below.
- (Tried and reverted 2026-10-27, before v0.4.0): the
  status bar would show at the top of a page and hide once it is scrolled down. Two attempts:
  first with the dock (1:1), then on its own past a scroll distance, back only at the top. Both
  slid the page down under the status bar (a layer translation) and counted that slide as extra
  dynamic toolbar so fixed bottom bars stayed above the dock. In real use it broke the bottom of
  the page: the page showed through the gesture-bar area again under fixed bottom bars, a black
  band plus the dock made two bars at the bottom, and it needed too much scroll to hide. Back to
  plain "Hide status bar" (hidden in the page view and its search sheet). A retry should leave the
  dock / fixed-bottom / keyboard layout untouched, e.g. resize the page once at the threshold
  instead of translating it, and be judged on chat sites and pages with fixed bottom bars first.

**Media**
- ~~**Background audio**: audio/video keeps playing with the screen off or Koan in the background, with media controls in the notification.~~ Done in v0.2.0.
- ~~**Picture-in-picture** for video when leaving Koan.~~ Done with Koan's video player (2026-11-11), with an "Audio only" action and a Settings › Display switch.
- **Video mini-player** (docs/VIDEO_PLAYER.md §6, built once on 2026-11-11 and set aside; a copy of that version is in `reference/mini-player-2026-11-11/`, local only): minimise a fullscreen web video to a card above the dock, visible all over Koan. Dropped for now because the page's own player kept playing in place under the card (Commons' modal player): it needs the page's player hidden or paused while minimised, and a live thumbnail (pages from another origin never give frames).
  Possible again with GeckoView 160's experimental picture-in-picture API
  (`PictureInPictureController.SessionPictureInPicture`): Gecko clones the playing video into a
  second session Koan hosts (a small GeckoView in the card), `setKeepActive` keeps the page
  painting while hidden, and Gecko shows its "playing in picture-in-picture" overlay on the
  original video. Kept for later: the API is experimental and Fenix doesn't use it yet.

**Phone → PC**
- **Send to PC now**: use Firefox Accounts "Send Tab to Device" (Koan registers as a device on the Mozilla account) so the page opens immediately on Zen desktop. Needs verification that Zen receives sent tabs (it's Firefox-based, so it should).
- **Add to a Zen space**: write the tab into a chosen Zen space via sync (requires M6 write-back); appears on desktop at the next sync.

**Parked**
- **Pins and Essentials in private mode:** dropped (owner, 2026-12-19). Pins that vanish with the
  session are just tabs with extra steps, and showing the normal Essentials in private puts your
  usual sites on the screen meant to hold nothing: private's emptiness is its identity. Possible
  later: an "open one of your Essentials privately" action from the normal drawer.
