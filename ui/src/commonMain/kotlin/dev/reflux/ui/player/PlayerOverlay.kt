package dev.reflux.ui.player

import dev.reflux.ui.components.FocusGlowReach
import dev.reflux.ui.components.focusRoom
import dev.reflux.ui.components.FocusRingReach
import dev.reflux.ui.components.FocusRoom
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import dev.reflux.ui.theme.States
import dev.reflux.ui.theme.TABULAR_FIGURES
import dev.reflux.ui.theme.Shapes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import dev.reflux.ui.state.LocalNowMs
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputMapping
import dev.reflux.core.input.InputModality
import dev.reflux.core.input.SemanticAction
import dev.reflux.core.model.Episode
import dev.reflux.core.playback.PlayerState
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.playback.SkipSegment
import dev.reflux.core.playback.SkipSegments
import dev.reflux.design.FormFactor
import dev.reflux.design.LayoutProfile
import dev.reflux.design.PlayerChrome
import dev.reflux.design.PlayerChromeSpec
import dev.reflux.design.PlayerChromeTier
import dev.reflux.design.MaterialRole
import dev.reflux.design.Materials
import dev.reflux.design.Motion
import dev.reflux.ui.RefluxTheme
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonPrompts
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.IconButton
import dev.reflux.ui.components.heading
import dev.reflux.ui.components.LocalAccessibility
import dev.reflux.ui.components.Pressable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import dev.reflux.ui.components.Slider
import dev.reflux.ui.components.SliderStyle
import dev.reflux.ui.state.FullscreenMode
import dev.reflux.ui.components.Tab
import dev.reflux.ui.components.absorbsPointer
import dev.reflux.ui.components.announces
import dev.reflux.ui.components.pane
import dev.reflux.ui.components.traversal
import dev.reflux.ui.components.Traversal
import dev.reflux.ui.screens.moveToItem
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Formatting
import dev.reflux.ui.state.MenuOption
import dev.reflux.ui.state.PlaybackError
import dev.reflux.ui.state.PlaybackSession
import dev.reflux.ui.state.PlayerMenu
import dev.reflux.ui.state.SeekJump
import dev.reflux.ui.state.UpNext
import dev.reflux.ui.theme.LocalLayout
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.glass
import dev.reflux.ui.theme.toColor
import dev.reflux.ui.theme.tween
import dev.reflux.ui.trackPointer
import kotlinx.coroutines.delay
import kotlin.math.ceil

/** The video cannot be sampled for blur, so player glass is a denser tint of the same material. */
internal val playerTint = Materials.spec(MaterialRole.FLOATING).tint.toColor().copy(alpha = 0.72f)

/**
 * The player's controls, drawn over the platform's video surface. The picture is the interface and the controls are
 * temporary: a title and the way out, a light transport, and one row with the timeline and the actions, which leave
 * after a pause while the video plays. Chapters, tracks, and speed are one step deeper, in lists that work the same
 * with a pointer, a keyboard, or a controller.
 *
 * What is drawn is one derived value, [chrome], and nothing else decides it (docs/engineering/PLAYER-SPEC.md, section
 * 7): the player's state and the viewer's last doing go in, one deadline is waited for, and each [ChromeMode] has the
 * layers it may draw. While opening it is the Reflux loader and the way out; a wait for data once playing puts the loader
 * beside whatever is up, and takes nothing away ([waits]).
 *
 * The background stays transparent so the shell's video shows through.
 *
 * @param hiddenCursor the pointer icon to use while the controls are hidden, where the platform has one.
 * @param safe keeps what is read and pressed clear of a cutout and the system's bars. The shade behind it and the gestures reach the
 * window's edges, as the picture does (B-378).
 */
@Composable
fun PlayerOverlay(app: AppState, session: PlaybackSession, modifier: Modifier = Modifier, hiddenCursor: PointerIcon? = null, safe: Modifier = Modifier) {
    RefluxTheme(app, modifier) {
        val state by session.state.collectAsState()
        val layout = LocalLayout.current
        val screenReader = LocalAccessibility.current.screenReader
        // Someone who asked the system for longer to act gets it here too.
        val patience = LocalAccessibilityManager.current?.calculateRecommendedTimeoutMillis(
            Motion.CONTROLS_AUTO_HIDE_MS, containsIcons = true, containsText = true, containsControls = true,
        ) ?: Motion.CONTROLS_AUTO_HIDE_MS

        // What the chrome depends on: facts of the playback, and what the viewer did last.
        var revealedUntil by remember { mutableLongStateOf(0L) }
        var dismissed by remember { mutableStateOf(false) }
        val nowMs = LocalNowMs.current
        var now by remember { mutableLongStateOf(nowMs()) }
        var bufferingSince by remember { mutableStateOf<Long?>(null) }
        // The controls were up during this wait for data, so they stay for it.
        var keptForWait by remember { mutableStateOf(false) }
        // They were up when a hold for double speed began.
        var keptForHold by remember { mutableStateOf(false) }
        var opening by remember { mutableStateOf(false) }
        var scrubbing by remember { mutableStateOf(false) }
        var focusInside by remember { mutableStateOf(false) }
        val hover = remember { MutableInteractionSource() }
        val pointerOver by hover.collectIsHoveredAsState()
        var shownAtPress by remember { mutableStateOf(true) }
        var lastPointerMs by remember { mutableLongStateOf(LONG_AGO) }
        var pressedMs by remember { mutableLongStateOf(LONG_AGO) }

        // Any interaction reveals the controls for the viewer's patience, and gives back what a touch put away.
        LaunchedEffect(session.interactions, patience) {
            now = nowMs()
            revealedUntil = now + patience
            dismissed = false
        }
        LaunchedEffect(state.status) {
            bufferingSince = if (state.status == PlayerStatus.BUFFERING) bufferingSince ?: nowMs() else null
            // The controls are shown once when an opening ends, so the viewer sees what they have.
            if (state.status == PlayerStatus.LOADING) {
                opening = true
            } else if (opening) {
                opening = false
                now = nowMs()
                revealedUntil = now + patience
                dismissed = false
            }
        }

        val facts = ChromeFacts(session.presentation, state.status, bufferingSince, session.error != null, session.upNext != null, app.systemTransition)
        val pins = buildSet {
            if (state.status == PlayerStatus.PAUSED) add(Pin.PAUSED)
            if (session.menu != null) add(Pin.MENU)
            // A screen reader finds controls by reading them: controls that left could never be found again, since the
            // movement that brings them back is not something it makes.
            if (screenReader) add(Pin.SCREEN_READER)
            if (focusInside && layout.showsFocus) add(Pin.FOCUS_IN_CONTROLS)
            if (pointerOver) add(Pin.POINTER_OVER_CONTROLS)
            if (scrubbing) add(Pin.SCRUBBING)
            if (session.volumePanelOpen) add(Pin.VOLUME_PANEL)
            if (keptForWait) add(Pin.WAITING)
            if (keptForHold) add(Pin.HOLDING)
        }
        // Each hold shows its timeline anew. A screen reader has no other way to find out what is going on: for it the timeline stays.
        val boostShownUntil = remember(session.boosted, screenReader) { if (session.boosted && !screenReader) nowMs() + Motion.HOLD_SHOWN_MS else Long.MAX_VALUE }
        val hold = ChromeHold(revealedUntil, pins, dismissed, session.boosted, boostShownUntil, seeking = session.seekJump != null, seekHeld = session.seekPreview != null)
        // The one timer: the next moment the chrome changes by itself, and nothing else is waited for.
        LaunchedEffect(facts, hold) {
            now = nowMs()
            while (true) {
                val at = nextChange(facts, hold, now) ?: break
                delay((at - now).coerceAtLeast(0) + 1)
                now = nowMs()
            }
        }
        val mode = chrome(facts, hold, now)
        // What the pointer handlers below ask: the mode as it is at the moment of the press, not as it was when they started.
        val currentMode by rememberUpdatedState(mode)
        val layers = mode.layers()
        val waiting = waits(facts, hold, now)
        SideEffect { session.controlsShown = mode == ChromeMode.SHOWN }
        // Controls that are up when the data runs out, or that the viewer brings up meanwhile, stay until it is back, and then for
        // as long as after anything the viewer does.
        LaunchedEffect(state.status == PlayerStatus.BUFFERING, mode == ChromeMode.SHOWN) {
            if (state.status == PlayerStatus.BUFFERING) {
                if (mode == ChromeMode.SHOWN) keptForWait = true
            } else if (keptForWait) {
                now = nowMs()
                revealedUntil = maxOf(revealedUntil, now + patience)
                keptForWait = false
            }
        }
        // What a hold for double speed put away is there again when it ends, whatever held it, and for as long as after anything else.
        var modeBefore by remember { mutableStateOf(mode) }
        LaunchedEffect(session.boosted) {
            if (session.boosted) {
                keptForHold = modeBefore == ChromeMode.SHOWN
            } else if (keptForHold) {
                now = nowMs()
                revealedUntil = maxOf(revealedUntil, now + patience)
                keptForHold = false
            }
        }
        SideEffect { if (!session.boosted) modeBefore = mode }
        // A list left open under a wait would be open and not drawn; the volume's level goes with the controls.
        LaunchedEffect(mode) {
            if (mode == ChromeMode.LOADING) session.closeMenu()
            if (mode != ChromeMode.SHOWN) session.closeVolumePanel()
        }

        // A change of the volume (B-207): with the controls up the level opens beside the speaker and they are kept; with them away it is
        // the upright bar at the right that shows it, once, until a moment after the last change. It never brings the controls up.
        val hasVolume = PlayerControls.offersVolume(layout.formFactor, app.platform.systemVolume)
        var indicatorOn by remember { mutableStateOf(false) }
        // A finger on the volume (PLAY-20), and the moment its level stays after it is lifted.
        var onVolume by remember { mutableStateOf(false) }
        var dragLevel by remember { mutableStateOf(false) }
        LaunchedEffect(onVolume) {
            if (onVolume) dragLevel = true else {
                delay(VOLUME_DRAG_REST_MS)
                dragLevel = false
            }
        }
        var volumeSeen by remember { mutableIntStateOf(session.volumeNudge) }
        val nudge = session.volumeNudge
        LaunchedEffect(nudge, hasVolume) {
            if (nudge == volumeSeen) return@LaunchedEffect
            volumeSeen = nudge
            if (!hasVolume) return@LaunchedEffect
            if (currentMode == ChromeMode.SHOWN) {
                now = nowMs()
                revealedUntil = now + patience
                dismissed = false
            }
            indicatorOn = true
            delay(VOLUME_INDICATOR_REST_MS)
            indicatorOn = false
        }

        // Where the device's own keys do the volume there is no level in the controls, and a controller's step has no sign of the system's:
        // the bar shows it, whether or not the controls are up (B-316). A list of its own shows the level itself.
        var stepShown by remember { mutableStateOf(false) }
        var stepsSeen by remember { mutableIntStateOf(session.volumeStepsHere) }
        val steps = session.volumeStepsHere
        LaunchedEffect(steps, hasVolume) {
            if (steps == stepsSeen) return@LaunchedEffect
            stepsSeen = steps
            if (hasVolume || session.menu != null) return@LaunchedEffect
            stepShown = true
            delay(VOLUME_INDICATOR_REST_MS)
            stepShown = false
        }

        BoxWithConstraints(
            Modifier.fillMaxSize()
                // Said as the player opens, and when it moves on to the next episode; the page behind has gone.
                .pane(if (session.title.isEmpty()) "Player" else "Playing ${session.title}")
                .trackPointer(app)
                .pointerInput(session) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.type != PointerEventType.Move && event.type != PointerEventType.Press && event.type != PointerEventType.Enter) continue
                            // Pointer movement is continuous; a few reports a second are enough to keep controls up.
                            val at = event.changes.firstOrNull()?.uptimeMillis ?: continue
                            if (event.type == PointerEventType.Press) {
                                pressedMs = at
                                shownAtPress = currentMode == ChromeMode.SHOWN
                            }
                            // Held for double speed, the picture is all there is to see. And what a finger, or a button, that has
                            // just come down is for is not known yet: controls that are away wait for the tap.
                            if (session.boosted) continue
                            val pressed = event.type == PointerEventType.Press || event.changes.any { it.pressed }
                            if (pressed && currentMode != ChromeMode.SHOWN) continue
                            if (at - lastPointerMs >= POINTER_REPORT_MS || event.type == PointerEventType.Press) {
                                lastPointerMs = at
                                session.touch()
                            }
                        }
                    }
                }
                .pointerInput(session) {
                    // The wheel is the volume, unless a list under the pointer used it to scroll.
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val change = event.changes.firstOrNull() ?: continue
                            if (event.type != PointerEventType.Scroll || change.isConsumed || change.scrollDelta.y == 0f) continue
                            session.handle(if (change.scrollDelta.y < 0f) SemanticAction.VOLUME_UP else SemanticAction.VOLUME_DOWN)
                            change.consume()
                        }
                    }
                }
                .pointerInput(session) {
                    var lastTapMs = LONG_AGO
                    detectTapGestures { position ->
                        val at = pressedMs
                        val again = at - lastTapMs <= DOUBLE_CLICK_MS
                        if (session.menu != null) {
                            session.closeMenu()
                        } else if (session.volumePanelOpen) {
                            // The level a finger opened: a press anywhere else puts it away and does nothing more.
                            session.closeVolumePanel()
                        } else if (session.error != null) {
                            // Only the failure's own buttons act.
                        } else if (app.input.modality == InputModality.TOUCH) {
                            // A finger covers what it taps: a tap shows the controls or puts them away, and
                            // a second tap on a side of the picture skips back or ahead.
                            val side = position.x / size.width
                            when {
                                again && side < 1f / 3 -> session.handle(SemanticAction.SEEK_BACKWARD)
                                again && side > 2f / 3 -> session.handle(SemanticAction.SEEK_FORWARD)
                                // A screen reader's controls stay, whatever brushes the screen.
                                shownAtPress && !app.platform.accessibility.screenReader -> {
                                    now = nowMs()
                                    revealedUntil = 0L
                                    dismissed = true
                                }
                                else -> session.touch()
                            }
                        } else {
                            // Click toggles playback at once; a second click soon after also toggles fullscreen.
                            session.handle(SemanticAction.PLAY_PAUSE)
                            if (again) session.handle(SemanticAction.FULLSCREEN)
                        }
                        lastTapMs = at
                    }
                }
                .pictureGestures(
                    session,
                    changesVolume = { app.platform.systemVolume && session.reachesSystemVolume && layout.formFactor != FormFactor.TV && session.menu == null && session.error == null },
                    onVolume = { onVolume = it },
                )
                .then(if (mode.bare && hiddenCursor != null) Modifier.pointerHoverIcon(hiddenCursor) else Modifier),
        ) {
            val error = session.error
            val windowHeight = maxHeight
            // How large the controls are for the room this window gives them (a desktop's; a handheld's and a television's stay as they are).
            val chrome = chromeOf(app, layout, maxWidth.value, maxHeight.value)
            // Subtitles move above the bar while it shows, rather than being read through it.
            var bar by remember { mutableFloatStateOf(0f) }
            val clearance = if (layers.timeline) bar else 0f
            LaunchedEffect(clearance) { session.keepSubtitlesClear(clearance) }

            // The controls fade in and out as one layer. A change of mode (a wait begins, the episode ends) is at once, so
            // nothing of the last mode is left drawn beside the next.
            val fading = mode.bare
            val alpha by animateFloatAsState(
                if (mode.bare || mode == ChromeMode.NONE) 0f else 1f,
                if (mode.bare) Motion.controlsHide.tween() else Motion.controlsShow.tween(),
            )
            // What fades is what was there: the controls, or the timeline alone.
            var last by remember { mutableStateOf(ChromeMode.SHOWN) }
            SideEffect { if (!mode.bare && mode != ChromeMode.NONE) last = mode }
            // Controls come at once to whoever asks for them. After a long hold nobody did: they fade in over the picture that was bare.
            var returning by remember { mutableStateOf(false) }
            SideEffect { if (mode == ChromeMode.HELD) returning = true else if (mode != ChromeMode.SHOWN || alpha > 0.99f) returning = false }
            val drawn = if (fading && alpha > 0.01f && last.layers().timeline) last else mode
            // A back gesture on its way: the controls go first, and the picture, which the shell shrinks, is what is left.
            val preview = app.backPreview?.let { 1f - minOf(1f, it / 0.4f) } ?: 1f
            // Beneath the controls, which stay in reach: where they have the middle of the picture it is just above them.
            if (layers.loader || waiting) {
                val aside = waiting && mode == ChromeMode.SHOWN && session.menu == null && PlayerControls.transportOf(layout.formFactor, layout.sizesFor) == Transport.CENTRE
                Box(Modifier.fillMaxSize().then(safe)) { Spinner(Modifier.align(Alignment.Center).then(if (aside) Modifier.offset(y = -(if (layout.formFactor == FormFactor.PHONE) 84.dp else 104.dp)) else Modifier).cutsVideo()) }
            }
            if (!drawn.bare && drawn != ChromeMode.NONE) {
                Box(Modifier.fillMaxSize().graphicsLayer { this.alpha = (if (fading || returning) alpha else 1f) * preview }.onFocusChanged { focusInside = it.hasFocus }) {
                    Controls(app, session, state, drawn, hover, chrome, safe, volumeChanging = hasVolume && indicatorOn, { scrubbing = it }) { bar = it }
                }
            }
            // Said as it happens, from a node that was already here.
            Box(Modifier.announces(if (waiting) "Buffering" else if (layers.loader) "Loading ${session.title}" else null))

            Box(Modifier.fillMaxSize().then(safe)) {
            // The volume, where the controls are away: at the right, with no surface of its own. It leaves at once when
            // the controls come (its layer is not there in any other mode), and while the overlay is open the button shows it.
            if (hasVolume && layers.volume) {
                val reading = session.volumeReading(state)
                val visible = indicatorOn && !session.volumePanelOpen
                // Said as it changes, from a node that was already here.
                Box(Modifier.announces(if (visible) reading.announcement() else null))
                AnimatedVisibility(
                    visible = visible,
                    modifier = Modifier.align(Alignment.BottomEnd)
                        .padding(end = (layout.safeMarginDp + 28f).dp, bottom = volumeIndicatorLift(windowHeight, app.subtitleStyle)),
                    enter = fadeIn(Motion.controlsShow.tween()),
                    exit = fadeOut(Motion.controlsHide.tween()),
                ) {
                    VolumeIndicator(reading, Modifier.testTag(VOLUME_INDICATOR))
                }
            }

            // The volume under a finger, or a controller's step on such a device, whether or not the controls are up.
            if ((dragLevel || stepShown && session.menu == null) && (mode == ChromeMode.SHOWN || mode.bare)) {
                val reading = session.volumeReading(state)
                Box(Modifier.announces(reading.announcement()))
                VolumeIndicator(
                    reading,
                    Modifier.align(Alignment.BottomEnd)
                        .padding(end = (layout.safeMarginDp + 28f).dp, bottom = volumeIndicatorLift(windowHeight, app.subtitleStyle))
                        .testTag(VOLUME_DRAG),
                )
            }
            // Kept off the screen's edges where the window is narrower than the notice can be.
            Box(Modifier.align(Alignment.TopCenter).padding(top = 28.dp).padding(horizontal = layout.safeMarginDp.dp).announces(app.notice)) {
                AnimatedVisibility(
                    visible = app.notice != null,
                    enter = fadeIn(Motion.controlsShow.tween()),
                    exit = fadeOut(Motion.controlsHide.tween()),
                ) {
                    // The page's own notice is beneath the video, so what is said while playing is said here.
                    var shown by remember { mutableStateOf("") }
                    app.notice?.let { shown = it }
                    Box(Modifier.cutsVideo().widthIn(max = 560.dp).glass(MaterialRole.MODAL, CircleShape, tint = playerTint.copy(alpha = 0.92f)).absorbsPointer().padding(horizontal = 22.dp, vertical = 12.dp)) {
                        Text(shown, style = LocalTypography.current.bodyStrong, maxLines = 2)
                    }
                }
            }

            // Above the bar, however tall its two rows are at this size, and ending where the bar ends.
            val lift = if (mode == ChromeMode.SHOWN) maxOf(chrome.cornerLiftDp.dp, windowHeight * bar + 8.dp) else 40.dp
            val corner = Modifier.align(Alignment.BottomEnd).padding(end = if (mode == ChromeMode.SHOWN) chrome.margin(layout) else layout.safeMarginDp.dp, bottom = lift)
            val prompt = session.upNext
            val segment = session.skippable(state)
            when {
                layers.failure && error != null -> Failure(session, error, Modifier.align(Alignment.Center).padding(horizontal = layout.safeMarginDp.dp).cutsVideo())
                layers.upNext && prompt != null -> UpNextCard(session, prompt, corner.cutsVideo())
                // With a remote, up is what takes the offer; the arrow says so. The level at the side has its place for as long as it shows.
                layers.skipOffer && segment != null && session.menu == null && !dragLevel && !stepShown ->
                    Button(skipLabel(segment), { session.skip(segment) }, corner.cutsVideo(), icon = Icon.CHEVRON_UP.takeIf { session.upTakesTheOffer }, style = ButtonStyle.PRIMARY)
            }
            }
        }
    }
}

internal const val BOOST_SIGN = "boost-sign"

/** How long the level at the side stays once the finger is lifted. */
private const val VOLUME_DRAG_REST_MS = 700L

/** Whether Play/Pause would pause: playback that is waiting for data or for a seek still wants to run. */
private val PlayerState.pauses: Boolean get() = status == PlayerStatus.PLAYING || status == PlayerStatus.BUFFERING

private fun skipLabel(segment: SkipSegment): String = when (segment.kind) {
    SkipSegment.Kind.INTRO -> "Skip intro"
    SkipSegment.Kind.RECAP -> "Skip recap"
    SkipSegment.Kind.CREDITS -> "Skip credits"
}

private fun menuIcon(menu: PlayerMenu): Icon = when (menu) {
    PlayerMenu.EPISODES -> Icon.EPISODES
    PlayerMenu.CHAPTERS -> Icon.CHAPTERS
    PlayerMenu.AUDIO -> Icon.AUDIO
    PlayerMenu.SUBTITLES -> Icon.SUBTITLES
    PlayerMenu.SPEED, PlayerMenu.VOLUME, PlayerMenu.ADVANCED, PlayerMenu.INFO, PlayerMenu.SUBTITLE_STYLE, PlayerMenu.PICTURE, PlayerMenu.VIDEO_TRACK, PlayerMenu.SUBTITLE_DELAY -> error("not an icon in the bar")
}

/**
 * What [mode] draws (its [layers]): the way out and what is playing; in [ChromeMode.SHOWN] also the transport in the middle
 * of the picture, one row at the bottom, and an open list; in [ChromeMode.BAR] the timeline alone, where it is in SHOWN.
 */
@Composable
private fun Controls(
    app: AppState,
    session: PlaybackSession,
    state: PlayerState,
    mode: ChromeMode,
    hover: MutableInteractionSource,
    chrome: PlayerChromeSpec,
    safe: Modifier,
    volumeChanging: Boolean,
    onScrubbing: (Boolean) -> Unit,
    onBar: (Float) -> Unit,
) {
    // Where transparency is not wanted the bar is a plate, and the scrims are denser.
    val solid = app.accessibility.let { it.reduceTransparency || it.highContrast }
    Scrims(mode.layers(), solid)
    SafeControls(app, session, state, mode, hover, chrome, safe, solid, volumeChanging, onScrubbing, onBar)
}

/** Scrims carry the title and controls over bright scenes, from edge to edge of the picture; the picture between them is left alone. */
@Composable
private fun Scrims(layers: ChromeLayers, solid: Boolean) = Box(Modifier.fillMaxSize()) {
    if (layers.timeline) {
        if (layers.context) Box(Modifier.fillMaxWidth().fillMaxHeight(0.18f).testTag(TOP_SCRIM).background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = if (solid) 0.85f else 0.55f), Color.Transparent))))
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(0.32f).testTag(BOTTOM_SCRIM).background(Brush.verticalGradient(0f to Color.Transparent, 0.5f to Color.Black.copy(alpha = if (solid) 0.6f else 0.34f), 1f to Color.Black.copy(alpha = if (solid) 0.85f else 0.72f))))
    } else {
        Box(Modifier.fillMaxWidth().fillMaxHeight(0.14f).testTag(TOP_SCRIM).background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = if (solid) 0.85f else 0.5f), Color.Transparent))))
    }
}

internal const val TOP_SCRIM = "player-top-scrim"
internal const val BOTTOM_SCRIM = "player-bottom-scrim"

@Composable
private fun SafeControls(
    app: AppState,
    session: PlaybackSession,
    state: PlayerState,
    mode: ChromeMode,
    hover: MutableInteractionSource,
    chrome: PlayerChromeSpec,
    safe: Modifier,
    solid: Boolean,
    volumeChanging: Boolean,
    onScrubbing: (Boolean) -> Unit,
    onBar: (Float) -> Unit,
) = BoxWithConstraints(Modifier.fillMaxSize().then(safe)) {
    val layout = LocalLayout.current
    val margin = chrome.margin(layout)
    val layers = mode.layers()
    val menus = session.menus(state)
    val open = session.menu?.takeIf { session.showable(it, state) }
    val failed = session.error != null
    // What this device shows, and where: a phone or tablet in hand has the transport under the thumbs and
    // its own volume keys; a television has a remote for all of it; a desktop has a pointer and a window.
    val offered = PlayerControls.of(
        layout.formFactor,
        layout.sizesFor,
        app.platform.systemVolume,
        app.platform.fullscreenMode,
        app.platform.fullscreen,
        portrait = maxHeight > maxWidth,
        hasPrevious = session.previous != null,
        hasNext = session.next != null,
        menus = menus,
    )
    val compact = layout.formFactor == FormFactor.PHONE
    // The timeline has a row of its own at every width, and the buttons one beneath it (PLAY-18); what has no room there waits behind one button.
    val controls = PlayerControls.fitting(offered, maxWidth.value - 2 * margin.value - 8f, buttonsWidth(offered, chrome))
    val centre = controls.transport == Transport.CENTRE
    // Lists the player's own keys reach; named in a pointer's label, and they are the same on every list.
    val listsKey = "O"
    val shown = mode == ChromeMode.SHOWN
    // The way out, and what is playing: a phone keeps the title at the top, beside it, clear of the transport in the
    // middle of the picture; elsewhere it is above the bar, and comes to the top while the bar is not there.
    val minimizes = controls.back && layers.minimize && app.miniPlayerAvailable
    if (layers.context) Row(
        Modifier.align(Alignment.TopStart).fillMaxWidth().cutsVideo().padding(horizontal = margin, vertical = chrome.topPaddingDp.dp).hoverable(hover),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (controls.back) {
            // Where there is a mini-player, leaving the player steps aside into it and ending is its own button; a failure is answered here, not put aside.
            if (minimizes) IconButton(Icon.CHEVRON_DOWN, "Minimize player", { session.collapse() }, size = chrome.buttonDp.dp, iconSize = chrome.glyphDp.dp, shortcut = "Esc")
            else IconButton(Icon.BACK, "Back to library", { session.close() }, size = chrome.buttonDp.dp, iconSize = chrome.glyphDp.dp, shortcut = "Esc")
        }
        if (compact || !shown) NowPlaying(session, compact = true, chrome, Modifier.weight(1f)) else Spacer(Modifier.weight(1f))
        if (shown && app.namesButtons && !failed && !app.hintsHidden) {
            val family = app.input.controllerFamily ?: ControllerFamily.GENERIC
            ButtonPrompts(
                if (open != null) {
                    listOf(InputMapping.confirmButton(family) to "Choose", InputMapping.cancelButton(family) to "Close")
                } else {
                    listOfNotNull(
                        InputMapping.confirmButton(family) to if (state.pauses) "Pause" else "Play",
                        InputMapping.cancelButton(family) to if (minimizes) "Minimize" else "Back",
                        GamepadButton.START to "Options",
                        (GamepadButton.SHOULDER_RIGHT to "Next").takeIf { session.next != null },
                        // X takes a skip while it is offered (I5), named as the offer is.
                        session.skippable(state)?.takeIf { session.upNext == null }?.let { GamepadButton.FACE_WEST to skipLabel(it) },
                        GamepadButton.TRIGGER_LEFT to "Hide hints",
                    )
                },
                family,
            )
        }
        if (minimizes) IconButton(Icon.CLOSE, "Stop playing", { session.close() }, size = chrome.buttonDp.dp, iconSize = chrome.glyphDp.dp, tint = RefluxColors.contentSecondary)
    }

    // The transport: glyphs in generous touch targets, with a soft shadow behind them for legibility, not discs. While a
    // list is open it has the screen's attention, and on a touch screen it can be taller than the space beneath the
    // transport, so the transport steps aside until the list closes.
    if (layers.centreTransport && centre && open == null) {
        // A tablet's picture is larger and its thumbs further apart; the cluster grows with it, not with the screen.
        val seek = if (compact) 52.dp else 60.dp
        val play = if (compact) 64.dp else 76.dp
        Box(Modifier.align(Alignment.Center).cutsVideo(), contentAlignment = Alignment.Center) {
            Box(Modifier.size(if (compact) 240.dp else 300.dp, if (compact) 120.dp else 150.dp).background(Brush.radialGradient(listOf(Color.Black.copy(alpha = if (solid) 0.5f else 0.3f), Color.Transparent))))
            Row(horizontalArrangement = Arrangement.spacedBy(if (compact) 28.dp else 44.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(Icon.REWIND, "Back 10 seconds", { session.handle(SemanticAction.SEEK_BACKWARD) }, size = seek, iconSize = if (compact) 25.dp else 29.dp, tint = RefluxColors.contentSecondary)
                IconButton(
                    if (state.pauses) Icon.PAUSE else Icon.PLAY,
                    if (state.pauses) "Pause" else "Play",
                    { session.handle(SemanticAction.PLAY_PAUSE) },
                    size = play,
                    iconSize = if (compact) 36.dp else 42.dp,
                )
                IconButton(Icon.FORWARD, "Forward 10 seconds", { session.handle(SemanticAction.SEEK_FORWARD) }, size = seek, iconSize = if (compact) 25.dp else 29.dp, tint = RefluxColors.contentSecondary)
            }
        }
    }

    if (!layers.timeline) return@BoxWithConstraints
    @Composable
    fun Timeline(modifier: Modifier) = Timeline(session, state, remote = controls.transport == Transport.REMOTE, chrome, onScrubbing, modifier)

    @Composable
    fun Transport() {
        if (controls.previous) IconButton(Icon.PREVIOUS, "Previous", { session.handle(SemanticAction.PREVIOUS) }, size = chrome.buttonDp.dp, iconSize = chrome.glyphDp.dp, shortcut = "Page Up")
        if (controls.transport == Transport.BAR) {
            IconButton(Icon.REWIND, "Back 10 seconds", { session.handle(SemanticAction.SEEK_BACKWARD) }, size = chrome.buttonDp.dp, iconSize = chrome.glyphDp.dp, shortcut = "←")
            IconButton(
                if (state.pauses) Icon.PAUSE else Icon.PLAY,
                if (state.pauses) "Pause" else "Play",
                { session.handle(SemanticAction.PLAY_PAUSE) },
                size = chrome.playButtonDp.dp,
                iconSize = chrome.playGlyphDp.dp,
                shortcut = "Space",
            )
            IconButton(Icon.FORWARD, "Forward 10 seconds", { session.handle(SemanticAction.SEEK_FORWARD) }, size = chrome.buttonDp.dp, iconSize = chrome.glyphDp.dp, shortcut = "→")
        }
        if (controls.next) IconButton(Icon.NEXT, "Next episode", { session.playNext() }, size = chrome.buttonDp.dp, iconSize = chrome.glyphDp.dp, shortcut = "Page Down")
        if (controls.volume) VolumeControl(session, session.volumeReading(state), chrome, volumeChanging)
    }

    @Composable
    fun Actions() {
        controls.lists.forEach { menu ->
            val tint = if (menu == open || (menu == PlayerMenu.SUBTITLES && state.selectedSubtitleId != null)) RefluxColors.contentPrimary else RefluxColors.contentSecondary
            if (menu == PlayerMenu.SPEED) {
                Button(
                    if (state.speed == 1.0) "1×" else Formatting.speed(state.speed),
                    { session.toggleMenu(menu) },
                    Modifier.semantics {
                        stateDescription = (if (state.speed == 1.0) "Normal" else Formatting.speed(state.speed)) + ", " + if (menu == open) "open" else "closed"
                    },
                    style = ButtonStyle.QUIET,
                    // What the button shows is only the value: its name is what a screen reader was missing.
                    name = "Playback speed",
                )
            } else {
                IconButton(menuIcon(menu), menu.title, { session.toggleMenu(menu) }, size = chrome.buttonDp.dp, iconSize = chrome.glyphDp.dp, tint = tint, shortcut = listsKey, expanded = menu == open)
            }
        }
        controls.more?.let { first ->
            // The rest of the lists, one tap away; their tabs lead from one to another.
            val lit = open != null && open !in controls.lists
            IconButton(Icon.MORE, "More options", { if (lit) session.closeMenu() else session.toggleMenu(first) }, size = chrome.buttonDp.dp, iconSize = chrome.glyphDp.dp, tint = if (lit) RefluxColors.contentPrimary else RefluxColors.contentSecondary, shortcut = listsKey, expanded = lit)
        }
        if (controls.fullscreen) {
            IconButton(
                if (app.platform.fullscreen) Icon.FULLSCREEN_EXIT else Icon.FULLSCREEN,
                if (app.platform.fullscreen) "Exit fullscreen" else "Fullscreen",
                { session.handle(SemanticAction.FULLSCREEN) },
                size = chrome.buttonDp.dp, iconSize = chrome.glyphDp.dp,
                shortcut = "F",
            )
        }
    }

    Column(
        Modifier.align(Alignment.BottomCenter).padding(horizontal = margin).padding(bottom = chrome.bottomPaddingDp.dp)
            .cutsVideo(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.End,
    ) {
        // The bar is measured first and stays where it is; a list has the height that is left beneath the top row (B-379).
        val beneathTop = if (controls.back || shown && app.namesButtons) (chrome.topPaddingDp + maxOf(chrome.buttonDp, layout.minTargetDp)).dp + 4.dp else layout.overscanDp.dp
        Row(Modifier.weight(1f, fill = false).then(if (open != null) Modifier.padding(top = beneathTop) else Modifier).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.Bottom) {
            if (!compact && layers.bar) NowPlaying(session, compact = false, chrome, Modifier.weight(1f).padding(start = 6.dp)) else Spacer(Modifier.weight(1f))
            if (layers.menus && open != null) MenuPanel(session, menus, open, session.options(open, state))
        }
        // On the scrim: no panel of glass over the picture. Clicks on it must not reach the video's click-to-pause.
        val air = with(LocalDensity.current) { SUBTITLE_AIR.toPx() }
        Column(
            Modifier.fillMaxWidth().hoverable(hover).absorbsPointer()
                .onGloballyPositioned { bar ->
                    // The share of the window the bar covers, and a little air: subtitles are kept above it (J3). Only
                    // the bar: what is playing above it and an open list beside it come and go without moving the
                    // subtitles, which a list may cover for as long as it is open.
                    val window = bar.findRootCoordinates().size.height.toFloat()
                    if (window > 0f) onBar(((window - bar.positionInRoot().y + air) / window).coerceIn(0f, 1f))
                }
                .then(if (solid) Modifier.background(RefluxColors.surface, Shapes.large).padding(horizontal = 12.dp, vertical = 6.dp) else Modifier.padding(horizontal = 4.dp)),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            when {
                // The actions' room stays, so that the timeline is where it was.
                !layers.bar -> {
                    Timeline(Modifier.fillMaxWidth())
                    Spacer(Modifier.height(actionsHeight(controls, chrome)))
                }
                controls.listHints -> {
                    Timeline(Modifier.fillMaxWidth())
                    Row(Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 2.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            if (state.status == PlayerStatus.PAUSED) Text("Paused", style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary, maxLines = 1)
                        }
                        // Down opens these; the one that is open is the one lit. To the D-pad they are only names, so
                        // they take no focus; a screen reader, which goes through what is on screen, opens them directly.
                        Icon(Icon.CHEVRON_DOWN, size = 12.dp, tint = RefluxColors.contentTertiary)
                        // Advanced is the last of the lists, reached by moving along them; it is not named as one to open.
                        menus.filter { it != PlayerMenu.ADVANCED }.forEach { menu ->
                            Text(
                                menu.title,
                                Modifier.semantics {
                                    role = Role.Tab
                                    selected = menu == open
                                    onClick {
                                        session.toggleMenu(menu)
                                        true
                                    }
                                },
                                style = LocalTypography.current.captionStrong,
                                color = if (menu == open) RefluxColors.contentPrimary else RefluxColors.contentSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
                else -> {
                    Timeline(Modifier.fillMaxWidth())
                    // Playback at the left, what is chosen at the right, in the same order at every width.
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(chrome.buttonGapDp.dp)) {
                        Transport()
                        Spacer(Modifier.weight(1f))
                        Actions()
                    }
                }
            }
        }
    }
}

/**
 * What the buttons beneath the timeline take, in dp: each at its size with the gaps between, the speed's (its value as text), and the
 * volume's level, whether or not it is open, so that opening it never pushes anything out.
 */
private fun buttonsWidth(controls: PlayerControlSet, chrome: PlayerChromeSpec): Float {
    val bar = controls.transport == Transport.BAR
    val buttons = (if (bar) 2 else 0) + listOf(controls.previous, controls.next, controls.volume, controls.more != null, controls.fullscreen).count { it } +
        controls.lists.count { it != PlayerMenu.SPEED }
    val speed = if (PlayerMenu.SPEED in controls.lists) 64f else 0f
    val pieces = buttons + (if (bar) 1 else 0) + (if (speed > 0f) 1 else 0)
    return buttons * chrome.buttonDp + (if (bar) chrome.playButtonDp else 0f) + speed + pieces * chrome.buttonGapDp + (if (controls.volume) VOLUME_LEVEL_ROOM_DP else 0f)
}

/** The height of the row beneath the timeline: its tallest button, or a television's line of names. */
@Composable
private fun actionsHeight(controls: PlayerControlSet, chrome: PlayerChromeSpec): Dp =
    if (controls.listHints) with(LocalDensity.current) { LocalTypography.current.captionStrong.lineHeight.toDp() } + 4.dp
    // An icon button is never smaller than what the way of using Reflux now needs to hit (IconButton).
    else maxOf(chrome.buttonDp, minOf(LocalLayout.current.minTargetDp, 56f), if (controls.transport == Transport.BAR) chrome.playButtonDp else 0f).dp

/** The title of what is playing, with the episode or year beneath it. */
@Composable
private fun NowPlaying(session: PlaybackSession, compact: Boolean, chrome: PlayerChromeSpec, modifier: Modifier = Modifier) {
    val typography = LocalTypography.current
    val title = if (compact) typography.title else typography.headline.let { if (chrome.tier == PlayerChromeTier.BASELINE) it else it.copy(fontSize = chrome.titleSp.sp, lineHeight = (chrome.titleSp * 1.2f).sp) }
    val second = if (compact) typography.caption else typography.metadata.let { if (chrome.tier == PlayerChromeTier.BASELINE) it else it.copy(fontSize = chrome.subtitleSp.sp) }
    // One stop: what is playing, whichever way the two lines happen to be laid out.
    Column(modifier.semantics(mergeDescendants = true) { }, verticalArrangement = Arrangement.spacedBy(if (compact) 0.dp else 4.dp)) {
        Text(session.title, style = title, maxLines = 1)
        session.subtitle?.let { Text(it, style = second, color = RefluxColors.contentSecondary, maxLines = 1) }
    }
}

/**
 * Position, scrubber with chapter marks, and time remaining. Dragging previews the time before seeking.
 *
 * @param remote where no transport is on screen (a television): the scrubber then carries what the remote's own
 * keys do, for a screen reader, which has the keys for itself while it is on.
 */
@Composable
private fun Timeline(session: PlaybackSession, state: PlayerState, remote: Boolean, chrome: PlayerChromeSpec, onScrubbing: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val duration = state.durationMs?.takeIf { it > 0 }
    var preview by remember { mutableStateOf<Float?>(null) }
    var hover by remember { mutableStateOf<Float?>(null) }
    val scrub = session.sceneScrub
    // Where a held seek key would land, the right stick's scene, or where the thumb is dragged to, is what the clock
    // says; the position otherwise.
    val position = preview?.let { fraction -> duration?.let { (it * fraction).toLong() } } ?: scrub?.targetMs ?: session.seekPreview ?: state.positionMs
    // The place a preview is shown for (B-030): the thumb dragged, the pointer over the bar, the stick's scene, a held key.
    val dragged = preview
    val hovered = hover
    val previewMs = when {
        duration == null -> null
        dragged != null -> (duration * dragged).toLong()
        hovered != null -> (duration * hovered).toLong()
        else -> scrub?.targetMs ?: session.seekPreview
    }
    val previews = session.previews
    LaunchedEffect(previews, previewMs) { previews?.want(previewMs) }
    val clock = LocalTypography.current.captionStrong.let {
        (if (chrome.tier == PlayerChromeTier.BASELINE) it else it.copy(fontSize = chrome.clockSp.sp)).copy(fontFeatureSettings = TABULAR_FIGURES)
    }
    val style = SliderStyle(
        chrome.trackDp, chrome.trackActiveDp, chrome.thumbDp, chrome.thumbActiveDp, chrome.timelineHitDp, chrome.inactiveTrackAlpha, chrome.trackHalo, TOUCH_DROP.value,
    )
    // What stands beside the line, and on it, goes down with it.
    val drop = if (LocalLayout.current.sizesFor == InputModality.TOUCH) TOUCH_DROP else 0.dp
    // Each clock keeps the width of the widest time it can show for this duration, so the bar between them does not
    // grow or shrink while it is dragged (the font's digits are not all one width): the thumb stays under the pointer.
    val positionWidth = clockWidth(duration?.let { Formatting.clock(it) }, clock)
    val remainingWidth = clockWidth(duration?.let { "-" + Formatting.clock(it) }, clock)
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(chrome.clockGapDp.dp)) {
        // The slider says where it is and how long it all is, so the two clocks beside it are not said again.
        Text(
            Formatting.clock(position),
            Modifier.offset(y = drop).widthIn(min = positionWidth).clearAndSetSemantics { },
            style = clock.copy(textAlign = TextAlign.End),
            color = RefluxColors.contentSecondary,
            maxLines = 1,
        )
        Box(Modifier.weight(1f)) {
        Slider(
            onHover = { hover = it },
            fraction = if (duration == null) 0f else (position.toFloat() / duration).coerceIn(0f, 1f),
            description = "Timeline",
            color = RefluxColors.progress,
            onChange = {
                preview = it
                onScrubbing(true)
                session.touch()
            },
            onChangeFinished = { fraction ->
                preview = null
                onScrubbing(false)
                duration?.let { session.seekTo((it * fraction).toLong()) }
            },
            modifier = Modifier.fillMaxWidth().then(if (remote) Modifier.semantics { customActions = transportActions(session, state) } else Modifier),
            valueText = duration?.let { Formatting.clock(position) + " of " + Formatting.clock(it) },
            style = style,
            marks = if (duration == null) emptyList() else state.chapters.map { it.startMs.toFloat() / duration }.filter { it > 0.005f && it < 0.995f },
            enabled = duration != null,
        )
            val at = if (duration == null) 0f else (position.toFloat() / duration).coerceIn(0f, 1f)
            if (session.boosted) BoostPill(at, chrome, Modifier.align(Alignment.CenterStart).offset(y = drop))
            else session.seekJump?.takeIf { duration != null && dragged == null && it.amountMs != 0L }?.let { jump -> JumpPill(jump, at, chrome, Modifier.align(Alignment.CenterStart).offset(y = drop)) }
            if (previewMs != null && duration != null) {
                TimelinePreview(previews, previewMs, (previewMs.toFloat() / duration).coerceIn(0f, 1f))
            }
        }
        Text(
            duration?.let { "-" + Formatting.clock((it - position).coerceAtLeast(0)) } ?: "",
            Modifier.offset(y = drop).widthIn(min = remainingWidth).clearAndSetSemantics { },
            style = clock,
            color = RefluxColors.contentSecondary,
            maxLines = 1,
        )
    }
}

/**
 * What a jump moved by, at its place on the timeline, over the thumb (PLAY-23): "+10", or "−30" as quick ones add up. It lies on
 * the line it explains, so nothing appears elsewhere for a key, a button, a double tap or a remote.
 */
@Composable
private fun JumpPill(jump: SeekJump, fraction: Float, chrome: PlayerChromeSpec, modifier: Modifier = Modifier) {
    val seconds = (kotlin.math.abs(jump.amountMs) + 500) / 1000
    if (seconds == 0L) return
    val label = (if (jump.forward) "+" else "\u2212") + if (seconds < 60) "$seconds" else Formatting.clock(seconds * 1000)
    ThumbPill(fraction, SEEK_JUMP, "${if (jump.forward) "Forward" else "Back"} $seconds seconds", modifier) {
        Text(label, style = pillText(chrome), color = Color.Black, maxLines = 1)
    }
}

/** The picture is held and plays at double speed (PLAY-22): said at the thumb, as a jump is, and it goes along with it. */
@Composable
private fun BoostPill(fraction: Float, chrome: PlayerChromeSpec, modifier: Modifier = Modifier) =
    ThumbPill(fraction, BOOST_SIGN, "Playing at double speed", modifier) {
        Text(Formatting.speed(PlaybackSession.BOOST_SPEED), style = pillText(chrome), color = Color.Black, maxLines = 1)
        Row(horizontalArrangement = Arrangement.spacedBy((-chrome.clockSp * 0.45f).dp)) { repeat(2) { Icon(Icon.PLAY, size = chrome.clockSp.dp, tint = Color.Black) } }
    }

@Composable
private fun pillText(chrome: PlayerChromeSpec): TextStyle =
    LocalTypography.current.captionStrong.copy(fontSize = chrome.clockSp.sp, fontFeatureSettings = TABULAR_FIGURES)

/** A white pill over the timeline's thumb, at [fraction] of its width. */
@Composable
private fun ThumbPill(fraction: Float, tag: String, says: String, modifier: Modifier, content: @Composable () -> Unit) {
    Row(
        modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(androidx.compose.ui.unit.Constraints())
            val x = (constraints.maxWidth * fraction - placeable.width / 2f).toInt().coerceIn(0, (constraints.maxWidth - placeable.width).coerceAtLeast(0))
            // As wide as the line and no higher than nothing: it is laid over the line and moves neither it nor the row.
            layout(constraints.maxWidth, 0) { placeable.place(x, -placeable.height / 2) }
        }
            .testTag(tag)
            .background(Color.White, CircleShape)
            .padding(horizontal = 9.dp, vertical = 2.dp)
            .clearAndSetSemantics { contentDescription = says },
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

internal const val SEEK_JUMP = "seek-jump"

/** On a touch screen the timeline's line is this far beneath the middle of its target: nearer the buttons it belongs to. */
private val TOUCH_DROP = 12.dp

/**
 * The scene at [positionMs], floating above the timeline at [fraction] of its width (B-030): the version's preview where
 * its source keeps them, with the time beneath; the time alone where it has none, so nothing pretends to be a picture.
 * During the right stick's scene navigation (B-029) A goes there and B stays; nothing on screen spells that out.
 */
@Composable
private fun TimelinePreview(previews: dev.reflux.ui.state.TrickplayPreviews?, positionMs: Long, fraction: Float) {
    val manifest = previews?.manifest
    val picture = previews?.picture
    val television = LocalLayout.current.formFactor == dev.reflux.design.FormFactor.TV
    val width = if (manifest == null) null else if (television) 260.dp else 200.dp
    val gap = with(LocalDensity.current) { 10.dp.roundToPx() }
    val label = Modifier.background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.72f), Shapes.small).padding(horizontal = 8.dp, vertical = 3.dp)
    Column(
        Modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(androidx.compose.ui.unit.Constraints())
                val x = (constraints.maxWidth * fraction - placeable.width / 2f).toInt().coerceIn(0, (constraints.maxWidth - placeable.width).coerceAtLeast(0))
                layout(constraints.maxWidth, 0) { placeable.place(x, -placeable.height - gap) }
            }
            // After the layout above, so the preview's own size and place are what is cut, not the zero height it reports.
            .cutsVideo()
            .testTag(TRICKPLAY_PREVIEW)
            .clearAndSetSemantics { },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (manifest != null && width != null) {
            val height = width * (manifest.frameHeight.toFloat() / manifest.frameWidth)
            Box(
                Modifier.size(width, height).clip(Shapes.medium).background(androidx.compose.ui.graphics.Color.Black)
                    .border(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.5f), Shapes.medium),
            ) {
                picture?.let { shown ->
                    androidx.compose.foundation.Canvas(Modifier.fillMaxSize().testTag(TRICKPLAY_PICTURE)) {
                        val frame = shown.frame
                        // A sheet of one picture (Plex) is drawn whole; a tiled sheet (Jellyfin) by its rectangle.
                        val whole = manifest.perSheet == 1
                        drawImage(
                            shown.sheet,
                            srcOffset = if (whole) androidx.compose.ui.unit.IntOffset.Zero else androidx.compose.ui.unit.IntOffset(frame.x, frame.y),
                            srcSize = if (whole) androidx.compose.ui.unit.IntSize(shown.sheet.width, shown.sheet.height) else androidx.compose.ui.unit.IntSize(frame.width, frame.height),
                            dstSize = androidx.compose.ui.unit.IntSize(size.width.toInt(), size.height.toInt()),
                        )
                    }
                }
            }
        }
        Text(Formatting.clock(positionMs), label, style = LocalTypography.current.captionStrong, color = androidx.compose.ui.graphics.Color.White, maxLines = 1, figures = true)
    }
}

/** The floating preview over the timeline, and its picture, for tests (B-030). */
internal const val TRICKPLAY_PREVIEW = "trickplay-preview"
internal const val TRICKPLAY_PICTURE = "trickplay-picture"

/**
 * The width of the widest text a clock shaped like [longest] can show (every digit tried as each of 0 to 9, since
 * proportional digits differ), or nothing without a duration.
 */
@Composable
private fun clockWidth(longest: String?, style: TextStyle): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(longest, style, density) {
        if (longest == null) return@remember 0.dp
        val widest = ('0'..'9').maxOf { digit ->
            measurer.measure(longest.map { if (it.isDigit()) digit else it }.joinToString(""), style, maxLines = 1).size.width
        }
        with(density) { widest.toDp() }
    }
}

/**
 * The size of the controls for a player [widthDp] x [heightDp]: a desktop's pointer bar grows with the room, in a window or
 * fullscreen alike; a handheld's thumbs and a television's distance size theirs (design/PlayerChrome.kt).
 */
private fun chromeOf(app: AppState, layout: LayoutProfile, widthDp: Float, heightDp: Float): PlayerChromeSpec {
    val bar = layout.formFactor != FormFactor.TV && layout.formFactor != FormFactor.PHONE && layout.sizesFor != InputModality.TOUCH
    return PlayerChrome.spec(PlayerChrome.tier(widthDp, heightDp, app.platform.fullscreenMode == FullscreenMode.WINDOW, bar), handheld = layout.formFactor != FormFactor.TV)
}

/** From the sides of the window, or of what a cutout leaves of it, to the bar. */
private fun PlayerChromeSpec.margin(layout: LayoutProfile): Dp = (sideMarginDp ?: layout.safeMarginDp).dp

/** Play or pause, and the ten-second seeks, as actions on something a screen reader can land on. */
private fun transportActions(session: PlaybackSession, state: PlayerState): List<CustomAccessibilityAction> = listOf(
    CustomAccessibilityAction(if (state.pauses) "Pause" else "Play") { session.handle(SemanticAction.PLAY_PAUSE) },
    CustomAccessibilityAction("Back 10 seconds") { session.handle(SemanticAction.SEEK_BACKWARD) },
    CustomAccessibilityAction("Forward 10 seconds") { session.handle(SemanticAction.SEEK_FORWARD) },
)

/**
 * The open menu: its siblings across the top, its options beneath. The highlighted option follows
 * directional input and is what Select chooses; a pointer just clicks. The tabs are in one order (where to go, how it
 * plays, Advanced last) with the same divider between each two. The playback details reached from Advanced have
 * no tabs: their title, and the way back to Advanced.
 */
@Composable
private fun MenuPanel(session: PlaybackSession, menus: List<PlayerMenu>, open: PlayerMenu, options: List<MenuOption>) {
    val showsHighlight = LocalLayout.current.showsFocus
    val touch = LocalLayout.current.sizesFor == InputModality.TOUCH
    val list = rememberLazyListState()
    LaunchedEffect(open, session.choosingSeason, session.browsedSeason) { list.scrollToItem(session.highlighted.coerceIn(0, options.lastIndex.coerceAtLeast(0))) }
    LaunchedEffect(session.highlighted) {
        val visible = list.layoutInfo.visibleItemsInfo
        if (visible.isNotEmpty() && (session.highlighted <= visible.first().index || session.highlighted >= visible.last().index)) {
            list.moveToItem((session.highlighted - 2).coerceAtLeast(0))
        }
    }
    // A list of what is in effect is one choice among its lines; one with nothing to be in effect is a list of actions.
    val choice = options.any { it.selected }
    // Five lists across the top need more room than four, and the volume's among them more again.
    Column(
        Modifier.width(if (menus.size > 6) 620.dp else if (menus.size > 4) 500.dp else 360.dp).glass(MaterialRole.MODAL, tint = playerTint.copy(alpha = 0.92f)).absorbsPointer()
            .pane(open.title) { session.closeMenu() }.traversal(Traversal.AFTER_PAGE).padding(horizontal = 8.dp, vertical = if (touch) 2.dp else 6.dp).testTag(PLAYER_MENU),
    ) {
        if (open.parent != null) {
            // Not a tab: a page of its own behind Advanced (or Subtitles), with its way back.
            Row(Modifier.padding(horizontal = 2.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                val back = "Back to ${open.parent?.title}"
                IconButton(Icon.BACK, back, { session.backFromDetails() }, size = 36.dp, iconSize = 18.dp)
                Text(open.title, Modifier.heading(), style = LocalTypography.current.bodyStrong, maxLines = 1)
            }
        } else {
            // A large text size scrolls the tabs rather than cutting off the last of them. The ring has its room inside the panel: the
            // tabs and the list are never drawn past their own part of it (B-379).
            Row(Modifier.horizontalScroll(rememberScrollState()).selectableGroup().padding(horizontal = 2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                menus.forEachIndexed { index, menu ->
                    // Between each two, always the same (PLAY-24).
                    if (index > 0) {
                        Box(Modifier.testTag(TAB_DIVIDER).padding(horizontal = 2.dp).size(width = 1.dp, height = 16.dp).background(RefluxColors.contentTertiary.copy(alpha = 0.5f)))
                    }
                    val inSight = remember { BringIntoViewRequester() }
                    if (menu == open) LaunchedEffect(inSight) { inSight.bringIntoView() }
                    Tab(menu.title, menu == open, Modifier.bringIntoViewRequester(inSight), compact = true) { if (menu != open) session.toggleMenu(menu) }
                }
            }
        }
        if (open == PlayerMenu.SPEED && touch) {
            SpeedChoice(session, options, showsHighlight)
            return@Column
        }
        if (open == PlayerMenu.VOLUME) VolumeListLevel(session, session.volumeReading(), PlayerChrome.spec(PlayerChromeTier.BASELINE))
        LazyColumn(Modifier.weight(1f, fill = false).heightIn(max = 312.dp).testTag(MENU_LIST).then(if (choice) Modifier.selectableGroup() else Modifier), state = list, contentPadding = PaddingValues(vertical = FocusRingReach)) {
            itemsIndexed(options) { index, option ->
                // A line that leads to another list (a season, the playback details) is a button among choices, never one of them.
                val chosen = choice && !option.opens
                if (option.inert) {
                    Text(option.label, Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary)
                    return@itemsIndexed
                }
                if (option.adjusts) {
                    AdjustLine(session, index, option, highlightedNow = showsHighlight && index == session.highlighted, touch = touch)
                    return@itemsIndexed
                }
                Pressable(
                    { session.choose(open, index) },
                    Modifier.fillMaxWidth().then(if (chosen) Modifier.semantics { selected = option.selected } else Modifier),
                    Shapes.large,
                    lift = 0f,
                    role = if (chosen) Role.RadioButton else Role.Button,
                    highlighted = showsHighlight && index == session.highlighted,
                    inset = FocusRingReach,
                ) { _, pointed ->
                    // The playback details are sentences to read, not choices: what each is about, and then all of it (B-262).
                    if (open == PlayerMenu.INFO) {
                        Column(
                            Modifier.fillMaxWidth().background(States.layer(if (pointed) 0.12f else 0f)).padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            option.detail?.let { Text(it, style = LocalTypography.current.caption, color = RefluxColors.contentTertiary) }
                            Text(option.label, style = LocalTypography.current.body, color = RefluxColors.contentPrimary)
                        }
                        return@Pressable
                    }
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = if (touch) 48.dp else 0.dp)
                            .background(States.layer(if (pointed) 0.12f else 0f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(option.label, Modifier.weight(1f), style = LocalTypography.current.bodyStrong, color = if (option.selected || option.opens) RefluxColors.contentPrimary else RefluxColors.contentSecondary, maxLines = 2)
                        // Never so wide that the name beside it has no room.
                        option.detail?.let { Text(it, Modifier.widthIn(max = 150.dp), style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 1) }
                        if (option.selected) Icon(Icon.CHECK, size = 16.dp, tint = RefluxColors.contentPrimary)
                        if (option.opens) Icon(Icon.CHEVRON_RIGHT, size = 16.dp, tint = RefluxColors.contentSecondary)
                    }
                }
            }
        }
    }
}

/**
 * A setting in Subtitle appearance (RC 1 Part 2, J): its name, and its value between a step back and a step on. A pointer or a
 * finger takes the arrows (or the line, for the next value); a keyboard, a controller and a remote move along the line with left
 * and right. The value is said with the name, and the two steps are a screen reader's actions.
 */
@Composable
private fun AdjustLine(session: PlaybackSession, index: Int, option: MenuOption, highlightedNow: Boolean, touch: Boolean) {
    val value = option.detail.orEmpty()
    Pressable(
        { session.adjust(index, +1) },
        Modifier.fillMaxWidth().semantics {
            stateDescription = value
            customActions = listOf(
                androidx.compose.ui.semantics.CustomAccessibilityAction("Previous value") { session.adjust(index, -1); true },
                androidx.compose.ui.semantics.CustomAccessibilityAction("Next value") { session.adjust(index, +1); true },
            )
        },
        Shapes.large,
        lift = 0f,
        actionLabel = "change",
        highlighted = highlightedNow,
        inset = FocusRingReach,
    ) { _, pointed ->
        Row(
            Modifier.fillMaxWidth().heightIn(min = if (touch) 48.dp else 0.dp)
                .background(States.layer(if (pointed) 0.12f else 0f))
                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(option.label, Modifier.weight(1f), style = LocalTypography.current.bodyStrong, color = RefluxColors.contentPrimary, maxLines = 1)
            IconButton(Icon.CHEVRON_LEFT, "Previous ${option.label.lowercase()}", { session.adjust(index, -1) }, Modifier.focusProperties { canFocus = false }, size = 28.dp, tint = RefluxColors.contentSecondary, compact = true)
            dev.reflux.ui.components.StepValue(value, session.stepped, Modifier.widthIn(min = 72.dp).clearAndSetSemantics { }, LocalTypography.current.caption, RefluxColors.contentSecondary)
            IconButton(Icon.CHEVRON_RIGHT, "Next ${option.label.lowercase()}", { session.adjust(index, +1) }, Modifier.focusProperties { canFocus = false }, size = 28.dp, tint = RefluxColors.contentSecondary, compact = true)
        }
    }
}

/** The space kept between the bar's top and the lowest subtitle line. */
private val SUBTITLE_AIR = 8.dp

/**
 * The speeds by touch: one compact choice, every speed in sight at once in one row, or four across where there is no room for that, rather than a list
 * taller than a phone held sideways (RC 1 Part 2, B). The highlight still follows directional input.
 */
@Composable
private fun SpeedChoice(session: PlaybackSession, options: List<MenuOption>, showsHighlight: Boolean) {
    BoxWithConstraints {
        val across = if (maxWidth >= SPEED_CELL * options.size) options.size else 4
        FlowRow(
        Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 2.dp).padding(bottom = 4.dp).testTag(SPEED_CHOICE),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        maxItemsInEachRow = across,
    ) {
        options.forEachIndexed { index, option ->
            Pressable(
                { session.choose(PlayerMenu.SPEED, index) },
                Modifier.weight(1f).semantics { selected = option.selected },
                Shapes.large,
                lift = 0f,
                role = Role.RadioButton,
                highlighted = showsHighlight && index == session.highlighted,
                inset = SPEED_INSET,
            ) { _, pointed ->
                // A finger's target, and a smaller button drawn in it.
                Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = SPEED_INSET), contentAlignment = Alignment.Center) {
                    Box(Modifier.matchParentSize().background(States.layer(if (option.selected) 0.24f else if (pointed) 0.12f else 0.06f), Shapes.medium))
                    Text(
                        if (option.label == "Normal") "1×" else option.label,
                        Modifier.semantics { contentDescription = option.label },
                        style = LocalTypography.current.bodyStrong,
                        color = if (option.selected) RefluxColors.contentPrimary else RefluxColors.contentSecondary,
                        maxLines = 1,
                    )
                }
            }
        }
        // The last row's are as wide as the others.
        repeat((across - options.size % across) % across) { Spacer(Modifier.weight(1f)) }
    } }
}

/** The narrowest a speed can be and still be read and hit, and how far inside its target it is drawn. */
private val SPEED_CELL = 58.dp
private val SPEED_INSET = 7.dp

/** The open list's panel, and the touch speed choice in it, for tests. */
internal const val PLAYER_MENU = "player-menu"
internal const val MENU_LIST = "player-menu-list"
internal const val TAB_DIVIDER = "player-menu-divider"
internal const val SPEED_CHOICE = "speed-choice"

@Composable
private fun UpNextCard(session: PlaybackSession, prompt: UpNext, modifier: Modifier = Modifier) {
    val (title, caption) = remember(prompt.entry) { nextHeading(prompt) }
    val next = listOfNotNull(caption, title).joinToString(" · ")
    Notice(
        modifier,
        prompt.question ?: "Up next in ${ceil(prompt.remainingMs / 1000.0).toInt()}",
        next,
        // The countdown changes every second; what is said is said once.
        said = if (prompt.asks && !prompt.offered) "Still watching?" else "Up next: $next",
    ) {
        if (prompt.offered) {
            Button("Play", { session.continueWatching() }, icon = Icon.PLAY, style = ButtonStyle.PRIMARY)
            Button("Close", { session.close() })
        } else if (prompt.asks) {
            Button("Keep watching", { session.continueWatching() }, icon = Icon.PLAY, style = ButtonStyle.PRIMARY)
            Button("Stop", { session.close() })
        } else {
            Button("Play now", { session.playNext() }, icon = Icon.PLAY, style = ButtonStyle.PRIMARY)
            Button("Cancel", { session.cancelUpNext() })
        }
    }
}

private fun nextHeading(prompt: UpNext): Pair<String, String?> {
    val item = prompt.entry.item
    return if (item is Episode) item.title to Formatting.episodeNumber(item) else item.title to null
}

/** Why playback stopped, in the user's words, with the engine's own wording kept small for bug reports. */
@Composable
private fun Failure(session: PlaybackSession, error: PlaybackError, modifier: Modifier = Modifier) {
    Notice(modifier, "Playback stopped", error.message, said = "Playback stopped. ${error.message}", detail = error.detail) {
        if (error.canRetry) {
            Button("Try again", { session.retry() }, icon = Icon.PLAY, style = ButtonStyle.PRIMARY)
            Button("Back to library", { session.close() })
        } else {
            Button("Back to library", { session.close() }, style = ButtonStyle.PRIMARY)
        }
    }
}

@Composable
private fun Notice(modifier: Modifier, title: String, body: String, said: String, detail: String? = null, actions: @Composable () -> Unit) {
    Column(
        modifier.widthIn(max = 440.dp).glass(MaterialRole.MODAL, tint = playerTint.copy(alpha = 0.92f)).absorbsPointer().pane(said).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, style = LocalTypography.current.captionStrong, color = RefluxColors.contentSecondary)
        Text(body, style = LocalTypography.current.title, maxLines = 4)
        if (detail != null) Text("Details: $detail", style = LocalTypography.current.caption, color = RefluxColors.contentTertiary, maxLines = 2)
        // Beneath one another rather than off the card, where a large text size leaves no room beside each other.
        FlowRow(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { actions() }
    }
}

/** A genuine wait for the picture: the Reflux loader (the brand's flow), after a moment, so a quick start shows nothing. */
@Composable
private fun Spinner(modifier: Modifier = Modifier) = dev.reflux.ui.components.RefluxLoader(modifier, size = 52.dp)

private const val POINTER_REPORT_MS = 300L

/** Before any pointer event of this session, whatever the platform's event clock starts at. */
private const val LONG_AGO = Long.MIN_VALUE / 2
private const val DOUBLE_CLICK_MS = 320L
