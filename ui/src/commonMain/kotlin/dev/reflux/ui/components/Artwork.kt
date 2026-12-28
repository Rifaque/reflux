package dev.reflux.ui.components

import kotlin.math.roundToInt
import androidx.compose.ui.layout.layout
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Shapes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.foundation.hoverable
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.semantics.testTag
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.unit.Density
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import dev.reflux.core.model.ArtworkLocator
import androidx.compose.runtime.DisposableEffect
import dev.reflux.design.Argb
import dev.reflux.design.ArtworkAtmosphere
import dev.reflux.design.FormFactor
import dev.reflux.design.Materials
import dev.reflux.design.Palette
import dev.reflux.ui.theme.LocalMaterialBackdrop
import dev.reflux.ui.theme.LocalMaterialTier
import dev.reflux.design.Motion
import dev.reflux.ui.state.ArtworkChoice
import dev.reflux.ui.state.ArtworkLoader
import dev.reflux.ui.state.Formatting
import dev.reflux.ui.state.MediaCard
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.toColor
import dev.reflux.ui.theme.tween
import kotlin.math.absoluteValue
import kotlin.math.ceil

val LocalArtworkLoader = staticCompositionLocalOf<ArtworkLoader> { error("No artwork loader provided") }

/** Decoded sizes are bucketed so that layout animations (the controller morph) do not reload images. */
private const val SIZE_BUCKET_PX = 160

/** The width in pixels a picture shown at about [width] is decoded at. */
internal fun Density.artworkPx(width: Dp): Int = ceil(width.toPx() / SIZE_BUCKET_PX).toInt().coerceAtLeast(1) * SIZE_BUCKET_PX

/** Loads [locator] at about [width]; null while loading, when there is no artwork, or when it is unavailable. */
@Composable
fun rememberArtwork(locator: ArtworkLocator?, width: Dp): ImageBitmap? = rememberArtwork(listOfNotNull(locator), width)

/**
 * The first of [choices] (best first, from [ArtworkChoice]) that can be had, loaded at about [width]: one that
 * cannot be read now (offline and not cached, or out of the platform's reach) gives way to the next. One that is there at
 * another size stands in until its own is ready, so what was shown before is never a blank.
 */
@Composable
fun rememberArtwork(choices: List<ArtworkLocator>, width: Dp): ImageBitmap? {
    val loader = LocalArtworkLoader.current
    val bucket = with(LocalDensity.current) { artworkPx(width) }
    val ready = remember(choices, bucket) { loader.first(choices) { loader.cached(it, bucket) } }
    var image by remember(choices, bucket) { mutableStateOf(ready ?: loader.first(choices) { loader.nearest(it, bucket) }) }
    if (ready == null) LaunchedEffect(choices, bucket) {
        choices.firstNotNullOfOrNull { loader.cached(it, bucket) ?: loader.load(it, bucket) }?.let { image = it }
    }
    return image
}

/** What [found] gives for the best of [choices] that may still come: one below it is only taken once those above it were refused. */
private inline fun ArtworkLoader.first(choices: List<ArtworkLocator>, found: (ArtworkLocator) -> ImageBitmap?): ImageBitmap? {
    for (choice in choices) {
        found(choice)?.let { return it }
        if (!unavailable(choice)) return null
    }
    return null
}

/**
 * Gets the pictures ready that a list is about to show (B-340): [ahead] of them in the direction it last moved and [behind] on the
 * other side of what is in [view], the nearest first. [picture] says what the item at an index shows and how wide; what is on
 * the screen goes before all of it, and a list that has moved on asks anew.
 */
@Composable
internal fun PreparesArtwork(count: Int, ahead: Int, behind: Int, key: Any?, view: () -> IntRange, picture: (Int) -> Pair<List<ArtworkLocator>, Dp>?) {
    val loader = LocalArtworkLoader.current
    val density = LocalDensity.current
    val pictureNow = androidx.compose.runtime.rememberUpdatedState(picture)
    LaunchedEffect(loader, density, count, ahead, behind, key) {
        var first = 0
        var forward = true
        snapshotFlow { view() }.distinctUntilChanged().collectLatest { seen ->
            if (seen.isEmpty()) return@collectLatest
            if (seen.first != first) forward = seen.first > first
            first = seen.first
            val after = (seen.last + 1..seen.last + if (forward) ahead else behind)
            val before = (seen.first - 1 downTo seen.first - if (forward) behind else ahead)
            coroutineScope {
                for (index in if (forward) after + before else before + after) {
                    val (choices, width) = (if (index in 0 until count) pictureNow.value(index) else null) ?: continue
                    val best = choices.firstOrNull { !loader.unavailable(it) } ?: continue
                    val px = with(density) { artworkPx(width) }
                    if (loader.cached(best, px) == null) launch { loader.prepare(best, px) }
                }
            }
        }
    }
}

/** Artwork that fades in over [fallback], so a slow or missing image never leaves a hole. */
@Composable
fun ArtworkImage(
    locator: ArtworkLocator?,
    width: Dp,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.Center,
    fallback: @Composable () -> Unit = {},
) = ArtworkImage(rememberArtwork(locator, width), modifier, alignment, fallback)

/** An already loaded [image], or [fallback] while there is none. */
@Composable
fun ArtworkImage(
    image: ImageBitmap?,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.Center,
    fallback: @Composable () -> Unit = {},
) {
    val alpha by animateFloatAsState(if (image != null) 1f else 0f, Motion.artworkReveal.tween())
    Box(modifier) {
        if (alpha < 1f) fallback()
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha },
                alignment = alignment,
                contentScale = ContentScale.Crop,
            )
        }
    }
}

/** A stable hue for a title, so a work without artwork always gets the same color. */
fun titleHue(title: String): Float = (title.fold(7) { hash, char -> hash * 31 + char.code }.absoluteValue % 360).toFloat()

/** The two tones of a generated backdrop for [title]: deep and muted, like a dimly lit poster. */
fun titleTones(title: String): Pair<Color, Color> = backdropTones(titleHue(title))

/** The two tones of a generated backdrop of [hue]; without a hue (colorless artwork), graphite. */
fun backdropTones(hue: Float?): Pair<Color, Color> =
    if (hue == null) Color.hsl(0f, 0f, 0.2f) to Color.hsl(0f, 0f, 0.07f)
    else Color.hsl(hue, 0.34f, 0.25f) to Color.hsl((hue + 38f) % 360f, 0.40f, 0.085f)

/**
 * How much of an artwork's atmosphere tints the page around it: a wash, never a color scheme. At 0.22 (until B-028,
 * 2026-11-20) the page moved by a few levels of each channel, which testers could not see; at 0.6 two works' pages
 * are told apart at a glance, and the tone (lightness 0.2) keeps primary text above 7:1 on it.
 */
internal const val ATMOSPHERE_STRENGTH = 0.6f

/** A sparse sample of [image]: rows spread over its height, a pixel in every few. Enough to know its color. */
private fun sample(image: ImageBitmap): LongArray {
    val width = image.width
    val height = image.height
    if (width <= 0 || height <= 0) return LongArray(0)
    // In one read: Android keeps artwork where only the graphics chip reaches it, and copies all of it back for every read, however small.
    // Read a row at a time it was copied 24 times, and a phone stood still for half a second (B-374).
    val all = IntArray(width * height)
    image.readPixels(all, width = width, height = height)
    val step = (width / 96).coerceAtLeast(1)
    val pixels = ArrayList<Long>(ATMOSPHERE_ROWS * (width / step + 1))
    for (i in 0 until ATMOSPHERE_ROWS) {
        val y = ((i + 0.5f) / ATMOSPHERE_ROWS * height).toInt().coerceIn(0, height - 1)
        for (x in 0 until width step step) pixels += all[y * width + x].toLong() and 0xFFFFFFFFL
    }
    return pixels.toLongArray()
}

private const val ATMOSPHERE_ROWS = 24

/**
 * What has been learnt from a piece of artwork, kept so a page visited again does not read its pixels again: its
 * dominant hue (for its atmosphere and a generated backdrop) and how bright it is (for the material over it).
 * Keyed by the decoded image's identity and size, never holding the image itself; a few dozen small entries.
 */
internal object ArtworkSamples {
    private const val CAPACITY = 96

    /** What one read of an image's pixels gives: its dominant hue, and the grey its bright parts come to. */
    private class Facts(val hue: Double?, val backdrop: Argb?)

    private val facts = object : LinkedHashMap<Long, Facts>(CAPACITY, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, Facts>?) = size > CAPACITY
    }

    /** How many times pixels were read, for the test that holds this to once per image. */
    internal var reads = 0
        private set

    private fun key(image: ImageBitmap): Long = (image.hashCode().toLong() shl 32) xor (image.width.toLong() shl 16) xor image.height.toLong()

    private fun of(image: ImageBitmap): Facts = facts.getOrPut(key(image)) {
        reads++
        learn(image)
    }

    private fun learn(image: ImageBitmap): Facts {
        val pixels = runCatching { sample(image) }.getOrDefault(LongArray(0))
        return Facts(ArtworkAtmosphere.dominantHue(pixels), Materials.backdropOf(pixels))
    }

    fun hue(image: ImageBitmap): Double? = of(image).hue

    /** [image]'s backdrop. It is read away from the interface's own thread, which a large picture would hold up; called on that thread. */
    suspend fun backdrop(image: ImageBitmap): Argb? {
        facts[key(image)]?.let { return it.backdrop }
        reads++
        val learnt = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { learn(image) }
        facts[key(image)] = learnt
        return learnt.backdrop
    }
}

/**
 * The tone of the page around a work. With Media Atmosphere off (the default) it is the plain page: artwork is
 * the color on screen and the interface around it stays neutral. With it on, the page is washed with the
 * atmosphere of its [image] or, while there is none, of the backdrop generated for [title]; grey artwork leaves it
 * neutral. Only ever a background: controls, navigation, and focus stay neutral whatever the artwork (docs/product/DESIGN.md).
 */
@Composable
fun rememberPageTone(image: ImageBitmap?, title: String, atmosphere: Boolean): Color {
    val tone = remember(image, title, atmosphere) {
        if (!atmosphere) return@remember RefluxColors.background
        val hue = if (image == null) titleHue(title).toDouble() else ArtworkSamples.hue(image)
        hue?.let(ArtworkAtmosphere::ofHue)?.toColor()?.copy(alpha = ATMOSPHERE_STRENGTH)?.compositeOver(RefluxColors.background) ?: RefluxColors.background
    }
    return animateColorAsState(tone, Motion.navigation.tween()).value
}

/**
 * Tells the material over a page what artwork it floats over while [image] is on screen ([presence] above half),
 * and the plain page once it has scrolled away. Only PREMIUM material listens (MaterialTier.adaptsToBackdrop).
 */
@Composable
fun ReportMaterialBackdrop(image: ImageBitmap?, presence: () -> Float) {
    val backdrop = LocalMaterialBackdrop.current ?: return
    if (!LocalMaterialTier.current.adaptsToBackdrop) return
    // Until a new picture's is known, the last one's stays.
    val measured by androidx.compose.runtime.produceState<Argb?>(null, image) { value = image?.let { ArtworkSamples.backdrop(it) } }
    val over by remember { androidx.compose.runtime.derivedStateOf { presence() > 0.5f } }
    DisposableEffect(measured, over) {
        backdrop.color = if (over) measured else Palette.background
        onDispose { backdrop.color = null }
    }
}

/**
 * What a work looks like before (or without) artwork: its title set on a color derived from the title.
 * Deliberately designed rather than a grey box, because a fresh library is all placeholders.
 */
/**
 * A full-bleed generated backdrop for [title], for heroes and headers of works without a backdrop. A work
 * that has a [poster] gets the poster's color, so the page agrees with the artwork on it; one without any
 * artwork gets its title's.
 */
@Composable
fun TitleBackdrop(title: String, modifier: Modifier = Modifier, poster: ImageBitmap? = null) {
    val hue = remember(title, poster) {
        if (poster == null) titleHue(title) else ArtworkSamples.hue(poster)?.toFloat()
    }
    val (light, dark) = backdropTones(hue)
    // Drawn once and kept on a television, whose graphics cannot fill the screen with gradients in every frame (B-200).
    val kept = LocalLayout.current.formFactor == FormFactor.TV
    Box(
        modifier.fillMaxSize()
            .then(if (kept) Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen } else Modifier)
            .background(Brush.linearGradient(listOf(dark, light, dark), start = Offset.Zero, end = Offset.Infinite))
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        listOf(light.copy(alpha = 0.9f), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.2f),
                        radius = size.maxDimension * 0.55f,
                    ),
                )
            },
    )
}

/** In a list, a work without a poster: one flat tone and its first letter; its name is beside it (UX-28). */
@Composable
internal fun LetterTile(title: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(RefluxColors.surfaceElevated).clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        val letter = title.firstOrNull { it.isLetterOrDigit() }?.uppercase() ?: return@Box
        Text(letter, style = LocalTypography.current.title, color = RefluxColors.contentSecondary, maxLines = 1)
    }
}

@Composable
fun TitlePlaceholder(title: String, caption: String?, modifier: Modifier = Modifier) {
    val (light, dark) = titleTones(title)
    Box(
        modifier.fillMaxSize()
            .background(Brush.linearGradient(listOf(light, dark), start = Offset.Zero, end = Offset.Infinite))
            .drawBehind {
                // A soft top-left sheen, the same light that edges the glass materials.
                drawRect(Brush.radialGradient(listOf(States.layer(0.14f), Color.Transparent), center = Offset.Zero, radius = size.maxDimension * 0.9f))
            }
            .padding(12.dp),
        contentAlignment = Alignment.BottomStart,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = LocalTypography.current.bodyStrong, maxLines = 4, wholeWords = true)
            if (caption != null) Text(caption, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 1)
        }
    }
}

/**
 * A card's states over its artwork (B-032): not connected and watched are the same small round mark, each in its own
 * corner (not connected at the start, watched at the end), so they never meet or cut each other short, however narrow
 * the card. Not connected also dims the artwork. The words are the card's own description ("…, not connected,
 * watched"), and the work's page says them in full. [corner] is put on the mark in the end corner, for what stands beside it.
 */
@Composable
private fun StateBadges(card: MediaCard, modifier: Modifier = Modifier, counts: Boolean = false, corner: Modifier = Modifier) {
    Box(modifier.fillMaxSize()) {
        if (card.offline) {
            Box(Modifier.fillMaxSize().background(RefluxColors.background.copy(alpha = 0.55f)))
            StateMark(Icon.OFFLINE, Modifier.align(Alignment.TopStart))
        }
        if (card.watched) StateMark(Icon.WATCHED, Modifier.align(Alignment.TopEnd).then(corner))
        // A show in Latest, how many of its new episodes are still to see (B-210), where the card has no line to say it on. A show
        // with any is not watched, so the two never share the corner.
        else if (counts) card.fresh?.let { NewMark(it, Modifier.align(Alignment.TopEnd).then(corner)) }
        card.progress?.let { ProgressBar(it, Modifier.align(Alignment.BottomCenter).padding(horizontal = 8.dp, vertical = 8.dp)) }
    }
}

/** Tags a card's words beneath its poster, for the tests that keep the focus ring off them (B-009); not said by a screen reader. */
internal const val CARD_CAPTION = "card-caption"

/** Tags a Continue Watching card's picture, for the tests that keep it and its words one thing (B2-019). */
internal const val CARD_PICTURE = "card-picture"

/** One state mark: an icon in a small dark circle, the same size wherever it is, [inset] from the picture's edges. */
@Composable
internal fun StateMark(icon: Icon, modifier: Modifier, inset: Dp = STATE_MARK_INSET) {
    Box(
        modifier.padding(inset).size(STATE_MARK_SIZE).background(MARK_GROUND, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, size = if (icon == Icon.WATCHED) 15.dp else 13.dp, within = STATE_MARK_SIZE)
    }
}

/** The heart over a card, as a state mark that can be pressed: its target is larger than the mark, and ends where the next one begins. */
@Composable
internal fun HeartMark(on: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier, button: Modifier = Modifier) {
    MarkButton(
        Mark.FAVORITE, on, onToggle,
        // It takes the room of the mark alone, to the pixel: the target around it reaches over what is beside it.
        modifier.layout { measurable, _ ->
            val target = measurable.measure(androidx.compose.ui.unit.Constraints())
            val mark = STATE_MARK_SIZE.roundToPx()
            layout(mark, mark) { ((target.width - mark) / 2f).roundToInt().let { target.place(-it, -it) } }
        }.focusProperties { canFocus = false }.then(button),
        size = STATE_MARK_SIZE + STATE_MARK_GAP * 2, iconSize = 13.dp, compact = true, drawn = STATE_MARK_SIZE, lit = false, ground = MARK_GROUND,
    )
}

/** The new episodes of a show in Latest that are still to see; null for anything else, and where there are none. */
private val MediaCard.fresh: Int? get() = entry.newEpisodes?.takeIf { it > 0 }

/** What a card's line says of [count] new episodes: in full, or on a card too narrow for it ([brief]) as "4 new". */
internal fun newEpisodes(count: Int, brief: Boolean): String {
    val shown = if (count > 99) "99+" else count.toString()
    return if (brief) "$shown new" else if (count == 1) "1 new episode" else "$shown new episodes"
}

/** Below this a card's line has no room for "12 new episodes" in full. */
private const val BRIEF_BELOW_DP = 116f

/** The new episodes over a card's corner, as high as a state mark, in words: a figure alone does not say what it counts. */
@Composable
private fun NewMark(count: Int, modifier: Modifier) {
    Box(
        modifier.padding(STATE_MARK_INSET).height(STATE_MARK_SIZE).clip(CircleShape)
            .background(RefluxColors.background.copy(alpha = 0.78f)).padding(horizontal = 8.dp).semantics { testTag = CARD_NEW },
        contentAlignment = Alignment.Center,
    ) {
        Text(newEpisodes(count, brief = true), style = LocalTypography.current.caption, maxLines = 1)
    }
}

/** Tags what a card says of its new episodes, on its line or on its picture, for tests. */
internal const val CARD_NEW = "card-new"

/** A state mark's size, and how far it sits in from the card's corner. */
internal val STATE_MARK_SIZE = 22.dp
internal val STATE_MARK_INSET = 8.dp

/** The dark circle a mark stands on. */
private val MARK_GROUND = RefluxColors.background.copy(alpha = 0.78f)

/** Between two marks side by side in a corner. */
private val STATE_MARK_GAP = 6.dp

/** The name a card without words beneath it says on its picture, for tests. */
internal const val CARD_NAME = "card-name"

internal fun describe(card: MediaCard): String = listOfNotNull(
    card.title,
    // A series' line already says so.
    card.kindLabel?.takeUnless { card.caption?.startsWith(it) == true },
    card.caption,
    Formatting.remaining(card.entry.watchState),
    card.fresh?.let { newEpisodes(it, brief = false) },
    card.entry.episodes?.takeIf { card.entry.started }?.let { "${it.watched} of ${it.total} episodes watched" },
    "watched".takeIf { card.watched },
    "in your favorites".takeIf { card.entry.favorite },
    "not connected".takeIf { card.offline },
    "on this device".takeIf { card.downloaded },
    "some episodes on this device".takeIf { card.downloadedPartly },
).joinToString(", ")

/** How the open profile chose to have its library drawn (PERS-01): what is written with a card, and a page's cards. */
val LocalLibraryLook = androidx.compose.runtime.compositionLocalOf { dev.reflux.library.LibraryPresentation() }

/**
 * A portrait card: poster, then title and caption beneath, as many of its words as the profile asked for. Its width follows the
 * adaptive layout, or the space it is given when [fill] is set (grids). [wide]: its picture is 16:9 instead. [words]: for what is
 * written beneath it, where the card itself is drawn at another size for a while.
 */
@Composable
fun PosterCard(card: MediaCard, onClick: () -> Unit, modifier: Modifier = Modifier, fill: Boolean = false, focusKey: String = card.id.value, wide: Boolean = false, words: Modifier = Modifier) {
    val focusReturn = rememberFocusReturn(focusKey)
    val layout = LocalLayout.current
    val width = (layout.posterWidthDp * if (wide) dev.reflux.ui.screens.WIDE_CARD else 1f).dp
    val aspect = if (wide) 16f / 9f else 2f / 3f
    val captions = LocalLibraryLook.current.captions
    // The count of new episodes takes the place of the year on the card's own line, and is on the picture only where there is none.
    val saysNew = captions != dev.reflux.library.CaptionStyle.TITLE && captions != dev.reflux.library.CaptionStyle.NONE_ON_HOVER
    val shape = Shapes.medium
    // A work with only a backdrop shows its backdrop, cropped to its middle, rather than a generated card.
    val image = rememberArtwork(if (wide) ArtworkChoice.landscape(card.wide, card.poster, aspect) else ArtworkChoice.portrait(card.poster, card.wide), width)
    val interaction = remember { MutableInteractionSource() }
    val density = LocalDensity.current
    var posterHeight by remember(aspect) { mutableStateOf(width / aspect) }
    val connection = LocalArtworkConnection.current
    val at = remember { arrayOfNulls<androidx.compose.ui.layout.LayoutCoordinates>(1) }
    // The height is read where something is lifted, not as the card is composed: a page that changes its width has another at every frame.
    val lifted = liftedBy(interaction) { posterHeight }
    // What focus brings into view is the whole card, its words included, and the step they take with the lift (B2-017).
    val reach = { with(density) { liftReach(posterHeight, layout.focusScale).toPx() } }
    // The heart (P1): a film's or a show's, offered where a pointer rests on the card; a screen reader has it as an action.
    val favorite = LocalFavoriteToggle.current?.takeIf { card.entry.item is dev.reflux.core.model.Movie || card.entry.item is dev.reflux.core.model.Show }
    val hovered by interaction.collectIsHoveredAsState()
    // How wide the mark in the end corner is, with its inset on both sides: the heart stands beside it.
    val marked = card.watched || (!saysNew && card.fresh != null)
    var corner by remember { mutableStateOf(0) }
    Column((if (fill) modifier.fillMaxWidth() else modifier.width(width)).bringsAllIntoView { reach() }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Box {
        Pressable(
            {
                focusReturn.leaving()
                // The poster goes with the viewer to the work's own page (F-008).
                connection?.leaves(card.detailsId, at[0])
                onClick()
            },
            focusReturn.modifier.semantics {
                contentDescription = describe(card)
                if (favorite != null) {
                    customActions = listOf(
                        androidx.compose.ui.semantics.CustomAccessibilityAction(if (card.entry.favorite) Mark.FAVORITE.remove else Mark.FAVORITE.add) { favorite(card.entry); true },
                    )
                }
            }
                .onPlaced { at[0] = it }
                .onSizeChanged { posterHeight = with(density) { it.height.toDp() } },
            shape,
            picture = true,
            interactionSource = interaction,
            onContext = quickView(card),
        ) { active, pointed ->
            // The card says all of it; words on the artwork would be said a second time.
            Box(Modifier.fillMaxWidth().aspectRatio(aspect).clearAndSetSemantics { }) {
                ArtworkImage(image, Modifier.fillMaxSize()) { TitlePlaceholder(card.title, null) }
                if (pointed) Box(Modifier.fillMaxSize().background(States.layer(0.06f)))
                // Progress sits on a short shadow, so it reads on the brightest poster.
                if (card.progress != null) {
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.78f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.55f))))
                }
                StateBadges(card, counts = !saysNew, corner = Modifier.onSizeChanged { corner = it.width })
                // Without words beneath it, the card says its name where the viewer is: under a pointer, or with focus.
                if (captions == dev.reflux.library.CaptionStyle.NONE_ON_HOVER && active && image != null && layout.modality != dev.reflux.core.input.InputModality.TOUCH) {
                    NameOnPicture(card.title)
                }
                // A hairline edge defines the poster against the black without framing it.
                Box(Modifier.fillMaxSize().border(1.dp, States.layer(0.07f), shape))
            }
        }
        // Over the poster, not inside it (a control within a control is two targets in one): a pointer's alone, so it is
        // no stop for focus, and kept while the pointer is on it.
        if (favorite != null && layout.hoverShows) {
            // It is lifted with the poster, as the marks on the poster are, so the two stay level as the card grows.
            val scale = animateFloatAsState(if (hovered) layout.focusScale else 1f, Motion.focusChange.tween())
            if (hovered) Box(Modifier.matchParentSize().graphicsLayer { scaleX = scale.value; scaleY = scale.value }) {
                // A mark like the others, in the corner or beside the mark that has it (B-272, B-380).
                HeartMark(
                    card.entry.favorite, { favorite(card.entry) },
                    Modifier.align(Alignment.TopEnd)
                        .offset { androidx.compose.ui.unit.IntOffset(if (marked) STATE_MARK_INSET.roundToPx() * 2 - corner - STATE_MARK_GAP.roundToPx() else 0, 0) }
                        .padding(STATE_MARK_INSET),
                    Modifier.hoverable(interaction),
                )
            }
        }
      }
        // Two lines are always reserved so rows line up; a placeholder already says the title, so only the caption follows it.
        // The card has said all of this, as one stop. While the poster is lifted the words step down with it, clear
        // of its ring (B-009); nothing else in the row moves.
        if (captions != dev.reflux.library.CaptionStyle.NONE_ON_HOVER) Column(words.offset { androidx.compose.ui.unit.IntOffset(0, lifted().roundToPx()) }.padding(horizontal = 2.dp).clearAndSetSemantics { testTag = CARD_CAPTION }) {
            if (captions == dev.reflux.library.CaptionStyle.TITLE) {
                // The line that goes takes its marks with it: they stand before the title.
                Caption(card.title, card.downloaded, card.downloadedPartly, card.entry.favorite, strong = true)
            } else {
                if (image != null) Text(card.title, style = LocalTypography.current.captionStrong, maxLines = 1)
                val fresh = card.fresh
                if (fresh == null) Caption(card.caption, card.downloaded, card.downloadedPartly, card.entry.favorite)
                else Caption(newEpisodes(fresh, brief = width.value < BRIEF_BELOW_DP), card.downloaded, card.downloadedPartly, card.entry.favorite, fresh = true)
                if (image == null) Text(" ", style = LocalTypography.current.captionStrong, maxLines = 1)
            }
        }
    }
}

/** A card's name on its picture, for a profile that wants no words beneath it. */
@Composable
internal fun NameOnPicture(name: String) = Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.55f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.85f)))) {
    Text(name, Modifier.align(Alignment.BottomStart).padding(10.dp).semantics { testTag = CARD_NAME }, style = LocalTypography.current.captionStrong, maxLines = 2)
}

/** A card's contextual action (F-P3): Quick View of the film or show it leads to, where Quick View can be opened. */
@Composable
internal fun quickView(card: MediaCard): (() -> Unit)? {
    val open = LocalQuickView.current ?: return null
    return remember(open, card.detailsId) { { open(card.detailsId) } }
}

/**
 * How far below its own bottom edge a card's lifted poster reaches now, ring included (B-009): zero at rest, the
 * whole of [liftReach] while it has a ring (a keyboard or a controller), and the lift alone under a pointer.
 * Animated as the lift is, so the words beneath move with the poster.
 */
@Composable
private fun liftedBy(interaction: MutableInteractionSource, posterHeight: () -> Dp): () -> Dp {
    val layout = LocalLayout.current
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()
    val ring = focused && layout.showsFocus
    val target = when {
        ring -> liftReach(posterHeight(), layout.focusScale)
        hovered && layout.hoverShows -> liftReach(posterHeight(), layout.focusScale, ring = false)
        else -> 0.dp
    }
    val shown by animateDpAsState(target, Motion.focusChange.tween())
    return { shown }
}

/**
 * A card's line beneath its title, with a small mark when a copy is kept on this device: the filled mark when
 * all of it is, the outline when some episodes of a show are.
 */
@Composable
private fun Caption(text: String?, downloaded: Boolean, partly: Boolean, favorite: Boolean = false, strong: Boolean = false, fresh: Boolean = false) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
        // A favorite carries its mark at rest as well (UX-03): small, in the words, so that the poster stays the poster.
        if (favorite) Icon(Icon.HEART_FILLED, size = 11.dp, tint = RefluxColors.contentSecondary)
        if (downloaded) Icon(Icon.DOWNLOADED, size = 12.dp, tint = RefluxColors.contentSecondary)
        else if (partly) Icon(Icon.DOWNLOAD, size = 12.dp, tint = RefluxColors.contentTertiary)
        if (strong) Text(text ?: " ", style = LocalTypography.current.captionStrong, maxLines = 1)
        // News is a step brighter than a year, and no more than that: the title above it stays the first thing read.
        else Text(text ?: " ", if (fresh) Modifier.semantics { testTag = CARD_NEW } else Modifier, style = LocalTypography.current.caption, color = if (fresh) RefluxColors.contentSecondary else RefluxColors.contentTertiary, maxLines = 1)
    }
}

/**
 * A landscape card for things in progress: the title sits on the image with what is left to watch, and what it is beneath.
 * The picture and its words are one card (B2-019): one thing to focus, with one ring round all of it, lifted as one. At rest
 * it is a picture with words under it like any other; under a pointer or with focus its ground shows, which is what the
 * ring and the lift belong to.
 */
@Composable
fun WideCard(card: MediaCard, onClick: () -> Unit, modifier: Modifier = Modifier, focusKey: String = card.id.value) {
    val focusReturn = rememberFocusReturn(focusKey)
    val layout = LocalLayout.current
    val width = (layout.posterWidthDp * 1.9f).dp
    val shape = Shapes.medium
    val image = rememberArtwork(ArtworkChoice.landscape(card.wide, card.poster, 16f / 9f), width)
    Pressable(
        {
            focusReturn.leaving()
            onClick()
        },
        modifier.width(width).then(focusReturn.modifier).semantics { contentDescription = describe(card) }, shape, lift = 0.6f, picture = true, onContext = quickView(card),
    ) { _, pointed ->
        if (pointed) Box(Modifier.matchParentSize().background(States.layer(0.06f)))
        // The card says all of it; its words would be said a second time.
        Column(Modifier.clearAndSetSemantics { }) {
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(shape).semantics { testTag = CARD_PICTURE }) {
                ArtworkImage(image, Modifier.fillMaxSize(), alignment = Alignment.TopCenter) {
                    TitlePlaceholder(card.title, null)
                }
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(0.45f to Color.Transparent, 1f to RefluxColors.background.copy(alpha = 0.88f)),
                    ),
                )
                if (pointed) Box(Modifier.fillMaxSize().background(States.layer(0.06f)))
                Box(Modifier.fillMaxSize().border(1.dp, States.layer(0.07f), shape))
                // A placeholder already says the title; real artwork has it said on it.
                if (image != null) {
                    Text(
                        card.title,
                        Modifier.align(Alignment.BottomStart).padding(start = 12.dp, end = 12.dp, bottom = 20.dp),
                        style = LocalTypography.current.bodyStrong,
                        maxLines = 1,
                    )
                }
                StateBadges(card)
            }
            Column(Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, top = 8.dp).semantics { testTag = CARD_CAPTION }) {
                Column(Modifier.padding(horizontal = 6.dp).padding(bottom = 8.dp)) {
                    Text(card.caption ?: card.title, style = LocalTypography.current.captionStrong, maxLines = 1)
                    Text(
                        Formatting.remaining(card.entry.watchState) ?: " ",
                        style = LocalTypography.current.caption,
                        color = RefluxColors.contentTertiary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
