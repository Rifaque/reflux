package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.library.HomeLayout
import dev.reflux.library.HomeSection
import dev.reflux.library.activeProfile
import dev.reflux.library.createProfile
import dev.reflux.library.profileSetting
import dev.reflux.library.setProfileSetting
import dev.reflux.library.switchProfile
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import androidx.compose.ui.semantics.getOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * HOME-12, D-70: Home's editor reorders rows, shows and hides them, and restores the recommended order and visibility, by
 * pointer and touch (a click is both), by a controller or remote's directions, and for each profile; what it does is kept.
 */
@OptIn(ExperimentalTestApi::class)
class HomeEditorUiTest {
    private fun stored(world: TestWorld) = HomeLayout.decode(world.library.profileSetting(HomeLayout.KEY))

    private fun DesktopComposeUiTest.has(words: String) =
        onAllNodes(hasContentDescription(words, substring = true) or hasText(words, substring = true)).fetchSemanticsNodes().isNotEmpty()

    /** Opens the sheet of the row [key], and waits for it. */
    private fun DesktopComposeUiTest.sheetOf(key: String) {
        onAllNodes(hasTestTag("row:$key"))[0].performClick()
        await("the sheet of $key") { onAllNodes(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)).fetchSemanticsNodes().isNotEmpty() }
    }

    /** Presses what a row's sheet offers, by its name. */
    private fun DesktopComposeUiTest.inSheet(action: String) =
        onAllNodes(androidx.compose.ui.test.hasAnyAncestor(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)) and hasContentDescription(action, substring = true))[0].performClick()

    private fun DesktopComposeUiTest.closeSheet(app: AppState) {
        runOnIdle { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }
        await("the sheet closed") { onAllNodes(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)).fetchSemanticsNodes().isEmpty() }
    }

    private fun DesktopComposeUiTest.focusedNode() = onAllNodes(androidx.compose.ui.test.isFocused(), useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()

    private fun DesktopComposeUiTest.focusedIsInSheet() = focusedNode()?.let { node ->
        generateSequence(node) { it.parent }.any { it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag) == dev.reflux.ui.screens.DETAILS_SHEET }
    } == true

    /** The name the focused control is said by, before what is said beneath it. */
    private fun DesktopComposeUiTest.focusedName() = focusedNode()?.let { node ->
        generateSequence(node) { it.parent }.firstNotNullOfOrNull { it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription)?.firstOrNull() }
            ?.substringBefore(",")
    }

    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        waitForIdle()
        mainClock.advanceTimeBy(300)
        waitForIdle()
    }

    @Test
    fun aRowIsMovedHiddenAndRestoredByPointerOrTouchAndKept() {
        val world = populated()
        screen(world, width = 1440, height = 3600) { app ->
            runOnIdle { app.navigator.open(Destination.HomeLayout) }
            await("the page") { has("Restore recommended order") }
            assertTrue(has("Highly Rated Unwatched"), "the renamed row is named in the editor")
            // The recommended order is what the editor starts from.
            assertEquals(HomeSection.RECOMMENDED_ORDER, stored(world).order)
            sheetOf("continue")
            inSheet("Move down")
            await("moved") { stored(world).order.first() == HomeSection.RECENT }
            assertEquals(HomeSection.CONTINUE, stored(world).order[1])
            closeSheet(app)
            sheetOf("recent")
            inSheet("Hide from Home")
            await("hidden") { HomeSection.RECENT in stored(world).hidden }
            await("listed under Not on Home") { has("Add Recently Added to Home") }
            assertTrue(world.library.profileSetting(HomeLayout.KEY)!!.startsWith("v2;"), "kept with its version")

            // The two restores are separate: the order first, hidden rows as they were.
            onAllNodes(hasTestTag("restore-order"))[0].performClick()
            await("order restored") { stored(world).order == HomeSection.RECOMMENDED_ORDER }
            assertEquals(setOf(HomeSection.RECENT), stored(world).hidden)
            onAllNodes(hasTestTag("restore-visibility"))[0].performClick()
            await("visibility restored") { world.library.profileSetting(HomeLayout.KEY) == null }
            assertEquals(HomeLayout.DEFAULT, stored(world))
            save("home-editor")
        }
    }

    @Test
    fun restoringTheVisibilityKeepsTheOrderTheViewerMade() {
        val world = populated()
        screen(world, width = 1440, height = 3600) { app ->
            runOnIdle { app.navigator.open(Destination.HomeLayout) }
            await("the page") { has("Restore recommended visibility") }
            sheetOf("movies")
            inSheet("Move up")
            await("moved") { stored(world).order.indexOf(HomeSection.MOVIES) == HomeSection.RECOMMENDED_ORDER.indexOf(HomeSection.MOVIES) - 1 }
            closeSheet(app)
            sheetOf("shows")
            inSheet("Hide from Home")
            await("hidden") { HomeSection.SHOWS in stored(world).hidden }
            // Pressed once the page offers it, as a viewer can: before the page has read the change, there is nothing to restore.
            await("the restore offered") { onAllNodes(hasTestTag("restore-visibility") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
            onAllNodes(hasTestTag("restore-visibility"))[0].performClick()
            await("shown") { stored(world).hidden.isEmpty() }
            assertEquals(HomeSection.RECOMMENDED_ORDER.indexOf(HomeSection.MOVIES) - 1, stored(world).order.indexOf(HomeSection.MOVIES), "the order kept")
        }
    }

    @Test
    fun aRemoteOrControllerMovesAndSwitchesRowsByDirections() {
        // A television's remote places focus on the first row by itself; off a television the first direction places it (not driven here).
        for (television in listOf(true)) {
            val world = populated()
            screen(world, FakePlatform(television = television), width = 960, height = 540) { app ->
                runOnIdle { app.navigator.open(Destination.HomeLayout) }
                await("the page") { has("Continue Watching") }
                waitForIdle()
                // The first row has focus; A opens its sheet. As with every panel over the page (B-109), the next move goes into it, on
                // its cards; down from them is Move down (the first row cannot move up).
                press(app, GamepadButton.FACE_SOUTH)
                await("the sheet") { onAllNodes(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)).fetchSemanticsNodes().isNotEmpty() }
                press(app, GamepadButton.DPAD_DOWN)
                assertTrue(focusedIsInSheet(), "the first move went into the sheet")
                press(app, GamepadButton.DPAD_DOWN)
                assertEquals("Move down", focusedName(), "down from the cards")
                press(app, GamepadButton.FACE_SOUTH)
                await("moved by the pad (television $television)") { stored(world).order.firstOrNull() == HomeSection.RECENT }
                assertEquals(HomeSection.CONTINUE, stored(world).order[1])
            }
            val other = populated()
            screen(other, FakePlatform(television = television), width = 960, height = 540) { app ->
                runOnIdle { app.navigator.open(Destination.HomeLayout) }
                await("the page") { has("Continue Watching") }
                waitForIdle()
                // Down to the second row, A opens its sheet; the first move goes into it, then down past Move up and Move down to Hide
                // from Home, A: Recently Added is hidden, and nothing else.
                press(app, GamepadButton.DPAD_DOWN)
                press(app, GamepadButton.FACE_SOUTH)
                await("the sheet") { onAllNodes(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)).fetchSemanticsNodes().isNotEmpty() }
                press(app, GamepadButton.DPAD_DOWN)
                assertTrue(focusedIsInSheet(), "the first move went into the sheet")
                repeat(3) { press(app, GamepadButton.DPAD_DOWN) }
                assertEquals("Hide from Home", focusedName(), "down past Move up and Move down")
                press(app, GamepadButton.FACE_SOUTH)
                await("hidden by the pad (television $television)") { stored(other).hidden.isNotEmpty() }
                assertEquals(setOf(HomeSection.RECENT), stored(other).hidden)
            }
        }
    }

    @Test
    fun eachProfileHasItsOwnLayout() {
        val world = populated()
        val library = world.library
        val first = library.activeProfile()
        val second = library.createProfile("Guest viewer")
        library.setProfileSetting(HomeLayout.KEY, HomeLayout.DEFAULT.toggled(HomeSection.QUALITY).encode())
        library.switchProfile(second)
        assertNull(library.profileSetting(HomeLayout.KEY), "another profile has stored nothing, and has the default")
        library.switchProfile(first)
        assertEquals(setOf(HomeSection.QUALITY), stored(world).hidden)
    }
}
