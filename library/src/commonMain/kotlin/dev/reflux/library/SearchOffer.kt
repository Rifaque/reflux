package dev.reflux.library

import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.Movie
import dev.reflux.core.model.Show

/** What a viewer's finished works suggest (SEARCH-02): a person, a decade or a genre. */
enum class SuggestionKind { PERSON, DECADE, GENRE }

/** A suggestion, with why it is offered and the words that ask it. */
data class SuggestedSearch(val title: String, val reason: String, val query: String, val kind: SuggestionKind)

/** A genre of three works or more, how many, and the pictures of its best-rated work that has any. */
data class GenreOffer(val name: String, val count: Int, val poster: ArtworkLocator?, val wide: ArtworkLocator?)

/** What the idle Search page offers from the library: suggestions, and every genre of [MIN_GENRE_WORKS] works or more, the biggest first. */
data class SearchOffer(val suggestions: List<SuggestedSearch>, val genres: List<GenreOffer>)

/** Finished works a person, decade or genre needs before it is suggested: one is an accident, two is a taste. */
const val MIN_FINISHED = 2

/** Works a genre needs to be offered at all: fewer are left to search. */
const val MIN_GENRE_WORKS = 3

/** How many suggestions are offered, and at most how many of one kind. */
const val SUGGESTIONS = 3
private const val SUGGESTIONS_OF_A_KIND = 2

/** The suggestions are chosen among this many of the best. */
private const val SUGGESTION_POOL = 9

/** The genres with most films, which Home has a row for. */
private const val HOME_GENRE_ROWS = 4

/** Films a genre needs for Home to show its row. */
private const val HOME_GENRE_MINIMUM = 4

/**
 * What the idle page offers, from this one reading of the library and nothing more (SEARCH-01, SEARCH-02), within the films
 * ([movies]) and the shows ([shows]) the page is looking at:
 *
 * - **Suggestions** are people, decades and genres in which the viewer has finished at least [MIN_FINISHED] works and has
 *   more to watch, each with its reason ("You watched 3 of 7"). A profile that has finished nothing has none. A genre Home
 *   already has a row for is left out, so that Search does not say again what Home shows. The ones finished most come first,
 *   and the day turns which of the best are offered: the same day gives the same ones.
 * - **Genres** are those of at least [MIN_GENRE_WORKS] works (the rest are left to search), the biggest first, each with the
 *   picture of its best-rated work that has one.
 *
 * Each suggestion is asked of the same reading before it is offered, so none leads to nothing.
 */
fun SmartReading.searchOffer(movies: Boolean = true, shows: Boolean = true, onHome: Set<String> = homeGenreRows(this.movies)): SearchOffer {
    val entries = buildList {
        if (movies) addAll(this@searchOffer.movies)
        if (shows) addAll(this@searchOffer.shows)
    }
    val byGenre = entries.flatMap { entry -> entry.metadata?.genres.orEmpty().distinct().map { it to entry } }.groupBy({ it.first }, { it.second })
    val genres = byGenre.filterValues { it.size >= MIN_GENRE_WORKS }.entries
        .sortedWith(compareByDescending<Map.Entry<String, List<LibraryEntry>>> { it.value.size }.thenBy { it.key })
        .map { (name, works) ->
            val cover = works.filter { it.artwork[ArtworkKind.POSTER] != null || it.artwork[ArtworkKind.BACKDROP] != null }
                .maxWithOrNull(compareBy<LibraryEntry> { it.metadata?.rating ?: 0.0 }.thenByDescending { it.item.id.value })
            GenreOffer(name, works.size, cover?.artwork?.get(ArtworkKind.POSTER), cover?.artwork?.get(ArtworkKind.BACKDROP))
        }
    return SearchOffer(suggestions(entries, byGenre, onHome), genres)
}

private fun SmartReading.suggestions(entries: List<LibraryEntry>, byGenre: Map<String, List<LibraryEntry>>, onHome: Set<String>): List<SuggestedSearch> {
    if (entries.count { it.watched } < MIN_FINISHED) return emptyList()
    val found = mutableListOf<Pair<SuggestedSearch, Int>>()
    fun offer(kind: SuggestionKind, title: String, query: String, works: List<LibraryEntry>) {
        val done = works.count { it.watched }
        if (done >= MIN_FINISHED && works.size > done) found += SuggestedSearch(title, "You watched $done of ${works.size}", query, kind) to done
    }
    val byPerson = entries.flatMap { entry -> peopleOf(entry.item.id).filter { ' ' in it.trim() }.map { it to entry } }.groupBy({ it.first }, { it.second })
    for ((name, works) in byPerson) offer(SuggestionKind.PERSON, name, name, works)
    val byDecade = entries.mapNotNull { entry -> yearOf(entry.item)?.let { it / 10 * 10 to entry } }.groupBy({ it.first }, { it.second })
    for ((decade, works) in byDecade) offer(SuggestionKind.DECADE, "The ${decade}s", "${decade}s", works)
    for ((name, works) in byGenre) if (name !in onHome && works.size >= MIN_GENRE_WORKS) offer(SuggestionKind.GENRE, name, name.lowercase(), works)

    val shown = entries.mapTo(HashSet()) { it.item.id }
    val pool = found.sortedWith(compareByDescending<Pair<SuggestedSearch, Int>> { it.second }.thenBy { it.first.kind }.thenBy { it.first.title })
        .map { it.first }.asSequence()
        // Asked of the reading itself: what a suggestion promises is what choosing it finds. Only as many as are needed are asked.
        .filter { suggestion -> search(suggestion.query, limit = Int.MAX_VALUE).results.any { it.item.id in shown } }
        .take(SUGGESTION_POOL).toList()
    if (pool.size <= SUGGESTIONS) return pool
    val kept = mutableListOf<SuggestedSearch>()
    for (one in turn(pool, day, viewer)) if (kept.count { it.kind == one.kind } < SUGGESTIONS_OF_A_KIND) kept += one
    return kept.take(SUGGESTIONS)
}

/**
 * [pool] begun at a place that depends on the [day] and on who is [viewer], and on nothing else: the same day gives the same
 * order, the next day another start, and two profiles do not begin in step.
 */
fun <T> turn(pool: List<T>, day: Long, viewer: String): List<T> {
    if (pool.isEmpty()) return pool
    val start = (day + viewer.fold(0L) { hash, char -> hash * 31 + char.code }).mod(pool.size.toLong()).toInt()
    return pool.drop(start) + pool.take(start)
}

/**
 * The genres Home would make a row for, by Home's own rule ([HomeRules.genres]: those of what was finished first, then the
 * library's most common), each with at least [HOME_GENRE_MINIMUM] films. Used only before Home has been made for the profile;
 * after that [Library.genresOnHome] says what it did show, as Home may leave a row out among the others.
 */
fun homeGenreRows(movies: List<LibraryEntry>): Set<String> {
    val count = movies.flatMap { it.metadata?.genres.orEmpty() }.groupingBy { it }.eachCount()
    return HomeRules.genres(movies.filter { it.watched }, movies, count = HOME_GENRE_ROWS).first.filter { (count[it] ?: 0) >= HOME_GENRE_MINIMUM }.toSet()
}

/** The genre rows Home last showed the active profile, or by its rule when Home has not been made since Reflux opened. */
fun Library.genresOnHome(reading: SmartReading): Set<String> = genresOnHome.value[activeProfile().value] ?: homeGenreRows(reading.movies)
