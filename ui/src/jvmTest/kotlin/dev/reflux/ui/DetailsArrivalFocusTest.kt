package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.graphics.toPixelMap
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import androidx.compose.ui.test.hasText
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.performScrollToIndex
import kotlin.test.Test
import kotlinx.coroutines.asCoroutineDispatcher
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * B-209: a film chosen with a remote opens its page, and focus goes into it. On Android the chosen card goes with the page it
 * was on, and the platform gives focus to the first control it finds, the navigation, before the details page has anything
 * to take it; a television's navigation widens while it has focus. Focus the platform placed is no choice of the viewer's
 * (B-155): the details page's first button takes it as it arrives, and the navigation is never opened by it.
 */
@OptIn(ExperimentalTestApi::class)
class DetailsArrivalFocusTest {
    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        waitForIdle()
        mainClock.advanceTimeBy(700)
        waitForIdle()
    }

    private fun choosingAFilmOpensItsPageWithFocusInIt(television: Boolean) {
        screen(populated(), FakePlatform(television = television), width = 960, height = 540) { app ->
            runOnIdle { app.go(Destination.Movies) }
            await("Movies") { app.navigator.current == Destination.Movies }
            awaitText("Arrival")
            press(app, GamepadButton.DPAD_DOWN)
            assertTrue(app.focusInPageForTest?.invoke() == true, "a film has focus on Movies")
            // A, and in the same moment what Android does as the card goes: focus to the navigation, placed by the platform.
            runOnIdle {
                app.onGamepadButton(GamepadButton.FACE_SOUTH, ControllerFamily.XBOX)
                app.focusNavigation?.invoke()
                app.onFocusPlacedByPlatform()
            }
            await("the details page") { app.navigator.current is Destination.Details }
            // The page is read from the library in real time, which a busy machine stretches; focus is judged once it is there.
            await("the page's main action") { onAllNodes(androidx.compose.ui.test.hasText("Play") and androidx.compose.ui.test.hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
            waitForIdle()
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            assertTrue(app.navigator.current is Destination.Details, "the details page stays open")
            assertTrue(app.focusInPageForTest?.invoke() == true, "focus is in the details page, not left in the navigation")
        }
    }

    /** B-211: down a details page and back up returns it to its true top, the header whole, as it was on arrival. */
    @Test
    fun upThroughADetailsPageComesBackToItsTop() {
        // A page taller than the window, or there is nothing to come back up through: a show's (its seasons and episodes) on both,
        // and on a television a film's as well. A phone's film page, with its picture above, fits 960 x 540 whole.
        // A television draws a tenth smaller (B-342), so its window is a tenth smaller too: 960 x 540 of its own units.
        for ((television, place) in listOf(true to Destination.Movies, true to Destination.Shows, false to Destination.Shows)) screen(populated(), FakePlatform(television = television), width = if (television) 864 else 960, height = if (television) 486 else 540) { app ->
            runOnIdle { app.go(place) }
            await("the grid") { app.navigator.current == place }
            awaitText(if (place == Destination.Movies) "Arrival" else "Breaking Bad")
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.FACE_SOUTH)
            await("the details page") { app.navigator.current is Destination.Details }
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            val atArrival = headerTop()
            repeat(8) { press(app, GamepadButton.DPAD_DOWN) }
            assertTrue(headerTop() < atArrival - 50f, "the page scrolled down (television $television, $place)")
            repeat(12) { press(app, GamepadButton.DPAD_UP) }
            val back = headerTop()
            onNode(pageList).performScrollToIndex(0)
            waitForIdle()
            assertEquals(headerTop(), back, 1f, "back at the top (television $television, $place)")
            assertEquals(back, atArrival, 1f, "the page arrived at its top (B-232; television $television, $place)")
        }
    }

    private val pageList = androidx.compose.ui.test.SemanticsMatcher("the page's list") {
        it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange) != null &&
            it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.CollectionInfo) != null
    }

    /** Where the page's first element, its header, begins on screen. */
    private fun DesktopComposeUiTest.headerTop(): Float =
        onAllNodes(androidx.compose.ui.test.SemanticsMatcher("anything") { true }, useUnmergedTree = true).fetchSemanticsNodes()
            .filter { it.config.contains(androidx.compose.ui.semantics.SemanticsProperties.Heading) }.minOfOrNull { it.boundsInRoot.top }
            // No heading left at all: a lazy page has let go of everything with one, far above.
            ?: Float.NEGATIVE_INFINITY

    /**
     * B-209 on a tablet (physical Pad 7, 2026-12-16): the rail never widened, but its current item showed its focus ring for up to
     * half a second while the details page arrived. Focus the platform placed is not drawn: the rail looks as it did before the press.
     */
    @Test
    fun theNavigationShowsNoFocusThePlatformPlacedThere() {
        screen(populated(), FakePlatform(), width = 960, height = 540) { app ->
            runOnIdle { app.go(Destination.Movies) }
            await("Movies") { app.navigator.current == Destination.Movies }
            awaitText("Arrival")
            press(app, GamepadButton.DPAD_DOWN)
            assertTrue(app.focusInPageForTest?.invoke() == true, "a film has focus on Movies")
            val rail = onNode(androidx.compose.ui.test.hasTestTag(NAVIGATION_RAIL), useUnmergedTree = true)
            val before = rail.captureToImage().toPixelMap()
            mainClock.autoAdvance = false
            runOnIdle {
                app.focusNavigation?.invoke()
                app.onFocusPlacedByPlatform()
            }
            repeat(3) { mainClock.advanceTimeByFrame() }
            val during = rail.captureToImage().toPixelMap()
            mainClock.autoAdvance = true
            var differ = 0
            // A ring is a bright line; a shade's gradient may differ by a level from one frame to the next, which is not seen.
            fun apart(a: androidx.compose.ui.graphics.Color, b: androidx.compose.ui.graphics.Color) =
                maxOf(kotlin.math.abs(a.red - b.red), kotlin.math.abs(a.green - b.green), kotlin.math.abs(a.blue - b.blue)) > 8f / 255f
            for (x in 0 until before.width) for (y in 0 until before.height) if (apart(before[x, y], during[x, y])) differ++
            assertTrue(differ < 20, "the rail drew focus it was given by the platform: $differ pixels changed")
        }
    }

    @Test
    fun onATelevision() = choosingAFilmOpensItsPageWithFocusInIt(television = true)

    @Test
    fun andWithAControllerOnADesk() = choosingAFilmOpensItsPageWithFocusInIt(television = false)

    /**
     * B-209 with a show whose season is read slowly (FR-01 holds what follows the season's line until it is known): the head of
     * the page does not wait for that read, so focus the platform put on the navigation is back in the page before the
     * episodes come, and stays. Held whole, the page left it on the navigation for as long as that read took as well (a Pad 7
     * walk, 2026-12-19). Every read is slowed, the page's own too: how long that takes is not what is measured.
     */
    @Test
    fun aShowWhoseSeasonIsReadSlowlyStillTakesFocusAsItArrives() {
        val downloads = DownloadsWorld()
        val pool = java.util.concurrent.Executors.newFixedThreadPool(2)
        val slow = java.util.concurrent.Executor { task -> pool.execute { Thread.sleep(150); task.run() } }.asCoroutineDispatcher()
        try {
            screen(downloads.world, downloads.tvPlatform(), width = 960, height = 540, background = slow) { app ->
                await("Home") { app.navigator.current == Destination.Home }
                press(app, GamepadButton.DPAD_DOWN)
                mainClock.autoAdvance = false
                runOnIdle {
                    app.navigator.open(Destination.Details(downloads.show))
                    app.focusNavigation?.invoke()
                    app.onFocusPlacedByPlatform()
                }
                var at = 0L
                var focusAt: Long? = null
                var episodesAt: Long? = null
                val outside = mutableListOf<Long>()
                // The reads are slowed in real time and the frames go by on the test's clock: the frames are counted until the
                // episodes come, and a few after, within a deadline of real time.
                val deadline = System.currentTimeMillis() + 30_000
                var after = 0
                while (System.currentTimeMillis() < deadline && (episodesAt == null || after++ < 40)) {
                    mainClock.advanceTimeByFrame()
                    Thread.sleep(5)
                    at += 16
                    val inPage = app.navigator.current is Destination.Details && app.focusInPageForTest?.invoke() == true
                    if (inPage && focusAt == null) focusAt = at
                    if (!inPage && focusAt != null) outside += at
                    if (episodesAt == null && onAllNodes(hasText("Good News About Hell", substring = true)).fetchSemanticsNodes().isNotEmpty()) episodesAt = at
                }
                mainClock.autoAdvance = true
                waitForIdle()
                assertTrue(app.navigator.current is Destination.Details, "the show's page stays open")
                assertTrue(focusAt != null && episodesAt != null && focusAt!! < episodesAt!!, "focus in the page (at $focusAt ms) before the episodes come (at $episodesAt ms)")
                assertTrue(outside.isEmpty(), "focus left the page again, at ms: $outside")
                assertTrue(app.focusInPageForTest?.invoke() == true, "focus is in the show's page")
            }
        } finally {
            pool.shutdownNow()
        }
    }
}
