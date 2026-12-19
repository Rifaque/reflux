package dev.reflux.library

// How the library reads (PERS-01): a few choices, not a theme editor. Per profile; the default is how Reflux looks without a choice.

enum class PosterSize(val key: String, val scale: Float) {
    SMALL("small", 0.84f),
    MEDIUM("medium", 1f),
    LARGE("large", 1.2f),
}

enum class CardShape(val key: String) { POSTER("poster"), WIDE("wide") }

enum class CaptionStyle(val key: String) {
    /** The title and, under it, the year: how Reflux looks without a choice. */
    TITLE_AND_YEAR("title-year"),
    TITLE("title"),

    /** On a device with a pointer a caption shows when it is pointed at; where there is none the name is still announced and the card shows its title. */
    NONE_ON_HOVER("hover"),
}

/** The page Reflux opens on. */
enum class OpeningPage(val key: String) { HOME("home"), MOVIES("movies"), SHOWS("shows"), DOWNLOADS("downloads") }

/** What the active profile chose. Every choice is held apart, and the default of each is what Reflux does today. */
data class LibraryPresentation(
    val size: PosterSize = PosterSize.MEDIUM,
    val shape: CardShape = CardShape.POSTER,
    val captions: CaptionStyle = CaptionStyle.TITLE_AND_YEAR,
    val opensOn: OpeningPage = OpeningPage.HOME,
) {
    val isDefault: Boolean get() = this == LibraryPresentation()

    fun encode(): String = "v1;size=${size.key};shape=${shape.key};captions=${captions.key};opens=${opensOn.key}"

    companion object {
        const val KEY = "presentation"

        fun decode(text: String?): LibraryPresentation {
            if (text == null || !text.startsWith("v1")) return LibraryPresentation()
            val fields = text.split(';').mapNotNull { field -> field.takeIf { '=' in it }?.let { it.substringBefore('=') to it.substringAfter('=') } }.toMap()
            return LibraryPresentation(
                size = PosterSize.entries.firstOrNull { it.key == fields["size"] } ?: PosterSize.MEDIUM,
                shape = CardShape.entries.firstOrNull { it.key == fields["shape"] } ?: CardShape.POSTER,
                captions = CaptionStyle.entries.firstOrNull { it.key == fields["captions"] } ?: CaptionStyle.TITLE_AND_YEAR,
                opensOn = OpeningPage.entries.firstOrNull { it.key == fields["opens"] } ?: OpeningPage.HOME,
            )
        }
    }
}

/** The active profile's choices; the default where it never chose. */
fun Library.libraryPresentation(): LibraryPresentation = LibraryPresentation.decode(profileSetting(LibraryPresentation.KEY))

/** Keeps the active profile's choices; the default is forgotten, so that it follows the default of the day. */
fun Library.setLibraryPresentation(choice: LibraryPresentation) = setProfileSetting(LibraryPresentation.KEY, choice.encode().takeUnless { choice.isDefault })
