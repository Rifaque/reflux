package dev.reflux.android.playback

import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.decoder.DecoderInputBuffer
import androidx.media3.exoplayer.ForwardingRenderer
import androidx.media3.exoplayer.FormatHolder
import androidx.media3.exoplayer.Renderer
import androidx.media3.exoplayer.RendererConfiguration
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.SampleStream

/**
 * FFmpeg's renderer, with stereo and mono TrueHD decoded too (B-236).
 *
 * FFmpeg's TrueHD decoder reads the channel layout of a track whose sound is a single substream (stereo and mono discs; a
 * surround one has a stereo substream besides) only when it was told the number of channels before the first packet. Media3's
 * renderer does not tell it, so it refused every packet: no sound, and a film that never started unless it was short enough to
 * be read to its end. The decoder also learns the number from any track it has read, so before the first packet of such a
 * track, and after every seek, when it starts anew, it is given [PRIMER]. The track's own packets follow, every one.
 */
@UnstableApi
internal class TrueHdSound(renderer: Renderer) : ForwardingRenderer(renderer) {
    private var given: SampleStream? = null
    private var primed: PrimedStream? = null

    override fun enable(
        configuration: RendererConfiguration, formats: Array<out Format>, stream: SampleStream, positionUs: Long, joining: Boolean,
        mayRenderStartOfStream: Boolean, startPositionUs: Long, offsetUs: Long, mediaPeriodId: MediaSource.MediaPeriodId,
    ) = super.enable(configuration, formats, prime(stream, formats), positionUs, joining, mayRenderStartOfStream, startPositionUs, offsetUs, mediaPeriodId)

    override fun replaceStream(
        formats: Array<out Format>, stream: SampleStream, startPositionUs: Long, offsetUs: Long, mediaPeriodId: MediaSource.MediaPeriodId,
    ) = super.replaceStream(formats, prime(stream, formats), startPositionUs, offsetUs, mediaPeriodId)

    override fun resetPosition(positionUs: Long, sampleStreamIsResetToKeyFrame: Boolean) {
        primed?.due = true
        super.resetPosition(positionUs, sampleStreamIsResetToKeyFrame)
    }

    /** The player knows a renderer's stream by the one it gave. */
    override fun getStream(): SampleStream? = if (super.getStream() == null) null else given

    private fun prime(stream: SampleStream, formats: Array<out Format>): SampleStream {
        given = stream
        primed = if (formats.any(::needsPrimer)) PrimedStream(stream) else null
        return primed ?: stream
    }

    private class PrimedStream(private val stream: SampleStream) : SampleStream by stream {
        var due = true

        override fun readData(formatHolder: FormatHolder, buffer: DecoderInputBuffer, readFlags: Int): Int {
            if (!due || readFlags != 0) {
                // A new format may start the decoder anew.
                return stream.readData(formatHolder, buffer, readFlags).also { if (it == C.RESULT_FORMAT_READ) due = true }
            }
            // The next packet is looked at, for its time, and left where it is for the read after this one.
            val read = stream.readData(formatHolder, buffer, SampleStream.FLAG_PEEK)
            if (read != C.RESULT_BUFFER_READ) return read
            due = false
            if (buffer.isEndOfStream) return stream.readData(formatHolder, buffer.apply { clear() }, readFlags)
            buffer.data?.clear()
            buffer.ensureSpaceForWrite(PRIMER.size)
            checkNotNull(buffer.data).put(PRIMER)
            return read
        }
    }

    companion object {
        /** Whether FFmpeg has to be told the channels of [format]'s track first. A track that does not say how many it has counts. */
        fun needsPrimer(format: Format): Boolean = format.sampleMimeType == MimeTypes.AUDIO_TRUEHD && format.channelCount <= 2

        /**
         * One access unit of 5.1 silence, spoiled in the second substream's sound: after the channel layout, which the decoder
         * keeps, and before any sound comes out, so that nothing of it is heard and the output takes the track's own channels.
         */
        val PRIMER: ByteArray = (
            "d04cffd8f8726fba0007800fb752000000008c7f203c0000000000000000e4d12017203af1ea000001100000000108400000" +
            "00036a82048001032000408000244031d474020000063a8e80400000800062cef1ea00002550000000010840000000021062" +
            "0a668204800103200040c80010320004080000000244031d474020000063a8e80400000c75e2008000018ea3a01000002000" +
            "10f5"
            ).chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}
