# Run 1: closure of Phases 0, 1 and 2

**Closed 2026-12-15, branch `feat/beta-4-foundations`.** This is the record of the first run of [Stage 2](README.md): what was built, what shows that it works, and what is still owed. It is not a qualification of Beta 4; that is [Stage 3](../stage-3/README.md).

**Result: Run 1 is closed.** Its engineering is done: the code of Phases 0, 1 and 2 is written, merged on the feature branch and tested, and the whole test run of its last commit has no failure left that is a fault of Reflux. What it still owes is verification that needs a push, a signed build or a device, listed in [section H](#h-what-remains) and carried into Run 2. No phase meets its whole gate in [COMPLETION-CRITERIA.md](COMPLETION-CRITERIA.md#a-phase), because each gate also asks for CI and those checks; nothing here says they passed.

## A. Summary

| | Records | With every criterion met | Criteria met | Partly | Open |
| --- | --- | --- | --- | --- | --- |
| Phase 0: Foundations | 14 | 9 | 20 | 5 | 1 |
| Phase 1: Library, sources and speed | 20 | 19 | 71 | 1 | 0 |
| Phase 2: Interface and settings | 27 | 23 | 44 | 4 | 0 |
| Together | 61 | 51 | 135 | 10 | 1 |

"Met" means that an automated test, an emulator, a test server or a document shows it, as the [criteria](#criteria) say. It is not a statement about a physical device. **By the programme's own rule no record is finished yet,** since each also needs CI on its commit.

What a person gets from it, once it is released: Movies, Shows and every source, library and folder sorted, filtered and pinned; pages that come back as they were left; one source that hangs no longer holds up the others; a copy of the library before its format changes; a phone's Search with results above the keyboard; Settings that can be searched; one set of movements, controls and messages.

## B. The phases against their gates

| Phase | State | What its gate still lacks |
| --- | --- | --- |
| 0 | Engineering done; verification owed | Starts without a network and just after waking (PERF-04); two profiles walked on a phone, a tablet and the desktop (PROF-09); a candidate built from `beta-4` and an installed Beta 3 updated on Windows and Android (UPD-12); CI (QA-01) |
| 1 | Engineering done; verification owed | CI. All its records but HOME-07 meet every criterion |
| 2 | Engineering done; verification owed | The Fire TV Stick's frames, improved and still slow (UX-24, B-200); the rest of the component gallery (UX-16) and of the table of states (UX-19); typographic rules that were read and not measured (UX-17); CI |

## C. What was built

- **The library.** Schema 9: every library a work is in, the source's own date, folders as places, pins for each profile. One model of sorting and filtering that each profile keeps for each page.
- **Safety.** A whole, checked copy before a change of format, kept twice, with a return to it when the change fails; refused when there is too little room. Every table says whose it is, and a test fails on one that does not.
- **Sources.** Read side by side, each with its own limit; away after two misses; one sign for a refresh and its result in words.
- **Android's start.** The library and the sign-ins are opened off the thread that draws.
- **The interface.** `Motion` as the only place for timings; controls with one press, one set of marks, changing icons, steppers, undo; errors at the field; whole portraits; lists on one even background (D-51) with the neutral greys kept (D-11); a phone's own sheets, search and three posters across.
- **Release line.** `release.yml` builds candidates from `beta-4` and refuses a release candidate's version there. The source declares `0.9.0-beta.4` (D-55).

Faults found on the way are in the [tracker](../../../BETA-BUG-TRACKER.md#beta-4-planning-findings-2026-12-13), B-175 to B-200.

## D. Test evidence

On Windows 11 with the JVM unless another place is named. The code of every result in this table is commit `96faceca`.

| Check | Result |
| --- | --- |
| The interface tests, in four parts, all on `96faceca` | PASS: 869 run, 0 failed, 3 skipped (two measurements and the website's pictures, which run when asked for) |
| `./gradlew check -x :ui:jvmTest --rerun-tasks --continue` on `96faceca` | 1,387 run: core 407, library 369, design 45, sources 139, desktop app 185, desktop engine 85, Android 63, mpv 64, CLI 7, Trakt 23. 2 failures, both settled below; 52 skipped |
| Together | 2,256 tests; 2,254 passed or skipped, 2 failed |
| Failure 1: detekt, `SourceRegistry.retry` swallowed its exception (it came with B-196's fix) | Fixed in `669f0ebf`: it reports the kind of source and of error, as `load` does. detekt and `SourceRegistryTest` pass |
| Failure 2: `DesktopOfflineTest.aSeasonIsKeptInTheDataDirectoryAndPlaysFromThereAfterTheNextLaunch` | The environment, not the code: the test read the free space of the machine's own disk, and a disk more than 95 % full leaves no room above the 5 % reserve, so the planner rightly planned nothing. Fixed in `4607a642` with a disk of the test's own; it passes, 1 of 1 |
| What is skipped | Tests that open windows (not asked for), need Linux, or need a Plex, SMB or second Jellyfin account. They are not counted as passed |
| The whole run was not repeated after the two fixes | Each fix ran with its own tests; the whole run is repeated at Run 2's closure |

Earlier results, each with its commit, are in [VERIFICATION.md](../../../verification/VERIFICATION.md). The emulator's tests ran on earlier commits (`42f0534` and before) and were not repeated.

**Devices.** Sessions on the Nothing Phone (2a), the Xiaomi Pad 7 and the Fire TV Stick 4K Plus took place on 2026-12-13 and 14 with the application's code of `bf90286`, which is the code tested above: [their results](../../../verification/VERIFICATION.md#device-sessions-of-beta-4-run-1-2026-12-13-and-14). No page was walked on a Google TV emulator. Renders at the six review sizes (D-56) show layouts. They do not prove that a device works.

## E. Performance

| | Before (`b92d49e`) | After |
| --- | --- | --- |
| Start to Home's content, Nothing Phone (2a), physical, median / 90th percentile | 5,726 / 6,765 ms | 986 / 1,228 ms |
| Search to its suggestions, the same phone, small library, median | 84 ms | 0 ms |
| **The usual frame while pages change, Fire TV Stick**, physical | 25 to 26 ms | **32 to 34 ms: slower** (B-200) |
| Movies, 11,000 files | 24 ms | 23 ms |
| Shows | 89 ms | 77 ms |
| A structured search | 93 ms | 24 ms |
| **Recently Added** | 22 ms | **35 ms: slower**, because each work now has its own date |

The library's readings are medians on the development computer. **Recently Added's slower reading is accepted** (D-57, 2026-12-15): each work keeps its own date, and a study of making it faster found nothing worth its change. The phone and the tablet change pages as smoothly as before. No target was set (D-39 is open).

**Windows** (physical, 2026-12-14, ten starts each, timed until the window is seen): published Beta 3 2,154 ms in the median, Beta 4 2,141 ms; the largest phase is the window's creation. The reported 7 to 10 s were not reproduced. **B-200** (Fire TV Stick, physical): the full-screen gradients were found and drawn in one pass; opening the sidebar went from 105 to 44 ms a frame. Improved, not smooth, and not resolved.

## F. Migration and recovery

- A library written by the published Beta 3 is in the repository. It migrates with every row, for each profile (`Beta3MigrationTest`).
- A process ended in the middle, a failure at each step, a damaged copy and too little room all leave the library as it was (`LibraryBackupTest`; on the phone emulator `LibraryBackupOnDeviceTest`).
- An older Reflux refuses the newer library and names the copy.
- On the Xiaomi Pad 7 and the Fire TV Stick Beta 3's debug build was updated with the library it had: profiles, works, watch history and settings are the same before, in the copy and after.
- **In the Linux VM** (2026-12-14): the published Beta 3's library was opened by Beta 4 whole, and the published Beta 3 opened the copy with everything in it. On Windows a library of Beta 3's format was brought to Beta 4 whole; it was the invented library, not one made by an installed Beta 3.
- **Not shown:** an installed published Beta 3 updated on Windows, and on Android. Both belong before anybody receives a build.

## G. Decisions

Taken on 2026-12-13: D-11, D-22, D-23, D-32, D-40, D-51, D-53, D-55, D-56; on 2026-12-15: D-57, Recently Added's slower reading accepted ([DECISIONS.md](../stage-1/DECISIONS.md)). Nineteen are pending. **Run 2 needs these first:** D-24 (smart collections), D-25 (the page of Downloads), D-35 (guests and the shared device), D-54 (automatic downloads). D-39 (targets) waits for PERF-01's measurements.

## H. What remains

Run 1's engineering is finished; these are verifications it owes, carried into Run 2 ([execution state](OVERNIGHT-EXECUTION-STATE.md)) and done no later than Stage 3. None is claimed as passed.

**Needs a push or a signed build:** CI for every record and the fixture's migration in CI (QA-01); a signed candidate built from `beta-4` (UPD-12).

**Needs a device:**

1. An installed published Beta 3 updated to Beta 4 on Windows, and on Android, with its library kept (UPD-12).
2. The phone and the tablet: starts without a network and just after waking (PERF-04); the two-profile walk (PROF-09), also on the desktop.
3. The Fire TV Stick: B-200 is improved, not resolved; a whole walk by remote.
4. Windows: a start just after the computer was switched on; the arrow keys with a game in front (WIN-01).

**At the desk, left open:** UX-15 (German texts and 200 % text), UX-16, UX-17, UX-19, UX-22 and HOME-07-3. B-193 retries the library's opening; its cause is not proven. B-196 is fixed with tests.

**Small things seen and not changed:** on a phone held sideways the offline sheet hangs from the top right and does not rise from the bottom; buttons in one column can have words of two sizes, because the size grows only where it fits (D-40); on a television About's focus ring is close to its text.

## I. Git

| | |
| --- | --- |
| Branch | `feat/beta-4-foundations`, from `beta-4`. Local only |
| Code as tested | `96faceca`, with the two fixes `669f0ebf` and `4607a642` after it |
| Merged into `beta-4` or `main` | No |
| Tags, releases, deployments, store changes | None |

## J. Handover to Run 2

Run 2 (Phases 3 and 4) began on 2026-12-14 and goes on with the obligations of section H carried into it; its state is in [OVERNIGHT-EXECUTION-STATE.md](OVERNIGHT-EXECUTION-STATE.md).

- **Ready to build on:** works in several libraries and their dates (HOME-02, LIB-08), the view model (LIB-10), kept pages (HOME-01 to 08), undo, sheets and motion for every new page, the isolation test for every new query and table.
- **Rules that tests now enforce:** no timing outside `Motion`; no icon swapped without `IconSwap`; every table says whose it is; every query is bound to the active profile; every control on a phone has room and 48 dp.
- **Merging into `beta-4`** waits for CI and the developer's approval.

## Criteria

A: automated. E: emulator. L: test server. P: physical device. D: document.

### Phase 0: Foundations

<a id="linux-02"></a>
**[LINUX-02](../stage-1/FEATURE-INVENTORY.md#linux-02-flatpak-evaluation) Flatpak evaluation.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-LINUX-02-1 | Met | D: [LINUX-PACKAGES.md](../../../release/LINUX-PACKAGES.md) |

<a id="perf-01"></a>
**[PERF-01](../stage-1/FEATURE-INVENTORY.md#perf-01-measure-the-windows-start) Measure the Windows start.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-PERF-01-1 | Met | P: [ten starts each of the published Beta 3 and Beta 4](../../../verification/VERIFICATION.md#checks-of-2026-12-14-the-night-after-run-1s-first-closure) on the Windows 11 development machine, timed until the window is seen; the largest phase is the window's own creation, 1,552 ms of a median 2,641 to Home shown |
| AC-PERF-01-2 | Met | P: not reproduced: Beta 4 2,141 ms and Beta 3 2,154 ms in the median. Conditions: files in the system's cache after the first start, a small library, no server away for long; a start just after the computer was switched on was not tried |

<a id="perf-04"></a>
**[PERF-04](../stage-1/FEATURE-INVENTORY.md#perf-04-measure-androids-start-and-home) Measure Android's start and Home.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-PERF-04-1 | **Partly** | P: [every step](../../../verification/VERIFICATION.md#device-sessions-of-beta-4-run-1-2026-12-13-and-14) of ten cold starts on the Nothing Phone (2a), the Xiaomi Pad 7 and the Fire TV Stick. Warm starts on the phone only; none without a network or just after waking |
| AC-PERF-04-2 | Met | P: the slow start and the late Search were reproduced on the phone with the code before. The slow start of the tablet was not reproduced: ten starts with a library of 21 works, before and after |
| AC-PERF-04-3 | Met | A: `StartTraceTest`; P: read on the three devices |

<a id="prof-09"></a>
**[PROF-09](../stage-1/FEATURE-INVENTORY.md#prof-09-isolation-between-profiles-proven) Isolation between profiles, proven.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-PROF-09-1 | Met | A: `ProfileIsolationTest.everyTableSaysWhoseItIs`, `aTableThatSaysNothingIsSeen` |
| AC-PROF-09-2 | **Partly** | A: `ProfileWalkTest`, all pages at four sizes; it found B-197. P: [walked on the Fire TV Stick](../../../verification/VERIFICATION.md#checks-of-2026-12-14-the-night-after-run-1s-first-closure), nothing of the other profile seen. Not walked on a phone, a tablet or the desktop |

<a id="qa-01"></a>
**[QA-01](../stage-1/FEATURE-INVENTORY.md#qa-01-a-populated-beta-3-library-as-a-fixture) A populated Beta 3 library as a fixture.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-QA-01-1 | **Partly** | A: `Beta3MigrationTest` on Windows 11. It has not run in CI, because nothing is pushed |

<a id="qa-02"></a>
**[QA-02](../stage-1/FEATURE-INVENTORY.md#qa-02-nothing-that-worked-stops-working) Nothing that worked stops working.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-QA-02-1 | Met | D: [VERIFICATION.md](../../../verification/VERIFICATION.md) |
| AC-QA-02-2 | Met | Tests whose wording or place changed on purpose were brought up to date; none was loosened to pass or left out |

<a id="qa-05"></a>
**[QA-05](../stage-1/FEATURE-INVENTORY.md#qa-05-sessions-on-the-phone-and-the-tablet) Sessions on the phone and the tablet.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-QA-05-1 | Met | P: [the sessions of 2026-12-13 and 14](../../../verification/VERIFICATION.md#device-sessions-of-beta-4-run-1-2026-12-13-and-14) |
| AC-QA-05-2 | Met | D: section D below |

<a id="sec-01"></a>
**[SEC-01](../stage-1/FEATURE-INVENTORY.md#sec-01-credentials-of-every-new-source) Credentials of every new source.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-SEC-01-1 | Met | A: `SecretsLeaveNoTraceTest`, `RedactionTest` |

<a id="src-09"></a>
**[SRC-09](../stage-1/FEATURE-INVENTORY.md#src-09-casting-reassessment) Casting reassessment.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-SRC-09-1 | Met | D: D-32, casting is not built |

<a id="upd-09"></a>
**[UPD-09](../stage-1/FEATURE-INVENTORY.md#upd-09-recovery-backup-before-the-library-changes) Recovery: backup before the library changes.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UPD-09-1 | Met | A: `LibraryBackupTest.aProcessThatEndsInTheMiddleLeavesWhatThereWas`, `aChangeThatFailsAtAnyStepLeavesWhatThereWas`; E, P: `LibraryBackupOnDeviceTest` |
| AC-UPD-09-2 | Met | VM: [the copy opened by the published Beta 3](../../../verification/VERIFICATION.md#checks-of-2026-12-14-the-night-after-run-1s-first-closure) in the Linux VM, with everything in it; not tried on Windows or Android |
| AC-UPD-09-3 | Met | A: `withTooLittleRoomNothingStartsAndWhatIsNeededIsSaid` |
| AC-UPD-09-4 | Met | A: `aDamagedCopyStopsTheChangeBeforeItBegins` |

<a id="upd-12"></a>
**[UPD-12](../stage-1/FEATURE-INVENTORY.md#upd-12-a-release-line-for-beta-4) A release line for Beta 4.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-UPD-12-1 | **Open** | The workflow is ready and its tests pass. No candidate was run: nothing is pushed |
| AC-UPD-12-2 | **Partly** | The number is above Beta 3's (A). VM: [the published Beta 3's library opened by Beta 4](../../../verification/VERIFICATION.md#checks-of-2026-12-14-the-night-after-run-1s-first-closure) in the Linux VM, whole. P: Beta 3's debug build updated on the Xiaomi Pad 7 and the Fire TV Stick. Not tried: an installed published Beta 3 updated on Windows or on Android |
| AC-UPD-12-3 | Met | A: `tools/release/test_release_workflow.py` |

<a id="ux-22"></a>
**[UX-22](../stage-1/FEATURE-INVENTORY.md#ux-22-principles-as-a-check-not-a-poster) Principles as a check, not a poster.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-UX-22-1 | **Partly** | D: [REVIEW-SHEET.md](REVIEW-SHEET.md) has sheets for Settings and Search on a phone. The other changed pages have pictures and no sheet |

<a id="web-14"></a>
**[WEB-14](../stage-1/FEATURE-INVENTORY.md#web-14-the-public-roadmap) The public roadmap.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-WEB-14-1 | Met | A: the website's tests and its link check |

<a id="win-01"></a>
**[WIN-01](../stage-1/FEATURE-INVENTORY.md#win-01-arrow-keys-that-stop-seeking-during-playback) Arrow keys that stop seeking during playback.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-WIN-01-1 | Met | A: `PlayerM10Test.afterALostReleaseTheNextPressIsTenSeconds`, seen failing first |
| AC-WIN-01-2 | Met | D: B-192. The change of windows itself was not tried |

### Phase 1: Library, sources and speed

<a id="home-07"></a>
**[HOME-07](../stage-1/FEATURE-INVENTORY.md#home-07-home-stays-where-it-was) Home stays where it was.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-HOME-07-1 | Met | A: `KeptPageUiTest.comingBackShowsThePageInItsFirstFrame` |
| AC-HOME-07-2 | Met | A: `HomeFocusTest`, `HomeEntryMatrixTest` |
| AC-HOME-07-3 | **Partly** | A: the new work is there. That the other rows do not draw their pictures again was not measured |
| AC-HOME-07-4 | Met | A: `noWorkIsThereTwiceAfterAHundredChanges` |
| AC-HOME-07-5 | Met | A: `aThousandChangesAreReadOneAtATimeAndTheLastIsShown` |
| AC-HOME-07-6 | Met | A: `anotherProfileNeverSeesTheKeptPages` |

<a id="lib-01"></a>
**[LIB-01](../stage-1/FEATURE-INVENTORY.md#lib-01-multi-library-membership) Multi-library membership.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-LIB-01-1 | Met | A: `LibraryFactsTest.aFilmInTwoLibrariesIsOnBothPagesAndOnceInMovies` |
| AC-LIB-01-2 | Met | A: `Beta3MigrationTest` |
| AC-LIB-01-3 | Met | A: `aLibraryItLeavesLosesItWithTheNextReadOnly` |

<a id="lib-02"></a>
**[LIB-02](../stage-1/FEATURE-INVENTORY.md#lib-02-server-libraries-in-the-main-navigation) Server libraries in the main navigation.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-LIB-02-1 | Met | A: `PinsUiTest.aLibraryIsPinnedFromItsSourcesListAndOpensInOneActionFromAnywhere`, `aRemoteReachesEveryPinAndEverythingBelowThem` |
| AC-LIB-02-2 | Met | A: the same test, from Sources |

<a id="lib-03"></a>
**[LIB-03](../stage-1/FEATURE-INVENTORY.md#lib-03-sort-movies) Sort Movies.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-LIB-03-1 | Met | A: `LibraryFactsTest.everyOrderPutsWhatHasNoValueLastBothWays` |
| AC-LIB-03-2 | Met | A: `anOrderNothingAnswersToIsNotOfferedAndTheStoredOneFallsBackToTitle` |
| AC-LIB-03-3 | Met | A: measured on 11,000 files, 68 / 72 ms |

<a id="lib-04"></a>
**[LIB-04](../stage-1/FEATURE-INVENTORY.md#lib-04-sort-shows) Sort Shows.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-LIB-04-1 | Met | A: `aShowIsAsNewAsItsNewestEpisodeAndAsRecentAsTheLastOnePlayedByThisProfile` |
| AC-LIB-04-2 | Met | A: the same test |

<a id="lib-05"></a>
**[LIB-05](../stage-1/FEATURE-INVENTORY.md#lib-05-filter-movies) Filter Movies.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-LIB-05-1 | Met | A: `everyChoiceOfferedIsAnsweredByTheScope` |
| AC-LIB-05-2 | Met | A: `whatHasNotBeenLookedIntoIsCounted` |
| AC-LIB-05-3 | Met | A: `aGenreOnlyTheServerKnowsIsFoundInSearchAndOfferedAsAFilter` |

<a id="lib-06"></a>
**[LIB-06](../stage-1/FEATURE-INVENTORY.md#lib-06-filter-shows) Filter Shows.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-LIB-06-1 | Met | A: `aShowIsWatchedThroughItsEpisodesAndANewOneMakesItStartedAgain` |
| AC-LIB-06-2 | Met | A: `aShowWithOneEpisodeIn4KHasIt` |

<a id="lib-07"></a>
**[LIB-07](../stage-1/FEATURE-INVENTORY.md#lib-07-combined-filters-clearing-and-persistence) Combined filters, clearing and persistence.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-LIB-07-1 | Met | A: `kindsOfFilterNarrowAndChoicesOfOneKindWiden` |
| AC-LIB-07-2 | Met | A: `LibraryPagesUiTest.clearingBringsEverythingBackAndFocusStaysOnThePage` |
| AC-LIB-07-3 | Met | A: `aViewIsItsProfilesOwnAndSurvivesARestart` |
| AC-LIB-07-4 | Met | A: `aViewComesBackAsItWasAndAnUnknownFieldIsPassedOver` |

<a id="lib-11"></a>
**[LIB-11](../stage-1/FEATURE-INVENTORY.md#lib-11-truthful-library-facts) Truthful library facts.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-LIB-11-1 | Met | A: `aGenreOnlyTheServerKnowsIsFoundInSearchAndOfferedAsAFilter` |
| AC-LIB-11-2 | Met | A: `LibraryPagesUiTest.aStartedShowSaysHowManyEpisodesAreWatched` |
| AC-LIB-11-3 | Met | A: `aServersItemKeepsTheServersDateWheneverItIsRead`, `aFolderHasEachFilesEarliestTimeAndWhatHasNoneIsOrderedByWhenItWasSeen` |
| AC-LIB-11-4 | Met | A: `Beta3MigrationTest.recentlyAddedIsInTheServersOrderWithoutAskingIt` |

<a id="lib-12"></a>
**[LIB-12](../stage-1/FEATURE-INVENTORY.md#lib-12-films-and-shows-in-untidy-folders) Films and shows in untidy folders.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-LIB-12-1 | Met | A: `UntidyCollectionTest` |
| AC-LIB-12-2 | Met | A: `PinsAndFoldersTest.whatAReadingLeftOutIsWhatItCountedAndGoesWhenThereIsNone` |
| AC-LIB-12-3 | Met | A: `LibraryPagesUiTest.aFileRefluxCannotPlaceIsListedPlayableAndOfferedToIdentify` |
| AC-LIB-12-4 | Met | A: `JellyfinLibrariesTest.homeVideosAndMusicVideosAreReadAsMixedLibraries` |

<a id="perf-05"></a>
**[PERF-05](../stage-1/FEATURE-INVENTORY.md#perf-05-a-start-that-shows-the-library-first) A start that shows the library first.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-PERF-05-1 | Met | A: `StartupAvailabilityTest`, `RefreshSignsUiTest.aServerNotHeardOfYetIsBeingCheckedAndTheLibraryIsThere` |
| AC-PERF-05-2 | Met | A: `LibraryPipelineTest.aSourceThatNeverAnswersDelaysNoOther` |
| AC-PERF-05-3 | Met | A: `aServerIsAwayAfterASecondMissAndAFolderAtOnce` |
| AC-PERF-05-4 | Met | E: `StartThreadOnDeviceTest` |
| AC-PERF-05-5 | Met | A: `RefreshSignsUiTest.aRefreshThatReachesNobodySaysSoOnce` |

<a id="search-01"></a>
**[SEARCH-01](../stage-1/FEATURE-INVENTORY.md#search-01-search-ready-at-once) Search ready at once.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-SEARCH-01-1 | Met | P: on the phone each visit waited for the suggestions, 84 ms in the median, 187 ms at most; now 0 ms, the first visit after a start 115 ms with a large library whose server was away |
| AC-SEARCH-01-2 | Met | A: `KeptPageUiTest.searchOffersWhatItKnowsAtOnce` |
| AC-SEARCH-01-3 | Met | A: `everyCountIsWhatChoosingItFindsAndNoSuggestionFindsNothing` |
| AC-SEARCH-01-4 | Met | A: `aPageIsRenewedNoMoreOftenThanItSays` |

<a id="src-01"></a>
**[SRC-01](../stage-1/FEATURE-INVENTORY.md#src-01-pin-sources-and-libraries-to-the-sidebar) Pin sources and libraries to the sidebar.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-SRC-01-1 | Met | A: `PinsUiTest`. Touch and pointer are simulated |
| AC-SRC-01-2 | Met | A: `PinsAndFoldersTest.pinsAreTheirProfilesOwnAndGoWithTheirSource` |
| AC-SRC-01-3 | Met | A: `aShortWindowScrollsToEveryPinAndAPhoneHasThemAcrossTheTop` |
| AC-SRC-01-4 | Met | A: `aLibraryIsPinnedFromItsSourcesListAndOpensInOneActionFromAnywhere` |
| AC-SRC-01-5 | Met | A: `everyLibraryOfAServerIsAPinOfItsOwnInTheOrderTheyWereMade` |
| AC-SRC-01-6 | Met | A: `aPinOfAKindThisVersionDoesNotKnowIsNotShownAndIsKeptInItsPlace` |

<a id="src-02"></a>
**[SRC-02](../stage-1/FEATURE-INVENTORY.md#src-02-pinned-page-for-films-only) Pinned page for films only.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-SRC-02-1 | Met | A: `LibraryPagesUiTest`, `LibraryFactsTest` |
| AC-SRC-02-2 | Met | A: `aSearchInThePageFindsNothingFromOutsideIt` |
| AC-SRC-02-3 | Met | A: `everyStateOfASourcesPageHasItsWordsAndItsAction` |

<a id="src-03"></a>
**[SRC-03](../stage-1/FEATURE-INVENTORY.md#src-03-pinned-page-for-shows-only) Pinned page for shows only.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-SRC-03-1 | Met | A: `LibraryPagesUiTest`, `LibraryFactsTest` |
| AC-SRC-03-2 | Met | A: `PinsUiTest.aSourcesPageOfAShowNamesTheEpisodesThatAreElsewhere` |

<a id="src-04"></a>
**[SRC-04](../stage-1/FEATURE-INVENTORY.md#src-04-pinned-page-with-films-and-shows) Pinned page with films and shows.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-SRC-04-1 | Met | A: `LibraryPagesUiTest.aPageOfBothTellsFilmsFromSeriesAndOffersEither` |
| AC-SRC-04-2 | Met | A: the same test |
| AC-SRC-04-3 | Met | A: `LibraryFactsTest.aPageOfBothIsOneListByTitleAndCanBeOnlyFilmsOrOnlyShows` |
| AC-SRC-04-4 | Met | A: the same test |

<a id="src-11"></a>
**[SRC-11](../stage-1/FEATURE-INVENTORY.md#src-11-folders-as-pages-and-pins) Folders as pages and pins.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-SRC-11-1 | Met | A: `PinsAndFoldersTest.aFolderIsWhatIsInItAndBelowAndNothingOfItsNeighbour` |
| AC-SRC-11-2 | Met | A: `aPinnedFolderThatIsGoneSaysSo` |
| AC-SRC-11-3 | Met | A: `aFolderOfSeasonsHoldsShowsOneOfFilmsFilmsAndAMixedOneBoth` |

<a id="src-12"></a>
**[SRC-12](../stage-1/FEATURE-INVENTORY.md#src-12-source-library-folder-and-collection-told-apart) Source, library, folder and collection told apart.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-SRC-12-1 | Met | A: `PinsUiTest.twoPinsOfOneNameShowTheirSourcesAndSayTheirKind` |
| AC-SRC-12-2 | Met | A: `aPinWhoseLibraryIsGoneSaysSoAndNeverShowsTheWholeSource` |
| AC-SRC-12-3 | Met | By reading the help page beside the interface |

<a id="ux-23"></a>
**[UX-23](../stage-1/FEATURE-INVENTORY.md#ux-23-one-language-for-loading) One language for loading.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-23-1 | Met | A: `RefreshSignsUiTest` |
| AC-UX-23-2 | Met | A: `aPullHasOneSignAndEndsWithItsResult` |
| AC-UX-23-3 | Met | A: `onlyReadingFilesHasTheMark` |
| AC-UX-23-4 | Met | A: `aFailureNamesTheSourceAndTryAgainSaysWhatCameOfIt` |
| AC-UX-23-5 | Met | A: `everyStateHasItsWords` |

<a id="ux-26"></a>
**[UX-26](../stage-1/FEATURE-INVENTORY.md#ux-26-sorting-and-filtering-for-each-kind-of-screen) Sorting and filtering for each kind of screen.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-26-1 | Met | A: `LibraryPagesUiTest.theSameThreeChoicesGiveTheSameViewInEveryForm` |
| AC-UX-26-2 | Met | A: the same test, and pictures |
| AC-UX-26-3 | Met | A: `aFilterIsSixPressesOfARemoteFromTheFirstRow` |
| AC-UX-26-4 | Met | A: `theSameThreeChoicesGiveTheSameViewInEveryForm` |

### Phase 2: Interface and settings

<a id="detail-03"></a>
**[DETAIL-03](../stage-1/FEATURE-INVENTORY.md#detail-03-faces-that-fit) Faces that fit.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-DETAIL-03-1 | Met | A: `PortraitTest.everyShapeKeepsTheUpperMiddleAndAPosterIsUncut` |
| AC-DETAIL-03-2 | Met | A: `PortraitTest` |

<a id="pers-06"></a>
**[PERS-06](../stage-1/FEATURE-INVENTORY.md#pers-06-settings-structure-and-search) Settings: structure and search.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-PERS-06-1 | Met | A: `SettingsTest.everySettingHasItsPlaceAndItsNameFindsItFirst` |
| AC-PERS-06-2 | Met | A: the same test |
| AC-PERS-06-3 | Met | A: `aRemoteReachesEveryRow` |

<a id="search-03"></a>
**[SEARCH-03](../stage-1/FEATURE-INVENTORY.md#search-03-the-search-field-stays-in-reach) The search field stays in reach.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-SEARCH-03-1 | Met | A: `PhoneSearchTest.theFieldStaysInReachAndAScrollPutsTheKeyboardAway` |
| AC-SEARCH-03-2 | Met | A: the same test; E: `PhoneSearchOnDeviceTest` |
| AC-SEARCH-03-3 | Met | A: `SearchDesignTest.downFromTheFieldIsTheFirstResultByKeyboardAndController` |

<a id="search-06"></a>
**[SEARCH-06](../stage-1/FEATURE-INVENTORY.md#search-06-search-on-a-phone) Search on a phone.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-SEARCH-06-1 | Met | A: `threeResultsAreInSightWhileTypingWithTheMiniPlayerOpen`; P: five in sight, on a wider phone |
| AC-SEARCH-06-2 | Met | A: `backClearsTheSearchAndThenLeaves` |
| AC-SEARCH-06-3 | Met | P: `PhoneSearchOnDeviceTest` on the Nothing Phone (2a): none of the film over the page while typing, five results in sight |

<a id="ux-01"></a>
**[UX-01](../stage-1/FEATURE-INVENTORY.md#ux-01-sidebar-that-collapses-as-one-movement) Sidebar that collapses as one movement.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-01-1 | Met | A: `SidebarCollapseTest.iconsStayOnOneLineWhileTheEdgePassesOverTheNames` |
| AC-UX-01-2 | Met | A: `withReducedMotionTheSidebarIsSimplyThere` |

<a id="ux-02"></a>
**[UX-02](../stage-1/FEATURE-INVENTORY.md#ux-02-marking-as-watched) Marking as watched.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-02-1 | Met | A: `MotionRulesTest.noIconIsSwappedPlainly`; one set of marks (`Changes.kt`) draws them all |
| AC-UX-02-2 | Met | A: `aSlowServerDoesNotDelayTheAnswer`, `aRefusedChangeGoesBackAndSaysSo` |

<a id="ux-03"></a>
**[UX-03](../stage-1/FEATURE-INVENTORY.md#ux-03-adding-to-and-removing-from-favourites) Adding to and removing from favourites.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-03-1 | Met | A: `MarksAndUndoTest` |
| AC-UX-03-2 | Met | A: `undoPutsAFavoriteBackInItsPlace` |

<a id="ux-04"></a>
**[UX-04](../stage-1/FEATURE-INVENTORY.md#ux-04-icons-that-change-instead-of-being-replaced) Icons that change instead of being replaced.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-04-1 | Met | A: `MotionRulesTest.noIconIsSwappedPlainly` |
| AC-UX-04-2 | Met | A: `tenFastPressesEndWhereTheLastOneLeftIt`, `GalleryTest.anIconSwapCaughtInTheMiddleIsNeitherAndTenFastOnesEndRight` |

<a id="ux-05"></a>
**[UX-05](../stage-1/FEATURE-INVENTORY.md#ux-05-pressed-buttons-scale-to-097) Pressed buttons scale to 0.97.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-05-1 | Met | A: `ControlsTest.aPressIsDrawnAndNeitherMovesThePageNorTheBounds` |
| AC-UX-05-2 | Met | A: the same test |

<a id="ux-06"></a>
**[UX-06](../stage-1/FEATURE-INVENTORY.md#ux-06-wrong-pin-and-password-and-undo) Wrong PIN and password, and undo.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-06-1 | Met | A: `FieldsTest.aWrongPinIsRedSaysSoShakesAndKeepsFocus` |
| AC-UX-06-2 | Met | A: `MarksAndUndoTest.undoIsReachedByAControllerAndARemote`, `PinsUiTest.anUnpinCanBeUndoneWithARemoteAndAKeyboard` |

<a id="ux-07"></a>
**[UX-07](../stage-1/FEATURE-INVENTORY.md#ux-07-fields-that-explain-what-is-wrong) Fields that explain what is wrong.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-07-1 | Met | A: `FieldsTest.everyFormSaysWhatIsWrongAtTheFieldAndGoesThere` |

<a id="ux-08"></a>
**[UX-08](../stage-1/FEATURE-INVENTORY.md#ux-08-text-that-dissolves-when-cleared) Text that dissolves when cleared.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-08-1 | Met | A: `PhoneSearchTest.whatIsTypedRightAfterClearingIsThereAtOnce` |

<a id="ux-09"></a>
**[UX-09](../stage-1/FEATURE-INVENTORY.md#ux-09-steppers-whose-value-slides) Steppers whose value slides.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-09-1 | Met | A: `ControlsTest.aStepSlidesTheWayItWentAndTenEndOnTheLast` |

<a id="ux-10"></a>
**[UX-10](../stage-1/FEATURE-INVENTORY.md#ux-10-accordions-that-open-smoothly) Accordions that open smoothly.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-10-1 | Met | A: `ControlsTest.whatIsBelowAnOpeningPartMovesWithoutAJump` |

<a id="ux-11"></a>
**[UX-11](../stage-1/FEATURE-INVENTORY.md#ux-11-tooltips-that-learn) Tooltips that learn.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-11-1 | Met | A: `ControlsTest.theSecondNameComesAtOnce` |

<a id="ux-12"></a>
**[UX-12](../stage-1/FEATURE-INVENTORY.md#ux-12-appearance-changes-without-a-wave-of-animation) Appearance changes without a wave of animation.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-12-1 | Met | A: `ControlsTest.theFrameAfterAChangeOfContrastHasItsFinalColours`. Reflux has one dark appearance and its form with more contrast; there is no light theme |

<a id="ux-13"></a>
**[UX-13](../stage-1/FEATURE-INVENTORY.md#ux-13-rows-that-resist-at-their-ends) Rows that resist at their ends.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-13-1 | Met | A: `OverscrollTest`, for a desktop's touch screen; P: on the Nothing Phone (2a) a row pulled past its start three times gave, came back exactly as it was, and opened nothing |

<a id="ux-14"></a>
**[UX-14](../stage-1/FEATURE-INVENTORY.md#ux-14-one-set-of-motion-rules) One set of motion rules.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-14-1 | Met | A: `MotionRulesTest.theScanOfTheSourcesFindsATimingAddedToAnyFile` |
| AC-UX-14-2 | Met | A: `PageMotionTest.eachRelationIsItsOwnTransitionAndReducedMotionLeavesNone` |

<a id="ux-15"></a>
**[UX-15](../stage-1/FEATURE-INVENTORY.md#ux-15-no-jumps-and-no-accidental-overflow) No jumps and no accidental overflow.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-UX-15-1 | Met | A: `WorstCaseTextTest`. Not in it: German texts and text at 200 % |

<a id="ux-16"></a>
**[UX-16](../stage-1/FEATURE-INVENTORY.md#ux-16-components-refined-not-replaced) Components refined, not replaced.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-UX-16-1 | **Partly** | A: `GalleryTest`. Cards, menus, dialogs, drawers and tabs are not in the gallery. A stepper's arrows on a television are smaller than its layout asks; focus is on the row, not on them |

<a id="ux-17"></a>
**[UX-17](../stage-1/FEATURE-INVENTORY.md#ux-17-typography-and-spacing) Typography and spacing.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-UX-17-1 | **Partly** | Exceptions with their reasons: TY-07, TY-10, TY-14. TY-04, 05, 07, 09, 10, 14, 17 and SP-01, 02, 06, 07 were read through and not measured. Reflux carries no font of its own, so figures of one width are asked for and depend on the system's font |

<a id="ux-18"></a>
**[UX-18](../stage-1/FEATURE-INVENTORY.md#ux-18-colour-and-depth) Colour and depth.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-18-1 | Met | A: `DesignTest`, with `theGreysStayGrey` |

<a id="ux-19"></a>
**[UX-19](../stage-1/FEATURE-INVENTORY.md#ux-19-empty-loading-and-error-states) Empty, loading and error states.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-UX-19-1 | **Partly** | A: `PageStatesTest`, `LibraryPagesUiTest`, `DownloadsUiTest`. Not in the table: Home's "Your media isn't connected", Identify while it searches, the placeholders of Movies and Shows |

<a id="ux-24"></a>
**[UX-24](../stage-1/FEATURE-INVENTORY.md#ux-24-movement-between-pages) Movement between pages.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-UX-24-1 | Met | A: `PageMotionTest.eachRelationHasItsOneMovement` |
| AC-UX-24-2 | Met | A: `aKeyOnTheFirstFrameActsOnTheNewPage`; it found B-198 |
| AC-UX-24-3 | **Partly** | P: on the phone and the tablet pages change as smoothly as before. On the Fire TV Stick B-200's full-screen gradients were found and drawn in one pass: [the sidebar 105 to 44 ms a frame, a row 53 to 31](../../../verification/VERIFICATION.md#checks-of-2026-12-14-the-night-after-run-1s-first-closure); improved, most frames still longer than 16.7 ms, and not measured again against Beta 3's 25 to 26 ms |
| AC-UX-24-4 | Met | A: `eachRelationIsItsOwnTransitionAndReducedMotionLeavesNone` |

<a id="ux-25"></a>
**[UX-25](../stage-1/FEATURE-INVENTORY.md#ux-25-a-phone-interface-of-its-own) A phone interface of its own.** Implemented, needs refinement.

| | | Evidence |
| --- | --- | --- |
| AC-UX-25-1 | Met | A: `PhonePagesTest`, 17 pages at four sizes, looked at. They are renders, not a phone's screen |
| AC-UX-25-2 | Met | A: `PhonePagesTest.everyPageOfThePhoneIsWhole`. The touch areas of Home's dots overlap: ten with 48 dp each do not fit a phone's width |
| AC-UX-25-3 | Met | A: `whatALongPressDoesIsDoneAnotherWayToo`. Quick View itself opens by touch only with a long press; what it does is on the title's page |

<a id="ux-27"></a>
**[UX-27](../stage-1/FEATURE-INVENTORY.md#ux-27-the-systems-bars-on-android) The system's bars on Android.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-27-1 | Met | P: `SystemBarsOnDeviceTest` on both devices; [phone](pictures/system-bars-phone.png), [tablet](pictures/system-bars-tablet.png). Both upright or sideways as they were held; A: the other sizes, with simulated bars |
| AC-UX-27-2 | Met | P: the same test: mini-player, closing, picture-in-picture, and a full player after the application was stopped |

<a id="ux-28"></a>
**[UX-28](../stage-1/FEATURE-INVENTORY.md#ux-28-plain-pages-for-lists) Plain pages for lists.** Implemented and verified.

| | | Evidence |
| --- | --- | --- |
| AC-UX-28-1 | Met | A: `PlainPagesTest.aPageWithAListHasOneBackgroundFromTopToBottom` |
| AC-UX-28-2 | Met | A: `theFirstRunKeepsItsLight`; the empty pages by reading |
