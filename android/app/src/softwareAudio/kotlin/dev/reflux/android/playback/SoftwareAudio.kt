package dev.reflux.android.playback

import androidx.media3.common.util.UnstableApi
import androidx.media3.decoder.ffmpeg.FfmpegAudioRenderer
import androidx.media3.decoder.ffmpeg.FfmpegLibrary
import androidx.media3.exoplayer.Renderer

/** The software sound decoders of a build made with `-Preflux.softwareAudio=true`: FFmpeg's, as a Media3 renderer (B-230). */
@UnstableApi
internal object SoftwareAudio {
    /**
     * Whether [mimeType] is decoded here, asked of the library itself: what it was built with and, before that, whether its
     * native code loads on this device at all (it is built for arm64-v8a, armeabi-v7a, x86 and x86_64).
     */
    fun decodes(mimeType: String): Boolean = FfmpegLibrary.isAvailable() && FfmpegLibrary.supportsFormat(mimeType)

    /** [renderer] as it is used: FFmpeg's decodes stereo and mono TrueHD too (B-236); any other is left as it is. */
    fun prepared(renderer: Renderer): Renderer = if (renderer is FfmpegAudioRenderer) TrueHdSound(renderer) else renderer
}
