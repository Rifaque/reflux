# Beta 4 criteria register

One row for every acceptance criterion of the Beta 4 programme, by its original ID. Built on 2026-12-17 from the records themselves, not from summaries:

- **The criteria:** [ACCEPTANCE-CRITERIA.md](stage-1/ACCEPTANCE-CRITERIA.md) (468) and [FEATURE-INVENTORY.md](stage-1/FEATURE-INVENTORY.md) (465). Together they hold **473 distinct IDs**: PLAY-17's 5 are only in the inventory, UX-30's 8 only in the criteria file.
- **Phases:** [IMPLEMENTATION-PHASES.md](stage-2/IMPLEMENTATION-PHASES.md).
- **Verdicts:** [RUN-1-CLOSURE.md](stage-2/RUN-1-CLOSURE.md) and [RUN-2-CLOSURE.md](stage-2/RUN-2-CLOSURE.md).
- **What has changed since Run 2:** [RUN-2-REMEDIATION.md](stage-2/RUN-2-REMEDIATION.md).
- **Run 3's records:** [RUN-3-CHECKPOINT.md](stage-2/RUN-3-CHECKPOINT.md), [H3-REVIEW.md](stage-2/run-3/H3-REVIEW.md), [VERIFICATION.md](../../verification/VERIFICATION.md) and the tracker.

The historical closures are not changed by this register. Where a later record moves a criterion, the later record is cited.

**Adopted 2026-12-17 (D-82)** as the one operational status record. **Baseline:** `feat/beta-4-foundations` at `2f486834` (2026-12-17), with S1 on `feat/run3-sounds` (`e8dca4c1`), not merged. The plan that uses this register: [BETA-4-COMPLETION-PLAN.md](BETA-4-COMPLETION-PLAN.md).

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

| Group | Levels | Criteria |
| --- | --- | --- |
| Complete | 9, 10 | 218 |
| Implemented, evidence owed | 7, 8 | 58 |
| Implemented, not adequately tested | 5, 6 | 29 |
| In progress / partial | 4 | 66 |
| Not started | 1, 2 | 95 |
| Deferred / superseded | 11 | 2 |
| Blocked | 12 | 5 |
| **All** | | **473** |

### By where the criterion came from

| Origin | Complete | Implemented, evidence owed | Implemented, not adequately tested | In progress / partial | Not started | Deferred / superseded | Blocked | All |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Phase 0 | 20 | 4 | 0 | 0 | 0 | 0 | 2 | 26 |
| Phase 1 | 71 | 1 | 0 | 0 | 0 | 0 | 0 | 72 |
| Phase 2 | 44 | 4 | 0 | 0 | 0 | 0 | 0 | 48 |
| Phase 3 | 53 | 9 | 12 | 1 | 1 | 1 | 1 | 78 |
| Phase 3 (Run 3 additions) | 0 | 3 | 0 | 0 | 0 | 0 | 0 | 3 |
| Phase 4 | 29 | 4 | 11 | 0 | 10 | 0 | 0 | 54 |
| Run 3 (added) | 1 | 33 | 4 | 0 | 5 | 1 | 0 | 44 |
| Phase 5 | 0 | 0 | 0 | 6 | 26 | 0 | 0 | 32 |
| Phase 6 | 0 | 0 | 2 | 23 | 14 | 0 | 0 | 39 |
| Phase 7 | 0 | 0 | 0 | 7 | 23 | 0 | 0 | 30 |
| Phase 8 | 0 | 0 | 0 | 10 | 9 | 0 | 2 | 21 |
| Phase 9 | 0 | 0 | 0 | 9 | 5 | 0 | 0 | 14 |
| Phase 10 | 0 | 0 | 0 | 10 | 2 | 0 | 0 | 12 |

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
| AC-LIB-09-1 | LIB-09 | Phase 3 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; keyboard and controller not walked | a test naming the criterion |  |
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
| AC-SRC-05-1 | SRC-05 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Go or no-go after the terms check, [D-31](DECISIONS.md#pendi |
| AC-SRC-05-2 | SRC-05 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Go or no-go after the terms check, [D-31](DECISIONS.md#pendi |
| AC-SRC-05-3 | SRC-05 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Go or no-go after the terms check, [D-31](DECISIONS.md#pendi |
| AC-SRC-06-1 | SRC-06 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Own implementation recommended over a UPnP library (T-07) |
| AC-SRC-06-2 | SRC-06 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Own implementation recommended over a UPnP library (T-07) |
| AC-SRC-06-3 | SRC-06 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Own implementation recommended over a UPnP library (T-07) |
| AC-SRC-07-1 | SRC-07 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Accepting undocumented endpoints, [D-31](DECISIONS.md#pendin |
| AC-SRC-07-2 | SRC-07 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Accepting undocumented endpoints, [D-31](DECISIONS.md#pendin |
| AC-SRC-08-1 | SRC-08 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-SRC-08-2 | SRC-08 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-SRC-08-3 | SRC-08 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-SRC-09-1 | SRC-09 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: D: D-32, casting is not built |  |  |
| AC-SRC-10-1 | SRC-10 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | When the target is raised, [D-36](DECISIONS.md#pending-decis |
| AC-SRC-10-2 | SRC-10 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | When the target is raised, [D-36](DECISIONS.md#pending-decis |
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
| AC-HOME-01-5 | HOME-01 | Phase 3 | Run 2 | 6 Compiled, not adequately tested | Run 2 closure letter M, note says not met (closure inconsistency). Text reworded to name B-210's Latest rule (D-82); the behaviour is `HomeRules.compose`'s | a test naming the reworded criterion (Batch 2.2) | D-82 (taken) |
| AC-HOME-02-1 | HOME-02 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-02-2 | HOME-02 | Phase 3 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not named in a test | a test naming the criterion |  |
| AC-HOME-02-3 | HOME-02 | Phase 3 | Run 2 | 7 Targeted tests passed | Run 2: partly; automated passes | no server walk |  |
| AC-HOME-02-4 | HOME-02 | Phase 3 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not named in a test | a test naming the criterion |  |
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
| AC-HOME-06-7 | HOME-06 | Phase 3 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; no test | a test naming the criterion |  |
| AC-HOME-06-8 | HOME-06 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-06-9 | HOME-06 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-HOME-06-10 | HOME-06 | Phase 3 | Run 2 | 8 Consolidated automated passed | `HeroHoldTest` 3 of 3 (focus failed before the fix); B-225 (`869500d0`) | Fire TV by remote |  |
| AC-HOME-07-1 | HOME-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `KeptPageUiTest.comingBackShowsThePageInItsFirstFrame` |  |  |
| AC-HOME-07-2 | HOME-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `HomeFocusTest`, `HomeEntryMatrixTest` |  |  |
| AC-HOME-07-3 | HOME-07 | Phase 1 | Run 1 | 7 Targeted tests passed | Run 1: Partly met. A: the new work is there. That the other rows do not draw their pictures again was not measured | carried by Run 1's closure into Run 2; in no later record |  |
| AC-HOME-07-4 | HOME-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `noWorkIsThereTwiceAfterAHundredChanges` |  |  |
| AC-HOME-07-5 | HOME-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aThousandChangesAreReadOneAtATimeAndTheLastIsShown` |  |  |
| AC-HOME-07-6 | HOME-07 | Phase 1 | Run 1 | 10 Complete | Met at Run 1 closure: A: `anotherProfileNeverSeesTheKeptPages` |  |  |
| AC-HOME-08-1 | HOME-08 | Phase 3 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly | review sheets at six sizes (the developer's eyes) |  |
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
| AC-HOME-10-6 | HOME-10 | Run 3 (added) | Run 3 | 6 Compiled, not adequately tested | Unchanged by H3; behaviour present; no test names the criterion | a test naming it |  |
| AC-HOME-10-7 | HOME-10 | Run 3 (added) | Run 3 | 6 Compiled, not adequately tested | Unchanged by H3; behaviour present; no test names the criterion | a test naming it |  |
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
| AC-SEARCH-02-3 | SEARCH-02 | Phase 3 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not named in a test | a test naming the criterion |  |
| AC-SEARCH-02-4 | SEARCH-02 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-03-1 | SEARCH-03 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PhoneSearchTest.theFieldStaysInReachAndAScrollPutsTheKeyboardAway` |  |  |
| AC-SEARCH-03-2 | SEARCH-03 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: the same test; E: `PhoneSearchOnDeviceTest` |  |  |
| AC-SEARCH-03-3 | SEARCH-03 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `SearchDesignTest.downFromTheFieldIsTheFirstResultByKeyboardAndController` |  |  |
| AC-SEARCH-04-1 | SEARCH-04 | Phase 3 | Run 2 | 12 Blocked | Runs locally | CI, after an approved push | push approval |
| AC-SEARCH-04-2 | SEARCH-04 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-04-3 | SEARCH-04 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-04-4 | SEARCH-04 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-05-1 | SEARCH-05 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Research required; researched in Run 3 (run-3/) | build and verify | Whether and from whom, [D-52](DECISIONS.md#pending-decisions |
| AC-SEARCH-05-2 | SEARCH-05 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Research required; researched in Run 3 (run-3/) | build and verify | Whether and from whom, [D-52](DECISIONS.md#pending-decisions |
| AC-SEARCH-05-3 | SEARCH-05 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Research required; researched in Run 3 (run-3/) | build and verify | Whether and from whom, [D-52](DECISIONS.md#pending-decisions |
| AC-SEARCH-05-4 | SEARCH-05 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Research required; researched in Run 3 (run-3/) | build and verify | Whether and from whom, [D-52](DECISIONS.md#pending-decisions |
| AC-SEARCH-06-1 | SEARCH-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `threeResultsAreInSightWhileTypingWithTheMiniPlayerOpen`; P: five in sight, on a wider phone |  |  |
| AC-SEARCH-06-2 | SEARCH-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `backClearsTheSearchAndThenLeaves` |  |  |
| AC-SEARCH-06-3 | SEARCH-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: P: `PhoneSearchOnDeviceTest` on the Nothing Phone (2a): none of the film over the page while typing, |  |  |
| AC-SEARCH-07-1 | SEARCH-07 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-07-2 | SEARCH-07 | Phase 3 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; pointer and keyboard not tested | a test naming the criterion |  |
| AC-SEARCH-07-3 | SEARCH-07 | Phase 3 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not tested | a test naming the criterion |  |
| AC-SEARCH-07-4 | SEARCH-07 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-07-5 | SEARCH-07 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-07-6 | SEARCH-07 | Phase 3 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; no test | a test naming the criterion |  |
| AC-SEARCH-07-7 | SEARCH-07 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-SEARCH-07-8 | SEARCH-07 | Phase 3 | Run 2 | 11 Deferred / superseded with approval | Not met by decision D-65 (no new picture provider) |  | D-65 |
| AC-SEARCH-07-9 | SEARCH-07 | Phase 3 | Run 2 | 1 Not started | First placed in "Run 4"; Batch 2.4 since D-82 | layouts and renders at six sizes (Batch 2.4); device checks in Phase 3 | D-82 (taken) |
| AC-DETAIL-01-1 | DETAIL-01 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DETAIL-01-2 | DETAIL-01 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DETAIL-01-3 | DETAIL-01 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DETAIL-01-4 | DETAIL-01 | Phase 3 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not tested by name | a test naming the criterion |  |
| AC-DETAIL-02-1 | DETAIL-02 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `MoreLikeThisTest`; the consistency the developer asked for is B-216, Run 3 |  |  |
| AC-DETAIL-02-2 | DETAIL-02 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `MoreLikeThisTest`; the consistency the developer asked for is B-216, Run 3 |  |  |
| AC-DETAIL-02-3 | DETAIL-02 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `MoreLikeThisTest`; the consistency the developer asked for is B-216, Run 3 |  |  |
| AC-DETAIL-03-1 | DETAIL-03 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PortraitTest.everyShapeKeepsTheUpperMiddleAndAPosterIsUncut` |  |  |
| AC-DETAIL-03-2 | DETAIL-03 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `PortraitTest` |  |  |
| AC-DETAIL-04-1 | DETAIL-04 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DETAIL-04-2 | DETAIL-04 | Phase 3 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not tested | a test naming the criterion |  |
| AC-DETAIL-04-3 | DETAIL-04 | Phase 3 | Run 2 | 4 In progress / partial | Run 2: P; not shown | build |  |
| AC-DETAIL-04-4 | DETAIL-04 | Phase 3 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not tested | a test naming the criterion |  |
| AC-DETAIL-05-1 | DETAIL-05 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `SeasonSwitchTest`, `SeasonChoiceTest` |  |  |
| AC-DETAIL-05-2 | DETAIL-05 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `SeasonSwitchTest`, `SeasonChoiceTest` |  |  |
| AC-DETAIL-05-3 | DETAIL-05 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `SeasonSwitchTest`, `SeasonChoiceTest` |  |  |
| AC-DETAIL-05-4 | DETAIL-05 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `SeasonSwitchTest`, `SeasonChoiceTest` |  |  |
| AC-DETAIL-05-5 | DETAIL-05 | Phase 3 | Run 2 | 10 Complete | Met at Run 2 closure: `SeasonSwitchTest`, `SeasonChoiceTest` |  |  |
| AC-DETAIL-06-1 | DETAIL-06 | Run 3 (added) | Run 3 | 1 Not started | Placed in Phase 10, not in Run 3 (HOME-AND-DISCOVERY.md) | design and build |  |
| AC-DETAIL-06-2 | DETAIL-06 | Run 3 (added) | Run 3 | 1 Not started | Placed in Phase 10, not in Run 3 (HOME-AND-DISCOVERY.md) | design and build |  |
| AC-DETAIL-06-3 | DETAIL-06 | Run 3 (added) | Run 3 | 1 Not started | Placed in Phase 10, not in Run 3 (HOME-AND-DISCOVERY.md) | design and build |  |
| AC-DETAIL-06-4 | DETAIL-06 | Run 3 (added) | Run 3 | 1 Not started | Placed in Phase 10, not in Run 3 (HOME-AND-DISCOVERY.md) | design and build |  |
| AC-DETAIL-06-5 | DETAIL-06 | Run 3 (added) | Run 3 | 1 Not started | Placed in Phase 10, not in Run 3 (HOME-AND-DISCOVERY.md) | design and build |  |
| AC-PLAY-01-1 | PLAY-01 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Hardware, [D-38](DECISIONS.md#pending-decisions) |
| AC-PLAY-01-2 | PLAY-01 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Hardware, [D-38](DECISIONS.md#pending-decisions) |
| AC-PLAY-01-3 | PLAY-01 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Hardware, [D-38](DECISIONS.md#pending-decisions) |
| AC-PLAY-02-1 | PLAY-02 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify | [D-38](DECISIONS.md#pending-decisions) |
| AC-PLAY-02-2 | PLAY-02 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify | [D-38](DECISIONS.md#pending-decisions) |
| AC-PLAY-03-1 | PLAY-03 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Research required; researched in Run 3 (run-3/) | build and verify | [D-38](DECISIONS.md#pending-decisions) (display); Linux acce |
| AC-PLAY-03-2 | PLAY-03 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Research required; researched in Run 3 (run-3/) | build and verify | [D-38](DECISIONS.md#pending-decisions) (display); Linux acce |
| AC-PLAY-03-3 | PLAY-03 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Research required; researched in Run 3 (run-3/) | build and verify | [D-38](DECISIONS.md#pending-decisions) (display); Linux acce |
| AC-PLAY-04-1 | PLAY-04 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | The default and what may continue, [D-27](DECISIONS.md#pendi |
| AC-PLAY-04-2 | PLAY-04 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | The default and what may continue, [D-27](DECISIONS.md#pendi |
| AC-PLAY-04-3 | PLAY-04 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | The default and what may continue, [D-27](DECISIONS.md#pendi |
| AC-PLAY-05-1 | PLAY-05 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-PLAY-05-2 | PLAY-05 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-PLAY-06-1 | PLAY-06 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-PLAY-06-2 | PLAY-06 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-PLAY-07-1 | PLAY-07 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-PLAY-07-2 | PLAY-07 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-PLAY-07-3 | PLAY-07 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-PLAY-08-1 | PLAY-08 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | The libmpv build, [D-26](DECISIONS.md#pending-decisions) |
| AC-PLAY-08-2 | PLAY-08 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | The libmpv build, [D-26](DECISIONS.md#pending-decisions) |
| AC-PLAY-09-1 | PLAY-09 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-PLAY-09-2 | PLAY-09 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-PLAY-09-3 | PLAY-09 | Phase 6 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-PLAY-10-1 | PLAY-10 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-PLAY-11-1 | PLAY-11 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-PLAY-11-2 | PLAY-11 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-PLAY-12-1 | PLAY-12 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-PLAY-13-1 | PLAY-13 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-PLAY-14-1 | PLAY-14 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-PLAY-14-2 | PLAY-14 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-PLAY-15-1 | PLAY-15 | Phase 6 | Not yet run | 6 Compiled, not adequately tested | Existing behaviour before the programme ("Implemented and verified" at 97617b7); not verified against this criterion | build and verify |  |
| AC-PLAY-16-1 | PLAY-16 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 P1/P2, merged; full suites at e9ee1068 |  |  |
| AC-PLAY-16-2 | PLAY-16 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 P1/P2, merged; full suites at e9ee1068 |  |  |
| AC-PLAY-16-3 | PLAY-16 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 P1/P2, merged; full suites at e9ee1068 |  |  |
| AC-PLAY-16-4 | PLAY-16 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 P1/P2, merged; full suites at e9ee1068 |  |  |
| AC-PLAY-16-5 | PLAY-16 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 P1/P2, merged; full suites at e9ee1068 |  |  |
| AC-PLAY-16-6 | PLAY-16 | Run 3 (added) | Run 3 | 7 Targeted tests passed | Run 3 P1/P2; automated only | Fire TV remote and a physical Windows keyboard in fullscreen (B-207, B-208) |  |
| AC-SUB-01-1 | SUB-01 | Phase 6 | Not yet run | 6 Compiled, not adequately tested | Existing behaviour before the programme ("Implemented and verified" at 97617b7); not verified against this criterion | build and verify |  |
| AC-SUB-02-1 | SUB-02 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-SUB-03-1 | SUB-03 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-SUB-03-2 | SUB-03 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-SUB-04-1 | SUB-04 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-SUB-04-2 | SUB-04 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-BG-01-1 | BG-01 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | None for the engine; intervals are [D-30](DECISIONS.md#pendi |
| AC-BG-01-2 | BG-01 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | None for the engine; intervals are [D-30](DECISIONS.md#pendi |
| AC-BG-01-3 | BG-01 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | None for the engine; intervals are [D-30](DECISIONS.md#pendi |
| AC-BG-01-4 | BG-01 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | None for the engine; intervals are [D-30](DECISIONS.md#pendi |
| AC-BG-02-1 | BG-02 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | [D-30](DECISIONS.md#pending-decisions) |
| AC-BG-02-2 | BG-02 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | [D-30](DECISIONS.md#pending-decisions) |
| AC-BG-03-1 | BG-03 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Scheduled run or a tray process, [D-28](DECISIONS.md#pending |
| AC-BG-03-2 | BG-03 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Scheduled run or a tray process, [D-28](DECISIONS.md#pending |
| AC-BG-04-1 | BG-04 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | [D-28](DECISIONS.md#pending-decisions) |
| AC-BG-04-2 | BG-04 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | [D-28](DECISIONS.md#pending-decisions) |
| AC-BG-04-3 | BG-04 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | [D-28](DECISIONS.md#pending-decisions) |
| AC-BG-05-1 | BG-05 | Phase 5 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-BG-05-2 | BG-05 | Phase 5 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-BG-06-1 | BG-06 | Phase 5 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-BG-06-2 | BG-06 | Phase 5 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-NOTIF-01-1 | NOTIF-01 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Notifications for profiles with a PIN, [D-29](DECISIONS.md#p |
| AC-NOTIF-01-2 | NOTIF-01 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Notifications for profiles with a PIN, [D-29](DECISIONS.md#p |
| AC-NOTIF-02-1 | NOTIF-02 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-NOTIF-02-2 | NOTIF-02 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-NOTIF-03-1 | NOTIF-03 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-NOTIF-03-2 | NOTIF-03 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-NOTIF-04-1 | NOTIF-04 | Phase 5 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-NOTIF-04-2 | NOTIF-04 | Phase 5 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-NOTIF-05-1 | NOTIF-05 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-NOTIF-05-2 | NOTIF-05 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-NOTIF-06-1 | NOTIF-06 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | [D-29](DECISIONS.md#pending-decisions), [D-30](DECISIONS.md# |
| AC-NOTIF-06-2 | NOTIF-06 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | [D-29](DECISIONS.md#pending-decisions), [D-30](DECISIONS.md# |
| AC-NOTIF-06-3 | NOTIF-06 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | [D-29](DECISIONS.md#pending-decisions), [D-30](DECISIONS.md# |
| AC-NOTIF-07-1 | NOTIF-07 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-NOTIF-07-2 | NOTIF-07 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-NOTIF-08-1 | NOTIF-08 | Phase 7 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-NOTIF-08-2 | NOTIF-08 | Phase 7 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-DOWN-01-1 | DOWN-01 | Phase 4 | Run 2 | 7 Targeted tests passed | Run 2: partly; automated passes | 525 MB on the Fire TV only |  |
| AC-DOWN-01-2 | DOWN-01 | Phase 4 | Run 2 | 7 Targeted tests passed | Run 2: partly; automated passes | automated only |  |
| AC-DOWN-01-3 | DOWN-01 | Phase 4 | Run 2 | 7 Targeted tests passed | Run 2: partly; automated passes | automated only |  |
| AC-DOWN-02-1 | DOWN-02 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadsPagesUiTest.theNavigationNamesRunningFailedAndIdle`, `theArcStepsWithMotionReduc |  |  |
| AC-DOWN-02-2 | DOWN-02 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadsPagesUiTest.theNavigationNamesRunningFailedAndIdle`, `theArcStepsWithMotionReduc |  |  |
| AC-DOWN-03-1 | DOWN-03 | Phase 4 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not tested by name | a test naming the criterion |  |
| AC-DOWN-03-2 | DOWN-03 | Phase 4 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not tested by name | a test naming the criterion |  |
| AC-DOWN-04-1 | DOWN-04 | Phase 4 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not tested | a test naming the criterion |  |
| AC-DOWN-04-2 | DOWN-04 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DOWN-05-1 | DOWN-05 | Phase 4 | Run 2 | 1 Not started | Run 2: O; not built | build (Run 3 workstream C, not started) |  |
| AC-DOWN-05-2 | DOWN-05 | Phase 4 | Run 2 | 1 Not started | Run 2: O; not built | build (Run 3 workstream C, not started) |  |
| AC-DOWN-06-1 | DOWN-06 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-DOWN-06-2 | DOWN-06 | Phase 4 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not tested by name | a test naming the criterion |  |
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
| AC-DOWN-11-3 | DOWN-11 | Phase 4 | Run 2 | 1 Not started | Run 2: O; not built | build (Run 3 workstream C, not started) |  |
| AC-DOWN-12-1 | DOWN-12 | Phase 4 | Run 2 | 7 Targeted tests passed | Run 2: partly; automated passes | Run 1's only |  |
| AC-DOWN-12-2 | DOWN-12 | Phase 4 | Run 2 | 1 Not started | Run 2: O; not built | build (Run 3 workstream C, not started) |  |
| AC-DOWN-12-3 | DOWN-12 | Phase 4 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not tested | a test naming the criterion |  |
| AC-PROF-01-1 | PROF-01 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `oneFunctionRemovesAGuestWhollyAndNoRowOfAnyTableNamesItAfterwards`, `theNextStartRemovesA |  |  |
| AC-PROF-01-2 | PROF-01 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `oneFunctionRemovesAGuestWhollyAndNoRowOfAnyTableNamesItAfterwards`, `theNextStartRemovesA |  |  |
| AC-PROF-01-3 | PROF-01 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `oneFunctionRemovesAGuestWhollyAndNoRowOfAnyTableNamesItAfterwards`, `theNextStartRemovesA |  |  |
| AC-PROF-02-1 | PROF-02 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `ProfileIsolationTest.theScanFailsWhenAQueryForgetsTheHiddenSourcesOrTheViewOfTheProfile` |  |  |
| AC-PROF-02-2 | PROF-02 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `ProfileIsolationTest.theScanFailsWhenAQueryForgetsTheHiddenSourcesOrTheViewOfTheProfile` |  |  |
| AC-PROF-03-1 | PROF-03 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadsPagesUiTest.aProfileNeverSeesAnotherProfilesPrivateCopyAndKeepsASharedOneToo` |  |  |
| AC-PROF-03-2 | PROF-03 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure: `DownloadsPagesUiTest.aProfileNeverSeesAnotherProfilesPrivateCopyAndKeepsASharedOneToo` |  |  |
| AC-PROF-04-1 | PROF-04 | Phase 4 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; one engine tested | a test naming the criterion |  |
| AC-PROF-04-2 | PROF-04 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-PROF-05-1 | PROF-05 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-PROF-05-2 | PROF-05 | Phase 4 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not tested by name | a test naming the criterion |  |
| AC-PROF-06-1 | PROF-06 | Phase 4 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not tested | a test naming the criterion |  |
| AC-PROF-06-2 | PROF-06 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-PROF-07-1 | PROF-07 | Phase 4 | Run 2 | 1 Not started | Run 2: O; not built | build (Run 3 workstream C, not started) |  |
| AC-PROF-07-2 | PROF-07 | Phase 4 | Run 2 | 1 Not started | Run 2: O; not built | build (Run 3 workstream C, not started) |  |
| AC-PROF-07-3 | PROF-07 | Phase 4 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not tested | a test naming the criterion |  |
| AC-PROF-08-1 | PROF-08 | Phase 4 | Run 2 | 1 Not started | Run 2: O; measurement and decision owed | decision, then build | needed |
| AC-PROF-08-2 | PROF-08 | Phase 4 | Run 2 | 1 Not started | Run 2: O; measurement and decision owed | decision, then build | needed |
| AC-PROF-09-1 | PROF-09 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `ProfileIsolationTest.everyTableSaysWhoseItIs`, `aTableThatSaysNothingIsSeen` |  |  |
| AC-PROF-09-2 | PROF-09 | Phase 0 | Run 1 | 7 Targeted tests passed | Run 1: Partly met. A: `ProfileWalkTest`, all pages at four sizes; it found B-197. P: [walked on the Fire TV Stick](../../../verification/VE | carried by Run 1's closure into Run 2; in no later record |  |
| AC-PROF-10-1 | PROF-10 | Phase 4 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; one route | a test naming the criterion |  |
| AC-PROF-10-2 | PROF-10 | Phase 4 | Run 2 | 10 Complete | Met at Run 2 closure |  |  |
| AC-PERS-01-1 | PERS-01 | Phase 4 | Run 2 | 1 Not started | Run 2: O; not built | build (Run 3 workstream C, not started) |  |
| AC-PERS-01-2 | PERS-01 | Phase 4 | Run 2 | 1 Not started | Run 2: O; not built | build (Run 3 workstream C, not started) |  |
| AC-PERS-02-1 | PERS-02 | Phase 4 | Run 2 | 6 Compiled, not adequately tested | Run 2: partly; not tested | a test naming the criterion |  |
| AC-PERS-03-1 | PERS-03 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-PERS-03-2 | PERS-03 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-PERS-04-1 | PERS-04 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-PERS-04-2 | PERS-04 | Phase 6 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-PERS-05-1 | PERS-05 | Phase 7 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify | [D-28](DECISIONS.md#pending-decisions) |
| AC-PERS-06-1 | PERS-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `SettingsTest.everySettingHasItsPlaceAndItsNameFindsItFirst` |  |  |
| AC-PERS-06-2 | PERS-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: the same test |  |  |
| AC-PERS-06-3 | PERS-06 | Phase 2 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aRemoteReachesEveryRow` |  |  |
| AC-UPD-01-1 | UPD-01 | Phase 8 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Key custody and the place of urgency, [D-37](DECISIONS.md#pe |
| AC-UPD-01-2 | UPD-01 | Phase 8 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Key custody and the place of urgency, [D-37](DECISIONS.md#pe |
| AC-UPD-02-1 | UPD-02 | Phase 8 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Asked once or only in Settings, [D-37](DECISIONS.md#pending- |
| AC-UPD-02-2 | UPD-02 | Phase 8 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | Asked once or only in Settings, [D-37](DECISIONS.md#pending- |
| AC-UPD-03-1 | UPD-03 | Phase 8 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify | Hand-over in 1.0 or a link first, [D-37](DECISIONS.md#pendin |
| AC-UPD-03-2 | UPD-03 | Phase 8 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify | Hand-over in 1.0 or a link first, [D-37](DECISIONS.md#pendin |
| AC-UPD-03-3 | UPD-03 | Phase 8 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify | Hand-over in 1.0 or a link first, [D-37](DECISIONS.md#pendin |
| AC-UPD-04-1 | UPD-04 | Phase 8 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-UPD-05-1 | UPD-05 | Phase 8 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify | Confirm not using the library, [D-37](DECISIONS.md#pending-d |
| AC-UPD-06-1 | UPD-06 | Phase 8 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-UPD-07-1 | UPD-07 | Phase 8 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-UPD-08-1 | UPD-08 | Phase 8 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-UPD-08-2 | UPD-08 | Phase 8 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-UPD-09-1 | UPD-09 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `LibraryBackupTest.aProcessThatEndsInTheMiddleLeavesWhatThereWas`, `aChangeThatFailsAtAnyStepLeav |  |  |
| AC-UPD-09-2 | UPD-09 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: VM: the copy opened by the published Beta 3 in the Linux VM,  |  |  |
| AC-UPD-09-3 | UPD-09 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `withTooLittleRoomNothingStartsAndWhatIsNeededIsSaid` |  |  |
| AC-UPD-09-4 | UPD-09 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `aDamagedCopyStopsTheChangeBeforeItBegins` |  |  |
| AC-UPD-10-1 | UPD-10 | Phase 8 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-UPD-10-2 | UPD-10 | Phase 8 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-UPD-11-1 | UPD-11 | Phase 8 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-UPD-11-2 | UPD-11 | Phase 8 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-UPD-12-1 | UPD-12 | Phase 0 | Run 1 | 12 Blocked | Run 1: Open. The workflow is ready and its tests pass. No candidate was run: nothing is pushed | CI or a signed candidate, after an approved push | push approval |
| AC-UPD-12-2 | UPD-12 | Phase 0 | Run 1 | 7 Targeted tests passed | Run 1: Partly met. The number is above Beta 3's (A). VM: [the published Beta 3's library opened by Beta 4](../../../verification/VERIFICATI | carried by Run 1's closure into Run 2; in no later record |  |
| AC-UPD-12-3 | UPD-12 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `tools/release/test_release_workflow.py` |  |  |
| AC-PERF-01-1 | PERF-01 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: P: ten starts each of the published Beta 3 and Beta 4 on the  |  |  |
| AC-PERF-01-2 | PERF-01 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: P: not reproduced: Beta 4 2,141 ms and Beta 3 2,154 ms in the median. Conditions: files in the syste |  |  |
| AC-PERF-02-1 | PERF-02 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Research required; researched in Run 3 (run-3/) | build and verify | Targets and any change of runtime, [D-39](DECISIONS.md#pendi |
| AC-PERF-02-2 | PERF-02 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Research required; researched in Run 3 (run-3/) | build and verify | Targets and any change of runtime, [D-39](DECISIONS.md#pendi |
| AC-PERF-03-1 | PERF-03 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Research required; researched in Run 3 (run-3/) | build and verify | Target, [D-39](DECISIONS.md#pending-decisions) |
| AC-PERF-03-2 | PERF-03 | Phase 7 | Not yet run | 2 Research complete | Before the programme: Research required; researched in Run 3 (run-3/) | build and verify | Target, [D-39](DECISIONS.md#pending-decisions) |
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
| AC-WIN-02-1 | WIN-02 | Phase 8 | Not yet run | 12 Blocked | Blocked by an external dependency | build and verify | [D-41](DECISIONS.md#pending-decisions) |
| AC-WIN-02-2 | WIN-02 | Phase 8 | Not yet run | 12 Blocked | Blocked by an external dependency | build and verify | [D-41](DECISIONS.md#pending-decisions) |
| AC-LINUX-01-1 | LINUX-01 | Phase 7 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify | [D-34](DECISIONS.md#pending-decisions) |
| AC-LINUX-01-2 | LINUX-01 | Phase 7 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify | [D-34](DECISIONS.md#pending-decisions) |
| AC-LINUX-01-3 | LINUX-01 | Phase 7 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify | [D-34](DECISIONS.md#pending-decisions) |
| AC-LINUX-02-1 | LINUX-02 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: D: LINUX-PACKAGES.md |  |  |
| AC-LINUX-03-1 | LINUX-03 | Phase 10 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify | Hardware, [D-38](DECISIONS.md#pending-decisions) |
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
| AC-UX-20-1 | UX-20 | Phase 10 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-UX-20-2 | UX-20 | Phase 10 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-UX-21-1 | UX-21 | Phase 10 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-UX-21-2 | UX-21 | Phase 10 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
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
| AC-UX-29-2 | UX-29 | Run 3 (added) | Run 3 | 5 Implemented, not compiled | S1: queue limit 40 ms on feat/run3-sounds (e8dca4c1), not compiled, not merged | compile and test; 10 s hold measured on the physical Fire TV | D-64 (approved) |
| AC-UX-29-3 | UX-29 | Run 3 (added) | Run 3 | 7 Targeted tests passed | SoundQueueTest, AndroidSoundsTest (B-203) | physical Fire TV check |  |
| AC-UX-29-4 | UX-29 | Run 3 (added) | Run 3 | 5 Implemented, not compiled | S1: volume with preview on feat/run3-sounds (e8dca4c1), not compiled, not merged | compile, MenuSoundsTest, SettingsTest; merge |  |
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
| AC-WEB-01-1 | WEB-01 | Phase 9 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify | [D-42](DECISIONS.md#pending-decisions) |
| AC-WEB-02-1 | WEB-02 | Phase 9 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify | [D-42](DECISIONS.md#pending-decisions) |
| AC-WEB-03-1 | WEB-03 | Phase 9 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-WEB-04-1 | WEB-04 | Phase 9 | Not yet run | 1 Not started | Before the programme: Missing | build and verify | Place and length, [D-42](DECISIONS.md#pending-decisions) |
| AC-WEB-04-2 | WEB-04 | Phase 9 | Not yet run | 1 Not started | Before the programme: Missing | build and verify | Place and length, [D-42](DECISIONS.md#pending-decisions) |
| AC-WEB-04-3 | WEB-04 | Phase 9 | Not yet run | 1 Not started | Before the programme: Missing | build and verify | Place and length, [D-42](DECISIONS.md#pending-decisions) |
| AC-WEB-05-1 | WEB-05 | Phase 9 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-WEB-06-1 | WEB-06 | Phase 9 | Not yet run | 1 Not started | Before the programme: Research required | build and verify | [D-42](DECISIONS.md#pending-decisions) |
| AC-WEB-07-1 | WEB-07 | Phase 9 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify | [D-42](DECISIONS.md#pending-decisions) |
| AC-WEB-08-1 | WEB-08 | Phase 9 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-WEB-09-1 | WEB-09 | Phase 9 | Not yet run | 1 Not started | Before the programme: Missing | build and verify |  |
| AC-WEB-10-1 | WEB-10 | Phase 9 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-WEB-11-1 | WEB-11 | Phase 9 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-WEB-12-1 | WEB-12 | Phase 9 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-WEB-13-1 | WEB-13 | Phase 10 | Not yet run | 1 Not started | Before the programme: Missing | build and verify |  |
| AC-WEB-13-2 | WEB-13 | Phase 10 | Not yet run | 1 Not started | Before the programme: Missing | build and verify |  |
| AC-WEB-14-1 | WEB-14 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: the website's tests and its link check |  |  |
| AC-SEC-01-1 | SEC-01 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: A: `SecretsLeaveNoTraceTest`, `RedactionTest` |  |  |
| AC-SEC-02-1 | SEC-02 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-SEC-02-2 | SEC-02 | Phase 5 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify |  |
| AC-SEC-03-1 | SEC-03 | Phase 8 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | [D-37](DECISIONS.md#pending-decisions) |
| AC-SEC-03-2 | SEC-03 | Phase 8 | Not yet run | 2 Research complete | Before the programme: Missing; researched in Run 3 (run-3/) | build and verify | [D-37](DECISIONS.md#pending-decisions) |
| AC-SEC-04-1 | SEC-04 | Phase 7 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-SEC-05-1 | SEC-05 | Phase 10 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-SEC-05-2 | SEC-05 | Phase 10 | Not yet run | 4 In progress / partial | Before the programme: Implemented, needs refinement | build and verify |  |
| AC-QA-01-1 | QA-01 | Phase 0 | Run 1 | 12 Blocked | Run 1: Partly met. A: `Beta3MigrationTest` on Windows 11. It has not run in CI, because nothing is pushed | CI or a signed candidate, after an approved push | push approval |
| AC-QA-02-1 | QA-02 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: D: VERIFICATION.md |  |  |
| AC-QA-02-2 | QA-02 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: Tests whose wording or place changed on purpose were brought up to date; none was loosened to pass o |  |  |
| AC-QA-03-1 | QA-03 | Phase 10 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify | [D-38](DECISIONS.md#pending-decisions) |
| AC-QA-03-2 | QA-03 | Phase 10 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify | [D-38](DECISIONS.md#pending-decisions) |
| AC-QA-04-1 | QA-04 | Phase 10 | Not yet run | 4 In progress / partial | Before the programme: Partially implemented | build and verify |  |
| AC-QA-05-1 | QA-05 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: P: the sessions of 2026-12-13 and 14 |  |  |
| AC-QA-05-2 | QA-05 | Phase 0 | Run 1 | 10 Complete | Met at Run 1 closure: D: section D below |  |  |
| AC-PLAY-17-1 | PLAY-17 | Run 3 (added) | Run 3 | 9 Physical verified | Windows round trip in a real window, physical (Run 3 V) |  |  |
| AC-PLAY-17-2 | PLAY-17 | Run 3 (added) | Run 3 | 11 Deferred / superseded with approval | Native Linux deferred by D-76; WSL2 adapter result only | Linux desktop session when a Linux machine exists | D-76 |
| AC-PLAY-17-3 | PLAY-17 | Run 3 (added) | Run 3 | 7 Targeted tests passed | Run 3 V; automated | output-device change and mute on Windows, physical |  |
| AC-PLAY-17-4 | PLAY-17 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 V; full suites at e9ee1068 |  |  |
| AC-PLAY-17-5 | PLAY-17 | Run 3 (added) | Run 3 | 8 Consolidated automated passed | Run 3 V; full suites at e9ee1068 |  |  |
