package dev.reflux.library

import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.Availability
import dev.reflux.core.model.Episode
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaKind
import dev.reflux.core.model.Movie
import dev.reflux.core.model.Show

internal const val DAY_MS = 86_400_000L

/** A hash that is the same on every platform and run (unlike [String.hashCode], which promises nothing about it). */
internal fun stableHash(text: String): Int = text.fold(0x811C9DC5.toInt()) { hash, char -> (hash xor char.code) * 0x01000193 }

/** What Home's order of the day is seeded by: the profile and the day, so it holds through the day and differs from day to day and profile to profile. */
internal fun homeSeed(viewer: String, day: Long): String = "$viewer:$day"

/** [entries] in the day's order: the same for the same [seed] whatever order they are given in, another for another seed. */
internal fun dailyOrder(entries: List<LibraryEntry>, seed: String): List<LibraryEntry> =
    entries.sortedWith(compareBy<LibraryEntry> { stableHash("$seed/${it.item.id.value}") }.thenBy { it.item.id.value })

/** A row before it is judged against the others: what its own rule found, and why. */
internal class RowCandidate(
    val id: String,
    val title: String,
    val entries: List<LibraryEntry>,
    /** The rule that found [entries], in words: what a row says of itself, so it is never a claim the rule does not make. */
    val reason: String,
    val seeAll: String? = null,
    val minimum: Int = 1,
    /** A row whose order is its meaning (Latest, newest first): its start is never cut for beginning as another row does. */
    val keepsItsStart: Boolean = false,
    /** A row of suggestions (HOME-10): it shares at most half of its first [HomeRules.OVERLAP_SPAN] with any earlier such row. */
    val discovery: Boolean = false,
    /** Recently Added (HOME-13): every work its rule found stays, whatever other rows show and however many there are. */
    val keepsItsContent: Boolean = false,
)

/**
 * The rules of Home's rows (HOME-01, HOME-05), as functions of what Home has read, so each has a test of its own.
 */
internal object HomeRules {
    /** A work stands in at most this many rows of one Home (AC-HOME-01-5). */
    const val MAX_ROWS_PER_WORK = 2

    /** No two rows begin with the same this many works (AC-HOME-01-2). */
    const val FIRST = 4

    /** Two rows of suggestions share at most half of their first this many works (AC-HOME-10-5). */
    const val OVERLAP_SPAN = 8

    /** The least a row of discoveries shows. */
    const val DISCOVERY_MINIMUM = 4
    const val NEW_EPISODES_DAYS = 14

    /** How long a work stays in Recently Added after its date added (AC-HOME-02-5, D-23), the last day included. */
    const val RECENTLY_ADDED_DAYS = 7

    /**
     * Where fewer were added within those days, Recently Added goes on with older ones until the row is full (AC-HOME-13-2): as many
     * as fit side by side, or this many where nothing says how wide the page is.
     */
    const val RECENTLY_ADDED_MINIMUM = 8
    const val WATCHED_DAYS = 60
    const val GEM_RATING = 8.0
    const val GEM_BIAS = 1.5
    const val GEM_DAYS = 30
    const val BECAUSE_GENRES = 2

    /** Dates that lie within this much of each other are one scan's, not a history (HOME-02). */
    const val SPREAD_MS = 60 * 60_000L

    /**
     * Rows in priority order, each judged against those before it: a work already in [MAX_ROWS_PER_WORK] rows is left out of the
     * next; a row that would begin with the same [FIRST] works as an earlier one gives up its first until it does not; a row
     * with fewer than its minimum left is not shown. A row that keeps its content is left as it is, and counts for the rows
     * after it. Nothing here depends on chance.
     * Not [apart], no row gives way to another here: [withoutRepeats] sees to that, by the order the rows are shown in.
     */
    fun compose(candidates: List<RowCandidate>, rowLimit: Int, apart: Boolean = true): List<HomeRow> {
        val uses = HashMap<MediaId, Int>()
        val beginnings = mutableListOf<Set<MediaId>>()
        val suggested = mutableListOf<Set<MediaId>>()
        val rows = mutableListOf<HomeRow>()
        for (candidate in candidates) {
            var entries = candidate.entries.distinctBy { it.item.id }
            if (!candidate.keepsItsContent) entries = entries.filter { !apart || (uses[it.item.id] ?: 0) < MAX_ROWS_PER_WORK }.take(rowLimit)
            // The two rules each move works; both are applied until neither changes the row (each only removes or reorders, so it ends).
            do {
                val before = entries
                while (apart && !candidate.keepsItsStart && !candidate.keepsItsContent && entries.size >= FIRST && entries.take(FIRST).mapTo(HashSet()) { it.item.id } in beginnings) entries = entries.drop(1)
                if (apart && candidate.discovery) entries = apart(entries, suggested)
            } while (entries != before)
            if (entries.isEmpty() || entries.size < candidate.minimum) continue
            if (candidate.discovery) suggested += entries.take(OVERLAP_SPAN).mapTo(HashSet()) { it.item.id }
            // A show in Latest stands for its new episodes (B-210), as the episodes themselves did: it takes none of the show's two rows.
            entries.forEach { if (it.newEpisodes == null) uses[it.item.id] = (uses[it.item.id] ?: 0) + 1 }
            if (entries.size >= FIRST) beginnings += entries.take(FIRST).mapTo(HashSet()) { it.item.id }
            rows += HomeRow(candidate.id, candidate.title, entries, candidate.seeAll, candidate.reason)
        }
        return rows
    }

    /**
     * [rows], as they are shown from the top, with no film or show twice (Beta 6, item 47): the first row that has it keeps it. An episode
     * counts as its show, and works are told apart by their identity in the library, never by their names. A row that is a whole
     * keeps everything, and counts for the rows after it: what one is in the middle of, new episodes, and a collection. Each other row is filled
     * from what is further back in it, to [rowLimit]; one with nothing of its own left goes, since all of it is above. Recently Added keeps all
     * that is [recent], and is filled to [fill].
     */
    fun withoutRepeats(rows: List<HomeRow>, rowLimit: Int, fill: Int = RECENTLY_ADDED_MINIMUM, recent: (LibraryEntry) -> Boolean = { true }): List<HomeRow> {
        val seen = HashSet<MediaId>()
        fun work(entry: LibraryEntry) = (entry.item as? Episode)?.showId ?: entry.item.id
        return rows.mapNotNull { row ->
            val section = HomeSection.of(row.id)
            val whole = section in WHOLE_ROWS || row.id.startsWith(ChosenRow.Kind.COLLECTION.key + ":")
            val entries = if (whole) row.entries else row.entries.filter { work(it) !in seen }
            val shown = entries.take(if (section == HomeSection.RECENT) maxOf(fill, entries.count(recent)) else rowLimit)
            shown.mapTo(seen, ::work)
            if (shown.isEmpty()) null else row.copy(entries = shown)
        }
    }

    /** What Recently Added says of itself: [size] works, [inWindow] of them from its days. */
    fun recentReason(inWindow: Int, size: Int): String = when {
        inWindow >= size -> "Added to your library in the last $RECENTLY_ADDED_DAYS days, newest first"
        inWindow > 0 -> "Added to your library in the last $RECENTLY_ADDED_DAYS days, then the newest before them, newest first"
        else -> "The last added to your library, newest first"
    }

    private val WHOLE_ROWS = setOf(HomeSection.CONTINUE, HomeSection.NEW_EPISODES, HomeSection.COLLECTIONS)

    /** How many times a row's length is read of it while no title is repeated, so that it is still full without those above. */
    const val SPARE = 4

    /**
     * [entries] arranged so that its first [OVERLAP_SPAN] share at most half with each of [earlier] (AC-HOME-10-5): in order, a work
     * that would make one more than half is passed over for the next. A row that fills its span keeps the passed-over works after
     * it; a shorter one leaves them out, since they would be in its span.
     */
    fun apart(entries: List<LibraryEntry>, earlier: List<Set<MediaId>>): List<LibraryEntry> {
        if (earlier.isEmpty()) return entries
        val allowed = OVERLAP_SPAN / 2
        val head = mutableListOf<LibraryEntry>()
        val shared = IntArray(earlier.size)
        for (entry in entries) {
            if (head.size >= OVERLAP_SPAN) break
            val hits = earlier.indices.filter { entry.item.id in earlier[it] }
            if (hits.all { shared[it] < allowed }) {
                head += entry
                hits.forEach { shared[it]++ }
            }
        }
        if (head.size < OVERLAP_SPAN) return head
        val taken = head.mapTo(HashSet()) { it.item.id }
        return head + entries.filter { it.item.id !in taken }
    }

    /**
     * Whether the newest works' dates say anything: a library's first reading gives all its works one date (or a few minutes'),
     * and a row of "recent" works that all arrived at once is the library in some other order. Shown only when the dates of the
     * newest span more than [SPREAD_MS]. The dates a source gave, when there are any; else when Reflux first saw them.
     */
    fun spread(dated: List<Long>, seen: List<Long>): Boolean {
        val dates = dated.ifEmpty { seen }
        return dates.size >= 2 && dates.max() - dates.min() > SPREAD_MS
    }

    /** Shows the viewer has started that have something added within [NEW_EPISODES_DAYS]; newest first. */
    fun newEpisodes(shows: List<LibraryEntry>, addedAt: Map<MediaId, Long>, now: Long): List<LibraryEntry> =
        shows.filter { it.started && (addedAt[it.item.id]?.let { at -> now - at <= NEW_EPISODES_DAYS * DAY_MS && at <= now + DAY_MS } == true) }
            .sortedWith(compareByDescending<LibraryEntry> { addedAt.getValue(it.item.id) }.thenBy { it.item.id.value })

    /** What was finished within [WATCHED_DAYS], latest first, each work once (a show is one work). */
    fun recentlyWatched(works: List<LibraryEntry>, now: Long): List<LibraryEntry> =
        works.filter { it.watched && (it.lastPlayedAtEpochMs?.let { at -> now - at <= WATCHED_DAYS * DAY_MS } == true) }
            .sortedWith(compareByDescending<LibraryEntry> { it.lastPlayedAtEpochMs }.thenBy { it.item.id.value })

    /** The last work the viewer finished: the one "Because you watched" starts from. */
    fun lastFinished(works: List<LibraryEntry>): LibraryEntry? =
        works.filter { it.watched && it.lastPlayedAtEpochMs != null }.maxWithOrNull(compareBy<LibraryEntry> { it.lastPlayedAtEpochMs }.thenByDescending { it.item.id.value })

    /**
     * Works not begun that have at least [BECAUSE_GENRES] genres with [seed], or belong to its film series ([seriesOf] names the
     * series of a work). Most in common first, then rating, then identity.
     */
    fun because(seed: LibraryEntry, works: List<LibraryEntry>, seriesOf: (MediaId) -> String?): List<LibraryEntry> {
        val genres = seed.metadata?.genres.orEmpty().toSet()
        val series = seriesOf(seed.item.id)
        fun shared(entry: LibraryEntry): Int = entry.metadata?.genres.orEmpty().count { it in genres }
        fun sameSeries(entry: LibraryEntry): Boolean = series != null && seriesOf(entry.item.id) == series
        return works.filter { it.item.id != seed.item.id && !it.watched && !it.started && (shared(it) >= BECAUSE_GENRES || sameSeries(it)) }
            .sortedWith(
                compareByDescending<LibraryEntry> { shared(it) + if (sameSeries(it)) BECAUSE_GENRES else 0 }
                    .thenByDescending { it.metadata?.rating ?: 0.0 }.thenBy { it.item.id.value },
            )
    }

    /** [genres] for a profile whose viewing is [finished]: what the search offer guesses before Home has been made. */
    fun genres(finished: List<LibraryEntry>, films: List<LibraryEntry>, count: Int, fromViewing: Int = 2): Pair<List<String>, Set<String>> =
        genres(Taste.of(finished.filter { it.watched }, now = 0L), films, count, fromViewing)

    /** Favorites not finished, in the order they were marked. */
    fun unwatchedFavorites(favorites: List<LibraryEntry>): List<LibraryEntry> = favorites.filter { !it.watched }

    /**
     * Well rated works never played that have been in the library over [GEM_DAYS]: a work with no date does not qualify,
     * since "in your library for over a month" would be a claim nothing supports. In the day's order, biased to the higher
     * rated: a weighted shuffle without replacement (Efraimidis and Spirakis), each work's weight rising with its rating
     * ([gemWeight]), its random number a function of [seed] and the work, so the same day gives the same order whatever
     * the order read and the next day another; a lower rated work can still come first.
     */
    fun hiddenGems(works: List<LibraryEntry>, addedAt: Map<MediaId, Long>, now: Long, seed: String): List<LibraryEntry> =
        works.filter { entry ->
            (entry.metadata?.rating ?: 0.0) >= GEM_RATING && !entry.watched && !entry.started && entry.lastPlayedAtEpochMs == null &&
                addedAt[entry.item.id]?.let { now - it > GEM_DAYS * DAY_MS } == true
        }.sortedWith(
            compareByDescending<LibraryEntry> { gemKey(it, seed) }.thenBy { it.item.id.value },
        )

    /** How much likelier a work is to come early: [GEM_BIAS] per point of rating above [GEM_RATING], so a 9.0 is about 4.5 times an 8.0. */
    fun gemWeight(rating: Double): Double = kotlin.math.exp(GEM_BIAS * (rating - GEM_RATING))

    /** The work's sort key for the day: ln(u) / weight with u in (0, 1) from the seed, larger first. */
    private fun gemKey(entry: LibraryEntry, seed: String): Double {
        val u = ((stableHash("$seed/${entry.item.id.value}").toLong() and 0xFFFFFFFFL) + 0.5) / 4_294_967_296.0
        return kotlin.math.ln(u) / gemWeight(entry.metadata?.rating ?: GEM_RATING)
    }

    /**
     * Genres for the genre rows: those of the profile's [taste] first, the best supported first (HOME-10: by the works seen in
     * each, so one viewing never goes above more, AC-HOME-10-4), then the library's own most common, each once, [count] at most.
     * The second of the pair names those that came from viewing, for the row's reason.
     */
    fun genres(taste: Taste, films: List<LibraryEntry>, count: Int, fromViewing: Int = 2): Pair<List<String>, Set<String>> {
        val own = taste.genres().take(fromViewing)
        val library = films.flatMap { it.metadata?.genres.orEmpty() }.groupingBy { it }.eachCount()
            .entries.sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key }).map { it.key }
        val all = (own + library).distinct().take(count)
        return all to own.toSet()
    }
}

/** Why a work is in the hero, in the words the hero says it. Each is true of a work only when its rule found it. */
enum class HeroReason(val text: String) {
    CONTINUE("Continue watching"),
    NEW_EPISODE("New episode"),
    ADDED("Added this week"),
    RATED("High rated, not seen yet"),
    FAVORITE("One of your favorites"),
    LIBRARY("From your library"),
}

/** A work in the hero and the rule that put it there. */
data class HeroPick(val entry: LibraryEntry, val reason: HeroReason)

/**
 * What the hero shows. [awayOnly] is true when no work with a backdrop can be played now: the picks are then works that are
 * away, at most [Hero.AWAY_MAX], and the hero says so.
 */
data class HeroSelection(val picks: List<HeroPick>, val awayOnly: Boolean = false) {
    val entries: List<LibraryEntry> get() = picks.map { it.entry }

    companion object {
        val NONE = HeroSelection(emptyList())
    }
}

/** What the hero chooses from, each list in the order its own rule gives it. */
internal class HeroInputs(
    val continuing: List<LibraryEntry> = emptyList(),
    /** Shows the viewer has started, with something added in [HomeRules.NEW_EPISODES_DAYS]; newest first. */
    val newEpisodes: List<LibraryEntry> = emptyList(),
    /** Works added in the last [Hero.ADDED_DAYS]; newest first. Empty where dates say nothing ([HomeRules.spread]). */
    val added: List<LibraryEntry> = emptyList(),
    val favorites: List<LibraryEntry> = emptyList(),
    val library: List<LibraryEntry> = emptyList(),
    /** The profile's taste (HOME-10): it orders the well rated suggestions; an empty one leaves them in the day's order. */
    val taste: Taste = Taste.NONE,
    val seriesOf: (MediaId) -> String? = { null },
)

/**
 * What Home features at its top (HOME-06; DECISIONS.md, "The featured hero" and HERO-DESIGN.md): works with a backdrop, in the
 * order of the claims on the viewer's attention, none twice:
 * 1. what the viewer is in the middle of, one;
 * 2. a new episode of a show the viewer started, at most two;
 * 3. what was added this week, at most two;
 * 4. what is well rated and not seen, in an order of the day, to the number left;
 * 5. what the viewer marked as a favorite, at most two, and then anything else of the library not finished, in the order of the day.
 * At most [MAX] together. Works that can be played now only, while there is one; when there is none, up to [AWAY_MAX] works that
 * are away, and [HeroSelection.awayOnly] says so. Deterministic: the same library, profile and day give the same picks whatever
 * order they are read in, ties go by identity and never by title.
 */
internal object Hero {
    const val MAX = 10
    const val AWAY_MAX = 3
    const val NEW_EPISODES_MAX = 2
    const val ADDED_MAX = 2
    const val FAVORITES_MAX = 2
    const val ADDED_DAYS = HomeRules.RECENTLY_ADDED_DAYS
    const val RATING_FLOOR = 7.0

    /** The best rated this many are shuffled for the day; the rest wait. */
    const val POOL = 20

    fun select(inputs: HeroInputs, day: Long, viewer: String): HeroSelection {
        val usable = (inputs.continuing + inputs.newEpisodes + inputs.added + inputs.favorites + inputs.library).filter { it.featurable() }
        if (usable.isEmpty()) return HeroSelection.NONE
        val awayOnly = usable.none { it.availability == Availability.AVAILABLE }
        val limit = if (awayOnly) AWAY_MAX else MAX
        fun List<LibraryEntry>.hero() = filter { it.featurable() && (awayOnly || it.availability == Availability.AVAILABLE) }
        val seed = homeSeed(viewer, day)
        val picks = LinkedHashMap<MediaId, HeroPick>()
        fun claim(entries: List<LibraryEntry>, reason: HeroReason, most: Int) {
            var taken = 0
            for (entry in entries) {
                if (taken >= most || picks.size >= limit) break
                if (entry.item.id in picks) continue
                picks[entry.item.id] = HeroPick(entry, reason)
                taken++
            }
        }
        claim(inputs.continuing.hero(), HeroReason.CONTINUE, 1)
        claim(inputs.newEpisodes.hero(), HeroReason.NEW_EPISODE, NEW_EPISODES_MAX)
        claim(inputs.added.hero(), HeroReason.ADDED, ADDED_MAX)
        val favorites = inputs.favorites.hero().filter { it.item.id !in picks }.take(FAVORITES_MAX)
        val rated = inputs.library.hero()
            .filter { !it.watched && !it.started && (it.metadata?.rating ?: 0.0) >= RATING_FLOOR && it.item.id !in picks }
            .distinctBy { it.item.id }
            .sortedWith(compareByDescending<LibraryEntry> { it.metadata?.rating ?: 0.0 }.thenBy { it.item.id.value }).take(POOL)
        // The best match to the profile's taste first, ties in the day's order (HOME-10); nothing finished is among them.
        claim(inputs.taste.rank(rated, inputs.seriesOf) { dailyOrder(it, seed) }, HeroReason.RATED, (limit - picks.size - favorites.size).coerceAtLeast(0))
        claim(favorites, HeroReason.FAVORITE, FAVORITES_MAX)
        // Anything else of the library with a backdrop that the profile has not finished fills a small library's hero. What it
        // finished is never suggested again (AC-HOME-10-2, D-77): a hero with nothing left to suggest shows fewer, or none.
        val rest = (inputs.library.hero() + inputs.favorites.hero()).filter { it.item.id !in picks && !it.watched }.distinctBy { it.item.id }
        claim(dailyOrder(rest, seed), HeroReason.LIBRARY, limit)
        return HeroSelection(picks.values.toList(), awayOnly)
    }

    private fun LibraryEntry.featurable(): Boolean =
        artwork.containsKey(ArtworkKind.BACKDROP) && (item is Movie || item is Show || item.kind == MediaKind.EPISODE)
}
