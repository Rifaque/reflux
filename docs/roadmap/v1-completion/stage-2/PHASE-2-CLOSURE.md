# Beta 4 completion: Phase 2 closure

**Date:** 2026-12-19 · **Integration branch:** `feat/beta-4-foundations` (local, not pushed), at the commit that carries this report.
**Source of every count:** the [criteria register](../BETA-4-CRITERIA-REGISTER.md), recounted from its rows after this audit. Detailed evidence of each batch is in [VERIFICATION.md](../../../verification/VERIFICATION.md), "Beta 4 completion, 2026-12-19".

Phase 2 (implementation) is closed in the sense of [the completion plan](../BETA-4-COMPLETION-PLAN.md): every authorised batch has been built and merged into the integration branch with targeted checks. It is **not** "everything done": what remains is listed below, by kind, and each row of the register says what it is owed.

## 1. Counts

| Group | Levels | Before (2026-12-17) | After (2026-12-19) |
| --- | --- | --- | --- |
| Complete | 9, 10 | 218 | 218 |
| Implemented, evidence owed | 7, 8 | 57 | 139 |
| Implemented, not adequately tested | 5, 6 | 30 | 36 |
| In progress / partial | 4 | 66 | 48 |
| Not started | 1, 2 | 95 | 21 |
| Deferred / superseded | 11 | 2 | 2 |
| Blocked | 12 | 5 | 9 |
| **All** | | **473** | **473** |

135 rows moved. No row was raised above level 7: a targeted run is all Phase 2 gives, and level 8 comes only from Phase 3's consolidated run on one commit. No complete or decided row was touched. Four rows moved *down* to Blocked (AC-PLAY-01-1, 02-1, 03-1, 03-2): their code exists, but their acceptance needs equipment Reflux does not have (a named receiver, an HDR display, the Fire TV with a receiver).

## 2. What was merged

| Batch | Branch | What it carries |
| --- | --- | --- |
| 2.1, 2.2 | `feat/b4-states` and earlier | Run 3's carried work, page states, D-83 navigation (pins with marks, the phone's fifth place, the selector removed), D-84 motion |
| 2.3 | offline and identity | Another drive, newer copy, "On this device", the phone row's ring, Choose artwork |
| 2.4 | search and details | Search episodes layout, side room, shimmer |
| 2.5 | notifications | New in your library, quiet hours, background checks (Windows task, Linux timer, Android work), What's New |
| 2.6 | playback | Chapter keys, picture menu, subtitle appearance, where each fact comes from (PLAY-14) |
| 2.7 | `feat/b4-sources` | Hostile-input intake (SEC-04), Open with Reflux (SRC-08, partial), Android local network state (SRC-10, partial), lazy libmpv (PERF-02), resize measurement (PERF-03), B-174, passphrase vault (off), key bindings and behaviour models (PERS-03, PERS-05, models only) |
| 2.8 | updates | Update notice and the updated line on Home, canonical manifest |
| Website | D-84 | WEB-01 to WEB-12 work in `website/` (not deployed) |

## 3. The criteria named for this audit

**Run 1's eleven (D-82).** None is complete; each has its automated part:

| Criterion | Level | What it still needs |
| --- | --- | --- |
| AC-PERF-04-1 | 7 | Ten cold starts per device on the candidate build (Phase 3, physical) |
| AC-PROF-09-2 | 7 | The profile walk on the candidate, Fire TV and phone (Phase 3, physical) |
| AC-QA-01-1 | 12 | CI or a signed candidate: nothing is pushed |
| AC-UPD-12-1 | 12 | The same |
| AC-UPD-12-2 | 7 | Beta 3 to the candidate on a device (Phase 3) |
| AC-UX-22-1 | 7 | Review sheets of the changed pages (the developer's eyes) |
| AC-HOME-07-3 | 7 | A measurement that other rows do not redraw |
| AC-UX-16-1 | 7 | Cards, menus, dialogs, drawers and tabs added to the gallery |
| AC-UX-17-1 | 7 | The listed type and spacing exceptions resolved or accepted |
| AC-UX-19-1 | 7 | Home's "Your media is..." states in the table |
| AC-UX-24-3 | 7 | Page transitions on the Fire TV (B-200) on the candidate |

**AC-HOME-01-5** is now level 7: `HomeRulesTest.aShowInLatestDoesNotCountTowardsItsTwoRows` names the reworded rule (B-210, D-82). **AC-HOME-06-5** stays level 7: `HeroSwipeTest` passes; it has not been swiped on a device.

**Motion (UX-16, 17, 19, 22, 24).** D-84's motion system is wired: page transitions, skeleton to content, origin-aware menus. Targeted tests pass (`PageMotionTest` 15/15). What remains is visual and physical, above.

**Notifications and quiet hours.** Built and wired; scheduling is tested on the JVM. Owed: real `schtasks` and a toast in a Windows session; the Ubuntu QA VM's timer; the phone and Pad 7 with a test server. AC-NOTIF-03 (download finished) is not called from the download code: level 4.

**Profile settings that are stored but not applied.** AC-PERS-01-1: poster size is applied; cards, captions and the opening page are kept but not applied (level 4). PERS-03 and PERS-05 are models without wiring (level 4).

**Website and fresh captures.** The site builds and its checks pass (`npm test` 84/84, check-dist 41 pages, 0 problems). Owed: Lighthouse on a production build (WEB-03), recaptures after D-83 named by version (WEB-04-2, WEB-06), each claim cross-checked (WEB-07), the guides against a candidate (WEB-11), CI wiring of the accessibility check (WEB-12). WEB-13 has not started. Nothing is deployed.

**Windows hand-over and signing.** AC-UPD-03-1 to 3 (the installer hand-over: download, hash, Setup's exit codes) are not built (level 4). AC-WIN-02-1 and 2 are blocked on signing (D-41, pending): no certificate exists, and none is assumed.

**Android What's New.** The "New in your library" page exists on every platform (`Destination.WhatsNew`). It was renamed from "What's new" so it no longer clashes with Updates' changelog.

**Playback gaps.** PLAY-04 and PLAY-08 have not started (level 2). PLAY-05 to 07 and SUB-02 to 04 are partial: AC-SUB-03-1 is not met on Android, where Media3 has no subtitle delay. PLAY-01 to 03 are blocked by the equipment.

**Provisional decisions and the ratings ceiling.** AC-PROF-08-1 and 2 wait for the developer's decision: a ratings ceiling in 1.0 or not. SEARCH-05 (works beyond the library) waits for the catalogue's terms to be read (D-52); no code is written before that.

**Stale bug records.** B-186, B-187 and B-188 are feature records from 2026-12-13. Their work is now in the register (DOWN, SEARCH, LIB rows), and their entries point there. B-216 needed no code change (D-81). `MoreLikeThisTest.aShowIsJudgedByTheSameRuleAsAFilm` and `tooFewSimilarGivesFewerOrNoneAndNothingElseIsBroughtIn`, plus `DetailsSimilarUiTest.aFilmWithFewerThanThreeSimilarHasNoRow`, confirm the decided behaviour. Closing it is the developer's call.

## 4. Release blockers found in Phase 2

1. **Open with Reflux (SRC-08) registers but cannot play.** Windows, Linux and Android offer Reflux for video files, but playback starts only from a library item. Reflux now answers an opened file in words, after any PIN, with the way to Sources; it never does nothing. Before Beta 4 is released, one of two things has to happen: either build playback of a file that is not in the library, or remove the three registrations (Windows `[Registry]`, the Linux `MimeType` and `%F`, Android's VIEW filter). That choice is the developer's.
2. **The installer hand-over (UPD-03)** is not built. Without it, the update notice on Windows can only point to the website.
3. **Signing (D-41)** is pending. An unsigned Windows build triggers SmartScreen.
4. **The Linux passphrase vault** is off until the developer accepts [LINUX-SIGN-INS.md](../../../product/LINUX-SIGN-INS.md), including finding F-3 (PBKDF2, not Argon2id). Off, Linux without a Secret Service still asks for sign-ins after a restart, as in Beta 3.

## 5. Not started or partial, by owner

- **Needs a decision first:** PROF-08 (ratings ceiling), SEARCH-05 (D-52 terms), SRC-08's play path or removal, LINUX-01-3 (review acceptance), WIN-02 (D-41), SRC-10 at target 37 (D-36).
- **Needs building:** SRC-05 to SRC-07 (Emby, DLNA, Plex Home: research only), PLAY-04, PLAY-08, NOTIF-08, the UI of SRC-10, the wiring of PERS-03 and PERS-05, UPD-03, WEB-13, the Phase 10 items (LINUX-03, UX-20, UX-21, SEC-05, QA-03, QA-04).
- **Needs evidence only:** every level 6 and 7 row; most are Phase 3 physical, VM or visual checks.

## 6. Failures seen in Phase 2

| ID | Test | Seen | Reproduced |
| --- | --- | --- | --- |
| FR-01 | `DetailsPhoneCriteriaTest.downloadStateIsReadAndChangedWithoutLeavingTheList` | Once, in a combined run of 61 | No: 3/3 alone, 53/53 in the same combination |
| FR-02 | `NotificationsUiTest.theSwitchIsOffAtFirstAsksForPermissionOnlyWhenTurnedOnAndSchedulesOnlyThen` | Once, in a combined run of 142 | No: 4/4 |

Neither is called flaky: each is carried into Phase 3's failure register and watched in the consolidated run.

### Phase 3 follow-up (2026-12-19)

| ID | Test | Cause | Fix | Evidence |
| --- | --- | --- | --- | --- |
| FR-01 | as above | Product. On a phone the line to keep a season (40 dp) sits above the episodes and comes from a read of its own (`offlineState`), which could finish after the page was drawn: every episode moved 40 dp down mid-tap, the tap ended outside the button and was dropped (seen in a failing run: the button went from y 721–769 to 761–780 across the click, and took focus without being pressed). Order-dependent, about one run in two alone, on `9c7de449` as well; the earlier attribution to `3ec27e4a` rested on too few runs and is withdrawn | `295147dd`: the page appears once the line is known; on a change of season the last line keeps its place, not drawn and out of reach | `theEpisodesDoNotMoveWhenWhatCanBeKeptIsRead` fails on `9c7de449` (40 dp) and passes with the fix; the class 4 runs of 4; 53 season, episode, search, offline and television tests pass. Closed on JVM evidence; the phone walk is still owed |
| FR-03 | `DownloadsUiTest.aRemoteRemovesACopyFromTheSheetWithoutLosingFocus` | Not found | — | Once in a run of four classes (44 tests); passed alone twice and after `DownloadsPagesUiTest` twice. Watched, not called flaky |
| FR-04 | `DownloadsPagesUiTest.twoVersionsAreOneWorkAndOneGoesAlone` | Test fixture: `RoomyStore` answered `storage()` but not `storage(path)`, which a copy checks when it starts; that fell through to the machine's disk, where a 5 % reserve on a nearly full disk refused a 9 GB copy | `9c7de449` (its message calls this FR-02, a number already taken above) | Reproduced with the disk's real shape (60 GB free of 952 GB): `[(FAILED, INSUFFICIENT_STORAGE), (COMPLETED, null)]`; passes with the fix |
