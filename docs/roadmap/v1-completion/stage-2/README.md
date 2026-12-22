# Stage 2: implementation of Beta 4

**Status: in progress since 2026-12-13.** Run 1 (Phases 0 to 2) is **closed** (2026-12-15): its engineering is done, and the verification it still owes (CI, a signed build, Beta 3 updated on Windows and Android, the phone and tablet) is listed in [RUN-1-CLOSURE.md](RUN-1-CLOSURE.md#h-what-remains) and carried into Run 2. Run 2 (Phases 3 and 4) is **closed** (2026-12-16): 84 of its 132 criteria met, the rest partly met, open or placed later, each listed in [RUN-2-CLOSURE.md](RUN-2-CLOSURE.md); B-203's listening check and the tablet are owed. Run 3 (Phases 5 to 8, with what Run 2 handed on) is researched and not started: begin at RUN-3-STARTUP-HANDOFF (removed; in Git at `37ce4450`). Phases 9 and 10 are not started (execution state (removed; in Git at `37ce4450`)). The other documents here are the plan.

Stage 2 builds the approved scope of [Beta 4](../README.md), `0.9.0-beta.4`: 178 records with 401 criteria in the [feature inventory](../stage-1/FEATURE-INVENTORY.md). Stage 1 decided what and why; Stage 2 builds it and tests it as it goes; [Stage 3](../stage-3/README.md) proves the whole on one build.

| Document | Answers |
| --- | --- |
| [IMPLEMENTATION-STRATEGY.md](IMPLEMENTATION-STRATEGY.md) | How is it built, and by which rules? |
| [WORKSTREAMS.md](WORKSTREAMS.md) | Which eighteen areas of work are there? |
| [IMPLEMENTATION-PHASES.md](IMPLEMENTATION-PHASES.md) | In which order, in eleven phases? |
| [DEPENDENCIES.md](DEPENDENCIES.md) | What holds up what, inside and outside the code? |
| [COMPLETION-CRITERIA.md](COMPLETION-CRITERIA.md) | When is a feature, a phase and the stage finished? |

## Boundaries

- **Belongs to it:** application and website code, the library's format, tests, documentation, and the release workflow as far as [UPD-12](../stage-1/FEATURE-INVENTORY.md#upd-updates) says.
- **Does not belong to it:** giving a build to testers, submitting to a store, deploying the website, merging into `main`, tags. Each needs the developer's word.
- **Scope.** A new wish goes into the inventory with an ID first. An approved item leaves only by a decision of the developer.

## To open it

1. The developer has read Stage 1's [closure](../stage-1/STAGE-1-CLOSURE.md) and opens Stage 2.
2. The decisions needed first are taken, or their recommendation is accepted for the time being: [D-11, D-22, D-23, D-39](../stage-1/DECISIONS.md#pending-decisions).
3. The Nothing Phone (2a) and the Xiaomi Pad 7 are connected for the first measurements (PERF-04, QA-05). Without them phase 0 begins with everything else.

## To close it

[COMPLETION-CRITERIA.md](COMPLETION-CRITERIA.md#the-stage). An application that builds is not a finished stage.
