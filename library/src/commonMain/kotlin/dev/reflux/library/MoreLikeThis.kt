package dev.reflux.library

import dev.reflux.core.metadata.CreditRole
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.Movie
import dev.reflux.core.model.Show
import kotlin.math.abs

/**
 * What the rule of "More like this" knows of one work: nothing it has to look up, so the same facts always give the same row.
 * [makers] are a film's directors or a show's creators; [lead] its first billed actors.
 */
data class Resemblance(
    val id: MediaId,
    val title: String,
    val year: Int?,
    val genres: List<String> = emptyList(),
    /** The series or franchise it belongs to, by name. */
    val series: String? = null,
    val makers: List<String> = emptyList(),
    val lead: List<String> = emptyList(),
    val watched: Boolean = false,
    /** Whether any copy of it can be played now. */
    val playable: Boolean = true,
    val show: Boolean = false,
)

/** Why a work is in the row, in the order the rule prefers: its series first, then who made or is in it, then what it is about and when. */
enum class Likeness { SERIES, PEOPLE, GENRES }

/** A work in the row and the reason it is there, which the rule has checked against both works. */
data class Like(val id: MediaId, val why: String, val likeness: Likeness)

/**
 * "More like this" (DETAIL-02): works of the same series first, then those that share a director or leading actors, then those
 * that share at least two genres and come from a near period. Never the work itself, one that cannot be played, or one twice;
 * works already watched come after the others; fewer than [MINIMUM] means no row at all.
 *
 * Worked out from the library alone, on the device: nothing is asked of anyone, and nothing here is random, so the same work in
 * the same library gives the same row in the same order.
 */
object MoreLikeThis {
    const val MINIMUM = 3
    const val LIMIT = 12

    /** How many years apart two works may be and still be of a near period. */
    const val NEAR_YEARS = 10

    /** How many of a cast's first names count as its leading actors. */
    const val LEADING = 3

    fun of(work: Resemblance, among: List<Resemblance>): List<Like> {
        val found = among.asSequence()
            .filter { it.id != work.id && it.playable }
            .distinctBy { it.id }
            .distinctBy { it.title.trim().lowercase() to it.year }
            .mapNotNull { candidate -> match(work, candidate)?.let { Ranked(candidate, it) } }
            .sortedWith(
                compareBy<Ranked> { it.candidate.watched }
                    .thenBy { it.match.likeness }
                    .thenByDescending { it.match.strength }
                    .thenBy { years(work, it.candidate) }
                    .thenBy { it.candidate.title.lowercase() }
                    .thenBy { it.candidate.id.value },
            )
            .take(LIMIT)
            .map { Like(it.candidate.id, it.match.why, it.match.likeness) }
            .toList()
        return if (found.size < MINIMUM) emptyList() else found
    }

    private class Ranked(val candidate: Resemblance, val match: Match)

    private class Match(val likeness: Likeness, val strength: Int, val why: String)

    private fun years(work: Resemblance, other: Resemblance): Int =
        if (work.year != null && other.year != null) abs(work.year - other.year) else Int.MAX_VALUE

    private fun match(work: Resemblance, other: Resemblance): Match? {
        val series = work.series?.takeIf { it.isNotBlank() }
        if (series != null && other.series?.trim().equals(series.trim(), ignoreCase = true)) return Match(Likeness.SERIES, 1, "Same series: $series")

        val makers = shared(work.makers, other.makers)
        val actors = shared(work.lead.take(LEADING), other.lead.take(LEADING))
        if (makers.isNotEmpty() || actors.isNotEmpty()) {
            val why = if (makers.isNotEmpty()) (if (work.show) "Same creator: " else "Same director: ") + names(makers) else "With " + names(actors)
            return Match(Likeness.PEOPLE, makers.size * 10 + actors.size, why)
        }

        val genres = shared(work.genres, other.genres)
        if (genres.size >= 2 && years(work, other) <= NEAR_YEARS) {
            val from = other.year?.let { ", from $it" }.orEmpty()
            return Match(Likeness.GENRES, genres.size, "Both " + names(genres.take(2)) + from)
        }
        return null
    }

    /** What both lists name, in the first one's order and spelling, compared without regard to case. */
    private fun shared(first: List<String>, second: List<String>): List<String> {
        val other = second.map { it.trim().lowercase() }.toSet()
        return first.map { it.trim() }.filter { it.isNotEmpty() && it.lowercase() in other }.distinctBy { it.lowercase() }
    }

    private fun names(list: List<String>): String = when (list.size) {
        1 -> list[0]
        2 -> "${list[0]} and ${list[1]}"
        else -> list.dropLast(1).joinToString(", ") + " and " + list.last()
    }
}

/**
 * The row for [itemId]'s page, from the active profile's library as [scope] has it: a film's from the other films, a show's from
 * the other shows. Empty for anything else, and when there are not enough.
 */
fun Library.moreLikeThis(itemId: MediaId, scope: LibraryScope = LibraryScope.Unified): List<Pair<LibraryEntry, Like>> {
    val entry = entry(itemId, scope) ?: return emptyList()
    val show = entry.item is Show
    if (!show && entry.item !is Movie) return emptyList()
    val franchise = if (show) null else franchiseOf(itemId)
    val inSeries = franchise?.let { collectionEntries(it).map { member -> member.item.id }.toSet() }.orEmpty()

    fun resemblance(of: LibraryEntry, series: String?): Resemblance {
        val credits = credits(of.item.id)
        val makerRole = if (show) CreditRole.CREATOR else CreditRole.DIRECTOR
        return Resemblance(
            id = of.item.id,
            title = of.item.title,
            year = (of.item as? Movie)?.year ?: (of.item as? Show)?.year ?: of.metadata?.releaseDate?.year,
            genres = of.metadata?.genres.orEmpty(),
            series = series,
            makers = credits.filter { it.role == makerRole }.map { it.name },
            lead = credits.filter { it.role == CreditRole.ACTOR }.map { it.name },
            watched = of.watched,
            playable = of.availability != Availability.UNAVAILABLE,
            show = show,
        )
    }

    val work = resemblance(entry, franchise?.name)
    val others = (if (show) shows(scope) else movies(scope)).filter { it.item.id != itemId }
    val chosen = MoreLikeThis.of(work, others.map { resemblance(it, franchise?.name?.takeIf { _ -> it.item.id in inSeries }) })
    val byId = others.associateBy { it.item.id }
    return chosen.mapNotNull { like -> byId[like.id]?.let { it to like } }
}
