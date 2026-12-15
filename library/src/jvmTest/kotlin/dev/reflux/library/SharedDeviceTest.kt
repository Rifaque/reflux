package dev.reflux.library

import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.model.Availability
import dev.reflux.core.model.Episode
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaItem
import dev.reflux.core.model.Season
import dev.reflux.core.model.ProfileId
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.StableIds
import dev.reflux.core.offline.Download
import dev.reflux.core.offline.DownloadFailure
import dev.reflux.core.offline.DownloadState
import dev.reflux.core.offline.FinishedPolicy
import dev.reflux.core.offline.QueueMove
import dev.reflux.core.offline.StorageSnapshot
import dev.reflux.core.offline.WaitReason
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.AudioStream
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.DisplayCapabilities
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.SubtitleFormat
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoDecoderSupport
import dev.reflux.core.playback.VideoStream
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.DownloadableSource
import dev.reflux.core.source.MediaSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.watch.SourceUpdate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.sql.DriverManager
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val MINUTE = 60_000L
private const val DAY = 24L * 60 * MINUTE
private const val SIZE = 2048

private val h264 = StreamInfo(
    Container.MATROSKA, VideoStream(VideoCodec.H264, 1920, 1080, 8), listOf(AudioStream(AudioCodec.AC3, 6, "eng")), durationMs = 100 * MINUTE,
)

/** A shelf every profile shares (a folder or a share), whose files can be copied to the device. */
private class HouseholdShelf(val key: String, private val films: List<Pair<String, Int>>, private val episodes: List<Triple<String, Int, Int>> = emptyList()) : CatalogSource, DownloadableSource {
    override val descriptor = SourceDescriptor(
        StableIds.sourceId("shelf", key), "shelf", key, SourceLocality.LOCAL_NETWORK,
        setOf(SourceCapability.PROVIDES_CATALOG, SourceCapability.DOWNLOAD),
    )
    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("shelf://$path")
    override suspend fun downloadTarget(path: String) = playbackTarget(path)
    override fun catalog(): Flow<CatalogEntry> = (
        films.map { (title, year) -> CatalogEntry(ParsedMedia(ParsedKind.MOVIE, title, year), listOf(CatalogVersion("$key/$title", SIZE.toLong(), 1, h264))) } +
            episodes.map { (show, season, episode) ->
                CatalogEntry(ParsedMedia(ParsedKind.EPISODE, show, 2022, season = season, episode = episode), listOf(CatalogVersion("$key/$show-$season-$episode", SIZE.toLong(), 1, h264)))
            }
        ).asFlow()
}

/** Serves the same bytes for anything, or fails the way it is told to. */
private class HouseholdBytes : DownloadTransport {
    var failure: DownloadFailure? = null
    override suspend fun fetch(target: PlaybackTarget, offset: Long, receiver: DownloadReceiver) {
        failure?.let { throw DownloadException(it) }
        val data = ByteArray(SIZE) { (target.uri.hashCode() + it).toByte() }
        receiver.started(0, data.size.toLong())
        receiver.bytes(data, data.size)
    }
}

/**
 * What a device shared by several people owes each of them (PROF-01 to PROF-03, PROF-10, DOWN-04 to DOWN-11), on a real library with
 * three profiles and a guest: what a profile hides does not exist for it in any reading, a guest starts empty and leaves nothing,
 * nothing of a guest is told to a server, a copy stays while any profile keeps it, and all of it survives a restart.
 */
class SharedDeviceTest {
    private val root: File = Files.createTempDirectory("reflux-shared").toFile()
    private val file: Path = root.toPath().resolve("library.db")
    private var clock = 1_790_000_000_000L
    private var library = Library(LibraryDatabase.open(file)) { clock }

    // Heat, Primer and the show Dark are on the shelf Sam does not see; Coherence and Arrival on the one guests see.
    private val secret = HouseholdShelf(
        "secret", listOf("Heat" to 1995, "Primer" to 2004),
        (1..6).map { Triple("Dark", 1, it) },
    )
    private val open = HouseholdShelf("open", listOf("Coherence" to 2013, "Arrival" to 2016))
    private val plain = HouseholdShelf("plain", listOf("Alien" to 1979), listOf(Triple("Severance", 1, 1), Triple("Severance", 1, 2)))
    private val shelves = listOf(secret, open, plain)
    private val hiddenTitles = setOf("Heat", "Primer", "Dark")
    private val alex = library.activeProfile()
    private var sam = ProfileId("unset")
    private var carol = ProfileId("unset")
    private val transport = HouseholdBytes()
    private val registered = HashMap<SourceId, MediaSource>()
    private val store = object : DownloadStore {
        private val files = FileDownloadStore(File(root, "downloads"))
        override fun available() = files.available()
        override fun uri(path: String) = files.uri(path)
        override fun length(path: String) = files.length(path)
        override fun open(path: String, offset: Long) = files.open(path, offset)
        override fun move(from: String, to: String) = files.move(from, to)
        override fun delete(path: String) = files.delete(path)
        override fun storage() = StorageSnapshot(freeBytes = 64L * 1024 * 1024 * 1024, totalBytes = 128L * 1024 * 1024 * 1024)
    }
    private val device = DeviceCapabilities(
        videoDecoders = listOf(VideoDecoderSupport(VideoCodec.H264, 3840, 2160, 8, hardware = true)),
        audioDecoders = AudioCodec.entries.toSet(),
        display = DisplayCapabilities(1920, 1080),
        containers = Container.entries.toSet(),
        subtitleFormats = SubtitleFormat.entries.toSet(),
    )

    @AfterTest
    fun cleanUp() {
        root.deleteRecursively()
    }

    private fun exists(path: String) = File(java.net.URI(store.uri(path))).exists()

    private suspend fun world() {
        for (shelf in shelves) {
            library.addSource(shelf, shelf.key)
            library.scan(shelf)
        }
        sam = library.createProfile("Sam")
        carol = library.createProfile("Carol")
        // Sam does not see the secret shelf; guests see the open one.
        assertTrue(library.setSourceHidden(secret.descriptor.id, sam, true))
        assertTrue(library.setSourceForGuests(open.descriptor.id, true))
        library.setGuestEnabled(true)
        // Alex has viewing of his own: a film begun, a favorite, a list, an episode of Dark watched.
        library.switchProfile(alex)
        val heat = film("Heat")
        library.stopped(heat, 30 * MINUTE, 100 * MINUTE, null)
        library.setFavorite(heat, true)
        library.createCollection("Alex's list").let { library.addToCollection(it.id, heat) }
        library.setProfileSetting("note", "alex")
        library.stopped(episode("Dark", 1), 100 * MINUTE, 100 * MINUTE, null)
        clock += MINUTE
    }

    private fun film(title: String): MediaId = library.movies().single { it.item.title == title }.item.id
    private fun show(title: String): MediaId = library.shows().single { it.item.title == title }.item.id
    private fun episode(show: String, number: Int): MediaId =
        library.showDetail(show(show))!!.seasons.flatMap { it.episodes }.single { (it.item as Episode).episodeNumber == number }.item.id

    private fun titleOf(item: MediaItem): String = when (item) {
        is Episode -> library.item(item.showId)?.title ?: item.title
        is Season -> library.item(item.showId)?.title ?: item.title
        else -> item.title
    }

    /** Every title each reading of the library gives the active profile, by reading: lists, counts, search, suggestions, continue, next episodes, recently added, downloads, Home. */
    private fun readings(): Map<String, Set<String>> {
        val reads = linkedMapOf<String, Set<String>>()
        fun titles(entries: List<LibraryEntry>) = entries.map { titleOf(it.item) }.toSet()
        reads["movies"] = titles(library.movies())
        reads["shows"] = titles(library.shows())
        reads["libraryWorks"] = library.libraryWorks().map { titleOf(it.entry.item) }.toSet()
        reads["recentlyAdded"] = titles(library.recentlyAdded(100))
        reads["continueWatching"] = titles(library.continueWatching(100))
        reads["nextEpisodes"] = library.continuations(100).flatMap { listOfNotNull(titleOf(it.entry.item), it.show?.item?.title) }.toSet()
        reads["watchNext"] = WatchNext.programs(library.continuations(100)).map { it.title }.toSet()
        reads["favorites"] = titles(library.favorites())
        reads["collections"] = library.userCollections().flatMap { titles(library.collectionEntries(it)) }.toSet()
        reads["franchises"] = library.franchises().flatMap { titles(library.collectionEntries(it)) }.toSet()
        for (query in listOf("heat", "primer", "dark", "coherence", "arrival", "alien", "severance", "s01e01", "h", "e")) reads["search:$query"] = titles(library.search(query))
        for (query in listOf("movies I haven't watched", "shows", "episodes", "watched movies", "favorites")) reads["smartSearch:$query"] = titles(library.smartSearch(query).results)
        val home = library.home()
        reads["home.featured"] = setOfNotNull(home.featured?.let { titleOf(it.item) })
        reads["home.suggestions"] = titles(home.suggestions)
        for (row in home.rows) reads["home:${row.id}"] = titles(row.entries)
        val diagnostics = library.diagnostics()
        reads["diagnostics.unmatched"] = titles(diagnostics.unmatched)
        reads["diagnostics.multipleVersions"] = titles(diagnostics.multipleVersions)
        reads["diagnostics.missingEpisodes"] = diagnostics.missingEpisodes.map { it.showTitle }.toSet()
        reads["downloads"] = library.visibleDownloads().mapNotNull { library.item(it.itemId)?.let(::titleOf) }.toSet()
        reads["keptWorks"] = library.keptWorks().mapNotNull { library.item(it.itemId)?.let(::titleOf) }.toSet()
        for (record in library.userSources()) {
            val counts = library.sourceContents(record.id)
            reads["source:${record.displayName}"] = setOf("${counts.movies} films ${counts.shows} shows")
            reads["source:${record.displayName}:movies"] = titles(library.movies(LibraryScope.OfSource(record.id)))
            reads["source:${record.displayName}:shows"] = titles(library.shows(LibraryScope.OfSource(record.id)))
        }
        for (show in library.shows()) {
            library.showDetail(show.item.id)?.let { detail -> reads["showDetail:${show.item.title}"] = detail.seasons.flatMap { s -> s.episodes.map { titleOf(it.item) } }.toSet() }
            reads["episodeVersionChoices:${show.item.title}"] = library.episodeVersionChoices(show.item.id).keys.mapNotNull { library.item(it)?.let(::titleOf) }.toSet()
        }
        return reads
    }

    private fun leaks(titles: Set<String>): Map<String, Set<String>> = readings().mapValues { (_, seen) -> seen intersect titles }.filterValues { it.isNotEmpty() }

    private fun counts(source: HouseholdShelf) = library.sourceContents(source.descriptor.id).let { it.movies to it.shows }

    // PROF-02 -------------------------------------------------------------------------------------

    @Test
    fun aSourceHiddenFromOneProfileIsNotThereForItInAnyReadingWhileTheOthersStillSeeIt() = runTest {
        world()
        for (profile in listOf(alex, carol)) {
            library.switchProfile(profile)
            val seen = readings()
            for (title in hiddenTitles) assertTrue(seen.values.any { title in it }, "$title is there for ${profile.value}")
            assertEquals(2 to 1, counts(secret), "its count is there for ${profile.value}")
            assertTrue("secret" in library.userSources().map { it.displayName })
        }
        library.switchProfile(sam)
        assertEquals(emptyMap(), leaks(hiddenTitles), "Sam sees nothing of the secret shelf, in any reading")
        assertEquals(0 to 0, counts(secret), "not even its count")
        assertEquals(setOf("open", "plain"), library.userSources().map { it.displayName }.toSet())
        val seen = readings()
        assertTrue("Alien" in seen.getValue("movies") && "Arrival" in seen.getValue("movies") && "Severance" in seen.getValue("shows"), "what is not hidden is there: $seen")
        assertEquals(emptyList(), library.libraryWorks().filter { it.entry.item.title in hiddenTitles })
    }

    @Test
    fun theViewFollowsTheProfileThroughSwitchesRescansAndChangesWithoutAStaleSearch() = runTest {
        world()
        fun searchesHeat() = library.search("heat").isNotEmpty()
        library.switchProfile(alex)
        assertTrue(searchesHeat())
        library.switchProfile(sam)
        assertFalse(searchesHeat(), "a search made for Alex is not kept for Sam")
        library.scan(secret)
        assertFalse(searchesHeat(), "a rescan of the hidden source shows it to nobody it is hidden from")
        assertEquals(emptyMap(), leaks(hiddenTitles))
        library.switchProfile(alex)
        assertTrue(searchesHeat())
        // Hiding and showing again for the active profile takes effect at once.
        assertTrue(library.setSourceHidden(secret.descriptor.id, alex, true))
        assertFalse(searchesHeat())
        assertEquals(emptyMap(), leaks(hiddenTitles))
        assertTrue(library.setSourceHidden(secret.descriptor.id, alex, false))
        assertTrue(searchesHeat())
        // A source taken away leaves no mark of having been hidden.
        library.removeSource(secret.descriptor.id)
        assertEquals(emptySet(), library.hiddenSources(sam))
    }

    @Test
    fun onlyAProfileThatManagesTheDeviceChoosesWhatOthersSee() = runTest {
        world()
        assertTrue(library.setProfileManages(sam, false))
        assertFalse(library.manages(sam))
        assertFalse(library.setSourceHidden(plain.descriptor.id, carol, true, by = sam), "Sam does not manage")
        assertFalse(library.setSourceForGuests(plain.descriptor.id, true, by = sam))
        assertFalse(library.setProfileManages(alex, false, by = sam))
        assertEquals(emptySet(), library.hiddenSources(carol))
        // The last that manages is never taken off.
        assertTrue(library.setProfileManages(carol, false))
        assertFalse(library.setProfileManages(alex, false), "somebody always manages")
        assertTrue(library.manages(alex))
        assertFalse(library.setSourceHidden(SourceId("nothing"), sam, true), "a source that is not there cannot be hidden")
    }

    // PROF-01 ------------------------------------------------------------------------------------

    @Test
    fun aGuestStartsEmptySeesOnlyWhatIsMarkedForGuestsAndNothingOfAnyoneElsesViewing() = runTest {
        world()
        val guest = assertNotNull(library.startGuest())
        assertEquals(guest, library.activeProfile())
        assertTrue(library.activeIsGuest())
        assertFalse(library.manages(guest), "a guest does not manage the device")
        assertFalse(library.setSourceForGuests(plain.descriptor.id, true, by = guest))
        val seen = readings()
        assertEquals(setOf("Coherence", "Arrival"), seen.getValue("movies"))
        assertEquals(emptySet(), seen.getValue("shows"))
        assertEquals(setOf("open"), library.userSources().map { it.displayName }.toSet())
        for (reading in listOf("continueWatching", "nextEpisodes", "watchNext", "favorites", "collections")) assertEquals(emptySet(), seen.getValue(reading), reading)
        assertEquals(emptyMap(), leaks(hiddenTitles + setOf("Alien", "Severance")))
        assertNull(library.watchState(film("Coherence")))
        assertNull(library.profileSetting("note"))
        assertEquals(emptyList(), library.userCollections())
        assertEquals(0 to 0, counts(plain))
        // Marking another source for guests shows it to the next guest.
        library.endGuest()
        assertTrue(library.setSourceForGuests(plain.descriptor.id, true))
        library.startGuest()
        assertTrue("Alien" in readings().getValue("movies"))
    }

    @Test
    fun startingAGuestNeedsGuestsToBeTurnedOnAndTurningThemOffErasesOne() = runTest {
        world()
        library.setGuestEnabled(false)
        assertNull(library.startGuest(), "off until the household turns it on")
        library.setGuestEnabled(true)
        val guest = assertNotNull(library.startGuest())
        library.setGuestEnabled(false)
        assertNull(library.guest())
        assertEquals(emptyMap(), rowsNaming(guest.value))
        assertEquals(alex, library.activeProfile())
        // A guest is not a profile that can be deleted or renamed away by the usual door.
        library.setGuestEnabled(true)
        val another = assertNotNull(library.startGuest())
        assertEquals(ProfileDeletion.Kept, library.deleteProfile(another, null, null))
    }

    @Test
    fun oneFunctionRemovesAGuestWhollyAndNoRowOfAnyTableNamesItAfterwards() = runTest {
        world()
        val guest = assertNotNull(library.startGuest())
        val coherence = film("Coherence")
        library.stopped(coherence, 20 * MINUTE, 100 * MINUTE, null)
        library.setFavorite(coherence, true)
        library.createCollection("Guest list").let { library.addToCollection(it.id, coherence) }
        library.setProfileSetting("note", "guest")
        library.setPreferredVersion(coherence, library.versions(coherence).first().version.id)
        assertTrue(rowsNaming(guest.value).isNotEmpty(), "the guest left rows while it was there: the check can see them")
        assertTrue(library.removeGuests())
        assertEquals(emptyMap(), rowsNaming(guest.value), "no row of any table names the guest")
        assertEquals(alex, library.activeProfile(), "the profile that was open before is open again")
        assertNull(library.guest())
        assertFalse(library.removeGuests(), "nothing is left to remove")
        assertEquals(30 * MINUTE, library.watchState(film("Heat"))?.positionMs)
        assertEquals("alex", library.profileSetting("note"))
        assertEquals(1, library.userCollections().size)
        assertNull(library.watchState(coherence), "a guest's place in a film is not Alex's")
    }

    @Test
    fun theNextStartRemovesAGuestWhoseVisitEndedWithTheProcess() = runTest {
        world()
        library.switchProfile(sam)
        val guest = assertNotNull(library.startGuest())
        library.stopped(film("Coherence"), 5 * MINUTE, 100 * MINUTE, null)
        library.setFavorite(film("Arrival"), true)
        assertTrue(rowsNaming(guest.value).isNotEmpty())
        // The process ends without the visit being ended: another start opens the same file.
        library = Library(LibraryDatabase.open(file)) { clock }
        assertEquals(emptyMap(), rowsNaming(guest.value), "no row of any table names the guest after a restart")
        assertNull(library.guest())
        assertEquals(sam, library.activeProfile(), "the profile open before the visit is open again")
        assertEquals(emptyMap(), leaks(hiddenTitles), "and Sam's view is Sam's")
    }

    @Test
    fun switchingProfileExposesNothingOfThePreviousOneInAnyReading() = runTest {
        world()
        val alexSaw = readings()
        assertTrue(alexSaw.getValue("continueWatching").isNotEmpty() && alexSaw.getValue("favorites").isNotEmpty() && alexSaw.getValue("collections").isNotEmpty())
        for (next in listOf(carol, sam)) {
            library.switchProfile(next)
            val seen = readings()
            for (reading in listOf("continueWatching", "nextEpisodes", "watchNext", "favorites", "collections", "home:continue", "home:favorites")) {
                assertEquals(emptySet(), seen[reading].orEmpty(), "$reading of ${next.value} holds nothing of Alex's viewing")
            }
            assertNull(library.watchState(film("Arrival")))
            assertNull(library.profileSetting("note"))
            assertFalse(library.isFavorite(film("Alien")))
        }
        library.switchProfile(alex)
        assertEquals(alexSaw, readings(), "and back: the first profile's own are there again")
    }

    @Test
    fun nothingOfAGuestsViewingIsToldToAServerOrAnythingLikeIt() = runTest {
        AccountServers.reset()
        AccountServers.movie("guest", "x", "Coherence", 2013)
        AccountServers.movie("alex", "x", "Coherence", 2013)
        world()
        val guestsServer = AccountServer("acct://home", "guest")
        val alexServer = AccountServer("acct://home", "alex")
        library.addSource(guestsServer, "")
        library.addSource(alexServer, "")
        val guest = assertNotNull(library.startGuest())
        // Each server is as much its profile's own as a source can be, and the guest's is one a guest sees, so that only the
        // rule for guests can be what stops the guest's playback from being told.
        library.queries.setSourceOwnership(null, null, guest.value, guestsServer.descriptor.id.value)
        library.queries.setSourceOwnership(null, null, alex.value, alexServer.descriptor.id.value)
        library.switchProfile(alex)
        assertTrue(library.setSourceForGuests(guestsServer.descriptor.id, true))
        library.scan(guestsServer)
        library.scan(alexServer)
        library.switchProfile(guest)
        assertFalse(library.mayTellServers(guest))
        assertTrue(library.mayTellServers(alex))
        val version = library.versions(film("Coherence")).single { it.version.location.sourceId == guestsServer.descriptor.id }.version

        // The playback reporter (WatchSync.kt, SyncingWatchReporter.sync): Alex's is told, the guest's is not.
        for ((profile, server, account) in listOf(Triple(guest, guestsServer, "guest"), Triple(alex, alexServer, "alex"))) {
            val reporter = SyncingWatchReporter(library, version, server, backgroundScope, profile)
            reporter.progress(version.itemId, 10 * MINUTE, 100 * MINUTE)
            reporter.stopped(version.itemId, 12 * MINUTE, 100 * MINUTE)
            runCurrent()
            if (profile == guest) assertEquals(emptyList(), AccountServers.told[account].orEmpty(), "the guest's playback is told to nobody")
            else assertTrue(AccountServers.told[account].orEmpty().isNotEmpty(), "the control: the same path tells for a profile that is not a guest")
        }
        AccountServers.told.clear()
        // Marking watched everywhere (WatchSync.kt, setWatchedEverywhere): the guest's server has a version of it and is not told.
        assertEquals(0, library.setWatchedEverywhere(film("Coherence"), true) { if (it == guestsServer.descriptor.id) guestsServer else null })
        assertEquals(emptyList(), AccountServers.told["guest"].orEmpty())
        // Delivering what a source has not heard of (WatchSync.kt, deliver): never for the guest, for Alex it is.
        val update = PendingSourceUpdate(version.location.path, SourceUpdate(played = true, positionMs = null), version.itemId)
        library.deliver(guestsServer, listOf(update), guest, clock)
        assertEquals(emptyList(), AccountServers.told["guest"].orEmpty())
        library.deliver(alexServer, listOf(update), alex, clock)
        assertTrue(AccountServers.told["alex"].orEmpty().isNotEmpty(), "the control for deliver")
        library.switchProfile(alex)
        AccountServers.told.clear()
        library.setWatchedEverywhere(film("Coherence"), false) { if (it == alexServer.descriptor.id) alexServer else null }
        assertTrue(AccountServers.told["alex"].orEmpty().isNotEmpty(), "the control for setWatchedEverywhere")
        AccountServers.reset()
    }

    // PROF-03: keepers and private copies --------------------------------------------------------

    private fun TestScope.offline(start: Boolean = true): Offline = Offline(
        library, store, transport, { id -> shelves.firstOrNull { it.descriptor.id == id } ?: registered[id] }, { device }, listOf("en"),
        { registered[it.descriptor.id] = it }, UnconfinedTestDispatcher(testScheduler),
    ).also { if (start) it.start(backgroundScope) }

    private fun TestScope.copyOf(offline: Offline, item: MediaId): Download {
        val queued = offline.enqueue(offline.planFor(listOf(item))).single()
        runCurrent()
        return assertNotNull(library.download(queued.id)).also { assertEquals(DownloadState.COMPLETED, it.state) }
    }

    @Test
    fun aFileStaysWhileAnotherProfileKeepsItAndGoesWithTheLastToLetGo() = runTest {
        world()
        val offline = offline()
        val made = copyOf(offline, film("Alien"))
        assertEquals(listOf(alex), library.downloadKeepers(made.id))
        library.switchProfile(carol)
        assertTrue(library.visibleDownloads().any { it.id == made.id }, "a copy of a shared source is Carol's to see")
        assertFalse(library.keptByActiveProfile(made.id))
        assertTrue(library.keepDownload(made.id))
        assertEquals(setOf(alex, carol), library.downloadKeepers(made.id).toSet())
        library.switchProfile(alex)
        assertEquals(Release.FILE_STAYS, offline.release(made.id))
        assertTrue(exists(made.path), "the file is still there")
        assertNotNull(library.download(made.id))
        assertEquals(listOf(carol), library.downloadKeepers(made.id))
        assertEquals(Release.NOT_KEPT, library.releaseDownload(made.id), "letting go twice does nothing")
        library.switchProfile(carol)
        assertEquals(DownloadState.COMPLETED, library.download(made.id)?.state)
        assertTrue(library.downloadsOf(film("Alien")).any { it.id == made.id })
        assertEquals(Release.FILE_GOES, offline.release(made.id))
        assertFalse(exists(made.path), "the last to let go takes the file")
        assertNull(library.download(made.id))
        assertEquals(emptyList(), library.downloadKeepers(made.id))
    }

    @Test
    fun aProfileThatIsRemovedLetsGoOfItsKeepingAndTakesOnlyWhatNobodyElseKept() = runTest {
        world()
        val offline = offline()
        library.switchProfile(sam)
        val own = copyOf(offline, film("Alien"))
        val shared = copyOf(offline, film("Arrival"))
        library.switchProfile(carol)
        assertTrue(library.keepDownload(shared.id))
        library.switchProfile(alex)
        assertEquals(listOf(own.id), library.profileDownloadIds(sam), "only the copy nobody else keeps goes with Sam")
        offline.remove(own.id)
        assertEquals(ProfileDeletion.Deleted, library.deleteProfile(sam, null, null))
        assertEquals(emptyMap(), rowsNaming(sam.value), "no table names the removed profile")
        assertEquals(listOf(carol), library.downloadKeepers(shared.id))
        assertTrue(exists(shared.path))
    }

    @Test
    fun aPrivateCopyIsNoOnesButItsKeepersAndAnotherProfileCannotJoinOrUnmakeIt() = runTest {
        world()
        val offline = offline()
        val made = copyOf(offline, film("Arrival"))
        assertTrue(library.setDownloadPrivate(made.id, true))
        assertEquals(2, library.versions(film("Arrival")).size, "the keeper sees the copy as a version")
        for (other in listOf(sam, carol)) {
            library.switchProfile(other)
            assertEquals(emptyList(), library.visibleDownloads().filter { it.id == made.id }, "not in ${other.value}'s downloads")
            assertEquals(emptyList(), library.downloadsOf(film("Arrival")))
            assertEquals(emptyList(), library.keptWorks())
            assertEquals(1, library.versions(film("Arrival")).size, "and not one more version of the film")
            assertFalse(library.keepDownload(made.id), "it cannot be joined")
            assertFalse(library.setDownloadPrivate(made.id, false), "or made public")
            assertEquals(emptyList(), offline.enqueue(offline.planFor(listOf(film("Arrival")))), "asking for the same file does not join it, or say it is there")
            assertEquals(listOf(alex), library.downloadKeepers(made.id))
        }
        library.switchProfile(alex)
        assertTrue(library.setDownloadPrivate(made.id, false))
        library.switchProfile(sam)
        assertEquals(listOf(made.id), library.visibleDownloads().map { it.id }, "shared again: it is there")
    }

    @Test
    fun aHiddenSourcesCopiesAreNotThereForTheProfileThatHidesItAndAGuestSeesOnlyThoseOfGuestSources() = runTest {
        world()
        val offline = offline()
        val heat = copyOf(offline, film("Heat"))
        val coherence = copyOf(offline, film("Coherence"))
        val alien = copyOf(offline, film("Alien"))
        library.switchProfile(sam)
        assertEquals(setOf(coherence.id, alien.id), library.visibleDownloads().map { it.id }.toSet(), "Sam sees all but the copy of the shelf Sam does not see")
        assertEquals(emptyList(), library.downloadsOf(film("Alien")).filter { it.id == heat.id })
        assertFalse(library.keepDownload(heat.id))
        // A copy kept before its source was hidden is not seen once it is.
        library.queries.insertKeeper(heat.id, sam.value, clock)
        assertEquals(emptyList(), library.keptDownloads().filter { it.id == heat.id }, "a keeper row of a hidden copy does not show it")
        assertEquals(emptyMap(), leaks(hiddenTitles))
        assertNotNull(library.startGuest())
        assertEquals(listOf(coherence.id), library.visibleDownloads().map { it.id }, "a guest sees the copy of a guest source only")
        assertEquals(emptyList(), library.keptDownloads())
        assertFalse(library.keepDownload(coherence.id), "a guest keeps nothing")
        assertFalse(library.setDownloadPrivate(coherence.id, true), "and cannot make anything private")
        assertEquals(emptyList(), offline.enqueue(offline.planFor(listOf(film("Arrival")))), "a guest makes no copy: it would outlast the visit")
        assertEquals(emptyMap(), leaks(hiddenTitles + "Alien"))
        library.endGuest()
        // A private copy of a guest source is not a guest's either.
        library.switchProfile(alex)
        library.setDownloadPrivate(coherence.id, true)
        library.startGuest()
        assertEquals(emptyList(), library.visibleDownloads(), "another profile's private copy is not a guest's")
        assertEquals(1, library.versions(film("Coherence")).size)
    }

    // The queue, failures, rules and what is kept -------------------------------------------------

    @Test
    fun theViewersOrderOfTheQueueAndEverythingKeptSurvivesClosingAndOpeningTheLibrary() = runTest {
        world()
        val idle = offline(start = false)
        val a = idle.enqueue(idle.planFor(listOf(film("Alien")))).single()
        val b = idle.enqueue(idle.planFor(listOf(film("Arrival")))).single()
        val c = idle.enqueue(idle.planFor(listOf(film("Coherence")))).single()
        assertEquals(setOf(a.id, b.id, c.id), library.waitingDownloads().map { it.id }.toSet())
        assertTrue(idle.move(c.id, QueueMove.TOP))
        val order = library.waitingDownloads().map { it.id }
        assertEquals(c.id, order.first())
        library.keepNextEpisodes(show("Severance"), 2)
        library.setAutomaticLimitBytes(123_456)
        library.setFinishedPolicy(FinishedPolicy.REMOVE)
        library.setDownloadFolder(a.id, "D:/Movies")
        assertTrue(library.setDownloadPrivate(a.id, true))
        assertTrue(library.setProfileManages(sam, false))

        library = Library(LibraryDatabase.open(file)) { clock }
        assertEquals(order, library.waitingDownloads().map { it.id }, "a restart does not change the order the viewer made")
        assertEquals(setOf(secret.descriptor.id), library.hiddenSources(sam), "hidden sources")
        assertEquals(mapOf(show("Severance") to 2), library.nextEpisodesRules(), "the rule for the next episodes")
        assertEquals(123_456L, library.automaticLimitBytes())
        assertEquals(FinishedPolicy.REMOVE, library.finishedPolicy())
        assertEquals("D:/Movies", library.download(a.id)?.folder)
        assertTrue(library.download(a.id)!!.isPrivate)
        assertEquals(listOf(alex), library.downloadKeepers(a.id), "keepers")
        assertTrue(library.source(open.descriptor.id)!!.forGuests, "the mark for guests")
        assertFalse(library.manages(sam), "who manages")
        assertTrue(library.guestEnabled())
        library.switchProfile(sam)
        assertEquals(emptySet(), library.hiddenSources(carol))
        assertEquals(emptyMap(), leaks(hiddenTitles), "and what Sam does not see is still not seen")
    }

    @Test
    fun aTemporaryFailureIsTriedAgainAtGrowingIntervalsAtMostFiveTimesAndAPermanentOneNever() = runTest {
        world()
        val offline = offline()
        transport.failure = DownloadFailure.SOURCE_UNAVAILABLE
        val queued = offline.enqueue(offline.planFor(listOf(film("Alien")))).single()
        runCurrent()
        var tries = 0
        var last = 0L
        while (true) {
            val failed = assertNotNull(library.download(queued.id))
            assertEquals(DownloadState.FAILED, failed.state)
            val due = failed.retryAtEpochMs ?: break
            assertTrue(due > clock, "the next try is in the future")
            assertTrue(due - clock > last, "and after a longer wait than the last")
            last = due - clock
            assertEquals(emptyList(), library.retryable(clock), "not before its time")
            clock = due
            assertEquals(listOf(queued.id), library.retryable(clock).map { it.id })
            offline.retryWaiting(networkReturned = false)
            runCurrent()
            tries++
            assertTrue(tries <= 5, "no more than five tries")
        }
        assertEquals(5, tries)
        assertFalse(assertNotNull(library.download(queued.id)).willRetry())
        assertEquals(emptyList(), library.retryable(clock + 365 * DAY, networkReturned = true), "given up: not even when the network returns")
        // Asked for by hand, it starts over.
        transport.failure = null
        offline.resume(queued.id)
        runCurrent()
        assertEquals(DownloadState.COMPLETED, library.download(queued.id)?.state)

        transport.failure = DownloadFailure.MEDIA_GONE
        val gone = offline.enqueue(offline.planFor(listOf(film("Arrival")))).single()
        runCurrent()
        assertEquals(DownloadState.FAILED, library.download(gone.id)?.state)
        assertNull(library.download(gone.id)?.retryAtEpochMs)
        assertEquals(emptyList(), library.retryable(clock + 365 * DAY, networkReturned = true), "a permanent failure is never tried again")
        offline.retryWaiting(networkReturned = true)
        runCurrent()
        assertEquals(DownloadState.FAILED, library.download(gone.id)?.state)
    }

    @Test
    fun nextEpisodesAreOffUntilSwitchedOnThenThreeAfterTheLastWatchedAndOnlyForTheProfileThatChoseThem() = runTest {
        world()
        val dark = show("Dark")
        assertNull(library.nextEpisodesRule(dark), "off by default")
        assertEquals(emptyList(), library.nextEpisodesToKeep(dark).wanted)
        assertTrue(library.keepNextEpisodes(dark))
        assertEquals(3, library.nextEpisodesRule(dark))
        // Alex watched episode 1: 2 to 4 are wanted, 5 is not.
        assertEquals(listOf(2, 3, 4), library.nextEpisodesToKeep(dark).wanted.map { (library.item(it) as Episode).episodeNumber })
        library.switchProfile(carol)
        assertNull(library.nextEpisodesRule(dark), "Carol never chose it")
        assertEquals(emptyList(), library.nextEpisodesToKeep(dark).wanted)
        library.switchProfile(alex)
        assertFalse(library.keepNextEpisodes(film("Heat")), "only shows have it")
        assertTrue(library.keepNextEpisodes(dark, null))
        assertNull(library.nextEpisodesRule(dark))
        // The rule at work, and the page told which limit ended it.
        val offline = offline()
        library.keepNextEpisodes(dark, 3)
        library.setAutomaticLimitBytes(2L * SIZE)
        val report = offline.keepNextEpisodesReady().single()
        assertEquals(2, report.added.size)
        assertEquals(WaitReason.OVER_LIMIT, report.endedBy)
        runCurrent()
        assertTrue(library.downloads().all { it.automatic }, "made by the rule, not by hand")
        library.setAutomaticLimitBytes(null)
        offline.keepNextEpisodesReady()
        runCurrent()
        assertEquals(3, library.downloadsOf(dark).size, "three after the last one watched, and none twice")
    }

    @Test
    fun aFinishedCopyIsLetGoOnlyWhenEveryProfileThatSeesItHasFinishedAndNotBeforeADayOrTheNextStart() = runTest {
        world()
        val offline = offline()
        val ep = episode("Severance", 1)
        val kept = copyOf(offline, ep)
        library.switchProfile(carol)
        assertTrue(library.keepDownload(kept.id))
        library.switchProfile(alex)
        library.setFinishedPolicy(FinishedPolicy.REMOVE)
        assertEquals(emptyList(), library.scheduleFinishedRemovals(), "nothing is watched")
        fun finish(profile: ProfileId, watched: Boolean = true) {
            library.switchProfile(profile)
            library.setWatched(ep, watched)
            library.switchProfile(alex)
        }
        finish(alex)
        finish(carol)
        assertEquals(emptyList(), library.scheduleFinishedRemovals(), "Sam sees it too and has not finished it: it stays")
        finish(sam)
        assertEquals(listOf(kept.id), library.scheduleFinishedRemovals(), "all three have")
        assertEquals(emptyList(), library.finishedRemovalsDue(atStart = true), "chosen in this run: not before its day")
        assertEquals(emptyList(), library.finishedRemovalsDue(atStart = false))
        // Undone: the viewer keeps it.
        library.undoFinishedRemovals()
        assertNull(library.download(kept.id)?.removalDueAtEpochMs)
        library.scheduleFinishedRemovals()
        // Somebody starts the episode over: the choice is withdrawn, whatever the time.
        finish(carol, watched = false)
        clock += 2 * DAY
        assertEquals(emptyList(), library.finishedRemovalsDue(atStart = false), "no longer finished by everyone")
        library.scheduleFinishedRemovals()
        assertNull(library.download(kept.id)?.removalDueAtEpochMs)
        finish(carol)
        library.scheduleFinishedRemovals()
        clock += DAY - 1
        assertEquals(emptyList(), library.finishedRemovalsDue(atStart = false), "a day is a day")
        clock += 1
        assertEquals(listOf(kept.id), library.finishedRemovalsDue(atStart = false))
        // Chosen in this run and a start in the same run: the day still holds. An earlier run's choice goes at the next start.
        clock -= DAY
        assertEquals(emptyList(), library.finishedRemovalsDue(atStart = true))
        library = Library(LibraryDatabase.open(file)) { clock + 1 }
        assertEquals(listOf(kept.id), library.finishedRemovalsDue(atStart = true), "at the next start")
        // With the default nothing is ever chosen.
        library.setFinishedPolicy(FinishedPolicy.KEEP)
        library.undoFinishedRemovals()
        assertEquals(emptyList(), library.scheduleFinishedRemovals())
    }

    @Test
    fun theVersionsOfOneWorkKeptOnTheDeviceAreOneCardAndTheSeasonsOfAShowCountTheirEpisodes() = runTest {
        world()
        val offline = offline()
        val made = copyOf(offline, film("Alien"))
        val work = library.keptWorks().single()
        assertEquals(film("Alien"), work.itemId)
        assertEquals(1, work.versions)
        val versions = library.keptVersions(film("Alien"))
        assertEquals(1, versions.count)
        assertEquals("1080p", versions.copies.single().second)
        assertEquals(made.id, versions.copies.single().first.id)
        copyOf(offline, episode("Severance", 1))
        val season = library.keptSeasons(show("Severance")).single()
        assertEquals(1, season.kept)
        assertEquals(2, season.of)
        assertEquals(1, season.downloadIds.size)
        assertEquals(2, library.keptWorks().size)
    }

    // The tables, whoever's -----------------------------------------------------------------------

    /** Every table of the library file with a row holding [text] in any column, and how many: what "no row names it" is checked with. */
    private fun rowsNaming(text: String): Map<String, Int> = DriverManager.getConnection("jdbc:sqlite:$file").use { db ->
        val found = linkedMapOf<String, Int>()
        val tables = db.createStatement().use { sql ->
            sql.executeQuery("SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'").use { rows -> buildList { while (rows.next()) add(rows.getString(1)) } }
        }
        for (table in tables) {
            val columns = db.createStatement().use { sql -> sql.executeQuery("PRAGMA table_info($table)").use { rows -> buildList { while (rows.next()) add(rows.getString("name")) } } }
            val where = columns.joinToString(" OR ") { "instr(CAST(\"$it\" AS TEXT), ?) > 0" }
            val count = db.prepareStatement("SELECT COUNT(*) FROM \"$table\" WHERE $where").use { sql ->
                columns.indices.forEach { sql.setString(it + 1, text) }
                sql.executeQuery().use { it.next(); it.getInt(1) }
            }
            if (count > 0) found[table] = count
        }
        found
    }

    @Test
    fun theCheckOverAllTablesSeesARowThatNamesAProfile() = runTest {
        world()
        assertTrue(rowsNaming(alex.value).isNotEmpty())
        assertTrue("source_hidden" in rowsNaming(sam.value))
        assertEquals(emptyMap(), rowsNaming("no-such-profile"))
    }
}
