package dev.reflux.desktop

import dev.reflux.core.playback.PlayerStatus
import dev.reflux.desktop.engine.DesktopEnvironment
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.awt.KeyboardFocusManager
import java.awt.event.KeyEvent
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/**
 * Space held in the real window with the real engine (B-375): as Windows repeats a held key, a press again and again, and as X11
 * does, a release and a press together. It opens a window, so it runs on request only (`-Preflux.windowTests=true`).
 */
class HoldSpaceWindowTest {
    @Test
    fun aHeldSpaceIsDoubleSpeedAndAShortOnePauses() {
        assumeTrue("window tests not requested", windowTestsRequested)
        assumeTrue("libmpv and ffmpeg are needed", needs("libmpv and ffmpeg", SampleMedia.available))
        val root: Path = Files.createTempDirectory("reflux-hold")
        val media = root.resolve("Media").createDirectories()
        SampleMedia.video(media.resolve("Night Drive (2021)/Night.Drive.2021.720p.mkv"), seconds = 150)
        val environment = DesktopEnvironment(root.resolve("data"))
        environment.addLocalFolder(media)
        runBlocking { environment.pipeline.refresh() }
        val shell = Shell(environment)
        try {
            shell.awaitShown("Movies")
            shell.ui { shell.app.play(environment.library.movies().single().item.id) }
            fun state() = shell.ui { shell.app.playback!!.state.value }
            fun boosted() = shell.ui { shell.app.playback!!.boosted }
            shell.await("playing") { shell.app.playback?.state?.value?.let { it.status == PlayerStatus.PLAYING && it.positionMs > 500 } == true }
            fun space(id: Int) = shell.ui {
                val target = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusOwner ?: shell.window
                target.dispatchEvent(KeyEvent(target, id, System.currentTimeMillis(), 0, KeyEvent.VK_SPACE, ' '))
            }
            fun hold(x11: Boolean) {
                space(KeyEvent.KEY_PRESSED)
                Thread.sleep(400)
                repeat(20) {
                    if (x11) space(KeyEvent.KEY_RELEASED)
                    space(KeyEvent.KEY_PRESSED)
                    Thread.sleep(33)
                }
            }
            for (x11 in listOf(false, true)) for (paused in listOf(false, true)) {
                val was = if (paused) PlayerStatus.PAUSED else PlayerStatus.PLAYING
                if (state().status != was) shell.key(KeyEvent.VK_SPACE)
                shell.await("$was") { shell.app.playback!!.state.value.status == was }
                shell.ui { shell.app.playback!!.setSpeed(1.25) }
                hold(x11)
                assertEquals(true, boosted())
                assertEquals(PlayerStatus.PLAYING to 2.0, state().let { it.status to it.speed }, "held, X11 $x11, before $was")
                space(KeyEvent.KEY_RELEASED)
                shell.await("what there was") { shell.app.playback!!.state.value.let { it.status == was && it.speed == 1.25 } }
                Thread.sleep(400)
                assertEquals(was, state().status, "letting go was no press")
                assertFalse(boosted())
            }
            // Its input goes to another window: over, and no press.
            shell.key(KeyEvent.VK_SPACE)
            shell.await("playing") { shell.app.playback!!.state.value.status == PlayerStatus.PLAYING }
            hold(x11 = false)
            shell.ui { shell.app.forgetHolds() }
            shell.await("what there was") { shell.app.playback!!.state.value.speed == 1.25 }
            space(KeyEvent.KEY_RELEASED)
            Thread.sleep(300)
            assertEquals(PlayerStatus.PLAYING, state().status)
            println("TRIAL Space held in a window: playing, paused, as Windows and as X11 repeat it")
        } finally {
            shell.close()
            root.toFile().deleteRecursively()
        }
    }
}
