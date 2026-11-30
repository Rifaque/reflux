# Programme status

Live. Updated during every phase ([protocol](CLAUDE-EXECUTION-PROTOCOL.md)). The plan is [MASTER-PLAN.md](MASTER-PLAN.md).

**Last updated:** 2026-12-01 (Phase 2 closed out INCOMPLETE; stopped on the owner's word)

## Phases

| Phase | Content | Status | Evidence |
| --- | --- | --- | --- |
| 0 | Preparation and planning | **Complete** (2026-11-29; published, `6c3667f`) | This directory; the audit below |
| 1 | Group A: reliability, connectivity, playback, data integrity | **Complete**, owner-dependent rows carried (gate below) | Register, tracker, VERIFICATION.md "Beta 3 Phase 1", [review](PHASE-1-INDEPENDENT-REVIEW.md), [answers](PHASE-1-REVIEW-DISPOSITION.md) |
| 2 | Group B: controller, keyboard, focus, navigation, accessibility; with F-006, F-007, F-008 | **INCOMPLETE**: engineering done, gate rows 4 and 7 not met (below); stopped | [Closeout and handover](PHASE-2-CLOSEOUT-AND-REPOSITORY-HANDOVER.md) |
| 3 | Group C: visual quality, performance, desktop integration, test reliability | **Stopped by the owner (2026-11-30).** Some of its source work was done before, on the owner's earlier words, and pushed; nothing further without authorisation | Tracker B-044, B-077, B-089, B-103, B-106, B-107; register B2-001, 007, 010 |
| 4 | Verification, regression, release readiness | **Not Started** | — |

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

| | |
| --- | --- |
| Branch | `beta-3`, equal to `origin/beta-3` when Phase 0 began, working tree clean, no stash, one worktree |
| Phase 0 base commit | `95ad3e9` |
| Latest verified commit | `efd152a` (full check 1,798, 0 failed, 41 skipped), which differs from `0ea72e5` (hosted CI green) in documents only |
| Latest CI | CI [46398143898](https://github.com/Rifaque/reflux/actions/runs/46398143898) on `0bef988`, attempt 1: green, every job; rehearsal 46398144120 passed. CI 46441429932 on `6363c95`, attempt 1: green, every job; rehearsal 46441429941 passed. **CI [46479833689](https://github.com/Rifaque/reflux/actions/runs/46479833689) on `0ea72e5`, attempt 1: green, every job, 617 of 617 UI tests executed; rehearsal 46479833625 passed.** CI 46452552559 on `0b05e34`, attempt 1: green, every job; rehearsal 46452552652: attempt 1 failed (Maven Central, 429), attempt 2 passed |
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
| OD-3 | B2-009: should Start also shrink the tablet's and television's rail, or keep opening Sources there (today, by the 2026-11-24 decision)? What is a remote's equivalent, as Menu opens Quick View on a card? | Phase 2 | Verified as today's decision |
| OD-4 | B2-013, B2-014: what in B-085 and B-086 is incomplete; a reference picture if one is meant; is Done the required Enter? | Phase 2 start | Requirements as listed |
| OD-5 | B2-003: what stands for CachyOS acceptance now the machine is gone (existing records, Ubuntu, or a new Hyprland install)? | Phase 1 exit | Row pending |
| OD-6 | B2-012: the film, the phone, steps | Phase 1 | Emulator matrix only |
| OD-7 | B-084 and B-083/B-102: formal acceptance and release placement (open since 2026-11-25); the programme assumes both are in Beta 3 | Phase 1 exit, Phase 4 | Assumed in |
| OD-8 | Whether phase prompts approve pushing `beta-3` | Each phase's exit | **Answered for Phase 1 only (2026-11-29):** ordinary fast-forward pushes. Later phases need their own |
| OD-9 | A live check of two Jellyfin addresses (VERIFICATION.md's procedure) | Phase 4 | B-003 pending |
| OD-10 | When devices, the laptop, the desktop and the VM's sign-in are available | Each phase | Rows pending |
| OD-11 | `main`'s red CI: fixed by fast-forward at release, or before | Phase 4 | Left as it is |
| OD-12 | Play's closed test on Beta 1: upload Beta 2, or go to Beta 3 | Phase 4 | Left as it is |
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

## Phase 2 exit gate (as of 2026-12-01): NOT MET (rows 4 and 7; the owner's rows pending)

| Gate (specification, section 15, and the owner's prompt) | State |
| --- | --- |
| 1. Every scope issue has its record | Yes, personal issues and tracker (B-007 to B-010, B-025, B-042, B-085, B-086, B-090, B-091, B-095, B-096) |
| 2. B2-017, 018, 019 fixed with controls; automated; emulators | Met: three emulators, 60 of 60 entries, 129 of 129 cards whole, pictures looked at; a television's hints over a card found there and fixed. A device is the owner's |
| 3. B2-013, 014 by walk; renders; the owner's acceptance | Walked in the harness and on three emulators; **the owner's look pending** (the PIN pad stands over its field) |
| 4. B2-009 | **Not met as written:** verified by its tests and on three emulators against today's decision, but **OD-3 has no answer**; a pressed button pending |
| 5. B2-015 | Evidence of the toolkit; decision recorded: **no change without a recording**, the owner's |
| 6. B-090, B-095, B-096 | Dispositioned: B-090 Not Reproduced (30 of 30 without a window manager; 4 of 4 valid runs in the VM's GNOME session, 26 void as the VM froze); B-095 fixed (test), walked again; B-096 Not Reproduced on emulators, **Pad 7 pending** |
| 7. Contracts, five green repeats of the focus suites, full check | **Not met in full.** Full check 1,798, 0 failed, 41 skipped (none cached); focus 62 of 62 five times; contracts re-checked by the sixth reading (but for what it did not re-read); the Linux window suite green on hosted CI. **Missing** (with section 11): the VM session walk (the VM froze; its sign-in is the owner's); the Windows window suite in full after `0ea72e5` (needs the owner's go-ahead), where `FirstRunTest` fails (B-110) |
| 8. Hosted CI | **Green on `0ea72e5`** (46479833689), attempt 1, every job; before it on `178371b`, `0bef988`, `6363c95`, `0b05e34`, `0dc6452`. Earlier reds, each attributed: `f83521d`, `11ea7c6`, `eedbcca` (VERIFICATION.md) |
| 9. Documents | Corrected after the sixth reading; link check 0 broken (2026-12-01) |
| F-006 | Done: off by default, kept both ways, tests; no controller in hand |
| F-007 | Done in source; **nobody has listened** |
| F-008 | 30 routes audited, 16 changed, motion language written ([MOTION.md](../../product/MOTION.md)); **nobody has judged it by eye** |
| Independent review | Six readings ([report](PHASE-2-INDEPENDENT-REVIEW.md), [answers](PHASE-2-REVIEW-DISPOSITION.md)). The sixth (`efd152a`): nothing Critical or High, Phase 2's product code accepted. Open: B-109 (Medium, older than Phase 2), M1 and M2 (Medium, B-103, Phase 3), Lows |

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
| 2026-12-01 | Phase 2 closed out: final check, focus repeats, walks, sixth reading; **INCOMPLETE** |

## Next permitted action

**None without the owner's explicit authorisation.** Phase 2's open rows and the owner's list are in the [closeout and handover report](PHASE-2-CLOSEOUT-AND-REPOSITORY-HANDOVER.md). Phase 3 must not go on.
