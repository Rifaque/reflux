package dev.reflux.ui.screens

import androidx.compose.ui.text.rememberTextMeasurer
import dev.reflux.ui.components.rememberButtonWidth
import kotlin.math.roundToInt
import kotlin.math.ceil
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Density
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.draw.drawWithCache
import dev.reflux.ui.theme.States
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.contentDescription
import dev.reflux.ui.components.LocalAccessibility
import dev.reflux.ui.components.Pressable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import dev.reflux.design.FormFactor
import dev.reflux.ui.components.FocusScrollsNothing
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import dev.reflux.core.model.Availability
import dev.reflux.design.Motion
import dev.reflux.library.SourceRecord
import dev.reflux.ui.LocalChromeInsets
import dev.reflux.ui.ReportPageScroll
import dev.reflux.ui.activityLabel
import dev.reflux.ui.components.ArtworkImage
import dev.reflux.ui.components.rememberArtwork
import dev.reflux.ui.components.PreparesArtwork
import dev.reflux.ui.components.rememberPageTone
import dev.reflux.ui.components.ReportMaterialBackdrop
import androidx.compose.ui.layout.layout
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.FocusScrollInsets
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.PosterCard
import dev.reflux.ui.components.SectionHeader
import dev.reflux.ui.components.TitleBackdrop
import dev.reflux.ui.components.WideCard
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.rememberFocusReturn
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.ArtworkChoice
import dev.reflux.ui.state.Destination
import dev.reflux.core.diagnostics.StartTrace
import dev.reflux.ui.state.Formatting
import dev.reflux.ui.state.HeroSuggestion
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.snap
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.zIndex
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.clearAndSetSemantics
import kotlin.math.abs
import kotlin.math.sign
import dev.reflux.ui.state.HomeRowModel
import dev.reflux.ui.state.MediaCard
import dev.reflux.ui.state.homeModel
import dev.reflux.ui.state.KeptHomeAnswer
import dev.reflux.ui.state.pageStateAfter
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.MotionPolicy
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.tween
import kotlinx.coroutines.launch
import dev.reflux.ui.besideNavigation
import dev.reflux.ui.components.EmptyState

/** Room a screen leaves above its first content so it starts below the floating navigation bar. */

@Composable
internal fun HomeScreen(app: AppState) = dev.reflux.ui.components.SettledRoom(Modifier.fillMaxSize()) { maxWidth, maxHeight -> HomePage(app, maxWidth, maxHeight) }

/**
 * How many cards a row of Home [width] wide has room for, whole, between its margins. Measured, never taken from the kind of device: the
 * window, the sidebar, the size of the interface and of the cards all change it.
 */
internal fun rowFits(width: Dp, layout: dev.reflux.design.LayoutProfile): dev.reflux.library.RowFits {
    val room = width - layout.safeMarginDp.dp * 2 + layout.gutterDp.dp
    // A card that is cut by less than a pixel's rounding is whole.
    fun of(card: Dp) = ((room + 0.5.dp) / (card + layout.gutterDp.dp)).toInt().coerceAtLeast(1)
    return dev.reflux.library.RowFits(of(layout.posterWidthDp.dp), of((layout.posterWidthDp * 1.9f).dp))
}

/** How long the window keeps its size before Home is read again for it: a resize under way reads nothing. */
private const val FITS_SETTLE_MS = 300L

@Composable
private fun HomePage(app: AppState, maxWidth: Dp, maxHeight: Dp) {
    remember { StartTrace.mark("home asked") }
    // What was kept from the last Home, drawn while the full read runs and replaced by it in place (HOME-11). Not read when the
    // page is already kept in memory; read once, from the start (AppState.start), for whoever is open, and never drawn for another.
    val wantsKept = remember { app.keptPages[listOf<Any?>("home")] == null }
    val kept by produceState<KeptHomeAnswer?>(null) { if (wantsKept) value = app.keptHome() }
    // The full read waits for the kept Home to be drawn: both go through one connection on Android, and beside the interface's
    // first composition the full read made the kept Home come after the read it was to stand in for.
    // Only the open profile's kept Home is ever drawn.
    val keptModel = { kept?.takeIf { wantsKept && it.viewer.let { viewer -> viewer == null || app.activeProfile.let { p -> p == null || p.id == viewer } } }?.model }
    // Recently Added is filled as far as the page is wide, so Home is read again when a row holds more cards, or fewer.
    val wide = rowFits(maxWidth - LocalChromeInsets.current.contentStart, LocalLayout.current)
    var fits by remember { mutableStateOf(wide) }
    LaunchedEffect(wide) {
        if (wide == fits) return@LaunchedEffect
        kotlinx.coroutines.delay(FITS_SETTLE_MS)
        fits = wide
    }
    val model by app.pageStateAfter("home", ready = { !wantsKept || kept != null && (keptModel() == null || app.homeIsShown) }, changes = { app.revision to fits }) {
        StartTrace.mark("home read began")
        homeModel(fits).also { StartTrace.mark("home read") }
    }
    // Reading a large library on a cold start is a genuine wait: the loader, which shows only if it lasts (DESIGN.md,
    // "Motion language").
    val home = model ?: keptModel() ?: return Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        dev.reflux.ui.components.RefluxLoader(size = 64.dp, label = "Loading your library")
    }
    remember { StartTrace.mark("home in hand") }
    LaunchedEffect(Unit) {
        androidx.compose.runtime.withFrameNanos { }
        app.homeShown()
    }
    if (home.empty) return EmptyLibrary(app, home.sources)
    Box(Modifier.fillMaxSize()) {
        // The hero leaves the first row in view, so Home never opens on artwork alone (HOME-06, HOME-08): a share of the
        // window's height that depends on what the window is.
        val form = LocalLayout.current.formFactor
        val low = HeroSize.low(form, maxHeight)
        val heroHeight = HeroSize.of(form, maxHeight)
        val width = maxWidth
        // The hero's suggestion on show (HOME-06): the featured work first, then the others in turn. Which one is on show is kept
        // by its identity, so a list that changes under it (a source going away or coming back) leaves it where it is.
        val carousel = remember { HeroCarousel() }
        carousel.sync(home.suggestions.map { it.card.id.value })
        LaunchedEffect(carousel.ids) { carousel.keepOnShow() }
        val shown = home.suggestions.getOrNull(carousel.current)
        val featured = shown?.card ?: home.featured
        val featuredOverview = shown?.overview ?: home.featuredOverview
        // Without wide artwork the poster fills the hero where the hero is not too wide for it (a phone held
        // upright); otherwise the hero is generated, in the color of the poster where there is one.
        val aspect = width / heroHeight
        val heroPicture = rememberHeroPicture(featured, aspect, width)
        val heroImage = heroPicture?.image
        val heroPoster = heroPicture?.poster
        // A finger swipes, so the pictures beside the one on show are ready; nothing else needs them.
        val swipes = LocalLayout.current.modality == dev.reflux.core.input.InputModality.TOUCH && home.suggestions.size > 1
        val before = home.suggestions.getOrNull(carousel.neighbour(-1)).takeIf { swipes }
        val after = home.suggestions.getOrNull(carousel.neighbour(1)).takeIf { swipes }
        val beforePicture = rememberHeroPicture(before?.card, aspect, width)
        val afterPicture = rememberHeroPicture(after?.card, aspect, width)
        val atmosphere = if (featured != null) rememberPageTone(heroImage ?: heroPoster, featured.title, app.mediaAtmosphere) else RefluxColors.background
        val list = rememberLazyListState()
        val keptFromHome = app.keptFromHome()
        val closedOff = keptFromHome.isNotEmpty() && app.platform.homeNetwork?.putAway == false
        val focusEntry = dev.reflux.ui.components.LocalFocusEntry.current
        val focusScreen = dev.reflux.ui.components.LocalFocusScreen.current
        KeepsPlaceAsCardsChange(list) { focusEntry?.left?.get(focusScreen)?.let { on -> home.rows.firstOrNull { on.startsWith("${it.id}/") }?.id } }
        // The first cards of the rows that come next are decoded before their row is in view (B-340).
        val profile = LocalLayout.current
        val above = 1
        PreparesArtwork(
            count = home.rows.size * CARDS_IN_VIEW, ahead = 2 * CARDS_IN_VIEW, behind = CARDS_IN_VIEW, key = home.rows,
            view = { list.layoutInfo.visibleItemsInfo.let { seen ->
                if (seen.isEmpty()) IntRange.EMPTY
                else ((seen.first().index - above).coerceAtLeast(0) * CARDS_IN_VIEW)..((seen.last().index - above + 1).coerceAtLeast(0) * CARDS_IN_VIEW - 1)
            } },
            picture = { index -> home.rows[index / CARDS_IN_VIEW].pictureOf(index % CARDS_IN_VIEW, profile) },
        )
        val heroPx = with(LocalDensity.current) { heroHeight.toPx() }
        ReportMaterialBackdrop(heroImage ?: heroPoster) { list.artworkPresence(heroPx) }
        // Where the artwork runs under the navigation, the page's own content starts after it.
        val contentStart = LocalChromeInsets.current.contentStart
        // The atmosphere belongs to the hero: it recedes as the hero scrolls away, and the library beneath is plain.
        val tone = { lerp(RefluxColors.background, atmosphere, list.artworkPresence(heroPx)) }
        PageAtmosphere(tone, heroHeight)
        ReportPageScroll(remember { derivedStateOf { list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > 0 } }.value)
        val rows: @Composable (place: (index: Int) -> Modifier) -> Unit = { place ->
            LazyColumn(
                Modifier.fillMaxSize(),
                state = list,
                contentPadding = PaddingValues(start = contentStart, bottom = LocalChromeInsets.current.bottom),
                verticalArrangement = Arrangement.spacedBy(if (LocalLayout.current.formFactor == FormFactor.PHONE) 26.dp else 36.dp),
            ) {
                featured?.let { featured ->
                    item(key = "featured") {
                        Box(place(0).bleedStart(contentStart)) {
                            Hero(
                                app, HeroSlide(shown ?: HeroSuggestion(featured, featuredOverview, null), heroPicture ?: HeroPicture(featured.title, null, null)),
                                before?.let { HeroSlide(it, beforePicture ?: HeroPicture(it.card.title, null, null)) },
                                after?.let { HeroSlide(it, afterPicture ?: HeroPicture(it.card.title, null, null)) },
                                tone, heroHeight, home.heroAway, low, carousel, home.suggestions.map { it.card.title }, onScreen = { list.firstVisibleItemIndex == 0 },
                            )
                        }
                    }
                }
                // A release to update to (UPD-02, UPD-11): a quiet standing line under the hero, as wide as the rows' own content, never a
                // dialog, and nothing at all while checks are off or nothing is new. It is not one of the rows the page places.
                val top = if (featured == null) 0 else 1
                val updateLine = app.hasUpdateLine()
                if (updateLine) item(key = "updates") {
                    Box(place(top).besideNavigation().padding(horizontal = LocalLayout.current.safeMarginDp.dp)) { UpdateNotice(app) }
                }
                // Android 17 keeps Reflux from the servers at home until it is allowed (SRC-10, B-290).
                if (closedOff) item(key = "home-network") {
                    Box(place(top + if (updateLine) 1 else 0).besideNavigation().padding(horizontal = LocalLayout.current.safeMarginDp.dp)) { HomeNetworkNotice(app, keptFromHome, putAway = { app.platform.homeNetwork?.putAway = true }) }
                }
                // The rows are placed by their index in the list (a television scrolls to them): the hero and these lines come first.
                val first = top + (if (updateLine) 1 else 0) + (if (closedOff) 1 else 0)
                itemsIndexed(home.rows, key = { _, row -> row.id }) { index, row -> Box(place(first + index).besideNavigation()) { RowSection(app, row) } }
            }
        }
        // Pulling down at the top checks the library for changes, with a finger (B-048).
        val pull: @Composable (@Composable () -> Unit) -> Unit = { page ->
            dev.reflux.ui.components.PullToRefresh(
                app.pullRefreshing, { app.pullToRefresh() },
                enabled = LocalLayout.current.modality == dev.reflux.core.input.InputModality.TOUCH,
                top = LocalChromeInsets.current.top,
            ) { page() }
        }
        if (LocalLayout.current.formFactor == FormFactor.TV) {
            // A television's page moves a row at a time: the row with focus sits under the navigation, its
            // title showing, and the one after it is in view. Nothing stops half way under the bar.
            val scope = rememberCoroutineScope()
            val under = with(LocalDensity.current) { LocalChromeInsets.current.top.roundToPx() }
            FocusScrollsNothing {
                rows { index ->
                    Modifier.onFocusChanged { focus ->
                        if (focus.hasFocus) scope.launch { list.moveToItem(index, if (index == 0) 0 else -under) }
                    }
                }
            }
        } else {
            // Coming back up to the featured title shows all of it, its artwork and words as well as its buttons (B-013):
            // bringing the focused button into view alone left the page scrolled to just above it.
            val scope = rememberCoroutineScope()
            pull {
                rows { index ->
                    if (index == 0 && featured != null) Modifier.onFocusChanged { focus -> if (focus.hasFocus) scope.launch { list.moveToItem(0, 0) } } else Modifier
                }
            }
        }
    }
}

/**
 * Lets artwork run [bleed] further toward the start than its place in the page, under the navigation, while
 * taking only its place in the layout. Nothing else moves; zero is no change.
 */
internal fun Modifier.bleedStart(bleed: Dp): Modifier = if (bleed <= 0.dp) this else layout { measurable, constraints ->
    val extra = bleed.roundToPx()
    val wider = constraints.copy(
        minWidth = constraints.minWidth + extra,
        maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth + extra else constraints.maxWidth,
    )
    val placeable = measurable.measure(wider)
    layout((placeable.width - extra).coerceAtLeast(0), placeable.height) { placeable.place(-extra, 0) }
}

/** Brings an item to [offset] the way the page moves, or at once with motion reduced. */
internal suspend fun LazyListState.moveToItem(index: Int, offset: Int = 0) =
    if (MotionPolicy.reduced) scrollToItem(index, offset) else animateScrollToItem(index, offset)

/**
 * How much of the artwork that opens this list (its first item, [heightPx] tall) is still on screen: 1 at the
 * top, 0 once it has gone.
 */
internal fun LazyListState.artworkPresence(heightPx: Float): Float =
    if (firstVisibleItemIndex > 0 || heightPx <= 0f) 0f else 1f - (firstVisibleItemScrollOffset / heightPx).coerceIn(0f, 1f)

/**
 * The page behind a work's artwork: [tone] (the background washed with the artwork's atmosphere) down to the
 * bottom of the artwork, [heroHeight], then fading to the plain background. The artwork's own scrims end in
 * the same tone, so the image dissolves into the page with no seam wherever it has scrolled to. [tone] is read
 * as the page draws, so scrolling repaints the wash without recomposing anything.
 */
@Composable
internal fun PageAtmosphere(tone: () -> Color, heroHeight: Dp) {
    val background = RefluxColors.background
    Box(
        Modifier.fillMaxSize().drawBehind {
            val start = heroHeight.toPx()
            val color = tone()
            // A page that takes no color from its artwork is the plain page, which is there already: nothing over it, and no gradient
            // from a color to itself, which cost a television as much as any other (B-200).
            if (color == background) return@drawBehind
            // The gradient only where there is one: above it the tone is even, and a gradient over the whole page costs a
            // television's graphics as much as the rest of the page (B-200).
            drawRect(color, size = Size(size.width, start.coerceAtMost(size.height)))
            if (start < size.height) {
                drawRect(
                    Brush.verticalGradient(0f to color, 1f to background, startY = start, endY = start + ATMOSPHERE_FADE.toPx()),
                    Offset(0f, start), Size(size.width, size.height - start),
                )
            }
        },
    )
}

/**
 * Scrims that keep text readable over artwork and dissolve it into the page's [tone]. On a television they are drawn once,
 * small, and laid over the artwork in one pass ([Modifier.scrimsInOnePass]); everywhere else as they are.
 */
@Composable
internal fun Modifier.artworkScrims(tone: () -> Color, left: Float, right: Float, start: Dp = 0.dp, travel: () -> Float = { 0f }): Modifier =
    if (LocalLayout.current.formFactor == FormFactor.TV) scrimsInOnePass(tone, left, right, start, travel)
    else drawBehind { drawScrims(tone(), left, right, start + travel().dp) }

/**
 * The same shade as [drawScrims], for graphics that cannot fill a television's screen with three gradients in every frame
 * (B-200: they took 20 of 56 ms on a Fire TV Stick 4K Plus). The shade is one color of varying strength, so its strength is kept
 * as a small picture, drawn large in the page's tone. While the navigation opens it moves with the words it is there for.
 */
private fun Modifier.scrimsInOnePass(tone: () -> Color, left: Float, right: Float, start: Dp, travel: () -> Float): Modifier = drawWithCache {
    val width = ceil(size.width / SCRIM_MASK_SCALE).toInt().coerceAtLeast(1)
    val height = ceil(size.height / SCRIM_MASK_SCALE).toInt().coerceAtLeast(1)
    val mask = ImageBitmap(width, height)
    // Over all of the small picture, whatever part of a pixel the artwork's size leaves over: a thinner last row would be a line.
    CanvasDrawScope().draw(Density(density * width / size.width, fontScale), layoutDirection, Canvas(mask), Size(width.toFloat(), height.toFloat())) {
        drawScrims(Color.Black, left, right, start, edge = false)
    }
    val drawn = IntSize(size.width.roundToInt(), size.height.roundToInt())
    onDrawBehind {
        val color = tone()
        val filter = ColorFilter.tint(color)
        val by = travel().dp.roundToPx().coerceIn(0, drawn.width)
        clipRect {
            if (by > 0) drawImage(mask, IntOffset.Zero, IntSize(1, height), IntOffset.Zero, IntSize(by, drawn.height), colorFilter = filter)
            drawImage(mask, IntOffset.Zero, IntSize(width, height), IntOffset(by, 0), drawn, colorFilter = filter)
        }
        drawRect(color, Offset(0f, size.height - 1f), Size(size.width, 2f))
    }
}

/** A shade that is the same all the way across, kept as a picture one pixel wide and laid down in one pass. */
internal fun Modifier.shadeInOnePass(shade: Brush): Modifier = drawWithCache {
    val height = size.height.roundToInt().coerceAtLeast(1)
    val strip = ImageBitmap(1, height)
    CanvasDrawScope().draw(this, layoutDirection, Canvas(strip), Size(1f, height.toFloat())) { drawRect(shade) }
    val whole = IntSize(size.width.roundToInt(), height)
    onDrawBehind { drawImage(strip, IntOffset.Zero, IntSize(1, height), IntOffset.Zero, whole) }
}

/** How much smaller than the artwork a television's shade is kept. It has no detail to lose. */
private const val SCRIM_MASK_SCALE = 6f

private fun DrawScope.drawScrims(color: Color, left: Float, right: Float, start: Dp, edge: Boolean = true) {
    // Darkest where the text starts. Where the artwork runs on under the navigation ([start]), it is shaded only
    // lightly: the navigation's own material keeps its labels readable, and the artwork stays visible beneath it.
    val from = (start.toPx() / size.width).coerceIn(0f, 0.5f)
    drawRect(
        Brush.horizontalGradient(
            0f to color.copy(alpha = if (from > 0f) left * UNDER_NAVIGATION else left),
            from to color.copy(alpha = left),
            from + 0.58f * (1f - from) to color.copy(alpha = left * 0.4f),
            1f to color.copy(alpha = right),
        ),
    )
    drawRect(Brush.verticalGradient(0f to color.copy(alpha = 0.55f), 0.23f to Color.Transparent, 0.55f to color.copy(alpha = 0.2f), 1f to color))
    // Where the navigation sits over the artwork, before the page scrolls and it turns to glass: a band of
    // fixed height, whatever the artwork's, so its labels and icons hold 3:1 over a bright sky.
    val band = NAVIGATION_SCRIM.toPx()
    drawRect(Brush.verticalGradient(0f to color.copy(alpha = 0.72f), 1f to Color.Transparent, endY = band), size = Size(size.width, band))
    // The page goes on in this tone. Overlapping it by a pixel keeps an edge that falls between pixels (as at
    // 2.625x) from leaving a sliver of the artwork showing through the antialiased bottom row.
    if (edge) drawRect(color, Offset(0f, size.height - 1f), Size(size.width, 2f))
}

/** How much of the text's shade the artwork under the navigation keeps. */
private const val UNDER_NAVIGATION = 0.35f

/** The band at the top of artwork that keeps the navigation over it legible. */
private val NAVIGATION_SCRIM = 160.dp

/** How far below the artwork its atmosphere reaches before the page is plain again. */
private val ATMOSPHERE_FADE = 520.dp

/**
 * How tall the hero is, by what the window is (HOME-08, AC-HOME-06-3): tall enough to be the page's picture and short enough
 * that the title of the first row is in view without scrolling. A phone held upright and a desk give up more of their height than a tablet
 * does; a window that is low (a phone on its side) gives up a little more again, and says less in it ([low]). A
 * television's hero is as it was.
 */
internal object HeroSize {
    /** A window this short is low: its hero keeps one line of description and leaves the rest of the screen to the rows. */
    val LOW = 520.dp

    fun low(form: FormFactor, height: Dp): Boolean = form != FormFactor.TV && height < LOW

    fun of(form: FormFactor, height: Dp): Dp = when {
        low(form, height) -> (height * 0.58f).coerceAtLeast(200.dp)
        form == FormFactor.PHONE -> (height * 0.55f).coerceIn(300.dp, 640.dp)
        // The first row whole beneath it, its captions too, in a maximised 1080p window.
        form == FormFactor.DESKTOP -> (height * 0.54f).coerceIn(340.dp, 660.dp)
        else -> (height * 0.62f).coerceIn(340.dp, 720.dp)
    }
}

/**
 * Which of the hero's suggestions is on show, and whether it may move on by itself (HOME-06). It is kept by identity, so a list
 * that changes under it leaves it where it is while it is still there ([keepOnShow]). It moves on after [HERO_DWELL_MS] without
 * an interaction with the hero; never with reduced motion or a screen reader (moving content they did not ask for: WCAG 2.2.2),
 * while the viewer has paused it, or while the hero is scrolled away.
 */
@androidx.compose.runtime.Stable
internal class HeroCarousel {
    /** The suggestions in order, by identity; set as the page is composed, before anything reads [current]. */
    var ids: List<String> = emptyList()
        private set
    private var onShow by mutableStateOf<String?>(null)
    val count: Int get() = ids.size

    /** Where the one on show is: its place in the list, or the first when it is not there. */
    val current: Int get() = ids.indexOf(onShow).coerceAtLeast(0)
    var paused by mutableStateOf(false)
    /** Bumped by every interaction with the hero, which restarts the wait. */
    var interactions by mutableIntStateOf(0)
        private set
    /** The last change was a swipe, which has slid the picture already: it is not faded as well. */
    var slid by mutableStateOf(false)
        private set

    fun sync(ids: List<String>) {
        this.ids = ids
    }

    /** What is on show stays while it is in the list; otherwise the first is. Never while the list is empty. */
    fun keepOnShow() {
        if (ids.isNotEmpty() && onShow !in ids) onShow = ids.first()
    }

    /** The place [by] steps from the one on show, round the ends. */
    fun neighbour(by: Int): Int = if (count == 0) -1 else (((current + by) % count) + count) % count

    fun show(index: Int) {
        if (count == 0) return
        onShow = ids[neighbour(index - current)]
        slid = false
        interactions++
    }

    fun step(by: Int) = show(current + by)

    /** A swipe's step: the picture slides to its place, so it is not also faded. */
    fun slide(by: Int) {
        show(current + by)
        slid = true
    }

    fun touched() {
        interactions++
    }

    /** A finger rests on the hero (AC-HOME-06-10): it does not move on by itself until the finger is lifted. */
    var held by mutableStateOf(false)

    /** Moves on by itself: not an interaction. */
    fun advance() {
        if (count > 1) {
            onShow = ids[neighbour(1)]
            slid = false
        }
    }
}

/**
 * The hero's picture while a finger drags it, in pixels: positive when it has been dragged to the right, so the suggestion before
 * it shows from the left. Read only where things are drawn, so a drag redraws and recomposes nothing.
 */
@androidx.compose.runtime.Stable
internal class HeroSwipe {
    var offset by mutableFloatStateOf(0f)
    var width by mutableFloatStateOf(0f)
    var settling: kotlinx.coroutines.Job? = null
}

/** Where the two pictures of a swipe meet: the right edge of the one on the left. */
private fun HeroSwipe.seam(): Float = if (offset <= 0f) width + offset else offset

/**
 * How wide the change from one picture to the other is at [seam] of [width]: nothing where a swipe begins and ends, so that it neither
 * starts nor stops with a jump, and up to two fifths of the hero between. Never more than what the picture on the right covers there.
 */
internal fun heroBlend(seam: Float, width: Float): Float =
    minOf(width * HERO_BLEND, seam * (1f - HERO_TRAIL), (width - seam) * 2f).coerceAtLeast(0f)

private const val HERO_BLEND = 0.4f

/** How much of its way the picture on the right moves: less than the finger, so that it reaches under the other's edge. */
private const val HERO_TRAIL = 0.3f

/** The picture on the left of a swipe: it moves with the finger. */
private fun Modifier.heroUnder(swipe: HeroSwipe): Modifier = graphicsLayer { translationX = swipe.seam() - swipe.width }

/**
 * The picture on the right of a swipe, over the other: it comes out of it softly along [heroBlend], where two pictures set edge to
 * edge showed a hard line. Both stay sharp. Drawn on its own first, only while a swipe is on.
 */
private fun Modifier.heroOver(swipe: HeroSwipe): Modifier = graphicsLayer {
    translationX = swipe.seam() * HERO_TRAIL
    compositingStrategy = CompositingStrategy.Offscreen
}.drawWithContent {
    drawContent()
    val seam = swipe.seam()
    val blend = heroBlend(seam, swipe.width)
    // In this picture's own place, which has moved already.
    val end = seam * (1f - HERO_TRAIL)
    drawRect(if (blend < 1f) Brush.horizontalGradient(listOf(Color.Transparent, Color.Black), end - 1f, end) else Brush.horizontalGradient(*HeroBlendStops, startX = end - blend, endX = end), blendMode = BlendMode.DstIn)
}

/** Slow at both ends, so that neither shows as a line. */
private val HeroBlendStops = Array(9) { val at = it / 8f; at to Color.Black.copy(alpha = at * at * (3 - 2 * at)) }

/** How far a drag must go, of the hero's width, to take the next; and how fast a flick, in dp a second, that takes it at once. */
internal const val HERO_SWIPE_SHARE = 1f / 3f
internal const val HERO_FLICK_DP = 600f

/**
 * Where a swipe ends (HOME-06): a flick takes the way it goes; a drag past a third of the width takes the way it was dragged; any
 * other goes back. -1 is the one before (dragged to the right), +1 the one after.
 */
internal fun heroSwipeStep(travel: Float, velocity: Float, width: Float, flick: Float): Int = when {
    abs(velocity) > flick -> if (velocity > 0f) -1 else 1
    width > 0f && abs(travel) > width * HERO_SWIPE_SHARE -> if (travel > 0f) -1 else 1
    else -> 0
}

/**
 * A finger's swipe on the hero. Only a touch: a mouse or a pen is not moved by this. A drag that begins mostly sideways is the
 * hero's, follows the finger, and takes everything it claims, so a button under the finger is not pressed by it; a drag that
 * begins mostly up or down is not touched, and goes to the page and its pull to refresh.
 */
private fun Modifier.heroSwipe(swipe: HeroSwipe, carousel: HeroCarousel, scope: kotlinx.coroutines.CoroutineScope): Modifier = pointerInput(swipe, carousel) {
    val flick = HERO_FLICK_DP.dp.toPx()
    val slop = viewConfiguration.touchSlop
    awaitEachGesture {
        // The Initial pass, before the buttons under the finger see it: a swipe that begins on one is the hero's, and the button
        // never receives the rest of it. A drag that is not sideways is let go untouched.
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        if (down.type != PointerType.Touch || carousel.count < 2) return@awaitEachGesture
        var moved = Offset.Zero
        while (true) {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
            if (!change.pressed || change.isConsumed) return@awaitEachGesture
            moved += change.positionChange()
            if (moved.getDistance() > slop) {
                if (abs(moved.x) <= abs(moved.y) * 1.2f) return@awaitEachGesture
                change.consume()
                break
            }
        }
        val follow = !MotionPolicy.reduced
        swipe.settling?.cancel()
        carousel.touched()
        // Where a drag that interrupts a settling one takes up from, so rapid swipes chain without a jump.
        var travel = swipe.offset + moved.x
        if (follow) swipe.offset = travel
        val tracker = VelocityTracker()
        tracker.addPosition(down.uptimeMillis, down.position)
        while (true) {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
            tracker.addPosition(change.uptimeMillis, change.position)
            if (!change.pressed) break
            travel += change.positionChange().x
            if (follow) swipe.offset = travel
            change.consume()
        }
        val step = heroSwipeStep(travel, tracker.calculateVelocity().x, swipe.width, flick)
        if (step != 0) {
            carousel.slide(step)
            // The new picture comes in from where the old one went: the same place on the screen, continued.
            travel += step * swipe.width
        }
        swipe.offset = if (follow) travel else 0f
        if (swipe.offset != 0f) swipe.settling = scope.launch { animate(swipe.offset, 0f, animationSpec = Motion.heroSwipe.tween()) { value, _ -> swipe.offset = value } }
    }
}

/**
 * A finger resting on the hero holds it (AC-HOME-06-10) from the moment it touches until it is lifted, whether it then swipes, presses
 * a button or stays still. It only watches: nothing is consumed, so the swipe and the buttons see the touch as before.
 */
private fun Modifier.heldByAFinger(carousel: HeroCarousel): Modifier = pointerInput(carousel) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        if (down.type != PointerType.Touch) return@awaitEachGesture
        carousel.held = true
        try {
            while (true) {
                val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) break
            }
        } finally {
            carousel.held = false
            carousel.touched()
        }
    }
}

/**
 * The dots are reached across from the hero's buttons (right from the last), never on the way up from the rows: arriving from below,
 * focus goes on to the hero's main action, as it did before there were dots (B-013, B-062).
 */
private fun Modifier.arrivingFromBelowGoesTo(main: androidx.compose.ui.focus.FocusRequester): Modifier =
    focusProperties {
        onEnter = {
            if (requestedFocusDirection == androidx.compose.ui.focus.FocusDirection.Up) {
                cancelFocusChange()
                main.requestFocus()
            }
        }
    }.focusGroup()

/** What one layer of the hero's crossfade draws. */
internal data class HeroPicture(val title: String, val image: ImageBitmap?, val poster: ImageBitmap?)

/** A suggestion with its picture. */
internal data class HeroSlide(val suggestion: HeroSuggestion, val picture: HeroPicture)

@Composable
private fun rememberHeroPicture(card: MediaCard?, aspect: Float, width: Dp): HeroPicture? {
    val image = rememberArtwork(card?.let { ArtworkChoice.landscape(it.wide, it.poster, aspect) }.orEmpty(), width)
    val poster = rememberArtwork(card?.poster, 220.dp)
    return card?.let { HeroPicture(it.title, image, poster) }
}

/** How long a suggestion stays before the next, without an interaction, until a profile chooses for itself ([HeroInterval]). */
internal const val HERO_DWELL_MS = 8_000L

/** The work Home opens on, over its backdrop (or one generated in the color of its poster, or its title). */
@Composable
private fun Hero(
    app: AppState,
    slide: HeroSlide,
    before: HeroSlide?,
    after: HeroSlide?,
    tone: () -> Color,
    height: Dp,
    away: Boolean,
    low: Boolean,
    carousel: HeroCarousel,
    titles: List<String>,
    onScreen: () -> Boolean = { true },
) {
    val card = slide.suggestion.card
    val layout = LocalLayout.current
    val compact = layout.formFactor == FormFactor.PHONE
    val accessibility = LocalAccessibility.current
    val reduce = MotionPolicy.reduced
    val hover = remember { MutableInteractionSource() }
    val hovered by hover.collectIsHoveredAsState()
    // The hero's main action: where focus coming up from the rows goes, even past the dots level with it.
    val main = remember { androidx.compose.ui.focus.FocusRequester() }
    val next = remember { androidx.compose.ui.focus.FocusRequester() }
    val swipe = remember { HeroSwipe() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(hovered) { if (hovered) carousel.touched() }
    // Moving on by itself: only where it may (above), and only after a quiet spell.
    // Focus anywhere in the hero holds it, as the pointer over it and a finger on it do (AC-HOME-06-10); each lets go into a whole
    // new wait, never a change at once.
    var focusedIn by remember { mutableStateOf(false) }
    val dwell = app.heroInterval.millis
    val rotates = dwell != null && carousel.count > 1 && !reduce && !accessibility.screenReader && !carousel.paused && !hovered && !focusedIn && !carousel.held
    LaunchedEffect(rotates, dwell, carousel.current, carousel.interactions) {
        if (!rotates || dwell == null) return@LaunchedEffect
        // A whole wait in sight: one that is scrolled away, or whose window is not shown, begins it again when it is back.
        snapshotFlow { onScreen() && app.windowShown }.collectLatest { seen ->
            if (seen) {
                kotlinx.coroutines.delay(dwell)
                carousel.advance()
            }
        }
    }
    // Which side a drag is showing from: only a change of side recomposes, never a move of the finger.
    val side by remember { derivedStateOf { if (swipe.offset > 0f) -1 else if (swipe.offset < 0f) 1 else 0 } }
    val beside = if (side < 0) before else if (side > 0) after else null
    // A remote reaches the arrow beside the buttons with one press (H13): the dots are not stops on the way.
    val directional = layout.formFactor == FormFactor.TV || layout.sizesFor == dev.reflux.core.input.InputModality.DIRECTIONAL
    // A phone puts its place among the suggestions on the buttons' line, at its end, where it fits beside them, and
    // under the words only where it does not ([ButtonsAndDots]); a tablet, a desktop and a television keep them bottom right. On a touch
    // screen a phone shows no arrows: a swipe moves on, and each dot is a tap to its suggestion (the way that needs no drag, WCAG
    // 2.5.7); the pause stays (2.2.2). A phone driven by keys or a controller keeps them.
    val touch = layout.sizesFor == dev.reflux.core.input.InputModality.TOUCH
    val arrows = !(compact && touch)
    // How wide the buttons are: what is bottom right keeps clear of them, whatever the window and the interface's size.
    var buttonsWidth by remember { mutableIntStateOf(0) }
    val beyond = with(LocalDensity.current) { buttonsWidth.toDp() } + layout.safeMarginDp.dp + LocalChromeInsets.current.contentStart + 20.dp
    val control = if (touch) maxOf(32f, layout.minTargetDp).dp else 32.dp
    val others = control * ((if (arrows) 2 else 0) + (if (reduce) 0 else 1))
    // At the largest text not even a count fits beside the buttons (B-330): it goes above them then, as on a phone.
    val density = LocalDensity.current
    val crowded by remember(beyond, others, density) {
        derivedStateOf { swipe.width > 0f && with(density) { swipe.width.toDp() } - beyond - layout.safeMarginDp.dp < COUNTER_LEAST * density.fontScale.coerceAtLeast(1f) + others }
    }
    val dotsWithButtons = compact || crowded
    val toNext = if (directional && !compact && carousel.count > 1) Modifier.focusProperties { right = next } else Modifier
    // At least this tall: a large text size makes it taller rather than running its words up under the navigation.
    Box(
        Modifier.fillMaxWidth().heightIn(min = height).hoverable(hover).onFocusChanged {
            if (it.hasFocus || focusedIn) carousel.touched()
            focusedIn = it.hasFocus
        }.heldByAFinger(carousel)
            .onSizeChanged { swipe.width = it.width.toFloat() }.heroSwipe(swipe, carousel, scope),
    ) {
        // Each layer draws its own suggestion's picture, so the old one fades out under the new; a picture arriving for the
        // suggestion on show replaces it in place. One picture per suggestion is kept, at most ten. A swipe slides instead.
        Box(Modifier.matchParentSize().clipToBounds()) {
            val live = slide.picture
            val pictures = remember { HashMap<Any, HeroPicture>() }
            androidx.compose.runtime.SideEffect { pictures[card.id] = live }
            Box(Modifier.matchParentSize().then(if (beside == null) Modifier else if (side > 0) Modifier.heroUnder(swipe) else Modifier.zIndex(1f).heroOver(swipe))) {
                androidx.compose.animation.Crossfade(
                    card.id, Modifier.matchParentSize(),
                    animationSpec = if (carousel.slid) snap() else Motion.heroPicture.tween(), label = "hero",
                ) { id ->
                    val shown = if (id == card.id) live else pictures[id] ?: live
                    ArtworkImage(shown.image, Modifier.fillMaxSize(), alignment = Alignment.TopCenter) { TitleBackdrop(shown.title, poster = shown.poster) }
                }
            }
            if (beside != null) {
                Box(Modifier.matchParentSize().then(if (side > 0) Modifier.zIndex(1f).heroOver(swipe) else Modifier.heroUnder(swipe))) {
                    ArtworkImage(beside.picture.image, Modifier.fillMaxSize(), alignment = Alignment.TopCenter) { TitleBackdrop(beside.picture.title, poster = beside.picture.poster) }
                }
            }
        }
        Box(Modifier.matchParentSize().artworkScrims(tone, left = 0.9f, right = 0f, start = LocalChromeInsets.current.contentStart, travel = dev.reflux.ui.LocalNavigationTravel.current))
        Column(
            Modifier.align(Alignment.BottomStart).besideNavigation().padding(start = LocalChromeInsets.current.contentStart).padding(horizontal = layout.safeMarginDp.dp)
                .padding(top = if (compact && !low) maxOf(LocalChromeInsets.current.top, 56.dp) else LocalChromeInsets.current.top, bottom = 4.dp).widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp),
        ) {
            val inProgress = card.entry.watchState?.inProgress == true
            // The words change with the suggestion; the buttons below stay, so focus on them stays where it is. In a swipe they
            // follow the finger as the picture does, and give way to the next one's. Not a live region: Reflux has one, for its
            // notices. A screen reader hears which suggestion is on show from the dots.
            Box {
                HeroWords(slide.suggestion, away, compact, low, inProgress, Modifier.graphicsLayer { translationX = swipe.offset; alpha = swipe.fade() })
                if (beside != null) {
                    Box(
                        Modifier.matchParentSize().wrapContentHeight(Alignment.Top, unbounded = true).clearAndSetSemantics { }
                            .graphicsLayer { translationX = swipe.offset - sign(swipe.offset) * swipe.width; alpha = 1f - swipe.fade() },
                    ) { HeroWords(beside.suggestion, away, compact, low, beside.suggestion.card.entry.watchState?.inProgress == true) }
                }
            }
            val many = dotsWithButtons && carousel.count > 1
            val playWords = if (inProgress) "Resume" else "Play"
            HeroLine(
                playWords.takeIf { !away }, "Sources".takeIf { away }, if (many) carousel.count else 0, others, shortens = compact,
                strip = { form -> HeroDots(carousel, titles, reduce, Modifier.arrivingFromBelowGoesTo(main), next, arrows, counter = form != HeroStrip.DOTS, stacked = form == HeroStrip.STACKED) },
                modifier = Modifier.padding(top = 8.dp),
            ) { fit ->
            Row(Modifier.onSizeChanged { buttonsWidth = it.width }, horizontalArrangement = Arrangement.spacedBy(HERO_GAP)) {
                // Home starts on the hero's main action; where it cannot play now, on Details beside it (B-062): a disabled
                // button cannot take focus, which left a television's focus in the navigation with nothing to its right.
                val playable = !card.offline
                // Where focus was here is where it comes back to, as with every card below (B2-018).
                val play = rememberFocusReturn("hero/play")
                val details = rememberFocusReturn("hero/details")
                // With every work away there is nothing to press Play on: Details, and the way to what is wrong.
                if (!away) {
                    Button(playWords, { app.play(card.id) }, Modifier.widthIn(max = fit.main).then(if (playable) Modifier.initialFocus().focusRequester(main) else Modifier).then(play.modifier), icon = Icon.PLAY, style = ButtonStyle.PRIMARY, enabled = playable, snug = fit.snug)
                }
                val toDetails = { app.navigator.open(Destination.Details(card.detailsId)); Unit }
                val asDetails = (if (playable && !away) Modifier else Modifier.initialFocus().focusRequester(main)).then(details.modifier).then(if (away) Modifier else toNext)
                if (fit.brief) IconButton(Icon.INFO, "Details", toDetails, asDetails, glass = true, iconSize = 20.dp) else Button("Details", toDetails, asDetails)
                if (away) {
                    val sources = rememberFocusReturn("hero/sources")
                    Button("Sources", { sources.leaving(); app.navigator.open(Destination.Sources) }, sources.modifier.then(toNext), style = ButtonStyle.QUIET)
                }
            }
            }
        }
        // Bottom right, level with the buttons, wherever the hero is larger than a phone's.
        if (!dotsWithButtons && carousel.count > 1) {
            HeroDots(
                carousel, titles, reduce,
                Modifier.align(Alignment.BottomEnd).padding(start = beyond, end = layout.safeMarginDp.dp, bottom = 10.dp).arrivingFromBelowGoesTo(main), next, arrows, countsWhereNarrow = true,
            )
        }
    }
}

/** How much of the words is left while they travel with a finger: all at rest, none by the time the picture is half away. */
private fun HeroSwipe.fade(): Float = if (width <= 0f) 1f else (1f - abs(offset) / (width * 0.5f)).coerceIn(0f, 1f)

/**
 * What the hero says of a suggestion: why it is there, its name, a line of facts, its description. In a window that is [low] the
 * name and the description are one line each; with every work away it says so in words.
 */
@Composable
private fun HeroWords(suggestion: HeroSuggestion, away: Boolean, compact: Boolean, low: Boolean, inProgress: Boolean, modifier: Modifier = Modifier) {
    val card = suggestion.card
    Column(modifier, verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp)) {
        // The title speaks for itself; why it is here is said above it, quietly (HOME-05).
        val reason = suggestion.reason ?: "Continue watching".takeIf { inProgress }
        if (reason != null) Text(reason, style = LocalTypography.current.metadata, color = RefluxColors.contentSecondary, maxLines = 1)
        Text(card.title, Modifier.heading(), style = LocalTypography.current.display, maxLines = if (low) 1 else 2, wholeWords = true)
        val facts = (listOfNotNull("Not connected".takeIf { card.offline }, card.caption.takeIf { card.detailsId != card.id }) + Formatting.facts(card.entry) +
            listOfNotNull(Formatting.remaining(card.entry.watchState))).distinct()
        if (facts.isNotEmpty()) Text(facts.joinToString("  ·  "), style = LocalTypography.current.metadata, color = RefluxColors.contentSecondary, maxLines = 1)
        if (!suggestion.overview.isNullOrBlank()) Text(suggestion.overview, Modifier.widthIn(max = 540.dp), color = RefluxColors.contentSecondary, maxLines = if (low) 1 else if (compact) 2 else 3)
        // A phone says it once, in the facts ("Not connected") and by its buttons (Details and Sources, no Play); a larger hero has
        // the room to say it in words as well.
        if (away && !compact) Text("None of your sources is connected, so none of these can be played now.", Modifier.widthIn(max = 540.dp), style = LocalTypography.current.metadata, color = RefluxColors.contentSecondary, maxLines = 2)
    }
}

/**
 * The hero's place among its suggestions (K): a dot each, the one on show longer and lit, each one a way to it; a step back and
 * a step on beside them; and a pause for the moving on. Every one is a control of its own, for every input: a pointer and a
 * finger take them, focus moves along them with the arrows and the D-pad. The dots are drawn small, with a full target. A finger
 * has the dots in one small strip with the arrows and the pause at a finger's size (H8); the arrows and the pause are a way
 * that needs no gesture (WCAG 2.5.1, 2.5.7). [next] is the arrow a remote reaches from the buttons in one press (H13).
 */
@Composable
private fun HeroDots(carousel: HeroCarousel, titles: List<String>, reduce: Boolean, modifier: Modifier = Modifier, next: FocusRequester? = null, arrows: Boolean = true, counter: Boolean = false, /** The count over the pause, where a line has room for one control only. */ stacked: Boolean = false, /** A count in place of the dots where they do not fit. */ countsWhereNarrow: Boolean = false) {
    androidx.compose.foundation.layout.BoxWithConstraints(modifier) {
    // Ten suggestions are wider than a small phone: the dots stand closer then, and the controls after them keep their room.
    val controls = (if (arrows) 2 else 0) + (if (reduce) 0 else 1)
    // As wide as a compact IconButton is: a finger's target, or what it is drawn as.
    val layout = LocalLayout.current
    val touch = layout.sizesFor == dev.reflux.core.input.InputModality.TOUCH
    val control = if (touch) maxOf(32f, layout.minTargetDp).dp else 32.dp
    val room = (maxWidth - control * controls) / carousel.count.coerceAtLeast(1)
    val gap = if (room >= 28.dp) 2.dp else 0.dp
    val counted = counter || countsWhereNarrow && room < DOT_LEAST
    val slot = (room - gap * 2).coerceIn(DOT_LEAST, 26.dp)
    if (stacked) Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HeroCounter(carousel, titles, STACKED_LEAST)
        if (!reduce) HeroPause(carousel, STACKED_LEAST)
    } else Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
        if (arrows) IconButton(Icon.BACK, "Previous suggestion", { carousel.step(-1) }, size = 32.dp, iconSize = 14.dp, compact = true, drawn = 28.dp, tint = RefluxColors.contentSecondary)
        if (counted) HeroCounter(carousel, titles, control)
        if (!counted) for (index in 0 until carousel.count) {
            val on = index == carousel.current
            val width by androidx.compose.animation.core.animateDpAsState(if (on) 18.dp else 6.dp, Motion.heroMark.tween(), label = "dot")
            Pressable(
                { carousel.show(index) },
                Modifier.size(width = slot, height = 32.dp).semantics {
                    contentDescription = "Suggestion ${index + 1} of ${carousel.count}: ${titles.getOrElse(index) { "" }}"
                    selected = on
                },
                CircleShape,
                lift = 0f,
                inset = 6.dp,
            ) { _, _ ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(width = width, height = 6.dp).background(if (on) RefluxColors.contentPrimary else RefluxColors.contentTertiary, CircleShape))
                }
            }
        }
        if (arrows) IconButton(Icon.CHEVRON_RIGHT, "Next suggestion", { carousel.step(1) }, if (next != null) Modifier.focusRequester(next) else Modifier, size = 32.dp, iconSize = 14.dp, compact = true, drawn = 28.dp, tint = RefluxColors.contentSecondary)
        if (!reduce) {
            IconButton(
                if (carousel.paused) Icon.PLAY else Icon.PAUSE,
                if (carousel.paused) "Move through suggestions" else "Stop moving through suggestions",
                { carousel.paused = !carousel.paused },
                size = 32.dp, iconSize = 12.dp, compact = true, drawn = 28.dp, tint = RefluxColors.contentSecondary,
            )
        }
    }
    }
}

/** The narrowest a dot's target is drawn, when many suggestions share the width. */
private val DOT_LEAST = 14.dp

/** The pause no taller than half a line, for the count to stand over it: still what a target has to be at least (WCAG 2.5.8). */
@Composable
private fun HeroPause(carousel: HeroCarousel, height: Dp) {
    val name = if (carousel.paused) "Move through suggestions" else "Stop moving through suggestions"
    Pressable({ carousel.paused = !carousel.paused }, Modifier.size(width = STACKED_WIDTH, height = height).semantics { contentDescription = name }, CircleShape, lift = 0f) { _, _ ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { dev.reflux.ui.components.Icon(if (carousel.paused) Icon.PLAY else Icon.PAUSE, size = 12.dp, tint = RefluxColors.contentSecondary) }
    }
}

private val STACKED_LEAST = 24.dp
private val STACKED_WIDTH = 48.dp

/** Room a count of the suggestions needs beside the buttons: "10 / 10" at the text sizes a phone allows the hero, with its padding. */
private val COUNTER_LEAST = 72.dp

/**
 * Where the hero is among its suggestions, as a count ("3 / 10"), for a phone whose dots would not fit beside the buttons. One
 * target at least a finger's size; a tap moves on to the next, as a swipe does. A screen reader hears which suggestion is on show,
 * and that a tap moves on.
 */
@Composable
private fun HeroCounter(carousel: HeroCarousel, titles: List<String>, target: Dp) {
    val at = carousel.current
    Pressable(
        { carousel.step(1) },
        Modifier.heightIn(min = target).widthIn(min = target).semantics {
            contentDescription = "Suggestion ${at + 1} of ${carousel.count}: ${titles.getOrElse(at) { "" }}"
            selected = true
        },
        CircleShape,
        lift = 0f,
        actionLabel = "Next suggestion",
    ) { _, _ ->
        val figures = LocalTypography.current.metadata
        // Over its pause it takes no more than the size of its figures, which have nothing below their line: a font's own room above and
        // below would make the two of them taller than the button beside them in large text.
        val size = if (target == STACKED_LEAST) Modifier.height(with(LocalDensity.current) { maxOf(target, figures.fontSize.toDp()) }).wrapContentHeight(unbounded = true) else Modifier.heightIn(min = target).padding(horizontal = COUNT_INSET)
        Box(size, contentAlignment = Alignment.Center) {
            // As wide on the first as on the last, so that nothing beside it moves as the suggestions do.
            Text("${carousel.count} / ${carousel.count}", Modifier.clearAndSetSemantics { }.graphicsLayer { alpha = 0f }, style = figures, maxLines = 1, figures = true)
            Text("${at + 1} / ${carousel.count}", style = figures, color = RefluxColors.contentSecondary, maxLines = 1, figures = true)
        }
    }
}

/** How the hero's place among its suggestions is shown beside its buttons, the roomiest first. */
internal enum class HeroStrip { DOTS, COUNT, STACKED }

/** What fits on the hero's one line: [strip] beside the buttons, "Details" as its icon where [brief]; or [above], where nothing does. */
internal data class HeroFit(val strip: HeroStrip, val brief: Boolean = false, val above: Boolean = false, /** The most the main button may take, its words no smaller than any button's. */ val main: Dp = Dp.Unspecified) {
    /** The main button closer to its words, for that room. */
    val snug: Boolean get() = main != Dp.Unspecified
}

/**
 * What the hero's line holds in [room] (B-351). The buttons and the way through the suggestions stay on one line whatever the main
 * button says: first the dots give way to a count, then "Details" to its icon where it may ([shortens]), then the count stands over
 * its pause, and last the main button closes on its words, no smaller than any other button's. Only where that
 * leaves no room either (a label of thirteen letters or more on the narrowest phone, longer than any it has) is there a line above. [least] is that smallest main button.
 */
internal fun heroFit(room: Dp, main: Dp, least: Dp, details: Dp, icon: Dp, dots: Dp, count: Dp, stacked: Dp, shortens: Boolean): HeroFit {
    val words = room - main - details - HERO_APART
    val brief = room - main - icon - HERO_APART
    return when {
        words >= dots -> HeroFit(HeroStrip.DOTS)
        words >= count -> HeroFit(HeroStrip.COUNT)
        shortens && brief >= count -> HeroFit(HeroStrip.COUNT, brief = true)
        shortens && brief >= stacked -> HeroFit(HeroStrip.STACKED, brief = true)
        shortens && room - least - icon - HERO_APART >= stacked -> HeroFit(HeroStrip.STACKED, brief = true, main = room - icon - HERO_APART - stacked - HERO_GAP)
        else -> HeroFit(HeroStrip.COUNT, above = true)
    }
}

/** Between the hero's buttons, and between them and what stands at the end of their line. */
private val HERO_GAP = 12.dp
private val HERO_APART = 8.dp
private val COUNT_INSET = 10.dp

/**
 * The hero's buttons, and at the end of their line its place among [count] suggestions, in the form that fits ([heroFit]). The widths
 * are those of the words themselves, known before anything is drawn, so one form is made and nothing jumps. [main] is what the main
 * button says and [beyond] what a third one does, where there is one; [controls] is the room the arrows and the pause take.
 */
@Composable
internal fun HeroLine(main: String?, beyond: String?, count: Int, controls: Dp, shortens: Boolean, strip: @Composable (HeroStrip) -> Unit, modifier: Modifier = Modifier, buttons: @Composable (HeroFit) -> Unit) {
    if (count <= 1) return Box(modifier) { buttons(HeroFit(HeroStrip.COUNT)) }
    val third = beyond?.let { rememberButtonWidth(it, icon = false, ButtonStyle.QUIET) + HERO_GAP } ?: 0.dp
    val mainWidth = (main?.let { rememberButtonWidth(it, icon = true) + HERO_GAP } ?: 0.dp) + third
    val mainLeast = (main?.let { rememberButtonWidth(it, icon = true, snug = true) + HERO_GAP } ?: 0.dp) + third
    val details = rememberButtonWidth("Details", icon = false)
    val measurer = rememberTextMeasurer()
    val figures = LocalTypography.current.metadata.copy(fontFeatureSettings = dev.reflux.ui.theme.TABULAR_FIGURES)
    val density = LocalDensity.current
    val counted = remember(count, figures, density) { with(density) { measurer.measure("$count / $count", figures, maxLines = 1, softWrap = false, density = density).size.width.toDp() } }
    BoxWithConstraints(modifier) {
        val icon = maxOf(40f, minOf(LocalLayout.current.minTargetDp, 56f)).dp
        val fit = heroFit(maxWidth, mainWidth, mainLeast, details, icon, DOT_LEAST * count + controls, maxOf(counted + COUNT_INSET * 2, 48.dp) + controls, maxOf(counted, STACKED_WIDTH), shortens)
        if (fit.above) Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { strip(fit.strip); buttons(fit) }
        else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            buttons(fit)
            Box(Modifier.weight(1f).padding(start = HERO_APART), contentAlignment = Alignment.CenterEnd) { strip(fit.strip) }
        }
    }
}

/** How long a row that is come back to keeps its place: a third of a second, by when the page has its focus. */
private const val RETURN_FRAMES = 20

/** How many cards of a row are made ready past its edge, and how many of a row that is not in view yet. */
private const val CARDS_AHEAD = 4
private const val CARDS_IN_VIEW = 9

/** What the card at [index] shows, and how wide: as [PosterCard], [WideCard] and [dev.reflux.ui.components.EpisodeWideCard] ask for it. */
private fun HomeRowModel.pictureOf(index: Int, layout: dev.reflux.design.LayoutProfile): Pair<List<dev.reflux.core.model.ArtworkLocator>, Dp>? {
    val card = cards.getOrNull(index) ?: return null
    return when {
        wide && id == "episodes" -> null
        wide -> ArtworkChoice.landscape(card.wide, card.poster, 16f / 9f) to (layout.posterWidthDp * 1.9f).dp
        else -> ArtworkChoice.portrait(card.poster, card.wide) to layout.posterWidthDp.dp
    }
}

@Composable
private fun RowSection(app: AppState, row: HomeRowModel) {
    val layout = LocalLayout.current
    val margin = layout.safeMarginDp.dp
    val state = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    // See all belongs to its row (B-007): up from any of the row's cards is its See all, and down from See all is back
    // into this row, where focus was in it, never the next row's See all. Moving down card by card is unchanged.
    val seeAll = remember { FocusRequester() }
    val seeAllReturn = rememberFocusReturn("${row.id}/see-all")
    val hasSeeAll = row.seeAll != null
    // Each card's requester, and the card focus was last on in this row: down from See all goes back to it, or to the
    // first card in view. Decided when Down is pressed, so it is always a card that is there.
    val requesters = remember { HashMap<String, FocusRequester>() }
    var lastInRow by remember { mutableStateOf<String?>(null) }
    val intoRow = {
        val visible = state.layoutInfo.visibleItemsInfo.map { it.key }
        val key = lastInRow?.takeIf { it in visible } ?: visible.firstOrNull { it in requesters }
        key?.let(requesters::get) ?: FocusRequester.Default
    }
    // A row's order changes under the viewer: a film just played becomes the first of Continue Watching. The row keeps its place, so
    // the card with focus, or the one to come back to, may no longer be in view: the row then goes to it (B-238).
    var hasFocus by remember { mutableStateOf(false) }
    val entry = dev.reflux.ui.components.LocalFocusEntry.current
    val screen = dev.reflux.ui.components.LocalFocusScreen.current
    val cameBackTo = remember(entry, screen) { entry?.left?.get(screen)?.takeIf { it.startsWith("${row.id}/") }?.removePrefix("${row.id}/") }
    var arrived by remember { mutableStateOf(false) }
    // Where the row was when it was left.
    val cameAt = remember { state.firstVisibleItemIndex to state.firstVisibleItemScrollOffset }
    val order = row.cards.map { it.id.value }
    // A row at its start stays there: a film that has just arrived is its first card, in sight. Left to itself the list keeps the card
    // that was first, and the new one is off the edge (B-263). Not under a viewer who is moving along the row.
    remember(order) {
        if (!hasFocus && cameBackTo.let { arrived || it == null } && state.firstVisibleItemIndex == 0 && state.firstVisibleItemScrollOffset == 0) state.requestScrollToItem(0)
        order
    }
    LaunchedEffect(order) {
        val wanted = if (hasFocus) lastInRow else cameBackTo.takeIf { !arrived }
        arrived = true
        val index = order.indexOf(wanted)
        if (index < 0) return@LaunchedEffect
        // Android's own focus lands on the first card in sight on the way back, and the row begins to go to that card (B-288). It
        // stays where it was until the card come back to has the focus, or the viewer moves on.
        if (!hasFocus && wanted == cameBackTo) repeat(RETURN_FRAMES) {
            androidx.compose.runtime.withFrameNanos { }
            if (lastInRow != null && lastInRow != wanted) return@LaunchedEffect
            if ((state.firstVisibleItemIndex to state.firstVisibleItemScrollOffset) != cameAt) state.scrollToItem(cameAt.first, cameAt.second)
        } else androidx.compose.runtime.withFrameNanos { }
        if (state.layoutInfo.visibleItemsInfo.none { it.key == wanted && it.offset + it.size > 0 && it.offset < state.layoutInfo.viewportEndOffset }) state.scrollToItem(index)
    }
    PreparesArtwork(
        count = row.cards.size, ahead = CARDS_AHEAD, behind = 1, key = row.cards,
        view = { state.layoutInfo.visibleItemsInfo.let { seen -> if (seen.isEmpty()) IntRange.EMPTY else seen.first().index..seen.last().index } },
        picture = { index -> row.pictureOf(index, layout) },
    )
    KeepsPlaceAsCardsChange(state) { entry?.left?.get(screen)?.takeIf { it.startsWith("${row.id}/") }?.removePrefix("${row.id}/") }
    Column {
        SectionHeader(
            row.title,
            Modifier.padding(horizontal = margin),
            action = "See all".takeIf { hasSeeAll },
            actionModifier = Modifier.focusRequester(seeAll).focusProperties { down = intoRow() }.then(seeAllReturn.modifier),
            onAction = { row.seeAll?.let { app.navigator.open(dev.reflux.ui.state.seeAllDestination(row.title, it)) } },
            reason = row.reason,
        )
        Box(Modifier.hoverable(interaction)) {
            // Focus moving along the row keeps the next card in view instead of stopping at the window edge.
            FocusScrollInsets(start = margin, end = margin) {
                LazyRow(
                    Modifier.onFocusChanged { hasFocus = it.hasFocus && entry?.unchosen != true },
                    state = state,
                    // Vertical padding leaves room for the focus lift and ring, which would otherwise reach the section's
                    // title above (B-009); the words under a lifted card step down with it.
                    contentPadding = PaddingValues(horizontal = margin, vertical = maxOf(14.dp, dev.reflux.ui.components.liftReach(layout.posterWidthDp.dp * 1.5f, layout.focusScale) + 2.dp)),
                    horizontalArrangement = Arrangement.spacedBy(layout.gutterDp.dp),
                ) {
                    items(row.cards, key = { it.id.value }) { card ->
                        val own = remember(card.id.value) { FocusRequester().also { requesters[card.id.value] = it } }
                        androidx.compose.runtime.DisposableEffect(card.id.value) { onDispose { requesters.remove(card.id.value) } }
                        val up = Modifier.focusRequester(own).onFocusChanged {
                            // Not what the platform placed for the moment before the card come back to has it (B-288).
                            if (it.hasFocus && entry?.unchosen != true) { lastInRow = card.id.value; hasFocus = true }
                        }
                            .then(if (hasSeeAll) Modifier.focusProperties { this.up = seeAll } else Modifier)
                        if (row.wide && row.id == "episodes") {
                            dev.reflux.ui.components.EpisodeWideCard(card, { app.navigator.open(Destination.Details(card.detailsId)) }, up, focusKey = "${row.id}/${card.id.value}")
                        } else if (row.wide) {
                            WideCard(card, { if (row.id == "continue") app.play(card.id) else app.navigator.open(Destination.Details(card.detailsId)) }, up, focusKey = "${row.id}/${card.id.value}")
                        } else {
                            // The same work can be in several rows; focus returns to the one it was opened from.
                            PosterCard(card, { app.navigator.open(Destination.Details(card.detailsId)) }, up, focusKey = "${row.id}/${card.id.value}")
                        }
                    }
                }
            }
            // A mouse has no sideways wheel, so a row under the pointer offers to page: only while the mouse is the input
            // in use (B-073). A mouse resting over the row while a controller or the keys move is not using it, as a card
            // under it is not lifted (B-042); the arrows fade, and come back when the mouse moves.
            val pointing = hovered && layout.modality == dev.reflux.core.input.InputModality.POINTER
            fun page(direction: Int) {
                scope.launch { state.animateScrollBy(direction * state.layoutInfo.viewportSize.width * 0.8f, Motion.navigation.tween()) }
            }
            RowPager(pointing && state.canScrollBackward, Icon.BACK, "Earlier in ${row.title}", Modifier.align(Alignment.CenterStart).padding(start = margin / 4)) { page(-1) }
            RowPager(pointing && state.canScrollForward, Icon.CHEVRON_RIGHT, "More of ${row.title}", Modifier.align(Alignment.CenterEnd).padding(end = margin / 4)) { page(1) }
        }
    }
}

@Composable
private fun RowPager(visible: Boolean, icon: Icon, description: String, modifier: Modifier, onClick: () -> Unit) {
    AnimatedVisibility(visible, modifier, enter = fadeIn(Motion.controlsShow.tween()), exit = fadeOut(Motion.controlsHide.tween())) {
        // Level with the artwork rather than with the captions under it.
        IconButton(icon, description, onClick, Modifier.padding(bottom = 44.dp), size = 44.dp, glass = true)
    }
}

/**
 * A quiet light behind screens that have no artwork of their own, so an empty state still has depth: a
 * neutral glow from above, as if from a screen just out of view, and nothing else.
 */
@Composable
internal fun AmbientBackdrop() {
    Box(
        Modifier.fillMaxSize().drawBehind {
            drawRect(Brush.radialGradient(listOf(States.layer(0.075f), Color.Transparent), Offset(size.width * 0.5f, 0f), size.maxDimension * 0.6f))
            drawRect(Brush.radialGradient(listOf(States.layer(0.025f), Color.Transparent), Offset(size.width * 0.5f, size.height), size.maxDimension * 0.45f))
        },
    )
}

/**
 * The first-run screen, and what Home shows while there is nothing to browse. One action: choose a folder.
 * Everything after that is automatic.
 */
@Composable
internal fun EmptyLibrary(app: AppState, sources: List<SourceRecord>) {
    val activity by app.activity.collectAsState()
    AmbientBackdrop()
    val insets = LocalChromeInsets.current
    Box(Modifier.fillMaxSize().besideNavigation().padding(start = insets.contentStart, top = insets.top, bottom = insets.bottom), contentAlignment = Alignment.Center) {
            // Being read, or not asked yet and never read: neither is an empty library.
            val working = activityLabel(activity, app.activeProfile?.id)
                ?: "Connecting".takeIf { sources.any { it.availability == Availability.UNKNOWN && it.lastScanAtEpochMs == null } }
            val offline = sources.isNotEmpty() && sources.all { it.availability == Availability.UNAVAILABLE }
            val (headline, body) = when {
                sources.isEmpty() -> "Point Reflux at your media" to
                    "Choose a folder with your movies and shows. Reflux works out what is in it, finds artwork and details, " +
                    "and builds your library. Your files are never renamed, moved, or changed."
                working != null -> "Building your library" to "$working…"
                offline -> "Your media isn't connected" to
                    "Reflux can't reach ${sources.joinToString { it.displayName }} right now. Reconnect it and your library appears here."
                // Read, and kept out of the library by the viewer: nothing says it is empty (B-244).
                sources.none { it.included } -> "Your sources are switched off" to
                    "${sources.joinToString { it.displayName }}: not in your library. Turn on \"In your library\" in Sources and its movies and shows appear here."
                else -> "Nothing to watch here yet" to
                    "No movies or shows were found in ${sources.filter { it.included }.joinToString { it.displayName }}. Add another folder, or add media to this one and it shows up by itself."
            }
            // The brand's motion where it means something: the mark drawing itself to welcome a first run, and flowing
            // while a library is genuinely being built.
            EmptyState(headline, body, Modifier.widthIn(max = 520.dp).padding(24.dp), centered = true, mark = { when {
                sources.isEmpty() -> dev.reflux.ui.components.RefluxMarkDrawIn(Modifier.padding(bottom = 6.dp), size = 64.dp)
                working != null -> dev.reflux.ui.components.RefluxLoader(Modifier.padding(bottom = 6.dp), size = 64.dp, label = "Building your library", delayMs = 0)
            } }) {
            Button(
                if (sources.isEmpty()) "Choose a folder" else "Add another folder",
                { app.addFolder() },
                Modifier.initialFocus(),
                icon = Icon.FOLDER,
                style = ButtonStyle.PRIMARY,
            )
            // The fastest way in is a folder; a server or a share is one step aside, not in the way. Back from either comes
            // back to it for a controller, not to the navigation (B-155, the Pad 7's fresh installation).
            when {
                sources.isEmpty() && app.platform.connections?.kinds?.isNotEmpty() == true -> {
                    val back = dev.reflux.ui.components.rememberFocusReturn("home/empty/connect")
                    Button("Connect a server or share", { back.leaving(); app.navigator.open(Destination.AddSource) }, back.modifier, style = ButtonStyle.QUIET)
                }
                sources.isNotEmpty() -> {
                    val back = dev.reflux.ui.components.rememberFocusReturn("home/empty/sources")
                    Button("Media sources", { back.leaving(); app.navigator.open(Destination.Sources) }, back.modifier, style = ButtonStyle.QUIET)
                }
            }
        }
    }
}
