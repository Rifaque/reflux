package dev.reflux.ui.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.MediaId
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
import dev.reflux.library.addToCollection
import dev.reflux.library.collectionEntries
import dev.reflux.library.collectionMemberIds
import dev.reflux.library.collectionSummaries
import dev.reflux.library.collectionsHolding
import dev.reflux.library.createCollection
import dev.reflux.library.createSmartCollection
import dev.reflux.library.deleteCollection
import dev.reflux.library.franchises
import dev.reflux.library.libraryView
import dev.reflux.library.libraryWorks
import dev.reflux.library.moveInCollection
import dev.reflux.library.placeName
import dev.reflux.library.removeFromCollection
import dev.reflux.library.renameCollection
import dev.reflux.library.restoreCollection
import dev.reflux.library.setSmartRule
import dev.reflux.library.snapshotCollection
import dev.reflux.library.sourceLibraries
import dev.reflux.library.userCollection
import dev.reflux.library.userCollections
import dev.reflux.library.userSources
import kotlinx.coroutines.Job

/** What is open over the page to choose or name a collection (LIB-09, LIB-10). */
internal sealed interface CollectionDialog {
    /** Which collections [itemId] (called [title]) is in, with the way to a new one. */
    data class AddTo(val itemId: MediaId, val title: String) : CollectionDialog

    /** Naming a new, empty collection; [thenAdd] is put in it as it is made. */
    data class New(val thenAdd: MediaId? = null) : CollectionDialog

    /** Naming what a page was looked at as, to keep it ([suggestion] is a name that says it). */
    data class SaveView(val rule: SmartRule.Saved, val suggestion: String) : CollectionDialog
}

/** What the Collections page lists: the collections of the open profile and the franchises Reflux found. */
internal class CollectionsModel(val summaries: List<CollectionSummary>) {
    val own: List<CollectionSummary> = summaries.filter { it.collection !is MediaCollection.Franchise }
    val franchises: List<CollectionSummary> = summaries.filter { it.collection is MediaCollection.Franchise }
}

internal fun Library.collectionsModel() = CollectionsModel(collectionSummaries())

/** What one collection's page reads: the works as a library page has them, and what says how the collection is made. */
internal class CollectionModel(
    val collection: MediaCollection,
    val page: LibraryPageModel,
    /** For a smart collection, what it asks for; null for the others. */
    val rule: SmartRule?,
    /** A manual collection's works in its own order, as cards. */
    val ordered: List<MediaCard>,
    /** What every source and library is called, for saying a rule in words. */
    val names: Map<LibraryPlace, String>,
    /** What the place a saved view was of is called, or null where it was the whole library. */
    val scopeName: String?,
) {
    /** Franchises are Reflux's: they are not renamed, arranged or deleted. */
    val manageable: Boolean get() = collection !is MediaCollection.Franchise
}

internal fun pageKeyOf(collectionId: String) = "collection.$collectionId"

/**
 * A smart collection's page is its rule: what is changed on it is what the collection asks for, and is kept there (LIB-10). True
 * where [page] is such a page and was kept so; any other page is kept as the profile's own way of looking at it.
 */
internal fun Library.keepsViewAsRule(page: String, view: LibraryView): Boolean {
    if (!page.startsWith("collection.")) return false
    val id = page.removePrefix("collection.")
    val rule = (userCollection(id) as? MediaCollection.Smart)?.rule as? SmartRule.Saved ?: return false
    return setSmartRule(id, rule.copy(view = view))
}

/** [id] as it is for the open profile, or a franchise; null where there is none (it was deleted, or is another profile's). */
internal fun Library.collectionModel(id: String): CollectionModel? {
    val collection: MediaCollection = userCollection(id) ?: franchises().firstOrNull { it.id == id } ?: return null
    val rule = (collection as? MediaCollection.Smart)?.rule
    val key = pageKeyOf(id)
    val names = userSources().flatMap { source ->
        listOf(LibraryPlace(source.id) to source.displayName) + sourceLibraries(source.id).map { LibraryPlace(source.id, it.id) to "${it.name} · ${source.displayName}" }
    }.toMap()
    val saved = rule as? SmartRule.Saved
    val all = libraryWorks(saved?.scope ?: LibraryScope.Unified, saved?.base)
    val members = if (saved != null) null else collectionEntries(collection).mapTo(HashSet()) { it.item.id }
    val works = if (members == null) all else all.filter { it.entry.item.id in members }
    val mixed = works.any { it.entry.item.kind == MediaKind.SHOW } && works.any { it.entry.item.kind == MediaKind.MOVIE }
    val cards = cards(works.map { it.entry }).map { if (mixed) it.sayingItsKind() else it }
    val model = LibraryPageModel(
        works = works,
        cards = cards.associateBy { it.id },
        placeNames = if (saved?.scope.let { it == null || it == LibraryScope.Unified }) names else emptyMap(),
        view = saved?.view ?: libraryView(key),
    )
    val byId = cards.associateBy { it.id }
    val ordered = if (collection is MediaCollection.Manual) collectionMemberIds(id).mapNotNull { byId[it] } else emptyList()
    return CollectionModel(collection, model, rule, ordered, names, (saved?.scope as? LibraryScope.OfSource)?.let { scopeName(it) })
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
    val page = remember(id) { LibraryPage(this, pageKeyOf(id)).also { it.saves = false } }
    val loaded by pageState("collection", id) { collectionModel(id)?.let { Loaded(it) } ?: Loaded(null) }
    val model = loaded?.model
    if (model != null && page.model !== model.page) page.model = model.page
    return CollectionPageState(page, model, loaded != null && model == null)
}

private class Loaded(val model: CollectionModel?)

// What a viewer does with collections, each shown at once, kept for the open profile, and said in a word -------------------------

private const val NOT_SAVED = "That couldn't be saved. Try again."

/** Makes a manual collection called [name], with [add] in it where given; [then] is told, on the main thread, what was made. */
internal fun AppState.makeCollection(name: String, add: MediaId? = null, then: (MediaCollection) -> Unit = {}): Job = attempt(NOT_SAVED) {
    val clean = name.trim()
    if (clean.isEmpty()) return@attempt
    val made = read { createCollection(clean).also { if (add != null) addToCollection(it.id, add) } }
    invalidate()
    // A profile's first collection brings Collections into its navigation, unless it chose otherwise (D-83).
    loadPins()
    notify(if (add != null) "Added to $clean" else "Collection $clean made")
    then(made)
}

/** Keeps a page as it was looked at as a smart collection called [name]. */
internal fun AppState.saveViewAsCollection(name: String, rule: SmartRule.Saved): Job = attempt(NOT_SAVED) {
    val clean = name.trim()
    if (clean.isEmpty()) return@attempt
    val made = read { createSmartCollection(clean, rule) }
    invalidate()
    notify("Saved as the collection $clean", NoticeAction("Open") { navigator.open(Destination.Collection(made.id)) })
}

/** Puts [itemId] in, or takes it out of, a manual collection; taking out can be undone, back where it was. */
internal fun AppState.setInCollection(collection: MediaCollection, itemId: MediaId, member: Boolean): Job = attempt(NOT_SAVED) {
    val place = read { collectionMemberIds(collection.id).indexOf(itemId) }
    if (member) read { addToCollection(collection.id, itemId) } else read { removeFromCollection(collection.id, itemId) }
    invalidate()
    if (member) notify("Added to ${collection.name}")
    else notify("Removed from ${collection.name}", NoticeAction("Undo", undoes = true) {
        attempt(NOT_SAVED) {
            read {
                addToCollection(collection.id, itemId)
                val last = collectionMemberIds(collection.id).lastIndex
                if (place in 0 until last) moveInCollection(collection.id, itemId, place - last)
            }
            invalidate()
            notify("Back in ${collection.name}")
        }
    })
}

/** [itemId] one place earlier or later in a manual collection. */
internal fun AppState.moveInCollection(collection: MediaCollection, itemId: MediaId, by: Int): Job = attempt(NOT_SAVED) {
    read { moveInCollection(collection.id, itemId, by) }
    invalidate()
}

internal fun AppState.renameCollection(collection: MediaCollection, name: String): Job = attempt(NOT_SAVED) {
    if (read { renameCollection(collection.id, name) }) invalidate()
}

/** What it asks for, for a smart collection: the page's own controls are the way to change it. */
internal fun AppState.changeRule(collection: MediaCollection, rule: SmartRule): Job = attempt(NOT_SAVED) {
    if (read { setSmartRule(collection.id, rule) }) invalidate()
}

/**
 * Deletes a collection and its list, and nothing else: no file, no watch state, no other profile. It can be undone for as long as
 * the notice shows, which puts it back as it was.
 */
internal fun AppState.removeCollection(collection: MediaCollection, then: () -> Unit = {}): Job = attempt(NOT_SAVED) {
    val kept = read { snapshotCollection(collection.id) } ?: return@attempt
    if (!read { deleteCollection(collection.id) }) return@attempt
    invalidate()
    loadPins()
    then()
    notify("Deleted the collection ${collection.name}", NoticeAction("Undo", undoes = true) {
        attempt(NOT_SAVED) {
            read { restoreCollection(kept) }
            invalidate()
            notify("${collection.name} is back")
        }
    })
}

/** The manual collections of the open profile, and which of them hold [itemId]. */
internal class Membership(val collections: List<MediaCollection>, val holding: Set<String>)

internal fun Library.membership(itemId: MediaId): Membership =
    Membership(userCollections().filterIsInstance<MediaCollection.Manual>(), collectionsHolding(itemId))

// Words ---------------------------------------------------------------------------------------------------------------------------

/** What kind of collection it is, in one or two words. */
internal val MediaCollection.kindWord: String get() = when (this) {
    is MediaCollection.Franchise -> "Franchise"
    is MediaCollection.Manual -> "Collection"
    is MediaCollection.Smart -> "Smart collection"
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
    }
    return "$by, ${direction(sort, descending).replaceFirstChar { it.lowercase() }}"
}

private fun joined(parts: List<String>): String = if (parts.size <= 1) parts.joinToString() else parts.dropLast(1).joinToString(", ") + " or " + parts.last()

/**
 * What a smart collection asks for, in the words a viewer would say it in, one rule to a line (AC-LIB-10): the films or shows, where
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

/** A name for a saved view that says what it is: the filters in force, or the page's own name. */
internal fun nameForView(rule: SmartRule.Saved, names: Map<LibraryPlace, String>): String {
    val view = rule.view
    val parts = buildList {
        addAll(view.genres.sorted())
        addAll(view.decades.sorted().map { "${it}s" })
        addAll(view.watched.sorted().map { watchedWords(it) })
        if (view.favorites) add("Favorites")
        addAll(view.resolutions.sorted().map { resolutionWords(it) })
        if (view.hdr) add("HDR")
        addAll(view.places.mapNotNull { names[it]?.substringBefore(" · ") })
    }
    val kind = when (rule.base ?: view.kind) { MediaKind.MOVIE -> "Films"; MediaKind.SHOW -> "Shows"; else -> "Titles" }
    return (parts.take(3) + kind).joinToString(" ").take(60)
}
