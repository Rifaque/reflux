@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@file:Suppress("DEPRECATION")

package androidx.media3.exoplayer.audio

import android.content.Context

/**
 * Media3's outputs, with the tracks made by [tracks]. `DefaultAudioSink.Builder` makes the same when it is given tracks, but then takes no
 * outputs of ours around them; the setter it uses is open to this package only.
 *
 * An output that changes the speed itself is given room for half a second of sound at the highest speed. Media3's own highest is eight times:
 * four seconds at the usual speed, all of it lost when the sound goes to another device (B-392). [fastest] is the highest there is here.
 */
internal fun audioTrackOutputs(context: Context, tracks: DefaultAudioSink.AudioTrackProvider, fastest: Float): AudioTrackAudioOutputProvider =
    AudioTrackAudioOutputProvider.Builder(context).setAudioTrackProvider(tracks).setMaxPlaybackSpeed(fastest).build()
