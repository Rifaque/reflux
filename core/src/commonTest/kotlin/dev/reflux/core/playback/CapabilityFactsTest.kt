package dev.reflux.core.playback

import dev.reflux.core.diagnostics.SupportReport
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** PLAY-14: a capability is true or false only with an observation or a named engine fact behind it, and unknown otherwise. */
class CapabilityFactsTest {
    @Test
    fun anAnswerWithoutABasisDoesNotConstruct() {
        assertFailsWith<IllegalArgumentException> { CapabilityFact(CapabilityKind.HDR_OUTPUT, Support.SUPPORTED, CapabilityOrigin.OBSERVED) }
        assertFailsWith<IllegalArgumentException> { CapabilityFact(CapabilityKind.HDR_OUTPUT, Support.UNSUPPORTED, CapabilityOrigin.ENGINE_STATED, " ") }
    }

    @Test
    fun anAnswerAndItsOriginAgree() {
        assertFailsWith<IllegalArgumentException> { CapabilityFact(CapabilityKind.AUDIO_PASSTHROUGH, Support.UNKNOWN, CapabilityOrigin.OBSERVED, "x") }
        assertFailsWith<IllegalArgumentException> { CapabilityFact(CapabilityKind.AUDIO_PASSTHROUGH, Support.SUPPORTED, CapabilityOrigin.UNKNOWN, "x") }
        assertEquals(Support.UNKNOWN, CapabilityFact.unknown(CapabilityKind.AUDIO_PASSTHROUGH).answer)
    }

    @Test
    fun everyKindIsReportedAndWhatIsNotListedIsUnknownNotAbsent() {
        val listed = listOf(CapabilityFact.observed(CapabilityKind.HARDWARE_DECODING, true, "a playback decoded H.264 in hardware"))
        val all = CapabilityFacts.complete(listed)
        assertEquals(CapabilityKind.entries, all.map { it.kind })
        assertEquals(CapabilityOrigin.OBSERVED, all.first().origin)
        assertTrue(all.drop(1).all { it.origin == CapabilityOrigin.UNKNOWN && it.answer == Support.UNKNOWN })
    }

    @Test
    fun theLineSaysWhereTheAnswerCameFrom() {
        assertEquals("Hardware decoding: yes, observed (a playback decoded H.264 in hardware)", CapabilityFact.observed(CapabilityKind.HARDWARE_DECODING, true, "a playback decoded H.264 in hardware").line())
        assertEquals("Audio passthrough: no, stated by the engine (audio-spdif is not set)", CapabilityFact.stated(CapabilityKind.AUDIO_PASSTHROUGH, false, "audio-spdif is not set").line())
        assertEquals("HDR output: not known yet (no HDR picture has played)", CapabilityFact.unknown(CapabilityKind.HDR_OUTPUT, "no HDR picture has played").line())
    }

    @Test
    fun theOutputInUseNamesWhatTheEngineSaidAndNothingElse() {
        assertEquals(emptyList(), OutputInUse().lines())
        val sdr = OutputInUse(audio = "wasapi", video = "gpu", audioPassedThrough = false, transfer = "bt.1886", primaries = "bt.709")
        assertEquals(listOf("Sound output: wasapi", "Picture output: gpu", "Picture signal: bt.1886, bt.709 (SDR)"), sdr.lines())
        assertEquals(false, sdr.hdrSignal)
        val hdr = OutputInUse(audio = "wasapi", audioPassedThrough = true, transfer = "pq", primaries = "bt.2020")
        assertEquals(true, hdr.hdrSignal)
        assertTrue("Sound output: wasapi, passed through" in hdr.lines())
        assertNull(OutputInUse(audio = "pipewire").hdrSignal, "no word of the picture is no claim about it")
    }

    @Test
    fun theLinesOfADeviceEndWithWhatLastPlayed() {
        val lines = CapabilityFacts.lines(emptyList(), OutputInUse(audio = "pulse"))
        assertEquals(CapabilityKind.entries.size + 1, lines.size)
        assertEquals("Sound output: pulse", lines.last())
        assertFalse(CapabilityFacts.lines(emptyList(), null).any { it.startsWith("Sound output") })
    }

    @Test
    fun theSupportReportShowsTheSourceOfEachAnswerAndNamesNoFile() {
        val device = Devices.tv4kHdr.copy(facts = listOf(CapabilityFact.stated(CapabilityKind.AUDIO_PASSTHROUGH, true, "Media3 says it passes through AC3")))
        val facts = SupportReport.capabilities(device).filter { it.name.startsWith("Source: ") }
        assertEquals(CapabilityKind.entries.size, facts.size)
        assertEquals("yes, stated by the engine (Media3 says it passes through AC3)", facts.first { it.name == "Source: Audio passthrough" }.value)
        assertTrue(facts.first { it.name == "Source: HDR output" }.value.startsWith("not known yet"))
    }
}
