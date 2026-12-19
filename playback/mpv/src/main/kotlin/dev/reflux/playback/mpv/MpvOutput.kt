package dev.reflux.playback.mpv

import dev.reflux.core.playback.OutputInUse

/**
 * What libmpv reports of the outputs a playback is using (PLAY-14, AC-PLAY-14-2). Read after the first frame, from the engine's
 * own properties, and never from what was asked: a name the engine does not give stays null.
 */
object MpvOutput {
    /** The properties read, so a test (and a reader) can see exactly what is asked of the engine. */
    val PROPERTIES = listOf("current-ao", "current-vo", "audio-out-params/format", "video-out-params/gamma", "video-out-params/primaries")

    /** The output in use, from [property] (the engine's property by name, null where it has no value). */
    fun read(property: (String) -> String?): OutputInUse? {
        fun value(name: String) = property(name)?.trim()?.takeIf { it.isNotEmpty() && it != "auto" }
        val format = value("audio-out-params/format")
        val output = OutputInUse(
            audio = value("current-ao"),
            video = value("current-vo"),
            // mpv names a compressed (S/PDIF) output format "spdif-ac3", "spdif-eac3", "spdif-dts"...
            audioPassedThrough = format?.let { it.startsWith("spdif") },
            transfer = value("video-out-params/gamma"),
            primaries = value("video-out-params/primaries"),
        )
        return output.takeIf { it != OutputInUse() }
    }
}
