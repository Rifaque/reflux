package dev.reflux.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import dev.reflux.core.input.Key
import dev.reflux.core.playback.MasterVolume
import kotlin.test.Test

/** Renders for review (`-Preflux.screenshots`): the indicator over a bright and a dark frame, and the overlay. Nothing is asserted. */
@OptIn(ExperimentalTestApi::class)
class VolumeRendersTest {
    private fun indicator(name: String, frame: Color, level: Int, muted: Boolean = false) {
        val master = FakeSystemVolume(MasterVolume(level, muted))
        val platform = FakePlatform(masterVolume = master)
        screen(populated(), platform, 1280, 720, frame = frame) { app ->
            awaitText("Recently Added")
            runOnIdle { app.play(app.library.shows().first { it.item.title == "Breaking Bad" }.item.id) }
            awaitText("S1 · E1 · Pilot")
            platform.players.single().apply { playTo(95_000) }.play()
            waitForIdle()
            mainClock.autoAdvance = false
            mainClock.advanceTimeBy(6_000)
            runOnIdle { master.outside(level, muted) }
            runOnIdle { app.onKey(if (level >= 50) Key.ARROW_DOWN else Key.ARROW_UP) }
            mainClock.advanceTimeBy(400)
            save(name)
        }
    }

    @Test
    fun renders() {
        indicator("indicator-bright-high", Color(0xFFF2F0E8), 70)
        indicator("indicator-bright-low", Color(0xFFF2F0E8), 20)
        indicator("indicator-dark-high", Color(0xFF0A0C12), 70)
        indicator("indicator-dark-muted", Color(0xFF0A0C12), 30, muted = true)
        val platform = FakePlatform(masterVolume = FakeSystemVolume(MasterVolume(60, false)))
        screen(populated(), platform, 1280, 720, frame = Color(0xFF30343C)) { app ->
            awaitText("Recently Added")
            runOnIdle { app.play(app.library.shows().first { it.item.title == "Breaking Bad" }.item.id) }
            awaitText("S1 · E1 · Pilot")
            platform.players.single().apply { playTo(95_000) }.pause()
            waitForIdle()
            onNodeWithContentDescription("Volume, 60 percent").performClick()
            waitForIdle()
            save("overlay")
        }
    }
}
