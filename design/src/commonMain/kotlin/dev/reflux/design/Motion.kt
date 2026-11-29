package dev.reflux.design

/** A cubic Bézier easing curve (CSS / Compose convention). */
data class Easing(val x1: Float, val y1: Float, val x2: Float, val y2: Float)

data class MotionSpec(val durationMs: Int, val easing: Easing)

/**
 * The motion vocabulary (docs/product/DESIGN.md, "Motion"). Motion says what changed and where it went; durations are
 * short enough never to slow navigation, and nothing moves on its own. With the system's reduce-motion setting,
 * every one of these takes no time, and the end state is drawn as it would have been.
 */
object Motion {
    val standard = Easing(0.2f, 0f, 0f, 1f)
    val emphasized = Easing(0.05f, 0.7f, 0.1f, 1f)
    val exit = Easing(0.3f, 0f, 1f, 1f)

    /** Focus moving, a hover lighting a control. */
    val focusChange = MotionSpec(140, standard)
    val controlsShow = MotionSpec(180, standard)
    val controlsHide = MotionSpec(240, exit)

    /** A page arriving in place of another. */
    val navigation = MotionSpec(320, emphasized)

    /** The page it replaces, gone before it is in the way. */
    val pageLeave = MotionSpec(120, exit)

    /** Between places that have nothing to do with each other: one is gone before the other is there. */
    val fadeThrough = MotionSpec(210, standard)
    const val FADE_THROUGH_GAP_MS = 60

    /** The end of a way in (a first sign-in, a first folder): Home, presented. */
    val arrival = MotionSpec(420, emphasized)
    val posterToDetails = MotionSpec(420, emphasized)

    /** The signature input-modality morph: layout density, focus visuals, and prompts change together. */
    val inputMorph = MotionSpec(360, emphasized)

    /** A rail widening to show its names, and narrowing again. */
    val railExpand = MotionSpec(220, standard)

    /** Material changing strength or tone (the navigation frosting as the page moves under it). */
    val materialChange = MotionSpec(200, standard)

    /** Artwork arriving over its placeholder, or one hero giving way to another. */
    val artworkReveal = MotionSpec(240, standard)

    /** A sheet or a panel arriving, and leaving. */
    val sheetEnter = MotionSpec(260, emphasized)
    val sheetExit = MotionSpec(200, exit)

    /** What is playing moving between the whole window and its dock. */
    val playerDock = MotionSpec(280, emphasized)

    /** Where the viewer is, travelling from one destination to another in the navigation. */
    val selectionTravel = MotionSpec(260, emphasized)

    /** Player controls hide after this much inactivity while playing. */
    const val CONTROLS_AUTO_HIDE_MS: Long = 3_500

    /** How motion is applied on [formFactor]. */
    fun profile(formFactor: FormFactor): MotionProfile = if (formFactor == FormFactor.TV) TELEVISION else DEFAULT

    private val DEFAULT = MotionProfile(pageEnter = navigation, pageDepth = 0.04f, sectionTravelDp = 28f, railExpand = railExpand, sheetTravel = 1f / 8f)

    /**
     * Restrained at ten feet: a page comes in without travelling, faster, a hair nearer or further; a rail widens quickly; a sheet fades.
     * Every press of a remote is answered at once, and nothing slides across a large screen.
     */
    private val TELEVISION = MotionProfile(pageEnter = MotionSpec(240, standard), pageDepth = 0.015f, sectionTravelDp = 0f, railExpand = MotionSpec(180, standard), sheetTravel = 0f)
}

/**
 * Motion as a form factor uses it. [pageDepth] is how much nearer or further a page is as it comes or goes; [sectionTravelDp]
 * how far one moves along the navigation's own direction; [sheetTravel] how far a sheet moves, as a fraction of its height.
 * 0 is in place.
 */
data class MotionProfile(val pageEnter: MotionSpec, val pageDepth: Float, val sectionTravelDp: Float, val railExpand: MotionSpec, val sheetTravel: Float)

/**
 * What a page is to the one it replaces (F-008), which is what its motion says: further in, back out, on along the navigation
 * or back along it, somewhere else altogether, or Home at the end of a way in.
 */
enum class PageRelation {
    DEEPER, BACK, ONWARD, BACKWARD, ACROSS, ARRIVAL;

    companion object {
        /**
         * @param fromPlace where a destination is in the navigation's order; null for a page that is in none.
         * @param flow whether what is left was a way in (connecting a server, choosing a folder).
         */
        fun of(fromDepth: Int, toDepth: Int, fromPlace: Int?, toPlace: Int?, sameArea: Boolean, flow: Boolean = false): PageRelation = when {
            flow && toDepth < fromDepth -> ARRIVAL
            fromPlace != null && toPlace != null -> when {
                !sameArea -> ACROSS
                toPlace > fromPlace -> ONWARD
                else -> BACKWARD
            }
            toDepth > fromDepth -> DEEPER
            toDepth < fromDepth -> BACK
            else -> ACROSS
        }
    }
}
