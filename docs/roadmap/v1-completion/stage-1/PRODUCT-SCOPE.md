# Product scope of 1.0

What 1.0 contains since the decision of 2026-12-13 ([D-01](DECISIONS.md#decisions)). Scope is not status: whether something exists is in the [inventory](FEATURE-INVENTORY.md).

## The parts

| Part | Contents | Records |
| --- | --- | --- |
| The original 1.0 | Stable playback, browsing, profiles, sources, offline, watch state, installation and upgrades; the [seventeen criteria](../../releases/V1.0.md#criteria), unchanged | QA-02, QA-03, QA-04, SEC-05 |
| 1.1 to 1.5 | Every item of the five plans | [V1X-ROADMAP-ABSORPTION.md](V1X-ROADMAP-ABSORPTION.md) |
| Added on 2026-12-13 | The requirements below | Below |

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

## Platforms

Android phone and tablet, Android TV and Google TV, Fire TV, Windows, Linux. Where a system cannot do something, Reflux says so and the record states the limit. The Galaxy Watch is not a target.

## Not in 1.0

Controller remapping (F-005), video haptics (F-003), themes, a television mini-player, Vega OS, a transcoder of Reflux's own, server-assisted negotiation beyond Jellyfin's, Snap, AppImage, recommendations by AI, sync between devices, a Reflux account or backend.

## How it is accepted

By [ACCEPTANCE-CRITERIA.md](ACCEPTANCE-CRITERIA.md) beside the seventeen criteria. An item leaves 1.0 only by a decision of the developer recorded in [DECISIONS.md](DECISIONS.md).
