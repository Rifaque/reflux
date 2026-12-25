package dev.reflux.ui

import dev.reflux.core.input.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import dev.reflux.core.model.MediaId
import dev.reflux.core.offline.DownloadState
import dev.reflux.library.FileDownloadStore
import dev.reflux.library.downloads
import dev.reflux.library.transfer.ExportBatch
import dev.reflux.library.transfer.ExportDestination
import dev.reflux.library.transfer.ExportItem
import dev.reflux.library.transfer.Exporter
import dev.reflux.library.transfer.FolderExports
import dev.reflux.library.transfer.StoredCopies
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.SettingsCategory
import dev.reflux.ui.state.TransferPlatform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** DOWN-10 on the Downloads page: choosing copies, sharing and exporting them, and what is said of each. */
@OptIn(ExperimentalTestApi::class)
class DownloadTransferUiTest {
    /** Real files copied to a real folder; the share sheet and the file manager only record what they were given. */
    private class FakeTransfer(kept: File, private val shares: Boolean = false, override val offersExport: Boolean = true, private val room: Long? = null) : TransferPlatform {
        val folder: File = Files.createTempDirectory("reflux-export-ui").toFile().also { it.deleteOnExit() }
        val shared = mutableListOf<List<ExportItem>>()
        val shown = mutableListOf<String>()
        override val exporter = Exporter(StoredCopies(FileDownloadStore(kept)), CoroutineScope(SupervisorJob() + Dispatchers.IO), Dispatchers.IO)
        override suspend fun chooseDestination(): ExportDestination {
            val real = FolderExports(folder)
            return if (room == null) real else object : ExportDestination by real { override fun freeBytes(): Long? = room }
        }
        override val offersShare get() = shares
        override suspend fun share(items: List<ExportItem>): Boolean { shared += items; return true }
        override val showsFiles get() = !shares
        override suspend fun showCopy(item: ExportItem): Boolean { shown += item.name; return true }
        override suspend fun showExported(batch: ExportBatch): Boolean { shown += batch.destination; return true }
    }

    private fun DesktopComposeUiTest.shows(text: String) = onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.has(name: String) = onAllNodesWithContentDescription(name, substring = true).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.press(name: String) = onNodeWithContentDescription(name).performScrollTo().performClick()

    private fun DesktopComposeUiTest.kept(downloads: DownloadsWorld, app: AppState, items: List<MediaId>) {
        awaitText("Recently Added")
        with(downloads) { begin(app) }
        runBlocking { downloads.offline.enqueue(downloads.offline.planFor(items)) }
        await("the copies") { app.library.downloads().count { it.state == DownloadState.COMPLETED } == items.size }
        runOnIdle { app.go(Destination.Downloads) }
        await("the page") { shows("On this device") }
    }

    private fun DownloadsWorld.all() = listOf(ronin, episode(1, 1), episode(1, 2), episode(1, 3))

    @Test
    fun filmsAndEpisodesAreChosenTogetherWithTheirNumberAndExported() {
        val downloads = DownloadsWorld()
        val transfer = FakeTransfer(downloads.directory)
        screen(downloads.world, FakePlatform(offline = downloads.offline, transfer = transfer), height = 1200) { app ->
            kept(downloads, app, downloads.all())
            press("Select downloads")
            await("choosing") { shows("Select downloads") && has("Stop selecting") }
            assertFalse(has("Options for"), "while choosing, a line does one thing")
            press("Ronin, 1998")
            press("All of Slow Horses")
            await("four chosen") { shows("4 selected") }
            press("Slow Horses, S1 · E2 · Half Loop")
            await("three chosen") { shows("3 selected") }
            save("downloads-selection")
            onNodeWithContentDescription("Export 3 copies").performClick()
            await("the export to end") { shows("3 copies exported to") }
            assertEquals(setOf("Ronin (1998)", "Slow Horses - S01E01 - Good News About Hell", "Slow Horses - S01E03 - In Perpetuity"), transfer.folder.list()!!.map { it.substringBeforeLast('.') }.toSet())
            assertEquals(4, app.library.downloads().count { it.state == DownloadState.COMPLETED }, "the kept ones stay")
            assertTrue(has("Select downloads"), "and choosing is over")
            save("downloads-exported")
            onNodeWithText("Show in folder").performScrollTo().performClick()
            await("the folder asked for") { transfer.shown == listOf(transfer.folder.path) }
            press("Close the export's results")
            await("the account put away") { !shows("exported to") }
        }
    }

    @Test
    fun oneThatIsMissingIsNamedWithItsReasonAndCopiedAgainAlone() {
        val downloads = DownloadsWorld()
        val transfer = FakeTransfer(downloads.directory)
        screen(downloads.world, FakePlatform(offline = downloads.offline, transfer = transfer), height = 1200) { app ->
            kept(downloads, app, listOf(downloads.ronin, downloads.episode(1, 1)))
            val film = app.library.downloads().single { it.itemId == downloads.ronin }
            val file = File(downloads.directory, film.path)
            val away = File(downloads.directory, "away").also { file.renameTo(it) }
            press("Select downloads")
            onNodeWithText("Select all").performClick()
            await("both") { shows("2 selected") }
            onNodeWithContentDescription("Export 2 copies").performClick()
            await("how it went") { shows("1 of 2 copied to") && shows("The copy is no longer on this device.") }
            save("downloads-export-partial")
            away.renameTo(file)
            press("Copy what is missing again")
            await("the rest") { shows("2 copies exported to") }
            assertEquals(2, transfer.folder.list()!!.size, "nothing twice")
        }
    }

    @Test
    fun tooLittleRoomIsSaidBeforeAnythingIsWritten() {
        val downloads = DownloadsWorld()
        val transfer = FakeTransfer(downloads.directory, room = 10)
        screen(downloads.world, FakePlatform(offline = downloads.offline, transfer = transfer)) { app ->
            kept(downloads, app, listOf(downloads.ronin))
            press("Options for Ronin, 1998")
            await("its menu") { has("Export a copy") }
            save("downloads-menu")
            onNodeWithContentDescription("Export a copy").performClick()
            await("the question") { shows("There isn't room for all of it") }
            onNodeWithText("Cancel").performClick()
            await("the question gone") { !shows("There isn't room") }
            assertEquals(0, transfer.folder.list()!!.size)
            assertEquals(null, transfer.exporter.state.value)
        }
    }

    @Test
    fun severalAreRemovedAfterOneQuestionWithNumberAndSize() {
        val downloads = DownloadsWorld()
        screen(downloads.world, FakePlatform(offline = downloads.offline), height = 1200) { app ->
            kept(downloads, app, downloads.all())
            app.library.setWatched(downloads.episode(1, 1), true)
            press("Select downloads")
            press("Season 1 of Slow Horses".let { "All of $it" })
            await("the season") { shows("3 selected") }
            assertFalse(has("Export "), "what this device cannot do is not offered")
            onNodeWithContentDescription("Remove 3 copies from this device").performClick()
            await("the question") { shows("Remove 3 copies from this device?") && shows("That frees up to") }
            assertEquals(4, app.library.downloads().size, "nothing goes before the answer")
            onNodeWithText("Remove 3 copies").performClick()
            await("only the film left") { app.library.downloads().singleOrNull()?.itemId == downloads.ronin }
            assertTrue(app.library.watchState(downloads.episode(1, 1))?.completed == true, "what was watched stays")
            assertTrue(app.library.shows().any { it.item.title == "Slow Horses" }, "and it stays in the library")
        }
    }

    @Test
    fun aPhoneSharesByTouchWithoutALongPress() {
        val downloads = DownloadsWorld()
        val transfer = FakeTransfer(downloads.directory, shares = true)
        screen(downloads.world, FakePlatform(offline = downloads.offline, transfer = transfer), width = 412, height = 915) { app ->
            kept(downloads, app, listOf(downloads.ronin, downloads.episode(1, 1)))
            onNodeWithContentDescription("Select downloads").performScrollTo().performTouchInput { click() }
            onNodeWithContentDescription("Ronin, 1998").performScrollTo().performTouchInput { click() }
            onNodeWithContentDescription("Slow Horses, S1 · E1 · Good News About Hell").performScrollTo().performTouchInput { click() }
            await("two") { shows("2 selected") }
            save("downloads-phone-selection")
            onNodeWithContentDescription("Share 2 copies").performTouchInput { click() }
            await("both handed over") { transfer.shared.singleOrNull()?.size == 2 }
            assertTrue(transfer.shared.single().any { it.name.startsWith("Ronin (1998)") })
        }
    }

    /** With a remote: into choosing, a line, the bar from deep in the list, and Back out of it, without a long press anywhere. */
    @Test
    fun aRemoteChoosesReachesTheActionsAndLeavesWithBack() {
        val downloads = DownloadsWorld()
        val transfer = FakeTransfer(downloads.directory)
        television(downloads.world, FakePlatform(television = true, offline = downloads.offline, transfer = transfer)) { app ->
            kept(downloads, app, downloads.all())
            fun on(name: String) = onAllNodes(isFocused() and hasContentDescription(name, substring = true)).fetchSemanticsNodes().isNotEmpty()
            await("the first line") { onAllNodes(isFocused() and hasText("Ronin", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            var steps = 0
            while (!on("Download settings") && !on("Select downloads") && steps++ < 6) remote(app, Key.ARROW_UP)
            steps = 0
            while (!on("Select downloads") && steps++ < 3) remote(app, Key.ARROW_LEFT)
            assertTrue(on("Select downloads"))
            remote(app, Key.DPAD_CENTER)
            await("focus on a line") { on("Ronin, 1998") }
            remote(app, Key.DPAD_CENTER)
            await("chosen") { shows("1 selected") }
            repeat(3) { remote(app, Key.ARROW_DOWN) }
            remote(app, Key.DPAD_CENTER)
            await("two chosen") { shows("2 selected") }
            save("downloads-tv-selection")
            remote(app, Key.ARROW_RIGHT)
            await("the bar") { on("Stop selecting") }
            steps = 0
            while (!on("Export 2 copies") && steps++ < 5) remote(app, Key.ARROW_RIGHT)
            assertTrue(on("Export 2 copies"), "the actions follow")
            remote(app, Key.BACK)
            await("the page as it was") { has("Select downloads") && !has("Stop selecting") }
            assertEquals(Destination.Downloads, app.navigator.current, "Back ended the choosing, not the page")
            await("focus on a line again") { onAllNodes(isFocused()).fetchSemanticsNodes().any { it.boundsInRoot.left > 60f } }
        }
    }

    @Test
    fun anEmptyPageSaysWhatDownloadsAreForAndHoldsNoStorageForm() {
        val downloads = DownloadsWorld()
        screen(downloads.world, FakePlatform(offline = downloads.offline)) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Downloads) }
            await("the empty page") { shows("Nothing is downloaded") }
            assertTrue(shows("Browse movies") && shows("Browse shows"))
            assertFalse(shows("available") || has("Select downloads"), "no figures about storage and nothing to choose")
            save("downloads-empty")
            press("Download settings")
            await("its settings") { app.navigator.current == Destination.SettingsPage(SettingsCategory.DOWNLOADS) }
        }
    }
}
