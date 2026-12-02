# Capture plan — Reflux 0.9.0-beta.3

**Build:** `./gradlew :android:app:assembleDebug :android:app:assembleDebugAndroidTest -Preflux.trakt.clientId= -Preflux.android.applicationId=dev.rsxdevelops.reflux.shot` from `beta-3` at `0e4f904` (release 0.9.0-beta.3, versionCode 90033; `9b03ce7`, the branch's head when the work resumed, changes only two documents, so the APK is that code). Installs as `dev.rsxdevelops.reflux.shot.debug` beside, never over, any other Reflux install; no Trakt Client ID, so no provider art or metadata.

**Data:** a throwaway Jellyfin 10.10.7 in Docker on the development PC, published on 127.0.0.1 only (memory limit 900 MB); seven Blender open films whose posters and backdrops are their Creative Commons artwork (project-profile.md, Constraints), with Reflux's own one-line descriptions in local NFO files and no internet metadata; three part-watched (Sprite Fright 30 %, the most recent; Coffee Run 42 %; Cosmos Laundromat 55 %). Each device was connected through the app's own instrumented helper (`JellyfinExecutionOnDeviceTest#prepareTheInstalledApplication`, the account passed on adb's stdin and deleted after). Emulators reach the server as 10.0.2.2; the Fire TV Stick reached it through `adb reverse tcp:8096` (nothing published on the LAN).

**Status bar:** LaunchFrame `prepare` (demo mode 9:41, dark theme), restored afterwards; the compositions crop the status bar off. **Every capture:** `capture_android.py shot` (`adb exec-out screencap -p`, native resolution), or, where the player's controls leave too quickly for that script's device query, the same LaunchFrame functions with the key or tap sent just before the screencap (`kshot`, recorded identically in `captures.json`). All on 2026-12-02.

| # | Target | Screen / feature | How it was reached | Device | Status |
| --- | --- | --- | --- | --- | --- |
| 1 | fire-tv | Home, Sprite Fright featured, focus on Resume | launch | **physical** Fire TV Stick 4K Plus `AFTMA08C15`, Fire OS, API 30, 1920 × 1080 @ 320 dpi | `firetv-home.png` |
| 2 | fire-tv | Movies, rail opened by Left | Left, Down, OK, Left | same | `firetv-movies-rail.png` |
| 3 | fire-tv | Movies, Cosmos Laundromat focused | Right ×3 | same | `firetv-movies.png` (spare) |
| 4 | fire-tv | Quick View by the remote's Menu key | `KEYCODE_MENU` | same | `firetv-quickview.png` |
| 5 | fire-tv | Search, Reflux's keyboard, "s" typed, three suggestions | rail → Search, Right, Up to the field, OK, "s" on the keyboard | same | `firetv-keyboard.png` |
| 6 | fire-tv | Sprite Fright's page (Resume, From the start) | Home → Details | same | `firetv-details.png` |
| 7 | fire-tv | Player with controls, Elephants Dream | Movies → Elephants Dream → Play; Up | same | `firetv-player.png` (a first frame after the controls had gone was removed) |
| 8–14 | phone | Home; Movies; Sintel's page (4K HDR10); Quick View (long press, Cosmos Laundromat); search for "s"; player landscape with controls; Movies with the mini-player | taps by content description; `input text s`; rotation 1 | emulator `Reflux_Phone` 1080 × 2400 @ 420 dpi, Android 16 | `phone-*.png` (7) |
| 15–21 | tablet-10-inch | Home (sidebar); Movies; Quick View; Sprite Fright's page; player; Movies with mini-player; search | as above | emulator `Reflux_Tablet` 2560 × 1600 @ 320 dpi | `tablet10-*.png` (7) |
| 22–26 | tablet-7-inch | Home (rail); Movies; Quick View; Cosmos Laundromat's page; player | as above | emulator `Reflux_Tablet7` 1920 × 1200 @ 320 dpi | `tablet7-*.png` (5) |
| 27– | tv | Home, Quick View (Menu), keyboard, rail, Sprite Fright's page, player | D-pad, as on the Fire TV | emulator `Reflux_TV` (Google TV image, Android 16) 1920 × 1080 | `tv-*.png` |

Removed (recorded in `captures.json` → `removed`, with reasons): a Fire TV player frame without controls, first 10-inch frames where the automation missed the sidebar's labels, and a phone check frame.

## Fire TV session safety

Every key went through a guard that first read `mCurrentFocus` and sent nothing unless the capture build was in front; the stick was woken with `KEYCODE_WAKEUP`. Before and after, `dumpsys package` of `dev.rsxdevelops.reflux` and `dev.rsxdevelops.reflux.debug` (version codes, install and update times) were compared: identical. The capture build and its test APK were uninstalled, the `adb reverse` removed, the stick sent Home and to sleep. Its network address is not written in this folder (`captures.json` records the serial as withheld).

## Blockers and fallbacks

- **Trickplay previews:** not captured: the demo server has none, and the videos are still pictures.
- **A finding, not a blocker:** on the Fire TV, pressing Back (adb `input keyevent BACK`) to close a Quick View opened with Menu closed it **and** opened the navigation rail (4 of 4 tries); a further Right returned to the card. Reported to the coordinator for the tracker; it does not change any capture.

## Restore

Each emulator: `capture_android.py restore` (demo mode off, rotation restored) and stopped. The demo Jellyfin container is removed after the captures.
