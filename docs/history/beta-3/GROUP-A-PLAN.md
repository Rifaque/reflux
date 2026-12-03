> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Group A plan: reliability, connectivity, playback and data integrity

Phase 1. The operational specification is [PHASE-1-EXECUTION-SPEC.md](PHASE-1-EXECUTION-SPEC.md); issue details are the [register](PERSONAL-BUG-REGISTER.md) and the [tracker](../../BETA-BUG-TRACKER.md). No solution is asserted here; candidates are for Stage 2 to compare. **Executed 2026-11-29:** results are in the register, the tracker and [PHASE-STATUS.md](PHASE-STATUS.md).

## Issues

| Issue | Priority | Kind of work expected |
| --- | --- | --- |
| [B2-008](PERSONAL-BUG-REGISTER.md#b2-008) SQLite snapshot conflicts | High | Reproduce by stress, fix, prove |
| [B2-016](PERSONAL-BUG-REGISTER.md#b2-016) False disconnected at start-up (with B-003) | High | Instrument, reproduce, fix |
| [B2-004](PERSONAL-BUG-REGISTER.md#b2-004) Cross-device progress | High | Locate the lost hop, then decide |
| [B2-002](PERSONAL-BUG-REGISTER.md#b2-002) VM audio | High | Reproduce in the VM; product or environment |
| [B2-003](PERSONAL-BUG-REGISTER.md#b2-003) Linux picture and controls (with B-084, B-099) | High | Verify; fix only what is shown |
| [B2-005](PERSONAL-BUG-REGISTER.md#b2-005) Linux mini-player corners (with B-100) | Medium | Verify integrated; fallback fix or owner's acceptance |
| [B2-006](PERSONAL-BUG-REGISTER.md#b2-006) Tooltips behind the video | Low | Reproduce on both renderers; fix |
| [B2-012](PERSONAL-BUG-REGISTER.md#b2-012) Android tiny video (with B-088) | Medium | Media matrix, then the owner's film |
| B-104 hybrid GPU decoding | Medium | Implement as researched; acceptance on the owner's laptop |
| B-061 Skia crash after Direct3D failure | High, provisional | Safe reproduction or upstream evidence; decision |
| B-094 Fire TV path playback | Medium | Attribute |
| B-081 first folder empty | Low | Product or test |
| B-080 live remux unconfirmed | Low | Test wait or product |
| B-003, B-099 | — | Verify what is claimed; live acceptance outstanding |

## Shared subsystems

| Cluster | Issues | Facts to start from | Rule |
| --- | --- | --- | --- |
| **A1 Database** | B2-008, B-081 | Deferred read-then-write transactions on WAL; one connection per thread; refresh mutex covers refreshes only; a Windows occurrence in the log | One implementer. Every writer is in scope of the **test**, not of the edit |
| **A2 Connectivity and watch state** | B2-016, B-003, B2-004, B-080 | Persisted availability shown at start; `changes()` does not observe `source`; `invalidate()` only at the pipeline's end; scans are the only download | After A1. B2-016 before B2-004 |
| **A3 Linux video** | B2-003, 005, 006, B-084, 099, 100, 104 | Two renderers; CI sees only the fallback | One implementer; both renderers on every check |
| **A4 libmpv audio** | B2-002 | Null fallback; no explicit options | Shares `playback/mpv` with B-104: serial |
| **A5 Android video** | B2-012, B-088, B-094 | Fixed-size buffers; rotation not read | Phone and Fire TV separate |
| **A6 Windows native** | B-061 | Skiko's own path | Never reproduce by disturbing the owner's displays |

## Investigation order

1. **Baseline:** full check at HEAD; Jellyfin throwaway server; VM and emulators start; record.
2. **A1 B2-008**, first: it can be a hidden cause of 2 and 3, and every later test runs on this layer. Then B-081.
3. **A2 B2-016 with B-003:** evidence, then cause, then fix.
4. **A2 B2-004, then B-080.**
5. **A3** verification walk of both renderers (B2-003, B-084, B-099), then B2-006, B2-005 with B-100, then B-104.
6. **A4 B2-002** in the VM (may run in parallel with 2 to 4: different environment, no shared files until a fix).
7. **A5 B2-012 with B-088**; B-094 when the Fire TV is reachable (reading and emulator work earlier).
8. **A6 B-061** research, in parallel from the start (reading only).

Parallel research is safe across clusters; **writing** is serial in A1→A2 and A3↔A4 where files meet.

## Methods

- **A1.** File-database stress harness in `library` tests: scan, metadata store, progress, stop, availability, settings, profile switch, download sync, at high contention; assert no exception, no duplicates, `PRAGMA integrity_check`, invariants (one version per path, orphan rules). Count transactions by first statement to list all read-then-write ones. Candidates to compare: immediate write transactions; one serialised writer; whole-transaction bounded retry on snapshot conflict; narrower transactions that read outside. Check nesting, UI-thread callers, notification timing, Android's driver, migration paths, `LibraryDowngradeTest`.
- **A2 start-up.** Timeline of: persisted state, first paint, probe start/end, catalog pages, state writes, `revision`, badge. Fake HTTP: delayed, refused, reset, 401, 500, wrong body; two addresses; virtual and real time. Compare with manual refresh line by line. Candidates: what UNAVAILABLE means before the first check; when Home is told; retry or backoff after a failed first attempt; what a slow catalog page should do to availability; isolation between sources in the loop. B-003's contract stays: no fail-over on an HTTP answer, recheck at most once a minute, sticky.
- **A2 progress.** Two `REFLUX_HOME`s, one server, server's user data read between steps; a ledger of five hops (recorded locally, sent, stored, scanned, resumed). Candidates only for the hop that fails. WATCH_STATE.md's rules are contracts: a server falling silent erases nothing, a weighed value never overwrites, positions never mark watched.
- **A3.** LINUX-PLAYBACK-ACCEPTANCE.md in full on whichever Linux is available; forced fallback runs; own-window captures; pixel checks for sharpness, corners and label visibility; for B-104 a fake `/sys/class/drm` tree, two GPUs of one vendor, none matching, no `/sys`.
- **A4.** Protocol in the register; compare with `mpv` alone before touching Reflux.
- **A5.** Generated media matrix; SurfaceFlinger bounds automated in an instrumented test where possible; `cropdetect` on the film.
- **A6.** The crash log's stack against Skiko's source at 0.150.1 and later; release notes; a harness that fails Direct3D in a throwaway window only on a machine not in use.

## Risks

| Risk | Guard |
| --- | --- |
| Serialising writes stalls the UI or deadlocks nested transactions | Measure UI-thread waits; nested-transaction tests; `SearchPerformanceTest` before and after |
| Retry duplicates side effects | Only whole, idempotent transactions; callbacks and caches after commit (`sourceOrderCache`, notifications) |
| B2-016's fix hides a real outage | Real-outage tests must still say "not connected", in bounded time |
| More polling drains devices or hammers servers | Bound and test request counts; no polling while nothing is wrong unless justified |
| Reading positions more often overwrites newer local progress | `WatchReconciler`'s tests unchanged and green; clock-skew cases |
| Privacy: new logs carry addresses, titles, tokens | `Redaction`; tests; reviewed diff |
| A renderer fix breaks the other renderer or Windows | Both paths and Windows window tests each time |
| A fix for the VM worsens real machines | Physical evidence, or no product change |
| A crash reproduction disturbs the owner | Owner's agreement, or upstream evidence only |
| Migration or downgrade safety | No schema change unless required; migration tests |

## Testing requirements

Unit and integration tests per fix; `library`, `sources:jellyfin`, `core`, `desktop:engine`, `playback:mpv`, `ui`, `desktop:app`, Android unit suites green; live Jellyfin tests run where the server is reachable and said to be skipped otherwise; stress results with counts; window tests (Linux Xvfb fallback, real desktop when available); emulator instrumented runs; matrix rows for every Group A issue.

## Acceptance matrix

| Issue | Must hold | Automated | Emulator / VM | Physical | Can stay pending |
| --- | --- | --- | --- | --- | --- |
| B2-008 | No conflict in the stress run; rollback; integrity | Required | Phone emulator, WSL2 | Windows stress; Fire TV regression | Fire TV |
| B2-016 | No false disconnected; recovers by itself; matches manual refresh | Required | Emulators against the test server | Windows live starts | Two real addresses (B-003, owner) |
| B2-004 | Both directions, films, episodes, profiles, interrupted, completed | Required (two homes) | Phone emulator with desktop | Two real devices | Real-device pair |
| B2-002 | Stable sound in the VM; separate report for physical | Engine tests | **VM required** | Laptop | Laptop |
| B2-003 | Sharp, one window, both renderers, transitions | Required | VM as VM | Ubuntu | CachyOS (retired), laptop |
| B2-005 | Corners, both renderers (B-100 fixed or accepted) | Required | VM | Ubuntu | Laptop |
| B2-006 | Labels above, all controls, both renderers | Required | VM | Ubuntu | Laptop |
| B2-012 | Correct bounds; windowboxing told apart | Required | Phone emulator | **Phone** | Phone and film |
| B-104 | Decodes on the drawing GPU | Node-choice tests | — | Ubuntu hybrid laptop | Laptop |
| B-061 | Cause known and a decision made | — | — | — | Decision (owner) |
| B-094, B-081, B-080 | Attributed, with evidence | Required | As available | Fire TV (B-094) | Fire TV |

## Phase exit gate

[PHASE-1-EXECUTION-SPEC.md](PHASE-1-EXECUTION-SPEC.md), section 15.
