# Product scope of 1.0, built in Beta 4

What 1.0 contains since the decisions of 2026-12-13 ([D-01, D-43 to D-50](DECISIONS.md#decisions)). Beta 4 (`0.9.0-beta.4`) builds all of it; the release candidates that follow add nothing. Scope is not status: whether something exists is in the [inventory](FEATURE-INVENTORY.md).

## The parts

| Part | Contents | Records |
| --- | --- | --- |
| The original 1.0 | Stable playback, browsing, profiles, sources, offline, watch state, installation and upgrades; the [seventeen criteria](../../releases/V1.0.md#criteria), unchanged | QA-02, QA-03, QA-04, SEC-05 |
| 1.1 to 1.5 | Every item of the five plans | [V1X-ROADMAP-ABSORPTION.md](V1X-ROADMAP-ABSORPTION.md) |
| What RC 1 prepared | Parts 1 to 8.10, finished and unpublished, reach users with Beta 4 | [RC1-BASELINE.md](RC1-BASELINE.md) |
| Added on 2026-12-13 | The requirements in the two tables below | Below |

## Requirements added on 2026-12-13

| Requirement | Records |
| --- | --- |
| Sorting and filtering of Movies and Shows: combined filters, clear all, remembered | LIB-03 to LIB-07, LIB-11 |
| Pinned sources: films, shows, and both in one grid | SRC-01 to SRC-04 |
| Home: varied, deterministic, explained, arranged per profile | HOME-01 to HOME-05 |
| Subtitle background, size, position, and behaviour beside controls and dialogs | SUB-01 to SUB-04 |
| Chapters, audio and video tracks, speed, seek-bar space, truthful capabilities | PLAY-10 to PLAY-15 |
| Monitoring of sources with Reflux closed, where the system allows | BG-01 to BG-06, SEC-02 |
| Notifications: eight kinds of event, grouping, history, preferences, links | NOTIF-01 to NOTIF-08 |
| Updates: hotfix to major, beta and candidate; check, download, install, restart, recover | UPD-01 to UPD-11, SEC-03, WIN-02 |
| Arrow keys during playback; keyboard navigation | WIN-01, UX-20 |
| Windows cold start; smooth resizing | PERF-01 to PERF-03 |
| Sidebar that collapses as one movement | UX-01 |
| Download indicator and grid-first Downloads page | DOWN-02 to DOWN-07 |
| Watched and favourite feedback | UX-02, UX-03 |
| Icon transitions, fifteen motion requirements, design rules, principles, exclusions | UX-04 to UX-22, [UX-AND-DESIGN-SPECIFICATION.md](UX-AND-DESIGN-SPECIFICATION.md) |
| Website redesign with an exploded view, navigation, imagery and pages | WEB-01 to WEB-14 |
| Qualification on named devices and inputs, the 8BitDo on Linux among them | QA-03, LINUX-03 |

## Requirement groups A to L

Approved the same day, after the first use of Beta 3 on the developer's phone and tablet ([D-48](DECISIONS.md#decisions)). The letter is the one in each record's source line.

| Group | Requirement | Records | Researched in |
| --- | --- | --- | --- |
| A | Android: Home from what is stored, connections behind it; the missing logo and the slower tablet explained by measurement; one sign for each kind of loading | PERF-04, PERF-05, UX-23, HOME-07 | [STARTUP-AND-HOME-REFRESH-RESEARCH.md](STARTUP-AND-HOME-REFRESH-RESEARCH.md) |
| B | Pin a single library from a source's list, beside the source itself; folders too; source, library, folder and collection told apart; untidy folders classified by their content; pages that fit it | SRC-01 to SRC-04, SRC-11, SRC-12, LIB-01, LIB-02, LIB-12 | [LIBRARY-PINNING-AND-CLASSIFICATION-RESEARCH.md](LIBRARY-PINNING-AND-CLASSIFICATION-RESEARCH.md) |
| C | Smart Downloads, Smart Offline and Smart Search worth their names | DOWN-01, DOWN-03, DOWN-04, DOWN-06, DOWN-08 to DOWN-12, SEARCH-04, LIB-05 to LIB-07 | [SMART-FEATURES-AUDIT.md](SMART-FEATURES-AUDIT.md) |
| D | Home: Recently Added in the right order, more rows by rules, the hero, every platform | HOME-01 to HOME-06, HOME-08, LIB-11 | [HOME-AND-SEARCH-RESEARCH.md](HOME-AND-SEARCH-RESEARCH.md) |
| E | Home kept on return and changed only where something changed | HOME-07 | [STARTUP-AND-HOME-REFRESH-RESEARCH.md](STARTUP-AND-HOME-REFRESH-RESEARCH.md) |
| F | Search: suggestions at once, better ones, genres, the field in reach, the system's bars, works beyond the library with the truth about them | SEARCH-01 to SEARCH-06, UX-27 | [HOME-AND-SEARCH-RESEARCH.md](HOME-AND-SEARCH-RESEARCH.md) |
| G | An interface of the phone's own | UX-25, SEARCH-06, DETAIL-04, DETAIL-05, HOME-08 | [DETAILS-PHONE-AND-MOTION-RESEARCH.md](DETAILS-PHONE-AND-MOTION-RESEARCH.md) |
| H | Details: similar works, what can be watched, portraits, episodes, seasons; no page for cast | DETAIL-01 to DETAIL-05 | The same |
| I | Movement between pages with a reason | UX-24, UX-14 | The same |
| J | The light behind Downloads, Settings and Profiles | UX-28 | The same, section 8 |
| K | Sorting and filtering suited to phone, tablet, desktop and television | UX-26, LIB-03 to LIB-07 | [COMPETITIVE-UX-RESEARCH.md](COMPETITIVE-UX-RESEARCH.md) |
| L | The phone and the tablet used in Stage 2; earlier findings kept: arrow keys, backup before a migration, HDR on Windows unproven | QA-05, WIN-01, UPD-09, PLAY-03 | [PLATFORM-QUALIFICATION.md](../stage-3/PLATFORM-QUALIFICATION.md) |

Beside these: the release line for `0.9.0-beta.4`, UPD-12.

## Platforms

Android phone and tablet, Android TV and Google TV, Fire TV, Windows, Linux. Where a system cannot do something, Reflux says so and the record states the limit. The Galaxy Watch is not a target.

## Not in 1.0

Controller remapping (F-005), video haptics (F-003), themes, a television mini-player, Vega OS, a transcoder of Reflux's own, server-assisted negotiation beyond Jellyfin's, Snap, AppImage, recommendations by AI, sync between devices, a Reflux account or backend.

## How it is accepted

By [ACCEPTANCE-CRITERIA.md](ACCEPTANCE-CRITERIA.md) beside the seventeen criteria. An item leaves 1.0 only by a decision of the developer recorded in [DECISIONS.md](DECISIONS.md).
