package dev.reflux.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.core.offline.FinishedPolicy
import dev.reflux.core.input.InputModality
import dev.reflux.design.LayoutProfile
import dev.reflux.design.MaterialRole
import dev.reflux.design.NavigationStyle
import kotlin.math.roundToInt
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.library.CaptionStyle
import dev.reflux.library.CardShape
import dev.reflux.library.PosterSize
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.heading
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass

// What a page of settings is drawn with (docs/product/SETTINGS.md, "How a page is drawn"): cards of settings that belong together, and
// small drawings of a choice where a picture says it sooner than words. A drawing is never the only thing that says it.

/** Whether what is drawn stands in a [SettingCard], whose surface it shares instead of having one of its own. */
internal val LocalInCard = staticCompositionLocalOf { false }

/** Settings that belong together, on one surface; [title] where the page has more than one kind of them. */
@Composable
internal fun SettingCard(title: String? = null, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        title?.let { Text(it, Modifier.padding(start = 14.dp, top = 4.dp).heading(), style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary) }
        CompositionLocalProvider(LocalInCard provides true) {
            Column(Modifier.fillMaxWidth().glass(MaterialRole.ELEVATED, Shapes.large).padding(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) { content() }
        }
    }
}

/** One answer of a few, shown as what it looks like, with its name beneath. */
internal class Pictured<T>(val value: T, val label: String, val picture: DrawScope.(ink: Color, faint: Color) -> Unit)

/**
 * A choice between [options] that are pictures, side by side and equally wide. The chosen one is marked by a tick, brighter ink and
 * a clearer edge, and says so to a screen reader. The edge is no white outline: that is what focus looks like (B-356).
 */
@Composable
internal fun <T> PicturedChoice(title: String, options: List<Pictured<T>>, chosen: T, modifier: Modifier = Modifier, choose: (T) -> Unit) {
    // An upright phone has three of them a thumb's width each: as tall as they need to be to tell apart.
    val upright = LocalLayout.current.navigation == NavigationStyle.BOTTOM_BAR
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (option in options) {
                val on = option.value == chosen
                Pressable(
                    { choose(option.value) }, (if (on) modifier else Modifier).weight(1f, fill = false).widthIn(max = 168.dp).semantics { selected = on },
                    Shapes.medium, lift = 0f, role = Role.RadioButton,
                ) { _, pointed ->
                    // Only the picture has a surface, so that names of one line and of two stand beside each other.
                    Column(
                        Modifier.fillMaxWidth().background(States.layer(if (pointed) 0.07f else 0f)).padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val ink = RefluxColors.contentPrimary.copy(alpha = if (on) 0.85f else 0.45f)
                        val faint = RefluxColors.contentPrimary.copy(alpha = if (on) 0.4f else 0.22f)
                        Box {
                            Canvas(
                                Modifier.fillMaxWidth().aspectRatio(if (upright) 1.25f else 1.7f).clip(Shapes.small).background(Color.Black.copy(alpha = 0.28f))
                                    .border(1.dp, States.layer(if (on) CHOSEN_EDGE else 0.08f), Shapes.small),
                            ) { option.picture(this, ink, faint) }
                            // On the picture's corner, so that a name stands in the middle whether it is chosen or not.
                            if (on) Box(Modifier.align(Alignment.BottomEnd).padding(5.dp).size(20.dp).background(RefluxColors.contentPrimary, CircleShape), contentAlignment = Alignment.Center) {
                                Icon(Icon.CHECK, size = 13.dp, tint = Color.Black)
                            }
                        }
                        Text(
                            option.label, style = LocalTypography.current.captionStrong,
                            color = if (on) RefluxColors.contentPrimary else RefluxColors.contentSecondary, align = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

/** How clear a chosen picture's edge is. */
private const val CHOSEN_EDGE = 0.4f

private fun DrawScope.card(at: Offset, size: Size, color: Color) = drawRoundRect(color, at, size, CornerRadius(this.size.height * 0.035f))

private fun DrawScope.words(at: Offset, width: Float, color: Color) =
    drawLine(color, at, at.copy(x = at.x + width), strokeWidth = size.height * 0.045f, cap = StrokeCap.Round)

/** A page of [across] cards a row, [tall] times as tall as they are wide, running off the foot as a library does. */
private fun DrawScope.shelf(across: Int, tall: Float, color: Color) {
    val edge = size.width * 0.07f
    val gap = size.width * 0.035f
    val width = (size.width - 2 * edge - gap * (across - 1)) / across
    var y = edge
    while (y < size.height) {
        repeat(across) { card(Offset(edge + it * (width + gap), y), Size(width, width * tall), color) }
        y += width * tall + gap
    }
}

/**
 * The poster sizes as they come out on this device: as many posters a row as its library page has of each. Past seven a drawing this
 * small is only dots, and says larger and smaller with fewer.
 */
internal fun posterSizes(layout: LayoutProfile): List<Pictured<PosterSize>> {
    val usual = layout.columns.coerceAtMost(6)
    fun of(size: PosterSize) = columnsFor(size, usual, (usual / size.scale).toInt())
    return listOf(PosterSize.SMALL to "Small", PosterSize.MEDIUM to "Medium", PosterSize.LARGE to "Large").map { (size, name) -> Pictured(size, name) { ink, _ -> shelf(of(size), 1.5f, ink) } }
}

internal fun cardShapes(layout: LayoutProfile): List<Pictured<CardShape>> {
    val usual = layout.columns.coerceAtMost(6)
    return listOf(
        Pictured(CardShape.POSTER, "Posters") { ink, _ -> shelf(usual, 1.5f, ink) },
        Pictured(CardShape.WIDE, "Wide") { ink, _ -> shelf((usual / WIDE_CARD).roundToInt().coerceIn(2, usual - 1), 0.5625f, ink) },
    )
}

/** Three posters with what is written beneath them; [lit] is the one the viewer is on, the only one that says its name, on its picture. */
private fun DrawScope.captioned(lines: Int, ink: Color, faint: Color, lit: Int? = null, pointer: Boolean = false) {
    val width = size.width * 0.2f
    val gap = size.width * 0.08f
    val left = (size.width - 3 * width - 2 * gap) / 2
    val top = size.height * 0.1f
    val tall = size.height * 0.56f
    repeat(3) { at ->
        val x = left + at * (width + gap)
        card(Offset(x, top), Size(width, tall), if (lit == null || lit == at) ink else faint)
        if (lit == at) words(Offset(x + width * 0.15f, top + tall * 0.85f), width * 0.6f, Color.Black)
        if (lit == null) repeat(lines) { line ->
            words(Offset(x + width * 0.05f, top + tall + size.height * (0.1f + 0.12f * line)), width * (if (line == 0) 0.9f else 0.5f), if (line == 0) ink else faint)
        }
        if (lit == at && pointer) {
            // The pointer.
            val tip = Offset(x + width * 0.62f, top + tall * 0.55f)
            val reach = size.height * 0.2f
            drawPath(
                androidx.compose.ui.graphics.Path().apply { moveTo(tip.x, tip.y); lineTo(tip.x, tip.y + reach); lineTo(tip.x + reach * 0.3f, tip.y + reach * 0.75f); lineTo(tip.x + reach * 0.72f, tip.y + reach * 0.72f); close() },
                Color.Black,
            )
        }
    }
}

/** Without words beneath, a name shows on the card the viewer is on: with a pointer, or with focus. A finger is on none. */
internal fun captionStyles(layout: LayoutProfile) = listOf(
    Pictured(CaptionStyle.TITLE_AND_YEAR, "Title and year") { ink, faint -> captioned(2, ink, faint) },
    Pictured(CaptionStyle.TITLE, "Title") { ink, faint -> captioned(1, ink, faint) },
    when (layout.modality) {
        InputModality.TOUCH -> Pictured(CaptionStyle.NONE_ON_HOVER, "None") { ink, faint -> captioned(0, ink, faint) }
        InputModality.POINTER -> Pictured(CaptionStyle.NONE_ON_HOVER, "When pointed at") { ink, faint -> captioned(0, ink, faint, lit = 1, pointer = true) }
        else -> Pictured(CaptionStyle.NONE_ON_HOVER, "When selected") { ink, faint -> captioned(0, ink, faint, lit = 1) }
    },
)

/** What becomes of a watched copy: the one that was watched, and beside it what is there afterwards. */
@Composable
internal fun RetentionPicture(policy: FinishedPolicy, chosen: Boolean, width: Dp = 72.dp) {
    val ink = RefluxColors.contentPrimary.copy(alpha = if (chosen) 0.85f else 0.5f)
    val faint = ink.copy(alpha = ink.alpha * 0.45f)
    Box(Modifier.size(width, width * 0.62f).background(Color.Black.copy(alpha = 0.28f), Shapes.small), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(width, width * 0.62f)) {
            val poster = Size(size.height * 0.46f, size.height * 0.69f)
            val top = (size.height - poster.height) / 2
            val before = Offset(size.width * 0.13f, top)
            val after = Offset(size.width * 0.87f - poster.width, top)
            val stroke = size.height * 0.05f
            fun tick(at: Offset, color: Color) {
                val middle = Offset(at.x + poster.width / 2, at.y + poster.height / 2)
                val arm = poster.width * 0.22f
                drawLine(color, middle + Offset(-arm, 0f), middle + Offset(-arm * 0.2f, arm * 0.8f), stroke, StrokeCap.Round)
                drawLine(color, middle + Offset(-arm * 0.2f, arm * 0.8f), middle + Offset(arm, -arm * 0.7f), stroke, StrokeCap.Round)
            }
            card(before, poster, faint)
            tick(before, ink)
            val middle = Offset(size.width / 2, size.height / 2)
            val arrow = size.height * 0.1f
            drawLine(faint, middle + Offset(-arrow * 0.5f, -arrow), middle + Offset(arrow * 0.5f, 0f), stroke, StrokeCap.Round)
            drawLine(faint, middle + Offset(arrow * 0.5f, 0f), middle + Offset(-arrow * 0.5f, arrow), stroke, StrokeCap.Round)
            when (policy) {
                FinishedPolicy.KEEP -> card(after, poster, ink)
                FinishedPolicy.ASK -> {
                    card(after, poster, ink)
                    // A question mark.
                    val at = Offset(after.x + poster.width / 2, after.y + poster.height * 0.42f)
                    val round = poster.width * 0.2f
                    drawArc(Color.Black, 180f, 250f, false, Offset(at.x - round, at.y - round), Size(round * 2, round * 2), style = Stroke(stroke, cap = StrokeCap.Round))
                    drawLine(Color.Black, Offset(at.x, at.y + round * 1.05f), Offset(at.x, at.y + round * 1.35f), stroke, StrokeCap.Round)
                    drawCircle(Color.Black, stroke * 0.6f, Offset(at.x, at.y + round * 2.2f))
                }
                FinishedPolicy.REMOVE -> drawRoundRect(
                    ink, after, poster, CornerRadius(size.height * 0.035f),
                    style = Stroke(stroke * 0.7f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(stroke * 1.6f, stroke * 1.6f))),
                )
            }
        }
    }
}
