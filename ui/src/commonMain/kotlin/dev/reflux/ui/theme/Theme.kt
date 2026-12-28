package dev.reflux.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import dev.reflux.design.Argb
import dev.reflux.design.ColorRoles
import dev.reflux.design.FormFactor
import dev.reflux.design.MaterialTier
import dev.reflux.design.Motion
import dev.reflux.design.Radius
import dev.reflux.design.StateLayers
import dev.reflux.design.TypeScale
import dev.reflux.design.TypeSpec
import dev.reflux.design.LayoutProfile
import dev.reflux.design.MotionSpec
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import dev.reflux.design.MotionSpring

fun Argb.toColor(): Color = Color(value.toInt())

/**
 * The appearance in force: the color roles and the material tier. Held here rather than only in composition locals
 * because drawing code (scrims, rings) is not composable and cannot read one; [dev.reflux.ui.RefluxTheme] keeps it
 * in step with the system's settings. There is one appearance, [ColorRoles.Reflux]; high contrast is that same
 * appearance answering an accessibility setting (DECISIONS.md, 2026-11-07, "One visual identity; themes are V2").
 */
internal object AppearancePolicy {
    var roles by mutableStateOf(ColorRoles.Reflux)
}

/**
 * The semantic color roles (`design`'s [ColorRoles]) as Compose colors. Components name a role, never a value.
 * Each read follows the appearance in force, so a change of it repaints what reads it.
 */
object RefluxColors {
    private val roles get() = AppearancePolicy.roles
    val background get() = roles.background.toColor()
    val backgroundElevated get() = roles.backgroundElevated.toColor()
    val surface get() = roles.surface.toColor()
    val surfaceElevated get() = roles.surfaceElevated.toColor()
    val contentPrimary get() = roles.contentPrimary.toColor()
    val contentSecondary get() = roles.contentSecondary.toColor()
    val contentTertiary get() = roles.contentTertiary.toColor()
    val contentDisabled get() = roles.contentDisabled.toColor()
    val divider get() = roles.divider.toColor()
    val focused get() = roles.focused.toColor()
    val primaryAction get() = roles.primaryAction.toColor()
    val onPrimaryAction get() = roles.onPrimaryAction.toColor()
    val progress get() = roles.progress.toColor()
    val unavailable get() = roles.unavailable.toColor()
    val error get() = roles.error.toColor()
    val success get() = roles.success.toColor()
    val warning get() = roles.warning.toColor()
    val scrim get() = roles.scrim.toColor()
}

/**
 * Interaction state layers ([StateLayers]): the light a hovered, pressed, selected, or switched-on surface is lit
 * by. Stronger at high contrast. Every component lights its states from here, so they look alike everywhere.
 */
object States {
    /** The state layer at [alpha] ([StateLayers]' values, or a sum of them). */
    fun layer(alpha: Float): Color {
        val roles = AppearancePolicy.roles
        return roles.stateLayer.toColor().copy(alpha = (alpha * roles.stateStrength).coerceIn(0f, 1f))
    }

    val rest get() = layer(StateLayers.REST)
    val hover get() = layer(StateLayers.HOVER)
    val pressed get() = layer(StateLayers.PRESSED)
    val selected get() = layer(StateLayers.SELECTED)
    val on get() = layer(StateLayers.ON)
    val disabled get() = layer(StateLayers.DISABLED)
}

/** What the platform's own text drawing is told, for every text there is; null where its way is right as it is. */
internal expect val platformTextStyle: PlatformTextStyle?

/** The radius family (`design`'s [Radius]) as shapes. A component takes one of these or a pill. */
object Shapes {
    val small = RoundedCornerShape(Radius.SMALL.dp)
    val medium = RoundedCornerShape(Radius.MEDIUM.dp)
    val large = RoundedCornerShape(Radius.LARGE.dp)
    val xlarge = RoundedCornerShape(Radius.XLARGE.dp)
}

/**
 * The type roles (`design`'s [TypeScale]). Sizes are multiplied by [LayoutProfile.textScale] (a step up on a
 * television); only the featured title changes with the window ([TypeScale.display]).
 *
 * Type carries the hierarchy: a title is large and tight, what describes it is a step down in size, weight,
 * and tone, so it supports the title rather than competing with it.
 */
@Immutable
class Typography(private val scale: Float, formFactor: FormFactor = FormFactor.DESKTOP) {
    private fun style(spec: TypeSpec) = TextStyle(
        fontSize = (spec.size * scale).sp,
        fontWeight = FontWeight(spec.weight),
        lineHeight = (spec.size * spec.lineHeight * scale).sp,
        letterSpacing = spec.tracking.em,
        platformStyle = platformTextStyle,
    )

    /** Featured titles on Home and details pages: the hero title. */
    val display = style(TypeScale.display(formFactor))

    /** A page's own title. */
    val headline = style(TypeScale.pageTitle)

    /** A section of a page. */
    val title = style(TypeScale.sectionTitle)
    val body = style(TypeScale.body)
    val bodyStrong = style(TypeScale.bodyStrong)

    /** What describes a title (year, runtime, rating, how much is left): quieter than the title, not tiny. */
    val metadata = style(TypeScale.metadata)
    val caption = style(TypeScale.caption)

    /** A card's title under its artwork. */
    val captionStrong = style(TypeScale.mediaTitle)

    /** Small labels: badges, button prompts, the titles of menus and notices. Sentence case, lightly tracked. */
    val label = style(TypeScale.utility)

    /** A destination's name beside its icon. */
    val navigation = style(TypeScale.navigation)

    /** A destination's name beneath its icon. */
    val navigationCompact = style(TypeScale.navigationCompact)

    /** A label read from across a room. */
    val tvLabel = style(TypeScale.tvLabel)
}

val LocalTypography = staticCompositionLocalOf { Typography(1f) }

/** How much of the material system this device draws ([MaterialTiers]); internal, never a setting. */
val LocalMaterialTier = staticCompositionLocalOf { MaterialTier.ENHANCED }

/** How motion is applied on this form factor ([Motion.profile]). */
val LocalMotion = staticCompositionLocalOf { Motion.profile(FormFactor.DESKTOP) }

/** The current adaptive layout: recomputed when the window or the input modality changes. */
val LocalLayout = compositionLocalOf<LayoutProfile> { error("No layout profile provided") }


/**
 * Whether motion is reduced. The one gate almost every animation already passes through ([tween]). It is held
 * here rather than in a composition local because transition specifications are not composable and cannot read
 * one. [dev.reflux.ui.RefluxTheme] keeps it in step with the system.
 */
internal object MotionPolicy {
    var reduced by mutableStateOf(false)

    /**
     * Held while the appearance itself changes (contrast, interface size, text size; UX-12): every colour and size would
     * otherwise set off at once. Read as a movement begins, so it is not observed.
     */
    var settling = false
}

/** The spec as Compose wants it; with motion reduced a state change takes no time at all. */
fun <T> MotionSpec.tween(): TweenSpec<T> = if (MotionPolicy.reduced || MotionPolicy.settling) tween(0) else asItIs()

/** The spec whether motion is reduced or not: for a short fade in place ([Motion.stillFade]) and for the brand's mark, which asks itself. */
internal fun <T> MotionSpec.asItIs(): TweenSpec<T> = tween(durationMs, delayMs, easing.curve())

internal fun dev.reflux.design.Easing.curve() = CubicBezierEasing(x1, y1, x2, y2)

/** The spring as Compose wants it; with motion reduced the thing is simply there. */
fun <T> MotionSpring.spring(visibilityThreshold: T? = null): FiniteAnimationSpec<T> =
    if (MotionPolicy.reduced) snap() else spring(damping, stiffness, visibilityThreshold)

/** Again and again, once every [lapMs], evenly or along [easing]; the caller draws the still form where motion is reduced. */
internal fun lapping(lapMs: Int, easing: dev.reflux.design.Easing = Motion.even): InfiniteRepeatableSpec<Float> =
    infiniteRepeatable(tween(lapMs, easing = easing.curve()), RepeatMode.Restart)

/** Time itself, drawn: how long something has been held. Not a movement, so it runs with motion reduced as well. */
internal fun timing(ms: Long): TweenSpec<Float> = tween(ms.toInt(), easing = Motion.even.curve())

/** What travels or grows as it arrives or leaves; with motion reduced it does neither, and only the fade beside it is left. */
internal fun EnterTransition.unlessStill(): EnterTransition = if (MotionPolicy.reduced) EnterTransition.None else this
internal fun ExitTransition.unlessStill(): ExitTransition = if (MotionPolicy.reduced) ExitTransition.None else this

/**
 * OpenType's tabular figures, and no kerning: Arial and Liberation Sans, the usual font on Linux, draw two 1s closer together than
 * other digits. Only a font that has either changes anything; the rest ignore it.
 */
internal const val TABULAR_FIGURES = "tnum, kern 0"

/** Text in the Reflux type scale. The single text primitive of the experience layer. */
@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTypography.current.body,
    color: Color = RefluxColors.contentPrimary,
    maxLines: Int = Int.MAX_VALUE,
    align: TextAlign? = null,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    /** A file name, a path or an address: too long, it loses its middle, so its end (the extension, the last folder) stays readable (TY-13). Others lose their end. */
    shortenInMiddle: Boolean = false,
    /** A number that changes in place: every digit takes the same width, so it does not move what is beside it (TA-01). */
    figures: Boolean = false,
    /** A title in large letters: where one of its words is wider than the line, the text is set smaller, rather than the word broken in two (B-275). */
    wholeWords: Boolean = false,
) {
    val layout = if (wholeWords) LocalLayout.current else null
    var fitted by remember(text, style, layout, wholeWords) { mutableStateOf(1f) }
    val sized = if (fitted == 1f) style else style.copy(fontSize = style.fontSize * fitted, lineHeight = style.lineHeight * fitted)
    val measured: ((TextLayoutResult) -> Unit)? = if (!wholeWords) onTextLayout else { result ->
        if (fitted > WHOLE_WORDS_LEAST && breaksAWord(text, (0 until result.lineCount - 1).map(result::getLineEnd))) fitted -= WHOLE_WORDS_STEP else onTextLayout?.invoke(result)
    }
    val styled = sized.copy(
        color = color,
        textAlign = align ?: TextAlign.Unspecified,
        fontFeatureSettings = if (figures) TABULAR_FIGURES else style.fontFeatureSettings,
    )
    if (shortenInMiddle && maxLines == 1) {
        // The toolkit's own TextOverflow.MiddleEllipsis draws an end ellipsis on the desktop (checked on the JVM), so the text is shortened here.
        val measurer = rememberTextMeasurer()
        BoxWithConstraints(modifier) {
            val room = constraints.maxWidth
            val shown = remember(text, styled, room) { shortenedInMiddle(text, room) { measurer.measure(it, styled, maxLines = 1, softWrap = false).size.width } }
            // Said in full: a screen reader and a test read the name, not what fitted.
            BasicText(shown, Modifier.semantics { this.text = AnnotatedString(text) }, style = styled, onTextLayout = onTextLayout, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    } else {
        BasicText(text = text, modifier = modifier, style = styled, onTextLayout = measured, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
    }
}

/** How much smaller a title is set at a time until its longest word fits, and the least it comes to. */
private const val WHOLE_WORDS_STEP = 0.08f
private const val WHOLE_WORDS_LEAST = 0.5f

/**
 * Whether [text], with lines that end before each of [ends], has a word cut in two. Only for scripts that put spaces between words:
 * Thai, Chinese and Japanese break where they like, and that is right.
 */
internal fun breaksAWord(text: String, ends: List<Int>): Boolean = ends.any { end ->
    end in 1 until text.length && listOf(text[end - 1], text[end]).all { it.isLetterOrDigit() && it.code < FIRST_WITHOUT_SPACES }
}

private const val FIRST_WITHOUT_SPACES = 0x0E00

/**
 * [text] with its middle replaced by an ellipsis so that it is no wider than [room] pixels by [widthOf], the end kept longer than the
 * start: what tells two files or addresses apart is mostly at the end. Whole when it fits.
 */
internal fun shortenedInMiddle(text: String, room: Int, widthOf: (String) -> Int): String {
    if (room == Constraints.Infinity || widthOf(text) <= room) return text
    fun kept(count: Int): String {
        val start = count / 3
        return text.take(start) + "\u2026" + text.takeLast(count - start)
    }
    var low = 0
    var high = text.length - 1
    while (low < high) {
        val middle = (low + high + 1) / 2
        if (widthOf(kept(middle)) <= room) low = middle else high = middle - 1
    }
    return kept(low)
}
