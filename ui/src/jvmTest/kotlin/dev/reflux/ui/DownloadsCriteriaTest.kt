package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import dev.reflux.core.input.Key
import dev.reflux.core.model.MediaId
import dev.reflux.core.offline.DownloadState
import dev.reflux.library.FileDownloadStore
import dev.reflux.library.Offline
import dev.reflux.library.downloads
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** The Downloads page with a remote alone, and what is left of the viewer's choices after a restart. Rendered on a computer; no device. */
@OptIn(ExperimentalTestApi::class)
class DownloadsCriteriaTest {
    private fun said(node: SemanticsNode): String =
        (node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }).joinToString(" ")

    private fun DesktopComposeUiTest.focus(): SemanticsNode? = onAllNodes(isFocused()).fetchSemanticsNodes().firstOrNull()

    /** The page's own controls: everything that can be pressed right of the navigation. */
    private fun DesktopComposeUiTest.controls(): Set<String> =
        onAllNodes(hasClickAction()).fetchSemanticsNodes().filter { it.boundsInRoot.left >= PAGE_LEFT && it.boundsInRoot.height > 0f }.map(::said).filter { it.isNotBlank() }.toSet()

    /**
     * Every control of the page a remote can get to from where it is, each with the presses that lead there: from each control all four
     * directions are tried. A control is gone back to by asking for its focus; only presses count as ways.
     */
    private fun DesktopComposeUiTest.ways(app: AppState): Map<String, List<Key>> {
        val start = said(assertNotNull(focus()))
        val ways = linkedMapOf(start to emptyList<Key>())
        val open = ArrayDeque(listOf(start))
        while (open.isNotEmpty()) {
            val from = open.removeFirst()
            for (key in listOf(Key.ARROW_UP, Key.ARROW_DOWN, Key.ARROW_LEFT, Key.ARROW_RIGHT)) {
                focusOn { it == from }
                remote(app, key)
                val to = focus()?.takeIf { it.boundsInRoot.left >= PAGE_LEFT }?.let(::said) ?: continue
                if (to !in ways) { ways[to] = ways.getValue(from) + key; open += to }
            }
        }
        focusOn { it == start }
        return ways
    }

    /** Focus on the control [named], scrolled to where it is out of sight. */
    private fun DesktopComposeUiTest.focusOn(named: (String) -> Boolean) {
        val control = SemanticsMatcher("the control") { SemanticsProperties.Focused in it.config && it.boundsInRoot.left >= PAGE_LEFT && named(said(it)) }
        if (onAllNodes(control).fetchSemanticsNodes().isEmpty()) onNode(androidx.compose.ui.test.hasTestTag(dev.reflux.ui.screens.PAGE_LIST)).performScrollToNode(control)
        onAllNodes(control)[0].performSemanticsAction(SemanticsActions.RequestFocus)
        waitForIdle()
    }

    /** OK on the control [name] names; that a remote gets there is the first test's. */
    private fun DesktopComposeUiTest.ok(app: AppState, name: String) {
        focusOn { name in it }
        remote(app, Key.DPAD_CENTER)
    }

    /** AC-DOWN-03-1: a remote reaches every control of the page, and focus stays where it is when a copy completes. */
    @Test
    fun aRemoteReachesEveryControlAndACompletionDoesNotMoveFocus() {
        val downloads = DownloadsWorld()
        television(downloads.world, downloads.tvPlatform()) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            downloads.server.holds["ronin"] = CompletableDeferred()
            downloads.server.failing += "slow-horses-2-1"
            fun keep(items: List<MediaId>) = runBlocking { items.forEach { downloads.offline.enqueue(downloads.offline.planFor(listOf(it))) } }
            keep(listOf(downloads.episode(1, 1)))
            await("a finished copy") { app.library.downloads().any { it.state == DownloadState.COMPLETED } }
            keep(listOf(downloads.episode(2, 1)))
            await("a stopped copy") { app.library.downloads().any { it.state == DownloadState.FAILED } }
            keep(listOf(downloads.ronin))
            await("a running copy") { app.library.downloads().any { it.state == DownloadState.DOWNLOADING } }
            keep(listOf(downloads.episode(1, 2), downloads.episode(1, 3)))
            runOnIdle { app.navigator.open(Destination.Downloads) }
            await("focus on the page") { (focus()?.boundsInRoot?.left ?: 0f) >= PAGE_LEFT }

            val reached = ways(app).keys
            val named = listOf(
                "Pause all", "Retry all that stopped", "Pause the download of Ronin", "Cancel the download of Ronin", "Play Slow Horses, S1 · E1 · Good News About Hell", "Options for Slow Horses, S1 · E1 · Good News About Hell", "Select downloads", "Download settings",
                "Move Slow Horses, S1 · E2 · Half Loop down", "Move Slow Horses, S1 · E3 · In Perpetuity up", "S1 · E3 · In Perpetuity to the front",
                "Cancel the download of Slow Horses, S1 · E3", "S2 · E1 · Second 1 again", "Remove the download of Slow Horses, S2 · E1",
            )
            assertEquals(emptyList(), named.filter { name -> reached.none { name in it } }, "a remote reaches each of them: $reached")
            assertEquals(emptySet(), controls().filterTo(HashSet()) { it !in reached }, "and everything else in sight that can be pressed")

            focusOn { "Pause the download of Slow Horses, S1 · E3" in it }
            val at = focus()!!.let(::said)
            downloads.server.holds["slow-horses-1-3"] = CompletableDeferred()
            downloads.server.holds.remove("ronin")!!.complete(Unit)
            await("two more copies to finish") { app.library.downloads().count { it.state == DownloadState.COMPLETED } == 3 }
            waitForIdle()
            assertEquals(at, focus()?.let(::said), "focus is where the viewer left it")
            // The copy itself starts, which takes its line to another part of the page (B-337).
            await("it to start") { app.library.downloads().any { it.itemId == downloads.episode(1, 3) && it.state == DownloadState.DOWNLOADING } }
            waitForIdle()
            assertEquals(at, focus()?.let(::said), "its button still has it")
            downloads.server.release()
            await("it to finish") { app.library.downloads().count { it.state == DownloadState.COMPLETED } == 4 }
            await("its line to have focus among those kept", { focus()?.let(::said) }) { focus()?.let(::said)?.let { "Half Loop" !in it && "In Perpetuity" in it } == true }
        }
    }

    /** AC-DOWN-04-1, with keys alone: pausing one, giving one up and pausing all; what was paused is paused after a restart, and goes on. */
    @Test
    fun oneCopyAndAllOfThemAreHeldWithKeysAndAcrossARestart() {
        val downloads = DownloadsWorld()
        val library = downloads.world.library
        fun state(item: MediaId) = library.downloads().singleOrNull { it.itemId == item }?.state
        val (e1, e2, e3) = (1..3).map { downloads.episode(1, it) }
        television(downloads.world, downloads.tvPlatform()) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            downloads.server.holds["ronin"] = CompletableDeferred()
            runBlocking { listOf(downloads.ronin, e1, e2, e3).forEach { downloads.offline.enqueue(downloads.offline.planFor(listOf(it))) } }
            await("the film under way") { state(downloads.ronin) == DownloadState.DOWNLOADING }
            runOnIdle { app.navigator.open(Destination.Downloads) }
            await("focus on the page") { (focus()?.boundsInRoot?.left ?: 0f) >= PAGE_LEFT }

            ok(app, "Pause the download of Slow Horses, S1 · E1")
            await("one paused, alone") { state(e1) == DownloadState.PAUSED && state(e2) == DownloadState.QUEUED }
            ok(app, "Cancel the download of Slow Horses, S1 · E3")
            await("one given up, alone") { state(e3) == null && state(e2) == DownloadState.QUEUED }
            ok(app, "Pause all")
            await("all paused") { library.downloads().size == 3 && library.downloads().all { it.state == DownloadState.PAUSED } }
            downloads.server.release()
        }
        // The next start: a new engine over the same library and folder.
        val next = Offline(
            library, RoomyStore(FileDownloadStore(downloads.directory)), downloads.server.transport, downloads.world.registry::resolve, { testDevice },
            listOf("en"), downloads.world.registry::register, Dispatchers.Default,
        )
        television(downloads.world, FakePlatform(television = true, offline = next)) { app ->
            awaitText("Recently Added")
            runOnIdle { app.start(); next.start(app.scope) }
            waitForIdle()
            assertTrue(library.downloads().size == 3 && library.downloads().all { it.state == DownloadState.PAUSED }, "still paused: ${library.downloads().map { it.state }}")
            runOnIdle { app.navigator.open(Destination.Downloads) }
            await("focus on the page") { (focus()?.boundsInRoot?.left ?: 0f) >= PAGE_LEFT }
            ok(app, "Continue the download of Slow Horses, S1 · E1")
            await("one kept, alone") { state(e1) == DownloadState.COMPLETED && state(e2) == DownloadState.PAUSED }
            ok(app, "Resume all")
            await("all kept") { library.downloads().all { it.state == DownloadState.COMPLETED } }
        }
    }

    private companion object {
        /** Right of the television's rail, in pixels at its density. */
        const val PAGE_LEFT = 180f
    }
}
