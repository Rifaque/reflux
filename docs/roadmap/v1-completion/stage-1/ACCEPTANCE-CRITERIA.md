# Acceptance criteria

(**Counted again 2026-12-17:** this page has 468 criteria. The programme has 473 in all, by ID: PLAY-17's 5 are written in the [feature inventory](FEATURE-INVENTORY.md) only, and UX-30's 8 here only. The "450" that follows was the count when this page was written.) The 450 criteria of the [feature inventory](FEATURE-INVENTORY.md), gathered so that Stage 2 can be judged and Stage 3 can test against them. They are added to the [seventeen criteria of 1.0](../../releases/V1.0.md#criteria), which stay as written, and replace none of them.

## Rules for every criterion

1. A criterion is met by evidence in [VERIFICATION.md](../../../verification/VERIFICATION.md) that names the build, the environment and the result. Emulator, VM and container results are called that and never stand for a physical device.
2. A feature is done only when, beside its own criteria:
   - it works on every platform its record names, with every input that platform has: touch, pointer, keyboard, controller, remote;
   - its empty, loading, error, away and locked states exist;
   - a screen reader names it and its changes, text at 200 % does not break it, and reduced motion is respected;
   - nothing of one profile is shown to another;
   - no secret, title or address reaches a log;
   - its tests run in CI, and the full `./gradlew check` passes;
   - its review sheet ([UX-22](FEATURE-INVENTORY.md#ux-22-principles-as-a-check-not-a-poster)) is complete, if it has an interface;
   - the product documents and the tracker say what was built.
3. A target that has not been measured is marked as proposed. It becomes a criterion when the developer accepts it.
4. A criterion that cannot be tested for want of hardware stays open as a recorded limit. It is neither met nor dropped.


## LIB: library

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[LIB-01](FEATURE-INVENTORY.md#lib-01-multi-library-membership)-1 | An item in two Jellyfin libraries appears in both library pages and once in Movies | All |
| AC-[LIB-01](FEATURE-INVENTORY.md#lib-01-multi-library-membership)-2 | A Beta 3 library migrates with every profile's watch state, favourites, collections and downloads unchanged | All |
| AC-[LIB-01](FEATURE-INVENTORY.md#lib-01-multi-library-membership)-3 | An item removed from one of its two libraries leaves that page only after the next read | All |
| AC-[LIB-02](FEATURE-INVENTORY.md#lib-02-server-libraries-in-the-main-navigation)-1 | From any page a pinned library opens in one action by touch, pointer, keyboard, controller and remote | All |
| AC-[LIB-02](FEATURE-INVENTORY.md#lib-02-server-libraries-in-the-main-navigation)-2 | An unpinned library is still reachable from Sources in at most two actions | All |
| AC-[LIB-03](FEATURE-INVENTORY.md#lib-03-sort-movies)-1 | Each offered sort orders a fixture with missing values exactly as specified, in both directions | All |
| AC-[LIB-03](FEATURE-INVENTORY.md#lib-03-sort-movies)-2 | A sort with no data in the library is not offered | All |
| AC-[LIB-03](FEATURE-INVENTORY.md#lib-03-sort-movies)-3 | Changing the order on the 11,000-file fixture runs no scan and no library reload, and its time is recorded | All |
| AC-[LIB-04](FEATURE-INVENTORY.md#lib-04-sort-shows)-1 | A show with a newly added episode comes first under "latest episode added" | All |
| AC-[LIB-04](FEATURE-INVENTORY.md#lib-04-sort-shows)-2 | Recently watched follows the last episode the active profile played, and another profile's order differs | All |
| AC-[LIB-05](FEATURE-INVENTORY.md#lib-05-filter-movies)-1 | Every offered option matches at least one film in the scope | All |
| AC-[LIB-05](FEATURE-INVENTORY.md#lib-05-filter-movies)-2 | A resolution filter states how many films have not been checked yet | All |
| AC-[LIB-05](FEATURE-INVENTORY.md#lib-05-filter-movies)-3 | A genre that only a server supplied is offered and matches | All |
| AC-[LIB-06](FEATURE-INVENTORY.md#lib-06-filter-shows)-1 | A show with all episodes watched moves from watched to in progress when an episode is added | All |
| AC-[LIB-06](FEATURE-INVENTORY.md#lib-06-filter-shows)-2 | "Has 4K" matches a show with one 4K episode and is worded so | All |
| AC-[LIB-07](FEATURE-INVENTORY.md#lib-07-combined-filters-clearing-and-persistence)-1 | Two genres and one decade return films in either genre from that decade only | All |
| AC-[LIB-07](FEATURE-INVENTORY.md#lib-07-combined-filters-clearing-and-persistence)-2 | "Clear all" restores the full count and focus stays on the page | All |
| AC-[LIB-07](FEATURE-INVENTORY.md#lib-07-combined-filters-clearing-and-persistence)-3 | The view survives a restart for its profile and is absent for another | All |
| AC-[LIB-07](FEATURE-INVENTORY.md#lib-07-combined-filters-clearing-and-persistence)-4 | A stored view with an unknown field still opens | All |
| AC-[LIB-08](FEATURE-INVENTORY.md#lib-08-browse-collections)-1 | All three kinds are listed, opened and walked with a remote | All |
| AC-[LIB-08](FEATURE-INVENTORY.md#lib-08-browse-collections)-2 | A library with no collections shows what a collection is and how to make one | All |
| AC-[LIB-09](FEATURE-INVENTORY.md#lib-09-manage-collections)-1 | Create, rename, add, remove, reorder and delete each work by touch, keyboard, controller and remote | All |
| AC-[LIB-09](FEATURE-INVENTORY.md#lib-09-manage-collections)-2 | Deleting a collection changes no file, no watch state and no other profile | All |
| AC-[LIB-10](FEATURE-INVENTORY.md#lib-10-smart-collections)-1 | A saved view gains a newly added matching film without being touched | All |
| AC-[LIB-10](FEATURE-INVENTORY.md#lib-10-smart-collections)-2 | A collection stored as query text by an earlier version still opens | All |
| AC-[LIB-11](FEATURE-INVENTORY.md#lib-11-truthful-library-facts)-1 | A film whose genre only Jellyfin supplies is found by genre in search | All |
| AC-[LIB-11](FEATURE-INVENTORY.md#lib-11-truthful-library-facts)-2 | A fully watched show carries the watched mark on its card and a started one its progress | All |
| AC-[LIB-11](FEATURE-INVENTORY.md#lib-11-truthful-library-facts)-3 | Two scans a day apart give different dates added; a server's item keeps the server's date | All |
| AC-[LIB-11](FEATURE-INVENTORY.md#lib-11-truthful-library-facts)-4 | An existing Beta 3 library with a Jellyfin source has the right order after the update without reading the server again | All |
| AC-[LIB-12](FEATURE-INVENTORY.md#lib-12-films-and-shows-in-untidy-folders)-1 | The labelled collection is in the tests, and every change of a rule shows its result before and after | All |
| AC-[LIB-12](FEATURE-INVENTORY.md#lib-12-films-and-shows-in-untidy-folders)-2 | The number of skipped files on a source's page equals the last scan's count and is absent when it is zero | All |
| AC-[LIB-12](FEATURE-INVENTORY.md#lib-12-films-and-shows-in-untidy-folders)-3 | A file that cannot be classified is still listed, playable, and offered to Identify | All |
| AC-[LIB-12](FEATURE-INVENTORY.md#lib-12-films-and-shows-in-untidy-folders)-4 | A Jellyfin home-video library opens as a mixed page | All |

## SRC: sources

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[SRC-01](FEATURE-INVENTORY.md#src-01-pin-sources-and-libraries-to-the-sidebar)-1 | Pin, reorder and unpin by touch, pointer, keyboard, controller and remote | All; placement differs on phones |
| AC-[SRC-01](FEATURE-INVENTORY.md#src-01-pin-sources-and-libraries-to-the-sidebar)-2 | Pins survive a restart, are absent for another profile, and go when their source is removed | All; placement differs on phones |
| AC-[SRC-01](FEATURE-INVENTORY.md#src-01-pin-sources-and-libraries-to-the-sidebar)-3 | The shortest supported television and phone layouts show every pin or scroll to it | All; placement differs on phones |
| AC-[SRC-01](FEATURE-INVENTORY.md#src-01-pin-sources-and-libraries-to-the-sidebar)-4 | From the list of a source's libraries one action pins a library, and the sidebar shows it at once | All; placement differs on phones |
| AC-[SRC-01](FEATURE-INVENTORY.md#src-01-pin-sources-and-libraries-to-the-sidebar)-5 | A Jellyfin server's Movies, Shows and Anime libraries are three pins, each opening only its own works | All; placement differs on phones |
| AC-[SRC-01](FEATURE-INVENTORY.md#src-01-pin-sources-and-libraries-to-the-sidebar)-6 | A pin of a kind this version does not know is ignored and kept | All; placement differs on phones |
| AC-[SRC-02](FEATURE-INVENTORY.md#src-02-pinned-page-for-films-only)-1 | The page offers the same sort and filter as Movies over its own films only | All |
| AC-[SRC-02](FEATURE-INVENTORY.md#src-02-pinned-page-for-films-only)-2 | A search in the page returns nothing from outside it | All |
| AC-[SRC-02](FEATURE-INVENTORY.md#src-02-pinned-page-for-films-only)-3 | Each of the six states renders its own text and action | All |
| AC-[SRC-03](FEATURE-INVENTORY.md#src-03-pinned-page-for-shows-only)-1 | The page offers the same sort and filter as Shows over its own shows only | All |
| AC-[SRC-03](FEATURE-INVENTORY.md#src-03-pinned-page-for-shows-only)-2 | A show present in two sources lists this source's episodes and names the rest | All |
| AC-[SRC-04](FEATURE-INVENTORY.md#src-04-pinned-page-with-films-and-shows)-1 | A film and a show with the same title can be told apart by sight and by screen reader | All |
| AC-[SRC-04](FEATURE-INVENTORY.md#src-04-pinned-page-with-films-and-shows)-2 | Choosing Films leaves no show and offers the film sorts | All |
| AC-[SRC-04](FEATURE-INVENTORY.md#src-04-pinned-page-with-films-and-shows)-3 | No work appears twice | All |
| AC-[SRC-04](FEATURE-INVENTORY.md#src-04-pinned-page-with-films-and-shows)-4 | A library declared as films that holds one show offers that show | All |
| AC-[SRC-05](FEATURE-INVENTORY.md#src-05-emby)-1 | Emby's terms and the endpoints used are confirmed and recorded before code is written | All |
| AC-[SRC-05](FEATURE-INVENTORY.md#src-05-emby)-2 | The adapter passes the source contract's tests and a live check against a real server, recorded with its environment | All |
| AC-[SRC-05](FEATURE-INVENTORY.md#src-05-emby)-3 | Two profiles with two accounts on one server never see each other's state | All |
| AC-[SRC-06](FEATURE-INVENTORY.md#src-06-dlna)-1 | A test server is found and browsed on Windows, Linux and Android, with paging | All |
| AC-[SRC-06](FEATURE-INVENTORY.md#src-06-dlna)-2 | A hostile description (external entity, nested expansion) is refused without memory growth | All |
| AC-[SRC-06](FEATURE-INVENTORY.md#src-06-dlna)-3 | With discovery denied, the address can be entered by hand | All |
| AC-[SRC-07](FEATURE-INVENTORY.md#src-07-plex-home-managed-users)-1 | A user with and one without a PIN can each be chosen; a wrong PIN stores nothing and says so | All |
| AC-[SRC-07](FEATURE-INVENTORY.md#src-07-plex-home-managed-users)-2 | Two managed users on one server keep separate watch state | All |
| AC-[SRC-08](FEATURE-INVENTORY.md#src-08-open-with-reflux)-1 | A file opens from the file manager on each platform, with Reflux closed and already running | Windows, Linux, Android phone and tablet |
| AC-[SRC-08](FEATURE-INVENTORY.md#src-08-open-with-reflux)-2 | The library's tables are identical before and after | Windows, Linux, Android phone and tablet |
| AC-[SRC-08](FEATURE-INVENTORY.md#src-08-open-with-reflux)-3 | A table of hostile strings is refused | Windows, Linux, Android phone and tablet |
| AC-[SRC-09](FEATURE-INVENTORY.md#src-09-casting-reassessment)-1 | The developer's decision is recorded with the evidence | Android, if built |
| AC-[SRC-10](FEATURE-INVENTORY.md#src-10-access-to-the-local-network-on-android-17)-1 | At target 37 on an Android 17 emulator, adding a server asks, works when granted and explains itself when denied | Android; Fire OS when it adopts it (not established) |
| AC-[SRC-10](FEATURE-INVENTORY.md#src-10-access-to-the-local-network-on-android-17)-2 | A Beta 3 installation with servers is asked once after the upgrade and loses no connection | Android; Fire OS when it adopts it (not established) |
| AC-[SRC-11](FEATURE-INVENTORY.md#src-11-folders-as-pages-and-pins)-1 | The folder "A/B" shows what is in "A/B" and below, and nothing from "A/Bc" | All |
| AC-[SRC-11](FEATURE-INVENTORY.md#src-11-folders-as-pages-and-pins)-2 | A pinned folder survives a restart; when the folder is gone its page says so and offers Unpin | All |
| AC-[SRC-11](FEATURE-INVENTORY.md#src-11-folders-as-pages-and-pins)-3 | A folder of season directories opens as shows, a folder of films as films, a mixed one as both | All |
| AC-[SRC-12](FEATURE-INVENTORY.md#src-12-source-library-folder-and-collection-told-apart)-1 | Two pinned libraries called "Movies" from two servers can be told apart by sight and by screen reader | All |
| AC-[SRC-12](FEATURE-INVENTORY.md#src-12-source-library-folder-and-collection-told-apart)-2 | A library that its server no longer has says so and never shows the whole source in its place | All |
| AC-[SRC-12](FEATURE-INVENTORY.md#src-12-source-library-folder-and-collection-told-apart)-3 | The help page and the interface use the four words in the same sense | All |

## HOME: Home and discovery

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[HOME-01](FEATURE-INVENTORY.md#home-01-discovery-rows)-1 | The same library, viewer and day give the same rows; the next day may differ | All |
| AC-[HOME-01](FEATURE-INVENTORY.md#home-01-discovery-rows)-2 | No two rows begin with the same four works | All |
| AC-[HOME-01](FEATURE-INVENTORY.md#home-01-discovery-rows)-3 | A library without genres shows none of the genre rows and no gap | All |
| AC-[HOME-01](FEATURE-INVENTORY.md#home-01-discovery-rows)-4 | Leaving Home and returning, and restarting on the same day, never reorder a row without a change in the library | All |
| AC-[HOME-01](FEATURE-INVENTORY.md#home-01-discovery-rows)-5 | A work stands in at most two rows of one Home; a show in Latest, which stands for its new episodes, does not count towards its two (B-210, D-82) | All |
| AC-[HOME-02](FEATURE-INVENTORY.md#home-02-recently-added-that-means-something)-1 | A fresh library shows no Recently Added; a file added the next day brings it back with that file first | All |
| AC-[HOME-02](FEATURE-INVENTORY.md#home-02-recently-added-that-means-something)-2 | A work without artwork or year is shown without breaking the row | All |
| AC-[HOME-02](FEATURE-INVENTORY.md#home-02-recently-added-that-means-something)-3 | Works added to a Jellyfin library in a known order appear in that order after the server is added to Reflux | All |
| AC-[HOME-02](FEATURE-INVENTORY.md#home-02-recently-added-that-means-something)-4 | A work without a usable date never stands before one that has one | All |
| AC-[HOME-02](FEATURE-INVENTORY.md#home-02-recently-added-that-means-something)-5 | A work is in Recently Added only within seven days of its date added (D-23), and is gone from the row after them (Developer requirement 2026-12-15) | All |
| AC-[HOME-02](FEATURE-INVENTORY.md#home-02-recently-added-that-means-something)-6 | A release or premiere date never makes a work eligible for Recently Added, and neither does a missing or future date (Developer requirement 2026-12-15) | All |
| AC-[HOME-03](FEATURE-INVENTORY.md#home-03-customisable-home-sections)-1 | A collection can be added to Home, moved first and removed | All |
| AC-[HOME-03](FEATURE-INVENTORY.md#home-03-customisable-home-sections)-2 | A layout saved by an earlier version keeps its order when new rows appear | All |
| AC-[HOME-03](FEATURE-INVENTORY.md#home-03-customisable-home-sections)-3 | A viewer who changes nothing sees the default Home | All |
| AC-[HOME-03](FEATURE-INVENTORY.md#home-03-customisable-home-sections)-4 | Rows can be reordered, and each shown or hidden, by remote or controller, keyboard, pointer and touch on every form factor, kept for each profile across restarts and upgrades | All |
| AC-[HOME-03](FEATURE-INVENTORY.md#home-03-customisable-home-sections)-5 | Restore recommended order and restore recommended visibility are separate and each leaves the other's state | All |
| AC-[HOME-03](FEATURE-INVENTORY.md#home-03-customisable-home-sections)-6 | A hidden row never appears; a shown row with too little still does not; hiding deletes nothing | All |
| AC-[HOME-04](FEATURE-INVENTORY.md#home-04-a-home-layout-for-each-profile)-1 | Two profiles with different layouts switch back and forth without either changing | All |
| AC-[HOME-05](FEATURE-INVENTORY.md#home-05-rows-that-explain-themselves)-1 | Every row of every kind has a reason in words that a test can check against its rule | All |
| AC-[HOME-06](FEATURE-INVENTORY.md#home-06-hero-selection-movement-and-size)-1 | Two starts on the same day show the same suggestions in the same order for a profile | All |
| AC-[HOME-06](FEATURE-INVENTORY.md#home-06-hero-selection-movement-and-size)-2 | A swipe, a key and a remote press each change the suggestion and restart the wait | All |
| AC-[HOME-06](FEATURE-INVENTORY.md#home-06-hero-selection-movement-and-size)-3 | On each form factor the first row below the hero is partly visible without scrolling | All |
| AC-[HOME-06](FEATURE-INVENTORY.md#home-06-hero-selection-movement-and-size)-4 | With reduced motion nothing advances by itself and the change is a cut or a plain fade | All |
| AC-[HOME-06](FEATURE-INVENTORY.md#home-06-hero-selection-movement-and-size)-5 | On a phone and a tablet a swipe left shows the next suggestion and a swipe right the one before; marks, picture and words always name the same work; a swipe that begins on a button does not press it; a mostly vertical drag scrolls the page | Phone, tablet |
| AC-[HOME-06](FEATURE-INVENTORY.md#home-06-hero-selection-movement-and-size)-6 | While at least one work with a backdrop can be played now, no work that is away is in the hero. When none can, the hero shows works that are away, says so in words, and offers a way to Sources | All |
| AC-[HOME-06](FEATURE-INVENTORY.md#home-06-hero-selection-movement-and-size)-7 | When a source goes away or comes back, the hero follows without a restart, and the work on show stays if it still qualifies | All |
| AC-[HOME-06](FEATURE-INVENTORY.md#home-06-hero-selection-movement-and-size)-8 | Every suggestion carries a reason that its rule makes true | All |
| AC-[HOME-06](FEATURE-INVENTORY.md#home-06-hero-selection-movement-and-size)-9 | A Continue suggestion in the hero has a place to resume, and a finished work that was not resumed is never offered as Continue (Developer requirement 2026-12-15) | All |
| AC-[HOME-06](FEATURE-INVENTORY.md#home-06-hero-selection-movement-and-size)-10 | While the hero has focus, a finger on it or the pointer over it, it does not change by itself (Developer requirement 2026-12-15) | All |
| AC-[HOME-07](FEATURE-INVENTORY.md#home-07-home-stays-where-it-was)-1 | The first frame after returning to Home shows its content, with neither logo nor blank page | All |
| AC-[HOME-07](FEATURE-INVENTORY.md#home-07-home-stays-where-it-was)-2 | Place and focused work are those that were left | All |
| AC-[HOME-07](FEATURE-INVENTORY.md#home-07-home-stays-where-it-was)-3 | A new Continue Watching work appears in its place, and the other rows do not redraw their pictures | All |
| AC-[HOME-07](FEATURE-INVENTORY.md#home-07-home-stays-where-it-was)-4 | A removed work leaves and no work is there twice after a hundred random changes | All |
| AC-[HOME-07](FEATURE-INVENTORY.md#home-07-home-stays-where-it-was)-5 | A thousand commits of a scan cause at most one read at a time, and the last state is shown | All |
| AC-[HOME-07](FEATURE-INVENTORY.md#home-07-home-stays-where-it-was)-6 | After a change of profile no frame shows anything of the former one | All |
| AC-[HOME-08](FEATURE-INVENTORY.md#home-08-home-for-each-form-factor)-1 | A reviewed render exists for phone, tablet (both directions), desktop at three widths, and television | All |
| AC-[HOME-08](FEATURE-INVENTORY.md#home-08-home-for-each-form-factor)-2 | On a television one press down moves one row and focus is never outside the safe area | All |
| AC-[HOME-09](FEATURE-INVENTORY.md#home-09-latest-what-was-released-most-recently)-1 | Films by their release date and episodes by their own air date share one row, newest first, of at most twenty | All |
| AC-[HOME-09](FEATURE-INVENTORY.md#home-09-latest-what-was-released-most-recently)-2 | An episode released this week of a show first shown years ago is in the row; a show's premiere date is never used as an episode's date | All |
| AC-[HOME-09](FEATURE-INVENTORY.md#home-09-latest-what-was-released-most-recently)-3 | A work or episode without a usable date is left out, and one dated in the future waits until that date | All |
| AC-[HOME-09](FEATURE-INVENTORY.md#home-09-latest-what-was-released-most-recently)-4 | No work or episode appears twice, and each episode's card names its show, season and number | All |
| AC-[HOME-09](FEATURE-INVENTORY.md#home-09-latest-what-was-released-most-recently)-5 | Being in the row does not depend on when the work was added, and only the active profile's visible sources count | All |
| AC-[HOME-10](FEATURE-INVENTORY.md#home-10-recommendations-made-on-the-device)-1 | Nothing of a profile's viewing leaves the device: a test of every network call made while Home and the ranking are computed finds none that carries it | All |
| AC-[HOME-10](FEATURE-INVENTORY.md#home-10-recommendations-made-on-the-device)-2 | A work the profile has finished is not offered in a discovery row or as a discovery suggestion in the hero | All |
| AC-[HOME-10](FEATURE-INVENTORY.md#home-10-recommendations-made-on-the-device)-3 | A profile with no viewing sees discovery rows from the library alone, none with a personal reason | All |
| AC-[HOME-10](FEATURE-INVENTORY.md#home-10-recommendations-made-on-the-device)-4 | A single viewing in a genre does not move that genre's row above rows backed by more of the profile's viewing | All |
| AC-[HOME-10](FEATURE-INVENTORY.md#home-10-recommendations-made-on-the-device)-5 | No two discovery rows share more than half of their first eight works | All |
| AC-[HOME-10](FEATURE-INVENTORY.md#home-10-recommendations-made-on-the-device)-6 | Continue Watching, Recently Added and Latest are shown whenever they have content, whatever the ranking says | All |
| AC-[HOME-10](FEATURE-INVENTORY.md#home-10-recommendations-made-on-the-device)-7 | Ready to Watch either states a rule as its reason that the row makes true, or is replaced by a row that does | All |
| AC-[HOME-11](FEATURE-INVENTORY.md#home-11-home-at-once-refreshed-behind)-1 | After a cold start with a kept Home, the first frame with Home's content comes no later than 1.5 s after the application's first frame on the physical phone, tablet and Fire TV, with a library of at least the phone's size | All |
| AC-[HOME-11](FEATURE-INVENTORY.md#home-11-home-at-once-refreshed-behind)-2 | Returning to Home from Search, Movies, Shows and Settings shows Home in its first frame, with place, focus and the hero's work kept, on the three devices | All |
| AC-[HOME-11](FEATURE-INVENTORY.md#home-11-home-at-once-refreshed-behind)-3 | A read that finishes while the viewer scrolls or has focus on a work moves neither the place nor the focus, and does not change the hero's work on show | All |
| AC-[HOME-11](FEATURE-INVENTORY.md#home-11-home-at-once-refreshed-behind)-4 | After a change of profile, a removal or hiding of a source, or a new library format, no frame shows what was kept before it | All |
| AC-[HOME-11](FEATURE-INVENTORY.md#home-11-home-at-once-refreshed-behind)-5 | A work that became away or was watched elsewhere is shown so within one read after the start | All |
| AC-[HOME-11](FEATURE-INVENTORY.md#home-11-home-at-once-refreshed-behind)-6 | A guest's Home is never kept on the device | All |
| AC-[HOME-12](FEATURE-INVENTORY.md#home-12-a-curated-home)-1 | Home's rows come in the recommended order on phone, tablet, desktop and television, with Recently Watched last; the order is an explicit list | All |
| AC-[HOME-12](FEATURE-INVENTORY.md#home-12-a-curated-home)-2 | Ready to Watch is named Highly Rated Unwatched everywhere it is named, and its key is unchanged | All |
| AC-[HOME-12](FEATURE-INVENTORY.md#home-12-a-curated-home)-3 | Hidden Gems holds only unwatched, never played works rated 8.0 or higher that have been in the library more than 30 days, in a daily order biased to the higher rated, and is not shown below its minimum | All |
| AC-[HOME-12](FEATURE-INVENTORY.md#home-12-a-curated-home)-4 | No Home row heading has a line of explanation beneath it; the reason stays in the data and is read with the heading | All |
| AC-[HOME-12](FEATURE-INVENTORY.md#home-12-a-curated-home)-5 | No more recommendation rows are shown at once than the decision sets | All |
| AC-[HOME-12](FEATURE-INVENTORY.md#home-12-a-curated-home)-6 | A profile whose stored layout is exactly the previous default has the new default; a changed order or hidden row is kept; the move runs once and a second run changes nothing | All |
| AC-[HOME-12](FEATURE-INVENTORY.md#home-12-a-curated-home)-7 | Latest shows each show once; New Episodes shows each new episode as its own landscape card with the episode's still, naming the show and the episode; one show with three new episodes is one Latest entry and three cards | All |

## SEARCH: search

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[SEARCH-01](FEATURE-INVENTORY.md#search-01-search-ready-at-once)-1 | The cause is named with a measurement on the phone, or recorded as not reproduced with the conditions tried | All; first measured on the phone |
| AC-[SEARCH-01](FEATURE-INVENTORY.md#search-01-search-ready-at-once)-2 | Opening Search shows recent searches and known suggestions without waiting for a source, also during a scan | All; first measured on the phone |
| AC-[SEARCH-01](FEATURE-INVENTORY.md#search-01-search-ready-at-once)-3 | Every suggestion's count equals the result of choosing it | All; first measured on the phone |
| AC-[SEARCH-01](FEATURE-INVENTORY.md#search-01-search-ready-at-once)-4 | One complete scan renews the idle page no more often than the fixed interval | All; first measured on the phone |
| AC-[SEARCH-02](FEATURE-INVENTORY.md#search-02-suggestions-worth-choosing)-1 | No suggestion leads to an empty result | All |
| AC-[SEARCH-02](FEATURE-INVENTORY.md#search-02-suggestions-worth-choosing)-2 | The phone shows recent searches, suggestions and the first genres on one screen without sideways overflow | All |
| AC-[SEARCH-02](FEATURE-INVENTORY.md#search-02-suggestions-worth-choosing)-3 | A new profile with no viewing sees genres and no invented personal suggestion | All |
| AC-[SEARCH-02](FEATURE-INVENTORY.md#search-02-suggestions-worth-choosing)-4 | The same day gives the same suggestions | All |
| AC-[SEARCH-03](FEATURE-INVENTORY.md#search-03-the-search-field-stays-in-reach)-1 | After scrolling past forty results the field is visible and takes text | Phone, tablet, desktop |
| AC-[SEARCH-03](FEATURE-INVENTORY.md#search-03-the-search-field-stays-in-reach)-2 | The first result is never hidden behind the field or the keyboard | Phone, tablet, desktop |
| AC-[SEARCH-03](FEATURE-INVENTORY.md#search-03-the-search-field-stays-in-reach)-3 | Down from the field reaches the first result by keyboard and controller | Phone, tablet, desktop |
| AC-[SEARCH-04](FEATURE-INVENTORY.md#search-04-search-that-forgives)-1 | A fixed list of at least fifty queries has its expected first results, and the list runs in CI | All |
| AC-[SEARCH-04](FEATURE-INVENTORY.md#search-04-search-that-forgives)-2 | A title with one wrong letter is found, and never above an exact match | All |
| AC-[SEARCH-04](FEATURE-INVENTORY.md#search-04-search-that-forgives)-3 | A show is found by its English and its original title once its metadata is there | All |
| AC-[SEARCH-04](FEATURE-INVENTORY.md#search-04-search-that-forgives)-4 | A work on three sources is one result | All |
| AC-[SEARCH-05](FEATURE-INVENTORY.md#search-05-beyond-ones-own-library)-1 | With the choice off, a test sees no request from typing or opening Search | All |
| AC-[SEARCH-05](FEATURE-INVENTORY.md#search-05-beyond-ones-own-library)-2 | No work outside the library offers Play, Download or Continue | All |
| AC-[SEARCH-05](FEATURE-INVENTORY.md#search-05-beyond-ones-own-library)-3 | Losing the network leaves the library's results untouched and says that outside results are missing | All |
| AC-[SEARCH-05](FEATURE-INVENTORY.md#search-05-beyond-ones-own-library)-4 | The provider's terms are read and recorded before any code | All |
| AC-[SEARCH-06](FEATURE-INVENTORY.md#search-06-search-on-a-phone)-1 | With the keyboard open on a 360 dp wide phone at least three results are visible, with the mini-player open as well | Phone |
| AC-[SEARCH-06](FEATURE-INVENTORY.md#search-06-search-on-a-phone)-2 | Back takes the three steps in order | Phone |
| AC-[SEARCH-06](FEATURE-INVENTORY.md#search-06-search-on-a-phone)-3 | B-169 does not happen on the physical phone | Phone |
| AC-[SEARCH-07](FEATURE-INVENTORY.md#search-07-episodes-found-by-their-titles)-1 | A query matching an episode's title lists that episode with its own title first, then its show, season and number, and a picture | All |
| AC-[SEARCH-07](FEATURE-INVENTORY.md#search-07-episodes-found-by-their-titles)-2 | Choosing an episode of season 2 opens the show at season 2 with that episode in focus, by touch, pointer, keyboard and remote | All |
| AC-[SEARCH-07](FEATURE-INVENTORY.md#search-07-episodes-found-by-their-titles)-3 | Back from there returns to the results with the query and the place kept | All |
| AC-[SEARCH-07](FEATURE-INVENTORY.md#search-07-episodes-found-by-their-titles)-4 | A kept page or link naming a season that no longer exists opens the show at its usual place | All |
| AC-[SEARCH-07](FEATURE-INVENTORY.md#search-07-episodes-found-by-their-titles)-5 | An episode's picture is its own still where the source or the metadata already kept has one; the show's picture is used only where none exists, and drawn as the show's. Two episodes of one show that have stills are told apart at a glance | All |
| AC-[SEARCH-07](FEATURE-INVENTORY.md#search-07-episodes-found-by-their-titles)-6 | Stills of 16:9 and 4:3 are shown whole or cropped only at the edges, never stretched; a card keeps its size when its picture arrives, and its words come before its picture | All |
| AC-[SEARCH-07](FEATURE-INVENTORY.md#search-07-episodes-found-by-their-titles)-7 | An episode without a title of its own is named by its number ("Episode 4"), never given an invented title | All |
| AC-[SEARCH-07](FEATURE-INVENTORY.md#search-07-episodes-found-by-their-titles)-8 | (Run 3) Where neither the source nor the kept metadata has a still, one is found by the episode's identifiers (the show's provider ID, season and number, or the episode's own ID), never by its title, from a provider Reflux already uses; cached, a missing one not asked again on every search, and search not waiting for it. No new provider or credential without its review | All |
| AC-[SEARCH-07](FEATURE-INVENTORY.md#search-07-episodes-found-by-their-titles)-9 | (Batch 2.4, D-82; first placed in "Run 4") The results are laid out for each kind of screen and reviewed at the six sizes, with films, shows and episodes told apart | All |

## DETAIL: details pages

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[DETAIL-01](FEATURE-INVENTORY.md#detail-01-details-page-order-and-actions)-1 | On every form factor the main action is visible without scrolling and has focus on arrival | All |
| AC-[DETAIL-01](FEATURE-INVENTORY.md#detail-01-details-page-order-and-actions)-2 | A work that cannot be played says why where Play would be | All |
| AC-[DETAIL-01](FEATURE-INVENTORY.md#detail-01-details-page-order-and-actions)-3 | Marking a show as watched names the number of episodes, and undo restores each one's former state | All |
| AC-[DETAIL-01](FEATURE-INVENTORY.md#detail-01-details-page-order-and-actions)-4 | Back returns to the same card in the same place | All |
| AC-[DETAIL-02](FEATURE-INVENTORY.md#detail-02-more-like-this)-1 | The same work and library give the same row in the same order | All |
| AC-[DETAIL-02](FEATURE-INVENTORY.md#detail-02-more-like-this)-2 | Every card's reason is true for the fixture | All |
| AC-[DETAIL-02](FEATURE-INVENTORY.md#detail-02-more-like-this)-3 | Nothing in the row lacks a playable version | All |
| AC-[DETAIL-03](FEATURE-INVENTORY.md#detail-03-faces-that-fit)-1 | A picture of two to three is shown uncut; a square and a wide one keep the middle of the upper half | All |
| AC-[DETAIL-03](FEATURE-INVENTORY.md#detail-03-faces-that-fit)-2 | A missing or broken picture shows initials, never an empty frame | All |
| AC-[DETAIL-04](FEATURE-INVENTORY.md#detail-04-episodes-on-a-phone)-1 | At 360 dp the text has at least 160 dp, and no word is cut at normal size | Phone |
| AC-[DETAIL-04](FEATURE-INVENTORY.md#detail-04-episodes-on-a-phone)-2 | At 200 % text the row grows and nothing overlaps | Phone |
| AC-[DETAIL-04](FEATURE-INVENTORY.md#detail-04-episodes-on-a-phone)-3 | Download state can be read and changed without leaving the list | Phone |
| AC-[DETAIL-04](FEATURE-INVENTORY.md#detail-04-episodes-on-a-phone)-4 | An open description stays open after a rotation | Phone |
| AC-[DETAIL-05](FEATURE-INVENTORY.md#detail-05-changing-the-season)-1 | From any season any other can be reached in at most two actions on a phone, also with twenty seasons | All |
| AC-[DETAIL-05](FEATURE-INVENTORY.md#detail-05-changing-the-season)-2 | Going to another season and back returns to the same episode | All |
| AC-[DETAIL-05](FEATURE-INVENTORY.md#detail-05-changing-the-season)-3 | On a television the chosen season is always fully visible, and down leads to its first unseen episode | All |
| AC-[DETAIL-05](FEATURE-INVENTORY.md#detail-05-changing-the-season)-4 | A link to a season that no longer exists opens the show at its usual place | All |
| AC-[DETAIL-05](FEATURE-INVENTORY.md#detail-05-changing-the-season)-5 | The page opens at the season of the episode the active profile played last, also when earlier seasons are not marked watched; without any history at the first regular season; a season given in navigation always wins (Developer requirement 2026-12-15) | All |
| AC-[DETAIL-06](FEATURE-INVENTORY.md#detail-06-seasons-and-episodes-presented)-1 | On every size the chosen season is shown as chosen and each episode shows its number, title, length and watched or progress state | All |
| AC-[DETAIL-06](FEATURE-INVENTORY.md#detail-06-seasons-and-episodes-presented)-2 | At 1280 dp and wider the room beside the episodes holds information on the show or season, and the first episodes stay in view without scrolling | All |
| AC-[DETAIL-06](FEATURE-INVENTORY.md#detail-06-seasons-and-episodes-presented)-3 | Below that width the information moves below the episodes or is left out, without sideways overflow | All |
| AC-[DETAIL-06](FEATURE-INVENTORY.md#detail-06-seasons-and-episodes-presented)-4 | A remote never lands in the side panel unless it holds something to act on | All |
| AC-[DETAIL-06](FEATURE-INVENTORY.md#detail-06-seasons-and-episodes-presented)-5 | Reviewed renders at the six sizes with twenty seasons, long titles and 200 % text | All |

## PLAY: playback

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[PLAY-01](FEATURE-INVENTORY.md#play-01-audio-passthrough-on-windows-and-linux)-1 | On a named receiver each supported format lights its indicator, recorded with the device | Windows, Linux |
| AC-[PLAY-01](FEATURE-INVENTORY.md#play-01-audio-passthrough-on-windows-and-linux)-2 | A refusing output plays the file decoded within 3 s and says so | Windows, Linux |
| AC-[PLAY-01](FEATURE-INVENTORY.md#play-01-audio-passthrough-on-windows-and-linux)-3 | No capability says passthrough before a playback has shown it | Windows, Linux |
| AC-[PLAY-02](FEATURE-INVENTORY.md#play-02-audio-passthrough-on-android-and-televisions)-1 | On the Fire TV Stick and a named receiver, E-AC-3 and AC-3 arrive undecoded and the playback details say so | Android TV, Google TV, Fire TV; phones and tablets over HDMI or USB |
| AC-[PLAY-02](FEATURE-INVENTORY.md#play-02-audio-passthrough-on-android-and-televisions)-2 | Choosing another speed during passthrough still changes the speed | Android TV, Google TV, Fire TV; phones and tablets over HDMI or USB |
| AC-[PLAY-03](FEATURE-INVENTORY.md#play-03-hdr-output-on-the-desktop)-1 | On a named HDR display the engine's reported output is PQ and BT.2020 with Windows HDR on and SDR with it off | Windows; Linux not feasible with the present window and renderer |
| AC-[PLAY-03](FEATURE-INVENTORY.md#play-03-hdr-output-on-the-desktop)-2 | An SDR test card looks the same with the feature on and off | Windows; Linux not feasible with the present window and renderer |
| AC-[PLAY-03](FEATURE-INVENTORY.md#play-03-hdr-output-on-the-desktop)-3 | On Linux the playback details say the picture is converted to SDR | Windows; Linux not feasible with the present window and renderer |
| AC-[PLAY-04](FEATURE-INVENTORY.md#play-04-background-audio-on-android)-1 | With it on, Home and then ten minutes of dark screen play without a gap over a second on both Android devices | Android phone and tablet; not televisions |
| AC-[PLAY-04](FEATURE-INVENTORY.md#play-04-background-audio-on-android)-2 | With it off, leaving pauses as today | Android phone and tablet; not televisions |
| AC-[PLAY-04](FEATURE-INVENTORY.md#play-04-background-audio-on-android)-3 | Fire TV and Google TV keep no decoder and play nothing in the background | Android phone and tablet; not televisions |
| AC-[PLAY-05](FEATURE-INVENTORY.md#play-05-desktop-media-keys)-1 | With another application in front, each media key acts once | Windows, Linux |
| AC-[PLAY-05](FEATURE-INVENTORY.md#play-05-desktop-media-keys)-2 | With nothing playing, the keys are left to the system | Windows, Linux |
| AC-[PLAY-06](FEATURE-INVENTORY.md#play-06-system-media-controls)-1 | Title, artwork, play, pause, next and previous work in Windows' media panel and in GNOME's and Plasma's | Windows, Linux, Android |
| AC-[PLAY-06](FEATURE-INVENTORY.md#play-06-system-media-controls)-2 | Closing Reflux removes its entry; a session without D-Bus plays as before | Windows, Linux, Android |
| AC-[PLAY-07](FEATURE-INVENTORY.md#play-07-multi-part-films)-1 | A two-part fixture shows one version whose length is the sum, and a seek across the boundary lands within a second | All |
| AC-[PLAY-07](FEATURE-INVENTORY.md#play-07-multi-part-films)-2 | Resume in the second part returns there | All |
| AC-[PLAY-07](FEATURE-INVENTORY.md#play-07-multi-part-films)-3 | "Dune" and "Dune: Part Two" stay two films | All |
| AC-[PLAY-08](FEATURE-INVENTORY.md#play-08-disc-structures)-1 | An unprotected BDMV and a VIDEO_TS folder each play their main title with chapters and tracks on Windows and Linux | Windows and Linux, local folders; not Android |
| AC-[PLAY-08](FEATURE-INVENTORY.md#play-08-disc-structures)-2 | The same folder on a share, and on Android, gives its reason | Windows and Linux, local folders; not Android |
| AC-[PLAY-09](FEATURE-INVENTORY.md#play-09-picture-controls)-1 | With every control at zero the picture is identical to one without them | All, with colour controls on the desktop first |
| AC-[PLAY-09](FEATURE-INVENTORY.md#play-09-picture-controls)-2 | An interlaced fixture shows no combing with deinterlacing on | All, with colour controls on the desktop first |
| AC-[PLAY-09](FEATURE-INVENTORY.md#play-09-picture-controls)-3 | Reset returns everything in one action | All, with colour controls on the desktop first |
| AC-[PLAY-10](FEATURE-INVENTORY.md#play-10-chapter-navigation)-1 | On a three-chapter fixture each step lands within 100 ms on the desktop and 500 ms on Android | All |
| AC-[PLAY-11](FEATURE-INVENTORY.md#play-11-audio-track-selection)-1 | A profile that prefers Japanese starts a dual-audio episode in Japanese; another starts it in English | All |
| AC-[PLAY-11](FEATURE-INVENTORY.md#play-11-audio-track-selection)-2 | A choice made in one episode holds in the next | All |
| AC-[PLAY-12](FEATURE-INVENTORY.md#play-12-video-track-selection)-1 | A two-track fixture offers the list and switches on both engines; an ordinary file shows no list | All |
| AC-[PLAY-13](FEATURE-INVENTORY.md#play-13-playback-speed)-1 | At each speed a fixture's duration is right within 1 % and a 440 Hz tone keeps its pitch within 1 % | All |
| AC-[PLAY-14](FEATURE-INVENTORY.md#play-14-truthful-capability-reporting)-1 | No capability is true or false without an observation or a named engine fact, held by a test | All |
| AC-[PLAY-14](FEATURE-INVENTORY.md#play-14-truthful-capability-reporting)-2 | After a playback the details name the output that was used | All |
| AC-[PLAY-15](FEATURE-INVENTORY.md#play-15-seek-bar-space-and-control-density)-1 | After every player feature of this programme the layout test still passes at all six sizes and the largest text | All |
| AC-[PLAY-16](FEATURE-INVENTORY.md#play-16-volume-and-fullscreen-that-do-only-what-they-are-asked)-1 | A volume change by keyboard, D-pad or stick while the controls are hidden shows only the volume indicator; the controls stay hidden and focus does not move | All |
| AC-[PLAY-16](FEATURE-INVENTORY.md#play-16-volume-and-fullscreen-that-do-only-what-they-are-asked)-2 | Repeated changes update one indicator (bottom right of the player, clear of the subtitles and the offer to skip, with no background), which leaves after a short rest and at once when the controls appear; while the controls are shown, a change updates their volume and adds no second indicator | All |
| AC-[PLAY-16](FEATURE-INVENTORY.md#play-16-volume-and-fullscreen-that-do-only-what-they-are-asked)-3 | In fullscreen, F and Escape each return to the window with the same session and position, and neither opens the mini-player | All |
| AC-[PLAY-16](FEATURE-INVENTORY.md#play-16-volume-and-fullscreen-that-do-only-what-they-are-asked)-4 | The mini-player opens only by its own command, and returning from it restores the presentation it was opened from | All |
| AC-[PLAY-16](FEATURE-INVENTORY.md#play-16-volume-and-fullscreen-that-do-only-what-they-are-asked)-5 | The volume control has a place in the bar at the six sizes and the largest text, and AC-PLAY-15-1 still passes | All |
| AC-[PLAY-16](FEATURE-INVENTORY.md#play-16-volume-and-fullscreen-that-do-only-what-they-are-asked)-6 | Checked with the Fire TV's remote and a desktop keyboard, recorded as physical | All |

## SUB: subtitles

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[SUB-01](FEATURE-INVENTORY.md#sub-01-subtitle-background)-1 | On a phone, a tablet and the Fire TV the chosen background is seen in a capture of a text subtitle | All |
| AC-[SUB-02](FEATURE-INVENTORY.md#sub-02-subtitle-size)-1 | A text, an ASS and a PGS fixture each grow by the chosen factor on both engines | All |
| AC-[SUB-03](FEATURE-INVENTORY.md#sub-03-subtitle-position-delay-and-kinds)-1 | Each step moves the next cue by 0.1 s on both engines, earlier and later | All |
| AC-[SUB-03](FEATURE-INVENTORY.md#sub-03-subtitle-position-delay-and-kinds)-2 | The next title starts without a delay | All |
| AC-[SUB-04](FEATURE-INVENTORY.md#sub-04-subtitles-and-the-controls)-1 | On each form factor, showing and hiding the controls moves subtitles once each way with no overlap | All |
| AC-[SUB-04](FEATURE-INVENTORY.md#sub-04-subtitles-and-the-controls)-2 | With the subtitle settings open, a sample line or the live line is visible | All |

## BG: background monitoring

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[BG-01](FEATURE-INVENTORY.md#bg-01-background-engine)-1 | One added episode gives exactly one event, after a crash between recording and delivering too | All |
| AC-[BG-01](FEATURE-INVENTORY.md#bg-01-background-engine)-2 | A first pass, a restored source and an upgrade give no "added" event | All |
| AC-[BG-01](FEATURE-INVENTORY.md#bg-01-background-engine)-3 | A rename, a move and an Identify correction give none | All |
| AC-[BG-01](FEATURE-INVENTORY.md#bg-01-background-engine)-4 | The application and a worker never write at the same time; opening Reflux during a pass starts within five seconds | All |
| AC-[BG-02](FEATURE-INVENTORY.md#bg-02-background-checks-on-android)-1 | With Reflux closed, a new episode on a test server is notified on both Android devices, with the delay recorded | Android phone and tablet |
| AC-[BG-02](FEATURE-INVENTORY.md#bg-02-background-checks-on-android)-2 | After a forced stop nothing is promised and the next start catches up | Android phone and tablet |
| AC-[BG-03](FEATURE-INVENTORY.md#bg-03-background-checks-on-windows)-1 | With Reflux closed and the person signed in, a new file is notified within the stated interval | Windows |
| AC-[BG-03](FEATURE-INVENTORY.md#bg-03-background-checks-on-windows)-2 | After turning it off and after uninstalling, no task or process remains | Windows |
| AC-[BG-04](FEATURE-INVENTORY.md#bg-04-background-checks-on-linux)-1 | In the Ubuntu VM a new file is notified with Reflux closed, recorded as a VM result | Linux |
| AC-[BG-04](FEATURE-INVENTORY.md#bg-04-background-checks-on-linux)-2 | With the keyring locked no source is marked signed out and nothing is notified as lost | Linux |
| AC-[BG-04](FEATURE-INVENTORY.md#bg-04-background-checks-on-linux)-3 | Turning it off leaves no unit file | Linux |
| AC-[BG-05](FEATURE-INVENTORY.md#bg-05-new-media-on-televisions)-1 | On the Google TV emulator a new episode of a watched show reaches Watch Next, recorded as emulator evidence | Android TV, Google TV, Fire TV |
| AC-[BG-05](FEATURE-INVENTORY.md#bg-05-new-media-on-televisions)-2 | What each television does with a notification is recorded before any promise is written | Android TV, Google TV, Fire TV |
| AC-[BG-06](FEATURE-INVENTORY.md#bg-06-cheap-change-signals-for-each-source)-1 | For each source kind a pass without changes makes the stated number of requests, shown by a fixture | All |
| AC-[BG-06](FEATURE-INVENTORY.md#bg-06-cheap-change-signals-for-each-source)-2 | A server that never moves its counter is still noticed at the slower pace | All |

## NOTIF: notifications

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[NOTIF-01](FEATURE-INVENTORY.md#notif-01-notification-delivery-and-form)-1 | The reference notification appears as specified on both Android devices, Windows and the Ubuntu VM | Android, Windows, Linux; televisions as BG-05 |
| AC-[NOTIF-01](FEATURE-INVENTORY.md#notif-01-notification-delivery-and-form)-2 | With notifications blocked by the system, Settings says so and the history fills | Android, Windows, Linux; televisions as BG-05 |
| AC-[NOTIF-02](FEATURE-INVENTORY.md#notif-02-episode-film-season-and-library-events)-1 | One episode, three episodes, a whole season and forty films each give the one notification specified for them | As NOTIF-01 |
| AC-[NOTIF-02](FEATURE-INVENTORY.md#notif-02-episode-film-season-and-library-events)-2 | A second copy of an episode already in the library gives none | As NOTIF-01 |
| AC-[NOTIF-03](FEATURE-INVENTORY.md#notif-03-download-events)-1 | A download that finishes with Reflux in the background on Android is notified once and opens the film | All with downloads |
| AC-[NOTIF-03](FEATURE-INVENTORY.md#notif-03-download-events)-2 | A failure names its reason and offers Try again | All with downloads |
| AC-[NOTIF-04](FEATURE-INVENTORY.md#notif-04-source-unavailable-and-restored)-1 | One missed pass tells nothing; a lasting outage tells once and its end once | As NOTIF-01 |
| AC-[NOTIF-04](FEATURE-INVENTORY.md#notif-04-source-unavailable-and-restored)-2 | Leaving the home network does not produce one message per source | As NOTIF-01 |
| AC-[NOTIF-05](FEATURE-INVENTORY.md#notif-05-grouping-and-no-duplicates)-1 | Two passes over the same files give one message | All |
| AC-[NOTIF-05](FEATURE-INVENTORY.md#notif-05-grouping-and-no-duplicates)-2 | A fourth episode an hour later changes the existing message where the system allows | All |
| AC-[NOTIF-06](FEATURE-INVENTORY.md#notif-06-notification-preferences)-1 | On a new installation nothing is scheduled until the switch is on | All |
| AC-[NOTIF-06](FEATURE-INVENTORY.md#notif-06-notification-preferences)-2 | A muted source gives no message and still appears in the history | All |
| AC-[NOTIF-06](FEATURE-INVENTORY.md#notif-06-notification-preferences)-3 | Two profiles have different choices | All |
| AC-[NOTIF-07](FEATURE-INVENTORY.md#notif-07-whats-new-notification-history)-1 | Every delivered and every blocked event is in the list of its profile only | All, televisions included |
| AC-[NOTIF-07](FEATURE-INVENTORY.md#notif-07-whats-new-notification-history)-2 | Clearing the history empties it | All, televisions included |
| AC-[NOTIF-08](FEATURE-INVENTORY.md#notif-08-notifications-open-the-right-place)-1 | From closed and from running, a tap opens the named work on Android and Windows | Android, Windows, Linux where the desktop allows |
| AC-[NOTIF-08](FEATURE-INVENTORY.md#notif-08-notifications-open-the-right-place)-2 | A link to a locked profile shows nothing before the PIN | Android, Windows, Linux where the desktop allows |

## DOWN: downloads

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[DOWN-01](FEATURE-INVENTORY.md#down-01-downloads-continue-in-the-background-on-android)-1 | A 5 GB copy finishes on both Android devices with the screen off, recorded as physical | Android phone and tablet; Fire OS and Android TV by the older route, after a check of what each allows |
| AC-[DOWN-01](FEATURE-INVENTORY.md#down-01-downloads-continue-in-the-background-on-android)-2 | Losing the network and getting it back resumes without starting again | Android phone and tablet; Fire OS and Android TV by the older route, after a check of what each allows |
| AC-[DOWN-01](FEATURE-INVENTORY.md#down-01-downloads-continue-in-the-background-on-android)-3 | A forced stop leaves a copy that resumes at the next start, not a broken file | Android phone and tablet; Fire OS and Android TV by the older route, after a check of what each allows |
| AC-[DOWN-02](FEATURE-INVENTORY.md#down-02-downloading-indicator-in-the-navigation)-1 | A running, failed and idle state each render and are named | All |
| AC-[DOWN-02](FEATURE-INVENTORY.md#down-02-downloading-indicator-in-the-navigation)-2 | With motion reduced the arc steps instead of moving | All |
| AC-[DOWN-03](FEATURE-INVENTORY.md#down-03-downloads-page-grid-first)-1 | A remote reaches every control of the page; focus never jumps to the top when a copy completes | All |
| AC-[DOWN-03](FEATURE-INVENTORY.md#down-03-downloads-page-grid-first)-2 | With nothing downloaded the page says how to start and leads there | All |
| AC-[DOWN-04](FEATURE-INVENTORY.md#down-04-queue-pause-resume-cancel-retry-order)-1 | Each action works on one copy and on all, by every input, and survives a restart | All |
| AC-[DOWN-04](FEATURE-INVENTORY.md#down-04-queue-pause-resume-cancel-retry-order)-2 | A copy asked for by hand starts before waiting automatic ones, and a restart does not change the order | All |
| AC-[DOWN-05](FEATURE-INVENTORY.md#down-05-failed-completed-storage-and-destination)-1 | A copy made on another drive plays; unplugging the drive marks it away and plugging it back restores it | All; the folder choice on Windows and Linux |
| AC-[DOWN-05](FEATURE-INVENTORY.md#down-05-failed-completed-storage-and-destination)-2 | An interrupted move loses no copy | All; the folder choice on Windows and Linux |
| AC-[DOWN-06](FEATURE-INVENTORY.md#down-06-several-versions-and-duplicates)-1 | Two kept versions show one card; removing one leaves the other playable | All |
| AC-[DOWN-06](FEATURE-INVENTORY.md#down-06-several-versions-and-duplicates)-2 | Downloading a kept version again starts nothing and says why | All |
| AC-[DOWN-06](FEATURE-INVENTORY.md#down-06-several-versions-and-duplicates)-3 | With one version kept and another pinned, asking for the download offers the pinned one | All |
| AC-[DOWN-07](FEATURE-INVENTORY.md#down-07-shows-by-season)-1 | Three seasons kept show one card, and removing a season frees the stated size | All |
| AC-[DOWN-08](FEATURE-INVENTORY.md#down-08-keep-the-next-episodes-ready)-1 | With three chosen and episode 2 finished, episodes 3 to 5 are there and 6 is not | All; in the background where DOWN-01 allows it, otherwise while Reflux runs |
| AC-[DOWN-08](FEATURE-INVENTORY.md#down-08-keep-the-next-episodes-ready)-2 | A show that was never switched on downloads nothing | All; in the background where DOWN-01 allows it, otherwise while Reflux runs |
| AC-[DOWN-08](FEATURE-INVENTORY.md#down-08-keep-the-next-episodes-ready)-3 | When the limit or the free space ends the rule, the page says which one | All; in the background where DOWN-01 allows it, otherwise while Reflux runs |
| AC-[DOWN-08](FEATURE-INVENTORY.md#down-08-keep-the-next-episodes-ready)-4 | An episode already on the device, in any version that plays, is not downloaded again | All; in the background where DOWN-01 allows it, otherwise while Reflux runs |
| AC-[DOWN-09](FEATURE-INVENTORY.md#down-09-what-happens-to-finished-copies)-1 | With the default nothing is ever removed | All |
| AC-[DOWN-09](FEATURE-INVENTORY.md#down-09-what-happens-to-finished-copies)-2 | A thousand random watch states lead to no removal of an unfinished copy | All |
| AC-[DOWN-09](FEATURE-INVENTORY.md#down-09-what-happens-to-finished-copies)-3 | A copy that another profile has not finished stays | All |
| AC-[DOWN-10](FEATURE-INVENTORY.md#down-10-rules-for-network-battery-and-space)-1 | On a metered network an automatic download waits and says so, and starts when Wi-Fi returns | Android for network and battery; the limit everywhere |
| AC-[DOWN-10](FEATURE-INVENTORY.md#down-10-rules-for-network-battery-and-space)-2 | Automatic downloads stop at the limit; one made by hand may pass it after a warning | Android for network and battery; the limit everywhere |
| AC-[DOWN-10](FEATURE-INVENTORY.md#down-10-rules-for-network-battery-and-space)-3 | A permanent error is never tried again, a temporary one at most the stated number of times | Android for network and battery; the limit everywhere |
| AC-[DOWN-11](FEATURE-INVENTORY.md#down-11-is-the-copy-still-the-right-one)-1 | A changed origin marks the copy, an unchanged one never does | All |
| AC-[DOWN-11](FEATURE-INVENTORY.md#down-11-is-the-copy-still-the-right-one)-2 | A larger file that plays no better on this device does not mark it | All |
| AC-[DOWN-11](FEATURE-INVENTORY.md#down-11-is-the-copy-still-the-right-one)-3 | Breaking off the new download leaves the old copy playable | All |
| AC-[DOWN-12](FEATURE-INVENTORY.md#down-12-offline-that-explains-itself)-1 | A cold start without a network shows Home from the library and plays a kept film, recorded for each platform with its kind of environment | All |
| AC-[DOWN-12](FEATURE-INVENTORY.md#down-12-offline-that-explains-itself)-2 | "On this device" lists exactly the works with a finished copy | All |
| AC-[DOWN-12](FEATURE-INVENTORY.md#down-12-offline-that-explains-itself)-3 | Progress made offline arrives at the server once and does not overwrite a newer one | All |

## PROF: profiles and household

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[PROF-01](FEATURE-INVENTORY.md#prof-01-guest-mode)-1 | After a guest leaves, no row in any table refers to them, checked by the isolation scan | All |
| AC-[PROF-01](FEATURE-INVENTORY.md#prof-01-guest-mode)-2 | Ending the process during a guest session leaves nothing at the next start | All |
| AC-[PROF-01](FEATURE-INVENTORY.md#prof-01-guest-mode)-3 | No request leaves for Trakt or for a server's watch state during a guest session | All |
| AC-[PROF-02](FEATURE-INVENTORY.md#prof-02-sources-per-profile)-1 | With a source hidden, none of its works appears in any list, count, search, suggestion, notification or continue row of that profile | All |
| AC-[PROF-02](FEATURE-INVENTORY.md#prof-02-sources-per-profile)-2 | A test fails when a new query reads works without the condition | All |
| AC-[PROF-03](FEATURE-INVENTORY.md#prof-03-downloads-per-profile)-1 | A private copy is absent from another profile's Downloads, Home and player | All |
| AC-[PROF-03](FEATURE-INVENTORY.md#prof-03-downloads-per-profile)-2 | One profile's removal keeps the file while another keeps it | All |
| AC-[PROF-04](FEATURE-INVENTORY.md#prof-04-playback-preferences-per-profile)-1 | Two profiles with different languages start the same episode with different tracks on both engines | All |
| AC-[PROF-04](FEATURE-INVENTORY.md#prof-04-playback-preferences-per-profile)-2 | A profile that set nothing behaves as Beta 3 did | All |
| AC-[PROF-05](FEATURE-INVENTORY.md#prof-05-interface-preferences-per-profile)-1 | Switching profiles changes these at once and nothing else | All |
| AC-[PROF-05](FEATURE-INVENTORY.md#prof-05-interface-preferences-per-profile)-2 | An upgrade from Beta 3 changes no visible setting | All |
| AC-[PROF-06](FEATURE-INVENTORY.md#prof-06-better-profile-switching)-1 | From any page a switch takes two actions with each input | All |
| AC-[PROF-06](FEATURE-INVENTORY.md#prof-06-better-profile-switching)-2 | No frame after the switch shows the former profile's works | All |
| AC-[PROF-07](FEATURE-INVENTORY.md#prof-07-pin-and-privacy)-1 | After the idle time the PIN is asked, and never while something plays | All |
| AC-[PROF-07](FEATURE-INVENTORY.md#prof-07-pin-and-privacy)-2 | The recent-applications picture shows no content of a locked profile | All |
| AC-[PROF-07](FEATURE-INVENTORY.md#prof-07-pin-and-privacy)-3 | Back-off continues after a restart | All |
| AC-[PROF-08](FEATURE-INVENTORY.md#prof-08-parental-controls-research)-1 | The share of works with a usable rating is measured on at least two real libraries | All, if built |
| AC-[PROF-08](FEATURE-INVENTORY.md#prof-08-parental-controls-research)-2 | The developer's decision is recorded: build the ceiling, or not in 1.0 | All, if built |
| AC-[PROF-09](FEATURE-INVENTORY.md#prof-09-isolation-between-profiles-proven)-1 | Adding a table without its class fails the build | All |
| AC-[PROF-09](FEATURE-INVENTORY.md#prof-09-isolation-between-profiles-proven)-2 | The two-profile walk finds nothing of the other profile on any surface, recorded per platform | All |
| AC-[PROF-10](FEATURE-INVENTORY.md#prof-10-shared-devices)-1 | A profile without the role cannot open device settings by any route, links included | All; most useful on televisions |
| AC-[PROF-10](FEATURE-INVENTORY.md#prof-10-shared-devices)-2 | The way back from a forgotten PIN is written, tested and keeps the library | All; most useful on televisions |

## PERS: personalisation and settings

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[PERS-01](FEATURE-INVENTORY.md#pers-01-library-presentation)-1 | Each choice holds at the six tested widths without overlap or a clipped ring | All |
| AC-[PERS-01](FEATURE-INVENTORY.md#pers-01-library-presentation)-2 | The default looks exactly like today | All |
| AC-[PERS-02](FEATURE-INVENTORY.md#pers-02-artwork-preferences)-1 | A chosen poster survives a metadata refresh and a restart, and can be reset | All |
| AC-[PERS-03](FEATURE-INVENTORY.md#pers-03-keyboard-shortcuts-of-ones-own)-1 | A changed key works at once and after a restart, and its hint changes | Windows, Linux; Android with a keyboard if it costs little |
| AC-[PERS-03](FEATURE-INVENTORY.md#pers-03-keyboard-shortcuts-of-ones-own)-2 | No change can leave the application without a way to move, choose and go back | Windows, Linux; Android with a keyboard if it costs little |
| AC-[PERS-04](FEATURE-INVENTORY.md#pers-04-advanced-playback-preferences)-1 | Each preference changes the behaviour it names, on both engines where it applies | All, where each applies |
| AC-[PERS-04](FEATURE-INVENTORY.md#pers-04-advanced-playback-preferences)-2 | A choice a platform cannot honour is not shown there | All, where each applies |
| AC-[PERS-05](FEATURE-INVENTORY.md#pers-05-how-the-application-behaves)-1 | Every option is kept, reversible, and leaves nothing behind when turned off | All, where each applies |
| AC-[PERS-06](FEATURE-INVENTORY.md#pers-06-settings-structure-and-search)-1 | Every existing setting is found in the new structure, checked against the inventory | All |
| AC-[PERS-06](FEATURE-INVENTORY.md#pers-06-settings-structure-and-search)-2 | A search for a setting's name returns it first | All |
| AC-[PERS-06](FEATURE-INVENTORY.md#pers-06-settings-structure-and-search)-3 | A remote reaches every row | All |

## UPD: updates

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[UPD-01](FEATURE-INVENTORY.md#upd-01-release-information-the-application-can-trust)-1 | A changed, unsigned, wrongly signed or older file gives no notice and no download, one test each | Desktop reads it; stores do not need it |
| AC-[UPD-01](FEATURE-INVENTORY.md#upd-01-release-information-the-application-can-trust)-2 | The website build fails if the file names a version without a published record | Desktop reads it; stores do not need it |
| AC-[UPD-02](FEATURE-INVENTORY.md#upd-02-check-and-notice)-1 | With it off, no request leaves, shown by a recorded run | Windows, Linux |
| AC-[UPD-02](FEATURE-INVENTORY.md#upd-02-check-and-notice)-2 | `0.9.0-beta.3 < 1.0.0-rc.1 < 1.0.0 < 1.0.1 < 1.1.0-beta.1` orders correctly and no lower version is ever offered | Windows, Linux |
| AC-[UPD-03](FEATURE-INVENTORY.md#upd-03-updating-on-windows)-1 | In a Windows VM an installed N becomes N+1 with library, sources, profiles and watch state intact | Windows |
| AC-[UPD-03](FEATURE-INVENTORY.md#upd-03-updating-on-windows)-2 | A failed or cancelled Setup leaves N running and says so | Windows |
| AC-[UPD-03](FEATURE-INVENTORY.md#upd-03-updating-on-windows)-3 | A file with one byte changed is deleted and never run | Windows |
| AC-[UPD-04](FEATURE-INVENTORY.md#upd-04-updating-on-linux)-1 | Each of the four formats shows its own file and command, checked in containers | Linux |
| AC-[UPD-05](FEATURE-INVENTORY.md#upd-05-updating-through-google-play)-1 | The Beta 3 build from the store upgrades to the candidate with everything kept, on a physical phone or tablet | Android phone, tablet, Android TV, Google TV |
| AC-[UPD-06](FEATURE-INVENTORY.md#upd-06-updating-through-the-amazon-appstore)-1 | The published Beta 3 upgrades to the candidate on the Fire TV Stick with everything kept | Fire TV |
| AC-[UPD-07](FEATURE-INVENTORY.md#upd-07-release-channels)-1 | A table of current version and channel gives exactly the expected offer for each case | Windows, Linux |
| AC-[UPD-08](FEATURE-INVENTORY.md#upd-08-kinds-of-update)-1 | The release tool refuses a patch whose library format differs from the release before it | All |
| AC-[UPD-08](FEATURE-INVENTORY.md#upd-08-kinds-of-update)-2 | Each kind shows its own notice from a test release file | All |
| AC-[UPD-09](FEATURE-INVENTORY.md#upd-09-recovery-backup-before-the-library-changes)-1 | Ending the process at any moment of a migration leaves a library that opens | All |
| AC-[UPD-09](FEATURE-INVENTORY.md#upd-09-recovery-backup-before-the-library-changes)-2 | Restoring the backup with the former version opens with everything in it | All |
| AC-[UPD-09](FEATURE-INVENTORY.md#upd-09-recovery-backup-before-the-library-changes)-3 | With too little space the migration does not start and says what is needed | All |
| AC-[UPD-09](FEATURE-INVENTORY.md#upd-09-recovery-backup-before-the-library-changes)-4 | A damaged copy stops the migration before it changes anything | All |
| AC-[UPD-10](FEATURE-INVENTORY.md#upd-10-what-changed)-1 | After an upgrade the line appears once; a new installation never shows it | All |
| AC-[UPD-10](FEATURE-INVENTORY.md#upd-10-what-changed)-2 | The text equals the changelog's section for that version | All |
| AC-[UPD-11](FEATURE-INVENTORY.md#upd-11-security-critical-updates)-1 | A flagged test release shows the standing notice and never interrupts playback | Windows, Linux |
| AC-[UPD-11](FEATURE-INVENTORY.md#upd-11-security-critical-updates)-2 | A skipped version comes back after seven days only if it is a security fix | Windows, Linux |
| AC-[UPD-12](FEATURE-INVENTORY.md#upd-12-a-release-line-for-beta-4)-1 | A candidate run on `beta-4` is signed and verified, and publishes nothing | All |
| AC-[UPD-12](FEATURE-INVENTORY.md#upd-12-a-release-line-for-beta-4)-2 | Beta 4's number is above Beta 3's on every platform, and an update from Beta 3 installs | All |
| AC-[UPD-12](FEATURE-INVENTORY.md#upd-12-a-release-line-for-beta-4)-3 | A release candidate's version is refused on `beta-4` | All |

## PERF: performance

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[PERF-01](FEATURE-INVENTORY.md#perf-01-measure-the-windows-start)-1 | The results and the machine are in VERIFICATION.md, and the largest phase is named | Windows; the same trace on Linux and Android for comparison |
| AC-[PERF-01](FEATURE-INVENTORY.md#perf-01-measure-the-windows-start)-2 | The reported 7 to 10 s is reproduced, or recorded as not reproduced with the conditions tried | Windows; the same trace on Linux and Android for comparison |
| AC-[PERF-02](FEATURE-INVENTORY.md#perf-02-improve-the-start)-1 | The accepted targets are met by the PERF-01 protocol, or the remaining cause is named with evidence | Windows first |
| AC-[PERF-02](FEATURE-INVENTORY.md#perf-02-improve-the-start)-2 | Warm start is no slower than before | Windows first |
| AC-[PERF-03](FEATURE-INVENTORY.md#perf-03-smooth-window-resizing)-1 | The scripted resize is recorded before and after, with frame times | Windows, Linux |
| AC-[PERF-03](FEATURE-INVENTORY.md#perf-03-smooth-window-resizing)-2 | No change of layout class loses focus or scroll position | Windows, Linux |
| AC-[PERF-04](FEATURE-INVENTORY.md#perf-04-measure-androids-start-and-home)-1 | Median and 90th percentile of every step are in VERIFICATION.md for both devices, with conditions | Phone, tablet; the Fire TV Stick once |
| AC-[PERF-04](FEATURE-INVENTORY.md#perf-04-measure-androids-start-and-home)-2 | Each of the developer's three reports is reproduced, or recorded as not reproduced with what was tried | Phone, tablet; the Fire TV Stick once |
| AC-[PERF-04](FEATURE-INVENTORY.md#perf-04-measure-androids-start-and-home)-3 | The application reports when Home has its content, so the number can be read again in every later build | Phone, tablet; the Fire TV Stick once |
| AC-[PERF-05](FEATURE-INVENTORY.md#perf-05-a-start-that-shows-the-library-first)-1 | With every server switched off, Home shows the stored library without a disconnected page in front of it | All; the main-thread part on Android |
| AC-[PERF-05](FEATURE-INVENTORY.md#perf-05-a-start-that-shows-the-library-first)-2 | A source that never answers delays no other source and no page, and its attempt ends at the stated limit | All; the main-thread part on Android |
| AC-[PERF-05](FEATURE-INVENTORY.md#perf-05-a-start-that-shows-the-library-first)-3 | No stored work is marked as away before its source has failed twice or refused | All; the main-thread part on Android |
| AC-[PERF-05](FEATURE-INVENTORY.md#perf-05-a-start-that-shows-the-library-first)-4 | No database or key access runs on the main thread during the start, shown by a strict-mode run | All; the main-thread part on Android |
| AC-[PERF-05](FEATURE-INVENTORY.md#perf-05-a-start-that-shows-the-library-first)-5 | A refresh that reaches no source says so once and changes nothing on the page | All; the main-thread part on Android |

## WIN: Windows

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[WIN-01](FEATURE-INVENTORY.md#win-01-arrow-keys-that-stop-seeking-during-playback)-1 | After a lost release the next press of an arrow seeks ten seconds, by a test that fails on today's code | Windows; the same code serves Linux |
| AC-[WIN-01](FEATURE-INVENTORY.md#win-01-arrow-keys-that-stop-seeking-during-playback)-2 | The result, reproduced or not, is in the tracker with the conditions tried | Windows; the same code serves Linux |
| AC-[WIN-02](FEATURE-INVENTORY.md#win-02-a-windows-build-people-can-trust)-1 | The decision is recorded in DECISIONS.md with its cost and consequences | Windows |
| AC-[WIN-02](FEATURE-INVENTORY.md#win-02-a-windows-build-people-can-trust)-2 | If signing is chosen, the installer, the executable and the uninstaller carry a valid signature, checked by the release tool | Windows |

## LINUX: Linux

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[LINUX-01](FEATURE-INVENTORY.md#linux-01-lasting-sign-ins-without-a-secret-service)-1 | With the keyring unlocked after the start, the sign-ins return without a restart | Linux |
| AC-[LINUX-01](FEATURE-INVENTORY.md#linux-01-lasting-sign-ins-without-a-secret-service)-2 | No token is found in any file by a search of the data directory after use | Linux |
| AC-[LINUX-01](FEATURE-INVENTORY.md#linux-01-lasting-sign-ins-without-a-secret-service)-3 | The security review is written and its findings closed before the store is turned on | Linux |
| AC-[LINUX-02](FEATURE-INVENTORY.md#linux-02-flatpak-evaluation)-1 | The evaluation, its date and the condition for reopening it are in LINUX-PACKAGES.md or DECISIONS.md | Linux |
| AC-[LINUX-03](FEATURE-INVENTORY.md#linux-03-8bitdo-controllers-on-linux)-1 | A walk with a named 8BitDo model in each mode is in VERIFICATION.md for Windows and for physical Linux | Linux, Windows |

## UX: interface and motion

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[UX-01](FEATURE-INVENTORY.md#ux-01-sidebar-that-collapses-as-one-movement)-1 | Sampled at each frame, no icon's centre moves by more than one pixel sideways during the movement | Windows, Linux, tablets and wide screens with a sidebar |
| AC-[UX-01](FEATURE-INVENTORY.md#ux-01-sidebar-that-collapses-as-one-movement)-2 | With reduced motion the change is immediate | Windows, Linux, tablets and wide screens with a sidebar |
| AC-[UX-02](FEATURE-INVENTORY.md#ux-02-marking-as-watched)-1 | One component is used on every surface, held by a test | All |
| AC-[UX-02](FEATURE-INVENTORY.md#ux-02-marking-as-watched)-2 | A slow server does not delay the answer; a refused change goes back and says so | All |
| AC-[UX-03](FEATURE-INVENTORY.md#ux-03-adding-to-and-removing-from-favourites)-1 | Added and removed differ in movement, label and announcement on every surface | All |
| AC-[UX-03](FEATURE-INVENTORY.md#ux-03-adding-to-and-removing-from-favourites)-2 | Undo restores the favourite and its place | All |
| AC-[UX-04](FEATURE-INVENTORY.md#ux-04-icons-that-change-instead-of-being-replaced)-1 | Every icon pair of the list uses the component; a search finds no plain swap | All |
| AC-[UX-04](FEATURE-INVENTORY.md#ux-04-icons-that-change-instead-of-being-replaced)-2 | Ten fast presses end in the right state | All |
| AC-[UX-05](FEATURE-INVENTORY.md#ux-05-pressed-buttons-scale-to-097)-1 | Pressing a half-hidden button in a scrolling page does not move the page | All |
| AC-[UX-05](FEATURE-INVENTORY.md#ux-05-pressed-buttons-scale-to-097)-2 | The reported bounds of a pressed button equal those at rest | All |
| AC-[UX-06](FEATURE-INVENTORY.md#ux-06-wrong-pin-and-password-and-undo)-1 | A wrong PIN gives colour, movement and words, and focus stays in the field | All |
| AC-[UX-06](FEATURE-INVENTORY.md#ux-06-wrong-pin-and-password-and-undo)-2 | Undo is reachable by every input before it disappears | All |
| AC-[UX-07](FEATURE-INVENTORY.md#ux-07-fields-that-explain-what-is-wrong)-1 | Every form of the inventory shows its error at the field and moves focus there | All |
| AC-[UX-08](FEATURE-INVENTORY.md#ux-08-text-that-dissolves-when-cleared)-1 | A letter typed at once after clearing appears without delay | All |
| AC-[UX-09](FEATURE-INVENTORY.md#ux-09-steppers-whose-value-slides)-1 | Each stepper of the inventory slides in the right direction; holding a key ends on the right number | All |
| AC-[UX-10](FEATURE-INVENTORY.md#ux-10-accordions-that-open-smoothly)-1 | Content below an opening part moves without a jump, sampled at each frame | All |
| AC-[UX-11](FEATURE-INVENTORY.md#ux-11-tooltips-that-learn)-1 | Moving along a row of icons shows the first after the delay and the others within 100 ms | Windows, Linux, pointers on Android |
| AC-[UX-12](FEATURE-INVENTORY.md#ux-12-appearance-changes-without-a-wave-of-animation)-1 | The frame after the switch already has its final colours | All |
| AC-[UX-13](FEATURE-INVENTORY.md#ux-13-rows-that-resist-at-their-ends)-1 | On a touch device a row dragged past its end returns without changing the selection or opening a card | Touch and dragging pointers |
| AC-[UX-14](FEATURE-INVENTORY.md#ux-14-one-set-of-motion-rules)-1 | A test fails on a duration or scale written outside `Motion` | All |
| AC-[UX-14](FEATURE-INVENTORY.md#ux-14-one-set-of-motion-rules)-2 | With reduced motion no surface moves more than a fade | All |
| AC-[UX-15](FEATURE-INVENTORY.md#ux-15-no-jumps-and-no-accidental-overflow)-1 | The audit with the longest fixtures finds no overlap, no clipped word and no jump after content arrives | All |
| AC-[UX-16](FEATURE-INVENTORY.md#ux-16-components-refined-not-replaced)-1 | A gallery renders every component in every state, and the differences to the specification are none or listed | All |
| AC-[UX-17](FEATURE-INVENTORY.md#ux-17-typography-and-spacing)-1 | Every rule is met, or its exception is written with a reason | All |
| AC-[UX-18](FEATURE-INVENTORY.md#ux-18-colour-and-depth)-1 | Contrast tests pass for every pair; the saturation test keeps its bound, and the background, surface and raised surface stay neutral grey (D-11) | All |
| AC-[UX-19](FEATURE-INVENTORY.md#ux-19-empty-loading-and-error-states)-1 | A table of every page and state has a render of each, and each has an action where one exists | All |
| AC-[UX-20](FEATURE-INVENTORY.md#ux-20-everything-by-keyboard)-1 | A list of 25 tasks is done by keyboard only, recorded, with every failure in the tracker | Windows, Linux; Android with a keyboard |
| AC-[UX-20](FEATURE-INVENTORY.md#ux-20-everything-by-keyboard)-2 | No page has a place from which the keyboard cannot leave | Windows, Linux; Android with a keyboard |
| AC-[UX-21](FEATURE-INVENTORY.md#ux-21-focus-and-assistive-technology-during-movement)-1 | For each movement of the specification a test reads focus and name in its first frame | All |
| AC-[UX-21](FEATURE-INVENTORY.md#ux-21-focus-and-assistive-technology-during-movement)-2 | A TalkBack walk and a Narrator walk of the main tasks are recorded | All |
| AC-[UX-22](FEATURE-INVENTORY.md#ux-22-principles-as-a-check-not-a-poster)-1 | Every new or changed page has its sheet and renders beside its results | All |
| AC-[UX-23](FEATURE-INVENTORY.md#ux-23-one-language-for-loading)-1 | For every one of the seven states a test finds at most one moving sign on the screen | All |
| AC-[UX-23](FEATURE-INVENTORY.md#ux-23-one-language-for-loading)-2 | A pull shows one sign and ends with its result | All |
| AC-[UX-23](FEATURE-INVENTORY.md#ux-23-one-language-for-loading)-3 | "Scanning" is said only while files are read | All |
| AC-[UX-23](FEATURE-INVENTORY.md#ux-23-one-language-for-loading)-4 | A failure names the source and the time of the last good refresh, and offers Try again, which shows its own result | All |
| AC-[UX-23](FEATURE-INVENTORY.md#ux-23-one-language-for-loading)-5 | With reduced motion each state is understood from its words | All |
| AC-[UX-24](FEATURE-INVENTORY.md#ux-24-movement-between-pages)-1 | Each relation between pages has one movement from the table, and a test fails on another | All; plainer on televisions |
| AC-[UX-24](FEATURE-INVENTORY.md#ux-24-movement-between-pages)-2 | A key pressed during a transition acts on the new page | All; plainer on televisions |
| AC-[UX-24](FEATURE-INVENTORY.md#ux-24-movement-between-pages)-3 | No page is ready later than before by the recorded measurement | All; plainer on televisions |
| AC-[UX-24](FEATURE-INVENTORY.md#ux-24-movement-between-pages)-4 | With reduced motion nothing travels or scales | All; plainer on televisions |
| AC-[UX-25](FEATURE-INVENTORY.md#ux-25-a-phone-interface-of-its-own)-1 | Each page has a reviewed render at 360 dp and at 430 dp wide, in both directions | Phone |
| AC-[UX-25](FEATURE-INVENTORY.md#ux-25-a-phone-interface-of-its-own)-2 | No page scrolls sideways by accident, and no target is smaller than 48 dp | Phone |
| AC-[UX-25](FEATURE-INVENTORY.md#ux-25-a-phone-interface-of-its-own)-3 | Everything a long press does can also be done without one | Phone |
| AC-[UX-26](FEATURE-INVENTORY.md#ux-26-sorting-and-filtering-for-each-kind-of-screen)-1 | The same three choices made on each form factor give the same view | All |
| AC-[UX-26](FEATURE-INVENTORY.md#ux-26-sorting-and-filtering-for-each-kind-of-screen)-2 | On a phone the artwork is covered only while the sheet is open | All |
| AC-[UX-26](FEATURE-INVENTORY.md#ux-26-sorting-and-filtering-for-each-kind-of-screen)-3 | With a remote a filter is set in at most six presses from the grid's first row | All |
| AC-[UX-26](FEATURE-INVENTORY.md#ux-26-sorting-and-filtering-for-each-kind-of-screen)-4 | On a desktop a filter is set without opening a window | All |
| AC-[UX-27](FEATURE-INVENTORY.md#ux-27-the-systems-bars-on-android)-1 | The pictures exist for both devices and no control lies under a bar or a cut-out | Phone, tablet |
| AC-[UX-27](FEATURE-INVENTORY.md#ux-27-the-systems-bars-on-android)-2 | Leaving the player always brings the bars back, also after picture-in-picture | Phone, tablet |
| AC-[UX-28](FEATURE-INVENTORY.md#ux-28-plain-pages-for-lists)-1 | Downloads, Settings, Profiles, Sources and About have one background colour from top to bottom | All |
| AC-[UX-28](FEATURE-INVENTORY.md#ux-28-plain-pages-for-lists)-2 | The first-run and empty pages are unchanged | All |
| AC-[UX-29](FEATURE-INVENTORY.md#ux-29-a-sound-for-refluxs-menus)-1 | Every kind of action in the record has its sound or a stated reason for none, and every sound is original to Reflux | All |
| AC-[UX-29](FEATURE-INVENTORY.md#ux-29-a-sound-for-refluxs-menus)-2 | Holding a direction for ten seconds on the physical Fire TV never plays a move more than 50 ms after the focus moved, and never two moves at once | All |
| AC-[UX-29](FEATURE-INVENTORY.md#ux-29-a-sound-for-refluxs-menus)-3 | A confirmation right after fast moves is heard | All |
| AC-[UX-29](FEATURE-INVENTORY.md#ux-29-a-sound-for-refluxs-menus)-4 | Menu sounds can be turned off and given a volume apart from playback, with a preview, and the choice is kept | All |
| AC-[UX-29](FEATURE-INVENTORY.md#ux-29-a-sound-for-refluxs-menus)-5 | No menu sound plays during playback or over audio that plays | All |
| AC-[UX-29](FEATURE-INVENTORY.md#ux-29-a-sound-for-refluxs-menus)-6 | Checked on the physical Fire TV, phone and tablet, on Windows, and in the Linux VM | All |
| AC-[UX-30](FEATURE-INVENTORY.md#ux-30-navigation-that-belongs-to-the-page)-1 | The navigation is a solid column at the window's left edge on a desktop and a tablet: its left, top and bottom edges are the window's (no margin), its surface is one opaque colour (no glass, no blur, no floating card, no rounded corners), with a hairline at its right edge | Desktop, tablet (`SidebarLayoutTest`, `SidebarRendersTest`) |
| AC-[UX-30](FEATURE-INVENTORY.md#ux-30-navigation-that-belongs-to-the-page)-2 | The page, and the artwork of Home's hero and of a work's header, begin at the column's right edge and run to the window's right: nothing is drawn under the column, expanded or shrunk, at every review size | Desktop, tablet, television (`SidebarLayoutTest`) |
| AC-[UX-30](FEATURE-INVENTORY.md#ux-30-navigation-that-belongs-to-the-page)-3 | A desktop's sidebar is 216 dp wide and, shrunk, 76 dp, the choice kept as before (F-P1); content reflows in the width that remains. A tablet's rail is 88 dp, fixed, at every window size including 960 x 600, and never collapses by itself | Desktop, tablet (`SidebarLayoutTest`, `SidebarCollapseTest`) |
| AC-[UX-30](FEATURE-INVENTORY.md#ux-30-navigation-that-belongs-to-the-page)-4 | A television's rail is 64 dp wide at rest, the same solid column; with focus it widens to 216 dp over the page, square-cornered like the column, and the page does not move or change size while it opens or closes | Television (`SidebarLayoutTest`) |
| AC-[UX-30](FEATURE-INVENTORY.md#ux-30-navigation-that-belongs-to-the-page)-5 | Focus enters the navigation on the current destination, leaves it to where it was in the page, and the navigation shows no focus the platform placed there; remote, controller, keyboard, pointer and touch reach every destination as before; a screen reader announces the same destinations in the same order | All with a column (`NavigationTest`, `TelevisionTest`, `DirectionalInputTest`, `DetailsArrivalFocusTest`, `RailEntryTest`, `SidebarCollapseTest`) |
| AC-[UX-30](FEATURE-INVENTORY.md#ux-30-navigation-that-belongs-to-the-page)-6 | A focused destination has room between its ring and the column's hairline, shrunk and expanded; the shrunk sidebar's icons stand on its centre line | Desktop, tablet, television (the renders, looked at) |
| AC-[UX-30](FEATURE-INVENTORY.md#ux-30-navigation-that-belongs-to-the-page)-7 | A phone is unchanged: the bar below, and, on its side, the floating compact rail | Phone (`SidebarLayoutTest`, `NavigationTest`) |
| AC-[UX-30](FEATURE-INVENTORY.md#ux-30-navigation-that-belongs-to-the-page)-8 | Opening and closing a television's rail costs no more per frame than before, by the same measure on the same machine, and the Fire TV Stick's own frame capture is no worse than B-200's baseline | Television (`SidebarFrameCostTest` on the JVM; the Fire TV is measured on the device) |

## WEB: website

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[WEB-01](FEATURE-INVENTORY.md#web-01-website-direction)-1 | Two pages in the direction are accepted from renders at four widths before the others start | Web |
| AC-[WEB-02](FEATURE-INVENTORY.md#web-02-navigation-bar)-1 | Every page is reached by keyboard from the bar at each width, with and without script | Web |
| AC-[WEB-03](FEATURE-INVENTORY.md#web-03-home-page)-1 | The budgets hold in a production build, measured | Web |
| AC-[WEB-04](FEATURE-INVENTORY.md#web-04-exploded-view-of-the-interface)-1 | The spikes' results are recorded before the build starts | Web |
| AC-[WEB-04](FEATURE-INVENTORY.md#web-04-exploded-view-of-the-interface)-2 | Every layer comes from the application's own render, named by version | Web |
| AC-[WEB-04](FEATURE-INVENTORY.md#web-04-exploded-view-of-the-interface)-3 | With motion reduced or script off the section is complete and readable | Web |
| AC-[WEB-05](FEATURE-INVENTORY.md#web-05-pictures-from-the-real-product)-1 | Every picture is renewed from the release candidate with one documented command | Web, stores |
| AC-[WEB-06](FEATURE-INVENTORY.md#web-06-film-imagery)-1 | No frame of the three films remains, and each used film has its licence, link and credit recorded | Web, stores, demonstration library |
| AC-[WEB-07](FEATURE-INVENTORY.md#web-07-feature-pages)-1 | Each claim on a page leads to a feature whose acceptance is recorded | Web |
| AC-[WEB-08](FEATURE-INVENTORY.md#web-08-platform-pages)-1 | Each page's requirements and limits equal the release documents, checked at build where the data exists | Web |
| AC-[WEB-09](FEATURE-INVENTORY.md#web-09-source-pages)-1 | Emby and DLNA pages do not exist in the production build before their features are accepted | Web |
| AC-[WEB-10](FEATURE-INVENTORY.md#web-10-downloads-releases-and-channels)-1 | The page and the file never disagree, held by a build check | Web |
| AC-[WEB-11](FEATURE-INVENTORY.md#web-11-help-and-documentation-pages)-1 | Every guide is followed once against the candidate by its own words, and the result recorded | Web |
| AC-[WEB-12](FEATURE-INVENTORY.md#web-12-accessible-fast-and-strict)-1 | CI fails on a page over budget, an inline style and an accessibility fault of the agreed level | Web |
| AC-[WEB-13](FEATURE-INVENTORY.md#web-13-production-check-and-launch)-1 | A list of every present address is checked against the production site with no failure | Web |
| AC-[WEB-13](FEATURE-INVENTORY.md#web-13-production-check-and-launch)-2 | The deployment is approved by the developer, and the way back was tried on a preview | Web |
| AC-[WEB-14](FEATURE-INVENTORY.md#web-14-the-public-roadmap)-1 | `roadmap.js`, the route's description and ROADMAP.md agree, and the website's tests pass | Web |

## SEC: security and privacy

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[SEC-01](FEATURE-INVENTORY.md#sec-01-credentials-of-every-new-source)-1 | For each kind of connection a test finds its secret in no file, log or report, and removed after sign-out | All |
| AC-[SEC-02](FEATURE-INVENTORY.md#sec-02-secrets-used-in-the-background)-1 | With the store locked, a check ends without a request, a prompt or a "signed out" mark | All |
| AC-[SEC-02](FEATURE-INVENTORY.md#sec-02-secrets-used-in-the-background)-2 | The worker's threat review is written before it ships | All |
| AC-[SEC-03](FEATURE-INVENTORY.md#sec-03-integrity-of-updates)-1 | Changed file, changed information, old information, wrong key: each refused by a test | Windows, Linux |
| AC-[SEC-03](FEATURE-INVENTORY.md#sec-03-integrity-of-updates)-2 | A change of key is rehearsed with a test release | Windows, Linux |
| AC-[SEC-04](FEATURE-INVENTORY.md#sec-04-input-from-outside)-1 | A set of hostile inputs for each entry point is refused without a crash, a hang or a request | All |
| AC-[SEC-05](FEATURE-INVENTORY.md#sec-05-security-and-privacy-review-of-10)-1 | No open finding of high severity; each other one has a recorded disposition | All |
| AC-[SEC-05](FEATURE-INVENTORY.md#sec-05-security-and-privacy-review-of-10)-2 | Every new permission and request is in PRIVACY.md and in each store's form | All |

## QA: qualification

| ID | Criterion | Where |
| --- | --- | --- |
| AC-[QA-01](FEATURE-INVENTORY.md#qa-01-a-populated-beta-3-library-as-a-fixture)-1 | CI migrates the fixture from Beta 3 to the current schema and finds every row expected | Windows, Linux, Android |
| AC-[QA-02](FEATURE-INVENTORY.md#qa-02-nothing-that-worked-stops-working)-1 | Each phase's results are in VERIFICATION.md with their environment | All |
| AC-[QA-02](FEATURE-INVENTORY.md#qa-02-nothing-that-worked-stops-working)-2 | No test is weakened, skipped or repeated until it passes to make a phase end | All |
| AC-[QA-03](FEATURE-INVENTORY.md#qa-03-qualification-on-every-platform-and-input)-1 | Every cell of the matrix is passed, or has a recorded limit accepted by the developer | Nothing Phone (2a), Xiaomi Pad 7, Windows, Linux, Android TV and Google TV, Fire TV |
| AC-[QA-03](FEATURE-INVENTORY.md#qa-03-qualification-on-every-platform-and-input)-2 | No emulator, VM or container result is called physical | Nothing Phone (2a), Xiaomi Pad 7, Windows, Linux, Android TV and Google TV, Fire TV |
| AC-[QA-04](FEATURE-INVENTORY.md#qa-04-the-seventeen-criteria-of-10)-1 | Each of the seventeen has its evidence from the final build, or the developer's recorded decision | All |
| AC-[QA-05](FEATURE-INVENTORY.md#qa-05-sessions-on-the-phone-and-the-tablet)-1 | Each phase that changes Android ends with a recorded session on both devices, or with the statement that it did not take place | Phone, tablet |
| AC-[QA-05](FEATURE-INVENTORY.md#qa-05-sessions-on-the-phone-and-the-tablet)-2 | Results name device, system version, build and what was not checked | Phone, tablet |
