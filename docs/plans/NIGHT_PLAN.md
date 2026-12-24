# Night 2026-12-24: release/beta4-full

Unattended run. Goal: one candidate with all the ready work, an APK for a small group of testers,
and what is needed to review it in the morning.

## Rules for tonight
- Local branches, commits and merges into `release/beta4-full` only. `dev` and `main` don't move.
  No push, tag or release. The real Koan is never touched, release keys are never used.
- A decision that belongs to the owner: the safe option, written down here.

## Items
1. Guard against a restart loop (`fix/crash-loop`), with tests.
2. `release/beta4-full` from `dev`: the fixes, local spaces, refactor, search container, landscape,
   design tokens, press physics (its own merge commit), the small fixes, docs, Gecko 162. Tests and
   detekt after each step. What can't be merged safely stays out.
3. Landscape out of the design lab: manifest, settings, sidebar state kept, docs, What's new card.
4. Review of the whole diff against `dev`: portrait, the schema 8 → 10 migration. One commit per fix.
5. Upgrade from beta.3 with rich data on an emulator, then the candidate on Koan prev (POCO).
6. Baseline profile on the final code.
7. Testers' APK: own id and name, a fixed non-release key, R8, arm64.
8. CHANGELOG, FEATURES, VISION, ARCHITECTURE, DESIGN_SYSTEM match the build.
9. Checklist, message to the testers, page of pending visual choices, identity skill, design note.

Done when: every step's suite (goldens verified, sync contract required) and detekt are green, or
the branch is left out with the reason.

## Night report

Branch `release/beta4-full`, from `dev` (`ff228006`). Nothing pushed; `dev` and `main` didn't move.

| # | Item | Status | Where |
|---|---|---|---|
| 1 | Restart-loop guard | Done | `fix/crash-loop`, merged |
| 2 | One candidate with the ready work | Done | up to `e474af56` |
| 3 | Landscape on | Done | `1a285850`, `1d25eaa7` |
| 4 | Review against `dev` | Done: 7 fixes, 4 with a test | `7076646b` to `9d1fe39c` |
| 5 | Upgrade from beta.3 | Done | emulator, then Koan prev on the POCO |
| 6 | Baseline profile | **Stopped**: the phone wants a tap to install the profile copy | the profile of `perf/baseline-profile` stays |
| 7 | Friends APK | Done, not yet installed on a phone (same tap) | `build(friends)` |
| 8 | Docs | Done | `062ce6a4` |
| 9 | Checklist, message, choices, skill, design note | Done | local files, not in the repo |

### Tested
- Full JVM suite with goldens and the sync contract, and detekt, after every merge step and at the end.
- **Upgrade beta.3 → candidate** (emulator, made-up data: 4 spaces, 71 tabs, 12 pins, 11 Essentials rows, 3
  folders, 404 visits, 20 bookmarks, a private tab): every tab, pin, folder, visit and bookmark kept;
  Essentials merged as planned (one duplicate that was open became a normal tab).
- **POCO, Koan prev, R8:** update over the last candidate, start, restore after a kill, landscape, and a
  fullscreen web video with the rotation locked (the screen comes back upright).
- **Emulator:** the sidebar's state after a restart; turning twice mid-search *failed* before `7076646b`, now
  covered by a test; first run of the friends build (R8); the offline stand-in on GeckoView 162.

### Review fixes without a test of their own
`8e3f5f6b` (status bar after a downloaded video), `e225057b` (closing page beside the sidebar), `9d1fe39c`
(Back from the overview and a held tab): read, not reproduced.

### Not tested
A real account's sync on this build, the Xiaomi, tablets, Android 11 to 13, `tools/perf` against beta.3,
the arm64 friends APK on a phone.

### Left out
- `docs/security-leftovers`: the owner reads it before it goes public.
- `feat/font`, `lab/*`, `docs/decisions-pending`: waiting for a choice.
- `feat/play-store`, `feat/i18n`, `fix/private-sweep`, `night/12` to `15`: not ready.
- `perf/card-to-page` is a probe; `refactor/dedupe` is already in landscape.

### Decided for the owner
- A window under 560dp wide or 480dp tall or more keeps the dock.
- The sidebar starts folded the first time, then as it was left.
- One What's new card for beta.4, landscape. versionCode 13.
- The friends build has a dedicated key and offers no updates.
- Wording when a tab is held back: "Koan closed twice on this tab. Tap it to try again."

