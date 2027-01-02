package dev.reflux.desktop

import dev.reflux.desktop.setup.SetupPrograms
import dev.reflux.ui.state.UpdateProblem
import java.io.IOException
import java.nio.file.FileVisitResult
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.nio.file.SimpleFileVisitor
import java.nio.file.attribute.BasicFileAttributes
import java.util.concurrent.TimeUnit
import java.util.zip.ZipInputStream

/**
 * Updates a Reflux that was unpacked from an archive, in its own folder (docs/release/UPDATES.md, "An archive"). Everything is got ready in
 * `.update` inside that folder while Reflux still runs: `next`, which is to take its place, and `helper`, the same again, which does it. The
 * helper is the new version, so one that does not start on this computer is found before anything is touched. Once Reflux has closed, the helper only gives
 * names: what is there goes to `old`, what is new takes its place, and a step that fails is taken back. Files that are not of the archive stay.
 */
internal class PortableUpdate(private val folder: Path, private val launcherName: String, private val record: (String) -> Unit = {}) {
    private val work = folder.resolve(WORK)
    private val next = work.resolve("next")
    private val old = work.resolve("old")
    private val helper = work.resolve("helper")

    /** Why this folder can't be updated from inside Reflux; null where it can. */
    fun problem(): String? = runCatching {
        Files.createDirectories(work)
        Files.delete(Files.createTempFile(work, "write", ".tmp"))
        // Names have to be given in the folder itself, not only beneath it.
        val probe = Files.createTempFile(folder, ".reflux", ".tmp")
        Files.delete(probe)
    }.exceptionOrNull()?.let { "Reflux can't write to its own folder ($folder), so it can't update itself there. Download the archive from the website and unpack it where you want it." }

    /** Unpacks [archive] and starts the helper, which waits for this process to end. */
    fun begin(archive: Path, report: Path, start: (ProcessBuilder) -> Unit = { it.start() }) {
        clear()
        try {
            unpack(archive, next)
            unpack(archive, helper)
        } catch (e: IOException) {
            clear()
            throw UpdateProblem("The update could not be unpacked beside Reflux: there may not be enough space. Nothing was changed.", cause = e)
        }
        val program = helper.resolve(launcherName)
        if (!Files.isRegularFile(program)) { clear(); throw UpdateProblem("The update is not a Reflux for this computer. Nothing was changed.") }
        start(quiet(program.toString(), ARGUMENT, "--folder=$folder", "--after=${ProcessHandle.current().pid()}", "--report=$report"))
    }

    /** What the helper does: waits, changes places, and opens the Reflux that is then there, whichever it is. */
    fun finish(after: Long?, report: Path, patienceMs: Long = PATIENCE_MS, start: (ProcessBuilder) -> Unit = { it.start() }): Boolean {
        after?.let { pid -> runCatching { ProcessHandle.of(pid).ifPresent { it.onExit().get(patienceMs, TimeUnit.MILLISECONDS) } } }
        val problem = runCatching { swap(patienceMs) }.exceptionOrNull()
        runCatching { Files.writeString(report, if (problem == null) "done=$folder\n" else "problem=${problem.message}\n") }
        runCatching { start(quiet(folder.resolve(launcherName).toString()).directory(folder.toFile())) }
        return problem == null
    }

    private fun swap(patienceMs: Long) {
        val until = System.nanoTime() + patienceMs * 1_000_000
        // The launcher last: until everything else is in place, the one that is there is still the old one.
        val names = Files.newDirectoryStream(next).use { all -> all.map { it.fileName.toString() } }.sortedBy { launcherName.startsWith(it) }
        val done = ArrayDeque<() -> Unit>()
        try {
            Files.createDirectories(old)
            for (name in names) {
                val here = folder.resolve(name)
                if (Files.exists(here, NOFOLLOW_LINKS)) { move(here, old.resolve(name), until); done.addFirst { move(old.resolve(name), here, System.nanoTime() + UNDO_MS * 1_000_000) } }
                move(next.resolve(name), here, until)
                done.addFirst { move(here, next.resolve(name), System.nanoTime() + UNDO_MS * 1_000_000) }
            }
        } catch (e: IOException) {
            val stuck = done.mapNotNull { runCatching(it).exceptionOrNull() }
            throw IOException(
                if (stuck.isEmpty()) "A file of Reflux was in use and could not be replaced. Nothing was changed. Close anything that uses it and try again."
                else "The update stopped halfway and could not be taken back. The Reflux that was there is in ${old}. Your library is not affected.", e,
            )
        }
    }

    /** On Windows a file that is still open, by Reflux on its way out or by a virus scanner, keeps its folder's name for a moment. */
    private fun move(from: Path, to: Path, until: Long) {
        while (true) {
            try {
                Files.move(from, to)
                return
            } catch (e: IOException) {
                if (System.nanoTime() > until) throw e
                Thread.sleep(200)
            }
        }
    }

    /** What an update left: gone once the new one runs. The helper may still be on its way out; the next start takes the rest. */
    fun clear() {
        // The Reflux that was there is not thrown away while the one in its place is not whole.
        if (Files.isDirectory(old) && !Files.exists(folder.resolve(launcherName))) return
        if (Files.exists(work)) runCatching { deleteTree(work) }.onFailure { record("What an update left in $WORK could not all be deleted yet: ${it.javaClass.simpleName}") }
    }

    private fun unpack(archive: Path, into: Path) {
        Files.createDirectories(into)
        if (archive.toString().endsWith(".zip")) unzip(archive, into) else {
            val ended = SetupPrograms.run("tar", "-xzf", archive.toString(), "-C", into.toString(), "--strip-components=1", "--no-same-owner", seconds = 600)
            if (ended?.first != 0) throw IOException("tar ended with ${ended?.first}")
        }
    }

    companion object {
        const val ARGUMENT = "--finish-update"
        const val WORK = ".update"
        private const val PATIENCE_MS = 60_000L
        private const val UNDO_MS = 10_000L

        /** The helper's whole life, from the command line [begin] gave it. */
        fun run(args: Array<String>): Int {
            fun value(name: String) = args.firstOrNull { it.startsWith("$name=") }?.substringAfter('=')
            val folder = value("--folder")?.let(Path::of) ?: return 2
            val report = value("--report")?.let(Path::of) ?: return 2
            return if (PortableUpdate(folder, launcherName()).finish(value("--after")?.toLongOrNull(), report)) 0 else 1
        }

        fun launcherName(os: String = System.getProperty("os.name").orEmpty()) = if (os.startsWith("Windows")) "Reflux.exe" else "bin/Reflux"

        /** A program that stays when Reflux has ended, without what the packaged launcher and its folder put in the environment. */
        fun quiet(vararg command: String): ProcessBuilder = SetupPrograms.builder(*command).also {
            it.environment().remove("LD_LIBRARY_PATH")
            it.redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD)
        }

        /** The archive has one folder, named for the version; what is in it goes [into] the folder given. */
        internal fun unzip(archive: Path, into: Path) {
            ZipInputStream(Files.newInputStream(archive).buffered(1 shl 20)).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    val name = entry.name.substringAfter('/', "")
                    if (name.isEmpty() || entry.isDirectory) continue
                    val target = into.resolve(name).normalize()
                    if (!target.startsWith(into)) throw IOException("a file outside the archive's folder")
                    Files.createDirectories(target.parent)
                    Files.copy(zip, target)
                }
            }
        }

        fun deleteTree(folder: Path) {
            Files.walkFileTree(folder, object : SimpleFileVisitor<Path>() {
                override fun visitFile(file: Path, attributes: BasicFileAttributes): FileVisitResult { Files.delete(file); return FileVisitResult.CONTINUE }
                override fun postVisitDirectory(directory: Path, e: IOException?): FileVisitResult { e?.let { throw it }; Files.delete(directory); return FileVisitResult.CONTINUE }
            })
        }
    }
}
