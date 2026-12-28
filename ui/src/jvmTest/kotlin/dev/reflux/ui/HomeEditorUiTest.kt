package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.library.HomeLayout
import dev.reflux.library.HomeSection
import dev.reflux.library.activeProfile
import dev.reflux.library.createProfile
import dev.reflux.library.homeChoices
import dev.reflux.library.profileSetting
import dev.reflux.library.setProfileSetting
import dev.reflux.library.switchProfile
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.performScrollTo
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

    /** One of the ways back, from the sheet behind Reset, once the page has read that there is something to put back. */
    private fun DesktopComposeUiTest.reset(tag: String) {
        onAllNodes(hasTestTag("reset"))[0].performScrollTo().performClick()
        await("$tag offered") { onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty() }
        onAllNodes(hasTestTag(tag))[0].performClick()
        await("the sheet closed") { onAllNodes(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)).fetchSemanticsNodes().isEmpty() }
    }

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
    fun eachTitleOnceIsSwitchedOnHere() {
        val world = populated()
        screen(world, width = 1440, height = 3600) { app ->
            runOnIdle { app.navigator.open(Destination.HomeLayout) }
            await("the page") { has("Show each title once") }
            assertTrue(!world.library.homeChoices().noRepeats, "off until somebody wants it")
            onAllNodes(hasTestTag("no-repeats"))[0].performScrollTo().performClick()
            await("it is kept") { world.library.homeChoices().noRepeats }
            save("home-each-title-once")
        }
    }

    @Test
    fun aRowIsMovedHiddenAndRestoredByPointerOrTouchAndKept() {
        val world = populated()
        screen(world, width = 1440, height = 3600) { app ->
            runOnIdle { app.navigator.open(Destination.HomeLayout) }
            await("the page") { has("Highly Rated Unwatched") }
            assertTrue(has("Highly Rated Unwatched"), "the renamed row is named in the editor")
            // The recommended order is what the editor starts from.
            assertEquals(HomeSection.RECOMMENDED_ORDER, stored(world).order)
            sheetOf("continue")
            inSheet("Move down")
            await("moved") { stored(world).order.first() == HomeSection.RECENT }
            assertEquals(HomeSection.CONTINUE, stored(world).order[1])
            closeSheet(app)
            // Taken off where it stands: no menu between (B-349).
            onAllNodes(hasTestTag("remove:recent"))[0].performClick()
            await("hidden") { HomeSection.RECENT in stored(world).hidden }
            await("offered again under Add to Home") { has("Add Recently Added to Home") }
            assertTrue(world.library.profileSetting(HomeLayout.KEY)!!.startsWith("v2;"), "kept with its version")

            // The two restores are separate: the order first, hidden rows as they were.
            reset("restore-order")
            await("order restored") { stored(world).order == HomeSection.RECOMMENDED_ORDER }
            assertEquals(setOf(HomeSection.RECENT), stored(world).hidden)
            reset("restore-visibility")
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
            await("the page") { has("Reset Home") }
            sheetOf("movies")
            inSheet("Move up")
            await("moved") { stored(world).order.indexOf(HomeSection.MOVIES) == HomeSection.RECOMMENDED_ORDER.indexOf(HomeSection.MOVIES) - 1 }
            closeSheet(app)
            sheetOf("shows")
            inSheet("Remove from Home")
            await("the sheet closed") { onAllNodes(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)).fetchSemanticsNodes().isEmpty() }
            await("hidden") { HomeSection.SHOWS in stored(world).hidden }
            reset("restore-visibility")
            await("shown") { stored(world).hidden.isEmpty() }
            assertEquals(HomeSection.RECOMMENDED_ORDER.indexOf(HomeSection.MOVIES) - 1, stored(world).order.indexOf(HomeSection.MOVIES), "the order kept")
        }
    }

    /** B-312: near the foot of the window the menu ran past it, and its last action was a sliver. */
    @Test
    fun everyRowsMenuIsWholeInsideTheWindowWhereverTheRowIs() {
        for ((width, height) in listOf(1920 to 1200, 1280 to 720, 1000 to 480)) screen(populated(), width = width, height = height) { app ->
            runOnIdle { app.navigator.open(Destination.HomeLayout) }
            await("the page") { onAllNodes(hasTestTag("row:${HomeSection.RECOMMENDED_ORDER.first().key}")).fetchSemanticsNodes().isNotEmpty() }
            val inside = androidx.compose.ui.test.hasAnyAncestor(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET))
            var opened = 0
            // Genres opens in place, to be chosen from and ordered.
            for (section in HomeSection.RECOMMENDED_ORDER - HomeSection.GENRES) {
                val row = onAllNodes(hasTestTag("row:${section.key}")).fetchSemanticsNodes().singleOrNull()?.boundsInRoot ?: continue
                if (row.bottom > height || row.height < 40f) continue
                opened++
                sheetOf(section.key)
                waitForIdle()
                val menu = onAllNodes(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET))[0].fetchSemanticsNode().boundsInRoot
                assertTrue(menu.top >= 0f && menu.bottom <= height && menu.right <= width, "$width x $height, ${section.key} at $row: the menu is at $menu")
                val last = onAllNodes(inside and androidx.compose.ui.test.hasClickAction()).let { all -> all[all.fetchSemanticsNodes().size - 1] }
                last.performScrollTo()
                waitForIdle()
                val action = last.fetchSemanticsNode()
                assertEquals(action.size.height.toFloat(), action.boundsInRoot.height, 1f, "$width x $height, ${section.key}: the last action is whole")
                assertTrue(action.boundsInRoot.bottom <= menu.bottom + 1f, "and inside the menu")
                if (section == HomeSection.RECOMMENDED_ORDER.first() || row.bottom > height - 140) save("home-row-menu-$width-$height-${section.key}")
                closeSheet(app)
            }
            assertTrue(opened >= 2, "rows were in sight at $width x $height: $opened")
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
                // its cards; down from them is Move, which picks the row up on the page (B-349).
                press(app, GamepadButton.FACE_SOUTH)
                await("the sheet") { onAllNodes(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)).fetchSemanticsNodes().isNotEmpty() }
                press(app, GamepadButton.DPAD_DOWN)
                assertTrue(focusedIsInSheet(), "the first move went into the sheet")
                press(app, GamepadButton.DPAD_DOWN)
                assertEquals("Move", focusedName(), "down from the cards")
                press(app, GamepadButton.FACE_SOUTH)
                await("picked up") { has("1 of ") && onAllNodes(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)).fetchSemanticsNodes().isEmpty() }
                save("home-layout-tv-picked-up")
                press(app, GamepadButton.DPAD_DOWN)
                await("a place down") { has("2 of ") }
                assertEquals(HomeSection.CONTINUE, stored(world).order.first(), "nothing is kept until it is put down")
                press(app, GamepadButton.FACE_SOUTH)
                await("moved by the pad (television $television)") { stored(world).order.firstOrNull() == HomeSection.RECENT }
                assertEquals(HomeSection.CONTINUE, stored(world).order[1])
            }
            val other = populated()
            screen(other, FakePlatform(television = television), width = 960, height = 540) { app ->
                runOnIdle { app.navigator.open(Destination.HomeLayout) }
                await("the page") { has("Continue Watching") }
                waitForIdle()
                // Down to the second row, A opens its sheet; the first move goes into it, then down past Move to Remove
                // from Home, A: Recently Added is hidden, and nothing else.
                press(app, GamepadButton.DPAD_DOWN)
                press(app, GamepadButton.FACE_SOUTH)
                await("the sheet") { onAllNodes(hasTestTag(dev.reflux.ui.screens.DETAILS_SHEET)).fetchSemanticsNodes().isNotEmpty() }
                press(app, GamepadButton.DPAD_DOWN)
                assertTrue(focusedIsInSheet(), "the first move went into the sheet")
                repeat(2) { press(app, GamepadButton.DPAD_DOWN) }
                assertEquals("Remove from Home", focusedName(), "down past Move")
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
