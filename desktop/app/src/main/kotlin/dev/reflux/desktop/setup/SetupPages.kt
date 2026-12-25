package dev.reflux.desktop.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.RefluxLockup
import dev.reflux.ui.components.RefluxMark

internal enum class SetupPage { WELCOME, FOLDER, INSTALLING }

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
    /** Said at the top of every page while Setup is only a picture of itself. */
    val prototype: Boolean = false,
)

internal class SetupActions(
    val goOn: () -> Unit = {},
    val back: () -> Unit = {},
    val cancel: () -> Unit = {},
    val browse: () -> Unit = {},
    val folder: (String) -> Unit = {},
    val inMenu: (Boolean) -> Unit = {},
    val onDesktop: (Boolean) -> Unit = {},
)

private val PAGE_WIDTH = 745.dp
private val PAGE_HEIGHT = 540.dp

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
                        Key.Enter, Key.NumPadEnter -> { actions.goOn(); true }
                        Key.Escape -> { actions.cancel(); true }
                        else -> false
                    }
                }
                .focusRequester(whole).focusable()
                .pointerInput(Unit) {
                    awaitPointerEventScope { while (true) if (awaitPointerEvent(PointerEventPass.Initial).type == PointerEventType.Press) keyboard = false }
                }
                .light(view.page == SetupPage.WELCOME),
            Alignment.Center,
        ) {
            val room = Room(maxWidth, maxHeight)
            if (view.page == SetupPage.WELCOME && !room.narrow && !room.low) {
                Box(Modifier.widthIn(max = PAGE_WIDTH).heightIn(max = PAGE_HEIGHT).fillMaxSize()) {
                    RefluxMark(Modifier.align(Alignment.TopEnd).offset(x = (-45).dp, y = 118.dp), size = 244.dp, color = SetupLook.primary)
                }
            }
            Column(Modifier.widthIn(max = PAGE_WIDTH).heightIn(max = room.height).fillMaxSize()) {
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().padding(bottom = if (room.low || room.narrow) 10.dp else 0.dp)) {
                    val whole = maxHeight
                    Column(Modifier.verticalScroll(rememberScrollState()).heightIn(min = whole).fillMaxWidth().padding(horizontal = room.margin)) {
                        Spacer(Modifier.height(room.top))
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                            RefluxLockup(height = 30.dp, color = SetupLook.primary)
                            if (view.prototype) Words("Prototype. Nothing is installed.", 9, SetupLook.tertiary, Modifier.padding(start = 16.dp))
                        }
                        when (view.page) {
                            SetupPage.WELCOME -> Welcome(view, room)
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
    LaunchedEffect(view.page) {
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

@Composable
private fun ColumnScope.Welcome(view: SetupView, room: Room) {
    Spacer(Modifier.height(room.lead(150.dp)))
    Words("Your media,\nplayed well.", 30, SetupLook.primary, Modifier.semantics { heading() }, strong = true)
    Spacer(Modifier.height(16.dp))
    Words("Films and shows from your folders, network shares, Jellyfin and Plex, in one library. No account needed.", 11, SetupLook.secondary, Modifier.widthIn(max = 344.dp))
    Footnote("${view.version}  ·  Free software, GPL-3.0-or-later")
}

@Composable
private fun ColumnScope.Folder(view: SetupView, actions: SetupActions, room: Room, start: Modifier) {
    Spacer(Modifier.height(room.lead(122.dp)))
    Words("Install Reflux", 22, SetupLook.primary, Modifier.semantics { heading() }, strong = true)
    Spacer(Modifier.height(11.dp))
    Words("Folder", 10, SetupLook.secondary, strong = true)
    Spacer(Modifier.height(8.dp))
    if (room.narrow) {
        SetupField(view.folder, actions.folder, "Folder", start.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        SetupButton("Browse", actions.browse, Modifier.offset(x = (-3).dp))
    } else Row(verticalAlignment = Alignment.CenterVertically) {
        SetupField(view.folder, actions.folder, "Folder", start.weight(1f))
        Spacer(Modifier.width(2.dp))
        SetupButton("Browse", actions.browse, Modifier.offset(x = 3.dp).widthIn(min = 125.dp))
    }
    Spacer(Modifier.height(7.dp))
    Words(view.space, 9, SetupLook.tertiary)
    Spacer(Modifier.height(30.dp))
    SetupSwitch("Add to the applications menu", view.inMenu, actions.inMenu)
    Spacer(Modifier.height(2.dp))
    if (view.desktopHasIcons) SetupSwitch("Add a desktop shortcut", view.onDesktop, actions.onDesktop)
    Footnote("For you only, with no password. Your library is kept apart, in ${view.library}.")
}

@Composable
private fun ColumnScope.Installing(view: SetupView, room: Room) {
    Spacer(Modifier.height(room.lead(150.dp)))
    Words("Installing Reflux", 30, SetupLook.primary, Modifier.semantics { heading() }, strong = true)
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
private fun ColumnScope.Footnote(text: String) {
    Spacer(Modifier.height(16.dp))
    Spacer(Modifier.weight(1f))
    Words(text, 9, SetupLook.tertiary)
    Spacer(Modifier.height(38.dp))
}

/** One row from the left, under the text: what the page is for first. */
@Composable
private fun Buttons(view: SetupView, actions: SetupActions, first: FocusRequester, modifier: Modifier) {
    FlowRow(modifier, Arrangement.spacedBy(4.dp), Arrangement.spacedBy(4.dp)) {
        val lead = Modifier.focusRequester(first)
        when (view.page) {
            SetupPage.WELCOME -> SetupButton("Continue", actions.goOn, lead, main = true)
            SetupPage.FOLDER -> {
                SetupButton("Install", actions.goOn, main = true)
                SetupButton("Back", actions.back)
            }
            SetupPage.INSTALLING -> {}
        }
        SetupButton("Cancel", actions.cancel, if (view.page == SetupPage.INSTALLING) lead else Modifier)
    }
}
