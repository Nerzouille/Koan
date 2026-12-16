# Koan on Google Play: plan

Status: **check only, nothing changed in the code yet (2026-12-16).** Written before the app is
created in Play Console. Measured on the `v1.0.0-beta.3` tag (versionCode 12).

Sources: Play Console Help pages, read on 2026-12-16 (links in each section). Anything marked
*[verify]* was not confirmed on an official page and must be checked in Play Console before acting
on it.

Summary:

| Topic | Verdict |
|---|---|
| Same certificate as the GitHub APKs | Possible, but **only if chosen before the first upload** (§1). Play otherwise generates its own key for a new app, and that can't be undone. |
| Size | **~116.5 MB** arm64 download. The base module limit is 500 MB; the 200 MB mobile data warning isn't reached (§2). Nothing to cut. |
| 16 KB page size | OK: every `.so` has 16 KB LOAD alignment and the APK's zip alignment passes (§2). |
| Target API | 37, above Play's API 36 requirement (§3.3). |
| Blocking items | The About update check (self-update policy), privacy policy contact details, foreground service declarations with videos, screenshots with the wrong aspect ratio, the feature graphic, and (personal account) the 12-tester / 14-day closed test (§3). |

## 1. Play App Signing with the existing key

Goal: Play re-signs the APKs it delivers with **Koan's current release key**, so a phone can move
from the GitHub APK to Play (and back) without uninstalling, and Obtainium / GitHub users keep
their data.

What we know about the key, read from the public beta.3 APK (`apksigner verify --print-certs`,
no secret touched): one signer, **RSA 4096**, APK Signature Scheme v2, certificate SHA-256
`b6c4ff2407b4ebaa5078a82f76b119e7b594cc79174a293263b8c934c3621f5a`. Play accepts RSA 2048-bit or
more for a custom app signing key, so the key qualifies.

### 1.1 The trap

New apps are enrolled in Play App Signing **with a Google-generated key** by default (RSA 4096,
plus an ML-DSA quantum-ready key). If the first AAB is uploaded before the signing key is chosen,
Play keeps its own key, and the only way back is the "upgrade key" flow, which leads to a
different certificate anyway. So: **choose the key before uploading anything**, including to
internal testing.

### 1.2 Steps (the owner runs every command that touches the key)

In Play Console, after creating the app:

1. **Test and release › Setup › App signing** (or the "Change app signing key" link shown when the
   first release is created). Choose **Use existing app signing key from Java KeyStore** (wording
   may be "Export and upload a key from Java keystore") *[verify the exact label]*.
2. From that page, download **pepk.jar** and **encryption_public_key.pem** (the source of pepk can be
   downloaded from the same page, to read or build it yourself). Keep both outside the repo.
3. Run pepk on the keystore named by `keystore.properties` (`storeFile`, alias `keyAlias`). Copy
   the **exact line Play Console shows**; it has this shape *[verify flags against the Console]*:

   ```sh
   java -jar pepk.jar \
     --keystore=<storeFile from keystore.properties> \
     --alias=<keyAlias from keystore.properties> \
     --output=koan-signing-key.zip \
     --include-cert \
     --rsa-aes-encryption \
     --encryption-key-path=encryption_public_key.pem
   ```

   pepk asks for the store and key passwords on the terminal: type them, don't pass them as
   arguments (they'd land in the shell history). The zip holds the key **encrypted with Google's
   public key**; still delete it once uploaded.
4. Upload `koan-signing-key.zip` on the same page.
5. **Upload key (recommended by Google):** a second, separate key that signs what we upload; Play
   re-signs with the app signing key. If the upload key leaks or is lost, Google can reset it,
   whereas the app signing key can never be replaced without breaking updates for GitHub users.

   ```sh
   keytool -genkeypair -v -keystore ~/.android/koan-upload.jks -alias koan-upload \
     -keyalg RSA -keysize 4096 -validity 10000
   keytool -export -rfc -keystore ~/.android/koan-upload.jks -alias koan-upload \
     -file upload_certificate.pem
   ```

   Upload `upload_certificate.pem` on the App signing page (optional step there; without it, the
   app signing key itself is also the upload key, which works but is less safe).
6. Check on the App signing page that the **app signing key certificate SHA-256** shown is the one
   above (`b6c4ff24…621f5a`). If it differs, stop: don't upload a release.
7. Back up the new upload keystore the same way as the release keystore (`*.jks` is gitignored).

### 1.3 What changes in the build (later, not done)

- GitHub APK: unchanged, `assembleRelease` signed with the app signing key.
- Play AAB: `bundleRelease` signed with the **upload key**. Simplest: a second properties file
  (`upload.properties`, gitignored) and a signing config used by the bundle task only, or a
  `-Pkoan.upload` switch. To decide when we build it.
- `versionCode` stays one sequence for GitHub and Play (Play refuses a code it has seen).
- Installs: Play delivers split APKs signed with the same certificate, so a GitHub APK installs
  over a Play install and vice versa *[verify on a phone: Android 14's update ownership may show a
  prompt when the installer changes]*. Play only offers an update when its versionCode is higher
  than the installed one.
- **Android developer verification** (rolling out on certified devices from 2026-09-30 in some
  regions, worldwide in 2027): apps installed outside Play must be registered to a verified
  developer. A Play Console account with Koan's package name and this signing key should cover the
  GitHub APKs too *[verify in Play Console › Android developer verification]*.

## 2. AAB size (v1.0.0-beta.3)

Built from the tag in a scratch worktree (`./gradlew :app:bundleRelease`, R8 on, debug-signed
because the worktree had no `keystore.properties`: signing doesn't change sizes), then
`bundletool 1.18.3 build-apks` + `get-size total`.

| | Size |
|---|---|
| AAB file | 125.6 MB |
| **Download, arm64-v8a, SDK 32+, xxhdpi** (what Play reports for a phone like the POCO) | **116.5 MB** (116,482,493 B) |
| Download range over every density and SDK 30–31 | 116.47–116.48 MB |
| Installed size (uncompressed, like the APK) | ~228 MB |

Play's limits ([size limits](https://support.google.com/googleplay/android-developer/answer/9859372)):
the base module may be **500 MB** compressed download; above **200 MB** users on mobile data see a
non-blocking dialog. Koan is at ~23% of the limit and under the warning. Only arm64 is built
(`abiFilters`), so there is no other ABI split to measure.

What's in the 116.5 MB (gzip estimates of each part; Play's own compression is close):

| Part | Raw | ≈ Download |
|---|---|---|
| Native libs (`base-arm64_v8a` split, 18 `.so`) | 182 MB | ~77 MB |
| of which GeckoView `libxul.so` | 155 MB | ~65.5 MB |
| other Gecko libs (crashtools, gkcodecs, ANGLE, crashhelper, NSS, ffmpeg…) | 27 MB | ~11.5 MB |
| `assets/omni.ja` (Gecko's JS/resources, already compressed) | 15.5 MB | ~14.9 MB |
| Tour and What's new clips (21 `res/raw/*.mp4`, already compressed) | 18.1 MB | ~18.1 MB |
| dex (2 files, R8) | 11.2 MB | ~4 MB |
| everything else (resources, Koan assets, density splits) | | ~2 MB |

16 KB pages (required by Play for apps targeting Android 15+): every `.so` has 16 KB (`0x4000`)
LOAD alignment (`readelf -lW`) and `zipalign -c -P 16` passes on the beta.3 APK. Nothing to do.

### If it ever got too big

Not needed today. In order of payoff:

1. **The clips (~18 MB):** re-encode smaller (AV1, lower bitrate), or move them to a Play Asset
   Delivery *fast-follow* pack, or download them on first view (would be a new network call:
   `docs/PRIVACY.md`).
2. **Unused Gecko libraries:** `libclearkey.so` (ClearKey DRM test CDM) and the ANGLE libs could be
   excluded like `libmegazord.so`, each one tested on a phone first; `libcrashhelper.so` must stay
   (see `app/build.gradle.kts`).
3. `libxul.so` is the engine itself and can't be cut.

## 3. What the listing needs that we don't have yet

### 3.1 Changes in the app before the first Play release

1. **About › update check (`update/UpdateCheck.kt`)** reads GitHub's releases feed and links to
   the GitHub release. Play's [Device and Network Abuse policy](https://support.google.com/googleplay/android-developer/answer/9888379):
   *"An app distributed via Google Play may not modify, replace, or update itself using any method
   other than Google Play's update mechanism."* Koan doesn't install anything itself, but pointing
   Play users to an APK download is the kind of thing review flags. Proposal: hide the check when
   the installer is Play (`PackageManager.getInstallSourceInfo(packageName).installingPackageName
   == "com.android.vending"`), no build flavor needed. The same APK then behaves right on both.
2. **Manifest comment** above `<queries>` says "A sideloaded single-user app: no store policy to
   meet": update it. The `<queries>` list itself is fine (no `QUERY_ALL_PACKAGES`, it's removed).
3. **uBlock Origin from addons.mozilla.org** on first start: allowed. The policy bans downloading
   executable code *"(such as dex, JAR, .so files)"* but *"does not apply to code that runs in a
   virtual machine or an interpreter … (such as JavaScript in a webview or browser)"*; a
   WebExtension is that. Blocking ads **on web pages** is also fine; the policy only bans
   interfering with *another app's* ads.
4. **Foreground services** need a declaration in Play Console › App content
   ([page](https://support.google.com/googleplay/android-developer/answer/13392821)), per type: a
   description, the user impact if deferred, **a video link showing how the user triggers it**, and
   a use case from Play's list:
   - `dataSync` (`KoanDownloadService`, downloads): video = tap a download link, the download
     notification. Play now recommends user-initiated data transfer jobs for this; acceptable as
     is *[verify that the declaration is accepted]*.
   - `mediaPlayback` (`KoanMediaService`): video = play a video, leave Koan, media notification;
     picture-in-picture is a listed use case.
   Videos: unlisted YouTube links, recorded with the `/captures` rules (public demo pages only).

### 3.2 Privacy policy

Play needs a **public URL** (not a PDF, not editable) shown in the listing and linked from the app
(Settings › About › **Privacy notice** already opens `docs/PRIVACY.md` on GitHub, `AboutPage.kt`).

- `docs/PRIVACY.md` is the right content and is kept true. URL:
  `https://github.com/Nerzouille/Koan/blob/main/docs/PRIVACY.md` works; a GitHub Pages copy is
  nicer but not required.
- **Missing:** who publishes it and how to reach them. Play expects the policy to name the
  developer (as on the Play listing) and give a contact (an email, which will be public on the
  listing anyway). Add a short "Who we are / Contact" section. The owner picks which email.
- Add one line on Play itself: Google Play may collect data under Google's own policy when the app
  is installed or updated through it.

### 3.3 Target API level

`targetSdk = 37`. Play requires **API 36** for new apps and updates since 2026-08-31
([page](https://support.google.com/googleplay/android-developer/answer/11926878)). OK; each
year's bump (usually due end of August) now applies to us.

### 3.4 Data safety form (from what Koan actually sends)

Rules ([page](https://support.google.com/googleplay/android-developer/answer/10787469)):
"collected" = sent off the phone by the app. Not counted: data processed only on the phone; data
*"unreadable by you or anyone other than the sender and recipient as a result of end-to-end
encryption"*; data from a WebView *"in which users are navigating the open web"*; sharing that the
user starts and reasonably expects.

Proposed answers (every row from `docs/PRIVACY.md`):

| What leaves the phone | Proposed answer | Why |
|---|---|---|
| Pages, forms, logins, location/camera/mic given to sites | Not declared | Open web, the user's own navigation and permission prompts. |
| Firefox Sync: Spaces, tabs, bookmarks, history, passwords (two-way only if switched on) | Not declared | End-to-end encrypted; Mozilla can't read it, nor can we. |
| Mozilla account sign-in (email, session tokens to `accounts.firefox.com`) | **Owner to decide.** Strict reading: Personal info › Email address, *collected*, app functionality, optional | Sent by the app to a third party, not E2E. Most sync clients declare it. Safer to declare. |
| Search terms and suggestions to the chosen engine | Not declared, or **App activity › In-app search history, shared, optional** if we want to be strict | The user types into the engine they chose; suggestions can be turned off. |
| Site domains to `icons.duckduckgo.com` when a site has no icon | **Gray area: Web browsing history (domain only), shared, app functionality**, *or* drop that fallback in the Play build | Automatic, not user-started, goes to a third party. Cheapest fix: show the letter icon instead. Owner decides. |
| GitHub feed (About), AMO (uBO), Remote Settings, translation models, captive portal check, DoH | Not declared | Downloads; no user data sent beyond the IP address of a normal request. (The update check goes away on Play anyway, §3.1.) |
| Crash reports, analytics, ads, advertising ID | None | Koan has none. |

Other form answers: data encrypted in transit: **yes** (HTTPS; the captive portal check is plain
HTTP but carries no user data). Deletion request: needed only for what's declared; account data
lives at Mozilla, so point to Mozilla's account deletion and Koan's Sign out. No data from
children (target audience below).

### 3.5 Store listing assets

| Asset | Play's rule | What we have | To do |
|---|---|---|---|
| App icon | 512 × 512 PNG, 32-bit | `branding/koan-icon.png` 1254 × 1254 | Export at 512. |
| Feature graphic | 1024 × 500, JPEG/PNG, no alpha | Nothing | **Make one.** |
| Phone screenshots | 2–8, 320–3840 px a side, **long side ≤ 2× short side** *[verify]* | `docs/media/*.png` at 1080 × 2346 (2.17:1) | Too tall: crop or pad to 1080 × 2160 (2:1) or 1080 × 1920 (9:16). Use demo pages only (`/captures`). |
| Short description | ≤ 80 chars | README intro | Write. |
| Full description | ≤ 4000 chars | README / FEATURES | Write; mention Zen and Mozilla only descriptively, with the "not affiliated" line. |
| Tablet / Wear / TV shots | Optional | — | Skip (portrait phone app). |

### 3.6 Play Console forms and account

- **Developer account:** USD 25 once, identity verification, and a phone with the Play Console app
  to verify a device *[verify]*. A **personal account created after 2023-11-13 must run a closed
  test with at least 12 testers opted in for the last 14 days** before applying for production
  ([page](https://support.google.com/googleplay/android-developer/answer/14151465)). This is the
  longest lead-time item: Discord testers could be the 12. An organization account skips it but
  needs a D-U-N-S number.
- **Developer name** on the listing: public; pick it before creating the account.
- **App access:** sync features sit behind a Mozilla account. Either state that browsing works
  without signing in, or give review a test account (the test Mozilla account from
  `docs/SYNC_WRITE.md`; its credentials go in the Console form only, never in the repo).
- **Ads:** no. **Content rating (IARC):** a browser answers yes to unrestricted internet access;
  the rating follows from the questionnaire. **Target audience:** 18+ (or 13+) to stay out of the
  Families policy. **News app:** no. **Government app:** no. **Financial features:** none.
- **Account deletion requirement:** applies to apps that let users create an account. Koan signs in
  to an existing Mozilla account and creates none *[verify: Mozilla's sign-in page offers "create
  account"; answer that the account is Mozilla's]*.
- **Sensitive permissions:** location, camera and mic are runtime prompts asked only for a page;
  no background location, no SMS / call log, no `QUERY_ALL_PACKAGES`, no accessibility service:
  no extra declaration besides the foreground services (§3.1).
- **Credential Manager permissions** (passkeys): normal permissions for a browser, no form.
- **Names and trademarks (Impersonation, Metadata policies):** never "Zen" or Firefox in the app
  name or icon; describe compatibility ("syncs your Zen Browser Spaces through your Mozilla
  account") and keep the not-affiliated line in the description. Check no Play app named "Koan"
  is a browser already *[verify]*.

## 4. Suggested order

1. Owner: choose account type and developer name; create the account; start identity checks.
2. Code (one branch from `dev`): installer-aware update check, manifest comment, upload-key
   signing for `bundleRelease`, privacy policy contact section; maybe drop the DuckDuckGo icon
   fallback depending on §3.4.
3. Assets: icon 512, feature graphic, 2:1 screenshots, the two foreground service videos,
   descriptions.
4. Create the app; **App signing with the existing key first (§1.2)**; then internal test with the
   owner's phones; then the closed test (12 testers, 14 days).
5. Production. Release checklist gains a step: upload the AAB to Play alongside the GitHub APK.
