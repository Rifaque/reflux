# Run 2: state of the five interrupted workstreams

**As of 2026-12-14, 10:30.** All five stopped at the usage limit at about 04:10 and were found whole. None is merged into `feat/beta-4-foundations`. What is said here was read from the trees, the commits and the last test output, not from the assignments.

## Where everything is

`W` below is `../reflux-worktrees/`, beside the repository's folder. It was moved there from a temporary folder; the status of every tree was the same before and after.

| Path | What |
| --- | --- |
| `W/home`, `W/coll`, `W/details`, `W/search`, `W/store` | The five working trees, with their unfinished changes uncommitted |
| branches `wip/beta-4-{coll,details,search,store}-2026-12-14` | A snapshot commit of each tree's unfinished state. A safety copy only: never merge it, delete it when the work is committed properly. `home` has none because its tree is clean |
| `W/notes/<name>.md` | The full assignment of each workstream; for `home` and `coll` also a detailed note of their work (files, faults met, decisions, what is pending) |
| `W/notes/shots-<name>/` | The pictures rendered so far |
| `W/notes/logs/` | The last build and test output |
| `W/notes/README.md` | Where the complete transcripts are and how to read the end of one |
| `W/tools/` | `BRIEF.md` (rules for every workstream), `g.sh` (Gradle, two builds at most), `ut.sh` (interface tests), `sum.sh` (counts), `shard.sh`, `rec.py` (a record with its criteria), `contact.py` (contact sheets), the Fire TV and Windows scripts |

Old notes name the trees `…/scratchpad/w-<name>`; read that as `W/<name>`.

## Overview

| Workstream | Records | Base | Committed | Uncommitted | Builds | Failing at the stop | Merged |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Home | HOME-01, 02, 05, 06, 08 | `558102f` | `c8c8c11`, `c232690` | Nothing | Yes | 5 of 6 in `HeroRendersTest` (the harness for pictures) | No |
| Collections | LIB-08, 09, 10; HOME-03, 04 | `558102f` | `b96cf8f`, `6482e3f` | 8 changed, 5 new files: HOME-03 and 04 | Yes | 1 in `HomeRowsChosenUiTest` | No |
| Details | DETAIL-01, 02, 04, 05 | `558102f` | `1be416b`, `9b9cf35` | 4 changed, 5 new files: DETAIL-05, start of 02 and 04 | Yes | 4 | No |
| Search | SEARCH-04, 02 | `06966ee` | `d9f872d` | 15 changed, 2 new files: SEARCH-02, Left in the empty field | Main code yes; **tests do not compile** | 1 known, more unknown | No |
| Storage | Data and rules for DOWN-04 to 12, PROF-01 to 03, PROF-10, PERS-02 | `06966ee` | `65422ba` | 9 changed, 3 new files: rules and functions | `:library` yes (checked again on 2026-12-14 after the move); `:ui` and the applications not tried | Not run since the uncommitted changes | No |

All were done by Sonnet workstreams; the identifiers are in `W/notes/README.md`. An identifier can only be continued from the machine and account that started it; otherwise start a new workstream with the note and the tree.

## 1. Home

- **Done:** rows made by rule, each with its reason, limited repeats, order by day and profile; the hero by claims H1 to H8 and H13 of [HERO-DESIGN.md](HERO-DESIGN.md): swipe with a finger, works that are away left out while one can play, a plain sentence and Sources when none can, height by window, one press to Next with a remote.
- **Files:** `library/…/HomeRules.kt` (new), `Home.kt`; `ui/…/screens/HomeScreen.kt`, `components/Controls.kt`, `state/AppState.kt`, `state/Models.kt`; `design/…/Motion.kt`; tests `HomeRulesTest`, `HeroSwipeTest`, `HeroStatesTest`, `HeroRendersTest`, `HomeFocusTest` and others; `Fixtures.kt` (the test library's files now have different dates).
- **Tests:** `:library:jvmTest` 379 run, 0 failed, 1 skipped (at `c8c8c11`). Interface: 55 run, 3 failed; those were fixed and `HomeFocusTest` with `HeroSwipeTest` gave 17 run, 0 failed. `HeroRendersTest`: 6 run, 5 failed.
- **Not run:** the whole interface suite, which the changed test library can affect; any device.
- **Criteria, as the workstream saw them, not yet checked:** HOME-01 all five met; HOME-02-1 and -2 met, -3 and -4 without a test of their own; HOME-05 met; HOME-06-1 and 5 to 8 have tests; HOME-08 needs the pictures.
- **Blockers:** none.
- **Next:** (1) `cd W/home; bash ../tools/ut.sh '*HeroRendersTest*'` and fix the five: the awaited texts do not appear in that harness ("Recently Added", "Nothing to watch here yet") and a node is missing. (2) Contact sheets for normal, loading, empty, all away, some away, long title, 100 and 200 % text at the six sizes; look at them; correct. (3) Add the Home section to [REVIEW-SHEET.md](REVIEW-SHEET.md). (4) Run the list of classes in `W/notes/home.md`, section 7, item 3. (5) Merge.

## 2. Collections, and Home by choice

- **Done and committed:** collections managed in the library; a smart collection keeps a view and still reads the old text (D-24 as recommended); the Collections page, collection pages, add, arrange, rename, delete with undo.
- **Written, not committed (HOME-03, 04):** rows a person chooses for Home. New: `library/…/HomeRowsChosen.kt`, `ui/…/state/HomeChoices.kt`, `HomeRowsChosenTest`, `HomeRowsChosenUiTest`, `CollectionsRenderTest`. Changed: `Collections.kt`, `Home.kt`, `HomeLayoutScreen.kt`, `HomeScreen.kt`, `Models.kt`, `CollectionsUiTest`, `CHANGELOG.md`, `docs/product/NAVIGATION.md`.
- **Tests:** library classes 24 run, 0 failed. Five failures in `DetailActionsLayoutTest` (3) and `NavigationTest` (2) after the new section and action came in were seen in a run of 98; both classes passed in the next run of 36. Last run: `HomeRowsChosenUiTest.aCollectionIsAddedToHomeMovedFirstAndTakenOff` fails, "Move Friday picks up" is not found.
- **Not run:** `ProfileWalkTest` after the Home part, the whole library module, the whole interface suite.
- **Blockers:** none.
- **Next:** (1) `cd W/coll; bash ../tools/ut.sh '*HomeRowsChosenUiTest*'`: find whether the button is off the screen or its name is different (`HomeLayoutScreen.kt`, near line 64); the test had just been changed, so check that it still proves that the row moved. (2) Commit HOME-03 and 04. (3) Look at the sheets in `W/notes/shots-coll/`. (4) Section in REVIEW-SHEET.md. (5) Remaining walks: `W/notes/coll.md`, section 7, item 4. (6) Merge after Home.
- **Choice made, to be confirmed by review:** Collections stands after Shows in the sidebar and the rail; on a phone it is a tab in the row of pins, not in the bottom bar. A collection is arranged with up and down, not by dragging.

## 3. Details

- **Done and committed:** the page split into versions, episodes and cast files; DETAIL-01: the main action says where it picks up and why it cannot play; undo after marking a show.
- **Written, not committed:** DETAIL-05, the choice of season (`SeasonSwitch.kt`, `SeasonSwitchTest`, `Navigator.kt` with an optional season and episode); beginnings of DETAIL-04 (`DetailsSheet.kt`, `EpisodeRows.kt`) and of DETAIL-02 (`library/…/MoreLikeThis.kt`, no test yet). `RefluxApp.kt` and `DetailsScreen.kt` are changed for them.
- **Delete before a commit:** `ui/src/jvmTest/kotlin/dev/reflux/ui/ZzDebugTest.kt`, a probe.
- **Tests:** last run 15, 4 failed: three in `SeasonSwitchTest` (`theChosenSeasonIsSaidAsSelected…`: null instead of "Season 18, 2 episodes"; `onATelevisionDownFromTheSeasons…` and `goingToAnotherSeasonAndBack…`: the seasons never appear) and `EpisodeVersionsUiTest.theRemoteReachesAnEpisodesVersionsAndComesBack` (focus does not come to the first episode).
- **Not known:** whether the last failure is a fault of the new order of focus or of the test. It passed before this work, so treat it as a regression.
- **Blockers:** none.
- **Next:** (1) `cd W/details; bash ../tools/ut.sh '*SeasonSwitchTest*' '*EpisodeVersionsUiTest*'`. The probe was testing whether the test's library with three seasons of two episodes shows its seasons at all. (2) Commit DETAIL-05. (3) DETAIL-04, then DETAIL-02 (at least three works, never one that is away, itself or the same twice, the reason true). (4) Pictures at six sizes, twenty seasons, long titles, 200 % text. (5) CHANGELOG, product documents, REVIEW-SHEET.md.

## 4. Search

- **Done and committed (SEARCH-04):** one mistake forgiven in a word of five letters or more, listed after what was found as typed; original titles and surnames; a fixed list of queries with the expected first result. 34 run, 0 failed.
- **Written, not committed (SEARCH-02):** `library/…/SearchOffer.kt` (suggestions) and its use in `SearchScreen.kt`, `SearchModels.kt`, `Models.kt`, `AppState.kt`, `RefluxApp.kt`; Left in the empty field of a television goes to the sidebar (`TextEntry.kt`, `SearchFieldLeftTest`); a measurement in `SearchPerformanceTest`; `KeptPageUiTest`, `PageStatesTest`, `PointerTest`, `ScreensTest`, `SearchDesignTest` follow the new page; CHANGELOG, `INPUT_MODEL.md`, `NAVIGATION.md`.
- **Tests:** they do not compile: `SearchDesignTest.kt` line 223 (an unresolved `it`) and lines 240 and 241 (the import of `dev.reflux.ui.state.rememberSearch` is missing). Before that `SearchFieldLeftTest.leftInTheEmptyFieldReachesTheNavigationOnATelevision` failed ("Timed out waiting for the navigation"); it was changed afterwards and not run since.
- **Blockers:** none.
- **Next:** (1) Mend those three lines. (2) `cd W/search; bash ../tools/ut.sh '*SearchFieldLeftTest*' '*SearchDesignTest*' '*PhoneSearchTest*' '*KeptPageUiTest*' '*PageStatesTest*' '*PointerTest*' '*ScreensTest*'`. (3) Read the changes of existing tests: each must follow from a wanted change of the page, not hide a fault. (4) Commit; time of the search against the size of the library; sheets; REVIEW-SHEET.md.

## 5. Storage for downloads and profiles

- **Done and committed:** step 1 of five: format 10 (`9.sqm`): the order, waiting, retries and origin of a download, who keeps a copy, the rule for next episodes, hidden sources, guest and manager marks, chosen artwork. 74 run, 0 failed, with the library of Beta 3.
- **Written, not committed:** steps 2 to 5. New: `core/…/offline/DownloadRules.kt` (order, waiting, retries, next episodes, finished copies, stale copies, versions of one work), `library/…/DownloadKeeping.kt` (what the pages will call for downloads), `library/…/SharedDevice.kt` (hidden sources, guest, who manages). Changed: `core/…/offline/Offline.kt`, `library/…/{Downloads,Library,Mapping,Models,Offline,Profiles,WatchSync}.kt`, `Library.sq`.
- **Tests:** **none for anything uncommitted.** It was about to write those of the rules.
- **Security:** unfinished and the most delicate part of Run 2. That a hidden source is left out of *every* query, that a guest leaves nothing behind and that nothing is told to a server for a guest has not been shown by any test.
- **Blockers:** none. **Everything in Phase 4 waits for it.**
- **Next:** (1) Tests for `DownloadRules.kt`, with the random test of a thousand states for finished copies. (2) Extend `ProfileIsolationTest`'s reading of the queries so that one that forgets the hidden sources fails. (3) Tests for keepers, private copies, the guest and its removal at the next start. (4) `:library:jvmTest` and `:core:jvmTest` whole with `--rerun`; compile `:ui`, `:desktop:app`, `:android:app`. (5) Commit by step. (6) Its public functions are the interface for the pages of Phase 4: `grep -n "^fun Library" W/store/library/src/commonMain/kotlin/dev/reflux/library/{DownloadKeeping,SharedDevice}.kt`.

## Records of Phase 4 that nobody has started

| Work | Records |
| --- | --- |
| Downloads page, its queue, failures, versions, seasons, sign in the navigation | DOWN-02 to 07, 11, 12 |
| Android: transfer in the background, notification, rules for network and battery | DOWN-01, 10 |
| Next episodes and finished copies, on the screen | DOWN-08, 09 (D-54 as recommended) |
| Profiles: guest, sources, preferences, switching, PIN, shared devices, research on parental controls | PROF-01 to 08, 10 (D-35 as recommended; no age limit) |
| Presentation and artwork | PERS-01, 02 |

## Overlaps and the order of merging

| Files | Touched by |
| --- | --- |
| `ui/…/state/Models.kt`, `AppState.kt` | home (both), coll, details, search |
| `ui/…/RefluxApp.kt` | coll, details, search |
| `ui/…/screens/HomeScreen.kt`, `library/…/Home.kt` | home, coll; `HomeScreen.kt` also on the main line (B-200: do not lose `scrimsInOnePass` and `drawScrims`) |
| `ui/…/state/Navigator.kt`, `screens/DetailsScreen.kt` | coll, details |
| `library/…/db/Library.sq` | coll, store |
| `library/…/Library.kt` | search, store |
| `components/Controls.kt` | home, and the main line (`4ba65e8`) |
| `CHANGELOG.md`, `docs/product/*`, `REVIEW-SHEET.md` | all |
| `Fixtures.kt` (dates of the files) | home; it can change what other trees' tests see |

**Safe side by side:** details, search and store. Home and coll share Home: finish Home first, or let coll finish only its failing test meanwhile.

**Merge one at a time, by cherry-pick onto `feat/beta-4-foundations`, with the tests of the touched pages after each:** home, coll, details, search, store. Store is last because it changes the format; nothing of Phase 4's pages starts before it is in.
