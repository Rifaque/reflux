package dev.reflux.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Icon
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.DownloadItem
import dev.reflux.ui.state.replaceDownload
import dev.reflux.ui.state.stopReplacingDownload
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text

/**
 * What a copy says of its newer version and what can be done (DOWN-11): the note, then fetching it, which keeps the copy that is there until
 * the new one is whole, or breaking it off, or why it cannot be fetched now. Emits its pieces into the row of actions it is placed in.
 */
@Composable
internal fun NewerVersionActions(app: AppState, item: DownloadItem, name: String) {
    val newer = item.newerCopy
    Text(item.newer.orEmpty(), Modifier.padding(end = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
    when {
        newer?.running == true -> {
            val percent = newer.progress?.let { " ${(it * 100).toInt()}%" }.orEmpty()
            Text("Downloading the newer version$percent. The copy you have stays until it is whole.", Modifier.padding(end = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, figures = true)
            Button("Stop", { app.stopReplacingDownload(item.id) }, icon = Icon.CLOSE, style = ButtonStyle.QUIET, name = "Stop downloading the newer version of $name. The copy you have stays")
        }
        else -> {
            newer?.failed?.let { Text(it, Modifier.padding(end = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.unavailable) }
            if (newer != null) {
                Button(
                    if (newer.failed != null) "Try again" else "Download it", { app.replaceDownload(item.id) },
                    icon = Icon.DOWNLOAD, enabled = newer.canDownload, style = ButtonStyle.QUIET,
                    name = "Download the newer version of $name. The copy you have stays until it is whole",
                )
                newer.whyNot?.let { Text(it, Modifier.padding(end = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary) }
            }
            Button("See it", { app.navigator.open(Destination.Details(item.itemId, item.scope)) }, style = ButtonStyle.QUIET, name = "See the newer version of $name")
        }
    }
}
