package dev.reflux.library

import dev.reflux.core.identify.TitleText
import dev.reflux.core.metadata.Credit
import dev.reflux.core.metadata.CreditRole
import dev.reflux.core.metadata.EpisodeMetadata
import dev.reflux.core.metadata.MatchEvidence
import dev.reflux.core.metadata.MatchResult
import dev.reflux.core.metadata.MetadataField
import dev.reflux.core.metadata.Provenance
import dev.reflux.core.metadata.MetadataKind
import dev.reflux.core.metadata.MetadataMatcher
import dev.reflux.core.metadata.MetadataProvider
import dev.reflux.core.metadata.MetadataQuery
import dev.reflux.core.metadata.ProviderRef
import dev.reflux.core.metadata.RemoteArtwork
import dev.reflux.core.metadata.SeasonMetadata
import dev.reflux.core.metadata.WorkMetadata
import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.CalendarDate
import dev.reflux.core.model.MediaKind
import dev.reflux.library.db.Item
import dev.reflux.library.db.Metadata
import dev.reflux.library.db.RefluxDatabase

/** Descriptive metadata of a work as stored by Reflux. */
data class ItemMetadata(
    /** The provider entry for movies and shows; null for seasons and episodes. */
    val ref: ProviderRef?,
    val title: String?,
    val originalTitle: String?,
    val overview: String?,
    val tagline: String?,
    val genres: List<String>,
    val runtimeMinutes: Int?,
    val releaseDate: CalendarDate?,
    val rating: Double?,
    val contentRating: String?,
    val externalIds: Map<String, String>,
    /** A show's last air date. */
    val endDate: CalendarDate? = null,
    /** A show's networks, or a film's studios. */
    val studios: List<String> = emptyList(),
    /** How the provider entry was found, when there is one. */
    val evidence: MatchEvidence? = null,
    /** Where each value came from (core MetadataResolver). */
    val provenance: Map<MetadataField, Provenance> = emptyMap(),
)

/** Outcome of a metadata refresh. */
data class MetadataReport(
    val matched: Int = 0,
    /** Works with several plausible candidates, left for the Identify flow. */
    val ambiguous: Int = 0,
    val unmatched: Int = 0,
    val episodes: Int = 0,
    /** The provider could not be reached; the refresh stopped early and will resume next time. */
    val offline: Boolean = false,
)

internal enum class AttemptOutcome { MATCHED, AMBIGUOUS, NO_MATCH }

/**
 * Enriches identified works with provider metadata and artwork.
 *
 * Network calls happen outside database transactions; each work is stored atomically once fetched.
 * Identity is never changed here: providers describe works, the deterministic identifier defines them.
 */
internal class MetadataSync(database: RefluxDatabase, private val now: () -> Long) {
    private val queries = database.libraryQueries
    private val db = database

    suspend fun refresh(provider: MetadataProvider, language: String, limit: Int, retryAfterMs: Long): MetadataReport {
        var report = MetadataReport()
        val retryBefore = now() - retryAfterMs
        try {
            for (row in queries.worksNeedingMetadata(provider.id, retryBefore, limit.toLong()).executeAsList()) {
                report = when (refreshWork(row, provider, language, pinned = null)) {
                    AttemptOutcome.MATCHED -> report.copy(matched = report.matched + 1)
                    AttemptOutcome.AMBIGUOUS -> report.copy(ambiguous = report.ambiguous + 1)
                    AttemptOutcome.NO_MATCH -> report.copy(unmatched = report.unmatched + 1)
                }
            }
            for (showId in queries.showsWithEpisodesNeedingMetadata(retryBefore, limit.toLong()).executeAsList()) {
                val ref = queries.metadataOf(showId).executeAsOneOrNull()?.provider_ref?.let(ProviderRef::parse) ?: continue
                if (ref.provider != provider.id) continue
                report = report.copy(episodes = report.episodes + syncEpisodes(showId, ref, provider, language, onlyMissing = true))
            }
        } catch (_: dev.reflux.core.metadata.MetadataUnavailableException) {
            return report.copy(offline = true)
        }
        return report
    }

    /**
     * Looks up one movie or show, strongest evidence first (docs/product/METADATA.md, "Matching evidence"): the entry the
     * user chose, then one already matched (a refresh re-reads it and never searches again, so a weaker guess
     * cannot replace it), then IDs in names or from a server, then a title search. [pinned] forces an entry (from
     * the Identify flow).
     */
    suspend fun refreshWork(row: Item, provider: MetadataProvider, language: String, pinned: ProviderRef?): AttemptOutcome {
        val kind = if (row.kind == MediaKind.SHOW.name) MetadataKind.SHOW else MetadataKind.MOVIE
        val hints = decodePairs(row.external_hints)
        var score = 1.0
        val known = queries.metadataOf(row.id).executeAsOneOrNull()
        val chosen = pinned ?: queries.metadataPinOf(row.id).executeAsOneOrNull()?.let(ProviderRef::parse)?.takeIf { it.provider == provider.id }
        var evidence = MatchEvidence.USER
        val hinted = hints[provider.id]?.let { ProviderRef(provider.id, kind, it) }
        // What is known stands unless the provider's own ID is now named and what is known is weaker than that.
        val knownRef = known?.provider_ref?.let(ProviderRef::parse)?.takeIf { it.provider == provider.id && it.kind == kind }
            ?.takeIf { hinted == null || (known.evidence() ?: MatchEvidence.TITLE) <= MatchEvidence.PROVIDER_ID }
        // A work matched with another provider (the one Reflux used before) keeps the catalog IDs that entry gave
        // (IMDb, TMDB, TVDB): they find the same work here, so the change of provider never falls back to a guess.
        val carried = known?.takeIf { knownRef == null && ProviderRef.parse(it.provider_ref)?.let { old -> old.provider != provider.id && old.kind == kind } == true }
        val ref = chosen
            ?: knownRef?.also { evidence = known.evidence() ?: MatchEvidence.TITLE; score = known.match_score }
            ?: hinted?.also { evidence = MatchEvidence.PROVIDER_ID }
            ?: hints.entries.firstNotNullOfOrNull { (source, id) -> provider.findByExternalId(kind, source, id) }?.also { evidence = MatchEvidence.EXTERNAL_ID }
            ?: carried?.let { old ->
                decodePairs(old.external_ids).entries.firstNotNullOfOrNull { (source, id) ->
                    if (source == provider.id) ProviderRef(provider.id, kind, id) else provider.findByExternalId(kind, source, id)
                }?.also { found ->
                    // What the viewer chose stays theirs: the choice is carried to the same work's entry here.
                    val wasChosen = old.evidence() == MatchEvidence.USER
                    evidence = if (wasChosen) MatchEvidence.USER else MatchEvidence.EXTERNAL_ID
                    if (wasChosen) queries.pinMetadata(row.id, found.toString())
                }
            }
            ?: run {
                val query = MetadataQuery(kind, row.title, row.year?.toInt(), hints, language)
                when (val result = MetadataMatcher.match(query, provider.search(query))) {
                    is MatchResult.Accepted -> result.candidate.ref.also {
                        score = result.score
                        evidence = if (row.year != null) MatchEvidence.TITLE_YEAR else MatchEvidence.TITLE
                    }
                    is MatchResult.Ambiguous -> return record(row.id, AttemptOutcome.AMBIGUOUS)
                    MatchResult.NoMatch -> return record(row.id, AttemptOutcome.NO_MATCH)
                }
            }
        // An entry the provider no longer has keeps what was known of it: nothing better has been learned.
        val details = provider.details(ref, language) ?: return record(row.id, if (known != null) AttemptOutcome.MATCHED else AttemptOutcome.NO_MATCH)
        store(row.id, details, score, provider.id, language, evidence)
        if (kind == MetadataKind.SHOW) syncEpisodes(row.id, ref, provider, language, evidence = evidence)
        return AttemptOutcome.MATCHED
    }

    /**
     * Re-reads matched works whose provider metadata is older than [staleAfterMs], a few at a time, oldest first.
     * Only the entry already matched is read again; a failure keeps everything as it was.
     */
    suspend fun refreshStale(provider: MetadataProvider, language: String, staleAfterMs: Long, limit: Int, retryAfterMs: Long): Int {
        val rows = queries.staleMetadata(now() - staleAfterMs, now() - retryAfterMs, limit.toLong()).executeAsList()
        var refreshed = 0
        for (row in rows) {
            if (refreshWork(row, provider, language, pinned = null) == AttemptOutcome.MATCHED) refreshed++
        }
        return refreshed
    }

    /** A source may be read again while a provider is asked: a work that is no longer in the library has nothing written for it. */
    private fun gone(itemId: String): Boolean = queries.itemById(itemId).executeAsOneOrNull() == null

    private fun record(itemId: String, outcome: AttemptOutcome): AttemptOutcome {
        db.transaction { if (!gone(itemId)) queries.recordMetadataAttempt(itemId, now(), outcome.name) }
        return outcome
    }

    private fun store(itemId: String, details: WorkMetadata, score: Double, providerId: String, language: String, evidence: MatchEvidence) =
        db.transaction {
            if (gone(itemId)) return@transaction
            retireOtherProvider(itemId, providerId)
            queries.upsertMetadata(
                item_id = itemId,
                provider_ref = details.ref.toString(),
                title = details.title,
                sort_key = TitleText.sortKey(details.title),
                original_title = details.originalTitle,
                overview = details.overview,
                tagline = details.tagline,
                genres = details.genres.joinToString("\n"),
                runtime_minutes = details.runtimeMinutes?.toLong(),
                release_date = details.releaseDate?.toString(),
                rating = details.rating,
                content_rating = details.contentRating,
                external_ids = encodePairs(details.externalIds),
                collection_id = details.collection?.id,
                episode_count = null,
                match_score = score,
                fetched_at = now(),
                match_evidence = evidence.name,
                end_date = details.endDate?.toString(),
                studios = details.studios.joinToString("\n"),
            )
            details.collection?.let { queries.upsertProviderCollection(it.id, it.name, it.posterUrl, it.backdropUrl) }
            queries.deleteCredits(itemId)
            selectCredits(details.credits).forEachIndexed { index, credit ->
                queries.insertCredit(itemId, index.toLong(), credit.name, credit.role.name, credit.character, credit.profileUrl)
            }
            storeArtwork(itemId, providerId, chooseArtwork(details.artwork, language))
            queries.recordMetadataAttempt(itemId, now(), AttemptOutcome.MATCHED.name)
        }

    /**
     * When an entry from another provider (the one Reflux used before) is replaced, that provider's pictures go with
     * it, so the two never compete as witnesses and nothing is fetched from a provider Reflux no longer uses. Until it
     * is replaced, the old entry and its cached pictures stay: a provider failing or out of reach removes nothing.
     */
    private fun retireOtherProvider(itemId: String, providerId: String) {
        val previous = queries.metadataOf(itemId).executeAsOneOrNull()?.provider_ref?.substringBefore(':')
            ?.takeIf { it.isNotBlank() && it != providerId } ?: return
        queries.deleteArtworkOfItemByOrigin(itemId, previous)
    }

    private fun storeArtwork(itemId: String, providerId: String, artwork: Map<ArtworkKind, String>) {
        queries.deleteArtworkOfItemByOrigin(itemId, providerId)
        artwork.forEach { (kind, url) -> queries.upsertArtwork(itemId, kind.name, providerId, null, url) }
    }

    /**
     * Fetches season and episode metadata for the seasons present in the library. With [onlyMissing], only
     * episodes without metadata (and their seasons) are fetched. Returns the number of episodes stored.
     */
    suspend fun syncEpisodes(
        showId: String,
        ref: ProviderRef,
        provider: MetadataProvider,
        language: String,
        onlyMissing: Boolean = false,
        evidence: MatchEvidence? = null,
        /** Only this season and its episodes. */
        onlySeason: Int? = null,
    ): Int {
        // Seasons and episodes are as certain as the show's entry: the user's, where they chose the show.
        val known = evidence ?: queries.metadataOf(showId).executeAsOneOrNull()?.evidence()
        val rows = queries.presentSeasonsAndEpisodesOfShow(showId).executeAsList()
        val described = if (onlyMissing) {
            queries.metadataOfItems(rows.map { it.id }).executeAsList().map { it.item_id }.toSet()
        } else {
            emptySet()
        }
        val episodes = rows.filter { it.kind == MediaKind.EPISODE.name && it.id !in described }
            .filter { onlySeason == null || it.season_number?.toInt() == onlySeason }
        val wantedSeasons = episodes.map { it.season_number!!.toInt() }.toSet()
        val seasons = rows.filter { it.kind == MediaKind.SEASON.name && it.season_number!!.toInt() in wantedSeasons }
            .associateBy { it.season_number!!.toInt() }
        val fetched = mutableMapOf<Int, SeasonMetadata?>()
        suspend fun season(number: Int): SeasonMetadata? = fetched.getOrPut(number) { provider.season(ref, number, language) }

        var stored = 0
        for ((number, seasonRow) in seasons) {
            val metadata = season(number) ?: continue
            storeSeason(seasonRow.id, metadata, provider.id, known)
        }
        for (episode in episodes) {
            val match = when {
                episode.episode_number != null ->
                    season(episode.season_number!!.toInt())?.episodes?.firstOrNull { it.episodeNumber.toLong() == episode.episode_number }
                episode.absolute_number != null -> absoluteEpisode(episode.absolute_number.toInt(), ::season)
                episode.air_date != null -> datedEpisode(showId, CalendarDate.parse(episode.air_date), ::season)
                else -> null
            }
            if (match == null) {
                record(episode.id, AttemptOutcome.NO_MATCH)
            } else {
                storeEpisode(episode.id, match, ref, provider.id, known)
                stored++
            }
        }
        return stored
    }

    /**
     * Daily shows: providers number seasons either by year (2024) or sequentially from the first air year.
     * Both candidates are tried and the episode is matched by its air date.
     */
    private suspend fun datedEpisode(showId: String, date: CalendarDate?, season: suspend (Int) -> SeasonMetadata?): EpisodeMetadata? {
        date ?: return null
        val firstYear = queries.metadataOf(showId).executeAsOneOrNull()?.release_date?.let(CalendarDate::parse)?.year
        val candidates = listOfNotNull(firstYear?.let { date.year - it + 1 }?.takeIf { it > 0 }, date.year).distinct()
        return candidates.firstNotNullOfOrNull { number -> season(number)?.episodes?.firstOrNull { it.airDate == date } }
    }

    /** Maps an absolute episode number onto provider seasons (season 1 onwards, specials excluded). */
    private suspend fun absoluteEpisode(number: Int, season: suspend (Int) -> SeasonMetadata?): EpisodeMetadata? {
        var remaining = number
        var seasonNumber = 1
        while (seasonNumber <= MAX_SEASONS_FOR_ABSOLUTE) {
            val metadata = season(seasonNumber) ?: return null
            val sorted = metadata.episodes.sortedBy { it.episodeNumber }
            if (remaining <= sorted.size) return sorted[remaining - 1]
            remaining -= sorted.size
            seasonNumber++
        }
        return null
    }

    private fun storeSeason(itemId: String, season: SeasonMetadata, providerId: String, evidence: MatchEvidence?) = db.transaction {
        if (gone(itemId)) return@transaction
        retireOtherProvider(itemId, providerId)
        val today = todayFromClock()
        val aired = season.episodes.count { episode -> episode.airDate.let { it == null || it <= today } }
        upsertSimple(
            itemId, season.title, season.overview, season.airDate, null, "$providerId:season:${season.number}",
            episodeCount = aired.takeIf { season.episodes.isNotEmpty() }, evidence = evidence,
        )
        storeArtwork(itemId, providerId, listOfNotNull(season.posterUrl?.let { ArtworkKind.POSTER to it }).toMap())
    }

    private fun storeEpisode(itemId: String, episode: EpisodeMetadata, show: ProviderRef, providerId: String, evidence: MatchEvidence?) = db.transaction {
        if (gone(itemId)) return@transaction
        retireOtherProvider(itemId, providerId)
        upsertSimple(
            itemId, episode.title, episode.overview, episode.airDate, episode.runtimeMinutes,
            "$show/${episode.seasonNumber}/${episode.episodeNumber}", rating = episode.rating, evidence = evidence,
        )
        // An episode's credits are its guest cast, a few names, never the show's whole cast again.
        queries.deleteCredits(itemId)
        episode.guestStars.forEachIndexed { index, credit ->
            queries.insertCredit(itemId, index.toLong(), credit.name, credit.role.name, credit.character, credit.profileUrl)
        }
        storeArtwork(itemId, providerId, listOfNotNull(episode.stillUrl?.let { ArtworkKind.THUMBNAIL to it }).toMap())
        queries.recordMetadataAttempt(itemId, now(), AttemptOutcome.MATCHED.name)
    }

    private fun upsertSimple(
        itemId: String,
        title: String?,
        overview: String?,
        date: CalendarDate?,
        runtime: Int?,
        ref: String,
        episodeCount: Int? = null,
        rating: Double? = null,
        evidence: MatchEvidence? = null,
    ) {
        queries.upsertMetadata(
            item_id = itemId, provider_ref = ref, title = title, sort_key = title?.let(TitleText::sortKey),
            original_title = null, overview = overview, tagline = null, genres = "", runtime_minutes = runtime?.toLong(),
            release_date = date?.toString(), rating = rating, content_rating = null, external_ids = "",
            collection_id = null, episode_count = episodeCount?.toLong(), match_score = 1.0, fetched_at = now(),
            match_evidence = evidence?.name, end_date = null, studios = "",
        )
    }

    /** Today's date from the injected clock (UTC), used to ignore episodes that have not aired yet. */
    private fun todayFromClock(): CalendarDate = Library.dateOf(now())

    companion object {
        private const val MAX_SEASONS_FOR_ABSOLUTE = 50
        private const val MAX_ACTORS = 20

        /** Directors and creators first, then the top-billed cast. */
        fun selectCredits(credits: List<Credit>): List<Credit> =
            credits.filter { it.role == CreditRole.DIRECTOR || it.role == CreditRole.CREATOR }.distinctBy { it.name } +
                credits.filter { it.role == CreditRole.ACTOR }.take(MAX_ACTORS)

        /**
         * One image per kind. Posters and logos prefer the user's language, then text-free images; backdrops
         * prefer text-free images so titles are not shown twice. Ties go to the provider's community score.
         */
        fun chooseArtwork(artwork: List<RemoteArtwork>, language: String): Map<ArtworkKind, String> {
            val lang = language.substringBefore('-').lowercase()
            return artwork.groupBy { it.kind }.mapValues { (kind, images) ->
                images.sortedWith(
                    compareBy<RemoteArtwork> { image ->
                        val matches = image.language?.lowercase() == lang
                        when (kind) {
                            ArtworkKind.BACKDROP, ArtworkKind.THUMBNAIL -> if (image.language == null) 0 else if (matches) 1 else 2
                            else -> if (matches) 0 else if (image.language == null) 1 else 2
                        }
                    }.thenByDescending { it.score },
                ).first().url
            }
        }
    }
}

internal fun Metadata.toModel(): ItemMetadata =
    ItemMetadata(
        ref = ProviderRef.parse(provider_ref),
        title = title,
        originalTitle = original_title,
        overview = overview,
        tagline = tagline,
        genres = genres.lines().filter { it.isNotBlank() },
        runtimeMinutes = runtime_minutes?.toInt(),
        releaseDate = release_date?.let(CalendarDate::parse),
        rating = rating,
        contentRating = content_rating,
        externalIds = decodePairs(external_ids),
        endDate = end_date?.let(CalendarDate::parse),
        studios = studios.lines().filter { it.isNotBlank() },
        evidence = evidence(),
    )
