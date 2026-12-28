package dev.reflux.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LocalPinnableContainer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.reflux.core.input.SemanticAction
import dev.reflux.design.Motion
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.HapticEvent
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.MotionPolicy
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.spring
import dev.reflux.ui.theme.tween
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Items of a page's list that the viewer puts in an order of their own (B-348 to B-350): dragged by a grip with a finger or a pointer,
 * and picked up, moved and put down with the directions, for a remote, a controller and a keyboard. Both end in the same: the keys in
 * their new order, given once, when the item is put down. While it is held the others make room, so its place is always seen.
 */
internal class ArrangeState(private val list: LazyListState, private val scope: CoroutineScope, private val edge: Float) {
    /** The order while an item is held, and after it until the page has read what was kept. */
    private var shown by mutableStateOf<List<String>?>(null)
    private var before: List<String> = emptyList()

    /** What is held. */
    var held by mutableStateOf<String?>(null)
        private set

    /** Whether it is held with the directions and not under a finger or a pointer. */
    var byKeys by mutableStateOf(false)
        private set

    /** Where the top of what is dragged is, in the list. */
    private var top by mutableFloatStateOf(0f)

    /** What was let go, on its way to its place, and how far from it. */
    private var landing by mutableStateOf<String?>(null)
    private val rest = Animatable(0f)
    private var ticking: Job? = null

    internal var onOrder: (List<String>) -> Job? = { null }
    internal var onStep: () -> Unit = {}
    internal var onHeld: () -> Unit = {}

    /** [keys] in the order to draw them. What has come or gone meanwhile counts, and an order that is kept is the page's own again. */
    fun order(keys: List<String>): List<String> {
        val own = shown ?: return keys
        return if (own.size == keys.size && own.toSet() == keys.toSet()) own else keys
    }

    private fun slot(key: String): LazyListItemInfo? = list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }

    /** How far from its place [key] is drawn. */
    fun shift(key: String): Float = when {
        key == held && !byKeys -> slot(key)?.let { top - it.offset } ?: 0f
        key == landing -> rest.value
        else -> 0f
    }

    fun lifted(key: String): Boolean = key == held || key == landing

    /** Whether [key] is moved by the finger or the pointer, and not by the list. */
    fun carried(key: String): Boolean = (key == held && !byKeys) || key == landing

    fun place(key: String): Int = shown?.indexOf(key) ?: -1

    fun drag(key: String, keys: List<String>) {
        if (held != null) putDown()
        val at = slot(key) ?: return
        before = keys
        shown = keys
        landing = null
        top = at.offset.toFloat()
        byKeys = false
        held = key
        onHeld()
    }

    /** How far past where the page goes on by itself the held item is, up (less than 0) or down. */
    private fun past(key: String): Float {
        val size = slot(key)?.size ?: return 0f
        val end = (list.layoutInfo.viewportEndOffset - list.layoutInfo.afterContentPadding).toFloat()
        return when {
            top < edge -> top - edge
            top + size > end - edge -> top + size - (end - edge)
            else -> 0f
        }
    }

    /** Near either end of what is in sight the page goes on under the hand, the faster the nearer, for as long as there is more of it. */
    private fun goOn(key: String) {
        if (ticking?.isActive == true || past(key) == 0f) return
        ticking = scope.launch {
            while (held == key) {
                withFrameNanos { }
                val by = past(key)
                if (by == 0f || list.scrollBy((by * 0.18f).coerceIn(-edge * 0.4f, edge * 0.4f)) == 0f) break
                slot(key)?.let { makeRoom(key, it.size) }
            }
        }
    }

    fun dragged(by: Float) {
        val key = held ?: return
        if (byKeys) return
        top += by
        slot(key)?.let { makeRoom(key, it.size) }
        goOn(key)
    }

    /** Changes places with the neighbour whose middle has been passed; again until none has. */
    private fun makeRoom(key: String, size: Int) {
        val order = shown ?: return
        val seen = list.layoutInfo.visibleItemsInfo.filter { it.key in order }
        // The list has not been laid out in the new order yet: what it says of places is of the last one.
        if (seen.map { it.key } != order.filter { it in seen.map { item -> item.key } }) return
        val at = seen.indexOfFirst { it.key == key }
        if (at < 0) return
        val above = seen.getOrNull(at - 1)
        val under = seen.getOrNull(at + 1)
        when {
            above != null && top < above.offset + above.size / 2f -> swap(key, -1)
            under != null && top + size > under.offset + under.size / 2f -> swap(key, 1)
        }
    }

    private fun swap(key: String, by: Int): Boolean {
        val order = shown ?: return false
        val from = order.indexOf(key)
        val to = from + by
        if (from < 0 || to !in order.indices) return false
        // The list keeps its first item in sight where it is: moved, it would take the page along.
        list.requestScrollToItem(list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset)
        shown = order.toMutableList().apply { add(to, removeAt(from)) }
        onStep()
        return true
    }

    fun pickUp(key: String, keys: List<String>) {
        if (held != null) putDown()
        before = keys
        shown = keys
        landing = null
        byKeys = true
        held = key
        onHeld()
    }

    /** A direction while something is held: one place on, kept in sight. */
    fun step(by: Int) {
        val key = held ?: return
        if (!swap(key, by)) return
        ticking?.cancel()
        ticking = scope.launch {
            repeat(2) { withFrameNanos { } }
            val at = slot(key)
            val end = list.layoutInfo.viewportEndOffset - list.layoutInfo.afterContentPadding
            when {
                at == null -> list.layoutInfo.visibleItemsInfo.firstOrNull { it.key in shown.orEmpty() }?.let { near -> list.scrollToItem((near.index + place(key) - place(near.key as String)).coerceAtLeast(0)) }
                at.offset < at.size -> list.scrollBy((at.offset - at.size).toFloat())
                at.offset + at.size * 2 > end -> list.scrollBy((at.offset + at.size * 2 - end).toFloat())
            }
        }
    }

    /** Lets go: it stays where it is, and the order is kept if it is another. */
    fun putDown() {
        val key = held ?: return
        ticking?.cancel()
        val order = shown.orEmpty()
        if (!byKeys) {
            val from = shift(key)
            landing = key
            scope.launch {
                rest.snapTo(from)
                rest.animateTo(0f, Motion.follow.spring())
                if (landing == key) landing = null
            }
        }
        held = null
        byKeys = false
        if (order == before) { shown = null; return }
        val kept = onOrder(order)
        scope.launch {
            kept?.join()
            // By then the page has read what was kept; if it could not be kept, the page is as it was, and has said so.
            delay(READ_AGAIN_MS)
            if (held == null && shown === order) shown = null
        }
    }

    /** Puts what is held back where it was. */
    fun cancel() {
        ticking?.cancel()
        held = null
        byKeys = false
        shown = null
    }

    private companion object {
        const val READ_AGAIN_MS = 1_500L
    }
}

/** An order of [list]'s items, told to [onOrder] when it has changed. */
@Composable
internal fun rememberArrange(app: AppState, list: LazyListState, onHeld: () -> Unit = {}, onOrder: (List<String>) -> Job?): ArrangeState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val state = remember(list) { with(density) { ArrangeState(list, scope, 40.dp.toPx()) } }
    val order by rememberUpdatedState(onOrder)
    val taken by rememberUpdatedState(onHeld)
    SideEffect {
        state.onOrder = { order(it) }
        state.onHeld = { taken() }
        state.onStep = { app.haptics.touch(HapticEvent.NAVIGATE) }
    }
    val moving = state.held != null && state.byKeys
    if (moving) DisposableEffect(state) {
        // While it is held, the directions are its own; OK puts it down and Back puts it back. Anything else puts it down first.
        val answers: (SemanticAction) -> Boolean = { action ->
            when (action) {
                SemanticAction.NAVIGATE_UP -> true.also { state.step(-1) }
                SemanticAction.NAVIGATE_DOWN -> true.also { state.step(1) }
                SemanticAction.NAVIGATE_LEFT, SemanticAction.NAVIGATE_RIGHT -> true
                SemanticAction.SELECT -> true.also { state.putDown() }
                SemanticAction.BACK -> true.also { state.cancel() }
                else -> false.also { state.putDown() }
            }
        }
        app.arranging = answers
        onDispose {
            if (app.arranging === answers) app.arranging = null
            // Its page went, or a pointer took over.
            if (state.byKeys) state.putDown()
        }
    }
    return state
}

/** An item of [state]'s: it follows the hand that holds it, over its neighbours, which make room; where it will be is outlined. */
@Composable
internal fun LazyItemScope.Arranged(state: ArrangeState, key: String, modifier: Modifier = Modifier, shape: Shape = Shapes.medium, content: @Composable () -> Unit) {
    val lifted = state.lifted(key)
    val carried = state.carried(key)
    // Scrolled past while it is held, it is still there.
    val pinnable = LocalPinnableContainer.current
    if (lifted) DisposableEffect(pinnable) {
        val pin = pinnable?.pin()
        onDispose { pin?.release() }
    }
    val settle = Motion.follow
    Box(
        modifier.zIndex(if (lifted) 1f else 0f)
            .then(if (carried || MotionPolicy.reduced) Modifier else Modifier.animateItem(fadeInSpec = Motion.stillFade.tween(), placementSpec = settle.spring(), fadeOutSpec = Motion.pageLeave.tween()))
            .fillMaxWidth(),
    ) {
        if (carried) Box(Modifier.matchParentSize().border(1.dp, States.layer(0.16f), shape))
        Box(
            Modifier.fillMaxWidth().graphicsLayer { translationY = state.shift(key) }
                .then(if (lifted) Modifier.shadow(LIFT, shape).border(1.dp, States.layer(0.28f), shape) else Modifier),
        ) {
            if (lifted) Box(Modifier.matchParentSize().background(RefluxColors.surfaceElevated, shape))
            content()
        }
    }
}

/**
 * The grip an item is moved by: dragged with a finger or a pointer; with a remote, a controller or a keyboard, pressed to pick the
 * item up and pressed again to put it down. A tap or a click alone is [onTap], where the same can be done without dragging.
 */
@Composable
internal fun Grip(state: ArrangeState, key: String, name: String, keys: List<String>, modifier: Modifier = Modifier, size: Dp = 44.dp, onTap: () -> Unit) {
    val now by rememberUpdatedState(keys)
    val directions = LocalLayout.current.showsFocus
    IconButton(
        Icon.GRIP, "Move $name", { if (directions) state.pickUp(key, now) else onTap() },
        modifier.pointerInput(state, key) {
            detectVerticalDragGestures(onDragStart = { state.drag(key, now) }, onDragEnd = { state.putDown() }, onDragCancel = { state.putDown() }) { change, by ->
                change.consume()
                state.dragged(by)
            }
        },
        size = size, iconSize = 20.dp, selected = state.held == key, tint = if (state.lifted(key)) RefluxColors.contentPrimary else RefluxColors.contentSecondary,
    )
}

/** What an item that is held with the directions says in place of its own words: where it is, and what the buttons do. */
internal fun ArrangeState.says(key: String, count: Int): String? =
    if (held == key && byKeys) "${place(key) + 1} of $count. Up and Down move it, OK puts it down, Back undoes" else null

private val LIFT: Dp = 10.dp
