package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.pressKey
import dev.reflux.core.input.InputSignal
import dev.reflux.core.input.Key
import dev.reflux.core.update.InstallKind
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.UpdateSupport
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/** A page scrolled down, left for another and come back to is where it was left. */
@OptIn(ExperimentalTestApi::class)
class ReturnPlaceTest {
    private fun DesktopComposeUiTest.focusedText(): String? = runCatching {
        onNode(isFocused()).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text
    }.getOrNull()

    private fun DesktopComposeUiTest.placeOf(text: String): Rect? =
        onAllNodes(hasText(text) or hasContentDescription(text)).fetchSemanticsNodes().map { it.boundsInRoot }.firstOrNull { !it.isEmpty }

    /** B-339: Back from a title found in Search is on that title, in the results as they stood, on a television and at a desk. */
    @Test
    fun searchIsComeBackToOnTheTitleThatWasOpened() {
        fun DesktopComposeUiTest.walk(app: AppState, press: (Key) -> Unit) {
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Search); app.searchQuery = "movies" }
            fun focused() = onAllNodes(isFocused()).fetchSemanticsNodes().firstOrNull()?.config?.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()
            await("results") { onAllNodes(hasText("results", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            var steps = 0
            while (steps++ < 8 && (focused() == null || steps < 5)) { press(Key.ARROW_DOWN); waitForIdle() }
            press(Key.ARROW_RIGHT); waitForIdle()
            val card = assertNotNull(focused(), "a result has focus")
            val at = placeOf(card)
            runOnIdle { app.activateFocused?.invoke() }
            await("the title") { app.navigator.current is Destination.Details }
            waitForIdle(); mainClock.advanceTimeBy(600); waitForIdle()
            runOnIdle { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }
            await("focus on $card again", state = { "focused: ${focused()}" }) { app.navigator.current == Destination.Search && focused() == card }
            waitForIdle(); mainClock.advanceTimeBy(600); waitForIdle()
            assertEquals(card, focused(), "and it stays there")
            assertEquals(at, placeOf(card), "the results stand where they stood")
        }
        television(populated()) { app -> walk(app) { runOnIdle { app.onKey(it) } } }
        screen(populated(), width = 1280, height = 720) { app -> walk(app) { runOnIdle { app.onSignal(InputSignal.KeyPress(it)); app.onKey(it) } } }
    }

    /** B-253: a version's notes are a page of their own, each change a stop, and none of them stands between a remote and the rest of About. */
    @Test
    fun aVersionsNotesAreReadToTheEndWithoutAPointerAndLeftToTheirRow() {
        val notes = "### Playback\n" + (1..40).joinToString("\n") { "- Change $it: a sentence long enough to be broken over more than one line of the page it is read on, as most of them are." }
        screen(populated(), FakePlatform(updates = UpdateSupport(InstallKind.WINDOWS_SETUP, whatsNew = notes)), width = 1280, height = 720) { app ->
            awaitText("Recently Added")
            runOnIdle { app.onSignal(InputSignal.KeyPress(Key.ARROW_DOWN)); app.navigator.open(Destination.SettingsPage(dev.reflux.ui.state.SettingsCategory.ABOUT)) }
            val row = "What's new in ${app.platform.build.version}"
            awaitText(row)
            runOnIdle { app.onKey(Key.ARROW_DOWN) }
            await("the build to have focus", state = { "focused: ${focusedText()}" }) { focusedText()?.startsWith("Reflux") == true }
            runOnIdle { app.onKey(Key.ARROW_DOWN) }
            await("the row of the notes", state = { "focused: ${focusedText()}" }) { focusedText() == row }
            onNode(isFocused()).performKeyInput { pressKey(androidx.compose.ui.input.key.Key.Enter) }
            await("the notes") { app.navigator.current == Destination.ReleaseNotes }
            waitForIdle()
            runOnIdle { app.onKey(Key.ARROW_DOWN) }
            for (change in 1..40) {
                await("change $change to be reached and in view", state = { "focused: ${focusedText()} at ${focusedText()?.let { placeOf(it) }}" }) {
                    focusedText()?.startsWith("\u2022 Change $change:") == true && placeOf(focusedText()!!)!!.let { it.top >= 0f && it.bottom <= 720f }
                }
                if (change < 40) runOnIdle { app.onKey(Key.ARROW_DOWN) }
            }
            runOnIdle { app.onKey(Key.ESCAPE) }
            await("focus back on the row", state = { "focused: ${focusedText()}" }) { app.navigator.current == Destination.SettingsPage(dev.reflux.ui.state.SettingsCategory.ABOUT) && focusedText() == row }
        }
    }

    /** With notes of any length, the rows below are a few stops away and come back to. */
    @Test
    fun aboutComesBackToTheRowItWasLeftFrom() {
        val notes = (1..170).joinToString("\n") { "- Change $it: a sentence long enough to be broken over more than one line of the page it is read on, as most of them are, so that the whole is many windows tall." }
        screen(populated(), FakePlatform(updates = UpdateSupport(InstallKind.WINDOWS_SETUP, whatsNew = notes)), width = 1280, height = 720) { app ->
            awaitText("Recently Added")
            runOnIdle { app.onSignal(InputSignal.KeyPress(Key.ARROW_DOWN)); app.navigator.open(Destination.SettingsPage(dev.reflux.ui.state.SettingsCategory.ABOUT)) }
            awaitText("What's new in ${app.platform.build.version}")
            runOnIdle { app.onKey(Key.ARROW_DOWN) }
            await("the build to have focus", state = { "focused: ${focusedText()}" }) { focusedText()?.startsWith("Reflux") == true }
            var presses = 0
            while (focusedText() != "Copyright and license" && presses++ < 6) {
                val from = focusedText()
                runOnIdle { app.onKey(Key.ARROW_DOWN) }
                await("focus to move on from $from", state = { "focused: ${focusedText()}" }) { focusedText() != from }
            }
            assertEquals("Copyright and license", focusedText())
            val left = assertNotNull(placeOf("Copyright and license"))
            onNode(isFocused()).performKeyInput { pressKey(androidx.compose.ui.input.key.Key.Enter) }
            await("the notice") { app.navigator.current is Destination.Notice }
            waitForIdle()
            runOnIdle { app.onKey(Key.ESCAPE) }
            waitForIdle()
            await("focus back on the row", state = { "focused: ${focusedText()}, the row at ${placeOf("Copyright and license")}, left at $left" }) { focusedText() == "Copyright and license" }
            assertEquals(left, placeOf("Copyright and license"))
        }
    }

    /** B-254: Back pressed before the page left has gone: that page is the one come back to, never made again, and has its row's focus back. */
    @Test
    fun backBeforeThePageHasGoneComesBackToTheRowToo() = screen(populated(), FakePlatform(), width = 1280, height = 720) { app ->
        awaitText("Recently Added")
        runOnIdle { app.onSignal(InputSignal.KeyPress(Key.ARROW_DOWN)); app.navigator.open(Destination.SettingsPage(dev.reflux.ui.state.SettingsCategory.ABOUT)) }
        awaitText("Help and feedback")
        waitForIdle()
        var presses = 0
        while (focusedText() != "Copyright and license" && presses++ < 8) { runOnIdle { app.onKey(Key.ARROW_DOWN) }; waitForIdle() }
        assertEquals("Copyright and license", focusedText())
        mainClock.autoAdvance = false
        onNode(isFocused()).performKeyInput { pressKey(androidx.compose.ui.input.key.Key.Enter) }
        mainClock.advanceTimeBy(80)
        runOnUiThread { assertEquals(true, app.navigator.current is Destination.Notice); app.onKey(Key.ESCAPE) }
        mainClock.advanceTimeBy(80)
        mainClock.autoAdvance = true
        await("focus back on the row", state = { "focused: ${focusedText()}" }) { app.navigator.current == Destination.SettingsPage(dev.reflux.ui.state.SettingsCategory.ABOUT) && focusedText() == "Copyright and license" }
    }

    /** By mouse: the last film of a list taller than the window, made a favorite on its page, and back. */
    @Test
    fun aLibraryComesBackToTheFilmItWasLeftFor() = comesBack { it.navigator.back() }

    /** The same, left with Escape after the mouse: from there on focus is shown, and showing it does not move the page to its top. */
    @Test
    fun aLibraryComesBackToTheFilmItWasLeftForByEscape() = comesBack { it.onSignal(InputSignal.KeyPress(Key.ESCAPE)); it.onKey(Key.ESCAPE) }

    private fun comesBack(back: (AppState) -> Unit) = populated().let { world -> screen(world, FakePlatform(), width = 1000, height = 620) { app ->
        awaitText("Recently Added")
        runOnIdle { app.onSignal(InputSignal.PointerMove(40f, 40f)); app.go(Destination.Movies) }
        awaitText("10 titles")
        val last = world.library.movies().map { it.item.title }.sorted().last()
        onAllNodes(hasContentDescription(last, substring = true))[0].performScrollTo()
        waitForIdle()
        val left = assertNotNull(onAllNodes(hasContentDescription(last, substring = true)).fetchSemanticsNodes().first().boundsInRoot)
        onAllNodes(hasContentDescription(last, substring = true))[0].performClick()
        await("the film's page") { app.navigator.current is Destination.Details }
        awaitText("Version")
        onAllNodes(hasContentDescription("Add to favorites") or hasText("Add to favorites"))[0].performClick()
        await("the favorite") { saysAnywhere("Remove from favorites") }
        runOnIdle { back(app) }
        awaitText("10 titles")
        mainClock.advanceTimeBy(2_000)
        waitForIdle()
        assertEquals(left, onAllNodes(hasContentDescription(last, substring = true)).fetchSemanticsNodes().firstOrNull()?.boundsInRoot, "the film is where it was left")
    } }
}
