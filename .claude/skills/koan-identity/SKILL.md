---
name: koan-identity
description: Koan's visual and motion identity. Use for any Koan UI, component, screen, animation, icon, copy or store/marketing asset. It overrides personal taste skills for Koan; check every change against it.
---

# Koan identity

Koan is an Android browser (GeckoView) whose workspaces are Zen Browser's Spaces.
**Identity in one line: a neutral, premium, bottom-anchored UI where the content brings the colour, and the brand gradient appears only when Koan is working, active or holding your focus.**

This file holds the identity rules. **Exact values live in code**: `ui/theme/Tokens.kt` (and `tokens/tokens.json`, `DESIGN_SYSTEM.md`). When code and this file disagree on a value, the code wins; when code breaks a rule here, flag it. The Claude Design artifact "Koan design system" is the showcase and was synced from v0.4.0 (dev, 2026-11-09). It may be behind the code.

Relation to Nerzouille's personal taste skill (local only, if installed): it describes his personal taste and checklist (alive, coherent, one surprise, no AI slop). **For Koan, this identity wins.** In particular, its warm earthy palette does NOT apply to Koan's UI.

## 1. The core rules
1. **Neutral UI, colourful content.** Greys, white and near-black carry the UI. Page thumbnails, favicons and the user's Zen space colours bring the colour. Cards are never tinted, no coloured header bars.
2. **Bottom-anchored.** Everything you touch sits in thumb reach. The opaque dock is the anchor: search grows upward from it, toasts and popups sit above it, sheets rise from the bottom. Exceptions: full-screen pages keep back and title at the top (Android convention); their actions go at the bottom. In landscape on a phone, search opens at the top of the screen, its results in one row under the field: the keyboard takes the bottom two thirds, and the sidebar's pill it grows from is at the top.
3. **The brand gradient is a meaning, not a decoration.** `brand-pink #FF5FA2 → brand-violet #B46BFF → brand-blue #4F8DFF`, always in that order. Allowed uses only: page load line, download progress, sync spinner, the translate sweep (Koan working), toggles ON, the "@" search ring and caret, 1.5dp brand outlines on identity cards, the ambient "mist" on identity pages and on the Settings, History and Downloads pages (never on Passwords), the welcome/tour look, the glow behind the K.
   Never on: primary buttons, login/password UI (Passwords page included), permission prompts, destructive actions, body text, toasts (the download-done toast is neutral), the find-in-page field, badges and dots (the update dot is TextPrimary), behind web content, or as a "current tab / current space" marker.
4. **One surprise per screen.** The calm neutral UI is the stage. The surprise is the gradient moment, the 3D K, the vortex, a spring. Never stack several.
5. **Physical motion.** Things follow the finger 1:1, then settle on springs. Where something lands, damping 1.0 (no overshoot), the tab stack included. Overshoot only on small toys, all sharing one damping (0.75, `Motion.TOY_DAMPING`): the toggle knob, the pull-to-refresh K pop, the video player pops, the translate icon, the tour Welcome's K. Nothing else overshoots: lift and swipe return land at 1.0. Only graphicsLayer properties animate in hot paths. Pressed buttons, icon buttons and Essentials tiles shrink to 0.92 and come back without a bounce (`Motion.Press`).
6. **Tactile.** `CLOCK_TICK` per committed step (detent, space, tab, toggle, pull trigger), `LONG_PRESS` on long press, `CONFIRM` on a card flying off, `SEGMENT_TICK` per reorder slot (Android 14+). One long-press vibration per gesture, never two.
7. **Landscape is the same Koan, turned.** On a phone held sideways the dock becomes a full-height sidebar (left, right or opposite the camera), same surface, icons and springs. Sheets and cards stay narrow and centred on the page (420dp), full pages are a 560dp column, nothing is drawn against the camera hole. Tablets and small windows keep the dock. The tour and What's new stay upright. Values: `LandscapeTokens`.

## 2. Colour
- Light: Base `#F5F5F7`, Card/Dock/sheets white, text `#1C1C1E`. Dark: Base `#121214`, Card `#2C2C2E`, Dock `#232326`, white text.
- Text levels: TextPrimary → TextSecondary → FieldHint → TextDisabled.
- Primary action: black pill on light, white pill on dark (50dp). Destructive = red **text** on a grey pill, never a red fill. Quiet sync problems = amber `Attention`, never red.
- Space colours only mark the space icon and the active switcher pill (accent clamped, see Tokens.kt). One exception: the landscape sidebar's panel may take the space's accent as a **flat** tint (on a switch, or always), never in Private. No gradient, glow or blur, and text on it stays ≥ 4.5:1. Nowhere else: not the dock, sheets, cards or headers.

## 3. Shape
- Pills for fields, buttons, chips, toggles. Big surfaces are generously rounded (cards 28, sheet tops 32 today).
- Brand shapes (cover, marketing): staggered pill/capsule blocks in pink, violet, blue, ink and Glass, with thin rings cut through them echoing the welcome vortex (radii 120 / 166 / 212). This is the look Nerzouille loves most: reuse it for store graphics, README headers, social images.

## 4. Type
- Today: system sans (no bundled font), Material bodyLarge inherited. Big bold titles, tight negative tracking on display sizes (the cover wordmark: 700, letter-spacing −2px).
- Voice in UI: short, calm, plain, sentence case, no exclamation marks. Status lines pair a fact with the next action joined by " · " ("Synced 2 min ago · Sync now").
- Product writing outside the UI (release notes, README, store text): precise and structured, with a few small human or funny touches.
- Say "Zen Spaces", "Built to pair with Zen". Never call Koan "Zen", never use Zen's logo.

## 5. Logo & icons
- The 3D K (three soft lobes, lit white → lavender → pale blue, pink hint at the foot). Never recolour, stretch, outline or redraw it. Put it on the gradient or plain Base, with room for sparkles.
- UI icons: Koan's own stroked set (`ui/icons/KoanIcons.kt`), 24 grid, 2-unit stroke, round caps/joins, one neutral colour, never the gradient.

## 6. Open decisions (from the v0.4.0 audit; decide with Nerzouille, then update this file)
- [ ] **Font**: decided 2026-12: Google Sans Flex, pending a licence check (not Inter). Then a real Typography pass (Type.kt already has per-class line heights and tracking).
- [x] **Contrast fixes**: done 2026-11, all pairs pass on solid surfaces. The light wash went 0.20 → 0.12 (owner, 2026-12-19) so grey TextSecondary near the top of a page passes (4.53:1 worst case).
- [x] **One full-screen header**: PageBar / CollapsingBar everywhere, no 23.8sp left. Decided 2026-12: back and title stay at the top, actions move to the bottom (see §1.2).
- [x] **Gradient rule**: decided 2026-12, see §1.3 (mist on Settings/History/Downloads, never Passwords; translate sweep allowed; find field, update dot and toasts neutral).
- [ ] **Scales**: radii 8 / 12 / 16 / 20 / 28, spacing 4 / 8 / 12 / 16 / 20 / 24; merge near-identical greys (GroupedRow vs BarField).
- [ ] **Fields**: two variants only (search pill, form field). **Rows**: unify popup / sheet / settings rows.
- [x] **Motion consistency**: done 2026-12 (chevrons turn on one spring, the segmented pill slides, Downloads rows move into place, a drag handle on every sheet or card you can drag; the link card stays put and has none).
- [ ] **Dark toast**: Card colour with white text instead of a white pill.
- [x] **Error pages**: Koan's own error pages, auto-reload when the network returns.

## 7. Checklist for every Koan change
1. Neutral UI? Is the colour coming from content, not chrome?
2. Gradient only where Koan is working / active / focused, in order?
3. Within thumb reach, anchored to the dock?
4. Motion physical (finger 1:1, spring settle, no overshoot on landing), haptic on committed steps?
5. Values from Tokens.kt, no new magic numbers (add a token if needed)?
6. Text contrast ≥ 4.5:1 in light AND dark? Nothing cut at 200 % font (heights that hold text are minimums)?
7. Respects "Remove animations" (decorative loops freeze)?
8. Light and dark both checked?
9. If the change touches a token or rule: update Tokens.kt, tokens.json, DESIGN_SYSTEM.md and this file, and note it for the Claude Design artifact.
