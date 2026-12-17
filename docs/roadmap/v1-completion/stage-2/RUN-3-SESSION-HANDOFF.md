# Run 3: session handoff

> **Superseded 2026-12-17** by the Beta 4 completion programme (D-82). The current handoff is [BETA-4-SESSION-HANDOFF.md](../BETA-4-SESSION-HANDOFF.md) and the status record is [BETA-4-CRITERIA-REGISTER.md](../BETA-4-CRITERIA-REGISTER.md). This document is kept as history.

**Kept current during the session of 2026-12-17; the last update is the date and time below.** The state of the repository and the next actions, so the next session starts without rediscovering anything. Issues are in [BETA-BUG-TRACKER.md](../../../BETA-BUG-TRACKER.md), results in [VERIFICATION.md](../../../verification/VERIFICATION.md), the stage view in [RUN-3-CHECKPOINT.md](RUN-3-CHECKPOINT.md).

**Last updated:** 2026-12-17, 13:30.

## Repository

| Where | Branch | HEAD | State |
| --- | --- | --- | --- |
| `C:\Users\rifaq\Documents\Projects\reflux` (main worktree) | `feat/beta-4-foundations` | `1e6d39f9` | Untracked: `RUN-3-PROGRESS-AND-EFFICIENCY-AUDIT.md` and `RUN-3-REGRESSION-TRIAGE.md`, the originals of 2026-12-16 (copies in `scratchpad\reports-orig\`). The fix branch holds their committed, extended versions. Not changed this session. |
| `reflux-worktrees\regfix` | `fix/run3-regression` | see `git log -1` | Everything of this session, committed; working tree clean. |
| `reflux-worktrees\homecrit` | `test/run3-home-criteria` | `869500d0` | Merged into `regfix` (`2ba0f564`); nothing left on it. |
| `reflux-worktrees\coll` | `feat/beta-4-coll` | `2f54799d` | **The developer's uncommitted work (8 modified, 5 untracked files). Never touched.** |
| `reflux-worktrees\triage`, `base` | detached | `1e6d39f9`, `f5dac112` | Scratch worktrees of the triage, clean; can be removed with the developer's agreement. |

Commits on `fix/run3-regression` after `1e6d39f9`, in order:

| Commit | What |
| --- | --- |
| `0c1d6206`, `608e71c3`, `d2583951` | B-226, B-227, B-228 |
| `a8d3125d`, `d74a194a` | The nine test updates |
| `7fe20416` | Records |
| `2ba0f564` | Merge of B-224 (`59050108`), B-225 (`869500d0`) and their tests |
| `8a06926a` | The shared fixture's dates inside seven days |
| `c1c192ab` | The tracker and the remediation record |
| `b12d3981` | The audit's corrections |
| This handoff's update | |

Nothing has been pushed, tagged, published or merged into another branch.

## Verified complete

- **B-226, B-227, B-228:** each has a regression test that failed before its fix, and each product-fix class passed 3 of 3 runs alone.
- **The nine test updates.**
- **The consolidated regression at `d74a194a`,** 2026-12-17, 10:25 to 11:58, with 0 failures:

  | Task | Tests | Skipped | Time |
  | --- | --- | --- | --- |
  | `:ui:jvmTest` | 1,058 | 3 | 1 h 29 m |
  | `:library:jvmTest` | 470 | 1 | 2.5 m |
  | `:desktop:app:test` | 226 | 47 | 1.5 m |

  The desktop's three extra skips are libmpv not found after the PC restarted.
- **The Detekt gate:** `:ui:detektMetadataMain` and `:library:detektMetadataMain` pass. That is what `build.gradle.kts` wires into `check`; `detektJvmMain` is not the gate.
- **The Beta 3 library recovery** (2026-12-16, authorised):
  - Beta 3 runs on the format-8 backup's copy.
  - The format-10 library is kept as `C:\Users\rifaq\AppData\Local\Reflux\library.format-10.preserved-2026-12-16.db` (with `-wal`, `-shm`), and in `C:\Users\rifaq\AppData\Local\Reflux-recovery-2026-12-16\`.
  - Do not touch any of these files.

## Implemented, verified in part

- **B-224 and B-225, after the merge** (tracker entries have every count):
  - `:library:jvmTest`: 476 tests, 1 failed. `LibraryBackupTest`, an SQLite I/O error while truncating a temporary file; alone it passed 3 of 3.
  - 14 Hero and Home classes, each alone: all passed except one wall-clock budget, `HomeEntryMatrixTest.aPageScrolledAwayFromItsStartIsEnteredWhereItIs` (1,319 ms against 1,200). Alone it passed 3 of 3, at 762 to 834 ms.
- **Owed: one full `:ui:jvmTest` on the fix branch's HEAD.** The fixture change (`8a06926a`) touches every `populated()` world. Not started: only 7.2 to 7.5 GB were free, against the developer's 8 GB rule, and a game was running.

## Next actions, in order

1. **When at least 8 GB is free and the PC is not in use:** run in `regfix`

   `./gradlew :ui:jvmTest --rerun --continue`

   Record its counts in VERIFICATION.md, then reproduce any failure alone three times and classify it.
2. **If it passes, merge `fix/run3-regression` into `feat/beta-4-foundations`** (`git merge --no-ff`). The merge needs the two untracked originals out of the way: move them to `scratchpad\reports-orig\` first (copies are already there), and check they match the copies.
3. ~~The checkpoint.~~ Updated on 2026-12-17.
4. ~~The headline counts.~~ Corrected: 473 criteria by ID.
5. **Run 3's remaining priority work** (audit §8, §12):
   - S1;
   - C;
   - H3;
   - the remediation's 24 remaining test criteria (AC-HOME-02-2, -02-4 and -06-7 among them);
   - device windows (Fire TV: glow, Home order, New Episodes, editor by remote, B-221, AC-UX-29-2; phone; Pad 7) when the developer frees them.

## Waiting on the developer

- **Whether Run 3 closes on its priority core**, with Phases 5 to 8 as a run of their own: not decided. No criterion is dropped meanwhile.
- **The 13 pending decisions** (D-26 to D-52), B-218's alternatives, and the phone's landscape rail.
- **Devices:** the phone when released; the Fire TV and the PC when free. Before any desktop window test, check what is in front; on 2026-12-17 a game was running.
- **The two scratch worktrees** (`triage`, `base`): may be removed when the developer agrees.

## Constraints

- **Never touch:**
  - `reflux-worktrees\coll`;
  - `C:\Users\rifaq\AppData\Local\Reflux\` (the Beta 3 library and the preserved format-10 files);
  - `Reflux-recovery-2026-12-16`.

  Any desktop run sets `LOCALAPPDATA` to a scratch folder.
- **Gradle:** one test process at a time; at least 8 GB free before a full suite; never restart a full suite that was stopped for resources without asking.
- **Not without the developer's word:** no push, tag, publish, or merge into `main`, `beta-3`, `beta-4` or `rc-1`.
