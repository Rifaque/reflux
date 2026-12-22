# Library organisation, source pinning, Home discovery and Downloads: research

Stage 1 research for the 1.0 completion scope, read against the code at `rc-1` (97617b7), 2026-12-13. It covers what exists, what is missing and the design for it. Nothing here is implemented or decided. The earlier plan is in [V1.1](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) and [its research](../../research/V1.1-LIBRARY-RESEARCH.md); where they differ from the code, the code is taken as right and the difference is listed under "Contradictions".

Evidence labels: **[R]** repository (path, symbol), **[O]** official external documentation, **[T]** third-party product page, **[I]** engineering inference. Confidence is high unless stated. Paths are relative to the repository root and are not links.

## 1. Summary

| Capability | Status | Evidence | Tests that exist | Gap |
| --- | --- | --- | --- | --- |
| Sort Movies and Shows | Missing | [R] `Library.sq` `presentMovies`/`presentShows` order by `COALESCE(metadata.sort_key, item.sort_key), item.year`; `BrowseScreen` has no controls | none for sorting | Sort model, controls, persistence |
| Filter Movies and Shows | Partially implemented (search only) | [R] `core/search/SmartQuery.kt` parses kind, watched, in progress, favourite, resolution, HDR, genre, people, year range, runtime; `SmartSearch` evaluates it | `SmartSearchTest`, `SmartLibraryTest` | No grid filters; no source/library, rating or audio dimension; genres read from provider rows only (section 2) |
| Multi-library membership | Missing | [R] `version.section`, `library_source_id`, `library_section` are single-valued; `JellyfinSource.catalog` de-duplicates by item id | `SourceSectionsTest` (single membership) | Join table, migration 8, adapter change, scoped queries |
| A source or library as a page | Implemented, needs refinement | [R] `LibraryScope.OfSource`, `Destination.SourceLibrary`, `SourceLibraryScreen` | `SourceSectionsTest`, `SourcesUiTest` | Reached only from Sources; movies and shows mixed in one title-ordered grid with nothing to tell them apart; no sort/filter |
| Pin a source or library to the navigation | Missing | [R] `PrimaryDestinations` is a fixed list of four `data object`s in `ui/state/Navigator.kt` | `NavigationTest`, `RailEntryTest`, `SidebarCollapseTest` (fixed set) | Parameterised section, per-profile pin list, phone placement |
| Home rows and layout | Implemented, needs refinement | [R] `library/Home.kt` `Library.home()`, `HomeLayout`; `HomeLayoutScreen` | `SmartLibraryTest.homeFeedForAFreshLibrary`, `HomeSuggestionsTest`, `FeaturedTest`, `HomeChoicesTest` | No discovery rows (section 5); no row limit, per-row options or pinned rows |
| Collections | Partially implemented | [R] `library/Collections.kt` (franchise, manual, smart) with no caller in `ui` except Home's franchise rows | `SmartLibraryTest.franchisesAppearWithTwoPresentMovies`, `manualAndSmartCollections` | No screens; franchises need a provider that supplies them |
| Downloads: queue, pause, resume, cancel, retry, failed, completed, storage, versions | Implemented and verified (automated) | [R] `library/Offline.kt`, `core/offline/Offline.kt`, `DownloadsScreen`, `OfflineModels.kt` | `OfflineTest`, `DownloadsUiTest`, `OfflineUiTest` | See section 7 for what is not there |
| Downloads: show grouping, season grouping, destination choice | Partially implemented / Missing | [R] `groupDownloads` groups by show only; storage place is fixed per platform | `DownloadsUiTest.aShowsEpisodesAreGatheredUnderTheShowAndAFilmStandsAlone` | Season level, queue reordering, bulk actions, destination |
| Navigation download indicator | Implemented, needs refinement | [R] `RefluxApp.kt` `DownloadBadge`, `downloading(app)` | `DownloadsUiTest` (`downloadingSaid`) | Static and bright; says nothing about progress or failure |
| Watched and favourite controls | Implemented, needs refinement | [R] `DetailsScreen`, `QuickView`, `Artwork.kt` `StateBadges` | `QuickViewUiTest`, `CardLayoutTest` | Inconsistent across surfaces (section 8) |

## 2. Fields to sort and filter on (question 1)

### Where each value lives

| Value | Stored in | Null when | Supplied by |
| --- | --- | --- | --- |
| Title key, sort key | `item.title_key`, `item.sort_key`; `metadata.sort_key` overrides | never | every source (parsed or catalog title) |
| Year | `item.year`; resolved `ItemMetadata.releaseDate` | a file name without a year and no match | catalog sources and provider; folders only from the name |
| Date added | `item.added_at` | never | **Reflux's scan time**: `PlanApplier` writes `added_at = time` and `insertItemIfAbsent` never updates it. A source's own date is read but goes to `version.modified_at` (Jellyfin `DateCreated`; Plex `updatedAt`, else `addedAt`; a folder's file time) |
| Rating | `metadata.rating`, `source_metadata.rating`, resolved in `ItemMetadata.rating` | no provider match and no server | Jellyfin `CommunityRating`; Plex `audienceRating` or `rating`; Trakt when online lookups are on (the default, setting `metadata.online`). Not from folders, SMB or WebDAV on their own |
| Runtime | resolved `ItemMetadata.runtimeMinutes`, else `version.duration_ms` | not matched and not probed | Jellyfin `RunTimeTicks`, Plex `duration`, provider, or the probe (`probePending` takes 50 files per pass) |
| Genres | `metadata.genres`, `source_metadata.genres` (newline text), resolved in `ItemMetadata.genres` | as rating | as rating |
| Last watched | `watch_state.last_played_at`, per profile and per playable | never played | Reflux and server sync |
| Progress | `watch_state.position_ms`, `duration_ms`, `completed` | unplayed | as above |
| Resolution, HDR | `version.width`, `height`, `dynamic_range`, `dolby_vision_profile` | file not yet probed (folders, SMB, WebDAV) | catalog sources at scan; others after the probe |
| Audio | `track` rows | not probed | not in `versionFacts`, so not available to search or filters today |
| Source, library | `version.library_source_id`, `library_section` | `library_section` null for folders and shares | all sources |

[R] `library/.../Library.sq` (`item`, `version`, `metadata`, `source_metadata`, `watch_state`), `Descriptions.kt` `resolvedMetadata`, `PlanApplier.kt`, `JellyfinSource.kt` (lines 574-579, 652), `PlexSource.kt` (lines 201-205, 290).

Findings that change the design:

1. **"Date added" is the scan date.** After the first scan of a library every work shares nearly one value, so a sort on `item.added_at` is meaningless there. A usable value is the earliest `version.modified_at` of the work's included versions (for a show, the latest over its episodes, as `recentlyAdded` already does with `MAX(episode.added_at)`). For a folder that is file time, which is the time the file was copied, not released; for Jellyfin and Plex it is the server's date. [I] medium confidence: needs a check against real servers and the 11,000-file fixture.
2. **Smart search reads genres from provider rows only.** `metadataFacts` is `SELECT item_id, genres, runtime_minutes, release_date FROM metadata`, so a work whose genres exist only in `source_metadata` (a Jellyfin or Plex item without a provider match) has no genres in search, in the "genre" Home rows' search, or in a genre filter built on it. Cards and details use the resolved metadata, which does include them. A grid filter must use the resolved value, not `metadataFacts`.
3. **A show has no watch state of its own.** `setWatched` writes one row per episode (`Library.kt` `setWatched`, `playableIdsOf`). Show-level watched, in progress and last watched are derived, as `SmartSearch.Facts` does (`episodesWatched`).
4. **Metadata completeness varies by source kind.** Folders, SMB and WebDAV have year and (after a probe) resolution and HDR; rating and genres only with a provider match. Options must be offered only when at least one work in the scope has the value.

### Movies

| Option | Meaningful | Data supports | Caveat | Recommendation |
| --- | --- | --- | --- | --- |
| Sort title A-Z / Z-A | Yes | Always | Leading articles ignored (`TitleText.sortKey`) | Offer, default |
| Sort year, newest / oldest | Yes | Mostly | Null years last in both directions | Offer |
| Sort date added | Yes | Only with the corrected value above | Scan date makes it constant | Offer after the value is fixed; until then omit |
| Sort rating | Yes | Servers and matched works | Null last; scales differ (community vs audience) | Offer when the scope has at least one rating |
| Sort runtime | Yes | Servers, matched or probed | Null last | Offer when the scope has runtimes |
| Sort recently watched | Yes | `last_played_at` | Only played works; others after, by title | Offer |
| Sort progress | Marginal | `position/duration` | Only in-progress works have one; overlaps the "In progress" filter and Continue Watching | Omit as a sort; keep the filter |
| Filter genre | Yes | Resolved metadata | OR within the genre set; list built from the scope's actual genres | Offer |
| Filter year / decade | Yes | `item.year` | Decade buckets from present years only | Offer decade buckets |
| Filter watched / unwatched / in progress | Yes | Watch state | Single choice of the three | Offer |
| Filter favourite | Yes | `favorite` | Per profile | Offer |
| Filter resolution | Yes | Probed or catalog | Works not yet probed are excluded, which can mislead; show "not checked yet" count | Offer as "at least" levels (4K, 1080p, 720p) as `SmartQuery.minHeight` does (10% tolerance) |
| Filter HDR / Dolby Vision | Yes | `dynamic_range` | Same as resolution | Offer with resolution under "Picture" |
| Filter audio (Atmos, 5.1) | Yes | `track` | Not in any fact query today | Omit until `versionFacts` carries it (research required) |
| Filter source / library | Yes | `library_source_id`, `library_section` | Needs membership (section 3) for a work in two libraries | Offer; one option per source and per library |

### Shows

| Option | Meaningful | Data supports | Caveat | Recommendation |
| --- | --- | --- | --- | --- |
| Sort title | Yes | Always | | Offer, default |
| Sort year | Yes | `item.year`, provider | First-air year; a show's `item.year` may be null for folders | Offer |
| Sort date added | Yes | Latest episode's value | Meaning is "new episodes", not "new show" | Offer, labelled "Latest episode added" |
| Sort rating | Yes | Resolved rating | As movies | Offer when present |
| Sort runtime | No | A show's runtime is one episode's, if anything | Misleading | Omit |
| Sort recently watched | Yes | max over episodes | Derived | Offer |
| Sort progress | Marginal | Derived (watched episodes of present episodes) | A show with 3 of 10 watched vs 9 of 100 | Omit as a sort |
| Filter genre, decade, favourite | Yes | As movies | | Offer |
| Filter watched / in progress / unwatched | Yes | Derived from episodes (`Facts.document`: watched = all present episodes, in progress = some) | A show with a new unwatched episode flips from "watched" to "in progress" | Offer; say the rule in the control's description |
| Filter resolution / HDR | Yes | Aggregated over episodes' versions (`SmartSearch.facts` takes the maximum height and any range) | "Has any 4K episode", not "all 4K" | Offer, worded "Has 4K" |
| Filter source / library | Yes | | A show may span sources | Offer |

### Combination, clearing, persistence

- Between kinds of filter: AND. Within one kind (several genres, several libraries): OR, because choosing "Comedy" and "Horror" and getting only works that are both surprises people. This differs from `SmartQuery.matches`, which requires all genres (`containsAll`); the typed search keeps its meaning, the grid control differs. Say so in the control's text.
- A filter that yields nothing says why and offers "Clear filters". "Clear all" is always visible while any filter is active, and the active filters are listed as removable chips (B-038 acceptance: clearable, no misleading options).
- Persistence: `profile_setting` (key, value text), like `HomeLayout.KEY = "home.layout"` encoded `v1;continue,-recent,...` and `SubtitleStyle.KEY = "subtitles.style"` encoded `v1;size=100;pos=...`. Proposed keys `library.view.movies`, `library.view.shows` and, for a pinned page, `library.view.source:<sourceId>` or `library.view.source:<sourceId>/<section>`, value `v1;sort=year-desc;genre=Comedy|Drama;watched=unwatched;fav=1`. Decoding ignores unknown fields and falls back to the default (as both existing decoders do). Profile deletion removes them (`Profiles.kt` calls `deleteProfileSettingsOf`); they are a viewer preference, not history.
- Performance: `movies()` and `shows()` already load every entry for the grid (`BrowseScreen` `libraryState`), so sorting and filtering can run over the loaded list with one facts read; changing a control need not query again. There is no index on `item.added_at` or on any metadata column; none is needed if the work stays in memory. The budget is B-038's: the 11,000-file fixture of `SearchPerformanceTest` (`-Preflux.perf=true`). No timing for sort/filter exists; this report does not invent one.

## 3. Multi-library membership (question 2)

**Current model.** [R] Jellyfin and Plex sources implement `SectionedSource`; each `CatalogEntry` carries one `section`. `version.section` holds it, `recomputeVersionLibraries` copies it to `library_section` (or, for a downloaded copy, takes the origin version's), and `recomputeInclusion` sets `version.included` from the source switch and `excluded_section`. All scoped reads (`presentMovies`, `presentShows`, `presentSeasonsOfShow`, `presentEpisodesOfSeason`, `presentPlayables`, `versionsOfItem`, `itemAvailabilityOf`, `sectionContents`) test `version.library_source_id = :source AND (:section IS NULL OR version.library_section = :section)`. A version is unique by `(source_id, path)`; its id is derived from the location.

**Jellyfin lists an item in the first library only: true of Reflux's adapter.** `JellyfinSource.catalog` walks each library with `ParentId`, keeps a `seen` set of item ids and skips a repeat (`if (item.string("Id")?.let(seen::add) == false) continue`); the comment states "An item in two libraries is listed once, in the first". [R] Whether Jellyfin itself returns the same item id under two libraries was not verified against its documentation or a server; the official page was not opened. Research required (a fixture server with two libraries over one folder settles it).

**Plex.** The adapter lists each section with no de-duplication, and a version's path is `items/{ratingKey}/{part key}`. If Plex gives the same file two rating keys (one per section), the work would already show two versions from one source, each with its own section, which is the "duplicate" symptom rather than membership. [I] low confidence: unverified, needs the same fixture.

**Migration 8 (proposal).**
- New table `version_section(version_id, source_id, section_id)`, primary key over all three, index on `(source_id, section_id, version_id)`. Backfill in the migration from `version.library_source_id`/`library_section` where the section is not null. Keep `version.section`, `library_*` as the primary membership so older reads and downloads still work. SQL stays within SQLite 3.18 (stated in `Library.sq`).
- `CatalogEntry.section` becomes `sections: List<String>` (or keeps `section` and adds `alsoIn`). `ScanPlanner` already round-trips the section through `encodeCatalogEntry` (lines 409, 472) so an offline re-plan keeps it; that encoding needs the list too.
- `PlanApplier` writes the membership set per version and deletes rows for libraries it left, in the same transaction as the version.
- Scoped reads change to `EXISTS (SELECT 1 FROM version_section WHERE ...)` when a section is given; the source-only form is unchanged. `recomputeInclusion`: included when any membership's library is included (a work in an excluded "Marvel" and an included "Movies" stays in the unified library).
- Downloads: `recomputeVersionLibraries` takes the origin's primary section; a copy's membership should follow all of the origin's rows.

**Risks.** De-duplication: unified lists already de-duplicate by work; membership adds no duplicates there, but a source page for "All" must count a work once (`COUNT(DISTINCT)` already). Profile visibility: `visible` derives from the library's source, which does not change within a membership. Stale membership when an item leaves one library but stays in another needs the delete step above. `ProfileIsolationTest` (every query is profile-bound, `everyQueryIsBoundToTheActiveProfile` scans the SQL) must cover the new queries; `ProfileMigrationTest`, `MetadataMigrationTest`, `LibraryDowngradeTest` and `OlderSchemas.kt` carry the migration fixtures to extend. An older build keeps refusing the migrated library and leaves it untouched (`LibraryDowngradeTest`, `NewerLibraryException`), so going back after migration 8 needs a copy of the library made before it.

## 4. Source pinning (question 3)

### What exists

- `LibraryScope.OfSource(sourceId, section: String? = null)` works for every source: folders, SMB and WebDAV have no sections and use `section = null`; servers use a library id. [R] `library/Models.kt`.
- `Destination.SourceLibrary(sourceId, section)` and `SourceLibraryScreen` render it; they are reached only from Sources ("Open" on a source, the chevron on a library row, `SourcesScreen.kt` lines 349, 382). `aboutSources` makes the Sources entry the lit one while it is open.
- **What decides movies-only, shows-only or mixed.** For servers, the adapter's `SectionKind` (`MOVIES`, `SHOWS`, `MIXED`; Jellyfin `movies`/`tvshows`/else `MIXED`, Plex `movie`/`show`), stored in `source_section.kind`. For folders and shares nothing is declared; only counts exist: `sourceContents` and `sectionContents` return movie and show counts. A declared kind can be wrong for what a library holds, so counts decide the page.
- **A mixed grid exists today.** `sourceLibraryModel` builds `movies(scope) + shows(scope)` sorted by title key and hands them to `PosterGrid`. Cards do not say film or show: `MediaCard.caption` is the year for both, and `StateBadges` has no kind mark. A film and a show of one title sit together unlabelled. Show cards also carry no watched mark or progress (section 8).
- Search in scope: `Library.smartSearch` has no scope parameter (`presentPlayables(null, null)` in `SmartSearch.facts`), so searching inside a pinned page would search the unified library. Missing.

### Design of the pinned page

One component, `SourceLibraryScreen`, extended; no parallel model. The page is the existing scoped read plus the section 2 sort/filter model and a kind filter.

| Case | Behaviour |
| --- | --- |
| Movies only | Poster grid of films; heading "N films"; sort/filter as Movies |
| Shows only | As Shows |
| Mixed | One grid; a "Films / Shows / All" segment above it (default All, persisted per page); each show card carries a small "Series" mark, films none, and the screen-reader description says "show" |
| Empty | Existing text ("No movies or shows here yet", "Reading X..." before the first scan); no sort/filter controls |
| Source away | Existing note "Can't be reached... listed as last seen"; cards dimmed as unavailable ones are; pin stays |
| Signed out | Existing "Needs signing in again" note; pin stays |
| Partly accessible | A server library the account can no longer list leaves `source_section`; the pin shows "This library isn't available" with a link to Sources, not an empty grid |
| Unresolved metadata | Works with only filenames appear with their parsed title; sorts put null rating/year last; an "Unidentified" count is not needed on this page (Identify and diagnostics own it) |
| Duplicates | A work on this source with several versions is one card; the scope shows only this source's versions (`NAVIGATION.md` section 4) |
| Focus and Back | A pinned entry is a navigation section: choosing it replaces the stack (`Navigator.show`); Back goes Home. First card takes focus when there are cards; with none, the Sources button does (existing) |

**Navigation shape.** `Destination.Section` is sealed with `data object`s and `PrimaryDestinations` is a fixed list (`Home`, `Movies`, `Shows`, `Search`); the rail, the bumpers, Ctrl+1 to Ctrl+6 and `NavigationTest`, `RailEntryTest`, `SidebarCollapseTest` depend on that order. A pinned entry needs a parameterised section (for example `Destination.Pinned(sourceId, section)`) listed between Shows and Search or after Shows, with a name and an icon. [I] Up/Down in the rail walks "primary four, then utility"; pinned entries extend the first group.

**Placement.** Desktop sidebar and television rail: below Shows, ordered as the viewer arranged them; hidden from the rail when none are pinned. Tablet rail: the same, with the label under the icon, so names must be short (truncate with the full name for assistive technology). Phone: not the bottom bar (the research already says so; four icons only). Candidates: a chip row at the top of Movies and Shows listing pinned pages, and an "Library pages" list on the Profile page under More. Open decision (section 12).

**Storage.** `profile_setting` key `nav.pinned`, value `v1;<sourceId>,<sourceId>/<section>,...` in display order (the `HomeLayout` encoding style). Per profile, so another profile's sources (which are per-profile accounts, `source.profile_id`) never appear. Limit: six, a count the rail's height on a phone's landscape rail and a television's can hold ("a phone's short side has the height for the library and one more", `NAVIGATION.md` section 3); the limit is a proposal needing a walk on the shortest windows. Ordering: user order, moved with the same up/down control `HomeLayoutScreen` uses.

**Pin removed or source removed.** On read, a pin whose source is gone (or whose section is no longer in `source_section` while the source is present and has read) is skipped, and dropped from the stored value at the next write. While a source is merely away its pin stays. `SourceLibraryScreen.Removed` already handles a page open when its source goes.

**Where to pin.** From a source's page and from its row in Sources: a "Pin to navigation" switch. Removing a source removes its pins with it (`Library.removeSource` is the place).

## 5. Home discovery (question 4)

### Rows today

[R] `Library.home()` builds, in order, each only when it has entries (minimum in brackets): Continue Watching (1), Recently Added (1), Favorites (1), Ready to Watch (4; unwatched **films**, sorted by rating), Stunning in 4K HDR (4; search "4k hdr"), one row per franchise (2), TV Shows (1), up to four genre rows (4 each; the library's most common film genres, ties alphabetical), Movies (1). `rowLimit` defaults to 20 per row. Home then applies the profile's `HomeLayout`: sections shown/hidden and ordered (`HomeSection`: continue, recent, favorites, unwatched, quality, franchise, shows, genre, movies). The hero is not a row.

- Determinism: rows are deterministic functions of the library, watch state and favourites. The hero is deterministic per viewer and day (`Featured.choose`, stable hash of `viewer:day`); suggestions are shuffled with a seed from `viewer:session`. Nothing uses a network call beyond metadata already stored.
- The KDoc says rows "never repeat their whole content"; no cross-row check exists in `home()`. A library of 4 unwatched films gives the same four in Ready to Watch and in a genre row. [R] absence of code, `Home.kt`.
- Recently Added: `recentlyAdded` orders by `added_at` (scan time), so after the first scan the order is by title (`ORDER BY latest_added_at DESC, item.sort_key`). Meaningless until later additions exist.

### Against the V1.1 list

| Wanted row | Status | Needs |
| --- | --- | --- |
| Because you watched X | Missing | X = most recently completed film or show; candidates sharing a genre and decade (or a provider collection); at least 4; exclude watched; title names X. Needs resolved genres on candidates (finding 2 in section 2) |
| Your genres | Missing | Rank genres by the profile's completed works instead of by library counts (today's `topGenres`) |
| Unwatched favourites | Missing | Favourites minus completed; trivial from `favorites()` and watch state |
| Hidden gems | Missing | High rating, never played, "added more than 30 days ago": that last test cannot use `item.added_at` (scan time); use the corrected date added (section 2) |
| Meaningful Recently Added | Missing | Show the row only when additions span more than one scan; otherwise omit |
| Next episode | Implemented | Continue Watching and Next Up (`continuations`) |
| Franchise collections | Implemented | Needs provider collections; Trakt supplies none (DECISIONS 2026-11-15) |
| Every row says why | Missing | Titles are fixed strings; explanations need a subtitle line in `HomeRow` |

### HomeLayout and "customisable Home sections"

Already there: per-profile show/hide and reorder of nine section kinds, reset, stored as `home.layout` (`HomeLayout.encode/decode`, tolerant of new sections); `HomeLayoutScreen`. Missing from the V1.4 text:

- Per-row options: item limit (`rowLimit` is a function default, not a setting), wide or poster cards, "see all" availability.
- Separate control of individual genre or franchise rows: `GENRES` and `COLLECTIONS` are each one switch for all their rows.
- Pinning a user collection, a smart search, a source or a library as a row. User collections never reach Home (`home()` reads `franchises()` only).
- Discovery rows (above) as new `HomeSection` values. `HomeLayout.decode` already inserts unknown newer sections in their default place, so adding them is backward compatible.

## 6. Collections (question 5)

**Engine.** [R] `library/Collections.kt`: `MediaCollection` is `Franchise` (provider, shown once two films are present, read-only), `Manual` (a list, `user_collection_item` rows) or `Smart` (a saved query text in `user_collection.smart_query`, evaluated with `smartSearch` each time). Functions: `userCollections`, `createCollection`, `renameCollection`, `deleteCollection`, `addToCollection`, `removeFromCollection`, `collectionEntries`. Collections are per profile (`profile_id` columns; removed with the profile). Memberships follow a merged work (`moveCollectionMembership`, `deleteCollectionMembershipOf` in `Library.sq`). Tests: `SmartLibraryTest` (franchises, manual and smart), `ProfileIsolationTest`.

**Missing.** No screen lists, opens, creates, renames, edits or deletes a collection; no control adds a work to one (no menu on cards or details); no Home row for user collections; no entry in navigation. `MediaCollection.Franchise` has artwork but `Manual` and `Smart` have none (a collage or first-poster rule is needed for a grid of collections).

**Smart collections and the filter model.** A smart collection stores a natural-language string and relies on the parser's vocabulary at read time, so it can change meaning when the vocabulary or the library's genres change. The section 2 filter model (sort, genres, decade, watched, favourite, resolution, source) is richer than `SmartQuery` (no source, rating, sort). Two options: (a) keep storing text and add the new dimensions to `SmartQuery` (one language, but typed search gains words for source and rating); (b) store the grid's encoded view (`v1;sort=...;genre=...`) as the smart definition. (b) gives "Save this view as a collection" for free and is explicit. [I] recommend (b) with (a) still readable for existing rows. Open question.

## 7. Downloads (question 6)

### State machine today

[R] `core/offline/Offline.kt` `DownloadState`: `QUEUED`, `PREPARING`, `DOWNLOADING`, `PAUSED`, `COMPLETED`, `FAILED`, `CANCELLED`, `UNAVAILABLE`; failures: `INSUFFICIENT_STORAGE`, `SOURCE_UNAVAILABLE`, `INTERRUPTED`, `STORAGE_UNAVAILABLE`, `MEDIA_GONE`, `NOT_ALLOWED`, `UNKNOWN`. `library/Offline.kt`:

| Transition | Trigger | Effect |
| --- | --- | --- |
| enqueue | Download confirmed in the sheet | row `QUEUED` (id = hash of the origin version id, unique per origin); subtitles registered |
| QUEUED to PREPARING to DOWNLOADING | worker loop takes the oldest `QUEUED` by `created_at`; one copy at a time | resumable from `.part` file bytes |
| pause | button | `PAUSED`, bytes kept |
| resume or retry | button, or asking again for the same work (`resumeStopped`) | `QUEUED` |
| automatic retry | at start and on library refresh (`retryWaiting`) for `SOURCE_UNAVAILABLE` and `INTERRUPTED` | `QUEUED` |
| cancel, remove | button; completed copies ask first | row, file and subtitle files deleted; the work stays in the library |
| complete | last byte | `COMPLETED`; `syncDownloads` registers the copy as a version in `DownloadsSource` |
| restart | application start | `PREPARING`/`DOWNLOADING` become `QUEUED`; nothing runs with the app closed (documented, `OFFLINE.md`) |

Storage: a reserve of the larger of 500 MB and 5% is never used; committed bytes of active and paused copies are subtracted (`StoragePolicy`, `Offline.storage`). Versions: the planner picks one per work (`OfflinePlanner`); a second version of a work is a second download row and a second line. Duplicates: an already kept or running work is skipped with a reason (`ALREADY_ON_DEVICE`, `ALREADY_DOWNLOADING`). Where copies live: fixed per platform (app internal storage on Android; the data directory on desktop); not user-selectable.

### Against the requested list

| Item | Status | Evidence |
| --- | --- | --- |
| Poster artwork | Implemented | `DownloadRow` 44 to 52 dp poster; show heading poster |
| Episode grouping | Implemented | `groupDownloads`: two or more episodes of a show under the show |
| Season grouping | Missing | Groups key on the show only; ordered by season then episode but with no season heading |
| Progress | Implemented | thin bar plus "Downloading · 45%" and "x of y"; detail pages show a ring per episode |
| Queue | Partially | Section "Downloading" lists queued, active and paused in creation order; cannot be reordered; no "pause all"/"resume all" |
| Pause, resume, cancel, retry | Implemented | per-line icons (`DownloadRow`) |
| Failed | Implemented | "Didn't finish" with the reason from `Problems.download`; Try again, Remove |
| Completed, storage | Implemented | "On this device"; summary "n on this device · size · available" |
| Multiple versions | Partially | Each version is its own line with a version string; no grouping under the work |
| Duplicates | Implemented in planning; not shown | skip reasons appear in the sheet, not on the page |
| Download destination | Missing | fixed by platform |
| Sorting, filtering, bulk remove | Missing | the page has one fixed order; "Remove all from this device" exists only in the work's sheet |
| Show all downloads of a source | Missing | no source grouping or storage by source |
| Per-profile visibility | Partially | `visibleDownloads` shows the active profile's copies (those of its own accounts) **and every copy with `profile_id IS NULL`**, which is a copy from a shared source; V1.5's text ("every profile sees every download") is true of shared sources only |

### The navigation indicator

[R] `RefluxApp.kt`: `downloading(app)` reads `visibleDownloads().any { it.active }` through `offlineState`, which reloads on each `downloadRevision` tick (throttled by `DOWNLOAD_PROGRESS_MS`). `active` is `QUEUED`, `PREPARING` or `DOWNLOADING`. `DownloadBadge` is a 14 dp disc in `RefluxColors.contentPrimary` with a 10 dp download arrow in the background colour, placed at the top end of the Downloads entry (rail, sidebar), or of the **profile button** on a phone, where Downloads is not an entry. There is no animation; the code comments and `OFFLINE.md` item 6 call it "a small dot that does not move" although it is an arrow badge since B-047.

Why it may displease [I], not measured with users: it is the brightest filled shape in the rail and competes with the lit selection mark; it never moves, so it says "something" and not how far; paused, failed and finished states show nothing (a failure is invisible from anywhere but the page); on a phone it sits on the profile avatar and reads as a profile notification. No dwell or settle: it appears at the first queued item and disappears at the last.

Proposal: a thin progress arc around the Downloads icon (overall bytes of active and queued copies), tinted like secondary content; a small neutral mark while something failed and has not been seen; nothing when idle. On a phone the mark belongs on the profile button only with a text name ("Downloads") in the More list as well. Motion obeys the project's reduced-motion rule (`Motion.kt`). Acceptance in section 10.

### Grid or list

Evidence: the page today is a list with thumbnails, 44 to 52 dp wide, and the developer's requirements name poster artwork and season grouping. Lists suit the **queue and failures**: each line needs a state, a size, a progress bar, and up to two actions; actions beside a line are reachable by a remote (`DownloadsUiTest.aRemoteReachesEveryDownloadControl...`). A poster grid suits **kept works**: the content is a library of things to open, the same poster grid as Movies and Shows would apply, and the state is a mark (the card already has the filled "downloaded" mark in its caption and a partial outline mark). [I] Proposed layout:

1. Top: summary (count, size, available) and the actions "Pause all"/"Resume all" when relevant.
2. "Downloading" and "Didn't finish": a list as today (in queue order), with reorder up/down on the queue.
3. "On this device": a poster grid of works (films, shows) with size and episode count on the caption; opening a show goes to a downloads view of that show: season headings with episode lines and sizes and a per-season "Remove season". Versions of one film shown as one card with a "2 versions" caption and expanded in its page.
4. Sort for the grid: recently added, title, size; a "Sources" filter for storage by source.

Transitions: queued (waiting icon, "Waiting") to downloading (bar, percent, speed not shown) to completed (line leaves "Downloading" and appears in the grid with the filled mark, one announcement "Downloaded: title"); failure moves the line to "Didn't finish" with its reason and keeps its place after retry; pause keeps its place with a muted bar. A line that moves between sections should move with the existing page motion and focus rules ("when a line goes, focus goes to the one after it", `DownloadsScreen`). Why not grid everywhere: a grid hides per-copy state and actions; why not list everywhere: a hundred kept films as thumbnail lines is a poor way to browse. This is a proposal; there is no user research in the repository on it.

## 8. Watched and favourite controls (question 7)

| Surface | Watched | Favourite | Download |
| --- | --- | --- | --- |
| Details (film, show, episode) | Icon button, always the same check glyph; state is a lit background (`selected`); label flips "Mark as watched" / "Mark as unwatched" for assistive technology only | Icon button, glyph flips heart/filled heart; no `selected` background | Glyph flips download/downloaded; `selected` background when kept; label says Downloading / didn't finish |
| Quick View | **Absent** | Heart with filled glyph and `selected` | Glyph and `selected` |
| Poster card | Check mark top end if the work is complete; progress bar bottom | **No persistent mark.** A heart appears only under a pointer; screen readers get an action | Small mark before the caption (filled kept, outline partly) |
| Wide card (Continue Watching) | progress | none | as above |
| Episode row | Check icon at the row's end, `stateDescription = "Watched"`; no toggle on the row | n/a | mark beside the row with a ring while downloading |
| Grid or row context | no menu; a card's Menu/long-press/X opens Quick View | none | none |
| Home | Favorites row; no "see all" (`seeAll = null`) | | |

[R] `DetailsScreen.kt` 365-400, `QuickView.kt` 117-135, `Artwork.kt` `StateBadges`, `PosterCard`, `Caption`, `describe`.

Feedback: [R] `AppState.setWatched` and `toggleFavorite` run the write, then `invalidate()` and reload; there is no optimistic flip, no animation of the control and no confirmation, except `removeFavorite` ("Removed from your favorites."). Whether the watched flip waits for server calls (`setWatchedEverywhere(..., sources)`) was not traced; if the call to the server precedes the reload, a slow server delays the control. Research required.

Inconsistencies:
1. Watched is not in Quick View; favourite is not visible on a card at rest.
2. Details: watched lights a background and keeps one glyph; favourite changes glyph and lights nothing; download does both. Three different "on" treatments in one row.
3. Show cards: `MediaCard.watched` reads `entry.watchState`, and a show has no watch state of its own (section 2, finding 3), so a fully watched show shows no check and a started show no progress bar. [I] high confidence from code; a test on a fixture settles it.
4. A show or season can be marked watched from its page (it applies to all episodes), but its page and cards derive their state differently.
5. A touch user can toggle favourite only from Details or Quick View; the hover heart is pointer-only.

Design direction [I]: one `StateToggle` treatment (glyph changes and background lights, same for all three); a persistent small heart on cards for favourites (or in the caption row as downloaded is); show-level watched and progress derived once in the library (`ShowOutline` already has `nextUp`) and used by cards; Quick View gains watched; an announcement on change for screen readers.

## 9. Product research (question 8)

Only pages that were opened are listed as verified.

1. [T] Infuse, "Basic Setup" (https://support.firecore.com/hc/en-us/articles/215090797-Basic-Setup, page dated 2019, Apple TV): the Library "automatically categorizes and organizes movies, TV shows and music"; folders holding shows must be tagged as such, and a tag applies to sub-folders; Favorites are items added to the main menu and can be renamed or removed without touching the source. It says nothing about filters or sorting. Relevance: a favourite folder in the main menu is a pinned source precedent; content type is user-declared there, where Reflux counts.
2. [T] Infuse, "Library Scanning & Indexing" (https://support.firecore.com/hc/en-us/articles/27862264977047-Library-Scanning-Indexing, updated May 2026): per-share Advanced settings; "Smart Folders" present a folder as a playable item; the settings "do not apply to Emby, Jellyfin, or Plex connections"; recommended settings differ for "browse via the Library" and "browse directly via folders", so both modes exist.
3. Plex: pages on pinned sources and library sort/filter (`support.plex.tv/articles/customizing-the-apps/`, `.../200392106-library-actions/`, `.../video-on-demand-overview/`) returned HTTP 403 to the fetch; **not verified**. A search summary said sources can be pinned to the sidebar, others sit under "More", and a library has filter and sort controls (genre, release date as examples). Treat as a lead, low confidence.
4. Jellyfin: forum threads (not official documentation) say the library view has a sort control and a filter icon, and that filter selections reset on leaving the library; **not opened, not verified**. The official documentation for Jellyfin's library views and for Plezy was not found or opened.

Conclusion: the research that could be verified supports pinned entries as user-chosen shortcuts and user-declared content types, and nothing more. Competitor behaviour for mixed libraries and downloads pages is a research gap; the design above rests on the code and on [I].

## 10. Proposed measurable acceptance criteria

| Capability | Criterion | How it is measured |
| --- | --- | --- |
| Sort | Each offered sort orders a fixture exactly as specified, nulls last; an option with no data in scope is not offered | library unit tests on a fixture with nulls; UI test counting options |
| Date added | Sort by the corrected value distinguishes works added in different scans, and equals the server's date for catalog sources | test with two scans and a catalog fixture |
| Filter | AND between kinds, OR within; clear-all restores the unfiltered count; zero results shows the message and Clear | unit and UI tests |
| Persistence | Sort and filters survive restart per profile and are absent for another profile | `ProfileIsolationTest`-style test on `library.view.*` |
| Performance | Changing a sort or filter on the 11,000-file fixture does not re-scan or reload the library; the time is recorded in VERIFICATION.md | `SearchPerformanceTest`-style run with `-Preflux.perf=true`; no threshold is set until measured |
| Membership | An item in two Jellyfin libraries appears in both library pages and once in Movies; migration 8 keeps every profile's favourites, watch state and downloads; an older build refuses the migrated library and changes nothing | `SourceSectionsTest` extension, `ProfileMigrationTest`, `LibraryDowngradeTest` |
| Pinning | Pin and unpin from a source page; entry order kept; a removed source drops its pin; no pin leaks to another profile; every pinned entry reachable by remote, keyboard, controller, touch | `NavigationTest`/`RailEntryTest` additions, profile test |
| Pinned page | Movies-only, shows-only and mixed fixtures render the right control set; mixed cards are told apart by text and a mark; empty, away and signed-out states exist | UI tests per state |
| Home | Each new row has at least four items, no row's first four items equal another's, reads are profile-bound, and its subtitle states why; same input gives the same rows | `HomeSuggestionsTest`-style tests per row |
| Collections | Create, rename, delete, add, remove, open for all three kinds, per profile | UI and library tests |
| Downloads | Season headings, pause all and resume all, queue reorder, bulk remove are covered with a remote; the page keeps focus after each | `DownloadsUiTest` additions |
| Indicator | Shows an arc while a copy runs, a mark after a failure, nothing when idle; respects reduced motion; the name for assistive technology says the state | UI test on semantics; walk on each form factor |
| State controls | Watched and favourite look and announce the same way on Details, Quick View and cards; a watched show shows its mark | UI tests on the fixture show |
| Verification | Each claim recorded with its environment; emulator, VM and container results never called physical | VERIFICATION.md |

## 11. Risks and dependencies

- Migration 8 touches the table every read scans (`version`); the new join table and its index must not slow the unified reads, which do not use it.
- Date added needs a rule for sources whose date is not meaningful (a restored backup of a folder has new file times). The rule and its label must say what it is.
- Pinning changes the sealed `Destination.Section` set and the focus model the rail tests encode; do the destination refactor first.
- Sort/filter depends on resolved metadata for genres and rating (fix `metadataFacts` or bypass it) and on probe progress for resolution.
- Home discovery rows depend on genres; folder-only libraries without online lookups have none, so those rows stay absent by their minimum count and must not look broken.
- Collections depend on the filter model if smart collections are to be saved views.
- Provider collections (franchises) need a provider that supplies them; Trakt does not.
- Downloads continuing with the application closed is V1.2's (Android foreground service), outside this report; Smart Offline's "not there yet" list in `OFFLINE.md` still stands.
- Order of work [I]: view model and fixes to facts, then sort/filter, then membership, then pinned sections, then Home rows, then collections screens, then the Downloads page and indicator (independent).

## 12. Open questions for the developer

1. Where do pinned entries sit on a phone: a chip row above Movies and Shows, the Profile page, or both?
2. How many pins at most, and does the order follow the viewer's arrangement or the server's?
3. Should Plex and Jellyfin libraries with the same name across servers merge into one pinned page? (This report assumes no.)
4. Is "date added" the server's date, the file time, or the scan time labelled honestly as "Added to Reflux"?
5. Do smart collections store text or an encoded view?
6. Should the Downloads grid replace the list for kept works, or sit beside a "List" toggle?
7. Does a failed download warrant a persistent mark in the navigation, and in which form? The amber identity was retired (DECISIONS.md, 2026-10-14), so the proposal is a neutral mark.
8. Should movies and shows in a mixed pinned page be separated into two rows when "All" is chosen, rather than interleaved by title?

Could not establish: whether Jellyfin itself returns one id for an item under two libraries; whether Plex gives it two rating keys; Plex's and Jellyfin's official behaviour for pinned libraries and filters; whether the watched toggle waits on server calls; sort/filter timing on the large fixture.

## 13. Contradictions between documents and code

- [V1.4](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) says Home's rows are fixed; `HomeLayout` and `HomeLayoutScreen` already reorder and hide them.
- [V1.5](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) says every profile sees every download; `visibleDownloads` hides copies of another profile's accounts and shows copies from shared sources to everyone.
- `OFFLINE.md` item 6 and the code comment say the navigation mark is "a small dot"; the code draws a bright arrow badge (B-047).
- `Library.home()` documents that rows never repeat their whole content; no code enforces it.
- V1.1 says "date added" is a ready sort field; `item.added_at` is the scan time.
- V1.1 research says smart search already parses filters that grids could reuse; its genre facts ignore source-supplied genres.

## 14. Sources

- [R] `docs/roadmap/releases/V1.1.md`, `docs/roadmap/research/V1.1-LIBRARY-RESEARCH.md`, `docs/product/NAVIGATION.md`, `docs/product/OFFLINE.md`, `docs/product/METADATA.md` (field precedence), tracker entries B-027, B-038, B-040, B-048, B-140 in [the tracker](../../../BETA-BUG-TRACKER.md).
- [R] Code: `library/src/commonMain/sqldelight/dev/reflux/library/db/Library.sq` and `1.sqm` to `7.sqm`; `library/.../{Library,Models,Home,SmartSearch,Collections,Inclusion,ScanPlanner,PlanApplier,Offline,Downloads,Descriptions,Profiles}.kt`; `core/.../search/SmartQuery.kt`, `core/.../offline/Offline.kt`, `core/.../source/{CatalogSource,Connection}.kt`; `sources/jellyfin/.../JellyfinSource.kt`, `sources/plex/.../PlexSource.kt`; `ui/.../screens/{BrowseScreen,SourceLibraryScreen,SourcesScreen,DownloadsScreen,HomeLayoutScreen,DetailsScreen,QuickView}.kt`, `ui/.../components/{Artwork,Controls}.kt`, `ui/.../RefluxApp.kt`, `ui/.../state/{Navigator,Models,OfflineModels,AppState}.kt`.
- [R] Tests named, not run: `SmartLibraryTest`, `SmartSearchTest`, `SourceSectionsTest`, `HomeSuggestionsTest`, `FeaturedTest`, `OfflineTest`, `ProfileIsolationTest`, `ProfileMigrationTest`, `MetadataMigrationTest`, `LibraryDowngradeTest`, `SearchPerformanceTest`; `DownloadsUiTest`, `OfflineUiTest`, `NavigationTest`, `RailEntryTest`, `SidebarCollapseTest`, `SourcesUiTest`, `QuickViewUiTest`, `HomeChoicesTest`, `ScreenEntryPerformanceTest`.
- [T] https://support.firecore.com/hc/en-us/articles/215090797-Basic-Setup (opened 2026-12-13)
- [T] https://support.firecore.com/hc/en-us/articles/27862264977047-Library-Scanning-Indexing (opened 2026-12-13)
- Not opened (HTTP 403 or not fetched): `support.plex.tv` pages named in section 9; Jellyfin forum threads.
