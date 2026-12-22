# Beta 4 completion programme: session handoff

**Paused from 2026-12-20 to 2026-12-26. Start from [DECEMBER-26-RESUMPTION-HANDOFF.md](DECEMBER-26-RESUMPTION-HANDOFF.md)**, which is newer than everything below.

**Updated 2026-12-19** (the autonomous completion session). Sections 1 to 6 below this block are the state of 2026-12-17, kept as written; this block is current and wins where they differ.

## Current state, 2026-12-20

This block is current and wins over everything below it. Beta 4 is **not** released and not ready for release.

**Branch:** `feat/b4-sheets`, from `feat/b4-states` (`de860a3d`, which is on GitHub). Local only: not pushed, merged, tagged or published.

| Commit | What |
| --- | --- |
| `e3008b6c` | feat(details): one sheet for choices, and season watched marks |
| `632e2d2b` | feat(details): a phone's details page gets its own header |
| `1111d263` | feat(home): Home's rows as "on Home" and "not on Home" |
| `667c1552` | feat(android): AC-3, E-AC-3, DTS and TrueHD decoded in software (B-230) |

A documentation commit with this block follows them.

**Checks** ([VERIFICATION.md](../../verification/VERIFICATION.md#beta-4-completion-2026-12-20-the-full-interface-regression-and-the-four-commits)): the full interface suite on the combined work passed, 1,178 tests, 0 failed, 3 skipped by design. Each commit then passed targeted checks; the full suite was not run again on `667c1552` itself.

**B-230:** implemented and tested; 8 of 8 device tests on the Nothing Phone (2a) and on the Pad 7, with a build from before the commit. Open: Fire TV, Google TV, DTS-HD MA, Atmos, servers end to end, audible sound and passthrough, the reported episode itself, and the four conditions before distribution in [DECISIONS.md](../../decisions/DECISIONS.md).

**B-231:** not reproduced in 32 restarts of a Windows 11 VM; the launcher lead is not supported. No product change. Open for a next occurrence.

**B-232:** entered, Low: a television show's page arrives about 6 px scrolled.

**The Windows QA VM needs a repair.** `Reflux-QA-Windows-11` cannot start: its `Snapshots` folder, with the disk state after 2026-12-06, is missing from this computer. When and how it went is not known. The base disk ("clean, before Reflux") is intact and nothing of that VM was changed. B-231 used a full clone of the base disk, `Reflux-QA-Windows-11-B231` (about 25 GB, powered off, kept).

**Worktrees:** most of those named below were removed on 2026-12-19 ([inventory](BETA-4-REPOSITORY-INVENTORY.md)).

**Next, in order:**
1. The new sheets, the phone's Details header, Home's rows and the hero on the phone and the Pad.
2. The phone's failures on candidate 2 (RunTwoFindings 1 of 4, PhaseTwoWalk 2 of 11), and `EpisodeListOnDeviceTest` there (FR-01).
3. Fire TV: candidate 2, the earlier `SQLITE_READONLY_ROLLBACK`, and B-230's formats.
4. Decisions: B-209's device criterion, AC-UPD-03, D-41 (the update keys are still placeholders), D-34, NOTIF-03.
5. Review `feat/b4-fit`; merge `feat/b4-notif-03`, `fix/b4-feed-withdrawal`, `fix/b4-open-with-off`, `fix/b4-site-feed-check` once approved. FR-03 and FR-04 are still not attributed.
6. With approval: push `feat/b4-sheets`, and bring `beta-4` up to the line.

## Paused 2026-12-19, 20:00 IST: state to resume from

Superseded by the block above; kept as written then. Raw evidence: `reflux-worktrees/tools/EVIDENCE-2026-12-19.md`; logs in the session scratchpad (`logs/pad*`, `logs/ph2-*`), which a reboot may clear.

**Branches.** Work is on `feat/b4-states` (main worktree), local only. Nothing pushed, tagged, published, or merged into `beta-4` or `main`. Its commits since `9c7de449`, oldest first:

| Commit | What |
| --- | --- |
| `96060f1a` | fix(navigation): two pin changes at once no longer lose one (D-83; `PinsUiTest` 12/12) |
| `4245d569` | fix(ui): new-media notification subtitle in one sentence (NOTIF-06) |
| `80a7f2a1` | feat(details): the episode a search result opened is marked in Reflux blue, then fades (SEARCH-07) |
| `295147dd` | fix(details): FR-01, the episodes no longer move 40 dp while the season's keep line is read. **Introduced a B-209 regression**, fixed by `af9f791b` |
| `4f7dfa0a` | docs: FR-01's cause and fix, FR-03, FR-04 |
| `b97c3438` | test(android): two stale device tests corrected |
| `38e520af` | merge of `feat/b4-one-tap-download` (`47da2825`): one tap on Download keeps the item; the sheet is for a copy that exists. 115/115 targeted JVM tests, Detekt clean |
| `860a30eb`, `8bb7c392`, `703df468` | test(android): walks follow Search's new idle page (`2d270cf4` removed "Start with"), Home's own "TV Shows" row, and clear the accessibility cache (B-095) |
| `47cc6d41` | feat(home): phone hero; dots beside Play and Details where they fit, else a "k / n" count (a tap moves on); a line above the buttons only at 200 % text on 360 dp or with arrows (keys, mouse), as decided 2026-12-19. 39/39 hero tests, Detekt clean. **Not device-verified** |
| `af9f791b` | fix(details): a show's page is drawn at once and only what follows the season's line is held (B-209). New `DetailsArrivalFocusTest.aShowWhoseSeasonIsReadSlowlyStillTakesFocusAsItArrives` fails without it and passes with it. 115/115, Detekt (forced) clean |
| `d6729240` | test(android): `EpisodeListOnDeviceTest`, the FR-01 / AC-DETAIL-04-3 phone walk by a finger. **Not yet run** |

**Device candidate 2** (no hero, no one-tap): worktree `reflux-worktrees/fr01`, branch `verify/b97c3438-walks` at `352a85eb` = `b97c3438` + `b33ef71a` (=`860a30eb`) + `ba8dd74f` (=`8bb7c392`) + `109141da` (=`703df468`) + `eb68b7f6` (=`af9f791b`) + `352a85eb` (=`d6729240`, test only). Checked: contains `b97c3438`, not `47cc6d41`, not `47da2825`. `app-debug.apk` 24,250,617 bytes, 19:31, from `eb68b7f6` (sha256 `9809b3cedf50938f…`); `app-debug-androidTest.apk` 15,740,375 bytes, 19:52, from `352a85eb`. `dev.rsxdevelops.reflux.debug`, versionCode 90034, 0.9.0-beta.4.

**Devices (all physical):**
- Pad 7: candidate 2 app and the 18:54 test APK installed 19:36. RunTwoFindings 4/4, Navigation 1/1, PhaseTwoWalk 11/11, GroupBWalk 7/7, Offline 3/3 (2 skipped: no server named). The B-209 walk alone: 4 of 5 passed; the one failure, and the two before the fix, are a single sample with focus on the rail at exactly the first sample whose destination is Details, with no focus ring drawn on the navigation in any frame. See the pending decision below.
- Nothing Phone (2a): candidate 2 app and the 18:54 test APK installed 19:50; seven classes running at the pause (RunTwoFindings, Navigation, PhaseTwoWalk, GroupBWalk, Offline, ControllerNavigation, BackgroundDownloads), logs `logs/ph2-<Class>.log`. `EpisodeListOnDeviceTest` needs the 19:52 test APK installed first.
- Fire TV: offline on adb at 19:54; not run on candidate 2. Its open items from `9c7de449`: `SQLITE_READONLY_ROLLBACK` (VideoGeometry, StoragePermission crash), Playback stuck PAUSED once, Pgs timeout once.

**Classified on the Pad (candidate 1, `b97c3438`):** stale tests, all corrected: PhaseTwoWalk's index and cleared waits, GroupBWalk's "Not seen yet", RunTwoFindings' show row, Navigation's uncleared accessibility cache. Product defect: the B-209 regression, fixed in `af9f791b`. The pin race (`96060f1a`) is confirmed fixed on the Pad.

**Open, not attributed:** FR-03 (`DownloadsUiTest.aRemoteRemovesACopyFromTheSheetWithoutLosingFocus`, intermittent, "focus on Download in the sheet"): 2 of 6 with `af9f791b`, 0 of 4 without, and recorded before it existed. FR-04 (DownloadsPages RoomyStore) per PHASE-2-CLOSURE.

**Pending decision (B-209's device check):** the walk counts any sample with focus in the navigation. The remaining samples fall on the instant the destination changes, with no ring and no widened rail, which is what B-209's design accepts (focus the platform placed, taken back by the arriving page). Either (a) the criterion is the visible one (no ring, rail not opened) and the walk ignores a sample coincident with the first Details sample, or (b) it stays strict and the card keeps focus until the page can take it (product work). Not changed without the developer's choice.

**Running at the pause:** the phone's seven classes (background shell of the paused session: check `logs/ph2-*.log` for an `OK` or `Tests run` line, and `adb shell dumpsys activity activities | grep topResumed` for whether a test still drives the phone). The `feat/b4-fit` agent (tablet layout and label truncation) in `reflux-worktrees/fit`, uncommitted (Layout.kt, DesignTest.kt, RefluxApp.kt, Controls.kt, About, NavigationLayout, Sources, new `ResponsiveLabelsTest.kt`): never reset; read its diff, finish and commit on its branch, review before merging.

**Next, in order:** (1) collect the phone's seven results and classify them; (2) install the 19:52 test APK on the phone and run `EpisodeListOnDeviceTest` (FR-01's phone walk), then the B-209 method several times; (3) Fire TV when it is back on adb: candidate 2, its earlier failing classes; (4) the B-209 decision; (5) the hero on the phone (a build of `feat/b4-states`, separately from candidate 2); (6) review and merge `feat/b4-fit`; (7) tracker IDs for one-tap downloads and the hero (next free B-230 at the last count); (8) the unmerged fix branches: `19af1fef`, `4b7343ce`, `e0d786e4`, `591dd497`; (9) Phase 3/4 per BETA-4-COMPLETION-PLAN.md.

## 0. Current state, 2026-12-19

**Integrated branch:** `feat/beta-4-foundations` at `7c372060` (local only; nothing pushed, merged elsewhere, tagged or published). The lead works on `feat/b4-states` (same commit).

**Merged and verified (JVM on the Windows development machine; detail and counts in VERIFICATION.md and `reflux-worktrees/tools/EVIDENCE-2026-12-19.md`):**
- Batch 2.1, Batch 2.2's written tests, D-83 navigation (pins, marks, the phone bar's fifth place, Navigation page, selector removed), `NavigationOnDeviceTest` (compiled, not run).
- D-84 motion (`feat/b4-motion`): shimmer, origin-aware sheets and menus, search unfold, drawn check, disabled reasons. Not wired: `LoadingGate` on library pages (it would hide the page's name for 150 ms), player menus, watched/download checks.
- D-84 website (`feat/b4-website`): exploded-view Home, navigation, 15 topic pages; 84 tests, build, 41 pages clean. Open: AC-WEB-06-1 recaptures, AC-WEB-11-1, -13, -14-1, tablet capture after D-83.
- Batch 2.3 (`feat/b4-downloads-profiles`): download folders, newer copies, On this device (filter wired by the lead), artwork picker (Choose artwork wired), PIN idle lock and poster size (wired), recents conceal on Android 13+ (compiled, device check owed). Open: CardShape/CaptionStyle/OpeningPage not applied, desktop Alt-Tab conceal, PROF-08 (decision).
- Batch 2.4 (`feat/b4-pages`): season side room at 1280 dp+, episode download state in phone rows, named tests. Open: AC-LIB-09-1, AC-HOME-02-2, AC-DOWN-03-1, AC-DOWN-04-1, AC-PROF-06-1 tests; B-186 to B-188 (feature requirements).
- Batch 2.8 (`feat/b4-updates`): signed release information (Ed25519, two key slots, placeholder keys that fail release packaging), check and notice in Settings and under Home's hero, store builds defer to their store, release tooling. Open: the real key (D-41 custody), Windows hand-over, Windows signing, Android What's new.

**Failure register (Phase 2):** FR-01 `DetailsPhoneCriteriaTest.downloadStateIsReadAndChangedWithoutLeavingTheList` failed once in a combined run (sheet did not open); not reproduced alone or in the same combination; to be watched in Phase 3, not called flaky.

**Workstreams running at this writing (Sonnet agents; brief `reflux-worktrees/tools/BRIEF-COMMON.md`; Gradle only through `reflux-worktrees/tools/gradle-locked.sh`):**

| Worktree | Branch | Scope |
| --- | --- | --- |
| `reflux-worktrees/notif` | `feat/b4-notifications` | Batch 2.5: SEC-02, BG-01 to BG-06, NOTIF-01 to NOTIF-07 (D-28, D-29, D-30) |
| `reflux-worktrees/play` | `feat/b4-playback` | Batch 2.6: PLAY-14 first, PLAY-01 to PLAY-15, SUB-01 to SUB-04, PERS-04 |
| `reflux-worktrees/src` | `feat/b4-sources` | Batch 2.7: SEC-04, SRC-08, SRC-10, PERF-02/03, LINUX-01, PERS-03/05 (not Emby, DLNA, Plex Home, casting: D-31) |

A workstream with uncommitted work is never cleaned or reset; a fresh agent reads its `git status` and diff, finishes and commits on its branch. Merged branches (`feat/b4-motion`, `-website`, `-downloads-profiles`, `-pages`, `-updates`) and their worktrees are kept.

**Next, in order:** merge the three running workstreams as they report (targeted tests, Detekt, Android compile); Phase 2 closure audit; Phase 3's consolidated run with a failure register; Phase 4's documents and the format-8 upgrade check. Devices: `stage-3/PHYSICAL-DEVICE-PLAN.md`.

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
