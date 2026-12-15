# Execution state: end of Run 1, Run 2, preparation of Run 3

**Updated:** 2026-12-15 · **Branch:** `feat/beta-4-foundations` (also on GitHub since the developer's push of 2026-12-14) · **Code last tested as a whole:** `ade3703` (old hash); whole run of `96faceca` under way

Continue with [OVERNIGHT-HANDOVER.md](OVERNIGHT-HANDOVER.md), [RUN-2-WORKSTREAM-STATE.md](RUN-2-WORKSTREAM-STATE.md) and [NEXT-AGENT-STARTUP.md](NEXT-AGENT-STARTUP.md). **Hashes in documents written before 2026-12-14 evening are from before the developer's history rewrite**; find commits by subject.

| Stage | State |
| --- | --- |
| A. Recovery and baseline | Recovery done (table below). Whole test run of `96faceca` running in `../reflux-worktrees/verify` (`tools/fullrun.sh`, results in `tools/fullrun-96faceca.txt`) |
| B. Run 1's remaining work | Waits for the whole run; then criteria and RUN-1-CLOSURE.md |
| C. Run 2 (Phases 3 and 4) | Home, Details, Search and Storage resumed in their own trees on 2026-12-15. Collections waits for Home (both change `HomeScreen.kt`). Phase 4 pages not started |
| D. Research for Run 3 | Not started |
| E. GitHub contributor list | Investigated; correction prepared and rehearsed, not applied: [GITHUB-CONTRIBUTOR-CLEANUP.md](GITHUB-CONTRIBUTOR-CLEANUP.md). Must not run while a workstream commits |

## Recovery, 2026-12-15

Git: `feat/beta-4-foundations` at `96faceca`, clean, 75 commits ahead of `beta-4`, no merge, rebase or cherry-pick under way. Every local branch equals its counterpart on GitHub (the developer's rewrite and push of 2026-12-14 included the feature and `wip` branches), so local trees and the remote share one history: nothing in the trees rests on a pre-rewrite parent.

| Workstream | Tree, branch | Head | Uncommitted | Safety copy | Last done | Remaining |
| --- | --- | --- | --- | --- | --- | --- |
| Home | `W/home`, `feat/beta-4-home` | `c7e6a6c3` | none | none needed | Hero UI committed | `HeroRendersTest` (5 of 6), sheets, review section, tests together |
| Collections | `W/coll`, `feat/beta-4-coll` | `2f54799d` | 13 lines | `wip/…-coll`: parent = head, files identical | Collections committed; Home by choice written | `HomeRowsChosenUiTest`, commit, sheets |
| Details | `W/details`, `feat/beta-4-details` | `1d3421d9` | 9 lines | `wip/…-details`: identical | DETAIL-01 committed; seasons written | 4 failing tests (one a regression of remote focus), DETAIL-05, 04, 02 |
| Search | `W/search`, `feat/beta-4-search` | `676f812b` | 17 lines | `wip/…-search`: identical | SEARCH-04 committed; SEARCH-02 written | Three lines that do not compile, then tests |
| Storage | `W/store`, `feat/beta-4-store` | `ab9eb579` | 12 lines | `wip/…-store`: identical | Format 10 committed; rules written | Review, isolation and rule tests, commit |

"Identical": the safety branch's parent is the tree's head, and `git diff <wip>` over the tree (untracked files included) is empty. Nothing is lost. `W` = `../reflux-worktrees/`. `tools/slot1.who` held a stale line from 2026-12-14 with no slot folder: harmless.

## Running now

| What | Where | Owner |
| --- | --- | --- |
| Whole test run of `96faceca` | `W/verify` (detached) | directing session |
| Home recovery | `W/home` | Sonnet workstream |
| Details recovery, season choice by last watched episode | `W/details` | Sonnet workstream |
| Search recovery; investigation of episode results | `W/search` | Sonnet workstream |
| Storage review, isolation and rule tests | `W/store` | Sonnet workstream |

If this stops: each tree keeps its own work; read its `git log` and `git status`, and `W/tools/state-<tree>.md` if one was written.

## Devices

| Device | 2026-12-15 |
| --- | --- |
| Fire TV Stick 4K Plus | Not yet asked |
| Nothing Phone (2a) | Not yet asked |
| Xiaomi Pad 7 | Not yet asked |
