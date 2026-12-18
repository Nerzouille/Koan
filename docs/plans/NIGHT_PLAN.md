# Night plan, 2026-12-19 (00:30 → 09:00)

Unattended run. The owner wrote the batch before leaving and won't answer until morning, so there
was no question round: the open points below were settled with the defaults written next to them.
Rules: `.claude/commands/night.md` (the /night skill) and CLAUDE.md, plus the owner's own words for
this night (merges and phones, below).

The full report goes to **`docs/nightly-2026-12-19.md`** (the owner's request); the "Night report"
section at the end of this file points to it.

## Context

- The design drift report (`docs/design-drift-2026-12.md`) and the updated project skill
  `.claude/skills/koan-identity/SKILL.md` are the rule for tonight (branch `docs/design-drift`).
- Phase 1 = items the owner already decided. Phase 2 = in order, "fine if not perfect".

## Owner's words for tonight (they override the skill's defaults)

- **Merges into `dev` allowed tonight, and only these:** `docs/design-drift` first (docs only),
  with a line about project skills in `.claude/skills` added to CLAUDE.md's "Claude Code tooling"
  section in the same merge; then `fix/security` and `deps/night` once their checks pass.
  Everything else stays on its own branch. **No push** (not asked), never `main`, no tags.
- **Phones:** the POCO only, for Koan prev (`dev.nerzouille.koan.prev`, beta.3 baseline) and Koan
  Test (`dev.nerzouille.koan.staging`). **Never the real Koan.**
- An item that turns out bigger than planned is skipped, with the reason.

## Defaults taken (owner not reachable)

1. Toy damping token: `Motion.TOY_DAMPING = 0.75f` (one value; each toy keeps its stiffness).
2. "Full checks" for `fix/security` / `deps/night` = whole unit suite, detekt, lint, a staging (R8)
   build installed on Koan Test, launch + crash check in logcat, plus the item's own checks.
3. If a Koan Test install needs an on-phone tap (HyperOS `INSTALL_FAILED_USER_RESTRICTED`), the
   phone items that need it are marked blocked, not worked around.
4. Disk has ~13 GB free: builds run in as few worktrees as possible; recordings stay short.

## Branches and worktrees

| Branch | Worktree | From |
|---|---|---|
| `night/design-tokens` (items 1–5, 8, 9) | `../Koan-tokens` | `docs/design-drift` |
| `dev` (allowed merges only) | `../Koan-dev` | — |
| `fix/security`, `deps/night`, `deps/gecko-162` | `../Koan-deps` | existing |
| `night/refactor` (item 11 merges) | `../Koan-n1218` | existing |
| `feat/search-container` (item 10) | `../Koan-sc` | existing |
| `feat/press-physics` (item 12) | new | `night/design-tokens` |

## Items

### Phase 1: decided design items (`night/design-tokens`, one commit each)

1. **Springs (koan-identity §1.5).** One toy damping token (~0.75) in Tokens.kt. Toys point at it:
   toggle knob (`ToggleTokens.Spring`), pull K pop (`KLockBack`), player pops (`PlayPop`,
   `GlyphTurn`, `GlowPulse`, and the inline spring at `VideoPlayer.kt:1134` as a token), translate
   icon (`TranslateIn`). Every landing at 1.0: `StackTokens.LAND_DAMPING` 0.8 → 1.0. Lift and
   SwipeReturn stay 1.0. DESIGN_SYSTEM.md motion table (§1.8 and the repeated dampings) matches the
   code, with the entries the drift report lists as missing.
   *Done when:* no `dampingRatio` below 1 outside the toy token; doc table = code; tests green.
2. **Wash (§1.3).** No wash on the Passwords page; Settings, History, Downloads keep it.
3. **Gradient (§1.3).** Download-done toast neutral (no outline, `moment` gone); find field uses
   the regular field look, match highlights unchanged; update dot `TextPrimary`; translate sweep
   unchanged.
4. **Contrast.** Delete the dead `enabled`/"Soon" path from `SheetRow` and `SettingsRow`;
   koan-identity §6 Contrast fixes → "done 2026-11, all pairs pass"; recompute the drift report's
   §5 contrast table on the final values and confirm every pair passes.
5. **Dark Base.** No code change. DESIGN_SYSTEM.md and `tokens.json` say Base `#121214` / Dock
   `#232326` in dark; fix any doc that doesn't.

### Phase 2: in order

6. `fix/security`: on Koan Test via adb, `am start` with `file:`, `javascript:` and `data:` URLs
   opens nothing; an expired-certificate test page's "Try again" reloads. Full checks, merge into
   `dev`.
7. `deps/night`: full checks, merge into `dev`. Note for later: when `dev` reaches
   `feat/local-spaces`, the `libs.versions.toml` conflict keeps both lines.
8. The other §6 rule breaks of the drift report, on `night/design-tokens`, one commit each:
   Remove-animations loops (§6.5); the two "!" in the tour (§6.7); the squashed K (§6.8, scale
   both axes equally or not at all); haptics on the hide swipe and the segmented selector, and the
   likely double long-press haptic (§6.4, phone check); hand-made 48 dp pills and the search "Open"
   pill → `KoanButton` (§6.6); red → Attention for quiet errors (§6.6); ImportPage's text-only
   Cancel (§6.6); the stale ContactShadow KDoc.
9. Motion consistency on `night/design-tokens`: History's chevron uses the drawer's spring
   behaviour; the segmented pill slides (damping 1, CLOCK_TICK per option); Downloads rows get
   `animateItem` like History.
10. `feat/search-container`: full suite; restore after process death compared with beta.3 on the
    POCO's Koan prev. Report only.
11. Duplicate audit: read-only first, every file of `app/src/main` as a checklist in
    `docs/plans/DEDUPE_AUDIT.md`; inventory by role; `docs/COMPONENT_MAP.md`; then on
    `night/refactor` merge the safest duplicates (pin tests first, goldens before/after, one commit
    per role), stopping at the first that needs a visual decision.
12. Press physics on `feat/press-physics` (off `night/design-tokens`): `pressScale` on
    `KoanButton`, `KoanIconButton`, start-page Essentials tiles, `CardChoices`. Short screenrecord.
13. Fair perf: the same 8 example.com tabs, same theme, Koan prev vs Koan Test (night build);
    `tools/perf` 5 rounds each at thermal 0. Report only.
14. Motion measurements: every transition on Koan Test (Koan prev as baseline), gfxinfo /
    framestats + a short screenrecord each, in `reference/night-2026-12-19/motion/`. Report only.
15. Font: Google Sans Flex's licence and how to bundle it in an Android app. Report only.
16. `deps/gecko-162` on Koan Test, last (profile can't go back). Crash check, report.

**End checks:** full suite on each touched branch; one R8 staging build of `night/design-tokens`
on Koan Test: toggle, pull to refresh, stack landing, a video, a translation, find in page, the
update dot, a download finishing, Passwords, the segmented selector, light and dark, with a short
screenrecord of each spring change.

### Extra backlog (owner, 2026-12-19 ~01:10), after item 16, same rules, on night/design-tokens, one commit each

17. Raw `Color(0x…)` outside the token files into tokens (PrivateAtmosphere, WhatsNewScenes, HeroThanks; LabTokens/LabShadows ship in TabCard: real tokens in Tokens.kt). No visual change; goldens identical.
18. Magic springs and timings into tokens: PickerMorph.kt:366-367, PrivateFlip.kt:183-184, LinkCardOverlay.kt:132-136. No visual change.
19. Raw .dp/.sp into tokens, worst files first (VideoPlayer, PlayerParts, PlayerInsets, PrivateParts, SearchCardRows, SearchCards, ScanLook). Goldens identical. Stop at 09:00, list what's left.
20. Icons (§5): replay / forward-10 rings 2.6 → 2 stroke; error page icon redrawn from KoanIcons geometry. Goldens before/after.
21. Drag handles: DragHandle on every draggable KoanCard and the tour sheet; tour drag through the shared sheet drags (ticks).
22. DESIGN_SYSTEM.md: fix every stale place in §7 of the drift report.
23. Konsist rule blocking new raw `Color(0x…)` and raw springs outside token files (shrinking allow-list); prove it fails on a deliberate violation. Konsist is already a test dependency.

### Found during the night

- **Koan Test can't run a dev-based build.** Its data was made by last night's `night/refactor` build (Room schema 10, local spaces); dev, `fix/security`, `deps/night` and `night/design-tokens` are schema 8, and Room crashes on the downgrade at launch. Clearing Koan Test (fake data, not signed in) would fix it, but it loses data, so not without the owner. Phone tests go through throwaway local merges onto `night/refactor` (never committed); Koan Test is put back to a schema-10 build at the end.

## Night report

The full report (per item: commit, tokens before → after, what was tested and how, what's
untested, branch logs, merge commands, morning checklist) is `docs/nightly-2026-12-19.md`. Summary:

| Item | Status | Commit(s) / branch |
|---|---|---|
| 1–4 | done | `6092140` `04bdb9b` `a55818f` `d5591f4` (night/design-tokens) |
| 5 | done, no change needed | — |
| 6 fix/security | done, merged into dev | `5d50214` |
| 7 deps/night | done, merged into dev | `ff22800` |
| 8 rule breaks | done; search "Open" pill skipped (visual decision) | `576ecb1` … `2ae809c` |
| 9 motion consistency | done | `09e2e14` `2569fcc` `a8c5484` |
| 10 search-container | report only: 787/787, restore same as beta.3 | — |
| 11 dedupe | audit + 6 safe merges, stopped at visual decisions | night/refactor `b41a8cb` … `b39abf9` |
| 12 press physics | done | feat/press-physics `8b0f75b` |
| 13 fair perf | report only: equal; card open p99 34 vs 19 ms | — |
| 14 motion | report only: card → page 4.8 % janky (GPU); no overshoot outside toys but the tour Welcome | — |
| 15 font | report only: OFL 1.1, bundle allowed | `docs/plans/FONT_REPORT.md` |
| 16 gecko-162 | done on Koan Test, unmerged | deps/gecko-162 |
| 17–23 | done (21: tour drag ticks but keeps its own drag code) | `f1b7a55` … `b271d86` |

Untested: a video (network), the Passwords page body (fingerprint), the dark update dot, the
double long-press haptic, press physics by finger. Nothing pushed; dev has 3 local merges.
Phone: Koan Test on the throwaway night/refactor + gecko-162 build (schema 10, GeckoView 162
profile), no test tabs; Koan prev back to Follow system, no test tabs; DND on as at the start.
