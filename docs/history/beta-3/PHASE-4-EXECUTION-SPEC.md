> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phase 4 execution specification: verification and release readiness

Complete end-to-end verification, regression testing and Beta 3 release readiness. Executed only on the owner's Phase 4 prompt, after Phase 3's exit gate. Release detail: [PHASE-4-RELEASE-PLAN.md](PHASE-4-RELEASE-PLAN.md). Protocol: [CLAUDE-EXECUTION-PROTOCOL.md](CLAUDE-EXECUTION-PROTOCOL.md). Matrix: [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Phase 4 prepares and proves. It publishes nothing.**

## 1. Exact scope

- Re-verification of all 19 B2 issues and the 36 in-scope B-IDs on the integrated build.
- A regression audit of the **whole** tracker (B-001 to the last ID, F-entries) and of Beta 2's accepted behaviour.
- Edge-case, upgrade, failure and stress testing of the integrated application.
- Builds, packages, records, documents and store material prepared and validated.
- Fixes only for: a regression introduced by Phases 1 to 3; a crash, data loss, security or privacy fault, broken playback, failed installation. Anything else is entered (next free ID) and put to the owner.
- **Out:** version change, tag, push, merge to `main`, GitHub release, store upload or submission, website production, announcements, without the owner's approval for that action; excluded issues (MASTER-PLAN.md).

## 2. Dependencies

Phases 1 to 3's gates recorded as met, their pending lists and handoffs; owner decisions OD-1 to OD-12 (each answered, or its effect on readiness stated); devices for pending physical rows.

## 3. Investigation sequence

| Step | What | Output |
| --- | --- | --- |
| 1 | State audit: branch, commits since `95ad3e9`, full diff by subsystem, register and tracker consistency | Change inventory; contradictions fixed |
| 2 | Full automated baseline, all systems | Counts, skips explained, intermittents |
| 3 | Whole-tracker regression audit | Table: every entry, what guards it, result |
| 4 | Cross-platform acceptance | The matrix filled, kinds apart |
| 5 | Autonomous edge-case and end-to-end journeys | Section 12 results |
| 6 | Upgrade from Beta 2 (and Beta 1 if possible) | Data-kept report |
| 7 | Rehearsal builds and artifact validation | Inventory, hashes, verification |
| 8 | Release documents and store preparation | Drafts, validated |
| 9 | Fix loop for qualifying defects | Each through all five stages; steps 2 to 7 repeated as far as the change reaches |
| 10 | Readiness assessment; owner's gate | Report; stop |

## 4. Required source inspection

The complete `95ad3e9..HEAD` diff, read; migrations and `LibraryDowngradeTest`; workflows and `release.py`; `gradle.properties`; `legal/`; CHANGELOG.md; BETA.md, BETA-NOTES.md, RELEASE.md, VERSIONING.md, PRIVACY.md, WEBSITE.md, `release/*`, `store-assets/`.

## 5. Reproduction requirements

Each original report is replayed against the integrated build, on the reported platform where available, with its recorded negative control re-checked for the High-priority issues (B2-002, 003, 004, 008, 013, 016). A pending physical row is attempted again before it is carried.

## 6. Root-cause evidence

Protocol, for any new failure. A failure seen once is investigated, not re-run away; release-candidate runs record first attempts.

## 7. Solution comparison

For any fix: minimal fix, revert of the causing change, or ship with a documented limitation **by the owner's decision**. Late risk weighs heavily; a revert is preferred to a large late change.

## 8. Implementation constraints

Protocol; no refactoring; no dependency change; no schema change; no release-configuration change beyond what an owner-approved release needs.

## 9. Regression tests

Everything: `check --rerun-tasks` on Windows twice; the Linux job in the container and WSL2; Linux window suite three times; Windows window suite; Android unit, lint, platform API, release bundle; all instrumented classes on phone, tablet (both), TV emulators with clean data, and on attached devices; live Jellyfin, Plex, SMB, WebDAV tests where reachable; performance fixtures against recorded figures; website checks; release-tool tests; link check; secret scan. Counts per module.

## 10. Autonomous acceptance scenarios

All rows of the matrix's scenario table, on the integrated build, by agents that did not write the fixes where allowed; plus these journeys on each available platform:

1. New install → folder → library → play → resume → finish → next episode.
2. Jellyfin added, second address added, server lost and back, cold start, progress across two devices.
3. Profiles: create, PIN, switch, isolate, Forgot PIN, delete.
4. Controller-only use of every screen; remote-only on TV; keyboard-only and mouse-only on desktop; touch-only; TalkBack on the main path.
5. Search and typing with every input.
6. Player: every control, subtitles, audio, speed, fullscreen, mini-player, PiP, screen off and on, device rotation, output change.
7. Offline: download, lose the source, play, reconnect, sync.
8. Long session: at least two hours of mixed use with memory, handles and threads sampled; repeated play and stop (50).
9. Close, kill and restart at each stage; no process left.

## 11. Platform-specific testing

Every row of the matrix: **required** Windows 11; Ubuntu (VM, physical if offered); Android phone, tablet and TV emulators; hosted CI. **Required or explicitly carried by the owner:** Nothing Phone (2a), Pad 7, Fire TV, Ubuntu laptop, physical controller, CachyOS. Emulator and VM never stand in silently.

## 12. Failure injection and edge cases

Phases 1 to 3's lists again on the integrated build, combined: database stress while playing while the network drops; low memory and storage; huge library (11,000 playables fixture) with several sources; every source kind offline; clock and time-zone change; locale `de_DE` on Linux; large text, reduced motion, high contrast; multi-monitor with mixed scales; sleep and wake; upgrade interrupted; older library refused when newer; corrupted artwork cache; malformed media and server answers.

## 13. Documentation

Final statuses in register and tracker; VERIFICATION.md "Beta 3 Phase 4"; BETA.md (builds, gate, known issues), BETA-NOTES.md (what testers read), CHANGELOG.md reviewed in user terms, RELEASE.md and WEBSITE.md facts, the privacy documents if behaviour changed, ROADMAP.md status, PHASE-STATUS.md. Version headings are not cut.

## 14. Commits and integration

Documents and qualifying fixes only, on `beta-3`. The promotion commit `release: <version>`, the tag and `main`'s fast-forward are prepared as instructions and done **only** on the owner's word (VERSIONING.md, RELEASE.md).

## 15. Exit gate: ready for the owner's approval

1. Every B2 issue and in-scope B-ID dispositioned as MASTER-PLAN.md's definition of done requires.
2. Regression audit complete; no unexplained regression; no open crash, data-loss, security, privacy, broken-playback or installation defect.
3. Full automated suites green at the candidate commit; hosted CI and release rehearsal green on first attempt or every failure attributed (push approved); the secret scan green.
4. Cross-platform matrix complete: each cell passed with evidence, failed, or pending and accepted by the owner in writing.
5. Upgrade from Beta 2 proven on Windows, Linux and Android (emulator at least).
6. Artifacts: rehearsal set built, verified by `release.py verify`, inventoried with SHA-256; packaged builds exercised.
7. Release notes, changelog, tester documents, store material, website drafts ready and consistent; known issues truthful.
8. Rollback and recovery written and checked against the last release.
9. The readiness report delivered; **the owner's approval is the gate's last line and cannot be self-granted.**

## 16. Blockers

Protocol. Consoles, signing secrets, publication and physical devices are the owner's. Play's upload size limit in the agent's browser (Beta 2: 10 MB against an 11.9 MB bundle) is a known real limit.

## 17. Final report

Protocol's report, plus: readiness by platform; the full matrix; the tracker audit; artifact inventory with hashes; what the owner must do, in order, with exact steps; every limitation to be accepted; a recommendation (ready, ready with named limitations, not ready) and why. Then stop.
