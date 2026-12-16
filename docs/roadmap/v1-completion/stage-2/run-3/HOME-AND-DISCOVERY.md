# Home, discovery and search pictures: code map and plan

Read against the branch at Run 2's close. Line numbers are the files' as they were then; check them against HEAD before editing.

## How Home is made today

- `library/src/commonMain/kotlin/dev/reflux/library/Home.kt`
  - `enum class HomeSection` (line 12): every section, in its default order. That order is `HomeLayout`'s default and therefore Home's order on screen.
  - `HomeLayout` (`data class`, `encode`, `decode`): a profile's own order and hidden sections, kept in the profile setting `home.layout` (`HomeLayout.KEY`). `decode` keeps a stored order and puts a section it does not name at its default place. **Changing the enum's order changes Home only for profiles that never stored a layout.**
  - `Library.latest(limit)`: Latest, gathered by show (B-210), with `LibraryEntry.newEpisodes`.
  - `Library.home(rowLimit, layout)`: one reading of the library (`smartReading()`), the dates added once (`queries.datesAdded`), then one `RowCandidate` per row through the local `add(section, id, title, entries, reason, seeAll, minimum)`. The `reason` strings are the subtitles. Rows are judged by `HomeRules.compose` in candidate order (a work in at most two rows, no two rows starting with the same four), then shown in the layout's order. `Hero.select(HeroInputs(…))` chooses the hero; `customiseHome` applies HOME-08's choices.
- `library/src/commonMain/kotlin/dev/reflux/library/HomeRules.kt`: `DISCOVERY_MINIMUM = 4`, `GEM_RATING = 7.5`, `GEM_DAYS = 30`, `hiddenGems(works, addedAt, now, seed)`, `because(…)`, `genres(…)`, `recentlyWatched(…)`, `newEpisodes(…)`, `compose(…)`, `RowCandidate` (with `minimum` and `keepsItsStart`).
- Ready to Watch: in `Home.kt`, `add(HomeSection.READY, "unwatched", "Ready to Watch", unwatchedMovies.sortedByDescending { it.metadata?.rating ?: 0.0 }, "Films you have not watched, best rated first", "movies I haven't watched", minimum = 4)`. It is unwatched films by rating: nothing more.
- Subtitles on screen: `SectionHeader(title, …, reason)` in `ui/src/commonMain/kotlin/dev/reflux/ui/components/Controls.kt` draws `reason` under the title and gives it to a screen reader as the heading's `stateDescription`. Home passes `row.reason` from `HomeScreen.kt` (the row's `SectionHeader` call). The model carries it as `HomeRowModel.reason` (`ui/…/state/Models.kt`, `homeModel`).
- The kept Home (HOME-11): `library/…/KeptHome.kt` (`KeptHome`, `encode`/`decode`, `keepHome`, `keptHomeFeed`, `keptHomeSignature`), drawn by `HomeScreen` through `AppState.firstRead`, replaced in place by the full read through `AppState.pageState("home")`. A change to the row ids or titles is picked up by the next read and rewritten by `homeModel`'s `keepHome`.

## HOME-12 A curated Home (Run 3; recorded 2026-12-15)

What changes, and where:
1. **Order**: reorder `HomeSection`'s entries to hero (not a section), CONTINUE, RECENT, LATEST, the recommendation rows (BECAUSE, GEMS, READY renamed, NEW_EPISODES and FAVORITES as decided), then COLLECTIONS, GENRES, SHOWS, MOVIES, and WATCHED last. Stored layouts keep their order (see above): decide whether a profile that stored the old default order is moved to the new one. A stored value equal to the old default can be recognised in `HomeLayout.decode` and read as the new default; a profile that changed its order keeps it.
2. **Ready to Watch → Highly Rated Unwatched**: the title in `HomeSection.READY` and in the `add(...)` call; its key stays `unwatched` so stored layouts and HOME-08's choices still match. `HomeLayoutScreen.sectionNote` (`ui/…/screens/HomeLayoutScreen.kt`) names sections too.
3. **Hidden Gems at 8.5**: `HomeRules.GEM_RATING = 8.5`; the row's `minimum` is already `DISCOVERY_MINIMUM` (4), so it already hides when fewer qualify. Decide whether the 30-day rule (`GEM_DAYS`) stays (HOME-12 does not ask to remove it).
4. **Subtitles**: keep `reason` in the data and in what a screen reader says; show it under the title only for rows whose name does not say what they are (decision below). The change is in `SectionHeader`'s caller (`HomeScreen.kt`), not in `SectionHeader`, which other pages use.
5. **How many recommendation rows**: a cap in `Home.kt` after `HomeRules.compose`, or a `maxDiscoveryRows` in `HomeRules`; depends on HOME-10.

Conflict to settle first: **AC-HOME-05-1** says every row has a reason that a test can check. HOME-12 wants few shown. Recommendation: keep the reason for every row (in the data, in the accessible description, and in the tests that check it), and show it on screen only for personal rows ("Because you watched …") and where the title alone would mislead. Record this as a decision.

Tests: `library/src/jvmTest/kotlin/dev/reflux/library/HomeSuggestionsTest.kt` (it checks the stored layout's order: update), `SmartLibraryTest` (gems; fresh-library rows), `LatestRowTest`, `KeptHomeTest`; interface `HomeRowsChosenUiTest`, `HomeEntryMatrixTest`, `HomeFocusTest`, `HomeLoadingUiTest`. Renders at the six review sizes. JVM evidence suffices for the order and names; the look needs the contact sheets.

## HOME-10 Recommendations made on the device

Today: no scoring engine. "Because you watched" is `HomeRules.because` (two shared genres or the same series as the last finished work); the genre rows come from `HomeRules.genres` (genres of finished works first); the hero is `Hero.select`; More Like This is `MoreLikeThis.of` (below). Credits are in the library (`Library.credits(itemId)`), genres and ratings in `ItemMetadata`.

Proposed: one pure, deterministic `Taste` (new file `library/…/Taste.kt`): from the profile's finished, started and recent plays, a weight per genre, collection and person, damped by count and age (AC-HOME-10-4), computed once per `home()` from what `smartReading()` already read. `HomeRules.genres`, `because` and the hero's discovery picks read it instead of their own rules; finished works are excluded from discovery (AC-HOME-10-2). No network: AC-HOME-10-1 is a test that runs `home()` with a recording HTTP client and finds nothing sent. Keep it a function of the database, the profile and the day, as Home is now.

Tests: a new `TasteTest` (weights, damping, cold start), and the existing Home tests above. Order: HOME-10 before HOME-12's row cap; HOME-12's order, names and threshold do not wait for it.

## HOME-11's remaining target (cold start within 1.5 s)

Measured (physical phone, 2026-12-15, VERIFICATION.md "Home kept on the device: cold starts"): first frame of Home 4.0–4.2 s from process start; `home_kept_read` 1.2–1.4 s after `home_asked`; the full read 1.7–2.3 s; on the JVM the kept rebuild is 26 ms against 178 ms for `home()` (`KeptHomeTest.rebuildingIsFarCheaperThanReadingHomeOnALargeLibrary`).

Found in code: the library on Android is opened with `AndroidSqliteDriver(RefluxDatabase.Schema, application, databaseName)` (`android/app/src/main/kotlin/dev/reflux/android/engine/AndroidEnvironment.kt`), with no `enableWriteAheadLogging()`. Without it Android's framework keeps one connection for the database, so reads made on different threads wait for each other (Android's documented behaviour; not yet measured here). The kept read (`AppState.firstRead`) and the full read (`AppState.pageState`) both start as Home composes, each through `AppState.read`, on `Dispatchers.Default`.

Inferred, to prove first: the kept read waits behind the full read for the one connection. A trace mark when the kept read starts and when it gets its first row would show it.

Two fixes, in order of size:
1. Start Home's full read when the kept read has answered (or has none). This belongs in `HomeScreen` with a small addition to `readState` (`ui/…/state/AppState.kt`): a condition its `LaunchedEffect` waits for before its first read. Every other page passes none and is unchanged.
2. Open Android's database with write-ahead logging and more than one connection. It speeds every concurrent read, and touches the backup and migration path (`LibraryBackup`, `AndroidLibraryFiles` already checkpoints a WAL), so it needs its own tests of the backup copy and of an update from Beta 3 (UPD-09, UPD-12).

Evidence: the same three cold starts on the phone, then the tablet and the Fire TV with a library of the phone's size (AC-HOME-11-1).

## B-216 More Like This (cause found; Run 3)

`library/src/commonMain/kotlin/dev/reflux/library/MoreLikeThis.kt`: `Library.moreLikeThis(itemId, scope)` builds a `Resemblance` for the work and for every film (or every show) and keeps what `MoreLikeThis.of` matches: the same series, then a shared maker or one of the first `LEADING` (3) actors, then two shared genres within `NEAR_YEARS` (10) years; only playable works; at most `LIMIT` (12); **none at all below `MINIMUM` (3)**. Films and shows use the same rule. The details page asks for it only for a film or a show, not an episode (`DetailsScreen.kt`, `val similar = if (model?.showId == null) …`), and draws the row only when it has works (`if (similar.isNotEmpty()) item(key = "similar")`): no gap.

So the row's absence is the data: a work whose library holds fewer than three playable works sharing those things gets none. What can change, if the product asks: lower `MINIMUM`, widen the genre rule (one genre plus a person), or fall back to HOME-10's `Taste`. Decide with HOME-10. Tests: `library/src/jvmTest/kotlin/dev/reflux/library/MoreLikeThisTest.kt`, `DetailsSimilarUiTest`.

## SEARCH-07's Run 3 part: episode pictures

Where an episode's own picture comes from today: Jellyfin (`JellyfinSource.kt`, `ArtworkKind.THUMBNAIL` for an episode's Primary image), Plex (`PlexSource.kt`, an episode's `thumb`), and Trakt (`TraktProvider.kt`, `image(episode.obj("images"), "screenshot")` as `stillUrl`, stored by `MetadataSync.storeEpisode` as `THUMBNAIL`). TMDB and TheTVDB are known only as identifiers (`TraktProvider` reads `tmdb` and `tvdb` ids); there is no TMDB or TVDB client and no key. Search shows the still when there is one and the show's poster upright in a 16:9 frame when not (`SearchScreen.kt`, `EpisodeResult`).

To find first: which episodes have no still and why (a folder source has none; Trakt's per-season sync may not have run for them: `MetadataSync.syncEpisodes`). Adding TMDB needs the developer's approval (a new provider and key, its terms and attribution).

## DETAIL-06 (Phase 10, not Run 3)

Recorded as Phase 10 (Convergence), after DETAIL-04 and DETAIL-05. Not mapped here.

## Home layout migration (HOME-12, D-62, D-71)

Storage: the profile setting `home.layout` (table `profile_setting`, one row per profile and key; no schema change). The editor stores nothing for the default (`HomeLayout.isDefault` writes null), so a profile that never customised Home, or restored it, has no row and always gets the current default.

Versions: `v1;` is the text written before HOME-12 (the default was the declaration order of `HomeSection`); `v2;` is current. The default order is now the explicit list `HomeSection.RECOMMENDED_ORDER`; the old one is kept as `HomeSection.VERSION_1_ORDER` for the migration only. Section keys are unchanged.

Rules, in `HomeLayout.decode` (read time) and `Library.migrateHomeLayouts()` (written once at start, from `DesktopEnvironment` and `AndroidEnvironment`):
- no value, blank, unknown version or malformed: the new default;
- `v1;` exactly the old default (old order, nothing hidden; a section missing from the text is placed as the old default placed it): the new default, and the stored value is deleted;
- any other `v1;` (changed order or any hidden row): kept verbatim, rewritten as `v2;`; sections it does not name are placed by the old order;
- `v2;` is never touched, so a viewer who later chooses the old order on purpose keeps it; a second run changes nothing.

Tests: `HomeLayoutMigrationTest` (exact default, custom order, custom visibility, repeat run, missing and older data, a new profile, restoring, a restart on the same file). The editor's "Restore recommended order" and "Restore recommended visibility" (`HomeLayout.withRecommendedOrder`, `withRecommendedVisibility`) are tested there and in `HomeEditorUiTest`.
