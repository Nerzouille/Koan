# Handoff

State of Koan for a session that starts with no context. Last updated **2026-12-11**.
Read `CLAUDE.md` first (rules), then this file, then `docs/ROADMAP.md` (status of every item).

## Where things stand

- **Night 2026-12-18 (unattended, unmerged):** `night/refactor` (on `feat/local-spaces`: Old search
  sheet removed, kit dedupes, CPD ratchet `tools/cpd/check.sh`, new design-system rules),
  `fix/security` (5 fixes from an audit), `deps/night` (#31, #27, #25, dependabot.yml),
  `deps/gecko-162` (AC 162.0.1 / GV 162, not phone-tested). Report, test list and merge commands:
  `docs/plans/NIGHT_PLAN.md` › Night report. Koan Test on the POCO runs the night build.
- **`feat/search-container` (2026-12-18, on `night/refactor`, unmerged):** one container around
  the search field in every state: results and tray on focus (the start page too), the start
  page blurred behind them, its essentials / Continue / copied link as result cards. Checked on
  the Xiaomi (Koan Test), two fixes after it (start page blur, copied link vs Continue): see
  `docs/plans/SEARCH_CONTAINER_PLAN.md` › Report. Still to do (next night run): the full suite
  on this branch, and on the POCO, whether Koan prev (beta.3) also comes back on the tab under
  the start page after process death (never install Koan prev on the Xiaomi).
- **Latest release: v1.0.0-beta.3**, published 2026-12-11 as a GitHub pre-release. Tag on `main`
  at `1db86a6`; versionName `1.0.0-beta.3`, versionCode **12** (the next release needs ≥ 13).
  APK 228,076,043 bytes, SHA-256 `15d074ce…eadc38`, same signing cert as beta.2; the APK and the
  notes are in `reference/release-1.0.0-beta.3/` and `reference/release-notes-1.0.0-beta.3.md`
  (gitignored). What's in it: `CHANGELOG.md` and `docs/ROADMAP.md` › Shipped in 1.0.0-beta.3.
  No What's new page for beta.3 (owner's choice); the README screenshot was kept.
- `dev` = `main` + this handoff update.
- **What's new is keyed per beta** since beta.2 (`ui/tour/TourContent.kt`): `featureVersion`
  keeps the pre-release tag (`"1.0-beta.2"`), a seen `"1.0"` from beta.1 counts as `"1.0-beta.1"`,
  and the final 1.0 shows nothing extra after the betas unless it gets its own highlights. Each
  beta with user-visible highlights adds its key to `highlights`. Preview a page in dev, debug or
  staging builds: `adb shell am start -n <app id>/dev.nerzouille.koan.MainActivity --ei debug_whatsnew <page>`.
- **Design lab** (since 2026-12-19, `ui/kit/DesignLab.kt`): looks under test, one selector each
  at the end of Settings › Debug, option 0 = today's look and the only one a release build gets;
  from adb: `--es debug_lab <key>=<option index>`. Each lab branch adds its switch to `switches`.
- **Dev-only switchers** (Settings › Debug: stack style, pull to refresh; the `debug_*` intents)
  exist in debug, dev and staging builds only (`StackLab.available`). Release builds always use
  the Cast stack and Arc pull, and
  ignore any saved lab choice.
- **The owner's phones:** the POCO's real Koan runs the beta.3 R8 release build. Its Koan Test
  (staging) holds a throwaway night/refactor + gecko-162 build since 2026-12-19: Room schema 10
  and a GeckoView 162 profile, so a schema-8 (dev-based) or GeckoView 161 build won't open its
  data until it is cleared (owner's call). Koan prev (`.prev`) runs beta.3. Koan bp (`.bp`, the
  perf copy, 8 public test tabs) runs beta.3. The Xiaomi's
  real Koan: whatever the owner installed for the drawer / Private finger checks.
- **Phone tests go to the real Koan (dev build)**, not Koan Test (owner, 2026-11-27); Koan Test
  is for update-path tests (two staging copies) and first-run checks.
- **If a page goes all grey again** (2026-11-26 incident, cause unknown): ask the owner for the
  time, whether Koan had just been updated or reopened, the tab in front; read `KoanPull` and
  Gecko errors in logcat before restarting Koan.
- After a GeckoView bump, run `tools/check-stand-in.sh` (the error pages' offline stand-in must
  still be refused). Regenerate the widget's pill with `python3 tools/widget-background.py` after
  a value change.
- Engine: android-components **161.0.1** / GeckoView **161.0.20261130185826**
  (`gradle/libs.versions.toml`, the two move together), compileSdk **37.2**. Bump notes:
  ARCHITECTURE "Bumping android-components + GeckoView".
- Unit tests: 684 JVM tests, green; detekt and lint clean (baselines unchanged). CI
  (`.github/workflows/ci.yml`) green on `dev`.
- Milestones done and tagged: `m0`, `m1`, `m2`, `m3`, `m5`. M4 and M7 partly done, M6 passwords
  + history done (Spaces, tabs, bookmarks never written). Details per item in `docs/ROADMAP.md`.
- Finished plans (batch 4, the fixes list, the night plans, the beta.2 list) were removed on
  2026-12-04; they're in git history before that date.
- **beta.3 checks (2026-12-11, POCO):** CI green; update beta.2 → beta.3 on Koan Test kept tabs,
  settings and passwords ("Hide status bar" on became Hide on scroll); regression pass in both
  status bar modes on the R8 build; the drawer never passes its resting position (frame by
  frame); Private enters from the right and leaves to the right (seen on Koan Test with Lock off
  and Allow screenshots on: Private's FLAG_SECURE and the fingerprint prompt make recordings of
  the real app black). `tools/perf` vs beta.2: equal or better everywhere (cold start 264 → 235
  ms) except **space switch p90 13 → 19 ms** (janky % unchanged at 2.2): to watch.

## Open branches

| Branch | What it contains | Status |
|---|---|---|
| `dev` | Working branch. | Active |
| `main` | Released code, tags `vX.Y.Z[-beta.N]`. Never commit here directly; the owner pushes it. | Release only |

Local only, **merged into `dev`** (can be deleted): `fix/*`, `feat/update-reminder`,
`night/01`–`04`, `06`–`10`, `night/16-research`, `docs/*`, `research/local-spaces`, `deps/*`.

Local only, **not merged** (kept out of beta.3, the owner decides):

| Branch | What it contains |
|---|---|
| `night/11-private-sweep`, `fix/private-sweep` | Private sweep transition: net no change vs beta.2 once fixed; not approved by finger |
| `night/12-pull-glow` | Pull-to-refresh glow (ROADMAP "pull glow") |
| `night/13-containers` | Per-space containers switch (superseded by `docs/plans/LOCAL_SPACES_PLAN.md` step 6) |
| `night/14-payments-return` | Payments: return to the same tab |
| `night/15-immersive-prototype` | Status bar on the compositor's clock, prototype |
| `nightly`, `review`, `trial/beta3` | Integration branches of the 2026-12-09 night; throwaway. `review` has the Drawer spring at damping 0.9 (a lost change): `dev` has 1 |

## Two-way sync (M6), as it runs

- Switches in Settings › Mozilla account › Send to your Mozilla account: **Passwords saved on this
  phone** (add only), **Change and delete passwords** (off by default; edits by site + username,
  tombstones for account logins deleted on the phone), **History, both ways** (visits up; pages
  removed on the phone while the switch is on go up as tombstones).
- `data/SyncWrite.kt`, `sync/SyncWritePlan.kt`, `data/HistoryDeletions.kt`: one encrypted backup
  per collection before the first write, `WriteGuard` checks meta/global (engine versions
  passwords 1, history 1; sync ids unchanged), a first batch of 3 read back, then batches of 50
  with X-If-Unmodified-Since. Any error stops that collection and turns its switch off (a cancel
  or a network error keeps it on).
- Never written: bookmarks, tabs, Spaces, prefs, keys, meta/global. The `spaces` collection is
  also blocked in `SyncClient` by `sync/SpacesWriteGate.kt` while `Settings.writeBackEnabled` is
  off (default, not in the UI; CLAUDE.md rule 4). Details: `docs/SYNC_WRITE.md` "As built".
- Run on the owner's real account since 2026-11-10. Phone-made logins use plain UUID ids (no
  braces); Firefox read them back, desktop editing of one not tried.

## Untested / unverified

- **Audit batch 1 on the phone (the owner's checks):** only the pairing card is confirmed. Still to check: Passwords
  screenshots blocked, history removal with History sync on, space icons in the R8 build, private
  favicons, file upload, sign-in again after the WebView wipe.
- **Change and delete passwords:** unit-tested only, never run on the account.
- **Video player:** not yet tried on YouTube, Reddit, X, in dark theme, on Android 11 or on the
  Xiaomi (grey bands seen there in landscape; on HyperOS a drag starting within ~80dp of the top
  edge in landscape is taken by the system bar gesture).
- **Private mode:** not tried: the real 1-min / screen-off lock with a fingerprint, Android 11,
  downloads.
- **"Open in app"** for apps other than YouTube (Instagram, LinkedIn, maps, WeChat…), and the
  "another app" path for a scheme outside the manifest's `<queries>`: not tested on a phone that
  has those apps.
- **Full image on Google Images** (`engine/PageImages.kt`, `assets/extensions/pageimage`): works
  but the owner calls it "not perfect, but better": revisit what it picks and how the wait feels
  (ask the owner what's off).
- **Long screenshots on HyperOS:** still greyed out on GeckoView 160. HyperOS doesn't use
  Android's scroll-capture API (`frameworkSupportLongScreenshot:false`); its own helper gives up
  ("can not run invoke canScrollVertically on background thread"). Option left: Koan's own
  full-page screenshot or Save as PDF (ROADMAP).
- **Vimeo** says "unsupported browser" on a copy where Vimeo's protected-content (DRM) request
  was once blocked: Gecko then refuses without a card. Widevine plays after "Allow once" on a new
  site. Check ⋯ › Site settings on Vimeo in the real app.
- Two rare bugs seen once and never reproduced (ROADMAP "Open items after v0.2.0"): page painted
  only down to where the keyboard was; dock ignoring taps after the phone sat idle.
- The "black screen" when a link goes Discord → GitHub app → Koan is the GitHub app's own App
  Lock, not Koan. Not fixable on our side.

## Pending decisions (the owner's)

1. **Audit report:** when to commit `docs/AUDIT.md` and `docs/audits/2026-11-11/` (gitignored).
2. The audit's other open questions (`docs/AUDIT.md` "Decisions for the owner"): ported Z-Sync
   files mirror upstream or not, Robolectric for migration / `TabManager` tests.
3. The design audit follow-ups below.
4. The beta.2 leftovers to schedule (`docs/ROADMAP.md` › Shipped in 1.0.0-beta.2): passkey
   trusted lists and the failure message, Save image on Google Images.

## Next concrete steps

In this order (owner, 2026-12-04; item 1 updated 2026-12-11):

1. **The owner picks the next batch:** the unmerged night branches above, the local spaces plan
   (`docs/plans/LOCAL_SPACES_PLAN.md`, step 0 first), E8 (`swipeToDismiss`), the space switch p90.
2. **Two-way Spaces sync, step 0 only:** read Zen's own sync source, no code
   (`docs/plans/SPACES_WRITE_PLAN.md`, the owner's decisions in its §9). Writes stay behind
   `writeBackEnabled` (CLAUDE.md rule 4).

Watch meanwhile: the rare bugs under "Untested / unverified", the space switch p90 (13 → 19 ms in beta.3 on GeckoView 161).

## Build

All from the repo root. Gradle has configuration cache, build cache and parallel on; heap 5 GB
(check `free -g` before raising it).

| Build | Command | Output | Use |
|---|---|---|---|
| dev | `./gradlew assembleDev` | `app/build/outputs/apk/dev/app-dev.apk` | **Every test install on the phone.** Release key, same id (installs over the owner's data), not debuggable, no R8 (~40 s incremental). |
| release | `./gradlew assembleRelease` | `app/build/outputs/apk/release/app-release.apk` | Perf checks, real releases, and once at the end of each phase (R8-only crashes). |
| staging | `./gradlew assembleStaging` | `app/build/outputs/apk/staging/app-staging.apk` | Release build as `dev.nerzouille.koan.staging` ("Koan Test"), debug-signed, own data: first-run checks, update-path tests, perf A/B of two versions, the M6 test account. HyperOS asks for on-phone approval of each staging install over USB (`INSTALL_FAILED_USER_RESTRICTED` otherwise). |
| prev | `tools/prev/build-prev.sh <tag> [serial]` | `app/build/prev/koan-prev-<tag>.apk` | The last published release as `dev.nerzouille.koan.prev` ("Koan prev"), debug-signed, own data, built from the tag in a throwaway worktree. Side-by-side checks (`docs/REGRESSION_CHECKS.md`); rebuilt at every release. |
| debug | `./gradlew assembleDebug` | `.debug` id | Rarely used. Settings › Debug exists in debug, dev and staging builds. |

- Install: `adb install -r <apk>`. A downgrade needs an uninstall (wipes data): never on the real
  app.
- arm64-v8a only. `-Pkoan.emulatorAbi` adds x86_64 for emulator runs only. **Never boot an
  emulator without asking the owner** (AVDs `koan30`, `koan31`, `koan34` exist locally; the old
  WebViews of `koan30`/`koan31` can't load Mozilla sign-in).

## Test

- Targeted while working: `./gradlew testDebugUnitTest --tests '*SearchModelTest*'`.
- Whole suite only at the end of a phase: `./gradlew testDebugUnitTest`.
- Never chain tests and a build in one command.
- Sync contract tests run Z-Sync's fixtures from `reference/Z-Sync/shared/contract/fixtures/**`.
  Clone if missing: `git clone --depth 1 https://github.com/Kjell6/Z-Sync.git reference/Z-Sync`.
  Never edit the fixtures.
- **Phones:** the **POCO X4 GT** (Android 14, 1080×2460, one display, its VPN can drop) is the
  **main test phone**: every dev build, check and perf A/B goes there by default (`tools/perf`
  with `CX=540 DOCK_Y=2306 DOCK_DOWN_Y=2455 STACK_TOP=850 STACK_BOTTOM=1780 EDGE_L=180 EDGE_R=900`).
  The **Xiaomi 18 Pro Max** (HyperOS, Android 17, 120 Hz, 1208×2624) is the owner's daily phone:
  mostly the release check and screenshots / recordings. Check `adb devices -l` before installing. The owner allows testing any time, in
  their real spaces, but follow CLAUDE.md "Driving the phone with adb" (Koan in front + fresh
  screenshot before any input). The Xiaomi has several displays: `adb shell screencap` needs
  `-d <main display id>` (`adb shell dumpsys SurfaceFlinger --display-id`). Open throwaway test
  tabs with `adb shell am start -a android.intent.action.VIEW -d <url> dev.nerzouille.koan` and
  close them afterwards. Never close or change the owner's tabs. Never describe private content.
- Always test state restore after process death (HyperOS kills background apps). `/phone-check`
  does the R8 staging version of it on the POCO.
- **Static analysis** (CI job `analysis`): `./gradlew :app:detekt` (config
  `config/detekt/detekt.yml`, max line 140) and `./gradlew :app:lintDebug`. Both have a baseline
  (`config/detekt/baseline.xml`, `app/lint-baseline.xml`), so only new issues fail. After fixing
  old ones, refresh them with `./gradlew :app:detektBaseline` or
  `./gradlew :app:updateLintBaselineDebug`. A cold lint takes ~4–5 min locally.
- **CI** (`.github/workflows/ci.yml`) runs three parallel jobs:
  - `test`: unit tests + debug build;
  - `analysis`: detekt + lint;
  - `release`: `assembleRelease checkReleaseZenIcons`, debug-signed, with the APK size in the
    job summary.

  Dependabot (`.github/dependabot.yml`) opens weekly PRs to `dev`: androidx, Mozilla
  (GeckoView + AC together: check the pair) and Kotlin + KSP are grouped, and Actions come as one PR.
- **Privacy hook:** once per clone, `ln -s ../../tools/privacy-pre-commit.sh .git/hooks/pre-commit`
  with your patterns in the gitignored `.privacy-patterns`.

### Golden images (Roborazzi) and design-system rules (Konsist)

- **Design-system rules:** `architecture/DesignSystemRulesTest.kt` runs with the unit tests. It
  fails on a Material sheet or dialog outside `ui/sheet`, a plain Material component where Koan has
  its own, and a raw `Color(0x…)` or `<n>.dp` outside `ui/theme` and `*Tokens` objects. The files
  that broke the last two when the rule came in are listed in the test; the lists only shrink
  (normal work moves values into tokens; the test says when a file can leave the list).
- **Golden images:** `app/src/test/screenshots/*.png` (36 images, fake data): the dock (overview,
  page, update strip, drawer), the ⋯ sheet, a card prompt, tab cards, the settings page, buttons,
  toggles, popup rows, a toast; Light and Dark, Private where its palette applies. Blur is not in
  them (Robolectric can't draw it like a phone): it stays in the phone pass.
  - Plain `testDebugUnitTest` renders them without comparing. CI compares
    (`-Proborazzi.test.verify=true`) and uploads `golden-diffs` (reference / diff / new) when one changed.
  - Compare locally: `./gradlew testDebugUnitTest --tests '*GoldenTest*' -Proborazzi.test.verify=true`,
    diffs in `app/build/outputs/roborazzi/`.
  - A change that alters the look on purpose re-records on its branch: push a commit whose message
    contains `[record screenshots]` (or, once the workflow is on `main`, Actions › **Record
    screenshots** › Run workflow), download `golden-images`, check each image,
    replace `app/src/test/screenshots/`, show the before/after to the owner, commit. Local recording
    (`-Proborazzi.test.record=true`) is for iterating; CI's images are the ones committed.
  - Each look is captured on Compose's test clock 1.5 s after it starts, so opening animations
    have landed (`screenshots/Golden.kt`).
  - Leftovers: an image no test makes any more fails CI (`tools/golden/check-orphans.sh`, after
    the unit tests; run it locally after a full verify run). Recording deletes them
    (`-Proborazzi.cleanupOldScreenshots=true`, in the record workflow; add it to a local full
    record). Gradle's build cache can restore old images locally: delete them, never commit them.
  - CI's recording of the first set (2026-12-11) was byte-identical to the local one (Linux
    x86_64 on both), so a local recording is fine to iterate with; still check the CI result.
- **Duplicate code:** CI's analysis job runs PMD CPD (Kotlin, 75+ tokens) on `app/src/main` and
  writes the repeated blocks to the run's summary (artifact `cpd-report`). Then the **ratchet**
  (`tools/cpd/check.sh`, since 2026-12-18) fails the job when the duplicated tokens at 50+ tokens
  per block go above `tools/cpd/baseline`. When a change removes duplication, the script prints
  the new number: lower the baseline in the same commit. Locally: `tools/cpd/check.sh` (PMD in
  `~/.local/opt/pmd-bin-*`, or pass its path). Merge a repeated block when you touch it; small
  look-alike Compose code is fine.

## Perf scripts (`tools/perf`)

A/B of two builds on the phone: Koan's own UI frame timing (gfxinfo) and start times. Full guide
in `tools/perf/README.md`. In short:

1. Install build A (R8 release or published APK), open an ordinary page, check `./shot.sh`.
2. `./frames.sh a 5` then `./start.sh a 5`.
3. Install B over A, one warm-up round (`./frames.sh warmup 1`), then `./frames.sh b 5`,
   `./start.sh b 5`.
4. `./compare.py a b`.

Coordinates live in `env.sh` (set for the Xiaomi; override with env vars). `KOAN_PKG=dev.nerzouille.koan.staging`
measures the staging copy. Results go to `app/build/perf/` (gitignored, never commit). Fair
numbers: same build type, same ART compile status, thermal status 0, no scrcpy (or scrcpy for
both). Under ~1 % janky / a few ms p90 is noise. Last A/B (0.3.0 vs 0.4.0, staging copies): no
regression.

## Release

Follow **CLAUDE.md "Release checklist"** step by step and stop at every **→ Stop**. Practical
notes from past releases:

- **Commits:** by default the owner commits; prepare the changes and give the exact `git add` /
  `git commit` commands (Conventional Commits, `type(scope): summary`). Commit, push, tag or
  release yourself only when the owner asks for that step.
- **Signing:** release key outside the repo, PKCS12, alias `koan`; paths and passwords in the
  gitignored `keystore.properties` at the repo root. Never print, copy or commit it. Without that
  file, release builds fall back to the debug key (they then can't update the owner's install).
  Check the cert of a new APK matches the previous one (`apksigner verify --print-certs`).
- **Version:** bump `versionCode` (only goes up; next ≥ 12) and `versionName` in
  `app/build.gradle.kts`.
- **Docs:** `CHANGELOG.md` is detailed; the GitHub release notes are short and hand-written (1–2
  lines per bullet, no implementation details), drafted in `reference/release-notes-X.Y.Z.md`
  (gitignored).
- **What's new sheet:** `ui/tour` (`TourSheet.WhatsNew`, highlights per version, shown once after
  an update via `tour_seen`; Settings › About replays it). Recording rules in CLAUDE.md step 4.
- **Update path:** previous release → new one with data kept and the tour / What's new shown once.
  When a downgrade is in the way, test with two staging copies.
- **Build from `main`:** merge `dev` into `main` (fast-forward), annotated tag `vX.Y.Z` on `main`,
  push both, `./gradlew assembleRelease`, copy the APK to `reference/release-X.Y.Z/koan-vX.Y.Z.apk`,
  `sha256sum` it, then
  `gh release create vX.Y.Z --draft --title "Koan X.Y" --notes-file reference/release-notes-X.Y.Z.md reference/release-X.Y.Z/koan-vX.Y.Z.apk`
  (add `--prerelease` for a beta or rc; put the SHA-256 in the notes). **Stop: the owner
  publishes.** The owner pushes `main`: the safety hook blocks it even when the owner allowed it
  in chat (a block is final), so give the command. The tag can be pushed first, the draft needs it.
- **Private's motion can't be recorded on the real app** (FLAG_SECURE, and the fingerprint prompt
  is a secure system window): use Koan Test with Lock off and Allow screenshots on, then put both
  back.
- **Perf A/B without touching the real app:** build both versions as release builds with
  `applicationIdSuffix = ".bp"` added to the `release` block for the build only (release key, so
  they install over the existing Koan bp), older first; POCO coordinates in `tools/perf/env.sh`
  overrides: `CX=540 DOCK_Y=2283 DOCK_DOWN_Y=2440 STACK_TOP=800 STACK_BOTTOM=1700 EDGE_L=180 EDGE_R=900`.
- The update check (`update/UpdateCheck.kt`) reads `releases.atom` (pre-releases included): at
  launch once a day at most (the update reminder, since beta.3) and when About opens.

## Local-only material (gitignored, not in the repo)

`reference/` holds Z-Sync, release APKs and notes, the sync-back patch, screenshots and probes.
`app/build/` holds perf results. Recordings for the tour / promo live outside the repo. None of it
is ever committed (CLAUDE.md "Public repo").

## Design audit follow-ups (proposed 2026-11-10, waiting for the owner's pick)

1. Snap the collapsing header to open / collapsed when the finger lifts mid-way (`SettingsPageFrame`).
2. Light `FindMatch` `#D0DDF5` nearly vanishes on grey backgrounds (code chips): stronger value or outline.
3. Per-theme find colours make light pages in dark Koan heavy (navy blocks); per page scheme is a one-line change in `GeckoPrefs.findPrefs`.
4. Light toggle OFF `#848489` looks heavy: lighter fill + thin darker outline would also pass 3:1.
5. About shows "About" then "Koan": start that page collapsed, or drop its large title.
6. ~~Tour clips (cards 2 and 5) show real data~~: the owner approved them for release (2026-11-12).

## Private mode (merged into `dev`, 2026-11-11)

Decisions (owner, 2026-11-11): real GeckoView private mode; private tabs come back after a restart
(URL + Back history, sealed), signed out. utm_* and click IDs stripped in Private; cookie-banner
refusal optional (off); Google AMP links rewritten in Private (option for normal tabs); DoH
optional, off, all tabs; WebRTC local addresses hidden (all tabs, always); bounce-tracking
protection on (all tabs: GeckoView can't scope it, a setting); fingerprinting protection on (not
RFP); HTTPS-only + tracking protection in Private with a per-site Protections switch (⋯); GPC in
Private; lock after 1 min away / screen off; FLAG_SECURE with "Allow screenshots"; a hidden
FLAG_SECURE switch in dev builds only; uBlock allowed in private; Koan's copies marked sensitive in
Private; private downloads listed with a mask (until restart).

Not done / open:
- **HTTPS-only fallback:** GeckoView has no API for an HTTP exception and shows nothing when a
  site has no HTTPS (the page just stays): Koan shows a toast, "Not opened in Private: no HTTPS".
  The Protections switch does not lift HTTPS-only.
- Gecko strips tracking parameters only on link clicks: Koan's request hook (`LinkCleaner`) also
  cleans typed and pasted links in private tabs.
- Fixed on the way: the video player turned the system bars' contrast scrim back on after
  fullscreen (`ui/player/Immersive.kt`), a pale strip over Private's colours; now always off.
- **Cookie banners** use Gecko's `cookiebanners.service.mode.privateBrowsing` pref (GeckoView 157
  has no API left): unverified whether its rules still ship.
- **ToggleOff** stays `#848489` / `#8E8E93` for all toggles (the spec's `#636366` fails 3:1 on dark
  grouped rows); the Private toggle uses the spec's colours.
- Private downloads leave the list on restart (AC never stores private downloads).
- The "Private" chip on private-tab rows in the search sheet (§4.6) isn't drawn (every private tab
  is in the one set).
- Star placement avoids the card pile's full width, not each back card's narrower shape.
- No Android 11 emulator image on the dev machine (only `koan34`).
- Killed while Private is on screen: Koan comes back on the first space and overwrites the saved
  place (audit 8.3, not fixed yet). Baked blurs surviving the wipe (8.7) are fixed in batch 1.

