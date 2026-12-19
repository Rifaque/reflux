package dev.reflux.playback.mpv

import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.HdrOutputMode
import dev.reflux.core.playback.PictureAdjust
import dev.reflux.core.playback.PictureAspect
import kotlin.math.ln

/**
 * libmpv's properties for the picture controls, passthrough and HDR output (PLAY-09, PLAY-01, PLAY-03). Plain functions of the
 * viewer's choice, so what is asked of the engine can be read and tested without one. No value is taken as text from anywhere:
 * every one is made here from a step of a short list.
 */
internal object MpvPicture {
    // `no` is the file's own aspect (the engine reads it back as -2); -1 would be square pixels, which is not the default.
    /** What the engine draws with none of the controls touched: [properties] of [PictureAdjust.DEFAULT] is exactly this. */
    val ENGINE_DEFAULTS: List<Pair<String, String>> = listOf(
        "video-aspect-override" to "no",
        "panscan" to "0.0",
        "video-zoom" to "0.0",
        "brightness" to "0",
        "contrast" to "0",
        "saturation" to "0",
        "gamma" to "0",
        "deinterlace" to "no",
    )

    fun properties(adjust: PictureAdjust): List<Pair<String, String>> {
        val picture = adjust.normalized()
        return listOf(
            "video-aspect-override" to (picture.aspect.ratio ?: "no"),
            "panscan" to if (picture.aspect == PictureAspect.FILL) "1.0" else "0.0",
            "video-zoom" to zoom(picture.zoom),
            "brightness" to picture.brightness.toString(),
            "contrast" to picture.contrast.toString(),
            "saturation" to picture.saturation.toString(),
            "gamma" to picture.gamma.toString(),
            "deinterlace" to if (picture.deinterlace) "yes" else "no",
        )
    }

    /** mpv's `video-zoom` is the base-2 logarithm of the scale: 20 % bigger is log2(1.2). Zero stays exactly zero. */
    fun zoom(percent: Int): String = if (percent == 0) "0.0" else (ln(1.0 + percent / 100.0) / ln(2.0)).let { "%.4f".format(java.util.Locale.ROOT, it) }

    /** `audio-spdif`: the codecs to pass through, by mpv's names; empty (nothing passed) decodes everything. */
    fun spdif(formats: Set<AudioCodec>): String = listOf(
        AudioCodec.AC3 to "ac3", AudioCodec.EAC3 to "eac3", AudioCodec.DTS to "dts", AudioCodec.DTS_HD_MA to "dts-hd", AudioCodec.TRUEHD to "truehd",
    ).filter { it.first in formats }.joinToString(",") { it.second }

    /** `target-colorspace-hint`: the display's colour space follows the stream only when HDR output is automatic. */
    fun colourspaceHint(mode: HdrOutputMode): String = if (mode == HdrOutputMode.AUTOMATIC) "auto" else "no"
}
