package dev.reflux.ui.screens

import dev.reflux.core.net.LocalNetworkAccess
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.Shapes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.SectionKind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import dev.reflux.design.NavigationStyle
import dev.reflux.design.FormFactor
import dev.reflux.design.MaterialRole
import dev.reflux.design.Motion
import dev.reflux.ui.LocalChromeInsets
import dev.reflux.ui.ReportPageScroll
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.FocusRingReach
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.LocalButtonTextGrows
import dev.reflux.ui.components.InputKind
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.components.TextInput
import dev.reflux.ui.components.WorkingArc
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.initialFocus
import dev.reflux.ui.components.rememberFocusReturn
import dev.reflux.ui.components.PanelReturn
import dev.reflux.ui.components.rememberPanelReturn
import dev.reflux.ui.components.returnsFocus
import dev.reflux.ui.components.pane
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.SourceAddress
import dev.reflux.ui.state.SourceRow
import dev.reflux.ui.state.SourceSetup
import dev.reflux.ui.state.libraryState
import dev.reflux.ui.state.pageState
import dev.reflux.ui.state.sourcesModel
import dev.reflux.ui.state.otherAccountOfThisProfile
import dev.reflux.library.LibraryScope
import dev.reflux.library.PinList
import dev.reflux.library.endpoints
import dev.reflux.ui.state.destination
import dev.reflux.ui.state.spokenName
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass
import dev.reflux.ui.theme.tween
import dev.reflux.ui.state.contents
import dev.reflux.ui.state.Formatting
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.IconSwap
import dev.reflux.library.SourceLibrary
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.semantics.toggleableState
import dev.reflux.ui.components.Disclosure
import dev.reflux.ui.components.DisclosureChevron
import dev.reflux.ui.components.SwitchMark
import dev.reflux.ui.state.Problems
import dev.reflux.ui.components.giveFocus
import dev.reflux.ui.components.LocalFocusEntry

/** The width a page of rows and forms keeps to, however wide the window: a column to read, not a dashboard. */
private val PageWidth = 640.dp

/** A page that is one calm column in the middle of the screen, starting below the navigation. */
@Composable
internal fun Page(
    goTo: String? = null,
    onThere: () -> Unit = {},
    list: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState(),
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit,
) {
    val layout = LocalLayout.current
    val insets = LocalChromeInsets.current
    // A row asked for by its key, from a search in Settings: the page goes on until it has it.
    LaunchedEffect(goTo) {
        if (goTo == null) return@LaunchedEffect
        var last = -1
        while (true) {
            androidx.compose.runtime.withFrameNanos { }
            val shown = list.layoutInfo.visibleItemsInfo
            val there = shown.firstOrNull { it.key == goTo }
            if (there != null) { list.scrollToItem(there.index); break }
            val end = shown.lastOrNull()?.index ?: continue
            if (end == last) break
            last = end
            list.scrollToItem(end)
        }
        onThere()
    }
    // Where pages move a row at a time (a television), what goes up under the navigation fades out.
    ReportPageScroll(remember { derivedStateOf { list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > 0 } }.value)
    // On the plain background from top to bottom (D-51): the quiet light is for a page with nothing on it, not behind rows.
    // The list is as wide as the page and its rows keep to the column: the page scrolls wherever the wheel or the finger is, beside
    // the rows as on them. A list only as wide as its rows left the empty sides of a wide window dead.
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val side = maxOf(layout.safeMarginDp.dp, (maxWidth - PageWidth) / 2)
        LazyColumn(
            state = list,
            modifier = Modifier.fillMaxSize().testTag(PAGE_LIST),
            // A phone on its side has no height to give away: where the way back stands beside the column, the page starts at the top (B-344).
            contentPadding = PaddingValues(
                start = side, end = side, bottom = insets.bottom + 16.dp,
                top = if (layout.navigation == dev.reflux.design.NavigationStyle.COMPACT_RAIL && side >= 72.dp && insets.top >= dev.reflux.ui.PageBarHeight) insets.top - 44.dp else insets.top + 8.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

/** The list a [Page] is, for tests. */
internal const val PAGE_LIST = "page-list"

@Composable
internal fun Heading(title: String, body: String?) {
    Column(Modifier.padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, Modifier.heading(), style = LocalTypography.current.headline)
        body?.let { Text(it, color = RefluxColors.contentSecondary) }
    }
}

/**
 * Where the library comes from: every source with whether it is there, and, one step further in, what it
 * is, where, and what can be done about it. A source that is not connected stays here and in the library.
 */
@Composable
internal fun SourcesScreen(app: AppState) {
    val connections = app.platform.connections
    val loaded by app.pageState("sources") { sourcesModel(connections, app.sources) }
    val model = loaded ?: return
    val keptFromHome = app.keptFromHome()
    val reading by app.reading.collectAsState()
    val metadataUnreachable by app.metadataUnreachable.collectAsState()
    // Kept across a visit to a page it leads to (its libraries, signing in again), so coming back finds it open.
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }
    Page {
        item(key = "heading") { QuietHeading("Sources", "Reflux only reads from these: your files are never renamed, moved, or changed.") }
        item(key = "actions") {
            FlowRow(Modifier.padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button("Add media", { app.navigator.open(Destination.AddSource) }, Modifier.initialFocus(), icon = Icon.PLUS, style = ButtonStyle.PRIMARY)
            }
        }
        if (model.rows.isEmpty()) {
            item(key = "empty") {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Nothing has been added yet", Modifier.heading(), style = LocalTypography.current.bodyStrong)
                    Text("Add a folder, a server, or a network share with “Add media”, and your library builds itself.", style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
                }
            }
        }
        if (keptFromHome.isNotEmpty()) item(key = "home-network") { HomeNetworkNotice(app, keptFromHome) }
        val open = model.rows.filter { it.keptOpen }
        if (open.isNotEmpty()) item(key = "kept-open") { OpenSignInsNotice(app, open) }
        items(model.rows, key = { it.id.value }) { row ->
            SourceItem(
                app,
                row,
                expanded = expandedId == row.id.value,
                scanning = row.id in app.checking || row.id in reading,
                onToggle = { expandedId = if (expandedId == row.id.value) null else row.id.value },
            )
        }
        pinnedPlaces(app)
        if (metadataUnreachable) {
            item(key = "metadata") {
                Text(
                    "Titles and artwork couldn't be fetched just now. Your library works without them, and Reflux will try again.",
                    Modifier.padding(top = 6.dp),
                    style = LocalTypography.current.caption,
                    color = RefluxColors.contentTertiary,
                )
            }
        }
        // Who is shown which source is the device's people's to agree on, and is with their other settings; this is the way there.
        if (model.rows.isNotEmpty() && (app.guestOffered || app.profiles.size > 1)) {
            item(key = "sight") {
                val back = rememberFocusReturn("sources/sight")
                Option(Icon.EYE, "Who sees which source", "Choose what guests${if (app.profiles.size > 1) " and each profile" else ""} are shown, in Settings", back.modifier, plate = false) {
                    back.leaving()
                    app.navigator.open(Destination.SettingsPage(dev.reflux.ui.state.SettingsCategory.PRIVACY, at = "source-guests"))
                }
            }
        }
    }
}

/**
 * Says that sign-ins an earlier version saved lie unprotected on this computer (B-303: Linux without a keyring), and offers both
 * ways out: a keyring, which keeps them, or forgetting them. They work until the person chooses, and the notice stays until then.
 */
@Composable
private fun OpenSignInsNotice(app: AppState, rows: List<SourceRow>) {
    var explaining by rememberSaveable { mutableStateOf(false) }
    var forgetting by remember { mutableStateOf(false) }
    val keep = remember { FocusRequester() }
    val asks = remember { FocusRequester() }
    val showsFocus = LocalLayout.current.showsFocus
    val entry = LocalFocusEntry.current
    var asked by remember { mutableStateOf(false) }
    LaunchedEffect(forgetting) {
        val answering = forgetting || asked
        asked = forgetting
        if (showsFocus && answering) entry.giveFocus(if (forgetting) keep else asks)
    }
    val one = rows.size == 1
    val names = rows.map { it.name }.let { if (it.size == 1) it[0] else it.dropLast(1).joinToString(", ") + " and " + it.last() }
    val caption = LocalTypography.current.caption
    Column(
        Modifier.fillMaxWidth().testTag(KEPT_OPEN).glass(MaterialRole.ELEVATED, Shapes.large).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (forgetting) {
            Column(Modifier.pane("Forget the saved sign-in${if (one) "" else "s"}?"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Forget the saved sign-in${if (one) "" else "s"} for $names?", style = LocalTypography.current.bodyStrong)
                Text(
                    "Everything from ${if (one) "it" else "them"} stays in your library. To play from ${if (one) "it" else "them"}, sign in again, " +
                        "each time you start Reflux for as long as there is no keyring." +
                        if (rows.any { it.kind == ConnectionKind.SERVER }) " Reflux also asks the server to sign this device out." else "",
                    style = caption,
                    color = RefluxColors.contentSecondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button("Forget", { forgetting = false; app.forgetOpenSignIns(rows.map { it.id }) })
                    Button("Keep", { forgetting = false }, Modifier.focusRequester(keep), style = ButtonStyle.QUIET)
                }
            }
        } else {
            Text(if (one) "A saved sign-in isn't protected" else "Some saved sign-ins aren't protected", Modifier.heading(), style = LocalTypography.current.bodyStrong)
            Text(
                "An earlier version of Reflux found no keyring on this computer and saved the sign-in for $names in your library as plain text. " +
                    "Anyone who can read your files could use ${if (one) "it" else "them"}. ${if (one) "It keeps" else "They keep"} working until you choose what to do.",
                style = caption,
                color = RefluxColors.contentSecondary,
            )
            Text(copiesAdvice(rows), style = caption, color = RefluxColors.contentSecondary)
            if (explaining) Text(KEYRING_STEPS, style = caption, color = RefluxColors.contentPrimary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(if (explaining) "Hide the steps" else "Set up a keyring", { explaining = !explaining })
                Button(if (one) "Forget the sign-in" else "Forget the sign-ins", { forgetting = true }, Modifier.focusRequester(asks), style = ButtonStyle.QUIET)
            }
        }
    }
}

/** The notice of sign-ins kept in the open, for tests. */
internal const val KEPT_OPEN = "kept-open"

/** What neither way out reaches: a copy of the library made earlier. Only the other side can make that worthless. */
private fun copiesAdvice(rows: List<SourceRow>): String {
    val server = rows.any { it.kind == ConnectionKind.SERVER }
    val share = rows.any { it.kind == ConnectionKind.SHARE }
    val what = listOfNotNull("sign this device out on the server".takeIf { server }, "change the share's password".takeIf { share }).joinToString(" and ")
    return "Backups of your files made earlier can still hold ${if (rows.size == 1) "it" else "them"}. To make those useless, $what, then sign in again."
}

private const val KEYRING_STEPS =
    "Install secret-tool (libsecret-tools on Ubuntu and Debian, libsecret on Fedora and Arch), and have a keyring such as GNOME Keyring or " +
        "KWallet running and unlocked. Then restart Reflux: it moves what it saved into the keyring, and you stay signed in."

private fun iconOf(kind: ConnectionKind?, type: String?): Icon = when (kind) {
    ConnectionKind.SERVER -> Icon.SERVER
    ConnectionKind.SHARE -> if (type == WEB_STORAGE) Icon.CLOUD else Icon.NETWORK
    null -> Icon.DRIVE
}

/** The type of a share that is storage on the web rather than a computer's (WebDAV). */
private const val WEB_STORAGE = "webdav"

/** One icon for each kind of place (SRC-12): a server, a computer's share, web storage or a folder on this device as a source; a library; a folder of a source. */
internal fun iconOf(scope: LibraryScope.OfSource, kind: ConnectionKind?, type: String?): Icon = when {
    scope.section != null -> Icon.LIBRARY
    scope.folder != null -> Icon.FOLDER
    else -> iconOf(kind, type)
}

/**
 * The open profile's pinned places (SRC-01), in their order: gone to, moved, and unpinned. In Sources everywhere, and on a phone in
 * Profile as well, whose bar has no room for them (D-22).
 */
internal fun androidx.compose.foundation.lazy.LazyListScope.pinnedPlaces(app: AppState) {
    val pins = app.pins
    if (pins.isEmpty()) return
    item(key = "pins-title") {
        GroupTitle("Pinned", "${pins.size} of ${PinList.LIMIT}") {
            // Their marks, which are shown, and on a phone which one the bar holds (D-83).
            Button("Arrange navigation", { app.navigator.open(Destination.NavigationLayout) }, icon = Icon.PIN, style = ButtonStyle.QUIET)
        }
    }
    item(key = "pins") {
        GroupSurface {
            pins.forEachIndexed { index, place ->
                val scope = place.pin.scope
                key(scope.toString()) {
                    Box(Modifier.padding(horizontal = 6.dp, vertical = 2.dp)) {
                        PinLine(
                            3,
                            main = { modifier ->
                                Pressable({ app.go(place.destination) }, modifier.semantics { contentDescription = place.spokenName() }, Shapes.small, lift = 0f, actionLabel = "open") { _, pointed ->
                                    Row(
                                        Modifier.fillMaxWidth().background(States.layer(if (pointed) 0.07f else 0f)).padding(horizontal = 4.dp, vertical = 6.dp).clearAndSetSemantics { },
                                        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(Modifier.size(PIN_CONTROL), contentAlignment = Alignment.Center) { PinGlyph(app, place, 20.dp, RefluxColors.contentSecondary) }
                                        PinWords(place.name, place.from(), modifier = Modifier.weight(1f))
                                    }
                                }
                            },
                        ) {
                            IconButton(Icon.CHEVRON_UP, "Move ${place.name} up", { app.movePin(scope, -1) }, size = PIN_CONTROL, iconSize = 18.dp, enabled = index > 0, tint = RefluxColors.contentSecondary)
                            IconButton(Icon.CHEVRON_DOWN, "Move ${place.name} down", { app.movePin(scope, 1) }, size = PIN_CONTROL, iconSize = 18.dp, enabled = index < pins.lastIndex, tint = RefluxColors.contentSecondary)
                            IconButton(Icon.PIN_FILLED, "Unpin ${place.name}", { app.setPinned(scope, false, vanishes = true) }, size = PIN_CONTROL, iconSize = 18.dp, tint = RefluxColors.contentSecondary)
                        }
                    }
                }
            }
        }
    }
}

/**
 * A source as one quiet card: what it is, whether it is there, and whether it is in the library; selecting it
 * shows the rest: its switch and its libraries' (docs/product/NAVIGATION.md, section 5), the way into its own library, and
 * what can be done about it.
 */
@Composable
private fun SourceItem(app: AppState, row: SourceRow, expanded: Boolean, scanning: Boolean, onToggle: () -> Unit) {
    val shape = Shapes.large
    var removing by remember(row.id) { mutableStateOf(false) }
    // Down from an open card goes to its first control, never straight to Remove because it happens to be nearer.
    val firstAction = remember { FocusRequester() }
    val card = remember { FocusRequester() }
    // Down from the switches is the card's first action, Open, never whatever button happens to be nearer.
    val open = remember { FocusRequester() }
    val asks = rememberPanelReturn()
    if (removing) {
        AsksFirst(
            app, "Remove ${row.name}?",
            "Its movies and shows leave your library" + (if (row.kind == ConnectionKind.SERVER) ", and Reflux signs this device out of the server" else "") +
                ". What you have watched is remembered, and your media is not touched. To keep it but out of your library, switch off In your library instead.",
            "Remove", { removing = false; app.removeSource(row.id) }, { removing = false; asks.back() },
        )
    }
    // Beside a navigation down the side (tablet, desktop) the two everyday actions sit on the card itself, at its right;
    // phones and televisions keep every action one step in (DECISIONS.md, 2026-11-16, "Sources: two actions inline").
    val inline = sourceActionsInline(LocalLayout.current.navigation)
    val refreshLabel = if (row.connected && !row.signInRequired) "Refresh" else "Try again"
    // Down from either goes into the open card's first control, as from the card itself.
    val intoCard = Modifier.focusProperties { if (expanded) down = firstAction }
    // Far enough apart that the ring of either, lifted, stays clear of the other (H2 to H4): from the card's own
    // header too, which a ring's reach crossed by a point at 4 dp.
    val inlineActions: @Composable () -> Unit = {
        Row(Modifier.padding(start = FocusRingReach, end = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            InlineSwitch("In your library", "In your library, ${row.name}", row.included, intoCard) { app.setSourceIncluded(row.id, !row.included, row.name) }
            Button(refreshLabel, { app.checkSource(row.id) }, intoCard, icon = Icon.REFRESH, style = ButtonStyle.QUIET, enabled = !scanning, name = "$refreshLabel ${row.name}")
        }
    }
    Column(Modifier.fillMaxWidth().glass(MaterialRole.ELEVATED, shape)) {
        // The two actions at the card's right need room of their own, which grows with the text size: where the card is narrower
        // than that (a small tablet, a large text size) they sit beneath the name and not on top of it, which they took the room of.
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
        // The pointer anywhere on the head of the card lights all of it, the switch and Refresh included; each of them still lights by itself,
        // and only what is pressed does anything.
        val over = remember { MutableInteractionSource() }
        val pointed by over.collectIsHoveredAsState()
        val lit = pointed && LocalLayout.current.hoverShows
        val beside = inline && maxWidth >= INLINE_ACTIONS_BESIDE * LocalDensity.current.fontScale.coerceAtLeast(1f)
        Column(Modifier.fillMaxWidth().hoverable(over).background(States.layer(if (lit) 0.06f else 0f), if (expanded) RectangleShape else shape)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Pressable(
                onToggle,
                Modifier.weight(1f).focusRequester(card).focusProperties { if (expanded) down = firstAction }.semantics { stateDescription = if (expanded) "Open" else "Closed" },
                shape,
                lift = 0f,
                // The card clips to its shape, and the row is its edge: a ring outside it would be cut away (H2 to H4, B-144).
                inset = FocusRingReach,
            ) { _, pointed ->
                Row(
                    Modifier.fillMaxWidth().background(States.layer(if (pointed && !lit) 0.06f else 0f)).padding(start = 16.dp, end = if (inline) 10.dp else 16.dp, top = 14.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val away = !row.connected || row.signInRequired
                    Box(Modifier.size(40.dp).background(States.layer(0.07f), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(iconOf(row.kind, row.type), size = 20.dp, tint = if (away) RefluxColors.unavailable else RefluxColors.contentPrimary)
                        // Being read or asked: an arc round its mark, for as long as that lasts and drawn only then.
                        if (scanning) WorkingArc(Modifier.matchParentSize())
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(row.name, style = LocalTypography.current.bodyStrong, maxLines = 1)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            val status = if (scanning) (if (row.connected) "Updating…" else "Connecting…") else row.statusLabel
                            if (away && !scanning) Box(Modifier.size(6.dp).background(RefluxColors.unavailable, CircleShape))
                            Text(
                                listOfNotNull(row.kindLabel, status, row.inclusionLabel).joinToString("  ·  "),
                                style = LocalTypography.current.caption,
                                color = if (away && !scanning) RefluxColors.contentSecondary else RefluxColors.contentTertiary,
                                maxLines = 2,
                            )
                        }
                    }
                    if (inline) {
                        // Where the card's own controls sit beside it, its opening is said by a chevron with a surface of
                        // its own, so that it reads as something to press and not as decoration.
                        Box(Modifier.size(28.dp).background(States.layer(if (pointed) 0.14f else 0.07f), CircleShape), contentAlignment = Alignment.Center) {
                            DisclosureChevron(expanded, tint = RefluxColors.contentSecondary)
                        }
                    } else {
                        DisclosureChevron(expanded, tint = RefluxColors.contentTertiary)
                    }
                }
            }
            if (beside) inlineActions()
        }
        if (inline && !beside) Box(Modifier.padding(start = 16.dp, bottom = 8.dp)) { inlineActions() }
        }
        }
        Disclosure(expanded, card) {
            Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Beneath the name, where there is the width; a phone needs all of it for what is said.
                val indent = if (LocalLayout.current.navigation == NavigationStyle.BOTTOM_BAR) 4.dp else 54.dp
                val facts = listOfNotNull(row.address.takeIf { row.addresses.isEmpty() }, row.account?.let { "Signed in as $it" }, row.updated)
                if (facts.isNotEmpty()) {
                    Text(facts.joinToString("  ·  "), Modifier.padding(start = indent), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 4)
                }
                if (row.addresses.isNotEmpty()) Addresses(app, row, indent)
                val note = when {
                    row.signInRequired -> "${row.name} no longer accepts Reflux's sign-in. Everything from it stays in your library; sign in again to play from it and keep it up to date."
                    row.notMade -> "Reflux couldn't open ${row.name}'s saved settings. Everything from it stays in your library. Try again, or remove it and add it again."
                    !row.connected && row.kind == null -> "Its drive or folder isn't there right now. Everything from it stays in your library, and it comes back by itself when the folder does."
                    !row.connected -> "Reflux can't reach it right now. Everything from it stays in your library, and Reflux reconnects by itself when it's back."
                    else -> null
                }
                note?.let { Text(it, Modifier.padding(start = indent), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary) }
                // In the library or not: the source stays connected and can always be opened here. Where the switch
                // is on the card itself, it is not repeated inside.
                if (!inline) {
                    SwitchRow(
                        "In your library",
                        if (row.included) "Its movies and shows are in Home, Movies, Shows, and Search." else "Its movies and shows are only here, under Sources.",
                        row.included,
                        Modifier.focusRequester(firstAction).then(if (row.libraries.isEmpty()) Modifier.focusProperties { down = open } else Modifier),
                    ) { app.setSourceIncluded(row.id, !row.included, row.name) }
                }
                if (row.libraries.isNotEmpty()) {
                    Text(
                        if (row.included) "Libraries" else "Libraries: they count again when ${row.name} is in your library",
                        Modifier.padding(start = 4.dp, top = 4.dp).heading(),
                        style = LocalTypography.current.captionStrong,
                        color = RefluxColors.contentSecondary,
                    )
                    row.libraries.forEach { library ->
                        val first = inline && library == row.libraries.first()
                        LibraryRow(app, row, library, if (library == row.libraries.last()) open else null, if (first) Modifier.focusRequester(firstAction) else Modifier)
                    }
                } else if (row.sectioned && row.connected) {
                    Text("No libraries with movies or shows yet.", Modifier.padding(start = 4.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
                }
                SourceActions(app, row, inline, scanning, refreshLabel, open, firstAction, asks) { removing = true }
            }
        }
    }
}

/**
 * What can be done about a source, in one order everywhere: first what it is for (Open, or signing in where that is what it needs), then
 * the rest, all alike and quiet, and last, apart by its color, what takes it away.
 */
@Composable
private fun SourceActions(
    app: AppState, row: SourceRow, inline: Boolean, scanning: Boolean, refreshLabel: String,
    /** Where down from the switches above leads: Open. */
    open: FocusRequester,
    firstAction: FocusRequester,
    /** Remove has focus again when it was not removed after all (B-289). */
    asks: PanelReturn,
    onRemove: () -> Unit,
) {
    val signIn: (@Composable (ButtonStyle) -> Unit)? = row.kind?.let { kind ->
        { style -> Button(if (kind == ConnectionKind.SERVER) "Sign in again" else "Change", { app.navigator.open(Destination.Connect(kind, row.id)) }, style = style) }
    }
    // Words that grew with a television's buttons would send the last of them to a line of its own, out of a remote's straight way.
    CompositionLocalProvider(LocalButtonTextGrows provides false) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            val back = rememberFocusReturn("sources/open/${row.id.value}")
            // With the switch on the card and no libraries, Open is the first control inside.
            val firstInside = if (inline && row.libraries.isEmpty()) Modifier.focusRequester(firstAction) else Modifier
            val needed = row.signInRequired && signIn != null
            if (needed) signIn(ButtonStyle.GLASS)
            Button("Open", { back.leaving(); app.navigator.open(Destination.SourceLibrary(row.id)) }, back.modifier.focusRequester(open).then(firstInside), style = if (needed) ButtonStyle.QUIET else ButtonStyle.GLASS)
            PinButton(app, LibraryScope.OfSource(row.id), row.name)
            if (!inline) Button(refreshLabel, { app.checkSource(row.id) }, icon = Icon.REFRESH, style = ButtonStyle.QUIET, enabled = !scanning)
            if (!needed) signIn?.invoke(ButtonStyle.QUIET)
            Button("Remove", onRemove, Modifier.returnsFocus(asks), style = ButtonStyle.DESTRUCTIVE)
        }    }
}

/**
 * Where a server is reached (B-003), a line for each address with the one in use said, and the way to add another. Any but the last can be
 * taken out, which is asked about first: putting it back needs the server to answer at another.
 */
@Composable
private fun Addresses(app: AppState, row: SourceRow, indent: androidx.compose.ui.unit.Dp) {
    var removing by remember(row.id) { mutableStateOf<SourceAddress?>(null) }
    // Kept, its own button has focus again; gone, the way to add one, which is nearest to where it was.
    val kept = rememberPanelReturn()
    val gone = rememberPanelReturn()
    var last by remember(row.id) { mutableStateOf<SourceAddress?>(null) }
    removing?.let { going ->
        AsksFirst(
            app, "Stop using this address?", "${going.address}\n\nReflux reaches ${row.name} at its other address" + (if (row.addresses.size > 2) "es" else "") + " only. You stay signed in.",
            "Remove", { removing = null; gone.back(); app.removeSourceAddress(row.id, going.address) }, { removing = null; kept.back() },
        )
    }
    Column(Modifier.padding(start = indent).testTag(SOURCE_ADDRESSES)) {
        Text(if (row.addresses.size == 1) "Address" else "Addresses", Modifier.padding(bottom = 2.dp).heading(), style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary)
        row.addresses.forEach { address ->
            Row(Modifier.fillMaxWidth().heightIn(min = 34.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                val where = if (LocalNetworkAccess.atHome(address.address)) Icon.HOME else Icon.CLOUD
                Icon(where, size = 15.dp, tint = RefluxColors.contentTertiary)
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    // An address keeps its end (the port, the last folder), which is what tells two of them apart.
                    Text(
                        address.address, Modifier.weight(1f, fill = false), style = LocalTypography.current.caption,
                        color = if (address.inUse) RefluxColors.contentPrimary else RefluxColors.contentSecondary, maxLines = 1, shortenInMiddle = true,
                    )
                    if (address.inUse && row.addresses.size > 1) {
                        Text(
                            "In use", Modifier.background(States.layer(0.09f), CircleShape).padding(horizontal = 8.dp, vertical = 2.dp),
                            style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary, maxLines = 1,
                        )
                    }
                }
                if (row.addresses.size > 1) IconButton(Icon.CLOSE, "Remove the address ${address.address}", { last = address; removing = address }, if (address == last) Modifier.returnsFocus(kept) else Modifier, size = 30.dp, iconSize = 14.dp, tint = RefluxColors.contentTertiary)
            }
        }
        row.kind?.takeIf { app.platform.connections?.severalAddresses(row.id) == true }?.let { kind ->
            val back = rememberFocusReturn("sources/address/${row.id.value}")
            Button(
                "Add another address", { back.leaving(); app.navigator.open(Destination.Connect(kind, row.id, adding = true)) },
                Modifier.padding(top = 2.dp).offset(x = (-14).dp).then(back.modifier).returnsFocus(gone), icon = Icon.PLUS, style = ButtonStyle.QUIET, name = "Add another address for ${row.name}",
            )
        }
    }
}

/** Tags where a source's addresses are, for tests. */
internal const val SOURCE_ADDRESSES = "source-addresses"

/**
 * One library of a source: its own switch, kept as chosen; dimmed while its source is out of the library, where it
 * would not count; and the way into what it holds.
 */
@Composable
private fun LibraryRow(app: AppState, row: SourceRow, library: SourceLibrary, downTo: FocusRequester?, switchModifier: Modifier = Modifier) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        val kind = when (library.kind) {
            SectionKind.MOVIES -> "Movies"
            SectionKind.SHOWS -> "Shows"
            SectionKind.MIXED -> "Movies and shows"
        }
        SwitchRow(
            library.name,
            listOfNotNull(kind, Formatting.contents(library.contents.movies, library.contents.shows)).joinToString("  ·  "),
            library.included,
            switchModifier.weight(1f).then(if (downTo != null) Modifier.focusProperties { down = downTo } else Modifier),
            dimmed = !row.included,
        ) { app.setLibraryIncluded(row.id, library.id, !library.included, library.name) }
        val back = rememberFocusReturn("sources/library/${row.id.value}/${library.id}")
        val place = LibraryScope.OfSource(row.id, library.id)
        val on = app.pinned(place)
        IconButton(
            if (on) Icon.PIN_FILLED else Icon.PIN, if (on) "Unpin ${library.name}" else if (LocalLayout.current.formFactor == FormFactor.PHONE) "Pin ${library.name}" else "Pin ${library.name} to the sidebar",
            { app.setPinned(place, !on) }, tint = RefluxColors.contentSecondary, selected = on,
        )
        IconButton(Icon.CHEVRON_RIGHT, "Open ${library.name}", { back.leaving(); app.navigator.open(Destination.SourceLibrary(row.id, library.id)) }, back.modifier, tint = RefluxColors.contentSecondary)
    }
}

/** How wide a source's card is for its two actions to sit beside its name, at the default text size. */
private val INLINE_ACTIONS_BESIDE = 560.dp

/**
 * Whether a source card carries its two everyday actions (In your library, Refresh) on itself: beside a navigation down
 * the side, where a tablet or a desktop has the width. A phone, on its side or upright, and a television keep them one
 * step in, as before: a remote moves through one card at a time, and a phone has no room beside the name.
 */
internal fun sourceActionsInline(navigation: NavigationStyle): Boolean =
    navigation == NavigationStyle.RAIL || navigation == NavigationStyle.SIDEBAR

/**
 * A switch small enough to sit on a card beside other things: its short label and its mark. [name] is what a screen
 * reader says for it, which names what it switches, since several cards carry the same label.
 */
@Composable
private fun InlineSwitch(label: String, name: String, on: Boolean, modifier: Modifier = Modifier, onToggle: () -> Unit) {
    Pressable(onToggle, modifier.semantics { contentDescription = name; toggleableState = ToggleableState(on) }, CircleShape, lift = 0f, role = Role.Switch) { _, pointed ->
        Row(
            Modifier.background(States.layer(if (pointed) 0.07f else 0f)).heightIn(min = maxOf(40f, LocalLayout.current.minTargetDp).dp).padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, Modifier.clearAndSetSemantics { }, style = LocalTypography.current.captionStrong, color = if (on) RefluxColors.contentPrimary else RefluxColors.contentSecondary, maxLines = 1)
            SwitchMark(on, thumb = 16.dp)
        }
    }
}

/**
 * A switch with its name and what it means: a whole row to press, with the role and state of a switch for assistive
 * technology. On is a filled white mark; off, an empty ring. No color is needed to tell them apart.
 */
@Composable
internal fun SwitchRow(title: String, body: String?, on: Boolean, modifier: Modifier = Modifier, dimmed: Boolean = false, onToggle: () -> Unit) {
    val shape = Shapes.medium
    Pressable(onToggle, modifier.fillMaxWidth().semantics { toggleableState = ToggleableState(on) }, shape, lift = 0f, role = Role.Switch) { _, pointed ->
        Row(
            Modifier.fillMaxWidth().background(States.layer(if (pointed) 0.07f else if (LocalInCard.current) 0f else 0.03f)).padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = LocalTypography.current.bodyStrong, color = if (on && !dimmed) RefluxColors.contentPrimary else RefluxColors.contentSecondary)
                // Whole at every text size: a setting cut short cannot be read (RC 1 Part 2, G, B-145: the largest text on a phone).
                body?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary) }
            }
            SwitchMark(on, dimmed = dimmed)
        }
    }
}

/**
 * What kind of media to add. A folder is first and needs nothing more; a server or a share leads to a
 * short form. Only what this platform can connect to is offered, each server by its own name.
 */
@Composable
internal fun AddSourceScreen(app: AppState) {
    val connections = app.platform.connections
    val kinds = connections?.kinds.orEmpty()
    Page {
        item(key = "heading") { Heading("Add media", "Reflux finds the movies and shows in it, and builds your library. Nothing is moved or changed.") }
        item(key = "folder") {
            Option(Icon.FOLDER, "A folder on this device", "Movies and shows stored here, or on a drive connected to it.", Modifier.initialFocus()) { app.addFolder() }
        }
        if (ConnectionKind.SERVER in kinds) {
            val products = connections?.products(ConnectionKind.SERVER).orEmpty()
            if (products.isEmpty()) {
                item(key = "server") {
                    Option(Icon.SERVER, "Media server", "Sign in to your media server. What you watch stays in step with it.") {
                        app.navigator.open(Destination.Connect(ConnectionKind.SERVER))
                    }
                }
            }
            products.forEach { connector ->
                item(key = "server/${connector.type}") {
                    Option(Icon.SERVER, connector.product ?: "Media server", "Sign in to your ${connector.product} server. What you watch stays in step with it.") {
                        app.navigator.open(Destination.Connect(ConnectionKind.SERVER, type = connector.type))
                    }
                }
            }
        }
        if (ConnectionKind.SHARE in kinds) {
            item(key = "share") {
                Option(Icon.NETWORK, "Network share", "A folder shared by a computer, a NAS, or web storage.") {
                    app.navigator.open(Destination.Connect(ConnectionKind.SHARE))
                }
            }
        }
    }
}

@Composable
internal fun Option(icon: Icon, title: String, body: String, modifier: Modifier = Modifier, plate: Boolean = !LocalInCard.current, onClick: () -> Unit) {
    val shape = if (LocalInCard.current) Shapes.medium else Shapes.large
    Pressable(onClick, modifier.fillMaxWidth(), shape, lift = if (LocalInCard.current) 0f else 0.15f) { _, pointed ->
        Row(
            Modifier.fillMaxWidth().then(if (plate) Modifier.glass(MaterialRole.ELEVATED, shape) else Modifier).background(States.layer(if (pointed) 0.07f else 0f))
                .padding(horizontal = if (plate) 18.dp else 10.dp, vertical = if (plate) 18.dp else 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(44.dp).background(States.layer(0.07f), CircleShape), contentAlignment = Alignment.Center) {
                IconSwap(icon, size = 22.dp)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = LocalTypography.current.bodyStrong)
                Text(body, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
            }
            Icon(Icon.CHEVRON_RIGHT, size = 16.dp, tint = RefluxColors.contentTertiary)
        }
    }
}

/**
 * Connecting a server or a share: its address, and a name and password where it needs them. The keyboard's
 * own key goes from one field to the next and connects from the last; nothing is asked that Reflux can
 * work out from the address.
 */
@Composable
internal fun ConnectScreen(app: AppState, destination: Destination.Connect) {
    val connections = app.platform.connections ?: return
    val record by app.libraryState(destination.editing) { destination.editing?.let { source(it) } }
    if (destination.editing != null && record == null) return
    val setup = remember(destination) { SourceSetup(app, connections, destination.kind, record, destination.type ?: record?.type, destination.adding) }
    val plex = setup.product == "Plex"
    val server = setup.kind == ConnectionKind.SERVER
    val focus = LocalFocusManager.current
    val address = remember { FocusRequester() }
    val password = remember { FocusRequester() }
    val submit = remember { FocusRequester() }
    val television = LocalLayout.current.formFactor == FormFactor.TV
    // A keyboard or a touch screen can type at once; a remote arrives on the first field and opens the
    // television's keyboard when the user chooses to.
    LaunchedEffect(Unit) {
        if (!television) runCatching { if (setup.editing != null && server && !setup.adding) password.requestFocus() else address.requestFocus() }
    }
    val title = when {
        setup.adding -> "Add an address for ${setup.editing?.displayName}"
        setup.editing != null && server -> "Sign in to ${setup.editing.displayName} again"
        setup.editing != null -> "Change ${setup.editing.displayName}"
        server -> "Connect to ${setup.product ?: "your server"}"
        else -> "Add a network share"
    }
    val body = if (setup.adding) {
        "Another way to the same server, such as its address when you're away. Reflux checks that it is the same server before using it, and you stay signed in."
    } else if (plex) {
        "Sign in with your Plex account, or put a Plex token in the password field. Leave both empty if your server lets this network in without signing in. Reflux keeps only Plex's permission to read; your password isn't stored."
    } else if (server) {
        "Reflux signs in once and keeps only the server's permission to read. Your password isn't stored."
    } else {
        "Reflux only reads from the share. Leave the name and password empty if it doesn't ask for them."
    }
    // A server already entered on this device, by this profile or another, is offered rather than typed again.
    val known by app.libraryState(setup.type) { endpoints().filter { setup.type == null || it.type == setup.type } }
    val otherAccount by app.libraryState(setup.address, setup.username) { otherAccountOfThisProfile(connections, setup.type, setup.address, setup.username) }
    Page {
        item(key = "heading") { Heading(title, body) }
        val offered = known.orEmpty().takeIf { server && setup.editing == null }.orEmpty()
        if (offered.isNotEmpty()) {
            item(key = "known") {
                FlowRow(Modifier.padding(bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    offered.forEach { endpoint ->
                        Button(endpoint.displayName, { setup.address = endpoint.address }, style = ButtonStyle.QUIET, icon = Icon.SERVER, name = "Use ${endpoint.displayName}, ${endpoint.address}")
                    }
                }
            }
        }
        item(key = "form") {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                TextInput(
                    setup.address, { setup.address = it }, if (server) "Server address" else "Share address",
                    Modifier.focusRequester(address).initialFocus(),
                    kind = InputKind.ADDRESS, placeholder = setup.examples.firstOrNull(),
                    required = true, problem = setup.problem.takeIf { setup.problemField == SourceSetup.Field.ADDRESS }, refusals = setup.refusals, check = { Problems.ENTER_ADDRESS.takeIf { _ -> it.isBlank() } }, enabled = !setup.connecting,
                    last = !setup.signsIn,
                    onDone = { if (setup.signsIn) focus.moveFocus(FocusDirection.Down) else setup.connect() },
                )
                setup.leadsTo?.let { to -> Button("Use $to", { setup.address = to; setup.connect() }, style = ButtonStyle.QUIET, icon = Icon.CHEVRON_RIGHT) }
                if (!server && setup.examples.size > 1) {
                    Text("For example ${setup.examples.joinToString(" or ")}", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
                }
                setup.whySignIn?.let { why -> Text(why, Modifier.announces(why), color = RefluxColors.contentPrimary) }
                if (setup.signsIn) {
                    TextInput(
                        setup.username, { setup.username = it }, if (plex) "Plex account email or user name" else if (setup.anonymous) "User name (if it asks)" else "User name",
                        kind = InputKind.NAME, required = !setup.anonymous, problem = setup.problem.takeIf { setup.problemField == SourceSetup.Field.USERNAME }, refusals = setup.refusals,
                        check = { Problems.ENTER_USERNAME.takeIf { _ -> it.isBlank() && !setup.anonymous } }, enabled = !setup.connecting,
                        onDone = { focus.moveFocus(FocusDirection.Down) },
                    )
                    otherAccount?.let { who ->
                        Text(
                            "This profile is signed in to this server as $who. Signing in as someone else replaces that here. Someone else watching? Add a profile for them instead.",
                            style = LocalTypography.current.caption,
                            color = RefluxColors.contentSecondary,
                        )
                    }
                    TextInput(
                        setup.password, { setup.password = it }, if (plex) "Password or Plex token" else if (setup.anonymous) "Password (if it asks)" else "Password",
                        Modifier.focusRequester(password),
                        // Down from the last field is the way to connect, not whatever button is nearest.
                        fieldModifier = Modifier.focusProperties { down = submit },
                        kind = InputKind.SECRET, last = true, problem = setup.problem.takeIf { setup.problemField == SourceSetup.Field.PASSWORD }, refusals = setup.refusals, enabled = !setup.connecting,
                        onDone = { setup.connect() },
                    )
                }
            }
        }
        if (!connections.keepsSignIns) {
            item(key = "session-only") {
                // A-09: said before anything is typed, so that nobody is surprised to sign in again after a restart.
                Text(
                    SESSION_ONLY_NOTE,
                    Modifier.semantics { testTag = "session-only" },
                    style = LocalTypography.current.caption,
                    color = RefluxColors.contentSecondary,
                )
            }
        }
        item(key = "problem") {
            // What went wrong is said when it happens, not only where someone is looking.
            // What a field can put right is said at the field (UX-07); here is what none of them can.
            val problem = setup.problem.takeIf { setup.problemField == null }
            Box(Modifier.fillMaxWidth().announces(problem)) {
                AnimatedVisibility(problem != null, enter = fadeIn(Motion.controlsShow.tween()), exit = fadeOut(Motion.controlsHide.tween())) {
                    Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        Box(Modifier.padding(top = 6.dp).size(6.dp).background(RefluxColors.error, CircleShape))
                        Text(problem.orEmpty(), color = RefluxColors.contentPrimary)
                    }
                }
            }
        }
        val permission = app.platform.homeNetwork
        if (permission != null && permission.state.closed && (setup.homeNetworkClosed || permission.state == LocalNetworkAccess.State.ASKABLE)) {
            item(key = "home-network") {
                // Why the system is about to ask, before it does; and where it will not ask again, the way to its setting (SRC-10).
                val asks = permission.state == LocalNetworkAccess.State.ASKABLE
                val words = if (asks) LocalNetworkAccess.EXPLANATION else LocalNetworkAccess.REFUSAL
                Column(Modifier.fillMaxWidth().padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Said on its own: around the button too, a screen reader would not find the button.
                    if (asks && !setup.homeNetworkClosed) Text(words, style = LocalTypography.current.caption, color = RefluxColors.contentSecondary)
                    else if (asks) Text(words, Modifier.announces(words), color = RefluxColors.contentPrimary)
                    else {
                        Text(words, Modifier.announces(words), color = RefluxColors.contentPrimary)
                        Button("Open Android's settings", { permission.openSettings() }, style = ButtonStyle.QUIET, icon = Icon.SETTINGS)
                    }
                }
            }
        }
        item(key = "actions") {
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(if (setup.adding && !setup.signsIn) (if (setup.connecting) "Checking…" else "Add") else if (setup.connecting) "Connecting…" else if (setup.adding) "Sign in and add" else if (setup.editing != null && server) "Sign in" else "Connect", { setup.connect() }, Modifier.focusRequester(submit), style = ButtonStyle.PRIMARY, busy = setup.connecting)
                Button("Cancel", { app.navigator.back() }, style = ButtonStyle.QUIET)
            }
        }
    }
}

/**
 * Where this device has no secure place for sign-ins (A-09: a Linux desktop without a Secret Service). Plain words: what
 * happens, why, and how to change it.
 */
internal const val SESSION_ONLY_NOTE =
    "Reflux can't reach a secure place to keep sign-ins on this computer, so it keeps this one only until it closes, and " +
        "doesn't save your password or the server's permission. To stay signed in, install secret-tool (on Ubuntu and Debian, " +
        "the libsecret-tools package) and have a keyring such as GNOME Keyring or KWallet running and unlocked, then restart Reflux."
