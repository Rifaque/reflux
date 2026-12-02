# Amazon Appstore (Fire TV) — Reflux 0.9.0-beta.3

**Status: generated and validated, not uploaded.** Nothing has been uploaded to the Amazon Developer Console; that is the owner's action.

**Provenance:** the six screenshots and the background are built from captures taken on a **physical Fire TV Stick 4K Plus** (`AFTMA08C15`, Fire OS, API 30, 1920 × 1080 at 320 dpi) on 2026-12-02, by adb over the network, with a side-by-side capture build (`dev.rsxdevelops.reflux.shot.debug`, the Beta 3 code, no Trakt Client ID) installed beside the stick's own Reflux installs and removed afterwards (`../capture-plan.md`, "Fire TV session safety"). Every capture is in `../source-screenshots/captures.json` as `auto-captured`, device `AFTMA08C15`, `emulator: false`. No Google TV capture is used here, and the Google Play TV set uses none of these.

## Asset sets

### Fire TV screenshots — `fire-tv/` (1920 × 1080, PNG, no alpha; 3 to 10 required)

| Order | File | Headline | Source capture | Caption / alt text |
| --- | --- | --- | --- | --- |
| 1 | 01.png | Your media, played well. | firetv-home.png (Fire TV Stick 4K Plus) | Reflux on Fire TV: Home with Sprite Fright to resume, Resume focused for the remote. |
| 2 | 02.png | Press Menu for a quick look. | firetv-quickview.png | A quick view of Cosmos Laundromat, opened with the remote's Menu button. |
| 3 | 03.png | A keyboard made for the remote. | firetv-keyboard.png | Reflux's on-screen keyboard with "s" typed and three titles suggested. |
| 4 | 04.png | Everything is one press of Left away. | firetv-movies-rail.png | The navigation rail open over Movies. |
| 5 | 05.png | Read it, then press Play. | firetv-details.png | Sprite Fright's page with Resume focused and 7 minutes left. |
| 6 | 06.png | (none: the unaltered capture) | firetv-player.png | Reflux's player on Fire TV playing Elephants Dream. |

### Fire TV app icon — `fire-tv-icon/01.png` (1280 × 720, PNG, opaque)

The brand's own (`design/brand/store/amazon-firetv-icon-1280x720.png`), flattened to opaque RGB; the lockup sits inside the 882 × 448 safe area.

### Fire TV background — `fire-tv-background/01.png` (1920 × 1080, opaque)

No logo or title (Amazon draws its own over it): the Fire TV Home capture blurred to colour only, weighted right within the 1214 × 830 subject area.

### Small and large icons — `fire-tablet-icons/01-small.png` (114 × 114) and `02-large.png` (512 × 512)

The brand's own (`design/brand/store/amazon-icon-114.png`, `amazon-icon-512.png`), unchanged. LaunchFrame files them under its only key for these two icons ("fire-tablet-icons"); **Reflux is not listed for Fire tablets** and nothing here claims it. They are the console's general "Small icon" and "Large icon".

## Where to upload

developer.amazon.com → Apps & Services → My Apps → Reflux (app ID in `release/amazon-appstore.md`) → the next version's submission (or Live App Testing's upcoming version) → Appstore Details → Images & Multimedia: icons; Fire TV screenshots, background and icon (under Additional Details for Fire TV).

## Upload sequence

Replace the screenshots in order 01 → 06, the background, then the Fire TV icon; leave the small and large icons if they are already the same files; save. Amazon's file inputs re-order after each upload: check each slot after uploading.

## Known limitations

- Specs from LaunchFrame's profile (checked 2026-11-20 against developer.amazon.com/docs/app-submission/add-store-listing-information.html); not re-read in this session.
- The demo library is seven Blender open films from one demo server (project-profile.md, Constraints).
