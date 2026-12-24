# Google Sans Flex in an MIT-licensed Android app: licence and bundling

Research only, 2026-12-19. No code changed. Measurements were made on the font file downloaded from
the google/fonts repo (v5.000), with fontTools 4.69.1 in a scratch venv.

## 1. Licence and availability

- **On Google Fonts, under SIL OFL 1.1.** `METADATA.pb` in google/fonts says `license: "OFL"`, designer
  "Google", one variable file `GoogleSansFlex[ROND,opsz,slnt,wdth,wght].ttf`.
  https://github.com/google/fonts/blob/main/ofl/googlesansflex/METADATA.pb
- **OFL.txt** starts with `Copyright 2015 The Google Sans Flex Authors (https://github.com/googlefonts/googlesans-flex)`,
  then "This Font Software is licensed under the SIL Open Font License, Version 1.1." **No Reserved
  Font Name** follows the copyright line.
  https://github.com/google/fonts/blob/main/ofl/googlesansflex/OFL.txt
- **Upstream repo README:** "SIL Open Font License, without Reserved Font Names."
  https://github.com/googlefonts/googlesans-flex
- **Trademark restrictions (TRADEMARKS.md, separate from the licence):** "Google", "Google Sans" and
  "Google Sans Flex" are trademarks of Google LLC. You may name the font in connection with the
  original or modified font software. You may not use the names in a way that implies affiliation
  with or sponsorship by Google. You may not use them in a company, product, domain or social-media
  name without permission. You may not combine or modify the marks.
  https://github.com/google/fonts/blob/main/ofl/googlesansflex/TRADEMARKS.md
  - Inside the font, the name table has nameID 7 "Google Sans is a trademark of Google.", nameID 0
    "Copyright 2015 Google LLC. All Rights Reserved.", nameID 13 the OFL 1.1 notice, and fsType 0
    (installable, no embedding restriction). Read from the file itself.
- **Not tied to the Google Fonts API.** Neither OFL.txt nor TRADEMARKS.md says the font may only be
  used through Google's API. The OFL lets you redistribute it bundled with software.
- **Since when:** 9to5Google reported it available under the OFL on **2025-11-18**
  (https://9to5google.com/2025/11/18/google-sans-flex-font-available/). Google Design's
  "Making Google Sans Flex" says "this year — 2025 — Google decided to make Google Sans and Google Sans
  Flex open-source" (https://design.google/library/google-sans-flex-font). Not checked: the google/fonts
  commit history for `ofl/googlesansflex` shows the files added in 2026-09 and v5.000 on 2026-10-09/10.
  The directory may have been re-added or moved; I couldn't confirm which. `date_added: "2024-11-21"` in
  METADATA is not a publication date.
- **Older fonts compared:** Wikipedia says Product Sans "is proprietary and was not released under
  an open source license". Google Sans (2017) was released under the OFL on 2025-12-10. Google Sans Code is
  OFL too. https://en.wikipedia.org/wiki/Product_Sans (secondary source). google/fonts now also has
  `ofl/googlesans` with `license: "OFL"`. Before 2025, Google Sans and Product Sans could not legally be
  bundled. Google Sans Flex can.

## 2. What the app must do under the OFL

- **Ship the copyright line, the licence notice and the licence text** with the app. They can go in
  an About box or the docs. The whole font package is not needed. OFL FAQ 1.20,
  https://openfontlicense.org/ofl-faq/. In practice: add the OFL.txt text to
  `THIRD_PARTY_NOTICES.md`, and to the in-app licences screen if there is one.
- **Don't sell the font by itself.** It must come bundled with software (FAQ 1.6, 1.7, 3.3). A free
  app is fine.
- **Modified versions stay under the OFL.** Any modified font file we ship (subset, axes pinned) must
  keep the OFL. That doesn't affect the app's MIT licence: the OFL covers only the font file.
- **Subsetting counts as modification** (FAQ 2.6: removing "unused glyphs and smart font code" is
  modification). Because there are **no RFNs**, a subset **does not have to be renamed** (FAQ 3.8, 5.6).
  The FAQ still suggests marking modified builds. Trademark rules still apply: don't present our subset
  as an official Google product. Calling it "Google Sans Flex (subset)" in the notices is fine.
- **Don't use "Google Sans" in Koan's own branding** (TRADEMARKS.md).

## 3. Bundling on Android / Compose

- **Variable fonts in Compose:** put the `.ttf` in `res/font/` (lowercase name, for example
  `google_sans_flex.ttf`). Then use
  `Font(R.font.google_sans_flex, weight = …, variationSettings = FontVariation.Settings(FontVariation.weight(…),
  FontVariation.width(…), FontVariation.slant(…), FontVariation.Setting("opsz", …), FontVariation.Setting("ROND", …)))`.
  Custom axes use `FontVariation.Setting("TAG", value)`. The docs say: "Variable fonts are only supported
  on Android O and above" (API 26), so with minSdk 30 no fallback branch is needed. Source, with code samples:
  https://developer.android.com/develop/ui/compose/text/fonts#use-variable-fonts. Some of this API was
  `@ExperimentalTextApi` in older Compose versions. Check the annotation on our Compose BOM; I did not
  check it.
- **Axes** (fvar of v5.000, also in METADATA): `opsz` 1–144 (default 18), `wdth` 25–151 (100), `wght`
  1–1000 (400), `ROND` 0–100 (0), `slnt` −10–0 (0). 18 named instances.
  - **GRAD was removed in v5.000** (google/fonts commit "Adding latest GSF v5.000", recorded in
    `upstream_info.md`). The upstream README and the Google Design article still list "grade" as a sixth
    axis. Those are outdated: don't plan on GRAD.
  - `opsz` defaults to 18 and is not set automatically from the text size in Compose. If we want optical
    sizing, we pass `FontVariation.Setting("opsz", sizeInSp)` per text style. Unverified: whether Android
    applies `opsz` automatically.
- **File size:** the full variable TTF is **3,910,784 bytes (3.9 MB)**, about **1.8 MB deflated** (gzip -9
  estimate of the APK cost). `gvar` (variation data) makes up 3.3 MB of it. Tests with
  `pyftsubset` / `fonttools varLib.instancer`:

  | Variant | Axes kept | Code points | Raw | Deflated |
  |---|---|---|---|---|
  | Full v5.000 | opsz wdth wght ROND slnt | 541 | 3.91 MB | 1.81 MB |
  | Latin + Latin-1 + punctuation (`pyftsubset --layout-features='*'`) | all 5 | 228 | 2.53 MB | 1.27 MB |
  | Latin + Latin Ext + Vietnamese + symbols | all 5 | 453 | 3.66 MB | — |
  | Latin subset, slnt=0 and ROND=0 pinned | opsz wdth wght | 228 | 0.84 MB | 0.44 MB |
  | Full charset, only wght kept (slnt 0, wdth 100, ROND 0, opsz dropped) | wght | 541 | 0.28 MB | 0.11 MB |

  Removing glyphs saves only about 35%. **Pinning axes we don't use is what reduces size** (the
  variation tables are most of the file). Subsetting and pinning are both allowed (OFL, no RFN), and
  `pyftsubset` keeps the variation tables by default. They're optional: 1.8 MB fits in our APK
  budget, but a wght-only or wght+wdth+opsz file is 4–16 times smaller.
- **Downloadable Fonts (`com.google.android.gms.fonts` provider, `ui-text-google-fonts`):**
  - Google Play services fetches the font over the network and caches it. The docs say: "the font is
    fetched over the network when needed". It needs Play services ≥ 11.
    https://developer.android.com/develop/ui/views/text-and-emoji/downloadable-fonts
  - **Variable fonts are not supported through Downloadable Fonts.** The Compose docs say: "Variable fonts
    are not currently supported via downloadable fonts", issuetracker 223262013. New Google Fonts families
    also take "several months" to reach the Android provider.
    https://developer.android.com/develop/ui/compose/text/fonts
  - So downloading would mean static instances only, a network call to Google (`docs/PRIVACY.md`
    would need a new entry), and no font on phones without Play services. **Not suitable for Koan.**

## 4. Gotchas

- **Language coverage is small:** 541 code points. It has Basic Latin, Latin-1, Latin Extended-A/B
  (partial) and Latin Extended Additional, so French and Vietnamese work. It has **no Greek, no Cyrillic,
  no CJK, no Arabic, no Devanagari** (checked in the cmap). The `subsets` list in METADATA.pb (cherokee,
  syriac, tifinagh, nushu…) is misleading: the cmap has no Cherokee, Syriac or Tifinagh letters.
  Tab titles and page titles in other scripts fall back to the system font (Roboto / Noto). Mixed-script
  titles will mix two fonts in the browser chrome. Web content isn't affected: GeckoView uses its own fonts.
- **Tabular figures are available:** GSUB has `tnum` (also `pnum`, `lnum`, `zero`, `frac`, `sups`/`subs`,
  `ss01`, `ss02`, `ss09`, `dlig`). In Compose: `TextStyle(fontFeatureSettings = "tnum")`. That helps
  counters and timers (video player times, tab counts).
- **ROND** (roundness, 0–100, default 0) is a custom axis. Set it with `FontVariation.Setting("ROND", x)`.
  Pinning it at 0 for size also removes the option of using it later.
- **`slnt` is a true slant** (−10–0). There is no separate italic file or `ital` axis.
- `FontWeight` and the `wght` axis: give both `weight = FontWeight(n)` and `FontVariation.weight(n)` on each
  `Font(...)`. That way Compose's family matching and the rendered weight agree. This follows Android's
  sample; I didn't test it.
- Compose caches one Typeface per `variationSettings` combination. Many different combinations
  (for example animating `opsz` or `wght` per frame) would create many typefaces. Don't animate axes in
  hot paths (CLAUDE.md rule 9). This is my inference, not a sourced fact.

## Recommendation

**Bundle, don't use Downloadable Fonts.** The OFL 1.1 without RFNs allows shipping the file in an
MIT app's APK. Downloadable Fonts doesn't serve variable fonts, makes a Google network call (it would
go against the PRIVACY.md promise) and depends on Play services. **Ship a trimmed file:** run
`fonttools varLib.instancer` to keep only the axes the design system uses (probably `wght`, and maybe
`opsz`/`wdth`; pin `slnt=0`, `ROND=0`). Keep the full character set: it is already small (541 code
points), and removing glyphs saves little and loses accented Latin. Put it in `res/font/`. Record the
exact command and the upstream version (v5.000, commit cedf1e9) in a doc so the next maintainer can
rebuild it. In `THIRD_PARTY_NOTICES.md`, add a "Google Sans Flex" section with the copyright line
`Copyright 2015 The Google Sans Flex Authors (https://github.com/googlefonts/googlesans-flex)`, a note
that the bundled file is a modified (axis-instanced) version of v5.000, and the full OFL 1.1 text. A
short line that "Google Sans" is a trademark of Google LLC and Koan isn't affiliated is a good idea, given
TRADEMARKS.md. Never use "Google Sans" in Koan's own name or branding. Things to check before coding:
the `@ExperimentalTextApi` status in our Compose version, and how the system font fallback looks for
non-Latin tab titles on the phone.
