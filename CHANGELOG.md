# Changelog

## 1.0.0-beta.4 (draft, not released)

### New

- **Hold your phone sideways:** Koan now turns with it, and the bar becomes a sidebar with your
  tabs, pins, Essentials and spaces. The arrow opens or folds it, and it stays as you left it.
  Swipe its list for the next space, hold a tab to move it or see its card. Search, find in page,
  sheets and full pages have their own place in landscape. Settings › Display has its side (left,
  right or opposite the camera) and its colour. The phone's rotation lock is respected.
- **Your own spaces on the phone:** Settings › Spaces lists every space in the switcher's order;
  hold and drag to reorder, or add one with New space. Spaces made on the phone stay when Zen
  Spaces syncs and when you sign out.
- **Edit a space** in one sheet: its name, an icon (Zen's icons or an emoji) or a colour (Zen's
  presets, grouped by tone), and Delete. Open it from Settings › Spaces, or long-press a space's
  name on the overview; the small + at the end of the sheet's space strip makes a new one.
- **Essentials are one shared set** across your spaces. Open Zen Essentials keep their
  page and back history through the update.
- **Search on the start page** works like everywhere else: the results and the tray open as soon
  as the field is focused, with the space's essentials, Continue and Open link you copied as
  result cards, and the start page blurred behind them. A tap beside the results puts the keyboard
  away and gives the start page back.

### Improved

- **Large text:** with the phone's font size up to 200 %, sheets, menus and Settings grow with the
  text instead of cutting it.
- **Space names** are easier to read on every space colour.
- **Buttons respond to your finger:** buttons, icon buttons and Essentials tiles press in and
  come back on a soft spring.
- **One feel for the small motions:** the stack and the small toys (the tour's K, What's new) now
  land on one calm spring that comes to rest without overshooting.
- **Segmented selectors** slide their pill to the option you pick, with a light tick per option.
- **Downloads** rows and days move into place like History's; History's group arrow turns like
  the drawer's folders.
- **Haptics:** one long-press vibration per row (never two), and a firmer one when a swipe hides
  a row.
- **Floating cards and the tour** have a drag handle; the tour ticks as you drag it.
- **The card for a link** (long press) stands out more and stays put: a tap beside it or Back closes
  it.
- **Quieter colours:** small errors (Translate, the search engine field, the video player's
  notice) show in amber instead of red; the password pages, the download toast, the find field
  and the update dot drop the brand tint; the light theme's wash near the top of a page is lighter,
  so grey text there reads better.
- **Android's Remove animations** setting now also stills the load line, the loading skeletons and
  the translate sweep.
- Firefox engine updated to 162 (android-components 162.0.1).
- **If Koan closes twice in a row on the same tab**, it starts on the overview and leaves that tab
  alone until you tap it, so your other tabs stay within reach.

### Fixed

- **Links from other apps** can no longer open Koan's own files or `javascript:`, `data:` or engine
  pages; such shared text is searched instead.
- **`intent://` links** in a page can no longer pass on permissions to Koan's own files.
- **Private tabs:** a video's media notification no longer downloads its poster outside the
  private session (it shows none).
- The certificate error page's **Try again** works again.
- A bookmarks file with one unusual character code no longer fails the whole import.
- The import preview ends with the usual card buttons.
- Private's empty state and lock cover use the same buttons as the rest of Koan.
- The search widget's pill in What's new lands evenly, without stretching the K.
- A few icons (the ±10 seek rings, the error page icons, replay) now match the rest of the set's
  line weight.
- On the start page, a copied link is no longer offered twice when it is the tab under Continue.
- **Sidebar:** the highlight of the current tab, a press and a lifted row fit the folded sidebar, also
  while it opens or folds.
- A tab or an Essential whose icon is empty, can't be drawn or can't be seen on a light theme shows
  its letter, never a hole.
- **Site icons are sharp:** Koan looks for a larger one while you visit a page (never in private),
  and draws a small one at its own size instead of stretching it (at least 24dp in the sidebar and
  Essentials).
- **Large text:** a new text size in Android's settings no longer closes Koan's Settings or menus,
  nor leaves the status bar over the sidebar; the landscape search cards keep both their lines.
- A tab card without a screenshot shows its whole address (it could be cut in half).
- **Find in page and search** keep the keyboard when you turn the phone to landscape.
- **Sidebar:** in a space with no open tab, the address pill no longer shows another space's page.
- **Private, in landscape:** "Tab closed" no longer covers New private tab.
- **A space's edit sheet, in landscape:** all of it shows, Delete space included.
- **Find in page:** the match count shows from a page's first search, also when you type fast.

### Known limitations

- **Landscape:** tablets keep the bar at the bottom, and so does a small split-screen window. Pins
  can't be reordered in the sidebar when their space has a folder.
- **Spaces you make or edit on the phone stay on the phone:** Koan never writes to Zen Spaces.
- **Passkeys that fail say nothing in Koan** while your password manager refuses Koan.
- **Save image on Google Images** before the full picture has loaded may still save the preview.
- **Long screenshots** on HyperOS still don't scroll Koan's pages.
- **arm64 only** (64-bit ARM phones).

## 1.0.0-beta.3 — 2026-12-11 (pre-release)

### New

- **Status bar: Hide on scroll** (Settings › Display › Status bar): the status bar leaves with the
  dock as you scroll down and comes back with it, once your finger is up and the page has stopped
  (at most 0.4 s later, also while you keep flicking). Near the top of a page both come back
  together. The page glides by the status bar's height instead of jumping. It replaces the "Hide
  status bar" switch: a phone that had it on gets Hide on scroll. Thanks zy6p for the idea.
- **Import from another browser** (Settings): passwords from a CSV file (Chrome, Firefox and most
  password managers export one) and bookmarks from an HTML export. Koan shows how many are new,
  already there or unusable before you import; imported passwords are saved encrypted like the
  others.
- **Forget site** in History (selection mode, one page or one group): removes every visit to the
  site and its subdomains, and clears its cookies, site data and permissions.
- **Update reminder:** Koan checks its releases once a day at most, at launch. A newer version
  shows as a slim strip on top of the dock (Update, or ✕), an "Update available" row in Settings
  and a dot on the gear, once per version. Off in Settings › About Koan › Check for updates;
  skipped when Obtainium installed Koan.
- **Downloads:** each file shows a tile for its type (PDF, DOC, ZIP… in the type's colour), and
  images and videos a small picture of the file.

### Improved

- **The tab stack** follows your finger 1:1, keeps its fling and snap, and lands on a card with a
  light spring; the ends stretch a little.
- **Calmer motion:** sheets, the drawer, the overview, the space and Private switches and search
  settle without overshooting.
- **Passwords** asks for your fingerprint or PIN before the page opens (cancel and Settings stays
  as it was); never shown locked, and it locks again when Koan goes to the background.
- **The ⋯ menu** puts the daily rows first, so History shows without scrolling. Reload, Back and
  Forward in it close it first.
- **The dock** ignores a small scroll either way, finishes the way it was going so it never pops
  back up, and stays put on a page too short to scroll (the page then ends above the dock).
- Firefox engine updated to 161 (android-components 161.0.1), with its security fixes.

### Fixed

- The dock no longer hid on scroll (since 1.0.0-beta.2). Thanks GUARINOO, #28.
- A sheet or card closing could catch a scroll meant for the page under it.
- A page opened from the start page could disappear right after loading.
- Back on Private's overview now leaves Private.
- Koan now shows up in more apps' "Open with" lists (some only listed other browsers).

### Known limitations

- **Passkeys that fail say nothing in Koan:** when your password manager refuses Koan, only the
  site sees it fail.
- **Save image on Google Images** before the full picture has loaded may still save the preview.
- **Long screenshots** on HyperOS still don't scroll Koan's pages.
- **Pull to refresh on Google results:** after a reload the page may come back a few pixels
  scrolled, so the next pull first scrolls it to the top.
- **arm64 only** (64-bit ARM phones).
- Spaces stay read-only for now.

## 1.0.0-beta.2 — 2026-12-04 (pre-release)

### New

- **A new search:** results stack up from the field as cards, the best one on the field (what Go
  does); suggestions, open tabs, history and bookmarks above it. Typing `@` opens the engines and
  scopes right on the keyboard's tray, and the one you pick becomes the top card in one motion.
- **Shortcut chip:** `@yt` and a space (or an engine picked under "Search with") turns into a chip
  in the field with the engine's icon and name; tap it to switch engines, your text stays.
- **Passkeys:** a website's button to create or use a passkey now opens Android's credential
  flow (Android 14 and up). Your password manager may still refuse Koan until it adds Koan to its
  list of trusted browsers. Thanks zy6p, #16.
- **Android's autofill service** (Google Password Manager, Bitwarden…, chosen in Android's
  settings) can fill forms in normal tabs, next to Koan's own logins. Never in private tabs, and
  saving stays Koan's: only Koan's card asks. Thanks zy6p, #17.
- **Captions in Koan's video player:** ⋯ › Captions lists a web video's subtitles and captions;
  Koan draws them above its controls. The language you pick comes back on the next video.
- **Quality** for a web video that plays a plain file and offers others (⋯ › Quality), and
  **Download video** lets you pick the file when the page offers really different ones
  (another resolution or format).
- **Audio and Subtitles** for videos from Downloads and other apps: choose the audio track, show
  the embedded subtitles, a `.srt` or `.vtt` file with the same name next to a downloaded video, or
  ⋯ › Subtitles › Choose a file….
- **Rotate** in the video player's ⋯ menu when the phone's auto-rotate is off.
- **Copy link text** in the menu of a long-pressed link.
- **New page:** long-press the tab counter › New page opens the start page.
- **Open link you copied:** a link copied in the last few minutes is offered on the start page
  and first in the search field, until you type.
- **Koan's own error pages:** offline, site not found, too slow, connection problems, certificate
  problems and blocked pages each get a calm page in Koan's colours with one clear action. The
  page in front reloads by itself when the network comes back, and a loaded page is never
  replaced by an error (pulling down offline keeps it). Offline, a loading page shows the offline
  page after about 4 seconds, even with a VPN app on. Security errors offer no "continue
  anyway".
- **Search widget:** a home-screen widget (4 × 1, resizable from 2 to 5 cells wide). Tap it to
  open Koan's start page with the keyboard up, the mic to search by voice, the QR icon to scan a
  code: a web link opens in a new tab, anything else is shown first with Open and Copy. It always
  opens in normal tabs, never in Private. Thanks GUARINOO, #5.
- **What's new for each beta:** after updating from 1.0.0-beta.1 you get this version's highlights
  once (also from Settings › About Koan).

### Improved

- The search field opens out of the address pill and closes back into it.
- The ✕ in the search field empties it and keeps the search open; on an empty field it closes it.
- Pasted text goes on one line, and a link broken over several lines is joined back.
- **QR scanner** (widget and sign-in from a computer): the camera fills the screen, with the aim
  frame in the middle and the steps or hint under it.
- On the start page, a tap or a drag anywhere puts the keyboard away; tap the field to bring it
  back.
- **Pull to refresh:** the page follows your finger like a card pulled off a coloured surface, with
  a K that spins as it reloads and always comes to rest upright. The page goes back up as soon as
  the reload shows (or after 1.5 s, then the address bar's load line carries on); a second pull
  right after a reload always works.
- The tab stack looks more like real cards on a table: each card casts a soft shadow on the one
  behind it and around the pile, with a thin edge and a header lit from above.
- The translate icon stays in the address bar once a page is translated, filled; a tap opens
  Translate page (Show original, the languages). While a download runs, its ring takes the
  icon's place.
- With Find in page open, the translation card no longer opens by itself over the counter.
- The space drawer keeps one height when you swipe between spaces, the tallest space's, and the
  whole dock stays under three quarters of the screen (#11).
- The dock no longer comes back after the smallest scroll up: it waits for a real one (#9).
- Downloads: a file moved or deleted outside Koan is greyed out ("Moved or deleted") with
  Download again and Remove from list, and opening it from anywhere says "File moved or missing".

### Fixed

- Back on a tab opened from the widget closes it like any other tab.
- Find in page highlights every match on every page.
- Save image looks for the full picture under every image at the pressed spot.
- **Private:** Koan's own fields (the address field, Find in page, prompts) are no longer shown
  to Android's autofill service or its suggestions while Private shows.
- Typing fast in the search field no longer loses letters.
- Private mode: after Android closed Koan in the background, it came back on the first space
  instead of the last one.
- A translated page's state no longer carries over to the next page in the same tab.
- Find in page: no more "0/0" while a match is highlighted, and an empty field leaves no
  highlight behind.
- The download ring's check at the end of a download shows again.

### Known limitations

- **Passkeys that fail say nothing in Koan:** when your password manager refuses Koan, only the
  site sees it fail.
- **Save image on Google Images** before the full picture has loaded may still save the preview.
- **Long screenshots** on HyperOS still don't scroll Koan's pages.
- **Pull to refresh on Google results:** after a reload the page may come back a few pixels
  scrolled, so the next pull first scrolls it to the top.
- **arm64 only** (64-bit ARM phones).
- Spaces stay read-only for now.

## 1.0.0-beta.1 — 2026-11-13 (pre-release)

### New

- **Private bookmarks:** the star in a private tab saves a bookmark kept apart from your normal
  ones, shown only in Private, encrypted on the phone and never synced. Clear browsing data (in
  Private) can delete them all. Bookmarks starred in Private before this version stay normal
  bookmarks.
- **Select all per day** in History and Downloads selection mode.
- **Download video** always in the video player's ⋯ menu: it says in the player how the download
  goes, saves a streamed video's plain file when its page offers one (Wikimedia Commons), and is
  greyed out with the reason otherwise; a **PiP on leave** switch there too. The ⋯ menu grows
  out of its pill.
- Full-screen video **follows the phone's rotation**, portrait included, unless auto-rotate is off.

- **Private browsing** (the switch at the right of the overview's header): private tabs in their
  own set, kept until you close them, also after a restart (sites sign you out then). Locked
  behind your fingerprint after 1 min away, no screenshots, no history, private search with
  bookmarks only, HTTPS only, tracking and fingerprinting protection, cleaner links, Google AMP
  links to the article. It doesn't hide your IP address. Details:
  [Private browsing](docs/FEATURES.md#14-private-browsing). Settings also has a new **All tabs**
  section: bounce-tracking protection, Skip Google AMP pages, DNS over HTTPS (off).
- **Tab cards** show the page title over its site, and keep their edges deep in the pile; dark
  theme on a deeper `#121214` base. The overview header shows a small amber dot only when sync
  fails (no more spinner).
- **Koan's own video player** for fullscreen web videos: play / pause, double-tap to skip, hold
  for 2×, swipe for brightness and volume, lock, playback speed, Download video, and "Use the
  site's controls" when you'd rather have them (YouTube keeps its own). Swipe down to leave
  fullscreen. **Picture-in-picture** when you leave Koan during a video, with an "Audio only"
  button (Settings › Display › Picture-in-picture). Long-press a video link › **Play video**;
  videos from Downloads or other apps open in the same player (Share, Open with another app,
  Delete). The media notification shows the timeline and the video's picture.
- **Two-way sync, if you want it** (Settings › Mozilla account › Send to your Mozilla account):
  passwords saved on the phone go to your account, and History goes both ways (pages you visit,
  and pages you remove). Editing and deleting your account's passwords has its own switch, off by
  default. Before its first change, Koan keeps an encrypted copy of what your account had; any
  surprise stops it and turns the switch off. Spaces, tabs and bookmarks are never written.
- **Translate pages on the phone** (Firefox Translations, nothing sent anywhere): a translate icon in
  the address bar on a page in another language (the offer card opens by itself only on articles),
  ⋯ › **Translate page** (From / To with search, Recent and On this phone,
  Show original), **Always translate** a language, and **Settings › Translation** for your Always
  and Never lists and the languages on the phone.
- **"Open in app" asks first:** a page's "Open app" button shows a card with the app's name and
  icon (Open / Cancel, Always for this site), and ⋯ shows **Open in [app]** on a site that has one.
- **Same file twice:** downloading a file that's already there asks: Open, Replace, Keep both
  ("name (1).ext") or Cancel, with its thumbnail; tap the name to rename it.
- **Selection mode** on History, Downloads and Passwords: long-press a row, check others, act from
  the bar at the bottom (Select all, ✕ or Back to leave).
- **Add a password by hand:** Settings › Passwords › the round **+**.
- Space icons picked with Zen's **Zia** mod show on the phone too.
- **Safer sign-in links:** a Mozilla pairing link opened from another app (or pasted in the
  address field) shows a card first: Sign in, or Replace account when you're already signed in.
  When you're already signed in, the sign-in screen says which account a new sign-in replaces.

### Improved

- **History from a page** (⋯ › History): a tap opens the entry in that tab; the overview still opens
  a new one. ⋯ › History and the overview's History are the same page.
- **Swipes on library pages:** right to left deletes (History, Passwords, Downloads' file), left to
  right hides a download from the list (the file stays). A side with no action gives a little and
  springs back; a swipe never stays stuck. Deleting a file waits until its Undo is gone.
- **Passwords:** a flat list with the sites' icons in grey (only icons Koan already has, never
  fetched for this list), a delete that always asks and says whether it affects your account, Delete
  on each account of a site's page, and nothing deletable before the fingerprint.
- **Back closing a tab:** the page shrinks into a card and slides away over the tab underneath.
- **A toast replacing another** lets the old one sink away while the new one rises.
- **Cards:** two choices sit side by side (Cancel on the left); a card leading to another one (Save
  image → already downloaded) changes into it instead of closing and opening.
- **Settings pages:** the large title stays solid until you really scroll.
- **About's update check** knows betas: on a beta you're offered the next beta and the final
  release, on a final release only final releases. "What's new" links to this version's own
  release page (the old link pointed at a page that pre-releases don't have).
- Koan no longer asks Android for the list of every installed app: it only looks for the apps
  behind web links and the app links sites use.
- **Passwords pages** can't be captured in screenshots or the recent-apps preview.
- After signing in, the sign-in page's cookies and storage are wiped.

- **Engine:** GeckoView 160 (was 157). On Android phones without a maker's own screenshot tool,
  the system's "Capture more" now takes a long screenshot of a page.

### Fixed

- After an update, Koan no longer stays stuck on the start page when What's new and the start
  page come up together.
- The ⋯ menu no longer says a page is translated when it isn't, and Translate works on it.
- **Private's switch always reacts**, even mid-transition (it ignored taps for over a second):
  the slide turns around from where it is and ends on your last tap. The slide no longer skips to
  the end, and coming back from Private no longer shows blank cards first.
- Leaving or entering a full-screen video checks that Koan's layout follows the rotation, and
  repairs it within about 2 s if it stayed at the old size.
- **Translation is offered quietly:** a small icon in the address bar on pages in a language that
  isn't on your phone (any of your phone's languages counts), and the card opens by itself only
  on real articles, never on search results; closed on a site, it waits until Koan restarts.
  Settings › Translation › Offer to translate pages turns both off.
- Private downloads no longer show in normal mode (list, ring, menu count, toast); Private has a
  **Private** pill in Downloads.
- Coming back to Private after a full-screen video no longer leaves it locked in landscape.
- Double-tap to seek no longer flashes the controls; swipes from the top or bottom edge no longer
  move brightness, volume or the timeline.
- Picture-in-picture on leaving a full-screen video now also starts on sites where it didn't.
- Video player: the play / pause button no longer gets stuck pressed or misses a tap (while the
  video buffers, or as the controls fade); hidden controls no longer swallow a tap; portrait full screen keeps the status bar
  and its top row clear of the camera; no white flash when a full-screen video turns; with
  auto-rotate off a landscape video flips sides by itself and a rotate button (a few seconds after
  you turn the phone) turns it to portrait.

- A download already made in a private tab no longer shows up behind a normal download's "same
  file" card.
- Space icons picked from Zen's built-in icons were missing in release builds (0.4.0 and before).
- **Downloads keep the name the site gives them** (for example "report.pdf"), instead of a name
  made from the link ("download.php").

### Known limitations

- **Long screenshots** on HyperOS still don't scroll Koan's pages.
- **Save image on Google Images** before the full picture has loaded doesn't wait for it yet: it
  saves the preview.
- The download ring's check at the end of a download doesn't show yet.
- **arm64 only** (64-bit ARM phones); APK about 223 MB.
- Spaces stay read-only for now: two-way sync for Spaces is the next big step.

## 0.4.0 — 2026-10-30 (beta)

Installs over 0.3.x and keeps your data. Full guide: [`docs/FEATURES.md`](docs/FEATURES.md). For
automatic updates, install with [Obtainium](https://github.com/ImranR98/Obtainium) from this repo's
GitHub releases.

### New

- **Sign in from your computer:** on the sign-in screen, scan the code Zen shows under Settings ›
  Sync › Connect another device (or paste its link). No password to type on the phone. Signing out
  revokes that sign-in. Email and password still work as before. A first page asks which of the
  two ways, with the K floating gently among a few sparkles; Mozilla's pages now follow Koan's
  light or dark theme.
- **Your own search engines** (Settings › Search engine › Add a search engine): a name, the search
  address with `%s` for the words, an optional `@shortcut` and an optional suggestions address.
  They work like the built-in ones (default search, `@` picker with the site's icon, suggestions)
  and can be edited or deleted (Undo in the toast). On a page that offers its search engine (a
  SearXNG instance, many sites), ⋯ › **Add this search engine** fills the form in for you.
- **Baidu** is one of the built-in search engines, with its own suggestions and the `@bd` shortcut.
- **Hide status bar** (Settings › Display, off by default): pages use the whole screen, right up
  to the camera. Swipe down from the top edge to see the status bar for a moment. The search
  sheet, the overview, menus, Settings and the other pages bring it back (over the page, on a
  strip of the page's colour). Theme moved into the new Display section.
- **Search in Koan** from any app: select text, then pick **Search in Koan** in the selection menu
  (sometimes under ⋯). A link or an address opens as it is, anything else is searched with your
  default engine, in a new tab of the current space; Back returns to the app.
- **Links opened "in the app"** (Custom Tabs, as in Discord or GitHub) can open in Koan: a new tab
  in the current space, and Back closes it and returns to the app.
- **Reopen closed tab:** long-press the tab counter. It brings back the last tab closed in this
  space, in its place and with its back/forward history (greyed out when there is none).
- **What's new:** after this update, a short sheet shows the highlights of 0.4 once, with a link
  to the full changelog. **Settings › About Koan › What's new in 0.4** shows it again. The tour's
  **Long presses** card now shows the tab counter's menu.
- **Downloads a page starts on its own** (a countdown, a script, a background tab) now ask first,
  on a card with the file's name, size and site: **Download** or **Cancel**. A download you tap
  still starts at once.

### Improved

- **Page ↔ overview, no more double image:** the overview no longer fades over the page. The tab's
  card flies between the page and its place in the stack, fully opaque, both ways (also when you
  drag it on the dock). It lands exactly on its card; the cards behind rise in, the card in front
  slides up from the bottom and the space name slides down from the top, nothing pops in at the
  end.
- **Stack:** cards in front of the peek now slide down out of view, opaque, instead of fading.
- **Dock popups** (tab counter, back's history) stay on their side of the dock and grow towards
  the middle as their items get longer.
- **Smaller app:** the download is about 206 MB (was 228) and it takes about 22 MB less space once
  installed: an unused library and the libraries' translations are gone (Koan is English only),
  and the tour's clips are lighter.

### Fixed

- **Links from other apps** always open on their page, even when Koan comes back after a long
  time (it could stay on the overview, with the new card at the bottom). Back on that page returns
  to the app that sent the link, when Android says which one.
- **Swipe to close in the overview** works every time: a slow swipe past about a third of the card,
  a short quick flick, or a diagonal one all close it, and the card follows your finger exactly
  (a slow start used to pick the card up for reordering instead).
- After sign-in, once the first sync is done, the overview opens on Zen's top tab (the front-most
  Zen card; tabs opened on the phone sit just in front of it).
- **Tab order on sync:** tabs opened on the phone keep their place in the stack when Zen's tabs
  sync in, at first sign-in and on every later sync.
- Settings selectors (Start page, Theme) in dark mode: the chosen option now sits on a clearly
  lighter pill, in bold.
- Dragging the card of an open pinned tab in the stack now moves the card (it used to snap back
  and move the tab in the drawer instead).
- Closing the current tab in the overview, then going back to the page (tab counter, Back, swipe
  down) opened a blank page. It now opens the card that came forward in its place (the start page
  if the space is empty), and Undo makes the closed tab current again.
- **Issue templates:** bug reports and feature requests on GitHub ask for what's needed (phone,
  Android and Koan versions, steps). See Feedback in the README.

### Known limitations

- **Search in Koan** comes near the end of the selection menu: Android sorts these entries by app,
  and an app can't move itself up.
- **Long screenshots:** HyperOS's scrolling screenshot still doesn't scroll Koan's pages; waiting
  on the GeckoView update due after 10 November.
- **Old WebView warning:** written but not tested on a phone with an old WebView.
- **arm64 only** (64-bit ARM phones); APK about 206 MB.

## 0.3.0 — 2026-10-25 (beta)

Installs over 0.2.x (and the Android 11 preview) and keeps your data. Full guide:
[`docs/FEATURES.md`](docs/FEATURES.md). For automatic updates, install with
[Obtainium](https://github.com/ImranR98/Obtainium) from this repo's GitHub releases.

### New

- **A tour on first launch:** a welcome card, then six short looping clips: your Zen Spaces,
  swiping up for your tabs, swiping sideways to switch tabs, holding the bar to change space,
  `@` search shortcuts, and the long presses. It shows once (also when you update to 0.3), Skip
  or a swipe down closes it, and **Settings › About Koan › Take the tour** replays it.
- **New icon:** the K in a colour vortex, on the launcher, About and the first-run card; Android
  13+ themed icons use a flat K.
- **Android 11 and up:** Koan now installs on Android 11, 12 and 13 too (tested on Android 14;
  11–13 are supported but less tested). Below Android 12 the drawer dims what's behind it
  instead of blurring it, and phones with less memory keep fewer tabs live and smaller
  screenshots.
- **What pages ask, in Koan's style:** drop-down lists (`<select>`, single and multiple choice)
  now work, on a card with groups and the current choice ticked; a long list opens on it. Date,
  time, date and time, month, week and colour pickers; alerts, confirmations and text prompts
  ("example.com says"), with **Don't let this page show more dialogs** when a page keeps opening
  them; **Leave this page?**; site sign-in (HTTP authentication); **wants to open a pop-up**
  (Allow / Block); **Send the form again?**. A page's share button opens Android's share sheet, a
  folder field Android's folder picker. Printing a page opens Android's print dialog (save as
  PDF or print).
- **Recently closed:** the last 25 tabs you closed, at the top of History, or long-press History
  on the overview's dock. One tap brings a tab back in its space and place, with its back and
  forward history, and opens it.
- **Back's history:** long-press back in a page for the pages before this one in the tab (icon
  and title, most recent first); tap one to go straight back to it.
- **⋯ long press:** opens Settings.
- **Close with Undo in the overview:** closing a card shows a **Tab closed · Undo** toast.
- **Old WebView warning on sign-in:** if the phone's Android System WebView is too old for
  Mozilla's sign-in page (older than 92), sign-in says so, with a button to update it on the
  Play Store.

### Improved

- **Pages' bottom bars and the dock:** a page's own bar at the bottom (a chat's message field,
  Google's AI mode, a cookie banner) now sits right on the dock instead of behind it, follows it
  down as it hides, and stops at the page's real bottom. A page that can't scroll keeps its dock.
- **Typing in a page:** when a field in the page has the keyboard, the dock steps aside and the
  page ends at the keyboard, so the whole field shows right above it. The dock comes back when
  the keyboard goes.
- **Long presses on the dock:** only the address pill starts space mode. The tab count's menu is
  wider. Every long press gives a light vibration.
- **Closing in the overview** is instant: the stack moves on while the card flies off, bringing
  forward the card on the side you last scrolled from.
- **Undo keeps a tab's back history.**
- **Mouse wheel and trackpad** scroll the overview's stack.
- **Toasts** step aside when a sheet, a card or a full page (History, Settings, Downloads) opens.
- **Find in page:** a match on a page's last line shows above the find bar.

### Fixed

- Drop-down lists (`<select>`) did nothing.
- A page's fixed bottom bar was hidden behind the dock.
- A page's field at the bottom was half hidden by the keyboard.
- A card brought back with Undo could stay invisible.
- `window.print()` did nothing.

### Known limitations

- **Long screenshots:** HyperOS's scrolling screenshot doesn't scroll Koan's pages yet. A
  GeckoView update after 10 November should help; if not, Koan will get its own full-page
  screenshot.
- **Old WebView warning:** written but not tested on a phone with an old WebView.
- **arm64 only** (64-bit ARM phones); APK about 228 MB.

## 0.2.1 — 2026-10-19 (beta)

Installs over 0.2.0 and keeps your data. Full guide: [`docs/FEATURES.md`](docs/FEATURES.md).

### New

- **Start page:** when Koan comes back after being unused for a while, it opens on the current
  space's essentials, a **Continue** card for the tab you left (tap it to go back) and the search
  field, keyboard up. Nothing becomes a tab until you search or open something; Back or a swipe
  down returns to your tab. Never when a link from another app opens Koan. Settings › **Start
  page**: 30 min, 1 h (default), 4 h or Never.
- **Overview dock:** same layout as in a page, only the buttons change: **History** on the left,
  the search field, the tab count (tap = back to the page) and **Settings** on the right. The **+**
  left the overview's header: tap the search field for a new tab.
- **Tab count menu:** in a page, long-press the tab count for a small menu with **New tab** and
  **Close tab** (with Undo).
- **History, grouped:** back-to-back visits to the same site on a day make one row ("N pages ·
  time range") that opens in place; a single visit stays a normal row, and the same page visited
  twice in a row shows once. Swipe a group to remove all its pages (with Undo). Searching shows
  every page, ungrouped.

### Fixed

- The Settings icon is a gear (it looked like a sun).

## 0.2.0 — 2026-10-19 (beta)

The first beta: Koan is ready to be your everyday browser. Sync stays read-only. Android 14+
(minSdk 34), arm64-v8a only. Installs over 0.1.0 and keeps your data. Full guide:
[`docs/FEATURES.md`](docs/FEATURES.md).

### New

- **⋯ menu as a sheet:** the page's navigation row (back, forward, address, copy link,
  reload/stop), New tab, Bookmark, Share, Find, Site settings, Desktop site, Reader view, Add to
  Essentials, History, Downloads, Settings and uBlock Origin. Same heights and gestures as the
  drawer.
- **Settings:** Mozilla account (Sync now, Sign out with confirmation), search engine, search
  suggestions, theme, default browser, passwords, uBlock Origin, downloads and where they go, About.
- **About:** version, an update check that looks once at Koan's GitHub releases when you open it
  ("Up to date" or "Update available", never in the background), what's new, the privacy notice
  and the open-source licences.
- **Privacy notice** ([`docs/PRIVACY.md`](docs/PRIVACY.md)): every server Koan talks to and what
  it sends.
- **Search sheet:** results above the field while you type (engine suggestions right above the
  field, then open tabs in any space, then history and bookmarks), inline completion of the best
  site, and `@` shortcuts for DuckDuckGo, Google, Wikipedia, YouTube and for searching only tabs,
  history or bookmarks.
- **Search engines:** DuckDuckGo, Google, Brave Search, Startpage, each with its own suggestions
  (shown with its icon); suggestions can be turned off.
- **History page** (⋯ › History): the pages you visited, on the phone and synced from your
  desktop (marked with a small computer icon), one card per day. Search it, tap a page to open it
  in a new tab, swipe it left to remove it (with Undo).
- **Clear browsing data** (History › Clear): history, cached files and, if you ask, cookies and
  site data.
- **Back closes a tab when there's nothing left to go back to:** a tab another app opened closes
  and takes you back to that app; a tab opened from a link goes back to the tab it came from; any
  other tab closes onto the next one, with Undo. Pinned tabs and essentials never close.
- **Pull to refresh:** pull down at the top of a page to reload it.
- **Media controls:** audio and video keep playing with Koan in the background, with a
  notification and lock screen controls (play/pause, and next/previous when the site offers them).
- **Full screen video:** hides the bars and the dock, turns to the video's orientation; Back
  leaves full screen first.
- **File upload:** a site's "choose a file" button opens Android's picker, with the camera for
  photos and videos.
- **Phone, email and app links** (`tel:`, `mailto:`, `intent://`) open in their app.
- **Default browser:** links from other apps, web searches and shared text open as a new tab in
  the current space.
- **Find in page** (blue highlights, match count, previous/next) and **reader view**.
- **Long-press menus:** for links (open in new tab, open in background with a Switch toast, copy,
  share) and images (save, open, copy link), with a preview of what you pressed.
- **Site settings and permission prompts:** Block / Always allow / Allow once for location, camera,
  microphone and the rest, remembered per site; clear a site's data.
- **Downloads:** start without a prompt, progress ring in the address pill, a toast with Open when
  done, a Downloads page (pause, resume, cancel, open, share, delete, search), the phone's Download
  folder by default or a folder you pick.
- **Passwords:** your Mozilla account's passwords, read-only and encrypted on the phone; autofill
  chips above the keyboard and a full "Sign in with" list; "Save in Koan" for new logins (phone
  only); Settings › Passwords behind your fingerprint or PIN, one row per site.
- **Bookmarks:** your account's (read-only) and the phone's, used by search; bookmark a page from
  the menu.
- **uBlock Origin:** installed on first start; its blocked count on the menu card, its own panel in
  the menu, on/off and the week's count in Settings.
- **Add to Essentials** from the menu (phone-only copy for tabs that came from Zen).

### Improved

- **Passwords:** a site with several accounts is one row ("3 accounts"); after your fingerprint,
  all its accounts show on one page. Tap a username or password to copy it, Reveal to see the
  password; a single account also has a big Copy password button.
- **Space scrub:** long-press the address pill and slide: the steps now fit your screen and number
  of spaces, so the first and last spaces are always reached just before the edges.
- **Toasts** can be swiped away, sideways or down, and sit above the keyboard.
- **Downloads** shows one card per day (Today, Yesterday, then dates), like History.
- **Address field:** a long address scrolls to keep the cursor in view, also while you drag the
  cursor handle.
- **Search:** the page dims behind the search sheet as soon as it opens; suggestions start from the
  first letter; inline completion only goes to sites you actually visit, never to sign-in or
  redirect pages.
- **Light theme:** neutral greys and white instead of a wash of the space colour; the space colour
  only marks its pill and icons.
- The drawer shows all essentials (no limit of 8).
- One Back closes the search field or find in page together with the keyboard.
- Sign-out asks first, and the account's passwords, bookmarks and history leave the phone with it.

### Fixed

- Redirect pages (like a sign-in's "Redirection" step) no longer end up in history; the ones
  recorded before are cleaned up.
- A tab opened straight onto a file no longer stays empty and downloads the file again later.
- The address pill's download ring has its own tap target (it used to start editing the address).
- The long-press card no longer grows when the image preview arrives.

## 0.1.0 — 2026-10-15 (pre-release)

The first build shared outside the owner's phone. Android 14+ (minSdk 34), arm64-v8a only.

### What works

- **Engine:** GeckoView 157 (Firefox's engine, the same as Zen) through Mozilla android-components,
  with a Jetpack Compose UI. Search or type a URL (DuckDuckGo by default), back/forward, reload,
  progress bar, pages that open new tabs.
- **Spaces from Zen, read-only:** sign in to your Mozilla account and Koan shows the Spaces Zen
  syncs: names, icons, colours, essentials, pinned tabs, folders, split views and open tabs. Sync
  runs quietly in the background; nothing is ever written back to Zen.
- **Works without an account:** a fresh install is a plain browser with one local space. "Connect
  your Zen Spaces" is offered, never forced.
- **Real tabs:** each card opens a real engine tab. New tabs go in the current space. Up to 4 tabs
  stay live, the others are suspended and restored on demand. Screenshots on the cards. The last
  space and tab come back after the app is killed.
- **Overview:** a stack of cards per space, swipe or ✕ to close, long-press to reorder,
  a drawer with essentials, pinned tabs and folders.
- **Gestures:** one gesture model on the bottom bar: swipe the address pill to go through tabs
  (chained), drag up for the overview, long-press to scrub through spaces, and a
  drawer with compact and full detents. The bar hides while a page scrolls.
- **Themes:** Light (a soft wash of the space colour) and Dark, following the system by default.

### Known limitations

- **No saved passwords yet:** Firefox Sync logins are not read and there is no autofill.
- **No ad blocking:** no uBlock Origin, no add-ons.
- **No downloads UI:** downloads, site permissions, find in page and share are not there yet.
- **Read-only sync:** tabs opened, closed or moved on the phone stay on the phone; Zen desktop
  never sees them. History and bookmarks are not synced.
- **Unofficial Mozilla sign-in:** to get into Firefox Sync, the sign-in identifies as Firefox
  desktop. This is unofficial, can break whenever Mozilla changes something, and may go against
  Mozilla's terms of service. Use it at your own risk, ideally not with an account you can't
  afford to have trouble with.
- Opening and closing a tab is a simple crossfade; the motion polish comes later.
- A large APK (~220 MB): GeckoView's native libraries are stored uncompressed so they load in place.
