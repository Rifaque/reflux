package dev.reflux.core.playback

/**
 * What a profile chose about languages (PROF-04): the audio languages in order, the subtitle languages in order, when
 * subtitles show, and whether captions for the hard of hearing are preferred. A profile that chose nothing is
 * [DEFAULT], which leaves the device's own languages and the automatic rule in place, as before profiles had any.
 */
data class ProfilePlayback(
    /** Audio languages, most preferred first, as ISO 639 codes; empty keeps the device's. */
    val audio: List<String> = emptyList(),
    /** Subtitle languages, most preferred first; empty follows the audio languages. */
    val subtitles: List<String> = emptyList(),
    val mode: SubtitleMode = SubtitleMode.AUTO,
    val captions: Boolean = false,
) {
    val isDefault: Boolean get() = this == DEFAULT

    /** The preferences a playback uses: the profile's choices over [device]'s languages. */
    fun over(device: List<String>): TrackPreferences =
        if (isDefault) TrackPreferences(device)
        else TrackPreferences(audio.ifEmpty { device }, mode, subtitles.takeIf { it.isNotEmpty() }, captions)

    fun encode(): String = listOf(
        "v1",
        "audio=${audio.joinToString(",")}",
        "subs=${subtitles.joinToString(",")}",
        "mode=${mode.name.lowercase()}",
        "captions=${if (captions) 1 else 0}",
    ).joinToString(";")

    companion object {
        val DEFAULT = ProfilePlayback()

        /** The key among a profile's settings. */
        const val KEY = "playback.languages"

        /** The languages a viewer can put in order: the ones most households ask for. Others stay with the device's. */
        val LANGUAGES: List<Pair<String, String>> = listOf(
            "en" to "English", "de" to "German", "fr" to "French", "es" to "Spanish", "it" to "Italian", "pt" to "Portuguese",
            "nl" to "Dutch", "sv" to "Swedish", "pl" to "Polish", "tr" to "Turkish", "ru" to "Russian", "ar" to "Arabic",
            "hi" to "Hindi", "ja" to "Japanese", "ko" to "Korean", "zh" to "Chinese",
        )

        /** What [text] describes; the default for nothing and for anything that is not one, never a guess. */
        fun decode(text: String?): ProfilePlayback {
            if (text.isNullOrBlank()) return DEFAULT
            val parts = text.split(';')
            if (parts.firstOrNull() != "v1") return DEFAULT
            val values = parts.drop(1).mapNotNull { part -> part.split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1] } }.toMap()
            fun codes(key: String) = values[key].orEmpty().split(',').map { it.trim().lowercase() }.filter { it.length in 2..3 && it.all(Char::isLetter) }.distinct()
            return ProfilePlayback(
                audio = codes("audio"),
                subtitles = codes("subs"),
                mode = SubtitleMode.entries.firstOrNull { it.name.equals(values["mode"], ignoreCase = true) } ?: SubtitleMode.AUTO,
                captions = values["captions"] == "1",
            )
        }
    }
}
