package dev.reflux.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import dev.reflux.design.MaterialRole
import dev.reflux.design.Motion
import dev.reflux.design.Radius
import dev.reflux.ui.LocalSystemBars
import dev.reflux.ui.components.absorbsPointer
import dev.reflux.ui.components.focusPanel
import dev.reflux.ui.components.growsFrom
import dev.reflux.ui.components.pane
import dev.reflux.ui.state.AppState
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.glass
import dev.reflux.ui.theme.tween
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Tags the handle a finger pulls a sheet down by. */
internal const val SHEET_HANDLE = "sheet-handle"

/**
 * The one frame of every choice made over a page (UX-26): sorting and filtering, a show's seasons, what can be done about an
 * episode, a work's artwork. Its form is the window's ([ViewPanelForm.of]): a sheet from the bottom edge of a phone, over the
 * navigation, that a finger pulls down to close; a panel down the side of a tablet on its side and of a television; a menu
 * beneath its button on a desktop. Back (with the gesture's preview on a phone), a tap outside it and a screen reader's dismiss
 * close it; while it is open, focus stays inside it.
 *
 * @param anchor what opened it: a menu is placed beneath it, and a sheet rises from beneath it.
 * @param isOpen false while it is on its way out: taps then reach the page beneath, and focus is no longer held in it.
 * @param motion how it comes and goes in each form, from the caller's visibility.
 * @param menuWidth its width as a menu, or in the middle of the window.
 * @param asks it is a question to be answered first: in the middle of the window wherever it is not a sheet.
 */
@Composable
internal fun ChoiceSheet(
    app: AppState,
    title: String,
    onClose: () -> Unit,
    anchor: Rect?,
    tag: String,
    motion: @Composable (ViewPanelForm) -> Modifier,
    menuWidth: Dp = 300.dp,
    isOpen: () -> Boolean = { true },
    spacing: Dp = 12.dp,
    asks: Boolean = false,
    content: @Composable ColumnScope.(ViewPanelForm) -> Unit,
) {
    val layout = LocalLayout.current
    val bars = LocalSystemBars.current
    val open = isOpen()
    BoxWithConstraints(
        // A tap outside closes it and goes no further; on its way out, the page beneath takes taps again.
        Modifier.fillMaxSize().then(if (open) Modifier.pointerInput(onClose) { detectTapGestures { onClose() } } else Modifier),
    ) {
        val form = ViewPanelForm.of(layout.formFactor, layout.navigation, wide = maxWidth > maxHeight).let { if (asks && it != ViewPanelForm.SHEET) ViewPanelForm.DIALOG else it }
        // The page is seen to change behind it, so it is dimmed only where the sheet takes part of a small screen.
        if (form == ViewPanelForm.SHEET || form == ViewPanelForm.DIALOG) Box(Modifier.fillMaxSize().background(RefluxColors.background.copy(alpha = if (asks) 0.72f else 0.5f)))
        val density = LocalDensity.current
        val place = when (form) {
            ViewPanelForm.SHEET -> Modifier.align(Alignment.BottomCenter).fillMaxWidth().heightIn(max = maxHeight * 0.78f)
            ViewPanelForm.SIDE, ViewPanelForm.STEPS -> Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(minOf(if (form == ViewPanelForm.STEPS) 380.dp else 360.dp, maxWidth * 0.6f))
            ViewPanelForm.DIALOG -> Modifier.align(Alignment.Center).width(minOf(menuWidth * density.fontScale.coerceIn(1f, 1.4f), maxWidth - 48.dp)).heightIn(max = maxHeight - 48.dp)
            ViewPanelForm.MENU -> with(density) {
                val width = menuWidth.coerceAtMost(maxWidth - 32.dp)
                val left = (anchor?.left?.toDp() ?: 0.dp).coerceIn(8.dp, (maxWidth - width - 16.dp).coerceAtLeast(8.dp))
                val room = MenuRoom((anchor?.top ?: 96.dp.toPx()).roundToInt(), (anchor?.bottom ?: 96.dp.toPx()).roundToInt(), maxHeight.roundToPx(), 8.dp.roundToPx(), 16.dp.roundToPx())
                Modifier.layout { measurable, constraints ->
                    val menu = measurable.measure(Constraints(minWidth = width.roundToPx(), maxWidth = width.roundToPx(), maxHeight = room.tallest(MENU_LEAST.roundToPx())))
                    layout(constraints.maxWidth, constraints.maxHeight) { menu.place(left.roundToPx(), room.top(menu.height)) }
                }
            }
        }
        val shape = when (form) {
            ViewPanelForm.SHEET -> RoundedCornerShape(topStart = Radius.XLARGE.dp, topEnd = Radius.XLARGE.dp)
            ViewPanelForm.SIDE, ViewPanelForm.STEPS -> RoundedCornerShape(topStart = Radius.XLARGE.dp, bottomStart = Radius.XLARGE.dp)
            ViewPanelForm.MENU -> Shapes.large
            ViewPanelForm.DIALOG -> Shapes.xlarge
        }
        val inner = when (form) {
            ViewPanelForm.SHEET -> Modifier.padding(start = bars.start, end = bars.end, bottom = bars.bottom)
            ViewPanelForm.SIDE -> Modifier.padding(top = bars.top, bottom = bars.bottom, end = bars.end)
            ViewPanelForm.STEPS -> Modifier.padding(top = 20.dp, bottom = 20.dp, end = layout.safeMarginDp.dp / 2)
            ViewPanelForm.MENU -> Modifier
            ViewPanelForm.DIALOG -> Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        }
        val pull = if (form == ViewPanelForm.SHEET) rememberSheetPull(open, onClose) else null
        // A menu grows from the button that opened it, and a sheet rises from beneath it; a side panel comes from its edge (UX-11).
        val grows = if (form == ViewPanelForm.MENU || form == ViewPanelForm.SHEET) Modifier.growsFrom(anchor, bottomAnchored = form == ViewPanelForm.SHEET) else Modifier
        Column(
            motion(form).then(place).then(pull?.follows(app) ?: Modifier).then(pull?.drags() ?: Modifier).then(grows).testTag(tag).glass(MaterialRole.MODAL, shape).absorbsPointer()
                .pane(title, onClose)
                .focusPanel(isOpen)
                .then(inner).padding(horizontal = 18.dp, vertical = if (pull != null) 0.dp else 16.dp).then(if (pull != null) Modifier.padding(bottom = 16.dp) else Modifier),
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            if (pull != null) Handle()
            content(form)
        }
    }
}

/** The least height a menu is given where neither side of its button has as much: it lies over the button then, whole and scrolling. */
private val MENU_LEAST = 360.dp

/**
 * Where a menu goes in a window [height] pixels tall whose button is from [above] to [below] (B-312): beneath the button; where it does not
 * fit there, over it; and where it fits on neither side, as near beneath as the window's edge lets it. [gap] is what is left to the
 * button, [edge] to the window's top and bottom.
 */
internal class MenuRoom(private val above: Int, private val below: Int, private val height: Int, private val gap: Int, private val edge: Int) {
    private val under get() = height - edge - (below + gap)
    private val over get() = above - gap - edge

    /** How tall the menu may be: the larger side, or [least] where that is more, and never more than the window. What is longer scrolls. */
    fun tallest(least: Int): Int = maxOf(under, over, least).coerceAtMost(height - edge * 2).coerceAtLeast(0)

    /** The top of a menu [size] tall. */
    fun top(size: Int): Int = when {
        size <= under -> maxOf(below + gap, edge)
        size <= over -> minOf(above - gap, height - edge) - size
        else -> (height - edge - size).coerceAtLeast(edge)
    }
}

/** The handle at the top of a sheet: what says it can be pulled, and where a finger takes it. Not one more thing to a screen reader. */
@Composable
private fun Handle() {
    Box(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp).testTag(SHEET_HANDLE).clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        Box(Modifier.size(width = 32.dp, height = 4.dp).background(RefluxColors.contentTertiary, RoundedCornerShape(2.dp)))
    }
}

/**
 * How far a finger has pulled a sheet down, and what letting go does: past a quarter of its height, or flung down, it closes;
 * otherwise it goes back up. A list in it that is at its top hands a pull on to the sheet, and takes it back as it rises.
 */
private class SheetPull(private val offset: Animatable<Float, *>, private val scope: kotlinx.coroutines.CoroutineScope, private val close: () -> Unit, private val fling: Float) {
    var height by mutableFloatStateOf(0f)

    fun by(delta: Float) {
        scope.launch { offset.snapTo((offset.value + delta).coerceAtLeast(0f)) }
    }

    fun settle(velocity: Float) {
        if (offset.value > 0f && (offset.value > height / 4f || velocity > fling)) {
            close()
        } else {
            scope.launch { offset.animateTo(0f, Motion.sheetEnter.tween()) }
        }
    }

    val pulled: Float get() = offset.value

    /** Where the sheet is, pulled, and the preview of a Back gesture: it gives way towards the bottom edge (Material's predictive back). */
    fun follows(app: AppState): Modifier = Modifier
        .onSizeChanged { height = it.height.toFloat() }
        .offset { IntOffset(0, offset.value.roundToInt()) }
        .graphicsLayer {
            // As far as anything appears from (Motion.APPEAR) at the gesture's end, never smaller.
            val shrink = 1f - (1f - Motion.APPEAR) * (app.backPreview ?: 0f)
            scaleX = shrink
            scaleY = shrink
            transformOrigin = TransformOrigin(0.5f, 1f)
        }
        .nestedScroll(connection)

    @Composable
    fun drags(): Modifier {
        val state = rememberDraggableState { by(it) }
        return Modifier.draggable(state, Orientation.Vertical, onDragStopped = { settle(it) })
    }

    private val connection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            // Pulled down and now pushed up: the sheet rises before the list moves.
            if (source != NestedScrollSource.UserInput || available.y >= 0f || offset.value <= 0f) return Offset.Zero
            val taken = maxOf(available.y, -offset.value)
            by(taken)
            return Offset(0f, taken)
        }

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            // The list is at its top and the finger goes on down: the sheet follows it.
            if (source != NestedScrollSource.UserInput || available.y <= 0f) return Offset.Zero
            by(available.y)
            return Offset(0f, available.y)
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            if (offset.value <= 0f) return Velocity.Zero
            settle(available.y)
            return available
        }
    }
}

@Composable
private fun rememberSheetPull(open: Boolean, onClose: () -> Unit): SheetPull {
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }
    val fling = with(LocalDensity.current) { 1_000.dp.toPx() }
    val pull = remember(onClose, fling) { SheetPull(offset, scope, onClose, fling) }
    // Opened again on its way out after a pull: it comes back up whole.
    LaunchedEffect(open) { if (open && offset.value > 0f) offset.animateTo(0f, Motion.sheetEnter.tween()) }
    return pull
}
