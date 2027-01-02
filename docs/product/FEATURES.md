# Feature inventory

Every feature of the Beta 4 Completion Programme, one record each: 178 records and 401 acceptance criteria, as of 2026-12-14 (four added to HOME-06 that day). **Counted again 2026-12-17:**

- 188 records and 465 criteria written here.
- UX-30's 8 criteria are written in [ACCEPTANCE-CRITERIA.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/ACCEPTANCE-CRITERIA.md) only; its record here points to them.
- The programme has 473 criteria in all. The scope they come from is [PRODUCT-SCOPE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/PRODUCT-SCOPE.md); where each V1.x item went is [V1X-ROADMAP-ABSORPTION.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/V1X-ROADMAP-ABSORPTION.md); the criteria alone are in [ACCEPTANCE-CRITERIA.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/ACCEPTANCE-CRITERIA.md).

## Rules for every criterion

1. A criterion is met by evidence in [VERIFICATION.md](../verification/VERIFICATION.md) that names the build, the environment and the result. Emulator, VM and container results are called that and never stand for a physical device.
2. A feature is done only when, beside its own criteria:
   - it works on every platform its record names, with every input that platform has: touch, pointer, keyboard, controller, remote;
   - its empty, loading, error, away and locked states exist;
   - a screen reader names it and its changes, text at 200 % does not break it, and reduced motion is respected;
   - nothing of one profile is shown to another;
   - no secret, title or address reaches a log;
   - its tests run in CI, and the full `./gradlew check` passes;
   - its review sheet ([UX-22](#ux-22-principles-as-a-check-not-a-poster)) is complete, if it has an interface;
   - the product documents and the tracker say what was built.
3. A target that has not been measured is marked as proposed. It becomes a criterion when the developer accepts it.
4. A criterion that cannot be tested for want of hardware stays open as a recorded limit. It is neither met nor dropped.

## How to read a record

- **Status today** is what the code did when the record was written, not what it does now, unless the record gives a later date: on the starting commit (`97617b7`); for the records of Phases 0 to 2 it is what the code does after Run 1, with the evidence for each criterion in [RUN-1-CLOSURE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#criteria). Their fields "Evidence", "Tests today" and "Tests missing" still describe the start. One of: Implemented and verified; Implemented, needs refinement; Partially implemented; Missing; Research required; Blocked by an external dependency; Not applicable. *Implemented and verified* rests on the automated tests or recorded runs the record names; it is not a claim about a physical device unless it says so.
- **Plan** is one of: Approved; Proposed; Pending developer decision; Deferred with explicit justification; Rejected with explicit justification. *Approved* means that the developer placed the item in 1.0 on 2026-12-13 ([D-01, D-04, D-48](../decisions/DECISIONS.md#beta-4-programme)), to be built in Beta 4; the behaviour described is the plan for it and can be corrected while it is built. *Proposed* marks work that the research found necessary and the developer has not named.
- **Priority** is order, not permission to drop: **P0** others depend on it, or it guards people's data; **P1** central to 1.0; **P2** valuable, after P1; **P3** smallest effect.
- **Complexity** (S, M, L, XL) is a comparison between records, **not a promise of time**.
- **Phase** is the proposed phase of [Stage 2](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/IMPLEMENTATION-PHASES.md); the number after it is the [workstream](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/WORKSTREAMS.md).
- "All" platforms: Android phone and tablet, Android TV and Google TV, Fire TV, Windows, Linux.

## Summary

**Counted from the index below on 2026-12-27:** 202 records, Beta 5's among them. "Status today" is mostly older than Beta 4's and Beta 5's work ([how to read it](#how-to-read-a-record)): "Missing" here does not say that a feature is missing now. How far each criterion of Beta 4 is shown is in [CRITERIA.md](CRITERIA.md), Beta 5's in [BETA-5.md](../roadmap/releases/BETA-5.md#state).

| Status today | Records |   | Plan | Records |   | Priority | Records |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Implemented and verified | 56 | | Approved | 177 | | P0 | 45 |
| Implemented, needs refinement | 53 | | Approved for Beta 5 | 14 | | P1 | 103 |
| Partially implemented | 43 | | Proposed | 6 | | P2 | 46 |
| Missing | 42 | | Pending developer decision | 4 | | P3 | 8 |
| Research required | 7 | | Deferred with explicit justification | 0 | |  |  |
| Blocked by an external dependency | 1 | | Rejected with explicit justification | 1 | |  |  |
| Not applicable | 0 | |  |  | |  |  |

| ID | Feature | Status today | Plan | Priority | Size | Phase |
| --- | --- | --- | --- | --- | --- | --- |
| [LIB-01](#lib-01-multi-library-membership) | Multi-library membership | Implemented and verified | Approved | P0 | L | 1 / 1 |
| [LIB-02](#lib-02-server-libraries-in-the-main-navigation) | Server libraries in the main navigation | Implemented and verified | Approved | P1 | S | 1 / 1 |
| [LIB-03](#lib-03-sort-movies) | Sort Movies | Implemented and verified | Approved | P0 | M | 1 / 1 |
| [LIB-04](#lib-04-sort-shows) | Sort Shows | Implemented and verified | Approved | P0 | M | 1 / 1 |
| [LIB-05](#lib-05-filter-movies) | Filter Movies | Implemented and verified | Approved | P0 | M | 1 / 1 |
| [LIB-06](#lib-06-filter-shows) | Filter Shows | Implemented and verified | Approved | P0 | M | 1 / 1 |
| [LIB-07](#lib-07-combined-filters-clearing-and-persistence) | Combined filters, clearing and persistence | Implemented and verified | Approved | P0 | M | 1 / 1 |
| [LIB-08](#lib-08-browse-collections) | Browse collections | Partially implemented | Approved | P1 | M | 3 / 1 |
| [LIB-09](#lib-09-manage-collections) | Manage collections | Partially implemented | Approved | P1 | M | 3 / 1 |
| [LIB-10](#lib-10-smart-collections) | Smart collections | Partially implemented | Approved | P2 | S | 3 / 1 |
| [LIB-11](#lib-11-truthful-library-facts) | Truthful library facts | Implemented and verified | Approved | P0 | M | 1 / 1 |
| [LIB-12](#lib-12-films-and-shows-in-untidy-folders) | Films and shows in untidy folders | Implemented and verified | Approved | P1 | M | 1 / 2 |
| [LIB-13](../roadmap/releases/BETA-5.md#lib-13-collections-from-the-server-and-from-reflux) | Collections from the server and from Reflux | Implemented, needs refinement | Approved for Beta 5 | P1 | M | Beta 5 |
| [SRC-01](#src-01-pin-sources-and-libraries-to-the-sidebar) | Pin sources and libraries to the sidebar | Implemented and verified | Approved | P0 | L | 1 / 2 |
| [SRC-02](#src-02-pinned-page-for-films-only) | Pinned page for films only | Implemented and verified | Approved | P0 | M | 1 / 2 |
| [SRC-03](#src-03-pinned-page-for-shows-only) | Pinned page for shows only | Implemented and verified | Approved | P0 | S | 1 / 2 |
| [SRC-04](#src-04-pinned-page-with-films-and-shows) | Pinned page with films and shows | Implemented and verified | Approved | P0 | M | 1 / 2 |
| [SRC-05](#src-05-emby) | Emby | Missing | Approved | P1 | L | 7 / 2 |
| [SRC-06](#src-06-dlna) | DLNA | Missing | Approved | P2 | L | 7 / 2 |
| [SRC-07](#src-07-plex-home-managed-users) | Plex Home managed users | Missing | Approved | P2 | M | 7 / 2 |
| [SRC-08](#src-08-open-with-reflux) | Open with Reflux | Missing | Approved | P2 | M | 7 / 2 |
| [SRC-09](#src-09-casting-reassessment) | Casting reassessment | Implemented and verified | Rejected with explicit justification | P3 | XL | 0 / 2 |
| [SRC-10](#src-10-access-to-the-local-network-on-android-17) | Access to the local network on Android 17 | Built (Beta 6) | In Beta 6 | P1 | M | 7 / 13 |
| [SRC-11](#src-11-folders-as-pages-and-pins) | Folders as pages and pins | Implemented and verified | Approved | P1 | M | 1 / 2 |
| [SRC-12](#src-12-source-library-folder-and-collection-told-apart) | Source, library, folder and collection told apart | Implemented and verified | Approved | P1 | S | 1 / 2 |
| [SRC-13](../roadmap/releases/BETA-5.md#src-13-sources-and-pinned-places) | Sources and pinned places | Implemented, needs refinement | Approved for Beta 5 | P1 | M | Beta 5 |
| [HOME-01](#home-01-discovery-rows) | Discovery rows | Implemented, needs refinement | Approved | P1 | M | 3 / 3 |
| [HOME-02](#home-02-recently-added-that-means-something) | Recently Added that means something | Implemented, needs refinement | Approved | P1 | S | 3 / 3 |
| [HOME-03](#home-03-customisable-home-sections) | Customisable Home sections | Partially implemented | Approved | P1 | M | 3 / 3 |
| [HOME-04](#home-04-a-home-layout-for-each-profile) | A Home layout for each profile | Implemented, needs refinement | Approved | P1 | S | 3 / 3 |
| [HOME-05](#home-05-rows-that-explain-themselves) | Rows that explain themselves | Implemented and verified | Approved | P1 | S | 3 / 3 |
| [HOME-06](#home-06-hero-selection-movement-and-size) | Hero: selection, movement and size | Implemented, needs refinement | Approved | P2 | M | 3 / 3 |
| [HOME-07](#home-07-home-stays-where-it-was) | Home stays where it was | Implemented, needs refinement | Approved | P0 | M | 1 / 3 |
| [HOME-08](#home-08-home-for-each-form-factor) | Home for each form factor | Implemented, needs refinement | Approved | P2 | M | 3 / 3 |
| [HOME-09](#home-09-latest-what-was-released-most-recently) | Latest: what was released most recently | Missing | Approved | P1 | S | 3 / 3 |
| [HOME-10](#home-10-recommendations-made-on-the-device) | Recommendations made on the device | Missing | Proposed | P2 | M | 3+ / 3 |
| [HOME-11](#home-11-home-at-once-refreshed-behind) | Home at once, refreshed behind | Partially implemented | Approved | P1 | M | 3 / 3 |
| [HOME-12](#home-12-a-curated-home) | A curated Home | Missing | Approved | P1 | M | Run 3 |
| [HOME-13](../roadmap/releases/BETA-5.md#home-13-recently-added-is-never-nearly-empty) | Recently Added is never nearly empty | Implemented, needs refinement | Approved for Beta 5 | P1 | M | Beta 5 |
| [SEARCH-01](#search-01-search-ready-at-once) | Search ready at once | Implemented and verified | Approved | P0 | M | 1 / 17 |
| [SEARCH-02](#search-02-suggestions-worth-choosing) | Suggestions worth choosing | Implemented, needs refinement | Approved | P1 | M | 3 / 17 |
| [SEARCH-03](#search-03-the-search-field-stays-in-reach) | The search field stays in reach | Implemented and verified | Approved | P1 | S | 2 / 17 |
| [SEARCH-04](#search-04-search-that-forgives) | Search that forgives | Partially implemented | Approved | P1 | L | 3 / 17 |
| [SEARCH-05](#search-05-beyond-ones-own-library) | Beyond one's own library | Research required | Pending developer decision | P2 | L | 7 / 17 |
| [SEARCH-06](#search-06-search-on-a-phone) | Search on a phone | Implemented and verified | Approved | P1 | M | 2 / 17 |
| [SEARCH-07](#search-07-episodes-found-by-their-titles) | Episodes found by their titles | Partially implemented | Approved | P1 | S | 3 / 17 |
| [DETAIL-01](#detail-01-details-page-order-and-actions) | Details page: order and actions | Implemented, needs refinement | Approved | P1 | L | 3 / 18 |
| [DETAIL-02](#detail-02-more-like-this) | More like this | Missing | Approved | P1 | M | 3 / 18 |
| [DETAIL-03](#detail-03-faces-that-fit) | Faces that fit | Implemented and verified | Approved | P2 | S | 2 / 18 |
| [DETAIL-04](#detail-04-episodes-on-a-phone) | Episodes on a phone | Implemented, needs refinement | Approved | P1 | M | 3 / 18 |
| [DETAIL-05](#detail-05-changing-the-season) | Changing the season | Implemented, needs refinement | Approved | P1 | M | 3 / 18 |
| [DETAIL-06](#detail-06-seasons-and-episodes-presented) | Seasons and episodes, presented | Missing | Proposed | P2 | M | 10 / 18 |
| [DETAIL-7](../roadmap/releases/BETA-5.md#detail-7-the-episodes-of-a-show) | The episodes of a show | Implemented, needs refinement | Approved for Beta 5 | P1 | M | Beta 5 |
| [PLAY-01](#play-01-audio-passthrough-on-windows-and-linux) | Audio passthrough on Windows and Linux | Missing | Approved | P1 | L | 6 / 4 |
| [PLAY-02](#play-02-audio-passthrough-on-android-and-televisions) | Audio passthrough on Android and televisions | Partially implemented | Approved | P1 | M | 6 / 4 |
| [PLAY-03](#play-03-hdr-output-on-the-desktop) | HDR output on the desktop | Research required | Approved | P1 | M | 6 / 4 |
| [PLAY-04](#play-04-background-audio-on-android) | Background audio on Android | Missing | Approved | P1 | M | 6 / 4 |
| [PLAY-05](#play-05-desktop-media-keys) | Desktop media keys | Partially implemented | Approved | P1 | S | 6 / 4 |
| [PLAY-06](#play-06-system-media-controls) | System media controls | Partially implemented | Approved | P1 | L | 6 / 4 |
| [PLAY-07](#play-07-multi-part-films) | Multi-part films | Partially implemented | Approved | P2 | M | 6 / 4 |
| [PLAY-08](#play-08-disc-structures) | Disc structures | Missing | Approved | P3 | L | 6 / 4 |
| [PLAY-09](#play-09-picture-controls) | Picture controls | Missing | Approved | P2 | M | 6 / 5 |
| [PLAY-10](#play-10-chapter-navigation) | Chapter navigation | Implemented, needs refinement | Approved | P2 | S | 6 / 4 |
| [PLAY-11](#play-11-audio-track-selection) | Audio-track selection | Implemented, needs refinement | Approved | P1 | S | 6 / 4 |
| [PLAY-12](#play-12-video-track-selection) | Video-track selection | Partially implemented | Approved | P3 | S | 6 / 4 |
| [PLAY-13](#play-13-playback-speed) | Playback speed | Implemented, needs refinement | Approved | P2 | S | 6 / 4 |
| [PLAY-14](#play-14-truthful-capability-reporting) | Truthful capability reporting | Partially implemented | Approved | P0 | M | 6 / 4 |
| [PLAY-15](#play-15-seek-bar-space-and-control-density) | Seek-bar space and control density | Implemented and verified | Approved | P1 | S | 6 / 4 |
| [PLAY-16](#play-16-volume-and-fullscreen-that-do-only-what-they-are-asked) | Volume and fullscreen that do only what they are asked | Partially implemented | Proposed | P1 | M | 3+ / 4 |
| [PLAY-17](#play-17-the-systems-own-volume-on-the-desktop) | The system's own volume on the desktop | Research required | Pending developer decision | P1 | L | Run 3 |
| [PLAY-18](../roadmap/releases/BETA-5.md#play-18-one-layout-of-the-players-controls) | One layout of the player's controls | Implemented and verified | Approved for Beta 5 | P1 | M | Beta 5 |
| [PLAY-19](../roadmap/releases/BETA-5.md#play-19-the-volume-can-be-seen) | The volume can be seen | Implemented and verified | Approved for Beta 5 | P1 | M | Beta 5 |
| [PLAY-20](../roadmap/releases/BETA-5.md#play-20-the-volume-by-finger-phone-and-tablet) | The volume by finger | Implemented, needs refinement | Approved for Beta 5 | P1 | M | Beta 5 |
| [PLAY-21](../roadmap/releases/BETA-5.md#play-21-the-volume-by-remote-controller-and-keyboard) | The volume by remote, controller and keyboard | Implemented and verified | Approved for Beta 5 | P1 | M | Beta 5 |
| [PLAY-22](../roadmap/releases/BETA-5.md#play-22-hold-for-double-speed-phone-and-tablet) | Hold for double speed, by every input since Beta 6; held on, the picture is clear after 2.5 s | Implemented, needs refinement | Approved for Beta 5 | P1 | M | Beta 5 |
| [PLAY-23](../roadmap/releases/BETA-5.md#play-23-a-jump-shows-what-it-did) | A jump shows what it did | Implemented and verified | Approved for Beta 5 | P1 | M | Beta 5 |
| [PLAY-24](../roadmap/releases/BETA-5.md#play-24-dividers-in-the-players-lists) | Dividers in the player's lists | Implemented and verified | Approved for Beta 5 | P1 | M | Beta 5 |
| [B-294](../roadmap/releases/BETA-5.md#b-294-a-click-on-the-player-makes-reflux-the-active-window-desktop) | A click on the player makes Reflux the active window (desktop) | Implemented and verified | Approved for Beta 5 | P1 | S | Beta 5 |
| [SUB-01](#sub-01-subtitle-background) | Subtitle background | Implemented and verified | Approved | P2 | S | 6 / 5 |
| [SUB-02](#sub-02-subtitle-size) | Subtitle size | Implemented, needs refinement | Approved | P2 | S | 6 / 5 |
| [SUB-03](#sub-03-subtitle-position-delay-and-kinds) | Subtitle position, delay and kinds | Partially implemented | Approved | P1 | S | 6 / 5 |
| [SUB-04](#sub-04-subtitles-and-the-controls) | Subtitles and the controls | Implemented, needs refinement | Approved | P1 | S | 6 / 5 |
| [BG-01](#bg-01-background-engine) | Background engine | Missing | Approved | P0 | L | 5 / 6 |
| [BG-02](#bg-02-background-checks-on-android) | Background checks on Android | Missing | Approved | P0 | M | 5 / 6 |
| [BG-03](#bg-03-background-checks-on-windows) | Background checks on Windows | Missing | Approved | P1 | L | 5 / 6 |
| [BG-04](#bg-04-background-checks-on-linux) | Background checks on Linux | Missing | Approved | P1 | L | 5 / 6 |
| [BG-05](#bg-05-new-media-on-televisions) | New media on televisions | Partially implemented | Approved | P2 | M | 5 / 6 |
| [BG-06](#bg-06-cheap-change-signals-for-each-source) | Cheap change signals for each source | Partially implemented | Approved | P1 | L | 5 / 6 |
| [NOTIF-01](#notif-01-notification-delivery-and-form) | Notification delivery and form | Missing | Approved | P0 | L | 5 / 6 |
| [NOTIF-02](#notif-02-episode-film-season-and-library-events) | Episode, film, season and library events | Missing | Approved | P0 | M | 5 / 6 |
| [NOTIF-03](#notif-03-download-events) | Download events | Missing | Approved | P1 | S | 5 / 6 |
| [NOTIF-04](#notif-04-source-unavailable-and-restored) | Source unavailable and restored | Partially implemented | Approved | P2 | S | 5 / 6 |
| [NOTIF-05](#notif-05-grouping-and-no-duplicates) | Grouping and no duplicates | Missing | Approved | P0 | M | 5 / 6 |
| [NOTIF-06](#notif-06-notification-preferences) | Notification preferences | Missing | Approved | P0 | M | 5 / 6 |
| [NOTIF-07](#notif-07-whats-new-notification-history) | What's new: notification history | Missing | Approved | P0 | M | 5 / 6 |
| [NOTIF-08](#notif-08-notifications-open-the-right-place) | Notifications open the right place | Partially implemented | Approved | P1 | M | 7 / 6 |
| [DOWN-01](#down-01-downloads-continue-in-the-background-on-android) | Downloads continue in the background on Android | Missing | Approved | P1 | L | 4 / 7 |
| [DOWN-02](#down-02-downloading-indicator-in-the-navigation) | Downloading indicator in the navigation | Implemented, needs refinement | Approved | P1 | S | 4 / 7 |
| [DOWN-03](#down-03-downloads-page-grid-first) | Downloads page: grid first | Implemented, needs refinement | Approved | P1 | M | 4 / 7 |
| [DOWN-04](#down-04-queue-pause-resume-cancel-retry-order) | Queue: pause, resume, cancel, retry, order | Partially implemented | Approved | P2 | M | 4 / 7 |
| [DOWN-05](#down-05-failed-completed-storage-and-destination) | Failed, completed, storage and destination | Partially implemented | Approved | P2 | M | 4 / 7 |
| [DOWN-06](#down-06-several-versions-and-duplicates) | Several versions and duplicates | Partially implemented | Approved | P2 | S | 4 / 7 |
| [DOWN-07](#down-07-shows-by-season) | Shows by season | Missing | Approved | P1 | S | 4 / 7 |
| [DOWN-08](#down-08-keep-the-next-episodes-ready) | Keep the next episodes ready | Missing | Approved | P1 | L | 4 / 7 |
| [DOWN-09](#down-09-what-happens-to-finished-copies) | What happens to finished copies | Missing | Approved | P1 | M | 4 / 7 |
| [DOWN-10](#down-10-rules-for-network-battery-and-space) | Rules for network, battery and space | Missing | Approved | P1 | M | 4 / 7 |
| [DOWN-11](#down-11-is-the-copy-still-the-right-one) | Is the copy still the right one? | Missing | Approved | P2 | M | 4 / 7 |
| [DOWN-12](#down-12-offline-that-explains-itself) | Offline that explains itself | Partially implemented | Approved | P1 | M | 4 / 7 |
| [DOWN-13](#down-13-share-export-and-manage-several-downloads) | Share, export and manage several downloads | Implemented, needs refinement | Approved for Beta 5 | P1 | L | Beta 5 |
| [PROF-01](#prof-01-guest-mode) | Guest mode | Missing | Approved | P2 | M | 4 / 8 |
| [PROF-02](#prof-02-sources-per-profile) | Sources per profile | Partially implemented | Approved | P1 | L | 4 / 8 |
| [PROF-03](#prof-03-downloads-per-profile) | Downloads per profile | Partially implemented | Approved | P1 | M | 4 / 8 |
| [PROF-04](#prof-04-playback-preferences-per-profile) | Playback preferences per profile | Partially implemented | Approved | P1 | M | 4 / 8 |
| [PROF-05](#prof-05-interface-preferences-per-profile) | Interface preferences per profile | Partially implemented | Approved | P2 | M | 4 / 8 |
| [PROF-06](#prof-06-better-profile-switching) | Better profile switching | Implemented, needs refinement | Approved | P1 | S | 4 / 8 |
| [PROF-07](#prof-07-pin-and-privacy) | PIN and privacy | Implemented, needs refinement | Approved | P1 | M | 4 / 8 |
| [PROF-08](#prof-08-parental-controls-research) | Parental controls research | Research required | Pending developer decision | P2 | L | 4 / 8 |
| [PROF-09](#prof-09-isolation-between-profiles-proven) | Isolation between profiles, proven | Implemented, needs refinement | Approved | P0 | M | 0 / 8 |
| [PROF-10](#prof-10-shared-devices) | Shared devices | Partially implemented | Approved | P2 | M | 4 / 8 |
| [PERS-01](#pers-01-library-presentation) | Library presentation | Missing | Approved | P2 | M | 4 / 9 |
| [PERS-02](#pers-02-artwork-preferences) | Artwork preferences | Partially implemented | Approved | P2 | M | 4 / 9 |
| [PERS-03](#pers-03-keyboard-shortcuts-of-ones-own) | Keyboard shortcuts of one's own | Missing | Approved | P2 | M | 7 / 9 |
| [PERS-04](#pers-04-advanced-playback-preferences) | Advanced playback preferences | Partially implemented | Approved | P2 | M | 6 / 9 |
| [PERS-05](#pers-05-how-the-application-behaves) | How the application behaves | Partially implemented | Approved | P3 | S | 7 / 9 |
| [PERS-06](#pers-06-settings-structure-and-search) | Settings: structure and search | Implemented and verified | Approved | P0 | M | 2 / 9 |
| [UPD-01](#upd-01-release-information-the-application-can-trust) | Release information the application can trust | Missing | Approved | P1 | M | 8 / 10 |
| [UPD-02](#upd-02-check-and-notice) | Check and notice | Missing | Approved | P1 | M | 8 / 10 |
| [UPD-03](#upd-03-updating-on-windows) | Updating on Windows | Partially implemented | Approved | P2 | L | 8 / 10 |
| [UPD-04](#upd-04-updating-on-linux) | Updating on Linux | Missing | Approved | P1 | S | 8 / 10 |
| [UPD-05](#upd-05-updating-through-google-play) | Updating through Google Play | Implemented, needs refinement | Approved | P2 | S | 8 / 10 |
| [UPD-06](#upd-06-updating-through-the-amazon-appstore) | Updating through the Amazon Appstore | Implemented, needs refinement | Approved | P2 | S | 8 / 10 |
| [UPD-07](#upd-07-release-channels) | Release channels | Partially implemented | Approved | P1 | S | 8 / 10 |
| [UPD-08](#upd-08-kinds-of-update) | Kinds of update | Partially implemented | Approved | P1 | S | 8 / 10 |
| [UPD-09](#upd-09-recovery-backup-before-the-library-changes) | Recovery: backup before the library changes | Implemented and verified | Approved | P0 | M | 0 / 10 |
| [UPD-10](#upd-10-what-changed) | What changed | Partially implemented | Approved | P2 | S | 8 / 10 |
| [UPD-11](#upd-11-security-critical-updates) | Security-critical updates | Missing | Approved | P1 | S | 8 / 10 |
| [UPD-12](#upd-12-a-release-line-for-beta-4) | A release line for Beta 4 | Implemented, needs refinement | Approved | P0 | S | 0 / 10 |
| [PERF-01](#perf-01-measure-the-windows-start) | Measure the Windows start | Implemented and verified | Approved | P0 | M | 0 / 11 |
| [PERF-02](#perf-02-improve-the-start) | Improve the start | Research required | Approved | P1 | L | 7 / 11 |
| [PERF-03](#perf-03-smooth-window-resizing) | Smooth window resizing | Research required | Approved | P1 | M | 7 / 11 |
| [PERF-04](#perf-04-measure-androids-start-and-home) | Measure Android's start and Home | Implemented, needs refinement | Approved | P0 | M | 0 / 11 |
| [PERF-05](#perf-05-a-start-that-shows-the-library-first) | A start that shows the library first | Implemented and verified | Approved | P0 | L | 1 / 11 |
| [WIN-01](#win-01-arrow-keys-that-stop-seeking-during-playback) | Arrow keys that stop seeking during playback | Implemented, needs refinement | Approved | P0 | S | 0 / 12 |
| [WIN-02](#win-02-a-windows-build-people-can-trust) | A Windows build people can trust | Blocked by an external dependency | Pending developer decision | P1 | M | 8 / 12 |
| [LINUX-01](#linux-01-lasting-sign-ins-without-a-secret-service) | Lasting sign-ins without a Secret Service | Partially implemented | Approved | P2 | L | 7 / 12 |
| [LINUX-02](#linux-02-flatpak-evaluation) | Flatpak evaluation | Implemented and verified | Approved | P3 | L | 0 / 12 |
| [LINUX-03](#linux-03-8bitdo-controllers-on-linux) | 8BitDo controllers on Linux | Implemented, needs refinement | Approved | P1 | S | 10 / 12 |
| [LINUX-04](../roadmap/releases/BETA-5.md#linux-04-reflux-setup-for-linux) | Reflux Setup for Linux | Implemented, needs refinement | Approved for Beta 5 | P0 | XL | Beta 5 |
| [UX-01](#ux-01-sidebar-that-collapses-as-one-movement) | Sidebar that collapses as one movement | Implemented and verified | Approved | P1 | M | 2 / 14 |
| [UX-02](#ux-02-marking-as-watched) | Marking as watched | Implemented and verified | Approved | P1 | M | 2 / 14 |
| [UX-03](#ux-03-adding-to-and-removing-from-favourites) | Adding to and removing from favourites | Implemented and verified | Approved | P1 | S | 2 / 14 |
| [UX-04](#ux-04-icons-that-change-instead-of-being-replaced) | Icons that change instead of being replaced | Implemented and verified | Approved | P1 | M | 2 / 14 |
| [UX-05](#ux-05-pressed-buttons-scale-to-097) | Pressed buttons scale to 0.97 | Implemented and verified | Approved | P1 | S | 2 / 14 |
| [UX-06](#ux-06-wrong-pin-and-password-and-undo) | Wrong PIN and password, and undo | Implemented and verified | Approved | P1 | M | 2 / 14 |
| [UX-07](#ux-07-fields-that-explain-what-is-wrong) | Fields that explain what is wrong | Implemented and verified | Approved | P2 | S | 2 / 14 |
| [UX-08](#ux-08-text-that-dissolves-when-cleared) | Text that dissolves when cleared | Implemented and verified | Approved | P3 | S | 2 / 14 |
| [UX-09](#ux-09-steppers-whose-value-slides) | Steppers whose value slides | Implemented and verified | Approved | P2 | S | 2 / 14 |
| [UX-10](#ux-10-accordions-that-open-smoothly) | Accordions that open smoothly | Implemented and verified | Approved | P2 | S | 2 / 14 |
| [UX-11](#ux-11-tooltips-that-learn) | Tooltips that learn | Implemented and verified | Approved | P2 | S | 2 / 14 |
| [UX-12](#ux-12-appearance-changes-without-a-wave-of-animation) | Appearance changes without a wave of animation | Implemented and verified | Approved | P3 | S | 2 / 14 |
| [UX-13](#ux-13-rows-that-resist-at-their-ends) | Rows that resist at their ends | Implemented and verified | Approved | P3 | S | 2 / 14 |
| [UX-14](#ux-14-one-set-of-motion-rules) | One set of motion rules | Implemented and verified | Approved | P0 | M | 2 / 14 |
| [UX-15](#ux-15-no-jumps-and-no-accidental-overflow) | No jumps and no accidental overflow | Implemented, needs refinement | Approved | P1 | M | 2 / 14 |
| [UX-16](#ux-16-components-refined-not-replaced) | Components refined, not replaced | Implemented, needs refinement | Approved | P1 | L | 2 / 14 |
| [UX-17](#ux-17-typography-and-spacing) | Typography and spacing | Implemented, needs refinement | Approved | P1 | M | 2 / 14 |
| [UX-18](#ux-18-colour-and-depth) | Colour and depth | Implemented and verified | Approved | P2 | M | 2 / 14 |
| [UX-19](#ux-19-empty-loading-and-error-states) | Empty, loading and error states | Implemented, needs refinement | Approved | P1 | M | 2 / 14 |
| [UX-20](#ux-20-everything-by-keyboard) | Everything by keyboard | Implemented, needs refinement | Approved | P1 | M | 10 / 16 |
| [UX-21](#ux-21-focus-and-assistive-technology-during-movement) | Focus and assistive technology during movement | Implemented, needs refinement | Approved | P1 | M | 10 / 16 |
| [UX-22](#ux-22-principles-as-a-check-not-a-poster) | Principles as a check, not a poster | Implemented, needs refinement | Approved | P0 | S | 0 / 14 |
| [UX-23](#ux-23-one-language-for-loading) | One language for loading | Implemented and verified | Approved | P1 | M | 1 / 14 |
| [UX-24](#ux-24-movement-between-pages) | Movement between pages | Implemented, needs refinement | Approved | P1 | L | 2 / 14 |
| [UX-25](#ux-25-a-phone-interface-of-its-own) | A phone interface of its own | Implemented, needs refinement | Approved | P1 | L | 2 / 13 |
| [UX-26](#ux-26-sorting-and-filtering-for-each-kind-of-screen) | Sorting and filtering for each kind of screen | Implemented and verified | Approved | P0 | M | 1 / 14 |
| [UX-27](#ux-27-the-systems-bars-on-android) | The system's bars on Android | Implemented and verified | Approved | P2 | S | 2 / 13 |
| [UX-28](#ux-28-plain-pages-for-lists) | Plain pages for lists | Implemented and verified | Approved | P2 | S | 2 / 14 |
| [UX-29](#ux-29-a-sound-for-refluxs-menus) | A sound for Reflux's menus | Implemented, needs refinement | Proposed | P2 | M | 3, 10 / 14 |
| [UX-30](#ux-30-navigation-that-belongs-to-the-page) | Navigation that belongs to the page | Implemented, needs refinement | Approved | P2 | L | Run 3 |
| [WEB-01](#web-01-website-direction) | Website direction | Implemented, needs refinement | Approved | P0 | M | 9 / 15 |
| [WEB-02](#web-02-navigation-bar) | Navigation bar | Implemented, needs refinement | Approved | P1 | S | 9 / 15 |
| [WEB-03](#web-03-home-page) | Home page | Implemented, needs refinement | Approved | P1 | M | 9 / 15 |
| [WEB-04](#web-04-exploded-view-of-the-interface) | Exploded view of the interface | Missing | Approved | P1 | XL | 9 / 15 |
| [WEB-05](#web-05-pictures-from-the-real-product) | Pictures from the real product | Partially implemented | Approved | P1 | M | 9 / 15 |
| [WEB-06](#web-06-film-imagery) | Film imagery | Research required | Approved | P1 | S | 9 / 15 |
| [WEB-07](#web-07-feature-pages) | Feature pages | Partially implemented | Approved | P1 | M | 9 / 15 |
| [WEB-08](#web-08-platform-pages) | Platform pages | Partially implemented | Approved | P1 | M | 9 / 15 |
| [WEB-09](#web-09-source-pages) | Source pages | Missing | Approved | P2 | M | 9 / 15 |
| [WEB-10](#web-10-downloads-releases-and-channels) | Downloads, releases and channels | Implemented, needs refinement | Approved | P1 | M | 9 / 15 |
| [WEB-11](#web-11-help-and-documentation-pages) | Help and documentation pages | Partially implemented | Approved | P2 | M | 9 / 15 |
| [WEB-12](#web-12-accessible-fast-and-strict) | Accessible, fast and strict | Implemented, needs refinement | Approved | P0 | M | 9 / 15 |
| [WEB-13](#web-13-production-check-and-launch) | Production check and launch | Missing | Approved | P1 | S | 10 / 15 |
| [WEB-14](#web-14-the-public-roadmap) | The public roadmap | Implemented and verified | Approved | P0 | S | 0 / 15 |
| [SEC-01](#sec-01-credentials-of-every-new-source) | Credentials of every new source | Implemented and verified | Approved | P0 | M | 0 / 16 |
| [SEC-02](#sec-02-secrets-used-in-the-background) | Secrets used in the background | Missing | Approved | P0 | M | 5 / 16 |
| [SEC-03](#sec-03-integrity-of-updates) | Integrity of updates | Missing | Approved | P1 | M | 8 / 16 |
| [SEC-04](#sec-04-input-from-outside) | Input from outside | Partially implemented | Approved | P0 | M | 7 / 16 |
| [SEC-05](#sec-05-security-and-privacy-review-of-10) | Security and privacy review of 1.0 | Implemented, needs refinement | Approved | P0 | M | 10 / 16 |
| [QA-01](#qa-01-a-populated-beta-3-library-as-a-fixture) | A populated Beta 3 library as a fixture | Implemented, needs refinement | Proposed | P0 | M | 0 / 16 |
| [QA-02](#qa-02-nothing-that-worked-stops-working) | Nothing that worked stops working | Implemented, needs refinement | Approved | P0 | L | 0 / 16 |
| [QA-03](#qa-03-qualification-on-every-platform-and-input) | Qualification on every platform and input | Partially implemented | Approved | P0 | XL | 10 / 16 |
| [QA-04](#qa-04-the-seventeen-criteria-of-10) | The seventeen criteria of 1.0 | Partially implemented | Approved | P0 | M | 10 / 16 |
| [QA-05](#qa-05-sessions-on-the-phone-and-the-tablet) | Sessions on the phone and the tablet | Implemented and verified | Approved | P0 | M | 0 / 13 |

## LIB: library

### LIB-01 Multi-library membership

| Field | |
| --- | --- |
| Origin | V1.1; B-027 |
| Problem | A server's own library ("Marvel", "Kids") disappears into one Movies grid, and an item in two libraries is listed in only the first. |
| Objective | A work belongs to every library it is in, on every page that shows that library. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#lib-01)) |
| Evidence | `version.section` and `library_section` hold one value; `JellyfinSource.catalog` skips an item already seen in an earlier library. A single library is already a page (`LibraryScope.OfSource`, `SourceLibraryScreen`). |
| Tests today | `SourceSectionsTest` (one library per item), `ProfileMigrationTest`, `LibraryDowngradeTest` |
| Tests missing | An item in two libraries; membership after a rescan that removes one; the migration from a populated Beta 3 library |
| Required behaviour | A join table records every library of a version. Library pages list the work in each; Movies and Shows list it once. A work stays in the unified library while any of its libraries is included. Downloads follow their origin's memberships. |
| Platforms | All |
| Depends on | [QA-01](#qa-01-a-populated-beta-3-library-as-a-fixture) |
| Security and privacy | Every new query stays bound to the active profile (`ProfileIsolationTest` scans the SQL) |
| Accessibility | None of its own; pages that use it carry theirs |
| Performance | The unified reads must not use the join; scoped reads use an index, measured on the 11,000-file fixture |
| Complexity | Large |
| Risk | Medium: a migration of the table every read uses, and an older build refuses the library afterwards |
| Priority | P0: sorting by library, pinning and discovery build on it, and a migration is safest early |
| Decisions open | None. Whether Jellyfin and Plex give one ID or two for such an item is settled first on a fixture server |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 1 (library organisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-LIB-01-1** An item in two Jellyfin libraries appears in both library pages and once in Movies.
- **AC-LIB-01-2** A Beta 3 library migrates with every profile's watch state, favourites, collections and downloads unchanged.
- **AC-LIB-01-3** An item removed from one of its two libraries leaves that page only after the next read.

### LIB-02 Server libraries in the main navigation

| Field | |
| --- | --- |
| Origin | V1.1; B-027 |
| Problem | A server library is three steps away, under Sources. |
| Objective | Every Jellyfin and Plex library can be opened from the main navigation beside Movies and Shows. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#lib-02)) |
| Evidence | `Destination.SourceLibrary` is reached only from `SourcesScreen`; `PrimaryDestinations` is a fixed list of four |
| Tests today | `SourcesUiTest`, `NavigationTest`, `RailEntryTest` (fixed set) |
| Tests missing | A navigation section that carries a source and library; every input reaching it The same for the list of libraries under an opened source. |
| Required behaviour | A library the viewer pins is a navigation entry; every other library stays one step away in Sources. There is one mechanism for both libraries and whole sources (SRC-01). |
| Platforms | All |
| Depends on | [LIB-01](#lib-01-multi-library-membership), [SRC-01](#src-01-pin-sources-and-libraries-to-the-sidebar) |
| Security and privacy | An entry never names another profile's library |
| Accessibility | The entry is announced with its library and source name; focus order follows the visual order |
| Performance | Opening it costs no more than opening Movies |
| Complexity | Small |
| Risk | Low once SRC-01 exists |
| Priority | P1: the most direct answer to B-027 |
| Decisions open | None; [D-22](../decisions/DECISIONS.md#beta-4-programme) is taken |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 1 (library organisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-LIB-02-1** From any page a pinned library opens in one action by touch, pointer, keyboard, controller and remote.
- **AC-LIB-02-2** An unpinned library is still reachable from Sources in at most two actions.

### LIB-03 Sort Movies

| Field | |
| --- | --- |
| Origin | V1.1; B-038; developer requirement 2026-12-13 |
| Problem | Movies can only be read in title order. |
| Objective | The viewer orders Movies by what they are looking for. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#lib-03)) |
| Evidence | `presentMovies` orders by sort key and year; `BrowseScreen` has no control |
| Tests today | None for sorting |
| Tests missing | Order with empty values, both directions, options hidden when no film has the value |
| Required behaviour | Title, year, date added, rating, runtime and recently watched, each ascending or descending. Films without the value come last in both directions. A sort no film supports is not offered. Progress is a filter, not a sort: only part-watched films have one. |
| Platforms | All |
| Depends on | [LIB-07](#lib-07-combined-filters-clearing-and-persistence), [LIB-11](#lib-11-truthful-library-facts) |
| Security and privacy | Recently watched reads only the active profile's state |
| Accessibility | The control states the current order and direction; the result count is announced after a change |
| Performance | No library reload per change; measured on the 11,000-file fixture |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: the most-asked library gap |
| Decisions open | None; [D-23](../decisions/DECISIONS.md#beta-4-programme) is taken |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 1 (library organisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-LIB-03-1** Each offered sort orders a fixture with missing values exactly as specified, in both directions.
- **AC-LIB-03-2** A sort with no data in the library is not offered.
- **AC-LIB-03-3** Changing the order on the 11,000-file fixture runs no scan and no library reload, and its time is recorded.

### LIB-04 Sort Shows

| Field | |
| --- | --- |
| Origin | V1.1; B-038; developer requirement 2026-12-13 |
| Problem | Shows can only be read in title order, and a show's values are its episodes'. |
| Objective | Shows can be ordered by values that mean something for a show. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#lib-04)) |
| Evidence | `presentShows` orders by sort key; a show has no watch state of its own (`Library.setWatched` writes episodes) |
| Tests today | None for sorting |
| Tests missing | Values derived over episodes; a show with no year |
| Required behaviour | Title, year, latest episode added, rating and recently watched (the latest over its episodes). Runtime is not offered: a show's runtime is one episode's. Progress is a filter. |
| Platforms | All |
| Depends on | [LIB-07](#lib-07-combined-filters-clearing-and-persistence), [LIB-11](#lib-11-truthful-library-facts) |
| Security and privacy | As LIB-03 |
| Accessibility | "Latest episode added" is worded so, not "date added" |
| Performance | Episode values are read once for the list, not per show |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: with LIB-03 |
| Decisions open | As LIB-03 |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 1 (library organisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-LIB-04-1** A show with a newly added episode comes first under "latest episode added".
- **AC-LIB-04-2** Recently watched follows the last episode the active profile played, and another profile's order differs.

### LIB-05 Filter Movies

| Field | |
| --- | --- |
| Origin | V1.1; B-038; developer requirement 2026-12-13 |
| Problem | There is no way to find "unwatched 4K science fiction" in Movies. |
| Objective | Movies narrows to what the viewer asks for, from values the library really has. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#lib-05)) |
| Evidence | `SmartQuery` parses genre, years, watched, favourite, resolution and HDR for search only; the grid has no filter |
| Tests today | `SmartSearchTest` (search only) |
| Tests missing | Grid filters, options built from the scope, works not yet probed |
| Required behaviour | Genre, year or decade, watched / unwatched / in progress, favourite, resolution and HDR, and source or library. Options come from the films in view. Films whose quality is not known yet are counted and said. Audio is left out until the facts query carries it. |
| Platforms | All |
| Depends on | [LIB-01](#lib-01-multi-library-membership), [LIB-07](#lib-07-combined-filters-clearing-and-persistence), [LIB-11](#lib-11-truthful-library-facts) |
| Security and privacy | Favourite and watched are the active profile's |
| Accessibility | Each filter is a labelled control with its state in words; reachable and removable by every input |
| Performance | As LIB-03 |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: with LIB-03 |
| Decisions open | None |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 1 (library organisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-LIB-05-1** Every offered option matches at least one film in the scope.
- **AC-LIB-05-2** A resolution filter states how many films have not been checked yet.
- **AC-LIB-05-3** A genre that only a server supplied is offered and matches.

### LIB-06 Filter Shows

| Field | |
| --- | --- |
| Origin | V1.1; B-038; developer requirement 2026-12-13 |
| Problem | Shows cannot be narrowed at all. |
| Objective | Shows narrows by values that are honest for a whole show. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#lib-06)) |
| Evidence | As LIB-05; `SmartSearch.Facts` derives a show's watched and in-progress state from episodes |
| Tests today | `SmartSearchTest` (search only) |
| Tests missing | Aggregated states in the grid |
| Required behaviour | Genre, decade, favourite, watched / in progress / unwatched (from its present episodes), "has 4K", "has HDR", source or library. A watched show with a new episode becomes in progress, and the control says so. |
| Platforms | All |
| Depends on | [LIB-01](#lib-01-multi-library-membership), [LIB-07](#lib-07-combined-filters-clearing-and-persistence), [LIB-11](#lib-11-truthful-library-facts) |
| Security and privacy | As LIB-05 |
| Accessibility | As LIB-05 |
| Performance | As LIB-04 |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: with LIB-05 |
| Decisions open | None |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 1 (library organisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-LIB-06-1** A show with all episodes watched moves from watched to in progress when an episode is added.
- **AC-LIB-06-2** "Has 4K" matches a show with one 4K episode and is worded so.

### LIB-07 Combined filters, clearing and persistence

| Field | |
| --- | --- |
| Origin | V1.1; developer requirement 2026-12-13 |
| Problem | Filters that do not combine, cannot be cleared at once, or are forgotten are not worth setting. |
| Objective | One view model for every grid: sort, any number of filters, clear all, remembered per profile. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#lib-07)) |
| Evidence | No view state exists; the pattern to follow is `HomeLayout` in `profile_setting` |
| Tests today | None |
| Tests missing | Encoding, tolerance of unknown fields, isolation, the empty result |
| Required behaviour | Different kinds of filter combine with AND, choices within one kind with OR. Active filters are shown and each can be removed; "Clear all" is there while any is set. No result says why and offers clearing. Each page's view is kept per profile and goes with the profile. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | Stored in `profile_setting`; deleted with the profile |
| Accessibility | Active filters are read out as a list; clearing returns focus to a stable place |
| Performance | Runs over the loaded list |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: LIB-03 to LIB-06, pinned pages and smart collections all use it |
| Decisions open | None |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 1 (library organisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-LIB-07-1** Two genres and one decade return films in either genre from that decade only.
- **AC-LIB-07-2** "Clear all" restores the full count and focus stays on the page.
- **AC-LIB-07-3** The view survives a restart for its profile and is absent for another.
- **AC-LIB-07-4** A stored view with an unknown field still opens.

### LIB-08 Browse collections

| Field | |
| --- | --- |
| Origin | V1.1 |
| Problem | Franchises and personal sets exist in the engine and cannot be seen. |
| Objective | Automatic, manual and smart collections are a place in the application. |
| Status today | Replaced in Beta 5 by [LIB-13](../roadmap/releases/BETA-5.md#lib-13-collections-from-the-server-and-from-reflux) |
| Evidence | `library/Collections.kt` (franchise, manual, smart) has no screen; only Home's franchise rows call it |
| Tests today | `SmartLibraryTest.franchisesAppearWithTwoPresentMovies`, `manualAndSmartCollections` |
| Tests missing | Screens, artwork for manual and smart collections, empty states |
| Required behaviour | A Collections page lists every collection with artwork made from its works; opening one shows its works in the standard grid with sort and filter. A franchise appears once two of its films are present. |
| Platforms | All |
| Depends on | [LIB-07](#lib-07-combined-filters-clearing-and-persistence) |
| Security and privacy | Collections are per profile |
| Accessibility | Cards say the collection's name, kind and count |
| Performance | Opening the page reads counts once |
| Complexity | Medium |
| Risk | Low; automatic franchises need a provider that supplies them, and Trakt does not |
| Priority | P1: the engine exists and is unused |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 1 (library organisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-LIB-08-1** All three kinds are listed, opened and walked with a remote.
- **AC-LIB-08-2** A library with no collections shows what a collection is and how to make one.

### LIB-09 Manage collections

| Field | |
| --- | --- |
| Origin | V1.1 |
| Problem | A person cannot make or change a collection. |
| Objective | Create, rename, edit and delete collections, and add a work to one from wherever it is shown. |
| Status today | Replaced in Beta 5 by [LIB-13](../roadmap/releases/BETA-5.md#lib-13-collections-from-the-server-and-from-reflux) |
| Evidence | `createCollection`, `renameCollection`, `deleteCollection`, `addToCollection`, `removeFromCollection` exist without a caller in `ui` |
| Tests today | `SmartLibraryTest`, `ProfileIsolationTest` |
| Tests missing | The interface and its tests |
| Required behaviour | "Add to collection" on Details, Quick View and the card's menu, with "New collection". Manual collections can be reordered. Deleting asks, says nothing is deleted from disk, and can be undone while the notice shows. |
| Platforms | All |
| Depends on | [LIB-08](#lib-08-browse-collections), [UX-06](#ux-06-wrong-pin-and-password-and-undo) |
| Security and privacy | Per profile |
| Accessibility | Reordering works without dragging |
| Performance | None of note |
| Complexity | Medium |
| Risk | Low |
| Priority | P1: with LIB-08 |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 1 (library organisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-LIB-09-1** Create, rename, add, remove, reorder and delete each work by touch, keyboard, controller and remote.
- **AC-LIB-09-2** Deleting a collection changes no file, no watch state and no other profile.

### LIB-10 Smart collections

| Field | |
| --- | --- |
| Origin | V1.1 |
| Problem | A saved search ("unwatched 4K") has no home. |
| Objective | A filtered view can be kept as a collection that updates itself. |
| Status today | Replaced in Beta 5 by [LIB-13](../roadmap/releases/BETA-5.md#lib-13-collections-from-the-server-and-from-reflux) |
| Evidence | A smart collection stores a query text evaluated by `smartSearch` |
| Tests today | `SmartLibraryTest.manualAndSmartCollections` |
| Tests missing | Creation from a grid; existing text definitions still read |
| Required behaviour | "Save as collection" on any filtered grid keeps the filters and the order. A smart collection shows its rules in words and can be edited. |
| Platforms | All |
| Depends on | [LIB-07](#lib-07-combined-filters-clearing-and-persistence), [LIB-08](#lib-08-browse-collections) |
| Security and privacy | Per profile |
| Accessibility | The rule is readable text |
| Performance | Evaluated over the loaded library |
| Complexity | Small |
| Risk | Low |
| Priority | P2: useful once LIB-07 exists, not needed by others |
| Decisions open | Text or encoded view, [D-24](../decisions/DECISIONS.md#beta-4-programme) (encoded view recommended) |
| Plan | Approved. Phase 3 (Home, search and details), workstream 1 (library organisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-LIB-10-1** A saved view gains a newly added matching film without being touched.
- **AC-LIB-10-2** A collection stored as query text by an earlier version still opens.

### LIB-11 Truthful library facts

| Field | |
| --- | --- |
| Origin | Library research 2026-12-13 (prerequisite of B-038) ; requirement group D, 2026-12-13 |
| Problem | "Date added" is the time of Reflux's scan, so after a first scan every work shares it; genres known only to a server are invisible to search and would be to filters; a watched show's card shows no mark. |
| Objective | Sorting, filtering, search, Home and cards read one resolved set of facts. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#lib-11)) |
| Evidence | All works of one scan get the same `added_at` (`PlanApplier.kt:27`, `:51`), and the order then falls to the title (`Library.sq:928`). Jellyfin's `DateCreated` arrives but is kept only as the version's time of change; Plex's `updatedAt` is taken before `addedAt` (`PlexSource.kt:290`). `metadataFacts` reads only the `metadata` table; `MediaCard.watched` reads a state shows do not have. |
| Tests today | None for these cases |
| Tests missing | All three |
| Required behaviour | One facts read gives resolved genre, rating, runtime, a meaningful date added and a show's derived watched state, and every consumer uses it. The date added is the source's own, kept apart from the time of the scan. Missing, zero and future dates fall back to the first time Reflux saw the file and never come first. Existing Jellyfin and folder libraries are corrected from what is stored; Plex is read again. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None new |
| Accessibility | A watched show is announced as watched |
| Performance | One read per list, measured on the large fixture |
| Complexity | Medium |
| Risk | Medium: changes what Recently Added shows |
| Priority | P0: the sorts and filters are wrong without it |
| Decisions open | None; [D-23](../decisions/DECISIONS.md#beta-4-programme) is taken |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 1 (library organisation) |
| Scope disposition | In 1.0 as a prerequisite of approved scope |

Accepted when:

- **AC-LIB-11-1** A film whose genre only Jellyfin supplies is found by genre in search.
- **AC-LIB-11-2** A fully watched show carries the watched mark on its card and a started one its progress.
- **AC-LIB-11-3** Two scans a day apart give different dates added; a server's item keeps the server's date.
- **AC-LIB-11-4** An existing Beta 3 library with a Jellyfin source has the right order after the update without reading the server again.

### LIB-12 Films and shows in untidy folders

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group B) |
| Problem | A folder with everything in it, season directories beside films, or badly named files give wrong or missing entries, and nothing tells the viewer. |
| Objective | Whatever the folder looks like, its media can be found, and what Reflux is unsure of is said. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#lib-12)) |
| Evidence | `MediaPathParser` gives each guess a level (high, medium, low) but has no "unknown": without an episode mark a file becomes a film. Discs, samples and extras are skipped and only counted in `ScanReport.skipped`, which no page shows. Jellyfin's home-video and music-video libraries are not read. |
| Tests today | `MediaPathParserTest` |
| Tests missing | A labelled collection of untidy folders with expected results; the count of skipped files on a page |
| Required behaviour | A low guess stays visible under its file name and is offered to Identify. A source's page says how many files were left out and why. Home-video and music-video libraries are read as mixed ones. The parser's limits change only against the labelled collection. No file is ever moved or renamed. |
| Platforms | All |
| Depends on | [QA-01](#qa-01-a-populated-beta-3-library-as-a-fixture) |
| Security and privacy | File names stay on the device; they reach no log in full |
| Accessibility | The count and its reason are text, not a colour |
| Performance | A scan of the 11,000-file fixture is not slower than before |
| Complexity | Medium |
| Risk | Medium: a changed rule can turn right guesses into wrong ones |
| Priority | P1: pinned folders show exactly this content |
| Decisions open | None |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 2 (sources and pinning) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-LIB-12-1** The labelled collection is in the tests, and every change of a rule shows its result before and after.
- **AC-LIB-12-2** The number of skipped files on a source's page equals the last scan's count and is absent when it is zero.
- **AC-LIB-12-3** A file that cannot be classified is still listed, playable, and offered to Identify.
- **AC-LIB-12-4** A Jellyfin home-video library opens as a mixed page.

## SRC: sources

### SRC-01 Pin sources and libraries to the sidebar

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13; B-027 ; individual libraries, developer requirement 2026-12-13 (requirement group B) |
| Problem | A person with one favourite library or share still goes through Sources each time. |
| Objective | Any source or library can be pinned to the navigation, per profile. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#src-01)) |
| Evidence | `PrimaryDestinations` is a fixed list in `ui/state/Navigator.kt` `SourceLibrary` counts as part of Sources; inclusion of libraries is a setting of the device, not of a profile. |
| Tests today | `NavigationTest`, `RailEntryTest`, `SidebarCollapseTest` (fixed set) |
| Tests missing | Pinned entries in every layout and input |
| Required behaviour | "Pin to sidebar" on a source's page and its row in Sources. Pins keep the viewer's order and can be reordered and removed. A pin whose source is away stays and says so; one whose source was removed goes with it. A single library can be pinned from the list that opening a source shows, and the source itself from its own row; they are different entries. A pin is a place of its own in the navigation: Back from it leads Home, and it does not count as Sources. It keeps the last known name. Removing the library at the server leaves the pin with a note and Unpin. |
| Platforms | All; placement differs on phones |
| Depends on | [LIB-07](#lib-07-combined-filters-clearing-and-persistence) |
| Security and privacy | A pin list is per profile and is never drawn behind a lock |
| Accessibility | Entries have names when the sidebar shows only icons |
| Performance | The navigation reads a short stored list |
| Complexity | Large |
| Risk | Medium: the navigation's focus rules assume four fixed entries |
| Priority | P0: an explicit developer requirement, and LIB-02 uses it |
| Decisions open | None; [D-22](../decisions/DECISIONS.md#beta-4-programme) is taken |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 2 (sources and pinning) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SRC-01-1** Pin, reorder and unpin by touch, pointer, keyboard, controller and remote.
- **AC-SRC-01-2** Pins survive a restart, are absent for another profile, and go when their source is removed.
- **AC-SRC-01-3** The shortest supported television and phone layouts show every pin or scroll to it.
- **AC-SRC-01-4** From the list of a source's libraries one action pins a library, and the sidebar shows it at once.
- **AC-SRC-01-5** A Jellyfin server's Movies, Shows and Anime libraries are three pins, each opening only its own works.
- **AC-SRC-01-6** A pin of a kind this version does not know is ignored and kept.

### SRC-02 Pinned page for films only

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A films library opens as a plain title list with no tools. |
| Objective | It looks and works like Movies, limited to that source or library. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#src-02)) |
| Evidence | `SourceLibraryScreen` shows a title-ordered grid |
| Tests today | `SourcesUiTest`, `SourceSectionsTest` |
| Tests missing | Sort, filter and search within the page; its empty and unavailable states as tests |
| Required behaviour | Artwork grid, sort, filter and a search limited to the page. One card per work. States: empty, still reading, away ("as last seen"), signed out, library no longer shared, files not yet identified. |
| Platforms | All |
| Depends on | [SRC-01](#src-01-pin-sources-and-libraries-to-the-sidebar), [LIB-03](#lib-03-sort-movies), [LIB-05](#lib-05-filter-movies) |
| Security and privacy | Scoped reads stay profile-bound |
| Accessibility | The page's heading names the library and the count; first card takes focus |
| Performance | As Movies |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: with SRC-01 |
| Decisions open | None |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 2 (sources and pinning) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SRC-02-1** The page offers the same sort and filter as Movies over its own films only.
- **AC-SRC-02-2** A search in the page returns nothing from outside it.
- **AC-SRC-02-3** Each of the six states renders its own text and action.

### SRC-03 Pinned page for shows only

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | As SRC-02, for shows. |
| Objective | It looks and works like Shows, limited to that source or library. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#src-03)) |
| Evidence | As SRC-02 |
| Tests today | `SourcesUiTest`, `SourceSectionsTest` |
| Tests missing | As SRC-02 |
| Required behaviour | As SRC-02 with the Shows controls; opening a show lists only the episodes that source has and says when others exist elsewhere. |
| Platforms | All |
| Depends on | [SRC-01](#src-01-pin-sources-and-libraries-to-the-sidebar), [LIB-04](#lib-04-sort-shows), [LIB-06](#lib-06-filter-shows) |
| Security and privacy | As SRC-02 |
| Accessibility | As SRC-02 |
| Performance | As Shows |
| Complexity | Small |
| Risk | Low |
| Priority | P0: with SRC-01 |
| Decisions open | None |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 2 (sources and pinning) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SRC-03-1** The page offers the same sort and filter as Shows over its own shows only.
- **AC-SRC-03-2** A show present in two sources lists this source's episodes and names the rest.

### SRC-04 Pinned page with films and shows

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A mixed source shows films and shows with nothing to tell them apart. |
| Objective | One page where both are clear, without a second model. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#src-04)) |
| Evidence | `sourceLibraryModel` joins both lists; the caption is the year for either kind |
| Tests today | None for the distinction |
| Tests missing | The mark, the kind filter, a film and a show of one title |
| Required behaviour | All, Films or Shows at the top, remembered. Show cards carry a "Series" word in their caption line; cards keep one size. Sorts and filters that fit only one kind appear when that kind is chosen. Which page opens follows what is in the library, not what the server calls it: any film beside shows, or the other way round, gives the page with both. Nothing is hidden because it is the smaller part. |
| Platforms | All |
| Depends on | [SRC-02](#src-02-pinned-page-for-films-only), [SRC-03](#src-03-pinned-page-for-shows-only) |
| Security and privacy | As SRC-02 |
| Accessibility | The card's description says film or show |
| Performance | One read for both |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: with SRC-01 |
| Decisions open | None; [D-22](../decisions/DECISIONS.md#beta-4-programme) is taken |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 2 (sources and pinning) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SRC-04-1** A film and a show with the same title can be told apart by sight and by screen reader.
- **AC-SRC-04-2** Choosing Films leaves no show and offers the film sorts.
- **AC-SRC-04-3** No work appears twice.
- **AC-SRC-04-4** A library declared as films that holds one show offers that show.

### SRC-05 Emby

| Field | |
| --- | --- |
| Origin | V1.3 |
| Problem | People with an Emby server cannot use it. |
| Objective | Emby is a source with the same standing as Jellyfin. |
| Status today | Missing |
| Evidence | No Emby code; `JellyfinConnector.accepts` takes any address, so the product must be chosen explicitly |
| Tests today | None |
| Tests missing | A server fixture, contract tests, a live check |
| Required behaviour | Sign in, list libraries, browse, play directly, resume, mark watched, sign out. A module of its own; only small helpers are shared with Jellyfin. Server conversion follows later if direct play is not enough. |
| Platforms | All |
| Depends on | [LIB-01](#lib-01-multi-library-membership), [SEC-01](#sec-01-credentials-of-every-new-source) |
| Security and privacy | The token is sealed with the connection and sent in a header, never in a URL |
| Accessibility | The same forms as other servers |
| Performance | Paged catalogue, measured as Jellyfin's |
| Complexity | Large |
| Risk | Medium: terms for other clients, header names and what needs Emby Premiere are not established |
| Priority | P1: the one common server Reflux lacks |
| Decisions open | Go or no-go after the terms check, [D-31](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 7 (New sources and system integration), workstream 2 (sources and pinning) |
| Scope disposition | In 1.0, behind the terms gate |

Accepted when:

- **AC-SRC-05-1** Emby's terms and the endpoints used are confirmed and recorded before code is written.
- **AC-SRC-05-2** The adapter passes the source contract's tests and a live check against a real server, recorded with its environment.
- **AC-SRC-05-3** Two profiles with two accounts on one server never see each other's state.

### SRC-06 DLNA

| Field | |
| --- | --- |
| Origin | V1.3 |
| Problem | Media on a NAS or television server that only speaks DLNA cannot be added. |
| Objective | Reflux finds a media server, browses it and plays from it. |
| Status today | Missing |
| Evidence | No UPnP code; no discovery on any platform |
| Tests today | None |
| Tests missing | Everything, including a test server |
| Required behaviour | Browse and play only. Reflux is never a renderer or a server. The address can be typed when discovery is blocked. Files are identified by Reflux's own parser; watch state stays in Reflux. |
| Platforms | All |
| Depends on | [LIB-01](#lib-01-multi-library-membership), [SEC-04](#sec-04-input-from-outside) |
| Security and privacy | XML from the network is hostile until parsed: no external entities, limits on size and depth, no silent connection, no fetching from arbitrary hosts |
| Accessibility | Found servers are a list with names and addresses |
| Performance | Paged browsing, 5,000 items |
| Complexity | Large |
| Risk | Medium: servers differ widely; Android 17 asks for a permission to see the local network |
| Priority | P2: real reach, smaller audience than Emby |
| Decisions open | Own implementation recommended over a UPnP library (T-07) |
| Plan | Approved. Phase 7 (New sources and system integration), workstream 2 (sources and pinning) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SRC-06-1** A test server is found and browsed on Windows, Linux and Android, with paging.
- **AC-SRC-06-2** A hostile description (external entity, nested expansion) is refused without memory growth.
- **AC-SRC-06-3** With discovery denied, the address can be entered by hand.

### SRC-07 Plex Home managed users

| Field | |
| --- | --- |
| Origin | V1.3 |
| Problem | A Plex Home's managed users cannot be chosen. |
| Objective | Each Reflux profile can use its own Plex Home user. |
| Status today | Missing |
| Evidence | Removed from 1.0 on 2026-11-11; brought back on 2026-12-13 |
| Tests today | `FakePlex` covers sign-in, not Home |
| Tests missing | Listing, switching, PIN, isolation between two managed users |
| Required behaviour | The admin signs in once; Reflux lists the Home's users and the person picks one for the profile, with its Plex PIN when it has one. The token is kept, the PIN never. Plex's own limits for that user apply. |
| Platforms | All |
| Depends on | [SEC-01](#sec-01-credentials-of-every-new-source) |
| Security and privacy | No PIN or token in a log; a removed profile's token is removed |
| Accessibility | The same list and PIN forms as profiles |
| Performance | Asked for only when the person opens the list |
| Complexity | Medium |
| Risk | Medium: the endpoints are known from community clients, not from Plex's documentation |
| Priority | P2: matters to households already on Plex Home |
| Decisions open | Accepting undocumented endpoints, [D-31](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 7 (New sources and system integration), workstream 2 (sources and pinning) |
| Scope disposition | In 1.0, subject to D-31 |

Accepted when:

- **AC-SRC-07-1** A user with and one without a PIN can each be chosen; a wrong PIN stores nothing and says so.
- **AC-SRC-07-2** Two managed users on one server keep separate watch state.

### SRC-08 Open with Reflux

| Field | |
| --- | --- |
| Origin | V1.3 |
| Problem | A loose video file cannot be opened with Reflux. |
| Objective | Reflux is offered for video files and plays them without touching the library. |
| Status today | Missing |
| Evidence | No `VIEW` filter of Reflux's own in the manifest, no association in `reflux.iss`, no `MimeType` in `reflux.desktop`; `main()` takes no arguments and `SingleInstance` passes no data |
| Tests today | None |
| Tests missing | Everything, including hostile input |
| Required behaviour | Reflux appears under "Open with" and never takes the default. A running Reflux receives the file and comes forward. Nothing is written to the library. While a profile is locked nothing plays before the PIN. |
| Platforms | Windows, Linux, Android phone and tablet |
| Depends on | Nothing |
| Security and privacy | Only file and content addresses are accepted, through an allow-list, never a raw string to the engine; the hand-off stays on loopback with its secret |
| Accessibility | The player is the ordinary player |
| Performance | Adds nothing to a normal start |
| Complexity | Medium |
| Risk | Medium: playback starts only from library items today, so a one-off item is new |
| Priority | P2: expected of a desktop player, independent of the rest |
| Decisions open | None |
| Plan | Approved. Phase 7 (New sources and system integration), workstream 2 (sources and pinning) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SRC-08-1** A file opens from the file manager on each platform, with Reflux closed and already running.
- **AC-SRC-08-2** The library's tables are identical before and after.
- **AC-SRC-08-3** A table of hostile strings is refused.

### SRC-09 Casting reassessment

| Field | |
| --- | --- |
| Origin | V1.3 |
| Problem | Playing from a phone onto a television that has no Reflux. |
| Objective | A decision made on current evidence. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#src-09)) |
| Evidence | Closed out of V1 on 2026-11-11; reassessed in [SOURCES-AND-DISTRIBUTION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/SOURCES-AND-DISTRIBUTION-RESEARCH.md) |
| Tests today | None |
| Tests missing | A physical receiver |
| Required behaviour | The reassessment is the scope. Its finding: the Cast SDK is part of Google Play services (a licence question for a GPL application), a receiver must fetch the media itself, and the televisions concerned can mostly run Reflux. |
| Platforms | Android, if built |
| Depends on | Nothing |
| Security and privacy | Server tokens would leave the device inside media addresses |
| Accessibility | None until built |
| Performance | None until built |
| Complexity | Very large |
| Risk | High |
| Priority | P3: the least value for the most cost in the programme |
| Decisions open | None; [D-32](../decisions/DECISIONS.md#beta-4-programme) is taken |
| Plan | Rejected with explicit justification. Phase 0 (Foundations), workstream 2 (sources and pinning) |
| Scope disposition | Reassessment in 1.0 and done; building it recommended against |

Accepted when:

- **AC-SRC-09-1** The developer's decision is recorded with the evidence.

### SRC-10 Access to the local network on Android 17

| Field | |
| --- | --- |
| Origin | Sources research 2026-12-13 |
| Problem | For an app that targets Android 17, every connection to a home server is blocked until a new permission is granted. |
| Objective | Raising the target never silently cuts people off from their servers. |
| Status today | Built for Beta 6 (2026-12-28) at target 36; target 37 is not tried |
| Evidence | [B-290](../BETA-BUG-TRACKER.md#b-290): four ways to the build on an Android 17 emulator |
| Tests today | `LocalNetworkAccessTest`, `HomeNetworkUiTest`, `LocalNetworkManifestTest` |
| Tests missing | A physical phone with Android 17; target 37 |
| Required behaviour | Reflux asks when a local server is added or first needed, says why, and says plainly when it was refused, with the way to the system setting. |
| Platforms | Android; Fire OS when it adopts it (not established) |
| Depends on | Nothing |
| Security and privacy | Asks for what it uses, when it uses it |
| Accessibility | The explanation is text before the system's dialogue |
| Performance | None |
| Complexity | Medium |
| Risk | High on the day the store requires the new target; none before |
| Priority | P1: cheap now, an outage if forgotten |
| Decisions open | When the target is raised, [D-36](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Proposed. Phase 7 (New sources and system integration), workstream 13 (Android: phone, tablet and television) |
| Scope disposition | In 1.0 if the target is raised, otherwise prepared |

Accepted when:

- **AC-SRC-10-1** At target 37 on an Android 17 emulator, adding a server asks, works when granted and explains itself when denied.
- **AC-SRC-10-2** A Beta 3 installation with servers is asked once after the upgrade and loses no connection.

### SRC-11 Folders as pages and pins

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group B) |
| Problem | A folder or share source has no libraries to pin, and Reflux has no way to look at one folder. |
| Objective | A folder is a page of its own and can be pinned like a library. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#src-11)) |
| Evidence | `LibraryScope` knows a whole source or a server's section, not a folder. `FolderPickerPanel` only chooses folders to add. |
| Tests today | None |
| Tests missing | Path matching at folder borders, special characters, time on the large fixture |
| Required behaviour | The page of a folder or share source lists its first-level folders with their counts. Opening one shows its works by the same rules as a library page: films, shows or both. Where nothing in it is identified it shows the files by name. A folder can be pinned. |
| Platforms | All |
| Depends on | [SRC-01](#src-01-pin-sources-and-libraries-to-the-sidebar), [LIB-12](#lib-12-films-and-shows-in-untidy-folders) |
| Security and privacy | The path is shown only to profiles that may see the source |
| Accessibility | A folder is announced as a folder, with its source |
| Performance | The scoped read is measured on the 11,000-file fixture; an index is added only if needed |
| Complexity | Medium |
| Risk | Medium: the cost of reading by path is not known |
| Priority | P1: the only way to pin part of a plain folder source |
| Decisions open | None |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 2 (sources and pinning) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SRC-11-1** The folder "A/B" shows what is in "A/B" and below, and nothing from "A/Bc".
- **AC-SRC-11-2** A pinned folder survives a restart; when the folder is gone its page says so and offers Unpin.
- **AC-SRC-11-3** A folder of season directories opens as shows, a folder of films as films, a mixed one as both.

### SRC-12 Source, library, folder and collection told apart

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group B) |
| Problem | "Movies" can be Reflux's page, a Jellyfin library or a folder, and the interface does not say which. |
| Objective | A viewer knows at every step what they are looking at and where it comes from. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#src-12)) |
| Evidence | `SourceLibraryScreen` names the library and source in its heading; a removed library silently shows the whole source (`SourceLibraryScreen.kt:68`) |
| Tests today | `SourcesUiTest` |
| Tests missing | A test of names and icons over every kind; the state of a library that is gone |
| Required behaviour | Four words with one meaning each. Source: a place Reflux is connected to. Library: what a server calls one. Folder: a folder. Collection: works put together in Reflux. Each kind has its own icon, a pinned page's heading names the kind's source, and two pins with the same name show their sources. A pinned page does not change to another library in place. |
| Platforms | All |
| Depends on | [SRC-01](#src-01-pin-sources-and-libraries-to-the-sidebar) |
| Security and privacy | None of its own |
| Accessibility | The kind is spoken with the name |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1: pins of several kinds need it |
| Decisions open | None |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 2 (sources and pinning) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SRC-12-1** Two pinned libraries called "Movies" from two servers can be told apart by sight and by screen reader.
- **AC-SRC-12-2** A library that its server no longer has says so and never shows the whole source in its place.
- **AC-SRC-12-3** The help page and the interface use the four words in the same sense.

## HOME: Home and discovery

### HOME-01 Discovery rows

| Field | |
| --- | --- |
| Origin | V1.1; B-040 ; requirement group D, 2026-12-13 |
| Problem | Home's rows are the library's, not the viewer's. |
| Objective | Rows that vary with what this viewer watches, without a network call. |
| Status today | Implemented, needs refinement (corrected 2026-12-27 from [CRITERIA.md](CRITERIA.md); nothing was run again). AC-HOME-01-1, -2 and -4 are complete, -3 passed a consolidated run, -5 has passed targeted tests only |
| Evidence | `HomeRules.kt`, `Home.kt`. Before Beta 4: `Library.home()` ranks genres by library count; no "because you watched", hidden gems or unwatched favourites `Home.kt:89` says that rows do not repeat works; no code does it. The shuffle has a new seed at every start. |
| Tests today | `HomeRulesTest`, `HomeWithoutGenresTest`, `HomeSuggestionsTest`, `SmartLibraryTest.homeFeedForAFreshLibrary` |
| Tests missing | None; AC-HOME-01-5's consolidated run was the full check of 2026-12-28 |
| Required behaviour | Because you watched, your genres, unwatched favourites, hidden gems. At least four works each; no row starts with the same four as another; variety changes by day, not by chance. Further rows from the required list, each only if its rule finds enough: new episodes, recently watched, recently downloaded, favourite genres (anime among them) and discoveries in one source. "Popular" is not offered, because nothing on the device knows it. At most one row of a kind, and no more rows than the layout states. The table of rows and rules is in [HOME-AND-SEARCH-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/HOME-AND-SEARCH-RESEARCH.md). |
| Platforms | All |
| Depends on | [LIB-11](#lib-11-truthful-library-facts) |
| Security and privacy | Only the active profile's viewing is used, on the device |
| Accessibility | Row titles are headings |
| Performance | Home's first content is not delayed; measured on the large fixture |
| Complexity | Medium |
| Risk | Low |
| Priority | P1: the visible half of B-040 |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 3 (Home and discovery) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-HOME-01-1** The same library, viewer and day give the same rows; the next day may differ.
- **AC-HOME-01-2** No two rows begin with the same four works.
- **AC-HOME-01-3** A library without genres shows none of the genre rows and no gap.
- **AC-HOME-01-4** Leaving Home and returning, and restarting on the same day, never reorder a row without a change in the library.
- **AC-HOME-01-5** A work stands in at most two rows of one Home; a show in Latest, which stands for its new episodes, does not count towards its two (B-210, D-82).

### HOME-02 Recently Added that means something

| Field | |
| --- | --- |
| Origin | V1.1; B-040; developer requirement 2026-12-13 ; requirement group D, 2026-12-13 |
| Problem | After a first scan Recently Added is the whole library in title order. |
| Objective | The row appears when something was really added, and copes with incomplete metadata. |
| Status today | Implemented, needs refinement |
| Evidence | Confirmed in code: a newly added server's works share one time, so the row is in alphabetical order (`Library.sq:928`). This is the fault the developer saw |
| Tests today | `SmartLibraryTest` |
| Tests missing | First scan, a large import, works without artwork or year |
| Required behaviour | Hidden until additions are spread over time. Uses the corrected date. Works without artwork keep their place with the standard title card. Equal dates are ordered by the source's own sequence, never silently by title. |
| Platforms | All |
| Depends on | [LIB-11](#lib-11-truthful-library-facts) |
| Security and privacy | None |
| Accessibility | None new |
| Performance | None new |
| Complexity | Small |
| Risk | Low |
| Priority | P1: a wrong row on the first screen a person sees |
| Decisions open | None; [D-23](../decisions/DECISIONS.md#beta-4-programme) is taken |
| Plan | Approved. Phase 3 (Home, search and details), workstream 3 (Home and discovery) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-HOME-02-1** A fresh library shows no Recently Added; a file added the next day brings it back with that file first.
- **AC-HOME-02-2** A work without artwork or year is shown without breaking the row.
- **AC-HOME-02-3** Works added to a Jellyfin library in a known order appear in that order after the server is added to Reflux.
- **AC-HOME-02-4** A work without a usable date never stands before one that has one.
- **AC-HOME-02-5** A work is in Recently Added only within seven days of its date added (D-23), and is gone from the row after them. (Developer requirement 2026-12-15)
- **AC-HOME-02-6** A release or premiere date never makes a work eligible for Recently Added, and neither does a missing or future date. (Developer requirement 2026-12-15)

### HOME-03 Customisable Home sections

| Field | |
| --- | --- |
| Origin | V1.4 ; requirement group D, 2026-12-13 |
| Problem | Home's rows could not be arranged to taste. |
| Objective | Show, hide, reorder and configure rows, including the viewer's own. |
| Status today | Partially implemented |
| Evidence | `HomeLayoutScreen` and `HomeLayout` already hide, reorder and reset nine kinds of row per profile (RC 1 Part 2) |
| Tests today | `HomeChoicesTest` |
| Tests missing | Options per row, collections and pinned libraries as rows |
| Required behaviour | What exists stays. Added: a collection, smart collection or pinned library as a row; single genres switched separately; poster or wide cards per row where both suit. A saved view of Films or Shows can be a row. Reset names what it changes. |
| Platforms | All |
| Depends on | [HOME-01](#home-01-discovery-rows), [LIB-08](#lib-08-browse-collections), [SRC-01](#src-01-pin-sources-and-libraries-to-the-sidebar) |
| Security and privacy | Per profile |
| Accessibility | Reordering without dragging (exists) |
| Performance | Hidden rows are not computed |
| Complexity | Medium |
| Risk | Low |
| Priority | P1: most of it exists; the rest completes it |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 3 (Home and discovery) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-HOME-03-1** A collection can be added to Home, moved first and removed.
- **AC-HOME-03-2** A layout saved by an earlier version keeps its order when new rows appear.
- **AC-HOME-03-3** A viewer who changes nothing sees the default Home.
- **AC-HOME-03-4** Rows can be reordered, and each shown or hidden, with a remote or controller's directions, a keyboard, a pointer and a touch, on phone, tablet, desktop and television, by one editor; the choice is kept for each profile across restarts and upgrades (D-70).
- **AC-HOME-03-5** "Recommended order", under Reset, puts the sections in the recommended order and leaves what is hidden; "Show every row" shows every section and leaves the order; neither changes the cards chosen or the rows added (D-70).
- **AC-HOME-03-6** A hidden row never appears and is not computed; a shown row with fewer works than its minimum still does not appear; hiding a row deletes nothing and showing it again brings the same row back (D-70).

### HOME-04 A Home layout for each profile

| Field | |
| --- | --- |
| Origin | V1.4; V1.5 |
| Problem | One Home for a household suits nobody. |
| Objective | Each profile has its own Home. |
| Status today | Implemented, needs refinement |
| Evidence | `HomeLayout.KEY` is stored in `profile_setting`; verified automatically, not walked on a device |
| Tests today | `HomeChoicesTest`; keyed isolation through `profile_setting` |
| Tests missing | A dedicated two-profile test of the layout |
| Required behaviour | As built, extended to every option HOME-03 adds. |
| Platforms | All |
| Depends on | [HOME-03](#home-03-customisable-home-sections) |
| Security and privacy | Cleared with the profile |
| Accessibility | None new |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1: only the extension and its test remain |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 3 (Home and discovery) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-HOME-04-1** Two profiles with different layouts switch back and forth without either changing.

### HOME-05 Rows that explain themselves

| Field | |
| --- | --- |
| Origin | V1.1; developer requirement 2026-12-13 |
| Problem | A suggestion without a reason looks arbitrary. |
| Objective | Every row says why it is there. |
| Status today | Implemented and verified (corrected 2026-12-27 from [CRITERIA.md](CRITERIA.md), whose one criterion for it is complete; nothing was run again) |
| Evidence | `HomeRow.reason` in `Home.kt`, a reason for each row |
| Tests today | `HomeRulesTest.aRowCarriesItsOwnReasonAndTheLimit` |
| Tests missing | None named by the register |
| Required behaviour | The title or a short line gives the reason ("Because you watched …", "High rated, not seen yet"). No claim the data does not support. |
| Platforms | All |
| Depends on | [HOME-01](#home-01-discovery-rows) |
| Security and privacy | A reason never names another profile's viewing |
| Accessibility | The reason is read with the heading |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1: part of HOME-01's acceptance |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 3 (Home and discovery) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-HOME-05-1** Every row of every kind has a reason in words that a test can check against its rule. The reason is in the row's data and is read with its heading by a screen reader; it is not drawn under the heading (D-61, HOME-12).

### HOME-06 Hero: selection, movement and size

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group D) |
| Problem | The hero is a good base but its choice is shuffled at every start, gives no reason and cannot be swiped. |
| Objective | A hero that shows something worth watching, says why, and moves when the viewer wants. |
| Status today | Implemented, needs refinement |
| Evidence | Up to ten suggestions, 8 s each, a 600 ms crossfade, position marks, pause, no movement with reduced motion or a screen reader (`HomeScreen.kt:320`). `homeSession` is a new number at each start (`AppState.kt:362`). No swipe handler was found. |
| Tests today | `HomeSuggestionsTest`, `HomeFocusTest` |
| Tests missing | The same order after a restart; a swipe; size on each form factor |
| Required behaviour | What exists stays. The order is fixed for a viewer and a day. A short line gives the reason. A finger swipes, the arrow keys and a remote step while the hero has focus, and any of these starts the wait again. Text changes with the picture, the buttons stay. The hero's height leaves the next row visible on every form factor. |
| Platforms | All |
| Depends on | [HOME-01](#home-01-discovery-rows), [UX-14](#ux-14-one-set-of-motion-rules) |
| Security and privacy | The reason names only the active profile's viewing |
| Accessibility | No movement by itself for screen readers or with reduced motion; the place is spoken as "2 of 8" |
| Performance | At most one picture is decoded ahead |
| Complexity | Medium |
| Risk | Low |
| Priority | P2: good today |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 3 (Home and discovery) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-HOME-06-1** Two starts on the same day show the same suggestions in the same order for a profile.
- **AC-HOME-06-2** A swipe, a key and a remote press each change the suggestion and restart the wait.
- **AC-HOME-06-3** On each form factor the first row below the hero is partly visible without scrolling.
- **AC-HOME-06-4** With reduced motion nothing advances by itself and the change is a cut or a plain fade.
- **AC-HOME-06-5** On a phone and a tablet a swipe left shows the next suggestion and a swipe right the one before; marks, picture and words always name the same work; a swipe that begins on a button does not press it; a mostly vertical drag scrolls the page.
- **AC-HOME-06-6** While at least one work with a backdrop can be played now, no work that is away is in the hero. When none can, the hero shows works that are away, says so in words, and offers a way to Sources.
- **AC-HOME-06-7** When a source goes away or comes back, the hero follows without a restart, and the work on show stays if it still qualifies.
- **AC-HOME-06-8** Every suggestion carries a reason that its rule makes true.
- **AC-HOME-06-9** A Continue suggestion in the hero has a place to resume, and a finished work that was not resumed is never offered as Continue. (Developer requirement 2026-12-15)
- **AC-HOME-06-10** While the hero has focus, a finger on it or the pointer over it, it does not change by itself. (Developer requirement 2026-12-15)
- **AC-HOME-06-11** Each profile chooses whether the hero changes by itself, and after 5, 8, 12, 20 or 30 seconds; 8 until it chooses. The time runs only while the hero is in sight and Reflux is not minimized or in the background. (Developer requirement 2027-01-02)
- **AC-HOME-06-12** While a finger moves from one picture to the next, no hard line shows between them. (Developer requirement 2027-01-02)

### HOME-07 Home stays where it was

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group E) |
| Problem | Every return to Home starts with nothing: the logo, then the whole page again. |
| Objective | Returning to Home shows the Home that was left, and only what changed moves. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#home-07)) |
| Evidence | `libraryState` begins at null for every new composition (`AppState.kt:2145`) and Home is removed when it is left (`RefluxApp.kt:678`). While it is null only the loader is drawn (`HomeScreen.kt:114`), which appears after 400 ms. Every commit of a scan starts another read (`AppState.kt:417`). |
| Tests today | `HomeLoadingUiTest`, `HomeFocusTest` |
| Tests missing | The first frame after a return; focus and place; a burst of changes; a read that fails |
| Required behaviour | The last Home is kept in memory for the open profile and drawn in the first frame. A read runs behind it; several changes lead to one read at a time. Rows and works have lasting keys, so a new work goes to its place and a removed one leaves. Nothing under the viewer's finger or focus jumps: a change above the place keeps the place. If the read fails the kept Home stays. A change of profile drops it. Films, Shows and source pages use the same mechanism. The present reactive read is extended; there is no second one. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | The kept Home is dropped before another profile's first frame |
| Accessibility | Focus stays on the same work; changes are not announced one by one |
| Performance | One kept model for each main page; its memory is recorded |
| Complexity | Medium |
| Risk | Medium: an old Home shown after a profile change would be a leak |
| Priority | P0: it is felt many times in every session |
| Decisions open | None |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 3 (Home and discovery) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-HOME-07-1** The first frame after returning to Home shows its content, with neither logo nor blank page.
- **AC-HOME-07-2** Place and focused work are those that were left.
- **AC-HOME-07-3** A new Continue Watching work appears in its place, and the other rows do not redraw their pictures.
- **AC-HOME-07-4** A removed work leaves and no work is there twice after a hundred random changes.
- **AC-HOME-07-5** A thousand commits of a scan cause at most one read at a time, and the last state is shown.
- **AC-HOME-07-6** After a change of profile no frame shows anything of the former one.

### HOME-08 Home for each form factor

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group D) |
| Problem | One arrangement serves a phone in the hand and a television across the room. |
| Objective | The same Home, arranged for the screen it is on. |
| Status today | Implemented, needs refinement |
| Evidence | `design/Layout.kt` changes card sizes and margins by form factor; rows and hero follow one arrangement |
| Tests today | `HomeEntryMatrixTest` |
| Tests missing | A render of Home for each form factor reviewed against its own rules |
| Required behaviour | Phone: two to three cards in view, a hero that leaves the first row visible. Tablet and desktop: more cards, hero with text beside the picture. Television: fewer, larger cards inside the safe area, one row per press. Order and content are the same everywhere. |
| Platforms | All |
| Depends on | [HOME-03](#home-03-customisable-home-sections), [UX-25](#ux-25-a-phone-interface-of-its-own) |
| Security and privacy | None of its own |
| Accessibility | Text at 200 % keeps the rows usable |
| Performance | The number of cards composed at once is stated for the Fire TV Stick |
| Complexity | Medium |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 3 (Home and discovery) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-HOME-08-1** A reviewed render exists for phone, tablet (both directions), desktop at three widths, and television.
- **AC-HOME-08-2** On a television one press down moves one row and focus is never outside the safe area.

### HOME-09 Latest: what was released most recently

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-15 |
| Problem | Home has no row for what was released lately; Recently Added says when a work came into the library, not when it came out. |
| Objective | A row of the newest films and episodes by their release dates, separate from Recently Added in data, rules and words. |
| Status today | Missing |
| Evidence | No release-date row in `library/…/Home.kt`; Recently Added orders by the date added (D-23) |
| Tests today | None |
| Tests missing | All |
| Required behaviour | Films by their release date and episodes by their own air date, together, newest first, at most twenty. A show first shown years ago appears through a new episode. The show's premiere date is never an episode's date. Works without a usable date are left out; nothing is invented. A date in the future waits. Independent of the date added. Each work once; an episode's card names its show, season and number. |
| Platforms | All |
| Depends on | [HOME-01](#home-01-discovery-rows), [HOME-02](#home-02-recently-added-that-means-something) |
| Security and privacy | Only the active profile's sources; hidden sources left out (PROF-02) |
| Accessibility | An episode is read with its show, season and number |
| Performance | Within Home's one reading; Home's time not noticeably longer |
| Complexity | Small |
| Risk | Low: release dates are already read from metadata |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 3 (Home and discovery) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-HOME-09-1** Films by their release date and episodes by their own air date share one row, newest first, of at most twenty.
- **AC-HOME-09-2** An episode released this week of a show first shown years ago is in the row; a show's premiere date is never used as an episode's date.
- **AC-HOME-09-3** A work or episode without a usable date is left out, and one dated in the future waits until that date.
- **AC-HOME-09-4** No work or episode appears twice, and each episode's card names its show, season and number.
- **AC-HOME-09-5** Being in the row does not depend on when the work was added, and only the active profile's visible sources count.

### HOME-10 Recommendations made on the device

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-15 |
| Problem | Genre rows repeat one another, follow an order unrelated to what the viewer watches, and "Ready to Watch" is unwatched films by rating, which says little. |
| Objective | One local, explainable ranking from the profile's own viewing and the library's metadata, used by Home's rows and the hero, with nothing of the viewing leaving the device. |
| Status today | Implemented, 2026-12-17 (Run 3, H3; `feat/run3-taste`): `Taste.kt`, used by the genre rows, the overlap rule and the hero. Per criterion: [H3-REVIEW.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/run-3/H3-REVIEW.md#criterion-status-2026-12-17). Missing before |
| Evidence | Rows are made by rule in `HomeRules` (`feat/beta-4-home`): genres, "because you watched", gems; "Ready to Watch" = unwatched films by rating (`Home.kt:107`). No scoring of the viewer's interests exists |
| Tests today | `HomeRulesTest` |
| Tests missing | All of the ranking |
| Required behaviour | A deterministic score per work from the active profile's finished, started and recent viewing (genres, collections, people, kinds), weighed by how often and how lately, so that one viewing does not reorder Home. Finished works are not offered again in discovery; away works only when nothing else can play. A profile with no viewing gets rows from the library alone, none with an invented personal reason. Continue Watching, Recently Added and Latest stay whenever they have content; the other rows come, go and are ordered by the ranking, with no two nearly the same. "Ready to Watch" gets a rule it can say, or is replaced. The hero takes its suggestions from the same ranking. |
| Platforms | All |
| Depends on | [HOME-01](#home-01-discovery-rows), [HOME-05](#home-05-rows-that-explain-themselves), [HOME-06](#home-06-hero-selection-movement-and-size), [HOME-09](#home-09-latest-what-was-released-most-recently) |
| Security and privacy | Computed on the device only. No viewing, profile or score sent to a server, metadata provider or service; no telemetry, account or synchronisation for it |
| Accessibility | Every row and suggestion keeps a reason in words |
| Performance | Computed once per Home reading or cached per day and profile; Home's time not noticeably longer |
| Complexity | Medium |
| Risk | Medium: rows that feel arbitrary are worse than plain ones |
| Priority | P2 |
| Decisions open | None |
| Plan | Proposed. After Run 2, beside Phases 5 to 8 (the developer's Run 3); not a condition of Run 2 |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-HOME-10-1** Nothing of a profile's viewing leaves the device: a test of every network call made while Home and the ranking are computed finds none that carries it.
- **AC-HOME-10-2** A work the profile has finished is not offered in a discovery row or as a discovery suggestion in the hero.
- **AC-HOME-10-3** A profile with no viewing sees discovery rows from the library alone, none with a personal reason.
- **AC-HOME-10-4** A single viewing in a genre does not move that genre's row above rows backed by more of the profile's viewing.
- **AC-HOME-10-5** No two discovery rows share more than half of their first eight works. (D-79: the discovery rows are Because You Watched, Highly Rated Unwatched, Hidden Gems and the genre rows.)
- **AC-HOME-10-6** Continue Watching, Recently Added and Latest are shown whenever they have content, whatever the ranking says.
- **AC-HOME-10-7** Ready to Watch either states a rule as its reason that the row makes true, or is replaced by a row that does.

### HOME-11 Home at once, refreshed behind

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-15; B-206 |
| Problem | After a start Home waits for a whole read of the library before it shows anything: 6.6 to 9.5 s on a physical phone with a real library in Beta 4, 35 to 45 s in Beta 3. The read grows with the library. |
| Objective | Home is usable at once after a start, from what it showed last, and fresh data comes in behind it without resetting the page. |
| Status today | Partially implemented |
| Evidence | HOME-07 keeps the last Home in memory and shows it on return (`KeptPages`, `pageState` in `AppState.kt`). Each profile's last Home is also written to its profile settings (`KeptHome.kt`, `home.kept`) and drawn first after a start, rebuilt from ids (`keptHomeFeed`); the full read replaces it in place. Shown on the JVM (library and UI tests); on a device the first-frame time is not yet measured (B-206) |
| Tests today | `KeptPageUiTest`, `StartTraceTest`, `KeptHomeTest`, `KeptHomeUiTest` |
| Tests missing | The device timings of AC-HOME-11-1 and -2 on the tablet and the Fire TV with a library of the phone's size. On the phone (2026-12-16, VERIFICATION.md, "Home's first frame, Run 3"): a release-compiled build draws Home 0.65 to 1.46 s after the first frame as installed and 0.48 to 0.61 s once ART has compiled it; a debug build 1.6 to 1.8 s since `ca352bb8` (2.4 to 2.8 s before). The earlier 3.87 s was a debug build's |
| Required behaviour | The last Home of each profile is kept on the device and drawn in the first frame after a start, before any source answers and before the library is read again; it is the active profile's own, never another's. A read then runs behind it and its result replaces the page in place, with lasting keys, no reset of place, focus or the hero's work, and no animation of small changes. What is kept is dropped and not shown when the profile changes, when the library's format changes, when a source is removed or hidden from the profile, and when it is older than a stated age; availability and watch state shown from it are corrected by the read. Without a kept Home, rows appear as they are ready rather than all at once. The read of Home itself is made cheaper where it is found to be slow; how much is set from the measurements of B-206 (D-39). |
| Platforms | All |
| Depends on | [HOME-07](#home-07-home-stays-where-it-was), [PERF-04](#perf-04-measure-androids-start-and-home) |
| Security and privacy | Kept per profile, in the application's own storage; never shown to another profile; a guest's is not kept |
| Accessibility | A refresh is not announced; focus stays on the same work |
| Performance | Targets from the baseline of 2026-12-15: first frame with Home's content after a start not more than 1.5 s after the first frame on the phone, the tablet and the Fire TV with a kept Home; no frame of the read longer than the slowest page change of B-200 |
| Complexity | Medium |
| Risk | Medium: a kept page that is wrong for a moment; the rules for dropping it decide |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 3 (Home and discovery), after the Home workstream is merged; incremental refreshes that depend on HOME-10 come with it |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-HOME-11-1** After a cold start with a kept Home, the first frame with Home's content comes no later than 1.5 s after the application's first frame on the physical phone, tablet and Fire TV, with a library of at least the phone's size.
- **AC-HOME-11-2** Returning to Home from Search, Movies, Shows and Settings shows Home in its first frame, with place, focus and the hero's work kept, on the three devices.
- **AC-HOME-11-3** A read that finishes while the viewer scrolls or has focus on a work moves neither the place nor the focus, and does not change the hero's work on show.
- **AC-HOME-11-4** After a change of profile, a removal or hiding of a source, or a new library format, no frame shows what was kept before it.
- **AC-HOME-11-5** A work that became away or was watched elsewhere is shown so within one read after the start.
- **AC-HOME-11-6** A guest's Home is never kept on the device.

### HOME-12 A curated Home

| Field | |
| --- | --- |
| Origin | Developer's walk of Beta 4 on the Fire TV, 2026-12-15, product-wide (the developer's clarification the same day) |
| Problem | Home has too many rows competing for attention, in an order that puts history and whole catalogues above what is new, and subtitles that explain how a row is filtered rather than what is in it ("Films you have not watched, best rated first"; "Rated 7.5 or higher, never played, and in your library for over 30 days"). Implemented on `feat/run3-home12`. |
| Objective | Home reads as a curated page, the same on every platform. |
| Status today | Missing |
| Required behaviour | Order (D-68): the hero, then Continue Watching, Recently Added, Latest, Because You Watched, Hidden Gems, Highly Rated Unwatched, New Episodes, Favorites, Favorites Not Yet Watched, Stunning in 4K HDR, Collections, Genres, TV Shows, Movies, and Recently Watched last; a row appears only when its own rules and minimum are met. Ready to Watch is named Highly Rated Unwatched (its stored key is unchanged). Hidden Gems takes unwatched, never played works rated 8.0 or higher that have been in the library more than 30 days, in the day's order biased to the higher rated, and shows only when four qualify. Row headings keep their name and have no line of explanation beneath (D-61); the reason stays in the data and in what a screen reader says. Latest is works (a show once); New Episodes is episodes, each its own 16:9 card with the episode's own still (D-72). Home is customisable per profile (D-70). A profile that stored exactly the previous default order moves to the new one; any changed order or hidden row is kept (D-71). Nothing is removed that the viewer can reach today; it is placed. Not a variation for one platform. |
| Platforms | All |
| Depends on | [HOME-01](#home-01-discovery-rows), [HOME-08](#home-08-home-for-each-form-factor), [HOME-10](#home-10-recommendations-made-on-the-device) |
| Security and privacy | No change |
| Accessibility | A row's name says what it is without its subtitle |
| Performance | No added read |
| Complexity | Medium |
| Risk | Low: the order and the names are rules in `HomeRules` and `Home.kt` |
| Priority | P1 |
| Decisions open | How many recommendation rows at once; the number Hidden Gems needs to show |
| Plan | Approved for Run 3, with HOME-10, which decides what the recommendation rows are |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-HOME-12-1** Home's rows come in the order above on phone, tablet, desktop and television, with Recently Watched last; the order is an explicit list, not the declaration order of the sections (D-68).
- **AC-HOME-12-2** Ready to Watch is named Highly Rated Unwatched everywhere it is named, and its key `unwatched` is unchanged.
- **AC-HOME-12-3** Hidden Gems holds only unwatched, never played works rated 8.0 or higher (7.9 is out, 8.0 is in) that have been in the library more than 30 days, is not shown when fewer than its minimum qualify, and comes in the day's order biased to the higher rated: the same for the same profile and day, another the next day.
- **AC-HOME-12-4** No Home row heading has a line of explanation beneath it on any form factor (D-61); each row's reason stays in the data and is read with its heading.
- **AC-HOME-12-5** No more recommendation rows are shown at once than the decision sets.
- **AC-HOME-12-6** A profile whose stored layout is exactly the previous default (order, nothing hidden) has the new default; a changed order or any hidden row is kept as it was; nothing stored, or a new profile, has the new default; the move runs once, is recorded by a layout version, and a second run changes nothing; restoring the default stores nothing; the result is the same after a restart (D-71).
- **AC-HOME-12-7** Latest shows each show once, however many of its episodes were released recently, with films released recently; New Episodes shows each recently released, unwatched episode of a show the viewer has started as its own landscape 16:9 card with the episode's own still (the show's poster upright in the frame where there is none), naming the show and the episode's number and title; one show with three new episodes is one entry in Latest and three cards in New Episodes, and being in Latest takes none of them out (D-72).

## SEARCH: search

### SEARCH-01 Search ready at once

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group F) |
| Problem | On an Android phone the suggestions took about a minute to appear. |
| Objective | The search page is useful when it opens, also while a source is being read. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#search-01)) |
| Evidence | `searchDiscovery` runs up to eight searches, and each reads all films, shows, genres and credits again. It starts over at every change of the library (`SearchScreen.kt:129`), and a running read cannot be stopped. The minute itself was not reproduced or measured. |
| Tests today | `SearchPerformanceTest` (no credits, no idle page), `SearchFreshnessTest` |
| Tests missing | The idle page with credits and during a scan; a count of reads |
| Required behaviour | Recent searches and the last known suggestions appear at once. One read of the library gives every count. The result is kept until the library changes; during a scan it is renewed at most once in a fixed interval, behind what is shown. Nothing waits for a source or the network. |
| Platforms | All; first measured on the phone |
| Depends on | Nothing |
| Security and privacy | Suggestions belong to the active profile and are dropped at a change of profile |
| Accessibility | A renewed list does not move focus and is not announced again |
| Performance | Measured first: cold, warm and during a scan, on a physical phone and on the 11,000-file fixture with credits. The target is set from the result |
| Complexity | Medium |
| Risk | Medium: counts must stay equal to the searches they stand for |
| Priority | P0: it makes a main page look broken |
| Decisions open | None |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 17 (search) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SEARCH-01-1** The cause is named with a measurement on the phone, or recorded as not reproduced with the conditions tried.
- **AC-SEARCH-01-2** Opening Search shows recent searches and known suggestions without waiting for a source, also during a scan.
- **AC-SEARCH-01-3** Every suggestion's count equals the result of choosing it.
- **AC-SEARCH-01-4** One complete scan renews the idle page no more often than the fixed interval.

### SEARCH-02 Suggestions worth choosing

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group F) |
| Problem | "Start with" repeats Home and the filters, and the genres are a long list of words. |
| Objective | An idle page that gives a person without a title in mind a good place to begin. |
| Status today | Implemented, needs refinement |
| Evidence | `QuickFind` offers unfinished, unwatched, favourites, 4K, HDR, under two hours and two decades; genres are rows sorted by size (`SearchScreen.kt:348`) |
| Tests today | `SearchDesignTest` |
| Tests missing | The rules of the new sections; the order of focus |
| Required behaviour | The heading "Start with" and its list go. In their place: recent searches, then a few suggestions from the viewer's own library that Home does not show (people, decades and genres that the viewer has finished works in), each with a reason. Quality and length move into the filters. Genres are a small set with artwork from the library; "All genres" opens the rest. Genres with fewer than three works are left to search. The order changes by day, not at random. |
| Platforms | All |
| Depends on | [SEARCH-01](#search-01-search-ready-at-once), [LIB-05](#lib-05-filter-movies), [HOME-01](#home-01-discovery-rows) |
| Security and privacy | Recent searches stay per profile on the device and can be cleared |
| Accessibility | Genre names are text beside the picture, never only in it |
| Performance | Uses SEARCH-01's single read |
| Complexity | Medium |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 17 (search) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SEARCH-02-1** No suggestion leads to an empty result.
- **AC-SEARCH-02-2** The phone shows recent searches, suggestions and the first genres on one screen without sideways overflow.
- **AC-SEARCH-02-3** A new profile with no viewing sees genres and no invented personal suggestion.
- **AC-SEARCH-02-4** The same day gives the same suggestions.

### SEARCH-03 The search field stays in reach

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group F) |
| Problem | On a phone the field and its heading scroll away with the page. |
| Objective | The field is always one touch away. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#search-03)) |
| Evidence | The field is an item of the grid (`SearchScreen.kt:157`) |
| Tests today | `SearchDesignTest` |
| Tests missing | Scrolling with results on a phone; focus order with the field fixed |
| Required behaviour | The large heading scrolls away; the field, the choice of everything, films or shows, and the active filters stay at the top. A scroll by hand closes the keyboard and keeps the text. Televisions keep their present arrangement. |
| Platforms | Phone, tablet, desktop |
| Depends on | Nothing |
| Security and privacy | None of its own |
| Accessibility | The order is field, scope, results; the field stays reachable for a screen reader from any result |
| Performance | The fixed part does not recompose while scrolling |
| Complexity | Small |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 17 (search) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SEARCH-03-1** After scrolling past forty results the field is visible and takes text.
- **AC-SEARCH-03-2** The first result is never hidden behind the field or the keyboard.
- **AC-SEARCH-03-3** Down from the field reaches the first result by keyboard and controller.

### SEARCH-04 Search that forgives

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group C) |
| Problem | One wrong letter finds nothing, a surname alone does not find the person, and an anime is found only under the title its source uses. |
| Objective | Smart Search understands what was meant, and shows why a result is there. |
| Status today | Partially implemented |
| Evidence | `SmartQuery` understands genre, years, quality, length and state. `SearchMatcherTest` covers words, order and marks. There is no tolerance for mistakes, no alternative title and no search for a bare surname. |
| Tests today | `SmartSearchTest`, `SearchMatcherTest` |
| Tests missing | A fixed list of queries with expected first results |
| Required behaviour | Exact matches first, then beginnings, then one mistake in a long word. A surname that belongs to one person in the library finds their works. Titles in other languages and known aliases are stored with the metadata and searched. One work gives one result, whichever sources have it. A result found by something other than its title says by what. The same query gives the same order. |
| Platforms | All |
| Depends on | [LIB-11](#lib-11-truthful-library-facts), [SEARCH-01](#search-01-search-ready-at-once) |
| Security and privacy | Queries are not sent anywhere; alternative titles come with the metadata lookups that are already allowed |
| Accessibility | The reason is part of the result's spoken name |
| Performance | No slower per key press than today on the 11,000-file fixture |
| Complexity | Large |
| Risk | Medium: tolerance can push good results down |
| Priority | P1: the feature's name promises it |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 17 (search) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SEARCH-04-1** A fixed list of at least fifty queries has its expected first results, and the list runs in CI.
- **AC-SEARCH-04-2** A title with one wrong letter is found, and never above an exact match.
- **AC-SEARCH-04-3** A show is found by its English and its original title once its metadata is there.
- **AC-SEARCH-04-4** A work on three sources is one result.

### SEARCH-05 Beyond one's own library

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group F) |
| Problem | Search and Home know only what is already there. |
| Objective | A viewer can find out about works they do not have, and always sees that they do not have them. |
| Status today | Research required |
| Evidence | Trakt is the only metadata provider and is used for lookups by title. Its terms for showing lists were not readable during the research. TMDB allows free use only for non-commercial purposes. |
| Tests today | None |
| Tests missing | A request test that nothing leaves the device before the choice; the four states |
| Required behaviour | Off until the viewer turns it on, with a plain sentence about what is sent and to whom. Results from outside stand in a section of their own below those of the library. Every work carries one of four states: in your library; on a connected source that is away; on your list; not in your library. Only the first offers Play. Nothing is downloaded or requested. |
| Platforms | All |
| Depends on | [SEARCH-02](#search-02-suggestions-worth-choosing), [SEC-04](#sec-04-input-from-outside) |
| Security and privacy | The query goes to a third party: opt-in per profile, named, and never for a profile that did not choose it |
| Accessibility | The state is text |
| Performance | The library's results never wait for the outside ones |
| Complexity | Large |
| Risk | High: terms, limits of the service and privacy |
| Priority | P2 |
| Decisions open | Whether and from whom, [D-52](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Pending developer decision. Phase 7 (New sources and system integration), workstream 17 (search) |
| Scope disposition | In 1.0, its form to be decided |

Accepted when:

- **AC-SEARCH-05-1** With the choice off, a test sees no request from typing or opening Search.
- **AC-SEARCH-05-2** No work outside the library offers Play, Download or Continue.
- **AC-SEARCH-05-3** Losing the network leaves the library's results untouched and says that outside results are missing.
- **AC-SEARCH-05-4** The provider's terms are read and recorded before any code.

### SEARCH-06 Search on a phone

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group F) |
| Problem | The phone's search page is the desktop's in a narrow column, and with the mini-player open typing can hide the results (B-169). |
| Objective | A search page made for one hand and a keyboard that covers half the screen. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#search-06)) |
| Evidence | `SearchScreen` uses one grid for every width; B-169 was found on an emulator |
| Tests today | `SearchDesignTest` |
| Tests missing | The page with the keyboard open, with and without the mini-player, on a small phone |
| Required behaviour | Results begin directly under the field as compact rows with a small poster while the keyboard is open. The mini-player gives way while typing. Back closes the keyboard, then clears the search, then leaves. Filters open in a sheet and their number is shown. Empty, failed and away states each have their own words. |
| Platforms | Phone |
| Depends on | [SEARCH-03](#search-03-the-search-field-stays-in-reach), [UX-26](#ux-26-sorting-and-filtering-for-each-kind-of-screen) |
| Security and privacy | None of its own |
| Accessibility | Targets of at least 48 dp; works with text at 200 % |
| Performance | The first frame of the page is measured with PERF-04 |
| Complexity | Medium |
| Risk | Low |
| Priority | P1: the page the developer liked least |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 17 (search) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SEARCH-06-1** With the keyboard open on a 360 dp wide phone at least three results are visible, with the mini-player open as well.
- **AC-SEARCH-06-2** Back takes the three steps in order.
- **AC-SEARCH-06-3** B-169 does not happen on the physical phone.

### SEARCH-07 Episodes found by their titles

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-15; B-204 |
| Problem | An episode found by a word of its title looks like its show, and choosing it opens the show, at season 1 even for an episode of season 2. |
| Objective | An episode found is shown as that episode and leads to it. |
| Status today | Partially implemented |
| Evidence | Episodes are search documents (`Library.search`, "movies, shows, and episodes"); `Destination.Details` carries no season or episode on `feat/beta-4-foundations` |
| Tests today | `SearchMatcherTest` |
| Tests missing | Presentation and navigation of an episode result |
| Required behaviour | An episode that matches is listed as an episode: its title first, then its show, season and number, with its own still (from the source, the kept metadata, or in Run 3 a provider Reflux already uses, matched by identifiers), and the show's picture only where none exists. Choosing it opens the show at that season with that episode in focus, by touch, pointer, keyboard and remote; Back returns to the results with the query and place kept. The season and episode are carried in navigation, never inferred. |
| Platforms | All |
| Depends on | [DETAIL-05](#detail-05-changing-the-season), [SEARCH-04](#search-04-search-that-forgives) |
| Security and privacy | Only episodes of the active profile's visible sources |
| Accessibility | Read as "episode title, show, season N episode M" |
| Performance | None new |
| Complexity | Small |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 17 (search) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SEARCH-07-1** A query matching an episode's title lists that episode with its own title first, then its show, season and number, and a picture.
- **AC-SEARCH-07-2** Choosing an episode of season 2 opens the show at season 2 with that episode in focus, by touch, pointer, keyboard and remote.
- **AC-SEARCH-07-3** Back from there returns to the results with the query and the place kept.
- **AC-SEARCH-07-4** A kept page or link naming a season that no longer exists opens the show at its usual place.
- **AC-SEARCH-07-5** An episode's picture is its own still where the source or the metadata already kept has one; the show's picture is used only where none exists, and drawn as the show's. Two episodes of one show that have stills are told apart at a glance.
- **AC-SEARCH-07-6** Stills of 16:9 and 4:3 are shown whole or cropped only at the edges, never stretched; a card keeps its size when its picture arrives, and its words come before its picture.
- **AC-SEARCH-07-7** An episode without a title of its own is named by its number ("Episode 4"), never given an invented title.
- **AC-SEARCH-07-8** (Run 3) Where neither the source nor the kept metadata has a still, one is found by the episode's identifiers (the show's provider ID, season and number, or the episode's own ID), never by its title, from a provider Reflux already uses; cached, a missing one not asked again on every search, and search not waiting for it. No new provider or credential without its review.
- **AC-SEARCH-07-9** (Batch 2.4, D-82; first placed in "Run 4") The results are laid out for each kind of screen and reviewed at the six sizes, with films, shows and episodes told apart.

## DETAIL: details pages

### DETAIL-01 Details page: order and actions

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group H) |
| Problem | The page lists what Reflux knows; it does not help to decide or to go on. |
| Objective | A page that answers in order: what is it, can I watch it now, where was I, what else. |
| Status today | Implemented, needs refinement |
| Evidence | `DetailsScreen.kt` has artwork, title, genre, rating, Play, watched, favourite, versions or episodes, and cast |
| Tests today | `DetailActionsLayoutTest`, `DetailsFocusTest` |
| Tests missing | A render for each form factor and state |
| Required behaviour | One primary action that says what it will do ("Resume at 34 min", "Play S2 E3"). Watched, favourite and download beside it as icons with names. Facts in one line of plain text. Quality as one short sentence; the version list behind it. Then episodes or versions, cast, more like this. Wide screens put text beside the artwork, phones below it. Marking a whole show as watched says how many episodes it changes and can be undone. |
| Platforms | All |
| Depends on | [UX-02](#ux-02-marking-as-watched), [UX-03](#ux-03-adding-to-and-removing-from-favourites), [UX-16](#ux-16-components-refined-not-replaced) |
| Security and privacy | None of its own |
| Accessibility | The heading, then the main action, come first in the reading order |
| Performance | The page shows what the library knows before any lookup |
| Complexity | Large |
| Risk | Medium: the most visited page |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 18 (details pages) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DETAIL-01-1** On every form factor the main action is visible without scrolling and has focus on arrival.
- **AC-DETAIL-01-2** A work that cannot be played says why where Play would be.
- **AC-DETAIL-01-3** Marking a show as watched names the number of episodes, and undo restores each one's former state.
- **AC-DETAIL-01-4** Back returns to the same card in the same place.

### DETAIL-02 More like this

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group H) |
| Problem | The page of a film ends with its cast. |
| Objective | A few works worth watching next, from what the viewer has, each with its reason. |
| Status today | Missing |
| Evidence | The library stores genres, the film's series, names of cast and crew, and what was watched. Jellyfin's people are not read (`JellyfinSource.kt:564`). |
| Tests today | None |
| Tests missing | The rule over a fixture; the row's absence when there is too little |
| Required behaviour | Works of the same series first, then those that share a director or leading actors, then at least two genres and a near period. Each card says why. Never the work itself, one that is away, or the same work twice; watched ones last. With fewer than three the row is not there. Works from outside appear only through SEARCH-05 and by its rules. |
| Platforms | All |
| Depends on | [LIB-08](#lib-08-browse-collections), [LIB-11](#lib-11-truthful-library-facts) |
| Security and privacy | Worked out on the device from the active profile's library |
| Accessibility | The reason is spoken with the title |
| Performance | One indexed read when the row comes into view |
| Complexity | Medium |
| Risk | Medium: people are known by name only, so two people can share one |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 18 (details pages) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DETAIL-02-1** The same work and library give the same row in the same order.
- **AC-DETAIL-02-2** Every card's reason is true for the fixture.
- **AC-DETAIL-02-3** Nothing in the row lacks a playable version.

### DETAIL-03 Faces that fit

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group H) |
| Problem | Cast portraits are cut by the circle, sometimes through the face. |
| Objective | A face is recognisable in every portrait. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#detail-03)) |
| Evidence | An 84 dp circle filled from the top of the picture (`DetailsScreen.kt:761`) |
| Tests today | None for the crop |
| Tests missing | A render with tall, square and wide source pictures |
| Required behaviour | The portrait is a rounded rectangle of two to three, the usual shape of the source pictures, so nothing is cut from most of them; others are filled from the upper middle. Without a picture the initials stand on a plain tone. No page for a person is made. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None of its own |
| Accessibility | Name and role are one spoken item |
| Performance | Pictures are loaded at the size shown |
| Complexity | Small |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 18 (details pages) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DETAIL-03-1** A picture of two to three is shown uncut; a square and a wide one keep the middle of the upper half.
- **AC-DETAIL-03-2** A missing or broken picture shows initials, never an empty frame.

### DETAIL-04 Episodes on a phone

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group H) |
| Problem | Thumbnail, number, title, description and the download mark share one narrow row. |
| Objective | A list that can be read and scrolled with one thumb. |
| Status today | Implemented, needs refinement |
| Evidence | A 176 dp thumbnail and a 56 dp mark (`DetailsScreen.kt:574`, `:694`) leave the text about 60 dp on a 360 dp wide phone, by arithmetic |
| Tests today | `DetailsFocusTest` |
| Tests missing | A render at 360 dp with long titles; the sheet |
| Required behaviour | Each row has a thumbnail of 108 to 144 dp with the progress on it, and beside it "3. Title" in at most two lines, the length and the date. No description stands in the list (the developer, 2026-12-29): it is whole in the sheet. Touching the row plays; a button at its end opens a sheet with the description, download, watched and versions. A downloaded or watched episode has a small mark with a name. Tablets, desktops and televisions keep the wider row. |
| Platforms | Phone |
| Depends on | [UX-16](#ux-16-components-refined-not-replaced), [UX-25](#ux-25-a-phone-interface-of-its-own) |
| Security and privacy | None of its own |
| Accessibility | Targets of at least 48 dp; number, title, length and state are spoken in that order |
| Performance | A season of 200 episodes scrolls without a dropped frame beyond the present rate on the phone, measured |
| Complexity | Medium |
| Risk | Medium: download and focus tests use the present row |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 18 (details pages) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DETAIL-04-1** At 360 dp the text has at least 160 dp, and no word is cut at normal size.
- **AC-DETAIL-04-2** At 200 % text the row grows and nothing overlaps.
- **AC-DETAIL-04-3** Download state can be read and changed without leaving the list.
- **AC-DETAIL-04-4** An episode's open sheet, with its description, stays open after a rotation (until 2026-12-29: the description opened in the list).

### DETAIL-05 Changing the season

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group H) |
| Problem | Seasons are a row of tabs on every device: without counts, without bringing the chosen one into view, and forgetting the place. |
| Objective | Moving between seasons is one obvious step on every device. |
| Status today | Implemented, needs refinement |
| Evidence | `Tab` chips in a sideways scroll (`DetailsScreen.kt:186`); `Destination.Details` has no season |
| Tests today | `DetailsFocusTest` |
| Tests missing | A show with twenty seasons; the place in each season; arriving at a season from a link |
| Required behaviour | The page opens at the season being watched. Phone: one button with the season's name, number of episodes and how many are seen; it opens a sheet with all seasons and their pictures. At the end of a season the next one is offered. Tablet, desktop and television: a row of seasons with counts that keeps the chosen one in view; left and right change it on a television, and the list below follows only after a short pause. Specials come last. Each season keeps its place while the page is open. A notification or Home can open a season or an episode directly. |
| Platforms | All |
| Depends on | [UX-16](#ux-16-components-refined-not-replaced) |
| Security and privacy | None of its own |
| Accessibility | The chosen season is spoken as selected, with its count |
| Performance | A change of season reads only that season |
| Complexity | Medium |
| Risk | Medium: focus on televisions |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 3 (Home, search and details), workstream 18 (details pages) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DETAIL-05-1** From any season any other can be reached in at most two actions on a phone, also with twenty seasons.
- **AC-DETAIL-05-2** Going to another season and back returns to the same episode.
- **AC-DETAIL-05-3** On a television the chosen season is always fully visible, and down leads to its first unseen episode.
- **AC-DETAIL-05-4** A link to a season that no longer exists opens the show at its usual place.
- **AC-DETAIL-05-5** The page opens at the season of the episode the active profile played last, also when earlier seasons are not marked watched; without any history at the first regular season; a season given in navigation always wins. (Developer requirement 2026-12-15)

### DETAIL-06 Seasons and episodes, presented

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-15 |
| Problem | On wide screens the list of episodes takes part of the width and leaves the rest empty; the chosen season and an episode's state are not always clear at a glance. |
| Objective | A show page whose seasons and episodes are clear and quick to move through, using the room there is without crowding it. |
| Status today | Missing |
| Evidence | Episode rows and the season switch are being rebuilt in DETAIL-04 and DETAIL-05 (`feat/beta-4-details`); nothing uses the room beside them |
| Tests today | `SeasonSwitchTest`, `EpisodeVersionsUiTest` |
| Tests missing | Layout at each size, the side panel |
| Required behaviour | The chosen season is unmistakable. Each episode shows its number, title, length, and watched or progress state, and its air date where it helps. Where the window is wide enough, the room beside the episodes holds what is known of the show or season: synopsis, cast and crew, genres, dates and ratings, and reliable facts if the metadata has them; related works only by DETAIL-02's rules. Narrower, it moves below or goes. Never advertising; nothing that pushes the episodes out of view. |
| Platforms | All |
| Depends on | [DETAIL-04](#detail-04-episodes-on-a-phone), [DETAIL-05](#detail-05-changing-the-season), [DETAIL-02](#detail-02-more-like-this) |
| Security and privacy | None of its own |
| Accessibility | The panel is in reading order after the episodes; remote focus enters it only if it has something to act on |
| Performance | No new full-screen layer (B-200) |
| Complexity | Medium |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Proposed. Phase 10 (Convergence), after DETAIL-04 and DETAIL-05 are merged |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DETAIL-06-1** On every size the chosen season is shown as chosen and each episode shows its number, title, length and watched or progress state.
- **AC-DETAIL-06-2** At 1280 dp and wider the room beside the episodes holds information on the show or season, and the first episodes stay in view without scrolling.
- **AC-DETAIL-06-3** Below that width the information moves below the episodes or is left out, without sideways overflow.
- **AC-DETAIL-06-4** A remote never lands in the side panel unless it holds something to act on.
- **AC-DETAIL-06-5** Reviewed renders at the six sizes with twenty seasons, long titles and 200 % text.

## PLAY: playback

### PLAY-01 Audio passthrough on Windows and Linux

| Field | |
| --- | --- |
| Origin | V1.2 |
| Problem | A home-cinema receiver gets decoded sound instead of Dolby or DTS. |
| Objective | The original sound reaches a receiver that can play it. |
| Status today | Missing |
| Evidence | `DesktopCapabilities` reports no passthrough; `audio-spdif` is never set |
| Tests today | `DesktopCapabilitiesTest`, `AudioOutputTest` |
| Tests missing | What the output really did; a receiver |
| Required behaviour | Off until turned on for an output, per format. If the output refuses, the same file plays decoded and the viewer is told. Capabilities follow what was observed, never the setting. Volume and speed say what they cannot do on a passed-through stream. |
| Platforms | Windows, Linux |
| Depends on | [PLAY-14](#play-14-truthful-capability-reporting) |
| Security and privacy | None |
| Accessibility | The notice is text |
| Performance | No change to a normal start of playback |
| Complexity | Large |
| Risk | High: a wrong choice is silence or noise, and there is no receiver to test with |
| Priority | P1: the main reason people name for a dedicated player |
| Decisions open | Hardware, [D-38](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0; its acceptance needs a receiver |

Accepted when:

- **AC-PLAY-01-1** On a named receiver each supported format lights its indicator, recorded with the device.
- **AC-PLAY-01-2** A refusing output plays the file decoded within 3 s and says so.
- **AC-PLAY-01-3** No capability says passthrough before a playback has shown it.

### PLAY-02 Audio passthrough on Android and televisions

| Field | |
| --- | --- |
| Origin | V1.2 |
| Problem | As PLAY-01, on the devices most often beside a receiver. |
| Objective | What Media3 already passes through is proven and reported truthfully. |
| Status today | Partially implemented |
| Evidence | `AndroidCapabilities` reads the output's encodings; Media3 passes through by itself; never heard |
| Tests today | `AndroidCapabilitiesTest` |
| Tests missing | The sink's actual mode; speed while passing through |
| Required behaviour | As built, with the result observed. Changing the speed switches to decoded sound for that playback, never silently fails. |
| Platforms | Android TV, Google TV, Fire TV; phones and tablets over HDMI or USB |
| Depends on | [PLAY-14](#play-14-truthful-capability-reporting) |
| Security and privacy | None |
| Accessibility | As PLAY-01 |
| Performance | None |
| Complexity | Medium |
| Risk | High: no receiver and no physical Google TV |
| Priority | P1: with PLAY-01 |
| Decisions open | [D-38](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0; its acceptance needs a receiver |

Accepted when:

- **AC-PLAY-02-1** On the Fire TV Stick and a named receiver, E-AC-3 and AC-3 arrive undecoded and the playback details say so.
- **AC-PLAY-02-2** Choosing another speed during passthrough still changes the speed.

### PLAY-03 HDR output on the desktop

| Field | |
| --- | --- |
| Origin | V1.2  (confirmed 2026-12-13) |
| Problem | HDR films are shown as SDR, or so Reflux says. |
| Objective | HDR10 reaches an HDR display on Windows, and Reflux states what really happened. |
| Status today | Research required |
| Evidence | `ENGINE_OUTPUTS_HDR = false`, yet the pinned mpv 0.42 sets the display's colour space by default; nobody has looked on an HDR display |
| Tests today | `DesktopCapabilitiesTest` fixes the claim "never" |
| Tests missing | The observed output; SDR films unchanged; the controls over HDR video |
| Required behaviour | Automatic when Windows has HDR on, with "always convert to SDR". The claim follows the observed output. Linux says it converts to SDR: Reflux's window cannot carry HDR there. Dolby Vision is never claimed as Dolby Vision. |
| Platforms | Windows; Linux not feasible with the present window and renderer |
| Depends on | [PLAY-14](#play-14-truthful-capability-reporting) |
| Security and privacy | None |
| Accessibility | None |
| Performance | No dropped frames from it on a 4K film |
| Complexity | Medium |
| Risk | High: display and driver differences; a wrong default would change SDR films |
| Priority | P1: the present statement may be false, which is worse than missing |
| Decisions open | [D-38](../decisions/DECISIONS.md#beta-4-programme) (display); Linux accepted as SDR, [D-26](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0 for Windows; Linux proposed as a documented limit |

Accepted when:

- **AC-PLAY-03-1** On a named HDR display the engine's reported output is PQ and BT.2020 with Windows HDR on and SDR with it off.
- **AC-PLAY-03-2** An SDR test card looks the same with the feature on and off.
- **AC-PLAY-03-3** On Linux the playback details say the picture is converted to SDR.

### PLAY-04 Background audio on Android

| Field | |
| --- | --- |
| Origin | V1.2 |
| Problem | Leaving Reflux stops the sound. |
| Objective | A viewer who asks for it keeps listening with the screen off. |
| Status today | Missing |
| Evidence | No service in the manifest; `onStop` pauses; by the decisions of 2026-10-13 and 2026-11-13, now reversed by D-06 |
| Tests today | `SurfaceContinuityOnDeviceTest` and the stand-by rules (today's behaviour) |
| Tests missing | The service, its notification, focus and stop rules |
| Required behaviour | "Keep playing audio when I leave", off by default. The picture stops being decoded; the sound continues with a media notification. Returning shows the same position. Paused for long, it stops by itself. |
| Platforms | Android phone and tablet; not televisions |
| Depends on | [PLAY-06](#play-06-system-media-controls) |
| Security and privacy | The lock screen shows no title for a profile with a PIN |
| Accessibility | The notification's controls are named |
| Performance | No video decoder is held in the background |
| Complexity | Medium |
| Risk | Medium: one engine and one session must move from the screen to a service; the store asks for a declaration |
| Priority | P1: asked for often, and Android 17 tightens the rules |
| Decisions open | The default and what may continue, [D-27](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PLAY-04-1** With it on, Home and then ten minutes of dark screen play without a gap over a second on both Android devices.
- **AC-PLAY-04-2** With it off, leaving pauses as today.
- **AC-PLAY-04-3** Fire TV and Google TV keep no decoder and play nothing in the background.

### PLAY-05 Desktop media keys

| Field | |
| --- | --- |
| Origin | V1.2 |
| Problem | The keyboard's Play key does nothing while another window is in front, and on Linux never. |
| Objective | Media keys work wherever Reflux plays. |
| Status today | Partially implemented |
| Evidence | `Keys.kt` reads Windows media keys only while Reflux has focus |
| Tests today | `DesktopKeysTest` |
| Tests missing | Unfocused keys; Linux |
| Required behaviour | Play, pause, next and previous act on Reflux while it has something to play, through the system's own media controls (PLAY-06), never by a global keyboard hook. |
| Platforms | Windows, Linux |
| Depends on | [PLAY-06](#play-06-system-media-controls) |
| Security and privacy | No keyboard hook: Reflux never sees other keys |
| Accessibility | Helps people who cannot reach the window |
| Performance | None |
| Complexity | Small |
| Risk | Low after PLAY-06 |
| Priority | P1: basic desktop behaviour |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PLAY-05-1** With another application in front, each media key acts once.
- **AC-PLAY-05-2** With nothing playing, the keys are left to the system.

### PLAY-06 System media controls

| Field | |
| --- | --- |
| Origin | V1.2 |
| Problem | The system's media panel, lock screen and headset buttons do not know Reflux. |
| Objective | Reflux appears there with its title, artwork and controls. |
| Status today | Partially implemented |
| Evidence | Android has an activity-owned `MediaSession`; Windows and Linux have nothing; `LinuxIdleInhibitor` shows the D-Bus route through JNA |
| Tests today | None for the desktop; `LinuxIdleInhibitorTest` for the same D-Bus route |
| Tests missing | Windows and Linux; failure without a session bus |
| Required behaviour | System media controls on Windows, MPRIS on Linux, the session on Android. They disappear when nothing plays. If they fail, playback goes on. |
| Platforms | Windows, Linux, Android |
| Depends on | Nothing |
| Security and privacy | Titles of a profile with a PIN are replaced by "Reflux" |
| Accessibility | The system's own accessible controls |
| Performance | Updates on change, not on a timer |
| Complexity | Large |
| Risk | Medium: hand-written native calls; a fault there must never end Reflux |
| Priority | P1: PLAY-04 and PLAY-05 stand on it |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PLAY-06-1** Title, artwork, play, pause, next and previous work in Windows' media panel and in GNOME's and Plasma's.
- **AC-PLAY-06-2** Closing Reflux removes its entry; a session without D-Bus plays as before.

### PLAY-07 Multi-part films

| Field | |
| --- | --- |
| Origin | V1.2 |
| Problem | CD1 and CD2 are two films. |
| Objective | One film, one timeline. |
| Status today | Partially implemented |
| Evidence | `NameParser` finds the part and `MediaVersion.part` stores it; nothing joins them |
| Tests today | `MediaPathParserTest.editionsAndParts` |
| Tests missing | Joining, seeking and resuming across the boundary |
| Required behaviour | Parts in one folder with one name and the same format become one version, "2 parts". Anything uncertain stays separate. |
| Platforms | All |
| Depends on | [LIB-01](#lib-01-multi-library-membership) |
| Security and privacy | None |
| Accessibility | None new |
| Performance | No audible gap over a second on the desktop, two on Android |
| Complexity | Medium |
| Risk | Low to medium: a title such as "Part Two" must never be joined |
| Priority | P2: old collections only |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PLAY-07-1** A two-part fixture shows one version whose length is the sum, and a seek across the boundary lands within a second.
- **AC-PLAY-07-2** Resume in the second part returns there.
- **AC-PLAY-07-3** "Dune" and "Dune: Part Two" stay two films.

### PLAY-08 Disc structures

| Field | |
| --- | --- |
| Origin | V1.2 |
| Problem | A ripped BDMV or VIDEO_TS folder is skipped. |
| Objective | An unprotected disc folder plays its main film where the engine can. |
| Status today | Missing |
| Evidence | `MediaPathParser` returns `DISC_STRUCTURE`; the Windows libmpv is built without disc support |
| Tests today | `MediaPathParserTest` |
| Tests missing | Playing; network and protected discs |
| Required behaviour | One film per disc folder, main title only, no menus. A disc on a network share and any disc on Android say why they cannot play. A protected disc is reported as protected; Reflux contains no way around it. |
| Platforms | Windows and Linux, local folders; not Android |
| Depends on | [PLAY-14](#play-14-truthful-capability-reporting) |
| Security and privacy | Nothing that circumvents protection is shipped, fetched or enabled |
| Accessibility | The reason is text |
| Performance | None |
| Complexity | Large |
| Risk | Medium: needs another libmpv build with GPL parts, and its licence record |
| Priority | P3: few people, high cost |
| Decisions open | The libmpv build, [D-26](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0 if D-26 allows the build; otherwise the explanation only |

Accepted when:

- **AC-PLAY-08-1** An unprotected BDMV and a VIDEO_TS folder each play their main title with chapters and tracks on Windows and Linux.
- **AC-PLAY-08-2** The same folder on a share, and on Android, gives its reason.

### PLAY-09 Picture controls

| Field | |
| --- | --- |
| Origin | V1.2 |
| Problem | The picture cannot be adjusted: no aspect, zoom, brightness or deinterlacing. |
| Objective | The few controls that rescue a bad file or screen. |
| Status today | Missing |
| Evidence | No such control in `ui`, `playback` or `android` |
| Tests today | None |
| Tests missing | Each control's effect at zero and away from it |
| Required behaviour | Aspect and zoom everywhere; deinterlacing on the desktop; brightness, contrast, saturation and gamma on the desktop, under Advanced, with one reset. On Android colour controls are offered only if they cost nothing measurable. |
| Platforms | All, with colour controls on the desktop first |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | Sliders have values in words |
| Performance | On Android a 4K 60 file drops no more frames than without it |
| Complexity | Medium |
| Risk | Medium: HDR films and colour controls do not mix; they are disabled with a reason |
| Priority | P2: aspect and zoom matter most |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 5 (subtitles and picture) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PLAY-09-1** With every control at zero the picture is identical to one without them.
- **AC-PLAY-09-2** An interlaced fixture shows no combing with deinterlacing on.
- **AC-PLAY-09-3** Reset returns everything in one action.

### PLAY-10 Chapter navigation

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Chapters can be chosen from a list but not stepped through. |
| Objective | Next and previous chapter from any input. |
| Status today | Implemented, needs refinement |
| Evidence | `PlayerMenu.CHAPTERS`, marks on the timeline, skip offers; `MEDIA_NEXT` goes to the next episode |
| Tests today | `ChaptersOnDeviceTest`, `SkipSegmentsTest` |
| Tests missing | Stepping; the first and last chapter |
| Required behaviour | A step to the next or previous chapter; "previous" near a chapter's start goes to the one before. Next episode keeps its own control. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | The chapter's name is announced |
| Performance | As a seek |
| Complexity | Small |
| Risk | Low; the controller mapping is crowded |
| Priority | P2: refinement of something that works |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PLAY-10-1** On a three-chapter fixture each step lands within 100 ms on the desktop and 500 ms on Android.

### PLAY-11 Audio-track selection

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | The right language or mix must be easy to find and stay chosen. |
| Objective | A clear list, a remembered choice, and a language preference for the profile. |
| Status today | Implemented, needs refinement |
| Evidence | Lists with language, codec and channels on both engines; the preferred language is the system's for everyone (`Platform.preferredLanguages`). A subtitle choice is remembered per work (`rememberSubtitle`); nothing equal was found for the sound |
| Tests today | `PlaybackPlannerTest`, `TrackSelectorTest`, `PlayerMenusTest` |
| Tests missing | A stored preference; the choice across a series |
| Required behaviour | As built, with the profile's preferred languages (PROF-04) deciding the first choice, and the choice kept for the rest of a show. |
| Platforms | All |
| Depends on | [PROF-04](#prof-04-playback-preferences-per-profile) |
| Security and privacy | Per profile |
| Accessibility | Track names are complete words |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1: daily use in mixed-language homes |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PLAY-11-1** A profile that prefers Japanese starts a dual-audio episode in Japanese; another starts it in English.
- **AC-PLAY-11-2** A choice made in one episode holds in the next.

### PLAY-12 Video-track selection

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A file with more than one picture track plays only the first. |
| Objective | The other tracks can be chosen where they exist. |
| Status today | Partially implemented |
| Evidence | `MpvPlayer.selectVideo` exists; no list in `PlayerMenu` |
| Tests today | None |
| Tests missing | The list and both engines |
| Required behaviour | A list that appears only when a file has more than one picture track, under Advanced. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | As other lists |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P3: rare files |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PLAY-12-1** A two-track fixture offers the list and switches on both engines; an ordinary file shows no list.

### PLAY-13 Playback speed

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Speed works in seven steps; its limits are unstated. |
| Objective | Accurate speed with natural pitch, and a clear rule with passthrough. |
| Status today | Implemented, needs refinement |
| Evidence | `PlaybackController.SPEEDS`, 0.5 to 2.0 |
| Tests today | Player interface tests |
| Tests missing | Measured duration and pitch; the passthrough rule |
| Required behaviour | The present steps stay. The chosen speed is shown while it is not normal, and returns to normal for the next title. |
| Platforms | All |
| Depends on | [PLAY-14](#play-14-truthful-capability-reporting) |
| Security and privacy | None |
| Accessibility | The speed is announced |
| Performance | No dropped frames at 2.0 on a 1080p film on every target |
| Complexity | Small |
| Risk | Low |
| Priority | P2: works today |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PLAY-13-1** At each speed a fixture's duration is right within 1 % and a 440 Hz tone keeps its pitch within 1 %.

### PLAY-14 Truthful capability reporting

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Some capabilities are stated in code rather than seen, and at least one may be false. |
| Objective | Reflux claims only what it has observed on this device, and says "unknown" otherwise. |
| Status today | Partially implemented |
| Evidence | `ENGINE_OUTPUTS_HDR = false`, `audioPassthrough = emptySet()` are constants; AGENTS.md asks for observation |
| Tests today | `DesktopCapabilitiesTest`, `AndroidCapabilitiesTest` |
| Tests missing | Where each value came from |
| Required behaviour | Every capability carries observed, stated by the engine, or unknown. Playback details and the support report show it. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | The report names no file or title |
| Accessibility | Text |
| Performance | Read after playback starts, never before it |
| Complexity | Medium |
| Risk | Medium: the planner reads these values |
| Priority | P0: passthrough, HDR and discs depend on it |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PLAY-14-1** No capability is true or false without an observation or a named engine fact, held by a test.
- **AC-PLAY-14-2** After a playback the details name the output that was used.

### PLAY-15 Seek-bar space and control density

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13; B-137 family |
| Problem | The controls must leave the timeline and the picture room. |
| Objective | A player bar that stays calm at every size. |
| Status today | Implemented and verified |
| Evidence | PLAYBACK.md section 21; verified by rendered tests at six sizes, not by eye on a phone |
| Tests today | `PlayerChromeLayoutTest.theTimelineKeepsRealWidthAtEverySizeAndNextEpisodeTakesNoneOfIt` |
| Tests missing | Largest text on a phone in landscape; the controls this programme adds |
| Required behaviour | The timeline keeps at least half the width. New controls (chapter step, picture, speed shown) go in the existing lists, not on the bar. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | Targets keep their minimum size at the largest text |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1: a limit every new player control must respect |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 4 (playback) |
| Scope disposition | In 1.0 as a standing limit |

Accepted when:

- **AC-PLAY-15-1** After every player feature of this programme the layout test still passes at all six sizes and the largest text.

### PLAY-16 Volume and fullscreen that do only what they are asked

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-15; B-207, B-208 |
| Problem | Changing the volume with arrows, the D-pad or a stick brings up all of the player's controls; and in fullscreen, F or Escape can return to the window and put the film in the mini-player at the same time. |
| Objective | A player whose inputs each change one thing: volume shows only a volume indicator, F and Escape change only fullscreen, and the mini-player comes only when asked for. |
| Status today | Partially implemented |
| Evidence | Volume, fullscreen and the mini-player exist (PLAYBACK.md); the faults are B-207 and B-208, causes not yet read in the code |
| Tests today | `PlayerChromeLayoutTest`, the player's key tests |
| Tests missing | Volume while the controls are hidden; F and Escape in fullscreen; mini-player and back |
| Required behaviour | A volume change by keyboard, D-pad, stick or the player's own control shows one compact indicator (a speaker that is muted, low or high, and a short level bar, at the bottom right, with no background: a soft dark edge keeps it legible over any picture) that updates in place and leaves after a short rest, without bringing the controls, moving focus, seeking or changing presentation. Windowed, fullscreen and the mini-player are three separate presentations of one session: F toggles fullscreen and the window; Escape in fullscreen returns to the window; Escape in the window keeps its current meaning; only an explicit command opens the mini-player, and returning from it restores the presentation it left. The permanent volume control has a place in the bar that keeps PLAY-15's timeline width. Android's hardware volume keys keep the system's behaviour. |
| Platforms | All |
| Depends on | [PLAY-15](#play-15-seek-bar-space-and-control-density) |
| Security and privacy | None |
| Accessibility | The indicator is announced as the volume level; focus never moves to it. The wheel over the volume button turns the volume by 2 % a notch |
| Performance | The indicator draws without the controls' layer |
| Complexity | Medium |
| Risk | Medium: input routing is shared by every page |
| Priority | P1 |
| Decisions open | None |
| Plan | Proposed. Run 3 (state, input and layout), Run 4 (polish and device checks); not a condition of Run 2. Since D-82: Batch 2.4, device checks in Phase 3 |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PLAY-16-1** A volume change by keyboard, D-pad or stick while the controls are hidden shows only the volume indicator; the controls stay hidden and focus does not move.
- **AC-PLAY-16-2** Repeated changes update one indicator, which leaves after a short rest; while the controls are shown, a change updates their volume and adds no second indicator.
- **AC-PLAY-16-3** In fullscreen, F and Escape each return to the window with the same session and position, and neither opens the mini-player.
- **AC-PLAY-16-4** The mini-player opens only by its own command, and returning from it restores the presentation it was opened from.
- **AC-PLAY-16-5** The volume control has a place in the bar at the six sizes and the largest text, and AC-PLAY-15-1 still passes.
- **AC-PLAY-16-6** Checked with the Fire TV's remote and a desktop keyboard, recorded as physical.

### PLAY-17 The system's own volume on the desktop

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-16 |
| Problem | On Windows and Linux the player's volume is a gain inside Reflux, apart from the system's master volume: with the system at 5 % and Reflux at 100 %, the slider says full while the sound is faint. |
| Objective | On the desktop, Reflux's volume is the system's master volume: changing it in Reflux changes the system's, and a change made outside Reflux shows in Reflux. |
| Status today | Research required |
| Evidence | Volume is mpv's `volume` and `mute` (`MpvPlayer.kt`), kept for the session in `AppState.volume`; Android and televisions already follow the system's media volume (`AndroidPlatform.systemVolume`). Research: [SYSTEM-VOLUME.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/run-3/SYSTEM-VOLUME.md) |
| Tests today | `PlaybackSessionTest`, `PointerTest` (the wheel), `PlayerChromeLayoutTest` |
| Tests missing | A fake system volume: setting, external change, mute, unavailable service, device change, no echo |
| Required behaviour | On Windows (the default output device's endpoint volume) and Linux (the sound server's default output, PulseAudio or PipeWire, with ALSA as a fallback), Reflux's volume control and indicator show and set the master level and mute, and follow changes made elsewhere and a change of output device. Where the system's volume cannot be reached, Reflux's own volume works as today. Android and televisions keep the system's media volume. |
| Platforms | Windows, Linux; Android and televisions unchanged |
| Depends on | [PLAY-16](#play-16-volume-and-fullscreen-that-do-only-what-they-are-asked) |
| Security and privacy | Changes a setting outside Reflux that other applications share; nothing is sent |
| Accessibility | The level is announced as today |
| Performance | No polling where the system reports changes |
| Complexity | Large |
| Risk | High: the master volume outlives Reflux and affects every application |
| Priority | P1 |
| Decisions open | Whether it is a setting and its default; whether a vertical slider at the player's right replaces the bar's ([research](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-3-RESEARCH.md#4-volume-as-the-systems-master-volume-new-under-research)) |
| Plan | Pending developer decision; Run 3, after PLAY-16 |
| Scope disposition | In 1.0, subject to the decision |

Accepted when (proposed, to be confirmed with the decision):

- **AC-PLAY-17-1** On Windows, a change in Reflux moves the system's master level to the same value within 1 %, and a change in the system's own control shows in Reflux's indicator within a second.
- **AC-PLAY-17-2** The same in the Linux VM with PipeWire, recorded as VM.
- **AC-PLAY-17-3** Mute in either direction is reflected; a change of output device shows the new device's level.
- **AC-PLAY-17-4** With no system volume reachable, Reflux's own volume works as before and says nothing alarming.
- **AC-PLAY-17-5** Android and televisions behave as before.

## SUB: subtitles

### SUB-01 Subtitle background

| Field | |
| --- | --- |
| Origin | V1.2; developer requirement 2026-12-13 |
| Problem | Subtitles vanish on bright scenes. |
| Objective | A background the viewer controls. |
| Status today | Implemented and verified |
| Evidence | `core/playback/SubtitleStyle.kt` (none, black, grey; 25 to 100 %), per profile; verified by automated and rendered tests |
| Tests today | `SubtitleStyleTest`, `SubtitleAppearanceTest` |
| Tests missing | A pixel check of Android's own subtitle layer |
| Required behaviour | As built. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | Per profile |
| Accessibility | A main legibility tool |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P2: only evidence remains |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 5 (subtitles and picture) |
| Scope disposition | In 1.0; evidence outstanding |

Accepted when:

- **AC-SUB-01-1** On a phone, a tablet and the Fire TV the chosen background is seen in a capture of a text subtitle.

### SUB-02 Subtitle size

| Field | |
| --- | --- |
| Origin | V1.2; developer requirement 2026-12-13 |
| Problem | One size does not suit a phone and a television. |
| Objective | A size that applies to every kind of subtitle it can. |
| Status today | Implemented, needs refinement |
| Evidence | 60 to 200 %; picture subtitles scale on Android; scaling of them on the desktop is not shown by a test |
| Tests today | `SubtitleStyleTest`, `SubtitleAppearanceTest` |
| Tests missing | Picture subtitles on the desktop |
| Required behaviour | Text, styled and picture subtitles all follow the size; where a kind cannot, the setting says so. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | Per profile |
| Accessibility | As SUB-01 |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 5 (subtitles and picture) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SUB-02-1** A text, an ASS and a PGS fixture each grow by the chosen factor on both engines.

### SUB-03 Subtitle position, delay and kinds

| Field | |
| --- | --- |
| Origin | V1.2; developer requirement 2026-12-13 |
| Problem | Position works, but late or early subtitles cannot be corrected. |
| Objective | Place and timing under the viewer's control. |
| Status today | Partially implemented |
| Evidence | Position is in `SubtitleStyle`; no delay control was found |
| Tests today | `SubtitlePlacementTest` |
| Tests missing | Delay on both engines; position for picture subtitles on the desktop |
| Required behaviour | Position as built. Delay in steps of 0.1 s, for the current title only, shown while not zero, with a reset. No new fonts: bundling one needs a licence decision. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | The delay is announced |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1: a file with wrong timing is unwatchable today |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 5 (subtitles and picture) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SUB-03-1** Each step moves the next cue by 0.1 s on both engines, earlier and later.
- **AC-SUB-03-2** The next title starts without a delay.

### SUB-04 Subtitles and the controls

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13; B-137 |
| Problem | Controls and settings panels can cover subtitles or make them jump. |
| Objective | Subtitles stay readable and calm whatever is open. |
| Status today | Implemented, needs refinement |
| Evidence | `SubtitleStyle.lift`; B-137 Fixed (automated, rendered); no device or VM walk |
| Tests today | `SubtitlePlacementTest`, `MpvEngineTest` |
| Tests missing | A walk on devices; every settings panel |
| Required behaviour | Subtitles rise above the controls and return, once each way. An open settings list never moves them. While their own style is being changed, they stay visible beside the panel. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | Never covered at the largest text |
| Performance | No layout work per frame |
| Complexity | Small |
| Risk | Low |
| Priority | P1: seen in every film |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 5 (subtitles and picture) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SUB-04-1** On each form factor, showing and hiding the controls moves subtitles once each way with no overlap.
- **AC-SUB-04-2** With the subtitle settings open, a sample line or the live line is visible.

## BG: background monitoring

### BG-01 Background engine

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Reflux learns of new media only while it is open. |
| Objective | One engine that checks sources, detects what changed, and records it once. |
| Status today | Missing |
| Evidence | `LibraryPipeline.watch` runs only inside the application |
| Tests today | Pipeline tests (foreground) |
| Tests missing | Everything in [BACKGROUND-MONITORING-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/BACKGROUND-MONITORING-RESEARCH.md) |
| Required behaviour | A pass asks each source whether anything moved, reads only what did, compares before and after, and writes each event once. A source's first pass is silent. Renames, moves and corrections are not additions. The same code runs on every platform; only scheduling and delivery differ. |
| Platforms | All |
| Depends on | [LIB-01](#lib-01-multi-library-membership), [LIB-11](#lib-11-truthful-library-facts), [SEC-02](#sec-02-secrets-used-in-the-background) |
| Security and privacy | A pass uses the same sealed credentials and never asks for one |
| Accessibility | None |
| Performance | A pass with no change on a 5,000-item server makes one cheap request per library; its time and memory are measured |
| Complexity | Large |
| Risk | High: a second process must never write the library while the application does |
| Priority | P0: every notification and platform adapter stands on it |
| Decisions open | None for the engine; intervals are [D-30](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-BG-01-1** One added episode gives exactly one event, after a crash between recording and delivering too.
- **AC-BG-01-2** A first pass, a restored source and an upgrade give no "added" event.
- **AC-BG-01-3** A rename, a move and an Identify correction give none.
- **AC-BG-01-4** The application and a worker never write at the same time; opening Reflux during a pass starts within five seconds.

### BG-02 Background checks on Android

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Android decides when an application may work. |
| Objective | Checks about hourly when Android allows, stated honestly. |
| Status today | Missing |
| Evidence | No WorkManager in the build, no notification permission in the manifest |
| Tests today | None |
| Tests missing | Doze, a rarely used application, a restrictive manufacturer |
| Required behaviour | Periodic work on unmetered networks by default. No exact alarms, no permanent service, no request to be exempted from battery limits. Settings say what Android may delay. |
| Platforms | Android phone and tablet |
| Depends on | [BG-01](#bg-01-background-engine), [NOTIF-06](#notif-06-notification-preferences) |
| Security and privacy | Works only after the device has been unlocked once |
| Accessibility | The promise is plain text |
| Performance | No pass over eight minutes; battery use measured over a day |
| Complexity | Medium |
| Risk | Medium: some phones stop background work entirely |
| Priority | P0: the largest audience and the clearest rules |
| Decisions open | [D-30](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-BG-02-1** With Reflux closed, a new episode on a test server is notified on both Android devices, with the delay recorded.
- **AC-BG-02-2** After a forced stop nothing is promised and the next start catches up.

### BG-03 Background checks on Windows

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Nothing of Reflux runs on Windows once it is closed. |
| Objective | Checks while the person is signed in, without a permanent process. |
| Status today | Missing |
| Evidence | The installer creates "no service, task, startup entry" (RELEASE.md); no tray |
| Tests today | None |
| Tests missing | A headless start, its cost, the task's life with install and uninstall |
| Required behaviour | Turning it on creates a task for the person, turning it off or uninstalling removes it. Each run starts, checks and ends. |
| Platforms | Windows |
| Depends on | [BG-01](#bg-01-background-engine), [NOTIF-06](#notif-06-notification-preferences) |
| Security and privacy | Runs as the person, never elevated; no service |
| Accessibility | None |
| Performance | Memory and time of one run measured before the interval is fixed |
| Complexity | Large |
| Risk | High: the cost of a short Java process is not known |
| Priority | P1: after Android has proved the engine |
| Decisions open | Scheduled run or a tray process, [D-28](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-BG-03-1** With Reflux closed and the person signed in, a new file is notified within the stated interval.
- **AC-BG-03-2** After turning it off and after uninstalling, no task or process remains.

### BG-04 Background checks on Linux

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | As BG-03, on desktops that differ. |
| Objective | Checks while the person is signed in, where the desktop allows. |
| Status today | Missing |
| Evidence | No timer or autostart entry of Reflux's |
| Tests today | None |
| Tests missing | A locked keyring, no notification service, each package format |
| Required behaviour | A timer of the person's own, written when turned on and removed when turned off. A locked keyring pauses server checks and is never called a lost sign-in. |
| Platforms | Linux |
| Depends on | [BG-01](#bg-01-background-engine), [NOTIF-06](#notif-06-notification-preferences) |
| Security and privacy | Server checks need the keyring; a session-only sign-in cannot be checked in the background, and Settings says so |
| Accessibility | None |
| Performance | As BG-03 |
| Complexity | Large |
| Risk | High: as BG-03, with more variety |
| Priority | P1: after Windows, which shares the headless run |
| Decisions open | [D-28](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-BG-04-1** In the Ubuntu VM a new file is notified with Reflux closed, recorded as a VM result.
- **AC-BG-04-2** With the keyring locked no source is marked signed out and nothing is notified as lost.
- **AC-BG-04-3** Turning it off leaves no unit file.

### BG-05 New media on televisions

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A television sleeps, and its launcher decides what it shows. |
| Objective | New episodes reach the places a television really shows. |
| Status today | Partially implemented |
| Evidence | `WatchNextPublisher` on Android TV; nothing on Fire OS by decision (2026-10-18) |
| Tests today | `WatchNextTest`, `WatchNextOnDeviceTest` |
| Tests missing | What Google TV 16 does with a notification; Fire TV on the device |
| Required behaviour | Android TV: a new episode of a followed show in Watch Next. Both: "What's new" when Reflux opens. System notifications only where a test shows they appear, and off by default on Fire TV. |
| Platforms | Android TV, Google TV, Fire TV |
| Depends on | [BG-01](#bg-01-background-engine), [NOTIF-07](#notif-07-whats-new-notification-history) |
| Security and privacy | Nothing for a profile with a PIN, as today |
| Accessibility | What's new is reachable by remote and read out |
| Performance | None while asleep |
| Complexity | Medium |
| Risk | Medium: undocumented launcher behaviour |
| Priority | P2: in-application history is the dependable part |
| Decisions open | None |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0; system notifications depend on the test |

Accepted when:

- **AC-BG-05-1** On the Google TV emulator a new episode of a watched show reaches Watch Next, recorded as emulator evidence.
- **AC-BG-05-2** What each television does with a notification is recorded before any promise is written.

### BG-06 Cheap change signals for each source

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Reading a whole server every hour is wasteful; each source can say "nothing changed" differently. |
| Objective | The cheapest reliable question for each kind of source. |
| Status today | Partially implemented |
| Evidence | Only `LocalFolderSource` signals change; the others are read whole |
| Tests today | Source tests |
| Tests missing | Each signal and its fallback |
| Required behaviour | Local folders watch while open and compare times otherwise. Jellyfin and Emby ask for items saved since last time. Plex compares the newest additions. SMB and WebDAV compare folders. DLNA compares its update counter. A signal that proves unreliable is dropped for a full read at a slower pace. |
| Platforms | All |
| Depends on | [BG-01](#bg-01-background-engine) |
| Security and privacy | The same requests as a normal read |
| Accessibility | None |
| Performance | The point of the feature; requests and time per source are recorded |
| Complexity | Large |
| Risk | Medium: several behaviours need a live server to confirm |
| Priority | P1: the engine works without it, at a higher cost |
| Decisions open | None |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0; Emby and DLNA with their adapters |

Accepted when:

- **AC-BG-06-1** For each source kind a pass without changes makes the stated number of requests, shown by a fixture.
- **AC-BG-06-2** A server that never moves its counter is still noticed at the slower pace.

## NOTIF: notifications

### NOTIF-01 Notification delivery and form

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Reflux cannot notify at all. |
| Objective | Native notifications with Reflux's icon, a title, one line and the time. |
| Status today | Missing |
| Evidence | No channel, toast or D-Bus notification code |
| Tests today | None |
| Tests missing | Each platform, and the case where it is not allowed |
| Required behaviour | Title says what happened, the line says to what: "Episode added" / "Black Clover - Episode 11 added for Season 2". The system's own style, icon and time. If the system does not allow it, the history still has it and Settings says why. |
| Platforms | Android, Windows, Linux; televisions as BG-05 |
| Depends on | [BG-01](#bg-01-background-engine) |
| Security and privacy | Nothing about a profile with a PIN on any lock screen or panel |
| Accessibility | The system's accessible notifications; complete words |
| Performance | None |
| Complexity | Large |
| Risk | Medium: Windows shows them only for an application with a registered identity, which the zip does not have |
| Priority | P0: the visible half of the requirement |
| Decisions open | Notifications for profiles with a PIN, [D-29](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-NOTIF-01-1** The reference notification appears as specified on both Android devices, Windows and the Ubuntu VM.
- **AC-NOTIF-01-2** With notifications blocked by the system, Settings says so and the history fills.

### NOTIF-02 Episode, film, season and library events

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | New media arrives unseen. |
| Objective | The right event for what arrived. |
| Status today | Missing |
| Evidence | As BG-01 |
| Tests today | None |
| Tests missing | Each event and the limits between them |
| Required behaviour | Episode added, movie added, season added (a season that arrives whole), library updated (many works at once). An unidentified file uses the name the library shows. |
| Platforms | As NOTIF-01 |
| Depends on | [NOTIF-01](#notif-01-notification-delivery-and-form) |
| Security and privacy | As NOTIF-01 |
| Accessibility | As NOTIF-01 |
| Performance | None |
| Complexity | Medium |
| Risk | Medium: identification may finish after the file is found |
| Priority | P0: the reference case |
| Decisions open | None |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-NOTIF-02-1** One episode, three episodes, a whole season and forty films each give the one notification specified for them.
- **AC-NOTIF-02-2** A second copy of an episode already in the library gives none.

### NOTIF-03 Download events

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A finished or failed download says nothing once the viewer has moved on. |
| Objective | Completion and failure are told once, where the person is. |
| Status today | Missing |
| Evidence | The Downloads page shows both; nothing else does |
| Tests today | `DownloadsUiTest` |
| Tests missing | Events with Reflux open, in the background and closed |
| Required behaviour | Download completed and download failed, with the reason in words and a way to retry. Inside Reflux as a notice, outside as a notification. On the desktop, downloads run only while Reflux runs, so their events do too. |
| Platforms | All with downloads |
| Depends on | [NOTIF-01](#notif-01-notification-delivery-and-form), [DOWN-01](#down-01-downloads-continue-in-the-background-on-android) |
| Security and privacy | As NOTIF-01 |
| Accessibility | As NOTIF-01 |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1: with background downloads |
| Decisions open | None |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-NOTIF-03-1** A download that finishes with Reflux in the background on Android is notified once and opens the film.
- **AC-NOTIF-03-2** A failure names its reason and offers Try again.

### NOTIF-04 Source unavailable and restored

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A server that stopped answering is discovered at film time. |
| Objective | The person who wants to know is told, without noise from a laptop changing networks. |
| Status today | Partially implemented |
| Evidence | Availability is checked every 30 s while open and shown under Sources |
| Tests today | Pipeline availability tests |
| Tests missing | Outages over several passes; a whole network away |
| Required behaviour | Off by default. Told after several failed passes, once per outage; "restored" only if "unavailable" was told. A sign-in that has ended is its own message. |
| Platforms | As NOTIF-01 |
| Depends on | [NOTIF-01](#notif-01-notification-delivery-and-form) |
| Security and privacy | The source's name only |
| Accessibility | As NOTIF-01 |
| Performance | None |
| Complexity | Small |
| Risk | Medium: false alarms |
| Priority | P2: useful to people who run a server |
| Decisions open | None |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-NOTIF-04-1** One missed pass tells nothing; a lasting outage tells once and its end once.
- **AC-NOTIF-04-2** Leaving the home network does not produce one message per source.

### NOTIF-05 Grouping and no duplicates

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Twenty episodes must not be twenty interruptions, and nothing may be told twice. |
| Objective | One message per thing worth knowing. |
| Status today | Missing |
| Evidence | As BG-01 |
| Tests today | None |
| Tests missing | Retries, overlapping passes, a show that grows over a day |
| Required behaviour | Episodes of a show and season are one message that grows. Above a limit, one library message. Every event has a key that can be stored once. |
| Platforms | All |
| Depends on | [NOTIF-02](#notif-02-episode-film-season-and-library-events) |
| Security and privacy | None |
| Accessibility | Replaced messages do not repeat aloud |
| Performance | None |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: without it the feature would be turned off |
| Decisions open | None |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-NOTIF-05-1** Two passes over the same files give one message.
- **AC-NOTIF-05-2** A fourth episode an hour later changes the existing message where the system allows.

### NOTIF-06 Notification preferences

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | People differ in what they want to hear. |
| Objective | A master switch, kinds, sources, quiet hours and network use. |
| Status today | Missing |
| Evidence | No setting exists |
| Tests today | None |
| Tests missing | Defaults, per profile and device, permission refused |
| Required behaviour | Off until turned on, with one sentence on what it does. Then per kind and per source, unmetered networks only, quiet hours. The system's permission is asked for at that moment. |
| Platforms | All |
| Depends on | [PERS-06](#pers-06-settings-structure-and-search) |
| Security and privacy | Nothing runs in the background before consent |
| Accessibility | Ordinary settings rows |
| Performance | Off means nothing is scheduled |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: consent comes first |
| Decisions open | [D-29](../decisions/DECISIONS.md#beta-4-programme), [D-30](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-NOTIF-06-1** On a new installation nothing is scheduled until the switch is on.
- **AC-NOTIF-06-2** A muted source gives no message and still appears in the history.
- **AC-NOTIF-06-3** Two profiles have different choices.

### NOTIF-07 What's new: notification history

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A dismissed or blocked notification is lost. |
| Objective | The same events inside Reflux, on every platform. |
| Status today | Missing |
| Evidence | As BG-01 |
| Tests today | None |
| Tests missing | Limits, isolation, clearing |
| Required behaviour | A page with the events of the last weeks, newest first, unread marked, each opening its work. Kept within a limit and cleared with the profile's history. |
| Platforms | All, televisions included |
| Depends on | [BG-01](#bg-01-background-engine) |
| Security and privacy | Per profile; shown only after the PIN |
| Accessibility | A list with headings by day |
| Performance | Bounded |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: the only surface that works everywhere |
| Decisions open | None |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-NOTIF-07-1** Every delivered and every blocked event is in the list of its profile only.
- **AC-NOTIF-07-2** Clearing the history empties it.

### NOTIF-08 Notifications open the right place

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A notification that only opens Home wastes the tap. |
| Objective | Each one opens its work, page or problem, in the right profile. |
| Status today | Partially implemented |
| Evidence | `reflux://watch/…` exists for Watch Next; the desktop cannot receive a link |
| Tests today | `WatchNextLinkTest` |
| Tests missing | Desktop links, locked profiles, works that have gone |
| Required behaviour | A link carries the work and profile. A locked profile asks for its PIN first. A work that has gone opens the history with a sentence. On Linux a message from a finished check may only inform. |
| Platforms | Android, Windows, Linux where the desktop allows |
| Depends on | [NOTIF-01](#notif-01-notification-delivery-and-form), [SRC-08](#src-08-open-with-reflux) |
| Security and privacy | Links are untrusted: they name an item, never a file or address, and never skip a PIN |
| Accessibility | Focus lands on the opened work |
| Performance | None |
| Complexity | Medium |
| Risk | Medium: receiving a link on the desktop is new |
| Priority | P1: completes the feature |
| Decisions open | None |
| Plan | Approved. Phase 7 (New sources and system integration), workstream 6 (background monitoring and notifications) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-NOTIF-08-1** From closed and from running, a tap opens the named work on Android and Windows.
- **AC-NOTIF-08-2** A link to a locked profile shows nothing before the PIN.

## DOWN: downloads

### DOWN-01 Downloads continue in the background on Android

| Field | |
| --- | --- |
| Origin | V1.2 |
| Problem | A download stops when the viewer leaves Reflux. |
| Objective | A started download finishes without Reflux in front. |
| Status today | Missing |
| Evidence | `docs/product/OFFLINE.md` and DECISIONS.md rule out a foreground service; D-06 reverses that for this feature |
| Tests today | `OfflineTest`, `DownloadsUiTest` (foreground) |
| Tests missing | The system's limits, restarts, permission refused, network changes |
| Required behaviour | The system's user-started transfer job where it exists (Android 14 and later), a foreground service of the data-sync kind below it. A notification shows progress with Pause and Cancel. When the system stops it, the copy is paused with the reason and resumes where it was. |
| Platforms | Android phone and tablet; Fire OS and Android TV by the older route, after a check of what each allows |
| Depends on | [QA-01](#qa-01-a-populated-beta-3-library-as-a-fixture) |
| Security and privacy | The notification names no title for a profile with a PIN |
| Accessibility | The notification's actions are named |
| Performance | No wake lock outlives the transfer; battery use recorded for a 5 GB copy |
| Complexity | Large |
| Risk | Medium: the rules differ by system version, and data-sync services stop after six hours |
| Priority | P1: the gap people meet first with Smart Offline |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 7 (downloads and offline) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DOWN-01-1** A 5 GB copy finishes on both Android devices with the screen off, recorded as physical.
- **AC-DOWN-01-2** Losing the network and getting it back resumes without starting again.
- **AC-DOWN-01-3** A forced stop leaves a copy that resumes at the next start, not a broken file.

### DOWN-02 Downloading indicator in the navigation

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | The mark is the brightest shape in the sidebar, never moves, and says nothing when a copy has failed. |
| Objective | A calm sign of how far downloads are and whether one needs attention. |
| Status today | Implemented, needs refinement |
| Evidence | `DownloadBadge` in `RefluxApp.kt`, a 14 dp filled disc shown while any copy is active |
| Tests today | `DownloadsUiTest`, `RailEntryTest` |
| Tests missing | Progress, failure, its name for assistive technology |
| Required behaviour | A thin arc round the Downloads icon shows the combined progress; a small mark stays after a failure until Downloads is opened; nothing when idle. On phones it sits where Downloads is reached. |
| Platforms | All |
| Depends on | [UX-01](#ux-01-sidebar-that-collapses-as-one-movement), [UX-22](#ux-22-principles-as-a-check-not-a-poster) |
| Security and privacy | None |
| Accessibility | "Downloads, 40 percent, one did not finish" |
| Performance | Redraws at most twice a second and never lays out the sidebar |
| Complexity | Small |
| Risk | Low |
| Priority | P1: an explicit requirement, seen on every page |
| Decisions open | Form and colour of the failure mark, [D-25](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 7 (downloads and offline) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DOWN-02-1** A running, failed and idle state each render and are named.
- **AC-DOWN-02-2** With motion reduced the arc steps instead of moving.

### DOWN-03 Downloads page: grid first

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 ; requirement group C, 2026-12-13 |
| Problem | Kept films and episodes are one long list of thumbnails. |
| Objective | What is kept is browsed like a library; what is moving is managed like a queue. |
| Status today | Implemented, needs refinement |
| Evidence | `DownloadsScreen` has Downloading, Didn't finish and On this device, all as lines |
| Tests today | `DownloadsUiTest`, `OfflineUiTest` |
| Tests missing | The grid, its focus rules, a large collection |
| Required behaviour | A summary with space used and free. Downloading and Didn't finish stay lists, because each line has a state and two actions. On this device is a poster grid of films and shows with size, sort and a source filter. Each card shows watched or the place reached, and says when its source is away. |
| Platforms | All |
| Depends on | [LIB-07](#lib-07-combined-filters-clearing-and-persistence), [UX-19](#ux-19-empty-loading-and-error-states) |
| Security and privacy | Only copies the profile may see (PROF-03) |
| Accessibility | Each card says title, kind, size and whether the source is away |
| Performance | 500 kept works scroll as smoothly as Movies |
| Complexity | Medium |
| Risk | Medium: focus must follow a line that moves from one part to another |
| Priority | P1: an explicit requirement |
| Decisions open | Grid beside lists, [D-25](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 7 (downloads and offline) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DOWN-03-1** A remote reaches every control of the page; focus never jumps to the top when a copy completes.
- **AC-DOWN-03-2** With nothing downloaded the page says how to start and leads there.

### DOWN-04 Queue: pause, resume, cancel, retry, order

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 ; requirement group C, 2026-12-13 |
| Problem | Copies can be managed only one by one, in the order they were added. |
| Objective | The whole queue is under control from one place. |
| Status today | Partially implemented |
| Evidence | Pause, resume, cancel and retry per line exist; no "all" and no reordering |
| Tests today | `DownloadsUiTest.aRemoteReachesEveryDownloadControl...` |
| Tests missing | Actions on all, order, undo of a cancel |
| Required behaviour | Pause all, Resume all, Retry all failed. A waiting copy can be moved up, down or to the top. Cancelling a copy that has data asks or can be undone. Without a choice of the viewer, copies asked for by hand come before automatic ones, then earlier episodes before later ones, always in the same order. |
| Platforms | All |
| Depends on | [DOWN-03](#down-03-downloads-page-grid-first), [UX-06](#ux-06-wrong-pin-and-password-and-undo) |
| Security and privacy | None |
| Accessibility | Order can be changed without dragging |
| Performance | None |
| Complexity | Medium |
| Risk | Low |
| Priority | P2: single actions work today |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 7 (downloads and offline) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DOWN-04-1** Each action works on one copy and on all, by every input, and survives a restart.
- **AC-DOWN-04-2** A copy asked for by hand starts before waiting automatic ones, and a restart does not change the order.

### DOWN-05 Failed, completed, storage and destination

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | The place downloads go to cannot be chosen, and space is only a total. |
| Objective | Every state is clear, and so is where the space went. |
| Status today | Partially implemented |
| Evidence | Reasons come from `Problems.download`; the summary gives size and free space; the folder is fixed by the platform |
| Tests today | `OfflineTest`, `DownloadsUiTest` |
| Tests missing | Another folder or drive, its loss, space by source |
| Required behaviour | As today for states. Storage by film, show and source. On the desktop the folder can be changed, for new copies, with the choice to move the old ones. A missing drive shows its copies as away, never as deleted. On Android the folder stays the application's own. |
| Platforms | All; the folder choice on Windows and Linux |
| Depends on | [DOWN-03](#down-03-downloads-page-grid-first) |
| Security and privacy | The chosen folder is checked for writing; nothing outside Reflux's own files in it is ever removed |
| Accessibility | Sizes are read as words |
| Performance | Sizes come from the library, not from walking the disk |
| Complexity | Medium |
| Risk | Medium: moving files can be interrupted |
| Priority | P2: wanted on small system drives |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 7 (downloads and offline) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DOWN-05-1** A copy made on another drive plays; unplugging the drive marks it away and plugging it back restores it.
- **AC-DOWN-05-2** An interrupted move loses no copy.

### DOWN-06 Several versions and duplicates

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 ; requirement group C, 2026-12-13 |
| Problem | Two versions of one film are two unrelated lines, and why something was skipped is said once and lost. |
| Objective | One work, its kept versions under it, and no needless second copy. |
| Status today | Partially implemented |
| Evidence | Planning skips what is kept (`core/offline`); the page has no grouping A pinned version is not downloaded while another playable version is on the device (`core/offline/Offline.kt:255`); the code means it so. |
| Tests today | `OfflineTest` |
| Tests missing | Grouping, choosing which version to play offline, removing one |
| Required behaviour | One card says "2 versions". Its page lists each with quality and size, and each can be removed alone. Asking for a copy that exists says so and offers the other version. A pinned version can be downloaded although another is there, after saying so. |
| Platforms | All |
| Depends on | [DOWN-03](#down-03-downloads-page-grid-first) |
| Security and privacy | None |
| Accessibility | Versions are named by quality, not by file |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 7 (downloads and offline) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DOWN-06-1** Two kept versions show one card; removing one leaves the other playable.
- **AC-DOWN-06-2** Downloading a kept version again starts nothing and says why.
- **AC-DOWN-06-3** With one version kept and another pinned, asking for the download offers the pinned one.

### DOWN-07 Shows by season

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Thirty kept episodes are thirty lines. |
| Objective | A kept show opens to its seasons. |
| Status today | Missing |
| Evidence | Lines are grouped by state only |
| Tests today | None |
| Tests missing | Grouping, removing a season, a part-kept season |
| Required behaviour | The show's card opens its kept seasons, each with episodes, size and "Remove season". A season partly kept says how many of how many. |
| Platforms | All |
| Depends on | [DOWN-03](#down-03-downloads-page-grid-first) |
| Security and privacy | None |
| Accessibility | Seasons are headings |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1: the main case for a show library |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 7 (downloads and offline) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DOWN-07-1** Three seasons kept show one card, and removing a season frees the stated size.

### DOWN-08 Keep the next episodes ready

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group C) |
| Problem | Smart Downloads downloads nothing by itself; it only answers when it is asked. |
| Objective | A viewer who turns it on for a show always has the next episodes on the device. |
| Status today | Missing |
| Evidence | `Offline.suggest()` runs only from a press (`DownloadsScreen.kt:75`). The planner that picks a version and fits it into the storage exists and is tested. |
| Tests today | `OfflinePlannerTest` (the planner) |
| Tests missing | The rule with a set clock and a false network |
| Required behaviour | Off by default, turned on per show, with a number of episodes. When an episode is finished, the next missing one is planned by the existing planner. The page says what was added and why. Nothing is guessed from taste: the rule is the next unseen episode of a show the viewer chose. |
| Platforms | All; in the background where DOWN-01 allows it, otherwise while Reflux runs |
| Depends on | [DOWN-01](#down-01-downloads-continue-in-the-background-on-android), [DOWN-10](#down-10-rules-for-network-battery-and-space) |
| Security and privacy | The rule belongs to a profile and uses only that profile's accounts |
| Accessibility | The switch says the show's name and the number |
| Performance | Planning after an episode takes no page with it |
| Complexity | Large |
| Risk | Medium: data use on a metered network |
| Priority | P1: the name promises it |
| Decisions open | The defaults, [D-54](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 7 (downloads and offline) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DOWN-08-1** With three chosen and episode 2 finished, episodes 3 to 5 are there and 6 is not.
- **AC-DOWN-08-2** A show that was never switched on downloads nothing.
- **AC-DOWN-08-3** When the limit or the free space ends the rule, the page says which one.
- **AC-DOWN-08-4** An episode already on the device, in any version that plays, is not downloaded again.

### DOWN-09 What happens to finished copies

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group C) |
| Problem | Watched copies stay until somebody deletes them, and the page does not say which are watched. |
| Objective | The viewer decides once. |
| Status today | Missing |
| Evidence | No rule exists; the Downloads page shows no watched state |
| Tests today | None |
| Tests missing | A test over random watch states that a part-watched copy is never removed |
| Required behaviour | Keep (default), ask, or remove after watching. "Ask" offers the finished ones with their size. "Remove" acts on finished episodes only, waits until the next start or a day, and can be undone until then. An unwatched or part-watched copy is never removed by Reflux, whatever the space. |
| Platforms | All |
| Depends on | [DOWN-03](#down-03-downloads-page-grid-first), [UX-02](#ux-02-marking-as-watched) |
| Security and privacy | A copy other profiles still have unwatched is not removed |
| Accessibility | The offer is a page element, not a message that goes away |
| Performance | None |
| Complexity | Medium |
| Risk | High: a wrong rule deletes what somebody wanted |
| Priority | P1 |
| Decisions open | The defaults, [D-54](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 7 (downloads and offline) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DOWN-09-1** With the default nothing is ever removed.
- **AC-DOWN-09-2** A thousand random watch states lead to no removal of an unfinished copy.
- **AC-DOWN-09-3** A copy that another profile has not finished stays.

### DOWN-10 Rules for network, battery and space

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group C) |
| Problem | There is no rule for mobile data, battery or how much space downloads may take. |
| Objective | Automatic downloads never cost a viewer money, battery or space they did not agree to. |
| Status today | Missing |
| Evidence | A reserve of free space exists; no metered, charging or battery rule was found in any module |
| Tests today | `OfflinePlannerTest` (the reserve) |
| Tests missing | Each condition with a false device state |
| Required behaviour | Automatic downloads wait for an unmetered network and a battery that is not low, and stay within a limit the viewer can set. A download asked for by hand on mobile data asks once. What waits says for what. Interrupted downloads are tried again when the network returns and then at growing intervals, with an end and a stated reason. |
| Platforms | Android for network and battery; the limit everywhere |
| Depends on | [DOWN-01](#down-01-downloads-continue-in-the-background-on-android) |
| Security and privacy | None of its own |
| Accessibility | The reason for waiting is text |
| Performance | No polling: the system's own conditions are used |
| Complexity | Medium |
| Risk | Medium: the rules differ between versions of Android and on Fire OS |
| Priority | P1: DOWN-08 must not exist without it |
| Decisions open | The defaults, [D-54](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 7 (downloads and offline) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DOWN-10-1** On a metered network an automatic download waits and says so, and starts when Wi-Fi returns.
- **AC-DOWN-10-2** Automatic downloads stop at the limit; one made by hand may pass it after a warning.
- **AC-DOWN-10-3** A permanent error is never tried again, a temporary one at most the stated number of times.

### DOWN-11 Is the copy still the right one?

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group C) |
| Problem | If the file at the source is replaced by a better or corrected one, nobody is told. |
| Objective | The viewer learns that a better copy exists and decides. |
| Status today | Missing |
| Evidence | A download's origin is kept without its size or time, so a change cannot be seen |
| Tests today | None |
| Tests missing | A changed origin; a better version that does not play better here |
| Required behaviour | The origin's size and time are kept with the copy. When they change, or another version would clearly play better on this device, the copy says "A newer version is available". Downloading it keeps the old copy until the new one is complete. Nothing is replaced by itself. |
| Platforms | All |
| Depends on | [DOWN-03](#down-03-downloads-page-grid-first), [UPD-09](#upd-09-recovery-backup-before-the-library-changes) |
| Security and privacy | None of its own |
| Accessibility | The note is text with an action |
| Performance | Compared during the normal scan; no extra request |
| Complexity | Medium |
| Risk | Medium: another change of the library's format; false alarms |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 7 (downloads and offline) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DOWN-11-1** A changed origin marks the copy, an unchanged one never does.
- **AC-DOWN-11-2** A larger file that plays no better on this device does not mark it.
- **AC-DOWN-11-3** Breaking off the new download leaves the old copy playable.

### DOWN-12 Offline that explains itself

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group C) |
| Problem | Away from the server it is not clear what can be watched, and nobody has checked a start without any network. |
| Objective | Without a network Reflux shows first what plays. |
| Status today | Partially implemented |
| Evidence | A copy is one more version of its work, plays when the source is away, shares the progress and tells the server later (`OfflineTest`). A start with no network at all has no test. |
| Tests today | `OfflineTest`, `OfflineWindowTest`, `OfflineOnDeviceTest` |
| Tests missing | A cold start without a network on each platform; what Home shows then |
| Required behaviour | A filter "On this device" for Films and Shows; a show says how many episodes are kept. When every source is away Home begins with what is on the device and one line says why. Play says when it uses the copy because the source is away. Watched state made offline reaches the server once, after the return. |
| Platforms | All |
| Depends on | [LIB-07](#lib-07-combined-filters-clearing-and-persistence), [DOWN-03](#down-03-downloads-page-grid-first), [PERF-05](#perf-05-a-start-that-shows-the-library-first) |
| Security and privacy | None of its own |
| Accessibility | The state is text |
| Performance | The start without a network is not slower than with one |
| Complexity | Medium |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 7 (downloads and offline) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-DOWN-12-1** A cold start without a network shows Home from the library and plays a kept film, recorded for each platform with its kind of environment.
- **AC-DOWN-12-2** "On this device" lists exactly the works with a finished copy.
- **AC-DOWN-12-3** Progress made offline arrives at the server once and does not overwrite a newer one.

### DOWN-13 Share, export and manage several downloads

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-25, for Beta 5. Numbered DOWN-10 until 2026-12-27, by mistake: that number is [another feature's](#down-10-rules-for-network-battery-and-space) |
| Problem | A copy can be watched in Reflux and nowhere else, and copies are looked after one at a time. |
| Objective | A copy can be given to another application or kept elsewhere, and many can be handled together. |
| Status today | Implemented, needs refinement. Released with Beta 5 on 2026-12-26. What is shown for each criterion is in [BETA-5.md](../roadmap/releases/BETA-5.md#the-feature-what-is-shown) |
| Evidence | `library/transfer/Exporter`, `DownloadsScreen`, `DesktopTransfer`, `AndroidTransfer`, `CopyProvider` |
| Tests today | `ExporterTest`, `DownloadTransferUiTest`, `FileManagerTest`; `TransferOnDeviceTest` on a phone and a tablet (physical) and the phone emulator |
| Tests missing | Sharing to an everyday application, a removable drive, a large export with the screen off, the file manager's window looked at |
| Required behaviour | Copies stay in Reflux's own storage; nothing is moved. For one copy: Play, Share (a content address with a permission that ends), Export (to a place chosen in Android's file picker). Several films and episodes are chosen together and shared, exported or deleted at once, with progress and a result for each file. A name that is taken is never overwritten silently. An export can be cancelled and tried again, and says so before it starts when the space is too small. On Windows and Linux: show in the file manager, export to a folder. |
| Platforms | Phone, tablet, Windows, Linux; television and Fire TV where the system has a picker |
| Depends on | [DOWN-03](#down-03-downloads-page-grid-first), [DOWN-05](#down-05-failed-completed-storage-and-destination) |
| Security and privacy | Another application gets only the files chosen, to read, for as long as Android grants it. No path inside Reflux is shown. Copies of another profile are not offered |
| Accessibility | Choosing several works with TalkBack, the keyboard and a remote; the number chosen and each result are read out |
| Performance | Files are copied in pieces, never held in memory whole |
| Complexity | Large |
| Risk | Medium: a full or removed drive, a file system with a limit of 4 GB, applications that refuse what is shared |
| Priority | P1 |
| Plan | Beta 5, workstreams 6 and 7 ([BETA-5.md](../roadmap/releases/BETA-5.md)) |
| Scope disposition | Beta 5; not in Beta 4 |

The criteria below share their numbers with the earlier record of network, battery and space that follows; name the title with the number.

Accepted when:

- **AC-DOWN-13-1** Sharing one copy opens it in another application, which can read it and cannot change it, and cannot read any other copy.
- **AC-DOWN-13-2** An exported file has the same SHA-256 as the copy, on Android, Windows and Linux.
- **AC-DOWN-13-3** Films and episodes can be chosen together by touch, mouse, keyboard and remote, with the number and the whole size shown.
- **AC-DOWN-13-4** Twenty copies are exported in one go, with progress for the whole and a result for each.
- **AC-DOWN-13-5** One file that fails does not stop the others; it is named with its reason and can be tried again alone.
- **AC-DOWN-13-6** A name that is taken gets a new name or is asked about. A test over existing names finds none overwritten.
- **AC-DOWN-13-7** Cancel stops within two seconds and leaves no partly written file under its final name.
- **AC-DOWN-13-8** Too little space is said before the start; space that runs out during it leaves the copies in Reflux whole.
- **AC-DOWN-13-9** A 5 GB export raises Reflux's memory by less than 64 MB.
- **AC-DOWN-13-10** Deleting several asks once, with number and size, and touches neither the sources nor what was watched.
- **AC-DOWN-13-11** Android: an export goes on with Reflux out of sight, physical.
- **AC-DOWN-13-12** Windows and Linux: a copy is shown selected in the file manager.

## PROF: profiles and household

### PROF-01 Guest mode

| Field | |
| --- | --- |
| Origin | V1.5 |
| Problem | A visitor uses someone's profile and leaves marks in it. |
| Objective | Someone can watch without leaving a trace or seeing private things. |
| Status today | Missing |
| Evidence | Removed from 1.0 on 2026-11-11; brought back by D-06; no code |
| Tests today | None |
| Tests missing | Everything, above all what is left behind |
| Required behaviour | Offered only when turned on. A guest starts empty, sees the sources marked for guests, cannot open settings, sources or other profiles, and sends nothing to a server or Trakt. Leaving, or the next start after a crash, erases it. |
| Platforms | All |
| Depends on | [PROF-02](#prof-02-sources-per-profile), [PROF-09](#prof-09-isolation-between-profiles-proven) |
| Security and privacy | A guest must not reach any token of another profile; server sources play through an account the household chose for guests, or not at all |
| Accessibility | As any profile |
| Performance | None |
| Complexity | Medium |
| Risk | Medium: a server account is always somebody's |
| Priority | P2: households with visitors |
| Decisions open | Rules for server sources, [D-35](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 8 (profiles and household) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PROF-01-1** After a guest leaves, no row in any table refers to them, checked by the isolation scan.
- **AC-PROF-01-2** Ending the process during a guest session leaves nothing at the next start.
- **AC-PROF-01-3** No request leaves for Trakt or for a server's watch state during a guest session.

### PROF-02 Sources per profile

| Field | |
| --- | --- |
| Origin | V1.5 |
| Problem | Every source is offered to everybody. |
| Objective | A profile shows only the sources meant for it. |
| Status today | Partially implemented |
| Evidence | Server connections belong to a profile; folders and shares are shared; inclusion in Movies and Shows is one setting for all |
| Tests today | `ProfileIsolationTest`, `SourceSectionsTest` |
| Tests missing | Hiding a shared source everywhere: grids, search, Home, collections, resume, downloads |
| Required behaviour | Each shared source can be hidden from a profile, by a profile that may manage it. Hidden means absent everywhere, search and suggestions included. |
| Platforms | All |
| Depends on | [LIB-01](#lib-01-multi-library-membership) |
| Security and privacy | A view choice inside one device's library, not protection of the files: a person with the device can still reach them, and Settings says so |
| Accessibility | None new |
| Performance | One more condition in the reads, measured on the large fixture |
| Complexity | Large |
| Risk | High: one forgotten read reveals the source |
| Priority | P1: guest mode and shared devices need it |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 8 (profiles and household) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PROF-02-1** With a source hidden, none of its works appears in any list, count, search, suggestion, notification or continue row of that profile.
- **AC-PROF-02-2** A test fails when a new query reads works without the condition.

### PROF-03 Downloads per profile

| Field | |
| --- | --- |
| Origin | V1.5 |
| Problem | Copies from shared sources are visible to every profile. |
| Objective | A copy is shown to the profiles that may see its source, and to its owner. |
| Status today | Partially implemented |
| Evidence | `visibleDownloads` hides copies made through another profile's account and shows those with no profile |
| Tests today | `OfflineTest`, `ProfileIsolationTest` |
| Tests missing | Copies of a hidden source; who may delete |
| Required behaviour | Visibility follows PROF-02. A copy can be marked private to its profile. One file on disk serves every profile that keeps it and goes when the last lets go. |
| Platforms | All |
| Depends on | [PROF-02](#prof-02-sources-per-profile), [DOWN-03](#down-03-downloads-page-grid-first) |
| Security and privacy | As PROF-02; the file on disk is not encrypted, and Settings says so |
| Accessibility | None new |
| Performance | None |
| Complexity | Medium |
| Risk | Medium: deletion with two keepers |
| Priority | P1: with PROF-02 |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 8 (profiles and household) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PROF-03-1** A private copy is absent from another profile's Downloads, Home and player.
- **AC-PROF-03-2** One profile's removal keeps the file while another keeps it.

### PROF-04 Playback preferences per profile

| Field | |
| --- | --- |
| Origin | V1.5 |
| Problem | One person wants Japanese sound with English subtitles, another neither. |
| Objective | Languages and habits belong to the person. |
| Status today | Partially implemented |
| Evidence | Subtitle appearance and several playback switches are per profile; the first audio and subtitle language come from the system's locale; a subtitle choice is remembered per work |
| Tests today | `SubtitleStyleTest`, `TrackSelectorTest`, `SubtitleMemoryTest` |
| Tests missing | The languages, their order, forced subtitles |
| Required behaviour | Preferred audio languages in order, preferred subtitle languages, when subtitles show (never, when the sound is foreign, always). The first start keeps today's behaviour. |
| Platforms | All |
| Depends on | [PERS-06](#pers-06-settings-structure-and-search) |
| Security and privacy | Cleared with the profile |
| Accessibility | Includes a preference for described audio and captions for the hard of hearing where the file has them |
| Performance | None |
| Complexity | Medium |
| Risk | Low |
| Priority | P1: daily use |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 8 (profiles and household) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PROF-04-1** Two profiles with different languages start the same episode with different tracks on both engines.
- **AC-PROF-04-2** A profile that set nothing behaves as Beta 3 did.

### PROF-05 Interface preferences per profile

| Field | |
| --- | --- |
| Origin | V1.5 |
| Problem | Interface size and motion suit one person and not the next. |
| Objective | What is about the person follows the person; what is about the screen stays with the device. |
| Status today | Partially implemented |
| Evidence | The inventory in [HOUSEHOLD-AND-PERSONALISATION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/HOUSEHOLD-AND-PERSONALISATION-RESEARCH.md), section 1 |
| Tests today | `ProfileIsolationTest` |
| Tests missing | Moving a device setting to a profile without losing it |
| Required behaviour | Contrast, motion, spoilers and presentation follow the profile. Window, output, engine and keyboard stay with the device. A moved setting starts with the device's value for every existing profile. |
| Platforms | All |
| Depends on | [PERS-06](#pers-06-settings-structure-and-search) |
| Security and privacy | None |
| Accessibility | The screen before a profile is chosen uses the device's values, so it is never unreadable |
| Performance | A switch does not restart Reflux |
| Complexity | Medium |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 8 (profiles and household) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PROF-05-1** Switching profiles changes these at once and nothing else.
- **AC-PROF-05-2** An upgrade from Beta 3 changes no visible setting.

### PROF-06 Better profile switching

| Field | |
| --- | --- |
| Origin | V1.5 |
| Problem | Changing profile takes a walk through the profile page. |
| Objective | Two actions from anywhere, without a wrong screen in between. |
| Status today | Implemented, needs refinement |
| Evidence | The profile chooser and its switch exist; playback stops on a switch |
| Tests today | `ProfilesUiTest`, `ProfileBoundaryTest` |
| Tests missing | A quick switcher; order by use; switching while something plays |
| Required behaviour | A short list opens from the profile button, last used first. A profile with a PIN asks for it there. Going back returns to the same page of the new profile if it may see it. |
| Platforms | All |
| Depends on | [PROF-02](#prof-02-sources-per-profile) |
| Security and privacy | Nothing of the old profile is visible during the change, artwork included |
| Accessibility | Focus starts on the current profile |
| Performance | Under one second to a usable Home on every target device, measured |
| Complexity | Small |
| Risk | Low |
| Priority | P1: the household feature used most |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 8 (profiles and household) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PROF-06-1** From any page a switch takes two actions with each input.
- **AC-PROF-06-2** No frame after the switch shows the former profile's works.

### PROF-07 PIN and privacy

| Field | |
| --- | --- |
| Origin | V1.5 |
| Problem | A profile stays open for whoever picks the device up next. |
| Objective | A PIN that locks when it should and says what it protects. |
| Status today | Implemented, needs refinement |
| Evidence | `core/profile/PinPolicy.kt` backs off after wrong tries; a verifier, never the PIN, is stored; no lock when idle |
| Tests today | `ProfileRulesTest`, `ProfileSecurityTest`, `ProfileIsolationTest` |
| Tests missing | Locking after a time or on leaving; privacy in recents and panels |
| Required behaviour | Lock after a chosen idle time, on leaving Reflux and when the computer locks. Hide content in the system's recent applications for a profile with a PIN. A plain sentence states what a PIN does not protect: files, the device's own storage, a determined person. |
| Platforms | All |
| Depends on | [PERS-06](#pers-06-settings-structure-and-search), [UX-06](#ux-06-wrong-pin-and-password-and-undo) |
| Security and privacy | The back-off survives a restart; playback is not cut by an idle lock |
| Accessibility | A wrong PIN is said in words, not only by colour and movement |
| Performance | None |
| Complexity | Medium |
| Risk | Medium: a lock that interrupts a film would be turned off |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 8 (profiles and household) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PROF-07-1** After the idle time the PIN is asked, and never while something plays.
- **AC-PROF-07-2** The recent-applications picture shows no content of a locked profile.
- **AC-PROF-07-3** Back-off continues after a restart.

### PROF-08 Parental controls research

| Field | |
| --- | --- |
| Origin | V1.5 |
| Problem | Families ask for age limits; ratings are free text in many systems. |
| Objective | Know what can be promised honestly, and decide. |
| Status today | Research required |
| Evidence | `contentRating` is stored as text without normalisation; research in section 8 of [HOUSEHOLD-AND-PERSONALISATION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/HOUSEHOLD-AND-PERSONALISATION-RESEARCH.md) |
| Tests today | None |
| Tests missing | Rating coverage in real libraries |
| Required behaviour | The approved scope is the research, which is done. Its recommendation: a rating ceiling per profile, unrated works hidden unless allowed, limits changed only behind a manager's PIN, and the words "helps to hide", never "protects". |
| Platforms | All, if built |
| Depends on | [PROF-02](#prof-02-sources-per-profile), [PROF-07](#prof-07-pin-and-privacy) |
| Security and privacy | Not a security boundary; the wording must say so |
| Accessibility | None until built |
| Performance | One more condition in the reads |
| Complexity | Large |
| Risk | High: a missing or wrong rating reads as a broken promise |
| Priority | P2: a decision is needed before design |
| Decisions open | [D-35](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Pending developer decision. Phase 4 (Downloads and profiles), workstream 8 (profiles and household) |
| Scope disposition | Research in 1.0 and done; building waits for D-35 |

Accepted when:

- **AC-PROF-08-1** The share of works with a usable rating is measured on at least two real libraries.
- **AC-PROF-08-2** The developer's decision is recorded: build the ceiling, or not in 1.0.

### PROF-09 Isolation between profiles, proven

| Field | |
| --- | --- |
| Origin | V1.5; developer requirement 2026-12-13 |
| Problem | Each new feature is a new way to show one person's viewing to another. |
| Objective | Isolation is a test that fails, not a habit. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#prof-09)) |
| Evidence | `ProfileIsolationTest` scans the SQL for the profile binding; not every new table will fall under it by itself |
| Tests today | `ProfileIsolationTest` |
| Tests missing | Notifications, exports, links, the support report, the new tables |
| Required behaviour | Every table says whether it is the profile's, the device's or the library's, and a test refuses one that says nothing. A two-profile walk covers every surface of this programme. |
| Platforms | All |
| Depends on | [QA-01](#qa-01-a-populated-beta-3-library-as-a-fixture) |
| Security and privacy | The requirement itself |
| Accessibility | None |
| Performance | None |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: written before the features that need it |
| Decisions open | None |
| Plan | Approved. Phase 0 (Foundations), workstream 8 (profiles and household) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PROF-09-1** Adding a table without its class fails the build.
- **AC-PROF-09-2** The two-profile walk finds nothing of the other profile on any surface, recorded per platform.

### PROF-10 Shared devices

| Field | |
| --- | --- |
| Origin | V1.5 |
| Problem | A living-room device greets everybody as the last person. |
| Objective | Sensible behaviour for a device several people use. |
| Status today | Partially implemented |
| Evidence | "Who's watching" at start exists; resume and Watch Next follow the active profile |
| Tests today | `ProfilesUiTest` |
| Tests missing | Asking again after a pause; the device's defaults for new profiles |
| Required behaviour | Ask who is watching at start, after a chosen time away, or never. Only a profile marked to manage the device can add sources, change device settings or remove profiles; by default every profile can, as today. |
| Platforms | All; most useful on televisions |
| Depends on | [PROF-06](#prof-06-better-profile-switching), [PROF-07](#prof-07-pin-and-privacy) |
| Security and privacy | The manager role needs a PIN to mean anything, and Settings says so |
| Accessibility | None new |
| Performance | None |
| Complexity | Medium |
| Risk | Medium: a forgotten manager PIN must have a way out that does not undo the protection |
| Priority | P2 |
| Decisions open | [D-35](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 8 (profiles and household) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PROF-10-1** A profile without the role cannot open device settings by any route, links included.
- **AC-PROF-10-2** The way back from a forgotten PIN is written, tested and keeps the library.

## PERS: personalisation and settings

### PERS-01 Library presentation

| Field | |
| --- | --- |
| Origin | V1.4 |
| Problem | One density and one caption for every library and screen. |
| Objective | A few choices that change how the library reads, not a theme editor. |
| Status today | Missing |
| Evidence | Interface size exists; grid density and captions are fixed |
| Tests today | None |
| Tests missing | Every choice at every width |
| Required behaviour | Poster size (small, medium, large), poster or wide cards, captions (title and year, title, none on hover devices), open on Home or another page. Per profile. Themes stay out of scope. |
| Platforms | All |
| Depends on | [LIB-07](#lib-07-combined-filters-clearing-and-persistence), [PERS-06](#pers-06-settings-structure-and-search) |
| Security and privacy | None |
| Accessibility | Without captions the name is still announced; touch targets keep their minimum |
| Performance | Small posters must scroll as smoothly as today |
| Complexity | Medium |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 9 (settings and personalisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PERS-01-1** Each choice holds at the six tested widths without overlap or a clipped ring.
- **AC-PERS-01-2** The default looks exactly like today.

### PERS-02 Artwork preferences

| Field | |
| --- | --- |
| Origin | V1.4 |
| Problem | The provider's poster is sometimes wrong, in another language or not to taste. |
| Objective | The viewer decides which artwork a work shows, and which source wins. |
| Status today | Partially implemented |
| Evidence | Artwork comes by field precedence, whose first place is reserved for the viewer's choice with no picker yet (METADATA.md); Identify replaces the whole match |
| Tests today | Metadata tests |
| Tests missing | A choice per work, its survival after a refresh |
| Required behaviour | "Choose artwork" on a work lists what its sources and provider offer. Preferences for the server's or the provider's artwork, for its language, and for backdrops on or off. The choice survives refreshes. No upload of a file in 1.0 unless it costs little. |
| Platforms | All |
| Depends on | [LIB-11](#lib-11-truthful-library-facts) |
| Security and privacy | Images only from hosts the metadata already uses; size limits apply |
| Accessibility | Choices are numbered and named by source |
| Performance | Candidates load only when the list opens |
| Complexity | Medium |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 4 (Downloads and profiles), workstream 9 (settings and personalisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PERS-02-1** A chosen poster survives a metadata refresh and a restart, and can be reset.

### PERS-03 Keyboard shortcuts of one's own

| Field | |
| --- | --- |
| Origin | V1.4 |
| Problem | Fixed shortcuts collide with habits and keyboards. |
| Objective | The shortcuts people use can be changed safely. |
| Status today | Missing |
| Evidence | `core/input/InputMapping.kt` holds one fixed map; the list is shown in Settings |
| Tests today | `DesktopKeysTest`, input mapping tests |
| Tests missing | Conflicts, reserved keys, reset, layouts |
| Required behaviour | Change, add or clear a key for each player and navigation command. A key in use says by what. Arrows, Enter, Escape and Back cannot be taken away. Reset one or all. Hints follow. Kept per device. Controllers are not part of it (F-005). |
| Platforms | Windows, Linux; Android with a keyboard if it costs little |
| Depends on | [PERS-06](#pers-06-settings-structure-and-search), [WIN-01](#win-01-arrow-keys-that-stop-seeking-during-playback) |
| Security and privacy | None |
| Accessibility | Capturing a key can be left with the keyboard alone |
| Performance | None |
| Complexity | Medium |
| Risk | Medium: a capture that swallows Tab or Escape traps the person |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 7 (New sources and system integration), workstream 9 (settings and personalisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PERS-03-1** A changed key works at once and after a restart, and its hint changes.
- **AC-PERS-03-2** No change can leave the application without a way to move, choose and go back.

### PERS-04 Advanced playback preferences

| Field | |
| --- | --- |
| Origin | V1.4 |
| Problem | People who know their files want a say; others should not see it. |
| Objective | A short Advanced list with safe defaults. |
| Status today | Partially implemented |
| Evidence | Decoding and output switches exist; the gaps are listed in section 11 of [HOUSEHOLD-AND-PERSONALISATION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/HOUSEHOLD-AND-PERSONALISATION-RESEARCH.md) |
| Tests today | Settings interface tests |
| Tests missing | Seek steps, resume rewind, hardware decoding choice, passthrough choices |
| Required behaviour | Which version is preferred by rule, seek step, rewind on resume, when a title counts as watched, next-episode countdown, skipping of intros and credits (ask or automatic), hardware decoding automatic or off, passthrough and HDR when built. Each has a default and one sentence. No free text to the engine. |
| Platforms | All, where each applies |
| Depends on | [PERS-06](#pers-06-settings-structure-and-search), [PLAY-14](#play-14-truthful-capability-reporting) |
| Security and privacy | No engine option is taken as text |
| Accessibility | Ordinary rows |
| Performance | None |
| Complexity | Medium |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 6 (Playback depth), workstream 9 (settings and personalisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PERS-04-1** Each preference changes the behaviour it names, on both engines where it applies.
- **AC-PERS-04-2** A choice a platform cannot honour is not shown there.

### PERS-05 How the application behaves

| Field | |
| --- | --- |
| Origin | V1.4 |
| Problem | Small behaviours are fixed: where it opens, what closing does. |
| Objective | The few that people ask for. |
| Status today | Partially implemented |
| Evidence | Window state is remembered; nothing starts with the system |
| Tests today | `WindowSizeTest` |
| Tests missing | Each option |
| Required behaviour | Page to open with, which actions ask first, resume the window's place, what the player does at the end, refresh on start. Starting with the system and closing to the tray are offered only if D-28 chooses a tray. |
| Platforms | All, where each applies |
| Depends on | [PERS-06](#pers-06-settings-structure-and-search) |
| Security and privacy | Nothing is added to the system's start without being asked for |
| Accessibility | Ordinary rows |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P3 |
| Decisions open | [D-28](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 7 (New sources and system integration), workstream 9 (settings and personalisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PERS-05-1** Every option is kept, reversible, and leaves nothing behind when turned off.

### PERS-06 Settings: structure and search

| Field | |
| --- | --- |
| Origin | V1.4; developer requirement 2026-12-13 |
| Problem | This programme adds some forty settings to a list that is already long. |
| Objective | A person finds a setting without knowing where it lives, and sees whose it is. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#pers-06)) |
| Evidence | The inventory and the proposed structure in section 12 of [HOUSEHOLD-AND-PERSONALISATION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/HOUSEHOLD-AND-PERSONALISATION-RESEARCH.md) |
| Tests today | Settings interface tests |
| Tests missing | Search, the profile or device label, the Advanced parts |
| Required behaviour | Groups by what the person wants to do. "This profile" and "This device" are said. Advanced parts are closed. A search finds a setting by its name and everyday words. |
| Platforms | All |
| Depends on | [UX-22](#ux-22-principles-as-a-check-not-a-poster) |
| Security and privacy | A locked or guest profile sees only its own |
| Accessibility | Headings, one focus path, search announces its count |
| Performance | Opens as fast as today |
| Complexity | Medium |
| Risk | Medium: people know where things are now |
| Priority | P0: every later setting needs its place |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 9 (settings and personalisation) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PERS-06-1** Every existing setting is found in the new structure, checked against the inventory.
- **AC-PERS-06-2** A search for a setting's name returns it first.
- **AC-PERS-06-3** A remote reaches every row.

## UPD: updates

### UPD-01 Release information the application can trust

| Field | |
| --- | --- |
| Origin | V1.3; developer requirement 2026-12-13 |
| Problem | The application has no way to know which versions exist. |
| Objective | One signed file, made from the published release records, with no new server. |
| Status today | Missing |
| Evidence | `release/published/*.json` and the website build already hold most of it; [UPDATE-ARCHITECTURE-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/UPDATE-ARCHITECTURE-RESEARCH.md) |
| Tests today | Release tool tests; website release-data tests |
| Tests missing | The file, its signature, refusal of a changed or older one |
| Required behaviour | A static `releases.json` on the website with versions, channels, notes, files, sizes and SHA-256, and a detached signature from a key kept offline. An invalid or older file is ignored. |
| Platforms | Desktop reads it; stores do not need it |
| Depends on | Nothing |
| Security and privacy | A taken-over website or account cannot name another file; losing the key must not end updates, so a second key is built in |
| Accessibility | None |
| Performance | A few kilobytes |
| Complexity | Medium |
| Risk | Medium: custody of the key |
| Priority | P1: everything else in updates reads it |
| Decisions open | Key custody and the place of urgency, [D-37](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 8 (Updates and distribution), workstream 10 (updates and distribution) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UPD-01-1** A changed, unsigned, wrongly signed or older file gives no notice and no download, one test each.
- **AC-UPD-01-2** The website build fails if the file names a version without a published record.

### UPD-02 Check and notice

| Field | |
| --- | --- |
| Origin | V1.3 (desktop update notifications) |
| Problem | A desktop user learns of a new version only by visiting the website. |
| Objective | A quiet notice, only for people who asked for it. |
| Status today | Implemented; checks are on since Beta 6 |
| Evidence | `UpdateController`; [UPDATES.md](../release/UPDATES.md) |
| Tests today | `UpdateControllerTest`, `UpdateCheckerTest`, `UpdatesUiTest` |
| Tests missing | The published feed, once it is signed |
| Required behaviour | Changed on 2027-01-02: when Reflux starts, once a day while it runs, and on "Check for updates"; a switch turns the first two off. The request carries no version, platform or identifier. A short notice says the version and leads to Settings, where it stays offered. Nothing is downloaded until it is asked for. |
| Platforms | Windows, Linux |
| Depends on | [UPD-01](#upd-01-release-information-the-application-can-trust), [PERS-06](#pers-06-settings-structure-and-search) |
| Security and privacy | PRIVACY.md, the website and the settings text say the same before it ships |
| Accessibility | The notice is announced once and reachable by every input |
| Performance | Never delays the start |
| Complexity | Medium |
| Risk | Low |
| Priority | P1: the committed item of V1.3 |
| Decisions open | None: [decided on 2027-01-02](../decisions/DECISIONS.md#desktop-updates-from-inside-reflux) |
| Plan | Approved. Phase 8 (Updates and distribution), workstream 10 (updates and distribution) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UPD-02-1** With it off, no request leaves by itself, shown by a recorded run.
- **AC-UPD-02-2** `0.9.0-beta.3 < 1.0.0-rc.1 < 1.0.0 < 1.0.1 < 1.1.0-beta.1` orders correctly and no lower version is ever offered.

### UPD-03 Updating on Windows

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Updating means finding, downloading and running an installer by hand. |
| Objective | One choice: Reflux fetches and checks the installer, closes, hands over and comes back. |
| Status today | Implemented in Beta 6 |
| Evidence | [How an update is put in place](../release/UPDATES.md#how-an-update-is-put-in-place) |
| Tests today | `UpdateDownloadsTest`, `PortableUpdateTest`; the whole way and its failures in a Windows VM |
| Tests missing | An update from a published build with the real feed |
| Required behaviour | The file is downloaded, its size and SHA-256 compared with the signed information, and Setup is started where the person sees it. Reflux starts again afterwards. The zip replaces its own files (since Beta 6). Windows' own warnings for an unsigned file are explained, never avoided. |
| Platforms | Windows |
| Depends on | [UPD-01](#upd-01-release-information-the-application-can-trust), [UPD-02](#upd-02-check-and-notice), [UPD-09](#upd-09-recovery-backup-before-the-library-changes), [SEC-03](#sec-03-integrity-of-updates) |
| Security and privacy | Only the file named by the signed information is run, and nothing is done to quiet SmartScreen |
| Accessibility | Progress and result in words |
| Performance | The download can resume |
| Complexity | Large |
| Risk | High: closing one program to start another can fail half-way |
| Priority | P2: the notice with a link already serves people |
| Decisions open | None: built in Beta 6 ([2027-01-02](../decisions/DECISIONS.md#desktop-updates-from-inside-reflux)) |
| Plan | Approved. Phase 8 (Updates and distribution), workstream 10 (updates and distribution) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UPD-03-1** In a Windows VM an installed N becomes N+1 with library, sources, profiles and watch state intact.
- **AC-UPD-03-2** A failed or cancelled Setup leaves N running and says so.
- **AC-UPD-03-3** A file with one byte changed is deleted and never run.

### UPD-04 Updating on Linux

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Four formats, no repository, and a package manager that owns the files. |
| Objective | The right advice for the way Reflux was installed. |
| Status today | Implemented: advice for packages (Beta 4); Reflux Setup and the archive update from inside Reflux (Beta 6) |
| Evidence | A packaged copy carries `lib/installed-by-package`; no apt, dnf or AUR repository exists |
| Tests today | Package lifecycle runs in containers; `eachLinuxFormatShowsItsOwnFileAndCommand`; Setup and the archive in an Ubuntu VM |
| Tests missing | The advice in a real package |
| Required behaviour | What Reflux Setup or a person put there, Reflux replaces when asked. For a package the notice names the new version, the file for this format and the command. Reflux never runs a package manager and never changes files it does not own. Repositories are a separate decision of Part 9 and later. |
| Platforms | Linux |
| Depends on | [UPD-02](#upd-02-check-and-notice) |
| Security and privacy | No elevation is ever asked for |
| Accessibility | The command can be copied |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1: with UPD-02 |
| Decisions open | None |
| Plan | Approved. Phase 8 (Updates and distribution), workstream 10 (updates and distribution) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UPD-04-1** Each of the four formats shows its own file and command, checked in containers.

### UPD-05 Updating through Google Play

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | The store updates Reflux; the person may not know that or what changed. |
| Objective | Store updates stay the only route, said plainly. |
| Status today | Implemented, needs refinement |
| Evidence | The store build is updated by Google Play; no other route exists |
| Tests today | None in the application |
| Tests missing | The upgrade from the published Beta 3 |
| Required behaviour | About says "Updated through Google Play" and shows what changed after an update. Play's in-application update library is not used: it is proprietary, in a GPL application. |
| Platforms | Android phone, tablet, Android TV, Google TV |
| Depends on | [UPD-10](#upd-10-what-changed) |
| Security and privacy | No APK is ever downloaded |
| Accessibility | Text |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P2 |
| Decisions open | Confirm not using the library, [D-37](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 8 (Updates and distribution), workstream 10 (updates and distribution) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UPD-05-1** The Beta 3 build from the store upgrades to the candidate with everything kept, on a physical phone or tablet.

### UPD-06 Updating through the Amazon Appstore

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | As UPD-05 on Fire TV, where review can take days. |
| Objective | The same honesty, with the delay written into the release plan. |
| Status today | Implemented, needs refinement |
| Evidence | The store build is updated by the Appstore |
| Tests today | None in the application |
| Tests missing | The upgrade on the Fire TV Stick |
| Required behaviour | As UPD-05 with Amazon's name. |
| Platforms | Fire TV |
| Depends on | [UPD-10](#upd-10-what-changed) |
| Security and privacy | As UPD-05 |
| Accessibility | As UPD-05 |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 8 (Updates and distribution), workstream 10 (updates and distribution) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UPD-06-1** The published Beta 3 upgrades to the candidate on the Fire TV Stick with everything kept.

### UPD-07 Release channels

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A tester and a careful user need different answers to "is there something newer?". |
| Objective | Stable by default; candidates and betas for those who ask. |
| Status today | Partially implemented |
| Evidence | Release records carry a channel; VERSIONING.md orders the versions; stores have their own tracks |
| Tests today | Release tool tests |
| Tests missing | The choice in the application and its rules |
| Required behaviour | Stable, release candidate, beta. A pre-release build starts on its own channel, so testers are not stranded, and reaches stable by version order. Reflux never offers an older version. |
| Platforms | Windows, Linux |
| Depends on | [UPD-01](#upd-01-release-information-the-application-can-trust), [UPD-02](#upd-02-check-and-notice) |
| Security and privacy | None |
| Accessibility | Each channel has one sentence |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1: the current testers are on a beta |
| Decisions open | None |
| Plan | Approved. Phase 8 (Updates and distribution), workstream 10 (updates and distribution) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UPD-07-1** A table of current version and channel gives exactly the expected offer for each case.

### UPD-08 Kinds of update

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A hotfix, a feature release and a major change deserve different words. |
| Objective | Each kind of release behaves as the versioning policy already says. |
| Status today | Partially implemented |
| Evidence | VERSIONING.md defines patch, minor, major and the pre-release stages; a hotfix is a patch from the released tag |
| Tests today | Release tool tests |
| Tests missing | A check that a patch changes no stored data |
| Required behaviour | Hotfix and patch: short notice, same library format. Minor: notes in full, backup before the library changes. Major: a page that says what changes. Beta and candidate: marked as pre-release. The policy itself is unchanged. |
| Platforms | All |
| Depends on | [UPD-01](#upd-01-release-information-the-application-can-trust), [UPD-09](#upd-09-recovery-backup-before-the-library-changes) |
| Security and privacy | None |
| Accessibility | None new |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 8 (Updates and distribution), workstream 10 (updates and distribution) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UPD-08-1** The release tool refuses a patch whose library format differs from the release before it.
- **AC-UPD-08-2** Each kind shows its own notice from a test release file.

### UPD-09 Recovery: backup before the library changes

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13  (confirmed as a priority, 2026-12-13) |
| Problem | A migration changes the only copy of the library, and an older build refuses the result. |
| Objective | An upgrade that goes wrong can be undone. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#upd-09)) |
| Evidence | No backup code exists in `library`, `desktop` or `android`; `LibraryDowngradeTest` shows the refusal |
| Tests today | `LibraryDowngradeTest`, `ProfileMigrationTest` |
| Tests missing | The backup, restoring it, a full disk, a crash during it |
| Required behaviour | Before a migration the library is copied beside itself, the last two kept. If a migration fails, the old file is untouched or restored. An older build that meets a newer library names the backup. A documented way to restore. The copy is checked by opening it and by the database's own integrity check before the migration begins. |
| Platforms | All |
| Depends on | [QA-01](#qa-01-a-populated-beta-3-library-as-a-fixture) |
| Security and privacy | The copy holds what the library holds and no token; it is removed with the application's data |
| Accessibility | The messages are text |
| Performance | The copy of a large library is timed and shown if it takes long |
| Complexity | Medium |
| Risk | Medium: space on a small television device |
| Priority | P0: this programme migrates the library, so it comes before the first migration |
| Decisions open | None |
| Plan | Approved. Phase 0 (Foundations), workstream 10 (updates and distribution) |
| Scope disposition | In 1.0 as a prerequisite of approved scope |

Accepted when:

- **AC-UPD-09-1** Ending the process at any moment of a migration leaves a library that opens.
- **AC-UPD-09-2** Restoring the backup with the former version opens with everything in it.
- **AC-UPD-09-3** With too little space the migration does not start and says what is needed.
- **AC-UPD-09-4** A damaged copy stops the migration before it changes anything.

### UPD-10 What changed

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | After an update nothing says what is new. |
| Objective | The notes once, and afterwards where they can be found. |
| Status today | Partially implemented |
| Evidence | `release.py notes` writes each store's text from CHANGELOG.md; the application shows its version only |
| Tests today | Release tool tests |
| Tests missing | The notes in the application, per platform |
| Required behaviour | After an update a quiet line leads to "What's new", which is built in and works offline. Never a dialog over the first page. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | A page with headings |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 8 (Updates and distribution), workstream 10 (updates and distribution) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UPD-10-1** After an upgrade the line appears once; a new installation never shows it.
- **AC-UPD-10-2** The text equals the changelog's section for that version.

### UPD-11 Security-critical updates

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A dangerous fault needs more than the ordinary notice, and Reflux has no power to force anything. |
| Objective | People who turned on checks are told clearly; nobody is locked out. |
| Status today | Missing |
| Evidence | SECURITY.md's process has no signal to the application |
| Tests today | None |
| Tests missing | The flag, its appearance, its return |
| Required behaviour | The release information can mark a version as a security fix with one paragraph. The notice stays on Home and in Settings until dealt with; "Later" brings it back in a week. No forced update and no remote switch. People with checks off are told through the website and the stores. |
| Platforms | Windows, Linux |
| Depends on | [UPD-02](#upd-02-check-and-notice) |
| Security and privacy | The flag is inside the signed file |
| Accessibility | Announced once; not conveyed by colour alone |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 8 (Updates and distribution), workstream 10 (updates and distribution) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UPD-11-1** A flagged test release shows the standing notice and never interrupts playback.
- **AC-UPD-11-2** A skipped version comes back after seven days only if it is a security fix. (Since Beta 6 no version can be skipped; the notice of any comes back after a week.)

### UPD-12 A release line for Beta 4

| Field | |
| --- | --- |
| Origin | Developer decision 2026-12-13 (version and branch) |
| Problem | The source declares `1.0.0-rc.1`, the changelog has a section for it, and the release workflow builds no candidate from `beta-4`. |
| Objective | `0.9.0-beta.4` can be built, signed and checked from `beta-4` when the developer orders it. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#upd-12)) |
| Evidence | `gradle.properties` has `reflux.version=1.0.0-rc.1`; `release.yml` accepts `beta-3`, `main` and `rc-1` (lines 241 to 245) |
| Tests today | The release tools' own tests |
| Tests missing | A rehearsal and a candidate run on `beta-4` with the new version |
| Required behaviour | On the developer's order the version becomes `0.9.0-beta.4` and the changelog's unpublished section becomes Beta 4's. The workflow builds beta versions from `beta-4` and keeps its other rules. A private install of the old candidate is removed by hand first, because its number is higher. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | The signing rules and the approval before publishing stay as they are |
| Accessibility | None |
| Performance | None |
| Complexity | Small |
| Risk | Low: the published Beta 3 has a lower number than Beta 4 |
| Priority | P0: no build can be given to anyone before it |
| Decisions open | The moment of the version change is the developer's |
| Plan | Approved. Phase 0 (Foundations), workstream 10 (updates and distribution) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UPD-12-1** A candidate run on `beta-4` is signed and verified, and publishes nothing.
- **AC-UPD-12-2** Beta 4's number is above Beta 3's on every platform, and an update from Beta 3 installs.
- **AC-UPD-12-3** A release candidate's version is refused on `beta-4`.

## PERF: performance

### PERF-01 Measure the Windows start

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (warm 2 to 3 s, cold 7 to 10 s) |
| Problem | A cold start feels slow, and the recorded 5.0 to 5.2 s does not explain the report. |
| Objective | Numbers that name the cause before anything is changed. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#perf-01)) |
| Evidence | `StartupTrace` writes checkpoints; earlier runs are in VERIFICATION.md (B-022); the protocol is in section A of [PERFORMANCE-AND-INPUT-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/PERFORMANCE-AND-INPUT-RESEARCH.md) |
| Tests today | None that measures |
| Tests missing | Cold starts after a reboot with a real library, per phase |
| Required behaviour | Ten cold starts after a reboot and twenty warm ones, with an empty and a large library, on physical Windows, with median, 90th percentile and the time of each phase. Security software and the disk's state are recorded. |
| Platforms | Windows; the same trace on Linux and Android for comparison |
| Depends on | Nothing |
| Security and privacy | The trace names no file or title |
| Accessibility | None |
| Performance | The trace costs under 1 % of the start |
| Complexity | Medium |
| Risk | Low; needs reboots of a physical machine at an agreed time |
| Priority | P0: no optimisation before it |
| Decisions open | None |
| Plan | Approved. Phase 0 (Foundations), workstream 11 (start-up and runtime performance) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PERF-01-1** The results and the machine are in VERIFICATION.md, and the largest phase is named.
- **AC-PERF-01-2** The reported 7 to 10 s is reproduced, or recorded as not reproduced with the conditions tried.

### PERF-02 Improve the start

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | As PERF-01. |
| Objective | The targets are met by the remedy the numbers point to. |
| Status today | Research required |
| Evidence | Candidates with their conditions in section A.7 of [PERFORMANCE-AND-INPUT-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/PERFORMANCE-AND-INPUT-RESEARCH.md): loading libmpv before the window, no class-data archive, scanning by security software |
| Tests today | None |
| Tests missing | A check that a later change does not lose the gain |
| Required behaviour | One change at a time, each measured by the same protocol and kept only if it helps. The window appears before work that does not need it. |
| Platforms | Windows first |
| Depends on | [PERF-01](#perf-01-measure-the-windows-start) |
| Security and privacy | No exclusion from security software is asked for |
| Accessibility | The first focus is right even if content arrives later |
| Performance | Proposed: cold median 5 s or less, 90th percentile 7 s or less; warm as measured or better |
| Complexity | Large |
| Risk | Medium: the cause may be outside Reflux |
| Priority | P1 |
| Decisions open | Targets and any change of runtime, [D-39](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 7 (New sources and system integration), workstream 11 (start-up and runtime performance) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PERF-02-1** The accepted targets are met by the PERF-01 protocol, or the remaining cause is named with evidence.
- **AC-PERF-02-2** Warm start is no slower than before.

### PERF-03 Smooth window resizing

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Dragging the window's edge is not smooth. |
| Objective | The content follows the edge without stutter. |
| Status today | Research required |
| Evidence | Never measured; hypotheses in section B of [PERFORMANCE-AND-INPUT-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/PERFORMANCE-AND-INPUT-RESEARCH.md); B-061 was a crash in the same path and B-152 allows a window smaller than the minimum |
| Tests today | Window tests with `-Preflux.windowTests=true` (placement, not smoothness) |
| Tests missing | Frame times during a scripted resize |
| Required behaviour | Measure first. Then: columns change at steps, not at every pixel; images are not decoded again per step; nothing jumps when the layout class changes. |
| Platforms | Windows, Linux |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | Focus survives every size |
| Performance | Proposed: 95 % of frames within 16.7 ms during the scripted resize on the reference machine |
| Complexity | Medium |
| Risk | Medium: part of the cost is the toolkit's |
| Priority | P1 |
| Decisions open | Target, [D-39](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 7 (New sources and system integration), workstream 11 (start-up and runtime performance) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PERF-03-1** The scripted resize is recorded before and after, with frame times.
- **AC-PERF-03-2** No change of layout class loses focus or scroll position.

### PERF-04 Measure Android's start and Home

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group A) |
| Problem | On the phone, and more on the tablet, the start looks disconnected and slow. The recorded numbers stop at the first frame, before the library is there. |
| Objective | Numbers for every step between touching the icon and a usable Home, before anything is changed. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#perf-04)) |
| Evidence | Recorded starts of 238 to 480 ms are `am start -W`, the first frame only. `reportFullyDrawn` is not called anywhere. The code of the start is the same as in Beta 3. |
| Tests today | None |
| Tests missing | The whole protocol |
| Required behaviour | On a physical phone and a physical tablet: first frame, first Home with content, each source connected, return to Home, and the time of the sign-in store and the database at start. At least ten runs each, cold and warm, with a large library, on Wi-Fi, without a network, and just after waking. Reports are reproduced with Beta 3 or recorded as not reproduced. |
| Platforms | Phone, tablet; the Fire TV Stick once |
| Depends on | Nothing |
| Security and privacy | The traces hold no titles, addresses or tokens |
| Accessibility | None of its own |
| Performance | It is the measurement |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: no target and no optimisation before it |
| Decisions open | Targets are set from the results, [D-39](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 0 (Foundations), workstream 11 (start-up and runtime performance) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PERF-04-1** Median and 90th percentile of every step are in VERIFICATION.md for both devices, with conditions.
- **AC-PERF-04-2** Each of the developer's three reports is reproduced, or recorded as not reproduced with what was tried.
- **AC-PERF-04-3** The application reports when Home has its content, so the number can be read again in every later build.

### PERF-05 A start that shows the library first

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group A) |
| Problem | Sources are opened on the main thread before the first frame, read one after another, and a source not yet asked can look disconnected. |
| Objective | Home from what is stored, at once; the connections follow without being noticed. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#perf-05)) |
| Evidence | `AndroidEnvironment` opens the database and unseals each server's sign-in on the main thread (`MainActivity.kt:171`). Each new activity runs a full pass (`AppState.kt:416`): sources in turn under one lock, then probing, metadata and artwork (`LibraryPipeline.kt:129`), with 10 s to connect, 30 s to read and no limit for the whole. The first request failing before Wi-Fi is ready is a hypothesis. |
| Tests today | `HomeLoadingUiTest` |
| Tests missing | A source that hangs; a first check that fails; the main thread at start |
| Required behaviour | Nothing that reads a key or the database holds back the first frame. A source not yet asked is "checking", not "not connected"; it is called away after a second failed check or a clear refusal. Sources are asked side by side, each with a limit, and writes stay one at a time. A return to the application asks only for changes; probing and metadata run apart and later. A refresh that reached nobody says so. |
| Platforms | All; the main-thread part on Android |
| Depends on | [PERF-04](#perf-04-measure-androids-start-and-home) |
| Security and privacy | Unsealing moves to another thread and stays in memory as now; nothing new is stored |
| Accessibility | "Checking" and "away" are words, not only marks |
| Performance | By PERF-04's protocol, no step slower than before |
| Complexity | Large |
| Risk | High: order of connection, sign-in and writes |
| Priority | P0: the first thing a person sees |
| Decisions open | None |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 11 (start-up and runtime performance) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-PERF-05-1** With every server switched off, Home shows the stored library without a disconnected page in front of it.
- **AC-PERF-05-2** A source that never answers delays no other source and no page, and its attempt ends at the stated limit.
- **AC-PERF-05-3** No stored work is marked as away before its source has failed twice or refused.
- **AC-PERF-05-4** No database or key access runs on the main thread during the start, shown by a strict-mode run.
- **AC-PERF-05-5** A refresh that reaches no source says so once and changes nothing on the page.

## WIN: Windows

### WIN-01 Arrow keys that stop seeking during playback

| Field | |
| --- | --- |
| Origin | Developer observation 2026-12-13  (confirmed 2026-12-13) |
| Problem | Once, with a game running and Reflux playing on a second screen, the arrow keys did nothing. |
| Objective | Find out, then fix what is found. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#win-01)) |
| Evidence | The report is not reproduced. A temporary headless test showed that after a lost key release the unchanged `KeyRepeats` and `SeekHold` either drop the next press or jump by minutes ([section C.3](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/PERFORMANCE-AND-INPUT-RESEARCH.md#c3-existing-tests-r)). Whether the window switch loses the release is open |
| Tests today | `SeekHoldTest`, `PlaybackSessionTest`, `DesktopKeysTest`; none for a release lost with the focus |
| Tests missing | A release that goes to another window; the recovery after it |
| Required behaviour | Held keys are forgotten when the window loses focus, and a repeat without a hold is treated as a press. The written procedure is run on a test machine with two screens. If the report does not appear there, it stays open as not reproduced, with a diagnostic that is off by default. |
| Platforms | Windows; the same code serves Linux |
| Depends on | Nothing |
| Security and privacy | The diagnostic records key names for player commands only, never typed text |
| Accessibility | The keyboard is the main input for some people |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P0: a dead key in the player is a serious fault if real |
| Decisions open | None |
| Plan | Approved. Phase 0 (Foundations), workstream 12 (Windows and Linux) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-WIN-01-1** After a lost release the next press of an arrow seeks ten seconds, by a test that fails on today's code.
- **AC-WIN-01-2** The result, reproduced or not, is in the tracker with the conditions tried.

### WIN-02 A Windows build people can trust

| Field | |
| --- | --- |
| Origin | G-WIN (open decision of RC 1); developer requirement 2026-12-13 (signing, provenance) |
| Problem | The installer is unsigned, so Windows warns, and Smart App Control can block it. |
| Objective | A decided and documented answer. |
| Status today | Blocked by an external dependency |
| Evidence | Unsigned by decision of 2026-11-08; G-WIN open in RC 1's plan; SHA-256 and GitHub provenance exist |
| Tests today | `release.py` verification of every file |
| Tests missing | Whatever the decision needs |
| Required behaviour | One of: a signing certificate or service, the Microsoft Store, or staying unsigned with the warning explained. Reflux never asks people to turn a protection off. |
| Platforms | Windows |
| Depends on | Nothing |
| Security and privacy | A signing key is never in the repository or in plain CI configuration |
| Accessibility | None |
| Performance | A signed file may also be scanned faster: to be measured in PERF-01, not assumed |
| Complexity | Medium |
| Risk | High: cost, identity checks and time outside the project's control |
| Priority | P1: it decides how updates feel on Windows |
| Decisions open | [D-41](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Pending developer decision. Phase 8 (Updates and distribution), workstream 12 (Windows and Linux) |
| Scope disposition | The decision belongs to 1.0; the work follows it |

Accepted when:

- **AC-WIN-02-1** The decision is recorded in DECISIONS.md with its cost and consequences.
- **AC-WIN-02-2** If signing is chosen, the installer, the executable and the uninstaller carry a valid signature, checked by the release tool.

## LINUX: Linux

### LINUX-01 Lasting sign-ins without a Secret Service

| Field | |
| --- | --- |
| Origin | V1.3; B-174 |
| Problem | On a Linux desktop without a keyring service, every sign-in ends with Reflux. |
| Objective | A safe way to stay signed in, or an honest sentence that there is none. |
| Status today | Partially implemented |
| Evidence | Session-only by design (`SecretStorage.SESSION_ONLY`); the keyring path is verified in VMs (Part 8.10); B-174 open: a keyring unlocked later is read at the next start |
| Tests today | Keyring tests in CI against a real GNOME Keyring |
| Tests missing | A passphrase store; B-174 |
| Required behaviour | First, read a keyring that is unlocked while Reflux runs (B-174). Then, if approved after a security review, a store of Reflux's own encrypted with a passphrase the person types at each start. Never plaintext and never a key that lies beside the file. |
| Platforms | Linux |
| Depends on | [SEC-01](#sec-01-credentials-of-every-new-source) |
| Security and privacy | "Persistent Linux sign-ins must not be implemented by storing credentials in plaintext": fixed. The review covers key derivation, memory, backups, a forgotten passphrase |
| Accessibility | The passphrase field follows the ordinary rules |
| Performance | Key derivation is tuned to about half a second on the slowest supported machine |
| Complexity | Large |
| Risk | High: home-made secret storage is easy to get wrong |
| Priority | P2: few desktops lack a keyring |
| Decisions open | [D-34](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 7 (New sources and system integration), workstream 12 (Windows and Linux) |
| Scope disposition | B-174 in 1.0; the passphrase store subject to the review and D-34 |

Accepted when:

- **AC-LINUX-01-1** With the keyring unlocked after the start, the sign-ins return without a restart.
- **AC-LINUX-01-2** No token is found in any file by a search of the data directory after use.
- **AC-LINUX-01-3** The security review is written and its findings closed before the store is turned on.

### LINUX-02 Flatpak evaluation

| Field | |
| --- | --- |
| Origin | V1.3 |
| Problem | Some distributions expect a Flatpak. |
| Objective | A current answer with its reason. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#linux-02)) |
| Evidence | Evaluated in RC 1 Part 8 and not delivered: Flathub's submission policy (LINUX-PACKAGES.md); verified as an evaluation, not as a package |
| Tests today | Container builds of the other formats |
| Tests missing | None for the evaluation |
| Required behaviour | The evaluation stands. Four formats cover the supported distributions. A Flatpak outside Flathub is possible and needs the folder portal, the sandbox's libmpv and a place to host it. |
| Platforms | Linux |
| Depends on | Nothing |
| Security and privacy | A sandbox with the whole home directory would be a promise without content |
| Accessibility | None |
| Performance | None |
| Complexity | Large |
| Risk | Medium: Flathub's policy is outside the project's control |
| Priority | P3 |
| Decisions open | Another host, or wait, [D-33](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 0 (Foundations), workstream 12 (Windows and Linux) |
| Scope disposition | Evaluation in 1.0 and done; delivery deferred: the store's policy |

Accepted when:

- **AC-LINUX-02-1** The evaluation, its date and the condition for reopening it are in LINUX-PACKAGES.md or DECISIONS.md.

### LINUX-03 8BitDo controllers on Linux

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13; B-127, B-142 |
| Problem | An 8BitDo controller was read with wrong buttons and symbols. |
| Objective | Verified with the real controller, on Linux and Windows. |
| Status today | Implemented, needs refinement |
| Evidence | B-127 and B-142 are fixed by tests with recorded layouts; nobody has confirmed them on a physical 8BitDo since |
| Tests today | `GamepadTest`, `PhysicalControllerTest` (needs a controller) |
| Tests missing | The physical controller in each of its modes |
| Required behaviour | Buttons, symbols, triggers and reconnection are right in each mode the controller offers; an unknown mode falls back to neutral symbols. |
| Platforms | Linux, Windows |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | None new |
| Performance | None |
| Complexity | Small |
| Risk | Medium: each mode presents itself as another device |
| Priority | P1 |
| Decisions open | Hardware, [D-38](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 10 (Convergence), workstream 12 (Windows and Linux) |
| Scope disposition | In 1.0; its acceptance needs the controller |

Accepted when:

- **AC-LINUX-03-1** A walk with a named 8BitDo model in each mode is in VERIFICATION.md for Windows and for physical Linux.

## UX: interface and motion

### UX-01 Sidebar that collapses as one movement

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | When the sidebar closes, its icons jump to the middle first and the sidebar shrinks after them. |
| Objective | Icons stay on one line while the edge passes over the labels. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-01)) |
| Evidence | `RefluxApp.kt:1417` centres a row as soon as it is collapsed; the page beside it is measured again at every frame; analysis in section 5 of [APPLICATION-UX-AUDIT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/APPLICATION-UX-AUDIT.md) |
| Tests today | `SidebarCollapseTest` (end states) |
| Tests missing | Positions during the movement |
| Required behaviour | Icons share one axis in both states. Labels fade early when closing and late when opening. The page takes its new width once. A reversed click turns the movement round from where it is. |
| Platforms | Windows, Linux, tablets and wide screens with a sidebar |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | Focus stays on the entry; entries keep their names |
| Performance | No more than two layouts of the page per movement |
| Complexity | Medium |
| Risk | Medium: pinned entries add rows to the same code |
| Priority | P1: an explicit requirement, and visible |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-01-1** Sampled at each frame, no icon's centre moves by more than one pixel sideways during the movement.
- **AC-UX-01-2** With reduced motion the change is immediate.

### UX-02 Marking as watched

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Pressing it barely answers, and it is missing from Quick View. |
| Objective | A clear, satisfying answer, the same wherever the control is. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-02)) |
| Evidence | Details lights a background and keeps the glyph; specification in section 4 of [APPLICATION-UX-AUDIT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/APPLICATION-UX-AUDIT.md) |
| Tests today | Details interface tests |
| Tests missing | The same component in Details, Quick View, grids and menus; a failed save |
| Required behaviour | The check draws itself and the control lights; unmarking reverses it quietly. It answers at once and goes back with a message if saving fails. Cards show the same mark. |
| Platforms | All |
| Depends on | [LIB-11](#lib-11-truthful-library-facts), [UX-04](#ux-04-icons-that-change-instead-of-being-replaced) |
| Security and privacy | None |
| Accessibility | The new state is announced; not by colour alone |
| Performance | No page layout |
| Complexity | Medium |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-02-1** One component is used on every surface, held by a test.
- **AC-UX-02-2** A slow server does not delay the answer; a refused change goes back and says so.

### UX-03 Adding to and removing from favourites

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | The heart fills without a sign, lights differently from its neighbours, and cannot be seen on a card. |
| Objective | The same language as watched, with its own character. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-03)) |
| Evidence | Glyph changes on Details and Quick View; no mark on cards at rest |
| Tests today | Details and Quick View interface tests |
| Tests missing | As UX-02 |
| Required behaviour | The heart fills with a small spring when added and empties without one when removed. Removing from the Favourites row can be undone. A favourite carries a small mark on its card. |
| Platforms | All |
| Depends on | [UX-04](#ux-04-icons-that-change-instead-of-being-replaced), [UX-06](#ux-06-wrong-pin-and-password-and-undo) |
| Security and privacy | None |
| Accessibility | As UX-02 |
| Performance | As UX-02 |
| Complexity | Small |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-03-1** Added and removed differ in movement, label and announcement on every surface.
- **AC-UX-03-2** Undo restores the favourite and its place.

### UX-04 Icons that change instead of being replaced

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Icons with two states swap without a transition. |
| Objective | One way to change an icon, used everywhere. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-04)) |
| Evidence | Free shape morphing is not possible with the toolkit's shapes library, which handles polygons only; the list per icon is in [UX-AND-DESIGN-SPECIFICATION.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/UX-AND-DESIGN-SPECIFICATION.md#2-icon-transitions) |
| Tests today | None |
| Tests missing | Each pair, reduced motion, fast presses |
| Required behaviour | A shared `IconSwap`: the old icon leaves and the new one arrives from 0.97, in one place, interruptible. Play and pause, sound and mute, full screen, heart, check, download, eye, chevron, sidebar. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | The name changes at once, before the movement ends |
| Performance | Drawing only |
| Complexity | Medium |
| Risk | Low |
| Priority | P1: UX-02, UX-03 and the player use it |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-04-1** Every icon pair of the list uses the component; a search finds no plain swap.
- **AC-UX-04-2** Ten fast presses end in the right state.

### UX-05 Pressed buttons scale to 0.97

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A press only dims. |
| Objective | Buttons feel pressed. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-05)) |
| Evidence | DESIGN.md says "Pressed is a dim, not a shrink", because shrinking once made pages scroll (DECISIONS.md); this requirement replaces that rule |
| Tests today | Control tests |
| Tests missing | A press that scales without moving the page |
| Required behaviour | A press scales the drawing to 0.97, never the bounds the layout and focus see. Cards and large areas may keep the dim only. Reduced motion keeps the dim. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | The focus ring stays still |
| Performance | Drawing only |
| Complexity | Small |
| Risk | Medium: the old fault must not return |
| Priority | P1 |
| Decisions open | None; [D-40](../decisions/DECISIONS.md#beta-4-programme) is taken |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-05-1** Pressing a half-hidden button in a scrolling page does not move the page.
- **AC-UX-05-2** The reported bounds of a pressed button equal those at rest.

### UX-06 Wrong PIN and password, and undo

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A wrong PIN says so in grey, and deletions cannot be taken back. |
| Objective | A mistake is clear at once and cheap to repair. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-06)) |
| Evidence | A red edge exists (`TextInput.kt`), the sentence is grey, there is no shake; notices have no place for an action |
| Tests today | `ProfilesUiTest`, `SourcesUiTest` |
| Tests missing | The shake, the colour of the sentence, Undo in a notice |
| Required behaviour | The field turns red, shakes briefly and says what is wrong. Notices can carry one action, "Undo", for a few seconds, reachable by remote. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | The message never says which part of a sign-in was wrong |
| Accessibility | The message is announced; no more than three swings, none with reduced motion |
| Performance | Drawing only |
| Complexity | Medium |
| Risk | Low |
| Priority | P1 |
| Decisions open | None; [D-40](../decisions/DECISIONS.md#beta-4-programme) is taken |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-06-1** A wrong PIN gives colour, movement and words, and focus stays in the field.
- **AC-UX-06-2** Undo is reachable by every input before it disappears.

### UX-07 Fields that explain what is wrong

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Some forms tell of a mistake only after they are sent, at the top. |
| Objective | The message stands beside the field, in words that help. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-07)) |
| Evidence | Field errors exist in `TextInput.kt`; their use differs between forms |
| Tests today | Sources and sign-in interface tests |
| Tests missing | Every form |
| Required behaviour | Checked when the field is left and when the form is sent, never at the first letter. The first wrong field gets focus. Required fields are marked. What was typed is kept. |
| Platforms | All |
| Depends on | [UX-06](#ux-06-wrong-pin-and-password-and-undo) |
| Security and privacy | None |
| Accessibility | Field, state and message are read together |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-07-1** Every form of the inventory shows its error at the field and moves focus there.

### UX-08 Text that dissolves when cleared

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Cleared text is simply gone. |
| Objective | The eye follows what happened. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-08)) |
| Evidence | The clear button empties the field at once |
| Tests today | Text entry tests |
| Tests missing | The effect; typing during it |
| Required behaviour | The field is empty at once; a picture of the old text fades and drifts for under 200 ms. Typing ends it. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | Never for a PIN or password |
| Accessibility | "Cleared" is announced |
| Performance | Drawing only |
| Complexity | Small |
| Risk | Low |
| Priority | P3: pleasant, not needed |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-08-1** A letter typed at once after clearing appears without delay.

### UX-09 Steppers whose value slides

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A changed number only fades. |
| Objective | The movement says whether it went up or down. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-09)) |
| Evidence | Steppers in Settings and the player fade their value |
| Tests today | Settings interface tests |
| Tests missing | Direction, holding a key |
| Required behaviour | Up slides one way, down the other, 0.97 and a fade at the ends. Held keys do not queue movements. Numbers keep one width. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | The value is announced once it rests |
| Performance | Drawing only |
| Complexity | Small |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-09-1** Each stepper of the inventory slides in the right direction; holding a key ends on the right number.

### UX-10 Accordions that open smoothly

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Expanding parts must not jump or stutter. |
| Objective | Height and content move together. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-10)) |
| Evidence | Expanding parts are few; Settings will gain more (PERS-06) |
| Tests today | None for the movement |
| Tests missing | Long contents, reversal, focus inside a closing part |
| Required behaviour | The height is measured once and the content is clipped. A closing part gives its focus to its heading. Reversible half-way. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | Expanded and collapsed are announced |
| Performance | At most one layout of the content per movement |
| Complexity | Small |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-10-1** Content below an opening part moves without a jump, sampled at each frame.

### UX-11 Tooltips that learn

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Every tooltip waits as long as the first. |
| Objective | The first waits, its neighbours come at once. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-11)) |
| Evidence | `HoverLabel` waits 600 ms each time |
| Tests today | Pointer tests |
| Tests missing | The second one; keyboard focus |
| Required behaviour | After one has shown, the next within a short time appears without waiting and without movement. They also appear on keyboard focus. Never on touch or televisions. |
| Platforms | Windows, Linux, pointers on Android |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | The text is the control's name, not new information |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-11-1** Moving along a row of icons shows the first after the delay and the others within 100 ms.

### UX-12 Appearance changes without a wave of animation

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Changing contrast or size sets off every colour animation at once. |
| Objective | The new appearance is simply there. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-12)) |
| Evidence | Reflux has one dark appearance; high contrast and interface size are the changes that exist |
| Tests today | None |
| Tests missing | What happens today at the switch |
| Required behaviour | Colour and size animations are held for the moment of a change of contrast, size or profile. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | Helps people sensitive to movement |
| Performance | One layout |
| Complexity | Small |
| Risk | Low |
| Priority | P3 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-12-1** The frame after the switch already has its final colours.

### UX-13 Rows that resist at their ends

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A dragged row stops dead at its end. |
| Objective | It gives a little and springs back. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-13)) |
| Evidence | Rows use the toolkit's own overscroll on Android; the desktop's behaviour was not established |
| Tests today | None |
| Tests missing | Each platform today |
| Required behaviour | Dragged rows resist more the further they go and return by a spring. Wheels, keys and remotes simply stop. |
| Platforms | Touch and dragging pointers |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | None with reduced motion |
| Performance | Drawing only |
| Complexity | Small |
| Risk | Low |
| Priority | P3 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-13-1** On a touch device a row dragged past its end returns without changing the selection or opening a card.

### UX-14 One set of motion rules

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Timings and scales are named, yet several exceptions exist. |
| Objective | Springs for what a person moves, short easings for the rest, 0.97 as the smallest start. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-14)) |
| Evidence | `design/Motion.kt` names every timing; pages use 0.96 and 1.02, the first arrival 1.04; two gates for reduced motion exist Android's system setting is read only as a duration scale of zero (`AndroidAccessibility.kt:49`). |
| Tests today | Motion tests for reduced motion |
| Tests missing | A check that no screen brings its own timing |
| Required behaviour | Every movement comes from `Motion`. Nothing appears from below 0.97. One gate decides reduced motion. Every movement can be interrupted. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | The system's setting and Reflux's own are both respected |
| Performance | Transforms, not layout |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: the other movements are written against it |
| Decisions open | None; [D-40](../decisions/DECISIONS.md#beta-4-programme) is taken |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-14-1** A test fails on a duration or scale written outside `Motion`.
- **AC-UX-14-2** With reduced motion no surface moves more than a fade.

### UX-15 No jumps and no accidental overflow

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Late artwork, long titles and changing numbers push things about. |
| Objective | Space is reserved, and every container says what it does with too much. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-15)) |
| Evidence | Artwork has fixed shapes; gaps are listed in section 7 of [APPLICATION-UX-AUDIT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/APPLICATION-UX-AUDIT.md): middle truncation, figures of equal width |
| Tests today | Layout audits over six sizes |
| Tests missing | The worst case: long words, 200 % text, German |
| Required behaviour | Titles end with an ellipsis, paths are shortened in the middle, numbers keep their width, nothing scrolls sideways by accident. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | Holds at the largest text |
| Performance | Fewer layouts |
| Complexity | Medium |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-15-1** The audit with the longest fixtures finds no overlap, no clipped word and no jump after content arrives.

### UX-16 Components refined, not replaced

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Buttons, cards, dialogs, menus, fields and switches differ in small ways. |
| Objective | One careful version of each. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-16)) |
| Evidence | The component inventory in section 9 of [APPLICATION-UX-AUDIT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/APPLICATION-UX-AUDIT.md) |
| Tests today | Component and layout tests |
| Tests missing | A page that shows every state of every component |
| Required behaviour | Each component has rest, hover, focus, pressed, disabled, loading and error where they apply. Switch thumbs travel. A password can be shown. Nested cards and decorative frames go. |
| Platforms | All |
| Depends on | [UX-14](#ux-14-one-set-of-motion-rules) |
| Security and privacy | A shown password hides again by itself |
| Accessibility | Every state can be told without colour |
| Performance | None |
| Complexity | Large |
| Risk | Medium: touches every screen; visual changes need renders to compare |
| Priority | P1 |
| Decisions open | None; [D-40](../decisions/DECISIONS.md#beta-4-programme) is taken |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-16-1** A gallery renders every component in every state, and the differences to the specification are none or listed.

### UX-17 Typography and spacing

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Headings, paragraphs and gaps follow the rules only mostly. |
| Objective | The rules of the specification, checked. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-17)) |
| Evidence | The rule by rule audit in section 7 of [APPLICATION-UX-AUDIT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/APPLICATION-UX-AUDIT.md) |
| Tests today | Layout audits |
| Tests missing | Line length, balanced headings, closer headings |
| Required behaviour | The rules TY and SP of [UX-AND-DESIGN-SPECIFICATION.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/UX-AND-DESIGN-SPECIFICATION.md). Middle dots as separators are reduced to where they help. |
| Platforms | All |
| Depends on | [UX-16](#ux-16-components-refined-not-replaced) |
| Security and privacy | None |
| Accessibility | Text can be enlarged without loss |
| Performance | None |
| Complexity | Medium |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-17-1** Every rule is met, or its exception is written with a reason.

### UX-18 Colour and depth

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Neutral greys look flat, and shadows and borders are not from one light. |
| Objective | Quiet depth in the neutral greys, without a new identity. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-18)) |
| Evidence | The palette is neutral by decision, and a test limits its saturation |
| Tests today | The palette's contrast and saturation tests |
| Tests missing | None: the bound stays, and a second test holds the grounds to their grey |
| Required behaviour | The neutral greys as they are, without a blue tint (D-11), one source of light, neutral shadows, separation by space before lines. Artwork stays the only strong colour. No violet or blue gradients, no glow. |
| Platforms | All |
| Depends on | [UX-16](#ux-16-components-refined-not-replaced) |
| Security and privacy | None |
| Accessibility | Every contrast ratio holds, in high contrast too |
| Performance | No blur on weak devices |
| Complexity | Medium |
| Risk | Medium: changes every screenshot and store picture |
| Priority | P2 |
| Decisions open | None: [D-11](../decisions/DECISIONS.md#beta-4-programme), no tint |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0, without the tint (D-11) |

Accepted when:

- **AC-UX-18-1** Contrast tests pass for every pair; the saturation test keeps its bound, and the background, surface and raised surface stay neutral grey (D-11).

### UX-19 Empty, loading and error states

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Some pages are empty without saying what to do. |
| Objective | Every state leads somewhere. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-19)) |
| Evidence | The table in section 7.1 of [APPLICATION-UX-AUDIT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/APPLICATION-UX-AUDIT.md); Movies, Shows and a source's library have no action |
| Tests today | Interface tests for some states |
| Tests missing | Each page in each state |
| Required behaviour | One component for an empty page: what this is, why it is empty, the next step. Placeholders have the shape of what comes and appear only if it takes long. Errors say what happened and what to do, without codes first. |
| Platforms | All |
| Depends on | [UX-16](#ux-16-components-refined-not-replaced) |
| Security and privacy | Errors reveal no address or token |
| Accessibility | The action takes focus |
| Performance | None |
| Complexity | Medium |
| Risk | Low |
| Priority | P1: new pages of this programme need it |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-19-1** A table of every page and state has a render of each, and each has an action where one exists.

### UX-20 Everything by keyboard

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Keyboard use is tested in parts; whole tasks were not walked. |
| Objective | Every task of the application can be done with the keyboard alone. |
| Status today | Implemented, needs refinement |
| Evidence | Section D of [PERFORMANCE-AND-INPUT-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/PERFORMANCE-AND-INPUT-RESEARCH.md); tests exist for focus and entry |
| Tests today | `NavigationTest`, `RailEntryTest`, `AccessibilityTest` |
| Tests missing | A walk of tasks; the new pages |
| Required behaviour | Tab and arrows reach everything in visual order, Escape goes back one step, focus is always visible and never lost. Shortcuts are shown where they act. |
| Platforms | Windows, Linux; Android with a keyboard |
| Depends on | [UX-16](#ux-16-components-refined-not-replaced) |
| Security and privacy | None |
| Accessibility | The requirement itself |
| Performance | None |
| Complexity | Medium |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 10 (Convergence), workstream 16 (security, reliability and accessibility) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-20-1** A list of 25 tasks is done by keyboard only, recorded, with every failure in the tracker.
- **AC-UX-20-2** No page has a place from which the keyboard cannot leave.

### UX-21 Focus and assistive technology during movement

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | An element that animates away can take the focus with it. |
| Objective | Movement is only drawing: focus, names and order are right at once. |
| Status today | Implemented, needs refinement |
| Evidence | `components/Accessibility.kt` and its tests; TalkBack walked on a physical tablet; Narrator and Orca partly |
| Tests today | `AccessibilityTest` |
| Tests missing | Each new movement; screen readers on the desktop |
| Required behaviour | State changes are announced at the press, not at the end. An element that leaves hands its focus to a named neighbour. |
| Platforms | All |
| Depends on | [UX-14](#ux-14-one-set-of-motion-rules) |
| Security and privacy | None |
| Accessibility | The requirement itself |
| Performance | None |
| Complexity | Medium |
| Risk | Medium: the desktop toolkit's support for screen readers has limits outside Reflux |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 10 (Convergence), workstream 16 (security, reliability and accessibility) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-21-1** For each movement of the specification a test reads focus and name in its first frame.
- **AC-UX-21-2** A TalkBack walk and a Narrator walk of the main tasks are recorded.

### UX-22 Principles as a check, not a poster

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Principles that nobody checks change nothing. |
| Objective | Each new page is judged by the same short list before it is accepted. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-22)) |
| Evidence | The principles are written in section 4 of [UX-AND-DESIGN-SPECIFICATION.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/UX-AND-DESIGN-SPECIFICATION.md) |
| Tests today | None |
| Tests missing | The list and its use |
| Required behaviour | A review sheet of one page: the main action, fewest steps, familiar pattern, feedback, limits, exclusions. Each page of this programme has one, with renders at the six sizes (D-56, in [REVIEW-SHEET.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/REVIEW-SHEET.md)). |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | Part of the list |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P0: before the first page |
| Decisions open | None |
| Plan | Approved. Phase 0 (Foundations), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-22-1** Every new or changed page has its sheet and renders beside its results.

### UX-23 One language for loading

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group A) |
| Problem | Two spinners at once: one on the page, one in the message at the top right. |
| Objective | One sign for one thing that happens, and words for which thing it is. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-23)) |
| Evidence | A pull shows its own sign (`PullToRefresh.kt:105`) and the activity message with another (`RefluxApp.kt:1577`). A slow start shows the logo and the message, an empty Home during a scan three signals. "Scanning" is also said while Reflux only asks whether a source is there. |
| Tests today | `HomeLoadingUiTest` |
| Tests missing | A test that no state draws two signs |
| Required behaviour | Start: the logo, only if there is nothing stored to show. Connecting again: a word at the source, no spinner on the page. Refresh by the viewer: the sign at the top of the page, with its result in words. Refresh by itself: a small mark in the navigation. Metadata: the place of the picture fills, no message. Background checks: nothing on screen, a line in the history. Failure: what, since when, and Try again. Progress in numbers is given where it is known. The message at the top right informs and never has a spinner of its own. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | A source's name is shown only to profiles that may see it |
| Accessibility | Each state has a spoken text; repeated progress is not spoken again |
| Performance | No sign before 400 ms |
| Complexity | Medium |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-23-1** For every one of the seven states a test finds at most one moving sign on the screen.
- **AC-UX-23-2** A pull shows one sign and ends with its result.
- **AC-UX-23-3** "Scanning" is said only while files are read.
- **AC-UX-23-4** A failure names the source and the time of the last good refresh, and offers Try again, which shows its own result.
- **AC-UX-23-5** With reduced motion each state is understood from its words.

### UX-24 Movement between pages

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group I) |
| Problem | Going from Home to Movies to Shows feels like one fade after another. |
| Objective | Movement shows where a page lies: beside, deeper or back. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-24)) |
| Evidence | `pageTransition` already separates sections, deeper and back; a poster travels to its page by hand-made code. The differences are small, and MOTION.md records why shared elements were left out. |
| Tests today | `PageMotionTest` |
| Tests missing | Frame times on the Fire TV Stick; whether the poster can travel back without being cut |
| Required behaviour | Sections move a short way in the order of the navigation. A work opens from its poster; Back undoes the depth, and the picture returns to its card only where its row does not cut it. A season or tab crossfades in place. Dialogs and sheets come from their edge. Settings and lists have no transition beyond a short fade. Input is taken from the first frame. With reduced motion nothing travels or scales; at most a short fade is left. Where a device cannot keep its frames the movement is left out. The table in [DETAILS-PHONE-AND-MOTION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/DETAILS-PHONE-AND-MOTION-RESEARCH.md) says which is used where. |
| Platforms | All; plainer on televisions |
| Depends on | [UX-14](#ux-14-one-set-of-motion-rules) |
| Security and privacy | None of its own |
| Accessibility | One reduced-motion rule; focus lands before the movement ends |
| Performance | Frame times before and after on Fire TV Stick, phone and Windows |
| Complexity | Large |
| Risk | Medium: it touches every page |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-24-1** Each relation between pages has one movement from the table, and a test fails on another.
- **AC-UX-24-2** A key pressed during a transition acts on the new page.
- **AC-UX-24-3** No page is ready later than before by the recorded measurement.
- **AC-UX-24-4** With reduced motion nothing travels or scales.

### UX-25 A phone interface of its own

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group G) |
| Problem | Much of the phone is the tablet made narrow. |
| Objective | A phone interface planned for one hand. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-25)) |
| Evidence | `design/Layout.kt` gives phones a bottom bar and smaller cards; pages share their structure with wide screens |
| Tests today | The audit tests of the interface harness, not for every page |
| Tests missing | Renders at 360 dp and on a large phone for every page; reach of the main actions |
| Required behaviour | Main actions in the lower half. Secondary ones in sheets that open from the bottom. Lists in one column, posters in three. A sheet, never a window in the middle. No action reachable only by a hidden gesture or a long press. Both directions of the phone work. |
| Platforms | Phone |
| Depends on | [UX-16](#ux-16-components-refined-not-replaced), [UX-17](#ux-17-typography-and-spacing) |
| Security and privacy | None of its own |
| Accessibility | Targets of at least 48 dp and 8 dp apart; text at 200 % |
| Performance | None of its own |
| Complexity | Large |
| Risk | Medium: every page changes |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 2 (Interface and settings), workstream 13 (Android: phone, tablet and television) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-25-1** Each page has a reviewed render at 360 dp and at 430 dp wide, in both directions.
- **AC-UX-25-2** No page scrolls sideways by accident, and no target is smaller than 48 dp.
- **AC-UX-25-3** Everything a long press does can also be done without one.

### UX-26 Sorting and filtering for each kind of screen

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group K) |
| Problem | One arrangement of filters cannot suit a thumb, a mouse and a remote. |
| Objective | The same view model with four controls. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-26)) |
| Evidence | `BrowseScreen` has no controls |
| Tests today | None |
| Tests missing | One test of the same choice through each control |
| Required behaviour | Phone: a row with sort and filter; each opens a sheet, the number of active filters is shown, results count before closing. Tablet: a side panel in landscape, the sheet in portrait. Desktop: sort and filter menus in the bar, several choices at once, active ones as removable chips, keys for each. Television: one button that opens a side panel with large rows, one choice per step, focus back on the button. Clear all is everywhere. |
| Platforms | All |
| Depends on | [LIB-07](#lib-07-combined-filters-clearing-and-persistence) |
| Security and privacy | None of its own |
| Accessibility | The new number of results is announced once |
| Performance | A change shows its result without a blank page |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: LIB-03 to LIB-06 and the pinned pages need a control |
| Decisions open | None |
| Plan | Approved. Phase 1 (Library, sources and speed), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-26-1** The same three choices made on each form factor give the same view.
- **AC-UX-26-2** On a phone the artwork is covered only while the sheet is open.
- **AC-UX-26-3** With a remote a filter is set in at most six presses from the grid's first row.
- **AC-UX-26-4** On a desktop a filter is set without opening a window.

### UX-27 The system's bars on Android

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group F) |
| Problem | The phone's status bar is seen over Reflux, and it is not certain that this is right. |
| Objective | Full use of the screen without hiding the clock and the battery from people. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-27)) |
| Evidence | `enableEdgeToEdge` with clear bars, a soft shade under the status bar, and hidden bars in the full player (`MainActivity.kt:168`, `:363`) |
| Tests today | None that reads the bars |
| Tests missing | Pictures of Home, Search, Details and the player in three kinds of system navigation on both devices |
| Required behaviour | While browsing the bars stay, with the page drawn beneath them, as Android recommends. In the full player they are hidden and come back with a swipe. Cut-outs and the gesture area never cover a control. No page has a band in another colour. |
| Platforms | Phone, tablet |
| Depends on | Nothing |
| Security and privacy | None of its own |
| Accessibility | Icons in the status bar keep enough contrast over artwork |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P2 |
| Decisions open | None; [D-53](../decisions/DECISIONS.md#beta-4-programme) is taken |
| Plan | Approved. Phase 2 (Interface and settings), workstream 13 (Android: phone, tablet and television) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-27-1** The pictures exist for both devices and no control lies under a bar or a cut-out.
- **AC-UX-27-2** Leaving the player always brings the bars back, also after picture-in-picture.

### UX-28 Plain pages for lists

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group J) |
| Problem | Downloads, Settings and Profiles have a pale light behind them whose purpose is not clear. |
| Objective | Pages with lists have one even background. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#ux-28)) |
| Evidence | The shared `Page` draws `AmbientBackdrop` (`SourcesScreen.kt:103`, `HomeScreen.kt:521`); it was made for empty pages |
| Tests today | None |
| Tests missing | Renders beside each other; contrast at the lightest place |
| Required behaviour | The light stays on the first-run and empty pages. Pages with lists stand on the plain background and are ordered by space and surface. Tiles without a poster have one flat tone and a letter. |
| Platforms | All |
| Depends on | [UX-18](#ux-18-colour-and-depth) |
| Security and privacy | None of its own |
| Accessibility | The same text has the same contrast anywhere on a page |
| Performance | One full-screen drawing less |
| Complexity | Small |
| Risk | Low |
| Priority | P2 |
| Decisions open | None: [D-51](../decisions/DECISIONS.md#beta-4-programme), the light goes |
| Plan | Approved. Phase 2 (Interface and settings), workstream 14 (interface and motion) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-28-1** Downloads, Settings, Profiles, Sources and About have one background colour from top to bottom.
- **AC-UX-28-2** The first-run and empty pages are unchanged.

### UX-29 A sound for Reflux's menus

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-15; B-203 |
| Problem | The menu sounds feel slightly off, and while a direction is held on the Fire TV they fall behind and pile up (B-203). |
| Objective | An original, coherent family of menu sounds, as satisfying to move through as the interface is to look at, that keeps time with focus on every platform. |
| Status today | Implemented, needs refinement |
| Evidence | Five sounds made in code (`MenuSounds.kt`: MOVE, OPEN, CLOSE, CONFIRM, REFUSED); outputs `AndroidSounds.kt`, `DesktopSounds.kt`; a setting on or off |
| Tests today | `MenuSoundsTest`, `AndroidSoundsTest`, `DesktopSoundsTest`, `MenuSoundsOnDeviceTest` |
| Tests missing | Timing under held and rapid input; loudness of the family |
| Required behaviour | Each kind of action has its sound or a stated reason for none: move, open, back, confirm, switch, section, playback start, pause and resume, refused, edge. Moves are very short and soft enough for hundreds in a row; choices have more character. Made for Reflux, not copied or imitated from another product; consistent loudness, no clipping or long tails. A held or rapid direction never builds a backlog: the latest move wins, a stale one is not played, and choices are not dropped because of moves just before. Off and a volume of their own, apart from playback, with a preview; kept per device. Never over something that plays. |
| Platforms | All |
| Depends on | [UX-14](#ux-14-one-set-of-motion-rules) |
| Security and privacy | None of its own |
| Accessibility | Sounds never carry information that is not also seen |
| Performance | No sound is ever later than a stated bound after its action; no player created per sound |
| Complexity | Medium |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Proposed. The fault (B-203) in Phase 3; the family of sounds after Run 2 (the developer's Run 3); checks on devices in Phase 10 |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-UX-29-1** Every kind of action in the record has its sound or a stated reason for none, and every sound is original to Reflux.
- **AC-UX-29-2** Holding a direction for ten seconds on the physical Fire TV never plays a move more than 50 ms after the focus moved, and never two moves at once.
- **AC-UX-29-3** A confirmation right after fast moves is heard.
- **AC-UX-29-4** Menu sounds can be turned off and given a volume apart from playback, with a preview, and the choice is kept.
- **AC-UX-29-5** No menu sound plays during playback or over audio that plays.
- **AC-UX-29-6** Checked on the physical Fire TV, phone and tablet, on Windows, and in the Linux VM.

### UX-30 Navigation that belongs to the page

| Field | |
| --- | --- |
| Origin | A tester's feedback, 2026-12-16 |
| Problem | The sidebar floats over the page: Home's and Details' artwork runs behind it, a margin shows to its left, and it reads as an overlay rather than part of the application. |
| Objective | Navigation that occupies its own place in the layout, with the page's artwork and content beginning where it ends. |
| Status today | Implemented, needs refinement. Built on the Run 3 branch (D-67); automated and render evidence only; the Fire TV Stick's frame capture is taken on the device |
| Evidence | Before: `Chrome` drew `NavigationRail` over the pages, artwork pages ran under it, and the desktop and tablet rail was a rounded card with margins. Now: [SIDEBAR.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/run-3/SIDEBAR.md), "What was built" |
| Tests today | `SidebarLayoutTest`, `SidebarRendersTest`, `SidebarFrameCostTest`, `NavigationTest`, `SidebarCollapseTest`, `RailEntryTest`, `UtilityNavigationTest`, `ShellSurfaceTest`, `CollisionAuditTest` |
| Tests missing | The Fire TV Stick's frame capture, and a real window on Windows and in the Ubuntu QA VM |
| Required behaviour | D-67: a solid column attached to the window's left edge, part of the layout; no floating card, glass or frosting; the page and its artwork begin at its right edge. Desktop: fixed, expanded and shrunk, content reflows. Tablet: a fixed rail, the small tablet included. Television: a narrow rail at rest that opens over the page without moving it. Phone: unchanged. Destinations, focus, Details, Quick View, the Menu key, the TV rail's safe area and the library tabs (B-214) are kept. |
| Platforms | All with a rail or sidebar: desktop, tablet, televisions |
| Depends on | None |
| Security and privacy | None |
| Accessibility | Focus order and announcements unchanged |
| Performance | No worse on the Fire TV Stick than B-200's measure |
| Complexity | Large |
| Risk | Medium: the chrome is drawn by every page |
| Priority | P2 |
| Decisions open | None: D-66 is superseded by D-67 |
| Plan | Run 3, workstream N |
| Scope disposition | In Beta 4 |

Accepted when:

| ID | Criterion | Where |
| --- | --- | --- |
| AC-UX-30-1 | The navigation is a solid column at the window's left edge on a desktop and a tablet: its left, top and bottom edges are the window's (no margin), its surface is one opaque colour (no glass, no blur, no floating card, no rounded corners), with a hairline at its right edge | Desktop, tablet (`SidebarLayoutTest`, `SidebarRendersTest`) |
| AC-UX-30-2 | The page, and the artwork of Home's hero and of a work's header, begin at the column's right edge and run to the window's right: nothing is drawn under the column, expanded or shrunk, at every review size | Desktop, tablet, television (`SidebarLayoutTest`) |
| AC-UX-30-3 | A desktop's sidebar is 216 dp wide and, shrunk, 76 dp, the choice kept as before (F-P1); content reflows in the width that remains. A tablet's rail is 88 dp, fixed, at every window size including 960 x 600, and never collapses by itself | Desktop, tablet (`SidebarLayoutTest`, `SidebarCollapseTest`) |
| AC-UX-30-4 | A television's rail is 64 dp wide at rest, the same solid column; with focus it widens to 216 dp over the page, square-cornered like the column, and the page does not move or change size while it opens or closes | Television (`SidebarLayoutTest`) |
| AC-UX-30-5 | Focus enters the navigation on the current destination, leaves it to where it was in the page, and the navigation shows no focus the platform placed there; remote, controller, keyboard, pointer and touch reach every destination as before; a screen reader announces the same destinations in the same order | All with a column (`NavigationTest`, `TelevisionTest`, `DirectionalInputTest`, `DetailsArrivalFocusTest`, `RailEntryTest`, `SidebarCollapseTest`) |
| AC-UX-30-6 | A focused destination has room between its ring and the column's hairline, shrunk and expanded; the shrunk sidebar's icons stand on its centre line | Desktop, tablet, television (the renders, looked at) |
| AC-UX-30-7 | A phone is unchanged: the bar below, and, on its side, the floating compact rail | Phone (`SidebarLayoutTest`, `NavigationTest`) |
| AC-UX-30-8 | Opening and closing a television's rail costs no more per frame than before, by the same measure on the same machine, and the Fire TV Stick's own frame capture is no worse than B-200's baseline | Television (`SidebarFrameCostTest` on the JVM; the Fire TV is measured on the device) |

## WEB: website

### WEB-01 Website direction

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | The website describes Reflux well and shows it little. |
| Objective | One direction for layout, type, colour and tone, led by the product. |
| Status today | Implemented, needs refinement |
| Evidence | The audit in [WEBSITE-REDESIGN-PLAN.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/WEBSITE-REDESIGN-PLAN.md), section 2 |
| Tests today | `npm test`, `check-layout`, `check-dist`, `check-links` |
| Tests missing | Renders of the new direction |
| Required behaviour | The direction in section 3 of the plan. It shares the application's identity and takes nothing from other companies' sites. |
| Platforms | Web |
| Depends on | Nothing |
| Security and privacy | The strict content policy stays |
| Accessibility | Contrast at AA |
| Performance | The budgets of section 5.9 |
| Complexity | Medium |
| Risk | Medium: taste |
| Priority | P0: for this workstream |
| Decisions open | [D-42](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 9 (Website), workstream 15 (website) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-WEB-01-1** Two pages in the direction are accepted from renders at four widths before the others start.

### WEB-02 Navigation bar

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | The bar holds many equal links. |
| Objective | Four that matter and the rest one step away. |
| Status today | Implemented, needs refinement |
| Evidence | Section 4 of the plan |
| Tests today | Layout check |
| Tests missing | Keyboard, small screens, no script |
| Required behaviour | Four primary links, "More", and a download button that names the visitor's platform without hiding the others. Works without JavaScript. |
| Platforms | Web |
| Depends on | [WEB-01](#web-01-website-direction) |
| Security and privacy | None |
| Accessibility | A real disclosure, Escape closes it |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1 |
| Decisions open | [D-42](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 9 (Website), workstream 15 (website) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-WEB-02-1** Every page is reached by keyboard from the bar at each width, with and without script.

### WEB-03 Home page

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | The first screen says what Reflux is in words. |
| Objective | A visitor understands the product in one look and one scroll. |
| Status today | Implemented, needs refinement |
| Evidence | The present Home is the Beta 3 design |
| Tests today | Layout check |
| Tests missing | The new order |
| Required behaviour | One sentence, the product, the download, then the exploded view and the main abilities, each shown. |
| Platforms | Web |
| Depends on | [WEB-01](#web-01-website-direction), [WEB-05](#web-05-pictures-from-the-real-product) |
| Security and privacy | None |
| Accessibility | One main heading, real text |
| Performance | Largest content within 2.5 s on the plan's test profile |
| Complexity | Medium |
| Risk | Medium |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 9 (Website), workstream 15 (website) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-WEB-03-1** The budgets hold in a production build, measured.

### WEB-04 Exploded view of the interface

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Screenshots do not show how carefully the interface is built. |
| Objective | The real interface comes apart and together as the visitor scrolls. |
| Status today | Missing |
| Evidence | Design, four spikes and alternatives in section 5 of the plan |
| Tests today | None |
| Tests missing | Layers from the real components; the scroll story |
| Required behaviour | Layers rendered from Reflux's own components, separated in depth by the page's scroll, with short captions and the visitor in control. Without support, with reduced motion and on small screens: a complete still. |
| Platforms | Web |
| Depends on | [WEB-01](#web-01-website-direction), [WEB-05](#web-05-pictures-from-the-real-product) |
| Security and privacy | No inline style or script |
| Accessibility | The story is also text in order; nothing is trapped in the scroll |
| Performance | Transform and opacity only; 60 frames on the plan's middle device; weight within the budget |
| Complexity | Very large |
| Risk | High: the most ambitious piece; its spikes decide |
| Priority | P1 |
| Decisions open | Place and length, [D-42](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 9 (Website), workstream 15 (website) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-WEB-04-1** The spikes' results are recorded before the build starts.
- **AC-WEB-04-2** Every layer comes from the application's own render, named by version.
- **AC-WEB-04-3** With motion reduced or script off the section is complete and readable.

### WEB-05 Pictures from the real product

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | The pictures show an older interface. |
| Objective | Every picture is the 1.0 interface, made the same way each time. |
| Status today | Partially implemented |
| Evidence | Captures are made from tests and the demonstration library |
| Tests today | The captures' own runs |
| Tests missing | New screens; a way to renew them all |
| Required behaviour | One command renders each picture at fixed sizes from the demonstration library. Each has its version and source recorded. |
| Platforms | Web, stores |
| Depends on | [WEB-06](#web-06-film-imagery) |
| Security and privacy | No private title, name or address in any picture |
| Accessibility | Real alternative text |
| Performance | Modern formats, right sizes |
| Complexity | Medium |
| Risk | Medium: must wait for a stable interface |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 9 (Website), workstream 15 (website) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-WEB-05-1** Every picture is renewed from the release candidate with one documented command.

### WEB-06 Film imagery

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Sintel's frames frighten, Big Buck Bunny's are awkward and Elephants Dream's faces are disliked. |
| Objective | Films with licences that allow it and frames people like to look at. |
| Status today | Research required |
| Evidence | Section 7 of the plan: candidates and licences |
| Tests today | The credits check of the website |
| Tests missing | Frames chosen by eye; each licence read at its source |
| Required behaviour | Those three are replaced by Tears of Steel, Coffee Run, Cosmos Laundromat, Glass Half, Spring and Caminandes after the licence of each has been read. Every credit stands on the website. |
| Platforms | Web, stores, demonstration library |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | Alternative text |
| Performance | None |
| Complexity | Small |
| Risk | Low |
| Priority | P1 |
| Decisions open | [D-42](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 9 (Website), workstream 15 (website) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-WEB-06-1** No frame of the three films remains, and each used film has its licence, link and credit recorded.

### WEB-07 Feature pages

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | One long page lists everything. |
| Objective | Each main ability has its page, with proof. |
| Status today | Partially implemented |
| Evidence | Section 8 of the plan maps the requested pages to today's routes |
| Tests today | Route and link checks |
| Tests missing | The pages |
| Required behaviour | Library, playback, offline, households, personalisation, notifications. A page is published only when its feature is in the released build. |
| Platforms | Web |
| Depends on | [WEB-01](#web-01-website-direction), [WEB-05](#web-05-pictures-from-the-real-product) |
| Security and privacy | None |
| Accessibility | Headings in order |
| Performance | Budgets per page |
| Complexity | Medium |
| Risk | Medium: promises before facts |
| Priority | P1 |
| Decisions open | [D-42](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 9 (Website), workstream 15 (website) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-WEB-07-1** Each claim on a page leads to a feature whose acceptance is recorded.

### WEB-08 Platform pages

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A Fire TV user and a Linux user read the same text. |
| Objective | One page for each platform: what it does there, how to install, what it cannot do. |
| Status today | Partially implemented |
| Evidence | Download and install sections exist |
| Tests today | Release data checks |
| Tests missing | The pages |
| Required behaviour | Windows, Linux, Android, Android TV and Google TV, Fire TV. Limits are said on the page, the unsigned installer among them. |
| Platforms | Web |
| Depends on | [WEB-01](#web-01-website-direction) |
| Security and privacy | Checksums and how to check them |
| Accessibility | As WEB-07 |
| Performance | As WEB-07 |
| Complexity | Medium |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 9 (Website), workstream 15 (website) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-WEB-08-1** Each page's requirements and limits equal the release documents, checked at build where the data exists.

### WEB-09 Source pages

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A Plex user wants to know what works with Plex. |
| Objective | One page for each source with its real abilities. |
| Status today | Missing |
| Evidence | One section covers all sources today |
| Tests today | None |
| Tests missing | The pages |
| Required behaviour | Local folders, Jellyfin, Plex, SMB, WebDAV, and Emby and DLNA once released. What works, what it needs, what it does not do. Other products' names are used only to say what works with Reflux. |
| Platforms | Web |
| Depends on | [WEB-01](#web-01-website-direction) |
| Security and privacy | None |
| Accessibility | As WEB-07 |
| Performance | As WEB-07 |
| Complexity | Medium |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 9 (Website), workstream 15 (website) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-WEB-09-1** Emby and DLNA pages do not exist in the production build before their features are accepted.

### WEB-10 Downloads, releases and channels

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Four Linux formats, two Windows ones and two stores confuse people. |
| Objective | The right file first, the others in order, and every release's record. |
| Status today | Implemented, needs refinement |
| Evidence | `release-data.mjs` builds the page from published records |
| Tests today | Release data tests |
| Tests missing | The release information file for the application; formats by distribution |
| Required behaviour | The visitor's platform first, with the reason to choose a format. Stable before candidates. The page and UPD-01's file come from one record. |
| Platforms | Web |
| Depends on | [WEB-01](#web-01-website-direction), [UPD-01](#upd-01-release-information-the-application-can-trust) |
| Security and privacy | Checksums and provenance for each file |
| Accessibility | As WEB-07 |
| Performance | None |
| Complexity | Medium |
| Risk | Low |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 9 (Website), workstream 15 (website) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-WEB-10-1** The page and the file never disagree, held by a build check.

### WEB-11 Help and documentation pages

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Setting up a share or fixing a silent film is explained in repository documents. |
| Objective | Answers where people look. |
| Status today | Partially implemented |
| Evidence | A support page exists |
| Tests today | Link check |
| Tests missing | The guides |
| Required behaviour | Getting started, adding each source, playback problems, downloads, profiles, updates, reporting a fault. Short, with the words of the interface. |
| Platforms | Web |
| Depends on | [WEB-07](#web-07-feature-pages) |
| Security and privacy | Never asks for a password, a token or an unredacted log |
| Accessibility | As WEB-07 |
| Performance | As WEB-07 |
| Complexity | Medium |
| Risk | Low |
| Priority | P2 |
| Decisions open | None |
| Plan | Approved. Phase 9 (Website), workstream 15 (website) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-WEB-11-1** Every guide is followed once against the candidate by its own words, and the result recorded.

### WEB-12 Accessible, fast and strict

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A richer website is easily a slower and less accessible one. |
| Objective | Better looks within the same limits. |
| Status today | Implemented, needs refinement |
| Evidence | Strict content policy, static pages, layout checks; a glow and a reveal effect are to go |
| Tests today | The website's four checks |
| Tests missing | Budgets and accessibility as checks that fail |
| Required behaviour | AA contrast, keyboard, reduced motion, no third-party requests, the budgets of the plan. Checks in CI fail on a regression. |
| Platforms | Web |
| Depends on | [WEB-01](#web-01-website-direction) |
| Security and privacy | `script-src 'self'; style-src 'self'` unchanged |
| Accessibility | The requirement itself |
| Performance | The requirement itself |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: for this workstream |
| Decisions open | None |
| Plan | Approved. Phase 9 (Website), workstream 15 (website) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-WEB-12-1** CI fails on a page over budget, an inline style and an accessibility fault of the agreed level.

### WEB-13 Production check and launch

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | A redesign can break addresses people and stores link to. |
| Objective | Every old address works and the launch can be undone. |
| Status today | Missing |
| Evidence | The phases in section 9 of the plan |
| Tests today | Link and route checks |
| Tests missing | The comparison of old and new |
| Required behaviour | Every present address answers or redirects. The privacy and terms addresses used by the stores never change. The release follows the application's, after approval. |
| Platforms | Web |
| Depends on | [WEB-03](#web-03-home-page), [WEB-04](#web-04-exploded-view-of-the-interface), [WEB-08](#web-08-platform-pages), [WEB-10](#web-10-downloads-releases-and-channels), [WEB-12](#web-12-accessible-fast-and-strict) |
| Security and privacy | Headers checked on the deployed site |
| Accessibility | A walk with a screen reader |
| Performance | Measured on the deployed site |
| Complexity | Small |
| Risk | Medium: an outward action |
| Priority | P1 |
| Decisions open | None |
| Plan | Approved. Phase 10 (Convergence), workstream 15 (website) |
| Scope disposition | In 1.0; needs approval for the deployment itself |

Accepted when:

- **AC-WEB-13-1** A list of every present address is checked against the production site with no failure.
- **AC-WEB-13-2** The deployment is approved by the developer, and the way back was tried on a preview.

### WEB-14 The public roadmap

| Field | |
| --- | --- |
| Origin | Programme 2026-12-13 |
| Problem | The website's roadmap shows 1.1 to 1.5 as later releases. |
| Objective | The public page says what the approved scope says. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#web-14)) |
| Evidence | `website/src/roadmap.js` and `routes.js` are website source and were not changed in Stage 1 |
| Tests today | The roadmap test of the website |
| Tests missing | The new wording |
| Required behaviour | One list for 1.0, without dates or promises; later releases are planned separately. Changed in the first approved website change of Stage 2. |
| Platforms | Web |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | None new |
| Performance | None |
| Complexity | Small |
| Risk | Medium: until then the public page and the plan differ |
| Priority | P0: the only public statement that is now out of date |
| Decisions open | None |
| Plan | Approved. Phase 0 (Foundations), workstream 15 (website) |
| Scope disposition | In 1.0; first website change of Stage 2 |

Accepted when:

- **AC-WEB-14-1** `roadmap.js`, the route's description and ROADMAP.md agree, and the website's tests pass.

## SEC: security and privacy

### SEC-01 Credentials of every new source

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | Each new source and account is a new secret. |
| Objective | One way to keep, send and remove secrets. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#sec-01)) |
| Evidence | `ConfigSeal` and the platform stores; a Linux keyring verified in VMs |
| Tests today | Seal and keyring tests |
| Tests missing | Emby tokens, Plex Home users, guest accounts |
| Required behaviour | Every secret is sealed, sent in a header, left out of logs and the support report, and removed with its connection or profile. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | The requirement itself |
| Accessibility | None |
| Performance | None |
| Complexity | Medium |
| Risk | Medium |
| Priority | P0: before the first new source |
| Decisions open | None |
| Plan | Approved. Phase 0 (Foundations), workstream 16 (security, reliability and accessibility) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SEC-01-1** For each kind of connection a test finds its secret in no file, log or report, and removed after sign-out.

### SEC-02 Secrets used in the background

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (background monitoring) |
| Problem | A check without a person in front still needs the sign-ins. |
| Objective | Background work never weakens how secrets are kept. |
| Status today | Missing |
| Evidence | No background process exists |
| Tests today | None |
| Tests missing | Locked keyring, locked device, a profile with a PIN |
| Required behaviour | The worker uses the same stores, writes no copy, and does nothing while they are locked. A PIN guards what is shown, not the check; nothing of that profile is shown. |
| Platforms | All |
| Depends on | [SEC-01](#sec-01-credentials-of-every-new-source) |
| Security and privacy | The requirement itself |
| Accessibility | None |
| Performance | None |
| Complexity | Medium |
| Risk | High: a convenient copy would undo the design |
| Priority | P0: before BG-01 |
| Decisions open | None |
| Plan | Approved. Phase 5 (Background monitoring and notifications), workstream 16 (security, reliability and accessibility) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SEC-02-1** With the store locked, a check ends without a request, a prompt or a "signed out" mark.
- **AC-SEC-02-2** The worker's threat review is written before it ships.

### SEC-03 Integrity of updates

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | An updater runs a downloaded program: the most dangerous thing Reflux would do. |
| Objective | Nothing runs that the signed release information does not name. |
| Status today | Missing |
| Evidence | SHA-256 sums and build provenance exist for people, not for the application |
| Tests today | `release.py` tests |
| Tests missing | The key's procedure, rotation, each attack of the research's table |
| Required behaviour | The signature is checked before the file is read, the hash before it is run. The key's making, keeping, change and loss are written down before the first use. |
| Platforms | Windows, Linux |
| Depends on | [UPD-01](#upd-01-release-information-the-application-can-trust) |
| Security and privacy | The requirement itself; the key is never in CI |
| Accessibility | None |
| Performance | None |
| Complexity | Medium |
| Risk | High |
| Priority | P1: and finished before UPD-03 ships |
| Decisions open | [D-37](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 8 (Updates and distribution), workstream 16 (security, reliability and accessibility) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SEC-03-1** Changed file, changed information, old information, wrong key: each refused by a test.
- **AC-SEC-03-2** A change of key is rehearsed with a test release.

### SEC-04 Input from outside

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 |
| Problem | DLNA descriptions, opened files and links come from strangers. |
| Objective | They are parsed as hostile. |
| Status today | Partially implemented |
| Evidence | Parsers for WebDAV and servers exist with tests; links exist for Watch Next only |
| Tests today | Source parser tests |
| Tests missing | New parsers, links, file hand-over |
| Required behaviour | Limits on size, depth and time; no external entities; addresses on an allow-list; a link names an item and cannot act. The engine gets options from Reflux only. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | The requirement itself |
| Accessibility | None |
| Performance | Limits cost nothing measurable |
| Complexity | Medium |
| Risk | Medium |
| Priority | P0: before SRC-06, SRC-08 and NOTIF-08 |
| Decisions open | None |
| Plan | Approved. Phase 7 (New sources and system integration), workstream 16 (security, reliability and accessibility) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SEC-04-1** A set of hostile inputs for each entry point is refused without a crash, a hang or a request.

### SEC-05 Security and privacy review of 1.0

| Field | |
| --- | --- |
| Origin | V1.0 criteria; developer requirement 2026-12-13 |
| Problem | The last full review was made for a smaller application. |
| Objective | The whole application is reviewed again before the candidate. |
| Status today | Implemented, needs refinement |
| Evidence | SECURITY.md, PRIVACY.md and the audits of RC 1 |
| Tests today | Dependency and licence checks in CI |
| Tests missing | Everything this programme adds |
| Required behaviour | A review of stored data, requests, permissions, dependencies and licences. PRIVACY.md, the stores' declarations and the website say the same thing as the code. |
| Platforms | All |
| Depends on | [SEC-01](#sec-01-credentials-of-every-new-source), [SEC-02](#sec-02-secrets-used-in-the-background), [SEC-03](#sec-03-integrity-of-updates), [SEC-04](#sec-04-input-from-outside) |
| Security and privacy | The requirement itself |
| Accessibility | None |
| Performance | None |
| Complexity | Medium |
| Risk | Medium |
| Priority | P0: a release gate |
| Decisions open | None |
| Plan | Approved. Phase 10 (Convergence), workstream 16 (security, reliability and accessibility) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-SEC-05-1** No open finding of high severity; each other one has a recorded disposition.
- **AC-SEC-05-2** Every new permission and request is in PRIVACY.md and in each store's form.

## QA: qualification

### QA-01 A populated Beta 3 library as a fixture

| Field | |
| --- | --- |
| Origin | Stage 1 research ([TEST-STRATEGY.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/TEST-STRATEGY.md)) |
| Problem | Migrations are tested on small libraries; nobody can prove that a tester's library survives. |
| Objective | One realistic older library that every migration must bring through. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#qa-01)) |
| Evidence | `ProfileMigrationTest`, `MetadataMigrationTest`; no library written by the published Beta 3 is kept |
| Tests today | The same |
| Tests missing | The fixture and its comparison |
| Required behaviour | A library made by the published Beta 3 with several profiles, sources, history, favourites, downloads and settings, without private data. Every schema change must carry it through and compare. |
| Platforms | Windows, Linux, Android |
| Depends on | Nothing |
| Security and privacy | No real title list, address or token |
| Accessibility | None |
| Performance | Also the start of the timing of migrations |
| Complexity | Medium |
| Risk | Low |
| Priority | P0: before the first migration of this programme |
| Decisions open | None |
| Plan | Proposed. Phase 0 (Foundations), workstream 16 (security, reliability and accessibility) |
| Scope disposition | In 1.0 as a prerequisite of approved scope |

Accepted when:

- **AC-QA-01-1** CI migrates the fixture from Beta 3 to the current schema and finds every row expected.

### QA-02 Nothing that worked stops working

| Field | |
| --- | --- |
| Origin | V1.0 criteria; developer requirement 2026-12-13 |
| Problem | A hundred changes over a qualified application. |
| Objective | Regressions are found the day they are made. |
| Status today | Implemented, needs refinement ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#qa-02)) |
| Evidence | CI on every push; the suites and their limits in [TEST-STRATEGY.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/TEST-STRATEGY.md) |
| Tests today | The whole of `./gradlew check` |
| Tests missing | Room for more suites in CI; B-044's intermittent tests; live servers |
| Required behaviour | The plan in [REGRESSION-STRATEGY.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/REGRESSION-STRATEGY.md): each phase ends with the full check, the affected walks and no new intermittent. |
| Platforms | All |
| Depends on | Nothing |
| Security and privacy | None |
| Accessibility | None |
| Performance | CI's shards are near their time limit and need dividing |
| Complexity | Large |
| Risk | Medium |
| Priority | P0 |
| Decisions open | None |
| Plan | Approved. Phase 0 (Foundations), workstream 16 (security, reliability and accessibility) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-QA-02-1** Each phase's results are in VERIFICATION.md with their environment.
- **AC-QA-02-2** No test is weakened, skipped or repeated until it passes to make a phase end.

### QA-03 Qualification on every platform and input

| Field | |
| --- | --- |
| Origin | V1.0 criteria; developer requirement 2026-12-13  (confirmed 2026-12-13) |
| Problem | "Works" must mean on the devices people own. |
| Objective | Evidence for each platform and input, each called what it is. |
| Status today | Partially implemented |
| Evidence | RC 1 qualified its own scope; gaps: no physical Google TV, DualSense, 8BitDo, receiver or HDR display |
| Tests today | The walks in VERIFICATION.md |
| Tests missing | The whole new scope |
| Required behaviour | The matrix in [PLATFORM-QUALIFICATION.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/PLATFORM-QUALIFICATION.md), run on one build. |
| Platforms | Phone, tablet, Windows, Linux, Android TV and Google TV, Fire TV |
| Depends on | [QA-02](#qa-02-nothing-that-worked-stops-working) |
| Security and privacy | None |
| Accessibility | Includes a screen reader on Android and Windows |
| Performance | Includes the measurements of [TEST-STRATEGY.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/TEST-STRATEGY.md) |
| Complexity | Very large |
| Risk | High: time and missing hardware |
| Priority | P0 |
| Decisions open | [D-38](../decisions/DECISIONS.md#beta-4-programme) |
| Plan | Approved. Phase 10 (Convergence), workstream 16 (security, reliability and accessibility) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-QA-03-1** Every cell of the matrix is passed, or has a recorded limit accepted by the developer.
- **AC-QA-03-2** No emulator, VM or container result is called physical.

### QA-04 The seventeen criteria of 1.0

| Field | |
| --- | --- |
| Origin | [V1.0.md](../roadmap/releases/V1.0.md) |
| Problem | A larger scope must not quietly replace the old promises. |
| Objective | All seventeen hold for the enlarged 1.0. |
| Status today | Partially implemented |
| Evidence | Their state before this programme is in V1.0.md |
| Tests today | As each names |
| Tests missing | A second judgement on the final build |
| Required behaviour | Kept as written. Each is judged again on the final candidate, beside the gates of [RELEASE-GATES.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-4.md#gates). |
| Platforms | All |
| Depends on | [QA-03](#qa-03-qualification-on-every-platform-and-input), [SEC-05](#sec-05-security-and-privacy-review-of-10) |
| Security and privacy | Several are about it |
| Accessibility | One is about it |
| Performance | One is about it |
| Complexity | Medium |
| Risk | Medium |
| Priority | P0 |
| Decisions open | None |
| Plan | Approved. Phase 10 (Convergence), workstream 16 (security, reliability and accessibility) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-QA-04-1** Each of the seventeen has its evidence from the final build, or the developer's recorded decision.

### QA-05 Sessions on the phone and the tablet

| Field | |
| --- | --- |
| Origin | Developer requirement 2026-12-13 (requirement group L) |
| Problem | Faults of the start, the search and the layouts were found on real devices and not by tests. |
| Objective | Both devices are used during Stage 2, not only at its end. |
| Status today | Implemented and verified ([evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#qa-05)) |
| Evidence | The last physical runs were made in RC 1 Part 2 (2026-12-07). No device was attached during this stage. |
| Tests today | The instrumented tests of `android/app` |
| Tests missing | The session scripts |
| Required behaviour | A session on a physical phone and a physical tablet at the start of Stage 2 (Beta 3 as it is, for PERF-04) and at the end of each phase that changes Android. The lists of what is checked are in [PLATFORM-QUALIFICATION.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/PLATFORM-QUALIFICATION.md). The debug build stands beside the store build and never replaces it. |
| Platforms | Phone, tablet |
| Depends on | Nothing |
| Security and privacy | The developer's library is not shown in pictures that are kept; the tablet's PIN is never guessed, stored or removed |
| Accessibility | One pass with TalkBack and one with 200 % text in each session |
| Performance | PERF-04's numbers are taken again in each session |
| Complexity | Medium |
| Risk | Medium: depends on the devices being connected |
| Priority | P0 |
| Decisions open | The developer connects the devices |
| Plan | Approved. Phase 0 (Foundations), workstream 13 (Android: phone, tablet and television) |
| Scope disposition | In 1.0 |

Accepted when:

- **AC-QA-05-1** Each phase that changes Android ends with a recorded session on both devices, or with the statement that it did not take place.
- **AC-QA-05-2** Results name device, system version, build and what was not checked.
