# Reflux — store assets for 1.0.0-rc.1

> **Postponed (2026-12-11).** Release publication moved to [Part 9](../../docs/roadmap/releases/rc-1/part-9/PART-9.md), after [Part 8](../../docs/roadmap/releases/rc-1/part-8/PART-8.md). These assets were prepared for the Part 7 candidate and are reviewed again before any use.


Made with LaunchFrame (the Claude Code plugin `launch-frame@launch-frame`) on 2026-12-10 from branch `rc-1` at `dd2a4ae`. **Generated and validated; nothing uploaded, nothing submitted.** The folder name is the version these assets are for; the branch's Android version name is still `0.9.0-beta.3` (versionCode 90033), so the captures are of the release-candidate code before a version bump (`capture-plan.md`).

**The images are kept out of Git** (`.gitignore`: `store-assets/**/*.png`), as for Beta 2 and Beta 3; this folder's tracked content is the text, `release.json`, `source-screenshots/captures.json` and `working/`. No archive of the PNGs was made for this release.

## Status

| Store | Device / asset | Folder | Count | Size (px) | Sources | Status |
| --- | --- | --- | --- | --- | --- | --- |
| Google Play | Phone screenshots | `google-play/phone` | 6 | 1080 × 1920 | **fresh**, emulator `Reflux_Phone` | validated |
| Google Play | 7-inch tablet screenshots | `google-play/tablet-7-inch` | 5 | 1920 × 1080 | **fresh**, emulator `Reflux_Tablet7` | validated |
| Google Play | 10-inch tablet screenshots | `google-play/tablet-10-inch` | 5 | 1920 × 1080 | **fresh**, emulator `Reflux_Tablet` | validated |
| Google Play | Android TV / Google TV screenshots | `google-play/tv` | 6 | 1920 × 1080 | **fresh**, emulator `Reflux_TV` (Google TV image) | validated |
| Google Play | Feature graphic | `google-play/feature-graphic` | 1 | 1024 × 500 | **fresh**, crop of `tv-home.png` (emulator) | validated |
| Google Play | TV banner (brand's own) | `google-play/tv-banner` | 1 | 1280 × 720 | `design/brand/store` | validated |
| Google Play | App icon (brand's own) | `google-play/app-icon` | 1 | 512 × 512 | `design/brand/store` | validated |
| Amazon Appstore | Fire TV screenshots | `amazon-appstore/fire-tv` | 6 | 1920 × 1080 | **reused from Beta 3** (physical Fire TV Stick 4K Plus, Beta 3 build) | validated; **to be re-captured on the physical stick before submission** |
| Amazon Appstore | Fire TV app icon (brand's own) | `amazon-appstore/fire-tv-icon` | 1 | 1280 × 720 | `design/brand/store` | validated |
| Amazon Appstore | Fire TV background | `amazon-appstore/fire-tv-background` | 1 | 1920 × 1080 | **reused from Beta 3** (Beta 3's physical Home capture, blurred to colour only) | validated; to be re-made from a new physical capture |
| Amazon Appstore | Small and large icons (brand's own) | `amazon-appstore/fire-tablet-icons` | 2 | 114 × 114, 512 × 512 | `design/brand/store` | validated (LaunchFrame's only key for them; no Fire tablet is listed or claimed) |

`validate_assets.py . --final`: **PASS, 0 errors, 0 warnings** (exit 0; `validation-report.md`). `captures.py verify`: OK (32 captures: 26 `auto-captured`, 6 `existing`).

**Emulator results are emulator results.** The phone, both tablets and the Google TV set come from Android emulators on the development PC (headless), not from physical devices. **The Fire TV set and background are not new:** they are Beta 3's captures from the physical Fire TV Stick 4K Plus, taken 2026-12-02 with the Beta 3 build, copied unchanged (`captures.json`: provenance `existing`, with a note). No physical device was used for this release's work.

## What's here

`project-profile.md`, `capability-report.md` (targets from repository evidence), `capture-plan.md` (every source, how the demo library was rebuilt, findings while capturing), `design-system.md` (evidence, campaign system, changes from Beta 3, storyboards, headline evidence, review log), `validation-report.md`, `source-screenshots/` (32 untouched captures and `captures.json`), `working/` (`build.py`, `campaign.css`, one HTML per image, Manrope with its OFL licence, the brand SVGs; copied from Beta 3 and edited as listed in `design-system.md`), `previews/` (contact sheet, store-scale sheet, thumbnails), and one README per store.

## Screenshot story

The same arc as Beta 2 and 3 so the listing stays coherent: what Reflux is (Home) -> what you know before playing (a film's page) -> Quick View -> the player -> the mini-player -> search as you type; the tablets and TV sets follow it with their own screens and end with one unaltered capture on TV. Each headline's evidence is in `design-system.md`, "Headline evidence". Nothing in a headline is new in this release.

## Specs checked

Re-read on **2026-12-10** (LaunchFrame's bundled profile is dated 2026-11-20):

- Google Play, <https://support.google.com/googleplay/android-developer/answer/9866151>: phone 2 to 8 screenshots, each side 320 to 3,840 px, 9:16 or 16:9, PNG or JPEG without alpha, up to 8 MB; 7-inch and 10-inch tablet (grouped with Chromebook as "large screens"): at least 4, 1,080 to 7,680 px, 16:9 or 9:16, no alpha; Android TV: at least 1 required, dimensions not stated; feature graphic 1024 × 500 without alpha; icon 512 × 512 32-bit PNG with alpha, up to 1024 KB; TV banner 1280 × 720 without alpha. The page still conflicts with itself on the 3,840 px versus 7,680 px maximum; 1920 × 1080 and 1080 × 1920 satisfy both. No difference from the bundled profile that changes a pass or fail here; the profile's tablet maximum of 8 and minimum of 4 match.
- Amazon, <https://developer.amazon.com/docs/app-submission/add-store-listing-information.html>: Fire TV icon 1280 × 720 PNG without transparency (subject in the central 882 × 448 area), screenshots 3 to 10 at 1920 × 1080 JPG or 24-bit PNG without transparency, background 1920 × 1080 without transparency (subject in 1214 × 830); Fire tablet small (114 × 114) and large (512 × 512) icons, PNG. The same as the bundled profile.
- Not re-fetched this time: `developer.android.com/google/play/requirements/screenshots-android-cli`, `.../tv-app-quality` and `.../tv/publishing/distribute`. No `working/profiles-override.json` was needed.

## Asset manifest

| File | Store slot | Size (px) | Bytes | SHA-256 | Source capture and device |
| --- | --- | --- | --- | --- | --- |
| `amazon-appstore/fire-tablet-icons/01-small.png` | Amazon: Small icon (114) / Large icon (512) | 114 × 114 | 2,543 | `7b0e7c286b43065b86de015842caf4a10b33c1c2cc15bb9dfcc186721205f7d2` | brand file `design/brand/store/amazon-icon-114.png` (unchanged), no capture |
| `amazon-appstore/fire-tablet-icons/02-large.png` | Amazon: Small icon (114) / Large icon (512) | 512 × 512 | 15,296 | `d69b064357f023d2160ee526c06e390be68500bc92d1380a2ba4816e342be506` | brand file `design/brand/store/amazon-icon-512.png` (unchanged), no capture |
| `amazon-appstore/fire-tv/01.png` | Amazon: Fire TV screenshots | 1920 × 1080 | 1,158,128 | `a8ab6fbbeecd23e4e30c3a14321ca0ace9c1cceb54c36703a665e7e6271e7fb4` | `firetv-home.png`, **physical** Fire TV Stick 4K Plus, **reused from Beta 3** |
| `amazon-appstore/fire-tv/02.png` | Amazon: Fire TV screenshots | 1920 × 1080 | 622,941 | `23124e2aa9f0ccafd8ebaf2d40bb4d83677dd96d4dde15adfc2e59c522f54622` | `firetv-quickview.png`, **physical** Fire TV Stick 4K Plus, **reused from Beta 3** |
| `amazon-appstore/fire-tv/03.png` | Amazon: Fire TV screenshots | 1920 × 1080 | 443,677 | `0509c6ae984409c488c5be9bb0e34fc479a013c1cff9d760303cb09f7b07a5f7` | `firetv-keyboard.png`, **physical** Fire TV Stick 4K Plus, **reused from Beta 3** |
| `amazon-appstore/fire-tv/04.png` | Amazon: Fire TV screenshots | 1920 × 1080 | 876,923 | `c0ba4111a90f84296a79073b17191452e6eec1000f1f1e91a1d973838e1b542a` | `firetv-movies-rail.png`, **physical** Fire TV Stick 4K Plus, **reused from Beta 3** |
| `amazon-appstore/fire-tv/05.png` | Amazon: Fire TV screenshots | 1920 × 1080 | 1,151,771 | `ac545229b4afea1eed40f240dd062649a8ae3b950693d7872c0a3b779c3b6c21` | `firetv-details.png`, **physical** Fire TV Stick 4K Plus, **reused from Beta 3** |
| `amazon-appstore/fire-tv/06.png` | Amazon: Fire TV screenshots | 1920 × 1080 | 1,964,640 | `e263a762c3050f71d2d65cbc66cf2ac59325a8a375e12a2fc6112634f1c4e534` | `firetv-player.png`, **physical** Fire TV Stick 4K Plus, **reused from Beta 3** |
| `amazon-appstore/fire-tv-background/01.png` | Amazon: Fire TV background | 1920 × 1080 | 422,635 | `8ff5cc66306818ce0baefba205f7ebe379ab5ba61ca384e5be887c52d81bd1e9` | `firetv-home.png`, **physical** Fire TV Stick 4K Plus, **reused from Beta 3** (blurred to colour only) |
| `amazon-appstore/fire-tv-icon/01.png` | Amazon: Fire TV app icon | 1280 × 720 | 47,485 | `c4a50f405c22e89ce564b930a9ed830fe1efb19a8a9ef0f52d281beedecb3a77` | brand file `design/brand/store/amazon-firetv-icon-1280x720.png` (flattened to RGB), no capture |
| `google-play/app-icon/01.png` | Play: App icon (512) | 512 × 512 | 15,296 | `d69b064357f023d2160ee526c06e390be68500bc92d1380a2ba4816e342be506` | brand file `design/brand/store/play-icon-512.png` (unchanged), no capture |
| `google-play/feature-graphic/01.png` | Play: Feature graphic | 1024 × 500 | 276,922 | `da46bdbc73e5d79e361180f05749f16b432a92d2d985fda287f1c05fd7c49ae5` | `tv-home.png`, emulator `Reflux_TV` (Google TV image) (crop) |
| `google-play/phone/01.png` | Play: Phone screenshots | 1080 × 1920 | 1,163,283 | `3e36e8381b652d773884747696e0cdc743ffb140588df0465c24c13a288f1966` | `phone-home.png`, emulator `Reflux_Phone` |
| `google-play/phone/02.png` | Play: Phone screenshots | 1080 × 1920 | 655,699 | `037d99fdf42b4491b9a98b1f1ea20e1a5a3f5127e19d88bb661cd204e087b2e4` | `phone-details-versions.png`, emulator `Reflux_Phone` |
| `google-play/phone/03.png` | Play: Phone screenshots | 1080 × 1920 | 665,934 | `4c4ef5ff81db1463f885cfd0c00d80444c3809328ca898d3f999d16007abc26a` | `phone-quickview.png`, emulator `Reflux_Phone` |
| `google-play/phone/04.png` | Play: Phone screenshots | 1080 × 1920 | 1,127,434 | `8b29b3b3b1894283abf6951e8404ea29b3c68e9f4083699e6fa82b5a4dcf4e51` | `phone-player-landscape.png`, emulator `Reflux_Phone` |
| `google-play/phone/05.png` | Play: Phone screenshots | 1080 × 1920 | 1,035,370 | `65916eedc7dd79f9a3378106d4a888cc6b207c42997b14a0c98b26f3ea415393` | `phone-miniplayer.png`, emulator `Reflux_Phone` |
| `google-play/phone/06.png` | Play: Phone screenshots | 1080 × 1920 | 841,415 | `4c057505ad1f5c35d63f0733964da5c757370e6d0b66c7a3967a5fe86c834be0` | `phone-search.png`, emulator `Reflux_Phone` |
| `google-play/tablet-10-inch/01.png` | Play: 10-inch tablet screenshots | 1920 × 1080 | 972,524 | `dab47de6c22dc09497a4ecc6c2c36f510fd2cb76221affc8c3907fe20682b0d2` | `tablet10-home.png`, emulator `Reflux_Tablet` |
| `google-play/tablet-10-inch/02.png` | Play: 10-inch tablet screenshots | 1920 × 1080 | 994,781 | `70b73725cf6e9dbeaa149dfbe7cb66605c71a21d9b22ff94247f3999e22c9239` | `tablet10-details.png`, emulator `Reflux_Tablet` |
| `google-play/tablet-10-inch/03.png` | Play: 10-inch tablet screenshots | 1920 × 1080 | 809,638 | `06cae1bb8691accdd8a0dc8e7e44ff693ce6aab5c9f2634bf3416c98f57591e1` | `tablet10-quickview.png`, emulator `Reflux_Tablet` |
| `google-play/tablet-10-inch/04.png` | Play: 10-inch tablet screenshots | 1920 × 1080 | 1,016,017 | `e79638bf7bae7e5ef8109521973bfa10ae42bf5f7c175a8cff5129bc85c6338d` | `tablet10-miniplayer.png`, emulator `Reflux_Tablet` |
| `google-play/tablet-10-inch/05.png` | Play: 10-inch tablet screenshots | 1920 × 1080 | 1,290,021 | `125c2753f6e27d7c60ca025e4dedd822f5931e1f405d39032f6c819a252dbd27` | `tablet10-player.png`, emulator `Reflux_Tablet` |
| `google-play/tablet-7-inch/01.png` | Play: 7-inch tablet screenshots | 1920 × 1080 | 1,075,629 | `a7a3e497f873570163b508bc2b935c9b8edc889531176d0a4fa6beb47737cb97` | `tablet7-home.png`, emulator `Reflux_Tablet7` |
| `google-play/tablet-7-inch/02.png` | Play: 7-inch tablet screenshots | 1920 × 1080 | 965,545 | `05725a4ef3353ab21512ab5497d262ff6bb969f7f792559b5aa5110b7716f40d` | `tablet7-details.png`, emulator `Reflux_Tablet7` |
| `google-play/tablet-7-inch/03.png` | Play: 7-inch tablet screenshots | 1920 × 1080 | 522,299 | `3737d705cad91adc67ba6296735a84b073e9cb1f6af4150b965e55d5d1f591f0` | `tablet7-quickview.png`, emulator `Reflux_Tablet7` |
| `google-play/tablet-7-inch/04.png` | Play: 7-inch tablet screenshots | 1920 × 1080 | 1,276,189 | `87b6da156127074546743accd292949634f321ed2c8c72f11c3c5ae03c190835` | `tablet7-player.png`, emulator `Reflux_Tablet7` |
| `google-play/tablet-7-inch/05.png` | Play: 7-inch tablet screenshots | 1920 × 1080 | 1,033,989 | `08d86adf3dc8feb0f14f9acef13ed4299e2a6f59dff2314f5d16e57815121fc0` | `tablet7-movies.png`, emulator `Reflux_Tablet7` |
| `google-play/tv/01.png` | Play: Android TV screenshots | 1920 × 1080 | 1,171,937 | `5b8c5173e0adfe7793aebc80f54afbda7790ba37a1bdfed32b5ab612865cd62d` | `tv-home.png`, emulator `Reflux_TV` (Google TV image) |
| `google-play/tv/02.png` | Play: Android TV screenshots | 1920 × 1080 | 592,683 | `e623a66e0c7c3c364e71769ef74cb1ec8fb05423ba415537307b31869407026e` | `tv-quickview.png`, emulator `Reflux_TV` (Google TV image) |
| `google-play/tv/03.png` | Play: Android TV screenshots | 1920 × 1080 | 439,939 | `9a7e648f3f47e7dc218e85c81cd0b81acdb9ac35a81aec204ffa8de4bc7bc84a` | `tv-keyboard.png`, emulator `Reflux_TV` (Google TV image) |
| `google-play/tv/04.png` | Play: Android TV screenshots | 1920 × 1080 | 928,417 | `7c3b0fdc4aa3c8266442399d541fab66d3c80787b495a4f3f2894779af7f74f4` | `tv-movies-rail.png`, emulator `Reflux_TV` (Google TV image) |
| `google-play/tv/05.png` | Play: Android TV screenshots | 1920 × 1080 | 1,169,901 | `517a1949f70d511d45be0a2a6ca61d855c115d735da3f0d0d7601ba666eaf7f2` | `tv-details.png`, emulator `Reflux_TV` (Google TV image) |
| `google-play/tv/06.png` | Play: Android TV screenshots | 1920 × 1080 | 1,969,339 | `493ec8963532a5afe0d777b438d47bacf8e32f8619a8eea8664d02d22bd972f2` | `tv-player.png`, emulator `Reflux_TV` (Google TV image) |
| `google-play/tv-banner/01.png` | Play: TV banner | 1280 × 720 | 47,485 | `c4a50f405c22e89ce564b930a9ed830fe1efb19a8a9ef0f52d281beedecb3a77` | brand file `design/brand/store/play-tv-banner-1280x720.png` (flattened to RGB), no capture |

## Re-rendering

From this folder, with LaunchFrame installed and `S` its `scripts` folder, once the captures are restored (the PNGs are not in Git; the six Fire TV captures also exist in Beta 3's folder):

```
python -I working/build.py
python S/render_html.py "working/google-play/phone/*.html" --outdir google-play/phone --size 1080x1920
python S/render_html.py "working/google-play/tablet-10-inch/*.html" --outdir google-play/tablet-10-inch --size 1920x1080
python S/render_html.py "working/google-play/tablet-7-inch/*.html" --outdir google-play/tablet-7-inch --size 1920x1080
python S/render_html.py "working/google-play/tv/*.html" --outdir google-play/tv --size 1920x1080
python S/render_html.py "working/amazon-appstore/fire-tv/*.html" --outdir amazon-appstore/fire-tv --size 1920x1080
python S/render_html.py "working/google-play/feature-graphic/*.html" --outdir google-play/feature-graphic --size 1024x500
python S/render_html.py "working/amazon-appstore/fire-tv-background/*.html" --outdir amazon-appstore/fire-tv-background --size 1920x1080
python S/contact_sheet.py . && python S/contact_sheet.py . --thumb-height 180 --out previews/store-scale.png --thumbnails previews/thumbnails
python S/validate_assets.py . --final --report validation-report.md
```

The icons, TV banner and Fire TV icon are the brand's files in `design/brand/store`, copied (the 1280 × 720 ones flattened onto #0A0A0B, which changes nothing: they are fully opaque).

## Assumptions

- The interface captured is `rc-1` at `dd2a4ae`; no 1.0.0-rc.1 build exists yet, and the build's version name is `0.9.0-beta.3`.
- Tablets use 16:9 (Play's own tablet aspect), so both tablet sets are 1920 × 1080.
- The Fire TV set shows Beta 3's UI; it is assumed, not verified on this branch, that the Fire TV screens have not changed.

## Known limitations

- **Fire TV is not fresh** (above). Recapture on the physical stick before submitting, then re-register the captures and re-render `fire-tv` and `fire-tv-background`.
- The Google TV set is an emulator set; there is no physical Google TV.
- Trickplay scene previews are not shown: the demo server has none.
- The demo library is seven Blender films from one demo server, so no shot proves "every source in one view", and no headline claims it. Four films' backdrops are crops of their own CC posters (`project-profile.md`, Constraints).
- The phone's landscape player (phone 04) is shown turned a quarter turn, as in Beta 2 and 3.
- Found while capturing (reported for the tracker, not fixed): the Search page showing a stretched video strip when typing with the mini-player active on the phone emulator; see `capture-plan.md`, Findings.

## Remaining tasks

1. Recapture the Fire TV set and background on the physical Fire TV Stick 4K Plus, then re-validate.
2. Decide whether these replace the listings' current images; upload when the release candidate's listing is updated: Play (`google-play/README.md`), Amazon (`amazon-appstore/README.md`).
3. Keep the PNGs somewhere outside Git (this release has no archive yet).
