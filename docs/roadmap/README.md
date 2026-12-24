# Roadmap documents

[ROADMAP.md](../ROADMAP.md) is the entry point and the one statement of product status. This folder holds the detail it links to.

```text
docs/
  ROADMAP.md              status, the release sequence, summaries, links
  roadmap/
    README.md             this index
    v1-completion/        the current plan: the Beta 4 Completion Programme
      stage-1/            research, scope, features, criteria, decisions
      stage-2/            implementation
      stage-3/            qualification and gates
    AFTER-1.0.md          proposals for after 1.0, none approved
    releases/
      BETA-5.md           the beta after Beta 4: scope and criteria
      V1.0.md             the first stable release and its criteria
      V2.0.md             long-term vision (see AFTER-1.0.md)
    research/
      CANDIDATES.md       unassigned research candidates
      V1.1-LIBRARY-RESEARCH.md
```

RC 1 and the former V1.1 to V1.5 plans are history: [RC1-REHEARSAL.md](../history/RC1-REHEARSAL.md).

## Which document owns what

| Kind | Where | Rule |
| --- | --- | --- |
| Product status and release sequence | [ROADMAP.md](../ROADMAP.md) | The only statement of status; everything else links to it |
| Beta 4: scope, features, criteria, phases, gates | `v1-completion/` | The folder keeps its first name so that links hold |
| Proposals after 1.0 | [AFTER-1.0.md](AFTER-1.0.md) | One document; nothing in it is approved |
| A release's scope, boundaries, dependencies, acceptance, open decisions | `releases/` | One file (or folder) per release; detailed specifications stay in the product documents and are linked, not copied |
| Research for a release or a candidate | `research/` | Research is not a decision; nothing in it is scheduled until the developer places it |
| Decisions | [decisions/DECISIONS.md](../decisions/DECISIONS.md) | The decision log; roadmap decisions are recorded there, not in a separate folder |
| Issues | [BETA-BUG-TRACKER.md](../BETA-BUG-TRACKER.md) | Every issue's state and evidence; release plans cite IDs and never restate states |
| Past roadmaps and closed versions | [history/](../history/README.md) | One record per closed version; never current |
| The public roadmap | `website/src/roadmap.js` | ROADMAP.md simplified, changed in the same commit (below). Out of step since 2026-12-13, until WEB-14 |

## Status vocabulary

Two kinds of status are used, and kept apart.

**Placement** (where an item stands in the plan), as in ROADMAP.md's tables: Completed, Current, Committed, Planned, Exploring (a direction approved, its scope not yet established), Under consideration, Long-term vision. The website shows Exploring and Long-term vision both as "Exploring".

**Implementation** (what the code does today), as in the release files' "Status today":

| Status | Meaning |
| --- | --- |
| Implemented and verified | In the code, tested, and verified as VERIFICATION.md records |
| Implemented, needs UX refinement | Works; its experience is to be improved (for example, in RC 1 Part 2) |
| Partially implemented | Foundations exist (an engine, a read model, one platform); the user-facing whole does not |
| Documented, not implemented | Researched or specified; no code |
| Planned | Placed in a version; not started |
| Research candidate | Not placed; research comes first ([CANDIDATES.md](research/CANDIDATES.md)) |
| Deferred | Set aside by the developer's decision, with the reason recorded |
| Not planned | Rejected or outside the product's principles |

Code existing is not the same as released: nothing is "released" until it is in a downloadable build.

## Changing the roadmap

1. Placement changes are the developer's decisions: record them in DECISIONS.md.
2. Change ROADMAP.md and the release file together; change `website/src/roadmap.js` in the same commit when the public roadmap is affected.
3. Keep the public roadmap free of issue IDs, audit findings and internal detail; it never shows an item as released before it is in a downloadable build, and marks exploration as exploration.
4. When a version closes, fold its plans, handoffs and reports into one record under `history/` and remove the originals ([the rule](../README.md#lifecycle)).
