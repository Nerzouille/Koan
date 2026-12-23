# Google Play listing: drafts

Status: **draft for the owner's review (2026-12-19).** Nothing uploaded. Written from
`README.md`, `docs/FEATURES.md` (v1.0.0-beta.3 guide) and `docs/PRIVACY.md`; every claim below is
in one of them. Voice: `.claude/skills/koan-identity/SKILL.md` §4 (precise, structured, calm,
sentence case, no exclamation marks, a few small human touches). Plan:
`docs/plans/PLAY_STORE_PLAN.md` §3.5.

Rules kept: the app is never called "Zen"; Zen and Mozilla are named only to describe
compatibility, followed by the not-affiliated line; no Zen logo; no Firefox in the name.

## App name (≤ 30 characters)

| Option | Length | Note |
|---|---|---|
| **Koan** | 4 | Recommended if Play accepts it alone. Check first that no browser called "Koan" is already listed (plan §3.6 *[verify]*). |
| Koan Browser | 12 | Fallback if the bare name collides or reads as too vague in search. |
| Koan: tabs in a stack | 21 | Descriptive fallback; keeps "Zen" out of the title (Play's metadata policy is strictest on titles). |

Never: "Koan for Zen", "Zen Mobile", or any title with Zen, Firefox or Mozilla in it.

## Short description (≤ 80 characters, 3 options)

| # | Text | Chars |
|---|---|---|
| 1 | A one-handed browser built to pair with your Zen Spaces. No ads, no analytics. | 78 |
| 2 | Your Zen Spaces on Android: tabs in a card stack, built for one thumb. | 70 |
| 3 | A calm, one-handed browser on GeckoView, with your Zen Spaces in your pocket. | 77 |

Recommendation: **1**. It says what it is, who it is for, and the privacy point, in one breath.
Option 2 is the most concrete; option 3 names the engine for people who search for it.

## Full description (≤ 4000 characters)

Plain text as Play shows it (no Markdown rendering; line breaks and "•" bullets only). Length:
about 3,060 characters, checked with `wc -m` on the block below.

```text
Koan is an Android browser built around one idea: your tabs as a stack of cards, and your workspaces as the Zen Spaces you already use on the desktop. It runs on GeckoView, the engine inside Firefox.

YOUR ZEN SPACES, ON THE PHONE
Sign in with your Mozilla account and Koan reads your Zen Spaces through Firefox Sync: the same spaces, icons, colours, essentials, pinned tabs and folders. Each space has its own stack of cards; essentials and pinned tabs sit in a drawer under your thumb. Long-press the address bar and slide to switch space, one small tick per space.
No account? Koan works as a plain browser with one space, called Phone.

A STACK, NOT A GRID
• Your tabs as cards with depth, newest closest to your thumb.
• Swipe up on the bottom bar for the stack, sideways for the next tab.
• Swipe a card away to close it. Undo brings it back, with its history.
• Recently closed keeps your last 25 tabs, in their space and place.

ONE-HANDED, BOTTOM FIRST
Everything you touch sits at the bottom. Search grows up from the bar, sheets rise from below, and the bar steps aside as you read.

SEARCH
• Suggestions, inline completion and your open tabs, history and bookmarks in the results.
• @ shortcuts such as @yt and @wiki, and your own search engines.
• A home-screen widget with voice and QR code search.

PRIVATE BROWSING
• A separate set of private tabs with their own look, locked behind your fingerprint.
• Nothing kept in history, no screenshots, HTTPS only.
• Tracking and fingerprinting protection, cleaner links, Global Privacy Control.
• Private bookmarks, kept apart and encrypted on the phone.
Close the last private tab and its cookies, site data and saved file are gone. That's the point.

ALSO IN THE BOX
• uBlock Origin, installed on first start.
• Translation that runs on the phone: the text of a page never leaves it.
• Koan's own video player: double-tap to skip, hold for 2×, picture-in-picture with Audio only.
• Passwords and autofill from your account, behind your fingerprint.
• Two-way sync for passwords and history, each behind its own switch, off by default.
• Import passwords (CSV) and bookmarks (HTML) from another browser.
• Downloads, find in page, reader view, site settings, and Open in app for links that have one.

PRIVACY
Koan has no account of its own, no analytics, no telemetry, no ads and no crash reporting. Your tabs, history, bookmarks and settings stay on the phone. Sign-in and sync talk only to Mozilla's servers, and sync data is end-to-end encrypted. Your Spaces, tabs and bookmarks are never written back to your account. Every request Koan makes is listed in the privacy notice, with why.

GOOD TO KNOW
• Android 11 or newer, 64-bit ARM phones only.
• It is big: almost all of it is the browser engine.
• Spaces are read-only for now: tabs you open on the phone stay on the phone.
• Koan is a one-person project. It is in beta, and it is honest about it.

Koan is not affiliated with, endorsed by or connected to Zen Browser or Mozilla. Firefox and Mozilla are trademarks of the Mozilla Foundation.
```

### Sources for each claim

| Claim | Source |
|---|---|
| Zen Spaces through Mozilla account / Firefox Sync, icons, colours, essentials, pinned tabs, folders | README "Features", FEATURES §2 |
| One space called Phone without an account | FEATURES §1 "First run" |
| Long-press and slide to switch space, a tick per space | FEATURES §2 "Switching spaces" |
| Card stack, swipe up / sideways, swipe to close, Undo with history | README "Features", FEATURES §3 |
| Recently closed, last 25 | README "Features" |
| Bottom-anchored, search grows up from the dock, bar hides | README "Features" (dock), koan-identity §1.2 |
| Search features, @ shortcuts, own engines, widget with voice and QR | README, FEATURES §5, PRIVACY (widget) |
| Private browsing list | README, FEATURES §14 |
| "Close the last private tab…" | PRIVACY "Deleting your data", FEATURES §14 |
| uBlock Origin on first start | PRIVACY server table (AMO) |
| On-phone translation | README, PRIVACY |
| Video player | README |
| Passwords, two-way sync off by default, import | README |
| Privacy paragraph | README "Privacy", PRIVACY |
| Android 11+, arm64 only, size, read-only Spaces | README "Status", FEATURES §13 |

## Notes and open points for the owner

1. **Sign-in caveat.** README says the sign-in identifies as Firefox, is unofficial and may go
   against Mozilla's terms. The listing does not say it. Play review may care more than GitHub
   users do; decide whether to keep the Mozilla sign-in in the Play build as is, mention it in
   the listing ("unofficial sign-in, may stop working"), or ask Mozilla first. This is the biggest
   listing risk, more than any wording.
2. **"It is in beta, and it is honest about it."** The human touch of the description. Drop it if
   the first Play release is the final 1.0.
3. **"That's the point."** Echoes the Private History empty state proposed tonight (item 16); keep
   both or neither.
4. **Size.** The description avoids a number: the Play download is ~116 MB, the installed size
   ~228 MB (plan §2), and Play shows its own figure anyway.
5. **Updates.** The GitHub update check is meant to be off when Play installed Koan
   (feat/play-store, unmerged). The description says nothing about updates on purpose.
6. **Contact and developer name** come from the Play account, not from this file (plan §3.2).
7. **Screenshots captions**, if wanted later: reuse the section titles above (sentence case,
   no punctuation): "Your Zen Spaces, on the phone", "A stack, not a grid", "Private browsing".
