package dev.reflux.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.readable
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onPreviewKeyEvent
import dev.reflux.ui.components.rememberFocusReturn
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.Text

/**
 * Settings (docs/product/NAVIGATION.md, section 1): what is about this device and Reflux itself (online lookups, what is
 * felt and heard, Media Atmosphere), then About. The open profile's own settings (its name, its PIN, its watch history)
 * are on its Profile page, their one home (RC 1 Part 2, A). Few on purpose: Reflux is meant to be right without any of
 * them (AGENTS.md, "Excellent out of the box").
 */
@Composable
internal fun SettingsScreen(app: AppState) {
    Page {
        item(key = "heading") { Heading("Settings", "This device and Reflux. What belongs to a profile, its name, PIN, and watch history, is on its profile page.") }
        // Whether titles, descriptions, and artwork may be looked up online: a privacy choice for the device, so it is
        // the viewer's to make. Only where the build has a provider to ask (docs/product/METADATA.md, "Online lookups").
        if (app.hasMetadataProvider) {
            item(key = "online") {
                SwitchRow(
                    "Online metadata & artwork",
                    "Look up titles, descriptions, and artwork by name. Off, Reflux uses what your sources provide and what it already has.",
                    app.onlineMetadata,
                    Modifier.initialFocus(),
                ) { app.setOnlineMetadata(!app.onlineMetadata) }
            }
        } else {
            // A build without a provider (a development build, say) says so, where the switch would be, instead of
            // leaving placeholders unexplained. Not a switch, and nothing to do: a sentence to read, which a remote,
            // a keyboard, or a screen reader can reach like any other row.
            item(key = "online-unavailable") {
                Text(
                    ONLINE_METADATA_UNAVAILABLE,
                    Modifier.initialFocus().fillMaxWidth().readable(Shapes.medium).semantics(mergeDescendants = true) {}.padding(horizontal = 14.dp, vertical = 11.dp),
                    style = LocalTypography.current.caption,
                    color = RefluxColors.contentSecondary,
                )
            }
        }
        // What is felt (F-001, F-002, F-006): offered only where it means something. Both are off until turned on.
        if (app.haptics.interfaceAvailable) {
            item(key = "interface-haptics") {
                SwitchRow(
                    "Interface haptics",
                    "A light tap from this device for a few things you do by touch: a switch changing, a pull to refresh, a wrong PIN. Off until you turn it on.",
                    app.haptics.interfaceOn,
                ) { app.setInterfaceHaptics(!app.haptics.interfaceOn) }
            }
        }
        // What is heard (F-007): the menus' own sounds, where there is a way to play them.
        if (app.sounds.available) {
            item(key = "menu-sounds") {
                SwitchRow(
                    "Menu sounds",
                    "Soft sounds as you move through Reflux with a controller, a remote, or the arrow keys. Never while something plays.",
                    app.sounds.on,
                ) { app.setMenuSounds(!app.sounds.on) }
            }
        }
        if (app.platform.controllerRumble != null) {
            item(key = "controller-rumble") {
                SwitchRow(
                    "Controller rumble",
                    "A light tick from a controller that has motors as you move and choose, a firmer one at the end of a row, and one when something is refused. Off until you turn it on.",
                    app.haptics.rumbleOn,
                ) { app.setControllerRumble(!app.haptics.rumbleOn) }
            }
        }
        // The one appearance choice Reflux has: whether artwork may color the space around it. Off by default; it is
        // not a theme, and nothing else about the interface changes with it (DECISIONS.md, 2026-11-07).
        item(key = "atmosphere") {
            SwitchRow("Media Atmosphere", "Let artwork tint the space around it, on Home and on a title's page.", app.mediaAtmosphere) {
                app.setMediaAtmosphere(!app.mediaAtmosphere)
            }
        }
        // How large Reflux draws itself (O): a device setting, as the display's own scaling is.
        item(key = "ui-scale") {
            StepRow(
                "Interface size",
                "Everything Reflux shows, larger or smaller, on top of your system's own settings. The picture and subtitles keep their size.",
                "${app.uiScale}%",
                previous = dev.reflux.ui.state.UI_SCALES.lastOrNull { it < app.uiScale }?.let { { app.setUiScale(it) } },
                next = dev.reflux.ui.state.UI_SCALES.firstOrNull { it > app.uiScale }?.let { { app.setUiScale(it) } },
            )
        }
        // A computer with Steam (P3): Reflux in its library, with its artwork, for Big Picture and a Steam Deck.
        app.platform.steam?.let { steam -> item(key = "steam") { SteamRow(steam) } }
        // Reflux itself: its version, privacy, credits, and help.
        item(key = "about") {
            val back = rememberFocusReturn("settings/about")
            Option(Icon.INFO, "About Reflux", "Version ${app.platform.build.version}, privacy, help, licenses, and credits", back.modifier.padding(top = 12.dp)) {
                back.leaving()
                app.navigator.open(Destination.About)
            }
        }
    }
}

/**
 * A setting with a value among a few steps: its name and what it does, then a step down, the value, and a step up. Left and
 * right (and a screen reader's actions) step it while the row has focus; the arrows are a pointer's and a finger's.
 */
@Composable
internal fun StepRow(title: String, body: String, value: String, previous: (() -> Unit)?, next: (() -> Unit)?, modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Row(
        modifier.fillMaxWidth().readable(Shapes.medium)
            .onPreviewKeyEvent { event ->
                if (event.type != androidx.compose.ui.input.key.KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    androidx.compose.ui.input.key.Key.DirectionLeft -> previous?.let { it(); true } ?: false
                    androidx.compose.ui.input.key.Key.DirectionRight -> next?.let { it(); true } ?: false
                    else -> false
                }
            }
            .semantics(mergeDescendants = true) {
                stateDescription = value
                customActions = listOfNotNull(
                    previous?.let { step -> androidx.compose.ui.semantics.CustomAccessibilityAction("Smaller") { step(); true } },
                    next?.let { step -> androidx.compose.ui.semantics.CustomAccessibilityAction("Larger") { step(); true } },
                )
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
            Text(title, style = LocalTypography.current.bodyStrong)
            Text(body, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
        }
        dev.reflux.ui.components.IconButton(Icon.CHEVRON_LEFT, "Smaller", { previous?.invoke() }, Modifier.focusProperties { canFocus = false }, size = 36.dp, iconSize = 16.dp, compact = true, enabled = previous != null)
        Text(value, Modifier.widthIn(min = 52.dp), style = LocalTypography.current.bodyStrong.copy(textAlign = androidx.compose.ui.text.style.TextAlign.Center))
        dev.reflux.ui.components.IconButton(Icon.CHEVRON_RIGHT, "Larger", { next?.invoke() }, Modifier.focusProperties { canFocus = false }, size = 36.dp, iconSize = 16.dp, compact = true, enabled = next != null)
    }
}

/** Settings' sentence for a build that has no metadata provider to ask. */
internal const val ONLINE_METADATA_UNAVAILABLE = "Online metadata is unavailable in this build."

@Composable
internal fun Section(title: String) {
    Text(title, Modifier.padding(top = 14.dp, bottom = 2.dp).heading(), style = LocalTypography.current.title)
}

/**
 * Reflux in Steam's library (P3): whether it is there, and adding or taking it out, with what happened said beneath. Steam's
 * files are read and written off the interface's thread; while Steam runs nothing is changed, and the row says to close it.
 */
@Composable
private fun SteamRow(steam: dev.reflux.ui.state.SteamLibrary) {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var present by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Boolean?>(null) }
    var said by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    var busy by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(steam) { present = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { steam.present() } }
    val inLibrary = present == true
    androidx.compose.foundation.layout.Column(Modifier.fillMaxWidth()) {
        Option(
            if (inLibrary) Icon.CLOSE else Icon.PLUS,
            if (inLibrary) "Remove Reflux from Steam" else "Add Reflux to Steam",
            said ?: if (inLibrary) "Reflux is in your Steam library on this computer." else "Put Reflux in your Steam library with its artwork, for Big Picture mode and a Steam Deck. Close Steam first.",
            Modifier.padding(top = 12.dp).semantics { if (busy) stateDescription = "Working" },
        ) {
            if (busy || present == null) return@Option
            busy = true
            scope.launch {
                val change = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { if (inLibrary) steam.remove() else steam.add() }
                said = change.message
                present = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { steam.present() }
                busy = false
            }
        }
    }
}
