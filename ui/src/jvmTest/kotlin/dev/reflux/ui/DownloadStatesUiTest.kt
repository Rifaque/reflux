package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.reflux.core.offline.DownloadState
import dev.reflux.library.activeProfile
import dev.reflux.library.createProfile
import dev.reflux.library.downloadKeepers
import dev.reflux.library.downloads
import dev.reflux.library.keepDownload
import dev.reflux.library.switchProfile
import dev.reflux.ui.screens.OFFLINE_SHEET
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.Formatting
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Where a download stands, wherever it is shown: how long it takes, the title page's states and their sheet, and choosing several. */
@OptIn(ExperimentalTestApi::class)
class DownloadStatesUiTest {
    private fun DesktopComposeUiTest.shows(text: String) = onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.has(name: String) = onAllNodesWithContentDescription(name, substring = true).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.settled() { waitForIdle(); mainClock.advanceTimeBy(700); waitForIdle() }

    @Test
    fun timeLeftIsSaidNoFinerThanItIsKnown() {
        val minute = 60_000L
        assertNull(Formatting.timeLeft(null))
        assertEquals("Less than a minute left", Formatting.timeLeft(20_000))
        assertEquals("About 1 min left", Formatting.timeLeft(minute))
        assertEquals("About 13 min left", Formatting.timeLeft(12 * minute + 10_000))
        assertEquals("About 35 min left", Formatting.timeLeft(36 * minute))
        assertEquals("About 1h left", Formatting.timeLeft(58 * minute))
        assertEquals("About 1h 20m left", Formatting.timeLeft(82 * minute))
        assertEquals("More than a day left", Formatting.timeLeft(30 * 60 * minute))
    }

    /** Item 35: nothing at first, then the time left on the page, the title and the sheet, and nothing again once it is paused. */
    @Test
    fun howLongIsLeftIsSaidOnceItIsKnown() {
        val downloads = DownloadsWorld()
        val mb = 1024 * 1024
        val early = CompletableDeferred<Unit>()
        val later = CompletableDeferred<Unit>()
        downloads.server.files["server://items/ronin"] = ByteArray(40 * mb)
        // A megabyte in ten seconds of the world's clock.
        downloads.server.pieces = mb to { piece ->
            if (piece == 1) early.await()
            if (piece == 12) later.await()
            downloads.world.clock += 10_000
        }
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            runOnIdle { app.download(downloads.ronin); app.go(Destination.Downloads) }
            await("the first megabyte") { shows("1 MB of 40 MB") }
            assertFalse(shows(" left"), "one arrival says nothing about the rest")
            early.complete(Unit)
            await("the time left", { app.library.downloads().map { it.bytesDownloaded } }) { shows("12 MB of 40 MB") && shows("About 5 min left") }
            save("downloads-time-left")
            runOnIdle { app.navigator.open(Destination.Details(downloads.ronin)) }
            await("it on the title's page") { shows("Downloading 30%  ·  About 5 min left") }
            onNodeWithContentDescription("Downloading").performClick()
            await("and in its sheet") { onAllNodes(hasTestTag(OFFLINE_SHEET)).fetchSemanticsNodes().isNotEmpty() && onAllNodesWithText("About 5 min left", substring = true).fetchSemanticsNodes().isNotEmpty() }
            onNodeWithContentDescription("Pause, What has arrived is kept").performClick()
            await("paused") { has("Continue") && shows("Download paused") }
            assertFalse(shows(" left"), "a paused copy has no time left")
            later.complete(Unit)
        }
    }

    /** Item 40: each state of a film's copy has its own name on the button, its own line, and its own two actions in the sheet by the button. */
    @Test
    fun aTitlesPageTellsItsFourStatesApart() {
        for (size in ReviewSize.entries) {
            val downloads = DownloadsWorld()
            val form = size.name.lowercase()
            screen(downloads.world, if (size.television) downloads.tvPlatform() else downloads.platform, width = size.width, height = size.height, density = size.density) { app ->
                awaitText("Recently Added")
                with(downloads) { begin(app) }
                runOnIdle { app.navigator.open(Destination.Details(downloads.ronin)) }
                await("not downloaded") { onAllNodes(hasContentDescription("Download")).fetchSemanticsNodes().isNotEmpty() }
                settled(); save("states-none-$form")

                downloads.server.failing += "ronin"
                runOnIdle { app.download(downloads.ronin) }
                await("it failed") { has("Download didn't finish") }
                assertTrue(shows("Waiting for its source to come back"), "and why")
                settled(); save("states-failed-$form")

                downloads.server.failing.clear()
                downloads.server.holds["ronin"] = CompletableDeferred()
                runOnIdle { app.downloadOrManage(downloads.ronin) }
                await("under way", { app.library.downloads().map { it.state } }) { app.library.downloads().single().state == DownloadState.DOWNLOADING && has("Downloading") }
                settled(); save("states-downloading-$form")
                onAllNodes(hasContentDescription("Downloading"))[0].performClick()
                await("its sheet") { has("Pause, What has arrived is kept") && has("Cancel download") }
                settled(); save("states-downloading-sheet-$form")
                onNodeWithContentDescription("Pause, What has arrived is kept").performClick()
                await("paused") { has("Continue") }
                runOnIdle { app.offlineOpen = false }
                await("the button says so") { has("Download paused") }
                settled(); save("states-paused-$form")

                downloads.server.release()
                onNodeWithContentDescription("Download paused").performClick()
                await("here") { app.library.downloads().single().state == DownloadState.COMPLETED && has("Downloaded") }
                assertFalse(app.offlineOpen, "one tap went on with it")
                settled(); save("states-downloaded-$form")
                val button = onNodeWithContentDescription("Downloaded").fetchSemanticsNode().boundsInRoot
                onNodeWithContentDescription("Downloaded").performClick()
                await("its sheet") { has("Play from this device") && has("Remove from this device") }
                settled(); save("states-downloaded-sheet-$form")
                onAllNodesWithText("Picking up where the download stopped.").fetchSemanticsNodes().firstOrNull()?.let { notice ->
                    assertFalse(notice.boundsInRoot.overlaps(onNode(hasTestTag(OFFLINE_SHEET)).fetchSemanticsNode().boundsInRoot), "$form: a notice is not over the sheet")
                }
                val sheet = onNode(hasTestTag(OFFLINE_SHEET)).fetchSemanticsNode().boundsInRoot
                if (size.form == dev.reflux.design.FormFactor.DESKTOP) {
                    assertTrue(abs(sheet.left - button.left) < 2f || sheet.right >= size.width - 20f, "$form: beneath its button ($button), not in a corner ($sheet)")
                    assertTrue(sheet.top >= button.bottom || sheet.bottom <= button.top, "$form: and not over it")
                }
                onNodeWithContentDescription("Remove from this device", substring = true).performClick()
                await("the question") { shows("Only the copy goes.") }
                settled(); save("states-remove-$form")
                onNodeWithText("Remove").performClick()
                await("gone, and not downloaded again") { app.library.downloads().isEmpty() && !app.offlineOpen && onAllNodes(hasContentDescription("Download")).fetchSemanticsNodes().isNotEmpty() }
            }
        }
    }

    /** B-322: a copy another profile keeps too stays on the device when it is removed from the title's page. */
    @Test
    fun removingFromTheTitlesPageLeavesWhatAnotherKeeps() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val library = downloads.world.library
            runBlocking { downloads.offline.enqueue(downloads.offline.planFor(listOf(downloads.ronin))) }
            await("the copy") { library.downloads().singleOrNull()?.state == DownloadState.COMPLETED }
            val id = library.downloads().single().id
            val main = library.activeProfile()
            val sam = library.createProfile("Sam")!!
            library.switchProfile(sam); library.keepDownload(id); library.switchProfile(main)
            runOnIdle { app.invalidate(); app.navigator.open(Destination.Details(downloads.ronin)) }
            await("the page") { has("Downloaded") }
            onNodeWithContentDescription("Downloaded").performClick()
            await("the sheet") { shows("Also kept by Sam") }
            onNodeWithContentDescription("Remove from this device", substring = true).performClick()
            await("the question") { shows("Sam keeps it too, so the file stays on this device.") }
            onNodeWithText("Remove").performClick()
            await("let go of") { library.downloadKeepers(id).size == 1 }
            assertTrue(library.downloads().any { it.id == id }, "the file stays for Sam")
        }
    }

    /** Item 38: keeping what is being watched is at the head of the page, beside the settings, smaller than what it was, and does what it did. */
    @Test
    fun keepingWhatIsWatchedIsBesideTheSettings() {
        for (size in listOf(ReviewSize.PHONE, ReviewSize.SMALL_TABLET, ReviewSize.DESKTOP, ReviewSize.TELEVISION)) {
            val downloads = DownloadsWorld()
            screen(downloads.world, if (size.television) downloads.tvPlatform() else downloads.platform, width = size.width, height = size.height, density = size.density) { app ->
                awaitText("Recently Added")
                with(downloads) { begin(app) }
                val version = app.library.versions(downloads.ronin).first().version
                app.library.stopped(downloads.ronin, 40 * 60_000L, version.stream.durationMs, version)
                runBlocking { downloads.offline.enqueue(downloads.offline.planFor(listOf(downloads.episode(1, 1)))) }
                runOnIdle { app.invalidate(); app.go(Destination.Downloads) }
                val keep = hasContentDescription("Keep what you're watching") or hasText("Keep what you're watching")
                await("it on the page") { onAllNodes(keep).fetchSemanticsNodes().isNotEmpty() && has("Select downloads") }
                settled(); save("downloads-keep-${size.name.lowercase()}")
                val at = onNode(keep).fetchSemanticsNode().boundsInRoot
                val settings = onNodeWithContentDescription("Download settings").fetchSemanticsNode().boundsInRoot
                assertEquals(settings.center.y, at.center.y, 2f, "$size: in the same line")
                val name = onNode(hasText("Downloads") and androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).fetchSemanticsNode().boundsInRoot
                assertTrue(name.height < 60f * size.density && !name.overlaps(at), "$size: the page's name is one line, clear of it ($name)")
                val profile = onAllNodesWithContentDescription("Profile", substring = true).fetchSemanticsNodes().map { it.boundsInRoot }
                assertTrue(profile.none { it.overlaps(settings) || it.overlaps(at) }, "$size: and the profile's button is over neither")
                assertTrue(at.right <= settings.left && settings.left - at.right <= 24f * size.density, "$size: beside it ($at, $settings)")
                if (size == ReviewSize.PHONE) {
                    // Opened from Profile there is a way back above it, and the line has the whole width.
                    runOnIdle { app.go(Destination.Profiles); app.navigator.nest(Destination.Downloads) }
                    await("the page again, in its place") { runCatching { onNodeWithContentDescription("Download settings").fetchSemanticsNode().boundsInRoot.right > size.width - 24f }.getOrDefault(false) }
                    settled(); save("downloads-keep-phone-back")
                    val back = onNodeWithContentDescription("Back").fetchSemanticsNode().boundsInRoot
                    assertTrue(onNode(keep).fetchSemanticsNode().boundsInRoot.top >= back.bottom - 1f, "beneath the way back")
                }
                onNode(keep).performClick()
                await("what it would keep") { shows("Ready to keep") && shows("Ronin") }
                settled(); save("downloads-keep-sheet-${size.name.lowercase()}")
            }
        }
    }

    /** Item 39: while choosing, the lines are the page's own, posters and all, with their boxes in one column at the left. */
    @Test
    fun choosingKeepsThePageAsItIsWithABoxAtTheLeft() {
        for (size in listOf(ReviewSize.PHONE, ReviewSize.SMALL_TABLET, ReviewSize.DESKTOP, ReviewSize.TELEVISION)) {
            val downloads = DownloadsWorld()
            screen(downloads.world, if (size.television) downloads.tvPlatform() else downloads.platform, width = size.width, height = size.height, density = size.density) { app ->
                awaitText("Recently Added")
                with(downloads) { begin(app) }
                runBlocking { downloads.offline.enqueue(downloads.offline.planFor(listOf(downloads.ronin, downloads.episode(1, 1), downloads.episode(1, 2)))) }
                await("kept") { app.library.downloads().count { it.state == DownloadState.COMPLETED } == 3 }
                runOnIdle { app.go(Destination.Downloads) }
                await("the page") { has("Select downloads") && shows("Ronin") }
                fun at(text: String) = onAllNodes(hasText(text), useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
                val titles = at("Ronin")
                onNodeWithContentDescription("Select downloads").performClick()
                await("choosing") { has("Stop selecting") }
                onNodeWithContentDescription("Ronin, 1998").performClick()
                await("one chosen") { shows("1 selected") }
                settled(); save("downloads-choosing-${size.name.lowercase()}")
                val boxes = onAllNodes(androidx.compose.ui.test.SemanticsMatcher("a box") { it.config.getOrNull(SemanticsProperties.ToggleableState) != null }).fetchSemanticsNodes().map { it.boundsInRoot }
                assertTrue(boxes.size >= 2, "$size: $boxes")
                assertEquals(1, boxes.map { it.left }.distinct().size, "$size: every line begins at the same place: $boxes")
                // The box and its gap are all that is added before what the page shows: its poster and then its name.
                assertEquals(titles.left + 36f * size.density, at("Ronin").left, 4f * size.density, "$size: the name stays behind its poster")
            }
        }
    }
}
