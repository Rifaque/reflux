package dev.reflux.desktop.setup

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.RefluxLockup
import dev.reflux.ui.components.RefluxMark
import kotlinx.coroutines.launch

/** [SAYS] is any page that is a sentence and its buttons; [WORKING] one with nothing to press yet. */
internal enum class SetupPage { WELCOME, FOLDER, INSTALLING, READY, SAYS, WORKING }

/** The row of buttons, by what each is for; none where it is null. [leaveFirst] where going away is what most people want. */
internal data class SetupButtons(
    val main: String? = null, val other: String? = null, val leave: String? = "Cancel", val leaveFirst: Boolean = false,
    /** What else can be done from this page, between the main one and going away. */
    val also: List<String> = emptyList(),
)

/** What the pages show. They know nothing of files: whoever holds this decides, and is told of each choice through [SetupActions]. */
internal data class SetupView(
    val page: SetupPage = SetupPage.WELCOME,
    val version: String,
    val folder: String,
    val space: String,
    val library: String,
    val inMenu: Boolean = true,
    val onDesktop: Boolean = false,
    /** Whether this desktop shows files on itself at all; without it the switch would do nothing. */
    val desktopHasIcons: Boolean = true,
    val step: String = "",
    val done: Float = 0f,
    /** The package manager that can install Reflux for everyone here, or null where that is not offered; and whether it was chosen. */
    val manager: String? = null,
    val everyone: Boolean = false,
    val title: String = "Your media,\nplayed well.",
    val words: String = "",
    /** Small print at the foot of the page, instead of what stands there by itself. */
    val small: String? = null,
    /** A command to read and to copy. */
    val command: String? = null,
    /** Why the folder written cannot be used. */
    val problem: String? = null,
    val buttons: SetupButtons = SetupButtons(main = "Continue"),
    /** Counts the pages shown, so that two of one kind are two. */
    val turn: Int = 0,
)

internal data class SetupActions(
    val goOn: () -> Unit = {},
    val back: () -> Unit = {},
    val also: (Int) -> Unit = {},
    val cancel: () -> Unit = {},
    val browse: () -> Unit = {},
    val folder: (String) -> Unit = {},
    val inMenu: (Boolean) -> Unit = {},
    val onDesktop: (Boolean) -> Unit = {},
    val everyone: (Boolean) -> Unit = {},
    val copyCommand: () -> Unit = {},
)

internal val PAGE_WIDTH = 745.dp
internal val PAGE_HEIGHT = 540.dp

/** The page's shape in the window it has: its own measures at 745 x 540 and above, in the middle; less than that, it gives way. */
private class Room(width: Dp, height: Dp) {
    val margin = if (width < 560.dp) 24.dp else 56.dp
    val narrow = width < 640.dp
    val low = height < 460.dp

    /** From the top of the page to its first words: 150, or 122 for the folder's page. */
    fun lead(at: Dp) = if (low) 24.dp else at - 76.dp
    val top = if (low) 24.dp else 46.dp

    /** As high as the page grows: narrow, its words need more lines. */
    val height = if (narrow) 680.dp else PAGE_HEIGHT
}

@Composable
internal fun SetupScreen(view: SetupView, actions: SetupActions, modifier: Modifier = Modifier) {
    var keyboard by remember { mutableStateOf(false) }
    val first = remember { FocusRequester() }
    val whole = remember { FocusRequester() }
    val scroll = remember(view.turn) { ScrollState(0) }
    val moves = rememberCoroutineScope()
    val step = with(LocalDensity.current) { 80.dp.toPx() }
    CompositionLocalProvider(LocalKeyboardUsed provides keyboard) {
        BoxWithConstraints(
            modifier.fillMaxSize().background(SetupLook.page)
                .onPreviewKeyEvent {
                    keyboard = keyboard || it.type == KeyEventType.KeyDown
                    false
                }
                // What no control on the page took: Enter goes on and Escape goes away, wherever the focus is.
                .onKeyEvent {
                    if (it.type != KeyEventType.KeyDown) return@onKeyEvent false
                    when (it.key) {
                        // What a low window cuts off is reached as in any page of text.
                        Key.PageDown, Key.DirectionDown -> scroll.canScrollForward.also { more -> if (more) moves.launch { scroll.animateScrollBy(step) } }
                        Key.PageUp, Key.DirectionUp -> scroll.canScrollBackward.also { more -> if (more) moves.launch { scroll.animateScrollBy(-step) } }
                        Key.Enter, Key.NumPadEnter -> { if (view.buttons.leaveFirst) actions.cancel() else actions.goOn(); true }
                        Key.Escape -> { actions.cancel(); true }
                        else -> false
                    }
                }
                .focusRequester(whole).focusable()
                .pointerInput(Unit) {
                    awaitPointerEventScope { while (true) if (awaitPointerEvent(PointerEventPass.Initial).type == PointerEventType.Press) keyboard = false }
                }
                .light(view.marked),
            Alignment.Center,
        ) {
            val room = Room(maxWidth, maxHeight)
            if (view.marked && !room.narrow && !room.low) {
                Box(Modifier.widthIn(max = PAGE_WIDTH).heightIn(max = PAGE_HEIGHT).fillMaxSize()) {
                    RefluxMark(Modifier.align(Alignment.TopEnd).offset(x = (-45).dp, y = 118.dp), size = 244.dp, color = SetupLook.primary)
                }
            }
            Column(Modifier.widthIn(max = PAGE_WIDTH).heightIn(max = room.height).fillMaxSize()) {
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(bottom = if (room.low || room.narrow) 10.dp else 0.dp)) {
                    val whole = maxHeight
                    Column(Modifier.verticalScroll(scroll).heightIn(min = whole).fillMaxWidth().padding(horizontal = room.margin)) {
                        Spacer(Modifier.height(room.top))
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                            RefluxLockup(height = 30.dp, color = SetupLook.primary)
                        }
                        when (view.page) {
                            SetupPage.WELCOME, SetupPage.READY, SetupPage.SAYS, SetupPage.WORKING -> Says(view, actions, room)
                            SetupPage.FOLDER -> Folder(view, actions, room, Modifier.focusRequester(first))
                            SetupPage.INSTALLING -> Installing(view, room)
                        }
                    }
                }
                Buttons(view, actions, first, Modifier.padding(start = room.margin - 3.dp, end = room.margin - 3.dp, bottom = if (room.low) 16.dp else 44.dp))
            }
        }
    }
    // A new page starts where the Windows setup does: on its field, or else on what it is for.
    // A button takes no focus until the toolkit has seen a key; the page then has it, so that the first key is heard at all.
    // A frame later, once the button that led here has gone and let go of it.
    LaunchedEffect(view.page, view.turn) {
        withFrameNanos { }
        if (!runCatching { first.requestFocus() }.getOrDefault(false)) whole.requestFocus()
    }
}

/** Graphite light behind the mark, from above it; it follows the page to the middle of a larger window. */
private fun Modifier.light(shown: Boolean) = if (!shown) this else drawBehind {
    val unit = 1.dp.toPx()
    val left = ((size.width - PAGE_WIDTH.toPx()) / 2).coerceAtLeast(0f)
    val top = ((size.height - PAGE_HEIGHT.toPx()) / 2).coerceAtLeast(0f)
    val stops = Array(17) { i -> (i / 16f).let { t -> t to lerp(SetupLook.light, SetupLook.page, t * t * (3 - 2 * t)) } }
    val center = Offset(left + 540 * unit, top + 110 * unit)
    withTransform({ scale(330f / 320f, 1f, center) }) {
        drawCircle(Brush.radialGradient(*stops, center = center, radius = 320 * unit), 320 * unit, center)
    }
}

private val SetupView.marked get() = page == SetupPage.WELCOME || page == SetupPage.READY

@Composable
private fun ColumnScope.Says(view: SetupView, actions: SetupActions, room: Room) {
    Spacer(Modifier.height(room.lead(150.dp)))
    Words(view.title, 30, SetupLook.primary, Modifier.semantics { heading() }, strong = true)
    Spacer(Modifier.height(16.dp))
    // Beside the mark the lines are as long as it leaves room for; without it a little longer.
    Words(view.words, 11, SetupLook.secondary, Modifier.widthIn(max = if (view.marked) 344.dp else 460.dp))
    if (view.command != null) {
        Spacer(Modifier.height(14.dp))
        if (room.narrow) {
            SetupCommandLine(view.command, Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            SetupButton("Copy", actions.copyCommand, Modifier.offset(x = (-3).dp))
        } else Row(verticalAlignment = Alignment.CenterVertically) {
            SetupCommandLine(view.command, Modifier.weight(1f, fill = false))
            Spacer(Modifier.width(2.dp))
            SetupButton("Copy", actions.copyCommand, Modifier.offset(x = 3.dp))
        }
    }
    Footnote(view.small ?: if (view.page == SetupPage.WELCOME) "${view.version}  ·  Free software, GPL-3.0-or-later" else "", if (view.marked) 460.dp else Dp.Unspecified)
}

@Composable
private fun ColumnScope.Folder(view: SetupView, actions: SetupActions, room: Room, start: Modifier) {
    Spacer(Modifier.height(room.lead(122.dp)))
    // For everyone the place is the package's, and is only said.
    val folder = if (view.everyone) SetupPackage.FOLDER else view.folder
    val typed: (String) -> Unit = if (view.everyone) ({}) else actions.folder
    Words("Install Reflux", 22, SetupLook.primary, Modifier.semantics { heading() }, strong = true)
    Spacer(Modifier.height(11.dp))
    Words("Folder", 10, SetupLook.secondary, strong = true)
    Spacer(Modifier.height(8.dp))
    if (room.narrow) {
        SetupField(folder, typed, "Folder", start.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        if (!view.everyone) SetupButton("Browse", actions.browse, Modifier.offset(x = (-3).dp))
    } else Row(verticalAlignment = Alignment.CenterVertically) {
        SetupField(folder, typed, "Folder", start.weight(1f))
        Spacer(Modifier.width(2.dp))
        if (!view.everyone) SetupButton("Browse", actions.browse, Modifier.offset(x = 3.dp).widthIn(min = 125.dp))
    }
    Spacer(Modifier.height(7.dp))
    val said = remember { BringIntoViewRequester() }
    LaunchedEffect(view.problem) {
        if (view.problem == null) return@LaunchedEffect
        withFrameNanos { } // Its place is known once it has been laid out.
        said.bringIntoView()
    }
    if (view.problem != null) Words(view.problem, 9, SetupLook.error, Modifier.bringIntoViewRequester(said)) else Words(view.space, 9, SetupLook.tertiary)
    Spacer(Modifier.height(if (view.manager != null) 22.dp else 30.dp))
    if (view.manager != null) {
        SetupSwitch("Install for everyone on this computer", view.everyone, actions.everyone)
        Spacer(Modifier.height(2.dp))
    }
    if (!view.everyone) {
        SetupSwitch("Add to the applications menu", view.inMenu, actions.inMenu)
        Spacer(Modifier.height(2.dp))
        if (view.desktopHasIcons) SetupSwitch("Add a desktop shortcut", view.onDesktop, actions.onDesktop)
    }
    Footnote(
        if (view.everyone) "${view.manager} installs it in ${SetupPackage.FOLDER}, after your system has asked for your password. Everyone keeps a library of their own."
        else "For you only, with no password. Your library is kept apart, in ${view.library}.",
    )
}

@Composable
private fun ColumnScope.Installing(view: SetupView, room: Room) {
    Spacer(Modifier.height(room.lead(150.dp)))
    Words(view.title, 30, SetupLook.primary, Modifier.semantics { heading() }, strong = true)
    Spacer(Modifier.height(9.dp))
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        Words(view.step, 11, SetupLook.secondary, Modifier.weight(1f))
        Words("${(view.done * 100).toInt()} %", 11, SetupLook.secondary)
    }
    Spacer(Modifier.height(18.dp))
    SetupProgress(view.done)
    Spacer(Modifier.height(24.dp))
}

/** The page's last words, in small print at its foot. */
@Composable
private fun ColumnScope.Footnote(text: String, width: Dp = Dp.Unspecified) {
    Spacer(Modifier.height(16.dp))
    Spacer(Modifier.weight(1f))
    if (text.isNotEmpty()) Words(text, 9, SetupLook.tertiary, Modifier.widthIn(max = width))
    Spacer(Modifier.height(38.dp))
}

/** One row from the left, under the text: what the page is for first. */
@Composable
private fun Buttons(view: SetupView, actions: SetupActions, first: FocusRequester, modifier: Modifier) {
    FlowRow(modifier, Arrangement.spacedBy(4.dp), Arrangement.spacedBy(4.dp)) {
        val shown = view.buttons
        // On the folder's page the field is first.
        val lead = if (view.page == SetupPage.FOLDER) Modifier else Modifier.focusRequester(first)
        if (shown.main != null) SetupButton(shown.main, actions.goOn, if (shown.leaveFirst) Modifier else lead, main = !shown.leaveFirst)
        shown.also.forEachIndexed { at, words -> SetupButton(words, { actions.also(at) }) }
        if (shown.other != null) SetupButton(shown.other, actions.back)
        if (shown.leave != null) SetupButton(shown.leave, actions.cancel, if (shown.leaveFirst || shown.main == null) lead else Modifier, main = shown.leaveFirst)
    }
}
