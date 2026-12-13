# Regression strategy

Beta 4 changes most pages, the library's format, the order of connecting and the start. This document says what the earlier evidence is still worth and what has to be run again.

## What earlier evidence is worth

| Evidence | Where | Worth for Beta 4 |
| --- | --- | --- |
| RC 1, Parts 1 to 8.10 (2026-12-03 to 2026-12-12) | [Baseline](../stage-1/RC1-BASELINE.md), [VERIFICATION.md](../../../verification/VERIFICATION.md) | **History and starting point.** It shows how the code behaved on the commits it names. It is never quoted as a result of Beta 4 |
| Beta 3's qualification | [Decision](../../../history/beta-3/BETA-3-QUALIFICATION-DECISION.md) | What testers have today, and the starting point of the upgrade test |
| Stage 1's runs and measurements (2026-12-13) | VERIFICATION.md | The state before the first change |
| Automated tests | The tests themselves | Run again with every commit: their last run is what counts |

A physical or VM result stays valid only while nothing that it depended on has changed. "Nothing changed" is shown by a comparison of the files, not assumed.

## What stays valid, and until when

| Earlier result | Valid while |
| --- | --- |
| Formats of the Linux packages, their dependencies and installation on five distributions (Part 8) | The packaging and the bundled libraries are unchanged. One install and removal of each format is repeated all the same |
| Windows installer: install, repair, remove (Parts 2 and 4) | The installer's definition is unchanged. UPD-03 will change it: then all of it is repeated |
| The licence audit (`legal/`) | No dependency is added. WorkManager or a new libmpv ends it |
| The choice of libmpv build and its codec list | The build stays (D-26) |
| Hardware decoding on the Intel laptop (B-159) and the 4K case (B-161) | The renderer is unchanged. They cannot be repeated without a physical Linux computer, and the record says so |
| Keyring sign-ins on Linux (Part 8.10) | SEC-01, SEC-02 and LINUX-01 change this: repeated |

Everything else is repeated.

## What is repeated

| Area | What must still be true | How | Changed by |
| --- | --- | --- | --- |
| Sources | Folder, Jellyfin, Plex, SMB and WebDAV: add, sign in again, narrow, refresh, away and back, remove | Contract tests; live Jellyfin; a hand walk on two platforms | PERF-05, LIB-01, LIB-11, SRC-05 to SRC-07 |
| Sign-ins | They survive a restart and an update, also while the keyring is locked; removing ends the session | The keyring run; each platform's store | SEC-01, SEC-02, LINUX-01 |
| Library | Identity, versions, Identify, excluded libraries, 11,000 files | Library tests; the performance tests | LIB-01, LIB-11, LIB-12 |
| Migrations | From every format since Beta 3, and interrupted at each step | QA-01's library; UPD-09's tests | Phases 1, 4, 5 |
| Watch state | Resume on another version; sent once; never overwritten by an older state; "From the start" | The tests that name WATCH_STATE.md's rules; two devices on one Jellyfin | DOWN-12, DETAIL-01, UX-02 |
| Profiles | Nothing of one in another, in every query old and new; PIN; deleting | The isolation test; a walk with two profiles | PROF-01 to PROF-10, HOME-07 |
| Playback | The matrix of formats, versions, sound and subtitles; next episode; mini-player; frozen picture (B-001) | Engine tests; the matrix by platform | PLAY, SUB |
| Downloads | Start, pause, resume, full storage, delete, play offline | Offline tests; the matrix | DOWN |
| Pages and movement | Back leads where one came from; focus is never lost; no page empty without a reason | Focus audit; walks | UX, HOME, SEARCH, DETAIL |
| Input | Touch, mouse, keyboard, controller, remotes; text entry; the rules of CLAUDE.md for haptics and buttons | Input tests; physical walks | WIN-01, PLAY-05, UX-25 |
| Watch Next | Continue Watching and next episodes on Google TV; what Amazon allows on Fire TV | Emulator and stick | NOTIF-08, HOME-01 |
| Packages | Every format installs, updates from Beta 3 and goes | Package checks; VMs; devices | UPD-03 to UPD-06, UPD-12 |
| Update and recovery | Notice, checks, refusals; a library put back from its backup | Private builds in sequence | UPD |
| Speed | No measured step slower than before Stage 2 | PERF-01 and PERF-04 | All |
| Privacy | No new request without a choice; logs clean | A recorded run of the network; the redaction tests | SEARCH-05, UPD-02, BG |
| Website | Links, downloads, strict policy, accessibility | The site's checks | WEB |

## When

- **Every commit:** CI.
- **Every merge of a feature:** the rows its record touches.
- **Every phase:** the rows in its tests, the isolation test, the migrations, the two Android devices where Android changed.
- **Stage 3:** everything, once, on one packaged build.
- **After a repair in Stage 3:** the automated part as a whole and the rows the repair touches. If the repair changes the library, sign-ins or the player, the upgrade and the playback rows too.

## Known faults as tests

Each fixed issue of the [tracker](../../../BETA-BUG-TRACKER.md) keeps its test. Stage 3 also walks the ones a test cannot see: B-001 (frozen picture), B-056 (short blank), B-061 (crash while resizing), B-159 and B-161 (Linux hardware; only if there is a machine), B-164, B-169.

A test that fails sometimes is run again and both runs are recorded. It is never weakened, and B-044's two tests stay the only known ones.

## The release candidates

Their regression is planned in their own programme, on their own commits. It may reuse this table; it may not reuse these results.
