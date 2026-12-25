package dev.reflux.ui.screens

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import dev.reflux.ui.components.LocalFocusEntry
import dev.reflux.ui.components.LocalFocusScreen
import dev.reflux.ui.theme.LocalLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** How many columns a grid was last laid out with (see [EqualColumns]), for the vertical moves of [GridMoves]. */
internal class ColumnCount {
    private val count = mutableIntStateOf(1)
    var value: Int
        get() = count.intValue
        set(columns) {
            if (count.intValue != columns) count.intValue = columns
        }
}

/**
 * Up and Down in a grid of posters keep the column however fast they come (B-222).
 *
 * The toolkit looks for the next card among those it has composed and placed. A press that arrives before the frame that
 * placed the previous move's cards finds new, unplaced cards that all sit at the corner, and goes to one of them: the second
 * column, then the first. Here the move is arithmetic on the cards' order instead: a row down is the card [ColumnCount.value]
 * further on, or the last card where the row below is shorter. A card that is not composed yet is scrolled to, and a press
 * made while that is under way goes on from where the earlier one was headed ([wanted]), so none is lost or misplaced.
 * A move the grid cannot make (up from the first row, down from the last, or from outside its cards) is left to the toolkit.
 */
internal class GridMoves(private val grid: LazyGridState, private val columns: ColumnCount, private val size: () -> Int, private val scope: CoroutineScope) {
    private val requesters = HashMap<Int, FocusRequester>()

    /** The card that has focus; null where focus is not on one. */
    private var focused: Int? = null

    /** The card the last press was headed for while it is still being brought into view. */
    private var wanted: Int? = null
    private var going: Job? = null

    internal fun composed(index: Int, requester: FocusRequester) {
        requesters[index] = requester
    }

    internal fun gone(index: Int, requester: FocusRequester) {
        if (requesters[index] === requester) requesters.remove(index)
        if (focused == index) focused = null
    }

    internal fun focus(index: Int, has: Boolean) {
        if (has) focused = index else if (focused == index) focused = null
    }

    /** The card a row above or below [from]: the last card where the row below is shorter; null where there is no row to go to. */
    internal fun destination(from: Int, down: Boolean): Int? {
        val perRow = columns.value.coerceAtLeast(1)
        val last = size() - 1
        val target = if (down) from + perRow else from - perRow
        return when {
            target in 0..last -> target
            down && from / perRow < last / perRow -> last
            else -> null
        }
    }

    /** Puts focus on the card; it is the one with focus from now. */
    private fun ask(index: Int, requester: FocusRequester): Boolean {
        val had = runCatching { requester.requestFocus() }.getOrDefault(false)
        if (had) focused = index
        return had
    }

    /** Takes a press of Up or Down when the grid can make the move itself; false leaves it to the toolkit. */
    fun press(down: Boolean): Boolean {
        val from = wanted ?: focused ?: return false
        val destination = destination(from, down) ?: return false
        going?.cancel()
        val ready = requesters[destination]
        if (ready != null && wanted == null && ask(destination, ready)) return true
        wanted = destination
        going = scope.launch {
            try {
                var steps = 0
                // Not composed yet: brought towards. Composed but not yet ready to take focus (not placed): waited for a frame.
                while (steps++ < MAX_STEPS) {
                    val card = requesters[destination]
                    if (card != null && ask(destination, card)) break
                    if (card == null) {
                        val info = grid.layoutInfo
                        val line = (info.visibleItemsInfo.lastOrNull()?.size?.height ?: DEFAULT_LINE) + info.mainAxisItemSpacing
                        grid.scrollBy(if (down) line.toFloat() else -line.toFloat())
                    }
                    withFrameNanos { }
                }
            } finally {
                if (wanted == destination) wanted = null
            }
        }
        return true
    }

    /** The card at [index] takes its place in the moves: it can be asked for focus, and says when it has it. */
    @Composable
    fun Modifier.inMoves(index: Int): Modifier {
        val requester = remember { FocusRequester() }
        DisposableEffect(index, requester) {
            composed(index, requester)
            onDispose { gone(index, requester) }
        }
        return focusRequester(requester).onFocusChanged { focus(index, it.hasFocus) }
    }

    private companion object {
        const val MAX_STEPS = 60
        const val DEFAULT_LINE = 300
    }
}

/** The grid's moves, offered to the page's focus (see [dev.reflux.ui.components.FocusEntry.verticalMoves]) while it is composed. */
@Composable
internal fun rememberGridMoves(grid: LazyGridState, columns: ColumnCount, size: () -> Int): GridMoves {
    val scope = rememberCoroutineScope()
    val moves = remember(grid, columns, scope) { GridMoves(grid, columns, size, scope) }
    val entry = LocalFocusEntry.current
    val screen = LocalFocusScreen.current
    DisposableEffect(entry, screen, moves) {
        val take = moves::press
        entry?.verticalMoves?.put(screen, take)
        onDispose { if (entry?.verticalMoves?.get(screen) === take) entry.verticalMoves.remove(screen) }
    }
    return moves
}

/**
 * The card the viewer was last on stays in the grid's window (B-223). A phone morphs to a controller's larger posters when a
 * remote's Select or Back is pressed, and a grid left for a film's page comes back with fewer columns than it was left with: the
 * saved scroll position is the same item, but a row now holds fewer, and the card to give focus back to lies beyond what is
 * composed, so nothing took it. Where the card is not in the window, as the grid first appears and again whenever its columns
 * change for focus that is shown, the grid is scrolled to put it in; being composed, it takes focus back as it always has.
 *
 * @param cards the grid's cards, in order; the grid's first item is the header above them.
 */
@Composable
internal fun KeepsTheChosenCardInView(grid: LazyGridState, columns: ColumnCount, cards: () -> List<dev.reflux.ui.state.MediaCard>, shown: Boolean) {
    val entry = LocalFocusEntry.current ?: return
    val screen = LocalFocusScreen.current
    val still = androidx.compose.runtime.rememberUpdatedState(shown)
    val current = androidx.compose.runtime.rememberUpdatedState(cards)
    LaunchedEffect(grid, entry, screen) {
        // Measured once, so that what is saved (the place the viewer was at) is what there is to compare with.
        snapshotFlow { grid.layoutInfo.visibleItemsInfo.isNotEmpty() }.first { it }
        var first = true
        snapshotFlow { columns.value }.collect {
            val key = entry.left[screen]
            val index = key?.let { chosen -> current.value().indexOfFirst { it.id.value == chosen } } ?: -1
            if (index >= 0 && (first || still.value) && grid.layoutInfo.visibleItemsInfo.none { it.key == key }) {
                // Below the header, a third of the way down the window: its row above is in sight, and nothing is under the chrome.
                grid.scrollToItem(index + 1, -grid.layoutInfo.viewportSize.height / 3)
            }
            first = false
        }
    }
}

/**
 * A list keeps the item the viewer is on where it is as its cards change size (B-212, B-283 on a phone on its side). A phone's cards grow
 * when a remote's Menu, Select or Back is pressed, and a list left to itself holds its first item in place: one further along was pushed out
 * of the window and let go, and with it what focus was to come back to. Asked for before the list is measured again, so that the item is
 * never gone. An item that is not in the window is left alone.
 *
 * @param key the item's key in [list], null where the viewer is on none of them.
 */
@Composable
internal fun KeepsPlaceAsCardsChange(list: LazyListState, key: () -> Any?) {
    val size = LocalLayout.current.posterWidthDp
    val before = remember { arrayOf(size) }
    if (before[0] == size) return
    before[0] = size
    // Looked at once, and not followed: the page is not composed again for each step it scrolls.
    Snapshot.withoutReadObservation {
        val on = key() ?: return@withoutReadObservation
        list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == on }?.let { list.requestScrollToItem(it.index, -it.offset) }
    }
}
