# Design system — Reflux 0.9.0-beta.3

## Evidence reviewed

`design/src/commonMain/kotlin/dev/reflux/design/Tokens.kt` and `Roles.kt` (colour roles), `docs/product/DESIGN.md` (Visual System 2.0, Media Atmosphere: "let the media be colorful, let the interface be calm"), `design/brand/` (mark, lockup, Manrope, brand README), the redesigned website (`website/src/styles.css`: near-black ground, Manrope, colour taken from the pictures), Beta 2's store set (`store-assets/release-0.9.0-beta.2/design-system.md`, its audit and review log), and the 33 captures of this release.

## Visual DNA (unchanged from Beta 2; the interface's tokens did not change)

| Area | Finding | Evidence | Confidence |
| --- | --- | --- | --- |
| Theme | Dark only; neutral interface, colour from media | Tokens.kt; DESIGN.md "Identity" | high |
| Primary / accent | None of its own; white (#F5F5F6) primary actions | Tokens.kt `primaryAction`; captures (Resume/Play pills) | high |
| Background / surfaces | #0A0A0B, #141416, #1D1D20 | Tokens.kt | high |
| Text | #F5F5F6, secondary #B2B2B8, tertiary #85858C | Tokens.kt | high |
| Typography | Brand: Manrope (the wordmark's face, OFL). App UI: the platform's (Roboto on Android) | design/brand/README.md; captures | high |
| Shape | Pills for actions, 16–24 dp cards, round icon buttons, hairline borders | captures; Roles.kt `hairline` | high |
| Imagery | Film artwork tints the page (Media Atmosphere); hero artwork under navigation | DESIGN.md; every Home capture | high |

## Campaign system (held constant, as Beta 2)

- **Ground:** #0A0A0B tinted by that shot's own capture blurred to 90 px (colour only), under a radial veil to the ground colour. Opacity raised from 0.55 to 0.62: Beta 2's set read almost black; the website's redesign takes more of the pictures' colour.
- **Type:** Manrope 760 for headlines (−3.5 % tracking, sentence case), 500 in #B2B2B8 for one supporting line. One emphasis device: the colour step between them.
- **UI:** real captures, uniformly scaled (never above 1:1 for the tablets' and TV's sources; the phone's at 0.8–0.93), rounded to the device's proportion, a 1 px white hairline at 12 % and one soft shadow. No device frames.
- **Motif:** the Reflux lockup, only on each set's first shot and the feature graphic.
- **Margins:** phone 84 px; tablets ≥ 60 px; TV 96 px (5 % title-safe) for text.

## Changes from Beta 2

- **Demo library more colourful:** Sprite Fright is now the title being watched (Home's featured title on every device), and four films have a 16:9 backdrop cut from their own CC poster (project-profile.md, Constraints). The interface is the same; what it shows is brighter.
- **10-inch tablet at 1920 × 1080** (16:9, Play's own tablet aspect) instead of Beta 2's 2560 × 1440, which LaunchFrame's profile flags as not recommended: the set now validates with no warning. The 2560 × 1600 captures are scaled down (0.47–0.59), so no pixel is enlarged.
- **Mini-player on the 10-inch set** replaces Beta 2's plain Movies grid (shot 4): the grid is still there, under the mini-player.
- **Fire TV set has 6 shots** (Beta 2: 5): the details page is added, as on the Google TV set.
- **Amazon's small and large icons and Play's 512 icon** are included in the release folder (the brand's own, unchanged), so the folder holds everything both listings need.

## Storyboards (headline proven by the capture under it)

**Phone (1080 × 1920):** 01 *Your media, played well.* Home, Sprite Fright featured (lockup) · 02 *Know it before you press Play.* Sintel's page, title to version (4K, HDR10, HEVC 3840 × 2160, Dolby Digital, Home Server) · 03 *A closer look, one long press away.* Quick View of Cosmos Laundromat, edge-to-edge band · 04 *The picture comes first.* landscape player turned as a phone turned left · 05 *Keep browsing while it plays.* Movies with Elephants Dream in the mini-player · 06 *Your library answers as you type.* results for "s".

**10-inch tablet (1920 × 1080):** 01 *Your media, played well.* text column + sidebar Home bleeding right · 02 *Pick up exactly where you stopped.* Sprite Fright's page (Resume, From the start, 7 min left) · 03 *A closer look without leaving the grid.* Quick View crop · 04 *Keep browsing while it plays.* Movies with the mini-player in the corner · 05 *Made for the big screen in your hands.* player.

**7-inch tablet (1920 × 1080):** the rail layout: 01 Home · 02 Cosmos Laundromat's page (5 min left) · 03 *A closer look, in place.* · 04 *The picture comes first.* · 05 *Your collection at a glance.*

**TV (Google TV emulator) and Fire TV (physical stick), 1920 × 1080, same storyboard, each from its own captures:** 01 *Your media, played well.* Home with remote focus on Resume · 02 *Press Menu for a quick look.* (Quick View opened with `KEYCODE_MENU`) · 03 *A keyboard made for the remote.* Beta 3's console-like keyboard with the suggestions Sintel, Sprite Fright, Tears of Steel · 04 *Everything is one press of Left away.* the rail · 05 *Read it, then press Play.* Sprite Fright's page · 06 the player, **unaltered** (Google's TV quality guideline asks for one).

**Feature graphic (1024 × 500):** lockup and tagline left; a real crop of the Google TV Home's featured title right; artwork-tinted ground (Play advises against a plain dark one). **TV banner, Fire TV icon, app icons:** the brand's own (`design/brand/store`, `tools/brand/make-brand-assets.py`), the 1280 × 720 ones flattened to opaque RGB. **Fire TV background:** no logo or title; the Fire TV Home capture blurred to colour only (140 px), weighted right.

## Headline evidence

| Headline | Proven by |
| --- | --- |
| Your media, played well. / Folders, Jellyfin, Plex and shares in one library. | The product's purpose (README, store-listing.md); sources: ARCHITECTURE.md "Source abstraction" |
| Know it before you press Play. / 4K, HDR, sound, and where each copy lives. | `phone-details.png`: 4K, HDR10, HEVC 3840 × 2160, Dolby Digital, Home Server |
| A closer look, one long press away. / Play, favourite or download, straight from the grid. | `phone-quickview.png`: Resume, favourite, download, Details over the grid; long press (F-P3) |
| The picture comes first. / The controls step aside while you watch. | `*-player*.png`; CHANGELOG 0.9.0-beta.1 (controls hide while playing) |
| Keep browsing while it plays. / The mini-player stays with you. | `phone-miniplayer.png`, `tablet10-miniplayer.png` |
| Your library answers as you type. / Results come from the films and shows you have. | `phone-search.png` (3 results for "s", from the library only) |
| Pick up exactly where you stopped. / Resume, or start from the beginning. | `*-details.png`: Resume, From the start, minutes left |
| Press Menu for a quick look. | `*-quickview.png` captured after `KEYCODE_MENU` (INPUT_MODEL.md: a remote's Menu opens Quick View) |
| A keyboard made for the remote. / Matching titles appear as you type. | `*-keyboard.png`: Reflux's keyboard, "s" typed with the D-pad, three title suggestions |
| Everything is one press of Left away. | `*-movies-rail.png`, reached with one Left from the first poster |
| Read it, then press Play. | `*-details.png` with Resume focused by the remote |
| Made for the big screen in your hands. / Your collection at a glance. | Tablet captures of the player and the Movies grid |

## Review log

Round 1 (each set as a grid at half size, then the images one by one):
- phone 01: the profile button at the top right was sliced by the crop's top edge → crop starts at y 72 (below the status bar, above the button).
- phone 05: the mini-player sits at y ≈ 1960 in the capture and fell off the canvas → the crop now shows the lower half of Movies (rows 2–3, the mini-player, the navigation bar); a first fix still showed the tops of the first row's years → crop starts below them.
- tablet-7 03: slivers of the grid's titles ("ck Bun", "Si…") at both edges → crop to the Quick View card itself.
- fire-tv / tv 02: the whole screen at 1200 px made Quick View small and the crop sliced the card → crop to the card; a second pass removed a sliver of "Big Buck Bunny" at its left.
- fire-tv / tv 03: the search field was cut at the right → crop widened to the field's end.
- fire-tv / tv 05: a sliver of the Version card's text at the bottom → crop ends above it.
- Sintel's backdrop (phone 02's subject) first cut the dragon's eyes off under the title → backdrop recut higher on the poster and the app's data cleared, then recaptured.
- Beta 2's sets read almost black at store scale → the demo library's watched film is now Sprite Fright, four films have colour backdrops, and the atmosphere's opacity is 0.62 instead of 0.55.

Round 2 (re-rendered sets, `previews/contact-sheet.png` and `previews/store-scale.png` at 180 px): every headline legible at store scale; no sliced text left except where the app's own layers overlap (the rail over "Movies" on TV 04, as on screen; "Te…" under the phone's mini-player, as on screen); neighbours differ in skeleton (phone: headline top/bottom alternation, bleed, band, turned; tablets and TV: text left/right/above/below). The 10-inch set at 1920 × 1080 removes Beta 2's five size warnings. `validate_assets.py --final`: 0 errors, 0 warnings.

## Generated elements

None. No image generation was used; every picture element is a capture or the brand's own files.
