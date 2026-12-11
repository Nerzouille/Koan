# Regression checks (the fixed phone pass)

The same pass every time, so a change in one corner can't quietly break another. About 15 minutes.

**When:**
- before merging into `dev` a branch that changes anything on screen, gestures, the page view or
  the tab lifecycle (pure docs, tests, sync parsing or tooling: skip it and say so);
- at every release (release checklist step 5), on the R8 release build.

**Where:**
- the **POCO** (main test phone), on the real Koan dev build (`./gradlew assembleDev`). Use
  **Koan Test** (`.staging`) instead when the branch changes the database schema or data format:
  a migration can't be undone on the real app.
- **Koan prev** (`dev.nerzouille.koan.prev`, the last published release, `tools/prev/`) is next to
  it: when something looks off, do the same step in Koan prev to see whether it's new.

**Rules:**
- Only open, use and close tabs you opened yourself, on public test pages (`example.com`, Wikipedia,
  a long article, a test video). Never close, move or reorder the owner's tabs; never type into a
  page you didn't open (CLAUDE.md "Driving a phone with adb").
- Not Passwords, History or the account page in screenshots or recordings.
- Report each line as OK / KO / skipped (why). A KO stops the merge until the owner decides.

**What the golden images already cover, and what they don't:** CI compares still images of the
dock, the ⋯ sheet, a confirmation card, tab cards, the settings page and the kit components, in
Light, Dark and Private (`docs/HANDOFF.md` "Golden images"). They don't see motion, gestures,
real pages, insets on a phone, or **blur** (Robolectric can't draw it like a phone: the cards and
sheets are captured without it). All of that stays in this pass.

## The pass

### 1. Start and restore
1. Cold start (`am force-stop`, then launch): it opens on the last space and tab, no blank page.
2. Process death (Home, `am kill`, launch): same space, same tab, page restored with its scroll.
3. Swipe Koan away from recents, launch: same space and tab.

### 2. Overview and stack
4. Open the overview: cards in place, the current one in front, nothing jumps.
5. Switch spaces by swiping the overview's pager and with the pill's space mode (long press,
   slide): both follow the finger.
6. Drag a card to reorder (your own test tab), drop it: it lands on its slot.
7. Swipe your test card away: it closes; Undo brings it back.

### 3. Page, scroll and dock (the mode matrix, below, for branches that touch these)
8. A long page: scroll down, the dock hides; scroll up for real, it comes back; a small scroll
   leaves it alone; no flicker.
9. A short page (fits the screen): nothing moves, the dock stays, the page ends above it.
10. Pull to refresh at the top of the page: the page reloads once; a second pull works too.
11. Back between two pages of your test tab; swipe the pill to the next tab and back: the page
    and the dock stay in place.

### 4. Search and keyboard
12. Tap the address pill: the field opens with the keyboard, the dock rises with it.
13. Type a word, open the result: a new page in the same tab; Back returns.
14. Back with the keyboard open: the field and the keyboard close together, in one Back.
15. Find in page (⋯ › Find): matches count, the last match stays above the find bar.

### 5. Drawer
16. In the overview, swipe up on the dock: the drawer opens compact, then full; Essentials and pins
    show; it never goes past its resting position; swipe down and Back close it.

### 6. Private
17. Turn Private on: it enters from the right; open a test page; turn it off: it leaves to the
    right, back on the normal space and tab.
18. Kill the process while in Private, launch: normal mode, the same normal space as before.

### 7. Video
19. A test video: play, full screen, rotate, back out of full screen; the dock and status bar come
    back.

### 8. Downloads, links, update
20. Download a small public file: the ring in the address pill fills, the toast shows, Downloads
    lists it.
21. Open a link from another app (e.g. Notes or a message to yourself): new tab in the current
    space; Back returns to the app.
22. Settings › About: version shown, update check answers.

### 9. Crash check
23. `adb logcat -d -b crash` and `grep -E "FATAL EXCEPTION|ANR in"`: none from Koan during the pass.

## Mode matrix (scroll, dock, insets, page view)

A change to scrolling, the dock, window insets, the status bar, the keyboard's slide or the page
view (`ui/browser/`, `ui/bar/`, `ui/SystemBars.kt`, `MainActivity` window flags) runs steps 8–14 in
every row below, not only the default one. These bugs hid in the modes nobody tried.

| Mode | Why it matters |
|---|---|
| Status bar **Show** (default) | the usual path |
| Status bar **Hide on scroll** | the page grows into the status bar's strip; the timers decide when it comes back |
| Short page and long page | a short page must not move at all |
| Keyboard open (search field, a page's text field) | the page resizes once, the dock rides the keyboard |
| **Private** on | its own engine session and flags (FLAG_SECURE) |
| Light and Dark | the dock's scrim and the status bar icons |
| Full-screen video, then back | immersive mode hides and restores the bars |
| After process death | the dock's and the page's state are rebuilt, not remembered |

When a row can't be checked (e.g. no adb input allowed), say so in the report.

## Updating this file

When a bug reaches a released build, add the step that would have caught it here (and a failing
unit test when it can be tested on the JVM, CLAUDE.md "Working rules").
