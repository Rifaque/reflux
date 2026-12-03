> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phase 1: package for the independent review

Prepared 2026-11-30 by the implementer, for a reviewer who wrote none of it. Review state: [PHASE-STATUS.md](PHASE-STATUS.md). The reviewer's report and the answers to it are separate files; the report is not edited.

## What is reviewed

| Issue | Commits | Cause claimed | Change | Automated |
| --- | --- | --- | --- | --- |
| B2-008 | `167b96c` | Deferred transactions lose their snapshot to another writer (desktop, WAL) | `LibraryDriver`: `BEGIN IMMEDIATE`, 15 s wait, left clean when a begin fails | `LibraryConcurrencyTest` (6) |
| B2-016 | `b5b25cc` | Last session's "unavailable" shown as today's; a change of availability alone not announced; one failed read taken for absence; checks serial, and ended by an exception | `forgetUnavailable`, `recordAvailability`, `LibraryPipeline.watchAvailability` | `StartupAvailabilityTest` (5), `LibraryPipelineTest` |
| B2-004 | `201af48`, `c8367ae` | A running device never asked; a position under Jellyfin's 5 % was stored as 0 and that 0 erased the viewer's place | `recentUserStates`, `userState`, `refreshWatchState`, `refreshWatchStateOf`, `keepsPositionsFrom`, `keepEarly` | `WatchRefreshTest` (7), `JellyfinWatchStateReadTest`, `WatchReconcilerTest` |
| B2-005 (B-100) | `405f139` | The fallback's X shape had square corners | Corners cut along the dock's curve | `LinuxVideoShapeTest`, pixel test |
| B2-006 | `405f139` | A hover label did not report its area, so the native picture stayed above it | `HoverLabel` cuts the video | `VideoCutoutsTest`, pixel test |
| B2-003 | `d4aa3ea`, `7f28f7c` (tests only) | Fixed before the phase | None | `LinuxOverVideoWindowTest` |

Also: B2-012/B-088 (`8491834`), B2-002 (`d1a5be9`, Not Reproduced), B-104 (`256bdb1`), B-061 (decision paper), B-080, B-081, B-108, in the [register](PERSONAL-BUG-REGISTER.md) and [tracker](../../BETA-BUG-TRACKER.md). Criteria: [PHASE-1-EXECUTION-SPEC.md](PHASE-1-EXECUTION-SPEC.md), [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

## Acceptance evidence of 2026-11-29 and 30

Corrected after the first reading (R1, R10 to R13). Records and scripts: [phase1-evidence](phase1-evidence/). Pictures, recordings, packages and raw logs are on the owner's machine in `Documents/reflux-evidence/beta3-phase1`.

| What | Result | Record |
| --- | --- | --- |
| **B2-016, packaged Windows, corrected code (`3c18a6e`)** | 20 of 20 cold, 20 of 20 warm; 0 of 1141 readings falsely away while the server answered | `win-fixed4.jsonl` |
| The same, a server that takes the connection and does not answer | 2 of 2: said after 33 s and 33 s, back 2 s and 3 s after it answered. Refused sign-in (401): said to be away | `win-fixed4.jsonl` |
| **B2-016, packaged Android (minified release, debug-signed; phone emulator), corrected code** | 20 of 20 COLD, 20 of 20 WARM as Android reports them; 0 of 172 screen readings and 0 of 1633 pictures falsely away | `and-fixed4.jsonl` |
| The first builds (`d6158d6`) | Windows 20 of 20 and 20 of 20, 0 of 1,048; Android 20 of 20 and 20 of 20, 0 of 169 and 0 of 1,569 | `win-fixed.jsonl`, `and-fixed.jsonl` |
| Control, Windows, `167b96c` (before the fix), **three runs as the cases were made harder** | First: `normal`, `coldserver` and `itemfail` as then written, `late` pass, `slow` 2 of 2 fail (7 readings falsely away each). Second: with 0.4 s of network, `stale`, `coldserver`, `itemfail` pass. Third: the server slow to say it is there, or its first listing dropped for 2.5 s: `coldserver` 2 of 2 and `itemfail` 2 of 2 fail (5, 6, 29 and 28 readings). The plainest case passes on the old build on this machine: the control supports the mechanism, not that it is what the owner saw | `win-control-first`, `-second`, `win-control.jsonl` |
| Control, Android, `167b96c` | `coldserver` and `itemfail` fail cold and warm; `coldserver` still away at 40 s with the server answering | `and-control.jsonl` |
| B2-008, desktop, WAL (Windows) | 1,000 scans: 19,495 operations, 0 failed; 80 scans three times: 0 failed. Old driver: 284 of 1,384 and 276 of 1,433 failed. Kills while writing: whole | `b2-008-desktop-wal.txt` |
| B2-008, Android tablet emulator | 0 failed in every run that finished, the largest 25,068 operations over 1,000 scans; three kills while writing, whole each time; one run ended with its command and has no result. **Not WAL**: shows Android is sound, not that the desktop's fix works | `b2-008-android-stress.txt` |
| **B2-004, two emulators (two instances of the phone's), throwaway Jellyfin 12.4.0, corrected code** | 81 checks, all passed; two further FAIL lines are scenarios cut off by the memory watchdog, each run again whole | `b2-004-run4-corrected.txt` |
| Interrupted | `and-fixed4`: cold 19 was ended by the memory watchdog (its FAIL is kept in `and-fixed4-interrupted.jsonl`) and run again; later batches each began with a fresh emulator | `packaged-memory.txt` |
| B2-004, the first builds | Run 1 (phone and tablet): 41 passed, ended by the machine's memory. Run 2: ended by the watchdog at 5 GB. Run 3: 20 passed. Their "late" passed whichever way it went (R9), and in run 1 B overwrote a newer place (R1) | `b2-004-run1-`, `-run2-interrupted.txt`, `-run3.txt` |
| B2-004, control, `b5b25cc` (before the fix) | 5 of 12 fail: B, running, never has A's place; five minutes in are 0 on the server and B starts at the beginning | `b2-004-control.txt` |
| Full check, `3c18a6e`, Windows | 1,741 tests, 0 failed, 40 skipped | Gradle reports |

**Windows limits.** Nothing could be pressed there, so Sources' Try again, and use while away, were walked on Android only. Cold is a killed process, warm a closed one; the machine was not restarted.

**Not covered by anyone:** physical devices; a live server in the packaged runs; disk full, read-only; two addresses, a first address dead, several sources with one dead; a server slower than 1.5 s as a decision (R8).

## Questions for the reviewer

1. Can `BEGIN IMMEDIATE` hold up the interface (writes from the UI thread; 15 s)? Is a read-only transaction left that now takes the lock?
2. Does `forgetUnavailable` hide a true outage, race with the first check, or meet a profile or sign-in state wrongly?
3. `watchAvailability`: can jobs leak, pile up, or stop for good? Is the back-off bounded?
4. `refreshWatchState`: can an answer that is older than what is here win? What of clock skew? Is the run 2 observation a defect by WATCH_STATE.md?
5. `keepEarly` writes the user's own record on the server: can it overwrite newer data or another device's?
6. B2-005, B2-006: do the pixel tests prove the fix, and what is claimed beyond them?
7. Is any status stronger than its evidence?
