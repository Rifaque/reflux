# Reflux — store assets for 0.9.0-beta.3

Made with LaunchFrame 2.0.0 (the Claude Code plugin `launch-frame@launch-frame`) in Beta 3's Phase 4, 2026-12-02, on the owner's authorisation. **Generated and validated; nothing uploaded.** The folder name is the version these assets are for.

**The images are kept out of Git** (`.gitignore`: `store-assets/**/*.png`), as Beta 2's were: see [ARCHIVE.md](ARCHIVE.md).

## Status

| Store | Device / asset | Folder | Count | Size (px) | Sources | Status |
| --- | --- | --- | --- | --- | --- | --- |
| Google Play | Phone screenshots | `google-play/phone` | 6 | 1080 × 1920 | emulator `Reflux_Phone` | validated |
| Google Play | 7-inch tablet screenshots | `google-play/tablet-7-inch` | 5 | 1920 × 1080 | emulator `Reflux_Tablet7` | validated |
| Google Play | 10-inch tablet screenshots | `google-play/tablet-10-inch` | 5 | 1920 × 1080 | emulator `Reflux_Tablet` | validated |
| Google Play | Android TV / Google TV screenshots | `google-play/tv` | 6 | 1920 × 1080 | emulator `Reflux_TV` (Google TV image) | validated |
| Google Play | Feature graphic | `google-play/feature-graphic` | 1 | 1024 × 500 | crop of `tv-home.png` (emulator) | validated |
| Google Play | TV banner (brand's own) | `google-play/tv-banner` | 1 | 1280 × 720 | `design/brand/store` | validated |
| Google Play | App icon (brand's own) | `google-play/app-icon` | 1 | 512 × 512 | `design/brand/store` | validated |
| Amazon Appstore | Fire TV screenshots | `amazon-appstore/fire-tv` | 6 | 1920 × 1080 | **physical** Fire TV Stick 4K Plus | validated |
| Amazon Appstore | Fire TV app icon (brand's own) | `amazon-appstore/fire-tv-icon` | 1 | 1280 × 720 | `design/brand/store` | validated |
| Amazon Appstore | Fire TV background | `amazon-appstore/fire-tv-background` | 1 | 1920 × 1080 | **physical** stick's Home, blurred | validated |
| Amazon Appstore | Small and large icons (brand's own) | `amazon-appstore/fire-tablet-icons` | 2 | 114 × 114, 512 × 512 | `design/brand/store` | validated (filed under LaunchFrame's only key for them; no Fire tablet is listed or claimed) |

`validate_assets.py . --final`: **PASS, 0 errors, 0 warnings** (`validation-report.md`). `captures.py verify`: OK (33 captures, all `auto-captured`). LaunchFrame's own tests: 62 passed, 1 skipped (the live-emulator test, which needs `LAUNCHFRAME_LIVE_SERIAL`).

**Emulator results are emulator results:** the phone, both tablets and the Google TV set come from Android emulators on the development PC; only the Fire TV set (and the Fire TV background) come from a physical device. The Fire TV set uses no emulator capture, and the Google TV set none of the stick's.

## What's here

`project-profile.md` (what Reflux is and which features can be claimed), `capability-report.md` (targets from repository evidence), `capture-plan.md` (every source: screen, device, how; the Fire TV session's safety checks), `design-system.md` (evidence, campaign system, changes from Beta 2, storyboards, headline evidence, review log), `validation-report.md`, `source-screenshots/` (33 untouched captures and `captures.json`; the physical device's network address is withheld), `working/` (`build.py`, the storyboard as data; `campaign.css`; one HTML per image; Manrope with its OFL licence; the brand SVGs), `previews/` (contact sheet, store-scale sheet, thumbnails), and one README per store.

## Screenshot story

Same arc as Beta 2, so the listing stays coherent: what Reflux is (Home) → what you know before playing (a film's page) → Quick View → the player → the mini-player → search as you type. Tablets and TV follow it with their own screens; the TV sets add the remote (Menu, Beta 3's console-like keyboard, Left to the rail) and end with one unaltered capture. Each headline's evidence: `design-system.md`, "Headline evidence".

## Asset manifest

| File | Store slot | Size (px) | Bytes | SHA-256 | Source capture and device |
| --- | --- | --- | --- | --- | --- |
| `google-play/phone/01.png` | Play: Phone screenshots | 1080 × 1920 | 1,168,608 | `ca935218fdd67820cb54813ea0d3ecadbe3ebbee0fcd458a0feea098fb2348ea` | `phone-home.png`, emulator `Reflux_Phone` |
| `google-play/phone/02.png` | Play: Phone screenshots | 1080 × 1920 | 960,097 | `ac8a6ff4d7a74c2cbbba8c051d56bc7147cef1a124527c94943535ae89561ac2` | `phone-details.png`, emulator `Reflux_Phone` |
| `google-play/phone/03.png` | Play: Phone screenshots | 1080 × 1920 | 651,795 | `c5c437d69c85fbf4f8305f227399cd1cec02932a982ec382c546d76ffd8abe06` | `phone-quickview.png`, emulator `Reflux_Phone` |
| `google-play/phone/04.png` | Play: Phone screenshots | 1080 × 1920 | 1,130,421 | `015eccd5ff34d53df8b8c31987892e86fd37b3f2a76c9f5c47a48bfbf64880c5` | `phone-player-landscape.png`, emulator `Reflux_Phone` |
| `google-play/phone/05.png` | Play: Phone screenshots | 1080 × 1920 | 1,027,340 | `d4a5ebf20bbd8a21ebc88739e4c82354e7a41150c1bd28f3538273c0caa8d02f` | `phone-miniplayer.png`, emulator `Reflux_Phone` |
| `google-play/phone/06.png` | Play: Phone screenshots | 1080 × 1920 | 831,667 | `1e2af4504eca641c5e914a6613aaae5567a6697102d02855bce557bbeca26e31` | `phone-search.png`, emulator `Reflux_Phone` |
| `google-play/tablet-7-inch/01.png` | Play: 7-inch tablet screenshots | 1920 × 1080 | 1,112,881 | `d67eaedbd7375bf5e4729c0ad644f703006f844571252844766c2bb6befa8040` | `tablet7-home.png`, emulator `Reflux_Tablet7` |
| `google-play/tablet-7-inch/02.png` | Play: 7-inch tablet screenshots | 1920 × 1080 | 907,852 | `a7c8a8589c345f75609221cd140a40a023606822f678b90738f0fb655e550a1e` | `tablet7-details.png`, emulator `Reflux_Tablet7` |
| `google-play/tablet-7-inch/03.png` | Play: 7-inch tablet screenshots | 1920 × 1080 | 525,818 | `d1b4990bac3e213b0190b6af0daa26505874bc29d68dedd19c3c20a4c26869f2` | `tablet7-quickview.png`, emulator `Reflux_Tablet7` |
| `google-play/tablet-7-inch/04.png` | Play: 7-inch tablet screenshots | 1920 × 1080 | 1,296,578 | `bb1a245bdb57d118964e81b2ddb7324768d6047d06ac74f87adf6c93b1f37836` | `tablet7-player.png`, emulator `Reflux_Tablet7` |
| `google-play/tablet-7-inch/05.png` | Play: 7-inch tablet screenshots | 1920 × 1080 | 1,016,122 | `a1aeec1722aca800a756207e4acda952b13a1440246042f2ee6d0a913fc7511f` | `tablet7-movies.png`, emulator `Reflux_Tablet7` |
| `google-play/tablet-10-inch/01.png` | Play: 10-inch tablet screenshots | 1920 × 1080 | 1,014,035 | `aa2325b7245e71584485552bd8565f0c57cb860ef2a97a24247481e0ac02979a` | `tablet10-home.png`, emulator `Reflux_Tablet` |
| `google-play/tablet-10-inch/02.png` | Play: 10-inch tablet screenshots | 1920 × 1080 | 1,044,966 | `367cd90f2659c167e44b4103f4dab617f78c78d1a5e97475eba5eb8f1e8c2f9a` | `tablet10-details.png`, emulator `Reflux_Tablet` |
| `google-play/tablet-10-inch/03.png` | Play: 10-inch tablet screenshots | 1920 × 1080 | 813,581 | `6d548ff9a4679428eb29327e93b2e5ef6c96dd8c188f15a7d9afe482656a5c6f` | `tablet10-quickview.png`, emulator `Reflux_Tablet` |
| `google-play/tablet-10-inch/04.png` | Play: 10-inch tablet screenshots | 1920 × 1080 | 1,017,992 | `13f2ba69cf5097514c59078c4b8b031479f44f0e4bba36f5d3f8a5bb6b30855d` | `tablet10-miniplayer.png`, emulator `Reflux_Tablet` |
| `google-play/tablet-10-inch/05.png` | Play: 10-inch tablet screenshots | 1920 × 1080 | 1,308,396 | `ace61d741304a1041f0519894d915d44a5f093d17bd98e174bb0d71533c59404` | `tablet10-player.png`, emulator `Reflux_Tablet` |
| `google-play/tv/01.png` | Play: Android TV screenshots | 1920 × 1080 | 1,225,615 | `f97bb258f10b2e54151c189ab13be31fb1cbad7004fae2fd47933020bc215a29` | `tv-home.png`, emulator `Reflux_TV` |
| `google-play/tv/02.png` | Play: Android TV screenshots | 1920 × 1080 | 606,169 | `51018218f71e3f2d09f8175d9a80e9c64279c618bb8c3f4942189cceb9a6bbc4` | `tv-quickview.png`, emulator `Reflux_TV` |
| `google-play/tv/03.png` | Play: Android TV screenshots | 1920 × 1080 | 469,099 | `e51930583f8dbd531ca16cb2ad2369eadacf0f46a25772850704ca74bdaddfc9` | `tv-keyboard.png`, emulator `Reflux_TV` |
| `google-play/tv/04.png` | Play: Android TV screenshots | 1920 × 1080 | 912,685 | `7aeb70c3525c827340b3c5f2a18ad96fd58491e5b72c2454368ab5bee5d287d0` | `tv-movies-rail.png`, emulator `Reflux_TV` |
| `google-play/tv/05.png` | Play: Android TV screenshots | 1920 × 1080 | 1,213,038 | `0fa32a171fba3c0b5f1c78c5fa2b04c27f6cd6f5c8eb8c2f777c939cc9dcba2c` | `tv-details.png`, emulator `Reflux_TV` |
| `google-play/tv/06.png` | Play: Android TV screenshots | 1920 × 1080 | 2,039,928 | `4c4f3c5099b7a58ca16caf77e95b1a8d0421462d428383d9c5cb44fd4d0cdd39` | `tv-player.png`, emulator `Reflux_TV` |
| `google-play/feature-graphic/01.png` | Play: Feature graphic | 1024 × 500 | 290,542 | `6c5d4cb3a9ad30ce99a902aef67e485e75dff33ea380fe59cc32a1a8d810e1c2` | `tv-home.png`, emulator `Reflux_TV` |
| `google-play/tv-banner/01.png` | Play: TV banner | 1280 × 720 | 30,635 | `09bb6b7595a30cf53d36348a02be4bd339d6255d845afa18e08b9904194a138d` | brand file `design/brand/store/play-tv-banner-1280x720.png (flattened to RGB)`, no capture |
| `google-play/app-icon/01.png` | Play: App icon (512) | 512 × 512 | 15,296 | `d69b064357f023d2160ee526c06e390be68500bc92d1380a2ba4816e342be506` | brand file `design/brand/store/play-icon-512.png (unchanged)`, no capture |
| `amazon-appstore/fire-tv/01.png` | Amazon: Fire TV screenshots | 1920 × 1080 | 1,158,128 | `a8ab6fbbeecd23e4e30c3a14321ca0ace9c1cceb54c36703a665e7e6271e7fb4` | `firetv-home.png`, **physical** Fire TV Stick 4K Plus (AFTMA08C15) |
| `amazon-appstore/fire-tv/02.png` | Amazon: Fire TV screenshots | 1920 × 1080 | 633,428 | `d1ab7c6e28a0db7fb27dd23e25f576b6fa1001314b7e8ac6f6bb4b67e02093c1` | `firetv-quickview.png`, **physical** Fire TV Stick 4K Plus (AFTMA08C15) |
| `amazon-appstore/fire-tv/03.png` | Amazon: Fire TV screenshots | 1920 × 1080 | 443,677 | `0509c6ae984409c488c5be9bb0e34fc479a013c1cff9d760303cb09f7b07a5f7` | `firetv-keyboard.png`, **physical** Fire TV Stick 4K Plus (AFTMA08C15) |
| `amazon-appstore/fire-tv/04.png` | Amazon: Fire TV screenshots | 1920 × 1080 | 876,923 | `c0ba4111a90f84296a79073b17191452e6eec1000f1f1e91a1d973838e1b542a` | `firetv-movies-rail.png`, **physical** Fire TV Stick 4K Plus (AFTMA08C15) |
| `amazon-appstore/fire-tv/05.png` | Amazon: Fire TV screenshots | 1920 × 1080 | 1,151,771 | `ac545229b4afea1eed40f240dd062649a8ae3b950693d7872c0a3b779c3b6c21` | `firetv-details.png`, **physical** Fire TV Stick 4K Plus (AFTMA08C15) |
| `amazon-appstore/fire-tv/06.png` | Amazon: Fire TV screenshots | 1920 × 1080 | 1,964,640 | `e263a762c3050f71d2d65cbc66cf2ac59325a8a375e12a2fc6112634f1c4e534` | `firetv-player.png`, **physical** Fire TV Stick 4K Plus (AFTMA08C15) |
| `amazon-appstore/fire-tv-icon/01.png` | Amazon: Fire TV app icon | 1280 × 720 | 30,635 | `09bb6b7595a30cf53d36348a02be4bd339d6255d845afa18e08b9904194a138d` | brand file `design/brand/store/amazon-firetv-icon-1280x720.png (flattened to RGB)`, no capture |
| `amazon-appstore/fire-tv-background/01.png` | Amazon: Fire TV background | 1920 × 1080 | 422,635 | `8ff5cc66306818ce0baefba205f7ebe379ab5ba61ca384e5be887c52d81bd1e9` | `firetv-home.png`, **physical** Fire TV Stick 4K Plus (AFTMA08C15) (blurred to colour only) |
| `amazon-appstore/fire-tablet-icons/01-small.png` | Amazon: Small icon (114) / Large icon (512) | 114 × 114 | 2,543 | `7b0e7c286b43065b86de015842caf4a10b33c1c2cc15bb9dfcc186721205f7d2` | brand file `design/brand/store/amazon-icon-114.png / amazon-icon-512.png (unchanged)`, no capture |
| `amazon-appstore/fire-tablet-icons/02-large.png` | Amazon: Small icon (114) / Large icon (512) | 512 × 512 | 15,296 | `d69b064357f023d2160ee526c06e390be68500bc92d1380a2ba4816e342be506` | brand file `design/brand/store/amazon-icon-114.png / amazon-icon-512.png (unchanged)`, no capture |

## Re-rendering

From this folder, with LaunchFrame installed (`/plugin install launch-frame@launch-frame`) and `S` its `scripts` folder, once the captures are restored from the archive:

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

- Beta 3's interface is final for this release (0.9.0-beta.3, versionCode 90033); the capture build is that code (`capture-plan.md`).
- Store specs are LaunchFrame's profile, checked 2026-11-20; not re-read from the stores' pages in this session.
- Tablets use 16:9 (Play's own tablet aspect), so both tablet sets are 1920 × 1080.

## Known limitations

- Trickplay scene previews are not shown: the demo server had none.
- The demo library is seven Blender films from one demo server, so no shot proves "every source in one view", and no headline claims it. Four films' backdrops are crops of their own CC posters (`project-profile.md`, Constraints).
- New Beta 3 features that a still image cannot show (page motion, menu sounds) are not headlined.
- Found while capturing (not a store-asset problem; reported for the tracker): on Fire TV (physical) and Google TV (emulator), pressing Back to close a Quick View opened with Menu closes it **and** opens the navigation rail.

## Remaining tasks (owner)

1. Decide whether these replace the listings' current images; upload when Beta 3's listing is updated: Play (`google-play/README.md`), Amazon (`amazon-appstore/README.md`).
2. Keep the archive (ARCHIVE.md) with the release.
