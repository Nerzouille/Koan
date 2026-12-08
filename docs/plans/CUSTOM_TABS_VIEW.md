# A light Custom Tabs view for Koan: research and design

Status: research only, no code changed.
(branch `night/01-private-back`), android-components / GeckoView 160. Date: 2026-12-09.
Items marked **(verify)** come from memory or a partial read of upstream code and should be checked
against the 160 sources before building.

---

## 1. What Koan does today

**Provider side.** `app/src/main/AndroidManifest.xml` (lines ~307–314) declares
`.engine.KoanCustomTabsService`, exported, with the intent filter
`android.support.customtabs.action.CustomTabsService`. The service
(`app/src/main/java/dev/nerzouille/koan/engine/KoanCustomTabsService.kt`) extends androidx
`CustomTabsService` and is a stub: `warmup`/`newSession`/`mayLaunchUrl` return `true` and do
nothing; `postMessage`, `requestPostMessageChannel`, `validateRelationship`, `updateVisuals`,
`receiveFile` all refuse. It exists only so that apps that look for a Custom Tabs provider find Koan.

**Intent side.** There is no separate Custom Tab activity. A CCT launch is a `VIEW` intent with the
`android.support.customtabs.extra.SESSION` extra. It lands on `MainActivity` (`launchMode="singleTask"`,
one VIEW filter: `DEFAULT`+`BROWSABLE`, schemes http/https, **no mimeType, no `APP_BROWSER` category**).
`MainActivity.handleIntent` (≈ lines 262–305) says so explicitly: "Custom Tabs links too: a VIEW with
a session extra, opened like any other link." Every CCT extra (toolbar colour, action button, menu
items, share state, close icon, exit animations, partial height) is ignored.

**Flow after that** (`ui/root/IntentEffects.kt`, `ui/KoanRoot.kt`, `engine/TabManager.kt`):
1. `Components.incoming` gets `Incoming(url, Kind.Url, referrer = <calling package from Activity.referrer>)`.
2. `IntentEffects` leaves Private, closes overlays, calls `openNewTab(url, select = true, fromApp = Opener.App(referrer, url))`.
3. `TabManager.openNew` inserts a **real Room tab in the current space** (`dao.insertInStack`) and
   remembers it as the "from app" tab (`fromApp`, `fromAppSource`).
4. The **landing guard** (`root.landing`, `IntentEffects.kt` `LaunchedEffect(root.landing)`,
   5 s timeout) keeps the overview from showing until that tab is current, then closes the overview.
5. Back on that tab's first page (`KoanRoot.kt` ≈ line 781, `opener is Opener.App`) closes the tab
   (`closeForUndo`) and calls `Activity.returnToApp(opener)` (`engine/ReturnToApp.kt`): it launches
   the referrer's launcher intent (unless the referrer only relayed the link as the verified handler
   of the link's site) and `moveTaskToBack(true)`.

Documented in `docs/FEATURES.md` §"As the default browser" (≈ line 755: "So do links apps open
'in the app' (Custom Tabs, as in Discord or GitHub), and Back returns to the app") and §Back
(≈ line 268), and `docs/ARCHITECTURE.md` §"Links from and to other apps" (≈ line 316).

**Consequences today**
- Every link an app opens "in the app" becomes a card in a Zen space (it is local-only, but it
  clutters the stack until Back closes it; if the owner leaves via Home instead, it stays).
- Koan's task comes to the front (singleTask), so the caller's own task is left behind; Recents
  shows Koan, not "the app with a browser on top". `ReturnToApp` is the workaround.
- Already prepared: `engine/ErrorWatch.kt` (lines 70, 126) and `engine/ErrorTabs.kt` (line 47)
  already iterate `state.tabs + state.customTabs`. `TabManager.mine()` only reads `state.tabs`, so a
  `CustomTabSessionState` in the store would **not** show up in any space. That is the hook we need.

**Dependencies today** (`gradle/libs.versions.toml`, `app/build.gradle.kts`):
`androidx.browser:browser 1.10.0` (for the service), `browser-state`, `feature-session`,
`feature-tabs`, `concept-engine`, `browser-engine-gecko` … **`feature-customtabs` is NOT listed.**
Useful facts:
- `CustomTabConfig`, `CustomTabSessionState`, `CustomTabListAction` live in **browser-state**
  (already a dependency). Fields of `CustomTabConfig`: `colorScheme`, `colorSchemes`
  (`ColorSchemeParams`: toolbar / secondary toolbar / nav bar colours), `closeButtonIcon`,
  `enableUrlbarHiding`, `actionButtonConfig` (description, icon bitmap, PendingIntent, id, tint),
  `showCloseButton`, `showShareMenuItem`, `menuItems` (name + PendingIntent), `exitAnimations`,
  `titleVisible`, `sessionToken`, `externalAppType`. Source:
  https://github.com/mozilla-firefox/firefox/blob/main/mobile/android/android-components/components/browser/state/src/main/java/mozilla/components/browser/state/state/CustomTabConfig.kt
- `CustomTabsUseCases` (Add / Remove / **Migrate**) live in **feature-tabs** (already a
  dependency). `MigrateCustomTabUseCase(id, select)` dispatches
  `CustomTabListAction.TurnCustomTabIntoNormalTabAction` (+ `SelectTabAction`): the same engine
  session, with its history and scroll, becomes a normal tab. Source:
  https://github.com/mozilla-firefox/firefox/blob/main/mobile/android/android-components/components/feature/tabs/src/main/java/mozilla/components/feature/tabs/CustomTabsUseCases.kt

---

## 2. What android-components `feature-customtabs` gives (and what Fenix does)

Directory: https://github.com/mozilla-firefox/firefox/tree/main/mobile/android/android-components/components/feature/customtabs/src/main/java/mozilla/components/feature/customtabs

| Piece | What it does | Useful for Koan? |
|---|---|---|
| `CustomTabIntentProcessor(addCustomTabUseCase, resources, isPrivate, desktopMode)` | matches `ACTION_VIEW` + `isCustomTabIntent`, builds a `CustomTabConfig` from the extras, calls `AddCustomTabUseCase` (source = `External.CustomTab(callerPackage)`, `Browser.EXTRA_HEADERS` honoured), writes the new tab id into the intent | yes, the core |
| `CustomTabConfigHelper` (`createCustomTabConfigFromIntent`, `isCustomTabIntent`) | parses every CCT extra into `CustomTabConfig` | yes |
| `AbstractCustomTabsService` | needs `engine` + `customTabsServiceStore`; `warmup` → `engine.warmUp()`; `newSession` records the caller's package (via `Binder.getCallingUid()`); `mayLaunchUrl` → `engine.speculativeConnect(url)` (≤ 50 extra URLs); `validateRelationship` via Digital Asset Links when a `RelationChecker` is given; `postMessage` / `requestPostMessageChannel` refused; `updateVisuals` / `receiveFile` false | yes (replaces the stub) |
| `CustomTabsServiceStore` (`store/`) | per-session state: creator package, relationships | for the caller's name |
| `CustomTabsToolbarFeature(store, toolbar: BrowserToolbar, sessionId, useCases, menuBuilder, …, closeListener)` | colours toolbar/status/nav bar, close button, action button, share, custom menu items, title observer, back = remove + close | **no**: it requires the View-based `BrowserToolbar` (browser-toolbar). Koan's dock is Compose. |
| `CustomTabWindowFeature` | `window.open` / `target=_blank` from a custom tab opens another custom tab | maybe (Koan has its own `WindowFeature` use) |
| `menu/`, `verify/` | BrowserMenu items, Digital Asset Links verifier | no / later |

`build.gradle` of feature-customtabs pulls `browser-menu` (api), `browser-toolbar`, `feature-intent`,
`service-digitalassetlinks`, `ui-icons`, `concept-menu`, `concept-fetch`, … Source:
https://github.com/mozilla-firefox/firefox/blob/main/mobile/android/android-components/components/feature/customtabs/build.gradle
R8 would strip most of it, but it is a sizeable dependency for three small classes.

**Fenix** (`mobile/android/fenix/app/src/main/AndroidManifest.xml` and
`mobile/android/fenix/app/src/main/java/org/mozilla/fenix/customtabs/`):
- `IntentReceiverActivity` (exported, the VIEW filters) runs the intent processors; a CCT intent
  is turned into a custom tab in the store and re-sent to **`ExternalAppBrowserActivity`**:
  `exported="false"`, `taskAffinity=""`, `persistableMode="persistNever"`,
  `autoRemoveFromRecents="false"`, `resizeableActivity="true"`, `supportsPictureInPicture="true"`,
  `windowSoftInputMode="adjustResize|stateAlwaysHidden"`. It is started without NEW_TASK, so it
  lives in the **caller's task**.
- `.customtabs.CustomTabsService` (exported, same intent filter as Koan's) extends
  `AbstractCustomTabsService`.
- Fenix's VIEW filter for http/https **also lists mimeTypes** `text/html`, `text/plain`,
  `application/xhtml+xml` (Koan's doesn't: see §6).
- "Open in Firefox" in the custom tab menu = `MigrateCustomTabUseCase` + start `HomeActivity`
  with "open to browser", then finish the custom tab activity **(verify exact class names:
  `CustomTabsIntegration`, `OpenInFenixIntegration`)**.
- No partial Custom Tabs (bottom-sheet height) support found in Firefox/Fenix; the nearest open bug
  is about the secondary toolbar: https://bugzilla.mozilla.org/show_bug.cgi?id=1810162 (verify).
  Chrome's doc: https://developer.chrome.com/docs/android/custom-tabs/guide-partial-custom-tabs
  (the height is ignored when the browser doesn't support it; the caller must have a bound session).

---

## 3. Proposed UX

### 3.1 The screen

A full-screen page (GeckoView) with **one bottom dock**, same surface and geometry as the page
view's dock (`docs/DESIGN_SYSTEM.md` §3.A): `KoanPalette.Dock` fill, `DockShadow` upward shadow
(28dp), address row 68dp + 6dp bottom margin (+ nav inset), 6dp row padding, 2dp gaps, 48dp
buttons with 24dp glyphs in `Icon`, 50dp pill in `BarField`, page load line on the dock's top edge
(brand gradient, same timing). Hide on scroll uses the same `DockState` behaviour (honour the app's
`enableUrlbarHiding`, default on like Koan).

What makes it read as "light", not a Koan tab:
- **No tab counter, no space colour, no switcher row, no swipe-up overview.**
- The pill shows host + a small "from *App*" second line (12sp `TextSecondary`; app label from
  `CustomTabsServiceStore` creator package or `Activity.referrer`), or the page title when the
  app asked `titleVisible`.
- A close glyph (×) instead of Back on the left.

### 3.2 Bar layout (left → right, inside the 68dp row)

```
[ × ]  [  example.com · from App            ]  [ app action | Share ]  [ ⋯ ]
 48dp   pill, weight(1f), 50dp, 17sp Medium       48dp                    48dp
```
- **×** Close: finishes the view; you are back in the app (no Undo toast: nothing was saved).
  Uses the app's `closeButtonIcon` only if we decide to honour it (open question 4); default Koan's X.
- **Pill** tap: a small address sheet (full URL, **Copy link**, **Open in Koan**), no editing
  (a light view doesn't navigate by typing; typing means "I want Koan": that's Open in Koan).
  Long press: copy link + `LONG_PRESS` haptic + toast "Link copied".
- **Third slot**: the app's **action button** (its bitmap, tinted with `Icon` when `tint` is set
  or when we force tint), sending its PendingIntent with the current URL as data; else **Share**.
- **⋯**: a `DockPopup` (16dp radius, 12dp elevation, 48dp rows, `MenuIconTile` icons, anchored
  right, grows from the button, 160/120ms), rows:
  1. **Open in Koan** (brand-gradient glyph, the only coloured row): promote to the current space.
  2. **Open in Koan in…**: a second step with the space list (space icon + name), for the owner's
     "links into a chosen space" wish (ROADMAP #12).
  3. Share · Copy link · Reload · Find in page · Open in another app (system chooser).
  4. A hairline, then the **app's own menu items** (`menuItems`, plain text rows, max 5 per
     the CCT spec), each sending its PendingIntent with the URL.
- Back: page history first; on the first page, close (same as × ).

### 3.3 Gestures and motion

- **Swipe up on the dock = Open in Koan** (mirrors "swipe up = overview" in the page view: the
  page shrinks into a card that flies into the current space's stack in Koan). 220dp of travel /
  600dp/s fling like `BarTokens.OverviewDrag/OverviewFling`; below the threshold it springs back.
  This is the one "wow" gesture; everything else stays quiet.
- Horizontal swipe on the dock: nothing (no neighbours).
- Enter: the caller's `ActivityOptions` animation (most apps send slide-up); default a 280ms
  slide-up from the bottom with the dock leading. Exit: the app's `exitAnimations` if given, else
  slide down. Both are window animations, no per-frame recomposition (rule 9).
- **Later, partial view**: when the intent carries `EXTRA_INITIAL_ACTIVITY_HEIGHT_PX`, open as a
  bottom sheet over the app (drawer top radius 28dp, `DrawerHandle` at the top, drag up = full
  height, drag down = close). Needs a translucent activity theme, so a second activity alias.
  Out of scope for v1.

### 3.4 Promote ("Open in Koan")

1. `CustomTabsUseCases.migrate(id, select = true)`: the engine session becomes a normal tab, page
   state kept (no reload, scroll and form data kept).
2. `TabManager.adopt(id, spaceUuid)` (new): inserts the Room row in the space stack (top), as
   `openNew` does, without creating a new engine tab; marks it `Opener.App` so Back on its first
   page still returns to the app (or not: open question 6).
3. Start `MainActivity` with an extra "show tab <id>" (reuse the landing guard path), then
   `finishAndRemoveTask()` or `finish()` on the light view (caller's task keeps the app on top).
4. History: the visits are already in History (see 4.4), nothing to move.

---

## 4. Architecture

### 4.1 Separate activity (recommended) vs. same activity

| | **A. `CustomTabActivity`, separate** | **B. An overlay inside MainActivity** |
|---|---|---|
| Task | caller's task (`taskAffinity=""`, standard launch). Back/× = `finish()`, the app is just there. Recents shows the app. | Koan's singleTask comes to the front, as today; still needs `returnToApp` |
| Koan state | untouched: KoanRoot, overview, landing guard, Private never involved | must interleave with the root state machine (overlays, Private, landing) |
| Caller animations, partial sheet | possible | not really |
| Page plumbing | must be wired again: prompts / login autofill, site permissions, file chooser, downloads, external app links (`ExternalLinks`), fullscreen video, PiP, find, context menu (long-press links), error pages, uBlock popup | all already there |
| Engine | same process, same `GeckoRuntime`, same `BrowserStore`; its own `GeckoEngineView` (a GeckoSession can be shown by one view at a time, and the CCT session is its own) | same view |

Recommendation: **A**, with the page plumbing pulled into reusable composables. Most of Koan's page
features are already store-driven Compose overlays, so the work is mostly extracting them out of
`KoanRoot` into a `PageChrome(tabId)` both screens use. B is quicker but keeps the
task-switch problem that `ReturnToApp` papers over; it is a fair fallback if A's plumbing grows.

### 4.2 Routing: a trampoline

MainActivity's VIEW filter can't be split by extras, and a singleTask activity can't open a
screen in another app's task without first coming to the front. So, like Fenix:
- New **`LinkActivity`** (exported, `Theme.NoDisplay`, finishes in `onCreate`) takes over the
  VIEW http/https filter (MainActivity keeps MAIN/LAUNCHER, SEND, WEB_SEARCH, video files…).
- CCT intent (`CustomTabsIntent.EXTRA_SESSION` key present, i.e. `isCustomTabIntent`) and the
  setting "Links opened in apps: Light view" on → build the custom tab (§4.3), then
  `startActivity(Intent(this, CustomTabActivity::class).putExtras(...))` **without**
  `FLAG_ACTIVITY_NEW_TASK` (keep the caller's flags: if the caller set NEW_TASK, keep it).
- Otherwise → forward to MainActivity as today. **Regression risk:** MainActivity reads the caller
  from `Activity.referrer` (and drops its own package), which would now be Koan. Fix: the
  trampoline puts `Intent.EXTRA_REFERRER = android-app://<caller>`; `getReferrer()` reads that
  extra first, so `MainActivity` and `ReturnToApp` keep working unchanged.
- Video-file links, pairing links: forward to MainActivity untouched (they have their own paths).

### 4.3 Session mapping (never pollute spaces)

- The light view's page is a `CustomTabSessionState` in `store.state.customTabs`, created by
  `CustomTabsUseCases.add(url, config, private = false, source = External.CustomTab(pkg))`. Not in
  `state.tabs`, so `TabManager.mine()`, session storage (`browser-session-storage` saves normal
  tabs only, verify), the overview, Zen sync and the tab counter never see it.
- `CustomTabConfig` from the intent: either feature-customtabs' `createCustomTabConfigFromIntent`
  or a small Koan parser (≈100 lines with androidx.browser's constants, §5).
- The activity keeps only the custom tab id (saved instance state). Close → `RemoveCustomTabUseCase`.
  Process death: Android recreates the activity with its original intent; the store is empty, so
  build the custom tab again from the intent (page reloads, its back history is lost; acceptable).
- Never private: a link from an app already leaves Private today; the light view just doesn't
  touch Koan's Private state at all.
- Several apps at once: one custom tab per activity instance; each lives in its own caller task.

### 4.4 Cross-cutting choices

- **History:** record visits (`HistoryRecorder` as for tabs) so "the page an app showed me last
  week" is findable, and they sync with history write-back like any visit. Owner decision (q5).
- **Logins/autofill, uBlock, site permissions:** same as tabs (engine-wide).
- **Toolbar colours:** Koan's look first. Option: tint only the load line or a 2dp edge with the
  app's `toolbarColor`; never repaint the whole dock (q4).
- **Service:** replace the stub with `AbstractCustomTabsService` (or the same three lines by hand):
  `warmup` → `engine.warmUp()`, `mayLaunchUrl` → `engine.speculativeConnect(url)` (a DNS/TLS
  pre-connect to the site the app is about to open: a new network behaviour, add it to
  `docs/PRIVACY.md`), `newSession` → remember the caller package for the "from App" label.
  postMessage, relationship validation (TWA), `receiveFile`, engagement signals: keep refusing.
- **Performance:** one more live GeckoSession while the view is open; count it in `DeviceProfile`
  budgets. Cold start of the light view must not compose KoanRoot (it doesn't, in A).

---

## 5. Dependencies

- `feature-customtabs` is **not** in `gradle/libs.versions.toml`. Adding it needs the owner's
  approval (CLAUDE.md rule 3, `docs/ARCHITECTURE.md` list). It brings `CustomTabIntentProcessor`,
  `CustomTabConfigHelper`, `AbstractCustomTabsService`, `CustomTabsServiceStore`, and pulls in
  `browser-menu`, `browser-toolbar`, `feature-intent`, `service-digitalassetlinks`, `ui-icons`.
- **No-new-dependency path (recommended):** everything else is already there:
  `CustomTabConfig` / `CustomTabListAction` (browser-state), `CustomTabsUseCases` (feature-tabs),
  `CustomTabsIntent` constants and `CustomTabsSessionToken` (androidx.browser 1.10.0). Koan writes
  a small `engine/CustomTabIntent.kt` parser (colours, action button, menu items, share state,
  title visibility, url-bar hiding, exit animations, headers) with unit tests on fake intents,
  and does warmup/pre-connect itself in `KoanCustomTabsService`. Cost: ~150 lines.

---

## 6. Why Koan may be missing from an app's "Open with" list

What makes an app see / list a browser:
1. **Package visibility (Android 11+).** An app only sees other apps that match its manifest
   `<queries>` (or with `QUERY_ALL_PACKAGES`). Koan shows up for `<intent>` VIEW + https queries,
   and for `<intent><action android:name="android.support.customtabs.action.CustomTabsService"/></intent>`
   queries (Koan's service is exported with that filter). Doc:
   https://developer.android.com/training/package-visibility and
   https://developer.chrome.com/docs/android/custom-tabs/howto-custom-tab-check
2. **How the app builds its list.** Common patterns, and whether Koan matches:
   - `queryIntentActivities(VIEW, https://…)`: matches Koan.
   - The same with a **MIME type** (`setDataAndType(uri, "text/html")`): **Koan does not match.**
     An intent with both a URI and a type only matches filters that list that type; Koan's VIEW
     filter has none. Fenix lists `text/html`, `text/plain`, `application/xhtml+xml` for this reason.
   - `ACTION_MAIN` + `CATEGORY_APP_BROWSER` (`Intent.makeMainSelectorActivity`): **Koan does not
     match**; its MAIN filter only has LAUNCHER. Chrome/Firefox declare `APP_BROWSER` **(verify
     Fenix)**.
   - `queryIntentServices(CustomTabsService action)` then keep only "browsers": matches Koan.
   - `CustomTabsClient.getPackageName(ctx, preferredPackages, …)`: returns **one** package
     (default browser if it supports CCT, else the first of a hard-coded list such as Chrome,
     Firefox…), so no list at all; Koan is only used if it is the default browser.
   - Hard-coded allow-list of known browsers: Koan is never listed.
   - Filter out "apps that handle this host": if the app drops handlers whose filter names
     `youtube.com`, Koan survives (its filter is generic); if it drops the default browser
     ("you're already using it"), Koan disappears when it *is* the default.
3. **Android 12+ web intents.** For an unverified http(s) link Android goes to the default browser
   or shows the browser chooser; only browsers with generic http/https filters appear, so Koan
   should be there; but an app's own "Open with" is often its own list, built as above.

Hypotheses for the YouTube client, most likely first: (H1) it queries with a MIME type or
`APP_BROWSER`; (H2) its `<queries>` don't include a generic https VIEW intent (only the
CustomTabsService action or specific packages), and Koan is filtered for another reason;
(H3) it uses `CustomTabsClient.getPackageName` or a hard-coded browser list; (H4) it hides the
default browser or itself, and Koan is the default.

How to check (read-only adb; replace `<pkg>` with the client's package; nothing here is personal):
```sh
# Which package is it, and what does its manifest ask to see?
adb shell pm list packages | grep -i <part-of-name>
adb shell pm path <pkg>                    # then: adb pull <path> /tmp/x.apk
aapt2 dump xmltree /tmp/x.apk --file AndroidManifest.xml | grep -A12 queries
# Can the client see Koan? (per-app visibility table)
adb shell dumpsys package queries | grep -A3 "<pkg>"   # look for dev.nerzouille.koan in its list
# What does each intent shape resolve to (shell sees all apps)?
adb shell pm query-activities --brief -a android.intent.action.VIEW -c android.intent.category.BROWSABLE -d https://example.com
adb shell pm query-activities --brief -a android.intent.action.VIEW -c android.intent.category.BROWSABLE -d https://example.com -t text/html
adb shell pm query-activities --brief -a android.intent.action.MAIN -c android.intent.category.APP_BROWSER
adb shell pm query-services   --brief -a android.support.customtabs.action.CustomTabsService
adb shell cmd role get-role-holders android.app.role.BROWSER     # is Koan the default?
# What intent the client actually sends: pick another browser from its list, then
adb logcat -d -s ActivityTaskManager | grep "START u0"           # shows act/cat/dat/typ/flg
```
Read: if Koan is missing from the `-t text/html` or `APP_BROWSER` results but present in the plain
one, H1 is confirmed and the fix is a manifest change (add the three MIME types on a second VIEW
filter and `APP_BROWSER` on MAIN). If `dumpsys package queries` doesn't list Koan for the client,
it's visibility (H2): nothing Koan can do except matching what the client queries for. If the
client is open source, its "open in browser" helper answers it directly.

---

## 7. Work estimate and step plan

On its own branch from `dev` (e.g. `light-tabs`), UI first (rule 2):

| Step | What | Size |
|---|---|---|
| 0 | "Open with" fix if §6 confirms H1: MIME-typed VIEW filter + `APP_BROWSER`; check no regression (links, shares, widget) | 0.5 day |
| 1 | `LinkActivity` trampoline + `EXTRA_REFERRER` passthrough; behaviour unchanged (everything forwarded) | 0.5 day |
| 2 | `CustomTabIntent.kt` parser + unit tests (fake intents, `example.com`) | 0.5 day |
| 3 | `CustomTabActivity` + `CustomTabsUseCases.add/remove`, its own engine view, light dock (×, pill, Share, ⋯ with Copy/Share/Reload), Back/× closes, enter/exit animations: **first phone build** | 1.5 days |
| 4 | Page plumbing extracted from KoanRoot and reused: prompts/logins, permissions, file chooser, downloads, external links, context menu, fullscreen, find, error pages | 2–3 days (the unknown) |
| 5 | Open in Koan: migrate + `TabManager.adopt` + MainActivity "show tab" + card fly-in; swipe-up gesture; space picker | 1.5 days |
| 6 | App action button + app menu items (PendingIntents), "from App" label, service warmup / pre-connect, PRIVACY.md | 1 day |
| 7 | Setting "Links opened in apps: Light view / Koan tab", process-death restore, R8 release build on the POCO, `tools/perf` (open time, memory), docs (FEATURES, ARCHITECTURE, UI_SPEC, DESIGN_SYSTEM) | 1 day |
| later | Partial (bottom-sheet) view, `CustomTabWindowFeature`-like popups, colours | — |

Total ≈ 8–10 working days; step 4 is the risk.

---

## 8. Open questions for the owner

1. Light view for **all** CCT links, or a setting (default on)? And plain VIEW links from apps
   (Discord without CCT, mail…): keep full tabs as today, or light view too?
2. Add `feature-customtabs`, or Koan's own small parser (no new dependency)?
3. Promote target: current space always, or the space picker every time, or "last space used for
   Open in Koan"? Ties in with ROADMAP #12 "Links into a chosen space".
4. App colours: ignore (pure Koan look), tint the load line / an edge, or tint the dock?
5. Record light-view visits in History (and so sync them when history write-back is on)?
6. After Open in Koan, should Back on the promoted tab's first page still return to the app?
7. The app's action button and menu items: show them (they are the app's own actions, e.g.
   "Open in the app") or hide them for a cleaner bar?
8. Speculative pre-connect on `mayLaunchUrl`: OK privacy-wise (it reaches the site before you
   tap)? It is a public promise change in `docs/PRIVACY.md`.
9. Partial bottom-sheet view later: wanted at all?
