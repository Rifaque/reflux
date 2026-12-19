package dev.reflux.ui.state

import androidx.compose.runtime.Immutable
import dev.reflux.core.model.Availability
import dev.reflux.core.model.Episode
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaKind
import dev.reflux.core.model.Show
import dev.reflux.core.offline.Download
import dev.reflux.core.offline.DownloadFailure
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.offline.FailureKind
import dev.reflux.core.offline.FinishedPolicy
import dev.reflux.core.offline.RetryPlan
import dev.reflux.core.offline.Staleness
import dev.reflux.core.offline.WaitReason
import dev.reflux.core.offline.WaitRules
import dev.reflux.core.model.WatchState
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.library.Library
import dev.reflux.library.Offline
import dev.reflux.library.activeIsGuest
import dev.reflux.library.automaticLimitBytes
import dev.reflux.library.downloadKeepers
import dev.reflux.library.finishedCopiesOffered
import dev.reflux.library.finishedPolicy
import dev.reflux.library.keptDownloads
import dev.reflux.library.keptSeasons
import dev.reflux.library.nextEpisodesRules
import dev.reflux.library.nextEpisodesToKeep
import dev.reflux.library.profiles
import dev.reflux.library.qualityOf
import dev.reflux.library.replacementFor
import dev.reflux.library.staleCopies
import dev.reflux.library.visibleDownloads
import dev.reflux.library.willRetry

// What the Downloads page says beyond a line per copy: the rules the viewer set, what is offered, and where the room went.
// Everything here is read for the active profile; the library's reads already leave out what it may not see.

/** A finished copy that the rule for finished copies offers, or has chosen to remove. */
@Immutable
data class OfferedCopy(val id: String, val title: String, val caption: String?, val bytes: Long)

/** A show whose next episodes are kept ready, or could be: the switch, the number, and what the rule wants now. */
@Immutable
data class ShowRule(val show: MediaId, val title: String, val ahead: Int?, val kept: Int, val note: String?)

/** One line of where the room went: films, shows, or a source. */
@Immutable
data class StorageLine(val label: String, val bytes: Long)

/** One season of a show kept in part or in whole, as the page lists it ("2 of 10"). */
@Immutable
data class SeasonLine(val number: Int, val kept: Int, val of: Int, val bytes: Long, val ids: List<String>)

@Immutable
data class DownloadsExtras(
    /** A guest sees what its sources have kept and keeps nothing. */
    val guest: Boolean = false,
    val policy: FinishedPolicy = FinishedPolicy.KEEP,
    /** Under "ask": the finished copies, each with its size. A page element, not a message that goes away. */
    val offered: List<OfferedCopy> = emptyList(),
    /** Under "remove after watching": what is chosen to go, which can be kept until it does. */
    val scheduled: List<OfferedCopy> = emptyList(),
    /** What automatic copies may take together, and whether the viewer set it. */
    val limitBytes: Long = 0,
    val limitChosen: Boolean = false,
    val rules: List<ShowRule> = emptyList(),
    val storage: List<StorageLine> = emptyList(),
    /** The seasons of each show that has more than one of its episodes kept. */
    val seasons: Map<MediaId, List<SeasonLine>> = emptyMap(),
    /** Whether the active profile's copies are the only reason anything is on this page: a profile with no copies of its own and a shared one. */
    val canKeep: Boolean = true,
    /** Where copies are kept, where the viewer may choose (DOWN-05). */
    val places: StoragePlaces = StoragePlaces(),
)

internal fun Problems.waiting(reason: WaitReason?): String = when (reason) {
    WaitReason.METERED_NETWORK -> "Waiting for a network that isn't metered"
    WaitReason.BATTERY_LOW -> "Waiting for the battery to charge"
    WaitReason.OVER_LIMIT -> "Waiting: automatic downloads reached their limit"
    WaitReason.NOT_ENOUGH_SPACE -> "Waiting for room on this device"
    WaitReason.SYSTEM_STOPPED -> "Paused by the system, continues where it stopped"
    null -> "Waiting for its turn"
}

/** What the viewer can do about a copy that stopped, and whether Reflux tries again by itself. */
internal fun Problems.downloadAdvice(download: Download): String {
    val failure = download.failure ?: DownloadFailure.UNKNOWN
    val what = when (failure) {
        DownloadFailure.INSUFFICIENT_STORAGE -> "Free some space on this device, then try again."
        DownloadFailure.SOURCE_UNAVAILABLE -> "Connect its source, or wait for it to come back."
        DownloadFailure.INTERRUPTED -> "Check the connection."
        DownloadFailure.STORAGE_UNAVAILABLE -> "Connect the drive the copies are kept on, or choose another place."
        DownloadFailure.MEDIA_GONE -> "Remove this download, or ask for another version."
        DownloadFailure.NOT_ALLOWED -> "Remove this download. Its source keeps the file to itself."
        DownloadFailure.UNKNOWN -> "Try again."
    }
    val then = when {
        download.willRetry() -> "Reflux tries again by itself."
        RetryPlan.kindOf(failure) == FailureKind.PERMANENT -> "Trying again won't help."
        else -> "Reflux has stopped trying; try again when it's fixed."
    }
    return "$what $then"
}

/** "Watched", or how much is left; null when it was not started. */
internal fun Formatting.reached(state: WatchState?): String? = when {
    state == null -> null
    state.completed -> "Watched"
    else -> remaining(state)
}

/** What a copy says of its newer version and what can be done about it ([DownloadItem.newerCopy]). */
@Immutable
data class NewerCopy(
    /** Fetching the newer file now, and how far it is. */
    val running: Boolean = false,
    val progress: Float? = null,
    /** Why the last try stopped short, in words; the copy that is there is as it was. */
    val failed: String? = null,
    /** The newer file can be fetched now. */
    val canDownload: Boolean = false,
    /** Why it cannot, when it cannot. */
    val whyNot: String? = null,
)

internal fun Problems.newerFailed(failure: DownloadFailure): String = "The newer version didn't download: " + when (failure) {
    DownloadFailure.INSUFFICIENT_STORAGE -> "there isn't room for both copies while it is made."
    DownloadFailure.SOURCE_UNAVAILABLE -> "its source isn't connected."
    DownloadFailure.INTERRUPTED -> "the connection was lost."
    DownloadFailure.STORAGE_UNAVAILABLE -> "the drive the copy is kept on isn't connected."
    DownloadFailure.MEDIA_GONE -> "its source no longer has the file."
    DownloadFailure.NOT_ALLOWED -> "its source didn't allow it."
    DownloadFailure.UNKNOWN -> "it didn't finish."
} + " The copy you have is as it was."

internal fun Library.newerCopy(download: Download, offline: Offline, device: DeviceCapabilities?): NewerCopy {
    val state = offline.replacements.value[download.id]
    val target = device?.let { replacementFor(download, it) }
    val reachable = target?.availability != Availability.UNAVAILABLE
    return NewerCopy(
        running = state?.running == true,
        progress = state?.progress,
        failed = state?.failed?.let(Problems::newerFailed),
        canDownload = target != null && reachable && !activeIsGuest() && state?.running != true,
        whyNot = when {
            target == null -> "Reflux can't tell which version to fetch."
            !reachable -> "Its source isn't connected."
            activeIsGuest() -> "A guest keeps nothing."
            else -> null
        },
    )
}

internal fun Problems.newer(staleness: Staleness): String? = when (staleness) {
    Staleness.CURRENT -> null
    Staleness.ORIGIN_CHANGED -> "A newer version is available. Its source has changed the file."
    Staleness.BETTER_VERSION -> "A newer version is available that plays better on this device."
}

/** A copy that is not on the device now, and where it waits. Said the same for a drive and for a file that is gone: nothing is removed by it. */
internal fun Problems.copyAway(drive: String?): String =
    if (drive != null) "It is kept on $drive, which isn't connected. Connect it and the copy is back; nothing was removed."
    else "The copy is no longer where Reflux keeps it. Try again to download it anew; nothing else was removed."

/** The words that explain, once, what this page is when a source is away or there is no network (DOWN-12). */
internal object OfflineWords {
    const val EXPLAINED = "Copies on this device play without their source or a network. Where you are in one carries over to the library, and Reflux tells the server about it once the source is back."
    const val NO_RULES = "Reflux keeps nothing by itself until you switch it on for a show."
    const val GUEST = "A guest can watch what the household has kept from sources open to guests, but keeps nothing: a copy would outlast the visit."
    const val SHARED_COPY = "Kept by someone else on this device. Keep it too and it stays when they let go."
}

internal fun Library.downloadsExtras(offline: Offline, device: DeviceCapabilities?): DownloadsExtras {
    val guest = activeIsGuest()
    val visible = visibleDownloads()
    val finished = visible.filter { it.state == DownloadState.COMPLETED }
    fun named(id: String): OfferedCopy? {
        val download = finished.firstOrNull { it.id == id } ?: return null
        val (title, caption) = item(download.itemId)?.let { heading(it) } ?: ("No longer in your library" to null)
        return OfferedCopy(id, title, caption, download.totalBytes ?: download.bytesDownloaded)
    }
    val policy = if (guest) FinishedPolicy.KEEP else finishedPolicy()
    val offered = if (guest) emptyList() else finishedCopiesOffered().mapNotNull { named(it.id) }
    val scheduled = if (guest) emptyList() else keptDownloads().filter { it.removalDueAtEpochMs != null }.mapNotNull { named(it.id) }

    val chosenLimit = automaticLimitBytes()
    val limit = WaitRules.limitBytes(chosenLimit, offline.storage().freeBytes)

    val showsWithCopies = finished.mapNotNull { (item(it.itemId) as? Episode)?.showId }.distinct()
    val ruled = if (guest) emptyMap() else nextEpisodesRules()
    val rules = if (guest) emptyList() else (showsWithCopies + ruled.keys).distinct().mapNotNull { id ->
        val show = item(id) as? Show ?: return@mapNotNull null
        val ahead = ruled[id]
        val ready = if (ahead != null) nextEpisodesToKeep(id) else null
        ShowRule(
            show = id,
            title = show.title,
            ahead = ahead,
            kept = finished.count { (item(it.itemId) as? Episode)?.showId == id },
            note = ready?.let {
                when {
                    it.window.isEmpty() -> "Nothing left to keep after the last one you watched."
                    it.wanted.isEmpty() -> "The next ${it.window.size} are on this device or on their way."
                    else -> "${it.wanted.size} of the next ${it.window.size} still to keep."
                }
            },
        )
    }.sortedBy { it.title.lowercase() }

    val storage = buildList {
        val films = finished.filter { item(it.itemId)?.kind == MediaKind.MOVIE }
        val episodes = finished.filter { item(it.itemId) is Episode }
        if (films.isNotEmpty()) add(StorageLine("Films kept", films.sumOf { it.totalBytes ?: it.bytesDownloaded }))
        if (episodes.isNotEmpty()) add(StorageLine("Shows kept", episodes.sumOf { it.totalBytes ?: it.bytesDownloaded }))
        finished.groupBy { it.origin.sourceId }.forEach { (from, copies) ->
            add(StorageLine("From ${source(from)?.displayName ?: "a source that is gone"}", copies.sumOf { it.totalBytes ?: it.bytesDownloaded }))
        }
    }

    val seasons = showsWithCopies.associateWith { show ->
        keptSeasons(show).map { SeasonLine(it.seasonNumber, it.kept, it.of, it.bytes, it.downloadIds) }
    }.filterValues { it.isNotEmpty() }

    return DownloadsExtras(guest, policy, offered, scheduled, limit, chosenLimit != null, rules, storage, seasons, canKeep = !guest)
}

/** The names of the other people who keep [download], never the viewer. A copy only they keep is not on this page at all. */
internal fun Library.otherKeepers(download: Download, mine: dev.reflux.core.model.ProfileId, names: Map<dev.reflux.core.model.ProfileId, String>): List<String> =
    downloadKeepers(download.id).filter { it != mine }.mapNotNull { names[it] }

internal fun Library.staleNotes(device: DeviceCapabilities?): Map<String, String> =
    if (device == null) emptyMap() else staleCopies(device).mapNotNull { (id, why) -> Problems.newer(why)?.let { id to it } }.toMap()

internal fun Library.profileNames(): Map<dev.reflux.core.model.ProfileId, String> = profiles().associate { it.id to it.name }

internal fun Library.qualityOfCopy(download: Download): String? = qualityOf(download)
