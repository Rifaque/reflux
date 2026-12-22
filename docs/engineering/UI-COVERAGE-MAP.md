# RC 1: application-wide UI coverage map

[PART-2.md, section G](../history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life) asks for the coverage of every screen and state to be mapped before tests are added, and for the gaps it shows to be covered or dispositioned. Phase One mapped the screens it touched ([PHASE-ONE-RESULT.md, section 8](../history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life)). This is the application-wide map, made on `rc-1` on 2026-12-05.

**Automated coverage is not physical qualification.** Every count below is a test that runs in the JVM harness (`ui/src/jvmTest`, offscreen, simulated input), as an Android instrumented test (`android/app/src/androidTest`, run with `am instrument` on an emulator or a device), or as a desktop window test (`desktop/app/src/test`, `-Preflux.windowTests=true`). None of them stands for a walk on a physical device. The walk (section F) and its physical part are recorded separately ([below](#what-this-map-does-not-cover)).

## How the map was made

Each test class was read for the screens it reaches and the conditions it sets up. A class counts for a screen when it opens that screen: its destination, its model, or what only that screen shows. It counts for a column when it sets up that layout or input. The counts come from a script over the sources, and each zero was then checked by hand. A count of 1 or more means at least one test class reaches that screen under that condition; it does not mean every state of the screen is covered there. The script and its patterns are reproducible from this document's columns.

Layouts: phone (360 to 420 dp wide), tablet (the rail, 960 to 1280 dp), desktop (1440 × 900 and other windows), television (`television = true`). Inputs: controller (a gamepad's buttons), remote or D-pad (arrow keys and the remote's keys), pointer (hover, click), touch, keyboard (a physical keyboard: Tab, typing), screen reader (descriptions, states, actions, headings). States: loading, empty and error. Large text: a font scale above 1.

## The map

JVM UI test classes reaching each screen, and how many of them use each layout, input and state. Bold zeros are the gaps.

| Screen or surface | JVM UI | On-device (Android) | Desktop window | Phone | Tablet | Desktop | TV | Controller | Remote / D-pad | Pointer | Touch | Keyboard | Screen reader | Loading, empty, error | Large text |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Home | 65 | 5 | 18 | 20 | 29 | 59 | 38 | 35 | 22 | 30 | 27 | 12 | 41 | 58 | 6 |
| Movies | 24 | 3 | 2 | 9 | 13 | 23 | 11 | 14 | 8 | 12 | 9 | 3 | 17 | 23 | 3 |
| Shows | 14 | 2 | 0 | 5 | 6 | 12 | 5 | 9 | 3 | 7 | 5 | 2 | 11 | 13 | 1 |
| Search | 30 | 4 | 1 | 7 | 18 | 28 | 18 | 21 | 8 | 14 | 10 | 7 | 21 | 28 | 3 |
| Details: film | 32 | 3 | 12 | 14 | 13 | 28 | 20 | 11 | 14 | 12 | 17 | 2 | 22 | 30 | 3 |
| Details: show, season, episode | 17 | 9 | 4 | 7 | 4 | 11 | 8 | 6 | 6 | 4 | 10 | 1 | 9 | 16 | 1 |
| Quick View | 8 | 2 | 1 | 3 | 4 | 6 | 4 | 5 | 4 | 4 | 2 | 1 | 6 | 7 | 1 |
| Identify | 6 | 0 | 0 | 3 | 3 | 5 | 4 | 1 | 4 | 3 | 4 | 1 | 3 | 5 | 1 |
| Downloads, offline sheet | 14 | 1 | 2 | 7 | 6 | 11 | 11 | 6 | 8 | 5 | 9 | 2 | 8 | 13 | 3 |
| Sources, a source's library | 16 | 2 | 2 | 7 | 7 | 15 | 8 | 10 | 6 | 9 | 9 | 2 | 15 | 16 | 1 |
| Profiles, PIN pad | 19 | 3 | 0 | 6 | 13 | 18 | 13 | 13 | 8 | 6 | 9 | 6 | 13 | 19 | 3 |
| Settings | 16 | 1 | 1 | 7 | 9 | 16 | 10 | 7 | 7 | 5 | 11 | 2 | 12 | 15 | 1 |
| About | 6 | 0 | 1 | 3 | 2 | 6 | 4 | 2 | 2 | 3 | 5 | 2 | 5 | 6 | 1 |
| Player: full | 29 | 10 | 9 | 7 | 9 | 22 | 13 | 15 | 10 | 12 | 11 | 4 | 20 | 25 | 2 |
| Player: mini-player | 8 | 6 | 6 | 3 | 1 | 4 | 4 | 4 | 2 | 4 | 3 | 2 | 1 | 7 | 1 |
| First run | 11 | 0 | 2 | 5 | 5 | 11 | 6 | 5 | 5 | 5 | 6 | 2 | 11 | 11 | 1 |
| Reflux keyboard | 29 | 5 | 7 | 6 | 15 | 23 | 19 | 23 | 14 | 19 | 9 | 12 | 16 | 25 | 4 |

Counted on `36024ea`. The JVM harness has 94 UI test files (the focus audit's file holds two classes), the Android instrumented suite 31, and the desktop suite 42 (window, engine, reader and packaging tests).

## Gaps found, and what was done

| Gap the map showed | Disposition |
| --- | --- |
| Shows, Identify, Settings and About were never drawn at the largest text size; Sources and Profiles only partly | **Covered:** `AccessibilityTest.everyOtherPageSurvivesTheLargestTextSize` draws Shows, Identify, Sources, Profiles, Settings and About at a font scale of 2 on a phone (360 × 780) and at a desk (1440 × 900). It checks that no control reaches past the window, fails on text on Settings or About cut at its line limit, and saves each page to be looked at. Its renders showed Settings' rows cut short: [B-145](../BETA-BUG-TRACKER.md#b-145), fixed |
| Identify had no controller walk (only a remote's) | **Covered:** `CollisionAuditTest` walks Identify by controller at a desk, at the largest interface size, on a tablet and a phone, and by remote on a television |
| Hover, focus and controller collisions were tested for two components only (H1: Search's field buttons, the mini-player's dock) | **Focus covered:** `CollisionAuditTest` and `CollisionAuditDevicesTest` (H2 to H4) walk focus through Home, Movies, Shows, Search, both Details pages, Quick View, Identify, Sources, Profiles, Settings and the player, with every ring drawn in a probe colour, and fail on a ring over another control, a ring cut on one side, or focus under floating chrome. Layouts: desktop at 100 % and 150 %, tablet, phone, television. What they found is [B-144](../BETA-BUG-TRACKER.md#b-144), fixed. **Hover not audited app-wide:** a pointer lights a control with its fill and lift, no ring; hover is covered where H1 found it mattered (Search's field buttons, the dock) and by `PointerTest` |
| Steam's row in Settings | **Covered:** `SteamSettingsTest` (P3) |
| The minimized sidebar's names under a pointer | **Covered:** `SidebarCollapseTest.aShrunkSidebarsIconSaysWhatItIsBesideIt` (P2) |
| The player bar's timeline at every window size | **Covered:** `PlayerChromeLayoutTest.theTimelineKeepsRealWidthAtEverySizeAndNextEpisodeTakesNoneOfIt` (N) |
| The keyboard's suggestion strip with long suggestions | **Covered:** `AdaptiveKeyboardTest.longSuggestionsStayWholeAndTheLitOneIsBroughtIntoSight`, `KeyboardRendersTest.suggestionsOnAPhone` (Q) |
| Downloads grouped by show | **Covered:** `DownloadsUiTest.aShowsEpisodesAreGatheredUnderTheShowAndAFilmStandsAlone` (M2) |
| Screen entry time on a large library | **Covered (opt-in):** `ScreenEntryPerformanceTest` (`-Preflux.perf=true`), [PERFORMANCE-AUDIT.md](PERFORMANCE-AUDIT.md) |
| Mini-player with a screen reader (1 class) | **Dispositioned:** the dock's buttons are named and stated in `MiniPlayerTest` and `InteractionCollisionTest`; its Close's held B is `HintsTest`. No gap in what a screen reader is told was found. A TalkBack walk is physical (V1.0 criterion 12) |
| Tablet and phone player chrome with a controller | **Dispositioned:** walked by `CollisionAuditTest` on the tablet and phone layouts; the Android controller audits on an emulator or a device (I1, I2) were not run (no device attached) |
| On-device: Identify, About, First run have no Android instrumented test | **Dispositioned:** the shared UI is the JVM harness's, which covers them on the phone and tablet layouts; what only a device shows (system bars, rotation, IME) is the walk's |

## What this map does not cover

- **Physical qualification.** Section F's walk on every form factor and input with physical devices was not done: no Android phone or tablet, Fire TV or physical controller was attached to this environment, and nobody is asked to test by hand (DECISIONS.md, 2026-12-04). What only a device can show is listed in [RC1-REHEARSAL.md](../history/RC1-REHEARSAL.md#the-bug-audit) and in V1.0's criteria 7 and 12.
- **Emulator runs of the instrumented suite** on this commit: not run in this pass.
- **What a picture looks like.** The harness renders the interface but not the video; the player's picture and subtitles over it are the window tests' and the devices'.
