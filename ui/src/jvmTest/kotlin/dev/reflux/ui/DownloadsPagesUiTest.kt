package dev.reflux.ui

import dev.reflux.ui.state.SettingsCategory
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.reflux.core.model.MediaId
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.offline.FinishedPolicy
import dev.reflux.library.activeProfile
import dev.reflux.library.createProfile
import dev.reflux.library.downloadKeepers
import dev.reflux.library.downloads
import dev.reflux.library.finishedPolicy
import dev.reflux.library.keepDownload
import dev.reflux.library.nextEpisodesRule
import dev.reflux.library.profiles
import dev.reflux.library.setAutomaticLimitBytes
import dev.reflux.library.setGuestEnabled
import dev.reflux.library.setSourceForGuests
import dev.reflux.library.setSourceHidden
import dev.reflux.library.startGuest
import dev.reflux.library.switchProfile
import dev.reflux.library.waitingDownloads
import dev.reflux.ui.components.DOWNLOAD_RING
import dev.reflux.ui.components.arcTarget
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * The Downloads page of Phase 4 (DOWN-02 to DOWN-12) from the viewer's side: the sign in the navigation, the queue, what waits and
 * why, what did not finish, versions and seasons, what happens to watched copies, the next episodes, and, as a gate, that a profile
 * sees only the copies it may. Rendered by the toolkit on a computer; no device.
 */
@OptIn(ExperimentalTestApi::class)
class DownloadsPagesUiTest {
    private fun DesktopComposeUiTest.shows(text: String) = onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.has(description: String) = onAllNodesWithContentDescription(description, substring = true).fetchSemanticsNodes().isNotEmpty()

    /** Everything on the screen that can be read or is spoken. */
    private fun DesktopComposeUiTest.words(): List<String> = onAllNodes(SemanticsMatcher("anything") { true }, useUnmergedTree = true).fetchSemanticsNodes().flatMap { node ->
        node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
            listOfNotNull(node.config.getOrNull(SemanticsProperties.StateDescription))
    }

    private fun DesktopComposeUiTest.says(text: String) = words().any { text in it }

    private fun DesktopComposeUiTest.signState(): String = onNode(destination("Downloads")).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription).orEmpty()

    /** As a viewer opens a profile: the library switches, the app reads who is there, and the page is read again. */
    private fun DesktopComposeUiTest.becomes(app: dev.reflux.ui.state.AppState, id: dev.reflux.core.model.ProfileId) {
        runOnIdle { app.library.switchProfile(id) }
        runBlocking { app.loadProfiles() }
        runOnIdle { app.invalidate(); app.go(Destination.Downloads) }
        waitForIdle()
    }

    private fun DownloadsWorld.keep(items: List<MediaId>) = runBlocking { items.forEach { offline.enqueue(offline.planFor(listOf(it))) } }

    private fun DownloadsWorld.all(state: DownloadState) = world.library.downloads().all { it.state == state }

    // DOWN-02 -------------------------------------------------------------------------------

    @Test
    fun theNavigationNamesRunningFailedAndIdle() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            assertEquals("", signState(), "nothing says anything while idle")

            downloads.server.holds["ronin"] = CompletableDeferred()
            downloads.keep(listOf(downloads.ronin))
            await("the running state, with how far") { signState().startsWith("Downloading") && "percent" in signState() }
            assertTrue(has("Downloads, downloading") || signState().isNotEmpty())
            downloads.server.release()
            await("idle again") { downloads.all(DownloadState.COMPLETED) && signState() == "" }

            downloads.server.failing += "slow-horses-1-3"
            downloads.keep(listOf(downloads.episode(1, 3)))
            await("the failure said") { signState().contains("did not finish") }
            onNode(destination("Downloads")).performClick()
            awaitText("Didn't finish")
            runOnIdle { app.navigator.show(Destination.Home) }
            await("the mark gone once Downloads was opened") { signState() == "" }
        }
    }

    /** B-319: the ring is round the icon, in the icon's own place, and the names beside it stay in one line, in every form of the navigation. */
    @Test
    fun theRingIsRoundTheIconAndMovesNothing() {
        val forms = listOf("sidebar" to (1440 to 900), "wide" to (1920 to 1080), "tablet" to (1280 to 800), "rail" to (960 to 600))
        for ((form, size) in forms) for (shrunk in if (form == "rail") listOf(false) else listOf(false, true)) {
            val downloads = DownloadsWorld()
            screen(downloads.world, downloads.platform, width = size.first, height = size.second) { app ->
                awaitText("Recently Added")
                with(downloads) { begin(app) }
                if (shrunk) runOnIdle { app.toggleNavigationCollapsed() }
                waitForIdle(); mainClock.advanceTimeBy(600); waitForIdle()
                fun row(name: String) = onNode(destination(name)).fetchSemanticsNode().boundsInRoot
                fun label(name: String) = onAllNodes(hasText(name), useUnmergedTree = true).fetchSemanticsNodes().map { it.boundsInRoot }.firstOrNull { row(name).overlaps(it) }
                val before = row("Downloads") to label("Downloads")
                downloads.server.holds["ronin"] = CompletableDeferred()
                downloads.keep(listOf(downloads.ronin))
                await("the ring") { onAllNodes(hasTestTag(DOWNLOAD_RING), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
                waitForIdle(); mainClock.advanceTimeBy(600); waitForIdle()
                val ring = onNode(hasTestTag(DOWNLOAD_RING), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
                save("downloads-ring-$form${if (shrunk) "-shrunk" else ""}")
                assertEquals(before, row("Downloads") to label("Downloads"), "$form: nothing moves for it")
                val name = label("Downloads")
                if (form == "rail") {
                    assertEquals(row("Downloads").center.x, ring.center.x, 0.6f, "$form: over the name, in the middle")
                } else {
                    // The icon's place: 14 dp into the row, 20 dp across, in the middle of its height.
                    assertEquals(row("Downloads").left + 24f, ring.center.x, 0.6f, "$form, shrunk $shrunk: the ring's middle is the icon's")
                    assertEquals(row("Downloads").center.y, ring.center.y, 0.6f, "$form, shrunk $shrunk")
                    if (!shrunk) assertEquals(label("Sources")!!.left, name!!.left, 0.6f, "$form: the names begin in one line")
                }
                downloads.server.release()
            }
        }
    }

    @Test
    fun theArcStepsWithMotionReducedAndGlidesOtherwise() {
        assertEquals(0.3f, arcTarget(0.3f, reduced = false))
        assertEquals(0.25f, arcTarget(0.3f, reduced = true))
        assertEquals(0.625f, arcTarget(0.66f, reduced = true))
        assertEquals(0.25f, arcTarget(null, reduced = false), "a size not known is a fixed short arc, never a turning one")
    }

    // DOWN-04 -------------------------------------------------------------------------------

    @Test
    fun theQueueIsPausedResumedRetriedAndArrangedWithoutDragging() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform, height = 1400) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val library = downloads.world.library
            downloads.server.holds["ronin"] = CompletableDeferred()
            val (e1, e2, e3) = listOf(downloads.episode(1, 1), downloads.episode(1, 2), downloads.episode(1, 3))
            downloads.keep(listOf(downloads.ronin))
            await("the film under way") { library.downloads().any { it.state == DownloadState.DOWNLOADING } }
            downloads.keep(listOf(e1, e2, e3))
            runOnIdle { app.go(Destination.Downloads) }
            await("the queue") { shows("Waiting") && has("Move Slow Horses, S1 · E1") }
            fun order() = library.waitingDownloads().map { it.itemId }
            assertEquals(listOf(e1, e2, e3), order())
            onNodeWithContentDescription("Move Slow Horses, S1 · E1 · Good News About Hell down in the queue").performScrollTo().performClick()
            await("one step down") { order() == listOf(e2, e1, e3) }
            onNodeWithContentDescription("Move Slow Horses, S1 · E3 · In Perpetuity to the front of the queue").performScrollTo().performClick()
            await("to the front") { order() == listOf(e3, e2, e1) }
            // The order is the viewer's now and is read again, as after a restart.
            runOnIdle { app.invalidate() }
            assertEquals(listOf(e3, e2, e1), order())

            onNodeWithText("Pause all").performScrollTo().performClick()
            await("all paused") { library.downloads().all { it.state == DownloadState.PAUSED } }
            await("the way to resume") { shows("Resume all") }
            onNodeWithText("Resume all").performScrollTo().performClick()
            await("none paused") { library.downloads().none { it.state == DownloadState.PAUSED } }
            downloads.server.release()
            await("all kept") { downloads.all(DownloadState.COMPLETED) }
        }
    }

    @Test
    fun whatTheViewerAskedForComesBeforeWhatRefluxAskedFor() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform, height = 1400) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val library = downloads.world.library
            downloads.server.holds["ronin"] = CompletableDeferred()
            downloads.keep(listOf(downloads.ronin))
            await("the film under way") { library.downloads().any { it.state == DownloadState.DOWNLOADING } }
            runBlocking { downloads.offline.enqueue(downloads.offline.planFor(listOf(downloads.episode(1, 1))), automatic = true) }
            downloads.keep(listOf(downloads.episode(1, 2)))
            assertEquals(listOf(downloads.episode(1, 2), downloads.episode(1, 1)), library.waitingDownloads().map { it.itemId })
            runOnIdle { app.go(Destination.Downloads) }
            await("both lines") { shows("Half Loop") && shows("Good News About Hell") && shows("Kept ready by Reflux") }
            val manual = onNodeWithText("Half Loop", substring = true).fetchSemanticsNode().boundsInRoot.top
            val automatic = onNodeWithText("Good News About Hell", substring = true).fetchSemanticsNode().boundsInRoot.top
            assertTrue(manual < automatic, "the copy asked for by hand is listed first")
            downloads.server.release()
        }
    }

    @Test
    fun aFailureSaysWhatToDoAndRetryAllTriesAgain() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            downloads.server.failing += "slow-horses-1-3"
            downloads.keep(listOf(downloads.episode(1, 3)))
            runOnIdle { app.go(Destination.Downloads) }
            await("the failure") { shows("Didn't finish") && shows("Waiting for its source to come back") }
            assertTrue(shows("Connect its source, or wait for it to come back."), "what to do")
            assertTrue(shows("tries again by itself"), "and whether Reflux will")
            downloads.server.failing.clear()
            onNodeWithText("Retry all that stopped").performClick()
            await("kept") { downloads.all(DownloadState.COMPLETED) }
        }
    }

    @Test
    fun aCopyThatWaitsSaysWhatItWaitsFor() {
        val downloads = DownloadsWorld()
        val metered = dev.reflux.library.Offline(
            downloads.world.library, RoomyStore(dev.reflux.library.FileDownloadStore(java.nio.file.Files.createTempDirectory("reflux-metered").toFile().also { it.deleteOnExit() })),
            downloads.server.transport, downloads.world.registry::resolve, { testDevice }, listOf("en"), downloads.world.registry::register, kotlinx.coroutines.Dispatchers.Default,
            conditions = { dev.reflux.core.offline.DeviceConditions(unmetered = false) },
        )
        screen(downloads.world, FakePlatform(offline = metered)) { app ->
            awaitText("Recently Added")
            runOnIdle { app.start(); metered.start(app.scope) }
            runBlocking { metered.enqueue(metered.planFor(listOf(downloads.episode(1, 1))), automatic = true) }
            runOnIdle { app.go(Destination.Downloads) }
            await("the reason, in words") { shows("Waiting for a network that isn't metered") }
            assertTrue(downloads.world.library.downloads().single().state == DownloadState.QUEUED, "and nothing was copied")
        }
    }

    /** B-310: "Download paused" alone made a stop by Android look like the viewer's own pause. */
    @Test
    fun aCopyTheSystemPausedSaysSoAndOneTheViewerPausedDoesNot() {
        val downloads = DownloadsWorld()
        downloads.server.holds["ronin"] = kotlinx.coroutines.CompletableDeferred()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            downloads.keep(listOf(downloads.ronin))
            val id = app.library.downloads().single().id
            runOnIdle { app.go(Destination.Downloads) }
            await("the copy under way") { downloads.all(DownloadState.DOWNLOADING) }
            runBlocking { downloads.offline.systemStopped() }
            await("who paused it, and that it goes on") { shows("Paused by the system, continues where it stopped") }
            assertTrue(!shows("Download paused"))

            runBlocking { downloads.offline.resume(id) }
            await("the copy under way again") { downloads.all(DownloadState.DOWNLOADING) }
            runBlocking { downloads.offline.pause(id) }
            await("the viewer's own pause") { shows("Download paused") }
            assertTrue(!shows("Paused by the system"))
            downloads.server.release()
        }
    }

    // DOWN-06, DOWN-07 ----------------------------------------------------------------------

    @Test
    fun twoVersionsAreOneWorkAndOneGoesAlone() {
        val downloads = DownloadsWorld(twoFilmVersions = true)
        screen(downloads.world, downloads.platform, height = 1100) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val library = downloads.world.library
            val origins = library.versions(downloads.ronin).map { it.version }.filter { it.location.sourceId == downloads.server.descriptor.id }
            assertEquals(2, origins.size)
            runBlocking {
                val plan = downloads.offline.planFor(listOf(downloads.ronin))
                origins.forEach { version -> downloads.offline.enqueue(plan.copy(downloads = plan.downloads.map { it.copy(version = version) })) }
            }
            await("both kept", { library.downloads().map { it.state to it.failure } }) { library.downloads().count { it.state == DownloadState.COMPLETED } == 2 }
            runOnIdle { app.go(Destination.Downloads) }
            await("one work, two versions") { shows("2 versions") }
            assertEquals(1, onAllNodesWithText("Ronin, 1998", substring = true).fetchSemanticsNodes().size, "named once")
            assertTrue(has("Options for the 4K version of Ronin, 1998") && has("Options for the 1080p version of Ronin, 1998"), "by quality, not by file")
            askToRemoveCopy("the 4K version of Ronin, 1998")
            await("the question") { shows("Only the copy goes") }
            onNodeWithText("Remove").performClick()
            await("one version left") { library.downloads().size == 1 && library.downloads().single().state == DownloadState.COMPLETED }
            assertTrue(library.versions(downloads.ronin).any { it.locality == dev.reflux.core.source.SourceLocality.DEVICE }, "and it still plays")
        }
    }

    @Test
    fun aShowIsKeptBySeasonAndASeasonGoesWithItsStatedSize() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform, height = 1400) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val library = downloads.world.library
            downloads.keep(listOf(downloads.episode(1, 1), downloads.episode(1, 2), downloads.episode(1, 3), downloads.episode(2, 1), downloads.episode(2, 2)))
            await("five kept") { library.downloads().count { it.state == DownloadState.COMPLETED } == 5 }
            runOnIdle { app.go(Destination.Downloads) }
            await("seasons") { shows("Season 1") && shows("Season 2") }
            assertEquals(1, onAllNodesWithText("Slow Horses").fetchSemanticsNodes().size, "one card for the show")
            assertTrue(shows("3 of 4 kept"), "a season partly kept says how many of how many")
            assertTrue(shows("2 kept"), "a season kept whole says so")
            val season = library.downloads().filter { it.itemId in (1..3).map { n -> downloads.episode(1, n) } }
            val stated = dev.reflux.ui.state.Formatting.size(season.sumOf { it.totalBytes ?: it.bytesDownloaded })
            onNodeWithContentDescription("Remove Season 1 of Slow Horses from this device").performScrollTo().performClick()
            await("the question, with the size it frees") { shows("That frees $stated") }
            onNodeWithText("Remove season").performClick()
            await("only the season goes") { library.downloads().size == 2 && library.downloads().all { it.itemId in listOf(downloads.episode(2, 1), downloads.episode(2, 2)) } }
        }
    }

    // DOWN-08 -------------------------------------------------------------------------------

    @Test
    fun nextEpisodesAreOffUntilSwitchedOnAndTheNumberIsTheShows() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform, height = 1400) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val library = downloads.world.library
            downloads.keep(listOf(downloads.episode(1, 1)))
            await("kept") { downloads.all(DownloadState.COMPLETED) }
            assertEquals(null, library.nextEpisodesRule(downloads.show), "never switched on")
            openSettings(app, SettingsCategory.DOWNLOADS)
            await("the switch, in the show's name") { has("Keep what's next in Slow Horses ready") || shows("Keep what's next in Slow Horses ready") }
            assertEquals(1, library.downloads().size, "nothing was downloaded for a show that was never switched on")
            onNodeWithText("Keep what's next in Slow Horses ready", substring = true).performScrollTo().performClick()
            await("on, three ahead") { library.nextEpisodesRule(downloads.show) == 3 && shows("3 ahead") }
            onNodeWithContentDescription("Keep more ready for Slow Horses", substring = true).performScrollTo().performClick()
            await("four") { library.nextEpisodesRule(downloads.show) == 4 }
            onNodeWithText("Keep what's next in Slow Horses ready", substring = true).performScrollTo().performClick()
            await("off again") { library.nextEpisodesRule(downloads.show) == null }
        }
    }

    @Test
    fun whenTheLimitEndsTheRuleThePageSaysSo() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform, height = 1400) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val library = downloads.world.library
            downloads.keep(listOf(downloads.episode(1, 1)))
            await("kept") { downloads.all(DownloadState.COMPLETED) }
            library.setAutomaticLimitBytes(1)
            openSettings(app, SettingsCategory.DOWNLOADS)
            await("the rule") { shows("Keep what's next in Slow Horses ready") }
            onNodeWithText("Keep what's next in Slow Horses ready", substring = true).performScrollTo().performClick()
            await("which limit it was") { shows("the limit for automatic downloads is reached") }
        }
    }

    // DOWN-09 -------------------------------------------------------------------------------

    @Test
    fun watchedCopiesAreOfferedOnlyWhenTheViewerAsksAndNothingGoesByDefault() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform, height = 1400) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val library = downloads.world.library
            val (e1, e2) = downloads.episode(1, 1) to downloads.episode(1, 2)
            downloads.keep(listOf(e1, e2))
            await("kept") { library.downloads().count { it.state == DownloadState.COMPLETED } == 2 }
            library.setWatched(e1, true)
            library.progress(e2, 600_000, 3_300_000)
            openSettings(app, SettingsCategory.DOWNLOADS)
            await("the choice") { shows("When you've watched a copy") }
            assertEquals(FinishedPolicy.KEEP, library.finishedPolicy())
            runOnIdle { app.go(Destination.Downloads) }
            await("the page") { shows("On this device") }
            assertFalse(shows("You have watched these"), "by default nothing is offered or removed")
            openSettings(app, SettingsCategory.DOWNLOADS)
            await("the choice again") { shows("Ask me") }
            onNodeWithText("Ask me", substring = true).performScrollTo().performClick()
            await("chosen") { library.finishedPolicy() == FinishedPolicy.ASK }
            runOnIdle { app.go(Destination.Downloads) }
            await("the offer is a page element, with a size") { shows("You have watched these to the end") }
            assertTrue(has("Remove Slow Horses, S1 · E1 · Good News About Hell, watched, from this device"))
            assertFalse(has("Remove Slow Horses, S1 · E2 · Half Loop, watched"), "a part-watched copy is never offered")
            openSettings(app, SettingsCategory.DOWNLOADS)
            await("the last choice") { shows("Remove after watching") }
            onNodeWithText("Remove after watching", substring = true).performScrollTo().performClick()
            await("chosen too") { library.finishedPolicy() == FinishedPolicy.REMOVE }
            runOnIdle { app.go(Destination.Downloads) }
            await("chosen to go, with a way back") { shows("Chosen to be removed") }
            assertEquals(2, library.downloads().size, "nothing was removed yet")
            onNodeWithContentDescription("Keep Slow Horses, S1 · E1 · Good News About Hell on this device").performScrollTo().performClick()
            await("kept after all") { !shows("Chosen to be removed") }
            assertEquals(2, library.downloads().size)
        }
    }

    // DOWN-12 -------------------------------------------------------------------------------

    @Test
    fun offlineIsExplainedAndTheRoomIsAccountedByFilmShowAndSource() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform, height = 1400) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            downloads.keep(listOf(downloads.ronin, downloads.episode(1, 1)))
            await("kept") { downloads.world.library.downloads().count { it.state == DownloadState.COMPLETED } == 2 }
            openSettings(app, SettingsCategory.DOWNLOADS)
            await("the explanation") { shows("Copies on this device play without their source or a network") }
            await("the room") { shows("Films kept") && shows("Shows kept") && shows("From Living Room") }
            runOnIdle { app.go(Destination.Downloads) }
            await("the copies") { shows("Good News About Hell") }
            // "On this device" lists exactly the works with a finished copy.
            assertTrue(shows("Ronin") && shows("Good News About Hell") && !shows("Half Loop"))
        }
    }

    // Isolation (PROF-03) -------------------------------------------------------------------

    @Test
    fun aProfileNeverSeesAnotherProfilesPrivateCopyAndKeepsASharedOneToo() {
        val downloads = DownloadsWorld()
        val sam = downloads.world.library.createProfile("Sam")
        screen(downloads.world, downloads.platform, height = 1400) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val library = downloads.world.library
            val alex = library.activeProfile()
            downloads.keep(listOf(downloads.ronin, downloads.episode(1, 1)))
            await("kept") { library.downloads().count { it.state == DownloadState.COMPLETED } == 2 }
            runOnIdle { app.invalidate(); app.go(Destination.Downloads) }
            await("alex's page") { has("Options for Ronin, 1998") }
            onNodeWithContentDescription("Options for Ronin, 1998").performScrollTo().performClick()
            await("the choice of privacy, in its menu") { has("Make private") }
            onNodeWithContentDescription("Make private").performClick()
            await("private") { library.downloads().first { it.itemId == downloads.ronin }.isPrivate }

            becomes(app, sam)
            await("Sam's page") { shows("Good News About Hell") && shows("Keep it too") }
            val seen = words()
            assertTrue(seen.none { "Ronin" in it }, "another profile's private copy is nowhere on the page, read or spoken: ${seen.filter { "Ronin" in it }}")
            assertFalse(shows("2 on this device"), "nor counted: ${seen.filter { "on this device" in it }}")
            // The shared copy can be kept too; then it stays when the first profile lets go.
            onNodeWithContentDescription("Keep Slow Horses", substring = true).performScrollTo().performClick()
            val shared = library.downloads().first { it.itemId == downloads.episode(1, 1) }.id
            await("both keep it") { library.downloadKeepers(shared).size == 2 }

            becomes(app, alex)
            await("Alex's page says who else keeps it") { shows("Also kept by Sam") }
            askToRemoveCopy("Slow Horses, S1 · E1 · Good News About Hell")
            await("the question says the file stays") { shows("Sam keeps it too, so the file stays") }
            onNodeWithText("Remove").performClick()
            await("only the keeping went") { library.downloadKeepers(shared).size == 1 }
            assertTrue(library.downloads().any { it.id == shared }, "the file stays for the one who keeps it")
            assertEquals(2, library.profiles().size)
        }
    }

    @Test
    fun aHiddenSourcesCopyIsNotOnTheProfilesPage() {
        val downloads = DownloadsWorld()
        val sam = downloads.world.library.createProfile("Sam")
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val library = downloads.world.library
            downloads.keep(listOf(downloads.ronin, downloads.episode(1, 1)))
            await("kept") { library.downloads().count { it.state == DownloadState.COMPLETED } == 2 }
            assertTrue(library.setSourceHidden(downloads.server.descriptor.id, sam, true))
            becomes(app, sam)
            await("an empty page") { shows("Nothing is downloaded") }
            val seen = words()
            assertTrue(seen.none { "Ronin" in it || "Slow Horses" in it || "Living Room" in it }, "nothing of the hidden source, read or spoken: $seen")
        }
    }

    @Test
    fun aGuestSeesOnlyGuestSourceCopiesAndCannotKeep() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val library = downloads.world.library
            downloads.keep(listOf(downloads.ronin, downloads.episode(1, 1)))
            await("kept") { library.downloads().count { it.state == DownloadState.COMPLETED } == 2 }
            val copy = library.downloads().first().id
            library.setGuestEnabled(true)
            // The source is not open to guests: the guest sees none of it.
            val owner = library.activeProfile()
            val guest = library.startGuest()
            assertTrue(guest != null)
            becomes(app, guest!!)
            await("an empty page") { shows("Nothing is downloaded") }
            assertTrue(words().none { "Ronin" in it || "Slow Horses" in it }, "no copy of a source closed to guests")
            // Opened to guests, its copies are seen, and nothing can be kept, removed or made private.
            becomes(app, owner)
            library.setSourceForGuests(downloads.server.descriptor.id, true)
            becomes(app, library.startGuest()!!)
            await("the guest's page") { shows("Ronin") && shows("A guest can watch") }
            assertFalse(library.keepDownload(copy), "a guest keeps nothing")
            assertFalse(has("from this device") || has("Options for") || has("Select downloads") || has("Make ") || shows("Keep it too") || shows("Pause all") || shows("When you've watched"), "no control that keeps or removes: ${words()}")
        }
    }

    @Test
    fun theArcIsNotTheOnlyMarkOfAnUnfinishedCopy() {
        assertNotEquals(arcTarget(0.5f, false), arcTarget(null, false))
    }
}
