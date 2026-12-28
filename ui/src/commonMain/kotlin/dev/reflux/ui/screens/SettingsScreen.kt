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
import dev.reflux.ui.components.stepsWithDirections
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.stateDescription
import dev.reflux.ui.components.rememberFocusReturn
import dev.reflux.ui.state.AppState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.size
import androidx.compose.ui.layout.onSizeChanged
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.SettingsCategory
import dev.reflux.ui.theme.LocalLayout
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
 * Settings (docs/product/SETTINGS.md): a search, and one row for each category. A category is a page of its own
 * ([SettingsCategoryScreen]), so Back comes back to the row it was opened from. What a profile that does not manage the device may
 * not change is not listed for it (PROF-10); its own settings always are.
 */
@Composable
internal fun SettingsScreen(app: AppState) {
    LaunchedEffect(Unit) { app.loadSharing() }
    var query by rememberSaveable { mutableStateOf("") }
    val all = settings(app)
    val field = remember { FocusRequester() }
    if (query.isNotEmpty()) ClosesOnBack(app) { query = "" }
    val sideways = LocalLayout.current.navigation == dev.reflux.design.NavigationStyle.COMPACT_RAIL
    Page {
        // One with its heading: come back up to, the page is at its start, not with the field under the edge.
        item(key = "heading") {
            val margin = with(androidx.compose.ui.platform.LocalDensity.current) { 48.dp.toPx() }
            // The ring of the first category stands clear of the field above it.
            Column(Modifier.bringsAllIntoView { margin }.padding(bottom = if (LocalLayout.current.roomForFocus) 8.dp else 0.dp)) {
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
                        EmptyState("No setting matches “${query.trim()}”.", "Try another word, or clear the search to look through the categories.", actions = {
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
                        Text("${setting.category.title}  ·  ${setting.scope.where(app)}", Modifier.padding(top = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
                        setting.row(Modifier)
                    }
                }
            }
            return@Page
        }
        val categories = SettingsCategory.entries.filter { category -> all.any { it.category == category && it.onPage } || category == SettingsCategory.ABOUT }
        val option: @Composable (SettingsCategory, Modifier) -> Unit = { category, modifier ->
            val back = rememberFocusReturn("settings/$category")
            Option(category.icon, category.title, category.summary(all), modifier.then(if (category == categories.first()) Modifier.initialFocus() else Modifier).then(back.modifier), plate = false) {
                back.leaving()
                app.navigator.open(Destination.SettingsPage(category))
            }
        }
        // A phone on its side is wide and low: two beside each other, so that all of them are in sight sooner (B-344).
        if (sideways) categories.chunked(2).forEach { pair ->
            item(key = "category/${pair.first()}") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { category -> Box(Modifier.weight(1f)) { option(category, Modifier) } }
                    if (pair.size == 1) Box(Modifier.weight(1f))
                }
            }
        } else categories.forEach { category -> item(key = "category/$category") { option(category, Modifier) } }
    }
}

private val SettingsCategory.icon: Icon get() = when (this) {
    SettingsCategory.APPEARANCE -> Icon.EYE
    SettingsCategory.PLAYBACK -> Icon.PLAY
    SettingsCategory.AUDIO -> Icon.AUDIO
    SettingsCategory.SUBTITLES -> Icon.SUBTITLES
    SettingsCategory.DOWNLOADS -> Icon.DOWNLOAD
    SettingsCategory.SOURCES -> Icon.SOURCES
    SettingsCategory.NOTIFICATIONS -> Icon.MORE
    SettingsCategory.PRIVACY -> Icon.LOCK
    SettingsCategory.INTEGRATIONS -> Icon.NETWORK
    SettingsCategory.ABOUT -> Icon.INFO
}

/** What is in a category, as its row says it: the parts this device and this profile have, never one that is not on its page. */
private fun SettingsCategory.summary(all: List<Setting>): String {
    val keys = all.filter { it.category == this }.map { it.key }.toSet()
    fun part(key: String, words: String) = words.takeIf { key in keys }
    val parts = when (this) {
        SettingsCategory.APPEARANCE -> listOfNotNull("Home", "navigation", "posters", part("ui-scale", "interface size"), part("controller-rumble", "controllers"))
        SettingsCategory.PLAYBACK -> listOfNotNull("The next episode", part("hdr-output", "HDR output"))
        SettingsCategory.AUDIO -> listOfNotNull("Languages", part("menu-sounds", "menu sounds"), "sound for a receiver".takeIf { keys.any { it.startsWith("passthrough/") } })
        SettingsCategory.SUBTITLES -> listOf("Languages", "when they show", "how they look")
        SettingsCategory.DOWNLOADS -> listOfNotNull("What is kept ready", "watched copies", "storage", part("downloads-folder", "folder"))
        SettingsCategory.SOURCES -> emptyList()
        SettingsCategory.NOTIFICATIONS -> listOf("New media", "quiet hours")
        SettingsCategory.PRIVACY -> listOfNotNull(part("pin", "PIN"), "Watch history", part("online", "online lookups"), part("guests", "guests"), part("source-guests", "who sees which source"))
        SettingsCategory.INTEGRATIONS -> listOfNotNull(part("steam", "Steam"))
        SettingsCategory.ABOUT -> listOfNotNull("Version", part("updates", "updates"), "help", "credits")
    }
    return parts.joinToString(", ").replaceFirstChar(Char::uppercase)
}

/**
 * One category's settings: first those that are only the open profile's, then those of the device, each under a heading that says
 * whose they are (docs/product/SETTINGS.md, "Whose a setting is"), in cards of what belongs together. What few need is closed, last, with
 * what it is for in words. [at] is the setting to begin at, for who comes from elsewhere for it.
 */
@Composable
internal fun SettingsCategoryScreen(app: AppState, category: SettingsCategory, at: String? = null) {
    LaunchedEffect(Unit) { app.loadSharing() }
    val rows = settings(app).filter { it.category == category && it.onPage }
    if (category == SettingsCategory.ABOUT) return AboutPage(app, rows)
    // Downloads' settings are about what is kept: read once for the page, which is drawn whole when it is there (B-306).
    val kept = if (category == SettingsCategory.DOWNLOADS) keptExtras(app) else null
    val waiting = category == SettingsCategory.DOWNLOADS && app.platform.offline != null && kept == null
    // Named before it is drawn, which for Downloads is once what is kept was read: a viewer who has moved on meanwhile is left there (B-304).
    val start = Modifier.initialFocus()
    CompositionLocalProvider(LocalKept provides kept) {
        val cards = (if (waiting) emptyList() else rows).filter { !it.advanced }.sortedBy { it.scope }.groupBy { it.scope to (it.group ?: it.key) }.entries.toList()
        val lead = cards.firstOrNull()
        Page(goTo = at?.let { key -> cards.firstOrNull { (_, card) -> card.any { it.key == key } } }?.takeIf { it != lead }?.let { "card/${it.key}" }) {
            // The page's name, whose the first settings are, and the first card are one item: come back up to, the page is at its start.
            item(key = "lead") {
                StaysInReach()
                var above by remember { mutableStateOf(0) }
                val gap = with(androidx.compose.ui.platform.LocalDensity.current) { 72.dp.toPx() }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.onSizeChanged { above = it.height }, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Heading(category.title, null)
                        lead?.let { ScopeHeading(app, category, it.key.first) }
                    }
                    lead?.let { CardOf(it.value, start.bringsAllIntoView(above = { above + gap })) }
                }
            }
            SettingScope.entries.forEach { scope ->
                val here = cards.filter { it.key.first == scope && it != lead }
                val few = rows.filter { it.advanced && it.scope == scope }
                if (here.isEmpty() && few.isEmpty()) return@forEach
                if (scope != SettingScope.REFLUX && scope != lead?.key?.first) item(key = "scope/$scope") { StaysInReach(); ScopeHeading(app, category, scope) }
                here.forEach { card -> item(key = "card/${card.key}") { StaysInReach(); CardOf(card.value) } }
                if (few.isNotEmpty()) item(key = "advanced/$scope") { StaysInReach(); SettingCard { AdvancedRows(app, few) } }
            }
        }
    }
}

@Composable
internal fun CardOf(settings: List<Setting>, first: Modifier = Modifier) {
    SettingCard(settings.firstNotNullOfOrNull { it.groupTitle }) { settings.forEachIndexed { at, setting -> androidx.compose.runtime.key(setting.key) { setting.row(if (at == 0) first else Modifier) } } }
}

/**
 * Keeps this part of the page there once it has been shown. A list lets go of what is scrolled out of sight, and Tab, going round
 * from the navigation, then began at whatever was in sight: the first rows of a long page were never come back to.
 */
@Composable
private fun StaysInReach() {
    val place = androidx.compose.ui.layout.LocalPinnableContainer.current
    androidx.compose.runtime.DisposableEffect(place) {
        val pinned = place?.pin()
        onDispose { pinned?.release() }
    }
}

/** Whose the settings beneath are, by name and by a mark: who is watching, or the device; and what that means for them. */
@Composable
private fun ScopeHeading(app: AppState, category: SettingsCategory, scope: SettingScope) {
    Row(Modifier.padding(top = 10.dp, bottom = 2.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).background(States.layer(0.07f), androidx.compose.foundation.shape.CircleShape), contentAlignment = Alignment.Center) {
            val mark = if (scope == SettingScope.PROFILE) Icon.PROFILE else Icon.SHOWS
            Icon(mark, size = 17.dp, tint = RefluxColors.contentSecondary)
        }
        Column(Modifier.weight(1f)) {
            Text(scope.where(app), Modifier.heading(), style = LocalTypography.current.title)
            Text(scope.means(app, category), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
        }
    }
}

/** What few need, closed until asked for: the sound a receiver decodes. Its row says that it can be left alone, and whether it is in use. */
@Composable
private fun AdvancedRows(app: AppState, few: List<Setting>) {
    var open by rememberSaveable { mutableStateOf(false) }
    val heading = remember { FocusRequester() }
    val on = few.count { setting -> app.passthroughFormats.any { setting.key == "passthrough/${it.name}" } }
    Column {
        AdvancedHeading(
            "Sound for a receiver",
            if (on == 0) "Not in use, which is right for speakers, headphones and most televisions" else if (on == 1) "In use for one kind of sound" else "In use for $on kinds of sound",
            open, Modifier.focusRequester(heading),
        ) { open = !open }
        Disclosure(open, heading) {
            Column(Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Column(Modifier.fillMaxWidth().readable(Shapes.medium).semantics(mergeDescendants = true) {}.padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Do you have a home theater receiver or a soundbar that decodes Dolby or DTS itself?", style = LocalTypography.current.captionStrong)
                    Text("If not, or if you aren't sure, leave these off. Reflux decodes every kind of sound here, for any speakers.", style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
                    Text(
                        "If so, turn on the formats it lists. Turn a format on only if a receiver or soundbar decodes it: Reflux then sends it on untouched, and goes back to decoding here when the output does not take it, or at a speed other than normal.",
                        style = LocalTypography.current.caption, color = RefluxColors.contentSecondary,
                    )
                }
                few.forEach { it.row(Modifier) }
            }
        }
    }
}

/** Whose a setting is: the open profile's, the device's for everyone, or neither (Reflux itself). In the order a page has them. */
internal enum class SettingScope {
    PROFILE, DEVICE, REFLUX;

    fun where(app: AppState): String = when (this) {
        PROFILE -> if (app.profilesShown) "This profile: ${app.activeProfile?.name.orEmpty()}" else "This profile"
        DEVICE -> "This device"
        REFLUX -> "Reflux"
    }

    /** What being the profile's, or the device's, means for the settings of [category]. */
    fun means(app: AppState, category: SettingsCategory): String {
        val name = app.activeProfile?.name?.takeIf { app.profilesShown }
        return when {
            category == SettingsCategory.DOWNLOADS && this == PROFILE ->
                if (name != null) "What $name wants kept ready, and what happens once $name has watched it. Other profiles choose for themselves."
                else "What you want kept ready, and what happens once you have watched it. A profile added later has its own."
            category == SettingsCategory.DOWNLOADS -> "The files and the storage they take. Shared by everyone who uses Reflux here: what two profiles keep is stored once."
            this == PROFILE -> if (name != null) "Only for $name. Other profiles keep their own." else "Yours. A profile added later has its own."
            else -> "The same for everyone who uses Reflux here."
        }
    }
}

/** One setting: its [title], the everyday [words] that find it too, and its [row], the same on the page and among what was found. */
internal class Setting(
    val key: String, val title: String, val words: String, val category: SettingsCategory, val scope: SettingScope,
    val onPage: Boolean = true, val advanced: Boolean = false,
    /** The card it stands in on its page, with others that belong with it; null is one of its own. [groupTitle] is said over it. */
    val group: String? = null, val groupTitle: String? = null, val row: @Composable (Modifier) -> Unit,
)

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
 * Every setting this device and this profile have, in the order their pages have them: each is offered only where it means something,
 * and has one home. Those of the open profile are its own; no other profile's are here. A profile that does not manage the device
 * is not offered what only a managing one may change (PROF-10): the device's settings, except what every profile may choose.
 */
internal fun settings(app: AppState): List<Setting> = everySetting(app).filter { it.scope != SettingScope.DEVICE || app.mayManage || it.category == SettingsCategory.DOWNLOADS }

private fun everySetting(app: AppState): List<Setting> = buildList {
    fun led(key: String, icon: Icon, title: String, body: String, words: String, category: SettingsCategory, scope: SettingScope = SettingScope.PROFILE, onPage: Boolean = true, group: String? = null, open: () -> Unit) =
        add(Setting(key, title, words, category, scope, onPage, group = group) { modifier ->
            val back = rememberFocusReturn("settings/$key")
            Option(icon, title, body, modifier.then(back.modifier)) { back.leaving(); open() }
        })
    led("home-layout", Icon.HOME, "Home", "Choose which rows Home shows, and their order", "rows order continue watching recently added layout hide repeat repeated twice duplicate titles once", SettingsCategory.APPEARANCE, group = "places") { app.navigator.open(Destination.HomeLayout) }
    led("navigation", Icon.PIN, "Navigation", "Pinned places, their icons and order, and the Collections page", "pins pinned sidebar bar tabs icons collections order hide", SettingsCategory.APPEARANCE, group = "places") { app.navigator.open(Destination.NavigationLayout) }
    // Its home is the Navigation page (B-343); looked for by name, the switch itself is found.
    add(Setting("collections-page", "Collections page", "navigation sidebar bar show hide film series", SettingsCategory.APPEARANCE, SettingScope.PROFILE, onPage = false) { modifier -> CollectionsSwitch(app, modifier) })
    addAll(lookSettings(app))
    addAll(languageSettings(app))
    // Notifications of new media, where the platform can run while Reflux is closed (NOTIF-06): its own file.
    addAll(notificationSettings(app))
    // The profile's name is part of who is watching, so its home is the Profile page; a search leads there.
    led("name", Icon.PROFILE, "Name", "Rename this profile, on your profile page", "rename profile who", SettingsCategory.PRIVACY, onPage = false) { app.profileSettingAsked = "name"; app.go(Destination.Profiles) }
    addAll(privacySettings(app))
    addAll(downloadSettings(app))
    led("sources", Icon.SOURCES, "Your sources", "Add, check, hide, or remove folders, servers, and shares", "add media library folder server jellyfin plex share network remove manage", SettingsCategory.SOURCES, SettingScope.DEVICE, onPage = false) { app.openUtility(Destination.Sources) }
    addAll(sharedDeviceSettings(app))
    // Whether titles, descriptions, and artwork may be looked up online: a privacy choice for the device, so it is
    // the viewer's to make. Only where the build has a provider to ask (docs/product/METADATA.md, "Online lookups").
    val lookup = "internet posters pictures descriptions privacy tmdb network"
    if (app.hasMetadataProvider) {
        add(Setting("online", "Online metadata & artwork", lookup, SettingsCategory.PRIVACY, SettingScope.DEVICE) { modifier ->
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
        add(Setting("online", "Online metadata & artwork", lookup, SettingsCategory.PRIVACY, SettingScope.DEVICE) { modifier ->
            Text(
                ONLINE_METADATA_UNAVAILABLE,
                modifier.fillMaxWidth().readable(Shapes.medium).semantics(mergeDescendants = true) {}.padding(horizontal = 14.dp, vertical = 11.dp),
                style = LocalTypography.current.caption,
                color = RefluxColors.contentSecondary,
            )
        })
    }
    // How large Reflux draws itself (O): a device setting, as the display's own scaling is.
    add(Setting("ui-scale", "Interface size", "text larger smaller bigger zoom scale font big", SettingsCategory.APPEARANCE, SettingScope.DEVICE, group = "device") { modifier ->
        StepRow(
            "Interface size",
            "Everything Reflux shows, larger or smaller, on top of your system's own settings. The picture and subtitles keep their size.",
            "${app.uiScale}%",
            order = app.uiScale,
            previous = app.uiScales.lastOrNull { it < app.uiScale }?.let { { app.setUiScale(it) } },
            next = app.uiScales.firstOrNull { it > app.uiScale }?.let { { app.setUiScale(it) } },
            modifier = modifier,
        )
    })
    // The same choice as LT's (B-067): offered with a controller in hand, and wherever the hints are hidden, so they can be had back.
    if (app.input.controllerFamily != null || app.hintsHidden) {
        add(Setting("hints", "Controller hints", "buttons prompts gamepad help", SettingsCategory.APPEARANCE, SettingScope.DEVICE, group = "device") { modifier ->
            SwitchRow("Controller hints", "What a controller's buttons do, at the edge of the screen and in the player. LT hides and shows them too.", !app.hintsHidden, modifier) { app.toggleHints() }
        })
    }
    // What is heard (F-007): the menus' own sounds, where there is a way to play them.
    if (app.sounds.available) {
        add(Setting("menu-sounds", "Menu sounds", "audio click noise volume quiet mute sound", SettingsCategory.AUDIO, SettingScope.DEVICE, group = "menu-sounds") { modifier ->
            SwitchRow(
                "Menu sounds",
                "Soft sounds as you move through Reflux with a controller, a remote, or the arrow keys. Never while something plays.",
                app.sounds.on, modifier,
            ) { app.setMenuSounds(!app.sounds.on) }
        })
        // Their own volume (AC-UX-29-4), apart from playback's; each step is heard as it is chosen. Only while they are on.
        if (app.sounds.on) {
            add(Setting("menu-sounds-volume", "Menu sounds volume", "audio click noise volume quiet loud louder softer sound level", SettingsCategory.AUDIO, SettingScope.DEVICE, group = "menu-sounds") { modifier ->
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
        add(Setting("interface-haptics", "Interface haptics", "vibration vibrate tap feel buzz touch", SettingsCategory.APPEARANCE, SettingScope.DEVICE, group = "device") { modifier ->
            SwitchRow(
                "Interface haptics",
                "A light tap from this device for a few things you do by touch: a switch changing, a pull to refresh, a wrong PIN. Off until you turn it on.",
                app.haptics.interfaceOn, modifier,
            ) { app.setInterfaceHaptics(!app.haptics.interfaceOn) }
        })
    }
    if (app.platform.controllerRumble != null) {
        add(Setting("controller-rumble", "Controller rumble", "vibration vibrate haptics gamepad feel motors", SettingsCategory.APPEARANCE, SettingScope.DEVICE, group = "device") { modifier ->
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
            add(Setting("passthrough/${format.name}", "Pass $name to the receiver", "audio sound surround home theatre receiver amp hdmi spdif bitstream dolby dts atmos", SettingsCategory.AUDIO, SettingScope.DEVICE, advanced = true) { modifier ->
                SwitchRow(
                    "Pass $name to the receiver",
                    "Off until you turn it on.",
                    format in app.passthroughFormats, modifier,
                ) { app.setPassthrough(format, format !in app.passthroughFormats) }
            })
        }
    }
    add(Setting("next-episode", "Play the next episode", "autoplay auto play countdown binge up next continue", SettingsCategory.PLAYBACK, SettingScope.PROFILE) { modifier ->
        SwitchRow(
            "Play the next episode",
            if (app.playsNextEpisode) "When an episode ends, the next begins after ten seconds." else "When an episode ends, Reflux offers the next and waits.",
            app.playsNextEpisode, modifier,
        ) { app.setPlaysNextEpisode(!app.playsNextEpisode) }
    })
    if (app.platform.offersHdrChoice) {
        add(Setting("hdr-output", "HDR output", "picture hdr10 hlg dolby vision colour tone mapping sdr display tv", SettingsCategory.PLAYBACK, SettingScope.DEVICE) { modifier ->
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
        add(Setting("steam", "Add Reflux to Steam", "big picture deck library remove games", SettingsCategory.INTEGRATIONS, SettingScope.DEVICE) { modifier -> Box(modifier) { SteamRow(steam) } })
    }
    // Reflux itself: its version, privacy, credits, and help are the About page's own; a search leads there.
    led("about", Icon.INFO, "About Reflux", "Version ${app.platform.build.version}, privacy, help, licenses, and credits", "version privacy help licenses licences credits feedback", SettingsCategory.ABOUT, SettingScope.REFLUX, onPage = false) {
        app.navigator.open(Destination.SettingsPage(SettingsCategory.ABOUT))
    }
    if (app.canSaveSupportReport) {
        led("support-report", Icon.INFO, "Save a support report", "On the About page", "diagnostics logs problem bug help", SettingsCategory.ABOUT, SettingScope.REFLUX, onPage = false) {
            app.navigator.open(Destination.SettingsPage(SettingsCategory.ABOUT))
        }
    }
}

/** What few need, closed until asked for; its state is said. */
@Composable
private fun AdvancedHeading(title: String, summary: String, open: Boolean, modifier: Modifier, onToggle: () -> Unit) {
    Pressable(
        onToggle,
        modifier.fillMaxWidth().heading().semantics { stateDescription = if (open) "Expanded" else "Collapsed" },
        Shapes.medium, lift = 0f,
    ) { _, pointed ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (pointed) 0.07f else 0f)).padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = LocalTypography.current.bodyStrong)
                Text(summary, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
            }
            DisclosureChevron(open)
        }
    }
}

/**
 * A setting with a value among a few steps: its name and what it does, then a step down, the value, and a step up. Left and
 * right (and a screen reader's actions) step it while the row has focus, and stay on it at either end; the arrows are a pointer's
 * and a finger's.
 */
@Composable
internal fun StepRow(title: String, body: String, value: String, order: Int, previous: (() -> Unit)?, next: (() -> Unit)?, modifier: Modifier = Modifier) {
    // Beside the arrows a phone leaves the description a column of a few words; there it goes beneath them (SP-04).
    val beneath = dev.reflux.ui.theme.LocalLayout.current.navigation == dev.reflux.design.NavigationStyle.BOTTOM_BAR
    // On a television the arrows are as large as the layout asks of any control; elsewhere they stay tight beside the value.
    val television = dev.reflux.ui.theme.LocalLayout.current.formFactor == dev.reflux.design.FormFactor.TV
    androidx.compose.foundation.layout.Column(
        // The same plate as a switch's row beside it.
        modifier.fillMaxWidth().stepsWithDirections(previous, next).readable(Shapes.medium).background(States.layer(if (LocalInCard.current) 0f else 0.03f), Shapes.medium)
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
                if (!beneath) Text(body, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
            }
            dev.reflux.ui.components.IconButton(Icon.CHEVRON_LEFT, "Smaller", { previous?.invoke() }, Modifier.focusProperties { canFocus = false }, size = 36.dp, iconSize = 16.dp, compact = !television, enabled = previous != null)
            dev.reflux.ui.components.StepValue(value, order, Modifier.widthIn(min = 52.dp))
            dev.reflux.ui.components.IconButton(Icon.CHEVRON_RIGHT, "Larger", { next?.invoke() }, Modifier.focusProperties { canFocus = false }, size = 36.dp, iconSize = 16.dp, compact = !television, enabled = next != null)
        }
        if (beneath) Text(body, Modifier.padding(bottom = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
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
            Modifier.semantics { if (busy) stateDescription = "Working" },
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
        add(Setting("updated", "What's new", "$words changes changelog notes", SettingsCategory.ABOUT, SettingScope.DEVICE) { modifier -> UpdatedLine(app, modifier) })
    }
    when (val status = updates.status) {
        UpdateStatus.Unavailable -> return
        UpdateStatus.NoKey -> add(Setting("updates", "Updates", words, SettingsCategory.ABOUT, SettingScope.DEVICE) { modifier ->
            Text(
                "${dev.reflux.ui.state.NO_KEY_SENTENCE} New versions are listed at reflux.rsxdevelops.dev.",
                modifier.fillMaxWidth().readable(Shapes.medium).semantics(mergeDescendants = true) {}.padding(horizontal = 14.dp, vertical = 11.dp),
                style = LocalTypography.current.caption, color = RefluxColors.contentSecondary,
            )
        })
        is UpdateStatus.Store -> add(Setting("updates", "Updates", words, SettingsCategory.ABOUT, SettingScope.DEVICE) { modifier ->
            Text(
                "Updated through ${status.through}. Reflux makes no request of its own to look for new versions.",
                modifier.fillMaxWidth().readable(Shapes.medium).semantics(mergeDescendants = true) {}.padding(horizontal = 14.dp, vertical = 11.dp),
                style = LocalTypography.current.caption, color = RefluxColors.contentSecondary,
            )
        })
        else -> {
            add(Setting("updates", "Check for updates", words, SettingsCategory.ABOUT, SettingScope.DEVICE) { modifier ->
                SwitchRow(
                    "Check for updates",
                    "Ask Reflux's website once a day whether a newer version exists. The request carries no version, device, or identifier, and the answer must be signed. Off until you turn it on.",
                    updates.enabled, modifier,
                ) { updates.turn(!updates.enabled) }
            })
            if (updates.enabled) {
                add(Setting("update-channel", "Update channel", "$words stable candidate rc", SettingsCategory.ABOUT, SettingScope.DEVICE) { modifier ->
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
                add(Setting("update-check", "Check now", "$words now status", SettingsCategory.ABOUT, SettingScope.DEVICE) { modifier ->
                    val checking = status == UpdateStatus.Checking
                    val back = rememberFocusReturn("settings/update-check")
                    Option(Icon.REFRESH, "Check now", status.sentence(updates.lastCheckedMs, app.library.currentTime()), modifier.then(back.modifier).semantics { if (checking) stateDescription = "Working" }) {
                        if (!checking) updates.checkNow()
                    }
                })
                add(Setting("update-notice", "Available update", "$words available", SettingsCategory.ABOUT, SettingScope.DEVICE) { modifier -> UpdateNotice(app, modifier, stays = true) })
            }
        }
    }
}
