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
    /** What the engine draws with none of the controls touched: [properties] of [PictureAdjust.DEFAULT] is exactly this. */
    val ENGINE_DEFAULTS: List<Pair<String, String>> = listOf(
        "video-aspect-override" to OWN_ASPECT,
        "panscan" to "0.0",
        "video-zoom" to "0.0",
        "brightness" to "0",
        "contrast" to "0",
        "saturation" to "0",
        "gamma" to "0",
        "deinterlace" to "no",
    )

    /** Where the engine says which value of `video-aspect-override` is the file's own shape: its default. */
    const val OWN_ASPECT_PROPERTY = "option-info/video-aspect-override/default-value"

    /** The file's own shape where the engine does not say: today's libmpv (0.42, which Windows builds carry). */
    const val OWN_ASPECT = "no"

    /**
     * [ownAspect] is the engine's value for the file's own shape ([OWN_ASPECT_PROPERTY]). It changed between versions: in
     * libmpv 0.37 (Ubuntu 24.04) it is `-1` and `no` means square pixels, which squeezes a picture whose pixels are not.
     */
    fun properties(adjust: PictureAdjust, ownAspect: String = OWN_ASPECT): List<Pair<String, String>> {
        val picture = adjust.normalized()
        return listOf(
            "video-aspect-override" to (picture.aspect.ratio ?: ownAspect),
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
