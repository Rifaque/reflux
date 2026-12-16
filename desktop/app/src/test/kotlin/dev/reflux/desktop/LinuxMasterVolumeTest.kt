package dev.reflux.desktop

import org.junit.Assume.assumeTrue
import kotlin.test.Test

/** The Linux adapter against the session's real sound server. Changes the system volume, so only on request. */
class LinuxMasterVolumeTest {
    @Test
    fun roundTrip() {
        assumeTrue("Linux", System.getProperty("os.name").startsWith("Linux"))
        assumeTrue("changes the system volume; run with -Preflux.masterVolumeTests=true", System.getProperty("reflux.masterVolumeTests") == "true")
        runRoundTrip { LinuxMasterVolume(record = { println(it) }) }
    }
}
