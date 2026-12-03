> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phase 3 closeout and repository handover (2026-12-02)

Phase 3 is Group C (visual quality, performance, desktop integration, test reliability), with the review's findings and the owner's additions. The owner delegated its acceptance on 2026-12-02. The tablet emulator stands in for the Pad 7, and no human eye or ear is claimed where only a machine looked or listened. The evidence and its environments are in [VERIFICATION.md](../../verification/VERIFICATION.md) ("Beta 3 Phase 3 and Phase 4"), the [checkpoint](PHASE-3-4-CHECKPOINT-2026-12-02.md), the [answers to the review](PHASE-3-REVIEW-DISPOSITION.md) and the tracker. Kinds of evidence are named as in the protocol: harness, container, VM, emulator, physical, hosted.

## A. Executive summary

| | |
| --- | --- |
| **Verdict** | **ACCEPTED** (2026-12-02), on the evidence below. The limitations are named in H. Nothing Critical or High is open |
| Code at acceptance | `7113a04` (the release candidate). The commits after it are documents and the preflight script |
| Hosted CI | 46751806646 on `0e4f904`: green, every job, attempt 1. The final commit's runs: VERIFICATION.md |
| Full Windows checks | `8a41dcb`: 1,846 tests, 0 failed. `9b03ce7`: 1,847, 1 failed (B-120, a test race, fixed). Every task executed both times |
| Found and fixed in this phase's last stretch | B-116 (the walk), B-117 (the walk), B-118 (a window test), B-119 (**a product defect on televisions**), B-120 (a test) |

## B. Issue ledger

| Issue | What | Disposition | Commit | Evidence |
| --- | --- | --- | --- | --- |
| B2-001 | Windows taskbar showed a sentence for the name | Fixed | `ea43557` | `FileDescription` "Reflux"; taskbar "Reflux - 1 running window" (packaged, physical Windows) |
| B2-007 | Mini-player corners at scroll | Fixed | `0ea72e5` | 0 of 224 looks wrong at 100, 125 and 150 % (physical Windows) |
| B2-010 | Quick View slow on long series | Fixed | Phase 2 and 3 | Pad 7 (physical): cold median 192 ms. Fire TV (physical): VERIFICATION.md |
| B2-011 | Linux dock icon and grouping | Fixed | B-083, B-102 | The VM's GNOME dock shows Reflux's icon and groups its window; entry written and removed |
| B-044 | Player chrome mixed two clocks | Fixed | `657be38` | 56 of 56 loaded runs (container); negative control fails |
| B-074 | Sources' joiner killed by a cancelled refresh | Fixed | `a67b5af` | Test fails before and passes after; `SourcesUiTest` 56 of 56 loaded |
| B-077 | Engine log race | Fixed (test) | `77a66bf` | 50 of 50 loaded |
| B-079 | CI's limits | Fixed | `0e4f904` | Windows' UI tests sharded too; no limit raised (CI-PERFORMANCE-AUDIT.md, section 12) |
| B-082, B-083, B-102 | Quick View work; Linux entry | Fixed | earlier | The VM walk and dock |
| B-089 | Layout tests and the machine's font | Fixed | `bdebfdd` | Through Gradle, with the variable unset: green. The direct DejaVu run is the negative control |
| B-097, B-098, B-105 | Watched | As recorded | — | No change |
| B-101 | A closed Reflux stayed running (Linux) | Not reproduced | — | VM: 47 of 47 closes with a film playing, 46 of 46 without; Windows packaged 50 of 50 (7 VM cycles void at the VM's own lockups) |
| B-103 | A second Reflux (OD-2), M1, M2, L1 to L5 | Fixed | `6e238c4`, `221298f` | VM 50 of 50 and Windows 10 of 10 second launches; real-process tests |
| B-106 | Start-up coroutines | Fixed | `e0c1e6a` | 10 of 10 under load |
| B-107 | `SilentSourceTest` once | Not reproduced | — | 54 of 54 window suites (container) |
| B-109 | Focus behind Quick View | Fixed | `3d86eb2`, `f275091` | `QuickViewFocusTest`; hosted |
| B-111 | Keyboard words at large text | Fixed | `51e8a4c` | `KeyboardLargeTextTest` |
| B-112 | Chooser keys leaked | Fixed | `6e238c4` | Windows and Xvfb (`ChooserKeysWindowTest`); seen first in the VM |
| B-113 | Surface over the page at a player's end | Fixed | `3d86eb2` | 20 closes: 20 covered before, 1 (1 ms) after (physical Windows) |
| B-114 | Window tests needing more than 1280 x 800 | Fixed (test) | `8faa265` | The tests now ask the display what it holds. Not run again in the VM at its 1280 x 800 (the VM freezes, VERIFICATION.md); the container and hosted suites are green |
| B-115 | Mini-player picture over Quick View | Fixed | `3d86eb2` | Test fails before |
| B-116 | A press too short or too soon (window test) | Fixed (test) | `8faa265`, `e0a027e` | 24 of 24 at half a CPU (container) |
| B-117 | Group B's walk on devices | Fixed (test) | `8a41dcb`, `fbfb133` | Fire TV (physical) twice; phone emulator 20 of 20; the Pad 7 substituted (H) |
| B-118 | A window test on a small second screen | Fixed (test) | `e9ba3ed` | 2 of 2 at 800 x 600; the suite: VERIFICATION.md |
| B-119 | TV: Back from Quick View put focus on the navigation | **Fixed** | `9989d67` | Emulator: old fails 5 of 5, new passes 5 of 5; Fire TV (physical) 3 of 3 |
| B-120 | A mini-player test's race | Fixed (test) | `74d7489` | Class 5 of 5 |
| L1 to L9, N2 to N6, F-007, F-008 | The sixth and seventh readings | Fixed | various | PHASE-3-REVIEW-DISPOSITION.md |
| V1 to V16, W1 to W8 | Phase 3's review | Answered | `221298f`, `f275091`, `a0c9afe` | PHASE-3-REVIEW-DISPOSITION.md |
| Q, P, R, S, watched | Earlier findings | Answered | — | PHASE-3-REVIEW-DISPOSITION.md |

## C. Devices and substitutions

| Platform | Kind | What ran | Result |
| --- | --- | --- | --- |
| Windows 11 | Physical | Two full checks; focus suites; packaged second launches and closes; B-118 at 800 x 600; window suite on the final code | 139 of 140; the one failure is B-121 (the display layout, not Reflux: it fails on the morning's code too) |
| Ubuntu 26.04 | VM | Archive, dock, entry, second launches, closes with and without playback | As above |
| Linux | Containers | Full check and window suite (`c385749`); loaded loops | Green |
| Android TV | Emulator (`Reflux_TV`, Android 16) | Every television walk; B-119 | Green |
| Tablet | Emulators (`Reflux_Tablet` 10", `Reflux_Tablet7` 7") | Walks, Activity recreation | Green |
| Pad 7 | **Substituted** by `Reflux_Tablet7` (1920 x 1200 at 320 dpi, 960 x 600 dp, gestures, the rail as the Pad's 1164 dp has) | Group B, Phase Two and Three, sounds, recreation | Green. Not tried: HyperOS, its install prompt, its PIN, real touch |
| Phone | Emulator (`Reflux_Phone`, 1080 x 2400 at 420 dpi) | Walks; the keyboard walk 20 of 20 | Green |
| Fire TV Stick 4K Plus | Physical | Group B, sounds, surfaces, B-119, Quick View timing | Green |

## D. Found in the closing stretch

B-116 to B-120 (tracker). B-119 alone is a product fault. It was seen by the agent capturing the store's pictures and confirmed by test, and it is fixed before the candidate.

## E. Tests and CI

Counts and runs: VERIFICATION.md and the checkpoint. The UI tests are one plan of four shards for Linux and for Windows; every test is asked for on both.

## F. Architecture and debt

No architecture changed. One rule is new: on a television, a panel that recorded where to return goes back there (B-119). Debt left as recorded: P9's missing combinations, P28's jumps, Q4.

## G. Security and privacy

Nothing collected or sent changed. The release files are signed with the upload key (Android) and attested. Windows' files are unsigned by decision (RELEASE.md).

## H. Owner acceptance and limits

**The owner's acceptance (2026-12-02, about 14:45 IST, after this closeout was written), in the owner's words:** the candidate's installer, its look and its title bar, "1 accepted"; the sounds "2 accepted"; the motion "3 excellent and accepted". It was the candidate's own installer (0.9.33; the uninstall entry "Reflux 0.9.0-beta.3, RSX Develops"; its log "Reflux 0.9.0-beta.3 (7113a04) started"), and it opened the owner's existing library.

**Not blocking, named:**

1. Nobody has listened to the sounds (P19) or looked at the motion or the installer with their own eyes. Machines measured and captured them. **Answered by the owner's acceptance above.**
2. The Pad 7 was not used: HyperOS and real touch are untested there. **Unchanged:** `Reflux_Tablet7` stands in for it, by the owner's authorisation.
3. The installer's Windows 11 title bar, 150 to 200 %, Narrator and Windows 10 were not seen. Its pages were captured on a hidden desktop. **The title bar is now accepted by the owner;** 150 to 200 %, Narrator and Windows 10 stay unseen.
4. Television OK key-up after a panel opened by a pointer (the review's question): B-119's case is answered; a pointer on a television was not tried.

**Deferred, by name:** Q4, P9, P28 (PHASE-3-REVIEW-DISPOSITION.md).

## I. Repository state

`beta-3`, pushed. The candidate is `7113a04`. `main` and the tags are untouched (`v0.9.0-beta.2` is the last). Nothing is published. **Later the same day (2026-12-02), on the owner's word:** `main` fast-forwarded to `7113a04`, then to the publication record; tag `v0.9.0-beta.3`; Beta 3 released from the candidate unchanged ([runbook's record](BETA-3-RELEASE-RUNBOOK.md#what-happened-2026-12-02)).

## J. Handover to Phase 4

The candidate, its verification, and the release procedure: [BETA-3-RELEASE-RUNBOOK.md](BETA-3-RELEASE-RUNBOOK.md) and the Phase 4 report.
