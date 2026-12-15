# Run 3: implementation plan

**Written 2026-12-16.** How to build what [RUN-3-RESEARCH.md](RUN-3-RESEARCH.md) describes: workstreams with their files, order, tests and checks. Each workstream's detail is in its map under [run-3/](run-3/); line numbers there are from Run 2's close and must be checked against HEAD.

## Rules carried from Runs 1 and 2

- One coordinator reviews and merges. At most two implementers at once, each with one workstream, its files and its tests. No two implementers hold `AppState.kt`, `PlaybackSession.kt`, `RefluxApp.kt` or `HomeScreen.kt` at the same time.
- Each workstream works on its own branch from `feat/beta-4-foundations` and is merged by the coordinator after review.
- Tests in three tiers: the touched behaviour after each change, the touched modules after a merge, everything once at Run 3's closure.
- A criterion is met only with its evidence. Physical, emulator, VM and automated evidence are named as such (CLAUDE.md, "Testing environment").
- Nothing pushed, merged into a protected branch, tagged or published without the developer's approval.
- Work that waits for a decision ([research, section 8](RUN-3-RESEARCH.md#8-what-the-developer-has-to-decide)) does not start before it is answered.

## Workstreams, in order

| # | Workstream | Records | Main files | Waits for | Can run beside |
| --- | --- | --- | --- | --- | --- |
| P1 | Back, Escape and fullscreen | B-208, PLAY-16 (states) | `PlaybackSession.kt`, `AppState.kt` (`backRoute`) | nothing | H1, S1 |
| P2 | Volume without the controls, one indicator | B-207, PLAY-16 (indicator) | `PlaybackSession.kt`, `ChromeModel.kt`, `PlayerOverlay.kt` | P1 | H1, S1 |
| H1 | A curated Home | HOME-12 | `Home.kt`, `HomeRules.kt`, `HomeScreen.kt`, `HomeLayoutScreen.kt` | decisions 4, 5 | P1, P2 |
| H2 | Home's first frame | HOME-11-1 | `HomeScreen.kt`, `AppState.readState`; then `AndroidEnvironment.kt` (write-ahead logging) | H1 merged (same screen) | P1, P2 |
| S1 | Sounds: what remains of B-203, volume, preview | B-203, UX-29 S1, S2 | `SoundQueue.kt`, `DesktopSounds.kt`, `MenuSounds.kt`, `SettingsScreen.kt`, `AppState.kt` (sound region) | decision 7 | P1 or P2, not both in `AppState.kt` at once |
| V | System master volume | PLAY-17 | new core `SystemVolume.kt`, `Platform.kt`, `PlaybackSession.kt`, new desktop `WindowsEndpointVolume.kt`, `PulseSinkVolume.kt` | P2, decision 1 | H1, H2 |
| N | Integrated sidebar | UX-30 | `RefluxApp.kt` (`Chrome`, `chromeInsets`, `NavigationRail`), `Material.kt`, `HomeScreen.kt` hero, `DetailsScreen.kt` | decision 3; H1 and H2 merged | S1, V |
| H3 | Recommendations on the device, More Like This | HOME-10, B-216 | new `Taste.kt`, `HomeRules.kt`, `MoreLikeThis.kt` | H1 | P*, V |
| C | Run 2's open criteria | DOWN-05, DOWN-11-3, DOWN-12-2, PROF-07, PROF-08, PERS-01 | downloads and profiles files | nothing | anything not in their files |
| 5 | Phase 5 | BG-*, NOTIF-*, SEC-02 | [map](run-3/PHASES-5-AND-8.md) P5-A to P5-F | P5-A first | P5-C beside P5-D |
| 6 | Phase 6 | PLAY-*, SUB-*, PERS-04 | [map](run-3/PLAYER-AND-SOUNDS.md) parts C to E, P4 onward | P1, P2; D-26, D-27, D-38 | 5, 7 |
| 7 | Phase 7 | SEC-04, SRC-*, PERF-02, 03, PERS-03, 05, SEARCH-05, LINUX-01, NOTIF-08 | [map](run-3/PHASE-7.md) 7a to 7j | 7a first; decisions per record | 5 |
| 8 | Phase 8 | UPD-*, SEC-03, WIN-02 | [map](run-3/PHASES-5-AND-8.md) P8-A to P8-E | D-37 (P8-A), D-41 (P8-E) | 5, 7 |

**Where to stop.** P1, P2, H1, H2, S1, V and N are what the developer asked for in Runs 2 and 3, and they come first. Phases 5 to 8 follow in the order above. If time runs short, close Run 3 after the first workstreams finished and verified rather than leaving many half-built.

## Each workstream in brief

**P1: Back, Escape and fullscreen.** Make the presentation explicit (windowed, fullscreen, mini-player), so that Escape and F in fullscreen go back to the window and the mini-player opens only when asked. Reproduce F first with `KeyTrace` (`Main.kt`). Tests: `PresentationTest`, `PlayerM10Test`, `PlaybackSessionTest` and new ones for each row of B-208's table. Physical: a Windows keyboard (only when the desktop is free); Ubuntu VM.

**P2: Volume without the controls.** Add a volume path that does not call `touch()`, and one compact indicator in `ChromeModel` and `PlayerOverlay`, updated by repeated changes and hidden after a pause. Tests: `ChromeModelTest`, `PlaybackSessionTest.semanticActionsDriveTheEngine`, `PointerTest.theWheelIsTheVolumeAndADoubleClickIsFullscreen`, `PlayerChromeLayoutTest`, plus new ones for a change while the controls are hidden. Physical: a Windows keyboard and wheel; the Fire TV remote's volume key (what it shows today is not known from the code).

**H1: A curated Home.**
- Order the sections as the developer asked: Continue, Recently Added, Latest, recommendations, collections and genres, shows, films, Recently Watched last.
- Rename Ready to Watch to Highly Rated Unwatched, keeping its key `unwatched`.
- Set `GEM_RATING = 8.5`. Hidden Gems already hides below four works.
- Show fewer subtitles, as decided.
- Tests: `HomeSuggestionsTest` (the stored order), `SmartLibraryTest`, `HomeRowsChosenUiTest`, `HomeEntryMatrixTest`, `HomeFocusTest`, and renders at the six sizes.

**H2: Home's first frame.**
- First, mark when the kept read starts and gets its first row, to test the one-connection hypothesis.
- Then start Home's full read after the kept read.
- Write-ahead logging only if that is not enough, with tests of the backup copy and of an update from Beta 3.
- Physical: three cold starts each on the phone, the tablet and the Fire TV, with a library of the phone's size.

**S1: Sounds.** See [PLAYER-AND-SOUNDS.md](run-3/PLAYER-AND-SOUNDS.md), part B, steps S1 and S2: a menu sound volume and a preview, and what the timing tests do not cover. Physical: the Fire TV remote held for 10 s, listened to by the developer (B-203). The palette (S3, S4) needs the developer's ear and comes later.

**V: System master volume.** Behind the setting the developer decides on:
1. A core `SystemVolume` port with a fake, and the session's routing, with tests for setting, echo, mute, unavailability and a device change.
2. The Windows adapter, checked with a round trip within 1 % that restores the original level, never while the desktop is in use.
3. The Pulse adapter, checked in the Ubuntu VM and recorded as VM.
4. The setting and the docs.
5. A vertical slider, only if the developer wants it after P2.

Android and televisions are unchanged.

**N: Integrated sidebar.** Once the direction is chosen:
1. Tests that pin today's bounds (hero start, page start at rest, collapsed and expanded, TV rail overflow at 540 dp, no page movement when the TV rail opens).
2. Desktop: artwork pages start at the rail's edge.
3. A flat surface in place of the floating card.
4. Tablet.
5. Television, only after a Fire TV frame capture against the 44 ms baseline (B-200).

Keep `NavigationTest`, `SidebarCollapseTest`, `RailEntryTest`, `UtilityNavigationTest`, `DetailsArrivalFocusTest`, `ShellSurfaceTest` and `CollisionAuditTest` green.

**H3: Recommendations.** A pure `Taste`, tested with `TasteTest`, read by the genre rows, Because You Watched and the hero; nothing sent (a recording HTTP client). B-216's rule is revisited against it.

## Gates

- After each workstream: its targeted tests, the touched modules' tests, its entries in the tracker and the inventory, and its device checks or the reason they are owed.
- At Run 3's closure: the whole run once (`tools/fullrun.sh`), and RUN-3-CLOSURE.md in the form of [RUN-2-CLOSURE.md](RUN-2-CLOSURE.md).

## Effort, roughly

These are working sessions of implementation and review, not calendar time; they are estimates and nothing more:
- P1 and P2: 1 each.
- H1: 1.
- H2: 1, or 2 with write-ahead logging.
- S1: 1.
- V: 2 to 3.
- N: 2.
- H3: 2.
- Phases 5 to 8: several runs' worth; see the maps.
