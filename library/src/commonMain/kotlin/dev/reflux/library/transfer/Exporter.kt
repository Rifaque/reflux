package dev.reflux.library.transfer

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

// Copies of the viewer's downloads, written to a folder they chose (DOWN-10; docs/product/OFFLINE.md, "Taking a copy elsewhere"). What
// is kept for Reflux is only ever read: nothing here moves, renames or removes it.

/** A finished copy to export: [path] is where the store keeps it, [name] what the file is called where it goes. */
data class ExportItem(val id: String, val title: String, val path: String, val name: String, val bytes: Long?)

/** Why one file did not arrive. The others go on. */
enum class ExportFailure { SOURCE_MISSING, COULD_NOT_READ, NO_ROOM, FILE_TOO_LARGE, DESTINATION_GONE, COULD_NOT_WRITE }

/** What a source or a destination throws; anything else is taken for the side it came from. */
class ExportException(val why: ExportFailure, cause: Throwable? = null) : Exception(why.name, cause)

sealed interface ExportState {
    data object Waiting : ExportState
    data class Copying(val bytes: Long) : ExportState

    /** Whole and under its own name; [name] says which, since a taken one gets a number. */
    data class Done(val name: String) : ExportState
    data class Failed(val why: ExportFailure) : ExportState

    /** Not copied because the viewer stopped, or took the copy away meanwhile. */
    data object Skipped : ExportState
}

data class ExportLine(val item: ExportItem, val state: ExportState)

/** One press of Export: every file with what came of it. Stays until it is dismissed or the next one starts. */
data class ExportBatch(val destination: String, val lines: List<ExportLine>, val running: Boolean) {
    val done: Int get() = lines.count { it.state is ExportState.Done }
    val failed: Int get() = lines.count { it.state is ExportState.Failed }
    val skipped: Int get() = lines.count { it.state == ExportState.Skipped }
    val again: List<ExportItem> get() = lines.filter { it.state is ExportState.Failed || it.state == ExportState.Skipped }.map { it.item }

    /** Bytes there are to copy in all, and those that have been: a file that will not be copied is out of both. */
    val totalBytes: Long get() = lines.filter { it.state !is ExportState.Failed && it.state != ExportState.Skipped }.sumOf { it.item.bytes ?: 0L }
    val copiedBytes: Long get() = lines.sumOf { line -> when (val state = line.state) { is ExportState.Done -> line.item.bytes ?: 0L; is ExportState.Copying -> state.bytes; else -> 0L } }
    val fraction: Float? get() = totalBytes.takeIf { it > 0 }?.let { (copiedBytes.toDouble() / it).toFloat().coerceIn(0f, 1f) }
}

interface ExportReader {
    /** Up to a buffer of bytes; -1 at the end. */
    fun read(buffer: ByteArray): Int
    fun close()
}

/** Where copies are read from: never written to. */
interface ExportSource {
    fun length(item: ExportItem): Long?
    fun open(item: ExportItem): ExportReader
}

interface ExportWriter {
    fun write(buffer: ByteArray, count: Int)

    /** Everything is written: the file is put under [name] and is whole. Returns the name it has, which a system may change. */
    fun finish(name: String): String

    /** What was written is removed. Never throws; does nothing after [finish]. */
    fun discard()
}

/** The folder the viewer chose. */
interface ExportDestination {
    /** What it is called, for the page. */
    val label: String

    /** The names already in it. */
    fun names(): Set<String>

    /** Room in it, or null where the system does not say. */
    fun freeBytes(): Long?

    /** The largest file it can hold (a FAT32 stick: 4 GB less one byte), or null. */
    fun largestFile(): Long? = null

    /** A file under a name of its own that says it is not finished, for [item]. */
    fun create(item: ExportItem): ExportWriter
}

/** What is known before the first byte is written. */
data class ExportCheck(val count: Int, val bytes: Long, val freeBytes: Long?, val tooLarge: List<ExportItem>, val missing: List<ExportItem>) {
    val roomShort: Long? get() = freeBytes?.let { bytes - it }?.takeIf { it > 0 }
}

/**
 * Writes copies to a folder one after another, through one buffer, so that a large file takes no more memory than a small one. It
 * belongs to the application and not to a page, so it goes on while the viewer is elsewhere. A file is written beside its final name
 * and gets it only once it is whole: stopping, a failure or a full disk leaves nothing that looks like a film.
 */
class Exporter(private val source: ExportSource, private val scope: CoroutineScope, private val io: CoroutineDispatcher, private val bufferBytes: Int = 1024 * 1024) {
    private val batch = MutableStateFlow<ExportBatch?>(null)
    val state: StateFlow<ExportBatch?> = batch.asStateFlow()

    private var job: Job? = null
    private var destination: ExportDestination? = null

    /** Copies the viewer took away while they waited or were being copied ([letGo]). */
    private val gone = MutableStateFlow<Set<String>>(emptySet())

    /** The copy that is open now, so that taking it away can wait for it to be closed. */
    private val open = MutableStateFlow<String?>(null)

    fun check(items: List<ExportItem>, to: ExportDestination): ExportCheck {
        val sized = items.map { it to runCatching { source.length(it) }.getOrNull() }
        val largest = to.largestFile()
        val tooLarge = sized.filter { (_, bytes) -> largest != null && bytes != null && bytes > largest }.map { it.first }
        val missing = sized.filter { it.second == null }.map { it.first }
        return ExportCheck(
            count = items.size - tooLarge.size - missing.size,
            bytes = sized.filter { it.first !in tooLarge }.sumOf { it.second ?: 0L },
            freeBytes = runCatching { to.freeBytes() }.getOrNull(), tooLarge = tooLarge, missing = missing,
        )
    }

    /** Begins, unless one is running or there is nothing to copy. */
    fun start(items: List<ExportItem>, to: ExportDestination): Boolean {
        if (items.isEmpty() || job?.isActive == true) return false
        destination = to
        gone.value = emptySet()
        return run(ExportBatch(to.label, items.distinctBy { it.id }.map { ExportLine(it, ExportState.Waiting) }, running = true), to)
    }

    /** Those that failed or were stopped, again, to the same folder. What arrived is not copied twice. */
    fun retry(): Boolean {
        val last = batch.value ?: return false
        val to = destination ?: return false
        if (job?.isActive == true || last.again.isEmpty()) return false
        gone.value = emptySet()
        return run(last.copy(lines = last.lines.map { if (it.state is ExportState.Done) it else it.copy(state = ExportState.Waiting) }, running = true), to)
    }

    /** Stops: what is whole stays, what is part-written goes, and the rest is not begun. */
    fun cancel() { job?.cancel() }

    /** Puts a finished one's account away. */
    fun dismiss() { if (job?.isActive != true) batch.value = null }

    /**
     * The viewer is about to take [ids] off the device: none of them is begun, and one that is open is let go of first. On Windows a
     * file that is open is not removed, and would have stayed behind with nothing pointing to it.
     */
    suspend fun letGo(ids: Collection<String>) {
        if (job?.isActive != true) return
        gone.update { it + ids }
        open.first { it == null || it !in ids }
    }

    private fun run(first: ExportBatch, to: ExportDestination): Boolean {
        batch.value = first
        job = scope.launch(io) {
            try {
                // Read once and kept up as files arrive: another program's file that comes meanwhile is met when the name is taken (see finish).
                val taken = runCatching { to.names() }.getOrDefault(emptySet()).mapTo(HashSet()) { it.lowercase() }
                for ((at, line) in first.lines.withIndex()) {
                    if (line.state !is ExportState.Waiting) continue
                    if (!isActive) break
                    set(at, copy(line.item, to, taken) { bytes -> set(at, ExportState.Copying(bytes)) })
                }
            } finally {
                batch.update { last -> last?.copy(running = false, lines = last.lines.map { if (it.state is ExportState.Waiting || it.state is ExportState.Copying) it.copy(state = ExportState.Skipped) else it }) }
            }
        }
        return true
    }

    private fun set(at: Int, state: ExportState) =
        batch.update { last -> last?.copy(lines = last.lines.mapIndexed { index, line -> if (index == at) line.copy(state = state) else line }) }

    private suspend fun copy(item: ExportItem, to: ExportDestination, taken: MutableSet<String>, progress: (Long) -> Unit): ExportState {
        val context = coroutineContext
        fun stopped() = !context.isActive || item.id in gone.value
        if (stopped()) return ExportState.Skipped
        val length = runCatching { source.length(item) }.getOrNull() ?: return ExportState.Failed(ExportFailure.SOURCE_MISSING)
        to.runCatching { largestFile() }.getOrNull()?.let { if (length > it) return ExportState.Failed(ExportFailure.FILE_TOO_LARGE) }
        to.runCatching { freeBytes() }.getOrNull()?.let { if (it < length) return ExportState.Failed(ExportFailure.NO_ROOM) }
        var writer: ExportWriter? = null
        var reader: ExportReader? = null
        open.value = item.id
        try {
            reader = side(ExportFailure.COULD_NOT_READ) { source.open(item) }
            writer = side(ExportFailure.COULD_NOT_WRITE) { to.create(item) }
            progress(0)
            val buffer = ByteArray(bufferBytes)
            var copied = 0L
            var told = 0L
            while (true) {
                if (stopped()) return ExportState.Skipped
                val read = side(ExportFailure.COULD_NOT_READ) { reader.read(buffer) }
                if (read < 0) break
                side(ExportFailure.COULD_NOT_WRITE) { writer.write(buffer, read) }
                copied += read
                // A page needs no more than a hundred steps of a file.
                if (copied - told >= maxOf(bufferBytes.toLong(), length / 100)) { told = copied; progress(copied) }
            }
            // A copy that ended early is not one: the file it came from changed or went.
            if (copied != length) return ExportState.Failed(ExportFailure.COULD_NOT_READ)
            if (stopped()) return ExportState.Skipped
            val name = ExportNames.free(item.name, taken)
            val given = side(ExportFailure.COULD_NOT_WRITE) { writer.finish(name) }
            writer = null
            taken += given.lowercase()
            return ExportState.Done(given)
        } catch (e: ExportException) {
            // What is said is what is wrong now: a copy that went while it was read is missing, a disk that filled is full.
            val why = when {
                e.why == ExportFailure.COULD_NOT_READ && runCatching { source.length(item) }.getOrNull() == null -> ExportFailure.SOURCE_MISSING
                e.why == ExportFailure.COULD_NOT_WRITE && runCatching { to.freeBytes() }.getOrNull()?.let { it < bufferBytes } == true -> ExportFailure.NO_ROOM
                else -> e.why
            }
            return ExportState.Failed(why)
        } finally {
            runCatching { reader?.close() }
            writer?.discard()
            open.value = null
        }
    }

    private inline fun <T> side(otherwise: ExportFailure, block: () -> T): T = try {
        block()
    } catch (e: ExportException) {
        throw e
    } catch (e: Exception) {
        throw ExportException(otherwise, e)
    }
}
