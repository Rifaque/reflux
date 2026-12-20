package dev.reflux.android.playback

import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.Renderer

/**
 * A build without software sound decoders, which is every build unless it is made with `-Preflux.softwareAudio=true`: sound the
 * device does not decode is converted by its server where one can, and otherwise said to be missing before it is played or kept.
 */
@UnstableApi
internal object SoftwareAudio {
    fun decodes(@Suppress("UNUSED_PARAMETER") mimeType: String): Boolean = false

    fun prepared(renderer: Renderer): Renderer = renderer
}
