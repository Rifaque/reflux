package dev.reflux.desktop.engine

import dev.reflux.core.model.ProfileId
import dev.reflux.desktop.engine.monitor.BACKGROUND_CHECK_ARGUMENT
import dev.reflux.desktop.engine.monitor.LinuxNotifications
import dev.reflux.desktop.engine.monitor.SystemdUserTimer
import dev.reflux.desktop.engine.monitor.WindowsTaskSchedule
import dev.reflux.desktop.engine.monitor.WindowsToasts
import dev.reflux.desktop.engine.monitor.installedLauncher
import dev.reflux.library.Delivery
import dev.reflux.library.NewsEvent
import dev.reflux.library.NewsKind
import dev.reflux.library.NewsText
import dev.reflux.library.PostResult
import kotlinx.coroutines.test.runTest
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** BG-03 and BG-04: what a schedule makes and unmakes, and what a notification says to the system, with no system touched. */
class MonitorScheduleTest {
    private class Recording(private val answer: (List<String>) -> CommandRunner.Result = { CommandRunner.Result(0, "", "") }) : CommandRunner {
        val commands = mutableListOf<List<String>>()
        override fun run(command: List<String>, input: String?): CommandRunner.Result = answer(command).also { commands += command }
    }

    private val event = NewsEvent("default:w:mv:heat", ProfileId("default"), NewsKind.MOVIE_ADDED, "movies:s", "s", "Heat", "Heat", null, null, null, 1, null, 0, 0, Delivery.PENDING, null, null)
    private val text = NewsText("Movie added", "Heat")

    @Test
    fun theSystemdTimerIsWrittenOnAndLeavesNoUnitFileOff() {
        val directory = Files.createTempDirectory("reflux-systemd")
        val runner = Recording()
        val timer = SystemdUserTimer(runner, "/opt/reflux/bin/Reflux", directory)
        assertFalse(timer.exists())
        assertTrue(timer.create())
        assertTrue(timer.exists())
        val service = Files.readString(directory.resolve("reflux-background-check.service"))
        assertTrue("ExecStart=\"/opt/reflux/bin/Reflux\" $BACKGROUND_CHECK_ARGUMENT" in service)
        assertTrue("OnUnitActiveSec=30min" in Files.readString(directory.resolve("reflux-background-check.timer")))
        assertTrue(listOf("systemctl", "--user", "enable", "--now", "reflux-background-check.timer") in runner.commands)
        assertTrue(timer.remove())
        assertEquals(emptyList(), directory.toFile().list()!!.toList(), "AC-BG-04-3: no unit file remains")
        assertTrue(listOf("systemctl", "--user", "disable", "--now", "reflux-background-check.timer") in runner.commands)
    }

    @Test
    fun withoutAnInstalledRefluxNothingIsScheduled() {
        val directory = Files.createTempDirectory("reflux-systemd")
        assertFalse(SystemdUserTimer(Recording(), null, directory).create())
        assertEquals(emptyList(), directory.toFile().list()!!.toList())
        assertFalse(WindowsTaskSchedule(Recording(), null).create())
        assertNull(installedLauncher("C:\\Program Files\\Java\\bin\\java.exe"))
        assertEquals("C:\\Reflux\\Reflux.exe", installedLauncher("C:\\Reflux\\Reflux.exe"))
        // From an AppImage, the file; APPIMAGE left over from some other AppImage that started Reflux is not believed.
        val appImage = mapOf("APPIMAGE" to "/home/me/reflux.AppImage", "APPDIR" to "/tmp/.mount_reflux1")
        assertEquals("/home/me/reflux.AppImage", installedLauncher("/tmp/.mount_reflux1/reflux/bin/Reflux", appImage))
        assertEquals("/opt/reflux/bin/Reflux", installedLauncher("/opt/reflux/bin/Reflux", appImage))
    }

    @Test
    fun theWindowsTaskIsMadeForThePersonAndDeleted() {
        var present = false
        val runner = Recording { command ->
            when (command[1]) {
                "/Create" -> present = true
                "/Delete" -> present = false
            }
            CommandRunner.Result(if (command[1] == "/Query" && !present) 1 else 0, "", "")
        }
        val task = WindowsTaskSchedule(runner, "C:\\Reflux\\Reflux.exe")
        assertTrue(task.create())
        val create = runner.commands.single { it[1] == "/Create" }
        assertEquals("\"C:\\Reflux\\Reflux.exe\" --background-check", create[create.indexOf("/TR") + 1])
        assertEquals("30", create[create.indexOf("/MO") + 1])
        assertFalse("/RU" in create, "the task is the signed-in person's own: no other account, no administrator")
        assertTrue(task.exists())
        assertTrue(task.remove())
        assertFalse(task.exists(), "AC-BG-03-2: no task remains")
    }

    @Test
    fun aToastIsBuiltEscapedAndEncodedForPowerShell() {
        val script = WindowsToasts.script("Episode added", "Black Clover - Episode 11 added for Season 2 & <more>", "tag")
        assertTrue("Black Clover - Episode 11 added for Season 2 &amp; &lt;more&gt;" in script)
        assertTrue("CreateToastNotifier('Reflux.Reflux')" in script)
        assertEquals(script, String(Base64.getDecoder().decode(WindowsToasts.encode(script)), StandardCharsets.UTF_16LE))
    }

    @Test
    fun aWindowsToastThatPowerShellRefusesIsBlocked() = runTest {
        val refusing = Recording { CommandRunner.Result(1, "", "Toasts are off\nmore") }
        assertEquals(PostResult.Blocked("Toasts are off"), WindowsToasts(refusing).post(event, text))
        assertEquals(PostResult.Posted, WindowsToasts(Recording()).post(event, text))
    }

    @Test
    fun aLinuxNotificationIsReplacedByTheNumberTheServiceGave() = runTest {
        val ids = Files.createTempDirectory("reflux-ids").resolve("ids").toFile()
        val runner = Recording { CommandRunner.Result(0, "42\n", "") }
        val sink = LinuxNotifications(runner, ids)
        assertEquals(PostResult.Posted, sink.post(event, text))
        assertEquals(PostResult.Posted, sink.post(event, NewsText("Movies added", "Heat, Alien")))
        assertFalse(runner.commands[0].any { it.startsWith("--replace-id") })
        assertTrue("--replace-id=42" in runner.commands[1], "the second is the first, replaced")
    }

    /** B-259: GNOME drops a named application's notification when `notify-send` ends; KDE files it under Reflux by that name. */
    @Test
    fun theMenuEntryIsNamedOnlyWhereItKeepsTheNotification() = runTest {
        suspend fun sent(desktop: String): List<String> {
            val runner = Recording { CommandRunner.Result(0, "42\n", "") }
            assertEquals(PostResult.Posted, LinuxNotifications(runner, Files.createTempDirectory("reflux-ids").resolve("ids").toFile(), desktop).post(event, text))
            return runner.commands.single()
        }
        val entry = "--hint=string:desktop-entry:reflux"
        assertTrue(entry in sent("KDE"))
        for (desktop in listOf("GNOME", "ubuntu:GNOME", "XFCE", "")) {
            val command = sent(desktop)
            assertFalse(entry in command, desktop)
            assertTrue("--app-name=Reflux" in command && "--icon=reflux" in command, "it still says whose it is")
        }
    }

    /** An AppImage's icon is in no theme (B-259): the file its menu entry uses is named instead, where there is one. */
    @Test
    fun theIconIsTheMenuEntrysOwnFileWhereNoneIsInstalled() = runTest {
        val folder = Files.createTempDirectory("reflux-ids")
        val runner = Recording { CommandRunner.Result(0, "42\n", "") }
        LinuxNotifications(runner, folder.resolve("ids").toFile(), "GNOME").post(event, text)
        val own = Files.write(folder.resolve("desktop-icon.png"), byteArrayOf(1)).toFile()
        LinuxNotifications(runner, folder.resolve("ids").toFile(), "GNOME").post(event, text)
        assertTrue("--icon=reflux" in runner.commands[0])
        assertTrue("--icon=${own.absolutePath}" in runner.commands[1])
    }

    @Test
    fun withoutNotifySendTheHistoryIsAllThereIs() = runTest {
        val missing = object : CommandRunner {
            override fun run(command: List<String>, input: String?): CommandRunner.Result = throw IOException("not found")
        }
        val result = LinuxNotifications(missing, Files.createTempDirectory("reflux-ids").resolve("ids").toFile()).post(event, text)
        assertTrue(result is PostResult.Blocked)
    }
}
