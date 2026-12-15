# Implementation phases

Eleven phases for 178 records. Each ends with something that works and is recorded. **No duration is given**: sizes compare records with one another and nothing more.

| Phase | Name | Records | P0 | Devices needed |
| --- | --- | --- | --- | --- |
| [0](#phase-0-foundations) | Foundations | 14 | 12 | Windows computer; Nothing Phone (2a); Xiaomi Pad 7 |
| [1](#phase-1-library-sources-and-speed) | Library, sources and speed | 20 | 15 | Phone, tablet, Windows; Google TV emulator and Fire TV for pins |
| [2](#phase-2-interface-and-settings) | Interface and settings | 27 | 2 | Phone, tablet, Fire TV Stick, Windows; Ubuntu VM |
| [3](#phase-3-home-search-and-details) | Home, search and details | 16 | 0 | Phone, tablet, Fire TV Stick, Windows; Google TV emulator |
| [4](#phase-4-downloads-and-profiles) | Downloads and profiles | 23 | 0 | Phone and tablet on Wi-Fi and mobile data; Fire TV Stick |
| [5](#phase-5-background-monitoring-and-notifications) | Background monitoring and notifications | 14 | 8 | Phone and tablet for at least a day each; Windows; Ubuntu VM; Fire TV Stick |
| [6](#phase-6-playback-depth) | Playback depth | 20 | 1 | A receiver; an HDR display on Windows; phone, tablet, Fire TV Stick |
| [7](#phase-7-new-sources-and-system-integration) | New sources and system integration | 13 | 1 | Windows; phone and tablet; an Emby and a DLNA server |
| [8](#phase-8-updates-and-distribution) | Updates and distribution | 12 | 0 | Windows VM and computer; phone; Ubuntu VM |
| [9](#phase-9-website) | Website | 12 | 2 | Browsers on phone, tablet and desktop |
| [10](#phase-10-convergence) | Convergence | 7 | 3 | All of them |

```mermaid
flowchart LR
  P0[0 Foundations] --> P1[1 Library, sources and speed] --> P2[2 Interface and settings] --> P3[3 Home, search and details] --> P4[4 Downloads and profiles] --> P5[5 Monitoring] --> P8[8 Updates] --> P9[9 Website] --> P10[10 Convergence]
  P0 --> P6[6 Playback depth] --> P10
  P1 --> P7[7 New sources] --> P10
  P0 --> P8
```

## The critical path

QA-01 and UPD-09 → the migration with LIB-01 and LIB-11 → LIB-07 → pinned pages and Home → visibility by profile and the Downloads page → monitoring → convergence. A delay here delays Beta 4. Phase 6 can be moved to when the equipment is there; phases 7 and 8 can run beside 5, if the migrations stay in order.

The order puts what is felt every day first: waiting at the start, at Home and in Search is dealt with in phase 1, before new pages are built on it.

## Phase 0: Foundations

**Objective.** Safe ground: a way back for the library, the numbers before any change, builds from the right branch.

**Steps.**

- The backup before migrations and the kept Beta 3 library (UPD-09, QA-01).
- Measurements on Windows and on the two Android devices (PERF-01, PERF-04, QA-05).
- The release line for Beta 4 (UPD-12).
- The arrow keys (WIN-01), a confirmed weakness with a small repair.
- Rules for the isolation test, credentials and review sheets; the public roadmap corrected.

| | |
| --- | --- |
| Records | [LINUX-02](../stage-1/FEATURE-INVENTORY.md#linux-02-flatpak-evaluation), [PERF-01](../stage-1/FEATURE-INVENTORY.md#perf-01-measure-the-windows-start), [PERF-04](../stage-1/FEATURE-INVENTORY.md#perf-04-measure-androids-start-and-home), [PROF-09](../stage-1/FEATURE-INVENTORY.md#prof-09-isolation-between-profiles-proven), [QA-01](../stage-1/FEATURE-INVENTORY.md#qa-01-a-populated-beta-3-library-as-a-fixture), [QA-02](../stage-1/FEATURE-INVENTORY.md#qa-02-nothing-that-worked-stops-working), [QA-05](../stage-1/FEATURE-INVENTORY.md#qa-05-sessions-on-the-phone-and-the-tablet), [SEC-01](../stage-1/FEATURE-INVENTORY.md#sec-01-credentials-of-every-new-source), [SRC-09](../stage-1/FEATURE-INVENTORY.md#src-09-casting-reassessment), [UPD-09](../stage-1/FEATURE-INVENTORY.md#upd-09-recovery-backup-before-the-library-changes), [UPD-12](../stage-1/FEATURE-INVENTORY.md#upd-12-a-release-line-for-beta-4), [UX-22](../stage-1/FEATURE-INVENTORY.md#ux-22-principles-as-a-check-not-a-poster), [WEB-14](../stage-1/FEATURE-INVENTORY.md#web-14-the-public-roadmap), [WIN-01](../stage-1/FEATURE-INVENTORY.md#win-01-arrow-keys-that-stop-seeking-during-playback) |
| Needs phases | None |
| Expected changes | `library` (opening and migration), desktop and Android start (measuring points only), `KeyRepeats`, `release.yml`, `website/src/roadmap.js` |
| Tests | Interrupted migrations; Beta 3 to now; the protocols on physical Windows, phone and tablet; a lost key release |
| Finished when | Every record meets [its criteria](COMPLETION-CRITERIA.md#a-feature). The Beta 3 library opens, upgrades and can be restored. The numbers are written down. A candidate can be built from `beta-4`. No behaviour has changed except the arrow keys and the backup |
| Risks | The reports may not be reproduced: that is recorded, and the known mechanisms are repaired all the same |
| Devices | Windows computer; Nothing Phone (2a); Xiaomi Pad 7 |
| Documents | VERIFICATION, RELEASE, VERSIONING, tracker |

## Phase 1: Library, sources and speed

**Objective.** The structure under everything else, and an end to the waiting that is felt every day.

**Steps.**

- **1a, speed:** Home stays (HOME-07), the library first at start (PERF-05), search at once (SEARCH-01), one language for loading (UX-23).
- **1b, structure:** the migration with membership and source dates (LIB-01, LIB-11), the view model (LIB-07).
- **1c, pages:** sort and filter with their controls (LIB-03 to LIB-06, UX-26), pins for sources, libraries and folders (SRC-01 to SRC-04, SRC-11, SRC-12, LIB-02), untidy folders (LIB-12).

| | |
| --- | --- |
| Records | [HOME-07](../stage-1/FEATURE-INVENTORY.md#home-07-home-stays-where-it-was), [LIB-01](../stage-1/FEATURE-INVENTORY.md#lib-01-multi-library-membership), [LIB-02](../stage-1/FEATURE-INVENTORY.md#lib-02-server-libraries-in-the-main-navigation), [LIB-03](../stage-1/FEATURE-INVENTORY.md#lib-03-sort-movies), [LIB-04](../stage-1/FEATURE-INVENTORY.md#lib-04-sort-shows), [LIB-05](../stage-1/FEATURE-INVENTORY.md#lib-05-filter-movies), [LIB-06](../stage-1/FEATURE-INVENTORY.md#lib-06-filter-shows), [LIB-07](../stage-1/FEATURE-INVENTORY.md#lib-07-combined-filters-clearing-and-persistence), [LIB-11](../stage-1/FEATURE-INVENTORY.md#lib-11-truthful-library-facts), [LIB-12](../stage-1/FEATURE-INVENTORY.md#lib-12-films-and-shows-in-untidy-folders), [PERF-05](../stage-1/FEATURE-INVENTORY.md#perf-05-a-start-that-shows-the-library-first), [SEARCH-01](../stage-1/FEATURE-INVENTORY.md#search-01-search-ready-at-once), [SRC-01](../stage-1/FEATURE-INVENTORY.md#src-01-pin-sources-and-libraries-to-the-sidebar), [SRC-02](../stage-1/FEATURE-INVENTORY.md#src-02-pinned-page-for-films-only), [SRC-03](../stage-1/FEATURE-INVENTORY.md#src-03-pinned-page-for-shows-only), [SRC-04](../stage-1/FEATURE-INVENTORY.md#src-04-pinned-page-with-films-and-shows), [SRC-11](../stage-1/FEATURE-INVENTORY.md#src-11-folders-as-pages-and-pins), [SRC-12](../stage-1/FEATURE-INVENTORY.md#src-12-source-library-folder-and-collection-told-apart), [UX-23](../stage-1/FEATURE-INVENTORY.md#ux-23-one-language-for-loading), [UX-26](../stage-1/FEATURE-INVENTORY.md#ux-26-sorting-and-filtering-for-each-kind-of-screen) |
| Needs phases | 0 |
| Expected changes | Migration 8, `PlanApplier`, the Jellyfin and Plex mappings, `LibraryPipeline`, `AppState.libraryState`, the sidebar and navigation, Movies, Shows and source pages |
| Tests | The migration; isolation of profiles; 11,000 files; a source that hangs; a thousand commits; each control by each input |
| Finished when | Every record meets [its criteria](COMPLETION-CRITERIA.md#a-feature). PERF-04’s protocol shows no step slower and the waits named in it gone. A Jellyfin library can be pinned in one action. A new server’s order of addition is right |
| Risks | The largest technical risk of the programme is here: one migration and a new order of connecting |
| Devices | Phone, tablet, Windows; Google TV emulator and Fire TV for pins |
| Documents | ARCHITECTURE, NAVIGATION, METADATA, DESIGN (loading), tracker B-027, B-038 |

## Phase 2: Interface and settings

**Objective.** One set of rules and parts before the large pages are rebuilt.

**Steps.**

- **2a, rules:** motion (UX-14), components (UX-16), type and colour (UX-17, UX-18), states (UX-19).
- **2b, details of touch:** press, icons, fields, steppers, accordions, tooltips, watched and favourite (UX-01 to UX-13).
- **2c, the phone and movement:** UX-24, UX-25, UX-27, UX-28, SEARCH-03, SEARCH-06, DETAIL-03, settings (PERS-06).

| | |
| --- | --- |
| Records | [DETAIL-03](../stage-1/FEATURE-INVENTORY.md#detail-03-faces-that-fit), [PERS-06](../stage-1/FEATURE-INVENTORY.md#pers-06-settings-structure-and-search), [SEARCH-03](../stage-1/FEATURE-INVENTORY.md#search-03-the-search-field-stays-in-reach), [SEARCH-06](../stage-1/FEATURE-INVENTORY.md#search-06-search-on-a-phone), [UX-01](../stage-1/FEATURE-INVENTORY.md#ux-01-sidebar-that-collapses-as-one-movement), [UX-02](../stage-1/FEATURE-INVENTORY.md#ux-02-marking-as-watched), [UX-03](../stage-1/FEATURE-INVENTORY.md#ux-03-adding-to-and-removing-from-favourites), [UX-04](../stage-1/FEATURE-INVENTORY.md#ux-04-icons-that-change-instead-of-being-replaced), [UX-05](../stage-1/FEATURE-INVENTORY.md#ux-05-pressed-buttons-scale-to-097), [UX-06](../stage-1/FEATURE-INVENTORY.md#ux-06-wrong-pin-and-password-and-undo), [UX-07](../stage-1/FEATURE-INVENTORY.md#ux-07-fields-that-explain-what-is-wrong), [UX-08](../stage-1/FEATURE-INVENTORY.md#ux-08-text-that-dissolves-when-cleared), [UX-09](../stage-1/FEATURE-INVENTORY.md#ux-09-steppers-whose-value-slides), [UX-10](../stage-1/FEATURE-INVENTORY.md#ux-10-accordions-that-open-smoothly), [UX-11](../stage-1/FEATURE-INVENTORY.md#ux-11-tooltips-that-learn), [UX-12](../stage-1/FEATURE-INVENTORY.md#ux-12-appearance-changes-without-a-wave-of-animation), [UX-13](../stage-1/FEATURE-INVENTORY.md#ux-13-rows-that-resist-at-their-ends), [UX-14](../stage-1/FEATURE-INVENTORY.md#ux-14-one-set-of-motion-rules), [UX-15](../stage-1/FEATURE-INVENTORY.md#ux-15-no-jumps-and-no-accidental-overflow), [UX-16](../stage-1/FEATURE-INVENTORY.md#ux-16-components-refined-not-replaced), [UX-17](../stage-1/FEATURE-INVENTORY.md#ux-17-typography-and-spacing), [UX-18](../stage-1/FEATURE-INVENTORY.md#ux-18-colour-and-depth), [UX-19](../stage-1/FEATURE-INVENTORY.md#ux-19-empty-loading-and-error-states), [UX-24](../stage-1/FEATURE-INVENTORY.md#ux-24-movement-between-pages), [UX-25](../stage-1/FEATURE-INVENTORY.md#ux-25-a-phone-interface-of-its-own), [UX-27](../stage-1/FEATURE-INVENTORY.md#ux-27-the-systems-bars-on-android), [UX-28](../stage-1/FEATURE-INVENTORY.md#ux-28-plain-pages-for-lists) |
| Needs phases | 0, 1 |
| Expected changes | `design`, shared components, `RefluxApp` transitions, Settings, the phone’s layouts, Search’s structure |
| Tests | A gallery of every component and state; renders at each width; frame times on Fire TV Stick, phone and Windows; focus audit |
| Finished when | Every record meets [its criteria](COMPLETION-CRITERIA.md#a-feature). The gallery has no unexplained difference to the specification. Every page has a reviewed phone render. No transition makes a page later |
| Risks | Many pages change at once; kept small by changing parts before pages |
| Devices | Phone, tablet, Fire TV Stick, Windows; Ubuntu VM |
| Documents | DESIGN, MOTION, NAVIGATION, INPUT_MODEL |

## Phase 3: Home, search and details

**Objective.** The pages a viewer spends time on.

**Steps.**

- **3a, Home:** right dates, rows with reasons, hero, sections, form factors (HOME-01 to HOME-06, HOME-08).
- **3b, collections:** LIB-08 to LIB-10.
- **3c, details:** order, episodes, seasons, more like this (DETAIL-01, 02, 04, 05).
- **3d, search:** suggestions and tolerance (SEARCH-02, SEARCH-04).
- **3e, added 2026-12-15 by the developer's requirements:** Recently Added within seven days (HOME-02, criteria 5 and 6), the Latest row (HOME-09), episode results that lead to their season (SEARCH-07), the season being watched (DETAIL-05, criterion 5), the hero's Continue (HOME-06, criteria 9 and 10), Home at once after a start and refreshed behind (HOME-11, after the Home workstream is merged), and the faults B-201 to B-206. Proposed for later, not conditions of Run 2: recommendations made on the device (HOME-10) and the family of menu sounds (UX-29) after Run 2; seasons and episodes presented (DETAIL-06) in Phase 10.

| | |
| --- | --- |
| Records | [DETAIL-01](../stage-1/FEATURE-INVENTORY.md#detail-01-details-page-order-and-actions), [DETAIL-02](../stage-1/FEATURE-INVENTORY.md#detail-02-more-like-this), [DETAIL-04](../stage-1/FEATURE-INVENTORY.md#detail-04-episodes-on-a-phone), [DETAIL-05](../stage-1/FEATURE-INVENTORY.md#detail-05-changing-the-season), [HOME-01](../stage-1/FEATURE-INVENTORY.md#home-01-discovery-rows), [HOME-02](../stage-1/FEATURE-INVENTORY.md#home-02-recently-added-that-means-something), [HOME-03](../stage-1/FEATURE-INVENTORY.md#home-03-customisable-home-sections), [HOME-04](../stage-1/FEATURE-INVENTORY.md#home-04-a-home-layout-for-each-profile), [HOME-05](../stage-1/FEATURE-INVENTORY.md#home-05-rows-that-explain-themselves), [HOME-06](../stage-1/FEATURE-INVENTORY.md#home-06-hero-selection-movement-and-size), [HOME-08](../stage-1/FEATURE-INVENTORY.md#home-08-home-for-each-form-factor), [LIB-08](../stage-1/FEATURE-INVENTORY.md#lib-08-browse-collections), [LIB-09](../stage-1/FEATURE-INVENTORY.md#lib-09-manage-collections), [LIB-10](../stage-1/FEATURE-INVENTORY.md#lib-10-smart-collections), [SEARCH-02](../stage-1/FEATURE-INVENTORY.md#search-02-suggestions-worth-choosing), [SEARCH-04](../stage-1/FEATURE-INVENTORY.md#search-04-search-that-forgives), [HOME-09](../stage-1/FEATURE-INVENTORY.md#home-09-latest-what-was-released-most-recently), [SEARCH-07](../stage-1/FEATURE-INVENTORY.md#search-07-episodes-found-by-their-titles), [HOME-11](../stage-1/FEATURE-INVENTORY.md#home-11-home-at-once-refreshed-behind) |
| Needs phases | 1, 2 |
| Expected changes | `Home.kt`, `HomeScreen`, `DetailsScreen`, `SearchScreen`, `SmartQuery`, collection pages |
| Tests | Every row against its rule; the same day, the same Home; fifty queries; twenty seasons; 360 dp |
| Finished when | Every record meets [its criteria](COMPLETION-CRITERIA.md#a-feature). The developer has seen all three pages on phone, tablet, desktop and television |
| Risks | Taste: renders are shown before the pages are finished |
| Devices | Phone, tablet, Fire TV Stick, Windows; Google TV emulator |
| Documents | DESIGN, NAVIGATION, WATCH_STATE, METADATA, tracker B-040 |

## Phase 4: Downloads and profiles

**Objective.** Downloads that take care of themselves, and several people on one device.

**Steps.**

- **4a:** transfers in the background and their rules (DOWN-01, DOWN-10).
- **4b:** the page, queue and storage (DOWN-02 to DOWN-07).
- **4c:** next episodes, finished copies, validity, offline start (DOWN-08, 09, 11, 12).
- **4d:** visibility, preferences, guests, switching, PIN (PROF-01 to PROF-08, PROF-10, PERS-01, PERS-02).

| | |
| --- | --- |
| Records | [DOWN-01](../stage-1/FEATURE-INVENTORY.md#down-01-downloads-continue-in-the-background-on-android), [DOWN-02](../stage-1/FEATURE-INVENTORY.md#down-02-downloading-indicator-in-the-navigation), [DOWN-03](../stage-1/FEATURE-INVENTORY.md#down-03-downloads-page-grid-first), [DOWN-04](../stage-1/FEATURE-INVENTORY.md#down-04-queue-pause-resume-cancel-retry-order), [DOWN-05](../stage-1/FEATURE-INVENTORY.md#down-05-failed-completed-storage-and-destination), [DOWN-06](../stage-1/FEATURE-INVENTORY.md#down-06-several-versions-and-duplicates), [DOWN-07](../stage-1/FEATURE-INVENTORY.md#down-07-shows-by-season), [DOWN-08](../stage-1/FEATURE-INVENTORY.md#down-08-keep-the-next-episodes-ready), [DOWN-09](../stage-1/FEATURE-INVENTORY.md#down-09-what-happens-to-finished-copies), [DOWN-10](../stage-1/FEATURE-INVENTORY.md#down-10-rules-for-network-battery-and-space), [DOWN-11](../stage-1/FEATURE-INVENTORY.md#down-11-is-the-copy-still-the-right-one), [DOWN-12](../stage-1/FEATURE-INVENTORY.md#down-12-offline-that-explains-itself), [PERS-01](../stage-1/FEATURE-INVENTORY.md#pers-01-library-presentation), [PERS-02](../stage-1/FEATURE-INVENTORY.md#pers-02-artwork-preferences), [PROF-01](../stage-1/FEATURE-INVENTORY.md#prof-01-guest-mode), [PROF-02](../stage-1/FEATURE-INVENTORY.md#prof-02-sources-per-profile), [PROF-03](../stage-1/FEATURE-INVENTORY.md#prof-03-downloads-per-profile), [PROF-04](../stage-1/FEATURE-INVENTORY.md#prof-04-playback-preferences-per-profile), [PROF-05](../stage-1/FEATURE-INVENTORY.md#prof-05-interface-preferences-per-profile), [PROF-06](../stage-1/FEATURE-INVENTORY.md#prof-06-better-profile-switching), [PROF-07](../stage-1/FEATURE-INVENTORY.md#prof-07-pin-and-privacy), [PROF-08](../stage-1/FEATURE-INVENTORY.md#prof-08-parental-controls-research), [PROF-10](../stage-1/FEATURE-INVENTORY.md#prof-10-shared-devices) |
| Needs phases | 0, 1, 2 |
| Expected changes | The offline engine, a transfer job and service on Android, Downloads, profile visibility in every read, one migration |
| Tests | A 5 GB copy with the screen off; metered network; random watch states; the isolation test for every new query |
| Finished when | Every record meets [its criteria](COMPLETION-CRITERIA.md#a-feature). A show switched on keeps its next episodes over a week on the phone. No test finds anything of one profile in another |
| Risks | A wrong deletion or a leak. Both rules have tests with random states |
| Devices | Phone and tablet on Wi-Fi and mobile data; Fire TV Stick |
| Documents | OFFLINE, WATCH_STATE, PRIVACY, the store declarations (prepared, not submitted) |

## Phase 5: Background monitoring and notifications

**Objective.** News from the sources with Reflux closed.

**Steps.**

- The engine and its outbox (BG-01, BG-06, SEC-02).
- Android, Windows, Linux (BG-02 to BG-04), televisions (BG-05).
- Events, grouping, preferences, history (NOTIF-01 to NOTIF-07).

| | |
| --- | --- |
| Records | [BG-01](../stage-1/FEATURE-INVENTORY.md#bg-01-background-engine), [BG-02](../stage-1/FEATURE-INVENTORY.md#bg-02-background-checks-on-android), [BG-03](../stage-1/FEATURE-INVENTORY.md#bg-03-background-checks-on-windows), [BG-04](../stage-1/FEATURE-INVENTORY.md#bg-04-background-checks-on-linux), [BG-05](../stage-1/FEATURE-INVENTORY.md#bg-05-new-media-on-televisions), [BG-06](../stage-1/FEATURE-INVENTORY.md#bg-06-cheap-change-signals-for-each-source), [NOTIF-01](../stage-1/FEATURE-INVENTORY.md#notif-01-notification-delivery-and-form), [NOTIF-02](../stage-1/FEATURE-INVENTORY.md#notif-02-episode-film-season-and-library-events), [NOTIF-03](../stage-1/FEATURE-INVENTORY.md#notif-03-download-events), [NOTIF-04](../stage-1/FEATURE-INVENTORY.md#notif-04-source-unavailable-and-restored), [NOTIF-05](../stage-1/FEATURE-INVENTORY.md#notif-05-grouping-and-no-duplicates), [NOTIF-06](../stage-1/FEATURE-INVENTORY.md#notif-06-notification-preferences), [NOTIF-07](../stage-1/FEATURE-INVENTORY.md#notif-07-whats-new-notification-history), [SEC-02](../stage-1/FEATURE-INVENTORY.md#sec-02-secrets-used-in-the-background) |
| Needs phases | 0, 1, 2, 4 |
| Expected changes | A run without a window, a schedule per system, a table of events, Settings, the history page |
| Tests | A crash between finding and telling; two runs at once; a day without opening Reflux; a source away for hours |
| Finished when | Every record meets [its criteria](COMPLETION-CRITERIA.md#a-feature). An episode added at the server leads to one notification within the stated time on phone, tablet, Windows and the Ubuntu VM, or the record says what the system prevented |
| Risks | Makers’ battery rules on HyperOS and Nothing OS |
| Devices | Phone and tablet for at least a day each; Windows; Ubuntu VM; Fire TV Stick |
| Documents | A new product document for monitoring, PRIVACY, INPUT_MODEL |

## Phase 6: Playback depth

**Objective.** What good equipment can do.

**Steps.**

- Observed abilities first (PLAY-14), then passthrough and HDR (PLAY-01 to PLAY-03).
- System controls, media keys, background audio (PLAY-04 to PLAY-06).
- Parts, discs, picture, chapters, tracks, speed, bar (PLAY-07 to PLAY-13, PLAY-15).
- Subtitles (SUB-01 to SUB-04) and playback preferences (PERS-04).

| | |
| --- | --- |
| Records | [PERS-04](../stage-1/FEATURE-INVENTORY.md#pers-04-advanced-playback-preferences), [PLAY-01](../stage-1/FEATURE-INVENTORY.md#play-01-audio-passthrough-on-windows-and-linux), [PLAY-02](../stage-1/FEATURE-INVENTORY.md#play-02-audio-passthrough-on-android-and-televisions), [PLAY-03](../stage-1/FEATURE-INVENTORY.md#play-03-hdr-output-on-the-desktop), [PLAY-04](../stage-1/FEATURE-INVENTORY.md#play-04-background-audio-on-android), [PLAY-05](../stage-1/FEATURE-INVENTORY.md#play-05-desktop-media-keys), [PLAY-06](../stage-1/FEATURE-INVENTORY.md#play-06-system-media-controls), [PLAY-07](../stage-1/FEATURE-INVENTORY.md#play-07-multi-part-films), [PLAY-08](../stage-1/FEATURE-INVENTORY.md#play-08-disc-structures), [PLAY-09](../stage-1/FEATURE-INVENTORY.md#play-09-picture-controls), [PLAY-10](../stage-1/FEATURE-INVENTORY.md#play-10-chapter-navigation), [PLAY-11](../stage-1/FEATURE-INVENTORY.md#play-11-audio-track-selection), [PLAY-12](../stage-1/FEATURE-INVENTORY.md#play-12-video-track-selection), [PLAY-13](../stage-1/FEATURE-INVENTORY.md#play-13-playback-speed), [PLAY-14](../stage-1/FEATURE-INVENTORY.md#play-14-truthful-capability-reporting), [PLAY-15](../stage-1/FEATURE-INVENTORY.md#play-15-seek-bar-space-and-control-density), [SUB-01](../stage-1/FEATURE-INVENTORY.md#sub-01-subtitle-background), [SUB-02](../stage-1/FEATURE-INVENTORY.md#sub-02-subtitle-size), [SUB-03](../stage-1/FEATURE-INVENTORY.md#sub-03-subtitle-position-delay-and-kinds), [SUB-04](../stage-1/FEATURE-INVENTORY.md#sub-04-subtitles-and-the-controls) |
| Needs phases | 1, 2, 4 |
| Expected changes | mpv options and properties, Media3, a media session, native calls on the desktop, the player’s lists |
| Tests | The media matrix; a receiver and an HDR display; subtitles beside every control |
| Finished when | Every record meets [its criteria](COMPLETION-CRITERIA.md#a-feature). Each ability is shown by what was observed. Without the equipment the record stays open as a recorded limit |
| Risks | Equipment that is not there (D-38) |
| Devices | A receiver; an HDR display on Windows; phone, tablet, Fire TV Stick |
| Documents | PLAYBACK, INPUT_MODEL |

## Phase 7: New sources and system integration

**Objective.** More places media can come from, and a better place in the system.

**Steps.**

- Emby, DLNA, Plex Home, opening files (SRC-05 to SRC-08).
- The network permission (SRC-10), input from outside (SEC-04), links (NOTIF-08).
- Windows start and resize (PERF-02, PERF-03).
- Shortcuts, behaviour, Linux sign-ins (PERS-03, PERS-05, LINUX-01).
- Discovery beyond the library, if decided (SEARCH-05).

| | |
| --- | --- |
| Records | [LINUX-01](../stage-1/FEATURE-INVENTORY.md#linux-01-lasting-sign-ins-without-a-secret-service), [NOTIF-08](../stage-1/FEATURE-INVENTORY.md#notif-08-notifications-open-the-right-place), [PERF-02](../stage-1/FEATURE-INVENTORY.md#perf-02-improve-the-start), [PERF-03](../stage-1/FEATURE-INVENTORY.md#perf-03-smooth-window-resizing), [PERS-03](../stage-1/FEATURE-INVENTORY.md#pers-03-keyboard-shortcuts-of-ones-own), [PERS-05](../stage-1/FEATURE-INVENTORY.md#pers-05-how-the-application-behaves), [SEARCH-05](../stage-1/FEATURE-INVENTORY.md#search-05-beyond-ones-own-library), [SEC-04](../stage-1/FEATURE-INVENTORY.md#sec-04-input-from-outside), [SRC-05](../stage-1/FEATURE-INVENTORY.md#src-05-emby), [SRC-06](../stage-1/FEATURE-INVENTORY.md#src-06-dlna), [SRC-07](../stage-1/FEATURE-INVENTORY.md#src-07-plex-home-managed-users), [SRC-08](../stage-1/FEATURE-INVENTORY.md#src-08-open-with-reflux), [SRC-10](../stage-1/FEATURE-INVENTORY.md#src-10-access-to-the-local-network-on-android-17) |
| Needs phases | 0, 1, 2, 3, 5 |
| Expected changes | Two adapters, an XML reader with limits, file associations, the desktop’s start and resize paths |
| Tests | Fixture servers; hostile files; PERF-01’s protocol again; resize frames |
| Finished when | Every record meets [its criteria](COMPLETION-CRITERIA.md#a-feature). Each adapter passes the same contract tests as Jellyfin. The targets of D-39 are met or the remaining cause is named |
| Risks | Terms of others; a security review for LINUX-01 |
| Devices | Windows; phone and tablet; an Emby and a DLNA server |
| Documents | ARCHITECTURE, METADATA, PRIVACY, THIRD-PARTY |

## Phase 8: Updates and distribution

**Objective.** Beta 4 is the first version that can tell its users about the next one.

**Steps.**

- The signed release file and its check (UPD-01, UPD-02, SEC-03).
- Windows, Linux, the two stores (UPD-03 to UPD-06).
- Channels, kinds, what changed, urgent ones (UPD-07, UPD-08, UPD-10, UPD-11).
- Signing (WIN-02).

| | |
| --- | --- |
| Records | [SEC-03](../stage-1/FEATURE-INVENTORY.md#sec-03-integrity-of-updates), [UPD-01](../stage-1/FEATURE-INVENTORY.md#upd-01-release-information-the-application-can-trust), [UPD-02](../stage-1/FEATURE-INVENTORY.md#upd-02-check-and-notice), [UPD-03](../stage-1/FEATURE-INVENTORY.md#upd-03-updating-on-windows), [UPD-04](../stage-1/FEATURE-INVENTORY.md#upd-04-updating-on-linux), [UPD-05](../stage-1/FEATURE-INVENTORY.md#upd-05-updating-through-google-play), [UPD-06](../stage-1/FEATURE-INVENTORY.md#upd-06-updating-through-the-amazon-appstore), [UPD-07](../stage-1/FEATURE-INVENTORY.md#upd-07-release-channels), [UPD-08](../stage-1/FEATURE-INVENTORY.md#upd-08-kinds-of-update), [UPD-10](../stage-1/FEATURE-INVENTORY.md#upd-10-what-changed), [UPD-11](../stage-1/FEATURE-INVENTORY.md#upd-11-security-critical-updates), [WIN-02](../stage-1/FEATURE-INVENTORY.md#win-02-a-windows-build-people-can-trust) |
| Needs phases | 0, 2 |
| Expected changes | `release.py`, the release workflow, a file on the website, a notice and a page in the application |
| Tests | Every refusal: wrong signature, old file, no network; an update from one private build to the next on every platform |
| Finished when | Every record meets [its criteria](COMPLETION-CRITERIA.md#a-feature). A private build finds, checks and installs the next one on Windows. The stores’ versions send people to the store |
| Risks | The key: who keeps it, and what happens if it is lost (D-37) |
| Devices | Windows VM and computer; phone; Ubuntu VM |
| Documents | RELEASE, VERSIONING, PRIVACY, LINUX-PACKAGES |

## Phase 9: Website

**Objective.** The new site, finished and not deployed.

**Steps.**

- Direction, navigation, home page, exploded view (WEB-01 to WEB-04).
- Pictures and films (WEB-05, WEB-06).
- Feature, platform, source, download and help pages (WEB-07 to WEB-11).
- Accessible, fast, strict (WEB-12).

| | |
| --- | --- |
| Records | [WEB-01](../stage-1/FEATURE-INVENTORY.md#web-01-website-direction), [WEB-02](../stage-1/FEATURE-INVENTORY.md#web-02-navigation-bar), [WEB-03](../stage-1/FEATURE-INVENTORY.md#web-03-home-page), [WEB-04](../stage-1/FEATURE-INVENTORY.md#web-04-exploded-view-of-the-interface), [WEB-05](../stage-1/FEATURE-INVENTORY.md#web-05-pictures-from-the-real-product), [WEB-06](../stage-1/FEATURE-INVENTORY.md#web-06-film-imagery), [WEB-07](../stage-1/FEATURE-INVENTORY.md#web-07-feature-pages), [WEB-08](../stage-1/FEATURE-INVENTORY.md#web-08-platform-pages), [WEB-09](../stage-1/FEATURE-INVENTORY.md#web-09-source-pages), [WEB-10](../stage-1/FEATURE-INVENTORY.md#web-10-downloads-releases-and-channels), [WEB-11](../stage-1/FEATURE-INVENTORY.md#web-11-help-and-documentation-pages), [WEB-12](../stage-1/FEATURE-INVENTORY.md#web-12-accessible-fast-and-strict) |
| Needs phases | 8 |
| Expected changes | `website/` only, and a renderer of layers in the application’s tests |
| Tests | The site’s checks at every width; keyboard; reduced motion; the strict content policy |
| Finished when | Every record meets [its criteria](COMPLETION-CRITERIA.md#a-feature). Everything shown exists in the build of `beta-4`. The site says which version has it |
| Risks | Showing what testers do not have yet: the site is not deployed before the build is published |
| Devices | Browsers on phone, tablet and desktop |
| Documents | WEBSITE |

## Phase 10: Convergence

**Objective.** One build on which everything is finished.

**Steps.**

- The whole by keyboard and with assistive technology (UX-20, UX-21).
- The security and privacy review (SEC-05).
- 8BitDo on Linux (LINUX-03).
- Seasons and episodes presented (DETAIL-06, proposed 2026-12-15); the menu sounds checked on devices (UX-29).
- Open ends from earlier phases; the changelog; hand-over to Stage 3 (QA-03, QA-04, WEB-13).

| | |
| --- | --- |
| Records | [LINUX-03](../stage-1/FEATURE-INVENTORY.md#linux-03-8bitdo-controllers-on-linux), [QA-03](../stage-1/FEATURE-INVENTORY.md#qa-03-qualification-on-every-platform-and-input), [QA-04](../stage-1/FEATURE-INVENTORY.md#qa-04-the-seventeen-criteria-of-10), [SEC-05](../stage-1/FEATURE-INVENTORY.md#sec-05-security-and-privacy-review-of-10), [UX-20](../stage-1/FEATURE-INVENTORY.md#ux-20-everything-by-keyboard), [UX-21](../stage-1/FEATURE-INVENTORY.md#ux-21-focus-and-assistive-technology-during-movement), [WEB-13](../stage-1/FEATURE-INVENTORY.md#web-13-production-check-and-launch) |
| Needs phases | 0, 2, 5, 7, 8, 9 |
| Expected changes | Corrections only |
| Tests | The full regression in CI; a first pass of the platform matrix |
| Finished when | Every record meets [its criteria](COMPLETION-CRITERIA.md#a-feature). [The stage’s completion](COMPLETION-CRITERIA.md#the-stage) |
| Risks | A long tail: what is not finished is decided on, not carried quietly |
| Devices | All of them |
| Documents | Every document of the product; ROADMAP |
