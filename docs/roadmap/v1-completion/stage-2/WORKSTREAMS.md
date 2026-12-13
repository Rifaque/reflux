# Workstreams

Eighteen areas of work. A workstream says what belongs together; a [phase](IMPLEMENTATION-PHASES.md) says when. Each feature has exactly one workstream; what others share with it is named.

Where the larger wishes of the programme went: smart downloads and smart offline are in 7; smart search in 17; Android's start in 11 with 13; motion in 14; migration and backups in 10; the phone and the tablet in 13; media classification in 1; the design system in 14.

```mermaid
flowchart LR
  W16[16 Security and reliability] --> W1[1 Library]
  W10[10 Updates: backup] --> W1
  W1 --> W2[2 Sources and pins]
  W1 --> W3[3 Home]
  W1 --> W17[17 Search]
  W1 --> W18[18 Details]
  W1 --> W8[8 Profiles]
  W11[11 Start and speed] --> W13[13 Android]
  W14[14 Interface] --> W18
  W14 --> W9[9 Settings]
  W14 --> W7[7 Downloads]
  W13 --> W7
  W1 --> W6[6 Monitoring]
  W9 --> W6
  W7 --> W6
  W4[4 Playback] --> W5[5 Subtitles]
  W10 --> W15[15 Website]
  W14 --> W15
  W12[12 Windows and Linux] --> W10
```

## 1. Library organisation

Large libraries ordered the way the viewer thinks of them.

| | |
| --- | --- |
| Scope | Membership, facts, sorting, filtering, collections, classification |
| Features | [LIB-01](../stage-1/FEATURE-INVENTORY.md#lib-01-multi-library-membership), [LIB-02](../stage-1/FEATURE-INVENTORY.md#lib-02-server-libraries-in-the-main-navigation), [LIB-03](../stage-1/FEATURE-INVENTORY.md#lib-03-sort-movies), [LIB-04](../stage-1/FEATURE-INVENTORY.md#lib-04-sort-shows), [LIB-05](../stage-1/FEATURE-INVENTORY.md#lib-05-filter-movies), [LIB-06](../stage-1/FEATURE-INVENTORY.md#lib-06-filter-shows), [LIB-07](../stage-1/FEATURE-INVENTORY.md#lib-07-combined-filters-clearing-and-persistence), [LIB-08](../stage-1/FEATURE-INVENTORY.md#lib-08-browse-collections), [LIB-09](../stage-1/FEATURE-INVENTORY.md#lib-09-manage-collections), [LIB-10](../stage-1/FEATURE-INVENTORY.md#lib-10-smart-collections), [LIB-11](../stage-1/FEATURE-INVENTORY.md#lib-11-truthful-library-facts) |
| What exists | Scoped reads, `SmartQuery`, the engine for collections, `sectionContents` |
| Depends on | UPD-09 and QA-01 before its migration |
| Main risk | A migration of the table every read uses |
| Platforms | All |
| Results | A view model, a facts read, membership, pages for collections |
| Accepted by | The 29 criteria of its records |
| Phases | 1, 3 |

## 2. Sources and pinning

Every source, library and folder is one step away and can be told apart.

| | |
| --- | --- |
| Scope | Pins, pinned pages, folders, Emby, DLNA, Plex Home, opening files, network permission |
| Features | [LIB-12](../stage-1/FEATURE-INVENTORY.md#lib-12-films-and-shows-in-untidy-folders), [SRC-01](../stage-1/FEATURE-INVENTORY.md#src-01-pin-sources-and-libraries-to-the-sidebar), [SRC-02](../stage-1/FEATURE-INVENTORY.md#src-02-pinned-page-for-films-only), [SRC-03](../stage-1/FEATURE-INVENTORY.md#src-03-pinned-page-for-shows-only), [SRC-04](../stage-1/FEATURE-INVENTORY.md#src-04-pinned-page-with-films-and-shows), [SRC-05](../stage-1/FEATURE-INVENTORY.md#src-05-emby), [SRC-06](../stage-1/FEATURE-INVENTORY.md#src-06-dlna), [SRC-07](../stage-1/FEATURE-INVENTORY.md#src-07-plex-home-managed-users), [SRC-08](../stage-1/FEATURE-INVENTORY.md#src-08-open-with-reflux), [SRC-09](../stage-1/FEATURE-INVENTORY.md#src-09-casting-reassessment), [SRC-11](../stage-1/FEATURE-INVENTORY.md#src-11-folders-as-pages-and-pins), [SRC-12](../stage-1/FEATURE-INVENTORY.md#src-12-source-library-folder-and-collection-told-apart) |
| What exists | `LibraryScope`, `SourceLibraryScreen`, the adapter contract |
| Depends on | LIB-01 and LIB-07; outside terms for Emby and Plex |
| Main risk | Terms and endpoints that others control |
| Platforms | All; opening files on the desktop and Android |
| Results | Pins of three kinds, pages, two adapters |
| Accepted by | The 37 criteria of its records |
| Phases | 0, 1, 7 |

## 3. Home and discovery

A Home that fills itself sensibly and stays in place.

| | |
| --- | --- |
| Scope | Rows, reasons, hero, sections, layout by profile and by form factor, kept content |
| Features | [HOME-01](../stage-1/FEATURE-INVENTORY.md#home-01-discovery-rows), [HOME-02](../stage-1/FEATURE-INVENTORY.md#home-02-recently-added-that-means-something), [HOME-03](../stage-1/FEATURE-INVENTORY.md#home-03-customisable-home-sections), [HOME-04](../stage-1/FEATURE-INVENTORY.md#home-04-a-home-layout-for-each-profile), [HOME-05](../stage-1/FEATURE-INVENTORY.md#home-05-rows-that-explain-themselves), [HOME-06](../stage-1/FEATURE-INVENTORY.md#home-06-hero-selection-movement-and-size), [HOME-07](../stage-1/FEATURE-INVENTORY.md#home-07-home-stays-where-it-was), [HOME-08](../stage-1/FEATURE-INVENTORY.md#home-08-home-for-each-form-factor) |
| What exists | `Library.home()`, `HomeLayout`, the hero |
| Depends on | LIB-11 for dates and facts |
| Main risk | Rows with no data behind them; an old Home after a change of profile |
| Platforms | All |
| Results | New rows with rules, one kept model |
| Accepted by | The 26 criteria of its records |
| Phases | 1, 3 |

## 4. Playback

The player does what the equipment can, and says the truth about it.

| | |
| --- | --- |
| Scope | Passthrough, HDR, background audio, system controls, parts, discs, picture, tracks |
| Features | [PLAY-01](../stage-1/FEATURE-INVENTORY.md#play-01-audio-passthrough-on-windows-and-linux), [PLAY-02](../stage-1/FEATURE-INVENTORY.md#play-02-audio-passthrough-on-android-and-televisions), [PLAY-03](../stage-1/FEATURE-INVENTORY.md#play-03-hdr-output-on-the-desktop), [PLAY-04](../stage-1/FEATURE-INVENTORY.md#play-04-background-audio-on-android), [PLAY-05](../stage-1/FEATURE-INVENTORY.md#play-05-desktop-media-keys), [PLAY-06](../stage-1/FEATURE-INVENTORY.md#play-06-system-media-controls), [PLAY-07](../stage-1/FEATURE-INVENTORY.md#play-07-multi-part-films), [PLAY-08](../stage-1/FEATURE-INVENTORY.md#play-08-disc-structures), [PLAY-10](../stage-1/FEATURE-INVENTORY.md#play-10-chapter-navigation), [PLAY-11](../stage-1/FEATURE-INVENTORY.md#play-11-audio-track-selection), [PLAY-12](../stage-1/FEATURE-INVENTORY.md#play-12-video-track-selection), [PLAY-13](../stage-1/FEATURE-INVENTORY.md#play-13-playback-speed), [PLAY-14](../stage-1/FEATURE-INVENTORY.md#play-14-truthful-capability-reporting), [PLAY-15](../stage-1/FEATURE-INVENTORY.md#play-15-seek-bar-space-and-control-density) |
| What exists | The planner, libmpv, Media3, `PlaybackReport` |
| Depends on | Equipment (D-38); PLAY-14 first |
| Main risk | Nothing can be proven without a receiver and an HDR display |
| Platforms | By record |
| Results | Abilities observed instead of assumed, controls, background playback |
| Accepted by | The 28 criteria of its records |
| Phases | 6 |

## 5. Subtitles and picture

Readable subtitles that never fight with the controls.

| | |
| --- | --- |
| Scope | Background, size, position, delay, controls |
| Features | [PLAY-09](../stage-1/FEATURE-INVENTORY.md#play-09-picture-controls), [SUB-01](../stage-1/FEATURE-INVENTORY.md#sub-01-subtitle-background), [SUB-02](../stage-1/FEATURE-INVENTORY.md#sub-02-subtitle-size), [SUB-03](../stage-1/FEATURE-INVENTORY.md#sub-03-subtitle-position-delay-and-kinds), [SUB-04](../stage-1/FEATURE-INVENTORY.md#sub-04-subtitles-and-the-controls) |
| What exists | Subtitle appearance from RC 1 Part 2 |
| Depends on | None |
| Main risk | Styled and picture subtitles that cannot be changed |
| Platforms | All |
| Results | Two missing settings, a rendered test |
| Accepted by | The 9 criteria of its records |
| Phases | 6 |

## 6. Background monitoring and notifications

The viewer learns what is new without opening Reflux.

| | |
| --- | --- |
| Scope | Engine, schedules, events, grouping, history, preferences, links |
| Features | [BG-01](../stage-1/FEATURE-INVENTORY.md#bg-01-background-engine), [BG-02](../stage-1/FEATURE-INVENTORY.md#bg-02-background-checks-on-android), [BG-03](../stage-1/FEATURE-INVENTORY.md#bg-03-background-checks-on-windows), [BG-04](../stage-1/FEATURE-INVENTORY.md#bg-04-background-checks-on-linux), [BG-05](../stage-1/FEATURE-INVENTORY.md#bg-05-new-media-on-televisions), [BG-06](../stage-1/FEATURE-INVENTORY.md#bg-06-cheap-change-signals-for-each-source), [NOTIF-01](../stage-1/FEATURE-INVENTORY.md#notif-01-notification-delivery-and-form), [NOTIF-02](../stage-1/FEATURE-INVENTORY.md#notif-02-episode-film-season-and-library-events), [NOTIF-03](../stage-1/FEATURE-INVENTORY.md#notif-03-download-events), [NOTIF-04](../stage-1/FEATURE-INVENTORY.md#notif-04-source-unavailable-and-restored), [NOTIF-05](../stage-1/FEATURE-INVENTORY.md#notif-05-grouping-and-no-duplicates), [NOTIF-06](../stage-1/FEATURE-INVENTORY.md#notif-06-notification-preferences), [NOTIF-07](../stage-1/FEATURE-INVENTORY.md#notif-07-whats-new-notification-history), [NOTIF-08](../stage-1/FEATURE-INVENTORY.md#notif-08-notifications-open-the-right-place) |
| What exists | Scans and the change feed |
| Depends on | SEC-01, SEC-02, LIB-01, LIB-11 |
| Main risk | Limits of each system; two writers |
| Platforms | All; history only on televisions |
| Results | A short run, an outbox, delivery per system |
| Accepted by | The 32 criteria of its records |
| Phases | 5, 7 |

## 7. Downloads and offline

The right episodes are on the device, and the viewer knows why.

| | |
| --- | --- |
| Scope | Background transfers, page, queue, storage, next episodes, finished copies, rules, validity, offline start |
| Features | [DOWN-01](../stage-1/FEATURE-INVENTORY.md#down-01-downloads-continue-in-the-background-on-android), [DOWN-02](../stage-1/FEATURE-INVENTORY.md#down-02-downloading-indicator-in-the-navigation), [DOWN-03](../stage-1/FEATURE-INVENTORY.md#down-03-downloads-page-grid-first), [DOWN-04](../stage-1/FEATURE-INVENTORY.md#down-04-queue-pause-resume-cancel-retry-order), [DOWN-05](../stage-1/FEATURE-INVENTORY.md#down-05-failed-completed-storage-and-destination), [DOWN-06](../stage-1/FEATURE-INVENTORY.md#down-06-several-versions-and-duplicates), [DOWN-07](../stage-1/FEATURE-INVENTORY.md#down-07-shows-by-season), [DOWN-08](../stage-1/FEATURE-INVENTORY.md#down-08-keep-the-next-episodes-ready), [DOWN-09](../stage-1/FEATURE-INVENTORY.md#down-09-what-happens-to-finished-copies), [DOWN-10](../stage-1/FEATURE-INVENTORY.md#down-10-rules-for-network-battery-and-space), [DOWN-11](../stage-1/FEATURE-INVENTORY.md#down-11-is-the-copy-still-the-right-one), [DOWN-12](../stage-1/FEATURE-INVENTORY.md#down-12-offline-that-explains-itself) |
| What exists | The planner, resumable copies, shared progress |
| Depends on | DOWN-01 before automation; LIB-07 for the page |
| Main risk | Deleting or downloading what nobody wanted |
| Platforms | All; background on Android |
| Results | An automatic rule per show, limits, a new page |
| Accepted by | The 31 criteria of its records |
| Phases | 4 |

## 8. Profiles and household

One device, several people, nothing mixed up.

| | |
| --- | --- |
| Scope | Guests, visibility, preferences, switching, PIN, shared devices |
| Features | [PROF-01](../stage-1/FEATURE-INVENTORY.md#prof-01-guest-mode), [PROF-02](../stage-1/FEATURE-INVENTORY.md#prof-02-sources-per-profile), [PROF-03](../stage-1/FEATURE-INVENTORY.md#prof-03-downloads-per-profile), [PROF-04](../stage-1/FEATURE-INVENTORY.md#prof-04-playback-preferences-per-profile), [PROF-05](../stage-1/FEATURE-INVENTORY.md#prof-05-interface-preferences-per-profile), [PROF-06](../stage-1/FEATURE-INVENTORY.md#prof-06-better-profile-switching), [PROF-07](../stage-1/FEATURE-INVENTORY.md#prof-07-pin-and-privacy), [PROF-08](../stage-1/FEATURE-INVENTORY.md#prof-08-parental-controls-research), [PROF-09](../stage-1/FEATURE-INVENTORY.md#prof-09-isolation-between-profiles-proven), [PROF-10](../stage-1/FEATURE-INVENTORY.md#prof-10-shared-devices) |
| What exists | Profiles, PINs, accounts by profile, the isolation test |
| Depends on | LIB-01; D-35 |
| Main risk | A leak between profiles |
| Platforms | All |
| Results | Visibility by profile, guests |
| Accepted by | The 22 criteria of its records |
| Phases | 0, 4 |

## 9. Settings and personalisation

Choices where one looks for them, good without any.

| | |
| --- | --- |
| Scope | Structure and search of settings, presentation, artwork, shortcuts |
| Features | [PERS-01](../stage-1/FEATURE-INVENTORY.md#pers-01-library-presentation), [PERS-02](../stage-1/FEATURE-INVENTORY.md#pers-02-artwork-preferences), [PERS-03](../stage-1/FEATURE-INVENTORY.md#pers-03-keyboard-shortcuts-of-ones-own), [PERS-04](../stage-1/FEATURE-INVENTORY.md#pers-04-advanced-playback-preferences), [PERS-05](../stage-1/FEATURE-INVENTORY.md#pers-05-how-the-application-behaves), [PERS-06](../stage-1/FEATURE-INVENTORY.md#pers-06-settings-structure-and-search) |
| What exists | Settings structure from RC 1 Part 2 |
| Depends on | UX-16 |
| Main risk | More settings than anybody needs |
| Platforms | All; shortcuts on the desktop |
| Results | A searchable structure, shortcuts |
| Accepted by | The 11 criteria of its records |
| Phases | 2, 4, 6, 7 |

## 10. Updates and distribution

An update is found, trusted, installed and can be undone.

| | |
| --- | --- |
| Scope | Release file, check, hand-over, stores, channels, backup, release line |
| Features | [UPD-01](../stage-1/FEATURE-INVENTORY.md#upd-01-release-information-the-application-can-trust), [UPD-02](../stage-1/FEATURE-INVENTORY.md#upd-02-check-and-notice), [UPD-03](../stage-1/FEATURE-INVENTORY.md#upd-03-updating-on-windows), [UPD-04](../stage-1/FEATURE-INVENTORY.md#upd-04-updating-on-linux), [UPD-05](../stage-1/FEATURE-INVENTORY.md#upd-05-updating-through-google-play), [UPD-06](../stage-1/FEATURE-INVENTORY.md#upd-06-updating-through-the-amazon-appstore), [UPD-07](../stage-1/FEATURE-INVENTORY.md#upd-07-release-channels), [UPD-08](../stage-1/FEATURE-INVENTORY.md#upd-08-kinds-of-update), [UPD-09](../stage-1/FEATURE-INVENTORY.md#upd-09-recovery-backup-before-the-library-changes), [UPD-10](../stage-1/FEATURE-INVENTORY.md#upd-10-what-changed), [UPD-11](../stage-1/FEATURE-INVENTORY.md#upd-11-security-critical-updates), [UPD-12](../stage-1/FEATURE-INVENTORY.md#upd-12-a-release-line-for-beta-4) |
| What exists | The release chain, `release.py`, the published record |
| Depends on | G-WIN (D-41); the key (D-37) |
| Main risk | Starting a file that was tampered with |
| Platforms | All, by its channel |
| Results | A signed release file, a notice, a backup, builds from `beta-4` |
| Accepted by | The 24 criteria of its records |
| Phases | 0, 8 |

## 11. Start and speed

Reflux is ready when it is opened and stays smooth.

| | |
| --- | --- |
| Scope | Measurement, start on Windows and Android, resize |
| Features | [PERF-01](../stage-1/FEATURE-INVENTORY.md#perf-01-measure-the-windows-start), [PERF-02](../stage-1/FEATURE-INVENTORY.md#perf-02-improve-the-start), [PERF-03](../stage-1/FEATURE-INVENTORY.md#perf-03-smooth-window-resizing), [PERF-04](../stage-1/FEATURE-INVENTORY.md#perf-04-measure-androids-start-and-home), [PERF-05](../stage-1/FEATURE-INVENTORY.md#perf-05-a-start-that-shows-the-library-first) |
| Shared with others | [SEARCH-01](../stage-1/FEATURE-INVENTORY.md#search-01-search-ready-at-once), [HOME-07](../stage-1/FEATURE-INVENTORY.md#home-07-home-stays-where-it-was) |
| What exists | `SearchPerformanceTest`, `IntegratedPlayerPerfTest`, the Phase 1 logs |
| Depends on | Devices for PERF-04 |
| Main risk | Optimising what was not measured |
| Platforms | Windows, phone, tablet; the rest must not get slower |
| Results | Protocols, numbers, changes with proof |
| Accepted by | The 14 criteria of its records |
| Phases | 0, 1, 7 |

## 12. Windows and Linux

The desktop feels native.

| | |
| --- | --- |
| Scope | Arrow keys, signing, sign-ins without a keyring, Flatpak, 8BitDo |
| Features | [LINUX-01](../stage-1/FEATURE-INVENTORY.md#linux-01-lasting-sign-ins-without-a-secret-service), [LINUX-02](../stage-1/FEATURE-INVENTORY.md#linux-02-flatpak-evaluation), [LINUX-03](../stage-1/FEATURE-INVENTORY.md#linux-03-8bitdo-controllers-on-linux), [WIN-01](../stage-1/FEATURE-INVENTORY.md#win-01-arrow-keys-that-stop-seeking-during-playback), [WIN-02](../stage-1/FEATURE-INVENTORY.md#win-02-a-windows-build-people-can-trust) |
| Shared with others | [PERF-01](../stage-1/FEATURE-INVENTORY.md#perf-01-measure-the-windows-start), [PERF-03](../stage-1/FEATURE-INVENTORY.md#perf-03-smooth-window-resizing), [BG-03](../stage-1/FEATURE-INVENTORY.md#bg-03-background-checks-on-windows), [BG-04](../stage-1/FEATURE-INVENTORY.md#bg-04-background-checks-on-linux), [UPD-03](../stage-1/FEATURE-INVENTORY.md#upd-03-updating-on-windows), [UPD-04](../stage-1/FEATURE-INVENTORY.md#upd-04-updating-on-linux), [PLAY-01](../stage-1/FEATURE-INVENTORY.md#play-01-audio-passthrough-on-windows-and-linux), [PLAY-03](../stage-1/FEATURE-INVENTORY.md#play-03-hdr-output-on-the-desktop), [PLAY-05](../stage-1/FEATURE-INVENTORY.md#play-05-desktop-media-keys), [PLAY-06](../stage-1/FEATURE-INVENTORY.md#play-06-system-media-controls) |
| What exists | `KeyRepeats`, the keyring store, four Linux formats |
| Depends on | Controllers (D-38), D-34, D-41 |
| Main risk | Equipment nobody has |
| Platforms | Windows, Linux |
| Results | A fix for lost key releases, a decision about signing |
| Accepted by | The 9 criteria of its records |
| Phases | 0, 7, 8, 10 |

## 13. Android: phone, tablet and television

Each device has an interface and rules that suit it.

| | |
| --- | --- |
| Scope | Phone layouts, system bars, network permission, sessions on devices |
| Features | [QA-05](../stage-1/FEATURE-INVENTORY.md#qa-05-sessions-on-the-phone-and-the-tablet), [SRC-10](../stage-1/FEATURE-INVENTORY.md#src-10-access-to-the-local-network-on-android-17), [UX-25](../stage-1/FEATURE-INVENTORY.md#ux-25-a-phone-interface-of-its-own), [UX-27](../stage-1/FEATURE-INVENTORY.md#ux-27-the-systems-bars-on-android) |
| Shared with others | [BG-02](../stage-1/FEATURE-INVENTORY.md#bg-02-background-checks-on-android), [BG-05](../stage-1/FEATURE-INVENTORY.md#bg-05-new-media-on-televisions), [DOWN-01](../stage-1/FEATURE-INVENTORY.md#down-01-downloads-continue-in-the-background-on-android), [DOWN-10](../stage-1/FEATURE-INVENTORY.md#down-10-rules-for-network-battery-and-space), [PLAY-02](../stage-1/FEATURE-INVENTORY.md#play-02-audio-passthrough-on-android-and-televisions), [PLAY-04](../stage-1/FEATURE-INVENTORY.md#play-04-background-audio-on-android), [UPD-05](../stage-1/FEATURE-INVENTORY.md#upd-05-updating-through-google-play), [UPD-06](../stage-1/FEATURE-INVENTORY.md#upd-06-updating-through-the-amazon-appstore), [PERF-04](../stage-1/FEATURE-INVENTORY.md#perf-04-measure-androids-start-and-home), [PERF-05](../stage-1/FEATURE-INVENTORY.md#perf-05-a-start-that-shows-the-library-first), [SEARCH-06](../stage-1/FEATURE-INVENTORY.md#search-06-search-on-a-phone), [DETAIL-04](../stage-1/FEATURE-INVENTORY.md#detail-04-episodes-on-a-phone), [UX-23](../stage-1/FEATURE-INVENTORY.md#ux-23-one-language-for-loading) |
| What exists | `design/Layout.kt`, adaptive navigation, instrumented tests |
| Depends on | The devices connected |
| Main risk | Rules that differ between versions and on Fire OS |
| Platforms | Phone, tablet, Google TV, Fire TV |
| Results | Reviewed phone pages, recorded sessions |
| Accepted by | The 9 criteria of its records |
| Phases | 0, 2, 7 |

## 14. Interface and motion

Calm, exact and consistent in every state.

| | |
| --- | --- |
| Scope | Sidebar, icons, press, fields, steppers, states, loading, page movement, controls for filters |
| Features | [UX-01](../stage-1/FEATURE-INVENTORY.md#ux-01-sidebar-that-collapses-as-one-movement), [UX-02](../stage-1/FEATURE-INVENTORY.md#ux-02-marking-as-watched), [UX-03](../stage-1/FEATURE-INVENTORY.md#ux-03-adding-to-and-removing-from-favourites), [UX-04](../stage-1/FEATURE-INVENTORY.md#ux-04-icons-that-change-instead-of-being-replaced), [UX-05](../stage-1/FEATURE-INVENTORY.md#ux-05-pressed-buttons-scale-to-097), [UX-06](../stage-1/FEATURE-INVENTORY.md#ux-06-wrong-pin-and-password-and-undo), [UX-07](../stage-1/FEATURE-INVENTORY.md#ux-07-fields-that-explain-what-is-wrong), [UX-08](../stage-1/FEATURE-INVENTORY.md#ux-08-text-that-dissolves-when-cleared), [UX-09](../stage-1/FEATURE-INVENTORY.md#ux-09-steppers-whose-value-slides), [UX-10](../stage-1/FEATURE-INVENTORY.md#ux-10-accordions-that-open-smoothly), [UX-11](../stage-1/FEATURE-INVENTORY.md#ux-11-tooltips-that-learn), [UX-12](../stage-1/FEATURE-INVENTORY.md#ux-12-appearance-changes-without-a-wave-of-animation), [UX-13](../stage-1/FEATURE-INVENTORY.md#ux-13-rows-that-resist-at-their-ends), [UX-14](../stage-1/FEATURE-INVENTORY.md#ux-14-one-set-of-motion-rules), [UX-15](../stage-1/FEATURE-INVENTORY.md#ux-15-no-jumps-and-no-accidental-overflow), [UX-16](../stage-1/FEATURE-INVENTORY.md#ux-16-components-refined-not-replaced), [UX-17](../stage-1/FEATURE-INVENTORY.md#ux-17-typography-and-spacing), [UX-18](../stage-1/FEATURE-INVENTORY.md#ux-18-colour-and-depth), [UX-19](../stage-1/FEATURE-INVENTORY.md#ux-19-empty-loading-and-error-states), [UX-22](../stage-1/FEATURE-INVENTORY.md#ux-22-principles-as-a-check-not-a-poster), [UX-23](../stage-1/FEATURE-INVENTORY.md#ux-23-one-language-for-loading), [UX-24](../stage-1/FEATURE-INVENTORY.md#ux-24-movement-between-pages), [UX-26](../stage-1/FEATURE-INVENTORY.md#ux-26-sorting-and-filtering-for-each-kind-of-screen), [UX-28](../stage-1/FEATURE-INVENTORY.md#ux-28-plain-pages-for-lists) |
| What exists | `Motion`, the design modules, focus audit |
| Depends on | UX-14 and UX-16 first |
| Main risk | Movement that costs frames or focus |
| Platforms | All |
| Results | One set of rules, a gallery, reviewed pages |
| Accepted by | The 42 criteria of its records |
| Phases | 0, 1, 2 |

## 15. Website

The product shown by the product.

| | |
| --- | --- |
| Scope | Everything in the website plan |
| Features | [WEB-01](../stage-1/FEATURE-INVENTORY.md#web-01-website-direction), [WEB-02](../stage-1/FEATURE-INVENTORY.md#web-02-navigation-bar), [WEB-03](../stage-1/FEATURE-INVENTORY.md#web-03-home-page), [WEB-04](../stage-1/FEATURE-INVENTORY.md#web-04-exploded-view-of-the-interface), [WEB-05](../stage-1/FEATURE-INVENTORY.md#web-05-pictures-from-the-real-product), [WEB-06](../stage-1/FEATURE-INVENTORY.md#web-06-film-imagery), [WEB-07](../stage-1/FEATURE-INVENTORY.md#web-07-feature-pages), [WEB-08](../stage-1/FEATURE-INVENTORY.md#web-08-platform-pages), [WEB-09](../stage-1/FEATURE-INVENTORY.md#web-09-source-pages), [WEB-10](../stage-1/FEATURE-INVENTORY.md#web-10-downloads-releases-and-channels), [WEB-11](../stage-1/FEATURE-INVENTORY.md#web-11-help-and-documentation-pages), [WEB-12](../stage-1/FEATURE-INVENTORY.md#web-12-accessible-fast-and-strict), [WEB-13](../stage-1/FEATURE-INVENTORY.md#web-13-production-check-and-launch), [WEB-14](../stage-1/FEATURE-INVENTORY.md#web-14-the-public-roadmap) |
| What exists | The present site, its strict policy and checks |
| Depends on | Features finished before they are shown; D-42 |
| Main risk | Showing what is not released |
| Platforms | Web |
| Results | A new site, not deployed |
| Accepted by | The 17 criteria of its records |
| Phases | 0, 9, 10 |

## 16. Security, reliability and accessibility

Safe, dependable and usable by everyone.

| | |
| --- | --- |
| Scope | Credentials, input from outside, reviews, regression, keyboard, assistive technology |
| Features | [QA-01](../stage-1/FEATURE-INVENTORY.md#qa-01-a-populated-beta-3-library-as-a-fixture), [QA-02](../stage-1/FEATURE-INVENTORY.md#qa-02-nothing-that-worked-stops-working), [QA-03](../stage-1/FEATURE-INVENTORY.md#qa-03-qualification-on-every-platform-and-input), [QA-04](../stage-1/FEATURE-INVENTORY.md#qa-04-the-seventeen-criteria-of-10), [SEC-01](../stage-1/FEATURE-INVENTORY.md#sec-01-credentials-of-every-new-source), [SEC-02](../stage-1/FEATURE-INVENTORY.md#sec-02-secrets-used-in-the-background), [SEC-03](../stage-1/FEATURE-INVENTORY.md#sec-03-integrity-of-updates), [SEC-04](../stage-1/FEATURE-INVENTORY.md#sec-04-input-from-outside), [SEC-05](../stage-1/FEATURE-INVENTORY.md#sec-05-security-and-privacy-review-of-10), [UX-20](../stage-1/FEATURE-INVENTORY.md#ux-20-everything-by-keyboard), [UX-21](../stage-1/FEATURE-INVENTORY.md#ux-21-focus-and-assistive-technology-during-movement) |
| Shared with others | [PROF-09](../stage-1/FEATURE-INVENTORY.md#prof-09-isolation-between-profiles-proven), [UPD-09](../stage-1/FEATURE-INVENTORY.md#upd-09-recovery-backup-before-the-library-changes) |
| What exists | The isolation test, the redaction, the CI |
| Depends on | Each feature’s own review |
| Main risk | Found late |
| Platforms | All |
| Results | Reviews, the Beta 3 library, the regression |
| Accepted by | The 18 criteria of its records |
| Phases | 0, 5, 7, 8, 10 |

## 17. Search

Type a few letters, or nothing, and get something useful at once.

| | |
| --- | --- |
| Scope | Speed, suggestions, field, tolerance, phone page, outside discovery |
| Features | [SEARCH-01](../stage-1/FEATURE-INVENTORY.md#search-01-search-ready-at-once), [SEARCH-02](../stage-1/FEATURE-INVENTORY.md#search-02-suggestions-worth-choosing), [SEARCH-03](../stage-1/FEATURE-INVENTORY.md#search-03-the-search-field-stays-in-reach), [SEARCH-04](../stage-1/FEATURE-INVENTORY.md#search-04-search-that-forgives), [SEARCH-05](../stage-1/FEATURE-INVENTORY.md#search-05-beyond-ones-own-library), [SEARCH-06](../stage-1/FEATURE-INVENTORY.md#search-06-search-on-a-phone) |
| What exists | `SmartQuery`, `SearchMatcherTest`, recent searches |
| Depends on | SEARCH-01 first; D-52 for the outside |
| Main risk | Tolerance that pushes good results down; privacy |
| Platforms | All |
| Results | One read, a list of fifty queries, a phone page |
| Accepted by | The 22 criteria of its records |
| Phases | 1, 2, 3, 7 |

## 18. Details pages

What is it, can I watch it now, where was I, what next.

| | |
| --- | --- |
| Scope | Order and actions, more like this, portraits, episodes, seasons |
| Features | [DETAIL-01](../stage-1/FEATURE-INVENTORY.md#detail-01-details-page-order-and-actions), [DETAIL-02](../stage-1/FEATURE-INVENTORY.md#detail-02-more-like-this), [DETAIL-03](../stage-1/FEATURE-INVENTORY.md#detail-03-faces-that-fit), [DETAIL-04](../stage-1/FEATURE-INVENTORY.md#detail-04-episodes-on-a-phone), [DETAIL-05](../stage-1/FEATURE-INVENTORY.md#detail-05-changing-the-season) |
| What exists | `DetailsScreen`, versions, cast |
| Depends on | UX-16, LIB-08, LIB-11 |
| Main risk | The most visited page; focus on televisions |
| Platforms | All |
| Results | A new page for each form factor |
| Accepted by | The 17 criteria of its records |
| Phases | 2, 3 |
