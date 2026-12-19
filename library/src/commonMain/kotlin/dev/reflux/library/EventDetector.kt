package dev.reflux.library

/** One file version a source holds now, with the work it belongs to (BG-01). */
data class WorkFact(
    val versionId: String,
    val sizeBytes: Long,
    val modifiedAt: Long,
    val itemId: String,
    val isEpisode: Boolean,
    val title: String,
    val year: Int?,
    /** The work's identity: a film's, or an episode's by its show, season and number. */
    val workKey: String,
    val showTitle: String?,
    val showKey: String?,
    val season: Int?,
    val episode: Int?,
) {
    /** A file by its size and time, wherever it lies: a rename or a move is not an addition. */
    val signature: String get() = "s:$sizeBytes:$modifiedAt"
    val versionKey: String get() = "v:$versionId"
    val workKnownKey: String get() = "w:$workKey"
}

/** What has been accounted for already. */
interface KnownWork {
    fun has(key: String): Boolean
    fun hasPrefix(prefix: String): Boolean
}

/** An event found, before it is written for each profile that may hear of it. [keys] are what it stands for; each is told once. */
data class NewsDraft(
    val kind: NewsKind,
    val groupKey: String,
    val subject: String,
    val detail: String,
    val season: Int?,
    val firstNumber: Int?,
    val lastNumber: Int?,
    val count: Int,
    val itemId: String?,
    val keys: List<String>,
)

/**
 * Which files are news: the pure part of BG-01, with no I/O. A file is not news when it, or one of the same size and time, or the work
 * it is a copy of, was accounted for before: a rename, a move, a correction of what a work is, and a second copy of an episode that
 * is held already give nothing (AC-BG-01-3, AC-NOTIF-02-2).
 */
object EventDetector {
    /** More works than this in one pass are one message about the library (NOTIF-05). */
    const val LIBRARY_LIMIT = 25

    /** Episodes that arrive together to make a season of a show that had none (NOTIF-02). */
    const val SEASON_MINIMUM = 3

    fun detect(facts: List<WorkFact>, known: KnownWork, sourceId: String, sourceName: String, day: Long): List<NewsDraft> {
        val fresh = facts.filter { !known.has(it.versionKey) && !known.has(it.signature) && !known.has(it.workKnownKey) }
            .distinctBy { it.workKey }
        if (fresh.isEmpty()) return emptyList()
        if (fresh.size > LIBRARY_LIMIT) {
            return listOf(NewsDraft(NewsKind.LIBRARY_UPDATED, "lib:$sourceId", sourceName, sourceName, null, null, null, fresh.size, null, listOf("lib:$sourceId:$day") + fresh.map { it.workKnownKey }))
        }
        val drafts = mutableListOf<NewsDraft>()
        val movies = fresh.filter { !it.isEpisode }
        if (movies.isNotEmpty()) {
            drafts += NewsDraft(
                NewsKind.MOVIE_ADDED, "movies:$sourceId", movies.first().title, movies.take(NewsText.MAX_TITLES).joinToString("\n") { it.title },
                null, null, null, movies.size, movies.singleOrNull()?.itemId, movies.map { it.workKnownKey },
            )
        }
        for ((place, episodes) in fresh.filter { it.isEpisode && it.showKey != null }.groupBy { it.showKey!! to it.season }) {
            val (showKey, season) = place
            val numbers = episodes.mapNotNull { it.episode }
            val show = episodes.first().showTitle ?: episodes.first().title
            val group = "show:$showKey:${season ?: 0}"
            val wholeSeason = episodes.size >= SEASON_MINIMUM && !known.hasPrefix("w:ep:$showKey:${season ?: 0}:")
            drafts += NewsDraft(
                if (wholeSeason) NewsKind.SEASON_ADDED else NewsKind.EPISODE_ADDED, group, show, "", season,
                numbers.minOrNull(), numbers.maxOrNull(), episodes.size, episodes.singleOrNull()?.itemId,
                (if (wholeSeason) listOf("season:$showKey:${season ?: 0}") else emptyList()) + episodes.map { it.workKnownKey },
            )
        }
        return drafts
    }

    /** The key a work is known by. */
    fun workKey(isEpisode: Boolean, identity: String?, titleKey: String, year: Int?, showKey: String?, season: Int?, episode: Int?): String =
        if (isEpisode) "ep:${showKey ?: titleKey}:${season ?: 0}:${episode ?: 0}" else "mv:${identity ?: "$titleKey:${year ?: 0}"}"
}
