# Reflux history

**Everything here is historical.** These are the plans, milestone records and verification logs that built Reflux, kept unchanged so that decisions and evidence can be traced. None of them is a current plan: what is current is listed in the repository README's [Documentation](../../README.md#documentation) section.

Archived in Phase 4 (2026-11-21), in the documentation reorganisation of 2026-11-26 ([its report](verification/DOCUMENTATION-REORGANIZATION-REPORT.md)), and in the consolidation of 2026-12-03 (the Beta 3 programme, Beta 2's release record, dated reports), with `git mv`, so each file's history is intact (`git log --follow <file>`). Links inside them were updated to their new places; their text was not edited, so dates, statuses and "next steps" are as they were written. Where a document says "ROADMAP.md", "BETA-2.md" or "VERIFICATION.md, '<section>'", the section is found in the archived copy below unless it is a Beta 2 verification section, which stays in the current [VERIFICATION.md](../verification/VERIFICATION.md).

## Roadmaps

| File | What it was | Replaced by |
| --- | --- | --- |
| [BETA-1.md](BETA-1.md#milestones) | The milestone roadmap (2026-10-17, rebaselined 2026-11-02 and 2026-11-11): M0 to M13, every item and limit, the V1 acceptance criteria, V1.x, "Earlier numbering" | [ROADMAP.md](../ROADMAP.md) (product roadmap) and [BETA.md](../release/BETA.md) (the beta) |
| [roadmaps/ROADMAP-2026-12-12.md](roadmaps/ROADMAP-2026-12-12.md) | The product roadmap with RC 1 as the next release and V1.1 to V1.5 after 1.0 | [ROADMAP.md](../ROADMAP.md), 2026-12-13 |

The roadmap before 2026-10-17 (the Phase 0–18 plan) is in Git history only; the M0–M13 roadmap's "Earlier numbering" maps it.

## Milestones

| File | What it was |
| --- | --- |
| [BETA-1.md](BETA-1.md#decisions) | The 2026-11-11 rebaseline's research, critique and milestone plan for M8 to M13, including the 1.0 boundary and V2's transfer and sync research |
| [PLAYER-SPEC.md](../engineering/PLAYER-SPEC.md) | Player & Playback Experience 2.0's implementation specification (Back, the mini-player, picture-in-picture, the chrome model). Code comments cite it as the design of record for those parts |
| [BETA-1.md](BETA-1.md#release) | Distribution & Release Surfaces' plan and research; its living parts are now [RELEASE.md](../release/RELEASE.md) |
| [BETA-1.md](BETA-1.md#plans-and-research-from-the-period) | The launch plan: the website's stages and visual direction, the demo video, the beta programme and its operations texts, store tracks. Living parts moved to [BETA.md](../release/BETA.md) (beta operations), [WEBSITE.md](../release/WEBSITE.md) and [RELEASE.md](../release/RELEASE.md) |

## Beta 2's phases

| File | What it was |
| --- | --- |
| [BETA-2.md](BETA-2.md#the-three-phases) | Beta 2's register, its three phases (work orders, exit criteria), the verification matrix, the gate, and the **Phase 3 closure record** (2026-11-20). Formerly `docs/planning/BETA-2.md` |
| [BETA-2.md](BETA-2.md#phase-1-reliability-security-data) | Phase 1: reliability, security, playback, observability (accepted 2026-11-19) |
| [BETA-2.md](BETA-2.md#phase-2-controller-focus-interaction-haptics) | Phase 2: the audit, the interaction contract, the plan, the closure (accepted 2026-11-20) |
| [KEYBOARD.md](../product/KEYBOARD.md) | Phase 3's adaptive keyboard research and plan; the keyboard is built. Code comments cite it |
| [BETA-2.md](BETA-2.md#phase-4-release-preparation) | The brief Phase 4 started from; Phase 4's own record is [BETA-2.md](BETA-2.md#phase-4-release-preparation) |
| [BETA-2.md](BETA-2.md#phase-4-release-preparation) | Phase 4's record: consolidation, roadmap, store assets, website, release infrastructure; its readiness assessment and closure (2026-11-21). Formerly `docs/planning/PHASE-4.md`, moved 2026-11-26 |

## The Linux machine's move (2026-11-25 and 26)

| File | What it was | Current record |
| --- | --- | --- |
| [BETA-3.md](BETA-3.md#linux-cachyos-and-ubuntu) | The CachyOS laptop's environment as read before its wipe, the Linux player as it stood, how the window tests were reproduced. The machine no longer exists; its values are evidence, not setup instructions | The audit: [CACHYOS-FINAL-AUDIT-LEDGER.md](../verification/CACHYOS-FINAL-AUDIT-LEDGER.md) |
| [BETA-3.md](BETA-3.md#linux-cachyos-and-ubuntu) | The procedure for the move to Ubuntu: what to keep, the development setup, the CI-identical display, and the Linux playback acceptance checklist (section 4). Carried out on 2026-11-26 | [BETA-3.md](BETA-3.md#linux-cachyos-and-ubuntu); its checklist is now [LINUX-PLAYBACK-ACCEPTANCE.md](../verification/LINUX-PLAYBACK-ACCEPTANCE.md) |

## Beta 3's programme (2026-11-29 to 2026-12-02)

[beta-3/](BETA-3.md#the-programme) holds the programme that produced `0.9.0-beta.3`, moved from `docs/release/beta-3-execution/` on 2026-12-03. Each file begins with a note saying so.

| Files | What they were |
| --- | --- |
| [BETA-3.md](BETA-3.md#the-programme), [BETA-3.md](BETA-3.md#the-programme), [BETA-3.md](BETA-3.md#the-programme), [BETA-3.md](BETA-3.md#the-programme) | The programme's plan, its live status (with the decisions OD-1 to OD-21; the open ones are carried in the [tracker](../BETA-BUG-TRACKER.md#open-decisions-carried-from-beta-3)), the issue map and the acceptance matrix |
| [BETA-3.md](BETA-3.md#personal-issues) | **The detail of B2-001 to B2-019** (reports, investigations, work records). Their current state is the [tracker's index](../BETA-BUG-TRACKER.md#personal-issues-b2-001-to-b2-019). Code comments cite these IDs |
| [BETA-3.md](BETA-3.md#the-programme) | How each phase was carried out; its standing rules on evidence and commands are now in [AGENTS.md](../../AGENTS.md#evidence-and-status) |
| [BETA-3.md](BETA-3.md#the-programme), [BETA-3.md](BETA-3.md#the-programme), [BETA-3.md](BETA-3.md#the-programme); [BETA-3.md](BETA-3.md#the-programme) to [BETA-3.md](BETA-3.md#the-programme); [BETA-3.md](BETA-3.md#the-programme) | Each phase's plan and specification |
| [BETA-3.md](BETA-3.md#the-programme), [BETA-3.md](BETA-3.md#the-programme), [BETA-3.md](BETA-3.md#the-programme), [BETA-3.md](BETA-3.md#the-programme), [BETA-3.md](BETA-3.md#the-programme), [BETA-3.md](BETA-3.md#the-programme) | The independent reviews and the answers to them |
| [BETA-3.md](BETA-3.md#the-programme), [BETA-3.md](BETA-3.md#the-programme), [BETA-3.md](BETA-3.md#the-programme), [BETA-3.md](BETA-3.md#the-programme) | Phase records and the checkpoint of 2026-12-02 |
| [BETA-3.md](BETA-3.md#release) | The release procedure and what happened on 2026-12-02 |
| [BETA-3.md](BETA-3.md#final-audit), [BETA-3.md](BETA-3.md#verification-matrix), [BETA-3.md](BETA-3.md#follow-up-and-checklists), [BETA-3.md](BETA-3.md#qualification-decision) | The audit after the release, the observation period, the optional device checklists, and **the qualification decision** (2026-12-02) |
| [BETA-3.md](BETA-3.md#the-programme) | A handover written at the end of 2026-12-02; superseded by the documents above |
| [phase1-evidence/](beta-3/phase1-evidence/) | Phase 1's measurements and the scripts that made them |

## Releases

| File | What it was |
| --- | --- |
| [BETA-1.md](BETA-1.md#beta-1-entry-checklist) | RELEASE.md's entry checklist for `0.9.0-beta.1`, as it stood |
| [BETA-2.md](BETA-2.md#release) | BETA.md's Beta 2 sections: scope, gate, the issues carried to Beta 3, the held attempt, the release of 2026-11-22, and its testing |
| [BETA-3.md](BETA-3.md#follow-up-and-checklists) | The testing handoff of 2026-11-27 (its freeze lifted 2026-11-29) |

## Verification

| File | What it was |
| --- | --- |
| [verification/VERIFICATION-ALPHA-TO-BETA-1.md](verification/VERIFICATION-ALPHA-TO-BETA-1.md) | Every verification section from the first desktop slice (2026-10-08) to the Beta Season's start (2026-11-17): M0 to M11, the release rehearsals, Beta 1's cut. Test counts are the counts of their day |
| [verification/COMMIT-MAP-2026-11-27.md](verification/COMMIT-MAP-2026-11-27.md) | Old and new hashes of every commit rewritten on 2026-11-27 to remove AI attribution trailers: find a commit the documents cite by its old hash |
| [verification/COMMIT-MAP-2026-12-03.md](verification/COMMIT-MAP-2026-12-03.md) | Old and new hashes of the 14 `beta-3` commits after `main` whose messages (seven of them) were reworded on 2026-12-03; trees, authors and dates unchanged |
| [BETA-3.md](BETA-3.md#linux-cachyos-and-ubuntu) | The Linux player's first validation on Ubuntu 26.04.1 (2026-11-26) |
| [BETA-3.md](BETA-3.md#linux-cachyos-and-ubuntu) | The Beta 3 integration of 2026-11-26 and the Windows CI diagnosis (B-105) |
| [verification/DOCUMENTATION-REORGANIZATION-REPORT.md](verification/DOCUMENTATION-REORGANIZATION-REPORT.md) | The documentation reorganisation of 2026-11-26: what moved where, what was folded or removed, and why |

## What was not archived, and why

- **DECISIONS.md** stays whole in `docs/decisions/`: it is an append-only log, and older decisions still bind (each superseded one says so in place).
- **The tracker** ([BETA-BUG-TRACKER.md](../BETA-BUG-TRACKER.md)) stays at the root of `docs/`: it is the live record for every issue through 1.0.
- **CHANGELOG.md** stays at the root: it is the release notes' source.
- **[CACHYOS-FINAL-AUDIT-LEDGER.md](../verification/CACHYOS-FINAL-AUDIT-LEDGER.md)** is historical but stays in `docs/verification/`, because source code cites it by that path.
