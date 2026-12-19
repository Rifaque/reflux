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
