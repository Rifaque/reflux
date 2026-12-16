package dev.reflux.ui.state

import dev.reflux.core.input.Key
import dev.reflux.core.input.SemanticAction
import dev.reflux.core.playback.MasterVolume
import dev.reflux.ui.FakePlatform
import dev.reflux.ui.FakeSystemVolume
import dev.reflux.ui.TestWorld
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The desktop player's volume (PLAY-16, PLAY-17; D-58, D-59): where it is kept, that it never reveals the controls (B-207), and what
 * the viewer is told where the system's volume cannot be reached.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class VolumeSessionTest {
    private class Playing(val world: TestWorld, val platform: FakePlatform, val app: AppState) {
        val session: PlaybackSession get() = app.playback!!
        val player get() = platform.players.last()
    }

    private suspend fun TestScope.playing(master: FakeSystemVolume?): Playing {
        val world = TestWorld().apply { populate() }
        val platform = FakePlatform(masterVolume = master)
        val app = appState(world, platform)
        app.play(world.episodes("Breaking Bad")[0].item.id)
        runCurrent()
        return Playing(world, platform, app)
    }

    @Test
    fun aVolumeKeyWithHiddenControlsDoesNotRevealThem() = runTest {
        val playing = playing(master = null)
        val session = playing.session
        val interactions = session.interactions
        val position = playing.player.state.value.positionMs
        val nudge = session.volumeNudge

        assertTrue(playing.app.onKey(Key.ARROW_UP))
        assertTrue(playing.app.onKey(Key.ARROW_DOWN))
        assertTrue(playing.app.onKey(Key.M))
        assertEquals(interactions, session.interactions, "no interaction the controls would answer")
        assertEquals(nudge + 3, session.volumeNudge, "each change is what the indicator follows")
        assertEquals(position, playing.player.state.value.positionMs)
        assertEquals(95, playing.player.state.value.volume, "up at full stays, down is one step")
        assertTrue(playing.player.state.value.muted)
        assertEquals(null, session.menu, "nothing opens either")
    }

    @Test
    fun aVolumeKeyStillCountsAsStillWatching() = runTest {
        // Four unattended endings ask "Still watching?"; a volume key between them is the viewer being there.
        suspend fun ends(times: Int, between: (Playing) -> Unit): PlaybackSession {
            val playing = playing(master = null)
            repeat(times) { index ->
                if (index == times - 1) between(playing)
                playing.player.end()
                runCurrent()
                playing.session.upNext?.takeIf { !it.asks }?.let {
                    advanceTimeBy(it.totalMs + 1_000)
                    runCurrent()
                }
            }
            return playing.session
        }
        assertTrue(assertNotNull(ends(4) { }.upNext, "without any input the fourth asks").asks)
        val watched = ends(4) { it.session.handle(SemanticAction.VOLUME_UP) }
        assertFalse(watched.upNext?.asks == true, "after a volume key it does not")
    }

    @Test
    fun theSystemsVolumeIsWrittenThroughThePortAndTheEngineStaysFull() = runTest {
        val master = FakeSystemVolume(MasterVolume(60, false))
        val playing = playing(master)
        val session = playing.session
        assertEquals(100, playing.player.state.value.volume)

        session.handle(SemanticAction.VOLUME_UP)
        session.handle(SemanticAction.NAVIGATE_DOWN)
        session.handle(SemanticAction.NAVIGATE_DOWN)
        assertEquals(listOf("level 65", "level 60", "level 55"), master.writes)
        session.setVolume(30)
        session.handle(SemanticAction.MUTE)
        assertEquals(listOf("level 65", "level 60", "level 55", "level 30", "muted true"), master.writes)
        runCurrent()
        assertEquals(VolumeReading(30, muted = true, system = true), session.volumeReading())
        assertEquals(100, playing.player.state.value.volume, "never attenuated twice")
        assertFalse(playing.player.state.value.muted)

        session.handle(SemanticAction.MUTE)
        session.handle(SemanticAction.MUTE)
        session.handle(SemanticAction.VOLUME_UP)
        assertEquals(MasterVolume(35, false), master.volume.value, "raising the volume of a muted system unmutes it")
        assertEquals(100, playing.player.state.value.volume)
    }

    @Test
    fun anOutsideChangeIsShownAndNeverWrittenBack() = runTest {
        val master = FakeSystemVolume(MasterVolume(60, false))
        val playing = playing(master)
        runCurrent()
        val nudge = playing.session.volumeNudge
        val interactions = playing.session.interactions

        master.outside(42)
        runCurrent()
        assertEquals(VolumeReading(42, muted = false, system = true), playing.session.volumeReading())
        assertEquals(nudge + 1, playing.session.volumeNudge)
        assertEquals(interactions, playing.session.interactions, "and it does not bring the controls up")
        master.outside(42, muted = true)
        runCurrent()
        assertTrue(playing.session.volumeReading().muted)
        assertEquals(emptyList(), master.writes, "Reflux writes only what the viewer does")

        playing.session.close()
        runCurrent()
        assertEquals(emptyList(), master.writes, "and nothing when it closes")
        assertFalse(master.closed, "the port is the platform's")
    }

    @Test
    fun withoutTheSystemsVolumeTheEnginesOwnIsUsedAndSaidToBeSo() = runTest {
        for (master in listOf(null, FakeSystemVolume(null))) {
            val playing = playing(master)
            playing.session.handle(SemanticAction.NAVIGATE_DOWN)
            playing.session.handle(SemanticAction.MUTE)
            assertEquals(VolumeReading(95, muted = true, system = false), playing.session.volumeReading())
            assertEquals(95, playing.player.state.value.volume)
            assertEquals(emptyList(), master?.writes ?: emptyList(), "nothing is written to a volume that cannot be reached")
        }
    }

    @Test
    fun theVolumeSwitchesWhenTheSystemsGoesAndComesBack() = runTest {
        val master = FakeSystemVolume(MasterVolume(60, false))
        val playing = playing(master)
        val session = playing.session
        session.handle(SemanticAction.VOLUME_UP)
        runCurrent()
        assertEquals(65, session.volumeReading().level)

        master.unreachable()
        runCurrent()
        assertEquals(VolumeReading(100, muted = false, system = false), session.volumeReading(), "Reflux's own, as it was")
        session.handle(SemanticAction.VOLUME_DOWN)
        assertEquals(95, playing.player.state.value.volume)
        assertEquals(listOf("level 65"), master.writes, "the engine's volume is what moved")

        master.reachable(40)
        runCurrent()
        assertEquals(VolumeReading(40, muted = false, system = true), session.volumeReading())
        assertEquals(100, playing.player.state.value.volume, "back to full under the system's")
        session.handle(SemanticAction.VOLUME_UP)
        assertEquals(MasterVolume(45, false), master.volume.value)
    }

    @Test
    fun whatCarriesOverIsReffluxsOwnVolumeAndNotTheSystems() = runTest {
        val master = FakeSystemVolume(MasterVolume(60, false))
        val playing = playing(master)
        playing.session.setVolume(20)
        playing.session.close()
        runCurrent()
        assertEquals(100, playing.app.volume, "the system's volume is not Reflux's to carry over")
        assertEquals(MasterVolume(20, false), master.volume.value, "and it was left where the viewer put it")
    }

    @Test
    fun backClosesTheVolumeOverlayBeforeAnythingElse() = runTest {
        val playing = playing(null)
        val session = playing.session
        playing.platform.requestFullscreen(true)
        session.toggleVolumePanel()
        assertTrue(session.volumePanelOpen)
        assertEquals(BackRoute.APP, playing.app.backRoute)

        session.handle(SemanticAction.BACK)
        assertFalse(session.volumePanelOpen)
        assertTrue(playing.platform.fullscreen, "fullscreen is still there")
        assertEquals(PlayerPresentation.FULL, session.presentation)

        session.handle(SemanticAction.BACK)
        assertFalse(playing.platform.fullscreen, "the next Back is the one that leaves fullscreen")
    }

    @Test
    fun withTheOverlayOpenLeftAndRightMoveItsBarByFive() = runTest {
        val master = FakeSystemVolume(MasterVolume(60, false))
        val playing = playing(master)
        playing.session.toggleVolumePanel()
        playing.session.handle(SemanticAction.NAVIGATE_RIGHT)
        playing.session.handle(SemanticAction.SEEK_BACKWARD)
        playing.session.handle(SemanticAction.NAVIGATE_LEFT)
        assertEquals(listOf("level 65", "level 60", "level 55"), master.writes)
        assertEquals(0L, playing.player.state.value.positionMs, "and they do not seek")
    }

    @Test
    fun openingAListPutsTheOverlayAway() = runTest {
        val playing = playing(null)
        playing.session.toggleVolumePanel()
        playing.session.toggleMenu(PlayerMenu.SPEED)
        assertFalse(playing.session.volumePanelOpen)
        assertEquals(PlayerMenu.SPEED, playing.session.menu)
    }

    @Test
    fun aWheelStepIsAnyNumberOfPercentAndIsQuietLikeTheKeys() = runTest {
        val master = FakeSystemVolume(MasterVolume(60, false))
        val playing = playing(master)
        val interactions = playing.session.interactions
        val nudge = playing.session.volumeNudge
        playing.session.adjustVolume(2)
        playing.session.adjustVolume(-7)
        playing.session.adjustVolume(0)
        assertEquals(listOf("level 62", "level 55"), master.writes)
        assertEquals(interactions, playing.session.interactions)
        assertEquals(nudge + 2, playing.session.volumeNudge)
        assertEquals(100, playing.player.state.value.volume)

        val own = playing(null)
        own.session.adjustVolume(-3)
        assertEquals(97, own.player.state.value.volume, "Reflux's own, where the system's cannot be reached")
    }
}
