# RC 1, Part 7: RC1 Qualification & Release Preparation Baseline

**Status: closed on 2026-12-11, completed with limitations; release publication postponed ([closeout](PART-7-CLOSEOUT.md)).** Phases 7.0 to 7.4 are complete; the go/no-go verdict, CONDITIONAL GO ([PHASE-4-RESULTS.md](PHASE-4-RESULTS.md)), is **historical**, not current approval. Phase 7.5 was **prepared and not executed** ([handoff](PHASE-5-HANDOFF.md), superseded for execution). The developer postponed the release until [Part 8](../part-8/PART-8.md) (Linux distribution compatibility and installer expansion) and [Part 9](../part-9/PART-9.md) (final release readiness and publication) are done. The candidate `1.0.0-rc.1` is built, signed and verified from `77f4aac` (run 48641121371; its files expire 2026-12-24T20:47:54Z). Nothing is tagged, released, uploaded, submitted or deployed. The `reflux.version` on `rc-1` is `1.0.0-rc.1`; the current published build is still `0.9.0-beta.3`.

Part 7 was added by the developer's decision of 2026-12-10 ([DECISIONS.md](../../../../decisions/DECISIONS.md#2026-12-10--rc-1-part-5-closed-part-6-linux-qualification-and-part-7-the-release)) and began after Part 6 closed with the verdict PASS WITH DOCUMENTED LIMITATIONS ([qualification report](../part-6/PART-6-QUALIFICATION-REPORT.md)). Its six phases were set by the developer's Part 7 brief of 2026-12-11 ([DECISIONS.md](../../../../decisions/DECISIONS.md#2026-12-11--rc-1-part-7-in-six-phases-each-outward-step-on-the-developers-word)).

## Documents

| Document | What it holds |
| --- | --- |
| [PART-7-CLOSEOUT.md](PART-7-CLOSEOUT.md) | **The authoritative closeout**: what Part 7 did, what stays conditional, why the release is postponed, what carries forward |
| [PART-7.md](PART-7.md) | The plan: the six phases, their scope, exit criteria, gates and rules |
| [PHASE-0-BASELINE.md](PHASE-0-BASELINE.md) | Phase 7.0's execution plan |
| [PHASE-0-RESULTS.md](PHASE-0-RESULTS.md) | Phase 7.0's record: the Windows workstation, tools, repository, CI, VMs, the exit criteria |
| [RELEASE-TRIGGER-MAP.md](RELEASE-TRIGGER-MAP.md) | Every workflow and integration that can build, sign, draft, publish or deploy, and how each is triggered |
| [RISK-REGISTER.md](RISK-REGISTER.md) | Part 7's dependencies and risks, carried and updated phase by phase |
| [PHASE-1-RESULTS.md](PHASE-1-RESULTS.md) | 7.1: final qualification; the `.deb` lifecycle BLOCKED; B-161 and B-165 procedures |
| [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md) | 7.2: the candidate, its files and hashes, signing, attestations, smoke tests, the website dry run |
| [PHASE-3-RESULTS.md](PHASE-3-RESULTS.md) | 7.3: GitHub, Google Play, Amazon and the website prepared; the consoles' states |
| [PHASE-4-RESULTS.md](PHASE-4-RESULTS.md) | 7.4: the go/no-go review: CONDITIONAL GO, its conditions, every issue |
| [PHASE-5-HANDOFF.md](PHASE-5-HANDOFF.md) | 7.5: the execution handoff, step by step, with each approval named |

Evidence is in [docs/verification/rc-1-part-7-release/](../../../../verification/rc-1-part-7-release/README.md), and what ran, by environment, in [VERIFICATION.md](../../../../verification/VERIFICATION.md).

## Phases

| Phase | Purpose | Status |
| --- | --- | --- |
| **7.0** Windows environment and release baseline | The workstation, tools, repository, CI, release automation and VMs established; Part 7 documented | **Complete** (2026-12-11), PASS WITH LIMITATIONS |
| **7.1** Final qualification and release blockers | The candidate `.deb`'s lifecycle in the Ubuntu QA VM; B-161 and B-165 dispositions; the final risk register | **Complete** (2026-12-11), PASS WITH LIMITATIONS: the `.deb` lifecycle BLOCKED (no root) |
| **7.2** Candidate build and artifact verification | One frozen commit, the promotion commit, the candidate run, every artifact inspected, checksums, smoke tests | **Complete** (2026-12-11), PASS WITH LIMITATIONS: no device tests |
| **7.3** Distribution readiness assessment | GitHub notes and assets, Google Play, Amazon, the website preview | **Complete** (2026-12-11), PASS WITH LIMITATIONS: Play production access pending; Amazon captures missing |
| **7.4** Final go/no-go review | A formal readiness report: GO, CONDITIONAL GO or NO-GO | **Complete** (2026-12-11): **CONDITIONAL GO** |
| **7.5** Release execution handoff | The execution plan for a release | **Prepared, not executed; superseded for execution** ([handoff](PHASE-5-HANDOFF.md)) |

The release moves to [Part 9](../part-9/PART-9.md), which needs [Part 8](../part-8/PART-8.md) first.

## Where Part 7 starts from

- [Part 5, Phase 3's plan](../part-5/PHASE-3-RC1-RELEASE.md) and [results](../part-5/PHASE-3-RESULTS.md): the release steps, artifact names and the local rehearsal of `1.0.0-rc.1`.
- [Part 5's closeout](../part-5/PART-5-CLOSEOUT.md) and [final readiness review](../part-5/FINAL-RC1-READINESS-REVIEW.md) (conditional GO, an assessment of preparation, not approval).
- [Part 6's qualification report](../part-6/PART-6-QUALIFICATION-REPORT.md), section 15: Part 7's Linux prerequisites.
- [READINESS.md](../../../../verification/rc-1-part-5-release/READINESS.md): the route to a candidate from `rc-1`.
