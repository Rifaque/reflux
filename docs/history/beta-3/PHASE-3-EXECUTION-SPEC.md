> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phase 3 execution specification: Group C

Visual quality, performance, desktop integration and test reliability. Executed only on the owner's Phase 3 prompt, after Phase 2's exit gate. Protocol: [CLAUDE-EXECUTION-PROTOCOL.md](CLAUDE-EXECUTION-PROTOCOL.md). Analysis and risks: [GROUP-C-PLAN.md](GROUP-C-PLAN.md). Facts: the [register](PERSONAL-BUG-REGISTER.md) and [tracker](../../BETA-BUG-TRACKER.md).

## 1. Exact scope

- **Personal:** B2-001, B2-007, B2-010, B2-011.
- **Tracker:** B-044, B-074, B-077, B-079, B-082, B-083, B-089, B-097, B-101, B-102, B-103, B-105, B-106, B-107.
- **Watched:** B-002, B-026, B-098, B-022, Ubuntu Findings 1 to 3.
- **Out:** the Linux renderer, `playback/mpv` product code, focus and keyboard code (Phases 1 and 2 own them); B-056; parallel test JVMs or suite sharding unless the owner asks, and never before B-106 is done; installers and signing (G-WIN).

## 2. Dependencies

- Entry: Phase 2's gate recorded as met; both handoff note sets read.
- B-106 first; B-044 before B-107 and B-074; B2-001 and B2-011 before Phase 4's artifact checks; B-103 waits for OD-2.
- B2-007 edits `Main.kt`'s Windows branch only, after reading Phase 1's changes; if B-061 changed the Windows renderer, re-read it first.

## 3. Investigation sequence

| Step | Issues | Output |
| --- | --- | --- |
| 1 | Baseline: three full runs, CI history | Intermittent table with counts |
| 2 | B-106 | All exposed members listed; failing probe; fix; probe as a regression test |
| 3 | B-044, then B-107, B-074 | Clock audit; loaded-run counts before and after; causes or counted non-reproductions |
| 4 | B-077, B-089; check B-105, B-097, B-098 | Fixes; confirmations |
| 5 | B2-001 | Which text comes from where, three builds; fix; packaged check |
| 6 | B2-007 | Frame log; reproduction; fix; scales |
| 7 | B2-011, B-083, B-102; B-101 | VM and physical walks; close-cycle counts |
| 8 | B2-010, B-082 | Device timings against B-082's figures |
| 9 | B-103 | Decision recorded; implementation only if decided |
| 10 | B-079 | CI timing record; recommendation |
| 11 | Regression and closure | Section 15 |

## 4. Required source inspection

`AppState.kt` (every `init`, property order, `start`), its construction in `desktop/app/Main.kt` and `MainActivity`; `UiClock.kt` and its readers; `Fixtures.kt`, `WindowHarness.kt`, the named tests; `MpvEngineTest.kt`; `SurfaceCorners.kt`, `VideoSurface.kt`, `Main.kt` (Windows), `DisplayWatcher.kt`; `desktop/app/build.gradle.kts` and `packaging/`; `LinuxDesktopEntry.kt`, `LinuxWindowClass.kt`; the exit path (`leave`, `finishPlayback`, `exitApplication`); `QuickView.kt`, `Models.kt`, `Library.showOutline`; `.github/workflows`, `tools/ci`, CI-PERFORMANCE-AUDIT.md; RELEASE.md "Desktop artifacts".

## 5. Reproduction requirements

| Issue | Minimum |
| --- | --- |
| B-106 | The 400-construction probe failing under load on unchanged code |
| B-044, B-107, B-074, B-077 | At least 50 loaded runs each on unchanged code, as CI runs them (whole suite in one JVM for B-107), failures counted; none is called harmless without the cause |
| B-089 | Both tests with and without CI's font file, two systems |
| B2-001 | The text in each taskbar element for released, archived and development builds |
| B2-007 | A frame where the backing is exposed, with scale and scroll position, or a counted non-reproduction at all three scales |
| B2-010 | Device figures; no device means pending |
| B2-011 | A look at the dock (VM as VM) |
| B-101 | 50 cycles, with and without playback |

## 6. Root-cause evidence

Protocol. For an intermittent test the cause is established when the failing condition can be produced on demand and the fix removes it on demand. For B2-001 the changed text must follow the changed source in a fresh folder. For B2-007 the surface that shows through must be named.

## 7. Solution comparison

At least: B-106 (move the block, explicit start, both); B-044 (test-driven clock, injected time source, test-side waiting on state); B-089 (pinned test font, shipped font, documented environment); B2-001 (shorter description, explicit application identity, both); B2-007 (holder painting, region timing, backing); B-103 (leave and document, focus the first, allow with a setting: the last conflicts with "no configuration for what should have a good default").

## 8. Implementation constraints

- Test changes keep or strengthen assertions; no longer patience, no skip, no retry-until-green, no `--continue` to hide order.
- `AppState` change limited to initialisation order; start-up behaviour identical on desktop and Android.
- `UiClock`'s production behaviour unchanged.
- Packaging identity: application ID, data paths, window class, update in place unchanged; no AppUserModelID change without checking pinned shortcuts and the jump list; not a signing or installer change.
- Windows corner work touches no Linux branch and no closing behaviour.
- No performance "improvement" without a failing measurement.
- CI workflow edits only where a scope issue needs one; actions stay pinned; permissions unchanged.

## 9. Regression tests

Construction probe; clock-driven versions of the intermittents; log-snapshot negative control; font independence; executable version-resource check (in the Windows packaging verification); corner frames where headless allows; `LinuxDesktopEntryTest`; `QuickViewModelTest`. Full suites on both systems.

## 10. Autonomous acceptance scenarios

[ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md), rows B2-001, 007, 010, 011; loaded-repeat tables for the tests; B-101's cycle table.

## 11. Platform-specific testing

| Platform | Required |
| --- | --- |
| Windows | Archive built, extracted fresh, started, pinned, updated in place; mini-player at three scales; full check; window tests |
| Linux | Archive in the VM and in clean containers; dock look; close cycles; Xvfb suite; laptop if offered |
| Android | Unit, lint, emulator smoke (shared code changed by B-106) |
| Pad 7, Fire TV | Quick View timing if attached |
| Hosted CI | Three pushes if approved, first attempts recorded |

## 12. Failure injection and edge cases

CPU saturation and one-core affinity for tests; slow disk; no font configuration; no desktop entry directory, read-only home, `%` and spaces in paths; second instance during start and during close; close during playback, loading, scan, download; engine hung at release (5 s patience); scale change and monitor move while docked; pinned shortcut to a moved folder; library change during Quick View's read.

## 13. Documentation

Register, tracker, VERIFICATION.md "Beta 3 Phase 3", CI-PERFORMANCE-AUDIT.md (measured changes), CLAUDE.md "Known intermittents" **proposed to the owner** if one is resolved, DECISIONS.md (clock, identity, B-103), RELEASE.md if artifacts change, CHANGELOG.md, PHASE-STATUS.md.

## 14. Commits, integration, handoffs

Protocol. B-106 alone in its commit. Handoff to Phase 4: artifact metadata to verify, device timings still pending, every intermittent's disposition, CI timings.

## 15. Exit gate

1. Every scope issue has Stages 1 and 2 written and a status its evidence supports.
2. B-106 fixed; probe green 10 repeats under load.
3. B-044, B-077, B-089 fixed with negative controls; B-107 and B-074 fixed, or Not Reproduced with at least 50 loaded whole-suite runs each and a diagnostic left in place. None dismissed.
4. B2-001 confirmed on a packaged build; B2-007 fixed, or Not Reproduced with the counts at three scales; B2-011 verified in the VM at least; B2-010 measured on reachable devices, the rest pending.
5. B-101 dispositioned with counts; B-103 decided by the owner, or open and listed for Phase 4.
6. Full local check green twice on Windows with every task executed, Linux suites green, Linux window suite green.
7. Hosted CI: first attempts on the phase's pushes green or each failure attributed; else pending push approval.
8. Documents consistent; link check green; tree clean.

## 16. Blockers

Protocol. Expected: Pad 7 and Fire TV; the laptop; the owner at the desktop for B2-007; OD-2.

## 17. Final report

Protocol's report, plus the intermittents table (before and after, counts), taskbar table, corner evidence, timings per device, CI history. Then stop: Phase 4 needs its own prompt.
