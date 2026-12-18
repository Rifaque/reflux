# Beta 4 completion programme: session handoff

**Updated 2026-12-19** (the autonomous completion session). Sections 1 to 6 below this block are the state of 2026-12-17, kept as written; this block is current and wins where they differ.

## 0. Current state, 2026-12-19

**Integrated branch:** `feat/beta-4-foundations` at `77109c7b` (local only; nothing pushed, merged elsewhere, tagged or published). Working branch of the lead: `feat/b4-states` (same commit).

**Done and verified this session (JVM, Windows development machine; evidence in VERIFICATION.md and `reflux-worktrees/tools/EVIDENCE-2026-12-19.md`):**
- Batch 2.1 merged: S1 (40 ms move limit, menu-sound volume), S3, `HomeViewingStaysTest`, `HomeFixedRowsTest`, `MoreLikeThisTest` cases. Batch 2.2's written tests merged. Two test defects fixed (`3a61368b`, `9879e155`). Library 8 classes 73 tests, interface 8 classes 44 tests, `AndroidSoundsTest` 6, Detekt: all pass.
- **D-83 navigation** (the developer's brief): pins with marks and hiding, the phone bar's fifth place, Collections only where the profile has or shows it, the Movies | TV Shows | Collections selector removed (B-218), a Navigation page; `NavigationOnDeviceTest` for the devices. `NavigationChoicesTest` 6, `PinsAndFoldersTest` 8, `PinsUiTest` 11, `NavigationTest` 14, `ScreensTest` 23 pass. Records: DECISIONS D-83, D-84, D-85 (pending recommendations adopted provisionally), NAVIGATION.md, tracker B-214 and B-218, `stage-2/UI-UX-IMPLEMENTATION-MAP.md`, `stage-3/PHYSICAL-DEVICE-PLAN.md`.

**Workstreams (Sonnet agents, one worktree and branch each; the lead reviews and merges; brief: `reflux-worktrees/tools/BRIEF-COMMON.md`; Gradle only through `reflux-worktrees/tools/gradle-locked.sh`, one build at a time):**

| Worktree | Branch | Scope | State at this writing |
| --- | --- | --- | --- |
| `reflux-worktrees/web` | `feat/b4-website` | WEB-01 to WEB-12 (D-84): exploded-view Home, navigation, motion, per-topic pages | Committed to `ae08bb04`; five site checks passed at `c9929132`. Open: AC-WEB-06-1 recaptures, AC-WEB-11-1, -13, -14-1 |
| `reflux-worktrees/motion` | `feat/b4-motion` | D-84 motion: skeleton handoff, origin-aware menus, search expansion, drawn checkmark, micro-interactions, loading | Uncommitted work in progress |
| `reflux-worktrees/b23` | `feat/b4-downloads-profiles` | Batch 2.3: DOWN-05, DOWN-11-3, DOWN-12-2, PROF-07, PERS-01, PERS-02-1 | Uncommitted work in progress (touches `Library.sq`: migration test required) |
| `reflux-worktrees/pages` | `feat/b4-pages` | Batch 2.4 (DETAIL-06, DETAIL-04-3, SEARCH-07-9, B-186 to B-188, B-216) and Batch 2.2's unstarted tests | Uncommitted work in progress |

A workstream with uncommitted work is never cleaned or reset; a fresh agent reads its `git status` and diff, finishes and commits it on its branch.

**Next, in order:** review and merge each workstream as it reports (targeted tests of what it touched, Detekt); then Phases 5 to 8 under D-85 (2.5 monitoring and notifications, 2.6 playback, 2.7 SEC-04/SRC-08/SRC-10, 2.8 signed update information and check, verified with test keys only); then Phase 3's consolidated run (`:library:jvmTest`, `:ui:jvmTest`, `:desktop:app:test`, `check`, website checks, one at a time); then Phase 4's documents. Devices: `stage-3/PHYSICAL-DEVICE-PLAN.md`.

**Never:** touch `reflux-worktrees/coll`; touch the real library or its recovery copies; push, tag, publish, deploy the website, or merge into `beta-4`/`main`.

## 1. Where things are

| | |
| --- | --- |
| Programme | Four phases (D-82). Phase 1 done and approved. **Phase 2 under way: batches 2.1 to 2.4 approved**; 2.5 to 2.9 wait for their decisions; 2.10 adds no scope |
| Integrated branch | `feat/beta-4-foundations` (main worktree `reflux/`) at `0a9fecea`. Its code is `2f486834` (H3 merged); `8d131a2b` and `0a9fecea` are documents only |
| Pushed, merged elsewhere, tagged, published | Nothing |
| Last full consolidated pass | `e9ee1068`: interface 1,061 tests / 0 failed / 3 skipped; library 476 / 0 / 1; desktop 226 / 0 / 47 |
| Full interface suite on `2f486834` | **Passed**: 1,061 tests, 0 failed, 3 skipped, 75 min (section 6) |

## 2. Branches and worktrees in play

| Worktree | Branch | Head | Base | State |
| --- | --- | --- | --- | --- |
| `reflux/` (main) | `feat/beta-4-foundations` | `0a9fecea` | | Clean |
| `reflux-worktrees/s1` | `feat/run3-sounds` | `bef34a42` | `2f486834` | Clean. **Not compiled, not run, not merged** |
| `reflux-worktrees/b21` | `feat/b21-home-evidence` | `ffdc741b` | `0a9fecea` | Clean. **Tests written, not compiled, not run** |
| `reflux-worktrees/b22` | `test/b22-named-criteria` | `be7c7cd4` | `0a9fecea` | Clean. **Tests written, not compiled, not run** |
| `reflux-worktrees/taste` | `feat/run3-taste` | `49b43485` | | Merged as `2f486834`. Keep, do not change |
| `reflux-worktrees/regfix` | `fix/run3-regression` | `c9fe280d` | | Merged as `3212efea`. Keep, do not change |
| `reflux-worktrees/sounds` | `feat/beta-4-sounds` | `f81aae11` | | An older B-203 branch, left untouched. Not S1 |
| **`reflux-worktrees/coll`** | | | | **The developer's own uncommitted work (13 entries in `git status`). Never touch it** |

About 30 more worktrees exist from earlier runs. All `feat/beta-4-*` work is already on the integrated branch. Do not delete any of them.

## 3. Status of the work in progress

### Batch 2.1: Run 3's remaining work

| Item | Commit | State | Criteria |
| --- | --- | --- | --- |
| S1: the move-sound limit from 80 to 40 ms (D-64); a menu-sound volume with preview, five steps, per device; SOUND.md | `e8dca4c1` | Implemented, not compiled | AC-UX-29-2 (the Fire TV 50 ms measure stays physical), AC-UX-29-4 |
| S3: each kind of action's sound, or its reason for none, in SOUND.md | `bef34a42` | Documented, from reading `AppState.heard` | AC-UX-29-1 |
| A test that Home's artwork requests carry nothing of the viewing (`HomeViewingStaysTest`, interface) | `a4f1a15c` | Not compiled | AC-HOME-10-1 |
| Tests that Continue Watching, Recently Added and Latest don't depend on taste, and that Highly Rated Unwatched's reason holds (`HomeFixedRowsTest`, library) | `a4f1a15c` | Not compiled | AC-HOME-10-6, -7 |
| More Like This: shows by the film's rule; never filled up (`MoreLikeThisTest`, two cases added) | `ffdc741b` | Not compiled | B-216, D-81 |

S1's tests: `MenuSoundsTest` (2 new cases), `SettingsTest` (the new row), and `SoundQueueTest` and `AndroidSoundsTest` unchanged. Desktop `DesktopSounds.LATE_MS = 150` is deliberately unchanged.

### Batch 2.2: tests for criteria that are built but named by no test

Branch `test/b22-named-criteria`. None of these is compiled or run.

| Criterion | Test | Commit |
| --- | --- | --- |
| AC-HOME-01-5 (reworded, D-82) | `RowPlacesTest` (new, library) | `b1121105` |
| AC-HOME-02-4 | `RecentlyAddedWindowTest.eachKindOfDateAddedIsReadAsD23Says`, one assertion added | `b1121105` |
| AC-DOWN-06-2 | `OfflineUiTest.askingAgainForWhatIsKeptStartsNothingAndSaysWhy` | `bf6ca7bd` |
| AC-DOWN-03-2 | `OfflineUiTest.anEmptyDownloadsPageSaysHowToStartAndLeadsThere` (pointer, and remote on a television) | `e0072eaa`, `3faa616a` |
| AC-DETAIL-01-4 | `HomeFocusTest.aDetailsPageAndBackReturnsToTheCardItWasOpenedFrom` asserts the same place too; `GridFocusKeptTest` names it | `68e44f34` |
| AC-SEARCH-02-3 | `SearchOfferNewProfileTest` (new, library) | `27b1864c` |
| AC-DOWN-12-3 | `WatchHandoffTest.progressMadeAwayArrivesOnceAndNeverOverANewerOne` | `5e23a786` |
| AC-PROF-07-3 | `ProfilesTest.theBackOffGoesOnAfterARestart` | `1d69ed41` |
| AC-PROF-05-2 | `Beta3MigrationTest.anUpgradeChangesNoSetting` | `d2156df8` |
| AC-SEARCH-07-3 | `SearchEpisodesUiTest.aRemoteOpensTheEpisodesSeason`: Back keeps the query and focus | `be7c7cd4` |

**Risks to check when these first run.** None of them has run, so none is a known defect.
- **`Beta3MigrationTest.anUpgradeChangesNoSetting`:**
  - It may legitimately fail if the Beta 3 fixture stores Home's old default layout, because D-69 migrates exactly that layout on purpose. If so, list the key in the test as a meant change with D-69; don't loosen the test.
  - It also checks that `switchProfile` writes no profile setting.
- **`SearchOfferNewProfileTest`:** expects the first profile to get a decade suggestion (the 1980s). Genre suggestions are left out because all three genres have Home rows.
- **`HomeFixedRowsTest`:** relies on Latest keeping watched films, and on the begun film being an old one, so the two-row rule (AC-HOME-01-5) plays no part.
- **`HomeFocusTest`:** the "same place" tolerance is 2 px after 1.5 s of settling.

**Correction to make in the register:** AC-PERS-02-1 is not a missing test. No poster picker exists (no "Choose artwork" anywhere in the code), so it is unbuilt work for Batch 2.3. Set its level to 1 Not started.

**Batch 2.2 items not started:**
- AC-LIB-09-1 (keyboard and controller);
- AC-HOME-02-2 (a work without artwork or year);
- AC-HOME-06-7 (a source going away while the hero shows a work);
- AC-HOME-08-1 (review sheets, the developer's eyes);
- AC-SEARCH-07-2 by keyboard (Enter reaches the toolkit, not `remote()`);
- AC-SEARCH-07-6 (16:9 and 4:3 stills; a card keeps its size when its picture arrives);
- AC-DETAIL-04-2 (200 % text), AC-DETAIL-04-4 (rotation);
- AC-DOWN-03-1 (the remote reaches every control);
- AC-DOWN-04-1 (every input, and across a restart);
- AC-PROF-04-1 (the second engine);
- AC-PROF-06-1 (two actions by each input);
- AC-PROF-10-1 (every route, links included);
- Run 1's desk items: AC-HOME-07-3, AC-UX-16-1, AC-UX-17-1, AC-UX-19-1, AC-UX-22-1.

### Documents changed this session (on `feat/beta-4-foundations`)

- `8d131a2b`: the plan and the register.
- `0a9fecea`:
  - DECISIONS.md D-82;
  - AC-HOME-01-5 reworded in both criteria files;
  - AC-SEARCH-07-9 placed in Batch 2.4, also in SEARCH-07's Plan field;
  - the plan's status set to approved, with a Phases 9 and 10 classification;
  - the register's rows for HOME-01-5 and SEARCH-07-9;
  - the tracker:
    - B-181: Fixed in part (automated);
    - B-183: Fixed (automated), device check owed;
    - B-205: Fixed (automated), device check owed. The case of seasons watched in another Jellyfin client still needs the developer's server.

## 4. Next actions, in order

One Gradle process at a time. Never two interface test processes. No full suites during Phase 2 (D-82).

1. ~~Record the full interface suite on `2f486834`~~: done (section 6, passed, recorded in VERIFICATION.md).
2. **S1** (`reflux-worktrees/s1`), each run alone:
   - `./gradlew :ui:jvmTest --tests "dev.reflux.ui.MenuSoundsTest"`;
   - then `SoundQueueTest`, then `SettingsTest`;
   - then `./gradlew :app-android:testDebugUnitTest --tests "*AndroidSoundsTest"` (check the module name in `settings.gradle.kts`);
   - then the Detekt gate: `:ui:detektMetadataMain :library:detektMetadataMain`.

   Fix what fails, then merge into `feat/beta-4-foundations` with `--no-ff`. Then record B-203 and UX-29's state in the tracker and the register.
3. **Batch 2.1 tests** (`reflux-worktrees/b21`), each alone:
   - `:library:jvmTest --tests "*HomeFixedRowsTest"`;
   - `--tests "*MoreLikeThisTest"`;
   - `:ui:jvmTest --tests "dev.reflux.ui.HomeViewingStaysTest"`.

   Then:
   - merge the branch;
   - mark AC-HOME-10-1 met if the test passes (library half `HomeTasteTest`, interface half `HomeViewingStaysTest`), and AC-HOME-10-6 and -7;
   - close B-216 if both new cases pass.
4. **Batch 2.2 tests** (`reflux-worktrees/b22`):
   - the library classes alone: `RowPlacesTest`, `RecentlyAddedWindowTest`, `SearchOfferNewProfileTest`, `WatchHandoffTest`, `ProfilesTest`, `Beta3MigrationTest`;
   - then the interface classes alone: `OfflineUiTest`, `HomeFocusTest`, `GridFocusKeptTest`, `SearchEpisodesUiTest`.

   Then continue with the items not started (section 3), and merge at the batch's end.
5. **Bring the register up to date** after each batch: the levels and evidence of each criterion touched, plus the AC-PERS-02-1 correction. Record each batch's commands, counts and times in VERIFICATION.md.
6. **Batch 2.3**, Downloads and profiles, on its own branch:
   - DOWN-05-1 and -2, DOWN-11-3, DOWN-12-2;
   - DETAIL-04-3;
   - PROF-07-1 and -2;
   - PERS-01-1 and -2;
   - PERS-02-1 (the poster picker);
   - PROF-08 after its decision.
7. **Batch 2.4**:
   - DETAIL-06;
   - AC-SEARCH-07-9;
   - B-218, after showing the developer alternatives first;
   - B-186 to B-188;
   - B-221.

## 5. Decisions and limits

- **Approved and in force:**
  - D-64, D-67 to D-73, D-76, D-77 to D-82;
  - phone, tablet and controller haptics off;
  - statistics off;
  - the integrated solid sidebar.
- **Waiting for the developer:**
  - the three Phase 9 and 10 questions (plan, "Phases 9 and 10");
  - PROF-08;
  - B-218's design;
  - AC-UX-29-5's reading (other applications' audio);
  - D-24 to D-31, D-33 to D-39, D-41, D-42, D-52 and D-54, before batches 2.5 to 2.9;
  - a push (CI);
  - signing;
  - equipment (D-38).
- **Never:**
  - touch `reflux-worktrees/coll`;
  - touch the real Reflux library, its backups or recovery files. The format-10 library is preserved in `%LOCALAPPDATA%\Reflux` as `library.format-10.preserved-2026-12-16.db`, with a copy in `Reflux-recovery-2026-12-16`; Beta 3 runs on the restored format-8 library;
  - push, tag, publish, merge into `beta-4` or `main`, or rewrite history;
  - drive the developer's phone, tablet, Fire TV or desktop without being told they are free;
  - take VM snapshots;
  - run a Gradle suite with less than 8 GB free.
- **Linux:** a clean Ubuntu QA VM is created in Phase 3, not before (D-82, gate C4).

## 6. The full interface suite on `2f486834`

**Passed.** Exit 0, `BUILD SUCCESSFUL`.

| Classes | Tests | Failed | Errors | Skipped | Time |
| --- | --- | --- | --- | --- | --- |
| 158 | 1,061 | 0 | 0 | 3 | 14:32:29 to 15:47:30 (4,501 s) |

The run was on the H3-integrated code, with nothing else running in Gradle. It is recorded in VERIFICATION.md.
