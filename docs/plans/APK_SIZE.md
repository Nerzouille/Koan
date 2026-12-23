# APK size: what makes up the 228 MB, and per-ABI splits

Report only (night 2026-12-19, item 27). Nothing in the build was changed.

Measured on the published **v1.0.0-beta.3** release APK (R8, GeckoView-omni 161), 228,076,043 bytes,
with Python's `zipfile` (every entry's local header + data, as stored in the zip). The GeckoView AARs
in the Gradle cache (161 and 162) gave the per-ABI library sizes. MB = 10^6 bytes; % = share of the
whole APK file.

**Short answer:** the release APK is already **arm64-v8a only** (`ndk { abiFilters += "arm64-v8a" }`
in `app/build.gradle.kts`, there since M0), so **the 228 MB *is* the arm64 split**. 80% of it is
GeckoView's native code, stored uncompressed on purpose. The only big lever left for the GitHub
download is compressing the native libraries (228 → ~123 MB), and that costs install footprint.
Google Play already does it for us (116.5 MB download, measured in `feat/play-store`'s
`docs/plans/PLAY_STORE_PLAN.md` §2).

## 1. Breakdown

"Stored" is what the entry takes in the zip. Native libraries and dex are **STORED (no
compression)**: Android maps them straight from the APK (page-aligned, 16 KB), so their stored size
equals their raw size.

| Part | Stored | % | Raw | Notes |
|---|---:|---:|---:|---|
| **`lib/arm64-v8a/` (18 `.so`)** | **181.93 MB** | **79.8%** | 181.93 MB | stored; deflate would give 76.87 MB |
| **`res/` (773 files)** | **18.82 MB** | **8.3%** | 19.11 MB | |
| of which tour + What's new clips (21 `.mp4`) | 18.15 MB | 8.0% | 18.15 MB | H.264, already compressed |
| of which XML (564), WebP (12), PNG / 9-patch (176) | 0.67 MB | 0.3% | | |
| **`assets/omni.ja`** (Gecko's JS, CSS, locales) | **14.87 MB** | **6.5%** | 15.49 MB | deflated, barely compressible (it's a zip) |
| **dex** (`classes2.dex` 8.16 + `classes.dex` 3.07) | **11.23 MB** | **4.9%** | 11.23 MB | stored; deflate would give 5.44 MB |
| `resources.arsc` | 0.45 MB | 0.2% | 0.45 MB | stored (required) |
| `assets/zia/` (Zia → Tabler icon set, `ZiaIcons.kt`) | 0.34 MB | 0.1% | 1.74 MB | |
| `assets/extensions/` (reader view etc., 17 files) | 0.05 MB | 0.0% | 0.17 MB | |
| `assets/publicsuffixes`, `mozac_error_*.svg`, `errorpages/` | 0.08 MB | 0.0% | 0.25 MB | |
| `META-INF/` (licences, signing v1 files), zip central directory | 0.11 MB | 0.0% | | |
| `assets/dexopt/baseline.prof`, manifest, misc | 0.04 MB | 0.0% | | |

### Native libraries (arm64-v8a)

| Library | Stored (= raw) | % of APK | Deflate -9 | What it is |
|---|---:|---:|---:|---|
| `libxul.so` | 154.85 MB | 67.9% | 65.30 MB | Gecko itself |
| `libcrashtools.so` | 6.03 MB | 2.6% | 2.52 MB | Gecko crash reporter tools |
| `libgkcodecs.so` | 5.16 MB | 2.3% | 2.35 MB | media codecs (AV1, VP8/9, Opus…) |
| `libGLESv2_angle.so` | 3.94 MB | 1.7% | 1.49 MB | ANGLE (WebGL) |
| `libcrashhelper.so` | 3.53 MB | 1.5% | 1.45 MB | CrashHelper process (needed: removing it crashes at launch, tried 2026-10-29) |
| `libnss3.so` | 2.90 MB | 1.3% | 1.42 MB | NSS (TLS, crypto) |
| `libmozavcodec.so` | 2.13 MB | 0.9% | 0.95 MB | FFmpeg decoders |
| `libmozglue.so` | 1.21 MB | 0.5% | 0.44 MB | Gecko loader, allocator |
| `libfreebl3.so` | 0.87 MB | 0.4% | 0.43 MB | NSS crypto |
| `libmozavutil.so` | 0.46 MB | 0.2% | 0.19 MB | FFmpeg utils |
| `libsoftokn3.so` | 0.33 MB | 0.1% | 0.14 MB | NSS token |
| `libjnidispatch.so` | 0.18 MB | 0.1% | 0.04 MB | JNA (android-components) |
| `liblgpllibs.so` | 0.17 MB | 0.1% | 0.08 MB | LGPL bits of Gecko |
| `libclearkey.so` | 0.14 MB | 0.1% | 0.05 MB | ClearKey DRM module |
| `libEGL_angle.so`, `libplugin-container.so`, `libdatastore_shared_counter.so`, `libandroidx.graphics.path.so` | 0.06 MB | 0.0% | 0.02 MB | |
| **Total** | **181.93 MB** | **79.8%** | **76.87 MB** | |

GeckoView's 15 libraries are 181.73 MB; the other 3 (JNA, DataStore, androidx graphics) 0.20 MB.
`libmegazord.so` (application-services, ~22 MB) is already excluded (`packaging.jniLibs.excludes`).

### The clips

| Set | Files | Size |
|---|---:|---:|
| Tour (6 cards × light/dark, 720–1056 px wide, 60 fps, 6–16 s) | 12 | 10.06 MB |
| What's new (4 × light/dark + the player clip) | 9 | 8.09 MB |

### Everything that isn't native code

Common part (all entries except `lib/`, central directory included): **46,015,912 bytes (46.0 MB)**.
It's the same for every ABI.

## 2. Per-ABI APKs: exact sizes

GeckoView-omni ships three ABIs: **arm64-v8a, armeabi-v7a, x86_64** (no 32-bit `x86`). Size of an
APK with one ABI = common part + that ABI's libraries + zip overhead (headers and 16 KB alignment
padding: 132,363 bytes for 18 libraries in beta.3). The small non-Gecko libraries are counted at
their arm64 size for the other ABIs (±0.1 MB).

| APK | Gecko libs (GV 161, raw) | APK, libs stored (today's packaging) | APK, libs compressed |
|---|---:|---:|---:|
| **arm64-v8a** (what we publish) | 181,730,776 B | **228,076,043 B = 228.1 MB (measured)** | ~123 MB |
| armeabi-v7a | 140,788,912 B | ~187.1 MB | ~120 MB |
| x86_64 (emulators, a few Chromebooks) | 201,179,928 B | ~247.5 MB | ~128 MB |
| universal (all three) | 523.7 MB | ~570 MB | ~280 MB |

The model gives 228.1 MB for arm64, the same as the real file, so the other rows can be trusted to
~0.2 MB. With GeckoView 162 (beta.4), arm64 libraries grow by 1.2 MB and `omni.ja` by 0.2 MB:
**beta.4 ≈ 229.5 MB** before any other change.

### How it would be done

Today: `ndk.abiFilters` = one ABI, one APK. Nothing to do for the owner's two phones (both arm64).

If other ABIs were ever wanted (other people's 32-bit phones, an x86_64 emulator build):

```kotlin
// app/build.gradle.kts — instead of ndk { abiFilters … } (AGP refuses both at once)
splits {
    abi {
        isEnable = true
        reset()
        include("arm64-v8a", "armeabi-v7a")   // x86_64 only if someone asks
        isUniversalApk = false                 // a universal APK would be ~570 MB
    }
}
```

- **versionCode per ABI:** each split must have its own versionCode, higher than any APK already
  installed. Usual scheme, in `androidComponents.onVariants { v -> v.outputs.forEach { … } }`:
  `versionCode = base * 10 + abiCode` with `armeabi-v7a = 1`, `arm64-v8a = 2`, `x86_64 = 3`
  (64-bit above 32-bit, so a device that can run both updates to arm64). Base 13 → 132 for arm64.
  Once the codes jump to ×10 they never come back down: the next normal versionCode must be > 132.
  About's update check reads tags, not versionCode (`update/UpdateCheck.kt`): no change there.
- **GitHub release:** one APK per ABI, named `koan-vX.Y.Z-arm64-v8a.apk`,
  `koan-vX.Y.Z-armeabi-v7a.apk`, each with its SHA-256. README and release notes must say which
  one to pick (almost every phone since 2017 is arm64). The `/release` checklist and the
  `reference/release-X.Y.Z/` copy step would cover two files.
- **Obtainium:** with several APKs in a release it either asks the user to pick or uses the app's
  "Filter APKs by regular expression" setting (e.g. `arm64-v8a`). Existing users added with today's
  single `koan-vX.Y.Z.apk` would see a choice on the first split release *[check Obtainium's current
  behaviour: newer versions may pick by device ABI on their own]*. Keeping the arm64 file name
  stable, or telling users the regex in the release notes, avoids surprises.
- **Owner's phones:** POCO X4 GT and Xiaomi 18 Pro Max are both arm64: same APK as today, same
  size. Nothing to gain for them.

**Recommendation:** don't split. Koan is single-user, both phones are arm64, and the published APK
is already the arm64 split. Revisit only if someone asks for a 32-bit build.

### Google Play (AAB)

An AAB carries every ABI and density; Play builds per-device split APKs (base + `arm64_v8a` +
density) and **compresses the download** itself, while the installed libraries stay uncompressed.
Measured on beta.3 (`feat/play-store`, `PLAY_STORE_PLAN.md` §2): AAB 125.6 MB, **download
116.5 MB** for an arm64 phone, installed ~228 MB. Since `abiFilters` limits the AAB to arm64, Play
would offer Koan to arm64 devices only. Dropping the filter for the Play build only (e.g. a flag
in the `bundleRelease` path) would add armeabi-v7a devices at no cost to arm64 users: each device
downloads only its own ABI (armeabi-v7a ≈ 114 MB download). Play's base-module limit is 500 MB;
the mobile-data warning starts at 200 MB: both are far.

## 3. Other savings, with estimates

| Idea | Download saved | Cost / risk | Verdict |
|---|---:|---|---|
| **Compress native libraries** (`packaging.jniLibs.useLegacyPackaging = true`, i.e. `extractNativeLibs=true`) | **−105 MB** (228 → ~123 MB) | Android extracts 182 MB of `.so` at install: on-phone footprint goes from 228 MB to ~305 MB (APK 123 + libs 182), installs and updates take longer, and 16 KB zip alignment no longer matters. Gecko loading extracted libs must be checked on the POCO (cold start, `tools/perf`). | **Owner decision.** Only helps the GitHub/Obtainium download; Play already compresses. Worth it if download size matters more than storage. |
| **Compress dex** (`packaging.dex.useLegacyPackaging = true`) | −5.8 MB (11.23 → 5.44 MB) | ART can't map dex from the APK: it copies it out at install (+11 MB on the phone) and loses part of the startup benefit of stored dex. | No: performance is a feature, the gain is small. |
| **Re-encode the clips** (HEVC, or H.264 with a lower bitrate; same size, same 60 fps) | ~−5 to −9 MB (est. 30–50% of 18.15 MB) | HEVC decode is in hardware on every Android 11+ phone, but must be checked on both phones; quality loss on thin UI lines must be judged by eye. AV1 isn't safe on Android 11 hardware. | Worth a try at the next clip re-recording. Not 30 fps (feel). |
| **One theme per clip** (drop the light or dark copy of the 10 pairs) | ~−8.6 MB | The tour and What's new stop matching the phone's theme. | No, design choice already made. |
| **Old What's new clips** | up to −8.1 MB | Only if a future release replaces the 1.0 highlights: then delete the old clips in the same change. | Keep in mind at each release. |
| **Drop `libcrashtools.so`** | −6.0 MB (−2.5 MB compressed) | Gecko's crash reporter uses it; Koan doesn't send crash reports, but GeckoView may load it when a content process crashes. Same story as `libcrashhelper.so`, which turned out to be needed. Must be tested on a phone with a forced content crash (`about:crashcontent`). | Maybe: test on a Koan Test build first. |
| **Drop `libclearkey.so`** | −0.14 MB | ClearKey DRM test sites stop working. | Not worth it. |
| `assets/zia`, extensions, `omni.ja` | — | All used (Zia icons, reader view, Gecko itself). `omni.ja` can't be trimmed without rebuilding GeckoView. | Nothing to do. |

Nothing big and unused was found: megazord, the libraries' translations (`localeFilters = "en"`)
and other ABIs are already out, and R8 + resource shrinking run on release.

## How to measure again

```sh
python -I - <<'EOF'
import zipfile, os
apk = "reference/release-X.Y.Z/koan-vX.Y.Z.apk"
z = zipfile.ZipFile(apk)
for i in sorted(z.infolist(), key=lambda i: -i.compress_size)[:20]:
    print(f"{i.filename:60s} {i.compress_size/1e6:8.2f} MB stored, {i.file_size/1e6:8.2f} MB raw")
print(os.path.getsize(apk) / 1e6, "MB total")
EOF
```

Per-ABI Gecko sizes: list `jni/<abi>/*.so` in the GeckoView AAR under
`~/.gradle/caches/modules-2/files-2.1/org.mozilla.geckoview/geckoview-omni/<version>/`.
