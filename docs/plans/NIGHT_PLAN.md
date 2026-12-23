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
