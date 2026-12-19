package dev.reflux.core.playback

/** How subtitles are chosen when playback starts. [AUTO] is the default and should rarely need changing. */
enum class SubtitleMode {
    /** Subtitles when the audio is in a language the user does not prefer; forced subtitles otherwise. */
    AUTO,
    ALWAYS,
    FORCED_ONLY,
    OFF,
}

data class TrackPreferences(
    /** Preferred languages in order, as ISO 639 codes (typically from the device locale). */
    val languages: List<String>,
    val subtitleMode: SubtitleMode = SubtitleMode.AUTO,
    /** Subtitle languages in order when they differ from the audio's ([languages]); null keeps [languages] for both (PROF-04). */
    val subtitleLanguages: List<String>? = null,
    /** Whether captions for the hard of hearing are preferred over plain subtitles where the file has both (PROF-04). */
    val preferCaptions: Boolean = false,
    /**
     * The languages the sound is chosen by when they differ from [languages] (PLAY-11): a viewer's own choice of a show's
     * language, which is not a statement of which languages they understand, so it never changes when subtitles show.
     */
    val audioLanguages: List<String>? = null,
) {
    /** The same, with a language the viewer chose for the sound taking first place for it. */
    fun withAudio(preference: AudioPreference?): TrackPreferences =
        if (preference == null) this else copy(audioLanguages = listOf(preference.language) + languages)
}

/**
 * Deterministic default track selection, identical across playback engines.
 *
 * Audio: the first preferred language, else the track the file marks as default, else the first track.
 * Subtitles follow [SubtitleMode]; full subtitles prefer non-SDH tracks.
 */
object TrackSelector {
    fun selectAudio(tracks: List<PlayerTrack>, preferences: TrackPreferences): PlayerTrack? {
        val audio = tracks.filter { it.type == TrackType.AUDIO }
        if (audio.isEmpty()) return null
        for (language in preferences.audioLanguages ?: preferences.languages) {
            val matches = audio.filter { sameLanguage(it.language, language) }
            if (matches.isNotEmpty()) return matches.firstOrNull { it.default } ?: matches.maxBy { it.channels ?: 0 }
        }
        return audio.firstOrNull { it.default } ?: audio.first()
    }

    fun selectSubtitle(tracks: List<PlayerTrack>, audio: PlayerTrack?, preferences: TrackPreferences): PlayerTrack? {
        val subtitles = tracks.filter { it.type == TrackType.SUBTITLE }
        if (subtitles.isEmpty()) return null
        val preferred = preferences.subtitleLanguages ?: preferences.languages
        return when (preferences.subtitleMode) {
            SubtitleMode.OFF -> null
            SubtitleMode.ALWAYS -> fullSubtitle(subtitles, preferred, preferences.preferCaptions)
            SubtitleMode.FORCED_ONLY -> forcedSubtitle(subtitles, audio?.language ?: preferred.firstOrNull())
            SubtitleMode.AUTO -> {
                val audioLanguage = audio?.language
                val understood = audioLanguage == null || preferences.languages.any { sameLanguage(audioLanguage, it) }
                when {
                    !understood -> fullSubtitle(subtitles, preferred, preferences.preferCaptions) ?: forcedSubtitle(subtitles, preferred.firstOrNull())
                    audioLanguage != null -> forcedSubtitle(subtitles, audioLanguage)
                    // Unknown audio language: only what the file itself asks for.
                    else -> forcedSubtitle(subtitles, preferred.firstOrNull()) ?: subtitles.firstOrNull { it.default && it.forced }
                }
            }
        }
    }

    private fun fullSubtitle(subtitles: List<PlayerTrack>, languages: List<String>, captions: Boolean = false): PlayerTrack? {
        for (language in languages) {
            val matches = subtitles.filter { sameLanguage(it.language, language) && !it.forced }
            if (matches.isNotEmpty()) {
                return matches.sortedWith(compareBy({ it.hearingImpaired != captions }, { !it.default }, { it.external })).first()
            }
        }
        return null
    }

    private fun forcedSubtitle(subtitles: List<PlayerTrack>, language: String?): PlayerTrack? =
        subtitles.filter { it.forced && (language == null || it.language == null || sameLanguage(it.language, language)) }
            .sortedWith(compareBy({ it.language == null }, { !it.default }))
            .firstOrNull()

    /** Compares ISO 639-1 and 639-2 codes (`en`, `eng`, `en-US`). */
    fun sameLanguage(a: String?, b: String?): Boolean {
        if (a == null || b == null) return false
        return normalize(a) == normalize(b)
    }

    private fun normalize(code: String): String {
        val base = code.lowercase().substringBefore('-').substringBefore('_')
        return iso6392To1[base] ?: base
    }

    private val iso6392To1 = mapOf(
        "eng" to "en", "fre" to "fr", "fra" to "fr", "ger" to "de", "deu" to "de", "spa" to "es", "ita" to "it",
        "por" to "pt", "dut" to "nl", "nld" to "nl", "jpn" to "ja", "kor" to "ko", "chi" to "zh", "zho" to "zh",
        "rus" to "ru", "ara" to "ar", "hin" to "hi", "swe" to "sv", "nor" to "no", "nob" to "no", "dan" to "da",
        "fin" to "fi", "pol" to "pl", "tur" to "tr", "gre" to "el", "ell" to "el", "heb" to "he", "cze" to "cs",
        "ces" to "cs", "hun" to "hu", "ind" to "id", "tha" to "th", "vie" to "vi", "ukr" to "uk", "rum" to "ro",
        "ron" to "ro", "may" to "ms", "msa" to "ms", "per" to "fa", "fas" to "fa", "ben" to "bn", "tam" to "ta",
        "tel" to "te", "cat" to "ca", "hrv" to "hr", "srp" to "sr", "slo" to "sk", "slk" to "sk", "slv" to "sl",
        "bul" to "bg", "lit" to "lt", "lav" to "lv", "est" to "et", "ice" to "is", "isl" to "is",
    )
}
