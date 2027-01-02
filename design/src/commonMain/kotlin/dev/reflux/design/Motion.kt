package dev.reflux.design

/** A cubic Bézier easing curve (CSS / Compose convention). */
data class Easing(val x1: Float, val y1: Float, val x2: Float, val y2: Float)

data class MotionSpec(val durationMs: Int, val easing: Easing, val delayMs: Int = 0)

/** A spring: how soon it rests ([damping], 1 without going past) and how hard it pulls. It takes over from where a movement is, at its speed. */
data class MotionSpring(val damping: Float, val stiffness: Float)

/** A movement from side to side that ends where it began: what was entered is wrong. */
data class Shake(val durationMs: Int, val swings: Int, val reachDp: Float) {
    /** Even in time: the swings die away by themselves ([at]). */
    val spec: MotionSpec get() = MotionSpec(durationMs, Easing(0f, 0f, 1f, 1f))

    /** How far aside it is, in dp, [progress] (0 to 1) of the way through. */
    fun at(progress: Float): Float = reachDp * (1f - progress) * kotlin.math.sin(progress * swings * 2 * kotlin.math.PI).toFloat()
}

/**
 * The motion vocabulary (docs/product/DESIGN.md, "Motion"). Motion says what changed and where it went; durations are
 * short enough never to slow navigation, and nothing moves on its own. With the system's reduce-motion setting,
 * every one of these takes no time, and the end state is drawn as it would have been.
 */
object Motion {
    val standard = Easing(0.2f, 0f, 0f, 1f)
    val emphasized = Easing(0.05f, 0.7f, 0.1f, 1f)
    val exit = Easing(0.3f, 0f, 1f, 1f)
    val even = Easing(0f, 0f, 1f, 1f)

    /** The smallest a thing is as it appears (D-40): nothing comes from nothing. */
    const val APPEAR = 0.97f

    /** How large a button is drawn while it is held down (D-40). What layout and focus see of it never changes. */
    const val PRESS = 0.97f
    val press = MotionSpec(90, standard)

    /** Home at the end of a way in settles from this much nearer (D-40). */
    const val ARRIVAL_FROM = 1.04f

    /** Something that arrives where a person sent it: a switch's thumb, a key on its way to its place. */
    val settle = MotionSpring(damping = 0.9f, stiffness = 500f)

    /** Something under a finger or a pointer, let go: back where it belongs. */
    val follow = MotionSpring(damping = 1f, stiffness = 380f)

    /** The one thing allowed to go a little past its place: a heart as it fills. */
    val lively = MotionSpring(damping = 0.55f, stiffness = 420f)

    /** How large a heart is as it fills, before it settles. */
    const val FILLED_FROM = 1.16f

    /** One icon giving way to another in its place. */
    val iconSwap = MotionSpec(160, standard)

    /** A value stepping up or down. */
    val valueStep = MotionSpec(160, standard)

    /** Text that was cleared, on its way out of a field that is already empty. */
    val dissolve = MotionSpec(180, exit)

    /** A part of a page opening under its heading, and closing. */
    val disclose = MotionSpec(220, standard)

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

    /** Placeholders waiting for their content: one soft band passing along all of them together, once per lap. */
    const val SHIMMER_LAP_MS = 1_600

    /** How much lighter the band is than the placeholder it passes over. */
    const val SHIMMER_STRENGTH = 0.06f

    /** A menu, a popup or a sheet grows from the control that opened it: this much of its size at the start, and how it comes and goes. */
    const val ORIGIN_FROM = 0.9f
    val originGrow = MotionSpec(200, emphasized)

    /** The search field unfolding from its icon: its width from the icon's to its own. */
    val searchUnfold = MotionSpec(280, emphasized)

    /** A choice or a completion confirmed: the circle closes in the first half, and the check draws itself in the second. */
    val confirm = MotionSpec(480, standard)
    const val CONFIRM_CIRCLE_SHARE = 0.5f

    /** What waits for something shows nothing under [LOADING_SHOW_AFTER_MS], and once shown stays [LOADING_KEEP_MS]. */
    const val LOADING_SHOW_AFTER_MS = 150L
    const val LOADING_KEEP_MS = 300L

    /** A sheet or a panel arriving, and leaving. */
    val sheetEnter = MotionSpec(260, emphasized)
    val sheetExit = MotionSpec(200, exit)

    /**
     * What is playing moving between the whole window and its dock. A whole picture going across the screen sets out and arrives gently:
     * on [emphasized] it leapt a quarter of the way in its first frame and crept the rest.
     */
    val playerDock = MotionSpec(300, Easing(0.3f, 0f, 0.1f, 1f))

    /** Where the viewer is, travelling from one destination to another in the navigation. */
    val selectionTravel = MotionSpec(260, emphasized)

    /** One suggestion's picture giving way to the next, and the mark of which one is on show. */
    val heroPicture = MotionSpec(600, standard)
    val heroMark = MotionSpec(200, standard)

    /** A swiped suggestion settling into its place, or going back when the swipe was not enough. */
    val heroSwipe = MotionSpec(260, standard)

    /** A hint joining the bar, leaving it, and the bar making room. */
    val hintEnter = MotionSpec(160, standard, delayMs = 80)
    val hintLeave = MotionSpec(110, standard)
    val hintRoom = MotionSpec(220, standard)

    /** The Reflux keyboard: a key held, let go, chosen; keys that join a layout (once their neighbours are under way) and leave it. */
    const val KEY_PRESS = 0.93f
    const val KEY_CHOSEN = 1.04f
    val keyDown = MotionSpec(60, standard)
    val keyUp = MotionSpec(140, standard)
    val keyChosen = MotionSpec(90, standard)
    val keyJoins = MotionSpec(180, standard, delayMs = 120)
    val keyLeaves = MotionSpec(120, standard)

    /** With motion reduced, what still shows that something was exchanged for something else: a short fade, and no travel. */
    val stillFade = MotionSpec(150, standard)

    /** An episode opened from a search result, marked in the focus blue: held long enough to be found, then let go (SEARCH-07). */
    val linkedMark = MotionSpec(900, exit, delayMs = 1800)

    /** The brand's own: the loader's line once along the mark, and the mark drawing itself and settling. */
    val flow = Easing(0.2f, 0.7f, 0.2f, 1f)
    val markDraw = MotionSpec(900, flow)
    val markSettle = MotionSpec(240, even)
    const val LOADER_LAP_MS = 1_500

    /** Once round, for a small sign of work. */
    const val WORKING_TURN_MS = 1_000

    /** A wrong PIN or password: at most three swings. */
    fun shake(formFactor: FormFactor): Shake = Shake(durationMs = 320, swings = 3, reachDp = if (formFactor == FormFactor.TV) 4f else 8f)

    /** Player controls hide after this much inactivity while playing. */
    const val CONTROLS_AUTO_HIDE_MS: Long = 3_500

    /** How long a picture held for double speed shows its timeline. Held on, the picture is all there is. */
    const val HOLD_SHOWN_MS: Long = 2_500

    /** How motion is applied on [formFactor]. */
    fun profile(formFactor: FormFactor): MotionProfile = if (formFactor == FormFactor.TV) TELEVISION else DEFAULT

    private val DEFAULT = MotionProfile(pageEnter = navigation, pageDepth = 1f - APPEAR, sectionTravelDp = 28f, railExpand = railExpand, sheetTravel = 1f / 8f)

    /**
     * Restrained at ten feet: a page comes in without travelling, faster, a hair nearer or further; a rail widens quickly; a sheet fades.
     * Every press of a remote is answered at once, and nothing slides across a large screen.
     */
    private val TELEVISION = MotionProfile(pageEnter = MotionSpec(240, standard), pageDepth = 0.012f, sectionTravelDp = 0f, railExpand = MotionSpec(180, standard), sheetTravel = 0f)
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
