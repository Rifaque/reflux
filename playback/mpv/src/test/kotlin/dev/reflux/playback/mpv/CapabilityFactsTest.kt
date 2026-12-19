package dev.reflux.playback.mpv

import dev.reflux.core.playback.CapabilityFact
import dev.reflux.core.playback.CapabilityKind
import dev.reflux.core.playback.CapabilityOrigin
import dev.reflux.core.playback.DisplayCapabilities
import dev.reflux.core.playback.Support
import dev.reflux.core.playback.VideoCodec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** PLAY-14 on the desktop: where each capability the engine reports comes from, with no engine, display or receiver involved. */
class CapabilityFactsTest {
    private val display = DisplayCapabilities(1920, 1080)

    private fun fact(device: dev.reflux.core.playback.DeviceCapabilities, kind: CapabilityKind): CapabilityFact = device.facts.single { it.kind == kind }

    @Test
    fun beforeAnyPlaybackNothingObservedIsClaimed() {
        val device = DesktopCapabilities.of(display)
        assertEquals(CapabilityKind.entries.toSet(), device.facts.map { it.kind }.toSet(), "every kind is answered")
        assertEquals(Support.UNKNOWN, fact(device, CapabilityKind.HARDWARE_DECODING).answer)
        assertEquals(Support.UNKNOWN, fact(device, CapabilityKind.SURROUND_OUTPUT).answer)
        device.facts.filter { it.origin == CapabilityOrigin.OBSERVED }.let { assertEquals(emptyList(), it) }
    }

    @Test
    fun passthroughIsNeverSupportedBeforeAPlaybackShowedIt() {
        val before = fact(DesktopCapabilities.of(display), CapabilityKind.AUDIO_PASSTHROUGH)
        assertEquals(Support.UNSUPPORTED, before.answer)
        assertEquals(CapabilityOrigin.ENGINE_STATED, before.origin, "a fact of how Reflux sets the engine up, not something seen")
        assertTrue("audio-spdif" in before.basis.orEmpty())
        val after = fact(DesktopCapabilities.of(display, passedThrough = true), CapabilityKind.AUDIO_PASSTHROUGH)
        assertEquals(CapabilityFact.observed(CapabilityKind.AUDIO_PASSTHROUGH, true, after.basis!!), after)
        assertEquals(CapabilityOrigin.OBSERVED, fact(DesktopCapabilities.of(display, passedThrough = false), CapabilityKind.AUDIO_PASSTHROUGH).origin)
    }

    @Test
    fun hdrOutputIsClaimedOnlyFromAnObservedSignal() {
        val engine = fact(DesktopCapabilities.of(display, displayShowsHdr = true), CapabilityKind.HDR_OUTPUT)
        assertEquals(Support.UNSUPPORTED, engine.answer, "the engine is not set up to send HDR, whatever the display shows")
        assertEquals(CapabilityOrigin.ENGINE_STATED, engine.origin)
        val asked = DesktopCapabilities.of(display, displayShowsHdr = true, hdrOutput = true)
        assertEquals(Support.UNKNOWN, fact(asked, CapabilityKind.HDR_OUTPUT).answer, "set up for it, but no HDR picture has played")
        assertEquals(Support.SUPPORTED, fact(DesktopCapabilities.of(display, displayShowsHdr = true, hdrOutput = true, signalHdr = true), CapabilityKind.HDR_OUTPUT).answer)
        val sdr = fact(DesktopCapabilities.of(display, displayShowsHdr = true, hdrOutput = true, signalHdr = false), CapabilityKind.HDR_OUTPUT)
        assertEquals(Support.UNSUPPORTED, sdr.answer)
        assertEquals(CapabilityOrigin.OBSERVED, sdr.origin)
    }

    @Test
    fun hardwareDecodingFollowsTheEvidenceAndNamesIt() {
        val h264 = DecodeKey(VideoCodec.H264, 8)
        val yes = fact(DesktopCapabilities.of(display, DecodeEvidence(null, mapOf(h264 to HardwareDecode.Yes(1920, 1080)))), CapabilityKind.HARDWARE_DECODING)
        assertEquals(Support.SUPPORTED, yes.answer)
        assertEquals(CapabilityOrigin.OBSERVED, yes.origin)
        assertTrue("H264 8-bit" in yes.basis.orEmpty())
        val no = fact(DesktopCapabilities.of(display, DecodeEvidence(null, mapOf(h264 to HardwareDecode.No))), CapabilityKind.HARDWARE_DECODING)
        assertEquals(Support.UNSUPPORTED, no.answer)
        assertEquals(CapabilityOrigin.OBSERVED, no.origin)
    }

    @Test
    fun surroundIsWhatAnOutputTookNotWhatWasAsked() {
        assertEquals(Support.UNKNOWN, fact(DesktopCapabilities.of(display, audioOutput = ObservedAudioOutput.first(2, 2)), CapabilityKind.SURROUND_OUTPUT).answer, "stereo played is no limit")
        assertEquals(Support.SUPPORTED, fact(DesktopCapabilities.of(display, audioOutput = ObservedAudioOutput.first(6, 6)), CapabilityKind.SURROUND_OUTPUT).answer)
        val limit = fact(DesktopCapabilities.of(display, audioOutput = ObservedAudioOutput.first(6, 2)), CapabilityKind.SURROUND_OUTPUT)
        assertEquals(Support.UNSUPPORTED, limit.answer)
        assertEquals(CapabilityOrigin.OBSERVED, limit.origin)
    }

    @Test
    fun theEngineReadsItsOutputsAndSaysNothingItWasNotTold() {
        val values = mapOf(
            "current-ao" to "wasapi", "current-vo" to "gpu-next", "audio-out-params/format" to "floatp",
            "video-out-params/gamma" to "pq", "video-out-params/primaries" to "bt.2020",
        )
        val output = MpvOutput.read(values::get)!!
        assertEquals("wasapi", output.audio)
        assertEquals(false, output.audioPassedThrough)
        assertEquals(true, output.hdrSignal)
        assertEquals(true, MpvOutput.read(mapOf("audio-out-params/format" to "spdif-eac3")::get)!!.audioPassedThrough)
        assertNull(MpvOutput.read { null }, "an engine with nothing to say gives no output")
        assertNull(MpvOutput.read(mapOf("current-ao" to "auto")::get))
        assertTrue(MpvOutput.PROPERTIES.containsAll(values.keys))
    }
}
