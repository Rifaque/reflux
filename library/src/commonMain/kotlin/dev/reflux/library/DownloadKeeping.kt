package dev.reflux.library

import dev.reflux.core.model.Episode
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaKind
import dev.reflux.core.model.ProfileId
import dev.reflux.core.offline.CopyFreshness
import dev.reflux.core.offline.Download
import dev.reflux.core.offline.DownloadFailure
import dev.reflux.core.offline.DownloadQueue
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.offline.EpisodeCopy
import dev.reflux.core.offline.FinishedCopies
import dev.reflux.core.offline.FinishedCopy
import dev.reflux.core.offline.FinishedPolicy
import dev.reflux.core.offline.NextEpisodes
import dev.reflux.core.offline.QueueMove
import dev.reflux.core.offline.QueuedCopy
import dev.reflux.core.offline.ReadyAhead
import dev.reflux.core.offline.Retry
import dev.reflux.core.offline.RetryPlan
import dev.reflux.core.offline.FailureKind
import dev.reflux.core.offline.Staleness
import dev.reflux.core.offline.WaitReason
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.versions.VersionCandidate

// What the pages and services of Phase 4 call, bound to the active profile where a profile is meant. The rules themselves are
// in core/offline/DownloadRules.kt; here is what they read and what they write.

// Keeping ---------------------------------------------------------------------------------------

/** What goes when a profile goes or is started over: what it keeps and the rules it made. A copy it alone kept is removed by the caller first ([profileDownloadIds]). */
internal fun Library.forgetKeepingOf(profile: ProfileId) {
    queries.deleteKeepersOfProfile(profile.value)
    queries.deleteDownloadRulesOfProfile(profile.value)
}

/** The profiles that keep the copy [id], by when they began to. */
fun Library.downloadKeepers(id: String): List<ProfileId> = queries.keepersOfDownload(id).executeAsList().map(::ProfileId)

/** Whether the active profile keeps the copy [id]. */
fun Library.keptByActiveProfile(id: String): Boolean = activeProfile() in downloadKeepers(id)

/** The copies the active profile keeps, whether or not they are finished. */
fun Library.keptDownloads(): List<Download> = queries.downloadsKeptBy(activeProfile().value).executeAsList().map { it.toModel() }

/**
 * Makes the active profile one of those who keep [id], which it must see. One file serves all of them. Returns whether it keeps it now.
 * A private copy of another profile is not seen, so it cannot be joined; a guest keeps nothing.
 */
fun Library.keepDownload(id: String): Boolean = database.transactionWithResult {
    // A guest keeps nothing: what it kept would outlast the visit.
    if (activeIsGuest()) return@transactionWithResult false
    if (queries.visibleDownloads().executeAsList().none { it.id == id }) return@transactionWithResult false
    queries.insertKeeper(id, activeProfile().value, now())
    true
}

/** What came of the active profile letting go of a copy. */
enum class Release {
    /** It did not keep it. */
    NOT_KEPT,

    /** Another profile keeps it: the file stays. */
    FILE_STAYS,

    /** Nobody keeps it now: the file and the copy go ([Offline.release] does it). */
    FILE_GOES,
}

/** The active profile stops keeping [id]. The file is not touched here: it stays while any other profile keeps it. */
fun Library.releaseDownload(id: String): Release = database.transactionWithResult {
    val keepers = downloadKeepers(id)
    val me = activeProfile()
    if (me !in keepers) return@transactionWithResult Release.NOT_KEPT
    queries.deleteKeeper(id, me.value)
    queries.setDownloadRemovalDue(null, id)
    if (keepers.size > 1) Release.FILE_STAYS else Release.FILE_GOES
}

/**
 * Makes the copy [id] private to the profiles that keep it, or visible again to everyone who sees its source. Only a profile that keeps
 * it chooses. The file on disk is not encrypted. Returns whether it was done.
 */
fun Library.setDownloadPrivate(id: String, private: Boolean): Boolean = database.transactionWithResult {
    if (activeIsGuest() || !keptByActiveProfile(id)) return@transactionWithResult false
    queries.setDownloadPrivate(if (private) 1L else 0L, id)
    writer.recomputeLibraries()
    true
}

/** Whether a request to keep a copy of [originVersionId] cannot join the copy that exists: it is another profile's private one. */
internal fun Library.privateToOthers(downloadId: String): Boolean {
    val row = queries.downloadById(downloadId).executeAsOneOrNull() ?: return false
    return row.private_ != 0L && activeProfile() !in downloadKeepers(downloadId)
}

/** Where on this device the copy [id] is kept, when not where downloads are kept by default (a desktop's choice for new copies, DOWN-05). */
fun Library.setDownloadFolder(id: String, folder: String?) = queries.setDownloadFolder(folder, id)

// The queue -------------------------------------------------------------------------------------

private fun Library.queuedCopy(download: Download): QueuedCopy {
    val episode = item(download.itemId) as? Episode
    return QueuedCopy(
        id = download.id,
        automatic = download.automatic,
        viewerPosition = download.queuePosition,
        showId = episode?.showId?.value,
        season = episode?.seasonNumber,
        episode = episode?.episodeNumber,
        createdAtEpochMs = download.createdAtEpochMs,
    )
}

/** [copies] in the order they are made in ([DownloadQueue.order]): the viewer's own arrangement, then by hand before automatic, earlier episodes first. */
fun Library.inQueueOrder(copies: List<Download>): List<Download> {
    val byId = copies.associateBy { it.id }
    return DownloadQueue.order(copies.map { queuedCopy(it) }).map { byId.getValue(it.id) }
}

/** The copies that wait their turn, or are paused, which the active profile sees, in the order they will be made. */
fun Library.waitingDownloads(): List<Download> =
    inQueueOrder(visibleDownloads().filter { it.state == DownloadState.QUEUED || it.state == DownloadState.PAUSED })

/**
 * Moves one waiting copy up, down or to the front, and keeps the whole order as the viewer's from then on, so that a restart changes
 * nothing. Returns whether [id] was waiting and seen by the active profile.
 */
fun Library.moveInQueue(id: String, move: QueueMove): Boolean = database.transactionWithResult {
    if (waitingDownloads().none { it.id == id }) return@transactionWithResult false
    val all = inQueueOrder(downloads().filter { it.state == DownloadState.QUEUED || it.state == DownloadState.PAUSED })
    DownloadQueue.moved(all.map { it.id }, id, move).forEachIndexed { index, copy -> queries.setDownloadQueuePosition(index.toLong(), copy) }
    true
}

/** Puts the standing order back: nothing is arranged by the viewer any more. */
fun Library.clearQueueOrder() = queries.clearDownloadQueuePositions()

/** What a queued copy waits for, or null for none: kept so that the page can say it. */
internal fun Library.setWaiting(id: String, reason: WaitReason?) = queries.setDownloadWaiting(reason?.name, id)

// Trying again ----------------------------------------------------------------------------------

/**
 * Records that [id] stopped for [failure] and decides what follows: a permanent failure is never tried again, a temporary one at growing
 * intervals up to [RetryPlan.MAX_RETRIES] times, and what only the viewer can change waits for them. Returns what was decided.
 */
internal fun Library.recordFailure(id: String, failure: DownloadFailure): Retry {
    val row = queries.downloadById(id).executeAsOneOrNull() ?: return Retry.Never(RetryPlan.kindOf(failure))
    val retry = RetryPlan.after(failure, row.attempts.toInt(), now())
    when (retry) {
        is Retry.At -> queries.setDownloadRetry(retry.attempt.toLong(), retry.atEpochMs, id)
        else -> queries.setDownloadRetry(row.attempts, null, id)
    }
    return retry
}

/** The viewer asks again by hand: the count of automatic tries starts over. */
internal fun Library.forgetRetries(id: String) = queries.setDownloadRetry(0, null, id)

/**
 * The failed copies that Reflux tries again now: those that stopped for a reason that passes, with tries left, whose time has come,
 * or all of them when [networkReturned]. A permanent failure is never among them.
 */
fun Library.retryable(now: Long = now(), networkReturned: Boolean = false): List<Download> = downloads().filter {
    it.state == DownloadState.FAILED && it.failure != null && RetryPlan.kindOf(it.failure!!) == FailureKind.TEMPORARY &&
        // A try that is scheduled is made; one that was never scheduled (a failure from before tries were counted) is made if tries are left.
        (it.retryAtEpochMs?.let { at -> RetryPlan.due(at, now, networkReturned) } ?: (it.retries < RetryPlan.MAX_RETRIES))
}

/** The copies the active profile sees that failed, with what the viewer is told: a permanent failure says so, a temporary one that was given up too. */
fun Library.failedDownloads(): List<Download> = visibleDownloads().filter { it.state == DownloadState.FAILED }

/** Whether Reflux will try [download] again by itself. */
fun Download.willRetry(): Boolean =
    state == DownloadState.FAILED && failure != null && RetryPlan.kindOf(failure!!) == FailureKind.TEMPORARY && (retryAtEpochMs != null || retries < RetryPlan.MAX_RETRIES)

// Keeping the next episodes ready ---------------------------------------------------------------

/** How many episodes after the last one watched are kept ready for [show] by the active profile, or null when it is off (the default). */
fun Library.nextEpisodesRule(show: MediaId): Int? =
    queries.downloadRulesOf(activeProfile().value).executeAsList().firstOrNull { it.show_id == show.value }?.ahead?.toInt()

/** The shows the active profile keeps the next episodes ready for, with how many. */
fun Library.nextEpisodesRules(): Map<MediaId, Int> =
    queries.downloadRulesOf(activeProfile().value).executeAsList().associate { MediaId(it.show_id) to it.ahead.toInt() }

/**
 * Switches keeping the next episodes ready on for [show], [ahead] of them (three unless said, at most ten), or off with null. Only shows
 * have it. Nothing is downloaded by this call: [Library.nextEpisodesToKeep] says what would be.
 */
fun Library.keepNextEpisodes(show: MediaId, ahead: Int? = NextEpisodes.DEFAULT_AHEAD): Boolean {
    if (item(show)?.kind != MediaKind.SHOW) return false
    if (ahead == null || ahead <= 0) queries.deleteDownloadRule(activeProfile().value, show.value)
    else queries.setDownloadRule(activeProfile().value, show.value, ahead.coerceAtMost(NextEpisodes.MAX_AHEAD).toLong(), now())
    return true
}

/** Whether a version of [episode] that plays is on the device, in any copy. */
private fun Library.onDevice(episode: MediaId): Boolean =
    versions(episode).any { it.locality == SourceLocality.DEVICE && it.availability != dev.reflux.core.model.Availability.UNAVAILABLE }

/** The episodes of [show] in watching order with what the rule needs to know of each, for the active profile. */
fun Library.episodeCopies(show: MediaId): List<EpisodeCopy> {
    val episodes = showDetail(show)?.seasons.orEmpty().filter { it.season.number != 0 }.flatMap { season -> season.episodes.map { it.item as Episode } }
        .sortedWith(dev.reflux.core.watch.NextUp.episodeOrder)
    val pending = visibleDownloads().filter { it.state != DownloadState.COMPLETED && it.state != DownloadState.UNAVAILABLE && it.state != DownloadState.CANCELLED }.map { it.itemId }.toSet()
    return episodes.map { EpisodeCopy(it.id, watchState(it.id)?.completed == true, onDevice(it.id), it.id in pending) }
}

/** What the rule for [show] wants ready now: the window of episodes and, of them, those to download. Empty while the rule is off. */
fun Library.nextEpisodesToKeep(show: MediaId): ReadyAhead {
    val ahead = nextEpisodesRule(show) ?: return ReadyAhead(emptyList(), emptyList())
    return NextEpisodes.plan(episodeCopies(show), ahead)
}

// Limits and what happens to finished copies ----------------------------------------------------

private const val AUTOMATIC_LIMIT = "downloads.automaticLimitBytes"
private const val FINISHED_POLICY = "downloads.finished"

/** The limit the viewer set for what automatic downloads may take together, or null for the default (a tenth of the free room). It belongs to the device. */
fun Library.automaticLimitBytes(): Long? = setting(AUTOMATIC_LIMIT)?.toLongOrNull()

fun Library.setAutomaticLimitBytes(bytes: Long?) = setSetting(AUTOMATIC_LIMIT, bytes?.takeIf { it > 0 }?.toString())

/** What the active profile chose to happen to finished copies: keep them, which is the default. */
fun Library.finishedPolicy(): FinishedPolicy = profileSetting(FINISHED_POLICY)?.let { name -> FinishedPolicy.entries.firstOrNull { it.name == name } } ?: FinishedPolicy.KEEP

fun Library.setFinishedPolicy(policy: FinishedPolicy) = setProfileSetting(FINISHED_POLICY, policy.takeIf { it != FinishedPolicy.KEEP }?.name)

/** Every profile that can see [download]: its own account's profile or every profile that does not hide its source, and for a private copy those that keep it. Guests do not count. */
private fun Library.audienceOf(download: Download, profiles: List<Profile>, hidden: Set<Pair<String, String>>): List<ProfileId> {
    val keepers = downloadKeepers(download.id).toSet()
    val account = queries.downloadById(download.id).executeAsOneOrNull()?.profile_id?.let(::ProfileId)
    return profiles.filter { profile ->
        !profile.isGuest && (profile.id in keepers || (
            !download.isPrivate && (account == null || account == profile.id) && (profile.id.value to download.origin.sourceId.value) !in hidden
            ))
    }.map { it.id }
}

/**
 * The finished copies of the active profile as the rule for them sees them: each copy it keeps, with whether every profile that keeps it
 * or can see it has watched it to the end. A copy another profile has not finished is not finished.
 */
fun Library.finishedCopies(): List<FinishedCopy> {
    val profiles = profiles()
    val hidden = queries.allHiddenSources().executeAsList().map { it.profile_id to it.source_id }.toSet()
    return keptDownloads().filter { it.state == DownloadState.COMPLETED }.map { download ->
        FinishedCopy(
            id = download.id,
            episode = item(download.itemId) is Episode,
            bytes = download.totalBytes ?: download.bytesDownloaded,
            audience = audienceOf(download, profiles, hidden).associate { profile -> profile.value to (watchState(download.itemId, profile)?.completed == true) },
            removalDueAtEpochMs = download.removalDueAtEpochMs,
        )
    }
}

/** What "ask" offers the active profile: its finished copies. Nothing under another choice; the offer is a page element, it does not go away. */
fun Library.finishedCopiesOffered(): List<FinishedCopy> = FinishedCopies.offered(finishedPolicy(), finishedCopies())

/**
 * Applies the active profile's choice: under "remove after watching", finished episodes are chosen to go in a day or at the next start,
 * and a chosen copy that is no longer finished is kept after all. Nothing is removed here. Returns the ids chosen now.
 */
fun Library.scheduleFinishedRemovals(): List<String> = database.transactionWithResult {
    val copies = finishedCopies()
    FinishedCopies.toKeep(copies).forEach { queries.setDownloadRemovalDue(null, it) }
    val chosen = FinishedCopies.toSchedule(finishedPolicy(), copies)
    chosen.forEach { queries.setDownloadRemovalDue(now() + FinishedCopies.GRACE_MS, it) }
    chosen
}

/** The viewer keeps what was chosen to go: the choice is withdrawn. */
fun Library.undoFinishedRemovals(ids: List<String>? = null) = database.transaction {
    (ids ?: keptDownloads().filter { it.removalDueAtEpochMs != null }.map { it.id }).forEach { queries.setDownloadRemovalDue(null, it) }
}

/** The chosen copies that are due: their day has passed, or [atStart] and they were chosen before this run began. Each is still finished by everyone. */
fun Library.finishedRemovalsDue(atStart: Boolean): List<String> = FinishedCopies.toRemove(finishedCopies(), now(), atStart, openedAtEpochMs)

// Is the copy still the right one? --------------------------------------------------------------

/**
 * Whether the copy [download] still stands for its origin ([Staleness]): the origin's size or time changed since, or another version of
 * the work would clearly play better on [device]. A larger file that plays no better does not count. Nothing is replaced by itself.
 */
fun Library.copyFreshness(download: Download, device: DeviceCapabilities): Staleness {
    val origin = version(download.originVersionId) ?: return Staleness.CURRENT
    val others = versions(download.itemId).filter { it.version.location.sourceId != DownloadsSource.ID && it.version.id != origin.version.id }
    return CopyFreshness.assess(
        download.originSize, download.originModifiedAtEpochMs,
        VersionCandidate(origin.version, origin.availability, origin.locality),
        others.map { VersionCandidate(it.version, it.availability, it.locality) },
        device,
    )
}

/** The copies of the active profile that [copyFreshness] marks, with why. */
fun Library.staleCopies(device: DeviceCapabilities): Map<String, Staleness> =
    visibleDownloads().filter { it.state == DownloadState.COMPLETED }.associate { it.id to copyFreshness(it, device) }.filterValues { it != Staleness.CURRENT }

/** A newer file of the origin of [id] is being fetched to [path] while the copy stays as it is: the copy is not replaced until [finishReplacing]. */
fun Library.startReplacing(id: String, path: String) = queries.setDownloadReplacement(path, id)

/** The newer file did not come: the old copy is as it was. */
fun Library.abandonReplacing(id: String) = queries.setDownloadReplacement(null, id)

/** The newer file is complete and has taken the copy's place: what the origin is now is what the copy was made from. */
fun Library.finishReplacing(id: String, size: Long?, modifiedAt: Long?) = database.transaction {
    queries.setDownloadReplacement(null, id)
    val row = queries.downloadById(id).executeAsOneOrNull() ?: return@transaction
    queries.setDownloadOrigin(size, modifiedAt, row.automatic, id)
}

// What the Downloads page shows -----------------------------------------------------------------

/** One quality a copy is named by, not its file: "1080p", "4K HDR". */
fun Library.qualityOf(download: Download): String? = copyOf(download)?.version?.stream?.video?.let { video ->
    val height = video.nominalHeight ?: 0
    val size = when { height >= 2000 -> "4K"; height >= 1000 -> "1080p"; height >= 700 -> "720p"; height > 0 -> "${height}p"; else -> null }
    val range = if (video.dynamicRange != dev.reflux.core.playback.DynamicRange.SDR) video.dynamicRange.name.replace('_', ' ') else null
    listOfNotNull(size, range).joinToString(" ").ifEmpty { null }
}

/** The finished copies of one work the active profile sees, each with its quality: "2 versions" is the count. Removing one leaves the others. */
data class WorkVersions(val itemId: MediaId, val copies: List<Pair<Download, String?>>) {
    val count: Int get() = copies.size
}

/** The finished copies of [itemId] (a film or an episode), grouped as one work. */
fun Library.keptVersions(itemId: MediaId): WorkVersions =
    WorkVersions(itemId, downloadsOf(itemId).filter { it.state == DownloadState.COMPLETED }.map { it to qualityOf(it) })

/** What a card of the Downloads grid stands for: a film, or a show with its episodes kept. */
data class KeptWork(
    /** The film, or the show. */
    val itemId: MediaId,
    val isShow: Boolean,
    /** Finished copies of it (a show's: of all its episodes). */
    val copies: Int,
    /** For a show, the episodes that have one. */
    val episodes: Int,
    /** For a film, the versions. */
    val versions: Int,
    val bytes: Long,
)

/** The works with a finished copy the active profile sees: exactly what "On this device" lists. */
fun Library.keptWorks(): List<KeptWork> {
    val finished = visibleDownloads().filter { it.state == DownloadState.COMPLETED }
    val result = LinkedHashMap<MediaId, MutableList<Download>>()
    for (copy in finished) {
        val owner = (item(copy.itemId) as? Episode)?.showId ?: copy.itemId
        result.getOrPut(owner) { mutableListOf() } += copy
    }
    return result.map { (id, copies) ->
        val show = item(id)?.kind == MediaKind.SHOW
        KeptWork(id, show, copies.size, if (show) copies.map { it.itemId }.distinct().size else 0, if (show) 0 else copies.size, copies.sumOf { it.totalBytes ?: it.bytesDownloaded })
    }
}

/** One season of a show, as far as it is kept. */
data class KeptSeason(
    val seasonNumber: Int,
    /** The episodes of it that have a finished copy, and how many it has in all ("2 of 10"). */
    val kept: Int,
    val of: Int,
    val bytes: Long,
    /** The copies of it: removing the season removes these (each profile lets go of its keeping). */
    val downloadIds: List<String>,
)

/** The seasons of [show] that have anything kept, each with its episodes counted and its size. */
fun Library.keptSeasons(show: MediaId): List<KeptSeason> {
    val finished = visibleDownloads().filter { it.state == DownloadState.COMPLETED }.groupBy { it.itemId }
    return showDetail(show)?.seasons.orEmpty().mapNotNull { season ->
        val copies = season.episodes.flatMap { finished[it.item.id].orEmpty() }
        if (copies.isEmpty()) return@mapNotNull null
        KeptSeason(
            season.season.number,
            season.episodes.count { finished[it.item.id] != null },
            season.episodes.size,
            copies.sumOf { it.totalBytes ?: it.bytesDownloaded },
            copies.map { it.id },
        )
    }
}

/** What the bytes of automatic copies come to, apart from [except]: what the limit for them is measured against. */
internal fun Library.automaticBytes(except: String? = null): Long =
    downloads().filter { it.automatic && it.id != except && it.state != DownloadState.CANCELLED && it.state != DownloadState.FAILED }.sumOf { it.totalBytes ?: it.bytesDownloaded }

/** What keeping the next episodes ready did for one show: the episodes added, and why it stopped short of the number chosen, if it did. */
data class NextEpisodesReport(val show: MediaId, val added: List<MediaId>, val endedBy: WaitReason?)
