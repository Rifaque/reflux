package dev.reflux.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.reflux.core.profile.PinPolicy
import dev.reflux.design.MaterialRole
import dev.reflux.library.Profile
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.InputKind
import dev.reflux.ui.components.LocalFocusScreen
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.TextInput
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.absorbsPointer
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.pane
import dev.reflux.ui.components.rememberPanelReturn
import dev.reflux.ui.components.rememberFocusReturn
import dev.reflux.ui.components.returnsFocus
import dev.reflux.ui.components.takesFocus
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.ProfileGate
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass

/**
 * A profile's mark: its initial in a neutral circle (docs/product/DESIGN.md: the interface takes no color of its own). The
 * active profile's is lit; what tells profiles apart is the name beside it, never a color.
 */
@Composable
internal fun ProfileMark(profile: Profile?, size: Dp = 40.dp, lit: Boolean = false) {
    val initial = profile?.name?.trim()?.firstOrNull()?.uppercaseChar()?.toString()
    Box(
        Modifier.size(size).background(States.layer(if (lit) 0.9f else 0.12f), CircleShape).border(1.dp, States.layer(0.18f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (initial != null) {
            // Beside the navigation's icons the mark is icon-sized, and so is its letter: about half the circle, never the
            // body text's size crammed into it (the owner's walk, 2026-11-20).
            val typography = LocalTypography.current
            Text(
                initial,
                style = when {
                    size >= 56.dp -> typography.title
                    size >= 40.dp -> typography.bodyStrong
                    else -> typography.bodyStrong.copy(fontSize = androidx.compose.ui.unit.TextUnit(size.value * 0.46f, androidx.compose.ui.unit.TextUnitType.Sp), lineHeight = androidx.compose.ui.unit.TextUnit(size.value * 0.6f, androidx.compose.ui.unit.TextUnitType.Sp))
                },
                color = if (lit) RefluxColors.background else RefluxColors.contentPrimary,
            )
        } else {
            Icon(Icon.PROFILE, size = size * 0.5f, tint = if (lit) RefluxColors.background else RefluxColors.contentPrimary)
        }
    }
}

/**
 * Who is watching (docs/product/NAVIGATION.md, section 1): the profile entry of the utility area. The profiles of this
 * installation, switching between them, adding one, and deleting one that is not open. On a phone, where the utility
 * area is this one entry, it also leads to Downloads, Sources, and Settings.
 */
@Composable
internal fun ProfilesScreen(app: AppState) {
    LaunchedEffect(Unit) { app.loadProfiles() }
    // A phone, upright or on its side: its utility area is this one entry.
    val phone = LocalLayout.current.navigation.let { it == dev.reflux.design.NavigationStyle.BOTTOM_BAR || it == dev.reflux.design.NavigationStyle.COMPACT_RAIL }
    var adding by remember { mutableStateOf(false) }
    // One profile is managed at a time, in a panel under its row (the owner's walk, 2026-11-20): its own actions with it,
    // never a list of every profile's Delete appended below them all.
    var managing by remember { mutableStateOf<Any?>(null) }
    // Focus comes back to what opened a panel in place, when it closes (for input that shows focus).
    val addReturn = rememberPanelReturn()
    val manageReturn = rememberPanelReturn()
    val settings = rememberProfileSettings()
    // Once the profile is gone, its panel is too.
    LaunchedEffect(app.profiles) {
        if (managing != null && app.profiles.none { it.id == managing }) {
            managing = null
            manageReturn.back()
        }
    }
    // A guest has one page: what a guest visit is, and the way to end it. Nothing of anyone's profiles is on it.
    if (app.isGuest) return GuestPage(app)
    // The settings of one kind are folded under their title, so that the page is the list of people first and one question per title.
    var open by remember { mutableStateOf(setOf<String>()) }
    fun fold(group: String, on: Boolean) { open = if (on) open + group else open - group }
    val asked = app.profileSettingAsked
    LaunchedEffect(asked) { asked?.let { key -> settingGroup(key)?.let { fold(it, true) } } }
    LaunchedEffect(Unit) { app.loadSharing() }
    val people = app.profilesByRecent
    Page(goTo = asked, onThere = {
        when (asked) {
            "name", "profile-title" -> settings.nameReturn.back()
            "pin" -> settings.pinReturn.back()
            "clear" -> settings.clearReturn.back()
        }
        app.profileSettingAsked = null
    }) {
        item(key = "heading") {
            Heading(
                if (app.profilesShown) "Who's watching" else "Profile",
                if (app.profilesShown) "Each profile has its own watch history, favorites, collections, and server accounts." else "Add a profile for each person who watches here. Each keeps their own history, favorites, and server accounts.",
            )
        }
        people.forEach { profile ->
            item(key = "profile/${profile.id.value}") {
                val manage = managing == profile.id
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // The open profile's own settings are below, under its name: its row has nothing more to manage. Deleting is for a profile that manages the device.
                    ProfileRow(
                        profile,
                        if (profile.active) Modifier.initialFocus() else Modifier,
                        manage = if (profile.active || !app.mayManage) null else ManageButton(manage, if (manage) manageReturn else null) { managing = if (manage) null else profile.id },
                    ) { app.chooseProfile(profile) }
                    if (manage) ManageProfile(app, profile, onClose = { managing = null; app.deletionRefused = null; manageReturn.back() })
                }
            }
        }
        if (app.profiles.size > 1 && app.mayManage) {
            item(key = "delete-note") {
                Text("To delete this profile, switch to another one first.", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
            }
        }
        // Leaving the open profile without choosing another yet (B-017): Reflux then asks who is watching.
        if (app.profilesShown) {
            item(key = "log-out") {
                Button("Log out of ${app.activeProfile?.name ?: "this profile"}", { app.logOut() }, Modifier.padding(top = 4.dp), icon = Icon.LOCK, style = ButtonStyle.QUIET)
            }
        }
        // Adding is apart from any one profile's management.
        item(key = "add") {
            if (adding) {
                ClosesOnBack(app) { adding = false; addReturn.back() }
                AddProfile(onAdd = { name -> adding = false; addReturn.back(); app.addProfile(name) }, onCancel = { adding = false; addReturn.back() })
            } else {
                FlowRow(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button("Add a profile", { adding = true }, Modifier.returnsFocus(addReturn), icon = Icon.PLUS, style = ButtonStyle.QUIET)
                    if (app.guestOffered) Button("Guest", { app.startGuestVisit() }, icon = Icon.PROFILE, style = ButtonStyle.QUIET)
                }
            }
        }
        // A phone's utility area is this one entry: the rest of it is reached from here, before the profile's own settings
        // so that it is in sight, and Back comes back here (docs/product/NAVIGATION.md, section 2).
        if (phone) {
            item(key = "utility") { Section("More") }
            if (Destination.Downloads in app.utilityDestinations) {
                item(key = "downloads") { UtilityLink(app, Destination.Downloads, Icon.DOWNLOAD, "Downloads", "Everything kept on this device for watching offline.") }
            }
            if (Destination.Sources in app.utilityDestinations) {
                item(key = "sources") { UtilityLink(app, Destination.Sources, Icon.SOURCES, "Sources", "Folders, servers, and shares your library comes from.") }
            }
            if (Destination.Settings in app.utilityDestinations) {
                item(key = "settings") { UtilityLink(app, Destination.Settings, Icon.SETTINGS, "Settings", "This device: online lookups, sounds, haptics, appearance, and About Reflux.") }
            }
            pinnedPlaces(app)
        }
        // The open profile's own settings: here, their one home, and nowhere else (RC 1 Part 2, A).
        item(key = "profile-title") { Section(if (app.profilesShown) "${app.activeProfile?.name ?: "This profile"}'s settings" else "Your settings") }
        // The name, PIN and history have always been here, and stay in the open; what is newer is folded under its title.
        profileSettings(app, settings)
        privacySettings(app, settings)
        folded(open, ::fold, "playback", Icon.PLAY, "Languages and subtitles", "Audio and subtitle languages, and when subtitles show") { playbackSettings(app) }
        folded(open, ::fold, "look", Icon.SETTINGS, "Look", "Media Atmosphere, contrast and motion for this profile") { lookSettings(app) }
        if (app.mayManage) {
            item(key = "device-title") { Section("This device") }
            folded(open, ::fold, "device", Icon.SOURCES, "Shared device", "Guests, who manages the device, who sees which source") { sharedDeviceSettings(app) }
        }
    }
}

/** The page a guest has: what a visit is, and the way out. */
@Composable
private fun GuestPage(app: AppState) {
    Page {
        item(key = "heading") { Heading("Guest", "A guest sees only what the household chose for guests. Nothing a guest watches or does is kept, and nothing is sent to a server.") }
        item(key = "end") { Button("End guest visit", { app.endGuestVisit() }, Modifier.initialFocus(), icon = Icon.LOCK, style = ButtonStyle.PRIMARY) }
        item(key = "who") { Button("Who's watching", { app.askWhoIsWatching() }, icon = Icon.PROFILE, style = ButtonStyle.QUIET) }
    }
}

/** What a page with no right to the device's pages says; there is one way on. */
@Composable
internal fun DeviceManagersOnlyScreen(app: AppState) {
    Page {
        item(key = "heading") { Heading("Only for the profile that manages this device", "Sources and Settings belong to the device, and this profile does not manage it. Ask a profile that does.") }
        item(key = "home") { Button("Home", { app.go(Destination.Home) }, Modifier.initialFocus(), icon = Icon.HOME, style = ButtonStyle.PRIMARY) }
    }
}

/** The group of the Profile page a setting of the open profile is in, by its key; null for one that is not one of them. */
private fun settingGroup(key: String): String? = when (key) {
    else -> null
}

/** One title on the Profile page that folds its settings away, with what is inside it said under it. */
private fun androidx.compose.foundation.lazy.LazyListScope.folded(
    open: Set<String>,
    fold: (String, Boolean) -> Unit,
    group: String,
    icon: Icon,
    title: String,
    summary: String,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit,
) {
    val shown = group in open
    item(key = "fold/$group") { FoldHeader(icon, title, summary, shown) { fold(group, !shown) } }
    if (shown) content()
}

/** One of the utility area's other destinations, from a phone's Profile: opened above it, and focus comes back to it. */
@Composable
private fun UtilityLink(app: AppState, section: Destination.Section, icon: Icon, title: String, body: String) {
    val back = rememberFocusReturn("profiles/${title.lowercase()}")
    Option(icon, title, body, back.modifier) {
        back.leaving()
        app.openUtility(section)
    }
}

/** A profile row's own management button: open or closed, and where focus returns when its panel closes. */
private class ManageButton(val open: Boolean, val returns: dev.reflux.ui.components.PanelReturn?, val toggle: () -> Unit)

@Composable
private fun ProfileRow(profile: Profile, modifier: Modifier = Modifier, manage: ManageButton? = null, onClick: () -> Unit) {
    if (manage == null) return ProfileCard(profile, modifier, onClick)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        ProfileCard(profile, modifier.weight(1f), onClick)
        dev.reflux.ui.components.IconButton(
            Icon.MORE,
            if (manage.open) "Close ${profile.name}'s options" else "Manage ${profile.name}",
            manage.toggle,
            manage.returns?.let { Modifier.returnsFocus(it) } ?: Modifier,
            size = 44.dp,
            glass = true,
            selected = manage.open,
        )
    }
}

/**
 * What can be done with another profile than the open one, under its row: deleted, after a confirmation, and with its own
 * PIN where it has one (docs/product/WATCH_STATE.md, "Profiles"). Its name and PIN are its owner's, changed from within it.
 * The open profile is not deleted while open (switch first), so Reflux is never left without one; its own settings are
 * further down the page.
 */
@Composable
private fun ManageProfile(app: AppState, profile: Profile, onClose: () -> Unit) {
    var confirming by remember(profile.id) { mutableStateOf(false) }
    var askingPin by remember(profile.id) { mutableStateOf(false) }
    val backOut = {
        when {
            confirming || askingPin -> { confirming = false; askingPin = false; app.deletionRefused = null }
            else -> onClose()
        }
    }
    if (!confirming) ClosesOnBack(app, backOut)
    Column(
        Modifier.fillMaxWidth().padding(start = 16.dp).glass(MaterialRole.ELEVATED, Shapes.large).padding(16.dp).pane("${profile.name}, options", onClose),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        when {
            askingPin -> DeletionPin(app, profile, onCancel = { askingPin = false; confirming = false; app.deletionRefused = null })
            confirming -> Confirm(
                app,
                "Delete ${profile.name}?",
                "Its watch history, favorites, collections, and downloads go, and its server accounts are signed out of on this device. Your servers keep their own history.",
                confirm = "Delete",
                onConfirm = { if (profile.hasPin) askingPin = true else { confirming = false; app.deleteProfile(profile) } },
                onCancel = { confirming = false },
            )
            else -> {
                Button("Delete ${profile.name}…", { confirming = true }, Modifier.initialFocus().takesFocus(), style = ButtonStyle.QUIET)
                Text(
                    if (profile.hasPin) "Its name and PIN are changed from within it. Deleting it asks for its PIN." else "Its name and PIN are changed from within it.",
                    style = LocalTypography.current.caption,
                    color = RefluxColors.contentTertiary,
                )
            }
        }
    }
}

@Composable
private fun ProfileCard(profile: Profile, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = Shapes.large
    Pressable(
        onClick,
        modifier.fillMaxWidth().semantics {
            selected = profile.active
            stateDescription = listOfNotNull(if (profile.active) "Watching now" else null, if (profile.hasPin) "Asks for a PIN" else null).joinToString(", ")
        },
        shape,
        lift = 0.1f,
        role = Role.Button,
    ) { active ->
        Row(
            Modifier.fillMaxWidth().glass(MaterialRole.ELEVATED, shape).background(States.layer(if (active) 0.07f else 0f)).padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileMark(profile, 44.dp, lit = profile.active)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(profile.name, style = LocalTypography.current.bodyStrong, maxLines = 1)
                if (profile.active) Text("Watching now", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1)
            }
            if (profile.hasPin) Icon(Icon.LOCK, size = 18.dp, tint = RefluxColors.contentTertiary)
        }
    }
}

@Composable
private fun AddProfile(onAdd: (String) -> Unit, onCancel: () -> Unit) {
    var name by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().glass(MaterialRole.ELEVATED, Shapes.large).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        var refusals by remember { mutableStateOf(0) }
        val add: () -> Unit = { if (name.isBlank()) refusals++ else onAdd(name) }
        TextInput(
            name, { name = it.take(40) }, "Name", Modifier.initialFocus().takesFocus(), last = true, required = true,
            problem = NAME_NEEDED.takeIf { refusals > 0 && name.isBlank() }, refusals = refusals, check = ::nameProblem, onDone = add,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button("Add", add, style = ButtonStyle.PRIMARY)
            Button("Cancel", onCancel, style = ButtonStyle.QUIET)
        }
    }
}

/** A question that changes something that cannot be undone, said plainly, with the safe answer in reach first. */
@Composable
internal fun Confirm(app: AppState, title: String, body: String, confirm: String, onConfirm: () -> Unit, onCancel: () -> Unit) {
    ClosesOnBack(app, onCancel)
    Column(Modifier.fillMaxWidth().glass(MaterialRole.ELEVATED, Shapes.large).padding(16.dp).pane(title, onCancel), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, Modifier.heading(), style = LocalTypography.current.bodyStrong)
        Text(body, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button("Keep", onCancel, Modifier.initialFocus().takesFocus(), style = ButtonStyle.QUIET)
            Button(confirm, onConfirm, style = ButtonStyle.GLASS)
        }
    }
}

/** While shown, Back (a remote's, a controller's B, Escape) closes this panel before anything else on the page does. */
@Composable
internal fun ClosesOnBack(app: AppState, close: () -> Unit) {
    val current by rememberUpdatedState(close)
    val page = LocalFocusScreen.current
    DisposableEffect(app, page) {
        val panel = AppState.OpenPanel(page) { current() }
        app.openPanel(panel)
        onDispose { app.closedPanel(panel) }
    }
}

/**
 * Asking who is watching ([AppState.profileGate]): over everything, which it makes inert. Choosing a profile, or
 * entering the PIN of the one being opened.
 */
@Composable
internal fun ProfileGateOverlay(app: AppState, gate: ProfileGate) {
    val layout = LocalLayout.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    androidx.compose.foundation.layout.BoxWithConstraints(
        Modifier.fillMaxSize().background(RefluxColors.background).absorbsPointer().pane(if (gate is ProfileGate.Unlock) "Enter PIN" else "Who's watching"),
        contentAlignment = Alignment.Center,
    ) {
        // The PIN pad is docked at the foot, over the gate (B2-014): the gate keeps to the room above it, and shows its
        // field and what follows it there, so the field is in sight and the pad never repeats it, on a television too.
        val padTop = app.keyboardTop.takeIf { app.keyboard?.kind == InputKind.PIN && app.keyboardPlacement == dev.reflux.ui.state.KeyboardPlacement.DOCKED }
        val underPad = padTop?.let { with(density) { (constraints.maxHeight - it).coerceAtLeast(0f).toDp() } } ?: 0.dp
        val scroll = rememberScrollState()
        if (underPad > 0.dp) {
            LaunchedEffect(scroll) { androidx.compose.runtime.snapshotFlow { scroll.maxValue }.collect { scroll.scrollTo(it) } }
        }
        Column(
            Modifier.padding(bottom = underPad).widthIn(max = 520.dp).fillMaxWidth().verticalScroll(scroll).padding(horizontal = layout.safeMarginDp.dp + 8.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (gate) {
                is ProfileGate.Choose -> {
                    Text("Who's watching?", Modifier.heading(), style = LocalTypography.current.headline, align = TextAlign.Center)
                    // The one used last first, and focus on the one watching now (PROF-06).
                    val choices = app.profilesByRecent
                    val first = choices.firstOrNull { it.active } ?: choices.firstOrNull()
                    choices.forEach { profile ->
                        ProfileRow(profile, if (profile == first) Modifier.initialFocus() else Modifier) { app.chooseProfile(profile) }
                    }
                    if (app.guestOffered && !app.isGuest) Button("Guest", { app.startGuestVisit() }, icon = Icon.PROFILE, style = ButtonStyle.QUIET)
                    if (!gate.required) Button("Cancel", { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }, style = ButtonStyle.QUIET)
                }
                is ProfileGate.Unlock -> when {
                    gate.resetting -> ResetProfile(app, gate)
                    gate.forgetting -> ForgotPin(app, gate)
                    else -> PinEntry(app, gate)
                }
            }
        }
    }
}

/** Asks for [profile]'s own PIN before it is deleted; a wrong one deletes nothing and counts as a try. */
@Composable
private fun DeletionPin(app: AppState, profile: Profile, onCancel: () -> Unit) {
    val refused = app.deletionRefused?.takeIf { it.profile == profile.id }
    var pin by remember(profile.id, refused?.attempt) { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().glass(MaterialRole.ELEVATED, Shapes.large).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Enter ${profile.name}'s PIN to delete it.", Modifier.heading(), style = LocalTypography.current.bodyStrong)
        TextInput(
            pin,
            { typed -> pin = typed.filter(Char::isDigit).take(PinPolicy.LENGTH); if (pin.length == PinPolicy.LENGTH) app.deleteProfile(profile, pin) },
            "PIN",
            Modifier.widthIn(max = 260.dp).initialFocus().takesFocus(),
            kind = InputKind.PIN,
            last = true,
            problem = refused?.problem,
            refusals = refused?.attempt ?: 0,
            onDone = { if (pin.length == PinPolicy.LENGTH) app.deleteProfile(profile, pin) },
        )
        Button("Cancel", onCancel, style = ButtonStyle.QUIET)
    }
}

@Composable
private fun PinEntry(app: AppState, gate: ProfileGate.Unlock) {
    var pin by remember(gate.profile.id, gate.attempt) { mutableStateOf("") }
    ProfileMark(gate.profile, 64.dp, lit = true)
    Text(gate.profile.name, Modifier.heading(), style = LocalTypography.current.headline, align = TextAlign.Center)
    Text("Enter this profile's PIN.", color = RefluxColors.contentSecondary, align = TextAlign.Center)
    TextInput(
        pin,
        { typed -> pin = typed.filter(Char::isDigit).take(PinPolicy.LENGTH); if (pin.length == PinPolicy.LENGTH) app.enterPin(pin) },
        "PIN",
        Modifier.widthIn(max = 260.dp).initialFocus(),
        kind = InputKind.PIN,
        last = true,
        problem = gate.problem,
        refusals = gate.attempt,
        onDone = { if (pin.length == PinPolicy.LENGTH) app.enterPin(pin) },
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (app.profilesShown) Button("Someone else", { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }, style = ButtonStyle.QUIET)
        else if (!gate.required) Button("Cancel", { app.dispatch(dev.reflux.core.input.SemanticAction.BACK) }, style = ButtonStyle.QUIET)
    }
    Button("Forgot PIN", { app.forgotPin() }, style = ButtonStyle.QUIET)
}

/**
 * Forgot PIN (DECISIONS.md, 2026-11-19): the choices, with the safe one first. Keep profile changes nothing. Where the
 * device has a lock of its own, the system can confirm its owner and the PIN goes while everything stays (the old PIN is
 * never revealed, and Reflux never sees what is entered there). Reset profile is the destructive one, asked again
 * before anything goes ([ResetProfile]).
 */
@Composable
private fun ForgotPin(app: AppState, gate: ProfileGate.Unlock) {
    val name = gate.profile.name
    ProfileMark(gate.profile, 64.dp, lit = true)
    Text("Forgot $name's PIN?", Modifier.heading(), style = LocalTypography.current.headline, align = TextAlign.Center)
    Text("Reflux can't show or recover a PIN.", color = RefluxColors.contentSecondary, align = TextAlign.Center)
    val system = app.systemConfirmsOwner
    if (system) {
        Text(
            "Confirm it's you with this device's fingerprint, face, or screen lock to remove the PIN. $name's history, favorites, and sign-ins stay.",
            style = LocalTypography.current.caption,
            color = RefluxColors.contentTertiary,
            align = TextAlign.Center,
        )
    }
    gate.problem?.let { Text(it, Modifier.announces(it), color = RefluxColors.contentSecondary, align = TextAlign.Center) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button("Keep profile", { app.forgotPin(false) }, Modifier.initialFocus(), style = ButtonStyle.QUIET)
        if (system) Button("Use device lock", { app.removeForgottenPinWithSystem() }, style = ButtonStyle.GLASS, icon = Icon.LOCK)
        Button("Reset profile…", { app.confirmProfileReset() }, style = ButtonStyle.QUIET)
    }
}

/**
 * Starting a profile over when its PIN is forgotten: said plainly, with what goes and what stays, and the safe answer
 * first. The PIN protected what the profile kept, so that goes with it.
 */
@Composable
private fun ResetProfile(app: AppState, gate: ProfileGate.Unlock) {
    val name = gate.profile.name
    ProfileMark(gate.profile, 64.dp, lit = true)
    Text("Reset $name?", Modifier.heading(), style = LocalTypography.current.headline, align = TextAlign.Center)
    Text(
        "A forgotten PIN can't be recovered. Resetting removes the PIN and, because the PIN kept them private, everything $name kept on this device: " +
            "its watch history, favorites, collections, chosen versions, its downloads, and its sign-ins to servers.",
        color = RefluxColors.contentSecondary,
        align = TextAlign.Center,
    )
    Text(
        "Your media, your servers and their own watch history, shared folders, and other profiles are not changed. You can sign in to your servers again afterwards.",
        style = LocalTypography.current.caption,
        color = RefluxColors.contentTertiary,
        align = TextAlign.Center,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button("Keep profile", { app.forgotPin(false) }, Modifier.initialFocus(), style = ButtonStyle.QUIET)
        Button("Reset profile", { app.resetForgottenProfile() }, style = ButtonStyle.GLASS)
    }
}
