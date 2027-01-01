package dev.reflux.ui

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import dev.reflux.library.createProfile
import dev.reflux.library.Library
import dev.reflux.library.profiles
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.homeModel
import dev.reflux.ui.state.pageState
import dev.reflux.ui.state.pageStateAfter
import dev.reflux.ui.state.rememberSearch
import dev.reflux.ui.state.searchDiscovery
import dev.reflux.ui.state.searchModel
import dev.reflux.ui.state.SearchScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.CoroutineContext
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Main pages keep what they showed (HOME-07): back at once, one read at a time, and never another profile's. */
@OptIn(ExperimentalTestApi::class)
class KeptPageUiTest {
    /** Library reads wait while this is shut: what is on screen then was not read again. */
    private class Gate : CoroutineDispatcher() {
        @Volatile private var shut: CountDownLatch? = null

        fun shut() { shut = CountDownLatch(1) }

        fun open() { shut?.countDown(); shut = null }

        override fun dispatch(context: CoroutineContext, block: Runnable) =
            Dispatchers.IO.dispatch(context, Runnable { shut?.await(); block.run() })
    }

    @Test
    fun comingBackShowsThePageInItsFirstFrame() {
        val gate = Gate()
        screen(populated(), background = gate) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Movies) }
            awaitText("10 titles")
            for ((there, says) in listOf(Destination.Home to "Recently Added", Destination.Movies to "10 titles")) {
                gate.shut()
                mainClock.autoAdvance = false
                runOnUiThread { app.go(there) }
                // One frame to compose the page that arrives, with no read answered.
                mainClock.advanceTimeByFrame()
                assertTrue(saysAnywhere(says), "$there in its first frame")
                mainClock.advanceTimeBy(2_000)
                assertFalse(saysAnywhere("Loading your library"), "and no loader, however long the read takes")
                mainClock.autoAdvance = true
                gate.open()
                waitForIdle()
            }
        }
    }

    /** A page whose first read waits for something ([pageStateAfter]): it reads once that is so, and reads anyway when it never is. */
    private fun waiting(ready: () -> Boolean, reads: AtomicInteger, atMostMs: Long? = null, test: androidx.compose.ui.test.DesktopComposeUiTest.(AppState, () -> Int?) -> Unit) {
        val shell = mutableStateOf<AppState?>(null)
        var shown: State<Int?>? = null
        screen(populated(), around = { content ->
            content()
            shell.value?.let { shown = if (atMostMs == null) it.pageStateAfter("waits", ready) { reads.incrementAndGet() } else it.pageStateAfter("waits", ready, atMostMs) { reads.incrementAndGet() } }
        }) { app ->
            mainClock.autoAdvance = false
            runOnUiThread { shell.value = app }
            test(app) { shown?.value }
        }
    }

    @Test
    fun aPageThatWaitsReadsOnlyOnceWhatItWaitsForIsSo() {
        val ready = mutableStateOf(false)
        val reads = AtomicInteger()
        // The wait is counted on the machine's own clock, whatever the test's does: longer here than a slow one takes to draw a second.
        waiting({ ready.value }, reads, atMostMs = 60_000) { _, shown ->
            mainClock.advanceTimeBy(1_000)
            // A read would be made off the interface's thread: give it the moment it needs.
            Thread.sleep(100)
            assertEquals(0, reads.get(), "no read while it waits")
            assertEquals(null, shown())
            mainClock.autoAdvance = true
            runOnIdle { ready.value = true }
            await("the read") { shown() != null }
            assertEquals(1, reads.get())
        }
    }

    @Test
    fun aPageThatWaitsForWhatNeverComesReadsAnyway() {
        val reads = AtomicInteger()
        waiting({ false }, reads) { _, shown ->
            mainClock.autoAdvance = true
            await("the read, after the wait") { shown() != null }
            assertEquals(1, reads.get())
        }
    }

    /** A page of the test's own, with a read the test can watch. */
    private fun probe(world: TestWorld, read: Library.() -> Int, atMostEveryMs: Long = 0, test: androidx.compose.ui.test.DesktopComposeUiTest.(AppState, () -> Int?) -> Unit) {
        val shell = mutableStateOf<AppState?>(null)
        var shown: State<Int?>? = null
        screen(world, around = { content ->
            content()
            shell.value?.let { shown = it.pageState("probe", atMostEveryMs = atMostEveryMs) { read() } }
        }) { app ->
            runOnIdle { shell.value = app }
            await("the first read") { shown?.value != null }
            test(app) { shown?.value }
        }
    }

    @Test
    fun aThousandChangesAreReadOneAtATimeAndTheLastIsShown() {
        val truth = AtomicInteger(0)
        val reading = AtomicInteger(0)
        val most = AtomicInteger(0)
        val reads = AtomicInteger(0)
        probe(populated(), {
            most.accumulateAndGet(reading.incrementAndGet(), ::maxOf)
            reads.incrementAndGet()
            val now = truth.get()
            Thread.sleep(5)
            reading.decrementAndGet()
            now
        }) { app, shown ->
            repeat(1_000) {
                truth.incrementAndGet()
                runOnUiThread { app.invalidate() }
            }
            await("the last state", { "${shown()} after ${reads.get()} reads" }) { shown() == 1_000 }
            assertEquals(1, most.get(), "reads at once")
            assertTrue(reads.get() < 1_000, "${reads.get()} reads for a thousand changes")
        }
    }

    /** AC-SEARCH-01-4: how often a page is renewed while the library keeps changing. */
    @Test
    fun aPageIsRenewedNoMoreOftenThanItSays() {
        val reads = AtomicInteger(0)
        probe(populated(), { reads.incrementAndGet() }, atMostEveryMs = 15_000) { app, _ ->
            val before = reads.get()
            repeat(60) {
                runOnUiThread { app.invalidate() }
                mainClock.advanceTimeBy(1_000)
                waitForIdle()
            }
            assertTrue(reads.get() - before in 1..5, "${reads.get() - before} renewals in a minute of changes")
        }
    }

    /** AC-SEARCH-01-2: what was searched before and what the library offers wait for no read once they were shown. */
    @Test
    fun searchOffersWhatItKnowsAtOnce() {
        val gate = Gate()
        val world = populated()
        world.library.rememberSearch("villeneuve")
        screen(world, background = gate) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Search) }
            awaitText("Genres")
            awaitText("villeneuve")
            runOnIdle { app.go(Destination.Movies) }
            awaitText("10 titles")
            gate.shut()
            mainClock.autoAdvance = false
            runOnUiThread { app.go(Destination.Search) }
            mainClock.advanceTimeByFrame()
            assertTrue(saysAnywhere("Genres") && saysAnywhere("villeneuve"), "in the first frame, with no read answered")
            mainClock.autoAdvance = true
            gate.open()
        }
    }

    /** AC-SEARCH-01-3, AC-SEARCH-02-1: a genre's count is what choosing it finds, and a suggestion finds something. */
    @Test
    fun everyCountIsWhatChoosingItFindsAndNoSuggestionFindsNothing() {
        val world = populated()
        for (title in listOf("Alien", "Heat", "Dune", "Arrival", "Interstellar", "The Matrix")) world.library.setWatched(world.movie(title).item.id, true)
        for (scope in SearchScope.entries) {
            val offered = world.library.searchDiscovery(scope)
            // No genre has three shows in this library: Shows is left with what search finds.
            if (scope != SearchScope.SHOWS) assertTrue(offered.genres.isNotEmpty(), "$scope offers genres")
            for (genre in offered.genres + offered.moreGenres) assertEquals(genre.count, world.library.searchModel(genre.name).cards.count { scope.admits(it.entry) }, "$scope, ${genre.name}")
            for (suggestion in offered.suggestions) assertTrue(world.library.searchModel(suggestion.query).cards.any { scope.admits(it.entry) }, "$scope, ${suggestion.title} finds nothing")
        }
    }

    @Test
    fun aReadThatFailsKeepsWhatWasShownAndTheNextOneCounts() {
        val answer = AtomicInteger(1)
        val failed = AtomicInteger(0)
        probe(populated(), { answer.get().also { if (it == 2) { failed.incrementAndGet(); error("the disk is busy") } } }) { app, shown ->
            answer.set(2)
            runOnIdle { app.invalidate() }
            await("the failure") { failed.get() > 0 }
            waitForIdle()
            assertEquals(1, shown(), "what was shown stays")
            answer.set(3)
            runOnIdle { app.invalidate() }
            await("the next read") { shown() == 3 }
        }
    }

    @Test
    fun anotherProfileNeverSeesTheKeptPages() {
        val gate = Gate()
        val world = populated()
        world.library.createProfile("Sam")
        world.library.progress(world.movie("Heat").item.id, 1_200_000, 10_200_000)
        screen(world, background = gate) { app ->
            awaitText("Continue Watching")
            runOnIdle { app.go(Destination.Movies) }
            awaitText("10 titles")
            assertTrue(app.keptPages.size >= 2, "Home and Movies are kept")
            runOnIdle { app.chooseProfile(world.library.profiles().first { it.name == "Sam" }) }
            await("Sam") { app.activeProfile?.name == "Sam" }
            gate.shut()
            runOnUiThread { app.go(Destination.Home) }
            mainClock.advanceTimeBy(1_000)
            assertFalse(saysAnywhere("Continue Watching"), "nothing of the former profile's Home while Sam's is read")
            gate.open()
            awaitText("Recently Added")
            assertFalse(saysAnywhere("Continue Watching"))
        }
    }

    /** AC-HOME-07-4: whatever happens to the library, no row names a work twice and nothing removed is left. */
    @Test
    fun noWorkIsThereTwiceAfterAHundredChanges() {
        val world = populated()
        val random = Random(7)
        val films = world.library.movies().map { it.item.id }
        repeat(100) {
            val film = films[random.nextInt(films.size)]
            world.clock += 60_000
            when (random.nextInt(5)) {
                0 -> world.library.setWatched(film, random.nextBoolean())
                1 -> world.library.setFavorite(film, random.nextBoolean())
                2 -> world.library.progress(film, random.nextLong(60_000, 3_000_000), 6_000_000)
                3 -> world.library.stopped(film, random.nextLong(60_000, 6_000_000), 6_000_000)
                else -> world.library.setFavorite(world.show("Severance").item.id, random.nextBoolean())
            }
            val home = world.library.homeModel(dev.reflux.library.RowFits(8, 4))
            for (row in home.rows) assertEquals(row.cards.map { it.id }.distinct(), row.cards.map { it.id }, "${row.title} after change $it")
            assertEquals(home.rows.map { it.id }.distinct(), home.rows.map { it.id })
            val watched = films.filter { id -> world.library.watchState(id)?.completed == true }.toSet()
            assertTrue(home.rows.filter { it.id == "unwatched" }.flatMap { it.cards }.none { card -> card.id in watched }, "a watched film left Ready to Watch")
        }
    }
}
