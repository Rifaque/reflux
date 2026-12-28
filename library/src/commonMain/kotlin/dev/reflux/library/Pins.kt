package dev.reflux.library

import dev.reflux.core.identify.TitleText
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.SourceId

/**
 * A place the viewer keeps in the navigation (SRC-01): a whole source, one of its libraries ([section]), or one of its folders
 * ([folder]). [name] is what it was called when it was last seen, for when nothing else says.
 *
 * [icon] is the mark the viewer chose for it ([PinIcon]'s key), null for the one of its kind; a [hidden] pin is kept, in its
 * place, but not drawn in the navigation (the developer's direction of 2026-12-19, D-83).
 */
data class Pin(
    val source: SourceId,
    val section: String? = null,
    val folder: String? = null,
    val name: String = "",
    val icon: String? = null,
    val hidden: Boolean = false,
) {
    val scope: LibraryScope.OfSource get() = LibraryScope.OfSource(source, section, folder)

    /** The title whose artwork the place is drawn with, where the viewer chose one instead of a mark. An older Reflux shows its kind's mark. */
    val art: MediaId? get() = icon?.takeIf { it.startsWith(ART) }?.removePrefix(ART)?.replace("%2C", ",")?.replace("%25", "%")?.takeIf { it.isNotEmpty() }?.let(::MediaId)

    /** The same place drawn with the artwork of [title]. */
    fun drawnWith(title: MediaId): Pin = copy(icon = ART + title.value.replace("%", "%25").replace(",", "%2C"))

    private companion object {
        /** Options are parted by commas, which a title's id may have. */
        const val ART = "art:"
    }
}

/**
 * The marks a pin can be given in place of its kind's (D-83): enough to tell six pins apart when the navigation shows icons
 * alone. The keys are stored; the drawing of each is the interface's.
 */
enum class PinIcon(val key: String, val label: String) {
    FILM("film", "Film"),
    TV("tv", "Television"),
    STAR("star", "Star"),
    HEART("heart", "Heart"),
    FAMILY("family", "Family"),
    KIDS("kids", "Kids"),
    MUSIC("music", "Music"),
    ANIME("anime", "Anime"),
    DOCUMENTARY("documentary", "Documentary"),
    SPORT("sport", "Sport"),
    ARCHIVE("archive", "Archive"),
    TRAVEL("travel", "Travel"),
    ;

    companion object {
        fun of(key: String?): PinIcon? = entries.firstOrNull { it.key == key }
    }
}

/**
 * A profile's pins in its own order. What a newer Reflux wrote and this one does not know is kept where it was, and not shown
 * (AC-SRC-01-6). There are at most [LIMIT]: the rest of what there is, is in Sources (D-22).
 */
class PinList private constructor(private val entries: List<Entry>) {
    private class Entry(val stored: String, val pin: Pin?)

    val pins: List<Pin> get() = entries.mapNotNull { it.pin }

    /**
     * The pins and Collections in the one order the navigation has them (B-348); null stands for Collections, which comes last until
     * the profile puts it somewhere. Its place is an entry of its own among the pins, which a Reflux that does not know it keeps.
     */
    val places: List<LibraryScope.OfSource?> get() {
        val known = entries.filter { it.pin != null || it.stored == COLLECTIONS }.map { it.pin?.scope }
        return if (null in known) known else known + null
    }

    /** The same pins and Collections in the order of [places]; what [places] does not name keeps the place it has. */
    fun arranged(places: List<LibraryScope.OfSource?>): PinList {
        val slots = if (entries.any { it.stored == COLLECTIONS }) entries else entries + Entry(COLLECTIONS, null)
        val movable = slots.filter { (it.pin != null || it.stored == COLLECTIONS) && it.pin?.scope in places }
        val order = movable.sortedBy { places.indexOf(it.pin?.scope) }.iterator()
        return PinList(slots.map { if (it in movable) order.next() else it })
    }

    fun has(scope: LibraryScope.OfSource): Boolean = pins.any { it.scope == scope }

    /** [pin] after the others, or at [place] among them for one that is put back (UX-06); as it is where it is already there. */
    fun with(pin: Pin, place: Int? = null): PinList {
        if (has(pin.scope)) return this
        val next = place?.let { entries.indexOfFirst { entry -> entry.pin != null && entry.pin == pins.getOrNull(it) } }?.takeIf { it >= 0 } ?: entries.size
        return PinList(entries.toMutableList().apply { add(next, Entry(stored(pin), pin)) })
    }

    fun without(scope: LibraryScope.OfSource): PinList = PinList(entries.filter { it.pin?.scope != scope })

    /** Nothing of [source] any more: it was removed. */
    fun without(source: SourceId): PinList = PinList(entries.filter { it.pin?.source != source && !(it.pin == null && escaped(source.value) in it.stored.split('|')) })

    /** The pin of [scope] with [change] made to it, where it is. */
    fun changed(scope: LibraryScope.OfSource, change: (Pin) -> Pin): PinList =
        PinList(entries.map { entry -> entry.pin?.takeIf { it.scope == scope }?.let(change)?.let { Entry(stored(it), it) } ?: entry })

    /** The pins drawn in the navigation, in their order: all but the hidden. */
    val shown: List<Pin> get() = pins.filter { !it.hidden }

    /** The pin of [scope] moved [by] places (−1 up, +1 down) among the ones that are shown. */
    fun moved(scope: LibraryScope.OfSource, by: Int): PinList {
        val known = pins
        val from = known.indexOfFirst { it.scope == scope }
        val to = (from + by).coerceIn(0, known.lastIndex.coerceAtLeast(0))
        if (from < 0 || from == to) return this
        val order = known.toMutableList().apply { add(to, removeAt(from)) }.iterator()
        return PinList(entries.map { if (it.pin == null) it else order.next().let { pin -> Entry(stored(pin), pin) } })
    }

    /** Null for no pins at all, which is kept as nothing. */
    fun encode(): String? = entries.takeIf { it.isNotEmpty() }?.joinToString(";", prefix = "v1;") { it.stored }

    companion object {
        /** As many as the navigation of every screen has room for (D-22). */
        const val LIMIT = 6
        const val KEY = "pins"

        /** What holds the place of Collections among the pins. */
        private const val COLLECTIONS = "collections"

        fun decode(text: String?): PinList {
            if (text == null || !text.startsWith("v1;")) return PinList(emptyList())
            val entries = text.removePrefix("v1;").split(';').filter { it.isNotEmpty() }.map { Entry(it, pinOf(it)) }
            return PinList(entries.distinctBy { it.pin?.scope ?: it.stored })
        }

        private fun stored(pin: Pin): String {
            val (kind, place) = when {
                pin.section != null -> "library" to pin.section
                pin.folder != null -> "folder" to pin.folder
                else -> "source" to ""
            }
            // What a pin has beyond Beta 3's four fields goes in a fifth, only when there is something: a Reflux that reads four
            // fields reads this one's pins as they were, and one without a chosen mark is stored exactly as before.
            val options = listOfNotNull(pin.icon?.let { "icon=$it" }, "hidden".takeIf { pin.hidden }).joinToString(",")
            return (listOf(kind, escaped(pin.source.value), escaped(place), escaped(pin.name)) + listOfNotNull(escaped(options).takeIf { options.isNotEmpty() })).joinToString("|")
        }

        private fun optionsOf(text: String?): Pair<String?, Boolean> {
            val parts = text?.let(::unescaped)?.split(',').orEmpty()
            return parts.firstOrNull { it.startsWith("icon=") }?.removePrefix("icon=")?.takeIf { it.isNotEmpty() } to ("hidden" in parts)
        }

        private fun pinOf(stored: String): Pin? {
            val parts = stored.split('|')
            if (parts.size < 4 || parts[1].isEmpty()) return null
            val (source, place, name) = parts.drop(1).take(3).map(::unescaped)
            val (icon, hidden) = optionsOf(parts.getOrNull(4))
            return when (parts[0]) {
                "source" -> Pin(SourceId(source), name = name, icon = icon, hidden = hidden)
                "library" -> Pin(SourceId(source), section = place, name = name, icon = icon, hidden = hidden).takeIf { place.isNotEmpty() }
                "folder" -> Pin(SourceId(source), folder = place, name = name, icon = icon, hidden = hidden).takeIf { place.isNotEmpty() }
                else -> null
            }
        }
    }
}

/** A pin with what there is to say of it now. */
data class PinnedPlace(
    val pin: Pin,
    /** What it is called now, or was last called. */
    val name: String,
    /** The source it is of, which a library's or a folder's page names, and which tells two of one name apart. */
    val sourceName: String,
    /** Its server no longer has this library, or the source no longer has this folder. */
    val gone: Boolean,
    val availability: Availability,
    val signInRequired: Boolean,
)

/** The active profile's pins, as stored. */
fun Library.pinList(): PinList = PinList.decode(profileSetting(PinList.KEY))

fun Library.setPinList(pins: PinList) = setProfileSetting(PinList.KEY, pins.encode())

/** The active profile's pins that are of a source it has, in its order. A short stored list and what is stored of each source. */
fun Library.pinnedPlaces(): List<PinnedPlace> {
    val sources = userSources().associateBy { it.id }
    return pinList().pins.mapNotNull { pin ->
        val record = sources[pin.source] ?: return@mapNotNull null
        val name = placeName(pin.scope)
        PinnedPlace(
            pin = pin,
            name = name ?: pin.name.ifEmpty { record.displayName },
            sourceName = record.displayName,
            gone = name == null && record.lastScanAtEpochMs != null,
            availability = record.availability,
            signInRequired = record.signInRequired,
        )
    }
}

/** What [scope] is called; null where its source no longer has it. */
fun Library.placeName(scope: LibraryScope.OfSource): String? {
    val section = scope.section
    val folder = scope.folder
    return when {
        section != null -> queries.sourceSectionsOf(scope.sourceId.value).executeAsList().firstOrNull { it.section_id == section }?.name
        folder != null -> folder.substringAfterLast('/').takeIf { queries.folderHolds(scope.sourceId.value, folder).executeAsOne() }
        else -> source(scope.sourceId)?.displayName
    }
}

/** Takes [source] out of every profile's pins, and forgets how its pages were looked at: called as the source is removed. */
internal fun Library.forgetPinsOf(source: SourceId) {
    queries.profileSettingsCalled(PinList.KEY).executeAsList().forEach { (profile, value) ->
        val kept = PinList.decode(value).without(source).encode()
        if (kept == null) queries.deleteProfileSetting(profile, PinList.KEY) else if (kept != value) queries.setProfileSetting(profile, PinList.KEY, kept)
    }
}

/** A folder of a source, with what is in it and below it (SRC-11). */
data class SourceFolder(val path: String, val name: String, val contents: SourceContents)

/**
 * The folders directly in a folder or share source, or directly in its folder [within], that hold something to play, by name.
 * A source made of libraries has none: its paths are its server's own.
 */
fun Library.sourceFolders(id: SourceId, within: String? = null): List<SourceFolder> {
    val start = within?.let { "$it/" }.orEmpty()
    class Held(val films: MutableSet<String> = HashSet(), val shows: MutableSet<String> = HashSet())
    val folders = HashMap<String, Held>()
    queries.pathsOfSource(id.value).executeAsList().forEach { row ->
        if (!row.path.startsWith(start)) return@forEach
        val end = row.path.indexOf('/', start.length)
        if (end < 0) return@forEach
        val held = folders.getOrPut(row.path.substring(0, end)) { Held() }
        val show = row.show_id
        if (show == null) held.films += row.item_id else held.shows += show
    }
    return folders.map { (path, held) -> SourceFolder(path, path.substringAfterLast('/'), SourceContents(held.films.size, held.shows.size)) }
        .sortedWith(compareBy({ TitleText.sortKey(it.name) }, { it.path }))
}
