# Execution state: end of Run 1, Run 2, preparation of Run 3

**Updated:** 2026-12-15 · **Branch:** `feat/beta-4-foundations` (also on GitHub since the developer's push of 2026-12-14) · **Code last tested as a whole:** `ade3703` (old hash); whole run of `96faceca` under way

Continue with [OVERNIGHT-HANDOVER.md](OVERNIGHT-HANDOVER.md), [RUN-2-WORKSTREAM-STATE.md](RUN-2-WORKSTREAM-STATE.md) and [NEXT-AGENT-STARTUP.md](NEXT-AGENT-STARTUP.md). **Hashes in documents written before 2026-12-14 evening are from before the developer's history rewrite**; find commits by subject.

| Stage | State |
| --- | --- |
| A. Recovery and baseline | Recovery done (table below). Whole test run of `96faceca` running in `../reflux-worktrees/verify` (`tools/fullrun.sh`, results in `tools/fullrun-96faceca.txt`) |
| B. Run 1 | **Closed 2026-12-15.** Whole run of `96faceca`: 2,256 tests, 2 failures, both settled (`669f0ebf`, `4607a642`). Criteria: 135 Met, 10 Partly, 1 Open of 146. Owed and carried into Run 2: CI, a signed candidate, an installed Beta 3 updated on Windows and Android, the phone and tablet checks, B-200 (improved, not resolved). [RUN-1-CLOSURE.md](RUN-1-CLOSURE.md) |
| C. Run 2 (Phases 3 and 4) | Home, Details, Search and Storage resumed in their own trees on 2026-12-15. Collections waits for Home (both change `HomeScreen.kt`). Phase 4 pages not started |
| D. Research for Run 3 | Not started |
| E. GitHub contributor list | Investigated; correction prepared and rehearsed, not applied: [GITHUB-CONTRIBUTOR-CLEANUP.md](GITHUB-CONTRIBUTOR-CLEANUP.md). Must not run while a workstream commits |

## Recovery, 2026-12-15

Git: `feat/beta-4-foundations` at `96faceca`, clean, 75 commits ahead of `beta-4`, no merge, rebase or cherry-pick under way. Every local branch equals its counterpart on GitHub (the developer's rewrite and push of 2026-12-14 included the feature and `wip` branches), so local trees and the remote share one history: nothing in the trees rests on a pre-rewrite parent.

| Workstream | Tree, branch | Head | Uncommitted | Safety copy | Last done | Remaining |
| --- | --- | --- | --- | --- | --- | --- |
| Home | `W/home`, `feat/beta-4-home` | `c7e6a6c3` | none | none needed | Hero UI committed | `HeroRendersTest` (5 of 6), sheets, review section, tests together |
| Collections | `W/coll`, `feat/beta-4-coll` | `2f54799d` | 13 lines | `wip/…-coll`: parent = head, files identical | Collections committed; Home by choice written | `HomeRowsChosenUiTest`, commit, sheets |
| Details | `W/details`, `feat/beta-4-details` | `1d3421d9` | 9 lines | `wip/…-details`: identical | DETAIL-01 committed; seasons written | 4 failing tests (one a regression of remote focus), DETAIL-05, 04, 02 |
| Search | `W/search`, `feat/beta-4-search` | `676f812b` | 17 lines | `wip/…-search`: identical | SEARCH-04 committed; SEARCH-02 written | Three lines that do not compile, then tests |
| Storage | `W/store`, `feat/beta-4-store` | `ab9eb579` | 12 lines | `wip/…-store`: identical | Format 10 committed; rules written | Review, isolation and rule tests, commit |

"Identical": the safety branch's parent is the tree's head, and `git diff <wip>` over the tree (untracked files included) is empty. Nothing is lost. `W` = `../reflux-worktrees/`. `tools/slot1.who` held a stale line from 2026-12-14 with no slot folder: harmless.

## Merged onto `feat/beta-4-foundations` (2026-12-15)

| Workstream | Commits on the branch | Tests after the merge |
| --- | --- | --- |
| Home (HOME-01, 02, 05, 06, 08) | `51066b22`, `a7bb7390`, `e6b72450`; test correction `3c486283` | 16 UI classes 139 run, 1 failed (`TelevisionTest`, an expectation made old by AC-HOME-02-1; corrected, 5 of 5 then); library 388, 0 failed |
| Sounds (B-203) | `6d59c7bd` | desktop 8, Android 6, UI 22: 0 failed. Fire TV: keys sent by adb make no sound, so the device check is owed with the physical remote |
| Storage (data of DOWN-04 to 12, PROF-01 to 03, 10, PERS-02) | `d6f1339d`, `dd30b4c2`, then format 10 `7e1fd878` (picked last: the two before it do not build alone) | core and library 842, 0 failed, 1 skipped; 102 UI tests of profiles, downloads and Home, 0 failed |
| Search (SEARCH-02, 04; Left in an empty field) | `6f27e8c5`, `2d270cf4`, then SEARCH-04 `72168d28` (picked last, as above) | running |
| detekt finding of the whole run | `669f0ebf` (`SourceRegistry.retry`) | detekt and the registry's tests pass |

Merging lesson: take every commit from `git merge-base`, not those a report lists.

Storage closed (2026-12-15): its branch's three commits (`ab9eb579`, `50c2e9a5`, `6633b0e9`) are all on this branch as equivalent patches (`git cherry`); its tree is clean and its work stopped. Its follow-ups, open:
- Measure what the visibility conditions (hidden sources, guests) cost the library's queries.
- `CHANGELOG.md` and `docs/product/OFFLINE.md` for the download queue, keepers, guests and hidden sources.
- Who may manage the device is enforced in the interface and services, not in the library (the Profiles pages' guards in `RefluxApp.Screen()` and `AppState.managingNow()`).

## How the rest of Run 2 is run (from 2026-12-15, 15:50)

At most two implementation workstreams at once; a third only for a bounded investigation. No replacement starts by itself. Tests in three tiers: the touched behaviour after a change, the touched modules after a merge, everything once at Run 2's closure. Scope is frozen to the list below; the recommendation engine, the sound palette and the show-details redesign stay in later runs.

| # | Work | Who | State (2026-12-15, evening) | Next |
| --- | --- | --- | --- | --- |
| 1 | Details (DETAIL-02, 04, 05) | merged | `7d7661f0` to `e1d89320` | device checks |
| 2 | Collections and Home by choice (LIB-08 to 10, HOME-03, 04) | merged | `e5f41670` to `05952d0c`; TV rail fix after | the developer's review of its five choices |
| 3 | Downloads pages | merged | `81eca304` (failures fixed); open in scope: DOWN-05 folder choice, DOWN-11 newer version, DOWN-12 "On this device" filter and Home with every source away, grid, size sort, source filter, `OfflinePanel` to `release`, focus after a completed copy | a second pass after 5 |
| 4 | Profiles pages | merged | `75e88f69`, `08231a04`, `bdc1ac64`; Search after a switch: no leak (the test read the empty-state line). Not shown failing alone: the `managingNow()` guards, guests removed at start | renders, PROF-08 measurements |
| 5 | Android background transfer (DOWN-01, DOWN-10) | Sonnet, `W/bgdl` | in progress | device: 5 GB with the screen off |
| 6 | HOME-11 | Sonnet, `W/home11` | in progress | device timings |
| 7 | SEARCH-07 (Run 2 part) | Opus | `9e50a70e`, 5 tests | Run 3: stills by identifiers; Run 4: layouts |
| 8 | HOME-09 Latest | Opus | `4b08a785`, `4d3439b4` (waits for four works) | none |
| 9 | B-201 fixed, B-202 not reproduced | Opus | `6d3a5726` | B-202 on the Pad 7 |
| 10 | Fire TV sound check (B-203) | the developer, with the remote | owed | none |
| 11 | Baseline after the merges: ten UI failures | Sonnet, fixed | `92382c94` to `9ece9b1d`; combined targeted run 172, then 1 fixed (`bdc1ac64`) | none |
| 12 | Run 2 closure: whole run, RUN-2-CLOSURE.md | Opus | not started | 5, 6 |


Whole run of `96faceca`: 2,256 tests, 2 failures, both settled (`669f0ebf`, `4607a642`). Criteria: 135 Met, 10 Partly, 1 Open of 146. Owed and carried into Run 2: CI, a signed candidate, an installed Beta 3 updated on Windows and Android, the phone and tablet checks, B-200 (improved, not resolved). [RUN-1-CLOSURE.md](RUN-1-CLOSURE.md) |
| C. Run 2 (Phases 3 and 4) | Home, Details, Search and Storage resumed in their own trees on 2026-12-15. Collections waits for Home (both change `HomeScreen.kt`). Phase 4 pages not started |
| D. Research for Run 3 | Not started |
| E. GitHub contributor list | Investigated; correction prepared and rehearsed, not applied: [GITHUB-CONTRIBUTOR-CLEANUP.md](GITHUB-CONTRIBUTOR-CLEANUP.md). Must not run while a workstream commits |

## Recovery, 2026-12-15

Git: `feat/beta-4-foundations` at `96faceca`, clean, 75 commits ahead of `beta-4`, no merge, rebase or cherry-pick under way. Every local branch equals its counterpart on GitHub (the developer's rewrite and push of 2026-12-14 included the feature and `wip` branches), so local trees and the remote share one history: nothing in the trees rests on a pre-rewrite parent.

| Workstream | Tree, branch | Head | Uncommitted | Safety copy | Last done | Remaining |
| --- | --- | --- | --- | --- | --- | --- |
| Home | `W/home`, `feat/beta-4-home` | `c7e6a6c3` | none | none needed | Hero UI committed | `HeroRendersTest` (5 of 6), sheets, review section, tests together |
| Collections | `W/coll`, `feat/beta-4-coll` | `2f54799d` | 13 lines | `wip/…-coll`: parent = head, files identical | Collections committed; Home by choice written | `HomeRowsChosenUiTest`, commit, sheets |
| Details | `W/details`, `feat/beta-4-details` | `1d3421d9` | 9 lines | `wip/…-details`: identical | DETAIL-01 committed; seasons written | 4 failing tests (one a regression of remote focus), DETAIL-05, 04, 02 |
| Search | `W/search`, `feat/beta-4-search` | `676f812b` | 17 lines | `wip/…-search`: identical | SEARCH-04 committed; SEARCH-02 written | Three lines that do not compile, then tests |
| Storage | `W/store`, `feat/beta-4-store` | `ab9eb579` | 12 lines | `wip/…-store`: identical | Format 10 committed; rules written | Review, isolation and rule tests, commit |

"Identical": the safety branch's parent is the tree's head, and `git diff <wip>` over the tree (untracked files included) is empty. Nothing is lost. `W` = `../reflux-worktrees/`. `tools/slot1.who` held a stale line from 2026-12-14 with no slot folder: harmless.

## Merged onto `feat/beta-4-foundations` (2026-12-15)

| Workstream | Commits on the branch | Tests after the merge |
| --- | --- | --- |
| Home (HOME-01, 02, 05, 06, 08) | `51066b22`, `a7bb7390`, `e6b72450`; test correction `3c486283` | 16 UI classes 139 run, 1 failed (`TelevisionTest`, an expectation made old by AC-HOME-02-1; corrected, 5 of 5 then); library 388, 0 failed |
| Sounds (B-203) | `6d59c7bd` | desktop 8, Android 6, UI 22: 0 failed. Fire TV: keys sent by adb make no sound, so the device check is owed with the physical remote |
| Storage (data of DOWN-04 to 12, PROF-01 to 03, 10, PERS-02) | `d6f1339d`, `dd30b4c2`, then format 10 `7e1fd878` (picked last: the two before it do not build alone) | core and library 842, 0 failed, 1 skipped; 102 UI tests of profiles, downloads and Home, 0 failed |
| Search (SEARCH-02, 04; Left in an empty field) | `6f27e8c5`, `2d270cf4`, then SEARCH-04 `72168d28` (picked last, as above) | running |
| detekt finding of the whole run | `669f0ebf` (`SourceRegistry.retry`) | detekt and the registry's tests pass |

Merging lesson: take every commit from `git merge-base`, not those a report lists.

Storage closed (2026-12-15): its branch's three commits (`ab9eb579`, `50c2e9a5`, `6633b0e9`) are all on this branch as equivalent patches (`git cherry`); its tree is clean and its work stopped. Its follow-ups, open:
- Measure what the visibility conditions (hidden sources, guests) cost the library's queries.
- `CHANGELOG.md` and `docs/product/OFFLINE.md` for the download queue, keepers, guests and hidden sources.
- Who may manage the device is enforced in the interface and services, not in the library (the Profiles pages' guards in `RefluxApp.Screen()` and `AppState.managingNow()`).

## How the rest of Run 2 is run (from 2026-12-15, 15:50)

At most two implementation workstreams at once; a third only for a bounded investigation. No replacement starts by itself. Tests in three tiers: the touched behaviour after a change, the touched modules after a merge, everything once at Run 2's closure. Scope is frozen to the list below; the recommendation engine, the sound palette and the show-details redesign stay in later runs.

| # | Work | Who | State (2026-12-15, evening) | Next |
| --- | --- | --- | --- | --- |
| 1 | Details (DETAIL-02, 04, 05) | merged | `7d7661f0` to `e1d89320` | device checks |
| 2 | Collections and Home by choice (LIB-08 to 10, HOME-03, 04) | merged | `e5f41670` to `05952d0c`; TV rail fix after | the developer's review of its five choices |
| 3 | Downloads pages | merged | `81eca304` (failures fixed); open in scope: DOWN-05 folder choice, DOWN-11 newer version, DOWN-12 "On this device" filter and Home with every source away, grid, size sort, source filter, `OfflinePanel` to `release`, focus after a completed copy | a second pass after 5 |
| 4 | Profiles pages | merged | `75e88f69`, `08231a04`, `bdc1ac64`; Search after a switch: no leak (the test read the empty-state line). Not shown failing alone: the `managingNow()` guards, guests removed at start | renders, PROF-08 measurements |
| 5 | Android background transfer (DOWN-01, DOWN-10) | Sonnet, `W/bgdl` | in progress | device: 5 GB with the screen off |
| 6 | HOME-11 | Sonnet, `W/home11` | in progress | device timings |
| 7 | SEARCH-07 (Run 2 part) | Opus | `9e50a70e`, 5 tests | Run 3: stills by identifiers; Run 4: layouts |
| 8 | HOME-09 Latest | Opus | `4b08a785`, `4d3439b4` (waits for four works) | none |
| 9 | B-201 fixed, B-202 not reproduced | Opus | `6d3a5726` | B-202 on the Pad 7 |
| 10 | Fire TV sound check (B-203) | the developer, with the remote | owed | none |
| 11 | Baseline after the merges: ten UI failures | Sonnet, fixed | `92382c94` to `9ece9b1d`; combined targeted run 172, then 1 fixed (`bdc1ac64`) | none |
| 12 | Run 2 closure: whole run, RUN-2-CLOSURE.md | Opus | not started | 5, 6 |


### Paused: Downloads (`feat/beta-4-downloads`, HEAD `30e1fa5d`, working tree clean)

- **Written (UI only, no schema or rule change):** `DownloadsExtras.kt`, `DownloadActions.kt`; `OfflineModels.kt` with waiting reasons, failure advice, quality, keepers, privacy, stale note, watched state, versions and seasons; `DownloadsScreen.kt` rewritten (pause, resume, retry all; queue order; versions; seasons with what removing frees; watched copies offered with undo; next episodes per show; finished-copy policy; automatic limit; space by film, show and source; offline explained; guests); DOWN-02 sign `components/DownloadSign.kt`. Shared lines: RefluxApp.kt only (2 imports, a CompositionLocal, `BusyDot`/`downloading`, the navigation item's name and state, the phone's corner sign). `DownloadsUiTest.downloadingSaid` accepts "Downloading …" with a percent (intended). New tests `DownloadsPagesUiTest`, `DownloadsRendersTest`. CHANGELOG, OFFLINE.md.
- **Tests:** `*Download*` 29 run, **10 failed**, none investigated: two existing (`theDownloadsPageListsEveryCopyWithWhatCanBeDoneAboutIt`, `aShowsEpisodesAreGatheredUnderTheShowAndAFilmStandsAlone`: read first, a regression of the rewrite is likely) and eight new (two versions; queue pause, resume and move; the three isolation tests; seasons; both render tours).
- **Then:** `*Offline*`, `*ProfileWalkTest*`, `*ScreensTest*`, `*NavigationTest*`, `*PageStatesTest*`, library `*Download*`; renders and the "Downloads" section of REVIEW-SHEET.md; the bare "x".
- **Open in scope:** DOWN-05 folder choice on the desktop; DOWN-11 "download the newer version" is a link only and the stale note untested; DOWN-12 "On this device" filter on Movies and Shows and Home with every source away; focus back on a finished copy; `OfflinePanel.kt` still removes with `removeDownload`, not `release`. D-25 and D-54 built as recommendations; grid, size sort and source filter not built.

### Paused: Profiles (`feat/beta-4-profiles`, HEAD `0266a532`, working tree clean)

- **Written:** guest mode (start, end, erased at end and at start); a source hidden per profile; sources marked for guests; `manages` enforced (AppState guards re-read the library; Sources, Add source, Connect and Settings say only a managing profile can); per profile, languages, subtitle rule, captions, Media Atmosphere, contrast and motion; profiles in recent order; return to the same page; ask at start; the PIN-limits sentence; folded groups on the Profile page. New tests: `ProfileSharingTest`, `ProfileRendersTest`. Shared lines: AppState.kt, RefluxApp.kt (managers-only guard in `Screen()`, `app.accessibility` in the theme), PlayerOverlay.kt (one line), Problems.kt, core TrackSelector.kt.
- **Tests:** core 20 of 20 (`*ProfilePlayback*`, `*TrackSelector*`, `*SubtitlePreference*`). UI `*ProfileSharing*` and `*Profile*`: 58 run, **9 failed**.
- **The 9 failures, to fix first:** `ProfileSharingTest` ×4 (Search shows hidden or non-guest works after a switch: Dune and Interstellar for Sam, Heat for the guest; a non-manager still opens Sources; "Shared device" never appears); `ProfileRendersTest` (the same header missing); `ProfilesUiTest` (clearing history times out; "Manage Alex" missing); `ProfileSecurityTest.removingAPinNeedsThatPinAndKeepsEverythingElse`; `UtilityNavigationTest.withSeveralProfilesTheOpenOneHasNoSecondPlaceForItsSettings`. Suspected: the Profile page's restructure or `profilesByRecent`; the Search one may be a real isolation fault (stale reading after a switch). Not diagnosed.
- **Then:** `*ScreensTest*`, `*NavigationTest*`, `*SourcesUiTest*`, `*PageStatesTest*`; library `*SharedDevice*`, `*ProfileIsolation*`; each isolation test seen to fail with its guard removed; renders and the "Profiles" section of REVIEW-SHEET.md.
- **Not built:** idle lock, hiding from recent apps, described audio, spoilers, "after a time away", marking a download private (Downloads), parental ceiling (D-35 recommended, not accepted). PROF-08's two measurements open.

Whole run of `96faceca`: UI 869 run, 0 failed, 3 skipped (four shards); `check` failed at `:library:detektMetadataMain` (one finding) before other tests.

`check --continue` on `96faceca`: core 407, library 369 (1 skipped), design 45, sources 139 (2 skipped), desktop/app 185 (36 skipped), desktop/engine 85 (1 failed, 12 skipped), android/app 63, playback/mpv 64 (1 skipped), tools/cli 7, metadata/trakt 23. With the UI, 2,256 tests.

- detekt: `SourceRegistry.retry` swallowed its exception (came with B-196); fixed in `669f0ebf`.
- `DesktopOfflineTest.aSeasonIsKeptInTheDataDirectoryAndPlaysFromThereAfterTheNextLaunch`: **environment**. It fails every time because the test plans on the real disk, and `StoragePolicy` keeps 5 % of the volume free (about 48 GB of 952 GB) while the development machine's disk had 34 GB free. The planner is right to plan nothing. A bisect named a commit that only adds a test fixture, because free space fell during the bisect. The test should be given a storage snapshot of its own instead of reading the host disk; open.

After the merges: Search's merged run had 3 failures, all expectations of the merged Home (`PointerTest` two, `SearchDesignTest` one: Search's copy of Home's genre rule had drifted). Fixed in `2b31a00b`; 38 UI and 37 library tests pass.

The usage limit stopped Details, Collections, Downloads and Profiles mid-work at about 13:00; their work was kept in their trees and they were resumed.

## Devices

| Device | 2026-12-15 |
| --- | --- |
| Fire TV Stick 4K Plus | Connected over the network (address from the developer, not written here), authorised; Fire OS 8.1.8.6, Android 11 |
| Nothing Phone (2a) | USB, authorised; Android 17 |
| Xiaomi Pad 7 | USB, authorised; Android 16. HyperOS asks on the device before each USB install |

All three have the debug build of Run 1's code and the published Beta 3. Measured on them on 2026-12-15: Home's start and return (B-206, VERIFICATION.md). Logs readable on all three; installing not yet exercised this session.

## Queued, in order

1. Collect the reports of Home, Details, Search, Storage and Sounds; review each diff; merge one at a time onto `feat/beta-4-foundations` (home, coll, details, search, store), with the tests of the touched pages after each.
2. Collections, when Home is merged.
3. HOME-11 (Home at once after a start) and the cost of Home's read, when Home is merged: one workstream owns `HomeScreen.kt`, `pageState`/`KeptPages` in `AppState.kt` and `Home.kt`.
4. B-201 (Continue Watching after a resumed finished film) and B-202 (mark unwatched), after Home and Details: they touch `WatchRules`, `WatchState` and the cards.
5. SEARCH-07 and HOME-09 once Details' navigation with a season is merged.
6. Phase 4 pages and Android's background transfer when Storage is merged; isolation tests are their gate.
7. Fire TV: B-200 again, B-203, Home's hero and seasons with the remote; phone and tablet: swipe, two profiles, Phase 4 checks (handover section F).
8. The whole run again; RUN-1-CLOSURE.md from the run of `96faceca`; RUN-2-CLOSURE.md; then Run 3's research.

Not to be done without the developer's word: the identity correction and any push ([GITHUB-CONTRIBUTOR-CLEANUP.md](GITHUB-CONTRIBUTOR-CLEANUP.md)); moving the three published tags.
