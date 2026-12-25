package dev.reflux.ui

import dev.reflux.ui.state.SettingsCategory
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import dev.reflux.core.input.Key
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import androidx.compose.ui.input.key.Key as ToolkitKey

/**
 * AC-UX-21-1: a movement is only drawing. After each one of docs/product/MOTION.md that a person sets off, focus and what the
 * focused control is called are read in the first frame that has the change, while it is still being drawn: who hears the screen
 * or presses the next key never waits for it. Pages: `PageMotionTest`; arrival on a title's page: `DetailsArrivalFocusTest`.
 */
@OptIn(ExperimentalTestApi::class)
class MovementFocusTest {
    private fun words(node: SemanticsNode): String {
        fun own(n: SemanticsNode): List<String> =
            n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() + n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
        return own(node).ifEmpty { node.children.flatMap(::own) }.joinToString(" ")
    }

    private fun DesktopComposeUiTest.focus(): SemanticsNode? = onAllNodes(isFocused()).fetchSemanticsNodes().lastOrNull()
    private fun DesktopComposeUiTest.focused(): String = focus()?.let(::words) ?: "nothing"

    private fun DesktopComposeUiTest.send(app: AppState, key: Key) {
        if (!runOnUiThread { app.onKey(key) }) {
            val toolkit = mapOf(Key.TAB to ToolkitKey.Tab, Key.ENTER to ToolkitKey.Enter, Key.SPACE to ToolkitKey.Spacebar)[key]
            if (toolkit != null) onAllNodes(isRoot())[0].performKeyInput { pressKey(toolkit) }
        }
        runOnUiThread { app.onKeyReleased(key) }
    }

    private fun DesktopComposeUiTest.tabTo(app: AppState, name: String) {
        val stops = mutableListOf(focused())
        while (name !in stops.last()) {
            assertTrue(stops.size < 130, "Tab does not get to \"$name\": $stops")
            send(app, Key.TAB)
            mainClock.advanceTimeBy(300)
            waitForIdle()
            stops += focused()
        }
    }

    /** Presses [key] and reads the screen in the first frame that has what it did, with the movement still to come; then lets it end. */
    private fun DesktopComposeUiTest.firstFrame(app: AppState, key: Key, read: DesktopComposeUiTest.() -> Unit) {
        mainClock.autoAdvance = false
        try {
            send(app, key)
            repeat(2) { mainClock.advanceTimeByFrame() }
            read()
        } finally {
            mainClock.autoAdvance = true
        }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
        read()
    }

    @Test
    fun whatChangesInPlaceKeepsFocusAndIsNamedAtOnce() = screen(populated(), FakePlatform()) { app ->
        awaitText("Recently Added")
        // An icon swapped for another, a circle that closes round a check: the heart and the watched mark.
        runOnIdle { app.navigator.open(Destination.Details(app.library.movies().first { it.item.title == "Heat" }.item.id)) }
        await("the page") { saysAnywhere("Add to favorites") }
        tabTo(app, "Add to favorites")
        firstFrame(app, Key.ENTER) { assertEquals("Remove from favorites", focused()) }
        tabTo(app, "Mark as watched")
        firstFrame(app, Key.ENTER) { assertEquals("Mark as unwatched", focused()) }

        // A switch's thumb, a value that steps.
        openSettings(app, SettingsCategory.APPEARANCE)
        tabTo(app, "Media Atmosphere")
        val was = focus()!!.config[SemanticsProperties.ToggleableState]
        firstFrame(app, Key.SPACE) {
            assertTrue("Media Atmosphere" in focused())
            assertEquals(if (was == ToggleableState.On) ToggleableState.Off else ToggleableState.On, focus()!!.config[SemanticsProperties.ToggleableState])
        }

        // A part of a page that opens, and closes: its heading keeps focus and says which.
        runOnIdle { app.go(Destination.Sources) }
        tabTo(app, "10 movies")
        fun state() = focus()!!.config.getOrNull(SemanticsProperties.StateDescription)
        val closed = state()
        firstFrame(app, Key.ENTER) {
            assertTrue("10 movies" in focused(), focused())
            assertTrue(state() != closed && saysAnywhere("Remove"), "open: ${state()}")
        }
        firstFrame(app, Key.ENTER) {
            assertTrue("10 movies" in focused(), focused())
            assertEquals(closed, state())
        }
    }

    @Test
    fun aPanelTakesTheNextKeyAndGivesFocusBackToWhatOpenedIt() = screen(populated(), FakePlatform()) { app ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Movies) }
        mainClock.advanceTimeBy(1_000)
        for ((opener, inside) in listOf("Sort: " to "Title, A to Z", "Filter, " to "")) {
            tabTo(app, opener)
            val from = focused()
            firstFrame(app, Key.ENTER) { assertTrue(app.viewPanel != null && focused() != "nothing", "$opener: ${focused()}") }
            assertTrue(inside in focused(), "in $opener: ${focused()}")
            firstFrame(app, Key.ESCAPE) { assertEquals(from, focused(), "back on what opened it") }
        }
        tabTo(app, "Heat, 1995")
        firstFrame(app, Key.MENU) { assertTrue(app.quickView != null) }
        assertTrue("Heat, 1995" !in focused(), "in Quick View: ${focused()}")
        firstFrame(app, Key.ESCAPE) { assertTrue("Heat, 1995" in focused(), "back on the card: ${focused()}") }
    }

    @Test
    fun aClearedFieldIsEmptyAndHasTheCaretAtOnce() = screen(populated(), FakePlatform()) { app ->
        awaitText("Recently Added")
        runOnIdle { app.go(Destination.Search) }
        await("the field") { onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty() }
        tabTo(app, "Search your library")
        onNode(isFocused()).performTextInput("arriv")
        await("found") { saysAnywhere("Arrival") }
        tabTo(app, "Clear search")
        firstFrame(app, Key.ENTER) {
            assertTrue("Search your library" in focused(), "the caret is back in the field: ${focused()}")
            assertEquals("", focus()!!.config.getOrNull(SemanticsProperties.EditableText)?.text, "and it is empty at once")
        }
    }
}
