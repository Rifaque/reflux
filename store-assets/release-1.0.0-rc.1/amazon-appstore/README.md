# Amazon Appstore (Fire TV) — Reflux 1.0.0-rc.1

**Status: generated and validated, not uploaded. The screenshots and the background are Beta 3's captures, not new ones.** Nothing has been uploaded to the Amazon Developer Console; that is the developer's action.

**Provenance:** the six screenshots and the background are built from captures taken on a **physical Fire TV Stick 4K Plus** (`AFTMA08C15`, Fire OS, API 30, 1920 × 1080 at 320 dpi) on 2026-12-02 for release 0.9.0-beta.3, with a side-by-side Beta 3 capture build (`../../release-0.9.0-beta.3/capture-plan.md`, "Fire TV session safety"). They were **not recaptured** for 1.0.0-rc.1 because no physical stick was available and no physical device was to be used; the files are copied unchanged into `../source-screenshots/` and registered in `captures.json` as `existing`, with a note that they must be **re-captured on the physical stick before submission**. They show the Beta 3 build. No Google TV (emulator) capture is used here.

## Asset sets

### Fire TV screenshots — `fire-tv/` (1920 × 1080, PNG, no alpha; 3 to 10 required)

| Order | File | Headline | Source capture | Caption / alt text |
| --- | --- | --- | --- | --- |
| 1 | 01.png | Your media, played well. | firetv-home.png (Beta 3, physical stick) | Reflux on Fire TV: Home with Sprite Fright to resume, Resume focused for the remote. |
| 2 | 02.png | Press Menu for a quick look. | firetv-quickview.png | A quick view of Cosmos Laundromat, opened with the remote's Menu button. |
| 3 | 03.png | A keyboard made for the remote. | firetv-keyboard.png | Reflux's on-screen keyboard with "s" typed and three titles suggested. |
| 4 | 04.png | Everything is one press of Left away. | firetv-movies-rail.png | The navigation rail open over Movies. |
| 5 | 05.png | Read it, then press Play. | firetv-details.png | Sprite Fright's page with Resume focused and 7 minutes left. |
| 6 | 06.png | (none: the unaltered capture) | firetv-player.png | Reflux's player on Fire TV playing Elephants Dream. |

### Fire TV app icon — `fire-tv-icon/01.png` (1280 × 720, PNG, opaque)

The brand's own (`design/brand/store/amazon-firetv-icon-1280x720.png`), flattened to opaque RGB; the lockup sits inside the 882 × 448 safe area.

### Fire TV background — `fire-tv-background/01.png` (1920 × 1080, opaque)

No logo or title: Beta 3's Fire TV Home capture blurred to colour only, weighted right within the 1214 × 830 subject area.

### Small and large icons — `fire-tablet-icons/01-small.png` (114 × 114) and `02-large.png` (512 × 512)

The brand's own (`design/brand/store/amazon-icon-114.png`, `amazon-icon-512.png`), unchanged. LaunchFrame files them under its only key for these two icons ("fire-tablet-icons"); **Reflux is not listed for Fire tablets** and nothing here claims it. They are the console's general "Small icon" and "Large icon".

## Where to upload

developer.amazon.com -> Apps & Services -> My Apps -> Reflux (app ID in `release/amazon-appstore.md`) -> the next version's submission -> Appstore Details -> Images & Multimedia: icons; Fire TV screenshots, background and icon (under Additional Details for Fire TV).

## Upload sequence

**Not before the physical recapture.** Then replace the screenshots in order 01 -> 06, the background, then the Fire TV icon; leave the small and large icons if they are already the same files; save. Amazon's file inputs re-order after each upload: check each slot after uploading.

## Known limitations

- Fire TV screenshots and background are Beta 3's, not this branch's.
- Specs re-read on 2026-12-10 from developer.amazon.com/docs/app-submission/add-store-listing-information.html (README.md, "Specs checked"); no change.
- The demo library is seven Blender open films from one demo server (project-profile.md, Constraints).
