package dev.reflux.ui.state

import dev.reflux.core.playback.PictureAbilities
import dev.reflux.core.playback.PictureAdjust
import dev.reflux.core.playback.PictureAspect
import dev.reflux.core.playback.PlayerTrack
import dev.reflux.core.playback.SubtitleDelay

/** The lines of Picture (PLAY-09), reached from Advanced. */
internal enum class PictureLine { NOTE, ASPECT, ZOOM, DEINTERLACE, BRIGHTNESS, CONTRAST, SATURATION, GAMMA, RESET }

/**
 * What the Picture list says and does for a [PictureAdjust] (PLAY-09): the lines an engine's [PictureAbilities] allow, their values
 * in words, and the next value of each. Colour controls are disabled with their reason for an HDR picture, which they do not mix
 * with. Plain functions, so the list can be read and stepped without a player.
 */
internal object PictureMenu {
    /** A passthrough format as a viewer knows it. */
    fun formatName(format: dev.reflux.core.playback.AudioCodec): String = when (format) {
        dev.reflux.core.playback.AudioCodec.AC3 -> "Dolby Digital"
        dev.reflux.core.playback.AudioCodec.EAC3 -> "Dolby Digital Plus"
        dev.reflux.core.playback.AudioCodec.DTS -> "DTS"
        dev.reflux.core.playback.AudioCodec.DTS_HD_MA -> "DTS-HD Master Audio"
        dev.reflux.core.playback.AudioCodec.TRUEHD -> "Dolby TrueHD"
        else -> format.name
    }

    const val HDR_REASON = "Off for HDR pictures: colour controls would change what the HDR picture means."
    const val RESET_LABEL = "Reset the picture"

    fun lines(adjust: PictureAdjust, abilities: PictureAbilities, hdr: Boolean): List<Pair<PictureLine, MenuOption>> = buildList {
        if (abilities.aspectAndZoom) {
            add(PictureLine.ASPECT to MenuOption("Aspect", adjust.aspect.label, adjusts = true))
            add(PictureLine.ZOOM to MenuOption("Zoom", if (adjust.zoom == 0) "None" else "+${adjust.zoom}%", adjusts = true))
        }
        if (abilities.deinterlace) add(PictureLine.DEINTERLACE to MenuOption("Deinterlace", if (adjust.deinterlace) "On" else "Off", adjusts = true))
        if (abilities.colour) {
            if (hdr) add(PictureLine.NOTE to MenuOption(HDR_REASON, inert = true))
            fun colour(line: PictureLine, label: String, value: Int, more: String, less: String) =
                add(line to MenuOption(label, if (hdr) "Unavailable" else words(value, more, less), adjusts = true))
            colour(PictureLine.BRIGHTNESS, "Brightness", adjust.brightness, "Brighter", "Darker")
            colour(PictureLine.CONTRAST, "Contrast", adjust.contrast, "Higher", "Lower")
            colour(PictureLine.SATURATION, "Saturation", adjust.saturation, "More colour", "Less colour")
            colour(PictureLine.GAMMA, "Gamma", adjust.gamma, "Lighter midtones", "Darker midtones")
        }
        add(PictureLine.RESET to MenuOption(RESET_LABEL, if (adjust.isDefault) "In use" else null))
    }

    /** A value in words, for the line and for a screen reader: "Normal", "Brighter +20", "Darker −10". */
    fun words(value: Int, more: String, less: String): String = when {
        value == 0 -> "Normal"
        value > 0 -> "$more +$value"
        else -> "$less −${-value}"
    }

    /** [adjust] with [line] stepped [by] (+1 on, −1 back), wrapping round its values; reset puts everything back in one action. */
    fun step(adjust: PictureAdjust, line: PictureLine, by: Int, hdr: Boolean): PictureAdjust {
        fun <T> List<T>.step(current: T): T = this[((indexOf(current).coerceAtLeast(0) + by) % size + size) % size]
        fun colour(value: Int) = if (hdr) value else PictureAdjust.COLOUR_STEPS.step(value)
        return when (line) {
            PictureLine.NOTE -> adjust
            PictureLine.ASPECT -> adjust.copy(aspect = PictureAspect.entries.step(adjust.aspect))
            PictureLine.ZOOM -> adjust.copy(zoom = PictureAdjust.ZOOMS.step(adjust.zoom))
            PictureLine.DEINTERLACE -> adjust.copy(deinterlace = !adjust.deinterlace)
            PictureLine.BRIGHTNESS -> adjust.copy(brightness = colour(adjust.brightness))
            PictureLine.CONTRAST -> adjust.copy(contrast = colour(adjust.contrast))
            PictureLine.SATURATION -> adjust.copy(saturation = colour(adjust.saturation))
            PictureLine.GAMMA -> adjust.copy(gamma = colour(adjust.gamma))
            PictureLine.RESET -> PictureAdjust.DEFAULT
        }
    }

    /** What the Advanced line says of the picture now: its changes, or nothing while it is as the file is. */
    fun summary(adjust: PictureAdjust): String? = if (adjust.isDefault) null else listOfNotNull(
        adjust.aspect.label.takeIf { adjust.aspect != PictureAspect.ORIGINAL },
        "zoom +${adjust.zoom}%".takeIf { adjust.zoom != 0 },
        "deinterlaced".takeIf { adjust.deinterlace },
        "colour changed".takeIf { adjust.colourChanged },
    ).joinToString(", ")

    /** The name of a picture track in a list: its title, else its codec, else its place. */
    fun videoTrackName(track: PlayerTrack, index: Int): String =
        listOfNotNull(track.title?.takeIf { it.isNotBlank() }, track.codec?.uppercase().takeIf { track.title.isNullOrBlank() }).firstOrNull() ?: "Picture ${index + 1}"
}

/** The lines of Subtitle timing (SUB-03), reached from Advanced: the delay, and its reset. */
internal object SubtitleTimingMenu {
    const val DELAY_LABEL = "Delay"
    const val RESET_LABEL = "Reset the delay"

    fun lines(tenths: Int): List<MenuOption> = listOf(
        MenuOption(DELAY_LABEL, SubtitleDelay.label(tenths), adjusts = true),
        MenuOption(RESET_LABEL, if (tenths == 0) "In use" else null),
    )
}
