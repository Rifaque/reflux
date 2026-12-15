# Run 2: closure of Phases 3 and 4

**Closed 2026-12-16, branch `feat/beta-4-foundations`.** The record of the second run of [Stage 2](README.md): Home, collections, details and search (Phase 3), downloads and profiles (Phase 4), and the findings the developer added while it ran (B-201 to B-216, HOME-09, HOME-11, SEARCH-07). It follows the form of [RUN-1-CLOSURE.md](RUN-1-CLOSURE.md). It is not a qualification of Beta 4; that is [Stage 3](../stage-3/README.md).

**Result: Run 2 is closed with its engineering done and its verification partly owed.** The code of Phases 3 and 4 is written, merged on the feature branch and tested; the correctness findings of the Fire TV walk (B-209 to B-212) are fixed and were checked on the physical Fire TV. 84 of the 132 criteria are met. The rest are either partly met (35), open (11) or placed in Run 3 or Run 4 by the plan (2), and each is listed below with what it lacks. Nothing below is counted as met on the strength of a merge alone.

## A. Summary

| | Records | With every criterion met | Criteria met | Partly | Open | Later run |
| --- | --- | --- | --- | --- | --- | --- |
| Phase 3: Home, collections, details, search | 19 | 8 | 55 | 20 | 1 | 2 |
| Phase 4: Downloads and profiles | 23 | 8 | 29 | 15 | 10 | 0 |
| **Run 2** | **42** | **16** | **84** | **35** | **11** | **2** |

The verdicts are in [the criteria](#criteria); the counts are produced from them (`tools/run2crit.py` in the developer's worktree tools, not in the repository).

## B. The scope as it ended

- **Phases 3 and 4** as [IMPLEMENTATION-PHASES.md](IMPLEMENTATION-PHASES.md) lists them, with 3e (the developer's requirements of 2026-12-15): Recently Added within seven days, Latest (HOME-09), episodes in Search (SEARCH-07, its Run 2 part), the season being watched (DETAIL-05-5), the hero's Continue (HOME-06-9, 10), and Home at once (HOME-11).
- **Fire TV walk of 2026-12-15** (B-209 to B-216), product-wide: B-209 to B-212 were Run 2 blockers; B-213 and B-214 low-risk fixes done; B-215 not reproduced; B-216 moved to Run 3.
- **Frozen on 2026-12-15:** nothing new entered Run 2 after the developer's scope freeze. The player (PLAY-16, B-207, B-208), HOME-12 (a curated Home), the sound palette (UX-29) and the recommendation work (HOME-10) are Run 3's.

## C. What was built

| Area | Commits (on `feat/beta-4-foundations`) |
| --- | --- |
| Home rows by rule, reasons, hero by claims and swipe | `51066b22`, `a7bb7390`, `e6b72450` |
| Home chosen by the viewer, collections | `e5f41670`, `4a169e9e`, `53d3871f`, `7f7dee25` |
| Details: actions, seasons, phone episodes, More like this | `2d74f224`, `ec878766`, `b0f9374c`, `85ebf8f3`, `ee647468` |
| Search: suggestions, tolerance, episodes | `2d270cf4`, `72168d28`, `2b31a00b`, `9e50a70e` |
| Library format 10: queue, keepers, guests, hidden sources | `7e1fd878`, `d6f1339d`, `dd30b4c2` |
| Downloads pages and Android background transfers | `81eca304`, `70f1a8cb`, `66ba5489`, `421f9926` |
| Profiles pages, per-profile languages | `08231a04`, `75e88f69` |
| Latest | `4b08a785`, `4d3439b4`, `25a1690a` (B-210) |
| Home kept on the device (HOME-11) | `11d61860`, `0222d46a` |
| Findings | `6d3a5726` (B-201), `6d59c7bd` (B-203), `29b7d083` (B-209, B-211, B-212), `68c32f46` (B-213, B-214) |

## D. Test evidence

| Run | Commit | Result |
| --- | --- | --- |
| Targeted interface classes of the last changes (22 classes) | working tree of `68c32f46` | 138 run, 1 failed: `PinsUiTest.aShortWindowScrollsToEveryPinAndAPhoneHasThemAcrossTheTop` timed out; alone it passed, 9 of 9 |
| Library tests of B-210 | the same | `LatestRowTest`, `KeptHome*`, `Home*`, `SmartLibrary*`: pass |
| **Whole run, interface** | `89f11cb5` | 985 run, **19 failed**, 3 skipped (four shards). Each failure is classified below; every failing class passes on `678d963c` |
| **Whole run, `check`** | `89f11cb5` | Stopped at its first failures: `LibraryBackupTest.aProcessThatEndsInTheMiddleLeavesWhatThereWas` (`SQLITE_IOERR_TRUNCATE`, under the load of other test runs) and Android lint (`NewApi`). Core 445 and library 454 had run |
| **`check --continue` without the interface** | `678d963c` | **BUILD SUCCESSFUL.** 1,522 run, 0 failed, 52 skipped: core 445, library 454 (1 skipped), design 45, desktop/app 188 (36), desktop/engine 85 (12), android/app 72, playback/mpv 64 (1), sources 139 (2), metadata/trakt 23, tools/cli 7; detekt and lint pass |
| Reruns of the failing interface classes | `678d963c` | `PageMotionTest` 15, `CollisionAuditTest` 12, `CollisionAuditDevicesTest` 18, `DirectionalInputTest` 10, `TelevisionTest` 5, `AccessibilityTest` 41, `VisualSystemTest` 10, `MiniPlayerTest` 21, `CollectionsUiTest` 5, `CardLayoutTest` 5, `DownloadsRendersTest` 2, `ProfileWalkTest` 4, `ScreensTest` 23, `ShellSurfaceTest` 7, `SourceLeftOutUiTest` 1, `TypographyRulesTest` 16, with `NavigationTest` 14, `LibraryPagesUiTest` 10, `HandheldLayoutTest` 8, `PinsUiTest` 9, `SearchDesignTest` 12: all pass |

The whole run is the same as Run 1's: four interface shards, then `check` of every other module (`tools/fullrun.sh`). Its interface part was not repeated whole after the fixes: the classes that failed, and those the fixes touch, were run again (the tiered rule; [OVERNIGHT-EXECUTION-STATE.md](OVERNIGHT-EXECUTION-STATE.md)).

**What the whole run found (19 interface failures, 2 in `check`):**

| Kind | Failures | Settled by |
| --- | --- | --- |
| Defect of Run 2: the library tabs' scroll cut the focus ring of the last tab (desktop, tablet, television) | `CollisionAuditTest` 1, `CollisionAuditDevicesTest` 2 | `606756f3` |
| Defect of Run 2: on a phone the tabs, the count and Sort and filter shared one line and overlapped, and the tabs ran under the profile button; a folder's name was cut at the largest text | `ProfileWalkTest` 1 (the walk no longer saw a film below the cramped header), `TypographyRulesTest` 1 | `b9aba4a5` |
| Defect of Run 2: the selected library tab was heavier than the others (TY-04) | `TypographyRulesTest` 1 | `b9aba4a5` |
| Defect of Run 2: the user-initiated download job's Android 14 calls were not marked for lint (they were already guarded at run time) | `lintDebug` | `4786b937` |
| Tests made old by B-214 (the page's heading is its selected library tab) | `PageMotionTest`, `AccessibilityTest`, `MiniPlayerTest`, `ScreensTest`, `ShellSurfaceTest` ×2 | `ae1291f4`, `e7153261`, `678d963c` |
| Tests made old by B-210 (Latest follows Recently Added) | `TelevisionTest`, `DirectionalInputTest` | `e7153261` |
| Tests made old by Run 2's Profiles (appearance kept per profile) | `VisualSystemTest` ×2 | `e7153261` |
| Tests made old by SEARCH-02 (an empty field offers genre tiles) and by Home's dated Recently Added | `CardLayoutTest`, `SourceLeftOutUiTest` | `678d963c` |
| Timing under load, passing alone | `DownloadsRendersTest`, `LibraryBackupTest` (in `check`) | reruns (`CollectionsUiTest` also timed out once in a rerun beside the whole run, and passed alone) |

## E. Device evidence (physical)

All on 2026-12-16 unless said; the details are in [VERIFICATION.md](../../../verification/VERIFICATION.md#run-2s-fire-tv-findings-and-a-real-download-2026-12-16-physical-devices).

| Check | Device | Result |
| --- | --- | --- |
| B-209 opening Details (a show and a film) | Fire TV Stick 4K Plus | Pass |
| B-210 Latest, each show once with its count | Fire TV | Pass |
| B-211 back to the top of a details page | Fire TV | Pass |
| B-212 Menu on the sidebar and on a card | Fire TV | Pass |
| A real download, 525 MB, with the screen off | Fire TV | Pass (59 MB to 538 MB in 60 s asleep). The episode stays on the Fire TV |
| Background download checks (`BackgroundDownloadsOnDeviceTest`) | Nothing Phone (2a), Xiaomi Pad 7, Fire TV (2026-12-15) | Pass |
| HOME-11 cold start | Nothing Phone (2a) | Measured: Home from the kept copy at 3.87 s, 1.4 s after it was asked for; **target not met** |
| B-201 a finished film watched again | Nothing Phone (2a) (2026-12-15) | See the tracker |

## F. What remains

**Owed by a person, with a device:**
- B-203: the menu sounds while moving fast through a list, on the Fire TV, listened to.
- The Pad 7's layouts and Details, which need the PIN on Main.
- B-209, B-211 and B-212 on the phone and the tablet.
- DOWN-01-1: a 5 GB copy with the screen off on both Android devices (one 525 MB copy on the Fire TV so far); a forced stop and a network loss on a device.

**Owed by the push:** CI (SEARCH-04-1's list runs in CI only when pushed), a signed candidate.

**Open engineering in the scope, carried to Run 3:** DOWN-05 (another drive, an interrupted move), DOWN-11-3, DOWN-12-2 ("On this device"), PROF-07-1 and 2 (idle PIN, the recent-applications picture), PROF-08 (measure ratings, the developer's decision), PERS-01, HOME-11-1 (the 1.5 s target).

**Placed in Run 3 by decision:** B-215's legibility over a busy backdrop, B-216, HOME-11's read scheduling, HOME-12, PLAY-16 (B-207, B-208), UX-29's palette, SEARCH-07-8. In Run 4: SEARCH-07-9.

## G. Decisions in Run 2

- D-57: Recently Added keeps each title's own date added (recorded at Run 1's closure).
- 2026-12-15, the developer: Movies | TV Shows | Collections as one selector at the head of the library pages; Collections in no sidebar or rail (B-214).
- 2026-12-15, the developer: scope frozen; HOME-12 and the Fire TV polish to Run 3.

AC-HOME-09-4's second half ("each episode's card names its show, season and number") is superseded for Home by B-210 (a show once, with its count); its text should be amended when HOME-09 is next touched.

## H. Git

Branch `feat/beta-4-foundations`; nothing pushed, merged into a protected branch, tagged or published. Run 2's commits are `96faceca..` the closure commit; the last code is `678d963c` (the fixes the whole run led to: `606756f3`, `b9aba4a5`, `4786b937`).

## Criteria

M met, P partly, O open, D placed in a later run by the plan. Only what is not met is explained.

### Phase 3

| Record | Verdicts | What is not met, or the evidence of a met criterion that is not obvious |
| --- | --- | --- |
| LIB-08 | M M | `CollectionsUiTest`, `NavigationTest.aRemoteReachesCollectionsFromMovies` |
| LIB-09 | P M | 1: touch, pointer and remote are tested; keyboard and controller are not walked |
| LIB-10 | M M | `CollectionsTest.aSmartCollectionKeepsAViewAndGainsWhatMatches`, `textStoredByAnEarlierVersionStillOpensAsAQuery` |
| HOME-01 | M M P M M | 3: no test names a library without genres. 5: a show gathered in Latest does not count towards its two rows (B-210) |
| HOME-02 | M P P P P P | 2, 4: not named in a test. 3: no server walk. 5, 6: implemented (`Hero.ADDED_DAYS`, `Home.kt`), no test of the boundary |
| HOME-03 | M M M | `HomeRowsChosenTest` |
| HOME-04 | M | `HomeRowsChosenTest.twoProfilesKeepTheirOwnRows` |
| HOME-05 | M | `HomeRulesTest.aRowCarriesItsOwnReasonAndTheLimit`. HOME-12 (Run 3) is to show fewer of these reasons; the conflict is in the Run 3 research |
| HOME-06 | M M M M M M P M M P | 5: automated only (`HeroSwipeTest`); not swiped on a device. 7: no test of a source changing while a work is shown. 10: not tested |
| HOME-08 | P M | 1: renders exist; review sheets only for some sizes (UX-22) |
| HOME-09 | M M M M M | 4: see section G |
| HOME-11 | O P M M M M | 1: 3.87 s on the phone, target 1.5 s. 2: physical on the phone (Run 1, HOME-07); not measured on the tablet and Fire TV |
| SEARCH-02 | M M P M | 3: not named in a test |
| SEARCH-04 | P M M M | 1: the list runs locally; CI waits for the push |
| SEARCH-07 | M P P M M P M D D | 2: touch and remote tested, pointer and keyboard not. 3: not tested. 6: no 4:3 still and no arrival test. 8: Run 3. 9: Run 4 |
| DETAIL-01 | M M M P | 1: also physical on the Fire TV (B-209). 4: Back to the same card not tested by name |
| DETAIL-02 | M M M | `MoreLikeThisTest`; the consistency the developer asked for is B-216, Run 3 |
| DETAIL-04 | M P P P | 2: 200 % text not tested. 3: download state from the list not shown. 4: rotation not tested |
| DETAIL-05 | M M M M M | `SeasonSwitchTest`, `SeasonChoiceTest` |

### Phase 4

| Record | Verdicts | What is not met, or the evidence of a met criterion that is not obvious |
| --- | --- | --- |
| DOWN-01 | P P P | 1: 525 MB on the Fire TV with the screen off (physical); 5 GB on both Android devices owed. 2, 3: automated (`aBrokenTransferContinuesFromWhereItStopped`, `aDownloadInterruptedByTheApplicationStoppingContinuesAtTheNextStart`); not on a device |
| DOWN-02 | M M | `DownloadsPagesUiTest.theNavigationNamesRunningFailedAndIdle`, `theArcStepsWithMotionReducedAndGlidesOtherwise` |
| DOWN-03 | P P | 1: a remote reaching every control is not tested by name. 2: the empty page is not tested by name |
| DOWN-04 | P M | 1: each action on one copy and on all is tested; by every input and across a restart, not |
| DOWN-05 | O O | Another drive and an interrupted move are not built |
| DOWN-06 | M P M | 2: not tested by name |
| DOWN-07 | M | `aShowIsKeptBySeasonAndASeasonGoesWithItsStatedSize` |
| DOWN-08 | M M M M | `DownloadRulesTest`, `DownloadsPagesUiTest` |
| DOWN-09 | M M M | `aThousandRandomStatesNeverRemoveACopyOnePersonHasNotFinished` |
| DOWN-10 | M M M | `DownloadRulesTest` |
| DOWN-11 | M M O | 3: a new download of a newer version is not built |
| DOWN-12 | P O P | 1: Run 1's offline starts; the phone and the tablet owed. 2: the "On this device" filter is not built. 3: arrival once is tested, "not over a newer one" is not |
| PROF-01 | M M M | `oneFunctionRemovesAGuestWhollyAndNoRowOfAnyTableNamesItAfterwards`, `theNextStartRemovesAGuestWhoseVisitEndedWithTheProcess` (not shown failing first), `nothingOfAGuestsViewingIsToldToAServerOrAnythingLikeIt` |
| PROF-02 | M M | `ProfileIsolationTest.theScanFailsWhenAQueryForgetsTheHiddenSourcesOrTheViewOfTheProfile` |
| PROF-03 | M M | `DownloadsPagesUiTest.aProfileNeverSeesAnotherProfilesPrivateCopyAndKeepsASharedOneToo` |
| PROF-04 | P M | 1: one engine tested |
| PROF-05 | M P | 2: no test of a Beta 3 upgrade's settings by name |
| PROF-06 | P M | 1: two actions by each input not tested |
| PROF-07 | O O P | 1, 2: not built. 3: the back-off is tested; across a restart, not |
| PROF-08 | O O | The measurement and the decision are owed |
| PROF-10 | P M | 1: the guard is tested (`aProfileThatDoesNotManageTheDeviceCannotChangeIt`), not shown failing first, and not by every route |
| PERS-01 | O O | Not built |
| PERS-02 | P | `ArtworkChoiceTest`, `identifyAsPinsTheChoiceAndSurvivesRescans`; a reset is not tested |
