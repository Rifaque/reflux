package dev.reflux.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.reflux.core.net.LocalNetworkAccess
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.heading
import dev.reflux.design.MaterialRole
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.homeNetworkSources
import dev.reflux.ui.state.libraryState
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes

/** The sources on the home network that Android keeps Reflux from now (SRC-10, B-290); none where nothing is kept from it. */
@Composable
internal fun AppState.keptFromHome(): List<String> {
    val closed = platform.homeNetwork?.state?.closed == true
    val names by libraryState(revision, closed) { if (closed) homeNetworkSources(platform.connections) else emptyList() }
    return if (closed) names.orEmpty() else emptyList()
}

/**
 * Says that Android keeps Reflux from the servers at home, why it asks, and lets the viewer allow it: with the system's own question
 * where Android will still put it, otherwise on Reflux's page in its settings. It stands on Home until answered or put away, and in
 * Sources for as long as it is so. Never a dialog: the system's question comes only after this was read and Allow chosen.
 */
@Composable
internal fun HomeNetworkNotice(app: AppState, names: List<String>, modifier: Modifier = Modifier, putAway: (() -> Unit)? = null) {
    val access = app.platform.homeNetwork ?: return
    val asks = access.state == LocalNetworkAccess.State.ASKABLE
    val title = "Allow Reflux to reach your home network"
    val which = when (names.size) {
        0 -> "your servers"
        1 -> names[0]
        2 -> "${names[0]} and ${names[1]}"
        else -> "${names[0]} and ${names.size - 1} others"
    }
    Box(modifier) {
        Column(
            Modifier.fillMaxWidth().glass(MaterialRole.ELEVATED, Shapes.large).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, Modifier.heading(), style = LocalTypography.current.bodyStrong)
            Text(
                "Android now asks before an app connects to devices at home. Until you allow it, Reflux can't reach $which." +
                    if (asks) " Android calls them nearby devices." else " In Android's settings for Reflux, open Permissions, then Nearby devices, and choose Allow.",
                style = LocalTypography.current.caption, color = RefluxColors.contentSecondary,
            )
            FlowRow(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (asks) Button("Allow", { app.allowHomeNetwork() }, style = ButtonStyle.PRIMARY)
                else Button("Open Android's settings", { access.openSettings() }, style = ButtonStyle.PRIMARY)
                if (putAway != null) Button("Not now", putAway, style = ButtonStyle.QUIET)
            }
        }
        // Said once as it appears, not again as the page redraws.
        Box(Modifier.announces(title))
    }
}
