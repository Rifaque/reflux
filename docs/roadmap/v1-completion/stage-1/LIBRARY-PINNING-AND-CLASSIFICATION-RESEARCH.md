# Pinned libraries, folders and classification

Research for Beta 4 (`0.9.0-beta.4`), 2026-12-13, read on `beta-4` at `2d7333a`. Status: research; nothing here is implemented.

Scope: pinning one library of a source (not only a whole source) to the sidebar, what page a pin opens for what content, and how Reflux classifies content that has no clean libraries. Existing records: [SRC-01 to SRC-04, LIB-01, LIB-02](FEATURE-INVENTORY.md); the earlier pin design is section 4 of [LIBRARY-AND-DOWNLOADS-RESEARCH.md](LIBRARY-AND-DOWNLOADS-RESEARCH.md). Labels: **Confirmed** (read in code), **Hypothesis**, **Recommendation**.

## 1. What a library is today

| Concept | Where it lives | Confirmed |
| --- | --- | --- |
| Source | `source` table (`Library.sq:5`); one connection or storage location, `profile_id` null (shared) or one profile's account | yes |
| Library (server) | `SourceSection(id, name, kind)` (`core/source/Connection.kt:140`); stored in `source_section` (`Library.sq:62`), rewritten on every scan (`Inclusion.kt:91`) | yes |
| Library inclusion | `excluded_section(source_id, section_id)` (`Library.sq:73`), device-wide, not per profile | yes |
| Folder | Only a path prefix inside `version.path` (source-relative). A folder, SMB or WebDAV source has no sections (`section = null`) | yes |
| Collection | Reflux's own (`Collections.kt`) and the server's box sets. Server box sets are not read (see 1.2) | yes |

The navigation spec already fixes the vocabulary of scope: "the unified library" versus "a source library" (`docs/product/NAVIGATION.md`, section 4). The UI says "Libraries" under a source (`SourcesScreen.kt:311`) and "title" in counts (`SourceLibraryScreen.kt:~136`).

### 1.1 Is a server's library identity stored per item?

Confirmed: yes, but one value per file, not a membership.
- `version.section` is what the server said; `version.library_source_id` and `version.library_section` are what browsing uses (`Library.sq:136-141`), recomputed by `recomputeVersionLibraries` (`Library.sq:447`). A copy kept on the device inherits its origin's library.
- `version` is unique on `(source_id, path)` (`Library.sq:147`). Jellyfin's `catalog()` walks each library with `ParentId` and skips an item id it has already seen (`JellyfinSource.kt:130-156`), so an item listed in two libraries keeps the first library only, and the second library's page does not show it. Plex reads each section separately (`PlexSource.kt:105-120`) and gives each entry that section; two sections holding the same file would yield two rows only if the rating keys differ (not verified).
- Scoped reads exist: `presentMovies/presentShows/...` take `:source, :section` (`Library.sq:523-553`), exposed as `LibraryScope.OfSource(sourceId, section)` (`Models.kt:44`). `sectionContents` counts distinct movies and shows per library (`Library.sq:438`). Index `version_library` covers it.
- Movement: a rescan overwrites `section` in `updateVersion` (`PlanApplier.kt:274-299`), so an item moved to another library follows it. This is the behaviour LIB-01 AC-3 asks for, today only for a single library.

### 1.2 Which library kinds are kept

| Server | Kept | Dropped silently |
| --- | --- | --- |
| Jellyfin (`JellyfinSource.kt:185-194`) | `movies`, `tvshows`, and `null`/empty/`mixed`/`folders` as `MIXED` | everything else: `homevideos`, `boxsets`, `musicvideos`, `trailers`, `music`, `books`, `photos`, `playlists`, `livetv` |
| Plex (`PlexSource.kt:91-95`) | `movie`, `show` | other types |

Jellyfin's `CollectionType` enum has `unknown, movies, tvshows, music, musicvideos, trailers, homevideos, boxsets, books, photos, livetv, playlists, folders` plus view-only values (read 2026-12-13, https://raw.githubusercontent.com/jellyfin/jellyfin/master/Jellyfin.Data/Enums/CollectionType.cs). So Reflux drops `homevideos` and `musicvideos` libraries, which hold plain video files, and `boxsets`. "Mixed" is discouraged by Jellyfin itself: "Use of the mixed library type is currently discouraged due to unreliable metadata results" (https://jellyfin.org/docs/general/server/libraries/, read 2026-12-13). Jellyfin's page does not say whether an item can be in two libraries; the allowed case in practice (one folder added to two libraries) is a Hypothesis, to confirm on a fixture server (already an open point in LIB-01).

Plex: the pages for library sections and agents returned HTTP 403 (`support.plex.tv`), and the developer reference (https://developer.plex.tv/pms/, read 2026-12-13) did not show the `/library/sections` fields. Whether a section has a stable `uuid` beside its numeric `key`, and what an agent is for a library, are **not verified**. Reflux keys a Plex library by `key` (`PlexSource.kt:84`). Hypothesis: a library deleted and recreated gets a new key; confirm on a fixture.

### 1.3 Library names, order and the profile

- Names come from the server at every scan (`Name` for Jellyfin, `title` for Plex); a renamed library keeps its id, so a pin by id survives a rename and shows the new name after the next read.
- `rememberSections` deletes sections no longer returned, and keeps the exclusion choice "should it come back" (`Inclusion.kt:86-98`). The page for a removed library has no empty state of its own: `SourceLibraryScreen` finds `library == null` and shows the whole source's title with an empty grid (`SourceLibraryScreen.kt:68-72, 107-120`).
- A source belonging to another profile is invisible: `visible = 0` (`recomputeVisibility`, `Library.sq:464`) and `sources()` filters (`Library.sq:392`). `included` and `excluded_section` are device-wide, so a "hidden" library is the same for every profile that sees the source. Pins live in `profile_setting` (`Library.sq:46`), per profile, which is the right place.

## 2. What is missing for library-level pins

Confirmed gaps, in order of dependency:

1. **Navigation shape.** `PrimaryDestinations` is a fixed four-item list (`Navigator.kt:99`); `RefluxApp.kt` iterates it (lines ~767, 1127, 1266) and `Destination.SourceLibrary(sourceId, section)` is reached only from Sources (`SourcesScreen.kt:349, 382`) and counts as the Sources section (`aboutSources`, `Navigator.kt:107`). A pinned entry needs its own `Section` that is not "about Sources".
2. **Storage.** No pin list. Proposed in the earlier research as `nav.pinned` in `profile_setting`; it has no kind, no label snapshot, no folder form.
3. **Membership.** One `section` per version (1.1). A pinned "Marvel" library that shares films with "Movies" will lack those films, and the Jellyfin catalogue code drops the second sighting. LIB-01 owns the join table; pins must not ship before it for servers that allow overlap, or must say so.
4. **Folders.** No scope below a source. A folder/SMB/WebDAV source has no sections, and there is no query by path prefix. Hypothesis: `version.path LIKE :prefix || '%'` with an escape and a `LibraryScope.OfFolder` would work on the existing index scan, but cost on 11,000 files is not measured.
5. **Gone libraries.** A removed library silently turns into the whole source page (1.3). A pin must instead say "This library is not on {source} any more".
6. **Dropped kinds.** `homevideos`, `musicvideos`, `boxsets` and Plex's other types never reach `source_section`, so they can not be pinned or even listed.
7. **Search in scope.** `Library.smartSearch` has no scope (stated in the earlier research); a pinned page search would leak the unified library.
8. **Labels.** `SourceLibraryScreen` writes the library name as heading and the source name as first fragment of the subtitle (`SourceLibraryScreen.kt:79-97`), and the page's own tabs switch library in place (`shown` state, line 64), which would change what a pin points to while open. A pinned page must fix its scope.

## 3. The classifier today

Two classifiers exist, and servers bypass the first.

**Media servers** classify items themselves: every catalogue entry is movie or episode, confidence fixed at 0.95 with signal `SOURCE_IDENTIFIED` (`ScanPlanner.kt:155`). A library's `SectionKind` is declared by the server's collection type (1.2), not measured.

**Folders and shares** go through `MediaPathParser.parse` (`MediaPathParser.kt:64-98`):
- Order of decisions: not a video extension -> null; any directory in `discFolders` (BDMV, VIDEO_TS...) -> `DISC_STRUCTURE`; an extras folder or suffix -> `EXTRA`; a sample token -> `SAMPLE`; else an episode if the name carries a marker (standard `S01E02`, episode-only inside a season folder, absolute number, date, mini-series "Part 01"), otherwise **a movie**.
- Only `MOVIE` and `EPISODE` enter the library; the other three kinds are counted in `ScanPlan.skipped` (`ScanPlanner.kt:113-121`) and surface only in `ScanReport.skipped` (`Models.kt:105`). No screen shows the count (grep of `ui/src/commonMain` finds none). A disc folder film is therefore absent without a note.
- Confidence is an additive score, not a probability: a movie starts at 0.55, +0.30 for a year, +0.10 folder agrees, +0.05 release tokens, +0.20 external id, -0.40 weak title (`MediaPathParser.kt:284-341`); an episode starts at 0.45, +0.30 for a standard marker, +0.15 show folder, +0.05 season folder, and so on (`:185-258`). Bands: at least 0.8 HIGH, at least 0.55 MEDIUM, else LOW (`ParsedMedia.kt:44`). `WEAK_CONFIDENCE = 0.55` flags a work as "unsure" (`LibraryMetadata.kt:185, 249`) and `lowConfidenceVersions` feeds the Identify list (`Library.kt:710`).
- **Unknown content:** there is no unknown kind. Home videos, concerts, sports, a talk, a numbered clip folder all become movies with a title from the file name. A bare `Some Film.mkv` is MEDIUM (test `confidenceReflectsEvidence`), `movie.mkv` and `00001.mkv` LOW. Confidence never changes whether a file appears; it only marks the work and fills the Identify list.
- Episodes with no show name are grouped by their folder (`ScanPlanner.grouped`, `:134-140`) and titled after the folder or source. Year hints join a yearless file to a single known year (`Identification.kt:97-106`).
- Category folders (`tv`, `movies`, `anime`, `kids`, `downloads`, ...) are never taken as a title (`MediaPathParser.kt:57-61`). The word `anime` is only a name to ignore; nothing infers "this folder is a shows folder".

**Tests** (`core/src/commonTest/.../MediaPathParserTest.kt`, `IdentifierTest.kt`): clean and scene movie names, folder-year/curated titles, editions and parts, episode markers, multi-episode, season-pack folders, bare numbers in season folders, absolute-numbered anime, dated episodes, extras/samples/discs, technical hints, `corpusRegressions`, `confidenceReflectsEvidence`, `genericFileWithoutUsefulFolderIsLowConfidence`. Library side: `SourceSectionsTest` (per-library reads, inclusion, removal) and `ScanPlanner` tests. Missing: a folder holding both films and episodes read as a mixed page; a source with only season directories and no show folder; a folder of home video; a library scope that shrinks; the skipped-kind counts shown anywhere.

**Gaps (Confirmed unless stated):** no "unknown/other" kind; no per-folder or per-library kind inference from counts; confidence bands are heuristics with no calibration data (Hypothesis: they are right for common release names; no corpus measurement was made); skipped files invisible; a film in a `Season 1` folder is an episode by context (`findSeasonContext`), by design.

## 4. Is there a hierarchical folder browser?

No for the library. Confirmed: `FolderPicker`/`FolderPickerPanel` (`ui/state/FolderPicker.kt`, `ui/screens/FolderPickerPanel.kt`) walks the device's storage one folder at a time so the user can choose a folder to add; it lists directories only and never reads library content. The database has no folder table; the library is a flat set of versions with a path. A folder-structured page ("Anime / Season 2") would be built from `version.path` segments and needs no schema change, but needs a path-prefix scope and a tree read (Recommendation: read distinct first segments below a prefix with counts).

## 5. Proposal

### 5.1 Vocabulary (labels shown to the viewer)

| Word | Means | Where used |
| --- | --- | --- |
| Source | A connection or storage location: "Home Jellyfin", "Kitchen NAS" | Sources page, pin subtitle |
| Library | A browsable collection a server exposes: "Anime", "4K Movies" | Under a source; pinned entry title |
| Folder | A directory on a folder, share or drive source, shown as "Folder" with its path | Folder pins and folder pages |
| Collection | A set of works the viewer or a server made ("Marvel", a box set) | Collections only; never a pin kind in 1.0 |

A pinned entry is titled by its library or folder name; the source name is the second line when width allows (sidebar and TV), and always in the accessible name: "Anime, library on Home Jellyfin". A whole-source pin is titled by the source name and described "Source". The page heading repeats it (`SourceLibraryScreen` already shows the source name beside the library name; keep it). If two pinned entries share a title, the source name is shown as part of the title. An icon per kind (source, library, folder) helps; names alone must still distinguish them.

### 5.2 Pin identity

`PinRef = (kind, sourceId, ref)` with `kind` in `SOURCE | LIBRARY | FOLDER`; `ref` is the server library id for `LIBRARY`, the source-relative folder path for `FOLDER`, empty for `SOURCE`.
- Stored per profile as `nav.pinned` in `profile_setting`, `v1;` then entries in display order. Each entry has a kind letter, the ids and a **last-seen name** so a pin can be drawn while its source is away or its library is gone. Fields are percent-encoded (paths contain `;` `,` `/`). Decoding ignores unknown kinds and fields, as the two existing decoders do.
- The pin follows the library id, not the name: a rename updates the name; a delete-and-recreate (new id) is a different library and the old pin reports "gone" (Plex uuid, if confirmed, would let this be repaired; Hypothesis).
- A folder pin is by path and breaks if the folder is renamed on disk; this is said when it is gone.
- Source removal deletes its pins in `removeSource` (`Library.kt:162`). Profile deletion removes `profile_setting` already.

### 5.3 Which page a pin opens

Re-evaluate on every read from `sectionContents` / `sourceContents` (distinct movies, distinct shows); no stored classification.

| Observed content | Page |
| --- | --- |
| No works yet, scan not done | Reading state; declared kind picks the controls |
| No works, scan done | Empty state naming the library; declared kind picks the controls |
| Films only | Films page, as Movies, scoped |
| Shows only | Shows page, as Shows, scoped |
| Both | Mixed page with All / Films / Shows, default All |
| Folder or share with a folder structure | Same by counts, plus a "Folders" view (section 5.4) |

Thresholds (Recommendation, needing the developer's decision): any non-zero minority gives the mixed page. The alternative, hiding a minority under 5%, was rejected because it hides playable works; instead a declared single-kind library keeps its declared kind as the default segment (a "Films" segment on a Movies library with three stray episodes), and the other kind is one tap away. The 5% figure is not backed by any measurement and is not proposed. Server-declared kind is only a default and a label, never a filter, because the declaration can be wrong (1.2, the earlier research, section 4).

Works Reflux could not classify (low confidence, home video) appear on the same pages as films; a "Needs identifying" count may link to the existing Identify list. Nothing is dropped for a low score; `DISC_STRUCTURE`, `EXTRA` and `SAMPLE` skips get a visible count on the source page ("12 files not listed: discs, extras, samples").

### 5.4 Sources with no clean libraries

For folder, SMB, WebDAV and a server whose only view is `folders`:
- The source page offers a **Folders** view: the first-level directories under the source (or under the current folder) with counts of films and shows beneath each, then the same scoped page for the chosen folder. A folder can be pinned from there (kind `FOLDER`).
- One folder of films: films page (the whole source or folder, by counts). Season directories only: shows page, the folder grouping rule already forms a show per folder. Mixed media: mixed page. Badly organised: everything still lands in the mixed page, ordered by title, with a count of low-confidence works; the viewer's remedy is Identify, not a classifier setting.
- Nothing new is written to the file system or the database schema for classification; `version.path` is enough.

### 5.5 Lifecycle of a pin

| Event | Behaviour |
| --- | --- |
| Library renamed on server | Pin keeps id; name updates at next read; last-seen name used until then |
| Library removed on server | Pin stays, entry marked unavailable; page says "This library is no longer on {source}" with Sources and Unpin; removed from the stored list only when the viewer unpins |
| Library hidden from the unified library (`excluded_section`) | Pin unaffected: the pin opens the source scope, which ignores inclusion (`NAVIGATION.md` section 4) |
| Source switched off (`source.included = 0`) | Pin still works, page says "Not in your library" (existing text) |
| Source away or signed out | Pin stays, existing notes, cards as last seen |
| Source removed | Its pins deleted |
| Source of another profile | Not visible, pin not drawn; the other profile keeps its own pins |
| Profile deleted | Its pins go with it |
| Library kinds Reflux drops (1.2) | Not pinnable until 5.6 reads them |
| Restore from backup, unknown source id | Pin skipped, dropped on next write |

### 5.6 Reading more library kinds (Recommendation)

Keep `homevideos` and `musicvideos` (and Plex's equivalent if it has one, unverified) as `MIXED` libraries; their items are plain video files. `boxsets` stay out: a box set is a collection, not a library, and reading it would duplicate works. Music, books, photos, live TV stay out.

### 5.7 Limits

| Layout | Proposal |
| --- | --- |
| Desktop sidebar, TV rail, tablet rail | Up to 6 pins below Shows (already proposed in the earlier research); the shortest TV and phone-landscape heights are walked before the number is fixed; a seventh is refused with a message naming the first to remove |
| Phone | Not in the bottom bar (four icons). Chip row above Movies and Shows plus a "Pinned" list on the Profile page; pinned entries also in Sources |
| Reorder | Same up/down control as `HomeLayoutScreen` |
| Collapsed sidebar | Icon plus accessible name |

Every number here is a proposal; none was measured.

## 6. What SRC-01 to SRC-04 cover, and what must change

| ID | Already covers | Must be added or changed |
| --- | --- | --- |
| SRC-01 | Pin a source or library, per profile, reorder, remove, source gone / away | State the identity (5.2); add the **folder** kind; keep a last-seen name; library-gone state; the pin opens a fixed scope, not the page's own library tabs; phone placement per D-22 |
| SRC-02 | Films-only page with six states | State "library no longer shared" for a pinned library (today shows the whole source); declared kind is a default only |
| SRC-03 | Shows-only page | None beyond SRC-02's state; episodes from other sources are named |
| SRC-04 | Mixed page, All/Films/Shows, "Series" mark | Page choice by observed counts and the minority rule (5.3); default segment from declared kind; Folders view for unclean sources |
| LIB-01 | Join table for membership | Pins rely on it; a pinned library must list items that belong to two libraries |
| LIB-02 | Pinned library as a nav entry | Same mechanism as SRC-01; no separate work |

## Proposed requirements

| Proposed item | Extends | Kind | Behaviour wanted | Acceptance criteria | Platforms | Depends on | Suggested tests / harness | Risk |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Pin identity and storage | SRC-01 | feature | `PinRef(kind, sourceId, ref)` stored per profile with a last-seen name | A pin survives restart; absent for another profile; unknown field or kind in the stored value is ignored; removing the source deletes its pins | All | SRC-01 | `PinStorageTest`, `ProfileIsolationTest` addition | Medium: encoding of paths |
| Pin a library from the source's library list | SRC-01 | feature | A "Pin to sidebar" control on each library row under an opened source, and on the source | Reachable by touch, pointer, keyboard, controller and remote; pin shows in the sidebar in one action; unpinning from the entry | All | pin identity | `SourcesUiTest` additions; remote-focus test | Medium: focus order |
| Pinned entry is its own section | SRC-01, LIB-02 | feature | A parameterised `Destination` section, not counted as Sources, with name and icon | Choosing it replaces the stack; Back goes Home; the rail's order tests pass with 0 to 6 pins | All | pin identity | `NavigationTest`, `RailEntryTest`, `SidebarCollapseTest` | Medium |
| Library gone state | SRC-02 | confirmed defect | A removed library shows "no longer on {source}", not the whole source | After a scan without the library the pinned page says so, offers Sources and Unpin | All | none | `SourceSectionsTest` addition for the page model | Low |
| Fixed scope for a pinned page | SRC-01 | UX improvement | A pinned page does not switch libraries in place | No library tabs on a pinned page; heading names library and source | All | pinned section | `SourcesUiTest` | Low |
| Page chosen by observed counts | SRC-04 | feature | Films, shows or mixed page from distinct counts; declared kind is only a default | Fixtures: 0/0, N/0, 0/N, N/1 give the page stated in 5.3; no work hidden; no work twice | All | LIB-03..06 | `PinnedPageKindTest` over `sectionContents` | Low |
| Item in two libraries on a library page | LIB-01 | feature | Second sighting kept (join table) | An item in two Jellyfin libraries is in both pinned pages | All | LIB-01 | fixture server test (decide ids first) | Medium |
| Folder scope and Folders view | SRC-01 | feature | `LibraryScope.OfFolder` by path prefix; first-level folder list with counts; pin a folder | Prefix `A/B` matches `A/B/x` not `A/Bc/x`; escapes `%` `_`; folder pin of a share lists only its works; time on 11,000 files recorded | All | SRC-01 | `FolderScopeTest`, 11,000-file harness | Medium: cost |
| Skipped files visible | none (new) | UX improvement | Count of discs, extras and samples not listed, on the source page | The count equals `ScanReport.skipped` for the last scan; hidden when zero | All | none | `SourcesUiTest`, `ScanPlanner` test | Low |
| Home videos and music videos libraries | SRC-04 | investigation then feature | Read `homevideos` and `musicvideos` as mixed libraries | Fixture with each type lists them; box sets not duplicated | Jellyfin | none | `JellyfinLibrariesTest` additions | Low |
| Plex library identity | LIB-01 | investigation | Confirm whether a stable `uuid` exists and whether one file in two sections has one or two keys | Result recorded with the fixture response | Plex | none | fixture server run | Low |
| Classifier corpus for mixed folders | none (new) | investigation | Measure the parser on a labelled set of films, season folders, home video and bad names before any threshold changes | Table of expected vs parsed kind and level; no threshold change without it | All | none | `MediaPathParserTest` corpus | Low |
