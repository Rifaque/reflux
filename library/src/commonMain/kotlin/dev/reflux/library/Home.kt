package dev.reflux.library

import kotlinx.coroutines.flow.update
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.Episode
import dev.reflux.core.model.MediaItem

/**
 * The kinds of row Home has (RC 1 Part 2, L): each can be shown or hidden and put in an order, per profile, and nothing else.
 * A kind is one row, or for [COLLECTIONS] and [GENRES] the rows of that kind together. [key] is what a row's id starts with.
 */
enum class HomeSection(val key: String, val title: String) {
    CONTINUE("continue", "Continue Watching"),
    RECENT("recent", "Recently Added"),
    LATEST("latest", "Latest"),
    FAVORITES("favorites", "Favorites"),
    NEW_EPISODES("episodes", "New Episodes"),
    WATCHED("watched", "Recently Watched"),
    BECAUSE("because", "Because You Watched"),
    UNSEEN_FAVORITES("waiting", "Favorites Not Yet Watched"),
    READY("unwatched", "Highly Rated Unwatched"),
    GEMS("gems", "Hidden Gems"),
    QUALITY("quality", "Stunning in 4K HDR"),
    COLLECTIONS("franchise", "Collections"),
    SHOWS("shows", "TV Shows"),
    GENRES("genre", "Genres"),
    MOVIES("movies", "Movies"),
    ;

    /** Whether the row's cards are landscape by default (Continue Watching's progress; New Episodes' stills); the profile may choose otherwise. */
    val usuallyWide: Boolean get() = this == CONTINUE || this == NEW_EPISODES

    companion object {
        fun of(rowId: String): HomeSection? = entries.firstOrNull { it.key == rowId.substringBefore(':') }

        /**
         * The recommended order (HOME-12, D-68), written out and not read from the declaration order above, so the enum can be
         * extended without moving Home, and stored layouts (which name sections by [key]) never depend on it.
         */
        val RECOMMENDED_ORDER: List<HomeSection> = listOf(
            CONTINUE, RECENT, LATEST, BECAUSE, GEMS, READY, NEW_EPISODES, FAVORITES, UNSEEN_FAVORITES,
            QUALITY, COLLECTIONS, GENRES, SHOWS, MOVIES, WATCHED,
        )

        /** The default order before HOME-12 (layout version 1): what a profile that stored exactly it is moved off (D-71). */
        val VERSION_1_ORDER: List<HomeSection> = listOf(
            CONTINUE, RECENT, LATEST, FAVORITES, NEW_EPISODES, WATCHED, BECAUSE, UNSEEN_FAVORITES, READY, GEMS,
            QUALITY, COLLECTIONS, SHOWS, GENRES, MOVIES,
        )
    }
}

/**
 * Which of Home's sections a profile shows, in what order (RC 1 Part 2, L). Every section is always in [order], once; a
 * section that a newer Reflux adds and a stored layout does not name goes where it is by default, shown.
 *
 * Kept in the profile setting [KEY] as text with a version (D-71): `v2;` is this layout, `v1;` was written before HOME-12 changed
 * the default order. Nothing is kept for the default, so a profile that never customised Home, or restored it, always gets the
 * current one; [decode] reads a `v1;` layout that is exactly the old default as the new default, and every other one as it is.
 */
data class HomeLayout(val order: List<HomeSection> = HomeSection.RECOMMENDED_ORDER, val hidden: Set<HomeSection> = emptySet()) {
    val isDefault: Boolean get() = this == DEFAULT
    val shown: List<HomeSection> get() = order.filter { it !in hidden }

    fun encode(): String = "$CURRENT;" + order.joinToString(",") { (if (it in hidden) "-" else "") + it.key }

    fun toggled(section: HomeSection): HomeLayout = copy(hidden = if (section in hidden) hidden - section else hidden + section)

    /** The recommended order, with what is shown and hidden as it is (D-70). */
    fun withRecommendedOrder(): HomeLayout = copy(order = HomeSection.RECOMMENDED_ORDER)

    /** Every section shown, in the order as it is (D-70). */
    fun withRecommendedVisibility(): HomeLayout = copy(hidden = emptySet())

    /** [section] moved [by] places (−1 up, +1 down), kept inside the list. */
    fun moved(section: HomeSection, by: Int): HomeLayout {
        val from = order.indexOf(section)
        val to = (from + by).coerceIn(0, order.lastIndex)
        if (from == to) return this
        return copy(order = order.toMutableList().apply { removeAt(from); add(to, section) })
    }

    companion object {
        val DEFAULT = HomeLayout()
        const val KEY = "home.layout"
        private const val CURRENT = "v2"
        private const val PREVIOUS = "v1"

        /** The layout before HOME-12: the old order, nothing hidden. */
        private val VERSION_1_DEFAULT = HomeLayout(HomeSection.VERSION_1_ORDER)

        /**
         * The layout [text] stores. Nothing, or text that is not a layout, is the default; a `v1;` layout that is exactly the old
         * default is the new one, and any other `v1;` layout (a changed order, a hidden row) is kept as it was written.
         */
        fun decode(text: String?): HomeLayout = when {
            text.isNullOrBlank() -> DEFAULT
            text.startsWith("$CURRENT;") -> parse(text.removePrefix("$CURRENT;"), HomeSection.RECOMMENDED_ORDER)
            text.startsWith("$PREVIOUS;") -> parse(text.removePrefix("$PREVIOUS;"), HomeSection.VERSION_1_ORDER).let { if (it == VERSION_1_DEFAULT) DEFAULT else it }
            else -> DEFAULT
        }

        /** What a profile's setting should hold after [decode] has read it: nothing for the default, else the current version. Idempotent. */
        fun upgraded(text: String?): String? = if (text == null || !text.startsWith("$PREVIOUS;")) text else decode(text).let { if (it.isDefault) null else it.encode() }

        private fun parse(body: String, reference: List<HomeSection>): HomeLayout {
            val named = body.split(',').mapNotNull { part ->
                val key = part.removePrefix("-")
                HomeSection.entries.firstOrNull { it.key == key }?.let { it to part.startsWith("-") }
            }.distinctBy { it.first }
            // A section the stored layout does not name (added later) keeps its place in [reference], after the one before it.
            val order = named.map { it.first }.toMutableList()
            reference.forEachIndexed { index, section ->
                if (section !in order) {
                    val before = reference.take(index).lastOrNull { it in order }
                    order.add(if (before == null) 0 else order.indexOf(before) + 1, section)
                }
            }
            // A section in no reference at all goes last.
            HomeSection.entries.filter { it !in order }.forEach { order += it }
            return HomeLayout(order, named.filter { it.second }.map { it.first }.toSet())
        }
    }
}

/**
 * Moves every profile's stored Home layout of version 1 to what [HomeLayout.decode] reads it as (D-71): the old default is
 * forgotten, so the profile follows the current default, and any other layout is rewritten as version 2 with its order and its
 * hidden rows exactly as they were. Run at each start; a layout already current is not touched, so a second run changes nothing.
 * Returns how many profiles' layouts were changed.
 */
fun Library.migrateHomeLayouts(): Int {
    var changed = 0
    for (profile in queries.profiles().executeAsList()) {
        val stored = queries.profileSettingValue(profile.id, HomeLayout.KEY).executeAsOneOrNull() ?: continue
        val upgraded = HomeLayout.upgraded(stored)
        if (upgraded == stored) continue
        if (upgraded == null) queries.deleteProfileSetting(profile.id, HomeLayout.KEY) else queries.setProfileSetting(profile.id, HomeLayout.KEY, upgraded)
        changed++
    }
    return changed
}

/**
 * One row of the Home screen. [seeAll] is a smart search that shows the complete row, when meaningful. [reason] says in words
 * which rule chose the row's works (HOME-05): it is written by the code that applies the rule, so it cannot say more than the
 * rule does, and it names only the active profile's viewing.
 */
data class HomeRow(
    val id: String,
    val title: String,
    val entries: List<LibraryEntry>,
    val seeAll: String? = null,
    val reason: String = "",
    /** Wide cards or poster cards where the profile chose (HOME-03); null for the row's usual. */
    val wide: Boolean? = null,
)

data class HomeFeed(
    /** The hero's selection (HOME-06): works with a backdrop, each with the reason it is there. */
    val hero: HeroSelection,
    val rows: List<HomeRow>,
) {
    /** The work featured at the top of Home, with a backdrop. Null for an empty or artless library. */
    val featured: LibraryEntry? get() = hero.picks.firstOrNull()?.entry

    /** The hero's suggestions: [featured] first, then others from the library, each once. Empty when nothing is featured. */
    val suggestions: List<LibraryEntry> get() = hero.entries
}

/**
 * What was released most recently (HOME-09): films by their release date and episodes by their own air date, together and
 * newest first, at most [limit]. Independent of when anything was added; nothing without a date of its own, nothing still to come.
 */
internal fun Library.latest(limit: Int): List<LibraryEntry> {
    // Episodes are read by their own air dates, newest first, then gathered by show (B-210): a show is in the row once, where
    // its newest episode would be, with how many of those episodes the viewer has not finished. Enough is read for the row
    // to fill when several of its newest are one show's.
    val ids = queries.latestReleased(Library.dateOf(now()).toString(), (limit * LATEST_READ_FACTOR).toLong()).executeAsList().map { it.id }.distinct()
    val byId = itemsByIds(ids).associateBy { it.id.value }
    val released = ids.mapNotNull(byId::get)
    val groups = LinkedHashMap<MediaId, MutableList<MediaItem>>()
    for (item in released) {
        val key = (item as? Episode)?.showId ?: item.id
        if (key in groups || groups.size < limit) groups.getOrPut(key) { mutableListOf() } += item
    }
    val showIds = groups.filterValues { it.first() is Episode }.keys
    val shows = itemsByIds(showIds.map { it.value }).associateBy { it.id }
    val unfinished = entries(groups.filterKeys { it in showIds }.values.flatten()).filter { it.watchState?.completed != true }
        .groupingBy { (it.item as Episode).showId }.eachCount()
    val works = groups.map { (key, items) -> if (key in showIds) shows[key] else items.first() }.filterNotNull()
    return entries(works).map { entry -> if (entry.item.id in showIds) entry.copy(newEpisodes = unfinished[entry.item.id] ?: 0) else entry }
}

/**
 * New Episodes (HOME-12, D-72): each episode released within [HomeRules.NEW_EPISODES_DAYS] by its own air date, of a show the
 * viewer has started ([startedShows]) and not yet finished, newest first, at most [limit]. Every episode is its own entry, so a show
 * with three new episodes has three; a show being in Latest does not take them out. Nothing dated in the future, nothing without a date.
 */
internal fun Library.newEpisodeCards(startedShows: Set<MediaId>, limit: Int): List<LibraryEntry> {
    if (startedShows.isEmpty()) return emptyList()
    val today = Library.dateOf(now())
    val from = Library.dateOf(now() - HomeRules.NEW_EPISODES_DAYS * DAY_MS)
    val ids = queries.releasedEpisodes(from.toString(), today.toString(), (limit * LATEST_READ_FACTOR).toLong()).executeAsList()
        .filter { MediaId(it.show_id ?: return@filter false) in startedShows }.map { it.id }
    val byId = itemsByIds(ids).associateBy { it.id.value }
    return entries(ids.mapNotNull(byId::get)).filter { it.watchState?.completed != true }.take(limit)
}

/** How many cards stand side by side in a row of Home, whole, as it is laid out now: [posters], or [wide] ones. */
data class RowFits(val posters: Int, val wide: Int) {
    fun of(wide: Boolean): Int = (if (wide) this.wide else posters).coerceAtLeast(1)
}

/** How many released works Latest reads for each place in it, so that a show's several episodes still leave a full row. */
private const val LATEST_READ_FACTOR = 5

/**
 * The default Home screen, composed by fixed rules so it is useful on first launch with no configuration. One reading of the
 * library serves every row and the hero (PERF-05). Rows are judged in the order of their priority, the viewer's own first:
 * a work stands in at most two rows, and no two rows begin with the same four ([HomeRules.compose]). What is random elsewhere
 * is here a function of the profile and the day: the same library, viewer and day give the same Home, and the next day may differ.
 * Empty rows are omitted; the profile's layout then puts the rest in its order.
 */
fun Library.home(
    rowLimit: Int = 20,
    layout: HomeLayout = HomeLayout.decode(profileSetting(HomeLayout.KEY)),
    /** How many cards the page has room for side by side, where it knows: what Recently Added is filled up to. */
    fits: RowFits = RowFits(HomeRules.RECENTLY_ADDED_MINIMUM, HomeRules.RECENTLY_ADDED_MINIMUM),
): HomeFeed {
    val shown = layout.shown.toSet()
    fun wanted(section: HomeSection) = section in shown
    val viewer = activeProfile().value
    val time = now()
    val day = time / DAY_MS
    val seed = homeSeed(viewer, day)

    val continueWatching = continueWatching(rowLimit)
    val favorites = favorites()
    // One reading for every row that is a smart search: each used to read the library again (PERF-05).
    val reading = smartReading()
    val movies = reading.movies
    val shows = reading.shows
    val works = movies + shows

    // When each work was added, once: the order of Recently Added, the age of a hidden gem, what a new episode is.
    val dates = queries.datesAdded(null, null, null, -1).executeAsList()
    val addedAt = HashMap<MediaId, Long>(dates.size * 2)
    for (row in dates) (row.dated_at ?: row.seen_at)?.let { addedAt[MediaId(row.owner)] = it }
    // Over every date, not the newest few: many works copied together lately are still recent beside an older library.
    val datesSay = HomeRules.spread(dates.mapNotNull { it.dated_at }, dates.mapNotNull { it.seen_at })
    // Recently Added (HOME-13): every work whose date added (D-23, unchanged) is within the window, and where those are fewer
    // than the page has room for side by side ([fits]), the newest before it until the row is full. A work without a usable date
    // (none, zero, in the future: kept as no date) is never in it, however lately it was first seen.
    val since = time - HomeRules.RECENTLY_ADDED_DAYS * DAY_MS
    // Newest first already, equal dates in the query's order.
    val dated = dates.filter { row -> row.dated_at?.let { at -> at <= time } == true }
    val inWindow = dated.count { it.dated_at!! >= since }
    val choices = homeChoices()
    val fill = fits.of(wide = choices.cardsOf(HomeSection.RECENT.key) ?: HomeSection.RECENT.usuallyWide)
    // Without repeats, what a row above has is made up for, as in the other rows.
    val spare = if (choices.noRepeats) fill * HomeRules.SPARE else fill
    val recent = if (!datesSay) emptyList() else dated.take(maxOf(inWindow, spare)).map { it.owner }.let { order ->
        val items = itemsByIds(order).associateBy { it.id.value }
        entries(order.mapNotNull(items::get))
    }
    fun LibraryEntry.inWindow() = addedAt[item.id]?.let { it >= since } == true
    // The hero features the shows with something new; the row of New Episodes is the episodes themselves (D-72).
    val newEpisodes = if (datesSay) HomeRules.newEpisodes(shows, addedAt, time) else emptyList()
    val newEpisodeCards = newEpisodeCards(shows.filter { it.started }.mapTo(HashSet()) { it.item.id }, rowLimit)

    val franchises = franchises().map { it to collectionEntries(it) }
    val seriesOf = HashMap<MediaId, String>().also { map -> franchises.forEach { (franchise, members) -> members.forEach { map[it.item.id] = franchise.id } } }
    // HOME-10: what the profile's own viewing says it likes, from what was read above; nothing is read or sent for it.
    val taste = Taste.of(works, time, seriesOf::get)
    val seedWork = HomeRules.lastFinished(works)
    val unwatchedMovies = movies.filter { !it.watched }

    val candidates = mutableListOf<RowCandidate>()
    fun add(section: HomeSection, id: String, title: String, entries: List<LibraryEntry>, reason: String, seeAll: String? = null, minimum: Int = 1) {
        // Rows of suggestions keep apart from one another (AC-HOME-10-5); the viewer's own rows and the whole-library rows are what they are.
        val discovery = section in setOf(HomeSection.BECAUSE, HomeSection.READY, HomeSection.GEMS, HomeSection.GENRES)
        if (wanted(section)) candidates += RowCandidate(id, title, entries, reason, seeAll, minimum, discovery = discovery)
    }
    // The viewer's own rows first, then the library's: that is the order in which a work is given to a row.
    add(HomeSection.CONTINUE, "continue", "Continue Watching", continueWatching, "What you started and did not finish, and the next episode of shows you follow, latest first")
    add(
        HomeSection.NEW_EPISODES, "episodes", "New Episodes", newEpisodeCards,
        "Episodes of shows you have started, released in the last ${HomeRules.NEW_EPISODES_DAYS} days and not yet watched, newest first",
        minimum = 2,
    )
    add(HomeSection.FAVORITES, "favorites", "Favorites", favorites, "What you marked as a favorite, latest first")
    if (seedWork != null) {
        add(
            HomeSection.BECAUSE, "because", "Because you watched ${seedWork.item.title}", HomeRules.because(seedWork, works, seriesOf::get),
            "Not started, and with at least ${HomeRules.BECAUSE_GENRES} genres in common with ${seedWork.item.title}, which you finished last, or from its series",
            minimum = HomeRules.DISCOVERY_MINIMUM,
        )
    }
    add(HomeSection.UNSEEN_FAVORITES, "waiting", "Favorites Not Yet Watched", HomeRules.unwatchedFavorites(favorites), "Your favorites that you have not finished", minimum = HomeRules.DISCOVERY_MINIMUM)
    if (wanted(HomeSection.RECENT)) candidates += RowCandidate("recent", "Recently Added", recent, HomeRules.recentReason(0, recent.size), keepsItsContent = true)
    // Latest (HOME-09), one of Home's fixed rows: judged with Recently Added, and its start is kept, since its order is its meaning.
    // Like the library's other rows it waits for [HomeRules.DISCOVERY_MINIMUM] works: one dated film at the top of Home says nothing.
    if (wanted(HomeSection.LATEST)) {
        candidates += RowCandidate(
            "latest", "Latest", latest(rowLimit), "Films by their release date and episodes by their own air date, newest first",
            minimum = HomeRules.DISCOVERY_MINIMUM, keepsItsStart = true,
        )
    }
    // Where no rating is known (no provider asked, or nothing matched), nothing here is highly rated, and the row does not say so.
    val ratingsKnown = unwatchedMovies.any { it.metadata?.rating != null }
    add(
        HomeSection.READY, "unwatched", if (ratingsKnown) HomeSection.READY.title else "Unwatched Movies", unwatchedMovies.sortedByDescending { it.metadata?.rating ?: 0.0 },
        if (ratingsKnown) "Films you have not watched, the better rated tending to come first" else "Films you have not watched", "movies I haven't watched", minimum = 4,
    )
    add(
        HomeSection.GEMS, "gems", "Hidden Gems", HomeRules.hiddenGems(works, addedAt, time, seed),
        "Rated ${HomeRules.GEM_RATING} or higher, never played, and in your library for over ${HomeRules.GEM_DAYS} days, the better rated tending to come first", minimum = HomeRules.DISCOVERY_MINIMUM,
    )
    add(HomeSection.QUALITY, "quality", "Stunning in 4K HDR", reading.search("4k hdr").results, "Films and shows with a 4K HDR copy", "4k hdr", minimum = 4)
    // The same list the Collections page has (LIB-13): a franchise, or the server's collection that stands for it.
    val listed = if (wanted(HomeSection.COLLECTIONS) || homeChoices().rows.isNotEmpty()) listedCollections() else emptyList()
    val byFranchise = franchises.associate { (franchise, members) -> franchise.id to members }
    for (collection in listed) {
        val (members, reason) = when (collection) {
            is MediaCollection.Franchise -> byFranchise[collection.id].orEmpty() to "Films of one series, of which you have more than one"
            is MediaCollection.Server -> if (collection.franchise) collectionEntries(collection) to "A collection of ${collection.servers.joinToString(" and ")}" else continue
            else -> continue
        }
        add(HomeSection.COLLECTIONS, "franchise:${collection.id}", collection.name, members, reason, minimum = 2)
    }
    if (wanted(HomeSection.GENRES)) {
        val (genres, fromViewing) = HomeRules.genres(taste, movies, count = 4)
        for (genre in genres) {
            val inGenre = reading.search("$genre movies").results
            // What the taste matches best first, ties in the day's order; nothing the profile finished (AC-HOME-10-2).
            val ordered = taste.rank(inGenre, seriesOf::get) { dailyOrder(it, seed) }
            add(
                HomeSection.GENRES, "genre:$genre", genre, ordered,
                when {
                    genre !in fromViewing -> "One of the genres most of your films have, films you have not finished"
                    taste.finishedIn(genre) -> "A genre you have finished films or shows in, films you have not finished"
                    else -> "A genre you have started films or shows in, films you have not finished"
                },
                "$genre movies", minimum = 4,
            )
        }
    }
    if (shows.isNotEmpty()) add(HomeSection.SHOWS, "shows", "TV Shows", shows, "Every show in your library", "shows")
    add(HomeSection.WATCHED, "watched", "Recently Watched", HomeRules.recentlyWatched(works, time), "What you finished in the last ${HomeRules.WATCHED_DAYS} days, latest first", minimum = HomeRules.DISCOVERY_MINIMUM)
    if (movies.isNotEmpty()) add(HomeSection.MOVIES, "movies", "Movies", movies, "Every film in your library", "movies")

    // The profile's own layout (L): its sections in its order, those it hid left out. The hero is not a section.
    val rank = layout.shown.withIndex().associate { it.value to it.index }
    // Without repeats, each row is read further than it is shown: what a row above has is made up for (Beta 6, item 47).
    val read = if (choices.noRepeats) rowLimit * HomeRules.SPARE else rowLimit
    val arranged = HomeRules.compose(candidates, read, apart = !choices.noRepeats)
        .withIndex().sortedWith(compareBy({ HomeSection.of(it.value.id)?.let(rank::get) ?: Int.MAX_VALUE }, { it.index })).map { it.value }

    val week = time - Hero.ADDED_DAYS * DAY_MS
    val hero = Hero.select(
        HeroInputs(
            continuing = continueWatching,
            newEpisodes = newEpisodes,
            added = recent.filter { addedAt[it.item.id]?.let { at -> at >= week } == true },
            favorites = favorites,
            library = works,
            taste = taste,
            seriesOf = seriesOf::get,
        ),
        day, viewer,
    )
    val rows = customiseHome(arranged, layout, reading, read, listed, choices).let { if (choices.noRepeats) HomeRules.withoutRepeats(it, rowLimit, fill) { entry -> entry.inWindow() } else it }
        .map { row ->
            if (HomeSection.of(row.id) != HomeSection.RECENT) row
            else row.copy(reason = HomeRules.recentReason(row.entries.count { it.inWindow() }, row.entries.size))
        }
    genresOnHome.update { it + (viewer to rows.filter { it.id.startsWith("genre:") }.mapTo(HashSet()) { row -> row.title }) }
    return HomeFeed(hero, rows)
}
