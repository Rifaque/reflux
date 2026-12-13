# Roadmap documents

[ROADMAP.md](../ROADMAP.md) is the entry point and the one statement of product status. This folder holds the detail it links to.

```text
docs/
  ROADMAP.md                    the master roadmap: status, the release sequence, summaries, links
  roadmap/
    README.md                   this index
    v1-completion/              THE CURRENT PLAN: the Beta 4 Completion Programme
      README.md                 the programme: stages, status, where to look
      stage-1/                  research, scope, features, criteria, decisions, closure
      stage-2/                  implementation: strategy, workstreams, dependencies, phases, exit
      stage-3/                  qualification: tests, platforms, regression, gates, completion
    releases/
      rc-1/
        README.md               RC 1 as it ran (Parts 1 to 8.10, unpublished; now Beta 4's baseline), and what comes after Beta 4
        PART-1.md               bug and finding consolidation
        PART-2.md               UX, Linux installer and quality of life
        RC1-PART-3-LINUX-QUALIFICATION.md, RC1-PART-3-RESULTS.md     physical Linux (closed)
        RC1-PART-4-WINDOWS-QUALIFICATION.md, RC1-PART-4-RESULTS.md   back to Windows (closed)
        part-5/                 the Linux risks, the website, release readiness and the release:
          README.md             Part 5's plan, gates, rules, risks, open decisions
          PHASE-0-DOCUMENTATION.md  PHASE-1-LINUX.md  PHASE-2-WEBSITE-AND-READINESS.md  PHASE-3-RC1-RELEASE.md
        part-6/                 Linux qualification and stabilisation (closed): PART-6.md and its baseline, results and report
        part-7/                 RC1 qualification and release preparation baseline (closed, release postponed):
          PART-7-CLOSEOUT.md    the closeout (start here)  README.md  PART-7.md  PHASE-0..4 results  PHASE-5-HANDOFF.md (superseded)
          RELEASE-TRIGGER-MAP.md  RISK-REGISTER.md
        part-8/PART-8.md        Linux distribution compatibility and installer expansion (complete)
        part-8/phase-0/         Phase 8.0: baseline, dependencies, research, proposed matrix, architecture, risks
        part-8/phase-1/ … phase-8/  Phases 8.1 to 8.8: architecture, Debian, RPM, Arch, Flatpak, portable, cross-cutting, automation
        part-8/phase-9/         Part 8's closeout and support matrix
        part-9/PART-9.md        final release readiness, documentation consolidation and publication (never started; outline for the later candidates)
        B-061-UPSTREAM-REPORT-DRAFT.md
      V1.0.md                   the first stable release: scope and the V1.0 criteria
      V1.1.md  V1.2.md  V1.3.md  V1.4.md  V1.5.md   absorbed into 1.0 (2026-12-13), kept as the record
      V2.0.md                   long-term vision
    research/
      CANDIDATES.md             unassigned research candidates
      V1.1-LIBRARY-RESEARCH.md  the researched V1.1 library work
```

## Which document owns what

| Kind | Where | Rule |
| --- | --- | --- |
| Product status and release sequence | [ROADMAP.md](../ROADMAP.md) | The only statement of status; everything else links to it |
| Beta 4: scope, features, criteria, phases, gates | `v1-completion/` | The folder keeps its first name so that links hold |
| A release's scope, boundaries, dependencies, acceptance, open decisions | `releases/` | One file (or folder) per release; detailed specifications stay in the product documents and are linked, not copied |
| Research for a release or a candidate | `research/` | Research is not a decision; nothing in it is scheduled until the developer places it |
| Decisions | [decisions/DECISIONS.md](../decisions/DECISIONS.md) | The decision log; roadmap decisions are recorded there, not in a separate folder |
| Issues | [BETA-BUG-TRACKER.md](../BETA-BUG-TRACKER.md) | Every issue's state and evidence; release plans cite IDs and never restate states |
| Past roadmaps and completed milestones | [history/](../history/README.md) (`roadmaps/`, `milestones/`, `phases/`, `beta-3/`) | Historical, unchanged; never current |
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
4. Move a finished release's plan to `history/` when the release ships, with `git mv`, and update the links.
