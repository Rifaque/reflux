package dev.reflux.core.offline

import dev.reflux.core.model.Availability
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaLocation
import dev.reflux.core.model.MediaVersion
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.StreamInfoOrigin
import dev.reflux.core.model.VersionId
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.AudioStream
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.Devices
import dev.reflux.core.playback.DynamicRange
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoStream
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.versions.VersionCandidate
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val GB = 1024L * 1024 * 1024
private const val DAY = 24L * 60 * 60 * 1000

/** The pure rules of the download queue, of waiting and retrying, of the next episodes, of finished copies and of stale ones (DOWN-04 to DOWN-11). */
class DownloadRulesTest {
    // The queue (DOWN-04) ------------------------------------------------------------------------

    private fun copy(id: String, automatic: Boolean = false, show: String? = null, season: Int? = null, episode: Int? = null, at: Long = 0, position: Int? = null) =
        QueuedCopy(id, automatic, position, show, season, episode, at)

    @Test
    fun copiesAskedForByHandComeBeforeAutomaticOnesThenEpisodesInOrderThenTimeThenId() {
        val copies = listOf(
            copy("auto-ep1", automatic = true, show = "s", season = 1, episode = 1, at = 1),
            copy("hand-ep2", show = "t", season = 1, episode = 2, at = 5),
            copy("hand-ep1", show = "t", season = 1, episode = 1, at = 9),
            copy("hand-film-late", at = 7),
            copy("hand-film-early-b", at = 2),
            copy("hand-film-early-a", at = 2),
        )
        // The show t is as old as its oldest copy (5): it comes after the film made at 2 and before the one made at 7; its episodes stay together, in order.
        assertEquals(
            listOf("hand-film-early-a", "hand-film-early-b", "hand-ep1", "hand-ep2", "hand-film-late", "auto-ep1"),
            DownloadQueue.order(copies).map { it.id },
        )
    }

    @Test
    fun theSameCopiesAlwaysGiveTheSameOrderWhicheverWayTheyAreListed() {
        val random = Random(7)
        val copies = (1..40).map { n ->
            copy("c$n", automatic = random.nextBoolean(), show = listOf("a", "b", null).random(random), season = random.nextInt(1, 3), episode = random.nextInt(1, 6), at = random.nextLong(0, 10))
        }
        val expected = DownloadQueue.order(copies).map { it.id }
        repeat(200) { assertEquals(expected, DownloadQueue.order(copies.shuffled(random)).map { it.id }) }
    }

    @Test
    fun whatTheViewerArrangedComesFirstInTheirOrderAndIsNotUndoneByNewCopies() {
        val copies = listOf(copy("new", at = 100), copy("b", at = 1, position = 1), copy("a", at = 50, position = 0), copy("auto", automatic = true, at = 0))
        assertEquals(listOf("a", "b", "new", "auto"), DownloadQueue.order(copies).map { it.id })
    }

    @Test
    fun aCopyIsMovedOnePlaceUpOnePlaceDownOrToTheFront() {
        val order = listOf("a", "b", "c", "d")
        assertEquals(listOf("a", "c", "b", "d"), DownloadQueue.moved(order, "c", QueueMove.UP))
        assertEquals(listOf("a", "c", "b", "d"), DownloadQueue.moved(order, "b", QueueMove.DOWN))
        assertEquals(listOf("d", "a", "b", "c"), DownloadQueue.moved(order, "d", QueueMove.TOP))
        assertEquals(order, DownloadQueue.moved(order, "a", QueueMove.UP), "the first cannot go higher")
        assertEquals(order, DownloadQueue.moved(order, "d", QueueMove.DOWN), "the last cannot go lower")
        assertEquals(order, DownloadQueue.moved(order, "zzz", QueueMove.TOP), "an unknown copy changes nothing")
    }

    // Retrying (DOWN-10) -------------------------------------------------------------------------

    @Test
    fun aPermanentFailureIsNeverTriedAgain() {
        for (failure in listOf(DownloadFailure.MEDIA_GONE, DownloadFailure.NOT_ALLOWED)) {
            for (made in 0..10) assertEquals(Retry.Never(FailureKind.PERMANENT), RetryPlan.after(failure, made, 1_000))
        }
        for (failure in listOf(DownloadFailure.INSUFFICIENT_STORAGE, DownloadFailure.UNKNOWN)) {
            assertEquals(Retry.Never(FailureKind.NEEDS_VIEWER), RetryPlan.after(failure, 0, 1_000), "only the viewer can change $failure")
        }
    }

    @Test
    fun aTemporaryFailureIsTriedAtGrowingIntervalsAtMostTheStatedNumberOfTimes() {
        var now = 1_000_000L
        var made = 0
        val waits = mutableListOf<Long>()
        while (true) {
            when (val next = RetryPlan.after(DownloadFailure.INTERRUPTED, made, now)) {
                is Retry.At -> { waits += next.atEpochMs - now; made = next.attempt; now = next.atEpochMs }
                is Retry.GaveUp -> { assertEquals(RetryPlan.MAX_RETRIES, next.attempts); break }
                is Retry.Never -> error("a temporary failure is not never")
            }
        }
        assertEquals(RetryPlan.MAX_RETRIES, waits.size)
        assertEquals(waits.sorted(), waits, "the waits only grow")
        assertTrue(waits.zipWithNext().all { (a, b) -> b > a }, "and strictly")
        assertEquals(RetryPlan.INTERVALS_MS, waits)
        for (failure in listOf(DownloadFailure.SOURCE_UNAVAILABLE, DownloadFailure.STORAGE_UNAVAILABLE)) {
            assertEquals(FailureKind.TEMPORARY, RetryPlan.kindOf(failure))
        }
    }

    @Test
    fun aRetryIsDueWhenItsTimeHasComeOrTheNetworkIsBack() {
        assertFalse(RetryPlan.due(null, 10, networkReturned = true), "nothing is waiting for a retry")
        assertFalse(RetryPlan.due(100, 99, networkReturned = false))
        assertTrue(RetryPlan.due(100, 100, networkReturned = false))
        assertTrue(RetryPlan.due(100, 0, networkReturned = true))
    }

    // Waiting (DOWN-10) --------------------------------------------------------------------------

    private fun waiting(
        automatic: Boolean = true,
        conditions: DeviceConditions = DeviceConditions.UNRESTRICTED,
        bytes: Long = GB,
        automaticBytes: Long = 0,
        limit: Long = 10 * GB,
        usable: Long = 100 * GB,
    ) = WaitRules.waitingFor(automatic, conditions, bytes, automaticBytes, limit, usable)

    @Test
    fun anAutomaticCopyWaitsForTheMeteredNetworkTheBatteryTheLimitAndTheRoom() {
        assertNull(waiting())
        assertEquals(WaitReason.METERED_NETWORK, waiting(conditions = DeviceConditions(unmetered = false)))
        assertEquals(WaitReason.BATTERY_LOW, waiting(conditions = DeviceConditions(batteryLow = true)))
        assertNull(waiting(conditions = DeviceConditions(batteryLow = true, charging = true)), "a charger makes a low battery no reason")
        assertEquals(WaitReason.OVER_LIMIT, waiting(bytes = 6 * GB, automaticBytes = 5 * GB))
        assertNull(waiting(bytes = 5 * GB, automaticBytes = 5 * GB), "exactly the limit is within it")
        assertEquals(WaitReason.NOT_ENOUGH_SPACE, waiting(bytes = 2 * GB, usable = GB))
    }

    @Test
    fun aCopyAskedForByHandWaitsForRoomOnlyAndAsksBeforeTheOtherTwo() {
        val metered = DeviceConditions(unmetered = false, batteryLow = true)
        assertNull(waiting(automatic = false, conditions = metered, bytes = 50 * GB, limit = GB), "the viewer asked: neither the network, the battery nor the limit holds it")
        assertEquals(WaitReason.NOT_ENOUGH_SPACE, waiting(automatic = false, bytes = 2 * GB, usable = GB))
        assertEquals(WaitRules.Ask.METERED_NETWORK, WaitRules.asksBefore(false, metered, GB, 0, 10 * GB))
        assertEquals(WaitRules.Ask.OVER_LIMIT, WaitRules.asksBefore(false, DeviceConditions.UNRESTRICTED, 6 * GB, 5 * GB, 10 * GB))
        assertEquals(WaitRules.Ask.NOTHING, WaitRules.asksBefore(false, DeviceConditions.UNRESTRICTED, GB, 0, 10 * GB))
        assertEquals(WaitRules.Ask.NOTHING, WaitRules.asksBefore(true, metered, GB, 0, 10 * GB), "an automatic copy waits, it does not ask")
    }

    @Test
    fun theLimitIsATenthOfTheFreeRoomUnlessTheViewerChoseOne() {
        assertEquals(10 * GB, WaitRules.limitBytes(null, 100 * GB))
        assertEquals(3 * GB, WaitRules.limitBytes(3 * GB, 100 * GB))
        assertEquals(0, WaitRules.limitBytes(null, -5))
    }

    // The next episodes (DOWN-08) ----------------------------------------------------------------

    private fun episodes(count: Int, finishedUpTo: Int = 0, onDevice: Set<Int> = emptySet(), pending: Set<Int> = emptySet()) =
        (1..count).map { EpisodeCopy(MediaId("e$it"), it <= finishedUpTo, it in onDevice, it in pending) }

    @Test
    fun withThreeChosenAndEpisodeTwoFinishedEpisodesThreeToFiveAreWantedAndSixIsNot() {
        val ready = NextEpisodes.plan(episodes(10, finishedUpTo = 2), NextEpisodes.DEFAULT_AHEAD)
        assertEquals(listOf("e3", "e4", "e5"), ready.window.map { it.value })
        assertEquals(listOf("e3", "e4", "e5"), ready.wanted.map { it.value })
        assertEquals(3, NextEpisodes.DEFAULT_AHEAD)
    }

    @Test
    fun aShowThatWasNeverSwitchedOnWantsNothing() {
        assertTrue(NextEpisodes.plan(episodes(10, finishedUpTo = 2), 0).wanted.isEmpty())
        assertTrue(NextEpisodes.plan(episodes(10), -3).window.isEmpty())
    }

    @Test
    fun anEpisodeOnTheDeviceOrWaitingIsNotWantedAgainAndTheNumberIsCapped() {
        val ready = NextEpisodes.plan(episodes(20, finishedUpTo = 0, onDevice = setOf(1), pending = setOf(2)), 3)
        assertEquals(listOf("e1", "e2", "e3"), ready.window.map { it.value })
        assertEquals(listOf("e3"), ready.wanted.map { it.value })
        assertEquals(NextEpisodes.MAX_AHEAD, NextEpisodes.plan(episodes(30), 99).window.size)
        assertTrue(NextEpisodes.plan(episodes(5, finishedUpTo = 5), 3).window.isEmpty(), "nothing is after the last one")
    }

    @Test
    fun theRuleStopsAtTheLimitOrTheRoomAndSaysWhichAndTakesNoLaterEpisodeInItsPlace() {
        val wanted = listOf(MediaId("a") to 3 * GB, MediaId("b") to 3 * GB, MediaId("c") to 1 * GB)
        // A tenth of 100 GB free is 10 GB for automatic copies; 5 GB is already held.
        assertEquals(NextEpisodes.Fit(listOf(MediaId("a")), WaitReason.OVER_LIMIT), NextEpisodes.fit(wanted, 5 * GB, WaitRules.limitBytes(null, 100 * GB), 100 * GB))
        assertEquals(NextEpisodes.Fit(listOf(MediaId("a")), WaitReason.NOT_ENOUGH_SPACE), NextEpisodes.fit(wanted, 0, 100 * GB, 4 * GB))
        assertEquals(NextEpisodes.Fit(wanted.map { it.first }, null), NextEpisodes.fit(wanted, 0, 100 * GB, 100 * GB))
    }

    // Finished copies (DOWN-09) ------------------------------------------------------------------

    private fun finished(id: String, vararg audience: Pair<String, Boolean>, episode: Boolean = true, due: Long? = null) =
        FinishedCopy(id, episode, GB, audience.toMap(), due)

    @Test
    fun withTheDefaultNothingIsEverOfferedChosenOrRemoved() {
        val copies = listOf(finished("a", "p" to true), finished("b", "p" to true, due = 0))
        assertTrue(FinishedCopies.offered(FinishedPolicy.KEEP, copies).isEmpty())
        assertTrue(FinishedCopies.toSchedule(FinishedPolicy.KEEP, copies).isEmpty())
        assertTrue(FinishedCopies.toSchedule(FinishedPolicy.ASK, copies).isEmpty(), "ask offers, it does not choose")
        assertEquals(listOf("a", "b"), FinishedCopies.offered(FinishedPolicy.ASK, copies).map { it.id })
    }

    @Test
    fun aCopyThatAnotherProfileHasNotFinishedIsNotFinished() {
        val shared = finished("a", "p" to true, "q" to false)
        assertFalse(shared.finished)
        assertTrue(FinishedCopies.toSchedule(FinishedPolicy.REMOVE, listOf(shared)).isEmpty())
        assertTrue(FinishedCopies.offered(FinishedPolicy.ASK, listOf(shared)).isEmpty())
        assertFalse(finished("nobody").finished, "a copy nobody has a view of is never finished")
        assertTrue(finished("both", "p" to true, "q" to true).finished)
    }

    @Test
    fun filmsAreNeverChosenAndAChosenCopyIsNotChosenTwice() {
        val copies = listOf(finished("film", "p" to true, episode = false), finished("ep", "p" to true), finished("chosen", "p" to true, due = 5))
        assertEquals(listOf("ep"), FinishedCopies.toSchedule(FinishedPolicy.REMOVE, copies))
    }

    @Test
    fun aChosenCopyGoesAfterADayOrAtTheNextStartNotBefore() {
        val chosenAt = 1_000L
        val copy = finished("ep", "p" to true, due = chosenAt + FinishedCopies.GRACE_MS)
        assertTrue(FinishedCopies.toRemove(listOf(copy), chosenAt + 1, atStart = false).isEmpty())
        assertTrue(FinishedCopies.toRemove(listOf(copy), chosenAt + FinishedCopies.GRACE_MS - 1, atStart = false).isEmpty())
        assertEquals(listOf("ep"), FinishedCopies.toRemove(listOf(copy), chosenAt + FinishedCopies.GRACE_MS, atStart = false))
        assertEquals(listOf("ep"), FinishedCopies.toRemove(listOf(copy), chosenAt + 1, atStart = true))
        assertEquals(DAY, FinishedCopies.GRACE_MS)
    }

    @Test
    fun aChosenCopyThatIsNoLongerFinishedStaysAndTheChoiceIsWithdrawn() {
        val restarted = finished("ep", "p" to true, "q" to false, due = 5)
        assertEquals(listOf("ep"), FinishedCopies.toKeep(listOf(restarted)))
        assertTrue(FinishedCopies.toRemove(listOf(restarted), 10 * DAY, atStart = true).isEmpty(), "even when its day has passed")
        assertTrue(FinishedCopies.toKeep(listOf(finished("ep", "p" to true, due = 5))).isEmpty())
    }

    /** AC-DOWN-09-2 and -3: a thousand random states of who has watched what, and the copy that is let go is never one anybody has not finished. */
    @Test
    fun aThousandRandomStatesNeverRemoveACopyOnePersonHasNotFinished() {
        val random = Random(2026)
        var removedSomething = false
        repeat(1000) {
            val profiles = (1..random.nextInt(1, 5)).map { "p$it" }
            val now = random.nextLong(0, 5 * DAY)
            val copies = (1..random.nextInt(1, 8)).map { n ->
                val audience = profiles.filter { random.nextInt(4) != 0 }.associateWith { random.nextBoolean() }
                FinishedCopy("c$n", random.nextInt(5) != 0, GB, audience, if (random.nextBoolean()) random.nextLong(0, 5 * DAY) else null)
            }
            val policy = FinishedPolicy.entries.random(random)
            val atStart = random.nextBoolean()
            val byId = copies.associateBy { it.id }
            val scheduled = FinishedCopies.toSchedule(policy, copies)
            val gone = FinishedCopies.toRemove(copies, now, atStart)
            val offered = FinishedCopies.offered(policy, copies).map { it.id }
            for (id in scheduled + gone + offered) {
                val chosen = byId.getValue(id)
                assertTrue(chosen.audience.isNotEmpty() && chosen.audience.values.all { it }, "$id was acted on while somebody had not finished it")
            }
            for (id in gone) {
                val chosen = byId.getValue(id)
                assertTrue(chosen.episode, "$id is a film")
                val due = assertNotNullLong(chosen.removalDueAtEpochMs, "$id was never chosen")
                assertTrue(atStart || now >= due, "$id went before its day and not at a start")
                removedSomething = true
            }
            if (policy != FinishedPolicy.REMOVE) assertTrue(scheduled.isEmpty(), "only the choice to remove chooses")
            // Undoable: withdrawing the choice leaves nothing to remove.
            assertTrue(FinishedCopies.toRemove(copies.map { it.copy(removalDueAtEpochMs = null) }, now, atStart).isEmpty())
        }
        assertTrue(removedSomething, "the random states must reach the removal at least once, or they prove nothing")
    }

    private fun assertNotNullLong(value: Long?, message: String): Long = value ?: error(message)

    // Is the copy still the right one? (DOWN-11) -------------------------------------------------

    private val server = SourceId("server")

    private fun version(id: String, height: Int = 1080, bytes: Long = 8 * GB, modified: Long = 1_000_000, codec: VideoCodec = VideoCodec.H264, bitDepth: Int = 8, range: DynamicRange = DynamicRange.SDR) = MediaVersion(
        id = VersionId(id),
        itemId = MediaId("film"),
        location = MediaLocation(server, "items/$id"),
        sizeBytes = bytes,
        modifiedAtEpochMs = modified,
        stream = StreamInfo(Container.MATROSKA, VideoStream(codec, height * 16 / 9, height, bitDepth, range), listOf(AudioStream(AudioCodec.AAC, 2, "eng")), durationMs = 120 * 60_000L),
        streamOrigin = StreamInfoOrigin.SOURCE,
    )

    private fun candidate(version: MediaVersion) = VersionCandidate(version, Availability.AVAILABLE, SourceLocality.LOCAL_NETWORK)

    @Test
    fun aChangedOriginMarksTheCopyAndAnUnchangedOneNeverDoes() {
        assertFalse(CopyFreshness.originChanged(100, 5_000, 100, 5_000))
        assertTrue(CopyFreshness.originChanged(100, 5_000, 101, 5_000), "its size changed")
        assertTrue(CopyFreshness.originChanged(100, 5_000, 100, 9_000), "its time changed")
        assertFalse(CopyFreshness.originChanged(100, 5_000, 100, 5_000 + CopyFreshness.TIME_TOLERANCE_MS), "two seconds is the rounding of some shares")
        assertFalse(CopyFreshness.originChanged(null, null, 999, 999), "what was not recorded is not known to have changed")
        assertFalse(CopyFreshness.originChanged(0, 0, 999, 999))
        assertFalse(CopyFreshness.originChanged(100, 5_000, 0, 0), "an origin that reports nothing now is not a change")
        val origin = version("a", bytes = 8 * GB, modified = 2_000_000)
        assertEquals(Staleness.ORIGIN_CHANGED, CopyFreshness.assess(8 * GB, 1_000_000, candidate(origin), emptyList(), Devices.laptop1080))
        assertEquals(Staleness.CURRENT, CopyFreshness.assess(8 * GB, 2_000_000, candidate(origin), emptyList(), Devices.laptop1080))
    }

    @Test
    fun aLargerFileThatPlaysNoBetterDoesNotMarkTheCopy() {
        val copy = version("a", 1080, bytes = 8 * GB)
        val remux = version("b", 1080, bytes = 30 * GB)
        assertNull(CopyFreshness.betterVersion(candidate(copy), listOf(candidate(remux)), Devices.laptop1080))
        assertEquals(Staleness.CURRENT, CopyFreshness.assess(8 * GB, 1_000_000, candidate(copy), listOf(candidate(remux)), Devices.laptop1080))
    }

    @Test
    fun aVersionThatClearlyPlaysBetterOnThisDeviceMarksTheCopyAndOneItCannotPlayDoesNot() {
        val hd = version("hd", 1080, bytes = 8 * GB)
        val uhd = version("uhd", 2160, bytes = 40 * GB, codec = VideoCodec.HEVC, bitDepth = 10, range = DynamicRange.HDR10)
        assertEquals("uhd", CopyFreshness.betterVersion(candidate(hd), listOf(candidate(uhd)), Devices.tv4kHdr)?.value)
        assertEquals(Staleness.BETTER_VERSION, CopyFreshness.assess(8 * GB, 1_000_000, candidate(hd), listOf(candidate(uhd)), Devices.tv4kHdr))
        assertNull(CopyFreshness.betterVersion(candidate(hd), listOf(candidate(uhd)), Devices.oldPhone), "a phone that cannot decode HEVC gains nothing from it")
    }

    // Versions of one work -----------------------------------------------------------------------

    private fun download(id: String, item: String, at: Long, bytes: Long = GB) = Download(
        id = id, itemId = MediaId(item), originVersionId = VersionId("v$id"), origin = MediaLocation(server, id), path = "$id.mkv",
        state = DownloadState.COMPLETED, bytesDownloaded = bytes, totalBytes = bytes, createdAtEpochMs = at, updatedAtEpochMs = at,
    )

    @Test
    fun copiesOfOneWorkAreOneCardWithTheirVersionsCounted() {
        val groups = DownloadGroups.byWork(listOf(download("c", "film2", 3), download("b", "film1", 2, 2 * GB), download("a", "film1", 1)))
        assertEquals(listOf("film1", "film2"), groups.map { it.itemId.value })
        assertEquals(2, groups.first().versions)
        assertEquals(3 * GB, groups.first().bytes)
        assertEquals(listOf("a", "b"), groups.first().copies.map { it.id })
        assertEquals(1, groups.last().versions)
    }

    // What a platform's readings make of the moment ------------------------------------------------

    @Test
    fun readingsBecomeConditionsAndWhatIsNotKnownAsksForNothing() {
        assertEquals(DeviceConditions.UNRESTRICTED, DeviceConditions.from(unmetered = null, batteryPercent = null, charging = false))
        assertEquals(false, DeviceConditions.from(unmetered = false, batteryPercent = 80, charging = false).unmetered)
        assertEquals(true, DeviceConditions.from(true, batteryPercent = 19, charging = false).batteryLow)
        assertEquals(false, DeviceConditions.from(true, batteryPercent = 20, charging = false).batteryLow)
        assertEquals(false, DeviceConditions.from(true, batteryPercent = 5, charging = true).batteryLow, "the charger lifts the wait")
        assertEquals(true, DeviceConditions.from(true, batteryPercent = 50, charging = false, systemSaysLow = true).batteryLow)
    }

    @Test
    fun onlyAnAutomaticCopyIsStoppedWhileRunningAndOnlyByTheDevice() {
        val metered = DeviceConditions(unmetered = false)
        val low = DeviceConditions(batteryLow = true)
        assertEquals(true, WaitRules.stopsRunning(true, metered))
        assertEquals(true, WaitRules.stopsRunning(true, low))
        assertEquals(false, WaitRules.stopsRunning(true, low.copy(charging = true)))
        assertEquals(false, WaitRules.stopsRunning(false, metered), "one the viewer asked for goes on")
        assertEquals(false, WaitRules.stopsRunning(true, DeviceConditions.UNRESTRICTED))
    }

    @Test
    fun theLimitAutomaticCopiesStopAtIsTheViewersOrATenthOfTheRoom() {
        assertEquals(5 * GB, WaitRules.limitBytes(5 * GB, 100 * GB))
        assertEquals(10 * GB, WaitRules.limitBytes(null, 100 * GB))
        assertEquals(WaitReason.OVER_LIMIT, WaitRules.waitingFor(true, DeviceConditions.UNRESTRICTED, 2 * GB, 4 * GB, 5 * GB, 50 * GB))
        assertNull(WaitRules.waitingFor(false, DeviceConditions.UNRESTRICTED, 2 * GB, 4 * GB, 5 * GB, 50 * GB), "by hand, the limit is told before, not enforced")
        assertEquals(WaitRules.Ask.OVER_LIMIT, WaitRules.asksBefore(false, DeviceConditions.UNRESTRICTED, 2 * GB, 4 * GB, 5 * GB))
    }
}
