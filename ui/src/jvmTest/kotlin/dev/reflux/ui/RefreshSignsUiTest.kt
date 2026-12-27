package dev.reflux.ui

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import dev.reflux.library.PipelineActivity
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.coroutines.CoroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** A server that answers, waits or is away as a test says. */
private class Nas(val name: String = "Attic") : CatalogSource {
    @Volatile var online = true
    @Volatile var checking: CompletableDeferred<Unit>? = null
    @Volatile var reading: CompletableDeferred<Unit>? = null

    override val descriptor = SourceDescriptor(StableIds.sourceId("nas", name), "nas", name, SourceLocality.LOCAL_NETWORK, setOf(SourceCapability.PROVIDES_CATALOG))
    override suspend fun availability(): Availability {
        checking?.await()
        return if (online) Availability.AVAILABLE else Availability.UNAVAILABLE
    }
    override suspend fun playbackTarget(path: String) = PlaybackTarget("nas://$path")
    override fun catalog(): Flow<CatalogEntry> = flow { reading?.await() }
}

/**
 * One language for loading (UX-23) over a refresh that asks every source side by side (PERF-05): one sign for one thing that
 * happens, the result of what was asked for in words, and no source called away before it is.
 */
@OptIn(ExperimentalTestApi::class)
class RefreshSignsUiTest {
    private fun with(vararg sources: Nas): TestWorld = populated().also { world ->
        for (nas in sources) {
            world.registry.register(nas)
            world.library.addSource(nas, "nas")
        }
    }

    /** Every sign of work going on that moves: the loader, the pull's, and the navigation's mark. */
    private fun DesktopComposeUiTest.moving(): List<String> = onAllNodes(
        SemanticsMatcher("moves") { node ->
            node.config.getOrNull(SemanticsProperties.ProgressBarRangeInfo) == ProgressBarRangeInfo.Indeterminate ||
                node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("activity:") == true ||
                node.config.getOrNull(SemanticsProperties.ContentDescription)?.contains("Checking for changes") == true
        },
    ).fetchSemanticsNodes().map { it.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString().orEmpty() }

    /** Whatever is said stays under the test's eye: the signs change only with the frames it lets pass. */
    private fun DesktopComposeUiTest.settle(ms: Long = 1_000) {
        mainClock.advanceTimeBy(ms)
        waitForIdle()
    }

    private fun DesktopComposeUiTest.says(part: String) = onAllNodesWithText(part, substring = true).fetchSemanticsNodes().isNotEmpty()

    private fun phone(world: TestWorld, background: CoroutineDispatcher = Dispatchers.Default, test: DesktopComposeUiTest.(AppState) -> Unit) =
        screen(world, width = 412, height = 900, background = background) { app ->
            began = world.clock + 60_000
            world.clock = began
            runOnIdle { app.start() } // as a shell does
            test(app)
        }

    /** When the start being tested began: later than the reading that made its library. */
    private var began = 0L

    /**
     * The start has read every source, and nothing is being read. Nothing being read is not enough: that is so before the start
     * has begun its reading too, and what a test does to the files then is done under it.
     */
    private fun DesktopComposeUiTest.startIsOver(app: AppState) = await("the start to be over", { "${app.activity.value} ${app.library.sources()}" }) {
        app.activity.value == PipelineActivity.Idle && app.library.sources().all { (it.lastScanAtEpochMs ?: 0) >= began }
    }

    /** AC-UX-23-1, the start: a library that is being read for its first page has the loader, and the mark steps aside. */
    @Test
    fun aStartHasTheLoaderAlone() {
        // Held until the start has been looked at, however long that takes: not for a time the frames would have to beat.
        val looked = CountDownLatch(1)
        val slow = object : CoroutineDispatcher() {
            override fun dispatch(context: CoroutineContext, block: Runnable) = Dispatchers.IO.dispatch(context) {
                looked.await(30, TimeUnit.SECONDS)
                block.run()
            }
        }
        phone(with(), slow) { app ->
            runOnIdle { app.activityShown = MutableStateFlow(PipelineActivity.Scanning("Media")) }
            waitUntil("the loader", 5_000) { saysAnywhere("Loading your library") }
            settle()
            assertEquals(listOf("Loading your library"), moving())
            looked.countDown()
            awaitText("Recently Added")
            settle()
            assertEquals(listOf("Scanning Media"), moving())
        }
    }

    /** AC-UX-23-1 and 2: a pull has one sign, though a source is being read, and ends with its result. */
    @Test
    fun aPullHasOneSignAndEndsWithItsResult() {
        val nas = Nas()
        phone(with(nas)) { app ->
            awaitText("Recently Added")
            startIsOver(app)
            val gate = CompletableDeferred<Unit>()
            nas.reading = gate
            runOnIdle { app.pullToRefresh() }
            await("the server to be read") { app.activity.value is PipelineActivity.Scanning }
            settle()
            assertEquals(listOf("Checking for changes"), moving())
            gate.complete(Unit)
            awaitText("Your library is up to date.")
            settle()
            assertEquals(emptyList(), moving())
        }
    }

    /** AC-UX-23-1 and 3: reading without being asked has the small mark, after a moment; everything behind it has nothing. */
    @Test
    fun onlyReadingFilesHasTheMark() {
        val nas = Nas()
        phone(with(nas)) { app ->
            awaitText("Recently Added")
            startIsOver(app)
            nas.checking = CompletableDeferred()
            val asking = runOnIdle { app.refresh(nas.descriptor.id) }
            settle()
            assertEquals(emptyList(), moving(), "asking whether it is there is not scanning")
            val gate = CompletableDeferred<Unit>()
            nas.reading = gate
            nas.checking!!.complete(Unit)
            await("reading") { app.activity.value is PipelineActivity.Scanning }
            mainClock.autoAdvance = false
            mainClock.advanceTimeBy(200)
            assertEquals(emptyList(), moving(), "nothing that is over at once has a sign")
            mainClock.autoAdvance = true
            settle()
            assertEquals(listOf("Scanning Attic"), moving())
            gate.complete(Unit)
            await("the end") { asking.isCompleted }
            val shown = MutableStateFlow<PipelineActivity>(PipelineActivity.Idle)
            runOnIdle { app.activityShown = shown }
            for (step in listOf(PipelineActivity.Probing, PipelineActivity.FetchingMetadata, PipelineActivity.FetchingArtwork)) {
                shown.value = step
                settle()
                assertEquals(emptyList(), moving(), "$step fills the page, and has no sign")
            }
        }
    }

    /** AC-PERF-05-1 and AC-UX-23-1: with a server that does not answer the library is there, and the word is at the source. */
    @Test
    fun aServerNotHeardOfYetIsBeingCheckedAndTheLibraryIsThere() {
        val nas = Nas().apply { checking = CompletableDeferred() }
        phone(with(nas)) { app ->
            awaitText("Recently Added")
            settle()
            assertEquals(emptyList(), moving())
            runOnIdle { app.go(Destination.Sources) }
            awaitText("Attic")
            assertTrue(says("Checking…"))
            assertFalse(says("Can't be reached") || says("Not connected"))
            nas.checking!!.complete(Unit)
        }
    }

    /** AC-UX-23-4: a failure names the source and when it was last read, and Try again has a result of its own. */
    @Test
    fun aFailureNamesTheSourceAndTryAgainSaysWhatCameOfIt() {
        val nas = Nas()
        val world = with(nas)
        phone(world) { app ->
            awaitText("Recently Added")
            startIsOver(app)
            world.clock += 2 * 3_600_000
            nas.online = false
            val films = world.library.movies().size
            runOnIdle { app.pullToRefresh() }
            awaitText("Couldn't reach Attic. Last updated 2 hours ago.")
            assertEquals(films, world.library.movies().size)
            save("refresh-failed")
            nas.online = true
            // A screen reader meets the message once, and what can be done is done from it.
            val press = onNodeWithText("Couldn't reach Attic. Last updated 2 hours ago.").fetchSemanticsNode().config.getOrNull(SemanticsActions.OnClick)
            assertEquals("Try again", press?.label)
            onNodeWithText("Try again", useUnmergedTree = true).performClick()
            awaitText("Your library is up to date.")
            assertTrue(onAllNodesWithText("Try again", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
        }
    }

    /** AC-PERF-05-5: a refresh that reaches nobody says so once, and changes nothing on the page. */
    @Test
    fun aRefreshThatReachesNobodySaysSoOnce() {
        val all = listOf(Nas("Attic"), Nas("Cellar"), Nas("Shed"))
        val world = with(*all.toTypedArray())
        phone(world) { app ->
            awaitText("Recently Added")
            startIsOver(app)
            all.forEach { it.online = false }
            // A folder that holds nothing of what it did is a drive that is not mounted.
            world.mediaRoot().listFiles()!!.forEach { it.deleteRecursively() }
            val said = mutableListOf<String>()
            runOnIdle { app.pullToRefresh() }
            await("what came of it") { app.notice?.let { if (said.lastOrNull() != it) said += it } != null }
            settle(3_000)
            app.notice?.let { if (said.lastOrNull() != it) said += it }
            assertEquals(1, said.size, "$said")
            assertTrue(said.single().startsWith("Couldn't reach any of your 4 sources."), said.single())
            assertTrue(saysAnywhere("Recently Added"))
            assertEquals(11, world.library.movies().size + 1, "nothing was taken away")
        }
    }

    /** AC-UX-23-5: with motion reduced, each state is still said. */
    @Test
    fun everyStateHasItsWords() {
        for (activity in listOf(PipelineActivity.Scanning("Films"))) assertEquals("Scanning Films", activityLabel(activity, null))
        val nas = Nas()
        phone(with(nas)) { app ->
            awaitText("Recently Added")
            val gate = CompletableDeferred<Unit>()
            nas.reading = gate
            runOnIdle { app.pullToRefresh() }
            await("the sign to say what it is") { moving() == listOf("Checking for changes") }
            gate.complete(Unit)
            awaitText("Your library is up to date.")
        }
    }
}
