package dev.reflux.core.versions

import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaVersion
import dev.reflux.core.model.VersionId
import dev.reflux.core.model.WatchState
import dev.reflux.core.playback.Capabilities
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.DynamicRange
import dev.reflux.core.playback.PlaybackAssessment
import dev.reflux.core.playback.PlaybackAssessor
import dev.reflux.core.playback.PlaybackIssue
import dev.reflux.core.playback.PlanOutcome
import dev.reflux.core.playback.PlaybackPlanner
import dev.reflux.core.playback.PlaybackRequirements
import dev.reflux.core.playback.PlaybackVerdict
import dev.reflux.core.playback.Support
import dev.reflux.core.playback.TrackPreferences
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.watch.Handoff
import dev.reflux.core.watch.TimelineMatch

/** A version together with the state of the source that holds it. */
data class VersionCandidate(
    val version: MediaVersion,
    val availability: Availability,
    val locality: SourceLocality,
    /** What its source declares. A version this device cannot play may still play through its source. */
    val source: Set<SourceCapability> = emptySet(),
)

/** The criteria Best Version uses, in priority order. The first one that differs decides. */
enum class SelectionCriterion {
    /** Its source can be reached. */
    AVAILABILITY,

    /** This device can play it at all. */
    COMPATIBILITY,

    /** The viewer is part-way through one cut; another copy of that cut continues exactly where they are. */
    CONTINUITY,

    /** The version the user pinned for this work. */
    USER_PREFERENCE,

    /** How well this device plays it: without software decoding, tone mapping, and the like. */
    FEWER_COMPROMISES,
    RESOLUTION,
    DYNAMIC_RANGE,
    AUDIO,
    LOCALITY,
    BITRATE,
    STABLE_ORDER,
}

data class RankedVersion(
    val candidate: VersionCandidate,
    val assessment: PlaybackAssessment,
    /** The device cannot play it as it is, and its source can convert it into something it can. */
    val throughSource: Boolean = false,
    /** It plays here only without its sound: no track of it can be decoded here, nor converted by its source (B-230). */
    val silent: Boolean = false,
) {
    val version: MediaVersion get() = candidate.version

    /** Whether Reflux should offer to play this version at all. */
    val playable: Boolean
        get() = candidate.availability != Availability.UNAVAILABLE && (assessment.verdict != PlaybackVerdict.UNSUPPORTED || throughSource)
}

/** The outcome of Best Version: an ordered list plus why the winner beat the runner-up. */
data class VersionSelection(
    val ranked: List<RankedVersion>,
    /** The criterion that separated the first and second versions, when there are at least two. */
    val decidedBy: SelectionCriterion?,
) {
    val best: RankedVersion? get() = ranked.firstOrNull()?.takeIf { it.playable }
}

/**
 * Best Version: deterministic, explainable ranking of the versions of one work for the current device.
 *
 * In order: what can be played here at all; the cut the viewer is part-way through; the version the user
 * pinned; how well and in what quality this device plays it; and, among versions that are equivalent by all
 * of that, the closest copy.
 *
 * Quality is what this device can actually show and play: a version it plays with compromises loses to one
 * it plays cleanly, and resolution, dynamic range, and audio only count as far as the display and outputs
 * reach (a higher resolution than the display can show is not better). A local file is therefore preferred
 * to the same thing streamed, and never to something materially better (docs/product/WATCH_STATE.md).
 */
object VersionSelector {
    /**
     * @param preferred the version the user pinned for this work.
     * @param resuming the viewer's progress, when playback is going to continue from it.
     * @param continuing playback picks up again after an interruption ([WatchRules.resumePosition]).
     * @param preferences the viewer's languages, so that a version is judged by the audio track it would play.
     */
    fun select(
        candidates: List<VersionCandidate>,
        device: DeviceCapabilities,
        preferred: VersionId? = null,
        resuming: WatchState? = null,
        continuing: Boolean = false,
        preferences: TrackPreferences? = null,
    ): VersionSelection {
        val ranked = candidates.map { candidate ->
            val assessment = preferences?.let { PlaybackPlanner.assess(PlaybackRequirements(candidate.version, it), device) }
                ?: PlaybackAssessor.assess(candidate.version.stream, device)
            val viewer = preferences ?: TrackPreferences(emptyList())
            // What its own source makes of it: a server converts what the device cannot take, a copy on the device does not.
            val route by lazy { PlaybackPlanner.plan(PlaybackRequirements(candidate.version, viewer, candidate.source), device).outcome }
            val convertible = assessment.verdict == PlaybackVerdict.UNSUPPORTED && route != PlanOutcome.CANNOT_PLAY
            val silent = assessment.verdict != PlaybackVerdict.UNSUPPORTED && PlaybackIssue.NO_PLAYABLE_AUDIO in assessment.issues && route == PlanOutcome.PLAYS_WITHOUT_AUDIO
            RankedVersion(candidate, assessment, convertible, silent)
        }
        val criteria = criteria(device, preferred, resuming, continuing)
        val comparator = Comparator<RankedVersion> { a, b ->
            for ((_, compare) in criteria) {
                val result = compare(a, b)
                if (result != 0) return@Comparator result
            }
            0
        }
        val sorted = ranked.sortedWith(comparator)
        val decidedBy = if (sorted.size >= 2) {
            criteria.firstOrNull { (_, compare) -> compare(sorted[0], sorted[1]) != 0 }?.first
        } else {
            null
        }
        return VersionSelection(sorted, decidedBy)
    }

    /**
     * Whether this device would show and play [a] and [b] equally well: nothing sets them apart until
     * where they are kept and how large they are.
     */
    fun equivalent(a: RankedVersion, b: RankedVersion, device: DeviceCapabilities, preferred: VersionId? = null, resuming: WatchState? = null): Boolean =
        criteria(device, preferred, resuming, continuing = false).takeWhile { it.first != SelectionCriterion.LOCALITY }.all { (_, compare) -> compare(a, b) == 0 }

    /** Each criterion returns a negative number when the first argument is better. */
    private fun criteria(
        device: DeviceCapabilities,
        preferred: VersionId?,
        resuming: WatchState?,
        continuing: Boolean,
    ): List<Pair<SelectionCriterion, (RankedVersion, RankedVersion) -> Int>> = listOf(
        SelectionCriterion.AVAILABILITY to { a, b -> availabilityRank(a).compareTo(availabilityRank(b)) },
        // Played with its sound before played without: a copy on the device whose sound nothing here decodes loses to the
        // same film from a server that converts it (B-230).
        SelectionCriterion.COMPATIBILITY to { a, b -> better(supported(a), supported(b)).takeIf { it != 0 } ?: better(!a.silent, !b.silent) },
        SelectionCriterion.CONTINUITY to { a, b -> breaksContinuity(a, resuming, continuing).compareTo(breaksContinuity(b, resuming, continuing)) },
        SelectionCriterion.USER_PREFERENCE to { a, b -> better(isPreferred(a, preferred), isPreferred(b, preferred)) },
        SelectionCriterion.FEWER_COMPROMISES to { a, b ->
            compareValuesBy(a, b, { it.assessment.verdict }, { it.assessment.compromises.size })
        },
        SelectionCriterion.RESOLUTION to { a, b -> effectiveHeight(b, device).compareTo(effectiveHeight(a, device)) },
        SelectionCriterion.DYNAMIC_RANGE to { a, b -> shownRange(b, device).compareTo(shownRange(a, device)) },
        SelectionCriterion.AUDIO to { a, b -> audioScore(b, device).compareTo(audioScore(a, device)) },
        SelectionCriterion.LOCALITY to { a, b -> a.candidate.locality.compareTo(b.candidate.locality) },
        SelectionCriterion.BITRATE to { a, b -> b.version.sizeBytes.compareTo(a.version.sizeBytes) },
        SelectionCriterion.STABLE_ORDER to { a, b -> a.version.id.value.compareTo(b.version.id.value) },
    )

    private fun better(a: Boolean, b: Boolean): Int = b.compareTo(a)

    private fun supported(version: RankedVersion): Boolean = version.assessment.verdict != PlaybackVerdict.UNSUPPORTED || version.throughSource

    private fun isPreferred(version: RankedVersion, preferred: VersionId?): Boolean =
        version.version.id == preferred && version.playable

    private fun breaksContinuity(version: RankedVersion, resuming: WatchState?, continuing: Boolean): Boolean =
        Handoff.relation(resuming, version.version, continuing) == TimelineMatch.DIFFERENT

    /**
     * Only a source known to be away sets a version back. One not checked yet (just added, or signed in to
     * again) may well be there: ranking it below every reachable copy put a copy this device cannot play
     * ahead of one it can, and a pinned copy behind another.
     */
    private fun availabilityRank(version: RankedVersion): Int = if (version.candidate.availability == Availability.UNAVAILABLE) 1 else 0

    private fun effectiveHeight(version: RankedVersion, device: DeviceCapabilities): Int {
        val height = version.version.stream.video?.nominalHeight ?: return 0
        return device.display.maxHeight?.let { minOf(height, it) } ?: height
    }

    private fun shownRange(version: RankedVersion, device: DeviceCapabilities): Int {
        val video = version.version.stream.video ?: return DynamicRange.SDR.ordinal
        val range = video.dynamicRange
        return when {
            range !in device.display.dynamicRanges -> DynamicRange.SDR.ordinal
            Capabilities.display(video, device).show != Support.UNSUPPORTED -> range.ordinal
            // Dolby Vision the device cannot decode shows as its base layer, where it has one.
            video.hasCompatibleBaseLayer && DynamicRange.HDR10 in device.display.dynamicRanges -> DynamicRange.HDR10.ordinal
            else -> DynamicRange.SDR.ordinal
        }
    }

    private fun audioScore(version: RankedVersion, device: DeviceCapabilities): Int =
        version.version.stream.audio.maxOfOrNull { track ->
            val passthrough = track.codec in device.audioPassthrough
            val channels = (track.channels ?: 2).let { if (passthrough) it else minOf(it, device.maxOutputChannels) }
            val lossless = if (track.codec.lossless && (passthrough || track.codec in device.audioDecoders)) 1 else 0
            val atmos = if (track.atmos && Capabilities.audio(track, device).atmos != Support.UNSUPPORTED) 1 else 0
            channels * 100 + atmos * 10 + lossless
        } ?: 0
}
