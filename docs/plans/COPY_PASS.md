# UI copy pass (2026-12-19)

Every UI string checked against the voice rules in `koan-identity` §4: short, calm, plain,
sentence case, no exclamation marks, status lines pair a fact and the next action joined by
" · " ("Synced 2 min ago · Sync now"); say "Zen Spaces", never call Koan "Zen".

Product writing outside the UI (What's new bodies, tour) may carry "a few small human or funny
touches" (§4), so those were only checked for the hard rules (case, "!", naming), not for tone.

## Method

- `app/src/main/res/values/strings.xml`: 9 strings (app name, widget, text-selection action).
- Kotlin under `app/src/main/java/dev/nerzouille/koan/`: a script pulled every string literal
  with at least one word in it (1,343 literals), then dropped SQL (`data/KoanDatabase.kt`), HTTP
  headers, user agents, injected JS, `toString()` redactions and log lines. About 1,050
  user-facing literals remain (with many repeats: "Cancel", "Delete", "Undo"…); each was read in
  context when it looked off. Covers `Text(…)`, titles, subtitles, menu rows, toasts, confirm
  cards, `contentDescription`, error/notice text, the tour and What's new (`ui/tour`).
- `app/src/main/assets/errorpages/error.html`: the 16 error kinds (sentence + hint) and the 3
  button labels.
- Notifications: download and media notifications come from android-components / the system;
  Koan adds no notification text of its own beyond the PiP action titles
  (`engine/PictureInPicture.kt`), which pass.
- Checks: `!` in any literal (none found), Title Case after the first word (only proper nouns:
  Koan, Zen, Mozilla, YouTube, Essentials, Private, History, Play Store…), `...` instead of `…`
  (none), straight quotes in UI text, lowercase sentence starts, status lines without " · ",
  "Zen" used for Koan (none: every "Zen" means the desktop browser or "Zen Spaces").

Result: the copy is already in good shape. No exclamation mark anywhere in the UI, no Title Case
labels, Koan is never called Zen. 9 strings fixed (caps / typography), 7 proposals.

## Fixed (typo / caps)

| File:line | Was | Now | Why |
|---|---|---|---|
| `data/SyncWrite.kt:83` | interrupted, will retry | Interrupted, will retry | Shown as the subtitle of the two-way sync switches (Settings › Mozilla account): sentence case |
| `data/SyncWrite.kt:88` | network error, will retry | Network error, will retry | same |
| `data/SyncWrite.kt:92` | server busy, will retry | Server busy, will retry | same |
| `data/SyncWrite.kt:110` | nothing new to add | Nothing new to add | same |
| `data/SyncWrite.kt:152` | up to date | Up to date | same |
| `data/SyncWrite.kt:225` | stopped: $reason | Stopped: $reason | same |
| `ui/overlays/MenuOverlays.kt:169` | Translated · show original | Translated · Show original | Status line: the action after " · " is capitalised, like "Sync now", "Undo", "Switch" |
| `ui/signin/SignInPages.kt:251`, `ui/signin/SignInScan.kt:83` | Click "Connect another device". | Click “Connect another device”. | Straight quotes; the rest of the app uses curly quotes (“$q”) |
| `ui/signin/SignInScreen.kt:111` | That isn't the code from "Connect another device". Try again. | …from “Connect another device”. Try again. | same |

Tests: `SyncWriteTest` asserted the lowercase statuses (lines 139, 195, 208, 300); updated in the
same commit. Not run here (no Gradle during the night run): run
`./gradlew testDebugUnitTest --tests '*SyncWriteTest*'`.

Goldens: none of the changed strings appears in `app/src/test/java/**/screenshots` (sign-in,
the translate menu row and the sync-back statuses are not in any golden). Nothing to re-record.

Note: a status already stored on the phone keeps its lowercase text until the next sync-back run
rewrites it.

## Proposals (owner decides)

| # | File:line | Current | Proposed | Why |
|---|---|---|---|---|
| 1 | `ui/bar/SpaceDrawer.kt:306` | Couldn't sync · tap to retry | Couldn't sync · Try again | Fact · action: the action as a capitalised verb, like "Sync now". "Try again" is the app's word elsewhere (error page, sign-in) |
| 2 | `ui/bar/SpaceDrawer.kt:305` | Offline · showing your spaces from 2 h ago | Offline · Synced 2 h ago | Two facts, no action, and long for the drawer. Keeps the shape of the online line ("Synced 2 h ago · Sync now") |
| 3 | `ui/bar/SpaceDrawer.kt:302` | Syncing with Zen… | Syncing your Zen Spaces… | §4 says "Zen Spaces"; it also matches the other drawer lines ("Connect your Zen Spaces", "Sign in again to keep your Zen Spaces in sync") |
| 4 | `ui/overview/SpacePage.kt:276` (TalkBack only) | Sync failed, retry | Couldn't sync. Try again | The app says "Couldn't …" everywhere else; same words as the drawer line in #1 |
| 5 | `data/SyncWrite.kt:78–225` (sync-back status subtitle) | Up to date (19 Dec 14:02) · Stopped: the account changed meanwhile (412) · Stopped: read-back mismatch on field 'x' | Up to date · 19 Dec 14:02 · Stopped: the account changed · Turn on again | The timestamp in brackets and the internal reasons (HTTP 412, field names, "record(s)") are engineering text in a Settings subtitle. Keep the detail in the log, show a fact and the next step. Needs a small mapping in `Stop` (reason → short line), not just copy |
| 6 | `ui/bar/SpaceDrawer.kt:174`, `ui/start/StartPage.kt:127`, `ui/overview/FirstRun.kt:82` vs `ui/menu/BrowserMenu.kt:52,163–166`, `ui/settings/AboutPage.kt:88` | "No essentials or pinned tabs in X", "No essentials in X", "Your spaces, essentials, pinned and open tabs" | "No Essentials or pinned tabs in X", "No Essentials in X", "Your spaces, Essentials, pinned and open tabs" | Essentials is Zen's feature name: the menu ("Add to Essentials", "In Essentials"), About and the owner's own drawer copy capitalise it. Pick one; capitalised reads as the feature. Changes the drawer and start-page empty states (goldens if any show an empty space) |
| 7 | `ui/player/PlayerParts.kt:255` | PiP on leave | Picture-in-picture | The only abbreviation in the UI; the same setting is called "Picture-in-picture" in Settings › Display. The row's On/Off value already says the rest |

Smaller consistency notes, no change proposed unless the owner wants it:

- "History" is capitalised as the page's name ("Nothing in History matches", "Removes every visit
  to X from History") but lowercase in the remove toasts ("Removed from history",
  `ui/overlays/LibraryOverlays.kt:109`). Either is defensible; the toasts read fine lowercase.
- `ui/bar/SpaceDrawer.kt:312`: `ago()` returns "never" when no sync time is known, which would
  read "Synced never · Sync now". Probably unreachable (Synced implies a time); worth a guard if not.
- "Use the site's own controls" (icon KDoc) vs the menu row "Use the site's controls"
  (`ui/player/WebPlayer.kt:142`): only the row is shown, fine.

## Left as is (follows the rules)

Error pages, permission cards ("It can see where this phone is."), confirm cards ("Delete this
password?" + effect line), toasts ("Tab closed · Undo", "Opened in background · Switch"),
private-mode copy, sign-in pages, import, translation, downloads, the tour and What's new
(including the lighter lines such as "Yes, it didn't before. It used to just wait.", which are
product voice, and the ✨ in the What's new subtitle). Debug and lab labels (Settings › Debug,
StackLab, SearchLab, PullLab) were skipped: dev-only.
