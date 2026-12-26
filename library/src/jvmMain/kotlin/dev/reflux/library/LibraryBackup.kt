package dev.reflux.library

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

/** What [LibraryBackup] asks of the platform's SQLite, about a file that is not open as the library. */
interface LibraryFiles {
    /** The format the file says it has, read without changing it; 0 for a file that says none. */
    fun format(file: File): Long

    /** Folds the file's journal into it, then runs [copying] while nothing else can write to it. */
    fun settled(file: File, copying: () -> Unit)

    /**
     * Runs [change] on [copy], and where it changed anything rewrites the file, so that what was there before is not left in
     * it. Leaves nothing beside it.
     */
    fun rewrite(copy: File, change: String)

    /**
     * The format of [copy], a file nothing writes to, if SQLite can read every page of it and finds nothing wrong
     * (`PRAGMA integrity_check`); null otherwise. Leaves nothing beside it.
     */
    fun formatIfWhole(copy: File): Long?

    /**
     * Writes [file] anew, so that nothing deleted from it is left in it, and empties its journals. In one transaction: it is done
     * or, when this throws, not begun. The library may be open meanwhile; whoever writes to it waits.
     */
    fun compact(file: File)

    /**
     * Whether SQLite finds something wrong with [file], journals included. Throws when it cannot tell, such as for a file another
     * program holds: that is no damage.
     */
    fun damaged(file: File): Boolean
}

/**
 * The library's format had to change and did not, because no copy of it could be made first. Nothing in the library was
 * touched: it is as the version before left it, and that version still opens it.
 */
class LibraryBackupException(val file: File, val reason: Reason, cause: Throwable? = null) : IllegalStateException(message(reason), cause) {
    sealed interface Reason {
        /** The device has too little room for the copy and the change. */
        data class NoRoom(val neededBytes: Long, val freeBytes: Long) : Reason

        /** The copy was made and is not a whole library: the disk, or the library itself, is damaged. */
        data object Damaged : Reason

        /** The copy could not be written. */
        data object NotWritten : Reason
    }

    private companion object {
        fun message(reason: Reason) = "This version of Reflux has to update your library, and copies it first. " + when (reason) {
            is Reason.NoRoom -> "That needs ${megabytes(reason.neededBytes)} MB of free space, and there are ${reason.freeBytes / 1_000_000} MB. Free some space and start Reflux again."
            Reason.Damaged -> "The copy could not be read back, so the update did not start. Check the drive, then start Reflux again."
            Reason.NotWritten -> "The copy could not be written, so the update did not start. Check the drive, then start Reflux again."
        } + " Nothing in your library was changed."

        /** Rounded up, so that freeing what is named is enough. */
        fun megabytes(bytes: Long) = (bytes + 999_999) / 1_000_000
    }
}

/**
 * Copies of the library, made beside it before its format changes (UPD-09; docs/architecture/ARCHITECTURE.md, "The library's
 * format"). An older Reflux refuses a newer library, so a copy is the only way back. A copy is named after its format
 * and the moment it was made, is checked by SQLite before the change begins, and the last [KEPT] stay.
 *
 * A copy never holds a password or a token. The library keeps those in the platform's secure storage, but one connection can
 * be in it unsealed: what an earlier version wrote on a Linux desktop without a Secret Service (SessionSeal). A copy outlives
 * signing out, so such a connection is left out of it; a library put back from it asks to be signed in to there again.
 */
class LibraryBackup(
    private val library: File,
    private val files: LibraryFiles,
    private val now: () -> Long = System::currentTimeMillis,
    /** How much room there is where the library is. */
    private val free: () -> Long = { library.absoluteFile.parentFile.usableSpace },
) {
    /** Throws [NewerLibraryException] when the library has a newer format than [supported], before anything is written to it. */
    fun refuseNewerThan(supported: Long) {
        if (!library.isFile || library.length() == 0L) return
        val format = files.format(library)
        if (format > supported) throw NewerLibraryException(library.toPath(), format, supported, openableBy(supported)?.toPath())
    }

    /**
     * Makes sure there is a checked copy before [library] goes to format [target]. Returns it, or null when the format does not
     * change: there is no library yet, or it has this format or a newer one. Throws [LibraryBackupException] when there cannot
     * be one, and the library must then not be opened.
     */
    fun beforeChangeTo(target: Long): Made? {
        val began = System.nanoTime()
        if (!library.isFile || library.length() == 0L) return null
        val format = files.format(library)
        if (format == 0L || format >= target) return null
        // What a copy that was cut short left behind.
        directory.listFiles { file -> file.name.startsWith(prefix) && file.name.endsWith(UNFINISHED) }?.forEach(File::delete)
        val needed = neededBytes()
        free().let { if (it < needed) throw LibraryBackupException(library, LibraryBackupException.Reason.NoRoom(needed, it)) }
        val made = File(directory, "$prefix$format-${now()}$SUFFIX")
        val unfinished = File(directory, made.name + UNFINISHED)
        try {
            files.settled(library) { copy(library, unfinished) }
            // A copy that is damaged may not take this: what is wrong with it is said below.
            if (formatIfWhole(unfinished) != format) throw LibraryBackupException(library, LibraryBackupException.Reason.Damaged)
            files.rewrite(unfinished, WITHOUT_UNSEALED)
            val found = formatIfWhole(unfinished)
            // What looking at it may have left beside it (Android's SQLite opens even a read-only file with a journal).
            listOf("-wal", "-shm", "-journal").forEach { File(unfinished.path + it).delete() }
            if (found != format) throw LibraryBackupException(library, LibraryBackupException.Reason.Damaged)
            if (!unfinished.renameTo(made)) throw IOException("the copy could not be named")
        } catch (e: LibraryBackupException) {
            unfinished.delete()
            throw e
        } catch (e: Exception) {
            unfinished.delete()
            throw LibraryBackupException(library, LibraryBackupException.Reason.NotWritten, e)
        }
        kept().drop(KEPT).forEach { it.file.delete() }
        return Made(made, (System.nanoTime() - began) / 1_000_000)
    }

    /** A copy just made, and how long that took. */
    data class Made(val file: File, val tookMs: Long) {
        /** For the log. */
        override fun toString() = "The library's format changes; it was copied to ${file.name} first, in $tookMs ms"
    }

    /** A copy that is there: the library as it was in format [format], at [madeAt]. */
    data class Kept(val file: File, val format: Long, val madeAt: Long)

    /** The copies beside the library, the newest first. */
    fun kept(): List<Kept> = directory.listFiles().orEmpty().mapNotNull { file ->
        val name = file.name.takeIf { it.startsWith(prefix) && it.endsWith(SUFFIX) }?.removePrefix(prefix)?.removeSuffix(SUFFIX) ?: return@mapNotNull null
        val format = name.substringBefore('-').toLongOrNull() ?: return@mapNotNull null
        Kept(file, format, name.substringAfter('-').toLongOrNull() ?: return@mapNotNull null)
    }.sortedByDescending { it.madeAt }

    /** The newest copy a Reflux that understands up to [supported] can open: what an older one names when it meets a newer library. */
    fun openableBy(supported: Long): File? = kept().firstOrNull { it.format <= supported }?.file

    private val directory: File get() = library.absoluteFile.parentFile
    private val prefix = "${library.name}.format-"

    /** The copy, and the change itself, which writes what it changes a second time before it is folded in. */
    private fun neededBytes(): Long = (library.length() + File(library.path + "-wal").length()) * 2 + MARGIN

    private fun formatIfWhole(copy: File): Long? = try {
        files.formatIfWhole(copy)
    } catch (_: Exception) {
        null // so damaged that it does not open
    }

    /** Copied and on the disk, not only handed to it: what follows relies on it. */
    private fun copy(from: File, to: File) {
        FileInputStream(from).use { input ->
            FileOutputStream(to).use { output ->
                input.copyTo(output, 1 shl 16)
                output.fd.sync()
            }
        }
    }

    companion object {
        /** How many copies stay: the last change, and the one before it. */
        const val KEPT = 2
        private const val SUFFIX = ".backup"
        private const val UNFINISHED = ".part"
        private const val MARGIN = 8_000_000L

        /**
         * Folders and downloads keep where they are, which is needed and no secret; every other source keeps a connection,
         * which is either a reference, sealed, or taken out. A kind of source not named here is taken for a connection.
         */
        internal const val WITHOUT_UNSEALED =
            "UPDATE source SET config = '' WHERE config <> '' AND type NOT IN ('local', 'android-folder', 'downloads') " +
                "AND config NOT LIKE 'keychain:v1:%' AND config NOT LIKE 'session:v1:%' AND config NOT LIKE 'sealed:v1:%'"
    }
}
