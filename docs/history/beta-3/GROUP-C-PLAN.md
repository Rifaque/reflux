> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Group C plan: visual quality, performance, desktop integration and test reliability

Phase 3. The operational specification is [PHASE-3-EXECUTION-SPEC.md](PHASE-3-EXECUTION-SPEC.md). No solution is asserted here.

## Issues

| Issue | Priority | Kind of work expected |
| --- | --- | --- |
| B-106 `AppState` construction order | Medium | Fix at the source, with a regression test, first |
| B-044, B-107 clock-related intermittents | Low | Establish, then make deterministic |
| B-077 log race; B-074 timeouts; B-089 fonts | Low | Deterministic tests, no loosening |
| B-079 CI duration; B-105, B-097, B-098 | — | Verify; keep decisions |
| [B2-001](PERSONAL-BUG-REGISTER.md#b2-001) Windows taskbar name | Low | Confirm the source; fix; packaged check |
| [B2-007](PERSONAL-BUG-REGISTER.md#b2-007) Windows mini-player corners | Medium | Reproduce; fix; scales |
| [B2-010](PERSONAL-BUG-REGISTER.md#b2-010) Quick View speed (with B-082) | Medium | **Verify and measure** on devices |
| [B2-011](PERSONAL-BUG-REGISTER.md#b2-011) Linux branding (with B-083, B-102) | Low | **Verify**; fix only what fails |
| B-101 process left after close | Medium | Stress; accurate disposition |
| B-103 second launch | Low | The owner's decision (OD-2); document; implement only if decided |

## Shared subsystems

| Cluster | Files | Issues | Rule |
| --- | --- | --- | --- |
| **C1 Test reliability** | `AppState.kt` (initialisation only), `UiClock.kt`, UI test fixtures, `MpvEngineTest`, `SilentSourceTest`, `SourcesUiTest` | B-106, B-044, B-107, B-077, B-074, B-089 | B-106 first; production change limited to construction order |
| **C2 Windows visuals** | `SurfaceCorners.kt`, the Windows branch of `Main.kt` | B2-007 | Not the Linux branches; not B-056 |
| **C3 Identity and packaging** | `desktop/app/build.gradle.kts`, `LinuxDesktopEntry.kt`, `install-desktop-entry` | B2-001, B2-011, B-083, B-102 | Both OSes' archives rebuilt after a change |
| **C4 Process life** | `Main.kt` exit path, shutdown | B-101, B-103 (B-026 neighbour) | Decision before design for B-103 |
| **C5 Performance** | `QuickView.kt`, `Models.kt`, `Library.showOutline` | B2-010, B-082 | Measure before editing |

Group C does not change the Linux renderer, `playback/mpv` product code, focus or keyboard code.

## Investigation order

1. Baseline: three full local runs recorded; CI history since `95ad3e9` read for every intermittent.
2. **B-106** (its own entry has the cause and the proposed fix; Stage 2 still re-examines it against Phase 1's and 2's changes to `AppState`).
3. **B-044**, then **B-107** and **B-074** in its light; **B-077**; **B-089**. B-105/B-097/B-098 checked.
4. **B2-001**, **B2-007** (Windows).
5. **B2-011**, **B-101** (Linux VM; laptop when offered).
6. **B2-010** measurements on every reachable device.
7. **B-103**: by then OD-2 is answered or the item is recorded as awaiting it.
8. **B-079/CI:** timing after the reliability work; any sharding (S1) only if the owner asks.

## Methods

- **C1 B-106.** Keep the tracker's probe: many constructions on `Dispatchers.Default` under load, no uncaught exception; search for **every** `init`-launched coroutine touching a later member, not only the two known. Compare moving the block, an explicit start, and lazy safety; check desktop and Android construction sites and start-up timing (B-022).
- **C1 clocks.** Make `UiClock` drivable from the test clock; audit each wall-clock read in UI code; run the intermittents at least 50 times under CPU load before and after, both counts recorded; no product timing change.
- **C1 B-107.** Reproduce the **whole** window suite in one JVM as CI does, loaded; log the engine's state at line 118; only then decide between clock, engine readiness, and a real fault in silence detection (`SourceSilenceTest`, B-003's neighbours). "Harmless" needs evidence.
- **C1 B-077.** Snapshot under the list's lock; negative control that a leaked token still fails.
- **C1 B-074.** Use the state its wait reports; after Phase 1 the pipeline may differ: re-measure first.
- **C1 B-089.** Compare shipping or pinning a test font with declaring the environment; both tests must pass unchanged on Windows, Linux with and without CI's font file.
- **C2 B2-007.** Frame log of dock bounds, surface bounds, region and holder while scrolling, at 100, 125 and 150 % and across monitors; own-window capture; on-screen look with the owner.
- **C3 B2-001.** The three taskbar texts for: released Beta 2, a local archive, a development run; fresh folder each time; then candidates. Confirm `ProductName`, window title and the notification of two windows while playing.
- **C3 B2-011.** The register's walk, VM and physical apart; entry byte-equality test stays.
- **C4 B-101.** At least 50 two-instance launch-and-close cycles with stdout to files, with and without playback, `kill -QUIT` on a survivor; Windows equivalent for B-026's class. If none survives: Not Reproduced with the counts.
- **C5 B2-010.** Per device at least 10 cold and 10 warm, largest series available, library idle and scanning; medians and worst; compare with B-082's figures; profile only on failure.

## Risks

| Risk | Guard |
| --- | --- |
| A test made green by waiting longer or asserting less | Negative controls; diff review by the independent reviewer |
| `AppState` reordering changes start-up behaviour | Start-up tests from Phase 1; a start-up trace before and after |
| Clock change alters production | `UiClock`'s production path byte-identical in behaviour; tests only inject |
| Taskbar identity change breaks pins, grouping, or updates in place | Pinned and updated-in-place checks; no change to the application's data paths |
| Windows corner fix regresses monitors (B-002) or closing (B-056) | Both walked; B-056 not "fixed" in passing |
| Measurements on a warm, idle desktop misread as device results | Device named in every figure |
| Single-instance work adds risk late | Only with OD-2's yes; then cross-platform design, focus hand-over, second-launch tests |

## Testing requirements

Full suites on Windows and Linux (container and WSL2); window tests; repeated runs of each intermittent under load with counts; packaged archives built on both OSes and exercised; device timings; hosted CI green on **first attempts** for three pushes, or every failure attributed.

## Acceptance matrix

| Issue | Must hold | Automated | VM / emulator | Physical | Can stay pending |
| --- | --- | --- | --- | --- | --- |
| B-106 | No exception in the stress constructions; both instances and any others | Required | Hosted CI | — | — |
| B-044, B-107, B-077, B-074, B-089 | Cause known; stable under load; assertions intact | Required | Hosted CI, container | — | B-074/B-107 may end Not Reproduced with counts |
| B-079, B-105, B-097, B-098 | Still as recorded | Required | Hosted CI | B-097 live server | Live server |
| B2-001 | Taskbar says Reflux; title and identity agree | Resource check | — | Windows, packaged | — |
| B2-007 | No square or exposed backing while scrolling, any scale | Required | — | Windows | Second monitor |
| B2-010 | B-082's gain kept; device times within an accepted budget | Required | Emulator figures marked | Pad 7, Fire TV | Devices |
| B2-011 | Logo, grouping, customisations kept, fresh install | Required | Ubuntu VM | Ubuntu laptop | Laptop, CachyOS |
| B-101 | Disposition with counts | — | Ubuntu VM | Laptop | Laptop |
| B-103 | Documented decision; behaviour matches it | If implemented | VM | Windows, Linux | The decision |

## Phase exit gate

[PHASE-3-EXECUTION-SPEC.md](PHASE-3-EXECUTION-SPEC.md), section 15.
