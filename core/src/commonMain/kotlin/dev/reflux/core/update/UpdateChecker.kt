package dev.reflux.core.update

import dev.reflux.core.net.HttpFetcher
import dev.reflux.core.net.HttpRequest

/** What one check came to (UPD-02). */
sealed interface CheckOutcome {
    /** Nothing newer on the chosen channel. [generatedAt] is kept so an older file is refused next time. */
    data class UpToDate(val generatedAt: String) : CheckOutcome

    data class Available(val offer: UpdateOffer, val generatedAt: String) : CheckOutcome

    /** The website answered, but not with something to believe: [reason] is in plain words. */
    data class Failed(val reason: String, val refusal: FeedRefusal? = null) : CheckOutcome

    /** No network, or the website could not be reached. */
    data object Offline : CheckOutcome

    /** This install is updated by [through], never by Reflux; nothing was asked of the network. */
    data class ManagedElsewhere(val through: String) : CheckOutcome
}

/**
 * Asks the website for the release information and decides (UPD-02). Two plain GETs, `releases.json` and its signature, with
 * no version, platform, language or identifier in them: the whole file is fetched and Reflux decides here. It never runs
 * before the viewer allowed it; the caller guarantees that and [check] refuses a build no one updates.
 */
class UpdateChecker(
    private val fetcher: HttpFetcher,
    private val verifier: FeedVerifier,
    private val baseUrl: String,
    private val current: ReleaseVersion,
    private val install: InstallKind,
) {
    suspend fun check(channel: ReleaseChannel, nowMs: Long, lastGeneratedAt: String?): CheckOutcome {
        install.store?.let { return CheckOutcome.ManagedElsewhere(it) }
        if (!install.checks) return CheckOutcome.Failed("This build is not one that is updated.")
        val feed = fetch(ReleaseFeed.FILE) ?: return CheckOutcome.Offline
        if (!feed.ok || feed.body.size > MAX_BYTES) return unavailable(feed.status)
        val signature = fetch(ReleaseFeed.SIGNATURE_FILE) ?: return CheckOutcome.Offline
        val signatureBytes = signature.body.takeIf { signature.ok && it.size <= MAX_SIGNATURE_BYTES }
        return when (val result = verifier.verify(feed.body, signatureBytes, isoUtc(nowMs), lastGeneratedAt)) {
            is FeedResult.Refused -> CheckOutcome.Failed(result.why.reason, result.why)
            is FeedResult.Believed -> UpdateDecision.offer(result.feed, current, channel, install)
                ?.let { CheckOutcome.Available(it, result.feed.generatedAt) } ?: CheckOutcome.UpToDate(result.feed.generatedAt)
        }
    }

    private fun unavailable(status: Int) = CheckOutcome.Failed("The website answered with status $status.")

    private suspend fun fetch(name: String) =
        try {
            fetcher.send(HttpRequest(baseUrl.trimEnd('/') + "/" + name))
        } catch (e: kotlin.coroutines.cancellation.CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }

    private companion object {
        const val MAX_BYTES = 256 * 1024
        const val MAX_SIGNATURE_BYTES = 1024
    }
}
