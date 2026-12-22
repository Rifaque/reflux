package dev.reflux.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.EmptyState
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import dev.reflux.ui.components.TextInput
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.Disclosure
import dev.reflux.ui.components.DisclosureChevron
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.state.InputKind
import dev.reflux.ui.state.UpdateStatus
import dev.reflux.library.currentTime
import dev.reflux.ui.state.sentence
import dev.reflux.core.identify.TitleText
import dev.reflux.ui.theme.States
import dev.reflux.ui.components.bringsAllIntoView

/**
 * Settings (docs/product/NAVIGATION.md, section 1), by what a person wants to do (PERS-06): first whose they are, "This profile"
 * and "This device"; then, for the device, the library, how Reflux looks, what is heard and felt; what few need is closed under
 * Advanced; then About. The open profile's own settings are on its Profile page, their one home (RC 1 Part 2, A), and are led to
 * from here. A search finds any of them by its name or an everyday word ([settings]).
 */
@Composable
internal fun SettingsScreen(app: AppState) {
    var query by rememberSaveable { mutableStateOf("") }
    var advanced by rememberSaveable { mutableStateOf(false) }
    val all = settings(app)
    val heading = remember { FocusRequester() }
    val field = remember { FocusRequester() }
    if (query.isNotEmpty()) ClosesOnBack(app) { query = "" }
    Page {
        // One with its heading: come back up to, the page is at its start, not with the field under the edge.
        item(key = "heading") {
            val margin = with(androidx.compose.ui.platform.LocalDensity.current) { 48.dp.toPx() }
            Column(Modifier.bringsAllIntoView { margin }) {
                Heading("Settings", null)
                TextInput(query, { query = it }, "Search settings", fieldModifier = Modifier.focusRequester(field), kind = InputKind.SEARCH, placeholder = "Sound, size, PIN", last = true)
            }
        }
        if (query.isNotBlank()) {
            val found = all.found(query)
            item(key = "count") {
                val words = when (found.size) { 0 -> "No setting matches “${query.trim()}”."; 1 -> "1 setting"; else -> "${found.size} settings" }
                Box {
                    if (found.isEmpty()) {
                        EmptyState("No setting matches “${query.trim()}”.", "Try another word, or clear the search to look through the groups.", actions = {
                            // The button goes with the words, so focus is in the field to type the next ones.
                            Button("Clear search", { query = ""; runCatching { field.requestFocus() } }, Modifier.initialFocus(), icon = Icon.CLOSE)
                        })
                    } else {
                        Text(words, Modifier.padding(vertical = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
                    }
                    Box(Modifier.announces(words))
                }
            }
            found.forEach { setting ->
                item(key = "found/${setting.key}") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(setting.group.where(app), Modifier.padding(top = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
                        setting.row(Modifier)
                    }
                }
            }
            return@Page
        }
        item(key = "this-profile") { Section(if (app.profilesShown) "This profile: ${app.activeProfile?.name.orEmpty()}" else "This profile") }
        item(key = "profile") {
            val back = rememberFocusReturn("settings/profile")
            Option(Icon.PROFILE, "Your settings", "Name, PIN, Home's rows, and watch history, on your profile page", back.modifier) {
                back.leaving()
                app.profileSettingAsked = "profile-title"
                app.go(Destination.Profiles)
            }
        }
        item(key = "this-device") { Section("This device") }
        SettingGroup.entries.filter { it.ofDevice }.forEach { group ->
            val rows = all.filter { it.group == group }
            if (rows.isEmpty()) return@forEach
            item(key = "group/$group") { Text(group.title, Modifier.padding(top = 6.dp).heading(), style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary) }
            rows.forEach { setting -> item(key = setting.key) { setting.row(if (setting.key == "online") Modifier.initialFocus() else Modifier) } }
        }
        val few = all.filter { it.group == SettingGroup.ADVANCED }
        if (few.isNotEmpty()) {
            item(key = "advanced") {
                Column {
                    AdvancedHeading(advanced, Modifier.focusRequester(heading)) { advanced = !advanced }
                    Disclosure(advanced, heading) {
                        Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { few.forEach { it.row(Modifier) } }
                    }
                }
            }
        }
        all.filter { it.group == SettingGroup.REFLUX && it.onPage }.forEach { setting -> item(key = setting.key) { setting.row(Modifier.padding(top = 12.dp)) } }
    }
}

/** Where a setting is, in the words the page has over it. */
internal enum class SettingGroup(val title: String, val ofDevice: Boolean = false) {
    PROFILE("This profile"),
    LIBRARY("Library", ofDevice = true),
    NOTIFICATIONS("Notifications", ofDevice = true),
    LOOK("Appearance", ofDevice = true),
    FELT("Sound and touch", ofDevice = true),
    PLAYBACK("Playback", ofDevice = true),
    UPDATES("Updates", ofDevice = true),
    ADVANCED("Advanced"),
    REFLUX("About Reflux");

    fun where(app: AppState): String = when {
        this == PROFILE -> if (app.profilesShown) "This profile: ${app.activeProfile?.name.orEmpty()}" else title
        ofDevice || this == ADVANCED -> "This device: $title"
        else -> title
    }
}

/** One setting: its [title], the everyday [words] that find it too, and its [row], the same on the page and among what was found. */
internal class Setting(val key: String, val title: String, val words: String, val group: SettingGroup, val onPage: Boolean = true, val row: @Composable (Modifier) -> Unit)

/** Those [query] finds, the one it names first: every word of it begins a word of the setting's name, or of the words kept for it. */
internal fun List<Setting>.found(query: String): List<Setting> {
    val asked = TitleText.keyTokens(query)
    if (asked.isEmpty()) return emptyList()
    val whole = asked.joinToString(" ")
    fun Setting.place(): Int? {
        val title = TitleText.keyTokens(title)
        val name = title.joinToString(" ")
        val words = title + TitleText.keyTokens(words)
        return when {
            name == whole -> 0
            name.startsWith(whole) -> 1
            asked.all { word -> title.any { it.startsWith(word) } } -> 2
            asked.all { word -> words.any { it.startsWith(word) } } -> 3
            else -> null
        }
    }
    return mapNotNull { setting -> setting.place()?.let { it to setting } }.sortedBy { it.first }.map { it.second }
}

/**
 * Every setting this device and this profile have, in the page's order: each is offered only where it means something, and on the
 * page only in its one home. Those of the open profile are its own; no other profile's are here.
 */
internal fun settings(app: AppState): List<Setting> = buildList {
    fun onProfile(key: String, icon: Icon, title: String, body: String, words: String, open: () -> Unit = { app.profileSettingAsked = key; app.go(Destination.Profiles) }) =
        add(Setting("profile/$key", title, words, SettingGroup.PROFILE, onPage = false) { modifier ->
            val back = rememberFocusReturn("settings/profile/$key")
            Option(icon, title, body, modifier.then(back.modifier)) { back.leaving(); open() }
        })
    onProfile("name", Icon.PROFILE, "Name", "Rename this profile, on your profile page", "rename profile who")
    if (app.pinsAvailable) onProfile("pin", Icon.LOCK, "PIN", "Add, change, or remove this profile's PIN, on your profile page", "lock password code private security protect")
    onProfile("home-layout", Icon.HOME, "Home", "Choose which rows Home shows, and their order", "rows order continue watching recently added layout hide") { app.navigator.open(Destination.HomeLayout) }
    onProfile("navigation", Icon.PIN, "Navigation", "Choose which pinned sources and libraries the navigation shows, their marks and order, and Collections' place", "pins pinned sidebar bar tabs icons collections order hide") { app.navigator.open(Destination.NavigationLayout) }
    onProfile("clear", Icon.REFRESH, "Clear watch history", "Forget what this profile watched, on your profile page", "delete forget watched progress privacy reset")
    add(Setting("subtitles", "Subtitle appearance", "captions text size color background font", SettingGroup.PROFILE, onPage = false) { modifier ->
        // Set where it can be seen on a picture: told, not led to.
        Column(modifier.fillMaxWidth().readable(Shapes.medium).semantics(mergeDescendants = true) {}.padding(horizontal = 14.dp, vertical = 11.dp)) {
            Text("Subtitle appearance", style = LocalTypography.current.bodyStrong)
            Text("In the player, under Subtitles, while something plays.", style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
        }
    })

    // Notifications of new media, where the platform can run while Reflux is closed (NOTIF-06): its own file.
    addAll(notificationSettings(app))
    // Whether titles, descriptions, and artwork may be looked up online: a privacy choice for the device, so it is
    // the viewer's to make. Only where the build has a provider to ask (docs/product/METADATA.md, "Online lookups").
    val lookup = "internet posters pictures descriptions privacy tmdb network"
    if (app.hasMetadataProvider) {
        add(Setting("online", "Online metadata & artwork", lookup, SettingGroup.LIBRARY) { modifier ->
            SwitchRow(
                "Online metadata & artwork",
                "Look up titles, descriptions, and artwork by name. Off, Reflux uses what your sources provide and what it already has.",
                app.onlineMetadata, modifier,
            ) { app.setOnlineMetadata(!app.onlineMetadata) }
        })
    } else {
        // A build without a provider (a development build, say) says so, where the switch would be, instead of
        // leaving placeholders unexplained. Not a switch, and nothing to do: a sentence to read, which a remote,
        // a keyboard, or a screen reader can reach like any other row.
        add(Setting("online", "Online metadata & artwork", lookup, SettingGroup.LIBRARY) { modifier ->
            Text(
                ONLINE_METADATA_UNAVAILABLE,
                modifier.fillMaxWidth().readable(Shapes.medium).semantics(mergeDescendants = true) {}.padding(horizontal = 14.dp, vertical = 11.dp),
                style = LocalTypography.current.caption,
                color = RefluxColors.contentSecondary,
            )
        })
    }
    // How large Reflux draws itself (O): a device setting, as the display's own scaling is.
    add(Setting("ui-scale", "Interface size", "text larger smaller bigger zoom scale font big", SettingGroup.LOOK) { modifier ->
        StepRow(
            "Interface size",
            "Everything Reflux shows, larger or smaller, on top of your system's own settings. The picture and subtitles keep their size.",
            "${app.uiScale}%",
            order = app.uiScale,
            previous = dev.reflux.ui.state.UI_SCALES.lastOrNull { it < app.uiScale }?.let { { app.setUiScale(it) } },
            next = dev.reflux.ui.state.UI_SCALES.firstOrNull { it > app.uiScale }?.let { { app.setUiScale(it) } },
            modifier = modifier,
        )
    })
    // The one appearance choice Reflux has: whether artwork may color the space around it. Off by default; it is
    // not a theme, and nothing else about the interface changes with it (DECISIONS.md, 2026-11-07).
    add(Setting("atmosphere", "Media Atmosphere", "color colour tint background theme artwork glow", SettingGroup.LOOK) { modifier ->
        SwitchRow("Media Atmosphere", "Let artwork tint the space around it, on Home and on a title's page.", app.mediaAtmosphere, modifier) {
            app.setMediaAtmosphere(!app.mediaAtmosphere)
        }
    })
    // The same choice as LT's (B-067): offered with a controller in hand, and wherever the hints are hidden, so they can be had back.
    if (app.input.controllerFamily != null || app.hintsHidden) {
        add(Setting("hints", "Controller hints", "buttons prompts gamepad help", SettingGroup.LOOK) { modifier ->
            SwitchRow("Controller hints", "What a controller's buttons do, at the edge of the screen and in the player. LT hides and shows them too.", !app.hintsHidden, modifier) { app.toggleHints() }
        })
    }
    // What is heard (F-007): the menus' own sounds, where there is a way to play them.
    if (app.sounds.available) {
        add(Setting("menu-sounds", "Menu sounds", "audio click noise volume quiet mute sound", SettingGroup.FELT) { modifier ->
            SwitchRow(
                "Menu sounds",
                "Soft sounds as you move through Reflux with a controller, a remote, or the arrow keys. Never while something plays.",
                app.sounds.on, modifier,
            ) { app.setMenuSounds(!app.sounds.on) }
        })
        // Their own volume (AC-UX-29-4), apart from playback's; each step is heard as it is chosen. Only while they are on.
        if (app.sounds.on) {
            add(Setting("menu-sounds-volume", "Menu sounds volume", "audio click noise volume quiet loud louder softer sound level", SettingGroup.FELT) { modifier ->
                val volumes = dev.reflux.ui.state.MenuSounds.VOLUMES
                StepRow(
                    "Menu sounds volume",
                    "How loud the menu sounds are, apart from what plays. You hear each step as you choose it.",
                    "${app.sounds.volume}%",
                    order = app.sounds.volume,
                    previous = volumes.lastOrNull { it < app.sounds.volume }?.let { { app.setMenuSoundsVolume(it) } },
                    next = volumes.firstOrNull { it > app.sounds.volume }?.let { { app.setMenuSoundsVolume(it) } },
                    modifier = modifier,
                )
            })
        }
    }
    // What is felt (F-001, F-002, F-006): offered only where it means something. Both are off until turned on.
    if (app.haptics.interfaceAvailable) {
        add(Setting("interface-haptics", "Interface haptics", "vibration vibrate tap feel buzz touch", SettingGroup.FELT) { modifier ->
            SwitchRow(
                "Interface haptics",
                "A light tap from this device for a few things you do by touch: a switch changing, a pull to refresh, a wrong PIN. Off until you turn it on.",
                app.haptics.interfaceOn, modifier,
            ) { app.setInterfaceHaptics(!app.haptics.interfaceOn) }
        })
    }
    if (app.platform.controllerRumble != null) {
        add(Setting("controller-rumble", "Controller rumble", "vibration vibrate haptics gamepad feel motors", SettingGroup.FELT) { modifier ->
            SwitchRow(
                "Controller rumble",
                "A light tick from a controller that has motors as you move and choose, a firmer one at the end of a row, and one when something is refused. Off until you turn it on.",
                app.haptics.rumbleOn, modifier,
            ) { app.setControllerRumble(!app.haptics.rumbleOn) }
        })
    }
    // What leaves for the receiver and the display (PLAY-01, PLAY-03): offered only where the engine can honour a choice (PERS-04-2).
    if (app.platform.offersPassthroughChoice) {
        dev.reflux.core.playback.PassthroughPolicy.OFFERED.forEach { format ->
            val name = dev.reflux.ui.state.PictureMenu.formatName(format)
            add(Setting("passthrough/${format.name}", "Pass $name to the receiver", "audio sound surround home theatre receiver amp hdmi spdif bitstream dolby dts atmos", SettingGroup.PLAYBACK) { modifier ->
                SwitchRow(
                    "Pass $name to the receiver",
                    "Send $name sound on untouched, for a receiver to decode. Off until you turn it on; it falls back to decoding here when the output does not take it, or at a speed other than normal.",
                    format in app.passthroughFormats, modifier,
                ) { app.setPassthrough(format, format !in app.passthroughFormats) }
            })
        }
    }
    if (app.platform.offersHdrChoice) {
        add(Setting("hdr-output", "HDR output", "picture hdr10 hlg dolby vision colour tone mapping sdr display tv", SettingGroup.PLAYBACK) { modifier ->
            SwitchRow(
                "HDR output",
                "Send an HDR picture on to a display that shows HDR. Off, it is converted to SDR, which any display shows.",
                app.hdrOutput == dev.reflux.core.playback.HdrOutputMode.AUTOMATIC, modifier,
            ) { app.setHdrOutput(if (app.hdrOutput == dev.reflux.core.playback.HdrOutputMode.AUTOMATIC) dev.reflux.core.playback.HdrOutputMode.SDR else dev.reflux.core.playback.HdrOutputMode.AUTOMATIC) }
        })
    }
    // New versions (Phase 8: UPD-02, UPD-05 to UPD-07): where Reflux is the one that tells, a switch (off until turned on), the
    // channel, "Check now" with its status, and the notice; where a store updates it, one sentence saying so.
    addUpdateSettings(app)
    // A computer with Steam (P3): Reflux in its library, with its artwork, for Big Picture and a Steam Deck.
    app.platform.steam?.let { steam ->
        add(Setting("steam", "Add Reflux to Steam", "big picture deck library remove games", SettingGroup.ADVANCED) { modifier -> Box(modifier) { SteamRow(steam) } })
    }
    // Reflux itself: its version, privacy, credits, and help.
    add(Setting("about", "About Reflux", "version privacy help licenses licences credits feedback", SettingGroup.REFLUX) { modifier ->
        val back = rememberFocusReturn("settings/about")
        Option(Icon.INFO, "About Reflux", "Version ${app.platform.build.version}, privacy, help, licenses, and credits", modifier.then(back.modifier)) {
            back.leaving()
            app.navigator.open(Destination.About)
        }
    })
    if (app.canSaveSupportReport) {
        add(Setting("support-report", "Save a support report", "diagnostics logs problem bug help", SettingGroup.REFLUX, onPage = false) { modifier ->
            val back = rememberFocusReturn("settings/support-report")
            Option(Icon.INFO, "Save a support report", "Under About Reflux", modifier.then(back.modifier)) {
                back.leaving()
                app.navigator.open(Destination.About)
            }
        })
    }
}

/** What few need, closed until asked for; its state is said. */
@Composable
private fun AdvancedHeading(open: Boolean, modifier: Modifier, onToggle: () -> Unit) {
    Pressable(
        onToggle,
        modifier.padding(top = 12.dp).fillMaxWidth().heading().semantics { stateDescription = if (open) "Expanded" else "Collapsed" },
        Shapes.medium, lift = 0f,
    ) { active ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (active) 0.07f else 0f)).padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Advanced", Modifier.weight(1f), style = LocalTypography.current.bodyStrong)
            DisclosureChevron(open)
        }
    }
}

/**
 * A setting with a value among a few steps: its name and what it does, then a step down, the value, and a step up. Left and
 * right (and a screen reader's actions) step it while the row has focus; the arrows are a pointer's and a finger's.
 */
@Composable
internal fun StepRow(title: String, body: String, value: String, order: Int, previous: (() -> Unit)?, next: (() -> Unit)?, modifier: Modifier = Modifier) {
    // Beside the arrows a phone leaves the description a column of a few words; there it goes beneath them (SP-04).
    val beneath = dev.reflux.ui.theme.LocalLayout.current.navigation == dev.reflux.design.NavigationStyle.BOTTOM_BAR
    // On a television the arrows are as large as the layout asks of any control; elsewhere they stay tight beside the value.
    val television = dev.reflux.ui.theme.LocalLayout.current.formFactor == dev.reflux.design.FormFactor.TV
    androidx.compose.foundation.layout.Column(
        // The same plate as a switch's row beside it.
        modifier.fillMaxWidth().readable(Shapes.medium).background(States.layer(0.03f), Shapes.medium)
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
    ) {
        androidx.compose.foundation.layout.Row(
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                Text(title, style = LocalTypography.current.bodyStrong)
                if (!beneath) Text(body, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
            }
            dev.reflux.ui.components.IconButton(Icon.CHEVRON_LEFT, "Smaller", { previous?.invoke() }, Modifier.focusProperties { canFocus = false }, size = 36.dp, iconSize = 16.dp, compact = !television, enabled = previous != null)
            dev.reflux.ui.components.StepValue(value, order, Modifier.widthIn(min = 52.dp))
            dev.reflux.ui.components.IconButton(Icon.CHEVRON_RIGHT, "Larger", { next?.invoke() }, Modifier.focusProperties { canFocus = false }, size = 36.dp, iconSize = 16.dp, compact = !television, enabled = next != null)
        }
        if (beneath) Text(body, Modifier.padding(bottom = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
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

/** The rows of the Updates group (UPD-02, UPD-05 to UPD-07, UPD-11). Nothing for a build nothing updates. */
private fun MutableList<Setting>.addUpdateSettings(app: AppState) {
    val updates = app.updates
    val words = "update upgrade version new release check beta channel store"
    if (updates.upgradedFrom != null && updates.whatsNew != null) {
        add(Setting("updated", "What's new", "$words changes changelog notes", SettingGroup.UPDATES) { modifier -> UpdatedLine(app, modifier) })
    }
    when (val status = updates.status) {
        UpdateStatus.Unavailable -> return
        UpdateStatus.NoKey -> add(Setting("updates", "Updates", words, SettingGroup.UPDATES) { modifier ->
            Text(
                "${dev.reflux.ui.state.NO_KEY_SENTENCE} New versions are listed at reflux.rsxdevelops.dev.",
                modifier.fillMaxWidth().readable(Shapes.medium).semantics(mergeDescendants = true) {}.padding(horizontal = 14.dp, vertical = 11.dp),
                style = LocalTypography.current.caption, color = RefluxColors.contentSecondary,
            )
        })
        is UpdateStatus.Store -> add(Setting("updates", "Updates", words, SettingGroup.UPDATES) { modifier ->
            Text(
                "Updated through ${status.through}. Reflux makes no request of its own to look for new versions.",
                modifier.fillMaxWidth().readable(Shapes.medium).semantics(mergeDescendants = true) {}.padding(horizontal = 14.dp, vertical = 11.dp),
                style = LocalTypography.current.caption, color = RefluxColors.contentSecondary,
            )
        })
        else -> {
            add(Setting("updates", "Check for updates", words, SettingGroup.UPDATES) { modifier ->
                SwitchRow(
                    "Check for updates",
                    "Ask Reflux's website once a day whether a newer version exists. The request carries no version, device, or identifier, and the answer must be signed. Off until you turn it on.",
                    updates.enabled, modifier,
                ) { updates.turn(!updates.enabled) }
            })
            if (updates.enabled) {
                add(Setting("update-channel", "Update channel", "$words stable candidate rc", SettingGroup.UPDATES) { modifier ->
                    val channels = dev.reflux.core.update.ReleaseChannel.entries
                    val at = channels.indexOf(updates.channel)
                    StepRow(
                        "Update channel", updates.channel.label + ". " + updates.channel.sentence,
                        when (updates.channel) { dev.reflux.core.update.ReleaseChannel.RC -> "Candidates"; else -> updates.channel.label },
                        order = at,
                        previous = channels.getOrNull(at - 1)?.let { { updates.choose(it) } },
                        next = channels.getOrNull(at + 1)?.let { { updates.choose(it) } },
                        modifier = modifier,
                    )
                })
                add(Setting("update-check", "Check now", "$words now status", SettingGroup.UPDATES) { modifier ->
                    val checking = status == UpdateStatus.Checking
                    val back = rememberFocusReturn("settings/update-check")
                    Option(Icon.REFRESH, "Check now", status.sentence(updates.lastCheckedMs, app.library.currentTime()), modifier.then(back.modifier).semantics { if (checking) stateDescription = "Working" }) {
                        if (!checking) updates.checkNow()
                    }
                })
                add(Setting("update-notice", "Available update", "$words available", SettingGroup.UPDATES) { modifier -> UpdateNotice(app, modifier, stays = true) })
            }
        }
    }
}
