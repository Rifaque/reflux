# What exists already

The parts of Reflux that this programme builds on, so that Stage 2 extends them and does not write them again. Status is that of commit `97617b7`. The full description of the product is [ROADMAP.md](../../../ROADMAP.md#where-reflux-is); each record's evidence is in the [inventory](FEATURE-INVENTORY.md).

## Foundations to reuse

| Area | What is there | Where | Used by |
| --- | --- | --- | --- |
| Library | One work across sources, versions, identity, field precedence, migrations 1 to 7 | `library`, `core` | Everything |
| A source's own pages | Page for each server library and each source, scoped for Details and playback | `SourceLibraryScreen`, `LibraryScope.OfSource` | SRC-01 to SRC-04, SRC-11, SRC-12 |
| Filters in words | Genre, years, watched, favourite, resolution, HDR, length | `core/search/SmartQuery.kt`, `library/SmartSearch.kt` | LIB-05 to LIB-07, LIB-10 |
| Collections | Franchise, manual and smart, with create, rename, delete, add and remove | `library/Collections.kt` (no screen) | LIB-08 to LIB-10 |
| Home's layout | Hide, reorder and reset nine kinds of row, per profile | `HomeLayout`, `HomeLayoutScreen` | HOME-03, HOME-04 |
| Profiles | Own history, favourites, versions, accounts; PIN with back-off; isolation checked over the SQL | `library/Profiles.kt`, `core/profile/PinPolicy.kt`, `ProfileIsolationTest` | PROF-01 to PROF-10 |
| Two kinds of setting | The viewer's (`profile_setting`) and the device's (`setting`) | `library` | PERS-01 to PERS-06 |
| Downloads | Plan, queue, pause, resume, retry, reasons, resuming after a restart, offline playback | `core/offline`, `library/Downloads.kt`, `DownloadsScreen` | DOWN-01 to DOWN-12 |
| Playback plan | Deterministic, explained; Direct Play first; Jellyfin's negotiation | `core/playback` | PLAY-01 to PLAY-15 |
| Subtitles | Appearance per profile, placement above the controls, a remembered choice for each work | `SubtitleStyle`, `rememberSubtitle` | SUB-01 to SUB-04 |
| Player | Chapters, skip offers, speed in seven steps, track lists, Trickplay, mini-player | `ui` | PLAY-10 to PLAY-15 |
| Android's session | A media session owned by the screen; Watch Next; links into Reflux | `android/app` | PLAY-04, PLAY-06, BG-05, NOTIF-08 |
| Refresh while open | Watch of local folders, availability every 30 s, refresh on return | `LibraryPipeline` | BG-01, BG-06 |
| Secrets | Windows' store, Android's Keystore, Linux's Secret Service; never in the database as text | `ConfigSeal`, `SecretStorage` | SEC-01, SEC-02, LINUX-01 |
| One instance | A second start wakes the first through a loopback hand-over with a secret | `SingleInstance` | BG-03, SRC-08, NOTIF-08 |
| Home's rows and hero | Rows by rule, suggestions, position marks, pause | `library/Home.kt`, `HomeScreen` | HOME-01 to HOME-08 |
| Reads that keep the old value | `libraryState` keeps what is shown while it reads again, within one visit to a page | `ui/state/AppState.kt` | HOME-07 |
| Search | Words in any order, marks, people, several sources as one result, recent searches per profile | `SearchMatcher`, `SearchScreen` | SEARCH-01 to SEARCH-06 |
| Details | Versions, cast, seasons, download marks | `DetailsScreen` | DETAIL-01 to DETAIL-05 |
| Page movement | Beside, deeper and back; the travelling poster | `Motion`, `RefluxApp` | UX-24 |
| Design system | Named colours, type, motion, sizes; focus rings; rendered layout audits | `design`, `ui/components` | UX-01 to UX-28 |
| Release chain | One version, signed provenance, checksums, records of published releases, website built from them | `tools/release`, `release/published`, `website/scripts` | UPD-01 to UPD-12, WEB-10 |
| Installers | Windows per user with restore on failure; `.deb`, `.rpm`, Arch, archive | `desktop/app/packaging` | UPD-03, UPD-04 |
| Verification | 401 `core` and 301 `library` tests run for this stage; the rest in CI; walks in [VERIFICATION.md](../../../verification/VERIFICATION.md) | The repository | QA-01 to QA-05 |

## Finished, with only evidence or small additions left

| Item | What is left |
| --- | --- |
| Subtitle background (SUB-01), size (SUB-02) | Device captures; picture subtitles on the desktop |
| Seek-bar space (PLAY-15) | Nothing to build; a limit for the new controls |
| Home layout for each profile (HOME-04) | A test with two profiles |
| Updates through the stores (UPD-05, UPD-06) | The upgrade from Beta 3 on physical devices; a line in About |
| Flatpak evaluation (LINUX-02) | Nothing; delivery is another decision |
| Sidebar that collapses (F-P1) | Only its movement (UX-01) |

## Built, but not what the old plans say

- 1.4's plan says that Home's rows are fixed. They can be hidden and reordered since RC 1 Part 2.
- 1.2's plan says that subtitles cannot be adjusted. They can, since RC 1 Part 2.
- 1.3's plan rules out an RPM. RC 1 Part 8 built one, and an Arch package.
- 1.5's plan says that every profile sees every download. That is true of shared sources only.

## Not there at all

Background work with Reflux closed, notifications, knowledge of newer versions, Emby, DLNA, files opened from outside, passthrough on the desktop, picture controls, background audio, guest mode, sorting, pinned entries, shortcuts of one's own, and a backup of the library.
