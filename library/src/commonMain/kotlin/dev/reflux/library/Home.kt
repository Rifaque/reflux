package dev.reflux.library

import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.MediaKind
import dev.reflux.core.model.Movie
import dev.reflux.core.model.Show

/**
 * The kinds of row Home has (RC 1 Part 2, L): each can be shown or hidden and put in an order, per profile, and nothing else.
 * A kind is one row, or for [COLLECTIONS] and [GENRES] the rows of that kind together. [key] is what a row's id starts with.
 */
enum class HomeSection(val key: String, val title: String) {
    CONTINUE("continue", "Continue Watching"),
    RECENT("recent", "Recently Added"),
    FAVORITES("favorites", "Favorites"),
    READY("unwatched", "Ready to Watch"),
    QUALITY("quality", "Stunning in 4K HDR"),
    COLLECTIONS("franchise", "Collections"),
    SHOWS("shows", "TV Shows"),
    GENRES("genre", "Genres"),
    MOVIES("movies", "Movies"),
    ;

    companion object {
        fun of(rowId: String): HomeSection? = entries.firstOrNull { it.key == rowId.substringBefore(':') }
    }
}

/**
 * Which of Home's sections a profile shows, in what order (RC 1 Part 2, L). Every section is always in [order], once; a
 * section that a newer Reflux adds and a stored layout does not name goes where it is by default, shown.
 */
data class HomeLayout(val order: List<HomeSection> = HomeSection.entries, val hidden: Set<HomeSection> = emptySet()) {
    val isDefault: Boolean get() = this == DEFAULT
    val shown: List<HomeSection> get() = order.filter { it !in hidden }

    fun encode(): String = "v1;" + order.joinToString(",") { (if (it in hidden) "-" else "") + it.key }

    fun toggled(section: HomeSection): HomeLayout = copy(hidden = if (section in hidden) hidden - section else hidden + section)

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

        fun decode(text: String?): HomeLayout {
            if (text.isNullOrBlank() || !text.startsWith("v1;")) return DEFAULT
            val named = text.removePrefix("v1;").split(',').mapNotNull { part ->
                val key = part.removePrefix("-")
                HomeSection.entries.firstOrNull { it.key == key }?.let { it to part.startsWith("-") }
            }.distinctBy { it.first }
            // A section the stored layout does not name (added later) keeps its default place, after the one before it.
            val order = named.map { it.first }.toMutableList()
            HomeSection.entries.forEachIndexed { index, section ->
                if (section !in order) {
                    val before = HomeSection.entries.take(index).lastOrNull { it in order }
                    order.add(if (before == null) 0 else order.indexOf(before) + 1, section)
                }
            }
            return HomeLayout(order, named.filter { it.second }.map { it.first }.toSet())
        }
    }
}

/** One row of the Home screen. [seeAll] is a smart search that shows the complete row, when meaningful. */
data class HomeRow(
    val id: String,
    val title: String,
    val entries: List<LibraryEntry>,
    val seeAll: String? = null,
    /** Wide cards or poster cards where the profile chose (HOME-03); null for the row's usual. */
    val wide: Boolean? = null,
)

data class HomeFeed(
    /** The work featured at the top of Home, with a backdrop. Null for an empty or artless library. */
    val featured: LibraryEntry?,
    val rows: List<HomeRow>,
    /**
     * The hero's suggestions (RC 1 Part 2, K): [featured] first, then others from the library, each once. Empty when nothing
     * is featured.
     */
    val suggestions: List<LibraryEntry> = listOfNotNull(featured),
)

/**
 * The default Home screen, composed by fixed rules so it is useful on first launch with no configuration:
 * what to continue, what is new, the user's favorites, standout picture quality, franchises, and the
 * library's strongest genres. Empty rows are omitted; rows never repeat their whole content.
 */
fun Library.home(rowLimit: Int = 20, session: Long = 0, layout: HomeLayout = HomeLayout.decode(profileSetting(HomeLayout.KEY))): HomeFeed {
    val rows = mutableListOf<HomeRow>()
    fun add(id: String, title: String, entries: List<LibraryEntry>, seeAll: String? = null, minimum: Int = 1) {
        if (entries.size >= minimum) rows += HomeRow(id, title, entries.take(rowLimit), seeAll)
    }
    val continueWatching = continueWatching(rowLimit)
    add("continue", "Continue Watching", continueWatching)
    val recent = recentlyAdded(rowLimit)
    add("recent", "Recently Added", recent)
    add("favorites", "Favorites", favorites())

    // One reading for every row that is a smart search: each used to read the library again (PERF-05).
    val reading = smartReading()
    val movies = reading.movies
    val shows = reading.shows
    val unwatchedMovies = movies.filter { !it.watched }
    add("unwatched", "Ready to Watch", unwatchedMovies.sortedByDescending { it.metadata?.rating ?: 0.0 }, "movies I haven't watched", minimum = 4)
    add("quality", "Stunning in 4K HDR", reading.search("4k hdr").results, "4k hdr", minimum = 4)
    franchises().forEach { franchise ->
        add("franchise:${franchise.id}", franchise.name, collectionEntries(franchise), minimum = 2)
    }
    if (shows.isNotEmpty()) add("shows", "TV Shows", shows, "shows")
    for (genre in topGenres(movies, count = 4)) {
        add("genre:$genre", genre, reading.search("$genre movies").results, "$genre movies", minimum = 4)
    }
    if (movies.isNotEmpty()) add("movies", "Movies", movies, "movies")

    val featured = Featured.choose(continueWatching, movies + shows, day = now() / DAY_MS, viewer = activeProfile().value)
    // The profile's own layout (L): its sections in its order, those it hid left out. The hero is not a section.
    val rank = layout.shown.withIndex().associate { it.value to it.index }
    val arranged = rows.filter { HomeSection.of(it.id)?.let(rank::containsKey) ?: true }
        .withIndex().sortedWith(compareBy({ HomeSection.of(it.value.id)?.let(rank::get) ?: Int.MAX_VALUE }, { it.index })).map { it.value }
    return HomeFeed(featured, customiseHome(arranged, layout, reading, rowLimit), Featured.suggestions(featured, movies + shows, session, viewer = activeProfile().value))
}

private const val DAY_MS = 86_400_000L

/**
 * What Home features at its top (B-014; DECISIONS.md, 2026-11-20, "The featured hero"), by rules that can be said in a
 * sentence and never alphabetically:
 * 1. **What the viewer is in the middle of**, the most recent first, so the hero's main action is the one most wanted.
 * 2. Otherwise **one of the library's best unwatched films and shows**: those with a backdrop, the [POOL] highest rated
 *    (ties by identity, never by title), one chosen for the day and the viewer, so it stays put through the day and
 *    changes from one day to the next, and two profiles do not see the same pick.
 * 3. With nothing unwatched, the same from everything with a backdrop. Without any backdrop, nothing is featured.
 * In each, works that can be played now come before works whose source is away.
 * Deterministic: the same library, day and viewer give the same work. It reads only what Home has already loaded.
 */
internal object Featured {
    const val POOL = 12

    fun choose(continuing: List<LibraryEntry>, candidates: List<LibraryEntry>, day: Long, viewer: String): LibraryEntry? {
        // What can be played now first, everywhere: a featured work whose source is away offers nothing to press (B-062).
        val ready = { entry: LibraryEntry -> entry.availability == dev.reflux.core.model.Availability.AVAILABLE }
        (continuing.firstOrNull { it.featurable() && ready(it) } ?: continuing.firstOrNull { it.featurable() })?.let { return it }
        val withArt = candidates.filter { it.featurable() && (it.item is Movie || it.item is Show) }.let { all -> all.filter(ready).ifEmpty { all } }
        val pool = withArt.filter { !it.watched }.ifEmpty { withArt }
        if (pool.isEmpty()) return null
        val best = pool.sortedWith(compareByDescending<LibraryEntry> { it.metadata?.rating ?: 0.0 }.thenBy { it.item.id.value }).take(POOL)
        return best[((stableHash("$viewer:$day") % best.size) + best.size) % best.size]
    }

    /** How many works the hero shows at most, the featured one included. */
    const val SUGGESTIONS = 10

    /**
     * The hero's suggestions (RC 1 Part 2, K; DECISIONS.md, 2026-12-05, "Home's hero suggestions"): [featured] first, so
     * Home opens where [choose] says, then up to [SUGGESTIONS] − 1 others: films and shows with a backdrop, playable now
     * before away, unwatched before watched, from the best rated [POOL] × 2, in an order shuffled once for [session] and
     * [viewer], so it is the same all session and another the next. Each work once, so none follows itself.
     */
    fun suggestions(featured: LibraryEntry?, candidates: List<LibraryEntry>, session: Long, viewer: String): List<LibraryEntry> {
        featured ?: return emptyList()
        val ready = { entry: LibraryEntry -> entry.availability == dev.reflux.core.model.Availability.AVAILABLE }
        val others = candidates.filter { it.featurable() && (it.item is Movie || it.item is Show) && it.item.id != featured.item.id }
            .distinctBy { it.item.id }
            .sortedWith(
                compareByDescending<LibraryEntry> { ready(it) }.thenBy { it.watched }
                    .thenByDescending { it.metadata?.rating ?: 0.0 }.thenBy { it.item.id.value },
            )
            .take(POOL * 2)
        val seed = stableHash("$viewer:$session")
        val shuffled = others.shuffled(kotlin.random.Random(seed))
        return listOf(featured) + shuffled.take(SUGGESTIONS - 1)
    }

    private fun LibraryEntry.featurable(): Boolean =
        artwork.containsKey(ArtworkKind.BACKDROP) && (item is Movie || item is Show || item.kind == MediaKind.EPISODE)

    /** A hash that is the same on every platform and run (unlike [String.hashCode] promises nothing about). */
    private fun stableHash(text: String): Int = text.fold(0x811C9DC5.toInt()) { hash, char -> (hash xor char.code) * 0x01000193 }
}

/** Genres with the most movies, ties broken alphabetically. */
private fun topGenres(movies: List<LibraryEntry>, count: Int): List<String> =
    movies.flatMap { it.metadata?.genres.orEmpty() }
        .groupingBy { it }.eachCount()
        .entries.sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        .take(count).map { it.key }
