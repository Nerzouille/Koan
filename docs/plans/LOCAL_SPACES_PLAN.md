# Local spaces plan: Koan without a Zen account

Approved by the owner on 2026-12-09, with their changes (Essentials per container, Pin on Zen tabs,
Export / Import, container delete clears its data, touch-slop long-press, same-uuid Undo, Firefox
container palette). Each step: its own branch from `dev`, shown before commit, owner tests listed.

**Progress (2026-12-18):** steps 1 and 2 done on `feat/local-spaces`; next step 3. Status table in
`docs/ROADMAP.md` › For 1.0.0-beta.4.

## Context

Today Koan is a Zen companion: without a Mozilla account you get one hard-coded space ("Phone",
`LocalSpace`, `koan-local`), a "Connect your Zen Spaces" card in the overview and the drawer, and
no way to make spaces, pins or move tabs. `ZenDiff.between` deletes every space missing from a
pull, the local one included. Containers are a per-space on/off switch (night item, SharedPrefs
`isolated_spaces`), with no names, no colours, and "Forget site" / "Clear cookies" not checked
against them.

Goal: Koan is a complete browser on its own: spaces made on the phone, next to the Zen ones when
signed in, managed on the phone, with Zen-style containers. Nothing is written to Zen (rule 4);
the data model is shaped so a later two-way sync can push local spaces without remapping
(SYNC_TWO_WAY_RESEARCH §5).

## Decisions taken in this plan (say if one is wrong)

- **Zen spaces stay read-only.** Rename, icon, colour, default container, delete: local spaces
  only. A Zen space shows "Set in Zen" on those rows. Reordering is phone-side for every space.
- **Zen tabs stay Zen's.** Pin / unpin / move act on phone tabs. On a Zen tab, one action makes a
  phone copy, hides the Zen one (as closing does today) and applies the change to the copy:
  "Move to space" (copy lands in the target) and "Pin" (copy pinned in the same space) alike.
- **Essentials the Zen way, fully:** a setting **"Separate Essentials per container"**, as in Zen.
  - Off (the default): one shared set for every space.
  - On: per-container buckets. Spaces sharing a container share its Essentials; spaces with no
    container share the `default` set; a space's Essentials change with its default container.
  - Signed in, the setting follows Zen's synced pref (shown read-only, "Set in Zen") when Zen
    sends one; otherwise it is the phone's own (DataStore, off by default).
  - The model stores a bucket on every Essential from v9 on (`default` or a container guid), so
    switching the setting never needs a migration: off shows every bucket merged (Zen's
    `sharedEssentials`), on shows the space's bucket (`ZenSpaces.containerSpecificEssentials`
    rule, orphan buckets with the `default` set).
- **Long-press on a card:** a hold that ends with the finger moved less than touch slop
  (`viewConfiguration.touchSlop`) opens a menu (Pin / Unpin, Add to / Remove from Essentials, Move
  to space…, Close); past touch slop, the card lifts to reorder, as now. Same in the drawer for pins
  and Essentials (menu + drag to reorder).
- **Ids in Zen format from creation** (research §5.2.1): spaces `{uuid}`, phone tabs that become
  pins or Essentials get a `zenTabId` `<ms>-<uuid>`. No remapping table later.
- **Containers the Zen way:** a container is a named jar (name, colour, icon). A space has a
  default container; a tab keeps the container it was opened in. Seeded: Personal and Work
  (Firefox's `builtin-1`, `builtin-2`, guids to confirm in step 0). Container colours come from
  Firefox's container palette only: blue, turquoise, green, yellow, orange, red, pink, purple,
  grey ("toolbar"); hex values taken from Firefox's source when coding, not guessed.

## Steps (all on `feat/local-spaces`, shown before commit, merged into `dev` when beta.4 is ready)

### Step 0 — Two checks, no product code (branch `research/local-spaces`)
1. **Zen's containers, read-only:** decode the owner's `spaces` collection (records of kind
   `container`, Koan's decoder drops them today) into a gitignored dump: guid format
   (`builtin-1..4` vs UUID), name, icon, colour; which `containerGuid` each space and tab carries;
   the Essentials buckets in `layout` and the "separate Essentials" pref.
   Nothing written; nothing committed except a summary without names.
2. **Forget site across jars:** on Koan Test, a test page sets a cookie in two containers
   (`koan-zen-x`, `koan-space-y`) and the default; then ⋯ › Site settings › Clear site data, and
   History › Clear cookies. Read back with a page that echoes `document.cookie`. Tells whether
   `clearDataFromBaseDomain` / `clearData` reach every context (Gecko 160).
- **Owner tests:** none. **Owner reads:** the summary; picks guid mapping if Zen's differs.

### Step 1 — Data model v9 and local spaces that survive sync
- `SpaceEntity`: keep `zenOrigin`; `order` becomes the phone's order for all spaces. `ZenDiff`
  deletes only `zenOrigin` spaces missing from the pull; local spaces and their tabs stay where
  they are. New Zen spaces are inserted after their Zen predecessor (like `stackPositions`).
- `dropZenData` (sign-out): keeps local spaces; recreates "Phone" only if no space is left.
- `TabEntity` + `closed_tabs` (`tab_` prefix): `containerGuid: String?` (the tab's jar, step 6)
  and `essentialBucket: String?` (`"default"` or a container guid; set only on Essentials). An
  Essential belongs to its bucket, not to a space; `spaceUuid` on it means "the space it is open
  in" (for its card). Zen Essentials: one row per tab and bucket (`zen:ess:<bucket>:<tabId>`)
  instead of one per space; `ZenRoomMapper` and `ZenDiff` follow.
- Migration of today's phone Essentials (per space): all merge into one shared set, bucket
  `"default"` (no space has a container today, step 0), the same URL kept once (the first in
  space order). With the setting off, that is exactly what shows.
- Settings: `separateEssentials` (DataStore, default off); the snapshot's synced pref, when
  present, overrides it while signed in.
- New table `containers` (step 6 fills it; created now so v9 is the only migration):
  `guid` PK, `name`, `color`, `icon`, `contextId`, `zen: Boolean`, `order`.
- `MIGRATION_8_9`, additive (columns with defaults, new table), test in
  `KoanDatabaseMigrationTest` (`migrate8To9…`, full chain). Schema `9.json` exported.
- `SpacesRepository`: `createSpace`, `updateSpace`, `deleteSpace` / `restoreSpace` (Undo puts the
  same uuid back with its tabs), `reorderSpaces`, `pin`, `unpin`, `reorderPins`,
  `reorderEssentials` (per bucket), `moveTab`, `essentialsFor(space, separate)` (shared or the
  bucket rule); unit tests on an in-memory DAO, both settings.
- No UI change yet.
- **Owner tests (Koan Test):** update from the current review build: tabs, pins, Essentials and
  spaces all kept; a sync and a sign-out / sign-in leave the "Phone" space and its tabs in place.

### Step 2 — Manage spaces on the phone
- **Settings › Spaces:** every space in order, drag to reorder (the stack's lift/drop motion), a
  "+ New space" row. Tap a local space: name, icon (preset glyph grid + any emoji), colour (the
  space gradient swatches from the design system), default container (step 6 fills the list),
  Delete. A Zen space opens read-only ("From Zen: change it in Zen").
- **Overview:** long-press the space header → the same edit page (no visible change to the
  overview, a haptic only). No "New space" in the dock's switcher (owner, 2026-12-18): creating
  stays in Settings › Spaces, plus a small "+" at the end of the edit sheet's space strip.
- **Delete:** a confirm card ("Close its N tabs? They go to Recently closed"), Undo toast that
  restores the same space (same uuid, so pins, Essentials bucket and container come back as they
  were); the last space can't be deleted.
- **Owner tests:** create, rename, change icon and colour, reorder (switcher, pager and dock follow),
  delete with tabs and undo; process death on the edit page.

### Step 3 — Pins, Essentials, move
- Card long-press menu (decision above): Pin / Unpin, Add to / Remove from Essentials, Move to
  space… (a sheet listing spaces), Close. Hold-and-drag still reorders.
- Drawer: long-press a pin → Unpin, Move to space; drag to reorder pins. Essentials grid: long-press
  → Remove; drag to reorder. Setting off: the grid is the one shared set, the same in every
  space. Setting on: the grid shows the current space's bucket; adding or reordering acts on the
  bucket, so every space sharing that container sees it.
- **Settings › Spaces › Separate Essentials per container** (switch; read-only "Set in Zen" when
  Zen's pref applies).
  Default off (Zen's default). The `separateEssentials` DataStore key exists since step 1; step 3
  adds the switch and the bucket logic in the UI. Before step 6, every Essential is in the
  `default` bucket, so the switch changes nothing visible until a space has a container.
- Pin on a Zen tab: phone copy pinned, Zen one hidden, in one action and one Undo.
- Moving a tab keeps it live (same engine session), lands it at the front of the target's stack;
  Undo toast.
- **Owner tests:** pin/unpin from a card and from the drawer, reorder pins and Essentials, move a
  live tab (page keeps its state) and a Zen tab (copy appears, Zen one hidden, survives a sync);
  Pin on a Zen tab; setting off: the same Essentials in every space; setting on: two spaces with
  the same container share theirs, a space with another container has its own; switching the
  setting back and forth loses nothing; a long-press with a tiny wobble still opens the menu.

### Step 4 — Export / Import
- **Settings › Spaces › Export / Import:** a JSON file (`koan-spaces-<date>.json`, Android's
  file picker, no new permission) with a format version, spaces (uuid, name, icon, colour, default
  container, order), pins and folders (urls, titles, order), Essentials per bucket, containers
  (guid, name, colour, icon). Never passwords, cookies, history, open normal tabs' state or
  anything from the Mozilla account; Zen spaces and Zen tabs are left out (they come back with
  sync).
- **Import merges by id:** an id already on the phone is updated, a new id is added, nothing is
  deleted. A summary before importing ("3 spaces, 12 pins, 2 containers: 1 new, 2 updated").
- Context: `android:allowBackup="false"` in the manifest today, so Android's backup never carries
  Koan's data: this file is the only way to move local spaces to another phone or keep them
  through a reinstall.
- Unit tests: round trip, merge by id, unknown version refused, no secret field in the output.
- **Owner tests:** export, wipe Koan Test (owner's OK), import, everything back; import twice
  changes nothing.

### Step 5 — Onboarding without Zen
- First run: one local space ("Phone", 📱) ready, overview empty state "No open tabs" + New tab;
  no Connect card in the overview or the drawer's status row.
- **Settings › Sync** (the account card at the top of Settings becomes this row): signed out, a
  short explanation and "Connect your Zen spaces" (today's sign-in flow); signed in, today's
  Account page (Sync now, Sign out, Send to your Mozilla account).
- Tour: Welcome / sync cards reworded so Zen is optional (list of cards to change shown to the
  owner before editing, release checklist step 2).
- **Owner tests:** fresh install on Koan Test (its own data: needs the owner's OK to clear Koan
  Test, never the real app), first run without signing in, then Settings › Sync › connect.

### Step 6 — Containers the Zen way
- `containers` table: seeded Personal and Work; Zen's container records (read-only, step 0
  format) upserted with `zen = true` so Zen spaces show real names and colours.
- `contextId` stored per container: existing jars keep their cookies on migration
  (`koan-zen-<guid>` stays; each space switched on today becomes a local container named after the
  space with `contextId = koan-space-<uuid>`, set as its default). Essentials stay in the shared
  `default` bucket (step 1 merged them); nothing changes while the setting is off. The
  `isolated_spaces` prefs go.
- **Settings › Containers:** the list (dot, name), "+ New container" (name, colour from Firefox's
  palette, icon), tap to edit, delete. Deleting asks first: "Logins and site data in this container
  will be deleted"; then its jar is cleared (`StorageController.clearDataForSessionContext` on its
  `contextId`), spaces using it fall back to None, its tabs reopen in the default jar on next
  load, its Essentials bucket moves to the default set. No Undo (the data is gone). Zen containers
  can't be deleted on the phone.
- **Space › Default container:** None / Personal / Work / … / + New. Zen spaces: Zen's value,
  read-only. Only with "Separate Essentials per container" on, the picker says that the space's
  Essentials will become the chosen container's (a line under the list, before applying).
- A tab gets its space's default container when created (`TabManager.jar`), stored in
  `TabEntity.containerGuid`; moving a tab keeps its container.
- **Existing tabs stay in their jar:** changing a space's default container never moves its open
  tabs (their logins and site data stay where they are); only tabs created afterwards take the new
  container. Same rule when a tab is moved to another space.
- **Dot:** a 6dp dot in the container's colour on the address pill (start side) and on the tab
  card header (next to the pin glyph); none for no container. Never in Private.
- **Owner tests:** two spaces with different containers logged into the same test site as two
  accounts; the dots; migration of today's switches keeps the logins.

### Step 7 — Forget site and Clear cookies across containers
- From step 0's result: if Gecko's calls already reach every jar, only a test and a doc line.
  If not, `clearSiteData` / `clearAll` also run per container `contextId`
  (`StorageController.clearDataForSessionContext` for Clear cookies; per-host clearing per
  context for Forget site, if Gecko 160 offers it, otherwise reported to the owner before coding).
- **Owner tests:** same site logged in two containers; Forget site logs out of both.

### Step 8 — Docs (with each step, checked at the end)
FEATURES, DESIGN_SYSTEM (card menu, dot, space edit page), UI_SPEC, ARCHITECTURE (v9, containers),
VISION (Koan works without Zen), ROADMAP status, HANDOFF.

## What a later two-way sync would push (not in this plan)
- A local space: `CREATE_SPACE` with its own `{uuid}`, theme from its colour, its pins as
  `ADD_PIN` with their minted `zenTabId`s (research §5.3: never automatic, per-space choice:
  upload / merge into a desktop space / keep on the phone).
- Its default container: Zen throws on an unknown `containerGuid`, so a space whose container is
  phone-made is pushed with `containerGuid: null` unless container records are written (never,
  SPACES_WRITE_PLAN). Builtin and Zen containers map by guid.
- Phone Essentials: already in Zen's shape (per container bucket, `default` or a guid), so they
  map onto `layout.essentials` directly; a bucket whose container is phone-made goes to
  `default` (same reason as above). The setting maps to Zen's "separate Essentials" pref, which
  Koan reads and never writes.

## Verification (whole plan)
- Unit: ZenDiff keeps local spaces (new cases in `ZenDiffTest`), migration 8→9 (Essentials into
  buckets), Zen Essentials mapped per bucket (`ZenRoomMapperTest`, `EssentialsGroupingTests`),
  repository operations, export/import, container seeding and migration of the switches,
  contextId choice.
- Phone: each step's owner tests on Koan Test (review build), process death on each new page,
  then one R8 release build at the end.
- Rule 4: no request other than GET to `spaces` (`SpacesWriteGateTest` unchanged).

## Step 2 as built, part 1 (2026-12-11 → 12-18, not committed yet)

- Settings › Spaces (General, first row, new `KoanIcons.Spaces` glyph): the Settings page pattern
  (frame and wash, a section, rows with the space's icon in its accent, "From Zen" or the tab
  count, chevron; hold and drag to reorder; "New space" makes one at once and opens its sheet).
- The space edit sheet (designs 2B and 6c, docs/DESIGN_SYSTEM.md "Edit sheet"): the dock's own
  space switcher on top (glide or tap: which space the sheet edits, never the active space), the
  name, Icon | Colour (a chip row "Zen icons", Recent, the emoji categories over one grid: Zen's 87
  icons or the category's emoji from emoji2-emojipicker's bundled lists; "None" + Zen's 63 presets),
  Delete. Two heights (2 rows / 5 rows), the content laid out at full size and revealed by the
  sheet's height; opens compact, rides up with the keyboard, goes compact in step with the
  keyboard's slide and stays there. A Zen space's sheet only says where it changes. Recent emoji
  are a DataStore setting (`space_recent_emoji`, 27 at most).
- Reorder: the dropped order stays on screen until Room emits the same order
  (`ListReorder.shown`), Room writes all the positions in one transaction
  (`KoanDao.setSpaceOrders`), and a drop resets the rows' offsets in the same frame as the new
  order (no one-frame jump).
- Storage (v10, `MIGRATION_9_10`): `spaces.theme`, the theme JSON as Zen syncs it. A Zen space keeps
  the raw synced theme (`ZenSpaceTheme.raw`); a preset picked on the phone is stored as Zen's
  picker saves it (`SpaceTheme.of`: the primary at the preset's position with its exact colour,
  analogous points ±50° at the same distance, `algorithm` "floating"/"analogous", `lightness`,
  `type`, opacity 0.5, texture 0, textureType "grain"). `gradientColors` stays the derived colours.
  Light/dark is a Zen window setting (`zen.view.window.scheme`), not part of a space theme.
- New dependency: `androidx.emoji2:emoji2-emojipicker` 1.7.0 (owner-asked; only its emoji lists),
  plus `androidx.emoji2:emoji2` declared (already in the app through Compose, same version) to keep
  only emoji the phone can draw.
- Golden images `spaces-list`, `space-sheet`, `space-sheet-expanded`, `space-sheet-colour`,
  `space-sheet-colour-expanded`, `space-sheet-emoji`, `space-sheet-zen`; `settings-page` now draws the page wash and the Spaces row; the dock images
  show emoji of other spaces greyed.
- Delete: the confirmation card says "Its N tabs close with it. Undo brings the space and its
  tabs back."; `SpaceEdits.delete` removes the rows, Undo puts the same ones back.
- Part 2 (2026-12-18, smaller than planned): the overview's long press (already wired in part 1,
  its gesture no longer restarts on each recomposition) and the strip's "+". No "New space" in the
  dock. Colours ordered by tone family (`swatchOrder`).
- Not yet: the default-container row (step 6).

## Step 1 as built (2026-12-11)

Done as planned (v9 migration, ZenDiff, sign-out, Essentials per set, `containers` table, the
repository operations, the setting), with these additions:
- `SpaceEntity.zenOrder` (Zen's position on the last pull), so the phone's space order holds until
  Zen itself reorders its spaces, the way stack cards already work (`ZenDiff.spaceOrders`). At first
  sign-in Zen's spaces come first, the phone's after them.
- Essentials are shared rows, so an essential opened in a space gets its card there
  (`KoanRoot.openTab` → `TabManager.open` → `dao.placeCard`); a pull keeps that card's space.
- Zen doesn't sync `zen.workspaces.separate-essentials`: essentials kept in a container's set count
  as "on" (Zen's own inference); otherwise the phone's setting decides.
- The migration renames Zen essentials to the id a pull gives them (`zen:ess:default:<tabId>`) and
  records each rename (`tab_renames`); on the next start `TabManager` moves the engine's saved
  session to the new id (`TabRenames`), so an open card keeps its page and back history.
- At the first sign-in the starting Phone space stays only if something is in it (a tab, a pin, an
  essential opened there); an empty one goes, as before.
- `SpacesRepository` (what the overview reads, the stack) holds `edits` (`SpaceEdits`), `pins`
  (`PinEdits`) and `essentials` (`EssentialEdits`).
- Everything lands on the long-lived `feat/local-spaces` branch (steps 1–7), merged into `dev` for
  beta.4. Owner tests: on Koan Test from the beta.3 build.

## Step 0 results (2026-12-09)

**1. Zen's containers.** Read from the owner's Zen desktop profile (`containers.json`,
`zen-spaces-sync.json`, read-only, nothing copied): the real Koan isn't debuggable, so its sync
data can't be read from outside, and the desktop holds the same mapping.
- The four Firefox built-ins, `userContextId` 1–4: fingerprint / blue, briefcase / orange,
  dollar / green, cart / pink (Personal, Work, Banking, Shopping; the names come from Firefox's
  localisation, not the file). Two hidden internal identities besides.
- `zen-spaces-sync.json` has `containers: {}` and `synthesizedContainers: {}`: no container has
  ever been given a sync guid, so no synced space or tab carries a `containerGuid`. The guid
  format of the built-ins (`builtin-1..4`, SYNC_TWO_WAY_RESEARCH) can't be confirmed from this
  profile; Koan seeds Personal = `builtin-1`, Work = `builtin-2` as planned. Matters only once a
  Zen space uses a container.
- Essentials: neither `zen.workspaces.separate-essentials` nor a container-specific Essentials pref
  is set, so Zen uses its default: one shared set.
- **Consequence for step 1 (owner, 2026-12-09: follow Zen fully):** the v9 migration merges
  today's per-space phone Essentials into one shared set (same URL kept once), which is what Zen
  shows here. Per-container sets come back with the "Separate Essentials per container" setting
  (step 3) and containers (step 6).

**2. Forget site and Clear cookies across jars.** On Koan Test (review build, GeckoView 160, POCO),
a test page set a cookie in the default jar and in a container jar (`koan-space-*`, Settings ›
Containers switch); a second page echoed it.
- ⋯ › Site settings › Clear site data (`clearDataFromBaseDomain`), run from a tab in the default
  jar: the container jar's cookie was gone too.
- History › Clear browsing data with only "Cookies and site data" (`clearData`): both jars empty.
- So both calls already reach every context. Step 7 shrinks to a doc line and a note in
  FEATURES; no code. `koan-zen-*` jars are the same mechanism (a contextId string), not tested
  separately.
