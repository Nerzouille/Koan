# Night 2026-12-18 → 19: plan

## Context
The owner asked for an unattended night (`/night`) after beta.3. Local spaces step 2 is pushed (`feat/local-spaces` 88b5127), golden-dark is in dev, and the Play Store work is waiting on `feat/play-store`. Tonight's goals: wrap up the beta.4 leftovers, the Dependabot PRs, a large dedupe/dead-code pass (search field first), guardrails that really catch duplication, perf, a security audit, a UI/UX audit and a motion audit. Everything stays on local branches. The owner reviews in the morning.

Night rules apply (`.claude/commands/night.md`). On top of them, the owner set these for tonight:
- **No push, tag, release or merge** into dev or main. The refactor branch does **not** merge into dev: the owner tests it in the morning, side by side with Koan prev.
- GeckoView / AC bump: prepare only. No release-pipeline or signing changes, no landscape work.
- One commit per item / component, Conventional Commits, **no Claude trailers**.
- Stop rules: unexplained test failure, data/account risk, sync writes, unapproved dependency, privacy doubt. Revert after 3 failed attempts.

## Inventory (item 0, done while planning)
| Branch | vs dev | State |
|---|---|---|
| `feat/local-spaces` (../Koan-night) | +6 / −0 | step 2 parts 1+2 pushed, has all of dev |
| `fix/golden-dark` (../Koan-tool) | +0 | merged into dev (20c0b61): delete-able |
| `refactor/dedupe` (../Koan-guard) | +1 / −13 | 53a1c07 PageExtension + OpaqueBounds, unpushed, still relevant |
| `feat/play-store` (../Koan-play) | +4 / −2 | unmerged, regression pass pending: not touched tonight |
| `deps/dependabot-config` (main checkout) | +0 / −92 | dependabot.yml change uncommitted |
| PRs | | #31 gradle 9.9.4 green · #27 kotlin red · #25 androidx red · #29 GV 162 · #30 detekt alpha.8 red |

POCO (xaga) connected: real Koan beta.3, Koan Test beta.3, `.bp`. **Koan prev not installed.** Disk 20 GB free.

## Owner's answers (2026-12-18, evening)
1. **Base:** refactor, guardrails, perf, UI and motion work stack on `feat/local-spaces`. `deps/*` and `fix/security` branch from `dev`.
2. **Phone:** build Koan prev from `v1.0.0-beta.3` (`tools/prev/build-prev.sh`) as the baseline. Night R8 builds install as **Koan Test** (staging). The real Koan (`dev.nerzouille.koan`) is never installed over and never driven.
3. **Lab code:** delete SearchSheetOld + the Old/New chip only. The stack and pull switchers stay (report lists them as candidates).
4. **Deps:** `deps/night` from dev gets #31, #27, #25 (one commit each, with the existing fixes) plus a dependabot.yml commit. #29 goes on its own `deps/gecko-162` branch. #30 is skipped.

## Owner's changes on approval
- **Order:** 0 → 1 → 2 → **6 (security)** → 3 → 4 → 5 → 7 → 8.
- **Motion audit:** measure Koan Test (tonight's code); Koan prev is the baseline to compare against.
- **Perf:** the perf commits go directly on `night/refactor` (no separate `night/perf` branch), so the morning has one refactor branch.

## Setup
- New worktrees, so the owner's checkouts stay untouched:
  - `../Koan-n1218` on `night/refactor` (from feat/local-spaces 88b5127);
  - `../Koan-deps` on `deps/night` (from dev).
- Symlink `.privacy-patterns` and the privacy hook in each worktree.
- First commit on `night/refactor`: `docs/plans/NIGHT_PLAN.md` (this plan, without personal data).
- POCO: DND on (note its prior state and put it back at the end). Every input needs Koan Test or Koan prev in front plus a fresh screenshot.
- Captures go to `reference/night-2026-12-18/` (gitignored), never committed.

## Items

### 1. Beta.4 leftovers (`night/refactor`)
- "+" only in the space editor sheet's strip: read the code (bar/WorkspaceSwitcher, SpaceSheet, overview strip) and add a test or golden pinning it. Done when a test fails if "+" shows up in the overview strip or the dock switcher.
- POCO, Koan Test (current local-spaces build installed as staging): swipe down on the overview header still goes back despite the long press. Record it. Then delete the leftover "New space 5" through the UI.
- Docs: fill the gaps in ROADMAP and LOCAL_SPACES_PLAN (beta.4 section, containers, Essentials setting, existing tabs stay in their jar, a Play Store section pointing to PLAY_STORE_PLAN). Commit: `docs(roadmap): …`.

### 2. Dependencies (`deps/night` from dev; `deps/gecko-162`)
- One commit per bump: #31, #27 (fix from ../Koan-pr27), #25 (fix from ../Koan-pr25), then `ci(dependabot): …` for the yml.
- Checks after each: targeted build. At the end: full suite, detekt, lint, `assembleRelease checkReleaseZenIcons`, staging install on the POCO with launch, process death, restore and a logcat crash check (/phone-check steps).
- `deps/gecko-162`: AC + GV pair (check AC 162 matches), `tools/check-stand-in.sh`, tests, Koan Test install, crash check. **Never merged.**

### 3. Duplicates and dead code (`night/refactor`)
1. Cherry-pick 53a1c07 (PageExtension, OpaqueBounds) and resolve conflicts.
2. **Map** (written to the report, before any change): every search-field and suggestion state (new page, address bar on an existing page, overview, command bar, private, others found), the implementation each one uses (AddressRow / SearchField / SearchSheet / SearchSheetOld / KoanField / PagePrompts…), and the other duplicate families (sheets, rows, chips, pills, tiles). Use CPD output and grep.
3. **Pin tests first**, in their own commit: JVM/Robolectric + Roborazzi goldens per state (focus, keyboard/IME insets, scroll, private colours, suggestion types: history, tabs, bookmarks, engines, copied link). Tests must pass on the current code.
4. Delete SearchSheetOld + the Old/New chip (own commit).
5. Converge on one `KoanSearchField` and one suggestions list configured per state (a config object, not flags scattered around). One commit per merged component; goldens re-recorded only where pixels change, before/after kept in the report folder.
6. Same treatment for the other duplicates found, in order of lines saved / risk. Then run `tools/golden/check-orphans.sh` and remove orphan resources (lint UnusedResources) and dead code.
- Done when: all pinned tests are green, goldens are identical or explained, CPD count is down, and the full suite, detekt and lint are green.
- Report: before/after table, lines removed (`git diff --stat` from base), and what I didn't dare merge, with the reason.

### 4. Guardrails (`night/refactor`, after 3)
- CPD ratchet: commit a baseline (count of duplicated blocks / tokens after item 3) and a CI step plus a local script that fail when the count grows. The CPD step stays in the existing analysis job; no release-pipeline changes.
- Konsist rules in `DesignSystemRulesTest`: no raw `TextField` / `BasicTextField` outside ui/kit + the search field; a single search field component; no new hardcoded colour or dp where a token exists (extend the existing shrinking lists).
- Prove each rule: add a deliberate violation, see the test fail, remove it. Note the failure output in the report. No commit contains the violation.

### 5. Optimisation (commits directly on `night/refactor`, after 3–4)
- Baseline: Koan prev (beta.3) vs Koan Test (night R8 staging) with `tools/perf` (frames, start, transitions) on the POCO, thermal status 0, 5 rounds each.
- Look for recompositions (layout inspector not available → composition counters in a debug build / `Recomposer` tracing), startup work, the space switch p90 (13→19 ms), memory (`dumpsys meminfo`).
- Each fix gets its own commit, with its number before and after; keep a fix only when it shows a measurable gain beyond noise. Nothing may change the look or the motion.
- Per-ABI APKs: proposal only (sizes measured with a local `splits` trial that is not committed), in the report.

### 6. Security audit (`fix/security` from dev; runs right after item 2)
- Review: manifest exported components and intent filters, deep links / VIEW / CCT intents, Gecko prefs, downloads and file paths, import/export JSON parsing, cleartext / network security config, update check, favicon fetching, logs (URLs, personal data, in release builds), R8 keep rules.
- Fix low-risk issues, one commit each with a test. **Manifest permissions and the update check: report only.**
- Report: a table of finding, severity, fixed or proposed.

### 7. UI/UX inconsistencies (`night/refactor`)
- Walk every screen on Koan Test (POCO, fake data) in light and dark, portrait, with the keyboard open, in private mode. Goldens cover the screens the phone can't reach safely.
- Screenshots go to `reference/night-2026-12-18/ui/`. The report gets one line per issue with its severity.
- Fix only obvious token or spacing mismatches (one commit each); everything else goes in the report.

### 8. Motion audit, if time is left (`night/refactor`)
- Inventory of every transition / animation / gesture listed by the owner, with its file, duration, easing or spring, and the token it uses or doesn't.
- List the hardcoded durations and easings, the siblings that animate differently, and the places that ignore "remove animations".
- POCO: measure **Koan Test** (tonight's R8 staging build), with **Koan prev** (beta.3) as the comparison baseline. Capture gfxinfo/framestats per transition on both, and a short `adb screenrecord` of each on Koan Test, in `reference/night-2026-12-18/motion/`.
- Fix only clear bugs (flash, jump, jank) and token mismatches, one commit each, re-checked on Koan Test. Proposals go in the report, with a video.

## Wrap-up
- Full suite, detekt and lint on each branch (never in the same command as a build); one R8 staging build of `night/refactor` installed as Koan Test: launch, process death, restore, logcat crash check.
- Add `## Night report` to NIGHT_PLAN.md, with a status, commit and tests per item, perf numbers, an ordered list of what the owner should test on the phone, things not done, and the `git log --oneline` of each branch plus the exact review and merge commands. Then update HANDOFF "Where things stand". Commit.
- Phone left as found: Koan Test holds the night build, Koan prev = beta.3, real Koan untouched, test tabs closed, DND restored.
- Memory: update the guardrails/tooling note and add a night-2026-12-18 note.

## Verification
- Each item's tests listed above. Pin tests from 3.3 green before and after every merge commit.
- Guardrail rules shown failing on a deliberate violation.
- Perf: `compare.py prev night` in the report.
- No personal data: privacy hook on every commit, and the report written with generic wording.

## Night report

Ran 2026-12-18 evening → 2026-12-19 early morning, unattended. Nothing pushed, tagged, released or
merged into `dev` / `main`. All commits are local, without Claude trailers. Worktrees: `../Koan-n1218`
(`night/refactor`) and `../Koan-deps` (now on `fix/security`). Captures and measurements are in
`reference/night-2026-12-18/` (gitignored).

### Summary per branch

| Branch | Base | Commits | Tests | State |
|---|---|---|---|---|
| `night/refactor` | `feat/local-spaces` 88b5127 | 14 | 775 JVM tests green (CI mode: contract + golden verify), detekt, lint, CPD ratchet, golden orphan check | R8 staging build installed on Koan Test: launch, process death, restore OK |
| `fix/security` | `dev` 20c0b61 | 5 | 714 green (CI mode), detekt, lint | Phone smoke test on Koan Test (merged onto the night code in a temporary branch, since deleted) |
| `deps/night` | `dev` | 4 | 702 green, golden verify, detekt, lint, `assembleRelease checkReleaseZenIcons` | Phone check on Koan Test (temporary merge, since deleted) |
| `deps/gecko-162` | `dev` | 1 | Full suite green (verify) | **Not on a phone** (see item 2) |

Dry-run merges: `night/refactor` + `fix/security` clean, `night/refactor` + `deps/gecko-162` clean,
`night/refactor` + `deps/night`: one trivial conflict in `gradle/libs.versions.toml` (keep
biometric 1.4.0 **and** the emoji picker line from local spaces).

### Item 1: beta.4 leftovers (done)
- a05b7c5: `SpaceCreationRulesTest` pins where a space can be made: `edits.create(` only in
  Settings › Spaces, the sheet's space strip only in the space sheet, no "+" in the dock switcher,
  the overview title or the pager. Shown failing on a deliberate "+" in the dock switcher, then reverted.
- Phone (Koan Test): the swipe down on the overview header still goes back despite the long press
  (recorded, `reference/…/items/header-swipe-down.mp4`). The leftover test space was deleted through the UI.
- 8ee03c7: ROADMAP status (beta.4 local spaces in progress, Google Play row and section),
  LOCAL_SPACES_PLAN (progress line, existing tabs stay in their jar, Essentials setting default off).

### Item 2: dependencies (done, not merged)
- `deps/night`: gradle 9.9.4 (#31), Kotlin compose plugin 2.5.0 + KSP 2.3.15 (#27, with the
  `Welcome.kt` fix: Kotlin 2.5 refuses a bare `return` in an expression-bodied `with`), Compose BOM
  2026.12.00 + biometric 1.4.0 (#25, with the TimePicker colour renames in `PagePrompts`), and the
  `dependabot.yml` change that sat uncommitted in the main checkout (no cooldown for Mozilla,
  ignore detekt 2.0 alphas). #30 (detekt alpha) skipped as agreed.
- `deps/gecko-162`: AC **162.0.1** + GV **162.0.20261214154921**. It replaces #29: AC 162.0.1's pom
  pins that GeckoView build, and AC 162.0 pins an older one. Compiles, full suite green.
  **Not installed on a phone:** Koan Test runs GeckoView 161 builds tonight, and going 162 → 161
  would downgrade its Gecko profile. To do: `tools/check-stand-in.sh` plus a phone check.
- Close #31/#27/#25/#29 on GitHub once these branches are merged (Dependabot then stops).

### Item 6: security audit (done; done before item 3, as asked)
Fixed on `fix/security`, one commit and test each:

| Finding | Severity | Commit |
|---|---|---|
| Links and shared or selected text from other apps could open `file:`, `javascript:`, `data:`, `view-source:`, `about:`, `resource:`… (MainActivity is exported; an explicit VIEW intent skips the http/https filter) | Medium | 9f6dbc5, `FromOtherAppTest` |
| A page's `intent://` link kept its own launch flags (a grant flag could expose Koan's providers), clip data and `content:` / `file:` data; a malformed one threw out of the request interceptor; the release log named the site | Medium | 8d1cc5a, `SafeIntentTest` (Robolectric) |
| `&#99999999;` in a bookmarks file failed the whole import | Low | 93b03f0, `ImportParsersTest` |
| Private tabs: Koan downloaded the video poster itself, outside Gecko's private session (PRIVACY.md updated) | Low (privacy) | 3adc41d, `PosterTest` |
| Error page: `var retry` replaced `retry()`, so the certificate page's "Try again" link did nothing | Bug | b0abc9c, `ErrorPageScriptTest` |

Phone (Koan Test): a `file:` link sent from adb opened nothing, and an https link still opened a tab.

**Report only** (manifest, permissions, update check or build, as agreed):
- Saved logins are matched by a guessed base domain (`engine/LoginAutofill.kt`, `data/Logins.kt`,
  `search/Urls.kt`), with no public-suffix list: `a.co.uk` and `b.co.uk` count as one site. A real
  fix needs a PSL (a new dependency) or Gecko's own matching. A LIKE `_` / `%` escape would be a
  small fix of its own. **Medium.** Owner decides.
- The release APK carries exported `androidx.test` activities (pulled in by AC concept-toolbar):
  a manifest `tools:node="remove"`. Low.
- No `dataExtractionRules` / `fullBackupContent`: adb and device-to-device backups may copy the
  app's data (the keys stay in the Keystore, the DB would not). Low-medium.
- A release build without `keystore.properties` is debug-signed silently. Build only, low.
- The video intent filter accepts `file://`. Low.
- Merged permissions to review (REQUEST_INSTALL_PACKAGES, READ_EXTERNAL_STORAGE…).
- `update/UpdateCheck.kt` reads the reply with no size cap, and its KDoc is stale. Low.
- Sign-in screen without FLAG_SECURE (`SecureWindow()` is one line; no test possible, so left for you). Low.
- Accepted: the referrer can be spoofed (only used for the return-to-app button), `debug_*` extras
  (dev builds only). Checked and fine: PendingIntents, Gecko prefs, cleartext (Koan's own HTTP
  refuses plain http; this answers the Play Store "encrypted in transit" question), favicon fetching,
  other logging, R8 rules, WebViews, extensions, clipboard, FLAG_SECURE elsewhere.

### Item 3: duplicates and dead code (done, partly)
**The search map:** the premise (several search fields) turned out wrong. Every state already uses
one implementation: the `SearchField` state (made once in KoanRoot), the address field in
`AddressRow`, and one `SearchSheet` / card stack for suggestions. That covers the new tab / start
page, a page's address, the overview and private (private only changes colours). There is no
separate command bar. List searches, Settings fields, page prompts and the space name use
`KoanField`. The only real duplicate was beta.1's Old sheet.

| Commit | What | Lines |
|---|---|---|
| 8fb4853 | Goldens of the search sheet in every state (empty, typed, picker, private) **before** any change | +tests |
| d463dbb | Old search sheet, its dev switch, the Old/New chip and their tokens removed | −482 / +60 |
| 97ea6db | (from `refactor/dedupe` 53a1c07) one helper for the built-in page extensions, one for an icon's visible bounds | |
| 284aad4, 76590a9 | Hand-made round icon buttons (6 places + the rename pencil) → `KoanIconButton` | |
| 606dd6a | "No match" lines → `EmptyLine` | |
| f1b791d | Downloads: one `DownloadChip` for the folder chip and the Private filter | |
| ce378e7 | `isWebUrl` existed with tests but had no caller; nine hand-written http(s) checks now use it (the scheme check is no longer case-sensitive) | |

- Goldens: identical everywhere except the Old/New dev chip, which disappeared (compare images in
  `reference/…/goldens/old-sheet-removed`).
- CPD on `app/src/main`, before → after: 50+ tokens 19 → 18 blocks (1141 → 1091 duplicated
  tokens); 40+ tokens 53 → 51 blocks (2678 → 2540).
- `git diff --shortstat 88b5127..night/refactor -- app/src/main`: 37 files, +220 / −595.
- Orphans: no orphan golden image; no unused resource (the `zen_*` icons are looked up by name,
  `raw/keep` is the shrinker's). The scan for functions without callers found only `isWebUrl` (now used).
- **Not merged, and why:** the find-in-page field, `BarIcon` (gesture icons), `TourButton`, `DeleteCard`
  and the inline rename in the duplicate-download prompt have their own look (different designs,
  not copies). The remaining CPD blocks are cross-domain (BakedBlur ↔ ThumbnailStore, sign-in
  screens ↔ pairing, GeckoPrefs ↔ PrivacyEngine, ZenSpaces): risky without a phone pass. Candidates
  for later: the SpaceDrawer pinned/folder row frame, a `leading` slot on SheetRow for OpenInAppRow,
  a `fill` parameter on KoanIconButton (Downloads RoundButton, LoginPrompts key button).
- Lab code still there (as agreed), candidates to remove: Settings › Debug stack style and pull
  to refresh switchers (`StackLab`, `PullLab`).

### Item 4: guardrails (done)
- 28c6f52: **CPD ratchet.** `tools/cpd/check.sh` fails when the duplicated tokens (50+ tokens
  per block) go above `tools/cpd/baseline` (1091), and prints the new number when they go down
  (lower the baseline in the same commit). CI runs it after the existing CPD report. Proven: a
  copied 17-line function gave `1091 → 1254`, exit 1; after the revert, exit 0.
- 46e3414: **Konsist rules** in `DesignSystemRulesTest`. Raw `BasicTextField` only in KoanField,
  AddressRow and the two prompts with their own look. One search field (no other
  `*SearchField/Bar/Box/Sheet/Input`; `SearchField()` and `SearchSheet` only from KoanRoot). No new
  raw `sp` outside tokens (shrinking list of 4 player/search files). No raw `tween(n)` /
  `durationMillis = n` / `stiffness = n` outside Motion and `*Tokens`. Each one was shown failing on
  a deliberate violation (a probe file), then the probe was removed. The motion rule first missed
  `tween<Float>(250)`; its regex was fixed and the probe run again.
- b6cf35c: the two raw motion values the new rule found moved into tokens, with the same values
  (the video seek glow's fade-out, the link card's resize spring).

### Item 5: perf (measured; no optimisation committed)
- Koan prev (beta.3) built fine (`app/build/prev/koan-prev-v1.0.0-beta.3.apk` in `../Koan-n1218`)
  but **was not installed**: HyperOS asks for an on-screen confirmation for a new package over USB,
  and the night rules don't allow tapping a system dialog. Baseline used instead: **Koan bp**, which
  still runs beta.3. Night build = Koan Test (R8 staging, `speed-profile` on both). Thermal 0 throughout.

| Scenario | beta.3 (Koan bp) janky % · p90 | Night (Koan Test) janky % · p90 |
|---|---|---|
| page ↔ overview | 1.6 · 13 ms | 2.0 · 14 ms |
| stack scroll | 2.5 · 11 ms | **4.7 · 15 ms** |
| space switch | 1.0 · 12 ms | 1.0 · 12 ms |
| drawer | 3.6 · 10 ms | 3.5 · 10 ms |
| dock hide/show | 2.1 · 12 ms | **3.7 · 14 ms** |
| cold / warm start | 239 / 79 ms | 282 / 81 ms |

- **Not apples to apples:** Koan Test has 57 tabs and a light theme, Koan bp 8 tabs and a dark
  one. The public page timed out on both, so both ran on an error page. The space switch p90 that
  rose 13 → 19 ms in beta.3 is 12 ms on both builds tonight.
- Stack scroll is a signal to check: one framestats round gave 0/120 slow frames on beta.3 and
  28/120 on night. gfxinfo "slow UI thread" summed over 5 rounds: 8 → 162 (scroll), 6 → 70 (dock).
  Compose time p50 1.15 → 1.62 ms, sync 0.24 → 0.57 ms, the rest is GPU issue + swap. Likely
  causes: more cards and thumbnails (57 vs 8 tabs) or the local-spaces stack. Tonight's refactors
  don't touch the stack. **Not settled:** it needs the same data on both builds (see the test list below).
- No optimisation was committed: without a fair A/B, a gain can't be told from noise.
- Per-ABI APKs: not measured tonight (proposal only, as agreed). The APK is ~228 MB with all
  ABIs; an arm64-only split would cut it roughly in half. Decide at the next release.

### Item 7: UI/UX walk (short)
Koan Test, light and dark (Koan's own theme switch, put back to Light). Screenshots in
`reference/…/ui/`. Private can't be walked on the phone (it asks for the fingerprint, which I didn't
give); the PrivateLight/Dark goldens cover it.
- Low: spaces without an icon show as **lilac dots** in Settings › Spaces but as **grey dots** in
  the dock's space strip.
- Low: the "+ New space" action reads the same as a space still called "New space".
- Low: after switching the theme, the stack's thumbnails keep the old theme until the page redraws.
- No token or spacing mismatch obvious enough to fix blind.

### Item 8: motion audit (not done)
- Only the code inventory: 49 files animate. The new rule finds no raw durations or springs left
  outside tokens (2 fixed, b6cf35c). Compose animations follow the system "remove animations";
  the 11 hand-written frame loops mostly check `animationsOff` or use their own reduced path
  (e.g. PrivateFlip).
- Not done: per-transition gfxinfo, screenrecords, sibling comparisons. No time left.

### What to test on the phone (in order)
1. **Koan Test** (night build already installed): local spaces flows (edit sheet, strip "+",
   colours), the search sheet on a new tab / a page / the overview / private (it should look the
   same as before, minus the dev chip), Downloads header chips, the duplicate-download rename
   pencil, the link card resizing, the video seek glow.
2. **Koan prev:** `adb install -r ../Koan-n1218/app/build/prev/koan-prev-v1.0.0-beta.3.apk`, then
   accept HyperOS's install prompt on the phone. Then the side-by-side check.
3. **Fair perf A/B for the stack scroll:** the same tabs on both (e.g. Koan prev and Koan Test with
   the same number of test tabs), `tools/perf/frames.sh` 5 rounds each.
4. **fix/security** after merging it: open a link from another app (Discord/GitHub), share text
   to Koan, an intent:// app link from a page, a bookmarks import, a video in a private tab (no poster).
5. **deps/gecko-162:** `tools/check-stand-in.sh`, then a phone pass on Koan Test **after** you're
   done with the night build (GeckoView 162 can't go back to 161 on the same profile).

### Review and merge commands
```
# Look
git -C ../Koan-n1218 log --oneline 88b5127..night/refactor
git log --oneline dev..fix/security; git log --oneline dev..deps/night; git log --oneline dev..deps/gecko-162

# When you're happy (refactor: after your Koan prev check, since it stacks on feat/local-spaces)
git switch dev
git merge --no-ff fix/security
git merge --no-ff deps/night          # libs.versions.toml: keep both lines if it conflicts later with local spaces
git -C ../Koan-night merge --ff-only night/refactor   # feat/local-spaces is checked out there; it reaches dev with beta.4
# deps/gecko-162: only after its phone check

# Cleanup once merged
git worktree remove ../Koan-n1218; git worktree remove ../Koan-deps
git branch -d refactor/dedupe fix/golden-dark   # 53a1c07 is on night/refactor; golden-dark is in dev
```

### How the phone was left (POCO)
- Real Koan: untouched (beta.3, never installed over or driven).
- Koan Test: night/refactor R8 staging build, light theme, overview of its test space, 57 test
  tabs (my test tabs closed). Its leftover test space was deleted (item 1).
- Koan bp: beta.3, unchanged build, on its public test tab (the page timed out).
- Koan prev: not installed (needs your tap).
- DND: it was already on when the night started; left as found.
