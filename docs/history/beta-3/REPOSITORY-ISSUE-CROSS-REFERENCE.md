> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Repository issues mapped to the programme

Every tracker entry relevant to Beta 3, read at `95ad3e9` (2026-11-29): its status as the tracker has it, what exists, what is left, and which phase owns it. **The tracker ([BETA-BUG-TRACKER.md](../../BETA-BUG-TRACKER.md)) stays the authority for B- and F-statuses**; this file maps and does not replace it, and the IDs are unchanged. "Source" says whether the implementation was found in the code at `95ad3e9`; a Phase 0 reading, not a test run.

Evidence words: **A** automated, **CI** hosted CI, **E** emulator, **VM** VM or container, **P** physical. "Released" is always *no* for work after Beta 2.

## Group A: Phase 1

**After Phase 1 (2026-11-29).** The table is as read at `95ad3e9`. Since then: B-080 and B-100 Fixed, B-104 Fixed in source, B-081 Not Reproduced; B-061 has a decision paper; B-003, B-084, B-088, B-094, B-099 as they were, with notes; B-108 new. The tracker is the authority.

| ID | Tracker status | B2 | Source at `95ad3e9` | Tests | Evidence so far | Left for Beta 3 |
| --- | --- | --- | --- | --- | --- | --- |
| B-003 Several Jellyfin addresses | Fixed | B2-016 | Yes: `EndpointSelector`, `JellyfinApi.send/probe`, `alt=` (`b58d1c4`; released in Beta 2) | `EndpointSelectorTest`, `JellyfinEndpointsTest`, `JellyfinEndpointsLibraryTest` | A, CI | Live LAN plus Tailscale walk (owner); Sources' address list on a device; must survive B2-016 |
| B-061 Skia crash after Direct3D failure (Windows) | Investigating | — | No change; the path is Skiko's | None | One crash log (owner's build) | Reproduce safely (not on the owner's session); upstream state at Skiko 0.150.1; decide between upstream, renderer choice, accept. Crash: highest care |
| B-080 Live remux case unconfirmed | Open | (B2-004 neighbour) | Test only | `JellyfinExecutionLiveTest` | Failed once alone, passed after | Reproduce against a live server; fix the test's wait without loosening it, or find the product fault |
| B-081 `FirstRunTest` found the folder empty | Open | (B2-016, B2-008 neighbours) | No change | `FirstRunTest` | CI failure once; Ubuntu Finding 1 is a **different** cause of the same test failing (GTK look-and-feel on Xvfb) | Tell product (first scan before media is visible; does it recover as promised?) from harness |
| B-084 Linux player as one window | Fixed (owner's check pending) | B2-003, B2-005, B2-006 | Yes: integrated renderer and fallback | See B2-003 | A, CI (fallback only), P: CachyOS, Ubuntu | Owner's acceptance; sharpness; untested drivers stated; both renderers walked |
| B-088 Android small box | Blocked | B2-012 | No change | None specific | Code analysis | Reproduce with generated media; the owner's film and phone |
| B-094 Fire TV path playback intermittent | Open (unattributed) | — | No change | `TelevisionOnDeviceTest` | P: branch 3 of 6 failed, baseline 4 of 4 passed | Clean debug data, repeated runs of both builds, the player's error |
| B-099 OpenGL context replaced mid-playback | Fixed | B2-003 | Yes (`df7f80a`) | `IntegratedContextReplacementTest` (needs OpenGL; skips on CI) | P: CachyOS, Ubuntu; negative control | Regression check after any renderer change; NVIDIA, AMD unverified |
| B-100 Fallback mini-player square corners | Open | B2-005 | No change | None | P: measured square | Fix or the owner's acceptance as a fallback limitation |
| B-104 `vaapi-copy` on the wrong GPU | Open (cause established) | B2-003 | No `vaapi-device` in the code (searched) | None | P: Ubuntu measurement | Implement the node choice with a fake `/sys` unit test; perf walk on the owner's Ubuntu laptop (owner's machine) |

## Group B: Phase 2

| ID | Tracker status | B2 | Source at `95ad3e9` | Tests | Evidence so far | Left for Beta 3 |
| --- | --- | --- | --- | --- | --- | --- |
| B-007 Home See all | Fixed | B2-018 | Yes (`HomeScreen.RowSection`) | `HomeFocusTest.seeAllBelongsToItsRow`, `TelevisionTest` | A, CI | Controller walks (Windows, TV); regression guard |
| B-008 Returning Home stuck | Fixed | B2-018 | Yes (`Focus.kt`) | `HomeFocusTest`, `RailEntryTest` | A, CI; one failure under two JVMs (B-079) | Compare with B2-018 before any change |
| B-009 Focus outline over titles | Fixed | B2-017, B2-019 | Yes (`liftedBy`; posters only) | `CardLayoutTest` | A, CI | Looked at on Windows, Fire TV, TV |
| B-010 Suggestion chips | Fixed | — | Yes | `CardLayoutTest` | A, CI | Controller walk; regression guard |
| B-025 Whole-app controller support | Fixed | all Group B | Yes | `InteractionContractTest` and others | A, CI, part walked | The contract every Group B change must keep; physical walks |
| B-042 Focus and hover | Verified | B2-019 | Yes (`hoverShows`) | `CardLayoutTest.aRestingPointerNeverLifts…` | A, CI, P (owner) | Regression guard |
| B-085 Compact keyboard | Fixed (**not accepted by the owner**) | B2-013 | Yes (`d72862d`) | `KeyboardRendersTest` and suites | A, CI, renders, E look | The full redesign's acceptance |
| B-086 PIN pad | Fixed (**not accepted by the owner**) | B2-014 | Yes (`d72862d`) | `KeyboardRendersTest`, `InteractionContractTest` | A, CI, renders | Acceptance |
| B-090 Back after the dock's Stop | Fixed in source, from the dock | B2-018 neighbour | `662efc7` | `MiniPlayerTest`, `EmbeddedPlaybackTest` | Reproduced and measured on physical Windows (2026-12-01); the cause is the player's teardown | A person's try; B-113 |
| B-091 Start closes Quick View | Fixed | B2-009 | Yes (`AppState.kt`) | `QuickViewUiTest` | A, CI, E | Physical press |
| B-095 Emulator walks failing on baseline | Fixed (test) | — | No change | `PhaseThreeWalk…`, `PhaseTwoWalk…` | E: fails on both builds | Clean emulator data; the card filter; the tablet's Search node |
| B-096 Accessibility bounds with the keyboard up | Not Reproduced on emulators; Pad 7 pending | — | No change | None | P: Pad 7 measurement | TalkBack measurement, then a fix with its own test |

## Group C: Phase 3

| ID | Tracker status | B2 | Source at `95ad3e9` | Tests | Evidence so far | Left for Beta 3 |
| --- | --- | --- | --- | --- | --- | --- |
| B-044 Test clock against wall clock | Fixed; loaded runs pending | — | No change; `UiClock` is wall-clock | `AccessibilityTest`, `PointerTest` | Local failures under load | Drive `UiClock` from the test clock; prove under load; not harmless until shown |
| B-074 `SourcesUiTest` timeouts | Investigating (cause not found) | (B2-016 code path) | Diagnostics added to the wait | `SourcesUiTest` | Local once, CI | Read the state from a failure; re-check after Phase 1 changed availability |
| B-077 `MpvEngineTest` log race | Fixed (test) | — | Iteration without the list's lock (lines 162-165) | itself | CI four times | Snapshot under the lock, assertion unchanged |
| B-079 Linux CI duration | Fixed (75 min limit) | — | Yes; parallel JVMs reverted | — | CI; CI-PERFORMANCE-AUDIT.md | No parallel experiment before B-106, B-044, B-074 |
| B-082 Quick View speed | Fixed | B2-010 | Yes (`showOutline`) | `QuickViewModelTest`, `QuickViewUiTest` | A, CI, P (Linux) | Pad 7 and Fire TV timings |
| B-083 Linux window class and entry | Fixed | B2-011 | Yes | `LinuxDesktopEntryTest` | A, CI, P (CachyOS, part Ubuntu) | Ubuntu dock; placement decision |
| B-089 Font-dependent layout tests | Fixed in source; a Linux run pending | — | CI pins Liberation Sans; nothing in the tests | Two named tests | Pass on CI and Ubuntu with CI's font | Pin the test font everywhere, or document; not loosen |
| B-097 Film left the live server | Fixed | — | Yes (test) | `PlannedPlaybackWindowTest` | P (Windows, live) | Confirm still runs |
| B-101 Closed Reflux stayed running (Linux) | Open (not reproduced) | — | No change | None | 1 of 2 once; 8 of 8 exited on Ubuntu | Stress two-instance close with a dump; accurate disposition. Neighbour: B-026 (Windows, Not Reproduced) |
| B-102 Reflux keeps its Linux entry | Fixed | B2-011 | Yes (`LinuxDesktopEntry.kt`) | `LinuxDesktopEntryTest` (6) | A, CI, P | As B2-011 |
| B-103 Second launch opens a second Reflux | Fixed; Linux pending; M1, M2 open | — | No single-instance handling (searched) | None | Seen on Linux, two desktops | The owner decides; document; only then implement or accept |
| B-105 Folder-watch test race | Fixed (test) | — | Yes | `LocalFolderSourceTest` | CI green | Watch for recurrence; its product question (a file added before the watcher registers) is open |
| B-106 `AppState` construction order | Investigating (cause reproduced) | — | `init` at 237 still launches before `haptics` is initialised | `VisualSystemTest` (victim) | Reproduced on Windows | Fix at the source with a regression test, **before** any suite restructuring |
| B-107 `SilentSourceTest` intermittent | Open (not reproduced) | — | Line 118 asserts after virtual time with a real engine | itself | CI once; 20 of 20 locally | Understand against B-044; not dismissed |

**Phase 3's result (2026-12-02).** Every Group C entry above is dispositioned in [PHASE-3-CLOSEOUT-AND-REPOSITORY-HANDOVER.md](PHASE-3-CLOSEOUT-AND-REPOSITORY-HANDOVER.md), section B, with B-115 to B-120 found on the way.

## Entries recommended to watch (no scope change made)

Not in the owner's list; recorded because a phase will touch their ground. Each is regression-checked by the phase named, not reopened.

| ID | Status | Phase | Why |
| --- | --- | --- | --- |
| B-092 | Fixed (tests, and a one-frame production lag) | 1 | The fallback's surface placement; same files as B2-003/B2-005 |
| B-058, B-063 | Fixed | 1 | Linux Wayland cover; display scale (blur) |
| B-001 | Verified | 1 | Android surface attachment; same code as B2-012 |
| B-032, B-005 | Fixed | 1 | Badges and scan sign that B2-016 changes the truth of |
| B-033 | Verified | 1 | Watch, favourites and sources after removal |
| B-030, B-029 | Verified | 1 | Trickplay over the Jellyfin adapter |
| B-072, B-062, B-076, B-060 | Verified or Fixed | 2 | Earlier focus entries; a Group B change can undo them |
| B-087, B-023, B-051, B-054, B-064, B-065, F-P4 | Fixed | 2 | Keyboard behaviour B2-013 must keep |
| B-019, B-020, B-021, B-049 | Fixed | 2 | Backspace and PIN rules |
| B-013, B-015, B-053, B-068, B-073 | Fixed, Not Reproduced, Verified | 2 | Home, cards, mini-player entry |
| B-093 | Fixed (test) | 2 | Uncovered B-096 |
| B-002 | Fixed | 3 | Windows controls window and monitors, beside B2-007 |
| B-026 | Not Reproduced | 3 | Windows process left behind, beside B-101 |
| B-098 | Resolved by the owner | 3 | CI link check: keep the decision |
| Ubuntu Findings 1, 2, 3 | Recorded, no ID | 3 | `FirstRunTest` on GNOME Xvfb; a playback stuck in `LOADING` (unexplained); `PlayerChromeResizeTest` and even-pixel rounding |
| B-078, B-075, B-043, B-045 | Fixed | 4 | Release and test maintenance, already closed |

Entries not listed in this file (Fixed or Verified in Beta 2 and untouched by this programme, or excluded by MASTER-PLAN.md) are covered by Phase 4's regression audit, which walks the **whole** tracker.

## Same symptom, possibly different causes

| Symptom | Entries | Keep apart because |
| --- | --- | --- |
| "Not connected" on Home | B2-016, B-003, B-032, B-074, real outages | Stale screen, stale database, timeout, wrong address and a server truly away look the same |
| Progress missing on another device | B2-004, B2-008, B2-016 | Not sent, not stored by the server, not read, or overruled in reconciliation |
| Square or wrong mini-player corners | B2-005, B2-007, B-100 | Three drawing paths: Linux integrated, Linux fallback, Windows region |
| Focus does not enter a page | B2-018, B-008, B-072, B-062, B-076, B-090 | Start not offered, offer from a leaving page, disabled control, focus pulled back, lost Back |
| Labels or words displaced | B2-017, B2-019, B-009 | Scroll into view, card transform, ring overlap |
| SQLITE_BUSY | B2-008, the Beta 1 `DownloadsUiTest` failure | Snapshot conflict against a lock while opening a connection |
| `FirstRunTest` fails | B-081, Ubuntu Finding 1 | Empty first scan against GTK's chooser on Xvfb |
| Test fails after advancing time | B-044, B-107, B-074 | Known clock mix, suspected, and not that (pipeline) |
| Process remains after close | B-101, B-026, a second instance (B-103) | Linux stuck shutdown, Windows report, and simply two Refluxes |
| Black around the picture on Android | B2-012, B-001, a windowboxed file | Geometry, detached surface, the source itself |

## Dependencies between groups

| From | To | Handoff |
| --- | --- | --- |
| Phase 1, B2-016 | Phase 2, B2-018 | Which start-up states Home can now be in, and how each offers focus |
| Phase 1, B2-006 (`Controls.kt` label) | Phase 2 | The exact change, so it is kept |
| Phase 1, B2-008 | Phase 3, B2-010 and B-074 | Transaction behaviour and timings before and after |
| Phase 1, Linux renderer | Phase 3, B2-007, B2-011 | Files changed in `Main.kt`; what the Windows branch must keep |
| Phase 1, B-061 | Phase 3, B2-007 | Any renderer choice on Windows changes what B2-007 tests |
| Phase 1, `AppState` start-up | Phase 3, B-106 | Where start-up coroutines now begin |
| Phase 2, B-090 | Phase 1's player code | If the cause is in the player's teardown, Phase 2 reports it before editing (it was: said to the owner, then fixed under their mandate of 2026-12-01; tracker B-090) |
| Phases 1–3, packaging or identity | Phase 4 | What to check in the artifacts |

**Found since this table was made:** B-108 to B-114 (tracker). Statuses updated 2026-12-01; the other columns are Phase 0's.
