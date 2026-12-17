# H3 (HOME-10): implementation record and code review, 2026-12-17

Branch `feat/run3-taste` (worktree `reflux-worktrees/taste`), from `fix/run3-regression` at `0bb629b8`. **Written while the full interface regression ran: nothing below has been compiled or run.** Everything here is from reading the code; verification follows the regression.

## Commits

| Commit | What |
| --- | --- |
| `b458c1d9` | `Taste`: the profile's taste from its own viewing; `TasteTest` |
| `ed259a01` | Genre rows ordered by the taste, nothing finished in them; `HomeTasteTest` |
| `d46ba61f` | Rows of suggestions kept apart (AC-HOME-10-5); `DiscoveryOverlapTest` |
| `4751f713` | The row-start rule and the overlap rule applied together until both hold |
| `1f81a39e` | The hero's well-rated suggestions ordered by the taste |
| `f29f7b1e` | `HeroTasteTest` |
| `d1e5a150` | `HomeTasteTest`: Home asks nothing of the metadata provider (AC-HOME-10-1, in part) |

**Files changed (7, +491 −13):**
- `library/src/commonMain/kotlin/dev/reflux/library/`: `Taste.kt` (new), `HomeRules.kt`, `Home.kt`.
- `library/src/jvmTest/kotlin/dev/reflux/library/`: `TasteTest.kt`, `HomeTasteTest.kt`, `DiscoveryOverlapTest.kt` and `HeroTasteTest.kt` (all new).

## Review against the criteria

**AC-HOME-10-2: nothing finished offered.** Met in the code for every discovery row and for the hero's suggestions:
- **Genre rows:** `Taste.rank` drops `watched`.
- **Because You Watched:** `because` excludes watched and started works.
- **Hidden Gems:** excludes them as well.
- **Highly Rated Unwatched:** uses `unwatchedMovies`.
- **The hero's rated suggestions:** filtered before ranking.

The hero's last-resort fill (reason "From your library", `Hero.select`'s `rest`) still includes finished works, after every unfinished one, so that a small library's hero is never empty. That fill was present before H3. **Finding R1:** whether "From your library" counts as a discovery suggestion under AC-HOME-10-2 is a reading of the criterion, not settled by code. Left as it is; for the developer.

**AC-HOME-10-3: no personal reason without viewing.**
- **Code:** `Taste.of` returns `NONE` when no finished or started work has a genre or a series. `genres(taste, …)` then takes no genre "from viewing", so every genre row says "One of the genres most of your films have…". Because You Watched needs a finished work. Met.
- **Finding R2 (wording):** a genre backed only by *started* works is called "A genre you have watched films or shows in". Started is watched in part, so this is defensible. "finished or started" would be exact.

**AC-HOME-10-4: one viewing does not outrank more.**
- **Code:** `Support` compares the number of works first and recency only on a tie, and the genre rows keep that order (`own` first, then the library's). Met for finished works.
- **Finding R3:** a started work counts 0.5. Two *started* works in one genre (1.0) tie with one *finished* work (1.0), and the more recent wins. If the criterion's "more of the profile's viewing" means more works, however far they got, two starts can lose to one finish. Changing the order to count works first, then the finished share, then recency would remove the ambiguity. Not changed until the criterion's reading is confirmed.

**AC-HOME-10-5: no two discovery rows share more than half of their first eight.**
- **The rule:** `HomeRules.apart` is applied to Because You Watched, Highly Rated Unwatched, Hidden Gems and genres, against every earlier discovery row's first eight. Each row is checked against all of them, not only its neighbour.
- **With the row-start rule:** both are applied in a loop until neither changes the row. Each pass only removes or reorders works, so the loop ends.
- **A row shorter than eight:** it cannot push repeats past its first eight, so it drops them. It may then fall below its minimum and not be shown; that is the rule working, not a gap.
- **Finding R4:** which rows are "discovery" is a choice made here. "Stunning in 4K HDR" and the series rows are left out, as rows of a property rather than suggestions. If the developer counts them, add their sections to the set in `Home.kt`'s `add`.

**AC-HOME-10-1: nothing sent.** In part. `Library.home` has no client of any kind, and the new test asserts that the metadata provider is not called. The interface's own image requests are not covered. A full proof needs a recording HTTP client under the interface, as the plan says. Still owed.

**AC-HOME-10-6: fixed rows.** Continue Watching, Recently Added and Latest are not discovery rows, and H3 does not change them. Unaffected.

**AC-HOME-10-7: Highly Rated Unwatched.** Its reason is "Films you have not watched, the better rated tending to come first". The row is unwatched films sorted by rating. `apart` and the row-start rule may move some down, which "tending to" already allows. No mismatch: unchanged.

## Overlap limit, exclusion, tie-breaks, empty history (inspection)

- **Overlap limit:** `allowed = OVERLAP_SPAN / 2` = 4, so "more than half" is exactly what is refused. A work in two earlier rows' spans counts against both.
- **Genre exclusion:** finished works are excluded even for an empty taste. Before H3, a genre row put finished films after unfinished ones. A genre row may now fall below its minimum of 4 and not be shown, so libraries with much watched will show fewer genre rows. This is an expected change in what Home shows; it may change existing Home test expectations.
- **Tie-breaks:** within equal scores the caller's order holds. That is the day's order (`dailyOrder`, stable by identity) for genre rows and the hero, so the result is deterministic.
  - **Finding R5:** with a taste, the hero's top rated suggestions are fixed by score from day to day; variety now comes only among equal scores. That is HOME-10's "the hero takes its suggestions from the same ranking". Hero tests that expect a different first suggestion each day will show whether it is acceptable.
- **Empty history:** every score is 0, so the order is the day's alone. That is what Home did before H3, except that finished works are now left out, and a profile with no viewing has none.

## The search page's genre guess (finding R6)

- **What it is:** `homeGenreRows` guesses Home's genre rows from *finished films* only, through the old overload of `HomeRules.genres`. Home itself now counts finished and started works, films and shows. The guess is used only as the search page's `onHome` filter: it stops Search suggesting a genre Home already has a row for.
- **Only before Home is made:** after the profile's first Home of the process, `Library.genresOnHome` holds the rows Home actually showed, and the guess is not used.
- **When the two disagree:** only when Search is opened before Home has been read in this process, and only if started works change the profile's top two genres. Then Search could offer a genre that Home also has a row for, or hold back one Home does not show. Both outcomes were already possible before H3, because the guess has never known which genre rows survive `compose`.
- **Visibility:** low, and transient. Not changed. Making `homeGenreRows` build the same `Taste` from `movies` (finished and started) would align them.

## Missing test cases (to add with verification)

1. **`TasteTest`:**
   - a film in two genres counts toward each;
   - a series with no genres still makes a taste;
   - two started works against one finished (R3).
2. **`DiscoveryOverlapTest`:**
   - a `rowLimit` below eight;
   - a work already in two rows (`MAX_ROWS_PER_WORK`) together with the overlap rule;
   - the loop's interaction with the row-start rule when both apply.
3. **`HomeTasteTest`:**
   - a show's viewing;
   - two profiles, each with its own taste;
   - Search's guess against Home's rows (R6).
4. **`HeroTasteTest`:**
   - away-only selection with a taste;
   - favourites still taking their places.

## Decisions for the developer

- **B-216, More Like This:** whether it falls back to the taste when fewer than three related works exist, or keeps its rule as it is. **Pending; no fallback implemented.**
- **R1 and R4:** the extent of "discovery".
- **R3:** the reading of "more of the profile's viewing".

## Decided, 2026-12-17

| Finding | Decision | Done |
| --- | --- | --- |
| R1 | D-77: the hero's fill suggests nothing finished; fewer or none if nothing is left | `8f11787c`; `HomeSuggestionsTest` updated to the decided behaviour |
| R2 | Say "started" when no work of the genre was finished | `8f11787c`; `HomeTasteTest.aGenreOnlyStartedSaysSo` |
| R3 | D-78: distinct works first, recency breaks ties | `8f11787c`; `TasteTest`: two started works against one finished yesterday, works and finishes together, equal counts by recency, a film in two genres, a series without genres |
| R4 | D-79: the four rows above are the suggestions | Recorded with AC-HOME-10-5 in FEATURE-INVENTORY.md |
| R5 | D-80: taste first, the day breaks ties | No change |
| R6 | Deferred as B-229 | Tracker entry; no code change |
| B-216 | D-81: More Like This keeps its rule, no taste fallback | Tracker entry |

None of this has been compiled or run yet. Owed:
1. The new and changed classes, one at a time.
2. The Home and SearchDesign tests.
3. Evidence for AC-HOME-10-1's image requests.

## Verification, 2026-12-17

All on the Windows 11 development machine (physical), one Gradle process at a time, each `./gradlew <task> --tests <class> --rerun` in `reflux-worktrees/taste`. Run after `feat/beta-4-foundations` (`3212efea`) was merged in (`530edb38`).

**New library classes:**

| Class | Tests | Result |
| --- | --- | --- |
| `TasteTest` | 14 | pass |
| `HomeTasteTest` | 5 | pass |
| `DiscoveryOverlapTest` | 5 | pass |
| `HeroTasteTest` | 3 | pass |

**Fixture corrections on the first run, not product changes:**
- **`HomeTasteTest`:** Latest and Highly Rated Unwatched had used both of every film's two places (AC-HOME-01-5), so no genre row could appear. Both are now hidden in its layout, as `SmartLibraryTest` hides Latest.
- **`DiscoveryOverlapTest`:** one case started a row with an earlier row's first four, and the existing row-start rule cut one work from it.
- **`HomeTasteTest`, the profile case:** its first assertion matched "you have" in "films you have not finished".

**Changed expectation, D-77:** `FeaturedTest.watchedWorksStepAsideWhileAnythingIsUnwatched` asserted that a library with everything finished still filled the hero with finished works, the behaviour D-77 reverses. It now asserts no suggestion, and only the unfinished work where there is one. `HomeSuggestionsTest.onlyWorksWithArtworkAndPlayableAndUnwatchedFirst` was changed the same way (`8f11787c`). 12 of 12. Recorded separately from the criteria below: it is a decision applied to an existing test, not new coverage.

**Suites and gate:**
- `:library:jvmTest --rerun --continue` (whole suite, `8d152153`): 59 classes, 503 tests, 0 failed, 1 skipped, 1 m 55 s.
  - An earlier run, before the `FeaturedTest` change and the edge-case tests, had 500 tests and that one failure.
- Detekt gate `:ui:detektMetadataMain :library:detektMetadataMain`: both analysed, pass.

**Interface classes, each alone** (`:ui:jvmTest --tests dev.reflux.ui.<Class> --rerun`, at `20f6fce3`). Every one exited 0, with 0 failed and 0 skipped:

| Class | Tests | Time (s) |
| --- | --- | --- |
| `HeroFocusTest` | 2 | 36 |
| `HeroHoldTest` | 3 | 79 |
| `HeroRendersTest` | 6 | 44 |
| `HeroStatesTest` | 4 | 13 |
| `HeroSwipeTest` | 11 | 29 |
| `HomeChoicesTest` | 6 | 80 |
| `HomeEditorUiTest` | 4 | 13 |
| `HomeEntryMatrixTest` | 10 | 268 |
| `HomeFocusTest` | 6 | 31 |
| `HomeLoadingUiTest` | 2 | 10 |
| `HomeNewEpisodesUiTest` | 2 | 13 |
| `HomeRowsChosenUiTest` | 3 | 15 |
| `KeptHomeUiTest` | 7 | 13 |
| `SearchDesignTest` | 12 | 25 |
| `SearchEpisodesUiTest` | 5 | 14 |
| `SearchFieldLeftTest` | 3 | 10 |
| `SearchRendersTest` | 1 | 10 |
| `SourcesInlineAndBrandHomeTest` | 8 | 17 |
| `ScreensTest` | 23 | 39 |

That is 120 tests across 19 classes. No interface expectation changed.

`SearchDesignTest` checks Search against Home only after Home has been made, where the two agree by construction (`genresOnHome`). The window before it (R6, B-229) is not exercised by any test, and stays deferred.

The full interface suite has not been run on this branch; it is owed after the merge into `feat/beta-4-foundations`.

## Criterion status, 2026-12-17

| Criterion | Implemented | Unit tests | Interface tests | Status |
| --- | --- | --- | --- | --- |
| AC-HOME-10-1 nothing of the viewing leaves the device | Home and the taste read only the library | `HomeTasteTest`: no metadata-provider call while Home is made | none | **Partly verified.** The interface's image requests (artwork for Home's cards and hero) are not yet shown to carry nothing of the viewing; a recording HTTP client under the interface is owed |
| AC-HOME-10-2 nothing finished in suggestions or the hero | yes, with D-77 | `HomeTasteTest`, `TasteTest`, `HeroTasteTest`, `FeaturedTest` | Home classes pass unchanged | **Met (automated)** |
| AC-HOME-10-3 no viewing, no personal reason | yes | `HomeTasteTest`, `TasteTest` | as above | **Met (automated)** |
| AC-HOME-10-4 one viewing below more | yes, D-78 (distinct works) | `TasteTest` (two started against one finished; together; equal counts by recency), `HomeTasteTest` | as above | **Met (automated)** |
| AC-HOME-10-5 suggestion rows apart | yes, D-79's rows | `DiscoveryOverlapTest` (5, including rows shorter than eight) | as above | **Met (automated)** |
| AC-HOME-10-6 fixed rows always shown | unchanged by H3 | existing Home tests | as above | Unchanged: not re-proved by H3 |
| AC-HOME-10-7 Highly Rated Unwatched states its rule | unchanged, its reason holds | none new | none | Unchanged; no mismatch found |

Physical devices: none used for H3. HOME-10 has no criterion that needs one, beyond the Home walks already planned for the Fire TV and the phone.
