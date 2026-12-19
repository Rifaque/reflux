package dev.reflux.core.playback

import dev.reflux.core.input.InputContext
import dev.reflux.core.input.InputMapping
import dev.reflux.core.input.Key
import dev.reflux.core.input.SemanticAction
import dev.reflux.core.model.MediaId
import dev.reflux.core.source.PlaybackTarget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class DepthPlayer : Player {
    override val state = MutableStateFlow(PlayerState())
    override val capabilities: DeviceCapabilities = Devices.laptop1080
    val seeks = mutableListOf<Long>()
    override fun load(request: PlaybackRequest) = Unit
    override fun play() = Unit
    override fun pause() = Unit
    override fun seekTo(positionMs: Long) { seeks += positionMs; state.value = state.value.copy(positionMs = positionMs) }
    override fun setSpeed(speed: Double) = Unit
    override fun setVolume(volume: Int) = Unit
    override fun setMuted(muted: Boolean) = Unit
    override fun selectAudio(trackId: String) = Unit
    override fun selectSubtitle(trackId: String?) = Unit
    override fun stop() = Unit
    override fun close() = Unit
}

private object NoReporter : WatchReporter {
    override fun progress(itemId: MediaId, positionMs: Long, durationMs: Long?) = Unit
    override fun stopped(itemId: MediaId, positionMs: Long, durationMs: Long?) = Unit
}

/** Chapters, subtitle delay, picture controls, the audio language kept for a show and the passthrough rule (PLAY-10, SUB-03, PLAY-09, PLAY-11, PLAY-01/02/13). */
class PlaybackDepthTest {
    private val three = listOf(Chapter("Opening", 0), Chapter("Middle", 30_000), Chapter("End", 60_000))

    // PLAY-10 ---------------------------------------------------------------------------------------

    @Test
    fun nextGoesToTheFirstChapterAfterThePositionAndNowhereInTheLast() {
        assertEquals(30_000, ChapterSteps.next(three, 0)?.startMs)
        assertEquals(60_000, ChapterSteps.next(three, 45_000)?.startMs)
        assertNull(ChapterSteps.next(three, 60_000), "the last chapter has no next")
        assertNull(ChapterSteps.next(three, 90_000))
        assertNull(ChapterSteps.next(emptyList(), 10_000))
    }

    @Test
    fun previousRestartsTheChapterUnlessItIsOnlyJustBegun() {
        assertEquals(30_000, ChapterSteps.previous(three, 45_000)?.startMs, "well into a chapter: its own start")
        assertEquals(0, ChapterSteps.previous(three, 31_000)?.startMs, "just into one: the chapter before")
        assertEquals(30_000, ChapterSteps.previous(three, 30_000 + ChapterSteps.RESTART_WITHIN_MS + 1)?.startMs)
        assertEquals(0, ChapterSteps.previous(three, 1_000)?.startMs, "in the first chapter, its start: a step back always lands")
        assertEquals(60_000, ChapterSteps.previous(three, 90_000)?.startMs, "past the last start, the last chapter")
    }

    @Test
    fun aFirstChapterThatStartsLateIsStillFoundFromBeforeIt() {
        val late = listOf(Chapter("Intro", 5_000), Chapter("Main", 20_000))
        assertNull(ChapterSteps.previous(late, 1_000), "before the first chapter there is none of them")
        assertEquals(5_000, ChapterSteps.next(late, 1_000)?.startMs)
    }

    @Test
    fun namesAreTheChaptersTitleOrItsNumber() {
        val chapters = listOf(Chapter(null, 0), Chapter("  ", 10), Chapter("Finale", 20))
        assertEquals(listOf("Chapter 1", "Chapter 2", "Finale"), chapters.map { ChapterSteps.name(chapters, it) })
        assertEquals(1, ChapterSteps.indexAt(three, 30_000))
        assertNull(ChapterSteps.indexAt(listOf(Chapter("x", 5_000)), 1_000))
    }

    @Test
    fun theControllerStepsThroughAThreeChapterFixtureWithOneSeekEach() = runTest(UnconfinedTestDispatcher()) {
        val player = DepthPlayer()
        val controller = PlaybackController(player, MediaId("m"), NoReporter, TrackPreferences(listOf("en")))
        controller.start(backgroundScope, PlaybackRequest(PlaybackTarget("file:///m.mkv"), "M"))
        player.state.value = PlayerState(status = PlayerStatus.PLAYING, positionMs = 10_000, durationMs = 90_000, chapters = three)
        assertTrue(controller.handle(SemanticAction.CHAPTER_NEXT))
        assertTrue(controller.handle(SemanticAction.CHAPTER_NEXT))
        controller.handle(SemanticAction.CHAPTER_NEXT)
        assertEquals(listOf(30_000L, 60_000L), player.seeks, "the last chapter has no next, so the third step asks nothing")
        player.state.value = player.state.value.copy(positionMs = 65_000)
        controller.handle(SemanticAction.CHAPTER_PREVIOUS)
        assertEquals(60_000L, player.seeks.last(), "well into the last chapter, previous restarts it ...")
        player.state.value = player.state.value.copy(positionMs = 61_000)
        controller.handle(SemanticAction.CHAPTER_PREVIOUS)
        assertEquals(30_000L, player.seeks.last(), "... and just into it, goes to the one before")
    }

    @Test
    fun anEngineThatCannotSeekIsAskedForNothingAndTheRefusalIsHeard() = runTest(UnconfinedTestDispatcher()) {
        val player = DepthPlayer()
        var refused: Long? = null
        val controller = PlaybackController(player, MediaId("m"), NoReporter, TrackPreferences(listOf("en")), onSeekRefused = { refused = it })
        controller.start(backgroundScope, PlaybackRequest(PlaybackTarget("file:///m.mkv"), "M"))
        player.state.value = PlayerState(status = PlayerStatus.PLAYING, positionMs = 10_000, chapters = three, seekable = false)
        controller.handle(SemanticAction.CHAPTER_NEXT)
        assertEquals(emptyList(), player.seeks)
        assertEquals(30_000L, refused)
    }

    @Test
    fun theKeyboardStepsChaptersWhilePlayingAndOnlyThen() {
        assertEquals(SemanticAction.CHAPTER_NEXT, InputMapping.map(Key.BRACKET_RIGHT, InputContext.PLAYBACK))
        assertEquals(SemanticAction.CHAPTER_PREVIOUS, InputMapping.map(Key.BRACKET_LEFT, InputContext.PLAYBACK))
        assertNull(InputMapping.map(Key.BRACKET_RIGHT, InputContext.BROWSE))
        assertEquals(SemanticAction.NEXT, InputMapping.map(Key.MEDIA_NEXT, InputContext.PLAYBACK), "the next episode keeps its own key")
        assertEquals(SemanticAction.NEXT, InputMapping.map(Key.PAGE_DOWN, InputContext.PLAYBACK))
    }

    // SUB-03 ----------------------------------------------------------------------------------------

    @Test
    fun theDelayMovesInTenthsOfASecondAndStaysWithinAMinute() {
        assertEquals(1, SubtitleDelay.step(0, +1))
        assertEquals(-1, SubtitleDelay.step(0, -1))
        assertEquals(0, SubtitleDelay.step(SubtitleDelay.step(0, +1), -1))
        assertEquals(0.3, SubtitleDelay.seconds(3), 1e-9)
        assertEquals(SubtitleDelay.LIMIT_TENTHS, SubtitleDelay.step(SubtitleDelay.LIMIT_TENTHS, +1))
        assertEquals(-SubtitleDelay.LIMIT_TENTHS, SubtitleDelay.step(-SubtitleDelay.LIMIT_TENTHS, -1))
        assertEquals(3, SubtitleDelay.tenths(0.31))
    }

    @Test
    fun theDelayIsSaidInWordsAndNumbers() {
        assertEquals("0.0 s", SubtitleDelay.label(0))
        assertEquals("+0.3 s", SubtitleDelay.label(3))
        assertEquals("\u22121.2 s", SubtitleDelay.label(-12))
        assertEquals("no delay", SubtitleDelay.spoken(0))
        assertEquals("0.3 seconds later", SubtitleDelay.spoken(3))
        assertEquals("1.2 seconds earlier", SubtitleDelay.spoken(-12))
    }

    // PLAY-09 ---------------------------------------------------------------------------------------

    @Test
    fun theDefaultPictureAsksForNothingAndAnyChangeIsSeen() {
        assertTrue(PictureAdjust.DEFAULT.isDefault)
        assertTrue(!PictureAdjust.DEFAULT.colourChanged)
        assertTrue(PictureAdjust(brightness = 10).colourChanged)
        assertEquals(PictureAdjust(zoom = 20), PictureAdjust(zoom = 22).normalized(), "kept inside the steps")
        assertEquals(0, PictureAdjust(brightness = 3).normalized().brightness, "the nearest step")
        assertEquals(PictureAdjust(aspect = PictureAspect.WIDE, zoom = 10), PictureAdjust(aspect = PictureAspect.WIDE, zoom = 10, brightness = 30, gamma = -20).withoutColour())
    }

    @Test
    fun theBoxTakesTheViewersShapeOrTheFilesAndFillCoversTheWindow() {
        assertEquals(2.0f, PictureLayout.aspect(2.0f, PictureAdjust.DEFAULT))
        assertEquals(16f / 9f, PictureLayout.aspect(2.35f, PictureAdjust(aspect = PictureAspect.WIDE)), 1e-6f)
        assertEquals(4f / 3f, PictureLayout.aspect(2.35f, PictureAdjust(aspect = PictureAspect.CLASSIC)), 1e-6f)
        assertEquals(2.35f, PictureLayout.aspect(2.35f, PictureAdjust(aspect = PictureAspect.FILL)), "fill keeps the shape and grows it")
        assertEquals(1f, PictureLayout.scale(2f, 16f / 9f, PictureAdjust.DEFAULT), "as it fits")
        assertEquals(1.2f, PictureLayout.scale(2f, 16f / 9f, PictureAdjust(zoom = 20)), 1e-6f)
        assertEquals(2.35f / (16f / 9f), PictureLayout.scale(2.35f, 16f / 9f, PictureAdjust(aspect = PictureAspect.FILL)), 1e-5f, "a wide film fills the height")
        assertEquals(16f / 9f / (4f / 3f), PictureLayout.scale(4f / 3f, 16f / 9f, PictureAdjust(aspect = PictureAspect.FILL)), 1e-5f, "a tall film fills the width")
    }

    // PLAY-11 ---------------------------------------------------------------------------------------

    private val dual = listOf(
        PlayerTrack("1", TrackType.AUDIO, language = "en", channels = 6, default = true, position = 0),
        PlayerTrack("2", TrackType.AUDIO, language = "ja", channels = 2, position = 1),
    )

    @Test
    fun aKeptAudioLanguageChoosesTheSoundWithoutChangingWhenSubtitlesShow() {
        val device = TrackPreferences(listOf("en"))
        assertEquals("1", TrackSelector.selectAudio(dual, device)?.id)
        val kept = device.withAudio(AudioPreference("ja"))
        assertEquals("2", TrackSelector.selectAudio(dual, kept)?.id, "Japanese, chosen in the last episode, holds in the next")
        assertEquals(device.languages, kept.languages, "it is a choice of sound, not a statement of what the viewer understands")
        val jaAudio = dual[1]
        assertEquals("1", TrackSelector.selectSubtitle(listOf(PlayerTrack("1", TrackType.SUBTITLE, language = "en")), jaAudio, kept)?.id, "English subtitles still come with Japanese sound")
        assertEquals("1", TrackSelector.selectAudio(dual, device.withAudio(AudioPreference("fr")))?.id, "a language the episode lacks falls back to the profile's")
    }

    @Test
    fun aProfileThatPrefersJapaneseStartsADualAudioEpisodeInJapaneseAndAnotherInEnglish() {
        val japanese = ProfilePlayback(audio = listOf("ja")).over(listOf("en"))
        val english = ProfilePlayback.DEFAULT.over(listOf("en"))
        assertEquals("2", TrackSelector.selectAudio(dual, japanese)?.id)
        assertEquals("1", TrackSelector.selectAudio(dual, english)?.id)
    }

    @Test
    fun aKeptLanguageBecomesTheTracksOfAFileThatPlaysAsItIs() {
        val file = listOf(AudioStream(AudioCodec.AAC, 2, "eng", default = true), AudioStream(AudioCodec.AAC, 6, "jpn"), AudioStream(AudioCodec.AAC, 2, "jpn"))
        val planned = TrackDirective(AudioDirective.Track(0), SubtitleDirective.Off)
        val japanese = AudioPreference("ja").applyTo(file, planned)!!
        assertEquals(AudioDirective.Track(1), japanese.audio, "the Japanese track with the most channels")
        assertEquals(SubtitleDirective.Off, japanese.subtitle, "what was planned for subtitles stays")
        assertEquals(planned, AudioPreference("fr").applyTo(file, planned), "no French in this file: what was planned")
        val chosen = TrackDirective(AudioDirective.Track(0, explicit = true), SubtitleDirective.EngineChoice)
        assertEquals(chosen, AudioPreference("ja").applyTo(file, chosen), "a track the viewer chose just now stands")
        val none = TrackDirective(AudioDirective.None, SubtitleDirective.EngineChoice)
        assertEquals(none, AudioPreference("ja").applyTo(file, none), "a sound that cannot play is not replaced")
        assertEquals(AudioDirective.Track(1), AudioPreference("ja").applyTo(file, null)?.audio)
    }

    @Test
    fun anAudioPreferenceRoundTripsAndForgetsWhatIsDamaged() {
        assertEquals(AudioPreference("ja"), AudioPreference.decode(AudioPreference("ja").encode()))
        assertNull(AudioPreference.decode(null))
        assertNull(AudioPreference.decode("v2;lang=ja"))
        assertNull(AudioPreference.decode("v1;lang=1"))
        assertEquals("audio.work:show1", AudioPreference.key("show1"))
        assertNotNull(AudioPreference.decode("v1;lang=JA"))
    }

    // PLAY-01, PLAY-02, PLAY-13 ---------------------------------------------------------------------

    @Test
    fun anotherSpeedDecodesTheSoundForThatPlaybackAndNormalSpeedPassesItAgain() {
        val chosen = setOf(AudioCodec.AC3, AudioCodec.EAC3)
        assertEquals(chosen, PassthroughPolicy.effective(chosen, 1.0))
        assertEquals(emptySet(), PassthroughPolicy.effective(chosen, 1.25))
        assertEquals(emptySet(), PassthroughPolicy.effective(chosen, 0.5))
        assertTrue(PassthroughPolicy.speedDecodes(chosen, 1.5))
        assertNull(PassthroughPolicy.speedNotice(chosen, 1.0))
        assertNull(PassthroughPolicy.speedNotice(emptySet(), 1.5), "nothing was chosen, so nothing is taken away")
        assertNotNull(PassthroughPolicy.speedNotice(chosen, 1.5))
    }

    @Test
    fun onlyReceiverFormatsAreOfferedForPassthrough() {
        assertEquals(setOf(AudioCodec.AC3), PassthroughPolicy.effective(setOf(AudioCodec.AC3, AudioCodec.AAC), 1.0))
    }

    @Test
    fun aRefusingOutputIsReportedOnlyForAFormatThatWasAskedFor() {
        val chosen = setOf(AudioCodec.EAC3)
        val decoded = OutputInUse(audio = "wasapi", audioPassedThrough = false)
        assertTrue(PassthroughPolicy.refused(chosen, 1.0, "eac3", decoded))
        assertTrue(!PassthroughPolicy.refused(chosen, 1.0, "aac", decoded), "AAC was never to be passed through")
        assertTrue(!PassthroughPolicy.refused(chosen, 1.0, "eac3", OutputInUse(audio = "wasapi", audioPassedThrough = true)))
        assertTrue(!PassthroughPolicy.refused(chosen, 1.0, "eac3", null), "no word from the engine yet")
        assertTrue(!PassthroughPolicy.refused(chosen, 1.5, "eac3", decoded), "decoded at this speed on purpose")
        assertEquals(AudioCodec.DTS_HD_MA, PassthroughPolicy.codecOf("dts-hd"))
        assertNull(PassthroughPolicy.codecOf(null))
    }
}
