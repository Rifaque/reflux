# Dependency map

What has to exist before what, from the "Depends on" field of every record in the [feature inventory](FEATURE-INVENTORY.md). The records were checked together: every dependency names a record, there is no circle, and no feature is placed in an earlier phase than something it needs.

## The main chains

```mermaid
flowchart LR
  subgraph P0[Foundations]
    QA01[QA-01 Beta 3 fixture]
    UPD09[UPD-09 Backup]
    PROF09[PROF-09 Isolation test]
    SEC01[SEC-01 Credentials]
  end
  subgraph P1[Library, sources and speed]
    LIB01[LIB-01 Membership]
    LIB11[LIB-11 Facts]
    LIB07[LIB-07 View model]
    SORT[LIB-03 to 06 Sort and filter]
    PIN[SRC-01 Pinning]
    PAGES[SRC-02 to 04 Pinned pages]
  end
  QA01 --> LIB01
  UPD09 -. before the first migration .-> LIB01
  LIB11 --> SORT
  LIB07 --> SORT
  LIB01 --> SORT
  LIB07 --> PIN --> PAGES
  SORT --> PAGES
  LIB07 --> COLL[LIB-08 to 10 Collections]
  LIB11 --> HOME[HOME-01, 02 Discovery]
  HOME --> HOME3[HOME-03 Sections]
  COLL --> HOME3
  PIN --> HOME3
  LIB01 --> VIS[PROF-02 Source visibility] --> GUEST[PROF-01 Guest]
  PROF09 --> GUEST
  VIS --> PDOWN[PROF-03 Download visibility]
  LIB01 --> SRCN[SRC-05 Emby, SRC-06 DLNA]
  SEC01 --> SRCN
```

```mermaid
flowchart LR
  SEC01[SEC-01 Credentials] --> SEC02[SEC-02 Background secrets] --> BG01[BG-01 Engine]
  LIB01[LIB-01 Membership] --> BG01
  LIB11[LIB-11 Facts] --> BG01
  PERS06[PERS-06 Settings] --> NOTIF06[NOTIF-06 Preferences]
  BG01 --> N1[NOTIF-01 Delivery] --> N2[NOTIF-02 to 05 Events and grouping]
  BG01 --> N7[NOTIF-07 History] --> BG05[BG-05 Televisions]
  BG01 --> AND[BG-02 Android] 
  BG01 --> DESK[BG-03, 04 Windows and Linux]
  NOTIF06 --> AND
  NOTIF06 --> DESK
  DOWN01[DOWN-01 Background downloads] --> N3[NOTIF-03 Download events]
  N1 --> N3
  N1 --> N8[NOTIF-08 Open the right place]
  SRC08[SRC-08 Open with] --> N8
  PLAY14[PLAY-14 Observed capabilities] --> PASS[PLAY-01, 02 Passthrough]
  PLAY14 --> HDR[PLAY-03 HDR]
  PLAY14 --> DISC[PLAY-08 Discs]
  PLAY06[PLAY-06 System controls] --> KEYS[PLAY-05 Media keys]
  PLAY06 --> BGA[PLAY-04 Background audio]
  UPD01[UPD-01 Signed release file] --> UPD02[UPD-02 Check] --> UPD03[UPD-03 Windows]
  UPD01 --> SEC03[SEC-03 Integrity] --> UPD03
  UPD01 --> WEB10[WEB-10 Downloads page]
  PERF01[PERF-01 Measure] --> PERF02[PERF-02 Improve]
```

```mermaid
flowchart LR
  QA05[QA-05 Device sessions] -. numbers .-> PERF04
  PERF04[PERF-04 Measure Android] --> PERF05[PERF-05 Library first] --> D12[DOWN-12 Offline]
  HOME07[HOME-07 Home stays] -. same mechanism .-> PERF05
  LIB11[LIB-11 Dates and facts] --> HOME02[HOME-02 Recently Added]
  LIB11 --> HOME01[HOME-01 Rows] --> HOME06[HOME-06 Hero]
  LIB07[LIB-07 View model] --> UX26[UX-26 Controls by form factor]
  SRC01[SRC-01 Pins] --> SRC11[SRC-11 Folders]
  LIB12[LIB-12 Classification] --> SRC11
  SEARCH01[SEARCH-01 At once] --> SEARCH02[SEARCH-02 Suggestions] --> SEARCH05[SEARCH-05 Beyond the library]
  SEARCH01 --> SEARCH04[SEARCH-04 Forgiving]
  LIB11 --> DETAIL02[DETAIL-02 More like this]
  LIB08[LIB-08 Collections] --> DETAIL02
  DOWN01[DOWN-01 Background downloads] --> DOWN10[DOWN-10 Rules] --> DOWN08[DOWN-08 Next episodes]
```

## What everything waits for

| Feature | Directly needed by |
| --- | --- |
| [LIB-07](FEATURE-INVENTORY.md#lib-07-combined-filters-clearing-and-persistence) Combined filters, clearing and persistence | 11: LIB-03, LIB-04, LIB-05, LIB-06, LIB-08, LIB-10, SRC-01, DOWN-03, DOWN-12, PERS-01, UX-26 |
| [LIB-11](FEATURE-INVENTORY.md#lib-11-truthful-library-facts) Truthful library facts | 11: LIB-03, LIB-04, LIB-05, LIB-06, HOME-01, HOME-02, SEARCH-04, DETAIL-02, BG-01, PERS-02, UX-02 |
| [PERS-06](FEATURE-INVENTORY.md#pers-06-settings-structure-and-search) Settings: structure and search | 9: NOTIF-06, PROF-04, PROF-05, PROF-07, PERS-01, PERS-03, PERS-04, PERS-05, UPD-02 |
| [LIB-01](FEATURE-INVENTORY.md#lib-01-multi-library-membership) Multi-library membership | 8: LIB-02, LIB-05, LIB-06, SRC-05, SRC-06, PLAY-07, BG-01, PROF-02 |
| [DOWN-03](FEATURE-INVENTORY.md#down-03-downloads-page-grid-first) Downloads page: grid first | 8: DOWN-04, DOWN-05, DOWN-06, DOWN-07, DOWN-09, DOWN-11, DOWN-12, PROF-03 |
| [UX-16](FEATURE-INVENTORY.md#ux-16-components-refined-not-replaced) Components refined, not replaced | 8: DETAIL-01, DETAIL-04, DETAIL-05, UX-17, UX-18, UX-19, UX-20, UX-25 |
| [WEB-01](FEATURE-INVENTORY.md#web-01-website-direction) Website direction | 8: WEB-02, WEB-03, WEB-04, WEB-07, WEB-08, WEB-09, WEB-10, WEB-12 |
| [BG-01](FEATURE-INVENTORY.md#bg-01-background-engine) Background engine | 7: BG-02, BG-03, BG-04, BG-05, BG-06, NOTIF-01, NOTIF-07 |
| [SRC-01](FEATURE-INVENTORY.md#src-01-pin-sources-and-libraries-to-the-sidebar) Pin sources and libraries to the sidebar | 6: LIB-02, SRC-02, SRC-03, SRC-11, SRC-12, HOME-03 |
| [PLAY-14](FEATURE-INVENTORY.md#play-14-truthful-capability-reporting) Truthful capability reporting | 6: PLAY-01, PLAY-02, PLAY-03, PLAY-08, PLAY-13, PERS-04 |
| [UPD-01](FEATURE-INVENTORY.md#upd-01-release-information-the-application-can-trust) Release information the application can trust | 6: UPD-02, UPD-03, UPD-07, UPD-08, WEB-10, SEC-03 |
| [UX-06](FEATURE-INVENTORY.md#ux-06-wrong-pin-and-password-and-undo) Wrong PIN and password, and undo | 5: LIB-09, DOWN-04, PROF-07, UX-03, UX-07 |
| [SEC-01](FEATURE-INVENTORY.md#sec-01-credentials-of-every-new-source) Credentials of every new source | 5: SRC-05, SRC-07, LINUX-01, SEC-02, SEC-05 |
| [QA-01](FEATURE-INVENTORY.md#qa-01-a-populated-beta-3-library-as-a-fixture) A populated Beta 3 library as a fixture | 5: LIB-01, LIB-12, DOWN-01, PROF-09, UPD-09 |
| [LIB-08](FEATURE-INVENTORY.md#lib-08-browse-collections) Browse collections | 4: LIB-09, LIB-10, HOME-03, DETAIL-02 |
| [HOME-01](FEATURE-INVENTORY.md#home-01-discovery-rows) Discovery rows | 4: HOME-03, HOME-05, HOME-06, SEARCH-02 |
| [NOTIF-01](FEATURE-INVENTORY.md#notif-01-notification-delivery-and-form) Notification delivery and form | 4: NOTIF-02, NOTIF-03, NOTIF-04, NOTIF-08 |
| [PROF-02](FEATURE-INVENTORY.md#prof-02-sources-per-profile) Sources per profile | 4: PROF-01, PROF-03, PROF-06, PROF-08 |
| [UPD-02](FEATURE-INVENTORY.md#upd-02-check-and-notice) Check and notice | 4: UPD-03, UPD-04, UPD-07, UPD-11 |
| [UX-14](FEATURE-INVENTORY.md#ux-14-one-set-of-motion-rules) One set of motion rules | 4: HOME-06, UX-16, UX-21, UX-24 |
| [NOTIF-06](FEATURE-INVENTORY.md#notif-06-notification-preferences) Notification preferences | 3: BG-02, BG-03, BG-04 |
| [DOWN-01](FEATURE-INVENTORY.md#down-01-downloads-continue-in-the-background-on-android) Downloads continue in the background on Android | 3: NOTIF-03, DOWN-08, DOWN-10 |
| [UPD-09](FEATURE-INVENTORY.md#upd-09-recovery-backup-before-the-library-changes) Recovery: backup before the library changes | 3: DOWN-11, UPD-03, UPD-08 |
| [WEB-05](FEATURE-INVENTORY.md#web-05-pictures-from-the-real-product) Pictures from the real product | 3: WEB-03, WEB-04, WEB-07 |
| [SEC-04](FEATURE-INVENTORY.md#sec-04-input-from-outside) Input from outside | 3: SRC-06, SEARCH-05, SEC-05 |

## Dependencies outside the code

| What | Needed by | State on 2026-12-13 |
| --- | --- | --- |
| An audio receiver | PLAY-01, PLAY-02 | None ([D-38](DECISIONS.md#pending-decisions)) |
| An HDR display on Windows | PLAY-03 | None recorded (D-38) |
| An 8BitDo controller and a DualSense | LINUX-03, QA-03 | None to test with (D-38) |
| A physical Google TV device and remote | QA-03, criteria 7 and 12 | None (D-38) |
| An Emby server and Emby's terms | SRC-05 | Neither checked ([D-31](DECISIONS.md#pending-decisions)) |
| Plex's Home endpoints | SRC-07 | Known from community clients only (D-31) |
| Another libmpv build for Windows | PLAY-08 | The licence decision of 2026-11-19 keeps the present one ([D-26](DECISIONS.md#pending-decisions)) |
| The Nothing Phone (2a) and the Xiaomi Pad 7, connected | QA-05, PERF-04, and every phase that changes Android | The developer connects them during Stage 2 |
| A catalogue whose terms allow it | SEARCH-05 | Trakt's terms were not readable on 2026-12-13; TMDB is free for non-commercial use only ([D-52](DECISIONS.md#pending-decisions)) |
| A signing route | WIN-02, comfort of UPD-03 | G-WIN open ([D-41](DECISIONS.md#pending-decisions)) |
| The stores' reviews, for a foreground service and new permissions | DOWN-01, PLAY-04, SRC-10 | To be declared with the build |
| Film licences | WEB-06 | To be read at each source ([D-42](DECISIONS.md#pending-decisions)) |

## All records by phase

| Phase | Feature | Depends on |
| --- | --- | --- |
| 0 | [SRC-09](FEATURE-INVENTORY.md#src-09-casting-reassessment) Casting reassessment | Nothing |
| 0 | [PROF-09](FEATURE-INVENTORY.md#prof-09-isolation-between-profiles-proven) Isolation between profiles, proven | QA-01 |
| 0 | [UPD-09](FEATURE-INVENTORY.md#upd-09-recovery-backup-before-the-library-changes) Recovery: backup before the library changes | QA-01 |
| 0 | [UPD-12](FEATURE-INVENTORY.md#upd-12-a-release-line-for-beta-4) A release line for Beta 4 | Nothing |
| 0 | [PERF-01](FEATURE-INVENTORY.md#perf-01-measure-the-windows-start) Measure the Windows start | Nothing |
| 0 | [PERF-04](FEATURE-INVENTORY.md#perf-04-measure-androids-start-and-home) Measure Android's start and Home | Nothing |
| 0 | [WIN-01](FEATURE-INVENTORY.md#win-01-arrow-keys-that-stop-seeking-during-playback) Arrow keys that stop seeking during playback | Nothing |
| 0 | [LINUX-02](FEATURE-INVENTORY.md#linux-02-flatpak-evaluation) Flatpak evaluation | Nothing |
| 0 | [UX-22](FEATURE-INVENTORY.md#ux-22-principles-as-a-check-not-a-poster) Principles as a check, not a poster | Nothing |
| 0 | [WEB-14](FEATURE-INVENTORY.md#web-14-the-public-roadmap) The public roadmap | Nothing |
| 0 | [SEC-01](FEATURE-INVENTORY.md#sec-01-credentials-of-every-new-source) Credentials of every new source | Nothing |
| 0 | [QA-01](FEATURE-INVENTORY.md#qa-01-a-populated-beta-3-library-as-a-fixture) A populated Beta 3 library as a fixture | Nothing |
| 0 | [QA-02](FEATURE-INVENTORY.md#qa-02-nothing-that-worked-stops-working) Nothing that worked stops working | Nothing |
| 0 | [QA-05](FEATURE-INVENTORY.md#qa-05-sessions-on-the-phone-and-the-tablet) Sessions on the phone and the tablet | Nothing |
| 1 | [LIB-01](FEATURE-INVENTORY.md#lib-01-multi-library-membership) Multi-library membership | QA-01 |
| 1 | [LIB-02](FEATURE-INVENTORY.md#lib-02-server-libraries-in-the-main-navigation) Server libraries in the main navigation | LIB-01, SRC-01 |
| 1 | [LIB-03](FEATURE-INVENTORY.md#lib-03-sort-movies) Sort Movies | LIB-07, LIB-11 |
| 1 | [LIB-04](FEATURE-INVENTORY.md#lib-04-sort-shows) Sort Shows | LIB-07, LIB-11 |
| 1 | [LIB-05](FEATURE-INVENTORY.md#lib-05-filter-movies) Filter Movies | LIB-01, LIB-07, LIB-11 |
| 1 | [LIB-06](FEATURE-INVENTORY.md#lib-06-filter-shows) Filter Shows | LIB-01, LIB-07, LIB-11 |
| 1 | [LIB-07](FEATURE-INVENTORY.md#lib-07-combined-filters-clearing-and-persistence) Combined filters, clearing and persistence | Nothing |
| 1 | [LIB-11](FEATURE-INVENTORY.md#lib-11-truthful-library-facts) Truthful library facts | Nothing |
| 1 | [LIB-12](FEATURE-INVENTORY.md#lib-12-films-and-shows-in-untidy-folders) Films and shows in untidy folders | QA-01 |
| 1 | [SRC-01](FEATURE-INVENTORY.md#src-01-pin-sources-and-libraries-to-the-sidebar) Pin sources and libraries to the sidebar | LIB-07 |
| 1 | [SRC-02](FEATURE-INVENTORY.md#src-02-pinned-page-for-films-only) Pinned page for films only | SRC-01, LIB-03, LIB-05 |
| 1 | [SRC-03](FEATURE-INVENTORY.md#src-03-pinned-page-for-shows-only) Pinned page for shows only | SRC-01, LIB-04, LIB-06 |
| 1 | [SRC-04](FEATURE-INVENTORY.md#src-04-pinned-page-with-films-and-shows) Pinned page with films and shows | SRC-02, SRC-03 |
| 1 | [SRC-11](FEATURE-INVENTORY.md#src-11-folders-as-pages-and-pins) Folders as pages and pins | SRC-01, LIB-12 |
| 1 | [SRC-12](FEATURE-INVENTORY.md#src-12-source-library-folder-and-collection-told-apart) Source, library, folder and collection told apart | SRC-01 |
| 1 | [HOME-07](FEATURE-INVENTORY.md#home-07-home-stays-where-it-was) Home stays where it was | Nothing |
| 1 | [SEARCH-01](FEATURE-INVENTORY.md#search-01-search-ready-at-once) Search ready at once | Nothing |
| 1 | [PERF-05](FEATURE-INVENTORY.md#perf-05-a-start-that-shows-the-library-first) A start that shows the library first | PERF-04 |
| 1 | [UX-23](FEATURE-INVENTORY.md#ux-23-one-language-for-loading) One language for loading | Nothing |
| 1 | [UX-26](FEATURE-INVENTORY.md#ux-26-sorting-and-filtering-for-each-kind-of-screen) Sorting and filtering for each kind of screen | LIB-07 |
| 2 | [SEARCH-03](FEATURE-INVENTORY.md#search-03-the-search-field-stays-in-reach) The search field stays in reach | Nothing |
| 2 | [SEARCH-06](FEATURE-INVENTORY.md#search-06-search-on-a-phone) Search on a phone | SEARCH-03, UX-26 |
| 2 | [DETAIL-03](FEATURE-INVENTORY.md#detail-03-faces-that-fit) Faces that fit | Nothing |
| 2 | [PERS-06](FEATURE-INVENTORY.md#pers-06-settings-structure-and-search) Settings: structure and search | UX-22 |
| 2 | [UX-01](FEATURE-INVENTORY.md#ux-01-sidebar-that-collapses-as-one-movement) Sidebar that collapses as one movement | Nothing |
| 2 | [UX-02](FEATURE-INVENTORY.md#ux-02-marking-as-watched) Marking as watched | LIB-11, UX-04 |
| 2 | [UX-03](FEATURE-INVENTORY.md#ux-03-adding-to-and-removing-from-favourites) Adding to and removing from favourites | UX-04, UX-06 |
| 2 | [UX-04](FEATURE-INVENTORY.md#ux-04-icons-that-change-instead-of-being-replaced) Icons that change instead of being replaced | Nothing |
| 2 | [UX-05](FEATURE-INVENTORY.md#ux-05-pressed-buttons-scale-to-097) Pressed buttons scale to 0.97 | Nothing |
| 2 | [UX-06](FEATURE-INVENTORY.md#ux-06-wrong-pin-and-password-and-undo) Wrong PIN and password, and undo | Nothing |
| 2 | [UX-07](FEATURE-INVENTORY.md#ux-07-fields-that-explain-what-is-wrong) Fields that explain what is wrong | UX-06 |
| 2 | [UX-08](FEATURE-INVENTORY.md#ux-08-text-that-dissolves-when-cleared) Text that dissolves when cleared | Nothing |
| 2 | [UX-09](FEATURE-INVENTORY.md#ux-09-steppers-whose-value-slides) Steppers whose value slides | Nothing |
| 2 | [UX-10](FEATURE-INVENTORY.md#ux-10-accordions-that-open-smoothly) Accordions that open smoothly | Nothing |
| 2 | [UX-11](FEATURE-INVENTORY.md#ux-11-tooltips-that-learn) Tooltips that learn | Nothing |
| 2 | [UX-12](FEATURE-INVENTORY.md#ux-12-appearance-changes-without-a-wave-of-animation) Appearance changes without a wave of animation | Nothing |
| 2 | [UX-13](FEATURE-INVENTORY.md#ux-13-rows-that-resist-at-their-ends) Rows that resist at their ends | Nothing |
| 2 | [UX-14](FEATURE-INVENTORY.md#ux-14-one-set-of-motion-rules) One set of motion rules | Nothing |
| 2 | [UX-15](FEATURE-INVENTORY.md#ux-15-no-jumps-and-no-accidental-overflow) No jumps and no accidental overflow | Nothing |
| 2 | [UX-16](FEATURE-INVENTORY.md#ux-16-components-refined-not-replaced) Components refined, not replaced | UX-14 |
| 2 | [UX-17](FEATURE-INVENTORY.md#ux-17-typography-and-spacing) Typography and spacing | UX-16 |
| 2 | [UX-18](FEATURE-INVENTORY.md#ux-18-colour-and-depth) Colour and depth | UX-16 |
| 2 | [UX-19](FEATURE-INVENTORY.md#ux-19-empty-loading-and-error-states) Empty, loading and error states | UX-16 |
| 2 | [UX-24](FEATURE-INVENTORY.md#ux-24-movement-between-pages) Movement between pages | UX-14 |
| 2 | [UX-25](FEATURE-INVENTORY.md#ux-25-a-phone-interface-of-its-own) A phone interface of its own | UX-16, UX-17 |
| 2 | [UX-27](FEATURE-INVENTORY.md#ux-27-the-systems-bars-on-android) The system's bars on Android | Nothing |
| 2 | [UX-28](FEATURE-INVENTORY.md#ux-28-plain-pages-for-lists) Plain pages for lists | UX-18 |
| 3 | [LIB-08](FEATURE-INVENTORY.md#lib-08-browse-collections) Browse collections | LIB-07 |
| 3 | [LIB-09](FEATURE-INVENTORY.md#lib-09-manage-collections) Manage collections | LIB-08, UX-06 |
| 3 | [LIB-10](FEATURE-INVENTORY.md#lib-10-smart-collections) Smart collections | LIB-07, LIB-08 |
| 3 | [HOME-01](FEATURE-INVENTORY.md#home-01-discovery-rows) Discovery rows | LIB-11 |
| 3 | [HOME-02](FEATURE-INVENTORY.md#home-02-recently-added-that-means-something) Recently Added that means something | LIB-11 |
| 3 | [HOME-03](FEATURE-INVENTORY.md#home-03-customisable-home-sections) Customisable Home sections | HOME-01, LIB-08, SRC-01 |
| 3 | [HOME-04](FEATURE-INVENTORY.md#home-04-a-home-layout-for-each-profile) A Home layout for each profile | HOME-03 |
| 3 | [HOME-05](FEATURE-INVENTORY.md#home-05-rows-that-explain-themselves) Rows that explain themselves | HOME-01 |
| 3 | [HOME-06](FEATURE-INVENTORY.md#home-06-hero-selection-movement-and-size) Hero: selection, movement and size | HOME-01, UX-14 |
| 3 | [HOME-08](FEATURE-INVENTORY.md#home-08-home-for-each-form-factor) Home for each form factor | HOME-03, UX-25 |
| 3 | [SEARCH-02](FEATURE-INVENTORY.md#search-02-suggestions-worth-choosing) Suggestions worth choosing | SEARCH-01, LIB-05, HOME-01 |
| 3 | [SEARCH-04](FEATURE-INVENTORY.md#search-04-search-that-forgives) Search that forgives | LIB-11, SEARCH-01 |
| 3 | [DETAIL-01](FEATURE-INVENTORY.md#detail-01-details-page-order-and-actions) Details page: order and actions | UX-02, UX-03, UX-16 |
| 3 | [DETAIL-02](FEATURE-INVENTORY.md#detail-02-more-like-this) More like this | LIB-08, LIB-11 |
| 3 | [DETAIL-04](FEATURE-INVENTORY.md#detail-04-episodes-on-a-phone) Episodes on a phone | UX-16, UX-25 |
| 3 | [DETAIL-05](FEATURE-INVENTORY.md#detail-05-changing-the-season) Changing the season | UX-16 |
| 4 | [DOWN-01](FEATURE-INVENTORY.md#down-01-downloads-continue-in-the-background-on-android) Downloads continue in the background on Android | QA-01 |
| 4 | [DOWN-02](FEATURE-INVENTORY.md#down-02-downloading-indicator-in-the-navigation) Downloading indicator in the navigation | UX-01, UX-22 |
| 4 | [DOWN-03](FEATURE-INVENTORY.md#down-03-downloads-page-grid-first) Downloads page: grid first | LIB-07, UX-19 |
| 4 | [DOWN-04](FEATURE-INVENTORY.md#down-04-queue-pause-resume-cancel-retry-order) Queue: pause, resume, cancel, retry, order | DOWN-03, UX-06 |
| 4 | [DOWN-05](FEATURE-INVENTORY.md#down-05-failed-completed-storage-and-destination) Failed, completed, storage and destination | DOWN-03 |
| 4 | [DOWN-06](FEATURE-INVENTORY.md#down-06-several-versions-and-duplicates) Several versions and duplicates | DOWN-03 |
| 4 | [DOWN-07](FEATURE-INVENTORY.md#down-07-shows-by-season) Shows by season | DOWN-03 |
| 4 | [DOWN-08](FEATURE-INVENTORY.md#down-08-keep-the-next-episodes-ready) Keep the next episodes ready | DOWN-01, DOWN-10 |
| 4 | [DOWN-09](FEATURE-INVENTORY.md#down-09-what-happens-to-finished-copies) What happens to finished copies | DOWN-03, UX-02 |
| 4 | [DOWN-10](FEATURE-INVENTORY.md#down-10-rules-for-network-battery-and-space) Rules for network, battery and space | DOWN-01 |
| 4 | [DOWN-11](FEATURE-INVENTORY.md#down-11-is-the-copy-still-the-right-one) Is the copy still the right one? | DOWN-03, UPD-09 |
| 4 | [DOWN-12](FEATURE-INVENTORY.md#down-12-offline-that-explains-itself) Offline that explains itself | LIB-07, DOWN-03, PERF-05 |
| 4 | [PROF-01](FEATURE-INVENTORY.md#prof-01-guest-mode) Guest mode | PROF-02, PROF-09 |
| 4 | [PROF-02](FEATURE-INVENTORY.md#prof-02-sources-per-profile) Sources per profile | LIB-01 |
| 4 | [PROF-03](FEATURE-INVENTORY.md#prof-03-downloads-per-profile) Downloads per profile | PROF-02, DOWN-03 |
| 4 | [PROF-04](FEATURE-INVENTORY.md#prof-04-playback-preferences-per-profile) Playback preferences per profile | PERS-06 |
| 4 | [PROF-05](FEATURE-INVENTORY.md#prof-05-interface-preferences-per-profile) Interface preferences per profile | PERS-06 |
| 4 | [PROF-06](FEATURE-INVENTORY.md#prof-06-better-profile-switching) Better profile switching | PROF-02 |
| 4 | [PROF-07](FEATURE-INVENTORY.md#prof-07-pin-and-privacy) PIN and privacy | PERS-06, UX-06 |
| 4 | [PROF-08](FEATURE-INVENTORY.md#prof-08-parental-controls-research) Parental controls research | PROF-02, PROF-07 |
| 4 | [PROF-10](FEATURE-INVENTORY.md#prof-10-shared-devices) Shared devices | PROF-06, PROF-07 |
| 4 | [PERS-01](FEATURE-INVENTORY.md#pers-01-library-presentation) Library presentation | LIB-07, PERS-06 |
| 4 | [PERS-02](FEATURE-INVENTORY.md#pers-02-artwork-preferences) Artwork preferences | LIB-11 |
| 5 | [BG-01](FEATURE-INVENTORY.md#bg-01-background-engine) Background engine | LIB-01, LIB-11, SEC-02 |
| 5 | [BG-02](FEATURE-INVENTORY.md#bg-02-background-checks-on-android) Background checks on Android | BG-01, NOTIF-06 |
| 5 | [BG-03](FEATURE-INVENTORY.md#bg-03-background-checks-on-windows) Background checks on Windows | BG-01, NOTIF-06 |
| 5 | [BG-04](FEATURE-INVENTORY.md#bg-04-background-checks-on-linux) Background checks on Linux | BG-01, NOTIF-06 |
| 5 | [BG-05](FEATURE-INVENTORY.md#bg-05-new-media-on-televisions) New media on televisions | BG-01, NOTIF-07 |
| 5 | [BG-06](FEATURE-INVENTORY.md#bg-06-cheap-change-signals-for-each-source) Cheap change signals for each source | BG-01 |
| 5 | [NOTIF-01](FEATURE-INVENTORY.md#notif-01-notification-delivery-and-form) Notification delivery and form | BG-01 |
| 5 | [NOTIF-02](FEATURE-INVENTORY.md#notif-02-episode-film-season-and-library-events) Episode, film, season and library events | NOTIF-01 |
| 5 | [NOTIF-03](FEATURE-INVENTORY.md#notif-03-download-events) Download events | NOTIF-01, DOWN-01 |
| 5 | [NOTIF-04](FEATURE-INVENTORY.md#notif-04-source-unavailable-and-restored) Source unavailable and restored | NOTIF-01 |
| 5 | [NOTIF-05](FEATURE-INVENTORY.md#notif-05-grouping-and-no-duplicates) Grouping and no duplicates | NOTIF-02 |
| 5 | [NOTIF-06](FEATURE-INVENTORY.md#notif-06-notification-preferences) Notification preferences | PERS-06 |
| 5 | [NOTIF-07](FEATURE-INVENTORY.md#notif-07-whats-new-notification-history) What's new: notification history | BG-01 |
| 5 | [SEC-02](FEATURE-INVENTORY.md#sec-02-secrets-used-in-the-background) Secrets used in the background | SEC-01 |
| 6 | [PLAY-01](FEATURE-INVENTORY.md#play-01-audio-passthrough-on-windows-and-linux) Audio passthrough on Windows and Linux | PLAY-14 |
| 6 | [PLAY-02](FEATURE-INVENTORY.md#play-02-audio-passthrough-on-android-and-televisions) Audio passthrough on Android and televisions | PLAY-14 |
| 6 | [PLAY-03](FEATURE-INVENTORY.md#play-03-hdr-output-on-the-desktop) HDR output on the desktop | PLAY-14 |
| 6 | [PLAY-04](FEATURE-INVENTORY.md#play-04-background-audio-on-android) Background audio on Android | PLAY-06 |
| 6 | [PLAY-05](FEATURE-INVENTORY.md#play-05-desktop-media-keys) Desktop media keys | PLAY-06 |
| 6 | [PLAY-06](FEATURE-INVENTORY.md#play-06-system-media-controls) System media controls | Nothing |
| 6 | [PLAY-07](FEATURE-INVENTORY.md#play-07-multi-part-films) Multi-part films | LIB-01 |
| 6 | [PLAY-08](FEATURE-INVENTORY.md#play-08-disc-structures) Disc structures | PLAY-14 |
| 6 | [PLAY-09](FEATURE-INVENTORY.md#play-09-picture-controls) Picture controls | Nothing |
| 6 | [PLAY-10](FEATURE-INVENTORY.md#play-10-chapter-navigation) Chapter navigation | Nothing |
| 6 | [PLAY-11](FEATURE-INVENTORY.md#play-11-audio-track-selection) Audio-track selection | PROF-04 |
| 6 | [PLAY-12](FEATURE-INVENTORY.md#play-12-video-track-selection) Video-track selection | Nothing |
| 6 | [PLAY-13](FEATURE-INVENTORY.md#play-13-playback-speed) Playback speed | PLAY-14 |
| 6 | [PLAY-14](FEATURE-INVENTORY.md#play-14-truthful-capability-reporting) Truthful capability reporting | Nothing |
| 6 | [PLAY-15](FEATURE-INVENTORY.md#play-15-seek-bar-space-and-control-density) Seek-bar space and control density | Nothing |
| 6 | [SUB-01](FEATURE-INVENTORY.md#sub-01-subtitle-background) Subtitle background | Nothing |
| 6 | [SUB-02](FEATURE-INVENTORY.md#sub-02-subtitle-size) Subtitle size | Nothing |
| 6 | [SUB-03](FEATURE-INVENTORY.md#sub-03-subtitle-position-delay-and-kinds) Subtitle position, delay and kinds | Nothing |
| 6 | [SUB-04](FEATURE-INVENTORY.md#sub-04-subtitles-and-the-controls) Subtitles and the controls | Nothing |
| 6 | [PERS-04](FEATURE-INVENTORY.md#pers-04-advanced-playback-preferences) Advanced playback preferences | PERS-06, PLAY-14 |
| 7 | [SRC-05](FEATURE-INVENTORY.md#src-05-emby) Emby | LIB-01, SEC-01 |
| 7 | [SRC-06](FEATURE-INVENTORY.md#src-06-dlna) DLNA | LIB-01, SEC-04 |
| 7 | [SRC-07](FEATURE-INVENTORY.md#src-07-plex-home-managed-users) Plex Home managed users | SEC-01 |
| 7 | [SRC-08](FEATURE-INVENTORY.md#src-08-open-with-reflux) Open with Reflux | Nothing |
| 7 | [SRC-10](FEATURE-INVENTORY.md#src-10-access-to-the-local-network-on-android-17) Access to the local network on Android 17 | Nothing |
| 7 | [SEARCH-05](FEATURE-INVENTORY.md#search-05-beyond-ones-own-library) Beyond one's own library | SEARCH-02, SEC-04 |
| 7 | [NOTIF-08](FEATURE-INVENTORY.md#notif-08-notifications-open-the-right-place) Notifications open the right place | NOTIF-01, SRC-08 |
| 7 | [PERS-03](FEATURE-INVENTORY.md#pers-03-keyboard-shortcuts-of-ones-own) Keyboard shortcuts of one's own | PERS-06, WIN-01 |
| 7 | [PERS-05](FEATURE-INVENTORY.md#pers-05-how-the-application-behaves) How the application behaves | PERS-06 |
| 7 | [PERF-02](FEATURE-INVENTORY.md#perf-02-improve-the-start) Improve the start | PERF-01 |
| 7 | [PERF-03](FEATURE-INVENTORY.md#perf-03-smooth-window-resizing) Smooth window resizing | Nothing |
| 7 | [LINUX-01](FEATURE-INVENTORY.md#linux-01-lasting-sign-ins-without-a-secret-service) Lasting sign-ins without a Secret Service | SEC-01 |
| 7 | [SEC-04](FEATURE-INVENTORY.md#sec-04-input-from-outside) Input from outside | Nothing |
| 8 | [UPD-01](FEATURE-INVENTORY.md#upd-01-release-information-the-application-can-trust) Release information the application can trust | Nothing |
| 8 | [UPD-02](FEATURE-INVENTORY.md#upd-02-check-and-notice) Check and notice | UPD-01, PERS-06 |
| 8 | [UPD-03](FEATURE-INVENTORY.md#upd-03-updating-on-windows) Updating on Windows | UPD-01, UPD-02, UPD-09, SEC-03 |
| 8 | [UPD-04](FEATURE-INVENTORY.md#upd-04-updating-on-linux) Updating on Linux | UPD-02 |
| 8 | [UPD-05](FEATURE-INVENTORY.md#upd-05-updating-through-google-play) Updating through Google Play | UPD-10 |
| 8 | [UPD-06](FEATURE-INVENTORY.md#upd-06-updating-through-the-amazon-appstore) Updating through the Amazon Appstore | UPD-10 |
| 8 | [UPD-07](FEATURE-INVENTORY.md#upd-07-release-channels) Release channels | UPD-01, UPD-02 |
| 8 | [UPD-08](FEATURE-INVENTORY.md#upd-08-kinds-of-update) Kinds of update | UPD-01, UPD-09 |
| 8 | [UPD-10](FEATURE-INVENTORY.md#upd-10-what-changed) What changed | Nothing |
| 8 | [UPD-11](FEATURE-INVENTORY.md#upd-11-security-critical-updates) Security-critical updates | UPD-02 |
| 8 | [WIN-02](FEATURE-INVENTORY.md#win-02-a-windows-build-people-can-trust) A Windows build people can trust | Nothing |
| 8 | [SEC-03](FEATURE-INVENTORY.md#sec-03-integrity-of-updates) Integrity of updates | UPD-01 |
| 9 | [WEB-01](FEATURE-INVENTORY.md#web-01-website-direction) Website direction | Nothing |
| 9 | [WEB-02](FEATURE-INVENTORY.md#web-02-navigation-bar) Navigation bar | WEB-01 |
| 9 | [WEB-03](FEATURE-INVENTORY.md#web-03-home-page) Home page | WEB-01, WEB-05 |
| 9 | [WEB-04](FEATURE-INVENTORY.md#web-04-exploded-view-of-the-interface) Exploded view of the interface | WEB-01, WEB-05 |
| 9 | [WEB-05](FEATURE-INVENTORY.md#web-05-pictures-from-the-real-product) Pictures from the real product | WEB-06 |
| 9 | [WEB-06](FEATURE-INVENTORY.md#web-06-film-imagery) Film imagery | Nothing |
| 9 | [WEB-07](FEATURE-INVENTORY.md#web-07-feature-pages) Feature pages | WEB-01, WEB-05 |
| 9 | [WEB-08](FEATURE-INVENTORY.md#web-08-platform-pages) Platform pages | WEB-01 |
| 9 | [WEB-09](FEATURE-INVENTORY.md#web-09-source-pages) Source pages | WEB-01 |
| 9 | [WEB-10](FEATURE-INVENTORY.md#web-10-downloads-releases-and-channels) Downloads, releases and channels | WEB-01, UPD-01 |
| 9 | [WEB-11](FEATURE-INVENTORY.md#web-11-help-and-documentation-pages) Help and documentation pages | WEB-07 |
| 9 | [WEB-12](FEATURE-INVENTORY.md#web-12-accessible-fast-and-strict) Accessible, fast and strict | WEB-01 |
| 10 | [LINUX-03](FEATURE-INVENTORY.md#linux-03-8bitdo-controllers-on-linux) 8BitDo controllers on Linux | Nothing |
| 10 | [UX-20](FEATURE-INVENTORY.md#ux-20-everything-by-keyboard) Everything by keyboard | UX-16 |
| 10 | [UX-21](FEATURE-INVENTORY.md#ux-21-focus-and-assistive-technology-during-movement) Focus and assistive technology during movement | UX-14 |
| 10 | [WEB-13](FEATURE-INVENTORY.md#web-13-production-check-and-launch) Production check and launch | WEB-03, WEB-04, WEB-08, WEB-10, WEB-12 |
| 10 | [SEC-05](FEATURE-INVENTORY.md#sec-05-security-and-privacy-review-of-10) Security and privacy review of 1.0 | SEC-01, SEC-02, SEC-03, SEC-04 |
| 10 | [QA-03](FEATURE-INVENTORY.md#qa-03-qualification-on-every-platform-and-input) Qualification on every platform and input | QA-02 |
| 10 | [QA-04](FEATURE-INVENTORY.md#qa-04-the-seventeen-criteria-of-10) The seventeen criteria of 1.0 | QA-03, SEC-05 |
