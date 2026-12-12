# Decisions of the 1.0 completion programme

What has been decided, what the research recommends, and what waits for the developer. The project's decision log is [DECISIONS.md](../../../decisions/DECISIONS.md); the scope decision is recorded there and this document holds its detail. **A recommendation is never a decision**: a row under [Pending decisions](#pending-decisions) becomes one only when the developer takes it and the log says so.

## Decisions

Taken by the developer, 2026-12-13.

| ID | Decision | What it changes | Evidence |
| --- | --- | --- | --- |
| D-01 | Everything planned for 1.1, 1.2, 1.3, 1.4 and 1.5 belongs to 1.0 | Replaces "1.0 adds no features" and the sequence 1.1 to 1.5. It is scope, not a statement that anything is built | [V1X-ROADMAP-ABSORPTION.md](V1X-ROADMAP-ABSORPTION.md) |
| D-02 | Releases after 1.0 are planned separately, later | 1.1 to 1.5 have no content until then; 2.0 stays a long-term vision | [ROADMAP.md](../../../ROADMAP.md) |
| D-03 | The programme has three stages: planning, implementation, qualification. Stage 1 changes no production code, version, dependency or infrastructure | Nothing is built, deployed or released by this stage | [README.md](README.md) |
| D-04 | Scope added beyond the old plans: pinned sources with films, shows and mixed pages; background monitoring and notifications; an update system; the Downloads redesign; the interface and motion requirements; Windows start and resize; the arrow-key investigation; the website's redesign | New records in the [inventory](FEATURE-INVENTORY.md) beside the absorbed ones | [PRODUCT-SCOPE.md](PRODUCT-SCOPE.md) |
| D-05 | Lasting Linux sign-ins are never made by storing credentials in plaintext | Limits LINUX-01 | [SOURCES-AND-DISTRIBUTION-RESEARCH.md](SOURCES-AND-DISTRIBUTION-RESEARCH.md) |
| D-06 | D-01 brings back what earlier decisions had ruled out of 1.0, and so replaces them for 1.0: guest mode and Plex Home managed users (2026-11-11, "not to be reintroduced without a new decision"); playback in the background on Android (2026-10-13); downloads that continue with Reflux closed (2026-10-14) | PROF-01, SRC-07, PLAY-04, DOWN-01. The old entries stay in the log as history | [DECISIONS.md](../../../decisions/DECISIONS.md) |
| D-07 | The interface rules, motion requirements and exclusions are requirements for the application and the website. Among them: nothing scales from zero, 0.97 is the smallest start, and pressed buttons scale to 0.97 | Replaces "Pressed is a dim, not a shrink". The fault that led to that rule must not return (UX-05) | [UX-AND-DESIGN-SPECIFICATION.md](UX-AND-DESIGN-SPECIFICATION.md) |
| D-08 | The website's redesign is a workstream of its own with an exploded view of the real interface. Frames of Sintel, Big Buck Bunny and Elephants Dream are not liked; Tears of Steel is | WEB-01 to WEB-13 | [WEBSITE-REDESIGN-PLAN.md](WEBSITE-REDESIGN-PLAN.md) |
| D-09 | The seventeen criteria of 1.0 are kept and reconciled with the larger scope | QA-04, [RELEASE-GATES.md](../stage-3/RELEASE-GATES.md) | [V1.0.md](../../releases/V1.0.md#criteria) |
| D-10 | The Galaxy Watch is not a target | Nothing to plan | — |

Unchanged: local first with no Reflux account or backend; the versioning policy; GPL-3.0-or-later; statistics off; haptics and rumble off by default; Vega OS, controller remapping (F-005), themes, a television mini-player, a transcoder of Reflux's own, Snap, AppImage and recommendations by AI stay outside 1.0.

## Pending decisions

Each has a recommendation so that the question can be answered quickly. "Needed by" is the phase of [Stage 2](../stage-2/IMPLEMENTATION-PHASES.md) that cannot finish without it.

| ID | Question | Recommendation and reason | Needed by |
| --- | --- | --- | --- |
| D-11 | How much blue may the neutral colours carry, and what is the new bound of the saturation test? | A trace: about 1 to 2 % chroma, chosen from renders beside today's. The requirement asks for tinted neutrals; today's test forbids any hue | 2 |
| D-20 | Which version do the next builds carry? `1.0.0-rc.1` is declared on `rc-1` and was never published, and a candidate means that the features are complete | Continue the beta line (`0.9.0-beta.4` onward) and cut the first candidate after Stage 2. The versioning policy already says this. Nothing has been changed | 0 |
| D-21 | The fix-only freeze of RC 1 forbids features. When and where does it end? | It holds on `rc-1` until Stage 2 is opened; Stage 2 starts on a branch of its own from there. Part 9 of RC 1 stays as written, not started | 0 |
| D-22 | Pinned entries: where on a phone, how many, and how are films and shows ordered together? | On phones a row at the top of Movies and Shows and a list in Profile; six pins, the rest in Sources; mixed pages interleave by title with a Films and Shows choice | 1 |
| D-23 | What does "date added" mean? | The earliest file time for files, the server's date for servers; for shows the newest episode. The time of Reflux's scan says nothing after the first scan | 1 |
| D-24 | Do smart collections keep text or a stored view? | A stored view, still reading the old text form | 3 |
| D-25 | Downloads: does the poster grid stand beside the queue lists, and what marks a failure? | Yes: lists for what moves, a grid for what is kept. A neutral mark with a name; DESIGN.md asks for red and the code shows grey ([S1-06](ISSUE-AND-FINDING-REGISTER.md#found-in-this-stage)), so one of the two has to change | 4 |
| D-26 | Three limits of the engines: another Windows libmpv with the disc libraries (GPL parts; the decision of 2026-11-19 keeps the LGPL build); Linux HDR; FFmpeg decoders on Android (rejected 2026-11-01) | Allow the build for discs only if its size, licence record and start-up time are acceptable. State Linux as SDR. Leave Android as decided | 6 |
| D-27 | Background audio: the default, and what may continue? | Off by default, phones and tablets only, for what the viewer was playing when they left | 6 |
| D-28 | Desktop monitoring: short scheduled runs, or a process in the tray? | Scheduled runs, created on opt-in and removed on opt-out. A tray only if a run proves too heavy | 5 |
| D-29 | Who is notified, and what about profiles with a PIN? | Profiles that turned it on. For a profile with a PIN nothing outside Reflux; the history inside has it | 5 |
| D-30 | How often are sources checked, and may WorkManager be added (Apache 2.0)? | Hourly on Android, every 30 minutes on the desktop, unmetered networks; WorkManager yes | 5 |
| D-31 | Emby and Plex Home depend on outside terms: Emby's for other clients, and endpoints Plex does not document | Read Emby's terms and test against a real server before any code. Accept Plex's endpoints only with a clean failure if they change | 7 |
| D-32 | Is casting built? | No. The Cast SDK is tied to Play services, which does not fit a GPL application; a receiver would have to fetch private media; the televisions can run Reflux | 0 |
| D-33 | Flatpak: another host, or wait? | Wait. Flathub's submission policy led to the decision in RC 1 Part 8; four Linux formats exist | 7 |
| D-34 | A passphrase store for Linux desktops without a keyring | Fix B-174 first. Build the store only after a written security review, with Argon2id and the passphrase typed at each start | 7 |
| D-35 | Households: how guests reach server sources; whether an age ceiling is built; who manages a shared device and how a lost PIN is recovered | Guests see folders and shares, and servers only through an account chosen for guests. An age ceiling only if enough works carry a usable rating. A manager role that is off by default | 4 |
| D-36 | When does Android's target become 37? | With the store's requirement and not before SRC-10 is done | 7 |
| D-37 | Updates: ask once or only in Settings; hand over to the installer in 1.0 or only link; who keeps the signing key; where urgency is recorded; Google's update library; how many backups | Settings plus one quiet line; link first, then the hand-over in the same release if it passes; a key kept offline with a second one built in; a separate advisory file; no; two backups | 8 |
| D-38 | Equipment: an audio receiver, an HDR display for Windows, an 8BitDo, a DualSense, a Google TV device with its remote | Borrow or buy before phase 6 and phase 10. Criteria 7 and 12 already require a PlayStation controller and a physical Google TV device | 6, 10 |
| D-39 | Targets for start and resize, and changes of the runtime | Cold start: median 5 s, 90th percentile 7 s. Resize: 95 % of frames within 16.7 ms. Set them after PERF-01 has measured. No new runtime before that | 7 |
| D-40 | Motion: does the press scale apply to cards and on televisions; does a wrong PIN shake on televisions; do the pages' 0.96 and the first arrival's 1.04 change; how large is text in buttons? | Buttons yes, cards and televisions keep the dim; a smaller shake on televisions; pages move to 0.97 and the arrival stays; raise button text step by step towards half the height where the label fits | 2 |
| D-41 | G-WIN: sign, use the Microsoft Store, or stay unsigned? | Open since RC 1. Decide before phase 8, because it decides how an update looks on Windows | 8 |
| D-42 | The website's eleven questions (accent, navigation, About, topic pages, place of the exploded view, light theme, films, cropped stills, clips, licence page, `/testing`) | As the plan's [section 13](WEBSITE-REDESIGN-PLAN.md#13-pending-decisions-for-the-developer) recommends | 9 |

### Where the research's own questions went

| Document | Its questions | Here |
| --- | --- | --- |
| [LIBRARY-AND-DOWNLOADS-RESEARCH.md](LIBRARY-AND-DOWNLOADS-RESEARCH.md), section 12 | 1, 2, 3, 8; 4; 5; 6, 7 | D-22; D-23; D-24; D-25 |
| [PLATFORM-CAPABILITY-RESEARCH.md](PLATFORM-CAPABILITY-RESEARCH.md), section 15 | 1, 3; 2; 4 | D-26; D-27; D-38 |
| [BACKGROUND-MONITORING-RESEARCH.md](BACKGROUND-MONITORING-RESEARCH.md) | D1, D6; D2, D5; D3; D4 | D-30; D-29; answered by D-06 (Android continues downloads); D-28 |
| [UPDATE-ARCHITECTURE-RESEARCH.md](UPDATE-ARCHITECTURE-RESEARCH.md) | U1 to U4, U7, U8; U5; U6 | D-37; D-41; winget is not in 1.0's scope |
| [APPLICATION-UX-AUDIT.md](APPLICATION-UX-AUDIT.md), section 10 | Items 4, 7, 8, 9; the failure mark; the heart on cards | D-40; D-25; answered by the requirement for consistent feedback in grids (UX-03) |
| [WEBSITE-REDESIGN-PLAN.md](WEBSITE-REDESIGN-PLAN.md), section 13 | D1 to D11 | D-42 |

## Technical recommendations

The approach Stage 2 starts from. Each can be replaced by a better one that meets the same criteria.

| ID | Recommendation | Why | Not chosen |
| --- | --- | --- | --- |
| T-01 | One view model (sort, filters) for Movies, Shows, pinned pages and smart collections, kept in `profile_setting` | Four features, one behaviour and one test | A model for each page |
| T-02 | Membership as a join table in migration 8; the unified reads do not use it | Keeps the reads every page needs as fast as now | A list in one column, which cannot be indexed |
| T-03 | A backup before the first migration (UPD-09) and a Beta 3 library as a fixture (QA-01) | An older build refuses a newer library, so a copy is the only way back | Migrations that can be reversed: costly and rarely tested |
| T-04 | One monitoring engine: compare before and after, write events to an outbox, deliver from there | Exactly one message, also after a crash; the same code everywhere | Server push: needs a backend or Plex Pass |
| T-05 | One writer to the library at a time; a background run gives way to the application | SQLite with two writers is the main risk of monitoring | A permanent service |
| T-06 | System media controls by direct native calls, as the idle inhibitor already does | No new dependency | A global keyboard hook, which would see every key |
| T-07 | A small DLNA client of Reflux's own with a hardened XML reader | Browsing needs little of UPnP; the known library is heavy and little maintained | A general UPnP library |
| T-08 | A signed static release file on the website, the key offline | Protects also if the site or an account is taken over; no backend | GitHub's API: limited requests and no signature of ours |
| T-09 | `IconSwap` instead of free shape morphing; all timings in `Motion` | The shapes library morphs polygons only | One animation for each icon |
| T-10 | The exploded view from layers rendered by the application's own components, moved by scroll-driven CSS | Real components under the strict content policy | Compose for the web (weight, and it needs a looser policy); video |
| T-11 | Measure before optimising start and resize | The recorded 5 s and the reported 7 to 10 s do not agree | A splash screen first |

## Rejected alternatives

| Alternative | Why |
| --- | --- |
| A Reflux server for notifications or updates | Contradicts local first and the privacy promise |
| Exact alarms or a permanent service on Android | Against the system's rules for this purpose and costly to the battery |
| Silent updates on Windows | Removes the moment at which a person sees what is being run |
| Google Play's in-application update library | Proprietary terms in a GPL application; the store updates Reflux anyway |
| Storing Linux tokens in a file with the key beside it | Plaintext with extra steps (D-05) |
| Getting round disc protection | Not legal in many places and not Reflux's purpose |
| Treating parental controls as a security boundary | The data and the platforms cannot hold that promise |
