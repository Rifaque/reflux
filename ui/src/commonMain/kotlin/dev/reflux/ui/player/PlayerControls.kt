package dev.reflux.ui.player

import dev.reflux.core.input.InputModality
import dev.reflux.design.FormFactor
import dev.reflux.ui.state.FullscreenMode
import dev.reflux.ui.state.PlayerMenu

/** Where play, pause, and the ten-second seeks are. */
enum class Transport {
    /** In the middle of the picture, under the thumbs. */
    CENTRE,

    /** In the bar, beside the timeline, for a pointer or a keyboard. */
    BAR,

    /** Nowhere on screen: the remote's own keys play, pause, and seek. */
    REMOTE,
}

/** The player's controls on this device in this state: what is on screen, and where. */
data class PlayerControlSet(
    val transport: Transport,
    /** The way back to the library on screen (a television's remote has its own Back). */
    val back: Boolean,
    val previous: Boolean,
    val next: Boolean,
    /** The volume button in the bar, where the device has no volume of its own. */
    val volume: Boolean,
    val fullscreen: Boolean,
    /** The lists with a button of their own in the bar, in order. */
    val lists: List<PlayerMenu>,
    /** The list a "More options" button opens, where the rest of them wait behind one button; null where there is none. */
    val more: PlayerMenu?,
    /** The lists named beneath the timeline, as what Down opens (a television). */
    val listHints: Boolean,
)

/**
 * Which player controls a device shows. Reflux is one product with one set of actions, but not one bar copied
 * onto every screen: a control is shown where it is the best way to do something there, and left out where
 * the device's own buttons do it, where it would do nothing, or where there is nothing for it to act on.
 * Everything left out stays reachable: by the remote, the keyboard, a gesture, or the lists' own tabs.
 */
object PlayerControls {
    /**
     * On a phone, the lists that keep a button of their own: the show's episodes and the subtitles. The rest (chapters, audio,
     * speed, Advanced) wait behind "More options" (RC 1 Part 2, B).
     */
    private val phoneLists = listOf(PlayerMenu.EPISODES, PlayerMenu.SUBTITLES)

    /**
     * Never a button: Advanced is the last tab, and the playback details are reached only from it; subtitle appearance only from
     * the last line of Subtitles.
     */
    private val tabsOnly = setOf(PlayerMenu.ADVANCED, PlayerMenu.INFO, PlayerMenu.SUBTITLE_STYLE, PlayerMenu.PICTURE, PlayerMenu.VIDEO_TRACK, PlayerMenu.SUBTITLE_DELAY)

    /** The narrowest the timeline may be beside the buttons, in dp; below it, it takes a row of its own (RC 1 Part 2, N). */
    const val MIN_TIMELINE_DP = 320f

    /**
     * Whether the timeline goes above the buttons, across the whole bar, rather than between them: when beside them it would have
     * less than half the bar or less than [MIN_TIMELINE_DP]. [barDp] is the bar's width; [buttonsDp] what the buttons and the
     * two clocks beside the timeline take. The buttons keep their size: the timeline gets room, nothing is shrunk. A bar that stops
     * growing with a large window ([windowDp]) is held to half of the window all the same: the timeline is not to be shorter on a
     * wide screen for the bar's having a limit.
     */
    fun timelineAbove(barDp: Float, buttonsDp: Float, windowDp: Float = barDp): Boolean =
        barDp - buttonsDp < maxOf(MIN_TIMELINE_DP, barDp / 2, windowDp / 2)

    /**
     * Whether the player has a volume of its own to offer (D-59): a desktop's, with the button, its overlay and the indicator. Not
     * a phone's or a tablet's in hand, nor a television's, whose volume is the device's.
     */
    fun offersVolume(formFactor: FormFactor, systemVolume: Boolean): Boolean = !systemVolume && formFactor != FormFactor.PHONE && formFactor != FormFactor.TV

    fun of(
        formFactor: FormFactor,
        modality: InputModality,
        /** Whether loudness is the device's own (its keys, a remote). */
        systemVolume: Boolean,
        fullscreenMode: FullscreenMode,
        fullscreen: Boolean,
        /** Whether the window is taller than it is wide. */
        portrait: Boolean,
        hasPrevious: Boolean,
        hasNext: Boolean,
        /** The lists that have something in them for what is playing (PlaybackSession.menus). */
        menus: List<PlayerMenu>,
    ): PlayerControlSet {
        if (formFactor == FormFactor.TV) {
            return PlayerControlSet(Transport.REMOTE, back = false, previous = false, next = false, volume = false, fullscreen = false, lists = emptyList(), more = null, listHints = true)
        }
        val phone = formFactor == FormFactor.PHONE
        val lists = menus.filter { it !in tabsOnly }
        val inline = if (phone) lists.filter { it in phoneLists } else lists
        return PlayerControlSet(
            transport = if (phone || modality == InputModality.TOUCH) Transport.CENTRE else Transport.BAR,
            back = true,
            // Previous at the start of a film would only go back to its beginning, which the timeline does. A phone's
            // episode before is in its Episodes list, which has a button: one fewer in a narrow bar.
            previous = hasPrevious && !(phone && PlayerMenu.EPISODES in inline),
            next = hasNext,
            volume = offersVolume(formFactor, systemVolume),
            fullscreen = when (fullscreenMode) {
                FullscreenMode.WINDOW -> true
                // Already the whole screen: only turning a portrait screen sideways, or back, changes anything.
                FullscreenMode.LANDSCAPE -> fullscreen || portrait
                FullscreenMode.NONE -> false
            },
            lists = inline,
            // What has no button of its own is one tap away, the first of it open; Advanced is reached only from the tabs.
            more = lists.firstOrNull { it !in inline },
            listHints = false,
        )
    }
}
