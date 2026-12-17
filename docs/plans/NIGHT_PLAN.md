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
