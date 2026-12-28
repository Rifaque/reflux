package dev.reflux.ui.components

import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import dev.reflux.ui.player.cutsVideo
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Shapes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.width
import dev.reflux.design.StateLayers
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.delay
import androidx.compose.ui.unit.dp
import dev.reflux.core.input.InputModality
import dev.reflux.design.FormFactor
import dev.reflux.design.MaterialRole
import dev.reflux.design.Motion
import dev.reflux.ui.theme.AppearancePolicy
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass
import dev.reflux.ui.theme.tween
import dev.reflux.ui.theme.MotionPolicy
import dev.reflux.ui.theme.lapping
import androidx.compose.animation.core.animateFloat
import kotlinx.coroutines.launch
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.drawscope.scale


/**
 * What a semantic Select activates: the control that has focus. Keys reach a focused control through the
 * toolkit; a controller button has no key, so the focused [Pressable] offers its action here instead.
 */
class FocusedControl {
    internal var activate: (() -> Unit)? = null

    /**
     * The focused control's contextual action, where it has one (F-P3: Media Quick View on a film or show's card), and
     * what it is about. Observable, so hints can offer it only while it is there.
     */
    internal var context: (() -> Unit)? by androidx.compose.runtime.mutableStateOf(null)

    /** Performs the focused control's contextual action. Returns false when the focused control has none. */
    fun context(): Boolean = context?.let { it(); true } ?: false

    /**
     * What Left (false) and Right (true) do where the focused control has a value among steps (B-311): they are its own, asked before
     * focus moves, and false says it is at its end. Null for every other control.
     */
    internal var step: ((forward: Boolean) -> Boolean)? = null

    /** The focused control itself, so focus can be put back on it (after a visit to the navigation rail). */
    internal var requester: FocusRequester? = null

    /** Activates the focused control. Returns false when nothing activatable has focus. */
    fun activate(): Boolean = activate?.let { it(); true } ?: false
}

val LocalFocusedControl = staticCompositionLocalOf<FocusedControl?> { null }

/** Opens Media Quick View for a film or show (F-P3); null where there is none to open (a preview, a test of a card alone). */
val LocalQuickView = staticCompositionLocalOf<((dev.reflux.core.model.MediaId) -> Unit)?> { null }

/** Marks a work as a favorite or no longer (RC 1 Part 2, P1); null where cards offer no heart (a preview, a card alone). */
val LocalFavoriteToggle = staticCompositionLocalOf<((dev.reflux.library.LibraryEntry) -> Unit)?> { null }

/**
 * Makes a surface solid to the pointer: taps, hovers, and scrolls on it stop here instead of reaching what
 * is drawn beneath it. Floating chrome needs this, or a click on its background lands on the content below.
 */
fun Modifier.absorbsPointer(): Modifier = pointerInput(Unit) { detectTapGestures { } }

/**
 * The base of everything that can be activated. It has two states that look different and are never shown together (B-356): a
 * pointer over it, which its content lights ("pointed"), and focus by keys, a controller or a remote, which is the ring round it
 * ([dev.reflux.design.LayoutProfile.showsFocus]) with its surface as it is at rest. Both are "active", for what they share: the
 * small lift, words that brighten, a name shown on a picture.
 *
 * @param lift how much of the layout's focus scale to apply; 0 for controls that should not move.
 */
@Composable
fun Pressable(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = Shapes.medium,
    enabled: Boolean = true,
    lift: Float = 1f,
    role: Role = Role.Button,
    /** What activating it does, for a screen reader's "double tap to …", where its name does not say. */
    actionLabel: String? = null,
    /** For a caller that moves something of its own with the lift (a card's title beneath it: B-009). */
    interactionSource: MutableInteractionSource? = null,
    /**
     * Its contextual action (F-P3): a pointer's right-click, a long touch, and, while it has focus, a controller's X or
     * a remote's Menu ([FocusedControl.context]). Null where it has none.
     */
    onContext: (() -> Unit)? = null,
    /** What [onContext] is, for a screen reader. */
    contextLabel: String = "Quick view",
    /** A picture (a poster, a still): focus lifts it further than a control and lights the page around it softly. A control has its ring alone (B-356). */
    picture: Boolean = false,
    /** Where the player moves a highlight of its own through a list, without the toolkit's focus: shown exactly as focus is. */
    highlighted: Boolean = false,
    /**
     * How far inside its bounds the control is drawn (H1): the ring, the glow and the press are set this far in, so a control can
     * keep a generous target while what is drawn of it stays the size of what it shows. 0 for a control drawn to its edges.
     */
    inset: Dp = 0.dp,
    /** Whether it is drawn a little smaller while held down (UX-05): a button is; a card, a row and anything on a television only dim (D-40). */
    sinks: Boolean = false,
    /** What it shows, told whether it is active, and whether that is because a pointer is over it: only that lights its surface. */
    content: @Composable BoxScope.(active: Boolean, pointed: Boolean) -> Unit,
) {
    val layout = LocalLayout.current
    val interaction = interactionSource ?: remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()
    val pressed by interaction.collectIsPressedAsState()
    val ring = highlighted || (focused && layout.showsFocus && !LocalFocusWithheld.current)
    // Hover and focus are separate states (B-042): a pointer resting on one card while a controller or a keyboard
    // moves focus to another never lifts the card under it, so the two never fight over a card. Hover shows again
    // as soon as the pointer is the input in use.
    val pointed = enabled && hovered && layout.hoverShows
    val active = pointed || (enabled && ring)
    val focusedControl = LocalFocusedControl.current
    val heardPress = LocalPressed.current
    val click by rememberUpdatedState(onClick)
    val contextual by rememberUpdatedState(onContext)
    val self = remember { FocusRequester() }
    // Where it is, so that what it opens grows from it (UX-11): taken as it is activated, however.
    val placed = remember { arrayOfNulls<androidx.compose.ui.layout.LayoutCoordinates>(1) }
    val noteTrigger = { placed[0]?.takeIf { it.isAttached }?.let { TriggerOrigin.note(it.boundsInRoot()) } ?: Unit }
    if (focusedControl != null && focused && enabled) {
        DisposableEffect(focusedControl, onContext != null) {
            val action = { noteTrigger(); click() }
            val menu: (() -> Unit)? = if (onContext == null) null else ({ noteTrigger(); contextual?.invoke(); Unit })
            focusedControl.activate = action
            focusedControl.requester = self
            focusedControl.context = menu
            onDispose {
                if (focusedControl.activate === action) focusedControl.activate = null
                if (focusedControl.requester === self) focusedControl.requester = null
                if (focusedControl.context === menu) focusedControl.context = null
            }
        }
    }
    // A control grows no more for a controller than for a pointer: larger than that its words blur and its ring wanders (B-356).
    val grown = if (picture) layout.focusScale else minOf(layout.focusScale, CONTROL_SCALE)
    val scale by animateFloatAsState(if (active) 1f + (grown - 1f) * lift else 1f, Motion.focusChange.tween())
    // Held down, a control dims a little under the finger or the click, and a button is drawn smaller as well. Its bounds never
    // change: a control that moved while pressed would scroll the page that keeps it in view, out from under the press.
    val press by animateFloatAsState(if (enabled && pressed) 1f else 0f, Motion.press.tween())
    val sunk = sinks && layout.formFactor != FormFactor.TV && !MotionPolicy.reduced
    // A picture may be as bright or as dark as its ring's surroundings: a soft light parts it from the page and its neighbors.
    val glow = animateFloatAsState(if (picture && ring && layout.modality == InputModality.DIRECTIONAL) 1f else 0f, Motion.focusChange.tween())
    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .focusGlow(shape, glow, inset)
            .then(if (ring) Modifier.focusRing(shape, inset) else Modifier)
            .then(if (sunk) Modifier.drawWithContent { scale(1f - (1f - Motion.PRESS) * press) { this@drawWithContent.drawContent() } } else Modifier)
            .clip(shape)
            .drawWithContent {
                drawContent()
                if (press > 0f) {
                    val at = inset.toPx()
                    if (at <= 0f) drawRect(RefluxColors.scrim.copy(alpha = PRESSED_DIM * press))
                    else translate(at, at) {
                        drawOutline(shape.createOutline(Size(size.width - at * 2, size.height - at * 2), layoutDirection, this), RefluxColors.scrim.copy(alpha = PRESSED_DIM * press))
                    }
                }
            }
            .focusRequester(self)
            .onPlaced { placed[0] = it }
            .staysForAPress(layout.showsFocus)
            .then(
                if (onContext == null || !enabled) Modifier else Modifier.pointerInput(Unit) {
                    // A right-click opens it at once, and goes no further.
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                event.changes.forEach { it.consume() }
                                noteTrigger()
                                contextual?.invoke()
                            }
                        }
                    }
                },
            )
            .then(
                if (onContext == null) {
                    Modifier.clickable(interactionSource = interaction, indication = null, enabled = enabled, onClickLabel = actionLabel, role = role, onClick = { noteTrigger(); heardPress { click() } })
                } else {
                    // A long touch is the contextual action, named for a screen reader as one.
                    @OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
                    Modifier.combinedClickable(
                        interactionSource = interaction, indication = null, enabled = enabled, onClickLabel = actionLabel, role = role,
                        onLongClickLabel = contextLabel, onLongClick = { noteTrigger(); heardPress { contextual?.invoke() } }, onClick = { noteTrigger(); heardPress { click() } },
                    )
                },
            ),
        content = { content(active, pointed) },
    )
}

/** How what a control does when the toolkit presses it is heard (F-007); as it is, where nothing is heard. */
/**
 * Focus that no viewer chose is not shown (B-209): Android gives focus to the navigation for a moment as a chosen card goes
 * with its page, before the arriving page takes it, and a ring there would be a flash of the navigation.
 */
internal val LocalFocusWithheld = androidx.compose.runtime.compositionLocalOf { false }

val LocalPressed = androidx.compose.runtime.staticCompositionLocalOf<(() -> Unit) -> Unit> { { control -> control() } }

/** The most a control (not a picture) grows while it is active. */
private const val CONTROL_SCALE = 1.04f

/** How much a control dims while it is held down. */
private const val PRESSED_DIM = 0.16f

/**
 * A block of text a keyboard or a remote can rest on, so that text longer than the screen is read by moving
 * through it: focus brings each block into view, with the same ring as a control. It is never an action.
 */
@Composable
fun Modifier.readable(shape: Shape = Shapes.medium): Modifier {
    val layout = LocalLayout.current
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val ring = focused && layout.showsFocus && !LocalFocusWithheld.current
    return this.then(if (ring) Modifier.focusRing(shape) else Modifier).focusable(interactionSource = interaction)
}

/**
 * Gives Left and Right to this control while it has focus (B-311). Keys and a controller's directions reach Reflux's own movement of focus
 * before the control that has it, so a control that wants them says so here, and not with a key handler of its own.
 */
@Composable
internal fun Modifier.stepsWithDirections(previous: (() -> Unit)?, next: (() -> Unit)?): Modifier {
    val control = LocalFocusedControl.current ?: return this
    val back by rememberUpdatedState(previous)
    val forth by rememberUpdatedState(next)
    val step = remember { { forward: Boolean -> (if (forward) forth else back)?.let { it(); true } ?: false } }
    androidx.compose.runtime.DisposableEffect(control) { onDispose { if (control.step === step) control.step = null } }
    return onFocusChanged { if (it.isFocused) control.step = step else if (control.step === step) control.step = null }
}

/**
 * A white ring set just outside [shape], with a sliver of the page between them, so it reads the same around
 * a white button as around a poster or a dark row. It is the control's own outline moved outwards, or inwards by [inset]: its corners
 * grow or shrink by as much as its sides move, so the sliver is as wide round a corner as along a side whatever the shape (B-356).
 */
private fun Modifier.focusRing(shape: Shape, inset: Dp = 0.dp): Modifier = drawBehind {
    val gap = RING_GAP.toPx()
    // At high contrast the ring is heavier as well as the edges around it.
    val stroke = (if (AppearancePolicy.roles.stateStrength > 1f) RING_WIDTH_STRONG else RING_WIDTH).toPx()
    val spread = gap + stroke / 2 - inset.toPx()
    val color = FocusRingProbe.color ?: RefluxColors.focused
    val own = shape.createOutline(size, layoutDirection, this).rounded()
    if (own != null) drawOutline(Outline.Rounded(own.grown(spread)), color, style = Stroke(stroke))
    else translate(-spread, -spread) { drawOutline(shape.createOutline(Size(size.width + spread * 2, size.height + spread * 2), layoutDirection, this), color, style = Stroke(stroke)) }
}

/**
 * Draws every focus ring in [color] instead of the focus colour, so a test can find exactly what the rings draw in one
 * frame: `CollisionAuditTest` (RC 1 Part 2, H2 to H4). Null, as it always is in the app, draws them as they are.
 */
internal object FocusRingProbe {
    var color by mutableStateOf<Color?>(null)
}

internal val RING_GAP = 3.dp
internal val RING_WIDTH = 2.dp
private val RING_WIDTH_STRONG = 3.dp

/** How far a focus ring reaches outside its control. A list that clips leaves this much room at its ends. */
val FocusRingReach = RING_GAP + RING_WIDTH + 1.dp

/**
 * How far a lifted control of [height] reaches beyond its own bottom (or top) edge while it is active: half of what
 * the lift adds to its height, and the ring around it when one is shown. What sits beneath a card (its title) moves
 * down by this much, so the ring never crosses it (B-009); a row leaves this much room above its cards.
 */
fun liftReach(height: androidx.compose.ui.unit.Dp, focusScale: Float, lift: Float = 1f, ring: Boolean = true): androidx.compose.ui.unit.Dp =
    height * ((focusScale - 1f) * lift / 2f) + if (ring) FocusRingReach else 0.dp

/** How far the glow reaches beyond its start, just outside the ring. */
internal val GLOW_REACH = 16.dp

/** The glow's strength next to the ring, before it fades: half of what it was while everything glowed (B-356). */
internal const val GLOW_PEAK = 0.08f

/** The most bands the glow is drawn in, on a screen so dense that a pixel is finer than it needs. */
internal const val GLOW_BANDS_MAX = 32

/**
 * How far everything a focused control draws reaches beyond its own bounds: the ring and its glow. A scroller that clips
 * leaves this much room on every side of what it holds (B-220); [FocusRingReach] is the ring alone, for what must not be crossed.
 */
val FocusRoom = RING_GAP + RING_WIDTH + GLOW_REACH + 1.dp

/** What the glow needs beyond [FocusRingReach]: a scroller that already left room for the ring adds this much (B-220). */
val FocusGlowReach = FocusRoom - FocusRingReach

/**
 * Makes room inside a scroller for the whole focus treatment without moving anything (B-220). A scroller clips what is drawn outside
 * it, so a focused first or last item has its ring and glow cut at the clip's edge. Put this before the scroll modifier and the
 * same [horizontal] and [vertical] as padding after it (or as the list's content padding): what holds the scroller measures that
 * much larger on each side and places it that far out, so the clip is wider while the items, their spacing and the space the
 * scroller takes in the page are exactly what they were.
 */
fun Modifier.focusRoom(horizontal: Dp = 0.dp, vertical: Dp = 0.dp): Modifier = layout { measurable, constraints ->
    val across = horizontal.roundToPx()
    val down = vertical.roundToPx()
    fun grown(limit: Int, by: Int) = if (limit == Constraints.Infinity) limit else limit + 2 * by
    val placeable = measurable.measure(Constraints(0, grown(constraints.maxWidth, across), 0, grown(constraints.maxHeight, down)))
    val width = (placeable.width - 2 * across).coerceIn(constraints.minWidth, constraints.maxWidth)
    val height = (placeable.height - 2 * down).coerceIn(constraints.minHeight, constraints.maxHeight)
    layout(width, height) { placeable.place(-across, -down) }
}

/**
 * [PRIMARY] is the one thing a screen exists to do (play, connect, use this folder): bright and neutral, so it
 * leads without a color of its own. A screen has at most one. [GLASS] is a frosted secondary action that holds
 * its own over artwork; [QUIET] is text that lights up when it is pointed at. [DESTRUCTIVE] takes something away: as quiet, in the
 * color of a problem, which its words say as well.
 */
enum class ButtonStyle { PRIMARY, GLASS, QUIET, DESTRUCTIVE }

/**
 * Whether a [Button]'s words grow with it (D-40). Off for a group whose buttons would go to another line for it, or stand beneath
 * each other with words of different sizes.
 */
internal val LocalButtonTextGrows = androidx.compose.runtime.compositionLocalOf { true }

/** A text button. Its height follows the layout's minimum target size, so it grows for controllers and TVs. */
@Composable
fun Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Icon? = null,
    style: ButtonStyle = ButtonStyle.GLASS,
    enabled: Boolean = true,
    /** Its name for a screen reader, where [text] is only a value ("1×"); those words are then not said as well. */
    name: String? = null,
    /** What it does is under way: its icon gives way to a small sign of work, its words stay, and it cannot be pressed again. */
    busy: Boolean = false,
    /** Why it cannot be pressed now, where that is not plain: shown beside it to a pointer and said to a screen reader (UX-05). */
    disabledReason: String? = null,
    /** Closer to its words, which are no larger than on any other button: for a line that has no more room (B-351). */
    snug: Boolean = false,
) {
    val layout = LocalLayout.current
    val shape = CircleShape
    val height = maxOf(40f, layout.minTargetDp).dp
    val pointer = remember { HoverState() }
    val why = disabledReason?.takeIf { !enabled && it.isNotBlank() }
    Pressable(
        { if (!busy) onClick() },
        (if (name != null) modifier.semantics { contentDescription = name } else modifier).then(if (busy) Modifier.semantics { stateDescription = "Working" } else Modifier)
            .because(why).then(if (why != null) Modifier.followPointer(pointer) else Modifier),
        shape, enabled, lift = 0.6f, sinks = !busy,
    ) { active, pointed ->
        if (why != null) HoverLabel(pointer, why)
        val surface = when (style) {
            // Active is the same surface lit fully; what cannot be done right now is not lit at all.
            ButtonStyle.PRIMARY -> Modifier.background(
                if (!enabled) States.disabled else if (pointed) RefluxColors.primaryAction else RefluxColors.primaryAction.copy(alpha = 0.9f),
            )
            ButtonStyle.GLASS -> Modifier.glass(MaterialRole.INTERACTIVE, shape).background(States.layer(if (pointed) StateLayers.ACTIVE_ON_GLASS else 0f))
            ButtonStyle.QUIET -> Modifier.background(States.layer(if (pointed) StateLayers.PRESSED else 0f))
            ButtonStyle.DESTRUCTIVE -> Modifier.background(RefluxColors.error.copy(alpha = if (pointed) DESTRUCTIVE_LIT else 0f))
        }
        val color = when {
            !enabled -> RefluxColors.contentDisabled
            style == ButtonStyle.PRIMARY -> RefluxColors.onPrimaryAction
            style == ButtonStyle.DESTRUCTIVE -> RefluxColors.error
            else -> RefluxColors.contentPrimary
        }
        // D-40: the label grows step by step with the button, where it still fits beside what is in the button with it.
        BoxWithConstraints {
            val measurer = rememberTextMeasurer()
            val density = LocalDensity.current
            val base = LocalTypography.current.bodyStrong
            val grows = LocalButtonTextGrows.current && !snug
            val padding = buttonPadding(style, snug)
            val beside = if (busy || icon != null) BUTTON_ICON else 0.dp
            val room = constraints.maxWidth - with(density) { (padding * 2 + beside).roundToPx() }
            val label = remember(text, base, height, room, density, grows) {
                buttonLabel(base, height.value, grows) { style ->
                    room == Constraints.Infinity || measurer.measure(text, style, maxLines = 1, softWrap = false, density = density).size.width <= room
                }
            }
            Row(
                // At least this tall, so a large text size grows the button rather than cutting its words or touching its edge (B-275).
                Modifier.then(surface).heightIn(min = height).padding(horizontal = padding, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (busy) WorkingArc(Modifier.size(18.dp), color) else if (icon != null) IconSwap(icon, size = 18.dp, tint = color)
                Text(text, if (name != null) Modifier.clearAndSetSemantics { } else Modifier, style = label, color = color, maxLines = 1)
            }
        }
    }
}

private fun buttonPadding(style: ButtonStyle, snug: Boolean) = if (snug || style == ButtonStyle.QUIET || style == ButtonStyle.DESTRUCTIVE) 14.dp else 22.dp

/** An icon in a button and the space after it. */
private val BUTTON_ICON = 26.dp

/** A button's label in the largest size that [fits], or in [base] where none does. */
private fun buttonLabel(base: TextStyle, heightDp: Float, grows: Boolean, fits: (TextStyle) -> Boolean): TextStyle {
    val sizes = if (grows) buttonTextSizes(heightDp, base.fontSize.value) else emptyList()
    val size = sizes.lastOrNull { fits(base.copy(fontSize = it.sp)) } ?: return base
    return base.copy(fontSize = size.sp, lineHeight = base.lineHeight * (size / base.fontSize.value))
}

/** How wide a [Button] with [text] is where nothing holds it back: for a line that has to know what fits before it is drawn (B-351). */
@Composable
internal fun rememberButtonWidth(text: String, icon: Boolean, style: ButtonStyle = ButtonStyle.GLASS, /** The least it is drawn at ([Button]'s own). */ snug: Boolean = false): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val base = LocalTypography.current.bodyStrong
    val grows = LocalButtonTextGrows.current && !snug
    val height = maxOf(40f, LocalLayout.current.minTargetDp)
    return remember(text, icon, style, snug, base, height, density, grows) {
        val words = measurer.measure(text, buttonLabel(base, height, grows) { true }, maxLines = 1, softWrap = false, density = density).size.width
        with(density) { words.toDp() } + buttonPadding(style, snug) * 2 + (if (icon) BUTTON_ICON else 0.dp) + 1.dp
    }
}

/**
 * The sizes, in sp, a button's label may take, smallest first and each larger than [base] by a whole step (D-40): it grows
 * towards half the button's height ([heightDp]), by a third of the way there, so a taller button (a touch target, a remote's)
 * reads larger without its words crowding it. A button no taller than its text needs has none.
 */
internal fun buttonTextSizes(heightDp: Float, base: Float): List<Float> {
    val steps = ((heightDp / 2f - base) / 3f).toInt()
    return (1..steps).map { base + it }
}

/** How much of the color of a problem lies behind a button that takes something away, while it is pointed at or has focus. */
private const val DESTRUCTIVE_LIT = 0.16f

/** A small arc turning once a second (still, with motion reduced): something is being done. */
@Composable
internal fun WorkingArc(modifier: Modifier = Modifier, color: Color = RefluxColors.contentSecondary) {
    val turn = if (MotionPolicy.reduced) 0f else {
        val spin = androidx.compose.animation.core.rememberInfiniteTransition()
        val at by spin.animateFloat(0f, 360f, lapping(Motion.WORKING_TURN_MS))
        at
    }
    Box(
        modifier.drawBehind {
            val stroke = 2.dp.toPx()
            drawArc(color, turn, 270f, false, Offset(stroke / 2, stroke / 2), Size(size.width - stroke, size.height - stroke), style = Stroke(stroke, cap = StrokeCap.Round))
        },
    )
}

/** A round icon-only button. [description] names it for accessibility. */
@Composable
fun IconButton(
    icon: Icon,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    glass: Boolean = false,
    tint: Color = RefluxColors.contentPrimary,
    enabled: Boolean = true,
    /** Switched on (a favorite, a watched mark): shown by a lit surface rather than by a color. */
    selected: Boolean = false,
    /** The key that does the same, named in the pointer's label ("Space"); null where there is none. */
    shortcut: String? = null,
    /** [Role.Tab] where the button is one of a set of places to be, as Search is among the sections. */
    role: Role = Role.Button,
    /** Whether what it opens is open, where it opens something in place (a list in the player); null otherwise. */
    expanded: Boolean? = null,
    /** Wider than tall, as a pill (a destination in the phone's bar); round when null. */
    width: Dp? = null,
    /** Whether the button lights itself while [selected]; false where something around it shows that (the navigation's travelling mark). */
    lit: Boolean = true,
    /** The glyph's size where it is not half the target: a light glyph in a generous touch target (the player's transport). */
    iconSize: Dp? = null,
    /**
     * Tight chrome (the mini-player's buttons, B-126): it keeps [size] where nothing needs a bigger target (a pointer, a
     * controller, a remote; a finger still gets its full target), and has no lift.
     */
    compact: Boolean = false,
    /**
     * What is drawn of it (H1), where that is smaller than what can be hit: its lit disc, its ring and its press are this size,
     * centred in the target, which keeps its full size. For a button inside something tight (a field, the mini-player's strip),
     * whose ring must not reach the edge of what holds it. Null draws the whole target.
     */
    drawn: Dp? = null,
    /** Why it cannot be pressed now, where that is not plain: shown to a pointer in place of its name and said to a screen reader (UX-05). */
    disabledReason: String? = null,
    /** Drawn in place of [icon], at the size the icon would have: a sign made of more than one part (a download's ring). */
    glyph: (@Composable (Dp) -> Unit)? = null,
    /** What it stands on, where it is over a picture and has no glass: one disc with its light, so that neither shows past the other (B-380). */
    ground: Color = Color.Transparent,
) {
    val layout = LocalLayout.current
    val why = disabledReason?.takeIf { !enabled && it.isNotBlank() }
    val target = if (compact && layout.sizesFor != InputModality.TOUCH) size else maxOf(size.value, minOf(layout.minTargetDp, 56f)).dp
    val face = drawn?.coerceAtMost(target) ?: target
    // A pointer can rest on an icon and ask what it is; a finger or a remote cannot, and is not shown labels.
    // The pointer is always followed, so the input changing mid-press never changes what is being pressed.
    val pointer = remember { HoverState() }
    Pressable(
        onClick,
        modifier.semantics {
            contentDescription = description
            // Only what is on says so: "not selected" on every button would be noise. A tab always says.
            if (selected || role == Role.Tab) this.selected = selected
            expanded?.let { stateDescription = if (it) "Open" else "Closed" }
        }.because(why).followPointer(pointer),
        CircleShape,
        enabled,
        lift = if (compact || drawn != null) 0f else 0.8f,
        role = role,
        inset = if (width == null) (target - face) / 2 else 0.dp,
        sinks = true,
    ) { _, pointed ->
        if (layout.modality == InputModality.POINTER || layout.modality == InputModality.KEYBOARD) HoverLabel(pointer, if (why != null) "$description: $why" else if (shortcut != null) "$description ($shortcut)" else description)
        Box(Modifier.size(width?.coerceAtLeast(target) ?: target, target), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(width?.coerceAtLeast(target) ?: face, if (width == null) face else target)
                    .then(if (glass) Modifier.glass(MaterialRole.INTERACTIVE, CircleShape) else Modifier)
                    .background(States.layer((if (selected && lit) StateLayers.ON else 0f) + (if (pointed) StateLayers.ACTIVE_ON_GLASS else 0f)).compositeOver(ground), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                val across = iconSize ?: ((if (drawn != null) minOf(target, size) else target).value * 0.5f).dp
                if (glyph != null) glyph(across) else IconSwap(icon, size = across, tint = if (enabled) tint else RefluxColors.contentTertiary, within = if (ground != Color.Transparent) face else across)
            }
        }
    }
}

/**
 * What an icon is, shown beside it once the pointer has rested on it a moment: the desktop's tooltip. It is
 * for the eye only; assistive technology already has the control's description.
 */
@Composable
internal fun HoverLabel(pointer: HoverState, text: String, beside: Boolean = false) {
    val wanted = (pointer.over || (pointer.focused && LocalLayout.current.modality == InputModality.KEYBOARD)) && !pointer.pressed
    var shown by remember { mutableStateOf(false) }
    val warmth = LocalLabelWarmth.current
    LaunchedEffect(wanted) {
        if (wanted && !warmth.warm) delay(HOVER_LABEL_DELAY_MS)
        if (wanted) warmth.showing() else if (shown) warmth.hidden()
        shown = wanted
    }
    // One that goes away under the pointer (its control left) lets the warmth run out as well.
    DisposableEffect(Unit) { onDispose { if (shown) warmth.hidden() } }
    if (!shown) return
    Popup(popupPositionProvider = if (beside) Beside else AboveOrBelow) {
        // Nothing for a screen reader to read twice; tagged so tests can see it is there. Over the player's picture it must be
        // seen as the controls are, where the picture is a native window above them (B2-006).
        Box(Modifier.cutsVideo().clearAndSetSemantics { testTag = "hover:$text" }.glass(MaterialRole.MODAL, Shapes.small).padding(horizontal = 10.dp, vertical = 5.dp)) {
            Text(text, style = LocalTypography.current.caption, maxLines = 1)
        }
    }
}

private const val HOVER_LABEL_DELAY_MS = 600L

/** How long after one label has gone the next comes without waiting (UX-11): as long as it takes to go on to a neighbour. */
private const val LABELS_STAY_WARM_MS = 500L

/** Whether someone is reading labels now: the first one waits, its neighbours come at once (UX-11). One for the window. */
internal class LabelWarmth(private val scope: kotlinx.coroutines.CoroutineScope) {
    var warm = false
        private set
    private var cooling: kotlinx.coroutines.Job? = null

    fun showing() {
        cooling?.cancel()
        warm = true
    }

    fun hidden() {
        cooling?.cancel()
        cooling = scope.launch {
            delay(LABELS_STAY_WARM_MS)
            warm = false
        }
    }
}

internal val LocalLabelWarmth = staticCompositionLocalOf { LabelWarmth(kotlinx.coroutines.MainScope()) }

/** Whether the pointer is over a control, and whether it has pressed it since it came (which puts the label away until it leaves). */
internal class HoverState {
    var over by mutableStateOf(false)
    var pressed by mutableStateOf(false)
    var focused by mutableStateOf(false)
}

internal fun Modifier.followPointer(state: HoverState): Modifier = onFocusChanged { state.focused = it.isFocused; if (!it.isFocused) state.pressed = false }.pointerInput(state) {
    awaitPointerEventScope {
        while (true) {
            when (awaitPointerEvent(PointerEventPass.Initial).type) {
                PointerEventType.Enter -> state.over = true
                PointerEventType.Exit -> { state.over = false; state.pressed = false }
                PointerEventType.Press -> state.pressed = true
            }
        }
    }
}

/**
 * To the right of the control, centred on it, for a column of icons (a shrunk sidebar, P2), where a label above one would cover the
 * one above it; inside the window.
 */
private object Beside : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val gap = 10
        val y = (anchorBounds.center.y - popupContentSize.height / 2).coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0))
        return IntOffset((anchorBounds.right + gap).coerceAtMost((windowSize.width - popupContentSize.width).coerceAtLeast(0)), y)
    }
}

/** Centred above the control, below it where there is no room above, and always inside the window. */
private object AboveOrBelow : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val gap = 6
        val x = (anchorBounds.center.x - popupContentSize.width / 2).coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
        val above = anchorBounds.top - gap - popupContentSize.height
        return IntOffset(x, if (above >= 0) above else anchorBounds.bottom + gap)
    }
}

/**
 * A small, non-interactive label: quality badges, how a search was understood, what is not connected. Drawn
 * as a hairline outline so it describes without competing; [emphasized] fills it, for the one label on a
 * screen that matters more than the others (the version Play will use).
 */
@Composable
fun Chip(text: String, modifier: Modifier = Modifier, emphasized: Boolean = false, icon: Icon? = null) {
    val shape = Shapes.small
    val color = if (emphasized) RefluxColors.contentPrimary else RefluxColors.contentSecondary
    Row(
        modifier.layout { tag, constraints ->
            // Its outline is drawn around the room it takes, not in it: beside a line of body text it adds nothing to the line, in a font
            // with tight lines (Liberation Sans, on Linux) too (TY-09).
            val shown = tag.measure(constraints)
            val outline = 1.dp.roundToPx()
            layout(shown.width, (shown.height - 2 * outline).coerceAtLeast(0)) { shown.place(0, -outline) }
        }.clip(shape)
            .background(States.layer(if (emphasized) StateLayers.ACTIVE_ON_GLASS else StateLayers.REST))
            .border(1.dp, if (emphasized) Color.Transparent else RefluxColors.divider, shape)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, size = 12.dp, tint = color)
        Text(text, style = LocalTypography.current.label, color = color, maxLines = 1)
    }
}

/**
 * A choice that is on or off, among others: a filter. On, it is filled and has a mark, so it never rests on light alone; the mark's
 * room is kept only while it is on, as chips wrap. With [removes] it is one that is in force, and pressing it takes it away.
 */
@Composable
fun ChoiceChip(
    label: String, on: Boolean, modifier: Modifier = Modifier, removes: Boolean = false, enabled: Boolean = true, disabledReason: String? = null,
    onClick: () -> Unit,
) {
    val layout = LocalLayout.current
    val shape = CircleShape
    val pointer = remember { HoverState() }
    val why = disabledReason?.takeIf { !enabled && it.isNotBlank() }
    // One that was on as it came is not confirmed again; one that is turned on is.
    val onAsItCame = remember { booleanArrayOf(on) }
    if (!on) onAsItCame[0] = false
    Pressable(
        onClick,
        modifier.semantics {
            if (removes) contentDescription = "Remove the filter $label" else toggleableState = androidx.compose.ui.state.ToggleableState(on)
        }.because(why).then(if (why != null) Modifier.followPointer(pointer) else Modifier),
        shape, enabled, lift = 0f, role = if (removes) Role.Button else Role.Checkbox, sinks = true,
    ) { active, pointed ->
        if (why != null) HoverLabel(pointer, why)
        Row(
            Modifier.background(States.layer((if (on && enabled) StateLayers.SELECTED else StateLayers.REST) + (if (pointed) StateLayers.HOVER else 0f)))
                .border(1.dp, if (on && enabled) States.layer(0.5f) else RefluxColors.divider, shape)
                .heightIn(min = if (layout.sizesFor == InputModality.TOUCH || layout.formFactor == FormFactor.TV) layout.minTargetDp.dp else 36.dp).padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (on && !removes) ConfirmCheck(size = 14.dp, circle = false, animate = !onAsItCame[0], tint = if (enabled) RefluxColors.contentPrimary else RefluxColors.contentDisabled)
            Text(label, if (removes) Modifier.clearAndSetSemantics { } else Modifier, style = LocalTypography.current.captionStrong, color = if (!enabled) RefluxColors.contentDisabled else if (on || active) RefluxColors.contentPrimary else RefluxColors.contentSecondary, maxLines = 1)
            if (removes) Icon(Icon.CLOSE, size = 14.dp, tint = RefluxColors.contentSecondary)
        }
    }
}

/** What a screen reader says of a control that cannot be used now, where [reason] is given: why, as its state (UX-05). */
internal fun Modifier.because(reason: String?): Modifier = if (reason == null) this else semantics { stateDescription = reason }

/** Progress through a work: a hairline that reads at a glance without competing with artwork. */
@Composable
fun ProgressBar(fraction: Float, modifier: Modifier = Modifier, height: Dp = 3.dp, color: Color = RefluxColors.progress) {
    Box(modifier.fillMaxWidth().height(height).clip(CircleShape).background(States.layer(0.22f))) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction.coerceIn(0f, 1f)).clip(CircleShape).background(color))
    }
}

/**
 * How far something is, as a thin ring (a download beside its episode). Drawn again only when [fraction]
 * changes; it never spins on its own.
 */
@Composable
fun ProgressRing(fraction: Float, modifier: Modifier = Modifier, stroke: Dp = 2.dp, color: Color = RefluxColors.contentPrimary) {
    Canvas(modifier) {
        val width = stroke.toPx()
        val inset = width / 2
        val arc = Size(size.width - width, size.height - width)
        drawArc(States.layer(0.18f), 0f, 360f, false, Offset(inset, inset), arc, style = Stroke(width))
        drawArc(color, -90f, 360f * fraction.coerceIn(0f, 1f), false, Offset(inset, inset), arc, style = Stroke(width, cap = StrokeCap.Round))
    }
}

/**
 * One of a set of places to be: a section of the library, a season, a list in the player. The one that is
 * selected is white on a soft pill; the rest are grey until pointed at. [compact] is for small panels: its pill is no larger than its
 * word needs, in the middle of a target as large as any (B-379).
 */
@Composable
fun Tab(
    label: String, selected: Boolean, modifier: Modifier = Modifier, compact: Boolean = false, enabled: Boolean = true, disabledReason: String? = null,
    onClick: () -> Unit,
) {
    val layout = LocalLayout.current
    val pointer = remember { HoverState() }
    val why = disabledReason?.takeIf { !enabled && it.isNotBlank() }
    // A finger needs the height a pointer does not; words that have grown take what they need.
    val target = when {
        layout.sizesFor == InputModality.TOUCH -> layout.minTargetDp.dp
        // A television asks as much of a tab as of any control; a pointer's smallest is 32 dp, and a compact tab is no less.
        layout.formFactor == FormFactor.TV -> layout.minTargetDp.dp
        compact -> 32.dp
        else -> 36.dp
    }
    Pressable(
        onClick, modifier.semantics { this.selected = selected }.because(why).then(if (why != null) Modifier.followPointer(pointer) else Modifier),
        CircleShape, enabled, lift = 0f, role = Role.Tab, inset = if (compact) ((target - COMPACT_PILL) / 2).coerceAtLeast(0.dp) else 0.dp,
    ) { active, pointed ->
        if (why != null) HoverLabel(pointer, why)
        val lit = States.layer(if (selected) StateLayers.SELECTED else if (pointed) StateLayers.HOVER else 0f)
        if (compact) Box(Modifier.matchParentSize().padding(vertical = ((target - COMPACT_PILL) / 2).coerceAtLeast(0.dp)).background(lit, CircleShape))
        Box(
            Modifier.then(if (compact) Modifier else Modifier.background(lit)).heightIn(min = target)
                .then(if (compact) Modifier.padding(horizontal = 10.dp, vertical = 6.dp) else Modifier.padding(horizontal = if (layout.formFactor == FormFactor.PHONE) 10.dp else 16.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                label,
                style = if (compact) LocalTypography.current.captionStrong else LocalTypography.current.bodyStrong,
                color = if (!enabled) RefluxColors.contentDisabled else if (selected || active) RefluxColors.contentPrimary else RefluxColors.contentSecondary,
                maxLines = 1,
            )
        }
    }
}

private val COMPACT_PILL = 30.dp

/** A section title with an optional trailing action ("See all"). */
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, action: String? = null, actionModifier: Modifier = Modifier, onAction: () -> Unit = {}, reason: String? = null) {
    Row(modifier.fillMaxWidth().defaultMinSize(minHeight = 44.dp), verticalAlignment = Alignment.CenterVertically) {
        // Why the row is there is read with the title (HOME-05) and not drawn under it (D-61).
        Column(Modifier.weight(1f)) {
            Text(title, Modifier.heading().then(if (reason.isNullOrBlank()) Modifier else Modifier.semantics { stateDescription = reason }), style = LocalTypography.current.title, maxLines = 2)
        }
        if (action != null) Button(action, onAction, actionModifier, style = ButtonStyle.QUIET)
    }
}

/** How a [Slider] is drawn and how much room a pointer has for it. The defaults are the volume's and a handheld's timeline's. */
data class SliderStyle(
    val trackDp: Float = 4f,
    val trackActiveDp: Float = 6f,
    /** The thumb's diameter at rest (0: none until the slider is hovered or dragged) and while hovered or dragged. */
    val thumbDp: Float = 0f,
    val thumbActiveDp: Float = 14f,
    val hitDp: Float = 28f,
    val inactiveAlpha: Float = 0.26f,
    /** A soft dark edge under the track, so a thin line stays visible over a bright scene. */
    val halo: Boolean = false,
    /**
     * How far beneath the middle of a finger's target the line is drawn, for a line with other targets close under it: the target then
     * reaches further up, where nothing else is, and the line is near what belongs to it (B-377).
     */
    val touchDropDp: Float = 0f,
) {
    companion object {
        val Default = SliderStyle()
    }
}

/**
 * A horizontal slider for the timeline and the volume. [onChange] follows the pointer while dragging;
 * [onChangeFinished] reports where it was released.
 *
 * @param description names the slider for accessibility.
 * @param valueText what the position means, as a screen reader says it ("12:04 of 45:00"); a percentage otherwise.
 * @param marks positions (0..1) to notch on the track, e.g. chapter starts.
 * @param color of the filled part.
 */
@Composable
fun Slider(
    fraction: Float,
    description: String,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onChangeFinished: (Float) -> Unit = {},
    marks: List<Float> = emptyList(),
    enabled: Boolean = true,
    color: Color = Color.White,
    valueText: String? = null,
    style: SliderStyle = SliderStyle.Default,
    /** Where a pointer hovers along it (0 to 1), and null once it leaves; for a preview of that place (B-030). */
    onHover: ((Float?) -> Unit)? = null,
) {
    // A finger gets the height of a target; what is drawn stays a line through its middle.
    val touch = LocalLayout.current.sizesFor == InputModality.TOUCH
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    var dragging by remember { mutableStateOf(false) }
    val active = enabled && (hovered || dragging)
    val thickness by animateDpAsState(if (active) style.trackActiveDp.dp else style.trackDp.dp, Motion.focusChange.tween())
    val thumb by animateDpAsState(if (active) style.thumbActiveDp.dp else if (enabled) style.thumbDp.dp else 0.dp, Motion.focusChange.tween())
    val change by rememberUpdatedState(onChange)
    val finished by rememberUpdatedState(onChangeFinished)
    val hover by rememberUpdatedState(onHover)
    Canvas(
        modifier.height(if (touch) 48.dp else style.hitDp.dp)
            .semantics {
                contentDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo(fraction.coerceIn(0f, 1f), 0f..1f)
                valueText?.let { stateDescription = it }
                // A screen reader moves a slider by action: without one it could only be read.
                if (enabled) setProgress { value ->
                    val target = value.coerceIn(0f, 1f)
                    change(target)
                    finished(target)
                    true
                } else disabled()
            }
            .hoverable(interaction, enabled)
            .then(
                if (onHover == null) Modifier else Modifier.pointerInput(enabled) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                            val change = event.changes.firstOrNull() ?: continue
                            // A pointer only: a finger has no hover, and its drag is the thumb's own preview.
                            if (change.type != androidx.compose.ui.input.pointer.PointerType.Mouse) continue
                            when (event.type) {
                                androidx.compose.ui.input.pointer.PointerEventType.Exit -> hover?.invoke(null)
                                androidx.compose.ui.input.pointer.PointerEventType.Move,
                                androidx.compose.ui.input.pointer.PointerEventType.Enter ->
                                    if (enabled) hover?.invoke((change.position.x / size.width).coerceIn(0f, 1f))
                            }
                        }
                    }
                },
            )
            .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            awaitEachGesture {
                val down = awaitFirstDown()
                down.consume()
                dragging = true
                var value = (down.position.x / size.width).coerceIn(0f, 1f)
                change(value)
                drag(down.id) { moved ->
                    value = (moved.position.x / size.width).coerceIn(0f, 1f)
                    change(value)
                    moved.consume()
                }
                dragging = false
                finished(value)
            }
        },
    ) {
        val y = size.height / 2 + if (touch) style.touchDropDp.dp.toPx() else 0f
        val stroke = thickness.toPx()
        val x = size.width * fraction.coerceIn(0f, 1f)
        if (style.halo) drawLine(Color.Black.copy(alpha = 0.35f), Offset(0f, y), Offset(size.width, y), stroke + 2.dp.toPx(), StrokeCap.Round)
        drawLine(States.layer(style.inactiveAlpha), Offset(0f, y), Offset(size.width, y), stroke, StrokeCap.Round)
        if (x > 0f) drawLine(color, Offset(0f, y), Offset(x, y), stroke, StrokeCap.Round)
        marks.forEach { mark ->
            drawRect(Color.Black.copy(alpha = 0.6f), Offset(size.width * mark - 1.dp.toPx(), y - stroke / 2), Size(2.dp.toPx(), stroke))
        }
        if (thumb > 0.dp) {
            if (style.halo) drawCircle(Color.Black.copy(alpha = 0.35f), radius = thumb.toPx() / 2f + 1.dp.toPx(), center = Offset(x, y))
            drawCircle(Color.White, radius = thumb.toPx() / 2f, center = Offset(x, y))
        }
    }
}
