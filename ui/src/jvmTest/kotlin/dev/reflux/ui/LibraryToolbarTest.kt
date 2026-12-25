package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import dev.reflux.core.input.Key
import dev.reflux.ui.screens.PAGE_LIST
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.SettingsCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The toolbar of Movies, Shows and a pinned library: icons alone, and a field that opens from its icon. And pages that scroll beside their rows. */
@OptIn(ExperimentalTestApi::class)
class LibraryToolbarTest {
    private fun DesktopComposeUiTest.drawn(): List<String> =
        onAllNodes(androidx.compose.ui.test.SemanticsMatcher("any") { true }).fetchSemanticsNodes().filter { it.boundsInRoot.left > 250f && it.boundsInRoot.top < 220f }
            .flatMap { node -> node.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }

    private fun DesktopComposeUiTest.open(tag: String) = onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun theToolbarIsIconsAndItsFieldOpensFindsAndClosesWithoutTouchingTheRest() {
        screen(populated()) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Movies) }
            awaitText("Movies")
            await("the icon") { open("library:find-button") }
            assertFalse(open("library:find-field"), "no field until it is asked for")
            assertTrue(drawn().none { "Search" in it || "Sort" in it || "Filter" in it || "Find" in it }, "no words in the toolbar: ${drawn()}")
            save("toolbar-closed")
            val everything = app.library.movies().size
            onNodeWithTag("library:find-button").performClick()
            await("the field, ready to type in") { onAllNodes(isFocused() and hasTestTag("library:find-field")).fetchSemanticsNodes().isNotEmpty() }
            assertTrue(drawn().none { "Search" in it || "Find" in it }, "nor in the open field, which shows no placeholder: ${drawn()}")
            save("toolbar-open")
            onNodeWithTag("library:find-field").performTextInput("dune")
            await("found while typing") { saysAnywhere("Dune") && !saysAnywhere("Whiplash") }
            save("toolbar-found")
            assertTrue(open("library:find-button"), "the button that shows what was found stays in it")
            onNodeWithTag("library:find-close").performClick()
            await("everything again") { !open("library:find-field") && saysAnywhere("Whiplash") }
            assertEquals(everything, app.library.movies().size)
        }
    }

    @Test
    fun escapeClosesTheFieldAndNotThePage() {
        screen(populated()) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Movies) }
            await("the icon") { open("library:find-button") }
            onNodeWithTag("library:find-button").performClick()
            await("the field") { open("library:find-field") }
            onNodeWithTag("library:find-field").performTextInput("dune")
            remote(app, Key.ESCAPE)
            remote(app, Key.ESCAPE)
            await("closed") { !open("library:find-field") }
            assertEquals(Destination.Movies, app.navigator.current)
        }
    }

    @Test
    fun aFingerOpensAndClosesItOnAPhone() {
        screen(populated(), width = 412, height = 915) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Movies) }
            await("the icon") { open("library:find-button") }
            onNodeWithTag("library:find-button").performTouchInput { click() }
            await("the field") { open("library:find-field") }
            val field = onNodeWithTag("library:find").fetchSemanticsNode().boundsInRoot
            assertTrue(field.left >= 0f && field.right <= 412f, "on the screen: $field")
            save("toolbar-phone")
            onNodeWithTag("library:find-close").performTouchInput { click() }
            await("closed") { !open("library:find-field") }
        }
    }

    /** The empty sides of a wide window are part of the page: the wheel there scrolls it. */
    @Test
    fun theWheelBesideTheRowsScrollsThePage() {
        screen(populated(), width = 1600, height = 520) { app ->
            openSettings(app, SettingsCategory.APPEARANCE)
            fun heading() = onAllNodes(androidx.compose.ui.test.hasText("Media Atmosphere", substring = true)).fetchSemanticsNodes().firstOrNull()?.boundsInRoot?.top
            fun lead() = onAllNodes(androidx.compose.ui.test.hasText("Appearance")).fetchSemanticsNodes().firstOrNull()?.boundsInRoot?.top
            val before = lead()
            // Far to the right of the column of rows.
            onRoot().performMouseInput { moveTo(Offset(1560f, 300f)); scroll(3f) }
            waitForIdle()
            assertTrue(lead() != before, "the page moved: $before, ${lead()}, ${heading()}")
            assertTrue(open(PAGE_LIST))
        }
    }
}
