package dev.reflux.ui.state

import androidx.compose.runtime.Immutable
import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.Episode
import dev.reflux.core.model.Movie
import dev.reflux.core.model.Show
import dev.reflux.library.Library
import dev.reflux.library.LibraryEntry
import dev.reflux.library.genresOnHome
import dev.reflux.library.searchOffer
import dev.reflux.library.profileSetting
import dev.reflux.library.setProfileSetting

/**
 * What Search looks in (B-057): everything, or movies or shows alone. A filter, kept apart from suggestions: it narrows
 * whatever is asked, typed or chosen, and the counts beside every shortcut.
 */
enum class SearchScope(val label: String) {
    ALL("All"),
    MOVIES("Movies"),
    SHOWS("Shows"),
    ;

    /** Whether [entry] is in this scope: an episode belongs to Shows. */
    fun admits(entry: LibraryEntry): Boolean = when (this) {
        ALL -> true
        MOVIES -> entry.item is Movie
        SHOWS -> entry.item is Show || entry.item is Episode
    }
}

/**
 * A suggestion from what this viewer has finished (SEARCH-02): a person, a decade or a genre they have watched works in and
 * have more of to watch, with the reason it is offered. [query] is what choosing it asks, in words the parser understands.
 */
@Immutable
data class SearchSuggestion(val title: String, val reason: String, val query: String, val kind: dev.reflux.library.SuggestionKind)

/** A genre of the library with three works or more, how many, and a picture of one of them (SEARCH-02). */
@Immutable
data class GenreFind(val name: String, val count: Int, val poster: ArtworkLocator? = null, val wide: ArtworkLocator? = null)

/**
 * What the idle Search page offers (SEARCH-02): what was searched before, a few suggestions Home does not show, and the genres.
 * [genres] are the first of them, with pictures; [moreGenres] are the rest, one tap on "All genres" away.
 */
@Immutable
data class SearchDiscovery(
    val suggestions: List<SearchSuggestion>,
    val genres: List<GenreFind>,
    val recent: List<String>,
    val moreGenres: List<GenreFind> = emptyList(),
) {
    val isEmpty: Boolean get() = suggestions.isEmpty() && genres.isEmpty() && recent.isEmpty()
}

/** One section of results: a kind, its heading where there are several kinds, and its cards. */
@Immutable
data class SearchSection(val heading: String?, val cards: List<MediaCard>)

/**
 * The idle page, worked out from the library itself within [scope] from one reading of it (SEARCH-01, SEARCH-02): what
 * [searchOffer] makes of it, the first genres with their pictures, and the rest a tap on "All genres" away.
 */
internal fun Library.searchDiscovery(scope: SearchScope): SearchDiscovery {
    val reading = smartReading()
    val offer = reading.searchOffer(movies = scope != SearchScope.SHOWS, shows = scope != SearchScope.MOVIES, onHome = genresOnHome(reading))
    val genres = offer.genres.map { GenreFind(it.name, it.count, it.poster, it.wide) }
    return SearchDiscovery(
        offer.suggestions.map { SearchSuggestion(it.title, it.reason, it.query, it.kind) },
        genres.take(FIRST_GENRES), recentSearches(), genres.drop(FIRST_GENRES),
    )
}

/** This profile's recent searches on this device, newest first (B-057). Never sent anywhere. */
internal fun Library.recentSearches(): List<String> =
    profileSetting(RECENT_SEARCHES)?.lines()?.filter { it.isNotBlank() }.orEmpty()

/** Puts [query] first among the recent searches, once, keeping [MAX_RECENT]. */
internal fun Library.rememberSearch(query: String) {
    val clean = query.trim().takeIf { it.length >= 2 } ?: return
    val next = (listOf(clean) + recentSearches().filterNot { it.equals(clean, ignoreCase = true) }).take(MAX_RECENT)
    setProfileSetting(RECENT_SEARCHES, next.joinToString("\n"))
}

internal fun Library.forgetSearches() = setProfileSetting(RECENT_SEARCHES, null)

/** Results in sections by kind, headed only when there is more than one (B-057). */
internal fun searchSections(cards: List<MediaCard>, scope: SearchScope): List<SearchSection> {
    val admitted = cards.filter { scope.admits(it.entry) }
    val movies = admitted.filter { it.entry.item is Movie }
    val shows = admitted.filter { it.entry.item is Show }
    val episodes = admitted.filter { it.entry.item is Episode }
    val groups = listOf("Movies" to movies, "Shows" to shows, "Episodes" to episodes).filter { it.second.isNotEmpty() }
    return if (groups.size <= 1) listOf(SearchSection(null, admitted)) else groups.map { (heading, list) -> SearchSection(heading, list) }
}

private const val RECENT_SEARCHES = "recent_searches"
internal const val MAX_RECENT = 6

/** The genres with pictures on the idle page; the rest are one tap on "All genres" away. */
internal const val FIRST_GENRES = 6

