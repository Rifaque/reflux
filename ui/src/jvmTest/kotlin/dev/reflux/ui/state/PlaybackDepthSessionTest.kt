package dev.reflux.ui.state

import dev.reflux.core.input.SemanticAction
import dev.reflux.core.playback.AudioPreference
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.HdrOutputMode
import dev.reflux.core.playback.PassthroughPolicy
import dev.reflux.core.playback.CapabilityFact
import dev.reflux.library.profileSetting
import dev.reflux.core.playback.CapabilityKind
import dev.reflux.core.playback.OutputInUse
import dev.reflux.core.playback.PictureAbilities
import dev.reflux.core.playback.PictureAdjust
import dev.reflux.core.playback.PictureAspect
import dev.reflux.core.playback.PlayerTrack
import dev.reflux.core.playback.TrackType
import dev.reflux.ui.FakePlatform
import dev.reflux.ui.TestWorld
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The player's depth (Phase 6): chapter steps, the Picture list, a video track, subtitle timing, and what a new title starts
 * with. The engine is a fake that records what it was asked.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PlaybackDepthSessionTest {
    private class Playing(val world: TestWorld, val platform: FakePlatform, val app: AppState) {
        val session: PlaybackSession get() = app.playback!!
        val player get() = platform.players.last()
    }

    private suspend fun TestScope.playing(episode: Int = 0, configure: FakePlatform.() -> Unit = {}): Playing {
        val platform = FakePlatform().apply(configure)
        val world = TestWorld().apply { populate() }
        val app = appState(world, platform)
        app.play(world.episodes("Breaking Bad")[episode].item.id)
        runCurrent()
        assertNotNull(app.playback)
        return Playing(world, platform, app)
    }

    private fun Playing.openAdvanced(target: String) {
        session.toggleMenu(PlayerMenu.ADVANCED)
        val index = session.options(PlayerMenu.ADVANCED).indexOfFirst { it.label == target }
        assertTrue(index >= 0, "Advanced leads to $target: ${session.options(PlayerMenu.ADVANCED).map { it.label }}")
        session.choose(PlayerMenu.ADVANCED, index)
    }

    // PLAY-10 ----------------------------------------------------------------------------------------

    @Test
    fun chapterStepsSeekAndSayTheChaptersName() = runTest {
        val playing = playing()
        val session = playing.session
        session.handle(SemanticAction.CHAPTER_NEXT)
        assertEquals(listOf(60_000L), playing.player.seeks)
        assertEquals("Intro", playing.app.notice)
        session.handle(SemanticAction.CHAPTER_NEXT)
        assertEquals(150_000L, playing.player.seeks.last())
        assertEquals("Part One", playing.app.notice)
        playing.player.playTo(200_000)
        session.handle(SemanticAction.CHAPTER_PREVIOUS)
        assertEquals(150_000L, playing.player.seeks.last(), "well into a chapter, previous restarts it")
        playing.player.playTo(151_000)
        session.handle(SemanticAction.CHAPTER_PREVIOUS)
        assertEquals(60_000L, playing.player.seeks.last(), "just into one, it goes to the one before")
    }

    @Test
    fun theLastChapterHasNoNextAndNextEpisodeKeepsItsOwnControl() = runTest {
        val playing = playing()
        playing.player.playTo(48 * 60_000L)
        val seeks = playing.player.seeks.size
        playing.session.handle(SemanticAction.CHAPTER_NEXT)
        assertEquals(seeks, playing.player.seeks.size, "nothing past the last chapter")
        assertEquals(playing.world.episodes("Breaking Bad")[0].item.id, playing.session.entry?.item?.id, "a chapter step never changes the episode")
    }

    // PLAY-09 ----------------------------------------------------------------------------------------

    @Test
    fun pictureIsInAdvancedAndEachControlReachesTheEngine() = runTest {
        val playing = playing()
        val session = playing.session
        playing.openAdvanced("Picture")
        assertEquals(PlayerMenu.PICTURE, session.menu)
        val labels = session.options(PlayerMenu.PICTURE).map { it.label }
        assertEquals(listOf("Aspect", "Zoom", "Deinterlace", "Brightness", "Contrast", "Saturation", "Gamma", PictureMenu.RESET_LABEL), labels)
        session.handle(SemanticAction.NAVIGATE_RIGHT)
        assertEquals(PictureAspect.WIDE, playing.player.lastPicture.aspect)
        session.handle(SemanticAction.NAVIGATE_DOWN)
        session.handle(SemanticAction.NAVIGATE_RIGHT)
        assertEquals(10, playing.player.lastPicture.zoom)
        session.handle(SemanticAction.NAVIGATE_DOWN)
        session.handle(SemanticAction.NAVIGATE_RIGHT)
        assertTrue(playing.player.lastPicture.deinterlace)
        session.handle(SemanticAction.NAVIGATE_DOWN)
        session.handle(SemanticAction.NAVIGATE_LEFT)
        assertEquals(-10, playing.player.lastPicture.brightness, "left steps back")
        assertFalse(playing.player.lastPicture.isDefault)
    }

    @Test
    fun oneResetPutsEveryControlBack() = runTest {
        val playing = playing()
        val session = playing.session
        playing.openAdvanced("Picture")
        repeat(3) { session.adjust(0, +1) }
        session.adjust(3, +1)
        session.adjust(5, +1)
        assertFalse(playing.player.lastPicture.isDefault)
        val reset = session.options(PlayerMenu.PICTURE).indexOfFirst { it.label == PictureMenu.RESET_LABEL }
        session.choose(PlayerMenu.PICTURE, reset)
        assertEquals(PictureAdjust.DEFAULT, playing.player.lastPicture)
        assertEquals("In use", session.options(PlayerMenu.PICTURE).last().detail)
    }

    @Test
    fun backFromPictureReturnsToAdvanced() = runTest {
        val playing = playing()
        playing.openAdvanced("Picture")
        playing.session.handle(SemanticAction.BACK)
        assertEquals(PlayerMenu.ADVANCED, playing.session.menu)
        playing.session.handle(SemanticAction.BACK)
        assertEquals(null, playing.session.menu)
    }

    @Test
    fun anEngineThatCannotAdjustThePictureIsOfferedNoPicture() = runTest {
        val playing = playing()
        playing.player.abilities = PictureAbilities.NONE
        assertFalse(playing.session.options(PlayerMenu.ADVANCED).any { it.label == "Picture" })
        playing.player.abilities = PictureAbilities(aspectAndZoom = true)
        val lines = playing.session.options(PlayerMenu.ADVANCED).first { it.label == "Picture" }
        assertTrue(lines.opens)
        playing.session.toggleMenu(PlayerMenu.PICTURE.parent!!)
        playing.session.choose(PlayerMenu.ADVANCED, 1)
        assertEquals(listOf("Aspect", "Zoom", PictureMenu.RESET_LABEL), playing.session.options(PlayerMenu.PICTURE).map { it.label }, "no deinterlacing or colour where the engine has none")
    }

    @Test
    fun aspectZoomAndDeinterlacingGoWithTheFileColourStaysForTheSession() = runTest {
        val playing = playing()
        val session = playing.session
        playing.openAdvanced("Picture")
        session.adjust(0, +1)
        session.adjust(1, +1)
        session.adjust(2, +1)
        session.adjust(3, +1)
        session.playNext()
        runCurrent()
        assertEquals(PictureAspect.ORIGINAL, session.picture.aspect)
        assertEquals(0, session.picture.zoom)
        assertFalse(session.picture.deinterlace)
        assertEquals(10, session.picture.brightness, "a screen's colour is not the next file's")
        assertEquals(10, playing.player.lastPicture.brightness)
    }

    // PLAY-11 ----------------------------------------------------------------------------------------

    @Test
    fun aSoundChosenInOneEpisodeHoldsInTheNextAndIsKeptForTheShow() = runTest {
        val playing = playing()
        val session = playing.session
        assertEquals("1", playing.player.state.value.selectedAudioId, "the device's English to begin with")
        session.selectAudio("2")
        assertEquals(AudioPreference("fr"), session.audioPreference)
        session.playNext()
        runCurrent()
        assertEquals("2", playing.player.state.value.selectedAudioId, "French, chosen in the first episode, plays in the second")
        val stored = playing.app.read { profileSetting(AudioPreference.key(playing.world.episodes("Breaking Bad")[0].item.let { (it as dev.reflux.core.model.Episode).showId.value })) }
        assertEquals(AudioPreference("fr").encode(), stored, "kept for the show, for this profile")
    }

    @Test
    fun aShowThatWasNeverChosenForPlaysInTheProfilesLanguageAsBefore() = runTest {
        val playing = playing()
        playing.session.playNext()
        runCurrent()
        assertEquals("1", playing.player.state.value.selectedAudioId)
        assertEquals(null, playing.session.audioPreference)
    }

    // PLAY-12 ----------------------------------------------------------------------------------------

    @Test
    fun aFileWithTwoPicturesOffersTheListAndSwitches() = runTest {
        val playing = playing { }
        assertFalse(playing.session.options(PlayerMenu.ADVANCED).any { it.label == "Video track" }, "an ordinary file shows no list")
        playing.player.load(playing.player.requests.last())
        // The engine reports a second picture.
        val withTwo = FakeVideo.two
        playing.player.tracks = playing.player.tracks + withTwo
        playing.player.load(playing.player.requests.last())
        runCurrent()
        assertEquals(listOf("Video track"), playing.session.options(PlayerMenu.ADVANCED).map { it.label }.filter { it == "Video track" })
        playing.openAdvanced("Video track")
        assertEquals(PlayerMenu.VIDEO_TRACK, playing.session.menu)
        assertEquals(2, playing.session.options(PlayerMenu.VIDEO_TRACK).size)
        playing.session.choose(PlayerMenu.VIDEO_TRACK, 1)
        assertEquals("v2", playing.player.state.value.selectedVideoId)
    }

    // SUB-03 -----------------------------------------------------------------------------------------

    @Test
    fun theDelayStepsByTenthsEitherWayShowsAndResets() = runTest {
        val playing = playing()
        val session = playing.session
        assertFalse(session.options(PlayerMenu.ADVANCED).any { it.label == PlayerMenu.SUBTITLE_DELAY.title }, "no subtitle showing, nothing to time")
        session.selectSubtitle("1")
        runCurrent()
        assertEquals("Early or late", session.options(PlayerMenu.ADVANCED).first { it.label == PlayerMenu.SUBTITLE_DELAY.title }.detail, "not shown while zero")
        playing.openAdvanced(PlayerMenu.SUBTITLE_DELAY.title)
        repeat(3) { session.handle(SemanticAction.NAVIGATE_RIGHT) }
        assertEquals(0.3, playing.player.lastDelay, 1e-9)
        assertEquals("+0.3 s", session.options(PlayerMenu.SUBTITLE_DELAY)[0].detail)
        assertEquals("Subtitles 0.3 seconds later", playing.app.notice)
        repeat(5) { session.handle(SemanticAction.NAVIGATE_LEFT) }
        assertEquals(-0.2, playing.player.lastDelay, 1e-9)
        session.choose(PlayerMenu.SUBTITLE_DELAY, 1)
        assertEquals(0.0, playing.player.lastDelay, 1e-9)
        assertEquals("In use", session.options(PlayerMenu.SUBTITLE_DELAY)[1].detail)
    }

    @Test
    fun theDelayIsShownInAdvancedWhileNotZeroAndTheNextTitleStartsWithNone() = runTest {
        val playing = playing()
        val session = playing.session
        session.selectSubtitle("1")
        playing.openAdvanced(PlayerMenu.SUBTITLE_DELAY.title)
        session.adjust(0, +1)
        session.adjust(0, +1)
        assertEquals("+0.2 s", session.options(PlayerMenu.ADVANCED).first { it.label == PlayerMenu.SUBTITLE_DELAY.title }.detail)
        session.playNext()
        runCurrent()
        assertEquals(0, session.subtitleDelayTenths)
        assertEquals(0.0, playing.player.lastDelay, 1e-9, "the next title starts without a delay")
    }

    @Test
    fun anEngineThatCannotDelayOffersNoDelay() = runTest {
        val playing = playing()
        playing.player.delayable = false
        playing.session.selectSubtitle("1")
        assertFalse(playing.session.options(PlayerMenu.ADVANCED).any { it.label == PlayerMenu.SUBTITLE_DELAY.title })
    }

    // PLAY-13 ----------------------------------------------------------------------------------------

    @Test
    fun theSpeedReturnsToNormalForTheNextTitle() = runTest {
        val playing = playing()
        playing.session.setSpeed(1.5)
        assertEquals(1.5, playing.player.state.value.speed)
        playing.session.playNext()
        runCurrent()
        assertEquals(1.0, playing.player.state.value.speed, "the next title plays at normal speed")
    }

    // PLAY-01, PLAY-02, PLAY-03 ----------------------------------------------------------------------

    @Test
    fun withoutAChoiceThePlatformIsNeverAskedForPassthroughOrHdr() = runTest {
        val playing = playing()
        playing.app.setPassthrough(AudioCodec.AC3, true)
        runCurrent()
        assertTrue(playing.player.passthrough.isEmpty(), "an engine with no such choice is not given one")
    }

    @Test
    fun theOutputRowsAreOfferedOnlyWhereTheEngineCanHonourThem() = runTest {
        suspend fun keys(platform: FakePlatform) = dev.reflux.ui.screens.settings(appState(TestWorld().apply { populate() }, platform)).map { it.key }
        val none = keys(FakePlatform())
        assertTrue(none.none { it.startsWith("passthrough/") || it == "hdr-output" }, "no row for what cannot be done: $none")
        val both = keys(FakePlatform().apply { offersPassthroughChoice = true; offersHdrChoice = true })
        assertEquals(PassthroughPolicy.OFFERED.map { "passthrough/${it.name}" }, both.filter { it.startsWith("passthrough/") }, "one row per format")
        assertTrue("hdr-output" in both)
    }

    @Test
    fun theChosenFormatsReachTheEngineAndTheSpeedTakesThemAwayAndBack() = runTest {
        val playing = playing { offersPassthroughChoice = true; offersHdrChoice = true }
        val app = playing.app
        val session = playing.session
        assertTrue(playing.player.passthrough.isEmpty(), "none chosen, none asked for")
        app.setPassthrough(AudioCodec.AC3, true)
        app.setPassthrough(AudioCodec.TRUEHD, true)
        session.setSpeed(1.0)
        assertEquals(setOf(AudioCodec.AC3, AudioCodec.TRUEHD), playing.player.passthrough)
        assertEquals(null, session.speedNotice)
        session.setSpeed(1.5)
        assertTrue(playing.player.passthrough.isEmpty(), "at 1.5x the sound is decoded here")
        assertEquals(PassthroughPolicy.speedNotice(app.passthroughFormats, 1.5), session.speedNotice)
        assertTrue(session.speedNotice!!.contains("decoded here"))
        session.setSpeed(1.0)
        assertEquals(setOf(AudioCodec.AC3, AudioCodec.TRUEHD), playing.player.passthrough, "back to normal, back to passthrough")
        assertEquals(null, session.speedNotice)
    }

    @Test
    fun theHdrChoiceIsGivenToTheEngineAndKept() = runTest {
        val playing = playing { offersHdrChoice = true }
        assertEquals(HdrOutputMode.SDR, playing.player.hdr, "converted to SDR until the viewer chooses")
        playing.app.setHdrOutput(HdrOutputMode.AUTOMATIC)
        runCurrent()
        assertEquals(HdrOutputMode.AUTOMATIC, playing.app.hdrOutput)
    }

    @Test
    fun anOutputThatDidNotTakeTheChosenFormatIsSaidOnceAndPlaybackGoesOn() = runTest {
        val playing = playing { offersPassthroughChoice = true }
        playing.app.setPassthrough(AudioCodec.AC3, true)
        val player = playing.player
        player.tracks = player.tracks.map { if (it.type == TrackType.AUDIO && it.id == "1") it.copy(codec = "ac3") else it }
        player.load(player.requests.last())
        runCurrent()
        playing.app.setPassthrough(AudioCodec.AC3, true)
        player.reportOutput(OutputInUse(audio = "wasapi", video = "gpu", audioPassedThrough = false, transfer = null, primaries = null))
        runCurrent()
        assertEquals(PassthroughPolicy.REFUSED_NOTICE, playing.app.notice)
        assertEquals(dev.reflux.core.playback.PlayerStatus.PLAYING, player.state.value.status)
    }

    // PLAY-14 ----------------------------------------------------------------------------------------

    @Test
    fun thePlaybackDetailsSayWhereEachCapabilityComesFromAndNameTheOutput() = runTest {
        val playing = playing()
        val session = playing.session
        val before = session.capabilityLines()
        assertEquals(CapabilityKind.entries.size, before.size, "every capability is listed, known or not")
        assertTrue(before.all { it.detail != null })
        assertTrue(before.none { "Sound output" in it.detail.orEmpty() })
        playing.player.reportOutput(OutputInUse(audio = "wasapi", video = "gpu", audioPassedThrough = false, transfer = "bt.1886", primaries = "bt.709"))
        runCurrent()
        val after = session.options(PlayerMenu.INFO).map { it.detail.orEmpty() + ": " + it.label }
        assertTrue(after.any { it.startsWith("Sound output: wasapi") }, "$after")
        assertTrue(after.any { it.startsWith("Picture output: gpu") }, "$after")
        assertTrue(CapabilityFact.unknown(CapabilityKind.HDR_OUTPUT).line().contains("not known yet"))
    }

    // PLAY-15 ----------------------------------------------------------------------------------------

    @Test
    fun noNewControlIsAButtonOnTheBar() {
        val bar = dev.reflux.ui.player.PlayerControls.of(
            dev.reflux.design.FormFactor.DESKTOP, dev.reflux.core.input.InputModality.POINTER, systemVolume = false,
            fullscreenMode = FullscreenMode.WINDOW, fullscreen = false, portrait = false, hasPrevious = true, hasNext = true,
            menus = PlayerMenu.entries.filter { it != PlayerMenu.INFO },
        )
        assertTrue(listOf(PlayerMenu.PICTURE, PlayerMenu.VIDEO_TRACK, PlayerMenu.SUBTITLE_DELAY).none { it in bar.lists || it == bar.more }, "they are reached from Advanced, as lines, not as buttons")
    }

}

/** The second picture of a two-picture fixture, as an engine lists it. */
private object FakeVideo {
    val two = listOf(
        PlayerTrack("v1", TrackType.VIDEO, title = "Main", position = 0),
        PlayerTrack("v2", TrackType.VIDEO, title = "Alternate", position = 1),
    )
}

/** Picture lines for an HDR picture, without a session: colour is off with its reason, and nothing moves. */
class PictureMenuTest {
    private val all = PictureAbilities(aspectAndZoom = true, deinterlace = true, colour = true)

    @Test
    fun anHdrPictureHasNoColourControlsAndSaysWhy() {
        val lines = PictureMenu.lines(PictureAdjust.DEFAULT, all, hdr = true)
        assertEquals(PictureMenu.HDR_REASON, lines.first { it.first == PictureLine.NOTE }.second.label)
        assertTrue(lines.filter { it.first in setOf(PictureLine.BRIGHTNESS, PictureLine.CONTRAST, PictureLine.SATURATION, PictureLine.GAMMA) }.all { it.second.detail == "Unavailable" })
        assertEquals(PictureAdjust.DEFAULT, PictureMenu.step(PictureAdjust.DEFAULT, PictureLine.BRIGHTNESS, +1, hdr = true))
        assertEquals(PictureAspect.WIDE, PictureMenu.step(PictureAdjust.DEFAULT, PictureLine.ASPECT, +1, hdr = true).aspect, "aspect still works on HDR")
    }

    @Test
    fun valuesAreSaidInWords() {
        assertEquals("Normal", PictureMenu.words(0, "Brighter", "Darker"))
        assertEquals("Brighter +20", PictureMenu.words(20, "Brighter", "Darker"))
        assertEquals("Darker \u221210", PictureMenu.words(-10, "Brighter", "Darker"))
    }

    @Test
    fun stepsWrapRoundAndEachControlIsAtItsFirstValueAtZero() {
        var adjust = PictureAdjust.DEFAULT
        repeat(PictureAdjust.ZOOMS.size) { adjust = PictureMenu.step(adjust, PictureLine.ZOOM, +1, hdr = false) }
        assertEquals(0, adjust.zoom, "all the way round")
        assertEquals(50, PictureMenu.step(PictureAdjust.DEFAULT, PictureLine.ZOOM, -1, hdr = false).zoom)
        assertEquals(null, PictureMenu.summary(PictureAdjust.DEFAULT))
        assertEquals("16:9, zoom +10%", PictureMenu.summary(PictureAdjust(aspect = PictureAspect.WIDE, zoom = 10)))
    }

    @Test
    fun theSpokenDelayMatchesTheLine() {
        assertEquals("0.0 s", SubtitleTimingMenu.lines(0)[0].detail)
        assertEquals("\u22120.4 s", SubtitleTimingMenu.lines(-4)[0].detail)
    }
}
