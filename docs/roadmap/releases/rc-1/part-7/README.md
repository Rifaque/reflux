# RC 1, Part 7: Release Candidate 1 execution and publication

**Status: in progress. Phase 7.0 (Windows environment and release baseline) complete on 2026-12-11, verdict PASS WITH LIMITATIONS ([results](PHASE-0-RESULTS.md)); Phase 7.1 not started.** Nothing is tagged, released, uploaded, submitted or deployed. The version is still `0.9.0-beta.3`; RC 1 will be `1.0.0-rc.1`.

Part 7 was added by the developer's decision of 2026-12-10 ([DECISIONS.md](../../../../decisions/DECISIONS.md#2026-12-10--rc-1-part-5-closed-part-6-linux-qualification-and-part-7-the-release)) and began after Part 6 closed with the verdict PASS WITH DOCUMENTED LIMITATIONS ([qualification report](../part-6/PART-6-QUALIFICATION-REPORT.md)). Its six phases were set by the developer's Part 7 brief of 2026-12-11 ([DECISIONS.md](../../../../decisions/DECISIONS.md#2026-12-11--rc-1-part-7-in-six-phases-each-outward-step-on-the-developers-word)).

## Documents

| Document | What it holds |
| --- | --- |
| [PART-7.md](PART-7.md) | The plan: the six phases, their scope, exit criteria, gates and rules |
| [PHASE-0-BASELINE.md](PHASE-0-BASELINE.md) | Phase 7.0's execution plan |
| [PHASE-0-RESULTS.md](PHASE-0-RESULTS.md) | Phase 7.0's record: the Windows workstation, tools, repository, CI, VMs, the exit criteria |
| [RELEASE-TRIGGER-MAP.md](RELEASE-TRIGGER-MAP.md) | Every workflow and integration that can build, sign, draft, publish or deploy, and how each is triggered |
| [RISK-REGISTER.md](RISK-REGISTER.md) | Part 7's dependencies and risks, carried and updated phase by phase |

Results of later phases go in `PHASE-<n>-RESULTS.md` in this folder when each phase starts. Evidence goes in `docs/verification/rc-1-part-7-*/`, and what ran, by environment, in [VERIFICATION.md](../../../../verification/VERIFICATION.md).

## Phases

| Phase | Purpose | Status |
| --- | --- | --- |
| **7.0** Windows environment and release baseline | The workstation, tools, repository, CI, release automation and VMs established; Part 7 documented | **Complete** (2026-12-11), PASS WITH LIMITATIONS |
| **7.1** Final qualification and release blockers | The candidate `.deb`'s lifecycle in the Ubuntu QA VM; B-161 and B-165 dispositions; the final risk register | Not started |
| **7.2** Candidate build and artifact verification | One frozen commit, the promotion commit, the candidate run, every artifact inspected, checksums, smoke tests | Not started |
| **7.3** Distribution and store readiness | GitHub notes and assets, Google Play, Amazon, the website preview | Not started |
| **7.4** Final go/no-go review | A formal readiness report: GO, CONDITIONAL GO or NO-GO | Not started |
| **7.5** Release execution, on the developer's approval | Tag, promotion, pre-release, stores, website, post-release verification | Not started; **approval-gated** |

A phase starts only when the developer starts it. A GO in 7.4 does not authorise 7.5.

## Where Part 7 starts from

- [Part 5, Phase 3's plan](../part-5/PHASE-3-RC1-RELEASE.md) and [results](../part-5/PHASE-3-RESULTS.md): the release steps, artifact names and the local rehearsal of `1.0.0-rc.1`.
- [Part 5's closeout](../part-5/PART-5-CLOSEOUT.md) and [final readiness review](../part-5/FINAL-RC1-READINESS-REVIEW.md) (conditional GO, an assessment of preparation, not approval).
- [Part 6's qualification report](../part-6/PART-6-QUALIFICATION-REPORT.md), section 15: Part 7's Linux prerequisites.
- [READINESS.md](../../../../verification/rc-1-part-5-release/READINESS.md): the route to a candidate from `rc-1`.
