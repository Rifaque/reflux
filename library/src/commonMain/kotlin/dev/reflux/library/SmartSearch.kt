package dev.reflux.library

import dev.reflux.core.model.Episode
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
data class SmartSearchResult(val query: SmartQuery, val results: List<LibraryEntry>)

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
    private val catalog by lazy { library.catalogFacts() }
    private val facts by lazy { search.facts(catalog) }

    /** As [Library.smartSearch]. */
    fun search(query: String, limit: Int = 100): SmartSearchResult {
        val parsed = SmartQueryParser.parse(query, catalog.vocabulary, library.thisYear())
        if (!parsed.structured) return SmartSearchResult(parsed, library.search(query, limit))
        val kinds = parsed.kinds.ifEmpty { setOf(MediaKind.MOVIE, MediaKind.SHOW) }
        val candidates = buildList {
            if (MediaKind.MOVIE in kinds) addAll(movies)
            if (MediaKind.SHOW in kinds) addAll(shows)
            if (MediaKind.EPISODE in kinds) addAll(episodes)
        }
        return SmartSearchResult(parsed, search.evaluate(parsed, candidates, limit, facts))
    }
}

/** What smart search knows of the library whoever is watching: it changes only when the library does ([Library.catalogFacts]). */
internal class CatalogFacts(
    val genres: Map<String, Set<String>>,
    val people: Map<String, Set<String>>,
    val runtime: Map<String, Int>,
    val heights: Map<String, Int>,
    val ranges: Map<String, Set<DynamicRange>>,
    /** Each show's episodes. */
    val episodes: Map<String, List<String>>,
) {
    val vocabulary = SearchVocabulary(genres = genres.values.flatten().toSet(), people = people.values.flatten().toSet())
}

/** Evaluates [SmartQuery]s against the library's movies and shows (and episodes when asked for). */
internal class SmartSearch(database: RefluxDatabase, private val profile: () -> dev.reflux.core.model.ProfileId) {
    private val queries = database.libraryQueries

    /** Filters [candidates] (already display-ready entries) by [query]; ranks by title text when present. */
    fun evaluate(query: SmartQuery, candidates: List<LibraryEntry>, limit: Int, facts: Facts): List<LibraryEntry> {
        val filtered = candidates.filter { entry -> query.matches(facts.document(entry)) }
        if (query.text.isBlank()) return filtered.take(limit)
        val titles by lazy { candidates.associate { it.item.id to it.item.title } }
        val documents = filtered.map { entry ->
            val item = entry.item
            val showTitle = (item as? Episode)?.let { titles[it.showId] }
            SearchDocument(item.id, item.kind, item.title, yearOf(item), listOfNotNull(entry.metadata?.originalTitle, showTitle))
        }
        val byId = filtered.associateBy { it.item.id }
        return SearchMatcher.search(query.text, documents, limit).mapNotNull { byId[it.document.id] }
    }

    /** [catalog], and what the active profile has watched of it. */
    class Facts(private val catalog: CatalogFacts, private val episodesWatched: Map<String, Pair<Int, Int>>) {
        fun document(entry: LibraryEntry): SmartDocument {
            val id = entry.item.id.value
            val state = entry.watchState
            val (watchedEpisodes, totalEpisodes) = episodesWatched[id] ?: (0 to 0)
            val isShow = entry.item.kind == MediaKind.SHOW
            return SmartDocument(
                kind = entry.item.kind,
                genres = catalog.genres[id].orEmpty(),
                people = catalog.people[id].orEmpty(),
                year = yearOf(entry.item),
                runtimeMinutes = entry.metadata?.runtimeMinutes ?: catalog.runtime[id],
                maxHeight = catalog.heights[id],
                dynamicRanges = catalog.ranges[id].orEmpty(),
                watched = if (isShow) totalEpisodes > 0 && watchedEpisodes == totalEpisodes else state?.completed == true,
                inProgress = if (isShow) watchedEpisodes in 1 until totalEpisodes else state?.inProgress == true,
                favorite = entry.favorite,
            )
        }
    }

    fun facts(catalog: CatalogFacts): Facts {
        val watched = queries.allWatchStates(profile().value).executeAsList().filter { it.completed != 0L }.map { it.item_id }.toSet()
        return Facts(catalog, catalog.episodes.mapValues { (_, list) -> list.count { it in watched } to list.size })
    }

    fun catalogFacts(): CatalogFacts {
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
            genres = queries.metadataFacts().executeAsList().associate { it.item_id to it.genres.lines().filter(String::isNotBlank).toSet() },
            people = queries.creditNames().executeAsList().groupBy({ it.item_id }, { it.name }).mapValues { it.value.toSet() },
            runtime = runtime,
            heights = heights,
            ranges = ranges,
            episodes = queries.presentPlayables(null, null).executeAsList().filter { it.kind == MediaKind.EPISODE.name }.groupBy({ it.show_id!! }, { it.id }),
        )
    }
}

private fun yearOf(item: MediaItem): Int? = when (item) {
    is Movie -> item.year
    is Show -> item.year
    is Episode -> item.airDate?.year
    else -> null
}
