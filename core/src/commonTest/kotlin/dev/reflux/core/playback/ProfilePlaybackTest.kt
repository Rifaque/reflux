package dev.reflux.core.playback

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** PROF-04: a profile's own languages decide the tracks, the same selector for every engine; a profile that chose nothing is as before. */
class ProfilePlaybackTest {
    private val tracks = listOf(
        PlayerTrack("a-jp", TrackType.AUDIO, language = "jpn", default = true),
        PlayerTrack("a-en", TrackType.AUDIO, language = "eng"),
        PlayerTrack("a-de", TrackType.AUDIO, language = "ger"),
        PlayerTrack("s-en", TrackType.SUBTITLE, language = "eng"),
        PlayerTrack("s-en-sdh", TrackType.SUBTITLE, language = "eng", hearingImpaired = true),
        PlayerTrack("s-de", TrackType.SUBTITLE, language = "ger"),
    )

    private fun start(preferences: TrackPreferences): Pair<String?, String?> {
        val audio = TrackSelector.selectAudio(tracks, preferences)
        return audio?.id to TrackSelector.selectSubtitle(tracks, audio, preferences)?.id
    }

    @Test
    fun twoProfilesWithDifferentLanguagesStartTheSameFileWithDifferentTracks() {
        val device = listOf("en")
        val alex = ProfilePlayback(audio = listOf("en")).over(device)
        val sam = ProfilePlayback(audio = listOf("de"), subtitles = listOf("en"), mode = SubtitleMode.ALWAYS).over(device)
        assertEquals("a-en" to null, start(alex))
        assertEquals("a-de" to "s-en", start(sam))
    }

    @Test
    fun aProfileThatSetNothingBehavesAsBefore() {
        val device = listOf("en", "de")
        assertEquals(TrackPreferences(device), ProfilePlayback.DEFAULT.over(device))
        assertEquals(TrackPreferences(device), ProfilePlayback.decode(null).over(device))
        assertEquals(TrackPreferences(device), ProfilePlayback.decode("not a setting").over(device))
    }

    @Test
    fun captionsForTheHardOfHearingAreChosenWhereTheFileHasThem() {
        val preferences = ProfilePlayback(mode = SubtitleMode.ALWAYS, captions = true).over(listOf("en"))
        assertEquals("s-en-sdh", start(preferences).second)
        assertEquals("s-en", start(ProfilePlayback(mode = SubtitleMode.ALWAYS).over(listOf("en"))).second)
    }

    @Test
    fun neverShowsNoSubtitlesEvenForForeignSound() {
        assertNull(start(ProfilePlayback(audio = listOf("de"), mode = SubtitleMode.OFF).over(listOf("fr"))).second)
        assertTrue(start(ProfilePlayback(audio = listOf("de")).over(listOf("fr"))).first == "a-de")
    }

    @Test
    fun whatIsKeptReadsBackAndDamageIsTheDefault() {
        val chosen = ProfilePlayback(listOf("de", "en"), listOf("fr"), SubtitleMode.FORCED_ONLY, captions = true)
        assertEquals(chosen, ProfilePlayback.decode(chosen.encode()))
        assertEquals(ProfilePlayback.DEFAULT, ProfilePlayback.decode("v9;audio=en"))
        assertEquals(listOf("en"), ProfilePlayback.decode("v1;audio=en,,x1,EN").audio)
    }
}
