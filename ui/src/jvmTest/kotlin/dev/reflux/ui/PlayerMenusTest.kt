package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputSignal
import dev.reflux.core.input.Key
import dev.reflux.ui.player.PLAYER_MENU
import dev.reflux.ui.player.SPEED_CHOICE
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.FullscreenMode
import dev.reflux.ui.state.PLAYBACK_DETAILS
import dev.reflux.ui.state.PlayerMenu
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The player's lists as RC 1 Part 2, B left them (docs/product/PLAYBACK.md, "The player's lists"): the playback details are
 * never an ordinary list, and are reached through Advanced, the last list, by every input; the episode browser lists the
 * season with the one playing marked; a phone's speed is one compact choice.
 */
@OptIn(ExperimentalTestApi::class)
class PlayerMenusTest {
    private fun DesktopComposeUiTest.has(description: String) = onAllNodes(hasContentDescription(description)).fetchSemanticsNodes().isNotEmpty()

    /** The tab names in the open list's panel. */
    private fun DesktopComposeUiTest.tabs(): Set<String> =
        onAllNodes(
            androidx.compose.ui.test.SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.Role, androidx.compose.ui.semantics.Role.Tab) and
                androidx.compose.ui.test.hasAnyAncestor(hasTestTag(PLAYER_MENU)),
        ).fetchSemanticsNodes().mapNotNull { node -> node.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.joinToString("") }.toSet()

    private fun DesktopComposeUiTest.playShow(app: AppState, platform: FakePlatform, episode: String = "S1 · E2 · Cat's in the Bag...") {
        awaitText("Recently Added")
        val show = app.library.shows().first { it.item.title == "Breaking Bad" }.item.id
        val second = app.library.showDetail(show)!!.seasons.first().episodes[1].item.id
        runOnIdle { app.play(second) }
        awaitText(episode)
        platform.players.last().apply { playTo(30_000) }.pause()
        waitForIdle()
    }

    /** The details are what [PLAYBACK_DETAILS] opens; their first heading is "How it plays". */
    private fun DesktopComposeUiTest.awaitDetails(app: AppState) {
        await("the playback details") { app.playback?.menu == PlayerMenu.INFO }
        awaitText("How it plays")
        assertTrue(has("Back to Advanced"), "the details have their own way back")
        assertTrue(tabs().isEmpty(), "the details are not a tab among the lists")
    }

    @Test
    fun aPointerFindsTheDetailsBehindAdvancedAndNowhereElse() {
        val platform = FakePlatform()
        screen(populated(), platform) { app ->
            playShow(app, platform)
            onNodeWithContentDescription("Subtitles").performClick()
            await("the lists") { app.playback?.menu == PlayerMenu.SUBTITLES }
            assertEquals(setOf("Episodes", "Chapters", "Audio", "Subtitles", "Speed", "Advanced"), tabs())
            assertFalse(saysAnywhere("Info") || saysAnywhere(PLAYBACK_DETAILS), "no details among the ordinary lists")
            onNodeWithText("Advanced").performClick()
            awaitText(PLAYBACK_DETAILS)
            onNodeWithText(PLAYBACK_DETAILS).performClick()
            awaitDetails(app)
            onNodeWithContentDescription("Back to Advanced").performClick()
            await("Advanced again") { app.playback?.menu == PlayerMenu.ADVANCED }
            // Nothing in the bar opens them: the episodes, chapters, tracks and speed have buttons; Advanced has none.
            assertTrue(has("Episodes") && has("Chapters") && has("Audio") && has("Playback speed"))
            assertFalse(has("Advanced") || has("Info") || has("More options"))
        }
    }

    @Test
    fun aKeyboardReachesTheDetailsWithOTheArrowsAndEnter() {
        val platform = FakePlatform()
        screen(populated(), platform) { app ->
            playShow(app, platform)
            runOnIdle { app.onKey(Key.O) }
            await("the lists") { app.playback?.menu == PlayerMenu.SUBTITLES }
            repeat(4) { runOnIdle { app.onKey(Key.ARROW_RIGHT) } }
            await("Advanced") { app.playback?.menu == PlayerMenu.ADVANCED }
            runOnIdle { app.onKey(Key.ENTER) }
            awaitDetails(app)
            runOnIdle { app.onKey(Key.ESCAPE) }
            await("Escape steps back") { app.playback?.menu == PlayerMenu.ADVANCED }
            runOnIdle { app.onKey(Key.ESCAPE) }
            await("closed") { app.playback?.menu == null }
            assertTrue(app.playback != null, "the player is still open")
        }
    }

    @Test
    fun aControllerReachesTheDetailsWithYTheDPadAndA() {
        val platform = FakePlatform()
        screen(populated(), platform) { app ->
            playShow(app, platform)
            val pad = ControllerFamily.XBOX
            runOnIdle { app.onGamepadButton(GamepadButton.FACE_NORTH, pad) }
            await("the lists") { app.playback?.menu == PlayerMenu.SUBTITLES }
            repeat(4) { runOnIdle { app.onGamepadButton(GamepadButton.DPAD_RIGHT, pad) } }
            await("Advanced") { app.playback?.menu == PlayerMenu.ADVANCED }
            runOnIdle { app.onGamepadButton(GamepadButton.FACE_SOUTH, pad) }
            awaitDetails(app)
            runOnIdle { app.onGamepadButton(GamepadButton.FACE_EAST, pad) }
            await("B steps back") { app.playback?.menu == PlayerMenu.ADVANCED }
        }
    }

    /** Everything the player does, with a controller and nothing else, while it plays and while it waits for data. */
    @Test
    fun aControllerAloneDoesEverythingThePlayerDoes() {
        val platform = FakePlatform(docksVideo = true)
        screen(populated(), platform) { app ->
            playShow(app, platform)
            val player = platform.players.last()
            val session = app.playback!!
            fun press(button: GamepadButton) { runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }; waitForIdle() }
            for (waiting in listOf(false, true)) {
                val step = if (waiting) "waiting" else "playing"
                runOnIdle { player.playTo(100_000); if (waiting) player.buffer() }
                press(GamepadButton.FACE_SOUTH)
                await("$step: A pauses") { player.state.value.status == dev.reflux.core.playback.PlayerStatus.PAUSED }
                press(GamepadButton.FACE_SOUTH)
                await("$step: and plays") { player.state.value.status != dev.reflux.core.playback.PlayerStatus.PAUSED }
                if (waiting) runOnIdle { player.buffer() }
                val from = player.state.value.positionMs
                press(GamepadButton.DPAD_RIGHT)
                await("$step: right is ten seconds on") { player.state.value.positionMs >= from + 9_000 }
                val volume = player.state.value.volume
                press(GamepadButton.DPAD_DOWN)
                await("$step: down is quieter") { player.state.value.volume < volume }
                press(GamepadButton.DPAD_UP)
                await("$step: up is louder") { player.state.value.volume == volume }
                // Every list, one after another, and out of them again.
                press(GamepadButton.FACE_NORTH)
                await("$step: the lists") { session.menu == PlayerMenu.SUBTITLES }
                val lists = buildSet { repeat(4) { press(GamepadButton.DPAD_LEFT) }; repeat(8) { session.menu?.let(::add); press(GamepadButton.DPAD_RIGHT) } }
                assertTrue(lists.containsAll(setOf(PlayerMenu.EPISODES, PlayerMenu.CHAPTERS, PlayerMenu.AUDIO, PlayerMenu.SUBTITLES, PlayerMenu.SPEED, PlayerMenu.ADVANCED)), "$step: $lists")
                press(GamepadButton.FACE_EAST)
                await("$step: B closes the lists") { session.menu == null }
                // Twice the speed is two choices away: the list, and a step in it. There is no held button for it (INPUT_MODEL.md).
                press(GamepadButton.FACE_NORTH)
                press(GamepadButton.DPAD_RIGHT)
                await("$step: the speeds") { session.menu == PlayerMenu.SPEED }
                press(GamepadButton.DPAD_DOWN)
                press(GamepadButton.FACE_SOUTH)
                await("$step: another speed") { player.state.value.speed != 1.0 }
                runOnIdle { session.setSpeed(1.0); session.closeMenu() }
                press(GamepadButton.SELECT)
                await("$step: View is fullscreen") { platform.fullscreen }
                press(GamepadButton.SELECT)
                await("$step: and back") { !platform.fullscreen }
                press(GamepadButton.FACE_EAST)
                await("$step: B is the mini-player") { app.docked === session }
                press(GamepadButton.STICK_RIGHT)
                await("$step: RS is the player again") { app.docked == null && app.playback === session }
            }
        }
    }

    /** B-262: the details are sentences; each is there whole, however many lines it takes. */
    @Test
    fun theDetailsAreNotCutShort() {
        val platform = FakePlatform()
        screen(populated(), platform, fontScale = 2f) { app ->
            playShow(app, platform)
            runOnIdle { app.playback!!.toggleMenu(PlayerMenu.INFO) }
            awaitDetails(app)
            save("playback-details")
            val lines = onAllNodes(androidx.compose.ui.test.hasAnyAncestor(hasTestTag(PLAYER_MENU)) and androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes().mapNotNull { node ->
                    val found = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
                    node.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult)?.action?.invoke(found)
                    found.firstOrNull()
                }
            assertTrue(lines.any { it.lineCount > 1 }, "a sentence longer than the panel is wide goes on below")
            assertEquals(emptyList(), lines.filter { it.isLineEllipsized(it.lineCount - 1) }.map { it.layoutInput.text.text })
        }
    }

    @Test
    fun aRemoteReachesTheDetailsWithDownTheDPadAndOk() = television(platform = FakePlatform(television = true)) { app ->
        val platform = app.platform as FakePlatform
        playShow(app, platform)
        // The lists named beneath the timeline are the ordinary ones.
        remote(app, Key.ARROW_DOWN)
        await("the lists") { app.playback?.menu == PlayerMenu.SUBTITLES }
        repeat(4) { remote(app, Key.ARROW_RIGHT) }
        await("Advanced") { app.playback?.menu == PlayerMenu.ADVANCED }
        remote(app, Key.DPAD_CENTER)
        awaitDetails(app)
        remote(app, Key.BACK)
        await("Back steps back") { app.playback?.menu == PlayerMenu.ADVANCED }
        remote(app, Key.BACK)
        await("closed") { app.playback?.menu == null }
        assertTrue(app.playback != null)
        assertEquals(0, onAllNodesWithText("Advanced").fetchSemanticsNodes().size, "the hints beneath the timeline do not name Advanced")
    }

    @Test
    fun theEpisodeBrowserListsTheSeasonAndChangesSeasonByTouch() {
        val platform = FakePlatform(systemVolume = true, fullscreenMode = FullscreenMode.LANDSCAPE)
        screen(populated(), platform, width = 412, height = 915) { app ->
            playShow(app, platform)
            onNodeWithContentDescription("Episodes").performTouchInput { click() }
            await("the browser") { app.playback?.menu == PlayerMenu.EPISODES }
            awaitText("Playing")
            for (episode in listOf("Pilot", "Cat's in the Bag...", "Cancer Man", "Gray Matter")) assertTrue(onAllNodesWithText(episode, substring = true).fetchSemanticsNodes().isNotEmpty(), episode)
            assertTrue(saysAnywhere("Change season"))
            onNodeWithText("Season 1").performTouchInput { click() }
            await("the seasons") { app.playback?.choosingSeason == true }
            onNodeWithText("Season 2").performTouchInput { click() }
            await("Season 2's episodes") { onAllNodesWithText("Grilled", substring = true).fetchSemanticsNodes().isNotEmpty() }
            assertFalse(saysAnywhere("Playing"), "nothing of this season is playing")
            onNodeWithText("S2 · E2 · Grilled").performTouchInput { click() }
            awaitText("S2 · E2 · Grilled")
            await("playing it") { app.playback?.subtitle == "S2 · E2 · Grilled" && app.playback?.menu == null }
        }
    }

    @Test
    fun aPhonesSpeedIsOneCompactChoiceInSightUprightAndSideways() {
        for ((width, height) in listOf(412 to 915, 915 to 412)) {
            val platform = FakePlatform(systemVolume = true, fullscreenMode = FullscreenMode.LANDSCAPE)
            screen(populated(), platform, width = width, height = height) { app ->
                playShow(app, platform)
                runOnIdle { app.onSignal(InputSignal.Touch) }
                runOnIdle { app.playback!!.toggleMenu(PlayerMenu.SPEED) }
                await("speed") { app.playback?.menu == PlayerMenu.SPEED }
                // Every speed is on screen at once, inside the window: no list to scroll.
                val grid = onNode(hasTestTag(SPEED_CHOICE)).fetchSemanticsNode().boundsInRoot
                assertTrue(grid.bottom <= height && grid.right <= width && grid.height < 160f, "the speeds fit in a compact block: $grid at $width × $height")
                for (speed in listOf("0.5×", "0.75×", "1×", "1.25×", "1.5×", "1.75×", "2×")) {
                    val chip = onNode(hasText(speed)).fetchSemanticsNode().boundsInRoot
                    assertTrue(chip.top >= grid.top && chip.bottom <= grid.bottom, "$speed is in the grid")
                }
                onNodeWithText("1.5×").performTouchInput { click() }
                await("1.5×") { platform.players.last().state.value.speed == 1.5 }
                assertNull(app.playback?.menu)
                save("phone-speed-${width}x$height")
            }
        }
    }

    @Test
    fun aTabletHasAButtonForEachListAndTheirTabsAreGrouped() {
        val platform = FakePlatform(systemVolume = true, fullscreenMode = FullscreenMode.LANDSCAPE)
        screen(populated(), platform, width = 1280, height = 800) { app ->
            playShow(app, platform)
            runOnIdle { app.onSignal(InputSignal.Touch) }
            for (control in listOf("Episodes", "Chapters", "Audio", "Subtitles", "Playback speed")) assertTrue(has(control), control)
            assertFalse(has("More options"))
            onNodeWithContentDescription("Audio").performTouchInput { click() }
            await("Audio") { app.playback?.menu == PlayerMenu.AUDIO }
            assertEquals(setOf("Episodes", "Chapters", "Audio", "Subtitles", "Speed", "Advanced"), tabs())
            save("tablet-player-lists")
        }
    }
}
