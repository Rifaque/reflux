# Beta 4 physical-device plan

For the developer's devices, once each is attached and free. Everything here runs against the **debug build**
(`dev.rsxdevelops.reflux.debug`), installed beside the store build and never over it, so the real library on a device is
not touched. Nothing here is "passed" until it has run on the device; results go to `docs/verification/VERIFICATION.md`
as **physical**, with the device, build commit and date.

## 0. Before anything

1. Close other work on the device; check the phone and tablet are unlocked and show their home screen.
2. `adb devices -l` must list both. Device serials are not written in the repository; read them from this list and use
   them as `-s <serial>` below.
3. The Pad 7 (HyperOS) refuses a USB install until it is accepted on its screen (`INSTALL_FAILED_USER_RESTRICTED`):
   watch the tablet during step 1.2 and accept.
4. The Pad 7's debug build has no PIN on Main (memory note of 2026-12-07); if one was set since, the developer gives it for
   the session and it is passed only as `-e unlockPin <pin>` on the command line.

## 1. Build and install (about 6 minutes)

From the integrated commit on `feat/beta-4-foundations` (the handoff names it):

```
./gradlew :android:app:assembleDebug :android:app:assembleDebugAndroidTest
adb -s <phone> install -r android/app/build/outputs/apk/debug/app-debug.apk
adb -s <phone> install -r android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s <tablet> install -r android/app/build/outputs/apk/debug/app-debug.apk
adb -s <tablet> install -r android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s <device> shell dumpsys package dev.rsxdevelops.reflux.debug | grep versionName
```

The version must read `0.9.0-beta.4`. The instrumented runner for every class below:

```
adb -s <device> shell am instrument -w -r -e class dev.reflux.android.<Class> dev.rsxdevelops.reflux.debug.test/androidx.test.runner.AndroidJUnitRunner
```

Run one device at a time for walks that draw on screen; the whole suite may run on both at once.

## 2. Priority order

| # | What | Phone (2a) | Pad 7 | How | Criteria / issues |
| --- | --- | --- | --- | --- | --- |
| 1 | The automated on-device suite, all classes | yes | yes | `am instrument -w -r dev.rsxdevelops.reflux.debug.test/androidx.test.runner.AndroidJUnitRunner` (about 25 min) | regression; QA-03 |
| 2 | **Navigation (D-83):** pin two libraries in Sources; the phone bar shows the first as a fifth tab; Settings > Navigation: give one a mark, hide one, choose None, then Collections; rotate the phone (the side rail follows); the tablet rail shows both pins with marks, hides the hidden one; Movies has its heading, no selector | yes | yes | `NavigationOnDeviceTest` (on the branch since 2026-12-19: pins two folders of its own, checks the bar, marks, hiding and the fifth place, saves pictures under the app's `walks/`, and restores the profile's pins and bar) | D-83, B-218, AC-SRC-01 |
| 3 | Profile button on Home and Movies: placement, size, the viewer's mark with two profiles | yes | (rail) | look | D-83 |
| 4 | Motion: page change from the bar and rail, skeleton to posters on a cold Movies, a menu opening from Sort, Search opening, a checkmark (mark watched) | yes | yes | look; reduced motion on (Settings > Accessibility > Remove animations) once | D-84 |
| 5 | Downloads with the screen off, and back in Reflux | yes | yes | `BackgroundDownloadsOnDeviceTest`, then a download of a film with the screen locked for 5 minutes | AC-DOWN-01 |
| 6 | The outstanding phone walk | yes | | `RunTwoFindingsWalkOnDeviceTest`, `PhaseThreeWalkOnDeviceTest` | B-209, B-211, B-212, B-223 |
| 7 | Home's layout and editor by touch; HOME-11's start under 1.5 s | yes | yes | `QuickViewTimingOnDeviceTest`, `StartThreadOnDeviceTest`; editor by hand | AC-HOME-03, AC-HOME-11, AC-HOME-12 |
| 8 | Two profiles: switch, PIN back-off across a restart | yes | yes | by hand | PROF-09, AC-PROF-07-3 |
| 9 | Performance: cold start ×5 | yes | yes | `adb shell am start -W -n dev.rsxdevelops.reflux.debug/dev.reflux.android.MainActivity` five times after `am force-stop` | PERF-04 |
| 10 | Batch 2.3 items that need hardware: a download to removable storage, unplugged and replugged | if an SD/USB-C drive is at hand | yes | by hand | AC-DOWN-05-1, -2 |
| 11 | Library upgrade: the repository's invented Beta 3 library (format 8) opened by the debug build | yes | | `LibraryBackupOnDeviceTest`, `StorageAndSyncOnDeviceTest` | QA-01, UPD-09 |

Fire TV Stick 4K Plus (network adb; its address is asked each time): the glow (B-219, B-220), Home's order and New
Episodes, the Home editor by remote (AC-HOME-03-4, AC-HOME-12-1), the hero by remote (AC-HOME-06-10), B-221's lag, the 50 ms
sound measure on a release-style build (AC-UX-29-2), the rail's frame cost (AC-UX-30-8), PLAY-16-6, the D-83 rail with pins
and Collections, and a whole walk by remote: `TelevisionOnDeviceTest`, `StickOnDeviceTest`, `ControllerNavigationOnDeviceTest`.

## 2a. The build these run against

Only a build from a commit on which Phase 3's consolidated run passed: its hash is written with every result. Phase 3's second run is on `77996d89`; a device session starts once that run is green, from that commit or a later one that changes no product code.

## 3. What is never done

- Installing over the store build, clearing the store build's data, or copying a device's own library off it (it holds
  the developer's real titles).
- Guessing, changing or removing a PIN.
- Driving a device while it is in use.
