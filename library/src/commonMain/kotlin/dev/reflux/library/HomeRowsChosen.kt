package dev.reflux.library

/**
 * A row of Home that the viewer chose (HOME-03): a collection, a smart collection (which is how a saved view of films or shows
 * is kept) or a pinned library, folder or source. It comes [after] a section of Home, or first where that is null, and
 * moves with it. A row whose collection or place is gone is not shown and stays until it is taken out.
 */
data class ChosenRow(val kind: Kind, val ref: String, val after: HomeSection?, val hidden: Boolean = false) {
    enum class Kind(val key: String) { COLLECTION("collection"), PLACE("place") }

    /** What the row's id is in Home, and what it is called in a layout. */
    val key: String get() = kind.key + ":" + ref

    /** The place of a [Kind.PLACE] row. */
    val place: LibraryScope.OfSource? get() = if (kind != Kind.PLACE) null else ref.split('|').map(::unescaped).let { parts ->
        parts.getOrNull(0)?.takeIf { it.isNotEmpty() }?.let { LibraryScope.OfSource(dev.reflux.core.model.SourceId(it), parts.getOrNull(1)?.ifEmpty { null }, parts.getOrNull(2)?.ifEmpty { null }) }
    }

    companion object {
        fun collection(id: String, after: HomeSection?) = ChosenRow(Kind.COLLECTION, id, after)

        fun place(scope: LibraryScope.OfSource, after: HomeSection?) =
            ChosenRow(Kind.PLACE, listOf(scope.sourceId.value, scope.section.orEmpty(), scope.folder.orEmpty()).joinToString("|", transform = ::escaped), after)
    }
}

/** What Home's layout lists in its one order: one of its own sections, or a row the viewer chose. */
sealed interface HomeItem {
    val key: String

    data class Section(val section: HomeSection) : HomeItem {
        override val key: String get() = section.key
    }

    data class Chosen(val row: ChosenRow) : HomeItem {
        override val key: String get() = row.key
    }
}

/** A genre Home can show a row of: [automatic] where Reflux shows it by itself, as one of the library's biggest. */
data class HomeGenre(val name: String, val automatic: Boolean)

/**
 * What a profile chose for Home besides which sections show and in what order ([HomeLayout], which keeps its own text so that a
 * layout written by an earlier version reads as it did): rows of its own, single genres, and poster or wide cards. Kept in
 * one more setting of the profile, [KEY]; nothing is kept for a profile that chose none (AC-HOME-03-3).
 */
data class HomeChoices(
    val rows: List<ChosenRow> = emptyList(),
    /** Genres shown that Reflux would not show by itself. */
    val genresOn: Set<String> = emptySet(),
    /** Genres Reflux would show that are not. */
    val genresOff: Set<String> = emptySet(),
    /** Cards that are not the row's usual: by a section's key or a chosen row's key, wide or poster. */
    val wide: Set<String> = emptySet(),
    val poster: Set<String> = emptySet(),
    /** No film or show in a row when a row above has it ([HomeRules.withoutRepeats]). */
    val noRepeats: Boolean = false,
    /**
     * The genres in the order the profile put them (B-350), those it has turned off since included, so that one turned on again is
     * where it was. A genre that is not here comes after them, in Reflux's order.
     */
    val genreOrder: List<String> = emptyList(),
) {
    val isDefault: Boolean get() = this == NONE

    /** The sections and the chosen rows in the one order they are shown in. */
    fun arrangement(layout: HomeLayout): List<HomeItem> = buildList {
        rows.filter { it.after == null }.forEach { add(HomeItem.Chosen(it)) }
        layout.order.forEach { section ->
            add(HomeItem.Section(section))
            rows.filter { it.after == section }.forEach { add(HomeItem.Chosen(it)) }
        }
    }

    /** [row] last. */
    fun with(row: ChosenRow, layout: HomeLayout): HomeChoices =
        if (rows.any { it.key == row.key }) this else copy(rows = rows + row.copy(after = layout.order.last()))

    fun without(key: String): HomeChoices = copy(rows = rows.filterNot { it.key == key })

    /** A chosen row hidden, or shown again. */
    fun toggled(key: String): HomeChoices = copy(rows = rows.map { if (it.key == key) it.copy(hidden = !it.hidden) else it })

    /**
     * The item called [key] moved [by] places (−1 up, +1 down) in the one order, kept inside it: a section keeps being a section
     * of the layout, a chosen row comes after the section above it. The layout and the choices both change.
     */
    fun moved(layout: HomeLayout, key: String, by: Int): Pair<HomeLayout, HomeChoices> {
        val items = arrangement(layout)
        val from = items.indexOfFirst { it.key == key }
        val to = (from + by).coerceIn(0, items.lastIndex.coerceAtLeast(0))
        if (from < 0 || from == to) return layout to this
        return placed(layout, items.toMutableList().apply { add(to, removeAt(from)) })
    }

    private fun placed(layout: HomeLayout, order: List<HomeItem>): Pair<HomeLayout, HomeChoices> {
        var anchor: HomeSection? = null
        val chosen = mutableListOf<ChosenRow>()
        val sections = mutableListOf<HomeSection>()
        for (item in order) when (item) {
            is HomeItem.Section -> { anchor = item.section; sections += item.section }
            is HomeItem.Chosen -> chosen += item.row.copy(after = anchor)
        }
        return layout.copy(order = sections) to copy(rows = chosen)
    }

    /** The sections and the chosen rows [keys] in that order; what [keys] does not name (a row off Home) keeps the place it has. */
    fun arranged(layout: HomeLayout, keys: List<String>): Pair<HomeLayout, HomeChoices> {
        val items = arrangement(layout)
        val named = items.filter { it.key in keys }.sortedBy { keys.indexOf(it.key) }.iterator()
        return placed(layout, items.map { if (it.key in keys) named.next() else it })
    }

    /** [genres] in the order the profile put them, then those it has not placed, as they came. */
    fun <T> genresInOrder(genres: List<T>, name: (T) -> String): List<T> =
        genres.sortedBy { genre -> genreOrder.indexOf(name(genre)).let { if (it < 0) Int.MAX_VALUE else it } }

    /** The genres on Home put in the order of [shown]. One that is off keeps the place it had among them. */
    fun genresArranged(shown: List<String>): HomeChoices {
        val moved = shown.iterator()
        val kept = genreOrder.map { if (it in shown) moved.next() else it }
        return copy(genreOrder = kept + moved.asSequence())
    }

    /** [genre] shown or not; [automatic] says whether Reflux would show it by itself. */
    fun genre(genre: String, shown: Boolean, automatic: Boolean): HomeChoices = when {
        shown && automatic -> copy(genresOff = genresOff - genre)
        shown -> copy(genresOn = genresOn + genre)
        automatic -> copy(genresOff = genresOff + genre)
        else -> copy(genresOn = genresOn - genre)
    }

    /** Whether a row of [genre] shows. */
    fun showsGenre(genre: String, automatic: Boolean): Boolean = if (automatic) genre !in genresOff else genre in genresOn

    /** The cards of the row called [key] wide ([true]) or poster ([false]), or its usual ([null]). */
    fun cards(key: String, wide: Boolean?): HomeChoices = copy(
        wide = if (wide == true) this.wide + key else this.wide - key,
        poster = if (wide == false) this.poster + key else this.poster - key,
    )

    /** Wide or poster where the profile chose; null where the row's own kind of card is used. */
    fun cardsOf(key: String): Boolean? = if (key in wide) true else if (key in poster) false else null

    fun encode(): String = buildList {
        add("v1")
        rows.forEach { add("row=" + listOf(it.kind.key, it.ref, it.after?.key.orEmpty(), if (it.hidden) "1" else "0").joinToString("|", transform = ::escaped)) }
        fun put(name: String, values: Collection<String>) { if (values.isNotEmpty()) add("$name=" + values.sorted().joinToString("|", transform = ::escaped)) }
        put("genre-on", genresOn)
        put("genre-off", genresOff)
        put("wide", wide)
        put("poster", poster)
        if (noRepeats) add("no-repeats=1")
        if (genreOrder.isNotEmpty()) add("genre-order=" + genreOrder.joinToString("|", transform = ::escaped))
    }.joinToString(";")

    companion object {
        val NONE = HomeChoices()
        const val KEY = "home.choices"

        fun decode(text: String?): HomeChoices {
            if (text.isNullOrBlank() || !text.startsWith("v1")) return NONE
            val fields = text.split(';').drop(1).mapNotNull { field -> field.substringBefore('=').takeIf { '=' in field }?.let { it to field.substringAfter('=') } }
            fun values(value: String) = value.split('|').map(::unescaped).filter { it.isNotEmpty() }.toSet()
            val rows = fields.filter { it.first == "row" }.mapNotNull { (_, value) ->
                val parts = value.split('|').map(::unescaped)
                if (parts.size < 4) return@mapNotNull null
                val kind = ChosenRow.Kind.entries.firstOrNull { it.key == parts[0] } ?: return@mapNotNull null
                // An anchor this version does not know is as if it were the last section, so the row is not lost.
                val after = if (parts[2].isEmpty()) null else HomeSection.entries.firstOrNull { it.key == parts[2] } ?: HomeSection.entries.last()
                ChosenRow(kind, parts[1], after, parts[3] == "1")
            }.distinctBy { it.key }
            fun of(name: String) = fields.firstOrNull { it.first == name }?.let { values(it.second) }.orEmpty()
            return HomeChoices(rows, of("genre-on"), of("genre-off"), of("wide"), of("poster"), "1" in of("no-repeats"), of("genre-order").toList())
        }
    }
}

/** The active profile's choices for Home. */
fun Library.homeChoices(): HomeChoices = HomeChoices.decode(profileSetting(HomeChoices.KEY))

/** Keeps them for the active profile; none are kept as nothing. */
fun Library.setHomeChoices(choices: HomeChoices) = setProfileSetting(HomeChoices.KEY, choices.encode().takeUnless { choices.isDefault })

/** The genres of the library's films, the biggest first: those Home shows by itself are [HomeGenre.automatic]. */
fun Library.homeGenres(limit: Int = 24): List<HomeGenre> {
    val counts = movies().flatMap { it.metadata?.genres.orEmpty() }.groupingBy { it }.eachCount()
    val ranked = counts.entries.sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key }).map { it.key }
    return ranked.take(limit).mapIndexed { index, genre -> HomeGenre(genre, automatic = index < AUTOMATIC_GENRES && (counts[genre] ?: 0) >= 4) }
}

/** Home shows this many genres by itself, each of at least this many films ([Library.home]). */
private const val AUTOMATIC_GENRES = 4

/**
 * Home's rows with what the profile chose: its own rows where it put them, single genres on or off, and each row's cards. [rows] are
 * Home's own, in the layout's order. A row of a collection or place that is gone, or has nothing, is left out.
 */
internal fun Library.customiseHome(
    rows: List<HomeRow>,
    layout: HomeLayout,
    reading: SmartReading,
    rowLimit: Int,
    listed: List<MediaCollection>,
    choices: HomeChoices = homeChoices(),
): List<HomeRow> {
    if (choices.isDefault) return rows
    val bySection = rows.groupBy { HomeSection.of(it.id) }
    fun chosen(row: ChosenRow): HomeRow? {
        if (row.hidden) return null
        return when (row.kind) {
            ChosenRow.Kind.COLLECTION -> {
                val collection = userCollection(row.ref) ?: listed.named(row.ref) ?: return null
                val entries = collectionEntries(collection).take(rowLimit)
                if (entries.isEmpty()) null else HomeRow(row.key, collection.name, entries, "collection:${row.ref}", "A collection you put on Home")
            }
            ChosenRow.Kind.PLACE -> {
                val scope = row.place ?: return null
                val name = placeName(scope) ?: return null
                val entries = libraryWorks(scope).sortedByDescending { it.addedAtEpochMs ?: it.seenAtEpochMs }.take(rowLimit).map { it.entry }
                if (entries.isEmpty()) null else HomeRow(row.key, name, entries, "place:${row.ref}", "A library you pinned to Home, the newest first")
            }
        }
    }
    fun styled(row: HomeRow): HomeRow {
        val key = HomeSection.of(row.id)?.key ?: row.id
        return choices.cardsOf(key)?.let { row.copy(wide = it) } ?: row
    }
    fun genreRows(): List<HomeRow> {
        val automatic = (bySection[HomeSection.GENRES].orEmpty()).filter { it.id.removePrefix("genre:") !in choices.genresOff }
        val present = automatic.mapTo(HashSet()) { it.id.removePrefix("genre:") }
        val extra = choices.genresOn.filter { it !in present }.sorted().mapNotNull { genre ->
            reading.search("$genre movies").results.takeIf { it.isNotEmpty() }?.let { HomeRow("genre:$genre", genre, it.take(rowLimit), "$genre movies", "A genre you turned on for Home") }
        }
        return choices.genresInOrder(automatic + extra) { it.id.removePrefix("genre:") }
    }
    val result = mutableListOf<HomeRow>()
    fun after(section: HomeSection?) { choices.rows.filter { it.after == section }.forEach { row -> chosen(row)?.let { result += styled(it) } } }
    after(null)
    for (section in layout.order) {
        if (section !in layout.hidden) result += (if (section == HomeSection.GENRES) genreRows() else bySection[section].orEmpty()).map(::styled)
        after(section)
    }
    // Whatever else Home has, and no section: where it was, last.
    bySection[null]?.let { result += it.map(::styled) }
    return result
}
