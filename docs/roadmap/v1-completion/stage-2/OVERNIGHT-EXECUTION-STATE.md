# Execution state: Run 2 closed, Run 3 researched

**Updated:** 2026-12-16 · **Branch:** `feat/beta-4-foundations` (on GitHub only as far as the developer's push of 2026-12-14; nothing pushed since) · **Last whole run:** `89f11cb5`, settled on `678d963c`, see below

This page says what is true now. The detail of the recovery of 2026-12-15, the merges of Run 2's workstreams and the paused Downloads and Profiles trees is in this file's history (`git log -p -- docs/roadmap/v1-completion/stage-2/OVERNIGHT-EXECUTION-STATE.md`, before 2026-12-16).

| Stage | State |
| --- | --- |
| Run 1 (Phases 0 to 2) | **Closed 2026-12-15.** [RUN-1-CLOSURE.md](RUN-1-CLOSURE.md) |
| Run 2 (Phases 3 and 4) | **Closed 2026-12-16.** 84 of 132 criteria met, 35 partly, 11 open, 2 in later runs. [RUN-2-CLOSURE.md](RUN-2-CLOSURE.md) |
| Run 3 (Phases 5 to 8 and what Run 2 handed on) | Researched, not started. [RUN-3-STARTUP-HANDOFF.md](RUN-3-STARTUP-HANDOFF.md), [RUN-3-RESEARCH.md](RUN-3-RESEARCH.md), [RUN-3-IMPLEMENTATION-PLAN.md](RUN-3-IMPLEMENTATION-PLAN.md) |
| GitHub contributor list | Correction prepared, not applied: [GITHUB-CONTRIBUTOR-CLEANUP.md](GITHUB-CONTRIBUTOR-CLEANUP.md). Needs the developer's word, as does moving the three published tags |

## Whole run at Run 2's closure

`89f11cb5`, in `../reflux-worktrees/verify` (`tools/fullrun.sh`; results in `tools/fullrun-89f11cb5.txt`): interface 985 run, 19 failed; `check` stopped at two. Four were defects of Run 2, fixed (`606756f3`, `b9aba4a5`, `4786b937`); the rest were tests made old by Run 2's agreed changes, updated, and two timings under load. On `678d963c`: `check --continue` without the interface, 1,522 run, 0 failed; every failing interface class passes. Detail: [RUN-2-CLOSURE.md](RUN-2-CLOSURE.md#d-test-evidence).

## Owed by a person or a device

- B-203: the menu sounds on the Fire TV while moving fast, listened to.
- The Xiaomi Pad 7's layouts and Details (its PIN, given for a run).
- B-209, B-211 and B-212 on the phone and the tablet.
- DOWN-01-1: 5 GB with the screen off on both Android devices (one 525 MB copy on the Fire TV passed).
- HOME-11-1: 1.5 s, not met (phone 3.9 to 4.2 s).
- From Run 1: CI and a signed candidate (need a push), an installed Beta 3 updated on Windows and Android, starts without a network and after waking on the phone and tablet, B-200 (improved, not resolved).

## Worktrees

`../reflux-worktrees/` holds the trees of Run 2's workstreams (home, coll, details, search, store, downloads, profiles, sounds, bgdl, home11, fixes) and `verify`, where the whole run is made. Their work is on `feat/beta-4-foundations`; their `wip/*` safety branches are kept and not to be changed. Removing a tree is the developer's call.

## Devices

| Device | 2026-12-16 |
| --- | --- |
| Fire TV Stick 4K Plus | Network adb (address from the developer, not written here). Debug build of `68c32f46`'s tree; a 525 MB test episode (The Boys S1 E1) left in its Downloads |
| Nothing Phone (2a), Xiaomi Pad 7 | Disconnected after the checks of 2026-12-16 |
