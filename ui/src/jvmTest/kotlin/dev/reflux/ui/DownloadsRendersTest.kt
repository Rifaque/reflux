package dev.reflux.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import dev.reflux.core.offline.DownloadState
import dev.reflux.library.downloads
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlin.test.Test

/**
 * The renders of the Downloads page for its review sheet (UX-22): empty, a queue, what did not finish, what waits, what is kept,
 * and a show by seasons, at the six sizes, and the busiest state at the largest text. Saved as
 * `review-downloads-<state>-<size>[-text]`; a render is the toolkit's drawing on a computer, not a device's screen.
 */
@OptIn(ExperimentalTestApi::class)
class DownloadsRendersTest {
    private fun tour(fontScale: Float, suffix: String) {
        for (size in ReviewSize.entries) {
            val downloads = DownloadsWorld()
            screen(downloads.world, if (size.television) downloads.tvPlatform() else downloads.platform, width = size.width, height = size.height, density = size.density, fontScale = fontScale) { app ->
                if (fontScale == 1f) awaitText("Recently Added") else waitForIdle()
                with(downloads) { begin(app) }
                val name = size.name.lowercase()
                runOnIdle { app.go(Destination.Downloads) }
                awaitText("Nothing is downloaded")
                if (suffix.isEmpty()) save("review-downloads-empty-$name")
                downloads.server.holds["ronin"] = CompletableDeferred()
                downloads.server.failing += "slow-horses-1-3"
                // Asked for one after the other, as a viewer does: the world's clock stands still unless moved, and copies asked
                // for at one time are made in the order of their ids, which could put the held film before the failing episode
                // and leave the queue waiting on it, the episode never tried.
                runBlocking {
                    with(downloads.offline) {
                        enqueue(planFor(listOf(downloads.episode(1, 3))))
                        downloads.world.clock += 1
                        enqueue(planFor(listOf(downloads.ronin)))
                        downloads.world.clock += 1
                        enqueue(planFor(listOf(downloads.episode(1, 1), downloads.episode(1, 2))))
                        downloads.world.clock += 1
                        enqueue(planFor(listOf(downloads.episode(2, 1))), automatic = true)
                    }
                }
                await("the queue and what did not finish", { downloads.world.library.downloads().map { it.state } }) { downloads.world.library.downloads().any { it.state == DownloadState.FAILED } && downloads.world.library.downloads().any { it.state == DownloadState.DOWNLOADING } }
                await("the page to have read it") { onAllNodesWithText("Nothing is downloaded").fetchSemanticsNodes().isEmpty() }
                waitForIdle(); mainClock.advanceTimeBy(600); waitForIdle()
                save("review-downloads-queue-$name$suffix")
                downloads.server.failing.clear(); downloads.server.release()
                await("the rest kept") { downloads.world.library.downloads().count { it.state == DownloadState.COMPLETED } >= 3 }
                downloads.offline.retryAllFailed()
                runBlocking { downloads.offline.enqueue(downloads.offline.planFor(listOf(downloads.episode(1, 3), downloads.episode(2, 2)))) }
                await("kept, in seasons") { downloads.world.library.downloads().none { it.state != DownloadState.COMPLETED } && downloads.world.library.downloads().size >= 6 }
                runOnIdle { app.invalidate() }
                // By the line under the page's name or by the show's own: at the largest text a television has moved on to its first copy, and
                // the heading between them can be out of what is drawn.
                val copies = downloads.world.library.downloads().size
                await("the page to have read it") { listOf("$copies on this device", "${copies - 1} episodes").any { onAllNodesWithText(it, substring = true).fetchSemanticsNodes().isNotEmpty() } }
                waitForIdle(); mainClock.advanceTimeBy(600); waitForIdle()
                save("review-downloads-kept-$name$suffix")
            }
        }
    }

    @Test
    fun theStatesAtTheSixSizes() = tour(1f, "")

    @Test
    fun theBusiestStateAtTheLargestText() = tour(2f, "-text")
}
