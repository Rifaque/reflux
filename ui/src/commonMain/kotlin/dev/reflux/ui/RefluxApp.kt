@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)

package dev.reflux.ui

import dev.reflux.ui.components.focusRoom
import dev.reflux.ui.components.FocusRoom
import dev.reflux.ui.components.DownloadSignMark
import dev.reflux.ui.components.LocalDownloadSign
import dev.reflux.ui.components.downloadSign
import dev.reflux.ui.components.followPointer
import androidx.compose.animation.core.tween
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.geometry.Offset
import dev.reflux.design.ColorRoles
import dev.reflux.design.MaterialEnvironment
import dev.reflux.design.MaterialTiers
import dev.reflux.design.Radius
import dev.reflux.design.StateLayers
import dev.reflux.ui.theme.AppearancePolicy
import dev.reflux.ui.theme.LocalBackdropBlur
import dev.reflux.ui.theme.LocalMaterialBackdrop
import dev.reflux.ui.theme.LocalMaterialTier
import dev.reflux.ui.theme.LocalMotion
import dev.reflux.ui.theme.MaterialBackdrop
import dev.reflux.ui.theme.Shapes
import dev.reflux.ui.theme.States
import androidx.compose.animation.AnimatedContent
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputMapping
import dev.reflux.core.input.InputSignal
import dev.reflux.core.input.SemanticAction
import dev.reflux.design.AdaptiveLayout
import dev.reflux.design.FormFactor
import dev.reflux.design.MaterialRole
import dev.reflux.design.Motion
import dev.reflux.core.model.ProfileId
import dev.reflux.library.PipelineActivity
import dev.reflux.core.input.InputModality
import kotlinx.coroutines.delay
import dev.reflux.ui.components.ButtonPrompts
import dev.reflux.ui.components.FocusRingReach
import dev.reflux.ui.components.FocusEntry
import dev.reflux.ui.components.FocusScrollInsets
import dev.reflux.ui.components.FocusedControl
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.LimitedTextSize
import dev.reflux.ui.components.LocalAccessibility
import dev.reflux.ui.components.NAVIGATION_TEXT_LIMIT
import dev.reflux.ui.components.Traversal
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.inert
import dev.reflux.ui.components.pane
import dev.reflux.ui.components.traversal
import dev.reflux.ui.components.LocalArtworkLoader
import dev.reflux.ui.components.LocalFocusEntry
import dev.reflux.ui.components.LocalMovingSigns
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.asWideAs
import dev.reflux.ui.components.startsAt
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.LocalFocusScreen
import dev.reflux.ui.components.LocalFocusedControl
import dev.reflux.ui.components.WorkingArc
import dev.reflux.ui.components.absorbsPointer
import dev.reflux.ui.screens.SettingsScreen
import dev.reflux.ui.screens.ProfilesScreen
import dev.reflux.ui.screens.ProfileGateOverlay
import dev.reflux.ui.screens.ProfileMark
import dev.reflux.ui.screens.DetailsScreen
import dev.reflux.ui.screens.FolderPickerPanel
import dev.reflux.ui.screens.HomeScreen
import dev.reflux.ui.screens.IdentifyScreen
import dev.reflux.ui.screens.DownloadsScreen
import dev.reflux.ui.state.offlineState
import dev.reflux.library.visibleDownloads
import dev.reflux.ui.screens.OfflinePanel
import dev.reflux.ui.screens.SearchScreen
import dev.reflux.ui.screens.AddSourceScreen
import dev.reflux.ui.screens.NoticeScreen
import dev.reflux.ui.screens.NoticesScreen
import dev.reflux.ui.screens.CreditsScreen
import dev.reflux.ui.screens.ConnectScreen
import dev.reflux.ui.screens.SourcesScreen
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.Navigator
import dev.reflux.library.LibraryScope
import dev.reflux.ui.screens.LibraryScreen
import dev.reflux.ui.screens.ListingScreen
import dev.reflux.ui.screens.ViewPanelForm
import dev.reflux.ui.screens.ViewPanelOverlay
import dev.reflux.ui.state.PrimaryDestinations
import dev.reflux.ui.state.idleLockActivity
import dev.reflux.ui.state.pinIcon
import dev.reflux.ui.state.presented
import dev.reflux.ui.state.destination
import dev.reflux.ui.state.shownName
import dev.reflux.ui.state.spokenName
import dev.reflux.ui.theme.GlassScene
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.MotionPolicy
import dev.reflux.ui.theme.unlessStill
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.Typography
import dev.reflux.ui.theme.glass
import dev.reflux.ui.theme.tween
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.draw.clipToBounds
import dev.reflux.ui.components.FocusedBounds
import dev.reflux.ui.components.RefluxLockup
import dev.reflux.ui.components.RefluxMark
import dev.reflux.ui.components.SelectionTrack
import dev.reflux.ui.components.focusedBounds
import dev.reflux.ui.components.lockupMarkWidth
import dev.reflux.ui.components.selectionMark
import dev.reflux.ui.components.selectionPlace
import dev.reflux.library.Profile
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import dev.reflux.design.NavigationStyle
import dev.reflux.design.MiniPlayerDock
import dev.reflux.ui.player.MiniPlayerDock
import dev.reflux.ui.state.PlaybackSession
import dev.reflux.ui.components.Pressable
import dev.reflux.ui.screens.SourceLibraryScreen
import dev.reflux.ui.screens.shadeInOnePass
import androidx.compose.runtime.derivedStateOf
import dev.reflux.ui.components.returnsFocus

/**
 * How long a new screen, or one a panel has just left, is waited for to have something to focus: half a second, and at least
 * [FOCUS_PATIENCE_FRAMES], which a slow device takes longer over. In frames alone it was half that on a display of 120 (L9).
 */
private const val FOCUS_PATIENCE_NANOS = 500_000_000L
private const val FOCUS_PATIENCE_FRAMES = 30

/** Asks [there] at each frame until it is, for as long as [FOCUS_PATIENCE_NANOS] says. */
internal suspend fun withinFocusPatience(there: () -> Boolean) {
    val began = withFrameNanos { it }
    var frames = 1
    var now = began
    while (true) {
        if (there() || (frames >= FOCUS_PATIENCE_FRAMES && now - began >= FOCUS_PATIENCE_NANOS)) return
        now = withFrameNanos { it }
        frames++
    }
}

/**
 * How long a move that has nothing to land on yet waits for the page to offer its start (B-008, B-072): for as long as a large
 * library takes to be read. In time, not in frames, of which a fast display draws two or four as many (B2-018). Only the
 * viewer's next move, or another page, ends it sooner.
 */
private const val PAGE_START_PATIENCE_NANOS = 10_000_000_000L

/** A page that is there and offers no start (scrolled away from it) is entered where it is, once the page before it has gone. */
private const val PAGE_AS_IT_IS_NANOS = 350_000_000L

/** The height of the floating navigation bar. */
internal val NavigationBarHeight = 56.dp

/** Where the row across the top of a phone's page (Back, the profile button: 44 dp, 12 dp down) ends. */
internal val CompactRowBottom = 12.dp + 44.dp

/**
 * How much of a screen the navigation occupies. Screens start their content below [top] and let it scroll out
 * from under [bottom]; the whole page area starts [start] from the left, where a rail or a sidebar runs down the
 * side (docs/product/NAVIGATION.md, section 3).
 *
 * On a phone held upright the navigation is at the bottom, within reach of a thumb, and the top only carries what a
 * page needs there; everywhere else it runs down the left side, and the top of the page carries the way back.
 */
internal data class ChromeInsets(
    val top: Dp,
    val bottom: Dp,
    val start: Dp = 0.dp,
    /** A phone's page starts level with the profile's button in the corner, and not beneath the row that has the way back. */
    val besideCorner: Boolean = false,
    /**
     * How far a page that opens on artwork indents its own content: where its artwork runs under the navigation, the page is the
     * whole window and its content starts after [start]. Zero on every other page, which is placed beside the navigation instead.
     * Since D-67 (UX-30) only a phone on its side, whose rail is as it was, runs artwork under it: beside a sidebar, a rail or a
     * television's rail the page begins where the column ends.
     */
    val contentStart: Dp = 0.dp,
)

/**
 * The system's bars and cutouts around the window, which Reflux draws beneath (edge to edge) and keeps its
 * controls clear of. A shell without such bars (a desktop window, a television) passes [None].
 */
data class SystemBars(val top: Dp = 0.dp, val bottom: Dp = 0.dp, val start: Dp = 0.dp, val end: Dp = 0.dp) {
    companion object {
        val None = SystemBars()
    }
}

internal val LocalSystemBars = staticCompositionLocalOf { SystemBars.None }

/**
 * Whether the page on screen has moved from its top, as its main list reports it. Where pages move a row
 * at a time (a television), what has gone up under the navigation is faded out rather than left half showing.
 */
internal class PageScroll {
    var scrolled by mutableStateOf(false)

    /** The page that said so last; one that is on its way out does not speak for the one that replaced it. */
    internal var page: Any? = null
}

internal val LocalPageScroll = staticCompositionLocalOf<PageScroll?> { null }

/** Reports whether [scrolled] to the page's chrome while the caller is on screen. */
@Composable
internal fun ReportPageScroll(scrolled: Boolean) {
    val page = LocalPageScroll.current ?: return
    val self = remember { Any() }
    DisposableEffect(page, scrolled) {
        page.page = self
        page.scrolled = scrolled
        onDispose { if (page.page === self) page.scrolled = false }
    }
}

/**
 * How far the sidebar's edge still is from where it is going, in dp, while it shrinks or widens (UX-01). The page beside it has the
 * room there is at each frame (B-360): laid out once and carried along, it left the window's edge bare on its way in and ran past it
 * on its way out.
 */
internal val LocalNavigationTravel = staticCompositionLocalOf<() -> Float> { { 0f } }

/** Where the page begins at this frame, in pixels from the window's edge: the navigation column's right edge. Read while measuring. */
internal val LocalBesideSidebar = staticCompositionLocalOf<androidx.compose.ui.unit.Density.() -> Int> { { 0 } }

/** Keeps beside the navigation's edge while that moves. Drawn, not laid out. */
@Composable
internal fun Modifier.besideNavigation(): Modifier {
    val travel = LocalNavigationTravel.current
    return graphicsLayer { translationX = travel() * density }
}

internal val LocalChromeInsets = staticCompositionLocalOf { ChromeInsets(top = PageBarHeight, bottom = 32.dp) }

/** The row across the top of a page beside a rail: the way back, and a sign of the library being updated. */
internal val PageBarHeight = 64.dp

/** How far below the top bar its scrim fades out, once a page has scrolled. */
internal val TopBarScrimFade = 24.dp

private fun chromeInsets(navigation: NavigationStyle, onSection: Boolean, prompts: Boolean, bars: SystemBars, artworkPage: Boolean, dock: MiniPlayerDock? = null, navigationWidth: Float = navigation.widthDp, topPrompts: Boolean = false, typing: Boolean = false, overscan: Float = 0f): ChromeInsets {
    val insets = when (navigation) {
        // A page reached from somewhere has a way back in its top corner; with a controller in hand, its
        // button prompts sit above the sections, and the page ends clear of them too.
        NavigationStyle.BOTTOM_BAR -> ChromeInsets(besideCorner = onSection, top = if (onSection) 20.dp else 72.dp, bottom = if (typing) 12.dp else 10.dp + NavigationBarHeight + 28.dp + if (prompts) 52.dp else 0.dp)
        // A remote has its own Back: a television's pages start close to the top of its safe area (a page that opens on artwork reaches the window's top).
        // With a controller's prompts across its top, a page that starts with a control (Search's field) starts beneath them,
        // where focus already stops (B2-017): the field cannot scroll any lower than where the page starts (H2 to H4, B-144).
        NavigationStyle.TV_RAIL -> ChromeInsets(top = if (topPrompts && !artworkPage) PageBarHeight else maxOf(36.dp, overscan.dp + 6.dp), bottom = maxOf(32.dp, overscan.dp), start = navigationWidth.dp)
        // A phone on its side is low, and its sections have nothing in that bar: they start at the top (B-344).
        NavigationStyle.COMPACT_RAIL -> ChromeInsets(top = if (onSection && !prompts) 14.dp else PageBarHeight, bottom = 32.dp, start = navigationWidth.dp)
        else -> ChromeInsets(top = PageBarHeight, bottom = 32.dp, start = navigationWidth.dp)
    }
    // Edge to edge: the page is drawn under the system's bars, and its content starts clear of them.
    // A page ends clear of the mini-player too, while something plays there: its last row scrolls out from under it.
    val docked = dock?.let { (it.heightDp + MiniPlayerDock.GAP_DP).dp } ?: 0.dp
    val withBars = insets.copy(top = insets.top + bars.top, bottom = insets.bottom + bars.bottom + docked, start = insets.start + bars.start)
    return if (artworkPage && navigation == NavigationStyle.COMPACT_RAIL) withBars.copy(contentStart = withBars.start) else withBars
}

/**
 * Tries [start] at each frame until it has landed, or says (null) that the viewer is elsewhere; and from [PAGE_AS_IT_IS_NANOS]
 * on, [into] the page wherever it is, which a page that is still being read has nothing for. True when neither ever came: the
 * toolkit's own search is what is left.
 */
private suspend fun awaitStart(into: () -> Boolean, start: () -> Boolean?): Boolean {
    val began = withFrameNanos { it }
    while (true) {
        val now = withFrameNanos { it }
        if (start() != false) return false
        if (now - began > PAGE_AS_IT_IS_NANOS && into()) return false
        if (now - began > PAGE_START_PATIENCE_NANOS) return true
    }
}

/**
 * Provides the adaptive layout and design tokens to [content]. The layout follows the window and the input
 * modality; density changes are animated, which is what turns a controller press into a morph rather than
 * a mode switch (docs/product/DESIGN.md).
 */
@Composable
fun RefluxTheme(app: AppState, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    // The interface's size (O): the device's density times the viewer's choice, before anything is measured, so the layout
    // follows (a larger interface on a narrow window is laid out as the narrower window it now is), as a browser's zoom does.
    val system = LocalDensity.current
    val scaled = remember(system, app.interfaceZoom) { Density(system.density * app.interfaceZoom, system.fontScale) }
    CompositionLocalProvider(LocalDensity provides scaled) { ScaledTheme(app, modifier, content) }
}

@Composable
private fun ScaledTheme(app: AppState, modifier: Modifier, content: @Composable () -> Unit) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        // A file the system handed over (SRC-08) is answered once a profile's PIN allows: see AppState.answerOpening.
        androidx.compose.runtime.LaunchedEffect(app.opening) { if (app.opening != null) app.answerOpening() }
        // The profile's poster size (PERS-01); a profile that chose nothing gets the layout itself, exactly.
        val presentation = app.presentation
        androidx.compose.runtime.LaunchedEffect(app.activeProfile, app.revision) { app.readPresentation() }
        val accessibility = app.accessibility
        // The tablet's rail is as wide as its longest name is, at the text size the viewer has (the system's and the application's together).
        val railName = railNameWidth(app, Density(LocalDensity.current.density, LocalDensity.current.fontScale * accessibility.textScale))
        // Another kind of input has other sizes. They come when its press is over: the control pressed stays where it is (B-297).
        val sized = remember { arrayOf(app.input.modality) }
        if (!app.pressing) sized[0] = app.input.modality
        // From the pixels and the scale in force now: maxWidth goes by the scale of the last measure, so that after a change of
        // Interface size the columns and the margins stayed those of the size before until the next start (B-342).
        val (wide, high) = with(LocalDensity.current) { constraints.maxWidth.toDp().value to constraints.maxHeight.toDp().value }
        val target = AdaptiveLayout.profile(wide, high, app.platform.television, sized[0], app.navigationCollapsed, railName)
            .presented(presentation)
            // What the page does, and whether it shows focus, goes by the input there is now.
            .let { layout ->
                val now = app.input.modality
                if (sized[0] == now) layout else layout.copy(modality = now, showsFocus = now == InputModality.DIRECTIONAL || now == InputModality.KEYBOARD)
            }
        val roles = if (accessibility.highContrast) ColorRoles.RefluxHighContrast else ColorRoles.Reflux
        // Internal, never a setting: what this device can draw, and what the viewer's system asks for.
        val tier = MaterialTiers.select(
            MaterialEnvironment(
                formFactor = target.formFactor,
                blursBackdrop = LocalBackdropBlur.current,
                reduceTransparency = accessibility.reduceTransparency,
                highContrast = accessibility.highContrast,
                constrained = app.platform.constrainedGraphics,
            ),
        )
        // A change of how everything looks is simply there (UX-12), for as many frames as it takes to reach what is drawn.
        val look = Triple(accessibility.highContrast, app.uiScale, accessibility.textScale)
        val looked = remember { arrayOf(look) }
        if (looked[0] != look) {
            looked[0] = look
            MotionPolicy.settling = true
        }
        LaunchedEffect(look) {
            try { repeat(SETTLING_FRAMES) { androidx.compose.runtime.withFrameNanos { } } } finally { MotionPolicy.settling = false }
        }
        SideEffect {
            MotionPolicy.reduced = accessibility.reduceMotion
            AppearancePolicy.roles = roles
        }
        val density = LocalDensity.current
        val posterWidth by animateFloatAsState(target.posterWidthDp, Motion.inputMorph.tween())
        val focusScale by animateFloatAsState(target.focusScale, Motion.inputMorph.tween())
        val minTarget by animateFloatAsState(target.minTargetDp, Motion.inputMorph.tween())
        val layout = target.copy(posterWidthDp = posterWidth, focusScale = focusScale, minTargetDp = minTarget)
        CompositionLocalProvider(
            LocalLayout provides layout,
            dev.reflux.ui.components.LocalLibraryLook provides presentation,
            LocalAccessibility provides accessibility,
            LocalMovingSigns provides remember { dev.reflux.ui.components.MovingSigns() },
            LocalDensity provides remember(density, accessibility.textScale) { Density(density.density, density.fontScale * accessibility.textScale) },
            LocalTypography provides remember(target.textScale, target.formFactor) { Typography(target.textScale, target.formFactor) },
            LocalArtworkLoader provides app.platform.artwork,
            LocalMaterialTier provides tier,
            LocalMotion provides Motion.profile(target.formFactor),
            // Android's own overscroll stays; where the toolkit has none (the desktop), a finger's pull past an end gives and springs back (UX-13).
            androidx.compose.foundation.LocalOverscrollFactory provides (androidx.compose.foundation.LocalOverscrollFactory.current ?: dev.reflux.ui.components.DragOverscroll),
            dev.reflux.ui.components.LocalLabelWarmth provides androidx.compose.runtime.rememberCoroutineScope().let { scope -> remember { dev.reflux.ui.components.LabelWarmth(scope) } },
            content = content,
        )
    }
}

private const val SETTLING_FRAMES = 3

/** Reports pointer activity to the modality tracker without consuming it. */
internal fun Modifier.trackPointer(app: AppState): Modifier = pointerInput(app) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull() ?: continue
            app.pressing = event.changes.any { it.pressed }
            when {
                change.type == PointerType.Touch -> app.onSignal(InputSignal.Touch)
                event.type == PointerEventType.Press -> app.onSignal(InputSignal.PointerClick)
                event.type == PointerEventType.Move -> {
                    val delta = change.positionChange()
                    app.onSignal(InputSignal.PointerMove(delta.x / density, delta.y / density))
                }
            }
        }
    }
}

/**
 * The browsing experience: library screens beside, or above, the global navigation (docs/product/NAVIGATION.md).
 *
 * @param bars the system's bars around the window. Reflux draws under them (edge to edge) and keeps every control
 * clear of them; the shell does not pad the application for them.
 */
@Composable
fun RefluxApp(
    app: AppState,
    modifier: Modifier = Modifier,
    bars: SystemBars = SystemBars.None,
    /**
     * The room the on-screen keyboard takes at the bottom of the window (Android passes its inset). Pages and what
     * floats over them move above it; the layout is still chosen from the whole window, so a tablet stays a tablet
     * while the viewer types (VERIFICATION.md, 2026-11-16, "Search on the Pad 7").
     */
    keyboard: Modifier = Modifier,
) {
    RefluxTheme(app, modifier) {
        dev.reflux.ui.components.AgesTriggers()
        val focus = LocalFocusManager.current
        val entry = remember { FocusEntry() }
        val focused = remember { FocusedControl() }
        val rail = remember { RailFocus() }
        val sideNavigation = LocalLayout.current.navigation.vertical
        // F-P1: Start (≡) shrinks the sidebar where there is one; elsewhere it opens Sources, as it did.
        val collapsible = LocalLayout.current.navigation.collapsible
        SideEffect { app.navigationCollapsible = collapsible }
        val waiting = androidx.compose.runtime.rememberCoroutineScope()
        // The move that waits for a page's start: one, and the viewer's next move takes its place.
        val waitingMove = remember { arrayOfNulls<kotlinx.coroutines.Job>(1) }
        val waitedFor = remember { arrayOfNulls<Any>(1) }
        // The page on screen as a whole, to go into where it has nothing it starts on.
        val pageAsItIs = remember { FocusRequester() }
        val inputModes = androidx.compose.ui.platform.LocalInputModeManager.current
        // The platform's focus is replaced, a frame later, by the page's own: the item to come back to, or its start, for
        // input that shows focus. A page with nothing to start on yet keeps it until the viewer's first direction.
        val placedByPlatform = remember { androidx.compose.runtime.mutableIntStateOf(0) }
        val showsFocusNow by androidx.compose.runtime.rememberUpdatedState(LocalLayout.current.showsFocus)
        // Asked again when the page offers where it starts: one still being read when the platform's focus lands has nothing yet, and asked
        // only once, focus was sometimes left on the navigation beside a title's page (seen on a Fire TV).
        LaunchedEffect(placedByPlatform.intValue, entry.starts) {
            if (placedByPlatform.intValue == 0) return@LaunchedEffect
            androidx.compose.runtime.withFrameNanos { }
            if (entry.unchosen && showsFocusNow && !app.covered) entry.choose { entry.start() }
        }
        DisposableEffect(app, inputModes, entry) {
            // Leaving touch mode, Android gives focus to whatever its own search finds first: no choice of the viewer's (B-155).
            app.keyboardInputMode = {
                if (inputModes.inputMode != androidx.compose.ui.input.InputMode.Keyboard &&
                    inputModes.requestInputMode(androidx.compose.ui.input.InputMode.Keyboard)
                ) entry.unchosen = true
            }
            app.focusPlacedByPlatform = {
                entry.unchosen = true
                placedByPlatform.intValue++
            }
            onDispose {
                app.keyboardInputMode = {}
                app.focusPlacedByPlatform = {}
            }
        }
        DisposableEffect(app, focus, sideNavigation) {
            app.moveWaits = { waitingMove[0]?.isActive == true }
            app.moveFocus = moveFocus@{ action ->
                // A direction held, or pressed again, is the same move still waiting; any other takes its place.
                val sought = app.navigator.current to action
                if (waitingMove[0]?.isActive == true && waitedFor[0] == sought) return@moveFocus true
                waitingMove[0]?.cancel()
                waitedFor[0] = sought
                val asked = app.input.modality
                // Elsewhere by now: another page, something open over it, or another way of going about it.
                fun over() = listOf(app.watching, app.keyboard, app.quickView, app.viewPanel, app.viewPanel?.step, app.folderPicker, app.profileGate, app.offlineOpen)
                val overIt = over()
                fun elsewhere(page: Destination) = app.navigator.current != page || app.input.modality != asked || over() != overIt
                val into = { runCatching { pageAsItIs.requestFocus(FocusDirection.Enter) }.getOrDefault(false) }
                val direction = when (action) {
                    SemanticAction.NAVIGATE_UP -> FocusDirection.Up
                    SemanticAction.NAVIGATE_DOWN -> FocusDirection.Down
                    SemanticAction.NAVIGATE_LEFT -> FocusDirection.Left
                    else -> FocusDirection.Right
                }
                // From a rail, Right goes back into the page where focus was in it (each page restores its last focused item).
                val back = action == SemanticAction.NAVIGATE_RIGHT && sideNavigation && entry.inChrome
                // The page focus goes to is the one now chosen, even before it is composed (B-072): until the next frame
                // the entry still named the page that was leaving, and its start was taken, and lost with it.
                entry.screen = app.navigator.current
                if (entry.hasFocus && !entry.inChrome && !entry.unchosen && !app.covered) entry.movedOn = true
                if (entry.unchosen) {
                    entry.unchosen = false
                    if (!app.covered && entry.start()) return@moveFocus true
                }
                // Nothing has focus and the page has nothing to start on yet (it is still being read: a large library
                // takes a moment on its way back to Home). The toolkit's own search would land on the navigation beside
                // it, which is what made Right from Home "sometimes not enter the content" (B-008). The press waits for
                // the page's start instead, for a moment, and only then falls back to the toolkit.
                // Something open over the page (a PIN's question, a panel) is what is moved in: there is no page to wait for,
                // no navigation to go to, and what is behind is not gone to either (B-109).
                // A panel that has nothing yet (Quick View, the moment it reads) is waited for by the next press.
                if (app.covered) {
                    if (app.profileGate != null) focus.moveFocus(direction) else entry.enterPanel() || entry.inPanel && focus.moveFocus(direction)
                } else if (!entry.hasFocus && !entry.inChrome) {
                    val page = app.navigator.current
                    // The navigation is always there, whatever the page has (an empty one has nothing at all).
                    if (!entry.start() && !(action == SemanticAction.NAVIGATE_LEFT && sideNavigation && rail.focusCurrent())) waitingMove[0] = waiting.launch {
                        if (awaitStart(into) { if (entry.hasFocus || elsewhere(page)) null else entry.start() }) focus.moveFocus(direction)
                    }
                    true
                } else if (back && (entry.enter() || rail.enterPage(app.navigator.current) || entry.start())) {
                    true
                } else if (back) {
                    // B-072: Right from the navigation just after choosing a destination there, before the page has anything
                    // to start on (Home reads its library and artwork first). The toolkit's own search then found the page
                    // that was leaving, and focus went with it. The press waits for the arriving page's start instead,
                    // and only then falls back to the toolkit, as long as focus is still in the navigation on that page.
                    val page = app.navigator.current
                    waitingMove[0] = waiting.launch {
                        if (awaitStart(into) { if (elsewhere(page) || !entry.inChrome) null else entry.start() }) focus.moveFocus(direction)
                    }
                    true
                } else entry.enter() || entry.leaveChrome(action) || if (action == SemanticAction.NAVIGATE_LEFT && sideNavigation && !entry.inChrome) {
                    // Left is toward the rail. The toolkit's search also takes what is only partly to the left (a
                    // button above, in a centred column); whatever is not strictly to the left of where focus was
                    // gives way to the rail, on the destination the viewer is in.
                    val before = rail.focusedBounds
                    rail.leavingPage(focused, app.navigator.current)
                    val moved = focus.moveFocus(FocusDirection.Left)
                    val after = rail.focusedBounds
                    if (!entry.inChrome && (!moved || (before != null && after != null && after.right > before.left + 1f))) rail.focusCurrent() || moved else moved
                } else {
                    // A grid of posters moves by rows itself (B-222); anywhere else, and from its edges, the toolkit's search.
                    (direction == FocusDirection.Down || direction == FocusDirection.Up) && entry.verticalMoves[entry.screen]?.invoke(direction == FocusDirection.Down) == true ||
                        // Down from the bar over the page's top is into the page, on its start; the toolkit finds nothing there, or on a
                        // phone the bar along the bottom, past the whole page. Right too, after what else the top bar has (B-278).
                        entry.inTopBar && direction == FocusDirection.Down && (entry.start() || into()) ||
                        focus.moveFocus(direction) ||
                        entry.inTopBar && direction == FocusDirection.Right && (entry.start() || into())
                }
            }
            app.stepFocused = { forward -> if (entry.unchosen || app.panelWaits()) null else focused.step?.invoke(forward) }
            app.focusInPageForTest = { entry.hasFocus && !entry.inChrome }
            app.clearFocus = { focus.clearFocus() }
            // Nor is what is behind a panel pressed: the first press goes into the panel.
            app.panelWaits = { app.covered && app.profileGate == null && !entry.inPanel }
            app.activateFocused = activate@{
                // Focus Android placed by itself is no choice of the viewer's (B-155): A shows where they are, as a first
                // direction would, the page's start or else the navigation's current destination, and chooses nothing.
                // Where focus already is the page's start (Search's field, which takes it as the page opens), A is the
                // viewer's choice of it, as before.
                if (entry.unchosen) {
                    entry.unchosen = false
                    val was = focused.requester
                    if (!app.covered && (entry.start() || rail.focusCurrent()) && focused.requester != was) return@activate true
                }
                if (app.panelWaits()) entry.enterPanel() else focused.activate()
            }
            // F-P3: the focused card's Quick View; focus comes back to that card when it closes.
            app.focusedContext = {
                val card = focused.requester
                focused.context().also { opened -> if (opened && card != null) entry.afterPanel = card }
            }
            // Back on a television's destination goes to the navigation first, landing on where the viewer is.
            app.focusNavigation = { !entry.inChrome && rail.leavingPage(focused, app.navigator.current).let { rail.focusCurrent() } }
            app.focusPage = { entry.start() }
            // Y (F-P2): into the navigation, landing on where the viewer is; and from it back to exactly the item that was
            // left, which keeps its row's scroll and the page's state because the page never changed. If that item is gone
            // (another destination was opened from the navigation), the page's own start.
            app.toggleNavigation = if (!sideNavigation) null else {
                {
                    entry.screen = app.navigator.current
                    if (entry.inChrome) rail.enterPage(app.navigator.current) || entry.start()
                    else rail.leavingPage(focused, app.navigator.current).let { rail.focusCurrent() }
                }
            }
            onDispose {
                app.moveFocus = null
                app.stepFocused = { null }
                app.clearFocus = null
                app.activateFocused = null
                app.panelWaits = { false }
                app.focusedContext = null
                app.focusNavigation = null
                app.focusPage = null
                app.toggleNavigation = null
            }
        }
        // Quick View opened by a pointer or a finger takes no focus, since neither shows it; what had it behind lets it go, and
        // gets it back, so a key is never for something the viewer cannot see (B-109).
        val showsFocus = LocalLayout.current.showsFocus
        LaunchedEffect(app.quickView != null || app.viewPanel != null) {
            if ((app.quickView == null && app.viewPanel == null) || showsFocus || !entry.hasFocus || entry.inPanel) return@LaunchedEffect
            if (entry.afterPanel == null && !entry.inChrome) entry.afterPanel = focused.requester
            focus.clearFocus()
        }
        // A page opened by a pointer or a finger is handed no focus, and leaves none behind in the navigation: Enter would open a
        // destination nothing on screen says it is on, and Tab go on from there (B-271). The next key begins on the page.
        LaunchedEffect(app.navigator.current) {
            if (showsFocusNow || !entry.inChrome || app.covered || app.watching != null) return@LaunchedEffect
            focus.clearFocus()
            app.beginsOnPage = app.navigator.current
        }
        // The pinned places follow the library (a source renamed, away, or gone) and whoever is watching.
        LaunchedEffect(app) { androidx.compose.runtime.snapshotFlow { app.revision to app.activeProfile?.id }.collect { runCatching { app.loadPins() }.onFailure { if (it is kotlinx.coroutines.CancellationException) throw it else app.platform.report("Reading the pinned places failed", it) } } }
        val sidebarLayout = LocalLayout.current
        SideEffect { app.layoutHasSidebar = sidebarLayout.formFactor != FormFactor.PHONE }
        val screens = rememberSaveableStateHolder()
        val connection = remember { dev.reflux.ui.components.ArtworkConnection() }
        val pressed: (() -> Unit) -> Unit = remember(app) { { control -> app.pressed(control) } }
        entry.screen = app.navigator.current
        val layout = LocalLayout.current
        val motion = LocalMotion.current
        // The navigation is a column attached to the window's edge (D-67): a page, its artwork included, begins at its right edge.
        // Only a phone on its side keeps its floating rail, and a page that opens on artwork lets it run under it where the material can carry it (M4).
        val tier = LocalMaterialTier.current
        val travelDensity = LocalDensity.current
        // The page and the sidebar are moved by one thing (F-008, UX-01, B-360): the page begins at the sidebar's edge and ends at the
        // window's, frame by frame. A change of the navigation itself (a window resized past it) is at once, as the rest of the layout is.
        val lastNavigation = remember { arrayOf(layout.navigation) }
        val navigationWidth = animateFloatAsState(layout.navigationWidthDp, if (lastNavigation[0] == layout.navigation) motion.railExpand.tween() else androidx.compose.animation.core.snap())
        SideEffect { lastNavigation[0] = layout.navigation }
        val settledWidth = androidx.compose.runtime.rememberUpdatedState(layout.navigationWidthDp)
        val navigationTravel: () -> Float = remember(navigationWidth) { { navigationWidth.value - settledWidth.value } }
        // In whole pixels, and one reckoning of them for the sidebar, the page and what is beside them: how far in from the window's edge
        // each begins at this frame, and how much of the page's width is still to change.
        val besideSidebar: androidx.compose.ui.unit.Density.() -> Int = remember(navigationWidth, bars.start) { { (navigationWidth.value.dp + bars.start).roundToPx() } }
        val pageTravel: androidx.compose.ui.unit.Density.() -> Int = remember(navigationWidth, bars.start) { { (settledWidth.value.dp + bars.start).roundToPx() - (navigationWidth.value.dp + bars.start).roundToPx() } }
        val artworkPage = tier.artworkUnderNavigation && opensOnArtwork(app.navigator.current)
        val typing = app.typingOnPhone
        val dock = layout.dock?.takeIf { app.docked != null && !app.dockGivesWay }
        val topPrompts = app.namesButtons && !app.hintsHidden && app.keyboard == null
        val insets = chromeInsets(layout.navigation, !app.navigator.stacked, app.namesButtons, bars, artworkPage, dock, layout.navigationWidthDp, topPrompts, typing, layout.overscanDp)
        // A television is only ever operated through focus, so something always has it: when a screen
        // appears, or what had focus goes away, it lands where the user left off or on the main action.
        if (layout.formFactor == FormFactor.TV) {
            // A screen that has just appeared starts on its own main action, not on whatever the toolkit
            // found first (the navigation beside it).
            // The same when a page gains a main action it did not have (a library that just appeared), or a
            // panel over it closes, unless the user has since put focus somewhere themselves: in the page, or on
            // the navigation. Once the screen has started, focus on the navigation is the viewer's doing (Back on
            // a destination puts it there); a page that then gains a new first line (a removal finishing a moment
            // later) must not pull it back. On arrival it is not: that is where the toolkit put it.
            val covered = app.covered
            var started by remember { mutableStateOf<Destination?>(null) }
            LaunchedEffect(app.navigator.current, entry.starts, covered) {
                if (covered) return@LaunchedEffect
                val arrived = started != app.navigator.current
                withinFocusPatience {
                    // A panel that closed goes back to what opened it, even where the system has put focus meanwhile (the first
                    // thing it found, the navigation, as its own focus left with the panel: B-119).
                    if (!arrived && entry.hasFocus && !entry.inPanel && entry.afterPanel == null) true
                    else entry.start().also { if (it) started = app.navigator.current }
                }
            }
            val adrift = !entry.hasFocus && !covered
            LaunchedEffect(adrift, app.revision) {
                if (!adrift) return@LaunchedEffect
                withinFocusPatience { entry.hasFocus || entry.enter() }
            }
        } else if (layout.showsFocus) {
            // A keyboard or a controller at a desk: a panel that closes hands focus back to what opened it at
            // once, not on the next arrow, so a key pressed next acts where the user was.
            val covered = app.covered
            LaunchedEffect(covered) {
                if (covered) return@LaunchedEffect
                withinFocusPatience { entry.afterPanel == null || entry.start() }
            }
            // A controller, like a remote, has nothing else to show where it is: a page opened from a row, or one whose focused
            // control went, starts at once (B-293). A keyboard's first arrow still does, beside a pointer that needs no focus.
            val adrift = !entry.hasFocus && !covered && app.input.modality == InputModality.DIRECTIONAL
            LaunchedEffect(adrift, app.navigator.current, app.revision) {
                if (!adrift || app.letGoOn != app.navigator.current) app.letGoOn = null
                if (adrift && app.letGoOn == null) withinFocusPatience { entry.hasFocus || app.input.modality != InputModality.DIRECTIONAL || entry.enter() }
            }
        }
        // What is in front is all a screen reader finds: the player, or a panel that holds focus until it closes.
        val panelOpen = app.offlineOpen || app.folderPicker != null || app.quickView != null || app.viewPanel != null || app.pageSheet?.asks == true
        // What plays in the mini-player is beside the page, not in front of it: the page stays the viewer's.
        val behind = app.watching != null || panelOpen || app.profileGate != null
        val page = remember { PageScroll() }
        val materialBackdrop = remember { MaterialBackdrop() }
        // Every text field reports itself and asks for the Reflux keyboard here (B-025's contract): no screen does.
        val textEntry = remember(app) {
            object : dev.reflux.ui.components.TextEntry {
                override fun focused(field: Any, focused: Boolean) = app.editing.report(field, focused)
                override fun open(request: dev.reflux.ui.state.KeyboardRequest) = app.openKeyboard(request)
                override fun close(field: Any) = app.closeKeyboard(field)
                override fun caretAtStart(field: Any, atStart: (() -> Boolean)?) = app.editing.caret(field, atStart)
                override fun cursorOf(field: Any): Int? = app.keyboard?.takeIf { it.request.field === field }?.cursor
            }
        }
        // The toolkit's own haptics (text selection's handles, long presses) go through Reflux's gateway like everything
        // else: nothing vibrates before the viewer turns interface haptics on (F-001).
        val toolkitHaptics = remember(app) {
            object : androidx.compose.ui.hapticfeedback.HapticFeedback {
                override fun performHapticFeedback(hapticFeedbackType: androidx.compose.ui.hapticfeedback.HapticFeedbackType) =
                    app.haptics.touch(dev.reflux.ui.state.HapticEvent.CONFIRM)
            }
        }
        // One instance for the whole session: a static local given a new value would recompose every page under it.
        val quickView: (dev.reflux.core.model.MediaId) -> Unit = remember(app, focused, entry) {
            { id ->
                // Opened by a pointer or a finger on a card that may not have focus: its place is where focus comes back to.
                focused.requester?.let { entry.afterPanel = it }
                app.openQuickView(id)
            }
        }
        val favorite: (dev.reflux.library.LibraryEntry) -> Unit = remember(app) { { work -> app.toggleFavorite(work) } }
        CompositionLocalProvider(
            dev.reflux.ui.components.LocalFavoriteToggle provides favorite, LocalDownloadSign provides downloadSign(app),
            LocalFocusEntry provides entry, LocalFocusedControl provides focused, LocalNavigationTravel provides navigationTravel, LocalBesideSidebar provides besideSidebar, dev.reflux.ui.components.LocalPageTravel provides pageTravel, LocalChromeInsets provides insets, LocalPageScroll provides page,
            dev.reflux.ui.components.LocalPressed provides pressed, dev.reflux.ui.components.LocalQuickView provides quickView, dev.reflux.ui.components.LocalArtworkConnection provides connection,
            LocalSystemBars provides bars, LocalMaterialBackdrop provides materialBackdrop, dev.reflux.ui.components.LocalTextEntry provides textEntry,
            androidx.compose.ui.platform.LocalHapticFeedback provides toolkitHaptics,
        ) {
            GlassScene(
                Modifier.fillMaxSize().background(RefluxColors.background).trackPointer(app).idleLockActivity(app).onFocusChanged { entry.hasFocus = it.hasFocus },
                overlay = { Chrome(app, page, rail, navigationInert = behind, noticeInert = app.watching != null, keyboard = keyboard) },
            ) {
                // Pages start beside a navigation that runs down the side, except a page that opens on artwork where
                // the material lets it run beneath; focus that scrolls a page stops short of the chrome.
                Box(Modifier.fillMaxSize().then(if (layout.navigation == NavigationStyle.TV_RAIL) Modifier.graphicsLayer { rail.covers?.let { covers -> clip = true; shape = Between(covers(), size.width) } } else Modifier).then(keyboard).padding(end = bars.end)) {
                    // A television's pages begin within the bar (a remote has no prompts); with a controller's prompts in it, what
                    // has focus stops beneath them, as beneath every other form factor's bar (B2-017).
                    val prompted = layout.formFactor == FormFactor.TV && app.namesButtons && !app.hintsHidden && app.keyboard == null
                    // On a phone the page's heading starts beside the row across its top (Back, the profile button), but what has focus
                    // stops beneath that row, with room for its ring, never under the button (H2 to H4, B-144).
                    val compactRow = if (layout.navigation == NavigationStyle.BOTTOM_BAR) bars.top + CompactRowBottom + FocusRingReach else 0.dp
                    FocusScrollInsets(start = maxOf(if (prompted) maxOf(insets.top, PageBarHeight) else insets.top, compactRow), end = insets.bottom + 8.dp) {
                        val deeper = remember { BooleanArray(1) }
                        // Where each page keeps its own place while it leaves: beside the navigation column, or, on a phone's rail, under it.
                        fun insetsOf(destination: Destination, depth: Int) =
                            chromeInsets(layout.navigation, destination is Destination.Section && depth <= 2, app.namesButtons, bars, tier.artworkUnderNavigation && opensOnArtwork(destination), dock, layout.navigationWidthDp, topPrompts, typing, layout.overscanDp)
                        // A page that scales scales about its own middle, not the window's (B-228): beside the column it would otherwise travel.
                        val pagesWidth = remember { IntArray(1) }
                        fun middleOf(at: PageAt): androidx.compose.ui.graphics.TransformOrigin {
                            val width = pagesWidth[0].toFloat().takeIf { it > 0f } ?: return androidx.compose.ui.graphics.TransformOrigin.Center
                            val own = insetsOf(at.destination, at.depth)
                            val start = with(travelDensity) { (own.start - own.contentStart).toPx() }.coerceIn(0f, width)
                            return androidx.compose.ui.graphics.TransformOrigin((start + (width - start) / 2f) / width, 0.5f)
                        }
                        AnimatedContent(
                            targetState = PageAt(app.navigator.current, app.navigator.path.size, app.navigator.section, app.navigator.finished),
                            modifier = Modifier.onSizeChanged { pagesWidth[0] = it.width },
                            contentKey = { it.destination },
                            transitionSpec = {
                                // What the arriving page is to the one it replaces is what its motion says (F-008). The page that
                                // leaves is not clipped: one that opens on artwork reaches under the navigation.
                                val between = relation(
                                    initialState, targetState,
                                    // As the navigation in sight has them: a phone's bar ends with Search, and what is not in it comes after.
                                    if (layout.formFactor == FormFactor.PHONE) (app.barDestinations + app.orderedPlaces).distinct()
                                    else PrimaryDestinations + app.orderedPlaces,
                                )
                                deeper[0] = between == dev.reflux.design.PageRelation.DEEPER
                                // A phone's Search opens by its field unfolding: the page under it stays in place, so that one thing moves (B-353).
                                val unfolds = layout.formFactor == FormFactor.PHONE && (targetState.destination == Destination.Search || initialState.destination == Destination.Search)
                                pageTransition(
                                    between, motion, sideways = !sideNavigation, travel = if (unfolds) 0 else with(travelDensity) { motion.sectionTravelDp.dp.roundToPx() },
                                    arriving = middleOf(targetState), leaving = middleOf(initialState),
                                ) using SizeTransform(clip = false)
                            },
                        ) { (destination, depth) ->
                            // A page on its way out stays on screen while it fades, but it is no longer there for
                            // assistive technology, which would otherwise find two pages at once.
                            val leaving = transition.targetState == EnterExitState.PostExit
                            // The page's own coming nearer (pageTransition), for what is drawn on it from somewhere else.
                            val behindBy = remember { if (deeper[0]) motion.pageDepth else 0f }
                            val arriving = remember { dev.reflux.ui.components.ArrivingPage() }
                            // Not while it leaves: what it has left to run would keep the page, unseen, until it ended (P23).
                            if (behindBy != 0f && !leaving) {
                                arriving.scale = transition.animateFloat({ motion.pageEnter.tween() }, "nearness") { if (it == EnterExitState.PreEnter) 1f - behindBy else 1f }
                            }
                            // Focus that is in a page on its way out is let go of as it begins: a key pressed on the first frame of the change
                            // is for the page that arrives, not for one that takes it with it when it goes (AC-UX-24-2).
                            val holdsFocus = remember { BooleanArray(1) }
                            val wentAway = remember { BooleanArray(1) }
                            val showsFocus by androidx.compose.runtime.rememberUpdatedState(LocalLayout.current.showsFocus)
                            LaunchedEffect(leaving) {
                                if (leaving && holdsFocus[0]) focus.clearFocus()
                                // Come back to before it had gone (B-254).
                                if (!leaving && wentAway[0] && showsFocus && !holdsFocus[0]) entry.comeBack()
                                wentAway[0] = leaving
                            }
                            val named = accessibleTitle(destination)
                            val own = insetsOf(destination, depth)
                            val overArtwork = own.contentStart > 0.dp
                            Box(
                                Modifier.fillMaxSize().onPlaced { arriving.at = it }.then(if (overArtwork) Modifier.padding(start = own.start - own.contentStart) else if (own.start > 0.dp) Modifier.startsAt(besideSidebar) else Modifier).semantics { testTag = NAVIGATION_PAGE }.traversal(Traversal.PAGE).inert(leaving || behind)
                                    .then(if (named != null) Modifier.pane(named) else Modifier)
                                    // Coming back into the page from the navigation lands where focus was in it (RailFocus):
                                    // the page is a focus group, and one that can say where focus is inside it. A page on
                                    // its way out is not asked.
                                    .onFocusChanged { holdsFocus[0] = it.hasFocus }
                                    .then(if (leaving) Modifier.focusGroup() else Modifier.focusRequester(pageAsItIs).focusedBounds(rail.bounds)),
                            ) {
                                screens.SaveableStateProvider(destination.toString()) {
                                    CompositionLocalProvider(LocalFocusScreen provides destination, LocalChromeInsets provides own, LocalNavigationTravel provides (if (overArtwork) navigationTravel else { { 0f } }), dev.reflux.ui.components.LocalArrivingPage provides arriving) {
                                        // While Reflux asks who is watching, the page is not there at all: not to a
                                        // finger, a pointer, a keyboard's Tab, or assistive technology.
                                        if (app.profileGate == null) Screen(app, destination)
                                    }
                                }
                            }
                        }
                    }
                    // What has scrolled up under the top bar is faded out rather than left showing through it: on a
                    // television, where pages move a row at a time; and beside a navigation down the side (tablet,
                    // desktop) or on a phone's page of rows, with its way back floating in that bar, where rows otherwise passed behind
                    // and beside the Back button (a show's season tabs on a tablet). The band is the chrome's own top
                    // inset, status bar included.
                    // Back as it was where a page opens on artwork; a page of rows went on under it in plain sight (B-344).
                    val scrimsTopBar = layout.formFactor == FormFactor.TV ||
                        (app.navigator.stacked && (layout.navigation.vertical || !opensOnArtwork(app.navigator.current)))
                    if (scrimsTopBar) {
                        val fade by animateFloatAsState(if (page.scrolled) 1f else 0f, Motion.navigation.tween())
                        val background = RefluxColors.background
                        // Opaque enough through the whole bar, its Back button included (the bar ends at the band's
                        // inset), then a soft fade below it: the bar's controls never sit over bright rows, and the
                        // page meets the bar without an edge. It is there only once the page has moved.
                        val band = insets.top + TopBarScrimFade
                        val barEnd = insets.top / band
                        val shade = Brush.verticalGradient(
                            0f to background,
                            barEnd * 0.6f to background.copy(alpha = 0.97f),
                            barEnd to background.copy(alpha = 0.9f),
                            1f to Color.Transparent,
                        )
                        val across = Modifier.fillMaxWidth().height(band).graphicsLayer { alpha = fade }
                        // Over every row that scrolls on a television, whose graphics are slow at gradients (B-200).
                        Box(across.then(if (layout.formFactor == FormFactor.TV) Modifier.shadeInOnePass(shade) else Modifier.background(shade)))
                    }
                    // Edge to edge, the system's status bar sits over the page: a soft protection keeps its icons
                    // readable over bright artwork and posters scrolling beneath it, without a band of its own.
                    if (bars.top > 0.dp) {
                        Box(Modifier.fillMaxWidth().height(bars.top + 12.dp).background(Brush.verticalGradient(0f to RefluxColors.scrim.copy(alpha = 0.55f), 1f to Color.Transparent)))
                    }
                }
            }
        }
    }
}

/**
 * A page, how deep it is and which section it was reached from: what says which way a change of page goes. [finished] where
 * it was come to by finishing a way in, and not by turning back from one.
 */
internal data class PageAt(val destination: Destination, val depth: Int, val section: Destination = destination, val finished: Boolean = false)

/** Where a page is in the navigation's order, and in which part of it; null for one that is in none. */
private fun place(page: Destination, library: List<Destination>): Pair<Int, Boolean>? =
    library.indexOf(page).takeIf { it >= 0 }?.let { it to true }
        ?: dev.reflux.ui.state.UtilityDestinations.indexOf(page).takeIf { it >= 0 }?.let { it to false }

internal fun relation(from: PageAt, to: PageAt, library: List<Destination> = PrimaryDestinations + Destination.Collections): dev.reflux.design.PageRelation {
    // Another section chosen from inside this one is along the navigation, from the section; its own page is the way back.
    val a = place(from.destination, library) ?: place(from.section, library).takeIf { place(to.destination, library) != null && from.section != to.section }
    val b = place(to.destination, library)
    return dev.reflux.design.PageRelation.of(
        from.depth, to.depth, a?.first, b?.first, sameArea = a?.second == b?.second, flow = to.finished && !from.finished,
    )
}

/** The motion of [relation]; none with motion reduced. */
internal fun pageTransition(
    relation: dev.reflux.design.PageRelation,
    motion: dev.reflux.design.MotionProfile,
    sideways: Boolean,
    travel: Int,
    /** The middle of the arriving page's own box and of the leaving one's, what each scales about (B-228). */
    arriving: androidx.compose.ui.graphics.TransformOrigin = androidx.compose.ui.graphics.TransformOrigin.Center,
    leaving: androidx.compose.ui.graphics.TransformOrigin = androidx.compose.ui.graphics.TransformOrigin.Center,
): androidx.compose.animation.ContentTransform {
    // A motion that takes no time is still drawn once where it begins, a frame out of place: with motion reduced there is none (N5).
    if (MotionPolicy.reduced) return EnterTransition.None togetherWith androidx.compose.animation.ExitTransition.None
    val enter = motion.pageEnter
    val depth = motion.pageDepth
    val leave = fadeOut(Motion.pageLeave.tween())
    fun slideIn(by: Int) = when {
        by == 0 -> EnterTransition.None
        sideways -> androidx.compose.animation.slideInHorizontally(enter.tween()) { by }
        else -> slideInVertically(enter.tween()) { by }
    }
    fun slideOut(by: Int) = when {
        by == 0 -> androidx.compose.animation.ExitTransition.None
        // Gone when it is out of sight: a page that cannot be seen is not there to be pressed.
        sideways -> androidx.compose.animation.slideOutHorizontally(Motion.pageLeave.tween()) { by }
        else -> slideOutVertically(Motion.pageLeave.tween()) { by }
    }
    return when (relation) {
        // Further in: the page comes up from behind, and the one before it passes the viewer.
        dev.reflux.design.PageRelation.DEEPER ->
            (fadeIn(enter.tween()) + androidx.compose.animation.scaleIn(enter.tween(), 1f - depth, arriving)) togetherWith (leave + androidx.compose.animation.scaleOut(Motion.pageLeave.tween(), 1f + depth / 2f, leaving))
        // Back out: the same, undone.
        dev.reflux.design.PageRelation.BACK ->
            (fadeIn(enter.tween()) + androidx.compose.animation.scaleIn(enter.tween(), 1f + depth / 2f, arriving)) togetherWith (leave + androidx.compose.animation.scaleOut(Motion.pageLeave.tween(), 1f - depth, leaving))
        // Along the navigation, the way its own list runs.
        dev.reflux.design.PageRelation.ONWARD -> (fadeIn(enter.tween()) + slideIn(travel)) togetherWith (leave + slideOut(-travel / 2))
        dev.reflux.design.PageRelation.BACKWARD -> (fadeIn(enter.tween()) + slideIn(-travel)) togetherWith (leave + slideOut(travel / 2))
        // Somewhere else: one is gone before the other is there.
        dev.reflux.design.PageRelation.ACROSS -> {
            val through = Motion.fadeThrough
            val spec = through.copy(delayMs = Motion.FADE_THROUGH_GAP_MS).tween<Float>()
            (fadeIn(spec) + androidx.compose.animation.scaleIn(spec, 1f - depth / 2f, arriving)) togetherWith leave
        }
        // Home, at the end of a way in: it settles into place.
        dev.reflux.design.PageRelation.ARRIVAL ->
            (fadeIn(Motion.arrival.tween()) + androidx.compose.animation.scaleIn(Motion.arrival.tween(), 1f + (Motion.ARRIVAL_FROM - 1f) * depth / (1f - Motion.APPEAR), arriving)) togetherWith leave
    }
}

/** Whether a destination opens on its artwork (a hero or a header), and so may let it run under the navigation. */
internal fun opensOnArtwork(destination: Destination): Boolean = destination == Destination.Home || destination is Destination.Details

@Composable
private fun Screen(app: AppState, destination: Destination) {
    // Whatever the route (a link, a button on another page, a key), a profile that may not manage the device does not reach its pages (PROF-10).
    val managesDevice = destination == Destination.Sources || destination == Destination.AddSource || destination is Destination.Connect
    val personal = destination == Destination.Settings || destination is Destination.SettingsPage
    if (managesDevice && !app.mayManage || personal && app.isGuest) return dev.reflux.ui.screens.DeviceManagersOnlyScreen(app)
    when (destination) {
        Destination.Home -> HomeScreen(app)
        Destination.Movies -> LibraryScreen(app, shows = false)
        Destination.Shows -> LibraryScreen(app, shows = true)
        Destination.Collections -> dev.reflux.ui.screens.CollectionsScreen(app)
        is Destination.Collection -> dev.reflux.ui.screens.CollectionScreen(app, destination.id)
        Destination.Search -> SearchScreen(app)
        is Destination.Listing -> ListingScreen(app, destination.title, destination.query)
        is Destination.Details -> DetailsScreen(app, destination.itemId, destination.scope, destination.season, destination.episode)
        is Destination.Identify -> IdentifyScreen(app, destination.itemId)
        Destination.Downloads -> DownloadsScreen(app)
        Destination.Sources -> SourcesScreen(app)
        is Destination.SourceLibrary -> SourceLibraryScreen(app, LibraryScope.OfSource(destination.sourceId, destination.section, destination.folder), pinned = false)
        is Destination.Pinned -> SourceLibraryScreen(app, destination.scope, pinned = true)
        Destination.AddSource -> AddSourceScreen(app)
        is Destination.Connect -> ConnectScreen(app, destination)
        Destination.Settings -> SettingsScreen(app)
        is Destination.SettingsPage -> dev.reflux.ui.screens.SettingsCategoryScreen(app, destination.category, destination.at)
        is Destination.Languages -> dev.reflux.ui.screens.LanguageScreen(app, destination.subtitles)
        Destination.Profiles -> ProfilesScreen(app)
        Destination.ReleaseNotes -> dev.reflux.ui.screens.ReleaseNotesScreen(app)
        Destination.Notices -> NoticesScreen(app)
        Destination.Credits -> CreditsScreen(app)
        is Destination.Notice -> NoticeScreen(app, destination.name)
        Destination.HomeLayout -> dev.reflux.ui.screens.HomeLayoutScreen(app)
        Destination.NavigationLayout -> dev.reflux.ui.screens.NavigationLayoutScreen(app)
        Destination.WhatsNew -> dev.reflux.ui.screens.WhatsNewScreen(app)
    }
}

/** A panel in the middle of the window: it comes up to the viewer and goes back, while the dimmed page behind only fades. */
private fun Modifier.panelMotion(scope: androidx.compose.animation.AnimatedVisibilityScope): Modifier = with(scope) {
    animateEnterExit(
        enter = androidx.compose.animation.scaleIn(Motion.sheetEnter.tween(), Motion.APPEAR).unlessStill(),
        exit = androidx.compose.animation.scaleOut(Motion.sheetExit.tween(), Motion.APPEAR).unlessStill(),
    )
}

/** Starts [up] higher than its place and is as much taller; what is above it stays where it is. */
private fun Modifier.reachingUp(up: Dp): Modifier = layout { measurable, constraints ->
    val by = up.roundToPx()
    val placeable = measurable.measure(constraints.copy(minHeight = constraints.minHeight + by, maxHeight = constraints.maxHeight + by))
    layout(placeable.width, placeable.height - by) { placeable.place(0, -by) }
}

/**
 * What is scrolled up in a navigation goes under the head of its column, where Reflux's name stands, and never over it: it is gone before
 * it reaches the name. Drawn on the column's one solid surface, so its color laid over the edge is all that is needed.
 */
private fun Modifier.goesUnder(scroll: androidx.compose.foundation.ScrollState): Modifier = drawWithContent {
    if (scroll.value == 0) return@drawWithContent drawContent()
    val edge = -UNDER_NAME.toPx()
    clipRect(-size.width, edge, size.width * 2, size.height * 2) { this@drawWithContent.drawContent() }
    drawRect(
        androidx.compose.ui.graphics.Brush.verticalGradient(listOf(RefluxColors.surface, RefluxColors.surface.copy(alpha = 0f)), startY = edge, endY = 0f),
        androidx.compose.ui.geometry.Offset(0f, edge), androidx.compose.ui.geometry.Size(size.width, -edge),
    )
}

/** How far over the list's head what is scrolled up is still seen, on its way out: less than what parts the list from Reflux's name. */
private val UNDER_NAME = 5.dp

/** Tags the navigation column as a whole: its surface from the window's edge to its hairline, for the tests of where it and the page stand. */
internal const val NAVIGATION_COLUMN = "navigation-column"

/** Tags the page's own box, which begins where the navigation column ends (D-67): its artwork and its content are drawn inside it. */
internal const val NAVIGATION_PAGE = "navigation-page"

/** Tags the list of destinations down the side, for the tests that tell the navigation from the page under it. */
internal const val NAVIGATION_RAIL = "navigation-rail"

/** Room the list of destinations keeps at its head and its foot beside its own, which the layout around it is arranged for; the rest of [FocusRoom] comes from outside it (B-220). */
private val RailRingRoom = FocusRingReach + 4.dp

/**
 * What has focus in the rail is brought into sight with its ring. A pointer's or a finger's press focuses too, and entering the rail
 * puts that on the current destination first: scrolled to, the list would leave from under the press, and the press be lost.
 */
@Composable
private fun RailScroll(content: @Composable () -> Unit) =
    dev.reflux.ui.components.FocusScrollInsets(FocusRoom, FocusRoom, stillForPress = true, content = content)

/** A sheet rises, a side panel comes in from the side, and a menu, which is used many times a day, only fades (NV-04). */
private fun Modifier.fromItsEdge(scope: androidx.compose.animation.AnimatedVisibilityScope, form: ViewPanelForm): Modifier = with(scope) {
    when {
        MotionPolicy.reduced || form == ViewPanelForm.MENU -> this@fromItsEdge
        form == ViewPanelForm.DIALOG -> panelMotion(scope)
        form == ViewPanelForm.SHEET -> animateEnterExit(slideInVertically(Motion.sheetEnter.tween()) { it }, slideOutVertically(Motion.sheetExit.tween()) { it })
        else -> animateEnterExit(
            androidx.compose.animation.slideInHorizontally(Motion.sheetEnter.tween()) { it / 4 }, androidx.compose.animation.slideOutHorizontally(Motion.sheetExit.tween()) { it / 4 },
        )
    }
}

/** Everything that floats above the screens: navigation, the offline sheet, button prompts, and notices. */
@Composable
private fun Chrome(app: AppState, page: PageScroll, rail: RailFocus, navigationInert: Boolean, noticeInert: Boolean, keyboard: Modifier) {
    val layout = LocalLayout.current
    val bars = LocalSystemBars.current
    val bottomBar = layout.navigation == NavigationStyle.BOTTOM_BAR
    // Controls stay clear of the system's bars; what floats is placed inside them.
    val margin = Modifier.fillMaxSize().padding(start = bars.start, end = bars.end, top = bars.top, bottom = bars.bottom).padding(horizontal = layout.safeMarginDp.dp)
    // The navigation's words stop growing before they stop fitting; the destinations always say all of them to a screen reader.
    // A navigation down the side keeps the window's height while the on-screen keyboard is up, which rises over its foot;
    // everything else here moves above the keyboard, as the page does.
    Box(Modifier.fillMaxSize()) {
        if (app.profileGate == null && !bottomBar) LimitedTextSize(NAVIGATION_TEXT_LIMIT) {
            // The column is attached to the window's edge and as tall as the window: its surface runs under the system's bars, its
            // contents stay clear of them (D-67).
            Box(Modifier.fillMaxSize().padding(end = bars.end).inert(navigationInert)) {
                NavigationRail(app, layout.navigation, rail, Modifier.align(Alignment.TopStart).traversal(Traversal.BEFORE_PAGE))
                PageBar(app, Modifier.align(Alignment.TopStart).startsAt(LocalBesideSidebar.current).padding(top = bars.top).traversal(Traversal.BEFORE_PAGE))
            }
        }
    Box(Modifier.fillMaxSize().then(keyboard)) {
        if (app.profileGate == null && bottomBar) LimitedTextSize(NAVIGATION_TEXT_LIMIT) {
            Box(margin.inert(navigationInert)) { CompactNavigation(app) }
        }
        // What is playing, beside the page while the viewer browses (docs/product/NAVIGATION.md, section 8): part of the
        // navigation's own layer, above the phone's bar or in the page's bottom corner beside a rail or a sidebar.
        layout.dock?.takeIf { app.profileGate == null }?.let { dock ->
            var shown by remember { mutableStateOf<PlaybackSession?>(null) }
            app.docked?.let { shown = it }
            val place = if (bottomBar) {
                // Above the destinations, and above what a controller's buttons are said to do there.
                margin.padding(bottom = 10.dp + NavigationBarHeight + MiniPlayerDock.GAP_DP.dp + if (app.namesButtons) 52.dp else 0.dp)
            } else {
                Modifier.fillMaxSize().padding(end = bars.end + DockMargin, bottom = bars.bottom + DockMargin)
            }
            Box(place.inert(navigationInert), contentAlignment = if (bottomBar) Alignment.BottomCenter else Alignment.BottomEnd) {
                // It arrives and leaves in place: the picture travels to and from it, and words that slid would
                // move the box the picture is heading for.
                AnimatedVisibility(
                    app.docked != null && app.folderPicker == null && !app.dockGivesWay,
                    Modifier.traversal(Traversal.AFTER_PAGE),
                    enter = fadeIn(Motion.playerDock.tween()),
                    exit = fadeOut(Motion.controlsHide.tween()),
                ) {
                    shown?.let { MiniPlayerDock(app, it, dock) }
                }
            }
        }
        // Media Quick View (F-P3): over the page, which steps back; a click outside closes it.
        AnimatedVisibility(app.quickView != null, enter = fadeIn(Motion.controlsShow.tween()), exit = fadeOut(Motion.controlsHide.tween())) {
            var shown by remember { mutableStateOf(app.quickView) }
            app.quickView?.let { shown = it }
            // A phone's Quick View is a sheet: it rises from the bottom as the filter's does.
            val sheet = layout.navigation == NavigationStyle.BOTTOM_BAR || layout.navigation == NavigationStyle.COMPACT_RAIL
            shown?.let { itemId -> dev.reflux.ui.screens.QuickViewOverlay(app, itemId, if (sheet) Modifier.fromItsEdge(this, ViewPanelForm.SHEET) else Modifier.panelMotion(this)) }
        }
        // Sorting and filtering (UX-26): the page stays in sight and follows; the panel comes from its edge, or beneath its button.
        AnimatedVisibility(app.viewPanel != null, enter = fadeIn(Motion.controlsShow.tween()), exit = fadeOut(Motion.controlsHide.tween())) {
            var shown by remember { mutableStateOf(app.viewPanel) }
            app.viewPanel?.let { shown = it }
            shown?.let { panel -> ViewPanelOverlay(app, panel) { form -> Modifier.fromItsEdge(this, form) } }
        }
        // What changed in this version, asked for from the notice that says Reflux was updated (UPD-10). The notice waits until Home is there to
        // look at, with nothing over it and no other notice to take the place of.
        if (app.releaseNotesOpen) dev.reflux.ui.screens.ReleaseNotesSheet(app)
        val tells = app.updateToTell && app.homeIsShown && app.navigator.current == Destination.Home && app.profileGate == null && app.watching == null && !app.covered && app.keyboard == null && app.notice == null
        if (tells) LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(UPDATE_TOLD_AFTER_MS)
            app.tellOfUpdate()
        }
        // A newer version is told on the pages a person browses, never over what plays, and only to who looks after this device.
        val browses = app.navigator.current.let { it == Destination.Home || it == Destination.Movies || it == Destination.Shows || it == Destination.Downloads }
        val tellsNew = !tells && app.updates.toTell != null && browses && app.mayManage && app.profileGate == null && app.watching == null && !app.covered && app.keyboard == null && app.notice == null
        if (tellsNew) LaunchedEffect(app.updates.toTell) {
            kotlinx.coroutines.delay(UPDATE_TOLD_AFTER_MS)
            app.tellOfNewVersion()
        }
        // What a page opens over itself (a show's seasons, an episode's actions, artwork): the same frame as sorting and filtering.
        AnimatedVisibility(app.pageSheet != null, enter = fadeIn(Motion.controlsShow.tween()), exit = fadeOut(Motion.controlsHide.tween())) {
            var shown by remember { mutableStateOf(app.pageSheet) }
            app.pageSheet?.let { shown = it }
            val sheet = shown
            val locals = sheet?.locals
            // What the page provides to what it draws, except what it floats over: the page is on the glass's near side, where there is
            // nothing to blur, and a sheet given that would let the page show through it sharp.
            val backdrop = dev.reflux.ui.theme.LocalGlassBackdrop.current
            if (sheet != null && locals != null) {
                androidx.compose.runtime.CompositionLocalProvider(locals) {
                    androidx.compose.runtime.CompositionLocalProvider(dev.reflux.ui.theme.LocalGlassBackdrop provides backdrop) {
                        dev.reflux.ui.screens.ChoiceSheet(
                            app, sheet.title, sheet.onClose, sheet.anchor, dev.reflux.ui.screens.DETAILS_SHEET, { form -> Modifier.fromItsEdge(this@AnimatedVisibility, form) },
                            menuWidth = sheet.width, isOpen = { app.pageSheet === sheet && app.profileGate == null }, spacing = 10.dp, asks = sheet.asks,
                        ) { sheet.content(this) }
                    }
                }
            }
        }
        // What is kept on the device, and what would be: the same frame, by the control that opened it (B-323).
        AnimatedVisibility(app.offlineOpen, enter = fadeIn(Motion.controlsShow.tween()), exit = fadeOut(Motion.controlsHide.tween())) {
            OfflinePanel(app) { form -> Modifier.fromItsEdge(this, form) }
        }
        // Choosing a folder takes the whole screen's attention: the page behind it steps back.
        AnimatedVisibility(app.folderPicker != null, enter = fadeIn(Motion.controlsShow.tween()), exit = fadeOut(Motion.controlsHide.tween())) {
            var shown by remember { mutableStateOf(app.folderPicker) }
            app.folderPicker?.let { shown = it }
            shown?.let { picker ->
                Box(
                    Modifier.fillMaxSize().background(RefluxColors.background.copy(alpha = 0.72f)).pointerInput(picker) { detectTapGestures { picker.close() } },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.panelMotion(this@AnimatedVisibility)) { FolderPickerPanel(picker) }
                }
            }
        }
        Box(margin) {
            // A notice never covers an open sheet, which rises from the bottom or hangs beneath its button: it is said at the top instead,
            // and beside a panel down the side.
            val aboveSheet = app.offlineOpen
            val beside = LocalBesideSidebar.current
            val besideColumn: androidx.compose.ui.unit.Density.() -> Int = { beside() - bars.start.roundToPx() }
            val window = androidx.compose.ui.platform.LocalWindowInfo.current.containerSize
            val besidePanel = when (ViewPanelForm.of(layout.formFactor, layout.navigation, wide = window.width > window.height)) {
                ViewPanelForm.SIDE, ViewPanelForm.STEPS -> SIDE_PANEL_MOST
                else -> 0.dp
            }
            AnimatedContent(
                targetState = app.notice,
                modifier = (
                    if (aboveSheet) {
                        Modifier.align(Alignment.TopCenter).padding(top = if (bottomBar) 12.dp + 44.dp + 12.dp else 12.dp).then(if (bottomBar) Modifier else Modifier.startsAt(besideColumn)).padding(end = besidePanel)
                    } else {
                        // Never over the mini-player: above it on a phone, beside it where it is in the page's corner.
                        val docked = layout.dock?.takeIf { app.docked != null }
                        val aboveDock = if (bottomBar && docked != null) (docked.heightDp + MiniPlayerDock.GAP_DP).dp else 0.dp
                        val besideDock = if (!bottomBar && docked != null) (docked.widthDp + MiniPlayerDock.GAP_DP).dp else 0.dp
                        Modifier.align(Alignment.BottomCenter).padding(bottom = (if (bottomBar) 10.dp + NavigationBarHeight + 14.dp else 32.dp) + aboveDock)
                            .startsAt(besideColumn).padding(end = besideDock)
                    }
                ).announces(app.notice.takeUnless { noticeInert }, app.noticeAction?.let { it.label to it.run }),
                transitionSpec = {
                    (fadeIn(Motion.controlsShow.tween()) + slideInVertically(Motion.controlsShow.tween()) { it / 3 }.unlessStill()) togetherWith
                        (fadeOut(Motion.controlsHide.tween()) + slideOutVertically(Motion.controlsHide.tween()) { it / 3 }.unlessStill())
                },
            ) { message ->
                if (message != null) {
                    val opens = app.noticeAction?.takeIf { it.opens && app.notice == message }
                    Box(
                        Modifier.testTag(NOTICE).widthIn(max = 640.dp).glass(MaterialRole.MODAL, Shapes.xlarge).absorbsPointer()
                            .then(if (opens != null) Modifier.pointerInput(opens) { detectTapGestures { opens.run() } } else Modifier),
                    ) {
                        // With a controller or a remote what can be done is on the page (Sources' "Try again"): focus never goes to
                        // something that is about to leave. What takes something back is also X's and Menu's, and takes focus only where
                        // what had it has gone (UX-06).
                        val directional = app.input.modality == InputModality.DIRECTIONAL
                        val action = app.noticeAction.takeIf { app.notice == message && (!directional || it?.undoes == true || it?.opens == true) }
                        val undo = remember(action) { FocusRequester() }
                        if (action?.takesFocus == true && app.input.modality.let { it == InputModality.DIRECTIONAL || it == InputModality.KEYBOARD }) {
                            LaunchedEffect(action) { withFrameNanos { }; runCatching { undo.requestFocus() } }
                        }
                        // It leaves by itself: focus that was still on its button goes back to the page. The button goes as the
                        // notice begins to, so focus lost by that is still counted as held.
                        val held = remember { booleanArrayOf(false) }
                        val leaving = app.notice != message
                        LaunchedEffect(leaving) { if (leaving && held[0]) app.focusPage?.invoke() }
                        // As tall with something to do as without: the button stands in the height every notice has, with room for its ring.
                        val tall = maxOf(NOTICE_HEIGHT, layout.minTargetDp.dp + if (layout.roomForFocus) (FocusRingReach + 2.dp) * 2 else 0.dp)
                        Row(
                            Modifier.heightIn(min = tall).padding(start = 22.dp, end = if (action != null) 8.dp else 22.dp),
                            horizontalArrangement = Arrangement.spacedBy(if (action != null && !directional) 6.dp else 14.dp), verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(message, Modifier.weight(1f, fill = false).padding(vertical = 10.dp), style = LocalTypography.current.bodyStrong, align = TextAlign.Center)
                            if (action != null) {
                                val family = app.input.controllerFamily
                                // Undo is X's from anywhere; what opens something is pressed where focus is, so its own button is named (a remote's is OK).
                                if (directional && family != null && (action.opens || action.undoes && family != dev.reflux.core.input.ControllerFamily.TV_REMOTE)) {
                                    dev.reflux.ui.components.KeyCap(if (action.opens) GamepadButton.FACE_SOUTH else GamepadButton.FACE_WEST, family, null)
                                }
                                Button(action.label, action.run, Modifier.focusRequester(undo).onFocusChanged { if (it.isFocused) held[0] = true else if (app.notice == message) held[0] = false }, style = ButtonStyle.QUIET)
                            }
                        }
                    }
                }
            }
        }
        // Who is watching: over everything, which it makes inert (docs/product/WATCH_STATE.md, "Profiles").
        // It is there at once when Reflux opens on it; asked for later it arrives as a page does, and it leaves the
        // way one leaves, so that choosing who is watching is one movement into their Home.
        var asked by remember { mutableStateOf(app.profileGate) }
        app.profileGate?.let { asked = it }
        LaunchedEffect(app.profileGate != null) { if (app.profileGate != null) dev.reflux.core.diagnostics.StartTrace.usable("who is watching") }
        AnimatedVisibility(app.profileGate != null, enter = fadeIn(LocalMotion.current.pageEnter.tween()),
            // Whoever was chosen is come to: the question passes the viewer, and their Home is behind it.
            exit = fadeOut(Motion.sheetExit.tween()) + androidx.compose.animation.scaleOut(Motion.sheetExit.tween(), 1f + LocalMotion.current.pageDepth).unlessStill(),
        ) {
            asked?.let { gate -> Box(Modifier.fillMaxSize().inert(app.profileGate == null)) { ProfileGateOverlay(app, gate) } }
        }
        // The Reflux keyboard (B-023), above everything while a controller or a remote types: at the foot of the
        // window, clear of the system's bars, rising as a sheet does.
        var typing by remember { mutableStateOf(app.keyboard) }
        app.keyboard?.let { typing = it }
        LaunchedEffect(app.keyboard == null) { if (app.keyboard == null) app.keyboardTop = null }
        AnimatedVisibility(
            app.keyboard != null,
            Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(Motion.sheetEnter.tween()) + slideInVertically(Motion.sheetEnter.tween()) { it / 4 }.unlessStill(),
            exit = fadeOut(Motion.sheetExit.tween()) + slideOutVertically(Motion.sheetExit.tween()) { it / 5 }.unlessStill(),
        ) {
            typing?.let { session ->
                // CACHY-005: where the panel's top is, so it repeats the field only when it would cover it. Until it is
                // measured, it does (the cautious way); a field above the panel's top, wholly in the window, is in sight.
                var panelTop by remember(session) { mutableStateOf<Float?>(null) }
                val fieldShown = session.request.bounds()?.let { field -> panelTop?.let { top -> field.top >= 0f && field.bottom <= top } } == true
                // The C1 prototype (KeyboardPlacement.BELOW_FIELD, tests only): the panel's top just under the field, moved up
                // only as far as it must to stay in the window, which is where it covers the field.
                val below = app.keyboardPlacement == dev.reflux.ui.state.KeyboardPlacement.BELOW_FIELD
                val fieldBottom = if (below) session.request.bounds()?.bottom else null
                val gap = with(LocalDensity.current) { 8.dp.roundToPx() }
                Box(
                    Modifier.fillMaxWidth().padding(start = bars.start + 12.dp, end = bars.end + 12.dp, bottom = bars.bottom + 12.dp)
                        .then(
                            if (fieldBottom == null) Modifier
                            // As tall as the room above the window's foot, so its top is the window's: the panel goes at the field.
                            else Modifier.layout { measurable, constraints ->
                                val panel = measurable.measure(constraints.copy(minHeight = 0))
                                val room = constraints.maxHeight
                                val top = minOf(fieldBottom.toInt() + gap, room - panel.height).coerceAtLeast(0)
                                layout(panel.width, room) { panel.place(0, top) }
                            },
                        ),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    // Title completions as the query changes (D2), on Search's own typing pause; never taking focus.
                    if (session.kind == dev.reflux.ui.state.InputKind.SEARCH) {
                        LaunchedEffect(session, session.text, session.mode) {
                            kotlinx.coroutines.delay(140)
                            session.offer(app.completionsFor(session.text, if (session.mode == dev.reflux.ui.state.KeyboardMode.POINTER) 5 else 3))
                        }
                    }
                    dev.reflux.ui.components.RefluxKeyboard(
                        session,
                        onKey = { key -> app.pressKey(key) },
                        prompts = app.input.controllerFamily?.takeIf { app.namesButtons },
                        onComplete = app::completeOnKeyboard,
                        onPointerTravel = app::keyboardPointerTravel,
                        onPanelClick = app::keyboardClicked,
                        fieldShown = fieldShown,
                        panelTop = { panelTop = it; app.keyboardTop = it },
                    )
                }
            }
        }
    }
    }
}

/** What a destination is called, and how it is drawn in the navigation. */
internal fun label(app: AppState, destination: Destination.Section): String = when (destination) {
    is Destination.Pinned -> app.pins.firstOrNull { it.destination == destination }?.let { app.pins.shownName(it) }.orEmpty()
    Destination.Home -> "Home"
    Destination.Movies -> "Movies"
    Destination.Shows -> "Shows"
    Destination.Collections -> "Collections"
    Destination.Search -> "Search"
    Destination.Downloads -> "Downloads"
    Destination.Sources -> "Sources"
    Destination.Settings -> "Settings"
    Destination.Profiles -> "Profiles"
}

private fun icon(app: AppState, destination: Destination.Section): Icon = when (destination) {
    // One that is not there now says so by its mark too; its page says why.
    is Destination.Pinned -> app.pins.firstOrNull { it.destination == destination }?.let { app.pinIcon(it, marksAway = true) }
        ?: dev.reflux.ui.screens.iconOf(destination.scope, app.kindOf(destination.scope.sourceId), app.typeOf(destination.scope.sourceId))
    Destination.Home -> Icon.HOME
    Destination.Movies -> Icon.MOVIES
    Destination.Shows -> Icon.SHOWS
    Destination.Collections -> Icon.LIBRARY
    Destination.Search -> Icon.SEARCH
    Destination.Downloads -> Icon.DOWNLOAD
    Destination.Sources -> Icon.SOURCES
    Destination.Settings -> Icon.SETTINGS
    Destination.Profiles -> Icon.PROFILE
}

/**
 * Navigation on a phone held upright: Home, Movies, Shows, and Search along the bottom as icons, where a thumb
 * reaches them, and only what a page needs at the top (the way back, a sign of the library being updated, and the
 * utility area as one entry: the profile, which leads to Downloads, Sources, and Settings; docs/product/NAVIGATION.md).
 */
@Composable
private fun BoxScope.CompactNavigation(app: AppState) {
    val navigator = app.navigator
    val entry = LocalFocusEntry.current
    val activity by app.activity.collectAsState()
    Row(
        Modifier.align(Alignment.TopStart).fillMaxWidth().padding(top = 12.dp).traversal(Traversal.BEFORE_PAGE)
            // Above the page, gone into by Up; never sideways from the page below it (B-156).
            .focusProperties { onEnter = { if (requestedFocusDirection == FocusDirection.Left || requestedFocusDirection == FocusDirection.Right) cancelFocusChange() } }
            .onFocusChanged { entry?.inTopBar = it.hasFocus }
            .focusGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (navigator.stacked) PageBack(navigator)
        Spacer(Modifier.weight(1f))
        // The page's heading starts beside this row: the sign is the dot alone here, and on Search, whose field runs
        // across this row, it steps aside as the profile entry does (B-005); Sources says it in full.
        if (navigator.current != Destination.Search) ActivityIndicator(activity, app.activeProfile?.id, compact = true)
        // Search has its field across the top; the utility area is a tap away from every other destination, but not
        // from Profiles itself, where it would only lead to the page already shown (B-046). From Downloads, Sources, and
        // Settings, reached from Profiles, it is the way back there, lit as where the viewer is.
        if (showsProfileButton(navigator.current)) ProfileButton(app)
    }
    // While the system keyboard is up, it owns the bottom of the screen: the destinations step aside rather than sit on
    // top of it and cover what is being typed into, or the button that comes after it. Once it is put away they come
    // back, even while the field keeps focus (B-036: they used to stay away, with only the system's Back to recover).
    AnimatedVisibility(!(app.textInputActive && app.systemKeyboardShown), Modifier.align(Alignment.BottomCenter).traversal(Traversal.AFTER_PAGE), enter = fadeIn(Motion.controlsShow.tween()), exit = fadeOut(Motion.controlsHide.tween())) {
        Column(Modifier.padding(bottom = 10.dp), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // With a controller in hand, what its buttons do here, in that controller's own terms.
            // Hidden hints take the bar with them (B-071): an empty bar was still its frosted pill, a small dot on screen.
            // While the Reflux keyboard is open its own hints say what the buttons do (CACHY-005).
            AnimatedVisibility(app.namesButtons && !app.hintsHidden && app.keyboard == null, enter = fadeIn(Motion.inputMorph.tween()), exit = fadeOut(Motion.controlsHide.tween())) {
                val family = app.input.controllerFamily ?: ControllerFamily.GENERIC
                ButtonPrompts(browsePrompts(app, family), family, hold = rememberBackHold(app, family))
            }
            // The bar is as wide as its destinations and no wider: a compact capsule that floats over the page. Four, and a fifth
            // where the profile chose one of its places for it (D-83): a pinned source or library, or Collections.
            val barDestinations = app.barDestinations
            val five = barDestinations.size > PrimaryDestinations.size
            val track = remember { SelectionTrack() }
            // Where focus is shown (a controller, a keyboard), each destination is drawn smaller than the bar, with room
            // between them, so its ring is whole inside the bar and clear of its neighbours (H2 to H4, B-144). A finger
            // sees no ring and keeps the wide targets.
            val rings = LocalLayout.current.roomForFocus
            Row(
                Modifier.align(Alignment.CenterHorizontally).height(NavigationBarHeight).glass(MaterialRole.FLOATING, CircleShape).absorbsPointer()
                    .onFocusChanged { entry?.chrome = SemanticAction.NAVIGATE_UP.takeIf { _ -> it.hasFocus } }
                    // The bar is below the page: it is gone into by Down. Left or Right at the end of a row in the page
                    // (the hero's last button, a page's last column) stays where it is, rather than dropping into the bar
                    // because one of its destinations lies further across (B-156).
                    .focusProperties {
                        onEnter = {
                            if (requestedFocusDirection == FocusDirection.Left || requestedFocusDirection == FocusDirection.Right) cancelFocusChange()
                        }
                    }.focusGroup()
                    .selectableGroup().padding(horizontal = 6.dp)
                    // Where the viewer is: one lit pill, which travels to the destination they go to.
                    .selectionMark(track, navigator.highlighted.takeIf { it in barDestinations }),
                horizontalArrangement = Arrangement.spacedBy(if (rings) (if (five) 12.dp else 16.dp) else 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Icons, with no words beneath them: each still says its name and whether it is where the viewer is.
                barDestinations.forEach { destination ->
                    val here = navigator.highlighted == destination
                    // A white icon in the lit pill. Shape and light, not color alone.
                    androidx.compose.runtime.key(destination) { Box(Modifier.selectionPlace(track, destination)) {
                        IconButton(icon(app, destination), label(app, destination), { app.go(destination) }, size = 44.dp, width = if (rings) 52.dp else if (five) 58.dp else 64.dp, tint = tabColor(here), selected = here, role = Role.Tab, lit = false, compact = rings)
                    } }
                }
            }
        }
    }
}

/**
 * Focus in the navigation rail: the current destination's item, which is where a television's Back and Left land.
 */
internal class RailFocus {
    internal val current = FocusRequester()

    /**
     * How far a television's rail reaches over the page, in pixels, at this moment; null while there is none. What lies under it is not
     * drawn: the rail is solid, and that graphics chip has no time for a fifth of the page that nobody sees (B-200).
     */
    internal var covers: (Density.() -> Float)? by mutableStateOf(null)

    /** Where what has focus is, in the window, asked of the toolkit when a move needs to know. */
    internal val bounds = FocusedBounds()
    internal val focusedBounds: androidx.compose.ui.geometry.Rect? get() = bounds.now()

    /** The row a menu was opened from, until focus is back on it. */
    internal var menuRow: FocusRequester? = null

    internal fun focusCurrent(): Boolean {
        val row = menuRow
        menuRow = null
        if (row != null && runCatching { row.requestFocus() }.getOrDefault(false)) return true
        return runCatching { current.requestFocus() }.getOrDefault(false)
    }

    /** Where focus was in the page when it left for the navigation, and which page that was. */
    private var left: FocusRequester? = null
    private var leftPage: Any? = null

    /** Remembers where focus is in [page], before it leaves for the navigation. */
    internal fun leavingPage(focused: FocusedControl, page: Any?) {
        left = focused.requester
        leftPage = page
    }

    /**
     * Back into [page] where focus was in it; false when that is gone (a closed panel) or was on another page. Another
     * page's item can still be composed for a moment while that page fades out (B-072): focus put there went with it.
     */
    internal fun enterPage(page: Any?): Boolean =
        leftPage == page && runCatching { left?.requestFocus() ?: false }.getOrDefault(false)
}

/**
 * The navigation down the left side (docs/product/NAVIGATION.md, section 3): a compact rail of icons on a phone on its side,
 * a rail with names beneath on a tablet, a sidebar with names beside on a desktop, and on a television a rail of
 * icons that shows their names while it has focus. Entering it lands on the destination the viewer is in.
 */
@Composable
private fun NavigationRail(app: AppState, style: NavigationStyle, focus: RailFocus, modifier: Modifier = Modifier) {
    // Focus Android placed on the rail as a chosen card went with its page is not drawn: the arriving page takes it (B-209).
    androidx.compose.runtime.CompositionLocalProvider(dev.reflux.ui.components.LocalFocusWithheld provides (LocalFocusEntry.current?.unchosen == true)) {
        NavigationRailContent(app, style, focus, modifier)
    }
}

@Composable
private fun NavigationRailContent(app: AppState, style: NavigationStyle, focus: RailFocus, modifier: Modifier = Modifier) {
    val navigator = app.navigator
    val entry = LocalFocusEntry.current
    val television = style == NavigationStyle.TV_RAIL
    val compact = style == NavigationStyle.COMPACT_RAIL
    val track = remember { SelectionTrack() }
    // A phone's rail has one entry for the whole utility area; it is where the viewer is while they are anywhere in it.
    val marked: Any? = navigator.highlighted?.let { if (compact && it in app.utilityDestinations) Destination.Profiles else it }
    var focused by remember { mutableStateOf(false) }
    // A television's rail widens over the page while it has focus, to say what each icon is: focus the viewer gave it, not
    // focus Android placed there as a chosen card went with its page (B-209), which the arriving page takes.
    val open = television && focused && entry?.unchosen != true
    // F-P1: a sidebar the viewer shrank to its icons (Start, or the button at its foot).
    val layout = LocalLayout.current
    val collapsed = style == NavigationStyle.SIDEBAR && layout.navigationCollapsed
    val motion = LocalMotion.current
    // How much of a television's rail shows. It is laid out once, as wide as it is going to be, and stays so until it is shut again:
    // only its edge moves, in the drawing (B-200).
    val openness = animateFloatAsState(if (open) 1f else 0f, motion.railExpand.tween())
    val wide by remember(open) { derivedStateOf { open || openness.value > 0f } }
    val restWidth = layout.navigationWidthDp.dp + LocalSystemBars.current.start
    val shownWidth: Density.() -> Float = remember(restWidth) { { (restWidth + (TV_RAIL_OPEN - layout.navigationWidthDp.dp) * openness.value).toPx() } }
    if (television) DisposableEffect(focus, shownWidth) {
        focus.covers = shownWidth
        onDispose { focus.covers = null }
    }
    // A sidebar's edge is where the page's is, at every frame. How much of it is open decides how much of the names there is.
    val sidebar = style == NavigationStyle.SIDEBAR
    val travel = LocalNavigationTravel.current
    val bars = LocalSystemBars.current
    val width = (if (wide) TV_RAIL_OPEN else layout.navigationWidthDp.dp) + bars.start
    val besideSidebar = LocalBesideSidebar.current
    val unfolded: () -> Float = remember(travel, layout.navigationWidthDp) {
        { ((layout.navigationWidthDp + travel() - NavigationStyle.COLLAPSED_SIDEBAR_DP) / (NavigationStyle.SIDEBAR.widthDp - NavigationStyle.COLLAPSED_SIDEBAR_DP)).coerceIn(0f, 1f) }
    }
    // The place whose menu is open over everything, asked for from its row: a pinned one, or Collections.
    var menuOf by remember { mutableStateOf<Destination?>(null) }
    // Closed by Back or by a choice that leaves its row there, focus comes to that row again, and not to where the viewer is.
    var menuFrom by remember { mutableStateOf<Destination?>(null) }
    val menuReturn = dev.reflux.ui.components.rememberPanelReturn()
    var menuHad by remember { mutableStateOf(false) }
    val closeMenu: (Boolean) -> Unit = { toRow ->
        menuOf = null
        if (toRow) {
            focus.menuRow = menuReturn.requester
            menuReturn.back()
        }
    }
    app.pins.firstOrNull { it.destination == menuOf }?.let { place -> dev.reflux.ui.screens.PinMenu(app, place, closeMenu) }
    if (menuOf == Destination.Collections && Destination.Collections in app.navigationPlaces) dev.reflux.ui.screens.CollectionsMenu(app, closeMenu)
    Box(
        modifier.fillMaxHeight().then(if (sidebar) Modifier.asWideAs(besideSidebar) else Modifier.width(width)).semantics { testTag = NAVIGATION_COLUMN }
            .absorbsPointer()
            .then(if (television) Modifier.graphicsLayer { clip = wide; shape = Between(0f, shownWidth()) } else Modifier)
            .onFocusChanged {
                focused = it.hasFocus
                entry?.chrome = SemanticAction.NAVIGATE_RIGHT.takeIf { _ -> it.hasFocus }
            },
    ) {
        if (!compact) {
            // One solid surface, flat to the window's edge, with a hairline at its right edge (D-67): the same column resting and,
            // on a television, open over the page, where it only reaches further and does not move the page.
            Box(Modifier.matchParentSize().background(RefluxColors.surface))
            Box(
                Modifier.align(Alignment.CenterEnd)
                    .then(if (television) Modifier.graphicsLayer { if (wide) translationX = shownWidth() - (restWidth + TV_RAIL_OPEN - layout.navigationWidthDp.dp).toPx() } else Modifier)
                    .fillMaxHeight().width(1.dp).background(RefluxColors.divider),
            )
        }
        Column(
            Modifier.fillMaxHeight().fillMaxWidth()
                .padding(start = bars.start, top = bars.top, bottom = bars.bottom)
                // A phone on its side keeps its floating card (D-67: the phone is unchanged).
                .then(if (compact) Modifier.padding(start = 8.dp, top = 10.dp, bottom = 10.dp, end = 4.dp).glass(MaterialRole.FLOATING, Shapes.xlarge) else Modifier)
                .focusProperties { onEnter = { focus.focusCurrent() } }
                .focusGroup()
                .selectableGroup()
                .padding(top = if (television) maxOf(28.dp, layout.overscanDp.dp) else if (compact) 12.dp else 22.dp, bottom = (if (television) maxOf(28.dp, layout.overscanDp.dp) else if (compact) 12.dp else 22.dp) - RailRingRoom)
                .padding(horizontal = if (television) 10.dp else if (sidebar) SIDEBAR_INSET else if (compact) 6.dp else RAIL_INSET),
            horizontalAlignment = if (sidebar || wide) Alignment.Start else Alignment.CenterHorizontally,
        ) {
            // Reflux says its own name where there is room to: the lockup on a desktop, the mark alone on a tablet, and
            // on a television the mark, joined by the wordmark while the rail is open. A phone's rail has no room.
            // On a tablet and a desktop it is also the way Home, as a website's name is: the same as choosing Home (the
            // stack back to Home alone, playback and the library untouched). A television's rail is left as it was.
            when (style) {
                // A sidebar's name shrinks it to its icons and widens it again (F-P1, the owner's correction of 2026-11-24): the
                // lockup while it is full, the mark alone while it is shrunk, which is how a pointer or a finger brings it back.
                // It is one drawing: the sidebar's edge passes over the word, and the mark stays on the icons' line (UX-01).
                NavigationStyle.SIDEBAR -> {
                    val height = 22.dp
                    val mark = lockupMarkWidth(height)
                    val whole = height * (dev.reflux.design.BrandMark.LOCKUP_WIDTH / dev.reflux.design.BrandMark.LOCKUP_HEIGHT)
                    BrandToggle(app, collapsed, Modifier.padding(start = SIDEBAR_ICON_INSET + SIDEBAR_ICON / 2 - mark / 2 - 6.dp, top = 2.dp, bottom = 12.dp)) {
                        Box(Modifier.padding(6.dp).asWideAs { (mark + (whole - mark) * unfolded()).roundToPx() }.height(height).clipToBounds()) {
                            RefluxLockup(Modifier.wrapContentWidth(Alignment.Start, unbounded = true), height = height)
                        }
                    }
                }
                // The same height as the mark alone had (44), so the destinations beneath stay where they were.
                NavigationStyle.RAIL -> BrandHome(app, Modifier.padding(bottom = 6.dp)) {
                    RefluxMark(Modifier.padding(6.dp), size = 26.dp)
                }
                NavigationStyle.TV_RAIL -> {
                    val height = 20.dp
                    val mark = lockupMarkWidth(height)
                    val whole = height * (dev.reflux.design.BrandMark.LOCKUP_WIDTH / dev.reflux.design.BrandMark.LOCKUP_HEIGHT)
                    // The rail's edge passes over the word, as over the names beneath it.
                    Box(Modifier.padding(start = if (wide) 10.dp else 0.dp, bottom = 14.dp).width(if (wide) whole else mark).height(height).clipToBounds().graphicsLayer { alpha = 0.62f + 0.38f * openness.value }.clearAndSetSemantics { }) {
                        RefluxLockup(Modifier.wrapContentWidth(Alignment.Start, unbounded = true), height = height)
                    }
                }
                else -> Unit
            }
            val shown = when {
                // Shrunk, each destination keeps its place and its name for a screen reader; only the words go.
                collapsed -> NavigationLabel.HIDDEN
                style == NavigationStyle.SIDEBAR -> NavigationLabel.BESIDE
                style == NavigationStyle.RAIL -> NavigationLabel.BENEATH
                // A television's item stays one focusable thing whether its name shows or not, so focus never
                // drops when the rail widens around it.
                television -> if (wide) NavigationLabel.BESIDE else NavigationLabel.HIDDEN
                else -> NavigationLabel.NONE
            }
            // A phone's rail, on its side, has the height for what its bar holds upright, and one more: its utility area is the
            // one profile entry (docs/product/NAVIGATION.md, section 3). Elsewhere: the library, the places the profile put
            // beside it (its pins and, where shown, Collections, D-83), then the utility area.
            val shownDestinations = if (compact) app.barDestinations + Destination.Profiles else app.navigationDestinations
            // With six pinned places a short window, or a television, has more destinations than height: the list scrolls under
            // Reflux's name, and what has focus is brought into sight (AC-SRC-01-3). Where there is room the utility area keeps the foot.
            // The ring's room at its head is taken from the space under the name, so the destinations keep their places.
            // On a tablet too low for a rail of its places they stand closer, so that the last is not cut by the screen's edge (B-390).
            val close = style == NavigationStyle.RAIL && with(LocalDensity.current) { androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.height.toDp() } -
                bars.top - bars.bottom < RAIL_AROUND + (RAIL_ROW + 6.dp) * shownDestinations.size
            val gap = if (close) 2.dp else if (style == NavigationStyle.SIDEBAR || television) 4.dp else 6.dp
            val scroll = rememberScrollState()
            Box(Modifier.weight(1f).then(if (compact) Modifier else Modifier.goesUnder(scroll)).reachingUp(if (compact) RailRingRoom else RailRingRoom - gap).focusRoom(vertical = FocusRoom - RailRingRoom)) { RailScroll { Column(
                Modifier.fillMaxSize().semantics { testTag = NAVIGATION_RAIL }.verticalScroll(scroll).padding(vertical = FocusRoom)
                    // Where the viewer is: one lit shape with a bar at its leading edge, which travels between destinations.
                    .selectionMark(track, marked, radius = if (compact) null else Radius.MEDIUM.dp, bar = !compact, barAt = ((if (close) RAIL_TOP_CLOSE else RAIL_TOP) + RAIL_ICON / 2).takeIf { style == NavigationStyle.RAIL }),
                verticalArrangement = Arrangement.spacedBy(gap),
                horizontalAlignment = if (sidebar || wide) Alignment.Start else Alignment.CenterHorizontally,
            ) {
            for (destination in shownDestinations) androidx.compose.runtime.key(destination) {
                // The utility area sits apart, at the foot (docs/product/NAVIGATION.md, section 1), beneath a hairline.
                if (!compact && destination == shownDestinations.firstOrNull { it in app.navigationPlaces }) {
                    PlacesHeading("Pinned", if (sidebar) unfolded else ({ openness.value }))
                }
                if (destination == shownDestinations.firstOrNull { it in app.utilityDestinations }) {
                    Spacer(Modifier.weight(1f))
                    if (!compact) Box(Modifier.fillMaxWidth().padding(horizontal = 10.dp).padding(bottom = 4.dp).height(1.dp).background(RefluxColors.divider))
                }
                if (compact && destination == Destination.Profiles) {
                    Box(Modifier.selectionPlace(track, destination)) {
                        CompactProfileEntry(app, if (navigator.highlighted in app.utilityDestinations) Modifier.focusRequester(focus.current) else Modifier)
                    }
                } else {
                    val here = navigator.highlighted == destination
                    val busy = destination == Destination.Downloads && downloading(app)
                    // Once there are several viewers, the profile entry is the viewer: their name, and their initial.
                    val viewer = app.activeProfile?.takeIf { destination == Destination.Profiles && app.profilesShown }
                    val pinned = (destination as? Destination.Pinned)?.let { pin -> app.pins.firstOrNull { it.destination == pin } }
                    NavigationItem(
                        icon(app, destination),
                        viewer?.name ?: label(app, destination),
                        here,
                        shown,
                        busy,
                        (if (here) Modifier.focusRequester(focus.current) else Modifier)
                            .then(if (destination == menuFrom) Modifier.returnsFocus(menuReturn).onFocusChanged {
                                // The viewer moved on from it: it is no longer where focus is to come back to.
                                if (it.isFocused) menuHad = true else if (menuHad && menuOf == null) { menuHad = false; focus.menuRow = null; entry?.afterPanel = null }
                            } else Modifier),
                        Modifier.selectionPlace(track, destination),
                        viewer,
                        close = close,
                        unfolded = if (sidebar) unfolded else null,
                        spoken = pinned?.spokenName(),
                        drawn = pinned?.let { place -> { size, tint -> dev.reflux.ui.screens.PinGlyph(app, place, size, tint, marksAway = true) } },
                        onContext = if (pinned == null && destination != Destination.Collections) null else ({ if (!app.covered) { menuFrom = destination; menuOf = destination } }),
                    ) { app.go(destination) }
                }
            }
            } } }
        }
    }
}

/**
 * Reflux's name at the head of a rail or a sidebar, which goes Home when chosen: a button named "Reflux, Home" for a
 * screen reader, a stop for a keyboard (above Home), and lit when pointed at like the destinations beneath it.
 */
@Composable
private fun BrandHome(app: AppState, modifier: Modifier, mark: @Composable () -> Unit) {
    Pressable(
        { app.go(Destination.Home) },
        modifier.semantics { contentDescription = BRAND_HOME_NAME },
        Shapes.medium,
        lift = 0f,
        actionLabel = "go to Home",
    ) { _, pointed ->
        Box(Modifier.background(States.layer(if (pointed) 0.06f else 0f)).clearAndSetSemantics { }) { mark() }
    }
}

/** What the navigation's Reflux mark is called to a screen reader, and found by in tests. */
internal const val BRAND_HOME_NAME = "Reflux, Home"

/**
 * Reflux's name at the head of a sidebar, which shrinks the sidebar to its icons and widens it again (F-P1): a button named for
 * what it does next, a stop for a keyboard (above Home), lit when pointed at like the destinations beneath it. A controller's
 * Start (≡) does the same; Y only moves focus between the sidebar and the page.
 */
@Composable
private fun BrandToggle(app: AppState, collapsed: Boolean, modifier: Modifier, mark: @Composable () -> Unit) {
    val name = if (collapsed) BRAND_EXPAND_NAME else BRAND_SHRINK_NAME
    // The mark alone does not say it widens the sidebar again: a resting pointer is told, beside it (P2).
    val pointer = remember { dev.reflux.ui.components.HoverState() }
    Pressable(
        { app.toggleNavigationCollapsed() },
        modifier.semantics { contentDescription = name }.followPointer(pointer),
        Shapes.medium,
        lift = 0f,
        actionLabel = if (collapsed) "expand the sidebar" else "shrink the sidebar",
    ) { _, pointed ->
        if (LocalLayout.current.modality == dev.reflux.core.input.InputModality.POINTER) {
            dev.reflux.ui.components.HoverLabel(pointer, if (collapsed) "Expand sidebar" else "Shrink sidebar", beside = collapsed)
        }
        Box(Modifier.background(States.layer(if (pointed) 0.06f else 0f)).clearAndSetSemantics { }) { mark() }
    }
}

/** What a sidebar's Reflux name is called while the sidebar is full, and while it is shrunk (F-P1). */
internal const val BRAND_SHRINK_NAME = "Reflux, shrink sidebar"
internal const val BRAND_EXPAND_NAME = "Reflux, expand sidebar"

/** The utility area's one entry in a phone's rail: named as on the phone held upright, lit while the viewer is anywhere in it. */
@Composable
private fun CompactProfileEntry(app: AppState, modifier: Modifier) {
    val here = app.navigator.highlighted in app.utilityDestinations
    val who = app.activeProfile?.takeIf { app.profilesShown }?.name
    val busy = downloading(app)
    val name = listOfNotNull(who?.let { "Profile, $it" } ?: "Profile and settings", LocalDownloadSign.current.words.takeIf { busy }).joinToString(", ")
    Box {
        IconButton(Icon.PROFILE, name, { app.go(Destination.Profiles) }, modifier, size = 44.dp, tint = tabColor(here), selected = here, role = Role.Tab, lit = false)
        if (busy) BusyDot()
    }
}

/** What lies between two places across, at any height. */
private data class Between(val from: Float, val to: Float) : androidx.compose.ui.graphics.Shape {
    override fun createOutline(size: androidx.compose.ui.geometry.Size, layoutDirection: androidx.compose.ui.unit.LayoutDirection, density: Density) =
        androidx.compose.ui.graphics.Outline.Rectangle(androidx.compose.ui.geometry.Rect(from, 0f, minOf(to, size.width), size.height))
}

/** How wide a television's rail is while it has focus and shows its names. */
private val TV_RAIL_OPEN = 216.dp

/**
 * How wide the longest of the navigation's names is, in dp, drawn beneath a tablet rail's icons at [density]'s text size. The rail
 * is made as wide as that, so no name is cut by the room the layout gave it, whatever the viewer's text size and the places they pinned.
 */
@Composable
private fun railNameWidth(app: AppState, density: Density): Float {
    val measurer = rememberTextMeasurer()
    val names = app.navigationDestinations.map { destination -> app.activeProfile?.takeIf { destination == Destination.Profiles && app.profilesShown }?.name ?: label(app, destination) }
    val style = remember { Typography(1f, FormFactor.TABLET).navigationCompact }
    return remember(names, density, style) {
        names.maxOfOrNull { measurer.measure(it, style, maxLines = 1, softWrap = false, density = density).size.width / density.density } ?: 0f
    }
}

/** Room between the column's edges and what stands in it, a focus ring's reach included: the hairline at its right is never touched. */
private val RAIL_INSET = 12.dp

/** The sidebar's own, wider on each side so that a shrunk sidebar (76 dp) still holds its icons on the centre line. */
private val SIDEBAR_INSET = 14.dp

/** How much of a destination's name the navigation shows: none (an icon button), beneath, beside, or kept hidden in a row that can show it. */
private enum class NavigationLabel { NONE, HIDDEN, BENEATH, BESIDE }

/**
 * One destination in a rail or a sidebar. Where the viewer is, is the navigation's one lit shape and the short bar at
 * its leading edge ([selectionMark]), drawn behind the destinations and travelling between them: shape and light
 * together, so it never rests on a color or a brightness alone. Hover and focus are the active state (a quieter
 * light), which each destination shows itself; focus adds the ring for input that needs one.
 *
 * @param place on the destination's outermost box: where it is, for the mark.
 * @param viewer the profile this entry stands for, shown as its initial in place of the icon.
 */
@Composable
private fun NavigationItem(
    icon: Icon, label: String, selected: Boolean, shown: NavigationLabel, busy: Boolean, modifier: Modifier = Modifier, place: Modifier = Modifier, viewer: Profile? = null,
    /** Its name for a screen reader, where that is more than [label]: what kind of place it is, and whose. */
    spoken: String? = null,
    /** In a rail, closer to its neighbours: there is no height for more. */
    close: Boolean = false,
    /** In a sidebar, how far it is open (0 to 1): its icon keeps its place while the edge passes over the name. */
    unfolded: (() -> Float)? = null,
    /** Drawn in place of [icon], at a size and in a tint: a pinned place's own picture. */
    drawn: (@Composable (Dp, Color) -> Unit)? = null,
    /** Its menu: a right-click, a long touch, X, a remote's Menu, and the button at the end of its row while it is pointed at. */
    onContext: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val sign = LocalDownloadSign.current
    val name = spoken ?: if (busy) sign.named(label) else label
    val moving = busy && sign.running
    if (shown == NavigationLabel.NONE) {
        // An icon alone still names itself to assistive technology and, to a resting pointer, to the eye.
        Box(place) {
            // The focus requester goes on the button itself: a box around it cannot take focus.
            IconButton(if (moving) Icon.DOWNLOADING else icon, name, onClick, modifier, size = 44.dp, iconSize = if (moving) DOWNLOAD_ARROW else null, tint = tabColor(selected), selected = selected, role = Role.Tab, lit = false)
            if (busy) BusyDot()
        }
        return
    }
    val layout = LocalLayout.current
    val television = layout.formFactor == FormFactor.TV
    // A shrunk sidebar's icon names itself to a resting pointer, beside it (P2), as every icon alone does.
    val pointer = remember { dev.reflux.ui.components.HoverState() }
    Pressable(
        onClick,
        place.then(modifier).fillMaxWidth()
            .semantics {
                this.selected = selected
                if (busy) stateDescription = sign.state
                if (spoken != null) contentDescription = spoken else if (shown == NavigationLabel.HIDDEN) contentDescription = label
            }
            .then(if (shown == NavigationLabel.HIDDEN && !television) Modifier.followPointer(pointer) else Modifier),
        Shapes.medium,
        lift = 0f,
        role = Role.Tab,
        onContext = onContext,
        contextLabel = "Options",
    ) { active, pointed ->
        if (shown == NavigationLabel.HIDDEN && !television && layout.modality == dev.reflux.core.input.InputModality.POINTER) dev.reflux.ui.components.HoverLabel(pointer, name, beside = true)
        val tint = tabColor(selected || active)
        val fill by animateColorAsState(States.layer(if (pointed) StateLayers.HOVER else 0f), Motion.focusChange.tween())
        val background = Modifier.background(fill)
        // Its menu's button takes its place at the end of the row, and the name what is left of it: neither lies over the other.
        val offers = onContext != null && active && shown == NavigationLabel.BESIDE
        // A row beside names is a step taller for a controller than for a pointer; the icons alone, with nothing to read, are given more (B-357).
        val row = maxOf(layout.minTargetDp.dp, SIDEBAR_ROW)
        val alone by animateDpAsState(if (layout.sizesFor == dev.reflux.core.input.InputModality.DIRECTIONAL) SIDEBAR_ROW_ALONE else maxOf(row, SIDEBAR_ROW), Motion.inputMorph.tween())
        val tall = if (unfolded == null || television) Modifier else Modifier.atLeast { androidx.compose.ui.unit.lerp(maxOf(alone, row), row, unfolded()) }
        if (shown == NavigationLabel.BESIDE || shown == NavigationLabel.HIDDEN) {
            Row(
                background.fillMaxWidth().heightIn(min = if (television) TV_ROW else if (unfolded != null) 0.dp else maxOf(layout.minTargetDp.dp, 44.dp)).then(tall).padding(start = if (unfolded != null) SIDEBAR_ICON_INSET else 10.dp, end = if (unfolded != null) 0.dp else 10.dp),
                horizontalArrangement = Arrangement.spacedBy(if (unfolded != null) 0.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Alone, without its name, an icon is drawn a little larger: it is all there is to read.
                val alone = if (unfolded == null) Modifier else Modifier.graphicsLayer { (1f + ICON_ALONE * (1f - unfolded())).let { scaleX = it; scaleY = it } }
                Box(alone.size(SIDEBAR_ICON), contentAlignment = Alignment.Center) { if (viewer != null) ProfileMark(viewer, SIDEBAR_ICON, lit = selected) else if (drawn != null) drawn(SIDEBAR_ICON, tint) else NavigationIcon(icon, SIDEBAR_ICON, tint, moving); if (busy) BusyDot() }
                if (unfolded != null) {
                    // On its way in or out the name is there for the eye; what a screen reader hears is the state it is going to.
                    val there by remember(unfolded) { derivedStateOf { unfolded() > 0f } }
                    if (shown == NavigationLabel.BESIDE || there) {
                        Text(
                            label,
                            Modifier.atItsFullWidth(if (offers) SIDEBAR_LABEL - ROW_MENU else SIDEBAR_LABEL).padding(start = 12.dp)
                                .graphicsLayer { alpha = ((unfolded() - LABEL_FADES_BELOW) / (1f - LABEL_FADES_BELOW)).coerceIn(0f, 1f) }
                                .then(if (shown == NavigationLabel.BESIDE) Modifier else Modifier.clearAndSetSemantics { }),
                            style = LocalTypography.current.navigation, color = tint, maxLines = 1,
                        )
                    }
                } else if (shown == NavigationLabel.BESIDE) {
                    Text(label, Modifier.padding(end = if (offers) ROW_MENU - 10.dp else 0.dp), style = if (television) LocalTypography.current.tvLabel else LocalTypography.current.navigation, color = tint, maxLines = 1)
                }
            }
            // Where the menu is: a pointer presses it; with a remote or a controller it says that the row has one (its Menu, or X).
            if (offers) {
                Box(Modifier.align(Alignment.CenterEnd).width(ROW_MENU), contentAlignment = Alignment.Center) {
                    if (television) Icon(Icon.MORE, size = 16.dp, tint = RefluxColors.contentSecondary)
                    else IconButton(Icon.MORE, "Options for $label", onContext!!, Modifier.focusProperties { canFocus = false }.testTag(PIN_OPTIONS), size = 28.dp, iconSize = 16.dp, compact = true, tint = RefluxColors.contentSecondary)
                }
            }
        } else {
            Column(
                background.fillMaxWidth().heightIn(min = if (close) RAIL_ROW_CLOSE else RAIL_ROW).padding(vertical = if (close) RAIL_TOP_CLOSE else RAIL_TOP),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (close) 2.dp else 4.dp, Alignment.CenterVertically),
            ) {
                Box(Modifier.size(RAIL_ICON), contentAlignment = Alignment.Center) { if (viewer != null) ProfileMark(viewer, RAIL_ICON, lit = selected) else if (drawn != null) drawn(RAIL_ICON, tint) else NavigationIcon(icon, RAIL_ICON, tint, moving); if (busy) BusyDot() }
                // The rail is as wide as its longest name at the viewer's text size (railNameWidth), so this is whole.
                Text(label, style = LocalTypography.current.navigationCompact, color = tint, maxLines = 1)
            }
        }
    }
}

/** The button at the end of a pinned row, while a pointer is on it. */
internal const val PIN_OPTIONS = "pin-options"

/**
 * What parts the places the profile pinned from the library's own: their name over them where the navigation shows names, a hairline where
 * it shows icons alone. Both take the same room, so nothing beneath moves as the navigation opens and closes.
 */
@Composable
private fun PlacesHeading(name: String?, unfolded: () -> Float) {
    Box(Modifier.fillMaxWidth().height(if (name == null) 5.dp else 28.dp), contentAlignment = Alignment.CenterStart) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 10.dp).height(1.dp).graphicsLayer { alpha = if (name == null) 1f else 1f - unfolded() }.background(RefluxColors.divider))
        if (name != null) {
            Text(
                name, Modifier.wrapContentWidth(Alignment.Start, unbounded = true).padding(start = 14.dp, top = 8.dp).semantics { heading() }.graphicsLayer { alpha = unfolded() },
                style = LocalTypography.current.captionStrong, color = RefluxColors.contentTertiary, maxLines = 1,
            )
        }
    }
}

/** A sidebar's icon, and how far into its row it starts: in the middle of a shrunk sidebar, and nowhere else in a full one. */
private val SIDEBAR_ICON = 20.dp

/** How much larger an icon is drawn in a sidebar shrunk to its icons, as a share of its size. */
private const val ICON_ALONE = 0.2f

/** A sidebar's row for a pointer or a keyboard, as a desktop application's sidebar has it; a finger gets its own target's height. */
private val SIDEBAR_ROW = 36.dp

/** A controller's row in a sidebar shrunk to its icons. */
private val SIDEBAR_ROW_ALONE = 56.dp

/** At least [height] tall, read as it is laid out: a sidebar that opens grows its rows without composing them again. */
private fun Modifier.atLeast(height: () -> Dp): Modifier = layout { measurable, constraints ->
    val least = height().roundToPx().coerceIn(constraints.minHeight, constraints.maxHeight)
    val placeable = measurable.measure(constraints.copy(minHeight = least))
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

/**
 * The way back at the head of a page. What is drawn is 40 dp in a target of 44 (a finger has its full target, all of it drawn), so that
 * its ring keeps 7 dp to the bar's edges, which are the window's (B-358).
 */
@Composable
private fun PageBack(navigator: Navigator) {
    val touch = LocalLayout.current.sizesFor == dev.reflux.core.input.InputModality.TOUCH
    IconButton(Icon.BACK, "Back", { navigator.back() }, size = 44.dp, glass = true, drawn = if (touch) null else 40.dp)
}
private val SIDEBAR_ICON_INSET = 14.dp

/** A television's row: moved to, not hit, so it is as tall as its name needs and a full navigation stands without scrolling. */
private val TV_ROW = 38.dp

/** The end of a pinned row while its menu can be opened: the round button, with the same room around it on every side. */
private val ROW_MENU = 36.dp

/** The room a full sidebar has for a name: what is left of its 216 dp after its edges, its rows' padding and the icon. */
private val SIDEBAR_LABEL = NavigationStyle.SIDEBAR.widthDp.dp - SIDEBAR_INSET * 2 - SIDEBAR_ICON_INSET - SIDEBAR_ICON - 8.dp

/** Names are gone before the sidebar is half shut, and come when it is half open. */
private const val LABEL_FADES_BELOW = 0.45f

/** Laid out in [room] whatever there is, so that a name is cut off by the edge that passes over it and never shortened or wrapped. */
private fun Modifier.atItsFullWidth(room: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = room.roundToPx()))
    layout(placeable.width.coerceIn(constraints.minWidth, constraints.maxWidth), placeable.height) { placeable.place(0, 0) }
}

@Composable
private fun BoxScope.BusyDot() = DownloadSignMark(LocalDownloadSign.current, DOWNLOAD_RING_SIZE)

/** How long Home is there before a notice says that Reflux was updated: what was opened is seen first. */
private const val UPDATE_TOLD_AFTER_MS = 1_200L

/** Tags the notice on screen, for the tests of its place and its size. */
internal const val NOTICE = "notice"

/** How tall a notice of one line is. */
private val NOTICE_HEIGHT = 48.dp

/** The widest a panel down the side is ([dev.reflux.ui.screens.ChoiceSheet]). */
private val SIDE_PANEL_MOST = 380.dp

/** A rail's icon, over its name, and how far down the row its middle is: the mark of where the viewer is stands beside it, clear of the name. */
private val RAIL_ICON = 22.dp
private val RAIL_TOP = 8.dp
private val RAIL_ROW = 56.dp
private val RAIL_ROW_CLOSE = 48.dp
private val RAIL_TOP_CLOSE = 4.dp

/** What a tablet's rail needs besides its entries: its own margins, Reflux's mark over them, and the line before the utility area. */
private val RAIL_AROUND = 110.dp

/** The ring of what is on its way, a little larger than the icon it takes the place of, and the arrow in it. */
private val DOWNLOAD_RING_SIZE = 26.dp
private val DOWNLOAD_ARROW = DOWNLOAD_RING_SIZE * dev.reflux.ui.components.ARROW_IN_RING

/** An entry's icon; while something is on its way ([moving]), the arrow alone, which the ring round it leaves room for. */
@Composable
private fun NavigationIcon(icon: Icon, size: Dp, tint: Color, moving: Boolean) =
    dev.reflux.ui.components.IconSwap(if (moving) Icon.DOWNLOADING else icon, size = if (moving) DOWNLOAD_ARROW else size, tint = tint)

/** Whether the navigation has anything to say of downloading: something on its way, or a copy that did not finish (DOWN-02). */
@Composable
private fun downloading(app: AppState): Boolean = LocalDownloadSign.current.shown

/**
 * The top of a page beside a rail: the way back where the page was reached from somewhere (a remote has its own
 * Back), a quiet sign of the library being updated, and, with a controller in hand, what its buttons do.
 */
@Composable
private fun PageBar(app: AppState, modifier: Modifier = Modifier) {
    val navigator = app.navigator
    val layout = LocalLayout.current
    val entry = LocalFocusEntry.current
    val activity by app.activity.collectAsState()
    Row(
        modifier.fillMaxWidth().height(PageBarHeight).padding(horizontal = layout.safeMarginDp.dp.coerceAtMost(24.dp))
            .onFocusChanged { entry?.inTopBar = it.hasFocus }.focusGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (navigator.stacked && layout.formFactor != FormFactor.TV) {
            PageBack(navigator)
        }
        Spacer(Modifier.weight(1f))
        // Hidden hints take the bar with them (B-071).
        // While the Reflux keyboard is open its own hints say what the buttons do (CACHY-005).
        AnimatedVisibility(visible = app.namesButtons && !app.hintsHidden && app.keyboard == null, enter = fadeIn(Motion.inputMorph.tween()), exit = fadeOut(Motion.controlsHide.tween())) {
            val family = app.input.controllerFamily ?: ControllerFamily.GENERIC
            ButtonPrompts(browsePrompts(app, family), family, Modifier.padding(end = 14.dp), hold = rememberBackHold(app, family))
        }
        // A television's pages start inside this bar, under it: there the sign is the dot alone (B-005).
        ActivityIndicator(activity, app.activeProfile?.id, compact = layout.formFactor == FormFactor.TV)
    }
}

/** How far the mini-player's dock sits from the window's bottom corner, where the navigation runs down the side. */
internal val DockMargin = 24.dp

/** The space between the phone's top-corner buttons (Downloads, Sources). */
internal val TopActionGap = 14.dp

/**
 * The utility area on a phone held upright: one entry at the top right, the profile, which leads to who is
 * watching, Downloads, Sources, and Settings (docs/product/NAVIGATION.md, section 1). While something is being downloaded a
 * small dot says so; it does not move.
 */
@Composable
private fun ProfileButton(app: AppState) {
    val busy = downloading(app)
    val here = app.navigator.section in app.utilityDestinations
    val who = app.activeProfile?.takeIf { app.profilesShown }?.name
    val name = listOfNotNull(who?.let { "Profile, $it" } ?: "Profile and settings", LocalDownloadSign.current.words.takeIf { busy }).joinToString(", ")
    Box {
        Pressable(
            { app.go(Destination.Profiles) },
            Modifier.semantics { contentDescription = name; selected = here },
            CircleShape,
            lift = 0.4f,
            role = Role.Tab,
        ) { _, _ ->
            Box(Modifier.size(44.dp).glass(MaterialRole.FLOATING, CircleShape), contentAlignment = Alignment.Center) {
                // With several viewers the button is the viewer, as an account's avatar is: their mark fills the circle (D-83's review of
                // the profile entry); with one, the person glyph says "profile and settings".
                if (who != null) ProfileMark(app.activeProfile, 36.dp, lit = here) else Icon(Icon.PROFILE, size = 22.dp, tint = tabColor(here))
            }
        }
        if (busy) DownloadSignMark(LocalDownloadSign.current, 50.dp)
    }
}

/**
 * Whether a phone's top row carries the profile entry on [destination] (B-046): on a destination's own page, except
 * Search (its field runs across the row) and Profiles (the entry would lead to itself).
 */
internal fun showsProfileButton(destination: Destination): Boolean =
    destination is Destination.Section && destination != Destination.Search && destination != Destination.Profiles

/**
 * B-052: where holding Back closes the mini-player, its prompt is marked as one to hold, and its ring fills while Back is
 * held, over exactly the time it takes ([dev.reflux.ui.state.BACK_HOLD_MS]); let go, it empties at once.
 */
@Composable
internal fun rememberBackHold(app: AppState, family: ControllerFamily): dev.reflux.ui.components.HoldPrompt? {
    val progress = dev.reflux.ui.player.rememberBackHoldProgress(app)
    if (!app.backWaitsForRelease || app.hintsHidden) return null
    return dev.reflux.ui.components.HoldPrompt(InputMapping.cancelButton(family), progress)
}

/**
 * What a controller's buttons do while browsing, said only where each is available now (B-039, B-012; the mapping and
 * its conflict matrix are in docs/product/INPUT_MODEL.md, "Controller mapping"). Y goes to the navigation and back; Start
 * shrinks the sidebar and is named where there is one (where there is none it opens Sources, and says nothing); X is Quick View.
 */
internal fun browsePrompts(app: AppState, family: ControllerFamily): List<Pair<GamepadButton, String>> =
    // B-055: hidden, nothing is shown, LT's own hint included (the owner's walk, 2026-11-20); LT brings them back.
    // While the Reflux keyboard is open its buttons are the keyboard's, which says them itself (CACHY-005).
    if (app.hintsHidden || app.keyboard != null) emptyList() else allBrowsePrompts(app, family) + (GamepadButton.TRIGGER_LEFT to "Hide hints")

private fun allBrowsePrompts(app: AppState, family: ControllerFamily): List<Pair<GamepadButton, String>> = listOfNotNull(
    InputMapping.confirmButton(family) to "Select",
    when {
        app.offlineOpen -> InputMapping.cancelButton(family) to "Close"
        // B-052: with the mini-player up, holding B is one of the two ways to close it (RT, below, is the other).
        app.backWaitsForRelease -> InputMapping.cancelButton(family) to if (app.navigator.canGoBack) "Back · hold to close player" else "Hold to close player"
        app.navigator.canGoBack -> InputMapping.cancelButton(family) to "Back"
        else -> null
    },
    (GamepadButton.FACE_NORTH to "Sidebar").takeIf { app.toggleNavigation != null && app.folderPicker == null && !app.offlineOpen },
    // F-P1: Start (≡) shrinks the sidebar to its icons and back.
    (GamepadButton.START to if (app.navigationCollapsed) dev.reflux.ui.components.HINT_EXPAND else dev.reflux.ui.components.HINT_SHRINK).takeIf { app.navigationCollapsible && app.folderPicker == null && !app.offlineOpen },
    // With the mini-player up, the right stick's press brings back the full player, and RT closes it (B-052; so does holding Back).
    (GamepadButton.STICK_RIGHT to "Full player").takeIf { app.miniPlayerExpands },
    (GamepadButton.TRIGGER_RIGHT to "Close player").takeIf { app.docked != null && app.watching == null },
)

/** Where the user is shows as white against grey: the navigation never takes a color. */
private fun tabColor(selected: Boolean): Color = if (selected) RefluxColors.contentPrimary else RefluxColors.contentSecondary

/**
 * A quiet sign that the library is being updated; it never blocks anything, and never covers anything (B-005). Where
 * the top of the page has a bar of its own for it (beside a rail or a sidebar) it says what is happening, in at most
 * [ActivityLabelWidth]; where the page's own heading or search field starts beside it (a phone's top row, a
 * television), it is the dot alone, in its fixed place, and says it to a screen reader. What each source is doing is
 * said in full on Sources.
 */
@Composable
private fun ActivityIndicator(activity: PipelineActivity, viewer: ProfileId?, compact: Boolean = false) {
    // One thing that happens has one sign (UX-23): while the page shows its own (a pull, a library being built, a first load),
    // this one is not there; and nothing that is over at once has one.
    val label = activityLabel(activity, viewer).takeIf { LocalMovingSigns.current.onPage == 0 }
    var lasting by remember { mutableStateOf(false) }
    LaunchedEffect(label != null) {
        lasting = false
        if (label != null) {
            delay(SIGN_DELAY_MS)
            lasting = true
        }
    }
    AnimatedContent(
        targetState = label.takeIf { lasting },
        transitionSpec = { fadeIn(Motion.controlsShow.tween()) togetherWith fadeOut(Motion.controlsHide.tween()) },
    ) { label ->
        if (label != null) {
            if (compact) {
                // Where there is no room for its words, a small turning arc, the usual sign of work going on, rather than
                // a dot that said nothing of what it was (B-047). Its words are said to a screen reader, and on Sources.
                Box(Modifier.size(24.dp).semantics { contentDescription = label }.testTag("activity:$label"), contentAlignment = Alignment.Center) {
                    WorkingArc(Modifier.size(14.dp))
                }
            } else {
                Row(Modifier.padding(end = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(6.dp).background(RefluxColors.contentSecondary, CircleShape))
                    Text(label, Modifier.widthIn(max = ActivityLabelWidth), style = LocalTypography.current.caption, color = RefluxColors.contentSecondary, maxLines = 1)
                }
            }
        }
    }
}

/** Nothing that is over sooner than this has a sign. */
private const val SIGN_DELAY_MS = 400L

/** The most room the library's sign takes in a page's top bar: a long source name is cut short, never spread over the bar. */
internal val ActivityLabelWidth = 260.dp

/** What a page is called when it arrives, for a screen reader; a work's or a source's page says its own name. */
private fun accessibleTitle(destination: Destination): String? = when (destination) {
    Destination.Home -> "Home"
    Destination.Movies -> "Movies"
    Destination.Shows -> "TV Shows"
    Destination.Collections -> "Collections"
    is Destination.Collection -> null
    Destination.Search -> "Search"
    is Destination.Listing -> destination.title
    Destination.Downloads -> "Downloads"
    Destination.Sources -> "Sources"
    Destination.Settings -> "Settings"
    is Destination.SettingsPage -> destination.category.title
    Destination.Profiles -> "Profiles"
    Destination.AddSource -> "Add media"
    is Destination.Connect -> "Connect"
    is Destination.SourceLibrary -> null
    is Destination.Pinned -> null
    is Destination.Languages -> if (destination.subtitles) "Subtitle languages" else "Audio languages"
    Destination.ReleaseNotes -> "What's new"
    Destination.Notices -> "Third-party software"
    Destination.Credits -> "Credits and technology"
    is Destination.Notice -> destination.name
    Destination.HomeLayout -> "Home"
    Destination.NavigationLayout -> "Navigation"
    Destination.WhatsNew -> "New in your library"
    is Destination.Details -> null
    is Destination.Identify -> "Identify"
}

/** What the library's sign says to [viewer]: never the name of another profile's account (PROF-09). */
internal fun activityLabel(activity: PipelineActivity, viewer: ProfileId?): String? = when (activity) {
    PipelineActivity.Idle -> null
    is PipelineActivity.Scanning -> if (activity.owner == null || activity.owner == viewer) "Scanning ${activity.sourceName}" else "Updating the library"
    // What follows a reading has no sign of its own: titles and pictures arrive where they belong (UX-23).
    PipelineActivity.Probing, PipelineActivity.FetchingMetadata, PipelineActivity.FetchingArtwork -> null
}
