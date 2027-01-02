package dev.reflux.ui.state

import androidx.compose.runtime.mutableStateListOf
import dev.reflux.library.SignOut
import dev.reflux.library.profileSetting
import dev.reflux.library.setProfileSetting
import dev.reflux.library.MetadataRefresh
import dev.reflux.library.onlineMetadata
import dev.reflux.library.setOnlineMetadata
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import dev.reflux.library.activeProfile
import dev.reflux.library.PinList
import dev.reflux.library.pinList
import dev.reflux.library.setPinList
import dev.reflux.library.pinnedPlaces
import dev.reflux.library.libraryPresentation
import dev.reflux.library.navigationChoices
import dev.reflux.library.setBarChoice
import dev.reflux.library.setCollectionsShown
import dev.reflux.library.userSources
import dev.reflux.library.placeName
import dev.reflux.library.setLibraryView
import kotlin.time.TimeSource
import androidx.compose.runtime.setValue
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.core.input.InputContext
import dev.reflux.core.input.InputMapping
import dev.reflux.core.input.InputModality
import dev.reflux.core.input.InputModalityTracker
import dev.reflux.core.input.InputSignal
import dev.reflux.core.input.InputState
import dev.reflux.core.input.Key
import dev.reflux.core.input.SemanticAction
import dev.reflux.core.metadata.MetadataCandidate
import dev.reflux.core.metadata.ScoredCandidate
import dev.reflux.core.model.Episode
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.Movie
import dev.reflux.core.model.Season
import dev.reflux.core.model.Show
import dev.reflux.core.model.SourceId
import dev.reflux.core.model.VersionId
import dev.reflux.core.source.MediaSource
import dev.reflux.library.IdleLockRules
import dev.reflux.library.Library
import dev.reflux.library.idleLock
import dev.reflux.library.locksOnLeaving
import dev.reflux.core.diagnostics.SupportReport
import dev.reflux.core.playback.PlaybackReport
import dev.reflux.library.LibraryEntry
import dev.reflux.library.LibraryPipeline
import dev.reflux.library.LibraryScope
import dev.reflux.library.setLibraryIncluded
import dev.reflux.library.setSourceIncluded
import dev.reflux.library.Offline
import dev.reflux.library.PipelineActivity
import dev.reflux.library.ScanReport
import dev.reflux.library.pinVersion
import dev.reflux.core.playback.TrackPreferences
import dev.reflux.library.planPlayback
import dev.reflux.library.setWatchedEverywhere
import dev.reflux.library.WatchSnapshot
import dev.reflux.library.restoreWatch
import dev.reflux.library.watchSnapshot
import dev.reflux.core.model.ProfileId
import dev.reflux.core.profile.PinCheck
import dev.reflux.core.profile.PinPolicy
import dev.reflux.library.Profile
import dev.reflux.library.accountSourcesOf
import dev.reflux.library.checkPin
import dev.reflux.library.clearWatchHistory
import dev.reflux.library.createProfile
import dev.reflux.library.ProfileDeletion
import dev.reflux.library.deleteProfile
import dev.reflux.library.profileDownloadIds
import dev.reflux.library.profiles
import dev.reflux.library.SourceRecord
import dev.reflux.core.playback.ProfilePlayback
import dev.reflux.library.activeIsGuest
import dev.reflux.library.endGuest
import dev.reflux.library.guestEnabled
import dev.reflux.library.hiddenSources
import dev.reflux.library.manages
import dev.reflux.library.removeGuests
import dev.reflux.library.setGuestEnabled
import dev.reflux.library.setProfileManages
import dev.reflux.library.setSourceForGuests
import dev.reflux.library.setSourceHidden
import dev.reflux.library.sharedSources
import dev.reflux.library.startGuest
import dev.reflux.library.removePin
import dev.reflux.library.removePinConfirmedBySystem
import dev.reflux.library.changePin
import dev.reflux.library.PinChange
import dev.reflux.library.renameProfile
import dev.reflux.library.setPin
import dev.reflux.library.switchProfile
import dev.reflux.library.resetProfile
import dev.reflux.library.keepEndpoints
import dev.reflux.library.endpoints
import dev.reflux.library.seenByActiveProfile
import dev.reflux.library.privateWords
import dev.reflux.library.visibleSources
import dev.reflux.library.currentTime
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.CancellationException
import dev.reflux.core.metadata.ProviderAttribution
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The state of the Reflux experience: where the user is, what is playing, and how they are interacting.
 *
 * It talks to the Media Core only: nothing here knows which sources exist or which engine plays. Platform
 * shells create one instance, feed it input, and render it with `RefluxApp` and `PlayerOverlay`.
 *
 * @param scope runs on the UI thread.
 * @param background where library reads and writes run, off the UI thread.
 */
@Stable
class AppState(
    val library: Library,
    private val pipeline: LibraryPipeline,
    internal val sources: (SourceId) -> MediaSource?,
    val platform: Platform,
    internal val scope: CoroutineScope,
    internal val background: CoroutineDispatcher = Dispatchers.Default,
) {
    val navigator = Navigator()

    // Notifications (NOTIF-07) ---------------------------------------------------------------
    /** What opens the history page ("New in your library"); every shell has its destination. Settings offers the history only where this is set. */
    var whatsNewOpener: (() -> Unit)? by mutableStateOf({ navigator.open(Destination.WhatsNew) })
    // ---------------------------------------------------------------------------------------

    /** Advances whenever library content or user state may have changed; screens reload when it does. */
    var revision by mutableIntStateOf(0)
        private set

    /**
     * Advances whenever a download changes state or makes visible progress. Only what shows downloads reloads
     * for it ([offlineState]); a finished or removed copy changes the library, and so [revision], as well.
     */
    var downloadRevision by mutableIntStateOf(0)
        private set

    /** What is playing, if anything. Rendered above everything else by the shell. */
    var playback: PlaybackSession? by mutableStateOf(null)
        private set

    /** The session that has the screen: the full player. Null while nothing plays, or it plays in the mini-player. */
    val watching: PlaybackSession? get() = playback?.takeIf { it.presentation == PlayerPresentation.FULL }

    /** The session playing in the mini-player while the viewer browses, if one is. */
    val docked: PlaybackSession? get() = playback?.takeIf { it.presentation == PlayerPresentation.MINI }

    /**
     * Whether what is playing can step aside into a mini-player here: the shell can show its video surface in the
     * dock, and the device is not a television, whose player is the whole screen (docs/product/NAVIGATION.md, section 8).
     */
    val miniPlayerAvailable: Boolean get() = platform.docksVideo && !platform.television

    /** Whether what is playing can go on in the system's own window when Reflux is left ([Platform.systemPresentation]). */
    val systemPresentationAvailable: Boolean get() = platform.systemPresentation && !platform.television

    /**
     * How far a back gesture has gone (0 to 1) toward collapsing the full player into the mini-player, while one is in
     * progress. Only what is drawn follows it: the session changes when the gesture completes, so cancelling it leaves
     * nothing to restore (docs/engineering/PLAYER-SPEC.md, section 4.4).
     */
    var backPreview: Float? by mutableStateOf(null)

    /** The system is animating the window into its picture-in-picture (Android 15 and later): the player's controls have already left. Set by the shell. */
    var systemTransition: Boolean by mutableStateOf(false)

    /** Where the mini-player's picture is in the window, as its dock last laid it out; null while there is no dock. */
    internal var dockSlot: androidx.compose.ui.geometry.Rect? by mutableStateOf(null)

    /** Whether something covers the page, and with it the dock: a sheet, a picker, Quick View, the question of who is watching. */
    private val pageCovered: Boolean get() = covered

    /**
     * Where the shell's video surface goes now (see [VideoFrame]). Until the dock has been laid out the surface stays
     * where it is, so it moves once, to where it belongs.
     */
    val videoFrame: VideoFrame
        get() = when {
            docked == null -> VideoFrame.Full
            pageCovered -> VideoFrame.Hidden
            // It gives way to the keyboard, its slot with it: without this the picture took the whole window (B-169).
            dockGivesWay -> VideoFrame.Hidden
            // A dead picture is not left showing in the dock: the dock says what happened.
            docked?.error != null -> VideoFrame.Hidden
            else -> dockSlot?.let { VideoFrame.Docked(it) } ?: VideoFrame.Full
        }

    /**
     * The system's keyboard is up on a phone: it has half the screen, so what is typed into and what that finds have the rest (SEARCH-06).
     * The destinations and the mini-player step aside, playing on, until it is put away.
     */
    internal val typingOnPhone: Boolean get() = !layoutHasSidebar && textInputActive && systemKeyboardShown

    /**
     * The mini-player steps aside for the system's keyboard on every screen that has one, a tablet's too: pushed up by the keyboard it lay over
     * the search field and what was found (B-243). A tablet keeps its sidebar, which has room.
     */
    internal val dockGivesWay: Boolean get() = textInputActive && systemKeyboardShown

    /** An export that waits for the viewer's word: it does not all fit where they chose. */
    internal var exportQuestion by mutableStateOf<ExportQuestion?>(null)

    private var offlineShown by mutableStateOf(false)

    /** Whether the sheet about what is kept on the device is open. */
    var offlineOpen: Boolean
        get() = offlineShown
        set(value) {
            offlineShown = value
            if (!value) {
                offlineReview = null
                offlineScope = LibraryScope.Unified
            }
        }

    /** The work the offline sheet is proposing to keep, while it is reviewing one before it is downloaded. */
    var offlineReview: MediaId? by mutableStateOf(null)
        private set

    /** Where the work the sheet reviews was opened from: a source's page keeps that source's copy. */
    var offlineScope: LibraryScope by mutableStateOf(LibraryScope.Unified)
        private set

    /** Sources being checked or scanned because the user asked, so that their rows can say so. */
    var checking: Set<SourceId> by mutableStateOf(emptySet())
        private set

    /** The folder picker Reflux draws itself, while it is open (see [Platform.folderBrowser]). */
    var folderPicker: FolderPicker? by mutableStateOf(null)
        private set

    var searchQuery by mutableStateOf("")

    /** What Search found last, with what it was asked and by whom: there at once when Search is come back to from a title (B-339). */
    internal var searchFound: Triple<Any?, String, SearchModel>? = null

    /** A title was opened from Search's results; the next Search is the way back, and begins on that title. */
    internal var searchLeft = false

    /** What Search looks in: everything, or movies or shows alone (B-057). Kept for the session. */
    var searchScope by mutableStateOf(SearchScope.ALL)

    /** A short, transient message ("Its source isn't connected"). */
    var notice: String? by mutableStateOf(null)
        private set

    /** What can be done about [notice], where there is something: "Try again". */
    internal var noticeAction: NoticeAction? by mutableStateOf(null)
        private set

    /** What the background pipeline is doing, for a quiet progress indicator. */
    val activity: StateFlow<PipelineActivity> get() = activityShown ?: pipeline.activity

    /** The sources whose files are being read now. */
    internal val reading: StateFlow<Set<SourceId>> get() = pipeline.reading

    /** For layout tests: an activity held on screen for as long as it is looked at, instead of the pipeline's. */
    internal var activityShown: StateFlow<PipelineActivity>? by mutableStateOf(null)

    /** Whether titles and artwork could not be fetched last time; the library works without them. */
    val metadataUnreachable: StateFlow<Boolean> get() = pipeline.metadataUnreachable

    /** How the metadata provider in use asks to be credited, for the About page; null without one. */
    val metadataAttribution: ProviderAttribution? get() = pipeline.metadataAttribution

    /**
     * Media Atmosphere (docs/product/DESIGN.md): whether artwork may color the space around it. Off by default, so the
     * canonical page is neutral; the viewer's choice is kept with the library.
     */
    var mediaAtmosphere by mutableStateOf(false)
        private set

    /**
     * Whether Reflux may look up titles, descriptions, and artwork online (docs/product/METADATA.md, "Online lookups"). On
     * unless the viewer turned it off; off, what sources say and what was fetched before is all there is.
     */
    var onlineMetadata by mutableStateOf(true)
        private set

    /** Whether the build has a metadata provider to look things up in, which the switch above is about. */
    val hasMetadataProvider: Boolean get() = pipeline.hasProvider

    fun setOnlineMetadata(on: Boolean): Job {
        onlineMetadata = on
        return attempt("That couldn't be saved. Try again.") {
            read { this.setOnlineMetadata(on) }
            // Turned on, what was waiting for it is looked up now.
            if (on) refresh()
            invalidate()
        }
    }

    /**
     * Reads a work's details and artwork again (Identify's "Refresh details"): only when asked, and keeping
     * everything known when the catalog cannot be reached. Says what came of it.
     */
    fun refreshDetails(itemId: MediaId): Job = attempt("Details couldn't be refreshed. Try again.") {
        val result = withContext(background) { pipeline.refreshDetails(itemId) }
        notify(
            when (result) {
                MetadataRefresh.REFRESHED -> "Details and artwork refreshed"
                MetadataRefresh.UNREACHABLE -> "The catalog couldn't be reached. Nothing was changed."
                MetadataRefresh.NOT_FOUND -> "The catalog has nothing more for this."
                null -> "Online lookups are off."
            },
        )
        invalidate()
    }

    /**
     * The one way anything is felt (F-001, F-002): interface haptics and rumble off until the viewer turns them on (F-006),
     * every request checked here.
     */
    val haptics: Haptics by lazy { Haptics({ platform.deviceHaptics }, { platform.controllerRumble }, { library.currentTime() }) }

    /** The one way the menus are heard (F-007): on until the viewer turns them off. */
    val sounds: MenuSounds by lazy { kotlin.time.TimeSource.Monotonic.markNow().let { began -> MenuSounds({ platform.sounds }, { began.elapsedNow().inWholeMilliseconds }).apply { on = false } } }

    fun setMenuSounds(on: Boolean): Job {
        sounds.on = on
        if (on) sounds.play(MenuSound.CONFIRM)
        return attempt("That couldn't be saved. Try again.") { read { setSetting(MenuSounds.MENU_SOUNDS, if (on) "on" else "off") } }
    }

    /** The menu sounds' volume (AC-UX-29-4), heard at once at its new level, and kept for this device. */
    fun setMenuSoundsVolume(percent: Int): Job {
        val volume = percent.takeIf { it in MenuSounds.VOLUMES } ?: MenuSounds.DEFAULT_VOLUME
        sounds.volume = volume
        sounds.play(MenuSound.CONFIRM)
        return attempt("That couldn't be saved. Try again.") { read { setSetting(MenuSounds.MENU_SOUNDS_VOLUME, volume.toString()) } }
    }

    /** Whether the input being handled now came from a controller's buttons, for its rumble. */
    private var fromController = false

    /**
     * Feedback for [event] on whatever the viewer is using: a controller's motors when one is in the hand, the device's
     * vibration for a touch, nothing for a pointer, a keyboard, or a remote.
     */
    fun feel(event: HapticEvent) {
        if (event == HapticEvent.ERROR && menusAreHeard()) sounds.play(MenuSound.REFUSED)
        when {
            fromController || (input.modality == InputModality.DIRECTIONAL && input.controllerFamily != null && input.controllerFamily != ControllerFamily.TV_REMOTE) -> haptics.controller(event)
            input.modality == InputModality.TOUCH -> haptics.touch(event)
        }
    }

    /**
     * A move asked of a controller, felt on it (F-002): a light tick where focus went, a firmer one at the end of a row or a
     * page. Never for a keyboard, a remote, or a pointer, and nothing while a picture is playing (that is not here: playback
     * keeps its own keys).
     */
    private fun feelMove(moved: Boolean) {
        if (!fromController || moveFocus == null || moveWaits()) return
        haptics.controller(if (moved) HapticEvent.NAVIGATE else HapticEvent.BOUNDARY)
    }

    /** A controller's Select that took effect, felt on it as a confirmation (F-002). */
    private fun feelChoice(activated: Boolean) {
        if (activated && fromController) haptics.controller(HapticEvent.CONFIRM)
    }

    fun setInterfaceHaptics(on: Boolean): Job {
        haptics.interfaceOn = on
        if (on) haptics.touch(HapticEvent.TOGGLE)
        return attempt("That couldn't be saved. Try again.") { read { setSetting(Haptics.INTERFACE_HAPTICS, if (on) "on" else null) } }
    }

    fun setControllerRumble(on: Boolean): Job {
        haptics.rumbleOn = on
        if (on) haptics.controller(HapticEvent.TOGGLE) else haptics.stopRumble()
        return attempt("That couldn't be saved. Try again.") { read { setSetting(Haptics.CONTROLLER_RUMBLE, if (on) "on" else "off") } }
    }

    /**
     * Whether the controller's button hints are hidden (B-055), in browsing and in the player alike: LT hides them all, its
     * own included (the owner's walk, 2026-11-20), and LT brings them back. Kept across restarts. Shown by default.
     */
    var hintsHidden by mutableStateOf(false)
        private set

    /**
     * Whether the sidebar is shrunk to its icons (F-P1): Start (≡) on a controller, or Reflux's name at the head of the sidebar,
     * toggles it, and focus stays where it was; Y never does. Kept across restarts. Only a sidebar shrinks ([NavigationStyle.collapsible]); full by default.
     */
    var navigationCollapsed by mutableStateOf(false)
        private set

    /** Whether the navigation in view is one that shrinks (a sidebar beside the page); set by the shell. */
    internal var navigationCollapsible by mutableStateOf(false)

    fun toggleNavigationCollapsed(): Job {
        navigationCollapsed = !navigationCollapsed
        val collapsed = navigationCollapsed
        return attempt("That couldn't be saved. Try again.") { read { setSetting(NAVIGATION_COLLAPSED, if (collapsed) "collapsed" else null) } }
    }

    /** The setting of the open profile's that a search in Settings chose, by its row on the Profile page, until that page has gone to it. */
    internal var profileSettingAsked: String? by mutableStateOf(null)

    // Playback outputs (PLAY-01, PLAY-03, PERS-04-2): what this device sends on. Per device, off or automatic until chosen.

    /** The formats passed on to a receiver untouched; none until the viewer chooses (PLAY-01). */
    var passthroughFormats: Set<dev.reflux.core.playback.AudioCodec> by mutableStateOf(emptySet())
        private set

    /** Whether an HDR picture may leave for a display that shows it; the picture is converted to SDR until then (PLAY-03). */
    var hdrOutput: dev.reflux.core.playback.HdrOutputMode by mutableStateOf(dev.reflux.core.playback.HdrOutputMode.SDR)
        private set

    /** Turns passthrough of [format] on or off for this device, kept at once. */
    fun setPassthrough(format: dev.reflux.core.playback.AudioCodec, on: Boolean): Job {
        passthroughFormats = if (on) passthroughFormats + format else passthroughFormats - format
        val kept = passthroughFormats.map { it.name }.sorted().joinToString(",").ifEmpty { null }
        return attempt("That couldn't be saved. Try again.") { read { setSetting(PASSTHROUGH_FORMATS, kept) } }
    }

    /** Chooses whether HDR leaves for a display that shows it, kept at once. */
    fun setHdrOutput(mode: dev.reflux.core.playback.HdrOutputMode): Job {
        hdrOutput = mode
        return attempt("That couldn't be saved. Try again.") { read { setSetting(HDR_OUTPUT, if (mode == dev.reflux.core.playback.HdrOutputMode.AUTOMATIC) "automatic" else null) } }
    }

    private fun loadPlaybackOutputs() {
        scope.launch {
            runCatching { read { setting(PASSTHROUGH_FORMATS) to setting(HDR_OUTPUT) } }.getOrNull()?.let { (formats, hdr) ->
                passthroughFormats = formats.orEmpty().split(',').mapNotNull { name -> dev.reflux.core.playback.PassthroughPolicy.OFFERED.firstOrNull { it.name == name } }.toSet()
                hdrOutput = if (hdr == "automatic") dev.reflux.core.playback.HdrOutputMode.AUTOMATIC else dev.reflux.core.playback.HdrOutputMode.SDR
            }
        }
    }

    fun toggleHints(): Job {
        hintsHidden = !hintsHidden
        val hidden = hintsHidden
        return attempt("That couldn't be saved. Try again.") { read { setSetting(CONTROLLER_HINTS, if (hidden) "hidden" else null) } }
    }

    /**
     * Changes the open profile's Home layout and keeps it; Home follows at once (the library's revision moves on, as for any
     * change Home shows). The default is kept as nothing.
     */
    fun setHomeLayout(layout: dev.reflux.library.HomeLayout): Job = attempt("That couldn't be saved. Try again.") {
        read { setProfileSetting(dev.reflux.library.HomeLayout.KEY, if (layout.isDefault) null else layout.encode()) }
        revision++
    }

    /**
     * The open profile's subtitle style (RC 1 Part 2, J): read when playback starts (who is watching is known by then) and
     * changed from the player's Subtitle appearance list, which gives it to the engine at once.
     */
    var subtitleStyle by mutableStateOf(dev.reflux.core.playback.SubtitleStyle.DEFAULT)
        private set

    fun setSubtitleStyle(style: dev.reflux.core.playback.SubtitleStyle): Job {
        val kept = style.normalized()
        subtitleStyle = kept
        playback?.applySubtitleStyle(kept)
        return attempt("That couldn't be saved. Try again.") {
            read { setProfileSetting(dev.reflux.core.playback.SubtitleStyle.KEY, if (kept.isDefault) null else kept.encode()) }
        }
    }

    /**
     * The interface's size on this device (RC 1 Part 2, O), in percent: one of [uiScales], 100 by default. It scales everything
     * Reflux draws, as the system's own display scaling does, on top of it and of the system's text size; the picture and the
     * subtitles mpv draws are the engine's own and are not scaled.
     */
    var uiScale by mutableIntStateOf(100)
        private set

    fun setUiScale(percent: Int): Job {
        uiScale = uiScales.minBy { kotlin.math.abs(it - percent) }
        return attempt("That couldn't be saved. Try again.") { read {
            // A television keeps its choice under a name of its own, 100 too: what was chosen on the old scale is not read again.
            if (platform.television) setSetting(TV_SCALE, uiScale.toString()) else setSetting(UI_SCALE, if (uiScale == 100) null else uiScale.toString())
        } }
    }

    /** The sizes this device offers. */
    val uiScales: List<Int> get() = if (platform.television) TV_SCALES else UI_SCALES

    /** What the device's density is multiplied by: a television's 100 % is nine tenths of what it draws elsewhere (B-342). */
    val interfaceZoom: Float get() = uiScale / 100f * if (platform.television) TV_ZOOM else 1f

    /** Whether the next episode begins by itself when one ends: the open profile's choice, on until it is turned off. */
    var playsNextEpisode by mutableStateOf(true)
        private set

    fun setPlaysNextEpisode(on: Boolean): Job {
        playsNextEpisode = on
        return attempt("That couldn't be saved. Try again.") { read { setProfileSetting(NEXT_EPISODE, if (on) null else "off") } }
    }

    /** How long Home's featured title stays before the next: the open profile's choice. */
    var heroInterval by mutableStateOf(HeroInterval.USUAL)
        private set

    fun chooseHeroInterval(interval: HeroInterval): Job {
        heroInterval = interval
        return attempt("That couldn't be saved. Try again.") { read { setProfileSetting(HERO_INTERVAL, interval.takeIf { it != HeroInterval.USUAL }?.kept) } }
    }

    /** Whether Reflux's window can be seen: false while it is minimised or the app is out of sight. What moves by itself waits then. */
    var windowShown by mutableStateOf(true)

    fun setMediaAtmosphere(on: Boolean): Job {
        mediaAtmosphere = on
        // The open profile's own: another profile that never chose has the device's (PROF-05).
        return attempt("That couldn't be saved. Try again.") { read { setProfileSetting(MEDIA_ATMOSPHERE, if (on) "on" else "off") } }
    }

    // --- Updates (Phase 8: UPD-02, UPD-07, UPD-10, UPD-11). Everything is in UpdateController; this is only its place. ---
    /** The check for new versions, what it found and how far the update has come; never asked of a store build. */
    val updates: UpdateController by lazy {
        UpdateController(
            platform.updates, dev.reflux.core.update.ReleaseVersion.parse(platform.build.version),
            object : UpdateStore {
                override suspend fun get(key: String): String? = read { setting(key) }
                override suspend fun set(key: String, value: String?) = read { setSetting(key, value) }
            },
            { library.currentTime() }, scope,
        )
    }

    /** Volume and mute carry over from one playback session to the next. */
    internal var volume = 100
    internal var muted = false

    private var starting = false

    /** Whether an engine, and the surface it plays on, is being made for a playback on its way. */
    internal var makingEngine by mutableStateOf(false)
        private set
    private var releasing: Job? = null
    private var choosingFolder = false
    private var noticeJob: Job? = null
    private var watchJob: Job? = null

    /** Whether focus is in the page rather than in the navigation, for tests. */
    internal var focusInPageForTest: (() -> Boolean)? = null

    /** Starts keeping the library current: an initial refresh, then change and reconnect watching. */
    fun start() {
        // The kept Home is read from the moment the library is open, not when Home's composition asks: the first composition
        // keeps the interface's thread busy for most of a second on a phone, and a read asked for from it began after (HOME-11).
        if (navigator.current == Destination.Home && keptPages[listOf<Any?>("home")] == null) keptHomeAhead = scope.async { readKeptHome() }
        scope.launch { library.changes().collect { revision++ } }
        // A download's progress is something the places that show downloads follow: often enough to watch it
        // move, not so often that they reload for every megabyte, and without reloading every other screen.
        platform.offline?.let { offline ->
            scope.launch {
                offline.changes.collect {
                    downloadRevision++
                    delay(DOWNLOAD_PROGRESS_MS)
                }
            }
            // A transfer that stands still changes nothing, and what was said of its time left would stay: it is read once more then (B-320).
            scope.launch {
                offline.changes.collectLatest {
                    if (!offline.arriving) return@collectLatest
                    delay(Offline.STALLED_MS + 1_000)
                    downloadRevision++
                }
            }
        }
        platform.homeNetwork?.let { scope.launch { followHomeNetwork(it) } }
        scope.launch {
            // What was away when Reflux last ran has not been asked yet (B2-016); then it is.
            runCatching { read { forgetUnavailable { sources(it) != null } } }.onFailure { if (it is CancellationException) throw it else platform.report("Starting to check the sources failed", it) }
            // Coming back to Reflux asks only for what may have changed (PERF-05); the first time, that is everything.
            refresh { onRead -> pipeline.refreshChanges(onRead) }
            watchSources()
        }
    }

    private var keptHomeAhead: Deferred<KeptHomeAnswer>? = null

    /** The kept Home's read, begun at start when Home is the first page, or begun now: always the last one Home is to draw first. */
    internal suspend fun keptHome(): KeptHomeAnswer = (keptHomeAhead ?: scope.async { readKeptHome() }).also { keptHomeAhead = null }.await()

    private suspend fun readKeptHome(): KeptHomeAnswer {
        dev.reflux.core.diagnostics.StartTrace.mark("home kept read began")
        return try {
            read { activeProfile().let { viewer -> KeptHomeAnswer(viewer, keptHomeModel()) } }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Home then waits for its full read, as it did before anything was kept.
            platform.report("Reading the kept Home failed", e)
            KeptHomeAnswer(null, null)
        }.also { dev.reflux.core.diagnostics.StartTrace.mark("home kept read") }
    }

    /** Whether Home's content has been drawn: what a page's first read may wait for ([pageStateAfter]). */
    internal var homeIsShown by mutableStateOf(false)
        private set

    private var homeWasShown = false

    /** Home's content is on screen: the first time, the start has reached what the person waits for. */
    internal fun homeShown() {
        if (homeWasShown) return
        homeWasShown = true
        homeIsShown = true
        dev.reflux.core.diagnostics.StartTrace.usable("home")
        platform.homeShown()
    }

    private fun watchSources() {
        watchJob?.cancel()
        watchJob = pipeline.watch(scope + background)
    }

    /**
     * Runs [block] on the library, off the UI thread. A read that fails after its caller has gone away (the page was
     * left, the window closed) ends as the cancellation it is: the failure is no one's to report, and reported, it
     * would reach the window as an unhandled error. A library read cannot be interrupted, so it can still fail after
     * the caller was cancelled, which coroutines would otherwise surface instead of the cancellation.
     */
    internal suspend fun <T> read(block: suspend Library.() -> T): T = try {
        withContext(background) { library.block() }
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        throw e
    }

    /** Tells every screen that user state changed. */
    fun invalidate() {
        revision++
    }

    /**
     * Runs something the user asked for. If it fails, the user is told [failure] and the cause is reported,
     * so no action can end the application or fail without a word.
     */
    internal fun attempt(failure: String, action: suspend () -> Unit): Job = scope.launch {
        try {
            action()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            platform.report(failure, e)
            notify(failure)
        }
    }

    // Identify -----------------------------------------------------------------------------------

    /** Whether works can be identified here: the build includes a metadata provider to search. */
    val canIdentify: Boolean get() = pipeline.canIdentify

    internal suspend fun identifyCandidates(itemId: MediaId, title: String, year: Int?): List<ScoredCandidate> =
        withContext(background) { pipeline.identifyCandidates(itemId, title, year) }

    internal suspend fun identify(itemId: MediaId, candidate: MetadataCandidate): MediaId =
        withContext(background) { pipeline.identify(itemId, candidate) }

    internal suspend fun undoIdentification(itemId: MediaId): MediaId? =
        withContext(background) { pipeline.undoIdentification(itemId) }

    /** After Identify: the work, as it is now, opens in place of the pages that led there. */
    internal fun identified(from: MediaId, to: MediaId?) {
        navigator.leave { it is Destination.Identify || (it is Destination.Details && it.itemId == from) }
        to?.let { navigator.open(Destination.Details(it)) }
        invalidate()
    }

    // Library actions ----------------------------------------------------------------------------

    /** Whether a pull at the top of a page is checking the library for changes now (B-048). */
    var pullRefreshing by mutableStateOf(false)
        private set

    /**
     * A pull at the top of Home, Movies, or Shows (B-048): checks every source for what was added, removed, or changed,
     * through the same pipeline as Sources' refresh and the automatic checks, so what is already known (titles, artwork)
     * is not fetched again, and a source that cannot be reached keeps its works as they were. A pull while one is
     * running starts nothing new, and the pipeline joins a refresh already waiting its turn: no storm of scans. The sign
     * goes when every source has answered or been given up, and what came of it is said in its place (UX-23); titles and
     * pictures follow without a sign, and nothing shown is taken away.
     */
    fun pullToRefresh(): Job? {
        if (pullRefreshing) return null
        pullRefreshing = true
        haptics.touch(HapticEvent.CONFIRM)
        return refresh(
            onRead = { reports ->
                invalidate()
                pullRefreshing = false
                say(reports) { pullToRefresh() }
            },
        ) { pipeline.refresh(onRead = it) }.also { job -> job.invokeOnCompletion { pullRefreshing = false } }
    }

    /** What a refresh someone asked for came to. */
    private suspend fun say(reports: List<ScanReport>, again: () -> Unit) {
        val result = read { refreshResult(reports) }
        notify(result.message, NoticeAction("Try again", again).takeIf { result.canRetry })
    }

    /** Puts the system's question about the home network (SRC-10), after the viewer read why and chose Allow. */
    fun allowHomeNetwork(): Job = scope.launch { askForHomeNetwork() }

    internal suspend fun askForHomeNetwork() {
        platform.homeNetwork?.ask()
    }

    /** What could not be asked while the system kept Reflux from the home network is asked as soon as it is allowed, however it was. */
    private suspend fun followHomeNetwork(permission: HomeNetworkPermission) {
        var closed = permission.state.closed
        androidx.compose.runtime.snapshotFlow { permission.state.closed }.collect { now ->
            if (closed && !now) refresh()
            closed = now
        }
    }

    fun refresh(sourceId: SourceId? = null): Job = refresh { pipeline.refresh(sourceId, it) }

    private fun refresh(onRead: suspend (List<ScanReport>) -> Unit = {}, ask: suspend (suspend (List<ScanReport>) -> Unit) -> Unit): Job = scope.launch {
        val here = currentCoroutineContext()
        try {
            withContext(background) { ask { reports -> withContext(here.minusKey(Job)) { onRead(reports) } } }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            platform.report("Refreshing the library failed", e)
            notify(Problems.LIBRARY_NOT_UPDATED)
        }
        // A source that is back is a reason to try what was waiting for it.
        platform.offline?.let { offline -> withContext(background) { offline.retryWaiting() } }
        invalidate()
    }

    /**
     * Asks whether a source is there, and nothing more: after playback from it stopped, its state is a
     * question of its own. Unlike [checkSource] it does not read the source again: the playback that failed
     * is still open, and only playback stopping or finishing ends its session on a media server (a rescan
     * brings positions up to date with `updatePosition`, which leaves that session open).
     */
    fun checkAvailability(id: SourceId): Job = scope.launch {
        val source = sources(id) ?: return@launch
        if (id in checking) return@launch
        checking = checking + id
        try {
            withContext(background) { library.refreshAvailability(source) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            platform.report("Checking a source failed", e)
        } finally {
            checking = checking - id
        }
        invalidate()
    }

    /** Checks a source again and rescans it: "Refresh" on a source that is there, "Try again" on one that is not. */
    fun checkSource(id: SourceId): Job = scope.launch {
        if (id in checking) return@launch
        checking = checking + id
        try {
            refresh(
                onRead = { reports ->
                    checking = checking - id
                    say(reports) { checkSource(id) }
                },
            ) {
                platform.unlockSignIns()
                pipeline.refresh(id, it)
            }.join()
        } finally {
            checking = checking - id
        }
    }

    // Navigation ---------------------------------------------------------------------------------

    /** Whether this platform keeps copies, and so has a Downloads destination. */
    val keepsCopies: Boolean get() = platform.offline != null

    /**
     * The global destinations this platform has, every one that can be gone to: the library's, every pinned place (a hidden one
     * too, from Sources), then the utility area.
     */
    val destinations: List<Destination.Section> get() = LibraryDestinations + pins.map { it.destination } + utilityArea

    /** The utility area this platform and this profile have. */
    private val utilityArea: List<Destination.Section> get() =
        UtilityDestinations.filter { (it != Destination.Downloads || keepsCopies) && (mayManage || it != Destination.Sources) && (!isGuest || it != Destination.Settings) }

    /**
     * What a navigation down the side draws, in its order (D-83): the primary destinations, the places the profile put beside
     * them, then the utility area.
     */
    val navigationDestinations: List<Destination.Section> get() = PrimaryDestinations + navigationPlaces + utilityDestinations

    /** The places the profile put in its navigation, in its order: its pins that are not hidden, and Collections where it is shown. */
    val navigationPlaces: List<Destination.Section> get() {
        val shown = pins.filter { !it.pin.hidden }.associate { it.pin.scope to it.destination }
        return places.mapNotNull { scope -> if (scope == null) Destination.Collections.takeIf { navigation.collectionsShown } else shown[scope] }
    }

    /** The profile's places in its one order, its hidden ones too; null is Collections, wherever it is shown or not (B-348). */
    internal var places: List<dev.reflux.library.LibraryScope.OfSource?> by mutableStateOf(listOf(null))
        private set

    /** Every place in the order the navigation has them: what the motion between two of them follows. */
    internal val orderedPlaces: List<Destination.Section> get() = places.map { scope -> if (scope == null) Destination.Collections else Destination.Pinned(scope) }

    /** How the open profile arranged its navigation beyond its pins (D-83). */
    var navigation: dev.reflux.library.NavigationChoices by mutableStateOf(dev.reflux.library.NavigationChoices(false, dev.reflux.library.BarChoice.None, false))
        private set

    /**
     * A phone's bar, in its order. The place the profile chose for it is a part of the library, so it stands with Movies and Shows;
     * Search looks through all of them and ends the bar (B-343).
     */
    val barDestinations: List<Destination.Section> get() = PrimaryDestinations - Destination.Search + listOfNotNull(barDestination) + Destination.Search

    /** The place in a phone's bar that the profile chooses (D-83): one pinned place, Collections, or none. */
    val barDestination: Destination.Section? get() = when (val bar = navigation.bar) {
        dev.reflux.library.BarChoice.None -> null
        dev.reflux.library.BarChoice.Collections -> Destination.Collections
        is dev.reflux.library.BarChoice.Place -> Destination.Pinned(bar.scope).takeIf { place -> pins.any { it.destination == place } }
    }

    /** The open profile's pinned places, in its order (SRC-01). Only its own, and none while it is not known who is watching. */
    var pins: List<dev.reflux.library.PinnedPlace> by mutableStateOf(emptyList())
        private set

    /** The artwork the pins that have some are drawn with; a title that is gone has none, and its place its kind's mark. */
    internal var pinArt: Map<dev.reflux.library.LibraryScope.OfSource, dev.reflux.core.model.ArtworkLocator> by mutableStateOf(emptyMap())
        private set

    internal suspend fun loadPins() {
        val connections = platform.connections
        val (viewer, places, kinds) = read { Triple(activeProfile(), pinnedPlaces(), userSources().associate { it.id to (it.type to connections?.describe(it)?.kind) }) }
        val (choices, order) = read { navigationChoices() to pinList().places }
        val drawn = places.filter { it.pin.art != null }
        val art = if (drawn.isEmpty()) emptyMap() else read {
            drawn.mapNotNull { place -> entry(place.pin.art!!)?.let { cards(listOf(it)).single().poster }?.let { place.pin.scope to it } }.toMap()
        }
        if (activeProfile.let { it == null || it.id == viewer }) {
            pins = places
            this.places = order.filter { scope -> scope == null || places.any { it.pin.scope == scope } }
            pinArt = art
            sourceKinds = kinds
            navigation = choices
        }
    }

    private var sourceKinds: Map<SourceId, Pair<String, dev.reflux.core.source.ConnectionKind?>> by mutableStateOf(emptyMap())

    /** Whether [id] is a server or a share; null for a folder, which is not connected by address. */
    internal fun kindOf(id: SourceId): dev.reflux.core.source.ConnectionKind? = sourceKinds[id]?.second

    /** The type of [id] ([dev.reflux.library.SourceRecord.type]), for the mark it is drawn with; null while it is not known. */
    internal fun typeOf(id: SourceId): String? = sourceKinds[id]?.first

    internal fun pinned(scope: dev.reflux.library.LibraryScope.OfSource): Boolean = pins.any { it.pin.scope == scope }

    /** Puts [scope] in the navigation, after the others, or takes it out again. */
    internal fun setPinned(scope: dev.reflux.library.LibraryScope.OfSource, pinned: Boolean, /** What asks goes with the pin, and takes focus along. */ vanishes: Boolean = false): Job = attempt("That couldn't be changed. Try again.") {
        val name = read { placeName(scope) }
        when {
            !pinned -> {
                val place = pins.indexOfFirst { it.pin.scope == scope }
                val gone = pins.getOrNull(place)?.pin
                changePins { it.without(scope) }
                // The page of a pin goes with it (B-314): Home, where Undo stays too. Focus is Home's then, not the notice's.
                val leaves = navigator.current == Destination.Pinned(scope)
                if (leaves) go(Destination.Home)
                if (gone != null) notify("Unpinned", NoticeAction("Undo", undoes = true, takesFocus = vanishes && !leaves) {
                    attempt("That couldn't be changed. Try again.") {
                        if (pins.size >= PinList.LIMIT) notify("${PinList.LIMIT} places can be pinned. Unpin one in Sources first.")
                        else changePins { it.with(gone, place) }
                    }
                })
            }
            pins.size >= PinList.LIMIT -> notify("${PinList.LIMIT} places can be pinned. Unpin one in Sources first.")
            else -> {
                changePins { it.with(dev.reflux.library.Pin(scope.sourceId, scope.section, scope.folder, name.orEmpty())) }
                notify(if (layoutHasSidebar) "Pinned to the sidebar" else "Pinned")
            }
        }
    }

    internal fun movePin(scope: dev.reflux.library.LibraryScope.OfSource, by: Int): Job = attempt("That couldn't be changed. Try again.") { changePins { it.moved(scope, by) } }

    /** Puts the pinned places and Collections (null) in the order of [order] (B-348). */
    internal fun arrangePlaces(order: List<dev.reflux.library.LibraryScope.OfSource?>): Job = attempt("That couldn't be changed. Try again.") { changePins { it.arranged(order) } }

    /** One of the navigation's places moved past the next one that is shown, [by] −1 or +1. */
    internal fun movePlace(scope: dev.reflux.library.LibraryScope.OfSource?, by: Int): Job {
        val shown = navigationPlaces.map { (it as? Destination.Pinned)?.scope }
        val past = shown.getOrNull(shown.indexOf(scope) + by)
        if (scope !in shown || shown.indexOf(scope) + by !in shown.indices) return Job().apply { complete() }
        val order = places.toMutableList().apply { remove(scope) }
        order.add(order.indexOf(past) + (if (by > 0) 1 else 0), scope)
        return arrangePlaces(order)
    }

    /** Takes Collections out of the navigation from its own menu: its place is kept, and Undo puts it back. */
    internal fun unpinCollections() {
        val leaves = navigator.current == Destination.Collections
        setCollectionsShown(false)
        if (leaves) go(Destination.Home)
        notify("Collections is out of the navigation", NoticeAction("Undo", undoes = true, takesFocus = !leaves) { setCollectionsShown(true) })
    }

    /** Gives the pin of [scope] the mark [icon] (null: its kind's own), D-83. */
    fun setPinIcon(scope: dev.reflux.library.LibraryScope.OfSource, icon: dev.reflux.library.PinIcon?): Job =
        attempt("That couldn't be changed. Try again.") { changePins { list -> list.changed(scope) { it.copy(icon = icon?.key) } } }

    /** Draws the pin of [scope] with the artwork of [title], one of its own. */
    internal fun setPinArt(scope: dev.reflux.library.LibraryScope.OfSource, title: MediaId): Job =
        attempt("That couldn't be changed. Try again.") { changePins { list -> list.changed(scope) { it.drawnWith(title) } } }

    /** Shows or hides the pin of [scope] in the navigation, keeping it and its place (D-83). */
    fun setPinHidden(scope: dev.reflux.library.LibraryScope.OfSource, hidden: Boolean): Job =
        attempt("That couldn't be changed. Try again.") { changePins { list -> list.changed(scope) { it.copy(hidden = hidden) } } }

    /** What the phone bar holds beside the four destinations (D-83). */
    fun setBarChoice(choice: dev.reflux.library.BarChoice): Job =
        attempt("That couldn't be changed. Try again.") { read { setBarChoice(choice) }; loadPins() }

    /** Shows or hides Collections in the navigation (D-83). */
    fun setCollectionsShown(shown: Boolean): Job =
        attempt("That couldn't be changed. Try again.") { read { setCollectionsShown(shown) }; loadPins() }

    /**
     * One change to the pins at a time: each reads the list, changes it and writes it whole, off the main thread, so two at once
     * (a mark and a hide, pressed together) would each write over the other's (D-83). Reloading is inside, so what is shown
     * follows the last change.
     */
    private val pinChanges = kotlinx.coroutines.sync.Mutex()

    private suspend fun changePins(change: (PinList) -> PinList) = pinChanges.withLock {
        read { setPinList(change(pinList())) }
        loadPins()
    }

    /** Whether pins are in a navigation down the side here, for what pinning is called; the composition says. */
    internal var layoutHasSidebar: Boolean by mutableStateOf(true)

    /** How library pages are looked at now, before what is stored has been read again; of the open profile alone. */
    internal val pageViews = androidx.compose.runtime.mutableStateMapOf<String, dev.reflux.library.LibraryView>()

    /** Changes how [page] is looked at: on screen at once, and kept for the open profile. */
    internal fun setPageView(page: String, view: dev.reflux.library.LibraryView) {
        val viewer = activeProfile?.id
        pageViews[page] = view
        attempt("That couldn't be saved. Try again.") { read { if (viewer == null || activeProfile() == viewer) setLibraryView(page, view) } }
    }

    /** Opens the sort or filter of the library page on screen, for their keys; null where the page has none. */
    internal var pageControls: ((ViewPanel.Kind) -> Boolean)? = null

    /** What is open over a library page to sort or filter it (UX-26). */
    internal var viewPanel: ViewPanel? by mutableStateOf(null)
        private set

    internal fun openViewPanel(page: LibraryPage, kind: ViewPanel.Kind, anchor: androidx.compose.ui.geometry.Rect?) {
        if (watching != null || keyboard != null || covered) return
        viewPanel = ViewPanel(page, kind, anchor)
    }

    internal fun closeViewPanel() {
        viewPanel = null
    }

    /** What answers the directions, OK and Back while a row of the page is picked up to be moved; null while none is. */
    internal var arranging: ((SemanticAction) -> Boolean)? = null

    /** The sheet the page has open over itself, if any: drawn over everything, navigation included. */
    internal var pageSheet: PageSheet? by mutableStateOf(null)

    /** The utility area this platform has (docs/product/NAVIGATION.md, section 1), in its order. */
    val utilityDestinations: List<Destination.Section> get() = UtilityDestinations.filter { it in destinations }

    /** Goes to a global destination, or back to its top when it is the one already shown. */
    fun go(section: Destination.Section) {
        if (section !in destinations) return
        navigator.show(section)
    }

    /**
     * One of the utility area's destinations from Profile, where a phone keeps them (docs/product/NAVIGATION.md, sections 2
     * and 3): stacked above Profile, so Back comes back to it. From anywhere else it is the section, as [go].
     */
    fun openUtility(section: Destination.Section) {
        if (section !in destinations) return
        if (navigator.current == Destination.Profiles && section != Destination.Profiles) navigator.nest(section) else navigator.show(section)
    }

    /** The next or previous global destination, from the one the viewer is in; the ends do not wrap. */
    private fun step(by: Int): Boolean {
        // The navigation's own places, as drawn (D-83); Collections, where it is not drawn, is stepped on from where TV Shows is.
        val all = navigationDestinations
        val here = all.indexOf(navigator.section.let { if (it !in all && it == Destination.Collections) Destination.Shows else it })
        val next = all.getOrNull(here + by) ?: return false
        go(next)
        return true
    }

    /**
     * Moves focus to the navigation's current destination, where a television's Back goes first (docs/product/NAVIGATION.md,
     * section 2). Installed by the root composable; returns false when focus is already there or cannot move.
     */
    internal var focusNavigation: (() -> Boolean)? = null

    /** Puts focus where the page starts, when what had it is gone. */
    internal var focusPage: (() -> Boolean)? = null

    /**
     * Y's way to the navigation and back (F-P2), where the navigation is beside the page; null where it is not (a phone's
     * bottom bar) or nothing is shown. State, so the button prompts offer Y only where it does something.
     */
    internal var toggleNavigation: (() -> Boolean)? by mutableStateOf(null)

    // Sources ------------------------------------------------------------------------------------

    /** Opens Sources, or leaves it for Home when it is the destination already shown. */
    fun toggleSources() {
        if (navigator.section == Destination.Sources) navigator.show(Destination.Home) else go(Destination.Sources)
    }

    /**
     * Includes a source in the unified library, or leaves it out (docs/product/NAVIGATION.md, section 5). Nothing else about
     * it changes: it stays connected and can be browsed and played from its own page.
     */
    fun setSourceIncluded(id: SourceId, included: Boolean, name: String): Job = attempt("That couldn't be changed. Try again.") {
        read { setSourceIncluded(id, included) }
        notify(if (included) "$name is in your library." else "$name is no longer in your library. You can still open it from Sources.")
        invalidate()
    }

    /** One library of a source in the unified library, or not; it counts while its source is included. */
    fun setLibraryIncluded(id: SourceId, section: String, included: Boolean, name: String): Job = attempt("That couldn't be changed. Try again.") {
        read { setLibraryIncluded(id, section, included) }
        notify(if (included) "$name is in your library." else "$name is no longer in your library.")
        invalidate()
    }

    /**
     * A source was connected or signed in again: the flow that did it is left, the user is told, and the
     * library catches up by itself.
     */
    internal fun sourceConnected(id: SourceId, name: String, updated: Boolean) {
        navigator.leave(::partOfAdding)
        notify(if (updated) "$name is connected again." else "$name is connected. Your library is being updated.")
        invalidate()
        watchSources()
        refresh(id)
    }

    /** [id] is reached at [address] as well, and nothing else about it changed: it stays signed in, with its library. */
    internal fun addressAdded(id: SourceId, name: String, address: String) {
        navigator.leave(::partOfAdding)
        notify("$name can be reached at $address as well.")
        invalidate()
        checkSource(id)
    }

    private fun partOfAdding(destination: Destination) = destination is Destination.AddSource || destination is Destination.Connect

    // Offline ------------------------------------------------------------------------------------

    /** Opens the offline sheet on what Reflux would keep of [itemId], for the user to confirm. */
    fun reviewDownload(itemId: MediaId, scope: LibraryScope = LibraryScope.Unified) {
        offlineOpen = true
        offlineReview = itemId
        offlineScope = scope
    }

    private val decidingDownload = mutableSetOf<MediaId>()

    /**
     * What a tap on a Download control does: starts the download where nothing of [itemId] is kept or under way (a
     * failed or paused copy is tried again, a season only partly kept has the rest fetched), and opens the offline
     * sheet only where there is a copy to look after, one that is complete or in progress. [onSheet] runs just
     * before the sheet opens, for the caller to say where focus returns to. A second tap while the first is still
     * being decided is ignored, so it cannot plan the same download twice.
     */
    fun downloadOrManage(itemId: MediaId, scope: LibraryScope = LibraryScope.Unified, onSheet: () -> Unit = {}): Job {
        if (!decidingDownload.add(itemId)) return this.scope.launch { }
        return attempt(Problems.OFFLINE_NOT_PREPARED) {
            try {
                if (platform.offline == null) return@attempt
                if (read { managesCopy(itemId, scope) }) {
                    onSheet()
                    reviewDownload(itemId, scope)
                } else {
                    download(itemId, scope).join()
                }
            } finally {
                decidingDownload.remove(itemId)
            }
        }
    }

    /**
     * Keeps [itemId] for watching without its source: a film or an episode itself, every episode of a season,
     * the next few episodes of a show. What of it was paused or did not finish is picked up again. Which version
     * is Reflux's to work out; the user is told that it is happening, or why not.
     */
    fun download(itemId: MediaId, scope: LibraryScope = LibraryScope.Unified): Job = attempt(Problems.OFFLINE_NOT_PREPARED) {
        val offline = platform.offline ?: return@attempt
        platform.askForDownloadNotifications()
        val (plan, resumed) = withContext(background) {
            val plan = offline.planFor(listOf(itemId), scope)
            // Picked up before the new ones are queued: one paused the moment it was queued is the viewer's pause, and stays (B-318).
            val resumed = offline.resumeStopped(listOf(itemId), scope)
            offline.enqueue(plan)
            plan to resumed
        }
        notify(
            when {
                plan.downloads.isEmpty() && resumed > 0 -> Problems.OFFLINE_RESUMED
                // What was left out of a season is said where its episodes are listed; the rest is on its way.
                plan.downloads.isEmpty() -> plan.skipped.firstOrNull()?.let { Problems.offlineSkip(it.reason) } ?: Problems.NOTHING_TO_PLAY
                // Said before anything else: a copy that will play without sound is not what anyone expects of a download (B-230).
                plan.downloads.any { it.withoutSound } -> Problems.OFFLINE_PREPARING_WITHOUT_SOUND
                plan.downloads.any { it.madeToFit } -> Problems.OFFLINE_PREPARING_TO_FIT
                else -> Problems.OFFLINE_PREPARING
            },
        )
        invalidate()
    }

    /** Accepts what the offline sheet proposes. */
    fun prepareOffline(): Job = attempt(Problems.OFFLINE_NOT_PREPARED) {
        val offline = platform.offline ?: return@attempt
        platform.askForDownloadNotifications()
        val plan = withContext(background) { offline.suggest().also(offline::enqueue) }
        if (plan.downloads.isNotEmpty()) {
            notify(
                when {
                    plan.downloads.any { it.withoutSound } -> Problems.OFFLINE_PREPARING_WITHOUT_SOUND
                    plan.downloads.any { it.madeToFit } -> Problems.OFFLINE_PREPARING_TO_FIT
                    else -> Problems.OFFLINE_PREPARING
                },
            )
        }
        invalidate()
    }

    fun pauseDownload(id: String): Job = changeDownload { it.pause(id) }

    fun resumeDownload(id: String): Job = changeDownload { it.resume(id) }

    /** Opens Downloads, or leaves it for Home when it is the destination already shown. */
    fun toggleDownloads() {
        if (navigator.section == Destination.Downloads) navigator.show(Destination.Home) else go(Destination.Downloads)
    }

    private fun changeDownload(change: suspend (Offline) -> Unit): Job = attempt(Problems.DOWNLOAD_NOT_CHANGED) {
        val offline = platform.offline ?: return@attempt
        withContext(background) { change(offline) }
        invalidate()
    }

    /** Asks for a media folder and scans it. Everything after the choice is automatic. */
    fun addFolder(): Job = attempt(Problems.FOLDER_NOT_ADDED) {
        if (!managingNow()) return@attempt notify(Problems.MANAGER_ONLY)
        if (choosingFolder || folderPicker != null) return@attempt
        platform.folderBrowser?.let { browser ->
            // No picker of the platform's to hand over to: Reflux shows its own, over the same storage.
            choosingFolder = true
            val roots = try {
                browser.roots()
            } finally {
                choosingFolder = false
            } ?: return@attempt notify(Problems.STORAGE_NOT_ALLOWED)
            folderPicker = FolderPicker(this, browser, roots)
            return@attempt
        }
        choosingFolder = true
        val choice = try {
            platform.addMediaFolder()
        } finally {
            choosingFolder = false
        }
        folderChosen(choice)
    }

    internal fun closeFolderPicker() {
        folderPicker = null
    }

    internal suspend fun folderChosen(choice: FolderChoice) {
        // Read now, not from what the page last knew: a profile that may not has added nothing, whichever route the choice came by.
        if (!managingNow()) return notify(Problems.MANAGER_ONLY)
        Problems.folder(choice)?.let(::notify)
        when (choice) {
            is FolderChoice.Added -> {
                navigator.leave(::partOfAdding)
                invalidate()
                watchSources()
                refresh(choice.sourceId).join()
            }
            // Choosing it again is a fair way to ask for a rescan.
            is FolderChoice.AlreadyInLibrary -> refresh(choice.sourceId).join()
            FolderChoice.Cancelled, is FolderChoice.Unreadable, is FolderChoice.NotAFolder -> Unit
        }
    }

    /**
     * What plays from [id] stops, and its place is recorded, before that source is taken away: with a mini-player the
     * viewer can be in Sources while something plays.
     */
    private suspend fun stopPlayingFrom(id: SourceId) {
        if (playback?.playingFrom == id) finishPlayback()
    }

    fun removeSource(id: SourceId): Job = attempt("That source couldn't be removed.") {
        if (!managingNow()) return@attempt notify(Problems.MANAGER_ONLY)
        stopPlayingFrom(id)
        platform.removeSource(id)
        watchSources()
        invalidate()
    }

    /**
     * Forgets the sign-ins of [ids] that an earlier version left unprotected (B-303), once the person chose to. Their films stay,
     * and each asks to be signed in to again. What is left to do by hand is said when the servers have answered, or have not.
     */
    fun forgetOpenSignIns(ids: List<SourceId>): Job = attempt("The saved sign-ins couldn't be forgotten.") {
        if (!managingNow()) return@attempt notify(Problems.MANAGER_ONLY)
        val connections = platform.connections ?: return@attempt
        ids.forEach { stopPlayingFrom(it) }
        val signOuts = withContext(background) { ids.mapNotNull(connections::forgetOpen) }
        watchSources()
        invalidate()
        val outcomes = signOuts.map { it.await() }
        val forgot = if (ids.size == 1) "The saved sign-in is forgotten." else "The saved sign-ins are forgotten."
        notify(
            when {
                SignOut.UNCONFIRMED in outcomes -> "$forgot The server didn't confirm signing this device out. Sign it out on the server too."
                SignOut.NONE in outcomes -> "$forgot To be safe, change the share's password too."
                else -> forgot
            },
        )
    }

    /**
     * Stops reaching a server at one of its addresses (B-003); the source, its account, library, and other addresses
     * stay. A source's only address is not removed this way: removing the source is.
     */
    fun removeSourceAddress(id: SourceId, address: String): Job = attempt("That address couldn't be removed.") {
        if (!managingNow()) return@attempt notify(Problems.MANAGER_ONLY)
        val connections = platform.connections ?: return@attempt
        if (withContext(background) { connections.removeAddress(id, address) }) {
            invalidate()
            notify("Reflux no longer uses $address.")
        }
    }

    /** Takes [itemId] out of the active profile's favorites, whether or not anything can play it now (B-033). */
    fun removeFavorite(itemId: MediaId): Job = setFavorite(itemId, false)

    fun toggleFavorite(entry: LibraryEntry): Job = setFavorite(entry.item.id, !isFavorite(entry))

    /**
     * Adds a favorite, or takes it away (UX-03): shown at once, kept, and put back with a word if that failed. One taken away can be
     * undone for a while, which puts it back where it was among the others.
     */
    fun setFavorite(itemId: MediaId, favorite: Boolean): Job {
        feel(HapticEvent.TOGGLE)
        return mark(itemId, { it.copy(favorite = Pending(favorite)) }, { it.copy(favorite = null) }, "Your favorites couldn't be updated.") {
            // Added again while taking it away can still be undone: that is Undo as well, and puts it back where it was.
            val before = lastRemoved?.takeIf { favorite && it.first == itemId && noticeAction?.undoes == true && notice != null }
            val since = read { favoriteSince(itemId).also { setFavorite(itemId, favorite, before?.second) } }
            lastRemoved = if (favorite || since == null) null else itemId to since
            if (before != null) { notice = null; noticeAction = null }
            invalidate()
            if (!favorite && since != null) {
                notify("Removed from your favorites.", NoticeAction("Undo", undoes = true) {
                    attempt("Your favorites couldn't be updated.") {
                        marks.remove(itemId)
                        read { setFavorite(itemId, true, since) }
                        invalidate()
                        notify("Back in your favorites.")
                    }
                })
            }
        }
    }

    /** The favorite taken away last, and when it had been added. */
    private var lastRemoved: Pair<MediaId, Long>? = null

    /** A mark the viewer has just made, until the library's pages say the same: [saved] once it is kept. */
    internal data class Pending(val on: Boolean, val saved: Boolean = false)

    internal data class Marks(val watched: Pending? = null, val favorite: Pending? = null)

    /** What the viewer marked and the pages have not been read again with yet (UX-02): every surface shows it at once. */
    private val marks = androidx.compose.runtime.mutableStateMapOf<MediaId, Marks>()
    private val marking = kotlinx.coroutines.sync.Mutex()

    /** Home's layout page changes one thing at a time, each on what the one before it kept (B-227). */
    internal val homeEditing = kotlinx.coroutines.sync.Mutex()

    internal fun isFavorite(entry: LibraryEntry): Boolean = marks[entry.item.id]?.favorite?.on ?: entry.favorite
    internal fun isWatched(itemId: MediaId, known: Boolean): Boolean = marks[itemId]?.watched?.on ?: known

    /** The pages now say what was marked ([watched], [favorite], as they were read): nothing has to be held any more. */
    internal fun marksRead(itemId: MediaId, watched: Boolean?, favorite: Boolean?) {
        val held = marks[itemId] ?: return
        val left = held.copy(
            watched = held.watched?.takeUnless { it.saved && it.on == watched },
            favorite = held.favorite?.takeUnless { it.saved && it.on == favorite },
        )
        if (left == Marks()) marks.remove(itemId) else if (left != held) marks[itemId] = left
    }

    /** One after the other, so that several quick presses end as the last one left it; a failure takes the mark back. */
    private fun mark(itemId: MediaId, hold: (Marks) -> Marks, drop: (Marks) -> Marks, failure: String, save: suspend () -> Unit): Job {
        val held = hold(marks[itemId] ?: Marks())
        marks[itemId] = held
        return attempt(failure) {
            marking.lock()
            try {
                save()
                marks[itemId]?.let { now ->
                    marks[itemId] = now.copy(
                        watched = now.watched?.let { if (it === held.watched) it.copy(saved = true) else it },
                        favorite = now.favorite?.let { if (it === held.favorite) it.copy(saved = true) else it },
                    )
                }
            } catch (e: Exception) {
                marks[itemId]?.let { marks[itemId] = drop(it) }
                throw e
            } finally {
                marking.unlock()
            }
        }
    }

    /**
     * Makes [versionId] the version Play always uses for [itemId] ("Always play this"), or with null lets Best
     * Version choose again ("Let Reflux choose").
     */
    fun pinVersion(itemId: MediaId, versionId: VersionId?): Job = attempt("That choice couldn't be saved.") {
        read { pinVersion(itemId, versionId) }
        invalidate()
        notify(if (versionId != null) "Play will always use this version." else "Play will choose the best version for this device.")
    }

    /**
     * Marks a work watched or unwatched here and on every source that keeps its own watch state. A show or a season says how many
     * episodes that changed, and can be put back as it was, each episode as it had been (DETAIL-01).
     */
    fun setWatched(itemId: MediaId, watched: Boolean): Job {
        feel(HapticEvent.TOGGLE)
        val kept = kotlinx.coroutines.CompletableDeferred<Unit>()
        var before: WatchSnapshot? = null
        return mark(itemId, { it.copy(watched = Pending(watched)) }, { it.copy(watched = null) }, "That couldn't be marked as ${if (watched) "watched" else "unwatched"}.") {
            // Sources are told in their own time, and in order: what is seen never waits for a server.
            scope.launch {
                try {
                    read {
                        before = watchSnapshot(itemId).takeIf { item(itemId).let { it is Show || it is Season } }
                        setWatchedEverywhere(itemId, watched, kept = { kept.complete(Unit) }, sources = sources)
                    }
                } catch (e: CancellationException) {
                    kept.cancel(e)
                    throw e
                } catch (e: Exception) {
                    if (!kept.completeExceptionally(e)) platform.report("Telling a source what was watched failed", e)
                }
            }
            kept.await()
            invalidate()
            before?.let { snapshot ->
                val changed = snapshot.changedBy(watched)
                if (changed > 0) {
                    notify(
                        (if (changed == 1) "1 episode" else "$changed episodes") + " marked as ${if (watched) "watched" else "unwatched"}.",
                        NoticeAction("Undo", undoes = true) { undoWatched(itemId, snapshot, wasWatched = !watched) },
                    )
                }
            }
        }
    }

    /** Puts every episode of [itemId] back as [snapshot] has it. */
    private fun undoWatched(itemId: MediaId, snapshot: WatchSnapshot, wasWatched: Boolean): Job {
        val kept = kotlinx.coroutines.CompletableDeferred<Unit>()
        return mark(itemId, { it.copy(watched = Pending(wasWatched)) }, { it.copy(watched = null) }, "That couldn't be undone.") {
            scope.launch {
                try {
                    read { restoreWatch(snapshot, sources, kept = { kept.complete(Unit) }) }
                } catch (e: CancellationException) {
                    kept.cancel(e)
                    throw e
                } catch (e: Exception) {
                    if (!kept.completeExceptionally(e)) platform.report("Telling a source what was watched failed", e)
                }
            }
            kept.await()
            invalidate()
            notify("Back as it was.")
        }
    }

    // Playback -----------------------------------------------------------------------------------

    /**
     * Plays a work: a movie or episode directly, a show from its Next Up episode (or its first).
     *
     * @param versionId a specific version instead of Best Version.
     * @param resume false starts from the beginning.
     * @param scope where it is played from: a source's page plays that source's copy (docs/product/NAVIGATION.md, section 4).
     */
    fun play(itemId: MediaId, versionId: VersionId? = null, resume: Boolean = true, scope: LibraryScope = LibraryScope.Unified): Job = attempt("This couldn't be played right now.") {
        // The full player is in the way of everything, so nothing is started from under it. What plays in the
        // mini-player gives way to what the viewer chose next: one session, never two.
        if (watching != null || starting) return@attempt
        starting = true
        try {
            // One engine and one video surface at a time: the player that was just closed is gone first.
            awaitRelease()
            val playable = read { playableFor(itemId, scope) } ?: return@attempt notify(Problems.NOTHING_TO_PLAY)
            // Play on what is already playing beside the page is the way back to it, not a second start.
            docked?.takeIf { versionId == null && resume && it.entry?.item?.id == playable }?.let { return@attempt it.expand() }
            val plan = read { planPlayback(playable, platform.device, sources, versionId, resume, preferences = viewer, scope = scope) }
                ?: return@attempt notify(read { unplayableReason(playable, platform.device, sources, viewer, scope) })
            if (!platform.canPlay) return@attempt notify(Problems.noEngine(platform.playbackSetupHint))
            // Only now that there is something to play instead: what was in the mini-player ends, its place recorded.
            if (playback != null) finishPlayback()
            makingEngine = true
            val player = platform.createPlayer() ?: run {
                platform.report("The playback engine is installed but could not be started")
                return@attempt notify(Problems.PLAYBACK_DID_NOT_START)
            }
            val session = PlaybackSession(this@AppState, player, scope)
            // How this profile likes its subtitles, before the first line shows.
            subtitleStyle = runCatching { read { dev.reflux.core.playback.SubtitleStyle.decode(profileSetting(dev.reflux.core.playback.SubtitleStyle.KEY)) } }
                .getOrDefault(dev.reflux.core.playback.SubtitleStyle.DEFAULT)
            session.applySubtitleStyle(subtitleStyle)
            try {
                session.load(plan)
            } catch (e: Exception) {
                session.close()
                throw e
            }
            playback = session
        } finally {
            starting = false
            makingEngine = false
        }
    }

    /**
     * Continues a work chosen outside Reflux (the launcher's Watch Next row): what was playing stops, the
     * work's details page opens, and it plays as Play there would, from the work's own place. Should it not
     * play (its source is away), the details page is where the user is left, with the reason.
     */
    fun continueFromOutside(itemId: MediaId, profile: ProfileId? = null): Job {
        // A card says who is watching: the question asked at start is not asked over it.
        continuedFromOutside = true
        return continueFromOutsideIn(itemId, profile)
    }

    private fun continueFromOutsideIn(itemId: MediaId, profile: ProfileId?): Job = scope.launch {
        // What was open over the page is not what was asked for, and would be in front of it: the PIN, or the player.
        closePanels()
        // A card opens in the profile whose Continue Watching it was, without asking who is watching; a profile that
        // has a PIN now is opened with it first (docs/product/WATCH_STATE.md, "Profiles").
        loadProfiles()
        val target = profile?.let { id -> profiles.firstOrNull { it.id == id } } ?: activeProfile
        when {
            target == null -> Unit
            target.hasPin && !(target.active && unlocked) -> return@launch run { profileGate = ProfileGate.Unlock(target, required = true, then = itemId) }
            !target.active -> becomeProfile(target)
            else -> profileGate = null
        }
        // Only what this profile can see is opened: a link naming anything else shows nothing of it.
        if (!read { seenByActiveProfile(itemId) }) return@launch notify(Problems.NOTHING_TO_PLAY)
        playback?.close()
        closePanels()
        navigator.show(Destination.Home)
        navigator.open(Destination.Details(itemId))
        play(itemId).join()
    }

    /** An engine that will not let go is left behind rather than waited for; nothing may hang on it. */
    private suspend fun awaitRelease() {
        releasing?.let { release ->
            if (withTimeoutOrNull(RELEASE_PATIENCE_MS) { release.join() } == null) platform.report("The previous playback engine did not shut down in time")
        }
    }

    /**
     * Ends what is playing, and what has only just stopped: a player closed a moment ago may still be letting go of
     * its video surface, and an application that leaves then takes the surface from under the engine (libmpv 0.37
     * aborts the process on X11).
     */
    suspend fun finishPlayback() {
        playback?.close()?.join()
        awaitRelease()
    }

    internal fun playbackClosed(session: PlaybackSession, release: Job) {
        // What the support report says about the last playback (docs/release/RELEASE.md, "Diagnostics export").
        runCatching { session.report() }.getOrNull()?.takeIf { it.isNotEmpty() }?.let { lastPlayback = it }
        if (playback === session) playback = null
        releasing = release
    }

    // Support ------------------------------------------------------------------------------------

    /** How the most recent playback went, kept until the next one ends; never stored. */
    private var lastPlayback: List<PlaybackReport.Line> = emptyList()

    /** Whether a support report can be handed to the person on this platform. */
    val canSaveSupportReport: Boolean get() = platform.supportReports != null

    /**
     * A support report of this moment, for a bug report (docs/release/RELEASE.md, "Diagnostics export"): the build, the
     * platform, what the device plays, each source's kind and state, the last playback, and the recent problems.
     * Titles, source names, addresses, and user names are given to it as words to remove; it removes the rest by shape.
     */
    suspend fun supportReport(now: String): SupportReport {
        val (sources, titles) = read {
            // The open profile's view: another profile's accounts are not this viewer's to report (docs/product/WATCH_STATE.md, "Profiles").
            val records = visibleSources()
            records.map { record ->
                val scope = LibraryScope.OfSource(record.id)
                SupportReport.SourceSummary(
                    kind = sourceKind(record.type), availability = record.availability.name, included = record.included,
                    signInRequired = record.signInRequired, works = movies(scope).size + shows(scope).size,
                )
            } to privateWords()
        }
        val playing = playback?.report().orEmpty().ifEmpty { lastPlayback }
        return SupportReport(
            build = platform.build, generatedAt = now,
            // How many profiles there are, never who: names are the viewers' own (docs/product/WATCH_STATE.md, "Profiles").
            environment = platform.platformFacts + SupportReport.Fact("Profiles", read { profiles() }.size.toString()),
            capabilities = SupportReport.capabilities(platform.device), sources = sources,
            playback = playing.map { SupportReport.Fact(it.heading, it.text) },
            log = runCatching { platform.recentProblems() }.getOrDefault(emptyList()).takeLast(SUPPORT_LOG_LINES),
            privateValues = titles,
        )
    }

    /** A source's kind in a report: what it is, never what it is called. */
    private fun sourceKind(type: String): String = when (type) {
        "local", "android-folder" -> "Folder"
        "downloads" -> "Downloads"
        "jellyfin" -> "Jellyfin"
        "plex" -> "Plex"
        "smb" -> "SMB share"
        "webdav" -> "WebDAV share"
        else -> "Other"
    }

    /** Makes a support report and hands it to the person; says where it went, or that it could not be made. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    fun saveSupportReport(): Job = attempt("The support report couldn't be saved. Try again.") {
        val outlet = platform.supportReports ?: return@attempt
        val now = kotlin.time.Clock.System.now().toString().take(19) + "Z"
        val text = supportReport(now).render()
        notify(outlet.deliver("reflux-support-${now.filter(Char::isDigit).take(8)}-${now.filter(Char::isDigit).drop(8).take(6)}.txt", text))
    }

    /** Opens the support page, or says its address where nothing can open it. */
    fun openSupport() {
        if (!platform.openLink(SUPPORT_URL)) notify("Support and feedback: ${SUPPORT_URL.removePrefix("https://")}")
    }

    private fun Library.playableFor(itemId: MediaId, scope: LibraryScope): MediaId? = when (val item = item(itemId)) {
        is Movie, is Episode -> item.id
        is Show -> showDetail(item.id, scope)?.let { detail ->
            detail.nextUp?.id ?: (detail.seasons.firstOrNull { it.season.number > 0 } ?: detail.seasons.firstOrNull())
                ?.episodes?.firstOrNull()?.item?.id
        }
        is Season -> showDetail(item.showId, scope)?.seasons?.firstOrNull { it.season.id == item.id }?.let { season ->
            (season.episodes.firstOrNull { it.watchState?.completed != true } ?: season.episodes.firstOrNull())?.item?.id
        }
        null -> null
    }

    /** What each source really declares, which decides what can reach this device through it. */
    internal val sourceCapabilities: (SourceId) -> Set<dev.reflux.core.source.SourceCapability> = { sources(it)?.descriptor?.capabilities.orEmpty() }

    /** The viewer's languages, which decide which audio a version would play. */
    internal val viewer: TrackPreferences get() = playbackLanguages.over(platform.preferredLanguages)

    /** Takes back what the notice on screen tells of. Returns false when there is nothing to take back. */
    private fun undo(): Boolean {
        val action = noticeAction?.takeIf { notice != null && it.undoes } ?: return false
        notice = null
        noticeAction = null
        action.run()
        return true
    }

    /** Shows [message] briefly; longer messages, and those with something to do about them, stay long enough. */
    fun notify(message: String) = notify(message, null)

    internal fun notify(message: String, action: NoticeAction?) {
        notice = message
        noticeAction = action
        noticeJob?.cancel()
        noticeJob = scope.launch {
            delay((if (action != null) NOTICE_WITH_ACTION_MS else NOTICE_MS) + NOTICE_MS_PER_CHARACTER * (message.length - NOTICE_SHORT_LENGTH).coerceAtLeast(0))
            notice = null
        }
    }

    /** What changed in this version, open over the page. */
    var releaseNotesOpen by mutableStateOf(false)
        private set

    private var toldOfUpdate = false

    /** Whether the viewer is still to be told that Reflux is a newer one than last time: once, where the build has the words for it (UPD-10). */
    val updateToTell: Boolean get() = !toldOfUpdate && updates.upgradedFrom != null && updates.whatsNew != null

    /** Says so in a notice that leads to what changed, and leaves by itself; Settings goes on offering it until it was opened. */
    fun tellOfUpdate() {
        if (!updateToTell) return
        toldOfUpdate = true
        notify("Reflux was updated to ${platform.build.version}", NoticeAction("See what's new", takesFocus = true, opens = true) { openReleaseNotes() })
    }

    /** A newer version, or one that is ready: said in the same kind of notice, which leads to its place in Settings (UPD-02). */
    fun tellOfNewVersion() {
        val message = updates.toTell ?: return
        updates.told()
        notify(message, NoticeAction("See update", takesFocus = true, opens = true) {
            notice = null
            navigator.open(Destination.SettingsPage(SettingsCategory.ABOUT, at = "updates"))
        })
    }

    fun openReleaseNotes() {
        if (updates.whatsNew == null) return
        notice = null
        updates.whatsNewSeen()
        releaseNotesOpen = true
    }

    fun closeReleaseNotes() {
        releaseNotesOpen = false
    }

    // Input --------------------------------------------------------------------------------------

    private val modality = InputModalityTracker(if (platform.startsWithTouch) InputModality.TOUCH else InputModality.POINTER, platform.television)

    /** How the user is interacting right now; the layout follows it (the controller morph). */
    var input: InputState by mutableStateOf(modality.state)
        private set

    /** Whether a finger or a mouse's button is down: the page keeps its sizes until it is let go, so nothing moves from under it (B-297). */
    var pressing: Boolean by mutableStateOf(false)

    /**
     * Whether to say what the buttons in the user's hand do. A controller's are named for where they sit
     * and need it; a remote's are named for what they do and do not.
     */
    val namesButtons: Boolean get() = input.modality == InputModality.DIRECTIONAL && input.controllerFamily != ControllerFamily.TV_REMOTE

    /**
     * Set while a text field has focus, so typing is never taken for shortcuts. Every field reports it itself
     * (`Modifier.textEntry`, through [editing]); no screen sets it (B-019 to B-021).
     */
    var textInputActive by mutableStateOf(false)

    /**
     * Whether the system's on-screen keyboard is up (the Android shell says so from its insets). A phone's bottom bar
     * steps aside only while it is: a field that still has focus after the keyboard was put away keeps its page's
     * navigation (B-036).
     */
    var systemKeyboardShown by mutableStateOf(false)

    /** The fields with focus now: typing is active while any has it. */
    internal val editing = dev.reflux.ui.components.TextEditing { textInputActive = it }

    /**
     * The Reflux keyboard, while a controller or a remote types into a field with it (B-023). It is above everything,
     * the question of who is watching included, and takes every direction, confirm, and Back until it closes.
     */
    var keyboard: KeyboardSession? by mutableStateOf(null)
        private set

    /**
     * Where the Reflux keyboard is drawn. [KeyboardPlacement.DOCKED] is the product's (DECISIONS.md, 2026-11-24);
     * [KeyboardPlacement.BELOW_FIELD] exists only so the alternative can be measured beside it (RC 1 Part 2, C1,
     * `KeyboardPlacementTest`): no setting or input reaches it, and nothing keeps it.
     */
    internal var keyboardPlacement by mutableStateOf(KeyboardPlacement.DOCKED)

    /** The Reflux keyboard's top edge in the window (root px) while it is shown, for what must stay above it (B2-014). */
    internal var keyboardTop: Float? by mutableStateOf(null)

    /** Which of the keyboard's presentations is shown, decided with hysteresis while it is open (F-P4, §7). */
    private var keyboardArbiter: dev.reflux.core.input.KeyboardModeArbiter? = null

    /** The library's film and show titles, read when a search keyboard opens, for its completions (D2). */
    private var completionTitles: List<String> = emptyList()

    /**
     * Opens the Reflux keyboard for a field: as the controller's grid, or, where a pointer is the input in use on a desk
     * (Windows, Linux), as a keyboard in the system's own layout (F-P4, D3; US with a note where it cannot be read).
     */
    fun openKeyboard(request: KeyboardRequest) {
        val desk = platform.deskKeyboard && !platform.television
        val mode = if (desk && input.modality == InputModality.POINTER) KeyboardMode.POINTER else KeyboardMode.CONTROLLER
        val system = if (desk) runCatching { platform.keyboardLayout() }.getOrNull() else null
        keyboard = KeyboardSession(request, mode, system ?: KeyboardLayouts.US, if (desk && system == null) "US layout" else null)
        keyboardArbiter = dev.reflux.core.input.KeyboardModeArbiter(
            if (mode == KeyboardMode.POINTER) dev.reflux.core.input.KeyboardModeArbiter.Mode.POINTER else dev.reflux.core.input.KeyboardModeArbiter.Mode.CONTROLLER,
        )
        if (request.kind == InputKind.SEARCH) scope.launch {
            completionTitles = runCatching { read { (movies() + shows()).map { it.item.title }.distinct() } }.getOrDefault(emptyList())
        }
    }

    /**
     * The title completions for [query] (owner's decision D2): titles from the library only, no network and no metadata
     * request; case- and accent-insensitive; titles starting with it first, then titles with a word starting with it;
     * at most [limit]. Empty for an empty query.
     */
    fun completionsFor(query: String, limit: Int): List<String> {
        val wanted = dev.reflux.core.identify.TitleText.key(query.trim())
        if (wanted.isEmpty()) return emptyList()
        val scored = completionTitles.mapNotNull { title ->
            val folded = dev.reflux.core.identify.TitleText.key(title)
            when {
                folded == wanted -> null
                folded.startsWith(wanted) -> 0 to title
                folded.split(' ').any { it.startsWith(wanted) } -> 1 to title
                else -> null
            }
        }
        return scored.sortedWith(compareBy<Pair<Int, String>> { it.first }.thenBy { it.second.length }.thenBy { it.second }).take(limit).map { it.second }
    }

    /** A completion chosen by a pointer or a finger: it fills the field; the keyboard stays open (D2). */
    fun completeOnKeyboard(index: Int) {
        val session = keyboard ?: return
        session.complete(index)
    }

    /** The pointer travelled [dp] over the keyboard: the desk presentation once that is clearly deliberate (§7). */
    fun keyboardPointerTravel(dp: Float) {
        val session = keyboard ?: return
        if (!platform.deskKeyboard || platform.television) return
        if (keyboardArbiter?.pointerMoved(dp, overKeyboard = true, nowMs = UiClock.nowMs()) == true) {
            session.show(KeyboardMode.POINTER)
            // The hints change with the keyboard, not later on a click: a hints bar leaving under a press moved the keys away
            // from the pointer before its release, and that first click typed nothing (the owner's walk, 2026-11-20).
            if (input.modality != InputModality.POINTER) input = modality.onSignal(InputSignal.PointerClick)
        }
    }

    private fun showKeyboardFor(controller: Boolean) {
        val session = keyboard ?: return
        val arbiter = keyboardArbiter ?: return
        val now = UiClock.nowMs()
        if (controller) {
            if (arbiter.controllerPressed(now) || session.mode != KeyboardMode.CONTROLLER) session.show(KeyboardMode.CONTROLLER)
        } else if (platform.deskKeyboard && !platform.television) {
            if (arbiter.clicked(now) || session.mode != KeyboardMode.POINTER) session.show(KeyboardMode.POINTER)
        }
    }

    /** Closes the Reflux keyboard, only if it is [field]'s when one is named. The field keeps focus and its text. */
    fun closeKeyboard(field: Any? = null) {
        if (field == null || keyboard?.request?.field === field) {
            keyboard = null
            keyboardArbiter = null
        }
    }

    /** A key of the Reflux keyboard pressed where it is, by a finger or a pointer. */
    fun pressKey(row: Int, column: Int) {
        val session = keyboard ?: return
        session.choose(row, column)
        pressKey(session.selected)
    }

    /**
     * [key] pressed where it is drawn, by a pointer or a finger: typed as drawn when it was pressed, then the desk
     * presentation is shown where there is one (§7: the click types the key under it, then the morph runs).
     */
    fun pressKey(key: KeyboardKey) {
        val session = keyboard ?: return
        val outcome = session.click(key)
        showKeyboardFor(controller = false)
        when (outcome) {
            KeyboardSession.Outcome.DONE -> {
                keyboard = null
                session.request.done()
            }
            KeyboardSession.Outcome.HIDE -> keyboard = null
            else -> Unit
        }
    }

    /** A semantic action while the Reflux keyboard is open: its own, Back to close it, and only media beside it. */
    private fun typeOnKeyboard(session: KeyboardSession, action: SemanticAction): Boolean {
        if (action == SemanticAction.BACK) {
            keyboard = null
            return true
        }
        if (action in DOCKED_ACTIONS && action != SemanticAction.MINI_PLAYER) return docked?.handle(action) ?: true
        if (action == SemanticAction.FULLSCREEN) return true
        // A controller's or a remote's press shows the controller's grid (§7), with focus mapped by key (§9), and acts at once
        // (the owner's walk, 2026-11-20: a first A that only revealed focus read as a key that did not work).
        showKeyboardFor(controller = true)
        when (session.handle(action)) {
            KeyboardSession.Outcome.DONE -> {
                keyboard = null
                session.request.done()
            }
            KeyboardSession.Outcome.HIDE -> keyboard = null
            KeyboardSession.Outcome.EDGE -> {
                keyboardEdge = true
                if (fromController) haptics.controller(HapticEvent.BOUNDARY)
            }
            KeyboardSession.Outcome.HANDLED -> Unit
        }
        return true
    }

    /**
     * A physical keyboard's key while the Reflux keyboard is open, off a television (owner's decision D5): a separate
     * way to type. It never presses, lights or moves a virtual key, and never changes the presentation; letters and
     * arrows are the field's. Enter finishes (or chooses the completion it is on), Escape closes (or leaves the
     * completions), and Tab moves along the completions.
     */
    private fun physicalKeyOnKeyboard(session: KeyboardSession, key: Key): Boolean {
        val at = session.completion
        return when (key) {
            Key.TAB -> if (at == null) session.enterCompletions(0) else session.enterCompletions((at + 1) % session.completions.size.coerceAtLeast(1))
            Key.ARROW_LEFT -> at != null && session.enterCompletions((at - 1).coerceAtLeast(0))
            Key.ARROW_RIGHT -> at != null && session.enterCompletions(at + 1)
            Key.ARROW_UP, Key.ARROW_DOWN -> at != null && true.also { session.leaveCompletions() }
            Key.ENTER -> {
                if (at != null) {
                    session.complete(at)
                    session.leaveCompletions()
                } else {
                    keyboard = null
                    session.request.done()
                }
                true
            }
            Key.ESCAPE -> {
                if (at != null) session.leaveCompletions() else keyboard = null
                true
            }
            // Media keys still reach what is playing beside the keyboard.
            else -> InputMapping.map(key, InputContext.TEXT_ENTRY)?.takeIf { it in DOCKED_ACTIONS }?.let(::dispatch) ?: false
        }
    }

    /** Toolkit focus, as far as semantic actions need it. Installed by the root composable. */
    internal var moveFocus: ((SemanticAction) -> Boolean)? = null
    internal var clearFocus: (() -> Unit)? = null

    /** The page on which Back let go of a text field: nothing there takes focus again by itself, or the next Back would let go of it again. */
    internal var letGoOn: Destination? = null
    internal var activateFocused: (() -> Boolean)? = null

    /**
     * Asks the toolkit for its keyboard input mode, the one in which focus is shown and moves. Installed by the root
     * composable. On Android a touch leaves the window in touch mode, where nothing a finger presses can take focus, and
     * only a directional key passing through the window takes it out; a controller's D-pad and sticks are positions, not
     * keys, so without this a controller picked up after a touch moved nothing (B-155).
     */
    internal var keyboardInputMode: () -> Unit = {}

    /** Installed by the root composable; the platform calls [focusPlacedByPlatform] when it, not the viewer, gave focus. */
    internal var focusPlacedByPlatform: () -> Unit = {}

    /**
     * The platform gave focus to the first control it found, on its own (B-155): Android does whenever the focused control
     * goes, outside touch mode. That focus is no choice of the viewer's; the next direction starts the page instead.
     */
    fun onFocusPlacedByPlatform() = focusPlacedByPlatform()

    /**
     * The player is one context, everything with focus and lists another: browsing, and the player's menus. The Reflux
     * keyboard is a third, above both while it is open.
     */
    private val context: InputContext
        get() = when {
            keyboard != null -> InputContext.TEXT_ENTRY
            watching?.menu == null && watching != null -> InputContext.PLAYBACK
            else -> InputContext.BROWSE
        }

    /** Reports raw input evidence (pointer travel, touches, controller use) from the shell or the UI. */
    fun onSignal(signal: InputSignal) {
        // Any input, a controller's included, starts a PIN profile's idle time again (PROF-07).
        noteActivity()
        // A press the window lost sight of (it was left while a finger was down) does not hold the page for a key or a controller.
        if (signal is InputSignal.KeyPress || signal is InputSignal.GamepadButtonPress || signal is InputSignal.GamepadAxis) pressing = false
        val next = modality.onSignal(signal)
        // Every controller or remote signal, not only the one that changes the modality: a touch the tracker did not see
        // (one Reflux does not report) can have put the window back in touch mode.
        if (next.modality == InputModality.DIRECTIONAL) keyboardInputMode()
        if (next != input) {
            val pointerTookOver = next.modality == InputModality.POINTER && input.modality != InputModality.POINTER
            input = next
            // The keyboard follows the hand the hints follow (the owner's walk, 2026-11-20): the pointer taking over anywhere
            // shows the desk keyboard, never hints for a pointer over a controller's grid. Not on a click's press: the keys
            // would move under it before its release; a click types its key, then shows the desk keyboard (pressKey).
            if (pointerTookOver && signal is InputSignal.PointerMove) pointerTookOverKeyboard()
        }
    }

    /** The pointer became the input in use while the keyboard is open: its desk presentation, once the arbiter's hold allows. */
    private fun pointerTookOverKeyboard() {
        val session = keyboard ?: return
        if (!platform.deskKeyboard || platform.television || session.mode == KeyboardMode.POINTER) return
        val arbiter = keyboardArbiter ?: return
        if (arbiter.pointerTookOver(UiClock.nowMs())) {
            session.show(KeyboardMode.POINTER)
        } else {
            // Within the hold right after a controller's press: shown when it ends, if the pointer is still the input then.
            scope.launch {
                kotlinx.coroutines.delay(dev.reflux.core.input.KeyboardModeArbiter.HOLD_MS)
                if (keyboard === session && input.modality == InputModality.POINTER && arbiter.pointerTookOver(UiClock.nowMs())) session.show(KeyboardMode.POINTER)
            }
        }
    }

    /** A click anywhere on the keyboard's panel (not only on a key) shows the desk presentation, as a click on a key does. */
    fun keyboardClicked() {
        if (keyboard == null) return
        showKeyboardFor(controller = false)
    }

    /**
     * Handles a key from a keyboard, media keys, or a remote. Returns false when the key is not Reflux's to
     * handle, so the toolkit can process it (typing, activating the focused control).
     */
    fun onKey(key: Key, repeat: Boolean = false): Boolean {
        onSignal(InputSignal.KeyPress(key))
        // Held in the player, its repeats are nobody else's, wherever the viewer has got to meanwhile.
        if (repeat && speedHold.has(key)) return true
        // The Reflux keyboard first (B-025's priority: the active text editor): its arrows, OK, and Back. Every other
        // key is the field's, which still has focus beneath it: a physical keyboard types straight into it.
        keyboard?.let { session ->
            // A television's keys are its remote's, which type on the Reflux keyboard; elsewhere they are a physical
            // keyboard's, a separate way to type (D5).
            return if (platform.television) InputMapping.map(key, InputContext.TEXT_ENTRY)?.let(::dispatch) ?: false
            else physicalKeyOnKeyboard(session, key)
        }
        // In a field it is the field's own; anywhere else it is a notice's Undo, for as long as it is offered.
        if (key == Key.UNDO) return !textInputActive && undo()
        // With what is playing in the mini-player, the viewer is browsing: keys are the page's.
        val browsing = watching == null
        // The player is operated by its keys. Tab would only walk the page behind the video, which nobody can see.
        if (!browsing && key == Key.TAB) return true
        // A field is one line: up and down move between fields, everything else is typing, but for the
        // destination shortcuts, which no typing makes.
        if (browsing && textInputActive && key != Key.ESCAPE && key != Key.ARROW_DOWN && key != Key.ARROW_UP && key !in SHORTCUTS) {
            // With a remote or a controller, Left before the first letter has nothing to move in the field: it leaves it, as from any
            // other control (toward the navigation). A keyboard's Left stays its caret's.
            if (key == Key.ARROW_LEFT && input.modality == InputModality.DIRECTIONAL && editing.caretAtStart) return dispatch(SemanticAction.NAVIGATE_LEFT)
            return false
        }
        // A panel that has not got focus yet takes a key's move or press as it takes a controller's (B-109): left to the toolkit,
        // it would be for what is behind.
        if (browsing && panelWaits() && key == Key.TAB) {
            dispatch(SemanticAction.NAVIGATE_DOWN)
            return true
        }
        // Nothing on a page a pointer opened has focus (B-271): Tab begins on the page itself, as an arrow does.
        val begins = beginsOnPage == navigator.current
        beginsOnPage = null
        if (browsing && begins && key == Key.TAB && focusPage?.invoke() == true) return true
        val action = InputMapping.map(key, context) ?: return false
        if (browsing && panelWaits() && (action in MOVES || action == SemanticAction.SELECT)) {
            dispatch(action)
            return true
        }
        if (browsing && arranging != null && (action in MOVES || action == SemanticAction.SELECT)) {
            // Held down, OK is the press that picked it up; it is put down by another.
            if (!repeat || action in MOVES) dispatch(action)
            return true
        }
        // The toolkit activates the focused control for Enter and Space itself.
        if (browsing && action == SemanticAction.SELECT) return false
        // A held seek key is one seek, made when it is let go: repeats go to the session as repeats.
        if (repeat && !browsing && (action == SemanticAction.SEEK_FORWARD || action == SemanticAction.SEEK_BACKWARD) && profileGate == null) {
            watching?.let { session -> if (session.menu == null && session.error == null) return run { session.seekKey(action, repeat = true); true } }
        }
        // A held F is one toggle, not a flicker in and out of fullscreen; nor is a held play key a flicker of the pause.
        if (repeat && !browsing && (action == SemanticAction.FULLSCREEN || action == SemanticAction.PLAY_PAUSE) && profileGate == null) return true
        // Space and a remote's OK: a press is play and pause, made when it is let go, and held it is double speed (B-375).
        if (action == SemanticAction.PLAY_PAUSE && holdsForSpeed(key) && profileGate == null && watching?.let { speedHold.down(key, it, action) } == true) return true
        return dispatch(action)
    }

    /** Double speed for as long as a key or a controller's trigger is held (B-375). */
    private val speedHold = SpeedHold(scope) { watching }

    /** A keyboard's Space and a remote's OK, which some remotes send as Enter. */
    private fun holdsForSpeed(key: Key): Boolean = key == Key.SPACE || key == Key.DPAD_CENTER || key == Key.ENTER && platform.television

    /**
     * A controller's right trigger was pulled or let go, on the controller [by]: held in the full player it is double speed
     * (B-375). It has no other meaning there; closing the mini-player is its press ([onGamepadButton]).
     */
    fun onTriggerHold(by: String, down: Boolean) {
        val trigger = "trigger:$by"
        if (!down) return run { speedHold.up(trigger) }
        if (keyboard == null && profileGate == null) watching?.let { speedHold.down(trigger, it, tap = null) }
    }

    /** [key] will not be let go here any more, and was no press: the system took it, or its device is gone. */
    fun onKeyLost(key: Key) = speedHold.lost(key)

    /** Another window has the input: nothing held is held any longer, and nothing held was a press. */
    fun forgetHolds() {
        speedHold.forget()
        playback?.endBoost()
    }

    /** A key was let go: the held seek's one seek is made, and a held Space or OK ends. True when it was the player's own. */
    fun onKeyReleased(key: Key): Boolean {
        if (speedHold.has(key)) {
            speedHold.up(key)?.let(::dispatch)
            return true
        }
        val action = InputMapping.map(key, context)
        if (action == SemanticAction.SEEK_FORWARD || action == SemanticAction.SEEK_BACKWARD) watching?.seekKeyReleased()
        return false
    }

    /**
     * Whether a controller button held down repeats, beyond the directions (which always do): on the Reflux keyboard, erase
     * and the cursor buttons, as a held Backspace or arrow does (the walk on Windows, 2026-11-19). Read on the controller
     * thread, so only a glance at state.
     */
    fun repeatsWhileHeld(button: GamepadButton, family: ControllerFamily): Boolean =
        keyboard != null && InputMapping.map(button, family, InputContext.TEXT_ENTRY) in HELD_TYPING

    /**
     * Whether Back waits for its release, because holding it means something else (B-052): while the mini-player is up and
     * nothing is over it, a short Back is Back, and a held one closes what plays. Read on the controller thread too.
     */
    val backWaitsForRelease: Boolean
        get() = docked != null && watching == null && keyboard == null && !covered

    /**
     * Closes what plays in the mini-player, for good (B-052): playback stops and the mini-player goes; focus stays where it
     * was on the page. False when there is no mini-player.
     */
    /** Whether the mini-player is up with nothing over it, so the right stick's press can bring it back to the full player. */
    val miniPlayerExpands: Boolean
        get() = docked != null && watching == null && keyboard == null && !covered

    /** The mini-player back to the full player (the right stick's press). False when there is no mini-player. */
    fun expandMiniPlayer(): Boolean {
        val session = docked ?: return false
        session.expand()
        if (fromController) haptics.controller(HapticEvent.CONFIRM)
        return true
    }

    fun closeMiniPlayer(): Boolean {
        val session = docked ?: return false
        session.close()
        if (fromController) haptics.controller(HapticEvent.CONFIRM)
        return true
    }

    /** A controller's button held down past [BACK_HOLD_MS] where holding means something (B-052). True when it did something. */
    fun onGamepadHold(button: GamepadButton, family: ControllerFamily): Boolean {
        backHolding = false
        if (button != InputMapping.cancelButton(family) || !backWaitsForRelease) return false
        fromController = true
        return try {
            closeMiniPlayer()
        } finally {
            fromController = false
        }
    }

    /** A remote's Back (or a keyboard's Escape) held down past [BACK_HOLD_MS]: the same as a controller's (B-052). */
    fun onBackHeld(): Boolean {
        backHolding = false
        return backWaitsForRelease && closeMiniPlayer()
    }

    /** Whether Back is being held now, where holding it closes the mini-player: its prompt's ring fills meanwhile (B-052). */
    var backHolding by mutableStateOf(false)
        private set

    /** Back went down where holding it means something ([backWaitsForRelease]), or was let go, or acted. */
    fun backHold(down: Boolean) {
        backHolding = down && backWaitsForRelease
    }

    /** Handles a controller button, named by its position so every controller family works alike. */
    fun onGamepadButton(button: GamepadButton, family: ControllerFamily): Boolean {
        onSignal(InputSignal.GamepadButtonPress(button, family))
        // RT closes the mini-player while it is up and nothing is over it (B-052, the owner's choice: View stays fullscreen). The
        // triggers have no other browsing meaning, so nothing else is taken from them; in the player RT is still faster.
        if (button == GamepadButton.TRIGGER_RIGHT && docked != null && watching == null && keyboard == null && profileGate == null) {
            fromController = true
            return try {
                closeMiniPlayer()
            } finally {
                fromController = false
            }
        }
        // Pressing the right stick, the player's own stick (its scenes, B-029), brings the mini-player back to the full player
        // from wherever focus is (the owner's walk, 2026-11-20). Nothing else uses it, so it never plays, closes, or opens
        // anything else.
        if (button == GamepadButton.STICK_RIGHT && miniPlayerExpands) {
            fromController = true
            return try {
                expandMiniPlayer()
            } finally {
                fromController = false
            }
        }
        val action = InputMapping.map(button, family, context) ?: return false
        fromController = true
        return try {
            dispatch(action)
        } finally {
            fromController = false
        }
    }

    /**
     * The right stick of a controller (B-029): its horizontal axis while it moves or is held, or null when the
     * controller holding it is gone. In the full player it moves through the scenes; it has no browsing meaning.
     */
    fun onRightStick(value: Float?, family: ControllerFamily) {
        val session = playback
        if (value == null) return run { session?.stickLost() }
        onSignal(InputSignal.GamepadAxis(kotlin.math.abs(value), family))
        val playing = watching
        if (playing == null || keyboard != null || profileGate != null) return run { session?.stickLost() }
        playing.rightStick(value)
    }

    // Media Quick View (F-P3) ---------------------------------------------------------------------

    /** The film or show whose Quick View is open, over the page; null while none is. */
    var quickView: MediaId? by mutableStateOf(null)
        private set

    /** Whether something over the page is what the viewer is in: who is watching, Quick View, choosing a folder, the sheet. */
    internal val covered: Boolean get() = offlineOpen || folderPicker != null || profileGate != null || quickView != null || viewPanel != null ||
        pageSheet != null

    /** Closes what is open over the page, for something that goes over it all: nothing is left in front of it, or holding focus. */
    private fun closePanels() {
        quickView = null
        viewPanel = null
        offlineOpen = false
        folderPicker = null
    }

    private fun movedInPanel(action: SemanticAction): Boolean {
        // A value among steps has Left and Right to itself (B-311). At its end it stays: a held Left that ran out of steps would
        // otherwise be in the navigation the next moment.
        if (action == SemanticAction.NAVIGATE_LEFT || action == SemanticAction.NAVIGATE_RIGHT) {
            stepFocused(action == SemanticAction.NAVIGATE_RIGHT)?.let { stepped ->
                feelMove(stepped)
                keyboardEdge = !stepped
                return true
            }
        }
        val waits = panelWaits()
        // A panel with nothing in it yet is no edge of anything: nothing is felt.
        return (moveFocus?.invoke(action) ?: false).also { moved -> if (moved || !waits) feelMove(moved) }
    }

    /** Steps the focused control, wired by the shell's composition: whether it had a step left, or null where it has none at all. */
    internal var stepFocused: (forward: Boolean) -> Boolean? = { null }

    /** The page a pointer has just opened, on which nothing has focus: the first Tab goes to its start (B-271). */
    internal var beginsOnPage: Destination? = null

    /** Whether a panel over the page has not got focus yet, so that a press is for it and not for what is behind (B-109). */
    internal var panelWaits: () -> Boolean = { false }

    /** The focused control's contextual action, wired by the shell's composition (F-P3); false when it has none. */
    internal var focusedContext: (() -> Boolean)? = null

    /**
     * Opens Quick View for [itemId] (a film or a show) over the page: from a card's X, right-click, long touch, or a
     * remote's Menu. Not while something else covers the page, and not from inside the player.
     */
    fun openQuickView(itemId: MediaId) {
        if (watching != null || keyboard != null || covered) return
        quickView = itemId
    }

    /** Closes Quick View; focus goes back to the card that opened it. */
    fun closeQuickView() {
        quickView = null
    }

    /** Preview sheets already fetched, kept across playbacks (B-030). */
    val trickplaySheets = TrickplaySheets()

    /** Performs a semantic action, whichever input device expressed it. */
    fun dispatch(action: SemanticAction): Boolean {
        val before = surface()
        val quiet = !menusAreHeard()
        keyboardEdge = false
        val outer = handling
        handling = true
        val handled = try { act(action) } finally { handling = outer }
        if (!quiet && !(action == SemanticAction.PLAY_PAUSE) && menusAreHeard()) heard(action, before, handled)?.let(sounds::play)
        return handled
    }

    /** The Reflux keyboard, or a value among steps, was at its edge just now: nothing moved. */
    private var keyboardEdge = false

    /** A move is waiting for the page to have something to go to: nothing moved yet, so nothing is felt or heard. */
    internal var moveWaits: () -> Boolean = { false }

    /** An action is being handled, which is heard as a whole ([dispatch]). */
    private var handling = false

    /**
     * What a control does when it is pressed, heard (F-007): where the toolkit presses it itself, for a keyboard's Enter or a
     * remote's OK. Through [dispatch] it is heard there, and a pointer's or a finger's press is not heard at all.
     */
    fun pressed(control: () -> Unit) {
        if (handling || !menusAreHeard()) return control()
        val before = surface()
        keyboardEdge = false
        control()
        if (menusAreHeard()) heard(SemanticAction.SELECT, before, handled = true)?.let(sounds::play)
    }

    /** How far in the viewer is, for what the menus sound like (F-007): pages, then everything open over them. */
    private data class Surface(val depth: Int, val page: Destination, val collapsed: Boolean)

    private fun surface() = Surface(
        navigator.path.size + (viewPanel?.let { if (it.step == null) 1 else 2 } ?: 0) + listOf(quickView != null, offlineOpen, folderPicker != null, profileGate != null, keyboard != null).count { it } + panels.count(::isOpenHere),
        navigator.current,
        navigationCollapsed,
    )

    /**
     * Whether the menus are heard now (F-007): for what moves by direction (a controller, a remote, a keyboard's arrows), and
     * never over something that plays, in the player or beside the page.
     */
    private fun menusAreHeard(): Boolean = (input.modality == InputModality.DIRECTIONAL || input.modality == InputModality.KEYBOARD) && watching == null &&
        docked?.state?.value?.status.let { it != dev.reflux.core.playback.PlayerStatus.PLAYING && it != dev.reflux.core.playback.PlayerStatus.BUFFERING }

    /** What [action] sounded like, from what came of it; null for nothing (an edge of a page is not a noise). */
    private fun heard(action: SemanticAction, before: Surface, handled: Boolean): MenuSound? {
        val after = surface()
        return when {
            !handled || keyboardEdge || (after == before && moveWaits()) -> null
            after.depth > before.depth -> MenuSound.OPEN
            after.depth < before.depth -> MenuSound.CLOSE
            after.page != before.page -> if (action == SemanticAction.BACK || after.page == Destination.Home) MenuSound.CLOSE else MenuSound.OPEN
            after.collapsed != before.collapsed -> if (after.collapsed) MenuSound.CLOSE else MenuSound.OPEN
            action == SemanticAction.NAVIGATE_UP || action == SemanticAction.NAVIGATE_DOWN || action == SemanticAction.NAVIGATE_LEFT ||
                action == SemanticAction.NAVIGATE_RIGHT || action == SemanticAction.TOGGLE_NAVIGATION -> MenuSound.MOVE
            action == SemanticAction.SELECT -> MenuSound.CONFIRM
            else -> null
        }
    }

    private fun act(action: SemanticAction): Boolean {
        // The Reflux keyboard is above everything while it is open, the question of who is watching included.
        keyboard?.let { return typeOnKeyboard(it, action) }
        // Asking who is watching covers everything: Back is its own, and lists and fields take the rest.
        profileGate?.let { gate ->
            return when (action) {
                SemanticAction.BACK -> profileGateBack(gate)
                SemanticAction.NAVIGATE_UP, SemanticAction.NAVIGATE_DOWN, SemanticAction.NAVIGATE_LEFT, SemanticAction.NAVIGATE_RIGHT ->
                    (moveFocus?.invoke(action) ?: false).also { moved -> feelMove(moved) }
                SemanticAction.SELECT -> (activateFocused?.invoke() ?: false).also(::feelChoice)
                else -> true
            }
        }
        // Quick View is in front of the page (F-P3): Back, X, or Menu closes it, and so does a controller's Start, which was
        // Menu before it was given the sidebar (F-P1); the arrows and Select are its own.
        quickView?.let {
            return when (action) {
                SemanticAction.BACK, SemanticAction.CONTEXT, SemanticAction.MENU, SemanticAction.COLLAPSE_NAVIGATION -> true.also { closeQuickView() }
                SemanticAction.NAVIGATE_UP, SemanticAction.NAVIGATE_DOWN, SemanticAction.NAVIGATE_LEFT, SemanticAction.NAVIGATE_RIGHT ->
                    movedInPanel(action)
                SemanticAction.SELECT -> (activateFocused?.invoke() ?: false).also(::feelChoice)
                else -> true
            }
        }
        // Sorting and filtering, the same: Back goes out of a step, then closes it.
        viewPanel?.let { panel ->
            return when (action) {
                SemanticAction.BACK -> true.also { if (!panel.back()) closeViewPanel() }
                SemanticAction.CONTEXT, SemanticAction.MENU, SemanticAction.COLLAPSE_NAVIGATION, SemanticAction.SORT_PAGE, SemanticAction.FILTER_PAGE -> true.also { closeViewPanel() }
                SemanticAction.NAVIGATE_UP, SemanticAction.NAVIGATE_DOWN, SemanticAction.NAVIGATE_LEFT, SemanticAction.NAVIGATE_RIGHT -> movedInPanel(action)
                SemanticAction.SELECT -> (activateFocused?.invoke() ?: false).also(::feelChoice)
                else -> true
            }
        }
        // A row picked up to be moved has the directions, OK and Back until it is put down (B-349).
        if (watching == null && arranging?.invoke(action) == true) return true
        // In the system's window there is no Reflux to act on: the window is the picture, and its controls are the system's.
        if (playback?.presentation == PlayerPresentation.SYSTEM) return false
        // LT's hints, the player's included, are the app's: one preference everywhere.
        if (action == SemanticAction.TOGGLE_HINTS) {
            toggleHints()
            return true
        }
        watching?.let { return it.handle(action) }
        return when (action) {
            SemanticAction.NAVIGATE_UP, SemanticAction.NAVIGATE_DOWN, SemanticAction.NAVIGATE_LEFT, SemanticAction.NAVIGATE_RIGHT ->
                movedInPanel(action)
            SemanticAction.SELECT -> (activateFocused?.invoke() ?: false).also(::feelChoice)
            SemanticAction.BACK -> if (backRoute == BackRoute.SYSTEM_PRESENTATION) platform.enterSystemPresentation() else when {
                // With a keyboard, Escape first lets go of the field. A remote's Back has already put the
                // on-screen keyboard away by the time it gets here, and goes back. So has a touchscreen's: the system
                // keyboard takes the first Back itself, so the next one is the viewer's way back, not a field to let
                // go of that they cannot see has focus (B-036).
                textInputActive && !platform.television && input.modality != InputModality.TOUCH -> {
                    letGoOn = navigator.current
                    clearFocus?.invoke()
                    true
                }
                folderPicker != null -> {
                    folderPicker?.back()
                    true
                }
                offlineOpen -> {
                    offlineOpen = false
                    true
                }
                innermostPanel != null -> {
                    innermostPanel?.close?.invoke()
                    true
                }
                // On a television a destination's own page gives Back to the navigation first: Back never
                // leaves a section, or Reflux, from the middle of a row.
                platform.television && navigator.current is Destination.Section && focusNavigation?.invoke() == true -> true
                else -> navigator.back()
            }
            // A remote's Menu on a focused film or show is its Quick View (F-P3); anywhere else it does nothing that leaves the
            // page (B-212: on the navigation it opened Sources, which no one asked for). A controller's Menu still opens
            // Sources, as its Start does where there is no sidebar (Start is not a context key: CLAUDE.md, "Controller mapping").
            SemanticAction.MENU -> {
                if (!fromController && undo()) return true
                if (folderPicker == null && !offlineOpen) {
                    if (fromController) toggleSources() else focusedContext?.invoke()
                }
                true
            }
            SemanticAction.CONTEXT -> undo() || folderPicker == null && !offlineOpen && focusedContext?.invoke() == true
            // Start (≡): the sidebar's size, where there is a sidebar; Sources where there is none, as before (F-P1).
            SemanticAction.COLLAPSE_NAVIGATION -> {
                if (folderPicker == null && !offlineOpen) {
                    if (navigationCollapsible) {
                        toggleNavigationCollapsed()
                        if (fromController) haptics.controller(HapticEvent.NAVIGATE)
                    } else {
                        toggleSources()
                    }
                }
                true
            }
            SemanticAction.TOGGLE_HINTS -> {
                toggleHints()
                true
            }
            SemanticAction.TOGGLE_NAVIGATION ->
                (folderPicker == null && !offlineOpen && toggleNavigation?.invoke() == true).also { moved -> if (moved && fromController) haptics.controller(HapticEvent.NAVIGATE) }
            SemanticAction.GO_HOME, SemanticAction.GO_MOVIES, SemanticAction.GO_SHOWS, SemanticAction.GO_SEARCH,
            SemanticAction.GO_DOWNLOADS, SemanticAction.GO_SOURCES -> {
                if (folderPicker != null || offlineOpen) return false
                val section = when (action) {
                    SemanticAction.GO_HOME -> Destination.Home
                    SemanticAction.GO_MOVIES -> Destination.Movies
                    SemanticAction.GO_SHOWS -> Destination.Shows
                    SemanticAction.GO_SEARCH -> Destination.Search
                    SemanticAction.GO_DOWNLOADS -> Destination.Downloads
                    else -> Destination.Sources
                }
                if (section !in destinations) return false
                go(section)
                true
            }
            SemanticAction.SORT_PAGE, SemanticAction.FILTER_PAGE -> {
                if (covered) return false
                pageControls?.invoke(if (action == SemanticAction.SORT_PAGE) ViewPanel.Kind.SORT else ViewPanel.Kind.FILTER) ?: false
            }
            SemanticAction.NEXT_SECTION, SemanticAction.PREVIOUS_SECTION ->
                folderPicker == null && !offlineOpen && step(if (action == SemanticAction.NEXT_SECTION) 1 else -1)
            SemanticAction.FULLSCREEN -> {
                platform.requestFullscreen(!platform.fullscreen)
                true
            }
            // What browsing has no use for still reaches what is playing beside it: media keys, mute, and the key
            // that brings the player back.
            else -> docked?.takeIf { action in DOCKED_ACTIONS }?.handle(action) ?: false
        }
    }

    /**
     * Who handles Back now, from the state alone (docs/engineering/PLAYER-SPEC.md, section 4). The platform shell enables
     * exactly one handler for it, so that where Reflux has nothing to do with Back the system's own runs, back-to-home
     * animation and all. It agrees with `dispatch(BACK)` by construction: [BackRoute.SYSTEM] is exactly where that
     * returns false.
     */
    val backRoute: BackRoute
        get() {
            if (keyboard != null) return BackRoute.APP
            profileGate?.let { return if (it.backLeaves()) BackRoute.SYSTEM else BackRoute.APP }
            // Quick View is in front: the system's Back (a gesture, a phone's button) closes it, as B does (F-P3).
            if (quickView != null) return BackRoute.APP
            // A sheet over the page: a gesture's progress shows it giving way.
            if (viewPanel != null || pageSheet != null) return BackRoute.DISMISS
            val session = playback
            if (session?.presentation == PlayerPresentation.SYSTEM) return BackRoute.SYSTEM
            watching?.let { full ->
                return when {
                    full.menu != null || full.error != null || full.volumePanelOpen -> BackRoute.APP
                    platform.fullscreenMode == FullscreenMode.WINDOW && platform.fullscreen -> BackRoute.APP
                    miniPlayerAvailable -> BackRoute.COLLAPSE
                    else -> BackRoute.APP
                }
            }
            return when {
                textInputActive && !platform.television && input.modality != InputModality.TOUCH -> BackRoute.APP
                folderPicker != null || offlineOpen -> BackRoute.APP
                innermostPanel != null -> BackRoute.APP
                platform.television && navigator.current is Destination.Section -> BackRoute.APP
                navigator.canGoBack -> BackRoute.APP
                // Playing in the dock, and the system has a window for it: leaving is not stopping.
                systemPresentationAvailable && docked?.runningInDock() == true -> BackRoute.SYSTEM_PRESENTATION
                else -> BackRoute.SYSTEM
            }
        }

    private fun ProfileGate.backLeaves(): Boolean = when (this) {
        is ProfileGate.Choose -> required
        is ProfileGate.Unlock -> !forgetting && !profilesShown && required
    }

    /**
     * Panels open in place on the page (a confirmation, a rename, a PIN panel), innermost last. Back closes the innermost
     * before anything else on the page: before, a remote's Back or a controller's B went to the navigation or left the page
     * with the panel still open (Phase 2's close, the Google TV walk, 2026-11-20). One on a page that is leaving is drawn a
     * moment longer and is passed over: a quick Back from the page arriving emptied the search behind it (B-235).
     */
    private val panels = mutableStateListOf<OpenPanel>()

    private val innermostPanel: OpenPanel? get() = panels.lastOrNull(::isOpenHere)

    private fun isOpenHere(panel: OpenPanel) = panel.page == null || panel.page == navigator.current

    /** Something Back closes: on [page], or on none where it is not part of a page. */
    internal class OpenPanel(val page: Any?, val close: () -> Unit)

    internal fun openPanel(panel: OpenPanel) {
        panels += panel
    }

    internal fun closedPanel(panel: OpenPanel) {
        panels.remove(panel)
    }

    // Open with Reflux (SRC-08) ------------------------------------------------------------------------------------

    /** The file the system last asked Reflux to play, until it is taken: only the latest is kept, and it is never a library item. */
    private var handedOver: dev.reflux.core.intake.OpenTarget? by mutableStateOf(null)

    /**
     * The file to play now, or null. A file handed over while a profile is locked (at start, or a profile with a PIN being
     * opened) is held back: nothing plays before the PIN (AC-SRC-08, "Required behaviour"). Reading this follows the gate, so
     * whoever plays it is asked again the moment the gate lifts.
     */
    val opening: dev.reflux.core.intake.OpenTarget?
        get() = handedOver.takeIf { profileGate == null && activeProfile?.let { it.hasPin && !unlocked } != true }

    /**
     * Takes what the system handed over ([dev.reflux.core.intake.OpenRequests] has already read it as hostile input; nothing
     * else is accepted here). It writes nothing to the library, and closes nothing: playing it is [opening]'s reader's.
     */
    fun openFromOutside(target: dev.reflux.core.intake.OpenTarget) {
        handedOver = target
    }

    /** [opening] has been started, or given up: it is not offered again. */
    fun openingTaken() {
        handedOver = null
    }

    /**
     * What Reflux does today with a file offered from outside: playing one that is not in the library is not built yet
     * (SRC-08), so it says so plainly, once, and leads to where its folder can be added; it never does nothing. The shell calls
     * this when [opening] is set, which is only once a profile's PIN has been given.
     */
    fun answerOpening() {
        opening ?: return
        openingTaken()
        notify(
            "Reflux can't play a file opened from outside yet. Add its folder in Sources to play it.",
            NoticeAction("Sources") { go(Destination.Sources) },
        )
    }

    // Profiles (docs/product/WATCH_STATE.md, "Profiles") ----------------------------------------------------------

    /** The profiles of this installation, as last read; one of them is active. */
    var profiles: List<Profile> by mutableStateOf(emptyList())
        private set

    /** The profile everything shown is about now. */
    val activeProfile: Profile? get() = profiles.firstOrNull { it.active }

    /** Whether profiles show at all: an installation with one profile never mentions them. */
    val profilesShown: Boolean get() = profiles.size > 1

    /** Whether the active profile's PIN was entered since it was last opened: a profile with a PIN opens locked. */
    private var unlocked = false

    /**
     * Who is watching, while Reflux asks: at start where it has to (a profile with a PIN, or a television with several
     * profiles), and whenever a profile with a PIN is opened. It covers everything; nothing behind it can be reached.
     */
    var profileGate: ProfileGate? by mutableStateOf(null)
        private set

    /** Whether profiles can have a PIN here: the platform holds a key to check them with. */
    val pinsAvailable: Boolean get() = platform.pinKey != null

    internal suspend fun loadProfiles() {
        val before = activeProfile?.id
        val (loaded, look) = read { Triple(profiles(), guestEnabled(), profilePreferences()) to runCatching { libraryPresentation() }.getOrNull() }
        // Together: a page of this profile is never drawn in another's look, or in none, first (B-376).
        look?.let { presentation = it }
        profiles = loaded.first
        guestOffered = loaded.second
        loaded.third.let { (languages, atmosphere, contrast, motion, recent, ask) ->
            recentProfiles = recent
            askWhoAtStart = ask
            playbackLanguages = languages
            profileMoreContrast = contrast
            profileLessMotion = motion
            mediaAtmosphere = atmosphere
            playsNextEpisode = loaded.third.nextEpisode
            heroInterval = loaded.third.heroInterval
        }
        if (before != null && before != activeProfile?.id) {
            keptPages.clear()
            marks.clear()
            // What was said to the one before, and could be undone, was theirs.
            if (noticeAction != null) { notice = null; noticeAction = null }
            pageViews.clear()
            pins = emptyList()
        }
    }

    /** What the main pages showed last ([pageState]). */
    internal val keptPages = KeptPages()

    /** Whether Reflux was opened by a launcher card, which names the profile it is for. */
    private var continuedFromOutside = false

    private suspend fun askWhoIsWatchingAtStart() {
        // A guest the last run left is gone before anything is shown (PROF-01); the library does it as it opens, and this is for a library that stayed open.
        read { removeGuests() }
        loadProfiles()
        if (continuedFromOutside) return
        val active = activeProfile ?: return
        openFirstPage()
        // Every device opens the profile it had (B-016; DECISIONS.md, 2026-11-20): a television no longer asks at every
        // start. A profile with a PIN still opens locked, and "Who's watching?" is a press away (B-017).
        profileGate = when {
            askWhoAtStart && profilesShown -> ProfileGate.Choose(required = true)
            active.hasPin -> ProfileGate.Unlock(active, required = true)
            else -> null
        }
    }

    /** The page the open profile chose to begin on (PERS-01), while nothing else was gone to yet. Back from it leads Home, as from any. */
    private suspend fun openFirstPage() {
        val page = when (presentationNow().opensOn) {
            dev.reflux.library.OpeningPage.HOME -> return
            dev.reflux.library.OpeningPage.MOVIES -> Destination.Movies
            dev.reflux.library.OpeningPage.SHOWS -> Destination.Shows
            dev.reflux.library.OpeningPage.DOWNLOADS -> Destination.Downloads
        }
        if (page in destinations && navigator.path == listOf(Destination.Home)) navigator.show(page)
    }

    /** Opens the question of who is watching, from the profile entry. */
    fun askWhoIsWatching() {
        scope.launch {
            loadProfiles()
            closePanels()
            // Switching from a page comes back to that page, where the new profile may see it (PROF-06).
            switchedFrom = navigator.section.takeIf { it != Destination.Profiles }
            profileGate = ProfileGate.Choose(required = false)
        }
    }

    /**
     * Logs the viewer out of the open profile (B-017): nothing of theirs is deleted or signed out of, but what they
     * were doing stops, nothing of their session is left on screen, a PIN is asked for again, and Reflux asks who is
     * watching, as at a start where someone has to choose. Switching ([askWhoIsWatching]) asks without leaving.
     */
    fun logOut(): Job = attempt("Couldn't log out. Try again.") {
        if (!profilesShown) return@attempt
        finishPlayback()
        closePanels()
        closeKeyboard()
        searchQuery = ""
        lastPlayback = emptyList()
        notice = null
        unlocked = false
        navigator.show(Destination.Home)
        loadProfiles()
        profileGate = ProfileGate.Choose(required = true)
    }

    /** The viewer chose [profile]: one with a PIN asks for it first; the one already open just closes the question. */
    fun chooseProfile(profile: Profile): Job = attempt("That profile couldn't be opened. Try again.") {
        if (profile.hasPin && !(profile.active && unlocked)) {
            profileGate = ProfileGate.Unlock(profile, required = (profileGate as? ProfileGate.Choose)?.required == true)
            return@attempt
        }
        if (profile.active) {
            profileGate = null
            return@attempt
        }
        becomeProfile(profile)
    }

    /** Checks the PIN entered for the profile being opened, and opens it when it is right. */
    fun enterPin(pin: String): Job = attempt("That PIN couldn't be checked. Try again.") {
        val gate = profileGate as? ProfileGate.Unlock ?: return@attempt
        val key = platform.pinKey ?: return@attempt
        when (val check = read { checkPin(gate.profile.id, pin, key) }) {
            PinCheck.Accepted -> {
                if (gate.profile.active) {
                    unlocked = true
                    profileGate = null
                } else {
                    becomeProfile(gate.profile)
                    unlocked = true
                }
                gate.then?.let { continueFromOutside(it, gate.profile.id) }
            }
            is PinCheck.Rejected -> {
                profileGate = gate.copy(problem = check.lockedUntilEpochMs?.let(::waitFor) ?: "That's not the PIN. Try again.", attempt = gate.attempt + 1)
                feel(HapticEvent.ERROR)
            }
            is PinCheck.Locked -> {
                profileGate = gate.copy(problem = waitFor(check.untilEpochMs), attempt = gate.attempt + 1)
                feel(HapticEvent.ERROR)
            }
        }
    }

    private fun waitFor(untilEpochMs: Long): String {
        val seconds = ((untilEpochMs - library.currentTime()) / 1000).coerceAtLeast(1)
        return if (seconds < 90) "Too many tries. Try again in $seconds seconds." else "Too many tries. Try again in ${(seconds + 59) / 60} minutes."
    }

    /**
     * Forgot PIN (DECISIONS.md, 2026-11-19): what to do about a profile whose PIN is forgotten. With [asking], the
     * choices: keep the profile as it is, reset it (erasing what the PIN kept private), or, where the device has a
     * lock of its own, have the system confirm its owner and remove the PIN while keeping everything. False takes the
     * question back: Keep profile, which changes nothing.
     */
    fun forgotPin(asking: Boolean = true) {
        (profileGate as? ProfileGate.Unlock)?.let { profileGate = it.copy(forgetting = asking, resetting = false, problem = null) }
    }

    /** Asks to confirm resetting the profile whose PIN was forgotten, the destructive choice; false steps back from it. */
    fun confirmProfileReset(asking: Boolean = true) {
        (profileGate as? ProfileGate.Unlock)?.takeIf { it.forgetting }?.let { profileGate = it.copy(resetting = asking, problem = null) }
    }

    /** Whether Forgot PIN can offer the system's confirmation here: the platform has it, and a lock is set up. */
    val systemConfirmsOwner: Boolean get() = runCatching { platform.systemAuthentication?.available() == true }.getOrDefault(false)

    /**
     * Removes a forgotten PIN once the system has confirmed the device's owner (its biometric or screen-lock prompt),
     * keeping everything the profile has, and opens it. Nothing Reflux asks for is involved, and the old PIN is never
     * revealed. Cancelled, failed, or unavailable, nothing changes and nothing opens; the viewer can still keep the
     * profile or reset it.
     */
    fun removeForgottenPinWithSystem(): Job = attempt("The PIN couldn't be removed. Try again.") {
        val gate = profileGate as? ProfileGate.Unlock ?: return@attempt
        if (!gate.forgetting) return@attempt
        val system = platform.systemAuthentication?.takeIf { it.available() }
        if (system == null) {
            profileGate = gate.copy(problem = "This device has no screen lock to confirm it's you.", attempt = gate.attempt + 1)
            return@attempt
        }
        val answer = system.confirm("Remove ${gate.profile.name}'s PIN", "Confirm it's you to remove the PIN. ${gate.profile.name}'s history and settings stay.")
        // The question may have been answered or left meanwhile: only the same one, still asking, goes on.
        val now = profileGate as? ProfileGate.Unlock
        if (now == null || now.profile.id != gate.profile.id || !now.forgetting) return@attempt
        if (answer != SystemConfirmation.CONFIRMED) {
            profileGate = now.copy(
                problem = when (answer) {
                    SystemConfirmation.CANCELLED -> "Nothing was changed."
                    SystemConfirmation.UNAVAILABLE -> "Your device couldn't confirm it's you here. Nothing was changed."
                    else -> "Your device didn't confirm it's you. Nothing was changed."
                },
                attempt = now.attempt + 1,
            )
            return@attempt
        }
        read { removePinConfirmedBySystem(gate.profile.id) }
        loadProfiles()
        val fresh = profiles.firstOrNull { it.id == gate.profile.id } ?: return@attempt
        if (fresh.active) {
            unlocked = true
            profileGate = null
        } else {
            becomeProfile(fresh)
            unlocked = true
        }
        gate.then?.let { continueFromOutside(it, fresh.id) }
        invalidate()
        notify("${fresh.name}'s PIN was removed. You can set a new one in Settings.")
    }

    /**
     * Starts the profile whose PIN was forgotten over, once the viewer has confirmed it (docs/product/WATCH_STATE.md,
     * "Profiles"): this device is signed out of the profile's server accounts, its downloads are deleted, and its
     * watch history, favorites, collections, pinned versions, preferences, and PIN are erased, so nothing the PIN
     * kept private is shown to whoever reset it. The profile stays, open and empty. No server's own history, no
     * media, no shared source or server address, and no other profile is touched.
     */
    fun resetForgottenProfile(): Job = attempt("The profile couldn't be reset. Try again.") {
        val gate = profileGate as? ProfileGate.Unlock ?: return@attempt
        // Only from its own confirmation: Reset profile, then its warning, then confirming that.
        if (!gate.forgetting || !gate.resetting) return@attempt
        val profile = gate.profile
        finishPlayback()
        val addresses = read { endpoints() }
        read { accountSourcesOf(profile.id) }.forEach { platform.removeSource(it.id) }
        platform.offline?.let { offline -> read { profileDownloadIds(profile.id) }.forEach { withContext(background) { offline.remove(it) } } }
        read {
            resetProfile(profile.id)
            keepEndpoints(addresses)
        }
        loadProfiles()
        val fresh = profiles.firstOrNull { it.id == profile.id } ?: return@attempt
        if (fresh.active) {
            unlocked = true
            profileGate = null
            searchQuery = ""
            lastPlayback = emptyList()
            navigator.show(Destination.Home)
            invalidate()
            watchSources()
        } else {
            becomeProfile(fresh)
        }
        notify("${profile.name} was reset. It no longer has a PIN.")
    }

    private fun profileGateBack(gate: ProfileGate): Boolean {
        if (gate is ProfileGate.Unlock && gate.resetting) {
            profileGate = gate.copy(resetting = false, problem = null)
            return true
        }
        if (gate is ProfileGate.Unlock && gate.forgetting) {
            profileGate = gate.copy(forgetting = false, problem = null)
            return true
        }
        when (gate) {
            is ProfileGate.Unlock -> profileGate = if (profilesShown) ProfileGate.Choose(gate.required) else if (gate.required) return false else null
            // At start, someone has to be watching: Back leaves Reflux instead of getting past the question.
            is ProfileGate.Choose -> if (gate.required) return false else profileGate = null
        }
        return true
    }

    /**
     * Makes [profile] the one watching. What was playing stops first and is recorded as the profile it was playing
     * for; then everything shown is the new profile's, from Home.
     */
    private suspend fun becomeProfile(profile: Profile) {
        // A guest who chose a profile is over: nothing of the visit stays.
        changeViewer(returnTo = switchedFrom.also { switchedFrom = null }) { removeGuests(); switchProfile(profile.id); rememberRecent(profile.id) }
        if (profilesShown) notify("Watching as ${profile.name}")
    }

    /**
     * Whoever is watching changes ([change] says how): what played stops, nothing of the last viewer's session is left for the
     * next (what they searched for, how their last playback went, what Reflux was telling them), and everything shown is the new
     * viewer's, from Home.
     */
    private suspend fun changeViewer(returnTo: Destination.Section? = null, change: Library.() -> Unit) {
        val arriving = profileGate.let { (it as? ProfileGate.Choose)?.required ?: (it as? ProfileGate.Unlock)?.required ?: false }
        finishPlayback()
        closePanels()
        closeKeyboard()
        read { change() }
        searchQuery = ""
        lastPlayback = emptyList()
        notice = null
        noticeAction = null
        unlocked = false
        loadProfiles()
        profileGate = null
        navigator.show(returnTo?.takeIf { it in destinations } ?: Destination.Home)
        // Nobody was watching before: this is where the profile's visit begins.
        if (arriving) openFirstPage()
        invalidate()
        watchSources()
    }

    /** The page a switch of profile was asked from, which the new profile is shown if it may see it. */
    private var switchedFrom: Destination.Section? = null

    private fun Library.rememberRecent(id: ProfileId) {
        val kept = (listOf(id.value) + setting(RECENT_PROFILES).orEmpty().split(',').filter { it.isNotBlank() && it != id.value }).take(8)
        setSetting(RECENT_PROFILES, kept.joinToString(","))
    }

    /** Adds a profile and opens it: a new viewer starts with nothing of anyone else's. */
    fun addProfile(name: String): Job = attempt("The profile couldn't be added. Try again.") {
        if (read { activeIsGuest() }) return@attempt
        val id = read { createProfile(name) }
        loadProfiles()
        profiles.firstOrNull { it.id == id }?.let { becomeProfile(it) }
    }

    fun renameProfile(name: String): Job = attempt("The name couldn't be saved. Try again.") {
        val active = activeProfile ?: return@attempt
        read { renameProfile(active.id, name) }
        loadProfiles()
    }

    /** Gives the active profile a PIN; says so, or why not. */
    /**
     * Gives the open profile a PIN, or, when it has one, replaces it given its [current] PIN, checked by the library in
     * the same transaction as the change (B-049). When the current PIN is not accepted, [pinRefused] says why.
     */
    fun setPin(pin: String, current: String? = null): Job = attempt("The PIN couldn't be saved. Try again.") {
        val active = activeProfile ?: return@attempt
        val key = platform.pinKey ?: return@attempt
        if (!PinPolicy.valid(pin)) return@attempt notify("A PIN is ${PinPolicy.LENGTH} digits.")
        val hasPin = read { profiles() }.firstOrNull { it.id == active.id }?.hasPin == true
        if (hasPin) {
            when (val outcome = read { changePin(active.id, current, pin, key) }) {
                PinChange.Changed -> pinRefused = null
                PinChange.Invalid -> return@attempt notify("A PIN is ${PinPolicy.LENGTH} digits.")
                is PinChange.Refused -> return@attempt refusePinChange(outcome.check)
            }
        } else if (!read { setPin(active.id, pin, key) }) {
            return@attempt
        }
        unlocked = true
        loadProfiles()
        invalidate()
        notify(if (hasPin) "${active.name}'s PIN was changed." else "${active.name} now asks for its PIN.")
    }

    /**
     * Removes the open profile's PIN, only with that [current] PIN (B-049): checked in the same transaction that removes
     * it, with the counting and waiting of opening it. Nothing else of the profile, and nothing of another, changes.
     */
    fun removePin(current: String): Job = attempt("The PIN couldn't be removed. Try again.") {
        val active = activeProfile ?: return@attempt
        when (val outcome = read { removePin(active.id, current, platform.pinKey) }) {
            PinChange.Changed -> {
                pinRefused = null
                loadProfiles()
                invalidate()
                notify("${active.name} no longer asks for a PIN.")
            }
            PinChange.Invalid -> Unit
            is PinChange.Refused -> refusePinChange(outcome.check)
        }
    }

    /** Why the current PIN given to change or remove the open profile's PIN was not accepted; null when it was not refused. */
    var pinRefused: PinRefusal? by mutableStateOf(null)

    /** Forgets [pinRefused], when the question that asked is closed. */
    fun dismissPinRefusal() {
        pinRefused = null
    }

    private suspend fun refusePinChange(check: PinCheck) {
        feel(HapticEvent.ERROR)
        pinRefused = PinRefusal(refusal(check), (pinRefused?.attempt ?: 0) + 1)
        loadProfiles()
    }

    /**
     * Clears the active profile's local watch history: Reflux's own record of what it watched and where it stopped,
     * and with it Continue Watching. No server, media, download, or other profile is touched.
     */
    fun clearWatchHistory(): Job = attempt("Watch history couldn't be cleared. Try again.") {
        val active = activeProfile ?: return@attempt
        read { clearWatchHistory(active.id) }
        invalidate()
        notify("Watch history cleared on this device. Your servers keep their own.")
    }

    /**
     * Deletes another profile and everything that was its own: its server accounts are signed out of and removed, its
     * downloads deleted, its history gone. The active profile is not deleted from inside itself.
     */
    fun deleteProfile(profile: Profile, pin: String? = null): Job = attempt("The profile couldn't be deleted. Try again.") {
        if (profile.active || profiles.size <= 1) return@attempt
        if (!managingNow()) return@attempt notify(Problems.MANAGER_ONLY)
        // A profile with a PIN is deleted only with its own PIN (docs/product/WATCH_STATE.md, "Profiles"). It is checked before
        // anything is signed out of or deleted, and again by the library in the same transaction that deletes.
        val key = platform.pinKey
        // Whether it has a PIN is read now, not from the page that asked: nothing may go on what the page last knew.
        val current = read { profiles() }.firstOrNull { it.id == profile.id } ?: return@attempt
        if (current.hasPin) {
            val check = if (pin == null || key == null) PinCheck.Rejected(null) else read { checkPin(profile.id, pin, key) }
            if (check != PinCheck.Accepted) {
                deletionRefused = DeletionRefusal(profile.id, refusal(check), deletionRefused?.attempt?.plus(1) ?: 1)
                loadProfiles()
                return@attempt
            }
        }
        deletionRefused = null
        val accounts = read { accountSourcesOf(profile.id) }
        accounts.forEach {
            stopPlayingFrom(it.id)
            platform.removeSource(it.id)
        }
        platform.offline?.let { offline -> read { profileDownloadIds(profile.id) }.forEach { withContext(background) { offline.remove(it) } } }
        val outcome = read { deleteProfile(profile.id, pin, key) }
        loadProfiles()
        watchSources()
        invalidate()
        when (outcome) {
            ProfileDeletion.Deleted -> notify("${profile.name} was deleted from this device.")
            ProfileDeletion.Kept -> Unit
            // Only if the PIN changed between the two checks; its accounts and downloads are already gone, as asked.
            is ProfileDeletion.Refused -> deletionRefused = DeletionRefusal(profile.id, refusal(outcome.check), 1)
        }
    }

    // A device shared by several people (PROF-01, PROF-02, PROF-10) ----------------------------------------------

    /** Whether the open profile is a guest, who leaves nothing behind. */
    val isGuest: Boolean get() = activeProfile?.isGuest == true

    /**
     * Whether the open profile may add sources, change what belongs to the device and delete profiles. Every profile may until told
     * not to, a guest never. Where this is false the pages for it are not offered and not opened by any route; what a function that
     * changes the device does is decided again from the library ([managingNow]), not from what a page last knew.
     */
    val mayManage: Boolean get() = activeProfile?.let { it.manages && !it.isGuest } ?: true

    /** Whether guests are offered ("Guest" in who is watching); off until a profile that manages turns it on. */
    var guestOffered: Boolean by mutableStateOf(false)
        private set

    /** The sources every profile shares, for choosing who sees them; read for a profile that manages, never for another. */
    var sharedList: List<SourceRecord> by mutableStateOf(emptyList())
        private set

    /** For each profile, the shared sources it does not see. */
    var hiddenFrom: Map<ProfileId, Set<SourceId>> by mutableStateOf(emptyMap())
        private set

    internal suspend fun loadSharing() {
        val (shared, hidden) = read {
            if (!manages() || activeIsGuest()) emptyList<SourceRecord>() to emptyMap<ProfileId, Set<SourceId>>()
            else sharedSources() to profiles().associate { it.id to hiddenSources(it.id) }
        }
        sharedList = shared
        hiddenFrom = hidden
    }

    /** Whether the open profile may manage the device, read from the library now. */
    private suspend fun managingNow(): Boolean = read { manages() && !activeIsGuest() }

    /** Starts a guest visit: a profile with nothing of anyone's, seeing only what is marked for guests. */
    fun startGuestVisit(): Job = attempt("The guest couldn't be started. Try again.") {
        if (!guestOffered) return@attempt
        var started = false
        changeViewer { started = startGuest() != null }
        if (started) notify("Watching as Guest. Nothing is kept.")
    }

    /**
     * Ends the guest visit: the guest and everything of it are erased, and the profile that was open before is open again, asking
     * for its PIN where it has one.
     */
    fun endGuestVisit(): Job = attempt("The guest couldn't be ended. Try again.") {
        if (!isGuest) return@attempt
        changeViewer { endGuest() }
        activeProfile?.takeIf { it.hasPin }?.let { profileGate = ProfileGate.Unlock(it, required = true) }
    }

    /** Turns guests on or off, for a profile that manages. Off ends a visit that is open. */
    fun setGuestOffered(on: Boolean): Job = attempt("That couldn't be saved. Try again.") {
        if (!managingNow()) return@attempt notify(Problems.MANAGER_ONLY)
        read { setGuestEnabled(on) }
        loadProfiles()
        loadSharing()
    }

    /** Hides a shared source from [profile], or shows it again; only a profile that manages may. */
    fun setSourceHiddenFrom(source: SourceId, profile: ProfileId, hidden: Boolean): Job = attempt("That couldn't be saved. Try again.") {
        if (!read { setSourceHidden(source, profile, hidden) }) return@attempt notify(Problems.MANAGER_ONLY)
        loadSharing()
        invalidate()
    }

    /** Marks a shared source as one a guest sees, or not; only a profile that manages may. */
    fun setSourceSeenByGuests(source: SourceId, forGuests: Boolean): Job = attempt("That couldn't be saved. Try again.") {
        if (!read { setSourceForGuests(source, forGuests) }) return@attempt notify(Problems.MANAGER_ONLY)
        loadSharing()
    }

    /** Lets [profile] manage the device, or not; the last that does stays. */
    fun setManages(profile: ProfileId, manages: Boolean): Job = attempt("That couldn't be saved. Try again.") {
        if (!read { setProfileManages(profile, manages) }) return@attempt notify(if (manages) Problems.MANAGER_ONLY else Problems.LAST_MANAGER)
        loadProfiles()
    }

    /** The profiles that were open, the last first. */
    private var recentProfiles: List<ProfileId> by mutableStateOf(emptyList())

    /** The profiles to choose from, the one used last first, and never a guest (a guest is started, not chosen). */
    val profilesByRecent: List<Profile> get() = profiles.filter { !it.isGuest }.sortedBy { profile -> recentProfiles.indexOf(profile.id).let { if (it < 0) Int.MAX_VALUE else it } }

    /** Whether Reflux asks who is watching at every start, where there are several (PROF-10); otherwise it opens the profile that was open. */
    var askWhoAtStart: Boolean by mutableStateOf(false)
        private set

    fun setAskWhoAtStart(on: Boolean): Job = attempt("That couldn't be saved. Try again.") {
        if (!managingNow()) return@attempt notify(Problems.MANAGER_ONLY)
        read { setSetting(ASK_AT_START, if (on) "on" else null) }
        askWhoAtStart = on
    }

    // What a profile chose for itself (PROF-04, PROF-05) -----------------------------------------------------------

    /** The open profile's languages and subtitle rule; nothing chosen leaves the device's own, as before profiles had any. */
    var playbackLanguages: ProfilePlayback by mutableStateOf(ProfilePlayback.DEFAULT)
        private set

    fun setPlaybackLanguages(choice: ProfilePlayback): Job {
        playbackLanguages = choice
        return attempt("That couldn't be saved. Try again.") { read { setProfileSetting(ProfilePlayback.KEY, choice.takeIf { !it.isDefault }?.encode()) } }
    }

    /** Whether the open profile asked for more contrast than the device does. The device's own request always stands. */
    var profileMoreContrast: Boolean by mutableStateOf(false)
        private set

    /** Whether the open profile asked for less motion than the device does. */
    var profileLessMotion: Boolean by mutableStateOf(false)
        private set

    fun setMoreContrast(on: Boolean): Job {
        profileMoreContrast = on
        return attempt("That couldn't be saved. Try again.") { read { setProfileSetting(PROFILE_CONTRAST, if (on) "on" else null) } }
    }

    fun setLessMotion(on: Boolean): Job {
        profileLessMotion = on
        return attempt("That couldn't be saved. Try again.") { read { setProfileSetting(PROFILE_MOTION, if (on) "on" else null) } }
    }

    /**
     * What the system asks of accessibility, with what the open profile asks on top. Before it is known who is watching, and while
     * Reflux asks, the device's alone, so that the question is never unreadable (PROF-05).
     */
    val accessibility: AccessibilityPreferences
        get() = platform.accessibility.let { device ->
            if (profileGate != null || activeProfile == null) device
            else device.copy(highContrast = device.highContrast || profileMoreContrast, reduceMotion = device.reduceMotion || profileLessMotion)
        }

    /** What the open profile kept for itself, read together with who is watching: its languages, atmosphere (its own or the device's), contrast and motion. */
    private fun Library.profilePreferences(): ProfilePreferences {
        val atmosphere = (profileSetting(MEDIA_ATMOSPHERE) ?: setting(MEDIA_ATMOSPHERE)) == "on"
        val recent = setting(RECENT_PROFILES).orEmpty().split(',').filter { it.isNotBlank() }.map(::ProfileId)
        return ProfilePreferences(ProfilePlayback.decode(profileSetting(ProfilePlayback.KEY)), atmosphere, profileSetting(PROFILE_CONTRAST) == "on", profileSetting(PROFILE_MOTION) == "on", recent, setting(ASK_AT_START) == "on", profileSetting(NEXT_EPISODE) != "off", HeroInterval.of(profileSetting(HERO_INTERVAL)))
    }

    /** Why the PIN given to delete a profile was not accepted, for the question that asked for it; null when none was refused. */
    var deletionRefused: DeletionRefusal? by mutableStateOf(null)

    private fun refusal(check: PinCheck): String = when (check) {
        is PinCheck.Locked -> waitFor(check.untilEpochMs)
        is PinCheck.Rejected -> check.lockedUntilEpochMs?.let(::waitFor) ?: "That's not the PIN. Try again."
        PinCheck.Accepted -> ""
    }

    private companion object {
        /** What a session in the mini-player still answers to while the viewer browses. */
        /** The device setting that keeps the controller's hints hidden (B-055); absent: shown. */
        const val CONTROLLER_HINTS = "controller_hints"
        const val NAVIGATION_COLLAPSED = "navigation_collapsed"

        /** What a held controller button keeps doing on the Reflux keyboard: erasing, and moving the cursor. */
        val HELD_TYPING = setOf(SemanticAction.TEXT_ERASE, SemanticAction.CURSOR_BACK, SemanticAction.CURSOR_FORWARD)

        val DOCKED_ACTIONS = setOf(
            SemanticAction.PLAY_PAUSE, SemanticAction.STOP, SemanticAction.NEXT, SemanticAction.PREVIOUS, SemanticAction.SEEK_FORWARD,
            SemanticAction.SEEK_BACKWARD, SemanticAction.MUTE, SemanticAction.VOLUME_UP, SemanticAction.VOLUME_DOWN, SemanticAction.MINI_PLAYER,
        )
        val SHORTCUTS = setOf(Key.SHORTCUT_1, Key.SHORTCUT_2, Key.SHORTCUT_3, Key.SHORTCUT_4, Key.SHORTCUT_5, Key.SHORTCUT_6)
        private const val SUPPORT_LOG_LINES = 200
        const val NOTICE_MS = 4_500L

        /** A message that offers something stays until it can be reached for. */
        const val NOTICE_WITH_ACTION_MS = 10_000L
        const val DOWNLOAD_PROGRESS_MS = 500L
        val MOVES = setOf(SemanticAction.NAVIGATE_UP, SemanticAction.NAVIGATE_DOWN, SemanticAction.NAVIGATE_LEFT, SemanticAction.NAVIGATE_RIGHT)
        const val RELEASE_PATIENCE_MS = 5_000L
        const val NOTICE_SHORT_LENGTH = 60
        const val NOTICE_MS_PER_CHARACTER = 45L
    }

    // Last, after every property (they are made in order): on a scope of another thread a read can be answered while the rest of
    // this is still being made (B-106).
    // Batch 2.3: the PIN asked again (PROF-07). The rule is `IdleLockRules`; these are the only parts that need what AppState keeps private.

    private var lastInput = TimeSource.Monotonic.markNow()
    private var idleWatch: Job? = null

    /**
     * Something was pressed, touched or moved: the idle time starts again. A shell calls it from its root input handler ([idleLockActivity]);
     * the first call starts the watch.
     */
    fun noteActivity() {
        lastInput = TimeSource.Monotonic.markNow()
        if (idleWatch == null) idleWatch = scope.launch { watchIdle() }
    }

    private suspend fun watchIdle() {
        while (true) {
            delay(IDLE_CHECK_MS)
            val profile = activeProfile?.takeIf { it.hasPin } ?: continue
            // What plays is watched, not idle: the time counts from when it stopped.
            if (playback != null) { lastInput = TimeSource.Monotonic.markNow(); continue }
            val choice = runCatching { read { idleLock() } }.getOrNull() ?: continue
            val idle = lastInput.elapsedNow().inWholeMilliseconds
            if (IdleLockRules.due(choice, profile.hasPin, profileGate != null, playback != null, 0, idle)) lockProfile()
        }
    }

    /** Asks for the open profile's PIN again, as at a start, over whatever is open. Nothing is stopped, closed for good or signed out of. */
    fun lockProfile() {
        val profile = activeProfile?.takeIf { it.hasPin } ?: return
        if (profileGate != null || playback != null) return
        unlocked = false
        closePanels()
        closeKeyboard()
        profileGate = ProfileGate.Unlock(profile, required = true)
    }

    /** Reflux was left (sent to the background, or the computer locked): the PIN is asked on return, for a profile that chose so. */
    fun leftReflux() {
        scope.launch { if (runCatching { read { locksOnLeaving() } }.getOrDefault(false)) lockProfile() }
    }

    // Batch 2.3: the artwork picker (PERS-02) reaches the pipeline through these.
    internal suspend fun artworkCandidatesOf(id: MediaId) = pipeline.artworkCandidates(id)
    internal suspend fun chooseArtworkOf(id: MediaId, candidate: dev.reflux.library.ArtworkCandidate, offered: Collection<dev.reflux.library.ArtworkCandidate>) = pipeline.chooseArtwork(id, candidate, offered)
    internal suspend fun resetArtworkOf(id: MediaId) = pipeline.resetArtwork(id)

    /** The active profile's library presentation (PERS-01), as last read: with the profile, and again when the library changes. */
    internal var presentation by mutableStateOf(dev.reflux.library.LibraryPresentation())
        private set

    /** A read that fails, or is given up because the library changed again, says nothing of what was chosen: what was read before stays (B-381). */
    internal suspend fun readPresentation() {
        runCatching { read { libraryPresentation() } }.onSuccess { presentation = it }
    }

    internal suspend fun presentationNow(): dev.reflux.library.LibraryPresentation =
        runCatching { read { libraryPresentation() } }.getOrDefault(dev.reflux.library.LibraryPresentation())

    /** Whether what the window shows must not be pictured by the system's list of recent applications: a profile with a PIN, open or asking. */
    val concealsContent: Boolean get() = activeProfile?.hasPin == true || profileGate != null

    init {
        scope.launch {
            runCatching { read { if (platform.television) setting(TV_SCALE) ?: setting(UI_SCALE)?.toIntOrNull()?.let { tvScaleOf(it).toString() } else setting(UI_SCALE) } }
                .getOrNull()?.toIntOrNull()?.let { stored -> uiScale = uiScales.minBy { kotlin.math.abs(it - stored) } }
        }
        scope.launch {
            // Both are off until turned on (F-001, F-006). A rumble choice never made, or made before F-006 as "on" (which was kept as
            // nothing at all), is off: nothing tells the two apart.
            runCatching { read { setting(Haptics.INTERFACE_HAPTICS) to setting(Haptics.CONTROLLER_RUMBLE) } }.getOrNull()?.let { (device, rumble) ->
                haptics.interfaceOn = device == "on"
                haptics.rumbleOn = rumble == "on"
            }
        }
        scope.launch {
            // Quiet until the choice is known; the sounds are made meanwhile, off the thread that draws.
            val choice = runCatching { read { MenuSoundDesign.make(); setting(MenuSounds.MENU_SOUNDS) } }
            sounds.volume = MenuSounds.volumeOf(runCatching { read { setting(MenuSounds.MENU_SOUNDS_VOLUME) } }.getOrNull())
            sounds.on = choice.isFailure || choice.getOrNull() != "off"
        }
        scope.launch { runCatching { read { this.onlineMetadata } }.getOrNull()?.let { onlineMetadata = it } }
        scope.launch { runCatching { read { setting(CONTROLLER_HINTS) } }.getOrNull()?.let { hintsHidden = it == "hidden" } }
        scope.launch { runCatching { read { setting(NAVIGATION_COLLAPSED) } }.getOrNull()?.let { navigationCollapsed = it == "collapsed" } }
        loadPlaybackOutputs()
        // Who is watching is known, or asked, from the moment Reflux opens (docs/product/WATCH_STATE.md, "Profiles").
        scope.launch { askWhoIsWatchingAtStart() }
        scope.launch { runCatching { updates.start() } } // Phase 8: reads what was kept, then checks unless the viewer turned it off
    }
}

/**
 * Reads from the library off the UI thread and keeps the result current: it reloads whenever the library
 * or user state changes, keeping the previous value on screen meanwhile so nothing flickers.
 */
@Composable
fun <T> AppState.libraryState(vararg keys: Any?, block: Library.() -> T): State<T?> {
    return readState(null, keys, { revision }, block)
}

/** One read of the library, made again only when [keys] change, not when the library does: what is drawn first while a page's own read runs (HOME-11). */
@Composable
internal fun <T> AppState.firstRead(vararg keys: Any?, block: Library.() -> T): State<T?> = readState(null, keys, { Unit }, block)

/**
 * [libraryState] for a main page (HOME-07): what the page showed last is kept while Reflux runs, so coming back to it shows
 * it in the first frame, and the read that follows only changes what is different. [page] names the page; with [keys] it
 * says whose model this is. Kept for one profile only, the open one. [changes] is what it is read again for, the library's
 * own changes by default, and [atMostEveryMs] how far apart two reads are at least while the page is open.
 */
@Composable
fun <T> AppState.pageState(page: String, vararg keys: Any?, changes: () -> Any = { revision }, atMostEveryMs: Long = 0, block: Library.() -> T): State<T?> =
    readState(listOf(page, *keys), keys, changes, block, atMostEveryMs)

/**
 * [pageState] whose first read waits until [ready], or at most [atMostMs] (HOME-11): Android reads the library through one
 * connection, so a read started beside the kept Home's makes both slow, and the kept Home then comes after the read it was to stand in for.
 */
@Composable
internal fun <T> AppState.pageStateAfter(page: String, ready: () -> Boolean, atMostMs: Long = READY_WAIT_MS, changes: () -> Any = { revision }, block: Library.() -> T): State<T?> =
    readState(listOf(page), emptyArray(), changes, block, ready = ready, readyWaitMs = atMostMs)

/**
 * One read at a time (HOME-07, PERF-05). A change during a read does not stop it, since a library read cannot be stopped and its
 * answer is still better than none; the read after it has every change since, however many there were. Between two reads
 * there is a pause as long as the last one took, up to [READ_REST_MS], so a scan's many changes do not keep a slow device
 * reading without end. A read that fails keeps what was shown. What another profile read is never shown.
 */
@Composable
private fun <T> AppState.readState(
    page: List<Any?>?,
    keys: Array<out Any?>,
    changes: () -> Any,
    block: Library.() -> T,
    atMostEveryMs: Long = 0,
    ready: () -> Boolean = { true },
    readyWaitMs: Long = READY_WAIT_MS,
): State<T?> {
    val held = remember(*keys) { mutableStateOf(page?.let { keptPages[it] }) }
    val latest = rememberUpdatedState(block)
    val isReady = rememberUpdatedState(ready)
    LaunchedEffect(*keys) {
        if (held.value == null) withTimeoutOrNull(readyWaitMs) { snapshotFlow { isReady.value() }.first { it } }
        snapshotFlow(changes).collect {
            val began = TimeSource.Monotonic.markNow()
            try {
                val (viewer, value) = read {
                    val before = activeProfile()
                    val value = latest.value(this)
                    before.takeIf { it == activeProfile() } to value
                }
                // The profile changed under the read: the change itself asks for the next one.
                if (viewer != null) {
                    val now = HeldPage(viewer, value)
                    held.value = now
                    if (page != null) keptPages[page] = now
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                platform.report("Reading the library for a page failed", e)
            }
            delay(maxOf(began.elapsedNow().inWholeMilliseconds.coerceAtMost(READ_REST_MS), atMostEveryMs))
        }
    }
    return remember(*keys) {
        derivedStateOf {
            @Suppress("UNCHECKED_CAST")
            held.value?.takeIf { page -> activeProfile.let { it == null || it.id == page.viewer } }?.value as T?
        }
    }
}

/** What a page read, and for whom. */
internal data class HeldPage(val viewer: ProfileId, val value: Any?)

/** The last model of each main page ([pageState]), the [MOST] used last. Touched by the interface's thread alone. */
internal class KeptPages {
    private val pages = LinkedHashMap<List<Any?>, HeldPage>()

    operator fun get(page: List<Any?>): HeldPage? = pages.remove(page)?.also { pages[page] = it }

    operator fun set(page: List<Any?>, held: HeldPage) {
        // Another profile's pages go with the profile.
        if (pages.values.any { it.viewer != held.viewer }) pages.clear()
        pages.remove(page)
        pages[page] = held
        while (pages.size > MOST) pages.remove(pages.keys.first())
    }

    fun clear() = pages.clear()

    val size: Int get() = pages.size

    companion object {
        /** Home, Movies, Shows, Sources, and the last few source pages. */
        const val MOST = 8
    }
}

private const val READ_REST_MS = 1_000L

/** How long a page's first read waits for what it waits for ([pageStateAfter]) before it reads anyway. */
private const val READY_WAIT_MS = 2_000L

/** As [libraryState], for what shows downloads: it also follows their progress ([AppState.downloadRevision]). */
@Composable
fun <T> AppState.offlineState(vararg keys: Any?, block: Library.() -> T): State<T?> {
    return readState(null, keys, { revision to downloadRevision }, block)
}

/** Where the Media Atmosphere choice is kept ([Library.setting]). */
internal const val MEDIA_ATMOSPHERE = "appearance.mediaAtmosphere"
internal const val NEXT_EPISODE = "playback.nextEpisode"
internal const val HERO_INTERVAL = "home.heroInterval"

/** How long Home's featured title stays before it changes by itself; [OFF], it changes only when the viewer changes it. */
enum class HeroInterval(val seconds: Int?) {
    OFF(null), FIVE(5), USUAL(8), TWELVE(12), TWENTY(20), THIRTY(30);

    val millis: Long? get() = seconds?.let { it * 1_000L }
    val kept: String get() = seconds?.toString() ?: "off"
    val words: String get() = seconds?.let { "$it s" } ?: "Off"

    companion object {
        /** What is kept under [HERO_INTERVAL]; the usual for nothing, and for what this version does not know. */
        fun of(kept: String?): HeroInterval = entries.firstOrNull { it.kept == kept } ?: USUAL
    }
}

/** A profile asks for more contrast, or less motion, than the device does (PROF-05). */
/** Which profiles were open, last first, and whether Reflux asks who is watching at every start: of the device (PROF-06, PROF-10). */
internal const val RECENT_PROFILES = "profiles.recent"
private const val IDLE_CHECK_MS = 5_000L
internal const val ASK_AT_START = "profiles.askAtStart"
internal const val PASSTHROUGH_FORMATS = "playback.passthrough"
internal const val HDR_OUTPUT = "playback.hdrOutput"

internal const val PROFILE_CONTRAST = "appearance.moreContrast"
internal const val PROFILE_MOTION = "appearance.lessMotion"

private data class ProfilePreferences(val languages: ProfilePlayback, val atmosphere: Boolean, val contrast: Boolean, val motion: Boolean, val recent: List<ProfileId>, val askAtStart: Boolean, val nextEpisode: Boolean, val heroInterval: HeroInterval)

/** The interface's size, a device setting (RC 1 Part 2, O). */
internal const val UI_SCALE = "appearance.uiScale"

/** The sizes offered, in percent: a step smaller, the usual, and larger ones. */
val UI_SCALES = listOf(90, 100, 110, 125, 150)

/** A television's size, on its own scale (B-342). [UI_SCALE] is read where this was never written, and left as it was. */
internal const val TV_SCALE = "appearance.tvScale"

/**
 * A television's sizes. Its 100 is what 90 was until Beta 6, which left more of the library in sight; three steps smaller, and
 * larger ones up to what the largest was.
 */
val TV_SCALES = listOf(70, 80, 90, 100, 110, 125, 140, 165)

/** What a television's 100 % is of the system's density. */
internal const val TV_ZOOM = 0.9f

/** The size on a television's scale that draws as [old] did before it: 90 is the new 100, and who chose larger keeps what they had. */
internal fun tvScaleOf(old: Int): Int = if (old == 100) 100 else TV_SCALES.minBy { kotlin.math.abs(it * TV_ZOOM - old) }

/** Where people get help and send feedback: the website's support page. */
const val SUPPORT_URL = "https://reflux.rsxdevelops.dev/support"

/** Every version's patch notes, on the website. */
const val PATCH_NOTES_URL = "https://reflux.rsxdevelops.dev/patch-notes"

/** Asking who is watching ([AppState.profileGate]). */
sealed interface ProfileGate {
    /** Whether it has to be answered: at start, or for a launcher card; Back then leaves Reflux rather than getting past it. */
    val required: Boolean

    /** Choosing a profile. */
    data class Choose(override val required: Boolean) : ProfileGate

    /**
     * Entering [profile]'s PIN. [problem] says what was wrong with the last try, and [attempt] counts them so the same
     * words are said again. [then] is a work a launcher card asked to continue once the profile is open.
     */
    data class Unlock(
        val profile: Profile,
        override val required: Boolean,
        val problem: String? = null,
        val attempt: Int = 0,
        val then: MediaId? = null,
        /** The viewer said they forgot the PIN and is being asked what to do: keep the profile, or reset it. */
        val forgetting: Boolean = false,
        /** The viewer chose to reset the profile and is being asked to confirm it, having been told what goes. */
        val resetting: Boolean = false,
    ) : ProfileGate
}


/** The current PIN given to change or remove a PIN was not accepted: [problem] says why; [attempt] counts tries. */
data class PinRefusal(val problem: String, val attempt: Int)

/** The PIN given to delete [profile] was not accepted: [problem] says why, and [attempt] counts tries so it is said again. */
data class DeletionRefusal(val profile: ProfileId, val problem: String, val attempt: Int)

/** How long Back is held to close the mini-player (B-052): longer than any tap, short enough not to feel stuck. */
const val BACK_HOLD_MS = 700L

/** Something that can be done about a message while it is shown. */
internal class NoticeAction(
    val label: String,
    /** It takes back what the notice tells of: then X and a remote's Menu do it as well, for as long as it is offered (UX-06). */
    val undoes: Boolean = false,
    /** What had focus went with what was removed, so focus may come here: a remote without Menu reaches it as well. */
    val takesFocus: Boolean = false,
    /** What the whole notice is about is behind it: offered with a remote and a controller too, with its button named, and a press anywhere on it. */
    val opens: Boolean = false,
    private val action: () -> Unit,
) {
    val run: () -> Unit = { action() }

    constructor(label: String, action: () -> Unit) : this(label, undoes = false, takesFocus = false, opens = false, action = action)
}

/** What the kept Home's read found: [model] is null when there was none to draw, and it is [viewer]'s (null when none is open). */
internal class KeptHomeAnswer(val viewer: ProfileId?, val model: HomeModel?)
