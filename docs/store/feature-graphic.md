# Feature graphic: proposal

Status: **proposal for the owner (2026-12-19).** File: `docs/store/feature-graphic.svg`
(1024 × 500, Play's required size). Not exported, not uploaded.

Play's rules for this asset: 1024 × 500, JPEG or 24-bit PNG, **no alpha**
(plan `docs/plans/PLAY_STORE_PLAN.md` §3.5). It shows at the top of the listing and in some
promoted places, sometimes cropped at the edges or covered by a play button in the centre when a
promo video exists *[verify the current safe area in Play Console]*.

## Composition

Built from koan-identity §3 ("brand shapes: staggered pill/capsule blocks in pink, violet, blue,
ink and Glass, with thin rings cut through them echoing the welcome vortex, radii 120 / 166 /
212"), the look meant for store graphics.

- **Background:** dark Base `#121214`, flat. Neutral stage, so the colour comes from the shapes
  (identity §1.1).
- **Right half, the capsule wall:** five staggered rows of capsules (76 px tall, fully rounded) in
  brand pink `#FF5FA2`, violet `#B46BFF`, blue `#4F8DFF`, ink (`#2C2C2E`, dark Card) and glass
  (white 8–22 % with a hairline). Rows are offset like a stack of tabs pushed sideways, a nod to
  the card stack without drawing UI.
- **Rings:** three circles at r 120 / 166 / 212, stroked in the background colour, so they read as
  cuts through the capsules (the welcome vortex), not as lines drawn on top. They share one
  centre: the K's.
- **The K:** a Base disc (r 96) with a dashed circle marks where the **real 3D K render** goes
  (~150 px tall, centred at 760, 250). The K is never redrawn (identity §5); paste the render
  there, with the soft violet-to-blue glow behind it, the one gradient-ish use allowed around the K.
- **Left half, the wordmark:** "Koan" as text, 800 weight, 150 px, tight tracking (−6, the same
  ratio as the cover wordmark's 700 / −2 px), white. Font stack: Google Sans Flex (decided for
  the app, licence check pending), then Nunito / SF Pro Rounded. Convert to outlines in the final
  export so the font isn't needed. Below it, one quiet line in TextSecondary grey:
  "Tabs in a stack. Spaces in your pocket." (optional; Play text on graphics is allowed but not
  needed; it keeps "Zen" off the image on purpose, the listing text carries that).
- **One surprise:** the ringed capsule wall. No gradient fills, no stars, no UI screenshot.

Safe area: the wordmark sits in the left third, well inside the edges; the K sits right of
centre, so a centred play button would not cover it. The bottom pink capsule touches the lower
edge area on purpose (the wall continues off-frame); move it up if Play crops too tight.

Export (owner, when approved): place the K render, outline the text, then
`rsvg-convert -w 1024 -h 500 feature-graphic.svg | magick - -background '#121214' -alpha remove -alpha off feature-graphic.png`
(flattens alpha, which Play refuses). Keep the export in `design-export/` (gitignored) until it is
final.

## Alternative: the K on the gradient

The identity's other allowed setting for the K: on the brand gradient.

- Full-bleed gradient `#FF5FA2 → #B46BFF → #4F8DFF`, left to right, with the 3D K large in the
  centre (sparkles around it, as on the Welcome card).
- The capsules become a single band of glass and ink pills along the bottom edge, rings cut
  through the gradient around the K only.
- Wordmark "Koan" white, smaller, bottom-left.

Pros: louder, matches the tour's Welcome look, which existing users know. Cons: the gradient
covers the whole asset (identity §1.3 keeps it for "Koan working / welcome": acceptable for a
welcome-like asset, but less calm), and a centred play button would sit on the K. The main
proposal stays closer to "neutral stage, one surprise".
