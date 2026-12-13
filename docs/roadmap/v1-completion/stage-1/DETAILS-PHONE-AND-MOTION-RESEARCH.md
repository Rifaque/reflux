# Details pages, phone layouts and navigation motion

Research for Beta 4 (`0.9.0-beta.4`), 2026-12-13, read on `beta-4` at `2d7333a`. Status: research; nothing here is implemented.

Source paths are under `ui/src/commonMain/kotlin/dev/reflux/ui/` unless they start with another module. Labels: **Confirmed** (read in code), **Reported** (by the developer, not reproduced), **Hypothesis** (with how to confirm), **Recommendation**.

## 1. Details page today

Confirmed. One composable serves movie, show and episode (`screens/DetailsScreen.kt:121-230`): a `LazyColumn` of header, versions, season tabs, season blurb, episode rows, cast. There is no per-form-factor page; the differences are branches on `FormFactor` (`:171`, `:199`, `:474`, `:574`).

| Element | Phone | Tablet / desktop | TV / Fire TV |
| --- | --- | --- | --- |
| Header | Backdrop, no beside-poster unless width minus chrome >= 760 dp and height >= 600 dp (`:158`); header min height 560 dp, never more than the screen leaves (`:156`) | Poster 220 dp beside the title (`:294`) | Poster 164 dp, header min 424 dp |
| Overview | 5 lines, 2 on a short screen (`:330`); not expandable | Same | Same |
| Action row | `FlowRow`: Play, From the start, then one icon group (watched, favourite, download), then Identify or All episodes (`:344-411`) | Same, wider gaps where focus ring shows (`:355-361`) | Same, 22 dp gaps |
| Versions | Card with "Always play this" beneath it (`:478-483`) | Beside, 188 dp column (`:485-490`) | Same as tablet |
| Episodes | Row, with mark at the end and "N versions" beneath (`:574-580`) | One line, 160 dp versions column and 56 dp mark (`:582-590`) | Same, 24 dp gap |
| Cast | Horizontal row, 84 dp circles (`:753-774`) | Same | Same |

**Action hierarchy.** Play is the only `PRIMARY` button; "From the start" and Identify/All episodes are `QUIET` buttons; watched, favourite and download are glass icon buttons (`:349-401`). Watched is a check icon, `selected` when watched, labelled "Mark as watched" / "Mark as unwatched" (`:365-372`); favourite swaps `HEART` for `HEART_FILLED` (`:373-378`). Download state shows as an icon plus a progress line and label (`:419-424`). Recommendation: keep the hierarchy (one primary, one secondary, a group of toggles). Add a text-labelled state line on phones for watched ("Watched" / "Unwatched"), because an icon that only changes fill is the sole carrier of state outside the semantics; for a show, watched must say what it affects (the whole show) before it acts, see 1.3.

### 1.1 Similar and related content

Confirmed: none. `grep` for similar, related, recommend, "because you" in `ui` and `library` finds only the unrelated "Recommended" version chip (`:525`). The details page ends at Cast (`:225-227`). There is no "More like this", no collection strip, no "more from this person".

### 1.2 What can be offered from the library alone (what next)

Data Reflux stores, read from `library/src/commonMain/sqldelight/dev/reflux/library/db/Library.sq`:

| Signal | Stored | Where | Usable for "what next" |
| --- | --- | --- | --- |
| Genres | Yes, per provider row and per source row (`genres TEXT`, `Library.sq:252`, `:282`) | `Metadata.genres`, read at `state/Models.kt:297` | Same-genre works, ranked by shared genres |
| Franchise / collection | Movies only: `collection_id` (`Library.sq:259`), `provider_collection` (`:304`); user collections (`:312`, `:320`) | `Home.kt:107` builds franchise rows with `minimum = 2` | "More in <collection>" where two or more films are present; reuses `collectionEntries` |
| Cast and crew | Yes, by name only: `credit(item_id, position, name, role, character, profile_url)` (`Library.sq:328`) | `Library.cast`, `library/Descriptions.kt:70`; only Trakt (`TraktProvider.kt:261`) and Plex (`PlexSource.kt:191`) supply credits; Jellyfin deliberately does not (`JellyfinSource.kt:564`) | "More with <actor>" by name match; no person id, so namesakes can collide (Hypothesis; confirm with a fixture of two actors of one name) |
| Watch state | Yes, per profile | `card.entry.watchState` | Exclude watched works; prefer part-watched |
| Next episode | Yes | `showSummary(...).next` (`Models.kt:288-293`), drives Play label and first season | Already used |
| Year, runtime, rating | Yes | `Formatting.facts` | Tie-breakers only |

Recommendation. A single strip, "More like this", built deterministically and explained:

1. Candidates are works in the same `LibraryScope` that are playable now (not offline, not the work itself, same kind).
2. Score = 3 per shared collection, plus 1 per shared genre (Jaccard-weighted), plus 2 for a shared director or creator (name match, `CreditRole.DIRECTOR`/`CREATOR`), plus 1 per shared top-5 billed actor. Ties break by unwatched first, then title key. The same input always yields the same order; no randomness.
3. Show at most 12; hide the strip when fewer than 3 qualify. Each card states why in one line ("Same collection", "Directed by X", "Drama, Crime"), which is what makes it useful rather than random.
4. Entries that cannot play (source unavailable) are filtered out, never shown with Play. Where a work is in the library but its source is away, the card may appear only in an "Unavailable" state without a play action, or not at all; Recommendation: not at all in this strip.

External recommendations (a provider's "similar titles") are a separate, optional layer. Anything it names that is not in the library is shown as information only: no Play, no download, an explicit "Not in your library" label, and no network call unless the developer has switched online lookups on (Settings, `screens/SettingsScreen.kt`). Recommendation: do not build the external layer for 1.0; the library-only strip answers the question without a new dependency.

**Decided, not repeated:** no Cast page. A cast member is not a link; "More with <actor>" is reachable only as the reason text on a card, not as a page.

### 1.3 Watched and favourite state, additions

- A show's watched toggle (`:365`) acts on `app.setWatched(card.id, ...)` for the whole show; the user is not told how many episodes change. Recommendation: confirm for a show ("Mark 42 episodes as watched?") unless it is the reverse of a toggle the user just made, with undo.
- A season has no watched action at all (only `SeasonDownload`, `:654`). Recommendation: a season overflow with "Mark season watched / unwatched".
- Episode rows show a 18 dp check only when watched (`:714`); there is no text. The row semantics carry "Watched" (`:682`). Keep, and add the check to the thumbnail corner (see 3).

## 2. Cast portraits

Confirmed: the portrait is `ArtworkImage(person.picture, 84.dp, Modifier.fillMaxSize(), alignment = Alignment.TopCenter)` inside `Box(Modifier.size(84.dp).clip(CircleShape))` (`DetailsScreen.kt:761-762`). `ArtworkImage` always uses `ContentScale.Crop` with the given alignment (`components/Artwork.kt:126-132`). So the crop is already top-biased, and `TopCenter` is applied only when the source is taller than square.

What is not known (Hypothesis): the source aspect. `Credit` stores only a URL string (`core/.../metadata/Metadata.kt:45`, `library/Library.sq:328`), no width or height. Trakt headshots and Plex `thumb` addresses are the only inputs (`TraktProvider.kt:265`, `PlexSource.kt:194`); this repository does not show their dimensions and none was fetched. Where a source is portrait 2:3, a square `Crop` shows the top 67 % of the height, and a circle inscribed in that square trims the corners, so a face placed in the upper-left or upper-right of a close-up is clipped. Where a source is landscape or square, `TopCenter` has nothing to do and the centre crop applies. How to confirm: render the cast row against the 20 largest-cast works of the developer's library with `launch-frame` or a `ui` harness and measure, per image, face box against the 84 dp circle (a face detector in a test is not needed; a hand-marked eye line is enough for a 20-image sample).

Reported: circular crops cut faces. Not reproduced.

Recommendation, in order of preference:

1. Replace the circle with a **2:3 rounded rectangle** (`Shapes.small`), 80 dp wide, 120 dp tall, `Crop`, `TopCenter`. It shows the whole of a 2:3 source, the shape matches the posters used everywhere else, and it needs no dimension data. Row height grows by 36 dp; the name and character lines stay below (`:768-769`).
2. If circles are kept for identity, use a vertical bias of 0.2 (not `TopCenter`, which puts the very top of hair at the circle edge), applied via `BiasAlignment(0f, -0.6f)` for sources with height/width > 1.3, and centre otherwise. This needs the decoded bitmap's size, which `rememberArtwork` already returns (`Artwork.kt:93`).
3. Placeholder: keep initials (`initials`, `:776`) in the same shape. For a missing picture the initials sit on `surfaceElevated`; recommendation: use `titleTones(name)` (`Artwork.kt:141`) so neighbours differ. Accessibility is unchanged: the image is hidden, the card is one stop (`:760`).

## 3. Phone episode list

Confirmed. `EpisodeItem` (`DetailsScreen.kt:562-592`) on a phone is a column: a row of `EpisodeRow` plus the 56 dp download mark, and, where versions exist, a "N versions" button beneath, right aligned (`:574-580`). `EpisodeRow` (`:677-717`) is: 8 dp padding, a **176 dp wide** 16:9 thumbnail, 16 dp gap, then a text column (caption up to 3 lines, one facts line, overview 2 lines), then an optional check.

Arithmetic (derived from the code; to be confirmed by a harness measurement): a 360 dp phone has 16 dp margins (`design/Layout.kt:profile`), so a row is 328 dp. With the download mark and its 4 dp gap, `EpisodeRow` gets 268 dp; minus 16 dp padding, 176 dp thumbnail and 16 dp gap leaves about **60 dp** for the title, facts and description. Without a mark the text column is about 120 dp. That is why the row reads as crowded: the thumbnail takes two thirds of the width and the whole text and the download control compete for the rest. The developer's observation (two columns, download plus "S1 E1" plus title plus description) fits this.

Recommendation: a phone-only layout (`FormFactor.PHONE`; also `COMPACT_RAIL`), same data.

| Rule | Value | Test |
| --- | --- | --- |
| Row structure | Line 1: thumbnail 112 dp x 63 dp (16:9) at the start, beside it a text column; download is **not** in the row's first line | Layout bounds |
| Thumbnail | Max 36 % of row width, never above 128 dp; overlays: progress bar along the bottom edge, watched check in the corner, runtime chip | Bounds test at 320, 360, 411 dp |
| Title | `S1 · E1` label as a caption line, title below in `bodyStrong`, 2 lines max, ellipsis | Longest-title fixture does not overlap the thumbnail |
| Description | 2 lines clamped, tap on a "More" text button or the chevron expands in place to the full text; collapsing returns scroll position; expansion state kept per episode id for the page's lifetime | Expand then rotate: state kept; semantics expose expanded / collapsed |
| Primary tap | Whole row plays (unchanged, `:680-686`) | Tap anywhere except the controls plays |
| Secondary actions | A single "more" icon button (48 dp touch target, 40 dp glyph box) opens a sheet: Download / Remove download, Mark watched, N versions | Each target >= 48 x 48 dp (`minTargetDp`, `Layout.kt`) |
| Download visibility | A state glyph beside the runtime in the facts line (outline arrow, ring with percent, check) of 16 dp, **not interactive**; progress ring shown only while queued or running; the action lives in the sheet | Glyph never takes focus; sheet action carries the state text |
| Versions | "2 versions" becomes a line in the sheet and a small label in the facts line, not a button beneath the row | Row height does not change between episodes with and without versions |
| Row height | Min 80 dp, max about 144 dp with description expanded off; constant within a season for rows without long text | Fixture check: no row varies by more than the text clamp |
| Watched | Check on thumbnail corner plus "Watched" in the semantics (`:682`); the progress bar uses the existing `episode.progress` (`:696`) | Existing state description kept |

This matches UX-15 (no accidental overflow) and UX-17 (spacing) in `FEATURE-INVENTORY.md`. It extends DOWN-07 (kept shows by season) by giving the same season grouping on the Downloads page; it does not change DOWN-07's scope.

Non-phone: keep the current row on tablet, desktop and TV, but fix the rows' alignment issue the code already handles (`:598`). A TV needs the mark reachable by a step right (`:581`); do not apply the sheet approach to TV, where the focus ring needs the explicit mark.

## 4. Season switching

Confirmed. State: `var season by rememberSaveable(itemId) { mutableIntStateOf(details.initialSeason) }` (`:137`). Switching is a row of `Tab` chips in a `horizontalScroll` (`:186-193`, `components/Controls.kt:560`), on all form factors; there is no dropdown, no season picker. `initialSeason` is the season holding the next episode (`Models.kt:293`). The row of episodes is `items(episodes, key = { it.id.value })` (`:218`), so changing the season swaps the list; the season's `SeasonAbout` item (poster, name, year, count, overview) appears when the season has a name or overview (`:213-217`).

Problems found:

| Problem | Evidence | Kind |
| --- | --- | --- |
| Tab label has no episode count; the count appears only in `SeasonAbout` and only when the season has a name or overview (`:213`, `:744`) | Code | Confirmed |
| Season 0 is labelled "Specials" by `Season.title` (`core/.../MediaItem.kt:44`) and sorted by season number, so on a show with a Season 0 it is probably the first tab and may be the opening tab if its episode is "next" | `Models.kt:293` (only if next is in it) | Confirmed for label; ordering Hypothesis, confirm by test with seasons 0,1,2 |
| 15+ seasons give a long scroll row; the selected tab is not scrolled into view on change or on restore | `Row(Modifier.horizontalScroll(rememberScrollState()))` (`:187`) has no scroll-to-selected | Confirmed |
| Switching season does not reset or restore the list scroll: the `LazyColumn` index stays, so a short season can leave the viewport on a blank area, and a switch does not return to the tabs | `list` is one state (`:148`) | Hypothesis; confirm with a harness: scroll to episode 10 of season 1, switch to a 3 episode season |
| Season is `rememberSaveable(itemId)`, so it survives rotation and back; but a deep link ("open season 2, episode 4") has no destination: `Destination.Details(itemId, scope)` carries no season (`state/Navigator.kt`) | Code | Confirmed |
| Season change on TV: tabs in a scroll row with focus; the download-season button is in the same line (`:203-209`), so focus order is tabs then button | Code | Confirmed |

Proposal.

| Form factor | Control | Notes |
| --- | --- | --- |
| Phone | One **season selector button** in the sticky area above the episodes ("Season 2 · 10 episodes ▾"), opening a bottom sheet list: name, episode count, watched count, Specials last; tab chips only when there are four seasons or fewer | Reachable with a thumb; replaces a long sideways scroll |
| Tablet | Tab chips with a count ("S2 · 10"), selected tab scrolled into view; overflow to a menu button after 8 | Unchanged shape, counts added |
| Desktop | Chips as tablet plus a keyboard: Left/Right on the tab row, Ctrl+Page Up/Down | Pointer hover unchanged |
| TV / Fire TV | Chips with a focus ring, a directional step Left/Right, **never a sheet**; Up from the first episode returns to the selected chip; selection by focus alone does not change season until Select, to avoid reloading on a held direction | The current tab row already works with a remote (`:186`) |

Rules (all platforms): the season order is 1..n then Specials last; the opening season is the season with the next episode (existing), else the first with episodes; episode counts in labels and in `SeasonAbout` always shown; switching restores the scroll offset of the **previous visit to that season** (kept in `rememberSaveable` as `Map<seasonId, offset>`) and otherwise starts at the first unwatched episode; the focused element after a switch on directional input is the first episode row (`:218`), not Play; semantics: "Season 2, 10 episodes, selected" on the tab. Deep link: add an optional `season` and `episode` argument to `Destination.Details`, validated against the show's seasons (an unknown value falls back to the opening season). A season with zero local episodes is not offered (`details.seasons` already excludes empty shows, `Models.kt:285`; per-season empties are Hypothesis).

## 5. Phone UI overall

Confirmed in `design/Layout.kt` (`AdaptiveLayout.profile`): phone is `min(width,height) < 600` (`:formFactor`); poster 112 dp (148 tablet, 168 desktop); margins 16 dp (24 tablet, 40 desktop); gutter 10 dp touch, 16 dp directional; `minTargetDp` 48 for touch, 56 for directional, 32 for pointer, 46 for TV; navigation is a floating bottom bar of four destinations upright, a compact rail (72 dp) on its side; the mini-player is a 360 dp row (`dock`).

| Question | Finding |
| --- | --- |
| Touch target | `minTargetDp` is 48 only for `InputModality.TOUCH` (`Layout.kt`, `profile`); a phone with a mouse or controller gets 32 or 56. Many controls take `layout.minTargetDp` (12 uses in `ui/src/commonMain`), but `Tab` uses it only under touch and `EpisodeDownload` takes `maxOf(40, min(minTargetDp, 56))` (`DetailsScreen.kt:620`), so a download target is 40 dp on a phone with a pointer; the 56 dp `MarkWidth` is a width, not a hit size. Hypothesis: some rows have a 40 dp target under touch; confirm with an accessibility scan (`AccessibilityChecks`) on phone width |
| Reachability | The profile entry and Back are at the top (`NAVIGATION.md`); Play is inside the header at the bottom of the artwork, within thumb reach; the season selector, filters and sort (section 6) are top controls. Recommendation: place the phone's primary page action (filter, season selector) in the lower half or in a bottom sheet opened from a pill at the top |
| Navigation | A four-icon bottom bar; Downloads, Sources, Settings are one level down under the profile (`NAVIGATION.md`). Unchanged |
| Sheets | Offline sheet, Quick View, folder picker use the panel motion (MOTION.md). Keep one bottom sheet component for the season selector, sort and filter, episode actions; standard handle, drag to dismiss, Back closes it |
| Shrunk tablet UI | The desktop sidebar, the 2-column details pairs (poster beside text) are replaced by branches, but several screens are tablet layouts at a smaller scale: 40 dp sections (`:171`, 28 dp phone), the versions card, and the episode row's 176 dp thumbnail (section 3). Everything that uses a fixed 176, 188, 160 or 104 dp column (`:694`, `:489`, `:588`, `:760`) is a shrunk tablet value without a phone variant |

Recommendation: a `PhoneAudit` harness that lays out Details, Browse, Downloads and Settings at 320, 360, 411 and 600 dp and fails when a control is below 48 dp, a line overlaps or a column falls under 96 dp (the episode row would fail this today: about 60 dp).

## 6. Filter and sort per form factor

Confirmed: `BrowseScreen` (`screens/BrowseScreen.kt:161-193`) shows a title, a count and a poster grid; no sort, no filter control. LIB-03..06 (`FEATURE-INVENTORY.md:236-352`) specify the behaviour and options but not where the controls live. Add:

| Form factor | Control | Behaviour |
| --- | --- | --- |
| Phone | One row below the title: a "Sort: Title ▾" chip and a "Filters (n)" chip; both open a **bottom sheet**; the sheet has Apply and Clear; active filters show as removable chips below the row; the result count updates live in the sheet button ("Show 42 films") | The sheet is the one component of section 5; reachable with a thumb |
| Tablet | The same row, with menus (anchored popup) for sort and a side sheet (right, 360 dp) for filters; not a bottom sheet | Chips for active filters |
| Desktop | A toolbar: Sort menu, Filter popover with sections (genre, year, watched, resolution), a clear button, keyboard: focusable, Esc closes | Pointer targets 32 dp, keyboard arrow selection |
| TV / Fire TV | A first row of focusable chips above the grid: "Sort", "Filter", "Clear"; each opens a **full-height side panel** with a vertical list, Back closes, focus returns to the chip (existing rule, `NAVIGATION.md`); never a popup menu | D-pad only; no text entry |

Common rules (extends LIB-03, LIB-05, LIB-06, LIB-07): the sort control states the current order and direction in words (accessibility, LIB-03); a sort or filter no item supports is not shown (AC-LIB-03-2); the count is announced after a change; filtering never reloads the library (AC-LIB-03-3); the order and filters are kept per page (Movies, Shows, a source's library) and survive Back and rotation; clearing is one action; an empty result says "No films match" with "Clear filters" as its action (UX-19).

## 7. Navigation transitions

### 7.1 What is used now

Confirmed. A single `AnimatedContent` in `RefluxApp.kt:678-690` picks a `ContentTransform` by `PageRelation` (`pageTransition`, `:780-818`): deeper, back, onward, backward, across, arrival; fades, a scale (0.96 from, 1.02 out; TV 0.985) and, for sideways moves, a 28 dp slide. Durations: page 320 ms (TV 240), leaving 120 ms, arrival 420 ms (`design/Motion.kt:24`, `:65`, `:71`; `docs/product/MOTION.md`). There is **no crossfade-only** default: every relation scales or slides. With reduced motion `pageTransition` returns `None` (`:782`).

A card to Details "poster travels" is **not** a Compose shared element: `Modifier.arrivesFromCard` (`components/ArtworkConnection.kt:70`) draws the poster moving from its card to its place, a hand-made connection tested frame by frame (`MOTION.md` row 43). The back direction does not travel (`MOTION.md` row 44). `SharedTransitionLayout` was considered and left: the page is read before it is composed, so the two are not drawn together, and one work can appear twice on a page (`MOTION.md`, "What was learned"). Predictive back: Android uses `PredictiveBackHandler` only when `route == BackRoute.COLLAPSE` (the full player collapsing to the mini-player), publishing `app.backPreview`; page-to-page Back uses a plain `BackHandler` with the page's own transition (`android/app/.../MainActivity.kt:328-343`). `enableOnBackInvokedCallback` was not found in `android/app/src/main/AndroidManifest.xml`; because the handler is registered in code with targetSdk 36 (`android/app/build.gradle.kts:16`) that may be on by default (Hypothesis; confirm in a built manifest, not by reading the source manifest).

### 7.2 Official guidance read

- Compose shared elements: `SharedTransitionLayout` wraps content; `Modifier.sharedElement()` is for the same content in two places (hero), `sharedBounds()` is for visually different content sharing an area (container transform); they work best inside `AnimatedContent`, `AnimatedVisibility` or `NavHost`; limitations: no interoperability with Views/`AndroidView` (so not `Dialog`), `ContentScale` is not animated, no automatic shape morph (a circle to a rectangle); for those use `sharedBounds()` with `animateEnterExit()` (https://developer.android.com/develop/ui/compose/animation/shared-elements, read 2026-12-13).
- Predictive back design: full-screen surfaces scale to 90 % while the gesture runs, with a fade-through at 35 % progress; shared-element back previews let the surface detach from the edge, and this transition "does not work with FragmentManager, the Navigation Component, or Navigation Compose"; use the `PredictiveBackHandler` for custom stacks, as Reflux does (https://developer.android.com/design/ui/mobile/guides/patterns/predictive-back, read 2026-12-13).
- Not verified: Compose Multiplatform support of shared elements on desktop. The two JetBrains documentation URLs tried returned 404, so the claim is not made. Reflux uses Compose `1.12.1` (`gradle/libs.versions.toml:11`), and `SharedTransitionLayout` is in `compose.animation`; how to confirm: a desktop test composes `SharedTransitionLayout` with `sharedElement` on both pages.
- Material motion transitions (container transform, shared axis, fade through) are the vocabulary `MOTION.md` already adopts (https://material.io/design/motion/the-motion-system.html, cited there; not re-read for this note).

### 7.3 When to use what

| Situation | Transition | Reason | Today |
| --- | --- | --- | --- |
| Card or row to its Details page | Shared element on the poster plus depth (scale 0.96 and fade) | The same picture in two places (hero) | Hand-made travel; the exit has none |
| Details to Back | Depth undone, poster does not travel | A row clips what leaves it | Same |
| A mini-player to the full player | Container transform (`sharedBounds`) on phone and tablet; none where the picture is a native window (Windows, Linux) | One thing becomes another | The picture travels where composed; moved once on native windows |
| Along the navigation (Home, Movies, Shows, Search) | Shared axis X (28 dp, fade) | Siblings in an order | Same |
| Between utility and primary | Fade through | No relation | Same |
| Season switch | Crossfade of the list (120 ms), no slide | Same page, different data; a slide implies a new page | Instant swap (no transition at `:218`) |
| Sort or filter result | Crossfade 120 ms with the grid keeping scroll at the top; items use `animateItem()` only when reorder is the point | Orders change, not places | Not present |
| Sheet or panel | Up from 96 % / slide from the edge | A layer over the page | Same |
| Description expand | Animated height 160 ms | Local reveal | New |
| Tooltips, focus rings | Fade, none | Focus | Same |
| TV and Fire TV pages | Fade and scale only, no slide (existing `sectionTravelDp = 0`) | Focus travels, the page must not | Same |
| Reduced motion | None for pages; a crossfade of 0 ms | `MotionPolicy.reduced` (`Theme.kt:166`) | Implemented |
| Anything over a native video window | None | The window cannot be animated by the toolkit | Same |

### 7.4 Reduced motion

Confirmed. Android reads `Settings.Global.ANIMATOR_DURATION_SCALE == 0` only (`android/app/.../engine/AndroidAccessibility.kt:49`), so a user who has not set the animation scale to zero gets full motion even where the system's "Remove animations" is on through another route; two gates exist, `MotionPolicy.reduced` and `LocalAccessibility.current.reduceMotion` (UX-14, `FEATURE-INVENTORY.md`). Recommendation: one gate (UX-14 already asks); the section above changes nothing in it. A new transition must pass `MotionPolicy` and have a test like `PageMotionTest.withMotionReducedEveryPageIsThereAtOnce`.

### 7.5 Performance guard on TV and Fire TV

Confirmed: the material tier (`design/Material.kt:23`) disables blur (`BASIC`); `LocalBackdropBlur` is false where blur is not drawn (`theme/Glass.kt`, comment: seen on Fire OS 8). `Motion.profile(TV)` has smaller depth and no travel (`Motion.kt:71`). There is no frame-time guard that downgrades motion at runtime; "frame times on a Fire TV and Pad 7" are listed open in `MOTION.md` (line 71). Recommendation: an automatic tier for **transitions**, not only material: if the 95th percentile frame time over the first 10 transitions exceeds 20 ms on a device, set `pageDepth = 0` and drop the scale; never block input. Hypothesis, to confirm: measure `AnimatedContent` page transitions with `FrameMetrics` on the Fire TV Stick 4K Plus and record the jank rate before choosing a threshold.

### 7.6 Predictive back

Recommendation: keep the current approach (a handler only where the app owns the back preview). Add the page stack as a second predictive route on Android 14+: the preview scales the current page to 90 % with a fade through at 35 % per the design page above, using `PredictiveBackHandler` driving `app.backPreview`, and `Back` committing the existing `BACK` relation. The design page warns against the 90 % scale for Navigation Compose; Reflux has its own `Navigator`, so it is not affected. Not for TV (no gesture).

## 8. Gradients on Downloads, Settings and Profiles

**Confirmed in code.** All three pages are built on one shared function, `Page` (`screens/SourcesScreen.kt:103`), and it draws `AmbientBackdrop` (`screens/HomeScreen.kt:521`) behind everything: a pale radial light from the middle of the top edge (7.5 % of the state colour, reaching 60 % of the longer side) and a weaker one from the bottom (2.5 %). It does not scroll with the page. Sources, About and the other utility pages have it too.

Its own comment says what it was made for: "screens that have no artwork of their own, so an empty state still has depth". On a page full of rows it is no longer behind an empty state; it is a lighter patch behind the first rows.

| Place | Gradient | Purpose |
| --- | --- | --- |
| Downloads, Settings, Profiles, Sources, About | `AmbientBackdrop` through `Page` | Depth where there is no artwork |
| First run, Details that cannot be shown | `AmbientBackdrop` directly (`HomeScreen.kt:537`, `DetailsScreen.kt:242`) | The same, on an empty page |
| Downloads' rows without a poster | Title tones, `DownloadsScreen.kt:174` and `:228` | A stand-in for artwork |
| Profiles' cards | A lit hairline of the glass material, `theme/Glass.kt:127` | Edge of a floating surface |
| Home, Details | The artwork's own colour | Media Atmosphere, a setting |

Reasons to change it: it is a glow behind content (AP-10's reasoning, though that exclusion names the website's hero); on an 8-bit panel a 7.5 % light over a very dark base can show bands; and it gives the rows near the top another background than those further down, so the same grey text has slightly different contrast. Whether the bands are visible on the phone and the tablet has not been looked at.

There is one dark appearance; no light mode exists, so only the dark one is concerned.

**Recommendation: remove it from pages with lists, keep it on empty and first-run pages.** Downloads, Settings, Profiles, Sources and About then stand on the plain background, and their groups are separated by the surface colours of the design system. Downloads gets its character from artwork (DOWN-03), not from a light. The stand-in tiles become one flat tone with the title's first letter. The alternative, a weaker light everywhere, keeps the uneven contrast and gains little. Renders of both beside today's are shown to the developer before it is settled ([D-51](DECISIONS.md#pending-decisions)).

## Proposed requirements

| Proposed item | Extends | Kind | Behaviour wanted | Acceptance criteria | Platforms | Depends on | Suggested tests | Risk |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Cast portrait crop | UX-16 | Developer observation | Cast shows whole faces: 2:3 rounded rectangle, top-biased, tinted placeholder | 1. Source 2:3 shown uncropped; 2. a landscape source is centre cropped; 3. a missing picture shows initials on a per-name tone; 4. the card stays one accessibility stop | All | None | `DetailsCastShapeTest`; screenshot at three widths | Low |
| Phone episode row | UX-15, UX-17 | Developer observation | Phone episode rows follow the table in section 3 | 1. Text column >= 160 dp at 360 dp; 2. every control >= 48 dp; 3. description expands in place and keeps state through rotation; 4. download action is in the sheet with its state said in words | Phone | UX-16 | `PhoneEpisodeRowTest`, `PhoneAuditTest` | Medium (rows used by focus and download tests) |
| Season selector | UX-15 | UX improvement | Selector per form factor; counts; Specials last; scroll restore | 1. Phone with 5 or more seasons uses a sheet; 2. the selected chip is scrolled into view; 3. switching restores each season's offset; 4. a TV remote never opens a sheet | All | Deep link item | `SeasonSwitchTest`, `DetailsFocusTest` | Medium |
| Details deep link to season and episode | New | Feature | `Destination.Details` accepts season and episode | 1. Valid season opens it; 2. unknown falls back to the opening season; 3. Back returns to the origin | All | Navigation | `NavigatorDetailsTest` | Low |
| Watched confirmation and season action | New | UX improvement | Show-level watched asks with the count and undo; a season has "Mark season watched" | 1. A show toggle confirms with the number of episodes; 2. undo restores the prior state; 3. a season action changes only that season; 4. the state is spoken | All | None | `WatchedScopeTest` | Medium |
| Library-only "More like this" | New | Feature | Deterministic strip with reasons, hidden below 3 results | 1. Same input same order; 2. never contains the work, watched works last, unavailable works never; 3. each card names its reason; 4. no network call | All | Collections (LIB-08) | `SimilarWorksTest`, `DetailsSimilarUiTest` | Medium (name-based credits) |
| External recommendations | New | Feature (deferred) | Information only, labelled, off by default | 1. No Play or download on an item not in the library; 2. nothing sent unless lookups are on | All | Online lookups setting | `ExternalSuggestionsTest` | Medium (privacy) |
| Filter and sort controls per form factor | LIB-03, LIB-04, LIB-05, LIB-06, LIB-07 | UX improvement | Controls as in section 6 | 1. Phone uses a bottom sheet with Apply and Clear; 2. TV opens a side panel and returns focus to the chip; 3. order and direction are in words; 4. count announced | All | LIB-07 | `BrowseControlsTest` per form factor | Medium |
| Season and sort crossfade | UX-14 | UX improvement | 120 ms crossfade on season switch and on sort result, none when reduced | 1. Reduced motion has none; 2. input is not blocked; 3. focus is kept | All | `Motion` tokens | `PageMotionTest` additions | Low |
| One reduced-motion gate | UX-14 | Confirmed defect (two gates) | `MotionPolicy` and `LocalAccessibility.reduceMotion` agree; Android honours the system "remove animations" | 1. A single source; 2. a test fails on a second gate | Android, desktop | None | `ReducedMotionGateTest` | Low |
| Transition guard on TV and Fire TV | UX-14 | Investigation | Measure and downgrade page motion on slow devices | 1. Frame times recorded on Fire TV; 2. threshold chosen from data; 3. downgrade never blocks input | TV, Fire TV | Device | `FrameMetrics` run, recorded in `VERIFICATION.md` | Medium |
| Predictive back for pages | UX-14 | Feature | Android 14+ back preview of a page | 1. Cancelling returns without a state change; 2. committing equals the existing Back; 3. off with reduced motion | Android phone, tablet | Manifest check | `PredictiveBackPageTest` (instrumented, emulator) | Medium |
| Shared element for the poster | UX-14 | Investigation | Decide whether `sharedElement` replaces `arrivesFromCard` | 1. Desktop and Android compile and run; 2. the back direction travels or is documented; 3. one work twice on a page is handled | Phone, tablet, desktop | CMP support check | Spike test | High (reverses a recorded decision) |
| Gradient pass | UX-18 | Developer observation, confirmed in code | The ambient light stays on empty and first-run pages and leaves pages with lists | 1. No page-wide light on Downloads, Settings, Profiles, Sources and About; 2. first run and empty pages keep theirs; 3. contrast tests pass | All | D-51 | `ContrastTest`, rendered comparison | Low |
