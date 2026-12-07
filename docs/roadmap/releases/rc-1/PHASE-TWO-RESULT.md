# RC 1 Part 2, Phase Two: result

**Part 2 is complete (2026-12-07; [section M](#m-part-2-complete-2026-12-07)).** The phase's verdict of 2026-12-05 follows, kept as written: **Partially complete.** Sections E, J, K, L and O, H1 and I5, P1 and R are implemented and pass their automated tests; B-138, the regression K brought, is fixed; M's blank page (B-140) is fixed, its redesign not done. The playback report added to the phase (B-139) was investigated and not reproduced; it stays open. E is verified in the Ubuntu QA VM; its physical laptop check is outstanding. The completion pass the same day ([section K](#k-rc-1-completion-pass-2026-12-05)) did M2, N, P2, P3, Q, H2 to H4, I3, the application-wide coverage map and a performance audit, and fixed what they found (B-141 to B-145). Still not done: F's walk (D is done in a clean Windows 11 VM, 2026-12-06 to 07, its version-dependent checks with a local qualification build included), I1 and I2 on a device (simulated 2026-12-06), E's physical check; B-139 stays open, and B-026 was reproduced in the VM. The version is unchanged (`0.9.0-beta.3`); no tag, build for distribution or release was made. [PART-2.md](PART-2.md) is the plan; [PHASE-ONE-RESULT.md](PHASE-ONE-RESULT.md) is the phase before.

## A. Commits

| | Commit |
| --- | --- |
| Start (`rc-1` and `origin/rc-1`) | `5506d14` docs: record RC 1 Part 2 Phase One |
| E | `cd43b31` build(linux): add an Ubuntu .deb beside the Linux archive |
| H1 | `0f6f1a7` fix(ui): keep field and dock buttons' focus light inside them |
| J, B-137 | `47ac68f` feat(player): let each profile set its subtitles' appearance |
| I5 | `9d4ec26` feat(player): take the skip on offer with a controller's X |
| K, L, O, P1 | `077f37f` feat(home): turn through suggestions, let profiles arrange Home |
| K, follow-up | `c148dd6` fix(home): keep focus from below on the hero's action, one live region |
| Documentation | `5142c71` docs: record RC 1 Part 2 Phase Two; `1228f18` (CI and B-138 recorded) |
| B-138 | `4f07d41` fix(home): read suggestions' overviews from their entries, fade the hero |
| B-139 | `601508d` feat(desktop): add an opt-in playback timing log; `188f240` fix(desktop): keep the timing log to java.base and out of playback's way; `4d32722` docs: start the B-139 playback synchronization investigation |
| M1, B-140 | `b5fbf7e` fix(downloads): show loading and a failed read instead of a blank page |
| Documentation | `d6f8ce8` (hosted CI for the second pass) |
| B-050, B-087 tests | `d679084` test: cover B-050's joystick gate and B-087's hidden hints |
| N | `962fcc1` feat(player): give the timeline its own row when the buttons crowd it; `571e67f` docs: describe the player bar's layout |
| Q | `1c257ce` feat(keyboard): keep suggestions whole and round the panel with its keys |
| M2 | `92b9582` feat(downloads): gather a show's episodes under the show |
| P2 | `9c4fd39` fix(navigation): name a shrunk sidebar's icons to a resting pointer |
| P3 | `0de03db` feat(desktop): add Reflux to Steam's library from Settings |
| Performance audit, B-141, B-143 | `21ff885` perf(library): read a work's identified files in one query; `23ff99f` perf(home): reuse Home's film and show lists in its smart searches; `207032d` test(ui): time every screen's entry on a large library |
| I3, B-142 | `6edb0f0` fix(gamepad): number Linux joystick buttons by the vendor's layout |
| G, B-145 | `ad9539e` fix(ui): let Settings' rows wrap at the largest text size |
| H2 to H4, B-144 | `36024ea` fix(ui): keep focus rings whole and clear of their neighbours |
| B-146 | `6015e17` fix(ui): keep a pressed control under the pointer |
| B-138 | `503115b` test(ui): measure the hero's crossfade on a step whose picture changes |
| B-147 | `a00cb0c` fix(ui): keep Details' four actions on one line by touch |
| H2 to H4 (hosted Linux) | `51e8408` test(ui): give the focus audit's walks room on hosted Linux (its 10-minute limit never applied; see B-144); then the commit that splits each walk into six parts |
| Documentation | `741a176`, `9d1e0e4` and the commit that records hosted CI |

Hosted CI on `4d32722` (run 47510290742), with B-138's fix, and on `3ffafc9` (run 47516424237), with everything up to this report's update: **every job passed**; the Release workflow passed on both. Earlier, hosted CI on `5142c71` failed on two tests: `MpvEngineTest` on libmpv 0.37 (the test assumed properties 0.37 lacks; fixed in the commit after this report's) and `HomeEntryMatrixTest`, a measured regression from K, open as [B-138](../../../BETA-BUG-TRACKER.md#b-138). The Release workflow passed, including the `.deb` job. Details: [VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-phase-two-2026-12-05).

## B. Stage 0: the baseline

- CI run 47351630063 on `5506d14`: every job passed except the dependency audit, which failed on Maven Central's HTTP 429 (the environment, not the project). Rerun of the failed job: passed.
- [B-135](../../../BETA-BUG-TRACKER.md#b-135) (`HomeEntryMatrixTest`, 711 ms against a 700 ms budget) stays a load-dependent intermittent; its budget was not loosened.
- PHASE-ONE-RESULT.md's end commit is corrected to `5506d14`.

## C. What was implemented

| Section | What | Evidence kind |
| --- | --- | --- |
| H1 | Focus and hover light kept to the button on Search's field and the mini-player's dock: the drawn size separate from the hit target ([B-136](../../../BETA-BUG-TRACKER.md#b-136)) | Automated, rendered (Windows) |
| J | Subtitle appearance per profile: size, position, text colour, background and opacity, outline, shadow, reset; picture subtitles never recoloured, styled ones keep their look ([PLAYBACK.md, section 20](../../../product/PLAYBACK.md)). mpv (desktop) and Media3's Compose layer (Android) | Automated; mpv against real libmpv 0.42 (Windows); Android compiled, not run |
| J3 | Subtitles no longer jump when the controls show or a list opens ([B-137](../../../BETA-BUG-TRACKER.md#b-137)) | Automated, rendered, with a negative control |
| I5 | A controller's X takes the skip on offer in the full player, with its hint; X stays Quick View while browsing | Automated (simulated controller) |
| E | The Ubuntu `.deb`: package, maintainer scripts, no per-user entry when packaged, the release workflow, `release.py`, the download page and docs ([RELEASE.md, "The Ubuntu package"](../../../release/RELEASE.md)) | Containers (Ubuntu 26.04 and 24.04 pass; Debian 12 cannot install, expected); **Verified (Linux VM)** in the Ubuntu QA VM: apt install, menu entry and icons, launch from the menu, the archive's entry removed, `linux-mpv-gl-integrated` and playback to the end, remove, purge with the data kept; **no physical laptop check** |
| K, B-138 | The suggestions' overviews read from their own entries: focus enters Home in 16 frames again (15 before the carousel, 24 to 25 with it); the hero's crossfade fades from the old picture ([B-138](../../../BETA-BUG-TRACKER.md#b-138)) | Automated, rendered, with a negative control; hosted CI |
| M1, B-140 | Downloads shows a loader while it reads and says when it cannot read, with Try again, instead of a blank page ([B-140](../../../BETA-BUG-TRACKER.md#b-140)) | Automated, with a negative control |
| B-139 | An opt-in playback timing log (`REFLUX_PLAYBACK_TIMING`); the report investigated on Linux (VM) and Windows ([the investigation](PLAYBACK-SYNC-INVESTIGATION.md)) | Automated (real libmpv); VM and physical measurements |
| K | Home's hero (with a regression, [B-138](../../../BETA-BUG-TRACKER.md#b-138)): up to ten suggestions, featured first, shuffled once per run and profile; dots bottom right, previous, next, pause; turns every 8 s; never under reduced motion or a screen reader, while hovered or focused, or scrolled away | Automated, rendered |
| L | Home's rows per profile: hide, reorder, reset, from the profile's settings | Automated (library and UI), rendered |
| O | Interface size 90 % to 150 %, a device setting, applied before layout; the picture and the engine's subtitles not scaled | Automated |
| P1 | A heart on a film's or show's poster under a pointer; a screen reader's action on every card; no extra focus stop | Automated (simulated pointer), rendered |
| R | IntroSkipper: the roadmap and website have no IntroSkipper or media-segment item; skips stay chapter-based. Nothing removed | Read from the documents |

The decisions these carry are recorded in [DECISIONS.md, 2026-12-05](../../../decisions/DECISIONS.md).

## D. Tests run

All on the Windows 11 development machine (physical), in the JVM harness with simulated input, unless named otherwise. Details and counts are in [VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-phase-two-2026-12-05).

- New: `InteractionCollisionTest` (2), `SubtitleStyleTest`, `SubtitleAppearanceTest` (4), `SubtitlePlacementTest` (1), `SkipByControllerTest` (1), `HomeSuggestionsTest` (5, library), `HomeChoicesTest` (5), the packaged case of `LinuxDesktopEntryTest`, three `.deb` cases in `test_release.py`, two in the website's `release-lib.test.mjs`; `SmartLibraryTest` gained a stored layout.
- Negative controls: H1's two tests and `SubtitlePlacementTest` fail without their fixes; so do the hero's crossfade test (B-138) and the unreadable-Downloads test (B-140).
- B-138 measured by frames drawn before focus entered Home, two alternating runs per commit; B-139 measured in the Ubuntu QA VM (VM) and on Windows (physical), the method and figures in [the investigation](PLAYBACK-SYNC-INVESTIGATION.md).
- Updated, not weakened: two `PlaybackSessionTest` cases count the Subtitles list's new last line; the bar's buttons never include subtitle appearance (`PlayerControlsTest` unchanged).
- The `.deb`: `tools/ci/linux-check.sh`'s package mode and an install test of 24 checks in Docker containers (VERIFICATION.md).

## E. Cross-platform matrix

| | Windows (physical, dev machine) | Linux | Android phone and tablet | Android TV / Fire TV |
| --- | --- | --- | --- | --- |
| H1 | Automated, rendered | Same shared code; not run | Same shared code; not run | Same shared code; not run |
| J | Automated; real libmpv | VM: not exercised | Compiled; not run on emulator or device | Not run |
| J3 | Automated, rendered | Not run | Not run | Not run |
| I5 | Automated (simulated controller) | 8BitDo on Linux not investigated | Controller audits not done | Not run |
| E | n/a | Containers: Ubuntu 26.04, 24.04 pass; **VM: verified** (install, launch, playback, remove, purge); **physical: not done** | n/a | n/a |
| B-138 | Automated; hosted CI | Hosted CI (ubuntu-24.04 shards) | Same shared code; not run | Same shared code; not run |
| B-139 | **Physical**: 30 min with Reflux's libmpv and options, no drops, no drift | **VM**: Reflux 30 min (1080p) and 5 min (4K), standalone libmpv 20 min; no drift, no progressive loss; **physical: not run** | Not run (no device attached) | Not run (no device; the Fire TV's address not available) |
| B-140 | Automated | Same shared code; not run | Same shared code; not run | Same shared code; not run |
| K, L, O, P1 | Automated, rendered | Not run | Not run | Not run |
| H2 to H4 (B-144), G (B-145) | Automated, rendered: desk, tablet, phone and television layouts in the harness | Same shared code; not run in the VM | Harness layouts only; no device | Harness layout only; no device |
| I3 (B-142) | n/a | Automated: the reader against sysfs and event fixtures of an 8BitDo; **no physical 8BitDo on Linux** | n/a | n/a |
| P3 (Steam) | Automated; **in the real Steam client 2026-12-06** (physical; an isolated copy): add, artwork, launch from Steam, persistence, remove, add again ([B-070](../../../BETA-BUG-TRACKER.md#b-070)) | Automated (the Linux paths); not run on Linux | n/a | n/a |
| D (Windows installer) | **VM** (`Reflux-QA-Windows-11`, clean Windows 11) 2026-12-06: silent install, first launch, playback, the four pages, refusal while running, same-version over Beta 3, uninstall keeping the library, reinstall; ([VERIFICATION](../../../verification/VERIFICATION.md#rc-1-part-2-close-out-windows-2026-12-06)); then interactive fresh install, Start menu, sound, PIN, download, pointer and window states, 150 % and 200 %, high contrast, the interactive uninstall ([VERIFICATION](../../../verification/VERIFICATION.md#rc-1-part-2-d-windows-qualification-in-the-vm-2026-12-06)); B-026 and B-150 fixed and verified there, B-152 open; 2026-12-06 to 07, with a local qualification build `1.0.0-rc.1`: the update from Beta 3, the downgrade refusal and the version collision, and B-151 in a packaged uninstaller ([VERIFICATION](../../../verification/VERIFICATION.md#rc-1-part-2-d-the-version-dependent-installer-checks-2026-12-06-to-07)); B-154 open (low) | n/a | n/a | n/a |
| Performance (B-141, B-143) | Measured, JVM harness | Same shared code; not measured | Not measured on a device | Not measured on a device |

No emulator, VM or container result here is a physical result.

## F. Documentation and tracker

[PART-2.md](PART-2.md), [DECISIONS.md](../../../decisions/DECISIONS.md), [PLAYBACK.md](../../../product/PLAYBACK.md) (section 20), [RELEASE.md](../../../release/RELEASE.md), [VERIFICATION.md](../../../verification/VERIFICATION.md), [CHANGELOG.md](../../../../CHANGELOG.md), [PLAYBACK-SYNC-INVESTIGATION.md](PLAYBACK-SYNC-INVESTIGATION.md) and the [tracker](../../../BETA-BUG-TRACKER.md) (B-136 to B-140; the next free ID is B-141). [ROADMAP.md](../../../ROADMAP.md) and `website/src/roadmap.js` are unchanged: R removed nothing.

## G. Not done

- **B-139:** the tester's playback report is not reproduced and its cause not confirmed; it stays open, treated as release-blocking until the tester's diagnostics log or a physical Linux run shows its scope. What would settle it: [the investigation, section 8](PLAYBACK-SYNC-INVESTIGATION.md#8-status).
- **E:** the physical Ubuntu 26.04 laptop check (mandatory; the VM does not replace it).

- **The completion pass ([section K](#k-rc-1-completion-pass-2026-12-05))** did M2, N, P2, P3, Q, H2 to H4, I3 and the application-wide coverage map; what each still lacks is listed there. The items below remain.
- **D:** done in the clean Windows 11 VM on 2026-12-06 ([VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-d-windows-qualification-in-the-vm-2026-12-06)), and its version-dependent checks on 2026-12-06 to 07 with a local qualification build ([VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-d-the-version-dependent-installer-checks-2026-12-06-to-07)); B-026, B-150 and B-151 fixed and verified in the VM; B-152 open (low); B-154 fixed and verified in the VM on 2026-12-07. A physical Windows machine is Part 4's.
- **F and the walkthrough 5.1 to 5.10:** walked on 2026-12-07 on the Pad 7 and the Phone (2a) (physical, controller input injected), the television on the `Reflux_TV` emulator; what remains is [section L](#l-part-2-qualification-2026-12-07).
- **The controller after a touch on Android ([B-155](../../../BETA-BUG-TRACKER.md#b-155), 2026-12-07):** found in the developer's walk on the Pad 7 with a GameSir G7 Pro; fixed; on the Pad 7 (physical, injected input) the whole on-device suite passes (106 tests, 23 skipped), including a fresh-installation walk by controller, and the television walks pass on the `Reflux_TV` emulator ([VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-the-controller-on-android-after-a-touch-b-155-2026-12-07)). A hand on the controller after the fix is still the developer's.
- **I1, I2:** the Android controller audits. Simulated 2026-12-06: `HandheldControllerAuditTest` (a phone and a tablet, every main screen, reach, visibility and the way back) passes; with a physical controller on the phone and tablet, rotation and the system's overlays still to check ([VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-close-out-windows-2026-12-06)).
- **Q's decisions:** resolved 2026-12-07: the keyboard stays docked (C1); OD-4, B2-013 and B2-014 resolved ([section M](#m-part-2-complete-2026-12-07)).

## H. Limitations

- Android's subtitle appearance compiles but was not seen on an emulator or a device; how Media3's own picture subtitles respond to scaling is drawn by Reflux's layer and not compared on a screen.
- mpv's `sub-scale` on picture subtitles was not observed; the menu says only that their colours cannot change.
- The heart is offered to a pointer only; keyboards, controllers and remotes keep Quick View's and Details' favorite action, and a screen reader has the card's action.
- K's rotation and L's page were checked at 1440 × 900 on a desktop layout; phone and television layouts were not rendered.
- In the VM, playback's speed follows VirtualBox's emulated audio device, so rates there are not compared with the wall clock; the VM decodes in software only.

## I. Coverage added

| Area | Tests |
| --- | --- |
| Interaction states of field and dock buttons | `InteractionCollisionTest` |
| Subtitle appearance and placement | `SubtitleStyleTest`, `SubtitleAppearanceTest`, `SubtitlePlacementTest`, `MpvEngineTest` |
| Controller skip in the player | `SkipByControllerTest` |
| Home's hero and rows | `HomeSuggestionsTest`, `SmartLibraryTest`, `HomeChoicesTest` |
| Interface size, the card's heart | `HomeChoicesTest` |
| The Ubuntu package | `LinuxDesktopEntryTest`, `test_release.py`, `release-lib.test.mjs`, the container install test |
| The hero's crossfade (B-138) | `HomeChoicesTest.theHerosPictureFadesFromTheOldSuggestionToTheNew` |
| Downloads that cannot be read (B-140) | `DownloadsUiTest.aPageThatCannotBeReadSaysSoAndTriesAgain` |
| The playback timing log (B-139) | `PlaybackTimingLogTest` |

## J. Where the next work starts

1. B-139: the tester's diagnostics log (`REFLUX_PLAYBACK_TIMING=1`) and system details; a physical Linux run of the investigation's matrix with VA-API; Android, Android TV and Fire TV runs.
2. The physical Ubuntu 26.04 laptop check of the `.deb` (install, menu and dock icon, launch with `linux-mpv-gl-integrated` in the log, playback, remove, purge), then Ubuntu 26.04's support is confirmed.
3. I1 and I2 on an Android device or emulator; F's walk on the physical devices; P3 in Big Picture and on a Steam Deck (the Windows client itself checked 2026-12-06); I3 with a physical 8BitDo on Linux.
4. On-device runs of J and K on an Android phone or tablet.

## K. RC 1 completion pass (2026-12-05)

On `rc-1`, from `d6f8ce8` to the commits in [section A](#a-commits). Every result is **automated, on the Windows 11 development machine (physical)**, in the JVM harness with simulated input, unless named otherwise; no Android device, Fire TV or physical Linux machine was attached (`adb devices` empty). Details and counts: [VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-completion-2026-12-05).

| Section | What | Evidence kind |
| --- | --- | --- |
| M2 | A show's downloaded episodes gathered under the show, with its poster, count and size; a film or a single episode on its own | Automated |
| N | The timeline gets its own row above the buttons when they leave it too little room; never under half the bar | Automated, rendered |
| P2 | A shrunk sidebar names its icons beside them to a resting pointer; its button says Expand or Shrink | Automated (simulated pointer) |
| P3 | Settings adds Reflux to Steam's library (Windows, Linux) with its artwork, and removes it; Steam's file backed up and written atomically, other shortcuts kept | Automated; the real `shortcuts.vdf` of this machine read and written back byte for byte (Steam closed); **not seen in a Steam client** ([B-070](../../../BETA-BUG-TRACKER.md#b-070)) |
| Q | The keyboard's panel rounded with its keys; suggestions whole, a long one scrolled into view | Automated, rendered |
| H2 to H4 | The app-wide focus collision audit: every screen by controller (and remote on a television), desk at 100 % and 150 %, tablet, phone, television. Found and fixed [B-144](../../../BETA-BUG-TRACKER.md#b-144) (seven kinds: the phone's bar, Sources' row, spacing on Details, Search's tabs and a phone's grid, focus under the phone's top row, the television's prompts over Search). Hover was not audited app-wide | Automated, rendered, each finding looked at in its render |
| I3 | Linux reads an 8BitDo that reports numbered buttons in 8BitDo's own order, as Windows does ([B-142](../../../BETA-BUG-TRACKER.md#b-142)) | Automated against sysfs and event fixtures, with a negative control; **no physical 8BitDo on Linux** |
| G | The application-wide coverage map ([UI-COVERAGE-MAP.md](UI-COVERAGE-MAP.md)); its gaps covered or dispositioned. Its largest-text check found [B-145](../../../BETA-BUG-TRACKER.md#b-145) (Settings' rows cut short), fixed | Automated, rendered, with a negative control |
| Performance | Screen entry on an 11,000-file library, cold and warm ([PERFORMANCE-AUDIT.md](PERFORMANCE-AUDIT.md)): the slowest screen was a 50-episode show's page, [B-141](../../../BETA-BUG-TRACKER.md#b-141); then Home, [B-143](../../../BETA-BUG-TRACKER.md#b-143); both fixed. Slowest after: the player, about 1.1 s cold, 0.75 s warm, unchanged | Measured, JVM harness (Windows, physical); paired runs |
| Bug audit | Every issue classified ([BUG-AUDIT.md](BUG-AUDIT.md)) | Read from the tracker, the code and the tests |
| B-139 | Continued: no tester log, no physical Linux with VA-API, no device; no speculative change ([the investigation, section 9](PLAYBACK-SYNC-INVESTIGATION.md#9-rc-1-completion-pass-2026-12-05)) | Not reproduced; open |

**Still outstanding:** (D is done in the clean Windows 11 VM, its version-dependent checks too, 2026-12-06 to 07; B-152 and B-154 open and low; a physical Windows machine is Part 4's) E's physical Ubuntu laptop, F's walk on physical devices, I1 and I2 with a physical controller (simulated 2026-12-06), P3 in Big Picture and on a Steam Deck (the Windows client checked 2026-12-06), I3 with a physical 8BitDo, B-139.

**The full run** (2026-12-06, details in [VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-completion-2026-12-05)): `./gradlew check :ui:jvmTest --continue` on `6015e17`, 1,948 tests, 45 skipped, 1 failed: `HomeChoicesTest`'s crossfade test, intermittently, on its precondition (two suggestions with test pictures alike); corrected in `503115b`, its class and 20 runs of the test alone then pass. The suite was not run whole again after that test-only commit. The run before, on `36024ea`, found [B-146](../../../BETA-BUG-TRACKER.md#b-146) (a mouse's press lost near the phone's bar), fixed in `6015e17`. Pushed to `origin/rc-1`. Hosted CI: Run 47578852176 on `741a176` (pushed 2026-12-06) **failed**: every Windows job passed; on ubuntu-24.04, (1) shard 1's `DetailActionsLayoutTest.withAFingerAllFourActionsStillSitOnOneLine` failed, a regression from B-144 on Linux's wider text, [B-147](../../../BETA-BUG-TRACKER.md#b-147), fixed in `a00cb0c`; (2) the focus audit's desk and television walks reached the harness's 5-minute limit on the slower runner, so `51e8408` splits each walk in two (browsing; the other pages) with 10 minutes each, the same screens and checks; (3) shard 4 could not resolve the Kover plugin (the plugin repository, as on run 47525606647). **Run 47585355132 on `9d1e0e4`** (attempt 1): **every job passed**, "All checks passed" included: Check on Ubuntu (4.9 min) and Windows (6.6 min), the 8 UI shards (Ubuntu 31.4, 44.8, 51.8, 33.6 min; Windows 20.2, 21.4, 28.1, 17.1 min) and "every one once", the desktop window tests on Ubuntu, Android, the website, release tools and links, workflow lint, the secret scan and the dependency audit. The Release workflow (run 47585355156) passed. Run 47590404990 on `8ddf857` (documents only) failed: three of the audit's walks on time again (the 10 minutes had never applied; each walk is now six parts, see [B-144](../../../BETA-BUG-TRACKER.md#b-144)), and once `TypingWalkTest.aPinByEachInput` on Windows, [B-148](../../../BETA-BUG-TRACKER.md#b-148), not reproduced in 10 local runs. Run 47597930825 on `6291d7d`, with the six-part walks: every job passed (attempt 2; attempt 1 lost one shard to the Kover plugin repository).

## L. Part 2 qualification (2026-12-07)

Evidence: [VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-the-controller-on-android-after-a-touch-b-155-2026-12-07) (B-155, the Pad 7, the television emulator), [the phone](../../../verification/VERIFICATION.md#rc-1-part-2-the-phone-b-155s-follow-up-and-b-156-2026-12-07), [B-154](../../../verification/VERIFICATION.md#rc-1-part-2-b-154-the-older-version-warnings-default-2026-12-07). "Injected" is controller input sent through Android's whole input pipeline by the test, on a physical device; it is not a hand on a controller.

**The walkthrough.** Columns are the devices; "injected" is controller or remote input sent by the test through Android's input pipeline on a physical device.

| # | Area | Tablet: Pad 7 (physical) | Phone: Phone (2a) (physical) | Television: Fire TV Stick 4K Plus (physical) and `Reflux_TV` (emulator) | Result |
| --- | --- | --- | --- | --- | --- |
| 5.1 | First start, empty library, the ways in | Pass (injected) | Pass (injected, after touch) | Pass | Pass |
| 5.2 | Adding media: the server form, the folder picker (the system's; Reflux's own on a television) and back | Pass (injected) | Pass (injected) | Pass | Pass; choosing a real folder in the system's picker is a person's |
| 5.3 | Browsing: Home, Movies, Shows, Search, Details, Quick View | Pass | Pass | Pass | Pass |
| 5.4 | Playback before, during and after; mini-player; picture-in-picture | Pass | Pass | Pass | Pass |
| 5.5 | Controller and focus: D-pad, stick, A, B, X, Y, LB/RB, LT, a held stick | Pass (injected); Pass by hand, GameSir | Pass (injected; B-155's follow-up and B-156 found and fixed); Pass by hand, GameSir | Pass (injected); Pass by hand, GameSir | Pass |
| 5.6 | Settings, profiles, the PIN pad | Pass | Pass | Pass | Pass |
| 5.7 | Rotation and the keyboard | Pass | Pass | n/a (no rotation); the Reflux keyboard Pass | Pass |
| 5.8 | Permissions and their denial | n/a | n/a | Pass on the Fire TV: denied, then allowed | Pass |
| 5.9 | Deep links: Watch Next | n/a | n/a | Pass on `Reflux_TV`'s TV provider; the Fire TV keeps no programs in it (by design) | Pass |
| 5.10 | Offline, errors, start-up time | Pass | Pass; cold start 1.4 to 2.0 s (debug build) | Pass | Pass; a live server's errors need a server (a procedure in VERIFICATION.md) |

**Part 2's issues.** B-026, B-150, B-151: fixed and verified in the Windows VM (B-026's physical check is Part 4's). B-152: open, low. B-153: verified, physical (the developer's check); closed. B-154: fixed, verified in the Windows VM. B-155 and B-156: verified on the Pad 7, the Phone (2a) and the Fire TV with injected input and by the developer's hand, and on emulators; closed. Intermittents seen once and recorded: `TelevisionOnDeviceTest.aFolderChosenByItsPath…` and `PhaseOneWalkOnDeviceTest.theLibrarysSignNeverCoversALabelOrAField` on the phone, `afterATouchAControllerPlaysAFilmAndComesBackToIt` on the tablet emulator. B-149: watched; not seen again in hosted CI on `a9c1f66`, `3112a87`.

**Verdict.** See [section M](#m-part-2-complete-2026-12-07): the controller in hand and Q's decisions, the two items left here, were done by the developer on 2026-12-07.

Not Part 2's: the physical Ubuntu laptop, B-139 and I3 (Part 3); physical Windows, Steam Input, Big Picture and the Steam Deck (Part 4).

**Part 3** starts from [its plan](RC1-PART-3-LINUX-QUALIFICATION.md) and [results template](RC1-PART-3-RESULTS-TEMPLATE.md), unchanged by this work: the laptop's inventory, the `.deb` installed, upgraded, removed and purged, GPU and VA-API, the playback and audio matrix with `tools/qa/make-sync-media.sh`, performance, B-139, and I3 with the 8BitDo. What was run before in WSL2, containers and the Ubuntu QA VM is software-side evidence only; none of it stands for the laptop.

## M. Part 2 complete (2026-12-07)

**Verdict: RC 1 Part 2 is complete**, on `3c4a875` (code and tests; later commits are documentation), on 2026-12-07.

| Requirement | Result | Evidence |
| --- | --- | --- |
| A, B, C (settings and profiles, player menus and episodes, the keyboard) | Done; C1 decided (docked), C2's B2-013 and B2-014 resolved by the developer | [PHASE-ONE-RESULT.md](PHASE-ONE-RESULT.md); [decision](../../../decisions/DECISIONS.md#2026-12-07--rc-1-part-2-complete-od-4-b2-013-and-b2-014-resolved) |
| D, the Windows installer | Done in the clean Windows 11 VM, its version-dependent checks too; B-154 fixed and verified there | [VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-d-the-version-dependent-installer-checks-2026-12-06-to-07) |
| E, the Ubuntu `.deb` | Built, tested, verified in the Ubuntu QA VM; the physical laptop is Part 3's by the 2026-12-06 decision | Sections E and K |
| F and the walkthrough 5.1 to 5.10 | Pass on every row, physical Pad 7, Phone (2a) and Fire TV, and emulators | [Section L](#l-part-2-qualification-2026-12-07) |
| G, the coverage map and tests | Done | Section K; [UI-COVERAGE-MAP.md](UI-COVERAGE-MAP.md) |
| H to R (the Phase Two mandate) | Done as sections D to K record; I1 and I2 now physical by hand; I3 (8BitDo) and P3's Big Picture and Steam Deck are Parts 3 and 4's | Sections K, L; [VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-the-developers-controller-check-and-the-closing-evidence-2026-12-07) |
| Hosted CI and Release on `3c4a875` | CI 47810455042 success (attempt 2; attempt 1 an infrastructure failure fetching a Gradle plugin), Release 47810455055 success | [VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-the-developers-controller-check-and-the-closing-evidence-2026-12-07) |

**Carried, not blocking Part 2:**
- [B-152](../../../BETA-BUG-TRACKER.md#b-152): open, low (Windows above 100 %: a window dragged below the minimum; pages scroll). Physical Windows is Part 4's.
- [B-149](../../../BETA-BUG-TRACKER.md#b-149): watched; not seen again in hosted CI on `a9c1f66`, `3112a87` or `3c4a875`.
- `PhaseOneWalkOnDeviceTest.theLibrarysSignNeverCoversALabelOrAField`: intermittent on the Phone (2a); failed once in a full run, passed twice alone, a third run alone hung and was stopped. A test-timing question with no product symptom seen; watched, re-run and recorded when it recurs. Also once each: `TelevisionOnDeviceTest.aFolderChosenByItsPath…` (phone), `afterATouchAControllerPlaysAFilmAndComesBackToIt` (tablet emulator).
- B-026's physical Windows check: Part 4's. [B-139](../../../BETA-BUG-TRACKER.md#b-139) and the physical `.deb`: Part 3's. No physical Linux qualification has happened yet.

**The fix-only freeze** now applies ([README.md](README.md#scope-lifecycle-and-the-fix-only-freeze)). Next: [Part 3, physical Linux](RC1-PART-3-LINUX-QUALIFICATION.md), with its [first session's plan](RC1-PART-3-LINUX-QUALIFICATION.md#14-the-first-session-a-three-hour-plan). The version stays `0.9.0-beta.3`; no candidate is cut or published.
