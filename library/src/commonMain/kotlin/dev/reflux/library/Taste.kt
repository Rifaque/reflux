package dev.reflux.library

import dev.reflux.core.model.MediaId
import dev.reflux.core.model.Show

/**
 * What the active profile's own viewing says it likes (HOME-10): a weight per genre, film series and kind, from the works it
 * finished or started, computed on the device from what Home has already read. Nothing here reads, keeps or sends anything.
 *
 * Each facet's [Support] counts the distinct works behind it first, finished or started alike, and only then how lately they
 * were seen, so a single viewing never puts a facet above one backed by more works (AC-HOME-10-4, D-78): recency orders facets
 * with the same number of works only.
 * A profile with no viewing has an empty taste ([isEmpty]), and nothing ranked by it claims a personal reason (AC-HOME-10-3).
 * Deterministic: the same entries and [now] give the same taste whatever order they come in.
 */
internal class Taste private constructor(
    private val genres: Map<String, Support>,
    private val series: Map<String, Support>,
    private val kinds: Map<Kind, Support>,
) {
    /** A film or a show: what a profile that mostly watches one is offered more of. */
    enum class Kind { FILM, SHOW }

    /**
     * What of the profile's viewing stands behind a facet: [works], the distinct works seen in it, finished or started; [finished],
     * those of them finished; [weight], the works weighed (a finished one 1, a started one [STARTED_SHARE]), for scoring a work;
     * and [lately], that weight by how recently each was played. Compared by [works], then [lately] (D-78).
     */
    data class Support(val works: Int, val finished: Int, val weight: Double, val lately: Double) : Comparable<Support> {
        override fun compareTo(other: Support): Int = compareValuesBy(this, other, { it.works }, { it.lately })

        operator fun plus(other: Support) = Support(works + other.works, finished + other.finished, weight + other.weight, lately + other.lately)
    }

    val isEmpty: Boolean get() = genres.isEmpty() && series.isEmpty()

    /** The genres of the profile's viewing, the best supported first, ties by name. */
    fun genres(): List<String> = genres.entries.sortedWith(compareByDescending<Map.Entry<String, Support>> { it.value }.thenBy { it.key }).map { it.key }

    fun genre(name: String): Support? = genres[name]

    /** How many of the profile's works are in [genre]: a single one is not enough to say the profile likes it. */
    fun backs(genre: String): Boolean = (genres[genre]?.works ?: 0) >= SAYS_SOMETHING

    /** Whether the profile finished anything in [genre], or only started (R2: a row's reason says which). */
    fun finishedIn(genre: String): Boolean = (genres[genre]?.finished ?: 0) > 0

    /**
     * How well a work [entry] matches the taste: its genres' support, its series' (counted [SERIES_WEIGHT] times, a series being
     * the closest likeness there is) and its kind's, each by works seen. Zero for an empty taste or a work sharing nothing.
     */
    fun score(entry: LibraryEntry, seriesOf: (MediaId) -> String? = { null }): Double {
        val ofGenres = entry.metadata?.genres.orEmpty().distinct().sumOf { genres[it]?.weight ?: 0.0 }
        val ofSeries = seriesOf(entry.item.id)?.let { series[it]?.weight }?.times(SERIES_WEIGHT) ?: 0.0
        val ofKind = (kinds[kindOf(entry)]?.weight ?: 0.0) * KIND_WEIGHT
        return ofGenres + ofSeries + ofKind
    }

    /**
     * [works] best matched first: by [score], then [tieBreak]'s order (the day's, where the caller wants one). Works the profile
     * finished are left out: discovery never offers again what was seen (AC-HOME-10-2).
     */
    fun rank(works: List<LibraryEntry>, seriesOf: (MediaId) -> String? = { null }, tieBreak: (List<LibraryEntry>) -> List<LibraryEntry> = { it }): List<LibraryEntry> {
        val fresh = tieBreak(works.filter { !it.watched }.distinctBy { it.item.id })
        val position = fresh.withIndex().associate { it.value.item.id to it.index }
        return fresh.sortedWith(compareByDescending<LibraryEntry> { score(it, seriesOf) }.thenBy { position.getValue(it.item.id) })
    }

    companion object {
        /** A started work counts this much of a finished one. */
        const val STARTED_SHARE = 0.5

        /** After this many days a viewing counts half as much toward [Support.lately]; never toward [Support.works] or [Support.weight]. */
        const val HALF_LIFE_DAYS = 90.0

        /** A viewing with no date counts toward [Support.lately] as one this many half-lives old. */
        const val UNDATED_HALF_LIVES = 2.0

        /** The works a genre needs for the taste to speak for it. */
        const val SAYS_SOMETHING = 2
        const val SERIES_WEIGHT = 2.0
        const val KIND_WEIGHT = 0.25

        val NONE = Taste(emptyMap(), emptyMap(), emptyMap())

        /**
         * The taste of [viewed], the profile's works (films and shows; a show stands for its episodes), at [now]. Only works finished
         * or started count; [seriesOf] names a film's series.
         */
        fun of(viewed: List<LibraryEntry>, now: Long, seriesOf: (MediaId) -> String? = { null }): Taste {
            val genres = HashMap<String, Support>()
            val series = HashMap<String, Support>()
            val kinds = HashMap<Kind, Support>()
            for (entry in viewed.distinctBy { it.item.id }) {
                val share = when {
                    entry.watched -> 1.0
                    entry.started -> STARTED_SHARE
                    else -> continue
                }
                val support = Support(1, if (entry.watched) 1 else 0, share, share * recency(entry.lastPlayedAtEpochMs, now))
                entry.metadata?.genres.orEmpty().distinct().forEach { genres.merge(it, support, Support::plus) }
                seriesOf(entry.item.id)?.let { series.merge(it, support, Support::plus) }
                kinds.merge(kindOf(entry), support, Support::plus)
            }
            return if (genres.isEmpty() && series.isEmpty()) NONE else Taste(genres, series, kinds)
        }

        /** 1 for a viewing now, half after [HALF_LIFE_DAYS]; a date in the future counts as now. */
        fun recency(playedAt: Long?, now: Long): Double {
            val halfLives = if (playedAt == null) UNDATED_HALF_LIVES else (now - playedAt).coerceAtLeast(0) / (HALF_LIFE_DAYS * DAY_MS)
            return kotlin.math.exp(-kotlin.math.ln(2.0) * halfLives)
        }

        private fun kindOf(entry: LibraryEntry): Kind = if (entry.item is Show) Kind.SHOW else Kind.FILM
    }
}
