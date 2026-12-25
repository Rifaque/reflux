package dev.reflux.desktop.gamepad

import dev.reflux.core.input.InputModality
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.desktop.SampleMedia
import dev.reflux.desktop.Shell
import dev.reflux.desktop.addedOneAfterAnother
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.desktop.engine.FolderAddition
import dev.reflux.desktop.windowTestsRequested
import dev.reflux.library.addToCollection
import dev.reflux.library.createCollection
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.PlayerMenu
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.nio.file.Files
import kotlin.io.path.createDirectories
import kotlin.io.path.writeBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The real window driven by nothing but a controller the Linux kernel reports (B-293; AC-B293-4 and -5), with Steam's own pad beside
 * it saying everything again, as it is for someone who has Steam running. After each step something has focus.
 */
class LinuxControllerWalkTest {
    @Test
    fun everyPageAndThePlayerByControllerAlone() {
        assumeTrue("not requested", windowTestsRequested)
        assumeTrue("needs a writable /dev/uinput", VirtualPad.available)
        val root = Files.createTempDirectory("reflux-pad-walk")
        val media = root.resolve("Media")
        for (title in listOf("Alien (1979)", "Arrival (2016)", "Dune (2021)", "Heat (1995)", "Solaris (1972)", "Sicario (2015)", "Ronin (1998)", "Tenet (2020)")) {
            media.resolve("$title/$title.mkv").also { it.parent.createDirectories() }.writeBytes(ByteArray(8))
        }
        for (episode in 1..4) media.resolve("Night Shift/Season 1/Night Shift S01E0$episode.mkv").also { it.parent.createDirectories() }.writeBytes(ByteArray(8))
        val playable = SampleMedia.available
        if (playable) SampleMedia.video(media.resolve("Night Drive (2021)/Night.Drive.2021.720p.mkv"), seconds = 90)
        media.addedOneAfterAnother()
        val environment = DesktopEnvironment(root.resolve("data"))
        val added = environment.addLocalFolder(media) as FolderAddition.Added
        runBlocking { if (playable) environment.pipeline.refresh() else environment.library.scan(added.source) }
        // One made in an earlier version: the page and its question are there without a server.
        val kept = environment.library.createCollection("Quiet nights")
        environment.library.movies().take(4).forEach { environment.library.addToCollection(kept.id, it.item.id) }
        val real = VirtualPad("DualSense Wireless Controller", 0x054C, 0x0CE6)
        val steam = VirtualPad("Microsoft X-Box 360 pad 0", 0x28DE, 0x11FF)
        try {
            Shell(environment, LinuxGamepads(environment = emptyMap())).use { shell ->
                val app = shell.app
                shell.awaitShown("Recently Added")
                shell.ui { shell.window.requestFocus() }
                Thread.sleep(3_000)
                assertEquals(InputModality.POINTER, shell.ui { app.input.modality }, "two controllers at rest say nothing")
                fun hat(axis: Int, towards: Int) {
                    real.axis(axis, towards); Thread.sleep(8); steam.axis(axis, towards)
                    Thread.sleep(50)
                    real.axis(axis, 0); steam.axis(axis, 0)
                    Thread.sleep(320)
                }
                // A DualSense has its Square where the kernel's name for an Xbox controller's X is Triangle.
                fun press(steamsButton: Int) {
                    val button = if (steamsButton == VirtualPad.X) VirtualPad.Y else steamsButton
                    real.key(button, true); Thread.sleep(8); steam.key(steamsButton, true)
                    Thread.sleep(50)
                    real.key(button, false); steam.key(steamsButton, false)
                    Thread.sleep(450)
                }
                fun down() = hat(VirtualPad.HAT_Y, 1)
                fun up() = hat(VirtualPad.HAT_Y, -1)
                fun left() = hat(VirtualPad.HAT_X, -1)
                fun right() = hat(VirtualPad.HAT_X, 1)
                fun here() = shell.ui { app.navigator.current }
                // A page takes focus once it is drawn, which software drawing makes slow; it has to come by itself.
                fun focus(at: String): String {
                    val since = System.nanoTime()
                    shell.await("focus, $at, on ${here()}", timeoutMs = 4_000) { shell.focused() != null }
                    ((System.nanoTime() - since) / 1_000_000).takeIf { it > 300 }?.let { println("PAD: $at waited $it ms for focus") }
                    return shell.focused().orEmpty()
                }

                down()
                assertEquals(InputModality.DIRECTIONAL, shell.ui { app.input.modality })
                // One step is one step: along a row and back is where it began.
                val first = focus("Home")
                right()
                val second = focus("Home, one to the right")
                assertTrue(second != first, "right moved from $first")
                left()
                assertEquals(first, focus("Home, back to the left"))

                /** Into the navigation, to its top, and down to [name]. */
                fun goTo(name: String, there: (Destination) -> Boolean) {
                    for (step in 1..12) if (shell.focused()?.startsWith("Home") != true) left()
                    for (step in 1..14) if (shell.focused()?.startsWith("Home") != true) up()
                    for (step in 1..14) if (shell.focused()?.startsWith(name) != true) down()
                    assertTrue(focus("the navigation").startsWith(name), "in the navigation, at ${shell.focused()}, not $name")
                    press(VirtualPad.A)
                    shell.await("$name to open") { there(app.navigator.current) }
                    focus(name)
                    // Focus stays in the navigation until it is moved into the page, once there is something in it.
                    for (step in 1..4) if (shell.focused() == name) right().also { if (step > 1) println("PAD: $name, right again") }
                    assertTrue(focus("$name's page") != name, "right goes into the page of $name")
                    for (step in 1..3) { down(); focus("$name, $step down") }
                    for (step in 1..2) { up(); focus("$name, $step up") }
                }
                goTo("Movies") { it is Destination.Movies }
                goTo("Shows") { it is Destination.Shows }
                goTo("Search") { it is Destination.Search }
                press(VirtualPad.B)
                goTo("Downloads") { it is Destination.Downloads }
                goTo("Sources") { it is Destination.Sources }
                goTo("Settings") { it is Destination.Settings }
                goTo("Profiles") { it is Destination.Profiles }

                // A collection, and the question before it is removed: refused, everything is where it was.
                goTo("Collections") { it is Destination.Collections }
                for (step in 1..6) if (shell.focused()?.startsWith("Quiet nights") != true) down()
                press(VirtualPad.A)
                shell.await("the collection", state = { "focus on ${shell.focused()}" }) { app.navigator.current is Destination.Collection }
                focus("the collection")
                // Up to the heading's row, whose tools are at its right, and along it to the left.
                for (step in 1..6) if (shell.focused()?.startsWith("Sort") != true) up()
                for (step in 1..6) if (shell.focused()?.startsWith("Remove Quiet nights") != true) left()
                val asks = focus("the collection's Remove")
                assertTrue(asks.startsWith("Remove Quiet nights"), "at $asks")
                press(VirtualPad.A)
                shell.awaitShown("Remove “Quiet nights”?")
                val inside = focus("the question")
                right()
                left()
                assertTrue(focus("the question, there and back") in setOf(inside, "Remove", "Cancel"), "focus stays in the question, at ${shell.focused()}")
                press(VirtualPad.B)
                shell.await("the question gone, and its button again", state = { "focus on ${shell.focused()}" }) { shell.focused() == asks }
                press(VirtualPad.B)
                shell.await("Collections again") { app.navigator.current is Destination.Collections }
                focus("Collections again")

                // A category, and back to its row; then a title, its page and back to its card.
                val row = focus("Settings")
                press(VirtualPad.A)
                focus("a category")
                press(VirtualPad.B)
                shell.await("the row again", state = { "focus on ${shell.focused()}" }) { shell.focused() == row }
                goTo("Movies") { it is Destination.Movies }
                for (step in 1..6) if (here() is Destination.Movies && shell.focused()?.contains(Regex(", \\d{4}")) != true) down()
                val card = focus("a card")
                press(VirtualPad.A)
                shell.await("Details, from $card") { app.navigator.current is Destination.Details }
                focus("Details")
                press(VirtualPad.B)
                shell.await("the card again", state = { "focus on ${shell.focused()}" }) { shell.focused() == card }
                // Quick View, a panel over the page.
                press(VirtualPad.X)
                shell.await("Quick View") { app.quickView != null }
                focus("Quick View")
                press(VirtualPad.B)
                shell.await("Quick View closed, and the card again", state = { "focus on ${shell.focused()}" }) { app.quickView == null && shell.focused() == card }

                if (playable) {
                    val film = environment.library.movies().first { it.item.title == "Night Drive" }.item.id
                    shell.ui { app.navigator.open(Destination.Details(film)) }
                    shell.awaitShown("Version")
                    Thread.sleep(600)
                    press(VirtualPad.A)
                    shell.await("the film to play", state = { "focus on ${shell.focused()}" }) { app.playback?.state?.value?.status == PlayerStatus.PLAYING }
                    val session = assertNotNull(shell.ui { app.playback })
                    press(VirtualPad.A)
                    shell.await("a pause") { session.state.value.status == PlayerStatus.PAUSED }
                    val at = session.state.value.positionMs
                    right()
                    shell.await("ten seconds on, once", state = { "at ${session.state.value.positionMs} from $at" }) { session.state.value.positionMs - at in 9_000L..11_500L }
                    press(VirtualPad.START)
                    shell.await("the lists") { session.menu != null }
                    // The volume is one of them: quieter once, and the list stays for the next press.
                    for (step in 1..6) if (session.menu != PlayerMenu.VOLUME) right()
                    assertEquals(PlayerMenu.VOLUME, session.menu)
                    val loud = session.volumeReading().level
                    down()
                    press(VirtualPad.A)
                    shell.await("one step quieter", state = { "${session.volumeReading()} from $loud" }) { session.volumeReading().level == loud - 5 }
                    press(VirtualPad.B)
                    shell.await("the lists closed, the film still there") { session.menu == null && app.playback != null }
                    press(VirtualPad.B)
                }
                shell.capture("linux-pad-walk-end")
            }
        } finally {
            real.close()
            steam.close()
            root.toFile().deleteRecursively()
        }
    }
}
