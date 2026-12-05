package dev.reflux.core.playback

/**
 * How a profile likes subtitles to look (RC 1 Part 2, J; docs/product/PLAYBACK.md, "Subtitle appearance"): kept per profile, as
 * the subtitle track choice is, and applied by each engine with what it can do. Every value is a step from a short list, so
 * nothing can be set that leaves subtitles unreadable or off the picture.
 *
 * What applies depends on the kind of subtitle ([SubtitleKind]): plain text takes all of it; a styled (ASS/SSA) track keeps its
 * own look unless [restyleStyled] is on (its size and place still change); a picture subtitle (PGS, VobSub) is an image, which
 * is never recoloured (how far an engine moves or scales one is the engine's: Android does both).
 */
data class SubtitleStyle(
    /** Text size, in percent of the engine's own: one of [SIZES]. */
    val size: Int = 100,
    /** How far above its usual place the bottom line sits, in percent of the picture's height: one of [POSITIONS]. */
    val position: Int = 0,
    val text: SubtitleColor = SubtitleColor.WHITE,
    /** A box behind the lines, or none. */
    val background: SubtitleColor? = null,
    /** How opaque that box is, in percent: one of [OPACITIES]. */
    val backgroundOpacity: Int = 60,
    val outline: SubtitleOutline = SubtitleOutline.NORMAL,
    val shadow: Boolean = true,
    /** Whether a styled (ASS/SSA) track's own colours and fonts are replaced by these; off keeps what its author made. */
    val restyleStyled: Boolean = false,
) {
    /** The same, kept inside the steps (a value from an older or damaged setting is brought to the nearest one). */
    fun normalized(): SubtitleStyle = copy(
        size = SIZES.minBy { kotlin.math.abs(it - size) },
        position = POSITIONS.minBy { kotlin.math.abs(it - position) },
        backgroundOpacity = OPACITIES.minBy { kotlin.math.abs(it - backgroundOpacity) },
    )

    val isDefault: Boolean get() = this == DEFAULT

    fun encode(): String = listOf(
        "v1",
        "size=$size",
        "pos=$position",
        "text=${text.name.lowercase()}",
        "back=${background?.name?.lowercase() ?: "none"}",
        "opacity=$backgroundOpacity",
        "outline=${outline.name.lowercase()}",
        "shadow=${if (shadow) 1 else 0}",
        "styled=${if (restyleStyled) 1 else 0}",
    ).joinToString(";")

    companion object {
        val DEFAULT = SubtitleStyle()
        val SIZES = listOf(60, 70, 80, 90, 100, 115, 130, 150, 175, 200)
        val POSITIONS = listOf(0, 2, 4, 6, 8, 10, 15, 20, 25, 30)
        val OPACITIES = listOf(25, 40, 60, 80, 100)

        /** The key among a profile's settings. */
        const val KEY = "subtitles.style"

        /** The style [text] describes; the default for nothing, and for anything that is not one (never a guess). */
        fun decode(text: String?): SubtitleStyle {
            if (text.isNullOrBlank()) return DEFAULT
            val parts = text.split(';')
            if (parts.first() != "v1") return DEFAULT
            val fields = parts.drop(1).mapNotNull { part -> part.split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1] } }.toMap()
            fun color(name: String?) = SubtitleColor.entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
            return SubtitleStyle(
                size = fields["size"]?.toIntOrNull() ?: DEFAULT.size,
                position = fields["pos"]?.toIntOrNull() ?: DEFAULT.position,
                text = color(fields["text"]) ?: DEFAULT.text,
                background = if (fields["back"] == "none") null else color(fields["back"]) ?: DEFAULT.background,
                backgroundOpacity = fields["opacity"]?.toIntOrNull() ?: DEFAULT.backgroundOpacity,
                outline = SubtitleOutline.entries.firstOrNull { it.name.equals(fields["outline"], ignoreCase = true) } ?: DEFAULT.outline,
                shadow = fields["shadow"]?.let { it == "1" } ?: DEFAULT.shadow,
                restyleStyled = fields["styled"] == "1",
            ).normalized()
        }

        /**
         * Where the bottom line sits, as a share of the picture's height above its usual place (0–1): the viewer's [style]
         * position, or higher while the player's bar covers the bottom [clearance] of the window. One rule for every engine:
         * the two are never added, so showing the controls moves subtitles only when the bar would cover them, and only as far
         * as its top (J3).
         */
        fun lift(style: SubtitleStyle, clearance: Float): Float = maxOf(style.position / 100f, clearance.coerceIn(0f, MAX_CLEARANCE))

        /** The highest a bar may push subtitles: they never leave the lower half of the picture. */
        const val MAX_CLEARANCE = 0.35f
    }
}

/** The colours a viewer chooses among: a short list that reads on any picture. ARGB, opaque. */
enum class SubtitleColor(val argb: Long, val label: String) {
    WHITE(0xFFFFFFFF, "White"),
    YELLOW(0xFFFFE14D, "Yellow"),
    CYAN(0xFF5CE1E6, "Cyan"),
    GREEN(0xFF7CE38B, "Green"),
    BLACK(0xFF000000, "Black"),
    GREY(0xFF3A3A3A, "Grey"),
    ;

    /** `#RRGGBB` with an [opacity] (0–100), as `#AARRGGBB`: mpv's colour syntax. */
    fun mpv(opacity: Int = 100): String {
        val alpha = (opacity.coerceIn(0, 100) * 255 / 100).toLong()
        return "#" + ((alpha shl 24) or (argb and 0xFFFFFF)).toString(16).uppercase().padStart(8, '0')
    }
}

/** The outline around each letter. */
enum class SubtitleOutline(val label: String, val sizePx: Float) {
    NONE("None", 0f),
    THIN("Thin", 1.5f),
    NORMAL("Normal", 3f),
    THICK("Thick", 4.5f),
}

/** What kind of subtitle a track is, which decides what of a [SubtitleStyle] applies to it. */
enum class SubtitleKind {
    /** Plain text (SRT, WebVTT, text in a container): everything applies. */
    TEXT,

    /** Text with its author's own styles (ASS/SSA): size and place apply; colours and outline only with [SubtitleStyle.restyleStyled]. */
    STYLED,

    /** Pictures of text (PGS, VobSub, DVB): colours, outline, shadow and background cannot apply. */
    IMAGE,
    ;

    /** Whether the style's colours, outline, shadow and background can change this kind. */
    fun recolourable(style: SubtitleStyle): Boolean = this == TEXT || (this == STYLED && style.restyleStyled)

    companion object {
        private val IMAGE_CODECS = setOf("hdmv_pgs_subtitle", "pgssub", "pgs", "dvd_subtitle", "dvdsub", "vobsub", "dvb_subtitle", "dvbsub", "xsub")
        private val STYLED_CODECS = setOf("ass", "ssa")

        /** The kind an engine's [codec] name is; text when it names nothing known. */
        fun of(codec: String?): SubtitleKind = when (codec?.lowercase()?.substringAfterLast('/')?.removePrefix("s_")?.removePrefix("text/x-")) {
            in IMAGE_CODECS -> IMAGE
            in STYLED_CODECS -> STYLED
            else -> TEXT
        }
    }
}
