# RC 1 Part 2, Phase Two: result

**Verdict: Partially complete.** Sections E, J, K, L and O, H1 and I5, P1 and R are implemented and pass their automated tests; B-138, the regression K brought, is fixed; M's blank page (B-140) is fixed, its redesign not done. The playback report added to the phase (B-139) was investigated and not reproduced; it stays open. E is verified in the Ubuntu QA VM; its physical laptop check is outstanding. D, F, M2, N, P2, P3, Q, H2 to H4, the rest of I, the walkthrough and the application-wide coverage map were not done. The version is unchanged (`0.9.0-beta.3`); no tag, build for distribution or release was made. [PART-2.md](PART-2.md) is the plan; [PHASE-ONE-RESULT.md](PHASE-ONE-RESULT.md) is the phase before.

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
| Documentation | the commit that brings this report up to date |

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

No emulator, VM or container result here is a physical result.

## F. Documentation and tracker

[PART-2.md](PART-2.md), [DECISIONS.md](../../../decisions/DECISIONS.md), [PLAYBACK.md](../../../product/PLAYBACK.md) (section 20), [RELEASE.md](../../../release/RELEASE.md), [VERIFICATION.md](../../../verification/VERIFICATION.md), [CHANGELOG.md](../../../../CHANGELOG.md), [PLAYBACK-SYNC-INVESTIGATION.md](PLAYBACK-SYNC-INVESTIGATION.md) and the [tracker](../../../BETA-BUG-TRACKER.md) (B-136 to B-140; the next free ID is B-141). [ROADMAP.md](../../../ROADMAP.md) and `website/src/roadmap.js` are unchanged: R removed nothing.

## G. Not done

- **B-139:** the tester's playback report is not reproduced and its cause not confirmed; it stays open, treated as release-blocking until the tester's diagnostics log or a physical Linux run shows its scope. What would settle it: [the investigation, section 8](PLAYBACK-SYNC-INVESTIGATION.md#8-status).
- **E:** the physical Ubuntu 26.04 laptop check (mandatory; the VM does not replace it).

- **D:** Setup was not run: here it would change the development machine's installed Reflux, and Windows 11 Home has no Windows Sandbox. It needs a clean Windows machine or VM.
- **F and the walkthrough 5.1 to 5.10:** not walked.
- **G:** the application-wide coverage map was not written; the tests above extend Phase One's map.
- **H2 to H4:** the app-wide hover, focus and controller collision audit, per input and per scale.
- **I:** the Android controller audits and the Linux 8BitDo issue.
- **M2:** the grouped redesign of Downloads was not made (M1's blank page is fixed, B-140).
- **N:** the player's control layout for the seek bar.
- **P2, P3:** the minimized sidebar's polish; Steam shortcuts.
- **Q:** the keyboard's radius and the suggestion strip. The keyboard stays bottom-docked; OD-4, B2-013 and B2-014 remain open.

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
3. Section G of this report, in this order: M2, D (on a clean Windows machine), N, Q, H2 to H4, I, P2, P3; then F's walk and the application-wide coverage map.
4. On-device runs of J and K on an Android phone or tablet.
