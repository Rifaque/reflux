# Reflux Beta 4 Completion Programme — Stage 1

Closure report, 2026-12-13. Stage 1 researched and planned. **It built nothing.** Beta 4 (`0.9.0-beta.4`) is not built and not released, Stage 2 has not started, and no release candidate has been cut.

## How to read the states

| State | Means here |
| --- | --- |
| Completed | Done in this stage: research, plans, reconciled documents, the branch |
| Implemented previously | Code that existed at `97617b7` |
| Planned | Approved by the developer, with a record and criteria; not built |
| Proposed | This stage's suggestion, such as a technical approach, a default or a gate |
| Pending | A question only the developer can answer, with a recommendation |
| Not reproduced | Reported, and looked for, but not seen here |
| Not physically verified | No device or equipment was used |

## Result

| | Before (`2d7333a`) | Now |
| --- | --- | --- |
| Feature records | 146 | **178** (32 new; none removed or renumbered) |
| Acceptance criteria | 275 | **397** (all 275 kept word for word; 122 new: 110 on the new records, 12 on 8 earlier ones) |
| Records with a present state | | 3 implemented and verified, 54 implemented but in need of refinement, 55 partial, 56 missing, 9 needing research, 1 blocked by something outside |
| Plans | | 172 approved, 4 pending, 2 proposed (QA-01, SRC-10: conditions for approved work) |
| Dependencies | Valid, no cycle | Valid, no cycle, none on a later phase |
| Decisions | 10 taken, 24 pending | 18 taken, 26 pending (2 answered, 4 new) |
| Broken links | 14 | 0 |

## Previous state and what was inherited

Stage 1 began earlier the same day as the "1.0 completion programme" and stopped, unfinished, at commit `2d7333a`: 22 documents with the inventory, criteria, research, design specification, website plan and test strategy. Missing were Stage 2, five documents of Stage 3, the reconciliation and this report. All of that work is kept and continued; nothing was started again.

From RC 1 the programme inherits the code of Parts 1 to 8.10, 169 commits since Beta 3 that no user has yet ([RC1-BASELINE.md](RC1-BASELINE.md)).

## New requirements

Twelve groups, A to L, in [PRODUCT-SCOPE.md](PRODUCT-SCOPE.md#requirement-groups-a-to-l): Android's start and loading signs, pins of single libraries and folders, the smart features, Home, Home kept on return, Search, the phone, details pages, movement, backgrounds, filters by device, and the two Android devices with the earlier findings. Twelve earlier records were extended (SRC-01, SRC-04, LIB-02, LIB-11, HOME-01 to HOME-03, DOWN-03, DOWN-04, DOWN-06, UX-14, UPD-09).

## Research completed

Six documents were added to the earlier eight: [start and return to Home](STARTUP-AND-HOME-REFRESH-RESEARCH.md), [Home and search](HOME-AND-SEARCH-RESEARCH.md), [pins and classification](LIBRARY-PINNING-AND-CLASSIFICATION-RESEARCH.md), [the smart features](SMART-FEATURES-AUDIT.md), [details, phone and movement](DETAILS-PHONE-AND-MOTION-RESEARCH.md), [other applications](COMPETITIVE-UX-RESEARCH.md).

**What they found** (read in the code unless another kind is named):

| Finding | State | Where |
| --- | --- | --- |
| Going back to Home empties the page first, which is why the logo appears each time | Cause in the code; not seen on a device here | HOME-07, B-177 |
| Android opens the database and the sign-ins before the first frame, then reads one source after another | Cause in the code for the slow start; **not reproduced, not measured**. Why the tablet is worse is not known | PERF-04, PERF-05, B-175 |
| A new server's works share one date, so Recently Added falls back to the alphabet | Confirmed defect | HOME-02, B-178 |
| The idle search page runs up to eight whole searches and starts over at every change | Cause in the code for the slow suggestions; **the minute was not reproduced** | SEARCH-01, B-179 |
| A refresh draws two signs | Confirmed defect | UX-23, B-176 |
| Smart Downloads suggests but downloads nothing by itself; Smart Offline is good at its core and untested for a start without a network; Smart Search understands attributes but forgives nothing | Audit | DOWN-08 to DOWN-12, SEARCH-04 |
| No copy of the library is made before its format changes | Confirmed gap, high priority | UPD-09, B-190 |
| HDR on Windows | **Not verified.** Nobody may say that it works until a display has shown it | PLAY-03, B-191 |
| Arrow keys after a key release that another window received | The fault in the classes was shown by a temporary test; the report with two windows was **not reproduced** | WIN-01, B-192 |

**What could not be established:** Plex's and Kodi's help pages and Trakt's terms refused automated reading, so statements on them are marked; no device was attached; no timing on a device exists for the reports.

## Documents

**Created:** the six research documents above, RC1-BASELINE.md and this report; the six documents of [Stage 2](../stage-2/README.md); README, PLATFORM-QUALIFICATION, REGRESSION-STRATEGY, RELEASE-GATES and COMPLETION-CRITERIA in [Stage 3](../stage-3/README.md), whose sixth, the test strategy, existed; the [former roadmap](../../../history/roadmaps/ROADMAP-2026-12-12.md) as history.

**Updated:** in the programme, its index, scope, inventory, criteria, dependency map, decisions, register, design specification, absorption table, existing functions, baseline, audit and test strategy. Outside it, ROADMAP.md, V1.0.md to V1.5.md, RC 1's index and Part 9, the decision log, the tracker, VERIFICATION.md, README.md, AGENTS.md, CLAUDE.md, BETA.md, RELEASE.md, VERSIONING.md, OFFLINE.md, the research candidates, two older proposals, and the indexes of the roadmap and of the history.

**Roadmap:** ROADMAP.md names Beta 4 as the next release and the release candidates as a later programme. V1.0.md owns the enlarged product; V1.1 to V1.5 keep their text under a note that leads to the records. Old results, names and dates were not changed.

**Not changed on purpose:** the website's public roadmap, which is website source and the first website change of Stage 2 (WEB-14); the changelog's section `1.0.0-rc.1`, the declared version and the release workflow (UPD-12).

## Branches and version

| | |
| --- | --- |
| `rc-1` | Unchanged at `97617b7`, kept as history |
| `planning/v1-completion-stage-1` | Unchanged at `2d7333a`, kept |
| `beta-4` | New and active, made from `2d7333a`; contains all of `rc-1` without a merge, a copy or rewritten history |
| `main`, `beta-3`, tags | Unchanged |
| Version | Next: `0.9.0-beta.4` (decided). The source still declares `1.0.0-rc.1`, never published. First stable: `1.0.0` |
| `1.0.0-rc.1` | A later programme with its own freeze, regression and gates. January is possible; there is no commitment |

## Pending decisions

Twenty-six, each with a recommendation, in [DECISIONS.md](DECISIONS.md#pending-decisions). None prevents the opening of Stage 2. First needed:

| ID | Question | Recommendation |
| --- | --- | --- |
| D-22 | Pins on a phone, how many, how mixed pages are ordered | A row on top of Films and Shows; six; by title |
| D-23 | What "date added" means | The server's date; the file's earliest time for folders |
| D-39 | Targets for start and resizing | Set after PERF-01 and PERF-04 have measured |
| D-11, D-40, D-51, D-53 | Blue in the neutral colours; press and page scale; the light behind lists; the status bar | A trace; buttons yes, cards no; remove it; keep it visible |
| D-38 | Equipment | Borrow or buy a receiver, an HDR display, an 8BitDo, a PlayStation controller and a Google TV device |

Four records wait for a decision as a whole: casting (SRC-09, recommended against), parental controls (PROF-08), signing for Windows (WIN-02), discovery beyond the library (SEARCH-05, D-52).

## Stage 2

Eighteen [workstreams](../stage-2/WORKSTREAMS.md) in eleven [phases](../stage-2/IMPLEMENTATION-PHASES.md): foundations; library, sources and speed; interface and settings; Home, search and details; downloads and profiles; monitoring and notifications; playback; new sources; updates; website; convergence. The critical path is the backup and the Beta 3 library, then the one migration, the shared view model, pinned pages and Home, visibility by profile and Downloads, monitoring. What is felt every day (the start, the return to Home, Search) comes in phase 1.

## Stage 3

A [test strategy](../stage-3/TEST-STRATEGY.md) used from the first day; a [matrix](../stage-3/PLATFORM-QUALIFICATION.md) with its own part for the Nothing Phone (2a) and the Xiaomi Pad 7; a [regression](../stage-3/REGRESSION-STRATEGY.md) that says what earlier evidence is still worth; Beta 4's own [gates](../stage-3/RELEASE-GATES.md), which are a proposal until the developer opens Stage 2. Criteria 7 and 12 of 1.0 stay open, because they need a Google TV device and a PlayStation controller.

## Risks

| Risk | Answer |
| --- | --- |
| The size of the scope: 178 records before one beta | Phases that each end in something usable; an item leaves by a decision, not in silence |
| A migration damages a library | UPD-09 and QA-01 come before any migration |
| A new order of connecting breaks sign-ins or writes | PERF-05 is measured first and keeps one writer |
| Automatic downloads cost data or delete something | Off by default, limits first (DOWN-10), random tests against deletion |
| Something of one profile is shown to another, also through a kept Home | The isolation test on every query; HOME-07's own criterion |
| Equipment and devices are not there | The result says "not checked"; the developer decides |
| Terms of Emby, Plex, Trakt and TMDB | Read before any code |
| CI's long jobs are near their limit | New tests are assigned to shards as they are written |

## Coverage

Every requirement has a place. "Records" means planned, not built.

**1. The first mandate (2026-12-13)**

| Requirement | Disposition |
| --- | --- |
| The seventeen criteria of 1.0 | Kept word for word in [V1.0.md](../../releases/V1.0.md#criteria); each one placed in [RELEASE-GATES.md](../stage-3/RELEASE-GATES.md#the-seventeen-criteria-of-10) |
| V1.1 to V1.5 | [V1X-ROADMAP-ABSORPTION.md](V1X-ROADMAP-ABSORPTION.md), item by item |
| Sorting, filtering, several libraries, pins, mixed grid | LIB-01 to LIB-07, SRC-01 to SRC-04, UX-26 |
| Monitoring with Reflux closed; new-episode notifications; limits of each system | BG-01 to BG-06, NOTIF-01 to NOTIF-08, [research](BACKGROUND-MONITORING-RESEARCH.md) |
| Updates | UPD-01 to UPD-12, SEC-03, [research](UPDATE-ARCHITECTURE-RESEARCH.md) |
| Keyboard, cold start, resizing, sidebar | WIN-01, UX-20; PERF-01, PERF-02; PERF-03; UX-01 |
| Download sign and Downloads page; watched and favourite | DOWN-02 to DOWN-07; UX-02, UX-03 |
| Icons, press, shake, clearing, steppers, accordions, theme change, tooltips, springs, carousel | UX-04 to UX-14, IC-01 to IC-09 and MO-01 to MO-15 in the [specification](UX-AND-DESIGN-SPECIFICATION.md) |
| Usability principles; type, layout, colour, buttons, tables, empty states; exclusions | PS-01 to PS-20; TY, SP, CO, BI and TA rules; AP-01 to AP-19; UX-15 to UX-22 |
| Website: product-led, exploded view with real components, navigation, all pages, pictures and free films, responsive, accessible, fast | WEB-01 to WEB-14, [plan](WEBSITE-REDESIGN-PLAN.md) |
| Phone, tablet, Windows, Linux, Google TV, Fire TV, every input; release qualification | [PLATFORM-QUALIFICATION.md](../stage-3/PLATFORM-QUALIFICATION.md), QA-01 to QA-05 |
| Galaxy Watch | Not a target (D-10) |

**2. The second mandate (the same day)**

| Requirement | Disposition |
| --- | --- |
| Programme, version, branches, later candidates | D-43 to D-47; ROADMAP.md, VERSIONING.md |
| Groups A to L | [PRODUCT-SCOPE.md](PRODUCT-SCOPE.md#requirement-groups-a-to-l) |
| Rules for movement, loading, phone, filters, backgrounds | Specification, section 10a |
| Learn from others without copying | [COMPETITIVE-UX-RESEARCH.md](COMPETITIVE-UX-RESEARCH.md), "Adopt / adapt / avoid" |
| No page for cast | D-49 |
| Seventeen named findings in the tracker, by kind | [B-175 to B-192](../../../BETA-BUG-TRACKER.md#beta-4-planning-findings-2026-12-13) |
| Verification told apart by kind | [VERIFICATION.md](../../../verification/VERIFICATION.md), last section |
| Stage 2 and Stage 3 documents | Complete, six and six |

**3. V1.1 to V1.5:** every item of the five plans is in the absorption table, and every record it names exists.

**4. The seventeen criteria:** fifteen are gates of Beta 4 in whole or in part; 7 and 12 can be met only in part with the equipment there is and stay open for 1.0.

**5. RC 1's deliverables:** Parts 1 to 8.10 are the baseline; Part 9 never started and is the outline for the later candidates; open issues are in the [register](ISSUE-AND-FINDING-REGISTER.md#open-issues-carried-into-the-programme).

## Checks

| Check | Result |
| --- | --- |
| Records, criteria, statuses, test names, dependencies, cycles, phases | Pass: 178 records, 397 criteria |
| The 275 earlier criteria, compared text by text with `2d7333a` | Pass: none missing or changed |
| Every record in a workstream and a phase; every ID used in `docs/` exists | Pass |
| Links and headings, `tools/docs/check_links.py` | Pass: 0 broken |
| Release names in active documents | Corrected; history left as it was |
| Changed files | Documentation only: no source, build file, workflow, dependency or version |
| `core` and `library` tests on `97617b7` (Windows, earlier the same day) | 401 and 301 run, 0 failed, 1 skipped |
| Application, devices, emulators | Not run: no code changed |

## Git

| Commit | Content |
| --- | --- |
| `2d7333a` | The first, unfinished part of Stage 1 (earlier the same day) |
| `1658652` | Research, scope, inventory, criteria, decisions |
| `b6dbfdc` | Stage 2 |
| `2f7fd3d` | Stage 3 |
| `da62d5b` | Roadmap, versions, tracker, verification, guidance |
| The commit that adds this report | Closure and Stage 1's index |

`beta-4` was pushed to `origin` on 2026-12-13 and the remote head was read back as `da62d5b`; this report follows in a second push. `origin/rc-1` (`97617b7`) and `origin/main` (`d034c05`) are unchanged. A push starts CI, a release rehearsal that publishes nothing, and a preview of the website for the team; their results are not part of this report.

Not merged, not tagged, nothing deployed or published.

## Next

1. The developer reads this report and the first decisions above.
2. The developer opens Stage 2 and connects the Nothing Phone (2a) and the Xiaomi Pad 7.
3. Phase 0 begins with the backup of the library, the Beta 3 library for tests, and the measurements.
