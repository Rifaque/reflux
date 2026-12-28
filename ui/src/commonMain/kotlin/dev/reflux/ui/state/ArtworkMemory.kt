package dev.reflux.ui.state

import androidx.compose.ui.graphics.ImageBitmap
import dev.reflux.core.model.ArtworkLocator
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The pictures kept decoded, for every platform (B-340): what was used longest ago goes first once [budgetBytes] are full.
 *
 * - **One picture, one piece of work.** Asked for twice, it is read once, and both get it.
 * - **What is on the screen first.** What is only expected ([prepare]) waits behind it, and never takes the last of the
 *   [atOnce] places, so a poster in view never waits for one that is not.
 * - **Nothing that is no longer wanted is begun,** and nothing that was finished is thrown away: a card that was scrolled past
 *   while its picture was being decoded finds it when it comes back.
 * - **A download takes no decoder's place.** Pictures already on the device are not held up by a slow server.
 *
 * All of it runs in [scope], off the interface's thread; [cached] and [nearest] only look.
 *
 * @param kept the picture's file if the device has it. May read the disk.
 * @param fetch gets the file from where it comes from, or null.
 * @param decode the picture at about the given width, or null when it is no picture.
 */
class ArtworkMemory<F : Any>(
    private val scope: CoroutineScope,
    private val budgetBytes: Long,
    private val atOnce: Int,
    private val kept: (ArtworkLocator) -> F?,
    private val fetch: suspend (ArtworkLocator) -> F?,
    private val decode: (F, Int) -> ImageBitmap?,
    private val now: () -> Long = kotlin.time.TimeSource.Monotonic.markNow().let { start -> { start.elapsedNow().inWholeMilliseconds } },
) : ArtworkLoader {
    private data class Key(val locator: ArtworkLocator, val widthPx: Int)

    private class Task(val key: Key) {
        val done = CompletableDeferred<ImageBitmap?>()
        var waiting = 0
        var shown = false
        var begun = false
    }

    private val lock = Any()

    /** In the order they were last used, the longest ago first. */
    private val images = LinkedHashMap<Key, ImageBitmap>()
    private val widths = HashMap<ArtworkLocator, MutableSet<Int>>()
    private var bytes = 0L
    private val tasks = LinkedHashMap<Key, Task>()
    private var decoding = 0
    private var fetching = 0
    private val toFetch = ArrayDeque<Task>()

    /** When a picture could not be had, so that the next best may stand in at once. */
    private val refused = HashMap<ArtworkLocator, Long>()

    override fun cached(locator: ArtworkLocator, widthPx: Int): ImageBitmap? = locked(lock) { used(Key(locator, widthPx)) }

    override fun nearest(locator: ArtworkLocator, widthPx: Int): ImageBitmap? = locked(lock) {
        val sizes = widths[locator] ?: return null
        val width = sizes.filter { it >= widthPx }.minOrNull() ?: sizes.maxOrNull() ?: return null
        used(Key(locator, width))
    }

    override fun unavailable(locator: ArtworkLocator): Boolean = locked(lock) { refused[locator]?.let { now() - it < REFUSED_MS } == true }

    override suspend fun load(locator: ArtworkLocator, widthPx: Int): ImageBitmap? = ask(Key(locator, widthPx), shown = true)

    override suspend fun prepare(locator: ArtworkLocator, widthPx: Int) {
        if (!unavailable(locator)) ask(Key(locator, widthPx), shown = false)
    }

    /** What is kept now, for tests and measurements: pictures and bytes. */
    fun held(): Pair<Int, Long> = locked(lock) { images.size to bytes }

    /** The system is short of memory: all but the newest eighth is let go of. What is on the screen is held by the page itself. */
    fun giveUp() = locked(lock) { shrinkTo(budgetBytes / 8, keep = null) }

    private suspend fun ask(key: Key, shown: Boolean): ImageBitmap? {
        val task = locked(lock) {
            used(key)?.let { return it }
            tasks.getOrPut(key) { Task(key) }.also {
                it.waiting++
                if (shown) it.shown = true
            }
        }
        begin()
        try {
            return task.done.await()
        } finally {
            locked(lock) {
                task.waiting--
                if (task.waiting == 0 && !task.begun && tasks[key] === task) tasks.remove(key)
            }
        }
    }

    /** Gives free places to what waits: what is shown first, in the order it was asked for. */
    private fun begin() {
        while (true) {
            val task = locked(lock) {
                val next = tasks.values.firstOrNull { !it.begun && it.shown }
                    ?: tasks.values.firstOrNull { !it.begun }?.takeIf { decoding < atOnce - 1 || atOnce == 1 }
                if (next == null || decoding >= atOnce) return
                next.begun = true
                decoding++
                next
            }
            scope.launch {
                val file = runCatching { kept(task.key.locator) }.getOrNull()
                if (file != null) finish(task, file) else locked(lock) { toFetch += task }
                locked(lock) { decoding-- }
                beginFetches()
                begin()
            }
        }
    }

    private fun beginFetches() {
        while (true) {
            val task = locked(lock) {
                if (fetching >= FETCHES) return
                // Nobody waits for it any more: the download is not begun.
                while (toFetch.firstOrNull()?.waiting == 0) tasks.remove(toFetch.removeFirst().also { it.done.complete(null) }.key)
                val next = toFetch.firstOrNull { it.shown } ?: toFetch.firstOrNull() ?: return
                toFetch.remove(next)
                fetching++
                next
            }
            scope.launch {
                val file = runCatching { fetch(task.key.locator) }.getOrNull()
                locked(lock) { fetching-- }
                beginFetches()
                finish(task, file)
            }
        }
    }

    private fun finish(task: Task, file: F?) {
        val image = file?.let { runCatching { decode(it, task.key.widthPx) }.getOrNull() }
        locked(lock) {
            if (tasks[task.key] === task) tasks.remove(task.key)
            if (image == null) {
                if (refused.size > REFUSED_KEPT) refused.clear()
                refused[task.key.locator] = now()
            } else {
                refused.remove(task.key.locator)
                images.remove(task.key)?.let { bytes -= bytesOf(it) }
                images[task.key] = image
                bytes += bytesOf(image)
                widths.getOrPut(task.key.locator) { HashSet(2) } += task.key.widthPx
                shrinkTo(budgetBytes, keep = task.key)
            }
        }
        task.done.complete(image)
    }

    private fun used(key: Key): ImageBitmap? = images.remove(key)?.also { images[key] = it }

    private fun shrinkTo(limit: Long, keep: Key?) {
        val eldest = images.entries.iterator()
        while (bytes > limit && eldest.hasNext()) {
            val (key, image) = eldest.next()
            if (key == keep) continue
            bytes -= bytesOf(image)
            eldest.remove()
            widths[key.locator]?.let { if (it.remove(key.widthPx) && it.isEmpty()) widths.remove(key.locator) }
        }
    }

    private fun bytesOf(image: ImageBitmap): Long = image.width.toLong() * image.height * 4

    private companion object {
        const val FETCHES = 4
        const val REFUSED_MS = 60_000L
        const val REFUSED_KEPT = 2_000
    }
}

/** Runs [block] while no other thread runs one with the same [lock]. */
internal expect inline fun <T> locked(lock: Any, block: () -> T): T
