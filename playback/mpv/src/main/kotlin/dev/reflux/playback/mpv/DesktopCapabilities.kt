package dev.reflux.playback.mpv

import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.CapabilityFact
import dev.reflux.core.playback.CapabilityKind
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.DisplayCapabilities
import dev.reflux.core.playback.DynamicRange
import dev.reflux.core.playback.PlaybackFeature
import dev.reflux.core.playback.SubtitleCapabilities
import dev.reflux.core.playback.SubtitleFidelity
import dev.reflux.core.playback.SubtitleFormat
import dev.reflux.core.playback.SubtitleRenderer
import dev.reflux.core.playback.Support

/** What playbacks have shown of the audio output. */
data class ObservedAudioOutput(
    val channels: Int,
    /** A playback came out with fewer channels than it went in: this is the limit, not only what has been used. */
    val exact: Boolean,
) {
    /** With what one more playback showed: [source] channels decoded, [output] sent to the device. */
    fun with(source: Int, output: Int): ObservedAudioOutput = first(source, output).let { next ->
        if (next.exact || next.channels > channels) next else this
    }

    companion object {
        fun first(source: Int, output: Int) = ObservedAudioOutput(output, exact = output < source)
    }
}

/**
 * Capabilities of libmpv on a desktop machine, from what has been observed there (docs/decisions/DECISIONS.md,
 * "Desktop capabilities are observed, not declared").
 *
 * Video decoders come from [DecodeEvidence]: software decoders as the engine lists them, hardware decoding as
 * the probe and real playbacks showed it, and unknown where neither said. The display is the one the window is
 * on, as the shell reads it; it is never assumed to show HDR: see [of].
 */
object DesktopCapabilities {
    /**
     * Whether the engine is set up to send HDR to a display that is showing HDR. It is not: Reflux does not ask
     * libmpv to switch its output to the stream's colour space (`target-colorspace-hint`), so HDR is tone-mapped
     * to SDR by libplacebo on every display, HDR or not, and that is what version selection is told.
     */
    const val ENGINE_OUTPUTS_HDR = false

    /**
     * What libmpv does with subtitles, as the engine is built. Text goes through libass and bitmaps through its own
     * renderer. Files beside a video are opened by content, which has been seen for text only.
     */
    private val subtitles = SubtitleCapabilities(
        renderers = mapOf(
            SubtitleFormat.SRT to SubtitleRenderer(Support.SUPPORTED, Support.SUPPORTED, SubtitleFidelity.FULL),
            SubtitleFormat.ASS to SubtitleRenderer(Support.SUPPORTED, Support.SUPPORTED, SubtitleFidelity.FULL),
            SubtitleFormat.WEBVTT to SubtitleRenderer(Support.SUPPORTED, Support.SUPPORTED, SubtitleFidelity.FULL),
            SubtitleFormat.PGS to SubtitleRenderer(Support.SUPPORTED, Support.UNKNOWN, SubtitleFidelity.FULL),
            SubtitleFormat.VOBSUB to SubtitleRenderer(Support.SUPPORTED, Support.UNKNOWN, SubtitleFidelity.FULL),
            SubtitleFormat.DVB to SubtitleRenderer(Support.SUPPORTED, Support.UNKNOWN, SubtitleFidelity.FULL),
        ),
        forcedTracks = Support.SUPPORTED,
        hearingImpairedTracks = Support.SUPPORTED,
    )

    /**
     * @param displayShowsHdr whether the display the window is on is showing HDR now, as the system reports it;
     *   HDR is claimed only where that and [hdrOutput] are both true.
     * @param audioOutput what playbacks have shown of the output; null before any has.
     * @param signalHdr whether the last playback's picture left the engine as an HDR signal (PQ or HLG); null before one has said.
     * @param passedThrough whether the last playback's sound went to the output compressed; null before one has said.
     */
    fun of(
        display: DisplayCapabilities,
        decode: DecodeEvidence = DecodeEvidence.UNKNOWN,
        displayShowsHdr: Boolean = false,
        hdrOutput: Boolean = ENGINE_OUTPUTS_HDR,
        audioOutput: ObservedAudioOutput? = null,
        signalHdr: Boolean? = null,
        passedThrough: Boolean? = null,
    ): DeviceCapabilities = DeviceCapabilities(
        videoDecoders = decode.decoders(),
        audioDecoders = decode.audio ?: AudioCodec.entries.filter { it != AudioCodec.UNKNOWN }.toSet(),
        // Not a limit of the output: Reflux does not ask the engine to pass anything through (`audio-spdif`).
        audioPassthrough = emptySet(),
        atmosPassthrough = Support.UNSUPPORTED,
        maxOutputChannels = maxOf(2, audioOutput?.channels ?: 2),
        maxOutputChannelsKnown = audioOutput?.exact == true,
        display = display.copy(
            dynamicRanges = if (displayShowsHdr && hdrOutput) setOf(DynamicRange.SDR, DynamicRange.HDR10, DynamicRange.HLG) else setOf(DynamicRange.SDR),
            canToneMap = true, // libplacebo tone-maps HDR and Dolby Vision
        ),
        containers = Container.entries.filter { it != Container.UNKNOWN }.toSet(),
        subtitleFormats = SubtitleFormat.entries.toSet(),
        subtitles = subtitles,
        features = setOf(PlaybackFeature.EXTERNAL_SUBTITLES, PlaybackFeature.NETWORK_STREAMING),
        facts = facts(decode, displayShowsHdr, hdrOutput, audioOutput, signalHdr, passedThrough),
    )

    /**
     * Where each answer comes from (PLAY-14): an observation of this machine or a named fact of how the engine is set up, and
     * unknown where neither exists. Passthrough and HDR output are never claimed before a playback has shown them (AC-PLAY-01-3).
     */
    internal fun facts(
        decode: DecodeEvidence,
        displayShowsHdr: Boolean,
        hdrOutput: Boolean,
        audioOutput: ObservedAudioOutput?,
        signalHdr: Boolean?,
        passedThrough: Boolean?,
    ): List<CapabilityFact> = listOf(
        hardware(decode),
        when {
            passedThrough != null -> CapabilityFact.observed(
                CapabilityKind.AUDIO_PASSTHROUGH, passedThrough,
                if (passedThrough) "the last playback's sound reached the output compressed" else "the last playback's sound was decoded by the engine",
            )
            else -> CapabilityFact.stated(CapabilityKind.AUDIO_PASSTHROUGH, false, "Reflux does not ask libmpv to pass sound through (audio-spdif is not set)")
        },
        when {
            signalHdr != null -> CapabilityFact.observed(
                CapabilityKind.HDR_OUTPUT, signalHdr, if (signalHdr) "the last playback left the engine as PQ or HLG" else "the last playback left the engine as SDR",
            )
            !hdrOutput -> CapabilityFact.stated(CapabilityKind.HDR_OUTPUT, false, "Reflux does not ask libmpv to switch the display's colour space, so HDR is converted to SDR")
            displayShowsHdr -> CapabilityFact.unknown(CapabilityKind.HDR_OUTPUT, "the display shows HDR; no HDR picture has played yet")
            else -> CapabilityFact.unknown(CapabilityKind.HDR_OUTPUT, "the display does not show HDR now")
        },
        CapabilityFact.stated(CapabilityKind.TONE_MAPPING, true, "libmpv converts HDR to SDR with libplacebo"),
        when {
            audioOutput == null -> CapabilityFact.unknown(CapabilityKind.SURROUND_OUTPUT, "no playback has used the output yet")
            audioOutput.exact -> CapabilityFact.observed(CapabilityKind.SURROUND_OUTPUT, audioOutput.channels > 2, "a playback came out with ${audioOutput.channels} channels from more")
            audioOutput.channels > 2 -> CapabilityFact.observed(CapabilityKind.SURROUND_OUTPUT, true, "a playback came out with ${audioOutput.channels} channels")
            else -> CapabilityFact.unknown(CapabilityKind.SURROUND_OUTPUT, "only stereo has been played")
        },
    )

    private fun hardware(decode: DecodeEvidence): CapabilityFact {
        val seen = decode.hardware
        val worked = seen.entries.filter { it.value is HardwareDecode.Yes }
        return when {
            worked.isNotEmpty() -> CapabilityFact.observed(
                CapabilityKind.HARDWARE_DECODING, true,
                "decoded in hardware: " + worked.joinToString(", ") { "${it.key.codec.name} ${it.key.bitDepth}-bit" },
            )
            seen.isNotEmpty() -> CapabilityFact.observed(CapabilityKind.HARDWARE_DECODING, false, "the engine decoded in software wherever hardware was asked for")
            else -> CapabilityFact.unknown(CapabilityKind.HARDWARE_DECODING, "no playback or probe has shown it")
        }
    }
}
