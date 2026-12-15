package dev.reflux.library

import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaKind
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.StableIds

/** A group of works shown together. */
sealed interface MediaCollection {
    val id: String
    val name: String

    /** A franchise from the metadata provider, shown automatically once two of its movies are present. */
    data class Franchise(
        override val id: String,
        override val name: String,
        val artwork: Map<ArtworkKind, ArtworkLocator>,
        val presentCount: Int,
    ) : MediaCollection

    /** A list the user curates. */
    data class Manual(override val id: String, override val name: String) : MediaCollection

    /**
     * A saved rule, always current ("4k movies I haven't watched"). [query] is what is stored: a search an earlier version
     * kept as text, or a library page's view ([SmartRule]).
     */
    data class Smart(override val id: String, override val name: String, val query: String) : MediaCollection {
        val rule: SmartRule get() = SmartRule.decode(query)
    }
}

/** Franchises with at least two movies in the library, alphabetically. */
fun Library.franchises(): List<MediaCollection.Franchise> = queries.franchises().executeAsList().map { row ->
    MediaCollection.Franchise(
        id = row.id,
        name = row.name,
        artwork = buildMap {
            row.poster_url?.let { put(ArtworkKind.POSTER, ArtworkLocator.Remote(it)) }
            row.backdrop_url?.let { put(ArtworkKind.BACKDROP, ArtworkLocator.Remote(it)) }
        },
        presentCount = row.present.toInt(),
    )
}

/** The franchise a movie belongs to, if any. */
fun Library.franchiseOf(movieId: MediaId): MediaCollection.Franchise? {
    val row = queries.franchiseOf(movieId.value).executeAsOneOrNull() ?: return null
    return franchises().firstOrNull { it.id == row.id }
}

/**
 * What a smart collection asks for (LIB-10, D-24). It is kept in the collection's one text column: [Search] is the text an
 * earlier version stored, which is anything that does not start with [PREFIX]; [Saved] is a library page's view with the place
 * it was of, so the collection is what the page was, whenever it is opened.
 */
sealed interface SmartRule {
    /** A smart search in words ("movies I haven't watched"). */
    data class Search(val query: String) : SmartRule

    /** Filters and order of a page of [scope] (of [base] alone, where the page was only films or only shows). */
    data class Saved(val view: LibraryView, val scope: LibraryScope = LibraryScope.Unified, val base: MediaKind? = null) : SmartRule

    fun encode(): String = when (this) {
        is Search -> query
        is Saved -> buildList {
            add(PREFIX + view.encode())
            base?.let { add("base=" + it.name) }
            (scope as? LibraryScope.OfSource)?.let { add("scope=" + listOf(it.sourceId.value, it.section.orEmpty(), it.folder.orEmpty()).joinToString("|", transform = ::escaped)) }
        }.joinToString(";")
    }

    companion object {
        /** What a stored view starts with; no search a person wrote begins with it. */
        const val PREFIX = "view1:"

        fun decode(text: String): SmartRule {
            if (!text.startsWith(PREFIX)) return Search(text)
            val body = text.removePrefix(PREFIX)
            val fields = body.split(';').mapNotNull { field -> field.substringBefore('=').takeIf { '=' in field }?.let { it to field.substringAfter('=') } }.toMap()
            val scope = fields["scope"]?.split('|')?.map(::unescaped)?.takeIf { it.size == 3 && it[0].isNotEmpty() }
                ?.let { LibraryScope.OfSource(SourceId(it[0]), it[1].ifEmpty { null }, it[2].ifEmpty { null }) }
            return Saved(
                LibraryView.decode(body),
                scope ?: LibraryScope.Unified,
                fields["base"]?.let { enumOrNull<MediaKind>(it) }?.takeIf { it == MediaKind.MOVIE || it == MediaKind.SHOW },
            )
        }
    }
}

/** The active profile's collection called [id]; null for another profile's, or none. Every change by identity starts here. */
private fun Library.ownCollection(id: String): MediaCollection? =
    queries.userCollectionById(id, activeProfile().value).executeAsOneOrNull()?.let { row ->
        if (row.smart_query != null) MediaCollection.Smart(row.id, row.name, row.smart_query) else MediaCollection.Manual(row.id, row.name)
    }

/** The active profile's collection called [id], if it has one. */
fun Library.userCollection(id: String): MediaCollection? = ownCollection(id)

/** The active profile's own collections, oldest first. */
fun Library.userCollections(): List<MediaCollection> = queries.userCollections(activeProfile().value).executeAsList().map { row ->
    if (row.smart_query != null) MediaCollection.Smart(row.id, row.name, row.smart_query) else MediaCollection.Manual(row.id, row.name)
}

/** Creates a manual collection, or a smart one when [smartQuery] is given. Names need not be unique. */
fun Library.createCollection(name: String, smartQuery: String? = null): MediaCollection {
    val created = now()
    val profile = activeProfile().value
    val id = "c" + StableIds.hash("collection:$profile:$name:$created:${queries.userCollections(profile).executeAsList().size}")
    queries.insertUserCollection(id, name, smartQuery, created, profile)
    return if (smartQuery != null) MediaCollection.Smart(id, name, smartQuery) else MediaCollection.Manual(id, name)
}

/** A smart collection that keeps [rule]. */
fun Library.createSmartCollection(name: String, rule: SmartRule): MediaCollection.Smart = createCollection(name, rule.encode()) as MediaCollection.Smart

/** Renames the active profile's collection; false where it has none called [id] or [name] is empty. */
fun Library.renameCollection(id: String, name: String): Boolean {
    val clean = name.trim()
    if (clean.isEmpty() || ownCollection(id) == null) return false
    queries.renameUserCollection(clean, id, activeProfile().value)
    return true
}

/** Changes what a smart collection of the active profile asks for; false for a manual collection, or one that is not its. */
fun Library.setSmartRule(id: String, rule: SmartRule): Boolean {
    if (ownCollection(id) !is MediaCollection.Smart) return false
    queries.setUserCollectionSmartQuery(rule.encode(), id, activeProfile().value)
    return true
}

/** Deletes the active profile's collection and its list. The works, their files and their watch state are not touched. */
fun Library.deleteCollection(id: String): Boolean = database.transactionWithResult {
    val profile = activeProfile().value
    if (ownCollection(id) == null) return@transactionWithResult false
    queries.deleteUserCollectionItems(id, profile)
    queries.deleteUserCollection(id, profile)
    true
}

/** Adds [itemId] last; false where the active profile has no manual collection [id]. Already in it, it stays where it is. */
fun Library.addToCollection(id: String, itemId: MediaId): Boolean = database.transactionWithResult {
    if (ownCollection(id) !is MediaCollection.Manual) return@transactionWithResult false
    val profile = activeProfile().value
    val last = queries.userCollectionItems(id, profile).executeAsList().maxOfOrNull { it.added_at }
    // After every one there is, even in the same instant: the order of a collection is the order it was made in.
    queries.addToUserCollection(itemId = itemId.value, addedAt = maxOf(now(), (last ?: Long.MIN_VALUE) + 1), collectionId = id, profile = profile)
    true
}

fun Library.removeFromCollection(id: String, itemId: MediaId): Boolean = database.transactionWithResult {
    if (ownCollection(id) == null) return@transactionWithResult false
    queries.removeFromUserCollection(id, itemId.value, activeProfile().value)
    true
}

/** The manual collections of the active profile that hold [itemId]. */
fun Library.collectionsHolding(itemId: MediaId): Set<String> {
    val profile = activeProfile().value
    return userCollections().filterIsInstance<MediaCollection.Manual>()
        .filter { collection -> queries.userCollectionItemIds(collection.id, profile).executeAsList().contains(itemId.value) }
        .mapTo(LinkedHashSet()) { it.id }
}

/** Every work a manual collection of the active profile holds, in its order, whether or not it is in the library now. */
fun Library.collectionMemberIds(id: String): List<MediaId> =
    queries.userCollectionItemIds(id, activeProfile().value).executeAsList().map { MediaId(it) }

/**
 * [itemId] moved [by] places in a manual collection (−1 earlier, +1 later), kept inside it. The order is the order the works were
 * added in, so this writes those moments again, strictly one after the other; nothing else about a membership changes.
 * False where it cannot move: not its collection, not in it, or already at that end.
 */
fun Library.moveInCollection(id: String, itemId: MediaId, by: Int): Boolean = database.transactionWithResult {
    if (ownCollection(id) !is MediaCollection.Manual) return@transactionWithResult false
    val profile = activeProfile().value
    val items = queries.userCollectionItems(id, profile).executeAsList()
    val from = items.indexOfFirst { it.item_id == itemId.value }
    val to = (from + by).coerceIn(0, items.lastIndex.coerceAtLeast(0))
    if (from < 0 || from == to) return@transactionWithResult false
    val order = items.map { it.item_id }.toMutableList().apply { add(to, removeAt(from)) }
    val last = maxOf(now(), items.maxOf { it.added_at })
    order.forEachIndexed { index, item -> queries.setUserCollectionItemAddedAt(last - (order.size - 1 - index), id, item, profile) }
    true
}

/** What deleting a collection took away, to put it back (UX-06). */
class CollectionSnapshot internal constructor(
    internal val collection: MediaCollection,
    internal val profile: String,
    internal val createdAt: Long,
    internal val items: List<String>,
)

/** [id] as it is now, with its works in order; null where the active profile has no such collection. */
fun Library.snapshotCollection(id: String): CollectionSnapshot? {
    val collection = ownCollection(id) ?: return null
    val profile = activeProfile().value
    val row = queries.userCollectionById(id, profile).executeAsOne()
    return CollectionSnapshot(collection, profile, row.created_at, queries.userCollectionItemIds(id, profile).executeAsList())
}

/** Puts back a deleted collection as it was: its name, rule, works and order. Not into another profile, nor over one that exists. */
fun Library.restoreCollection(snapshot: CollectionSnapshot): Boolean = database.transactionWithResult {
    val profile = activeProfile().value
    if (snapshot.profile != profile || queries.userCollectionById(snapshot.collection.id, profile).executeAsOneOrNull() != null) return@transactionWithResult false
    val smart = (snapshot.collection as? MediaCollection.Smart)?.query
    queries.insertUserCollection(snapshot.collection.id, snapshot.collection.name, smart, snapshot.createdAt, profile)
    snapshot.items.forEachIndexed { index, item ->
        queries.addToUserCollection(itemId = item, addedAt = snapshot.createdAt + index, collectionId = snapshot.collection.id, profile = profile)
    }
    true
}

/** The works in a collection, in the collection's natural order. Missing works are skipped; another profile's collection has none. */
fun Library.collectionEntries(collection: MediaCollection): List<LibraryEntry> = when (collection) {
    is MediaCollection.Franchise -> entries(queries.franchiseMovies(collection.id).executeAsList().map { it.toModel() })
    is MediaCollection.Manual -> {
        val ids = queries.userCollectionItemIds(collection.id, activeProfile().value).executeAsList().let { all -> outOfView(all).let { gone -> all.filter { it !in gone } } }
        val items = itemsByIds(ids).associateBy { it.id.value }
        entries(ids.mapNotNull { items[it] })
    }
    is MediaCollection.Smart -> when {
        ownCollection(collection.id) == null -> emptyList()
        else -> when (val rule = collection.rule) {
            is SmartRule.Search -> smartSearch(rule.query, SMART_LIMIT).results
            is SmartRule.Saved -> smartWorks(rule).map { it.entry }
        }
    }
}

/** The works a smart [rule] asks for now, in the order it asks for. A newly added work that fits is among them. */
fun Library.smartWorks(rule: SmartRule): List<LibraryWork> = when (rule) {
    is SmartRule.Saved -> {
        val works = libraryWorks(rule.scope, rule.base)
        val shown = rule.view.of(works).works.map { it.item.id }
        val byId = works.associateBy { it.entry.item.id }
        shown.mapNotNull { byId[it] }
    }
    is SmartRule.Search -> {
        val found = smartSearch(rule.query, SMART_LIMIT).results.map { it.item.id }
        val byId = libraryWorks().associateBy { it.entry.item.id }
        found.mapNotNull { byId[it] }
    }
}

private const val SMART_LIMIT = 10_000

/** A collection with what a list of them says of it: how many works it holds now, and up to four posters. */
data class CollectionSummary(val collection: MediaCollection, val count: Int, val covers: List<ArtworkLocator>)

/**
 * Every collection the active profile has, to be listed (LIB-08): the franchises Reflux found, then its own. [count] is of works
 * there are now, not of those it once held. One reading of the library serves every smart one.
 */
fun Library.collectionSummaries(): List<CollectionSummary> {
    val cache = HashMap<Pair<LibraryScope, MediaKind?>, List<LibraryWork>>()
    fun works(scope: LibraryScope, base: MediaKind?) = cache.getOrPut(scope to base) { libraryWorks(scope, base) }
    fun covers(entries: List<LibraryEntry>) = entries.mapNotNull { it.artwork[ArtworkKind.POSTER] }.take(4)
    val franchises = franchises().map { franchise ->
        CollectionSummary(franchise, franchise.presentCount, covers(collectionEntries(franchise)).ifEmpty { listOfNotNull(franchise.artwork[ArtworkKind.POSTER]) })
    }
    val own = userCollections().map { collection ->
        val entries = when (collection) {
            is MediaCollection.Smart -> when (val rule = collection.rule) {
                is SmartRule.Saved -> rule.view.of(works(rule.scope, rule.base)).works
                is SmartRule.Search -> collectionEntries(collection)
            }
            else -> collectionEntries(collection)
        }
        CollectionSummary(collection, entries.size, covers(entries))
    }
    return franchises + own
}
