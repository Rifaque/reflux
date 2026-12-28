package dev.reflux.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyGridLayoutInfo
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import dev.reflux.ui.screens.ColumnCount
import dev.reflux.ui.theme.LocalLayout
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * How many pixels wider (or, below zero, narrower) the page is now than it will be once the sidebar beside it has come to rest: zero
 * whenever it has. Read while measuring or drawing, never while composing: it changes at every frame of the sidebar's movement.
 */
internal val LocalPageTravel = staticCompositionLocalOf<Density.() -> Int> { { 0 } }

/** Starts [start] in from the window's edge, and has the room that leaves, as padding does; read as it is measured, so that it can move. */
internal fun Modifier.startsAt(start: Density.() -> Int): Modifier = layout { measurable, constraints ->
    val from = start().coerceAtLeast(0)
    val placed = measurable.measure(constraints.offset(horizontal = -from))
    layout((placed.width + from).coerceIn(constraints.minWidth, constraints.maxWidth), placed.height) { placed.placeRelative(from, 0) }
}

/** As wide as [width] says at the moment it is measured. */
internal fun Modifier.asWideAs(width: Density.() -> Int): Modifier = layout { measurable, constraints ->
    val wide = width().coerceIn(0, constraints.maxWidth)
    val placed = measurable.measure(constraints.copy(minWidth = wide, maxWidth = wide))
    layout(wide, placed.height) { placed.placeRelative(0, 0) }
}

/**
 * Composes [content] for the room it is going to have: while the sidebar moves, the page is measured at each frame's own width and what
 * is composed for a width (which picture, which arrangement) is chosen once, for the last one.
 */
@Composable
internal fun SettledRoom(modifier: Modifier = Modifier, content: @Composable (width: Dp, height: Dp) -> Unit) {
    val travel = LocalPageTravel.current
    val density = LocalDensity.current
    val current by rememberUpdatedState(content)
    val made = remember(density) {
        object {
            var size: IntSize? = null
            var page: @Composable () -> Unit = {}
            fun of(room: IntSize): @Composable () -> Unit {
                if (size != room) {
                    size = room
                    page = { Box(Modifier.fillMaxSize()) { with(density) { current(room.width.toDp(), room.height.toDp()) } } }
                }
                return page
            }
        }
    }
    SubcomposeLayout(modifier) { constraints ->
        val settled = IntSize((constraints.maxWidth - travel()).coerceAtLeast(0), constraints.maxHeight)
        val placed = subcompose(Unit, made.of(settled)).map { it.measure(constraints) }
        layout(constraints.maxWidth, constraints.maxHeight) { placed.forEach { it.placeRelative(0, 0) } }
    }
}

/**
 * A grid of cards going over to another number of columns as the sidebar beside it moves (B-361). The grid has the columns of its last
 * width from the first frame; each card is drawn between the place it was in and the one it has now, by the share of the sidebar's own
 * way that is still to go, so that both arrive together and a change turned round goes back from where it is.
 *
 * A row moves as a belt does: a card that goes to the next row leaves past the end of its own, with its neighbors, and comes in at the
 * start of the other before them. None crosses another. Where the number of columns stays, there is nothing to do: the cards grow and
 * shrink with the page.
 *
 * Only drawing: focus, moves and scrolling have the grid as it is.
 */
internal class GridReflow(private val grid: LazyGridState, private val columns: ColumnCount) {
    /** Where a card is drawn: across as shares of the width the cards have together, down in pixels. [along]: the row it is leaving, by that
     * row's first card; turned round there, it goes straight back. */
    private class Place(val index: Int, val left: Float, val top: Float, val width: Float, val alpha: Float = 1f, val along: Int? = null)

    /** A row of cards by its first one; a line that is one thing from edge to edge is not one. */
    private class Row(val first: Int, val top: Float)

    private inner class Start(val places: Map<Any, Place>, val rows: List<Row>, val pitch: Float, val changes: Boolean, val travel: Int, val beyond: Int, val seen: LazyGridLayoutInfo) {
        /** Which row of the grid as it is now each of these became, by their first cards: the nearest, taken once, at the first look at
         * the grid with its new columns, before either has moved. */
        val became: Map<Int, Int> by lazy(LazyThreadSafetyMode.NONE) {
            val now = rows(grid.layoutInfo.visibleItemsInfo)
            rows.mapNotNull { was -> now.minByOrNull { abs(it.top - was.top) }?.let { was.first to it.first } }.distinctBy { it.second }.toMap()
        }
        val camefrom: Map<Int, Int> by lazy(LazyThreadSafetyMode.NONE) { became.entries.associate { (was, now) -> now to was } }
    }

    private var start by mutableStateOf<Start?>(null)
    private var travel: () -> Int by mutableStateOf({ 0 })
    private var margins = 0
    private var gutter = 0

    /** What was left of the way at the frame last drawn: by the time a change is turned round, the way itself is another. */
    private var lastShare = 0f
    private var settled: Any? = null

    private val share: Float by derivedStateOf {
        val from = start ?: return@derivedStateOf 0f
        if (from.travel == 0) 0f else (travel().toFloat() / from.travel).coerceIn(0f, 1f)
    }

    private fun width() = (grid.layoutInfo.viewportSize.width - margins).coerceAtLeast(1).toFloat()

    private fun LazyGridItemInfo.isCard() = span == 1

    private fun rows(items: List<LazyGridItemInfo>): List<Row> = items.filter { it.offset.x == 0 && it.isCard() }.map { Row(it.index, it.offset.y.toFloat()) }

    /** From one card's left edge to the next one's, as a share of the width. */
    private fun pitch(items: List<LazyGridItemInfo>): Float = (items.firstOrNull { it.isCard() }?.size?.width ?: 0).let { (it + gutter) / width() }

    /** Called as the page is composed for a sidebar [rest] wide, with room for [across] columns of so many pixels. [chosen]: the key of the card with focus, which stays at its height. */
    fun composed(rest: Float, margins: Int, gutter: Int, travel: () -> Int, across: (width: Int) -> Int, chosen: () -> Any?) {
        this.margins = margins
        this.gutter = gutter
        this.travel = travel
        val before = settled
        settled = rest
        if (before == null || before == rest) return
        Snapshot.withoutReadObservation {
            val items = grid.layoutInfo.visibleItemsInfo
            val way = travel()
            if (way == 0 || items.isEmpty()) { start = null; return@withoutReadObservation }
            val from = start?.takeIf { lastShare > 0f && it.changes }
            val share = lastShare
            val width = width()
            val next = across(width.toInt() - way)
            // One more row than is in sight, as tall as it is going to be, and as much as the rows before it grow.
            val row = items.maxOf { if (it.isCard()) it.size.height else 0 } + grid.layoutInfo.mainAxisItemSpacing
            val taller = (row * (columns.value.toFloat() / next - 1f)).coerceAtLeast(0f)
            start = Start(
                items.associate { it.key to (if (from != null) from.drawn(it, share, width) else it.place(width)) },
                rows(items), pitch(items), from != null || next != columns.value, way,
                (row + taller * (1 + grid.layoutInfo.viewportSize.height / row.coerceAtLeast(1))).toInt(), grid.layoutInfo,
            )
            lastShare = 1f
            // The card with focus, or the first whole one of a page that is scrolled, is where the page is held.
            val on = chosen()?.let { key -> items.firstOrNull { it.key == key } }
                ?: items.firstOrNull { it.offset.y >= 0 }?.takeIf { grid.firstVisibleItemIndex > 0 }
            if (on != null) grid.requestScrollToItem(on.index, -on.offset.y)
        }
    }

    private fun LazyGridItemInfo.place(width: Float) = Place(index, offset.x / width, offset.y.toFloat(), size.width / width)

    /** Where [item] is drawn with [share] of the way still to go. */
    private fun Start.drawn(item: LazyGridItemInfo, share: Float, width: Float): Place {
        val now = item.place(width)
        val was = places[item.key]
        val step = (item.size.width + gutter) / width
        if (!item.isCard()) return if (was == null) Place(now.index, now.left, now.top, now.width, 1f - share) else Place(now.index, now.left, lerp(now.top, was.top, share), now.width)
        val ownRow = (item.index - (item.offset.x / (step * width)).roundToInt())
        val fromRow = was?.let { rows.lastOrNull { row -> row.first <= it.index } }
        if (was != null && (fromRow == null || was.along == ownRow || became[fromRow.first] == ownRow)) {
            return Place(now.index, lerp(now.left, was.left, share), lerp(now.top, was.top, share), lerp(now.width, was.width, share), lerp(1f, was.alpha, share))
        }
        val wide = lerp(now.width, was?.width ?: now.width, share)
        // It goes on where its own row does, past its end, and comes with the row it is in now, as on a belt: the one place is a row's
        // width from the other, so it is seen where more of it is on the page, and is nowhere as it changes from one to the other.
        fun onPage(left: Float) = ((minOf(left + wide, 1f) - maxOf(left, 0f)) / wide).coerceIn(0f, 1f)
        val leaving = if (was == null || fromRow == null) null else became[fromRow.first]?.let { row ->
            val top = grid.layoutInfo.visibleItemsInfo.firstOrNull { it.index == row }?.offset?.y?.toFloat() ?: was.top
            Place(now.index, lerp((item.index - row) * step, was.left, share), lerp(top, was.top, share), wide, along = fromRow.first)
        }
        val arriving = camefrom[ownRow]?.let { first -> rows.first { it.first == first } }?.let { row ->
            Place(now.index, lerp(now.left, (item.index - row.first) * pitch, share), lerp(now.top, row.top, share), wide)
        }
        if (leaving == null && arriving == null) return Place(now.index, now.left, now.top, now.width, 1f - share)
        val at = listOfNotNull(leaving, arriving).maxBy { onPage(it.left) }
        return Place(at.index, at.left, at.top, at.width, 2f * onPage(at.left) - 1f, at.along)
    }

    private fun lerp(to: Float, from: Float, share: Float) = to + (from - to) * share

    /** One more row than is in sight, while cards go down into it: they are seen to leave, and those that come up to arrive. */
    private val beyond: Int by derivedStateOf { start?.takeIf { share > 0f && it.changes }?.beyond ?: 0 }

    /** The room past the foot of the page for [beyond]; the padding is as much more, so that a page's end is where it was. */
    val room: Modifier get() = if (follows) roomy else Modifier

    private val roomy: Modifier = Modifier.layout { measurable, constraints ->
        val more = beyond
        val placed = measurable.measure(if (more == 0) constraints else constraints.copy(minHeight = constraints.minHeight + more, maxHeight = constraints.maxHeight + more))
        layout(placed.width, placed.height - more) { placed.placeRelative(0, 0) }
    }

    fun padding(around: PaddingValues): PaddingValues = if (follows) Deeper(around, this) else around

    private data class Deeper(val around: PaddingValues, val reflow: GridReflow) : PaddingValues by around {
        override fun calculateBottomPadding(): Dp = around.calculateBottomPadding() + (reflow.beyond / reflow.density).dp
    }

    internal var density = 1f

    /** Whether there is a sidebar that can move beside the page: a television's grid, a phone's and a rail's have nothing of this to draw. */
    internal var follows = false

    fun card(key: Any): Modifier = if (follows) Modifier.graphicsLayer { follow(key) } else Modifier

    private fun GraphicsLayerScope.follow(key: Any) {
        val from = start ?: return
        val share = share
        lastShare = share
        // Until it is measured again it stands as it stood.
        if (share == 0f || !from.changes || grid.layoutInfo === from.seen) return
        val item = grid.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key } ?: return
        val width = width()
        val at = from.drawn(item, share, width)
        transformOrigin = TransformOrigin(0f, 0f)
        translationX = at.left * width - item.offset.x
        translationY = at.top - item.offset.y
        val scale = at.width * width / item.size.width
        scaleX = scale
        scaleY = scale
        alpha = at.alpha.coerceIn(0f, 1f)
    }
}

/** [GridReflow] for [grid], which counts its [columns]. [chosen]: the key of the card with focus, while focus is shown. */
@Composable
internal fun rememberGridReflow(grid: LazyGridState, columns: ColumnCount, cells: dev.reflux.ui.screens.EqualColumns, chosen: () -> Any?): GridReflow {
    val layout = LocalLayout.current
    val density = LocalDensity.current
    val travel = LocalPageTravel.current
    val way = remember(travel, density) { { travel(density) } }
    val reflow = remember(grid, columns) { GridReflow(grid, columns) }
    reflow.density = density.density
    reflow.follows = layout.navigation == dev.reflux.design.NavigationStyle.SIDEBAR
    val gutter = with(density) { layout.gutterDp.dp.roundToPx() }
    reflow.composed(layout.navigationWidthDp, with(density) { layout.safeMarginDp.dp.roundToPx() * 2 }, gutter, way, { width -> with(cells) { density.count(width, gutter) } }, chosen)
    return reflow
}
