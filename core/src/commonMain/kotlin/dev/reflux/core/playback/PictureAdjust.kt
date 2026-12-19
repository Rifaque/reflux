package dev.reflux.core.playback

import kotlin.math.abs

/** How the picture is fitted to the window (PLAY-09). */
enum class PictureAspect(val label: String, val ratio: String?) {
    /** The file's own shape, letterboxed. */
    ORIGINAL("Original", null),
    WIDE("16:9", "16:9"),
    CLASSIC("4:3", "4:3"),
    CINEMA("21:9", "21:9"),

    /** The file's own shape, grown until it fills the window and cropped where it overflows. */
    FILL("Fill the window", null),
}

/**
 * The few controls that rescue a bad file or screen (PLAY-09): aspect and zoom everywhere, deinterlacing and the four colour
 * controls on the desktop. Every value is a step from a short list, so nothing can be set that ruins the picture, and every
 * control at its first value is the picture as the engine would draw it without any of this: [DEFAULT] asks the engine for
 * nothing it does not already do.
 *
 * A session's choice, not a profile's: it is about this file and this screen. Colour stays across the titles of a session,
 * where the screen is the cause; aspect, zoom and deinterlacing belong to the file and are put back with the next title.
 */
data class PictureAdjust(
    val aspect: PictureAspect = PictureAspect.ORIGINAL,
    /** Percent bigger than fitted, cropping what overflows: one of [ZOOMS]. */
    val zoom: Int = 0,
    val brightness: Int = 0,
    val contrast: Int = 0,
    val saturation: Int = 0,
    val gamma: Int = 0,
    val deinterlace: Boolean = false,
) {
    val isDefault: Boolean get() = this == DEFAULT

    /** Whether any of the four colour controls is away from zero. */
    val colourChanged: Boolean get() = brightness != 0 || contrast != 0 || saturation != 0 || gamma != 0

    /** The same with the colour controls at zero: what an HDR picture is given, which colour controls do not mix with. */
    fun withoutColour(): PictureAdjust = copy(brightness = 0, contrast = 0, saturation = 0, gamma = 0)

    /** The same, kept inside the steps. */
    fun normalized(): PictureAdjust = copy(
        zoom = ZOOMS.minBy { abs(it - zoom) },
        brightness = nearest(brightness), contrast = nearest(contrast), saturation = nearest(saturation), gamma = nearest(gamma),
    )

    companion object {
        val DEFAULT = PictureAdjust()
        val ZOOMS = listOf(0, 10, 20, 30, 40, 50)

        /** The steps of a colour control: its middle is the picture as it is. */
        val COLOUR_STEPS = (-50..50 step 10).toList()

        private fun nearest(value: Int) = COLOUR_STEPS.minBy { abs(it - value) }
    }
}

/** What an engine can do of [PictureAdjust], so what it cannot is not offered. */
data class PictureAbilities(
    val aspectAndZoom: Boolean = false,
    val deinterlace: Boolean = false,
    val colour: Boolean = false,
) {
    companion object {
        val NONE = PictureAbilities()
    }
}

/**
 * Where an engine that is given a window and draws into a box of its own shape (Media3's surface) puts the picture for a
 * [PictureAdjust]: the box's shape, and how much bigger than the box it is drawn, the window clipping what overflows.
 */
object PictureLayout {
    /** The shape (width over height) of the box: the viewer's aspect when they chose one, else the file's. */
    fun aspect(fileAspect: Float, adjust: PictureAdjust): Float =
        adjust.aspect.ratio?.split(':')?.let { (w, h) -> w.toFloat() / h.toFloat() } ?: fileAspect

    /**
     * The factor to draw the box at: 1 for the box as it fits. Fill grows it until it covers [containerAspect]'s window; zoom
     * grows it further by its percent.
     */
    fun scale(boxAspect: Float, containerAspect: Float, adjust: PictureAdjust): Float {
        val cover = if (adjust.aspect == PictureAspect.FILL && boxAspect > 0f && containerAspect > 0f) maxOf(containerAspect / boxAspect, boxAspect / containerAspect) else 1f
        return cover * (1f + adjust.zoom / 100f)
    }
}
