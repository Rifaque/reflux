# Run 3: progress, time cost and execution efficiency audit

**Written 2026-12-16, 19:30, on `feat/beta-4-foundations` at `1e6d39f9`.** An audit only: nothing in the code was changed for it. Every figure below is taken from Git, the logs, the session records and the documents named in section 13; where a figure is an estimate it says so, and how it was made.

## 1. Executive summary

- **Run 3 is one day old, not several.** Run 2 closed at 04:03 (`362f969b`). Run 3's first session ran 09:29 to 13:53. Nothing ran from 13:53 to 17:07, a gap of 3 h 14 m forced by the usage limit. The integration session has run from 17:07 until now. That is about **10 hours of calendar time, of which about 6.8 hours were active**.
- **The 15–20 % figure is accurate only for the whole programme, and on that measure it is about right.** Run 3, as scoped, has **211 distinct acceptance criteria**:
  - 122 belong to Phases 5 to 8;
  - 39 belong to the records carried into Run 3 (HOME-12, HOME-10, PLAY-16, PLAY-17, UX-29, UX-30);
  - 50 belong to Run 2's remediation.

  Measured three ways (section 4):
  - criteria met: about **11 %**, and about **14 %** counting partly met ones at half;
  - engineering done, weighted by effort: about **27 %**;
  - delivery readiness, weighted the same way and including device evidence and approvals: about **15 %**.
- **The figure hides where the work actually stands.** The first-priority workstreams are P1, P2, H1, H2, V and N, plus the issues found during Run 3. Their engineering is about **54 % done** and their delivery about **30 %**. What holds the overall number down is Phases 5 to 8:
  - they hold 58 % of the criteria, and none has been started;
  - 13 of the developer's pending decisions gate them (D-26 to D-52);
  - Phase 6 needs equipment that has not been obtained (D-38: a receiver and an HDR display);
  - Phase 8 needs the signing and update decisions (D-37, D-41).

  The plan already said they were "several runs' worth" and that Run 3 should stop "after the first workstreams finished and verified rather than leaving many half-built". **Run 3 is a backlog of several runs under the name of one.** That is the main reason the percentage stays low.
- **Within the time spent, implementation was fast and proving it was slow.**
  - In 4.4 hours, the first session's 12 implementer sessions produced about ten workstream-equivalents of code.
  - The integration session has spent **118 of its first 128 minutes with Gradle running tests**. Its own product change was 5 lines, plus two fixes still uncommitted.
  - Over Run 3 as a whole, test code is 1.4 times the size of product code (3,552 lines against 2,543).
- **The avoidable costs, all confirmed (section 5):**
  1. Five full interface suites were started at once at the end of the first session, just before the usage limit. All five were stopped at 13:53 and produced no counts, so the verification had to be redone.
  2. The heaviest test classes ran again in every branch's targeted set:
     - `CollisionAuditTest` takes 4 to 8 min a run;
     - `FocusRoomTest` took 13 min for 2 tests in one run;
     - each targeted set therefore took 20 to 29 minutes, and four of them cost about as much as 1.5 full runs.
  3. Two test defects had been recorded in Run 2 as "timing under load, passing alone" (`DownloadsRendersTest`, `CollectionsUiTest`). They were deterministic, and had to be investigated again.
  4. Run 2's closure credited criteria to the wrong code (AC-HOME-02-5 and -6 to the hero's constant). Two product defects (B-224, B-225) were found only when tests were written for those criteria.
  5. Scope grew during the run:
     - nine new issues (B-217 to B-225);
     - a second round of volume UI work;
     - a Linux volume backend for every desktop;
     - Home customisation decisions.

     All were requested and accepted mid-run, and between them they took the morning's capacity, so S1, H3 and C were not started.
- **The integration of the five branches was efficient as integration, but its verification was not.**
  - There were no code conflicts; the only conflict was one block in the tracker document. Rework after the merges came to 4 commits and about 74 lines.
  - The failures found had causes older than the merge:
    - one product defect, an old spacing fault that the glow exposed;
    - two test defects, both older than Run 3.
  - The cost was the per-branch test sets, not the merging.
- **Recommendation:** the full list is in section 12; the decisions that change the forecast most are these.
  1. Decide whether Run 3 closes on its priority core and Phases 5 to 8 become their own run or runs. That is the developer's decision; it removes no criterion, only changes which run holds them.
  2. Answer the 13 pending decisions in one sitting; each already has a recommendation.
  3. Change the test tiers: merge reviewed branches as one batch, run the heavy audits once per batch, never start full suites near a session's end, and run them when the PC is idle.

  **Forecast (section 10):**
  - the priority core: realistically 2 to 3 working days;
  - the whole programme as scoped: realistically 9 to 12 working days, and longer if equipment or decisions wait.

## 2. Verified current repository state

| Item | State (checked 19:28) |
| --- | --- |
| Branch, HEAD | `feat/beta-4-foundations`, `1e6d39f9` |
| Working tree | Clean |
| Run 3 commits | 71 after `362f969b`: docs 28, feat 16, test 14, fix 9, perf 2, refactor 1, merge 1. These are counted from subject prefixes, so merges with a `feat:` or `fix:` subject are counted under that prefix. |
| Five branches | Merged: glow `b0a8e44e`, gridfocus `1baceb78`, home12 `be6e1a39`, volume-ui2 `4ee0cb54`, sidebar `d0c3d1ce` |
| Fixes after the merges | `120b41ea`, `392c3703`, `b503dffd`, `1e6d39f9`. Documentation: `9affe6c9`, `dd9c20f7`, `95cdb5ad`, `9c1b9b1a` |
| `test/run3-home-criteria` (worktree `homecrit`) | `9e9610bb`, the integrated branch merged into it. It holds **uncommitted** fixes for B-224 and B-225, written before this audit was asked for: `Home.kt`, `HomeRules.kt`, `HomeLayoutScreen.kt`, `HomeScreen.kt`, `HeroHoldTest.kt`. **They have not been run.** |
| `reflux-worktrees/coll` | Untouched: 8 modified and **5** untracked files, all dated 2026-12-14. An earlier report said "2 new"; that was a miscount, and nothing there has changed. |
| Worktrees | 31 in `git worktree list`. One of them, `reflux-worktrees/base`, is a scratch checkout detached at `f5dac112`. |
| Active tests | One full run (`:ui:jvmTest`, then `:library:jvmTest`, then `:desktop:app:test`, all `--rerun`), started at 19:20:48. **No test had reported by 19:30.** The first class is `FocusRoomTest`. The test JVM uses about 1.3 cores. Another heavy application (4.2 GB, about 5.9 CPU-hours) is running on the same PC, and 2.5 of 31.4 GB of memory is free. |
| Pushed, published or tagged | Nothing |

## 3. Chronological reconstruction

All times are local, on 2026-12-16. Times come from commit dates and session timestamps; where a time is only inferred, the text says so.

| Time | What happened | Kind |
| --- | --- | --- |
| 12-15 10:31 to 12-16 09:28 | Run 2's session: Phases 3 and 4, the closure, and the Run 3 research and plan (`362f969b` at 04:03) | Preceding work |
| 09:29 | Run 3 starts from a programme brief that combines Run 3, Run 2 remediation and Run 4 research | Planning |
| 09:30 to 13:20 | 12 implementer sessions launched: P1; H2; the Pad 7 walk; volume UI and routing; the Windows and Linux volume adapters; prototype renders; the device walk for phones; glow; HOME-12; grid focus; sidebar; Linux distribution coverage. A launch that appears twice at 11:28 and 11:33 is one session: it has the same ID, replayed in the transcript. | Original implementation |
| 09:45 to 10:57 | Merged: P1 (`3ff4a19a`), H2 (`b2e67947`), the volume port and adapters (`d6db259a`), the B-209 tablet fix (`4d95df2a`). The Pad 7 walk passed. | Implementation, device verification |
| 11:33 to 11:58 | The developer's Fire TV feedback was entered as B-217 to B-221. Decisions on the sidebar, Home order, customisation, Latest and Hidden Gems were recorded (`94ee7cd9` to `1eb76cdf`). | Defect discovery, decisions |
| 12:20 | Usage limit reset; the length of the pause before it is not recorded | Lost time |
| 12:23 to 13:07 | HOME-12 and the volume UI merged. Phone walk: B-223 entered. Windows master volume checked in a real window once the developer freed the PC. | Implementation, device verification |
| 13:11 to 13:42 | New requests: a second round of volume UI work (volume-ui2) and every Linux desktop for the volume (`5b20047a` to `52e55a2e`). The QA VMs were deleted by the developer. Sound audition; soft pluck approved (`e015797a`). | Scope added mid-run |
| 13:46 to 13:52 | Grid focus, sidebar and glow committed on their branches. Each implementer started a full interface suite in the background. | Implementation, then verification started |
| 13:52 to 13:53 | "Approaching 5 hour limit." Checkpoint `f5dac112`. **All five implementer sessions stopped while their full suites were running; no suite finished.** | Lost verification |
| 13:53 to 17:07 | No session | Lost time (3 h 14 m) |
| 17:07 to 17:37 | State checked; glow merged; 17 targeted classes: 94 tests, 1 failed (29 min) | Integration, verification |
| 17:37 to 18:02 | Collision: checked against the baseline, narrowed to the glow, fixed in the layout. `CollectionsUiTest` and `DownloadsRendersTest` reproduced and their causes found. Three tests written for Run 2 criteria, which found B-224 and B-225. | Defect correction, test correction, new tests |
| 18:03 | Records: tracker, VERIFICATION.md, checkpoint (4 commits) | Documentation |
| 18:04 to 18:52 | Gridfocus (27 min of tests), home12 (13 min), volume-ui2 (7 min) and sidebar merged | Integration, verification |
| 18:52 to 19:15 | Sidebar set (20 min); `FocusRoomTest` coverage for the column; sensitivity check | Verification, test coverage |
| 19:16 to 19:20 | Detekt; unused imports removed; full run started | Verification |
| 19:20 to now | Full run in progress. B-224 and B-225 fixes written in `homecrit`, not run. This audit. | Verification, implementation |

**Implementation against proving it.** Time per activity was not logged, so the split below is an estimate made from the session timestamps and the Gradle durations.

| Session | Active time | Implementation | Verification and integration | Decisions, devices, documentation |
| --- | --- | --- | --- | --- |
| First (09:29 to 13:53) | 4.4 h | About 3 h, led by implementers in parallel | About 0.5 h, and the five suites that were stopped | About 1 h: renders for decisions, device walks, the listening check, 17 documentation commits |
| Integration (17:07 to 19:30) | 2.4 h | About 0.3 h (5 product lines, the B-224/B-225 drafts) | About 1.9 h (Gradle busy 118 of 128 min) | About 0.2 h (5 documentation commits) |
| **Run 3** | **6.8 h** | **≈ 3.3 h (49 %)** | **≈ 2.4 h (35 %)** | **≈ 1.2 h (18 %)** |

By lines over all of Run 3, measured from `362f969b..HEAD`: product 2,543 added; tests 3,552; documentation 577.

## 4. Progress breakdown

### 4.1 Totals, counted once

| Figure | Value | Source |
| --- | --- | --- |
| Workstreams | 13 in the plan (P1, P2, H1, H2, S1, V, N, H3, C, 5, 6, 7, 8) | RUN-3-IMPLEMENTATION-PLAN.md |
| Phases | 4 (5 to 8), plus what was carried in | IMPLEMENTATION-PHASES.md |
| Records | 59 in Phases 5 to 8; 6 carried records with criteria of their own; 8 records carried in part | The same; RUN-3-RESEARCH.md, section 1 |
| Criteria in Phases 5 to 8 | 122 (Phase 5: 32; 6: 39; 7: 30; 8: 21) | FEATURE-INVENTORY.md |
| Criteria of the carried records | 39 (HOME-12: 7, HOME-10: 7, PLAY-16: 6, UX-29: 6, PLAY-17: 5, UX-30: 8) | FEATURE-INVENTORY.md, ACCEPTANCE-CRITERIA.md |
| Run 2 remediation | 50 criterion IDs in its tables; the file's text says 48 (132 − 84) | RUN-2-REMEDIATION.md |
| **Distinct total** | **211** (no ID appears in two groups) | Computed |

**Discrepancies found:**

- ACCEPTANCE-CRITERIA.md opens with "The 450 criteria", but it holds 468 rows. FEATURE-INVENTORY.md has 465.
- AC-PLAY-17-1 to -5 are in the inventory only. AC-UX-30-1 to -8 are in ACCEPTANCE-CRITERIA.md only; the inventory points to them.
- The remediation file says 48, but its tables list 50 IDs.
- **What is authoritative:** neither document holds every criterion, so the authoritative set is the union of the two, read by ID. The headline totals in both should be corrected.

### 4.2 Status of the 211

This is an assessment against the evidence recorded. "Met (automated)" means implemented and passing the targeted tests named in the records; it is final only when the full run currently in progress has finished green.

| Status | Count | Which |
| --- | --- | --- |
| Met, physical | 1 | AC-PLAY-17-1 (Windows round trip and an outside change, real window) |
| Met, automated, pending the full run | 22 | HOME-12: 6; PLAY-16-1 to -5; PLAY-17-4, -5; UX-30-1 to -7; AC-HOME-01-3 and AC-HOME-06-7 (tests pass; the remediation record is not yet updated) |
| Partly met or in progress | 11 | HOME-12-1 (the television look); PLAY-16-6; UX-29-1, -3, -6; PLAY-17-3; UX-30-8 (Fire TV capture); AC-HOME-11-1 (the phone only); AC-HOME-02-5, -6 and -06-10 (defects B-224 and B-225, fixes drafted) |
| Deferred | 3 | AC-PLAY-17-2 (native Linux, D-76); AC-SEARCH-07-8 (closed as not met, by decision D-65); AC-SEARCH-07-9 (Run 4) |
| Untouched | 174 | Phases 5 to 8: 122; HOME-10: 7; UX-29-2, -4, -5; Run 2 remediation: 42 |
| *of which blocked* | | Phases 5 to 8 depend in part on 13 pending decisions; Phase 6 also on equipment (D-38); Phase 8 also on D-37 and D-41. Several parts need no decision and could start: P5-A, 7a, PERF-02's measurement. |
| Need physical or external evidence | About 34 | A keyword reading of the criteria's text and "Where" column found 26 among the records, and the remediation file routes 8 to "device". This is an estimate. |
| Need the developer | 13 pending decisions; 4 remediation rows routed "decision"; B-218; the Windows library restore; the phone's release; the PC's availability; listening checks (UX-29 palette, B-203) | DECISIONS.md, the checkpoint |

### 4.2a Corrections of 2026-12-17

Read with 4.2 and 4.3; the figures above are left as they were written.

- **AC-HOME-06-7 was counted as met in error.** No test names it, and the remediation record has it as owed. It moves to untouched.
- **AC-HOME-02-5, -02-6 and -06-10 are met (automated).** B-224 and B-225 were fixed and their tests pass alone. The full interface suite is owed after the shared fixture's change (`8a06926a`). They move from "partly met" to met.
- **The 21 other criteria of "met, automated" are confirmed** by the consolidated regression of `fix/run3-regression` at `d74a194a`: 0 failures in 1,754 tests (VERIFICATION.md).
- **B-226 to B-228 were found and fixed in the same work.** No criterion was added; B-228 restores AC-UX-24-1, which the sidebar merge had broken.

Recomputed with the same weights and rules as 4.3. Engineering:
- Run 3's issues move from 0.7 to 0.85: B-224 to B-228 fixed; B-218 and B-221 open.
- The remediation tests move from 0.1 to 0.15: 4 of the 28 criteria met.

Delivery:
- The issues move from 0.4 to 0.5.
- The remediation tests from 0.05 to 0.1.

| Measure | Whole programme | Priority core |
| --- | --- | --- |
| A. Scope (25 met + 8 partly at half = 29 of 208; core 86) | **13.9 %** | **33.7 %** |
| B. Engineering (10.75 of 39; core 10.75 of 19) | **27.6 %** | **56.6 %** |
| C. Delivery readiness (6.4 of 40; core 6.4 of 20) | **16.0 %** | **32.0 %** |

**The headline counts are corrected** with dated notes in both documents. FEATURE-INVENTORY.md has 188 records and 465 criteria; ACCEPTANCE-CRITERIA.md has 468; the programme has 473 by ID. PLAY-17's 5 are in the inventory only, and UX-30's 8 in ACCEPTANCE-CRITERIA.md only. The 211 of this audit are unaffected: they are counted by ID.

**Whether Run 3 closes on its priority core is not decided.** Phases 5 to 8 stay in the whole-programme column until the developer decides.

### 4.3 Three measures

**Weights.** The plan gives effort only in "working sessions", and only for its first workstreams. I used its figures where it gives them and estimated the rest, as shown. No weight was chosen to move the result. The two estimates that matter most can be checked:

- Phases 5 to 8 are given 20 sessions, from the 26 parts their maps name, at about 0.75 session each.
- The issues found in Run 3 are given 2 sessions; glow, grid focus and the sound took about 1.5.

| Item | Weight | Basis | Engineering done | Delivery done |
| --- | --- | --- | --- | --- |
| P1 Back, Escape, fullscreen | 1 | Plan | 1.0 | 0.6 (Windows keyboard owed; Linux deferred) |
| P2 Volume indicator, and D-59's second round | 1 | Plan | 1.0 | 0.7 (Fire TV remote key, touch owed) |
| H1 HOME-12 | 1 | Plan | 0.9 (the editor by keyboard and controller off a television, D-70) | 0.5 (Fire TV order, New Episodes, editor by remote) |
| H2 HOME-11 | 1.5 | Plan, "1 or 2" | 1.0 | 0.4 (tablet, Fire TV) |
| V PLAY-17, with the Linux chain | 2.5 | Plan, "2 to 3" | 0.9 | 0.6 (native Linux deferred) |
| N UX-30 | 2 | Plan | 0.9 (the phone's landscape rail is an open question) | 0.5 (Fire TV look and frame capture) |
| S1 sounds | 1 | Plan | 0 | 0 |
| H3 HOME-10, B-216 | 2 | Plan | 0 | 0 |
| UX-29 palette, B-203, AC-UX-29-2 | 1 | Estimate | 0.3 | 0.2 |
| Issues found in Run 3 (B-217 to B-225) | 2 | Estimate | 0.7 | 0.4 |
| Remediation: the 28 criteria to be closed by a named test | 2 | Estimate | 0.1 | 0.05 |
| Remediation: the device and decision rows | 1 | Estimate | (no engineering) | 0.1 |
| C: Run 2's open builds | 2 | Estimate | 0 | 0 |
| Phases 5 to 8 | 20 | Estimate | 0 | 0 |

| Measure | Whole programme | Priority core (everything above except Phases 5 to 8) |
| --- | --- | --- |
| **A. Scope completion** (criteria met, unweighted; partly met counted at half; deferred left out of both sides) | 23 + 5.5 = 28.5 of 208 = **13.7 %** (11 % without the half credit) | 28.5 of 86 = **33 %** |
| **B. Engineering completion** (implementation and automated verification, weighted) | 10.35 of 39 = **26.5 %** | 10.35 of 19 = **54 %** |
| **C. Delivery readiness** (with devices and approvals, weighted) | 6.1 of 40 = **15.3 %** | 6.1 of 20 = **30.5 %** |

**What is done:**

- P1, P2, H1, H2, V and N are built and merged;
- glow and grid focus are built and merged;
- the open sound is built and approved;
- the Pad 7 walk is done;
- the Windows volume has been checked in a real window.

**What is in progress:**

- the full regression;
- the B-224 and B-225 fixes;
- the records of the merges.

**What is not started:** S1, H3, C, the UX-29 palette, the remediation tests (3 of 28 written), and all of Phases 5 to 8.

**What could move to another run without lowering quality:** Phases 5 to 8, by the plan's own "where to stop" rule. Whether to do so is the developer's decision.

## 5. Root causes of elapsed time

Each cause marked "Confirmed" below has evidence. Those not confirmed say so.

| # | Cause | Confirmed? | Evidence | Cost (estimate) |
| --- | --- | --- | --- | --- |
| 1 | **The programme is larger than one run.** Run 3 holds Phases 5 to 8 (122 criteria), the carried records and Run 2's remediation. | Confirmed | Plan, "Effort": Phases 5 to 8 are "several runs' worth"; "Where to stop" | This sets the percentage more than anything else |
| 2 | **Usage-limit stops.** One pause ended at the 12:20 reset. The stop at 13:53 lost 3 h 14 m and cut every running suite. | Confirmed | Session messages at 12:20 and 13:52; no commits between 13:53 and 17:07 | ≈ 3.2 h of calendar time, plus the redone verification |
| 3 | **Five full suites started at once at the session's end.** All were stopped and gave no counts. Running five UI JVMs at once on one PC is the contention that B-079 showed causes failures. | Confirmed | Five tasks stopped at 13:53; logs cut short; the checkpoint: "each started one in the background as the session ended" | Their machine time was lost; up to 2 h of verification redone in the integration session |
| 4 | **Heavy test classes repeated in each branch's targeted set.** The heavy classes (§7) ran again in each set; the four sets cost about 1.5 full runs. | Confirmed | Durations in the worktrees' results and the logs (§7) | ≈ 45 to 60 min more than one batch run, which is also what was asked: each branch tested before the next |
| 5 | **Test defects recorded as "flaky".** `DownloadsRendersTest` (a race on a fixed clock) and `CollectionsUiTest` (a wait that matched the button) were both recorded at Run 2's closure as "timing under load, passing alone". | Confirmed | RUN-2-CLOSURE.md, section D; VERIFICATION.md, "Run 3 integration, first steps" | ≈ 25 min of investigation; uncertain results in every full run until fixed |
| 6 | **Criteria credited without a test.** AC-HOME-02-5 and -6 were credited to `Hero.ADDED_DAYS`, which limits only the hero. The hero's focus case (06-10) was untested. | Confirmed | RUN-2-REMEDIATION.md rows; B-224, B-225 | Two product defects found only now; tests and fixes ≈ 1.5 h |
| 7 | **Scope added during the run:** B-217 to B-225, the second volume UI round, the Linux chain for every distribution, Home customisation and the Hidden Gems changes | Confirmed | Session messages 11:33 to 13:19; the commits | Most of the first session's capacity; S1, H3 and C not started. The requests were the developer's, and appropriate. |
| 8 | **A slow interface suite on one fork.** 1,056 `@Test` in `:ui`, one JVM, about one core used (B-079). The heaviest classes take 4 to 13 min each. | Confirmed | `ui/build.gradle.kts`; tracker B-079; §7 | Every full run takes most of an hour, or more |
| 9 | **The PC in use while suites run.** Another heavy application is running beside the current full run, with 2.5 GB of memory free. | Confirmed now; earlier runs not known | Process list at 19:27 | This run is slower; any timing-sensitive test is less reliable |
| 10 | **Waiting on device availability** | Partly | The phone was in use (Instagram) at the last check; the PC was freed at 12:48. The waits overlapped other work. | Small: other work went on meanwhile |
| 11 | **Duplicated implementer work** | Not found | One apparent double launch is the same session, replayed | None |
| 12 | **Coordinator overhead and documentation** | Partly | 28 of 71 commits are documentation but add only about 600 lines. The same results are written in up to four places: VERIFICATION.md, the tracker, the checkpoint and the remediation record. | Moderate: about 1 h over Run 3 (estimate) |
| 13 | **Integration conflicts or architecture** | Not a cause | There were no code conflicts. The one conflict was in the tracker document. Rework after the merges was 74 lines. | Small |

## 6. Five-branch integration assessment

| Branch, merge | Product lines (added/removed) | Test lines | New test classes | At the merge |
| --- | --- | --- | --- | --- |
| glow, `b0a8e44e` | 103 / 39 | 241 | `FocusGlowTest`, `FocusGlowRendersTest`, `FocusRoomTest` | 94 targeted tests, 1 failed: the Sources ring collision at 150 % |
| gridfocus, `1baceb78` | 194 / 4 | 171 | `GridFocusKeptTest` | A conflict in the tracker only; 80 tests, 0 failed |
| home12, `be6e1a39` | 238 / 28 | 492 | `HomeLayoutMigrationTest`, `NewEpisodesRowTest`, `HomeEditorUiTest`, `HomeNewEpisodesUiTest` | Library 470 tests, 0 failed (1 skipped); 55 UI tests, 0 failed |
| volume-ui2, `4ee0cb54` | 104 / 27 | 189 | `VolumeRendersTest` | 45 tests, 0 failed; desktop 226, 0 failed (44 skipped) |
| sidebar, `d0c3d1ce` | 43 / 37 | 250 | `SidebarLayoutTest`, `SidebarFrameCostTest`, `SidebarRendersTest` | `CollectionsUiTest` failed on the branch; after `b503dffd`, 85 tests, 0 failed |
| **Total** | **682 / 135** | **1,343** | **12** | |

**Rework after the merges:**

| Commit | Kind | Lines | Older than the merge? |
| --- | --- | --- | --- |
| `120b41ea` | Product defect (a ring's reach crossed a card's header) | 5 | Yes in its geometry (a 4 dp gap against a 6 dp reach); the glow made it visible to the audit |
| `392c3703` | Test defect (a race on a fixed clock) | 6 | Yes, older than Run 3 |
| `b503dffd` | Test defect (a wait that matched the button), and coverage the developer asked for (the column's focus room) | 60 | The wait, yes; the coverage replaces the obsolete exemption |
| `1e6d39f9` | Unused imports left by the glow and sidebar merges | 4 | No: added by the merges |

**What remains open from these branches:**

- **Fire TV:** the glow's look and frame cost.
- **Phone:** the walk, upright and on its side, for gridfocus.
- **HOME-12:** the editor by keyboard and controller off a television (D-70).
- **volume-ui2:**
  - the dark-frame renders after the last edge tweak are still to be looked at;
  - a purpose-drawn low-volume glyph;
  - touch on the overlay;
  - the real window.
- **Sidebar:**
  - the phone's landscape rail (a question for the developer);
  - the Fire TV frame capture.
- **All branches:** the full run.

**Regressions:**

- The glow's exposure of the collision, fixed.
- Four unused imports, three of them in `RefluxApp.kt`, removed.

No branch broke a behaviour that a test had pinned.

**Verdict.** The merging was efficient: clean, small, and in the planned order. The verification around it was not.

- **Where the time went:** most of it went on re-running heavy classes in each branch's set.
- **What it bought:** testing branch by branch did pin the collision to the glow at once, and that has value.
- **The cheaper way to the same confidence:**
  1. merge all five after review;
  2. run one full suite;
  3. bisect only a failure.
- **What made it costlier:** the first session's five full suites had produced nothing. Nothing from them could be reused, so every branch was re-tested from the beginning.

## 7. Regression cost analysis

**The heavy classes.** Durations come from the result files in the worktrees. The machine's load differed from run to run.

| Class | Time per run | Tests |
| --- | --- | --- |
| `FocusRoomTest` | 796 s (2 tests, glow worktree); now 5 tests | 5 |
| `CollisionAuditTest` | 226 to 459 s | 12 |
| `CollisionAuditDevicesTest` | 257 to 438 s | 18 |
| `HomeEntryMatrixTest` | 344 to 408 s | 10 |
| `HandheldControllerAuditTest` | 383 s | 12 |
| `ProfileWalkTest` | 181 to 263 s | 4 |
| `CardFocusTest` | 241 s | 5 |
| `VolumeUiTest` | 209 s | 14 |
| `MiniPlayerTest` | 151 to 168 s | 21 |

Each of these ran in two to five of today's targeted sets.

**The full suite:**

- On 2026-11-30 it ran 612 tests in four shards of 6.1 to 6.6 minutes each on this PC, about 25 minutes in all (CI-PERFORMANCE-AUDIT.md).
- It now has 1,056 `@Test` in `:ui`. Run 2's whole run was 985 tests.
- **Estimate:** 45 to 75 minutes alone on an idle PC. The present run had produced no result after 10 minutes, with another heavy application running beside it.
- **The other modules:** `:library:jvmTest` takes 2 to 2.5 minutes and `:desktop:app:test` about 1.5.
- **The current run:** no counts yet. They will be recorded when it ends, and no pass is claimed before then.

**`--rerun`:**

- It is right for a closing or post-merge run. It makes sure nothing is restored from Gradle's cache.
- For `:ui` it changes almost nothing after a change to `:ui`, because the inputs changed anyway.
- For `:library` and `:desktop:app` it costs about 3.5 minutes.
- Intermediate runs can leave it out, so Gradle skips modules whose inputs are unchanged.
- It is not what makes runs slow.

**Parallel execution:**

- B-079 found that two test JVMs on one machine caused failures: the `VisualSystemTest` leak, and the timing tests B-044, B-074 and B-077. Its S3 item says to fix these before sharding on one machine.
- Run 2's closure saw `LibraryBackupTest` fail under the load of other runs.
- **So: one UI JVM at a time on this PC for now.**
- The CI shard plan (`tools/ci/ui-test-shards.txt`) could run two shards at once only after a trial on an idle PC, compared against a single-fork run.

**What must stay sequential:**

- interface test tasks;
- runs that touch devices;
- anything with timing assertions.

**What need not:** reading, review, documentation, Git, and the compile-free work of investigation. `detekt` is cheap; it can run between suites.

**A strategy that keeps confidence without the cost:**

| When | What runs | About |
| --- | --- | --- |
| After a change | The classes that test what changed. Heavy audits only if focus, layout or the chrome changed. | 2 to 10 min |
| After a batch of merges | `:library` and `:desktop:app` first (4 min), then **one** full `:ui` run. A failure is reproduced alone three times before it is classified. | 50 to 80 min, once |
| Once per batch | `CollisionAudit*`, `HandheldControllerAuditTest`, `FocusRoomTest`, `HomeEntryMatrixTest`, `ProfileWalkTest` | Inside the full run |
| At the stage's close | `tools/fullrun.sh` and `./gradlew check`, both with `--rerun` | 1.5 to 2 h |
| Never | A full suite started near a session's end; more than one UI JVM at once; a full run while the PC is in use | |

## 8. Remaining-work inventory

Durations are active working time, estimated from today's measured rates. Machine time is given separately where it dominates.

| Task | Scope | Current state | Depends on | Kind | Estimate | Blocker | Evidence |
| --- | --- | --- | --- | --- | --- | --- | --- |
| **Full regression** | `:ui`, `:library`, `:desktop:app` on `1e6d39f9`; triage | Running since 19:20 | — | Automated test | 1 to 1.5 h machine, 0.5 to 2 h triage | PC load | §2 |
| **B-224** | Recently Added limited to seven days (D-23 dates unchanged) | Fix drafted, uncommitted, not run | The full run ending | Coding, test | 1 to 2 h (other Home tests may expect the old row) | — | `RecentlyAddedWindowTest` 0 of 5 before the fix |
| **B-225** | The hero holds while focus or a finger is on it | Fix drafted, uncommitted, not run | The same | Coding, test | 0.5 to 1 h | — | `HeroHoldTest` 1 of 2 failed before |
| Merge `test/run3-home-criteria` | With both fixes | Not done | The two above | Integration | 0.3 h | — | — |
| Other open bugs | B-221 (Fire TV lag), B-218 (selector, alternatives), B-216 (with H3), B-203 (listening) | Open | Fire TV; decisions | Coding, physical, decision | B-221: 1 h to measure, 2 to 6 h to fix; B-218: 1.5 h of renders | The developer, for B-218 and B-203 | Tracker |
| **Remediation by test** | 28 criteria (3 written) | Owed | — | Automated test | 6 to 10 h (today 3 tests found 2 defects; expect more) | — | RUN-2-REMEDIATION.md |
| Remediation by device | 8 criteria: DOWN-01 5 GB on phone and tablet, HOME-02-3, HOME-06-5, HOME-11-2, DOWN-12-1 | Owed | Devices free | Physical | 3 to 4 h | Phone in use; Pad 7 PIN | The same |
| Remediation by decision | HOME-01-5's reading, PROF-08 | Owed | — | Decision | Developer time | The developer | The same |
| Remediation records | 01-3 and 06-7 met; rows 02-2, 02-4, 02-5/-6 and 06-10 described wrongly | Not updated | — | Documentation | 0.3 h | — | §4.2 |
| **S1** | Menu sound volume, preview | Not started | — | Coding | 2 to 3 h | — | Plan |
| UX-29 palette | S3, S4; AC-UX-29-2 at 50 ms | Not started; open sound approved | A release-compiled build on the Fire TV | Coding, physical, listening | 2 h, plus the developer's ear; 1 h to measure | The developer listening | D-64, D-73 |
| **H3** | `Taste`, HOME-10, B-216 | Not started | H1 merged (done) | Coding | 5 to 8 h | — | Plan |
| **C** | DOWN-05, DOWN-11-3, DOWN-12-2, PROF-07-1/-2, PERS-01 | Not started | — | Coding | 8 to 12 h | — | Remediation, Plan |
| Fire TV window | Glow look and frame cost, Home order, New Episodes, editor by remote, grid bursts, B-221, AC-UX-29-2 | Owed; the installed build is old | The merged build installed | Physical | 2 to 3 h | The developer's TV time | Checkpoint |
| Phone window | Walk upright and on its side, Home layout, grid focus | Owed | The phone released | Physical | 1 h | The phone is in use | Checkpoint |
| Pad 7 | Repeat only where the merges changed the tablet: the sidebar column and the glow | B-209 passed | — | Physical | 0.5 h | PIN | Checkpoint |
| Windows desktop | volume-ui2 in a real window: wheel, corner indicator; scratch `LOCALAPPDATA` | Owed | PC free | Physical | 0.5 h | PC in use now | Checkpoint |
| Windows library restore | Restore the backup as instructed | Waiting | The developer's word | Operation | 0.25 h | Approval | Checkpoint |
| Linux | Native desktops on fresh VMs | Deferred to Beta 4's final testing (D-76) | Final testing | VM | 4 to 6 h then | VMs deleted | D-76 |
| **Phases 5 to 8** | 122 criteria; 26 parts in the maps | Not started | 13 decisions; equipment (D-38); D-37, D-41 | Coding, devices | 35 to 80 h (estimate, §10) | Decisions, equipment | Maps, DECISIONS.md |
| **Stage C** | The whole run: `fullrun.sh`, `check`, lint, detekt; the triage | Not started | Everything above | Automated test | 2 h machine, 1 to 3 h triage | — | Plan, Gates |
| Stage D | Run 4 research | Not started | Stage C | Research | 3 to 5 h | — | Brief |
| Stage E | Handoff, RUN-3-CLOSURE.md | Not started | Stage D | Documentation | 1 to 2 h | — | Plan |
| Criteria totals | Correct the 450 / 468 / 465 counts; PLAY-17 and UX-30 in both documents | Discrepancy | — | Documentation | 0.5 h | — | §4.1 |
| **Decisions** | 13 pending (D-26 to D-52); re-scoping Run 3; B-218; the phone's landscape rail | Open | — | Decision | Developer time, about 1 to 2 h | — | DECISIONS.md |

## 9. Revised execution strategy

1. **Close what is built before starting what is not.** Finish the regression, B-224, B-225, one device window per device and the records. Then close the priority core, or explicitly carry it on. Do not keep five workstreams half-verified.
2. **The coordinator:**
   - reviews and merges, and owns every full run and every device session;
   - does not implement beside implementers on the same files;
   - writes the records once per batch.
3. **Implementers:**
   - at most two or three at once, each holding files no one else holds (the plan's rule for `AppState.kt`, `PlaybackSession.kt`, `RefluxApp.kt`, `HomeScreen.kt`);
   - each gets one workstream, its map section, and the targeted test list;
   - each is told not to start full suites;
   - each hands back the classes it ran with their counts, and the heavy audits it did or did not run.

   Implementers can work in parallel on Phase 7's 7a, 7c, 7d, 7f and 7h (disjoint files, according to its map), on S1 beside H3, and on C beside anything outside the downloads and profiles files.
4. **Tests:** use the tiers in section 7, and merge reviewed branches as one batch before the one full run.
5. **Flaky tests:** reproduce alone three times before classifying. If a test fails alone, it is a defect in the test or the product, never "load". Record the classification once, with its runs. The known intermittents named in CLAUDE.md stay as they are.
6. **Devices:** prepare each device's checklist in advance, then ask the developer for one window per device. Today's Fire TV list is about 2 to 3 hours of checks. Never start device runs while a device is in use.
7. **Records:**
   - one place per fact: results in VERIFICATION.md, an issue's state in the tracker, a criterion's state in the remediation record or the inventory;
   - the checkpoint links to them rather than repeating them, and is updated at a session's end and at stage boundaries only.
8. **Session limits:** treat the usage limit as a hard boundary. Stop starting long runs about 45 minutes before it, commit, and write the checkpoint. Start the next session's full run when the PC is idle.
9. **Duplicate audits:** a result recorded with its commit and environment is not re-run unless the code it covers changed. The tracker's "Last updated" line and VERIFICATION.md's run IDs are what to check.

## 10. Completion forecasts

These are estimates. They are based on today's measured throughput:

- about ten workstream-equivalents of code in 4.4 hours;
- integration and verification about 0.7 h a workstream;
- about 6.8 active hours in 10 calendar hours.

For Phases 5 to 8 I applied a factor of 2 to 4: they are new subsystems (background work on three platforms, new sources, signed updates), not changes to existing screens.

**The priority core:** P1, P2, H1, H2, V, N, S1, the issues of Run 3, B-224 and B-225, and the remediation's tests, devices and decisions. Of these, S1, H3 and C are not started.

| | Optimistic | Realistic | Conservative |
| --- | --- | --- | --- |
| Active engineering | 8 h | 14 h | 22 h |
| Automated testing (machine) | 3 h | 5 h | 8 h |
| Physical verification | 5 h | 7 h | 10 h |
| User-dependent | 1 h of decisions; devices free when asked | Device windows over 2 days | Waits of days for the phone or the PC |
| **Calendar** | **1.5 days** | **2 to 3 days** | **4 to 5 days** |
| Critical path | Regression, then B-224 and B-225, then the Fire TV window | The same, then the remediation tests (they find defects) | The same, plus B-221's fix |
| Biggest uncertainty | How many defects the 25 remaining remediation tests find | The same | B-221 (Fire TV lag) has no known cause |

**The whole programme as scoped:** the above plus H3, C and Phases 5 to 8.

| | Optimistic | Realistic | Conservative |
| --- | --- | --- | --- |
| Active engineering | 45 h | 70 h | 110 h |
| Automated testing (machine) | 12 h | 20 h | 35 h |
| Physical verification | 12 h | 18 h | 28 h (Phase 5 asks for a day's soak on the phone and the tablet each) |
| User-dependent | The 13 decisions answered in one sitting; equipment at hand | Decisions over a few days; equipment within a week | Equipment (D-38) not obtained, so Phase 6's passthrough and HDR stay blocked |
| **Calendar** | **6 to 7 working days** | **9 to 12 working days** | **4 to 6 weeks** |
| Critical path | Decisions D-28 to D-30, then Phase 5 | The decisions, then Phase 5, then Phase 8 (D-37, D-41) | Equipment for Phase 6 |
| Biggest uncertainty | Phase 8's signing (D-41) | The same, and Emby's terms (D-31) | Equipment and outside terms |

## 11. Critical path and blockers

1. **The full regression.** It is running. Nothing is reported as passing until its counts are in.
2. **B-224 and B-225.** The fixes are drafted. Running and merging them closes three remediation criteria.
3. **The developer's decisions:**
   - the 13 pending decisions, which gate Phases 5 to 8;
   - whether Run 3 closes on its core;
   - B-218;
   - the phone's landscape rail;
   - the Windows library restore.
4. **Devices:**
   - the Fire TV window, with the merged build installed;
   - the phone, when it is released;
   - the PC, when it is idle.
5. **Equipment for Phase 6** (D-38).

## 12. Recommended immediate next actions

1. Let the full run finish. Record its counts and classify any failure: reproduce it alone, three times.
2. Run B-224's and B-225's tests, and the Home and hero classes, alone. Commit, then merge `test/run3-home-criteria`.
3. Correct the remediation record and the criteria totals: 0.5 h.
4. **The developer:** decide on re-scoping Run 3, and answer the 13 pending decisions in one sitting.
5. Install the merged build on the Fire TV, then run its prepared checklist in one window. Then the phone, when it is released.
6. Then S1 and C in parallel (disjoint files), and the remediation tests batch by batch, with one full run per batch.

## 13. Evidence and sources

- **Git:**
  - `git log 362f969b..HEAD`, with dates;
  - `git diff --shortstat` for each merge and fix;
  - `git status` of the main tree, `homecrit` and `coll`;
  - `git worktree list`.
- **Documents:**
  - RUN-3-CHECKPOINT.md;
  - RUN-3-STARTUP-HANDOFF.md;
  - RUN-3-RESEARCH.md (sections 1, 7, 8, 9);
  - RUN-3-IMPLEMENTATION-PLAN.md;
  - RUN-2-REMEDIATION.md;
  - RUN-2-CLOSURE.md (section D);
  - IMPLEMENTATION-PHASES.md;
  - FEATURE-INVENTORY.md;
  - ACCEPTANCE-CRITERIA.md;
  - DECISIONS.md ("Pending decisions");
  - BETA-BUG-TRACKER.md (B-079, B-219 to B-225);
  - docs/engineering/CI-PERFORMANCE-AUDIT.md;
  - `ui/build.gradle.kts`;
  - `gradle.properties`;
  - `tools/ci/ui-test-shards.txt`.
- **Logs:** this session's Gradle logs, with `BUILD … in` durations, and the JUnit result files in the worktrees, with per-class times.
- **Session records:** timestamps, implementer launches and stops, and the developer's messages in the two Run 3 session transcripts. They are not part of the repository.
- **The machine:** the process list and memory at 19:27, and a five-second CPU sample of the test JVM.

## 14. Limitations and unknowns

- **Time per activity was not logged.** The splits in section 3 are estimates from timestamps and Gradle durations.
- **The pause before the 12:20 reset** is of unknown length.
- **The criteria statuses in section 4.2** are this audit's reading of the records, and some records lag the code (AC-HOME-01-3, -06-7). "Met (automated)" waits for the full run.
- **Device and external-evidence counts** come from a keyword reading of the criteria. They are approximate.
- **Weights** for items the plan does not size are estimates, and are shown so they can be challenged. Changing Phases 5 to 8 from 20 to 30 sessions moves whole-programme engineering from 26.5 % to 21 %. The core's figures do not change.
- **The full run's counts** are not known at the time of writing.
- **Earlier runs:** whether the PC was in use during them is not known.
- **Forecasts** assume the developer's availability for devices and decisions, which this audit cannot predict.
