package dev.reflux.core.offline

import dev.reflux.core.model.MediaId
import dev.reflux.core.model.VersionId
import dev.reflux.core.model.Availability
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.PlaybackVerdict
import dev.reflux.core.versions.VersionCandidate
import dev.reflux.core.versions.VersionSelector

// The rules of the download queue, of what waits and when it is tried again, of keeping the next episodes ready, of finished
// copies and of copies whose origin changed (DOWN-04 to DOWN-11). Each is a pure function of plain values: no clock, no
// storage, no network. The library keeps what they decide, and a platform service asks them.

/** A copy that waits its turn, with what the order depends on. */
data class QueuedCopy(
    val id: String,
    /** Reflux asked for it (the next episodes of a show), not the viewer. */
    val automatic: Boolean,
    /** Where the viewer put it, or null while the standing order holds. */
    val viewerPosition: Int? = null,
    /** The show it is an episode of, or null for a film. */
    val showId: String? = null,
    val season: Int? = null,
    val episode: Int? = null,
    val createdAtEpochMs: Long,
)

enum class QueueMove { UP, DOWN, TOP }

object DownloadQueue {
    /**
     * The order copies are made in. What the viewer arranged comes first, in their order. The rest: copies asked for by hand before
     * automatic ones; then the works in the order they were first asked for, an episode with the others of its show in watching
     * order; then time, then the id. The same copies always give the same order, whichever order they are listed in.
     */
    fun order(copies: List<QueuedCopy>): List<QueuedCopy> {
        val arranged = copies.filter { it.viewerPosition != null }.sortedWith(compareBy<QueuedCopy>({ it.viewerPosition }, { it.id }))
        val standing = copies.filter { it.viewerPosition == null }
        // A show's episodes stay together: the group is as old as its oldest copy, in the same class (by hand or automatic).
        fun work(copy: QueuedCopy) = copy.showId ?: copy.id
        val groupTime = standing.groupBy { it.automatic to work(it) }.mapValues { (_, group) -> group.minOf { it.createdAtEpochMs } }
        val sorted = standing.sortedWith(
            compareBy<QueuedCopy>(
                { it.automatic },
                { groupTime.getValue(it.automatic to work(it)) },
                { work(it) },
                { it.season ?: Int.MAX_VALUE },
                { it.episode ?: Int.MAX_VALUE },
                { it.createdAtEpochMs },
                { it.id },
            ),
        )
        return arranged + sorted
    }

    /** The ids after the viewer moved [id]: one place up, one place down, or to the front. Anything not in [order] is left as it is. */
    fun moved(order: List<String>, id: String, move: QueueMove): List<String> {
        val index = order.indexOf(id)
        if (index < 0) return order
        val result = order.toMutableList()
        when (move) {
            QueueMove.UP -> if (index > 0) result[index - 1] = result.set(index, result[index - 1])
            QueueMove.DOWN -> if (index < result.lastIndex) result[index + 1] = result.set(index, result[index + 1])
            QueueMove.TOP -> { result.removeAt(index); result.add(0, id) }
        }
        return result
    }
}

/** Why a copy waits instead of being made. Each is a sentence the viewer is told. */
enum class WaitReason {
    /** An automatic copy waits for a network that is not metered. */
    METERED_NETWORK,

    /** An automatic copy waits for a battery that is not low, or for the charger. */
    BATTERY_LOW,

    /** Automatic copies reached the limit set for them. */
    OVER_LIMIT,

    /** There is not the room, counting the reserve. */
    NOT_ENOUGH_SPACE,

    /** The system stopped the background work (its time ran out, or it needed the resources); the copy continues where it was. */
    SYSTEM_STOPPED,
}

/** What the device says about the moment. A platform fills it; where it cannot know, the defaults ask for nothing. */
data class DeviceConditions(
    val unmetered: Boolean = true,
    val batteryLow: Boolean = false,
    val charging: Boolean = false,
) {
    companion object {
        val UNRESTRICTED = DeviceConditions()

        /** Below this share of charge a battery is low, unless it is charging. */
        const val LOW_BATTERY_PERCENT = 20

        /**
         * What a platform's readings make of the moment. A battery whose level is not known is not low; a network that is not
         * known to be metered is not treated as one.
         */
        fun from(unmetered: Boolean?, batteryPercent: Int?, charging: Boolean, systemSaysLow: Boolean = false): DeviceConditions =
            DeviceConditions(
                unmetered = unmetered ?: true,
                batteryLow = !charging && (systemSaysLow || (batteryPercent != null && batteryPercent in 0 until LOW_BATTERY_PERCENT)),
                charging = charging,
            )
    }
}

object WaitRules {
    /** What automatic copies may take together: what the viewer set, or by default a tenth of the room there is (D-54). */
    fun limitBytes(chosen: Long?, freeBytes: Long): Long = chosen ?: (freeBytes / 10).coerceAtLeast(0)

    /**
     * What a copy that is to be made waits for, or null when nothing stops it. [bytes] is what it will still write,
     * [automaticBytes] what other automatic copies already hold or will write, [usableBytes] the room less the reserve.
     * A copy asked for by hand waits for room only: the metered network and the limit are told to the viewer before, not after ([asksBefore]).
     */
    fun waitingFor(
        automatic: Boolean,
        conditions: DeviceConditions,
        bytes: Long,
        automaticBytes: Long,
        limitBytes: Long,
        usableBytes: Long,
    ): WaitReason? = when {
        automatic && !conditions.unmetered -> WaitReason.METERED_NETWORK
        automatic && conditions.batteryLow && !conditions.charging -> WaitReason.BATTERY_LOW
        automatic && automaticBytes + bytes > limitBytes -> WaitReason.OVER_LIMIT
        bytes > usableBytes -> WaitReason.NOT_ENOUGH_SPACE
        else -> null
    }

    /** Whether a copy under way is stopped now rather than finished: only an automatic one, and only by the device's conditions. */
    fun stopsRunning(automatic: Boolean, conditions: DeviceConditions): Boolean =
        automatic && (!conditions.unmetered || (conditions.batteryLow && !conditions.charging))

    /** What a copy asked for by hand must ask the viewer before it starts. */
    enum class Ask { NOTHING, METERED_NETWORK, OVER_LIMIT }

    fun asksBefore(automatic: Boolean, conditions: DeviceConditions, bytes: Long, automaticBytes: Long, limitBytes: Long): Ask = when {
        automatic -> Ask.NOTHING
        !conditions.unmetered -> Ask.METERED_NETWORK
        automaticBytes + bytes > limitBytes && automaticBytes > 0 -> Ask.OVER_LIMIT
        else -> Ask.NOTHING
    }
}

/** How a failure is handled. */
enum class FailureKind {
    /** Trying again cannot help: the source no longer has the file or does not hand it out. */
    PERMANENT,

    /** It passes by itself: a source away, a broken connection, storage not plugged in. */
    TEMPORARY,

    /** Only the viewer can change it: free room, or look at an error nobody can name. */
    NEEDS_VIEWER,
}

/** What becomes of a copy that stopped. */
sealed interface Retry {
    /** Not tried again by Reflux: [kind] says why. */
    data class Never(val kind: FailureKind) : Retry

    /** Tried again at [atEpochMs]; this will be try number [attempt]. */
    data class At(val atEpochMs: Long, val attempt: Int) : Retry

    /** Tried [attempts] times and given up; the viewer can still ask again. */
    data class GaveUp(val attempts: Int) : Retry
}

object RetryPlan {
    /** How many times Reflux tries again by itself after the first failure. */
    const val MAX_RETRIES = 5

    /** The waits before each retry, growing: 30 seconds, then 2, 10, 30 minutes and 2 hours. */
    val INTERVALS_MS: List<Long> = listOf(30_000L, 120_000L, 600_000L, 1_800_000L, 7_200_000L)

    fun kindOf(failure: DownloadFailure): FailureKind = when (failure) {
        DownloadFailure.MEDIA_GONE, DownloadFailure.NOT_ALLOWED -> FailureKind.PERMANENT
        DownloadFailure.SOURCE_UNAVAILABLE, DownloadFailure.INTERRUPTED, DownloadFailure.STORAGE_UNAVAILABLE -> FailureKind.TEMPORARY
        DownloadFailure.INSUFFICIENT_STORAGE, DownloadFailure.UNKNOWN -> FailureKind.NEEDS_VIEWER
    }

    /** What follows a failure when [retriesMade] automatic tries were already made after the first. */
    fun after(failure: DownloadFailure, retriesMade: Int, now: Long): Retry {
        val kind = kindOf(failure)
        if (kind != FailureKind.TEMPORARY) return Retry.Never(kind)
        if (retriesMade >= MAX_RETRIES) return Retry.GaveUp(retriesMade)
        return Retry.At(now + INTERVALS_MS[retriesMade.coerceAtLeast(0)], retriesMade + 1)
    }

    /** Whether a copy waiting for its retry is tried now: its time has come, or the network is back (which does not use up a try). */
    fun due(retryAt: Long?, now: Long, networkReturned: Boolean): Boolean = retryAt != null && (networkReturned || retryAt <= now)
}

/** One episode of a show, as far as keeping the next ones ready needs to know. */
data class EpisodeCopy(
    val id: MediaId,
    /** Watched to the end by the profile whose rule it is. */
    val finished: Boolean,
    /** A version that plays is on the device, whichever it is. */
    val onDevice: Boolean,
    /** A copy of it waits or is being made. */
    val pending: Boolean = false,
)

/** What keeping the next episodes ready decided. */
data class ReadyAhead(
    /** The episodes that should be there: the next [ahead] after the last one finished. */
    val window: List<MediaId>,
    /** Of those, the ones to download now. */
    val wanted: List<MediaId>,
)

object NextEpisodes {
    /** Off until the viewer switches it on for a show; then this many ahead (D-54). */
    const val DEFAULT_AHEAD = 3
    const val MAX_AHEAD = 10

    /**
     * The episodes to have ready for a show the viewer chose, from its [episodes] in watching order: the [ahead] after the last
     * one finished (from the first, when none is). Only those neither on the device in some version nor already waiting are wanted.
     */
    fun plan(episodes: List<EpisodeCopy>, ahead: Int): ReadyAhead {
        val count = ahead.coerceIn(0, MAX_AHEAD)
        val start = episodes.indexOfLast { it.finished } + 1
        val window = episodes.drop(start).take(count)
        return ReadyAhead(window.map { it.id }, window.filter { !it.onDevice && !it.pending }.map { it.id })
    }

    /** What of the wanted episodes fits, and what ended it when not all of them do. */
    data class Fit(val accepted: List<MediaId>, val endedBy: WaitReason?)

    /**
     * Takes the wanted episodes in order while they stay within the limit for automatic copies and the room there is.
     * The first that does not ends the run: later ones are not taken in its place, so that the order is the viewer's.
     */
    fun fit(wanted: List<Pair<MediaId, Long>>, automaticBytes: Long, limitBytes: Long, usableBytes: Long): Fit {
        var taken = automaticBytes
        var room = usableBytes
        val accepted = ArrayList<MediaId>()
        for ((id, bytes) in wanted) {
            if (taken + bytes > limitBytes) return Fit(accepted, WaitReason.OVER_LIMIT)
            if (bytes > room) return Fit(accepted, WaitReason.NOT_ENOUGH_SPACE)
            accepted += id
            taken += bytes
            room -= bytes
        }
        return Fit(accepted, null)
    }
}

/** What the viewer chose to happen to copies once watched (DOWN-09). */
enum class FinishedPolicy { KEEP, ASK, REMOVE }

/** A copy on the device with who has finished it. */
data class FinishedCopy(
    val id: String,
    val episode: Boolean,
    val bytes: Long,
    /** Every profile that keeps it or can see it, and whether that profile has watched it to the end. */
    val audience: Map<String, Boolean>,
    /** When it will be let go, or null while none is meant to be. */
    val removalDueAtEpochMs: Long? = null,
) {
    /** Watched to the end by every one of them. A copy nobody has a view of is never finished. */
    val finished: Boolean get() = audience.isNotEmpty() && audience.values.all { it }
}

object FinishedCopies {
    /** How long a copy chosen for removal waits, if Reflux is not started again first. */
    const val GRACE_MS: Long = 24L * 60 * 60 * 1000

    /** What "ask" offers: the finished ones, with their size. Nothing is offered under another policy. */
    fun offered(policy: FinishedPolicy, copies: List<FinishedCopy>): List<FinishedCopy> =
        if (policy == FinishedPolicy.ASK) copies.filter { it.finished } else emptyList()

    /** The copies that "remove after watching" now chooses: finished episodes not already chosen. Films are never chosen. */
    fun toSchedule(policy: FinishedPolicy, copies: List<FinishedCopy>): List<String> =
        if (policy == FinishedPolicy.REMOVE) copies.filter { it.finished && it.episode && it.removalDueAtEpochMs == null }.map { it.id } else emptyList()

    /** The copies that were chosen and are no longer finished (another profile started the episode again, or it was marked unwatched): they stay. */
    fun toKeep(copies: List<FinishedCopy>): List<String> = copies.filter { it.removalDueAtEpochMs != null && !it.finished }.map { it.id }

    /**
     * What is let go now: a chosen copy whose day has passed, or, at a start ([atStart]), any copy chosen before this run began
     * ([startedAt]: a copy chosen in this run waits its day), provided it is still finished by everyone. A choice is withdrawn by
     * [toKeep] before this runs, which is how it is undone.
     */
    fun toRemove(copies: List<FinishedCopy>, now: Long, atStart: Boolean, startedAt: Long = Long.MAX_VALUE): List<String> =
        copies.filter { copy ->
            val due = copy.removalDueAtEpochMs
            copy.finished && copy.episode && due != null && (now >= due || (atStart && due - GRACE_MS < startedAt))
        }.map { it.id }
}

/** Why a copy is not the right one any more. */
enum class Staleness {
    CURRENT,

    /** The origin's size or time is not what it was when the copy was made. */
    ORIGIN_CHANGED,

    /** Another version of the work would clearly play better on this device. */
    BETTER_VERSION,
}

object CopyFreshness {
    /** File times of some shares are rounded to two seconds; a difference within that is no change. */
    const val TIME_TOLERANCE_MS = 2_000L

    /**
     * Whether the origin is no longer what it was. What was not recorded is not known to have changed: an origin
     * whose size or time was never kept never marks its copy.
     */
    fun originChanged(recordedSize: Long?, recordedModifiedAt: Long?, currentSize: Long, currentModifiedAt: Long): Boolean {
        val sizeChanged = recordedSize != null && recordedSize > 0 && currentSize > 0 && recordedSize != currentSize
        val timeChanged = recordedModifiedAt != null && recordedModifiedAt > 0 && currentModifiedAt > 0 &&
            kotlin.math.abs(recordedModifiedAt - currentModifiedAt) > TIME_TOLERANCE_MS
        return sizeChanged || timeChanged
    }

    /**
     * The version that would clearly play better than [origin] on [device], or null. Clearly better is that Best Version puts it
     * first and the device does not show and play the two alike: a larger file of the same picture and sound is not better.
     * Where the versions are is not a reason, and neither is a source being away.
     */
    fun betterVersion(origin: VersionCandidate, others: List<VersionCandidate>, device: DeviceCapabilities): VersionId? {
        val candidates = (listOf(origin) + others.filter { it.version.id != origin.version.id }).map { it.copy(availability = Availability.AVAILABLE) }
        val ranked = VersionSelector.select(candidates, device).ranked
        val mine = ranked.first { it.version.id == origin.version.id }
        val top = ranked.first()
        if (top.version.id == mine.version.id || top.assessment.verdict == PlaybackVerdict.UNSUPPORTED) return null
        return if (VersionSelector.equivalent(top, mine, device)) null else top.version.id
    }

    fun assess(
        recordedSize: Long?,
        recordedModifiedAt: Long?,
        origin: VersionCandidate,
        others: List<VersionCandidate>,
        device: DeviceCapabilities,
    ): Staleness = when {
        originChanged(recordedSize, recordedModifiedAt, origin.version.sizeBytes, origin.version.modifiedAtEpochMs) -> Staleness.ORIGIN_CHANGED
        betterVersion(origin, others, device) != null -> Staleness.BETTER_VERSION
        else -> Staleness.CURRENT
    }
}

/** The copies of one work, for a card that says "2 versions". */
data class WorkCopies(val itemId: MediaId, val copies: List<Download>) {
    val versions: Int get() = copies.size
    val bytes: Long get() = copies.sumOf { it.totalBytes ?: it.bytesDownloaded }
}

object DownloadGroups {
    /** Copies grouped by the work they are a version of, in the order the first of each was made. */
    fun byWork(downloads: List<Download>): List<WorkCopies> =
        downloads.sortedWith(compareBy({ it.createdAtEpochMs }, { it.id })).groupBy { it.itemId }.map { (item, copies) -> WorkCopies(item, copies) }
}
