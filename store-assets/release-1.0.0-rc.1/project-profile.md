# Project profile — Reflux 1.0.0-rc.1

## In one sentence

Reflux is a free, open-source media player for the films and shows people already have (local folders, Jellyfin, Plex, SMB and WebDAV shares), one library on Android phones and tablets, Android TV / Google TV, Fire TV, Windows and Linux.

## Audience

People with their own media collection, often a home server, who watch on several devices including a TV and a controller or remote. No account is needed; nothing is sent to the makers.

## Platforms

| Target | Evidence | Selected |
| --- | --- | --- |
| google-play/phone | `android/app/src/main/AndroidManifest.xml` LAUNCHER activity; walks on the physical Nothing Phone (2a) (docs/verification/VERIFICATION.md) | yes |
| google-play/tablet-7-inch | `design/.../Layout.kt` `formFactor()`: shortest side ≥ 600 dp and width < 1200 dp → tablet rail; confirmed at runtime on the `Reflux_Tablet7` emulator (960 × 600 dp) | yes (forced from Probable with that evidence) |
| google-play/tablet-10-inch | Same rule: ≥ 1200 dp → sidebar; runtime on `Reflux_Tablet` (1280 × 800 dp); physical Xiaomi Pad 7 walks | yes (forced from Probable) |
| google-play/tv | Manifest LEANBACK_LAUNCHER, `android:banner`, leanback not required | yes |
| google-play/app-icon | Play's listing needs a 512 × 512 icon (`release/store-listing.md`, Artwork) | yes (the brand's own) |
| amazon-appstore/fire-tv | The same TV build is Reflux's Fire OS release (`release/amazon-appstore.md`) | yes; the set reuses Beta 3's physical Fire TV Stick 4K Plus captures (not recaptured: no physical stick in this session) |
| amazon-appstore/fire-tablet-icons | Amazon's console asks every listing for a 114 and a 512 icon (`release/store-listing.md`); LaunchFrame's only key for them | yes, **icons only**: no Fire tablet is listed, claimed or captured |
| Fire tablet screenshots, foldable, Chromebook, Wear OS, Automotive, XR | No declaration; Android XR excluded at M11 | no |

## Features (evidence-backed)

| Feature | Evidence (file / screen) | Visual? | Differentiator? |
| --- | --- | --- | --- |
| One library from folders, Jellyfin, Plex, SMB, WebDAV | ARCHITECTURE.md "Source abstraction"; Sources page | weak (one demo server) | yes |
| Home with a featured title and Continue Watching | `*-home.png`; B-014 | strong | yes |
| Details: resolution, HDR, codec, sound, source per version | `phone-details.png` (4K · HDR10, HEVC 3840 × 2160, Dolby Digital, Home Server) | strong | yes |
| Media Quick View (long press, right-click, a remote's Menu, controller X) | `*-quickview.png`; F-P3; INPUT_MODEL.md "Controller mapping" | strong | yes |
| Resume / From the start, progress | `tablet10-details.png`, `tablet7-details.png`, `firetv-details.png`; WATCH_STATE.md | strong | no |
| Player whose controls step aside | `*-player*.png`; CHANGELOG 0.9.0-beta.1 | strong | no |
| Mini-player while browsing | `phone-miniplayer.png`, `tablet10-miniplayer.png` | strong | yes |
| Search as you type, from the library | `*-search.png`, `firetv-keyboard.png` | strong | yes |
| Reflux's own on-screen keyboard for the remote and controller, laid out like a console's (long Space, Enter, Shift and symbols along the foot), with title suggestions | `firetv-keyboard.png`, `tv-keyboard.png`; CHANGELOG 0.9.0-beta.3 "Navigation & Controllers" and "Search & Typing" | strong | yes |
| TV rail opened with Left | `*-movies-rail.png`; NAVIGATION.md | strong | no |
| Sidebar on large tablets (and its icons-only form, Beta 3) | `tablet10-*.png`; CHANGELOG 0.9.0-beta.3 | strong | no |

## New since Beta 3 and not claimed in a headline

Nothing in this release's headlines depends on a change since Beta 3: the Android and TV screens captured are the same designs (the captures come from `rc-1` at `dd2a4ae`; its Android version name is still 0.9.0-beta.3, versionCode 90033, because the version has not been bumped on the branch). The Part 5 changes in `rc-1` are Linux desktop work, not visible on these stores' platforms. No headline claims anything that is not in a capture.

## Not claimable

Trickplay scene previews (the demo server has none), "every source in one view" as a picture (one demo server), speed or "best" claims, ratings, user counts, anything about statistics beyond "nothing is sent" (not on a screen, so not a headline).

## Existing listing and brand material

`design/brand/store/` (icons, feature graphic, TV banner, Fire TV icon and background from `tools/brand/make-brand-assets.py`) and Beta 2's and Beta 3's sets (`store-assets/release-0.9.0-beta.2`, `release-0.9.0-beta.3`). This release keeps Beta 2's storyboard and campaign system so the listing stays coherent, with fresh captures of the `rc-1` build (`dd2a4ae`) on the emulators and Beta 3's physical Fire TV captures reused for the Fire TV set.

## Constraints

The demo library is the Blender Foundation's open films with their Creative Commons artwork (credited at reflux.rsxdevelops.dev/legal/third-party#artwork), served by a throwaway local Jellyfin 10.10.7 with no internet metadata and each film's description from Reflux's own NFO files (rebuilt for this release from the same Commons files; see capture-plan.md); the build used carries no Trakt Client ID. Four films' backdrops (Sintel, Sprite Fright, Cosmos Laundromat, Tears of Steel) are 16:9 crops of those films' own CC posters (the poster's title and credits cropped away), because Commons has no 16:9 still for them; their "video" is that crop held as a still picture. No personal library, server address or profile name appears.
