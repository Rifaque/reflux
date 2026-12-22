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

    /** What's new in a version is longer than several windows, and stands above the rows a viewer goes into. */
    @Test
    fun aboutComesBackToTheRowItWasLeftFrom() {
        val notes = (1..170).joinToString("\n") { "- Change $it: a sentence long enough to be broken over more than one line of the page it is read on, as most of them are, so that the whole is many windows tall." }
        screen(populated(), FakePlatform(updates = UpdateSupport(InstallKind.WINDOWS_SETUP, whatsNew = notes)), width = 1280, height = 720) { app ->
            awaitText("Recently Added")
            runOnIdle { app.onSignal(InputSignal.KeyPress(Key.ARROW_DOWN)); app.navigator.open(Destination.About) }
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

    /** By mouse: the last film of a list taller than the window, made a favorite on its page, and back. */
    @Test
    fun aLibraryComesBackToTheFilmItWasLeftFor() = populated().let { world -> screen(world, FakePlatform(), width = 1000, height = 620) { app ->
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
        runOnIdle { app.navigator.back() }
        awaitText("10 titles")
        mainClock.advanceTimeBy(2_000)
        waitForIdle()
        assertEquals(left, onAllNodes(hasContentDescription(last, substring = true)).fetchSemanticsNodes().firstOrNull()?.boundsInRoot, "the film is where it was left")
    } }
}
