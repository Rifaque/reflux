package dev.reflux.desktop

import org.junit.Assume.assumeTrue
import kotlin.test.Test

/** The Linux adapter against the session's real sound server, one backend at a time. Changes the system volume, so only on request. */
class LinuxMasterVolumeTest {
    private fun gate() {
        assumeTrue("Linux", System.getProperty("os.name").startsWith("Linux"))
        assumeTrue("changes the system volume; run with -Preflux.masterVolumeTests=true", System.getProperty("reflux.masterVolumeTests") == "true")
    }

    private fun usable(tool: PulseTool) = try {
        tool.readDefaultSink() != null
    } finally {
        tool.close()
    }

    @Test
    fun roundTrip() {
        gate()
        runRoundTrip { LinuxMasterVolume(record = { println(it) }) }
    }

    @Test
    fun roundTripThroughLibpulse() {
        gate()
        assumeTrue("libpulse and a sound server", usable(LibPulseTool()))
        runRoundTrip { LinuxMasterVolume(record = { println(it) }, tool = LibPulseTool()) }
    }

    @Test
    fun roundTripThroughPactl() {
        gate()
        assumeTrue("pactl and a sound server", usable(PactlTool()))
        runRoundTrip { LinuxMasterVolume(record = { println(it) }, tool = PactlTool()) }
    }

    @Test
    fun roundTripThroughWpctl() {
        gate()
        assumeTrue("wpctl and PipeWire", usable(WpctlTool()))
        runRoundTrip { LinuxMasterVolume(record = { println(it) }, tool = WpctlTool()) }
    }

    @Test
    fun roundTripThroughAmixer() {
        gate()
        assumeTrue("amixer and an ALSA mixer", usable(AmixerTool()))
        runRoundTrip { LinuxMasterVolume(record = { println(it) }, tool = AmixerTool()) }
    }
}
