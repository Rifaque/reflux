package dev.reflux.ui

import dev.reflux.core.metadata.Credit
import dev.reflux.core.metadata.CreditRole
import dev.reflux.core.metadata.EpisodeMetadata
import dev.reflux.core.metadata.MetadataCandidate
import dev.reflux.core.metadata.MetadataKind
import dev.reflux.core.metadata.MetadataProvider
import dev.reflux.core.metadata.MetadataQuery
import dev.reflux.core.metadata.ProviderRef
import dev.reflux.core.metadata.RemoteArtwork
import dev.reflux.core.metadata.SeasonMetadata
import dev.reflux.core.metadata.WorkMetadata
import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.CalendarDate
import kotlinx.coroutines.runBlocking

/**
 * A show whose seasons differ in what is known of their episodes: season 1 has twenty-four with long descriptions, season 2 short
 * ones, season 3 none at all (no date, length or picture either); and a show of one episode. A library of its own.
 */
internal class SuitsWorld {
    val world = TestWorld(catalog = SuitsCatalog)

    init {
        fun episodes(season: Int, count: Int) = (1..count).forEach { world.file("Suits/Season $season/Suits.S%02dE%02d.1080p.mkv".format(season, it)) }
        episodes(1, 24); episodes(2, 6); episodes(3, 4)
        world.file("Solo/Season 1/Solo.S01E01.1080p.mkv")
        runBlocking { world.pipeline.refresh() }
    }

    val show get() = world.show("Suits").item.id
    val solo get() = world.show("Solo").item.id
    val episode get() = world.episodes("Suits")[1].item.id

    fun platform(television: Boolean = false) = FakePlatform(television = television)
}

internal object SuitsCatalog : MetadataProvider {
    override val id = "trakt"
    override val attribution = FakeCatalog.attribution

    /** The episode of season 1 whose title does not fit on a line anywhere. */
    const val LONG_TITLE = 8

    private const val LONG = "Mike juggles his work obligations with his promise to help a family, while Harvey asks for Louis's discretion in a sensitive matter and Donna vets a possible addition to the firm, which none of the partners can agree about."
    private val names = listOf("Arrival at the Firm", "Errors and Omissions", "Inside Track", "Dirty Little Secrets", "Bail Out")

    private fun ref(title: String) = ProviderRef(id, MetadataKind.SHOW, title)
    override suspend fun search(query: MetadataQuery): List<MetadataCandidate> =
        if (query.kind == MetadataKind.SHOW && (query.title == "Suits" || query.title == "Solo")) listOf(MetadataCandidate(ref(query.title), query.title, year = 2011, popularity = 50.0)) else emptyList()

    override suspend fun findByExternalId(kind: MetadataKind, source: String, id: String): ProviderRef? = null

    override suspend fun details(ref: ProviderRef, language: String) = WorkMetadata(
        ref = ref, title = ref.id, overview = "A talented college dropout talks his way into a job with one of Manhattan's best closers, and the two have to keep the secret.",
        genres = listOf("Drama"), runtimeMinutes = 43, releaseDate = CalendarDate(2011, 6, 23), rating = 8.2, contentRating = "TV-14",
        credits = listOf(Credit("Aaron Korsh", CreditRole.CREATOR), Credit("Gabriel Macht", CreditRole.ACTOR, "Harvey"), Credit("Patrick J. Adams", CreditRole.ACTOR, "Mike")),
        artwork = listOf(RemoteArtwork(ArtworkKind.POSTER, "art://poster/${ref.id}"), RemoteArtwork(ArtworkKind.BACKDROP, "art://backdrop/${ref.id}")),
    )

    override suspend fun season(ref: ProviderRef, seasonNumber: Int, language: String): SeasonMetadata? {
        val count = if (ref.id == "Solo") 1 else when (seasonNumber) { 1 -> 24; 2 -> 6; 3 -> 4; else -> return null }
        val bare = ref.id == "Suits" && seasonNumber == 3
        return SeasonMetadata(
            number = seasonNumber, title = "Season $seasonNumber",
            overview = if (seasonNumber == 1 && ref.id == "Suits") "Now that Mike is officially recognised as a lawyer and has accepted Harvey's offer to return to the firm, the team is back together, each dealing with their own struggles." else null,
            airDate = if (bare) null else CalendarDate(2010 + seasonNumber, 6, 1),
            episodes = (1..count).map { n ->
                val name = when {
                    ref.id == "Solo" -> "Only One"
                    seasonNumber == 1 && n == LONG_TITLE -> "The One Where Nobody at the Firm Can Agree on What the Case Was Called"
                    seasonNumber == 1 -> names.getOrNull(n - 1) ?: "Episode name $n"
                    seasonNumber == 2 -> "Short $n"
                    else -> "Bare $n"
                }
                EpisodeMetadata(
                    seasonNumber, n, name,
                    overview = if (bare) null else if (seasonNumber == 2) "They close the case." else if (n % 3 == 0) "Harvey and Mike seek outside help." else LONG,
                    runtimeMinutes = if (bare) null else 43,
                    airDate = if (bare) null else CalendarDate(2010 + seasonNumber, 7, 1 + n % 27),
                    stillUrl = if (bare) null else "art://still/${ref.id}/$seasonNumber/$n",
                )
            },
        )
    }
}
