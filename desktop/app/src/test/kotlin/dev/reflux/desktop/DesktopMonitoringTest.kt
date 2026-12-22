package dev.reflux.desktop

import dev.reflux.desktop.engine.CommandRunner
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class DesktopMonitoringTest {
    private val runner = object : CommandRunner {
        override fun run(command: List<String>, input: String?): CommandRunner.Result = CommandRunner.Result(0, "", "")
    }

    /** B-260: a sandbox that cannot schedule a check offers none, so Settings has no notification section to promise one. */
    @Test
    fun aFlatpakOffersNoBackgroundChecks() {
        assertNull(DesktopMonitoring.forThisSystem("Linux", runner, flatpak = true))
        assertNotNull(DesktopMonitoring.forThisSystem("Linux", runner, flatpak = false))
        assertNotNull(DesktopMonitoring.forThisSystem("Windows 11", runner, flatpak = false))
    }
}
