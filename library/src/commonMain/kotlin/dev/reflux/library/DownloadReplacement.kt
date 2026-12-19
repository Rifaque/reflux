package dev.reflux.library

import dev.reflux.core.offline.CopyFreshness
import dev.reflux.core.offline.Download
import dev.reflux.core.offline.DownloadFailure
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.versions.VersionCandidate

// A newer version of what a copy was made from (DOWN-11): the copy says so, the viewer decides, and the old copy stays whole and playable
// until the new one is complete. Nothing is replaced by itself.

/**
 * The version that would take the place of [download]'s copy: its origin, when the origin's file changed since the copy was made, or the
 * other version that would clearly play better on [device]. Null when the copy is the right one ([CopyFreshness]).
 */
fun Library.replacementFor(download: Download, device: DeviceCapabilities): VersionInfo? {
    val origin = version(download.originVersionId) ?: return null
    if (CopyFreshness.originChanged(download.originSize, download.originModifiedAtEpochMs, origin.version.sizeBytes, origin.version.modifiedAtEpochMs)) return origin
    val others = versions(download.itemId).filter { it.version.location.sourceId != DownloadsSource.ID && it.version.id != origin.version.id }
    val better = CopyFreshness.betterVersion(
        VersionCandidate(origin.version, origin.availability, origin.locality),
        others.map { VersionCandidate(it.version, it.availability, it.locality) },
        device,
    ) ?: return null
    return others.firstOrNull { it.version.id == better }
}

/** Where the making of a newer copy of one download stands. It is in memory only: a restart abandons it and the copy is as it was. */
data class ReplacementState(
    val bytes: Long = 0,
    val total: Long? = null,
    /** Set when it stopped short, with why; the copy that was there is as it was. */
    val failed: DownloadFailure? = null,
) {
    val running: Boolean get() = failed == null
    val progress: Float? get() = total?.takeIf { it > 0 }?.let { (bytes.toDouble() / it).toFloat().coerceIn(0f, 1f) }
}

/** What asking for a newer copy came to. */
enum class ReplaceStart {
    STARTED,

    /** The copy is the right one: its origin is as it was and nothing plays clearly better here. */
    NOTHING_NEWER,

    /** The copy is not finished, or not there. */
    NOT_FINISHED,

    ALREADY_UNDER_WAY,

    /** Downloads are not running (not started). */
    NOT_RUNNING,
}
