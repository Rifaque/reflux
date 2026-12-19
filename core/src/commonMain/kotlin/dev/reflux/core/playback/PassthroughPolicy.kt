package dev.reflux.core.playback

import kotlin.math.abs

/**
 * When sound is passed through to a receiver as it is, and when it cannot be (PLAY-01, PLAY-02). A stream sent compressed
 * cannot be sped up: the engine would have to decode it. So at any speed but normal the sound is decoded for that playback
 * and the speed changes, never silently refusing; at normal speed the viewer's formats go out again.
 */
object PassthroughPolicy {
    /** The formats a viewer can turn passthrough on for, per format: what receivers decode themselves. */
    val OFFERED: List<AudioCodec> = listOf(AudioCodec.AC3, AudioCodec.EAC3, AudioCodec.DTS, AudioCodec.DTS_HD_MA, AudioCodec.TRUEHD)

    /** What is asked of the engine at [speed], from the formats [chosen] for this output. */
    fun effective(chosen: Set<AudioCodec>, speed: Double): Set<AudioCodec> =
        if (abs(speed - 1.0) > 1e-6) emptySet() else chosen.intersect(OFFERED.toSet())

    /** Whether the speed has taken passthrough away from this playback: formats are chosen, speed is not normal. */
    fun speedDecodes(chosen: Set<AudioCodec>, speed: Double): Boolean = chosen.isNotEmpty() && effective(chosen, speed).isEmpty()

    /** The sentence said while the speed has taken passthrough away; null when it has not. */
    fun speedNotice(chosen: Set<AudioCodec>, speed: Double): String? =
        "At this speed the sound is decoded here, not passed on to the receiver.".takeIf { speedDecodes(chosen, speed) }

    /**
     * Whether a refusing output has cost the viewer their formats: passthrough was asked for the format [trackCodec] names, and
     * the engine says the sound did not leave compressed. The playback itself plays decoded; the viewer is told (AC-PLAY-01-2).
     */
    fun refused(chosen: Set<AudioCodec>, speed: Double, trackCodec: String?, output: OutputInUse?): Boolean {
        val codec = codecOf(trackCodec) ?: return false
        return codec in effective(chosen, speed) && output?.audioPassedThrough == false
    }

    /** The passthrough format an engine's codec name is, or null for one that is never passed through. */
    fun codecOf(name: String?): AudioCodec? = when (name?.lowercase()?.substringAfterLast('/')?.removePrefix("audio/")) {
        "ac3", "ac-3", "vnd.dolby.dd-raw" -> AudioCodec.AC3
        "eac3", "e-ac-3", "eac3-joc" -> AudioCodec.EAC3
        "dts", "vnd.dts", "dca" -> AudioCodec.DTS
        "dts-hd", "dtshd", "vnd.dts.hd", "dts_hd_ma" -> AudioCodec.DTS_HD_MA
        "truehd", "true-hd", "mlp" -> AudioCodec.TRUEHD
        else -> null
    }

    const val REFUSED_NOTICE = "This output didn't take the original sound, so it is decoded here."
}
