package dev.reflux.ui

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import dev.reflux.ui.screens.DETAILS_SHEET
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.input.Key
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.StableIds
import dev.reflux.core.offline.DownloadFailure
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.AudioStream
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoStream
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.DownloadableSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.source.SourceUnavailableException
import dev.reflux.library.DownloadException
import dev.reflux.library.DownloadReceiver
import dev.reflux.library.DownloadTransport
import dev.reflux.library.DownloadStore
import dev.reflux.core.offline.StorageSnapshot
import dev.reflux.library.FileDownloadStore
import dev.reflux.library.Offline
import dev.reflux.library.downloads
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.releaseDownload
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val MINUTE = 60_000L

/** A server with a film and a show in two seasons, handing out its files; transfers can be held or made to fail. */
internal class ShowServer(private val secondFilm: Boolean = false) : CatalogSource, DownloadableSource {
    var reachable = true
    val files = HashMap<String, ByteArray>()

    /** A transfer whose address contains the key waits half-way until the value completes. */
    val holds = HashMap<String, CompletableDeferred<Unit>>()

    /** With this, a transfer comes in pieces of this many bytes; what is called before each may wait, or move the clock. */
    var pieces: Pair<Int, suspend (Int) -> Unit>? = null

    /** Transfers whose address contains one of these find the source gone. */
    val failing = HashSet<String>()

    /** Lets every held transfer finish. */
    fun release() {
        holds.values.forEach { it.complete(Unit) }
        holds.clear()
    }

    override val descriptor = SourceDescriptor(
        StableIds.sourceId("server", "living-room"), "server", "Living Room", SourceLocality.LOCAL_NETWORK,
        setOf(SourceCapability.PROVIDES_CATALOG, SourceCapability.DOWNLOAD),
    )

    private fun stream(minutes: Long) = StreamInfo(Container.MATROSKA, VideoStream(VideoCodec.H264, 1920, 1080, 8), listOf(AudioStream(AudioCodec.AAC, 2, "eng")), durationMs = minutes * MINUTE)

    private fun file(path: String, megabytes: Int, minutes: Long, parsed: ParsedMedia, more: List<CatalogVersion> = emptyList()): CatalogEntry {
        files["server://$path"] = ByteArray(64 * 1024) { it.toByte() }
        // The catalog says what the file weighs; the stand-in content is small so that tests are quick.
        return CatalogEntry(parsed, listOf(CatalogVersion(path, megabytes * 1024L * 1024, 1, stream(minutes))) + more)
    }

    private val titles = listOf("Good News About Hell", "Half Loop", "In Perpetuity", "The You You Are")
    private val entries = listOf(file("items/ronin", 4_300, 122, ParsedMedia(ParsedKind.MOVIE, "Ronin", 1998), if (secondFilm) listOf(CatalogVersion("items/ronin-4k", 9_000L * 1024 * 1024, 1, StreamInfo(Container.MATROSKA, VideoStream(VideoCodec.HEVC, 3840, 2160, 10), listOf(AudioStream(AudioCodec.AAC, 2, "eng")), durationMs = 122 * MINUTE)).also { files["server://items/ronin-4k"] = ByteArray(64 * 1024) { i -> i.toByte() } }) else emptyList())) +
        titles.mapIndexed { index, title -> file("items/slow-horses-1-${index + 1}", 1_200, 55, ParsedMedia(ParsedKind.EPISODE, "Slow Horses", season = 1, episode = index + 1, episodeTitle = title)) } +
        (1..2).map { number -> file("items/slow-horses-2-$number", 1_300, 50, ParsedMedia(ParsedKind.EPISODE, "Slow Horses", season = 2, episode = number, episodeTitle = "Second $number")) }

    override suspend fun availability() = if (reachable) Availability.AVAILABLE else Availability.UNAVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("server://$path")
    override suspend fun downloadTarget(path: String) = playbackTarget(path)
    override fun catalog(): Flow<CatalogEntry> = if (reachable) entries.asFlow() else flow { throw SourceUnavailableException(descriptor.id) }

    val transport = object : DownloadTransport {
        override suspend fun fetch(target: PlaybackTarget, offset: Long, receiver: DownloadReceiver) {
            if (failing.any { it in target.uri }) throw DownloadException(DownloadFailure.SOURCE_UNAVAILABLE)
            val bytes = files.getValue(target.uri)
            receiver.started(0, bytes.size.toLong())
            pieces?.let { (size, arrived) ->
                val piece = ByteArray(size)
                repeat(bytes.size / size) { arrived(it); receiver.bytes(piece, size) }
                return
            }
            receiver.bytes(bytes, bytes.size / 2)
            holds.entries.firstOrNull { it.key in target.uri }?.value?.await()
            receiver.bytes(bytes, bytes.size / 2)
        }
    }
}

/** The populated library, the server beside it, and Smart Offline over both. */
internal class DownloadsWorld(twoFilmVersions: Boolean = false, /** Folders to choose from, as on a computer; without them the choice is not offered. */ folders: List<dev.reflux.library.FolderSuggestion>? = null) {
    val world = populated()
    val server = ShowServer(twoFilmVersions)
    val directory: java.io.File = Files.createTempDirectory("reflux-ui-downloads").toFile().also { it.deleteOnExit() }
    val offline = Offline(
        world.library, RoomyStore(FileDownloadStore(directory, folders = folders != null)), server.transport, world.registry::resolve, { testDevice }, listOf("en"),
        world.registry::register, Dispatchers.Default, suggestFolders = { folders.orEmpty() },
    )
    val platform = FakePlatform(offline = offline)
    fun tvPlatform() = FakePlatform(television = true, offline = offline)

    init {
        world.library.addSource(server, "living-room")
        world.registry.register(server)
        runBlocking { world.pipeline.refresh() }
    }

    val show: MediaId get() = world.library.shows().first { it.item.title == "Slow Horses" }.item.id
    fun season(number: Int): MediaId = world.library.showDetail(show)!!.seasons.single { it.season.number == number }.season.id
    fun episode(season: Int, number: Int): MediaId =
        world.library.showDetail(show)!!.seasons.single { it.season.number == season }.episodes[number - 1].item.id
    val ronin: MediaId get() = world.library.movies().first { it.item.title == "Ronin" }.item.id

    @OptIn(ExperimentalTestApi::class)
    fun DesktopComposeUiTest.begin(app: AppState) {
        runOnIdle {
            app.start()
            offline.start(app.scope)
        }
        waitForIdle()
    }
}

/**
 * Smart Offline from the user's side: an episode from its row or its own page, a whole season beside its tabs,
 * a show that is only as kept as its episodes, and the Downloads page with every copy and what can be done about it.
 */
@OptIn(ExperimentalTestApi::class)
class DownloadsUiTest {
    /** The navigation's way to Downloads says that something is downloading, as its name or as its state. */
    private fun DesktopComposeUiTest.downloadingSaid() = onAllNodes(destination("Downloads")).fetchSemanticsNodes().any { node ->
        node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.StateDescription)?.startsWith("Downloading") == true ||
            node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription).orEmpty().any { "downloading" in it }
    }

    private fun DesktopComposeUiTest.shows(text: String) = onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.has(description: String) = onAllNodesWithContentDescription(description, substring = true).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.focused() = onAllNodes(isFocused()).fetchSemanticsNodes().map { node ->
        node.config.filter { it.key.name == "ContentDescription" || it.key.name == "Text" }.joinToString { "${it.key.name}=${it.value}" }
    }

    @Test
    fun anEpisodeIsKeptFromItsRowOrItsOwnPageAndTheShowIsNotCalledDownloaded() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val watched = downloads.world.library.watchState(downloads.episode(1, 2))
            runOnIdle { app.navigator.open(Destination.Details(downloads.show)) }
            await("a mark beside the episodes, and the season's action") { has("Download S1 · E1") && has("Download S1 · E2") && shows("Download season") }
            save("downloads-show-before")

            // From the row: one tap keeps this episode alone, with no sheet to confirm.
            onNodeWithContentDescription("Download S1 · E2", substring = true).performScrollTo().performClick()
            assertFalse(app.offlineOpen, "no sheet to confirm")
            await("the episode to be kept", { focused() }) { has("S1 · E2 · Half Loop is on this device") }

            // One episode is not the show.
            await("the show's own line") { shows("1 of 6 episodes on this device") }
            assertFalse(has("Downloaded"), "the show is not downloaded because one episode is")
            assertTrue(has("Download"))
            await("the season to say how much of it is") { shows("1 of 4 episodes on this device") }
            save("downloads-show-one-episode")

            // From an episode's own page: the same action as a film's.
            runOnIdle { app.navigator.open(Destination.Details(downloads.episode(1, 3))) }
            awaitText("All episodes")
            await("the action") { onAllNodesWithContentDescription("Download").fetchSemanticsNodes().isNotEmpty() }
            onNodeWithContentDescription("Download").performClick()
            assertFalse(app.offlineOpen, "one tap, no sheet")
            await("the copy to be here") { onAllNodesWithContentDescription("Downloaded").fetchSemanticsNodes().isNotEmpty() && shows("On this device") }
            save("downloads-episode-page")

            // Downloading watched nothing and moved nothing.
            assertEquals(watched, downloads.world.library.watchState(downloads.episode(1, 2)))
            assertEquals(2, app.library.downloads().count { it.state == DownloadState.COMPLETED })
        }
    }

    @Test
    fun aWholeSeasonIsKeptAndTheShowSaysHowMuchOfItIs() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            val pilot = downloads.episode(1, 1)
            runOnIdle {
                val version = app.library.versions(pilot).single().version
                app.library.stopped(pilot, 20 * MINUTE, version.stream.durationMs, version)
                app.invalidate()
            }
            val before = (1..4).associateWith { app.library.watchState(downloads.episode(1, it)) }
            // The pilot is kept already.
            runBlocking { downloads.offline.enqueue(downloads.offline.planFor(listOf(pilot))) }
            await("the pilot to be kept") { app.library.downloads().singleOrNull()?.state == DownloadState.COMPLETED }

            runOnIdle { app.navigator.open(Destination.Details(downloads.show)) }
            awaitText("Download season")
            await("the season's line") { shows("1 of 4 episodes on this device") }
            // A season only partly kept: one tap fetches the rest, with no sheet.
            onNodeWithText("Download season").performScrollTo().performClick()
            assertFalse(app.offlineOpen, "no sheet to confirm")
            await("the season to be kept") { shows("Season on this device") }
            assertEquals(4, app.library.downloads().size, "nothing was downloaded twice")

            // Four of six episodes is not the show.
            await("the show's own line") { shows("4 of 6 episodes on this device") }
            assertFalse(has("Downloaded"))
            save("downloads-season-kept")

            // The other season, and then the show is on the device.
            onNodeWithText("Season 2").performScrollTo().performClick()
            await("the second season") { shows("Download season") }
            onNodeWithText("Download season").performScrollTo().performClick()
            await("the show to be kept") { shows("All 6 episodes on this device") && onAllNodesWithContentDescription("Downloaded").fetchSemanticsNodes().isNotEmpty() }
            save("downloads-show-kept")

            // A season goes the same way, once, and takes nothing that was watched with it.
            onNodeWithText("Season 1").performScrollTo().performClick()
            await("the first season") { shows("Season on this device") }
            onNodeWithText("Season on this device").performScrollTo().performClick()
            awaitText("Remove all from this device")
            onNodeWithText("Remove all from this device").performClick()
            await("the question") { shows("Remove these 4 episodes from this device?") }
            onNodeWithText("Remove all").performClick()
            await("the season's copies to be gone") { app.library.downloads().size == 2 }
            assertEquals(before, (1..4).associateWith { app.library.watchState(downloads.episode(1, it)) })
            assertEquals(6, app.library.showDetail(downloads.show)!!.seasons.sumOf { it.episodes.size }, "every episode stays in the library")
        }
    }

    /**
     * M1: the page was reported blank at times, then fine again. A read of it that failed left nothing on the page until a
     * download's next change read it again. Here the storage behind the downloads cannot be asked (a drive that went away):
     * the page says so and offers to try again, and once storage answers, trying again shows the page.
     */
    @Test
    fun aPageThatCannotBeReadSaysSoAndTriesAgain() {
        val world = populated()
        val directory = Files.createTempDirectory("reflux-ui-downloads-flaky").toFile().also { it.deleteOnExit() }
        var storageGone = true
        val store = object : DownloadStore by RoomyStore(FileDownloadStore(directory)) {
            override fun storage(): StorageSnapshot {
                if (storageGone) throw java.io.IOException("the drive went away")
                return StorageSnapshot(freeBytes = 400_000_000_000, totalBytes = 500_000_000_000)
            }
        }
        val offline = Offline(world.library, store, ShowServer().transport, world.registry::resolve, { testDevice }, listOf("en"), world.registry::register, Dispatchers.Default)
        screen(world, FakePlatform(offline = offline)) { app ->
            awaitText("Recently Added")
            onNode(destination("Downloads")).performClick()
            awaitText("Downloads couldn't be read just now.")
            assertTrue(onAllNodesWithText("Try again").fetchSemanticsNodes().isNotEmpty(), "a way to read it again")
            save("downloads-page-unreadable")

            storageGone = false
            onNodeWithText("Try again").performClick()
            awaitText("Nothing is downloaded")
            awaitText("Use Download on a movie, an episode, or a season to keep it on this device and watch it without its source.")
            assertTrue(onAllNodesWithText("Downloads couldn't be read just now.").fetchSemanticsNodes().isEmpty())
        }
    }

    @Test
    fun theDownloadsPageListsEveryCopyWithWhatCanBeDoneAboutIt() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }

            // Reached from the navigation, as a page of its own; empty, it says how to fill it.
            onNode(destination("Downloads")).performClick()
            awaitText("Nothing is downloaded")
            awaitText("Use Download on a movie, an episode, or a season to keep it on this device and watch it without its source.")
            assertEquals(Destination.Downloads, app.navigator.current)
            save("downloads-page-empty")

            // A film on its way, an episode that will not come, and an episode that does.
            downloads.server.holds["ronin"] = CompletableDeferred()
            downloads.server.failing += "slow-horses-1-3"
            runBlocking {
                with(downloads.offline) {
                    enqueue(planFor(listOf(downloads.ronin)))
                    enqueue(planFor(listOf(downloads.episode(1, 3))))
                    enqueue(planFor(listOf(downloads.episode(1, 1))))
                }
            }
            await("the film under way") { shows("Downloading") && downloadingSaid() && onAllNodesWithContentDescription("Pause the download of Ronin, 1998").fetchSemanticsNodes().isNotEmpty() }
            // The size is the catalogue's until the server has answered with the file's own (B-372): that it does is what is waited for.
            await("which version, how large, and from where") { shows("1080p  ·  64 KB  ·  from Living Room") }
            save("downloads-page-active")

            // Paused, it waits, and the others go ahead.
            onNodeWithContentDescription("Pause the download of Ronin, 1998").performClick()
            await("the episodes to have their turn") { shows("Download paused") && shows("Didn't finish") && shows("On this device") }
            assertTrue(shows("Waiting for its source to come back"))
            assertTrue(shows("Good News About Hell"), "an episode is named by its show, number, and title")
            save("downloads-page-states")

            // Tried again once its source hands it out.
            downloads.server.failing.clear()
            onNodeWithContentDescription("Try the download of Slow Horses, S1 · E3 · In Perpetuity again").performClick()
            await("the episode to be kept") { app.library.downloads().count { it.state == DownloadState.COMPLETED } == 2 }
            await("nothing left that did not finish") { !shows("Didn't finish") }

            // Continued, the film finishes from where it was.
            downloads.server.release()
            onNodeWithContentDescription("Continue the download of Ronin, 1998").performClick()
            await("every copy to be here") { app.library.downloads().all { it.state == DownloadState.COMPLETED } && !shows("Downloading") && shows("3 on this device") }
            assertTrue(shows("3 on this device"))
            save("downloads-page-kept")

            // Removing asks once, and takes only the copy.
            askToRemoveCopy("Ronin, 1998")
            await("the question") { shows("Only the copy goes.") }
            assertTrue(onAllNodes(SemanticsMatcher("a question that says itself") { it.config.getOrNull(SemanticsProperties.PaneTitle) == "Remove Ronin, 1998 from this device?" }).fetchSemanticsNodes().isNotEmpty())
            onNodeWithText("Remove").performClick()
            await("the copy to be gone") { app.library.downloads().size == 2 }
            assertTrue(app.library.movies().any { it.item.id == downloads.ronin })
            // The page has let its line go before the next one is selected (the lines below it move up).
            await("its line to be gone") { !shows("Ronin") }
            waitForIdle()

            // A line leads to its work's page; Back comes back here.
            onNode(hasText("Good News About Hell", substring = true) and hasClickAction()).performClick()
            awaitText("All episodes")
            assertEquals(Destination.Details(downloads.episode(1, 1)), app.navigator.current)
            app.navigator.back()
            awaitText("Downloads")
            // Selecting Downloads again from a work's page goes back to the top of Downloads.
            await("the page to be read again") { shows("Good News About Hell") }
            onNode(hasText("Good News About Hell", substring = true) and hasClickAction()).performClick()
            awaitText("All episodes")
            onNode(destination("Downloads")).performClick()
            await("the top of Downloads") { app.navigator.current == Destination.Downloads && app.navigator.path == listOf(Destination.Home, Destination.Downloads) }
        }
    }

    /** B-367: the page's own two are level with its name, choosing is on the line beneath, and that holds at every width. */
    @Test
    fun theHeadOfThePageIsTwoLinesAtEveryWidth() {
        for ((width, height) in listOf(412 to 915, 800 to 1280, 960 to 600, 1280 to 800, 1920 to 1080)) {
            val downloads = DownloadsWorld()
            screen(downloads.world, downloads.platform, width = width, height = height) { app ->
                awaitText("Recently Added")
                with(downloads) { begin(app) }
                runBlocking { with(downloads.offline) { enqueue(planFor(listOf(downloads.ronin))) } }
                await("the copy") { app.library.downloads().any { it.state == DownloadState.COMPLETED } }
                runOnIdle { app.navigator.show(Destination.Downloads) }
                await("$width: the head") { has("Select downloads") && has("Download settings") }
                fun at(name: String) = onNodeWithContentDescription(name).fetchSemanticsNode().boundsInRoot
                val name = onAllNodes(hasText("Downloads") and androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.Heading)).fetchSemanticsNodes().single().boundsInRoot
                val settings = at("Download settings")
                val select = at("Select downloads")
                assertTrue(settings.center.y in name.top..name.bottom && settings.left >= name.left, "$width: level with the name: $settings beside $name")
                assertTrue(select.top >= name.bottom && select.top >= settings.center.y, "$width: on the line beneath: $select under $name")
                assertTrue(select.right <= width && settings.right <= width, "$width: on the page")
            }
        }
    }

    @Test
    fun itFitsUnderAThumb() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform, width = 412, height = 915) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            runOnIdle { app.navigator.open(Destination.Details(downloads.show)) }
            await("the season's action") { shows("Download season") }
            // The season's action beneath its choice of season, the button at the end of each row, all within the screen.
            val season = onNodeWithText("Download season").performScrollTo().fetchSemanticsNode().boundsInRoot
            assertTrue(season.left >= 0f && season.right <= 412f, "within the screen: $season")
            // An episode's download is in the sheet its button opens (DETAIL-04): the button and the action are both within the screen and a thumb's size.
            await("the episodes' buttons") { has("More for 1. Good News About Hell") }
            val mark = onNodeWithContentDescription("More for 1. Good News About Hell").performScrollTo().fetchSemanticsNode().boundsInRoot
            assertTrue(mark.left >= 0f && mark.right <= 412f && mark.width >= 48f && mark.height >= 48f, "within the screen: $mark")
            onNodeWithContentDescription("More for 1. Good News About Hell").performClick()
            await("the episode's sheet") { onAllNodes(hasTestTag(DETAILS_SHEET)).fetchSemanticsNodes().isNotEmpty() }
            val keep = onNode(hasAnyAncestor(hasTestTag(DETAILS_SHEET)) and hasContentDescription("Download")).fetchSemanticsNode().boundsInRoot
            assertTrue(keep.left >= 0f && keep.right <= 412f && keep.height >= 48f, "the download action within the screen: $keep")
            // One tap on it keeps the episode, with no sheet over the page.
            onNode(hasAnyAncestor(hasTestTag(DETAILS_SHEET)) and hasContentDescription("Download")).performSemanticsAction(SemanticsActions.OnClick)
            await("the episode to be kept") { app.library.downloads().any { it.state == DownloadState.COMPLETED } }
            assertFalse(app.offlineOpen, "no sheet to confirm")
            save("downloads-phone-show")
            await("the season's action again") { shows("Download season") }
            onNodeWithText("Download season").performScrollTo().performTouchInput { click() }
            await("the season to be kept", { "${app.library.downloads().map { it.state to it.failure }}, the sheet open ${app.offlineOpen}, at ${app.navigator.current}" }) { app.library.downloads().count { it.state == DownloadState.COMPLETED } == 4 }

            // The page, from the top of a section: on a phone, through the utility area's one entry at the top right.
            runOnIdle { app.navigator.show(Destination.Home) }
            await("the way to the downloads") { has("Profile and settings") }
            onNodeWithContentDescription("Profile and settings", substring = true).performTouchInput { click() }
            awaitText("Downloads")
            onNodeWithText("Downloads").performScrollTo().performTouchInput { click() }
            awaitText("On this device")
            val remove = onNodeWithContentDescription("Options for Slow Horses, S1 · E1 · Good News About Hell").fetchSemanticsNode().boundsInRoot
            assertTrue(remove.right <= 412f, "the action is on the screen: $remove")
            save("downloads-phone-page")
        }
    }

    /**
     * M2: a show's episodes are gathered under it, the show named once with how many and how much; each episode is its number and
     * name, its buttons still saying the show. A film, and a show's one episode, stay lines of their own. The heading is no stop
     * for a remote: Down goes from one episode to the next.
     */
    @Test
    fun aShowsEpisodesAreGatheredUnderTheShowAndAFilmStandsAlone() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            runBlocking {
                with(downloads.offline) {
                    enqueue(planFor(listOf(downloads.ronin)))
                    enqueue(planFor((1..3).map { downloads.episode(1, it) }))
                }
            }
            await("all four kept") { app.library.downloads().count { it.state == DownloadState.COMPLETED } == 4 }
            runOnIdle { app.invalidate() }
            onNode(destination("Downloads")).performClick()
            await("the show's heading") { shows("3 episodes") }
            assertEquals(1, onAllNodesWithText("Slow Horses").fetchSemanticsNodes().size, "the show is named once")
            for (name in listOf("S1 · E1 · Good News About Hell", "S1 · E2 · Half Loop", "S1 · E3 · In Perpetuity")) assertTrue(shows(name), "$name, by its number and name")
            assertTrue(onAllNodesWithContentDescription("Options for Slow Horses, S1 · E2 · Half Loop").fetchSemanticsNodes().isNotEmpty(), "its button still says the show")
            assertTrue(shows("Ronin"), "the film, a line of its own")
            val heading = onNodeWithText("Slow Horses").fetchSemanticsNode().boundsInRoot
            val first = onNodeWithText("S1 · E1 · Good News About Hell").fetchSemanticsNode().boundsInRoot
            assertTrue(first.top > heading.bottom, "the episodes beneath their show")
            save("downloads-page-grouped")
        }
        // One episode of a show stays a line of its own, with the show's name, and no heading.
        val single = DownloadsWorld()
        screen(single.world, single.platform) { app ->
            awaitText("Recently Added")
            with(single) { begin(app) }
            runBlocking { single.offline.enqueue(single.offline.planFor(listOf(single.episode(1, 2)))) }
            await("kept") { app.library.downloads().singleOrNull()?.state == DownloadState.COMPLETED }
            runOnIdle { app.invalidate() }
            onNode(destination("Downloads")).performClick()
            awaitText("On this device")
            assertTrue(shows("Slow Horses") && shows("S1 · E2 · Half Loop"))
            assertFalse(shows("episodes"), "no heading over a single line")
        }
    }

    @Test
    fun aRemoteReachesEveryDownloadControlAndFocusComesBack() {
        val downloads = DownloadsWorld()
        television(downloads.world, downloads.tvPlatform()) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            runOnIdle { app.navigator.open(Destination.Details(downloads.show)) }
            await("focus on the page", { focused() }) { onAllNodes(isFocused()).fetchSemanticsNodes().isNotEmpty() && has("Download S1 · E1") }

            // Down to the pilot's row, then a step to the right to its mark.
            var steps = 0
            while (onAllNodes(isFocused() and hasText("Good News About Hell", substring = true)).fetchSemanticsNodes().isEmpty() && steps++ < 8) remote(app, Key.ARROW_DOWN)
            await("focus on the pilot", { focused() }) { onAllNodes(isFocused() and hasText("Good News About Hell", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.ARROW_RIGHT)
            await("focus on its mark", { focused() }) { onAllNodes(isFocused() and hasContentDescription("Download S1 · E1", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            // The mark's focus never sits on the episode's picture, title, or text.
            val row = onNode(hasText("Good News About Hell", substring = true) and hasClickAction()).fetchSemanticsNode().boundsInRoot
            val mark = onNodeWithContentDescription("Download S1 · E1", substring = true).fetchSemanticsNode().boundsInRoot
            assertTrue(mark.left - row.right >= 20f, "a gap for the focus ring between $row and $mark")
            assertTrue(mark.top >= row.top - 1f && mark.bottom <= row.bottom + 1f, "beside the row, not over another: $mark by $row")
            save("downloads-tv-mark")

            // OK keeps it at once, with no sheet, and focus stays on the mark.
            downloads.server.holds["slow-horses-1-1"] = CompletableDeferred()
            remote(app, Key.DPAD_CENTER)
            assertFalse(app.offlineOpen, "no sheet to confirm")
            await("focus back on the mark while it downloads", { focused() }) {
                onAllNodes(isFocused() and hasContentDescription("Downloading S1 · E1", substring = true)).fetchSemanticsNodes().isNotEmpty()
            }
            save("downloads-tv-downloading")
            downloads.server.release()
            await("the pilot to be kept", { focused() }) { onAllNodes(isFocused() and hasContentDescription("is on this device", substring = true)).fetchSemanticsNodes().isNotEmpty() }

            // Up from anywhere in the first episode is the season's choice, with its action beside it; down again is the episode,
            // and its mark a step to the right.
            remote(app, Key.ARROW_UP)
            await("focus on a season's tab", { focused() }) { onAllNodes(isFocused() and hasText("Season ", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.ARROW_DOWN)
            await("focus on the pilot again", { focused() }) { onAllNodes(isFocused() and hasText("Good News About Hell", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.ARROW_RIGHT)
            await("focus on the mark again", { focused() }) { onAllNodes(isFocused() and hasContentDescription("is on this device", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.ARROW_UP)
            await("focus on a season's tab", { focused() }) { onAllNodes(isFocused() and hasText("Season ", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            // Right of the seasons, on their line, is the season's action.
            // Focus entering the row rests on the season that is chosen (DETAIL-05), and the tabs after it are to its right.
            steps = 0
            while (onAllNodes(isFocused() and hasText("Download season")).fetchSemanticsNodes().isEmpty() && steps++ < 4) remote(app, Key.ARROW_RIGHT)
            await("focus on the season's action", { focused() }) { onAllNodes(isFocused() and hasText("Download season")).fetchSemanticsNodes().isNotEmpty() }
            save("downloads-tv-season")
            // OK keeps the rest of the season at once; the action stays focused and says the season is kept.
            remote(app, Key.DPAD_CENTER)
            assertFalse(app.offlineOpen, "no sheet to confirm")
            await("the season to be kept", { focused() }) { app.library.downloads().count { it.state == DownloadState.COMPLETED } == 4 }
            await("focus on the season's action", { focused() }) { onAllNodes(isFocused() and hasText("Season on this device")).fetchSemanticsNodes().isNotEmpty() }

            // The Downloads page starts on its first copy; its actions are a step to the right.
            runOnIdle { app.navigator.open(Destination.Downloads) }
            await("focus on the copy", { focused() }) { onAllNodes(isFocused() and hasText("Good News About Hell", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.ARROW_RIGHT)
            await("focus on Play", { focused() }) { onAllNodes(isFocused() and hasContentDescription("Play Slow Horses", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            val line = onNode(hasText("Good News About Hell", substring = true) and hasClickAction()).fetchSemanticsNode().boundsInRoot
            val removal = onNodeWithContentDescription("Play Slow Horses, S1 · E1 · Good News About Hell").fetchSemanticsNode().boundsInRoot
            assertTrue(removal.left - line.right >= 20f, "a gap for the focus ring between $line and $removal")
            save("downloads-tv-page")
            // One further is its menu, whose last line removes it.
            remote(app, Key.ARROW_RIGHT)
            await("focus on its options", { focused() }) { onAllNodes(isFocused() and hasContentDescription("Options for", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.DPAD_CENTER)
            await("focus in the menu", { focused() }) { onAllNodes(isFocused() and hasContentDescription("Play")).fetchSemanticsNodes().isNotEmpty() }
            save("downloads-tv-menu")
            var down = 0
            while (onAllNodes(isFocused() and hasContentDescription("Remove from this device")).fetchSemanticsNodes().isEmpty() && down++ < 10) remote(app, Key.ARROW_DOWN)
            // Asked, focus is on keeping it: one press too many does not remove it.
            remote(app, Key.DPAD_CENTER)
            await("focus on Keep", { focused() }) { onAllNodes(isFocused() and hasText("Keep")).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.ARROW_LEFT)
            await("focus on Remove", { focused() }) { onAllNodes(isFocused() and hasText("Remove")).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.DPAD_CENTER)
            await("the copy to be gone") { app.library.downloads().size == 3 }
            // Focus goes to the copy after it, not off the page.
            await("focus on the next copy", { focused() }) { onAllNodes(isFocused() and hasText("Half Loop", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            // Downloads is a destination: Back goes to the navigation first, then Home.
            remote(app, Key.BACK)
            await("the navigation, on Downloads") { onAllNodes(isFocused() and destination("Downloads")).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.BACK)
            await("home") { app.navigator.current == Destination.Home }
        }
    }

    /**
     * Back on a television's destination puts focus on the navigation; a page that then gains a new first line (a
     * removal finishing a moment later, as on CI run 43821371836) does not pull focus back into the page. Before the
     * fix the television's start rule treated focus on the navigation as unplaced and moved it to the new first line.
     */
    @Test
    fun focusTheViewerPutOnTheNavigationStaysWhenThePageGainsANewFirstLine() {
        val downloads = DownloadsWorld()
        television(downloads.world, downloads.tvPlatform()) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            runBlocking { downloads.offline.enqueue(downloads.offline.planFor(listOf(downloads.episode(1, 1), downloads.episode(1, 2)))) }
            await("two copies") { app.library.downloads().count { it.state == DownloadState.COMPLETED } == 2 }
            runOnIdle { app.navigator.open(Destination.Downloads) }
            await("focus on the first copy", { focused() }) { onAllNodes(isFocused() and hasText("Good News About Hell", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.BACK)
            await("the navigation, on Downloads") { onAllNodes(isFocused() and destination("Downloads")).fetchSemanticsNodes().isNotEmpty() }
            // The first copy goes while the viewer is on the navigation: the page's first line is now another.
            val first = app.library.downloads().single { it.itemId == downloads.episode(1, 1) }.id
            runOnIdle { app.releaseDownload(first) }
            await("the copy to be gone") { app.library.downloads().size == 1 }
            await("the next copy to be the page's first line") {
                onAllNodesWithText("Half Loop", substring = true).fetchSemanticsNodes().isNotEmpty() &&
                    onAllNodesWithText("Good News About Hell", substring = true).fetchSemanticsNodes().isEmpty()
            }
            // Longer than the television's patience for placing focus (30 frames): focus stays where the viewer put it.
            val moved = runCatching {
                waitUntil(timeoutMillis = 3_000) { onAllNodes(isFocused() and destination("Downloads")).fetchSemanticsNodes().isEmpty() }
            }.isSuccess
            assertFalse(moved, "focus left the navigation for the page: ${focused()}")
        }
    }

    @Test
    fun aRemoteRemovesACopyFromTheSheetWithoutLosingFocus() {
        val downloads = DownloadsWorld()
        television(downloads.world, downloads.tvPlatform()) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            runBlocking { downloads.offline.enqueue(downloads.offline.planFor(listOf(downloads.episode(1, 1)))) }
            await("the pilot to be kept") { app.library.downloads().singleOrNull()?.state == DownloadState.COMPLETED }
            runOnIdle { app.navigator.open(Destination.Details(downloads.show)) }
            await("focus on the page", { focused() }) { onAllNodes(isFocused()).fetchSemanticsNodes().isNotEmpty() && has("is on this device") }
            var steps = 0
            while (onAllNodes(isFocused() and hasText("Good News About Hell", substring = true)).fetchSemanticsNodes().isEmpty() && steps++ < 8) remote(app, Key.ARROW_DOWN)
            remote(app, Key.ARROW_RIGHT)
            await("focus on the kept mark", { focused() }) { onAllNodes(isFocused() and hasContentDescription("is on this device", substring = true)).fetchSemanticsNodes().isNotEmpty() }

            // The sheet is about the one copy: focus starts on playing it, and its removal is beneath.
            remote(app, Key.DPAD_CENTER)
            await("focus on Play", { focused() }) { onAllNodes(isFocused() and hasContentDescription("Play from this device")).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.ARROW_DOWN)
            await("focus on the removal", { focused() }) { onAllNodes(isFocused() and hasContentDescription("Remove from this device", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.DPAD_CENTER)
            // Asked, focus is on keeping it, inside the sheet; then on removing it.
            await("focus on Keep", { focused() }) { onAllNodes(isFocused() and hasText("Keep")).fetchSemanticsNodes().isNotEmpty() }
            save("downloads-tv-sheet-remove")
            remote(app, Key.ARROW_LEFT)
            await("focus on Remove", { focused() }) { onAllNodes(isFocused() and hasText("Remove")).fetchSemanticsNodes().isNotEmpty() }
            remote(app, Key.DPAD_CENTER)
            await("the copy to be gone") { app.library.downloads().isEmpty() && !app.offlineOpen }
            await("focus back on the mark", { focused() }) { onAllNodes(isFocused() and hasContentDescription("Download S1 · E1", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        }
    }
}
