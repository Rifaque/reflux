package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isFocused
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.SettingsCategory
import dev.reflux.ui.state.limitAutomaticDownloads
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Runnable
import kotlin.coroutines.CoroutineContext
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * B-304: Settings, Downloads draws its first setting once what is kept has been read. On a device that reads slower than Reflux waits
 * for a page to start, focus stayed where the platform had put it, in the navigation. It goes to the setting when that is there.
 */
@OptIn(ExperimentalTestApi::class)
class SettingsArrivalFocusTest {
    /** Reads run at once until they are held, and those held run when they are let go. */
    private class Held : CoroutineDispatcher() {
        private val waiting = ArrayDeque<Pair<CoroutineContext, Runnable>>()
        private var holding = false
        override fun dispatch(context: CoroutineContext, block: Runnable) = synchronized(this) {
            if (holding) waiting += context to block else Dispatchers.Default.dispatch(context, block)
        }
        fun hold() = synchronized(this) { holding = true }
        fun letGo() = synchronized(this) {
            holding = false
            while (waiting.isNotEmpty()) waiting.removeFirst().let { (context, block) -> Dispatchers.Default.dispatch(context, block) }
        }
    }

    private fun DesktopComposeUiTest.pass(ms: Long) {
        waitForIdle()
        mainClock.advanceTimeBy(ms)
        waitForIdle()
    }

    /** Where focus is: the bounds of what has it. */
    private fun DesktopComposeUiTest.focusedAt() = onAllNodes(isFocused()).fetchSemanticsNodes().map { it.boundsInRoot }

    /** The page opens and is read in [readTakesMs]; [meanwhile] is what the viewer does before it is, and [then] what is looked at after. */
    private fun opensWithFocusOnThePage(
        television: Boolean, readTakesMs: Long, meanwhile: (AppState.() -> Unit)? = null, inPage: Boolean = true,
        then: DesktopComposeUiTest.(AppState, DownloadsWorld) -> Unit = { _, _ -> },
    ) {
        val downloads = DownloadsWorld()
        val reads = Held()
        val platform = if (television) downloads.tvPlatform() else downloads.platform
        screen(downloads.world, platform, width = 960, height = 600, background = reads) { app ->
            with(downloads) { begin(app) }
            fun press(button: GamepadButton) = runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
            runOnIdle { app.go(Destination.Settings) }
            await("Settings") { app.navigator.current == Destination.Settings }
            pass(700)
            press(GamepadButton.DPAD_DOWN)
            pass(700)
            reads.hold()
            // Time passes only as it is let: waiting for the page to be idle would use up what Reflux waits for its start.
            mainClock.autoAdvance = false
            // As on a device: the chosen row goes with its page, and the platform puts focus on the first control it finds.
            runOnIdle {
                app.navigator.open(Destination.SettingsPage(SettingsCategory.DOWNLOADS))
                app.focusNavigation?.invoke()
                app.onFocusPlacedByPlatform()
            }
            mainClock.advanceTimeBy(readTakesMs)
            meanwhile?.let { act ->
                runOnUiThread { app.act() }
                mainClock.advanceTimeBy(400)
            }
            val at = focusedAt()
            val before = app.focusInPageForTest?.invoke()
            reads.letGo()
            val end = System.nanoTime() + 20_000_000_000
            while (!saysAnywhere("Keep what's next ready")) {
                check(System.nanoTime() < end) { "the page was never read" }
                Thread.sleep(2)
                mainClock.advanceTimeByFrame()
            }
            mainClock.autoAdvance = true
            pass(1_000)
            assertEquals(Destination.SettingsPage(SettingsCategory.DOWNLOADS), app.navigator.current)
            assertEquals(inPage, app.focusInPageForTest?.invoke(), "television $television, read in $readTakesMs ms: focus is on the page (before the read: $before, at $at, now at ${focusedAt()})")
            if (!inPage) assertEquals(at, focusedAt(), "television $television: focus is where the viewer put it")
            then(app, downloads)
        }
    }

    private fun AppState.press(button: GamepadButton) = onGamepadButton(button, ControllerFamily.XBOX)

    /** Once the page has started, neither reading it again nor what it draws anew moves focus the viewer has moved, in the page or to the navigation. */
    private fun keepsWhereTheViewerWent(television: Boolean) = opensWithFocusOnThePage(television, readTakesMs = 1_500) { app, downloads ->
        fun readAgain(what: String) {
            val at = focusedAt()
            repeat(3) {
                runOnIdle { app.limitAutomaticDownloads((5L + it) shl 30) }
                pass(1_200)
            }
            assertEquals(at, focusedAt(), "television $television, $what: focus stays")
        }
        val first = focusedAt()
        runOnIdle { app.press(GamepadButton.DPAD_DOWN) }
        pass(700)
        assertTrue(focusedAt() != first, "the viewer moved on")
        readAgain("a setting further down")
        runOnIdle { app.press(GamepadButton.DPAD_LEFT) }
        pass(700)
        assertEquals(false, app.focusInPageForTest?.invoke(), "Left goes to the navigation")
        readAgain("the navigation")
        assertEquals(false, app.focusInPageForTest?.invoke(), "and is not brought back")
    }

    @Test fun onATelevisionFocusStaysWhereTheViewerPutIt() = keepsWhereTheViewerWent(television = true)
    @Test fun onATabletFocusStaysWhereTheViewerPutIt() = keepsWhereTheViewerWent(television = false)

    /** The viewer moves in the navigation while the page is still read: they are not taken from it when the page is there. */
    private fun leavesTheViewerInTheNavigation(television: Boolean) =
        opensWithFocusOnThePage(television, readTakesMs = 900, meanwhile = { press(GamepadButton.DPAD_UP) }, inPage = false)

    @Test fun aTelevisionLeavesTheViewerInTheNavigation() = leavesTheViewerInTheNavigation(television = true)
    @Test fun aTabletLeavesTheViewerInTheNavigation() = leavesTheViewerInTheNavigation(television = false)

    @Test fun aTelevisionThatReadsFast() = opensWithFocusOnThePage(television = true, readTakesMs = 100)
    @Test fun aTelevisionThatReadsSlowly() = opensWithFocusOnThePage(television = true, readTakesMs = 1_500)
    @Test fun aTabletThatReadsFast() = opensWithFocusOnThePage(television = false, readTakesMs = 100)
    @Test fun aTabletThatReadsSlowly() = opensWithFocusOnThePage(television = false, readTakesMs = 1_500)
}
