package dev.reflux.ui

import dev.reflux.core.offline.DownloadState
import dev.reflux.library.downloads
import dev.reflux.ui.state.downloadsModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * The Downloads page is read from one look at the queue (B-226). A copy paused, resumed or started while the page is read is under
 * "Downloading" or under "Waiting", never both: the page keys its lines by the copy, and one copy twice ended the app.
 */
class DownloadsModelSnapshotTest {
    @Test
    fun aCopyThatChangesWhileThePageIsReadIsInOneSectionOnly() {
        val downloads = DownloadsWorld()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val offline = downloads.offline
        val library = downloads.world.library
        try {
            offline.start(scope)
            downloads.server.holds["ronin"] = CompletableDeferred()
            runBlocking { offline.enqueue(offline.planFor(listOf(downloads.ronin, downloads.episode(1, 2)))) }
            val ronin = { library.downloads().single { it.itemId == downloads.ronin } }
            fun waitFor(state: DownloadState) {
                val until = System.currentTimeMillis() + 10_000
                while (ronin().state != state) {
                    check(System.currentTimeMillis() < until) { "Ronin never became $state (it is ${ronin().state})" }
                    Thread.sleep(2)
                }
            }
            waitFor(DownloadState.DOWNLOADING)

            // Ronin is paused and resumed, again and again, while the page is read.
            val going = AtomicBoolean(true)
            var flips = 0
            val flipper = thread(name = "pause-and-resume") {
                while (going.get()) {
                    runBlocking { offline.pause(ronin().id) }
                    waitFor(DownloadState.PAUSED)
                    offline.resume(ronin().id)
                    waitFor(DownloadState.DOWNLOADING)
                    flips++
                }
            }
            var reads = 0
            try {
                val until = System.currentTimeMillis() + 8_000
                while (System.currentTimeMillis() < until) {
                    val model = library.downloadsModel(offline)
                    reads++
                    val running = model.running.map { it.id }.toSet()
                    val twice = model.waiting.map { it.id }.filter { it in running }
                    if (twice.isNotEmpty()) fail("read $reads, after $flips pauses: $twice is both downloading and waiting")
                    val ids = model.active.map { it.id }
                    assertTrue(ids.size == ids.toSet().size, "read $reads: a copy is in the queue twice: $ids")
                }
            } finally {
                going.set(false)
                flipper.join(15_000)
            }
            println("SNAPSHOT $reads reads of the page across $flips pauses and resumes")
            assertTrue(flips >= 5, "the copy was paused and resumed only $flips times, too few to say anything")
        } finally {
            downloads.server.release()
            scope.cancel()
        }
    }
}
