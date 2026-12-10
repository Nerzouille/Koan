# Two-way Spaces sync: research report (step 0 of `docs/plans/SPACES_WRITE_PLAN.md`)

Date: 2026-12-09. Research only: no code changed, no account or phone touched.

**Sources read**

- Koan: `docs/SYNC.md`, `docs/SYNC_WRITE.md`, `docs/plans/SPACES_WRITE_PLAN.md` (§9 decisions),
  `docs/ARCHITECTURE.md` (Room v8), `sync/SpacesWriteGate.kt`, `sync/SyncClient.kt`,
  `sync/ZenRoomMapper.kt`, `data/Entities.kt`, `data/SpacesSync.kt`, `data/ZenDiff.kt`,
  `data/SpacesRepository.kt`.
- Z-Sync contract: `reference/Z-Sync/shared/contract/SPEC.md` §2, §3, §6, §7, plus `fixtures/wire/*`.
- **Zen desktop source**, `zen-browser/desktop` branch `dev` at commit `5037f28` (2026-12-08). Links below
  are relative to `https://github.com/zen-browser/desktop/blob/5037f2843b96586bfbfe61511a0187cc30ac2fed/`:
  - `src/zen/sync/ZenSpacesSync.sys.mjs`: engine, store, tracker
  - `src/zen/sync/ZenSpacesSyncModel.sys.mjs`: outgoing projection and change detection
  - `src/zen/sync/ZenSpacesSyncApplier.sys.mjs`: incoming apply
  - `src/zen/tests/device_sync/*.js`: Zen's own sync tests (`head.js` has record helpers)
  - `prefs/zen/sync.yaml`, `src/services/sync/modules/service-sys-mjs.patch`
  - `src/zen/sessionstore/ZenSessionManager.sys.mjs`, `ZenWindowSync.sys.mjs`,
    `src/zen/folders/ZenFolders.mjs`, `src/zen/spaces/ZenSpaceManager.mjs`, `src/zen/common/modules/ZenUIManager.mjs`

Labels: **[src]** = read in Zen's source at `5037f28`. **[ff]** = how Firefox's generic `SyncEngine`
behaves, from general knowledge, not re-read for this report. **[inferred]** = my reading, to be
checked on the test profile. Line numbers (Lxx) are approximate, from that commit. Zen's sync code changes often (the `dev` branch is ahead of release),
so pin a Zen version and re-check before each step.

---

## 1. How Zen stores and syncs Spaces

### 1.1 Local storage on the desktop

| What | Where | Notes |
|---|---|---|
| Spaces, tabs, folders, splits ("sidebar") | `zen-sessions.jsonlz4` in the profile, backups in `zen-sessions-backup/` (`ZenSessionManager.sys.mjs` L49, L131-143) [src] | Collected from the windows into a `sidebar` object with `spaces`, `tabs`, `folders`, `splitViewData`, `lastCollected` (ms) (L742-758) [src]. Not Places: pins are not bookmarks. |
| Sync bookkeeping | `zen-spaces-sync.json` (`ZenSpacesSyncModel` L66-67, `STORE_VERSION = 1`) [src] | `uploaded`: id → SHA-256 digest of the last state the server holds. `containers`: userContextId → container guid. `synthesizedContainers`. |
| Pin "home" URL/title | `tab._zenPinnedInitialState` in session data [src] | A pin's synced url/title is frozen at pin time, not its current page (`#tabIdentity`, Model L340-372). |

### 1.2 Engine

- Engine name `Spaces`, collection `spaces`, **engine version 3**, `syncPriority 8`,
  `allowSkippedRecord = true` (`ZenSpacesSync.sys.mjs` L131-150) [src]. Registered by patching
  Firefox's `service.sys.mjs` [src]. So `meta/global.engines.spaces.version` should be **3** on the
  owner's account (still to confirm read-only, plan step 0).
- `store.wipe()` is a no-op: "Never delete user data on an engine wipe" [src]. A server reset does
  not empty the desktop; the desktop re-uploads everything instead.
- **Outgoing = pure projection.** The desktop never stores records. On each sync it rebuilds every
  record from the live sidebar (`projections()`, Model L590-610), hashes each one
  (`canonicalJSON` with sorted keys, SHA-256), and uploads the ids whose digest differs from
  `uploaded` (`computeChangedIDs`, L732-770). An id in `uploaded` but no longer projected is
  uploaded as a **tombstone** (except ids "held back", see normal tabs) [src].
- Tracker bumps the score by `SCORE_INCREMENT_XLARGE` after each session collection that has
  pending changes, so a desktop edit is uploaded quickly (seconds to tens of seconds) [src + ff].
- **Incoming always wins.** `_reconcile()` returns `true` for every incoming record and removes the
  id from the outgoing set (Sync.sys.mjs L152-170) [src]. There is **no field merge**: an incoming
  record overwrites what the desktop applies from it, even if the desktop had an unuploaded edit of
  the same record. After apply, `noteApplied` stores the incoming digest as "uploaded" (L800-820);
  if the desktop's re-projection after the next session collection differs, the desktop re-uploads
  its own version ("self-healing") [src].
- Sidebar-not-ready guard: no diff (so no tombstones) while the sidebar has no space (L713-720) [src].
  A skew guard keeps just-applied ids from being tombstoned before the next collection (gh-15426) [src].
- Upload / download mechanics (batches with `X-If-Unmodified-Since`, 412 aborts the upload and
  the desktop retries on its next sync, records fetched with `newer=lastSync`) are Firefox's
  `SyncEngine` [ff].

### 1.3 Record shapes (exactly what the desktop projects) [src]

Envelope `{id, kind, data}`; `id` = BSO id. No per-record timestamp or version field: the only
time is the server's BSO `modified`. **Order lives only in arrays**: `space.children`,
`folder.children`, `layout.spaces`, `layout.essentials[bucket]`.

| kind | id | `data` fields (Model) |
|---|---|---|
| `container` | container guid (`builtin-1..4` or a UUID without braces) | `guid, name, icon, color` (L615-640) |
| `space` | space uuid, **with braces** `{…}` (`Services.uuid.generateUUID().toString()`) | `uuid, name ("" default), icon (null), theme (object or null), containerGuid (null), children` (L642-662) |
| `folder` | `<ms>-<0..100>` (`ZenFolders.mjs` L820) | `folderId, name, icon (null), workspaceUuid, parentFolderId, live (object or null), children` (L664-690) |
| `tab` | `<ms>-<uuid without braces>` (`ZenWindowSync` L344) | `tabId, url, title, icon ("" when none), containerGuid, essential, pinned, workspaceUuid (null for essentials), folderId, staticLabel, hasStaticIcon, defaultContainer` (L560-588) |
| `split` | split group id | `splitId, gridType ("grid" default), pinned, tabs, workspaceUuid, folderId` (L692-710) |
| `layout` | `"layout"` | `spaces` (all space uuids in order), `essentials` {container guid or `"default"` → tab ids in order} (L712-735) |
| tombstone | any | `{id, deleted: true}` |

Facts that matter for writing:

- **Membership is in the child, order is in the parent.** A tab's space and folder come from its own
  `workspaceUuid` / `folderId` (and `essential`); `children` only orders items that are already
  there. Pinned state comes from `pinned`, never from `children` (matches SPEC §3.4).
- `space.children` lists only the pinned section's direct children (tabs, folders, splits), in strip
  order; normal tabs appear only when normal-tab sync is on (`#childSequence`, L395-470).
- Essentials are global (or per container bucket), not per space: `workspaceUuid` is `null`.
- Only pinned tabs and essentials sync, unless `zen.spaces-sync.normal-tabs` is on (default
  **false**, `prefs/zen/sync.yaml`). Normal-tab records are "held back", never tombstoned, when the
  pref is off; incoming `pinned:false` records are ignored and left unacknowledged then (Applier L95-100).
- Glance tabs, empty tabs and live-folder items never sync (`#isTabRecordMaterial`).
- `prefs/zen/sync.yaml` now marks `zen.workspaces.separate-essentials` for prefs sync. Z-Sync's SPEC
  §7 says "Zen does not mark this pref for sync today": that note is out of date.

### 1.4 What the desktop does with each incoming record (`ZenSpacesSyncApplier.sys.mjs`) [src]

Apply order inside one batch: containers → tombstones routed → tab and split deletions → spaces →
folders (parents first) → tabs → splits → folder deletions → space deletions → ordering.

| Incoming | Desktop behaviour |
|---|---|
| `space`, unknown uuid | Appended to the space list (L314-360). |
| `space`, known | name / icon / theme / container overwritten if different. `containerGuid` unknown → **throws**, the record "fails" and is re-fetched on later syncs [ff]. |
| `space` tombstone | **Confirmation dialog** on the desktop ("remote delete"); never deletes the last space (L362-400). |
| `folder`, unknown id | Created (collapsed) in `workspaceUuid` or **the active space** if missing (L447-460). |
| `folder`, known | name, icon, parent, space overwritten. |
| `folder` tombstone | `folder.delete()`: **deletes its member tabs** unless a record in the same batch moved them out (`browser_folder_delete.js`). |
| `tab`, unknown id | Created lazily (`addTrustedTab`, `tab.id = tabId`), pinned unless `pinned:false`, moved to `workspaceUuid`, added to `folderId` if that folder exists, or to essentials (L555-590). `url` empty or `about:blank` → skipped silently. |
| `tab`, known | url/title overwrite the **pin's home** (`setPinnedInitialState`), an unloaded tab is retargeted; static label/icon, essential promote/demote, pin/unpin, folder and space move applied. A split member's placement is left to its split (L700-745). |
| `tab` tombstone | Tab removed (essentials too, with a console warning) (L760-780). |
| `split` | Members re-grouped (≥ 2 members that exist). |
| `container` / its tombstone | Creates/updates the container identity; a tombstone **removes the container** on the desktop (L250-282). |
| unknown kind | Left untouched and unacknowledged (newer client). |
| `children` | Relative reorder of the listed elements that exist **and share the same parent node**; unknown ids are skipped (L870-905). |
| `layout.spaces` | Spaces reordered only if the result has the same count as the local list; local spaces not listed go last. |
| `layout.essentials` | Relative reorder within each bucket. |
| tombstone for `layout` | Ignored. |
| tombstone for an id the desktop doesn't have | No-op. |

**Self-healing consequences** [src + inferred]: a record the desktop can't materialize exactly
(skipped `about:blank`, `children` with ids it doesn't have, `icon: null` where it projects `""`)
ends with one re-upload of the desktop's own version, or a **tombstone** when the item was never
created (the id is in `uploaded` but not projected). That is harmless once, and a storm if the phone
then rewrites it again.

---

## 2. What Koan would write, per operation (fake data)

Rule for every rewrite (plan §1.2): start from the **cleartext just downloaded**, change only the
named fields, keep everything else (`live`, `current`, nulls) as received. New records copy the
desktop's projected shape **exactly** (field set and defaults above), so the desktop's digest after
apply equals Koan's and nothing is re-uploaded. Ids are minted in Zen's own formats.

Fake ids used below: space `{11111111-aaaa-4bbb-8ccc-000000000001}` ("Reading"), space
`{22222222-…-0002}` ("Recipes"), folder `1765000000000-4f1c2d3e-…` ("Docs"), tabs `1765000000001-…`.

**Create a space** (one batch: space + layout):
```json
{"id":"{22222222-aaaa-4bbb-8ccc-000000000002}","kind":"space","data":{
  "uuid":"{22222222-aaaa-4bbb-8ccc-000000000002}","name":"Recipes","icon":"🍳",
  "theme":{"type":"gradient","gradientColors":[],"opacity":0.5,"texture":0},
  "containerGuid":null,"children":[]}}
{"id":"layout","kind":"layout","data":{
  "spaces":["{11111111-aaaa-4bbb-8ccc-000000000001}","{22222222-aaaa-4bbb-8ccc-000000000002}"],
  "essentials":{"default":["1765000000009-9d0e…"]}}}
```
The layout is the fresh one with the uuid appended, essentials untouched. `theme`: copy the shape a
real new desktop space projects (to capture on the test profile; whether `null` is safe is
untested).

**Rename a space**: the fresh space cleartext with `name` (or `icon`) changed. Nothing else.

**Reorder spaces**: the fresh `layout` with `spaces` permuted (same set, no duplicates); `essentials`
byte-for-byte as downloaded.

**Delete a space**: `{"id":"{2222…0002}","deleted":true}` + the fresh layout without it, and only
when it holds no pins (desktop asks for confirmation anyway). Not in v1.

**Add a pin** (tab `1765000000001-0a1b2c3d-…`, root of "Reading"):
```json
{"id":"1765000000001-0a1b2c3d-1111-4222-8333-444455556666","kind":"tab","data":{
  "tabId":"1765000000001-0a1b2c3d-1111-4222-8333-444455556666",
  "url":"https://example.com/article","title":"Example article","icon":"",
  "containerGuid":null,"essential":false,"pinned":true,
  "workspaceUuid":"{11111111-aaaa-4bbb-8ccc-000000000001}","folderId":null,
  "staticLabel":null,"hasStaticIcon":false,"defaultContainer":false}}
```
plus the fresh space record with the id inserted in `children` at the chosen place. In a folder:
`folderId` set, and the folder's `children` updated instead of the space's.

**Remove a pin**: tab tombstone + the parent's fresh `children` without the id.

**Move a pin** (space A → folder "Docs" in space B): fresh tab with `workspaceUuid` and `folderId`
changed; old parent `children` minus id; new parent `children` plus id. Three records, one batch.

**Reorder pins**: the parent's fresh `children`, permuted. Nothing else.

**Essentials**: add = tab with `"essential":true,"pinned":true,"workspaceUuid":null`, bucket
`containerGuid` or `"default"`, + fresh `layout` with the id appended to that bucket. Remove =
tombstone (+ layout minus id). Reorder = layout bucket permuted. Demote to a pin: `essential:false`
**and** a `workspaceUuid` (otherwise it stays in place with no space) [inferred].

**Folders**: create = `{"folderId":"1765000000000-4f1c…","name":"Docs","icon":null,
"workspaceUuid":"{1111…0001}","parentFolderId":null,"live":null,"children":[]}` + parent
`children`. Rename = fresh folder with `name`. Delete = only an empty folder, or move each member out
in the same batch first (a folder tombstone deletes its tabs).

Folder ids: Zen's own `<ms>-<0..100>` can collide; Koan should use `<ms>-<uuid>` (the tab format),
which is a valid DOM id and can't clash with anything in Zen's window.

---

## 3. What could corrupt the desktop, and the guard for each

| # | Risk | How it happens | Guard |
|---|---|---|---|
| 1 | **Lost pins (tombstones)** | Koan tombstones from a stale or truncated read (pagination stopped, a page failed to decrypt), or from Room's view (phone hid a tab with `closed`). | Tombstones only from an explicit intent; read guard: whole collection decoded, page count < cap, no decrypt failure; validator: tombstones ≤ 1 per batch in v1, never for `container`, `layout`, `space`, `folder`. |
| 2 | **Folder tombstone deletes members** | Desktop `folder.delete()` takes its tabs with it. | Never tombstone a non-empty folder; validator checks no live tab still has that `folderId`. |
| 3 | **Container removed** | A tombstone with a container guid removes the container identity on the desktop. | Never write or tombstone `container` records; ids of unknown kinds can't be referenced. |
| 4 | **Duplicated spaces** | Uploading phone spaces at first sign-in, or after a server wipe/node reassignment made the collection look empty. | No automatic upload of local spaces, ever: per-space user choice (§5). Refuse any write when the read returns 0 spaces or the `syncID` changed. |
| 5 | **Lost desktop edit** | Incoming always wins: a Koan record overwrites an unuploaded desktop change to the same record (e.g. a space's `children` reordered on the desktop seconds ago). | Write only the records an intent needs; conditional POST on the collection timestamp; write right after a fresh read; small window. Accept residual risk; the desktop re-uploads any divergence it still has. |
| 6 | **Reordering / ping-pong storm** | Koan sends a shape the desktop can't reproduce (`children` with unknown ids, `icon:null` vs `""`, missing `live`), the desktop re-uploads, Koan "fixes" it again. | Intents are applied once and then dropped; Koan never re-sends because the server differs from Room. Rate limit: ≤ 1 write run per sync, ≤ 20 intents, gate off after 3 runs in a row that wrote the same id. Round-trip tests that a Koan record equals the desktop projection. |
| 7 | **Split batch** | The desktop downloads in chunks [ff]; a tab and its new folder applied in different chunks → tab lands top-level, then desktop re-uploads `folderId:null`. | Batches ≤ 6 records; folder creation and filling are separate runs (folder first, read back, then tabs). |
| 8 | **Id collisions** | Zen folder ids `<ms>-<0..100>`; a Koan id that matches some element id in Zen's window. | Mint `<ms>-<uuid>` for tabs and folders, `{uuid}` for spaces; validator: new ids absent from the server and from the backup. |
| 9 | **Schema / version mismatch** | Zen bumps engine version (3 today) or changes field sets; Koan writes an old shape. | Guard: `engines.spaces.version == 3` and `syncID` equal to the one at first backup, else refuse and gate off. Round-trip of unknown fields. Pin the Zen version tested in HANDOFF; re-read the three Zen files before each release that writes. |
| 10 | **`meta/global` / `crypto/keys` writes** | Z-Sync's `crypto/keys` bootstrap; any write there wipes data on every device. | Already never written; `SpacesWriteGate`-style hard block for `meta` and `crypto` in `SyncClient`. |
| 11 | **412 handling** | Desktop wrote between Koan's read and POST. | Nothing was written. Re-read, replay intents, retry once; second 412 → intents stay queued. Never unconditional. A 400 on the header → stop, gate off (SPEC §7.3). |
| 12 | **Partial POST** | `failed` non-empty in a 200 response: half a move (tab moved, parent not updated). | Batches small; any `failed` → gate off + immediate compensating read; validator-checked restore from backup available. |
| 13 | **Pin URL overwritten** | Koan sends the phone's navigated url (`TabEntity.dirty`) in a rewritten tab: the desktop resets the pin's home url. | `url`/`title` of existing records never in the whitelist (plan §2). |
| 14 | **Normal tabs** | `pinned:false` written while the desktop pref is off: invisible everywhere. | `normalTabsCapability == enabled` rule (SPEC §7) and no new normal tabs in v1. |
| 15 | **Unknown container guid** | A space or tab with a guid the desktop doesn't know: record fails forever. | `containerGuid` only copied from the fresh record, or `null`. |
| 16 | **Space deletion** | Tombstone shows a dialog on the desktop (good), but on several desktops the first "Yes" wins. | Not in v1; later only for empty spaces created on the phone. |
| 17 | **Secrets / privacy in logs** | Debug logging of urls or names. | Counts, kinds, field names only (existing rule). |

---

## 4. Step plan (each step small, reversible, behind the gate)

Kill switches, all active from step 1:

1. `Settings.writeBackEnabled` (off, dev/staging-only switch) + `SpacesWriteGate` in `SyncClient`
   (unchanged: the single write path).
2. **Automatic gate-off** on any anomaly: guard refusal, validator refusal, 412 twice, `failed`
   non-empty, read-back mismatch, an intent id written in 3 runs in a row, 0 spaces read. The reason
   is shown in Settings.
3. **Remote stop**, two options (owner to choose, §6):
   a. a tiny JSON file in the public repo (e.g. `docs/write-killswitch.json`, `{"spacesWrites":false}`)
      fetched with the existing GitHub update check; missing or unreadable = stop. Needs a
      `PRIVACY.md` line.
   b. no new network call: the owner revokes Koan's QR refresh token in the Mozilla account's
      "Connected services" (stops all sync, reads included). Works today.
4. **Dry run** on by default each time the switch is turned on.

| Step | What | Reversible by | Check |
|---|---|---|---|
| 0 | This report; read-only look at `meta/global.engines.spaces` (version, syncID) on the owner's account, no record content. | nothing to undo | version == 3 |
| 1 | Pure code: fake Sync server (JVM) with real crypto, 412, atomic POST; round-trip tests (every fixture + a "desktop projection" fixture set built from §1.3); validator; guard (engine version 3). | delete branch | tests green; dev build still only reads |
| 2 | Encrypted backup + restore (plan §6), hidden switch, dry run. Backup written and re-read before any write. | switch off | backup file present, "0 intents" logged |
| 3 | Intent outbox in Room (§5) + planner for **reorder pins**. Dry run only. | migration is additive | log "1 intent: 1 parent rewritten" |
| 4 | **Test account only** (staging build, separate app id, signed in to a throwaway Mozilla account; desktop: a separate Zen profile "koan-test" with fake spaces). First real write: reorder. Read-back. | restore from backup | order matches in the test profile; no re-upload loop for 24 h |
| 5 | Restore on the test account; note what the test Zen profile does. | — | server == backup |
| 6 | Move pin (space / folder), pin / unpin. | restore | desktop-first edit wins |
| 7 | Close pin (after Undo expiry). | restore | edited-on-desktop tab comes back |
| 8 | A week of R8 use on the test account; random "desktop" edits by hand. | restore | no gate-off, no storm |
| 9 | Real account, owner present: Zen profile folder copied (Zen closed), backup on disk checked, dry run read by the owner, then reorder → move → pin → close, a few days each. | profile copy | only intended edits |
| 10+ | Separate plans: add pin ("Add to Zen"), folders, essentials, create/rename space, layout. Each repeats 3→9 on the test account first. | | |

Never: the owner's real account before step 9; any write on the Xiaomi or POCO's real Koan with
`writeBackEnabled` on before step 9.

---

## 5. Local-first model

Goal: Koan is useful with no account (create spaces, pins, folders, essentials on the phone), and a
later link to Zen neither duplicates nor clobbers desktop spaces.

### 5.1 Where the current schema stands (Room v8)

- One phone-only space, `LocalSpace` (`uuid = "koan-local"`, "Phone"). No way to create a space,
  folder or pin locally; phone essentials exist per space (`addToEssentials`, a LOCAL copy).
- `SpaceEntity.zenOrigin` marks Zen spaces; `ZenDiff.between` **deletes every space not in the
  pull**, including phone-only ones (by design today: phone tabs move into the first Zen space).
- `TabEntity.koanTabId` is the PK (Zen rows `zen:<tabId>`, essentials `zen:<space>:<tabId>`),
  `zenTabId`, `origin ZEN|LOCAL`, `closed`, `dirty`, `zenOrder`. Folders and splits carry Zen ids
  directly. No copy of the server cleartext is kept: Room is a projection.

### 5.2 Proposed changes (high level)

1. **Mint Zen-format ids at creation**, even offline: spaces `{uuid}`, tabs and folders
   `<ms>-<uuid>`. A local item can later be uploaded under the same id; no remapping table.
2. `SpaceEntity`: replace `zenOrigin` by `syncState` = `LOCAL_ONLY | LINKED | PENDING_UPLOAD`, add
   `themeJson` (the space's theme as received, so it can round-trip) and `createdAt`. `ZenDiff`
   only deletes `LINKED` spaces missing from the pull; `LOCAL_ONLY` spaces stay.
3. `TabEntity`: `zenTabId` set at creation for pins/essentials (`origin = LOCAL`, `syncState
   LOCAL_ONLY`); keep `koanTabId` as PK (BrowserStore ties to it). Phone essentials become global
   (no `spaceUuid` meaning) to match Zen, or stay per space as a phone-only feature (owner choice).
4. `FolderEntity`: `syncState` + `createdAt`.
5. New `zen_records` (mirror): `id, kind, cleartextJson, serverModified, collectionModified`.
   The base for every write (plan §1.2) and for three-way checks; written on every pull.
6. New `space_intents` (outbox): `id, type (REORDER, MOVE, PIN, CLOSE, CREATE_SPACE, RENAME, …),
   targetId, payloadJson, seenJson (what the phone saw), createdAt, attempts, state`. 7-day expiry,
   20 per run (plan §4).
7. All migrations additive (new columns with defaults, new tables), so going back is a no-op for
   data.

### 5.3 Linking local spaces after sign-in (first-sync merge)

- **Default: nothing is uploaded.** After the first pull, Zen spaces appear next to the phone's
  `LOCAL_ONLY` spaces (marked "on this phone"). Koan never matches by name on its own.
- Per local space, the owner chooses:
  - **Upload to Zen**: `CREATE_SPACE` (same uuid) + its pins as `ADD_PIN`, in small runs (space
    first, read back, then ≤ 5 pins per run).
  - **Merge into a desktop space** (suggested when names match, case-insensitive; confirmed by the
    owner): local pins move to that space; a pin whose normalized url already exists there is
    linked to the desktop's tab id (local row dropped, phone state kept); the rest are queued as
    `ADD_PIN`. Folders with the same name in the target: merged the same way, else created.
  - **Keep on the phone**: stays `LOCAL_ONLY`, never sent.
- Conflict policy after linking: the desktop wins on any field it changed since the phone's
  `seenJson`; phone intents are replayed field by field on the fresh record (plan §4 table).
  Never resurrect a record the desktop deleted.
- Sign-out or another account: `LINKED` rows dropped (as today), `LOCAL_ONLY` kept; `PENDING_UPLOAD`
  intents dropped and their rows go back to `LOCAL_ONLY`.
- Server wipe / new `syncID`: all `LINKED` become read-only until a full fresh pull; intents dropped;
  never "re-upload what the phone has".

---

## 6. Open questions for the owner

1. **Remote stop:** a GitHub kill-switch file (new network call, in `PRIVACY.md`) or only token
   revocation from the Mozilla account page?
2. **Zen version:** which Zen version runs on the desktop (and the koan-test profile)? The source
   read is `dev` at `5037f28`; release may differ. Is normal-tab sync on there?
3. **Scope after v1:** in what order do you want "Add to Zen", folders, essentials, space create /
   rename / reorder? Space and folder deletion at all?
4. **Essentials:** Zen's are global (per container); Koan's phone essentials are per space. Align
   with Zen, or keep per space as a phone-only extra?
5. **Local spaces without account:** do you want space/folder/pin creation on the phone before
   two-way sync exists (sections 5.1-5.2 without the upload part)?
6. **Merge suggestion:** OK to *suggest* merging same-named spaces at first sign-in (always
   confirmed), or never suggest?
7. **Rate:** how fresh must writes be? Writing right after a pull (every 15 min foreground) or on
   each action (more network, smaller conflict window)?
8. **Test account readiness:** is the test Mozilla account and "koan-test" Zen profile created
   (plan §9.3), and may Claude drive the staging build on the POCO signed in to it?
