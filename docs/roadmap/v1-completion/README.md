# Reflux Beta 4 Completion Programme

How Reflux gets from its published Beta 3 to `0.9.0-beta.4`, the version in which everything planned for 1.0 exists.

On 2026-12-13 two things were decided. Everything planned for 1.1 to 1.5 belongs to 1.0, together with new requirements ([decision](../../decisions/DECISIONS.md#2026-12-13--10-absorbs-11-to-15-the-completion-programme)). And that scope is built and qualified as **Beta 4**, while release candidates become a later programme ([decision](../../decisions/DECISIONS.md#2026-12-13--beta-4-is-the-next-release-rc-1-becomes-a-later-programme-of-its-own)). **This is scope, not a claim that any of it exists.** What the application does today is in [ROADMAP.md](../../ROADMAP.md#where-reflux-is), the one statement of status.

The folder keeps its name, `v1-completion`, because it holds 1.0's scope and other documents link to it.

**Paused until 2026-12-26:** [where to resume](DECEMBER-26-RESUMPTION-HANDOFF.md).

## The way to 1.0

| Step | Version | State |
| --- | --- | --- |
| Beta 3 | `0.9.0-beta.3` | Published 2026-12-02 |
| **Beta 4, this programme** | `0.9.0-beta.4` | Stage 1 complete; not built, not released |
| Release candidates | `1.0.0-rc.1` onward | A separate later programme. Nothing has been published under this name |
| First stable version | `1.0.0` | After the candidates, by the [seventeen criteria](../releases/V1.0.md#criteria), which are unchanged |

## The three stages

| Stage | What | Status |
| --- | --- | --- |
| [1: research and planning](stage-1/README.md) | What exists, what is missing, what each part needs, how it is judged | **Complete, 2026-12-13** ([closure](stage-1/STAGE-1-CLOSURE.md)) |
| [2: implementation](stage-2/README.md) | Eighteen workstreams in eleven phases | **In progress.** Phases 0 to 2 are built and partially complete ([Run 1](stage-2/RUN-1-CLOSURE.md)); Phases 3 to 10 are not started |
| [3: qualification](stage-3/README.md) | Evidence on every platform, then Beta 4's own gates | **Planned, not started** |

## Where to look

| Question | Document |
| --- | --- |
| What is in it? | [PRODUCT-SCOPE.md](stage-1/PRODUCT-SCOPE.md) |
| What exactly is feature X, and does it exist? | [FEATURE-INVENTORY.md](stage-1/FEATURE-INVENTORY.md) |
| Where did the 1.3 plan go? | [V1X-ROADMAP-ABSORPTION.md](stage-1/V1X-ROADMAP-ABSORPTION.md) |
| What must the developer decide? | [DECISIONS.md, "Pending decisions"](stage-1/DECISIONS.md#pending-decisions) |
| What is built first? | [IMPLEMENTATION-PHASES.md](stage-2/IMPLEMENTATION-PHASES.md) |
| When may Beta 4 go to testers? | [RELEASE-GATES.md](stage-3/RELEASE-GATES.md) |
| When is it complete? | [COMPLETION-CRITERIA.md](stage-3/COMPLETION-CRITERIA.md) |

## Approved and pending

**Approved:** the scope and the programme, D-01 to D-10 and D-43 to D-50 in [DECISIONS.md](stage-1/DECISIONS.md#decisions).

**Pending:** nineteen questions (D-24 to D-31, D-33 to D-39, D-41, D-42, D-52, D-54), each with a recommendation. D-11, D-22, D-23, D-32, D-40, D-51 and D-53 were taken on 2026-12-13, when Stage 2 opened, with D-55 and D-56.

## Which documents are current

While Beta 4 is in progress it keeps several focused documents. These are the authoritative ones:

| Matter | Document |
| --- | --- |
| Status of every criterion | [BETA-4-CRITERIA-REGISTER.md](BETA-4-CRITERIA-REGISTER.md) |
| Decisions | [stage-1/DECISIONS.md](stage-1/DECISIONS.md) |
| Scope, features, criteria | `stage-1/` ([index](stage-1/README.md)) |
| Order of the remaining work | [BETA-4-COMPLETION-PLAN.md](BETA-4-COMPLETION-PLAN.md) |
| Where to resume | [DECEMBER-26-RESUMPTION-HANDOFF.md](DECEMBER-26-RESUMPTION-HANDOFF.md), then [BETA-4-SESSION-HANDOFF.md](BETA-4-SESSION-HANDOFF.md) |
| Qualification and gates | `stage-3/` ([index](stage-3/README.md)) |

**Superseded, kept as records until Beta 4 closes and they are folded into its one historical document:** the run closures, [RUN-2-REMEDIATION.md](stage-2/RUN-2-REMEDIATION.md), [RUN-3-CHECKPOINT.md](stage-2/RUN-3-CHECKPOINT.md), [RUN-3-SESSION-HANDOFF.md](stage-2/RUN-3-SESSION-HANDOFF.md), the Run 3 research, plan, audit and triage, and [BETA-4-REPOSITORY-INVENTORY.md](BETA-4-REPOSITORY-INVENTORY.md) (a dated audit of branches and worktrees). None of them states current status.

## Relation to RC 1

RC 1's Parts 1 to 8.10 are done and their results stand as history. They are the code Beta 4 starts from ([baseline](stage-1/RC1-BASELINE.md)). Part 9 never started; its outline is for the later candidates. `rc-1` is kept unchanged; work continues on `beta-4`. The source declares `0.9.0-beta.4` since 2026-12-13 (D-55).
