package dev.reflux.library

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

/**
 * Takes out of the library's files what was deleted from the library but is still in them. SQLite leaves the bytes of a changed
 * or deleted row in the file until something else needs the room, so a token an earlier version wrote as it is could still be
 * read there after it was moved to secure storage (B-302). The drivers overwrite what they delete from now on
 * (`secure_delete`); this is for what was left before that.
 *
 * The library is rewritten in place, which SQLite does in one transaction: a full disk or a process that ends in the middle
 * leaves it as it was. A checked copy lies beside it meanwhile all the same. It goes when the library was found whole
 * afterwards, or at the next start ([recover]), which puts it back where the library is damaged. The copy is rewritten itself,
 * so it holds nothing the library does not.
 */
class LibraryTraces(
    private val library: File,
    private val files: LibraryFiles,
    private val report: (String) -> Unit = {},
    private val now: () -> Long = System::currentTimeMillis,
    /** How much room there is where the library is. */
    private val free: () -> Long = { library.absoluteFile.parentFile.usableSpace },
) {
    enum class Outcome {
        /** Nothing of what was deleted is left in the library, its journals or its copies. */
        ERASED,

        /** Too little room; nothing was begun. */
        NO_ROOM,

        /** It did not work this time; the library is as it was. */
        FAILED,
    }

    private val directory: File get() = library.absoluteFile.parentFile
    private val copy = File(library.absoluteFile.parentFile, "${library.name}.cleaning")

    /**
     * Run before the library is opened: ends what an interrupted [erase] left. The library is nearly always whole, and the copy
     * goes. Where SQLite says it is damaged, or it is not there, the copy takes its place, and the damaged one is kept beside it.
     */
    fun recover() {
        unfinished().forEach(File::delete)
        if (!copy.isFile) return
        val damaged = !library.isFile || try {
            files.damaged(library)
        } catch (e: Exception) {
            report("The library could not be checked after its clean-up was interrupted (${e::class.simpleName}); the copy is kept")
            return
        }
        if (!damaged) {
            copy.delete()
            return
        }
        val aside = "${library.path}.damaged-${now()}"
        // The journals first: were this interrupted, a journal beside another library than its own would be written into it.
        for (suffix in JOURNALS + "") {
            val file = File(library.path + suffix)
            if (file.exists() && !file.renameTo(File(aside + suffix))) {
                report("The library was damaged when its clean-up was interrupted, and could not be set aside; the copy is kept")
                return
            }
        }
        report(if (copy.renameTo(library)) "The library was damaged when its clean-up was interrupted; the copy made just before took its place" else "The copy of the library could not take its place")
    }

    /** Rewrites the library, and the copies [LibraryBackup] keeps. Never throws. */
    fun erase(): Outcome {
        if (!library.isFile || library.length() == 0L) return Outcome.ERASED
        val needed = (library.length() + File(library.path + "-wal").length()) * 3 + MARGIN
        if (free() < needed) {
            report("The library was not cleaned of deleted data: that needs ${needed / 1_000_000} MB of free space")
            return Outcome.NO_ROOM
        }
        return try {
            unfinished().forEach(File::delete)
            val rewritten = rewritten { part -> files.settled(library) { copyFile(library, part) } } ?: throw IOException("the library could not be copied whole")
            copy.delete()
            if (!rewritten.renameTo(copy)) throw IOException("the copy could not be named")
            files.compact(library)
            val whole = !files.damaged(library)
            if (whole) copy.delete() else report("The library is damaged after its clean-up; the copy made before it takes its place at the next start")
            if (whole && cleanBackups()) Outcome.ERASED else Outcome.FAILED
        } catch (e: Exception) {
            // Only the kind of error: its words can name a path.
            report("The library was not cleaned of deleted data (${e::class.simpleName}); it is as it was")
            unfinished().forEach(File::delete)
            if (copy.isFile && runCatching { !files.damaged(library) }.getOrDefault(false)) copy.delete()
            Outcome.FAILED
        }
    }

    /**
     * After a connection kept in the open left the library while it is in use: what the driver overwrote reaches the file, and
     * the journal, which can hold the page as it was, is emptied.
     */
    fun settle() {
        try {
            files.settled(library) {}
        } catch (e: Exception) {
            report("The library's journal was not emptied (${e::class.simpleName}); it is when Reflux closes")
        }
    }

    /** Each copy is replaced by itself rewritten. A damaged one, which can be neither read nor used, is left. */
    private fun cleanBackups(): Boolean = LibraryBackup(library, files).kept().map { kept ->
        try {
            val clean = rewritten(LibraryBackup.WITHOUT_UNSEALED) { part -> copyFile(kept.file, part) }
            if (clean == null) report("A copy of the library from before an update is damaged, and was left as it is")
            else java.nio.file.Files.move(clean.toPath(), kept.file.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE)
            true
        } catch (e: Exception) {
            report("A copy of the library from before an update was not cleaned of deleted data (${e::class.simpleName})")
            unfinished().forEach(File::delete)
            false
        }
    }.all { it }

    /** What [write] writes, with [change] made, rewritten by SQLite and checked; null where it is damaged. */
    private fun rewritten(change: String? = null, write: (File) -> Unit): File? {
        val part = File(directory, "$prefix${now()}$UNFINISHED")
        write(part)
        val damaged = files.damaged(part)
        if (!damaged) {
            change?.let { files.rewrite(part, it) }
            files.compact(part)
        }
        val whole = !damaged && !files.damaged(part)
        JOURNALS.forEach { File(part.path + it).delete() }
        return if (whole) part else null.also { part.delete() }
    }

    private val prefix get() = "${library.name}.cleaning-"

    private fun unfinished(): List<File> = directory.listFiles { file -> file.name.startsWith(prefix) && UNFINISHED in file.name }.orEmpty().toList()

    private fun copyFile(from: File, to: File) = FileInputStream(from).use { input ->
        FileOutputStream(to).use { output ->
            input.copyTo(output, 1 shl 16)
            output.fd.sync()
        }
    }

    private companion object {
        val JOURNALS = listOf("-wal", "-shm", "-journal")
        const val UNFINISHED = ".part"
        const val MARGIN = 8_000_000L
    }
}

/**
 * Runs [LibraryTraces.erase] once for this library, and again after a start that [moved] a connection out of it. Run at start,
 * after [SourceConnections.sealStored] and before anything works with the library. One that did not finish is tried again at the
 * next start, [ATTEMPTS] times: a device on which it ends Reflux still starts. Having too little room does not count.
 */
fun Library.eraseTraces(traces: LibraryTraces, moved: Boolean, report: (String) -> Unit = {}) {
    if (moved) eraseTracesAgain()
    if (setting(ERASED) != null) return
    val tried = setting(TRIED)?.toIntOrNull() ?: 0
    if (tried >= ATTEMPTS) return
    // Counted before it begins, so that one which never returns is counted too.
    setSetting(TRIED, (tried + 1).toString())
    when (traces.erase()) {
        LibraryTraces.Outcome.ERASED -> { setSetting(ERASED, "1"); setSetting(TRIED, null) }
        LibraryTraces.Outcome.NO_ROOM -> setSetting(TRIED, tried.toString())
        LibraryTraces.Outcome.FAILED -> if (tried + 1 >= ATTEMPTS) report("The library could not be cleaned of deleted data in $ATTEMPTS starts; it is not tried again")
    }
}

/** After a connection left the library while it is in use: the next start takes what was left of it out of the file. */
fun Library.eraseTracesAgain() {
    setSetting(ERASED, null)
    setSetting(TRIED, null)
}

private const val ERASED = "traces.erased"
private const val TRIED = "traces.tried"
private const val ATTEMPTS = 3
