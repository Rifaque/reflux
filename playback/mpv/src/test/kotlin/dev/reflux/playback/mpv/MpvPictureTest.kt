package dev.reflux.playback.mpv

import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.HdrOutputMode
import dev.reflux.core.playback.PictureAdjust
import dev.reflux.core.playback.PictureAspect
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** What the picture controls, passthrough and HDR output ask of libmpv (PLAY-09, PLAY-01, PLAY-03). No engine is needed. */
class MpvPictureTest {
    private fun props(adjust: PictureAdjust) = MpvPicture.properties(adjust).toMap()

    @Test
    fun withEveryControlAtZeroTheEngineIsAskedForExactlyWhatItDoesAlready() {
        assertEquals(MpvPicture.ENGINE_DEFAULTS, MpvPicture.properties(PictureAdjust.DEFAULT))
        assertEquals(
            setOf("video-aspect-override", "panscan", "video-zoom", "brightness", "contrast", "saturation", "gamma", "deinterlace"),
            MpvPicture.ENGINE_DEFAULTS.map { it.first }.toSet(),
        )
    }

    @Test
    fun eachControlAwayFromZeroChangesItsOwnPropertyAndNoOther() {
        val base = props(PictureAdjust.DEFAULT)
        fun changed(adjust: PictureAdjust) = props(adjust).filter { (name, value) -> base[name] != value }.keys
        assertEquals(setOf("video-aspect-override"), changed(PictureAdjust(aspect = PictureAspect.WIDE)))
        assertEquals("16:9", props(PictureAdjust(aspect = PictureAspect.WIDE))["video-aspect-override"])
        assertEquals("21:9", props(PictureAdjust(aspect = PictureAspect.CINEMA))["video-aspect-override"])
        assertEquals(setOf("panscan"), changed(PictureAdjust(aspect = PictureAspect.FILL)))
        assertEquals(setOf("video-zoom"), changed(PictureAdjust(zoom = 20)))
        assertEquals(setOf("brightness"), changed(PictureAdjust(brightness = -20)))
        assertEquals(setOf("contrast"), changed(PictureAdjust(contrast = 10)))
        assertEquals(setOf("saturation"), changed(PictureAdjust(saturation = 50)))
        assertEquals(setOf("gamma"), changed(PictureAdjust(gamma = -10)))
        assertEquals(setOf("deinterlace"), changed(PictureAdjust(deinterlace = true)))
        assertEquals("yes", props(PictureAdjust(deinterlace = true))["deinterlace"])
        assertEquals("-20", props(PictureAdjust(brightness = -20))["brightness"])
    }

    @Test
    fun theFilesOwnShapeIsAskedForInTheEnginesOwnWord() {
        val older = MpvPicture.properties(PictureAdjust.DEFAULT, ownAspect = "-1.000000").toMap()
        assertEquals("-1.000000", older["video-aspect-override"])
        assertEquals("16:9", MpvPicture.properties(PictureAdjust(aspect = PictureAspect.WIDE), ownAspect = "-1.000000").toMap()["video-aspect-override"])
        assertEquals(props(PictureAdjust.DEFAULT) - "video-aspect-override", older - "video-aspect-override")
    }

    @Test
    fun zoomIsTheLogarithmMpvWantsAndZeroIsExactlyZero() {
        assertEquals("0.0", MpvPicture.zoom(0))
        assertEquals("1.0000", MpvPicture.zoom(100))
        assertEquals("0.2630", MpvPicture.zoom(20))
        assertEquals("0.5850", MpvPicture.zoom(50))
    }

    @Test
    fun aValueOffTheStepsIsBroughtToTheNearestStepBeforeItReachesTheEngine() {
        assertEquals("20", props(PictureAdjust(contrast = 17))["contrast"])
        assertEquals("0.5850", props(PictureAdjust(zoom = 49))["video-zoom"])
    }

    @Test
    fun resetIsTheDefaultsInOneStep() {
        val changed = PictureAdjust(PictureAspect.CLASSIC, 30, 10, -10, 20, -30, true)
        assertFalse(changed.isDefault)
        assertEquals(MpvPicture.ENGINE_DEFAULTS, MpvPicture.properties(PictureAdjust.DEFAULT), "reset is asked as the defaults")
    }

    @Test
    fun passthroughIsOnlyTheFormatsChosenInMpvsNames() {
        assertEquals("", MpvPicture.spdif(emptySet()))
        assertEquals("ac3,eac3", MpvPicture.spdif(setOf(AudioCodec.EAC3, AudioCodec.AC3)))
        assertEquals("dts,dts-hd,truehd", MpvPicture.spdif(setOf(AudioCodec.TRUEHD, AudioCodec.DTS_HD_MA, AudioCodec.DTS)))
        assertEquals("", MpvPicture.spdif(setOf(AudioCodec.AAC, AudioCodec.FLAC)), "nothing else is ever passed through")
    }

    @Test
    fun theDisplaysColourSpaceFollowsTheStreamOnlyWhenHdrOutputIsAutomatic() {
        assertEquals("auto", MpvPicture.colourspaceHint(HdrOutputMode.AUTOMATIC))
        assertEquals("no", MpvPicture.colourspaceHint(HdrOutputMode.SDR))
    }
}
