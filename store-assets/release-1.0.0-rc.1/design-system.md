# Design system — Reflux 1.0.0-rc.1

## Evidence reviewed

Beta 3's design system and storyboard (`store-assets/release-0.9.0-beta.3/design-system.md`, which cites `Tokens.kt`, `Roles.kt`, `docs/product/DESIGN.md`, `design/brand/` and the website's tokens), and this release's 32 captures (26 new emulator captures, 6 reused from Beta 3). The interface tokens were not re-read in code for this release; the new captures were compared with Beta 3's and show the same colours, type and shapes.

## Visual DNA (unchanged from Beta 3; the new captures show the same interface)

| Area | Finding | Evidence | Confidence |
| --- | --- | --- | --- |
| Theme | Dark only; neutral interface, colour from media | Tokens.kt; DESIGN.md "Identity" | high |
| Primary / accent | None of its own; white (#F5F5F6) primary actions | Tokens.kt `primaryAction`; captures (Resume/Play pills) | high |
| Background / surfaces | #0A0A0B, #141416, #1D1D20 | Tokens.kt | high |
| Text | #F5F5F6, secondary #B2B2B8, tertiary #85858C | Tokens.kt | high |
| Typography | Brand: Manrope (the wordmark's face, OFL). App UI: the platform's (Roboto on Android) | design/brand/README.md; captures | high |
| Shape | Pills for actions, 16–24 dp cards, round icon buttons, hairline borders | captures; Roles.kt `hairline` | high |
| Imagery | Film artwork tints the page (Media Atmosphere); hero artwork under navigation | DESIGN.md; every Home capture | high |

## Campaign system (held constant, as Beta 3; `working/campaign.css` and `working/build.py` are Beta 3's, edited as listed below)

- **Ground:** #0A0A0B tinted by that shot's own capture blurred to 90 px (colour only), under a radial veil to the ground colour. Opacity raised from 0.55 to 0.62: Beta 2's set read almost black; the website's redesign takes more of the pictures' colour.
- **Type:** Manrope 760 for headlines (−3.5 % tracking, sentence case), 500 in #B2B2B8 for one supporting line. One emphasis device: the colour step between them.
- **UI:** real captures, uniformly scaled (never above 1:1 for the tablets' and TV's sources; the phone's at 0.8–0.93), rounded to the device's proportion, a 1 px white hairline at 12 % and one soft shadow. No device frames.
- **Motif:** the Reflux lockup, only on each set's first shot and the feature graphic.
- **Margins:** phone 84 px; tablets ≥ 60 px; TV 96 px (5 % title-safe) for text.

## Changes from Beta 3

- **Fresh emulator captures** of the `rc-1` build (`dd2a4ae`) for phone, both tablets and Google TV; the demo library was rebuilt from the same Commons artwork (capture-plan.md).
- **Phone 02** uses a new capture, `phone-details-versions.png` (Sintel's page scrolled to show both versions: 1080p Recommended, and 4K · HDR10, HEVC 3840 × 2160, Dolby Digital), because Sintel's page lists its versions as cards below the title, and one capture showing title and both versions needed the page scrolled. Its headline is unchanged and still proven by that capture.
- **Fire TV set and Fire TV background are Beta 3's physical captures, unchanged**, composed again with the same storyboard and crops. They are labelled as reused in README.md and `amazon-appstore/README.md` and are to be recaptured on the physical stick before submission.
- **Crop adjustments** for this release's captures: TV 02 and Fire TV 02 (Quick View card crop 20 px shorter, a sliver of the poster below it removed), 7-inch 02 (crop starts right of the rail and ends above the "Version" heading), 7-inch 03 (a progress-bar sliver removed), feature graphic (crop 28 px narrower, a carousel chevron at the edge removed), phone 02 (new crop and caption position).

## Storyboards (headline proven by the capture under it)

**Phone (1080 × 1920):** 01 *Your media, played well.* Home, Sprite Fright featured (lockup) · 02 *Know it before you press Play.* Sintel's page, title to the two versions (4K, HDR10, HEVC 3840 × 2160, Dolby Digital, Jellyfin) · 03 *A closer look, one long press away.* Quick View of Cosmos Laundromat, edge-to-edge band · 04 *The picture comes first.* landscape player turned as a phone turned left · 05 *Keep browsing while it plays.* Movies with Elephants Dream in the mini-player · 06 *Your library answers as you type.* results for "s".

**10-inch tablet (1920 × 1080):** 01 *Your media, played well.* text column + sidebar Home bleeding right · 02 *Pick up exactly where you stopped.* Sprite Fright's page (Resume, From the start, 7 min left) · 03 *A closer look without leaving the grid.* Quick View crop · 04 *Keep browsing while it plays.* Movies with the mini-player in the corner · 05 *Made for the big screen in your hands.* player.

**7-inch tablet (1920 × 1080):** the rail layout: 01 Home · 02 Cosmos Laundromat's page (5 min left) · 03 *A closer look, in place.* · 04 *The picture comes first.* · 05 *Your collection at a glance.*

**TV (Google TV emulator) and Fire TV (physical stick), 1920 × 1080, same storyboard, each from its own captures:** 01 *Your media, played well.* Home with remote focus on Resume · 02 *Press Menu for a quick look.* (Quick View opened with `KEYCODE_MENU`) · 03 *A keyboard made for the remote.* Beta 3's console-like keyboard with the suggestions Sintel, Sprite Fright, Tears of Steel · 04 *Everything is one press of Left away.* the rail · 05 *Read it, then press Play.* Sprite Fright's page · 06 the player, **unaltered** (Google's TV quality guideline asks for one).

**Feature graphic (1024 × 500):** lockup and tagline left; a real crop of the Google TV Home's featured title right; artwork-tinted ground (Play advises against a plain dark one). **TV banner, Fire TV icon, app icons:** the brand's own (`design/brand/store`, `tools/brand/make-brand-assets.py`), the 1280 × 720 ones flattened to opaque RGB. **Fire TV background:** no logo or title; the Fire TV Home capture blurred to colour only (140 px), weighted right.

## Headline evidence

| Headline | Proven by |
| --- | --- |
| Your media, played well. / Folders, Jellyfin, Plex and shares in one library. | The product's purpose (README, store-listing.md); sources: ARCHITECTURE.md "Source abstraction" |
| Know it before you press Play. / 4K, HDR, sound, and where each copy lives. | `phone-details-versions.png`: 4K and HDR10 badges, each version's source (Jellyfin), codec, resolution and sound |
| A closer look, one long press away. / Play, favourite or download, straight from the grid. | `phone-quickview.png`: Resume, favourite, download, Details over the grid; long press (F-P3) |
| The picture comes first. / The controls step aside while you watch. | `*-player*.png`; CHANGELOG 0.9.0-beta.1 (controls hide while playing) |
| Keep browsing while it plays. / The mini-player stays with you. | `phone-miniplayer.png`, `tablet10-miniplayer.png` |
| Your library answers as you type. / Results come from the films and shows you have. | `phone-search.png` (3 results for "s", from the library only) |
| Pick up exactly where you stopped. / Resume, or start from the beginning. | `*-details.png`: Resume, From the start, minutes left |
| Press Menu for a quick look. | `*-quickview.png` captured after `KEYCODE_MENU` (INPUT_MODEL.md: a remote's Menu opens Quick View) |
| A keyboard made for the remote. / Matching titles appear as you type. | `tv-keyboard.png` (new) and `firetv-keyboard.png` (Beta 3): Reflux's keyboard, "s" typed with the D-pad, three title suggestions |
| Everything is one press of Left away. | `*-movies-rail.png`, reached with one Left from the first poster |
| Read it, then press Play. | `*-details.png` with Resume focused by the remote |
| Made for the big screen in your hands. / Your collection at a glance. | Tablet captures of the player and the Movies grid |

## Review log

Round 1 (each set as a grid, then every image at readable size, 2026-12-10):
- phone 02: the first crop (to the 4K row) ran 15 px into the caption → crop shortened and caption moved down to y 1625.
- tablet-7 02: a sliver of the rail's edge at the frame's left and the top of the "Version" heading at its foot → crop starts at x 172 (right of the rail, poster intact) and ends at y 1040; a first try at x 200 clipped the poster and was reverted.
- tablet-7 03: a sliver of a poster's progress bar under the Quick View card → crop shortened to 615 px.
- tv 02 and fire-tv 02: a sliver of the poster under the card → crop 620 px.
- feature graphic: a carousel chevron at the right edge of the crop → crop narrowed to 900 px.
- Left as is (the app's own layers, as in Beta 3): the rail over "Movies" on TV 04 (a letter of the title shows beside the rail), "Te…" under the phone's mini-player, the right edge of tablet-10 01 and the 7-inch 05 top (the frame bleeds off the canvas by design); phone 04's landscape player turned a quarter turn, as in Beta 2 and 3 (text reads sideways: inherited, kept so the listing stays coherent, flagged for the next campaign).

Round 2 (re-rendered sets, `previews/contact-sheet.png` and `previews/store-scale.png` at 180 px): every headline legible at store scale; no sliced text left except the items above. The feature graphic and the Fire TV background are dark overall (the demo library's Sprite Fright hero is dark green): inherited from Beta 3's treatment, within Play's and Amazon's rules, not changed.

## Generated elements

None. No image generation was used; every picture element is a capture or the brand's own files.
