# Firefox add-ons in Koan: research for issue #4

Research only, no code changed. Read on branch `nightly`.
AC / GeckoView version: 160 (`gradle/libs.versions.toml`). The API facts below come from the 160
jars in the Gradle cache (`javap`), from maven.mozilla.org and from a few public AMO API calls.

## 1. What Koan does today

- `app/src/main/java/dev/nerzouille/koan/engine/UBlock.kt` handles uBlock Origin, the only add-on:
  - `engine.installWebExtension(AMO latest.xpi URL, InstallationMethod.MANAGER)` runs once, on the
    first start. The flag `Settings.ublockOffered` keeps removing it from looking like a bug.
  - `approvePrompts()` watches `store.state.webExtensionPromptRequest`. It answers
    `AfterInstallation.Permissions.Required` with "granted + private" and consumes
    `PostInstallation`, **only when the extension id is uBlock's**. Prompts from any other add-on
    are left unanswered (see risk R1).
  - `allowInPrivate()` calls `engine.setAllowedInPrivateBrowsing(ext, true)`.
  - `setEnabled()` calls `enable/disableWebExtension(EnableSource.USER)`.
  - `countBlocked()` reads the badge text of `browserAction`, for the "blocked this week" figure.
- `engine/Components.kt:277-283`: `WebExtensionSupport.initialize(engine, store, openPopupInTab = false)`
  runs, then `ublock.start()`. Popups therefore end up as `store.extensions[id].popupSession`.
- `ui/menu/UBlockPage.kt`: shows the popup session in a `GeckoEngineView` inside the ⋯ menu sheet
  (fixed height `SheetTokens.UBlockPanelHeight`). This is already the pattern for an add-on
  popup and can be generalised.
- Settings: one row (`ui/settings/SettingsScreen.kt:245-251`), Install / toggle + weekly count.
- Built-in extensions (`app/src/main/assets/extensions`, `PageBridge.kt`) use
  `BuiltInWebExtensionController`. They are separate and must stay hidden from any add-on list
  (`WebExtension.isBuiltIn()`).
- `docs/PRIVACY.md:78` lists `addons.mozilla.org` only for the uBlock install.
  `docs/ROADMAP.md:128` lists issue #4 as "a big job".
- **Finding: Koan never updates uBlock.** `grep updateWebExtension` finds nothing in
  `app/src/main/java`. GeckoView's design doc says "Gecko will not update any extension […]
  without the embedder's input" (https://source.firefox.dev/docs/mobile/android/geckoview/design/managing-extensions.html).
  uBlock refreshes its filter lists on its own, but its code probably stays at the version from
  the first install. To verify on the phone: compare `metadata.version` with AMO. Whatever option
  is chosen, the update step below fixes this.

## 2. The APIs available (AC 160, already on the classpath)

Through `engine` (`concept-engine` `WebExtensionRuntime`, all already used or available):

| Need | API |
|---|---|
| Install from a URL | `installWebExtension(url, InstallationMethod.MANAGER / FROM_FILE / RTAMO, onSuccess, onError)` → `CancellableOperation` |
| List | `listInstalledWebExtensions(...)`, or `WebExtensionSupport.installedExtensions` plus `store.state.extensions` (reactive) |
| Enable / disable | `enableWebExtension` / `disableWebExtension(ext, EnableSource.USER)` |
| Remove | `uninstallWebExtension(ext, onSuccess, onError)` |
| Update | `updateWebExtension(ext, onSuccess(updated or null), onError)`: checks the manifest `update_url` (AMO's when none) |
| Private tabs | `setAllowedInPrivateBrowsing(ext, allowed)` + `WebExtensionSupport.markExtensionAsUpdated` |
| Optional permissions | `addOptionalPermissions` / `removeOptionalPermissions(id, perms, origins, dataCollection)` |
| Metadata | `ext.getMetadata()`: name, description, version, developerName, homepageUrl, **optionsPageUrl**, **openOptionsPageInTab**, requiredPermissions / Origins / DataCollectionPermissions, optional + granted, disabledFlags, incognito, detailUrl, reviewUrl, averageRating. `ext.loadIcon(size)` gives the icon from the local package (no network). |

Prompts. AC's `GeckoEngine` implements GeckoView's `WebExtensionController.PromptDelegate`
(`onInstallPromptRequest`, `onUpdatePrompt`, `onOptionalPrompt`) and `AddonManagerDelegate`
(`onInstalled`, `onInstallationFailed`, `onEnabled`, `onReady`…). `WebExtensionSupport` turns them
into `store.state.webExtensionPromptRequest`:

- `AfterInstallation.Permissions.Required(extension, permissions, origins, dataCollectionPermissions, onConfirm(PermissionPromptResponse(isPermissionsGranted, isPrivateModeGranted, …)))`
- `AfterInstallation.Permissions.Optional(…, onConfirm(Boolean))`: an add-on calling `permissions.request()`
- `AfterInstallation.PostInstallation(extension)`: the "added" confirmation
- `BeforeInstallation.InstallationFailed(extension?, WebExtensionInstallException)`: blocklisted, not signed, incompatible, network…
- `InstallationRequested(url, name, iconUrl, method)`: exists in browser-state. It is unclear what dispatches it in 160 (to verify).

Update permission prompts (`onUpdatePermissionRequest`) do **not** go through the store. They go
through the `onUpdatePermissionRequest` lambda of `WebExtensionSupport.initialize(...)`, which
Koan doesn't pass today. That optional parameter is the place to show a card. The same
`initialize` also takes `onNewTabOverride`, `onCloseTabOverride`, `onSelectTabOverride` and
`onExtensionsLoaded`.

Popups and pages:
- Browser action and page action popups: with `openPopupInTab = false`, a tap on
  `browserAction.onClick` fills `store.extensions[id].popupSession`. Koan shows it the same way as
  uBlock.
- Options page: `metadata.optionsPageUrl`. It is known after `onReady`. Fenix opens it in its own
  screen through an `EngineView` and a session it creates. Koan can do the same with
  `engine.createSession()` + `loadUrl(optionsPageUrl)` in a `GeckoEngineView`, in a Settings page.
  When `openOptionsPageInTab` is true, open it in a tab instead. The class
  `support-webextensions/WebExtensionOptionsPageObserver` already exists for `runtime.openOptionsPage()`.
- Tabs opened by add-ons (`tabs.create`, an options page in a tab, uBlock's dashboard): by default
  `WebExtensionSupport` adds a store tab that **has no Room row**. Whether Koan's `TabManager` shows
  it as a card is to verify (see R4).
- Extension process: `ExtensionsProcessDisabledPromptObserver` (support-webextensions) handles
  the case where Gecko stops starting the extension process after repeated crashes. Koan should
  show a small "Add-ons stopped, restart them?" card.

AMO's public API v5 (https://mozilla.github.io/addons-server/topics/api/addons.html; the doc says
it is "not frozen", so check the fields with real calls). Checked on 2026-12-09:
- `GET https://addons.mozilla.org/api/v5/addons/search/?app=android&type=extension&q=…&lang=en-US&page_size=…`
  - Each result has `guid`, `name`, `summary`, `icon_url` (`addons.mozilla.org/user-media/...`),
    `current_version.file.url` (a direct `.xpi`), `current_version.file.permissions`,
    `promoted[].category` / `apps`, `average_daily_users`, `ratings`.
  - Counts today: 27,151 extensions with `app=android`; 37 with `promoted=recommended`.
- `GET /api/v5/addons/addon/{guid|slug|id}/` for one add-on.

## 3. The three options

### (A) AC `feature-addons`

Not a dependency today. It is absent from `gradle/libs.versions.toml` and `app/build.gradle.kts`,
and `docs/ARCHITECTURE.md:136` lists the AC modules in use. **Adding it needs the owner's approval.**

What it brings (from the 160 POM and jar,
https://maven.mozilla.org/maven2/org/mozilla/components/feature-addons/160.0/):
- `AddonManager`: merges installed extensions with the AMO list, and wraps
  install / uninstall / enable / private.
- `amo.AMOAddonsProvider(context, fetchClient, serverURL, collectionUser, collectionName, sort, …)`:
  - It reads **one AMO collection** from `https://services.addons.mozilla.org`. Fenix and Iceraven
    point it at a curated collection; Iceraven lets the user choose the collection.
  - It has **no free-text search**, and keeps a JSON disk cache + icon cache.
- `update.DefaultAddonUpdater`: a periodic WorkManager job, its own Room DB (`UpdateAttemptsDatabase`)
  and notifications for update permission prompts.
- `migration.SupportedAddonsChecker`: another WorkManager job.
- UI: `AddonsManagerAdapter` (RecyclerView), `PermissionsDialogFragment`,
  `AddonInstallationDialogFragment` (AppCompat / Material View dialogs, viewbinding). None of it
  fits Koan's Compose look; Koan would only use the non-UI classes.
- Transitive dependencies new to Koan:
  - `concept-fetch`, plus a `Client` implementation to add yourself (`lib-fetch-httpurlconnection`
    or okhttp);
  - `concept-menu`, `ui-widgets`, `ui-colors`, `ui-icons`;
  - `androidx.work:work-runtime`, `appcompat`, `cardview`, `recyclerview`, Google `material`,
    `viewbinding`. Some may already come with `feature-downloads`; check with
    `./gradlew :app:dependencies`.

| | |
|---|---|
| Work | ~4–6 days. Less list logic, but its Fragment UI must be rewritten in Compose anyway, and wiring `GlobalAddonDependencyProvider`, WorkManager and notifications takes time |
| Files | `engine/Addons.kt` (builds `AddonManager`, `AMOAddonsProvider`, `DefaultAddonUpdater`), the Compose pages in (B), and dependency lines in `libs.versions.toml` / `build.gradle.kts` |
| Screens | Same as B, but "Discover" is a fixed curated list, not a search |
| Network | `services.addons.mozilla.org` (collection JSON, about once a day by cache age), AMO icons, `.xpi` downloads, update checks from a background job (can run while Koan is closed) |
| Risks | Larger APK and more moving parts; WorkManager jobs; AC can reshape the module (it has changed many times: provider renamed, collections → v5); the dependency would follow every AC bump that Dependabot already handles together; a View-dialog look unless rewritten |

### (B) GeckoView / AC engine API + a small AMO search of our own

Everything is already on the classpath (`concept-engine`, `support-webextensions`, `browser-state`).
AMO is called with `KoanHttp` (`engine/KoanHttp.kt`) + `org.json`. **No new dependency.**

| | |
|---|---|
| Work | ~4–5 days in total; phase 1 (manager, no search) ~2–3 days |
| Files to add | see the step plan below (about 8 small files, plus `AmoSearchTest` with a fake JSON fixture) |
| Screens | Settings › Add-ons (list), detail, options, search, permission card, popup page (§4) |
| Network | `addons.mozilla.org/api/v5/addons/search/` (the **search text goes to Mozilla**, only when you search), icons from `addons.mozilla.org/user-media/…` (only on the search page), `.xpi` downloads, update checks (see §5) |
| Risks | We handle what AC would (update scheduling, prompt queue); the AMO API "can change without warning" (it is small to fix: one parser, one test) |

### (C) Install by link only

You open `addons.mozilla.org` in a normal tab (a row "Find add-ons" opens
`https://addons.mozilla.org/android/`) and tap **Add to Firefox**. Gecko handles the `.xpi`
install. AMO uses the `mozAddonManager` web API when it is there (enabled unconditionally in
Fenix since Firefox 120: https://bugzilla.mozilla.org/show_bug.cgi?id=1847172); otherwise it is a
plain `.xpi` link. Either way the install ends in the same `PromptDelegate` →
`Permissions.Required` in the store. Koan still needs the manager (list, toggles, options, remove,
updates). Only search and discovery are left out.

**To verify first on the phone (spike, ~30 min):**
- In Koan, AMO page → Add to Firefox: does the prompt reach the store, or does it become a
  download through `feature-downloads`? Bug 1952390 shows that AMO installs on Android break when
  `mozAddonManager` is blocked
  (https://bugzilla.mozilla.org/show_bug.cgi?id=1952390), so `privacy.resistFingerprinting` must
  stay off in normal tabs (`privacy/PrivacyEngine.kt`).
- Fallback: catch a download whose MIME type is `application/x-xpinstall` (or `.xpi` from
  `addons.mozilla.org`) in the download path and call `installWebExtension(url, MANAGER)` instead.

| | |
|---|---|
| Work | ~1 day on top of the manager core: the spike, the AMO row, maybe the xpi fallback. In total ~2–3 days |
| Network | Nothing new from Koan itself: AMO is a page you browse. Downloads and update checks only |
| Risks | AMO's mobile site is a web page (fine, but not Koan's look); install trigger behaviour can change with Gecko or AMO versions; an install from any site (not only AMO) also reaches the prompt, but Gecko accepts only Mozilla-signed add-ons |

## 4. Screens (Koan's look)

Settings pages already have a frame (`SettingsPage` sealed interface, `SettingsRow`, `RowAction`,
`KoanToggle`, `SheetGroup`); the menu has sheet pages (`MenuPage`, `SheetHeader`, `SheetRow`).

1. **Settings › Add-ons** (replaces the uBlock row; uBlock keeps its "blocked this week" subtitle):
   - one row per add-on: icon from `ext.loadIcon(…)` (local, no fetch), name, subtitle =
     version · "Off" / "Update ready", toggle;
   - "Find add-ons" (B: in-app search; C: opens AMO in a tab);
   - "Check for updates" with the last check time.
2. **Add-on detail** (push):
   - on/off;
   - **Run in private tabs** toggle;
   - **Settings** row when `optionsPageUrl` exists;
   - Permissions (read-only list, plus optional permissions you can revoke);
   - "Open on addons.mozilla.org" (`detailUrl`, in a tab);
   - **Remove** (red, confirm card, as for passwords).
3. **Add-on settings**: the options page in a `GeckoEngineView`, full height, with a Settings
   header. Same code as `UBlockPage`, with its own session; close the session on back.
4. **Permission card** (prompt card, like the other cards in `ui/menu`):
   - "Add *Name*?" and the human-readable permissions. A permission → label map is needed (Fenix
     has one in `feature-addons` strings); keep it short: "Read and change data on all sites",
     "Access browser tabs", "Store data"…;
   - a checkbox "Allow in private tabs" (off by default) → `isPrivateModeGranted`;
   - Add / Cancel.
   - Same card for update prompts (new permissions) and `permissions.request()`.
5. **Install failed card / toast**: from `InstallationFailed`, a readable reason (blocklisted,
   not compatible, corrupt, network).
6. **⋯ menu**: generalise the uBlock card into an "Add-ons" group, one row per enabled add-on with
   a browser action (title + badge), tap → its popup in a sheet page (`AddonPopupPage`, from
   `UBlockPage`). Keep uBlock's card as it is (owner's design 7k/7l).
7. (B only) **Search page**: a search field, then rows of icon, name, summary and users. The
   "Recommended" badge comes from `promoted`. Tap → Add → install from
   `current_version.file.url` → permission card. With an empty query, show
   `promoted=recommended&app=android` (37 add-ons).

## 5. Updates

- GeckoView never updates by itself. Proposal, without WorkManager:
  - at most once a day, on start (after `WebExtensionSupport.awaitInitialization()`), call
    `updateWebExtension` for each non-built-in add-on;
  - also from the "Check for updates" button;
  - store the time in DataStore.
- An update that asks for new permissions goes to the `onUpdatePermissionRequest` lambda → the
  card. Until it is answered, the old version keeps running.
- Network: AMO-signed add-ons check through their `update_url`. For AMO-hosted ones this is
  Mozilla's version-check service (`versioncheck.addons.mozilla.org`, to confirm by watching the
  request), then the `.xpi` download. As with desktop Firefox, the request carries the add-on
  id, version and app version.

## 6. Risks (all options)

- **R1: prompts for other add-ons go unanswered today.** `UBlock.approvePrompts` returns for
  other ids without answering or consuming. An install started from an AMO page in a Koan tab
  probably waits forever, and the request sits in the store. To verify in the spike; whatever is
  built must own all prompts in one place.
- **R2: add-ons not made for Android.** Prefer `app=android` in search. A desktop-only add-on
  installed through a link may load but break (sidebar, `menus`, `devtools`, `windows` APIs are
  missing or partial in GeckoView). Show "Not marked for Android" when AMO says so (B), and keep
  Remove easy.
- **R3: background pages and memory.** Every add-on runs in the shared extension process
  (background page or MV3 event page). On the POCO that is RAM next to `maxLive` tabs
  (`DeviceProfile`). Suggest a soft limit and a note: "each add-on uses memory". Handle the
  "extension process disabled" case.
- **R4: tabs opened by add-ons.** Options in a tab, uBlock's dashboard, `tabs.create`: they get
  a store tab without a Room row. Either pass `onNewTabOverride` to `WebExtensionSupport.initialize`
  and route through `TabManager` (cards in the current space), or show them in a sheet. Today's
  behaviour needs checking: it may be a hidden tab.
- **R5: popups need a session and a view.** That works (uBlock proves it). Popups that open
  other popups or need a full height may fit badly in a fixed-height sheet. Give the popup page
  a taller detent.
- **R6: private mode.**
  - New add-ons are **off in private tabs** by default; the toggle and the prompt checkbox
    decide.
  - Private tabs share the engine, so an add-on allowed in private sees private pages.
  - `isInPrivateBrowsing` / `onNewTab(..., private)`: tabs opened from a private context must go
    to the private `TabManager`.
  - Optional: the private address-bar autofill leak already noted in memory is unrelated, but
    test add-ons with autofill there too.
- **R7: process death / restore.** Add-ons persist in Gecko's profile; the store list is rebuilt
  by `WebExtensionSupport` on start. Test install → kill → restore.
- **R8: privacy promise.** Every add-on can make its own requests (like uBlock's filter lists).
  `PRIVACY.md` should say so in general, not per add-on.
- **R9: security.** Gecko accepts only Mozilla-signed `.xpi` (release GeckoView). No unsigned or
  file install unless the owner wants `FROM_FILE` (not proposed).

## 7. Recommendation: B, built in two phases (C first)

Phase 1 is the manager + install by link (C). Phase 2 adds the in-app AMO search. No new
dependency, Compose all the way, network calls only when the owner acts (plus one update check
a day). AC `feature-addons` mostly saves the list and updater logic. It pulls a View UI stack and
WorkManager that Koan doesn't want, and gives only a curated list, not a search.

### Step plan (one branch from `dev`, e.g. `addons`)

1. **Spike (no commit):**
   - install a test add-on from an AMO page in a Koan dev build;
   - confirm R1 (hang) and the `.xpi` path (prompt vs download);
   - check uBlock's installed version vs AMO (update finding).
2. **`engine/Addons.kt`:**
   - a `StateFlow<List<AddonUi>>` built from `store.state.extensions` +
     `WebExtensionSupport.installedExtensions`, filtered to `!isBuiltIn()`;
   - `install(url)`, `remove`, `setEnabled`, `setPrivate`, `update(all)`, `loadIcon`.
   - Wired in `Components.startExtensions`.
3. **`engine/AddonPrompts.kt`:**
   - one collector for `webExtensionPromptRequest` that exposes it to the UI as
     `components.addonPrompt`;
   - auto-approves only uBlock's first install, moved from `UBlock.approvePrompts`;
   - also the `onUpdatePermissionRequest` lambda and the process-disabled observer.
   - `UBlock.kt` keeps install-once, private and counter.
4. **UI phase 1:**
   - `ui/settings/AddonsPage.kt` (list + "Find add-ons" → AMO in a tab),
     `AddonDetailPage.kt`, `AddonOptionsPage.kt`;
   - `ui/menu/AddonPermissionCard.kt`, `AddonPopupPage.kt` (from `UBlockPage`);
   - a menu group for add-ons with actions;
   - add `SettingsPage.Addons` / `Addon(id)` / `AddonOptions(id)`.
5. **Updates:** a daily check on start + a button (`Settings.kt`: `addonsCheckedAt`).
6. **Tabs from add-ons (R4):** `onNewTabOverride` → `TabManager` (normal or private).
7. **Phone check:**
   - install / prompt / private toggle / options / popup / remove / update on the POCO;
   - process death; R8 release build once at the end.
8. **Docs:**
   - `PRIVACY.md`: AMO row reworded to cover installs and update checks; a line that add-ons
     make their own requests;
   - `ARCHITECTURE.md` (engine section + modules), `FEATURES.md` (§10 becomes "Add-ons"),
     `ROADMAP.md`, `HANDOFF.md`.
9. **Phase 2 (separate branch, after the owner uses phase 1):**
   - `engine/AmoSearch.kt` (`KoanHttp` + `org.json`, v5 search, `app=android`, capped reads) +
     `AmoSearchTest` (fake JSON, `example` add-ons);
   - `ui/settings/AddonSearchPage.kt`;
   - `PRIVACY.md` row: "what you type in the add-on search, sent to addons.mozilla.org".

Estimate: phase 1 ~2–3 days, phase 2 ~1.5 days.

## 8. Open questions for the owner

1. Phase 1 only (find add-ons on AMO's own page), or the in-app search too? The search sends
   your search text to Mozilla.
2. OK with a daily update check on start (it also fixes uBlock never updating), or a manual button only?
3. New add-ons in private tabs: off by default with a checkbox in the prompt (Firefox's way), or
   ask each time?
4. Where do add-on popups live: the ⋯ menu (one row per add-on, like uBlock), the address bar,
   or both? Which add-ons do you plan to use? That helps test real popups and options pages.
5. Options pages: a Settings page inside Koan (proposed), or simply a tab?
6. Allow add-ons not marked for Android (with a warning), or hide them?
7. Keep uBlock special (auto-install on first start, menu card, weekly count), or make it a normal
   add-on in the list with only its counter kept? (Proposed: keep it special.)
8. If (A) is still wanted: approve `feature-addons` + a fetch client + WorkManager as dependencies?

## Sources

- Koan: `engine/UBlock.kt`, `engine/Components.kt:272-283`, `ui/menu/UBlockPage.kt`,
  `ui/settings/SettingsScreen.kt:245-251`, `engine/TabManager.kt`, `docs/PRIVACY.md:78,103`,
  `docs/ARCHITECTURE.md:136-156`, `docs/ROADMAP.md:128`, `gradle/libs.versions.toml:14-67`,
  `app/build.gradle.kts:286-302`.
- AC 160 jars (`javap`): `concept-engine` `WebExtensionRuntime`, `WebExtensionDelegate`,
  `WebExtension`, `Metadata`; `browser-state` `WebExtensionPromptRequest`; `browser-engine-gecko`
  `GeckoEngine` prompt and addon-manager delegates; `support-webextensions` `WebExtensionSupport`.
- feature-addons 160 POM and AAR: https://maven.mozilla.org/maven2/org/mozilla/components/feature-addons/160.0/
- GeckoView `WebExtensionController`: https://mozilla.github.io/geckoview/javadoc/mozilla-central/org/mozilla/geckoview/WebExtensionController.html
- GeckoView extension management design: https://source.firefox.dev/docs/mobile/android/geckoview/design/managing-extensions.html
- AMO API v5: https://mozilla.github.io/addons-server/topics/api/addons.html
- mozAddonManager on Fenix: https://bugzilla.mozilla.org/show_bug.cgi?id=1847172 ;
  AMO installs breaking without it: https://bugzilla.mozilla.org/show_bug.cgi?id=1952390
- Iceraven (Fenix fork with a user-chosen AMO collection): https://github.com/fork-maintainers/iceraven-browser
