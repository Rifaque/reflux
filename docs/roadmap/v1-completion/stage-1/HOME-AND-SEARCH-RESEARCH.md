# Home, discovery and search

Research for Beta 4 (`0.9.0-beta.4`), 2026-12-13, read on `beta-4` at `2d7333a`. Status: research; nothing here is implemented.

Existing records: [HOME-01 to HOME-05](FEATURE-INVENTORY.md#home-01-discovery-rows), [LIB-01](FEATURE-INVENTORY.md#lib-01-multi-library-membership), [LIB-02](FEATURE-INVENTORY.md#lib-02-server-libraries-in-the-main-navigation), [LIB-11](FEATURE-INVENTORY.md#lib-11-truthful-library-facts), [D-23](DECISIONS.md#pending-decisions) and section 5 of [LIBRARY-AND-DOWNLOADS-RESEARCH.md](LIBRARY-AND-DOWNLOADS-RESEARCH.md). Search has no feature record yet; this note proposes them. Labels: **Confirmed** (read in code), **Reported** (developer, not reproduced), **Hypothesis**, **Recommendation**.

## 1. Summary

| Question | Finding |
| --- | --- |
| Recently Added alphabetical | Confirmed. Chronology is lost when `item.added_at` is written as one scan timestamp for the whole scan; the tie-breaker then orders by title. The server's `DateCreated` is read but stored on the version, and never reaches the query |
| Existing libraries | Jellyfin: the date is already stored in `version.modified_at`, so a SQL backfill is enough. Plex: the stored value is `updatedAt`, so a re-read is needed. Local folders: file time, no re-read |
| Slow search suggestions | Confirmed cost structure, not measured: eight full smart searches, each re-reading the whole library, restarted on every library change. Reported one-minute wait is consistent with a scan running (see 3.1). No measurement exists |
| Smart Search | Deterministic and useful for structured queries; not fuzzy, no typo tolerance, no popularity or personalisation, plain-text search does not look at people or plot |

## 2. Recently Added: where chronology is lost

### 2.1 The chain (Confirmed)

| Step | Where | What happens |
| --- | --- | --- |
| Requested | `sources/jellyfin/.../JellyfinSource.kt:143-145` | `Fields` includes `DateCreated`; `SortBy=SortName`, so items arrive alphabetically per library |
| Mapped | `JellyfinSource.kt:652` | `modifiedAtEpochMs = instantOf(DateCreated) ?: 0`. A missing or unparsable value becomes 0 (`instantOf` returns null for anything that is not ISO-8601, `:891`) |
| Stored on the version | `PlanApplier.kt:246` | `version.modified_at` |
| Stored on the work | `PlanApplier.kt:27`, `:51`, `Library.sq:493-497` | `added_at = time`, where `time = now()` is read once per `apply`. `INSERT OR IGNORE`, so it is never updated. A scan runs one `apply` in one transaction (`Library.kt:253-273`), so every work first seen in that scan gets the same value |
| Queried | `Library.sq:928-937` | `ORDER BY latest_added_at DESC, item.sort_key`; for a show `MAX(episode.added_at)` |
| Tie-breaker | `item.sort_key` | The title. With all values equal the whole row is alphabetical |

Chronology is lost at the write of `item.added_at`; the query and the tie-breaker only expose it. `Unification.kt:49` also orders merged members by `added_at`, so the scan-time value leaks into identity merging too. The developer's observation (a newly added Jellyfin server showing the row alphabetically) is exactly what this chain produces for a first scan. **Reported, matches code; not reproduced on a device.** `LibraryTest.favoritesAndRecentlyAdded` (`LibraryTest.kt:280-286`) uses two scans at different times, so it passes without covering a single large scan.

Two further defects in the same area (Confirmed): Plex stores `updatedAt` in preference to `addedAt` (`PlexSource.kt:290`); `updatedAt` moves when the server refreshes metadata, so a refresh would look like an addition. Local folders store file modification time, which is the copy time for copied files and the original time for moved ones.

### 2.2 What existing libraries need (Recommendation)

D-23 already decides the meaning: earliest file time for files, the server's date for servers, newest episode for shows. Implement it as a stored value, not a query rewrite:

- New column on `item` (migration 8, after `7.sqm`), for example `source_added_at INTEGER`, filled by the scan from the earliest included version's source date; `added_at` stays as "first seen by Reflux". Do not reuse `modified_at`: it also means "file changed" for the diff in `PlanApplier.kt:72-73`, and changing its meaning for Plex would mark every version updated and clear `probe_attempted_at` (`Library.sq:594`).
- Backfill without a re-read: Jellyfin and local folders from `MIN(version.modified_at)` where it is greater than 0. Plex needs `addedAt` read once; until then the value is "unknown", not `updatedAt`.
- A catalogue source should also keep the date when the item is re-listed, and take the minimum across versions so a later extra edition does not push a film forward.
- Fallback ladder for a work: source date, else `version.first_seen_at`, else `item.added_at`. Reject dates that are 0, before 1990, or later than the scan time plus one day (clock skew); treat them as missing.
- Row rule (HOME-02): show Recently Added only when the spread of the values across the candidates exceeds a window (proposed: at least 3 distinct days among the newest 20, and the newest 20 not all within one scan hour). A first import gives a hidden row, the next day's addition brings it back with that item first.
- Unverified: how Jellyfin sets `DateCreated` (scan time or file creation time, by library setting). Jellyfin's documentation was not opened, so the semantics are not cited. The developer should check a real server; the rule above holds either way because it tests the spread, not the meaning.

## 3. Home

### 3.1 What exists (Confirmed, `Home.kt`)

`Library.home()` (`Home.kt:91-122`) builds: Continue Watching, Recently Added, Favorites, Ready to Watch (unwatched films, rating order, minimum 4), Stunning in 4K HDR (minimum 4), one row per franchise (minimum 2), TV Shows, up to four genre rows (library-wide most common film genres), Movies. Each row is omitted when it has too few entries. `HomeLayout` hides and orders nine sections per profile (`Home.kt:12-70`). A row has an id, title, entries and an optional "see all" query (`Home.kt:73`); no reason line (HOME-05).

Hero: `Featured.choose` (`Home.kt:140-149`) takes what is being continued, else one of the 12 best-rated unwatched works with a backdrop, selected by a stable hash of viewer and day; unplayable works come last. Suggestions are up to 10 works in a shuffle seeded by `viewer:session` (`Home.kt:160-173`); `homeSession` is a new random number each start (`AppState.kt:362`), so the order changes on every launch, not "per day".

Hero behaviour (`HomeScreen.kt`): height 62 percent of the screen clamped to 340-720 dp (`:121`); advances after 8 s (`HERO_DWELL_MS`, `:320`); never with reduced motion, a screen reader, a pause, hover, or when scrolled off (`:346`); crossfade 600 ms, 0 with reduced motion (`:359`); dots, back, next and pause are each controls reachable by touch, pointer, keyboard and D-pad (`:408-440`). This area is already well covered; what is missing is the content, not the carousel. **There is no swipe gesture** on the hero in the code read (the dots, arrows and pause are buttons); a phone user expects one. Hypothesis: confirm with a touch walk on the phone before specifying.

Rows that are not diverse: no cross-row duplicate check exists (`Home.kt:89` says rows never repeat, the code does not enforce it). Ready to Watch and a genre row can share the same four films.

### 3.2 Candidate rows

Data columns available: `watch_state` (position, completed, play count, last played, per profile), `favorite`, `metadata` (genres, rating, release date, runtime, collection, studios, content rating), `credit`, `item.air_date` for episodes, `version` (resolution, dynamic range, source), downloads, availability. Not available: popularity, trending, watchlist, ratings votes, "related" (the Trakt adapter reads none of these; `TraktProvider.kt:73-300`).

| Row | Data today | Deterministic rule | Worth doing |
| --- | --- | --- | --- |
| Continue Watching | Yes (`Library.kt:624`) | Exists | Keep; cap at one entry per show (exists) |
| Recently Added | After section 2 | Source date, newest first, hidden without spread | Yes (HOME-02) |
| Recently Watched | Yes, `last_played_at` | Completed in the last 60 days, newest first, one per show | Yes; cheap, distinct from Continue |
| New Episodes | Partly: `air_date`, `added_at`/source date | Episodes of shows the profile has started, added in the last 14 days, unwatched, show once, newest first | Yes; the most useful addition for shows |
| Unwatched Episodes | Yes | Shows with at least one watched and one unwatched episode, next-up | Overlaps Continue; skip |
| Recommended for You / Because you watched X | Genres and credits yes; no related graph | X = last completed work; candidates unwatched sharing at least two genres or a collection or a director/lead; rank by shared count, then rating, then id; named in the title | Yes (HOME-01), local only |
| Similar to your interests | As above | Top two genres by the profile's completed runtime, unwatched, rating order | Yes, as "More <genre>", merged with the genre rows |
| Popular in your libraries | No popularity data | Would be rating, which Ready to Watch already uses | No; label would mislead |
| Unwatched favourites, Hidden gems | Yes | Favourites not completed; rating at least 7.5, never played, added over 30 days ago (needs section 2) | Yes (HOME-01) |
| Collections (franchise, user) | Franchise yes (needs two members); user collections not on Home | Per HOME-03 | Yes |
| Source-specific, pinned library | Yes via `LibraryScope` | A pinned source or library as a row | Yes, with SRC-01 and HOME-03 |
| Anime | No anime flag; genre "Anime" from a server only | A genre row, not a separate kind | Only as a genre |
| Genre rows | Yes | Profile's own genres first (completed titles), library genres after | Change the ranking |
| Recently Downloaded | Yes, downloads store | Completed downloads, newest first | Yes, only where downloads exist |

### 3.3 Rules (Recommendation)

- **Order of sections**: fixed default, then the profile's layout. Personal rows come before library rows.
- **Diversity**: one work appears once per Home screen above its row's own tail. Build rows in priority order against a shared "used" set; a row drops entries already shown in a higher row (except Continue) and is hidden if fewer than its minimum remain. Replaces the unenforced comment at `Home.kt:89` and meets AC-HOME-01-2.
- **Per profile**: every query is bound to the active profile (`ProfileIsolationTest` scans the SQL); reasons never name other profiles.
- **Stability**: the seed is `viewer:day` for rows and the hero; a restart or a library change inside the day keeps the order, and the row content moves only for real changes (a finished film leaves "unwatched"). Today's per-launch `homeSession` shuffle contradicts AC-HOME-01-1 and should become the day.
- **Explanation**: each `HomeRow` carries a reason string produced by the same code that applies the rule, so a test compares the two (AC-HOME-05-1).
- **Empty state**: no placeholder rows; with no signals (a new profile) show library rows only, and say nothing about missing recommendations.

### 3.4 Hero (Recommendation)

- Selection stays as built, but the pool should add "New episode of a show you watch" and recently added with a backdrop, each with a reason line shown under the title.
- Timing and motion stay (8 s, no auto-advance with reduced motion or a screen reader). Add swipe on touch, and Left/Right on the focused hero for keyboard, controller and remote (they are the dot controls today).
- Height: 62 percent clamped to 340-720 dp suits tablet and desktop; on a phone in portrait the hero should be limited to about 55 percent so the first row title is on screen; on TV keep the row-per-step scrolling. Measure on the Phone 2a before changing.

## 4. Search

### 4.1 Why the idle page is slow (Confirmed structure, no measurement)

The idle page runs `searchDiscovery(scope)` (`SearchScreen.kt:129`, `SearchModels.kt:63-87`) inside `app.read`, which is `withContext(Dispatchers.Default)` (`AppState.kt:447-452`). It runs it again whenever `scope`, `app.revision` or `recentVersion` changes. `revision` is incremented on every change of items or versions and on availability changes (`Library.kt:713`, `AppState.kt:417`).

Cost of one run, with N works and C credit rows:

1. Eight calls to `smartSearch(query, 10_000)`: six quick finds and two decades. Each call:
   - `SmartSearch.vocabulary()` reads every `metadata.genres` and every `credit` row (`SmartSearch.kt:25-28`; C grows with cast size, tens per work);
   - reads all films and shows as full entries (`Library.kt:699-700`: availability, favourites, watch states, resolved metadata, artwork rows for every work, in chunks of 500);
   - `facts()` reads version facts, metadata facts, credits again, all watch states and all playables (`SmartSearch.kt:72-102`);
   - evaluates the query over the list.
2. Then `movies()` and `shows()` again for the decade and genre counts (`SearchModels.kt:73-76`), and `recentSearches()`.

So about nine full library reads and eight credit-table reads, O(N plus C) each, with no result cache. Nothing is lazy: counts are needed to hide empty suggestions. `SearchPerformanceTest` measures `smart, structured` on 11,000 playables but with no metadata or credits (`SearchPerformanceTest.kt`), so credits, the dominant table, are not in any number the project has. **Nothing measures `searchDiscovery`.**

Ranked hypotheses for "about a minute" on the phone:

| # | Hypothesis | Why | How to confirm |
| --- | --- | --- | --- |
| 1 | Restarted by revisions during the first scan and metadata sync, so the idle page never finishes between invalidations; the blocking SQL of cancelled runs keeps going (`AppState.kt:440-446` says a read cannot be interrupted), so runs pile up on the same CPU and database | A newly added server writes continuously; Home reloads on the same revisions | Count `searchDiscovery` starts and ends with timestamps in `reflux.log` during a scan; compare with a quiescent library |
| 2 | The eight repeated whole-library reads, mostly the credit table and per-work artwork rows, on a phone CPU | Linear in works and cast rows, repeated eight times | Time each stage on the phone with a 5,000-work library after scanning stops |
| 3 | Database contention: Android's driver (`AndroidEnvironment.kt:134`) uses the platform's connection pool; a long writer transaction (`BEGIN IMMEDIATE`) with a reader behind it | The desktop sets WAL explicitly (`LibraryDatabase.kt:29-30`); no such setting is made for Android in the code read | Log time to first row of a trivial read during a scan; check journal mode on the device |
| 4 | Dispatcher saturation: `Dispatchers.Default` has as many threads as cores, shared with Home and artwork decoding | Many blocking reads on a small pool | Thread dump or `StrictMode` during the slow period |

Each of 1 and 2 alone is enough to explain a long wait; a fixture of 5,000 works with a continuing scan reproduces the developer's case. Measurement procedure: extend `SearchPerformanceTest` with `searchDiscovery` on the 11,000-file fixture plus synthetic credits (about 15 per film), report cold and warm, and add a second case with a writer thread committing every 200 ms.

### 4.2 Recommendation

- One pass: load entries and facts once, compute all counts from them in memory. `Library.smartSearch(query, limit, movies, shows)` already takes preloaded lists for Home (`Library.kt:694`); give `evaluate` a shared `Facts`. Nine reads become one.
- Cache by generation, as search documents already are (`Library.kt:116-129`), and debounce the revision: recompute at most once every few seconds while a scan or metadata sync runs.
- Show something at once: recent searches and a static first list immediately, counts filled in when ready; never a blank page.
- Cache the people vocabulary once per generation instead of per call (it is also read per keystroke by every query, `Library.kt:695`).
- Budget to record, not invent: time to first paint of the idle page on the Phone 2a, with and without a running scan.

### 4.3 "Start with" and genres

Today it is the eight shortcuts (`SearchModels.kt:65-81`): Continue watching, Not seen yet, Favorites, 4K, HDR, Under 2 hours and the two biggest decades, each with a count, hidden when zero. It repeats what Home and the library already offer, and half of it (4K, HDR, length) is technical filtering that belongs to the library filter (LIB-05). **Recommendation: redesign.** Keep the personal ones (Continue, Not seen yet, Favorites, Recently added) and move quality and decade into a Filters sheet shared with library filters. Rename "Start with" to what it is ("Shortcuts"), or drop the label.

Genres are a flowing index of up to 12 words with counts (`SearchScreen.kt:453-477`); a tap runs the lowercase genre name as a query. Alternatives: (a) a single horizontally scrolling chip row with the six biggest genres and "All genres"; (b) a plain two-column list in a dedicated Genres page reached from Search and Movies; (c) keep the index, capped at 8, with counts only on a long press. Recommendation: (a) on phones, the index on wide screens, the full list one tap away, and never genre names the library has fewer than 3 works of.

### 4.4 Suggestions beyond the library

Wanted: suggestions mixing the viewer's libraries, connected servers and outside catalogues, with availability shown.

| Provider | Without a Reflux server, no secret shipped | Terms read |
| --- | --- | --- |
| Trakt (the project's provider, `docs/product/METADATA.md:77`, `:200`) | Yes for public lookups: the Client ID is public and sent as `trakt-api-key`; no OAuth, no client secret. Trending and popular lists are public endpoints | Trakt's API terms and endpoint list could not be opened (both pages returned 403 on 2026-12-13); not verified. The project's own notes record the attribution line and the image-caching rule, and the 500 requests per 5 minutes per Client ID and address |
| TMDB | An API key is required and travels in the app; free only for non-commercial use, a commercial use needs a licence from TMDB; attribution and the notice "This product uses the TMDB API but is not endorsed or certified by TMDB." are required (https://developer.themoviedb.org/docs/faq, read 2026-12-13) | Reflux left TMDB for Trakt (`METADATA.md:200`); returning needs a decision on licence terms |

Recommendation: use Trakt only, as already approved, and treat catalogue discovery as a later phase after the local fixes. A viewer sees outside titles only after opting in, with the existing online-lookup switch as the model (`Library.onlineMetadata`), because opening Search would otherwise send a request per view; the privacy text in `METADATA.md:184` lists what is sent and must be extended to name the endpoint and the fact that no title the viewer owns is sent.

Availability states, each with a distinct label, text not colour alone, and the primary action matching:

| State | Meaning | Primary action |
| --- | --- | --- |
| In your library | A playable version exists on an available source | Play |
| On a connected source | Present on a signed-in server not included in the unified library, or away | Open on that source |
| Not available | Outside catalogue only | Details only. **No Play, ever**; no disabled Play either |
| On your watchlist | Only if a Reflux-local watchlist exists (none today) | Details; remove from list |

An outside result carries the catalogue's artwork (cached, never hotlinked) and cannot enter Continue Watching, Favorites or collections. Matching an outside title to a local work uses the existing provider ID mapping (Trakt, TMDB, IMDb IDs in `metadata.external_ids`), not title text.

### 4.5 Sticky header (Confirmed today)

The field is the first item of the results grid (`SearchScreen.kt:157`), not a sticky header: it scrolls away with the results. On a phone, a viewer who scrolls 40 results must scroll back to retype. The top bar scrim is the only fixed element (`RefluxApp.kt:721-729`).

Recommendation: pin the field and the scope tabs above the grid on phone and tablet (hold them outside the `LazyVerticalGrid`, with the grid's top padding taken from their measured height), keep `Down` from the field going to the first result. Material 3's search bar guidance page is script-rendered and could not be read; the Android Compose page (https://developer.android.com/develop/ui/compose/components/search-bar, read 2026-12-13) describes the search bar as a persistent field for search as the primary focus, with suggestions below it that collapse when a suggestion is chosen. That supports a persistent field; it does not specify scroll behaviour, so hide-on-scroll-down and show-on-scroll-up is a design choice to review on the phone, not an Android requirement.

### 4.6 Edge to edge and the status bar (Confirmed today)

`MainActivity.kt:168` calls `enableEdgeToEdge(SystemBarStyle.dark(TRANSPARENT), SystemBarStyle.dark(TRANSPARENT))`, so both bars are transparent with light icons always. `Shell` reads `systemBars` plus `displayCutout` as padding values and passes them to pages as `SystemBars` (`:281-290`); the keyboard adds only what exceeds the bars. System bars are hidden only while the full player is shown, with `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`, and shown again when it leaves (`:364-366`).

This matches Android's guidance: bars transparent, content drawn behind them, insets applied to controls, and immersive hide only for content that benefits (https://developer.android.com/develop/ui/views/layout/edge-to-edge, read 2026-12-13; https://developer.android.com/develop/ui/compose/system/insets, read 2026-12-13). Gaps to check, not proven defects:

- Icons are light even if a page background were light; today's pages are dark, so no contrast fault is known. A theme change would need `isAppearanceLightStatusBars`.
- The guide says to show scrolling content behind the bars and consider a scrim; the page scrim exists (`RefluxApp.kt:721`), but whether text under a transparent status bar stays legible on a bright backdrop is a visual check on the phone, not a code fact.
- The "status bar not behaving" the developer saw is **Reported, not reproduced**; the code gives no cause. First step: a screenshot walk of Home, Search, Details and mini-player on the Phone 2a and a Pad 7, with and without gesture navigation, three-button navigation and a cutout.
- Browsing: keep the bars visible and transparent. Playback: hide them in the full player only (as now); the mini-player and picture-in-picture keep them.

## 5. Smart Search audit

| Capability | Works today | Evidence |
| --- | --- | --- |
| Ranking | Partly. Score tiers: exact 100, prefix 80, in-order 70, other 60 or 40; films and shows above episodes; ties by title, year, id. No popularity, no recency, no personal history | `SearchMatcher.kt:23-68` |
| Fuzzy matching | **No.** Accent, case and punctuation insensitive, prefix per word only; a typo finds nothing and the page says so | `SearchMatcher.kt:62`; no edit distance anywhere in `core/search` |
| Metadata search: genre | Yes, from the library's own genre set, with synonyms and plurals | `SmartQuery.kt:133-147`, `:233-239` |
| People | Partly: a full name anywhere; a surname only after "with/by/starring" or next to "movies". A bare surname or a partial name falls back to title search and finds nothing | `SmartQuery.kt:149-170` |
| Plot and overview | No | `SearchDocument` holds only title, year and aliases |
| Several sources | Yes for the unified library; scope is the included libraries, not one pinned library | `Library.kt:698-704` |
| Duplicates | A work is one entry across versions; results are by work. An episode of a show also matches its show title | `SmartSearch.kt:35-41` |
| Anime and alternative titles | Original title and the title parsed from the file are searched, minus 5 points. No provider aliases or translations (Trakt translations are fetched only for display language, `TraktProvider.kt:207`), so a romaji versus English title mismatch finds nothing unless the server or file stores it | `Library.kt:672-676` |
| Series and movies | Yes, kind words, a scope tab, sections by kind | `SearchModels.kt:109-116` |
| Local versus remote | Local database only; no live query to servers | `Library.kt:653` |
| History | Yes, six recent searches per profile, remembered when a result is opened or Done is pressed, clearable | `SearchModels.kt:96-106` |
| Suggestions | The idle index (section 4.3); no completion while typing | `SearchScreen.kt:121-129` |
| Empty results | Yes: says what was searched, offers Clear, Search everything, Browse, and shortcuts with counts | `SearchScreen.kt:496-524` |
| Network failure | Not applicable: search is local, so it works offline. A future catalogue section needs its own failure line | n/a |

Cost in typing: every keystroke after the 140 ms pause (`SearchScreen.kt:526`) runs `smartSearch`, whose parser reads the whole genre and credit vocabulary first (`Library.kt:695`). Title documents are cached; the vocabulary is not. This is untested against a library with full credits (Hypothesis).

Verdict: **deterministic and structured, not "smart" in the sense people mean.** It understands phrases ("4k movies I haven't watched", "90s comedies under 2 hours") well, which is a real strength and has parser tests (`SmartQueryParserTest`). It does not tolerate typos, does not search plot, bare surnames or provider aliases, and ranks by title only. Gaps worth closing, in order of value: 1) typo tolerance (one edit for words of five or more letters, ranked below exact and prefix); 2) bare person names and surnames when unique; 3) provider translations and alternative titles stored with the metadata; 4) the vocabulary cached per generation; 5) a search scoped to a pinned library. Plot search and ranking by popularity should wait for data Reflux does not hold.

## Proposed requirements

| Proposed item | Extends | Kind | Behaviour wanted | Acceptance criteria | Platforms | Depends on | Suggested tests | Risk |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Source date added | LIB-11, HOME-02, D-23 | Confirmed defect | A work's "added" date is the earliest source date, falling back as in 2.2, stored apart from the scan time | 1. Two Jellyfin items with different `DateCreated` in one scan list in that order. 2. A migrated Beta 3 library orders by its stored dates with no re-read for Jellyfin. 3. Missing, zero or future dates fall back and never sort first. 4. Plex uses `addedAt`, never `updatedAt` | All | Migration 8 | `RecentlyAddedChronologyTest`, `PlanApplierAddedDateTest`, `ProfileMigrationTest` extension, a Plex mapping test | Medium: a migration of `item` |
| Recently Added hides without spread | HOME-02 | UX improvement | Row absent after a first import, back with the next addition first | AC-HOME-02-1; a 11,000-work import day shows no row | All | Source date added | `SmartLibraryTest.recentlyAddedNeedsSpread` | Low |
| Home rows do not repeat | HOME-01 | UX improvement | A shared used-set across rows in priority order | AC-HOME-01-2; a library of 4 unwatched films shows them once | All | none | `HomeSuggestionsTest.rowsDoNotShareTheirFirstFour` | Low |
| Day-stable Home | HOME-01 | Confirmed defect | Rows, hero order and reasons are the same for viewer and day, across restarts | The same library on two launches gives identical hero suggestions; the next day may differ | All | none | `HomeStabilityTest` (restart, same day) | Low |
| New episodes, Recently watched, Because you watched X, Hidden gems, Recently downloaded rows | HOME-01, HOME-05, HOME-03 | Feature | Rows from section 3.2, each with a reason line, hidden below their minimum, hideable in the layout | One test per row against its rule; a new profile shows none of the personal rows; a hidden row is not computed | All | Source date added, LIB-11 | `HomeRowRulesTest`, `HomeLayoutScreen` extension tests | Low |
| Hero swipe and reason line | HOME-03 | UX improvement | Swipe on touch, arrow keys on the focused hero, a reason under the title | Swipe changes suggestion and restarts the dwell; reduced motion has no auto-advance and no animation | Phone, tablet | none | UI test on the carousel; phone walk | Low |
| Measure the idle search page | new | Investigation | A recorded measurement of `searchDiscovery` with credits, with and without a scan | Numbers for cold, warm, and during scan on the Phone 2a and the large fixture; the cause ranked in 4.1 confirmed or struck | All, Android first | none | `SearchPerformanceTest` extension; log marks in `reflux.log` | Low |
| Idle search in one pass | new | Developer observation (unreproduced) | One library read, counts in memory, cached per generation, debounced during scans, content shown at once | Idle page first paint under a budget set by the measurement; one scan does not restart it more than once per interval; counts equal the old values | All | Measurement above | `SearchDiscoveryTest` (counts equal), perf test | Medium: a rewrite of counts |
| Redesign "Start with" and genres | new | UX improvement | Personal shortcuts only; quality and decade in a filter sheet; genre chips on phones | Every shortcut has count above zero; no genre under 3 works; focus order by every input | All | LIB-05 | Search UI tests, focus tests | Low |
| Pinned search field | new | UX improvement | Field and scope tabs stay while results scroll | Field visible after scrolling 40 results; Down from the field reaches the first result; TalkBack order field, tabs, results | Phone, tablet | none | `SearchStickyFieldTest`, phone walk | Low |
| Typo tolerance and bare surnames | new | Feature | Edit distance one for long words; a unique bare surname finds that person's works | "gladiater" finds Gladiator ranked below exact; ambiguous surnames find nothing extra | All | none | `SearchMatcherFuzzyTest`, `SmartQueryParserTest` extension | Medium: ranking changes |
| Alternative titles | new | Feature | Provider translations and aliases stored and searched | An English query finds a work whose server title is romaji, once metadata has run | All | Metadata sync | `SearchAliasTest` with a Trakt fixture | Medium: new column |
| Outside suggestions (opt-in) | new | Feature | Trakt trending and related, shown after opt-in, with the four availability states, never a Play on an unavailable item | Off: no request is made, tested; On: each state labelled in text; an outside item cannot be favourited or continued | All | Trakt terms check, opt-in setting | Fake HTTP fetcher tests, `AvailabilityLabelTest` | High: privacy, terms, rate limit |
| Status bar walk | new | Investigation | Record the status and navigation bar behaviour on Home, Search, Details and mini-player | Screenshots on phone and tablet in three navigation modes; any overlap logged as a defect | Android | none | Instrumented walk, screenshots in `docs/verification` | Low |
