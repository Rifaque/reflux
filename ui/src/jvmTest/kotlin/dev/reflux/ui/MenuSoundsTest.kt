package dev.reflux.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputSignal
import dev.reflux.library.createProfile
import dev.reflux.library.setPin
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.MenuSound
import dev.reflux.ui.state.MenuSoundDesign
import dev.reflux.ui.state.MenuSounds
import dev.reflux.ui.state.SoundOutput
import java.io.File
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Reflux's menu sounds (F-007): what they are, when they are, and that they keep out of the way. */
@OptIn(ExperimentalTestApi::class)
class MenuSoundsTest {
    private class Out : SoundOutput {
        val played = mutableListOf<Pair<MenuSound, Float>>()
        override fun play(sound: MenuSound, pcm: ShortArray, gain: Float) { played += sound to gain }
    }

    private var clock = 0L

    private fun DesktopComposeUiTest.press(app: AppState, b: GamepadButton, wait: Long = 300) {
        runOnIdle { app.onGamepadButton(b, ControllerFamily.XBOX) }
        waitForIdle()
        Thread.sleep(wait)
    }

    private fun crossings(pcm: ShortArray, from: Float, to: Float): Int {
        val a = (pcm.size * from).toInt()
        val b = (pcm.size * to).toInt()
        return (a + 1 until b).count { (pcm[it - 1] < 0) != (pcm[it] < 0) }
    }

    @Test
    fun theyAreShortSoftAndWithoutAnEdge() {
        for (sound in MenuSound.entries) {
            val pcm = MenuSoundDesign.pcm(sound)
            val peak = pcm.maxOf { abs(it.toInt()) } / 32_768.0
            val rms = sqrt(pcm.sumOf { (it / 32_768.0) * (it / 32_768.0) } / pcm.size)
            val ms = pcm.size * 1_000 / MenuSoundDesign.RATE
            println("menu sound: $sound $ms ms, peak ${"%.1f".format(20 * log10(peak))} dBFS, rms ${"%.1f".format(20 * log10(rms))} dBFS")
            assertTrue(ms <= 160, "$sound is $ms ms")
            assertTrue(peak in 0.01..0.05, "$sound: far below what plays ($peak)")
            assertTrue(abs(pcm.first().toInt()) < 12 && abs(pcm.last().toInt()) < 12, "$sound begins and ends in silence")
            assertTrue(pcm.toList().zipWithNext().maxOf { (x, y) -> abs(x - y) } < peak * 32_768 * 0.45, "$sound has no step in it")
            assertTrue(abs(pcm.average()) < 40, "$sound is centred")
        }
        assertTrue(MenuSoundDesign.pcm(MenuSound.MOVE).size < MenuSoundDesign.pcm(MenuSound.OPEN).size / 3, "a move is the least of them")
        // In is a pluck that holds its note (B-217: no glide), out falls.
        fun pitch(s: MenuSound, a: Float, b: Float) = MenuSoundDesign.pcm(s).let { crossings(it, a, b) }
        val early = pitch(MenuSound.OPEN, 0.05f, 0.25f)
        val late = pitch(MenuSound.OPEN, 0.55f, 0.75f)
        assertTrue(abs(late - early) <= maxOf(1, early / 10), "open holds its note: $early, then $late")
        assertTrue(pitch(MenuSound.CLOSE, 0.55f, 0.75f) < pitch(MenuSound.CLOSE, 0.05f, 0.25f), "close falls")
        assertEquals(MenuSound.entries.size, MenuSound.entries.map { MenuSoundDesign.pcm(it).toList() }.toSet().size, "each its own")
    }

    @Test
    fun ticksDoNotTrailBehindMovesThatStopped() {
        // B-345: a television is up to 208 ms behind what it is told to play. Whatever the pace, no more than one tick is on that way.
        for (pace in listOf(16L, 50L, 110L, 150L, 190L, 250L)) {
            val at = mutableListOf<Long>()
            val sounds = MenuSounds({ object : SoundOutput { override fun play(sound: MenuSound, pcm: ShortArray, gain: Float) { at += clock } } }, { clock })
            clock += 5_000
            repeat(60) { sounds.play(MenuSound.MOVE); clock += pace }
            val stopped = clock
            assertTrue(at.count { stopped - it < 200 } <= 1, "$pace ms: ${at.count { stopped - it < 200 }} on their way")
            assertTrue(at.size >= (60 * pace / 400).toInt(), "$pace ms: still heard while it goes on, ${at.size}")
            // Slow presses, each on its own, are each heard at once and in full.
            clock += 400
            val before = at.size
            repeat(5) { sounds.play(MenuSound.MOVE); clock += 300 }
            assertEquals(5, at.size - before, "$pace")
        }
    }

    @Test
    fun rapidMovesAreFewAndSoftAndNeverBesideAnother() {
        val out = Out()
        val sounds = MenuSounds({ out }, { clock })
        // A held direction repeats about every 110 ms, a fast hand taps every 50.
        repeat(40) { sounds.play(MenuSound.MOVE); clock += 50 }
        assertTrue(out.played.size <= 20, "${out.played.size} ticks of 40 moves")
        assertEquals(1f, out.played.first().second)
        assertTrue(out.played.drop(1).all { it.second < 0.5f }, "soon hardly there")
        clock += 1_000
        out.played.clear()
        sounds.play(MenuSound.OPEN)
        sounds.play(MenuSound.MOVE)
        assertEquals(listOf(MenuSound.OPEN), out.played.map { it.first }, "no tick beside it")
    }

    @Test
    fun withoutAWayToPlayOrWithOneThatFailsNothingHappens() {
        MenuSounds({ null }, { clock }).let { none ->
            assertFalse(none.available)
            MenuSound.entries.forEach(none::play)
        }
        MenuSounds({ object : SoundOutput { override fun play(sound: MenuSound, pcm: ShortArray, gain: Float) = error("no device") } }, { clock }).play(MenuSound.MOVE)
    }

    @Test
    fun aControllerHearsWhereItIsGoing() {
        val platform = FakePlatform().apply { heard = mutableListOf() }
        val heard = platform.heard!!
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.DPAD_DOWN)
            assertTrue(heard.isNotEmpty() && heard.all { it.first == MenuSound.MOVE }, "moves: $heard")
            heard.clear()
            press(app, GamepadButton.FACE_SOUTH)
            await("details") { app.navigator.current is Destination.Details || app.navigator.path.size > 1 }
            assertEquals(MenuSound.OPEN, heard.lastOrNull()?.first, "a page opening: $heard")
            heard.clear()
            press(app, GamepadButton.FACE_EAST)
            await("home") { app.navigator.current == Destination.Home }
            assertEquals(listOf(MenuSound.CLOSE), heard.map { it.first })
            heard.clear()
            press(app, GamepadButton.START)
            press(app, GamepadButton.START)
            assertEquals(listOf(MenuSound.CLOSE, MenuSound.OPEN), heard.map { it.first }, "the sidebar shrinks and widens")
            heard.clear()
            // Against the edge of a page: no noise.
            repeat(12) { press(app, GamepadButton.DPAD_UP, 20) }
            heard.clear()
            press(app, GamepadButton.DPAD_UP)
            assertTrue(heard.isEmpty(), "an edge is silent: $heard")
        }
    }

    /** A computer's own arrows and Enter, and a remote's OK (which the toolkit presses), are heard; the keyboard's edge is not. */
    @Test
    fun arrowsAndEnterAreHeardAndTheKeyboardsEdgeIsNot() {
        val platform = FakePlatform().apply { heard = mutableListOf() }
        val heard = platform.heard!!
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            // As a shell hands keys on: to Reflux first, then to the toolkit.
            fun arrow(key: dev.reflux.core.input.Key) { runOnIdle { app.onKey(key) }; waitForIdle(); Thread.sleep(200) }
            arrow(dev.reflux.core.input.Key.ARROW_DOWN)
            arrow(dev.reflux.core.input.Key.ARROW_DOWN)
            assertTrue(heard.any { it.first == MenuSound.MOVE }, "arrows: $heard")
            heard.clear()
            arrow(dev.reflux.core.input.Key.ARROW_DOWN)
            heard.clear()
            arrow(dev.reflux.core.input.Key.ENTER)
            onRoot().performKeyInput { pressKey(androidx.compose.ui.input.key.Key.Enter) }
            waitForIdle()
            await("what Enter did") { heard.isNotEmpty() }
            assertEquals(listOf(MenuSound.OPEN), heard.map { it.first }, "Enter on a card opens its page, however long it is held")
            // Nothing pressed, nothing heard: K is a letter here.
            heard.clear()
            arrow(dev.reflux.core.input.Key.K)
            assertTrue(heard.isEmpty(), "$heard")
        }
        screen(populated(), platform) { app ->
            awaitText("Recently Added")
            press(app, GamepadButton.DPAD_DOWN)
            runOnIdle { app.openKeyboard(dev.reflux.ui.state.KeyboardRequest(this, "Name", dev.reflux.ui.state.InputKind.NAME, { "" }, { }, {})) }
            await("the keyboard") { app.keyboard != null }
            repeat(3) { press(app, GamepadButton.DPAD_UP, 150) }
            heard.clear()
            press(app, GamepadButton.DPAD_UP)
            assertTrue(heard.isEmpty(), "the edge: $heard")
        }
    }

    @Test
    fun aMouseAndAFingerHearNothingAndNeitherDoesAnyoneWhoTurnedThemOff() {
        val platform = FakePlatform().apply { heard = mutableListOf() }
        val world = populated()
        screen(world, platform) { app ->
            awaitText("Recently Added")
            onRoot().performMouseInput { moveTo(Offset(600f, 780f)); click() }
            waitForIdle()
            runOnIdle { app.onSignal(InputSignal.Touch) }
            runOnIdle { app.go(Destination.Movies) }
            waitForIdle()
            assertTrue(platform.heard!!.isEmpty(), "${platform.heard}")
            runOnIdle { app.setMenuSounds(false) }
            press(app, GamepadButton.DPAD_DOWN)
            press(app, GamepadButton.DPAD_DOWN)
            assertTrue(platform.heard!!.isEmpty(), "off: ${platform.heard}")
            await("kept") { world.library.setting(MenuSounds.MENU_SOUNDS) == "off" }
        }
        screen(world, platform) { app ->
            awaitText("Recently Added")
            await("off at the next start") { !app.sounds.on }
            runOnIdle { app.setMenuSounds(true) }
            assertEquals(listOf(MenuSound.CONFIRM), platform.heard!!.map { it.first }, "turned on, it says what it is")
        }
    }

    /** AC-UX-29-4: the menu sounds' own volume scales every sound, a held direction's lower level included, and keeps its ratios. */
    @Test
    fun theMenuVolumeScalesEverySoundAndKeepsItsRatios() {
        val out = Out()
        val sounds = MenuSounds({ out }, { clock })
        sounds.play(MenuSound.MOVE)
        clock += 220
        sounds.play(MenuSound.MOVE)
        sounds.volume = 40
        clock += 1_000
        sounds.play(MenuSound.MOVE)
        clock += 220
        sounds.play(MenuSound.MOVE)
        clock += 1_000
        sounds.play(MenuSound.CONFIRM)
        val gains = out.played.map { it.second }
        assertEquals(1f, gains[0], 1e-6f)
        assertEquals(MenuSounds.HELD_GAIN, gains[1], 1e-6f)
        assertEquals(0.4f, gains[2], 1e-6f)
        assertEquals(MenuSounds.HELD_GAIN * 0.4f, gains[3], 1e-6f, "a held direction keeps its share of the level")
        assertEquals(0.4f, gains[4], 1e-6f)
        assertEquals(MenuSounds.DEFAULT_VOLUME, MenuSounds.volumeOf(null))
        assertEquals(MenuSounds.DEFAULT_VOLUME, MenuSounds.volumeOf("37"), "only a step is read back")
        assertEquals(60, MenuSounds.volumeOf("60"))
    }

    /** AC-UX-29-4: each step is heard as it is chosen, at its level, and the choice is kept for the next start. */
    @Test
    fun theVolumeIsHeardAsItIsChosenAndKeptAcrossStarts() {
        val platform = FakePlatform().apply { heard = mutableListOf() }
        val world = populated()
        screen(world, platform) { app ->
            awaitText("Recently Added")
            // The stored choices are read at the start; the sounds are on (and their volume read) once that is done.
            await("the stored choices read") { app.sounds.on }
            runOnIdle { app.setMenuSoundsVolume(60) }
            assertEquals(listOf(MenuSound.CONFIRM to 0.6f), platform.heard!!.toList(), "the preview, at the new level")
            await("kept") { world.library.setting(MenuSounds.MENU_SOUNDS_VOLUME) == "60" }
        }
        screen(world, platform) { app ->
            awaitText("Recently Added")
            await("60 % at the next start") { app.sounds.volume == 60 }
        }
    }

    /** A move that waited and landed is over: what is done next is heard. */
    @Test
    fun whatIsDoneAfterAMoveThatWaitedIsHeard() {
        val platform = FakePlatform().apply { heard = mutableListOf() }
        val world = populated()
        for (i in 10..70) world.file("Film $i (2001).mkv")
        kotlinx.coroutines.runBlocking { world.pipeline.refresh() }
        screen(world, platform, width = 760, height = 430) { app ->
            awaitText("Recently Added")
            runOnIdle { app.go(Destination.Movies) }
            await("movies") { app.navigator.current == Destination.Movies }
            waitForIdle()
            // The films are read off the UI thread, so an idle page may not have its grid yet.
            await("the films") { onAllNodes(androidx.compose.ui.test.hasScrollToIndexAction()).fetchSemanticsNodes().isNotEmpty() }
            onNode(androidx.compose.ui.test.hasScrollToIndexAction()).performScrollToIndex(45)
            waitForIdle()
            press(app, GamepadButton.DPAD_DOWN)
            await("in the page") { app.focusInPageForTest?.invoke() == true }
            waitForIdle()
            Thread.sleep(300)
            platform.heard!!.clear()
            runOnIdle { app.pressed { } }
            assertEquals(listOf(MenuSound.CONFIRM), platform.heard!!.map { it.first }, "a choice that takes effect where it is")
        }
    }

    @Test
    fun aRefusalIsHeard() {
        val platform = FakePlatform().apply { heard = mutableListOf() }
        val world = populated()
        val sam = world.library.createProfile("Sam")
        world.library.setPin(sam, "2580", platform.pinKey!!)
        screen(world, platform) { app ->
            awaitText("Recently Added")
            await("the profiles") { app.profiles.size == 2 }
            press(app, GamepadButton.DPAD_DOWN)
            runOnIdle { app.chooseProfile(app.profiles.first { it.name == "Sam" }) }
            awaitText("Enter this profile's PIN.")
            press(app, GamepadButton.DPAD_DOWN)
            await("the field") { app.textInputActive }
            press(app, GamepadButton.FACE_SOUTH)
            platform.heard!!.clear()
            repeat(4) { press(app, GamepadButton.FACE_SOUTH) }
            press(app, GamepadButton.START)
            runOnIdle { app.onSignal(InputSignal.GamepadButtonPress(GamepadButton.DPAD_DOWN, ControllerFamily.XBOX)) }
            await("refused") { platform.heard!!.any { it.first == MenuSound.REFUSED } }
            assertTrue(platform.heard!!.any { it.first == MenuSound.REFUSED }, "${platform.heard}")
        }
    }

    /** Only the gateway's platform halves play anything: a sound anywhere else would go past the viewer's choice. */
    @Test
    fun nothingButTheGatewayPlaysASound() {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "settings.gradle.kts").exists() }
        val forbidden = listOf(Regex("""SourceDataLine"""), Regex("""AudioSystem\."""), Regex("""SoundPool"""), Regex("""AudioTrack\.Builder"""), Regex("""Toolkit\.getDefaultToolkit\(\)\.beep"""), Regex("""playSoundEffect"""), Regex("""MediaPlayer\("""), Regex("""ToneGenerator"""), Regex("""RingtoneManager"""), Regex("""javax\.sound"""))
        val allowed = setOf("DesktopSounds.kt", "AndroidSounds.kt", "MenuSoundsTest.kt")
        val offenders = listOf("ui/src/commonMain", "android/app/src/main", "desktop/app/src/main").map { File(root, it) }
            .flatMap { dir -> dir.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList() }.filter { it.name !in allowed }
            .filter { file -> file.readLines().any { line -> forbidden.any { it.containsMatchIn(line) } } }
        assertTrue(offenders.isEmpty(), "$offenders")
    }
}
