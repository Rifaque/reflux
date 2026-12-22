package dev.reflux.ui

import dev.reflux.core.playback.PlaybackFailure
import dev.reflux.ui.state.Problems
import kotlin.test.Test
import kotlin.test.assertEquals

/** What a viewer is told when a file does not play: the reason, with the format's usual name where the engine gave one. */
class ProblemsTest {
    @Test
    fun aPictureNothingHereDecodesIsNamed() {
        val said = { codecs: List<String> -> Problems.playback(PlaybackFailure.UNSUPPORTED, codecs) }
        assertEquals("This device can't decode this file's video (HEVC).", said(listOf("hevc")))
        assertEquals("This device can't decode this file's video (MPEG-2).", said(listOf("video/mpeg2")))
        assertEquals("This device can't decode this file's video (VC-1 and H.264).", said(listOf("video/wvc1", "vc1", "h264")))
        assertEquals("This device can't decode this file's video.", said(listOf("unknown")))
        assertEquals("This file isn't in a format Reflux can play.", said(emptyList()))
    }
}
