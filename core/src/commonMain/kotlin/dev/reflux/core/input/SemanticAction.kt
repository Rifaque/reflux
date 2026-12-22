package dev.reflux.core.input

/** What the user wants to do, independent of the physical input that expressed it. */
enum class SemanticAction {
    NAVIGATE_UP,
    NAVIGATE_DOWN,
    NAVIGATE_LEFT,
    NAVIGATE_RIGHT,
    SELECT,
    BACK,
    MENU,

    PLAY_PAUSE,
    SEEK_FORWARD,
    SEEK_BACKWARD,
    NEXT,
    PREVIOUS,
    STOP,
    SPEED_UP,
    SPEED_DOWN,

    /** The next and the previous chapter of what is playing (PLAY-10); the next episode keeps NEXT. */
    CHAPTER_NEXT,
    CHAPTER_PREVIOUS,

    VOLUME_UP,
    VOLUME_DOWN,
    MUTE,
    FULLSCREEN,

    /** Moves what is playing between the full player and the mini-player, where the device has one. */
    MINI_PLAYER,

    /** The global destinations (docs/product/NAVIGATION.md), reached directly. */
    GO_HOME,
    GO_MOVIES,
    GO_SHOWS,
    GO_SEARCH,
    GO_DOWNLOADS,
    GO_SOURCES,

    /**
     * Focus to the navigation beside the page, and back again to exactly where it was in the page (F-P2; the owner's
     * decision of 2026-11-19, made on the Windows controller walk): a controller's Y while browsing.
     */
    TOGGLE_NAVIGATION,

    /**
     * The sidebar between its full width (icons and names) and its icons alone, focus staying where it is (F-P1; the
     * owner's CachyOS audit brief, 2026-11-24): a controller's Start/Menu (≡) while browsing. Where there is no sidebar to
     * shrink (a tablet's rail, a television's, a phone), it opens Sources, as Start did before.
     */
    COLLAPSE_NAVIGATION,

    /**
     * The focused item's contextual action (F-P3): Media Quick View for a focused film or show. A controller's X, a
     * pointer's right-click, a long touch, and a remote's Menu on a focused card. With no media item focused it does
     * nothing.
     */
    CONTEXT,

    /** Opens the order, or the filters, of the library page on screen (UX-26). On any other page they do nothing. */
    SORT_PAGE,
    FILTER_PAGE,

    /** Hides the controller's button hints while browsing, or shows them again (B-055; the owner's choice: LT). */
    TOGGLE_HINTS,

    /** The next or previous global destination, in the navigation's order. */
    NEXT_SECTION,
    PREVIOUS_SECTION,

    // Typing on the Reflux keyboard (B-023): what a controller's other buttons do while it is open.

    /** Erases the character before the cursor. */
    TEXT_ERASE,

    /** Types a space. */
    TEXT_SPACE,

    /** Moves the cursor one character toward the start. */
    CURSOR_BACK,

    /** Moves the cursor one character toward the end. */
    CURSOR_FORWARD,

    /** Capitals for the next letter, then for every letter, then none. */
    TEXT_SHIFT,

    /** Between letters and symbols. */
    TEXT_SYMBOLS,

    /** Finishes typing: the field's own action (go on, or search, or connect). */
    TEXT_DONE,
}

/**
 * The UI context interpreting input. The same button can mean different things while browsing, playing, or typing
 * on the Reflux keyboard ([TEXT_ENTRY], which is above everything while it is open).
 */
enum class InputContext { BROWSE, PLAYBACK, TEXT_ENTRY }

/** Controller families, used for button glyphs and family-specific conventions. */
enum class ControllerFamily { PLAYSTATION, XBOX, NINTENDO, GENERIC, TV_REMOTE }

/**
 * Gamepad buttons by *position*, following the standard gamepad layout.
 *
 * Positions are stable across brands; labels are not (Xbox "A", PlayStation "Cross", and Nintendo "B" are all
 * [FACE_SOUTH]). Product logic never sees brand labels.
 */
enum class GamepadButton {
    FACE_SOUTH, FACE_EAST, FACE_WEST, FACE_NORTH,
    DPAD_UP, DPAD_DOWN, DPAD_LEFT, DPAD_RIGHT,
    SHOULDER_LEFT, SHOULDER_RIGHT, TRIGGER_LEFT, TRIGGER_RIGHT,
    START, SELECT, STICK_LEFT, STICK_RIGHT, HOME,
}

/** Keys from keyboards, media keys, and TV remotes, normalized by the platform shell. */
enum class Key {
    ARROW_UP, ARROW_DOWN, ARROW_LEFT, ARROW_RIGHT,
    ENTER, SPACE, ESCAPE, BACKSPACE, TAB,
    F, M, K, J, L, O, I, PERIOD, COMMA,

    /** `[` and `]`, the chapter steps (PLAY-10). */
    BRACKET_LEFT, BRACKET_RIGHT,
    PAGE_UP, PAGE_DOWN,
    DPAD_CENTER, BACK, MENU,
    MEDIA_PLAY_PAUSE, MEDIA_PLAY, MEDIA_PAUSE, MEDIA_STOP, MEDIA_NEXT, MEDIA_PREVIOUS,
    MEDIA_FAST_FORWARD, MEDIA_REWIND,
    VOLUME_UP, VOLUME_DOWN, VOLUME_MUTE,

    /** A destination shortcut: Ctrl (Command on a Mac) with a number key, normalized by the shell. */
    SHORTCUT_1, SHORTCUT_2, SHORTCUT_3, SHORTCUT_4, SHORTCUT_5, SHORTCUT_6,

    /** Take back what was just done: Ctrl (Command on a Mac) with Z, normalized by the shell. */
    UNDO,
    OTHER,
}
