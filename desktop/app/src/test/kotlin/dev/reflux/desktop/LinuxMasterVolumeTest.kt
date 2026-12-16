package dev.reflux.desktop

import org.junit.Assume.assumeTrue
import kotlinx.coroutines.flow.first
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

    /** Another client of the same server (pactl) changes the volume: each backend with events or polling must report it, and a level above 100 % shows as 100. */
    private fun outsideChangeAndOver100(make: () -> PulseTool) {
        gate()
        val pactl = PactlTool()
        val original = pactl.readDefaultSink()
        assumeTrue("pactl and a sound server to act as the other client", original != null)
        original!!
        val adapter = LinuxMasterVolume(record = { println(it) }, tool = make())
        try {
            val start = kotlinx.coroutines.runBlocking { kotlinx.coroutines.withTimeoutOrNull(5000) { adapter.volume.first { it != null } } }
            org.junit.Assert.assertNotNull("not read", start)
            val target = if (original.volume.level >= 50) 30 else 70
            pactl.writeVolumes(List(original.channels.size) { MasterVolumeScale.toPulse(target) })
            val seen = kotlinx.coroutines.runBlocking { kotlinx.coroutines.withTimeoutOrNull(6000) { adapter.volume.first { it?.level == target } } }
            org.junit.Assert.assertNotNull("outside change to $target not seen", seen)
            pactl.writeVolumes(List(original.channels.size) { 78643L }) // 120 %
            val over = kotlinx.coroutines.runBlocking { kotlinx.coroutines.withTimeoutOrNull(6000) { adapter.volume.first { it?.level == 100 } } }
            org.junit.Assert.assertNotNull("120 % not shown as 100", over)
            println("outside change: ${original.volume.level} -> $target seen as ${seen?.level}; 120 % shown as ${over?.level}")
        } finally {
            adapter.close()
            pactl.writeVolumes(original.channels)
            pactl.writeMute(original.muted)
        }
    }

    @Test
    fun outsideChangeThroughLibpulse() {
        gate()
        assumeTrue("libpulse and a sound server", usable(LibPulseTool()))
        outsideChangeAndOver100 { LibPulseTool() }
    }

    @Test
    fun outsideChangeThroughPactl() {
        gate()
        assumeTrue("pactl and a sound server", usable(PactlTool()))
        outsideChangeAndOver100 { PactlTool() }
    }
}
