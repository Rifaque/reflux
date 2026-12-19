package dev.reflux.core.playback

/**
 * The language a viewer chose for a work's sound, kept as a language and never as a track's place: the next episode numbers its
 * tracks differently (PLAY-11). The same shape as [SubtitlePreference]; stored per profile and per work as text.
 */
data class AudioPreference(val language: String) {
    fun encode(): String = "v1;lang=$language"

    companion object {
        /** The preference [text] says, or null when it is not one (a damaged value is forgotten, not guessed at). */
        fun decode(text: String?): AudioPreference? {
            if (text.isNullOrBlank()) return null
            val parts = text.split(';')
            if (parts.firstOrNull() != "v1") return null
            val language = parts.drop(1).firstNotNullOfOrNull { it.removePrefix("lang=").takeIf { value -> it.startsWith("lang=") && value.length in 2..3 && value.all(Char::isLetter) } }
            return language?.let { AudioPreference(it.lowercase()) }
        }

        /** The key of a work's preference among a profile's settings: for an episode the show's. */
        fun key(workId: String): String = "audio.work:$workId"
    }
}

/**
 * Carries a viewer's kept audio language into a plan (PLAY-11): where the file plays as it is and has a track in the language,
 * the plan's track becomes that one. A track the viewer chose by hand in this very playback ([AudioDirective.Track.explicit]) and
 * a sound that cannot play at all ([AudioDirective.None]) stand; a file with no track in the language keeps what was planned.
 */
fun AudioPreference.applyTo(audio: List<AudioStream>, directive: TrackDirective?): TrackDirective? {
    val chosen = directive?.audio
    if (chosen == AudioDirective.None || (chosen is AudioDirective.Track && chosen.explicit)) return directive
    val inLanguage = audio.withIndex().filter { TrackSelector.sameLanguage(it.value.language, language) }
    // As the engine's own choice would: the file's default among them, else the one with the most channels.
    val best = inLanguage.firstOrNull { it.value.default } ?: inLanguage.maxByOrNull { it.value.channels ?: 0 } ?: return directive
    return TrackDirective(AudioDirective.Track(best.index), directive?.subtitle ?: SubtitleDirective.EngineChoice)
}
