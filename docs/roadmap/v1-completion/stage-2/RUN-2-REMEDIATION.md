# Run 2: remediation after closure

**Opened 2026-12-16, during Run 3, on `feat/beta-4-foundations`.** [RUN-2-CLOSURE.md](RUN-2-CLOSURE.md) is the historical record and is not rewritten: 84 met, 35 partly met, 11 open, 2 placed in a later run (132). This file follows each of the 48 criteria that were not met at closure, says what has happened to it since, and gives its final disposition with evidence. A criterion is moved to met here only with its evidence named; the closure's own counts stay as they were.

Columns: **At closure** is the closure's verdict (P partly, O open, D later run). **Route** is how it can close: *test* (an automated test named for it), *device* (a physical check), *person* (needs the developer's eyes or ears), *build* (engineering not done), *decision* (the developer decides), *push* (needs CI or a signed build, after an approved push). **Now** is the state at the date of the last update.

## Phase 3

| Criterion | Requirement, in short | At closure | What was missing | Route | Now | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| AC-LIB-09-1 | Collections reachable by every input | P | keyboard and controller not walked | test | Owed | |
| AC-HOME-01-3 | Rows by rule, a library without genres | P | not named in a test | test | Owed | |
| AC-HOME-01-5 | A work in at most two rows | P | a show gathered in Latest does not count towards its two rows (B-210) | test, decision | Owed: B-210's rule (a show in Latest takes none of its two rows) is the behaviour; the criterion's text needs the developer's reading | |
| AC-HOME-02-2 | Hero rules | P | not named in a test | test | Owed | |
| AC-HOME-02-3 | Hero with a server | P | no server walk | device | Owed | |
| AC-HOME-02-4 | Hero rules | P | not named in a test | test | Owed | |
| AC-HOME-02-5, -6 | Hero date boundaries (`Hero.ADDED_DAYS`) | P | no boundary test | test | Owed | |
| AC-HOME-06-5 | Hero swipe | P | automated only, not swiped on a device | device | Owed | |
| AC-HOME-06-7 | Hero keeps its work when a source changes | P | no test | test | Owed | |
| AC-HOME-06-10 | Hero's Continue | P | no test | test | Owed | |
| AC-HOME-08-1 | Home renders reviewed at six sizes | P | review sheets for some sizes only (UX-22) | test, person | Owed | |
| AC-HOME-11-1 | Home within 1.5 s of the first frame, phone, tablet, Fire TV | O | 3.87 s from process start on the phone | build, device | **Partly met.** Phone: met with a release-compiled build (0.65 to 1.46 s after the first frame as installed, 0.48 to 0.61 s after ART compiles; also met before the change). Debug build 1.6 to 1.8 s after `ca352bb8` (2.4 to 2.8 s before). Tablet and Fire TV owed: neither has a library of the phone's size | VERIFICATION.md, "Home's first frame, Run 3", 2026-12-16 (physical) |
| AC-HOME-11-2 | Measured on the tablet and Fire TV | P | phone only | device | Owed (tablet needs its PIN) | |
| AC-SEARCH-02-3 | Search suggestions | P | not named in a test | test | Owed | |
| AC-SEARCH-04-1 | The list runs in CI | P | runs locally; CI needs the push | push | Owed, waits for an approved push | |
| AC-SEARCH-07-2 | Episodes in Search by every input | P | pointer and keyboard not tested | test | Owed | |
| AC-SEARCH-07-3 | | P | not tested | test | Owed | |
| AC-SEARCH-07-6 | Stills: a 4:3 still and arrival | P | no test | test | Owed | |
| AC-SEARCH-07-8 | Stills found by identifiers | D | Run 3 | decision | **Not met, by decision.** No new picture provider for now (D-65, 2026-12-16); stills stay those of Jellyfin, Plex and Trakt | DECISIONS.md, D-65 |
| AC-SEARCH-07-9 | | D | Run 4 | | Run 4 | |
| AC-DETAIL-01-4 | Back returns to the same card | P | not tested by name | test | Owed | |
| AC-DETAIL-04-2 | Details at 200 % text | P | not tested | test | Owed | |
| AC-DETAIL-04-3 | Download state from the list | P | not shown | build | Owed | |
| AC-DETAIL-04-4 | Rotation | P | not tested | test | Owed | |

## Phase 4

| Criterion | Requirement, in short | At closure | What was missing | Route | Now | Evidence |
| --- | --- | --- | --- | --- | --- | --- |
| AC-DOWN-01-1 | 5 GB with the screen off | P | 525 MB on the Fire TV only | device | Owed: phone and tablet | |
| AC-DOWN-01-2, -3 | Network lost; forced stop | P | automated only | device | Owed | |
| AC-DOWN-03-1 | A remote reaches every control | P | not tested by name | test | Owed | |
| AC-DOWN-03-2 | The empty page | P | not tested by name | test | Owed | |
| AC-DOWN-04-1 | Actions by every input, across a restart | P | not tested | test | Owed | |
| AC-DOWN-05-1, -2 | Another drive; an interrupted move | O | not built | build | Run 3, workstream C | |
| AC-DOWN-06-2 | | P | not tested by name | test | Owed | |
| AC-DOWN-11-3 | A newer version downloaded anew | O | not built | build | Run 3, workstream C | |
| AC-DOWN-12-1 | Offline start on phone and tablet | P | Run 1's only | device | Owed | |
| AC-DOWN-12-2 | "On this device" filter | O | not built | build | Run 3, workstream C | |
| AC-DOWN-12-3 | Not over a newer copy | P | not tested | test | Owed | |
| AC-PROF-04-1 | Every engine | P | one engine tested | test | Owed | |
| AC-PROF-05-2 | A Beta 3 upgrade's settings | P | not tested by name | test | Owed | |
| AC-PROF-06-1 | Two actions by each input | P | not tested | test | Owed | |
| AC-PROF-07-1, -2 | Idle PIN; recent-applications picture | O | not built | build | Run 3, workstream C | |
| AC-PROF-07-3 | Back-off across a restart | P | not tested | test | Owed | |
| AC-PROF-08-1, -2 | Ratings measured, decided | O | measurement and decision owed | decision | Owed | |
| AC-PROF-10-1 | The guard by every route, seen failing | P | one route | test | Owed | |
| AC-PERS-01-1, -2 | | O | not built | build | Run 3, workstream C | |
| AC-PERS-02-1 | A reset | P | not tested | test | Owed | |

## Physical checks owed by Run 2

| Check | Device | Now |
| --- | --- | --- |
| B-203: menu sounds while moving fast through a long list, listened to | Fire TV | Needs the developer listening; the test is prepared in VERIFICATION.md |
| B-209, B-211, B-212 walked | Nothing Phone (2a) | Owed: the test is ready (`RunTwoFindingsWalkOnDeviceTest`); the phone was disconnected when its run was due |
| B-209, B-211, B-212 walked; layouts and Details | Xiaomi Pad 7 | **Done, physical, 2026-12-16.** The walk found B-209's ring on the tablet's rail; fixed (`ec062ee5`) and walked again: all pass both ways up. Layouts looked at. No PIN was needed: the profile had none that day. VERIFICATION.md, "Run 2's findings walked on the Xiaomi Pad 7" |
| B-209 to B-212 | Fire TV | Passed 2026-12-16 (RUN-2-CLOSURE.md, E); not repeated unless the code changes |
