> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phase 2 closeout and repository handover (2026-12-01)

A record for the owner. It plans, ranks and starts nothing. Results with their commands and environments: [VERIFICATION.md](../../verification/VERIFICATION.md), "Beta 3 Phase 2". Words used: **unit/harness** (no real window), **emulator**, **VM**, **hosted**, **physical** and **owner accepted** are different things and none stands for another.

## A. Executive summary

| | |
| --- | --- |
| **Phase 2 verdict** | **COMPLETE** (2026-12-01). It was INCOMPLETE at `59b8ba5`; the rows that were missing are met. The owner's acceptance and physical rows are pending, which the gate allows |
| What closed it | OD-3 decided (the owner); B-110 fixed (`e418408`); the Windows window suite in full, which found B-090, fixed (`662efc7`); the VM session walk; the container suite; emulators, full check and focus again on `662efc7`. The gate row by row: [PHASE-STATUS.md](PHASE-STATUS.md) |
| Final reviewed SHA | `662efc7` (the seventh reading read `e418408`; its follow-up read this change before its commit, a comment apart). The commits after it change documents only, and were not reviewed |
| Pushed SHA | See section B |
| Working tree | Clean after this report's commit |
| Hosted CI | Run 46588997085 on `662efc7`: every job green, attempt 2 (attempt 1: the website job alone, github.com's 503); 618 of 618 UI tests executed, none from the cache |
| Full check | `662efc7`, Windows 11, fresh (160 of 160 tasks): **1,799 tests, 0 failed, 41 skipped** |
| Focus repeats | `662efc7`: 63 of 63, **five times** |
| Independent review | Seven readings. The seventh: nothing Critical, High or new Medium; Phase 2's product code and B-090's fix accepted. Done by separate agents, not people |
| Outstanding from the owner | Section J |
| **Has Phase 3 started?** | **The owner's form asks for "NO"; it would be untrue without this.** Under this closeout: **NO** Phase 3 work was begun, planned or done. Before it, on the owner's earlier words of 2026-11-30, some Phase 3 (Group C) source work **was** done and pushed (section B, marked P3). It is left as it is, not reverted, and not continued |

## B. Repository and Git state

| | |
| --- | --- |
| Branch | `beta-3`; the last commit that changes code is `662efc7`. This report cannot hold its own commit's SHA: `git log -1 -- docs/release/beta-3-execution/PHASE-2-CLOSEOUT-AND-REPOSITORY-HANDOVER.md`; the final message to the owner says it, and whether the two are equal |
| Other branches | `main` = `origin/main` = `0420a79`, **unchanged**. No others. No stash; one registered worktree |
| Tags | `v0.9.0-alpha.2`, `v0.9.0-beta.1`, `v0.9.0-beta.2`: not moved, none made |
| Force-pushes, rewrites, releases, artifacts published | None |
| AI attribution | None: no trailer in any commit since `95ad3e9`; every author is the owner's identity |
| Generated things to clean later (all ignored by Git, none removed) | `build/` folders; `desktop/app/build/release/reflux-0.9.0-beta.2-windows-x64.zip`, **rebuilt locally on 2026-11-30 from Beta 3's source: not Beta 2, not to be shared as it**; the session's scratch folder in `%TEMP%` (logs, an unregistered worktree folder `wt`, `fresh-*`); the debug build (`dev.rsxdevelops.reflux.debug`) on the Nothing Phone (2a) |

**Commits since Phase 1's end (`72bc3dd`).** P2: Phase 2. P3: Group C, outside Phase 2. CI: the test programme.

| SHA | Kind | Purpose |
| --- | --- | --- |
| `ec1d391` | P2 | F-006: rumble off until turned on |
| `b57c0fc` | P2 | B2-017, B2-018, B2-019 |
| `3ff8f6c` | P2 | B2-013, B2-014: the keyboard and PIN pad |
| `150baad` | P2 | F-007: menu sounds |
| `14da951` | P2 | F-008: motion between pages |
| `8e60318`, `6b3629b`, `107f18b` | P2 | What the reviews' readings one to three found |
| `f83521d`, `eedbcca`, `91c99bc`, `6363c95` | P2 documents | Records |
| `11ea7c6` | P2 | The Home matrix test on slow machines |
| `8266ee9` | P2 | F-008: a poster's way; pages that leave |
| `35eadf1`, `178371b` | CI | OD-20: the UI tests in four shards; its record |
| `34fed0c`, `ab9ae92`, `0bef988` | CI | OD-21: the link check; the last check's own test; records |
| `e0c1e6a` | P3 | B-106 (an earlier prompt of the owner's) |
| `528a79d` | P2 | B2-017 on a television; device walks; B-090's test |
| `657be38` | P3 | B-044: the player's controls on one clock |
| `9de2e6a` | P2/CI | The review's corrections to tests |
| `77a66bf`, `bdebfdd`, `ea43557`, `6311747` | P3 | B-077; B-089; B2-001; B-107's diagnostic |
| `9367949` | P2 | Group B's walks ask what the review found they did not |
| `154747d`, `fb70d43`, `0b05e34`, `2b5e48a`, `0dc6452`, `efd152a` | Documents | Records of both |
| `59b8ba5` | P2 documents | The first closeout (INCOMPLETE) |
| `e418408` | P2 (test) | B-110: `FirstRunTest` |
| `662efc7` | P2 | B-090: the surface of a playback ended in the dock |
| `a41121a`, `af95fac`, `0ea72e5` | P3 | B-103 (OD-2); B2-010's timing test; B2-007 |

**A note on scope:** the closeout prompt lists B2-007, B2-001, B-103 and B-101 among Phase 2's issues. The plan assigns all four to Group C (Phase 3). They are reported below under that name.

## C. Phase 2 completion ledger

No issue is closed. "Emulator" is `Reflux_TV`, `Reflux_Tablet`, `Reflux_Tablet7` on `efd152a`, clean data, 2026-12-01, unless said. "Awaiting" is the owner's acceptance.

| Issue | Problem | Implementation | Tests and evidence | Limits | Disposition |
| --- | --- | --- | --- | --- | --- |
| B2-009 | Start toggles the sidebar | Before this phase; nothing changed but its motion and sound | `SidebarCollapseTest`, `QuickViewUiTest`; emulator Start walk passes | OD-3 decided (rails and televisions open Sources); no press by a person | Fixed in source, awaiting |
| B2-013 | Xbox-style keyboard | `3ff8f6c`, `8e60318` | `TypingWalkTest`, renders; emulator text walk passes | OD-4 unanswered; no controller or remote in a hand | Fixed in source, awaiting |
| B2-014 | Compact PIN pad | The same | `TypingWalkTest.aPinByEachInput`; emulator PIN walk passes | The pad stands over its field and the foot of the name: the owner's eye | Fixed in source, awaiting |
| B2-015 | Touchpad momentum | **None** | The toolkit read only | No recording of a touchpad | Open: no change without a physical recording (decision recorded) |
| B2-017 | Cards' labels cut off | `b57c0fc`, `8e60318`, `528a79d` | Harness 126 of 267 cut before, 0 of 298 after; emulator 129 of 129 whole | Physical pending; a wide card's lift and ring are not counted (P8) | Fixed in source, awaiting |
| B2-018 | Home not entered from the sidebar | `b57c0fc`, `8e60318`, `6b3629b`, `107f18b` | 100 of 100, every matrix cell, controls fail; emulator 60 of 60 | Physical pending; L9 | Fixed in source, awaiting |
| B2-019 | Thumbnail and words apart | `b57c0fc` | `CardFocusTest` frame by frame; emulator pictures looked at by the implementer | Physical pending | Fixed in source, awaiting |
| F-006 | Rumble off by default | `ec1d391` | Unit tests, both ways | No controller in hand; an "on" from before is lost, intended (L10) | Implemented, awaiting |
| F-007 | Menu sounds | `150baad` | `MenuSoundsTest` | **Nobody has listened**; L8 | Implemented, awaiting |
| F-008 | Motion between pages | `14da951`, `8266ee9`; 30 routes audited, 16 changed | `PageMotionTest`; [MOTION.md](../../product/MOTION.md) | **Nobody has judged it by eye** | Implemented, awaiting |
| B-085, B-086 | Keyboard, PIN pad | As B2-013, B2-014 | The same | The same | Fixed, awaiting; release placement the owner's |
| B-091 | Start closes Quick View | Before this phase | `QuickViewUiTest`; an emulator press on 2026-11-24 | Not pressed on a physical device | Fixed (automated) |
| B-042 | Focus and hover | Before this phase | Verified physically 2026-11-20; `CardFocusTest` again | — | Verified |
| B-007 to B-010, B-025 | Focus and controller contracts | Regression checked | Focus suites ×5; emulator walks | No new physical walk | As they were; no regression found |
| B-090 | Back after the dock's Stop | `662efc7` | Reproduced on physical Windows 11; cause proven (the surface over the page, 15 of 19 rounds); a test that fails before; after: 0 clicks lost of 358, over Back in 0 of 90; Linux fallbacks 0 of 112; VM integrated 0 of 61 | No person has tried it; a full player's end is B-113. Earlier: Not Reproduced (WSL 30 of 30, VM 4 of 4 valid) | Fixed in source (from the dock), awaiting |
| B-095 | Emulator walks | The walks corrected | Walked again on four emulators: pass | Asks less than before on a short tablet; a question for B-037 | Fixed (test) |
| B-096 | Accessibility places | None | Emulator: no fault with TalkBack | **Pad 7, where it was seen, not run** | Not Reproduced on emulators |

**Group C (Phase 3) work done on the owner's earlier words, not part of Phase 2:**

| Issue | State | Evidence | Limits |
| --- | --- | --- | --- |
| B2-007 | Fixed in source | Physical Windows 125% and 150%: corners 60 off before, 0 of 224 after; four window classes pass | The dock is now solid on Windows: the owner's look. **100% not measured** |
| B2-001 | Fixed in source | Packaged, physical Windows: "Reflux - 1 running window" from a fresh folder | Windows keeps the old name for paths it knows; jump list and pin not looked at; development run unchanged |
| B-103 | Fixed; review M1, M2 open | Physical Windows 10 of 10, twice; VM GNOME, minimised 10 of 10; `SingleInstanceTest` 11 | Physical Linux; behind a Wayland window it only asks for attention |
| B-101 | Open, not reproduced | Physical Windows 50 of 50 and 20 of 20 closes, VM 8 of 8, no playback | Linux with playback, where it was seen: not run |
| B2-010 | Measured | Physical Pad 7: cold median 192 ms (10), warm 117 ms (100) | Fire TV |
| B-044, B-077, B-089, B-106 | Fixed in source (B-089: a Linux run pending; B-044: loaded runs pending) | Unit, hosted CI | As said |
| B-107 | Open; a diagnostic added | — | — |

## D. New bugs discovered in Phase 2

| ID | Title and subsystem | Severity | Reproduction, expected, actual, rate | Suspected cause (**unconfirmed**) | Defect type | Release block? | Where it belongs |
| --- | --- | --- | --- | --- | --- | --- | --- |
| **B-110** | `FirstRunTest` depended on whether the build carries a metadata provider's identifier (desktop window tests) | Low | Before: every run on this PC | **Proven** by runs with and without it | Test | No | **Fixed** (`e418408`): Windows, hosted Linux, VM |
| **B-090** (known before) | Above | Medium | Above | **Proven** | Product, older than Phase 2 | No | **Fixed in source** (`662efc7`) |
| B-111 | Very large text with a controller: keyboard words cut | Low | Read, not run | — | Product, Phase 2's | No | Phase 3 candidate |
| B-112 | Keys in the toolkit's folder chooser are Reflux's shortcuts too (Linux fallback) | Low | Seen once, VM | The dispatcher hears every window (read) | Product, older | No | Phase 3 candidate |
| B-113 | A full player's surface over the page at its end | Low | Read, not run | As B-090 | Product, older | No | Phase 3 candidate |
| B-114 | Two window tests need more than 1280 × 800 | Low | VM, twice each | The display | Test | No | Investigate |
| N2 to N6 | The seventh reading's Lows ([answers](PHASE-2-REVIEW-DISPOSITION.md)) | Low | Read | — | Both | No | Investigate |
| B-109 | Quick View opened by mouse, nothing focused: a controller's first move goes behind it (focus) | Medium, provisional | Found by reading; **not run** | No focus group in the panel | Product; older than Phase 2 | The owner's | Investigate |
| B-103 M1 | A frozen Reflux still answers; every launch ends silently (desktop) | Medium | Read, not run | Answered from a thread of its own | Product, in Phase 3's change | The owner's | Phase 3 candidate |
| B-103 M2 | Coming forward may take the typing focus (desktop) | Medium | Read, not run | `window.requestFocus()` | Product, the same | The owner's | Phase 3 candidate |
| L1 | The lock is held while the "newer library" message shows: a second launch ends and nothing comes forward (B-103) | Low | Read, not run | — | Product, P3 | No | Investigate |
| L2 | `leaving()` is never undone: if ending a playback throws, later launches wait 10 s and open a second Reflux (B-103) | Low | Read, not run | — | Product, P3 | No | Investigate |
| L3 | A local client sending bytes slowly holds the answer about 32 s, past the 10 s patience (B-103) | Low | Read, not run | — | Product, P3 | No | Investigate |
| L4 | Two login sessions of one account, or a library on a share locked elsewhere: the first ends with nothing to see, the second waits 10 s at each launch (B-103) | Low | Read, not run | — | Product, P3 | No | Investigate |
| L5 | `SingleInstanceTest`: one assertion cannot fail; "twelve at once" is one JVM (B-103) | Low | Read | — | Test, P3 | No | Investigate |
| L6 | The Windows dock still blurs what is behind an opaque tint: wasted drawing (B2-007) | Low | Read | — | Product, P3 | No | Investigate |
| L7 | `QuickViewTimingOnDeviceTest` leaves online metadata off in its library (B2-010) | Low | Read | — | Test, P3 | No | Investigate |
| L8 | `AndroidSounds`' executor is never shut down (F-007) | Low | Read: one thread for each Activity made again | — | Product (leak) | No | Phase 3 candidate |
| L9 | A television's focus waits are still 30 frames (`RefluxApp.kt`, about 518 to 545) | Low | Read: shorter at higher display rates; the reviewer found no failing path | As B2-018 | Product | No | Phase 3 candidate |
| — | Empty-state actions under the system keyboard on a 600 dp tablet (Search) | Question | `Reflux_Tablet7`, every time | — | Whether B-037 allows it | The owner's | Owner |
| — | The PIN pad covers its field and the foot of the name | Question | Emulators | — | Design | The owner's eye | Owner |

**Not Reflux (environment):** the Android emulator's own crash, six times in SwiftShader's generated code (2026-11-30) and once in `nvoglv64.dll` (2026-12-01); the Ubuntu VM's freezes (soft lockups up to 477 s, 2026-12-01: 26 runs void); the live Jellyfin server away for some minutes; Maven Central's 429 and github.com's 503 on hosted runs; the hosted Windows check taking 40 to 56 minutes and shard 3 once 36 (limit 75). **Not known:** who or what moved the pointer on the Windows PC during the window tests.

**Skipped tests (41 in the full check):** window, Hyprland and physical-Linux tests (asked for separately or Linux only), controllers (a person must press), live Plex and SMB, two-account and media-matrix live tests (no server), performance and locale cases (opt-in). None was added to hide a failure. **No `TODO`, `FIXME`, `@Ignore` or `@Disabled` was added in Phase 2.** Compiler warnings: unnecessary `!!` and safe calls in tests, the deprecated `runDesktopComposeUiTest`, one shadowed extension; Gradle reports deprecations. **Platform exceptions:** the Windows dock is opaque (`Platform.flatDock`); `bdebfdd` gives the UI tests a fixed font on Linux only.

## E. Existing open issue inventory

Everything not finished, from the tracker and register. "P3?" is only whether the plan puts it in Group C or it is of that kind.

| ID | Title | Severity | Status | Platform | Why open, what it needs | P3? |
| --- | --- | --- | --- | --- | --- | --- |
| B2-002 | VM playback sound | High | Not Reproduced (12 playbacks) | Ubuntu VM | The owner's VM and film | No |
| B2-003 | Blurry, detached controls | High | In source | CachyOS, Linux | Machine retired (OD-5); laptop | No |
| B2-004 | Progress across devices | High | Fixed in source | All | Two physical devices, live server | No |
| B2-005, 006 | Linux corners, tooltips | Medium, Low | Fixed in source | Linux | Physical Linux | No |
| B2-008 | SQLite conflicts | High | Fixed in source | All | Physical Fire TV, Linux | No |
| B2-009 | Start and the sidebar | Medium | In source, awaiting | Controllers | A press | No |
| B2-010 | Quick View's time | Medium | Measured on Pad 7 | Fire TV | Fire TV | Yes |
| B2-011 | Linux dock icon | Low | In source | Ubuntu | A look | Yes |
| B2-012 / B-088 | Small box, black bars | Medium | Blocked | Phone | The film and steps (OD-6) | No |
| B2-013, 014 | Keyboard, PIN | High, Medium | Awaiting | All | Acceptance, OD-4 | No |
| B2-015 | Touchpad momentum | Medium | Investigating | Desktop | A recording | No |
| B2-016 | Falsely disconnected | High | Fixed in source | All | Physical, live; B-003 | No |
| B2-017, 018, 019 | Focus | Medium | Awaiting | TV, tablet, desktop | Physical | No |
| B2-001, 007 | Taskbar name; dock corners | Low, Medium | Fixed in source | Windows | The owner's look; 100% | Yes |
| B-003 | Two Jellyfin addresses | Medium | Fixed; live check pending | All | Two real addresses (OD-9) | No |
| B-006 | Metadata and search latency | Low to Medium | Investigating (local part fixed) | Phone, Windows | Evidence | Maybe |
| B-015 | Poster alignment | Low | Not Reproduced | Windows | A recurrence | No |
| B-022 | Windows start-up | Low to Medium | Investigating | Windows | A justified change | Maybe |
| B-026 | Process after close | Medium | Not Reproduced | Windows | A recurrence | No |
| B-027, B-038, B-040 | Libraries, sorting, Home | — | Not Started (V1.1) | All | The owner | No |
| B-031, B-063 | Linux locale; scaling | High | Fixed (VM, containers) | Linux | Physical Linux | No |
| B-044 | Two clocks | Low | Fixed; loaded runs pending | Tests | Load | Yes |
| B-056 | Blank on closing the dock | Medium | Deferred by the owner | Windows | Evidence | No |
| B-061 | Skia and Direct3D crash | High, provisional | Investigating | Windows | OD-16 | Maybe |
| B-070 | Steam artwork | Low | Fixed; never applied in Steam | Desktop | Accepted limitation | No |
| B-074 | `SourcesUiTest` timeouts | Low | Investigating | Tests | Reproduction | Yes |
| B-084, B-083, B-102 | Hyprland player; Linux icon | High, Medium | Fixed on one machine | Linux | OD-7 | Accepted? |
| B-085, B-086 | Keyboard, PIN pad | Medium, Low | Fixed | All | As B2-013, 014 | No |
| B-089 | Font-dependent tests | Low | Fixed; a Linux run pending | Tests | Linux machine | Yes |
| B-090 | Back after Stop | Medium | Fixed in source | Desktop | A person's try | No |
| B-094 | Fire TV playback from a path | Medium | Open | Fire TV | The stick | No |
| B-095 | Emulator walks | Low | Fixed (test) | Emulators | B-037's question | No |
| B-096 | Accessibility places | Medium | Not Reproduced on emulators | Pad 7 | Pad 7 with TalkBack | No |
| B-100 | Fallback dock's corners | Low | Fixed (VM, container) | Linux | Physical | No |
| B-101 | Closed but running | Medium | Open, not reproduced | Linux | Linux cycles with playback | Yes |
| B-103 | Second launch | Low (M1, M2 Medium) | Fixed; Linux pending | Desktop | Linux; M1, M2 | Yes |
| B-104 | Render node | Medium | Fixed in source | Linux hybrid | The laptop | No |
| B-107 | `SilentSourceTest` | Low | Open | Tests | A recurrence | Yes |
| B-108 | `sndio` without a sound server | Medium, provisional | Investigating | Linux (VM) | OD-17, physical check | Unplaced |
| B-109, B-111 to B-114 | Section D | | | | | Unplaced |
| F-002 | Rumble | — | Fixed; felt on Windows | Linux | Physical Linux | No |
| F-003 | Video haptics | — | Deferred | — | The owner | No |
| F-004 | Statistics | — | In Progress by design | All | The owner | No |
| F-005 | Remapping | — | Not Started, unassigned | — | The owner | No |
| F-006, 007, 008 | Section C | — | In source | All | Acceptance | No |

Fixed and verified entries are not listed; the tracker has them. Entries marked only "Fixed" with a wish for more device walks (B-025, B-041, B-047 and the like) are Beta 2's, accepted by the owner then.

## F. Phase 3 candidate inventory (not ranked, not planned)

- **In the plan's Group C and not finished:** B2-001, B2-007, B2-010, B2-011 (acceptance); B-044 (loaded runs), B-074, B-089 (Linux run), B-101, B-103 (Linux, M1, M2), B-107.
- **In Group C and done by evidence so far:** B-077, B-079, B-097, B-105, B-106; B-082, B-083, B-102 (release placement the owner's).
- **Placed nowhere:** B-108 (Phase 1), B-109, B-111 to B-114, L1 to L9, N2 to N6.
- **Only the owner can place:** B-061, B-022, B-006.

## G. Test and CI health

| Check | Commit | Platform | Fresh? | Result | Limit, log |
| --- | --- | --- | --- | --- | --- |
| **`./gradlew check --rerun-tasks`** | `662efc7` | Windows 11, physical | Fresh, 160 of 160 | **1,799 run, 0 failed, 41 skipped** | No window tests |
| **Window suite, in full** | `662efc7` | Windows 11, physical, two displays | Fresh | **120, 0 failed, 18 skipped** | On `e418408` one failed (B-090), then fixed |
| **Focus suites ×5 (8 classes)** | `662efc7` | Windows 11, harness | Fresh | 63 of 63 each | Software drawing |
| **CI 46588997085** | `662efc7` | Hosted | UI executed | Every job (attempt 2); UI 618 of 618 | Attempt 1: github.com 503 |
| **Container** | `662efc7` | Docker, Ubuntu 24.04.5 | Fresh | Window suite 120, 0 failed, 16 skipped (from an export with Linux line ends); `core`, `design`, the engine and the focus suites 562, 0 failed, 1 skipped; hosted Xvfb window tests green too | Not a desktop session |
| **VM session** | `662efc7` | Ubuntu 26.04 VM, GNOME, 1920 × 1080 | Fresh | 18 of 18 classes | The VM freezes (below) |
| **Emulator walks** | `662efc7` | Four AVDs | Fresh | All pass; surface tests 13, 1 skipped (phone) | Emulator only |
| Earlier: | | | | | |
| `./gradlew check --rerun-tasks` | `efd152a` | Windows 11, physical | Fresh, 160 of 160 | 1,798 run, 0 failed, 41 skipped | No window tests. `check-5.log` (session's scratch folder) |
| Focus suites ×5 (8 classes) | `efd152a` | Windows 11, harness | Fresh | 62 of 62 each | Software drawing |
| CI 46479833689, attempt 1 | `0ea72e5` | Hosted | UI executed, not cached | Every job; UI 617 of 617 in 79 classes, none omitted or twice | Integrated Linux renderer not shown on hosted |
| Linux window tests | `0ea72e5` | Hosted, Xvfb, openbox | Fresh | Passed | Not a desktop session |
| Rehearsal 46479833625 | `0ea72e5` | Hosted | — | Passed | Nothing published |
| Emulator walks | `efd152a` | Four AVDs | Fresh | Section C; all pass | Emulator only; one start void (the emulator's crash) |
| `PhaseTwoWalk`, `PhaseThreeWalk` | `6363c95` | Nothing Phone (2a), Android 17, **physical** | Fresh | 14: 9 passed, 5 skipped | Not repeated on the final code |
| Window tests | `0dc6452` | Windows 11, physical, two displays | Fresh | 119: **1 failed (B-110)**, 18 skipped | **Before** B2-007's fix; with it four classes passed and `FirstRunTest` failed; **not run in full since** |
| `EmbeddedPlaybackTest` | `efd152a` | Ubuntu VM, GNOME, XWayland | Fresh | 4 of 4 valid; **26 void** | The VM froze. `vmlogs/` (scratch folder) |
| VM session walk | `e418408` | Ubuntu VM | Fresh | Walked with its own keyboard; suite 18 of 18 | See above |
| Loaded runs | — | — | — | **Not run:** Phase 2 requires none | Phase 3's |

Hosted reds in this phase, all attributed: `f83521d`, `11ea7c6`, `eedbcca` (75-minute limit; a slow-machine test fault and B2's poster fault, fixed), `91c99bc` attempt 1 (github.com 503), rehearsal 46452552652 attempt 1 (Maven Central 429). First attempts are recorded even where a second passed. Local reds: B-044's test, and 12 live tests while the server was away. Intermittents still possible: B-074, B-107, B-081. **The VM's freezes:** the hypervisor stops running the guest for up to 351 s (VirtualBox over the Windows hypervisor, `NEM`; its log: "TM: Giving up catch-up", the guest's heartbeat gone), with nothing else running: the environment, not Reflux; runs they ended are not counted.

## H. Architecture and technical health (read only, nothing changed)

- The module boundaries hold: `core`, `library`, `design`, `sources`, `playback:mpv`, `metadata:trakt`, `ui`, `desktop`, `tools:cli`, `android:app`. Phase 2 added no dependency. `Platform.flatDock` is the one platform question added to the shared interface.
- Large files: `AppState.kt` 2,077 lines, `RefluxApp.kt` 1,523, `PlaybackSession.kt` 1,189, `PlayerOverlay.kt` 918, `JellyfinSource.kt` 916.
- Since `72bc3dd`, code and build: 68 files, +4,577 −222 at `662efc7` (most of it tests).
- Some focus waits are still counted in frames (L9). `SerialWatchReporter` launches without catching (noted in Phase 1). B-106 settled the order in which `AppState` starts.
- `.gitattributes` does not cover `install-desktop-entry` (CRLF on Windows working copies).
- Toolchain: Kotlin 2.4.21, Compose 1.12.1, AGP 9.4.1, Gradle 9.7.1, which reports deprecated features.
- CLAUDE.md's "Known intermittents" is out of date since B-044 (proposed, not edited).

## I. Security and privacy (a limited review, not an audit)

- No secret, token or credential file in the tree by name or in Phase 2's changes by pattern; hosted secret scan green on `beta-3` (`main`'s is red: OD-11). `allowBackup` is false. No permission added in Phase 2.
- Cleartext traffic is allowed on Android by design (home servers).
- PIN security, storage and counting are unchanged; no PIN is logged. The Pad 7's PIN was never guessed, changed or stored, and its debug build never cleared.
- B-103 opens a loopback port, with a secret in the data folder; a stranger without the secret is refused (tested). Where the file system has no permissions, the note is as readable as the folder.
- Statistics stay off; nothing new is sent.

## J. Final owner action list

**Blocking Phase 2's gate: nothing.**

**Acceptance, not blocking:**

1. B2-013, B2-014: the keyboard and PIN pad looked at (OD-4; the pad over its field).
2. B2-009, B2-017, 018, 019 with a controller or remote in hand; Fire TV; Pad 7.
3. F-006 with a controller; **F-007 by ear; F-008 by eye.**
4. B2-015: a touchpad recording, or leave it.
5. B-096 on the Pad 7; B-095's question about B-037. B-090: stop the mini-player and click Back at once.
6. The Windows dock's solid look (B2-007), 100% scale; the taskbar (B2-001).

**Decisions, when wanted:** M1, M2, B-109 and B-111 to B-114's placing; what becomes of the Group C work already pushed; OD-5, 6, 7, 9, 11, 12, 16, 17, 18, 19; CLAUDE.md's "Known intermittents"; the phone's debug build.

**To know:** on 2026-12-01 a mistake in a script of this work opened the Ubuntu VM's own Reflux library with Beta 3's code for about three minutes. Nothing was played or pressed, its schema is Beta 2's, and the check of its sources that a start makes was made. Nothing else there changed but its log.

**Stopped here.** Nothing in Phase 3 begins without the owner's explicit authorisation.
