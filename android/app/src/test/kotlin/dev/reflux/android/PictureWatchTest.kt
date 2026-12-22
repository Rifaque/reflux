package dev.reflux.android

import androidx.media3.common.PlaybackException
import dev.reflux.android.playback.Media3Player
import dev.reflux.android.playback.PictureWatch
import org.junit.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** B-274: a decoder that takes a film and gives nothing back is found out, and one that is only slow is left alone. */
class PictureWatchTest {
    private val watch = PictureWatch()
    private val patience = PictureWatch.PATIENCE_MS

    @Test
    fun nothingGivenBackForLongEnoughIsAFailure() {
        assertFalse(watch.stuck(waiting = true, pictures = 0, now = 0))
        assertFalse(watch.stuck(waiting = true, pictures = 0, now = patience - 1))
        assertTrue(watch.stuck(waiting = true, pictures = 0, now = patience))
    }

    @Test
    fun aSlowDecoderIsNotAFailedOne() {
        for (step in 0..40) assertFalse(watch.stuck(waiting = true, pictures = step / 5, now = step * 1_000L), "at $step s")
    }

    @Test
    fun waitingForTheNetworkDoesNotCount() {
        assertFalse(watch.stuck(waiting = true, pictures = 3, now = 0))
        assertFalse(watch.stuck(waiting = false, pictures = 3, now = patience * 3))
        assertFalse(watch.stuck(waiting = true, pictures = 3, now = patience * 3 + 1))
        assertTrue(watch.stuck(waiting = true, pictures = 3, now = patience * 4 + 1))
    }

    @Test
    fun aDecoderTheSystemTookBackDidNotFail() {
        assertTrue(Media3Player.decoderFailed(PlaybackException.ERROR_CODE_DECODING_FAILED))
        assertFalse(Media3Player.decoderFailed(PlaybackException.ERROR_CODE_DECODING_RESOURCES_RECLAIMED))
        assertFalse(Media3Player.decoderFailed(PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED))
    }
}
