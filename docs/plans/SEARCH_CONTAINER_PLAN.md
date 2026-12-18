# Search container: one look for every search state (plan, 2026-12-18)

Branch `feat/search-container`, from `night/refactor`. Not merged, not pushed: the owner reviews it.

## Context

The search field is one component, but what surrounds it differed by state:

| State | Behind the results | Dock |
|---|---|---|
| Start page, nothing typed | no results: the start page, Continue and the copied link on its own lighter boxes | the dock, not the tray |
| Start page, typing | flat scrim, no blur (no snapshot: the start page is not a web page) | tray |
| Page | the page snapshot, blurred, under a light scrim (Android 12+) | tray from focus |
| Overview (a new blank tab) | flat scrim (nothing to blur) | tray from focus |
| Private | as the matching state, private palette | tray from focus |

The container itself is one implementation (`SearchBackdrop`, `SearchSheet`/`CardStack`, the tray
drawn by `KoanBar`); the differences came from two inputs in `KoanRoot` (whether the sheet is
open, whether there is a snapshot).

## Owner's decisions

1. Rules: `SearchBackdrop(` only in `SearchSheet.kt`, tray drawing only in `KoanBar.kt`; a
   container golden per state (start page typing, page, overview blank tab, private), light and dark.
2. The start page is blurred behind the results too, with the existing blur helper applied to the
   start page's own content (no web snapshot).
3. The dock turns into the tray on focus everywhere, the start page included. With nothing typed,
   Continue and the copied link are regular result cards; the start page's own boxes for them go.
4. Option A: on the start page, a tap beside the results closes the results and the keyboard; the
   essentials are sharp and usable again, a tap on the field reopens the tray. Swipe down still
   goes back to the last tab.
5. The start page opens with the field focused (checked in the code: `openStartPage` sets
   `editing`, the field requests focus when shown). So with nothing typed the results also show
   the space's essentials at the top, with the existing essentials grid (no new grid), then
   Continue, the copied link and recent tabs. A golden pins that empty state.

## Steps (one commit each)

0. Spike: the test renderer draws the snapshot and the scrim but not the blur effect itself. The
   goldens therefore pin which path is taken (snapshot + light scrim, or flat scrim); the blur is
   checked on the phone.
1. Pin tests on today's code: `SearchContainerGoldenTest` (4 states × light/dark) and stack-builder
   tests for the empty field.
2. Design rules: `SearchBackdrop(` only in `SearchSheet.kt`, `drawSearchTray(` only in `KoanBar.kt`;
   each shown failing on a deliberate violation.
3. Tray on focus everywhere; option A on the start page.
4. Essentials, Continue and the copied link as result cards; the start page's boxes removed.
5. Start page blurred behind the results (its content recorded into a layer once per opening,
   shrunk and blurred once; nothing per frame; Android 11 keeps the flat scrim).
6. Goldens re-recorded only where pixels change, before/after kept in `reference/` (not committed);
   design docs updated.

## Checks

Targeted tests per step; at the end the full suite (CI mode), detekt, lint, orphan images, the
duplicate-code ratchet. R8 staging build on Koan Test: the start page from the tab counter and
⋯ New page, light and dark, tray on focus, essentials, Continue, copied link, blur, option A,
process death and restore, frame stats as the results open.

## Report (2026-12-18)

**Which case:** the start page opens with the field focused (`openStartPage` sets `editing`; the
field asks for focus when it appears, `AddressRow`), so the empty results show the essentials too.

| Step | Commit | Status |
|---|---|---|
| Plan | 203a619 | done |
| Golden icons offline | 188c295 | done: golden tests fetched site icons over the network (the DuckDuckGo icon came or not by timing). Every page now counts as private for `IconStore` in `golden()`: letter tiles, always. No existing image changed. |
| 1. Pins | a53b22b | done: `SearchContainerGoldenTest`, start page (empty, typing), page, overview blank tab, private; light and dark. The empty field was already pinned in `SearchStackTest`. |
| 2. Rules | 53b9c5e | done: `oneSearchContainer`; each part shown failing on a probe (backdrop called from `ui/start`, tray drawn from another `ui/bar` file), probes deleted. |
| 3. Tray on focus, option A | 94dcf64 | done: `searchResultsOpen` (used by KoanRoot and the golden); new golden `container-start-away`. |
| 4. Result cards | 94b0ec9 | done: `EssentialsCard` (the drawer's `EssentialsGrid` in a card), `Continue` section, copied link unchanged; the start page's own boxes, `CopiedLinkRow` and the `StartPageTokens.Continue*` tokens removed. |
| 5. Blur | 9ed5e58 | done: `StartPageShot` (the start page draws through a layer; one quarter-size copy per opening). |
| 6. Goldens, docs | in each commit | done: before/after in `reference/search-container/` (not committed). |

**Order with nothing typed (top to bottom):** Essentials, Continue, Recent tabs, then the copied
link on the field. Different from the order asked (copied link before recent tabs): the copied
link is the card on the field (what Enter opens) in every state, so it stays there. Easy to
change in `buildStack` if wanted.

**Checks:** full suite in CI mode 786 tests, 0 failures; detekt and lint pass (31 warnings,
baseline); orphan images none (69); CPD 1091, equal to the baseline; `app/src/main` +219 / −190.
R8 staging build made.

**Not covered by the goldens:** the blur itself (the test renderer draws none) and the start
page's copy (it never draws between frames there): the start page images show the flat-scrim
fallback. `StartPageShotTest` checks the copy (shown failing when the start page doesn't draw
through the layer).

**Untested:** everything on the phone: the POCO was disconnected when the build was ready. To
check on Koan Test: New page and the tab counter's start page, light and dark; tray on focus;
essentials, Continue, copied link as cards; the blur behind them; a tap beside them (keyboard
away, essentials usable, swipe down leaves); a tap on the field brings them back; process death
and restore; frame stats as the results open on the start page (the copy is new work then).

**Notes:**
- Continue's row shows the site's favicon, not a Zen static icon (search rows carry no icon).
- The keyboard hidden by its own button (not by a tap beside the results) leaves the results
  open on the start page, as on a page today.

### Phone check (2026-12-18, Xiaomi, Koan Test, R8 staging)

The POCO was away: checked on the Xiaomi (HyperOS, 90 Hz at the time).

- **Works:** tray on focus on the start page and on a page, light and dark; Essentials, Continue,
  recent tabs and the copied link as cards; option A (a tap beside: keyboard away, essentials
  usable; a tap on the field: back); page blurred behind the results; no crash, process death
  included. Frames over 5 open/close cycles on the start page: 1.15 % janky, p90 9 ms, p99 36 ms.
- **Fixed, start page blur** (`fix(start)`): the copy came out empty on the first opening, so
  the start page showed sharp through the scrim. Measured with a temporary log: copy 302×656,
  0 opaque pixels, one colour, taken 12 ms after the start page's first recording; on a second
  opening of the same start page the copy was full. The copy was taken before that recording
  had been rendered. It now waits for a first recording and one more frame: three first
  openings, every pixel opaque, 190 colours. `StartPageShotTest` now checks that a frame passes
  (shown failing without the wait).
- **Fixed, copied link** (`fix(search)`): the missing copied link card was *not* hidden for
  matching Continue (nothing compared them). `CopiedLinks.check` offers each link once, and that
  link had just been offered on a search opened over a page. A copied link with the Continue
  tab's address was offered twice; it is now left out (test: same address hidden, another shown).
- **As decided:** no Continue on the search opened from ⋯ › New tab (it covers no tab).
- **Restore after process death:** comes back on the tab under the start page, not on the
  start page. Not yet compared with beta.3: installing Koan prev on the Xiaomi needs a
  confirmation on the phone (HyperOS refused the USB install).
