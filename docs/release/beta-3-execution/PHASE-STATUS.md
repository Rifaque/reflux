# Programme status

Live. Updated during every phase ([protocol](CLAUDE-EXECUTION-PROTOCOL.md)). The plan is [MASTER-PLAN.md](MASTER-PLAN.md).

**Last updated:** 2026-11-29 (Phase 0 closeout)

## Phases

| Phase | Content | Status | Evidence |
| --- | --- | --- | --- |
| 0 | Preparation and planning | **Complete** (2026-11-29; published, `6c3667f`) | This directory; the audit below |
| 1 | Group A: reliability, connectivity, playback, data integrity | **Not Started**; authorised to begin by the owner (2026-11-29) on its own prompt | DECISIONS.md, 2026-11-29 |
| 2 | Group B: controller, keyboard, focus, navigation, accessibility | **Not Started** | — |
| 3 | Group C: visual quality, performance, desktop integration, test reliability | **Not Started** | — |
| 4 | Verification, regression, release readiness | **Not Started** | — |

## Overall progress

| | Count |
| --- | --- |
| Personal issues | 19 |
| — closed with all acceptance evidence | 0 |
| — fixed or reproduced by this programme | 0 |
| Tracker issues in scope | 36 |

| Group | Phase | Personal issues | Closed | Implemented in source, acceptance open | Open by the owner's word | Blocked on evidence | Not started | Tracker issues |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| A | 1 | 8 | 0 | 2 (B2-003, B2-005) | 0 | 1 (B2-012) | 5 (B2-002, 004, 006, 008, 016) | 10 |
| B | 2 | 7 | 0 | 1 (B2-009) | 2 (B2-013, B2-014) | 0 | 4 (B2-015, 017, 018, 019) | 12 |
| C | 3 | 4 | 0 | 2 (B2-010, B2-011) | 0 | 0 | 2 (B2-001, 007) | 14 |
| **Total** | | **19** | **0** | **5** | **2** | **1** | **11** | **36** |

## Repository

| | |
| --- | --- |
| Branch | `beta-3`, equal to `origin/beta-3` when Phase 0 began, working tree clean, no stash, one worktree |
| Phase 0 base commit | `95ad3e9` |
| Latest verified commit | `95ad3e9` (hosted CI below). Phase 0 ran no tests |
| Latest CI | CI [45904784390](https://github.com/Rifaque/reflux/actions/runs/45904784390) on `95ad3e9`, attempt 1: every job and "All checks passed" green. Release rehearsal [45904784242](https://github.com/Rifaque/reflux/actions/runs/45904784242): green (the two draft jobs skipped, as in every rehearsal) |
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
| OD-2 | B-103: should a second launch bring the first Reflux forward, or open a second? | Phase 3 | Documented as open |
| OD-3 | B2-009: should Start also shrink the tablet's and television's rail, or keep opening Sources there (today, by the 2026-11-24 decision)? What is a remote's equivalent, as Menu opens Quick View on a card? | Phase 2 | Verified as today's decision |
| OD-4 | B2-013, B2-014: what in B-085 and B-086 is incomplete; a reference picture if one is meant; is Done the required Enter? | Phase 2 start | Requirements as listed |
| OD-5 | B2-003: what stands for CachyOS acceptance now the machine is gone (existing records, Ubuntu, or a new Hyprland install)? | Phase 1 exit | Row pending |
| OD-6 | B2-012: the film, the phone, steps | Phase 1 | Emulator matrix only |
| OD-7 | B-084 and B-083/B-102: formal acceptance and release placement (open since 2026-11-25); the programme assumes both are in Beta 3 | Phase 1 exit, Phase 4 | Assumed in |
| OD-8 | Whether phase prompts approve pushing `beta-3` (hosted CI needs it) | Each phase's exit | CI row pending. Answered for `6c3667f` only (pushed 2026-11-29); later pushes are not covered |
| OD-9 | A live check of two Jellyfin addresses (VERIFICATION.md's procedure) | Phase 4 | B-003 pending |
| OD-10 | When devices, the laptop, the desktop and the VM's sign-in are available | Each phase | Rows pending |
| OD-11 | `main`'s red CI: fixed by fast-forward at release, or before | Phase 4 | Left as it is |
| OD-12 | Play's closed test on Beta 1: upload Beta 2, or go to Beta 3 | Phase 4 | Left as it is |
| OD-13 | B2-002, B2-004, B2-016: the film and VM used; film length, server resume settings, whether the second device was already running; which platforms and how many addresses | Phase 1 (helps, does not block) | Investigated without |
| OD-14 | Point CLAUDE.md and the tracker at this directory | — | **Done 2026-11-29**, at the closeout |
| OD-15 | The closeout prompt lists three issues as Group A (B2-008, B2-016, B2-004); the documented Group A has 8 personal and 10 tracker issues. Is Phase 1 the whole group, or only those three? | Phase 1's prompt | The same prompt says the issue scope is not to change, so the documented scope stands, with the three as its mandatory first issues in that order |

## Notes from Phase 0's research

- B2-008 is not Linux-only: one occurrence in the owner's Windows log on released Beta 2 (register).
- B-104's two listings in the owner's prompt were resolved to Phase 1; B2-001's Group A heading to Group C, as the owner's note says.
- No reassignment between groups is recommended.

## Handoff notes

*(Each phase appends what the next must know.)*

## History

| Date | Event |
| --- | --- |
| 2026-11-29 | Phase 0 started on `95ad3e9`; documents written |
| 2026-11-29 | Phase 0 audit passed: 14 documents; 19 IDs, none missing, duplicated or renumbered, the owner's text compared by script with the prompt (0 differences); groups consistent across register, plan and specifications; 36 in-scope and every other B-ID named by the owner present; every test, source file and commit cited exists; 17 sections in each specification; link check 0 broken; no product code changed. Two existing documents got a pointer (README.md, BETA-3-TESTING.md). Not pushed |
| 2026-11-29 | **Phase 0 closeout.** The owner lifted the freeze, authorised Phase 1 and the push of `6c3667f`. `git push origin beta-3`: fast-forward `95ad3e9..6c3667f`, verified with `git ls-remote` (`refs/heads/beta-3` = `6c3667fb735206ecab3cf07c9c33de0b6863fdb6`; `main` unchanged at `0420a79`). Audit repeated. Decisions recorded in a separate documentation commit, left local (the push authorisation names `6c3667f` only) |

## Next permitted action

A new session with the owner's Phase 1 execution prompt starts Phase 1: B2-008, then B2-016, then B2-004, then the rest of [PHASE-1-EXECUTION-SPEC.md](PHASE-1-EXECUTION-SPEC.md), section 3 (OD-15). Phase 2 is not permitted.
