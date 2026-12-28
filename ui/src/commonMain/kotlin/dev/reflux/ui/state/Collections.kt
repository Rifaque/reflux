package dev.reflux.ui.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import dev.reflux.core.model.MediaKind
import dev.reflux.library.CollectionSummary
import dev.reflux.library.Library
import dev.reflux.library.LibraryPlace
import dev.reflux.library.LibraryScope
import dev.reflux.library.LibrarySort
import dev.reflux.library.LibraryView
import dev.reflux.library.MediaCollection
import dev.reflux.library.Resolution
import dev.reflux.library.SmartRule
import dev.reflux.library.WatchedFilter
import dev.reflux.library.collection
import dev.reflux.library.collectionEntries
import dev.reflux.library.collectionSummaries
import dev.reflux.library.deleteCollection
import dev.reflux.library.libraryView
import dev.reflux.library.libraryWorks
import dev.reflux.library.of
import dev.reflux.library.placeName
import dev.reflux.library.restoreCollection
import dev.reflux.library.snapshotCollection
import dev.reflux.library.sourceLibraries
import dev.reflux.library.userSources
import kotlinx.coroutines.Job

/** The kinds of source that keep collections of their own, by [dev.reflux.library.SourceRecord.type]. */
private val COLLECTING_SOURCES = setOf("jellyfin", "plex")

/** What the Collections page lists (LIB-13): the servers' and Reflux's together, then those made in an earlier version. */
internal class CollectionsModel(
    val summaries: List<CollectionSummary>,
    /** What the servers that can keep collections are called, for saying that they have none. */
    val servers: List<String>,
    /** The same collections as a library page has its works, for its order, its filters and its search. */
    val page: LibraryPageModel,
) {
    val listed: List<CollectionSummary> = summaries.filter { it.collection is MediaCollection.Server || it.collection is MediaCollection.Franchise }
    val earlier: List<CollectionSummary> = summaries - listed.toSet()

    /** A server is connected and none of its collections is listed. */
    val serversHaveNone: Boolean get() = servers.isNotEmpty() && listed.none { it.collection is MediaCollection.Server }
}

internal const val COLLECTIONS_PAGE = "collections"

internal fun Library.collectionsModel(): CollectionsModel {
    val summaries = collectionSummaries()
    val page = LibraryPageModel(summaries.map { it.work }, emptyMap(), everyPlaceNamed(), libraryView(COLLECTIONS_PAGE), collections = true)
    return CollectionsModel(summaries, userSources().filter { it.type in COLLECTING_SOURCES }.map { it.displayName }, page)
}

/** What every source and library is called. */
private fun Library.everyPlaceNamed(): Map<LibraryPlace, String> = userSources().flatMap { source ->
    listOf(LibraryPlace(source.id) to source.displayName) + sourceLibraries(source.id).map { LibraryPlace(source.id, it.id) to "${it.name} · ${source.displayName}" }
}.toMap()

/** The Collections page's list with how it is looked at; the model is null while it is read. */
@Composable
internal fun AppState.collectionsPage(): Pair<LibraryPage, CollectionsModel?> {
    val page = remember { LibraryPage(this, COLLECTIONS_PAGE) }
    val loaded by pageState("collections") { collectionsModel() }
    if (page.model !== loaded?.page) page.model = loaded?.page
    return page to loaded
}

/** What one collection's page reads: the works as a library page has them, and what says what the collection is. */
internal class CollectionModel(
    val collection: MediaCollection,
    val page: LibraryPageModel,
    /** For a smart collection made in an earlier version, what it asks for; null for the others. */
    val rule: SmartRule?,
    /** What every source and library is called, for saying a rule in words. */
    val names: Map<LibraryPlace, String>,
    /** What the place a saved view was of is called, or null where it was the whole library. */
    val scopeName: String?,
) {
    /** Made in an earlier version: it can be removed (AC-LIB-13-6). The others are the server's and Reflux's to keep. */
    val removable: Boolean get() = collection is MediaCollection.Manual || collection is MediaCollection.Smart
}

internal fun pageKeyOf(collectionId: String) = "collection.$collectionId"

/** [id] as it is for the open profile; null where there is none (it was removed, or is nothing this profile sees). */
internal fun Library.collectionModel(id: String): CollectionModel? {
    val collection = collection(id) ?: return null
    val rule = (collection as? MediaCollection.Smart)?.rule
    val key = pageKeyOf(id)
    val names = everyPlaceNamed()
    val saved = rule as? SmartRule.Saved
    val all = libraryWorks(saved?.scope ?: LibraryScope.Unified, saved?.base)
    val works = if (saved != null) {
        val asked = saved.view.of(all).works.mapTo(HashSet()) { it.item.id }
        all.filter { it.entry.item.id in asked }
    } else {
        val members = collectionEntries(collection).mapTo(HashSet()) { it.item.id }
        all.filter { it.entry.item.id in members }
    }
    val mixed = works.any { it.entry.item.kind == MediaKind.SHOW } && works.any { it.entry.item.kind == MediaKind.MOVIE }
    val cards = cards(works.map { it.entry }).map { if (mixed) it.sayingItsKind() else it }
    // How this profile looks at the page; a saved view starts in its own order. Looking at it another way changes no rule.
    val view = libraryView(key).let { if (it == LibraryView() && saved != null) LibraryView(sort = saved.view.sort, descending = saved.view.descending) else it }
    val model = LibraryPageModel(
        works = works,
        cards = cards.associateBy { it.id },
        placeNames = if (saved?.scope.let { it == null || it == LibraryScope.Unified }) names else emptyMap(),
        view = view,
    )
    return CollectionModel(collection, model, rule, names, (saved?.scope as? LibraryScope.OfSource)?.let { scopeName(it) })
}

private fun Library.scopeName(scope: LibraryScope.OfSource): String? {
    val place = placeName(scope) ?: return null
    val source = source(scope.sourceId)?.displayName
    return if (source == null || source == place) place else "$place · $source"
}

/** A collection's page: the page the standard grid is drawn from, with what the collection is. Null while it is read. */
internal class CollectionPageState(val page: LibraryPage, val model: CollectionModel?, /** The read is done, and found none. */ val gone: Boolean)

@Composable
internal fun AppState.collectionPage(id: String): CollectionPageState {
    val page = remember(id) { LibraryPage(this, pageKeyOf(id)) }
    val loaded by pageState("collection", id) { collectionModel(id)?.let { Loaded(it) } ?: Loaded(null) }
    val model = loaded?.model
    if (model != null && page.model !== model.page) page.model = model.page
    return CollectionPageState(page, model, loaded != null && model == null)
}

private class Loaded(val model: CollectionModel?)

/**
 * Removes a collection made in an earlier version, and nothing else: no file, no watch state, no other profile. It can be
 * undone for as long as the notice shows, which puts it back as it was.
 */
internal fun AppState.removeCollection(collection: MediaCollection, then: () -> Unit = {}): Job = attempt(NOT_SAVED) {
    val kept = read { snapshotCollection(collection.id) } ?: return@attempt
    if (!read { deleteCollection(collection.id) }) return@attempt
    invalidate()
    loadPins()
    then()
    notify("Removed the collection ${collection.name}", NoticeAction("Undo", undoes = true) {
        attempt(NOT_SAVED) {
            read { restoreCollection(kept) }
            invalidate()
            notify("${collection.name} is back")
        }
    })
}

private const val NOT_SAVED = "That couldn't be saved. Try again."

// Words ---------------------------------------------------------------------------------------------------------------------------

/** Where a collection comes from, as a card and its page say it (LIB-13). */
internal val MediaCollection.origin: String get() = when (this) {
    is MediaCollection.Server -> servers.joinToString(" and ")
    is MediaCollection.Franchise -> "By Reflux"
    is MediaCollection.Manual, is MediaCollection.Smart -> "Made in an earlier version"
}

internal fun titlesCount(count: Int): String = if (count == 1) "1 title" else "$count titles"

/** The words for a saved view's order. */
internal fun sortWords(sort: LibrarySort, descending: Boolean, shows: Boolean = false): String {
    val by = when (sort) {
        LibrarySort.TITLE -> "title"
        LibrarySort.YEAR -> "year"
        LibrarySort.ADDED -> if (shows) "latest episode added" else "date added"
        LibrarySort.RATING -> "rating"
        LibrarySort.RUNTIME -> "running time"
        LibrarySort.PLAYED -> "last watched"
        LibrarySort.SIZE -> "number of titles"
    }
    return "$by, ${direction(sort, descending).replaceFirstChar { it.lowercase() }}"
}

private fun joined(parts: List<String>): String = if (parts.size <= 1) parts.joinToString() else parts.dropLast(1).joinToString(", ") + " or " + parts.last()

/**
 * What a smart collection asks for, in the words a viewer would say it in, one rule to a line: the films or shows, where
 * from, each kind of filter, and the order. [names] and [scopeName] say the places.
 */
internal fun SmartRule.inWords(names: Map<LibraryPlace, String>, scopeName: String?): List<String> = when (this) {
    is SmartRule.Search -> listOf("Everything that matches “$query”")
    is SmartRule.Saved -> buildList {
        val kind = base ?: view.kind
        add(when (kind) { MediaKind.MOVIE -> "Films"; MediaKind.SHOW -> "TV shows"; else -> "Films and shows" } + if (scope is LibraryScope.OfSource) " in ${scopeName ?: "a place that is gone"}" else "")
        if (view.genres.isNotEmpty()) add("Genre: " + joined(view.genres.sorted()))
        if (view.decades.isNotEmpty()) add("From the " + joined(view.decades.sorted().map { "${it}s" }))
        if (view.watched.isNotEmpty()) add(joined(view.watched.sorted().map { watchedWords(it) }))
        if (view.favorites) add("Favorites")
        if (view.resolutions.isNotEmpty()) add("Picture: " + joined(view.resolutions.sorted().map { resolutionWords(it) }))
        if (view.hdr) add("HDR")
        if (view.places.isNotEmpty()) add("From " + joined(view.places.map { names[it] ?: "a library that is gone" }))
        add("Ordered by " + sortWords(view.sort, view.descending, kind == MediaKind.SHOW))
    }
}

private fun watchedWords(state: WatchedFilter) = when (state) {
    WatchedFilter.UNWATCHED -> "Unwatched"
    WatchedFilter.STARTED -> "In progress"
    WatchedFilter.WATCHED -> "Watched"
}

private fun resolutionWords(resolution: Resolution) = when (resolution) {
    Resolution.UHD -> "4K"
    Resolution.HD1080 -> "1080p"
    Resolution.HD720 -> "720p"
    Resolution.SD -> "SD"
}
