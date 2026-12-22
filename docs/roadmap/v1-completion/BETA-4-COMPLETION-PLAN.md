# Beta 4 completion plan

**Status: approved by the developer, 2026-12-17 ([D-82](stage-1/DECISIONS.md)). Phase 1 (research and reconciliation) is this document and the [criteria register](BETA-4-CRITERIA-REGISTER.md). Phase 2 is under way with batches 2.1 to 2.4; 2.5 to 2.9 wait for their decisions.**

## 1. Objective

Finish `0.9.0-beta.4`: everything planned for 1.0 built, verified and released as Beta 4 ([programme index](README.md)). This plan replaces Runs 1 to 4 as the way the remaining work is organised. The run records stay as history: the run closures, [RUN-2-REMEDIATION.md](stage-2/RUN-2-REMEDIATION.md) and Run 3's checkpoint and handoff. They are not rewritten.

Two changes from the runs:
- **One inventory:** every criterion is tracked by its original ID in the [register](BETA-4-CRITERIA-REGISTER.md).
- **Full regressions only in Phase 3.** During implementation, checks are targeted.

## 2. Baseline (verified 2026-12-17)

| | |
| --- | --- |
| Integrated branch | `feat/beta-4-foundations` at `2f486834`: Runs 1 to 3's merged work, the regression fixes (`3212efea`) and H3 (`2f486834`) |
| Last full consolidated pass | `e9ee1068`, the regression fixes before H3: interface 1,061 tests, library 476 and desktop 226, 0 failed (VERIFICATION.md) |
| Running | The full interface suite on `2f486834`, started 14:32; its result is recorded when it ends |
| Not merged | S1, `feat/run3-sounds` (`e8dca4c1`, worktree `reflux-worktrees/s1`): written, not compiled |
| Branches not merged, by design | `proto/run3-previews` (renders, not for merge) and `rehearsal/1.0.0-rc.1` (RC 1 history). The `feat/beta-4-*` and `wip/*` branches' work is all on the integrated branch, as equivalent commits or combined. Checked commit by commit with `git cherry` and by the files each added |
| The developer's uncommitted work | `reflux-worktrees/coll`: 8 modified, 5 untracked files. Not inspected, not touched, not counted |
| Pushed, tagged, published | Nothing |

## 3. Where the criteria stand

From the [register](BETA-4-CRITERIA-REGISTER.md#totals), 473 distinct criteria:

| Group | Criteria |
| --- | --- |
| Complete (met at a closure, or physical) | 218 |
| Implemented, evidence still owed (targeted or consolidated tests pass; device, person or wider run owed) | 58 |
| Implemented, not adequately tested (no test names the criterion, or not compiled) | 29 |
| In progress or partial | 66 |
| Not started (72 of them researched in Run 3) | 95 |
| Deferred or superseded by decision | 2 |
| Blocked (push, CI, signing) | 5 |

The groups do not stand for percentages: the criteria differ greatly in size.

**What the reconciliation found:**

1. **Run 1's 11 unmet criteria were dropped from the records.**
   - Run 1's closure carried them into Run 2. Neither Run 2's closure nor its remediation lists them, and no later record has evidence for any of them.
   - They are back in the register as outstanding: AC-PERF-04-1, AC-PROF-09-2, AC-QA-01-1, AC-UPD-12-1, AC-UPD-12-2, AC-UX-22-1, AC-HOME-07-3, AC-UX-16-1, AC-UX-17-1, AC-UX-19-1 and AC-UX-24-3.
2. **Run 2's 48 against the remediation's 50.**
   - The closure's letters mark AC-HOME-01-5 and AC-HOME-06-5 as met, while its own notes explain both as not met. The remediation followed the notes.
   - The historical 84/35/11/2 is kept. Operationally both are outstanding.
3. **Criteria outside every run so far:**
   - Phase 9 (website, 14 criteria) and Phase 10 (convergence, 12);
   - DETAIL-06 (5), which is placed in Phase 10;
   - AC-SEARCH-07-9, placed in a "Run 4" that has no plan.
4. **The run plans' totals were too low.** Run 3's own estimate (211 criteria) left out Phases 9 and 10 and Run 1's orphans.
5. **Gate C4 conflicts with D-76.** [RELEASE-GATES.md](stage-3/RELEASE-GATES.md), C4, asks for Linux qualification in the Ubuntu VM. D-76 records that the QA VMs were deleted, with no recovery "during Run 3 or Run 4".
6. **Tracker entries that may be stale.** B-181 (phone episode list), B-183 (changing season) and B-205 (show opens at season 1) read "Not Started" or "Open", but Run 2 built the season sheet, the phone's episode rows and "the season being watched" (DETAIL-05-5, met). They need checking against the code, not closing on assumption.
7. **The headline counts.** The criteria file says 450 and holds 468; the inventory says 401 and holds 465; there are 473 in all. Both files now carry a dated correction.

### Phases 9 and 10: what each requirement is (D-82)

Each record was checked against its scope disposition in the inventory, Stage 1's decision of 2026-12-13 (everything planned for 1.0 is Beta 4) and [RELEASE-GATES.md](stage-3/RELEASE-GATES.md).

**Approved and needed by a gate:** these stay, as approved.

| Record | Approved | Gate that needs it |
| --- | --- | --- |
| SEC-05 | In 1.0 (Stage 1) | B4 |
| QA-03 | In 1.0 | C1 to C6 |
| QA-04 | In 1.0 | The seventeen criteria, "Beta 4 is measured against each" |
| UX-20, UX-21 | In 1.0 | Criterion 9 (accessibility) |
| WEB-13 | In 1.0; its deployment needs its own approval | D6 |
| DETAIL-06 | The developer's requirement, recorded 2026-12-15 (`98c32866`) | A1 |

**Approved, but their weight in Beta 4 is ambiguous:** these come to the developer.

1. **WEB-01 to WEB-12.**
   - They are the website redesign, in 1.0 since Stage 1.
   - Gate D6 asks only for "the website that describes Beta 4", and criterion 16 says the website's help "covers what Beta 4 changes; the final state belongs to 1.0".
   - Five of the twelve (WEB-01, -02, -04, -06, -07) wait on D-42's eleven questions.
   - AC-WEB-05-1 speaks of "the release candidate".
   - **Question:** is the whole redesign a condition of Beta 4, or does Beta 4 need only D6's describing website, with the redesign completed in the candidates?
2. **AC-LINUX-03-1** asks for a named 8BitDo controller walked on Windows and on *physical* Linux.
   - Linux's acceptance is the Ubuntu VM's (DECISIONS.md, 2026-12-04), and the controller is equipment D-38 has not bought.
   - **Question:** the physical-Linux half becomes the Ubuntu VM with the controller passed through, or a recorded limit.
3. **AC-QA-04-1** asks for each of the seventeen criteria's evidence "from the final build".
   - RELEASE-GATES.md says Beta 4 is measured against each, and leaves 7, 12, 16 and 17 open or in part for 1.0.
   - **Reading proposed:** for Beta 4, "the final build" is Beta 4's candidate, and the four are recorded as open.

**New scope:** none found. No requirement in Phases 9 and 10 was added after Stage 1 except DETAIL-06, which is the developer's own.

## 4. The four phases

### Phase 1: Research and reconciliation (this document)

**Deliverables:**
- this plan;
- the register;
- the historical reconciliation (section 3);
- the dependency map (section 6);
- the decisions (section 7);
- the risks (section 9).

**Ends at the developer's approval (gate G1).**

### Phase 2: Complete implementation

Batches in order; each batch's criteria are in the register by record. Every batch ends when each of its criteria is at level 7 or better (targeted tests pass), or is named with what it still needs.

| Batch | What | Criteria (by record) | Depends on | Decisions |
| --- | --- | --- | --- | --- |
| **2.1 Run 3 finish** | S1 compiled, tested, merged. UX-29's missing kinds given sounds or reasons (S3). AC-HOME-10-1's image requests (a recording client under the interface). Tests naming AC-HOME-10-6 and -7. B-216 closed against its tests (D-81) | UX-29-1, -2, -4; HOME-10-1, -6, -7; B-216 | the running suite | none (D-64, D-77 to D-81 approved) |
| **2.2 Named-test debt** | A test for each criterion that is built but named by no test. The Run 1 desk items: the gallery, typography, the table of states, review sheets | Run 2's 23 at level 6 (LIB-09-1, HOME-02-2, -02-4, -06-7, SEARCH-02-3, -07-2, -07-3, -07-6, DETAIL-01-4, -04-2, -04-4, DOWN-03-1, -03-2, -04-1, -06-2, -12-3, PROF-04-1, -05-2, -06-1, -07-3, -10-1, PERS-02-1, HOME-08-1); HOME-07-3, UX-16-1, UX-17-1, UX-19-1, UX-22-1 | none | none |
| **2.3 Downloads and profiles** (Run 3's workstream C, never started) | The download and profile builds Run 2 left open | DOWN-05-1, -2; DOWN-11-3; DOWN-12-2; DETAIL-04-3; PROF-07-1, -2; PERS-01-1, -2; PROF-08-1, -2 after its decision | none | PROF-08; D-54 (automatic downloads) |
| **2.4 Pages** | DETAIL-06 (the episode page's side room). B-218, after alternatives are shown. The tracker check of B-181, B-183 and B-205. B-186 to B-188 (the "smart" gaps). B-221 (lag on the Fire TV) | DETAIL-06-1 to -5; HOME-01-5 after its reading | 2.2 | B-218's design; AC-HOME-01-5's reading |
| **2.5 Monitoring and notifications** (Phase 5) | SEC-02 and the engine first, then each system, then notifications | Phase 5's 32 | 2.3 (downloads' events) | D-28, D-29, D-30 |
| **2.6 Playback depth** (Phase 6) | PLAY-14 first (it gates the rest). Media keys and system controls. Subtitles. Passthrough and HDR need equipment | Phase 6's 39 | equipment for PLAY-01, -02, -03 (D-38) | D-26, D-27, D-38 |
| **2.7 Sources and system integration** (Phase 7) | SEC-04 first. SRC-08 and SRC-10, which need no decision. Emby, DLNA and Plex Home after their gates. PERF-02 and -03 | Phase 7's 30 | SEC-04 before SRC-06, SRC-08, NOTIF-08 | D-31, D-34, D-36, D-39, D-52 |
| **2.8 Updates** (Phase 8) | SEC-03 and UPD-01 first, then each platform | Phase 8's 21 | the release key's custody | D-37, D-41 |
| **2.9 Website** (Phase 9) | WEB-01 to WEB-12 | Phase 9's 14 | the product's pictures (after 2.4 to 2.8) | D-42 |
| **2.10 Convergence work** (Phase 10, its building part) | UX-20, UX-21 and LINUX-03's refinements; SEC-05's review | the building part of Phase 10's 12 | everything above | D-38 (controllers) |

2.1 to 2.4 need no new product decision except those named, and can start on approval. 2.5 to 2.9 each open only when their decisions are taken; until then they are blocked, not dropped.

**Testing during Phase 2** (no full regression):

- **After each change:** compile what changed, its own test classes, and the classes of the screens it touches. One Gradle process at a time; never two interface test processes at once.
- **A change to a shared piece** (the shell, navigation, Home's rules, the database, migrations): the classes that cover that piece too.
  - Migrations: a test of each upgrade path before the batch closes.
- **Detekt's gate** (`detektMetadataMain` and `detekt`) at the end of each batch.
- **A failure found by a targeted run** is fixed before dependent work goes on.
  - It is called intermittent only after three runs of it alone.
- **Evidence:** each batch's commands, counts and times are recorded in VERIFICATION.md under the batch's name.

### Phase 3: Consolidated verification

Starts when Phase 2's batches are done or each remaining criterion has a recorded reason.

1. **One consolidated automated pass, on one commit:**
   - `:ui:jvmTest`, `:library:jvmTest`, `:desktop:app:test`;
   - the rest of `./gradlew check` (core, design, sources, Android unit tests, mpv, CLI);
   - Detekt, the dependency and licence checks, the website's checks;
   - one after another.
2. **If something fails:**
   - reproduce it alone and classify it;
   - fix it, and run its targeted tests;
   - rerun only the suite it belongs to;
   - the final gate is one clean consolidated pass on the candidate commit.
3. **Android:** the instrumented tests on the debug build. Phone and tablet physical; Google TV on the emulator, called that.
4. **Physical walks**, grouped so each device is used once, with the developer's agreement for each:
   - **Fire TV Stick 4K Plus:**
     - the glow (B-219, B-220) and Home's order and New Episodes;
     - the Home editor by remote (AC-HOME-03-4, AC-HOME-12-1);
     - the hero held by remote (AC-HOME-06-10);
     - B-221's lag;
     - the 50 ms sound measure (AC-UX-29-2) on a release-style build;
     - the rail's frame cost (AC-UX-30-8);
     - PLAY-16-6;
     - a whole walk by remote.
   - **Nothing Phone (2a):**
     - the outstanding walk (B-209, B-211, B-212, B-223);
     - Home's layout and editor;
     - downloads with the screen off (AC-DOWN-01);
     - HOME-11's start;
     - PERF-04;
     - the two-profile walk (PROF-09).
   - **Xiaomi Pad 7:**
     - HOME-11-2 (its PIN, given by the developer for the session);
     - downloads (AC-DOWN-01);
     - PERF-04, PROF-09;
     - anything Phase 2 changed on its layouts.
   - **Windows (the developer's computer, when free):**
     - volume in a real window (PLAY-17-3);
     - the keyboard in fullscreen (B-208);
     - a start after power-on (WIN-01);
     - the window tests;
     - an installed Beta 3 updated to Beta 4 (UPD-12);
     - the scratch data folder always.
   - **Linux:** as D-76 and the decision on gate C4 say (section 7).
5. **Migrations and recovery:**
   - Beta 3's library opened by Beta 4 on every platform;
   - an interrupted migration;
   - the way back from the backup (QA-01, UPD-09).
6. **Performance:**
   - PERF-01 and PERF-04 against their earlier figures;
   - D-39's targets;
   - HOME-11's 1.5 s on phone, tablet and Fire TV.
7. **The register brought to its final levels.** Every criterion is at 9 or 10, or carries a decision that accepts it otherwise.

**Phase 3 exit (gate G3):**
- one consolidated automated pass on the candidate commit, with nothing skipped that [TEST-STRATEGY.md](stage-3/TEST-STRATEGY.md) requires;
- every device walk recorded;
- no open blocker or critical issue;
- every criterion either met or carrying a developer's decision;
- release gates A and B of [RELEASE-GATES.md](stage-3/RELEASE-GATES.md) satisfied.

### Phase 4: Release readiness

The existing [release gates](stage-3/RELEASE-GATES.md), C and D, are this phase's checklist:

- **Version and numbers:** `0.9.0-beta.4` and the version numbers above Beta 3's (D1, D3).
- **The candidate:** a signed candidate built on `beta-4` from the approved commit, with its checksums recorded (D2). This needs the push and merge approvals.
- **Installation and upgrade:** on every platform (B3, C1 to C5).
- **Notes:** changelog, tester notes, known issues; what could not be proven named (A4, D1).
- **Licences and notices** (D4).
- **Stores' forms:** data safety, foreground service, permissions (D5). The developer checks them in the consoles.
- **The website:** ready, and deployed only with the release (D6, WEB-13).
- **The way back:** how to stop the distribution and what testers do (D7).
- ~~A week on the developer's devices without a new critical fault (B6).~~ This is 1.0's, not Beta 4's ([D-94](stage-1/DECISIONS.md#decisions), 2026-12-22).
- **The developer's approval of publication** (D8). Merge to `main`, the tag, the stores and the website are each a separate approval.

Passing tests does not authorise release; only gate D8 does.

## 5. What remains, by kind

- **Run 2's obligations still outstanding:** 46 of the remediation's 50.
  - Four have been met by automated tests since: AC-HOME-01-3, AC-HOME-02-5, AC-HOME-02-6 and AC-HOME-06-10. AC-HOME-06-10 still owes its check by remote on the Fire TV.
  - In the register, they are the rows with `Run 2` below level 8.
- **Run 3's workstreams unfinished:**
  - S1 (written, not compiled);
  - UX-29's S3 and S4 (kinds and the palette, S4 by ear);
  - C (not started);
  - H3's AC-HOME-10-1 image evidence;
  - every device check of P1, P2, H1, H2, V and N (section 4, Phase 3);
  - Phases 5 to 8 (not started).
- **What "Run 4" held that is still needed:**
  - AC-SEARCH-07-9 (layouts for episode results at six sizes);
  - the device checks and polish its one record names;
  - Run 3's Stage D (Run 4 research) has no content.

  Everything else that would have been Run 4's is in Phase 2's batches above.
- **The remaining scope:** every register row below level 10, apart from the 2 deferred: 253 criteria across all batches, plus the open issues listed in the tracker.

## 6. Dependencies

- 2.1 waits only for the running suite.
- 2.2 can run beside 2.3 and 2.4: they touch different files, so separate branches.
- 2.5 needs SEC-02 before BG-01, and downloads' events (2.3) for NOTIF-03.
- 2.6: PLAY-14 before PLAY-01, -02, -03, -08, -13 and PERS-04; PLAY-01 to -03 also need equipment.
- 2.7: SEC-04 before SRC-06, SRC-08 and NOTIF-08; SRC-05 and SRC-07 after D-31's terms check; SRC-10 with D-36.
- 2.8: SEC-03 and UPD-01 before UPD-02 and UPD-03; WIN-02 after D-41.
- 2.9 after the product's look settles (2.4 to 2.8).
- Phase 3 after Phase 2. Phase 4 after gate G3.
- **Physical checks** depend on the developer freeing each device.
- **CI, signed candidates and gates B2 and D2** need a push, which needs approval.

## 7. Decisions for the developer

**For this plan (gate G1): taken 2026-12-17 (D-82).**

- Decision 1 is approved.
- Decision 2: approved requirements of Phases 5 to 10 stay. What is new or ambiguous in Phases 9 and 10 comes back to the developer.
- Decision 3: approved.
- Decision 4: the text is reworded to B-210's rule, and the behaviour is kept.
- Decision 5: AC-SEARCH-07-9 moves to Batch 2.4.
- Decision 6: gate C4 stands, with a clean Ubuntu QA VM in Phase 3.

The original questions:

1. **Approve the four-phase programme** and this register as the one status record. The runs stay as history.
2. **Beta 4's scope.** Confirm that all of Phases 5 to 10 belong to Beta 4, as the programme index says ("everything planned for 1.0"). The alternative is to name which records move to a later beta or to the release candidates. This is the largest single factor in the remaining time.
3. **Run 1's 11 orphaned criteria:** confirm they are outstanding and placed as section 4 places them (2.2 and Phase 3).
4. **AC-HOME-01-5:** whether B-210's rule (a show in Latest takes none of its two rows) meets it, or the criterion's text changes.
5. **AC-SEARCH-07-9:** its place, now that "Run 4" is not a plan.
6. **Gate C4 against D-76:** how Linux is qualified for Beta 4 without the QA VMs. A new VM, a physical machine, or an accepted gap.

**Before their batches:**

7. **For 2.5 to 2.9:** the pending decisions D-26 to D-31, D-33 to D-39, D-41, D-42, D-52 and D-54 (DECISIONS.md, "Pending decisions"). D-24 and D-25 are pending too, but their recommendations are what Run 2 built; confirm them.
8. **AC-PROF-08:** its decision (Run 2: "decision").
9. **B-218:** the library selector. Alternatives are shown before any redesign, as already agreed.
10. **AC-UX-29-5:** whether "over audio that plays" includes other applications' audio (not detected today), or Reflux's own.

**Standing approvals Phase 3 and 4 will need:**

11. **A push,** for CI (AC-QA-01-1, AC-SEARCH-04-1, gate B2).
12. **Signing** (AC-UPD-12-1, gate D2).
13. **Equipment** (D-38): a receiver, an HDR display, controllers.

**Not a decision, but yours:** `reflux-worktrees/coll`'s uncommitted work. Whether it belongs in Beta 4 is not known to this plan.

## 8. Approval gates

| Gate | When | What |
| --- | --- | --- |
| G1 | End of Phase 1 | This plan, the register, decisions 1 to 6 |
| G2 | Before each of batches 2.5 to 2.9 | Its decisions |
| G3 | End of Phase 3 | The verification result, and every accepted gap |
| G4 | End of Phase 4 | Publication (gate D8), with merge, tag, stores and website each approved on its own |

## 9. Risks and blockers

- **Scope.** Phases 5 to 10 hold 148 criteria, most not started. By Run 3's plan, Phases 5 to 8 alone are about 20 working sessions.
- **Decisions.** 19 pending decisions gate 2.5 to 2.9. Until they are taken, those batches cannot start.
- **Equipment.** PLAY-01 to -03 and controller criteria cannot be met without D-38's equipment. Their gap must then be named (gate A4).
- **Devices.** Every physical check waits for the developer's device. One walk per device in Phase 3 keeps those requests few.
- **Linux.** No Linux desktop exists for checks since D-76.
- **CI.** Nothing is pushed, so gates B2 and D2 and five criteria cannot move.
- **Machine resources.** Full interface runs take 75 to 90 minutes, and are stopped by low memory with other programs open. Phase 2's testing policy and Phase 3's grouping are meant to need few of them.

## 10. Next actions

1. **Record the result of the full interface suite on `2f486834`** when it ends.
2. **The developer reviews this plan and the register, and decides 1 to 6 (G1).**
3. On approval, batch 2.1:
   - S1's compile and tests, then merge;
   - S3;
   - AC-HOME-10-1's image evidence;
   - AC-HOME-10-6 and -7's tests.
4. Then 2.2, 2.3 and 2.4, each on its own branch. 2.5 onward as their decisions arrive.
