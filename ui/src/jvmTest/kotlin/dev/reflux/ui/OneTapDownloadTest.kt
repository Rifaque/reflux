package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.reflux.core.offline.DownloadState
import dev.reflux.library.downloads
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.CompletableDeferred
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A tap on Download keeps the work at once (DOWN-03, DOWN-04): the sheet opens only where there is a copy to look after,
 * and a failed or paused copy is tried again by the same tap.
 */
@OptIn(ExperimentalTestApi::class)
class OneTapDownloadTest {
    private fun DesktopComposeUiTest.shows(text: String) = onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.has(description: String) = onAllNodesWithContentDescription(description, substring = true).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun oneTapQueuesTheFilmAndItIsOnTheDownloadsPageWithItsState() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            downloads.server.holds["ronin"] = CompletableDeferred()
            runOnIdle { app.navigator.open(Destination.Details(downloads.ronin)) }
            await("the action") { has("Download") }
            onNodeWithContentDescription("Download").performClick()
            await("the copy to be under way", { app.library.downloads().map { it.state } }) { app.library.downloads().singleOrNull()?.active == true }
            assertFalse(app.offlineOpen, "no sheet to confirm")
            await("the action to say so") { has("Downloading") }

            runOnIdle { app.go(Destination.Downloads) }
            await("the film on the Downloads page, under way") { shows("Ronin") && shows("Downloading") }
            downloads.server.release()
            await("the copy to be here") { app.library.downloads().single().state == DownloadState.COMPLETED }
            await("the page to say it is on the device") { shows("On this device") }
        }
    }

    @Test
    fun aTapOnAFailedCopyTriesItAgain() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            downloads.server.failing += "ronin"
            runOnIdle { app.download(downloads.ronin) }
            await("the copy to fail", { app.library.downloads().map { it.state } }) { app.library.downloads().singleOrNull()?.state == DownloadState.FAILED }
            runOnIdle { app.navigator.open(Destination.Details(downloads.ronin)) }
            await("the action to say it didn't finish") { has("Download didn't finish") }
            // Only now: Reflux tries a source that was away again by itself, and the copy could be there before the page was.
            downloads.server.failing.clear()
            onNodeWithContentDescription("Download didn't finish").performClick()
            await("the same copy to be kept", { app.library.downloads().map { it.state } }) { app.library.downloads().singleOrNull()?.state == DownloadState.COMPLETED }
            assertFalse(app.offlineOpen, "retrying asks nothing")
            assertEquals(1, app.library.downloads().size, "the copy was picked up, not made twice")
        }
    }

    @Test
    fun aTapOnAPausedCopyContinuesIt() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            downloads.server.holds["ronin"] = CompletableDeferred()
            runOnIdle { app.download(downloads.ronin) }
            await("the copy to be under way") { app.library.downloads().singleOrNull()?.active == true }
            val id = app.library.downloads().single().id
            runOnIdle { app.pauseDownload(id) }
            await("the copy to be paused") { app.library.downloads().single().state == DownloadState.PAUSED }
            downloads.server.release()
            runOnIdle { app.downloadOrManage(downloads.ronin) }
            await("the copy to go on", { app.library.downloads().map { it.state } }) { app.library.downloads().single().state == DownloadState.COMPLETED }
            assertFalse(app.offlineOpen)
        }
    }

    @Test
    fun aTapOnACompleteOrAnUnderWayCopyOpensTheSheetToLookAfterIt() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            downloads.server.holds["ronin"] = CompletableDeferred()
            runOnIdle { app.download(downloads.ronin) }
            await("the copy to be under way") { app.library.downloads().singleOrNull()?.active == true }
            runOnIdle { app.navigator.open(Destination.Details(downloads.ronin)) }
            await("the action") { has("Downloading") }
            onNodeWithContentDescription("Downloading").performClick()
            await("the sheet, for a copy under way") { app.offlineOpen && shows("Cancel download") }
            assertEquals(1, app.library.downloads().size, "nothing more was started")
            runOnIdle { app.offlineOpen = false }

            downloads.server.release()
            await("the copy to be here") { app.library.downloads().single().state == DownloadState.COMPLETED }
            await("the action") { has("Downloaded") }
            onNodeWithContentDescription("Downloaded").performClick()
            await("the sheet, for a complete copy") { app.offlineOpen && shows("Remove from this device") }
            assertEquals(1, app.library.downloads().size)
        }
    }

    @Test
    fun aDoubleTapMakesOneDownload() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            downloads.server.holds["ronin"] = CompletableDeferred()
            runOnIdle {
                app.downloadOrManage(downloads.ronin)
                app.downloadOrManage(downloads.ronin)
            }
            await("the copy to be under way") { app.library.downloads().isNotEmpty() }
            waitForIdle()
            assertEquals(1, app.library.downloads().size)
            assertFalse(app.offlineOpen, "the second tap did not open a sheet over the first")
            downloads.server.release()
        }
    }

    @Test
    fun theSeasonButtonKeepsTheSeasonWithOneTap() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            runOnIdle { app.navigator.open(Destination.Details(downloads.show)) }
            awaitText("Download season")
            onNodeWithText("Download season").performScrollTo().performClick()
            assertFalse(app.offlineOpen, "no sheet to confirm")
            await("the season to be kept", { app.library.downloads().map { it.state } }) { app.library.downloads().count { it.state == DownloadState.COMPLETED } == 4 }
            await("the button to say so") { shows("Season on this device") }
            assertTrue(app.library.downloads().size == 4, "each episode once")
        }
    }
}
