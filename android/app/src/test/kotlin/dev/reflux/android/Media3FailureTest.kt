package dev.reflux.android

import androidx.media3.common.PlaybackException
import dev.reflux.android.playback.Media3Player
import dev.reflux.core.playback.PlaybackFailure
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Media3 decides by itself, through its read timeout and retries, that a source which went silent cannot be
 * reached. That failure must arrive as the `Player` contract's unreachable source, which the shared player
 * shows at once as the source having stopped, with Try again (DECISIONS.md, 2026-10-16).
 */
class Media3FailureTest {
    @Test
    fun aStreamThatIsNotWhatItsPlaylistDeclaredIsNotAnUnreachableFile() {
        val mismatch = java.io.IOException(androidx.media3.exoplayer.hls.SampleQueueMappingException("audio/mp4a-latm"))
        assertEquals(PlaybackFailure.UNKNOWN, Media3Player.failureOf(mismatch, PlaybackException.ERROR_CODE_IO_UNSPECIFIED))
        assertEquals(PlaybackFailure.UNREACHABLE, Media3Player.failureOf(java.io.IOException("reset"), PlaybackException.ERROR_CODE_IO_UNSPECIFIED))
    }

    /** A film cut to its first megabytes (B-285): the extractor runs into the file's end, which is no source gone away. */
    @Test
    fun aFileThatEndsBeforeItsFilmIsIncompleteAndNotGone() {
        val cut = java.io.IOException("Unexpected end", java.io.EOFException())
        assertEquals(PlaybackFailure.INCOMPLETE, Media3Player.failureOf(java.io.EOFException(), PlaybackException.ERROR_CODE_IO_UNSPECIFIED))
        assertEquals(PlaybackFailure.INCOMPLETE, Media3Player.failureOf(cut, PlaybackException.ERROR_CODE_IO_UNSPECIFIED))
        // Its index points past the end: the file's own reader says so, or a server's 416 does, inside a bad status.
        val past = androidx.media3.datasource.DataSourceException(PlaybackException.ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE)
        assertEquals(PlaybackFailure.INCOMPLETE, Media3Player.failureOf(past, PlaybackException.ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE))
        assertEquals(PlaybackFailure.INCOMPLETE, Media3Player.failureOf(java.io.IOException("416", past), PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS))
        // The same exception from a connection that broke is the network's, and is said as before.
        assertEquals(PlaybackFailure.UNREACHABLE, Media3Player.failureOf(java.io.EOFException(), PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED))
    }

    @Test
    fun aSourceThatWentSilentIsUnreachable() {
        for (code in listOf(
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
            PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND,
            PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
        )) {
            assertEquals(PlaybackFailure.UNREACHABLE, Media3Player.failureOf(code), "error code $code")
        }
    }

    @Test
    fun otherFailuresAreNotOfferedAsASourceProblem() {
        assertEquals(PlaybackFailure.UNSUPPORTED, Media3Player.failureOf(PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED))
        assertEquals(PlaybackFailure.UNSUPPORTED, Media3Player.failureOf(PlaybackException.ERROR_CODE_DECODING_FAILED))
        assertEquals(PlaybackFailure.OUTPUT, Media3Player.failureOf(PlaybackException.ERROR_CODE_AUDIO_TRACK_INIT_FAILED))
        assertEquals(PlaybackFailure.UNKNOWN, Media3Player.failureOf(PlaybackException.ERROR_CODE_UNSPECIFIED))
    }

    @Test
    fun aWindowStillBeingPreparedSaysNothingAboutSeeking() {
        assertEquals(null, Media3Player.seekableOf(placeholder = true, seekable = false), "a stand-in for media not read yet")
        assertEquals(false, Media3Player.seekableOf(placeholder = false, seekable = false))
        assertEquals(true, Media3Player.seekableOf(placeholder = false, seekable = true))
    }

    /** Media3 plays such a file's sound on over a black picture (B-249). */
    @Test
    fun aPictureNoDecoderTakesIsFoundInTheTracks() {
        assertEquals(listOf("video/wvc1"), Media3Player.undecodableVideo(listOf("video/wvc1" to false), hasSound = true))
        assertEquals(emptyList(), Media3Player.undecodableVideo(listOf("video/avc" to true), hasSound = true))
        assertEquals(emptyList(), Media3Player.undecodableVideo(listOf("video/wvc1" to false, "video/avc" to true), hasSound = true), "one of them plays")
        assertEquals(listOf("unknown"), Media3Player.undecodableVideo(emptyList(), hasSound = true), "a track the extractor left out")
        assertEquals(emptyList(), Media3Player.undecodableVideo(emptyList(), hasSound = false), "nothing is known yet")
    }
}
