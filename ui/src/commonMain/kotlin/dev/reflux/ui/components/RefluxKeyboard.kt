package dev.reflux.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import dev.reflux.design.Radius
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputMapping
import dev.reflux.design.FormFactor
import dev.reflux.design.MaterialRole
import dev.reflux.ui.state.InputKind
import dev.reflux.ui.state.KeyboardKey
import dev.reflux.ui.state.KeyboardLayout
import dev.reflux.ui.state.KeyboardMode
import dev.reflux.ui.state.KeyboardPage
import dev.reflux.ui.state.KeyboardSession
import dev.reflux.ui.state.PlacedKey
import dev.reflux.ui.state.ShiftState
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * The Reflux keyboard (B-023, F-P4): one keyboard with two presentations of the same keys. Under a controller or a
 * remote, the controller's grid with the chosen key lit (it is chosen, not toolkit focus: directions move it, so it
 * never leaves the keyboard for the page behind). Under a pointer on a desk (Windows, Linux), a picture of a physical
 * keyboard in the system's layout, pressed where it is, with nothing left lit. When the hand changes, each key moves
 * and resizes to its place in the other presentation (history/phases/F-P4-ADAPTIVE-KEYBOARD.md §8); keys only one has fade
 * out first and in last; with reduced motion the change is a short crossfade. What is typed, the cursor, Shift and the
 * page are the session's and never change with it.
 *
 * @param onKey a key pressed by a pointer or a finger where it is drawn.
 * @param onComplete a title completion chosen by a pointer or a finger.
 * @param onPointerTravel the pointer moved over the keyboard by this many dp (for the presentation's arbiter, §7).
 * @param prompts what the controller's buttons do here, in its own terms, or null without a controller in hand.
 * @param fieldShown whether the field being typed into is in sight above the keyboard: then the keyboard does not repeat it
 *   (CACHY-005, the owner's brief: Search's own field already shows what is typed), keeping only its words for a screen reader.
 */
@Composable
fun RefluxKeyboard(
    session: KeyboardSession,
    onKey: (KeyboardKey) -> Unit,
    prompts: ControllerFamily?,
    modifier: Modifier = Modifier,
    onComplete: (Int) -> Unit = {},
    onPointerTravel: (Float) -> Unit = {},
    onPanelClick: () -> Unit = {},
    fieldShown: Boolean = false,
    /** Told the panel's top edge, in root coordinates (px), as it is laid out. */
    panelTop: (Float) -> Unit = {},
) {
    val layout = LocalLayout.current
    val shown = session.layout
    val controller = session.mode == KeyboardMode.CONTROLLER
    val pin = session.kind == InputKind.PIN
    val tv = layout.formFactor == FormFactor.TV
    val phone = layout.formFactor == FormFactor.PHONE
    // CACHY-005 (the owner's brief, 2026-11-24): a compact keyboard, as an Xbox's is, that leaves the page behind it in sight.
    // Keys are still comfortable targets for a finger on a phone; elsewhere they are sized to be read and chosen.
    val keyHeight = when {
        pin -> if (tv) 38.dp else 44.dp
        phone -> 44.dp
        tv -> 36.dp
        else -> 40.dp
    }
    // A key unit: the controller's grid keys; a desk keyboard is a desk keyboard's proportions (u ≈ 40 dp). The PIN pad is
    // sized by its own design, three keys across (CACHY-006), never a share of a full keyboard's width.
    val maxUnit = when {
        pin -> if (tv) 60.dp else if (phone) 76.dp else 68.dp
        !controller -> 42.dp
        tv -> 50.dp
        else -> 56.dp
    }
    val travel by rememberUpdatedState(onPointerTravel)
    val panelClick by rememberUpdatedState(onPanelClick)
    val density = LocalDensity.current
    val pad = 10.dp
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
    // What each button does is said on the key it presses, as on an Xbox's keyboard (B2-013): no row of hints beneath.
    // As for the hand that held the controller last: a press by another hand moves no key from under itself.
    var said by remember { mutableStateOf(prompts) }
    if (prompts != null) said = prompts
    val keys = keySizes(session, (maxWidth - pad * 2), maxHeight, maxUnit, keyHeight, (said ?: ControllerFamily.GENERIC).takeIf { !phone })
    val unit = keys.unit
    // The panel is as wide as its keys: no margins of empty glass beside them.
    val content = unit * shown.width
    val panelWidth by animateDpAsState(minOf(content + pad * 2, maxWidth), if (LocalAccessibility.current.reduceMotion) tween(0) else spring(dampingRatio = 0.9f, stiffness = 500f))
    Column(
        Modifier.width(panelWidth)
            .onGloballyPositioned { panelTop(it.boundsInRoot().top) }
            .glass(MaterialRole.MODAL, panelShape(pad)).absorbsPointer()
            .pane("Keyboard, ${session.label}")
            .pointerInput(Unit) {
                // Pointer travel over the keyboard, for switching presentations only after a deliberate move (§7).
                awaitPointerEventScope {
                    // Travel is measured from the last position seen here: a hovering mouse's move events report no change of
                    // their own (positionChange() was always zero, so moving the mouse never showed the desk keyboard).
                    var last: androidx.compose.ui.geometry.Offset? = null
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull() ?: continue
                        if (change.type != androidx.compose.ui.input.pointer.PointerType.Mouse) continue
                        // A click anywhere on the panel is the pointer's: its keyboard is shown, on the release, so a key's own click
                        // (handled by the key in this same event) types the key it was pressed on before anything moves.
                        if (event.type == PointerEventType.Release) { panelClick(); continue }
                        if (event.type == PointerEventType.Exit) { last = null; continue }
                        if (event.type != PointerEventType.Move && event.type != PointerEventType.Enter) continue
                        val from = last
                        last = change.position
                        if (from == null) continue
                        val moved = change.position - from
                        travel((abs(moved.x) + abs(moved.y)) / density.density)
                    }
                }
            }
            .padding(pad),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.fillMaxWidth()) {
            Preview(session, drawn = !fieldShown)
            shown.note?.let { note ->
                Text(note, Modifier.align(Alignment.TopEnd).padding(8.dp).semantics { testTag = "keyboard-note" }, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
            }
        }
        if (session.completions.isNotEmpty()) Completions(session, onComplete)
        val onKeys = controller && keys.buttons
        androidx.compose.runtime.CompositionLocalProvider(
            LocalDensity provides Density(density.density, keys.textScale),
            LocalKeyGlyphs provides keyGlyphs(keyHeight, LocalTypography.current.bodyStrong),
        ) {
            KeyField(session, shown, unit, keys.height, prompts.takeIf { onKeys }, onKey)
        }
        // A phone's keys have no room for them, nor have any with the largest text, and the PIN pad has no key that closes it:
        // said beneath.
        // Their place is kept when the hand changes: a press that made them go would move the keys from under itself.
        var keepsPlace by remember { mutableStateOf(false) }
        var named by remember { mutableStateOf(onKeys) }
        if (prompts != null) {
            named = onKeys
            keepsPlace = !onKeys || pin
        }
        val family = said
        if (family != null && keepsPlace) {
            val list = buildList {
                add(InputMapping.cancelButton(family) to "Close")
                if (!named) {
                    add(GamepadButton.FACE_WEST to "Erase")
                    if (!pin) {
                        add(GamepadButton.FACE_NORTH to "Space")
                        add(GamepadButton.STICK_LEFT to "Shift")
                        add(GamepadButton.TRIGGER_LEFT to if (session.page == KeyboardPage.LETTERS) "&123" else "ABC")
                    }
                    add(GamepadButton.START to if (pin) "Done" else "Enter")
                }
            }
            val perRow = maxOf(1, ((panelWidth - pad * 2) / (HINT_WIDTH * density.fontScale.coerceAtLeast(1f))).toInt())
            Column(Modifier.fillMaxWidth().padding(top = 2.dp).graphicsLayer { alpha = if (prompts == null) 0f else 1f }.then(if (prompts == null) Modifier.clearAndSetSemantics { } else Modifier), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                list.chunked(perRow).forEach { row -> ButtonPrompts(row, family, floating = false) }
            }
        }
    }
    }
}

/** The keys' sizes with the system's text size: [unit] wide, [height] high, with [buttons] on them or not, saying what they say at [textScale]. */
private class KeySizes(val unit: Dp, val height: Dp, val buttons: Boolean, val textScale: Float)

/**
 * Keys that hold what they say at the system's text size (B-111). They grow with it, as wide as the window and as high as the
 * page behind can spare; where that is not enough for a word beside its button's picture, the buttons are said beneath, as on
 * a phone; and where it is not enough for the words alone, all of them are as large as the keys hold, and never smaller than
 * at the ordinary size. At the ordinary size, or a smaller one, nothing is different.
 */
@Composable
private fun keySizes(session: KeyboardSession, room: Dp, window: Dp, maxUnit: Dp, ordinaryHeight: Dp, buttons: ControllerFamily?): KeySizes {
    val density = LocalDensity.current
    val shown = session.layout
    val scale = density.fontScale
    val ordinary = minOf(room / shown.width, maxUnit)
    if (scale <= 1f) return KeySizes(ordinary, ordinaryHeight, buttons != null, scale)
    val style = LocalTypography.current.bodyStrong
    val measurer = rememberTextMeasurer(0)
    return remember(session.layout, session.page, session.shift, room, window, maxUnit, ordinaryHeight, buttons, density, style) {
        val unit = minOf(room / shown.width, maxUnit * scale)
        val line = with(density) { measurer.measure("Ag", style, density = density).size.height.toDp() }
        // Not past half the window and a little, so that what is typed into stays in sight above.
        val most = (window * 0.58f - KEY_GAP * (shown.height - 1)) / shown.height
        val height = maxOf(ordinaryHeight, minOf(line + 8.dp, most))
        fun width(text: String) = with(density) { measurer.measure(text, style, maxLines = 1, density = density).size.width.toDp() }
        // On either page, so that going to the other moves nothing.
        val pages = if (session.mode == KeyboardMode.CONTROLLER) KeyboardPage.entries.map { dev.reflux.ui.state.KeyboardLayouts.controller(session.kind, it) } else listOf(shown)
        val words = pages.flatMap { it.keys }.distinct().map { placed -> Triple(placed, label(session, placed.key), unit * placed.width - KEY_GAP - 2.dp) }
            .filter { (placed, text) -> text.isNotEmpty() && placed.key != KeyboardKey.Space && placed.key != KeyboardKey.Erase }
            .map { (placed, text, has) -> Triple(placed, width(text), has) }
        val fits = buttons != null && words.all { (placed, needs, has) ->
            val button = buttonOf(session, placed.key, buttons) ?: return@all true
            // The page's key as wide as either of its words, so that going to the other page moves nothing.
            val widest = if (placed.key == KeyboardKey.Page) maxOf(width("&123"), width("ABC")) else needs
            widest + capWidth(button, scale) + CAP_GAP <= has
        }
        val fit = minOf(words.minOf { (_, needs, has) -> has / needs }, (height - 2.dp) / line, 1f)
        KeySizes(unit, height, fits && fit >= 1f, maxOf(1f, scale * fit))
    }
}

/** About how wide a button's picture is, with the word it bears, at [scale]. */
private fun capWidth(button: GamepadButton, scale: Float): Dp = when (button) {
    GamepadButton.FACE_SOUTH, GamepadButton.FACE_EAST, GamepadButton.FACE_WEST, GamepadButton.FACE_NORTH -> 18.dp * scale
    else -> 10.dp + 22.dp * scale
}

/** What a key says: a [character] it types, or a [word] for what it does (Shift, &123, Enter). */
internal class KeyGlyphs(val character: androidx.compose.ui.text.TextStyle, val word: androidx.compose.ui.text.TextStyle)

/**
 * Key glyphs in proportion to the key (B-129): a character [CHARACTER_SHARE] of the key's ordinary height, never larger than the
 * body's strong text, at a medium weight; a key's word [WORD_SHARE] of it, at the strong weight. Before, every key said its
 * glyph in the body's strong text, 15 sp at 600 whatever the key: on a television's 36 dp keys (16.5 sp) that was nearly half
 * the key. Both still grow with the system's text size (B-111): the ordinary height is in dp, the size in sp.
 */
internal fun keyGlyphs(ordinaryKeyHeight: Dp, body: androidx.compose.ui.text.TextStyle): KeyGlyphs {
    val character = minOf(body.fontSize.value, ordinaryKeyHeight.value * CHARACTER_SHARE).sp
    val word = minOf(body.fontSize.value, ordinaryKeyHeight.value * WORD_SHARE).sp
    return KeyGlyphs(
        body.copy(fontSize = character, lineHeight = character * 1.3f, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium),
        body.copy(fontSize = word, lineHeight = word * 1.3f),
    )
}

internal const val CHARACTER_SHARE = 0.36f
internal const val WORD_SHARE = 0.33f

private val LocalKeyGlyphs = androidx.compose.runtime.staticCompositionLocalOf { keyGlyphs(40.dp, androidx.compose.ui.text.TextStyle(fontSize = 15.sp)) }

/** Between a button's picture and what its key says. */
private val CAP_GAP = 7.dp

/** About how wide one button hint is ("X Erase"), for wrapping them in a narrow panel. */
private val HINT_WIDTH = 92.dp

/** The button that presses [key] from anywhere on the keyboard, in the hands of [family]; null for a key that has none. */
private fun buttonOf(session: KeyboardSession, key: KeyboardKey, family: ControllerFamily): GamepadButton? {
    val pin = session.kind == InputKind.PIN
    return when (key) {
        KeyboardKey.Erase -> GamepadButton.FACE_WEST
        KeyboardKey.Space -> GamepadButton.FACE_NORTH
        // As an Xbox's keyboard (CACHY-005): the left stick's press for capitals, LT for numbers and symbols.
        KeyboardKey.Shift -> GamepadButton.STICK_LEFT.takeUnless { pin }
        KeyboardKey.Page -> GamepadButton.TRIGGER_LEFT.takeUnless { pin }
        KeyboardKey.Done -> GamepadButton.START
        KeyboardKey.Hide -> InputMapping.cancelButton(family)
        else -> null
    }
}

/** The gap between keys. */
private val KEY_GAP = 4.dp

/**
 * Every key of [shown] at its place, [unit] wide and [keyHeight] tall a unit. Keys are composed by identity, so a key
 * keeps its node, its press state and its semantics while it moves to its place in another layout.
 */
@Composable
private fun KeyField(session: KeyboardSession, shown: KeyboardLayout, unit: Dp, keyHeight: Dp, buttons: ControllerFamily?, onKey: (KeyboardKey) -> Unit) {
    val reduce = LocalAccessibility.current.reduceMotion
    // Keys that just left the layout are drawn where they were while they fade out (§8).
    val leaving = remember { mutableStateMapOf<KeyboardKey, PlacedKey>() }
    var last by remember { mutableStateOf(shown) }
    if (last !== shown) {
        last.keys.filter { it.key !in shown }.forEach { leaving[it.key] = it }
        shown.keys.forEach { leaving.remove(it.key) }
        last = shown
    }
    val width by animateDpAsState(unit * shown.width, if (reduce) tween(0) else spring(dampingRatio = 0.9f, stiffness = 500f))
    val height by animateDpAsState(keyHeight * shown.height + KEY_GAP * (shown.height - 1), if (reduce) tween(0) else spring(dampingRatio = 0.9f, stiffness = 500f))
    // Reduced motion: no key travels; the presentation crossfades in 150 ms instead.
    val fade = remember { Animatable(1f) }
    LaunchedEffect(session.mode) {
        if (!reduce) return@LaunchedEffect
        fade.snapTo(0f)
        fade.animateTo(1f, tween(150))
    }
    Box(Modifier.fillMaxWidth()) { Box(Modifier.width(width).height(height).align(Alignment.TopCenter).graphicsLayer { alpha = fade.value }) {
        for (placed in shown.keys) {
            key(placed.key) {
                MovingKey(session, placed, unit, keyHeight, reduce, entering = true, buttons, onKey)
            }
        }
        for ((gone, placed) in leaving.toMap()) {
            key("leaving", gone) {
                MovingKey(session, placed, unit, keyHeight, reduce, entering = false, buttons, onKey)
                LaunchedEffect(Unit) {
                    delay(LEAVE_MS)
                    leaving.remove(gone)
                }
            }
        }
    } }
}

private const val LEAVE_MS = 120L

/** A key moving to [placed]: position and size on one spring, read where the key is placed, so nothing recomposes per frame. */
@Composable
private fun MovingKey(session: KeyboardSession, placed: PlacedKey, unit: Dp, keyHeight: Dp, reduce: Boolean, entering: Boolean, buttons: ControllerFamily?, onKey: (KeyboardKey) -> Unit) {
    val density = LocalDensity.current
    val target = with(density) {
        floatArrayOf(
            (unit * placed.x).toPx(), ((keyHeight + KEY_GAP) * placed.y).toPx(),
            (unit * placed.width - KEY_GAP).toPx(), (keyHeight * placed.height + KEY_GAP * (placed.height - 1)).toPx(),
        )
    }
    val rect = remember { target.map { Animatable(it) } }
    LaunchedEffect(target[0], target[1], target[2], target[3]) {
        rect.forEachIndexed { i, value ->
            launch { if (reduce) value.snapTo(target[i]) else value.animateTo(target[i], spring(dampingRatio = 0.9f, stiffness = 500f)) }
        }
    }
    // Entering keys fade and grow in once their neighbours are under way; leaving ones fade and shrink out at once.
    val presence = remember { Animatable(if (entering) 0f else 1f) }
    LaunchedEffect(entering) {
        if (reduce) presence.snapTo(if (entering) 1f else 0f)
        else if (entering) presence.animateTo(1f, tween(180, delayMillis = if (presence.value == 0f) 120 else 0))
        else presence.animateTo(0f, tween(LEAVE_MS.toInt()))
    }
    // The chosen key is lit for a controller or a remote, which move it; a pointer or a finger presses keys where they are,
    // and leaves none lit behind it (B-051), also where the controller's grid is the only presentation.
    val directional = LocalLayout.current.let { it.modality == dev.reflux.core.input.InputModality.DIRECTIONAL || it.formFactor == FormFactor.TV }
    val lit = directional && session.mode == KeyboardMode.CONTROLLER && session.completion == null && session.chosen == placed.key && entering
    KeyCap(
        session, placed.key, lit,
        Modifier
            .layout { measurable, _ ->
                val w = rect[2].value.toInt().coerceAtLeast(0)
                val h = rect[3].value.toInt().coerceAtLeast(0)
                val p = measurable.measure(Constraints.fixed(w, h))
                layout(w, h) { p.place(rect[0].value.toInt(), rect[1].value.toInt()) }
            }
            .graphicsLayer {
                alpha = presence.value
                val scale = 0.92f + 0.08f * presence.value
                scaleX = scale
                scaleY = scale
            },
        enabled = entering,
        button = buttons?.let { family -> buttonOf(session, placed.key, family)?.let { it to family } },
    ) { onKey(placed.key) }
}

/**
 * The panel's corners, concentric with the keys' (Q1): a key's radius and the panel's padding around it, so the corner keys sit in
 * the curve the same distance from it all the way round, rather than the panel's larger curve leaving a wedge of glass.
 */
private fun panelShape(pad: Dp) = RoundedCornerShape(Radius.SMALL.dp + pad)

/**
 * Title completions (D2): a strip above the keys, divided from them by a hairline; lit only when a controller moved into it.
 * Each title is whole: the strip scrolls sideways when they do not all fit (Q2), and the lit one is brought into sight.
 */
@Composable
private fun Completions(session: KeyboardSession, onComplete: (Int) -> Unit) {
    val scroll = rememberScrollState()
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(scroll).semantics { contentDescription = "Suggestions, ${session.completions.size} titles" },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        session.completions.forEachIndexed { index, title ->
            val lit = session.completion == index
            val interaction = remember { MutableInteractionSource() }
            val hovered by interaction.collectIsHoveredAsState()
            val sight = remember { BringIntoViewRequester() }
            LaunchedEffect(lit) { if (lit) sight.bringIntoView() }
            Box(
                Modifier.bringIntoViewRequester(sight).clip(Shapes.small)
                    .background(if (lit) RefluxColors.contentPrimary else States.layer(if (hovered) 0.14f else 0.08f))
                    .hoverable(interaction)
                    .clickable(interaction, indication = null) { onComplete(index) }
                    .semantics {
                        contentDescription = title
                        role = Role.Button
                        selected = lit
                        testTag = "completion:$title"
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(title, style = LocalTypography.current.bodyStrong, color = if (lit) RefluxColors.background else RefluxColors.contentPrimary, maxLines = 1)
            }
        }
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(RefluxColors.divider).semantics { testTag = "completions-divider" })
    }
}

/**
 * The field's name and its text so far, with the cursor where typing goes. Not [drawn] while the field itself is in sight
 * (CACHY-005): then it is only what a screen reader says, and takes no room.
 */
@Composable
private fun Preview(session: KeyboardSession, drawn: Boolean = true) {
    val text = session.text
    val shown = if (session.secret) "•".repeat(text.length) else text
    val at = session.cursor.coerceIn(0, shown.length)
    val said = Modifier.semantics { contentDescription = if (session.secret) "${session.label}, ${text.length} characters" else "${session.label}, $text"; testTag = "keyboard-text:" + (if (session.secret) shown else text) + "|" + at }
    if (!drawn) {
        Box(said.size(0.dp))
        return
    }
    Column(
        Modifier.fillMaxWidth().clip(Shapes.small).background(States.layer(0.06f)).padding(horizontal = 14.dp, vertical = 8.dp).then(said),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(session.label, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
        Row(Modifier.heightIn(min = 26.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(shown.substring(0, at), style = LocalTypography.current.body, maxLines = 1)
            Box(Modifier.width(2.dp).height(20.dp).background(RefluxColors.contentPrimary))
            Text(shown.substring(at), style = LocalTypography.current.body, maxLines = 1)
        }
    }
}

@Composable
private fun KeyCap(session: KeyboardSession, key: KeyboardKey, chosen: Boolean, modifier: Modifier, enabled: Boolean = true, button: Pair<GamepadButton, ControllerFamily>? = null, onClick: () -> Unit) {
    val name = keyName(session, key)
    val on = (key == KeyboardKey.Shift || key == KeyboardKey.ShiftRight) && session.shift == ShiftState.ONCE ||
        key == KeyboardKey.Caps && session.shift == ShiftState.LOCKED ||
        key == KeyboardKey.Shift && session.mode == KeyboardMode.CONTROLLER && session.shift != ShiftState.OFF
    val shape = Shapes.small
    // A pointer's or a finger's press (B-051): the key sinks a little and brightens while it is down, and for a moment after a
    // click too quick to see, then is itself again. Never a lit key left behind.
    val interaction = remember { MutableInteractionSource() }
    val down by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    LaunchedEffect(hovered) { if (hovered) session.hovering(key) }
    var flash by remember { mutableIntStateOf(0) }
    var flashing by remember { mutableStateOf(false) }
    LaunchedEffect(flash) {
        if (flash == 0) return@LaunchedEffect
        flashing = true
        delay(KEY_FLASH_MS)
        flashing = false
    }
    val pressed = !chosen && (down || flashing)
    // With motion reduced it only brightens: it is seen to be pressed, and nothing moves (N5).
    val sink by animateFloatAsState(if (pressed && !LocalAccessibility.current.reduceMotion) 0.93f else 1f, tween(if (pressed) 60 else 140))
    val tone by animateFloatAsState(
        when {
            pressed -> 0.26f
            on -> 0.22f
            hovered && !chosen -> 0.13f
            else -> 0.08f
        },
        tween(if (pressed) 60 else 160),
    )
    // The chosen key comes up a little as it is lit, quickly enough for a held direction.
    val raised by animateFloatAsState(if (chosen) 1f else 0f, if (LocalAccessibility.current.reduceMotion) tween(0) else tween(90))
    Box(
        modifier.graphicsLayer { val by = sink * (1f + 0.04f * raised); scaleX *= by; scaleY *= by }.clip(shape)
            .background(if (chosen) RefluxColors.contentPrimary else States.layer(tone))
            .then(if (key == KeyboardKey.Shift && session.mode == KeyboardMode.CONTROLLER && session.shift == ShiftState.LOCKED) Modifier.border(2.dp, RefluxColors.contentPrimary, shape) else Modifier)
            .hoverable(interaction, enabled)
            .clickable(interaction, indication = null, enabled = enabled) {
                flash++
                onClick()
            }
            .semantics {
                contentDescription = name
                role = Role.Button
                selected = chosen
                testTag = "key:" + name
            },
        contentAlignment = Alignment.Center,
    ) {
        val tint = if (chosen) RefluxColors.background else RefluxColors.contentPrimary
        Row(horizontalArrangement = Arrangement.spacedBy(CAP_GAP), verticalAlignment = Alignment.CenterVertically) {
        // Never said by a screen reader: what the key is called is, and its button is the sighted hand's.
        button?.let { (which, family) -> ButtonCap(which, family, Modifier.clearAndSetSemantics { }, ink = tint) }
        when (key) {
            KeyboardKey.CursorBack -> Icon(Icon.BACK, size = 18.dp, tint = tint)
            KeyboardKey.CursorForward -> Icon(Icon.CHEVRON_RIGHT, size = 18.dp, tint = tint)
            // The conventional erase glyph, drawn: a key pointing left with a cross in it, never mistaken for the cursor's arrow.
            KeyboardKey.Erase -> BackspaceGlyph(tint)
            // A spacebar is a long bar, as on a physical keyboard; its name stays "Space" for a screen reader.
            KeyboardKey.Space -> Box(Modifier.width(36.dp).height(3.dp).clip(Shapes.small).background(tint.copy(alpha = 0.8f)))
            else -> Text(label(session, key), style = if (key is KeyboardKey.Type) LocalKeyGlyphs.current.character else LocalKeyGlyphs.current.word, color = tint, maxLines = 1)
        }
        }
    }
}

/** The erase key's glyph: a left-pointing key outline with a cross, sized like the cursor icons beside it. */
@Composable
private fun BackspaceGlyph(tint: androidx.compose.ui.graphics.Color) {
    androidx.compose.foundation.Canvas(Modifier.width(24.dp).height(16.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 1.6.dp.toPx()
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.32f, 0f + stroke / 2); lineTo(w - stroke / 2, stroke / 2); lineTo(w - stroke / 2, h - stroke / 2)
            lineTo(w * 0.32f, h - stroke / 2); lineTo(stroke / 2, h / 2); close()
        }
        drawPath(path, tint, style = androidx.compose.ui.graphics.drawscope.Stroke(stroke, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        val cx = w * 0.64f
        val r = h * 0.2f
        drawLine(tint, androidx.compose.ui.geometry.Offset(cx - r, h / 2 - r), androidx.compose.ui.geometry.Offset(cx + r, h / 2 + r), stroke)
        drawLine(tint, androidx.compose.ui.geometry.Offset(cx - r, h / 2 + r), androidx.compose.ui.geometry.Offset(cx + r, h / 2 - r), stroke)
    }
}

/** How long a clicked key stays pressed-looking after a click too quick to see (B-051). */
private const val KEY_FLASH_MS = 110L

/** What a key shows. */
private fun label(session: KeyboardSession, key: KeyboardKey): String = when (key) {
    is KeyboardKey.Type -> session.typed(key)
    KeyboardKey.Shift, KeyboardKey.ShiftRight -> "Shift"
    KeyboardKey.Caps -> "Caps"
    KeyboardKey.Page -> if (session.page == KeyboardPage.LETTERS) "&123" else "ABC"
    KeyboardKey.Space -> "Space"
    KeyboardKey.Erase -> if (session.mode == KeyboardMode.POINTER) "Backspace" else "Erase"
    KeyboardKey.Clear -> "Clear"
    KeyboardKey.CursorBack, KeyboardKey.CursorForward -> ""
    KeyboardKey.Done -> if (session.kind == InputKind.PIN) "Done" else "Enter"
    KeyboardKey.Hide -> if (session.mode == KeyboardMode.POINTER) "Hide" else "Close"
    KeyboardKey.Tab -> "Tab"
}

/** What a key is called to a screen reader, and in tests: the same in both presentations, so a key is one key. */
internal fun keyName(session: KeyboardSession, key: KeyboardKey): String = when (key) {
    is KeyboardKey.Type -> session.typed(key)
    KeyboardKey.Shift -> when (session.shift) {
        ShiftState.OFF -> "Shift"
        ShiftState.ONCE -> "Shift, on for the next letter"
        ShiftState.LOCKED -> "Shift, capitals on"
    }
    KeyboardKey.ShiftRight -> if (session.shift == ShiftState.ONCE) "Right Shift, on for the next letter" else "Right Shift"
    KeyboardKey.Caps -> if (session.shift == ShiftState.LOCKED) "Caps Lock, on" else "Caps Lock"
    KeyboardKey.Page -> if (session.page == KeyboardPage.LETTERS) "Symbols" else "Letters"
    KeyboardKey.Space -> "Space"
    KeyboardKey.Erase -> "Erase"
    KeyboardKey.Clear -> "Clear"
    KeyboardKey.CursorBack -> "Cursor back"
    KeyboardKey.CursorForward -> "Cursor forward"
    KeyboardKey.Done -> if (session.kind == InputKind.PIN) "Done" else "Enter"
    KeyboardKey.Hide -> if (session.mode == KeyboardMode.POINTER) "Hide keyboard" else "Close keyboard"
    KeyboardKey.Tab -> if (session.kind == InputKind.SEARCH) "Tab, take the suggestion" else "Tab, next field"
}
