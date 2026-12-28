package dev.reflux.design

/**
 * How large the player's controls are, by the room a desktop window gives them. Same design, responsive density: the
 * arrangement never changes, only the size of what is arranged, so a compact window keeps today's sizes and a theater-sized
 * or fullscreen one gets controls, clocks and a timeline that read from the seat.
 *
 * Handhelds and televisions are [BASELINE] whatever their size: their controls are sized by thumbs and distance, and they do
 * not grow with the screen (docs/product/DESIGN.md, "The player").
 */
enum class PlayerChromeTier { BASELINE, COMPACT, STANDARD, LARGE }

/** One tier's sizes. Dp unless named otherwise. */
data class PlayerChromeSpec(
    val tier: PlayerChromeTier,
    val buttonDp: Float,
    /** What is drawn in a button, whatever its target grows to for a finger. */
    val glyphDp: Float,
    val playButtonDp: Float,
    val playGlyphDp: Float,
    val buttonGapDp: Float,
    val clockSp: Float,
    val titleSp: Float,
    val subtitleSp: Float,
    val trackDp: Float,
    val trackActiveDp: Float,
    /** The thumb's diameter at rest, 0 for none, and while hovered, dragged or focused. */
    val thumbDp: Float,
    val thumbActiveDp: Float,
    /** A pointer's height for the timeline: what is drawn stays a thin line through its middle. */
    val timelineHitDp: Float,
    val clockGapDp: Float,
    /** From the window's sides (from a phone's cutout); null for the page's own margin, which on a television is its safe area. */
    val sideMarginDp: Float?,
    val bottomPaddingDp: Float,
    val topPaddingDp: Float,
    val cornerLiftDp: Float,
    val inactiveTrackAlpha: Float,
    /** Whether the track sits on a soft dark edge, so a thin line stays visible over a bright scene. */
    val trackHalo: Boolean,
)

object PlayerChrome {
    const val STANDARD_MIN_WIDTH_DP = 1200f
    const val STANDARD_MIN_HEIGHT_DP = 700f
    const val LARGE_MIN_WIDTH_DP = 1680f
    const val LARGE_MIN_HEIGHT_DP = 945f

    /**
     * The tier for a player [widthDp] x [heightDp] in a window ([windowed]) with a pointer's bar ([barTransport]). By size
     * and not by "is it fullscreen", so a maximized window and a fullscreen one agree and the answer is deterministic.
     */
    fun tier(widthDp: Float, heightDp: Float, windowed: Boolean, barTransport: Boolean): PlayerChromeTier = when {
        !windowed || !barTransport -> PlayerChromeTier.BASELINE
        widthDp >= LARGE_MIN_WIDTH_DP && heightDp >= LARGE_MIN_HEIGHT_DP -> PlayerChromeTier.LARGE
        widthDp >= STANDARD_MIN_WIDTH_DP && heightDp >= STANDARD_MIN_HEIGHT_DP -> PlayerChromeTier.STANDARD
        else -> PlayerChromeTier.COMPACT
    }

    private val BASELINE = PlayerChromeSpec(
        PlayerChromeTier.BASELINE, buttonDp = 40f, glyphDp = 20f, playButtonDp = 44f, playGlyphDp = 22f, buttonGapDp = 2f, clockSp = 13f, titleSp = 30f,
        subtitleSp = 14f, trackDp = 4f, trackActiveDp = 6f, thumbDp = 0f, thumbActiveDp = 14f, timelineHitDp = 28f, clockGapDp = 12f,
        sideMarginDp = null, bottomPaddingDp = 20f, topPaddingDp = 18f, cornerLiftDp = 80f,
        inactiveTrackAlpha = 0.26f, trackHalo = false,
    )

    /** In the hand: the targets are a finger's and end where the screen does, so nothing is left beneath them. */
    private val HANDHELD = BASELINE.copy(sideMarginDp = 12f, bottomPaddingDp = 0f, topPaddingDp = 4f)

    /** A small desktop window, with the timeline easier to see than a handheld's (a thumb at rest, a stronger track, a soft edge). */
    private val COMPACT = BASELINE.copy(
        tier = PlayerChromeTier.COMPACT, buttonDp = 36f, glyphDp = 18f, playButtonDp = 38f, playGlyphDp = 20f, thumbDp = 10f, timelineHitDp = 24f,
        sideMarginDp = 12f, bottomPaddingDp = 4f, topPaddingDp = 8f, inactiveTrackAlpha = 0.40f, trackHalo = true,
    )

    private val STANDARD = COMPACT.copy(
        tier = PlayerChromeTier.STANDARD, buttonDp = 38f, glyphDp = 20f, playButtonDp = 42f, playGlyphDp = 23f, clockSp = 13.5f,
        thumbDp = 12f, thumbActiveDp = 16f, timelineHitDp = 26f, sideMarginDp = 16f, bottomPaddingDp = 6f, topPaddingDp = 10f, cornerLiftDp = 88f,
    )

    private val LARGE = STANDARD.copy(
        tier = PlayerChromeTier.LARGE, buttonDp = 44f, glyphDp = 23f, playButtonDp = 48f, playGlyphDp = 27f, buttonGapDp = 4f, clockSp = 14.5f, titleSp = 34f,
        subtitleSp = 15f, trackDp = 5f, trackActiveDp = 7f, thumbDp = 14f, thumbActiveDp = 18f, timelineHitDp = 30f, clockGapDp = 14f,
        sideMarginDp = 24f, bottomPaddingDp = 10f, topPaddingDp = 14f, cornerLiftDp = 104f,
    )

    /** @param handheld a phone or a tablet, whose controls end at the screen's edge; a television's keep to its safe area. */
    fun spec(tier: PlayerChromeTier, handheld: Boolean = false): PlayerChromeSpec = when (tier) {
        PlayerChromeTier.BASELINE -> if (handheld) HANDHELD else BASELINE
        PlayerChromeTier.COMPACT -> COMPACT
        PlayerChromeTier.STANDARD -> STANDARD
        PlayerChromeTier.LARGE -> LARGE
    }
}
