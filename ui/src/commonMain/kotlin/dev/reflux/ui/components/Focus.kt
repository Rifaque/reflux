package dev.reflux.ui.components

import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.runtime.key
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.relocation.BringIntoViewModifierNode
import androidx.compose.ui.relocation.bringIntoView
import androidx.compose.ui.unit.IntSize
import dev.reflux.ui.theme.States
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputMapping
import dev.reflux.core.input.SemanticAction
import dev.reflux.design.MaterialRole
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass
import dev.reflux.design.Motion
import dev.reflux.ui.theme.tween

/**
 * Where directional focus starts. A pointer user never has focus, so the first arrow or D-pad press has
 * nothing to move from; it goes to the control the current screen marked with [initialFocus] instead of to
 * whatever happens to be nearest a window corner.
 */
class FocusEntry {
    /** Whether anything on the screen has focus. Observable, so a television can notice when nothing does. */
    internal var hasFocus by mutableStateOf(false)

    /**
     * Whether what has focus was put there by the platform, not by the viewer or by Reflux (B-155). Android gives focus
     * back to the first control it finds whenever the focused one goes (a page left, a button gone) and when a controller
     * takes the window out of touch mode: the page's Back button, or the navigation. Such focus is treated as none: an item
     * to come back to still takes it, and the next direction starts the page, as where the platform leaves nothing focused.
     */
    internal var unchosen by mutableStateOf(false)

    /** Gives focus where Reflux means it to be, with [request]: from then on it is chosen, and what gains it knows so as it does (B-288). */
    internal fun choose(request: () -> Boolean): Boolean {
        val was = unchosen
        unchosen = false
        return request().also { if (!it) unchosen = was }
    }

    /**
     * Each page's starting control and the control to come back to, kept per page. While one page gives way to
     * another both are composed for a moment, and the leaving one can still offer: a list item that arrives late
     * (Home's featured title, once the library has been read) composes on the page being left. Kept in one slot,
     * that offer replaced the arriving page's, and withdrawing it when the page went left the arriving page with
     * none, so the first arrow fell to the toolkit's own search (on About, the Back button).
     */
    private val initial = HashMap<Any?, FocusRequester>()
    private val returning = HashMap<Any?, FocusRequester>()

    /**
     * The page on screen. While one page gives way to another both exist for a moment, and only what the
     * arriving one offers counts: focus put on the page that is leaving is lost when it goes.
     */
    internal var screen: Any? = null
        set(value) {
            if (value != field) movedOn = false
            field = value
        }

    /**
     * Whether the viewer has moved focus on the page since it was opened or come back to. From then on nothing there is come back to:
     * a line of Downloads that is made anew as its copy finishes took focus from wherever the viewer had gone (B-337).
     */
    internal var movedOn = false

    /**
     * The item the user last went into on each page (see [rememberFocusReturn]), so that coming back to any
     * of them, however many pages deep the user went, finds it again.
     */
    internal val left = HashMap<Any?, String>()

    /** That item itself, by page, for a page that is come back to before it had gone ([comeBack]). */
    private val leftAt = HashMap<Any?, FocusRequester>()

    internal fun leave(screen: Any?, key: String, item: FocusRequester) {
        left[screen] = key
        leftAt[screen] = item
    }

    /**
     * Back to the item the viewer went into, on a page that never went: Back came while it was still on its way out (B-254).
     * It is not composed anew, so none of its items finds itself the one come back to, and focus left it as it began to go.
     */
    internal fun comeBack() {
        if (!inChrome || unchosen) choose { focus(leftAt[screen]) }
    }

    /**
     * While focus is on the navigation rather than in the page: the direction that leads back to the page
     * (down from a bar along the top, up from one along the bottom).
     */
    internal var chrome: SemanticAction? = null

    /** Whether focus is on the navigation rather than in the page. */
    internal val inChrome: Boolean get() = chrome != null

    /**
     * Whether focus is in the bar across the page's top, on Back or beside it (B-278). It floats over the page, which begins at the
     * same edge, so the toolkit's search never takes the page to be below it or beside it.
     */
    internal var inTopBar = false

    /** A panel that floats over the page, while it is composed: [open] is whether it still is, for one that goes a moment later. */
    internal class Panel(val requester: FocusRequester, val open: () -> Boolean) {
        var hasFocus = false
    }

    /** The panel that floats over the page; null where none does. */
    internal var panel: Panel? = null

    /** Whether focus is inside a panel that floats over the page (and will be lost when the panel goes). */
    internal val inPanel: Boolean get() = panel.let { it != null && it.hasFocus && it.open() }

    /**
     * Goes into the panel over the page, on its first control, from wherever focus is: it was opened by a pointer, which shows
     * no focus, and what is behind it is not there to be moved in (B-109). False where there is none, or focus is in it.
     */
    internal fun enterPanel(): Boolean = !inPanel && panel.let { it != null && it.open() && focus(it.requester) }

    /**
     * Leaves the navigation for the page in direction [action], when that is the way back to it. The
     * toolkit's own search does not find its way from a bar into a scrolling page, and where it would land
     * is less use than where the user was: the item they came from, or the page's main action.
     */
    internal fun leaveChrome(action: SemanticAction): Boolean = action == chrome && start()

    /**
     * Vertical moves a page makes itself, by screen: a grid of posters keeps the column by counting cards, where the toolkit's search
     * can only ask which are placed (B-222). Called with whether the move is down; true where it took the press.
     */
    internal val verticalMoves = HashMap<Any?, (Boolean) -> Boolean>()

    /** Advances whenever a screen names a new main action, so a television can start there. */
    internal var starts by mutableIntStateOf(0)
        private set

    internal fun offer(requester: FocusRequester, screen: Any?, returning: Boolean = false) {
        if (returning) {
            this.returning[screen] = requester
        } else {
            initial[screen] = requester
            starts++
        }
    }

    /**
     * The control [requester] is for has just been drawn. A page can name its start before that: Settings, Downloads once what is kept has
     * been read, which can take longer than a start is waited for (B-304). Then the page starts now, unless the viewer has moved focus
     * meanwhile: where they put it, in the navigation too, it stays. Nothing for one drawn before it was offered, as most are.
     */
    internal fun drawn(requester: FocusRequester, screen: Any?) {
        if (initial[screen] === requester && (!hasFocus || unchosen)) starts++
    }

    /** Takes back what [requester] offered, on whichever page it offered it; nothing another control offered. */
    internal fun withdraw(requester: FocusRequester) {
        initial.entries.removeAll { it.value === requester }
        returning.entries.removeAll { it.value === requester }
        leftAt.entries.removeAll { it.value === requester }
    }

    /**
     * Focuses where the user left off, or else the screen's starting control, when nothing has focus.
     * Returns false when focus should just move.
     */
    internal fun enter(): Boolean {
        if (hasFocus) return false
        return start()
    }

    /**
     * The control that opened a panel, for focus to come back to once the panel closes, instead of going to
     * the top of the page. Used once.
     */
    internal var afterPanel: FocusRequester? = null

    /** The control focus is being given to while the one it replaces goes ([give]): the page starts there and nowhere else meanwhile. */
    private var given: FocusRequester? = null

    /**
     * Gives [requester] focus in place of a control that goes, and sees that it keeps it. Android, finding the focused control gone,
     * focuses the first it meets, which can be a few frames after Reflux asked: on a television the question about removing a source
     * then had focus on another control than Keep (B-289). A press by the viewer meanwhile is theirs and is left alone.
     */
    internal suspend fun give(requester: FocusRequester) {
        given = requester
        try {
            withFrameNanos { }
            choose { focus(requester) }
            repeat(GIVING_FRAMES) {
                withFrameNanos { }
                if (unchosen || !hasFocus) choose { focus(requester) }
            }
        } finally {
            if (given === requester) given = null
        }
    }

    /** Puts focus where a screen starts, wherever it is now. Returns false while the screen has nowhere yet. */
    internal fun start(): Boolean {
        if (focus(given)) return true
        afterPanel?.let { requester ->
            // Not while the panel is still going: what has focus then is on its way out with it.
            if (inPanel) return false
            afterPanel = null
            if (runCatching { requester.requestFocus(FocusDirection.Enter) }.getOrNull() == true) return true
        }
        return focus(returning[screen]) || focus(initial[screen])
    }

    private fun focus(requester: FocusRequester?): Boolean =
        runCatching { requester?.requestFocus(FocusDirection.Enter) }.getOrNull() ?: false
}

/** How long a control that was given focus is seen to keep it: about a third of a second, while the one it replaces goes. */
private const val GIVING_FRAMES = 20

/** [FocusEntry.give], or the plain request where there is no page. */
internal suspend fun FocusEntry?.giveFocus(requester: FocusRequester) {
    if (this != null) return give(requester)
    withFrameNanos { }
    runCatching { requester.requestFocus() }
}

val LocalFocusEntry = staticCompositionLocalOf<FocusEntry?> { null }

/**
 * Marks a panel that floats over the page and keeps focus while it is open. Focus inside it is not focus
 * in the page: when the panel closes, the page gets it back where it belongs instead of losing it. A direction stops at the
 * panel's edge; Tab goes round, from its last control to its first and back with Shift, so that everything in it is reached.
 *
 * @param open whether it still is, for one that is drawn a moment longer than it is there: focus leaves it at once.
 */
@Composable
fun Modifier.focusPanel(open: () -> Boolean = { true }): Modifier {
    val entry = LocalFocusEntry.current ?: return this
    val panel = remember { FocusEntry.Panel(FocusRequester(), open) }
    // Each time it is drawn while it is open: one opened again before it had gone is the panel again.
    val isOpen = open()
    SideEffect { if (isOpen) entry.panel = panel }
    DisposableEffect(entry) { onDispose { if (entry.panel === panel) entry.panel = null } }
    val focus = LocalFocusManager.current
    return onFocusChanged { panel.hasFocus = it.hasFocus }.onKeyEvent { event ->
        if (event.key != Key.Tab || !open()) return@onKeyEvent false
        if (event.type == KeyEventType.KeyDown) {
            if (event.isShiftPressed) {
                // Before the first is the last: as far on as there is anything.
                if (!focus.moveFocus(FocusDirection.Previous)) repeat(PANEL_STOPS) { if (!focus.moveFocus(FocusDirection.Next)) return@onKeyEvent true }
            } else if (!focus.moveFocus(FocusDirection.Next)) {
                runCatching { panel.requester.requestFocus(FocusDirection.Enter) }
            }
        }
        true
    }.focusRequester(panel.requester).focusProperties { onExit = { if (open()) cancelFocusChange() } }.focusGroup()
}

/** More controls than any panel has: where looking for its last one ends. */
private const val PANEL_STOPS = 500

/** The page a control belongs to, for [FocusEntry]; null outside the paged part of the application. */
val LocalFocusScreen = staticCompositionLocalOf<Any?> { null }

/**
 * Marks the control the first directional input on this screen focuses: its main action or first item.
 *
 * @param onArrival also focus it as soon as the page is shown, for a controller or a remote (B-053): a page opened from an
 * item (Details) has its main action ready, so Select again plays. Never for a pointer or a finger, which see no focus; never
 * while focus is in the navigation; and only once, as the page arrives, so it never takes focus back from where the
 * viewer has moved it.
 */
@Composable
fun Modifier.initialFocus(onArrival: Boolean = false): Modifier {
    val entry = LocalFocusEntry.current ?: return this
    val screen = LocalFocusScreen.current
    val requester = remember { FocusRequester() }
    DisposableEffect(entry, screen) {
        entry.offer(requester, screen)
        onDispose { entry.withdraw(requester) }
    }
    if (onArrival) {
        val showsFocus = LocalLayout.current.showsFocus
        // Focus the platform put in the navigation as the chosen card went (B-209) is none: the arriving page takes it.
        LaunchedEffect(Unit) {
            if (showsFocus && entry.screen == screen && (!entry.inChrome || entry.unchosen)) entry.choose { runCatching { requester.requestFocus() }.getOrDefault(false) }
        }
    }
    return focusRequester(requester).then(DrawnElement(entry, requester, screen))
}

/** Tells [FocusEntry] when the control a page starts on is there to be focused, after its [FocusRequester] is ([FocusEntry.drawn]). */
private data class DrawnElement(private val entry: FocusEntry, private val requester: FocusRequester, private val screen: Any?) : ModifierNodeElement<DrawnNode>() {
    override fun create() = DrawnNode(entry, requester, screen)
    override fun update(node: DrawnNode) {
        node.entry = entry
        node.requester = requester
        node.screen = screen
    }
}

private class DrawnNode(var entry: FocusEntry, var requester: FocusRequester, var screen: Any?) : Modifier.Node() {
    override fun onAttach() {
        sideEffect { entry.drawn(requester, screen) }
    }
}

/**
 * For the first control of a panel that opens in place of the control that opened it (a rename field, a PIN panel, a
 * confirmation): it takes focus as the panel appears, for input that shows focus. Without it the control that had focus was
 * gone, focus fell to the navigation, and Back there left the page with the panel open (Phase 2's close, the Google TV
 * walk, 2026-11-20). Never for a pointer or a finger, which see no focus.
 */
@Composable
fun Modifier.takesFocus(): Modifier {
    val requester = remember { FocusRequester() }
    val showsFocus = LocalLayout.current.showsFocus
    val entry = LocalFocusEntry.current
    LaunchedEffect(Unit) { if (showsFocus) entry.giveFocus(requester) }
    return focusRequester(requester)
}

/** Where focus goes back to when a panel opened in place closes: the control that opened it ([returnsFocus]). */
class PanelReturn internal constructor(internal val requester: FocusRequester) {
    internal var pending by mutableStateOf(false)

    /** Call as the panel closes. */
    fun back() {
        pending = true
    }
}

@Composable
fun rememberPanelReturn(): PanelReturn = remember { PanelReturn(FocusRequester()) }

/** Marks the control that opens a panel in place: focus comes back to it when the panel closes, for input that shows focus. */
@Composable
fun Modifier.returnsFocus(to: PanelReturn): Modifier {
    val showsFocus = LocalLayout.current.showsFocus
    val entry = LocalFocusEntry.current
    LaunchedEffect(to.pending) {
        if (to.pending) {
            if (showsFocus) entry.giveFocus(to.requester)
            to.pending = false
        }
    }
    return focusRequester(to.requester)
}

/**
 * Marks an item that leads somewhere, named by [key]. Call [FocusReturn.leaving] when it is activated; when
 * its screen is shown again, focus goes back to it, at once for a keyboard or a controller, and on the
 * first directional press otherwise. Without this, every Back would send a controller to the top of the page.
 */
@Composable
fun rememberFocusReturn(key: String): FocusReturn {
    val entry = LocalFocusEntry.current
    val requester = remember { FocusRequester() }
    val screen = LocalFocusScreen.current
    val returning = entry != null && entry.left[screen] == key
    // Whether it was the one to come back to when it appeared: only then is focus put back on it. An item becomes the one
    // to come back to by gaining focus (B-008); recomposed later for another reason after the viewer has moved on, it
    // must not take focus back (B-076: on the Downloads page a remote's Right was undone that way).
    val cameBackTo = remember(entry, screen) { returning }
    if (returning) {
        val showsFocus = LocalLayout.current.showsFocus
        DisposableEffect(entry, screen) {
            entry!!.offer(requester, screen, returning = true)
            onDispose { entry.withdraw(requester) }
        }
        // Only on the page being come back to: the same item on the page being left has just been activated. Not while
        // focus is on the navigation (a destination chosen there): it stays there until the viewer comes back in.
        LaunchedEffect(Unit) {
            if (cameBackTo && showsFocus && entry!!.screen == screen && !entry.movedOn && (!entry.inChrome || entry.unchosen)) {
                entry.choose { runCatching { requester.requestFocus() }.getOrDefault(false) }
            }
        }
    }
    // The item with focus is also the one to come back to (B-008): leaving the page by the navigation, the bumpers, or a
    // shortcut, and not only by opening an item, finds it again on return, instead of the page's first control. Focus the platform
    // put on an item is no viewer's: on the way back to Home, Android's lands on the first card in sight, which became the one to
    // come back to in place of the one that was opened (B-288).
    return remember(entry, key, screen) {
        FocusReturn(
            Modifier.focusRequester(requester).onFocusChanged { if (it.isFocused && entry?.screen == screen && entry?.unchosen == false) entry?.leave(screen, key, requester) },
        ) { entry?.leave(screen, key, requester) }
    }
}

/** [modifier] goes on the item; [leaving] is called when the user goes into it. */
class FocusReturn internal constructor(val modifier: Modifier, val leaving: () -> Unit)

/**
 * Keeps a newly focused item [start] and [end] away from the edges of the scrolling containers in
 * [content], so it never ends up under floating chrome or flush against the window.
 *
 * @param stillForPress a press, whose focus is not shown, moves nothing at all: for a list that gives focus to another of its items
 *   as it is entered.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FocusScrollInsets(start: Dp, end: Dp, stillForPress: Boolean = false, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    // Only focus that is shown is kept clear of the chrome. A pointer's press also focuses what it presses, and
    // moving that control out from under the pointer before the release would lose the click (B-146).
    val shown = LocalLayout.current.showsFocus
    // Nor does focus the platform placed move anything: it is about to be put where it belongs (B-288).
    val entry = LocalFocusEntry.current
    val spec = remember(density, start, end, shown, stillForPress, entry) {
        when {
            shown -> with(density) { InsetBringIntoViewSpec(start.toPx(), end.toPx()) { entry?.unchosen == true } }
            stillForPress -> StillBringIntoViewSpec
            else -> InsetBringIntoViewSpec(0f, 0f)
        }
    }
    CompositionLocalProvider(LocalBringIntoViewSpec provides spec, content = content)
}

/**
 * Leaves the scrolling containers in [content] where they are when focus moves inside them, for pages that
 * place the focused row themselves. Containers nested deeper can still bring their own items into view.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FocusScrollsNothing(content: @Composable () -> Unit) = CompositionLocalProvider(LocalBringIntoViewSpec provides StillBringIntoViewSpec, content = content)

/**
 * Whatever inside this asks to be brought into view, all of this is: a card whose focusable part is its poster is seen with
 * the words beneath it (B2-017). [beyond] is how much further than its own edges, above and below, it draws, in pixels;
 * [above] is what stands over it and is to be seen with it, as a page's heading is with its first control.
 */
internal fun Modifier.bringsAllIntoView(above: () -> Float = { 0f }, beyond: () -> Float = { 0f }): Modifier = this then BringsAllIntoViewElement(above, beyond)

/**
 * A control that a press gave focus to, which is not shown, asks nothing of the page around it: half hidden, it stays half hidden
 * under the finger or the pointer that holds it (UX-05). Focus that is [shown] is brought into view as ever. Not for a field,
 * which has to come clear of the system's keyboard.
 */
internal fun Modifier.staysForAPress(shown: Boolean): Modifier = this then StaysForAPressElement(shown)

private data class StaysForAPressElement(private val shown: Boolean) : ModifierNodeElement<StaysForAPressNode>() {
    override fun create() = StaysForAPressNode(shown)
    override fun update(node: StaysForAPressNode) {
        node.shown = shown
    }
}

private class StaysForAPressNode(var shown: Boolean) : Modifier.Node(), BringIntoViewModifierNode, LayoutAwareModifierNode {
    private var own: LayoutCoordinates? = null
    override fun onPlaced(coordinates: LayoutCoordinates) {
        own = coordinates
    }
    override suspend fun bringIntoView(childCoordinates: LayoutCoordinates, boundsProvider: () -> Rect?) {
        if (!shown) return
        bringIntoView {
            val here = own?.takeIf { it.isAttached }
            boundsProvider()?.let { if (here == null || !childCoordinates.isAttached) it else it.translate(here.localPositionOf(childCoordinates)) }
        }
    }
}

private class BringsAllIntoViewElement(private val above: () -> Float, private val beyond: () -> Float) : ModifierNodeElement<BringsAllIntoViewNode>() {
    override fun create() = BringsAllIntoViewNode(above, beyond)
    override fun update(node: BringsAllIntoViewNode) {
        node.above = above
        node.beyond = beyond
    }
    override fun hashCode() = beyond.hashCode()
    override fun equals(other: Any?) = other is BringsAllIntoViewElement && other.beyond === beyond && other.above === above
}

private class BringsAllIntoViewNode(var above: () -> Float, var beyond: () -> Float) : Modifier.Node(), BringIntoViewModifierNode, LayoutAwareModifierNode {
    private var size = IntSize.Zero
    override fun onRemeasured(size: IntSize) {
        this.size = size
    }
    override suspend fun bringIntoView(childCoordinates: LayoutCoordinates, boundsProvider: () -> Rect?) =
        beyond().let { reach -> bringIntoView { Rect(0f, -reach - above(), size.width.toFloat(), size.height + reach) } }
}

@OptIn(ExperimentalFoundationApi::class)
private object StillBringIntoViewSpec : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float = 0f
}

@OptIn(ExperimentalFoundationApi::class)
private class InsetBringIntoViewSpec(private val start: Float, private val end: Float, private val still: () -> Boolean = { false }) : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        if (still()) return 0f
        val leading = offset - start
        val trailing = offset + size - (containerSize - end)
        return when {
            leading >= 0f && trailing <= 0f -> 0f
            // Larger than the room there is: show its beginning.
            size > containerSize - start - end -> leading
            leading < 0f -> leading
            else -> trailing
        }
    }
}

/**
 * What the buttons of the controller in the user's hands do right now. Buttons are named by position and
 * labelled for the controller's family, so a DualSense shows Cross and Circle where an Xbox pad shows A and B.
 */
/**
 * A button that means something when held (B-052): its prompt wears a small down-pointing triangle above it, as games mark a
 * hold, and a ring around it that fills while it is held ([progress], 0 to 1), complete at the moment the hold acts.
 */
data class HoldPrompt(val button: GamepadButton, val progress: Float)

@Composable
fun ButtonPrompts(prompts: List<Pair<GamepadButton, String>>, family: ControllerFamily, modifier: Modifier = Modifier, floating: Boolean = true, hold: HoldPrompt? = null) {
    // Calm (B-055): every hint keeps its place while the bar is up, so one that comes or goes opens or closes where it
    // belongs, on one short ease with no overshoot; the bar is exactly as wide as its hints at every moment, so a hint at
    // its anchored end stays where it is. A changed label cross-fades in place.
    // While the bar fades out because its hints were all taken away (B-071), it keeps showing the last ones rather than
    // collapsing to its empty pill; with nothing ever to say, it draws nothing at all.
    var lastShown by remember { mutableStateOf(prompts) }
    if (prompts.isNotEmpty()) lastShown = prompts
    @Suppress("NAME_SHADOWING") val prompts = lastShown
    if (prompts.isEmpty()) return
    val order = remember { ArrayList<GamepadButton>() }
    val labels = remember { HashMap<GamepadButton, String>() }
    var previous: GamepadButton? = null
    for ((button, action) in prompts) {
        labels[button] = action
        if (button !in order) order.add(previous?.let { order.indexOf(it) + 1 } ?: 0, button)
        previous = button
    }
    val current = prompts.toMap()
    Row(
        // On its own over video it needs a surface; inside other chrome it borrows that one.
        // A hint for the eye about the buttons in the hand, not something on the screen to reach or read.
        // Tagged so tests can see it is there.
        (if (floating) modifier.glass(MaterialRole.FLOATING, CircleShape).padding(horizontal = 8.dp, vertical = 7.dp) else modifier)
            .clearAndSetSemantics {
                testTag = "prompts:" + prompts.joinToString(",") { (button, action) -> InputMapping.glyph(button, family) + " " + action } +
                    (hold?.let { "|hold:" + InputMapping.glyph(it.button, family) + ":" + (it.progress * 100).toInt() } ?: "")
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (button in order.toList()) {
            key(button) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = button in current,
                    enter = androidx.compose.animation.fadeIn(Motion.hintEnter.tween()) +
                        androidx.compose.animation.expandHorizontally(Motion.hintRoom.tween(), expandFrom = Alignment.End),
                    exit = androidx.compose.animation.fadeOut(Motion.hintLeave.tween()) +
                        androidx.compose.animation.shrinkHorizontally(Motion.hintRoom.tween(), shrinkTowards = Alignment.End),
                ) {
                    Prompt(button, family, labels[button].orEmpty(), hold?.takeIf { it.button == button })
                }
            }
        }
    }
}

/** One hint: the button as a key cap, and what it does. */
@Composable
private fun Prompt(button: GamepadButton, family: ControllerFamily, action: String, held: HoldPrompt?) {
    Row(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        KeyCap(button, family, held)
        androidx.compose.animation.Crossfade(targetState = action, animationSpec = Motion.iconSwap.tween(), label = "hint") { label ->
            Box {
                // What the same button says next has its room already, so that no hint beside it moves as it is pressed (B-362).
                if (label in SIDEBAR_HINTS) for (other in SIDEBAR_HINTS) Text(other, Modifier.alpha(0f), style = LocalTypography.current.captionStrong, maxLines = 1)
                Text(label, style = LocalTypography.current.captionStrong, color = RefluxColors.contentPrimary.copy(alpha = 0.86f), maxLines = 1)
            }
        }
    }
}

/** What Start does to the sidebar, by the state it is in. */
internal const val HINT_EXPAND = "Expand sidebar"
internal const val HINT_SHRINK = "Shrink sidebar"
private val SIDEBAR_HINTS = listOf(HINT_EXPAND, HINT_SHRINK)

/**
 * A controller's button drawn in the shape it has on the controller, outlined (B-055): A, B, X and Y round; the bumpers
 * flat and wide; the triggers taller, rounded at the top; the menu buttons small pills. The controller's own marking is
 * inside (PlayStation's shapes drawn as shapes).
 *
 * A button to hold ([HoldPrompt]) keeps exactly its size, so the bar never grows: its own outline is the ring that fills as
 * it is held, from the top, and a small triangle above it, in the bar's margin, says "hold".
 */
@Composable
internal fun KeyCap(button: GamepadButton, family: ControllerFamily, held: HoldPrompt?) {
    val glyph = capGlyph(button, family)
    val form = capForm(button)
    val ink = RefluxColors.contentPrimary
    val outline = States.layer(0.42f)
    val shape = form.shape
    Box(
        Modifier.height(form.height).defaultMinSize(minWidth = form.minWidth)
            .background(States.layer(0.16f), shape)
            .then(
                if (held == null) Modifier.border(1.25.dp, outline, shape) else Modifier.drawWithContent {
                    drawContent()
                    val stroke = 2.dp.toPx()
                    val inset = stroke / 2f
                    val arc = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke)
                    val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
                    val style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    // The outline is the ring: its track always, its fill as the button is held.
                    drawArc(outline, 0f, 360f, false, topLeft, arc, style = style)
                    if (held.progress > 0f) drawArc(ink, -90f, 360f * held.progress.coerceIn(0f, 1f), false, topLeft, arc, style = style)
                    // "Hold": a small triangle pointing down at the button, just above it, in the bar's own margin.
                    val w = 7.dp.toPx()
                    val h = 4.dp.toPx()
                    val top = -h - 2.dp.toPx()
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width / 2f - w / 2f, top)
                        lineTo(size.width / 2f + w / 2f, top)
                        lineTo(size.width / 2f, top + h)
                        close()
                    }
                    drawPath(path, ink)
                },
            )
            .padding(horizontal = form.padding),
        contentAlignment = Alignment.Center,
    ) {
        // PlayStation's marks are drawn, centred on the circle by their own shape: as characters, a font sets them on its
        // baseline, and the square and the triangle sat low in the circle (B-128).
        if (isPlayStationFace(button, family)) PlayStationMark(button, ink, Modifier.size(form.height))
        else Text(glyph, style = LocalTypography.current.label, color = ink, maxLines = 1)
    }
}

/** A button's marking by itself, small enough for a key of the Reflux keyboard (B2-013), drawn in [ink]. */
@Composable
internal fun ButtonCap(button: GamepadButton, family: ControllerFamily, modifier: Modifier = Modifier, ink: Color) {
    val form = capForm(button)
    // With the system's text size, so that its letter is not past its edge (B-111).
    val scale = androidx.compose.ui.platform.LocalDensity.current.fontScale
    Box(
        modifier.then(if (scale <= 1f) Modifier.height(18.dp) else Modifier.heightIn(min = 18.dp * scale))
            .defaultMinSize(minWidth = 18.dp * scale.coerceAtLeast(1f)).border(1.dp, ink.copy(alpha = 0.55f), form.shape).padding(horizontal = if (form === FaceForm) 0.dp else 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (isPlayStationFace(button, family)) {
            PlayStationMark(button, ink.copy(alpha = 0.85f), Modifier.size(18.dp * scale.coerceAtLeast(1f)))
        } else {
            // The menu button by its mark: its word would leave no room for the key's own. Half the circle's height, as in the
            // hint bar (B-129), and centred by the letter's own height rather than the font's line, whose room for descenders
            // left it low (B-128).
            Text(
                if (button == GamepadButton.START) "≡" else capGlyph(button, family),
                Modifier.offset(y = -CAP_LETTER_LIFT),
                style = LocalTypography.current.caption.copy(fontSize = CAP_LETTER_SIZE, lineHeight = CAP_LETTER_SIZE),
                color = ink.copy(alpha = 0.85f),
                maxLines = 1,
            )
        }
    }
}

/** A keyboard key's button letter (B-129): half its 18 dp circle, the hint bar's own proportion (12 in 24). Grows with the text size. */
private val CAP_LETTER_SIZE = 9.sp

/** How far a capital sits below the middle of its line, from the room the font keeps for descenders (B-128); measured. */
private val CAP_LETTER_LIFT = 0.5.dp

private fun isPlayStationFace(button: GamepadButton, family: ControllerFamily): Boolean = family == ControllerFamily.PLAYSTATION &&
    (button == GamepadButton.FACE_SOUTH || button == GamepadButton.FACE_EAST || button == GamepadButton.FACE_WEST || button == GamepadButton.FACE_NORTH)

/**
 * PlayStation's face-button marks drawn as shapes (B-128): cross, circle, square and triangle, each centred on the box by its
 * own extent, about 0.4 of the box (the hint bar's letters are half their circle's height in a line, about 0.36 visible).
 * For the eye only; the hint's words say what the button does.
 */
@Composable
internal fun PlayStationMark(button: GamepadButton, ink: Color, modifier: Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val d = size.minDimension
        val stroke = (d * 0.075f).coerceAtLeast(1f)
        val style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
        val c = center
        // Every mark's outer extent, stroke included, is the same: [extent] across.
        val extent = d * 0.40f
        val half = (extent - stroke) / 2f
        when (button) {
            GamepadButton.FACE_SOUTH -> {
                drawLine(ink, c + androidx.compose.ui.geometry.Offset(-half, -half), c + androidx.compose.ui.geometry.Offset(half, half), stroke, androidx.compose.ui.graphics.StrokeCap.Round)
                drawLine(ink, c + androidx.compose.ui.geometry.Offset(-half, half), c + androidx.compose.ui.geometry.Offset(half, -half), stroke, androidx.compose.ui.graphics.StrokeCap.Round)
            }
            GamepadButton.FACE_EAST -> drawCircle(ink, half, c, style = style)
            GamepadButton.FACE_WEST -> {
                val side = half * 1.7f
                drawRect(ink, c - androidx.compose.ui.geometry.Offset(side / 2f, side / 2f), androidx.compose.ui.geometry.Size(side, side), style = style)
            }
            GamepadButton.FACE_NORTH -> {
                // Equilateral, its bounding box centred: as tall as the others, a little wider.
                val h = half * 2f
                val w = h / 0.866f
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(c.x, c.y - h / 2f)
                    lineTo(c.x + w / 2f, c.y + h / 2f)
                    lineTo(c.x - w / 2f, c.y + h / 2f)
                    close()
                }
                drawPath(path, ink, style = style)
            }
            else -> Unit
        }
    }
}

/** How a kind of button is drawn. */
private class CapForm(val shape: androidx.compose.ui.graphics.Shape, val height: androidx.compose.ui.unit.Dp, val minWidth: androidx.compose.ui.unit.Dp, val padding: androidx.compose.ui.unit.Dp)

private val FaceForm = CapForm(CircleShape, 24.dp, 24.dp, 0.dp)
private val BumperForm = CapForm(RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp, bottomStart = 4.dp, bottomEnd = 4.dp), 20.dp, 34.dp, 7.dp)
private val TriggerForm = CapForm(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 5.dp, bottomEnd = 5.dp), 24.dp, 30.dp, 7.dp)
private val MenuForm = CapForm(RoundedCornerShape(50), 20.dp, 30.dp, 8.dp)

private fun capForm(button: GamepadButton): CapForm = when (button) {
    GamepadButton.FACE_SOUTH, GamepadButton.FACE_EAST, GamepadButton.FACE_WEST, GamepadButton.FACE_NORTH -> FaceForm
    GamepadButton.SHOULDER_LEFT, GamepadButton.SHOULDER_RIGHT -> BumperForm
    GamepadButton.TRIGGER_LEFT, GamepadButton.TRIGGER_RIGHT -> TriggerForm
    else -> MenuForm
}

/** What a cap shows: the controller's own marking, with PlayStation's shapes drawn as shapes rather than spelt out. */
private fun capGlyph(button: GamepadButton, family: ControllerFamily): String =
    if (family == ControllerFamily.PLAYSTATION) when (button) {
        GamepadButton.FACE_SOUTH -> "\u2715"
        GamepadButton.FACE_EAST -> "\u25CB"
        GamepadButton.FACE_WEST -> "\u25A1"
        GamepadButton.FACE_NORTH -> "\u25B3"
        else -> InputMapping.glyph(button, family)
    } else InputMapping.glyph(button, family)
