package dev.reflux.library

import dev.reflux.core.identify.TitleText
import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaKind
import dev.reflux.core.model.MediaLocation
import dev.reflux.core.model.Movie
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.StableIds
import dev.reflux.core.source.CatalogCollection
import dev.reflux.core.source.CatalogEntry

/**
 * A group of works shown together. There are two origins (LIB-13): a server's own, and what Reflux derives from a franchise
 * where no server's collection says the same. [Manual] and [Smart] were made in an earlier version; they are read and can be
 * removed, and nothing makes or changes one any more.
 */
sealed interface MediaCollection {
    val id: String
    val name: String

    /**
     * A collection one server keeps, or several keep alike (AC-LIB-13-4). [members] are its works in the library, in the
     * first server's order; [servers] are what those servers are called. [ids] are every name it has had here: of each
     * server's collection in it, and of a franchise it stands for, so a row or a page made for one still finds it.
     */
    data class Server(
        override val id: String,
        override val name: String,
        val servers: List<String>,
        val artwork: Map<ArtworkKind, ArtworkLocator>,
        val members: List<MediaId>,
        val ids: Set<String>,
        /** Whether it stands where a franchise of Reflux's would (Home shows it in that franchise's place). */
        val franchise: Boolean,
    ) : MediaCollection

    /** A franchise from the metadata provider, shown automatically once two of its movies are present. */
    data class Franchise(
        override val id: String,
        override val name: String,
        val artwork: Map<ArtworkKind, ArtworkLocator>,
        val presentCount: Int,
    ) : MediaCollection

    /** A list made in an earlier version. */
    data class Manual(override val id: String, override val name: String) : MediaCollection

    /**
     * A rule saved in an earlier version, always current ("4k movies I haven't watched"). [query] is what is stored: a search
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

/**
 * The collections there are to show, alphabetically (AC-LIB-13-2 to 13-4): the servers' own, those that are alike as one,
 * and a franchise of two or more films present where no server's collection says the same: one of its name, or one that holds
 * all those films and is at least half made of them. A larger mixed set that merely contains them does not stand for it.
 */
fun Library.listedCollections(): List<MediaCollection> {
    val servers = serverCollections().filter { it.works.isNotEmpty() }
    val covered = HashMap<Int, MutableSet<String>>()
    val shown = franchises().filter { franchise ->
        val films = collectionEntries(franchise).mapTo(HashSet()) { it.item.id }
        val key = nameKey(franchise.name)
        val cover = servers.indexOfFirst { key in it.names }.takeIf { it >= 0 }
            ?: servers.indices.filter { servers[it].works.containsAll(films) && films.size * 2 >= servers[it].works.size }.minByOrNull { servers[it].works.size }
        if (cover != null) covered.getOrPut(cover) { LinkedHashSet() } += franchise.id
        cover == null
    }
    val listed = servers.mapIndexed { index, group -> group.shown(covered[index].orEmpty()) }
    return (listed + shown).sortedWith(compareBy<MediaCollection> { TitleText.sortKey(it.name) }.thenBy { it.name }.thenBy { it.id })
}

/** One server collection, or several that are alike, while they are put together. */
private class Group(
    val name: String,
    val names: Set<String>,
    val servers: Set<String>,
    val artwork: Map<ArtworkKind, ArtworkLocator>,
    val works: Set<MediaId>,
    val ids: Set<String>,
    /** The first source it comes from, in the sources' order: its name, picture and order are the ones shown. */
    val rank: Int,
) {
    fun shown(franchises: Set<String> = emptySet()) =
        MediaCollection.Server(ids.first(), name, servers.toList(), artwork, works.toList(), ids + franchises, franchises.isNotEmpty())
}

/**
 * The server collections the active profile may be told of: of sources it sees that are in the unified library, with the
 * works of them that are. Two with the same name and a work in common, or with exactly the same works, are one. One with no
 * work here stays alone and is not listed; its own page, reached from before it emptied, says that it has nothing.
 */
private fun Library.serverCollections(): List<Group> {
    val sources = visibleSources().filter { it.included }.withIndex().associate { it.value.id.value to (it.index to it.value) }
    val stored = queries.sourceCollections().executeAsList().filter { it.source_id in sources }
    if (stored.isEmpty()) return emptyList()
    val present = (queries.presentMovies(null, null, null).executeAsList() + queries.presentShows(null, null, null).executeAsList()).mapTo(HashSet()) { it.id }
    val works = queries.sourceCollectionWorks().executeAsList()
        .mapNotNull { row -> row.work?.takeIf { it in present }?.let { (row.source_id to row.collection_key) to MediaId(it) } }
        .groupBy({ it.first }, { it.second })
    val raw = stored.mapNotNull { row ->
        val members = works[row.source_id to row.collection_key].orEmpty().toSet()
        val (rank, source) = sources.getValue(row.source_id)
        Group(
            row.name, setOf(nameKey(row.name)), setOf(source.displayName),
            row.artwork?.let { mapOf(ArtworkKind.POSTER to ArtworkLocator.SourceFile(MediaLocation(source.id, it))) }.orEmpty(),
            members, setOf(serverCollectionId(row.source_id, row.collection_key)), rank,
        )
    }.sortedWith(compareBy<Group> { it.rank }.thenBy { it.name }.thenBy { it.ids.first() })
    val groups = mutableListOf<Group>()
    for (collection in raw) {
        var merged = collection
        // Joined, it may be like one it was not like before.
        while (true) {
            if (merged.works.isEmpty()) break
            val other = groups.firstOrNull { it.works == merged.works || (it.names.any(merged.names::contains) && it.works.any(merged.works::contains)) } ?: break
            groups.remove(other)
            val (first, second) = if (other.rank <= merged.rank) other to merged else merged to other
            merged = Group(
                first.name, first.names + second.names, first.servers + second.servers, first.artwork.ifEmpty { second.artwork },
                first.works + second.works, first.ids + second.ids, first.rank,
            )
        }
        groups += merged
    }
    return groups
}

/** Whether a source the active profile sees has a collection stored. */
internal fun Library.hasServerCollections(): Boolean {
    val sources = visibleSources().filter { it.included }.mapTo(HashSet()) { it.id.value }
    return queries.sourceCollections().executeAsList().any { it.source_id in sources }
}

private fun serverCollectionId(source: String, key: String) = "s" + StableIds.hash("server-collection:$source:$key")

/** A name as two collections are compared by it: "The Alien Collection" and "Alien" are one grouping's. */
private fun nameKey(name: String): String = TitleText.sortKey(name).removeSuffix(" collection")

/** Replaces what is stored of [source]'s collections with [read], a whole successful reading; inside the caller's transaction. */
internal fun Library.replaceCollections(source: SourceId, read: List<CatalogCollection>, catalog: List<CatalogEntry>) {
    forgetCollectionsOf(source)
    val files = HashMap<String, String>()
    for (entry in catalog) {
        val path = entry.versions.firstOrNull()?.path ?: continue
        entry.collectionKeys.forEach { files.getOrPut(it) { path } }
    }
    for (collection in read) {
        queries.insertSourceCollection(source.value, collection.key, collection.name, collection.artwork[ArtworkKind.POSTER])
        collection.members.mapNotNull(files::get).distinct().forEachIndexed { position, path ->
            queries.insertSourceCollectionItem(source.value, collection.key, position.toLong(), path)
        }
    }
}

internal fun Library.forgetCollectionsOf(source: SourceId) {
    queries.deleteCollectionsOfSource(source.value)
    queries.deleteCollectionWorksOfSource(source.value)
}

/** The collection called [id]: the active profile's from an earlier version, or one that is listed, by any name it has had. */
fun Library.collection(id: String): MediaCollection? =
    userCollection(id) ?: listedCollections().named(id) ?: serverCollections().firstOrNull { it.works.isEmpty() && id in it.ids }?.shown()

/** The one of these called [id], or standing for what was. */
fun List<MediaCollection>.named(id: String): MediaCollection? =
    firstOrNull { it.id == id } ?: firstOrNull { it is MediaCollection.Server && id in it.ids }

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

/**
 * Writes a collection as earlier versions made one: a list of works, or with [smartQuery] a saved rule. Nothing in Reflux
 * offers this any more (AC-LIB-13-1); the tests and the fixture of an earlier library write what an upgrade brings with it.
 */
fun Library.createCollection(name: String, smartQuery: String? = null): MediaCollection {
    val created = now()
    val profile = activeProfile().value
    val id = "c" + StableIds.hash("collection:$profile:$name:$created:${queries.userCollections(profile).executeAsList().size}")
    queries.insertUserCollection(id, name, smartQuery, created, profile)
    return if (smartQuery != null) MediaCollection.Smart(id, name, smartQuery) else MediaCollection.Manual(id, name)
}

/** Deletes the active profile's collection and its list. The works, their files and their watch state are not touched. */
fun Library.deleteCollection(id: String): Boolean = database.transactionWithResult {
    val profile = activeProfile().value
    if (ownCollection(id) == null) return@transactionWithResult false
    queries.deleteUserCollectionItems(id, profile)
    queries.deleteUserCollection(id, profile)
    true
}

/** Adds [itemId] last to a list, as [createCollection] writes one; false where the active profile has no list [id]. */
fun Library.addToCollection(id: String, itemId: MediaId): Boolean = database.transactionWithResult {
    if (ownCollection(id) !is MediaCollection.Manual) return@transactionWithResult false
    val profile = activeProfile().value
    val last = queries.userCollectionItems(id, profile).executeAsList().maxOfOrNull { it.added_at }
    queries.addToUserCollection(itemId = itemId.value, addedAt = maxOf(now(), (last ?: Long.MIN_VALUE) + 1), collectionId = id, profile = profile)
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
    is MediaCollection.Server -> {
        val items = itemsByIds(collection.members.map { it.value }).associateBy { it.id }
        entries(collection.members.mapNotNull(items::get))
    }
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
data class CollectionSummary(
    val collection: MediaCollection,
    val count: Int,
    val covers: List<ArtworkLocator>,
    /** The same for a wide card: the collection's own wide picture, else those of its works. */
    val wides: List<ArtworkLocator>,
    /** What a page of collections is sorted and filtered by, gathered from its works as a show's is from its episodes. */
    val work: LibraryWork,
)

/**
 * Every collection the Collections page lists (AC-LIB-13-2, 13-6): [listedCollections], then those the active profile made in an
 * earlier version. [CollectionSummary.count] is of works there are now, not of those it once held. One reading of the library
 * serves every smart one.
 */
fun Library.collectionSummaries(): List<CollectionSummary> {
    val cache = HashMap<Pair<LibraryScope, MediaKind?>, List<LibraryWork>>()
    fun works(scope: LibraryScope, base: MediaKind?) = cache.getOrPut(scope to base) { libraryWorks(scope, base) }
    val known by lazy { works(LibraryScope.Unified, null).associateBy { it.entry.item.id } }
    fun pictures(entries: List<LibraryEntry>, kind: ArtworkKind) = entries.mapNotNull { it.artwork[kind] }.take(4)
    fun summary(collection: MediaCollection, entries: List<LibraryEntry>, members: List<LibraryWork>, artwork: Map<ArtworkKind, ArtworkLocator>, ownFirst: Boolean): CollectionSummary {
        val own = listOfNotNull(artwork[ArtworkKind.POSTER])
        val theirs = pictures(entries, ArtworkKind.POSTER)
        return CollectionSummary(
            collection, entries.size,
            covers = if (ownFirst) own.ifEmpty { theirs } else theirs.ifEmpty { own },
            wides = listOfNotNull(artwork[ArtworkKind.BACKDROP]).ifEmpty { pictures(entries, ArtworkKind.BACKDROP) },
            work = collectionWork(collection, entries.size, members),
        )
    }
    val listed = listedCollections().map { collection ->
        val entries = collectionEntries(collection)
        val artwork = when (collection) {
            is MediaCollection.Server -> collection.artwork
            is MediaCollection.Franchise -> collection.artwork
            else -> emptyMap()
        }
        summary(collection, entries, entries.mapNotNull { known[it.item.id] }, artwork, ownFirst = collection is MediaCollection.Server)
    }
    val earlier = userCollections().map { collection ->
        val saved = (collection as? MediaCollection.Smart)?.rule as? SmartRule.Saved
        if (saved != null) {
            val all = works(saved.scope, saved.base)
            val entries = saved.view.of(all).works
            val ids = entries.mapTo(HashSet()) { it.item.id }
            summary(collection, entries, all.filter { it.entry.item.id in ids }, emptyMap(), ownFirst = false)
        } else {
            val entries = collectionEntries(collection)
            summary(collection, entries, entries.mapNotNull { known[it.item.id] }, emptyMap(), ownFirst = false)
        }
    }
    return listed + earlier
}

/**
 * [collection] as a page's work: what any of its [members] answers to, it answers to; watched once all of them are. Its year is
 * the first of theirs, its date the newest, its rating their average.
 */
private fun collectionWork(collection: MediaCollection, titles: Int, members: List<LibraryWork>): LibraryWork {
    val entries = members.map { it.entry }
    val ratings = entries.mapNotNull { it.metadata?.rating }
    return LibraryWork(
        entry = LibraryEntry(
            item = Movie(MediaId(collection.id), collection.name, members.mapNotNull { it.year }.minOrNull()),
            artwork = emptyMap(),
            watchState = null,
            availability = if (entries.any { it.availability == Availability.AVAILABLE }) Availability.AVAILABLE else entries.firstOrNull()?.availability ?: Availability.UNKNOWN,
            favorite = entries.any { it.favorite },
            metadata = ItemMetadata(
                ref = null, title = collection.name, originalTitle = null, overview = null, tagline = null,
                genres = members.flatMap { it.genres }.distinct(), runtimeMinutes = null, releaseDate = null,
                rating = if (ratings.isEmpty()) null else ratings.average(), contentRating = null, externalIds = emptyMap(),
            ),
            episodes = EpisodeProgress(entries.size, entries.count { it.watched }, entries.count { it.started }, entries.mapNotNull { it.lastPlayedAtEpochMs }.maxOrNull()),
        ),
        addedAtEpochMs = members.mapNotNull { it.addedAtEpochMs }.maxOrNull(),
        seenAtEpochMs = members.maxOfOrNull { it.seenAtEpochMs } ?: 0,
        resolutions = members.flatMapTo(LinkedHashSet()) { it.resolutions },
        hdr = members.any { it.hdr },
        unchecked = members.any { it.unchecked },
        unsure = false,
        places = members.flatMapTo(LinkedHashSet()) { it.places },
        onDevice = members.any { it.onDevice },
        titles = titles,
    )
}
