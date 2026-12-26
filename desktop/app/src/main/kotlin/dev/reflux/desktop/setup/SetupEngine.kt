package dev.reflux.desktop.setup

import dev.reflux.desktop.LINUX_WINDOW_CLASS
import dev.reflux.desktop.LinuxDesktopEntry
import java.io.IOException
import java.io.StringReader
import java.nio.channels.FileChannel
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.FileVisitResult
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.nio.file.SimpleFileVisitor
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.nio.file.attribute.BasicFileAttributes
import java.nio.file.attribute.PosixFilePermission
import java.security.MessageDigest
import java.util.Properties
import java.util.UUID

/** Why Setup did not do it, in a sentence for the person. Whatever was installed before is there and as it was. */
internal class SetupProblem(message: String, cause: Throwable? = null) : Exception(message, cause)

/** The person stopped it; whatever was installed before is there and as it was. */
internal class SetupCancelled : Exception("Cancelled")

/** Where things are for the person Setup runs as. Everything it writes is in [state], in the folder chosen, or an entry named here. */
internal class SetupPlaces(val home: Path, val dataHome: Path, val library: Path, val desktop: Path?) {
    val state: Path = dataHome.resolve("reflux-setup")
    val record: Path = state.resolve("installed")
    val journal: Path = state.resolve("unfinished")
    val lock: Path = state.resolve("lock")
    val entry: Path = dataHome.resolve("applications/$LINUX_WINDOW_CLASS.desktop")
    val usualFolder: Path = home.resolve(".local/opt/reflux")
}

/** What the person chose besides the folder. */
internal data class SetupChoices(val inMenu: Boolean = true, val onDesktop: Boolean = false)

/** The Reflux that Setup installed: read from its own record, and only where the folder still holds it. */
internal data class SetupInstalled(val folder: Path, val version: String, val choices: SetupChoices)

/** What an earlier Setup that stopped left, once it has been put right. */
internal enum class SetupRecovery { NOTHING, PUT_BACK, FINISHED, REMOVED }

/** The points between which Setup can be stopped. Each is written down before it begins ([SetupPlaces.journal]). */
internal enum class SetupStage { COPYING, SWAPPING, FINISHING, REMOVING }

/**
 * Reflux Setup's work on the computer, for one person and without a password (docs/release/LINUX-SETUP.md, "Installing for this
 * user"). It knows nothing of windows.
 *
 * A new Reflux is copied beside the old one, on the same drive, compared with what it came from and started once. Then the old
 * folder is renamed aside and the new one takes its name. A rename either happens or does not, and what is being done is written
 * down first, so a Setup that is stopped anywhere, by a person or by the power, is put right by the next: back before the new one
 * has its name, forward after. It deletes only files it listed when it put them there. The library is never read, moved or deleted.
 *
 * @param isOpen whether a program is running from a folder.
 * @param starts why the Reflux in a folder does not start, or null where it does.
 * @param reached called as each step is reached; a test stops Setup there.
 */
internal class SetupEngine(
    private val places: SetupPlaces,
    private val isOpen: (Path) -> Boolean = RunningPrograms::anyIn,
    private val starts: (Path) -> String? = SetupTrial::problem,
    private val unschedule: () -> Unit = {},
    private val freeBytes: (Path) -> Long = { Files.getFileStore(it).usableSpace },
    private val reached: (String) -> Unit = {},
) {
    /** One Setup at a time. The system lets go of the lock when the process ends, however it ends. */
    fun <T> alone(work: () -> T): T {
        Files.createDirectories(places.state)
        FileChannel.open(places.lock, StandardOpenOption.CREATE, StandardOpenOption.WRITE).use { channel ->
            val held = runCatching { channel.tryLock() }.getOrNull() ?: throw SetupProblem("Reflux Setup is already open.")
            return held.use { work() }
        }
    }

    fun installed(): SetupInstalled? {
        val said = read(places.record) ?: return null
        val folder = said.path("folder") ?: return null
        // Any of the three says that it is there, so that one that lost a file can still be repaired.
        if (listOf(MANIFEST, "lib/$SETUP_MARK", "bin/Reflux").none { Files.isRegularFile(folder.resolve(it)) }) return null
        return SetupInstalled(
            folder, said.getProperty("version").orEmpty(),
            SetupChoices(said.getProperty("menu") == "true", said.getProperty("desktop") == "true"),
        )
    }

    /** Why Reflux is not installed into [wanted], in a sentence; null where it can be. Reads, and writes nothing. */
    fun folderProblem(wanted: Path): String? {
        if (!wanted.isAbsolute) return "Give the whole path of the folder, from /."
        val folder = real(wanted)
        val library = real(places.library)
        val old = installed()?.folder?.let(::real)
        val text = folder.toString()
        return when {
            folder.parent == null || folder == real(places.home) -> "Choose a folder of its own for Reflux."
            folder.startsWith(library) || library.startsWith(folder) -> "Reflux keeps your library there, so it can't be installed there. Choose another folder."
            real(places.state).let { folder.startsWith(it) || it.startsWith(folder) } -> "Setup keeps its own notes there. Choose another folder."
            old != null && folder != old -> "Reflux is already installed in $old. Uninstall it first to move it; your library stays."
            // A menu entry cannot start a program whose path has these in it.
            '%' in text || '\n' in text || '\r' in text -> "A menu can't start Reflux from a folder with % or a line break in its name."
            Files.isRegularFile(folder) -> "That is a file. Choose a folder."
            Files.isDirectory(folder) && folder != old && !Files.isRegularFile(folder.resolve(MANIFEST)) && !empty(folder) ->
                "That folder has other files in it. Choose an empty folder, or a new one."
            !Files.isWritable(nearest(folder.parent)) -> "You can't write to ${nearest(folder.parent)}. Choose another folder."
            else -> null
        }
    }

    /**
     * Installs the Reflux in [payload] (an application image) into [wanted], or updates the one there. [progress] is told how much
     * of the whole is done, from 0 to 1. Until the new one has its name, [cancelled] stops it and nothing has changed.
     */
    fun install(
        payload: Path, version: String, wanted: Path, choices: SetupChoices,
        cancelled: () -> Boolean = { false }, progress: (SetupStage, Float) -> Unit = { _, _ -> },
    ): SetupInstalled {
        recover()
        folderProblem(wanted)?.let { throw SetupProblem(it) }
        val folder = real(wanted)
        if (folder.startsWith(real(payload)) || real(payload).startsWith(folder)) throw SetupProblem("This is the Reflux that is installed there.")
        if (Files.exists(folder) && isOpen(folder)) throw SetupProblem("Reflux is open. Close it, then try again. Nothing was changed.")
        val files = filesOf(payload)
        val bytes = files.sumOf { Files.size(it) }
        val parent = folder.parent
        val free = freeBytes(nearest(parent))
        if (free < bytes + SPARE) throw SetupProblem("Reflux needs ${megabytes(bytes + SPARE)} MB there, and ${megabytes(free)} MB is free. Nothing was changed.")

        val token = UUID.randomUUID().toString().take(8)
        val job = Job(SetupStage.COPYING, folder, parent.resolve("$NEW$token"), parent.resolve("$OLD$token"), version, choices)
        try {
            Files.createDirectories(parent)
            write(job)
            progress(SetupStage.COPYING, 0f)
            copy(payload, files, bytes, job.fresh, version, cancelled) { progress(SetupStage.COPYING, it) }
            reached("copied")
            starts(job.fresh)?.let { throw SetupProblem("The new Reflux does not start from that folder: $it Nothing was changed.") }
            if (cancelled()) throw SetupCancelled()
            if (Files.exists(folder) && isOpen(folder)) throw SetupProblem("Reflux was opened meanwhile. Close it, then try again. Nothing was changed.")
            progress(SetupStage.SWAPPING, 1f)
            write(job.copy(stage = SetupStage.SWAPPING))
            reached("about to swap")
            if (Files.isDirectory(folder)) { if (empty(folder)) Files.delete(folder) else rename(folder, job.aside) }
            reached("old one aside")
            rename(job.fresh, folder)
            reached("new one in place")
        } catch (e: StoppedDead) {
            throw e
        } catch (e: Exception) {
            runCatching { recover() }.onFailure(e::addSuppressed)
            throw when (e) {
                is SetupProblem, is SetupCancelled -> e
                else -> SetupProblem("Reflux could not be written there: ${e.message ?: e.javaClass.simpleName}. Nothing was changed.", e)
            }
        }
        progress(SetupStage.FINISHING, 1f)
        finish(job.copy(stage = SetupStage.FINISHING))
        return SetupInstalled(folder, version, choices)
    }

    /**
     * Compares the installed Reflux with the one in [payload], which has to be the same version, and puts it right where a file is missing
     * or changed: by the same way as an update, so it can be stopped as safely. Its entries are written again. Returns how many files were wrong.
     */
    fun repair(payload: Path, version: String, cancelled: () -> Boolean = { false }, progress: (SetupStage, Float) -> Unit = { _, _ -> }): Int {
        recover()
        val there = installed() ?: throw SetupProblem("Reflux Setup has not installed Reflux here.")
        if (there.version != version) throw SetupProblem("Reflux ${there.version} is installed, and this is $version. Nothing was changed.")
        if (real(payload) == real(there.folder)) throw SetupProblem("This is the Reflux that is installed there. Repairing needs Reflux Setup itself.")
        val wrong = damaged(payload, there.folder)
        if (wrong.isEmpty()) entries(there.folder, there.choices) else install(payload, version, there.folder, there.choices, cancelled, progress)
        return wrong.size
    }

    private fun damaged(payload: Path, folder: Path): List<String> {
        val own = listOf(MANIFEST, "lib/$SETUP_MARK").filter { !Files.isRegularFile(folder.resolve(it)) }
        return own + filesOf(payload).filter { file ->
            val mine = folder.resolve(name(payload, file))
            !Files.isRegularFile(mine) || Files.isExecutable(file) != Files.isExecutable(mine) || runCatching { sum(mine) != sum(file) }.getOrDefault(true)
        }.map { name(payload, it) }
    }

    /** Whether a program is running from [folder]. */
    fun opened(folder: Path): Boolean = Files.exists(folder) && isOpen(folder)

    /** Takes this person's scheduled check away, which would start a Reflux that is gone. */
    fun forgetSchedule() = unschedule()

    /** Puts right what a Setup that was stopped left behind. Asked before anything else is done. */
    fun recover(): SetupRecovery {
        val job = read(places.journal)?.let(::job) ?: run { Files.deleteIfExists(places.journal); return SetupRecovery.NOTHING }
        return when (job.stage) {
            SetupStage.COPYING -> { deleteTree(job.fresh); drop(); SetupRecovery.PUT_BACK }
            SetupStage.SWAPPING, SetupStage.FINISHING -> when {
                // The new one has its name: everything after that can be done again.
                !Files.exists(job.fresh) && Files.isRegularFile(job.folder.resolve(MANIFEST)) -> { finish(job); SetupRecovery.FINISHED }
                else -> {
                    if (!Files.exists(job.folder) && Files.exists(job.aside)) rename(job.aside, job.folder)
                    deleteTree(job.fresh)
                    drop()
                    SetupRecovery.PUT_BACK
                }
            }
            SetupStage.REMOVING -> { remove(job); SetupRecovery.REMOVED }
        }
    }

    /** Removes the Reflux that Setup installed: the files it listed, its entries and its background check. The library stays. */
    fun uninstall() {
        recover()
        val there = installed() ?: throw SetupProblem("Reflux Setup has not installed Reflux here.")
        if (isOpen(there.folder)) throw SetupProblem("Reflux is open. Close it, then try again. Nothing was changed.")
        if (listed(there.folder).isEmpty()) throw SetupProblem("The list of Reflux's files in ${there.folder} is gone, so Setup can't tell them from yours. Repair Reflux first, then uninstall it. Nothing was changed.")
        val job = Job(SetupStage.REMOVING, there.folder, there.folder, there.folder, there.version, there.choices)
        write(job)
        remove(job)
    }

    /** What could not be done and does not stop Reflux from working, in sentences. */
    val notes = mutableListOf<String>()

    private fun finish(job: Job) {
        write(job.copy(stage = SetupStage.FINISHING))
        reached("finishing")
        val spent = Files.isDirectory(job.aside) && carryOver(job.aside, job.folder, job.version)
        reached("carried over")
        entries(job.folder, job.choices)
        reached("entries written")
        store(places.record, properties("folder" to job.folder, "version" to job.version, "menu" to job.choices.inMenu, "desktop" to job.choices.onDesktop))
        reached("recorded")
        if (spent) runCatching { deleteTree(job.aside) }.onFailure { notes += "Some files of the previous Reflux are left in ${job.aside}." }
        reached("old one deleted")
        drop()
    }

    private fun remove(job: Job) {
        unschedule()
        reached("unscheduled")
        for (entry in listOfNotNull(places.entry, shortcut())) if (ours(entry, job.folder)) Files.deleteIfExists(entry)
        reached("entries removed")
        val names = listed(job.folder)
        for (name in names) deleteListed(job.folder, name)
        reached("files removed")
        Files.deleteIfExists(job.folder.resolve(MANIFEST))
        if (Files.isDirectory(job.folder)) { if (empty(job.folder)) Files.delete(job.folder) else notes += "Files that are not Reflux's are left in ${job.folder}." }
        Files.deleteIfExists(places.record)
        drop()
    }

    /** Files in the old folder that no Setup put there are somebody's: they move to the new one. False where that cannot be told, and the old folder stays. */
    private fun carryOver(old: Path, new: Path, version: String): Boolean {
        // Without its list, one of the same version had the same files.
        val same = read(places.record)?.getProperty("version") == version
        val known = listed(old).ifEmpty { if (same) listed(new) else emptyList() }.toSet() + MANIFEST
        if (known.size == 1) { notes += "The list of the previous Reflux's files can't be read, so nothing of it was deleted. It is in $old."; return false }
        for (file in filesOf(old)) {
            val name = name(old, file)
            if (name in known) continue
            var target = new.resolve(name)
            if (Files.exists(target, NOFOLLOW_LINKS)) target = target.resolveSibling("${target.fileName}.kept-${UUID.randomUUID().toString().take(4)}")
            Files.createDirectories(target.parent)
            Files.move(file, target)
        }
        return true
    }

    private fun entries(folder: Path, choices: SetupChoices) {
        val text = LinuxDesktopEntry.setupEntry(folder)
        keepEntry(places.entry, folder, text.takeIf { choices.inMenu }, "the applications menu")
        shortcut()?.let { shortcut ->
            keepEntry(shortcut, folder, text.takeIf { choices.onDesktop }, "the desktop")
            if (choices.onDesktop && ours(shortcut, folder)) DesktopShortcut.allow(shortcut)
        }
    }

    /** Writes, renews or takes away one entry. One that Reflux did not write is somebody's, and is left. */
    private fun keepEntry(at: Path, folder: Path, text: String?, where: String) {
        val there = runCatching { Files.readString(at) }.getOrNull()
        if (there == null && Files.exists(at, NOFOLLOW_LINKS) || there != null && LinuxDesktopEntry.MANAGED !in there) {
            if (text != null) notes += "$at is not Reflux's own, so it was left as it is."
            return
        }
        try {
            if (text != null) store(at, text) else if (there != null && ours(at, folder)) Files.deleteIfExists(at)
        } catch (e: IOException) {
            notes += "Reflux is installed, but could not be added to $where: ${e.message}"
        }
    }

    private fun ours(entry: Path, folder: Path): Boolean {
        val text = runCatching { Files.readString(entry) }.getOrNull() ?: return false
        return LinuxDesktopEntry.MANAGED in text && LinuxDesktopEntry.starts(text, folder)
    }

    private fun shortcut(): Path? = places.desktop?.resolve("$LINUX_WINDOW_CLASS.desktop")

    private fun copy(payload: Path, files: List<Path>, bytes: Long, fresh: Path, version: String, cancelled: () -> Boolean, progress: (Float) -> Unit) {
        Files.createDirectory(fresh)
        val list = StringBuilder()
        var done = 0L
        for ((index, file) in files.withIndex()) {
            val target = fresh.resolve(name(payload, file))
            Files.createDirectories(target.parent)
            val sum = if (Files.isSymbolicLink(file)) copyLink(payload, file, target) else copyFile(file, target, cancelled) { done += it; progress((done.toFloat() / bytes).coerceAtMost(1f)) }
            list.append(sum).append("  ").append(name(payload, file)).append('\n')
            if (index == files.size / 2) reached("half copied")
        }
        val mark = fresh.resolve("lib/$SETUP_MARK")
        Files.createDirectories(mark.parent)
        Files.writeString(mark, "version=$version\n")
        list.append(sum(mark)).append("  lib/$SETUP_MARK\n")
        store(fresh.resolve(MANIFEST), list.toString())
    }

    /** A link inside the image stays one; one that leads out of it is not Reflux's to follow. */
    private fun copyLink(payload: Path, link: Path, target: Path): String {
        val to = Files.readSymbolicLink(link)
        if (to.isAbsolute || !link.resolveSibling(to).normalize().startsWith(payload)) throw IOException("${name(payload, link)} leads out of Reflux's folder")
        Files.createSymbolicLink(target, to)
        return sum(link)
    }

    private fun copyFile(file: Path, target: Path, cancelled: () -> Boolean, copied: (Int) -> Unit): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(256 * 1024)
        Files.newInputStream(file).use { input ->
            FileChannel.open(target, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE).use { out ->
                while (true) {
                    if (cancelled()) throw SetupCancelled()
                    val n = input.read(buffer)
                    if (n < 0) break
                    digest.update(buffer, 0, n)
                    val chunk = java.nio.ByteBuffer.wrap(buffer, 0, n)
                    while (chunk.hasRemaining()) out.write(chunk)
                    copied(n)
                }
                // On the drive before the old one is let go of.
                out.force(true)
            }
        }
        if (POSIX) {
            val mine = Files.getPosixFilePermissions(file)
            Files.setPosixFilePermissions(target, if (PosixFilePermission.OWNER_EXECUTE in mine) PROGRAM else PLAIN)
        }
        val sum = hex(digest)
        if (sum(target) != sum) throw IOException("${target.fileName} is not what was written: the drive may be failing")
        return sum
    }

    private fun deleteListed(folder: Path, name: String) {
        val file = folder.resolve(name)
        Files.deleteIfExists(file)
        var up = file.parent
        while (up != folder && up.startsWith(folder) && (!Files.exists(up) || empty(up))) { Files.deleteIfExists(up); up = up.parent }
    }

    /** Only a folder of Setup's own naming, and never through a link. */
    private fun deleteTree(folder: Path) {
        if (!Files.exists(folder, NOFOLLOW_LINKS)) return
        check(folder.fileName.toString().let { it.startsWith(NEW) || it.startsWith(OLD) }) { "$folder is not Setup's" }
        Files.walkFileTree(folder, object : SimpleFileVisitor<Path>() {
            override fun visitFile(file: Path, attributes: BasicFileAttributes): FileVisitResult { Files.delete(file); return FileVisitResult.CONTINUE }
            override fun postVisitDirectory(directory: Path, e: IOException?): FileVisitResult { e?.let { throw it }; Files.delete(directory); return FileVisitResult.CONTINUE }
        })
    }

    private fun rename(from: Path, to: Path) {
        try {
            Files.move(from, to, StandardCopyOption.ATOMIC_MOVE)
        } catch (e: AtomicMoveNotSupportedException) {
            throw IOException("$from and $to are not on one drive", e)
        }
    }

    private data class Job(val stage: SetupStage, val folder: Path, val fresh: Path, val aside: Path, val version: String, val choices: SetupChoices)

    private fun write(job: Job) = store(
        places.journal,
        properties("stage" to job.stage, "folder" to job.folder, "new" to job.fresh, "old" to job.aside, "version" to job.version, "menu" to job.choices.inMenu, "desktop" to job.choices.onDesktop),
    )

    /** What was being done, or null where the note does not read as one of Setup's own: nothing is deleted on its word then. */
    private fun job(said: Properties): Job? {
        val stage = SetupStage.entries.find { it.name == said.getProperty("stage") } ?: return null
        val folder = said.path("folder") ?: return null
        val fresh = said.path("new") ?: return null
        val aside = said.path("old") ?: return null
        if (stage != SetupStage.REMOVING) {
            if (fresh.parent != folder.parent || aside.parent != folder.parent) return null
            if (!fresh.fileName.toString().startsWith(NEW) || !aside.fileName.toString().startsWith(OLD)) return null
        }
        return Job(stage, folder, fresh, aside, said.getProperty("version").orEmpty(), SetupChoices(said.getProperty("menu") == "true", said.getProperty("desktop") == "true"))
    }

    private fun drop() { Files.deleteIfExists(places.journal) }

    /** Thrown by a test to stop Setup as the power would: nothing is put right on the way out. */
    internal class StoppedDead : RuntimeException()

    companion object {
        const val MANIFEST = "install-manifest.txt"

        /** In an installed image's `lib`: Setup installed it (read by [LinuxDesktopEntry] and DesktopUpdates). */
        const val SETUP_MARK = "installed-by-setup"
        private const val NEW = ".reflux-new-"
        private const val OLD = ".reflux-old-"
        private const val SPARE = 32L * 1024 * 1024
        private val POSIX = "posix" in java.nio.file.FileSystems.getDefault().supportedFileAttributeViews()
        private val PLAIN = java.nio.file.attribute.PosixFilePermissions.fromString("rw-r--r--")
        private val PROGRAM = java.nio.file.attribute.PosixFilePermissions.fromString("rwxr-xr-x")

        fun megabytes(bytes: Long): Long = (bytes + 1_048_575) / 1_048_576

        /** Every file and link beneath, in a fixed order; a link to a folder is a link. */
        fun filesOf(folder: Path): List<Path> = Files.walk(folder).use { all -> all.filter { !Files.isDirectory(it, NOFOLLOW_LINKS) }.sorted().toList() }

        /** The names a manifest lists, if each is a file's place inside the folder and nothing else. */
        fun listed(folder: Path): List<String> {
            val text = runCatching { Files.readAllLines(folder.resolve(MANIFEST)) }.getOrNull() ?: return emptyList()
            return text.mapNotNull { line -> line.substringAfter("  ", "").takeIf { it.isNotEmpty() && !it.startsWith("/") && '\\' !in it && ':' !in it && it.split('/').none { part -> part == ".." || part == "." || part.isEmpty() } } }
        }

        private fun name(folder: Path, file: Path): String = folder.relativize(file).joinToString("/")

        private fun empty(folder: Path): Boolean = Files.newDirectoryStream(folder).use { !it.iterator().hasNext() }

        /** The nearest folder that is there. */
        fun nearest(path: Path): Path = generateSequence(path.toAbsolutePath()) { it.parent }.first { Files.isDirectory(it) }

        /** The path with every link in the part that exists followed, so that two names of one folder are one. */
        fun real(path: Path): Path {
            val whole = path.toAbsolutePath().normalize()
            val there = generateSequence(whole) { it.parent }.first { Files.exists(it) }
            return there.toRealPath().resolve(there.relativize(whole)).normalize()
        }

        private fun sum(file: Path): String {
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(256 * 1024)
            Files.newInputStream(file).use { input ->
                while (true) {
                    val n = input.read(buffer)
                    if (n < 0) break
                    digest.update(buffer, 0, n)
                }
            }
            return hex(digest)
        }

        private fun hex(digest: MessageDigest): String = java.util.HexFormat.of().formatHex(digest.digest())

        private fun properties(vararg pairs: Pair<String, Any>): String {
            val out = java.io.StringWriter()
            Properties().apply { pairs.forEach { (key, value) -> setProperty(key, value.toString()) } }.store(out, null)
            return out.toString().lines().filterNot { it.startsWith("#") }.joinToString("\n")
        }

        private fun read(file: Path): Properties? = runCatching { Properties().apply { load(StringReader(Files.readString(file))) } }.getOrNull()

        private fun Properties.path(key: String): Path? = getProperty(key)?.let { runCatching { Path.of(it) }.getOrNull() }?.takeIf { it.isAbsolute && it.parent != null }

        /** Written whole beside its place and renamed into it, so that a reader finds the old text or the new one. */
        fun store(at: Path, text: String) {
            Files.createDirectories(at.parent)
            val half = at.resolveSibling(".${at.fileName}.part")
            FileChannel.open(half, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING).use { channel ->
                val bytes = java.nio.ByteBuffer.wrap(text.toByteArray())
                while (bytes.hasRemaining()) channel.write(bytes)
                channel.force(true)
            }
            Files.move(half, at, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        }
    }
}
