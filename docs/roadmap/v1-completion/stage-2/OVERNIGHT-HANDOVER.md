# Handover: Run 1, Run 2 and Run 3 on 2026-12-14

The main source for whoever continues. **2026-12-15:** the developer's history rewrite and push of 2026-12-14 changed every hash below (find commits by subject); the state since then is in [OVERNIGHT-EXECUTION-STATE.md](OVERNIGHT-EXECUTION-STATE.md), and the contributor list on GitHub in [GITHUB-CONTRIBUTOR-CLEANUP.md](GITHUB-CONTRIBUTOR-CLEANUP.md). Then read [RUN-2-WORKSTREAM-STATE.md](RUN-2-WORKSTREAM-STATE.md) and [NEXT-AGENT-STARTUP.md](NEXT-AGENT-STARTUP.md). Where this and [RUN-1-CLOSURE.md](RUN-1-CLOSURE.md) differ, this is newer: the closure was written before the night's work.

## A. Repository

| | |
| --- | --- |
| Repository | Reflux |
| Branch | `feat/beta-4-foundations`, local only |
| Head before the commit that adds this document | `2656d2d`, 74 commits ahead of `beta-4` (`c993b3d`), none behind. `git log -1` gives the present one |
| Tree | Clean. No merge, rebase or stash under way |
| Working trees | Five, in `../reflux-worktrees/` beside the repository; four have unfinished, uncommitted work that is wanted |
| Their branches | `feat/beta-4-home`, `-coll`, `-details` from `558102f`; `-search`, `-store` from `06966ee`. Both are commits of the active branch |
| Safety copies | `wip/beta-4-{coll,details,search,store}-2026-12-14` |
| Others, not to be touched | `rc-1`, `beta-3`, `planning/v1-completion-stage-1`, `rehearsal/1.0.0-rc.1` (its tree is in a temporary folder) |
| Pushed | Nothing of any of this |

## B. Where the programme stands

| | Estimate | State |
| --- | --- | --- |
| Run 1 (Phases 0 to 2) | About 95 % | Built. The tests as a whole and the closure are owed, and checks that need a push or a device |
| Run 2 (Phases 3 and 4) | 30 to 35 % | Phase 3 largely written in four trees; Phase 4 has its storage and rules, untested, and no page. Nothing merged |
| Run 3 (Phases 5 to 8, research only) | 0 % | Not started; waits for Run 2's gate |
| Final report | 0 % | |

The estimates are the developer's, not a count of criteria.

## C. Run 1

**Done in the night, on the active branch:**

| Subject | State | Commits |
| --- | --- | --- |
| B-200, slow frames on the Fire TV | **Improved, not resolved.** Cause: gradients over the whole screen. Opening the sidebar 105 → 44 ms, measured on the device. 44 ms is still not smooth | `e033949`, `aa4cfaa` |
| B-196, a broken stored folder | Fixed, tests added | `fa52fb3`, `fac823c` |
| B-193, the library error once | Shown again (1 in 120 under load). The application now tries again. **The cause is not proven** | `4485bb7` |
| Published Beta 3 | Linux VM: update keeps the data, and Beta 3 opens the copy. Windows: the packaged Beta 4 changed an invented library of format 8 and kept a copy; an installed Beta 3 was not updated, and the copy was not opened by it there. Android: not tested with the published build | |
| Two profiles | Fire TV: nothing leaks | |
| Recently Added | Looked at; no worthwhile gain, the reading stays. The date of each title is accepted by the developer | |
| Gallery, typography, page states, review sheets | Merged. UX-19-1 and UX-22-1 stay partly met | `4ba65e8`, `5e4fb76`, `2656d2d` |
| Starts on Windows | **Read and recorded:** Beta 4 about as fast as Beta 3 (2.14 and 2.15 s until the window is seen) | |

The numbers and conditions: [VERIFICATION.md](../../../verification/VERIFICATION.md#checks-of-2026-12-14-the-night-after-run-1s-first-closure).

**Before Run 1 can be closed:**

1. All tests on the active branch. The last whole run was on `ade3703`; everything from `e033949` on has had only the tests of what it touched.
2. The criteria, judged again. The closure has 146: 132 met, 10 partly, 4 open. Evidence that is now there and not yet in the closure:

| Criterion | Closure says | Now |
| --- | --- | --- |
| AC-PERF-01-1 | Open | Measured on Windows; largest part: from the process to the window, 1.55 s |
| AC-PERF-01-2 | Open | Not reproduced, conditions recorded |
| AC-PROF-09-2 | Partly | Fire TV walked; phone and tablet owed. Stays partly |
| AC-UPD-09-2 | Open | Shown on the Linux VM |
| AC-UPD-12-2 | Partly | Linux and Windows better shown; published Android build owed. Stays partly |
| AC-UX-16-1 | Partly | Gallery completed; the workstream calls it met |
| AC-UX-17-1 | Partly | Measured now, exceptions TY-07, TY-10, TY-14 |
| AC-UX-19-1, AC-UX-22-1 | Partly | Better, still partly: Identify while it searches; sheets for pages that Run 2 rebuilds |
| AC-UX-24-3 | Partly | B-200 improved. Stays partly |
| AC-PERF-04-1, AC-QA-01-1, AC-UPD-12-1, AC-HOME-07-3 | Partly, partly, open, partly | Unchanged: device, CI, candidate, a measurement of redrawing |

3. `RUN-1-CLOSURE.md` with the new counts, commits, tests, devices and limits. `W/tools/closure.py` and `final.json` make it, but **hold commit hashes from before the history was cleaned: correct them first** (the map is in `W/notes/README.md`).
4. The developer's acceptance of the dates in Recently Added, entered in [DECISIONS.md](../stage-1/DECISIONS.md).

Not possible now: CI and a signed candidate (need a push); the published Android Beta 3 (needs the release key).

**Seen, not fixed, from the review of pages:** the name on a source's card is squeezed at the largest text on a sideways phone and on tablets; captions of Home under the floating bar on an upright phone; the header of Details on a phone; the line of facts in Downloads cut, and a bare "x" there; the long page of profiles; "Downlo…" in the rail with a wide substitute font on Linux. Home, Details, Downloads and Profiles are rebuilt by Run 2: look there before entering them. None is in the tracker yet; the next free number is B-201.

## D. Run 2

Each workstream with its files, tests, faults and next step: [RUN-2-WORKSTREAM-STATE.md](RUN-2-WORKSTREAM-STATE.md). In short:

| | State | Still to do |
| --- | --- | --- |
| Home | Committed; the hero can be swiped on phones and tablets and prefers what can play | Pictures at six sizes, sheet, whole suite |
| Collections and Home by choice | Collections committed, Home by choice written | One failing test, sheet |
| Details | Main action committed, seasons written | Four failing tests, DETAIL-04, DETAIL-02 |
| Search | Forgiving search committed, suggestions written | Tests do not compile (three lines), then run |
| Storage | Format 10 committed, rules written | Every test of the rules and of isolation |
| Downloads pages, profile pages, Android background transfer, artwork | **Not started** | All |

The thinking about the hero is done: [HERO-DESIGN.md](HERO-DESIGN.md), thirteen proposals, nine taken. It is not to be done again. Not to lose in merging: swipe on phones and tablets, choice by availability, a graceful page when nothing can play, remote and pointer as they are.

## E. Decisions

**Accepted by the developer** (text in [DECISIONS.md](../stage-1/DECISIONS.md)): D-11 (neutral greys, no blue), D-22 (pins on a phone), D-23 (what "date added" is), D-32 (no casting), D-40 (press and motion), D-51 (no pale light on list pages), D-53 (Android's status bar), D-55 (the version is `0.9.0-beta.4`), D-56 (the six sizes). Also the date of each title in Recently Added, said on 2026-12-14 and not yet entered.

**Recommended, not accepted; built along the recommendation and to be listed so:** D-24 (smart collections), D-25 (Downloads' page and the mark of a failure), D-35 (households), D-54 (automatic downloads).

**UPD-12 is a feature, not a decision:** the release line of Beta 4. D-55, its decision, is accepted and done. AC-UPD-12-1 is open and AC-UPD-12-2 partly met.

## F. Devices

| Device | In the night | Checked on it |
| --- | --- | --- |
| Fire TV Stick 4K Plus | Available | B-200 before and after, two profiles. Its own library was put back. Nothing of Run 2 |
| Nothing Phone (2a) | **Not available** | Only what VERIFICATION.md has from before |
| Xiaomi Pad 7 | **Not available** | The same |

An emulator, a VM or a picture is never called a device. To do on **both the phone and the tablet** when they are there:

1. Ten starts without a network, and starts just after waking (PERF-04).
2. The walk with two profiles on every page, with the invented library (PROF-09).
3. Run 2: swipe Home's hero left and right, start a swipe on a button, scroll up from the hero; a source going away and coming back.
4. Collections, episodes and seasons, suggestions in the search, with a finger, upright and on the side, at the largest text.
5. Phase 4, when built: a download with the screen off, the application closed, the network lost and metered, the battery low, the device restarted; the notification; a guest and what is left of it.
6. The status bar while browsing and in the full player; pages changing as smoothly as before.
7. Only with the release key and the developer's word: an update from the published Beta 3.

## G. Risks

- **B-200** is better and not smooth. New full-screen layers in Home or Details would undo it: measure on the stick after merging.
- **B-193:** the cause is unproven. A retry hides it for a person; another error is still given as it was.
- **Beta 3:** Windows and Android lack a check with an installed published build.
- **Phone and tablet** checks of section F.
- **Isolation in Phase 4:** hidden sources and the guest touch every query and have no test yet. The highest risk in Run 2.
- **Format 10** changes the library again. The last step (store) must keep the path 8 → 9 → 10 tested with Beta 3's library.
- **Merging:** four trees change `Models.kt` and `AppState.kt`.
- **Existing tests changed by workstreams** (Home's fixtures, Search's page tests) must be read before merging: a changed expectation needs a wanted change behind it.
- **Privacy:** done, see below; check again before any push.

### The file committed by mistake

Removed from the unpushed history on 2026-12-14. No branch contains `cfdafc8` or `71e69ae`, and in `beta-4..` of the active branch, the five feature branches and the four `wip` branches neither the file nor the address is in any change or message. The address does stand in the author field of the commits, as in every commit of the repository. The developer's own copy of the script is untouched and excluded locally. The old commits still exist as unreachable objects in this clone and in the bundle `before-history-cleanup.bundle` in `../../reflux-local-backup/` (beside `Projects`); neither is pushed by a normal push. The developer can delete the bundle. Before a push, repeat the check in [NEXT-AGENT-STARTUP.md](NEXT-AGENT-STARTUP.md#before-any-push).

## H. Next actions, in order

1. Run the tests of the active branch whole, in a tree of its own (startup document, "Tests").
2. Enter the dates of Recently Added in DECISIONS.md; judge the criteria of section C again; write RUN-1-CLOSURE.md; commit. Run 1 is then closed as far as it can be without a push and devices.
3. Home: `HeroRendersTest`, pictures, sheet; merge (HOME-01, 02, 05, 06, 08).
4. Collections: `HomeRowsChosenUiTest`; commit; merge (LIB-08 to 10, HOME-03, 04).
5. Details: `SeasonSwitchTest`, `EpisodeVersionsUiTest`; delete `ZzDebugTest.kt`; DETAIL-05, 04, 02; merge.
6. Search: three lines in `SearchDesignTest.kt`; SEARCH-02; merge.
7. Storage: tests of the rules and isolation; commit by step; merge (data side of DOWN-04 to 12, PROF-01 to 03, 10, PERS-02).
8. Phase 4's pages and Android's background transfer, as in the table of the workstream document.
9. Fire TV: B-200's measurement again, Home's hero, collections and seasons with the remote.
10. `RUN-2-CLOSURE.md`. Only then Run 3's research.

3, 5, 6 and 7 can run side by side; merge one at a time.
