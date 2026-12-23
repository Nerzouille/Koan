# Google Play Data safety form: proposed answers

Status: **draft for the owner's review (2026-12-19).** Nothing filled in Play Console. Every
answer quotes the line of `docs/PRIVACY.md` that backs it (the version on this branch, i.e. `dev`
as of 2026-12-19). Where PRIVACY.md does not settle the answer, the row says so and the point goes
to [Open questions](#open-questions) instead of being guessed. Plan:
`docs/plans/PLAY_STORE_PLAN.md` §3.4.

**Which PRIVACY.md.** `feat/play-store` (unmerged) changes it: a Settings switch for site icon
requests (so those requests become optional), "over HTTPS, or plain HTTP for an `http://` page"
for icons, a Google Play section and a contact section. If that branch is merged first, re-check
rows D2, D3 and the encryption answer against the merged text (marked ⟳ below).

## Play's rules used here

From Play's Data safety help page (as summarised in the plan, read 2026-12-16; *[verify]* the
current wording in Play Console):

- **Collected** = sent off the device by the app. **Shared** = transferred to a third party.
- Not declared: data processed only on the device; data sent with end-to-end encryption that the
  developer can't read; data from a WebView/browser "in which users are navigating the open web";
  sharing the user starts and reasonably expects.
- The developer here receives nothing at all: Koan has no server.

> "Koan is a personal browser with no account of its own, no analytics, no telemetry, no ads and
> no crash reporting. Nothing about you or your browsing is sent to the people who make Koan."
> (PRIVACY.md, first paragraph)

## Section 1: Data collection and security

| Question | Proposed answer | Backing line |
|---|---|---|
| Does your app collect or share any of the required user data types? | **Yes**, if the owner keeps any of D1–D3 below as declared; **No** only if all of them are judged exempt (see Q1–Q3). Recommended: Yes, with the few rows below. | Server table: Mozilla accounts, search engine, icon services. |
| Is all of the user data collected by your app encrypted in transit? | **Yes, with one doubt** (Q4). Declared data (D1–D3) goes over HTTPS as far as PRIVACY.md says; it never states the protocol for search engines and site icons on this branch. | "a small **unencrypted** request to `firefox-portal-detection.com`" is the only plain-HTTP request PRIVACY.md names, and it carries no user data ("the pages you visit are not sent to anyone"). |
| Do you provide a way for users to request that their data is deleted? | **No developer-held data to delete.** Proposed: **Yes**, pointing to the on-phone deletion paths and Mozilla's account deletion for D1 (Q5). | "Deleting your data" section: Sign out, Clear browsing data, closing the last private tab, uninstalling. |
| Account creation | Koan creates **no account**. It signs in to an existing Mozilla account. | "Koan is a personal browser with no account of its own". |

## Section 2: Data types

Legend: **Declare** = proposed to tick in the form. **Not declared** = exempt, with the reason.

### Declared (proposed)

| # | Data type (Play category) | Collected / shared | Optional? | Purpose | Backing line | Notes |
|---|---|---|---|---|---|---|
| D1 | **Personal info › Email address** (Mozilla sign-in) | Collected; shared with Mozilla: **owner decides** (Q1) | Optional (Koan works without an account) | App functionality (sync) | "Mozilla accounts and Firefox Sync (`accounts.firefox.com` …) · When you sign in, and when Koan syncs · Your sign-in, then requests for your Spaces, passwords, history and bookmarks" | Sign-in is not end-to-end encrypted (the sync *data* is). Most sync clients declare it. Safer to declare. |
| D2 ⟳ | **Web browsing › Web browsing history** (domain names only) | Shared with DuckDuckGo | Required on this branch; optional once the icon switch from feat/play-store is in | App functionality (site icons) | "DuckDuckGo's icon service (`icons.duckduckgo.com`) · When a site's own icon can't be found · The site's domain name only. Never for local network addresses." | Automatic, not started by the user, includes domains of *synced* tabs never opened on the phone. Strongest case for declaring. Alternative: drop the fallback in the Play build (Q2). |
| D3 | **App activity › In-app search history** | Shared with the chosen search engine; **owner decides** (Q3) | Optional (suggestions can be turned off; search itself is the user's action) | App functionality | "Your search engine … · When you search, and while you type if search suggestions are on · What you type in the search field." | Sending a search the user submits is user-initiated. Suggestions while typing are the gray part. |

### Not declared

| Data | Reason | Backing line |
|---|---|---|
| Pages, forms, logins, cookies, and what sites get through permission prompts (location, camera, mic) | Open web, the user's own navigation | "Besides the sites you open, Koan connects to these" (the sites themselves are the user's browsing). |
| Spaces, tabs, bookmarks, history, passwords synced through Firefox Sync | End-to-end encrypted; neither Mozilla nor Koan's developer can read it | "Sync data is end-to-end encrypted: Mozilla can't read it." |
| Passwords and history sent back (two-way sync) | Same, and only if the user turns each switch on | "(only with two-way sync on) the passwords and history Koan sends back." |
| Requests to the sites Koan shows an icon for (page + icon files) ⟳ | Goes to the site itself, without cookies; part of showing the web content. Borderline for synced tabs never opened on the phone (Q2) | "A plain request for the site's page and its icon files, without cookies." "never for the pages of your private tabs" |
| Icon addresses of Google and Shopify (`ssl.gstatic.com`, `calendar.google.com`, `cdn.shopify.com`) | Same company as the site whose icon it is | "For a few Google and Shopify pages, the icon comes from that company's icon address" |
| Page text for translation | Never leaves the phone | "Translation runs on the phone (Firefox Translations): the text of a page is never sent anywhere." |
| Translation models, Remote Settings lists, uBlock Origin and its filter lists, GitHub releases feed | Downloads; no user data beyond a normal request | "A normal download; a model is about 20–30 MB. The page's text is not sent." / "A normal download request." / "Nothing about you or your browsing is sent." / "These lists are downloaded to the phone; the pages you visit are not sent to anyone." |
| Captive portal check | No user data | "a small unencrypted request to `firefox-portal-detection.com`" |
| DNS over HTTPS (site names to Cloudflare's resolver for Mozilla) | Off by default; the user turns it on, replacing the network's DNS; **owner to confirm** (Q6) | "Only if you turn on Settings › DNS over HTTPS (off by default) · The names of the sites Koan looks up" |
| Image previews, video checks (`HEAD`), video streaming, media poster | Requests to the address the page or link names, part of browsing | "Koan downloads it again from its address (up to 4 MB) to show the preview." "It goes to the site you opened, nowhere else." "downloaded from the address the page names" |
| "Add this search engine" description | Fetched from the same site the page is on, only when the menu opens | "its description is downloaded from that same site, as the page itself would. Nothing is sent anywhere else" |
| Widget voice search | Handled by Android's speech recogniser, not by Koan | "Its mic hands your voice to Android's speech recogniser … Koan only gets the text back." |
| Widget QR scanner, camera | On the phone only | "reads codes on the phone, from the camera's preview, which Koan never records or sends anywhere." |
| Passkeys, autofill services | Android's own credential and autofill systems, chosen by the user (Q7) | "GeckoView can send a website's passkey request and origin to Android's credential system" / "If an autofill service is chosen in Android's settings … Android shows it the forms of pages in normal tabs" |
| Media notification (title, icon) | On the phone (Android's notification) | "its title and icon show in Android's media notification, including on the lock screen." |
| `tel:` / `mailto:` links | Handed to an app the user picks, on tap | "handed to the app you choose, only when you tap them." |
| Crash logs, diagnostics, analytics, advertising ID, device IDs | Koan has none | "no analytics, no telemetry, no ads and no crash reporting." |
| Location, contacts, photos, files, calendar, SMS, health, financial info | Not read by Koan for itself (sites may ask through permission prompts: open web) | No server row for any of them. |

## Section 3: Security practices (other questions)

| Question | Proposed answer | Backing line |
|---|---|---|
| Data encrypted in transit | See Section 1 (Yes, Q4 open) | |
| Users can request deletion | See Section 1 (Q5) | "Deleting your data" |
| Committed to the Families policy | No (target audience 18+ or 13+, plan §3.6) | Plan, not PRIVACY.md |
| Independent security review | No | Nothing in the docs |

## Open questions

Each needs the owner's decision (or a fact check) before the form is filled.

1. **Q1, Mozilla sign-in (D1).** Is the email and sign-in sent to `accounts.firefox.com`
   "collected" (sent off the phone by the app) and "shared" (to Mozilla)? Strict reading: yes,
   Personal info › Email address, optional, app functionality. Lenient reading: user-initiated
   transfer to a service the user chose, not declared. Plan's advice: declare. PRIVACY.md only says
   "Your sign-in", not "your email address": consider making that explicit there too.
2. **Q2, site icons (D2).** Declare domains sent to DuckDuckGo as "Web browsing history, shared",
   or remove the DuckDuckGo fallback from the Play build (letter icon instead) and declare nothing?
   Related: requests to sites of *synced* tabs never opened on the phone tell those sites the phone
   is interested in them; probably still "the open web", but say so in the decision. The
   `feat/play-store` icon switch (on by default) makes these optional, not absent.
3. **Q3, search (D3).** Declare "In-app search history, shared, optional" for suggestions sent
   while typing, or treat search as the user's own action with an engine they chose? A user-added
   engine receives the same data ("exactly like the built-in ones").
4. **Q4, encrypted in transit (the plan's open point).** PRIVACY.md on this branch never states
   that search requests and icon requests use HTTPS. `feat/play-store`'s PRIVACY.md says icon
   requests are "over HTTPS, or plain HTTP for an `http://` page", and a user-added search engine
   can have an `http://` address. If D2/D3 stay declared, is "Yes, all user data collected is
   encrypted in transit" still true? Options: (a) answer Yes, reasoning that declared data (D1 to
   Mozilla, D2 to `icons.duckduckgo.com`, D3 to the built-in engines) is HTTPS and plain HTTP only
   happens toward a site the user already reaches over HTTP; (b) refuse `http://` engine and icon
   addresses so the answer is plainly Yes; (c) answer No. Check the code's actual URLs before
   choosing (not done here: report only).
5. **Q5, deletion.** Answer "Yes" with a link to Mozilla's account deletion page and PRIVACY.md's
   "Deleting your data", or "No" because the developer holds nothing? Play may require a URL for
   the deletion answer *[verify]*.
6. **Q6, DNS over HTTPS.** Site names go to Cloudflare (for Mozilla) when the user turns the
   setting on. Treat as user-initiated and not declared, or declare "Web browsing history, shared,
   optional"?
7. **Q7, autofill and passkeys.** Android's chosen autofill service and credential manager see
   forms and site origins in normal tabs. They are system services the user picked, so not
   declared here; confirm Play reads it the same way *[verify]*.
8. **Q8, which PRIVACY.md.** Fill the form only after `feat/play-store`'s PRIVACY.md changes are
   merged (or dropped), so the form and the public policy say the same thing.
