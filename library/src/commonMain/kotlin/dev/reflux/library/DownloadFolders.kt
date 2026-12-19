package dev.reflux.library

import dev.reflux.core.offline.Download
import dev.reflux.core.offline.StorageSnapshot

// Where copies are kept (DOWN-05). On a desktop the viewer may choose a folder, on another drive or a removable one, for new
// copies; copies already made stay where they are unless the viewer moves them. A copy's place is a part of its path
// ([DownloadPaths]), so that everything that opens, measures or removes a copy goes to the right folder without knowing why.
// On Android the folder stays the application's own and none of this is offered.

/** The folder choice kept for this device: where new copies go, or null for where Reflux keeps them otherwise. */
fun Library.downloadsFolder(): String? = setting(DOWNLOADS_FOLDER)?.takeIf { it.isNotBlank() }

fun Library.setDownloadsFolder(folder: String?) = setSetting(DOWNLOADS_FOLDER, folder?.takeIf { it.isNotBlank() })

private const val DOWNLOADS_FOLDER = "downloads.folder"

/**
 * A copy's path as the library keeps it: the file's name alone for a copy kept where Reflux keeps them, or the folder and the
 * name together (`@<folder>|<name>`) for a copy kept in a folder the viewer chose. The folder is whole and absolute.
 */
object DownloadPaths {
    private const val MARK = '@'
    private const val SEPARATOR = '|'

    fun inFolder(folder: String?, name: String): String = if (folder == null) name else "$MARK$folder$SEPARATOR$name"

    /** The folder a copy is kept in, or null where Reflux keeps them otherwise. */
    fun folderOf(path: String): String? = if (path.startsWith(MARK) && SEPARATOR in path) path.substring(1, path.lastIndexOf(SEPARATOR)) else null

    /** The file's own name, without its folder. */
    fun nameOf(path: String): String = if (folderOf(path) != null) path.substringAfterLast(SEPARATOR) else path
}

/** A place the viewer may choose for copies without typing it: a drive or a folder the device offers. */
data class FolderSuggestion(val label: String, val path: String)

/** What came of checking a folder the viewer chose for copies. */
sealed interface FolderCheck {
    /** The folder is there and can be written to. [folder] is the one that is used: a folder of Reflux's own inside the one chosen. */
    data class Usable(val folder: String, val storage: StorageSnapshot) : FolderCheck

    /** It cannot be used; [why] says so in words the viewer can act on. */
    data class Refused(val why: String) : FolderCheck

    /** This device keeps its copies in the one place it has. */
    data object Unsupported : FolderCheck
}

/** What became of an attempt to move the copies somewhere else ([Offline.moveCopies]). */
data class MoveReport(
    /** Copies now where they were asked to be. */
    val moved: Int,
    /** Copies that were already there. */
    val alreadyThere: Int,
    /** Copies whose drive is not connected: they stay where they are, away, and nothing was lost. */
    val away: Int,
    /** Copies that could not be moved; each is as it was. */
    val failed: Int,
    /** Why the move stopped before it began or part-way, when it did. */
    val stoppedFor: MoveStop? = null,
)

enum class MoveStop {
    /** The viewer stopped it. What was moved is moved; the rest is as it was. */
    CANCELLED,

    /** The place the copies were to go to has no room for them; nothing was moved. */
    NOT_ENOUGH_SPACE,

    /** The place the copies were to go to cannot be reached. */
    DESTINATION_AWAY,

    /** This device keeps its copies in one place. */
    UNSUPPORTED,
}

/** The copies kept in [folder] (null: where Reflux keeps them otherwise), finished or not. */
fun Library.downloadsIn(folder: String?): List<Download> = downloads().filter { DownloadPaths.folderOf(it.path) == folder }

/** The folders copies are kept in apart from the default one, each with how many copies it holds. */
fun Library.downloadFolders(): Map<String, Int> =
    downloads().mapNotNull { DownloadPaths.folderOf(it.path) }.groupingBy { it }.eachCount()
