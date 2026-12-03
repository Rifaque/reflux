> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phase 1: independent review

Reviewed at `d6158d6` plus the uncommitted tests, package and evidence. Read-only: source, diffs, bytecode of SQLDelight 2.4.1's JDBC driver, the evidence records, and the proxy log kept beside them (`Documents/reflux-evidence/beta3-phase1/proxy-b.log`). Nothing was built, run or changed. A "confirmed defect" is one whose code path was traced; where a record shows it happening, that is said.

## Result

**The phase should not exit yet.** B2-004 has three defects to fix (R1, R2, R3); two of them can put a viewer back to an older place, and one of those is visible in the implementer's own records. B2-008's cause and fix hold. B2-016's fix holds for what was tested and has conditions (R4 to R6). B2-005, B2-006, B2-003 and B2-012 hold for what they claim, with narrow evidence.

## Findings

### R1. On Android the "1.5 s of patience" does not exist: Play waits for the whole request, then throws its answer away

**High. Confirmed defect, seen in the records.** `library/.../Library.kt:318` (`withTimeoutOrNull(STATE_PATIENCE_MS)`); `android/.../AndroidEnvironment.kt:82-109` (`AndroidFetcher`).

- `AndroidFetcher.send` is a blocking `HttpURLConnection` inside `withContext(Dispatchers.IO)`. Cancelling that coroutine does not interrupt it, and `withContext` does not return until its block has ended. The timeout takes effect only after the request ends (10 s connect, 30 s read, per address), and `withTimeoutOrNull` then returns null: the answer is discarded.
- Record, run 1, "late" (`proxy-b.log`, 2026-11-29): the plan's `GET /Items` ran from 23:43:26.755 to 23:43:34.275; `PlaybackInfo` began at **23:43:34.286**, 11 ms after it ended and 7.5 s after Play, not 1.5 s. The same in run 2 (about 00:30:00 to 00:30:07.6) and in run 3's "stale" (00:41:46 to 00:41:53). The request that ends as `PlaybackInfo` begins is taken for the plan's from its timing; the log does not name the caller.
- The server's newer place (2000 s) had therefore arrived and was dropped; B began at 1213 s. In run 1 B then reported 1224 and 1234 and stopped at 1237 (`Sessions/Playing/Progress` and `Stopped`, bodies in the log), after the server had been set to 2000. The newer place was overwritten. The package says this of run 2 only, as something B "would have" done, and explains it by "the 1.5 s of patience". Run 1 shows it happening, and the explanation is wrong.
- Worse, from the code: a downloaded or local copy is wanted, and the same film is also on a server whose address does not answer (away from home). `refreshWatchStateOf` asks every syncing source that is not `UNAVAILABLE`; at start it is `UNKNOWN` (R5). Playing the local file waits up to 10 s per address.
- `WatchRefreshTest.aServerThatDoesNotAnswerIsNotWaitedFor` uses `awaitCancellation()`, which is cancellable, so it cannot see this. WATCH_STATE.md ("waiting at most 1.5 s"), DECISIONS.md, the register and the package state what is not true on Android. Desktop (`sendAsync().await()`) is cancellable.
- **Direction:** do not wait on the request itself (run it in a scope of its own and await a deferred with the timeout), or make the fetcher cancellable; apply a late answer while nothing has been reported yet; test with a blocking fetcher.

### R2. An older answer can win: a scan that began earlier undoes what the new reading settled

**High. Confirmed defect by trace; a regression of `201af48`; not seen in a record.** `Library.kt:206, 243-263` (scan), `:300, 328-346` (settle); `LibraryPipeline.kt:220`; `Reconciliation.kt:85-96`.

- `LibraryPipeline.kt:220` skips the reading only while *its own* re-read runs (`reading == null`). The start-up scan, pull-to-refresh, Sources' refresh and change notifications call `refresh()` elsewhere, so a reading and a scan overlap. A scan reads every item (`catalog().toList()`, minutes for a large or slow server) and reconciles at the end.
- Trace: the scan reads film F as S0 (dated T0). The viewer plays F and stops at Y (local change t2 > T0); the stop reaches the server. At the next check the reading finds agreement and writes the baseline (Y, `reconciledAt` t3 > t2). The scan commits with S0: no agreement; `sourceChanged` (S0 differs from the baseline); `localChanged` is t2 > t3, **false**; line 96 gives `sourceWins` with no comparison of dates. S0 replaces Y; a finished film becomes unfinished. Before `201af48` nothing moved the baseline during a scan, `localChanged` was true, dates were compared, and Y stayed.
- The same without local playing: another device moves S0 to S1, the reading adopts S1, the scan puts S0 back. Also between two readings (a slow `recentUserStates` settled after a plan's `userState`).
- It heals at the next check if the server answers and F is among its 30 latest. It does not heal if Play comes first and the server does not answer in time: playback starts at S0 and reports it as the newest.
- It breaks WATCH_STATE.md's "a source value that was already weighed never overwrites anything again". No test overlaps readings. The "stale" acceptance case (S10) plays throughout, so `isPlaying` excludes the film and the case cannot reach this.
- **Direction:** a dated record older than the baseline's `lastPlayedAt` is not news; or serialise readings with scans; or note when each answer was asked for and refuse one asked before the last reconciliation.

### R3. The reading before Play also delivers pending updates, outside the timeout

**Medium. Confirmed defect, all platforms.** `Library.kt:318-319, 328-346`; `WatchSync.kt` `deliver`; `JellyfinSource.kt:237-262`.

- Only `userState` is inside `withTimeoutOrNull`. `settle` then calls `deliver`, which may send `setPlayed`, `updatePosition` (a stop), `keepEarly`'s GET and its POST, each with the fetcher's own 30 s per address. `planPlayback` waits for all of it.
- Scenario: a stop was lost while the server was away (a supported case). The server is back, at 1.4 s per request: Play waits about 5.6 s. If it answers the GET and then stalls: 30 s and more.
- **Direction:** reconcile before Play, deliver in the background.

### R4. A reading that fails keeps an unread library from being read again

**Medium. Confirmed defect.** `LibraryPipeline.kt:217-226`.

- `refreshWatchState` (line 220) comes before the re-read is launched (222 on), in one `try`. When it throws, "Checking a source failed" is reported and the re-read is skipped, every time. A server whose last-watched query fails or times out (it sorts the whole library by date played and asks for media sources), while its catalog can be read, is never re-read by itself: B2-016's promise, broken by B2-004's change. No test has such a source.
- It writes a diagnostics line every 30 s for as long as it fails. A revoked token (401) arrives here as a plain failure and asks for no sign-in until a scan.
- **Direction:** a `try` of its own, after the launch.

### R5. What was away is "not checked" at start, and what asks "is it away?" takes it for there

**Medium. Confirmed behaviour; the harm depends on the network.** `Library.kt:186`; `AppState.kt:386`; `VersionSelector.kt:66, 174`; `Library.kt:312`.

- Between `forgetUnavailable` and the first answer the version selector no longer sets the away copy back: Play may choose a server copy that was last known to be away over a lesser local or downloaded one, and fail or wait. Before, it chose the local copy.
- The window is as long as a failed check. Every outage in the evidence is a **refused connection** (`proxy.py`, `down()`) or a 500, answered at once. An address that swallows packets (usual away from home) takes 10 s per address; one that accepts and hangs, 30 s. `proxy.py` has a `hang` mode that no case uses. "A real outage is still said, in bounded time" is shown for refusal and 500 only.
- **Direction:** keep the memory for choosing versions and forget it only for what is shown, or record that it is accepted; test a hanging server and a dead first address.

### R6. `forgetUnavailable` runs for each activity on Android, and for sources that can never be asked

**Low. Confirmed path.** `MainActivity.onCreate` to `AppState.start`; `SourceRegistry.load`.

- "As it starts" is every new `MainActivity` in a living process, so an outage known now is forgotten when the activity is recreated.
- A stored connection that cannot be opened or decoded has no adapter (the factories return null), so nothing ever checks it. If it was `UNAVAILABLE` it is now "not checked", shown as connected, for good.

### R7. Playing a local or downloaded copy posts a "stopped" to the server every 30 seconds

**Medium. Confirmed code path; what a server makes of it was not observed.** `LibraryPipeline.kt:220` to `Library.settle`, `Reconciliation.updateFor`, `JellyfinSource.updatePosition:269`, `reportStopped:237`.

- `isPlaying` knows only sessions of that same server. While the same film plays from a folder, a download or another server, its Jellyfin record (among the 30 latest, compared before, same timeline) is behind at each check, so each check sends `Sessions/Playing/Stopped`, `keepEarly`'s GET and, while the server keeps nothing, its POST. Before, only a scan did.
- A stop each half minute is likely to show in a server's activity log and notifications.
- **Direction:** leave out works playing here at all, or send once at the end.

### R8. A late answer is lost by design too, and that is in neither register nor tracker

**Medium. Possible risk; needs an owner decision.** With R1 fixed, a server slower than 1.5 s still makes Play start at the old place, and the first report makes it the newest. By the letter of WATCH_STATE.md that is not a defect; by B2-004's report it is the reported symptom on a slow server. Only the uncommitted package mentions it.

### R9. The acceptance check for "late" passes whichever way it goes

**Medium. Missing evidence.** `scripts/twodev.py`, S7. `started > end - 13` is true of 1213 (the older place, runs 1 and 2) and of 2000 (run 3). "Nothing was set to zero" is true of the server being overwritten with 1237. The check is named "does not lose it" and passes when the newer place is lost. In run 3 the plan's answer was not the late one: scan answers were still arriving between "before" (1213) and "started" (2000), so something other than a bounded wait brought it.

### R10. The count of B2-004 checks is wrong

**Low. Documentation error.** Run 1's record has **41** passed checks, not 33 (S1 7, S5 5, S2 7, S3 14, S4 3, S6 3, S7 2). 33 is S1, S5, S2 and S3 only; killed, zero and away are left out. With run 3's 20 that is 61 lines, 59 distinct. "53 of 53" understates the record. No failed check is hidden. Run 1's "late" play is not mentioned (R1). The control's 5 of 12 and run 2's account are right.

### R11. The Windows control is reported selectively

**Medium. Documentation error.** `win-control-first.jsonl`, `win-control-second.jsonl`.

- On the unfixed build `coldserver` **passed 4 of 6** and `itemfail` **passed 4 of 6**. The package reports only the 2 of 2 of each that failed. The cases or proxy appear to have been made harder between runs (`connected_s` in the passes is about 0.3 s after Home; in the failures about 2 s). Making a case sensitive is proper, and the fixed run's timings (about 1 s) fit the harder version; leaving out the other runs is not proper.
- What it means: the old build fails on this Windows machine only when requests are held up. The plainest case (`stale`: remembered as away, server answering in 0.4 s) passes on the old build there. The control supports the mechanism, not that it is what the owner saw. Android's control is stronger.

### R12. "0 of 1,821 readings falsely away" has the wrong denominator

**Low. Documentation error.** Falsely away is counted only in the 28 launches where the server answered: **1,048** readings. 1,821 includes the outage cases, where "away" is right. Android's 169 and 1,569 are from its right 28 launches. A reading is taken about every 0.35 s on Windows, so a shorter flash is not seen. The 40 of 40 launches are right on both. The picture templates the detection rests on and the per-launch frames are not in the repository.

### R13. An unfinished Android stress run is not mentioned

**Low. Documentation error.** `b2-008-android-stress.txt` has a 500-round run with a start and no result before the 25,068 one. "0 failed in every run" is "in every run that finished". The desktop's 500 rounds need a change of a private constant (`ROUNDS = 40`) and the old-driver control a hand-edit; no diff of either is kept.

### R14. Required B2-004 scenarios not run and not listed as not run

**Medium. Missing evidence.** The specification (section 12) and the matrix ask for **clock skew of hours** and for the control "reporter disabled: B must not resume". Neither was run; the package's "Not covered by anyone" names neither (the register says live skew was not run). Skew matters: `adopt` stores the server's date as `updatedAt`, and `localChanged` compares it with this device's clock. Traced, unmeasured: with the server ahead, the report before a stop can beat the local stop for one check and un-finish a film briefly; with the server behind, a device with an unreconciled older place beats another's newer one (older than this phase). No unit test sets the clocks apart with the new readings. Also not run in the packaged application: 401, first address dead, hang, several sources with one dead.

### R15. Only the 30 latest are asked for

**Low. Possible risk.** `JellyfinSource.kt:773`. A season of more than 30 episodes marked elsewhere, or a device asleep for long, is not caught up until a whole scan. "More than anyone watches between two askings" is not so of a mark.

### R16. A standing cost per server

**Low. Possible risk, not measured.** Every 30 s for each Jellyfin server: a sorted library-wide query with media sources, and a transaction that takes the write lock and rewrites up to 30 `watch_sync` rows though nothing changed (`Library.reconcile` always upserts). On Android it runs while the activity exists, in the background too.

### R17. `keepEarly` overrides the administrator's settings, and has a small window

**Low. Possible risk; owner decision.** `JellyfinSource.kt:252`. It writes wherever the stop left nothing, with no share: also where the administrator raised the minimum, and for works too short for the server to keep a place in. Other clients' Continue Watching shows them. It reads, then writes: another device's report between the two is overwritten (milliseconds, repaired by that device's next report). Only the position is sent. DECISIONS.md lists it for the owner's review.

### R18. `silentByItsRule` assumes 5 %

**Informational.** A genuine start-over elsewhere within the first 5 % is not followed by a device that is also within it. Consistent with the rule as written; well covered by `WatchReconcilerTest`.

### R19. `LibraryDriver`: what was looked for

**Informational.**

- A failing COMMIT or ROLLBACK does **not** leave a thread in a transaction: SQLDelight's `Transaction.endTransaction` restores the enclosing transaction in a `finally` (bytecode), the setter closes the connection, and SQLite rolls back. Disk full is still untested, but that hazard is refuted.
- "Every transaction in the library writes" (`LibraryDriver.kt:20`) is not exact: `checkPin` on a waiting profile or one without a PIN, refusals in `changePin` and `deleteProfile`, and `settle` without a profile only read, and now take the lock. All are short.
- Library tests on `testDatabase()` do not exercise `LibraryDriver`; `LibraryConcurrencyTest` does.

### R20. The label test can pass on nothing

**Low. Test quality.** `LinuxOverVideoWindowTest.kt:156` skips an icon it does not find and asserts no minimum: with none found, B2-006's part passes. Two icons were in fact tested, as the register says.

### R21. B2-005's remaining matrix rows

**Low. Missing evidence, disclosed in the register.** Scrolling, fractional scale, the docking animation, a letterboxed film and the integrated renderer's own control were not run.

### R22. B2-003's sharpness is one row of pixels at one scale

**Low. Missing evidence.** It shows the picture is not blurred there and that the measure finds a blur. It says nothing of fractional scale, fullscreen, the dock or Hyprland, which the matrix asks for and the report named. The status is worded within this.

### R23. B2-012's fix

**Informational.** No defect found: the guard on `mutableVideoSize` is reset at each load (`Media3Player.kt:213`). The size change mid-stream, closest to the report, is skipped on the emulator. "Blocked" is the right status.

### R24. Controls named in the register without a record

**Low. Missing evidence.** "With the poll and the plan-time reading off, and with the early-position rule off, the tests fail", and B-081's 300 and 300 scans, have no output or diff in the repository. The old-commit control (`b2-004-control.txt`) is good and is what supports B2-004's cause.

### R25. Uncommitted tests and evidence

**Low. Missing evidence.** `TwoDevicesOnDeviceTest` is a driver (`assertTrue(true)`); all judgement is in `twodev.py`. `LibraryStressOnDeviceTest` uses reflection and, on request, writes to the installed library; off by default. Both are right to be opt-in. They, the evidence and the package are uncommitted, so exit-gate row 9 (clean tree) is not met now.

## The package's questions

1. **Interface held up?** No write from the UI thread was found: `AppState.read` and `SerialWatchReporter` move them to `background`; the UI thread's own calls are reads, which WAL does not hold up. What the viewer asks for (a switch, a PIN, "watched") can wait up to 15 s rather than 5 behind another writer; measured 0.7 to 1.5 s for 11,000 items. Read-only transactions that take the lock: R19.
2. **`forgetUnavailable`.** It hides an outage no longer than the first check takes, and keeps sign-in. It changes what Play chooses meanwhile (R5), runs per activity and for sources that cannot be asked (R6). No race with the first check inside `AppState.start`: it ends before `refresh` and `watchSources` begin. It is for every profile's sources, as the watcher is.
3. **`watchAvailability`.** Jobs do not pile up (one per id, children of the watch) and do not stop for good: one that ended is started again at the next turn, and a check that throws is caught. One whose adapter never returns is not asked again until `watchSources` restarts; HTTP timeouts bound that. Back-off is bounded (30 s; 31 intervals). It can be starved of its re-read (R4). A source with an empty listing, or a signed-out server, goes away and back every 30 s with a read each time, as before this phase; pages are now told each time.
4. **Older answers.** They can win: R2. Skew: R14. The run 2 observation is not a defect by WATCH_STATE.md's letter, but its cause is R1; it happened in run 1 too and there overwrote the newer place. R8 is what remains after R1.
5. **`keepEarly`.** Newer data only in a window of milliseconds; the administrator's own settings always: R17.
6. **B2-005, B2-006.** The pixel tests prove the fallback's fix for two icons and for corners at rest at scale 1, with a failing control. Beyond them: R20, R21. The register claims no more.
7. **Statuses stronger than evidence.** B2-004 "Fixed" is too strong (R1, R2). B2-016 "Fixed" is supported for refused, slow and failing-read servers, not for hanging ones. The others are worded within their evidence. The package's numbers and explanation: R1, R10 to R13.

## Verdicts

| Issue | Verdict | Conditions |
| --- | --- | --- |
| B2-008 | **Supported** | Cause, deterministic control and fix proven on WAL. Android's record shows only that Android is sound, as it says. Correct R13; disk full and read-only stay open by name |
| B2-016 | **Supported with conditions** | Fix R4; decide R5; run a hanging server and a dead first address; correct R11, R12. A proven mechanism, not shown to be the owner's case |
| B2-004 | **Not supported as Fixed** | Cause established by the control. Fix R1 and R2 with tests that fail before, and R3; decide R7, R8, R17; run clock skew; make "late" discriminate; correct R10 |
| B2-005 / B-100 | **Supported with conditions** | Container and VM, at rest, scale 1; R21 stays listed |
| B2-006 | **Supported with conditions** | Two icons, container and VM; assert a minimum (R20) |
| B2-003 | **Supported with conditions** | "Fixed before, verified in a VM"; R22 stays listed |
| B2-012 / B-088 | **Supported** | The rotated film only; the report stays blocked, as said |
| B2-002 | **Supported** as Not Reproduced | Partial, as said |
| B-104 | **Supported** as fixed in source | Leaves libmpv its choice where uncertain; physical pending |
| B-080 | **Supported** | Waits for an account to exist; the comparison is unchanged |
| B-003, B-061, B-081, B-084, B-094, B-099, B-108 | **Supported** as worded | B-081's 300 scans have no record (R24) |

## What blocks the exit

- **R1 and R2**, with regression tests. R3 and R4 should be fixed with them: the same lines.
- B2-004's acceptance for "late" and clock skew, run on the fixed code (R9, R14).
- The package and register corrected (R1's explanation, R10 to R13), and the evidence committed (R25).
- R5, R7, R8 and R17 need the owner's word or a fix; recorded, they do not block.

## Second reading (563360c)

`563360c` and `89794ee`, read by diff and trace; nothing was built or run. "Eight of ten failed on `d6158d6`" has no record in the repository; by trace it is right (the clock set back and the server hours away pass on the old code; the tenth needs the old signature adapted to compile).

### The findings

| Finding | Status | What was tried |
| --- | --- | --- |
| R1 | **Closed** | `join` of an `async` in a detached scope returns at 1.5 s whatever the request does; 1.5 s for all sources together. The scope inherits the caller's dispatcher (`Dispatchers.Default` from `AppState.read`; never the main thread). Caller cancelled: `finally` cancels it. Request exceptions stay in `runCatching`. Left behind: one IO thread per Play on a hung address, until its own HTTP timeout; bounded. A query that throws between two `async` calls leaves a request to end by itself; harmless. The test blocks a thread as Android does and would fail before. A late answer is still discarded: R8 stands |
| R2 | **Closed for the trace** | An answer asked for before the last settling is refused, before the baseline is written, so refused real news is heard at the next check. Tried: slow reading against a plan-time answer (refused); older answer when the baseline did not move or an update is pending (`localChanged` is then true, dates are compared, the local place stays); another device's change adopted meanwhile (refused); first meeting (no guard, dates compared, as before); `deliver`'s later mark (refuses at most one check's news); equal milliseconds (strict comparison, processed); clock stepped back (guard off, then at most one check's news refused). Remaining: N4 (skew) and N3 (the mark). A refused entry's favorite waits for the next scan |
| R3 | **Closed** | Plan-time delivery is gone. The pending update is kept: `remembered` keeps the old `reconciledAt`, so `localChanged` stays true and the next check or scan computes it again. "The next check" holds for the server's 30 latest; others wait for a scan, as before this phase |
| R4 | **Closed** | The re-read is launched first; the reading has its own `try`; reported once per failure run. A 401 there still does not ask for sign-in (as before) |
| R5 | **Closed for Play; opens N1** | Race with a first check tried: a late `awayBefore` entry on an `AVAILABLE` source has no effect, and the SQL only changes rows still `UNAVAILABLE`. Pins and continuity rank below availability, so follow it. Downloads keep their own state. A source's own page has only its copies, so is unchanged |
| R6 | **Closed**; position on activities **accepted** | The watch ends with the activity (`work.cancel` in `onDestroy`), so in an old process the remembered absence is as stale as after a restart, and `awayBefore` now keeps Play from suffering by it. Say so in DECISIONS.md |
| R7 | **Closed in effect; can stick (N2)** | Wrong profile only defers another profile's update to the stop. The command line's reporter is the same class. A scan's delivery is not filtered, as before this phase |
| R20 | **Closed** | At least two icons are required |

R9 to R14 and the other documentary findings were not part of this commit and stand as written. R14's unit part is half answered: the new skew test changes one side at a time and never has both sides changed with the clocks apart.

### New findings

**N1. A film's page and its versions can say "Not connected" of a server that answers, and refuse it, until the first check.** Medium. Confirmed by trace. `Library.selectVersion:565-569`; `Models.kt:281, 309, 401-402, 430`; `Playback.kt` (`it.playable`); `Problems.kt:91`.
- `selectVersion` is also what the pages read. Where a work has another copy that is `AVAILABLE`, the remembered copy is given `UNAVAILABLE`: the version's row says "Not connected", a pin's note says "Your choice isn't connected right now", and choosing that copy by hand gives "This can't be played right now", although Home and Sources say nothing is wrong. That is B2-016's report on another page, for as long as the first check takes (a slow server: seconds). Before `563360c` these said nothing false.
- Also: the only `AVAILABLE` copy may be one this device cannot play. It then ranks first, `best` is null, and Play refuses instead of trying the other.
- Direction: rank with `awayBefore`, but leave what is shown and a hand-chosen copy as `UNKNOWN`; or apply it in `planPlayback` only, when no version was chosen and the copy that is there is playable.

**N2. `underway` can keep a work for the life of the process.** Low. Confirmed by trace. `WatchSync.kt:40, 50`; `PlaybackController.stop`, `onState`.
- `stop(final = false)` (Try again, a track change) reports progress and sets `finished`; if the new plan fails, `close()` calls `stop()` again, which reports nothing: the work stays in `underway`. The same when a film is played again after it ended in the same session (`PLAYING` still reports, the later stop does not). Also if `library.stopped` throws, since the removal is after it.
- Effect: readings do not deliver that work's pending updates until it is played and stopped again, a whole scan, or a restart. Adoption is not affected, nothing is lost.
- Direction: tie it to the session's life (removed when the session closes), not to the reports.

**N3. Delivery marks a copy as settled at the time it ended, hiding what changed here meanwhile.** Medium. Confirmed by trace; older than this phase, in reach of every check since `201af48`. `WatchSync.kt` `deliver` (`markWatchSyncReconciled(now(), …)`).
- Place P3 is computed at t3; delivery is slow (a list of updates, up to 30 s each) and ends at t5; the viewer, playing a local copy, stops or finishes at t4. Reconciled is t5, so the local change at t4 is no longer "changed": it is never told, and the next reading sees the server's P3 as changed and adopts it. The place goes back, or a finished film becomes unfinished; the server never had the later place, so it does not heal. A scan's delivery is not filtered by `underway`, so playing at the time does not prevent it.
- Direction: mark with the time the update was computed. It fits the new guard.

**N4. An older scan answer still wins where the clocks are far apart and nothing settled in between.** Low. Confirmed by trace. The scan lists S0, dated by a server hours ahead; the viewer stops at t2; no check runs before the scan commits. Both changed, S0's date is "later", S0 is adopted; healed at the next check if the server has the stop. Direction: an answer asked for before the local change (`asked < changedAt(local)`) cannot be news about it: no clock but this device's is needed.

**N5. Play can now fail, or wait, on the database.** Low. Confirmed by trace. `Library.kt:355-363`. `settle` was inside a `catch (_: Exception)` and no longer is: a database error (a second process holding the lock past 15 s) now ends Play with "This couldn't be played right now" where it went on before. And the write lock is waited for outside the 1.5 s (a large scan's 0.7 to 1.5 s, 15 s at most), as since `201af48`. Direction: catch it; what Reflux knows is what it goes by.

**N6. No document says what changed.** Low. Documentation error. `563360c` touches no document. WATCH_STATE.md should say that an answer asked for before the last settling changes nothing, that a work playing here is told at its stop, that Play tells nothing, and that "not checked" may rank as away (its selection rule 1 says the contrary).

**Blocking Android requests, for the tests:** `aRequestThatCannotBeInterruptedIsNotWaitedForEither` proves R1 on the JVM. The emulator rerun should show from the proxy's log that `PlaybackInfo` begins within about 1.5 s of Play, with `late` made to discriminate (R9).

### Is the code now supported?

- **B2-004: supported with conditions.** R1 to R3 are fixed and their tests would fail without the fix. Conditions: N3 fixed (it loses a place for good, and is one line) or accepted by the owner in writing; N5's catch restored; N2, N4 and R8 recorded at least.
- **B2-016: supported with conditions.** R4 and R6 closed. Condition: N1, which says "Not connected" of a server that answers, fixed or accepted.
- The acceptance reruns, R9 to R14's corrections and N6 are apart from this.

## Third reading (b3a9568)

`b3a9568`, by diff and trace; nothing was built or run. The objection to the N3 direction is right: the mark alone leaves both sides changed, and the source's date of the told place is the later one.

### Status

| Finding | Status | What was tried |
| --- | --- | --- |
| N1 | **Closed** | An unplayable copy is never taken (`playable` is asked); a hand-chosen copy, a track change or a re-plan by version is tried as it is; Try again chooses afresh; a source's own page has only its copies; pins and continuity keep their order among the copies that are there. Pages may mark as best a copy Play does not take until the first check; harmless |
| N2 | **Closed for the cases given** | `playbackEnded` runs after the flush and on any end of the session, and a new session waits for the old one's release. Left, Informational: an earlier episode of the same session, played again after it ended or left by a failed Try again and then switched from, stays until restart; only its pending updates wait |
| N3 | **Closed for the trace**; opens T1 and T2 | The mark is taken before the local state is read, so a change in between is told twice at worst |
| N4 | **Closed** | Starvation: an item is refused only if it changed here between asking and writing. Playing a local copy with a slow server refuses most answers while it plays, which is right, and the first answer asked for after the stop is heard. Scans: that item only; the next reading or scan hears it. First meeting: refused only if changed meanwhile, and no baseline is written, so the next is still a first meeting. Adopted state dated by a clock ahead is not compared until that moment passes, and then only for an overlapping answer |
| N5 | **Closed** | The catch is back. Waiting for the write lock (a large scan's 0.7 to 1.5 s; 15 s at most) is still outside the 1.5 s: Low, as recorded |
| N6 | **Closed**, but see T3 | WATCH_STATE.md and DECISIONS.md say what the code does |

Echo rule, also tried and held: profile (in the key), copies (keyed as the baseline is), positions (what is compared is what was sent, after `reportedPosition`), memory (one entry per path told), atomicity of the map, the guard (a refused answer does not use an entry up).

### New findings

**T1. An echo entry that is not heard stays, and later takes genuine news for the echo.** Medium. Confirmed by trace; narrow. `Library.kt`, `reconcile` (the `echo` block); `WatchSync.kt` `deliver`.
- An entry is removed only when it matches. A partial update matches on one field: `{played=false, position=null}` matches **any** unfinished state at any place; `{played=null, position=0}` matches a **finished** one (position 0); `{played=true}` matches any later finish.
- Some are never heard by the readings: un-marking leaves a Jellyfin record undated, and `recentUserStates` drops undated records. A played mark on a work watched there long ago may keep its old date and be outside the 30 (server behaviour not run here).
- Scenario: the viewer marks a film unwatched here while the server is away; it is told later (`updateFor`: played false, position null). Nothing is heard back. In the same run of Reflux, while this device is asleep or the server is out of its reach, another device watches to 30 minutes. The scan on return hears "not played, 30 min": taken for the echo. Nothing changed here, so nothing is told; the baseline becomes 30 min, "already weighed", and it is never adopted, by a reading, at Play or after a restart, until the server's record changes again. Play starts at 0 and reports that as the newest. Without the rule it would have been adopted.
- While that device goes on playing with this one connected, the second report is heard, so the loss needs the last state to be the first one heard.
- **Direction:** apply the rule only where the local state changed since the mark (`changedAt(local) > baseline.reconciledAt`), which is the one case it exists for: with nothing changed here, hearing the echo is agreement already. And drop the entry at the first answer that is weighed, whether or not it matches; compare a null field with what the source must then have (not played, position 0), not with anything.

**T2. A told place whose reply is lost or late is not remembered.** Low. Confirmed by trace. `WatchSync.kt` `deliver`: the entry is made after the calls return, and only if they succeed. If the server takes the place and the reply is lost (30 s timeout), or a reading overlaps a scan's delivery, the echo is heard with no entry: both sides changed, the source's date is later, and the older place is adopted; if the viewer had stopped meanwhile on a local copy, for good. Needs the viewer's change during that one request. Direction: make the entry before sending and keep it on failure.

**T3. Links to files that are not committed.** Low. Documentation error. DECISIONS.md at `b3a9568` links PHASE-1-INDEPENDENT-REVIEW.md and PHASE-1-REVIEW-DISPOSITION.md; neither is tracked at that commit. Commit both before a link check or a push. "No source's clock is relied on" is also too strong: where both sides changed, the source's date still decides.

### What remains in code

- **Critical, High: none**, for B2-004 and B2-016.
- **Medium: T1 only** (B2-004), opened by this commit's echo rule. It should be fixed: the direction is a condition and a removal. R8 stays the owner's decision, and is recorded.
- **Low:** T2, N2's remainder, N5's lock wait, R15 to R17.
- **B2-016: supported**, acceptance reruns aside. **B2-004: supported once T1 is fixed**, acceptance reruns aside.

## Fourth reading (3c18a6e)

`3c18a6e`, by diff and trace; nothing was built or run.

- **T1: closed.** The rule applies only where something changed here since the mark, so genuine news with nothing changed here is adopted as before. The entry goes at the first weighed answer asked for after it, matching or not; an absent field stands for what the source must then have (not played; position 0), which is what `updateFor` implies in each case it can produce. The new test follows the reported scenario and would fail before.
- **T2: closed.** The entry is made before sending and kept on failure. A failed update stays pending, so the place is told again. The test would fail before.
- **T3: the wording is corrected; the links are not.** DECISIONS.md still links PHASE-1-INDEPENDENT-REVIEW.md (untracked) and PHASE-1-REVIEW-DISPOSITION.md (not in the tree). Low; commit both before a link check or push.
- **`asked >= at`.** An answer asked for before the telling is not the echo and does not use the entry up. If the viewer changed something after the telling, the guard refuses that answer; if nothing changed, the two agree.
- **T4, Informational.** Dropping the entry leaves one sequence open: a scan's delivery is in flight to a slow server, a reading asked for meanwhile hears the state from before it (which uses the entry up), the server takes the older place last, and the viewer stopped a local copy in between. The older place can then be adopted. The same if the viewer's change falls after the update was worked out and before it was sent, with a reading asked for in exactly that gap. Both need a scan's delivery and a reading to overlap on one film within one slow request. Delivering to one source one batch at a time would close it. Not a reason to hold the phase. A clock set back after a telling only delays the rule until that moment passes.

### Final verdicts, code only (acceptance reruns aside)

| Issue | Verdict |
| --- | --- |
| B2-008 | **Supported** |
| B2-016 | **Supported** |
| B2-004 | **Supported** |
| B2-005 / B-100 | **Supported**; R21's rows are evidence still open, not code |
| B2-006 | **Supported** |
| B2-003 | **Supported** as fixed before the phase, no code change in it; R22's rows are evidence still open |

No Critical, High or Medium finding known to this review remains in the code. Remaining Low or Informational: R15 to R17, N2's remainder, N5's lock wait, T4. Owner's decisions: R8, R17. Evidence and documents still to settle before the exit: the reruns on this code (R9 discriminating, R14's clock skew and reporter-disabled control, a hanging server and a dead first address for R5), R10 to R13, R24, R25, T3.
