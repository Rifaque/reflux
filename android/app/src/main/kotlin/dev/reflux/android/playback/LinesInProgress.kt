@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package dev.reflux.android.playback

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.extractor.Extractor
import androidx.media3.extractor.ExtractorInput
import androidx.media3.extractor.ExtractorOutput
import androidx.media3.extractor.ExtractorsFactory
import androidx.media3.extractor.ForwardingExtractor
import androidx.media3.extractor.ForwardingExtractorOutput
import androidx.media3.extractor.ForwardingExtractorsFactory
import androidx.media3.extractor.ForwardingSeekMap
import androidx.media3.extractor.ForwardingTrackOutput
import androidx.media3.extractor.PositionHolder
import androidx.media3.extractor.SeekMap
import androidx.media3.extractor.TrackOutput
import androidx.media3.extractor.mkv.MatroskaExtractor

/**
 * Subtitle lines inside a Matroska file lie between its pictures, each where it begins. The engine reads from the key frame before the
 * place that was asked for, so a line that began before that key frame and is still to be read there was never seen (B-371).
 *
 * After a jump, reading begins a little earlier than the engine asked. Until it is where the engine wanted to begin, only subtitles are
 * handed on: no picture and no sound is decoded that was not before, so the jump costs the reading alone, and that is kept to [budget].
 *
 * @param wanted whether a track inside the file is chosen. Asked on the engine's threads.
 * @param budget how many bytes may be read for it.
 */
internal class LinesInProgress(factory: ExtractorsFactory, private val wanted: () -> Boolean, private val budget: () -> Long) : ForwardingExtractorsFactory(factory) {
    override fun createExtractors(): Array<Extractor> = led(super.createExtractors())

    override fun createExtractors(uri: Uri, responseHeaders: Map<String, List<String>>): Array<Extractor> = led(super.createExtractors(uri, responseHeaders))

    private fun led(extractors: Array<Extractor>): Array<Extractor> =
        Array(extractors.size) { index -> extractors[index].let { if (it.underlyingImplementation is MatroskaExtractor) Led(it, wanted, budget) else it } }

    private class Led(extractor: Extractor, private val wanted: () -> Boolean, private val budget: () -> Long) : ForwardingExtractor(extractor) {
        private var map: SeekMap? = null

        /** Where the engine wanted to begin: what lies before it is for the subtitles alone. Nothing does unless a jump was led. */
        private var beginsAt = NOWHERE
        private var input: ExtractorInput? = null

        override fun init(extractorOutput: ExtractorOutput) = super.init(object : ForwardingExtractorOutput(extractorOutput) {
            override fun track(id: Int, type: Int): TrackOutput = super.track(id, type).let { if (type == C.TRACK_TYPE_TEXT) it else Held(it) }

            override fun seekMap(seekMap: SeekMap) {
                map = seekMap
                super.seekMap(object : ForwardingSeekMap(seekMap) {
                    override fun getSeekPoints(timeUs: Long): SeekMap.SeekPoints =
                        if (!seekMap.isSeekable || !wanted()) super.getSeekPoints(timeUs)
                        else SeekMap.SeekPoints(ledFrom(timeUs, budget()) { seekMap.getSeekPoints(it).first })
                })
            }
        })

        override fun read(input: ExtractorInput, seekPosition: PositionHolder): Int {
            this.input = input
            return super.read(input, seekPosition)
        }

        override fun seek(position: Long, timeUs: Long) {
            val asked = map?.takeIf { it.isSeekable }?.getSeekPoints(timeUs)?.first?.position
            beginsAt = if (asked != null && position < asked) asked else NOWHERE
            super.seek(position, timeUs)
        }

        /**
         * A sample is told after its last byte: one that ends where the wanted cluster begins still belongs to the one before. Its bytes are
         * written and skipped by the queue, which the budget bounds; held back, they would have to be known before they are read.
         */
        private inner class Held(track: TrackOutput) : ForwardingTrackOutput(track) {
            override fun sampleMetadata(timeUs: Long, flags: Int, size: Int, offset: Int, cryptoData: TrackOutput.CryptoData?) {
                if ((input?.position ?: Long.MAX_VALUE) <= beginsAt) return
                super.sampleMetadata(timeUs, flags, size, offset, cryptoData)
            }
        }
    }

    companion object {
        private const val NOWHERE = -1L

        /** How far back a line in progress is looked for: few last longer. The shorter ones are for a film too large to read so much of. */
        private val LEADS_US = longArrayOf(10_000_000, 6_000_000, 3_000_000)

        /** The earliest place to begin that costs no more than [budget] bytes before where [at] would have begun for [timeUs]; that place itself if none does. */
        internal inline fun ledFrom(timeUs: Long, budget: Long, at: (Long) -> androidx.media3.extractor.SeekPoint): androidx.media3.extractor.SeekPoint {
            val asked = at(timeUs)
            for (lead in LEADS_US) {
                val earlier = at((timeUs - lead).coerceAtLeast(0))
                if (asked.position - earlier.position in 0..budget) return earlier
            }
            return asked
        }

        /** What a connection of [bitsPerSecond] reads in well under half a second, within reason; a file on the device is read as far as is any use. */
        internal fun budgetBytes(bitsPerSecond: Long, local: Boolean): Long =
            if (local) MOST_BYTES else (bitsPerSecond / 8 * 3 / 10).coerceIn(0, MOST_BYTES)

        private const val MOST_BYTES = 16L * 1024 * 1024
    }
}
