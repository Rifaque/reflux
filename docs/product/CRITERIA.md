# Beta 4 criteria register

One row for every acceptance criterion of the Beta 4 programme, by its original ID. Built on 2026-12-17 from the records themselves, not from summaries:

- **The criteria:** [ACCEPTANCE-CRITERIA.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/ACCEPTANCE-CRITERIA.md) (468) and [FEATURE-INVENTORY.md](FEATURES.md) (465). Together they hold **473 distinct IDs**: PLAY-17's 5 are only in the inventory, UX-30's 8 only in the criteria file.
- **Phases:** [IMPLEMENTATION-PHASES.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/IMPLEMENTATION-PHASES.md).
- **Verdicts:** [RUN-1-CLOSURE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md) and [RUN-2-CLOSURE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-2-CLOSURE.md).
- **What has changed since Run 2:** [RUN-2-REMEDIATION.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-2-REMEDIATION.md).
- **Run 3's records:** [RUN-3-CHECKPOINT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-3-CHECKPOINT.md), [H3-REVIEW.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/run-3/H3-REVIEW.md), [VERIFICATION.md](../verification/VERIFICATION.md) and the tracker.

The historical closures are not changed by this register. Where a later record moves a criterion, the later record is cited.

**Adopted 2026-12-17 (D-82)** as the one operational status record. **Baseline:** `feat/beta-4-foundations` at `2f486834` (2026-12-17), with S1 on `feat/run3-sounds` (`e8dca4c1`), not merged. The plan that uses this register: [BETA-4-COMPLETION-PLAN.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/BETA-4-COMPLETION-PLAN.md).

## Status levels

| Level | Meaning here |
| --- | --- |
| 1 Not started | Nothing built for it |
| 2 Research complete | Nothing built; Run 3 research covers it (`stage-2/run-3/`) |
| 4 In progress / partial | Part of it exists, or it existed before the programme in part |
| 5 Implemented, not compiled | Code written, not compiled |
| 6 Compiled, not adequately tested | In the code, but no test names the criterion, or existing behaviour never checked against it |
| 7 Targeted tests passed | Tests that name it pass on their own; a physical device, a person or a wider run is still owed |
| 8 Consolidated automated passed | Passed in a full consolidated run (VERIFICATION.md); anything physical it asks for is in its "Owed" column |
| 9 Physical verified | Physical evidence recorded |
| 10 Complete | Met at a run's closure, with the evidence that closure names |
| 11 Deferred / superseded with approval | Not to be met as written, by a recorded decision |
| 12 Blocked | Cannot move without something outside the work: a push, CI, equipment |

## Totals

**Updated 2026-12-19** (Phase 2 closure audit, [PHASE-2-CLOSURE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/PHASE-2-CLOSURE.md)): 135 rows moved by the evidence of Batches 2.1 to 2.8 and D-83/D-84, none above level 7 (targeted runs); level 8 comes only from Phase 3's consolidated run.

**Updated 2026-12-20** ([D-86](../decisions/DECISIONS.md#beta-4-programme)): of the 69 criteria not yet built, 50 are deferred to after Beta 4 and count as neither met nor complete; 14 stay because a [release gate](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-4.md#gates) needs them; 5 are written on branches whose merge is not approved yet.

**Updated 2026-12-22** (the first CI run with everything merged): five rows moved. AC-SEARCH-04-1 and AC-QA-01-1 waited for CI, AC-UPD-12-1 for an approved push, and AC-UPD-01-2 and AC-WEB-12-1 for a merge that has happened. The tables below are counted from the rows.

**Updated 2026-12-23** (the phone and the Pad 7): two rows moved, AC-NOTIF-03-1, shown on the phone, and AC-UPD-05-1, Google Play's update on the Pad 7. What was not walked in full there stays where it was: AC-HOME-06-5, for one, was swiped on both devices, without its cases of a swipe that begins on a button and of a vertical drag.

**Counted again 2026-12-27:** the tables below had not followed the last changes to the rows and are now counted from them. No row moved. Beta 5's criteria are not in this register: they are in [BETA-5.md](../roadmap/releases/BETA-5.md#state).

**Updated 2027-01-02** (updates from inside Reflux, Beta 6): three rows moved, AC-UPD-03-1 to -3, which had been put off until after Beta 4. AC-UPD-11-2 is met in another way than it was written: there is no "Skip" any more.

| Group | Levels | Criteria |
| --- | --- | --- |
| Complete | 9, 10 | 234 |
| Implemented, evidence owed | 7, 8 | 176 |
| Implemented, not adequately tested | 5, 6 | 2 |
| In progress / partial | 4 | 4 |
| Not started | 1, 2 | 1 |
| Deferred / superseded | 11 | 50 |
| Blocked | 12 | 6 |
| **All** | | **473** |

### By where the criterion came from

| Origin | Complete | Implemented, evidence owed | Implemented, not adequately tested | In progress / partial | Not started | Deferred / superseded | Blocked | All |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Phase 0 | 20 | 6 | 0 | 0 | 0 | 0 | 0 | 26 |
| Phase 1 | 71 | 1 | 0 | 0 | 0 | 0 | 0 | 72 |
| Phase 2 | 44 | 4 | 0 | 0 | 0 | 0 | 0 | 48 |
| Phase 3 | 54 | 23 | 0 | 0 | 0 | 1 | 0 | 78 |
| Phase 3 (Run 3 additions) | 0 | 3 | 0 | 0 | 0 | 0 | 0 | 3 |
| Phase 4 | 29 | 21 | 0 | 0 | 0 | 4 | 0 | 54 |
| Run 3 (added) | 2 | 40 | 1 | 0 | 0 | 1 | 0 | 44 |
| Phase 5 | 9 | 22 | 1 | 0 | 0 | 0 | 0 | 32 |
| Phase 6 | 1 | 17 | 0 | 0 | 0 | 17 | 4 | 39 |
| Phase 7 | 2 | 8 | 0 | 0 | 0 | 20 | 0 | 30 |
| Phase 8 | 2 | 17 | 0 | 0 | 0 | 0 | 2 | 21 |
| Phase 9 | 0 | 7 | 0 | 1 | 0 | 6 | 0 | 14 |
| Phase 10 | 0 | 7 | 0 | 3 | 1 | 1 | 0 | 12 |

Phases 0 to 2 are Run 1's, 3 and 4 Run 2's. "Run 3 (added)" is HOME-10, HOME-12, PLAY-16, PLAY-17, UX-29, UX-30 and DETAIL-06, none of them in a phase. "Phase 3 (Run 3 additions)" is AC-HOME-03-4 to -6, added on 2026-12-16 and not in Run 2's closure. Phases 5 to 10 have not been run.

### Reconciliations

- **Run 1 (146):** 135 met, 10 partly met, 1 open, as its closure says.
  - Its section H carries the 11 that are not met into Run 2. **Neither RUN-2-CLOSURE.md nor RUN-2-REMEDIATION.md lists them, and no later record has evidence for any of them.**
  - They are outstanding here: AC-PERF-04-1, AC-PROF-09-2, AC-QA-01-1, AC-UPD-12-1, AC-UPD-12-2, AC-UX-22-1, AC-HOME-07-3, AC-UX-16-1, AC-UX-17-1, AC-UX-19-1 and AC-UX-24-3.
- **Run 2 (132):** 84 met, 35 partly, 11 open, 2 later, as the closure counts, and unchanged.
  - Its letters mark AC-HOME-01-5 and AC-HOME-06-5 as met, but its own notes, which explain only what is not met, explain both.
  - RUN-2-REMEDIATION.md followed the notes and lists 50 IDs where the closure counts 48 not met. Those two are the whole difference.
  - Here they are outstanding, so 82 of Run 2's are complete.
- **Headline counts:** ACCEPTANCE-CRITERIA.md has 468 criteria (its heading said 450) and FEATURE-INVENTORY.md 465 (its heading said 401); both now carry a dated note.
  - 188 records, 181 of them in a phase.
  - The run audit's 211 (Run 3's scope) is a subset: 122 of Phases 5 to 8, 39 of carried records, 50 of remediation.
- **Not in any run so far:** Phase 9 (website, 14 criteria), Phase 10 (convergence, 12), and DETAIL-06 (5, placed in Phase 10). "Run 4" is named in three places and has no plan of its own.

## Register

Columns: the criterion; its record; where it came from; the run that last judged it; its level; the evidence or basis; what is owed; any decision it waits on.

| Criterion | Record | Origin | Run | Level | Basis | Owed | Decision |
| --- | --- | --- | --- | --- | --- | --- | --- |
| AC-LIB-01-1 | LIB-01 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `LibraryFactsTest.aFilmInTwoLibrariesIsOnBothPagesAndOnceInMovies` |  |  |
| AC-LIB-01-2 | LIB-01 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `Beta3MigrationTest` |  |  |
| AC-LIB-01-3 | LIB-01 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aLibraryItLeavesLosesItWithTheNextReadOnly` |  |  |
| AC-LIB-02-1 | LIB-02 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PinsUiTest.aLibraryIsPinnedFromItsSourcesListAndOpensInOneActionFromAnywhere`, `aRemoteReachesEv |  |  |
| AC-LIB-02-2 | LIB-02 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: the same test, from Sources |  |  |
| AC-LIB-03-1 | LIB-03 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `LibraryFactsTest.everyOrderPutsWhatHasNoValueLastBothWays` |  |  |
| AC-LIB-03-2 | LIB-03 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `anOrderNothingAnswersToIsNotOfferedAndTheStoredOneFallsBackToTitle` |  |  |
| AC-LIB-03-3 | LIB-03 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: measured on 11,000 files, 68 / 72 ms |  |  |
| AC-LIB-04-1 | LIB-04 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aShowIsAsNewAsItsNewestEpisodeAndAsRecentAsTheLastOnePlayedByThisProfile` |  |  |
| AC-LIB-04-2 | LIB-04 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: the same test |  |  |
| AC-LIB-05-1 | LIB-05 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `everyChoiceOfferedIsAnsweredByTheScope` |  |  |
| AC-LIB-05-2 | LIB-05 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `whatHasNotBeenLookedIntoIsCounted` |  |  |
| AC-LIB-05-3 | LIB-05 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aGenreOnlyTheServerKnowsIsFoundInSearchAndOfferedAsAFilter` |  |  |
| AC-LIB-06-1 | LIB-06 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aShowIsWatchedThroughItsEpisodesAndANewOneMakesItStartedAgain` |  |  |
| AC-LIB-06-2 | LIB-06 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aShowWithOneEpisodeIn4KHasIt` |  |  |
| AC-LIB-07-1 | LIB-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `kindsOfFilterNarrowAndChoicesOfOneKindWiden` |  |  |
| AC-LIB-07-2 | LIB-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `LibraryPagesUiTest.clearingBringsEverythingBackAndFocusStaysOnThePage` |  |  |
| AC-LIB-07-3 | LIB-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aViewIsItsProfilesOwnAndSurvivesARestart` |  |  |
| AC-LIB-07-4 | LIB-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aViewComesBackAsItWasAndAnUnknownFieldIsPassedOver` |  |  |
| AC-LIB-08-1 | LIB-08 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `CollectionsUiTest`, `NavigationTest.aRemoteReachesCollectionsFromMovies` |  |  |
| AC-LIB-08-2 | LIB-08 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `CollectionsUiTest`, `NavigationTest.aRemoteReachesCollectionsFromMovies` |  |  |
| AC-LIB-09-1 | LIB-09 | Phase 3 | Run 2 | 8 Consolidated automated | 2026-12-23: every task by touch (`CollectionsUiTest`), by keyboard (`KeyboardTasksTest.makingAndFillingACollection`, `arrangingACollection`) and by controller (`CollectionsByControllerTest`, which found B-277 and B-278); by remote, arranging |  |  |
| AC-LIB-09-2 | LIB-09 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-LIB-10-1 | LIB-10 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `CollectionsTest.aSmartCollectionKeepsAViewAndGainsWhatMatches`, `textStoredByAnEarlierVer |  |  |
| AC-LIB-10-2 | LIB-10 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `CollectionsTest.aSmartCollectionKeepsAViewAndGainsWhatMatches`, `textStoredByAnEarlierVer |  |  |
| AC-LIB-11-1 | LIB-11 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aGenreOnlyTheServerKnowsIsFoundInSearchAndOfferedAsAFilter` |  |  |
| AC-LIB-11-2 | LIB-11 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `LibraryPagesUiTest.aStartedShowSaysHowManyEpisodesAreWatched` |  |  |
| AC-LIB-11-3 | LIB-11 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aServersItemKeepsTheServersDateWheneverItIsRead`, `aFolderHasEachFilesEarliestTimeAndWhatHasNone |  |  |
| AC-LIB-11-4 | LIB-11 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `Beta3MigrationTest.recentlyAddedIsInTheServersOrderWithoutAskingIt` |  |  |
| AC-LIB-12-1 | LIB-12 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `UntidyCollectionTest` |  |  |
| AC-LIB-12-2 | LIB-12 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PinsAndFoldersTest.whatAReadingLeftOutIsWhatItCountedAndGoesWhenThereIsNone` |  |  |
| AC-LIB-12-3 | LIB-12 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `LibraryPagesUiTest.aFileRefluxCannotPlaceIsListedPlayableAndOfferedToIdentify` |  |  |
| AC-LIB-12-4 | LIB-12 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `JellyfinLibrariesTest.homeVideosAndMusicVideosAreReadAsMixedLibraries` |  |  |
| AC-SRC-01-1 | SRC-01 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PinsUiTest`. Touch and pointer are simulated |  |  |
| AC-SRC-01-2 | SRC-01 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PinsAndFoldersTest.pinsAreTheirProfilesOwnAndGoWithTheirSource` |  |  |
| AC-SRC-01-3 | SRC-01 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aShortWindowScrollsToEveryPinAndAPhoneHasThemAcrossTheTop` |  |  |
| AC-SRC-01-4 | SRC-01 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aLibraryIsPinnedFromItsSourcesListAndOpensInOneActionFromAnywhere` |  |  |
| AC-SRC-01-5 | SRC-01 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `everyLibraryOfAServerIsAPinOfItsOwnInTheOrderTheyWereMade` |  |  |
| AC-SRC-01-6 | SRC-01 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aPinOfAKindThisVersionDoesNotKnowIsNotShownAndIsKeptInItsPlace` |  |  |
| AC-SRC-02-1 | SRC-02 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `LibraryPagesUiTest`, `LibraryFactsTest` |  |  |
| AC-SRC-02-2 | SRC-02 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aSearchInThePageFindsNothingFromOutsideIt` |  |  |
| AC-SRC-02-3 | SRC-02 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `everyStateOfASourcesPageHasItsWordsAndItsAction` |  |  |
| AC-SRC-03-1 | SRC-03 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `LibraryPagesUiTest`, `LibraryFactsTest` |  |  |
| AC-SRC-03-2 | SRC-03 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PinsUiTest.aSourcesPageOfAShowNamesTheEpisodesThatAreElsewhere` |  |  |
| AC-SRC-04-1 | SRC-04 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `LibraryPagesUiTest.aPageOfBothTellsFilmsFromSeriesAndOffersEither` |  |  |
| AC-SRC-04-2 | SRC-04 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: the same test |  |  |
| AC-SRC-04-3 | SRC-04 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `LibraryFactsTest.aPageOfBothIsOneListByTitleAndCanBeOnlyFilmsOrOnlyShows` |  |  |
| AC-SRC-04-4 | SRC-04 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: the same test |  |  |
| AC-SRC-05-1 | SRC-05 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Missing; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; Go or no-go after the terms check, [D-31](DECISIONS.md#pendi |
| AC-SRC-05-2 | SRC-05 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Missing; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; Go or no-go after the terms check, [D-31](DECISIONS.md#pendi |
| AC-SRC-05-3 | SRC-05 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Missing; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; Go or no-go after the terms check, [D-31](DECISIONS.md#pendi |
| AC-SRC-06-1 | SRC-06 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Missing; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; Own implementation recommended over a UPnP library (T-07) |
| AC-SRC-06-2 | SRC-06 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Missing; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; Own implementation recommended over a UPnP library (T-07) |
| AC-SRC-06-3 | SRC-06 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Missing; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; Own implementation recommended over a UPnP library (T-07) |
| AC-SRC-07-1 | SRC-07 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Missing; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; Accepting undocumented endpoints, [D-31](DECISIONS.md#pendin |
| AC-SRC-07-2 | SRC-07 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Missing; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; Accepting undocumented endpoints, [D-31](DECISIONS.md#pendin |
| AC-SRC-08-1 | SRC-08 | Phase 7 | Beta 4 Phase 2 (2026-12-19) | 11 Deferred / superseded with approval | D-86 (2026-12-20): Beta 4 does not offer to open files from outside the library; the registrations are gone (`27265e6e`), and playing such files comes later | After Beta 4. Not met |  |
| AC-SRC-08-2 | SRC-08 | Phase 7 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `OpenFromOutsideTest.aFileIsHeldAndTheLibraryIsUntouched` |  |  |
| AC-SRC-08-3 | SRC-08 | Phase 7 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `OpenRequestsTest` (hostile strings), `IntakeTest` |  |  |
| AC-SRC-09-1 | SRC-09 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: D: D-32, casting is not built |  |  |
| AC-SRC-10-1 | SRC-10 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | 2026-12-19: `LocalNetworkAccess` (states, when to ask, texts, ask once after upgrade; `LocalNetworkAccessTest`); manifest entry | Built for Beta 6 on 2026-12-28 at target 36, which is not the target the criterion names ([B-290](../BETA-BUG-TRACKER.md#b-290)): asked, allowed, refused and after an update, on an Android 17 emulator. Owed: a physical phone | D-86; When the target is raised, [D-36](DECISIONS.md#pending-decis |
| AC-SRC-10-2 | SRC-10 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | 2026-12-19: `LocalNetworkAccess` (states, when to ask, texts, ask once after upgrade; `LocalNetworkAccessTest`); manifest entry | Built for Beta 6 on 2026-12-28 at target 36, which is not the target the criterion names ([B-290](../BETA-BUG-TRACKER.md#b-290)): asked, allowed, refused and after an update, on an Android 17 emulator. Owed: a physical phone | D-86; When the target is raised, [D-36](DECISIONS.md#pending-decis |
| AC-SRC-11-1 | SRC-11 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PinsAndFoldersTest.aFolderIsWhatIsInItAndBelowAndNothingOfItsNeighbour` |  |  |
| AC-SRC-11-2 | SRC-11 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aPinnedFolderThatIsGoneSaysSo` |  |  |
| AC-SRC-11-3 | SRC-11 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aFolderOfSeasonsHoldsShowsOneOfFilmsFilmsAndAMixedOneBoth` |  |  |
| AC-SRC-12-1 | SRC-12 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PinsUiTest.twoPinsOfOneNameShowTheirSourcesAndSayTheirKind` |  |  |
| AC-SRC-12-2 | SRC-12 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aPinWhoseLibraryIsGoneSaysSoAndNeverShowsTheWholeSource` |  |  |
| AC-SRC-12-3 | SRC-12 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: By reading the help page beside the interface |  |  |
| AC-HOME-01-1 | HOME-01 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-01-2 | HOME-01 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-01-3 | HOME-01 | Phase 3 | Run 2 | 8 Consolidated automated passed | `HomeWithoutGenresTest` (`cdfc8263`, merged in `2ba0f564`): 1 of 1, and in `:library:jvmTest` 2026-12-17 (VERI |  |  |
| AC-HOME-01-4 | HOME-01 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-01-5 | HOME-01 | Phase 3 | Beta 4 Phase 2 (2026-12-19) | 8 Consolidated automated passed | Reworded text (B-210, D-82): `HomeRulesTest.aShowInLatestDoesNotCountTowardsItsTwoRows` and `aWorkStandsInAtMostTwoRows` (13/13, 2026-12-19, and in the full check of `00ee67ff1`, 2026-12-28) |  | D-82 (taken) |
| AC-HOME-02-1 | HOME-02 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-02-2 | HOME-02 | Phase 3 | Run 2 | 8 Consolidated automated passed | `EverydayCriteriaTest` names it; passed in CI 51114077699 on `b20f2f06`, Ubuntu and Windows |  |  |
| AC-HOME-02-3 | HOME-02 | Phase 3 | Run 2 | 7 Targeted tests passed | Run 2: partly; automated passes | no server walk |  |
| AC-HOME-02-4 | HOME-02 | Phase 3 | Run 2 | 8 Consolidated automated passed | `RecentlyAddedWindowTest`: CI run 51098574998, 2026-12-22, `491c302c`, passed on Windows and Ubuntu | — |  |
| AC-HOME-02-5 | HOME-02 | Phase 3 | Run 2 | 8 Consolidated automated passed | `RecentlyAddedWindowTest` 5 of 5 (5 failed before the fix); B-224 (`59050108`, `8a06926a`) |  |  |
| AC-HOME-02-6 | HOME-02 | Phase 3 | Run 2 | 8 Consolidated automated passed | `RecentlyAddedWindowTest` 5 of 5 (5 failed before the fix); B-224 (`59050108`, `8a06926a`) |  |  |
| AC-HOME-03-1 | HOME-03 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `HomeRowsChosenTest` |  |  |
| AC-HOME-03-2 | HOME-03 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `HomeRowsChosenTest` |  |  |
| AC-HOME-03-3 | HOME-03 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `HomeRowsChosenTest` |  |  |
| AC-HOME-03-4 | HOME-03 | Phase 3 (Run 3 additions) | Run 3 | 7 Targeted tests passed | Added 2026-12-16 (D-70); editor tests pass (HomeEditorUiTest, full suite at e9ee1068) | the editor by remote on a television (physical) |  |
| AC-HOME-03-5 | HOME-03 | Phase 3 (Run 3 additions) | Run 3 | 8 Consolidated automated passed | Added 2026-12-16 (D-70); HomeEditorUiTest, HomeChoicesTest; full suite at e9ee1068 |  |  |
| AC-HOME-03-6 | HOME-03 | Phase 3 (Run 3 additions) | Run 3 | 8 Consolidated automated passed | Added 2026-12-16 (D-70); HomeEditorUiTest, HomeChoicesTest; full suite at e9ee1068 |  |  |
| AC-HOME-04-1 | HOME-04 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `HomeRowsChosenTest.twoProfilesKeepTheirOwnRows` |  |  |
| AC-HOME-05-1 | HOME-05 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `HomeRulesTest.aRowCarriesItsOwnReasonAndTheLimit`. HOME-12 (Run 3) is to show fewer of th |  |  |
| AC-HOME-06-1 | HOME-06 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-06-2 | HOME-06 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-06-3 | HOME-06 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-06-4 | HOME-06 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-06-5 | HOME-06 | Phase 3 | Run 2 | 7 Targeted tests passed | Run 2 closure letter M, note says not met (closure inconsistency); HeroSwipeTest | automated only, not swiped on a device |  |
| AC-HOME-06-6 | HOME-06 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-06-7 | HOME-06 | Phase 3 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `HeroStatesTest.theHeroFollowsASourceGoingAndComingBackAndKeepsTheWorkOnShow` |  |  |
| AC-HOME-06-8 | HOME-06 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-06-9 | HOME-06 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-06-10 | HOME-06 | Phase 3 | Run 2 | 8 Consolidated automated passed | `HeroHoldTest` 3 of 3 (focus failed before the fix); B-225 (`869500d0`) | Fire TV by remote |  |
| AC-HOME-06-11 | HOME-06 | Beta 6 |  | 8 Consolidated automated passed | `HeroIntervalTest` | By hand on a device |  |
| AC-HOME-06-12 | HOME-06 | Beta 6 |  | 8 Consolidated automated passed | `HeroIntervalTest`, at three sizes | A finger on a phone |  |
| AC-HOME-07-1 | HOME-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `KeptPageUiTest.comingBackShowsThePageInItsFirstFrame` |  |  |
| AC-HOME-07-2 | HOME-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `HomeFocusTest`, `HomeEntryMatrixTest` |  |  |
| AC-HOME-07-3 | HOME-07 | Phase 1 | Run 1 | 7 Targeted tests passed | Run 1: Partly met. A: the new work is there. That the other rows do not draw their pictures again was not measured | carried by Run 1's closure into Run 2; in no later record |  |
| AC-HOME-07-4 | HOME-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `noWorkIsThereTwiceAfterAHundredChanges` |  |  |
| AC-HOME-07-5 | HOME-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aThousandChangesAreReadOneAtATimeAndTheLastIsShown` |  |  |
| AC-HOME-07-6 | HOME-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `anotherProfileNeverSeesTheKeptPages` |  |  |
| AC-HOME-08-1 | HOME-08 | Phase 3 | Run 2 | 10 Complete | `HeroRendersTest`, every picture reviewed: [VERIFICATION.md](../verification/VERIFICATION.md), 2026-12-23 | — |  |
| AC-HOME-08-2 | HOME-08 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-09-1 | HOME-09 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-09-2 | HOME-09 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-09-3 | HOME-09 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-09-4 | HOME-09 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-09-5 | HOME-09 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-10-1 | HOME-10 | Run 3 (added) | Run 3 | 7 Targeted tests passed | H3 (2f486834): no metadata-provider call while Home is made | image requests shown to carry no viewing (recording HTTP client under the interface) |  |
| AC-HOME-10-2 | HOME-10 | Run 3 (added) | Run 3 | 7 Targeted tests passed | H3 (2f486834): TasteTest, HomeTasteTest, DiscoveryOverlapTest, HeroTasteTest; 19 Home/Hero/Search classes pass | full interface suite on 2f486834 (running 2026-12-17) | D-77 to D-80 (approved) |
| AC-HOME-10-3 | HOME-10 | Run 3 (added) | Run 3 | 7 Targeted tests passed | H3 (2f486834): TasteTest, HomeTasteTest, DiscoveryOverlapTest, HeroTasteTest; 19 Home/Hero/Search classes pass | full interface suite on 2f486834 (running 2026-12-17) | D-77 to D-80 (approved) |
| AC-HOME-10-4 | HOME-10 | Run 3 (added) | Run 3 | 7 Targeted tests passed | H3 (2f486834): TasteTest, HomeTasteTest, DiscoveryOverlapTest, HeroTasteTest; 19 Home/Hero/Search classes pass | full interface suite on 2f486834 (running 2026-12-17) | D-77 to D-80 (approved) |
| AC-HOME-10-5 | HOME-10 | Run 3 (added) | Run 3 | 7 Targeted tests passed | H3 (2f486834): TasteTest, HomeTasteTest, DiscoveryOverlapTest, HeroTasteTest; 19 Home/Hero/Search classes pass | full interface suite on 2f486834 (running 2026-12-17) | D-77 to D-80 (approved) |
| AC-HOME-10-6 | HOME-10 | Run 3 (added) | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `HomeFixedRowsTest` (fixture fixed, 2/2), `HomeViewingStaysTest` |  |  |
| AC-HOME-10-7 | HOME-10 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | `HomeFixedRowsTest` names it; passed in CI 51114077699 on `b20f2f06`, Ubuntu and Windows |  |  |
| AC-HOME-11-1 | HOME-11 | Phase 3 | Run 2 | 7 Targeted tests passed | Phone met with a release-compiled build (physical) | tablet and Fire TV |  |
| AC-HOME-11-2 | HOME-11 | Phase 3 | Run 2 | 7 Targeted tests passed | Run 2: partly; automated passes | phone only |  |
| AC-HOME-11-3 | HOME-11 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-11-4 | HOME-11 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-11-5 | HOME-11 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-11-6 | HOME-11 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-12-1 | HOME-12 | Run 3 (added) | Run 3 | 7 Targeted tests passed | Run 3 H1, merged; automated order tests pass in the full suite at e9ee1068 | television look on the Fire TV (physical) |  |
| AC-HOME-12-2 | HOME-12 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 H1, merged; full suites passed at e9ee1068 (VERIFICATION.md) |  |  |
| AC-HOME-12-3 | HOME-12 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 H1, merged; full suites passed at e9ee1068 (VERIFICATION.md) |  |  |
| AC-HOME-12-4 | HOME-12 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 H1, merged; full suites passed at e9ee1068 (VERIFICATION.md) |  |  |
| AC-HOME-12-5 | HOME-12 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 H1, merged; full suites passed at e9ee1068 (VERIFICATION.md) |  |  |
| AC-HOME-12-6 | HOME-12 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 H1, merged; full suites passed at e9ee1068 (VERIFICATION.md) |  |  |
| AC-HOME-12-7 | HOME-12 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 H1, merged; full suites passed at e9ee1068 (VERIFICATION.md) |  |  |
| AC-SEARCH-01-1 | SEARCH-01 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: P: on the phone each visit waited for the suggestions, 84 ms in the median, 187 ms at most; now 0 ms |  |  |
| AC-SEARCH-01-2 | SEARCH-01 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `KeptPageUiTest.searchOffersWhatItKnowsAtOnce` |  |  |
| AC-SEARCH-01-3 | SEARCH-01 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `everyCountIsWhatChoosingItFindsAndNoSuggestionFindsNothing` |  |  |
| AC-SEARCH-01-4 | SEARCH-01 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aPageIsRenewedNoMoreOftenThanItSays` |  |  |
| AC-SEARCH-02-1 | SEARCH-02 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-02-2 | SEARCH-02 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-02-3 | SEARCH-02 | Phase 3 | Run 2 | 8 Consolidated automated passed | `SearchOfferNewProfileTest`: CI run 51098574998, 2026-12-22, `491c302c`, passed on Windows and Ubuntu | — |  |
| AC-SEARCH-02-4 | SEARCH-02 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-03-1 | SEARCH-03 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PhoneSearchTest.theFieldStaysInReachAndAScrollPutsTheKeyboardAway` |  |  |
| AC-SEARCH-03-2 | SEARCH-03 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: the same test; E: `PhoneSearchOnDeviceTest` |  |  |
| AC-SEARCH-03-3 | SEARCH-03 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `SearchDesignTest.downFromTheFieldIsTheFirstResultByKeyboardAndController` |  |  |
| AC-SEARCH-04-1 | SEARCH-04 | Phase 3 | Run 2 | 8 Consolidated automated passed | The list runs in CI: [CI run 51090399045](https://github.com/Rifaque/reflux/actions/runs/51090399045), 2026-12-22, `9e52de12`, passed on Windows and Ubuntu | — |  |
| AC-SEARCH-04-2 | SEARCH-04 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-04-3 | SEARCH-04 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-04-4 | SEARCH-04 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-05-1 | SEARCH-05 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Research required; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; Whether and from whom, [D-52](DECISIONS.md#pending-decisions |
| AC-SEARCH-05-2 | SEARCH-05 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Research required; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; Whether and from whom, [D-52](DECISIONS.md#pending-decisions |
| AC-SEARCH-05-3 | SEARCH-05 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Research required; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; Whether and from whom, [D-52](DECISIONS.md#pending-decisions |
| AC-SEARCH-05-4 | SEARCH-05 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Research required; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; Whether and from whom, [D-52](DECISIONS.md#pending-decisions |
| AC-SEARCH-06-1 | SEARCH-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `threeResultsAreInSightWhileTypingWithTheMiniPlayerOpen`; P: five in sight, on a wider phone |  |  |
| AC-SEARCH-06-2 | SEARCH-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `backClearsTheSearchAndThenLeaves` |  |  |
| AC-SEARCH-06-3 | SEARCH-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: P: `PhoneSearchOnDeviceTest` on the Nothing Phone (2a): none of the film over the page while typing, |  |  |
| AC-SEARCH-07-1 | SEARCH-07 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-07-2 | SEARCH-07 | Phase 3 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `SearchEpisodeLayoutTest.enterOnAnEpisodeOpensItsSeason` (keyboard) with the earlier touch and pointer tests | Remote |  |
| AC-SEARCH-07-3 | SEARCH-07 | Phase 3 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: b22 `Back from an episode keeps the query and the place` |  |  |
| AC-SEARCH-07-4 | SEARCH-07 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-07-5 | SEARCH-07 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-07-6 | SEARCH-07 | Phase 3 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `stillsOfSixteenByNineAndFourByThreeAreNeverStretchedAndTheCardKeepsItsSize` |  |  |
| AC-SEARCH-07-7 | SEARCH-07 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-07-8 | SEARCH-07 | Phase 3 | Run 2 | 11 Deferred / superseded with approval | Not met by decision D-65 (no new picture provider) |  | D-65 |
| AC-SEARCH-07-9 | SEARCH-07 | Phase 3 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `filmsShowsAndEpisodesAreLaidOutAtSixSizes` (overlap judged on placed cards; renders looked at) |  | D-82 (taken) |
| AC-DETAIL-01-1 | DETAIL-01 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DETAIL-01-2 | DETAIL-01 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DETAIL-01-3 | DETAIL-01 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DETAIL-01-4 | DETAIL-01 | Phase 3 | Run 2 | 8 Consolidated automated passed | `GridFocusKeptTest`, `HomeFocusTest` names it; passed in CI 51114077699 on `b20f2f06`, Ubuntu and Windows |  |  |
| AC-DETAIL-02-1 | DETAIL-02 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `MoreLikeThisTest`; the consistency the developer asked for is B-216, Run 3 |  |  |
| AC-DETAIL-02-2 | DETAIL-02 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `MoreLikeThisTest`; the consistency the developer asked for is B-216, Run 3 |  |  |
| AC-DETAIL-02-3 | DETAIL-02 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `MoreLikeThisTest`; the consistency the developer asked for is B-216, Run 3 |  |  |
| AC-DETAIL-03-1 | DETAIL-03 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PortraitTest.everyShapeKeepsTheUpperMiddleAndAPosterIsUncut` |  |  |
| AC-DETAIL-03-2 | DETAIL-03 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PortraitTest` |  |  |
| AC-DETAIL-04-1 | DETAIL-04 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DETAIL-04-2 | DETAIL-04 | Phase 3 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `DetailsPhoneCriteriaTest.atTwiceTheTextTheRowGrowsAndNothingOverlaps` |  |  |
| AC-DETAIL-04-3 | DETAIL-04 | Phase 3 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `DetailsPhoneCriteriaTest.downloadStateIsReadAndChangedWithoutLeavingTheList` | FR-01: cause found (a 40 dp layout shift under the finger) and fixed in `295147dd`, JVM evidence; that fix held the whole page and regressed B-209, corrected in `af9f791b` (JVM). Phone walk `EpisodeListOnDeviceTest` written (`d6729240`), not yet run |  |
| AC-DETAIL-04-4 | DETAIL-04 | Phase 3 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-29, the criterion changed with the list: `DetailsPhoneCriteriaTest.anOpenDescriptionStaysOpenAfterARotation` keeps the sheet open. `PhoneCriteriaOnDeviceTest` the same on a phone (**physical**) | — |  |
| AC-DETAIL-05-1 | DETAIL-05 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `SeasonSwitchTest`, `SeasonChoiceTest` |  |  |
| AC-DETAIL-05-2 | DETAIL-05 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `SeasonSwitchTest`, `SeasonChoiceTest` |  |  |
| AC-DETAIL-05-3 | DETAIL-05 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `SeasonSwitchTest`, `SeasonChoiceTest` |  |  |
| AC-DETAIL-05-4 | DETAIL-05 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `SeasonSwitchTest`, `SeasonChoiceTest` |  |  |
| AC-DETAIL-05-5 | DETAIL-05 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `SeasonSwitchTest`, `SeasonChoiceTest` |  |  |
| AC-DETAIL-06-1 | DETAIL-06 | Run 3 (added) | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `SeasonSideRoomTest.theRoomNamesTheSeasonShown` |  |  |
| AC-DETAIL-06-2 | DETAIL-06 | Run 3 (added) | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `aWideWindowHasTheRoomBesideTheEpisodesAndTheFirstOneInView`, `theRoomStaysBesideTheEpisodesWhileThePageScrolls` |  |  |
| AC-DETAIL-06-3 | DETAIL-06 | Run 3 (added) | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `belowThatWidthThereIsNoRoomAndNothingOverflows` |  |  |
| AC-DETAIL-06-4 | DETAIL-06 | Run 3 (added) | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `nothingInTheRoomTakesFocus` | A remote walk |  |
| AC-DETAIL-06-5 | DETAIL-06 | Run 3 (added) | Beta 4 Phase 2 (2026-12-19) | 10 Complete | `DetailsRenderTest.twentySeasonsLongTitlesAtEverySize`, `SeasonSideRoomTest`, every picture reviewed: [VERIFICATION.md](../verification/VERIFICATION.md), 2026-12-23 | — |  |
| AC-PLAY-01-1 | PLAY-01 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 12 Blocked | 2026-12-19: settings and engine options built (passthrough per format, HDR output), off until chosen | Equipment: a named receiver, an HDR display, the Fire TV with a receiver | Hardware, [D-38](../decisions/DECISIONS.md#beta-4-programme) |
| AC-PLAY-01-2 | PLAY-01 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `anOutputThatDidNotTakeTheChosenFormatIsSaidOnceAndPlaybackGoesOn` | On a real refusing output | Hardware, [D-38](../decisions/DECISIONS.md#beta-4-programme) |
| AC-PLAY-01-3 | PLAY-01 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `CapabilityFactsTest`: passthrough is "stated no" until a playback shows it |  | Hardware, [D-38](../decisions/DECISIONS.md#beta-4-programme) |
| AC-PLAY-02-1 | PLAY-02 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 12 Blocked | 2026-12-19: settings and engine options built (passthrough per format, HDR output), off until chosen | Equipment: a named receiver, an HDR display, the Fire TV with a receiver | [D-38](../decisions/DECISIONS.md#beta-4-programme) |
| AC-PLAY-02-2 | PLAY-02 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `theChosenFormatsReachTheEngineAndTheSpeedTakesThemAwayAndBack` | On the Fire TV with a receiver | [D-38](../decisions/DECISIONS.md#beta-4-programme) |
| AC-PLAY-03-1 | PLAY-03 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 12 Blocked | 2026-12-19: settings and engine options built (passthrough per format, HDR output), off until chosen | Equipment: a named receiver, an HDR display, the Fire TV with a receiver | [D-38](../decisions/DECISIONS.md#beta-4-programme) (display); Linux acce |
| AC-PLAY-03-2 | PLAY-03 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 12 Blocked | 2026-12-19: settings and engine options built (passthrough per format, HDR output), off until chosen | Equipment: a named receiver, an HDR display, the Fire TV with a receiver | [D-38](../decisions/DECISIONS.md#beta-4-programme) (display); Linux acce |
| AC-PLAY-03-3 | PLAY-03 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 10 Complete | AppImage of `d84ce3c4`, Ubuntu QA VM, 2026-12-22 (VERIFICATION.md): "HDR, shown as SDR on this screen" |  | [D-38](../decisions/DECISIONS.md#beta-4-programme) (display); Linux acce |
| AC-PLAY-04-1 | PLAY-04 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Missing; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; The default and what may continue, [D-27](DECISIONS.md#pendi |
| AC-PLAY-04-2 | PLAY-04 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Missing; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; The default and what may continue, [D-27](DECISIONS.md#pendi |
| AC-PLAY-04-3 | PLAY-04 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Missing; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; The default and what may continue, [D-27](DECISIONS.md#pendi |
| AC-PLAY-05-1 | PLAY-05 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Partially implemented | Not built (was level 4); after Beta 4. build and verify | D-86 |
| AC-PLAY-05-2 | PLAY-05 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Partially implemented | Not built (was level 4); after Beta 4. build and verify | D-86 |
| AC-PLAY-06-1 | PLAY-06 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Partially implemented | Not built (was level 4); after Beta 4. build and verify | D-86 |
| AC-PLAY-06-2 | PLAY-06 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Partially implemented | Not built (was level 4); after Beta 4. build and verify | D-86 |
| AC-PLAY-07-1 | PLAY-07 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Partially implemented | Not built (was level 4); after Beta 4. build and verify | D-86 |
| AC-PLAY-07-2 | PLAY-07 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Partially implemented | Not built (was level 4); after Beta 4. build and verify | D-86 |
| AC-PLAY-07-3 | PLAY-07 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Partially implemented | Not built (was level 4); after Beta 4. build and verify | D-86 |
| AC-PLAY-08-1 | PLAY-08 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Missing; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; The libmpv build, [D-26](../decisions/DECISIONS.md#beta-4-programme) |
| AC-PLAY-08-2 | PLAY-08 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Missing; researched in Run 3 (run-3/) | Not built (was level 2); after Beta 4. build and verify | D-86; The libmpv build, [D-26](../decisions/DECISIONS.md#beta-4-programme) |
| AC-PLAY-09-1 | PLAY-09 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: engine `pictureControlsReachTheEngineAndOneResetBringsThemBack`, `MpvPictureTest`, `PictureMenuTest` | Desktop only; Android has aspect, fill and zoom |  |
| AC-PLAY-09-2 | PLAY-09 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: engine `deinterlacingIsSwitchedOnForAnInterlacedFile` | Combing judged by eye on a real interlaced file |  |
| AC-PLAY-09-3 | PLAY-09 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: engine `pictureControlsReachTheEngineAndOneResetBringsThemBack`, `MpvPictureTest`, `PictureMenuTest` | Desktop only; Android has aspect, fill and zoom |  |
| AC-PLAY-10-1 | PLAY-10 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: engine `chapterStepsLandOnEachChapterWithin100Ms` (desktop, real libmpv) | Android 500 ms not measured |  |
| AC-PLAY-11-1 | PLAY-11 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `PlaybackDepthTest.aKeptLanguage...`, `PlaybackDepthSessionTest.aSoundChosenInOneEpisodeHoldsInTheNext...` | Direct play only; not applied to a converted or transcoded plan |  |
| AC-PLAY-11-2 | PLAY-11 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `PlaybackDepthTest.aKeptLanguage...`, `PlaybackDepthSessionTest.aSoundChosenInOneEpisodeHoldsInTheNext...` | Direct play only; not applied to a converted or transcoded plan |  |
| AC-PLAY-12-1 | PLAY-12 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: engine `aFileWithTwoPicturesOffersBothAndSwitches`, ui `aFileWithTwoPicturesOffersTheListAndSwitches` | Android engine not exercised |  |
| AC-PLAY-13-1 | PLAY-13 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: engine `eachSpeedKeepsTheDurationAndThePitchOfATone` (7 speeds, real libmpv) | Android engine not exercised |  |
| AC-PLAY-14-1 | PLAY-14 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: core and mpv `CapabilityFactsTest` (7, 6) |  |  |
| AC-PLAY-14-2 | PLAY-14 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: engine `afterAPlaybackTheEngineNamesItsOutputs`, `PlaybackDepthSessionTest.thePlaybackDetailsSay...` |  |  |
| AC-PLAY-15-1 | PLAY-15 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `PlaybackDepthSessionTest.noNewControlIsAButtonOnTheBar`, `PlayerControlsTest`, `PlayerChromeLayoutTest` on the merged tree |  |  |
| AC-PLAY-16-1 | PLAY-16 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 P1/P2, merged; full suites at e9ee1068 |  |  |
| AC-PLAY-16-2 | PLAY-16 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 P1/P2, merged; full suites at e9ee1068 |  |  |
| AC-PLAY-16-3 | PLAY-16 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 P1/P2, merged; full suites at e9ee1068 |  |  |
| AC-PLAY-16-4 | PLAY-16 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 P1/P2, merged; full suites at e9ee1068 |  |  |
| AC-PLAY-16-5 | PLAY-16 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 P1/P2, merged; full suites at e9ee1068 |  |  |
| AC-PLAY-16-6 | PLAY-16 | Run 3 (added) | Run 3 | 7 Targeted tests passed | Run 3 P1/P2; automated only | Fire TV remote and a physical Windows keyboard in fullscreen (B-207, B-208) |  |
| AC-SUB-01-1 | SUB-01 | Phase 6 | Not yet run | 8 Consolidated automated passed | 2026-12-23: seen in a capture of the screen on the phone and tablet emulators (`PhoneCriteriaOnDeviceTest`) | The same on the Fire TV |  |
| AC-SUB-02-1 | SUB-02 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Implemented, needs refinement | Not built (was level 4); after Beta 4. build and verify | D-86 |
| AC-SUB-03-1 | SUB-03 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | 2026-12-19: desktop `theSubtitleDelayMovesByTenthsAndTheNextFileStartsWithNone` | Not built (was level 4); after Beta 4. Android (Media3 draws cues) has no delay: not met on both engines | D-86 |
| AC-SUB-03-2 | SUB-03 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: engine and `theDelayIsShownInAdvancedWhileNotZeroAndTheNextTitleStartsWithNone` |  |  |
| AC-SUB-04-1 | SUB-04 | Phase 6 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `SubtitlePlacementTest` (2) on the merged tree | Each form factor on a device |  |
| AC-SUB-04-2 | SUB-04 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Implemented, needs refinement | Not built (was level 4); after Beta 4. build and verify | D-86 |
| AC-BG-01-1 | BG-01 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `aCrashBetweenFindingAndTellingLosesNothingAndRepeatsNothing`, `aCrashBetweenReadingAndWritingWhatWasFoundFindsItAgain`, `twoRunsAtOnceTellOnce` |  | None for the engine; intervals are [D-30](DECISIONS.md#pendi |
| AC-BG-01-2 | BG-01 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `theFirstPassAndWhatWasThereAreSilent`, `MonitorMigrationTest` (format-8 library), `aSourceAwayForHoursIsToldOnceAndItsReturnOnce` |  | None for the engine; intervals are [D-30](DECISIONS.md#pendi |
| AC-BG-01-3 | BG-01 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 8 Consolidated automated passed | `MonitorRunnerTest` names it; passed in CI 51114077699 on `b20f2f06`, Ubuntu and Windows |  | None for the engine; intervals are [D-30](DECISIONS.md#pendi |
| AC-BG-01-4 | BG-01 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `twoProcessesAreKeptApartByTheLock` (wait under 5 s) | Cancel mid-scan through a real second process untested | None for the engine; intervals are [D-30](DECISIONS.md#pendi |
| AC-BG-02-1 | BG-02 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 9 Physical verified | A film added while Reflux was closed was told on the Pad 7 after 2 h 7 min (2026-12-23) and on the phone after 2 h 20 min (2026-12-24), both physical (VERIFICATION.md) | — | [D-30](../decisions/DECISIONS.md#beta-4-programme) |
| AC-BG-02-2 | BG-02 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-23: after a forced stop the check is gone; the next start schedules it again and finds what was added, on the phone emulator (VERIFICATION.md) | Phone (2a) and Pad 7 with a test server, delay recorded; HyperOS battery rules | [D-30](../decisions/DECISIONS.md#beta-4-programme) |
| AC-BG-03-1 | BG-03 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 10 Complete | Windows 11 VM: the task's own half-hour trigger, one film told: [VERIFICATION.md](../verification/VERIFICATION.md), 2026-12-23 | — | Scheduled run or a tray process, [D-28](DECISIONS.md#pending |
| AC-BG-03-2 | BG-03 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 10 Complete | Windows 11 VM: no task after turning it off, nor after uninstalling: [VERIFICATION.md](../verification/VERIFICATION.md), 2026-12-23 | — | Scheduled run or a tray process, [D-28](DECISIONS.md#pending |
| AC-BG-04-1 | BG-04 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 10 Complete | `.deb` of `d84ce3c4`, Ubuntu QA VM, 2026-12-22 (VERIFICATION.md): the notification is in GNOME's list with its icon |  | [D-28](../decisions/DECISIONS.md#beta-4-programme) |
| AC-BG-04-2 | BG-04 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 10 Complete | Eight scheduled checks with the keyring locked, Ubuntu VM: [VERIFICATION.md](../verification/VERIFICATION.md), "A locked keyring", 2026-12-23 | — | [D-28](../decisions/DECISIONS.md#beta-4-programme) |
| AC-BG-04-3 | BG-04 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 10 Complete | 2026-12-22, Ubuntu 26.04 VM, `.deb` of `491c302c`: turned off in Settings, no unit file and no timer remained; `MonitorScheduleTest` | — | [D-28](../decisions/DECISIONS.md#beta-4-programme) |
| AC-BG-05-1 | BG-05 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 10 Complete | Google TV emulator: `WatchNextOnDeviceTest.anEpisodeTheBackgroundCheckFindsReachesTheRow`, 2026-12-23 | — |  |
| AC-BG-05-2 | BG-05 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-23: Google TV takes the notification and shows it nowhere (emulator; VERIFICATION.md); Settings promises none | What Fire TV does, recorded |  |
| AC-BG-06-1 | BG-06 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `aPassWithoutChangesAsksOnlyTheSignal`, `aServerThatNeverMovesItsCounterIsStillNoticedAtTheSlowerPace`, `aSourceWithNoSignalIsReadWholeAtTheSlowerPace` (fixture) | No real source implements `ChangeSignalSource` yet: Jellyfin, Plex, SMB, WebDAV are read whole every 2 h |  |
| AC-BG-06-2 | BG-06 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `aPassWithoutChangesAsksOnlyTheSignal`, `aServerThatNeverMovesItsCounterIsStillNoticedAtTheSlowerPace`, `aSourceWithNoSignalIsReadWholeAtTheSlowerPace` (fixture) | No real source implements `ChangeSignalSource` yet: Jellyfin, Plex, SMB, WebDAV are read whole every 2 h |  |
| AC-NOTIF-01-1 | NOTIF-01 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 6 Compiled, not adequately tested | 2026-12-19: `NewsText`; Android channel, Windows toast, Linux notify-send built; scripts checked in `MonitorScheduleTest` | Seen on Phone (2a), Pad 7, Windows, Ubuntu VM | Notifications for profiles with a PIN, [D-29](DECISIONS.md#p |
| AC-NOTIF-01-2 | NOTIF-01 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `aBlockedSystemStillFillsTheHistory`, `NotificationsUiTest.aBlockedSystemIsSaidInSettings` |  | Notifications for profiles with a PIN, [D-29](DECISIONS.md#p |
| AC-NOTIF-02-1 | NOTIF-02 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `aWholeSeasonAndFortyFilmsAndACopyOfWhatIsHeld`, `oneNewEpisodeIsOneNotificationWithTheSpecifiedWords` |  |  |
| AC-NOTIF-02-2 | NOTIF-02 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `aWholeSeasonAndFortyFilmsAndACopyOfWhatIsHeld`, `oneNewEpisodeIsOneNotificationWithTheSpecifiedWords` |  |  |
| AC-NOTIF-03-1 | NOTIF-03 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 9 Physical verified | 2026-12-19: `DownloadNewsTest`, `MonitorRunnerTest.aFinishedDownloadIsToldOnceWithoutAPass` and three more. 2026-12-23, Nothing Phone (2a), physical, a test build of `36d845f6`: a download that finished with Reflux out of sight was told once, and a tap opened and played the film ([VERIFICATION.md](../verification/VERIFICATION.md#the-phone-and-the-pad-7-physical-2026-12-23)) | — |  |
| AC-NOTIF-03-2 | NOTIF-03 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `DownloadNewsTest` (reasons in words, Try again names its download), `MonitorRunnerTest.aFailedDownloadNamesItsReason` | Phone (2a) check: background download notified once, tap opens the film; failure Try again |  |
| AC-NOTIF-04-1 | NOTIF-04 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `aSourceAwayForHoursIsToldOnceAndItsReturnOnce`, `leavingTheNetworkIsNotOneMessagePerSource` |  |  |
| AC-NOTIF-04-2 | NOTIF-04 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `aSourceAwayForHoursIsToldOnceAndItsReturnOnce`, `leavingTheNetworkIsNotOneMessagePerSource` |  |  |
| AC-NOTIF-05-1 | NOTIF-05 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `aDayWithoutOpeningRefluxMakesGroupedMessages` |  |  |
| AC-NOTIF-05-2 | NOTIF-05 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 10 Complete | Google TV emulator (Android 16): the second episode an hour later changed the same notification: [VERIFICATION.md](../verification/VERIFICATION.md), 2026-12-23 | — |  |
| AC-NOTIF-06-1 | NOTIF-06 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `nothingRunsBeforeTheViewerTurnsItOn`, `turningItOffSchedulesNothing`, `aMutedSourceGivesNoMessageAndStillAppearsInTheHistory`, `twoProfilesHaveTheirOwnChoicesAndHistories`; `NotificationsUiTest` 4/4 | Quiet hours are fixed at 22:00 to 07:00 (no picker) | [D-29](../decisions/DECISIONS.md#beta-4-programme), [D-30](DECISIONS.md# |
| AC-NOTIF-06-2 | NOTIF-06 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `nothingRunsBeforeTheViewerTurnsItOn`, `turningItOffSchedulesNothing`, `aMutedSourceGivesNoMessageAndStillAppearsInTheHistory`, `twoProfilesHaveTheirOwnChoicesAndHistories`; `NotificationsUiTest` 4/4 | Quiet hours are fixed at 22:00 to 07:00 (no picker) | [D-29](../decisions/DECISIONS.md#beta-4-programme), [D-30](DECISIONS.md# |
| AC-NOTIF-06-3 | NOTIF-06 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `nothingRunsBeforeTheViewerTurnsItOn`, `turningItOffSchedulesNothing`, `aMutedSourceGivesNoMessageAndStillAppearsInTheHistory`, `twoProfilesHaveTheirOwnChoicesAndHistories`; `NotificationsUiTest` 4/4 | Quiet hours are fixed at 22:00 to 07:00 (no picker) | [D-29](../decisions/DECISIONS.md#beta-4-programme), [D-30](DECISIONS.md# |
| AC-NOTIF-07-1 | NOTIF-07 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `NotificationsUiTest.theHistoryListsTheOpenProfilesNewsByDayAndClears`, `theHistoryIsBounded`, `MonitorRunnerTest.clearingTheWatchHistoryClearsTheNews` | Day headings count UTC days |  |
| AC-NOTIF-07-2 | NOTIF-07 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `NotificationsUiTest.theHistoryListsTheOpenProfilesNewsByDayAndClears`, `theHistoryIsBounded`, `MonitorRunnerTest.clearingTheWatchHistoryClearsTheNews` | Day headings count UTC days |  |
| AC-NOTIF-08-1 | NOTIF-08 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Partially implemented | Not built (was level 4); after Beta 4. build and verify | D-86 |
| AC-NOTIF-08-2 | NOTIF-08 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Partially implemented | Not built (was level 4); after Beta 4. build and verify | D-86 |
| AC-DOWN-01-1 | DOWN-01 | Phase 4 | Run 2 | 7 Targeted tests passed | Run 2: partly; automated passes. 2026-12-24, phone, physical: fails out of sight over a VPN (B-287); with the fix, small films finish with and without one, in the signed 90036 and 90037 too | 5 GB with the screen off on both (so far 525 MB, on the Fire TV only) |  |
| AC-DOWN-01-2 | DOWN-01 | Phase 4 | Run 2 | 7 Targeted tests passed | Run 2: partly; automated passes | automated only |  |
| AC-DOWN-01-3 | DOWN-01 | Phase 4 | Run 2 | 7 Targeted tests passed | Run 2: partly; automated passes | automated only |  |
| AC-DOWN-02-1 | DOWN-02 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadsPagesUiTest.theNavigationNamesRunningFailedAndIdle`, `theArcStepsWithMotionReduc |  |  |
| AC-DOWN-02-2 | DOWN-02 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadsPagesUiTest.theNavigationNamesRunningFailedAndIdle`, `theArcStepsWithMotionReduc |  |  |
| AC-DOWN-03-1 | DOWN-03 | Phase 4 | Run 2 | 8 Consolidated automated passed | `DownloadsCriteriaTest` names it; passed in CI 51114077699 on `b20f2f06`, Ubuntu and Windows |  |  |
| AC-DOWN-03-2 | DOWN-03 | Phase 4 | Run 2 | 8 Consolidated automated passed | `OfflineUiTest` names it; passed in CI 51114077699 on `b20f2f06`, Ubuntu and Windows |  |  |
| AC-DOWN-04-1 | DOWN-04 | Phase 4 | Run 2 | 8 Consolidated automated passed | `DownloadsCriteriaTest` names it; passed in CI 51114077699 on `b20f2f06`, Ubuntu and Windows |  |  |
| AC-DOWN-04-2 | DOWN-04 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DOWN-05-1 | DOWN-05 | Phase 4 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `OfflineFoldersTest` (copy on another drive away and back, interrupted move loses no copy) | Desktop only; a real USB drive unplugged and replugged on Windows or Linux; Android removable storage not built |  |
| AC-DOWN-05-2 | DOWN-05 | Phase 4 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `OfflineFoldersTest` (copy on another drive away and back, interrupted move loses no copy) | Desktop only; a real USB drive unplugged and replugged on Windows or Linux; Android removable storage not built |  |
| AC-DOWN-06-1 | DOWN-06 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DOWN-06-2 | DOWN-06 | Phase 4 | Run 2 | 8 Consolidated automated passed | `OfflineUiTest` names it; passed in CI 51114077699 on `b20f2f06`, Ubuntu and Windows |  |  |
| AC-DOWN-06-3 | DOWN-06 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DOWN-07-1 | DOWN-07 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `aShowIsKeptBySeasonAndASeasonGoesWithItsStatedSize` |  |  |
| AC-DOWN-08-1 | DOWN-08 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadRulesTest`, `DownloadsPagesUiTest` |  |  |
| AC-DOWN-08-2 | DOWN-08 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadRulesTest`, `DownloadsPagesUiTest` |  |  |
| AC-DOWN-08-3 | DOWN-08 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadRulesTest`, `DownloadsPagesUiTest` |  |  |
| AC-DOWN-08-4 | DOWN-08 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadRulesTest`, `DownloadsPagesUiTest` |  |  |
| AC-DOWN-09-1 | DOWN-09 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `aThousandRandomStatesNeverRemoveACopyOnePersonHasNotFinished` |  |  |
| AC-DOWN-09-2 | DOWN-09 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `aThousandRandomStatesNeverRemoveACopyOnePersonHasNotFinished` |  |  |
| AC-DOWN-09-3 | DOWN-09 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `aThousandRandomStatesNeverRemoveACopyOnePersonHasNotFinished` |  |  |
| AC-DOWN-10-1 | DOWN-10 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadRulesTest` |  |  |
| AC-DOWN-10-2 | DOWN-10 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadRulesTest` |  |  |
| AC-DOWN-10-3 | DOWN-10 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadRulesTest` |  |  |
| AC-DOWN-11-1 | DOWN-11 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DOWN-11-2 | DOWN-11 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DOWN-11-3 | DOWN-11 | Phase 4 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `OfflineFoldersTest.breakingOffTheNewDownloadLeavesTheOldCopyPlayable` |  |  |
| AC-DOWN-12-1 | DOWN-12 | Phase 4 | Run 2 | 7 Targeted tests passed | Run 2: partly; automated passes | Run 1's only |  |
| AC-DOWN-12-2 | DOWN-12 | Phase 4 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `OfflineFoldersTest.onThisDeviceListsExactlyTheWorksWithAFinishedCopy`, `OfflineUiTest.onThisDeviceNarrowsMoviesToWhatHasAFinishedCopy` |  |  |
| AC-DOWN-12-3 | DOWN-12 | Phase 4 | Run 2 | 8 Consolidated automated passed | `WatchHandoffTest`: CI run 51098574998, 2026-12-22, `491c302c`, passed on Windows and Ubuntu | — |  |
| AC-PROF-01-1 | PROF-01 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `oneFunctionRemovesAGuestWhollyAndNoRowOfAnyTableNamesItAfterwards`, `theNextStartRemovesA |  |  |
| AC-PROF-01-2 | PROF-01 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `oneFunctionRemovesAGuestWhollyAndNoRowOfAnyTableNamesItAfterwards`, `theNextStartRemovesA |  |  |
| AC-PROF-01-3 | PROF-01 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `oneFunctionRemovesAGuestWhollyAndNoRowOfAnyTableNamesItAfterwards`, `theNextStartRemovesA |  |  |
| AC-PROF-02-1 | PROF-02 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `ProfileIsolationTest.theScanFailsWhenAQueryForgetsTheHiddenSourcesOrTheViewOfTheProfile` |  |  |
| AC-PROF-02-2 | PROF-02 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `ProfileIsolationTest.theScanFailsWhenAQueryForgetsTheHiddenSourcesOrTheViewOfTheProfile` |  |  |
| AC-PROF-03-1 | PROF-03 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadsPagesUiTest.aProfileNeverSeesAnotherProfilesPrivateCopyAndKeepsASharedOneToo` |  |  |
| AC-PROF-03-2 | PROF-03 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadsPagesUiTest.aProfileNeverSeesAnotherProfilesPrivateCopyAndKeepsASharedOneToo` |  |  |
| AC-PROF-04-1 | PROF-04 | Phase 4 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `ProfileCriteriaTest` (FakePlayer and `PlaybackPlanner.audioIndex`) | Real libmpv and Media3 |  |
| AC-PROF-04-2 | PROF-04 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-PROF-05-1 | PROF-05 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-PROF-05-2 | PROF-05 | Phase 4 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: b22 `an upgrade from Beta 3 changes no setting` |  |  |
| AC-PROF-06-1 | PROF-06 | Phase 4 | Run 2 | 8 Consolidated automated passed | `EverydayCriteriaTest` names it; passed in CI 51114077699 on `b20f2f06`, Ubuntu and Windows |  |  |
| AC-PROF-06-2 | PROF-06 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-PROF-07-1 | PROF-07 | Phase 4 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `ArtworkChoiceAndLockTest.theIdleLockIsDueAfterTheIdleTimeAndNeverWhilePlaying`; wired in the shell | No AppState-level test of the watch; device check |  |
| AC-PROF-07-2 | PROF-07 | Phase 4 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | 2026-12-19: Android 13+ hides a PIN profile from recents (compiled) | Not built (was level 4); after Beta 4. Desktop Alt-Tab and taskbar previews not built; Android 12 and earlier none; Phone (2a) check | D-86 |
| AC-PROF-07-3 | PROF-07 | Phase 4 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `ProfilesTest`/b22 `the PIN back-off goes on after a restart` |  |  |
| AC-PROF-08-1 | PROF-08 | Phase 4 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Not built (D-85 left it open) | Not built (was level 1); after Beta 4. The developer's decision: a ratings ceiling in 1.0 or not; then a measurement on two real libraries | D-86; PROF-08 |
| AC-PROF-08-2 | PROF-08 | Phase 4 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Not built (D-85 left it open) | Not built (was level 1); after Beta 4. The developer's decision: a ratings ceiling in 1.0 or not; then a measurement on two real libraries | D-86; PROF-08 |
| AC-PROF-09-1 | PROF-09 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `ProfileIsolationTest.everyTableSaysWhoseItIs`, `aTableThatSaysNothingIsSeen` |  |  |
| AC-PROF-09-2 | PROF-09 | Phase 0 | Run 1 | 7 Targeted tests passed | Run 1: Partly met. A: `ProfileWalkTest`, all pages at four sizes; it found B-197. P: [walked on the Fire TV Stick](../../../verification/VE | carried by Run 1's closure into Run 2; in no later record |  |
| AC-PROF-10-1 | PROF-10 | Phase 4 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `ProfileCriteriaTest.aProfileWithoutTheRoleReachesNoDevicePageByAnyRoute` |  |  |
| AC-PROF-10-2 | PROF-10 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-PERS-01-1 | PERS-01 | Phase 4 | Beta 4 scope (2026-12-20) | 7 Targeted tests passed | 2026-12-28: all four choices applied (B-346); `LibraryLookTest`, `ProfileChoicesTest.everyPosterSizeFitsWholeColumnsAtTheSixWidths` | Rendered at four widths, not six | D-86; B-346 |
| AC-PERS-01-2 | PERS-01 | Phase 4 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `ProfileChoicesTest.theDefaultLooksExactlyLikeToday` |  |  |
| AC-PERS-02-1 | PERS-02 | Phase 4 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `ArtworkChoiceAndLockTest.aChosenPosterSurvivesARefreshAndARestartAndCanBeReset`; Choose artwork on a work's page (`IdentifyUiTest.chooseArtworkOpensOverTheFilmsPageAndDoneClosesIt`) | A real process restart |  |
| AC-PERS-03-1 | PERS-03 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | 2026-12-19: `KeyBindings` (19 commands, conflicts, reserved keys, reset); `KeyBindingsTest` | Not built (was level 4); after Beta 4. Not wired to input or hints; no Settings page; `Key` has few letters | D-86 |
| AC-PERS-03-2 | PERS-03 | Phase 7 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `KeyBindingsTest` property test: no change loses movement, choosing or going back |  |  |
| AC-PERS-04-1 | PERS-04 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Partially implemented | Not built (was level 4); after Beta 4. build and verify | D-86 |
| AC-PERS-04-2 | PERS-04 | Phase 6 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Partially implemented | Not built (was level 4); after Beta 4. build and verify | D-86 |
| AC-PERS-05-1 | PERS-05 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | 2026-12-19: `AppBehaviour` model, defaults stored as nothing; `AppBehaviourTest` | Not built (was level 4); after Beta 4. Not wired to settings or behaviour | D-86; [D-28](../decisions/DECISIONS.md#beta-4-programme) |
| AC-PERS-06-1 | PERS-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `SettingsTest.everySettingHasItsPlaceAndItsNameFindsItFirst` |  |  |
| AC-PERS-06-2 | PERS-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: the same test |  |  |
| AC-PERS-06-3 | PERS-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aRemoteReachesEveryRow` |  |  |
| AC-UPD-01-1 | UPD-01 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `FeedVerifierTest`, `UpdateCheckerTest` |  | Key custody and the place of urgency, [D-37](DECISIONS.md#pe |
| AC-UPD-01-2 | UPD-01 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 8 Consolidated automated passed | `release-data.mjs` runs `release_feed.py check` and stops the build; `release-data.test.mjs` passed in [CI run 51090399045](https://github.com/Rifaque/reflux/actions/runs/51090399045), 2026-12-22, `9e52de12` | — |  |
| AC-UPD-02-1 | UPD-02 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2027-01-02: `UpdateControllerTest.turnedOffRefluxAsksNothingByItselfButThePersonStillCan` | A recorded run on a platform | Asked once or only in Settings, [D-37](DECISIONS.md#pending- |
| AC-UPD-02-2 | UPD-02 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `ReleaseVersionTest.theVersioningPolicysOrderHolds` |  | Asked once or only in Settings, [D-37](DECISIONS.md#pending- |
| AC-UPD-03-1 | UPD-03 | Phase 8 | Beta 6 (2027-01-02) | 7 Targeted tests passed | 2027-01-02: an update in a Windows VM, a changed setting kept; no sources or places were in it: [VM runs](../verification/VERIFICATION.md#updates-from-inside-reflux-in-two-vms-2027-01-02) | An update from a published build |  |
| AC-UPD-03-2 | UPD-03 | Phase 8 | Beta 6 (2027-01-02) | 7 Targeted tests passed | 2027-01-02: Setup cancelled and a held file in a Windows VM: [VM runs](../verification/VERIFICATION.md#updates-from-inside-reflux-in-two-vms-2027-01-02) | An update from a published build |  |
| AC-UPD-03-3 | UPD-03 | Phase 8 | Beta 6 (2027-01-02) | 7 Targeted tests passed | 2027-01-02: `UpdateDownloadsTest.whatIsNotThePublishedFileIsDeletedAndNeverReady`, and in a Windows VM: [VM runs](../verification/VERIFICATION.md#updates-from-inside-reflux-in-two-vms-2027-01-02) | An update from a published build |  |
| AC-UPD-04-1 | UPD-04 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `eachLinuxFormatShowsItsOwnFileAndCommand`, `linuxFormatsAreToldApartByTheirDistribution` | Checked in the containers |  |
| AC-UPD-05-1 | UPD-05 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 9 Physical verified | 2026-12-19: store builds say who updates them and ask no network (`aStoreBuildNeverAsksTheNetwork`). 2026-12-23, Pad 7, physical: Google Play updated its Beta 3 to 90035 with the library, places, downloads, sign-in and settings kept; 2026-12-24, phone, physical: the same ([VERIFICATION.md](../verification/VERIFICATION.md#the-upgrade-on-the-phone-and-the-pad-7-physical)) | — | Confirm not using the library, [D-37](DECISIONS.md#pending-d |
| AC-UPD-06-1 | UPD-06 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 9 Physical verified | 2026-12-24: the store's Beta 3 to the signed 90036 through the Appstore, on the Fire TV Stick; library and place kept (VERIFICATION.md) | — |  |
| AC-UPD-07-1 | UPD-07 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `ReleaseVersionTest.aTableOfCurrentVersionAndChannelGivesTheExpectedOffer` (12 rows) |  |  |
| AC-UPD-08-1 | UPD-08 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `test_a_patch_with_another_library_format_is_refused` | The `libraryFormat` advisory field has no real source yet |  |
| AC-UPD-08-2 | UPD-08 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `UpdateControllerTest.eachKindSaysItsOwnThing`, `aPreReleaseIsMarkedAsOne` |  |  |
| AC-UPD-09-1 | UPD-09 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `LibraryBackupTest.aProcessThatEndsInTheMiddleLeavesWhatThereWas`, `aChangeThatFailsAtAnyStepLeav |  |  |
| AC-UPD-09-2 | UPD-09 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: VM: the copy opened by the published Beta 3 in the Linux VM,  |  |  |
| AC-UPD-09-3 | UPD-09 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `withTooLittleRoomNothingStartsAndWhatIsNeededIsSaid` |  |  |
| AC-UPD-09-4 | UPD-09 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aDamagedCopyStopsTheChangeBeforeItBegins` |  |  |
| AC-UPD-10-1 | UPD-10 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `UpdateControllerTest.anUpgradeIsNoticedOnceAndANewInstallationNever`; the line is in Settings and under Home's hero |  |  |
| AC-UPD-10-2 | UPD-10 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `ChangelogTest` (desktop resource from CHANGELOG.md) | No test compares the generated resource with the changelog; Android has no What's new text |  |
| AC-UPD-11-1 | UPD-11 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2027-01-02: `UpdateControllerTest.aSecurityFixSaysSo`, `UpdateCheckerTest.aNoticeIsShownOnceAWeekForEachVersion`; it stands in Settings until it is installed |  |  |
| AC-UPD-11-2 | UPD-11 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2027-01-02: `UpdateControllerTest.aSecurityFixSaysSo`, `UpdateCheckerTest.aNoticeIsShownOnceAWeekForEachVersion`; nothing can be skipped: a notice comes back after a week, of any version |  |  |
| AC-UPD-12-1 | UPD-12 | Phase 0 | Run 1 | 7 Targeted tests passed | The workflow and its tests pass; an Android-only candidate was signed and verified on 2026-12-20 (run 50623524690) and published nothing. The Release rehearsal with every package passed on 2026-12-22 (run 51090398757) | The signed candidate with every platform, 90035 |  |
| AC-UPD-12-2 | UPD-12 | Phase 0 | Run 1 | 7 Targeted tests passed | Run 1: Partly met. The number is above Beta 3's (A). VM: [the published Beta 3's library opened by Beta 4](../../../verification/VERIFICATI | carried by Run 1's closure into Run 2; in no later record |  |
| AC-UPD-12-3 | UPD-12 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `tools/release/test_release_workflow.py` |  |  |
| AC-PERF-01-1 | PERF-01 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: P: ten starts each of the published Beta 3 and Beta 4 on the  |  |  |
| AC-PERF-01-2 | PERF-01 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: P: not reproduced: Beta 4 2,141 ms and Beta 3 2,154 ms in the median. Conditions: files in the syste |  |  |
| AC-PERF-02-1 | PERF-02 | Phase 7 | Beta 4 Phase 2 (2026-12-19) | 8 Consolidated automated passed | 2026-12-23: PERF-01 with the packaged build. Warm on the physical computer 2.8 s, within D-39. Right after a restart in the VM 10.9 s (Beta 3: 12.1 s), above it; the cause is named with the trace: files read for the first time | — | Targets and any change of runtime, [D-39](DECISIONS.md#pendi |
| AC-PERF-02-2 | PERF-02 | Phase 7 | Beta 4 Phase 2 (2026-12-19) | 10 Complete | Physical Windows, forty starts each: 2.75 s, Beta 3 2.77 s: [VERIFICATION.md](../verification/VERIFICATION.md), 2026-12-23 | — | Targets and any change of runtime, [D-39](DECISIONS.md#pendi |
| AC-PERF-03-1 | PERF-03 | Phase 7 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `ResizeWorkTest` records work per step (p50 11 ms, p90 17 ms; spikes at the 1200 dp crossings) | Frame times on the reference machine; the 1200 dp spike's cause (RefluxApp, Layout) not fixed | Target, [D-39](../decisions/DECISIONS.md#beta-4-programme) |
| AC-PERF-03-2 | PERF-03 | Phase 7 | Beta 4 Phase 2 (2026-12-19) | 8 Consolidated automated passed | `EverydayCriteriaTest` names it; passed in CI 51114077699 on `b20f2f06`, Ubuntu and Windows |  | Target, [D-39](../decisions/DECISIONS.md#beta-4-programme) |
| AC-PERF-04-1 | PERF-04 | Phase 0 | Run 1 | 7 Targeted tests passed | Run 1: Partly met. P: every step of ten cold starts on the Nothing Phone (2a), the Xiaom | carried by Run 1's closure into Run 2; in no later record |  |
| AC-PERF-04-2 | PERF-04 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: P: the slow start and the late Search were reproduced on the phone with the code before. The slow st |  |  |
| AC-PERF-04-3 | PERF-04 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `StartTraceTest`; P: read on the three devices |  |  |
| AC-PERF-05-1 | PERF-05 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `StartupAvailabilityTest`, `RefreshSignsUiTest.aServerNotHeardOfYetIsBeingCheckedAndTheLibraryIsT |  |  |
| AC-PERF-05-2 | PERF-05 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `LibraryPipelineTest.aSourceThatNeverAnswersDelaysNoOther` |  |  |
| AC-PERF-05-3 | PERF-05 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aServerIsAwayAfterASecondMissAndAFolderAtOnce` |  |  |
| AC-PERF-05-4 | PERF-05 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: E: `StartThreadOnDeviceTest` |  |  |
| AC-PERF-05-5 | PERF-05 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `RefreshSignsUiTest.aRefreshThatReachesNobodySaysSoOnce` |  |  |
| AC-WIN-01-1 | WIN-01 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PlayerM10Test.afterALostReleaseTheNextPressIsTenSeconds`, seen failing first |  |  |
| AC-WIN-01-2 | WIN-01 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: D: B-192. The change of windows itself was not tried |  |  |
| AC-WIN-02-1 | WIN-02 | Phase 8 | Not yet run | 12 Blocked | Blocked by an external dependency | build and verify | [D-41](../decisions/DECISIONS.md#beta-4-programme) |
| AC-WIN-02-2 | WIN-02 | Phase 8 | Not yet run | 12 Blocked | Blocked by an external dependency | build and verify | [D-41](../decisions/DECISIONS.md#beta-4-programme) |
| AC-LINUX-01-1 | LINUX-01 | Phase 7 | Beta 4 Phase 2 (2026-12-19) | 10 Complete | `KeyringWatchTest`; the share back without a restart, Ubuntu VM: [VERIFICATION.md](../verification/VERIFICATION.md), "A locked keyring", 2026-12-23 | — | [D-34](../decisions/DECISIONS.md#beta-4-programme) |
| AC-LINUX-01-2 | LINUX-01 | Phase 7 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `PassphraseVaultTest` searches the data folder for the secrets | The vault is off until reviewed | [D-34](../decisions/DECISIONS.md#beta-4-programme) |
| AC-LINUX-01-3 | LINUX-01 | Phase 7 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | 2026-12-19: review drafted, docs/product/LINUX-SIGN-INS.md (F-1 to F-9) | Not built (was level 4); after Beta 4. The developer's acceptance; F-3 (PBKDF2, not Argon2id) open | D-86; D-34 |
| AC-LINUX-02-1 | LINUX-02 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: D: LINUX-PACKAGES.md |  |  |
| AC-LINUX-03-1 | LINUX-03 | Phase 10 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | Before the programme: Implemented, needs refinement | Not built (was level 4); after Beta 4. build and verify | D-86; Hardware, [D-38](../decisions/DECISIONS.md#beta-4-programme) |
| AC-UX-01-1 | UX-01 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `SidebarCollapseTest.iconsStayOnOneLineWhileTheEdgePassesOverTheNames` |  |  |
| AC-UX-01-2 | UX-01 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `withReducedMotionTheSidebarIsSimplyThere` |  |  |
| AC-UX-02-1 | UX-02 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `MotionRulesTest.noIconIsSwappedPlainly`; one set of marks (`Changes.kt`) draws them all |  |  |
| AC-UX-02-2 | UX-02 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aSlowServerDoesNotDelayTheAnswer`, `aRefusedChangeGoesBackAndSaysSo` |  |  |
| AC-UX-03-1 | UX-03 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `MarksAndUndoTest` |  |  |
| AC-UX-03-2 | UX-03 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `undoPutsAFavoriteBackInItsPlace` |  |  |
| AC-UX-04-1 | UX-04 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `MotionRulesTest.noIconIsSwappedPlainly` |  |  |
| AC-UX-04-2 | UX-04 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `tenFastPressesEndWhereTheLastOneLeftIt`, `GalleryTest.anIconSwapCaughtInTheMiddleIsNeitherAndTen |  |  |
| AC-UX-05-1 | UX-05 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `ControlsTest.aPressIsDrawnAndNeitherMovesThePageNorTheBounds` |  |  |
| AC-UX-05-2 | UX-05 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: the same test |  |  |
| AC-UX-06-1 | UX-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `FieldsTest.aWrongPinIsRedSaysSoShakesAndKeepsFocus` |  |  |
| AC-UX-06-2 | UX-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `MarksAndUndoTest.undoIsReachedByAControllerAndARemote`, `PinsUiTest.anUnpinCanBeUndoneWithARemot |  |  |
| AC-UX-07-1 | UX-07 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `FieldsTest.everyFormSaysWhatIsWrongAtTheFieldAndGoesThere` |  |  |
| AC-UX-08-1 | UX-08 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PhoneSearchTest.whatIsTypedRightAfterClearingIsThereAtOnce` |  |  |
| AC-UX-09-1 | UX-09 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `ControlsTest.aStepSlidesTheWayItWentAndTenEndOnTheLast` |  |  |
| AC-UX-10-1 | UX-10 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `ControlsTest.whatIsBelowAnOpeningPartMovesWithoutAJump` |  |  |
| AC-UX-11-1 | UX-11 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `ControlsTest.theSecondNameComesAtOnce` |  |  |
| AC-UX-12-1 | UX-12 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `ControlsTest.theFrameAfterAChangeOfContrastHasItsFinalColours`. Reflux has one dark appearance a |  |  |
| AC-UX-13-1 | UX-13 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `OverscrollTest`, for a desktop's touch screen; P: on the Nothing Phone (2a) a row pulled past it |  |  |
| AC-UX-14-1 | UX-14 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `MotionRulesTest.theScanOfTheSourcesFindsATimingAddedToAnyFile` |  |  |
| AC-UX-14-2 | UX-14 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PageMotionTest.eachRelationIsItsOwnTransitionAndReducedMotionLeavesNone` |  |  |
| AC-UX-15-1 | UX-15 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `WorstCaseTextTest`. Not in it: German texts and text at 200 % |  |  |
| AC-UX-16-1 | UX-16 | Phase 2 | Run 1 | 7 Targeted tests passed | Run 1: Partly met. A: `GalleryTest`. Cards, menus, dialogs, drawers and tabs are not in the gallery. A stepper's arrows on a television are | carried by Run 1's closure into Run 2; in no later record |  |
| AC-UX-17-1 | UX-17 | Phase 2 | Run 1 | 7 Targeted tests passed | Run 1: Partly met. Exceptions with their reasons: TY-07, TY-10, TY-14. TY-04, 05, 07, 09, 10, 14, 17 and SP-01, 02, 06, 07 were read throug | carried by Run 1's closure into Run 2; in no later record |  |
| AC-UX-18-1 | UX-18 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `DesignTest`, with `theGreysStayGrey` |  |  |
| AC-UX-19-1 | UX-19 | Phase 2 | Run 1 | 7 Targeted tests passed | Run 1: Partly met. A: `PageStatesTest`, `LibraryPagesUiTest`, `DownloadsUiTest`. Not in the table: Home's "Your media isn't connected", Ide | carried by Run 1's closure into Run 2; in no later record |  |
| AC-UX-20-1 | UX-20 | Phase 10 | Not yet run | 7 Targeted tests passed | `KeyboardTasksTest`: 27 tasks by key presses alone; passed (Windows 11, 2026-12-22). It found B-266 and B-267, fixed | a CI run with it |  |
| AC-UX-20-2 | UX-20 | Phase 10 | Not yet run | 7 Targeted tests passed | `KeyboardTasksTest.noPageHoldsTheKeyboard`, ten pages; passed (Windows 11, 2026-12-22) | a CI run with it |  |
| AC-UX-21-1 | UX-21 | Phase 10 | Not yet run | 7 Targeted tests passed | `MovementFocusTest` reads focus and name in the first frame of each movement a press sets off; pages: `PageMotionTest`; a title's page: `DetailsArrivalFocusTest`; passed (Windows 11, 2026-12-22) | a CI run with it |  |
| AC-UX-21-2 | UX-21 | Phase 10 | Not yet run | 8 Consolidated automated passed | 2026-12-23: the main tasks walked with TalkBack on the tablet emulator (B-280 found, low). Windows: Narrator finds one unnamed pane and cannot read Reflux; NVDA and JAWS are given every control (B-273) | — |  |
| AC-UX-22-1 | UX-22 | Phase 0 | Run 1 | 7 Targeted tests passed | Run 1: Partly met. D: REVIEW-SHEET.md has sheets for Settings and Search on a phone. The other changed pages have pictures and no sheet | carried by Run 1's closure into Run 2; in no later record |  |
| AC-UX-23-1 | UX-23 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `RefreshSignsUiTest` |  |  |
| AC-UX-23-2 | UX-23 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aPullHasOneSignAndEndsWithItsResult` |  |  |
| AC-UX-23-3 | UX-23 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `onlyReadingFilesHasTheMark` |  |  |
| AC-UX-23-4 | UX-23 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aFailureNamesTheSourceAndTryAgainSaysWhatCameOfIt` |  |  |
| AC-UX-23-5 | UX-23 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `everyStateHasItsWords` |  |  |
| AC-UX-24-1 | UX-24 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PageMotionTest.eachRelationHasItsOneMovement` |  |  |
| AC-UX-24-2 | UX-24 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aKeyOnTheFirstFrameActsOnTheNewPage`; it found B-198 |  |  |
| AC-UX-24-3 | UX-24 | Phase 2 | Run 1 | 7 Targeted tests passed | Run 1: Partly met. P: on the phone and the tablet pages change as smoothly as before. On the Fire TV Stick B-200's full-screen gradients we | carried by Run 1's closure into Run 2; in no later record |  |
| AC-UX-24-4 | UX-24 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `eachRelationIsItsOwnTransitionAndReducedMotionLeavesNone` |  |  |
| AC-UX-25-1 | UX-25 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PhonePagesTest`, 17 pages at four sizes, looked at. They are renders, not a phone's screen |  |  |
| AC-UX-25-2 | UX-25 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PhonePagesTest.everyPageOfThePhoneIsWhole`. The touch areas of Home's dots overlap: ten with 48  |  |  |
| AC-UX-25-3 | UX-25 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `whatALongPressDoesIsDoneAnotherWayToo`. Quick View itself opens by touch only with a long press; |  |  |
| AC-UX-26-1 | UX-26 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `LibraryPagesUiTest.theSameThreeChoicesGiveTheSameViewInEveryForm` |  |  |
| AC-UX-26-2 | UX-26 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: the same test, and pictures |  |  |
| AC-UX-26-3 | UX-26 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aFilterIsSixPressesOfARemoteFromTheFirstRow` |  |  |
| AC-UX-26-4 | UX-26 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `theSameThreeChoicesGiveTheSameViewInEveryForm` |  |  |
| AC-UX-27-1 | UX-27 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: P: `SystemBarsOnDeviceTest` on both devices; phone, tablet. Both upright or sideways as the |  |  |
| AC-UX-27-2 | UX-27 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: P: the same test: mini-player, closing, picture-in-picture, and a full player after the application  |  |  |
| AC-UX-28-1 | UX-28 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PlainPagesTest.aPageWithAListHasOneBackgroundFromTopToBottom` |  |  |
| AC-UX-28-2 | UX-28 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `theFirstRunKeepsItsLight`; the empty pages by reading |  |  |
| AC-UX-29-1 | UX-29 | Run 3 (added) | Run 3 | 7 Targeted tests passed | Five sounds; missing kinds not yet given reasons in SOUND.md (S3) | S3: each missing kind given a sound or a stated reason |  |
| AC-UX-29-2 | UX-29 | Run 3 (added) | Beta 4 Phase 2 (2026-12-19) | 6 Compiled, not adequately tested | Merged (feat/run3-sounds in the integration branch); `MenuSoundsTest.rapidMovesAreFewAndSoftAndNeverBesideAnother`, `whatIsDoneAfterAMoveThatWaitedIsHeard` | 10 s hold measured on the physical Fire TV | D-64 (approved) |
| AC-UX-29-3 | UX-29 | Run 3 (added) | Run 3 | 7 Targeted tests passed | SoundQueueTest, AndroidSoundsTest (B-203) | physical Fire TV check |  |
| AC-UX-29-4 | UX-29 | Run 3 (added) | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | Merged; `MenuSoundsTest.theMenuVolumeScalesEverySoundAndKeepsItsRatios`, `theVolumeIsHeardAsItIsChosenAndKeptAcrossStarts` | Phase 3 consolidated run |  |
| AC-UX-29-5 | UX-29 | Run 3 (added) | Run 3 | 7 Targeted tests passed | Only Reflux's own playing mini-player is detected | "over audio that plays" outside Reflux is not detected: needs a decision or a build |  |
| AC-UX-29-6 | UX-29 | Run 3 (added) | Run 3 | 7 Targeted tests passed | Windows by ear, Fire TV listening in part (B-203, B-217) | phone, tablet, Linux VM (deleted, D-76) |  |
| AC-UX-30-1 | UX-30 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 N (D-67), merged; full suites at e9ee1068 |  |  |
| AC-UX-30-2 | UX-30 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 N (D-67), merged; full suites at e9ee1068 |  |  |
| AC-UX-30-3 | UX-30 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 N (D-67), merged; full suites at e9ee1068 |  |  |
| AC-UX-30-4 | UX-30 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 N (D-67), merged; full suites at e9ee1068 |  |  |
| AC-UX-30-5 | UX-30 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 N (D-67), merged; full suites at e9ee1068 |  |  |
| AC-UX-30-6 | UX-30 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 N (D-67), merged; full suites at e9ee1068 |  |  |
| AC-UX-30-7 | UX-30 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 N (D-67), merged; full suites at e9ee1068 |  |  |
| AC-UX-30-8 | UX-30 | Run 3 (added) | Run 3 | 7 Targeted tests passed | Run 3 N; JVM frame measure only | frame cost on the physical Fire TV |  |
| AC-WEB-01-1 | WEB-01 | Phase 9 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | 2026-12-19: website overhaul (WEBSITE-OVERHAUL.md): Home and navigation rebuilt; rendered at 7 sizes | Not built (was level 4); after Beta 4. The developer's acceptance of two pages from renders | D-86; [D-42](../decisions/DECISIONS.md#beta-4-programme) |
| AC-WEB-02-1 | WEB-02 | Phase 9 | Beta 4 Phase 2 (2026-12-19) | 8 Consolidated automated passed | `check-keyboard.mjs` walks every width; passed in CI 51114077699 on `b20f2f06`, Website |  | [D-42](../decisions/DECISIONS.md#beta-4-programme) |
| AC-WEB-03-1 | WEB-03 | Phase 9 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | 2026-12-19: website overhaul (WEBSITE-OVERHAUL.md): check-layout budgets (CLS 0.05, LCP 2.5 s, 1.6 MB) pass | Not built (was level 4); after Beta 4. Lighthouse on a production build | D-86 |
| AC-WEB-04-1 | WEB-04 | Phase 9 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | 2026-12-19: website overhaul (WEBSITE-OVERHAUL.md): S1 answered by cutting layers from a capture; S2 by serving with the CSP (no violation) | Not built (was level 4); after Beta 4. Spikes recorded as such | D-86; Place and length, [D-42](../decisions/DECISIONS.md#beta-4-programme) |
| AC-WEB-04-2 | WEB-04 | Phase 9 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | 2026-12-19: website overhaul (WEBSITE-OVERHAUL.md): layers cut from `home-tablet.webp`, named in `layers.json` | Not built (was level 4); after Beta 4. Recapture after D-83's navigation, named by version | D-86; Place and length, [D-42](../decisions/DECISIONS.md#beta-4-programme) |
| AC-WEB-04-3 | WEB-04 | Phase 9 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: website overhaul (WEBSITE-OVERHAUL.md): reduced-motion screenshot read; check-layout runs with reduced motion | No-script screenshot | Place and length, [D-42](../decisions/DECISIONS.md#beta-4-programme) |
| AC-WEB-05-1 | WEB-05 | Phase 9 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | 2026-12-19: website overhaul (WEBSITE-OVERHAUL.md): `make-showcase.py` then `make-layers.py` | Not built (was level 4); after Beta 4. One command; run against a candidate | D-86 |
| AC-WEB-06-1 | WEB-06 | Phase 9 | Beta 4 scope (2026-12-20) | 11 Deferred / superseded with approval | 2026-12-19: website overhaul (WEBSITE-OVERHAUL.md): removed from Home and the new topic pages | Not built (was level 4); after Beta 4. Still on Features, Platforms, Screens (TV), the roadmap reel: new captures | D-86; [D-42](../decisions/DECISIONS.md#beta-4-programme) |
| AC-WEB-07-1 | WEB-07 | Phase 9 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | Every section traced to its feature and evidence, 2026-12-23 ([table](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/WEBSITE-OVERHAUL.md)); one claim corrected (Forgot PIN) | the features marked owed in that table; the pages again when they speak of Beta 4 | [D-42](../decisions/DECISIONS.md#beta-4-programme) |
| AC-WEB-08-1 | WEB-08 | Phase 9 | Beta 4 Phase 2 (2026-12-19) | 8 Consolidated automated passed | `site.test.mjs`; passed in CI 51114077699 on `b20f2f06`, Website |  |  |
| AC-WEB-09-1 | WEB-09 | Phase 9 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: website overhaul (WEBSITE-OVERHAUL.md): only folders, Jellyfin, Plex, SMB, WebDAV; `site.test.mjs` fails on an Emby or DLNA route |  |  |
| AC-WEB-10-1 | WEB-10 | Phase 9 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: website overhaul (WEBSITE-OVERHAUL.md): release-data tests and check-dist pass; 0.9.0-beta.4 not shown as downloadable |  |  |
| AC-WEB-11-1 | WEB-11 | Phase 9 | Beta 4 Phase 2 (2026-12-19) | 4 In progress / partial | 2026-12-23: Windows, Linux, verify, quick start, library, playback, profiles, sources and troubleshooting followed with the candidate (VMs, containers, emulator); three faults in the text corrected (VERIFICATION.md, "The install guides") | **Kept for Beta 4 (D-86): gate criteria 15 and 16.** The guides for Android, Android TV and Fire TV, which need the stores |  |
| AC-WEB-12-1 | WEB-12 | Phase 9 | Beta 4 Phase 2 (2026-12-19) | 8 Consolidated automated passed | The Website job checks the budget, inline style and accessibility on every page, and passed in [CI run 51090399045](https://github.com/Rifaque/reflux/actions/runs/51090399045), 2026-12-22, `9e52de12` | — |  |
| AC-WEB-13-1 | WEB-13 | Phase 10 | Not yet run | 4 In progress / partial | 2026-12-23: the list and its check exist (`check-addresses.mjs`); every address answers on the new site, built with the candidate's manifest as Beta 4's record and served locally. 2026-12-24: 39 addresses on the deployed site, none failed | — |  |
| AC-WEB-13-2 | WEB-13 | Phase 10 | Not yet run | 1 Not started | Before the programme: Missing | **Kept for Beta 4 (D-86): gate D6.** build and verify |  |
| AC-WEB-14-1 | WEB-14 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: the website's tests and its link check |  |  |
| AC-SEC-01-1 | SEC-01 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `SecretsLeaveNoTraceTest`, `RedactionTest` |  |  |
| AC-SEC-02-1 | SEC-02 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `MonitorRunnerTest.aLockedStoreEndsTheCheckWithoutARequestOrAMark` | Android `KeystoreSeal.couldNotRead` not implemented (the worker returns early on a locked device); device check |  |
| AC-SEC-02-2 | SEC-02 | Phase 5 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: threat review written, docs/product/MONITORING.md | Review by the developer before it ships |  |
| AC-SEC-03-1 | SEC-03 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `FeedVerifierTest` (15: one test per refusal), `UpdateCheckerTest` |  | [D-37](../decisions/DECISIONS.md#beta-4-programme) |
| AC-SEC-03-2 | SEC-03 | Phase 8 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `FeedVerifierTest.aChangeOfKeyWorksWithBothKeysBuiltIn` (test keys) | A rehearsal with a test release | D-41 key custody |
| AC-SEC-04-1 | SEC-04 | Phase 7 | Beta 4 Phase 2 (2026-12-19) | 7 Targeted tests passed | 2026-12-19: `IntakeTest`, `WebAddressTest`, `OpenRequestsTest`, `XmlGuardTest` (fuzz), Jellyfin/Plex/SMB/WebDAV hostile tests, `WatchNextLinkTest` |  |  |
| AC-SEC-05-1 | SEC-05 | Phase 10 | Not yet run | 7 Targeted tests passed | [SECURITY-REVIEW-BETA-4.md](../release/SECURITY-REVIEW-BETA-4.md): six findings, each with a disposition; the high one corrected in source | B-268 and B-269 shown corrected by packages in the Ubuntu VM |  |
| AC-SEC-05-2 | SEC-05 | Phase 10 | Not yet run | 7 Targeted tests passed | Merged manifest compared with PRIVACY.md and both stores' texts, 2026-12-22: two of WorkManager's permissions were missing, added | the forms themselves, in the consoles, with the candidate |  |
| AC-QA-01-1 | QA-01 | Phase 0 | Run 1 | 8 Consolidated automated passed | `Beta3MigrationTest` ran in CI: [CI run 51090399045](https://github.com/Rifaque/reflux/actions/runs/51090399045), 2026-12-22, `9e52de12`, passed on Windows and Ubuntu | Android, on the signed candidate |  |
| AC-QA-02-1 | QA-02 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: D: VERIFICATION.md |  |  |
| AC-QA-02-2 | QA-02 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: Tests whose wording or place changed on purpose were brought up to date; none was loosened to pass o |  |  |
| AC-QA-03-1 | QA-03 | Phase 10 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | **Kept for Beta 4 (D-86): gate C1 to C6.** build and verify | [D-38](../decisions/DECISIONS.md#beta-4-programme) |
| AC-QA-03-2 | QA-03 | Phase 10 | Not yet run | 8 Consolidated automated | 2026-12-23: every one of the 33 sections of VERIFICATION.md from this programme names its environment, and none calls an emulator, a VM or a container physical; the same for the tracker from B-193 on | Looked at once more when the final build's results are in | [D-38](../decisions/DECISIONS.md#beta-4-programme) |
| AC-QA-04-1 | QA-04 | Phase 10 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | **Kept for Beta 4 (D-86): gate the seventeen criteria.** build and verify |  |
| AC-QA-05-1 | QA-05 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: P: the sessions of 2026-12-13 and 14 |  |  |
| AC-QA-05-2 | QA-05 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: D: section D below |  |  |
| AC-PLAY-17-1 | PLAY-17 | Run 3 (added) | Run 3 | 9 Physical verified | Windows round trip in a real window, physical (Run 3 V) |  |  |
| AC-PLAY-17-2 | PLAY-17 | Run 3 (added) | Run 3 | 11 Deferred / superseded with approval | Native Linux deferred by D-76; WSL2 adapter result only | Linux desktop session when a Linux machine exists | D-76 |
| AC-PLAY-17-3 | PLAY-17 | Run 3 (added) | Run 3 | 7 Targeted tests passed | Run 3 V; automated | output-device change and mute on Windows, physical |  |
| AC-PLAY-17-4 | PLAY-17 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 V; full suites at e9ee1068 |  |  |
| AC-PLAY-17-5 | PLAY-17 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 V; full suites at e9ee1068 |  |  |
