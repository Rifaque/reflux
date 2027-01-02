package dev.reflux.library

import dev.reflux.core.identify.TitleText
import dev.reflux.core.model.Episode
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaItem
import dev.reflux.core.model.MediaKind
import dev.reflux.core.model.Movie
import dev.reflux.core.model.Show
import dev.reflux.core.playback.DynamicRange
import dev.reflux.core.playback.VideoStream
import dev.reflux.core.search.SearchDocument
import dev.reflux.core.search.SearchMatcher
import dev.reflux.core.search.SearchVocabulary
import dev.reflux.core.search.SmartDocument
import dev.reflux.core.search.SmartQuery
import dev.reflux.core.search.SmartQueryParser
import dev.reflux.core.search.matches
import dev.reflux.library.db.RefluxDatabase

/** Results of a smart search together with how the query was understood (for UI chips). */
data class SmartSearchResult(
    val query: SmartQuery,
    val results: List<LibraryEntry>,
    /** For a work found by something other than its title, by what ("Original title: Dark", "With Christopher Nolan"); by work. */
    val foundBy: Map<MediaId, String> = emptyMap(),
)

/**
 * One reading of the library for as many smart searches as a page asks (PERF-05, SEARCH-01): Home asks five and Search's
 * opening page eight, and each used to read every film, show, copy, genre and credit again. On a phone with a small library
 * that was about a second a search, and nearly all of the wait for Home. What is read is read once, when first needed, so
 * every answer of one reading agrees with the others. Not for keeping: a page makes a new one each time it is read.
 */
class SmartReading internal constructor(private val library: Library, private val search: SmartSearch) {
    val movies: List<LibraryEntry> by lazy { library.movies() }
    val shows: List<LibraryEntry> by lazy { library.shows() }
    private val episodes: List<LibraryEntry> by lazy { library.episodeEntries() }
    internal val now: Long = library.now()
    private val catalog by lazy { library.catalogFacts() }

    /** As [Library.smartSearch]. */
    fun search(query: String, limit: Int = 100): SmartSearchResult {
        val parsed = SmartQueryParser.parse(query, catalog.vocabulary, library.thisYear())
        if (!parsed.structured) {
            val (titles, foundBy) = library.searchFinding(query, limit)
            val person = catalog.surnameOf(query) ?: return SmartSearchResult(parsed, titles, foundBy)
            // A surname that is one person's in the library finds their works, after every work whose title the words are.
            val known = titles.mapTo(HashSet()) { it.item.id }
            val theirs = (movies + shows).filter { person in catalog.people[it.item.id.value].orEmpty() && it.item.id !in known }
                .sortedWith(compareBy({ TitleText.sortKey(it.item.title) }, { it.item.id.value })).take((limit - titles.size).coerceAtLeast(0))
            return SmartSearchResult(parsed, titles + theirs, foundBy + theirs.associate { it.item.id to "With $person" })
        }
        val kinds = parsed.kinds.ifEmpty { setOf(MediaKind.MOVIE, MediaKind.SHOW) }
        val candidates = buildList {
            if (MediaKind.MOVIE in kinds) addAll(movies)
            if (MediaKind.SHOW in kinds) addAll(shows)
            if (MediaKind.EPISODE in kinds) addAll(episodes)
        }
        return search.evaluate(parsed, candidates, limit, catalog).let { SmartSearchResult(parsed, it.first, it.second) }
    }

    /** Whole days since the epoch by the library's clock: what "the same day" is for what is offered by the day. */
    val day: Long get() = library.now() / 86_400_000L

    /** Who is watching, as a name that is the same for the same profile. */
    val viewer: String get() = library.activeProfile().value

    /** The full names of the people credited on [id], as the library knows them. */
    fun peopleOf(id: MediaId): Set<String> = catalog.people[id.value].orEmpty()
}

/** What smart search knows of the library whoever is watching: it changes only when the library does ([Library.catalogFacts]). */
internal class CatalogFacts(
    /** Every genre a present film or show has, whoever said so: a provider, or a server its own. */
    genres: Set<String>,
    val people: Map<String, Set<String>>,
    val runtime: Map<String, Int>,
    val heights: Map<String, Int>,
    val ranges: Map<String, Set<DynamicRange>>,
) {
    val vocabulary = SearchVocabulary(genres = genres, people = people.values.flatten().toSet())

    /** Each surname that belongs to exactly one person of the library, by its comparison key. */
    private val surnames: Map<String, String> by lazy {
        vocabulary.people.filter { ' ' in it.trim() }
            .groupBy { TitleText.key(it).substringAfterLast(' ') }
            .mapNotNull { (surname, names) -> names.singleOrNull()?.let { surname to it } }.toMap()
    }

    /** The one person whose surname [query] is, when it is nothing but that. */
    fun surnameOf(query: String): String? = TitleText.key(query).takeIf { it.length >= 3 && ' ' !in it }?.let { surnames[it] }
}

/** Evaluates [SmartQuery]s against the library's movies and shows (and episodes when asked for). */
internal class SmartSearch(database: RefluxDatabase) {
    private val queries = database.libraryQueries

    /** Filters [candidates] (already display-ready entries) by [query]; ranks by title text when present. */
    fun evaluate(query: SmartQuery, candidates: List<LibraryEntry>, limit: Int, facts: CatalogFacts): Pair<List<LibraryEntry>, Map<MediaId, String>> {
        val filtered = candidates.filter { entry -> query.matches(document(entry, facts)) }
        if (query.text.isBlank()) return filtered.take(limit) to emptyMap()
        val titles by lazy { candidates.associate { it.item.id to it.item.title } }
        val documents = filtered.map { entry ->
            val item = entry.item
            val showTitle = (item as? Episode)?.let { titles[it.showId] }
            val original = entry.metadata?.originalTitle?.takeIf { it.isNotEmpty() && it != item.title }
            SearchDocument(item.id, item.kind, item.title, yearOf(item), listOfNotNull(original, showTitle), listOfNotNull(original?.let { "Original title" }))
        }
        val byId = filtered.associateBy { it.item.id }
        val hits = SearchMatcher.search(query.text, documents, limit)
        return hits.mapNotNull { byId[it.document.id] } to hits.mapNotNull { hit -> hit.foundBy?.let { hit.document.id to it } }.toMap()
    }

    /** What is known of a work: what its entry says, as every page shows it, and what is read once for the whole library. */
    private fun document(entry: LibraryEntry, catalog: CatalogFacts): SmartDocument {
        val id = entry.item.id.value
        return SmartDocument(
            kind = entry.item.kind,
            genres = entry.metadata?.genres.orEmpty().toSet(),
            people = catalog.people[id].orEmpty(),
            year = yearOf(entry.item),
            runtimeMinutes = entry.metadata?.runtimeMinutes ?: catalog.runtime[id],
            maxHeight = catalog.heights[id],
            dynamicRanges = catalog.ranges[id].orEmpty(),
            watched = entry.watched,
            inProgress = entry.started,
            favorite = entry.favorite,
        )
    }

    /** [genres] are those of the films and shows there are, as resolved ([Library.resolvedMetadata]). */
    fun catalogFacts(genres: Set<String>): CatalogFacts {
        val heights = mutableMapOf<String, Int>()
        val ranges = mutableMapOf<String, MutableSet<DynamicRange>>()
        val runtime = mutableMapOf<String, Int>()
        for (row in queries.versionFacts().executeAsList()) {
            val height = VideoStream(width = row.width?.toInt(), height = row.height?.toInt()).nominalHeight
            val range = enumOrNull<DynamicRange>(row.dynamic_range)
            // Show-level facts aggregate their episodes' versions.
            for (owner in listOfNotNull(row.item_id, row.show_id)) {
                if (height != null) heights[owner] = maxOf(heights[owner] ?: 0, height)
                if (range != null) ranges.getOrPut(owner) { mutableSetOf() } += range
            }
            row.duration_ms?.let { if (row.item_id !in runtime) runtime[row.item_id] = (it / 60_000).toInt() }
        }
        return CatalogFacts(
            genres = genres,
            people = queries.creditNames().executeAsList().groupBy({ it.item_id }, { it.name }).mapValues { it.value.toSet() },
            runtime = runtime,
            heights = heights,
            ranges = ranges,
        )
    }
}

internal fun yearOf(item: MediaItem): Int? = when (item) {
    is Movie -> item.year
    is Show -> item.year
    is Episode -> item.airDate?.year
    else -> null
}
