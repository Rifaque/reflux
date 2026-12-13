package dev.reflux.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text

/**
 * A page, or a part of one, with nothing to show (UX-19): [title] is what there is none of, [why] is why and what would change it,
 * and [actions] the next step, where there is one. The same wherever it is; [centered] where it has the page to itself, over an
 * optional [mark]. An error is told the same way: what happened, then what to do, and never a code first.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EmptyState(
    title: String, why: String?, modifier: Modifier = Modifier, centered: Boolean = false, mark: (@Composable ColumnScope.() -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
) {
    val align = if (centered) TextAlign.Center else TextAlign.Start
    Column(
        modifier.then(if (centered) Modifier else Modifier.fillMaxWidth().padding(vertical = 8.dp)),
        verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        mark?.invoke(this)
        Text(title, Modifier.heading(), style = if (mark != null) LocalTypography.current.headline else LocalTypography.current.title, align = align)
        why?.let { Text(it, Modifier.widthIn(max = 520.dp), color = RefluxColors.contentSecondary, align = align) }
        if (actions != null) {
            FlowRow(
                Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp, if (centered) Alignment.CenterHorizontally else Alignment.Start),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) { actions() }
        }
    }
}
