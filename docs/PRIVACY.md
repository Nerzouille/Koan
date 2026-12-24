# Privacy notice

Koan is a personal browser with no account of its own, no analytics, no telemetry, no ads and no
crash reporting. Nothing about you or your browsing is sent to the people who make Koan.

## What stays on the phone

Your tabs, history, bookmarks, downloads, site permissions and settings are kept on the phone.
Your Zen Spaces and their tabs come from your Mozilla account and are never sent back. The
passwords and Mozilla account keys Koan keeps are encrypted with a key held by Android's Keystore. Passwords you save in Koan stay on this phone unless you turn on two-way sync for
passwords (Settings › Mozilla account): then they are added to your account, end-to-end encrypted
like the rest of Firefox Sync. History goes back to your account only if you turn that on too.

Private tabs are saved in one file on the phone, encrypted with a Keystore key, so they come back
after a restart; that file is deleted when you close the last private tab. Their cookies and site
data are kept in memory only. Koan never downloads an icon for a private tab: it shows one only if
it already has it. Screenshots and screen recordings of private tabs are blocked unless you turn on
Settings › Private browsing › Allow screenshots.

A private video can go to picture-in-picture when you leave Koan (Settings › Picture-in-picture):
its small window shows the video over other apps, and Android's screenshot block doesn't hide what
the window shows. While that window is on screen, it counts as Private being open: the private
lock's 1-minute timer doesn't run. The time away starts once nothing private is on screen: the
window closed, **Audio only** (the sound goes on with no picture), or the screen turned off (which
locks Private at once, as always). Turn picture-in-picture off to keep private videos from leaving
Koan's screen.

Bookmarks made in private tabs are kept apart from your normal bookmarks, in their own file on
the phone, encrypted with their own Keystore key. They are never synced and never shown outside
Private. That file stays when the last private tab closes.

Translation runs on the phone (Firefox Translations): the text of a page is never sent anywhere.

When you tap **Save image** on a picture that is still a small preview, a small part of Koan
built into the engine looks at the page where you long-pressed to find the full image. It only
remembers the spot of your last long-press, in that page, and reads nothing before you tap Save.

The Passwords list shows a site's icon only if Koan already has it from your tabs or history; it
never downloads an icon for that list, so no site and no icon service learns which sites you have
saved logins for. Screenshots, screen recordings and the Recents preview are blocked on the
Passwords pages.

On Android 14 and up, GeckoView can send a website's passkey request and origin to Android's
credential system for the selected password manager. The password manager handles verification
and passkey storage.

If an autofill service is chosen in Android's settings (for example Google Password Manager), Android
shows it the forms of pages in normal tabs and their site, so it can fill them. Pages in private
tabs are never shown to it, and neither are Koan's own fields (the address field, Find in page,
prompts) while Private shows.

The home-screen widget makes no request of its own. Its mic hands your voice to Android's speech
recogniser (the one your phone uses, often Google's, which may send the audio to its provider);
Koan only gets the text back. Its QR scanner reads codes on the phone, from the camera's
preview, which Koan never records or sends anywhere.

While a page plays audio or video, its title and icon show in Android's media notification,
including on the lock screen. Links like `tel:` or `mailto:` are handed to the app you choose,
only when you tap them.

When you open the ⋯ menu, Koan asks the page on screen whether it offers a search engine (the
"Add this search engine" row). Only then, and only if the page declares one, its description is
downloaded from that same site, as the page itself would. Nothing is sent anywhere else, and
nothing happens on pages you only browse.

## The servers Koan talks to

Besides the sites you open, Koan connects to these:

| Server | When | What it gets |
|---|---|---|
| Mozilla accounts and Firefox Sync (`accounts.firefox.com` and its `api.`, `oauth.` and `profile.` servers, `token.services.mozilla.com`, Sync storage) | When you sign in, and when Koan syncs | Your sign-in, then requests for your Spaces, passwords, history and bookmarks, and (only with two-way sync on) the passwords and history Koan sends back. Sync data is end-to-end encrypted: Mozilla can't read it. |
| Your search engine (DuckDuckGo, Google, Brave Search, Startpage, Baidu, or an engine you added yourself), and Wikipedia or YouTube suggestions (`<language>.wikipedia.org`, `suggestqueries.google.com`) while you use the `@wiki` or `@yt` shortcut | When you search, and while you type if search suggestions are on | What you type in the search field. No suggestions are asked for text that looks like an address with a path (it has `/` or `://` and no space), but a bare site name such as `example.com` is sent like any other word. Turn suggestions off in Settings. An engine you add gets your searches (and, if you gave it a suggestions address, what you type) exactly like the built-in ones: only add engines you trust. |
| The sites Koan shows an icon for, including ones you never opened on this phone: your synced Zen tabs, synced history, search results, a long-pressed link | When the icon isn't on the phone yet (never for the pages of your private tabs). A larger icon in place of a small one: see below | A plain request for the site's page and its icon files (and its web app manifest, a small file that lists icons, when the page has no large one), without cookies. For a few Google and Shopify pages, the icon comes from that company's icon address (`ssl.gstatic.com`, `calendar.google.com`, `cdn.shopify.com`). |
| DuckDuckGo's icon service (`icons.duckduckgo.com`) | When a site's own icon can't be found | The site's domain name only. Never for local network addresses. |
| Mozilla's translation models (Firefox's Remote Settings servers) | The list of languages at start; a language's model the first time you translate from or to it | A normal download; a model is about 20–30 MB. The page's text is not sent. |
| GitHub (`github.com`) | Once a day at most, at launch, the releases feed on github.com, unless you switch it off (Settings › About Koan › Check for updates) or Obtainium installed Koan; and each time you open Settings › About Koan | A request for Koan's public releases feed, to tell you whether an update exists. Nothing about you or your browsing is sent. |
| Mozilla Add-ons (`addons.mozilla.org`) | On first start, to install uBlock Origin (or when you install it from Settings) | A normal download request. |
| Mozilla's DNS over HTTPS resolver (`mozilla.cloudflare-dns.com`, run by Cloudflare) | Only if you turn on Settings › DNS over HTTPS (off by default) | The names of the sites Koan looks up (instead of your network's DNS server). |

**Larger icons, only while you visit.** Zen often syncs tiny icons. When you have a normal tab's page
open on screen and its icon is small, Koan asks that site for a larger one: its front page (not the
address you are on), then its icon files, without cookies. Once you leave the page
or Koan it starts no new request, then or later, and it keeps the result so a site is not searched twice.
Never in private tabs, and never for a synced tab you only see in a list.
A few addresses are an exception, because their icon depends on them: for Google Maps, Travel and Finance, Koan asks the
page you are on instead of the front page, without what follows a `?` or `#`; for Google Docs,
Calendar and Shopify's admin it asks for no page at all, only icon files (the company's icon address
above, then the site's usual ones).

When a site's name can't be found, Koan looks up one other name, `accounts.firefox.com` (or
`github.com` if the site was Mozilla's), to tell a wrong address from a network that doesn't work.
It asks your phone's usual DNS server for that name and nothing else: it doesn't connect to either
site, and the site you tried isn't mentioned.

A link to a video file (`…/clip.mp4`) that another app opens with Koan first gets a short `HEAD`
request to that same address, to ask whether it really is a video (Koan's player) or a page (a
tab). It goes to the site you opened, nowhere else. The video player's **Download video**, on a
video whose address doesn't end like a video file, sends a `HEAD` request to the video's address
when you tap it (never before), to check it is a file. That one goes through the engine like the
tab's own requests: in a private tab, through the private session (its cookies, never the normal
ones), and only over HTTPS. A video downloaded from a private tab downloads the same way and stays
a private download.

When you long-press an image, Koan downloads it again from its address (up to 4 MB) to show the
preview. When you play a video link in Koan's player ("Play video" on a long-pressed link, or a
video another app opens with Koan), Android's media player streams it from that address. Neither
request carries the site's cookies.

Koan's own small requests (search suggestions, image previews, the video check and the
video poster) send the engine's own User-Agent, the one every page already sees: no phone model
or build. Icon requests send a common phone browser's User-Agent, with no details of your phone.

For the media notification, the poster image a page gives its video (when the page sets no
artwork of its own) is downloaded from the address the page names. Koan makes that request
itself, without the page's cookies and without content blocking. Never for a private tab: its
notification has no poster.

uBlock Origin then downloads its filter lists from its own sources, as it does in any browser.

GeckoView, Firefox's engine that Koan runs on, also does what Firefox does on its own: it checks
now and then whether the network works (a small unencrypted request to
`firefox-portal-detection.com`), and it fetches Firefox's Remote Settings at start and about once a
day (tracker-blocking lists, certificate revocation lists, add-on block lists, cookie-banner rules).
These lists are downloaded to the phone; the pages you visit are not sent to anyone.

## Deleting your data

- **Settings › Mozilla account › Sign out** removes your account's passwords, bookmarks and history
  from the phone.
- **History:** swipe a page right to left to remove it. **Clear** › **Clear browsing data** deletes the
  phone's history and cached files, and if you choose, every site's cookies and site data. Clear
  browsing data never deletes your account's history. Removing single pages from History removes
  them from your account too, but only while two-way history sync is on: pages removed while it
  was off stay in your account.
- **Private tabs:** closing the last one deletes the saved private tabs, their cookies and their
  site data.
- **Private bookmarks:** unstar one in a private tab, or, in Private, **Clear browsing data** ›
  **Private bookmarks** deletes them all and their file.
- **Translation languages:** Settings › Translation › On this phone › Delete.
- **Site settings › Clear site data** clears one site's cookies, storage and permission answers.
- Uninstalling Koan removes everything it stored.

Koan is not affiliated with, endorsed by or connected to Zen Browser or Mozilla.
