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
