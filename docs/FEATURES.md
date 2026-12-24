# Koan — user guide (v1.0.0-beta.4)

Everything that works in this build, how to use it, and what isn't there yet. Koan is a browser
built on GeckoView (Firefox's engine). Its workspaces are your Zen Browser Spaces, read from your
Mozilla account. Koan is not affiliated with, endorsed by or connected to Zen Browser or Mozilla.

The bottom bar is called **the dock** in this guide. In a page it holds: back, the **address pill**
(the site's name), the **tab count** and **⋯** (the menu). In the overview the same row holds
**History** (clock), the search field, the tab count and **Settings** (gear).

---

## 1. Setup

### Install

- Requirements: Android 11 or newer (tested on Android 14 and 17; 11–13 are supported but less tested),
  a 64-bit ARM phone (arm64-v8a). Other CPUs are not built. Below Android 12 the drawer dims
  what's behind it instead of blurring it; phones with less memory keep fewer tabs live.
- Download `koan-vX.Y.Z.apk` (about 228 MB) from the GitHub release and open it. Android asks you to allow
  installing apps from that source (your browser or file manager) the first time.
- **Updates:** install with [Obtainium](https://github.com/ImranR98/Obtainium) from the GitHub
  releases (add `https://github.com/Nerzouille/Koan`) and it fetches new versions for you; turn
  on its **Include prereleases** option to get betas such as 1.0.0-beta.4.
  Otherwise Koan checks once a day at launch and tells you when a newer version is out (see
  Settings › About Koan).
- Installing over a previous Koan version keeps your tabs, spaces, logins and settings.
- The APK is about 228 MB. See [Known limitations](#13-known-limitations).

### First run

- **The tour:** the first time Koan opens, a short tour slides up: a welcome card, then six
  cards with a looping clip each (your Zen Spaces, swiping up for your tabs, swiping sideways to
  switch tabs, holding the bar to change space, `@` search shortcuts, long presses). Swipe or tap
  **Next**; **Skip** or a swipe down on the sheet closes it, Back goes to the previous card. It
  shows once (also after updating from 0.2.x), and not when a link from another app opens Koan.
  Replay it from **Settings › About Koan › Take the tour**.
  The tour and What's new always show upright: in landscape the screen turns for them, and back after.
- **What's new:** after an update that brings new features, a short sheet of the same kind shows
  the highlights once: it opens on the tour's welcome look ("What's new in 1.0 beta 2"), then one
  card per highlight (a clip, a screenshot or a small drawn animation). The last card links to
  this version's GitHub release page (**See the full changelog**, or **Full changelog** on 1.0
  beta 2's thank-you card); 1.0 beta 2's widget card has **Add to home screen** (Android's own
  dialog, hidden when the launcher can't add widgets). Each beta can have its own sheet: updating
  from an earlier beta shows 1.0 beta 4's once. **Settings › About Koan › What's new in 1.0** shows
  the current one again.
- Without an account, Koan is a plain browser with one space called **Phone** (📱). The overview
  opens on a **Connect your Zen Spaces** card; you can ignore it and just browse.
- Tap the address pill, type an address or a search, and go. The pill grows into the search field
  as the keyboard comes up, and shrinks back into it as the keyboard goes.

### Signing in with a Mozilla account

- Where: the **Connect your Zen Spaces** card in the overview of an empty space, or **⋯ › Settings › Connect your Zen Spaces** (the card at the top of Settings).
- Two ways in, chosen on the first page (each page has a small link at the bottom to switch to the
  other).
  Mozilla's pages follow Koan's theme (Android 13+):
  - **Email and password** on Mozilla's own accounts page, shown inside Koan. Two-step
    verification codes are asked there if your account uses them.
  - **Sign in from your computer:** on the computer, open Zen › Settings › Sync › **Connect
    another device**; on the phone, tap **From your computer** (Koan asks for the camera only
    then; if it was refused for good, "Allow the camera" opens Koan's app settings) and point it
    at the code, then confirm on the computer. The camera fills the screen, with the aim frame
    in the middle, the three steps under it, and Paste the link instead at the bottom. **Paste the link instead**
    works too if you copied the code's link (Google Lens…), and when Koan is the default
    browser, scanning the code with the phone's own camera opens it in Koan directly. When a
    sign-in link comes from another app, Koan asks first (**Sign in from another app?**, or
    **Replace your Mozilla account?** when you are already signed in); continue only if you just
    scanned the code on your own computer.
  - **Already signed in:** the sign-in page shows the current account (email partly hidden) and
    warns that signing in with another account replaces it on this phone.
- The session (email and password) or the long-lived token (from a computer) and the sync key are
  stored on the phone, encrypted with an Android Keystore key. Signing out revokes the token.
  There is no Koan server, no analytics, no telemetry.
- The sign-in identifies as Firefox desktop (email and password) or Firefox for Android (from a
  computer) to be let into Firefox Sync. This is unofficial: it can break when Mozilla changes
  something and may go against Mozilla's terms. Use it at your own risk.

### What is synced

Koan reads everything below. It writes back only what you turn on in **Settings › Mozilla
account › Send to your Mozilla account** (all off until you choose; see Two-way sync below).
Spaces, tabs and bookmarks are never written.

| From your account | What Koan does with it |
|---|---|
| Zen Spaces | Spaces, their icons (including icons picked with the Zia mod) and colours, essentials, pinned tabs, folders, split views, open tabs |
| Passwords | Autofill in pages, and the list in Settings › Passwords |
| Bookmarks | Search results |
| History | Search results (the 5000 most recently changed pages) |

- Spaces sync when Koan starts, when it comes back after more than 2 minutes, every 15 minutes
  while it's open, and on **Sync now**. Passwords, bookmarks and history follow a Spaces sync, at
  most every 30 minutes, and always on **Sync now**.
- **Sync now:** the status row at the bottom of the drawer, or Settings › your account card ›
  **Sync now**.
- Errors stay quiet: an amber dot on the drawer's status row (and on the overview's badge) when a
  sync failed, or "Sign in again" when the session expired.

### Two-way sync

**Settings › Mozilla account › Send to your Mozilla account**, three switches:

- **Passwords saved on this phone:** logins you save or add on the phone are added to your
  account (never an edit of one it has).
- **Change and delete passwords** (off by default): edits and deletions made on the phone change
  the account too. Off, deleting an account login only hides it on the phone.
- **History, both ways:** the pages you visit on the phone go to your account, and pages you
  remove on the phone are removed from it.

Before its first change to your account, Koan keeps a copy of what was there (still encrypted with
your account's keys) on the phone. Each run checks the account first, sends a small first batch and
reads it back, then the rest. Anything unexpected stops it and turns that switch off; the result of
the last run shows under each switch.

### Signing out

- **⋯ › Settings ›** your account card › **Sign out**, then confirm.
- Your Zen Spaces, and the account's passwords, bookmarks and history, leave the phone. Tabs you
  opened on the phone move to the **Phone** space. Logins saved on the phone stay.

---

## 2. Spaces

### How Zen maps to Koan

- Each Zen Space is a Koan space, with its name and icon. Its colour only tints the space's pill
  in the switcher and its small icons; cards and pages stay neutral.
- A Space's **open tabs** are the cards in its stack (Zen's "sync normal tabs" must be on for
  them to come over).
- Its **essentials** and **pinned tabs** (with Zen folders) live in the **drawer**.
- A Zen **split view** is one card in the stack.
- Tabs you open on the phone go in the current space and stay on the phone.

### Switching spaces

- **In the overview:** swipe sideways on the dock, or tap a space icon in the switcher row. One
  light tick per switch.
- **In a page:** long-press the address pill (a tick: "space mode", the pill shows the current
  space), then slide sideways without lifting: you scrub through your spaces, a tick per space,
  the space under your finger highlighted. The steps fit your screen: sliding towards an edge
  always reaches the first or last space a little before the edge, however many spaces you have.
  Lift on a space to open its current tab (or its overview if it has none). Lift where you started
  to cancel.

### Essentials, pinned tabs and folders (the drawer)

- Open the overview, then swipe up on the dock (or tap the small handle at its top).
- The drawer has two heights: **compact** (about half the screen) and **full** (when there's more
  to show). Swipe up for full, down for compact, down again to close. A tap above it or Back closes
  it too. Every space opens at the same height, the tallest space's, and the whole dock stays under
  three quarters of the screen; a longer space scrolls inside (#11).
- Top: the essentials grid (4 per row, all of them). Below: pinned tabs and Zen folders. Tap a
  folder to fold or unfold it (remembered on the phone only). Tap a tab to open it.
- At the bottom: the sync status row (tap it to sync now, or to connect / sign in again).
- An essential or pinned tab you open also gets a card in the stack while it's open. Closing that
  card only unloads it; its row in the drawer stays.

### Landscape: the sidebar

Turn the phone sideways (with its auto-rotate on) and the dock becomes a sidebar.

- **Folded or open:** the arrow at its bottom. Folded, it shows icons only; open, it has the address
  pill, the tab counter, Essentials, pinned tabs, tabs and the space row. It stays as you left it,
  also after Koan was closed.
- **Order:** as in Zen, New tab is above your tabs and the newest tab is first. Pinned tabs and
  Essentials keep their own order.
- **Spaces** (sidebar open): tap one, slide along the row, or swipe the list sideways.
- **Hold a tab** and drag to move it, or let go for its card: a preview with Pin, Add to Essentials
  and Close. This stays on the phone.
- **Search** opens at the top of the screen, its results in one row of cards. **Find in page** is in
  the sidebar. The ⋯ menu slides out from under it.
- **Side and colour:** Settings › Display.
- Turning the phone keeps your page, your search and what you typed. A tablet and a small
  split-screen window keep the dock.

---

## 3. The tab overview

- Open it: swipe up on the dock in a page, or tap the tab count.
- **The depth stack:** your tabs as cards, newest at the bottom (closest to your thumb), older ones
  shrinking into a pile above. Lit from above, each card casts a soft shadow on the one behind it
  and around the pile, with a thin edge and a header a little lighter at the top. The overview
  opens centred on your current tab.
- **Scroll:** drag up and down in the card area; flings coast.
- **Open a tab:** tap the card in front. Tap a card in the pile or the one peeking below to bring it
  to the front.
- **Close a tab:** swipe the front card sideways (past about a third of its width, or a quick
  flick, at any speed or angle), or tap its ✕: it goes at once, the card on the
  side you last scrolled from comes forward, and a **Tab closed · Undo** toast follows (Undo puts
  it back in its place, with its page history). A pinned tab or essential's card is only unloaded
  (see above).
- **Mouse wheel or trackpad:** scrolls the stack.
- **Reorder:** long-press a card, drag it, drop it. Within the same space only.
- **New tab:** tap the dock's search field ("Search or type URL"). The search sheet opens right
  away. An empty space shows a button for it too.
- **History and Settings:** the clock (left) and the gear (right) on the dock. Long-press the clock
  for **Recently closed**.
- **Back to the page:** swipe down on the dock, swipe down on the header, tap **‹** in the header,
  or Back.
- Up to 4 tabs stay live; the others are saved and reload where they were when you open them.
  Cards show a screenshot of the page; tabs that were never opened on the phone show their site's
  icon instead.
- Koan reopens on your last space and tab after being closed or killed by the system.
- **Card headers:** the page title over its site (e.g. `en.wikipedia.org`). A title ending with the
  site's own name ("… - Wikipedia") drops it, since the line below says it already.
- **Sync failed:** a small amber dot after the space name. Tap it to try again (or to sign in
  again). Nothing shows while syncing or when all is well.
- **Private:** the switch at the right of the header. See [Private browsing](#14-private-browsing).

### The start page

When you come back to Koan after not using it for a while (1 hour by default; Settings › **Start
page**: 30 min, 1 h, 4 h or Never), it opens on a start page instead of your last tab. You can also
open it yourself: long-press the tab counter › **New page**. The search field is ready to type,
keyboard up, and until you type the results show, from the top:

- the current space's **essentials** (tap one to open it);
- **Continue**, the tab you left: tap it to go back to it. It isn't there if that tab was closed
  meanwhile (in Zen, for example);
- your **recent tabs**;
- **Open link you copied**, right on the field, when you copied a link in the last 3 minutes (see
  below).

A tap beside the results puts the keyboard away: the results close and the start page shows the
space's name and essentials; a tap on the field brings the keyboard and the results back. With the
keyboard away, a swipe down leaves. The page never goes under the status bar.

**Open link you copied** also comes first in the search results when you open the search field,
until you type. Koan only offers a link copied in the last 3 minutes that Android already
recognises as a link: it looks at the clipboard's type and time first, and reads the text only
then, so Android's "pasted from your clipboard" notice only shows when there is a link to offer.
The same link is offered once, and never when it's the page already open.

The start page isn't a tab: a tab only exists once you search or open something from it. Back, a
swipe down or the field's ✕ take you back to your tab, leaving nothing behind. Koan never shows it
when a link or a share from another app opened it.

---

## 4. Gestures

One rule on the dock: **swipe up = one level deeper, swipe down = one level back.**

```
Page  ⇄  Overview  ⇄  Drawer (compact)  ⇄  Drawer (full)
     up →          up →                 up →
     ← down        ← down               ← down
```

- Everything follows your finger and settles with a spring. A step happens past about a quarter of
  the way, or with a quick flick; otherwise it springs back. One light tick per step.
- **Previous / next tab (in a page):** swipe the address pill left or right. The page and the
  neighbour tab's screenshot follow your finger. Keep swiping to go through several tabs; the tab
  you stop on loads. At the first and last tab it rubber-bands, no wrap-around.
- **Long presses on the dock** (each with a light vibration):
  - **the address pill:** space mode, then slide (see [Switching spaces](#switching-spaces)).
    Only the pill does this;
  - **back:** a small list of the pages before this one in the tab (icon and title, most recent
    first); tap one to go straight back to it;
  - **the tab count:** a small menu with **New page** (the start page), **Close tab** (the next tab shows, with a
    **Tab closed · Undo** toast; a pinned tab or an essential goes back to its row) and **Reopen
    closed tab** (the last tab closed in this space, in its place and with its history; greyed out
    when there is none);
  - **⋯:** Settings;
  - **History** (the clock, in the overview): Recently closed.
- **The dock hides** while you scroll a page down and comes back when you scroll up or a new page
  loads. A small scroll either way leaves it where it is, and once it starts moving it finishes
  that way. Only what the page itself scrolls moves it. A short page (one that would scroll no
  more than the dock's height once it had gone) keeps the dock and the status bar still: the page
  ends above the dock instead, so its last lines still scroll into view (pull to refresh still
  works there).
- **A page's own bottom bar** (a chat's message field, a search box, a cookie banner) sits right on
  the dock and follows it down as it hides, to the bottom of the page. Below the page there's a
  solid strip where Android's navigation bar is.
- **Typing in a page:** when you tap a field in the page, the dock steps aside and the page ends at
  the keyboard, so the field shows right above it. The dock comes back when the keyboard goes.
- **Pull to refresh:** at the top of a page, pull down: the page becomes a card with rounded
  corners and a soft shadow and uncovers a pink-to-blue gradient, with the K fading in; it locks
  with a small pop and a tick past the refresh point. Let go to reload: the K spins and always comes
  to rest upright. The page goes back up as soon as the reload shows (new content, an error page,
  another address), after half a second at least; if nothing shows within 1.5 s it goes back up
  anyway and the address bar's load line carries on. A pull can start again at once. Pages that handle the touch
  themselves (maps, drawing apps, sites with their own pull) keep their own gesture.
- **Toasts** (the small bar at the bottom: "Tab closed · Undo", "Opened in background · Switch",
  a finished download): swipe one sideways or down to dismiss it early, without its action. A toast
  steps aside when a sheet, a card or a full page (History, Settings, Downloads) opens.

### Back

- In a page: back through the page's history first. When there's nothing left to go back to:
  - a tab another app opened (a link from a chat, an email…) closes, and you're back in that app;
  - a tab opened from a link in another tab closes, and you're back on that tab;
  - any other tab closes and the next one in the stack shows, with a **Tab closed · Undo** toast
    (Undo brings it back with its page history): the page shrinks into a card that slides away, over
    the tab underneath. After the space's last tab, the overview opens, with the same toast;
  - a pinned tab or an essential never closes: the overview opens, as before.
- A full screen video: Back leaves full screen first.
- In the overview: back to the current tab.
- On the start page: back to your tab (the keyboard goes with it).
- Any sheet, card or panel (menu, drawer, a prompt, Settings, History, Downloads): Back closes it,
  or goes back one page inside it.
- The search field and find in page: one Back (the gesture or the key) closes both the keyboard
  and the field.

---

## 5. Search

### The search sheet

- Tap the address pill: the address is selected, ready to type over. The page behind dims at once.
- A long address scrolls to keep the cursor in view, also while you drag the cursor handle to an
  edge; you can drag the text itself to scroll it.
- Results stack up from the field as cards. The card on the field is always the best result:
  what **Go** on the keyboard would do (it shows an **Enter** hint). Above it, less and less
  relevant cards; empty ones are hidden. Past the top of the screen the stack scrolls.
  - **Nothing typed yet:** a link you just copied (**Open**), then your 2 most recent tabs.
  - **A word:** the completed site if there is one, else "Search <engine> for …"; then 3
    suggestions from your engine (the part you haven't typed in bold; the arrow puts one in the
    field to keep typing); then **Open tabs** (2, in any space: a tab in another space shows that
    space), **History** (2) and **Bookmarks** (2), ranked by how often and how recently you
    visited them. A page that's already open shows only as its tab.
  - **An address** (no space, with a `.`, `/` or `:`): the completed page or the address itself,
    then open tabs, history and bookmarks. No search suggestions.
  - **`@yt cats`:** "Search YouTube for …", then 3 of YouTube's suggestions. Before anything is
    typed after it, the card reads "Search YouTube · Type to search YouTube" (Go waits for text).
- **Shortcut chip:** `@yt` followed by a space (or YouTube picked under "Search with") turns into a
  small chip at the start of the field (the engine's icon and name), the search typed after it.
  Backspace with nothing after the chip removes it (back to a normal search). Tap the chip to pick
  another engine: what you typed stays. Typing instead closes "Search with" and searches with
  the chip's engine. The field keeps its gradient ring while the chip is there.
- The ✕ in the field empties it (the chip too) and keeps the search open; on an empty field it
  closes the search.
- Pasted text goes on one line (line breaks and tabs become spaces), and a link broken over
  several lines is joined back.
- On Android 12 and up the page behind is blurred under a light veil; on Android 11 it is a
  stronger veil without blur.
- What matches: under 3 characters, only the start of a site's address (`sa` → samsung.com). From 3
  characters, also the start of a word in the page's title.
- **Inline completion:** the field completes the best matching site as you type (`git` →
  `github.com — GitHub`). Keep typing to replace it, or Backspace to remove it. It only completes
  to open tabs, bookmarks and sites you visit often or recently, never to sign-in or redirect pages.
- **Go** on the keyboard: opens the completed page (switching to its tab if it's open). Otherwise
  it opens what you typed as an address, or searches it.
- Tap a result to open it; tap a suggestion to search it. Tap beside the cards to close.

### Search engines

- **⋯ › Settings › Search engine:** DuckDuckGo (default), Google, Brave Search, Startpage or Baidu,
  and your own engines. Tap one to make it the default.
- **Add a search engine** (at the end of the list): a name, the search address with `%s` where the
  words go (`https://example.com/search?q=%s`, https only), an optional `@shortcut` (not one Koan
  already uses), and an optional suggestions address (`%s` too; empty = no suggestions). Each
  field says what's wrong as you type.
- Your engines work like the built-in ones: default search, `@shortcut` in the picker (with the
  site's icon), suggestions if they have an address for them. **Edit** on their row changes or
  deletes them (a toast confirms; Undo brings a deleted one back). Built-in engines can't be
  deleted. Deleting the default one makes DuckDuckGo the default again.
- **⋯ › Add this search engine:** on a page that declares a search engine (most self-hosted
  SearXNG instances, many sites), the menu offers it, with the form already filled in. Hidden when
  Koan already has an engine for that site.
- **Settings › Search suggestions** turns suggestions off entirely. They come from the chosen
  engine; if it's slow or unreachable you simply get none, and local results never wait for it.

### @ shortcuts

- Type **@** in the field: a picker rises on the keyboard's tray and shows **Search with** (DuckDuckGo `@ddg`, Google `@g`,
  Wikipedia `@wiki`, YouTube `@yt`, Baidu `@bd`) and **Search in** (Tabs, History, Bookmarks).
- Tap one, or type it: `@wiki koan` searches Wikipedia, with that engine's own suggestions. A
  picked engine turns into the top card ("Search Wikipedia") in one motion, and into the field's
  chip.
  `@history docs` searches only your history (up to 8 results).
- Wikipedia searches in your phone's language.

### Home-screen widget

- Long-press the home screen › Widgets › **Koan search**. It's 4 × 1 and resizes sideways from 2 to
  5 cells. At 4 and 5 cells it shows the mic and the QR icon, at 3 cells only the mic, at 2 cells
  just "Search".
- **Tap the bar:** Koan opens on the start page with the search field focused and the keyboard
  up ("Open link you copied" shows as usual).
- **Mic:** Android's speech recogniser listens, then Koan searches what you said (a spoken site
  name like "example.com" opens the site). Phones without a recogniser show no mic.
- **QR icon:** the camera scanner, full screen with an aim frame in the middle (Koan asks for the
  camera the first time). A web link (http or
  https) opens in a new tab at once. Anything else (Wi-Fi codes, text, other apps' links) is
  shown first with **Copy** and **Open**, and Open searches it or opens it as a web address,
  never in another app.
- The widget always opens normal tabs, in the current space, even if Private was on. It does
  nothing in the background and never uses the network.

---

## 6. Page tools

### The ⋯ menu

Tap **⋯** in a page. It opens as a sheet at half height; swipe up for all of it, down to close.

- **Top row:** back, forward, the address (tap to edit it), copy link, reload / stop. Back, forward,
  copy link and reload close the menu; stop leaves it open.
- **New tab**, **Bookmark** (saved on the phone; the star fills), **Share**, **Find**.
- **Open in [app]**, with its icon, on a site that has an app on the phone (see
  [Links to other apps](#links-to-other-apps)), right under those four.
- The page: **Translate page** (see [Translate a page](#translate-a-page)), **Desktop site**
  (toggle), **Reader view** (only when the page has one), and **Protections** in private tabs
  (see [Private browsing](#14-private-browsing)).
- **History**, **Downloads**, **Add to Essentials**, **Add this search engine** (only on a page
  that offers one, see Search engines).
- At the bottom: **uBlock Origin** (its switch and how much it blocked here), **Site settings**
  (see below, with "Secure" / "Not secure") and **Settings**.

History shows without scrolling when the menu opens at half height.

### Find in page

- ⋯ › **Find**. The field replaces the address row; matches are highlighted in blue (the current
  one stronger) with a count like `3/12`.
- Enter or ↓ goes to the next match, ↑ to the previous one. You can tap the page to hide the
  keyboard and keep using ↑ / ↓.
- The page ends above the find bar while it's open, so a match on the last line still shows.
- In landscape with the sidebar, find is at the top of the sidebar, with the arrows beside it. A
  collapsed sidebar opens for it, and collapses again when you close find. While you type, the rest
  of the sidebar is hidden; it comes back with the keyboard closed, and opening a tab ends the find.
- ✕ or Back closes it.

### Reader view

- ⋯ › **Reader view** shows the article as plain text, in Koan's theme. The row shows only when
  the page can be shown that way.
- ⋯ › **Leave reader view** goes back. The address stays the article's.

### Add to Essentials

- ⋯ › **Add to Essentials** puts the page in the current space's essentials (in the drawer).
  **Remove from Essentials** takes it out again.
- For a tab that came from Zen, Koan adds a phone-only copy (Zen's own essentials aren't changed).
  An essential that came from Zen shows "In Essentials · From Zen" and can't be removed here.

### Site settings

- ⋯ › **Site settings** opens inside the menu: the site, whether the connection is secure, and
  what it may do.
- **Permissions:** everything you allowed or blocked for this site, each with a toggle (on =
  allowed). Something it never asked for isn't listed.
- **Reader view** toggle.
- **Clear site data:** asks first, then removes the site's cookies, storage, caches and sign-in
  sessions (you'll be signed out of it), and forgets its permissions so it asks again. Saved
  passwords are not touched. The page reloads.

### When a site asks for something

- Location, camera, microphone, protected content (DRM), persistent storage, cross-site cookies
  and local network access show a card: **Block**, **Always allow**, **Allow once**.
- Block and Always allow are remembered for the site (change them in Site settings). Allow once
  holds for this time only; dismissing the card blocks it this time only.
- For location, camera and microphone, Android also asks for its own permission the first time.
  For camera and microphone this happens before Koan's card.
- Web notifications are refused without asking: Koan can't show them yet.
- Video and audio with sound don't autoplay; silent autoplay is allowed.

### When a page asks you something

A page's questions open on Koan's floating card (swipe it down, tap outside or Back to cancel):

- **Drop-down lists:** tap an option to pick it (the current one is ticked, groups have small
  titles, a long list opens on the current option). For lists that allow several, tick them and
  tap **Done**.
- **Dates and times:** a calendar for dates (days outside what the page allows are greyed), the
  clock for times, the calendar then the clock for both, a year and its twelve months for a month,
  a calendar for a week. **Clear** empties the field.
- **Colours:** a set of swatches, or type a hex value.
- **Alerts, confirmations and questions** ("example.com says"); a text question opens with the
  keyboard up and the page's suggestion selected. When a page keeps opening them, the card offers
  **Don't let this page show more dialogs**: ticked, that page's dialogs stay quiet until the tab
  goes to another address.
- **Leave this page?** (unsaved changes), **site sign-in** (a username and password the site asks
  for itself), **wants to open a pop-up** (Allow / Block), **Send the form again?** (reloading a
  page you sent a form from).
- A page's **share** button opens Android's share sheet; a **folder** field Android's folder
  picker.
- **Printing** a page (its print button, or `window.print()`) opens Android's print dialog: print
  or save as PDF.

### Long-press on a link or an image

A light tick and a card showing what you pressed (the image, or the link's site, title and
address):

- **Link:** Open in new tab, **Open in background** (a toast "Opened in background · Switch"; tap
  Switch within 3 seconds to go to it), Copy link, Share link.
- **Video link** (a link straight to a video file, `….mp4`, `….webm`…): **Play video** first, in
  Koan's own player (see [Video player](#video-player)). A long-pressed video also offers Download
  video, Open video in new tab and Copy video link.
- **Image:** Save image, Open image in new tab, Copy image link. On a picture still showing a small
  preview (Google Images while the full image loads), Save image waits for the full image and saves
  that one ("Waiting for the full image…").
- When one card leads to another (Save image on a file you already have, a download confirmation
  then the duplicate card), the same card changes into the next one.

### When a page can't load

Koan shows its own calm page: an icon, one sentence, the site's name and a hint, and one button.
- **Offline, site not found, too slow, connection refused or cut, couldn't load:** Try again (or
  pull down). When the network comes back, the page in front reloads by itself; a tab with the
  offline page reloads when you switch to it.
- **Connected, but no site is found** (a Wi-Fi with no internet behind it, a network whose lookups
  fail): "Check the address" turns into "Koan can't reach the internet" once Koan has seen that
  another site can't be found either.
- Offline, a page that is still loading shows the offline page after about 4 seconds, even when
  a VPN app stays on and would make the engine wait much longer.
- **Certificate problems, Private's "no secure version", blocked pages:** Go back (or Close tab
  when there is nothing to go back to). There is no "continue anyway".
- A page that has already loaded is never replaced by an error: pulling down while offline keeps
  the page ("You're offline. The page stays as it is."), and a failed reload keeps it too.
- A site's own "not found" (404) page stays the site's page.

### Desktop site

⋯ › **Desktop site** asks the site for its desktop version, for this tab.

### Links to other apps

Phone numbers (`tel:`), email addresses (`mailto:`) and links meant for an app (`intent://`, or
an app's own link) open in that app when you tap them. A page can't open an app by itself, only
when you tap.

- A page's "Open app" button asks first, on a card with the app's name and icon: **Open in
  YouTube?**, **Open** or **Cancel**, and "Always for this site". When the link names an app that
  can't take it (disabled, or replaced by another app), Koan offers the app that really opens it.
- An app link with a web fallback opens the web page when the app isn't installed; without one, a
  toast says the app isn't installed. An app Koan can't see is offered as "another app".
- On a site that has an app on the phone, ⋯ shows **Open in [app]**, with its icon.
- A plain web link never asks: it opens in Koan.

### Uploading a file

A site's "choose a file" button opens Android's picker: your files, photos and the camera (for
fields that take pictures or videos). A field that asks for a capture opens the camera directly.
Koan asks for the camera permission the first time. Closing the picker leaves the field empty.

### Translate a page

Pages are translated on the phone with Firefox Translations: the text is never sent anywhere.
Each language is downloaded once (about 20–30 MB) the first time you use it.

- **On a page in a language that isn't on your phone** (any language in Android's Settings ›
  Languages, not only the first, counts as yours), a small **translate icon** pops into the end of
  the address pill. A tap on it opens a small card above the dock: **Translate to [your language]**,
  with ✕ and quiet links: **Always for [language]**, **Never for [language]**, **Never for this
  site**. The card also opens by itself, but only on a page with real readable text (an article,
  docs), when the language is clear, and never on a search engine's results (any engine in your
  list). Closed with ✕ or a tap outside, it doesn't open by itself again on that site until Koan
  restarts (the icon stays). It leaves after 20 seconds. Toasts say when it's translating and when
  it's done, with **Show original**.
- **⋯ › Translate page:** **From** and **To** (each opens a list with a search field and the
  sections Recent, On this phone and All languages, with download sizes; ‹ goes back), **Translate**,
  **Show original** and **Translate again** once translated, and the switches **Always translate**,
  **Never translate [language]** and **Never translate this site**.
- **Always translate [language]:** its pages are translated on their own, with a "Translated from
  [language]" toast and Show original.
- Long-press a language under **On this phone** to delete it from the phone (it asks first).
- **Settings › Translation** has **Offer to translate pages** (on; off, neither the icon nor the card
  shows, and ⋯ › Translate page still works), and lists your Always and Never languages and sites (Remove each), and the
  languages on the phone with their size (Delete).

### Full screen video

When a video goes full screen, the navigation bar and dock hide (and the status bar in landscape;
in portrait it stays, white on black, with the player's top row under it), and the screen turns
to the video's orientation (landscape, or portrait for a portrait video). With the phone's
auto-rotate on, once you turn the phone that way the screen follows the phone, portrait included
(a landscape video then plays with bars above and below). With auto-rotate off, it stays in the
video's orientation (a landscape video flips by itself between the two landscape sides), and when
you turn the phone to the other shape a small rotate button shows for about 3 s where the
full-screen button is (above the bottom bar while the controls show): tap it to turn the player,
or leave it and nothing changes.
The screen stays black while it turns, also when it turns back after you leave full screen. If Koan's layout ever stays at the old size after a turn,
or after leaving full screen, it notices and fixes itself within about 2 seconds. Swipe from an edge to see the system bars for a moment: swipes that start on
the top or bottom edge (the notification shade, going home) never move brightness, volume or the
timeline. Leaving Private, or Private locking, takes a private video out of full screen. Koan's own player then takes over from the site's controls: see
[Video player](#video-player). YouTube keeps its own controls.

### Video player

Koan's player, always dark, over a page's full-screen video and for videos Koan plays itself.

- **Tap** shows or hides the controls; they hide on their own while the video plays. Play/pause,
  10 s back and ahead, the timeline (press and slide to move), mute, picture-in-picture, lock and
  ⋯.
- **Double-tap** the left or right side: 10 s back or ahead, without showing the controls; each
  more tap on that side adds 10 s. (A single tap on a side shows the controls a moment later; in
  the middle, at once.)
- **Long press** while it plays: 2× speed while you hold (a "2×" badge shows).
- **Swipe up or down** on the left half for brightness, on the right half for volume.
- **Lock:** the controls and gestures stop until you tap **Unlock** (a tap shows it for 3 s).
- **⋯:** **Playback speed** (0.5×, 0.75×, Normal, 1.25×, 1.5×, 2×), **PiP on
  leave** (On / Off at the end, the icon crossed out when off; the same setting as Settings ›
  Picture-in-picture), and, on a page,
  **Download video** and **Use the site's controls** (Koan's come back the next time the video
  goes full screen). The ⋯ menu grows out of its pill. **Download video** stays in the player
  and says how it goes there ("Downloading · 2.8 GB" with the file's name, or that it failed). A
  streamed video still downloads when its page offers the same video as a plain file (a
  `<source>` of the video, or a link to the file, as on Wikimedia Commons, where the original
  file is picked). Otherwise it is greyed out, with why: a protected video (DRM), a streamed one
  (most big video sites) or a live one. For an address that doesn't end like a video file, Koan
  asks the site on the tap whether it is one. With the controls hidden, a tap anywhere shows them
  (a double tap on a side seeks).
- **Swipe down** from the middle, the exit-full-screen button or Back leave full screen; the page
  is where it was and the video keeps playing there.
- **YouTube** keeps its own controls.

**Picture-in-picture:** go home while a full-screen video plays (not a paused one), and it keeps playing in a small
window, with 10 s back, play/pause and 10 s ahead. Tap the window to come back. On a page's video
the window also has **Audio only**: the window closes, the video leaves full screen and its sound
keeps playing in the background with the media notification. (On phones that show only three
buttons: Audio only, play/pause and 10 s ahead.) Settings › Display › **Picture-in-picture**, on
by default.

**Koan's own player** (not a tab: closing it leaves the screen as it was) opens for:

- a video in **Downloads**;
- **Play video** on a long-pressed video link;
- a video file another app opens with Koan (from a file manager, or a link to a `.mp4`).

Its ✕ closes it, and a swipe down from the middle too. Its ⋯ has **Share**, **Open with another
app** and, for a download, **Delete** (it asks first); for a video link, **Download video** and
**Share link**. A video it can't play says "Koan can't play this video".

### Audio and video in the background

A page playing sound shows a media notification, also on the lock screen: the page's title and
icon, play/pause, and next/previous when the site offers them (YouTube does), with the video's
position on a timeline. When the page gives no artwork, the video's poster image is shown.
Playback keeps going with Koan in the background or the screen off.

---

## 7. Downloads

- A download you start (tapping a file link or a download button) begins at once, without asking.
  One a page starts on its own (a countdown, a script, a background tab) asks first, on a card
  with the file's name, size and site: **Download** or **Cancel** (a tap outside or Back cancels).
  A small ring in the address pill shows the progress. Tap the ring for Downloads.
- When it's done: the ring fills, shows a check for a moment, then goes (tap it meanwhile for
  Downloads); a toast with the file's name, size and site, and **Open**. A failed download says
  so, with **Retry**.
- A link that only downloads a file (from another app, or opening a new tab) doesn't leave an empty
  tab behind.
- Downloads keep going with Koan in the background. Android shows their progress as a notification
  (Koan asks for the notification permission the first time).
- **The same file again:** downloading a file that is already there (same address, or the same
  name in the folder) asks first, on a card with its thumbnail, name and folder: **Open** (the one
  already there), **Replace**, **Keep both** ("name (1).ext") or **Cancel**. Tap the name (or the
  pencil) to rename the new one. A file you deleted since doesn't count.
- **Downloads page** (⋯ › Downloads, the ring, or Settings › Downloads):
  - **In progress:** progress, pause / resume, cancel (or retry when it failed).
  - Finished downloads, one card per day (Today, Yesterday, then dates). Tap one to open it.
    Each shows a tile for its file type (PDF, DOC, ZIP… in the type's colour), or a small picture
    of the file for images and videos.
  - Swipe left to right to hide it from the list (the file stays), right to left to delete the
    file. Both have **Undo**; the file is only deleted once the toast is gone.
  - Long-press for selection mode: check files, then **Open** (or **Install** for an app),
    **Copy link**, **Share** or **Delete** for one, **Share** or **Delete** for several (deleting
    several asks first). Each day's header has **Select all** (then **Deselect**) for that day.
  - **Search downloads** at the bottom, and **Clear** next to it to empty the list (asks first; the
    files stay).
  - The chip at the top shows the folder; tap it for Android's own downloads view.
  - Downloads from private tabs only show while Private is on (masked), never in normal mode: not
    in the list, the ring, the menu's count or a "downloaded" toast. In Private, the **Private**
    pill next to the folder chip shows only them. **Clear** in normal mode leaves them alone.
- **Where files go:** the phone's **Download** folder. To use another folder: Settings › **Save
  downloads to** › **Choose a folder…** (Android's folder picker).

---

## 8. Passwords and autofill

- Passwords from your Mozilla account are copied to the phone; what goes back is up to you (see
  [Two-way sync](#two-way-sync)). Usernames and passwords are encrypted with an Android Keystore
  key; only the site is stored in the clear.
- **Filling a login:** tap a login field on a site you have logins for. Your accounts for that site
  appear as chips above the keyboard (usernames partly hidden). Tap one to fill. The key at the
  start of the strip opens the full list: pick one, then **Use** (or **Not now**).
- **Saving a new login:** after you sign in somewhere new, a card offers **Save in Koan** (or **Not
  now**). It's kept encrypted on the phone; it goes to your Mozilla account only if you turned on
  two-way sync for passwords. The next visit offers it like the others. Saving the same site and
  username again updates it.
- **Android's autofill service** (for example Google Password Manager or Bitwarden, chosen in
  Android's settings) can fill forms in normal tabs, next to Koan's own logins. Never in private
  tabs: their pages are never shown to it. Saving stays Koan's: only Koan's card asks, Android's
  own "save password?" doesn't show.
- **Passkeys:** website buttons to create or use a passkey can open Android's credential flow.
  The selected password manager may require Koan to be on its trusted-browser list. See
  [Known limitations](#13-known-limitations).
- **Settings › Passwords:** opening it asks for your fingerprint or the device PIN first; cancel
  and you stay on Settings. Once open, everything shows, with no lock or Unlock button. It locks
  again when you leave the Passwords pages or Koan goes to the background (coming back shows
  Settings). Screenshots, screen recordings and the recent-apps preview are blocked on these pages.
  - One row per site, with a search field and the site's icon when Koan already has it (never
    fetched for this list; otherwise a key). A site with several accounts says how many ("3
    accounts"); a site with one account shows its username.
  - **Add a password:** the round **+** at the bottom right: site, username, password.
- **Settings › Import from another browser:** passwords from a CSV file (Chrome: Password Manager
  › Settings › Export passwords; Firefox and most password managers export the same kind of file)
  and bookmarks from an HTML file (Chrome: Bookmark manager › ⋮ › Export bookmarks). Pick the file;
  Koan shows how many are new, how many it already has (same site and username, or same address:
  skipped) and how many it can't use, then **Import**. Imported passwords are saved encrypted on
  the phone like the others (and go to your Mozilla account only if "Passwords saved on this
  phone" is on); bookmarks become phone bookmarks. Firefox and Zen data come through sign-in
  instead. Delete the CSV afterwards: it holds your passwords in plain text.
  - Swipe a site right to left to delete it, or long-press for selection mode (**Visit**,
    **Delete**). A delete always asks first and says what it affects (this phone only, or your
    Mozilla account too), then offers Undo.
  - Tap a site: all the site's accounts on one page: where each comes from, its username and its
    password (hidden).
  - Tap a username or a password to copy it; **Reveal** shows the password, **Hide** hides it again.
    A site with one account also has a big **Copy password** button. A copied password is marked
    sensitive so Android hides it in clipboard previews.
  - Each account on a site's page has **Delete password**.

---

## 9. History and bookmarks

- Koan records the pages you visit, on the phone only. Redirect pages (the in-between steps of a
  sign-in, for example) are left out. Your account's history (5000 most recent pages) and bookmarks
  are added after each sync.
- **History page** (⋯ › **History**, or the clock on the overview's dock): the pages you visited,
  newest first, one card per day (Today, Yesterday, then dates). Pages from your desktop's history
  carry a small computer icon.
  - **Groups:** several pages of the same site visited one after another make one row: the site,
    "N pages · time range" and a chevron. Tap it to open the pages in place, again to fold them. A
    single visit stays a normal row; the same page twice in a row shows once.
  - Searching shows every matching page, without groups.
  - **Search history** at the bottom.
  - Tap a page: opened from a page (⋯ › History), it loads in that tab; from the overview, in a new
    tab.
  - Swipe a page right to left to remove it: a **Removed from history · Undo** toast follows. Swipe
    a group to remove all its pages at once. With two-way history sync on, it's removed from your
    account too; otherwise a page from your desktop is only hidden on the phone.
  - Long-press for selection mode: **New tab**, **Copy link**, **Share link**, **Remove** for one
    page, **Share** or **Remove** for several (a group: **Remove N visits**). Each day's header
    has **Select all** (then **Deselect**) for that day.
  - **Forget site** (selection mode, one page or one group): after a confirmation, removes every
    visit to that site (its subdomains too) and clears its cookies, site data and permissions on
    the phone. You're signed out of it.
  - **Clear** (next to the search field) opens **Clear browsing data**: History (on), Cached images
    and files (on), Cookies and site data (off: it signs you out of most sites), and in Private,
    when you have some, Private bookmarks (off). Desktop history is only hidden on the phone.
- **Recently closed:** the last 25 tabs you closed (from the overview, the tab count's menu or
  Back) are at the top of the History page, or long-press the clock on the overview's dock for the
  whole list. Tap one: it comes back in its space and place, with its back and forward history,
  and opens.
- Bookmark the current page with ⋯ › **Bookmark** (on the phone only). There's no bookmarks screen
  yet: use search.
- History and bookmarks are used by the search sheet, and `@history` / `@bookmarks` search only
  them.
- Signing out removes your account's history and bookmarks; what you visited and bookmarked on the
  phone stays.

---

## 10. uBlock Origin

- Koan installs uBlock Origin from addons.mozilla.org on its first start (this needs internet
  once). If you later turn it off or it's removed, Koan doesn't reinstall it.
- **The menu card** shows how many requests it blocked on the current page, and turns it on or off
  for every site.
- **Tap the card** for uBlock's own panel, inside the menu: the big power button turns it off for
  this site only, plus its counts and tools (element zapper, picker, dashboard).
- **Settings › uBlock Origin:** on/off, and how many requests it blocked over the last 7 days. If
  it isn't installed, the row offers **Install**.

---

## 11. Settings

⋯ › **Settings**, or the gear on the overview's dock (it slides up over everything; ‹ or Back
closes it).

| Setting | What it does |
|---|---|
| Account card | Connect (signed out), or open the account page: **Sync now**, **Sign out**, and the **Send to your Mozilla account** switches (see [Two-way sync](#two-way-sync)) |
| Search engine | DuckDuckGo, Google, Brave Search, Startpage, Baidu, and engines you added (**Add a search engine**; Edit on yours): see [Search engines](#search-engines) |
| Search suggestions | On by default; off = no suggestions at all |
| Start page | After how long unused Koan opens on the [start page](#the-start-page): 30 min, 1 h (default), 4 h, Never |
| Translation | Always / Never languages and sites, and the languages on the phone: see [Translate a page](#translate-a-page) |
| Default browser | Opens Android's choice to make Koan the default browser |
| Theme (Display) | Light, Dark, Follow system (pages follow it too) |
| Status bar (Display) | Show (default) or Hide on scroll. Hide on scroll: the status bar hides as the dock slides away and comes back with it (scroll up, or the top of the page), once the finger is up and the page has stopped moving, or at most 0.4 s after you lift your finger when you keep flicking (near the top, at once); while it's hidden, pages use the whole screen up to the camera and a swipe down from the top edge shows it for a moment. The page may jump for a frame as it comes back. Earlier "Hide" or "Hide status bar" settings become Hide on scroll. The search sheet, the overview, menus, Settings and the other pages still show it. In every mode, a pull to refresh never starts in the status bar's strip at the top of the screen |
| Sidebar side (Display) | With the phone held sideways. Left (default), Right, or Opposite camera: the sidebar changes sides when you turn the phone over, so the camera is always on the page's side. The ⋯ menu, a held tab's card and the toasts follow it |
| Sidebar colour (Display) | The landscape sidebar's colour. On space switch (default): the sidebar takes the colour of the space you change to, for a second. Always: it keeps it. Never in Private |
| Picture-in-picture (Display) | On by default: a full-screen video keeps playing in a small window when you leave Koan (see [Video player](#video-player)) |
| Passwords | See [Passwords and autofill](#8-passwords-and-autofill) |
| uBlock Origin | On/off, blocked this week, or Install |
| Private browsing | Lock private tabs, Allow screenshots, Search suggestions, Refuse cookie banners: see [Private browsing](#14-private-browsing) |
| All tabs | Bounce-tracking protection (on), Skip Google AMP pages (off), DNS over HTTPS (off): see [Private browsing](#14-private-browsing) |
| Downloads | The Downloads page |
| Save downloads to | The phone's Download folder, or a folder you pick |
| About Koan | Version, update check, **Take the tour**, links to the changelog, the privacy notice and the open-source licences |

**As the default browser:** links you open in other apps, web searches, and text or links shared to
Koan open as a new tab in your current space. So do links apps open "in the app" (Custom Tabs, as
in Discord or GitHub), and Back returns to the app. Koan is also offered in other apps' **Open
with** lists for web links, even when it isn't the default browser.

**Search in Koan:** select text in any app and pick **Search in Koan** in the selection menu (it
may sit under ⋯, near the end). A link or an address opens as it is; anything else is searched
with your default engine, in a new tab of the current space. Back returns to the app.

**Update check:** opening About looks once at Koan's GitHub releases and says **Up to date** or
**Update available** (tap it to open the release page and download the APK). If the check fails
(no network), tap the chip to try again. On a beta you are offered the next beta and the final
release; on a final release, only final releases.

**Update reminder:** once a day at most, when Koan starts, it also looks at its releases in the
background. When a newer version is out:
- the dock grows by one line at its top, wherever the dock is (over a page, and in the overview
  above the space chip; never on the start page's search sheet, never in Private): "Koan X is
  available", **Update** (opens the release page in a new tab) and ✕. When the dock hides as you
  scroll, the line hides with it. ✕, Update, a swipe down, or the first page you open or search
  you make send it away for that version;
- **Settings** shows an "Update available" row under the account card, **Koan X · Download ›**,
  until you've updated;
- the overview's gear has a small dot until you've opened Settings once for that version.

**Settings › About Koan › Check for updates** turns it all off (About still checks when you open
it). It is skipped when Obtainium installed Koan, since Obtainium checks for you.

**Privacy:** what Koan sends and to whom is in the [privacy notice](PRIVACY.md).

---

## 12. Themes

- **Light:** neutral greys and white. **Dark:** dark greys. **Follow system** by default.
- The space's colour only appears on its pill in the switcher and on small space icons.
- Pages that support it follow the theme (light / dark color scheme), from the next load.

---

## 13. Known limitations

- **Spaces and tabs are read-only:** only passwords and history can go back to your account (when
  you turn it on). Tabs opened, closed or moved on the phone stay on the phone; Zen desktop never
  sees them. Bookmarks aren't sent either.
- **Spaces you make or edit on the phone stay there:** Zen never sees them. Folders can't be edited
  yet, and a tab can't move to another space.
- **Landscape:** in a space with a folder, pins can't be reordered in the sidebar.
- **Unofficial sign-in:** see [Signing in](#signing-in-with-a-mozilla-account).
- **Android 11+ and arm64 only:** tested on Android 14 and 17; 11–13 are supported but less tested.
- **Long screenshots:** HyperOS's scrolling screenshot doesn't scroll Koan's pages yet (the next
  GeckoView update should help).
- **Old WebView warning on sign-in:** shown when Android System WebView is older than 92 (it can't
  load Mozilla's sign-in page), with a Play Store button; not yet tested on such a phone.
- **APK size (~228 MB):** almost all of it is GeckoView, the same engine as Firefox. Its native
  libraries are stored uncompressed so Android can load them straight from the APK instead of
  keeping a second, unpacked copy.
- **Passkeys that fail say nothing:** when your password manager refuses Koan (Google Password
  Manager does today: Koan isn't on its trusted-browser list), the site only sees its passkey
  request fail or get cancelled, and Koan shows no message. The engine sends the error straight
  to the page; Koan never sees it, and it can't tell it apart from you cancelling. Use another
  sign-in method on that site, or a password manager that lets Koan in.
- **Blocked-port pages:** the engine replaces the previous page in the tab's history, so that
  page offers Close tab instead of Go back.
- **Pull to refresh on Google results:** after a reload the page may come back a few pixels
  scrolled, so the next pull first scrolls it to the top.
- **After Koan closed twice in a row on one tab:** it starts on the overview, with a note, and that
  tab waits for your tap.
- **Pull to refresh in some chats:** a site whose message list scrolls inside the page (instead of
  the page itself) may reload when you pull down at the top of the list.
- **Not there yet:** web notifications, a bookmarks screen, other add-ons than uBlock Origin,
  adding a page to the home screen.
- **Not affiliated** with Zen Browser or Mozilla. Zen is an independent project; "Firefox" and
  "Mozilla" are trademarks of the Mozilla Foundation.

---

## 14. Private browsing

**Turn it on:** the switch at the right of the overview's header. The overview turns lavender
(light theme) or deep violet (dark theme), with a few stars; the header says **Private · Not
saved**, and the dock shows a **Private** pill instead of your spaces. Turn the switch off to go
back to your spaces: the private tabs stay where they are. The switch answers every tap, even
in the middle of the slide: it turns around from where it is and ends on your last tap. Back on
Private's overview also leaves Private.

**Private tabs are one set, apart from your spaces.** They stay open until you close them, also
after Koan is closed, killed by the system or the phone restarts. **But sites sign you out when
Koan restarts:** the engine keeps private cookies and site data in memory only, so they are gone
whenever Koan's process ends (HyperOS ends it often in the background). What comes back is each
tab's page and its Back history, saved on the phone **encrypted** with a key from the phone's
secure hardware (Android Keystore), never in plain text. Their screenshots are never written to
the phone: a private card shows the site's icon after a restart until you open it.

**When you close the last private tab,** its cookies, site data and cache are deleted, and so is
the saved file. Koan opens in normal mode after a restart; Private is one tap away.

**Locked:** opening Private asks for your fingerprint or the phone's PIN when you have private
tabs or private bookmarks, after 1 minute away from Koan or once the screen turned off. A private
video's picture-in-picture window counts as Private open: the minute starts once the window is
closed or Audio only plays. While locked, Private shows
only **Unlock** and **Back to normal tabs**. (Settings › Lock private tabs, on by default.)

**What Private does**

- Nothing goes to your history, search suggestions, **Recently closed** or your Mozilla account,
  and private tabs never sync.
- **Private search** suggests only your bookmarks and your private tabs; nothing you type is kept.
  Suggestions from the search engine are off (Settings › Search suggestions, under Private
  browsing).
- **No screenshots or screen recordings** of Koan while Private shows, and Android's recent apps
  show a blank card (Settings › Allow screenshots, off by default).
- **The keyboard doesn't learn** from what you type, in Koan's own fields and in pages.
- **HTTPS only:** private tabs open sites over HTTPS. A site without it doesn't open, and a message
  says so (open it in a normal tab).
- **Tracking protection:** tracking content, social trackers, email trackers and cryptominers
  blocked, and every site's cookies kept apart from the others' (Total Cookie Protection). uBlock
  Origin runs in private tabs too.
- **Fingerprinting protection:** Firefox's own (canvas and other values slightly randomised per
  site). Not the Tor Browser-style mode, which breaks many sites.
- **Cleaner links:** tracking parameters are removed from links you open, type or paste (click IDs
  such as `fbclid` and `gclid`, and `utm_…` campaign tags).
- **Google AMP links** open the original article instead of Google's AMP copy (pages a site hosts
  as AMP itself are left alone).
- **Global Privacy Control:** each private tab tells sites you don't want your data sold or
  shared. It is a request: sites may ignore it, and only some laws make it binding.
- **Protections switch:** ⋯ › **Protections** turns tracking protection off for one site that
  breaks (it reloads); it stays off for that site until the last private tab closes.
- **Refuse cookie banners** (Settings, off by default): where Firefox's rules know the site, its
  cookie banner is answered "reject" for you.
- **Downloads** from private tabs go to the phone's Download folder and show in Downloads with a
  small mask, only while Private is on, until Koan restarts (the files stay).
- **Private bookmarks:** the ⋯ menu's star in a private tab saves a private bookmark, kept apart
  from your normal ones and shown only in Private (private search suggests them first, then your
  normal bookmarks). They are saved on the phone encrypted with a Keystore key, never synced, and
  stay after the last private tab closes and after a restart (the lock covers them too). Unstar
  one to remove it, or **Clear browsing data** › **Private bookmarks** (in Private, off by default)
  for all of them. A page bookmarked in normal mode shows unstarred in a private tab.

**What Private doesn't do**

- **It doesn't hide your IP address or your location.** Sites, your network (Wi-Fi owner, mobile
  carrier) and your employer or school can still see what you visit. For that you need a VPN or
  Tor Browser.
- It doesn't stop sites from recognising you if you sign in.
- It doesn't keep you signed in across restarts (see above).
- Files you download and private bookmarks stay on the phone after Private ends.

**For all tabs** (Settings › All tabs)

- **WebRTC** (video calls in a page) never shows your phone's local network addresses to sites.
  Your public address is the one every site sees anyway (see above). Always on.
- **Bounce-tracking protection** (on by default): sites you only pass through on a redirect, which
  are known to track, have their data cleared. The engine can't limit this to private tabs.
- **Skip Google AMP pages** in normal tabs too (off by default).
- **DNS over HTTPS** (off by default): Koan looks up site names through Mozilla's resolver (run by
  Cloudflare) over an encrypted connection, falling back to the phone's DNS if it fails. Your
  network no longer sees which sites you look up, the resolver does. Android's own **Private DNS**
  setting does the same for every app.
