package dev.reflux.ui.state

import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.SourceId
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.PlaybackFailure
import dev.reflux.core.playback.PlaybackVerdict
import dev.reflux.core.playback.TrackPreferences
import dev.reflux.core.source.MediaSource
import dev.reflux.core.watch.ResumeBasis
import dev.reflux.core.watch.ResumePoint
import dev.reflux.library.Library
import dev.reflux.library.transfer.ExportFailure

/**
 * What Reflux tells the user when something cannot be done. Every failure the experience layer knows about
 * is worded here: what happened, in the user's terms, and what they can do about it. Technical detail goes
 * to [Platform.report] instead of the screen.
 */
internal object Problems {
    const val EXPORT_NOT_STARTED = "The copies couldn't be exported just now."
    const val SHARE_NOT_OPENED = "This couldn't be shared just now."
    const val NOT_SHOWN_IN_FOLDER = "The folder couldn't be opened."

    fun export(why: ExportFailure): String = when (why) {
        ExportFailure.SOURCE_MISSING -> "The copy is no longer on this device."
        ExportFailure.COULD_NOT_READ -> "The copy couldn't be read to its end."
        ExportFailure.NO_ROOM -> "There isn't enough room in the folder."
        ExportFailure.FILE_TOO_LARGE -> "The drive is formatted as FAT32, which holds no file over 4 GB."
        ExportFailure.DESTINATION_GONE -> "The folder is no longer there. If it is on a drive, connect it again."
        ExportFailure.COULD_NOT_WRITE -> "The folder didn't take the file."
    }

    const val NOTHING_TO_PLAY = "There is nothing to play here yet."
    const val PLAYBACK_DID_NOT_START = "Playback couldn't start. Try again, or restart Reflux."
    const val LIBRARY_NOT_UPDATED = "Couldn't update the library. Reflux will try again."
    const val FOLDER_NOT_ADDED = "That folder couldn't be added."
    const val STORAGE_NOT_ALLOWED = "Reflux needs your permission to read this device's storage before it can find your media."
    const val FOLDER_NOT_OPENED = "That folder couldn't be opened."
    const val OFFLINE_PREPARING = "Preparing the best offline version for this device."
    const val OFFLINE_PREPARING_TO_FIT = "Preparing the best offline version that fits on this device."
    const val OFFLINE_PREPARING_WITHOUT_SOUND = "Downloading. This device can't play its sound, so the download will play without sound."
    const val OFFLINE_NOT_PREPARED = "That couldn't be prepared for offline."
    const val OFFLINE_RESUMED = "Picking up where the download stopped."
    const val OFFLINE_PIN_SET_ASIDE = "The version you chose can't be downloaded right now. This is the best one that can be."
    const val DOWNLOAD_NOT_CHANGED = "That download couldn't be changed."
    const val ENTER_ADDRESS = "Enter the address first."
    const val ENTER_USERNAME = "Enter the user name you use for this server."
    const val SOURCE_NOT_REMOVED = "That source couldn't be removed."
    const val TRACK_GONE ="That track is no longer available."
    const val MANAGER_ONLY = "Only a profile that manages this device can do that."
    const val LAST_MANAGER = "Somebody has to manage this device. Choose another profile to manage it first."

    /** The television's subtitle list, for a local video with no subtitle in it (DECISIONS.md, 2026-10-17). */
    const val SIDECARS_UNREADABLE = "Subtitle files beside videos can't be read on this TV"
    const val PLAYBACK_STALLED = "Playback isn't starting. The file may be slow to reach, or video couldn't be started on this device."
    const val PASSTHROUGH_REFUSED = dev.reflux.core.playback.PassthroughPolicy.REFUSED_NOTICE
    const val NO_SOUND = "This is playing without sound. Its audio can't be decoded on this device."
    const val SUBTITLE_UNAVAILABLE = "These subtitles couldn't be loaded. Playback continues without them."
    const val CANNOT_SEEK = "You can't skip through this file on this device."
    const val PLACE_NOT_REACHED = "This file can't start partway through on this device, so it's playing from the beginning."
    const val SOURCE_STOPPED = "The source stopped sending this. It may be asleep, busy, or no longer connected."
    const val IDENTIFY_SEARCH = "That search didn't work. Try again in a moment."
    const val IDENTIFY_APPLY = "That couldn't be changed. Your library is as it was."

    fun noEngine(hint: String?): String = listOfNotNull("Reflux has no playback engine on this device yet.", hint).joinToString(" ")

    fun folder(choice: FolderChoice): String? = when (choice) {
        FolderChoice.Cancelled, is FolderChoice.Added -> null
        is FolderChoice.AlreadyInLibrary -> "That folder is already in your library, as part of ${choice.sourceName}."
        is FolderChoice.Unreadable ->
            "Reflux can't open “${choice.name}”. Check that it is connected and that you are allowed to read it."
        is FolderChoice.NotAFolder -> "“${choice.name}” isn't a folder Reflux can read media from."
    }

    /**
     * Said when playback continues on a copy that is not the same edit as the one the viewer was watching,
     * so that landing somewhere else than where they stopped does not go unexplained.
     */
    fun handoff(resume: ResumePoint): String? = when (resume.basis) {
        ResumeBasis.ADJUSTED -> "This is a different cut from the one you were watching. Playback picks up a little before where you stopped."
        ResumeBasis.NOT_TRANSFERABLE -> "This is a different cut from the one you were watching, so it starts from the beginning."
        else -> null
    }

    /** @param undecodable the video codecs nothing here decodes, as the engine names them, where that is what went wrong. */
    fun playback(failure: PlaybackFailure?, undecodable: List<String> = emptyList()): String = when (failure) {
        PlaybackFailure.UNREACHABLE -> "This file couldn't be opened. It may have been moved or deleted, or its drive or share was disconnected."
        PlaybackFailure.INCOMPLETE -> "This file is incomplete: it ends before the video does. It may still be copying, or the copy may have stopped partway."
        PlaybackFailure.UNSUPPORTED -> when {
            undecodable.isEmpty() -> "This file isn't in a format Reflux can play."
            else -> undecodable.mapNotNull(::videoCodecName).distinct().joinToString(" and ").let { names ->
                if (names.isEmpty()) "This device can't decode this file's video." else "This device can't decode this file's video ($names)."
            }
        }
        PlaybackFailure.OUTPUT -> "Reflux couldn't start video or audio on this device."
        PlaybackFailure.UNKNOWN, null -> "Playback stopped unexpectedly."
    }
}

/**
 * A playback failure as the player shows it: [message] for the user, [detail] from the engine for diagnostics.
 * [canRetry] offers Try again, for failures that may pass (a source that stopped answering or sending).
 */
data class PlaybackError(val message: String, val detail: String?, val canRetry: Boolean = false)

/** Why nothing of [itemId] can be played right now: no file, sources that are away, or formats this device lacks. */
internal fun Library.unplayableReason(
    itemId: MediaId,
    device: DeviceCapabilities,
    sources: (SourceId) -> MediaSource?,
    preferences: TrackPreferences? = null,
    scope: dev.reflux.library.LibraryScope = dev.reflux.library.LibraryScope.Unified,
): String {
    val ranked = selectVersion(itemId, device, preferences = preferences, sourceCapabilities = { sources(it)?.descriptor?.capabilities.orEmpty() }, scope = scope).ranked
    if (ranked.isEmpty()) return Problems.NOTHING_TO_PLAY
    val reachable = ranked.filter { it.candidate.availability != Availability.UNAVAILABLE && sources(it.version.location.sourceId) != null }
    if (reachable.isEmpty()) {
        val records = ranked.mapNotNull { source(it.version.location.sourceId) }.distinctBy { it.id }
        val names = records.map { it.displayName }.distinct()
        // A source whose sign-in was lost (its token not kept, B-171) is not away: what to do about it is sign in again.
        if (records.isNotEmpty() && records.all { it.signInRequired }) {
            return "This can't be played right now. Sign in to ${names.joinToString(" and ")} again, in Sources."
        }
        return when (names.size) {
            0 -> "This can't be played right now. Its source isn't connected."
            1 -> "This can't be played right now. ${names.single()} isn't connected."
            else -> "This can't be played right now. ${names.joinToString(" and ")} aren't connected."
        }
    }
    val blocking = reachable.first().assessment.issues.firstOrNull { it.verdict == PlaybackVerdict.UNSUPPORTED }
    return blocking?.let { Formatting.issue(it) + "." } ?: "This can't be played right now."
}
