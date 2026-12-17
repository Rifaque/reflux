# Run 3: session handoff

**Kept current during the session of 2026-12-17; the last update is the date and time below.** The state of the repository and the next actions, so the next session starts without rediscovering anything. Issues are in [BETA-BUG-TRACKER.md](../../../BETA-BUG-TRACKER.md), results in [VERIFICATION.md](../../../verification/VERIFICATION.md), the stage view in [RUN-3-CHECKPOINT.md](RUN-3-CHECKPOINT.md).

**Last updated:** 2026-12-17, 12:10, after the consolidated regression.

## Repository

| Where | Branch | HEAD | State |
| --- | --- | --- | --- |
| `C:\Users\rifaq\Documents\Projects\reflux` (main worktree) | `feat/beta-4-foundations` | `1e6d39f9` | Untracked: `RUN-3-PROGRESS-AND-EFFICIENCY-AUDIT.md` and `RUN-3-REGRESSION-TRIAGE.md` (the originals; their copies are in `regfix`, the triage there extended). Not to be changed while the fix branch is open. |
| `reflux-worktrees\regfix` | `fix/run3-regression` (from `1e6d39f9`) | `d74a194a` | B-226 to B-228 fixed and the nine tests updated (5 commits). Uncommitted: the tracker (B-226 to B-228 entered), the two reports, this file. |
| `reflux-worktrees\homecrit` | `test/run3-home-criteria` | `869500d0` | B-224 (`59050108`) and B-225 (`869500d0`) committed on the tests' merge `9e9610bb` (itself on `1e6d39f9`). **Their tests not yet run.** Merges cleanly into `regfix` (no file in common but `HomeLayoutScreen.kt`, in another place). |
| `reflux-worktrees\coll` | `feat/beta-4-coll` | `2f54799d` | **The developer's uncommitted work (8 modified, 5 untracked files). Never touched.** |
| `reflux-worktrees\triage`, `base` | detached | `1e6d39f9`, `f5dac112` | Scratch worktrees of the triage, clean; can be removed with the developer's agreement. |

Nothing has been pushed, tagged, published or merged into a protected branch.

## Verified complete

- **Triage of the 12 interface failures of `1e6d39f9`:** [RUN-3-REGRESSION-TRIAGE.md](RUN-3-REGRESSION-TRIAGE.md), with its resolution section.
- **B-226** (`0c1d6206`), **B-227** (`608e71c3`), **B-228** (`d2583951`): each with a regression test that failed before its fix. Each product-fix class passed 3 of 3 runs alone.
- **The nine test updates** (`a8d3125d`, `d74a194a`): each class passed alone. The shell baseline's difference is exactly the documented insets.
- **The Beta 3 library recovery** (2026-12-16, with the developer's authorisation):
  - Beta 3 runs on the format-8 backup's copy.
  - The format-10 library is kept as `C:\Users\rifaq\AppData\Local\Reflux\library.format-10.preserved-2026-12-16.db` (with `-wal`, `-shm`), and in `C:\Users\rifaq\AppData\Local\Reflux-recovery-2026-12-16\`.
  - Do not touch any of these files.

## Implemented, not fully verified

- **B-224 and B-225:** committed on `homecrit`, tests not run.

## Verified since (2026-12-17)

- **The consolidated regression of `fix/run3-regression` at `d74a194a`,** 10:25 to 11:58, with 0 failures:

  | Task | Tests | Skipped |
  | --- | --- | --- |
  | `:ui:jvmTest` | 1,058 | 3 |
  | `:library:jvmTest` | 470 | 1 |
  | `:desktop:app:test` | 226 | 47 |

  The desktop's three extra skips are libmpv not found after the restart. Recorded in VERIFICATION.md.
- **The Detekt gate:** `:ui:detektMetadataMain` and `:library:detektMetadataMain` pass. This is what `build.gradle.kts` wires into `check`. The `detektJvmMain` tasks named in the checkpoint are not the gate.

## Next actions, in order

1. ~~Regression and Detekt.~~ Done, as above.
2. ~~Commit in `regfix`.~~ Done.
3. **Merge `test/run3-home-criteria` into `fix/run3-regression`** (`git merge --no-ff`, no history rewritten). Then run alone, one at a time:
   - `RecentlyAddedWindowTest`, `HomeWithoutGenresTest` (`:library:jvmTest`);
   - `HeroHoldTest`, then the Home classes that read Recently Added.

   **Known before running: the shared fixture must move with B-224.** `ui/src/jvmTest/.../Fixtures.kt:97` dates every file `clock - 10 days + 2 h × n` (15 files: 10 to 8.8 days old). Under the seven-day window, Recently Added is empty in every `populated()` world, and 403 `awaitText("Recently Added")` calls wait for it. The line was added in `a7bb7390` "so a library made over time has a Recently Added (HOME-02)": move it inside the window, for example `clock - 6 days + 2 h × n`, which is not weakening a test.

   Side effect to measure: the hero's "added this week" picks (`Hero.ADDED_DAYS`, 7) then find fixture works, which may change the first suggestion in hero tests such as `HeroHoldTest` and `HeroStatesTest`. Read each change; do not adjust an expectation without understanding it.

   Update B-224 and B-225 in the tracker.
4. **Merge `fix/run3-regression` into `feat/beta-4-foundations`.** First move the two untracked reports out of the main worktree into the scratchpad: the merge brings the branch's versions, and the originals are in `scratchpad\reports-orig\`. Then one full `:ui:jvmTest` if B-224 or B-225 changed shared Home behaviour.
5. **Records:**
   - [RUN-2-REMEDIATION.md](RUN-2-REMEDIATION.md): AC-HOME-01-3 by `HomeWithoutGenresTest`; AC-HOME-02-5/-6 by B-224; AC-HOME-06-10 by B-225; rows 02-2, 02-4 and 06-7 re-described, since they are not hero rules (FEATURE-INVENTORY.md, lines 998, 1000 and 1125).
   - The checkpoint: its "Windows library" item is out of date, as the restore was done.
   - Reconcile the audit's progress figures before publishing new percentages (audit §4.1: 450, 468 or 465 criteria).
6. **Run 3's remaining priority work** (audit §8, §12): S1, C, H3; the remediation tests; device windows (Fire TV, phone, Pad 7) when the developer frees them.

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
