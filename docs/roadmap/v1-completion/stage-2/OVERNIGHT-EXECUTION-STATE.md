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
| Fire TV Stick 4K Plus | Connected over the network (address from the developer, not written here), authorised; Fire OS 8.1.8.6, Android 11 |
| Nothing Phone (2a) | USB, authorised; Android 17 |
| Xiaomi Pad 7 | USB, authorised; Android 16. HyperOS asks on the device before each USB install |

All three have the debug build of Run 1's code and the published Beta 3. Measured on them on 2026-12-15: Home's start and return (B-206, VERIFICATION.md). Logs readable on all three; installing not yet exercised this session.

## Queued, in order

1. Collect the reports of Home, Details, Search, Storage and Sounds; review each diff; merge one at a time onto `feat/beta-4-foundations` (home, coll, details, search, store), with the tests of the touched pages after each.
2. Collections, when Home is merged.
3. HOME-11 (Home at once after a start) and the cost of Home's read, when Home is merged: one workstream owns `HomeScreen.kt`, `pageState`/`KeptPages` in `AppState.kt` and `Home.kt`.
4. B-201 (Continue Watching after a resumed finished film) and B-202 (mark unwatched), after Home and Details: they touch `WatchRules`, `WatchState` and the cards.
5. SEARCH-07 and HOME-09 once Details' navigation with a season is merged.
6. Phase 4 pages and Android's background transfer when Storage is merged; isolation tests are their gate.
7. Fire TV: B-200 again, B-203, Home's hero and seasons with the remote; phone and tablet: swipe, two profiles, Phase 4 checks (handover section F).
8. The whole run again; RUN-1-CLOSURE.md from the run of `96faceca`; RUN-2-CLOSURE.md; then Run 3's research.

Not to be done without the developer's word: the identity correction and any push ([GITHUB-CONTRIBUTOR-CLEANUP.md](GITHUB-CONTRIBUTOR-CLEANUP.md)); moving the three published tags.
