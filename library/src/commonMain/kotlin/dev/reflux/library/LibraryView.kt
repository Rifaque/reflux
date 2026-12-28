package dev.reflux.library

import dev.reflux.core.identify.TitleText
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaKind
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.StreamInfoOrigin
import dev.reflux.core.playback.DynamicRange
import dev.reflux.core.playback.VideoStream

/** What a library page can be put in order by (LIB-03, LIB-04). [descendingFirst] is the direction it starts in. */
enum class LibrarySort(val key: String, val descendingFirst: Boolean) {
    TITLE("title", false),
    YEAR("year", true),

    /** A show's is its newest episode's. */
    ADDED("added", true),
    RATING("rating", true),

    /** Films only: a show's running time is one episode's. */
    RUNTIME("runtime", false),
    PLAYED("played", true),

    /** Collections only: how many titles each has. */
    SIZE("size", true),
}

/** How far the active profile is through a work. */
enum class WatchedFilter(val key: String) { UNWATCHED("unwatched"), STARTED("started"), WATCHED("watched") }

/** A picture's class, as a viewer says it. */
enum class Resolution(val key: String, private val lines: IntRange) {
    UHD("4k", 1441..Int.MAX_VALUE),
    HD1080("1080p", 721..1440),
    HD720("720p", 577..720),
    SD("sd", 1..576),
    ;

    companion object {
        fun of(height: Int): Resolution? = entries.firstOrNull { height in it.lines }
    }
}

/** A source, or with [section] one of its libraries, as a filter. */
data class LibraryPlace(val source: SourceId, val section: String? = null)

/**
 * How a library page is looked at (LIB-07): one order, and any number of filters. Different kinds of filter narrow each other;
 * choices of one kind widen it. Movies, Shows, a source's page and a pinned one all keep one, per profile ([Library.libraryView]).
 */
data class LibraryView(
    val sort: LibrarySort = LibrarySort.TITLE,
    val descending: Boolean = sort.descendingFirst,
    /** On a page of both: only films, or only shows. It is the page's own switch, not one of its filters. */
    val kind: MediaKind? = null,
    val genres: Set<String> = emptySet(),
    /** Each by its first year: 1990 is the nineties. */
    val decades: Set<Int> = emptySet(),
    val watched: Set<WatchedFilter> = emptySet(),
    val favorites: Boolean = false,
    val resolutions: Set<Resolution> = emptySet(),
    val hdr: Boolean = false,
    val places: Set<LibraryPlace> = emptySet(),
    /** Only works with a finished copy on this device (DOWN-12). */
    val onDevice: Boolean = false,
) {
    /** How many choices narrow the page. */
    val filterCount: Int get() =
        genres.size + decades.size + watched.size + resolutions.size + places.size + (if (favorites) 1 else 0) + (if (hdr) 1 else 0) + (if (onDevice) 1 else 0)

    /** Every filter gone; the order, and whether films or shows are looked at, stay. */
    fun cleared(): LibraryView = LibraryView(sort, descending, kind)

    /** By [sort], in the direction it starts in; chosen again, the other way round. */
    fun sortedBy(sort: LibrarySort): LibraryView = if (sort == this.sort) copy(descending = !descending) else copy(sort = sort, descending = sort.descendingFirst)

    fun encode(): String = buildList {
        add("v1")
        add("sort=" + sort.key + if (descending) "-" else "+")
        kind?.let { add("kind=" + it.name) }
        fun put(key: String, values: List<String>) { if (values.isNotEmpty()) add("$key=" + values.joinToString("|", transform = ::escaped)) }
        put("genre", genres.sorted())
        put("decade", decades.sorted().map { it.toString() })
        put("watched", watched.sorted().map { it.key })
        put("resolution", resolutions.sorted().map { it.key })
        if (favorites) add("favorite=1")
        if (hdr) add("hdr=1")
        if (onDevice) add("device=1")
        put("place", places.map { it.source.value + (it.section?.let { section -> "/$section" } ?: "") }.sorted())
    }.joinToString(";")

    companion object {
        /** What [encode] wrote, as far as this version knows it: anything else in it is passed over. */
        fun decode(text: String?): LibraryView {
            if (text == null || !text.startsWith("v1")) return LibraryView()
            val fields = text.split(';').mapNotNull { field -> field.substringBefore('=').takeIf { '=' in field }?.let { it to field.substringAfter('=') } }.toMap()
            fun values(key: String) = fields[key]?.split('|')?.map(::unescaped)?.filter { it.isNotEmpty() }.orEmpty()
            val sort = fields["sort"]?.let { stored -> LibrarySort.entries.firstOrNull { it.key == stored.dropLast(1) } }
            return LibraryView(
                sort = sort ?: LibrarySort.TITLE,
                descending = sort != null && fields["sort"]!!.endsWith('-'),
                kind = fields["kind"]?.let { enumOrNull<MediaKind>(it) }?.takeIf { it == MediaKind.MOVIE || it == MediaKind.SHOW },
                genres = values("genre").toSet(),
                decades = values("decade").mapNotNull { it.toIntOrNull() }.toSet(),
                watched = values("watched").mapNotNull { key -> WatchedFilter.entries.firstOrNull { it.key == key } }.toSet(),
                favorites = fields["favorite"] == "1",
                resolutions = values("resolution").mapNotNull { key -> Resolution.entries.firstOrNull { it.key == key } }.toSet(),
                hdr = fields["hdr"] == "1",
                onDevice = fields["device"] == "1",
                places = values("place").map { LibraryPlace(SourceId(it.substringBefore('/')), it.substringAfter('/', "").ifEmpty { null }) }.toSet(),
            )
        }

    }
}

/** [value] with what separates one stored part from the next written as its code, for the short lists kept in a profile's settings. */
internal fun escaped(value: String): String = value.map { if (it in SEPARATORS) "%" + it.code.toString(16).padStart(2, '0') else it.toString() }.joinToString("")

internal fun unescaped(value: String): String = Regex("%([0-9a-f]{2})").replace(value) { it.groupValues[1].toInt(16).toChar().toString() }

private const val SEPARATORS = "%;|="

/** A film or a show on a library page, with what the page is sorted and filtered by (LIB-11). */
class LibraryWork(
    val entry: LibraryEntry,
    /** When its source says it was added; null when none says. */
    val addedAtEpochMs: Long?,
    /** When Reflux first saw it, or of a show its newest episode. */
    val seenAtEpochMs: Long,
    val resolutions: Set<Resolution>,
    val hdr: Boolean,
    /** Whether a copy of it has yet to be looked into: what is said of its picture may not be all. */
    val unchecked: Boolean,
    /** Whether Reflux is unsure of what a file of it is: it is listed as its file is called, and can be identified (LIB-12). */
    val unsure: Boolean,
    val places: Set<LibraryPlace>,
    /** A movie with a finished copy on this device, or a show with a finished copy of at least one episode (DOWN-12). */
    val onDevice: Boolean = false,
    /** For a show: how many of its episodes have a finished copy, and how many it has. */
    val episodesOnDevice: Int = 0,
    val episodes: Int = 0,
    /** For a collection: how many titles it has; null for a work. */
    val titles: Int? = null,
) {
    internal val sortKey: String by lazy { TitleText.sortKey(entry.item.title) }
    val year: Int? get() = yearOf(entry.item)
    val genres: List<String> get() = entry.metadata?.genres.orEmpty()
    val watched: WatchedFilter get() = if (entry.watched) WatchedFilter.WATCHED else if (entry.started) WatchedFilter.STARTED else WatchedFilter.UNWATCHED
}

/**
 * What a page shows of its works for one [view]: the works, and what can be asked of them. A choice is offered only where
 * something in the page answers to it, whatever else is chosen, so no choice leads nowhere by itself.
 */
class LibraryListing(
    val view: LibraryView,
    val works: List<LibraryEntry>,
    /** Everything the page has of the kind looked at, before any filter. */
    val total: Int,
    val sorts: List<LibrarySort>,
    val genres: List<String>,
    val decades: List<Int>,
    val watched: List<WatchedFilter>,
    val favorites: Boolean,
    val resolutions: List<Resolution>,
    val hdr: Boolean,
    val places: List<LibraryPlace>,
    /** Whether anything on the page has a copy on this device, so that "On this device" leads somewhere. */
    val onDevice: Boolean,
    /** How many works are left out only because a copy of theirs has not been looked into yet; 0 unless the picture is asked about. */
    val unchecked: Int,
    /** The order the works are in: the view's, or by title where nothing on the page has what the view asks for. */
    val sort: LibrarySort,
) {
    val offersFilters: Boolean get() = genres.isNotEmpty() || decades.isNotEmpty() || watched.isNotEmpty() || favorites || resolutions.isNotEmpty() || hdr || places.isNotEmpty() || onDevice
}

/** [works] as [view] asks for them. Reads nothing: a change of order or filter costs no more than this (AC-LIB-03-3). */
fun LibraryView.of(all: List<LibraryWork>): LibraryListing {
    val works = if (kind == null) all else all.filter { it.entry.item.kind == kind }
    val onlyFilms = works.none { it.entry.item.kind == MediaKind.SHOW }
    val sorts = LibrarySort.entries.filter { sort ->
        when (sort) {
            LibrarySort.TITLE, LibrarySort.ADDED -> true
            LibrarySort.RUNTIME -> onlyFilms && works.any { it.value(sort) != null }
            else -> works.any { it.value(sort) != null }
        }
    }
    val sort = sort.takeIf { it in sorts } ?: LibrarySort.TITLE
    val downward = if (sort == this.sort) descending else sort.descendingFirst
    val wanted = works.filter(::matchesButForPicture)
    val shown = wanted.filter(::matchesPicture)
    fun <T> offered(values: (LibraryWork) -> Iterable<T>) = works.flatMapTo(HashSet()) { values(it) }
    // One choice that everything answers to is none.
    fun <T> List<T>.ifChoice(count: (T) -> Int) = takeUnless { size == 1 && count(single()) == works.size }.orEmpty()
    val places = offered { it.places }
    return LibraryListing(
        view = this,
        works = shown.sortedWith(order(sort, downward)).map { it.entry },
        total = works.size,
        sorts = sorts,
        genres = offered { it.genres }.sortedBy { it.lowercase() },
        decades = offered { listOfNotNull(it.year?.let(::decadeOf)) }.sortedDescending().ifChoice { decade -> works.count { it.year?.let(::decadeOf) == decade } },
        watched = offered { listOf(it.watched) }.sorted().ifChoice { state -> works.count { it.watched == state } },
        favorites = works.any { it.entry.favorite },
        resolutions = offered { it.resolutions }.sorted().ifChoice { resolution -> works.count { resolution in it.resolutions } },
        hdr = works.any { it.hdr },
        places = places.sortedWith(compareBy({ it.source.value }, { it.section.orEmpty() })).filterNot { place -> works.all { place in it.places } },
        // Offered while something is on the device, and while it is chosen, so that a choice that left nothing can be taken back.
        onDevice = this.onDevice || works.any { it.onDevice },
        unchecked = if (resolutions.isEmpty() && !hdr) 0 else wanted.count { it.unchecked && !matchesPicture(it) },
        sort = sort,
    )
}

private fun LibraryView.matchesButForPicture(work: LibraryWork): Boolean =
    (genres.isEmpty() || work.genres.any { it in genres }) &&
        (decades.isEmpty() || work.year?.let(::decadeOf) in decades) &&
        (watched.isEmpty() || work.watched in watched) &&
        (!favorites || work.entry.favorite) &&
        (!onDevice || work.onDevice) &&
        (places.isEmpty() || work.places.any { it in places })

private fun LibraryView.matchesPicture(work: LibraryWork): Boolean =
    (resolutions.isEmpty() || work.resolutions.any { it in resolutions }) && (!hdr || work.hdr)

private fun decadeOf(year: Int): Int = year - year.mod(10)

private fun LibraryWork.value(sort: LibrarySort): Double? = when (sort) {
    LibrarySort.TITLE -> null
    LibrarySort.YEAR -> year?.toDouble()
    LibrarySort.ADDED -> addedAtEpochMs?.toDouble()
    LibrarySort.RATING -> entry.metadata?.rating
    LibrarySort.RUNTIME -> (entry.metadata?.runtimeMinutes ?: entry.watchState?.durationMs?.let { (it / 60_000).toInt() })?.takeIf { it > 0 }?.toDouble()
    LibrarySort.PLAYED -> entry.lastPlayedAtEpochMs?.toDouble()
    LibrarySort.SIZE -> titles?.toDouble()
}

/** A work without the value comes after every one with it, whichever way round; equals are by title, year and identity. */
private fun order(sort: LibrarySort, descending: Boolean): Comparator<LibraryWork> {
    val byTitle = compareBy<LibraryWork>({ it.sortKey }, { it.year ?: Int.MAX_VALUE }, { it.entry.item.id.value })
    if (sort == LibrarySort.TITLE) return if (descending) byTitle.reversed() else byTitle
    val byValue = compareBy<LibraryWork> { it.value(sort) == null }
        .then { a, b -> compareValues(a.value(sort), b.value(sort)).let { if (descending) -it else it } }
    // Without a date of its own, what Reflux saw last is the newest there is to know.
    val bySight = if (sort == LibrarySort.ADDED) byValue.then { a, b -> if (a.addedAtEpochMs == null && b.addedAtEpochMs == null) b.seenAtEpochMs.compareTo(a.seenAtEpochMs) else 0 } else byValue
    return bySight.then(byTitle)
}

/**
 * The films and shows of [scope] ([kind] alone, when given), with everything a page sorts and filters them by, read once
 * ([LibraryView.of] does the rest).
 */
fun Library.libraryWorks(scope: LibraryScope = LibraryScope.Unified, kind: MediaKind? = null): List<LibraryWork> {
    val entries = (if (kind == MediaKind.SHOW) emptyList() else movies(scope)) + (if (kind == MediaKind.MOVIE) emptyList() else shows(scope))
    if (entries.isEmpty()) return emptyList()
    val copies = queries.copiesInScope(scope.sourceValue, scope.sectionValue, scope.folderValue).executeAsList().groupBy { it.show_id ?: it.item_id }
    val dates = queries.datesAdded(scope.sourceValue, scope.sectionValue, scope.folderValue, -1).executeAsList().associateBy { it.owner }
    val libraries = queries.librariesOfCopies().executeAsList().groupBy({ it.version_id }, { it.section_id })
    val kept = copiesOnDevice()
    return entries.map { entry ->
        val own = copies[entry.item.id.value].orEmpty()
        val heights = own.map { VideoStream(width = it.width?.toInt(), height = it.height?.toInt()).nominalHeight }
        val date = dates[entry.item.id.value]
        LibraryWork(
            entry = entry,
            addedAtEpochMs = date?.dated_at,
            seenAtEpochMs = date?.seen_at ?: 0,
            resolutions = heights.mapNotNullTo(LinkedHashSet()) { it?.let(Resolution::of) },
            hdr = own.any { copy -> copy.dynamic_range?.let { enumOrNull<DynamicRange>(it) }.let { it != null && it != DynamicRange.SDR } },
            unchecked = own.any { it.stream_origin == StreamInfoOrigin.FILENAME_HINTS.name },
            unsure = own.any { it.confidence < WEAK_CONFIDENCE },
            places = own.flatMapTo(LinkedHashSet()) { copy ->
                val source = SourceId(copy.library_source_id)
                listOf(LibraryPlace(source)) + libraries[copy.id].orEmpty().map { LibraryPlace(source, it) }
            },
            onDevice = entry.item.id in kept,
            episodesOnDevice = kept.count(entry.item.id),
            episodes = entry.episodes?.total ?: 0,
        )
    }
}

/**
 * The works the active profile has a finished copy of on this device (DOWN-12): a movie itself, and a show for each of its episodes that has one.
 * A copy that is away (its drive is not connected) is not on the device now, and a copy another profile keeps and hides from this one is not seen.
 */
internal class CopiesOnDevice(private val episodesOf: Map<MediaId, Int>, private val movies: Set<MediaId>) {
    operator fun contains(id: MediaId): Boolean = id in movies || (episodesOf[id] ?: 0) > 0
    fun count(id: MediaId): Int = episodesOf[id] ?: 0
}

internal fun Library.copiesOnDevice(): CopiesOnDevice {
    // Finished, and there now: a copy whose storage is away is on its way back, not on the device.
    val finished = visibleDownloads().filter { it.state == dev.reflux.core.offline.DownloadState.COMPLETED && downloadStore?.reachable(it.path) != false }
    val episodes = HashMap<MediaId, MutableSet<MediaId>>()
    val movies = HashSet<MediaId>()
    for (copy in finished) {
        when (val item = rawItem(copy.itemId)) {
            is dev.reflux.core.model.Episode -> episodes.getOrPut(item.showId) { HashSet() } += item.id
            null -> Unit
            else -> movies += item.id
        }
    }
    return CopiesOnDevice(episodes.mapValues { it.value.size }, movies)
}

/** How the active profile left the page called [page]; as it is at first when it never changed it. */
fun Library.libraryView(page: String): LibraryView {
    val view = LibraryView.decode(profileSetting(VIEW_KEY + page))
    if (view.places.isEmpty()) return view
    // A source that was removed is no filter any more: it would leave the page empty, and has no name to say why.
    val sources = userSources().mapTo(HashSet()) { it.id }
    return view.copy(places = view.places.filterTo(LinkedHashSet()) { it.source in sources })
}

/** Remembers it for the active profile, with whom it goes; a page back to how it is at first is forgotten. */
fun Library.setLibraryView(page: String, view: LibraryView) = setProfileSetting(VIEW_KEY + page, view.encode().takeUnless { view == LibraryView() })

private const val VIEW_KEY = "view."
