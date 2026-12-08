package dev.reflux.desktop

import dev.reflux.core.playback.PlayerStatus
import org.junit.Assume.assumeTrue
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * B-158: a film that plays keeps a Linux desktop's screen from dimming and locking; a paused, ended or stopped one does not.
 * Found on the physical Ubuntu laptop (RC 1 Part 3): GNOME blanked the screen five minutes into a film nobody touched.
 */
class LinuxIdleInhibitorTest {
    private val linux = System.getProperty("os.name").startsWith("Linux")

    @Test
    fun onlyAFilmUnderWayKeepsTheScreenOn() {
        val on = PlayerStatus.entries.filter(LinuxIdleInhibitor::wanted).toSet()
        assertEquals(setOf(PlayerStatus.PLAYING, PlayerStatus.BUFFERING, PlayerStatus.LOADING), on)
    }

    /** No session bus (a bare X server, a container): the film plays as before, and the reason is recorded once, not per state. */
    @Test
    fun withoutASessionBusNothingFailsAndTheReasonIsGivenOnce() {
        assumeTrue("Linux", linux)
        for (address in listOf("unix:path=/nonexistent/reflux-test-bus", null)) {
            val said = mutableListOf<String>()
            val idle = LinuxIdleInhibitor({ said += it }, address)
            repeat(3) {
                idle.hold(true)
                idle.hold(false)
            }
            idle.close()
            assertEquals(1, said.size, said.toString())
            assertTrue(said.single().startsWith("The screen may dim while a film plays"), said.single())
        }
    }

    @Test
    fun theSessionBusIsTheEnvironmentsOrSystemdsUserBus() {
        val runtime = java.nio.file.Files.createTempDirectory("reflux-runtime").toFile()
        try {
            assertEquals("unix:path=/run/x", LinuxIdleInhibitor.sessionBus(mapOf("DBUS_SESSION_BUS_ADDRESS" to "unix:path=/run/x")::get))
            assertEquals(null, LinuxIdleInhibitor.sessionBus(mapOf("XDG_RUNTIME_DIR" to runtime.path)::get), "no bus socket there")
            runtime.resolve("bus").writeText("")
            assertEquals("unix:path=${runtime.resolve("bus").path}", LinuxIdleInhibitor.sessionBus(mapOf("XDG_RUNTIME_DIR" to runtime.path)::get))
            assertEquals(null, LinuxIdleInhibitor.sessionBus(emptyMap<String, String>()::get))
        } finally {
            runtime.deleteRecursively()
        }
    }

    /**
     * On a real GNOME session (run with the window tests, `-Preflux.windowTests=true`): holding asks the session to wait, and
     * letting go ends it. Read from gnome-session, which GNOME's screen-saver proxy forwards the request to (flag 8: idle).
     */
    @Test
    fun onAGnomeSessionTheScreenIsHeldAndLetGo() {
        assumeTrue("window tests not requested", System.getProperty("reflux.windowTests") == "true")
        assumeTrue("a GNOME session", linux && idleInhibited() != null)
        val said = mutableListOf<String>()
        val idle = LinuxIdleInhibitor(record = { said += it })
        val wasHeld = idleInhibited()!!
        try {
            idle.hold(true)
            assertTrue(settles(true), "held while a film plays; said: $said")
            idle.hold(false)
            assertTrue(settles(wasHeld), "let go when it stops")
            idle.hold(true)
            assertTrue(settles(true), "held again")
        } finally {
            idle.close()
        }
        assertTrue(settles(wasHeld), "closing lets go")
        assertTrue(said.isEmpty(), said.toString())
    }

    /** GNOME's screen-saver proxy forwards a request to gnome-session on its own time: the answer [expected] within 3 s. */
    private fun settles(expected: Boolean): Boolean {
        val until = System.nanoTime() + 3_000_000_000L
        while (System.nanoTime() < until) {
            if (idleInhibited() == expected) return true
            Thread.sleep(100)
        }
        return false
    }

    /** gnome-session's own answer: is idle (8) inhibited? Null where there is no GNOME session or no gdbus. */
    private fun idleInhibited(): Boolean? = runCatching {
        val p = ProcessBuilder(
            "gdbus", "call", "--session", "--dest", "org.gnome.SessionManager", "--object-path", "/org/gnome/SessionManager",
            "--method", "org.gnome.SessionManager.IsInhibited", "8",
        ).redirectErrorStream(true).start()
        val out = p.inputStream.bufferedReader().readText()
        if (!p.waitFor(5, TimeUnit.SECONDS) || p.exitValue() != 0) null else out.contains("true")
    }.getOrNull()
}
