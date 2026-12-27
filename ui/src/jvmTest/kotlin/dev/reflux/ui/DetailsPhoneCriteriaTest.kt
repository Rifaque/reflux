package dev.reflux.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.unit.dp
import dev.reflux.core.offline.DownloadState
import dev.reflux.library.downloads
import dev.reflux.ui.screens.DETAILS_SHEET
import dev.reflux.ui.state.AccessibilityPreferences
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.asCoroutineDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The phone's episode list (DETAIL-04), criterion by criterion: large text, download state, and a turn of the screen. */
@OptIn(ExperimentalTestApi::class)
class DetailsPhoneCriteriaTest {
    private val pageList = SemanticsMatcher("the page's list") { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange) != null && it.config.getOrNull(SemanticsProperties.CollectionInfo) != null }
    private fun DesktopComposeUiTest.reach(matcher: SemanticsMatcher) {
        await("the page") { onAllNodes(pageList).fetchSemanticsNodes().isNotEmpty() }
        // The episodes come once the season's line is known (FR-01), after the head of the page: until then there is nothing
        // to scroll to.
        await("$matcher on the page") { runCatching { onNode(pageList).performScrollToNode(matcher) }.isSuccess }
        waitForIdle()
    }
    private fun DesktopComposeUiTest.has(description: String) = onAllNodes(hasContentDescription(description, substring = true)).fetchSemanticsNodes().isNotEmpty()
    private fun DesktopComposeUiTest.shows(text: String) = onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()

    /**
     * AC-DETAIL-04-2: at 200 % text a row grows and nothing overlaps: the rows keep their order without touching, the
     * words stay left of the row's button, and a row is taller than at normal size.
     */
    @Test
    fun atTwiceTheTextTheRowGrowsAndNothingOverlaps() {
        val world = populated()
        val show = world.show("Breaking Bad").item.id
        fun rows(scale: Float): Pair<List<androidx.compose.ui.geometry.Rect>, androidx.compose.ui.geometry.Rect> {
            var found = emptyList<androidx.compose.ui.geometry.Rect>()
            var button = androidx.compose.ui.geometry.Rect.Zero
            var words = androidx.compose.ui.geometry.Rect.Zero
            screen(world, FakePlatform(), 360, 780, fontScale = scale) { app ->
                runOnIdle { app.navigator.open(Destination.Details(show)) }
                reach(hasText("2. Cat", substring = true) and hasClickAction())
                found = (1..2).map { n -> onNode(hasText("$n. ", substring = true) and hasClickAction()).fetchSemanticsNode().boundsInRoot }
                words = onAllNodes(hasText("1. Pilot", substring = true), useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot
                button = onNodeWithContentDescription("More for 1. Pilot").fetchSemanticsNode().boundsInRoot
                save("episode-phone-row-text-${(scale * 100).toInt()}")
            }
            assertTrue(words.right <= button.left + 0.5f, "the words ($words) end before the button ($button) at $scale")
            return found to words
        }
        val (normal, _) = rows(1f)
        val (large, _) = rows(2f)
        assertTrue(large[0].height > normal[0].height, "the row grows: ${normal[0].height} to ${large[0].height}")
        assertTrue(large[0].bottom <= large[1].top + 0.5f, "rows do not overlap at 200 %: ${large[0]}, ${large[1]}")
        assertTrue(large.all { it.width <= 360f * 1f + 0.5f }, "nothing runs past the screen: $large")
    }

    /**
     * AC-DETAIL-04-3: what is kept of an episode is read in its row (its words, a mark, a ring while it comes), and is changed
     * from the row's sheet, over the same list: the page is never left.
     */
    /**
     * FR-01: the page does not move under a finger when what can be kept of the season is read, after the page itself. Reads are
     * slowed so the page's own arrives first, which is the order that moved the episodes 40 dp down mid-tap; the first
     * episode's button is where it was first drawn once every read is in.
     */
    @Test
    fun theEpisodesDoNotMoveWhenWhatCanBeKeptIsRead() {
        val downloads = DownloadsWorld()
        val pool = java.util.concurrent.Executors.newFixedThreadPool(2)
        val slow = java.util.concurrent.Executor { task -> pool.execute { Thread.sleep(40); task.run() } }.asCoroutineDispatcher()
        // The page is simply there, not growing into place: a row caught on the way would differ by the page's own movement.
        downloads.platform.accessibility = AccessibilityPreferences(reduceMotion = true)
        try {
            screen(downloads.world, downloads.platform, 360, 780, background = slow) { app ->
                awaitText("Recently Added")
                val more = hasContentDescription("More for ", substring = true)
                fun first() = onAllNodes(more).fetchSemanticsNodes().firstOrNull()?.boundsInRoot
                mainClock.autoAdvance = false
                runOnIdle { app.navigator.open(Destination.Details(downloads.show)) }
                // Frame by frame while the reads run off the main thread: at most ten seconds of the wall clock.
                val until = System.currentTimeMillis() + 10_000
                while (first() == null && System.currentTimeMillis() < until) { mainClock.advanceTimeByFrame(); Thread.sleep(5) }
                val drawn = first() ?: throw AssertionError("no episode drawn")
                mainClock.autoAdvance = true
                // The season's read is in once its line says what can be kept.
                await("the season's line") { onAllNodesWithText("Download season", substring = true).fetchSemanticsNodes().isNotEmpty() }
                waitForIdle()
                assertEquals(drawn, first(), "the first episode's button stays where it was first drawn")
            }
        } finally {
            pool.shutdownNow()
        }
    }

    /** The same where the page's reads come in from the last asked to the first: the header's Download then arrives after the season's line. */
    @Test
    fun theEpisodesStayWhereTheyAreWhicheverReadComesFirst() {
        val downloads = DownloadsWorld()
        val waiting = java.util.concurrent.LinkedBlockingDeque<Runnable>()
        val stop = java.util.concurrent.atomic.AtomicBoolean()
        val worker = kotlin.concurrent.thread(isDaemon = true) { while (!stop.get()) { Thread.sleep(60); waiting.pollLast()?.run() } }
        downloads.platform.accessibility = AccessibilityPreferences(reduceMotion = true)
        try {
            screen(downloads.world, downloads.platform, 360, 780, background = java.util.concurrent.Executor { waiting.put(it) }.asCoroutineDispatcher()) { app ->
                awaitText("Recently Added")
                val more = hasContentDescription("More for ", substring = true)
                fun first() = onAllNodes(more).fetchSemanticsNodes().firstOrNull()?.boundsInRoot
                runOnIdle { app.navigator.open(Destination.Details(downloads.show)) }
                await("an episode") { first() != null }
                val drawn = first()
                await("the header's Download") { onAllNodes(hasContentDescription("Download")).fetchSemanticsNodes().isNotEmpty() }
                await("every read") { waiting.isEmpty() }
                waitForIdle()
                assertEquals(drawn, first(), "the first episode's button stays where it was first drawn")
            }
        } finally {
            stop.set(true)
            worker.join()
        }
    }

    @Test
    fun downloadStateIsReadAndChangedWithoutLeavingTheList() {
        val downloads = DownloadsWorld()
        screen(downloads.world, downloads.platform, 360, 780) { app ->
            awaitText("Recently Added")
            with(downloads) { begin(app) }
            runOnIdle { app.navigator.open(Destination.Details(downloads.show)) }
            val row = hasText("2. Half Loop", substring = true) and hasClickAction()
            reach(row)
            fun state() = onNode(row).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)
            assertTrue(state() == null, "nothing kept yet: ${state()}")
            // Changed: Download in the row's sheet keeps the episode at once; no second sheet opens over the page.
            onNodeWithContentDescription("More for 2. Half Loop").performScrollTo().performClick()
            await("the sheet (a)", { app.navigator.current }) { onAllNodes(hasTestTag(DETAILS_SHEET)).fetchSemanticsNodes().isNotEmpty() }
            onNode(hasAnyAncestor(hasTestTag(DETAILS_SHEET)) and hasContentDescription("Download")).performSemanticsAction(SemanticsActions.OnClick)
            assertEquals(Destination.Details(downloads.show), app.navigator.current)
            assertFalse(app.offlineOpen, "no sheet to confirm")
            // Read: the row says it is on the device.
            reach(row)
            await("the row to say it is kept", { state() }) { state()?.contains("On this device") == true }
            assertEquals(Destination.Details(downloads.show), app.navigator.current)
            assertTrue(app.library.downloads().any { it.state == DownloadState.COMPLETED })
            // And the sheet says it too, beside the action that would remove it.
            reach(hasContentDescription("More for 2. Half Loop"))
            onNodeWithContentDescription("More for 2. Half Loop").performScrollTo().performClick()
            await("the sheet", { app.navigator.current }) { onAllNodes(hasTestTag(DETAILS_SHEET)).fetchSemanticsNodes().isNotEmpty() }
            assertTrue(onAllNodes(hasAnyAncestor(hasTestTag(DETAILS_SHEET)) and hasContentDescription("Manage download, On this device")).fetchSemanticsNodes().isNotEmpty())
            save("episode-phone-sheet-kept")
        }
    }

    /**
     * AC-DETAIL-04-4: an open description stays open when the screen turns, and again when it turns back. The turn is the
     * same page in another shape, as the toolkit lays it out; across a recreated activity the state is `rememberSaveable`'s,
     * keyed by the episode.
     */
    @Test
    fun anOpenDescriptionStaysOpenAfterARotation() {
        val world = populated()
        val show = world.show("Breaking Bad").item.id
        var landscape by mutableStateOf(false)
        screen(world, FakePlatform(), 780, 780, around = { content -> Box(Modifier.size(if (landscape) 780.dp else 360.dp, if (landscape) 360.dp else 780.dp)) { content() } }) { app ->
            runOnIdle { app.navigator.open(Destination.Details(show)) }
            val description = hasContentDescription("Description of 1. Pilot")
            reach(description)
            fun state() = onNode(description).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)
            onNode(description).performSemanticsAction(SemanticsActions.OnClick)
            await("it to open") { state() == "Shown in full" }
            runOnIdle { landscape = true }
            waitForIdle()
            reach(description)
            assertEquals("Shown in full", state(), "still open on its side")
            save("episode-phone-description-open-landscape")
            runOnIdle { landscape = false }
            waitForIdle()
            reach(description)
            assertEquals("Shown in full", state(), "and upright again")
        }
    }
}
