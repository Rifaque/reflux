package dev.reflux.library

import dev.reflux.core.metadata.ArtworkOffer
import dev.reflux.core.metadata.Authority
import dev.reflux.core.metadata.MetadataProvider
import dev.reflux.core.metadata.MetadataUnavailableException
import dev.reflux.core.metadata.Provenance
import dev.reflux.core.metadata.ProviderRef
import dev.reflux.core.model.ArtworkKind
import dev.reflux.core.model.ArtworkLocator
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaLocation
import dev.reflux.core.model.SourceId

// Choosing the artwork a work shows (PERS-02): what its sources and its provider offer, the viewer's pick of one, and taking the pick back.
// The pick comes first in the artwork precedence (docs/product/METADATA.md), is the installation's like Identify's correction, and is
// kept apart from the artwork the library fetches, so that no refresh, scan or re-identification of the files touches it.

/** Who offers a picture. */
enum class ArtworkSource { SOURCE, PROVIDER }

/**
 * One picture a work could show. [label] says who offers it in words ("Home Server", "Trakt"), [language] is its own when it has one.
 * [chosen] is whether it is the one the viewer picked; [shown] whether it is the one the work shows now.
 */
data class ArtworkCandidate(
    val kind: ArtworkKind,
    val locator: ArtworkLocator,
    val from: ArtworkSource,
    val label: String,
    val language: String? = null,
    val shown: Boolean = false,
    val chosen: Boolean = false,
)

/** What a work's picker lists, and whether the provider could be asked. */
data class ArtworkCandidates(val candidates: List<ArtworkCandidate>, val providerReached: Boolean?, val chosen: ArtworkLocator?)

private const val SOURCE_PREFIX = "file:"
private const val REMOTE_PREFIX = "url:"

/** How a pick is kept: one line, whichever kind of picture it is. */
internal fun ArtworkLocator.encoded(): String = when (this) {
    is ArtworkLocator.Remote -> REMOTE_PREFIX + url
    is ArtworkLocator.SourceFile -> SOURCE_PREFIX + location.sourceId.value + "\n" + location.path
}

internal fun decodeArtwork(value: String): ArtworkLocator? = when {
    value.startsWith(REMOTE_PREFIX) -> ArtworkLocator.Remote(value.removePrefix(REMOTE_PREFIX))
    value.startsWith(SOURCE_PREFIX) && '\n' in value -> ArtworkLocator.SourceFile(MediaLocation(SourceId(value.removePrefix(SOURCE_PREFIX).substringBefore('\n')), value.substringAfter('\n')))
    else -> null
}

internal fun dev.reflux.library.db.Artwork_choice.offer(): ArtworkOffer? {
    val kind = enumOrNull<ArtworkKind>(kind) ?: return null
    return ArtworkOffer(kind, decodeArtwork(locator) ?: return null, Provenance(Authority.USER, "viewer's choice"))
}

/** What the viewer picked for [kind] of [itemId], or null where they picked nothing. */
fun Library.artworkChoice(itemId: MediaId, kind: ArtworkKind = ArtworkKind.POSTER): ArtworkLocator? =
    queries.artworkChoicesOf(itemId.value).executeAsList().firstOrNull { it.kind == kind.name }?.let { decodeArtwork(it.locator) }

/** What [kind] of [itemId] shows now, whoever chose it. */
fun Library.shownArtwork(itemId: MediaId, kind: ArtworkKind = ArtworkKind.POSTER): ArtworkLocator? = entry(itemId)?.artwork?.get(kind)

/**
 * The pictures the work's own sources and the provider entry it was matched to have given the library, as the library has them: no
 * request is made. Each is named by who offers it.
 */
fun Library.storedArtwork(itemId: MediaId, kind: ArtworkKind = ArtworkKind.POSTER): List<ArtworkCandidate> {
    val shown = shownArtwork(itemId, kind)
    val picked = artworkChoice(itemId, kind)
    return queries.artworkOfItem(itemId.value).executeAsList().filter { it.kind == kind.name }.sortedBy { it.origin }.mapNotNull { row ->
        val locator = if (row.source_id != null) ArtworkLocator.SourceFile(MediaLocation(SourceId(row.source_id), row.locator)) else ArtworkLocator.Remote(row.locator)
        val ofSource = row.origin.startsWith(dev.reflux.library.ScanPlanner.SOURCE_ARTWORK_PREFIX)
        val label = if (ofSource) source(SourceId(row.origin.removePrefix(dev.reflux.library.ScanPlanner.SOURCE_ARTWORK_PREFIX)))?.displayName ?: "A source" else providerName(row.origin)
        ArtworkCandidate(kind, locator, if (ofSource) ArtworkSource.SOURCE else ArtworkSource.PROVIDER, label, shown = locator == shown, chosen = locator == picked)
    }
}

private fun providerName(id: String): String = id.replaceFirstChar { it.uppercase() }

/**
 * What the picker lists for [itemId]: what the library has, and, when [provider] is given, every picture of [kind] the provider offers
 * for the entry the work is matched to. Asked only when the picker opens, never for a page's cards; a provider that cannot be reached
 * leaves the list to what the library has, and says so ([ArtworkCandidates.providerReached]).
 */
suspend fun Library.artworkCandidates(itemId: MediaId, kind: ArtworkKind, provider: MetadataProvider?, language: String): ArtworkCandidates {
    val stored = storedArtwork(itemId, kind)
    val picked = artworkChoice(itemId, kind)
    val ref = queries.metadataOf(itemId.value).executeAsOneOrNull()?.provider_ref?.let(ProviderRef::parse)
    if (provider == null || ref == null || ref.provider != provider.id) return ArtworkCandidates(stored, providerReached = null, chosen = picked)
    val shown = shownArtwork(itemId, kind)
    val offered = try {
        provider.details(ref, language)?.artwork.orEmpty().filter { it.kind == kind }.sortedByDescending { it.score }
    } catch (_: MetadataUnavailableException) {
        return ArtworkCandidates(stored, providerReached = false, chosen = picked)
    }
    val known = stored.mapTo(HashSet()) { it.locator }
    val label = providerName(provider.id)
    val more = offered.mapNotNull { image ->
        val locator = ArtworkLocator.Remote(image.url)
        if (!known.add(locator)) null else ArtworkCandidate(kind, locator, ArtworkSource.PROVIDER, label, image.language, shown = locator == shown, chosen = locator == picked)
    }
    return ArtworkCandidates(stored + more, providerReached = true, chosen = picked)
}

/** Why a picture was not accepted as a choice. */
enum class ArtworkRefusal {
    /** It was not one of the pictures offered for the work. */
    NOT_OFFERED,

    /** A picture from the internet is fetched over a secure connection only. */
    NOT_SECURE,

    /** The address is not a plausible one (too long, or not an address). */
    BAD_ADDRESS,

    /** The work is not there. */
    NO_SUCH_WORK,
}

/**
 * The viewer picks [candidate] for [itemId]: from then on the work shows it, through any refresh, scan or restart. Only a picture that
 * [offered] lists (what [artworkCandidates] returned for this work) is accepted, and one from the internet only over HTTPS: the picker
 * is not a way to make Reflux fetch an address. Returns null when it was kept, or why it was not.
 */
fun Library.chooseArtwork(itemId: MediaId, candidate: ArtworkCandidate, offered: Collection<ArtworkCandidate>): ArtworkRefusal? {
    if (queries.itemById(itemId.value).executeAsOneOrNull() == null) return ArtworkRefusal.NO_SUCH_WORK
    if (offered.none { it.locator == candidate.locator && it.kind == candidate.kind }) return ArtworkRefusal.NOT_OFFERED
    val locator = candidate.locator
    if (locator is ArtworkLocator.Remote) {
        if (locator.url.length > MAX_ADDRESS || locator.url.any { it.isWhitespace() }) return ArtworkRefusal.BAD_ADDRESS
        if (!locator.url.startsWith("https://", ignoreCase = true)) return ArtworkRefusal.NOT_SECURE
    }
    queries.setArtworkChoice(itemId.value, candidate.kind.name, locator.encoded(), now())
    return null
}

/** Takes the viewer's pick back: the work shows what its sources and provider say again. */
fun Library.resetArtwork(itemId: MediaId, kind: ArtworkKind = ArtworkKind.POSTER) {
    queries.deleteArtworkChoice(itemId.value, kind.name)
}

private const val MAX_ADDRESS = 2048
