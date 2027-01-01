@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@file:Suppress("DEPRECATION")

package androidx.media3.exoplayer.audio

import android.content.Context

/**
 * Media3's outputs, with the tracks made by [tracks]. `DefaultAudioSink.Builder` makes the same when it is given tracks, but then takes no
 * outputs of ours around them; the setter it uses is open to this package only.
 */
internal fun audioTrackOutputs(context: Context, tracks: DefaultAudioSink.AudioTrackProvider): AudioTrackAudioOutputProvider =
    AudioTrackAudioOutputProvider.Builder(context).setAudioTrackProvider(tracks).build()
