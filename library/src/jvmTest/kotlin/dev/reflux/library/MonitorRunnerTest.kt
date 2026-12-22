package dev.reflux.library

import dev.reflux.core.identify.IdentityOverride
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaLocation
import dev.reflux.core.model.ProfileId
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.StableIds
import dev.reflux.core.source.ChangeSignal
import dev.reflux.core.source.ChangeSignalSource
import dev.reflux.core.source.FileEnumeratingSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceFile
import dev.reflux.core.source.SourceLocality
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A folder-like source that counts what is asked of it and can say whether anything moved. */
private class WatchedSource(name: String, type: String = "memory") : FileEnumeratingSource, ChangeSignalSource {
    val files = mutableListOf<SourceFile>()
    var online = true
    var listings = 0
    var signals = 0
    var signal: ChangeSignal = ChangeSignal.Unknown

    override val descriptor = SourceDescriptor(StableIds.sourceId(type, name), type, name, SourceLocality.LOCAL_NETWORK, setOf(SourceCapability.ENUMERATE_FILES))
    override suspend fun availability() = if (online) Availability.AVAILABLE else Availability.UNAVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("memory://$path")
    override fun files(): Flow<SourceFile> = flow {
        listings++
        files.toList().forEach { emit(it) }
    }
    override suspend fun changeSignal(watermark: String?): ChangeSignal = signal.also { signals++ }

    private var size = 100L
    fun episode(show: String, season: Int, number: Int) {
        files += SourceFile("$show/Season $season/$show - S%02dE%02d.mkv".format(season, number), size++, 1)
    }
    fun movie(title: String, year: Int) {
        files += SourceFile("$title ($year).mkv", size++, 1)
    }
}

private class RecordingSink : NotificationSink {
    /** What is on the screen: one per name, as the system shows it. */
    val shown = linkedMapOf<String, NewsText>()
    var posts = 0
    var blocked: String? = null
    var failAfterPost = false
    override suspend fun post(event: NewsEvent, text: NewsText): PostResult {
        blocked?.let { return PostResult.Blocked(it) }
        posts++
        shown[event.id] = text
        if (failAfterPost) throw IllegalStateException("the process ended")
        return PostResult.Posted
    }
}

class MonitorRunnerTest {
    private var clock = 1_800_000_000_000L
    private val library = Library(testDatabase(), SourceLimits(timer = kotlin.coroutines.EmptyCoroutineContext)) { clock }
    private val source = WatchedSource("Media")
    private val registry = SourceRegistry(emptyMap()).apply { register(source) }
    private val sink = RecordingSink()
    private val profile = library.activeProfile()
    private var lockedStore = false
    private val runner get() = MonitorRunner(library, registry, sink, locked = { lockedStore }, policy = MonitorPolicy(unknownPaceMs = { 0 }))

    init {
        library.addSource(source, "memory")
    }

    private fun on() = library.enableNotifications(profile)
    private fun hours(n: Int) { clock += n * 3_600_000L }

    @Test
    fun nothingRunsBeforeTheViewerTurnsItOn() = runTest {
        source.episode("Black Clover", 2, 11)
        assertFalse(library.monitoringWanted())
        assertEquals(PassResult.Skipped.NOT_WANTED, runner.runOnce().skipped)
        assertEquals(0, source.listings)
        assertEquals(emptyList(), library.newsHistory(profile))
    }

    @Test
    fun theFirstPassAndWhatWasThereAreSilent() = runTest {
        source.movie("Heat", 1995)
        library.scan(source)
        on()
        runner.runOnce()
        runner.runOnce()
        assertEquals(emptyList(), library.newsHistory(profile), "the library as it was is not news")
        assertEquals(0, sink.posts)
    }

    @Test
    fun oneNewEpisodeIsOneNotificationWithTheSpecifiedWords() = runTest {
        on()
        runner.runOnce()
        source.episode("Black Clover", 2, 11)
        val result = runner.runOnce()
        assertEquals(1, result.told)
        assertEquals(NewsText("Episode added", "Black Clover - Episode 11 added for Season 2"), sink.shown.values.single())
        runner.runOnce()
        assertEquals(1, sink.posts, "the same files again tell nothing")
    }

    @Test
    fun aCrashBetweenFindingAndTellingLosesNothingAndRepeatsNothing() = runTest {
        on()
        runner.runOnce()
        source.episode("Black Clover", 2, 11)
        // The process ends after the system was told and before it was written down.
        sink.failAfterPost = true
        assertFailsWith<IllegalStateException> { runner.runOnce() }
        sink.failAfterPost = false
        assertEquals(Delivery.PENDING, library.newsHistory(profile).single().delivery, "found and written, not yet told")
        runner.runOnce()
        assertEquals(1, sink.shown.size, "told again under the same name, so the screen has one")
        assertEquals(Delivery.DELIVERED, library.newsHistory(profile).single().delivery)
        runner.runOnce()
        assertEquals(2, sink.posts, "and now it is told")
    }

    @Test
    fun aCrashBetweenReadingAndWritingWhatWasFoundFindsItAgain() = runTest {
        on()
        runner.runOnce()
        source.episode("Black Clover", 2, 11)
        val crashing = MonitorRunner(library, registry, sink, afterRead = { throw IllegalStateException("ended") }, policy = MonitorPolicy(unknownPaceMs = { 0 }))
        assertFailsWith<IllegalStateException> { crashing.runOnce() }
        assertEquals(emptyList(), library.newsHistory(profile))
        runner.runOnce()
        assertEquals(1, library.newsHistory(profile).size, "the episode was added to the library but not yet accounted for: still news")
        assertEquals(1, sink.posts)
    }

    @Test
    fun twoRunsAtOnceTellOnce() = runTest {
        on()
        runner.runOnce()
        source.episode("Black Clover", 2, 11)
        val shared = runner
        val first = async { shared.runOnce() }
        val second = async { shared.runOnce() }
        val results = listOf(first.await(), second.await())
        assertEquals(1, library.newsHistory(profile).size)
        assertEquals(1, sink.posts)
        assertTrue(results.sumOf { it.told } == 1)
    }

    @Test
    fun twoProcessesAreKeptApartByTheLock() {
        val directory = Files.createTempDirectory("reflux-lock").toFile()
        val worker = FilePassLock(directory)
        assertTrue(worker.tryAcquire())
        assertFalse(FilePassLock(directory).tryAcquire(), "another worker waits")
        // An application that starts asks the worker to end its pass; here the worker lets go when asked.
        val application = Thread { while (!worker.yieldRequested()) Thread.sleep(10); worker.release() }.also { it.start() }
        val started = System.nanoTime()
        assertTrue(FilePassLock(directory).openApplication(5_000))
        assertTrue((System.nanoTime() - started) / 1_000_000 < 5_000, "the application is not kept waiting more than five seconds")
        application.join()
    }

    @Test
    fun aDayWithoutOpeningRefluxMakesGroupedMessages() = runTest {
        on()
        runner.runOnce()
        source.episode("Black Clover", 2, 11)
        runner.runOnce()
        hours(1)
        source.episode("Black Clover", 2, 12)
        source.episode("Black Clover", 2, 13)
        runner.runOnce()
        hours(1)
        source.episode("Black Clover", 2, 14)
        runner.runOnce()
        val history = library.newsHistory(profile)
        assertEquals(1, history.size, "a fourth episode an hour later changes the message")
        assertEquals(4, history.single().count)
        assertEquals(NewsText("Episodes added", "Black Clover - 4 new episodes for Season 2"), sink.shown.values.single())
        hours(12)
        source.episode("Black Clover", 2, 15)
        runner.runOnce()
        assertEquals(2, library.newsHistory(profile).size, "later news is a message of its own")
        assertEquals(listOf(4, 1), library.newsHistory(profile).reversed().map { it.count })
    }

    @Test
    fun aWholeSeasonAndFortyFilmsAndACopyOfWhatIsHeld() = runTest {
        on()
        runner.runOnce()
        for (n in 1..8) source.episode("New Show", 1, n)
        runner.runOnce()
        assertEquals(listOf(NewsKind.SEASON_ADDED), library.newsHistory(profile).map { it.kind })
        assertEquals("New Show - Season 1 added (8 episodes)", NewsText.of(library.newsHistory(profile).single()).line)

        val other = WatchedSource("Other").also { registry.register(it); library.addSource(it, "memory") }
        runner.runOnce()
        other.episode("New Show", 1, 3)
        runner.runOnce()
        assertEquals(1, library.newsHistory(profile).size, "a second copy of an episode that is held is no news")

        for (n in 1..40) source.movie("Film $n", 1980 + n % 30)
        runner.runOnce()
        val library40 = library.newsHistory(profile).first()
        assertEquals(NewsKind.LIBRARY_UPDATED, library40.kind)
        assertEquals(40, library40.count)
    }

    /** AC-BG-01-3: a rename, a move and an Identify correction give no news. */
    @Test
    fun aRenameAMoveAndACorrectionAreNotAdditions() = runTest {
        source.movie("Heat", 1995)
        library.scan(source)
        on()
        runner.runOnce()
        source.files[0] = SourceFile("Moved/Heat (1995) renamed.mkv", source.files[0].sizeBytes, source.files[0].modifiedAtEpochMs)
        runner.runOnce()
        assertEquals(emptyList(), library.newsHistory(profile))
        // The correction the viewer makes with Identify gives another work, not a new one.
        library.identify(MediaLocation(source.descriptor.id, source.files[0].path), IdentityOverride(ParsedKind.MOVIE, "Heat: The Correction", 1996))
        assertEquals("Heat: The Correction", library.movies().single().item.title)
        runner.runOnce()
        assertEquals(emptyList(), library.newsHistory(profile), "a correction is not an addition")
    }

    @Test
    fun aSourceAwayForHoursIsToldOnceAndItsReturnOnce() = runTest {
        library.setNotificationPrefs(profile, library.notificationPrefs(profile).copy(kinds = NewsKind.entries.toSet()))
        source.movie("Heat", 1995)
        library.scan(source)
        on()
        library.setNotificationPrefs(profile, library.notificationPrefs(profile).copy(kinds = NewsKind.entries.toSet()))
        runner.runOnce()
        source.online = false
        runner.runOnce()
        hours(1)
        runner.runOnce()
        assertEquals(emptyList(), library.newsHistory(profile), "one missed pass, or two, tell nothing")
        hours(3)
        runner.runOnce()
        hours(3)
        runner.runOnce()
        assertEquals(listOf(NewsKind.SOURCE_UNAVAILABLE), library.newsHistory(profile).map { it.kind })
        source.online = true
        runner.runOnce()
        assertEquals(setOf(NewsKind.SOURCE_UNAVAILABLE, NewsKind.SOURCE_RESTORED), library.newsHistory(profile).map { it.kind }.toSet())
        assertEquals(2, library.newsHistory(profile).size, "its return added no film")
    }

    @Test
    fun leavingTheNetworkIsNotOneMessagePerSource() = runTest {
        val second = WatchedSource("Second").also { registry.register(it); library.addSource(it, "memory") }
        on()
        library.setNotificationPrefs(profile, library.notificationPrefs(profile).copy(kinds = NewsKind.entries.toSet()))
        runner.runOnce()
        source.online = false
        second.online = false
        repeat(5) { runner.runOnce(); hours(1) }
        assertEquals(emptyList(), library.newsHistory(profile))
    }

    @Test
    fun aLockedStoreEndsTheCheckWithoutARequestOrAMark() = runTest {
        on()
        runner.runOnce()
        val listed = source.listings
        val asked = source.signals
        lockedStore = true
        source.online = false
        val result = runner.runOnce()
        assertEquals(1, result.locked)
        assertEquals(listed, source.listings)
        assertEquals(asked, source.signals)
        assertFalse(library.source(source.descriptor.id)!!.signInRequired)
        assertEquals(Availability.AVAILABLE, library.source(source.descriptor.id)!!.availability, "not even its availability was asked")
    }

    @Test
    fun meteredNetworksWaitUnlessAllowed() = runTest {
        on()
        assertEquals(PassResult.Skipped.METERED, runner.runOnce(RunConditions(metered = true)).skipped)
        library.setDeviceNotificationPrefs(DeviceNotificationPrefs(unmeteredOnly = false))
        assertEquals(null, runner.runOnce(RunConditions(metered = true)).skipped)
    }

    // The source's own signal decides what a pass costs (BG-06).

    @Test
    fun aPassWithoutChangesAsksOnlyTheSignal() = runTest {
        source.movie("Heat", 1995)
        on()
        val cheap = MonitorRunner(library, registry, sink)
        source.signal = ChangeSignal.Changed("1")
        cheap.runOnce()
        val listed = source.listings
        val asked = source.signals
        source.signal = ChangeSignal.Unchanged
        repeat(5) { hours(1); cheap.runOnce() }
        assertEquals(listed, source.listings, "no listing while it says nothing moved")
        assertEquals(asked + 5, source.signals, "one cheap question per pass")
    }

    @Test
    fun aServerThatNeverMovesItsCounterIsStillNoticedAtTheSlowerPace() = runTest {
        on()
        val cheap = MonitorRunner(library, registry, sink)
        cheap.runOnce()
        source.signal = ChangeSignal.Unchanged
        source.movie("Heat", 1995)
        hours(6)
        cheap.runOnce()
        assertEquals(emptyList(), library.newsHistory(profile))
        hours(7)
        cheap.runOnce()
        assertEquals(listOf(NewsKind.MOVIE_ADDED), library.newsHistory(profile).map { it.kind })
    }

    @Test
    fun aSourceWithNoSignalIsReadWholeAtTheSlowerPace() = runTest {
        on()
        val cheap = MonitorRunner(library, registry, sink)
        cheap.runOnce()
        val listed = source.listings
        hours(1)
        cheap.runOnce()
        assertEquals(listed, source.listings)
        hours(2)
        cheap.runOnce()
        assertEquals(listed + 1, source.listings)
    }

    // What each profile hears (D-29, NOTIF-06, NOTIF-07).

    @Test
    fun aMutedSourceGivesNoMessageAndStillAppearsInTheHistory() = runTest {
        on()
        library.setNotificationPrefs(profile, library.notificationPrefs(profile).copy(mutedSources = setOf(source.descriptor.id.value)))
        runner.runOnce()
        source.movie("Heat", 1995)
        runner.runOnce()
        assertEquals(0, sink.posts)
        assertEquals(Delivery.MUTED, library.newsHistory(profile).single().delivery)
    }

    @Test
    fun aBlockedSystemStillFillsTheHistory() = runTest {
        on()
        runner.runOnce()
        sink.blocked = "notifications are off for Reflux"
        source.movie("Heat", 1995)
        runner.runOnce()
        assertEquals(Delivery.BLOCKED, library.newsHistory(profile).single().delivery)
    }

    @Test
    fun twoProfilesHaveTheirOwnChoicesAndHistories() = runTest {
        val sam = library.createProfile("Sam")
        on()
        runner.runOnce()
        source.movie("Heat", 1995)
        runner.runOnce()
        assertEquals(1, library.newsHistory(profile).size)
        assertEquals(emptyList(), library.newsHistory(sam), "Sam has not turned it on")
        library.enableNotifications(sam)
        source.movie("Alien", 1979)
        runner.runOnce()
        assertEquals(listOf(2), library.newsHistory(profile).map { it.count }, "both films are one message that grew")
        assertEquals(listOf("Alien"), library.newsHistory(sam).map { it.subject })
        library.clearNews(profile)
        assertEquals(emptyList(), library.newsHistory(profile))
        assertEquals(1, library.newsHistory(sam).size)
    }

    @Test
    fun aProfileWithAPinHearsNothingOutsideRefluxButHasItInside() = runTest {
        val pinned = library.createProfile("Private")
        library.setPin(pinned, "1234", Beta3Library.Key)
        library.enableNotifications(pinned)
        runner.runOnce()
        source.movie("Heat", 1995)
        runner.runOnce()
        assertEquals(0, sink.posts)
        assertEquals(Delivery.WITHHELD, library.newsHistory(pinned).single().delivery)
    }

    @Test
    fun quietHoursHoldTheMessageUntilTheyEnd() = runTest {
        on()
        library.setDeviceNotificationPrefs(DeviceNotificationPrefs(quietFromMinute = 0, quietToMinute = 1_440))
        runner.runOnce()
        source.movie("Heat", 1995)
        runner.runOnce()
        assertEquals(Delivery.PENDING, library.newsHistory(profile).single().delivery)
        library.setDeviceNotificationPrefs(DeviceNotificationPrefs())
        runner.runOnce()
        assertEquals(Delivery.DELIVERED, library.newsHistory(profile).single().delivery)
    }

    @Test
    fun theHistoryIsBounded() = runTest {
        on()
        runner.runOnce()
        repeat(HISTORY_LIMIT + 20) { n -> library.recordDownloadNews(profile, "d$n", true, "Copy $n") }
        library.trimNews(profile)
        assertEquals(HISTORY_LIMIT, library.newsHistory(profile).size)
    }

    /** NOTIF-07: clearing a profile's watch history clears what Reflux found for it too. */
    @Test
    fun clearingTheWatchHistoryClearsTheNews() = runTest {
        on()
        runner.runOnce()
        library.recordDownloadNews(profile, "d1", true, "Copy 1")
        assertEquals(1, library.newsHistory(profile).size)
        library.clearWatchHistory(profile)
        assertEquals(0, library.newsHistory(profile).size)
    }

    /** NOTIF-03: a download's end is told at once, without a source read, and once. */
    @Test
    fun aFinishedDownloadIsToldOnceWithoutAPass() = runTest {
        on()
        library.recordDownloadNews(profile, "d1", completed = true, subject = "Heat", itemId = "movie:heat")
        assertEquals(1, runner.tellPending())
        library.recordDownloadNews(profile, "d1", completed = true, subject = "Heat", itemId = "movie:heat")
        assertEquals(0, runner.tellPending(), "the same download is not told again")
        assertEquals(0, source.listings, "no source was read")
        assertEquals(1, sink.posts)
        val event = library.newsHistory(profile).single()
        assertEquals(NewsKind.DOWNLOAD_COMPLETED, event.kind)
        assertEquals("movie:heat", event.itemId)
        assertEquals(NewsText("Download finished", "Heat"), sink.shown[event.id])
    }

    @Test
    fun aFailedDownloadNamesItsReason() = runTest {
        on()
        library.recordDownloadNews(profile, "d2", completed = false, subject = "Heat", reason = "there isn't room on this device", itemId = "movie:heat")
        assertEquals(1, runner.tellPending())
        val event = library.newsHistory(profile).single()
        assertEquals(NewsKind.DOWNLOAD_FAILED, event.kind)
        assertEquals("dl:d2:DOWNLOAD_FAILED", event.groupKey, "the notification reads the download to try again from this")
        assertEquals(NewsText("Download failed", "Heat - there isn't room on this device"), sink.shown[event.id])
    }

    @Test
    fun aProfileWithAPinGetsNoDownloadTitleOutsideReflux() = runTest {
        val pinned = library.createProfile("Private")
        library.setPin(pinned, "1234", Beta3Library.Key)
        library.enableNotifications(pinned)
        library.recordDownloadNews(pinned, "d3", completed = true, subject = "Heat", itemId = "movie:heat")
        assertEquals(0, runner.tellPending())
        assertEquals(0, sink.posts)
        assertEquals(Delivery.WITHHELD, library.newsHistory(pinned).single().delivery)
    }

    @Test
    fun withoutThePermissionADownloadIsInTheHistoryOnly() = runTest {
        on()
        sink.blocked = "notifications are off for Reflux"
        library.recordDownloadNews(profile, "d4", completed = true, subject = "Heat", itemId = "movie:heat")
        assertEquals(0, runner.tellPending())
        assertEquals(Delivery.BLOCKED, library.newsHistory(profile).single().delivery)
    }

    @Test
    fun aViewerWhoTurnedDownloadsOffHearsNothing() = runTest {
        on()
        library.setNotificationPrefs(profile, library.notificationPrefs(profile).let { it.copy(kinds = it.kinds - NewsKind.DOWNLOAD_COMPLETED) })
        library.recordDownloadNews(profile, "d5", completed = true, subject = "Heat")
        assertEquals(0, runner.tellPending())
        assertEquals(emptyList(), library.newsHistory(profile))
    }

    @Test
    fun turningItOffSchedulesNothing() = runTest {
        on()
        assertTrue(library.monitoringWanted())
        library.disableNotifications(profile)
        assertFalse(library.monitoringWanted())
    }
}
