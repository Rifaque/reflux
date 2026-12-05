package dev.reflux.ui.state

import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.ui.FakePlatform
import dev.reflux.ui.TestWorld
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * RC 1 Part 2, I5: in the full player a controller's X takes the skip on offer (Skip intro, recap, credits), and only while it is
 * offered on screen. With nothing on offer, with a list open, or with Up Next in its corner, X does nothing to the playback.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SkipByControllerTest {
    // FakePlayer's chapters: Intro from 1:00, Part One from 2:30.
    private val inIntro = 70_000L
    private val introEnds = 150_000L

    @Test
    fun xTakesTheSkipOnOfferAndNothingElse() = runTest {
        val world = TestWorld().apply { populate() }
        val platform = FakePlatform()
        val app = appState(world, platform)
        app.play(world.movie("Heat").item.id)
        runCurrent()
        val session = assertNotNull(app.playback)
        val player = platform.players.last()

        // Before the intro: nothing on offer, and X changes nothing.
        player.playTo(20_000)
        assertNull(session.skippable())
        app.onGamepadButton(GamepadButton.FACE_WEST, ControllerFamily.XBOX)
        runCurrent()
        assertEquals(20_000, player.state.value.positionMs)
        assertNull(app.quickView, "the player has no Quick View")

        // In the intro, with a list open: the list has the buttons, and the offer is not shown.
        player.playTo(inIntro)
        assertNotNull(session.skippable())
        session.toggleMenu(PlayerMenu.SUBTITLES)
        app.onGamepadButton(GamepadButton.FACE_WEST, ControllerFamily.XBOX)
        runCurrent()
        assertEquals(inIntro, player.state.value.positionMs, "no skip from under a list")
        session.closeMenu()

        // In the intro, nothing in the way: X skips it, as the button would.
        app.onGamepadButton(GamepadButton.FACE_WEST, ControllerFamily.XBOX)
        runCurrent()
        assertEquals(introEnds, player.state.value.positionMs)
    }
}
