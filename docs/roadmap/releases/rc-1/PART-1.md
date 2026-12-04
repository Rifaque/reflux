# RC 1, Part 1: bug and finding consolidation

**Status: planned, not started.** Part of [RC 1](README.md). Begins when the developer starts it.

## Purpose

Establish, from evidence, what genuinely remains to be fixed before [V1.0](../V1.0.md). Reflux's issue record is spread over the permanent tracker, the personal register of Beta 3, audits, observation registers and review dispositions; several fixes were verified only on emulators or in automated tests, and some findings may never have been entered. Part 1 reconciles all of it against the current code and produces one ledger the 1.0 gate can rely on.

## Scope

1. **Reconcile the record.** Every entry of [BETA-BUG-TRACKER.md](../../../BETA-BUG-TRACKER.md) (B-001 onward, F-001 onward, F-P1 to F-P4), the personal issues B2-001 to B2-019 (detail in the [archived register](../../../history/beta-3/PERSONAL-BUG-REGISTER.md)), and the findings of the Beta 3 audits, observation register and review dispositions under [history/beta-3/](../../../history/beta-3/MASTER-PLAN.md), with the open decisions carried from Beta 3 (OD-4 to OD-19 in the tracker).
2. **Check fixes against the current implementation.** For each issue marked Fixed or Verified that bears on a V1.0 criterion, confirm the fix is still in the code and its test still holds; note where verification was emulator-only or automated-only (AGENTS.md, "Evidence and status").
3. **Find duplicates, regressions and gaps.** Reports of the same defect under different IDs; regressions of earlier fixes; findings in audits or registers that never became tracker entries.
4. **The developer's additional findings.** The developer will report a few smaller bugs when Part 1 begins. They are not known today and are not listed here; each is entered with the tracker's next free ID when it is reported.
5. **Dispose of each entry on evidence:** blocks V1.0; fix in RC 1 (not a blocker); known issue for 1.0's release notes; deferred to a named version; not reproduced (kept open); closed (with the evidence). Phase changes and deferrals are the developer's decisions.
6. **B-061's disposition:** decided, option A (below); carried into the ledger as a known issue.

## Out of scope

- Implementing fixes inside Part 1 itself: a blocker fix is its own change with its own tracker entry and tests (RC 1, step R3).
- UX rework that Part 2 owns; Part 1 may record a finding and assign it to Part 2.
- Inventing or presuming the developer's additional findings.
- Renumbering or deleting IDs.

## Current state (from the tracker, 2026-12-03)

No blocker or critical is open. High: B-061. Normal: B-006, B-088 (blocked), B-094, B-101, B-108. Low: B-022, B-107, B-121, B-122. Not reproduced: B-015, B-026, B-081, B-096. Deferred: B-056, F-003. The 19 personal issues are neither accepted, rejected nor deferred: most are "Unverified" pending physical devices. The tracker's [current status](../../../BETA-BUG-TRACKER.md#current-status-2026-12-03) is authoritative; this summary is not.

## Outputs

1. **A reconciled ledger** in the tracker: every entry's state confirmed or corrected, with the evidence and environment for each change, cross-references for duplicates, and new entries for unrecorded findings. The ledger is the tracker itself, not a second list.
2. **An evidence-based disposition** for every open entry, including each of B2-001 to B2-019.
3. **The V1.0 blocker list:** what must be fixed, and what must be verified on physical hardware, before 1.0. Recorded in the tracker's current status and referenced from [V1.0.md](../V1.0.md).
4. A short Part 1 report in this folder, if the developer wants one; otherwise the tracker's change history.

## Rules

- IDs are stable; history and traceability are preserved; nothing is invented to fill a field (the tracker's own rules).
- A result from an emulator, VM or container is never recorded as a physical-device result ([CLAUDE.md](../../../../CLAUDE.md), "Testing environment").
- Each entry is updated as the work happens, not at the end.

## B-061 disposition options

Windows: a Skia crash after a Direct3D failure; one occurrence. The mechanism read from Skiko's source is a hypothesis: a removed Direct3D device, whose Skia context is closed instead of abandoned.

| Option | What | Cost | Effect |
| --- | --- | --- | --- |
| A. Accept and document | A known issue in the release notes | None | The crash may recur, rarely, with no fixed crash-log location |
| B. Diagnostic only | `-XX:ErrorFile=<data folder>\crash\hs_err_pid%p.log`, carried by the support report | One packaging line and the support report; a build | A recurrence becomes evidence. Combines with A or D |
| C. Upstream report | File [the draft](B-061-UPSTREAM-REPORT-DRAFT.md) with JetBrains | The developer's approval (an external communication) | A fix lands only in a future Skiko |
| D. Avoid Direct3D on Windows | `skiko.renderApi=OPENGL` (or software) for the packaged app | A build; a performance and video measurement on the developer's PC and at 150–200 % | Removes the path; may cost smoothness or change video behaviour |

**Decided by the developer (2026-12-04): option A.** B-061 is not a V1.0 blocker on the available evidence; the release notes list it as a known issue in cautious words. **Deferred:** B (not implemented in RC 1) and C (the report is not filed). **Not authorised:** D. Reconsidered only if the crash recurs or new evidence justifies it. Evidence and conditions: [RC 1, "Release-gate decisions"](README.md#b-061). This supersedes OD-16.

## Dependencies

The developer's additional findings at the start; the developer's devices for anything whose only remaining evidence is physical (OD-10); the developer's dispositions.

## Exit

Every open entry has a disposition with evidence; the V1.0 blocker list is written and agreed by the developer; the developer's additional findings are entered; B-061 is in the ledger as a known issue (option A).

## Open decisions

OD-4 to OD-19 as the tracker lists them (OD-16 is settled by B-061's decision); each personal issue's acceptance, rejection or deferral.

## Related documents

[README.md](README.md) (RC 1) · [PART-2.md](PART-2.md) · [BETA-BUG-TRACKER.md](../../../BETA-BUG-TRACKER.md) · [PERSONAL-BUG-REGISTER.md](../../../history/beta-3/PERSONAL-BUG-REGISTER.md) · [BETA-3-QUALIFICATION-DECISION.md](../../../history/beta-3/BETA-3-QUALIFICATION-DECISION.md) · [VERIFICATION.md](../../../verification/VERIFICATION.md)
