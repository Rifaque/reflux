package dev.reflux.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.core.input.InputModality
import dev.reflux.design.FormFactor
import dev.reflux.design.Radius
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text
import dev.reflux.design.StateLayers

/**
 * One answer of a few, in one surface that holds them all (docs/product/SETTINGS.md, "How a page is drawn"). Side by side and equally
 * wide where every answer fits whole on its one line; in two or three even rows where that takes fewer (six short answers on a
 * phone); under one another, as a list, where the answers are long. No word is made smaller, cut or broken for it. The chosen one is lit, its words
 * bright, and has a tick where it is one of a list. To a screen reader it is a group of radio buttons
 * called [title].
 */
@Composable
internal fun <T> Segments(title: String, options: List<Pair<T, String>>, chosen: T, modifier: Modifier = Modifier, onChoose: (T) -> Unit) {
    val layout = LocalLayout.current
    val style = LocalTypography.current.bodyStrong
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val words = options.map { it.second }
    val widest = remember(words, style, density) {
        with(density) { words.maxOf { measurer.measure(it, style, maxLines = 1, softWrap = false, density = density).size.width }.toDp() }
    }
    val tall = if (layout.sizesFor == InputModality.TOUCH || layout.formFactor == FormFactor.TV) layout.minTargetDp.dp else 36.dp
    val least = widest + WORDS * 2 + 2.dp
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val across = segmentsAcross(maxWidth - EDGE * 2, options.size, least)
        Column(
            // Short answers need not run the whole width of a desk or a television: each is as wide as is comfortable to read across.
            Modifier.widthIn(max = if (across == 1) LIST else least.coerceAtLeast(SEGMENT) * across + EDGE * 2 + GAP * (across - 1)).fillMaxWidth()
                .background(States.layer(StateLayers.REST), Shapes.medium).border(1.dp, RefluxColors.divider, Shapes.medium)
                .selectableGroup().semantics { contentDescription = title }
                .padding(EDGE),
            verticalArrangement = Arrangement.spacedBy(GAP),
        ) {
            for (line in options.chunked(across)) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(GAP)) {
                for ((value, label) in line) key(value) {
                    val on = value == chosen
                    Segment(label, on, across == 1, tall, (if (on) modifier else Modifier).weight(1f)) { onChoose(value) }
                }
            }
        }
    }
}

@Composable
private fun Segment(label: String, on: Boolean, listed: Boolean, tall: Dp, modifier: Modifier, onChoose: () -> Unit) {
    Pressable(onChoose, modifier.semantics { selected = on }, RoundedCornerShape(INNER), lift = 0f, role = Role.RadioButton) { _, pointed ->
        Row(
            Modifier.fillMaxWidth().background(States.layer((if (on) StateLayers.ON else 0f) + (if (pointed) StateLayers.HOVER else 0f))).heightIn(min = tall)
                .padding(horizontal = WORDS, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                label, Modifier.weight(1f), style = LocalTypography.current.bodyStrong, align = if (listed) TextAlign.Start else TextAlign.Center,
                color = if (on) RefluxColors.contentPrimary else RefluxColors.contentSecondary,
            )
            if (listed) Box(Modifier.size(18.dp)) { if (on) Icon(Icon.CHECK, size = 18.dp, tint = RefluxColors.contentPrimary) }
        }
    }
}

/** How many of [count] answers, each [least] wide, stand side by side in [room]: all; short ones in as few full rows as hold them; else one. */
internal fun segmentsAcross(room: Dp, count: Int, least: Dp): Int =
    (count downTo 2).firstOrNull { across -> count % across == 0 && (across == count || least <= SEGMENT) && least * across + GAP * (across - 1) <= room } ?: 1

private val EDGE = 4.dp
private val GAP = 2.dp
private val WORDS = 12.dp
private val SEGMENT = 150.dp
private val LIST = 520.dp
private val INNER = (Radius.MEDIUM - 4).coerceAtLeast(4f).dp
