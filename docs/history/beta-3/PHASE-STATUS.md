> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Programme status

Live. Updated during every phase ([protocol](CLAUDE-EXECUTION-PROTOCOL.md)). The plan is [MASTER-PLAN.md](MASTER-PLAN.md).

**Last updated:** 2026-12-02 (Phase 3 accepted under the owner's delegation; Phase 4 prepared; **Beta 3 released** on the owner's word the same day)

**Programme closed (2026-12-02):** Beta 3 is qualified for beta distribution and its milestone complete, on the developer's decision ([BETA-3-QUALIFICATION-DECISION.md](BETA-3-QUALIFICATION-DECISION.md)). Rows below that wait on owner-dependent evidence stay as recorded, as optional follow-up. Next: RC 1 planning ([RC-1-PLAN.md](../../roadmap/releases/rc-1/README.md)), not started.

## Phases

| Phase | Content | Status | Evidence |
| --- | --- | --- | --- |
| 0 | Preparation and planning | **Complete** (2026-11-29; published, `6c3667f`) | This directory; the audit below |
| 1 | Group A: reliability, connectivity, playback, data integrity | **Complete**, owner-dependent rows carried (gate below) | Register, tracker, VERIFICATION.md "Beta 3 Phase 1", [review](PHASE-1-INDEPENDENT-REVIEW.md), [answers](PHASE-1-REVIEW-DISPOSITION.md) |
| 2 | Group B: controller, keyboard, focus, navigation, accessibility; with F-006, F-007, F-008 | **COMPLETE** (2026-12-01): every gate row met; the owner's acceptance and physical rows carried, as the gate allows (below) | [Closeout and handover](PHASE-2-CLOSEOUT-AND-REPOSITORY-HANDOVER.md) |
| 3 | Group C: visual quality, performance, desktop integration, test reliability | **ACCEPTED** (2026-12-02, delegated by the owner): limits named | [Closeout](PHASE-3-CLOSEOUT-AND-REPOSITORY-HANDOVER.md), [answers](PHASE-3-REVIEW-DISPOSITION.md) |
| 4 | Verification, regression, release readiness | **Prepared** (2026-12-02): the candidate built and verified, CI green on it. **Released 2026-12-02** on the owner's word; the owner accepted the installer, sounds and motion | [Phase 4 report](PHASE-4-REPORT.md), [runbook and its record](BETA-3-RELEASE-RUNBOOK.md#what-happened-2026-12-02) |

## Overall progress

| | Count |
| --- | --- |
| Personal issues | 19 |
| — closed with all acceptance evidence | 0 |
| — fixed in source by this programme | 12 (B2-001, 004, 005, 006, 007, 008, 013, 014, 016, 017, 018, 019) |
| Tracker issues in scope | 36 |

| Group | Phase | Personal issues | Closed | Implemented in source, acceptance open | Open by the owner's word | Blocked on evidence | Not started | Tracker issues |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| A | 1 | 8 | 0 | 6 (B2-003, 004, 005, 006, 008, 016) | 0 | 2 (B2-002 not reproduced, B2-012) | 0 | 10 |
| B | 2 | 7 | 0 | 4 (B2-009, 017, 018, 019) | 2 (B2-013, B2-014) | 1 (B2-015) | 0 | 12 |
| C | 3 | 4 | 0 | 4 (B2-001, 007, 010, 011) | 0 | 0 | 0 | 14 |
| **Total** | | **19** | **0** | **14** | **2** | **3** | **0** | **36** |

## Repository

**At the final audit (2026-12-02):** `origin/beta-3` `c54ba0b` plus the audit's documents commit (local); `origin/main` `4d795de` (the candidate `7113a04` and the publication record); tag `v0.9.0-beta.3` on `7113a04`; released `0.9.0-beta.3`. [The audit](BETA-3-FINAL-AUDIT-2026-12-02.md), [the handover](SESSION-HANDOVER-2026-12-02.md). The table below is as it stood during the phases.

| | |
| --- | --- |
| Branch | `beta-3`, equal to `origin/beta-3` when Phase 0 began, working tree clean, no stash, one worktree |
| Phase 0 base commit | `95ad3e9` |
| Latest verified commit | `662efc7` (full check 1,799, 0 failed, 41 skipped; Windows window suite 120, 0 failed, 18 skipped); the commits after it change documents only |
| Latest CI | **CI [46588997085](https://github.com/Rifaque/reflux/actions/runs/46588997085) on `662efc7`:** attempt 1, every job but the website's link check (github.com answered 503 four times; OD-21); attempt 2, that job alone: green; UI tests executed, 618 of 618. Rehearsal 46588996698 passed on attempt 1. CI 46578012985 on `e418408`, attempt 1: green (UI from the cache); rehearsal 46578013051: attempt 1 failed (a file Maven Central did not give), attempt 2 passed. Before it: CI [46398143898](https://github.com/Rifaque/reflux/actions/runs/46398143898) on `0bef988`, attempt 1: green, every job; rehearsal 46398144120 passed. CI 46441429932 on `6363c95`, attempt 1: green, every job; rehearsal 46441429941 passed. **CI [46479833689](https://github.com/Rifaque/reflux/actions/runs/46479833689) on `0ea72e5`, attempt 1: green, every job, 617 of 617 UI tests executed; rehearsal 46479833625 passed.** CI 46452552559 on `0b05e34`, attempt 1: green, every job; rehearsal 46452552652: attempt 1 failed (Maven Central, 429), attempt 2 passed |
| `main` | `0420a79`, an ancestor of `beta-3`; its last CI [45894716064](https://github.com/Rifaque/reflux/actions/runs/45894716064) failed on the secret scan, and its Windows libmpv run failed (OD-11) |
| Released | `0.9.0-beta.2` (tag `v0.9.0-beta.2`) |

## Open blockers

None stops Phase 1 from starting. Known **genuine dependencies** that will leave rows pending unless supplied:

| Dependency | Rows |
| --- | --- |
| Nothing Phone (2a) and the affected film | B2-012, B-088 |
| Xiaomi Pad 7, Fire TV attached | B2-010, B-094, B-096, physical walks |
| The owner's Ubuntu laptop | B2-003, 005, 006, 011 physical; B-104; B-101 |
| CachyOS (retired) | B2-003's reported environment |
| A Jellyfin server at two real addresses | B-003, part of B2-016 |
| A person with a physical controller; touchpads | B2-009, 013, 014, 015, 017 to 019 |

## Owner decisions and inputs needed

| ID | Decision or input | Needed by | Until answered |
| --- | --- | --- | --- |
| OD-1 | Lift the testing freeze of 2026-11-27 | — | **Answered 2026-11-29: lifted**, Phase 1 authorised within Group A's documented scope (DECISIONS.md) |
| OD-2 | B-103: should a second launch bring the first Reflux forward, or open a second? | Phase 3 | **Decided (the owner, 2026-11-30): bring the existing window forward** (DECISIONS.md; `SingleInstance`) |
| OD-3 | B2-009: should Start also shrink the tablet's and television's rail, or keep opening Sources there (today, by the 2026-11-24 decision)? What is a remote's equivalent, as Menu opens Quick View on a card? | Phase 2 | **Decided (the owner, 2026-12-01): rails and televisions keep opening Sources.** No remote's equivalent was asked for |
| OD-4 | B2-013, B2-014: what in B-085 and B-086 is incomplete; a reference picture if one is meant; is Done the required Enter? | Phase 2 start | Requirements as listed |
| OD-5 | B2-003: what stands for CachyOS acceptance now the machine is gone (existing records, Ubuntu, or a new Hyprland install)? | Phase 1 exit | Row pending |
| OD-6 | B2-012: the film, the phone, steps | Phase 1 | Emulator matrix only |
| OD-7 | B-084 and B-083/B-102: formal acceptance and release placement (open since 2026-11-25); the programme assumes both are in Beta 3 | Phase 1 exit, Phase 4 | Assumed in |
| OD-8 | Whether phase prompts approve pushing `beta-3` | Each phase's exit | **Answered for Phase 1 only (2026-11-29):** ordinary fast-forward pushes. Later phases need their own |
| OD-9 | A live check of two Jellyfin addresses (VERIFICATION.md's procedure) | Phase 4 | B-003 pending |
| OD-10 | When devices, the laptop, the desktop and the VM's sign-in are available | Each phase | Rows pending |
| OD-11 | `main`'s red CI: fixed by fast-forward at release, or before | Phase 4 | **Overtaken by the release (2026-12-02):** `main` fast-forwarded to the candidate and the record; its CI there: the final audit, B-123 |
| OD-12 | Play's closed test on Beta 1: upload Beta 2, or go to Beta 3 | Phase 4 | **Overtaken:** Beta 2 (90032) had been on Closed testing - Alpha since 2026-11-22; Beta 3 (90033) replaced it on 2026-12-02 (release/google-play.md) |
| OD-13 | B2-002, B2-004, B2-016: the film and VM used; film length, server resume settings, whether the second device was already running; which platforms and how many addresses | Phase 1 (helps, does not block) | Investigated without |
| OD-14 | Point CLAUDE.md and the tracker at this directory | — | **Done 2026-11-29**, at the closeout |
| OD-15 | Is Phase 1 the whole documented Group A, or three issues? | — | **Answered 2026-11-29: the whole group** |
| OD-16 | B-061: wait for a Compose release with a newer Skiko and report upstream (recommended), OpenGL on Windows, or accept | Phase 4 | Nothing changed |
| OD-18 | R8: a server slower than 1.5 s is not heard before Play: wait longer, move the playback when the answer comes, or accept | Phase 4 | 1.5 s, accepted as it is |
| OD-19 | R17: `keepEarly` keeps a place below the server administrator's minimum | Phase 4 | Kept |
| OD-20 | Phase 2's new UI tests do not fit the Ubuntu check's 75 minutes | Phase 2 | **Decided (the owner, 2026-11-30):** a dedicated Ubuntu job, sharded, every test and the 75 minutes kept; before B-106, whose hazard stays. CI-PERFORMANCE-AUDIT.md, section 11 |
| OD-21 | The website's link check gave up on github.com's 503s after 9 s | Phase 2 | **Decided (the owner, 2026-11-30):** asked again after 10, 30 and 60 s, only where the failure may pass. WEBSITE.md, "Checks" |
| OD-17 | B-108: which phase; a physical Linux check before any change | — | Investigating |

## Notes from Phase 0's research

- B2-008 is not Linux-only: one occurrence in the owner's Windows log on released Beta 2 (register).
- B-104's two listings in the owner's prompt were resolved to Phase 1; B2-001's Group A heading to Group C, as the owner's note says.
- No reassignment between groups is recommended.

## Handoff notes

**From Phase 1 (2026-11-29).**

- **B2-018:** Home at start no longer shows last session's "not connected"; a source's state is unknown until asked, and an availability change alone now redraws.
- **B-106:** `AppState.start()` forgets the remembered "unavailable" before it refreshes and watches. B-106 itself was not touched.
- **B2-007, B2-011:** `Main.kt` clips the Linux stage (`pictureClip`) and passes the dock's radius to `LinuxVideoShape`; Windows untouched.
- **B2-010, B-074:** write transactions begin immediately and wait up to 15 s. An 11,000-item scan holds the lock 0.7 to 1.5 s; `SearchPerformanceTest` as before within noise (one run each).
- **Phase 2:** `Controls.kt` changed only in `HoverLabel`.
- **B-095:** the 36 phone-emulator walks passed on clean data.
- **B-096:** `MainActivity` was not changed; `Media3Player.onTracksChanged` was.
- **Working copies on Windows:** `install-desktop-entry` is CRLF there, so three `LinuxDesktopEntryTest` cases fail in a container given that tree; from an LF checkout they pass. `.gitattributes` does not cover it. Not changed.
- **Risk seen, not touched:** `SerialWatchReporter` launches on the application's scope without catching.

## Phase 2 exit gate (2026-12-01): MET

| Gate (specification, section 15, and the owner's prompts) | Disposition | Evidence |
| --- | --- | --- |
| 1. Every scope issue has its record | **PASS** | Register and tracker (B-007 to B-010, B-025, B-042, B-085, B-086, B-090, B-091, B-095, B-096) |
| 2. B2-017, 018, 019 fixed with controls; automated; TV and tablet emulators | **PASS** | Home 60 of 60, cards 129 of 129 whole, on `662efc7` |
| 3. B2-013, 014 by walk; renders; the owner's acceptance given **or pending** | **PASS** (acceptance pending, as the row allows) | Harness and emulator walks; renders and pictures delivered before (register) |
| 4. B2-009 against its acceptance and OD-3 | **PASS** | OD-3 decided; tests for a rail, a television and a sidebar; three emulators |
| 5. B2-015: evidence and a recorded decision | **PASS** | No change without a recording |
| 6. B-090, B-095, B-096 attributed and fixed or dispositioned | **PASS** | B-090 reproduced, its cause proven, fixed (from the dock); B-095 fixed (test); B-096 Not Reproduced on emulators, Pad 7 pending |
| 7. Contracts; focus suites five times; full check; Linux window suite | **PASS** | 63 of 63 five times; contracts re-checked by the sixth and seventh readings; 1,799, 0 failed, 41 skipped, 160 of 160 tasks fresh; hosted, container and VM window suites |
| 8. Hosted CI on the final commit | **PASS** on `662efc7`, the last commit that changes code (attempt 2; attempt 1's one red job was github.com's 503). The documents' own commit: its run is named in the final message | 46588997085 |
| 9. Documents; link check; tree | **PASS** | Links 0 broken |
| Section 11, Windows: check, window tests, scripted controller | **PASS** | 120, 0 failed, 18 skipped, `662efc7`, physical |
| Section 11, Linux: container and Xvfb suites | **PASS** | Window suite 120, 0 failed, 16 skipped (from an export with Linux line ends); `core`, `design`, the engine and the focus suites 562, 0 failed, 1 skipped; hosted Xvfb window tests green too |
| Section 11, Linux: VM session walk | **PASS** (VM) | 18 of 18 classes in the GNOME session at 1920 × 1080 (`e418408` and `662efc7`); on `e418408`, a walk with the VM's own keyboard (first run, Home, Movies, a film, the dock, Back). No owner account is needed for it, and none was used |
| Section 11, Google TV, tablet, phone | **PASS** (emulators) | Every walk, `662efc7` |
| Section 11, accessibility | **PASS** (emulator, TalkBack; desktop test) | TalkBack 0 wrong; `DesktopAccessibilityTest` 5 of 5 on `662efc7` (Windows, the VM, the container) |
| Section 11, "if connected, attached, offered, present, or a person presses": Fire TV, Pad 7, controller, touchpad, laptop | **DEFERRED** (conditional in the specification; none was attached) | The owner's list in the handover |
| F-006, F-007, F-008 | **PASS** in source and tests; by hand, ear and eye **DEFERRED** to the owner's acceptance | [MOTION.md](../../product/MOTION.md), [SOUND.md](../../product/SOUND.md) |
| 100% display scale (B2-007, Phase 3's) | **DEFERRED**: the owner's display settings are not changed | Measured at 125% and 150% |
| Independent review | **PASS** | Seven readings ([answers](PHASE-2-REVIEW-DISPOSITION.md)): nothing Critical or High. Open: M1, M2, B-109 (Medium), Lows |

**Corrected here:** the closeout of `59b8ba5` said the VM's walk needed the owner's sign-in (it signs in by itself at boot; only a crash of its login had shut it out), and did not list the container suite, which had not been run.

## Phase 1 exit gate (2026-11-29, completed 2026-11-30)

| Gate (specification, section 15) | State |
| --- | --- |
| 1. Every issue has its record and a supported status | Met |
| 2. B2-008, B2-016, B2-004: proven, fixed, controls, Windows and emulator acceptance | Met: packaged 20 and 20 on Windows and on an Android emulator, two emulators, WAL stress, controls that fail |
| 3. B2-002 in the VM | Not Reproduced, counted (12 playbacks, 36 measurements); `mpv` alone, load and a device change need the owner's VM and film (carried by the owner's prompt of 2026-11-30, section 8) |
| 4. B2-003, 005, 006 on both renderers, the VM marked | Met (VM); B-100 fixed |
| 5. B2-012: emulator matrix | Met, a size change mid-stream excepted (skipped there); phone and film carried |
| 6. B-104, B-061, B-094, B-081, B-080 | Met; B-094 (Fire TV) and B-104's laptop carried |
| 7. Watched entries, full check, window suite | Met, below; Windows window tests not run (the desktop was the owner's) |
| 8. Hosted CI | Met: CI [46312922268](https://github.com/Rifaque/reflux/actions/runs/46312922268) on `72bc3dd`, attempt 1, every job and "All checks passed"; release rehearsal [46312922307](https://github.com/Rifaque/reflux/actions/runs/46312922307), attempt 1 |
| 9. Documents, links, clean tree | Met |
| Independent review (specification, sections 7 and 10) | **Done**: four readings by a reviewer that wrote none of it; 25 findings and 10 that followed, none Critical; every High and Medium in code fixed with a test that failed before. Run by a separate agent, not a person |

## History

| Date | Event |
| --- | --- |
| 2026-11-29 | Phase 0 started on `95ad3e9`; documents written |
| 2026-11-29 | Phase 0 audit passed: 14 documents; 19 IDs, none missing, duplicated or renumbered, the owner's text compared by script with the prompt (0 differences); groups consistent across register, plan and specifications; 36 in-scope and every other B-ID named by the owner present; every test, source file and commit cited exists; 17 sections in each specification; link check 0 broken; no product code changed. Two existing documents got a pointer (README.md, BETA-3-TESTING.md). Not pushed |
| 2026-11-29 | **Phase 0 closeout.** The owner lifted the freeze, authorised Phase 1 and the push of `6c3667f`. `git push origin beta-3`: fast-forward `95ad3e9..6c3667f`, verified with `git ls-remote` (`refs/heads/beta-3` = `6c3667fb735206ecab3cf07c9c33de0b6863fdb6`; `main` unchanged at `0420a79`). Audit repeated. Decisions recorded in a separate documentation commit, left local (the push authorisation names `6c3667f` only) |
| 2026-11-29 | **Phase 1** on the owner's prompt: `167b96c`, `b5b25cc`, `201af48`, `c8367ae`, `405f139`, `256bdb1`, `8491834`, `d4aa3ea`, `d1a5be9`, `7f28f7c`. Pushed fast-forward: `6c3667f..201af48` (with `3ddb387`, until then local), `201af48..7f28f7c` |
| 2026-11-30 | **Phase 1 completed** on the owner's prompt: acceptance run, reviewed, corrected (`563360c`, `89794ee`, `b3a9568`, `3c18a6e`). CI [46279853945](https://github.com/Rifaque/reflux/actions/runs/46279853945) on `d6158d6`: **attempt 1 failed** (the website's link check: three `github.com` pages answered 503; no website file had changed; 200 afterwards), attempt 2, failed jobs only, passed; rehearsal [46279853855](https://github.com/Rifaque/reflux/actions/runs/46279853855) passed. A transient outside Reflux, not a product fault |
| 2026-11-30 | **Phase 2 authorised** by the same prompt, with three additions (DECISIONS.md) |
| 2026-11-30 | **Phase 2**: `ec1d391` F-006, `b57c0fc` B2-017 to 019, `3ff8f6c` B2-013 and 014, `150baad` F-007, `14da951` F-008, `8e60318` and `6b3629b` the review's findings. Left off with the gate above |
| 2026-11-30 | Phase 3 source work on the owner's words of that evening ("dont stop until phase 3 completion") and, for B-106, an earlier prompt: `e0c1e6a`, `657be38`, `77a66bf`, `bdebfdd`, `ea43557`, `6311747`, `a41121a`, `af95fac`, `0ea72e5`. **Superseded the same night** by the owner's closeout prompt: finish Phase 2 only, then stop |
| 2026-12-01 | Phase 2 closed out at `59b8ba5`: final check, focus repeats, walks, sixth reading; **INCOMPLETE** (rows 4 and 7) |
| 2026-12-01 | Phase 2 finalised on the owner's mandate: OD-3 decided; B-110 fixed (`e418408`); the Windows window suite found B-090, proven and fixed (`662efc7`); VM walk, container, emulators, full check, focus, CI; seventh reading; **COMPLETE** |

## Next permitted action

**Phase 3's planning, when the owner asks for it.** Nothing in Phase 3 begins without the owner's explicit authorisation. The owner's non-blocking acceptance list is in the [closeout and handover report](PHASE-2-CLOSEOUT-AND-REPOSITORY-HANDOVER.md).
