> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phase 1 execution specification: Group A

Reliability, connectivity, playback and data integrity. Executed only on the owner's Phase 1 prompt (given 2026-11-29, for the whole of this scope; results in [PHASE-STATUS.md](PHASE-STATUS.md)). Protocol: [CLAUDE-EXECUTION-PROTOCOL.md](CLAUDE-EXECUTION-PROTOCOL.md). Analysis, methods, risks: [GROUP-A-PLAN.md](GROUP-A-PLAN.md). Facts per issue: the [register](PERSONAL-BUG-REGISTER.md) and [tracker](../../BETA-BUG-TRACKER.md).

## 1. Exact scope

- **Personal:** B2-002, B2-003, B2-004, B2-005, B2-006, B2-008, B2-012, B2-016.
- **Tracker:** B-003, B-061, B-080, B-081, B-084, B-088, B-094, B-099, B-100, B-104.
- **Watched, not reopened:** B-092, B-058, B-063, B-001, B-032, B-005, B-033, B-029, B-030.
- **Out:** every Group B and C issue; B-056; F-003; features; CI restructuring; Compose, Skiko, SQLDelight, Media3 or libmpv upgrades (a needed one is a decision to bring to the owner).

## 2. Dependencies

- Entry: PHASE-STATUS.md shows Phase 0 complete and the owner's Phase 1 prompt given; the testing freeze lifted for this scope (decision OD-1).
- Order constraints: B2-008 before B2-016 before B2-004; B-003's contract read before B2-016; one implementer for the Linux renderer (B2-003, 005, 006, B-084, 099, 100, 104); B2-002's and B-104's edits to `playback/mpv` serial.
- Handoffs out: section 14.

## 3. Investigation sequence

| Step | Issues | Output before the next step that depends on it |
| --- | --- | --- |
| 1 | Baseline | Full check at HEAD with counts; environments available; scratch data ready |
| 2 | B2-008 | Failing stress test; list of read-then-write transactions and concurrent writers; proven cause |
| 3 | B2-008 fix and acceptance; B-081 | Stress green, negative control, timings; B-081 attributed |
| 4 | B2-016 with B-003 | Start-up timeline; failing test; proven cause; fix; acceptance |
| 5 | B2-004, then B-080 | Five-hop ledger in both directions; proven hop; fix or environment finding |
| 6 | B2-003, B-084, B-099 | Both renderers walked; sharpness measured; what remains, if anything |
| 7 | B2-006; B2-005 with B-100; then B-104 | Reproductions per renderer; fixes; acceptance |
| 8 | B2-002 | VM reproduction, or a counted failure to reproduce; product or environment |
| 9 | B2-012 with B-088; B-094 | Media matrix; device runs |
| 10 | B-061 | Evidence and a decision paper |
| 11 | Regression and closure | Section 15 |

Steps 6, 8, 9, 10 may be **researched** in parallel with 2 to 5.

## 4. Required source inspection

Before changing anything in a cluster, read completely and note callers, platform branches and history:

- **Database:** `LibraryDatabase.kt`, `AndroidEnvironment.kt` (driver), `Library.kt` (transactions, `scan`, `scanFiles`, `scanCatalog`, `reidentifyFromListing`, watch state), `LibraryPipeline.kt`, `MetadataSync.kt`, `LibraryMetadata.kt`, `PlanApplier.kt`, `Unification.kt`, `Profiles.kt`, `Inclusion.kt`, `Downloads.kt`, `Offline.kt`, `SourceConnections.kt`, `Collections.kt`, `Library.sq` and migrations; SQLDelight's JDBC driver transaction and connection handling at the version in use.
- **Connectivity:** `EndpointSelector.kt`, `JellyfinApi.kt`, `JellyfinSource.kt`, `JellyfinPlayback.kt`, `JellyfinConnector`, `HttpFetcher.kt`, `JdkHttpFetcher.kt`, `AndroidFetcher`, `AppState.start/refresh/checkSource/checkAvailability/libraryState`, `Sources.kt`, `Models.kt` (`offline`), `Problems.kt`, `HomeScreen.EmptyLibrary`, `SourceLibraryScreen.kt`; the other adapters' `availability()`.
- **Watch state:** `core/watch/*`, `WatchSync.kt`, `Playback.kt`, `PlaybackController.kt`, `PlaybackSession.kt`, `WatchNext.kt`, WATCH_STATE.md.
- **Linux video:** `LinuxGlVideo.kt`, `SkikoGl.kt`, `MpvGlRender.kt`, `GlibcTrim.kt`, `LinuxVideoShape.kt`, `VideoSurface.kt`, `VideoCutouts.kt`, `Main.kt`, `DesktopPlatform.kt`, `LinuxDisplayScale.kt`, `MiniPlayer.kt`, `PlayerOverlay.kt`, `HoverLabel` in `Controls.kt`; CACHY-002 and CACHY-011.
- **Audio:** `MpvPlayer.kt` (options, `reportAudioOutput`), `DesktopCapabilities.kt`, `ObservedCapabilities`.
- **Android:** `MainActivity.VideoLayer`, `Media3Player.kt`, `PictureInPicture.kt`, `rememberVideoPlacement`, `TelevisionOnDeviceTest`.

## 5. Reproduction requirements

| Issue | Minimum |
| --- | --- |
| B2-008 | A test on a **file** database that throws `SQLITE_BUSY_SNAPSHOT` on unchanged code, from the app's own paths; rate recorded; also that the failure leaves a consistent library |
| B2-016 | A deterministic test of a false "not connected" at start on unchanged code, **and** at least 10 cold plus 10 warm starts of a build against a reachable live or throwaway server with the timeline captured |
| B2-004 | The two-home ledger in both directions, film and episode, B running and B starting; server's stored value read each time |
| B2-002 | 10 plays in the VM with sink level measured, `mpv` alone beside it |
| B2-003, 005, 006 | Both renderers, own-window captures; an issue not seen is recorded with environment and counts |
| B2-012 | The media matrix in sequence on the emulator; then phone and film if available |
| B-104 | On the hybrid laptop if offered; otherwise the recorded reproduction stands and the test uses a fake `/sys` |
| B-061 | Never on the owner's displays in use; upstream evidence is acceptable |
| B-094, B-081, B-080 | Repeated runs, both outcomes counted, on this build and on Beta 2 where it can be built |

## 6. Root-cause evidence

Protocol, Stage 1. Per issue specifically: **B2-008** the two overlapping transactions named, with the statement where the snapshot went stale; **B2-016** which of database state, notification, network and loop is wrong, shown by the timeline, and why manual refresh differs; **B2-004** the hop; **B2-002** the layer (host, VM device, server, AO, channel change, application), shown by substitution; **B2-003/005/006** the drawing path; **B2-012** source bars or wrong bounds, shown by numbers; **B-061** the Skiko code path and version.

## 7. Solution comparison

At least the candidates named in GROUP-A-PLAN.md, "Methods", with a written table (correctness, UI latency, platforms, complexity, data safety, regression, reversibility), reviewed by the independent reviewer for B2-008, B2-016, B2-004 and any renderer change. For B2-002 "no product change; documented VM configuration" is a legitimate outcome if the layer is shown to be outside Reflux. For B2-012 a zoom-to-fill control would be a **feature** and needs the owner.

## 8. Implementation constraints

- Media Core stays source-agnostic; nothing Jellyfin-specific in `library` or `ui`.
- B-003's rules unchanged unless the owner agrees. No unbounded retry; no fixed sleeps in product code.
- WATCH_STATE.md's rules unchanged: canonical local state, weighed values, no erasure by silence, positions never complete a work, profile isolation.
- No schema change unless the cause demands one; then a forward migration with tests, and the Beta 2 to Beta 3 upgrade stays safe.
- No write on the UI thread that can wait on another writer for noticeable time (measure).
- Both Linux renderers keep working; the fallback stays honest in the log.
- Media files are never written.
- Logs: redacted, bounded, no titles, addresses or tokens beyond today's policy (PRIVACY.md).
- `Controls.kt` only for the label (B2-006); no focus or card code.

## 9. Regression tests

New, each failing before: snapshot stress (`library`), rollback and idempotence; start-up availability (state, screen, recovery, multiple sources, dead address); two-home progress against a fake and a throwaway server; tooltip reporting; fallback corners (if fixed); render-node choice; Android surface size sequence. Suites in GROUP-A-PLAN.md, "Testing requirements". Performance: `SearchPerformanceTest`, scan time on the fixture, start-up trace, before and after.

## 10. Autonomous acceptance scenarios

[ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md), "Scenarios each issue must pass", rows B2-002 to B2-006, B2-008, B2-012, B2-016, with counts. Run by agents that did not write the fix where agents are allowed.

## 11. Platform-specific testing

| Platform | Required in this phase |
| --- | --- |
| Windows | Full check; window tests (desktop free); start-ups; stress; playback smoke |
| Linux | Container or WSL2 unit and Xvfb window suite (fallback); VM GNOME walk; physical laptop if offered |
| Android | Unit, lint, platform API, release build; emulators; phone, tablet, Fire TV if attached |
| Servers | Throwaway Jellyfin always; live Jellyfin if reachable; Plex, SMB, WebDAV regression through their tests |

## 12. Failure injection and edge cases

Process kill during scan, metadata, stop report; server slow, refusing, resetting, 401, 500, malformed, half-page; network change during playback and start; two addresses in every up/down combination; several sources with one dead; disk full and read-only database; clock skew of hours between device and server; profile switch mid-scan; source removed mid-scan; audio device removed; OpenGL context replaced; surface recreated; film after film of other shapes; library from Beta 2 opened.

## 13. Documentation

Work records and statuses (register, tracker); VERIFICATION.md section "Beta 3 Phase 1"; DECISIONS.md for transaction policy, start-up availability, progress reading, or renderer changes; ARCHITECTURE.md, WATCH_STATE.md, PLAYBACK.md if behaviour changed; CHANGELOG.md; BETA.md known issues if testers can meet them; PHASE-STATUS.md.

## 14. Commits, integration, handoffs

Protocol. Each cluster is integrated and its suites green before the next cluster that depends on it. **Handoff notes** appended to PHASE-STATUS.md: Home's start-up states (to B2-018); `AppState` start-up (to B-106); `Main.kt` and renderer changes (to B2-007, B2-011); transaction behaviour and timings (to B2-010, B-074); `Controls.kt` change (Phase 2); `MainActivity` changes (B-096).

## 15. Exit gate

All must hold, each with its evidence link:

1. Every scope issue has Stages 1 and 2 written and a status its evidence supports.
2. B2-008, B2-016, B2-004: cause proven and fixed with negative controls, or (B2-004 only) shown to be outside Reflux and accepted by the owner. Automated, Windows and emulator acceptance done.
3. B2-002: VM acceptance done, or the layer outside Reflux proven and documented. VM and physical reported apart.
4. B2-003, B2-005, B2-006: both renderers tested on at least one Linux desktop session (VM marked as VM); no open defect on the integrated path; B-100 fixed or accepted by the owner.
5. B2-012: emulator matrix done; physical phone done or **pending** on the named inputs.
6. B-104 implemented with tests (physical may be pending); B-061 decided by the owner or a decision paper delivered; B-094, B-081, B-080 attributed or Not Reproduced with counts.
7. No regression in the watched entries; full local check green; Linux window suite green; every intermittent seen is recorded.
8. Hosted CI green on the phase's final commit, if the owner approved the push; otherwise "pending push approval".
9. Documents consistent; link check green; working tree clean; commits contain only intended changes.

**Pending physical rows do not block the gate if each is listed with what unblocks it and the owner accepts carrying it to Phase 4.** An unproven cause, a failing automated test or a missing negative control does block it.

## 16. Blockers

Protocol, "Blockers". Expected here: devices not attached; the owner's film; the laptop; two live addresses; the VM's sign-in (the owner's). None stops the other work.

## 17. Final report

Protocol, "The phase report", plus: the stress numbers before and after; the start-up timeline before and after; the progress ledger; the renderer table per environment; the handoff notes; the decisions needed. Then stop: Phase 2 needs its own prompt.
